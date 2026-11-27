// Gera a definição da fonte de dados dinâmica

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
  
  entidadeNome: Esquema.caracter,
  processoNumero: Esquema.caracter,
  processoData: Esquema.caracter,
  processoObjeto: Esquema.caracter,
  modalidadeDescricao: Esquema.caracter,
  modalidadeSigla: Esquema.caracter,
  licitacaoNumero: Esquema.caracter,
  licitacaoAno: Esquema.caracter,
  envelopeDataAbertura: Esquema.data,
  ataNumero: Esquema.caracter,
  ataAno: Esquema.caracter,
  ataTexto: Esquema.caracter,
  
  membrosComissao: Esquema.objeto([
    membroNome: Esquema.caracter,
    membroAtribuicao: Esquema.caracter,
  ]),
]

//FONTES DE DADOS
fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.compras.v1.entidades;
fonteSessoesJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento;
fonteMembros = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.membros;
fonteAtas = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.atas;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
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

//PARÂMETROS E CRITÉRIOS
pEntidade = parametros.pEntidade.selecionado.valor
pProcesso = parametros.pProcesso.selecionado.valor
pAta = parametros.pAta.selecionado.valor


dadosSessoesJulgamento = fonteSessoesJulgamento.busca(criterio: "processoAdministrativo.id = $pProcesso", campos: "id, dataHoraAbertura, entidade(id, nome), tipoSessaoJulgamento(id, descricao, classificacao), processoAdministrativo(id, numeroProcesso, dataProcesso, numeroProtocolo, anoProtocolo, valorTotalItens, quantidadeItens, observacao, objeto, situacao, controleSaldo, subcontratacao, parametroExercicio(exercicio), formaContratacao(id, tipoContratacao, numeroSequencial, anoSequencial, numeroChamadaPublica, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, modalidade(id, descricao, modalidadeLegal, sigla, vlCompras, vlObras)))").each{ itemSessoesJulgamento ->
  
  lSessao = [
    entidadeNome: itemSessoesJulgamento.entidade.nome,
    processoNumero: itemSessoesJulgamento.processoAdministrativo.numeroProcesso + "/" + itemSessoesJulgamento.processoAdministrativo.parametroExercicio.exercicio,
    processoData: itemSessoesJulgamento.processoAdministrativo.dataProcesso.format("dd/MM/yyyy"),
    processoObjeto: itemSessoesJulgamento.processoAdministrativo.objeto,
    modalidadeDescricao: itemSessoesJulgamento.processoAdministrativo.formaContratacao.modalidade.descricao,
    modalidadeSigla: itemSessoesJulgamento.processoAdministrativo.formaContratacao.modalidade.sigla,
    licitacaoNumero: itemSessoesJulgamento.processoAdministrativo.formaContratacao.numeroSequencial,
    licitacaoAno: itemSessoesJulgamento.processoAdministrativo.formaContratacao.anoSequencial,
    envelopeDataAbertura: itemSessoesJulgamento.processoAdministrativo.formaContratacao.dataAberturaEnvelope,
    
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
  ]
}

dadosAtas = fonteAtas.busca(criterio: "processoAdministrativo.id = $pProcesso and nroAta = $pAta", campos: "nroAta, anoAta, textoAta").each{ itemAtas ->
  lSessao << [
    ataNumero: itemAtas.nroAta,
    ataAno: itemAtas.anoAta,
    ataTexto:itemAtas.textoAta
  ]
}

lMembros = []
dadosMembros = fonteMembros.busca(criterio: "sessaoJulgamento.processoAdministrativo.id = $pProcesso", campos: "membroComissao(responsavel(pessoa(nome)), atribuicao)").each{ itemMembros ->
  lMembros << [
    membroNome: itemMembros.membroComissao.responsavel.pessoa.nome,
    membroAtribuicao: itemMembros.membroComissao.atribuicao
  ]
}

lSessao << [
  membrosComissao: lMembros,
]

imprimir 'lSessao: ' + lSessao

fonte.inserirLinha(lSessao)

retornar fonte;    