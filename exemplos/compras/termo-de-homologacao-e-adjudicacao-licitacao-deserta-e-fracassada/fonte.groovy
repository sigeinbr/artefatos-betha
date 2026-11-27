//imprimir "LINHA 1 CONFORME O ERRO DA IMAGEM"
/*termo de homologação e Adjudicação (por item, por lote, global)*/

esquema = [
  //Campos das entidades
  entidadeNome: Esquema.caracter,
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  //Campos do Processo ADM. 
  exercProc: Esquema.inteiro,
  numProc: Esquema.inteiro,
  objeto: Esquema.caracter,
  numeroLicitacao: Esquema.inteiro,
  anoLicitacao: Esquema.inteiro,
  siglaModalidade: Esquema.caracter,
  descModalidade: Esquema.caracter,
  modalidade: Esquema.caracter,
  situacao: Esquema.caracter,
  dataHomologacao:Esquema.caracter,
  dataProcesso: Esquema.caracter,
  idProc:Esquema.inteiro,
  situacaoProc: Esquema.caracter,
  //Campos dos itens/lotes do Processo
  nomeFornec: Esquema.caracter,
  descMaterial: Esquema.caracter,
  descEspecificacao: Esquema.caracter,
  numeroItem: Esquema.inteiro,
  numLote: Esquema.inteiro,
  quantidadeItem: Esquema.numero,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  totalGeral: Esquema.numero,
  medidaItem: Esquema.caracter,
  nomeResponsavel: Esquema.caracter,
  cargo: Esquema.caracter,
  processoSEI: Esquema.caracter,
  
  //Campos das despesas
  listaDespesas: Esquema.lista(Esquema.objeto([
    
    descDespesas : Esquema.caracter,
    dotacao :  Esquema.caracter,
    valorEstimado : Esquema.numero,
    
  ])),
  
  
];

fonte = Dados.dinamico.v2.novo(esquema);

//Parametros do relatório
p_entidade = parametros.p_entidade.selecionado.valor?:nulo;
p_nrProcesso = parametros.p_nrProcesso.valor?:nulo;
p_anoProcesso = parametros.p_anoProcesso.valor?:nulo;
p_data_ass = parametros.p_data_ass.valor?:nulo;
p_especificacaoCompleta = parametros.p_especificacaoCompleta.selecionado.valor?:nulo;
p_responsavel = parametros.p_responsavel.selecionado?.valor?:"";

totalGeral = 0

se(p_entidade) { 
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor(""); 
}

se(p_responsavel) { 
  p_responsavel = ("" + p_responsavel).expressao(~/[\[\]]/).substituirPor(""); 
}

fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
filtroProcessosAdministrativos = "entidade.id = $p_entidade and numeroProcesso = $p_nrProcesso and parametroExercicio.exercicio = $p_anoProcesso"
dados = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos,campos: "situacao, camposAdicionais(SEI(numero_SEI))", primeiro:true)

situacaoProc = dados.situacao;
processoSEI = dados.camposAdicionais?.SEI?.numero_SEI?:nulo

