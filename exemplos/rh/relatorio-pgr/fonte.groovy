esquema = [
  dataInicial: Esquema.caracter,
  dataValidade: Esquema.caracter,
  descricao: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  responsavelEntidade: Esquema.caracter,
  emailEntidade: Esquema.caracter,
  logradouroEntidade: Esquema.caracter,
  municipioEntidade: Esquema.caracter,
  estadoEntidade: Esquema.caracter,
  numeroEntidade: Esquema.caracter,
  telefoneEntidade: Esquema.caracter,
  bairroEntidade: Esquema.caracter,
  cnpjEntidade: Esquema.caracter,
  grauRisco: Esquema.caracter,
  grupoExposicao: Esquema.lista(Esquema.objeto([
    descricao: Esquema.caracter
  ])),
  avaliadores: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    atribuicao: Esquema.caracter
  ])),
  apresentacao: Esquema.caracter,
  objetivos: Esquema.caracter,
  consideracoesPreliminares: Esquema.caracter,
  areaAbrangencia: Esquema.caracter,
  riscos: Esquema.lista(Esquema.objeto([
    id: Esquema.caracter,
    tipoFator: Esquema.caracter,
    descricao: Esquema.caracter,
    codigo: Esquema.caracter
  ])),
  inventarioRiscos: Esquema.lista(Esquema.objeto([
    grupoExposicao: Esquema.caracter,
    atividadeProcesso: Esquema.caracter,
    cargos: Esquema.lista(Esquema.objeto([
      descricao: Esquema.caracter
    ])),
    perigos: Esquema.caracter,
    agente: Esquema.caracter,
    probabilidadeRisco: Esquema.caracter,
    efeitoRisco: Esquema.caracter,
    grauRisco: Esquema.caracter,
    nivelRisco: Esquema.caracter,
    classificacaoRisco: Esquema.caracter,
    instrumentoAvaliacaoRisco: Esquema.caracter,
    marcaInstrumento: Esquema.caracter,
    modeloInstrumento: Esquema.caracter,
    descricaoInstrumento: Esquema.caracter,
  ])),
  planosAcao: Esquema.lista(Esquema.objeto([
    tipoPlano: Esquema.caracter,
    acao: Esquema.caracter,
    responsavel: Esquema.caracter,
    risco: Esquema.caracter,
    prioridade: Esquema.caracter,
    dataInicial: Esquema.caracter,
    dataFinal: Esquema.caracter,
    situacao: Esquema.caracter
  ])),
  consideracaoFinal: Esquema.caracter
]

//Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fontePgr = Dados.rh.v1.pgr;
fonteEntidade = Dados.pessoal.v2.entidade;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;


//Parâmetros
pPGR = parametros.pPGR.selecionado.valor

//Critérios
criterioEntidade = "id = $contextoExecucao.idEntidade"

//Dados
dadosPgr = fontePgr.buscaPgrCompleto(parametros:["idPgr":pPGR])
dadosEntidade = fonteEntidade.buscaEntidade(campos: "nomeResponsavel, email(emailPrincipal), nome, cnpj, telefone(telefonePrincipal), endereco(numero, bairro(nome), logradouro(descricao, municipio(nome, estado(sigla))))", criterio: criterioEntidade, primeiro: true)


listaGrupoExposicao = []
listaAvaliadores = []
listaInventarioRiscos = []
listaCargos = []
listaPlanosAcao = []
listaRiscos = []

