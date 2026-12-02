/*
 * Verificação de CNPJ irregulares para o Simples Nacional.
 *
 * Adequado ao Comunicado CGSN/SE nº 5, de 03/06/2026 (opção 2027), que transferiu para o ente
 * a emissão do Termo de Indeferimento (TI). A partir dele o município não informa apenas
 * "quem está irregular", mas também o motivo de cada irregularidade e a fundamentação legal
 * que sustenta o Termo.
 *
 * Arquivos gerados, conforme o tipo selecionado:
 *   Parâmetros    -> ARQUIVO_PARÂMETROS_EMISSÃO_TI (obrigatório e anterior ao arquivo inicial)
 *   Inicial       -> ARQUIVO_IRREGULARIDADES_TI com todos os CNPJ irregulares
 *   Complementar  -> ARQUIVO_IRREGULARIDADES_TI apenas com o que mudou desde o último envio
 *   Regularização -> ARQUIVO_REGULARIZAÇÃO com os CNPJ plenamente regulares
 */

Fonte_Tributos = Dados.tributos.v2;
fonteContribuintes = Fonte_Tributos.contribuintes;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;

tipoArquivo = parametros.tipoArquivo.selecionado.toString();
nomeArquivoSN = 'Resultado das Empresas verificadas SN-';

sitDeclaracao = importar 'situacao_declaracao';
leiauteSN = importar 'leiaute_simples_nacional';
compIntegracaoFly = importar 'configuracaointegracao_fly';
compParametrosTI = importar 'parametros_emissao_ti';
compMotivosTI = importar 'motivos_emissao_ti';

/*
 * Identificadores dos arquivos, conforme a especificacao publicada no portal do Simples Nacional
 * em "Formato do arquivo de parametros". Os identificadores levam acento.
 */
ID_PARAMETROS = 'ARQUIVO_PARÂMETROS_EMISSÃO_TI';
ID_IRREGULARIDADES = 'ARQUIVO_IRREGULARIDADES_TI';
ID_REGULARIZACAO = 'ARQUIVO_REGULARIZAÇÃO';

/*
 * Tipo de Ente Federativo: 02 - UF, 03 - MUNICIPIO.
 *
 * ATENCAO: os PDFs do comunicado informam "01 - UF, 02 - MUNICIPIO", mas a especificacao
 * publicada no portal do Simples Nacional informa "02 - UF, 03 - MUNICIPIO", e o exemplo do
 * proprio portal confirma (00|ARQUIVO_PARÂMETROS_EMISSÃO_TI|02|MG, onde 02 acompanha uma UF).
 * Enviar 02 para municipio faz o validador recusar o header - codigo de erro 88, tipo de ente
 * federativo invalido. Prevalece a especificacao do portal.
 */
TIPO_ENTE_MUNICIPIO = '03';

MAX_CODIGO_MOTIVO = 15;

//Texto fixo que indica o fim de qualquer um dos três arquivos
TRAILER_ARQUIVO = '999';
TAMANHO_CNPJ = 14;

//Posições mínimas para extrair CNPJ (14) e código TOM (4) do arquivo enviado pela Receita Federal
TAMANHO_MINIMO_LINHA_RF = 18;
TAMANHO_LINHA_RF_ESPERADO = 95;

//Textos fixos e comuns a todos os entes para os três primeiros motivos
MOTIVO_FIXO_CADASTRAL = 'Pendências Cadastrais';
MOTIVO_FIXO_FISCAL = 'Pendências fiscais';
MOTIVO_FIXO_AMBOS = 'Pendências cadastrais e/ou fiscais';

NOME_TAB_INTEGRACAO = 'Configuração Integração sistemas Fly';
NOME_TAB_PARAMETROS = 'Parâmetros Emissão TI Simples Nacional';
NOME_TAB_MOTIVOS = 'Motivos Emissão TI Simples Nacional';

geraParametros = (tipoArquivo == 'Parâmetros');
geraIrregularidades = (tipoArquivo == 'Inicial' || tipoArquivo == 'Complementar');
geraRegularizacao = (tipoArquivo == 'Regularização');

se(!geraParametros && !geraIrregularidades && !geraRegularizacao) {
  suspender "Tipo de arquivo não reconhecido: '" + tipoArquivo + "'. Os tipos válidos são Parâmetros, Inicial, Complementar e Regularização.";
}

imprimir "Processo [Simples Nacional 2027 - Comunicado CGSN/SE nº 5/2026] iniciado ...";
imprimir "Tipo de arquivo selecionado: " + tipoArquivo;

//Inicializa contadores
totalEmpresaArq = 0;
totalEmpresasRegulares = 0;
totalEmpresasRegularesForaMunicipio = 0;
totalEmpresasIrregularesForaMunicipio = 0;
totalEmpresasIrregulares = 0;
totalEmpresasNaoCadastradasMunicipio = 0;
totalCnpjDoMunicipio = 0;
totalCnpjDuplicados = 0;
totalLinhasArquivo = 0;
cnpjsProcessados = [:];
totalEmpresasSemAlteracao = 0;
totalRegularizadas = 0;
contagemMotivos = [:];

//Converte campo NUMERO da tabela auxiliar para inteiro, descartando a parte decimal
converterInteiro = { valor ->
  se(!valor && valor != 0) {
    return null;
  }
  texto = valor.toString().trim();
  posicao = texto.indexOf('.');
  se(posicao > 0) {
    texto = texto.subTexto(0, posicao);
  }
  se(!texto) {
    return null;
  }
  return texto.toInteger();
}

//Avisa o usuário e interrompe a execução
interromper = { mensagem ->
  Notificacao
  .nova(mensagem)
  .para(usuario.id)
  .enviar();
  suspender mensagem;
}

