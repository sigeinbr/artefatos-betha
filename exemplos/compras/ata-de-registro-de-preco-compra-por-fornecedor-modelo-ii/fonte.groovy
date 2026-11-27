p_entidade 					= parametros.p_entidade.selecionado.valor;
p_exercicio 				= parametros.p_exercicio.valor;
p_numeroAta 				= parametros.p_numeroAta.selecionados.valor;
p_assinantes 				= parametros.p_assinantes?.selecionado?.valor?:nulo;
paramDataAssinatura 		= parametros.dataAssinaturaAta?.valor;
paramNomeRepreFornecedor 	= parametros.nomeRepreFornecedor.valor;
paramCpfRepreFornecedor		= parametros.cpfRepreFornecedor.valor;
listaAssinantes 			= [];
objDados 					= [];

dataBase = Dados.dinamico.v2.novo([
  
  
  listaDespesas				: Esquema.lista(
    Esquema.objeto([
  despOrganograma			: Esquema.caracter,
  despFuncao				: Esquema.caracter,
  despFuncaoForm			: Esquema.caracter,
  despSubfuncao				: Esquema.caracter,
  despSubfuncaoForm			: Esquema.caracter,
  despPrograma				: Esquema.caracter,
  despProgramaForm			: Esquema.caracter,
  despAcao  				: Esquema.caracter,
  despDescricao				: Esquema.caracter,
  despNatureza				: Esquema.caracter,
  despNaturezaForm			: Esquema.caracter,
  despMascara				: Esquema.caracter,
  despMascaraForm			: Esquema.caracter,
  despNumero				: Esquema.caracter,
  despFR					: Esquema.caracter,
  despFRNome				: Esquema.caracter
    ])),

  dataSessao				: Esquema.data,
  dataAssinatura			: Esquema.data,
  numeroAta					: Esquema.caracter,
  numeroLicitacao			: Esquema.caracter,
  modalidade				: Esquema.caracter,
  entidadeNome				: Esquema.caracter,
  numeroProcesso			: Esquema.caracter,
  objetoProcesso			: Esquema.caracter,
  fornecedorNome			: Esquema.caracter,
  fornecedorCpfCnpj			: Esquema.caracter,
  fornecedorEmail			: Esquema.caracter,
  fornecedorTelefone		: Esquema.caracter,
  fornecedorEndereco		: Esquema.caracter,
  objeto					: Esquema.caracter,
  entidadesParticipantes	: Esquema.caracter,
  validade					: Esquema.caracter,
  nomePrefeito				: Esquema.caracter,
  cpfPrefeito				: Esquema.caracter, 
  cnpjEntidade				: Esquema.caracter,
  enderecoEntidade			: Esquema.caracter,
  numeroEntidade			: Esquema.caracter,
  cepEntidade				: Esquema.caracter,
  bairroEntidade			: Esquema.caracter,
  cargoRepreEntidade		: Esquema.caracter,
  repreEntidade				: Esquema.caracter,
  nomeRepreFornecedor		: Esquema.caracter,
  cpfRepreFornecedor		: Esquema.caracter,
  dataAssinaturaAta			: Esquema.caracter,
  nomeRepreEntidade			: Esquema.caracter,
  totalGeral				: Esquema.numero,
  
  listaItens				: Esquema.lista(
    Esquema.objeto([
      numero				: Esquema.caracter,
      especificacao			: Esquema.caracter,
      unidade				: Esquema.caracter,
      marca					: Esquema.caracter,
      quantidade			: Esquema.numero,
      valorUnit				: Esquema.numero,
      valorTotal			: Esquema.numero,
      numLote				: Esquema.caracter
    ])),
  
  listaAssinantes			: Esquema.lista(
    Esquema.objeto([
      nome					: Esquema.caracter,
      cpfCnpj				: Esquema.caracter,
      cargo					: Esquema.caracter,
      ordem					: Esquema.numero
    ])),
]);

formatacoesUtilitarias = { campo ->
  campoFormatado = "";
  se(campo.tamanho > 11){
    campoFormatado = campo.subTexto(0,2) + ".";
    campoFormatado += campo.subTexto(2,3) + ".";
    campoFormatado += campo.subTexto(5,3) + "/";
    campoFormatado += campo.subTexto(8,4) + "-";
    campoFormatado += campo.subTexto(12,2);
  } senao {
    campoFormatado = campo.subTexto(0,3) + ".";
    campoFormatado += campo.subTexto(3,3) + ".";
    campoFormatado += campo.subTexto(6,3) + "-";
    campoFormatado += campo.subTexto(9,2);
  }
  retornar campoFormatado
}

