//ESQUEMA
esquema = [
  codigo: Esquema.inteiro,
  contribuinte: Esquema.caracter,
  credito: Esquema.caracter,
  receita: Esquema.caracter,
  referente: Esquema.caracter,
  valor: Esquema.numero
]

//FONTES
fonte = Dados.dinamico.v2.novo(esquema)
fonteDebitos = Dados.tributos.v2.debitos;
fonteContribuintes = Dados.tributos.v2.contribuintes;
fonteReceitas = Dados.tributos.v2.debitos.receitas;
fonteCreditosReceitas = Dados.tributos.v2.manutencoesCalculos.creditosReceitas;
fonteManutencoesCalculos = Dados.tributos.v2.manutencoesCalculos;
fonteManutencaoLancamentos = Dados.tributos.v2.manutencoesCalculos.lancamentos;

//MAPS
mapIsentos = [:]
mapContribuintes = [:]
listIdsManutencao = [].toSet()
mapValorIsento = [:]
mapManutencao = [:]

//PARAMETROS
pAno = parametros.pAno.valor
pCreditoTributario = parametros.pCreditoTributario.selecionados
pContribuinte = parametros.pContribuinte.selecionados


/*pAno = 2022
pCreditoTributario = [87583]
pContribuinte = [35885237]*/

//CRITERIOS
criterioContribuinte = "situacao = 'ATIVADO'"
criterioDebito = "debito.ano = $pAno"

if(pCreditoTributario){
  criterioDebito += " and debito.idCredito in (${pCreditoTributario.join(', ')})"
}

if(pContribuinte){
  criterioContribuinte += " and id in (${pContribuinte.join(', ')})"
}

dadosContribuintes = fonteContribuintes.busca(criterio: criterioContribuinte, campos: "id, codigo, nome").each { itemContribuintes ->
  
  chave = itemContribuintes.id
  
  mapContribuintes[chave] = [
    codigo: itemContribuintes.codigo,
    nome: itemContribuintes.nome
  ]
}

criterioAux = criterioDebito

mapContribuintes.keySet().collate(100).each{ idContribuintes ->
  
  criterioDebito = criterioAux
  criterioDebito += " and debito.idContribuinte in (${idContribuintes.join(', ')}) and debito.unica = 'NAO'"
  
  dadosReceitas = fonteReceitas.busca(criterio: criterioDebito).each{ itemReceitas ->
    //imprimir itemReceitas.debito.unica
    
    if(itemReceitas.vlBeneficio > 0){
        
      chaveContribuinte = itemReceitas.debito.idContribuinte
      
      chave = [
        idReceita: itemReceitas.idReceita,
        idContribuinte: itemReceitas.debito.idContribuinte,
        referente: itemReceitas.debito.referente.codigo,
      ]
      
      if(!mapIsentos[chave]){
        mapIsentos[chave] = [
          codigo: mapContribuintes[chaveContribuinte].codigo,
          contribuinte: mapContribuintes[chaveContribuinte].nome,
          credito: itemReceitas.debito.abreviaturaCredito + ' - ' + itemReceitas.debito.descricaoCredito,
          receita: itemReceitas.abreviatura + ' - ' + itemReceitas.descricao,
          referente: itemReceitas.debito.referente.tipo.descricao + ' - ' + itemReceitas.debito.referente.codigo,
          valor: itemReceitas.vlBeneficio
        ]
      } else {
        mapIsentos[chave]['valor'] += itemReceitas.vlBeneficio
      }
    }
  }
}

mapReferente = [:]
mapIsentos.keySet().idContribuinte.unique().collate(150).each{ idContribuinte ->
  
  dadosManutencoesCalculos = fonteManutencoesCalculos.busca(criterio: "requerente.id in (${idContribuinte.join(', ')}) and situacao = 'DEFERIDO' and tipoSolicitacao = 'ISENCAO' and anoVigencia = $pAno", campos: "id").each{ itemManutencoesCalculos ->
    listIdsManutencao << itemManutencoesCalculos.id
    chave = itemManutencoesCalculos.id
    mapManutencao[chave] = itemManutencoesCalculos.requerente.id
  }
}

listIdsManutencao.each { idManutencao ->
  fonteManutencaoLancamentos.busca(parametros:  [idManutencaoCalculo: idManutencao] ,campos: "referente(codigo), idManutencaoCalculo").each {
    mapReferente[it.idManutencaoCalculo] = it.referente.codigo
  }
}

chavesMapaGeral = [].toSet()
listIdsManutencao.collate(200).each{ idManutencao ->
  
  fonteCreditosReceitas.busca(criterio: "manutencao.id in (${idManutencao.join(', ')})", campos: "id, vinculoCreditoComReceita(idReceita), valorBeneficioLancado, manutencaoCalculo(id)").each { itemCreditosReceitas ->

    idManut = itemCreditosReceitas.manutencaoCalculo.id
    
    chavesMapaGeral << [
      idReceita: itemCreditosReceitas.vinculoCreditoComReceita.idReceita,
      idContribuinte: mapManutencao[idManut],
      referente: mapReferente[idManut]
    ]

    
    /*if(mapIsentos[chave]){
      
      mapIsentos[chave]['valor'] += itemCreditosReceitas.valorBeneficioLancado
      
    }*/
    
  }
}

mapIsentos = mapIsentos.findAll { it.key in chavesMapaGeral }
mapIsentos = mapIsentos.sort{a, b -> a.value.get("credito") <=> b.value.get("credito")?:a.key.get("idContribuinte") <=> b.key.get("idContribuinte")}

mapIsentos.each{ chave, valor ->

  fonte.inserirLinha(
    codigo: valor.codigo,
    contribuinte: valor.contribuinte,
    credito: valor.credito,
    receita: valor.receita,
    referente: valor.referente,
    valor: valor.valor,
  )
}

retornar fonte