//Busca informações da entidade
dadosEntidades = fonteEntidades.busca(campos: "municipio(codigoIBGE, codigoSIAFI), nome", primeiro: true)
municipioSiafi = dadosEntidades.municipio.codigoSIAFI.toString();

/*
 * ----------------------------------------------------------------------------------------------
 * Cadastros de configuração
 * ----------------------------------------------------------------------------------------------
 * Os três cadastros são verificados na mesma passada, e só depois o processo é interrompido com
 * uma única mensagem. Se cada cadastro fosse cobrado no ponto em que é lido, a implantação exigiria
 * uma execução por cadastro faltante, porque a criação da tabela e a interrupção acontecem juntas.
 * Desta forma a primeira execução cria tudo o que falta e relaciona tudo o que precisa ser
 * preenchido, e uma segunda execução já gera os arquivos.
 */
buscarTabela = { nomeTabela ->
  return Fonte_Tributos.tabelasAuxiliares.busca(criterio: "descricao = '" + nomeTabela + "'", primeiro: true);
}

tabelaExiste = { tabela ->
  return (tabela && tabela?.campos);
}

//Concatena as pendências de configuração em uma única mensagem
montarMensagem = { introducao, itens, encerramento ->
  mensagem = introducao;
  indiceItem = 0;
  percorrer(enquanto: { indiceItem < itens.size() }) {
    mensagem = mensagem + ' [' + (indiceItem + 1) + '] ' + itens[indiceItem];
    indiceItem = indiceItem + 1;
  }
  return mensagem + ' ' + encerramento;
}

buscaTabAnexo = buscarTabela(NOME_TAB_INTEGRACAO);
buscaTabParametros = buscarTabela(NOME_TAB_PARAMETROS);
buscaTabMotivos = buscarTabela(NOME_TAB_MOTIVOS);

tabelasCriadas = [];

se(!tabelaExiste(buscaTabAnexo)) {
  compIntegracaoFly.registrar(Fonte_Tributos);
  tabelasCriadas.add(NOME_TAB_INTEGRACAO + ': informe o database, o código da entidade, o token de integração, se considera econômico suspenso como irregular e se possui integração com o Livro Eletrônico.');
}

se(!tabelaExiste(buscaTabParametros)) {
  compParametrosTI.registrar(Fonte_Tributos);
  tabelasCriadas.add(NOME_TAB_PARAMETROS + ': informe o setor que emite o Termo, o prazo de impugnação, as instruções de como impugnar, a fundamentação legal do prazo, o nome, o cargo e a matrícula da autoridade administrativa, o código TOM do município, se emite Termo para CNPJ não cadastrado e o encoding dos arquivos.');
}

se(!tabelaExiste(buscaTabMotivos)) {
  compMotivosTI.registrar(Fonte_Tributos);
  tabelasCriadas.add(NOME_TAB_MOTIVOS + ': cadastre no mínimo os três motivos fixos e comuns a todos os entes, com a fundamentação legal de cada um e a origem correspondente (1 - ' + MOTIVO_FIXO_CADASTRAL + ' / CADASTRAL, 2 - ' + MOTIVO_FIXO_FISCAL + ' / FISCAL, 3 - ' + MOTIVO_FIXO_AMBOS + ' / CADASTRAL_FISCAL).');
}

se(tabelasCriadas.size() > 0) {
  interromper(montarMensagem(
    'Os cadastros abaixo foram criados automaticamente em Cadastros Gerais e precisam ser preenchidos antes de gerar os arquivos do Simples Nacional:',
    tabelasCriadas,
    'Após o preenchimento, execute novamente a funcionalidade. Se tiver dúvidas, verificar o informativo na Central de Ajuda.'));
}

//Os cadastros existem; verifica se todos foram preenchidos, também em uma única passada
itemTabela = Fonte_Tributos.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: buscaTabAnexo.codigoTabelaAuxiliar], primeiro: true);
registroParametros = Fonte_Tributos.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: buscaTabParametros.codigoTabelaAuxiliar], primeiro: true);
primeiroMotivo = Fonte_Tributos.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: buscaTabMotivos.codigoTabelaAuxiliar], primeiro: true);

tabelasVazias = [];

se(!itemTabela) {
  tabelasVazias.add(NOME_TAB_INTEGRACAO);
}
se(!registroParametros) {
  tabelasVazias.add(NOME_TAB_PARAMETROS);
}
se(!primeiroMotivo) {
  tabelasVazias.add(NOME_TAB_MOTIVOS);
}

se(tabelasVazias.size() > 0) {
  interromper(montarMensagem(
    'Os cadastros abaixo existem em Cadastros Gerais, mas estão sem nenhum registro:',
    tabelasVazias,
    'O preenchimento é obrigatório para gerar os arquivos do Simples Nacional.'));
}

//----------------------------------------------------------------------------------------------
// Configuração de integração com os sistemas Fly
//----------------------------------------------------------------------------------------------
sistemId = 58;
database = itemTabela.campo1;
entidade = itemTabela.campo2;
token = itemTabela.campo3;
suspenso = itemTabela.campo4;
integraLE = itemTabela.campo5;

//Verifica se existem algum campo da configuração que está sem dados
se(integraLE == 'Sim' || !integraLE) {
  se(!database || !entidade || !token || !suspenso) {
    interromper('O campo que estiver sem informação na configuração, está gerando inconsistência na execução da funcionalidade. Database : ' + database + ' Entidade : ' + entidade + ' Token : ' + token + ' Considera Econômico Suspenso Irregular? : ' + suspenso);
  }
}

