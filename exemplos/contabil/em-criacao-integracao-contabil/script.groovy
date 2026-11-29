/*
criar script para ser executado ao meio dia de todo dia para criar no contábil uma diária para cada viagem com rota do frotas

se basear em um campo adicional "integrado" S/N

criar uma crítica que impeça que uma pessoa possa editar ou excluir uma viagem com integrado = S [uma vez que fique marcado como integrado, não tem volta]

o primeiro script deve atualizar "integrado" para S, o valor padrão é N [V]

comparar o municipio achado com os municipios do contábil, se não achar um município equivalente emitir um erro avisando que na origem OU destino da rota "X" não possui um município válido [V]

criar um relatório que traga as rotas que o endereço não possui equivalencia no contábil

o endereço normal do mapa não tem muito padrão na terminação, pode ser "cidade - UF" ou "cidade, UF"
descobrir mais padrões, até agora só achei estes, analisar rotas das entidades e ver se todas estão nos padrões [V]

olhar as rotas que tem em uso nas entidades e ver como elas se saem no script, usar as entidades que já temos [V]

criar parâmetro para agrupar ou não as diárias (não agrupar, porque isto impactaria na quantidade que será calculada com base nos dias e também na natureza que pode ser diferente)
criar parâmetro para filtrar pelo motorista [V]
criar parâmetro para escolher as viagens [V]

será uma única diária e cada viagem irá como um destino agrupando por organograma

natureza será preenchida na mão pela cliente e é a natureza quem define o valor
os dias da duração definem a quantidade

ficou decidido que em caso de haver muitas rotas, é pego o destino da mais distante, já que na diária só conta o valor 1 vez por viagem e não por rota
Ex: TARCISIO DE JESUS DA SILVA => 21/09/2026 09:00:12

não tem mesmo como trazer mensagem

testar envio na custom [V]

foi, só tenho que ver se o organograma dos frotas em Itatiaia são os mesmos do Contábil
*/

//parametros
p_entidade_frotas = parametros.p_entidade_frotas.selecionado.valor
p_entidade_contabil = parametros.p_entidade_contabil.selecionado.valor
p_viagens_de = "${parametros.p_viagens_de.valor.format("yyyy-MM-dd")} 00:00:00"
p_viagens_ate = "${parametros.p_viagens_ate.valor.format("yyyy-MM-dd")} 23:59:59"
p_data_diaria = parametros.p_data_diaria.valor
p_motorista = parametros.p_motorista.selecionado.valor
p_viagens = parametros.p_viagens?.selecionados?.valor?:nulo //testar depois
p_finalidade = parametros.p_finalidade?.valor

//variáveis
chaveIntegracao_FROTAS = Variavel.BTH_FROTAS_CHAVE
chaveIntegracao_CONTABIL = Variavel.BTH_CONTABIL_CHAVE

se(!(chaveIntegracao_CONTABIL?:false)){
  suspender("Não existe chave de integração do contábil configurado para esta entidade sob a variável chaveIntegracao_CONTABIL, contate o suporte")
}
se(!(chaveIntegracao_FROTAS?:false)){
  suspender("Não existe chave de integração do frotas configurado para esta entidade sob a variável BTH_FROTAS_CHAVE, contate o suporte")
}

