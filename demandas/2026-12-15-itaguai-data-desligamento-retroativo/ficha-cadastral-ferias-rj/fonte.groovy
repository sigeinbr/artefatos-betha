histMatricula = importar('dados_historico_matricula')

// ---------------------------------------------------------------------------------------------------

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

// ---------------------------------------------------------------------------------------------------

pFuncionario 		 = parametros.funcionario.selecionado.valor
pSelecao 			 = parametros.selecao.selecionados
pCompetencia 		 = parametros.competencia.valor
pSituacao   		 = parametros.situacao.selecionados.valor
competenciaLocalDate = pCompetencia.formatar("yyyy-MM-dd") + 'T00:00:00.000'
situacaoMatricula    = parametros.situacaoMatricula.selecionados.valor

esquema = [
  nome 				: Esquema.caracter,  
  codigo			: Esquema.caracter,
  totalVencidas		: Esquema.inteiro,
  dataAdmissao		: Esquema.caracter,
  dataInicial		: Esquema.caracter,
  dataFinal			: Esquema.caracter,
  dataPrevisto		: Esquema.caracter,
  quebraCampo       : Esquema.caracter,
  descricaoQuebra	: Esquema.caracter,
  faltas            : Esquema.caracter,
  direito           : Esquema.caracter,
  cancelado         : Esquema.caracter,
  rescisao          : Esquema.caracter,
  suspensao         : Esquema.caracter,
  situacao          : Esquema.caracter,
  saldo             : Esquema.caracter,
  matricula: Esquema.caracter,
  matriculaNome: Esquema.caracter,
  matriculaAdmissao: Esquema.caracter,
  matriculaDataBase: Esquema.caracter,
  matriculaRescisao: Esquema.caracter,
  matriculaRescisaoRetroativa: Esquema.caracter,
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
  pessoaEleitorSecao: Esquema.caracter,
  foto: Esquema.caracter,
  dependentes: Esquema.objeto([ salarioFamilia: Esquema.caracter,
                               sexo: Esquema.caracter,
                               cpf: Esquema.caracter,
                               irrf: Esquema.caracter,
                               nomeSocial: Esquema.caracter,
                               nome: Esquema.caracter,
                               grau: Esquema.caracter,
                               dataNascimento: Esquema.caracter])
]

// Data de desligamento retroativa do eSocial (ticket 67984).
// Fica no calculo da rescisao (buscaCalculoRescisao), que nao traz matricula nem folha:
// 1) calculos do mesmo motivo, com data retroativa valida e mesma data de rescisao da matricula;
// 2) para cada candidato, a folha de rescisao da matricula e achada pelo filtro calculoId das remuneracoes.
buscarDataRetroativa = { mat ->
  resultado = ""
  idMotivo = mat.rescisao?.motivoRescisao?.id
  if (idMotivo && mat.rescisao?.data) {
    dataRescisaoMatricula = mat.rescisao.data.format("yyyy-MM-dd")
    candidatos = []
    calculos = Dados.folha.v2.calculoFolha.buscaCalculoRescisao(campos: "id, dataRescisao, dataDesligamentoRetroativo", criterio: "motivoRescisao.id = " + idMotivo) ?: []
    calculos.each { c ->
      if (c.dataDesligamentoRetroativo && c.dataDesligamentoRetroativo.format("yyyy").toInteger() > 1900
          && c.dataRescisao && c.dataRescisao.format("yyyy-MM-dd") == dataRescisaoMatricula) {
        candidatos << c
      }
    }
    candidatos.each { c ->
      if (resultado == "") {
        folhas = Dados.folha.v2.remuneracoes.busca(campos: "id", criterio: "calculoId = " + c.id + " and matricula.id = " + mat.id + " and tipoProcessamento = 'RESCISAO'") ?: []
        if (folhas.size() > 0) {
          resultado = c.dataDesligamentoRetroativo.format("dd/MM/yyyy")
        }
      }
    }
  }
  return resultado
}


// Fontes de Dados
fonte = Dados.dinamico.v2.novo(esquema)
fonteMatricula = Dados.pessoal.v2.matriculas
fontePeriodoAquisitivo = Dados.folha.v2.periodoAquisitivo
fonteOrganogramas = Dados.pessoal.v2.organogramas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
dado = []

// Ordenações e Quebras
quebra = "${parametros.quebra.selecionado}"
ordem = ''
if (quebra == 'grupoFuncional') {
  ordem = "grupoFuncional.descricao "
} else if (quebra == 'organogramaNivel3') {
  ordem = "organograma.numero asc"
} else if (quebra == 'secretaria') {
  ordem = "organograma.numero asc"
} /*else if (quebra == 'lotacaoFisica') {
ordem = "lotacaoFisica.descricao "
}*/ else if (quebra == 'vinculoEmpregaticio') {
  ordem = "matricula.vinculoEmpregaticio.descricao"
}

