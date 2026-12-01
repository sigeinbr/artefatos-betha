/**
* Enums
*/
LADO_ATINGIDO = [
  
  NENHUM : '',
  DIREITO : ' - Direito',
  ESQUERDO : ' - Esquerdo',
  AMBOS : ' - Ambos'
  
];

TIPO_RESPONSAVEL_CAT = [
  
  EMPREGADOR : '1',
  ENTIDADE_SINDICAL : '2',
  MEDICO_ASSISTENTE : '3',
  DEPENDENTE_EMPREGADO : '4',
  AUTORIDADE_PUBLICA : '5',
  ORGAO_GESTOR_MAO_OBRA : ''
  
];


/**
* Parâmetros
*/
criterioCat = '';
if (parametros.funcionarios.selecionados){
  listaIdFuncionario = []
  parametros.funcionarios.selecionados.each { item ->
    listaIdFuncionario << Long.valueOf(item.toString())
  }  
  
  criterioCat = Criterio.onde('acidenteTrabalho.matricula.id').contidoEm(listaIdFuncionario);  
}

/**
* Fonte de dados
*/
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula;
fonteCats = Dados.rh.v1.cats;
fonteEntidade = Dados.pessoal.v2.entidade;
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteVinculoEmpregaticio = Dados.pessoal.v2.vinculoEmpregaticio;
fonteAcidenteTrabalho = Dados.rh.v1.acidenteTrabalho;
fonteAtendimentosMedicos = Dados.rh.v1.atendimentosMedicos;
fonteAtestados = Dados.rh.v1.atestados;
fonteAfastamentos = Dados.pessoal.v2.afastamentos;
//validar, pois só tinha no folha
fonteManutencaoEstabelecimento = Dados.pessoal.v2.manutencaoEstabelecimento;


/**
* Modelo de dado do relatório
*/
esquema = [
  tipoResponsavelCat: Esquema.caracter,
  tipoCat: Esquema.caracter,
  nomeEntidade: Esquema.caracter,  
  cnpjEntidade: Esquema.caracter,
  cnae: Esquema.caracter,
  enderecoEntidade: Esquema.caracter,
  bairroEntidade: Esquema.caracter,
  cepEntidade: Esquema.caracter,
  cidadeEntidade: Esquema.caracter,
  ufEntidade: Esquema.caracter,
  telefoneEntidade: Esquema.caracter,
  nomePessoa: Esquema.caracter,
  nomeMae: Esquema.caracter,
  dataNascimento: Esquema.caracter,
  sexo: Esquema.caracter,
  estadoCivil: Esquema.caracter,
  ctps: Esquema.caracter,
  ufEmissaoCtps: Esquema.caracter,
  serieCtps: Esquema.caracter, 
  numeroRgIdentidade: Esquema.caracter,
  dataEmissaoRg: Esquema.caracter  ,
  orgaoEmissorRg: Esquema.caracter,
  ufRg: Esquema.caracter,
  numeroPisPasep: Esquema.caracter,
  rendimentoMensal: Esquema.numero,
  pessoaEndereco: Esquema.caracter,
  bairroPessoa: Esquema.caracter,
  cepPessoa: Esquema.caracter,
  cidadePessoa: Esquema.caracter,
  ufPessoa: Esquema.caracter,
  numeroCasaPessoa: Esquema.caracter,
  cargo: Esquema.caracter,
  cbo: Esquema.caracter,
  filiacaoPrevidenciaSocial: Esquema.caracter,
  aposentado: Esquema.caracter,
  naturezaAtividade: Esquema.caracter,
  dtOcorrencia: Esquema.caracter,
  hrOcorrencia: Esquema.caracter,
  horasTrabalhadasAntesAcidente: Esquema.caracter,
  houveAfastamento: Esquema.caracter,
  inicioAfastamento: Esquema.caracter,
  localAcidente: Esquema.caracter,
  cidadeAcidente: Esquema.caracter,
  ufAcidente: Esquema.caracter,
  especificacaoLocalAcidente: Esquema.caracter,
  agenteCausadorResumo: Esquema.caracter,
  descricaoAcidentado: Esquema.caracter,
  boletimOcorrencia: Esquema.caracter,
  obito: Esquema.caracter,
  testemunha1_nome:  Esquema.caracter,
  testemunha1_endereco: Esquema.caracter,
  testemunha1_bairro: Esquema.caracter,
  testemunha1_cep: Esquema.caracter,
  testemunha1_cidade: Esquema.caracter,
  testemunha1_uf: Esquema.caracter,
  testemunha1_telefone: Esquema.caracter,
  testemunha2_nome:  Esquema.caracter,
  testemunha2_endereco: Esquema.caracter,
  testemunha2_bairro: Esquema.caracter,
  testemunha2_cep: Esquema.caracter,
  testemunha2_cidade: Esquema.caracter,
  testemunha2_uf: Esquema.caracter,
  testemunha2_telefone: Esquema.caracter,
  nomeEstabelecimento: Esquema.caracter,
  inicioAtestado: Esquema.caracter,
  internacao: Esquema.caracter,
  descricaoLesao: Esquema.caracter,
  diagnostico: Esquema.caracter,
  cids: Esquema.caracter,
  observacaoMedica: Esquema.caracter,
  tipoOcorrencia: Esquema.caracter,
  numeroMatricula: Esquema.caracter,
  partesAtingidas: Esquema.caracter,
  cidPrincipal: Esquema.caracter,
  dataEmissaoCTPS: Esquema.caracter,
  indiAfast: Esquema.caracter,
  horaAtendimento: Esquema.caracter,
  duracaoFormatada: Esquema.caracter
]

