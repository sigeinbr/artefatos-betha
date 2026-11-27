esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  numeroProcesso: Esquema.caracter,
  numeroLicitacao: Esquema.caracter,
  modalidade: Esquema.caracter,
  objeto: Esquema.caracter,
  
  //listItens: Esquema.objeto([
  nomeFornecedor: Esquema.caracter,
  numeroItem: Esquema.inteiro,
  descricaoItem: Esquema.caracter,
  marca: Esquema.caracter,
  quantidade: Esquema.numero,
  unidadeMedida: Esquema.caracter,
  desconto: Esquema.numero,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  situacao: Esquema.caracter,
  classificacao: Esquema.inteiro,
  //])
  
  listMembrosSessao: Esquema.objeto([
    nome: Esquema.caracter,
    atribuicao: Esquema.caracter,
    nomeMunicipio: Esquema.caracter,
  ])
]

// PARÂMETROS
pEntidade = parametros.pEntidade.selecionado.valor
pNumeroSessao = parametros.numeroSessao?.valor
pFornecedores = parametros.pFornecedores?.selecionados?.valor?.collect{it.toLong()}
pItens = parametros.pItens?.selecionados?.valor?.collect{it.toLong()}
pProcesso = parametros.pProcesso.selecionado.valor

// FONTES
fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.compras.v1.entidades
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
fonteClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;

// DADOS DA ENTIDADE
fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj, true);
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades.cep);  
  entidade_telefone = formatarTelefone(itemEntidades.telefone);
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

// CRITÉRIO DOS ITENS
filtroProcessos = "id = $pProcesso"
filtroSessao = "sessaoJulgamento.processoAdministrativo.id = $pProcesso"
filtroClassificacoes = "processoAdministrativo.id = $pProcesso"

if(pNumeroSessao){
  filtroSessao += " and sessaoJulgamento.numeroSessao = $pNumeroSessao"
}

if(pFornecedores){
  filtroClassificacoes += " and participante.fornecedor.id in (${pFornecedores.join(', ')})"
}

/*if(pItens){
  filtroClassificacoes += " and itemPropostaParticipante.item.material.id in (${pItens.join(', ')})"
}*/

listMembros = []

fonteMembros = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.membros;

dadosMembros = fonteMembros.busca(criterio: filtroSessao, campos: "id, membroComissao(atribuicao, id, responsavel(cargo(nome), pessoa(id, nome)))").each{ itemMembros ->
  listMembros << [
    nome: itemMembros.membroComissao.responsavel.pessoa.nome,
    atribuicao: itemMembros.membroComissao.$atribuicao.valor,
    nomeMunicipio: entidade_nomeMunicipio,
  ]
}

dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessos, campos: "id, numeroProcesso, dataProcesso, objeto, formaContratacao(id, numeroSequencial, modalidade(descricao, sigla)), formaJulgamento(formaEspecial, tipoJulgamento)").each{ itemProcessosAdministrativos ->
  
  numeroProcesso = itemProcessosAdministrativos.numeroProcesso + "/" + itemProcessosAdministrativos.dataProcesso.ano
  numeroLicitacao = itemProcessosAdministrativos.formaContratacao.numeroSequencial + "/" + itemProcessosAdministrativos.dataProcesso.ano + " - " + itemProcessosAdministrativos.formaContratacao.modalidade.sigla
  modalidade = itemProcessosAdministrativos.formaContratacao.modalidade.descricao
  objeto = itemProcessosAdministrativos.objeto
  formaJulgamento = itemProcessosAdministrativos.formaJulgamento.tipoJulgamento
  formaEspecial = itemProcessosAdministrativos.formaJulgamento.formaEspecial
}

if(pItens && formaJulgamento == "ITEM"){
  filtroClassificacoes += " and itemPropostaParticipante.item.material.id in (${pItens.join(', ')})"
}

fornecedorAtual = 0
ultimaColocacao = 0
registro = []

