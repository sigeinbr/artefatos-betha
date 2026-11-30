// Parâmetro de Matrícula
id 	= parametros.matricula.selecionado.valor
pSecretaria = parametros.secretaria.selecionado.valor
mapaSec = [:]

mapaSec['SEC_EDUCAO'] = [
  secNome: 'SECRETARIA MUNICIPAL DE EDUCAÇÃO',
  secRespDesc: 'SECRETÁRIO(A) MUNICIPAL DE EDUCAÇÃO',
  numeroOrganograma: '1203000'
];
mapaSec['SEC_SAUDE'] = [
  secNome: 'SECRETARIA MUNICIPAL DE SAÚDE',
  secRespDesc: 'SECRETÁRIO(A) MUNICIPAL DE SAÚDE',
  numeroOrganograma: '1011000'
];
mapaSec['SEC_ASSISTENCIA'] = [
  secNome: 'SECRETARIA MUNICIPAL DE ASSISTÊNCIA SOCIAL',
  secRespDesc: 'SECRETÁRIO(A) MUNICIPAL DE ASSISTÊNCIA SOCIAL',
  numeroOrganograma: '1201000'
]
imprimir mapaSec

secretariaNome = mapaSec[pSecretaria].secNome;
secretariaDesc = mapaSec[pSecretaria].secRespDesc;

dados = []

// Declaração Funções  
formatarCpf = { cpf -> 
  
  return cpf.replaceAll('([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})','$1\\.$2\\.$3-$4')
}

formatarTelefone = { telefone -> 
  
  if (telefone.size() == 11) {
    return telefone.replaceAll('([0-9]{2})([0-9]{5})([0-9]{4})','($1) $2-$3')
  } 
  
  if (telefone.size() == 10) {
    return telefone.replaceAll('([0-9]{2})([0-9]{4})([0-9]{4})','($1) $2-$3')
  }
  
  return '' 
}

// 88806690 -> 88806-690
formatarCep = { cep -> 
  
  return  cep.replaceAll('([0-9]{5})([0-9]{3})','$1-$2') 
}


// Esquema
esquema = [
  pagina: Esquema.caracter,
  matricula: Esquema.caracter,
  matriculaNome: Esquema.caracter,
  matriculaAdmissao: Esquema.data,
  matriculaDataBase: Esquema.caracter,
  matriculaRescisao: Esquema.caracter,
  matriculaGrupoFuncional: Esquema.caracter,
  matriculaCargoEfetivo: Esquema.caracter,
  matriculaCargoComissionado: Esquema.caracter,
  matriculaOrganograma: Esquema.caracter,
  matriculaNivelDescricao: Esquema.caracter,
  matriculaNivelClasse: Esquema.caracter,
  matriculaNivelReferencia: Esquema.caracter,
  matriculaVinculo: Esquema.caracter,
  matriculahoras: Esquema.caracter,
  matriculaRendimento: Esquema.numero,
  matriculaNomeResp: Esquema.caracter,
  matriculaEstadoCivilResp: Esquema.caracter,
  matriculaRGResp: Esquema.caracter,
  pessoaDataNascimento: Esquema.caracter,
  pessoaNaturalidade: Esquema.caracter,
  pessoaEstadoCivil: Esquema.caracter,
  pessoaGrauInstrucao: Esquema.caracter,
  pessoaMae: Esquema.caracter,
  pessoaPai: Esquema.caracter,
  pessoaEnderecoLogradouro: Esquema.caracter,
  pessoaEnderecoNumero: Esquema.caracter,
  pessoaEnderecoComplemento: Esquema.caracter,
  pessoaBairro: Esquema.caracter,
  pessoaCidade: Esquema.caracter,
  pessoaCEP: Esquema.caracter,
  pessoaTelefone: Esquema.caracter,
  pessoaIdentidade: Esquema.caracter,
  pessoaIdentidadeExpedidor: Esquema.caracter,
  pessoaIdentidadeEmissao: Esquema.caracter,
  pessoaIdentidadeUF: Esquema.caracter,
  pessoaCTPS: Esquema.caracter,
  pessoaCTPSerie: Esquema.caracter,
  pessoaCTPSEmissao: Esquema.caracter,
  pessoaCTPSUF: Esquema.caracter,
  pessoaPIS: Esquema.caracter,
  pessoaCPF: Esquema.caracter,
  pessoaReservista: Esquema.caracter,
  pessoaEleitor: Esquema.caracter,
  pessoaEleitorZona: Esquema.caracter,
  pessoaEleitorSecao: Esquema.caracter,
  secretariaNome: Esquema.caracter,
  secretariaDesc: Esquema.caracter
]

pessoaResponsavelId = parametros.pessoaResponsavel.selecionado.valor
fonte = Dados.dinamico.v2.novo(esquema)
/*Matricula Responsavel*/


fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

filtroMatriculas = "id = " + id

dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas,campos: "id,codigoMatricula(numero), rendimentoMensal, pessoa(nome,id,endereco(logradouro(descricao),bairro(nome,municipio(nome)),cep,numero,complemento),filiacao(nome,tipoFiliacao),telefone(descricao,tipo,numero)), dataInicioContrato, funcionario(dataBase, quantidadeHorasSemana, cargo(descricao), cargoComissionado(descricao), classeReferencia(classe, referencia), nivelSalarial(descricao), vinculoEmpregaticio(descricao)), rescisao(data), grupoFuncional(descricao), organograma(numero, descricao)")

percorrer (dadosMatriculas) { m ->
  
  /*Responsavel do organograma*/
  fonteOrganogramas = Dados.pessoal.v2.organogramas;
  filtroOrganogramas = "numero = '" + m.organograma.numero + "'"
  
  dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "responsavel(nome, idPessoa), nivel, descricao, id, configuracao(id, niveis(id, descricao, nivel, quantidadeDigitos)), numero")
  orgaDigitosNivel = 0
  percorrer (dadosOrganogramas) { itemOrganogramas ->
    
    fonteConfiguracoesOrganogramas = Dados.pessoal.v2.configuracoesOrganogramas;
    filtroConfiguracoesOrganogramas = "id = $itemOrganogramas.configuracao.id"
    dadosConfiguracoesOrganogramas = fonteConfiguracoesOrganogramas.busca(criterio: filtroConfiguracoesOrganogramas,campos: "id, descricao, niveis(descricao, nivel, quantidadeDigitos)")
    percorrer (dadosConfiguracoesOrganogramas) { itemConfiguracoesOrganogramas ->
      niveis = itemConfiguracoesOrganogramas.niveis
      percorrer(niveis){ n ->
        
        se(n.nivel == 1){  
          imprimir "nivel $n"
          orgaDigitosNivel = n.quantidadeDigitos
        }
      }
      imprimir "orgaDigitos novo $orgaDigitosNivel"
      
    }
    
  }
  organogramaPrincipal = m.organograma.numero.esquerda(orgaDigitosNivel);
  organogramaPrincipal = organogramaPrincipal+''+'0'.repetir(3);//TODO pegar digitos do subnivel
  imprimir "organogramaPrincipal -> $organogramaPrincipal"
  
  fonteOrganogramas = Dados.pessoal.v2.organogramas;
  filtroOrganogramas = "numero = '" + organogramaPrincipal + "'"
  
  dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "responsavel(nome, idPessoa)")
  responsavelOrganograma = 0
  percorrer (dadosOrganogramas) { itemOrganogramas ->
    imprimir "responsavel(nome, idPessoa) $itemOrganogramas"
    se(itemOrganogramas?.responsavel?.idPessoa > 0 ){
      responsavelOrganograma = itemOrganogramas?.responsavel?.idPessoa
    }
  }
  
  resp = []
  
  if(responsavelOrganograma>0){
    
    fontePessoaFisicaResp = Dados.pessoal.v2.pessoaFisica;
    dadosPessoaFisicaResp = fontePessoaFisicaResp.busca(criterio: "id = " + responsavelOrganograma,campos: "nome, estadoCivil, nacionalidade, numeroRgIdentidade")
    
    percorrer (dadosPessoaFisicaResp) { pResp ->
      resp = [
        nome: pResp.nome,
        nacionalidade: pResp.nacionalidade,
        estado_civil: pResp.$estadoCivil ? pResp.$estadoCivil.descricao: "",
        rg: pResp.numeroRgIdentidade ? pResp.numeroRgIdentidade : ""
      ]
    }
    
  } else{
    resp = [
      nome: "",
      nacionalidade: "",
      estado_civil: "",
      rg: ""
    ]
  }
  imprimir "resp-> $resp"
  
  /*Responsavel do organograma*/
  
  dadosPessoaFisica = fontePessoaFisica.busca(criterio: "id = " + m.pessoa.id,campos: "dataEmissaoRg,grauEscolaridade,situacaoGrauEscolaridade,estadoCivil,naturalidade,ufNaturalidade,dataNascimento,numeroRgIdentidade, orgaoEmissorRg, ufRg, numeroCarteiraTrabalho, serieCarteiraTrabalho, ufCarteiraTrabalho, dataEmissaoCarteiraTrabalho, numeroPisPasep, cpf, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor, numeroCertificadoReservista")
  percorrer (dadosPessoaFisica) { p ->
    nomeMae = ""
    nomePai = ""
    
    
    dadosPessoaFisicaFiliacao = fontePessoaFisica.buscaFiliacao(campos: "nome, tipoFiliacao",parametros:["pessoaFisicaId":m.pessoa.id])
    
    percorrer (dadosPessoaFisicaFiliacao) { f ->
      if(f.tipoFiliacao == "MAE") {
        nomeMae = f.nome
      }
      if(f.tipoFiliacao == "PAI") {
        nomePai = f.nome
      }
    }
    if(m.pessoa.telefone.size() > 0) {
      telefone = formatarTelefone(m.pessoa.telefone.numero)
    } else {
      telefone = ""
    }
    
    rescisao = m.rescisao.data.format("dd/MM/yyyy")
    if(rescisao != "01/01/1800") {
      rescisao = m.rescisao.data.format("dd/MM/yyyy")
    } else {
      rescisao = ""
    }
    imprimir "Rescisao: $m.rescisao.data; rescisao informada: $rescisao"
    escolaridade = ""
    se(p.grauEscolaridade?:"" != ""){
      escolaridade = "${p.$grauEscolaridade?.descricao?:""}"
    }
    se(p.situacaoGrauEscolaridade?:"" != ""){
      escolaridade += " ${p.$situacaoGrauEscolaridade?.descricao?:""}"
    }
    naturalidade = p.naturalidade?:"" + " / " + p.ufNaturalidade?:""
    estadoCivil = p.$estadoCivil ? p.$estadoCivil.descricao: ""
    
    fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
    filtroPessoaFisica = "id = $pessoaResponsavelId"
    dadosPessoaFisica = fontePessoaFisica.busca(criterio: filtroPessoaFisica,campos: "id, nome, cpf, estadoCivil, numeroRgIdentidade")
    
    percorrer (dadosPessoaFisica) { ipf ->
    
    dados << [
      pagina: "1",
      matricula: m.codigoMatricula.numero,
      matriculaNome: m.pessoa.nome,
      //matriculaAdmissao: m.dataInicioContrato.format("dd/MM/yyyy"),
      matriculaAdmissao: m.dataInicioContrato,
      matriculaDataBase: m.funcionario.dataBase.format("dd/MM/yyyy"),
      matriculaRescisao: rescisao,
      matriculaGrupoFuncional: m.grupoFuncional.descricao,
      matriculaCargoEfetivo: m.funcionario.cargo.descricao,
      matriculaCargoComissionado: m.funcionario.cargoComissionado.descricao,
      matriculaOrganograma: m.organograma.numero + " - " + m.organograma.descricao,
      matriculaNivelDescricao: m.funcionario.nivelSalarial.descricao,
      matriculaNivelClasse: m.funcionario.classeReferencia.classe,
      matriculaNivelReferencia: m.funcionario.classeReferencia.referencia,
      matriculaVinculo: m.funcionario.vinculoEmpregaticio.descricao,
      matriculahoras: m.funcionario.quantidadeHorasSemana,
      matriculaRendimento: m.rendimentoMensal,
      matriculaNomeResp: ipf.nome,
      matriculaEstadoCivilResp: ipf.estadoCivil,
      matriculaRGResp: ipf.numeroRgIdentidade,
      pessoaDataNascimento: p.dataNascimento?.format("dd/MM/yyyy")?:"",
      pessoaNaturalidade: naturalidade,
      pessoaEstadoCivil: estadoCivil,
      pessoaGrauInstrucao: escolaridade,
      pessoaMae: nomeMae,
      pessoaPai: nomePai,
      pessoaEnderecoLogradouro: m.pessoa.endereco.logradouro.descricao,
      pessoaEnderecoNumero: m.pessoa.endereco.numero,
      pessoaEnderecoComplemento: m.pessoa.endereco.complemento,
      pessoaBairro: m.pessoa.endereco.bairro.nome,
      pessoaCidade: m.pessoa.endereco.bairro.municipio.nome,
      pessoaCEP: formatarCep(m.pessoa.endereco.cep),
      pessoaTelefone: telefone,
      pessoaIdentidade: p.numeroRgIdentidade,
      pessoaIdentidadeExpedidor: p.orgaoEmissorRg,
      pessoaIdentidadeEmissao: p.dataEmissaoRg.format("dd/MM/yyyy"),
      pessoaIdentidadeUF: p.ufRg,
      pessoaCTPS: p.numeroCarteiraTrabalho,
      pessoaCTPSerie: p.serieCarteiraTrabalho,
      pessoaCTPSEmissao: p.dataEmissaoCarteiraTrabalho.format("dd/MM/yyyy"),
      pessoaCTPSUF: p.ufCarteiraTrabalho,
      pessoaPIS: p.numeroPisPasep,
      pessoaCPF: formatarCpf(p.cpf),
      pessoaReservista: p.numeroCertificadoReservista,
      pessoaEleitor: p.numeroTituloEleitor,
      pessoaEleitorZona: p.zonaTituloEleitor,
      pessoaEleitorSecao: p.secaoTituloEleitor,
      secretariaNome: secretariaNome,
      secretariaDesc: secretariaDesc
    ] 
    }
  }
}

dados.each { k ->
  
  percorrer(de:1, ate:4){
    k.pagina=indice
    imprimir k
    fonte.inserirLinha(k)  
  }
}

return fonte