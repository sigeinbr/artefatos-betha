// fonte dinamica

fonteDados = importar "vdc.fonte.dados"
utils = importar("utilitarios_contabil_cloud")
siaficIdentificacao = utils.siaficIdentificacao()
regexResultadoValidacao = /\[G4\]|\[G7\]|\[SC1\]|\[SC2\]|\[G17\]|\[G23\]|\[G25\]|\[G26\]|\[SC16\]|\[SC19\]|\[SC20\]|\[SC28\]|\[VDC30\]/

def listaInconsistencias = []
def listaResultadoValidacao = []
def titulo = ''
def validacao = ''
def correcao = ''
def detalhamentoListaResultado = ''

def esquema = [
  exercicio: Esquema.numero,
  dataInicial: Esquema.data,
  dataFinal: Esquema.data,
  descricaoLote: Esquema.caracter,
  processo: Esquema.caracter,
  tipoCritica: Esquema.caracter,
  sequencia: Esquema.numero,
  statusValidacao: Esquema.caracter,
  titulo: Esquema.caracter,
  validacao: Esquema.caracter,
  correcao: Esquema.caracter,
  listaInconsistencias: Esquema.lista(Esquema.objeto([descricao: Esquema.caracter,
                                                      valor: Esquema.caracter,
                                                      detalhes: Esquema.caracter])),
  listaResultadoValidacao: Esquema.lista(Esquema.objeto([coluna1: Esquema.caracter,
                                                         coluna2: Esquema.caracter,
                                                         coluna3: Esquema.caracter,
                                                         coluna4: Esquema.caracter,
                                                         coluna5: Esquema.caracter,
                                                         coluna6: Esquema.caracter,
                                                         coluna7: Esquema.caracter,
                                                         coluna8: Esquema.caracter,
                                                         coluna9: Esquema.caracter,
                                                         coluna10: Esquema.caracter])),
  detalhamentoListaResultado : Esquema.caracter,
  siaficIdentificacao : Esquema.caracter
]

normalize = { valor, find = "[@]", replace = "," ->
  return valor.toString().replace(find, replace)    
}

def createList(fileList,leiaute,numCols){
  numCols = numCols - 1
  def lista = [] // lista de dados
  for(ii=1;ii<=fileList.size()-1;ii++){
    line = fileList[ii].split(/\|/)
    def ln = [] // uma linha da lista
    for (i in 0..numCols){
      tentar{
        if(i==0){
          ln = [ (leiaute[i]) : normalize(line[i]?:'')]
        }else{
          ln += [ (leiaute[i]) : normalize(line[i]?:'')]
        }
      }tratar{
        ln += [ (leiaute[i]) : '']
      }
    }
    lista << ln
  }
  return lista
}

