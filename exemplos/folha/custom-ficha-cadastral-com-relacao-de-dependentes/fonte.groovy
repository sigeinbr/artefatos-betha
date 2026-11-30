// Importação de componentes
UtilParam = importar('utilitario_parametro')

// *** Fonte de dados ***
dadosMatricula = Dados.pessoal.v2.matriculas
dadosEntidade = Dados.pessoal.v2.entidade
pessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteProgramacaoFerias = Dados.folha.v2.programacaoFerias;
fonteAfastamentos = Dados.pessoal.v2.afastamentos;
mapaRelatorio = [:]

// Esquema da fonte nova
esquema = [
    matricula: Esquema.caracter,
    nomeFuncionario: Esquema.caracter,
    pessoa_endereco: Esquema.caracter,
    pessoa_numero: Esquema.caracter,
    pessoa_bairro: Esquema.caracter,
    pessoa_cidade: Esquema.caracter,
    pessoa_telefone: Esquema.caracter,
    pessoa_complemento: Esquema.caracter,
    pessoa_cep: Esquema.caracter,
    pessoa_naturalidade: Esquema.caracter,
    pessoa_estadoCivil: Esquema.caracter,
    pessoa_dataNascimento: Esquema.caracter,
    pessoa_grauInstrucao: Esquema.caracter,
    pessoa_nomePai: Esquema.caracter,
    pessoa_nomeMae: Esquema.caracter,
    documento_numeroCtps: Esquema.caracter,
    documento_serieCtps: Esquema.caracter,
    documento_emissaoCtps: Esquema.caracter,
    documento_ufCtps: Esquema.caracter,
    documento_pisPasep: Esquema.caracter,
    documento_cpf: Esquema.caracter,
    documento_rg: Esquema.caracter,
    documento_orgaoEmissorRg: Esquema.caracter,
    documento_dataEmissaoRg: Esquema.caracter,
    documento_ufRg: Esquema.caracter,
    documento_numeroCertificadoReservista: Esquema.caracter,
    documento_tituloEleitor: Esquema.caracter,
    documento_secaoTituloEleitor: Esquema.caracter,
    documento_zonaTituloEleitor: Esquema.caracter,
    funcionais_dataBase: Esquema.caracter,
    funcionais_dataAdmissao: Esquema.caracter,
    funcionais_dataDemissao: Esquema.caracter,
    funcionais_cargo: Esquema.caracter,
    funcionais_cargoComissionado: Esquema.caracter,
    funcionais_grupoFuncional: Esquema.caracter,
    funcionais_vinculo: Esquema.caracter,
    funcionais_organograma: Esquema.caracter,
    funcionais_nivelDescricao: Esquema.caracter,
    funcionais_nivelClasse: Esquema.caracter,
    funcionais_nivelReferencia: Esquema.caracter,
    funcionais_horasSemanais: Esquema.caracter,
    listaDependentes: Esquema.lista(Esquema.objeto([
    idDependente: Esquema.caracter,
    nomeDependente: Esquema.caracter,
    sexoDependente: Esquema.caracter,
    cpfDependente: Esquema.caracter,
    parentescoDependente: Esquema.caracter,
    dataNascimentoDependente: Esquema.caracter,
    salarioFamilia: Esquema.caracter,
    irrf: Esquema.caracter
  ])),
  foto: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)


//MapaPessoaBase para Dependentes

mapaBasePessoa = [:]
dadosPessoaFisica = pessoaFisica.busca(campos: "cpf, sexo")

percorrer (dadosPessoaFisica) { itemPessoaFisica ->
  mapaBasePessoa[itemPessoaFisica.cpf] = [sexo: itemPessoaFisica.sexo]
}



//MapaBaseFeriasProgramadas

mapaBaseFeriasProgramadas = [:]

/*
dadosProgramacaoFerias = fonteProgramacaoFerias.busca(campos: "dataInicialGozo, dataFinalGozo, matricula(id)",ordenacao: "dataAgendamento asc")
contadorFerias = 0
percorrer (dadosProgramacaoFerias) { itemProgramacaoFerias ->
  contadorFerias++
    mapaBaseFeriasProgramadas[contadorFerias] = [
      idMatricula: itemProgramacaoFerias.matricula.id,
      dataInicio: tratarDatasComAnoIncorreto(itemProgramacaoFerias.dataInicialGozo.formatar("dd/MM/yyyy")),
      dataFim: tratarDatasComAnoIncorreto(itemProgramacaoFerias.dataFinalGozo.formatar("dd/MM/yyyy")),
    ]
}
*/



