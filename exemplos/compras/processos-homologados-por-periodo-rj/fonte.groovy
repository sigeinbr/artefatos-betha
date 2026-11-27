/*Pedro Souza - pedro.henrique2 - Atualizado dia 03/12/2025, ticket 59693, inclusão do número e ano do protocolo.*/

esquema = [
  /*Campos Cabeçalho*/
  entidade_nome: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_complemento: Esquema.caracter,
  entidade_email: Esquema.caracter,
  numProcesso: Esquema.caracter,
  //Campos conteudo
  numAnoProcesso: Esquema.caracter,
  numProtocolo: Esquema.caracter,
  anoProtocolo: Esquema.caracter,
  dataHomologacao: Esquema.caracter,
  numAnoLicitacao: Esquema.caracter,
  modalidade: Esquema.caracter,
  formaJulgamento: Esquema.caracter,
  objeto: Esquema.caracter,
  nomeFornec: Esquema.caracter,
  cpfCnpjFornec: Esquema.caracter,
  valorHomologado: Esquema.numero,
  valorPrevisto: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema);

//parametros relatório
entidade = parametros.entidade.selecionado.valor?:"";
dataInicial = parametros.dataInicial.valor?:"";
dataFinal = parametros.dataFinal.valor?:"";
p_modalidade = parametros.p_modalidade.selecionados.valor?:null;

dataInicialFormat = dataInicial.format("yyyy-MM-dd") + ' 00:00:00'
dataFinalFormat = dataFinal.format("yyyy-MM-dd") + ' 23:59:59'

totalGeral = 0

/*Variaveis cabeçalho*/
entidadeNome = ""
entidadeCnpj = ""
entidadeBairro = ""
entidadeEndereco = ""
entidadeNumero = ""
entidadeCep = ""
entidadeTelefone = ""
entidadeNomeMunicipio = ""
entidadeSite = ""
entidadeComplemento = ""
entidadeEmail = ""
entidadeNomeEstado = ""


fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;
filtro = "entidade.id = $entidade and (tipoAto = 'HOMOLOGACAO_E_ADJUDICACAO' or tipoAto = 'HOMOLOGACAO_RATIFICACAO') and dhAto >= '$dataInicialFormat' and dhAto <= '$dataFinalFormat' "


dadosAtosFinais = fonteAtosFinais.busca(criterio: filtro, campos: "id, entidade(site,id, nome, sigla, cnpj, bairro, endereco, cep, numero, complemento, telefone, fax, email, site, esfera, codigoTce, fusoHorario, horarioAtendimento, rpps, nomeEstado, nomeMunicipio), processoAdministrativo(formaJulgamento.descricao,formaContratacao.modalidade.descricao,formaContratacao.numeroSequencial,formaContratacao.anoSequencial, id,formaJulgamento(descricao, tipoLicitacao), numeroProcesso, dataProcesso, numeroProtocolo, anoProtocolo, valorTotalItens, objeto, situacao, parametroExercicio(exercicio)), tipoAto, dhAto")

mapaProcesso = [:]
chaveProcesso = 0
valorHomologado = 0
valorPrevisto = 0
nomeFornec = ""

if(p_modalidade !=null){
  dadosAtosFinais=dadosAtosFinais.collect{it}.findAll{it.processoAdministrativo.formaContratacao.modalidade.descricao in p_modalidade}
  dadosAtosFinais.collect{imprimir "TESTE: "+it.processoAdministrativo.formaContratacao.modalidade.descricao}
}

