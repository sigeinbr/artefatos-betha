// Receitas diversas atreladas a debitos e dividas de mais de uma pessoa (so leitura)
// Junta os debitos e as dividas que tem receita diversa como referente e lista, em planilha,
// todos os debitos e dividas das receitas diversas que aparecem em nome de mais de uma pessoa.
//
// Parametro:
//   idReceitaDiversa (Inteiro, opcional) id de uma receita diversa; vazio = verifica todas

idFiltro = parametros.idReceitaDiversa?.valor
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

// 4. Planilha
texto = { v -> "${v == null ? '' : v}".toString().replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;') }

planilha = Arquivo.novo('receitas_diversas.html', 'txt', [encoding: 'UTF-8'])
planilha.escrever('<html><head><meta http-equiv="Content-Type" content="text/html; charset=UTF-8"></head><body><table border="1">')
planilha.novaLinha()
planilha.escrever('<tr><th>Id receita diversa</th><th>Tipo</th><th>Id débito/dívida</th><th>Código da pessoa</th><th>Nome da pessoa</th></tr>')
planilha.novaLinha()
linhas.each{ l ->
  p = pessoas[l.idPessoa]
  planilha.escrever("<tr><td>${l.receita}</td><td>${l.tipo}</td><td>${l.id}</td><td>${texto(p?.codigo)}</td><td>${texto(p?.nome)}</td></tr>".toString())
  planilha.novaLinha()
}
planilha.escrever('</table></body></html>')

Resultado.arquivo(planilha, 'receitas_diversas_mais_de_uma_pessoa.xls')
