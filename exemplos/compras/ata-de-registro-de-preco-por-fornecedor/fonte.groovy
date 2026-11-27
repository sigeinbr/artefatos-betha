// fonte criada por Isabeli Rosana Reik - Criciúma

//------------------------------ parâmetros e esquema -----------------------------------------------------------

p_entidade = parametros.p_entidade.selecionado.valor
p_exercicio = parametros.p_exercicio.selecionado.valor
p_processo = parametros.p_processo.selecionado.valor
p_fornecedor = parametros.p_fornecedor.selecionado.valor
p_especificacao = parametros.p_especificacao.selecionado.valor

esquema = [
  fornecedor: Esquema.caracter,
  fornecedorCNPJ: Esquema.caracter,
  fornecedorEndereco: Esquema.caracter,
  processo: Esquema.caracter,
  numeroAta: Esquema.caracter,
  numeroLicitacao: Esquema.caracter,
  dataAssinatura: Esquema.caracter,
  listaItens: Esquema.lista(Esquema.objeto([
    numeroLote: Esquema.caracter,
    numeroItem: Esquema.caracter,
    itemDescricao: Esquema.caracter,
    itemEspecificacao: Esquema.caracter,
    itemMarca: Esquema.caracter,
    itemUM: Esquema.caracter,
    itemQuantidade: Esquema.caracter,
    itemValorUnitario: Esquema.numero,
    itemValorTotal: Esquema.numero,
    parametroEspecificacao: Esquema.caracter,
  ])),
  listaAssinantes: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cargo: Esquema.caracter,
    atribuicao: Esquema.caracter,
  ])),
  autoridadeCompetente: Esquema.caracter,
  autoridadeCompetenteAtribuicao: Esquema.caracter,
  totalGeral: Esquema.numero,
  objeto: Esquema.caracter,
  formaPagamento: Esquema.caracter,
  prazoEntrega: Esquema.caracter
]

fonteDinamica = Dados.dinamico.v2.novo(esquema)

//------------------------------ montagem dos dados ------------------------------------------------------------


formataCPFCNPJ = {numero ->
  if ((numero.removeEspacos().length() > 0) || (numero == null)){
    numero = numero.replaceAll('^0123456789','')
    if (numero.tamanho() == 11){
      mascara = ~/(\d{3})(\d{3})(\d{3})(\d{2})/
      numero.replaceAll(mascara){ documento, a, b, c, d ->
        docFormatado = "${a}.${b}.${c}-${d}"
      }
    }else{
      mascara = ~/(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})/
      numero.replaceAll(mascara){ cnpj, a, b, c, d, e ->
        docFormatado = "${a}.${b}.${c}/${d}-${e}"
      } 
    }  
    retornar docFormatado
  }else{
    retornar ''
  }
}


//------------------------------ Licitação

fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
filtroProcesso = "entidade.id = " + p_entidade + " and parametroExercicio.exercicio = " + p_exercicio + " and id = " + p_processo
dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(campos: "formaContratacao.numeroSequencial, formaContratacao.anoSequencial, numeroProcesso, objeto, formaPagamento.descricao, prazoEntrega.descricao", criterio: filtroProcesso)
numeroLicitacao = ""
auxProcesso = 0
objeto = ""
formaPagamento = ""
prazoEntrega = ""

percorrer (dadosProcessosAdministrativos) { itemProcessosAdministrativos ->
  numeroLicitacao = itemProcessosAdministrativos.formaContratacao.numeroSequencial + "/" + itemProcessosAdministrativos.formaContratacao.anoSequencial
  auxProcesso = itemProcessosAdministrativos.numeroProcesso
  objeto = itemProcessosAdministrativos.objeto
  formaPagamento = itemProcessosAdministrativos.formaPagamento.descricao
  prazoEntrega = itemProcessosAdministrativos.prazoEntrega.descricao
  
  imprimir itemProcessosAdministrativos
}
imprimir "Número da licitação: " + numeroLicitacao
imprimir "---------------------"


//------------------------------ Fornecedor

fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;
filtroFornecedor = "id = " + p_fornecedor
dadosParticipantes = fonteParticipantes.busca(campos: "fornecedor(pessoa(nome, cpfCnpj, id))", criterio: filtroFornecedor)
auxFornecedor = ""
nomeFornecedor = ""
CNPJFornecedor = ""

percorrer (dadosParticipantes) { itemParticipantes ->
  auxFornecedor = itemParticipantes.fornecedor.pessoa.id
  nomeFornecedor = itemParticipantes.fornecedor.pessoa.nome
  CNPJFornecedor = formataCPFCNPJ(itemParticipantes.fornecedor.pessoa.cpfCnpj)
}
imprimir "Nome do fornecedor: " + nomeFornecedor
imprimir "CNPJ do fornecedor: " + CNPJFornecedor

fornecedorEndereco = ""
FiltroFornecedorPessoa = "pessoa.id = " + auxFornecedor
Dados.compras.v1.pessoas.enderecos.busca(campos: "cep, logradouro(nome), numero, bairro(nome), municipio(nome), logradouro.municipio.estado.uf", criterio: FiltroFornecedorPessoa).each{ ifend ->
  fornecedorEndereco = ifend.logradouro.nome + ", nº " + ifend.numero + ", bairro: " + ifend. bairro.nome + ", cidade: " + ifend.municipio.nome + ", CEP: " + ifend.cep + ", UF: " + ifend.logradouro.municipio.estado.uf
}
imprimir "Endereço do fornecedor: " + fornecedorEndereco
imprimir "---------------------"


//------------------------------ Ata

