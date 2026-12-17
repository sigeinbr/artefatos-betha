// CONFERENCIA (so leitura): repete a logica do script entregue e recalcula por outra rota
// Receitas diversas atreladas a debitos e dividas de mais de uma pessoa (so leitura)
// Junta os debitos e as dividas que tem receita diversa como referente e lista, em planilha,
// todos os debitos e dividas das receitas diversas que aparecem em nome de mais de uma pessoa.
//
// Parametro:
//   idReceitaDiversa (Inteiro, opcional) id de uma receita diversa; vazio = verifica todas

idFiltro = null
criterio = "idReceitaDiversa is not null"
se(idFiltro){
  criterio = "idReceitaDiversa = $idFiltro"
}

// 1. Debitos e dividas por receita diversa
// Le em blocos pela faixa de id: numa busca unica as paginas avancadas ficam cada vez mais lentas
BLOCO = 5000
porReceita = [:]
lerTudo = { fonte, campos, tipo ->
  ultimo = 0
  lidos = BLOCO
  while(lidos == BLOCO){
    lidos = 0
    percorrer(fonte.busca(criterio: "$criterio and id > $ultimo", ordenacao: "id asc", campos: campos)){ x ->
      lidos++
      ultimo = x.id
      se(!porReceita.containsKey(x.idReceitaDiversa)){
        porReceita[x.idReceitaDiversa] = []
      }
      porReceita[x.idReceitaDiversa] << [tipo: tipo, id: x.id, idPessoa: tipo == "Débito" ? x.idContribuinte : x.contribuinte?.id]
      se(lidos >= BLOCO){ parar() }
    }
  }
}
lerTudo(Dados.tributos.v2.debitos, "id, idReceitaDiversa, idContribuinte", "Débito")
lerTudo(Dados.tributos.v2.dividas, "id, idReceitaDiversa, contribuinte(id)", "Dívida")

// 2. So as receitas diversas com mais de uma pessoa
linhas = []
porReceita.each{ idReceita, itens ->
  idsPessoas = itens.collect{ it.idPessoa }.findAll{ it != null }.unique()
  if(idsPessoas.size() > 1){
    itens.each{ linhas << [receita: idReceita, tipo: it.tipo, id: it.id, idPessoa: it.idPessoa] }
  }
}
linhas = linhas.sort{ a, b -> a.receita <=> b.receita ?: a.tipo <=> b.tipo ?: a.id <=> b.id }

// 3. Nome e codigo das pessoas
pessoas = [:]
linhas.collect{ it.idPessoa }.findAll{ it != null }.unique().collate(30).each{ ids ->
  Dados.tributos.v2.contribuintes.busca(criterio: "id in (${ids.join(',')})", campos: "id, codigo, nome").each{ p ->
    pessoas[p.id] = [codigo: p.codigo, nome: p.nome]
  }
}

// Outra rota: id decrescente, dividas antes dos debitos e contagem em mapas
lidasScript = porReceita.values().collect{ it.size() }.sum() ?: 0
receitasScript = porReceita.size()
qtd = [:]
gente = [:]
lidas2 = 0
[[Dados.tributos.v2.dividas, "contribuinte(id)"], [Dados.tributos.v2.debitos, "idContribuinte"]].each{ f ->
  ultimo = 999999999999999
  lidos = BLOCO
  while(lidos == BLOCO){
    lidos = 0
    percorrer(f[0].busca(criterio: "idReceitaDiversa is not null and id < $ultimo", ordenacao: "id desc", campos: "id, idReceitaDiversa, ${f[1]}")){ x ->
      lidos++
      lidas2++
      ultimo = x.id
      r = x.idReceitaDiversa
      qtd[r] = (qtd[r] ?: 0) + 1
      pessoa = f[1] == "idContribuinte" ? x.idContribuinte : x.contribuinte?.id
      se(pessoa){
        se(!gente[r]){ gente[r] = [:] }
        gente[r][pessoa] = 1
      }
      se(lidos >= BLOCO){ parar() }
    }
  }
}
mistas = gente.findAll{ it.value.size() > 1 }.keySet().toList()
linhas2 = mistas.collect{ qtd[it] }.sum() ?: 0

soDeb = 0
soDiv = 0
cruz = 0
linhas.groupBy{ it.receita }.each{ rec, its ->
  pDeb = its.findAll{ it.tipo == 'Débito' }.collect{ it.idPessoa }.unique().sort()
  pDiv = its.findAll{ it.tipo == 'Dívida' }.collect{ it.idPessoa }.unique().sort()
  if(pDeb.size() > 1) soDeb++
  if(pDiv.size() > 1) soDiv++
  if(pDeb.size() > 0 && pDiv.size() > 0 && pDeb != pDiv) cruz++
}
semNome = linhas.findAll{ !pessoas[it.idPessoa]?.nome }.size()
exId = Dados.tributos.v2.receitasDiversas.busca(criterio: "id = 176338563", campos: "id").collect{ it.id }.size()
exCod = Dados.tributos.v2.receitasDiversas.busca(criterio: "codigo = 176338563", campos: "id").collect{ it.id }.size()
suspender("CONFERENCIA script: lidas=$lidasScript receitasLidas=$receitasScript receitas=${linhas.collect{ it.receita }.unique().size()} linhas=${linhas.size()} semNome=$semNome | outra rota: lidas=$lidas2 receitasLidas=${qtd.size()} receitas=${mistas.size()} linhas=$linhas2 | tipos: entreDebitos=$soDeb entreDividas=$soDiv debitoXdivida=$cruz | exemplo: id=$exId codigo=$exCod")
