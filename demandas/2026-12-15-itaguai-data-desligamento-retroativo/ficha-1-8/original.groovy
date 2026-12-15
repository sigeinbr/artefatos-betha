// Parâmetro de Matrícula
id 	= parametros.matricula.selecionado.valor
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
  matricula: Esquema.caracter,
  matriculaNome: Esquema.caracter,
  matriculaAdmissao: Esquema.caracter,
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
  pessoaEleitorSecao: Esquema.caracter
]



fonte = Dados.dinamico.v2.novo(esquema)

fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

filtroMatriculas = "id = " + id

dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas,campos: "id,codigoMatricula(numero), pessoa(nome,id,endereco(logradouro(descricao),bairro(nome,municipio(nome)),cep,numero,complemento),filiacao(nome,tipoFiliacao),telefone(descricao,tipo,numero)), dataInicioContrato, funcionario(dataBase, quantidadeHorasSemana, cargo(descricao), cargoComissionado(descricao), classeReferencia(classe, referencia), nivelSalarial(descricao), vinculoEmpregaticio(descricao)), rescisao(data), grupoFuncional(descricao), organograma(numero, descricao)")

percorrer (dadosMatriculas) { m ->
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
    dados << [
      matricula: m.codigoMatricula.numero,
      matriculaNome: m.pessoa.nome,
      matriculaAdmissao: m.dataInicioContrato.format("dd/MM/yyyy"),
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
      pessoaEleitorSecao: p.secaoTituloEleitor
    ]  
  }
}

dados.each { k ->
  imprimir k
  fonte.inserirLinha(k)
}

return fonte  