percorrer (dadosAtosFinais) { itemAtosFinais ->
  entidadeNome = itemAtosFinais.entidade.nome?:""
  entidadeCnpj = itemAtosFinais.entidade.cnpj?:""
  entidadeBairro = itemAtosFinais.entidade.bairro?:""
  entidadeEndereco = itemAtosFinais.entidade.endereco?:""
  entidadeNumero = itemAtosFinais.entidade.numero?:""
  entidadeCep = itemAtosFinais.entidade.cep?:""
  entidadeTelefone = itemAtosFinais.entidade.telefone?:""
  entidadeNomeMunicipio = itemAtosFinais.entidade.nomeMunicipio?:""
  entidadeSite = itemAtosFinais.entidade.site?:""
  entidadeComplemento = itemAtosFinais.entidade.complemento?:""
  entidadeEmail = itemAtosFinais.entidade.email?:""
  entidadeNomeEstado = itemAtosFinais.entidade.nomeEstado?:""
  
  chaveProcesso = itemAtosFinais.processoAdministrativo.numeroProcesso+ '/' + itemAtosFinais.processoAdministrativo.parametroExercicio.exercicio
  idProcesso = itemAtosFinais.processoAdministrativo.id 
  
  //valor total menor preço/item
  listaItLotesVencedores = []
  
  fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
  
  filtroItens = "entidade.id = $entidade and situacao in ('VENCEU','CREDENCIADO') and processoAdministrativo.id = $idProcesso"
  
  dadosItens = fonteItens.busca(criterio: filtroItens, campos: "percentualPropostoDecimal, processoAdministrativo(id,dataProcesso, numeroProcesso, objeto,valorTotalItens, formaJulgamento(formaEspecial,tipoJulgamento),entidade(id, nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),parametroExercicio(exercicio),formaContratacao(modalidade(sigla,descricao), numeroSequencial, dataAberturaEnvelope)),itemPropostaParticipante(item(total,numero,configuracao(material(descricao,unidadeMedida(simbolo)),materialEspecificacao(descricao))),quantidade,valorUnitarioPercentual, valorTotal,marca),lote(numeroLote,id),participante(id,fornecedor(pessoa(id,nome,cpfCnpj),situacao)),participante(consorcio(nomeConsorcio))", ordenacao: "processoAdministrativo.numeroProcesso")
  
  idProc = 0;
  valorTotal = 0
  percorrer (dadosItens) { itemItens -> 
    
    chave = [
      idProcesso: itemItens.processoAdministrativo.id,
      idPart: itemItens.participante.fornecedor.pessoa.id
    ]
    
    se(!mapaProcesso[chave]){
      mapaProcesso[chave] = [
        numProcesso: itemAtosFinais.processoAdministrativo.numeroProcesso,
        numAnoProcesso: chaveProcesso,
        numProtocolo: itemAtosFinais.processoAdministrativo.numeroProtocolo,
        anoProtocolo: itemAtosFinais.processoAdministrativo.anoProtocolo,
        dataHomologacao: itemAtosFinais.dhAto,
        numAnoLicitacao: itemAtosFinais.processoAdministrativo.formaContratacao.numeroSequencial + '/' + itemAtosFinais.processoAdministrativo.formaContratacao.anoSequencial,
        modalidade: itemAtosFinais.processoAdministrativo.formaContratacao.modalidade.descricao,
        formaJulgamento: itemAtosFinais.processoAdministrativo.formaJulgamento.descricao,
        objeto: itemAtosFinais.processoAdministrativo.objeto,
        nomeFornec: itemItens.participante.fornecedor.pessoa.nome,
        cpfCnpjFornec: itemItens.participante.fornecedor.pessoa.cpfCnpj,
        valorHomologado: valorHomologado,
        valorPrevisto: valorPrevisto
      ]
    }
    
    numLote = itemItens.lote.numeroLote?:0;
    idPart = itemItens.participante.id
    idLote = itemItens.lote.id
    idProc = itemItens.processoAdministrativo.id
    idFornec = itemItens.participante.fornecedor.pessoa.id
    nomeFornec = itemItens.participante.fornecedor.pessoa.nome
    tipoJulgamento = itemItens.processoAdministrativo.formaJulgamento.tipoJulgamento
    
    if(tipoJulgamento == 'ITEM'){
      imprimir "ITEM"
      se(mapaProcesso[chave]){
        mapaProcesso[chave].nomeFornec = nomeFornec;
        mapaProcesso[chave].valorHomologado += itemItens.itemPropostaParticipante.valorTotal?:0.0;
        mapaProcesso[chave].valorPrevisto += itemItens.itemPropostaParticipante.item.total?:0.0
      }
    }
    
    else if (tipoJulgamento == 'LOTE'){
      imprimir "LOTE"
      fonteParticItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
      filtroParticItens = "processoAdministrativo.id = $idProc and participante.id = $idPart"
      
      dadosParticItens = fonteParticItens.busca(criterio: filtroParticItens, campos: "item(total,configuracao(valorTotal)),quantidade,valorUnitarioPercentual, valorTotal,marca,processoAdministrativo(valorTotalItens,numeroProcesso,dataProcesso,formaContratacao(numeroSequencial, dataAberturaEnvelope, modalidade(sigla,descricao)),parametroExercicio(exercicio), entidade(nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),objeto),item(total,material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), numero, loteItem(id(processoAdministrativoLote(numeroLote)))), participante(fornecedor(pessoa(nome))),participanteClassificacao(situacao)", ordenacao: "processoAdministrativo.numeroProcesso")
      
      percorrer (dadosParticItens) { itemParticItens ->
        if(itemItens.processoAdministrativo.formaJulgamento.formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
          valorTotalPerc = ((1 - (itemItens.percentualPropostoDecimal/100)) * itemParticItens.item.total)
        }else if(itemItens.processoAdministrativo.formaJulgamento.formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){          
          valorTotalPerc = ((1 + (itemItens.percentualPropostoDecimal/100)) * itemParticItens.item.total)   
        }
        
        if(itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote == numLote){ 
          se(mapaProcesso[chave]){
            mapaProcesso[chave].nomeFornec = nomeFornec;
            mapaProcesso[chave].valorHomologado += itemParticItens.valorTotal?:0.0
            mapaProcesso[chave].valorPrevisto += itemParticItens.item.total?:0.0
          }
        }
      }
      
    } else {
      imprimir "GLOBAL"
      //Aqui busca a forma de julgamento global
      fonteGlobal = Dados.compras.v1.processosAdministrativos.itens;
      
      filtroGlobal = "configuracao.processoAdministrativo.id = $idProc"
      
      dadosGlobal = fonteGlobal.busca(criterio: filtroGlobal, campos: "configuracao(quantidade,valorTotal,valorUnitario), material(descricao, unidadeMedida(simbolo)),materialEspecificacao(descricao),numero")
      
      percorrer (dadosGlobal) { fonteGlobal -> 
        
        fontePropostaGlobal = Dados.compras.v1.processosAdministrativos.participantes.itens;
        
        filtroPropostaGlobal = "processoAdministrativo.id = $idProc and participante.fornecedor.id = $idFornec and item.numero = $fonteGlobal.numero"
        
        dadosPropostaGlobal = fontePropostaGlobal.busca(criterio: filtroPropostaGlobal, campos: "quantidade,valorUnitarioPercentual, valorTotal,marca, item.total", primeiro: true)
        se(mapaProcesso[chave]){
          mapaProcesso[chave].nomeFornec = nomeFornec;
          mapaProcesso[chave].valorHomologado += dadosPropostaGlobal.valorTotal?:0.0
          mapaProcesso[chave].valorPrevisto += dadosPropostaGlobal.item.total?:0.0
        }
      }  
    }
  }
}
mapaProcesso = mapaProcesso.sort{ it.value.dataHomologacao}

