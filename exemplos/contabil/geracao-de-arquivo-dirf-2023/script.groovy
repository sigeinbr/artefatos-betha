// Parametros
exercicio = parametros.exercicio.valor;
entidadeId = parametros.entidade.selecionado.valor?:null;

indicador = parametros.indicador.selecionado.valor?:null;
recibo = parametros.recibo.valor?:"";

impostoRetido = parametros.impostoRetido.selecionado.valor?:null;
rendimentoMinimo = parametros.rendimentoMinimo?.valor?:null;
considerarPessoaJuridica = parametros.considerarPessoaJuridica?.selecionado.valor?:null;

responsavelGer = parametros.responsavelGer.selecionado.valor?:null;
responsavelEnt = parametros.responsavelEnt.selecionado.valor?:null;

receitaDIRF = parametros.receitaDIRF?.selecionado?.valor?:"0000";
receitaDIRFApos = parametros.receitaDIRFApos?.selecionado?.valor?:"0000";
dataCorte = parametros.dataCorte?.valor?:null;

retencao = parametros.retencao.selecionados.valor?:null;
deducao = parametros.deducao.selecionados.valor?:null;
credor = parametros.credor.selecionados.valor?:null;

if(receitaDIRFApos != "0000" && dataCorte == null){
  suspender("[ERRO] É necessário informar a \ndata corte para os valores retidos à partir de 2023.")
}

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;


if(mostraLog){
  imprimir "exercicio: $exercicio"
  imprimir "entidadeId: $entidadeId"
  imprimir "indicador: $indicador"
  imprimir "recibo: $recibo"
  imprimir "impostoRetido: $impostoRetido"
  imprimir "rendimentoMinimo: $rendimentoMinimo"
  imprimir "considerarPessoaJuridica: $considerarPessoaJuridica"
  imprimir "responsavelGer: $responsavelGer"
  imprimir "responsavelEnt: $responsavelEnt"
  imprimir "receitaDIRF: $receitaDIRF"
  imprimir "retencao: $retencao"
  imprimir "deducao: $deducao"
  imprimir "credor: $credor"
  imprimir "-------------------------------"
}


// cria o arquivo da Dirf zip e txt
nomeArquivoTxt = "DIRF_Contabil_${exercicio}.txt"
arquivoDirf = Arquivo.novo(nomeArquivoTxt, 'txt', [encoding: 'iso-8859-1']);

def ehCNPJ = "N";
def idRetencoes = "";
def idDeducoes = "";
def estagioRetencao = "";
def listaPagamentos = [];
def listaLiquidacoes = [];
def mapaPessoaFisica = [:];
def mapaPessoaJuridica = [:];

// mapa de paramentros
def params = [ exercicio: exercicio,
               entidadeId: entidadeId,
               indicador: indicador,
               recibo: recibo,
               impostoRetido: impostoRetido,
               rendimentoMinimo: rendimentoMinimo,
               considerarPessoaJuridica: considerarPessoaJuridica,
               responsavelGer: responsavelGer,
               responsavelEnt: responsavelEnt,
               receitaDIRF: parametros.receitaDIRF?.selecionado?.descricao?:"0000",
               receitaDIRFApos: parametros.receitaDIRFApos?.selecionado?.descricao?:"0000",
               dataCorte: (dataCorte != null) ? dataCorte.format('yyyy-MM-dd') : dataCorte,
               retencao: retencao,
               deducao: deducao,
               credor: credor,
               credorDescarte: "",
               ehCNPJ: ehCNPJ,
               idRetencoes: idRetencoes,
               idDeducoes: idDeducoes,
               estagioRetencao: estagioRetencao,
               listaPagamentos: listaPagamentos,
               listaLiquidacoes: listaLiquidacoes,
               mapaPessoaFisica: mapaPessoaFisica,
               mapaPessoaJuridica: mapaPessoaJuridica,
               mostraLog : mostraLog,
               arq : arquivoDirf ]

if(mostraLog){ imprimir "params: " + params }


// IMPORTACAO DO COMPONENTE RESPONSAVEL PELA GERACAO DOS DADOS
dadosDirf = importar "betha.contabil.dirf.consultadados_2023"
  dadosDirf.geracaoDadosDIRF(params)

// SOMENTE GERO CONTEUDO NO ARQUIVO SE RETORNAR DADOS DA BUSCA
if(params.mapaPessoaFisica.size() > 0 || params.mapaPessoaJuridica.size() > 0){

  dadosDirfCab = importar "betha.contabil.dirf.cabecalho_2023"
    dadosDirfCab.identificadorDirf(params)
    dadosDirfCab.identificadorRESPO(params)
    dadosDirfCab.identificadorDECPJ(params)

  dadosDirfCtd = importar "betha.contabil.dirf.identificadorconteudo_2023"
    dadosDirfCtd.identificadorBPFDEC(params)
    dadosDirfCtd.identificadorBPJDEC(params)

    dadosDirfCab.identificadorFIMDirf(params)

}

// GERA O ARQUIVO PARA A DIRF
Resultado.arquivo(arquivoDirf)
