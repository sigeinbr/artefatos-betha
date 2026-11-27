esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_rua: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter, 
  
  numeroAtaRP: Esquema.caracter,
  numeroItem:  Esquema.caracter,
  nomeFornecedor: Esquema.caracter, 
  descricaoMaterial: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  descricaoMarca: Esquema.caracter,
  quantidadeItem: Esquema.numero,
  valorUnitario: Esquema.numero,
  valorTotal:  Esquema.numero
]

//Parametros 
pEntidade = parametros.pEntidade?.selecionado?.valor?:nulo;
pNumeroAtaAno = parametros.pNumeroAtaAno.selecionados?.valor?:nulo;
pProcessoAno =  parametros.pProcessoAno.selecionados?.valor?:nulo;

//fontes 
fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.compras.v1.entidades;
fonteAtasregistropreco = Dados.compras.v1.atasregistropreco;
fonteAtasregistroprecoitem = Dados.compras.v1.atasregistropreco.atasregistroprecoitem;

filtroAtaRegistroPreco = "entidade.id = $pEntidade"

if(pNumeroAtaAno){ 
  filtroAtaRegistroPreco += " and id in (${pNumeroAtaAno.join(', ')})"  
}

if(pProcessoAno){ 
  filtroAtaRegistroPreco += " and processoAdministrativo.id in (${pProcessoAno.join(', ')})"  
}

listaItensRegistroPreco = []

//Dados da Entidade 
fonteEntidades.busca(criterio:  "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_rua = itemEntidades?.endereco ?: "";
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

dadosAtasregistropreco = fonteAtasregistropreco.busca(criterio: filtroAtaRegistroPreco, campos: "numeroAta, parametroExercicio(exercicio), entidade(id)")

percorrer (dadosAtasregistropreco) { itemAtasregistropreco ->
  
  filtroAtaRegistroPrecoitem = "entidade.id = $itemAtasregistropreco.entidade.id  and numeroAta = $itemAtasregistropreco.numeroAta and  ataRegistroPreco.parametroExercicio.exercicio = $itemAtasregistropreco.parametroExercicio.exercicio"  
  
  dadosAtasregistroprecoitem = fonteAtasregistroprecoitem.busca(criterio: filtroAtaRegistroPrecoitem, campos: "valorTotal, quantidade, valorUnitario, valorUnitarioNovo ,material(descricao, unidadeMedida(nome)), descricaoMarca, ataRegistroPreco(numeroAta, fornecedor(pessoa(nome)), parametroExercicio(exercicio)), processoAdministrativoItemGerado(numero)").each{ itemAtasregistroprecoitem ->

    listaItensRegistroPreco << [ 
      unidadeMedida: itemAtasregistroprecoitem.material.unidadeMedida.nome, 
      quantidadeItem: itemAtasregistroprecoitem.quantidade ?: 0.00,
      valorUnitario: itemAtasregistroprecoitem.valorUnitarioNovo ?: itemAtasregistroprecoitem.valorUnitario ?: 0.00,
      valorTotal: itemAtasregistroprecoitem.quantidade * (itemAtasregistroprecoitem.valorUnitarioNovo ?: itemAtasregistroprecoitem.valorUnitario) ?: 0.00,
      numeroAtaRP: itemAtasregistroprecoitem.ataRegistroPreco.numeroAta+"/"+itemAtasregistroprecoitem.ataRegistroPreco.parametroExercicio.exercicio,
      nomeFornecedor: itemAtasregistroprecoitem.ataRegistroPreco.fornecedor.pessoa.nome,
      anoAtaRP: itemAtasregistroprecoitem.ataRegistroPreco.parametroExercicio.exercicio,
      descricaoMaterial: itemAtasregistroprecoitem.material.descricao.substring(0, Math.min(itemAtasregistroprecoitem.material.descricao.length(), 500)),
      numeroItem: itemAtasregistroprecoitem.processoAdministrativoItemGerado.numero,
      descricaoMarca: itemAtasregistroprecoitem.descricaoMarca, 
      
      entidade_cnpj: entidade_cnpj,
      entidade_rua: entidade_rua,
      entidade_endereco: entidade_endereco,
      entidade_numero: entidade_numero,
      entidade_bairro: entidade_bairro,
      entidade_nomeMunicipio: entidade_nomeMunicipio,
      entidade_nomeEstado: entidade_nomeEstado, 
      entidade_cep: entidade_cep, 
      entidade_telefone: entidade_telefone,  
      entidade_email: entidade_email, 
      entidade_site: entidade_site 
    ]
    
  }
}

listaItensRegistroPreco = listaItensRegistroPreco.sort{a, b -> a.get('anoAtaRP') <=> b.get('anoAtaRP') ?: a.get('numeroAtaRP') <=> b.get('numeroAtaRP') ?: a.get('nomeFornecedor') <=> b.get('nomeFornecedor') ?: a.get('numeroItem') <=> b.get('numeroItem') }

listaItensRegistroPreco.each{
  fonte.inserirLinha(it)
}


retornar fonte