/*/
* Criando esquema
*/
fonte = Dados.dinamico.v2.novo(esquema)


/*
* Dados da entidade
*/
entidade = fonteEntidade.buscaEntidade(primeiro:true,campos: "vigencia, nome, cnpj, endereco(bairro(nome), cep, logradouro(municipio(nome, estado(sigla)), tipoLogradouro(descricao), descricao), numero), telefone(telefonePrincipal)");
se (!entidade.vigencia) {
  suspender 'Processo cancelado, é necessário configurar a entidade!';
}

/*
* Dados do CAT
*/
if (criterioCat) {
  dadosCats = fonteCats.busca(campos: "obito, acidenteTrabalho(matricula(id), id), id, dataEmissao, tipoResponsavelCat, tipoCat",criterio: criterioCat, ordenacao: "dataEmissao, acidenteTrabalho.matricula.id asc")
} else {
  dadosCats = fonteCats.busca(campos: "obito, acidenteTrabalho(matricula(id), id), id, dataEmissao, tipoResponsavelCat, tipoCat",ordenacao: "dataEmissao, acidenteTrabalho.matricula.id asc")
}

percorrer (dadosCats) { itemCats ->
  se (!itemCats.acidenteTrabalho) {
    suspender 'Processo cancelado, não foi encontrado o acidente de trabalho do C.A.T. ' + itemCats.id + '!';
  }
  
  matricula = getDadosMatricula(itemCats.acidenteTrabalho.matricula.id);
  se (!matricula.pessoa.id) {
    suspender 'Processo cancelado, não foi encontrada a pessoa da matrícula ' + matricula.id + '!';
  }
  
  matriculaHistorica = getDadosMatriculaHistorico(itemCats.acidenteTrabalho.matricula.id, itemCats.dataEmissao);
  pessoaFisica = getPessoaFisica(matricula.pessoa.id);
  acidente = getAcidenteDeTrabalho(itemCats.acidenteTrabalho.id);
  atendimentoMedico = getAtendimentoMedico(itemCats.atendimentoMedico.id);
  afastamento = getAfastamento(itemCats.acidenteTrabalho.matricula.id, acidente.dtOcorrencia);
  atestado = getAtestado(atendimentoMedico.atestado.id);
  testemunha = getTestemunhas(acidente.testemunhas);
  
  
  fonte.inserirLinha(
    tipoResponsavelCat: getDescricaoTipoResponsavel(itemCats.tipoResponsavelCat),
    tipoCat: getDescricaoTipoCat(itemCats.tipoCat),  
    nomeEntidade: entidade.nome,  
    cnpjEntidade: formataCNPJ(entidade.cnpj),
    cnae: getCNAE(entidade.id, entidade.vigencia),
    enderecoEntidade: montarEndereco(entidade.endereco),
    bairroEntidade: entidade.endereco.bairro.nome,
    cepEntidade: formataCep(entidade.endereco.cep),
    cidadeEntidade: entidade.endereco.logradouro.municipio.nome,
    ufEntidade: entidade.endereco.logradouro.municipio.estado.sigla,
    telefoneEntidade: formataTelefone(entidade.telefone.telefonePrincipal),
    nomePessoa: pessoaFisica.nome,
    nomeMae: getNomeDaMae(matricula.pessoa.filiacao),
    dataNascimento: pessoaFisica.dataNascimento ? pessoaFisica.dataNascimento.formatar('dd/MM/yyyy') : '',
    sexo: getSexo(matricula.pessoa.sexo),
    estadoCivil: getEstadoCivil(pessoaFisica.estadoCivil),
    ctps: matricula.pessoa.ctps,
    ufEmissaoCtps: matricula.pessoa.ufEmissaoCtps,
    serieCtps: matricula.pessoa.serieCtps,
    numeroRgIdentidade: pessoaFisica.numeroRgIdentidade,
    dataEmissaoRg: pessoaFisica.dataEmissaoRg ? pessoaFisica.dataNascimento.formatar('dd/MM/yyyy') : '' ,
    orgaoEmissorRg: pessoaFisica.orgaoEmissorRg,
    ufRg: pessoaFisica.ufRg,
    numeroPisPasep: pessoaFisica.numeroPisPasep,
    rendimentoMensal: matriculaHistorica.rendimentoMensal ? matriculaHistorica.rendimentoMensal : 0,
    pessoaEndereco: montarEndereco(matricula.pessoa.endereco),
    bairroPessoa: matricula.pessoa.endereco.bairro.nome,
    cepPessoa: formataCep(matricula.pessoa.endereco.cep),
    cidadePessoa: matricula.pessoa.endereco.bairro.municipio.nome,
    ufPessoa: matricula.pessoa.endereco.bairro.municipio.uf,
    numeroCasaPessoa: formataTelefone(matricula.pessoa.telefone.numero),
    cargo: matriculaHistorica.funcionario.cargo.descricao,
    cbo: matriculaHistorica.funcionario.cargo.cbo.codigoClassificacao,
    filiacaoPrevidenciaSocial: getFiliacaoPrevidenciaSocial(matriculaHistorica.funcionario.vinculoEmpregaticio.id),
    aposentado: getBoolean(matricula.aposentado),
    naturezaAtividade: getNaturezaDaAtividade(matricula.funcionario.naturezaAtividade),
    dtOcorrencia: acidente.dtOcorrencia,
    hrOcorrencia: acidente.hrOcorrencia,
    horasTrabalhadasAntesAcidente: formatHorasTrabalhadasAntesAcidente(acidente.horasTrabalhadasAntesAcidente),
    houveAfastamento: afastamento.houveAfastamento,
    inicioAfastamento: afastamento.inicioAfastamento,
    localAcidente: getLocalAcidente(acidente.tipoLocalAcidente),
    cidadeAcidente: acidente.endereco.bairro.municipio.nome,
    ufAcidente: acidente.endereco.bairro.municipio.estado.uf,
    especificacaoLocalAcidente: acidente.especificacaoLocal,
    agenteCausadorResumo: acidente.agenteCausador.resumo,
    descricaoAcidentado: acidente.descricaoAcidentado,
    boletimOcorrencia: getBoolean(acidente.boletimOcorrencia),
    obito: getBoolean(itemCats.obito),
    testemunha1_nome: testemunha[0].nome,
    testemunha1_endereco: testemunha[0].endereco,
    testemunha1_bairro: testemunha[0].bairro,
    testemunha1_cep: formataCep(testemunha[0].cep),
    testemunha1_cidade: testemunha[0].cidade,
    testemunha1_uf: testemunha[0].uf,
    testemunha1_telefone: formataTelefone(testemunha[0].telefone),
    testemunha2_nome: testemunha[1].nome,
    testemunha2_endereco: testemunha[1].endereco,
    testemunha2_bairro: testemunha[1].bairro,
    testemunha2_cep: formataCep(testemunha[1].cep),
    testemunha2_cidade: testemunha[1].cidade,
    testemunha2_uf: testemunha[1].uf,
    testemunha2_telefone: formataTelefone(testemunha[1].telefone),
    nomeEstabelecimento: atestado?.estabelecimento?.razaoSocial,
    inicioAtestado: atestado?.inicioAtestado?.formatar('dd/MM/yyyy'),
    internacao: getBoolean(atendimentoMedico?.diagnostico?.internacao),
    descricaoLesao: atendimentoMedico?.diagnostico?.descricaoLesao,
    diagnostico: atendimentoMedico?.diagnostico?.descricaoDiagnostico,
    cids: getCodigoCid(atestado),
    observacaoMedica: atendimentoMedico?.diagnostico.observacaoMedica,
    tipoOcorrencia: getOcorrencia(acidente.ocorrencia),
    numeroMatricula: matricula.codigoMatricula.numero,
    partesAtingidas: getPartesAtingidas(acidente),
    cidPrincipal: getCidPrincipal(atestado),
    dataEmissaoCTPS: getDataEmissaoCTPS(pessoaFisica),
    indiAfast: getIndAfast(atestado),
    horaAtendimento: (atendimentoMedico ? atendimentoMedico.dataHora.formatar("HH:mm") : ''),
    duracaoFormatada: atestado?.duracao ? formataDuracao(atestado.duracao, atestado.unidade) : ''
  )
}

