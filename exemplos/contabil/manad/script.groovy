// parâmetros
entidade = parametros.entidade.selecionado.valor?:nulo;
dataInicial = parametros.dataInicial?.valor?:nulo;
dataFinal = parametros.dataFinal?.valor?:nulo;
indicador = parametros.indicador.selecionado.valor?:nulo;
finalidade = parametros.finalidade.selecionado.valor?:nulo;
contabilista = parametros.contabilista.selecionado.valor?:nulo;
dataInicialPrestacao = parametros.dataInicialPrestacao?.valor?:nulo;
dataFinalPrestacao = parametros.dataFinalPrestacao?.valor?:"";
dataInicialPrestacao = dataInicialPrestacao.format("ddMMyyyy");
if(dataFinalPrestacao != ""){
	dataFinalPrestacao = dataFinalPrestacao.format("ddMMyyyy");
}
responsavelGer = parametros.responsavelGer.selecionado.valor?:nulo;

// cria o arquivo do Manad zip e txt
nomeArquivoTxt = "ManadContabil.txt"
arquivoManad = Arquivo.novo(nomeArquivoTxt, 'txt', [encoding: 'iso-8859-1' ]);

def listaFuncoes = [].toSet();
def listaSubFuncoes = [].toSet();
def listaProgramas = [].toSet();
def listaAcoes = [].toSet();
def listaNaturezaDespesa = [].toSet();
def listaFornecedores = [].toSet();
def listaObras = [].toSet();
def listaEmpenhos = [].toSet();
def listaContaEmpenho = [].toSet();

// mapa de paramentros
def param = [
  entidade: entidade,
  dataInicial: dataInicial,
  dataFinal: dataFinal,
  indicador: indicador,
  finalidade: finalidade,
  contabilista: contabilista,
  dataInicialPrestacao: dataInicialPrestacao,
  dataFinalPrestacao: dataFinalPrestacao,
  responsavelGer: responsavelGer,
  arq : arquivoManad,
  dataMenorMov : dataInicial,
  cnpjEntidade : 0,
  contador : 0,
  listaFuncoes: listaFuncoes,
  listaSubFuncoes: listaSubFuncoes,
  listaProgramas: listaProgramas,
  listaAcoes: listaAcoes,
  listaNaturezaDespesa: listaNaturezaDespesa,
  listaFornecedores: listaFornecedores,
  listaObras: listaObras,
  listaEmpenhos: listaEmpenhos,
  listaContaEmpenho: listaContaEmpenho,
  contadorL050: 0,
  contadorL100: 0,
  contadorL150: 0,
  contadorL180: 0,
  contadorL200: 0,
  contadorL250: 0,
  contadorL300: 0,
  contadorL350: 0,
  contadorL400: 0,
  contadorL450: 0,
  contadorL500: 0,
  contadorL550: 0,
  contadorL650: 0,
  contadorL700: 0,
  contadorL750: 0,
  contadorL800: 0,
  contador9900: 0,
  contador9999: 0
]

manad = importar "betha.contabil.manad.bloco050"
manad.manadBloco050(param)
manad = importar "betha.contabil.manad.bloco100"
manad.manadBloco100(param)
manad = importar "betha.contabil.manad.bloco150"
manad.manadBloco150(param)
if(param.finalidade == "61") {
  manad = importar "betha.contabil.manad.bloco180"
  manad.manadBloco180(param)
}
manad = importar "betha.contabil.manad.bloco200"
manad.manadBloco200(param)
manad = importar "betha.contabil.manad.bloco250"
manad.manadBloco250(param)
if(param.finalidade == "62") {
  manad = importar "betha.contabil.manad.bloco300"
  manad.manadBloco300(param)
}
manad = importar "betha.contabil.manad.bloco350"
manad.manadBloco350(param)
manad = importar "betha.contabil.manad.bloco400"
manad.manadBloco400(param)
manad = importar "betha.contabil.manad.bloco450a650"
manad.manadBloco450a650(param)
manad = importar "betha.contabil.manad.bloco700"
manad.manadBloco700(param)
manad = importar "betha.contabil.manad.bloco750"
manad.manadBloco750(param)
manad = importar "betha.contabil.manad.bloco800"
manad.manadBloco800(param)
manad = importar "betha.contabil.manad.bloco9"
manad.manadBloco9(param)

// GERA O ARQUIVO PARA O MANAD
Resultado.arquivo(arquivoManad)