//----------------------------------------------------------------------------------------------
// Parâmetros de emissão do Termo de Indeferimento
//----------------------------------------------------------------------------------------------
setorEmissor = leiauteSN.limparTexto(registroParametros.campo1, 100);
prazoImpugnacao = converterInteiro(registroParametros.campo2);
comoImpugnar = leiauteSN.limparTexto(registroParametros.campo3, 400);
fundamentacaoPrazo = leiauteSN.limparTexto(registroParametros.campo4, 200);
autoridadeNome = leiauteSN.limparTexto(registroParametros.campo5, 60);
autoridadeCargo = leiauteSN.limparTexto(registroParametros.campo6, 60);
autoridadeMatricula = leiauteSN.limparTexto(registroParametros.campo7, 15);
codigoTom = leiauteSN.limparTexto(registroParametros.campo8, 4);
emiteTermoNaoCadastrado = registroParametros.campo9 ? registroParametros.campo9.toString().trim() : 'Não';
encodingArquivos = registroParametros.campo10 ? registroParametros.campo10.toString().trim() : 'UTF-8';

se(!setorEmissor || !comoImpugnar || !fundamentacaoPrazo || !autoridadeNome || !autoridadeCargo || !autoridadeMatricula) {
  interromper('Existem parâmetros obrigatórios do Termo de Indeferimento sem preenchimento em Cadastros Gerais >> ' + NOME_TAB_PARAMETROS + '. Setor : ' + setorEmissor + ' | Como impugnar : ' + comoImpugnar + ' | Fundamentação do prazo : ' + fundamentacaoPrazo + ' | Autoridade : ' + autoridadeNome + ' | Cargo : ' + autoridadeCargo + ' | Matrícula : ' + autoridadeMatricula);
}

se(!prazoImpugnacao || prazoImpugnacao < 1 || prazoImpugnacao > 999) {
  interromper('O prazo para apresentar impugnação deve ser um número entre 1 e 999. Valor informado : ' + registroParametros.campo2);
}

/*
 * O leiaute reserva de 2 a 4 posições para o código do ente. Quando o código TOM não é informado
 * na configuração, é derivado do código SIAFI da entidade, que no cadastro é gravado com o
 * prefixo 98 usado historicamente pela integração.
 */
se(!codigoTom) {
  codigoTom = municipioSiafi;
  se(codigoTom.tamanho > 4 && codigoTom.subTexto(0, 2) == '98') {
    codigoTom = codigoTom.subTexto(2, codigoTom.tamanho - 2);
  }
  imprimir 'Código TOM não informado na configuração. Derivado do código SIAFI da entidade: ' + codigoTom;
}

se(codigoTom.tamanho < 2 || codigoTom.tamanho > 4) {
  interromper('O código TOM do município deve ter de 2 a 4 posições, conforme o leiaute. Valor apurado : ' + codigoTom);
}

//----------------------------------------------------------------------------------------------
// Motivos e fundamentações legais do Termo de Indeferimento
//----------------------------------------------------------------------------------------------
registrosMotivos = Fonte_Tributos.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: buscaTabMotivos.codigoTabelaAuxiliar]);

motivosPorCodigo = [:];
codigoOrigemCadastral = null;
codigoOrigemFiscal = null;
codigoOrigemCadastralFiscal = null;

percorrer(registrosMotivos) { registroMotivo ->
  codigoMotivo = converterInteiro(registroMotivo.campo1);
  se(codigoMotivo) {
    se(codigoMotivo < 1 || codigoMotivo > MAX_CODIGO_MOTIVO) {
      interromper('O código de motivo ' + codigoMotivo + ' está fora da faixa permitida pelo leiaute (1 a ' + MAX_CODIGO_MOTIVO + ').');
    }
    se(motivosPorCodigo[codigoMotivo]) {
      interromper('O código de motivo ' + codigoMotivo + ' está cadastrado mais de uma vez em Cadastros Gerais >> ' + NOME_TAB_MOTIVOS + '.');
    }

    origemMotivo = registroMotivo.campo4 ? registroMotivo.campo4.toString().trim().toUpperCase() : '';

    motivosPorCodigo[codigoMotivo] = [
      codigo       : codigoMotivo,
      motivo       : leiauteSN.limparTexto(registroMotivo.campo2, 100),
      fundamentacao: leiauteSN.limparTexto(registroMotivo.campo3, 150),
      origem       : origemMotivo
    ];

    se(origemMotivo == 'CADASTRAL' && !codigoOrigemCadastral) {
      codigoOrigemCadastral = codigoMotivo;
    }
    se(origemMotivo == 'FISCAL' && !codigoOrigemFiscal) {
      codigoOrigemFiscal = codigoMotivo;
    }
    se(origemMotivo == 'CADASTRAL_FISCAL' && !codigoOrigemCadastralFiscal) {
      codigoOrigemCadastralFiscal = codigoMotivo;
    }
  }
}

//Apura o maior código cadastrado e exige que a sequência esteja completa, sem lacuna
maiorCodigoMotivo = 0;
codigoVerificado = 1;
percorrer(enquanto: { codigoVerificado <= MAX_CODIGO_MOTIVO }) {
  se(motivosPorCodigo[codigoVerificado]) {
    maiorCodigoMotivo = codigoVerificado;
  }
  codigoVerificado = codigoVerificado + 1;
}

se(maiorCodigoMotivo < 3) {
  interromper('Os três primeiros motivos são fixos e comuns a todos os entes, portanto são obrigatórios. Cadastre os códigos 1, 2 e 3 em Cadastros Gerais >> ' + NOME_TAB_MOTIVOS + '.');
}

codigoVerificado = 1;
percorrer(enquanto: { codigoVerificado <= maiorCodigoMotivo }) {
  dadosMotivo = motivosPorCodigo[codigoVerificado];
  se(!dadosMotivo) {
    interromper('Os códigos de motivo devem estar em sequência, sem lacuna. O código ' + codigoVerificado + ' não foi cadastrado, mas o código ' + maiorCodigoMotivo + ' existe. Ajuste o cadastro em Cadastros Gerais >> ' + NOME_TAB_MOTIVOS + '.');
  }
  se(!dadosMotivo.motivo || !dadosMotivo.fundamentacao) {
    interromper('O motivo de código ' + codigoVerificado + ' está sem descrição ou sem fundamentação legal. Ambos são obrigatórios, pois compõem o Termo de Indeferimento apresentado ao contribuinte.');
  }
  codigoVerificado = codigoVerificado + 1;
}

