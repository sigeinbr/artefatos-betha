/*****************************************************************************************************
* Script para realizar a baixa do simples nacional(DAF)                                              *
*                                                                                                    *
*                                                                                                    *
*  PARAMETROS PADRÕES (Simples Nacional)                                                             *
* (Nome)                 (Descrição)           (Tipo de dado)      (Valor Padrão)      (Obrigatório) *
* baixaAutomaticaId      BaixaAutomaticaId     Caracter                                Sim           *
* arquivo                Arquivo               Arquivo                                 Sim           *
******************************************************************************************************/
/*** SIMULAÇÃO: não grava nada. O componente busca_receitas_simples foi trocado pela leitura da tabela ***
 *** auxiliar (ele cria a tabela e envia notificação); a gravação da baixa virou um resumo.            ***/
FonteTributos = Dados.tributos.v2;
SIM_RESUMO = '';
simLinha = '';
SIM_CONFIG = '';
tabelaConfigSimples = FonteTributos.tabelasAuxiliares.busca(criterio: "descricao = 'Configuração de receitas do Simples Nacional'", primeiro: true);
configSimples = tabelaConfigSimples?.codigoTabelaAuxiliar ? FonteTributos.tabelaAuxiliar.registros.busca(parametros: ["codigoTabelaAuxiliar": tabelaConfigSimples.codigoTabelaAuxiliar], primeiro: true) : nulo;
SIM_CONFIG = tabelaConfigSimples?.codigoTabelaAuxiliar ? (configSimples?.campo1 ? 'config ok' : 'tabela sem registro') : 'tabela de config inexistente';
abrevCreditoReceita = [
  creditoEconomico: configSimples?.campo1,
  receitaEconomico: configSimples?.campo2,
  creditoReceitasDiversas: configSimples?.campo3,
  receitaReceitasDiversas: configSimples?.campo4
];

CREDITO_RECDIVERS_ABREV = abrevCreditoReceita.creditoReceitasDiversas; // Abreviatura do crédito tributário para lançamentos de receitas diversas
RECEITA_RECDIVERS_ABREV = abrevCreditoReceita.receitaReceitasDiversas; // Abreviatura da receita para lançamentos de receitas diversas

CREDITO_ECONOMICO_ABREV = abrevCreditoReceita.creditoEconomico; // Abreviatura do crédito tributário para lançamentos de econômicos
RECEITA_ECONOMICO_ABREV = abrevCreditoReceita.receitaEconomico; // Abreviatura da receita para lançamentos de econômicos

FONTE_ARRECADACAO = Dados.arrecadacao.v1;
FONTE_TRIBUTOS = Dados.tributos.v2;

objectId = nulo; // SIMULAÇÃO: sem parâmetro baixaAutomaticaId

// --- NOVO BLOCO: abre o arquivo tentando múltiplos encodings ---
abrirArquivoComEncoding = { caminho ->
  arquivoLocal = nulo

  tentar {
    // 1) Tenta UTF-8
    imprimir 'Tentando ler o arquivo como UTF-8...'
    arquivoLocal = Arquivo.ler(caminho, 'txt', [ encoding: 'UTF-8' ])
    arquivoLocal.contemProximaLinha()
  } tratar {
    tentar {
      // 2) Se falhar, tenta ISO-8859-1
      imprimir 'Falhou UTF-8. Tentando ISO-8859-1...'
      arquivoLocal = Arquivo.ler(caminho, 'txt', [ encoding: 'ISO-8859-1' ])
      arquivoLocal.contemProximaLinha()
    } tratar {
      tentar {
        // 3) Se falhar, tenta Cp1252
        imprimir 'Falhou ISO-8859-1. Tentando Cp1252...'
        arquivoLocal = Arquivo.ler(caminho, 'txt', [ encoding: 'Cp1252' ])
        arquivoLocal.contemProximaLinha()
      } tratar {
        // 4) Se nada deu certo, interrompe o script
        suspender "Não foi possível ler o arquivo com os encodings UTF-8, ISO-8859-1 ou Cp1252."
      }
    }
  }

  retornar arquivoLocal
}

