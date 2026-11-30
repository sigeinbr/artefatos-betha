/**
* Especificações:
* O arquivo de importação pode estar em qualquer formato de texto (txt, csv)
* O arquivo pode usar coordendas ou delimitador
* O arquivo deve ter pelo menos as informações : Competência , Código da matrícula, Código do evento e Valor
* Quando não houver Competência final será considerada somente uma competência (inicial e final)
* Quando o arquivo for dividido por delimitador informe as posições de cada tipo de registro
* Quando o arquivo for dividido por coordenadas informe o intervalo (inicio - fim) de cada tipo de registro. ex.: 1-5 : do campo 1 ao 5
*/

imprimir "Iniciando leitura do arquivo de importação de variáveis selecionado..."

lancamentoEvento = Dados.folha.v2.lancamentoEvento

def utils = importar('importacao_lancamento_evento_utils')
def enviar = importar('importacao_lancamento_evento').enviar

def lote = []
def dataHora = Datas.hoje().formatar('dd/MM/yyyy')

def paramTipoProcessamento = parametros.tipoProcessamento.selecionado.toString()
def paramsubTipoProcessamento = parametros.subTipoProcessamento.selecionado.toString()
def tipoPosicao = parametros.tipoPosicao.selecionado.toString()
def delimitador = parametros.delimitador.valor.toString()
def tipoSeparadorDecimal = parametros.separadorValor.selecionado.toString()
def formatoCompetencia = parametros.formatoCompetencia.selecionado.toString()
def pularPrimeiraLinha = parametros.pularPrimeiraLinha.selecionado.toString().toBoolean()

def arquivo = Arquivo.ler(parametros.arquivo.valor, 'csv', [encoding: 'iso-8859-1'] )
if (pularPrimeiraLinha) {
  arquivo.pularLinhas(1)
}

arquivoRetorno = Arquivo.novo('retorno.csv', 'csv')
cabecalhoRetorno = ['Matrícula', 'Valor Importado',  'Situação Envio', 'Motivo']
arquivoRetorno.escrever(cabecalhoRetorno.join(';'))