def formataDuracao(duracao, unidade) {  
  if (unidade == 'HORAS') {
    return horaDecimalParaHora(duracao);
  } 
  return duracao + ' ' + unidade.minusculo;
}

String horaDecimalParaHora(BigDecimal horaDecimal) {
    int horas = horaDecimal.intValue()
    int minutos = ((horaDecimal - horas) * 60).intValue()
    return String.format('%02d:%02d', horas, minutos)
}

def getIndAfast(atestado){
  if (atestado.tipoAfastamento) {
    return '1'
  } else {
    return '2'
  }
}


def getCodigoCid(atestado) {
  codigo = atestado?.cids?.codigo;
  
  if (!codigo) {
    codigo = '';
  }
  
  return codigo;
}

def getPartesAtingidas(acidente) {
  partesAtingidas = [];
  if(acidente.partesAtingidas){
    acidente.partesAtingidas.each {
      partesAtingidas << (it.descricao + LADO_ATINGIDO[it.ladoAtingido]);
    }  
  }
  return partesAtingidas.join(", ");
}


def formataTelefone(numeroTelefone) {
  def padrao = /([0-9]{2})([0-9]{4})([0-9]{4})/
  def formato = /($1) $2-$3/
  
  if (numeroTelefone) {
    return numeroTelefone.replaceAll(padrao, formato);
  }
  
  return '';
}