// Usa a função para obter o arquivo já aberto
arquivo = abrirArquivoComEncoding(parametros.arquivo.valor)

// SIMULAÇÃO: validação local do CPF no lugar de contribuintes.validarCpfCnpj
validarDocumento = { cpf ->
  cpfValido = false;
  se (cpf && Caracteres.tamanho(cpf) == 11 && Caracteres.substituir(cpf, cpf.subTexto(0, 1), '') != '') {
    somaCpf = 0;
    percorrer (de: 0, ate: 8) { i -> somaCpf = somaCpf + Numeros.numero(cpf.subTexto(i, 1)) * (10 - i); }
    restoCpf = (somaCpf * 10) % 11;
    dvCpf1 = restoCpf == 10 ? 0 : restoCpf;
    somaCpf = 0;
    percorrer (de: 0, ate: 9) { i -> somaCpf = somaCpf + Numeros.numero(cpf.subTexto(i, 1)) * (11 - i); }
    restoCpf = (somaCpf * 10) % 11;
    dvCpf2 = restoCpf == 10 ? 0 : restoCpf;
    cpfValido = cpf.subTexto(9, 2) == ('' + dvCpf1.intValue() + dvCpf2.intValue());
  }
  retornar cpfValido;
}

/*****************************************************************************************************
* CPF/CNPJ ALFANUMÉRICO (DAF607 - posições 55-68 e 75-88)                                            *
* A Receita Federal passou a emitir CNPJ com letras (12 primeiros caracteres alfanuméricos e         *
* 2 dígitos verificadores numéricos). Os campos de CPF/CNPJ do DAF607 passaram a ser alfanuméricos.  *
* Campo vazio pode vir com zeros ou com espaços; CPF pode vir com zeros ou espaços à esquerda.       *
*****************************************************************************************************/
// Valor de cada caractere no cálculo do dígito verificador: código ASCII - 48 ('0'=0 ... '9'=9, 'A'=17 ... 'Z'=42)
VALOR_CARACTERE_CNPJ = [
  '0': 0, '1': 1, '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9,
  'A': 17, 'B': 18, 'C': 19, 'D': 20, 'E': 21, 'F': 22, 'G': 23, 'H': 24, 'I': 25, 'J': 26,
  'K': 27, 'L': 28, 'M': 29, 'N': 30, 'O': 31, 'P': 32, 'Q': 33, 'R': 34, 'S': 35, 'T': 36,
  'U': 37, 'V': 38, 'W': 39, 'X': 40, 'Y': 41, 'Z': 42
];

// Lê um campo de documento do layout como texto: tira espaços e passa para maiúsculas
lerCampoDocumento = { linhaArquivo, inicio, tamanho ->
  retornar Caracteres.substituir(Caracteres.maiusculo(linhaArquivo.subTexto(inicio, tamanho)), ' ', '');
}

// Campo sem documento: vazio, só espaços ou só zeros
documentoVazio = { documento ->
  retornar !documento || Caracteres.substituir(documento, '0', '') == '';
}

// Verdadeiro quando todos os caracteres são dígitos
somenteDigitos = { texto ->
  qtdNaoDigitos = 0;
  percorrer (de: 0, ate: Caracteres.tamanho(texto) - 1) { i ->
    valor = VALOR_CARACTERE_CNPJ[texto.subTexto(i, 1)];
    se (valor == nulo || valor > 9) {
      qtdNaoDigitos = qtdNaoDigitos + 1;
    }
  }
  retornar qtdNaoDigitos == 0;
}

// Dígito verificador do CNPJ (numérico ou alfanumérico), módulo 11 com pesos de 2 a 9 da direita para a esquerda
calcularDvCnpj = { base ->
  soma = 0;
  tamanhoBase = Caracteres.tamanho(base);
  percorrer (de: 0, ate: tamanhoBase - 1) { i ->
    peso = 2 + ((tamanhoBase - 1 - i) % 8);
    soma = soma + VALOR_CARACTERE_CNPJ[base.subTexto(i, 1)] * peso;
  }
  resto = soma % 11;
  retornar resto < 2 ? 0 : 11 - resto;
}

