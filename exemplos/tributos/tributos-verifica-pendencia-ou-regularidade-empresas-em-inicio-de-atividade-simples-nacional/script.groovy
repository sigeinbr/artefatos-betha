Fonte_Tributos = Dados.tributos.v2;
fonteContribuintes = Fonte_Tributos.contribuintes;
dataBase = parametros.dataInicial.valor.formatar("yyyy-MM-dd");
nomeArquivoSN = 'Resultado Verificação - Empresas Em inicio de atividade ';
sitDeclaracao = importar 'situacao_declaracao';
arquivoRF = Arquivo.ler(parametros.arquivoRF.valor, 'txt');
fonteEntidades = Dados.suite.licenciamento.v1.entidades;

imprimir "Processo [TOPAR/2022] iniciado ...";

//Inicializa contadores
totalEmpresaArq = 0;
totalEmpresasRegulares = 0;
totalEmpresasRegularesForaMunicipio = 0;
totalEmpresasIrregulares = 0;
totalEmpresasNaoCadastradasMunicipio = 0;

//Busca informações da entidade
dadosEntidades = fonteEntidades.busca(campos: "municipio(codigoIBGE, codigoSIAFI), nome", primeiro: true)
municipioSiafi = dadosEntidades.municipio.codigoSIAFI.toString();

//Verifica se o cadastro das configurações para integração com os Flys foi criado, se não foi criado efetua o procedimento , caso contrário busca os dados da configuração
buscaTabAnexo = Fonte_Tributos.tabelasAuxiliares.busca(criterio: "descricao = 'Configuração Integração sistemas Fly'", primeiro: true);
se(!buscaTabAnexo || !buscaTabAnexo?.campos) {
  criaTabela = importar 'configuracaointegracao_fly';
  buscaTabAnexo = criaTabela.registrar(Fonte_Tributos);
  Notificacao
  .nova('As configurações para integração não foram efetuadas! Efetue a configuração em Cadastros Gerais >> Configuração Integração sistemas Fly. Se tiver dúvidas, verificar o informativo na Central de Ajuda.')
  .para(usuario.id)
  .enviar();
  suspender "O sistema verificou que as configurações com o sistemas Flys não foram efetuadas! Automaticamente foi criado o cadastro em Cadastros Gerais >> Configuração Integração sistemas Fly. Por favor efetue as configurações para integração e execute novamente a funcionalidade. Se tiver dúvidas, verificar o informativo na Central de Ajuda.";
} senao {
  codigoTabAnexo = buscaTabAnexo.codigoTabelaAuxiliar;
  itemTabela = Fonte_Tributos.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: codigoTabAnexo], primeiro: true);
  sistemId = 58;
  database = itemTabela.campo1;
  entidade = itemTabela.campo2;
  token = itemTabela.campo3;
  suspenso = itemTabela.campo4;
  integraLE = itemTabela.campo5;
}

//Verifica se existem algum campo da configuração que está sem dados
se(integraLE == 'Sim' || !integraLE) {
  se(!database || !entidade || !token || !suspenso) {
    Notificacao
    .nova('Existem campos da configuração para integração não preenchidos! Verifique em Cadastros Gerais >> Configuração Integração sistemas Fly. Se tiver dúvidas, verificar o informativo na Central de Ajuda.')
    .para(usuario.id)
    .enviar();
    suspender 'O campo que estiver sem informação na configuração, está gerando inconsistência na execução da funcionalidade. Database : ' + database + ' Entidade : ' + entidade + ' Token : ' + token + ' Considera Econômico Suspenso Irregular? : ' + suspenso;
  }
}

//Define nomes para os arquivos a serem gerados e colocar o cabeçalho do arquivo
arquivoNome = '-Empresas Irregulares para o Simples Nacional.txt';
arquivo = Arquivo.novo(arquivoNome, 'txt', [encoding: 'iso-8859-1']);
arquivoRegularesNome = '-Empresas Regulares para o Simples Nacional.txt';
arquivoRegulares = Arquivo.novo(arquivoRegularesNome, 'txt', [encoding: 'iso-8859-1']);