def formatHorasTrabalhadasAntesAcidente(String input) {
    if (input =~ /^\d{4}$/) {
        def hours = input[0..1]
        def minutes = input[2..3]

        def horasTrabalhadasAntesAcidente = "${hours}:${minutes}"

        return horasTrabalhadasAntesAcidente
    } else {
        return "Formato inválido. Insira 4 dígitos."
    }
}

def formataCNPJ(cnpj) {
  def padrao = /([0-9]{2})([0-9]{3})([0-9]{3})([0-9]{4})([0-9]{2})/
  def formato = /$1.$2.$3\/$4-$5/
  
  if (cnpj) {
    return cnpj.replaceAll(padrao, formato);
  }
  
  return '';
}

def formataCep(cep) {
  def padrao = /([0-9]{5})([0-9]{3})/
  def formato = /$1-$2/
  
  if (cep) {
    return cep.replaceAll(padrao, formato);
  }
  
  return '';
}

def getCNAE(id, data) {
  filtroManutencaoEstabelecimento = "entidade = ${id} and inicioVigencia = '${data}'";
  dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(filtroManutencaoEstabelecimento, campos: "encargosGeral(cnaePreponderante)",primeiro:true);
  
  return dadosManutencaoEstabelecimento? dadosManutencaoEstabelecimento.encargosGeral.cnaePreponderante : '--- ----' ;
  
}

def getDescricaoTipoResponsavel(tipoResponsavel){
  return tipoResponsavel? TIPO_RESPONSAVEL_CAT[tipoResponsavel] : '';
}