// Atenção: no BFC, "retornar" dentro de um bloco "se { }" não encerra a função.
// Por isso as funções abaixo guardam o resultado numa variável e têm um único "retornar", no fim.
validarCnpjAlfanumerico = { cnpj ->
  cnpjValido = false;
  se (cnpj && Caracteres.tamanho(cnpj) == 14) {
    qtdInvalidos = 0;
    percorrer (de: 0, ate: 11) { i ->
      se (VALOR_CARACTERE_CNPJ[cnpj.subTexto(i, 1)] == nulo) {
        qtdInvalidos = qtdInvalidos + 1;
      }
    }
    se (qtdInvalidos == 0 && somenteDigitos(cnpj.subTexto(12, 2))) {
      dv1 = calcularDvCnpj(cnpj.subTexto(0, 12));
      dv2 = calcularDvCnpj(cnpj.subTexto(0, 12) + dv1);
      cnpjValido = cnpj.subTexto(12, 2) == ('' + dv1 + dv2);
    }
  }
  retornar cnpjValido;
}

// Identifica o documento da linha de detalhe (registro 2) do DAF607
// Retorna [documento: ..., tipo: 'JURIDICA' | 'FISICA']
identificarDocumento = { linhaArquivo ->
  docEncontrado = nulo;
  tipoEncontrado = nulo;

  // Posições 55-68: CNPJ
  cnpjCampo1 = lerCampoDocumento(linhaArquivo, 54, 14);
  se (!documentoVazio(cnpjCampo1)) {
    se (!validarCnpjAlfanumerico(cnpjCampo1)) {
      imprimir "ATENÇÃO: CNPJ ${cnpjCampo1} (posições 55-68) com dígito verificador inválido";
    }
    docEncontrado = cnpjCampo1;
    tipoEncontrado = 'JURIDICA';
  } senao {
    // Posições 75-88: CNPJ ou CPF
    campo2 = lerCampoDocumento(linhaArquivo, 74, 14);
    se (documentoVazio(campo2)) {
      suspender "Linha ${nroLinha}: CPF/CNPJ não informado nas posições 55-68 [${linhaArquivo.subTexto(54, 14)}] nem 75-88 [${linhaArquivo.subTexto(74, 14)}]";
    }

    if (Caracteres.tamanho(campo2) == 11) {
      // CPF com espaços à esquerda ou à direita (campo alfanumérico)
      se (somenteDigitos(campo2) && validarDocumento(campo2)) {
        docEncontrado = campo2;
        tipoEncontrado = 'FISICA';
      }
    } else if (Caracteres.tamanho(campo2) == 14) {
      se (campo2.subTexto(0, 3) != '000') {
        // Não começa com 000: CNPJ
        se (!validarCnpjAlfanumerico(campo2)) {
          imprimir "ATENÇÃO: CNPJ ${campo2} (posições 75-88) com dígito verificador inválido";
        }
        docEncontrado = campo2;
        tipoEncontrado = 'JURIDICA';
      } senao {
        // Começa com 000: primeiro tenta CPF (11 últimos), depois CNPJ (14)
        cpf = campo2.subTexto(3, 11);
        if (somenteDigitos(cpf) && validarDocumento(cpf)) {
          docEncontrado = cpf;
          tipoEncontrado = 'FISICA';
        } else if (validarCnpjAlfanumerico(campo2)) {
          docEncontrado = campo2;
          tipoEncontrado = 'JURIDICA';
        }
      }
    }

    se (!docEncontrado) {
      suspender "Linha ${nroLinha}: não foi possível identificar o documento [${linhaArquivo.subTexto(74, 14)}] nas posições 75-88";
    }
  }

  documentoIdentificado = [documento: docEncontrado, tipo: tipoEncontrado];
  retornar documentoIdentificado;
}