if (ordem) {
  ordem = ordem + ", id asc"
} else {
  ordem = "id asc"
}    
imprimir "ordem: " + ordem

fSelecao = ""
if (pSelecao) {
  mSelecao = []
  pSelecao.each{
    mSelecao << it.valor
  }
  fSelecao = Criterio.onde('id').contidoEm(mSelecao, [delimitador: ''])
}

fFuncionario = "id in (${pFuncionario})"

if (situacaoMatricula) {
  fFuncionario += " and situacao in ('${situacaoMatricula.join("','")}')"
}
imprimir('fFuncionario'+fFuncionario)

//fSituacao = ""
if (pSituacao) {
  pSituacao = pSituacao.join("','")
  fSituacao = "situacao in ('${pSituacao}')"
}

//Parâmetro Históricos
pHistorico = parametros.pHistorico.selecionado
matriculas = ''

camposMatricula = "id, pessoa(nome, id), codigoMatricula(contrato, numero), dataInicioContrato, grupoFuncional(descricao), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao), funcionario(vinculoEmpregaticio(descricao), recebido(descricaoLotacaoFisicaOrigem), cargo(descricao))"
dadosMatricula = fonteMatricula.busca(campos: camposMatricula, criterio: fFuncionario, ordenacao: ordem, parametros: [selecaoAvancada: fSelecao])
dependentes = []
dadosMatricula.each{ imat ->
  if(pHistorico.toString() == "SIM"){
    matriculas = histMatricula.getHistorico(imat.id, competenciaLocalDate)
  }else{
    matriculas = imat
  }
  
  // --------------------------------------------------------------------------------
  fonteMatriculas = Dados.pessoal.v2.matriculas;
  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
  
  filtroMatriculas = "id = " + matriculas.id
  
  dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas,campos: "id,codigoMatricula(numero), pessoa(nome,id,endereco(logradouro(descricao),bairro(nome,municipio(nome)),cep,numero,complemento),filiacao(nome,tipoFiliacao),telefone(descricao,tipo,numero)), dataInicioContrato, funcionario(dataBase, quantidadeHorasSemana, cargo(descricao), cargoComissionado(descricao), classeReferencia(classe, referencia), nivelSalarial(descricao), vinculoEmpregaticio(descricao)), rescisao(data, motivoRescisao(id)), grupoFuncional(descricao), organograma(numero, descricao)")
  dependentesMatricula = []