def getAfastamento(id, data) {
	
  afastamento = [
    houveAfastamento : '2', 
    inicioAfastamento : ''  
  ];
  
  dataAcidente = converteData(data);
  filtroAfastamentos = Criterio.onde('matricula.id').igual(id).e('inicioAfastamento').igual(dataAcidente,[formatacao: 'yyyy-MM-dd']).e('decorrente').igual('ACIDENTE_DOENCA');
  
  dadoAfastamento = fonteAfastamentos.busca(campos:"inicioAfastamento",criterio: filtroAfastamentos, primeiro:true);
  
  imprimir dadoAfastamento
  
  if (dadoAfastamento) {
    afastamento.houveAfastamento += '1';
    afastamento.inicioAfastamento += dadoAfastamento.inicioAfastamento
  }  
  return afastamento;	
}

def converteData(dataString) {
  diaMesAno = dataString.toString().split('/')
  return Datas.data(diaMesAno[2].toInteger(), diaMesAno[1].toInteger(), , diaMesAno[0].toInteger());
}

def montarEndereco(pEndereco) {
  endereco = "";
  
  if (pEndereco.logradouro.tipoLogradouro.descricao) {
    endereco += pEndereco.logradouro.tipoLogradouro.descricao + ' ';
  }
  
  if (pEndereco.logradouro.descricao) {
    endereco += pEndereco.logradouro.descricao;
  }
  
  if (pEndereco.numero) {
    endereco += ',  N° ' + pEndereco.numero;
  }  
  
  return endereco;
}

def getOcorrencia(ocorrencia) {
  switch(ocorrencia) {
    case 'ACIDENTE_TIPICO': 
    return '1'; 
    case 'ACIDENTE_TRAJETO': 
    return '3'; 
    case 'DOENCA_PROFISSIONAL': 
    return '2'; 
    default:
      return '';
  }
}

def getBoolean(valor) {
  if (valor) {
    return '1';
  }
  
  return '2';  
}

def getAtestado(id) {
  atestado = null;

  filtroAtestados = "id = " + id;
  
  atestado = fonteAtestados.busca(criterio: filtroAtestados, primeiro: true);
   imprimir atestado;
  return atestado;
}

def getTestemunhas(testemunhas) {
  limite = 0;
  dadosTestemunhas = [];
  
  dadosTestemunhas << [nome: '', endereco: '', bairro: '', cep: '', cidade: '', uf: '', telefone: ''];
  dadosTestemunhas << [nome: '', endereco: '', bairro: '', cep: '', cidade: '', uf: '', telefone: ''];
  
  for(itemTestemunha in testemunhas) {
    if (limite == 2) {
      return dadosTestemunhas; 
    }
    
    dadosTestemunhas[limite] << [nome: itemTestemunha.nome,
                                 endereco: montarEndereco(itemTestemunha.endereco),
                                 bairro: itemTestemunha.endereco.bairro.nome,
                                 cep: itemTestemunha.endereco.cep,
                                 cidade: itemTestemunha.endereco.logradouro.municipio.nome,
                                 uf: itemTestemunha.endereco.logradouro.municipio.estado.uf,
                                 telefone: itemTestemunha.telefone];
    limite++
      }
  
  return dadosTestemunhas; 
}

def getLocalAcidente(localAcidente) {
  switch(localAcidente) {
    case 'ESTABELECIMENTO_EMPREGADOR': 
    return 'Estabelecimento do empregador'; 
    case 'ESTABELECIMENTO_TERCEIROS': 
    return 'Estabelecimento de terceiros'; 
    case 'VIA_PUBLICA': 
    return 'Via pública'; 
    case 'AREA_RURAL': 
    return 'Área Rural'; 
    case 'EMBARCACAO': 
    return 'Embarcação'; 
    default:
      return 'Outros';
  }    
}

def getAtendimentoMedico(id) {  
  filtroAtendimentoMedico = "id = " + id;
  dadosAtendimentosMedicos = fonteAtendimentosMedicos.busca(criterio: filtroAtendimentoMedico, primeiro: true)
  
  return dadosAtendimentosMedicos;
}

def getAcidenteDeTrabalho(id) {
  filtroAcidenteTrabalho = "id = " + id;
  dadosAcidenteTrabalho = fonteAcidenteTrabalho.busca(campos: "testemunhas(nome, telefone, endereco(bairro(municipio(nome, estado(uf)), nome), cep, logradouro(descricao, tipoLogradouro(descricao)), numero)), ocorrencia, boletimOcorrencia, descricaoAcidentado, agenteCausador(resumo), horasTrabalhadasAntesAcidente, dtOcorrencia, hrOcorrencia, tipoLocalAcidente, endereco(bairro(municipio(nome, estado(uf)))), especificacaoLocal", criterio: filtroAcidenteTrabalho, primeiro: true)
  
  return dadosAcidenteTrabalho;
}