if(situacaoProc.contains("DESERTA") || situacaoProc.contains("FRACASSADA")){
  
  fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos.itens;
  filtroProcessosAdministrativos = "entidade.id = $p_entidade and configuracao.processoAdministrativo.numeroProcesso = $p_nrProcesso and configuracao.processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso"
  dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos,campos: "numero,quantidade,configuracao.situacao, configuracao.processoAdministrativo(parametroExercicio.exercicio ,id,dataProcesso,numeroProcesso,situacao,objeto,formaContratacao(numeroSequencial,anoSequencial,modalidade(descricao,sigla))), entidade(nome,cnpj,bairro,endereco,numero,cep,telefone,nomeMunicipio),material(descricao),materialEspecificacao(descricao),configuracao(valorUnitario,valorTotal)")
  
  percorrer (dadosProcessosAdministrativos) { itemProc ->
    
    //busca de responsáveis
    fonteResponsaveis = Dados.compras.v1.pessoas.responsaveis;
    if (p_responsavel == "") {
      filtroResponsaveis = ""
    }else{  
      filtroResponsaveis = "id = $p_responsavel"
    }
    
    dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "pessoa(nome), cargo(nome)")
    percorrer (dadosResponsaveis) { itemResponsaveis -> 
      if (p_responsavel == ""){
        nomeResponsavel = ""
        cargo = ""
      } else {    
        nomeResponsavel = itemResponsaveis.pessoa.nome?:"";
        cargo = itemResponsaveis.cargo.nome?:""
      }
    }
    
    //busca data da homologação
    fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;
    filtroAtosFinais = "processoAdministrativo.id = $itemProc.configuracao.processoAdministrativo.id"  
    dadosAtosFinais = fonteAtosFinais.busca(criterio: filtroAtosFinais,campos: "dhAto, tipoAto")
    dataHomologacao = dadosAtosFinais.collect{it.dhAto.format("dd/MM/yyyy")}
    
    registro = [
      // lista << [
      entidadeNome: itemProc.entidade.nome,
      entidadeCnpj: itemProc.entidade.cnpj,
      entidadeBairro: itemProc.entidade.bairro,
      entidadeEndereco: itemProc.entidade.endereco,
      entidadeNumero: itemProc.entidade.numero,
      entidadeCep: itemProc.entidade.cep?:nulo,
      entidadeTelefone: itemProc.entidade.telefone,
      entidadeNomeMunicipio: itemProc.entidade.nomeMunicipio,
      exercProc: itemProc.configuracao.processoAdministrativo.parametroExercicio.exercicio,
      numProc: itemProc.configuracao.processoAdministrativo.numeroProcesso,
      situacaoProc: situacaoProc,
      idProc: itemProc.configuracao.processoAdministrativo.id,
      objeto: itemProc.configuracao.processoAdministrativo.objeto,
      numeroLicitacao: itemProc.configuracao.processoAdministrativo.formaContratacao.numeroSequencial,
      anoLicitacao: itemProc.configuracao.processoAdministrativo.formaContratacao.anoSequencial,
      descModalidade: itemProc.configuracao.processoAdministrativo.formaContratacao.modalidade.descricao,
      siglaModalidade:itemProc.configuracao.processoAdministrativo.formaContratacao.modalidade.sigla,
      situacao: itemProc.configuracao.processoAdministrativo.situacao,
      descMaterial: itemProc.material.descricao,
      descEspecificacao: itemProc.materialEspecificacao.descricao,
      numeroItem: itemProc.numero,
      quantidadeItem: itemProc.quantidade,
      valorUnitario: itemProc.configuracao.valorUnitario,
      valorTotal: itemProc.configuracao.valorTotal,
      dataProcesso: itemProc.configuracao.processoAdministrativo.dataProcesso.format("dd/MM/yyyy"),
      idproc: itemProc.configuracao.processoAdministrativo.id,
      dataHomologacao: dataHomologacao[0],
      nomeResponsavel:nomeResponsavel,
      cargo: "",
      processoSEI: processoSEI
      // ]
    ]
    imprimir registro
    fonte.inserirLinha(registro)
  }
}else{
  
  fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos.itens;
  
  filtroProcessosAdministrativosItens = "entidade.id = $p_entidade and configuracao.processoAdministrativo.numeroProcesso = $p_nrProcesso and configuracao.processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso and status in ('FRACASSADO', 'DESERTO')"
  
  dadosProcessosAdministrativosItens = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativosItens,campos: "numero,quantidade,configuracao.situacao, configuracao.processoAdministrativo(parametroExercicio.exercicio ,id,dataProcesso,numeroProcesso,situacao,objeto,formaContratacao(numeroSequencial,anoSequencial,modalidade(descricao,sigla))), entidade(nome,cnpj,bairro,endereco,numero,cep,telefone,nomeMunicipio),material(descricao),materialEspecificacao(descricao),configuracao(valorUnitario,valorTotal)")
  
  lista = []
  percorrer (dadosProcessosAdministrativosItens) { itemProc ->
    
    situacaoProc = itemProc.configuracao.situacao
    
    //busca de responsáveis
    fonteResponsaveis = Dados.compras.v1.pessoas.responsaveis;
    if (p_responsavel == "") {
      filtroResponsaveis = ""
    }else{  
      filtroResponsaveis = "id = $p_responsavel"
    }
    
    dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "pessoa(nome), cargo(nome)")
    percorrer (dadosResponsaveis) { itemResponsaveis -> 
      if (p_responsavel == ""){
        nomeResponsavel = ""
        cargo = ""
      } else {    
        nomeResponsavel = itemResponsaveis.pessoa.nome?:"";
        cargo = itemResponsaveis.cargo.nome?:""
      }
    }
    //
    
    //busca data da homologação
    fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;
    filtroAtosFinais = "processoAdministrativo.id = $itemProc.configuracao.processoAdministrativo.id"  
    dadosAtosFinais = fonteAtosFinais.busca(criterio: filtroAtosFinais,campos: "dhAto, tipoAto")
    dataHomologacao = dadosAtosFinais.collect{it.dhAto.format("dd/MM/yyyy")}
    
    fonte.inserirLinha([
      // lista << [
      entidadeNome: itemProc.entidade.nome,
      entidadeCnpj: itemProc.entidade.cnpj,
      entidadeBairro: itemProc.entidade.bairro,
      entidadeEndereco: itemProc.entidade.endereco,
      entidadeNumero: itemProc.entidade.numero,
      entidadeCep: itemProc.entidade.cep?:nulo,
      entidadeTelefone: itemProc.entidade.telefone,
      entidadeNomeMunicipio: itemProc.entidade.nomeMunicipio,
      exercProc: itemProc.configuracao.processoAdministrativo.parametroExercicio.exercicio,
      numProc: itemProc.configuracao.processoAdministrativo.numeroProcesso,
      idProc: itemProc.configuracao.processoAdministrativo.id,
      situacaoProc: situacaoProc, 
      objeto: itemProc.configuracao.processoAdministrativo.objeto,
      numeroLicitacao: itemProc.configuracao.processoAdministrativo.formaContratacao.numeroSequencial,
      anoLicitacao: itemProc.configuracao.processoAdministrativo.formaContratacao.anoSequencial,
      descModalidade: itemProc.configuracao.processoAdministrativo.formaContratacao.modalidade.descricao,
      siglaModalidade:itemProc.configuracao.processoAdministrativo.formaContratacao.modalidade.sigla,
      situacao: itemProc.configuracao.processoAdministrativo.situacao,
      descMaterial: itemProc.material.descricao,
      descEspecificacao: itemProc.materialEspecificacao.descricao,
      numeroItem: itemProc.numero,
      quantidadeItem: itemProc.quantidade,
      valorUnitario: itemProc.configuracao.valorUnitario,
      valorTotal: itemProc.configuracao.valorTotal,
      dataProcesso: itemProc.configuracao.processoAdministrativo.dataProcesso.format("dd/MM/yyyy"),
      idproc: itemProc.configuracao.processoAdministrativo.id,
      dataHomologacao: dataHomologacao[0],
      nomeResponsavel:nomeResponsavel,
      cargo: cargo,
      processoSEI: processoSEI
      // ]
    ])
  }
}
//imprimir lista
retornar fonte;