nroLinha = 0;

// Começo da leitura do arquivo
percorrer (enquanto: { arquivo.contemProximaLinha() }) {
  nroLinha = nroLinha + 1;
  linha = arquivo.lerLinha();
  imprimir 'Linha ' + nroLinha + ' ___________________________________________________________________';
  imprimir linha;
  // Até aqui existe uma padronização em relação a leitura de arquivos

  // Verificação do arquivo do simples nacional
  se (linha.subTexto(0,1) == '1' || linha.subTexto(1,1) == '1') {
    ajusteCodificacao = linha.subTexto(1,1) == '1' ? 1 : 0;

    dataCred = linha.subTexto(78 + ajusteCodificacao, 8);
    dataArquivo = linha.subTexto(29 + ajusteCodificacao, 8);
    nroArquivo = linha.subTexto(38 + ajusteCodificacao, 6);

    dataArquivo = dataArquivo.subTexto(0,4) + '-' + dataArquivo.subTexto(4,2) + '-' + dataArquivo.subTexto(6,2);
    dataCred = dataCred.subTexto(0,4) + '-' + dataCred.subTexto(4,2) + '-' + dataCred.subTexto(6,2);

    imprimir 'Número do arquivo: ' + nroArquivo;
    imprimir 'Data do arquivo: ' + dataArquivo;
    imprimir 'Data de crédito: ' + dataCred;
  }

  se (linha.subTexto(0,1) == '2')  {
    imprimir '';
    imprimir '+----------------------------------------------------------------------+';
    imprimir '|                   Dados do pagamento - Linha ' + ('' + nroLinha).padRight(5) + '                   |';
    imprimir '+----------------------------------------------------------------------+';
    // CPF/CNPJ alfanumérico (posições 55-68 e 75-88)
    documentoLinha = identificarDocumento(linha);
    cpfCnpj = documentoLinha.documento;
    TIPO = documentoLinha.tipo;
    simLinha = "L${nroLinha}=${cpfCnpj}/${TIPO == 'FISICA' ? 'PF' : 'PJ'}";
    valorPagoTributo = Numeros.numero(linha.subTexto(106,17)) / 100;
    valorPagoMulta = Numeros.numero(linha.subTexto(123,17)) / 100;
    valorPagoJuros = Numeros.numero(linha.subTexto(140,17)) / 100;
    valorPago = valorPagoTributo + valorPagoJuros + valorPagoMulta;
    dataVencimentoArq = linha.subTexto(17,8);
    dataPagamentoArq = linha.subTexto(9,8);
    codDas = linha.subTexto(25,12);
    codDaf = linha.subTexto(461,17);
    anoMesCompetencia = linha.subTexto(100,6);
    anoCompetencia = Numeros.numero(anoMesCompetencia.subTexto(0,4));
    mesCompetencia = Numeros.numero(anoMesCompetencia.subTexto(4, 2)).intValue();
    dataVencimento = dataVencimentoArq.subTexto(0,4) + '-' + dataVencimentoArq.subTexto(4,2) + '-' + dataVencimentoArq.subTexto(6,2);
    dataPagamento = dataPagamentoArq.subTexto(0,4) + '-' + dataPagamentoArq.subTexto(4,2) + '-' + dataPagamentoArq.subTexto(6,2);
    dataCadastroContribuinte = dataPagamento;

    imprimir 'CPF/CNPJ do contribuinte: ' + cpfCnpj;
    imprimir 'Data de vencimento da parcela: ' + dataVencimento;
    imprimir 'Data de pagamento da parcela: ' + dataPagamento;
    imprimir 'Valor pago de tributo: ' + valorPagoTributo;
    imprimir 'Valor pago de juros: ' + valorPagoJuros;
    imprimir 'Valor pago de multa: ' + valorPagoMulta;

    // Dados da declaração
    valorDeclarado = Numeros.numero(linha.subTexto(204,17)) / 100 ;

    /*************************************************************************************************
* Inicia busca da competência                                                                    *
* Neste trecho é montada a compentencia com base nas informações coletadas do arquivo            *
*************************************************************************************************/

    // Verifica a dia final de cada competencia e calcula o ano bisexto para verificar o ultimo dia de fevereiro
    diaInicioVcto = 1;
    diaFimVcto = 28;
    mesVcto = mesCompetencia == 12 ? 1 : (mesCompetencia + 1);
      anoVcto = mesVcto == 1 ? (anoCompetencia + 1) : anoCompetencia;
    se (mesVcto == 2 && anoVcto % 4 == 0 && anoVcto % 8 == 0) {
      diaFimVcto = 29;
    }
    se (mesVcto in [1, 3, 5, 7, 8, 10, 12]) {
      diaFimVcto = 31;
    }
    se (mesVcto in [4, 6, 9, 11]) {
      diaFimVcto = 30;
    }
    //Adiciona o numero 0 nos meses e dias menores que 10
    se (Caracteres.tamanho(mesVcto + '') == 1) {
      mesVcto = '0' + mesVcto ;
    }
    se (Caracteres.tamanho(diaInicioVcto + '') == 1) {
      diaInicioVcto = '0' + diaInicioVcto;
    }
    se (Caracteres.tamanho(diaFimVcto + '') == 1) {
      diaFimVcto= '0' + diaFimVcto;
    }
    //Monta data inicial e final da competencia
    dataInicialVcto = anoVcto  + '-' + mesVcto + '-' + diaInicioVcto;
    dataFinalVcto  = anoVcto  + '-' + mesVcto  + '-' + diaFimVcto;


    //Busca  competencias cadastradas no sistema conforme a data inicial e final montada
    competencia = FONTE_TRIBUTOS.competencias.busca(criterio: "anoMes = '$anoMesCompetencia'", primeiro: true);
    se (!competencia) {
      suspender "Competência não encontrada: [$anoMesCompetencia]";
    }
    imprimir "Competência: $competencia";
    competenciaDataInicial = competencia.dataInicial.formatar('dd/MM/yyyy');
    competenciaDataFinal = competencia.dataFinal.formatar('dd/MM/yyyy');

    /*************************************************************************************************
*  Busca contribuintes cadastrados no sistema                                                    *
*************************************************************************************************/
    contribuinte = FONTE_TRIBUTOS.contribuintes.busca(criterio: "cpfCnpj = '$cpfCnpj' and situacao = 'ATIVADO'", primeiro: true);
    // Retorna o código do contribuinte e o nome  do mesmo
    // idContribuinte = item.id;
    // contribuinte = [ id: item.id, nome: item.nome ];
    // Caso não econtre o contribuinte já atribui informações necessárias para inserção no cadastro de contribuintes
    se (!contribuinte) {
      contribuinte = [
        nome: 'Contribuinte do Simples - ' + cpfCnpj,
        tipoPessoa: TIPO,
        cpfCnpj: cpfCnpj,
        situacao: 'ATIVADO',
        dataCadastro: dataCadastroContribuinte
      ];
    }
    imprimir 'Contribuinte: ' + contribuinte;

    /*************************************************************************************************
*  Busca econômicos cadastrados no sistema                                                       *
*************************************************************************************************/
    economico = nulo;
    se (contribuinte?.id) {
      economico = FONTE_TRIBUTOS.economicos.busca(criterio: "contribuinte.id = ${contribuinte?.id} and principal = 'SIM'", primeiro: true);
    }
    imprimir 'Econômico: ' + (economico ?: '(não existente)');
    // Quando o economico não é encontrado cria-se uma receita diversa vinculada ao contribuinte do simples contido no arquivo;

    //Busca o código dado indexador para conversão de valor
    indexador = FONTE_ARRECADACAO.indexadores.busca(criterio: "tipo = 'MOEDA_DO_PAIS'", primeiro: true);
    imprimir 'Indexador: ' + (indexador ?: '(não existente)');

    se (!economico) {

      imprimir "*********************************************************";
      imprimir "*       Baixa sem econômico, com receita diversa!       *";
      imprimir "*********************************************************";

      //Busca o código do crédito tributário para a receita diversa
      filtro = "abreviatura = '$CREDITO_RECDIVERS_ABREV' and desativado = 'NAO' and tipoCadastro = 'RECEITAS_DIVERSAS'"
      creditosRd = FONTE_TRIBUTOS.creditosTributarios.busca(criterio: filtro);
      countCreditosRd = 0;
      creditoTributarioRd = nulo;
      percorrer (creditosRd) {
        creditoTributarioRd = it;
        countCreditosRd = countCreditosRd + 1;
      }
      se (countCreditosRd == 0) {
        suspender "O crédito tributário de receita diversa '$CREDITO_RECDIVERS_ABREV' não está cadastrado!";
      }
      se (countCreditosRd > 1) {
        suspender "Há mais de um crédito tributário registrado com a mesma abreviatura e tipo de vínculo.";
      }
      imprimir 'Crédito tributário da receita diversa: ' + creditoTributarioRd;

      //Busca o código da receita vinculada ao crédito tributário da receita diversa
      creditoReceitaRd = FONTE_TRIBUTOS.creditosTributarios.receitas.busca(
        criterio: "receita.abreviatura = '$RECEITA_RECDIVERS_ABREV' and creditoTributario.id = ${creditoTributarioRd.id}",
        primeiro: true
      );
      imprimir 'Receita do crédito da receita diversa: ' + creditoReceitaRd;
      se (!creditoReceitaRd) {
        suspender "A receita '$RECEITA_RECDIVERS_ABREV' do crédito tributário de receita diversa '$CREDITO_RECDIVERS_ABREV' não está cadastrado!";
      }

      baixaPagto = [
        dataArquivo: dataArquivo,
        dataCredito: dataCred,
        dataPagamento: dataPagamento,
        valorPago: valorPago,
        nroArquivo: nroArquivo,
        nroLinha: nroLinha,
        guia: [
          ano: anoCompetencia,
          competencia: competencia ? [ id: competencia.id ] : nulo,
          creditoTributario: [ id: creditoTributarioRd.id ],
          daf: codDaf,
          das: codDas,
          dataVcto: dataVencimento,
          dataCredito: dataPagamento,
          indexador: indexador ? [ id: indexador.id ] : nulo,
          contribuinte: contribuinte.id ? [ id: contribuinte.id ] : contribuinte,
          receitas: [
            [
              creditoTributarioRec: creditoReceitaRd ? [ id: creditoReceitaRd.id ] : nulo,
              valorLancado: valorPagoTributo,
              valorJuro: valorPagoJuros,
              valorMulta: valorPagoMulta
            ]
          ],
          situacao: 'PAGA',
          nroParcela: mesCompetencia,
          receitaDiversa: [
            comentarioServico: 'Contribuinte optante do SN sem economico no municipio',
            dataReceitaDiversa: dataVencimento,
            descricaoServico: "Baixa do Simples para competencia: " + competenciaDataInicial + " - " + competenciaDataFinal,
            nroProcesso: ''
          ],
          receitaDiversaLancto: [
            intervaloVenctos: 'MESES',
            observacao: 'Parcela para baixa do Simples Nacional',
            qtdDiasMeses: 1,
            qtdParcelas: 1
          ]
        ],
        tipoPagamento: 'NORMAL'
      ];

    } senao {

      imprimir "*********************************************************";
      imprimir "*                Baixa com econômico!                   *";
      imprimir "*********************************************************";

      //Busca o código do crédito tributário para econômico
      filtro = "abreviatura = '$CREDITO_ECONOMICO_ABREV' and desativado = 'NAO' and tipoCadastro = 'ECONOMICOS'"
      creditosEcon = FONTE_TRIBUTOS.creditosTributarios.busca(criterio: filtro);
      creditoTributario = nulo;
	    countCreditosEcon = 0;
      percorrer (creditosEcon) {
        creditoTributario = it;
        countCreditosEcon = countCreditosEcon + 1;
      }
      se (countCreditosEcon == 0) {
        suspender "O crédito tributário de econômico '$CREDITO_ECONOMICO_ABREV' não está cadastrado!";
      }
      se (countCreditosEcon > 1) {
        suspender "Há mais de um crédito tributário registrado com a mesma abreviatura e tipo de vínculo.";
      }
      imprimir 'Crédito tributário do econômico: ' + creditoTributario;

      //Busca o código da receita vinculada ao do crédito tributário do economico
      creditoReceita = FONTE_TRIBUTOS.creditosTributarios.receitas.busca(
        criterio: "receita.abreviatura = '$RECEITA_ECONOMICO_ABREV' and creditoTributario.id = ${creditoTributario.id}",
        primeiro: true
      );
      imprimir 'Receita do crédito do econômico: ' + creditoReceita;
      se (!creditoReceita) {
        suspender "A receita '$RECEITA_ECONOMICO_ABREV' do crédito tributário de econômico '$CREDITO_ECONOMICO_ABREV' não está cadastrado!";
      }

      criterioDebito = [
        "contribuinte.id = ${contribuinte.id}",
        "idEconomico = ${economico.id}",
        "idCredito = ${creditoTributario.id}",
        "(dtVencimento >= '${dataInicialVcto}' and dtVencimento <= '${dataFinalVcto}')",
        "complementar != 'SIM'",
        "situacao in ('ABERTO', 'ENGLOBADA', 'PARCELADA', 'ABAIXO_LIMITE')",
        "sistemaOrigem = 'TRIBUTOS'"
      ].join(' and ');

      imprimir 'Critério de busca do débito: ' + criterioDebito;

      debito = FONTE_TRIBUTOS.debitos.busca(
        criterio: criterioDebito,
        primeiro: true
      );

      imprimir 'Débito encontrado para baixar:';
      imprimir debito;

      nroBaixa = [:];
      se (debito?.id) {
        nroBaixa = FONTE_TRIBUTOS.numerosBaixa.busca(
          criterio: "debito.id = ${debito.id}",
          primeiro: true
        );
      }

      baixaPagto = [
        dataArquivo: dataArquivo,
        dataCredito: dataCred,
        dataPagamento: dataPagamento,
        valorPago: valorPago,
        nroArquivo: nroArquivo,
        nroLinha: nroLinha,
        nroBaixa: nroBaixa?.id,
        guia: [
          nroBaixa: nroBaixa?.id,
          guiaId: debito?.id,
          ano: anoCompetencia,
          competencia: competencia ? [ id: competencia.id ] : nulo,
          creditoTributario: [ id: creditoTributario.id ],
          daf: codDaf,
          das: codDas,
          dataVcto: dataVencimento,
          dataCredito: dataPagamento,
          indexador: indexador ? [ id: indexador.id ] : nulo,
          contribuinte: [ id: contribuinte.id ],
          referente: [ id: economico.id ],
          receitas: [
            [
              creditoTributarioRec: [ id: creditoReceita.id ],
              valorLancado: valorPagoTributo,
              valorJuro: valorPagoJuros,
              valorMulta: valorPagoMulta
            ]
          ],
          nroParcela: mesCompetencia,
          situacao: 'PAGA'
        ],
        tipoPagamento: 'NORMAL'
      ];
    }

    imprimir 'Conteúdo final:';
    imprimir baixaPagto;

    // SIMULAÇÃO: no script real, aqui a baixa é gravada em baixaAutomaticaPagamentos
    imprimir "CRIARIA baixa automática da linha ${nroLinha} para ${cpfCnpj} (${economico ? 'com econômico' : 'receita diversa'})";
    SIM_RESUMO = SIM_RESUMO + simLinha + "/" + (contribuinte?.id ? 'contrib' : 'contribNovo') + "/" + (economico ? 'econ' : 'rd') + '; ';

  }

}

suspender "SIMULACAO OK ${SIM_CONFIG}; linhas=${nroLinha}; " + SIM_RESUMO;
// 2026-12-10