Dados.pessoal.v2.pessoaFisica.buscaDependente(
    parametros: ["pessoaFisicaId": imat.pessoa.id],
    campos: "salarioFamilia, irrf, id, grau, pessoaDependente(cpf, id, nome, dataNascimento), pensao, aplicacaoDesconto, percentualDesconto, valorDesconto, percentualPensaoFgts"
).each { itemDependentes ->
    criterioPessoaFisica = "cpf = '$itemDependentes.pessoaDependente.cpf'"
    dadosPessoaFisica = fontePessoaFisica.busca(criterio: criterioPessoaFisica, campos: "nome, cpf, sexo")
    sexo = ""
    percorrer(dadosPessoaFisica) { itemPessoaFisica ->
        sexo = itemPessoaFisica.sexo
        parar()
    }
    dependentesMatricula << [
        salarioFamilia : itemDependentes.salarioFamilia ? "S" : "N",
        sexo           : sexo == "FEMININO" ? "F" : "M",
        cpf            : formatarCpf(itemDependentes.pessoaDependente.cpf),
        irrf           : itemDependentes.irrf ? "S" : "N",
        nomeSocial     : getNomeSocial(itemDependentes.pessoaDependente.id),
        nome           : nomeSocial ?: itemDependentes.pessoaDependente.nome,
        grau           : getGrauDependente(itemDependentes.grau),
        dataNascimento : itemDependentes.pessoaDependente.dataNascimento.formatar('dd/MM/yyyy')
    ]
}
  percorrer (dadosMatriculas) { m ->
    dadosPessoaFisica = fontePessoaFisica.busca(criterio: "id = " + m.pessoa.id,campos: "dataEmissaoRg,grauEscolaridade,situacaoGrauEscolaridade,estadoCivil,naturalidade,ufNaturalidade,dataNascimento,numeroRgIdentidade, orgaoEmissorRg, ufRg, numeroCarteiraTrabalho, serieCarteiraTrabalho, ufCarteiraTrabalho, dataEmissaoCarteiraTrabalho, numeroPisPasep, cpf, numeroTituloEleitor, zonaTituloEleitor, secaoTituloEleitor, numeroCertificadoReservista")
    percorrer (dadosPessoaFisica) { p ->
      
      foto = Dados.pessoal.v2.pessoaFisica.buscaFoto(campos: "url",parametros:["pessoaFisicaId":p.id],primeiro:true)?.url?:"";
      imprimir foto
      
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
      rescisaoRetroativa = (rescisao != "") ? buscarDataRetroativa(m) : ""
      escolaridade = ""
      se(p.grauEscolaridade?:"" != ""){
        escolaridade = "${p.$grauEscolaridade?.descricao?:""}"
      }
      se(p.situacaoGrauEscolaridade?:"" != ""){
        escolaridade += " ${p.$situacaoGrauEscolaridade?.descricao?:""}"
      }
      naturalidade = p.naturalidade?:"" + " / " + p.ufNaturalidade?:""
      estadoCivil = p.$estadoCivil ? p.$estadoCivil.descricao: ""
      dado << [
        dependentes: dependentesMatricula,
        foto: foto,
        matricula: m.codigoMatricula.numero,
        matriculaNome: m.pessoa.nome,
        matriculaAdmissao: m.dataInicioContrato.format("dd/MM/yyyy"),
        matriculaDataBase: m.funcionario.dataBase.format("dd/MM/yyyy"),
        matriculaRescisao: rescisao,
        matriculaRescisaoRetroativa: rescisaoRetroativa,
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
  // --------------------------------------------------------------------------------
  
  def quebraCampo = ""
  def descricaoQuebra = ""
  if (quebra == 'grupoFuncional') {
    quebraCampo = matriculas.grupoFuncional.descricao
    descricaoQuebra = "Grupo funcional"
  } else if (quebra == 'organogramaNivel3') {
    quebraCampo = matriculas.organograma.descricao
    descricaoQuebra = "Estrutura organizacional"
  } else if (quebra == 'vinculoEmpregaticio') {
    quebraCampo = matriculas.funcionario.vinculoEmpregaticio.descricao
    descricaoQuebra = "Vinculo Empregatício"    
  } else if (quebra == 'lotacaoFisica') {
    fonteMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":matriculas.id]).each{ itemLotacao ->      	
      quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
    }
    descricaoQuebra = "Lotação Física Principal"    
  } else if (quebra == 'cargo') {
    quebraCampo = matriculas.funcionario.cargo.descricao
    descricaoQuebra = "Cargo"
  } else if (quebra == 'secretaria') {
    quebraCampo = getDescricaoOrganograma(matriculas.organograma.id, true )
    descricaoQuebra = "Secretaria"
    if (!quebraCampo) {
      continuar()
    }
  } else {
    quebraCampo = ""
  }
  //imprimir "quebraCampo" + quebraCampo
  
  totalVencidas = 0
  periodoInicial = ""
  periodoFinal = ""
  dataPrevisto = ""
    
  camposPeriodoAquisitivo = "situacao, dataInicial, dataFinal, competenciaFechamentoProvisao, faltasBrutas, diasAdquiridos, cancelados, diasAnuladosRescisao, suspensos, saldo"
  criterioPeriodoAquisitivo = fSituacao //"situacao in ('EM_ANDAMENTO','ADQUIRIDO','QUITADO','CANCELADO')"
  dadosPeriodoAquisitivo = fontePeriodoAquisitivo.buscaPeriodoAquisitivo(parametros: ["matriculaId":imat.id], criterio: criterioPeriodoAquisitivo, campos: camposPeriodoAquisitivo, valorPadrao: false, ordenacao: "dataFinal desc")
  //dadosPeriodoAquisitivo.sort{it.id}
  
  dadosPeriodoAquisitivo.each{ periodos ->   
    
    periodoInicial = Datas.formatar(periodos.dataInicial,'dd/MM/yyyy').toString()
    periodoFinal = Datas.formatar(periodos.dataFinal,'dd/MM/yyyy').toString()          
    diferencaMes = Datas.diferencaMeses(periodos.dataFinal,pCompetencia)
    //imprimir "periodos.situacao : " + periodos.situacao
    
    switch(periodos.situacao) {
      case 'EM_ANDAMENTO':
      if (diferencaMes in [10,11,12]) {
        situacao = 'A Vencer'
      } else {
        situacao = 'Proporcional'
      }
      break
      case 'ADQUIRIDO':
      if (diferencaMes < 20) {
        totalVencidas =+ 1
      } else if (diferencaMes > 20) {
        totalVencidas =+ 1    
      } else {
        totalVencidas =+ 1
      }
      break
    }
    
    if( periodoInicial && matriculas != "") {
      //imprimir "Vai inserir o registro : " + periodoInicial
      dado << [
        dependentes: dependentesMatricula,
        nomeSocial      : getNomeSocial(matriculas.pessoa.id),
        nome			: nomeSocial ?: matriculas.pessoa.nome, 
        codigo			: matriculas.codigoMatricula.numero + "/" + matriculas.codigoMatricula.contrato,
        totalVencidas	: totalVencidas,
        dataAdmissao	: matriculas.dataInicioContrato.formatar("dd/MM/yyyy"),
        dataInicial		: periodoInicial,
        dataFinal		: periodoFinal,
        dataPrevisto	: dataPrevisto,
        quebraCampo     : quebraCampo,
        descricaoQuebra : descricaoQuebra,
        faltas          : periodos.faltasBrutas,
        direito         : periodos.diasAdquiridos,
        cancelado       : periodos.cancelados,
        rescisao        : periodos.diasAnuladosRescisao,
        suspensao       : periodos.suspensos,
        situacao        : periodos.$situacao.descricao,
        saldo           : periodos.saldo
      ]     
    }
  }
}
dado.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo }
dado.each { idad ->
  imprimir "idad: ", idad
  fonte.inserirLinha(idad)
}