//Estes arquivos são gerados apenas se o limite de 5 mil registros for atingido por arquivo (0 > 1 > 2)
arquivo_1Nome = '-Empresas Irregulares para o Simples Nacional_1.txt';
arquivo_2Nome = '-Empresas Irregulares para o Simples Nacional_2.txt';
arquivo_1 = Arquivo.novo(arquivo_1Nome, 'txt', [encoding: 'iso-8859-1']);
arquivo_2 = Arquivo.novo(arquivo_2Nome, 'txt', [encoding: 'iso-8859-1']);
arquivoRegulares_1Nome = '-Empresas Regulares para o Simples Nacional_1.txt';
arquivoRegulares_2Nome = '-Empresas Regulares para o Simples Nacional_2.txt';
arquivoRegulares_1 = Arquivo.novo(arquivoRegulares_1Nome, 'txt', [encoding: 'iso-8859-1']);
arquivoRegulares_2 = Arquivo.novo(arquivoRegulares_2Nome, 'txt', [encoding: 'iso-8859-1']);


/*se (tipoArquivo == "Inicial") {
  arquivo.escrever('INI00000000000');
  arquivo.novaLinha();
}senao {
  arquivo.escrever('ADC00000000000');
  arquivo.novaLinha();
  arquivoRegularesNome = '-Empresas regulares para o Simples Nacional.txt';
  arquivoRegulares = Arquivo.novo(arquivoRegularesNome, 'txt', [encoding: 'iso-8859-1']);
  arquivoRegulares.escrever('EXC00000000000');
  arquivoRegulares.novaLinha();
}*/

arquivoNaoCadastradasMunicipio = Arquivo.novo('Não importar! Dados apenas para conferência. Empresas não cadastradas no município.txt', 'txt', [encoding: 'iso-8859-1']);
arquivoNaoCadastradasMunicipio.escrever('CNPJ da Empresa');
arquivoNaoCadastradasMunicipio.novaLinha();

imprimir "Verificando dados da Receita Federal...";
/*se (tipoArquivo == "Inicial") {
  imprimir "Gerando arquivo Inicial";
}senao {
  imprimir "Gerando arquivos Adicionais";
}*/

//Começa leitura do arquivo fornecido pela Receita Federal

contI = 1
contR = 1
auxI = 0
auxR = 0

percorrer(enquanto: { arquivoRF.contemProximaLinha() }) {
  
  if(contI <= 5000){
    varIrregular = arquivo
  }else if(contI > 5000 && contI <= 10000){
    varIrregular = arquivo_1
    auxI = 1
  }else if(contI > 10000 && contI <= 15000){
    varIrregular = arquivo_2
    auxI = 2
  }
  
  if(contR <= 5000){
    varRegular = arquivoRegulares
  }else if(contR > 5000 && contR <= 10000){
    varRegular = arquivoRegulares_1
    auxR = 1
  }else if(contR > 10000 && contR <= 15000){
    varRegular = arquivoRegulares_2
    auxR = 2
  }
  
  linha = arquivoRF.lerLinha();
  irregular = 0;
  validaSuspensos = 'Não';
  cpfCnpjArquivo = linha.subTexto(0, 14);
  //tomMunicipio = '98' + linha.subTexto(14, 4);
  totalEmpresaArq = totalEmpresaArq + 1;
  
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
    //Como não estão na entidades, estão sendo considerados como irregulares
    varIrregular.escrever(cpfCnpjArquivo + '1');
    varIrregular.novaLinha();
    contI++
    totalEmpresasIrregulares = totalEmpresasIrregulares + 1;

  } senao {
    imprimir '-*-*-*-*-**-*-*-cpfCnpj-*-*-*-*-*-*-*-*-*-' + cpfCnpj + ' - ' + nomeCNPJ;
    
    //Verifica existência de debitos abertos e vencidos
    respostaDebitoVencido = Fonte_Tributos.debitos.metadados(criterio: "situacao = 'ABERTO' and  dtVencimento < '" + dataBase + "' and idContribuinte = " + contribuinteId, primeiro: true);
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
      
    se(situacaoLE == 'ECONÔMICO_SUSPENSO' && suspenso == 'Sim') {
      validaSuspensos = suspenso;
    }
    
    irregular = respostaDebitoVencido.quantidade + respostaDividaVencida.quantidade + respostaParcelasVencidasParcelamentos.quantidade;
    imprimir "Soma irregulares: " + irregular;
    
    se((irregular > 0 || situacaoLE != 'SEM_PENDENCIAS_DECLARACOES' || validaSuspensos == 'Sim')/* && tomMunicipio == municipioSiafi*/) { //EMPRESAS IRREGULARES
      varIrregular.escrever(cpfCnpj + '1');
      varIrregular.novaLinha();
      contI++
      totalEmpresasIrregulares = totalEmpresasIrregulares + 1;
    }
    
    se((irregular == 0 && situacaoLE == 'SEM_PENDENCIAS_DECLARACOES')/* && tomMunicipio == municipioSiafi*/) { //EMPRESAS REGULARES
      varRegular.escrever(cpfCnpj + '0');
      varRegular.novaLinha();
      contR++
      totalEmpresasRegulares = totalEmpresasRegulares + 1;
     /*se(tipoArquivo == "Adicional") {
        arquivoRegulares.escrever(cpfCnpj);
        arquivoRegulares.novaLinha();
      }*/
    }
    
    //se((irregular == 0 && situacaoLE == 'SEM_PENDENCIAS_DECLARACOES')/* && tomMunicipio != municipioSiafi*/) { 
      //totalEmpresasRegularesForaMunicipio  = totalEmpresasRegularesForaMunicipio  + 1;
    //} 
  }
}

