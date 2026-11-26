/*
SCRIPT PARA EXPORTAR DADOS PARA CSV DE MIGRACAO.
*/
gerarArquivo = { arquivo, mapa, tabela ->
  mapa.each{ k,v ->
    chave = (""+v.chave).expressao(~/[|]/).substituirPor("\\");
    arquivo.escrever("$tabela|$chave|$v.id");
    arquivo.novaLinha()  
  }
  retornar arquivo;
}

removerCaracteresEspeciais ={ texto ->
  retornar (""+texto).expressao(~/[à|á|ã]/).substituirPor("a")
  .expressao(~/[Á|Ã|À]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[í]/).substituirPor("i")  
  .expressao(~/[Í]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
}

entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;
config_organ = parametros.config_organ?.selecionado?.valor?:0; //id
geracaoArquivos = parametros.geracaoArquivos.selecionados.valor;

arquivo = Arquivo.novo("controle_migracao_cloud.csv",'txt',[ encoding: 'iso-8859-1' ]);

//GET ESTADOS --------------------------------------------------------------------------------
se("ESTADOS" in geracaoArquivos){
  fonteEstados = Dados.almoxarifado.v1.estados;
  dadosEstados = fonteEstados.busca(campos: "id, uf, nome")
  mapaEstados = [:]
  percorrer (dadosEstados) { e ->
    chave = [id: e.uf]
    mapaEstados[chave] = [
      id: e.id,
      chave: e.uf
    ]
  }
  imprimir "Mapa estados: $mapaEstados"
  arquivo = gerarArquivo(arquivo, mapaEstados, 'estados');
}

//GET MUNICIPIOS --------------------------------------------------------------------------------
se("MUNICIPIOS" in geracaoArquivos){
  fonteMunicipios = Dados.patrimonio.v1.municipios;
  
  dadosMunicipios = fonteMunicipios.busca(campos: "id, nome, estado(uf)")
  mapaMunicipios = [:]
  percorrer (dadosMunicipios) { m ->
    id = removerCaracteresEspeciais(m.estado.uf) + "-"+ (removerCaracteresEspeciais(m.nome.removeEspacosDireita)).maiusculo
    chave = [id: id]
    mapaMunicipios[chave] = [
      id: m.id,
      chave: id
    ] 
  }
  imprimir "Mapa Municipios: $mapaMunicipios"
  arquivo = gerarArquivo(arquivo, mapaMunicipios, 'municipios');
}

//GET BAIRROS --------------------------------------------------------------------------------
se("BAIRROS" in geracaoArquivos){
  fonteBairros = Dados.patrimonio.v1.bairros;
  
  dadosBairros = fonteBairros.busca(campos: "id, nome, municipio(nome, estado.uf)")
  
  mapaBairros = [:]
  percorrer (dadosBairros) { b ->
    //"$b.municipio.nome-$b.nome"
    id = b.municipio.estado.uf + '-' +removerCaracteresEspeciais(b.municipio.nome.removeEspacosDireita) + "-" + removerCaracteresEspeciais(b.nome.removeEspacosDireita).maiusculo
    chave = [id: id]
    mapaBairros[chave] = [
      id: b.id,
      chave: id
    ] 
  }
  imprimir "Mapa Bairros: $mapaBairros"
  arquivo = gerarArquivo(arquivo, mapaBairros, 'bairros');
}

//GET ORGANOGRAMA --------------------------------------------------------------------------------
se("ORGANOGRAMAS" in geracaoArquivos){
  se(config_organ == 0){
    suspender("Não foi informada a configuração do organograma")
  }
  mapaConfigOrgan = [:]
  mapaConfigOrgan[[id: config_organ]] = [
    id: config_organ,
    chave: 'config_organ'
  ]
  arquivo = gerarArquivo(arquivo, mapaConfigOrgan, 'config_organ');
  fonteConfiguracoesOrganogramas = Dados.patrimonio.v1.configuracoesOrganogramas;
  campos = "id, descricao"
  filtro = "id = $config_organ"
  ordenacao = "descricao asc"
  dadosConfigOrgan = fonteConfiguracoesOrganogramas.busca(criterio: filtro,campos: campos,ordenacao: ordenacao, primeiro: true)
  
  configOrganId = dadosConfigOrgan.id;
  
  //GET ORGANOGRAMAS
  fonteOrganogramas = Dados.patrimonio.v1.organogramas;
  filtroOrganogramas = "configuracao.id = $configOrganId"
  campos = "id, numero, descricao, nivel, configuracao(id)"
  ordenacao = "numero asc"
  dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: campos,ordenacao: ordenacao)
  mapaOrganogramas = [:]
  percorrer (dadosOrganogramas) { o ->
    //chaveOrganograma = mascara
    chave = [id: o.numero]
    mapaOrganogramas[chave] = [
      id: o.id,
      chave: o.numero
    ]
    
  }
  imprimir "Mapa organogramas: $mapaOrganogramas"
  //exportar para CSV
  arquivo = gerarArquivo(arquivo, mapaOrganogramas, 'organogramas');
}