mapaProcesso.each{k, v ->
  imprimir "$k --- $v"
  //imprimir "$v.numAnoProcesso"
  
  fonte.inserirLinha(
    entidade_nome: entidadeNome,
    entidade_cnpj: entidadeCnpj,
    entidade_bairro: entidadeBairro,
    entidade_endereco: entidadeEndereco, 
    entidade_numero: entidadeNumero,
    entidade_cep: entidadeCep,
    entidade_telefone: entidadeTelefone,
    entidade_nomeMunicipio: entidadeNomeMunicipio,
    entidade_nomeEstado: entidadeNomeEstado,
    entidade_site: entidadeSite,
    entidade_email: entidadeEmail,
    entidade_complemento: entidadeComplemento,
    numProcesso: v.numProcesso,
    numAnoProcesso: v.numAnoProcesso,
    numProtocolo: v.numProtocolo,
    anoProtocolo: v.anoProtocolo,
    dataHomologacao: v.dataHomologacao.formatar("dd/MM/yyyy"),
    numAnoLicitacao: v.numAnoLicitacao,
    modalidade: v.modalidade,
    formaJulgamento: v.formaJulgamento,
    objeto: v.objeto,
    nomeFornec: v.nomeFornec,
    cpfCnpjFornec: v.cpfCnpjFornec,
    valorPrevisto: Numeros.arredonda(v.valorPrevisto,2),
    valorHomologado: Numeros.arredonda(v.valorHomologado,2)
  );
  
}

retornar fonte;