//Funções
def getDescricaoConfiguracaoOrganograma(Object organograma, Boolean secretaria = true, int nivel = 0) {
  if (secretaria) {
    return organograma.configuracao.niveis.find { n -> n.nivelSecretaria }?.descricao
  }
  
  return organograma.configuracao.niveis.find { n -> n.nivel.toInteger().equals(nivel) }?.descricao
}

def getQuebra(String quebra, Object objeto) {
  switch (quebra) {
    case 'grupoFuncional':
    return objeto.grupoFuncional
    break
    case 'organogramaNivel3':
    return objeto.organogramaDescricao
    break
    case 'secretaria':
    return objeto.secretariaDescricao
    break
  }
}

def getDescricaoOrganograma(long id, boolean nivelSecretaria = true, int nivelRetorno = 0) {
  Object organograma = fonteOrganogramas.busca(criterio: "id = $id").find()
  
  if (!organograma) {
    return "SEM ORGANOGRAMA"
  }
  
  int nivel = organograma?.nivel
  int nivelBusca = nivelRetorno
  
  try {
    List niveisConfiguracao = organograma.configuracao.niveis
    if (nivelSecretaria) nivelBusca = niveisConfiguracao.find { no -> no.nivelSecretaria }.nivel
    int tamanhoOrganograma = organograma.numero.toString().length()
    int quantidadeDigitos = niveisConfiguracao.findAll { it.nivel <= nivelBusca }.sort {
      it.nivel
    }.sum(0, { o -> o.quantidadeDigitos })
    String mascara = niveisConfiguracao.findAll().sort {
      it.nivel
    }.collect { o -> "(\\w{${o.quantidadeDigitos}})" }.toString().replaceAll(/\[|\]|\,|\s*/, '')
    String numeroOrganogramaBusca = organograma.numero.take(quantidadeDigitos).toString().padRight(tamanhoOrganograma, '0')
    Object organogramaBusca = fonteOrganogramas.busca(criterio: "numero = '$numeroOrganogramaBusca'").find { o -> o.configuracao.id.equals(organograma.configuracao.id) }
    String formatado = ''
    organogramaBusca.numero.toString().replaceAll(mascara) { matcher ->
      matcher.eachWithIndex { entry, int i ->
        i > 0 ? formatado = formatado + (entry + getSeparador(niveisConfiguracao.find {
          it.nivel == 1
        }.separador, i == niveisConfiguracao.size())) : ''
      }
    };
      return formatado + " - " + organogramaBusca.descricao
  } catch (e) {
    return "Não foi possível formatar o organograma. Erro : $e"
  }
}

def getSeparador(sep, ultimoNivel = false) {
  if (ultimoNivel) return ''
  switch (sep) {
    case 'PONTO':
    return '.'
    break
    case 'HIFEN':
    return '-'
    break
    case 'BARRA':
    return '/'
    break
  }
}

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}
def getGrauDependente(grau){
  switch (grau) {
    case "FILHO":
    return "Filho(a)"
    break
    
    case "CONJUGE":
    return "Cônjuge"
    break
    
    case "PAI_MAE":
    return "Pai/Mãe)"
    break
    
    case "IRMAO":
    return "Irmão(ã)"
    break
    
    case "AVO":
    return "Avô(ó)"
    break
    
    case "NETO":
    return "Neto(a)"
    break
    
    case "ENTEADO":
    return "Enteado(a)"
    break
    
    case "MENOR_TUTELADO":
    grau = "Menor tutelado"
    break
    
    case "COMPANHEIRO":
    return "Companheiro(a)"
    break
    
    case "BISNETO":
    return "Bisneto(a)"
    break
    
    case "BISAVO":
    return "Bisavô(ó)"
    break
    
    default:
      return "Não encontrado"
    break
  }
}
return fonte
// 2026-12-15