def getFiliacaoPrevidenciaSocial(idVinculo) {
  filtroVinculoEmpregaticio = "id = " + idVinculo;
  dadosVinculoEmpregaticio = fonteVinculoEmpregaticio.busca(criterio: filtroVinculoEmpregaticio, campos: "categoriaTrabalhador(grupoTrabalhador)", primeiro: true)
  
  switch(dadosVinculoEmpregaticio.categoriaTrabalhador.grupoTrabalhador) {
    case 'FUNCIONARIO': 
    return '1'; 
    case 'AVULSO': 
    return '2'	
    case 'BOLSISTA': 
    return '8'	
    default:
      return '';
  }  
}

def getNaturezaDaAtividade(natureza) {
  if (natureza == 'RURAL') {
    return '2';
  }
  
  return '1';
}

def getEstadoCivil(estadoCivil) {
  switch(estadoCivil) {
    case 'SOLTEIRO': 
    return '1'; 
    case 'CASADO': 
    return '2'	
    case 'VIUVO': 
    return '3'	
    case 'SEPARADO_JUDICIALMENTE': 
    return '4'	
    default:
      return '5';
  }
}

def getNomeDaMae(filiacao) {
  nome = '';
  filiacao.any { it ->
    if (it.find{it.key == "tipoFiliacao" }?.value == 'MAE') {
      nome = it.find{ it.key == "nome" }?.value;
      return true;
    }
  }
  
  return nome;
}  

def getPessoaFisica(isPessoa) {
  filtroPessoaFisica = "id = " + isPessoa
  dadosPessoaFisica = fontePessoaFisica.busca(campos: "nome, dataNascimento, numeroRgIdentidade, dataEmissaoRg, orgaoEmissorRg, ufRg, dataEmissaoCarteiraTrabalho, numeroPisPasep, estadoCivil",criterio: filtroPessoaFisica, primeiro:true);
  return dadosPessoaFisica;
}

def getSexo(sexo) {
  switch(sexo) {
    case 'MASCULINO': 
    return '1'; 
    case 'FEMININO': 
    return '2'	
    default:
      return '';
  }
}

def getDadosMatricula(id) {
  filtroMatriculas = "id = " + id;
  dadosMatriculas = fonteMatriculas.busca(campos: "pessoa(id, filiacao(id, nome, tipoFiliacao), sexo, endereco(logradouro(tipoLogradouro(id, descricao), id, descricao), bairro(municipio(id, nome, uf), id, nome), id, cep, numero, complemento), ctps, ufEmissaoCtps, serieCtps, telefone(numero)), id, codigoMatricula(numero), funcionario(naturezaAtividade), aposentado(motivoAposentadoria(id, descricao), camposAdicionais(padrao(teste)), dataCessacaoAposentadoria, tipoAcao)",criterio: filtroMatriculas, primeiro:true)
  return dadosMatriculas;
}


def getDadosMatriculaHistorico(id, data) {  
  def filtroHistoricoMatricula = "(id = ${id} or origem.id = ${id}) and inicioVigencia <= '${data.formatar("yyyy-MM-dd") + "T23:59:59"}'"
  def ultimoHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(campos: "rendimentoMensal, funcionario(vinculoEmpregaticio(id), cargo(descricao, cbo(codigoClassificacao)))",criterio: filtroHistoricoMatricula, ordenacao: "inicioVigencia desc", primeiro: true)
  
  return ultimoHistoricoMatricula;
}


def getDescricaoTipoCat(tipo) {
  switch(tipo) {
    case 'INICIAL': 
    return '1'; 
    case 'REABERTURA': 
    return '2'	
    case 'OBITO': 
    return '3'	
    default:
      return '';
  }
}

def getCidPrincipal(atestadoPrincipal){
  return atestadoPrincipal?.cidPrincipal?.codigo?:'Não há cid principal'; 
}


def getDataEmissaoCTPS(pessoaFisica){ 
  dataEmissao = Datas.formatar(pessoaFisica?.dataEmissaoCarteiraTrabalho, 'dd/MM/yyyy');
  return (dataEmissao != '01/01/1800')? dataEmissao.toString(): '';
}

retornar fonte;