//MapaBaseAfastamentos

mapaBaseAfastamentos = [:]
/*
filtroAfastamentos = ""
dadosAfastamentos = fonteAfastamentos.busca(criterio: filtroAfastamentos,campos: "matricula(id), inicioAfastamento, fimAfastamento, tipoAfastamento.classificacao")
contadorFerias = 0
percorrer (dadosAfastamentos) { itemAfastamentos ->
  contadorFerias++ 
    mapaBaseAfastamentos[contadorFerias] = [
      idMatricula: itemAfastamentos.matricula.id,
      tipoAfastamento: itemAfastamentos.tipoAfastamento.classificacao,
      dataInicio: tratarDatasComAnoIncorreto(itemAfastamentos.inicioAfastamento.formatar("dd/MM/yyyy")),
      dataFim: tratarDatasComAnoIncorreto(itemAfastamentos.fimAfastamento.formatar("dd/MM/yyyy")),
      dataFimVerificar: tratarDatasComAnoIncorreto(itemAfastamentos.fimAfastamento.formatar("yyyy-MM-dd")),
    ]
}
*/


//Funções
def getFoto (idPessoaFisica){
  
  url = ""
  try{
    dadosPessoaFisicaFoto = pessoaFisica.buscaFoto(campos: "url", parametros:["pessoaFisicaId":idPessoaFisica]).each { itemPessoaFisicaFoto ->
      url = itemPessoaFisicaFoto.url
    }
  }catch(ignore){
    retornar url
  }
}

def formatarCnpj(nrCnpj) {
  nrCnpj = nrCnpj != "" ? (nrCnpj.substring(0, 2) + "." + nrCnpj.substring(2, 5) + "." + nrCnpj.substring(5, 8) + "/" + nrCnpj.substring(8, 12) + "-" + nrCnpj.substring(12, 14)) : ""
  return nrCnpj
}


def formatarPisPasep(nrPisPasep) {
  nrPisPasep = nrPisPasep != "" ? (nrPisPasep.substring(0, 3) + "." + nrPisPasep.substring(3, 8) + "." + nrPisPasep.substring(8, 10) + "-" + nrPisPasep.substring(10, 11)) : ""
  return nrPisPasep
}


def formatarCpf(nrCpf) {
  nrCpf = nrCpf != "" ? ((nrCpf.substring(0, 3) + "." + nrCpf.substring(3, 6) + "." + nrCpf.substring(6, 9) + "-" + nrCpf.substring(9, 11))) : ""
  return nrCpf
}


def tratarDatasComAnoIncorreto(data) {
  if (data.equals("01/01/1800")) return ""
  return data
}
/*
def buscaLotacao(idMatricula) {
  matriculaLotacaoAtual = ""
  fonteMatriculas = Dados.pessoal.v2.matriculas;
  dadosMatriculas = fonteMatriculas.buscaMatriculaLotacaoFisica(campos: "lotacaoFisica(descricao)",ordenacao: "dataFim asc",parametros:["matriculaId":idMatricula])
  percorrer (dadosMatriculas) { itemLotacao ->
    matriculaLotacaoAtual = itemLotacao.lotacaoFisica.descricao
  }
}
*/

def buscaFiliacao(idPessoaFisica) {
  
  matriculaNomePai = "" 
  matriculaNomeMae = ""
  matriculaNomeTutor = ""
  
  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
  dadosPessoaFisica = fontePessoaFisica.buscaFiliacao(campos: "nome, tipoFiliacao",parametros:["pessoaFisicaId":idPessoaFisica])
  
  percorrer (dadosPessoaFisica) { filiacao ->
    switch(filiacao.tipoFiliacao.toString()){
      case 'PAI': matriculaNomePai = filiacao.nome; break;
      case 'MAE': matriculaNomeMae = filiacao.nome; break;
      case 'TUTOR': matriculaNomeTutor = filiacao.nome; break;
    }
  }
  
  
}

