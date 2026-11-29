//PARAMETROS
exercicio = 2019
token = parametros.token.valor
//token = "Bearer <REDIGIDO>"
idPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = ${contextoExecucao.idEntidade} and exercicio.ano = $exercicio",
                campos: "configuracao.id",primeiro : true).configuracao?.id?:null;
/*fonteContasContabeis = Dados.contabilidade.v1.contaContabil.busca(campos : "id, mascara, descricao,camposAdicionais.padrao.conta_stn" ,
                                                                  criterio  : "configuracao.id = $idPlanoContas and id = 309426")*/
fonteContasContabeis = Dados.contabilidade.v1.contaContabil.busca(campos : "id, mascara, descricao,camposAdicionais.padrao.conta_stn" ,
                                                                  criterio  : "configuracao.id = $idPlanoContas")
newMap = [:]
for(fonte in fonteContasContabeis){
    contaSTN = fonte.camposAdicionais?.padrao?.conta_stn?:null
    if(!contaSTN) continue;
    imprimir fonte
    if(!newMap[fonte.mascara]){
        newMap[fonte.mascara] = [camposAdicional : contaSTN]
    }else{
        continue;
    }
}

exercicio = 2020
idPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = ${contextoExecucao.idEntidade} and exercicio.ano = $exercicio",
                campos: "configuracao.id",primeiro : true).configuracao?.id?:null;

for(pag in newMap.keySet().collate(50)){
  JSONenvio = []
  criterioFonte = "configuracao.id = $idPlanoContas and mascara in (${"'".concat(pag.join("','")).concat("'")})"  
  fonteContasContabeis = Dados.contabilidade.v1.contaContabil.busca(campos : "mascara,id,descricao,funcao,dataVigenciaInicial,dataVigenciaFinal,tipo" ,
                                                                    criterio  : criterioFonte)
  count = 0
  for(fonte in fonteContasContabeis){
    if(!newMap[fonte.mascara]) continue;
    count++
    camposAD = []
    camposAD << [variavel : "conta_stn", valor : newMap[fonte.mascara].camposAdicional ]
    array = [
        idIntegracao : String.valueOf(count) ,
        idGerado : [
          id : fonte.id
        ],
        content : [
          configuracao : [
            id : Integer.valueOf(String.valueOf(idPlanoContas))
          ],
          mascara : fonte.mascara ,
          descricao : fonte.descricao ,
          tipo : fonte.tipo ,
          funcao : fonte?.funcao?:"." ,
          dataVigenciaInicial : '2020-01-01' ,
          dataVigenciaFinal : '2020-12-31',
          camposAdicionais : camposAD
        ]
    ]
    JSONenvio << array
  }    
  imprimir  JSONenvio
  API = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/contas-contabeis"
  servico = Http.servico(API)
      //.cabecalho('Authorization' , tokenDiretoria)
      .cabecalho('Authorization' , token)
      .PUT(JSONenvio,Http.JSON)
  imprimir servico.conteudo()
  imprimir "---------------------------------------------"
}