//GET FORNECEDORES --------------------------------------------------------------------------------
se("FORNECEDORES" in geracaoArquivos){
  fonteFornecedores = Dados.compras.v1.pessoas.fornecedores;
  dadosFornecedores = fonteFornecedores.busca(campos: "id, pessoa(cpfCnpj)")
  mapaFornecedores = [:]
  percorrer (dadosFornecedores) { f ->
    chave = [id: f.pessoa.cpfCnpj]
    mapaFornecedores[chave] = [
      id: f.id,
      chave: f.pessoa.cpfCnpj
    ]
  }
  imprimir "Mapa Fornecedores: $mapaFornecedores"
  arquivo = gerarArquivo(arquivo, mapaFornecedores, 'fornecedores');
}

//GET RESPONSAVEIS --------------------------------------------------------------------------------
se("RESPONSAVEIS" in geracaoArquivos){
  fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
  
  dadosResponsaveis = fonteResponsaveis.busca(campos: "id, pessoa(cpfCnpj)")
  mapaResponsaveis = [:]
  percorrer (dadosResponsaveis) { r ->
    chave = [id: r.pessoa.cpfCnpj]
    mapaResponsaveis[chave] = [
      id: r.id,
      chave: r.pessoa.cpfCnpj
    ]
  }
  imprimir "Mapa responsaveis: $mapaResponsaveis"
  arquivo = gerarArquivo(arquivo, mapaResponsaveis, 'responsaveis');
}
//GET TIPOS DE BENS --------------------------------------------------------------------------------
se("TIPOS_BENS" in geracaoArquivos){
  fonteTiposBem = Dados.patrimonio.v1.tiposBem;
  dadosTiposBem = fonteTiposBem.busca(campos: "id, descricao")
  mapaTiposBem = [:]
  percorrer (dadosTiposBem) { tb ->
    chave = tb.descricao 
    mapaTiposBem[[id:chave]] = [
      id: tb.id,
      chave: chave
    ]
  }
  imprimir "Mapa tipos bem: $mapaTiposBem"
  arquivo = gerarArquivo(arquivo, mapaTiposBem, 'tipos_bem');
}


