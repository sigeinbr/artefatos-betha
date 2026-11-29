//falta adicionar o json de pessoa física para estar completo

fonteCredores = Dados.contabilidade.v1.credores;
camposCredores = "id, nome, nomeFantasia, credorReinf(beneficiarioPagamento), tipo, dataInclusao, dataInativacao, profissao.id, credorJuridica.responsavel.id, camposAdicionais.padrao.cpfServidor"
criterioCredores = "tipo = 'JURIDICA'"
dadosCredores = fonteCredores.busca(campos:camposCredores, criterio:criterioCredores)

listaLote = []

percorrer (dadosCredores) { ic ->
  urlCredGET = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/credores/$ic.id"
  
  requisicaoGET = Http.servico(urlCredGET).chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
  requisicaoGET = requisicaoGET.GET()
  
  se(requisicaoGET.codigo() in 200..205){
    credorJSON = JSON.ler(requisicaoGET.conteudo())
    
    jsonPUT = [ //PUT
      idIntegracao: "$ic.id",
      idGerado: [
        id: ic.id
      ],
      content: [
        tipo: ic.tipo,
        nome: ic.nome,
        dataInclusao: ic.dataInclusao.formatar('yyyy-MM-dd'),
        dataInativacao: ic.dataInativacao.formatar('yyyy-MM-dd') == "1800-01-01" ? nulo : ic.dataInativacao.formatar('yyyy-MM-dd'),
        nomeFantasia: ic.nomeFantasia?:nulo,
        credorReinf: [
          produtorRural: credorJSON.content.credorReinf.produtorRural,
          contribuicaoPrevidenciariaFolha: credorJSON.content.credorReinf.contribuicaoPrevidenciariaFolha,
          prestadorServico: credorJSON.content.credorReinf.prestadorServico,
          contribuicaoReceitaBruta: credorJSON.content.credorReinf.contribuicaoReceitaBruta,
          beneficiarioPagamento: credorJSON.content.credorReinf.beneficiarioPagamento
          /*deducoes: [
[
deducaoReinf: [
id: 1
],
valor: 22,
inativo: false,
dependente: true,
beneficiario: true,
dependentes: [
[
nome: "DEPENDENTE 01",
cpf: "04232777076",
valor: 5,
inativo: false,
deducao: [
id: 29
]
]
]
]
]*/
        ].findAll{k,v -> v.toString() != "null"}
      ].findAll{k,v -> v.toString() != "null"}
    ]
    
    se(credorJSON.content.municipioInscricao?:false){
      jsonPUT.content += [municipioInscricao: [
        id: credorJSON.content.municipioInscricao.id
      ]]
    }
    
    se(credorJSON.content.inscricaoMunicipal?:false){
      jsonPUT.content += [inscricaoMunicipal: credorJSON.content.inscricaoMunicipal]
    }
    
    se(ic.tipo == "JURIDICA"){
      jsonPUT.content += [
        juridica:[
          porteEmpresa: credorJSON.content.juridica?.porteEmpresa?:nulo,
          optanteSimples: credorJSON.content.juridica?.optanteSimples,
          cnpj:credorJSON.content.cpfCnpj
        ].findAll{k,v -> v.toString() != "null"}
      ]
      
      se(credorJSON.content.juridica?.inscricaoEstadual?:false){
        jsonPUT.content.juridica += [inscricaoEstadual:credorJSON.content.juridica.inscricaoEstadual]
      }
      
      se(credorJSON.content.juridica?.estadoInscricao?:false){
        jsonPUT.content.juridica += [estadoInscricao: [
          id:credorJSON.content.juridica.estadoInscricao.id
        ]]
      }
      
      se(credorJSON.content.juridica?.natureza?.id?:false){
        jsonPUT.content.juridica += [natureza:[
          id:credorJSON.content.juridica.natureza.id
        ]]
      }
      
      se(credorJSON.content.juridica?.responsavel?.id?:false){
        jsonPUT.content.juridica += [responsavel:[
          id:ic.credorJuridica.responsavel.id
        ]]
      }
      
      se(credorJSON.content.juridica?.socios?:false){
        jsonPUT.content.juridica += [
          socios: credorJSON.content.juridica.socios.collect{socio -> [
            nome: socio.nome,
            cpf: socio.cpf?:nulo,
            cnpj: socio.cnpj?:nulo,
            dataInclusao: socio.dataInclusao?:nulo,
            dataDesligamento: socio.dataDesligamento?:nulo,
            percentual: socio.percentual,
            natureza: socio.natureza?.id ? [id: socio.natureza.id] : nulo,
            naturezaResponsavel: socio.naturezaResponsavel?.id ? [id: socio.naturezaResponsavel.id] : nulo,
            responsavel: socio.responsavel?.id ? [id: socio.responsavel.id] : nulo
          ].findAll{k,v -> v.toString() != "null"}}
        ]
      }
    }
    
    se(credorJSON.content.credorReinf.beneficiarioPagamento == true){
      jsonPUT.content.credorReinf += [
        naturezaRendimento: credorJSON.content.credorReinf.naturezaRendimento,
        origemNaturezaRendimento: credorJSON.content.credorReinf.origemNaturezaRendimento
      ] 
    }
    
    se(credorJSON.content.cbo?.id?:false){
      jsonPUT.content += [cbo: [ //profissão
        id: credorJSON.content?.cbo?.id
      ]]
    }
    
    se(credorJSON.content.contasBancarias?:false){
      jsonPUT.content += [
        contasBancarias: credorJSON.content.contasBancarias.collect{cb -> [
          id: cb.contaBancariaId,
          banco: [
            id: cb.agencia.banco.bancoId
          ],
          agencia: [
            id: cb.agencia.agenciaId
          ],
          numero: cb.numeroConta,
          digito: cb.digitoConta?:nulo,
          tipo: cb.tipo?:nulo,
          dataAbertura: cb.dataAbertura?:nulo,
          situacao: cb.situacao,
          dataFechamento: cb.dataFechamento?:nulo,
          padrao: cb.padrao
        ].findAll{k,v -> v.toString() != "null"}}
      ]
    }
    
    se(credorJSON.content.telefones?:false){
      fonteTel = Dados.contabilidade.v1.telefones;
      camposTel = "descricao, tipo, numero, observacao, principal"
      criterioTel = "id in (${credorJSON.content.telefones.id.join(',')})"
      dadosTel = fonteTel.busca(campos:camposTel, criterio:criterioTel)
      
      jsonPUT.content += [
        telefones: dadosTel.collect{tel -> [
          descricao: tel.descricao?:nulo,
          tipo: tel.tipo,
          numero: tel.numero,
          observacao: tel.observacao?:nulo,
          principal: tel.principal
        ].findAll{k,v -> v.toString() != "null"}}
      ]
    }
    
    se(credorJSON.content.emails?:false){
      fonteEmails = Dados.contabilidade.v1.emails;
      camposEmails = "descricao, email, principal"
      criterioEmails = "id in (${credorJSON.content.emails.id.join(',')})"
      dadosEmails = fonteEmails.busca(campos:camposEmails, criterio:criterioEmails)
      
      jsonPUT.content += [
        emails: dadosEmails.collect{email -> [
          descricao: email.descricao?:nulo,
          email: email.email,
          principal: email.principal
        ].findAll{k,v -> v.toString() != "null"}}
      ]
    }
    
    se(credorJSON.content.enderecos?:false){
      jsonPUT.content += [
        enderecos: credorJSON.content.enderecos.collect{ end -> [
          municipio: end.municipio?.id ? [id: end.municipio?.id] : nulo,
          logradouro: end.logradouro?.id ? [id: end.logradouro?.id] : nulo,
          bairro: end.bairro?.id ? [id: end.bairro?.id] : nulo,
          condominio: end.condominio?.id ? [id: end.condominio?.id] : nulo,
          loteamento: end.loteamento?.id ? [id: end.loteamento?.id] : nulo,
          distrito: end.distrito?.id ? [id: end.distrito?.id] : nulo,
          numero: end.numero?:nulo,
          cep: end.cep?:nulo,
          descricao: end.descricao?:nulo,
          complemento: end.complemento?:nulo,
          observacao: end.observacao?:nulo,
          principal: end.principal
        ].findAll{k,v -> v.toString() != "null"}}
      ]
    }
    
    // ATENÇÃO, CAMPO ADICIONAL VARIA POR ENTIDADE
    se(ic.camposAdicionais.padrao?.cpfServidor?:false){
      jsonPUT.content += [camposAdicionais: [
        [
          variavel: "cpfServidor",
          valor: ic.camposAdicionais.padrao.cpfServidor
        ]
      ]]
    }
    
    listaLote << jsonPUT
  }senao{
    imprimir "erro ao consultar credor $ic.nome -- ${requisicaoGET.codigo()} - ${requisicaoGET.conteudo()}"
  }
}

listaLote.collate(50).each{ lote ->
  urlCredPUT = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/credores/"
  requisicaoPUT = Http.servico(urlCredPUT).chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
  requisicaoPUT = requisicaoPUT.PUT(JSON.escrever(lote), Http.JSON)
  
  imprimir "PUT => ${requisicaoPUT.codigo()} - ${requisicaoPUT.conteudo()}"
}