utilitarios = importar "utilitarios_contabil_cloud" 

tipos = importar "vdc.tipos"

def resolver = { params -> 
  def userParams = [exercicio: params.exercicio.valor,
                    entidadeId: params?.entidade?.valor?:contextoExecucao.idEntidade,
                    dataInicial: Datas.formatar(params.dataInicial.valor, 'yyyy-MM-dd'),
                    dataFinal: Datas.formatar(params.dataFinal.valor, 'yyyy-MM-dd')]
  
  def planoContasId = utilitarios.getPlanoContas(userParams.entidadeId, userParams.exercicio)
  
  userParams << [planoContasId: planoContasId]
  
  if (params.imprimir) {
    println "PARÂMETROS DE EXECUÇÃO DO SCRIPT\nExercício: $userParams.exercicio\nEntidade: $userParams.entidadeId\nData inicial: $userParams.dataInicial\nData final: $userParams.dataFinal\nPlano de contas: $userParams.planoContasId"
  }
  
  return userParams
}

def anexar = { params ->
  
  def contemInconsistencias = {
    if (params.inconsistencias) {
      return params.inconsistencias.size() > 0
    }
    return false
  }
  
  def criaJson = {
    json = Arquivo.novo('Resultado.json', 'txt')
    json.escrever('{"sucessoValidacao": '.concat(contemInconsistencias() ? "false" : "true").toString().concat(', "relatorio": "Relatorio.csv"}'))
    Resultado.arquivo(json)
  }      
  
  def normalize = { valor, find = ",", replace = "[@]" ->
    return valor.replace(find, replace)    
  }
  
  def removerQuebraLinha = { valor ->
    return valor ? valor.replace("\r\n", "[@@]").replace("\r", "[@@]").replace("\n", "[@@]") : valor
  }
  
  def criaCSV = { 
    csv = Arquivo.novo('Relatorio.csv', 'csv', [encoding: 'UTF-8'])  
    csv.escrever('titulo')
    csv.escrever('validacao')
    csv.escrever('correcao')
    csv.escrever('descricao')
    csv.escrever('valor')  
    csv.escrever('detalhes')
    csv.escrever('nomeCampoDescricao')
    csv.escrever('nomeCampoValor')
    csv.novaLinha()  
    
    params.inconsistencias.each {
      csv.escrever(normalize(params.titulo))
      csv.escrever(normalize(params.validacao))
      csv.escrever(params.correcao ? normalize(params.correcao) : "Não definida")
      csv.escrever(it.descricao ? normalize(it.descricao) : it.keySet()[0])
      csv.escrever(it.valor ? normalize(it.valor.toString().concat(" ")) : it.values()[0])
      
      def detalhes = it.detalhes  
      ? tipos.isMapa(it.detalhes)
      ? normalize(it.detalhes.collect { "$it.key: $it.value" }.join("[@@]"))
      : it.detalhes
      : "Sem detalhes"
      
      csv.escrever(removerQuebraLinha(detalhes))
      csv.escrever(params.nomeCampoDescricao ?: "Descrição")
      csv.escrever(params.nomeCampoValor ?: "Valor")
      csv.novaLinha()  
    }      
    Resultado.arquivo(csv)
  }
  
  criaJson()
  criaCSV()
}

Scripts.exportar(
  resolver: resolver,
  anexar: anexar
)