dadosClassificacoes = fonteClassificacoes.busca(ordenacao: "classificacao desc", criterio: filtroClassificacoes, campos: "classificacao, lote(id), processoAdministrativo(id, formaJulgamento(formaEspecial)), participante(consorcio(cnpj, fornecedor(id, pessoa(cpfCnpj, nome))), tipoParticipacaoType, fornecedor(id, pessoa(cpfCnpj, nome))), itemPropostaParticipante(participanteClassificacao(classificacao), quantidade, valorUnitarioPercentual, valorTotal, item(numero, configuracao(valorUnitario), material(id, descricao, unidadeMedida(simbolo))), marca), situacao").each{ itemClassificacoes ->
  
  /*if(ultimaColocacao == 0){
ultimaColocacao = itemClassificacoes.classificacao
}*/
  
  if(formaJulgamento == "ITEM"){
    
    if(itemClassificacoes.participante.tipoParticipacaoType == 'INDIVIDUAL'){
      nomeFornecedor = itemClassificacoes.participante.fornecedor.pessoa.nome
    }else{
      nomeFornecedor = itemClassificacoes.participante.consorcio.fornecedor.pessoa.nome
    }
    
    valorUnitario = formaEspecial == 'MENOR_TAXA_ADMINISTRATIVA' ? itemClassificacoes.itemPropostaParticipante.item.configuracao.valorUnitario : ((formaEspecial == 'MAIOR_DESCONTO_ITEM') || (formaEspecial == 'MAIOR_DESCONTO_TABELA')) ? 0 : itemClassificacoes.itemPropostaParticipante.valorUnitarioPercentual
    
    numeroItem = itemClassificacoes.itemPropostaParticipante.item.numero
    descricaoItem = itemClassificacoes.itemPropostaParticipante.item.material.descricao
    marca = itemClassificacoes.itemPropostaParticipante.marca
    quantidade = itemClassificacoes.itemPropostaParticipante.quantidade
    unidadeMedida = itemClassificacoes.itemPropostaParticipante.item.material.unidadeMedida.simbolo
    desconto = 0.00
    valorTotal = itemClassificacoes.itemPropostaParticipante.valorTotal
    situacao = formatarSituacao(itemClassificacoes.situacao)
    classificacao = itemClassificacoes.itemPropostaParticipante.participanteClassificacao.classificacao
    
    registro << [
      entidade_cnpj: entidade_cnpj,
      entidade_endereco: entidade_endereco,
      entidade_numero: entidade_numero,
      entidade_bairro: entidade_bairro,
      entidade_nomeMunicipio: entidade_nomeMunicipio,
      entidade_nomeEstado: entidade_nomeEstado,
      entidade_cep: entidade_cep,
      entidade_telefone: entidade_telefone,
      entidade_email: entidade_email,
      entidade_site: entidade_site,
      
      numeroProcesso: numeroProcesso,
      numeroLicitacao: numeroLicitacao,
      modalidade: modalidade,
      objeto: objeto,
      
      nomeFornecedor: nomeFornecedor,
      numeroItem: numeroItem,
      descricaoItem: descricaoItem,
      marca: marca,
      quantidade: quantidade,
      unidadeMedida: unidadeMedida,
      desconto: desconto,
      valorUnitario: valorUnitario,
      valorTotal: valorTotal,
      situacao: situacao,
      classificacao: classificacao,
      
      listMembrosSessao: listMembros,
    ]
    
  }else if(formaJulgamento == "LOTE"){
    
    fornecedorCnpj = itemClassificacoes.participante.fornecedor.pessoa.cpfCnpj == "" ?  itemClassificacoes.participante.consorcio.fornecedor.pessoa.cpfCnpj  : itemClassificacoes.participante.fornecedor.pessoa.cpfCnpj
    
    filtroItens = "item.loteItem.id.processoAdministrativoLote.id = $itemClassificacoes.lote.id and processoAdministrativo.id = $itemClassificacoes.processoAdministrativo.id and (participante.fornecedor.id = $itemClassificacoes.participante.fornecedor.id or participante.consorcio.cnpj = '$fornecedorCnpj')"
    
    if(pItens){
      filtroItens += " and item.material.id in (${pItens.join(', ')})"
    }
    
    dadosItens = fonteItens.busca(criterio: filtroItens, campos: "valorTotal, quantidade, marca, participante(tipoParticipacaoType, fornecedor(pessoa(nome)), consorcio(fornecedor(pessoa(nome)))), item(numero, material(descricao, unidadeMedida(simbolo)), configuracao(tipoBeneficio, valorUnitario, quantidade, valorTotal), quantidade), valorUnitarioPercentual").each{ itemItens ->
      
      if(itemItens.participante.tipoParticipacaoType == 'INDIVIDUAL'){
        nomeFornecedor = itemItens.participante.fornecedor.pessoa.nome
      }else{
        nomeFornecedor = itemItens.participante.consorcio.fornecedor.pessoa.nome
      }
      
      valorUnitario = formaEspecial == 'MENOR_TAXA_ADMINISTRATIVA' ? itemItens.item.configuracao.valorUnitario : ((formaEspecial == 'MAIOR_DESCONTO_ITEM') || (formaEspecial == 'MAIOR_DESCONTO_TABELA')) ? 0 : itemItens.valorUnitarioPercentual
      
      numeroItem = itemItens.item.numero
      descricaoItem = itemItens.item.material.descricao
      marca = itemItens.marca
      quantidade = itemItens.quantidade
      unidadeMedida = itemItens.item.material.unidadeMedida.simbolo
      desconto = 0.00
      valorTotal = itemItens.valorTotal
      situacao = formatarSituacao(itemClassificacoes.situacao)
      classificacao = itemClassificacoes.classificacao
      
      registro << [
        entidade_cnpj: entidade_cnpj,
        entidade_endereco: entidade_endereco,
        entidade_numero: entidade_numero,
        entidade_bairro: entidade_bairro,
        entidade_nomeMunicipio: entidade_nomeMunicipio,
        entidade_nomeEstado: entidade_nomeEstado,
        entidade_cep: entidade_cep,
        entidade_telefone: entidade_telefone,
        entidade_email: entidade_email,
        entidade_site: entidade_site,
        
        numeroProcesso: numeroProcesso,
        numeroLicitacao: numeroLicitacao,
        modalidade: modalidade,
        objeto: objeto,
        
        nomeFornecedor: nomeFornecedor,
        numeroItem: numeroItem,
        descricaoItem: descricaoItem,
        marca: marca,
        quantidade: quantidade,
        unidadeMedida: unidadeMedida,
        desconto: desconto,
        valorUnitario: valorUnitario,
        valorTotal: valorTotal,
        situacao: situacao,
        classificacao: classificacao,
        
        listMembrosSessao: listMembros,
      ]
    }
    
  }else{
    
    fornecedorProposta = itemClassificacoes.participante.fornecedor.id == 0 ?  itemClassificacoes.participante.consorcio.fornecedor.id  : itemClassificacoes.participante.fornecedor.id
    
    imprimir 'fornecedorAtual: ' + fornecedorAtual
    imprimir 'fornecedorProposta: ' + fornecedorProposta 
    
    if(fornecedorAtual != fornecedorProposta) {
      fornecedorAtual = fornecedorProposta
      fornecedorCnpj = itemClassificacoes.participante.fornecedor.pessoa.cpfCnpj == "" ?  itemClassificacoes.participante.consorcio.fornecedor.pessoa.cpfCnpj  : itemClassificacoes.participante.fornecedor.pessoa.cpfCnpj
      
      filtroItens = "processoAdministrativo.id = $pProcesso and (participante.fornecedor.id = $fornecedorProposta or participante.consorcio.cnpj = '$fornecedorCnpj')"
      
      if(pItens){
        filtroItens += " and item.material.id in (${pItens.join(', ')})"
      }
      
      dadosItens = fonteItens.busca(criterio: filtroItens, campos: "participante(tipoParticipacaoType, fornecedor(pessoa(nome)), consorcio(fornecedor(pessoa(nome)))), item(numero, material(descricao, unidadeMedida(simbolo)), configuracao(tipoBeneficio, valorUnitario, quantidade, valorTotal), quantidade), valorUnitarioPercentual").each{ itemItens ->
        
        if(itemItens.participante.tipoParticipacaoType == 'INDIVIDUAL'){
          nomeFornecedor = itemItens.participante.fornecedor.pessoa.nome
        }else{
          nomeFornecedor = itemItens.participante.consorcio.fornecedor.pessoa.nome
        }
        
        valorUnitario = formaEspecial == 'MENOR_TAXA_ADMINISTRATIVA' ? itemItens.item.configuracao.valorUnitario : ((formaEspecial == 'MAIOR_DESCONTO_ITEM') || (formaEspecial == 'MAIOR_DESCONTO_TABELA')) ? 0 : itemItens.valorUnitarioPercentual
        
        numeroItem = itemItens.item.numero
        descricaoItem = itemItens.item.material.descricao
        marca = itemItens.marca
        quantidade = itemItens.quantidade
        unidadeMedida = itemItens.item.material.unidadeMedida.simbolo
        desconto = 0.00
        valorTotal = itemItens.valorTotal
        situacao = formatarSituacao(itemClassificacoes.situacao)
        classificacao = itemClassificacoes.classificacao
        
        
        registro << [
          entidade_cnpj: entidade_cnpj,
          entidade_endereco: entidade_endereco,
          entidade_numero: entidade_numero,
          entidade_bairro: entidade_bairro,
          entidade_nomeMunicipio: entidade_nomeMunicipio,
          entidade_nomeEstado: entidade_nomeEstado,
          entidade_cep: entidade_cep,
          entidade_telefone: entidade_telefone,
          entidade_email: entidade_email,
          entidade_site: entidade_site,
          
          numeroProcesso: numeroProcesso,
          numeroLicitacao: numeroLicitacao,
          modalidade: modalidade,
          objeto: objeto,
          
          nomeFornecedor: nomeFornecedor,
          numeroItem: numeroItem,
          descricaoItem: descricaoItem,
          marca: marca,
          quantidade: quantidade,
          unidadeMedida: unidadeMedida,
          desconto: desconto,
          valorUnitario: valorUnitario,
          valorTotal: valorTotal,
          situacao: situacao,
          classificacao: classificacao,
          
          listMembrosSessao: listMembros,
        ]
        
      }
    }
  }
}