def buscaTelefone(idPessoaFisica) {
  
  
  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
  
  dadosPessoaFisica = fontePessoaFisica.buscaTelefone(campos: "numero, tipo",parametros:["pessoaFisicaId":idPessoaFisica])
  matriculaTelefoneFixo = ""
  matriculaTelefoneCelular = ""
  percorrer (dadosPessoaFisica) { telefone ->
    switch(telefone.tipo){
      case 'FIXO': matriculaTelefoneFixo = telefone.numero; break;
      case 'CELULAR': matriculaTelefoneCelular = telefone.numero; break;
    }
  }
  
  
  
}
/*
def buscaContaBancaria(idPessoaFisica) {
  matriculaAgencia = ""
  matriculaContaBancaria = ""
  matriculaBanco = ""
  
  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
  dadosPessoaFisica = fontePessoaFisica.buscaContaBancaria(criterio: "",//"principal = true",
                                                           campos: "agencia(nome, numero, banco(numeroBanco, nome)), numero, digito",
                                                           parametros: ["pessoaFisicaId": idPessoaFisica])
  
  percorrer (dadosPessoaFisica) { contaBancaria ->
    matriculaAgencia = contaBancaria.agencia.numero
    matriculaContaBancaria = contaBancaria.numero + "-" + contaBancaria.digito
    matriculaBanco = contaBancaria.agencia.banco.numeroBanco
  }
}
*/

def buscaPessoaFisica(idPessoaFisica) {
  criterioFiltroFuncionario = Criterio.onde('id').igual(idPessoaFisica)
  camposPessoaFisica = "numeroPisPasep, id, nome, dataNascimento, nacionalidade, estadoCivil, sexo, numeroRgIdentidade, dataEmissaoRg, orgaoEmissorRg, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor, numeroCarteiraTrabalho, serieCarteiraTrabalho, cpf, numeroCnh, categoriaCnh, numeroCertificadoReservista, estatura, peso, naturalidade, estadoNaturalidade,ufNaturalidade, paisNascimento,nacionalidade, raca, corOlhos, dataEmissaoPisPasep, ufRg, dataEmissaoCarteiraTrabalho, ufCarteiraTrabalho, numeroCertificadoReservista"
  pessoaFisica.busca(campos: camposPessoaFisica, criterio: criterioFiltroFuncionario).each() { pessoaFisica ->
    
    idPessoa = pessoaFisica.id
    nomePessoa = pessoaFisica.nome
    dataNascimentoPessoa = tratarDatasComAnoIncorreto(pessoaFisica.dataNascimento.formatar("dd/MM/yyyy"))
    estadoCivilPessoa = pessoaFisica.$estadoCivil != "" ? pessoaFisica.$estadoCivil.get("descricao") : ''
    numeroRgPessoa = pessoaFisica.numeroRgIdentidade
    dataEmissaoRgPessoa = tratarDatasComAnoIncorreto(pessoaFisica.dataEmissaoRg.formatar("dd/MM/yyyy"))
    orgaoEmissorRgPessoa = pessoaFisica.orgaoEmissorRg
    ufRgPessoa = pessoaFisica.ufRg
    numeroTituloEleitorPessoa = pessoaFisica.numeroTituloEleitor
    zonaTituloEleitorPessoa = pessoaFisica.zonaTituloEleitor
    secaoTituloEleitorPessoa = pessoaFisica.secaoTituloEleitor
    numeroCarteiraTrabalhoPessoa = pessoaFisica.numeroCarteiraTrabalho
    serieCarteiraTrabalhoPessoa = pessoaFisica.serieCarteiraTrabalho
    dataEmissaoCarteiraTrabalhoPessoa = tratarDatasComAnoIncorreto(pessoaFisica.dataEmissaoCarteiraTrabalho.formatar("dd/MM/yyyy"))
    ufCarteiraTrabalhoPessoa = pessoaFisica.ufCarteiraTrabalho
    cpfPessoa = formatarCpf(pessoaFisica.cpf)
    sexoPessoa = pessoaFisica.sexo
    naturalidadePessoa = pessoaFisica.naturalidade
    numeroPisPasespPessoa = formatarPisPasep(pessoaFisica.numeroPisPasep)
    numeroCertificadoReservista = pessoaFisica.numeroCertificadoReservista
  }
}