//removendo acento
removerAcentos = { a ->
    return a.expressao(~/[à|á|ã|â]/).substituirPor("a")
            .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
            .expressao(~/[é|ê]/).substituirPor("e")
            .expressao(~/[É|É]/).substituirPor("E")
            .expressao(~/[í|î]/).substituirPor("i")  
            .expressao(~/[Í|Î]/).substituirPor("I")  
            .expressao(~/[õ|ó|ô]/).substituirPor("o")  
            .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
            .expressao(~/[ü|ú|û]/).substituirPor("u")
            .expressao(~/[Ú|Ü|Û]/).substituirPor("U")
            .expressao(~/[ç]/).substituirPor("c")
            .expressao(~/[Ç]/).substituirPor("C")
            .expressao(~/  /).substituirPor(" ")
            .expressao(~/[,|\\|\/\|_||.|!|@|#|$|%|¨|&||^|´|.||:|;|)|(|%|]/).substituirPor("")
}

//montando lista de municípios com id
mapaMun_UF_id = [:]
listaMun_UF = Dados.contabilidade.v1.enderecos.municipios.busca(campos: "id, nome, uf").each{
  cidade_contabil = "${removerAcentos(it.nome)} - $it.uf".toString().minusculo()
  //no contábil Paraty tá escrito Paraty por algum motivo estranho
  cidade_contabil = cidade_contabil == "parati - rj" ? "paraty - rj" : cidade_contabil
  
  mapaMun_UF_id[cidade_contabil] = it.id
}

//trocando nome extenso do estado pela UF
getEstadoUF = { estado ->
  UF = ""
  
  se(estado.size() == 2){
    UF = estado
  }senao{
    switch(removerAcentos(estado.minusculo())){
      case "acre" : UF = "AC"; break;
      case "alagoas" : UF = "AL"; break;
      case "amapa" : UF = "AP"; break;
      case "amazonas" : UF = "AM"; break;
      case "bahia" : UF = "BA"; break;
      case "ceara" : UF = "CE"; break;
      case "distrito federal" : UF = "DF"; break;
      case "espirito santo" : UF = "ES"; break;
      case "goias" : UF = "GO"; break;
      case "maranhao" : UF = "MA"; break;
      case "mato grosso" : UF = "MT"; break;
      case "mato grosso do sul" : UF = "MS"; break;
      case "minas gerais" : UF = "MG"; break;
      case "para" : UF = "PA"; break;
      case "paraiba" : UF = "PB"; break;
      case "parana" : UF = "PR"; break;
      case "pernambuco" : UF = "PE"; break;
      case "piaui" : UF = "PI"; break;
      case "rio de janeiro" : UF = "RJ"; break;
      case "rio grande do norte" : UF = "RN"; break;
      case "rio grande do sul" : UF = "RS"; break;
      case "rondonia" : UF = "RO"; break;
      case "roraima" : UF = "RR"; break;
      case "santa catarina" : UF = "SC"; break;
      case "sao paulo" : UF = "SP"; break;
      case "sergipe" : UF = "SE"; break;
      case "tocantins" : UF = "TO"; break;
    }
  }
  
  return UF
}

busca_municipio_UF = { enderecoBruto ->
  enderecoRefinado = ""
  
  tentar{
    //pegando só o penúltino pedaço e antepenúltimo que são os mais prováveis de ter estado e município
    if(enderecoBruto.split(",").size() > 2){
      enderecoRefinado = "${enderecoBruto.split(",")[-3]} - ${enderecoBruto.split(",")[-2]}"
    }else{
      enderecoRefinado = enderecoBruto.split(",")[-2]
    }
    
    //removendo CEP
    enderecoRefinado = enderecoRefinado.split("-").collect{Numeros.ehNumero(it.trim()) ? "" : it.trim()}.findAll{it?:false}.join(" - ")
    
    //pegando apenas cidade e UF
    enderecoRefinado = "${enderecoRefinado.split("-")[-2].trim()} - ${getEstadoUF(enderecoRefinado.split("-")[-1].trim())}"
  }
  
  return enderecoRefinado
}

destinos = [:]
mapaViagemId = [:]

//busca
fonteCV = Dados.frotas.v1.controlesViagem;
camposCV = "id, dataRegistro, dataChegada, dataSaida, numeroControle, motorista.id, organograma.id, camposAdicionais.padrao.integrado_contabil"
criterioCV = Criterio.onde("entidade.id").igual(Numeros.numero(p_entidade_frotas))
					 .e("motorista.id").igual(Numeros.numero(p_motorista))
					 .e("numeroControle").contidoEm(p_viagens, [delimitador:""])
criterioCV = "$criterioCV and dataRegistro >= '$p_viagens_de' and dataRegistro <= '$p_viagens_ate'"
dadosCV = fonteCV.busca(campos:camposCV, criterio:criterioCV)

// filtrando apenas os que não estão marcados como integrado_contabil = "Sim" ou como "Ainda to editando"

dadosCV = dadosCV.findAll{!(it.camposAdicionais.padrao.integrado_contabil.valor.toString() in ["S","Ed"])}

percorrer(dadosCV){ icv ->
  //buscando rota
  fonteCVR = Dados.frotas.v1.controlesViagem.rotas;
  camposCVR = "rotasTrafego(enderecoChegada, enderecoSaida), distanciaRealizada, diferencaDistancia"
  dadosCVR = fonteCVR.busca(campos:camposCVR, criterio:"controleViagem.id = $icv.id")
  icvr = dadosCVR.max{it.distanciaRealizada + (it.diferencaDistancia*-1)}
  
  se(icvr?:false){
    endereco_origem_bruto = icvr.rotasTrafego.enderecoSaida
    endereco_destino_bruto = icvr.rotasTrafego.enderecoChegada
    municipio_origem_simplificado = busca_municipio_UF(endereco_origem_bruto)
    municipio_destino_simplificado = busca_municipio_UF(endereco_destino_bruto)
    municipio_origem_id = mapaMun_UF_id[removerAcentos(municipio_origem_simplificado.minusculo())]
    municipio_destino_id = mapaMun_UF_id[removerAcentos(municipio_destino_simplificado.minusculo())]
    
    se(!(municipio_origem_id?:false) && (municipio_origem_simplificado?:false)){
      suspender("Não foi encontrado no contábil um município equivalente ao munícipio \"$municipio_origem_simplificado\" da viagem $icv.numeroControle, execute o relatório '' para ver todos os endereços que divergem")
    }
    se(!(municipio_destino_id?:false) && (municipio_destino_simplificado?:false)){
      suspender("Não foi encontrado no contábil um município equivalente ao munícipio \"$municipio_origem_simplificado\" da viagem $icv.numeroControle, execute o relatório '' para ver todos os endereços que divergem")
    }
    
    se(!(municipio_origem_id?:false)){
      suspender("Não foi encontrado no sistema contábil um município válido equivalente para o endereço \"$endereco_origem_bruto\" da viagem $icv.numeroControle, execute o relatório '' para ver todos os endereços que divergem")
    }
    se(!(municipio_destino_id?:false)){
      suspender("Não foi encontrado no sistema contábil um município válido equivalente para o endereço \"$endereco_origem_bruto\" da viagem $icv.numeroControle, execute o relatório '' para ver todos os endereços que divergem")
    }
    
    //inicializando cria uma lista vazia para a chave se for a primeira vez dela no loop
    chave = [
      organogramaId: icv.organograma.id
    ]
    se(!(destinos[chave]?:false)){
      destinos[chave] = []
    }
    
    // adicionando destino para esta chave  
    destinos[chave] << [
      numeroControle: icv.numeroControle,
      conteudo:[
        municipioOrigem: [
          id: municipio_origem_id
        ],
        municipioDestino: [
          id: municipio_destino_id
        ],
        dataPartida: icv.dataSaida.formatar("yyyy-MM-dd"),
        horaPartida: icv.dataSaida.formatar("HH:mm:ss"),
        dataRetorno: icv.dataChegada.formatar("yyyy-MM-dd"),
        horaRetorno: icv.dataChegada.formatar("HH:mm:ss"),
        quantidade: Datas.diferencaDias(icv.dataSaida, icv.dataChegada) + 1,
        valor: 0.01
      ]
    ]
    
    mapaViagemId[icv.numeroControle.toString()] = icv.id
  }
}

dados = []
destinos.each{ k,v ->  
  //buscando id do credor
  fonteMotorista = Dados.frotas.v1.pessoas.funcionarios.motorista;
  criterioMotorista = "id = $p_motorista"
  dadosMotorista = fonteMotorista.busca(campos:"pessoa(cpfCnpj, tipo, nome)", criterio:criterioMotorista, primeiro:true)
  credorId = 0
  
  se(dadosMotorista.pessoa.tipo == "FISICA"){
    fonteCredores = Dados.contabilidade.v1.credores;
    criterioCredores = "credorFisica.pessoaFisica.cpf = '$dadosMotorista.pessoa.cpfCnpj'"
    credorId = fonteCredores.busca(campos: "id", criterio:criterioCredores, primeiro:true)?.id?:nulo  
  }
  se(dadosMotorista.pessoa.tipo == "JURIDICA"){
    fonteCredores = Dados.contabilidade.v1.credores;
    criterioCredores = "credorJuridica.pessoaJuridica.cnpj = '$dadosMotorista.pessoa.cpfCnpj'"
    credorId = fonteCredores.busca(campos: "id", criterio:criterioCredores, primeiro:true)?.id?:nulo  
  }
  
  se(!(credorId?:false)){
    suspender("Não foi encontrado no contábil o credor \"$dadosMotorista.pessoa.nome\" com o CPF/CNPJ $dadosMotorista.pessoa.cpfCnpj")
  }
  
  // preenchendo corpo do envio
  dado = [[
    idIntegracao: v.collect{it.numeroControle}.join("a"),
    content: [
      exercicio: p_data_diaria.ano,
      data: p_data_diaria.formatar("yyyy-MM-dd"),
      credor: [
        id: credorId
      ],
      organograma: [
        id: k.organogramaId
      ],
      finalidade: p_finalidade,
      destinos: v.collect{it.conteudo}
    ]
  ]]
  
  //enviando dados
  urlEnvio = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/diarias"
  requisicaoEnvio = Http.servico(urlEnvio).chaveIntegracao(chaveIntegracao_CONTABIL)
  requisicaoEnvio = requisicaoEnvio.POST(JSON.escrever(dado), Http.JSON)
  
  se(!(requisicaoEnvio.codigo() in 200..205)){
    suspender("ERRO NO ENVIO DOS DADOS: ${requisicaoEnvio.codigo()} => ${requisicaoEnvio.conteudo()}")
  }senao{    
    statusLote = "AGUARDANDO_EXECUCAO"
    requisicaoBuscaLote = [:]
    percorrer(enquanto:{statusLote == "AGUARDANDO_EXECUCAO"}){
      esperar(1.segundo)
      
      urlBuscaLote = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lotes/${JSON.ler(requisicaoEnvio.conteudo()).idLote}"
      requisicaoBuscaLote = Http.servico(urlBuscaLote).chaveIntegracao(chaveIntegracao_CONTABIL)
      requisicaoBuscaLote = requisicaoBuscaLote.GET()
      
      se(!(requisicaoBuscaLote.codigo() in 200..205)){
        suspender("ERRO AO CHECAR O STATUS DO ENVIO RELACIONADO ÀS VIAGENS ${dado.collect{it.numeroControle.replace("a",", ")}}, VERIFIQUE NO CONTÁBIL SE FORAM CRIADAS AS DIÁRIAS E SE SIM AJUSTE NAS VIAGENS O CAMPO ADICIONAL \"Já integrado com o contábil\" PARA \"Sim\" PARA EVITAR DUPLICAÇÃO NA PRÓXIMA INTEGRAÇÃO")
      }senao{
        statusLote = JSON.ler(requisicaoBuscaLote.conteudo()).status
      }
    }
    
    ha_erros = []
    percorrer(JSON.ler(requisicaoBuscaLote.conteudo()).retorno){ ret ->
      //atualizando o campo adicional "Já integrado com o contábil" para evitar que na próxima execução as mesmas viagens sejam enviadas de novo
      se(ret.status == "SUCESSO"){
        // pegando os ids das viagens que foram combinadas para gerar esta diária
        percorrer(ret.idIntegracao.split("a")){ numViagem ->
          imprimir "numViagem: $numViagem"
          
          idViagem = mapaViagemId[numViagem.toString()]
          dadoPATCH = [
            integrado_contabil: "S"
          ]
          
          urlPatch = "https://services.frotas.betha.cloud/frotas-services/api/controle-viagem/adicionais/$idViagem"
          requisicaoPatchViagem = Http.servico(urlPatch).chaveIntegracao(chaveIntegracao_FROTAS)
          requisicaoPatchViagem = requisicaoPatchViagem.PATCH(JSON.escrever(dadoPATCH), Http.JSON)
          
          se(!(requisicaoPatchViagem.codigo() in 200..205)){
            suspender("ERRO AO ATUALIZAR O CAMPO ADICIONAL \"Já integrado com o contábil\" DA VIAGEM Nº $numViagem, VÁ ATÉ O FROTAS E ATUALIZE O CAMPO MANUALMENTE PARA \"Sim\" PARA EVITAR DUPLICAÇÃO NA PRÓXIMA INTEGRAÇÃO")
          }
        }
      }senao{
        ha_erros << ret.idIntegracao
      }
    }
  }
}


/*
[PRÉ-VALIDAÇÃO] Integração contábil

- trazer quais diárias em tal período não foram integradas, avisando que pode ser falso-positivo e se for é necessário editar manualmente o campo para "Sim"
- trazer quais motoristas do frotas em uso nas diárias de tal período não possuem credores no contábil
- trazer quais endereços não possuem municípios equivalentes no contábil

*/


/*
PADRÕES DE NOME DE MUNICÍPIO E ESTADO DENTRO DO ENDEREÇO

M,E,P
...,M - E, P
M - E, P
M.split("-")[-1], E, P
M - E, CEP, P
*/