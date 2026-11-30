//CRIAÇÃO POR pedro.correa PARA CUMPRIMENTO DO DEV-244
//ALTERACAO POR neemiasfer PARA CORRIGIR UM PROBLEMA DE ERRO NA MODEL QUANDO ENVIA OS ITENS DE FERIASMES, CONFORME OS REMOVE ABAIXO. DEV-451, DEV-455
//ALTERADO POR pedro.correa PARA CUMPRIMENTO DO DEV-468

url = "https://pessoal.betha.cloud/service-layer/v1/api/configuracao-evento?limit=500"
urlHist = "https://pessoal.betha.cloud/service-layer/v1/api/historico-configuracao-evento"
token = parametros.token.valor
se(!token.minusculo.expressao(~/bearer/).encontrouPadrao()){
  token = "Bearer $token"
}
imprimir "Token: $token"
eventos = parametros.evento.selecionados?:[]
eventosConvertidos = []

//DESATIVADO = FALSE, ENVIARAOESOCIAL = TRUE
//OPERAÇÃO: APENAS EDITAR E INCLUIR
//TROCAR TODOS OS CAMPOS DE INCIDENCIA DO PRINCIPAL E REPLICAR NOS HISTORICOS ANTERIORES
//REFATORAR PARA QUE SEJA FEITO O PUT DE UM HISTORICO DE CADA VEZ
//REFATORAÇÃO PARA PERMITIR QUE SEJA POSSÍVEL ESCOLHER O EVENTO E PARA QUE O TOKEN VIRE PARAMETRO

servico = Http.servico(url).cabecalho('Authorization', "$token")
resultado = servico.GET().json()

percorrer(eventos){ev ->
  eventosConvertidos.push(Numeros.numero("$ev"))
}

se(!resultado.content){
  imprimir "Erro ao puxar o dados para verificação, talvez o token esteja errado"
}senao{
  percorrer(resultado.content){ i ->
    
    se(eventosConvertidos.size != 0){
      se(!(Numeros.numero("$i.id") in eventosConvertidos)){
        imprimir "Evento $i.codigo pulado - $i.id - $eventos"
        continuar()
      }
    }
    
    se(i.enviaEsocial == true && i.desabilitado == false){
      percorrer(i.historicos){ hist ->
        hist << [incidenciaPrevidenciaSocial: i.incidenciaPrevidenciaSocial]
        hist << [tipoProcessoPrevidenciaSocial: i.tipoProcessoPrevidenciaSocial]
        hist << [numeroProcessoPrevidenciaSocial: i.numeroProcessoPrevidenciaSocial]
        hist << [extensaoDecisaoPrevidenciaSocial: i.extensaoDecisaoPrevidenciaSocial]
        hist << [incicativoSuspensaoPrevidenciaSocial: i.incicativoSuspensaoPrevidenciaSocial]
        
        hist << [incidenciaIrrf: i.incidenciaIrrf]
        hist << [numeroProcessoIrrf: i.numeroProcessoIrrf]
        hist << [incicativoSuspensaoIrrf: i.incicativoSuspensaoIrrf]
        
        hist << [incidenciaFgts: i.incidenciaFgts]
        hist << [numeroProcessoFgts: i.numeroProcessoFgts]
        
        hist << [incidenciaContribuicaoSindicalLaboral: i.incidenciaContribuicaoSindicalLaboral]
        hist << [numeroProcessoContribuicaoSindicalLaboral: i.numeroProcessoContribuicaoSindicalLaboral]
        
        hist << [incidenciaRpps: i.incidenciaRpps]
        hist << [naturezaRubrica: i.naturezaRubrica]
        
        hist << [incidenciaRpps: i.incidenciaRpps]
        hist.remove("descricaoRubrica")
        hist.remove("descricaoRubricaFeriasMes")
        hist.remove("incidenciaPrevidenciaSocialFeriasMes")
        hist.remove("tipoProcessoPrevidenciaSocialFeriasMes")
        hist.remove("numeroProcessoPrevidenciaSocialFeriasMes")
        hist.remove("extensaoDecisaoPrevidenciaSocialFeriasMes")
        hist.remove("indicativoSuspensaoPrevidenciaSocialFeriasMes")
        hist.remove("incidenciaIrrfFeriasMes")
        hist.remove("numeroProcessoIrrfFeriasMes")
        hist.remove("indicativoSuspensaoIrrfFeriasMes")
        hist.remove("incidenciaFgtsFeriasMes")
        hist.remove("numeroProcessoFgtsFeriasMes")
        hist.remove("incidenciaContribuicaoSindicalLaboralFeriasMes")
        hist.remove("incidenciaRppsFeriasMes")
        hist.remove("numeroProcessoContribuicaoSindicalLaboralFeriasMes")
        
        dadosHist = [[
          idGerado: "$hist.id",
          conteudo:hist
        ]]
        
        dados = JSON.escrever(dadosHist)
        //imprimir "Dados enviados: $dados"
        servicoPut = Http.servico(urlHist).cabecalho('Authorization', "Bearer $token")
        idPost = servicoPut.PUT(dados, Http.JSON).json()
        
        imprimir "Evento: $i.id, historico: $hist.id, $idPost"
      }
    }
  }
}