def buscaDependente(idPessoaFisica) {
  listaDependentes = []
  criterioDependente = Criterio.onde('grau').contidoEm(['FILHO', 'CONJUGE', 'MENOR_TUTELADO'])
  contadorDependente = 0
  camposDependentes = "pessoaDependente.id, pessoaDependente.nome,grau, pessoaDependente.dataNascimento, pessoaDependente.cpf, irrf, salarioFamilia"
  pessoaFisica.buscaDependente(campos: camposDependentes, parametros: [pessoaFisicaId: idPessoaFisica]).each() { dependente ->
    dataNascimentoParentesco = tratarDatasComAnoIncorreto(dependente.pessoaDependente.dataNascimento.formatar("dd/MM/yyyy"))
    if (mapaBasePessoa[dependente.pessoaDependente.cpf]){sexo = mapaBasePessoa[dependente.pessoaDependente.cpf].sexo}else{sexo = ""}
    
    if (contadorDependente < 10) {
      
      listaDependentes << [
        idDependente: dependente.pessoaDependente.id.toString(),
        nomeDependente: dependente.pessoaDependente.nome,
        sexoDependente: sexo.subTexto(0,1),
        cpfDependente: formatarCpf(dependente.pessoaDependente.cpf),
        parentescoDependente: dependente.$grau.get("descricao"),
        dataNascimentoDependente: dataNascimentoParentesco,
        irrf: dependente.irrf?"S":"N",
        salarioFamilia: dependente.salarioFamilia?"S":"N",
      ]
      contadorDependente++;
    }
  }
}

//Parâmetro de matricula

ordenacaoMatricula = parametros.ordem.selecionado

filtroSelecaoMatricula = ""
if (parametros.matriculas.selecionados.size() > 0) {
  selecaoId = ("" + parametros.matriculas.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoMatricula = selecaoId
}

// Parâmetro Seleção Avançada
filtroSelecaoAvancada = ""
if (parametros.selecaoAvancadaMatricula.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancadaMatricula.selecionados).substituir("[", "").substituir("]", "")
  filtroSelecaoAvancada = "id in ($selecaoId)"
}


criterioMatricula = ""

if (filtroSelecaoMatricula != "") {
  criterioMatricula = Criterio.onde('id').contidoEm(filtroSelecaoMatricula, [delimitador: ''])
}


