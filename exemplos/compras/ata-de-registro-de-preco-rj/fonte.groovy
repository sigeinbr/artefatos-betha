//Ajustado por pedro.correa em 30/10/2025 com base no ticket 57866 - adição do campo de registro da ANVISA

/*Gera a definição da fonte de dados dinâmica*/
esquema = [
  dataVigenciaInicio: Esquema.caracter,
  dataVigenciaFim: Esquema.caracter,
  numeroAta: Esquema.caracter,
  diaAta: Esquema.caracter,
  mesAta: Esquema.caracter,
  anoAta: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  estadoEntidade: Esquema.caracter,
  cnpjEntidade: Esquema.caracter,
  logradouroEntidade: Esquema.caracter,
  numeroEntidade: Esquema.caracter,
  bairroEntidade: Esquema.caracter,
  cepEntidade: Esquema.caracter,
  municipioEntidade: Esquema.caracter,
  siglaEstadoEntidade: Esquema.caracter,
  cargoResponsavel: Esquema.caracter,
  nomeResponsavel: Esquema.caracter,
  cpfResponsavel: Esquema.caracter,
  modalidade: Esquema.caracter,
  numeroTermo: Esquema.caracter,
  anoTermo: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  objetoProcesso: Esquema.caracter,
  codigoParticipante: Esquema.caracter,
  nomeParticipante: Esquema.caracter,
  listaItens: Esquema.caracter,
  decretoMunicipal: Esquema.caracter,
  cpfCnpjParticipante: Esquema.caracter,
  nomeRepresentante: Esquema.caracter,
  cpfRepresentante: Esquema.caracter,
  formaJulgamento: Esquema.caracter,
  numeroItem: Esquema.caracter,
  especificacao: Esquema.caracter,
  registroANVISA: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  marca: Esquema.caracter,
  quantidade: Esquema.numero,
  precoUnitario: Esquema.numero,
  precoTotal: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

//PARAMETROS
entidade = parametros.entidade.valor?:nulo;
exercicio = parametros.exercicio.valor?:nulo;
processo = parametros.processo.valor?:nulo;
ata = parametros.ata.valor?:nulo;

//MAPAS - LISTAS - VARIÁVEIS
mapaAta = [:];
listaItens = "";

fonteAta = Dados.compras.v1.atasregistropreco.atasregistroprecoitem;
criterioAta = "entidade.id = $entidade and processoAdministrativo.id = $processo and numeroAta = $ata";
camposAta = "ataRegistroPreco(numeroAta, dataAta, dataAssinatura, dataVencimento, parametroExercicio(exercicio), entidade(nome, nomeEstado, cnpj, endereco, numero, bairro, cep, nomeMunicipio), processoAdministrativo(id, formaJulgamento.descricao,  formaContratacao(membroComissao.comissaoLicitacao.ato.numeroAto, responsavel(cargo.nome, pessoa(nome, cpfCnpj)), modalidade(modalidadeLegal, descricao), numeroSequencial, anoSequencial), numeroProcesso, parametroExercicio(exercicio), objeto, formaJulgamento(tipoLicitacao, tipoJulgamento)), fornecedor(pessoa(id, nome, cpfCnpj))), processoAdministrativoItemGerado(numero, materialEspecificacao(descricao), material(descricao, unidadeMedida(simbolo))), descricaoMarca, quantidade, valorUnitario, valorTotal"

ordenacaoAta = "numeroAta asc, processoAdministrativoItemGerado.numero asc";
dadosAta = fonteAta.busca(criterio: criterioAta, campos: camposAta, ordenacao: ordenacaoAta)

percorrer (dadosAta) { itensAta ->
  dataVigenciaInicio = itensAta.ataRegistroPreco.dataAssinatura.formatar("dd/MM/yyyy");
  dataVigenciaFim =itensAta.ataRegistroPreco.dataVencimento.formatar("dd/MM/yyyy");
  anoAta = itensAta.ataRegistroPreco.dataAta.formatar("yyyy");
  mesAta = itensAta.ataRegistroPreco.dataAta.formatar("MMMM");
  diaAta = itensAta.ataRegistroPreco.dataAta.formatar("dd");
  se(listaItens == ""){
    listaItens += "$itensAta.processoAdministrativoItemGerado.numero";
  }senao{
    listaItens += ", $itensAta.processoAdministrativoItemGerado.numero";
  }
  
  nomeEntidade = itensAta.ataRegistroPreco.entidade.nome;
  estadoEntidade = itensAta.ataRegistroPreco.entidade.nomeEstado?:"";
  cnpjEntidade = itensAta.ataRegistroPreco.entidade.cnpj;
  logradouroEntidade = itensAta.ataRegistroPreco.entidade.endereco?:"";
  numeroEntidade = itensAta.ataRegistroPreco.entidade.numero?:"";
  bairroEntidade = itensAta.ataRegistroPreco.entidade.bairro?:"";
  cepEntidade = itensAta.ataRegistroPreco.entidade.cep?:"";
  municipioEntidade = itensAta.ataRegistroPreco.entidade.nomeMunicipio?:"";
  siglaEstadoEntidade = itensAta.ataRegistroPreco.entidade.nomeEstado?:"";
  cargoResponsavel = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.responsavel.cargo.nome;
  nomeResponsavel = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.responsavel.pessoa.nome;
  cpfResponsavel  = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.responsavel.pessoa.cpfCnpj;
  modalidade = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.modalidade.descricao;
  numeroTermo = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.numeroSequencial;
  anoTermo = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.anoSequencial;
  numeroProcesso = itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso;
  anoProcesso = itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio;
  objetoProcesso = itensAta.ataRegistroPreco.processoAdministrativo.objeto;
  decretoMunicipal = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.membroComissao.comissaoLicitacao.ato.numeroAto;
  listaItens = listaItens;
  codigoParticipante = "";
  nomeParticipante = itensAta.ataRegistroPreco.fornecedor.pessoa.nome;
  cpfCnpjParticipante = itensAta.ataRegistroPreco.fornecedor.pessoa.cpfCnpj;
  
  nomeRepresentante = "";
  cpfRepresentante = "";
  //BUSCAR DADOS DO REPRESENTANTE LEGAL
  fontePI = Dados.compras.v1.processosAdministrativos.participantes.itens;
  criterioPI = "processoAdministrativo.id = $itensAta.ataRegistroPreco.processoAdministrativo.id and participante.fornecedor.id = $itensAta.ataRegistroPreco.fornecedor.pessoa.id"
  camposPI = "participante(nomeRepresentante, cpfRepresentante), camposAdicionais.padrao.registroANVISA "
  dadosPI = fontePI.busca(campos:camposPI, criterio:criterioPI, primeiro:true)
  
  nomeRepresentante = dadosPI.participante.nomeRepresentante;
  cpfRepresentante = dadosPI.participante.cpfRepresentante;
  
  formaJulgamento = itensAta.ataRegistroPreco.processoAdministrativo.formaJulgamento.descricao;
  
  chaveAta = [
    numeroAta: itensAta.ataRegistroPreco.numeroAta,
    numeroItem: itensAta.processoAdministrativoItemGerado.numero
  ];
  mapaAta[chaveAta] = [
    especificacao: itensAta.processoAdministrativoItemGerado.materialEspecificacao.descricao,
    registroANVISA: dadosPI.camposAdicionais?.padrao?.registroANVISA ? " - Registro ANVISA: $dadosPI.camposAdicionais.padrao.registroANVISA" : "",
    unidadeMedida: itensAta.processoAdministrativoItemGerado.material.unidadeMedida.simbolo,
    marca: itensAta.descricaoMarca,
    quantidade: itensAta.quantidade,
    precoUnitario: itensAta.valorUnitario,
    precoTotal: itensAta.valorTotal
    
  ];
}
mapaAta.each{ k, v ->
  registro = [
    dataVigenciaInicio: dataVigenciaInicio,
    dataVigenciaFim: dataVigenciaFim,
    numeroAta: k.numeroAta,
    diaAta: diaAta,
    mesAta: mesAta,
    anoAta: anoAta,
    nomeEntidade: nomeEntidade,
    estadoEntidade: estadoEntidade,
    cnpjEntidade: cnpjEntidade,
    logradouroEntidade: logradouroEntidade,
    numeroEntidade: numeroEntidade,
    bairroEntidade: bairroEntidade,
    cepEntidade: cepEntidade,
    municipioEntidade: municipioEntidade,
    siglaEstadoEntidade: siglaEstadoEntidade,
    cargoResponsavel: cargoResponsavel,
    nomeResponsavel: nomeResponsavel,
    cpfResponsavel: cpfResponsavel,
    modalidade: modalidade,
    numeroTermo: numeroTermo,
    anoTermo: anoTermo,
    numeroProcesso: numeroProcesso,
    anoProcesso: anoProcesso,
    objetoProcesso: objetoProcesso,
    codigoParticipante: codigoParticipante,
    nomeParticipante: nomeParticipante,
    listaItens: listaItens,
    decretoMunicipal: decretoMunicipal,
    cpfCnpjParticipante: cpfCnpjParticipante,
    nomeRepresentante: nomeRepresentante,
    cpfRepresentante: cpfRepresentante,
    formaJulgamento: formaJulgamento,
    numeroItem: k.numeroItem,
    especificacao: v.especificacao,
    registroANVISA: v.registroANVISA,
    marca: v.marca,
    unidadeMedida: v.unidadeMedida,
    quantidade: v.quantidade,
    precoUnitario: v.precoUnitario,
    precoTotal: v.precoTotal    
  ]
  
  imprimir "registro: ${JSON.escrever(registro)}"
  
  fonte.inserirLinha(registro)
}

retornar fonte;