identificaValidacaoQuebra = { el ->
  def leiauteListaValidacao = ["coluna1","coluna2","coluna3","coluna4","coluna5","coluna6","coluna7","coluna8","coluna9","coluna10"]
  def rexG4 = /\[G4\]/
  def rexG7 = /\[G7\]/
  def rexSC1 = /\[SC1\]/
  def rexSC2 = /\[SC2\]/
  def rexSC19 = /\[SC19\]/
  def rexSC20 = /\[SC20\]/
  def rexSC28 = /\[SC28\]/
  def rexG17 = /\[G17\]/
  def rexG23 = /\[G23\]/
  def rexG25 = /\[G25\]/
  def rexG26 = /\[G26\]/
  def rexSC16 = /\[SC16\]/
  def rexVDC30 = /\[VDC30\]/ 
  
  if(el =~ rexG4){
    return [
      validacao : el.split(rexG4)[0],
      conteudoLista : createList(el.split(rexG4),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'G4'
    ]
  }else if(el =~ rexG7){
    return [
      validacao : el.split(rexG7)[0],
      conteudoLista : createList(el.split(rexG7),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'G7'
    ]
  }else if(el =~ rexSC1){
    return [
      validacao : el.split(rexSC1)[0],
      conteudoLista : createList(el.split(rexSC1),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'SC1'
    ]
  }else if(el =~ rexSC2){
    return [
      validacao : el.split(rexSC2)[0],
      conteudoLista : createList(el.split(rexSC2),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'SC2'
    ]
  }else if(el =~ rexSC19){
    return [
      validacao : el.split(rexSC19)[0],
      conteudoLista : createList(el.split(rexSC19),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'SC19'
    ]
  }else if(el =~ rexSC20){
    return [
      validacao : el.split(rexSC20)[0],
      conteudoLista : createList(el.split(rexSC20),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'SC20'
    ]
  }else if(el =~ rexSC28){
    return [
      validacao : el.split(rexSC28)[0],
      conteudoLista : createList(el.split(rexSC28),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'SC28'
    ]
  }else if(el =~ rexG17){
    return [
      validacao : el.split(rexG17)[0],
      conteudoLista : createList(el.split(rexG17),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'G17'
    ]
  }else if(el =~ rexG23){
    return [
      validacao : el.split(rexG23)[0],
      conteudoLista : createList(el.split(rexG23),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'G23'
    ]
  }else if(el =~ rexG25){
    return [
      validacao : el.split(rexG25)[0],
      conteudoLista : createList(el.split(rexG25),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'G25'
    ]
  }else if(el =~ rexG26){
    return [
      validacao : el.split(rexG26)[0],
      conteudoLista : createList(el.split(rexG26),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'G26'
    ]
  }else if(el =~ rexSC16){
    return [
      validacao : el.split(rexSC16)[0],
      conteudoLista : createList(el.split(rexSC16),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'SC16'
    ]
  }else if(el =~ rexVDC30){ 
    return [
      validacao : el.split(rexVDC30)[0],
      conteudoLista : createList(el.split(rexVDC30),leiauteListaValidacao,leiauteListaValidacao.size()),
      detalhamentoListaResultado : 'VDC30'
    ]
  }else{
    return false
  }
}

def ativoDinamico = Dados.dinamico.v2.novo(esquema)
def registroValidacaoExecucaoItem = fonteDados.validacaoExecucaoItem().busca(campos: "exercicio(ano), validacaoExecucao(dataInicial, dataFinal), validacaoLote(descricao, processo), validacaoLoteItem(tipoCritica, sequencia), statusValidacao, logsExecucao",
                                                                             criterio: "id = $parametros.idValidacaoExecucaoItem.valor",
                                                                             primeiro: true)
// imprimir "registroValidacaoExecucaoItem : ${registroValidacaoExecucaoItem}"
registroValidacaoExecucaoItem.logsExecucao.each {
  json = JSON.ler(it.toString())
  if (!titulo) {
    titulo = normalize(json.titulo)
  }
  
  if (!validacao) {
    validacao = json.validacao
    if(validacao =~ regexResultadoValidacao){ // verifica se deve existir lista dentro do  "Resultado da Validação"
      result = identificaValidacaoQuebra(validacao)
      if(result){
        validacao = normalize(result.validacao)
        listaResultadoValidacao = result.conteudoLista
        detalhamentoListaResultado = result.detalhamentoListaResultado
        // result.conteudoLista.each{imprimir it }
      }
    }else{
      validacao = normalize(normalize(json.validacao),'[#]','\n')
    }
  }
  
  if (!correcao) {
    correcao = normalize(normalize(json.correcao),'[#]','<br/>')
  }
  
  listaInconsistencias << [descricao: json.nomeCampoDescricao.concat(": ").concat(normalize(json.descricao)),
                           valor: json.nomeCampoValor.concat(": ").concat(normalize(json.valor.toString())),
                           detalhes: normalize(normalize(json.detalhes), "[@@]", "\r\n")]
}

def conteudo = [
  exercicio: registroValidacaoExecucaoItem.exercicio.ano,
  dataInicial: registroValidacaoExecucaoItem.validacaoExecucao.dataInicial,
  dataFinal: registroValidacaoExecucaoItem.validacaoExecucao.dataFinal,
  descricaoLote: registroValidacaoExecucaoItem.validacaoLote.descricao,
  processo: registroValidacaoExecucaoItem.validacaoLote.processo,
  tipoCritica: registroValidacaoExecucaoItem.validacaoLoteItem.tipoCritica,
  sequencia: registroValidacaoExecucaoItem.validacaoLoteItem.sequencia,
  statusValidacao: registroValidacaoExecucaoItem.statusValidacao,
  titulo: titulo,
  validacao: validacao,
  correcao: correcao,
  listaInconsistencias: listaInconsistencias,
  listaResultadoValidacao : listaResultadoValidacao,
  detalhamentoListaResultado : detalhamentoListaResultado,
  siaficIdentificacao: siaficIdentificacao
]

//imprimir JSON.escrever(conteudo)

ativoDinamico.inserirLinha(conteudo)

return ativoDinamico