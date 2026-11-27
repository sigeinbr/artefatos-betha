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
  fonteConfiguracoesOrganogramas = Dados.almoxarifado.v1.configuracoesOrganogramas;
  campos = "id, descricao"
  filtro = "id = $config_organ"
  ordenacao = "descricao asc"
  dadosConfigOrgan = fonteConfiguracoesOrganogramas.busca(criterio: filtro,campos: campos,ordenacao: ordenacao, primeiro: true)
  
  configOrganId = dadosConfigOrgan.id;
  
  //GET ORGANOGRAMAS
  fonteOrganogramas = Dados.compras.v1.organogramas;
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
  fonteMunicipios = Dados.almoxarifado.v1.municipios;
  
  dadosMunicipios = fonteMunicipios.busca(campos: "id, nome, estado(uf)")
  mapaMunicipios = [:]
  percorrer (dadosMunicipios) { m ->
    //id = "$m.estado.uf-$m.nome"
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

//GET MUNICIPIOS --------------------------------------------------------------------------------
se("BAIRROS" in geracaoArquivos){
  fonteBairros = Dados.almoxarifado.v1.bairros;
  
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
//GET GRUPO --------------------------------------------------------------------------------
se("GRUPO" in geracaoArquivos){
  fonteGrupos = Dados.compras.v1.classes;
  dadosGrupos = fonteGrupos.busca(campos: "id, descricao, grupos.id",ordenacao: "descricao asc")
  mapaGrupos = [:]
  percorrer (dadosGrupos) { g ->
    descricao = removerCaracteresEspeciais(g.descricao);
    chave = [id: descricao]
    mapaGrupos[chave] = [
      id: g.grupos.id,
      chave: descricao
    ]
  }
  imprimir "Mapa grupos: $mapaGrupos"
  arquivo = gerarArquivo(arquivo, mapaGrupos, 'grupos');
}

//GET CLASSES --------------------------------------------------------------------------------
se("CLASSES" in geracaoArquivos){
  fonteClasses = Dados.compras.v1.classes;
  dadosClasses = fonteClasses.busca(campos: "id, descricao",ordenacao: "descricao asc")
  mapaClasses = [:]
  percorrer (dadosClasses) { g ->
    descricao = removerCaracteresEspeciais(g.descricao);
    chave = [id: descricao]
    mapaClasses[chave] = [
      id: g.id,
      chave: descricao
    ]
  }
  imprimir "Mapa classes: $mapaClasses"
  arquivo = gerarArquivo(arquivo, mapaClasses, 'classes');
}

se("MATERIAIS" in geracaoArquivos){
  fonteMateriais = Dados.compras.v1.materiais;
  dadosMateriais = fonteMateriais.busca(campos: "descricao, id, codigoMaterial")
  mapaMateriais = [:]
  percorrer (dadosMateriais) { m ->
    qtd = 8
    codigo = Caracteres.direita(Caracteres.repetir('0',qtd) + m.codigoMaterial, qtd)
    chave = [id: codigo]
    
    mapaMateriais[chave] = [
      id: m.id,
      chave: codigo
    ]
  }
  imprimir "Mapa materiais: $mapaMateriais"
  arquivo = gerarArquivo(arquivo, mapaMateriais, 'materiais');
}

//GET UNIDADE MEDIDA --------------------------------------------------------------------------------
se("UNIDADE_MEDIDA" in geracaoArquivos){
  
  fonteUnidadesMedida = Dados.almoxarifado.v1.unidadesMedida;
  dadosUnidadesMedida = fonteUnidadesMedida.busca(campos: "id, nome")
  mapaMedida = [:]
  percorrer (dadosUnidadesMedida) { um ->
    chave = [id: um.nome]
    mapaMedida[chave] = [
      id: um.id,
      chave: um.nome
    ]
  }
  imprimir "Mapa medida: $mapaMedida"
  arquivo = gerarArquivo(arquivo, mapaMedida, 'unidadeMedida');
}

//GET ESTOQUE --------------------------------------------------------------------------------
se("ESTOQUE" in geracaoArquivos){
  
  fonteAlmoxarifados = Dados.almoxarifado.v1.almoxarifados;
  filtroAlmoxarifados = "entidade.id = $entidade"
  dadosAlmoxarifados = fonteAlmoxarifados.busca(criterio: filtroAlmoxarifados,campos: "id, descricao")
  mapaEstoque = [:]
  percorrer (dadosAlmoxarifados) { a ->
    chave=[id: a.id]
    mapaEstoque[chave] = [
      id: a.id,
      chave: a.descricao
    ]
  }
  imprimir "Mapa natureza: $mapaEstoque"
  arquivo = gerarArquivo(arquivo, mapaEstoque, 'estoques');
}

//GET NATUREZAS DE MOVIMENTACAO -------------------------------------------------------------------------
se("NATUREZAS_MOVIMENTACOES" in geracaoArquivos){
  fonteNaturezasMovimentacao = Dados.almoxarifado.v1.naturezasMovimentacao; 
  dadosNaturezasMovimentacao = fonteNaturezasMovimentacao.busca(campos: "id, descricao, tipo, classificacao")
  mapaNatureza = [:]
  percorrer (dadosNaturezasMovimentacao) { nm ->
    descricao = removerCaracteresEspeciais(nm.descricao);
    chave = [id: descricao]
    mapaNatureza[chave] = [
      id: nm.id,
      chave: descricao
    ]
  }
  imprimir "Mapa naturezas: $mapaNatureza"
  arquivo = gerarArquivo(arquivo, mapaNatureza, 'naturezasMovimentacoes');
}

//GET RESPONSAVEIS --------------------------------------------------------------------------------
se("RESPONSAVEIS" in geracaoArquivos){
  fonteResponsaveis = Dados.almoxarifado.v1.pessoas.responsaveis;
  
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

//GET ESPECIFICACOES DOS MATERIAIS ----------------------------------------------------------------------
se("ESPECIFICACOES_MATERIAIS" in geracaoArquivos){
  fonteEspecificacoes = Dados.almoxarifado.v1.materiais.especificacoes;
  dadosEspecificacoes = fonteEspecificacoes.busca(campos: "id, material(codigoMaterial)")
  mapaEspecificacoes = [:]
  percorrer (dadosEspecificacoes) { e ->
    chave = [id: e.material.codigoMaterial]
    mapaEspecificacoes[chave] = [
      id: e.id,
      chave: e.material.codigoMaterial
    ]
  }
  imprimir "Mapa especificacoes: $mapaEspecificacoes"
  arquivo = gerarArquivo(arquivo, mapaEspecificacoes, 'especificacoes');
}

//GET SALDO INICIAL E SALDO INICIAL ITEM --------------------------------------------------------------------
se("SALDO_INICIAL" in geracaoArquivos){
  fonteEntradaMaterial = Dados.almoxarifado.v1.entradaMaterial;
  filtroEntradaMaterial = "natureza.descricao = 'Saldo Inicial'"
  dadosEntradaMaterial = fonteEntradaMaterial.busca(criterio: filtroEntradaMaterial,campos: "entidade.id, id, naturezaMovimentacao(descricao)")
  mapaEntrada = [:]
  percorrer (dadosEntradaMaterial) { em ->
    se(Numeros.numero(""+em.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    chave = [id: em.naturezaMovimentacao.descricao]
    mapaEntrada[chave] = [
      id: em.id,
      chave: 'saldo_inicial'
    ]
  }
  imprimir "Mapa SaldoInicial: $mapaEntrada"
  arquivo = gerarArquivo(arquivo, mapaEntrada, 'saldo_inicial');
  
  /*SALDO INICIAL ITEM*/
  fonteEntradaMaterialItem = Dados.almoxarifado.v1.entradaMaterialItem;
  filtroEntradaMaterialItem = "entrada.natureza.descricao = 'Saldo Inicial'"
  dadosEntradaMaterialItem = fonteEntradaMaterialItem.busca(campos: "entidade.id, material(codigoMaterial), id", criterio: filtroEntradaMaterialItem)
  mapaEntradaItem = [:]
  percorrer (dadosEntradaMaterialItem) { emi ->
    se(Numeros.numero(""+emi.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    codigo = (Caracteres.repetir('0',8) + emi.material.codigoMaterial).direita(8)
    chave = [id: codigo]
    mapaEntradaItem[chave] = [
      id: emi.id,
      chave: codigo
    ]
  }
  imprimir "Mapa SaldoInicialItem: $mapaEntradaItem"
  arquivo = gerarArquivo(arquivo, mapaEntradaItem, 'saldo_inicial_itens');
  
  /* SALDO_INICIAL_FINALIZAÇÃO */
  fonte = Dados.almoxarifado.v1.entradaMaterial;
  filtro = "natureza.descricao = 'Saldo Inicial' and situacaoEntrada = 'FINALIZADA'"
  dados = fonte.busca(criterio: filtro,campos: "entidade.id, id, numeroComprovante, situacaoEntrada, fornecedor.pessoa.cpfCnpj, naturezaMovimentacao(descricao)")
  mapaFinalizacao = [:]
  percorrer (dados) { em ->
    se(Numeros.numero(""+em.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
      chave = 'saldo_inicial_finalizacao'
      mapaFinalizacao[[id:chave]] = [
        id: em.id,
        chave: em.naturezaMovimentacao.descricao
      ]
  }
  imprimir "Mapa Saldo Inicial Finalizadas: $mapaFinalizacao"
  arquivo = gerarArquivo(arquivo, mapaFinalizacao, 'saldo_inicial_finalizacao');
}

//GET ENTRADAS  --------------------------------------------------------------------------------
se("ENTRADAS" in geracaoArquivos){
  /*ENTRADAS*/
  fonteEntradaMaterial = Dados.almoxarifado.v1.entradaMaterial;
  filtroEntradaMaterial = "natureza.descricao != 'Saldo Inicial'"
  dadosEntradaMaterial = fonteEntradaMaterial.busca(criterio: filtroEntradaMaterial,campos: "entidade.id, id, numeroComprovante, fornecedor.pessoa.cpfCnpj")
  mapaEntrada = [:]
  percorrer (dadosEntradaMaterial) { em ->
    se(Numeros.numero(""+em.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    
    se(""+em.numeroComprovante != ""){
      chave = em.numeroComprovante + "-" + em.fornecedor.pessoa.cpfCnpj 
      mapaEntrada[[id: chave ]] = [
        id: em.id,
        chave: chave
      ]
    }
  }
  imprimir "Mapa Entradas: $mapaEntrada"
  arquivo = gerarArquivo(arquivo, mapaEntrada, 'entradas');
  
  /*ENTRADAS ITEM*/
  fonteEntradaMaterialItem = Dados.almoxarifado.v1.entradaMaterialItem;
  filtroEntradaMaterialItem = "entrada.natureza.descricao != 'Saldo Inicial'"
  dadosEntradaMaterialItem = fonteEntradaMaterialItem.busca(campos: "entidade.id, entradaMaterial(observacao,numeroComprovante), material(codigoMaterial), id, entradaMaterial.fornecedor.pessoa.cpfCnpj", criterio: filtroEntradaMaterialItem)
  mapaEntradaItem = [:]
  percorrer (dadosEntradaMaterialItem) { emi ->
    se(Numeros.numero(""+emi.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    se (""+emi.entradaMaterial.numeroComprovante != ""){
      comprovante = emi.entradaMaterial.numeroComprovante+"-"+ (Caracteres.repetir('0',8) + emi.material.codigoMaterial).direita(8)
      chave = comprovante + "-" + emi.entradaMaterial.fornecedor.pessoa.cpfCnpj
      mapaEntradaItem[[id: chave ]] = [
        id: emi.id,
        chave: chave
      ]
    }
  }
  imprimir "Mapa entradaItem: $mapaEntradaItem"
  arquivo = gerarArquivo(arquivo, mapaEntradaItem, 'entradas_itens');
  
  /* ENTRADAS_FINALIZAÇÃO */
  fonteEntradaMaterial = Dados.almoxarifado.v1.entradaMaterial;
  filtroEntradaMaterial = "natureza.descricao != 'Saldo Inicial' and situacaoEntrada = 'FINALIZADA'"
  dadosEntradaMaterial = fonteEntradaMaterial.busca(criterio: filtroEntradaMaterial,campos: "entidade.id, id, numeroComprovante, fornecedor.pessoa.cpfCnpj")
  mapaEntrada = [:]
  percorrer (dadosEntradaMaterial) { em ->
    se(Numeros.numero(""+em.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    se (""+em.numeroComprovante != ""){
      chave = em.numeroComprovante + "-" + em.fornecedor.pessoa.cpfCnpj
      mapaEntrada[[id: chave ]] = [
        id: em.id,
        chave: chave
      ]
    }
  }
  imprimir "Mapa Entradas Finalizadas: $mapaEntrada"
  arquivo = gerarArquivo(arquivo, mapaEntrada, 'entradas_finalizacao');
}

//GET SAIDAS E SAIDAS ITENS --------------------------------------------------------------------------------
se("SAIDAS" in geracaoArquivos){
  fonteSaida = Dados.almoxarifado.v1.saidaMaterial;
  filtroSaida = ""
  dadosSaida = fonteSaida.busca(criterio: filtroSaida,campos: "entidade.id, id, observacao")
  mapaSaida = [:]
  percorrer (dadosSaida) { sm ->
    se(Numeros.numero(""+sm.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    posicao = Caracteres.posicao(""+sm.observacao, ',',0)
    se (posicao >= 0 && sm.observacao.esquerda(6)=='SAIDA:'){
      saida = Caracteres.subTexto(""+sm.observacao,6,posicao-6);
      chave = [id: saida]
      mapaSaida[chave] = [
        id: sm.id,
        chave: saida
      ]
    }
  }
  imprimir "Mapa saidas: $mapaSaida"
  arquivo = gerarArquivo(arquivo, mapaSaida, 'saidas');
  
  /*SAIDA ITEM*/
  fonteSaidaItem = Dados.almoxarifado.v1.saidaMaterialItem;
  filtroSaidaItem = ""
  dadosSaidaItem = fonteSaidaItem.busca(campos: "entidade.id, saidaMaterial(observacao),material(codigoMaterial), id", criterio: filtroSaidaItem)
  mapaSaidaItem = [:]
  percorrer (dadosSaidaItem) { smi ->
    se(Numeros.numero(""+smi.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    posicao = Caracteres.posicao(""+smi.saidaMaterial.observacao, ',',0)
    se (posicao >= 0 && smi.saidaMaterial.observacao.esquerda(6)=='SAIDA:'){
      saida = Caracteres.subTexto(""+smi.saidaMaterial.observacao,6,posicao-6) + '-' + smi.material.codigoMaterial;     
      chave = [id: saida]
      mapaSaidaItem[chave] = [
        id: smi.id,
        chave: saida
      ]
    }
  }
  imprimir "Mapa mapaSaidaItem: $mapaSaidaItem"
  arquivo = gerarArquivo(arquivo, mapaSaidaItem, 'saidas_itens');
  
  /*SAIDAS FINALIZAÇÃO*/
  fonteSaida = Dados.almoxarifado.v1.saidaMaterial;
  filtroSaida = "situacaoSaida = 'FINALIZADA'"
  dadosSaida = fonteSaida.busca(criterio: filtroSaida,campos: "entidade.id, id, observacao")
  mapaSaida = [:]
  percorrer (dadosSaida) { sm ->
    se(Numeros.numero(""+sm.entidade.id) != Numeros.numero(""+entidade)){
      continuar();
    }
    posicao = Caracteres.posicao(""+sm.observacao, ',',0)
    se (posicao >= 0 && sm.observacao.esquerda(6)=='SAIDA:'){
      saida = Caracteres.subTexto(""+sm.observacao, 6,posicao-6);
      chave = [id: saida]
      mapaSaida[chave] = [
        id: sm.id,
        chave: saida
      ]
    }
  }
  imprimir "Mapa Saidas Finalizadas: $mapaSaida"
  arquivo = gerarArquivo(arquivo, mapaSaida, 'saidas_finalizacao');
}

//GERAR ARQUIVO --------------------------------------------------------------------------------
arquivo.fechar();
Resultado.arquivo(arquivo);