nomeRepreFornecedor = paramNomeRepreFornecedor;
cpfRepreFornecedor = formatacoesUtilitarias(paramCpfRepreFornecedor);

dadosEntidade = Dados.compras.v1.entidades.busca(criterio: "id = $parametros.p_entidade.selecionado.valor", campos: "nomeMunicipio, cnpj", primeiro: true)
nomeMunicipio = dadosEntidade?.nomeMunicipio?:""
cnpjEntidade = formatacoesUtilitarias(dadosEntidade?.cnpj?:"")
dataAssinaturaAta = "$nomeMunicipio, " + Datas.dia(paramDataAssinatura) + " de " + Datas.nomeMes(paramDataAssinatura) + " de " + Datas.ano(paramDataAssinatura);
                                                                                  
if(p_assinantes){
  idGrupoAssinatura = Dados.compras.v1.gruposAssinantes.busca(
    criterio: "id = $p_assinantes",
    campos: "responsavel(pessoa(nome, cpfCnpj), cargo(nome)), ordem, grupoAssinatura(nome)",
    primeiro: true)
  .grupoAssinatura.id;
  
  dadosAssinantes = Dados.compras.v1.gruposAssinantes.busca(
    criterio: "grupoAssinatura.id = $idGrupoAssinatura",
    campos: "responsavel(pessoa(nome, cpfCnpj), cargo(nome)), ordem, grupoAssinatura(nome)");
  
  for(def itemGruposAssinantes : dadosAssinantes){
    nomeRepreEntidade = itemGruposAssinantes.responsavel.pessoa.nome;
    cargoRepreEntidade = itemGruposAssinantes.responsavel.cargo.nome;
    listaAssinantes << [
      nome		: itemGruposAssinantes.responsavel.pessoa.nome,
      cpfCnpj	: formatacoesUtilitarias(itemGruposAssinantes.responsavel.pessoa.cpfCnpj),
      cargo		: itemGruposAssinantes.responsavel.cargo.nome,
      ordem		: itemGruposAssinantes.ordem
    ];      
  }  
}

dadosAta = Dados.compras.v1.atasregistropreco.busca(
  criterio: "entidade.id in ($p_entidade) and parametroExercicio.exercicio = $p_exercicio and numeroAta in (${p_numeroAta.join(", ")})",
  campos: "dataAssinatura, entidade(nome), objeto, processoAdministrativo.formaContratacao(numeroSequencial, anoSequencial), processoAdministrativo(id, numeroProcesso, dataProcesso, objeto, formaContratacao(modalidade(descricao)), prazoEntrega(descricao)), numeroAta, objeto, fornecedor(pessoa(cpfCnpj, nome, id))");

listaDespesas = [];

