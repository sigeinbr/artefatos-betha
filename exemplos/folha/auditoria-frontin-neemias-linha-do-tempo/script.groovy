url_principal = "https://plataforma-auditoria.betha.cloud/auditoria/api/records"
auth= 'Bearer <REDIGIDO>'
user_access = '<REDIGIDO>' 
app_context = 'eyJBUFBfU1lTVEVNIjozM30=' //RESENDE

idMatricula = '15521118'
dataInicial = Datas.data(2024,2,28)//parametros.dataInicial.valor
dataFinal = Datas.data(2024,2,28)//parametros.dataFinal.valor

dataInicial = Datas.data(dataInicial.ano, dataInicial.mes, dataInicial.dia).formatar("yyyy-MM-dd") + "T00:00:00.000"
dataFinal = Datas.data(dataFinal.ano, dataFinal.mes, dataFinal.dia).formatar("yyyy-MM-dd") + "T23:59:59.999"

limit = 100
offset = 0
hasNext = true

arquivo = Arquivo.novo("auditoria.csv", "csv", [delimitador: ";"])
imprimirArquivo = false
while(hasNext){
  //urlExcluir = "https://plataforma-auditoria.betha.cloud/auditoria/api/logs/projections/list?filter=(acao+%3D+3)+and+(dateTime+%3E%3D+$dataInicial)+and+(dateTime+%3C%3D+$dataFinal)&limit=$limit&offset=$offset&sort=dateTime+desc"
  //urlCriar = "https://plataforma-auditoria.betha.cloud/auditoria/api/logs/projections/list?filter=(acao+%3D+2)+and+(origem+%3D+5)+and+(dateTime+%3E%3D+$dataInicial)+and+(dateTime+%3C%3D+$dataFinal)&limit=$limit&offset=$offset&sort=dateTime+desc"
  //urlTodos = "https://plataforma-auditoria.betha.cloud/auditoria/api/logs/projections/list?filter=(dateTime+%3E%3D+$dataInicial)+and+(dateTime+%3C%3D+$dataFinal)&limit=$limit&offset=$offset&sort=dateTime+desc"
  //urlTodos = "https://plataforma-auditoria.betha.cloud/auditoria/api/logs/projections/list?filter=(tipo+%3D+%22U%22+or+tipo+%3D+%22O%22)+and+(acao+%3D+2+or+acao+%3D+3+or+acao+%3D+64)+and+(origem+%3D+19110)+and+(dateTime+%3E%3D+$dataInicial)+and+(dateTime+%3C%3D+$dataFinal)&limit=$limit&offset=$offset&sort=dateTime+desc"
  urlTodos = "https://plataforma-auditoria.betha.cloud/auditoria/api/logs/projections/list?filter=(dateTime+%3E%3D+$dataInicial)+and+(dateTime+%3C%3D+$dataFinal)&limit=$limit&offset=$offset&sort=dateTime+desc"
  resultado = Http.servico(urlTodos).
    cabecalho("authorization", auth).
    cabecalho("user-access", user_access).
    cabecalho("app-context", app_context).
    GET().json()
  
  imprimir "resultado: $resultado"
  hasNext = resultado.hasNext
  offset += limit
  
  percorrer(resultado.content){ c->
    //imprimir "c:$c"
    idLinhaTempo = c.id
    actionDescription = c?.actionDescription?:""
    actionId = c.actionId
    dateTimeC= c.dateTime
    recordTypeDescription= c.recordTypeDescription?:""
    userId = c.userId
    userName = c.userName
    
    imprimir "idLinhaTempo: $idLinhaTempo; dateTimeC: $dateTimeC"
    
    resultadoLog = Http.servico("https://plataforma-auditoria.betha.cloud/auditoria/api/logs/$idLinhaTempo").
      cabecalho("authorization", auth).
      cabecalho("user-access", user_access).
      cabecalho("app-context", app_context).
      GET().json()
    //imprimir "resultadoLog: $resultadoLog"
    metaId = resultadoLog?.recordType?.recordMetadataId?:""
    recordPatchId = resultadoLog?.recordPatchId?:""
    actionDescricao = resultadoLog?.actionId?.descricao?:""
    //imprimir "metaId: $metaId; recordpatch: $recordPatchId"
    meta = Http.servico("https://plataforma-auditoria.betha.cloud/auditoria/api/metadata/$metaId").
      cabecalho("authorization", auth).
      cabecalho("user-access", user_access).
      cabecalho("app-context", app_context).
      GET().json()
    //imprimir "meta: $meta.description"
    description = "" //meta?.description?.toString()?:""
    if(description in ["", "Afastamento", "FolhaEvent"]){
      url_metadados = "https://plataforma-auditoria.betha.cloud/auditoria/api/record-patches/$recordPatchId?recordMetadataId=$metaId"
      //imprimir "url metadados: $url_metadados"
      metadados = Http.servico(url_metadados).
        cabecalho("authorization", auth).
        cabecalho("user-access", user_access).
        cabecalho("app-context", app_context).
        GET().json()
      imprimir "metadados: $metadados"
      matriculaMetaOld = metadados?.oldValue?.matricula?.toString()?:""
      matriculaMetaNew = metadados?.newValue?.matricula?.toString()?:""
      imprimir "matriculaMetaOld: $matriculaMetaOld; matriculaMetaNew: $matriculaMetaNew"
      if(matriculaMetaOld == idMatricula || matriculaMetaNew == idMatricula){
        arquivo.escrever("NEW;$idLinhaTempo;userId: $userId; userName: $userName; $description;$actionDescricao;$dateTimeC;$recordTypeDescription;"+metadados.newValue.toString().substituir(",",";"));
        arquivo.novaLinha()
        arquivo.escrever("OLD;$idLinhaTempo;userId: $userId; userName: $userName; $description;$actionDescricao;$dateTimeC;$recordTypeDescription;"+metadados.oldValue.toString().substituir(",",";"));
        arquivo.novaLinha()
        imprimir "valoresold: $metadados.oldValue"
        imprimir "valoresnew: $metadados.newValue"
        imprimirArquivo = true 
      }
    }  
    
  }
  //suspender ""
}
if(imprimirArquivo == true){
  Resultado.arquivo(arquivo)
}