//GET GRUPOS DE BENS --------------------------------------------------------------------------------
se("GRUPOS_BENS" in geracaoArquivos){
  fonteGruposBem = Dados.patrimonio.v1.gruposBem;
  criterio = "entidade.id = $entidade"
  dadosGruposBem = fonteGruposBem.busca(campos: "id, descricao, tipoBem.descricao", criterio: criterio)
  mapaGrupo = [:]
  percorrer (dadosGruposBem) { gb ->
    chave = gb.tipoBem.descricao +'-'+ gb.descricao
    mapaGrupo[[id:chave]] = [
      id: gb.id,
      chave: chave
    ]
  }
  imprimir "Mapa grupos de bens: $mapaGrupo"
  arquivo = gerarArquivo(arquivo, mapaGrupo, 'grupos_bem');
}
//GET ESPECIES DE BEM --------------------------------------------------------------------------------
se("ESPECIES_BENS" in geracaoArquivos){
  fonteEspeciesBem = Dados.patrimonio.v1.especiesBem;
  //criterio = "entidade.id = $entidade" //CI-71882 - aguardando correcao betha
  criterio = "entidade.id = $entidade"
  dadosEspeciesBem = fonteEspeciesBem.busca(campos: "id, descricao, grupoBem(descricao, tipoBem.descricao)", criterio: criterio)
  mapaEspecie = [:]
  percorrer (dadosEspeciesBem) { eb ->
    chave = eb.grupoBem.tipoBem.descricao +'-'+ eb.grupoBem.descricao + "-" +eb.descricao
    mapaEspecie[[id: chave]] = [
      id: eb.id,
      chave: chave
    ]
  }
  imprimir "Mapa especie de bens: $mapaEspecie"
  arquivo = gerarArquivo(arquivo, mapaEspecie, 'especies_bem');
}
//GET ESTADO DE CONSERVAÇÃO --------------------------------------------------------------------------------
se("ESTADOS_CONSERVACAO" in geracaoArquivos){
  fonteBens = Dados.patrimonio.v1.bens;
  criterio = "entidade.id = $entidade"
  dadosBens = fonteBens.busca(campos: "estadoConservacao(id, descricao)", criterio: criterio)
  mapaEstadoConservacao = [:]

  percorrer (dadosBens) { b ->
    chave = b.estadoConservacao.descricao
    mapaEstadoConservacao[[id:chave]] = [id:b.estadoConservacao.id, chave: chave]
  }
 
  arquivo = gerarArquivo(arquivo, mapaEstadoConservacao, 'estados_conservacao');
}
//GET TIPOS DE AQUISIÇÃO --------------------------------------------------------------------------------
se("TIPOS_AQUISICAO" in geracaoArquivos){
  fonteTipoAquisicao = Dados.patrimonio.v1.tipoAquisicao;
  dadosTipoAquisicao = fonteTipoAquisicao.busca(campos: "entidade.id, id, descricao")
  mapaAquisicao = [:]
  percorrer (dadosTipoAquisicao) { ta ->
    se(Numeros.numero(""+ta.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    chave = ta.descricao
    mapaAquisicao[[id:chave]] = [
      id: ta.id,
      chave: chave
    ]
  }
  imprimir "Mapa tipos aquisicao: $mapaAquisicao"
  arquivo = gerarArquivo(arquivo, mapaAquisicao, 'tipos_aquisicao');
}
//GET TIPOS UTILIZACAO BEM --------------------------------------------------------------------------------
se("TIPOS_UTILIZACAO" in geracaoArquivos){
  fonteTiposUtilizacaoBens = Dados.patrimonio.v1.tiposUtilizacaoBens;
  dadosTiposUtilizacaoBens = fonteTiposUtilizacaoBens.busca(campos: "entidade.id, id, descricao")
  mapaTipoUtilizacao = [:]
  percorrer (dadosTiposUtilizacaoBens) { ub ->
    se(Numeros.numero(""+ub.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    chave = ub.descricao
    mapaTipoUtilizacao[[id:chave]] =[
      id: ub.id,
      chave: chave
    ]
  }
  imprimir "Mapa utilizacao bem: $mapaTipoUtilizacao"
  arquivo = gerarArquivo(arquivo, mapaTipoUtilizacao, 'tipos_utilizacao');
}
//GET BENS EM EDIÇÃO --------------------------------------------------------------------------------
se("BENS_EDICAO" in geracaoArquivos){
  fonteBens = Dados.patrimonio.v1.bens;
  criterio = "entidade.id = $entidade and situacaoBem = 'EM_EDICAO'"
  dadosBens = fonteBens.busca(campos: "situacaoBem, entidade.id, id, numeroRegistro", criterio: criterio)
  
  mapaBensEmEdicao =[:]

  percorrer (dadosBens) { b ->
    chave = b.numeroRegistro
    mapaBensEmEdicao[[id: b.id]] = [id: b.id, chave: b.numeroRegistro]
  }
  arquivo = gerarArquivo(arquivo, mapaBensEmEdicao, 'bens_em_edicao');
}
//GET BENS AGUARDANDO TOMBAMENTO --------------------------------------------------------------------------------
se("BENS_AGUARDANDO" in geracaoArquivos){
  fonteBens = Dados.patrimonio.v1.bens;
  criterio = "entidade.id = $entidade and situacaoBem = 'AGUARDANDO_TOMBAMENTO'"
  dadosBens = fonteBens.busca(campos: "situacaoBem, entidade.id, id, numeroRegistro", criterio: criterio)
  
  mapaBensAguardTombamento =[:]

  percorrer (dadosBens) { b ->
    chave = b.numeroRegistro
    mapaBensAguardTombamento[[id: b.id]] = [id: b.id, chave: b.numeroRegistro]
  }
  arquivo = gerarArquivo(arquivo, mapaBensAguardTombamento, 'bens_aguardando_tombamento');
}
//GET BENS EM USO --------------------------------------------------------------------------------
se("BENS_USO" in geracaoArquivos){
  fonteBens = Dados.patrimonio.v1.bens;
  criterio = "entidade.id = $entidade and situacaoBem = 'EM_USO'"
  dadosBens = fonteBens.busca(campos: "situacaoBem, entidade.id, id, numeroRegistro", criterio: criterio)
  
  mapaBensEmUso =[:]

  percorrer (dadosBens) { b ->
    chave = b.numeroRegistro
    mapaBensEmUso[[id: b.id]] = [id: b.id, chave: b.numeroRegistro]
  }
  arquivo = gerarArquivo(arquivo, mapaBensEmUso, 'bens_em_uso');
}
//GET BENS BAIXADOS --------------------------------------------------------------------------------
se("BENS_BAIXADOS" in geracaoArquivos){
  fonteBens = Dados.patrimonio.v1.bens;
  criterio = "entidade.id = $entidade and situacaoBem = 'BAIXADO'"
  dadosBens = fonteBens.busca(campos: "situacaoBem, entidade.id, id, numeroRegistro", criterio: criterio)
  
  mapaBensBaixados =[:]

  percorrer (dadosBens) { b ->
    chave = b.numeroRegistro
    mapaBensBaixados[[id: b.id]] = [id: b.id, chave: b.numeroRegistro]
  }
  arquivo = gerarArquivo(arquivo, mapaBensBaixados, 'bens_baixados');
}

//GET UNIDADE DE MEDIDA --------------------------------------------------------------------------------
se("UNID_MEDIDA" in geracaoArquivos){
  fonteUnidadesMedida = Dados.patrimonio.v1.unidadesMedida;
  dadosUnidadesMedida = fonteUnidadesMedida.busca(campos: "nome, id")
  mapaUnidMedida = [:]
  percorrer (dadosUnidadesMedida) { um ->
    chave = um.nome
    mapaUnidMedida[[id: chave]] =[
      id: um.id,
      chave: chave
    ]
  }
  imprimir "Mapa unidades de medida: $mapaUnidMedida"
  arquivo = gerarArquivo(arquivo, mapaUnidMedida, 'unidades_medida');
}

se("TIPOS_COMPROVANTE" in geracaoArquivos){
  fonteTiposComprovante = Dados.patrimonio.v1.tiposComprovante;
  dadosTiposComprovante = fonteTiposComprovante.busca(campos: "entidade.id, id, descricao")
  mapaComprovante = [:]
  percorrer (dadosTiposComprovante) { tc ->
    //removido pela entidade, pois os que foram cadastrados na primeira vez coloca a informacao da entidade.
    /*se(Numeros.numero(""+tc.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }*/
    chave = tc.descricao
    mapaComprovante[[id:chave]] =[
      id: tc.id,
      chave: chave
    ]
  }
  imprimir "Mapa comprovante: $mapaComprovante"
  arquivo = gerarArquivo(arquivo, mapaComprovante, 'tipos_comprovante');
}


se("DEPRECIACOES" in geracaoArquivos){
  //METODOS DE DEPRECIACAO --------------------------------------------------------------------------------
  fonteMetodoDepreciacao = Dados.patrimonio.v1.metodoDepreciacao;
  dadosMetodoDepreciacao = fonteMetodoDepreciacao.busca(campos: "entidade.id, id, descricao")
  mapaMetodo = [:]
  percorrer (dadosMetodoDepreciacao) { md ->
    se(Numeros.numero(""+md.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    chave = md.descricao
    mapaMetodo[[id:chave]] =[
      id: md.id,
      chave: chave
    ]
  }
  imprimir "Mapa metodo depreciacao: $mapaMetodo"
  arquivo = gerarArquivo(arquivo, mapaMetodo, 'metodo_depreciacao');
  
  //DEPRECIACOES  --------------------------------------------------------------------------------
  fonteDepreciacoes = Dados.patrimonio.v1.depreciacoes;
  dadosDepreciacoes = fonteDepreciacoes.busca(campos: "entidade(id), situacao, id, mesAno")
  mapaDepreciacoes = [:]
  mapaDepreciacoesFinalizar = [:]
  percorrer (dadosDepreciacoes) { d ->
    se(Numeros.numero(""+d.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    chave = Caracteres.substituir(""+d.mesAno,"/","")
    
    mapaDepreciacoes[[id: chave]] = [
      id: d.id,
      chave: chave
    ]
    se(d.situacao == "FINALIZADA"){
      mapaDepreciacoesFinalizar[[id: chave]] =[
        id: d.id,
        chave: chave
      ]
    }
  }
  imprimir "Mapa mapaDepreciacoes: $mapaDepreciacoes"
  arquivo = gerarArquivo(arquivo, mapaDepreciacoes, 'depreciacoes');
  
  imprimir "Mapa mapaDepreciacoes finalizar: $mapaDepreciacoesFinalizar"
  arquivo = gerarArquivo(arquivo, mapaDepreciacoesFinalizar, 'depreciacoes_finalizar');
  
  //DEPRECIACOES BENS --------------------------------------------------------------------------------
  fonteDepreciacaoBens = Dados.patrimonio.v1.depreciacaoBens;
  dadosDepreciacaoBens = fonteDepreciacaoBens.busca(campos: "depreciacao(mesAno), bem(numeroRegistro), id")
  mapaDepreciacoesBens = [:]
  percorrer (dadosDepreciacaoBens) { db ->
    chave = Caracteres.substituir(""+db.depreciacao.mesAno,"/","") + "-" + db.bem.numeroRegistro
    mapaDepreciacoesBens[[id:chave]] = [
      id: db.id,
      chave: chave
    ]
  }
  imprimir "Mapa mapaDepreciacoes bens: $mapaDepreciacoesBens"
  arquivo = gerarArquivo(arquivo, mapaDepreciacoesBens, 'depreciacoes_bens');
}


se("BAIXAS" in geracaoArquivos){LOCALIZACAO_FISICA
  //TIPOS DE BAIXAS --------------------------------------------------------------------------------
  fonteTiposBaixas = Dados.patrimonio.v1.tiposBaixas;
  dadosTiposBaixas = fonteTiposBaixas.busca(campos: "id, descricao")
  mapaTiposBaixa = [:]
  percorrer (dadosTiposBaixas) { tb ->
    chave = tb.descricao
    mapaTiposBaixa[[id: chave]] = [
      id: tb.id,
      chave: chave
    ]
  }
  imprimir "Mapa tipos baixa: $mapaTiposBaixa"
  arquivo = gerarArquivo(arquivo, mapaTiposBaixa, 'tipos_baixa');
  
  //BAIXAS --------------------------------------------------------------------------------
  fonteBaixas = Dados.patrimonio.v1.baixas;

  dadosBaixas = fonteBaixas.busca(campos: "id, tipoBaixa(descricao), dhBaixa, entidade.id")
  mapaBaixas = [:]
  percorrer (dadosBaixas) { b ->
    se(Numeros.numero(""+b.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    chave = b.tipoBaixa.descricao + "-" + b.dhBaixa.formatar("yyyy-MM-dd HH:mm:ss")
    mapaBaixas[[id: chave]] = [
      id: b.id,
      chave: chave
    ]
  }
  imprimir "Mapa baixas: $mapaBaixas"
  arquivo = gerarArquivo(arquivo, mapaBaixas, 'baixas');
  
  //BENS DA BAIXA e BAIXAS FINALIZADAS -----------------------------------------------------------------------------
  fonteBaixaBens = Dados.patrimonio.v1.baixaBens;
  dadosBaixaBens = fonteBaixaBens.busca(campos: "id, baixa(tipoBaixa(descricao), id, dhBaixa), bem(numeroRegistro), entidade.id, baixa.situacao")
  mapaBaixasBem = [:]
  mapaBaixaFinalizada = [:]
  percorrer (dadosBaixaBens) { bb ->
    chave = bb.baixa.tipoBaixa.descricao + "-" + bb.baixa.dhBaixa.formatar("yyyy-MM-dd HH:mm:ss") + "-" + bb.bem.numeroRegistro
    mapaBaixasBem[[id:chave]] = [
      id: bb.id,
      chave: chave
    ]
    se(bb.baixa.situacao == "FINALIZADA"){
      chave = bb.baixa.tipoBaixa.descricao + "-" + bb.baixa.dhBaixa.formatar("yyyy-MM-dd HH:mm:ss")
      mapaBaixaFinalizada[[id: chave]] = [
        id: bb.baixa.id,
        chave: chave
      ]
    }
  }
  imprimir "Mapa baixasBem: $mapaBaixasBem"
  arquivo = gerarArquivo(arquivo, mapaBaixasBem, 'bens_baixa');
  
  imprimir "Mapa baixas finalizadas: $mapaBaixaFinalizada"
  arquivo = gerarArquivo(arquivo, mapaBaixaFinalizada, 'baixas_finalizar');
}

se("LOCALIZACAO_FISICA" in geracaoArquivos){
  mapaLocalizacao = [:];
  fonteLocalizacoesFisicas = Dados.patrimonio.v1.localizacoesFisicas;
  
  dadosLocalizacoesFisicas = fonteLocalizacoesFisicas.busca(campos: "descricao, entidade(id), id")
  
  percorrer (dadosLocalizacoesFisicas) { locFisica ->
    chave = locFisica.entidade.id + "-" + locFisica.descricao
    mapaLocalizacao[[id:chave]] = [
      id: locFisica.id,
      chave: chave
    ]
    
  }
  
  imprimir "Mapa Localizações Fisicas: $mapaLocalizacao"
  arquivo = gerarArquivo(arquivo, mapaLocalizacao, 'localizacoes_fisicas');
}
se("BENS_DEPRECIACOES" in geracaoArquivos){
  mapaBensDepreciacoes = [:];
  
  fonteDepreciacaoBens = Dados.patrimonio.v1.depreciacaoBens;
  
  dadosDepreciacaoBens = fonteDepreciacaoBens.busca(campos: "depreciacao(mesAno), bem(numeroRegistro), id", criterio: "bem.entidade.id = $entidade")
  
  percorrer (dadosDepreciacaoBens) { itemDepreciacaoBens ->
    chave = Caracteres.substituir(itemDepreciacaoBens.depreciacao.mesAno, '/', '') + "-" + itemDepreciacaoBens.bem.numeroRegistro
    mapaBensDepreciacoes[[id:chave]] = [
      id: itemDepreciacaoBens.id,
      chave: chave
    ]
  }
  
  
  imprimir "Mapa Bens Depreciações: $mapaBensDepreciacoes"
  arquivo = gerarArquivo(arquivo, mapaBensDepreciacoes, 'depreciacoes_bens');
}

arquivo.fechar();
Resultado.arquivo(arquivo);