//Os três primeiros motivos têm texto definido pela norma
se(motivosPorCodigo[1].motivo != MOTIVO_FIXO_CADASTRAL) {
  imprimir 'Atenção: o motivo de código 1 deveria ser o texto fixo "' + MOTIVO_FIXO_CADASTRAL + '". Cadastrado: "' + motivosPorCodigo[1].motivo + '".';
}
se(motivosPorCodigo[2].motivo != MOTIVO_FIXO_FISCAL) {
  imprimir 'Atenção: o motivo de código 2 deveria ser o texto fixo "' + MOTIVO_FIXO_FISCAL + '". Cadastrado: "' + motivosPorCodigo[2].motivo + '".';
}
se(motivosPorCodigo[3].motivo != MOTIVO_FIXO_AMBOS) {
  imprimir 'Atenção: o motivo de código 3 deveria ser o texto fixo "' + MOTIVO_FIXO_AMBOS + '". Cadastrado: "' + motivosPorCodigo[3].motivo + '".';
}

se(geraIrregularidades && !codigoOrigemCadastral && !codigoOrigemCadastralFiscal) {
  interromper('Nenhum motivo foi marcado com a origem CADASTRAL nem CADASTRAL_FISCAL em Cadastros Gerais >> ' + NOME_TAB_MOTIVOS + '. Sem esse vínculo o sistema não consegue apontar o motivo das pendências cadastrais no Termo de Indeferimento.');
}
se(geraIrregularidades && !codigoOrigemFiscal && !codigoOrigemCadastralFiscal) {
  interromper('Nenhum motivo foi marcado com a origem FISCAL nem CADASTRAL_FISCAL em Cadastros Gerais >> ' + NOME_TAB_MOTIVOS + '. Sem esse vínculo o sistema não consegue apontar o motivo das pendências fiscais no Termo de Indeferimento.');
}

/*
 * Traduz as pendências apuradas nos códigos declarados no arquivo de parâmetros.
 * Quando existem os dois tipos de pendência, usa o código de origem CADASTRAL_FISCAL se houver,
 * pois consome um único motivo dos três disponíveis; caso contrário, informa os dois códigos.
 */
resolverMotivos = { pendenciaCadastral, pendenciaFiscal ->
  codigos = [];
  se(pendenciaCadastral && pendenciaFiscal) {
    se(codigoOrigemCadastralFiscal) {
      codigos.add(codigoOrigemCadastralFiscal);
    } senao {
      codigos.add(codigoOrigemCadastral);
      codigos.add(codigoOrigemFiscal);
    }
  } senao {
    se(pendenciaCadastral) {
      codigos.add(codigoOrigemCadastral ? codigoOrigemCadastral : codigoOrigemCadastralFiscal);
    }
    se(pendenciaFiscal) {
      codigos.add(codigoOrigemFiscal ? codigoOrigemFiscal : codigoOrigemCadastralFiscal);
    }
  }
  return leiauteSN.normalizarMotivos(codigos);
}

//----------------------------------------------------------------------------------------------
// Tipo Parâmetros: gera o ARQUIVO_PARÂMETROS_EMISSÃO_TI
//----------------------------------------------------------------------------------------------
se(geraParametros) {
  imprimir 'Gerando o arquivo de parâmetros para emissão do TI...';
  imprimir 'Este tipo de arquivo é montado apenas com os cadastros de Cadastros Gerais. A data base e o';
  imprimir 'arquivo CNPJs da Receita Federal não são utilizados e podem ser deixados em branco.';

  arquivoParametrosNome = 'Parametros-Arquivo de parametros para emissao do TI.txt';
  arquivoParametros = Arquivo.novo(arquivoParametrosNome, 'txt', [encoding: encodingArquivos]);

  arquivoParametros.escrever(leiauteSN.montarHeader(ID_PARAMETROS, TIPO_ENTE_MUNICIPIO, codigoTom));
  arquivoParametros.novaLinha();
  arquivoParametros.escrever(leiauteSN.montarLinhaParametro(1, setorEmissor));
  arquivoParametros.novaLinha();
  arquivoParametros.escrever(leiauteSN.montarLinhaParametro(2, prazoImpugnacao.toString()));
  arquivoParametros.novaLinha();
  arquivoParametros.escrever(leiauteSN.montarLinhaParametro(3, comoImpugnar));
  arquivoParametros.novaLinha();
  arquivoParametros.escrever(leiauteSN.montarLinhaParametro(4, fundamentacaoPrazo));
  arquivoParametros.novaLinha();
  arquivoParametros.escrever(leiauteSN.montarLinhaParametro(5, autoridadeNome));
  arquivoParametros.novaLinha();
  arquivoParametros.escrever(leiauteSN.montarLinhaParametro(6, autoridadeCargo));
  arquivoParametros.novaLinha();
  arquivoParametros.escrever(leiauteSN.montarLinhaParametro(7, autoridadeMatricula));
  arquivoParametros.novaLinha();

  codigoEscrito = 1;
  percorrer(enquanto: { codigoEscrito <= maiorCodigoMotivo }) {
    dadosMotivo = motivosPorCodigo[codigoEscrito];
    arquivoParametros.escrever(leiauteSN.montarLinhaParametroMotivo(dadosMotivo.codigo, dadosMotivo.motivo, dadosMotivo.fundamentacao));
    arquivoParametros.novaLinha();
    imprimir '   Motivo ' + dadosMotivo.codigo + ' [' + (dadosMotivo.origem ? dadosMotivo.origem : 'sem origem automática') + '] : ' + dadosMotivo.motivo;
    codigoEscrito = codigoEscrito + 1;
  }

  arquivoParametros.escrever(TRAILER_ARQUIVO);
  Resultado.arquivo(arquivoParametros);

  imprimir ' ---------------------------------------------------------------------------------------------';
  imprimir '|---------------------------------****RESUMO****----------------------------------------------| ';
  imprimir '   --------------| Arquivo a ser transmitido à Receita Federal |--------------';
  imprimir '   ' + arquivoParametrosNome;
  imprimir ' ---------------------------------------------------------------------------------------------';
  imprimir ' Tipo de Ente Federativo.................................................: ' + TIPO_ENTE_MUNICIPIO + ' (Município)';
  imprimir ' Código do Ente Federativo (TOM).........................................: ' + codigoTom;
  imprimir ' Setor emissor do Termo..................................................: ' + setorEmissor;
  imprimir ' Prazo para impugnação (dias).............................................: ' + prazoImpugnacao;
  imprimir ' Autoridade administrativa................................................: ' + autoridadeNome + ' - ' + autoridadeCargo + ' - ' + autoridadeMatricula;
  imprimir ' Motivos declarados.......................................................: ' + maiorCodigoMotivo;
  imprimir ' Encoding.................................................................: ' + encodingArquivos;
  imprimir ' ---------------------------------------------------------------------------------------------';
  imprimir 'Este arquivo deve ser transmitido ANTES do arquivo inicial de irregularidades. A Receita Federal';
  imprimir 'não aceita a carga do arquivo inicial sem que o arquivo de parâmetros tenha sido enviado.';
}