iterator = dadosAta.iterator();
while(iterator.hasNext()){
  itemAta = iterator.next();

  
  dadosDespesas = Dados.compras.v1.processosAdministrativos.despesas.busca(criterio:"processoAdm.id = $itemAta.processoAdministrativo.id",
                                                                           campos: "despesa(organograma, funcao, funcaoFormatada, subFuncao, subFuncaoFormatada, programa, programaFormatado, acao, descricao, natureza, naturezaFormatada, mascara, mascaraFormatada, numeroDespesa,recursoContabil(numeroFormatado, descricao))");
  percorrer (dadosDespesas) {dadosDespesa -> 
  listaDespesas << [
    despOrganograma			: dadosDespesa.despesa.organograma,
 	despFuncao				: dadosDespesa.despesa.funcao,
  	despFuncaoForm			: dadosDespesa.despesa.funcaoFormatada,
  	despSubfuncao			: dadosDespesa.despesa.subFuncao,
  	despSubfuncaoForm		: dadosDespesa.despesa.subFuncaoFormatada,
  	despPrograma			: dadosDespesa.despesa.programa,
  	despProgramaForm		: dadosDespesa.despesa.programaFormatado,
  	despAcao  				: dadosDespesa.despesa.acao,
  	despDescricao			: dadosDespesa.despesa.descricao,
  	despNatureza			: dadosDespesa.despesa.natureza,
    despNaturezaForm		: dadosDespesa.despesa.naturezaFormatada,
  	despMascara				: dadosDespesa.despesa.mascara,
  	despMascaraForm			: dadosDespesa.despesa.mascaraFormatada,
  	despNumero				: dadosDespesa.despesa.numeroDespesa,
    despFR					: dadosDespesa.despesa.recursoContabil.numeroFormatado,
    despFRNome				: dadosDespesa.despesa.recursoContabil.descricao
    ];
  }
  
  dataSessao = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.busca(
    criterio: "processoAdministrativo.id = $itemAta.processoAdministrativo.id",
    campos: "dataHoraAbertura, processoAdministrativo(numeroProcesso , parametroExercicio(exercicio))",
    primeiro: true)
  .dataHoraAbertura?:nulo;
  
  listaItens = [];
  seqItem = 0;
  
  dadosItens = Dados.compras.v1.atasregistropreco.atasregistroprecoitem.busca(
    criterio: "numeroAta in (${p_numeroAta.join(", ")}) and ataRegistroPreco.parametroExercicio.exercicio = $p_exercicio and entidade.id = $p_entidade ",
    ordenacao: "processoAdministrativoItemGerado.loteItem asc, processoAdministrativoItemGerado.numero asc", 
    campos: "descricaoMarca, valorUnitario, valorTotal, quantidade, materialEspecificacao(descricao), material(unidadeMedida(simbolo)), processoAdministrativoItemGerado(numero), processoAdministrativoItemGerado.loteItem.id.processoAdministrativoLote.numeroLote"
  );
  
  totalGeral = 0
    
  for(def itemMaterial : dadosItens){      
    listaItens << [
      numero			: itemMaterial.processoAdministrativoItemGerado.numero,
      especificacao		: itemMaterial.materialEspecificacao.descricao,
      unidade			: itemMaterial.material.unidadeMedida.simbolo,
      marca				: itemMaterial.descricaoMarca,
      quantidade		: itemMaterial.quantidade,
      valorUnit			: itemMaterial.valorUnitario,
      valorTotal		: itemMaterial.valorTotal,
      numLote			: itemMaterial.processoAdministrativoItemGerado?.loteItem?.id?.processoAdministrativoLote?.numeroLote?:""
      
    ];
totalGeral += itemMaterial.valorTotal    
  }
  
  // Obtém a lista de entidades
  listaEntidades = [];
  dadosEntidades = Dados.compras.v1.processoAdministrativoEntidadeParticipanteItem.busca(
    criterio: "entidadeParticipante.processoAdministrativo.id = $itemAta.processoAdministrativo.id",
    campos: "entidadeParticipante.entidade.nome, entidade(nome, cnpj, endereco, numero, cep, bairro)"
  )
  
  for(def itemEntidade : dadosEntidades){
    listaEntidades << itemEntidade.entidadeParticipante.entidade.nome  
    enderecoEntidade = itemEntidade.entidade.endereco
    numeroEntidade = itemEntidade.entidade.numero
    cepEntidade = itemEntidade.entidade.cep
    bairroEntidade = itemEntidade.entidade.bairro    
  }

  listaEntidades = listaEntidades.unique().join(", ");
  if(listaEntidades == ""){
    listaEntidades = itemAta.entidade.nome;
  }
  
  // Obtém nome do responsávels
  nomePrefeito = Dados.compras.v1.pessoas.responsaveis.busca(criterio: "cargo.nome in ('PREFEITO', 'PREFEITO MUNICIPAL')", campos: "pessoa(nome)", primeiro: true).pessoa?.nome?:"";
  cpfPrefeito = Dados.compras.v1.pessoas.responsaveis.busca(criterio: "cargo.nome in ('PREFEITO', 'PREFEITO MUNICIPAL')", campos: "pessoa(cpfCnpj)", primeiro: true).pessoa?.cpfCnpj?:"";
  if(nomePrefeito == "") {
    nomePrefeito = "RESPONSÁVEL MUNICÍPIO";  
  }else{
  	nomePrefeito = nomePrefeito.capitaliza
  }
  
  // Obtém assinatura do fornecedor
  listaAssinantes << [
    nome: itemAta.fornecedor.pessoa.nome,
    cpfCnpj: formatacoesUtilitarias(itemAta.fornecedor.pessoa.cpfCnpj),
    cargo: paramNomeRepreFornecedor,
    ordem: 99
  ]; 
  fornecedorEndereco = ""
  
  Dados.compras.v1.pessoas.enderecos.busca(
    criterio: 
    "pessoa.id = $itemAta.fornecedor.pessoa.id",
    campos:
    "cep, logradouro(nome), numero, bairro(nome), municipio(nome), logradouro.municipio.estado.uf"
  ).each{ ifend ->
    fornecedorEndereco = ifend.logradouro.nome + " , nº " + ifend.numero + " , bairro " + ifend. bairro.nome + " , cidade " + ifend.municipio.nome + " , CEP: " + ifend.cep + " UF: " + ifend.logradouro.municipio.estado.uf
  }
  fornecedorEmail = ""
  
  Dados.compras.v1.pessoas.emails.busca(
    criterio: 
    "pessoa.id = $itemAta.fornecedor.pessoa.id",
    campos:
    "email"
  ).each{ ifema ->
    fornecedorEmail = ifema.email
  }
  fornecedorTelefone = ""
  
  Dados.compras.v1.pessoas.telefones.busca(
    criterio: 
    "pessoa.id = $itemAta.fornecedor.pessoa.id",
    campos:
    "numero"
  ).each{ iftel ->
    fornecedorTelefone = iftel.numero
  }
  dataAssinatura = itemAta.dataAssinatura
  // Monsta objeto retorno
  modalidadeCerta =""
  if(itemAta.processoAdministrativo.formaContratacao.modalidade.descricao == "Pregão presencial"){
  	modalidadeCerta = "Pregão Presencial"
  }else if(itemAta.processoAdministrativo.formaContratacao.modalidade.descricao == "Pregão eletrônico"){
  	modalidadeCerta = "Pregão Eletrônico"
  }else{
  	modalidadeCerta = itemAta.processoAdministrativo.formaContratacao.modalidade.descricao
  }
  objDados << [
    
    dataAssinatura			: dataAssinatura,
    dataSessao				: dataSessao,
    numeroAta				: "$itemAta.numeroAta/$p_exercicio",
    numeroLicitacao			: "$itemAta.processoAdministrativo.formaContratacao.numeroSequencial/$itemAta.processoAdministrativo.formaContratacao.anoSequencial",
    modalidade				: modalidadeCerta,
    entidadeNome			: itemAta.entidade.nome,
    numeroProcesso			: "$itemAta.processoAdministrativo.numeroProcesso/${itemAta.processoAdministrativo.dataProcesso.ano()}",
    objetoProcesso			: itemAta.processoAdministrativo.objeto,
    fornecedorNome			: itemAta.fornecedor.pessoa.nome,
    fornecedorCpfCnpj		: formatacoesUtilitarias(itemAta.fornecedor.pessoa.cpfCnpj),
    fornecedorTelefone		: fornecedorTelefone,
    fornecedorEmail			: fornecedorEmail,
    fornecedorEndereco		: fornecedorEndereco,
    objeto					: itemAta.objeto,
    entidadesParticipantes	: listaEntidades,
    validade				: itemAta.processoAdministrativo.prazoEntrega.descricao,
    listaItens				: listaItens,
    nomePrefeito			: nomePrefeito,
    cpfPrefeito			    : cpfPrefeito,  
    listaAssinantes			: listaAssinantes,
    cnpjEntidade 			: cnpjEntidade,
    enderecoEntidade 		: enderecoEntidade,
    numeroEntidade 			: numeroEntidade,
    cepEntidade 			: cepEntidade,
    bairroEntidade 			: bairroEntidade,
    nomeRepreEntidade		: nomeRepreEntidade,
    nomeRepreFornecedor		: nomeRepreFornecedor,
    cpfRepreFornecedor		: cpfRepreFornecedor,
    dataAssinaturaAta		: dataAssinaturaAta,
    cargoRepreEntidade		: cargoRepreEntidade,
    totalGeral				: totalGeral,
 	listaDespesas			: listaDespesas,
    
  ];
  
  for(def item : objDados){
    imprimir item
    dataBase.inserirLinha(item)  
  }
}

retornar dataBase