fonteAtasregistropreco = Dados.compras.v1.atasregistropreco;
filtroAta = "entidade.id = " + p_entidade + " and processoAdministrativo.parametroExercicio.exercicio = " + p_exercicio + " and processoAdministrativo.id = " + p_processo
dadosAtasregistropreco = fonteAtasregistropreco.busca(campos: "entidade(id, nome), processoAdministrativo(parametroExercicio(exercicio), numeroProcesso), numeroAta, fornecedor(pessoa(nome, cpfCnpj, id)), dataAssinatura", criterio: filtroAta)
dataAssinatura = ""
numeroAta = ""

percorrer (dadosAtasregistropreco) { itemAtasregistropreco ->
  se(itemAtasregistropreco.fornecedor.pessoa.id == auxFornecedor){
    dataAssinatura = itemAtasregistropreco.dataAssinatura.format("dd/MM/yyyy")
    numeroAta = itemAtasregistropreco.numeroAta
  }
}
imprimir "Data de assinatura da ata: " + dataAssinatura
imprimir "Número da ata: " + numeroAta
imprimir "---------------------"


//------------------------------ Itens do fornecedor

fonteClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
filtroFornecedorItens = "entidade.id = " + p_entidade + " and processoAdministrativo.parametroExercicio.exercicio = " + p_exercicio + " and processoAdministrativo.id = " + p_processo + " and situacao = 'VENCEU'" + " and participante.id = " + p_fornecedor
dadosClassificacoes = fonteClassificacoes.busca(campos: "situacao, itemPropostaParticipante(item(numero)), participante.fornecedor.pessoa.nome, lote(numeroLote), itemPropostaParticipante(item(numero, material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), quantidade), marca, valorUnitarioPercentual, valorTotal)", criterio: filtroFornecedorItens)

mapaItens = []
auxProcessoADM = auxProcesso + "/" + p_exercicio
totalGeral = 0

imprimir "Itens: "
percorrer (dadosClassificacoes) { itemClassificacoes ->
  imprimir itemClassificacoes
  
  totalGeral = totalGeral + itemClassificacoes.itemPropostaParticipante.valorTotal
  mapaItens << [
    numeroLote: itemClassificacoes.lote.numeroLote,
    numeroItem: itemClassificacoes.itemPropostaParticipante.item.numero,
    itemDescricao: itemClassificacoes.itemPropostaParticipante.item.material.descricao,
    itemEspecificacao: itemClassificacoes.itemPropostaParticipante.item.materialEspecificacao.descricao,
    itemMarca: itemClassificacoes.itemPropostaParticipante.marca,
    itemUM: itemClassificacoes.itemPropostaParticipante.item.material.unidadeMedida.simbolo,
    itemQuantidade: itemClassificacoes.itemPropostaParticipante.item.quantidade,
    itemValorUnitario: itemClassificacoes.itemPropostaParticipante.valorUnitarioPercentual,
    itemValorTotal: itemClassificacoes.itemPropostaParticipante.valorTotal,
    parametroEspecificacao: p_especificacao
  ]
}
imprimir "---------------------"


//------------------------------ Assinatura e inserir linha

fonteMembros = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.membros;
filtroSessao = "sessaoJulgamento.entidade.id = " + p_entidade + " and sessaoJulgamento.processoAdministrativo.parametroExercicio.exercicio = " + p_exercicio + " and sessaoJulgamento.processoAdministrativo.id = " + p_processo
dadosMembros = fonteMembros.busca(campos: "sessaoJulgamento(entidade(id, nome), processoAdministrativo(parametroExercicio(exercicio), id, numeroProcesso), tipoSessaoJulgamento(classificacao, descricao), id, numeroSessao), membroComissao(atribuicao, responsavel(pessoa(nome), cargo(nome)))", criterio: filtroSessao)
mapaSessao = []

percorrer (dadosMembros) { itemMembros ->
  mapaSessao << [
    nome: itemMembros.membroComissao.responsavel.pessoa.nome,
    cargo: itemMembros.membroComissao.responsavel.cargo.nome,
    atribuicao: itemMembros.membroComissao.atribuicao
  ]
}
imprimir "Assinatura sessão de julgamento: " + mapaSessao
imprimir "---------------------"

fonteFormasContratacao = Dados.compras.v1.processosAdministrativos.formasContratacao;
filtroContratacao = "entidade.id = " + p_entidade
dadosFormasContratacao = fonteFormasContratacao.busca(campos: "responsavel(pessoa(nome)), responsavel.cargo.nome, responsavel.funcao, processoAdministrativo.parametroExercicio.exercicio", criterio: filtroContratacao)

percorrer (dadosFormasContratacao) { itemFormasContratacao ->
  se(itemFormasContratacao.processoAdministrativo.parametroExercicio.exercicio.toString() == p_exercicio.toString()){
    se(itemFormasContratacao.id.toString() == p_processo.toString()){
      imprimir "Assinatura autoridade competente: " + itemFormasContratacao.responsavel.pessoa.nome + " - " + itemFormasContratacao.responsavel.funcao
      
      fonteDinamica.inserirLinha(
        fornecedor: nomeFornecedor,
        fornecedorCNPJ: CNPJFornecedor,
        fornecedorEndereco: fornecedorEndereco,
        processo: auxProcessoADM,
        numeroAta: numeroAta,
        numeroLicitacao: numeroLicitacao,
        dataAssinatura: dataAssinatura,
        listaItens: mapaItens,
        listaAssinantes: mapaSessao,
        autoridadeCompetente: itemFormasContratacao.responsavel.pessoa.nome,
        autoridadeCompetenteAtribuicao: itemFormasContratacao.responsavel.funcao,
        totalGeral: totalGeral,
        objeto: objeto,
        formaPagamento: formaPagamento,
        prazoEntrega: prazoEntrega
      )
    }
  }
}
imprimir "---------------------"


retornar fonteDinamica