//Desenvolvido por André Brunelli em 29/01/2019
//Revisado por André Brunelli em 10/03/2020
//Alterado por André Brunelli em 10/03/2021 : #FOL-22886 layout RAIS 2020
//Alterado por Maicon Alano em 17/03/2022 : #FOL-34053 layout RAIS 2021

def dadosSelecaoServidores = importar("rais_selecao_servidores")
def utils = importar("rais_utils")

def gerarRegistroTipoZero = importar("rais_registro_tipo_0").gerarRegistroTipoZero
def gerarRegistroTipoUm = importar("rais_registro_tipo_1").gerarRegistroTipoUm
def gerarRegistroTipoDois = importar("rais_registro_tipo_2").gerarRegistroTipoDois
def gerarRegistroTipoNove = importar("rais_registro_tipo_9").gerarRegistroTipoNove

def configuracaoCamposRais = importar("rais_configuracao").configuracaoCamposRais
def configuracaoRais = configuracaoCamposRais()
def buscaMatriculas = dadosSelecaoServidores.buscaMatriculas
def vinculosRais = dadosSelecaoServidores.vinculosRais

//Variáveis
def file;
def anoBase = parametros.anoBase.selecionado.toString().toInteger()
boolean retificacao = parametros.retificacao.selecionado.toString().toBoolean()
def dataRetificacao = parametros.dataRetificacao?.valor
def crea = parametros.crea?.valor

def selecaoServidores = buscaMatriculas(anoBase)

def param = [ retificacao : retificacao, dataRetificacao : dataRetificacao, crea : crea, anoBase : anoBase ]

//Inicio da montagem do arquivo
file = utils.iniciaArquivo(anoBase)
int sequencial = 1

file = gerarRegistroTipoZero( sequencial, file, param )
sequencial++

file = gerarRegistroTipoUm( sequencial, file, param )
sequencial++

int quantidadeRegistrosTipoDois = 0
for( servidor in selecaoServidores ){
  imprimir 'Servidor ' + servidor.pessoa.nome
  def registro = gerarRegistroTipoDois(sequencial, servidor, file, vinculosRais, anoBase, configuracaoRais)
  file 			= registro.file

  quantidadeRegistrosTipoDois = quantidadeRegistrosTipoDois + ( sequencial == registro.sequencial ? 1 : 0 )

  sequencial 	= registro.sequencial
  sequencial ++

}

def quantidadeRegistrosTipoUm = 1
def prefixoUltimoEstabelecimento = '00'

file = gerarRegistroTipoNove(sequencial, file, prefixoUltimoEstabelecimento, quantidadeRegistrosTipoUm, quantidadeRegistrosTipoDois)

//Gera o resultado (RAIS)
Resultado.arquivo(file)