arquivoNaoCadastradasMunicipio.novaLinha();
arquivoNaoCadastradasMunicipio.novaLinha();
arquivoNaoCadastradasMunicipio.escrever('Obs: Os registros acima, visto que não estão cadastrados na entidade, são considerados irregulares para o município.');
arquivoNaoCadastradasMunicipio.novaLinha();
arquivoNaoCadastradasMunicipio.escrever('Com isso, são gerados no arquivo "-Empresas Irregulares para o Simples Nacional"');

//arquivo.escrever('99999999999999');

if(auxI == 0){
  Resultado.arquivo(arquivo);
}else if(auxI == 1){
  Resultado.arquivo(arquivo);
  Resultado.arquivo(arquivo_1);
}else if(auxI == 2){
  Resultado.arquivo(arquivo);
  Resultado.arquivo(arquivo_1);
  Resultado.arquivo(arquivo_2);
}

if(auxR == 0){
  Resultado.arquivo(arquivoRegulares);
}else if(auxR == 1){
  Resultado.arquivo(arquivoRegulares);
  Resultado.arquivo(arquivoRegulares_1);
}else if(auxR == 2){
  Resultado.arquivo(arquivoRegulares);
  Resultado.arquivo(arquivoRegulares_1);
  Resultado.arquivo(arquivoRegulares_2);
}

Resultado.arquivo(arquivoNaoCadastradasMunicipio); //ARQUIVO DE EMPRESAS NÃO CADASTRADAS NO MUNICIPIO

/*se (tipoArquivo == "Adicional") {
  arquivoRegulares.escrever('99999999999999');
  Resultado.arquivo(arquivoRegulares);
}*/
Resultado.nome("${nomeArquivoSN}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");

imprimir ' ---------------------------------------------------------------------------------------------';
imprimir '|---------------------------------****RESUMO****----------------------------------------------| ';
imprimir '   --------------| Arquivo(s) a ser(em) transmitido(s) à Receita Federal |--------------';
imprimir '   '+ arquivoNome;
imprimir '   '+ arquivoRegularesNome;
imprimir ' ---------------------------------------------------------------------------------------------';

imprimir '|-----------------------------Informações gerais----------------------------------------------| ';
//imprimir ' Código do municipio (SIAFI).............................................: ' + municipioSiafi;
imprimir ' Data para para verificação de debitos...................................: ' + parametros.dataInicial.valor.formatar("dd-MM-yyyy");
imprimir ' Total de Empresas no arquivo............................................: ' + totalEmpresaArq;
imprimir ' ---------------------------------------------------------------------------------------------';

imprimir '|------------------------Informações geradas para o Simples Nacional -------------------------| ';
imprimir 'Empresas do município...........................................................:' + (totalEmpresasIrregulares + totalEmpresasRegulares);
imprimir 'Empresas regulares para o Simples Nacional......................................:' + totalEmpresasRegulares;
//imprimir 'Empresas de fora do município regulares para o Simples Nacional.................:' + totalEmpresasRegularesForaMunicipio;
imprimir 'Empresas irregulares para o Simples Nacional....................................:' + totalEmpresasIrregulares;
imprimir 'Empresas não cadastradas no município...........................................:' + totalEmpresasNaoCadastradasMunicipio;