camposMatricula = "id, concurso.numeroEdital, pessoa.endereco.cep, pessoa.nome, pessoa.endereco.bairro.municipio.uf, pessoa.endereco.numero, pessoa.id, codigoMatricula.numero, codigoMatricula.contrato, dataInicioContrato, funcionario.cargo.id, funcionario.cargo.descricao, funcionario.cargoComissionado.descricao, funcionario.nivelSalarial.valor, funcionario.unidadePagamento, atoContrato.id, funcionario.dataOpcao, funcionario.contaFgts, pessoa.filiacao.nome, pessoa.endereco.logradouro.tipoLogradouro.descricao, pessoa.endereco.logradouro.descricao, pessoa.email.endereco, pessoa.grauInstrucao, pessoa.endereco.bairro.nome,pessoa.endereco.bairro.municipio.nome, funcionario.vinculoEmpregaticio.tipo, funcionario.vinculoEmpregaticio.id, funcionario.vinculoEmpregaticio.descricao, inicioVigencia, rendimentoMensal, pessoa.telefone.numero, rescisao.data, funcionario.nivelSalarial.descricao, situacao, organograma.descricao, funcionario.cargo.cbo.codigoClassificacao, pessoa.endereco.complemento, grupoFuncional.descricao, organograma.numero, funcionario.classeReferencia.classe, funcionario.classeReferencia.referencia, funcionario.dataBase, funcionario.quantidadeHorasSemana"
dadosMatricula.busca(campos: camposMatricula, ordenacao: ordenacaoMatricula, 
                     parametros: [selecaoAvancada: filtroSelecaoAvancada], 
                     criterio: criterioMatricula).each() { matricula -> 
  

  idPessoa = matricula.pessoa.id
  
  fotoPessoa = ""
  matriculaId = matricula.id
  
  foto = Dados.pessoal.v2.pessoaFisica.buscaFoto(campos: "url",parametros:["pessoaFisicaId":idPessoa],primeiro:true)?.url?:"";
  
  matriculaTipoLogradouro = matricula.pessoa.endereco.logradouro.tipoLogradouro.descricao
  matriculaDescriacaoLogradouro = matricula.pessoa.endereco.logradouro.descricao
  matriculaNumeroLogradouro = matricula.pessoa.endereco.numero
  matriculaComplementoEndereco = matricula.pessoa.endereco.complemento
  matriculaBairro = matricula.pessoa.endereco.bairro.nome
  matriculaCidade = matricula.pessoa.endereco.bairro.municipio.nome
  matriculaUfEstado = matricula.pessoa.endereco.bairro.municipio.uf
  matriculaCep = matricula.pessoa.endereco.cep  
  matriculaNumeroCodigo = (matricula.codigoMatricula.numero + "/" + matricula.codigoMatricula.contrato)
  matriculaDataAdmissao = tratarDatasComAnoIncorreto(matricula.dataInicioContrato.formatar("dd/MM/yyyy"))
  matriculaDescricaoCargo = matricula.funcionario.cargo.descricao
  matriculaDescricaoCargoComissionado = matricula.funcionario.cargoComissionado.descricao
  matriculaValorSalario = matricula.rendimentoMensal
  matriculaSituacao = matricula.situacao
  matriculaEmail = matricula?.pessoa?.email?.endereco?:""
  matriculaGrauInstrucao = matricula.pessoa.grauInstrucao
  matriculaDataDemissao = tratarDatasComAnoIncorreto(matricula.rescisao.data.formatar("dd/MM/yyyy"))
  matriculaVinculoEmpregaticio = matricula.funcionario.vinculoEmpregaticio.descricao
  matriculaUnidade = matricula.organograma.descricao
  matriculaCentroCusto = matricula.organograma.descricao
  matriculaCbo = matricula.funcionario.cargo.cbo.codigoClassificacao
  matriculaGrupoFuncional = matricula.grupoFuncional.descricao
  matriculaOrganograma = matricula.organograma.numero + " - " + matricula.organograma.descricao
  matriculaNivelDescricao = matricula.funcionario.nivelSalarial.descricao
  matriculaNivelClasse = matricula.funcionario.classeReferencia.classe
  matriculaNivelReferencia = matricula.funcionario.classeReferencia.referencia
  matriculaDataBase = tratarDatasComAnoIncorreto(matricula.funcionario.dataBase.formatar("dd/MM/yyyy")) 
  matriculaHorasSemanais = matricula.funcionario.quantidadeHorasSemana  
    
  parametroMatriculaId = matricula.id
  buscaPessoaFisica(matricula.pessoa.id)
  buscaFiliacao(matricula.pessoa.id)
  buscaDependente(matricula.pessoa.id)
  buscaTelefone(idPessoa)
  fotoPessoa = getFoto(idPessoa)
  
  //buscaLotacao(matricula.id)
  //buscaContaBancaria(matricula.pessoa.id)
  
  
  //Montando Listas
  listaFeriasProgramadas = []
  listaFeriasAfastamentos = []
  matriculaDataAfastamento = ""
  

  mapaRelatorio[matriculaId] = [
    matricula: matriculaNumeroCodigo,
    nomeFuncionario: nomePessoa,
    pessoa_endereco: matriculaTipoLogradouro + " " + matriculaDescriacaoLogradouro,
    pessoa_numero: matriculaNumeroLogradouro,
    pessoa_bairro: matriculaBairro,
    pessoa_cidade: matriculaCidade + "-" + matriculaUfEstado,
    pessoa_telefone: matriculaTelefoneFixo,
    pessoa_complemento: matriculaComplementoEndereco,
    pessoa_cep: matriculaCep,
    pessoa_naturalidade: naturalidadePessoa,
    pessoa_estadoCivil: estadoCivilPessoa,
    pessoa_dataNascimento: dataNascimentoPessoa,
    pessoa_grauInstrucao: matriculaGrauInstrucao,
    pessoa_nomePai: matriculaNomePai,
    pessoa_nomeMae: matriculaNomeMae,
    documento_numeroCtps: numeroCarteiraTrabalhoPessoa,
    documento_serieCtps: serieCarteiraTrabalhoPessoa,
    documento_emissaoCtps: dataEmissaoCarteiraTrabalhoPessoa,
    documento_ufCtps: ufCarteiraTrabalhoPessoa,
    documento_pisPasep: numeroPisPasespPessoa,
    documento_cpf: cpfPessoa,
    documento_rg: numeroRgPessoa,
    documento_orgaoEmissorRg: orgaoEmissorRgPessoa,
    documento_dataEmissaoRg: dataEmissaoRgPessoa,
    documento_ufRg: ufRgPessoa,
    documento_numeroCertificadoReservista: numeroCertificadoReservista,
    documento_tituloEleitor: numeroTituloEleitorPessoa,
    documento_secaoTituloEleitor: secaoTituloEleitorPessoa,
    documento_zonaTituloEleitor: zonaTituloEleitorPessoa,
    funcionais_dataBase: matriculaDataBase,
    funcionais_dataAdmissao: matriculaDataAdmissao,
    funcionais_dataDemissao: matriculaDataDemissao,
    funcionais_cargo: matriculaDescricaoCargo,
    funcionais_cargoComissionado: matriculaDescricaoCargoComissionado,
    funcionais_grupoFuncional: matriculaGrupoFuncional,
    funcionais_vinculo: matriculaVinculoEmpregaticio,
    funcionais_organograma: matriculaOrganograma,
    funcionais_nivelDescricao: matriculaNivelDescricao,
    funcionais_nivelClasse: matriculaNivelClasse,
    funcionais_nivelReferencia: matriculaNivelReferencia,
    funcionais_horasSemanais: matriculaHorasSemanais,
    listaDependentes: listaDependentes,
    foto: foto,
  ]
  
  fonte.inserirLinha(
    matricula: matriculaNumeroCodigo,
    nomeFuncionario: nomePessoa,
    pessoa_endereco: matriculaTipoLogradouro + " " + matriculaDescriacaoLogradouro,
    pessoa_numero: matriculaNumeroLogradouro,
    pessoa_bairro: matriculaBairro,
    pessoa_cidade: matriculaCidade + "-" + matriculaUfEstado,
    pessoa_telefone: matriculaTelefoneFixo,
    pessoa_complemento: matriculaComplementoEndereco,
    pessoa_cep: matriculaCep,
    pessoa_naturalidade: naturalidadePessoa,
    pessoa_estadoCivil: estadoCivilPessoa,
    pessoa_dataNascimento: dataNascimentoPessoa,
    pessoa_grauInstrucao: matriculaGrauInstrucao,
    pessoa_nomePai: matriculaNomePai,
    pessoa_nomeMae: matriculaNomeMae,
    documento_numeroCtps: numeroCarteiraTrabalhoPessoa,
    documento_serieCtps: serieCarteiraTrabalhoPessoa,
    documento_emissaoCtps: dataEmissaoCarteiraTrabalhoPessoa,
    documento_ufCtps: ufCarteiraTrabalhoPessoa,
    documento_pisPasep: numeroPisPasespPessoa,
    documento_cpf: cpfPessoa,
    documento_rg: numeroRgPessoa,
    documento_orgaoEmissorRg: orgaoEmissorRgPessoa,
    documento_dataEmissaoRg: dataEmissaoRgPessoa,
    documento_ufRg: ufRgPessoa,
    documento_numeroCertificadoReservista: numeroCertificadoReservista,
    documento_tituloEleitor: numeroTituloEleitorPessoa,
    documento_secaoTituloEleitor: secaoTituloEleitorPessoa,
    documento_zonaTituloEleitor: zonaTituloEleitorPessoa,
    funcionais_dataBase: matriculaDataBase,
    funcionais_dataAdmissao: matriculaDataAdmissao,
    funcionais_dataDemissao: matriculaDataDemissao,
    funcionais_cargo: matriculaDescricaoCargo,
    funcionais_cargoComissionado: matriculaDescricaoCargoComissionado,
    funcionais_grupoFuncional: matriculaGrupoFuncional,
    funcionais_vinculo: matriculaVinculoEmpregaticio,
    funcionais_organograma: matriculaOrganograma,
    funcionais_nivelDescricao: matriculaNivelDescricao,
    funcionais_nivelClasse: matriculaNivelClasse,
    funcionais_nivelReferencia: matriculaNivelReferencia,
    funcionais_horasSemanais: matriculaHorasSemanais,
    listaDependentes: listaDependentes,
    foto: foto,
  )
  
}

//imprimir mapaRelatorio

retornar fonte