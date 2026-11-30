/*
filtroCargo = Criterio.onde('operacao').diferenteDe('REMOVER')
imprimir "filtroCargo: " + filtroCargo
cargos = Dados['folha-integracao'].v1.cargo.buscarTodos(campos: "id,nome,cboCodigo,classificacao,quantidadeVagasTotal,vagasOcupadas", criterio: filtroCargo)
*/
esquema = [
  idCargo: Esquema.numero,
  nomeCargo: Esquema.caracter,
  cbo: Esquema.numero,
  classificacao: Esquema.caracter,
  vagasTotal: Esquema.numero,
  vagasOcupadas: Esquema.numero,	  
  vagasLivres: Esquema.numero,
]

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
pSituacao = parametros.pSituacao.selecionado?.valor?:nulo
pVagasDisponiveis = parametros.pVagasDisponiveis.selecionado?.valor?:nulo
pTipo = parametros.pTipo.selecionado?.valor?:nulo
pOrganograma = parametros.pOrganograma.selecionado?.valor?:nulo
pDescricao = parametros.pDescricao?.selecionados.valor?:nulo

// Filtros //
filtroCargo = "id > 0 and origem.id is null"

if(pSituacao == "EXTINTO"){
  filtroCargo += " and extinto = true"
}
if(pSituacao == "ATIVO"){
  filtroCargo += " and extinto = false"
}

if(pDescricao){
  filtroCargo += " and id in (${pDescricao.join(', ')})"
}

vagasLivres = 0
def listaCargos = []
imprimir "filtroCargo" + filtroCargo
listaCargos = Dados.pessoal.v2.cargo.buscaTodos(ordenacao: "inicioVigencia", criterio: filtroCargo, campos: "tipo(classificacao), origem.id, organogramas(organograma(id)), cbo(codigoClassificacao), inicioVigencia, id, descricao, quantidadeVagasOcupadas, quantidadeVagas").collect{it}

if(pOrganograma){
  listaCargos = listaCargos.findAll{it.organogramas.organograma.id}
}

if(pTipo){
  listaCargos = listaCargos.findAll{it.tipo.classificacao == pTipo}
}
if(pVagasDisponiveis == "COMVAGAS"){
  listaCargos = listaCargos.findAll{it.quantidadeVagas - it.quantidadeVagasOcupadas != 0}
}
if(pVagasDisponiveis == "SEMVAGAS"){
  listaCargos = listaCargos.findAll{it.quantidadeVagas - it.quantidadeVagasOcupadas == 0}
}

sorted = listaCargos.sort { o1, o2 -> o1.descricao <=> o2.descricao ?: o1.id <=> o2.id }

listaCargos.each { itemSorted ->
  imprimir itemSorted
  fonte.inserirLinha(
    [
      idCargo: itemSorted.id,
      nomeCargo: itemSorted.descricao,
      cbo: itemSorted.cbo.codigoClassificacao,
      classificacao: itemSorted.tipo.classificacao,
      vagasTotal: itemSorted.quantidadeVagas, 
      vagasOcupadas: itemSorted.quantidadeVagasOcupadas,
      vagasLivres: itemSorted.quantidadeVagas - itemSorted.quantidadeVagasOcupadas   
    ]
  )
}
retornar fonte;