while (arquivo.contemProximaLinha()) {
  def posicoes
  def coordenadas
  def conteudo
  def numeroMatricula
  def codigoEvento
  
  def getObservacao = { registro, posicaoObservacao, tipo ->
    imprimir "registro: " + registro
    imprimir "tipo: " + tipo
    
    if (posicaoObservacao == null || registro.size() < posicaoObservacao.toInteger()) return "Lançamento importado em ${dataHora}".toString()
    if (tipo == 'DELIMITADOR') {
      return registro.getAt(posicaoObservacao.toInteger().minus(1))
    }
    return registro.substring(posicaoObservacao.first().toInteger().minus(1), posicaoObservacao.last().toInteger())
  }
  
  if (tipoPosicao == 'DELIMITADOR') {
    posicoes = [
      codigoEvento      : parametros.codigoEvento.valor.toInteger(),
      codigoMatricula   : parametros.codigoMatricula.valor.toInteger(),
      contratoMatricula : parametros.contratoMatricula.valor ? parametros.contratoMatricula.valor.toInteger() : '',
      competenciaInicial: 0,//parametros.competenciaInicial.valor.toInteger(),
      competenciaFinal  : 0,//parametros.competenciaFinal.valor ? parametros.competenciaFinal.valor.toInteger() : parametros.competenciaInicial.valor.toInteger() ,
      valor             : parametros.valor.valor.toInteger(),
      observacao        : parametros.observacao.valor ? parametros.observacao.valor : null
    ]
    
    def registro = arquivo.lerLinha().split(delimitador)
    
    codigoEvento = registro.getAt(posicoes.codigoEvento.minus(1))    
    numeroMatricula = registro.getAt(posicoes.codigoMatricula.minus(1))
    contratoMatricula = parametros.contratoMatricula.valor ? registro.getAt(posicoes.contratoMatricula.minus(1)) : ''
    
    imprimir "codigoEvento: " + codigoEvento
    imprimir "numeroMatricula: " + numeroMatricula
    imprimir "contratoMatricula: " + contratoMatricula
    
    
    conteudo = [
      competenciaInicial  : parametros.competenciaInicial.valor.formatar("yyyy-MM"),//utils.getCompetencia(registro.getAt(posicoes.competenciaInicial.minus(1)), formatoCompetencia),
      competenciaFinal    : parametros.competenciaFinal.valor ? parametros.competenciaFinal.valor.formatar("YYYY-MM") : parametros.competenciaInicial.valor.formatar("YYYY-MM"), //utils.getCompetencia(registro.getAt(posicoes.competenciaFinal.minus(1)) , formatoCompetencia),
      codigoMatricula     : numeroMatricula,
      numeroContrato	  : contratoMatricula,
      codigoEvento        : codigoEvento,
      valor               : utils.getValor(registro.getAt(posicoes.valor.minus(1)), tipoSeparadorDecimal),
      tipoProcessamento   : paramTipoProcessamento,
      subTipoProcessamento: paramsubTipoProcessamento,
      observacao          : getObservacao(registro, posicoes.observacao, tipoPosicao)
    ]
    
  } else {
    coordenadas = [
      codigoEvento      : parametros.codigoEvento.valor.split('-'),
      codigoMatricula   : parametros.codigoMatricula.valor.split('-'),
      numeroContrato 	: parametros.contratoMatricula.valor.split('-'), 
      competenciaInicial: parametros.competenciaInicial.valor.split('-'),
      competenciaFinal  : parametros.competenciaFinal.valor ? parametros.competenciaFinal.valor.split('-') : parametros.competenciaInicial.valor.split('-'),
      valor             : parametros.valor.valor.split('-'),
      observacao        : parametros.observacao.valor ? parametros.observacao.valor.split('-') : null
    ]
    
    def registro = arquivo.lerLinha()
    
    codigoEvento = registro.substring(coordenadas.codigoEvento.first().toInteger().minus(1), coordenadas.codigoEvento.last().toInteger())
    numeroMatricula = registro.substring(coordenadas.codigoMatricula.first().toInteger().minus(1), coordenadas.codigoMatricula.last().toInteger())
    contratoMatricula =  registro.substring(coordenadas.numeroContrato.first().toInteger().minus(1), coordenadas.numeroContrato.last().toInteger())
    
    conteudo = [
      competenciaInicial  : utils.getCompetencia(registro.substring(coordenadas.competenciaInicial.first().toInteger().minus(1), coordenadas.competenciaInicial.last().toInteger()), formatoCompetencia),
      competenciaFinal    : utils.getCompetencia(registro.substring(coordenadas.competenciaFinal.first().toInteger().minus(1), coordenadas.competenciaFinal.last().toInteger()), formatoCompetencia),
      codigoMatricula     : numeroMatricula.toString(),
      numeroContrato      : codigoMatricula.toString(),
      codigoEvento        : codigoEvento,
      tipoProcessamento   : paramTipoProcessamento,
      subTipoProcessamento: paramsubTipoProcessamento,
      valor               : utils.getValor(registro.substring(coordenadas.valor.first().toInteger().minus(1), coordenadas.valor.last().toInteger()), tipoSeparadorDecimal),
      observacao          : getObservacao(registro, coordenadas.observacao, tipoPosicao)
    ]
  }
  
  arquivoRetorno.novaLinha()
  //Importa o lançamento de evento. Caso a matrícula, código do evento ou outra informação esteja inconsistente, o retorno cairá na exceção. 
  try {   
    imprimir "Efetuando lançamento do evento ${codigoEvento} para a matrícula ${numeroMatricula} com o valor '${conteudo.valor}'. Competência inicial: ${conteudo.competenciaInicial} | Competência final: ${conteudo.competenciaFinal}."
    
    lancamento = lancamentoEvento.importa(conteudo: conteudo)
    
    arquivoRetorno.escrever("${numeroMatricula};${conteudo.valor};Sucesso")
    
    imprimir "Lançamento efetuado com sucesso!\nBuscando a próxima importação, caso exista..."
    imprimir "--------------------------------------------------------"
  } catch (Exception e) {
    
    arquivoRetorno.escrever("${numeroMatricula};${conteudo.valor};Erro;${e}")
    
    imprimir "Não foi possível importar o lançamento da matrícula. Observe abaixo o motivo do erro e verifique o arquivo de importação."
    imprimir "Motivo: ${e}\nBuscando a próxima importação, caso exista..."
    imprimir "--------------------------------------------------------"
  }
}

imprimir "---------------------FIM-----------------------------------"
imprimir "Leitura do arquivo de importação finalizada."

Resultado.arquivo(arquivoRetorno)