//----------------------------------------------------------------------------------------------
// Tipos Inicial, Complementar e Regularização: consomem o arquivo da Receita Federal
//----------------------------------------------------------------------------------------------
se(geraIrregularidades || geraRegularizacao) {
  /*
   * A data base e o arquivo da Receita Federal não são usados na geração do arquivo de parâmetros,
   * por isso deixam de ser obrigatórios no cadastro da funcionalidade e passam a ser exigidos aqui,
   * apenas nos tipos que realmente os consomem.
   */
  se(!parametros.dataInicial.valor) {
    interromper("Informe a 'Data base para verificação'. Ela define a data de corte dos débitos, dívidas e parcelas vencidas consideradas irregulares no tipo de arquivo " + tipoArquivo + ".");
  }
  se(!parametros.arquivoRF.valor) {
    interromper("Informe o 'Arquivo CNPJs' enviado pela Receita Federal. Ele relaciona os CNPJ localizados no município e é a base da verificação no tipo de arquivo " + tipoArquivo + ".");
  }

  dataBase = parametros.dataInicial.valor.formatar("yyyy-MM-dd");
  arquivoRF = Arquivo.ler(parametros.arquivoRF.valor, 'txt');

  /*
   * A situação consolidada é o retrato de todos os CNPJ irregulares apurados na última execução.
   * Ela é gerada em toda execução e serve de entrada para a execução seguinte: é o que permite
   * montar o arquivo complementar apenas com CNPJ novos ou com motivo alterado, e identificar
   * quais CNPJ regularizados já haviam sido informados ao ente.
   */
  situacaoAnterior = [:];
  se(parametros.arquivoSituacaoAnterior.valor) {
    situacaoAnterior = leiauteSN.lerArquivoIrregularidades(Arquivo.ler(parametros.arquivoSituacaoAnterior.valor, 'txt'));
    imprimir 'Situação consolidada anterior carregada: ' + situacaoAnterior.size() + ' CNPJ.';
  }

  se(tipoArquivo == 'Complementar' && situacaoAnterior.isEmpty()) {
    interromper("Para gerar o arquivo complementar é obrigatório informar a situação consolidada da execução anterior no parâmetro 'Situação consolidada da execução anterior'. Sem ela não é possível identificar quais CNPJ tiveram alteração de motivo, e o arquivo complementar deve conter apenas esses.");
  }

  se(geraRegularizacao && situacaoAnterior.isEmpty()) {
    imprimir 'Atenção: a situação consolidada anterior não foi informada. Serão relacionados todos os CNPJ plenamente regulares, inclusive os que nunca foram informados como irregulares.';
  }

  //Arquivo a ser transmitido
  se(geraIrregularidades) {
    arquivoNome = tipoArquivo + '-Arquivo de irregularidades para o Simples Nacional.txt';
    arquivo = Arquivo.novo(arquivoNome, 'txt', [encoding: encodingArquivos]);
    arquivo.escrever(leiauteSN.montarHeader(ID_IRREGULARIDADES, TIPO_ENTE_MUNICIPIO, codigoTom));
    arquivo.novaLinha();
  } senao {
    arquivoNome = 'Regularizacao-Arquivo de regularizacao para o Simples Nacional.txt';
    arquivo = Arquivo.novo(arquivoNome, 'txt', [encoding: encodingArquivos]);
    arquivo.escrever(leiauteSN.montarHeader(ID_REGULARIZACAO, TIPO_ENTE_MUNICIPIO, codigoTom));
    arquivo.novaLinha();
  }

  //Arquivos de controle, que não são transmitidos à Receita Federal
  arquivoSituacaoNome = 'Controle-Situacao consolidada (nao transmitir).txt';
  arquivoSituacao = Arquivo.novo(arquivoSituacaoNome, 'txt', [encoding: encodingArquivos]);
  arquivoSituacao.escrever(leiauteSN.montarHeader(ID_IRREGULARIDADES, TIPO_ENTE_MUNICIPIO, codigoTom));
  arquivoSituacao.novaLinha();

  arquivoNaoCadastradasNome = 'Controle-Empresas nao cadastradas no municipio.txt';
  arquivoNaoCadastradasMunicipio = Arquivo.novo(arquivoNaoCadastradasNome, 'txt', [encoding: encodingArquivos]);
  arquivoNaoCadastradasMunicipio.escrever('CNPJ da Empresa');
  arquivoNaoCadastradasMunicipio.novaLinha();

  imprimir "Verificando dados da Receita Federal...";
  avisoTamanhoLinha = false;

  percorrer(enquanto: { arquivoRF.contemProximaLinha() }) {
    linha = arquivoRF.lerLinha();

    /*
     * Descarta as linhas de controle. Além do trailer novo (999), continuam listados os
     * cabeçalhos e o rodapé dos leiautes anteriores, porque o arquivo distribuído pela
     * Receita Federal pode ainda trazê-los.
     */
    linhaControle = (!linha || linha.trim() == '' || linha == '999' || linha == 'INI00000000000' || linha == 'ADC00000000000' || linha == 'EXC00000000000' || linha == '99999999999999');

    /*
     * O arquivo distribuído pela Receita Federal pode repetir o mesmo CNPJ em mais de uma linha,
     * e a Receita recusa CNPJ repetido no arquivo de irregularidades (erro 79). A segunda
     * ocorrência é descartada aqui, antes de qualquer consulta, para não duplicar linha nem
     * refazer trabalho.
     */
    linhaDuplicada = false;
    se(!linhaControle && linha.tamanho >= TAMANHO_MINIMO_LINHA_RF) {
      cnpjDaLinha = linha.subTexto(0, TAMANHO_CNPJ);
      se(cnpjsProcessados[cnpjDaLinha]) {
        linhaDuplicada = true;
        totalEmpresaArq = totalEmpresaArq + 1;
        totalCnpjDuplicados = totalCnpjDuplicados + 1;
        imprimir 'CNPJ : ' + cnpjDaLinha + ' repetido no arquivo da Receita Federal. Ocorrência descartada.';
      } senao {
        cnpjsProcessados[cnpjDaLinha] = true;
      }
    }

    se(!linhaControle && !linhaDuplicada) {
      /*
       * O leiaute do arquivo de entrada de 2027 ainda não foi publicado (o Manual de Verificação
       * de Pendências será atualizado). Este é o único ponto do script que interpreta a linha
       * recebida: se o leiaute mudar, a alteração fica restrita aqui.
       */
      se(linha.tamanho < TAMANHO_MINIMO_LINHA_RF) {
        interromper('A linha abaixo do arquivo da Receita Federal tem apenas ' + linha.tamanho + ' caracteres e não permite extrair o CNPJ (14 posições) e o código TOM (4 posições). Confirme se foi informado o arquivo correto. Linha : ' + linha);
      }
      se(linha.tamanho != TAMANHO_LINHA_RF_ESPERADO && !avisoTamanhoLinha) {
        imprimir 'Atenção: as linhas do arquivo da Receita Federal têm ' + linha.tamanho + ' caracteres, e o leiaute conhecido tem ' + TAMANHO_LINHA_RF_ESPERADO + '. Confirme a posição do CNPJ e do código TOM no Manual de Verificação de Pendências antes de transmitir.';
        avisoTamanhoLinha = true;
      }

      cpfCnpjArquivo = linha.subTexto(0, TAMANHO_CNPJ);
      tomMunicipio = linha.subTexto(TAMANHO_CNPJ, 4);
      totalEmpresaArq = totalEmpresaArq + 1;

      pendenciaCadastral = false;
      pendenciaFiscal = false;
      naoCadastrado = false;

      /*
       * O TOM do arquivo é comparado com o código TOM apurado na configuração, e não mais com o
       * código SIAFI da entidade prefixado por 98. A comparação anterior só fechava se o SIAFI
       * estivesse gravado com esse prefixo, e o arquivo distribuído pela Receita Federal traz o
       * TOM em 4 posições, no mesmo formato do campo Código TOM do município.
       */
      cnpjDoMunicipio = (tomMunicipio == codigoTom);
      se(cnpjDoMunicipio) {
        totalCnpjDoMunicipio = totalCnpjDoMunicipio + 1;
      }

      filtroContribuintes = "cpfCnpj = '$cpfCnpjArquivo'"
      dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes, primeiro: true)
      contribuinteId = dadosContribuintes.id
      cpfCnpj = dadosContribuintes.cpfCnpj;
      nomeCNPJ = dadosContribuintes.nome;

      se(!cpfCnpj) {
        imprimir 'CNPJ : ' + cpfCnpjArquivo + ' não encontrado na entidade !'
        arquivoNaoCadastradasMunicipio.escrever(cpfCnpjArquivo);
        arquivoNaoCadastradasMunicipio.novaLinha();
        totalEmpresasNaoCadastradasMunicipio = totalEmpresasNaoCadastradasMunicipio + 1;
        naoCadastrado = true;

        /*
         * A ausência de cadastro passa a gerar um Termo de Indeferimento formal, com motivo e
         * fundamentação legal apresentados ao contribuinte e prazo de contestação em curso.
         * Por isso o comportamento virou configuração, e vale apenas para CNPJ do município.
         */
        cpfCnpj = cpfCnpjArquivo;
        se(emiteTermoNaoCadastrado == 'Sim' && cnpjDoMunicipio) {
          pendenciaCadastral = true;
        }

      } senao {
        imprimir '-*-*-*-*-**-*-*-cpfCnpj-*-*-*-*-*-*-*-*-*-' + cpfCnpj + ' - ' + nomeCNPJ;

        //Verifica existência de debitos abertos e vencidos
        respostaDebitoVencido = Fonte_Tributos.debitos.metadados(criterio: "situacao = 'ABERTO' and unica = 'NAO' and  dtVencimento < '" + dataBase + "' and idContribuinte = " + contribuinteId, primeiro: true);
        imprimir "Débitos abertos vencidos: " + respostaDebitoVencido.quantidade;

        //Verifica existência de dividas abertas
        respostaDividaVencida = Fonte_Tributos.dividas.metadados(criterio: "situacaoDivida = 'ABERTO' and dataVencimento < '" + dataBase + "' and contribuinte.id = " + contribuinteId, primeiro: true);
        imprimir "Dívidas abertas: " + respostaDividaVencida.quantidade;

        //Verifica existência de parcelamentos abertos e vencidos
        respostaParcelasVencidasParcelamentos = Fonte_Tributos.parcelamentos.parcelas.metadados(criterio: "situacao = 'ABERTO' and dtVencimento < '" + dataBase + "' and parcelamento.contribuinte.id = " + contribuinteId, primeiro: true);
        imprimir "Parcelas Abertas de Parcelamentos: " + respostaParcelasVencidasParcelamentos.quantidade;

        //Busca situação das declarações no Livro Eletrônico
        se(integraLE == 'Sim') {
          situacao = sitDeclaracao.situacaoDeclaracao(sistemId, database, entidade, token, cpfCnpj);
          situacaoLE = situacao.situacao;
          imprimir "Declaraçoes Abertas: " + situacao;
        } senao {
          situacaoLE = 'SEM_PENDENCIAS_DECLARACOES';
        };

        /*
         * Débito, dívida ativa, parcela de parcelamento e declaração em atraso são pendências
         * de natureza fiscal. O econômico suspenso é pendência cadastral, e só é considerado
         * quando a configuração de integração determina.
         */
        irregular = respostaDebitoVencido.quantidade + respostaDividaVencida.quantidade + respostaParcelasVencidasParcelamentos.quantidade;
        imprimir "Soma irregulares: " + irregular;

        se(irregular > 0) {
          pendenciaFiscal = true;
        }
        se(situacaoLE == 'COM_PENDENCIAS_DECLARACOES') {
          pendenciaFiscal = true;
        }
        se(situacaoLE == 'ECONÔMICO_SUSPENSO' && suspenso == 'Sim') {
          pendenciaCadastral = true;
        }
      }

      estaIrregular = (pendenciaCadastral || pendenciaFiscal);

      se(estaIrregular && cnpjDoMunicipio) {
        motivos = resolverMotivos(pendenciaCadastral, pendenciaFiscal);
        se(!motivos || motivos.size() == 0) {
          interromper('O CNPJ ' + cpfCnpj + ' está irregular, mas nenhum motivo pôde ser apontado. Verifique o campo Origem dos motivos em Cadastros Gerais >> ' + NOME_TAB_MOTIVOS + '.');
        }

        totalEmpresasIrregulares = totalEmpresasIrregulares + 1;
        imprimir '   Motivos apontados: ' + leiauteSN.chaveMotivos(motivos);

        indice = 0;
        percorrer(enquanto: { indice < motivos.size() }) {
          codigoContado = motivos[indice];
          contagemMotivos[codigoContado] = (contagemMotivos[codigoContado] ? contagemMotivos[codigoContado] : 0) + 1;
          indice = indice + 1;
        }

        //A situação consolidada recebe todos os irregulares, independente do tipo de arquivo gerado
        arquivoSituacao.escrever(leiauteSN.montarDetalheIrregularidade(cpfCnpj, motivos));
        arquivoSituacao.novaLinha();

        se(geraIrregularidades) {
          /*
           * O arquivo complementar deve conter apenas CNPJ ainda não informados ou cujos motivos
           * mudaram. CNPJ que manteve exatamente os mesmos motivos não pode constar.
           */
          motivosAnteriores = situacaoAnterior[cpfCnpj];
          houveAlteracao = (tipoArquivo == 'Inicial' || !motivosAnteriores || leiauteSN.chaveMotivos(motivosAnteriores) != leiauteSN.chaveMotivos(motivos));

          se(houveAlteracao) {
            arquivo.escrever(leiauteSN.montarDetalheIrregularidade(cpfCnpj, motivos));
            arquivo.novaLinha();
            totalLinhasArquivo = totalLinhasArquivo + 1;
          } senao {
            totalEmpresasSemAlteracao = totalEmpresasSemAlteracao + 1;
            imprimir '   Motivos inalterados desde o último envio, não será informado no arquivo complementar.';
          }
        }
      }

      /*
       * CNPJ sem cadastro na entidade não é regular: ele apenas não está sendo informado, porque
       * a configuração determina que não se emita Termo nesse caso. Contá-lo como regular o levaria
       * ao arquivo de regularização, declarando à Receita Federal que uma empresa que o município
       * não tem cadastrada está plenamente regular perante ele.
       */
      se(!estaIrregular && cnpjDoMunicipio && !naoCadastrado) {
        totalEmpresasRegulares = totalEmpresasRegulares + 1;

        se(geraRegularizacao) {
          /*
           * O CNPJ só entra no arquivo de regularização quando a situação dele está plenamente
           * regular perante o ente. Quando a situação consolidada anterior foi informada,
           * relaciona apenas os que estavam registrados como irregulares.
           */
          foiInformadoIrregular = (situacaoAnterior.isEmpty() || situacaoAnterior.containsKey(cpfCnpj));
          se(foiInformadoIrregular) {
            arquivo.escrever(leiauteSN.montarDetalheRegularizacao(cpfCnpj));
            arquivo.novaLinha();
            totalLinhasArquivo = totalLinhasArquivo + 1;
            totalRegularizadas = totalRegularizadas + 1;
          }
        }
      }

      se(!estaIrregular && !cnpjDoMunicipio && !naoCadastrado) {
        totalEmpresasRegularesForaMunicipio = totalEmpresasRegularesForaMunicipio + 1;
      }

      //Sem este contador as empresas irregulares de fora do município não apareceriam no resumo
      se(estaIrregular && !cnpjDoMunicipio) {
        totalEmpresasIrregularesForaMunicipio = totalEmpresasIrregularesForaMunicipio + 1;
      }
    }
  }

  /*
   * O arquivo distribuído pela Receita Federal contém apenas CNPJ localizados no ente, então
   * nenhuma linha deveria cair fora do município. Se todas caírem, o código TOM do arquivo não
   * corresponde ao configurado e o arquivo sairia vazio sem nenhum indício do motivo.
   */
  se(totalEmpresaArq > 0 && totalCnpjDoMunicipio == 0) {
    interromper('Nenhum dos ' + totalEmpresaArq + ' CNPJ do arquivo foi reconhecido como pertencente ao município, portanto o arquivo gerado ficaria vazio. O código TOM lido do arquivo da Receita Federal (' + tomMunicipio + ') não corresponde ao configurado em Cadastros Gerais >> ' + NOME_TAB_PARAMETROS + ' (' + codigoTom + '). Confira o campo Código TOM do município e a posição do TOM no arquivo recebido.');
  }

  arquivo.escrever(TRAILER_ARQUIVO);
  arquivoSituacao.escrever(TRAILER_ARQUIVO);

  /*
   * Arquivo sem nenhuma linha de detalhe não é aceito pela Receita Federal, que exige no mínimo
   * 42 bytes na carga. Header e trailer sozinhos somam 41 bytes no arquivo de irregularidades,
   * e menos que isso no de regularização. Nesse caso o arquivo não é anexado ao resultado, para
   * que ninguém tente transmitir uma carga que será recusada.
   */
  se(totalLinhasArquivo > 0) {
    Resultado.arquivo(arquivo);
  } senao {
    arquivoNome = 'nenhum - nada a transmitir nesta execução';
  }

  Resultado.arquivo(arquivoSituacao);
  Resultado.arquivo(arquivoNaoCadastradasMunicipio);

  imprimir ' ---------------------------------------------------------------------------------------------';
  imprimir '|---------------------------------****RESUMO****----------------------------------------------| ';
  imprimir '   --------------| Arquivo a ser transmitido à Receita Federal |--------------';
  imprimir '   ' + arquivoNome;
  se(totalLinhasArquivo == 0) {
    imprimir '   Nenhum CNPJ a informar nesta execução, portanto não há arquivo a transmitir.';
    se(geraIrregularidades) {
      imprimir '   Nenhum CNPJ ficou irregular nem teve alteração de motivo desde o último envio.';
      imprimir '   Se algum CNPJ regularizou, ele deve ser informado pelo tipo Regularização.';
    } senao {
      imprimir '   Nenhum CNPJ informado como irregular está plenamente regular neste momento.';
    }
    imprimir '   Mantenha a situação consolidada da execução anterior para o próximo ciclo.';
  }
  imprimir '   --------------| Arquivos de controle, NÃO transmitir |--------------';
  imprimir '   ' + arquivoSituacaoNome;
  imprimir '   ' + arquivoNaoCadastradasNome;
  imprimir ' ---------------------------------------------------------------------------------------------';

  imprimir '|-----------------------------Informações gerais----------------------------------------------| ';
  imprimir ' Código do municipio (SIAFI).............................................: ' + municipioSiafi;
  imprimir ' Código do Ente Federativo (TOM) gravado no arquivo......................: ' + codigoTom;
  imprimir ' Data para para verificação de debitos...................................: ' + parametros.dataInicial.valor.formatar("dd-MM-yyyy");
  imprimir ' Empresas no arquivo.....................................................: ' + totalEmpresaArq;
  imprimir ' CNPJ repetidos no arquivo, descartados..................................: ' + totalCnpjDuplicados;
  imprimir ' ---------------------------------------------------------------------------------------------';

  imprimir '|------------------------Informações geradas para o Simples Nacional -------------------------| ';
  imprimir 'Empresas do município...........................................................:' + (totalEmpresasIrregulares + totalEmpresasRegulares);
  imprimir 'Empresas regulares para o Simples Nacional......................................:' + totalEmpresasRegulares;
  imprimir 'Empresas de fora do município regulares para o Simples Nacional.................:' + totalEmpresasRegularesForaMunicipio;
  imprimir 'Empresas de fora do município irregulares, descartadas..........................:' + totalEmpresasIrregularesForaMunicipio;
  imprimir 'Empresas do município e Irregulares para o Simples Nacional.....................:' + totalEmpresasIrregulares;
  imprimir 'Empresas não cadastradas no município...........................................:' + totalEmpresasNaoCadastradasMunicipio;
  se(tipoArquivo == 'Complementar') {
    imprimir 'Irregulares sem alteração, fora do arquivo complementar.........................:' + totalEmpresasSemAlteracao;
  }
  se(geraRegularizacao) {
    imprimir 'Empresas informadas no arquivo de regularização.................................:' + totalRegularizadas;
  }

  imprimir ' ---------------------------------------------------------------------------------------------';
  imprimir '|------------------------------Motivos apontados nos Termos ----------------------------------| ';
  codigoResumo = 1;
  percorrer(enquanto: { codigoResumo <= maiorCodigoMotivo }) {
    se(contagemMotivos[codigoResumo]) {
      imprimir ' Motivo ' + codigoResumo + ' - ' + motivosPorCodigo[codigoResumo].motivo + ' : ' + contagemMotivos[codigoResumo];
    }
    codigoResumo = codigoResumo + 1;
  }
  imprimir ' ---------------------------------------------------------------------------------------------';
  imprimir 'Guarde o arquivo "' + arquivoSituacaoNome + '" e informe-o no parâmetro';
  imprimir "'Situação consolidada da execução anterior' na próxima execução, para que o arquivo";
  imprimir 'complementar contenha apenas os CNPJ com alteração de motivo.';
}

Resultado.nome("${nomeArquivoSN}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");