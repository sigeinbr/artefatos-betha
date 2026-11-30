//Desenvolvido por André Brunelli em 10/03/2021 : #FOL-22887 LAYOUT PARA GERAÇÃO DO ARQUIVO DE DECLARAÇÃO GDRAIS Genérico 1976-2019
//http://www.rais.gov.br/sitio/rais_ftp/LayoutGenerico1976-2019.pdf
//Atualizado por Maicon Alano em 17/03/2021 : #FOL-34054


def dadosSelecaoServidores = importar("rais_selecao_servidores")
def utils = importar("rais_utils")

def gerarRegistroTipoZero = importar("registro_tipo_0_generico").gerarRegistroTipoZero
def gerarRegistroTipoUm = importar("rais_registro_tipo_1_generico").gerarRegistroTipoUm
def gerarRegistroTipoDois = importar("rais_registro_tipo_2_generico").gerarRegistroTipoDois
def gerarRegistroTipoNove = importar("rais_registro_tipo_9_generico").gerarRegistroTipoNove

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