registro = registro.sort{ a, b -> a.numeroItem <=> b.numeroItem ?: a.classificacao <=> b.classificacao }

imprimir 'registro: ' + registro

registro.each{
  fonte.inserirLinha(it)
}
/*fonte.inserirLinha(
entidade_cnpj: entidade_cnpj,
entidade_endereco: entidade_endereco,
entidade_numero: entidade_numero,
entidade_bairro: entidade_bairro,
entidade_nomeMunicipio: entidade_nomeMunicipio,
entidade_nomeEstado: entidade_nomeEstado,
entidade_cep: entidade_cep,
entidade_telefone: entidade_telefone,
entidade_email: entidade_email,
entidade_site: entidade_site,

processo: numeroProcesso,
licitacao: numeroLicitacao,
modalidade: modalidade,
objeto: objeto,

listaItens: linha,
)*/


//Funções reservadas
def formataCpfCnpj(pCpfCnpj, ehEntidade){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      }else{
        return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      }
      
    } else if (pCpfCnpj.length() == 14) {
      if(ehEntidade){
        return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }else{
        return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }
    }
  }
  return ""
}

def formataCep(pCep){
  if(pCep){
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone){
  if(pTelefone){
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    }
    else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
  
}

def formatarSituacao(pSituacao){
  switch (pSituacao) {
    case "NAO_ANALISADO": situacaoFormatada = "Não analisado"; break;
    case "VENCEU": situacaoFormatada = "Venceu"; break;
    case "PERDEU": situacaoFormatada = "Perdeu"; break;
    case "NAO_COTOU": situacaoFormatada = "Não cotou"; break;
    case "EMPATE_REAL": situacaoFormatada = "Empate real"; break;
    case "EMPATE_FICTO": situacaoFormatada = "Empate ficto"; break;
    case "DESCLASSIFICADO": situacaoFormatada = "Desclassificado"; break;
    case "CLASSIFICADO_LANCE": situacaoFormatada = "Classificado no lance"; break;
    case "DESCLASSIFICADO_LANCE": situacaoFormatada = "Desclassificado no lance"; break;
    case "CANCELADO": situacaoFormatada = "Cancelado"; break;
    case "CREDENCIADO": situacaoFormatada = "Credenciado"; break;
    case "DESCREDENCIADO": situacaoFormatada = "Descredenciado"; break;
    case "EMPATE_FICTO_MPE_LOCAL": situacaoFormatada = "Empate ficto MPE local"; break;
    case "INABILITADO": situacaoFormatada = "Inabilitado"; break;
    case "EX_VENCEDOR": situacaoFormatada = "Ex-vencedor"; break;
    case "VENCEU_PARCIALMENTE": situacaoFormatada = "Venceu parcialmente"; break;
    default: situacaoFormatada = pSituacao ?: ""; break;
  }
  
  return situacaoFormatada
}

retornar fonte