dadosPgr.each{ itemPgr ->
  //Alimenta lista de riscos
  itemPgr.ppraLotacoesFisicas.each{ ppraLotacao ->
      ppraLotacao.inventariosRiscos.each{ inventario ->
      listaRiscos << inventario.risco
      }
  }
    
  //Alimenta lista de planos de ação
  itemPgr.ppraLotacoesFisicas.each{ ppraLotacao ->
      ppraLotacao.inventariosRiscos.each{ inventario ->
        inventario.planosAcao.each{ itemPlanoAcao ->
          listaPlanosAcao << [
            tipoPlano: itemPlanoAcao.tipoPlano,
            acao: itemPlanoAcao.acao,
            responsavel: getNomeSocial(itemPlanoAcao.responsavel.id)?:itemPlanoAcao.responsavel.nome,
            risco: itemPlanoAcao.risco.descricao,
            prioridade: itemPlanoAcao.prioridade,
            dataInicial: itemPlanoAcao.dataInicial.format("dd/MM/yyyy"),
            dataFinal: itemPlanoAcao.dataFinal.format("dd/MM/yyyy"),
            situacao: itemPlanoAcao.situacao
          ]
       }
     }
  }
  
  //Alimenta lista de inventário de riscos
  itemPgr.ppraLotacoesFisicas.each{ ppraLotacao ->
      ppraLotacao.inventariosRiscos.each{ itemInventario ->
      //Alimenta lista de cargos
      itemInventario.cargos.each{ itemCargos ->
        listaCargos << itemCargos.cargo.descricao
      }
      listaInventarioRiscos << [
        grupoExposicao: itemInventario.grupoExposicaoPGR.grupoExposicao.descricao,
        atividadeProcesso: itemInventario.atividadeProcesso,
        cargos: listaCargos,
        perigos: itemInventario.perigo,
        agente: itemInventario.agente,
        probabilidadeRisco: itemInventario.probabilidadeRisco,
        efeitoRisco: itemInventario.efeitoRisco,
        grauRisco: itemInventario.grauRisco,
        nivelRisco: itemInventario.nivelRisco,
        classificacaoRisco: itemInventario.classificacaoRisco,
        instrumentoAvaliacaoRisco: itemInventario.instrumentoAvaliacaoRisco,
        marcaInstrumento: itemInventario.marcaInstrumento,
        modeloInstrumento: itemInventario.modeloInstrumento,
        descricaoInstrumento: itemInventario.descricaoInstrumento
      ]
    }
  }
  
  //Alimenta lista de avaliadores
  itemPgr.avaliadores.each{ itemAvaliadores ->
    listaAvaliadores << [
      nome: getNomeSocial(itemAvaliadores.avaliador.id)?:itemAvaliadores.avaliador.nome,
      atribuicao: itemAvaliadores.atribuicao
    ]
  }
  
  //Alimenta lista de lotações físicas
  itemPgr.ppraLotacoesFisicas.each{ itemGrupoExposicao ->
    listaGrupoExposicao << [descricao: itemGrupoExposicao.grupoExposicao.descricao]
  }
  
  //Monta objeto
  linha = [
    dataInicial: itemPgr.dataInicial.format("dd/MM/yyyy"),
    dataValidade: itemPgr.dataValidade.format("dd/MM/yyyy"),
    descricao: itemPgr.descricao,
    nomeEntidade: dadosEntidade.nome,
    responsavelEntidade: dadosEntidade.nomeResponsavel,
    emailEntidade: dadosEntidade.email.emailPrincipal,
    logradouroEntidade: dadosEntidade.endereco.logradouro.descricao,
    municipioEntidade: dadosEntidade.endereco.logradouro.municipio.nome,
    estadoEntidade: dadosEntidade.endereco.logradouro.municipio.estado.sigla,
    numeroEntidade: dadosEntidade.endereco.numero,
    telefoneEntidade: formatacoesUtilitarias("TELEFONE", dadosEntidade.telefone.telefonePrincipal),
    bairroEntidade: dadosEntidade.endereco.bairro.nome,
    cnpjEntidade: formatacoesUtilitarias("CNPJ", dadosEntidade.cnpj),
    grauRisco: itemPgr.grauRisco,
    grupoExposicao: listaGrupoExposicao,
    avaliadores: listaAvaliadores,
    apresentacao: itemPgr.apresentacaoEmpresa,
    objetivos: itemPgr.objetivo,
    consideracoesPreliminares: itemPgr.consideracoesPreliminares,
    areaAbrangencia: itemPgr.areaAbrangencia,
    inventarioRiscos: listaInventarioRiscos,
    riscos: listaRiscos,
    planosAcao: listaPlanosAcao,
    consideracaoFinal: itemPgr.consideracaoFinal
  ]
  imprimir linha
  fonte.inserirLinha(linha)
}

def formatacoesUtilitarias(tipo,campo){
  campoFormatado = "";
  // verifica os tipos para formatar o campo
  se(tipo == "CNPJ"){
    campoFormatado = campo.subTexto(0,2) + ".";
    campoFormatado += campo.subTexto(2,3) + ".";
    campoFormatado += campo.subTexto(5,3) + "/";
    campoFormatado += campo.subTexto(8,4) + "-";
    campoFormatado += campo.subTexto(12,2);
  }
  se(tipo == "CPF"){
    campoFormatado = campo.subTexto(0,3) + ".";
    campoFormatado += campo.subTexto(3,3) + ".";
    campoFormatado += campo.subTexto(6,3) + "-";
    campoFormatado += campo.subTexto(9,2);
  }
  se(tipo == "CEP"){
    campoFormatado = campo.esquerda(5) + "-" + campo.direita(3);
  }
  se(tipo == "TELEFONE"){
    se(campo.tamanho == 11){
      campoFormatado = "(" + campo.subTexto(0,2) + ")";
      campoFormatado += " "+ campo.subTexto(2,5) + "-";
      campoFormatado += campo.subTexto(7,4);
    }senao{
      campoFormatado = "(" + campo.subTexto(0,2) + ")";
      campoFormatado += " "+ campo.subTexto(2,4) + "-";
      campoFormatado += campo.subTexto(6,4);    
    }
  }
  retornar campoFormatado
}

retornar fonte
def getNomeSocial(idPessoa){
    nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}