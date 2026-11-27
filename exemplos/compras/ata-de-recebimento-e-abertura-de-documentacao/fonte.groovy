esquema = [
  entidade_nome: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_complemento: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_id: Esquema.inteiro,
  entidade_telefone: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  id: Esquema.inteiro,
  processoAdministrativo_id: Esquema.inteiro,
  processoAdministrativo_parametroExercicio_exercicio: Esquema.inteiro,
  processoAdministrativo_numeroProcesso: Esquema.inteiro,
  processoAdministrativo_dataProcesso: Esquema.data,
  processoAdministrativo_objeto: Esquema.caracter,
  processoAdministrativo_formaContratacao_numeroSequencial: Esquema.inteiro,
  processoAdministrativo_formaContratacao_anoSequencial: Esquema.inteiro,
  processoAdministrativo_formaContratacao_dataInicioRecebimentoEnvelope: Esquema.data,
  processoAdministrativo_formaContratacao_dataFinalRecebimentoEnvelope: Esquema.data,
  processoAdministrativo_formaContratacao_dataAberturaEnvelope: Esquema.data,
  processoAdministrativo_formaContratacao_responsavel_pessoa_nome: Esquema.caracter,
  processoAdministrativo_formaContratacao_modalidade_descricao: Esquema.caracter,
  processoAdministrativo_formaJulgamento_descricao: Esquema.caracter,
  textoAta: Esquema.caracter,
  dataAbertura: Esquema.caracter,
  horaAbertura: Esquema.caracter,
  listaPartLicit: Esquema.lista(Esquema.objeto([
    nomeFornec: Esquema.caracter,
    cnpjFornec: Esquema.caracter
  ])),
  listaComissao: Esquema.lista(Esquema.objeto([
    membroComissaoAtribuicao: Esquema.caracter,
    membroComissaoResponsavelPessoaNome: Esquema.caracter,
  ])),
  listaParticipantes: Esquema.lista(Esquema.objeto([
    nomeRepresentante: Esquema.caracter,
    nomeParticipante: Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);
util = importar("util.convercao.htmltexto");

/*Organiza os parâmetros recebidos*/
p_entidadeId = parametros.p_entidadeId.selecionado.valor?:nulo;
p_processoAno = parametros.p_processoAno.selecionado.valor?:nulo;
p_ata = parametros.p_ata.valor?:nulo;
p_sessao = parametros.p_sessao.valor?:nulo;

/*Declaração de demais variáveis utilizadas na lógica*/
criteriosProcesso = "entidade.id = $p_entidadeId and id = $p_processoAno"

/*Define os campos extraídos da fonte*/
camposProcesso = "id, parametroExercicio(exercicio), numeroProcesso, dataProcesso, objeto, formaContratacao(numeroSequencial, anoSequencial, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, responsavel(pessoa(nome)), modalidade(descricao), membroComissao(id, atribuicao, responsavel(pessoa(nome)))), formaPagamento(descricao), prazoEntrega(descricao), formaJulgamento(descricao,tipoJulgamento), localEntrega(descricao), entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeMunicipio, nomeEstado)";

processoAdministrativo = Dados.compras.v1.processosAdministrativos.busca(criterio: criteriosProcesso, campos: camposProcesso, primeiro:true);

entidade_nome = processoAdministrativo.entidade.nome?:"";
entidade_cnpj = processoAdministrativo.entidade.cnpj?:"";
entidade_bairro = processoAdministrativo.entidade.bairro?:"";
entidade_endereco = processoAdministrativo.entidade.endereco?:"";
entidade_complemento = processoAdministrativo.entidade.complemento?:"";
entidade_numero = processoAdministrativo.entidade.numero?:"";
entidade_email = processoAdministrativo.entidade.email?:"";
entidade_site = processoAdministrativo.entidade.site?:"";
entidade_cep = processoAdministrativo.entidade.cep?:"";
entidade_id = processoAdministrativo.entidade.id?:0;
entidade_telefone = processoAdministrativo.entidade.telefone?:"";
entidade_nomeEstado = processoAdministrativo.entidade.nomeEstado?:"";
entidade_nomeMunicipio = processoAdministrativo.entidade.nomeMunicipio?:"";
processoAdministrativo_id = processoAdministrativo.id;
processoAdministrativo_parametroExercicio_exercicio = processoAdministrativo.parametroExercicio.exercicio;
processoAdministrativo_numeroProcesso = processoAdministrativo.numeroProcesso;
processoAdministrativo_dataProcesso = processoAdministrativo.dataProcesso;
processoAdministrativo_objeto = processoAdministrativo.objeto;
processoAdministrativo_formaContratacao_numeroSequencial = processoAdministrativo.formaContratacao.numeroSequencial;
processoAdministrativo_formaContratacao_anoSequencial = processoAdministrativo.formaContratacao.anoSequencial;
processoAdministrativo_formaContratacao_dataInicioRecebimentoEnvelope = processoAdministrativo.formaContratacao.dataInicioRecebimentoEnvelope;
processoAdministrativo_formaContratacao_dataFinalRecebimentoEnvelope = processoAdministrativo.formaContratacao.dataFinalRecebimentoEnvelope;
processoAdministrativo_formaContratacao_dataAberturaEnvelope = processoAdministrativo.formaContratacao.dataAberturaEnvelope;
processoAdministrativo_formaContratacao_responsavel_pessoa_nome = processoAdministrativo.formaContratacao.responsavel.pessoa.nome;
processoAdministrativo_formaContratacao_modalidade_descricao = processoAdministrativo.formaContratacao.modalidade.descricao;
processoAdministrativo_formaJulgamento_descricao = processoAdministrativo.formaJulgamento.descricao;


//Dados dos Participantes presentes da licitação
listaPartLicit = [];

fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;
filtroParticipantes = "processoAdministrativo.id = $p_processoAno and entidade.id = $p_entidadeId";

dadosParticipantes = fonteParticipantes.busca(criterio: filtroParticipantes, campos: "processoAdministrativo.formaJulgamento.tipoJulgamento,fornecedor(pessoa(nome, cpfCnpj))").each{ itemParticipantes ->
  
  listaPartLicit << [
    nomeFornec : itemParticipantes.fornecedor.pessoa.nome ?: "",
    cnpjFornec : itemParticipantes.fornecedor.pessoa.cpfCnpj ?: ""
  ]
  
}

listaComissao = []
listaParticipantes = []
dataAbertura = ""
horaAbertura = ""
textoAta = "" 

//BUSCAR PELO ID E NÚMERO DA SESSÃO
fonteSessoesJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento;

filtroSessoesJulgamento = "processoAdministrativo.id = $p_processoAno and numeroSessao = $p_sessao"

idsSessoesJulgamento = fonteSessoesJulgamento.busca(campos: "id", criterio: filtroSessoesJulgamento).collect{ it.id }

idsSessoesJulgamento.collate(100).each{ idSessoes ->
  
  /*Texto da ata de sessão de julgamento de habilitação*/
  fonteAtas = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.atas;
  fonteAndamentos = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.andamentos;
  
  filtroAtas = "sessaoJulgamento.tipoSessaoJulgamento.classificacao in ('HABILITACAO','HABILITACAO_PROPOSTAS') and processoAdministrativo.id = $p_processoAno and sequencial = $p_ata and sessaoJulgamento.id in (${idSessoes.join(', ')})"
  
  atas = fonteAtas.busca(criterio: filtroAtas, ordenacao: "id asc", campos: "textoAta, sessaoJulgamento.id").each{ bAta -> 
    
    textoAta = util.converteHtmlEmTexto(bAta.textoAta) ?: ""
    
    filtroAndamento =  "situacao in ('ABERTA','ENCERRADA') and sessaoJulgamento.id in (${idSessoes.join(', ')})"
    
    andamentosAtas = fonteAndamentos.busca(criterio: filtroAndamento, campos: "situacao, dataHoraAndamento,id").each{ andamentos-> 
      dataAbertura = andamentos.dataHoraAndamento.format("dd/MM/yyyy") ?: ""
      horaAbertura = andamentos.dataHoraAndamento.format("HH:mm") ?: ""
    }
    
    /*Membros da sessão de julgamento de habilitação*/
    camposMembrosSessaoJulgamento = "membroComissao(responsavel(pessoa(nome)), atribuicao, id)"
    criterioMembrosSessaoJulgamento = "sessaoJulgamento.id in (${idSessoes.join(', ')})"
    
    fonteMembrosSessaoJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.membros;
    
    membrosSessaoJulgamento = fonteMembrosSessaoJulgamento.busca(criterio: criterioMembrosSessaoJulgamento, campos: camposMembrosSessaoJulgamento).each{ membroSessaoJulg ->
      listaComissao << [
        membroComissaoAtribuicao : membroSessaoJulg.membroComissao.atribuicao ?: "",
        membroComissaoResponsavelPessoaNome : membroSessaoJulg.membroComissao.responsavel.pessoa.nome ?: ""
      ]
    }
    
    /*Outros participantes da sessão de julgamento de habilitação*/
    fonteOutrosPresentes = Dados.compras.v1.sessaoJulgamento.outrosPresentes;
    filtroOutrosPresentes = "sessaoJulgamento.id in (${idSessoes.join(', ')})"

    dadosOutrosPresentes = fonteOutrosPresentes.busca(criterio: filtroOutrosPresentes, campos: "responsavel(pessoa(nome))").each{ itemOutrosPresentes ->
      listaComissao << [
        membroComissaoAtribuicao : "OUTROS PRESENTES",
        membroComissaoResponsavelPessoaNome : itemOutrosPresentes.responsavel.pessoa.nome ?: ""
      ]
    }

    /*Participantes da sessão de julgamento de habilitação*/
    camposParticipantesSessaoJulgamento = "representanteLegal, participante(nomeRepresentante,fornecedor(pessoa(nome)))"

    criterioParticipantesSessaoJulgamento = "sessaoJulgamento.processoAdministrativo.id = $p_processoAno and sessaoJulgamento.id in (${idSessoes.join(', ')})"
    
    fonteParticipantesSessaoJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.participantes;
    
    participantesSessaoJulgamento = fonteParticipantesSessaoJulgamento.busca(criterio: criterioParticipantesSessaoJulgamento, campos: camposParticipantesSessaoJulgamento).each{ participantesSessaoJulg ->
      listaParticipantes << [
        nomeRepresentante: participantesSessaoJulg.representanteLegal ?: "",
        nomeParticipante: participantesSessaoJulg.participante.fornecedor.pessoa.nome ?: ""
      ]
    }
  }
}

fonte.inserirLinha([
  entidade_nome: entidade_nome,
  entidade_cnpj: entidade_cnpj,
  entidade_bairro: entidade_bairro,
  entidade_endereco: entidade_endereco,
  entidade_complemento: entidade_complemento,
  entidade_numero: entidade_numero,
  entidade_email: entidade_email,
  entidade_site: entidade_site,
  entidade_cep: entidade_cep,
  entidade_id: entidade_id,
  entidade_telefone: entidade_telefone,
  entidade_nomeEstado: entidade_nomeEstado,
  entidade_nomeMunicipio: entidade_nomeMunicipio,
  id: processoAdministrativo_id,
  processoAdministrativo_id: processoAdministrativo_id,
  processoAdministrativo_parametroExercicio_exercicio: processoAdministrativo_parametroExercicio_exercicio,
  processoAdministrativo_numeroProcesso: processoAdministrativo_numeroProcesso,
  processoAdministrativo_dataProcesso: processoAdministrativo_dataProcesso,
  processoAdministrativo_objeto: processoAdministrativo_objeto,
  processoAdministrativo_formaContratacao_numeroSequencial: processoAdministrativo_formaContratacao_numeroSequencial,
  processoAdministrativo_formaContratacao_anoSequencial: processoAdministrativo_formaContratacao_anoSequencial,
  processoAdministrativo_formaContratacao_dataInicioRecebimentoEnvelope: processoAdministrativo_formaContratacao_dataInicioRecebimentoEnvelope,
  processoAdministrativo_formaContratacao_dataFinalRecebimentoEnvelope: processoAdministrativo_formaContratacao_dataFinalRecebimentoEnvelope,
  processoAdministrativo_formaContratacao_dataAberturaEnvelope: processoAdministrativo_formaContratacao_dataAberturaEnvelope,
  processoAdministrativo_formaContratacao_responsavel_pessoa_nome: processoAdministrativo_formaContratacao_responsavel_pessoa_nome,
  processoAdministrativo_formaContratacao_modalidade_descricao: processoAdministrativo_formaContratacao_modalidade_descricao,
  processoAdministrativo_formaJulgamento_descricao: processoAdministrativo_formaJulgamento_descricao,
  dataAbertura: dataAbertura,
  horaAbertura: horaAbertura,
  textoAta: textoAta,
  listaComissao: listaComissao,
  listaParticipantes: listaParticipantes,
  listaPartLicit:listaPartLicit
]);

retornar fonte;