// Fontes de Dados
fonte = Dados.'folha-integracao'.v1


imprimir "Inicializando variáveis..."
//URL_POST = "https://contabilidade-fontes-dados.test.bethacloud.com.br/contabilidade/fontes-adicionais/configuracoes/funcionarioFolhaSiope2021/dados" //Ambiente de testes
//URL_POST = "https://contabilidade-fontes-dados-release.test.bethacloud.com.br/contabilidade/fontes-adicionais/configuracoes/funcionarioFolhaSiope2021/dados" //Ambiente de testes release
URL_POST = "https://ctb-fontes-dados.betha.cloud/contabilidade/fontes-adicionais/configuracoes/funcionarioFolhaSiope2021/dados" //Ambiente de produção
AUTHORIZATION = ""

def entidadeContabil = parametros.entidadeContabil.selecionado
competencia = parametros.competencia.valor
localExercicioCodigo = parametros.codigo_do_local_de_exerci.valor
localExercicioDescricao = parametros.descricao_do_local_de_exe.valor
tipoDeCategoria = parametros.tipo_categoria.valor
categoriaProfissional = parametros.categoria_profissional.valor
situacaoProfissional = parametros.situacao_profissional.valor
segmento_atuacao = parametros.segmento_atuacao.valor
prof_hab_medio_superior = parametros.prof_hab_medio_superior.valor
trab_educ_pedagogia = parametros.trab_educ_pedagogia.valor
trab_educ_tecnico_super = parametros.trab_educ_tecnico_super.valor
profis_notorio_saber = parametros.profis_notorio_saber.valor
profis_compl_pedagogica = parametros.profis_compl_pedagogica.valor
prest_serv_psicologia = parametros.prest_serv_psicologia.valor
prest_serv_social = parametros.prest_serv_social.valor


// Parâmetro Seleção de Organogramas
listaOrganogramasParametro = parametros.selecaoOrganograma.selecionados

// Parâmetro Seleção Avançada
selecaoAvancada = ''
if (parametros.selecaoAvancadaMatriculas.selecionado != null) {
  selecaoAvancada = parametros.selecaoAvancadaMatriculas.selecionado
}

imprimir "Criando arquivos de envio..."
parametrosJson = Arquivo.novo('parametros.json')
def ano = competencia.formatar('yyyy').toInteger()
def mes = competencia.formatar('MM').toInteger()
def paramatrosJsonEnvio = ("{\"exercicio\": " + ano + " , \"mes\": " + mes + " }").toString()
parametrosJson.escrever(paramatrosJsonEnvio)

def cabecalho = 'nomeEntidadeOrigem,cnpjEntidadeOrigem,exercicioReferencia,mesReferencia,matricula,nome,cpf,codigoLocalExercicio,descricaoLocalExercicio,tipoCategoria,descricaoTipoCategoria,codigoCategoriaProfissional,descricaoCategoriaProfissional,codigoSituacaoProfissional,descricaoSituacaoProfissional,cargaHorariaSemanal,valor,codigoSegmentoAtuacao,descricaoSegmentoAtuacao,professorNivelMedioSuperior,trabalhadorEducacaoDiplomaPedagogia,trabalhadorEducacaoDiplomaCursoTecnico,profissionalNotorioSaberEnsino,graduadoComplementacaoPedagogica,prestacaoServicoPsicologia,prestacaoServicoServicoSocial'
dadosCsv = Arquivo.novo('dados.csv')
dadosCsv.escrever(cabecalho)
dadosCsv.novaLinha()

dadosInconsistente = Arquivo.novo('inconsistenciaSIOPE.txt', 'txt')
dadosInconsistente.escrever("Os dados a baixo são das matrículas que possuem alguma inconsistência")
dadosInconsistente.novaLinha()

dadosAviso = Arquivo.novo('avisoSIOPE.txt', 'txt')
dadosAviso.escrever("Para as matrículas abaixo, como não foi informada a qualificação profissional, será gerado a qualificação profissional como \"Outros\".")
dadosAviso.novaLinha()
dadosAviso.escrever("Matrículas: ")

def removerCaracteresEspeciais = { texto ->
  return texto.expressao(~/[à|á|ã|â]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[É|É]/).substituirPor("")
  .expressao(~/[í]/).substituirPor("i")
  .expressao(~/[Í]/).substituirPor("I")
  .expressao(~/[õ|ó|ô]/).substituirPor("o")
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/["]/).substituirPor("")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[”]/).substituirPor("")
  .expressao(~/[,|~\\~\|~\/~\|-|–|_|*|.|!|'|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("")
}

// Consulta de Dados nas Fontes
imprimir "Iniciando a Busca na Fonte de Configuração da Itegração Contábil..."
def listaOrganograma = []
def nomeEntidadeOrigem = ''
def cnpjEntidadeOrigem = ''
filtroIntegracaoContabil = "id = '${entidadeContabil}'"
fonte.configuracaoIntegracaoContabil.buscarTodos(campos: "id, nomeEntidade, cnpjEntidade, exercicio, organogramasId", criterio: filtroIntegracaoContabil).each() { item ->
  imprimir "item.token: " + item.token
  AUTHORIZATION = "Bearer " + item.token
  nomeEntidadeOrigem = item.nomeEntidade
  cnpjEntidadeOrigem = item.cnpjEntidade
  organogramasIntegracao = item.organogramasId
  if (listaOrganogramasParametro.size() > 0) {
    listaOrganogramasParametro.each() { itemListaOrganogramasParametro ->
      if (organogramasIntegracao.contains(itemListaOrganogramasParametro.valor.toLong())) {
        listaOrganograma << itemListaOrganogramasParametro.valor
      }
    }
  }
}
imprimir "... Finalizado a busca dos dados. Resultado - Nome da entidade : ${nomeEntidadeOrigem},  CNPJ da entidade : ${cnpjEntidadeOrigem}"

def primeiroDia = primeiroDiaCompetenciaFormatoAnoMesDia(competencia).formatar('yyyy-MM-dd')
def ultimoDia = ultimoDiaCompetenciaFormatoAnoMesDia(competencia).formatar('yyyy-MM-dd')
def filtroFolha = "operacao != 'REMOVER' and (competencia >= " + primeiroDia + " and  competencia <= " + ultimoDia + ")"
imprimir "filtroFolha : " + filtroFolha

def exist = false
contadorFuncionario = 0
contadorIncosistencia = 0
contadorAviso = 0
fonte.folha.buscarTodos(criterio: filtroFolha, ordenacao: "matriculaId, competencia desc").each { item ->
  matriculaId = item.matriculaId
  
  imprimir "Iniciando busca de dados do funcinário ${matriculaId} com base nos organogramas cadastrado na Configuração da Integração Contábil"
  campos = "idOrigem, organogramaId, pessoaId, matricula, matriculaId, camposAdicionais(betha_siope_padrao(prof_hab_medio_superior, trab_educ_pedagogia, trab_educ_tecnico_super, profis_notorio_saber, profis_compl_pedagogica, prest_serv_psicologia, prest_serv_social),padrao(situacao_profissional, local_exercicio, categoria_profissional, tipo_categoria)), rendimentoMensal, horasSemana"
  filtroFuncionario = Criterio.onde(Criterio.grupo(Criterio.onde("id").igual(matriculaId).ou("idOrigem").igual(matriculaId)))
  if (listaOrganograma.size() > 0) {
    filtroFuncionario = filtroFuncionario.e("organogramaId").contidoEm(listaOrganograma, [delimitador: ''])
  }
  
  fonte.funcionario.buscarTodos(campos: campos, criterio: filtroFuncionario, parametros:["selecaoAvancada": selecaoAvancada]).each() { itemFuncionario ->    
    contadorFuncionario++;
    def matriculaId = itemFuncionario.idOrigem
    def pessoa = itemFuncionario.pessoaId
    def filtroPessoa = "id = " + pessoa
    def numeroMatricula = itemFuncionario.numero != 0 ? itemFuncionario.numero.toString() : ''
    def numeroContrato = itemFuncionario.contrato != 0 ? itemFuncionario.contrato.toString() : ''
    nome = ''
    cpf = ''
    dadosPessoa = fonte.pessoa.buscarTodos(criterio: filtroPessoa, campos: "nome, cpf").each() { itemPessoa ->
      nome = itemPessoa.nome
      cpf = itemPessoa.cpf.toString()
    }
    professorNivelMedioSuperior 	  	  	= false
    trabalhadorEducacaoDiplomaPedagogia 	= false
    trabalhadorEducacaoDiplomaCursoTecnico	= false
    profissionalNotorioSaberEnsino	 	  	= false
    graduadoComplementacaoPedagogica 	  	= false
    prestacaoServicoPsicologia 	  	  		= false
    prestacaoServicoServicoSocial			= false
    
    imprimir "=============== Atribuindo valores aos campos para a matricula ${itemFuncionario.numero} - ${itemFuncionario.contrato} ==============="
    def campo = [
      codigoLocalExercicio            			: itemFuncionario.camposAdicionais.padrao[localExercicioCodigo].descricao ?: null,
      descricaoCategoriaProfissional  			: itemFuncionario.camposAdicionais.padrao[categoriaProfissional].descricao ? removerCaracteresEspeciais(itemFuncionario.camposAdicionais.padrao[categoriaProfissional].descricao) : null,
      exercicioReferencia			  			: competencia.formatar('yyyy').toInteger(),
      valor                           			: itemFuncionario.rendimentoMensal == BigDecimal.ZERO ? null : itemFuncionario.rendimentoMensal,
      cnpjEntidadeOrigem              			: cnpjEntidadeOrigem.toString() ?: null,
      nome                            			: nome ?: null,
      nomeEntidadeOrigem              			: nomeEntidadeOrigem ?: null,
      descricaoSituacaoProfissional   			: itemFuncionario.camposAdicionais.padrao[situacaoProfissional].descricao ?: null,
      tipoCategoria	                  			: itemFuncionario.camposAdicionais.padrao[tipoDeCategoria].valor ?: null,
      cargaHorariaSemanal             			: itemFuncionario.horasSemana == 0 ? null : itemFuncionario.horasSemana,
      mesReferencia                   			: competencia.formatar('MM').toInteger(),
      matricula                       			: numeroMatricula + numeroContrato,
      cpf                             			: cpf ?: null,
      descricaoTipoCategoria          			: itemFuncionario.camposAdicionais.padrao[tipoDeCategoria].descricao ?: null,
      codigoSituacaoProfissional      			: itemFuncionario.camposAdicionais.padrao[situacaoProfissional].valor ?: null,
      codigoCategoriaProfissional     			: itemFuncionario.camposAdicionais.padrao[categoriaProfissional].valor ?: null,
      descricaoLocalExercicio         			: itemFuncionario.camposAdicionais.padrao[localExercicioDescricao].descricao ?: null,
      codigoSegmentoAtuacao 		  			: itemFuncionario.camposAdicionais.padrao[segmento_atuacao].valor ? itemFuncionario.camposAdicionais.padrao[segmento_atuacao].valor.toInteger() : null,
      descricaoSegmentoAtuacao 	  	  			: itemFuncionario.camposAdicionais.padrao[segmento_atuacao].descricao ?: null,
      professorNivelMedioSuperior 	  	  		: itemFuncionario.camposAdicionais.betha_siope_padrao[prof_hab_medio_superior].valor == "S" ? true : false,
      trabalhadorEducacaoDiplomaPedagogia 	  	: itemFuncionario.camposAdicionais.betha_siope_padrao[trab_educ_pedagogia].valor == "S" ? true : false,
      trabalhadorEducacaoDiplomaCursoTecnico	: itemFuncionario.camposAdicionais.betha_siope_padrao[trab_educ_tecnico_super].valor == "S" ? true : false,
      profissionalNotorioSaberEnsino	 	  	: itemFuncionario.camposAdicionais.betha_siope_padrao[profis_notorio_saber].valor == "S" ? true : false,
      graduadoComplementacaoPedagogica 	  	  	: itemFuncionario.camposAdicionais.betha_siope_padrao[profis_compl_pedagogica].valor == "S" ? true : false,
      prestacaoServicoPsicologia 	  	  		: itemFuncionario.camposAdicionais.betha_siope_padrao[prest_serv_psicologia].valor == "S" ? true : false,
      prestacaoServicoServicoSocial		 	  	: itemFuncionario.camposAdicionais.betha_siope_padrao[prest_serv_social].valor == "S" ? true : false
    ]
    imprimir "Finalizando a atribuição dos valores aos campos : " + campo
    
    codigoLocalExercicio 					= validarDados(itemFuncionario, campo.codigoLocalExercicio, "Campo adicional - Código do Local de Exercício")
    descricaoCategoriaProfissional 			= validarDados(itemFuncionario, campo.descricaoCategoriaProfissional, "Campo adicional - Descrição da Categoria Profissional")
    exercicioReferencia 					= validarDados(itemFuncionario, campo.exercicioReferencia, "Exercício de referência")
    valor 									= validarDados(itemFuncionario, campo.valor, "Salário Base")
    cnpjEntidadeOrigem 						= validarDados(itemFuncionario, campo.cnpjEntidadeOrigem, "CNPJ entidade origem")
    nome 									= validarDados(itemFuncionario, campo.nome, "Nome")
    nomeEntidadeOrigem 						= validarDados(itemFuncionario, campo.nomeEntidadeOrigem, "Nome entidade origem")
    descricaoSituacaoProfissional 			= validarDados(itemFuncionario, campo.descricaoSituacaoProfissional, "Campo adicional - Descrição da Situação Profissional")
    tipoCategoria 							= validarDados(itemFuncionario, campo.tipoCategoria, "Campo adicional - Tipo Categoria")
    cargaHorariaSemanal 					= validarDados(itemFuncionario, campo.cargaHorariaSemanal, "Carga Horária Semanal")
    mesReferencia 							= validarDados(itemFuncionario, campo.mesReferencia, "Mês de referência")
    matricula 								= validarDados(itemFuncionario, campo.matricula.toString(), "Contrato da matrícula")
    cpf 									= validarDados(itemFuncionario, campo.cpf, "CPF")
    descricaoTipoCategoria 					= validarDados(itemFuncionario, campo.descricaoTipoCategoria, "Campo adicional - Descrição do tipo categoria")
    codigoSituacaoProfissional 				= validarDados(itemFuncionario, campo.codigoSituacaoProfissional, "Campo adicional - Código da Situação Profissional")
    codigoCategoriaProfissional 			= validarDados(itemFuncionario, campo.codigoCategoriaProfissional, "Campo adicional - Código da Categoria Profissional")
    descricaoLocalExercicio 				= validarDados(itemFuncionario, campo.descricaoLocalExercicio, "Campo adicional - Descrição do Local de Exercício")
    codigoSegmentoAtuacao 					= validarDados(itemFuncionario, campo.codigoSegmentoAtuacao, "Campo Adicional - Código Segmento de Atuação")
    descricaoSegmentoAtuacao 				= validarDados(itemFuncionario, campo.descricaoSegmentoAtuacao, "Campo Adicional - Descrição Segmento de Atuação")
    professorNivelMedioSuperior 			= validarDados(itemFuncionario, campo.professorNivelMedioSuperior, "Campo Adicional - Professores médio/superior")
    trabalhadorEducacaoDiplomaPedagogia 	= validarDados(itemFuncionario, campo.trabalhadorEducacaoDiplomaPedagogia, "Campo Adicional - Trabalhadores pedagogia")
    trabalhadorEducacaoDiplomaCursoTecnico 	= validarDados(itemFuncionario, campo.trabalhadorEducacaoDiplomaCursoTecnico, "Campo Adicional - Trabalhadores técnico/superior")
    profissionalNotorioSaberEnsino 			= validarDados(itemFuncionario, campo.profissionalNotorioSaberEnsino, "Campo Adicional - Profissionais notório saber")
    graduadoComplementacaoPedagogica 		= validarDados(itemFuncionario, campo.graduadoComplementacaoPedagogica, "Campo Adicional - Profissional compl. pedagógica")
    prestacaoServicoPsicologia 				= validarDados(itemFuncionario, campo.prestacaoServicoPsicologia, "Campo Adicional - Prestação serviços/psicologia")
    prestacaoServicoServicoSocial 			= validarDados(itemFuncionario, campo.prestacaoServicoServicoSocial, "Campo Adicional - Prestação de serviço social")
    
    avisosCategoria(itemFuncionario, campo.professorNivelMedioSuperior, campo.trabalhadorEducacaoDiplomaPedagogia, 
                   campo.trabalhadorEducacaoDiplomaCursoTecnico, campo.profissionalNotorioSaberEnsino, campo.graduadoComplementacaoPedagogica,
                   campo.prestacaoServicoPsicologia, campo.prestacaoServicoServicoSocial)
    
    if(codigoLocalExercicio && descricaoCategoriaProfissional && exercicioReferencia && valor && cnpjEntidadeOrigem && nome && nomeEntidadeOrigem && descricaoSituacaoProfissional &&
       tipoCategoria && cargaHorariaSemanal && mesReferencia && matricula && cpf && descricaoTipoCategoria && codigoSituacaoProfissional && codigoCategoriaProfissional && 
       descricaoLocalExercicio && codigoSegmentoAtuacao && descricaoSegmentoAtuacao){
      
      imprimir "Adicionado a matrícula ${matricula}: ${nome} no arquivo de envio"
      
      addDadosCSV(nomeEntidadeOrigem)
      addDadosCSV(cnpjEntidadeOrigem)
      addDadosCSV(exercicioReferencia)
      addDadosCSV(mesReferencia)
      addDadosCSV(matricula)
      addDadosCSV(nome)
      addDadosCSV(cpf)
      addDadosCSV(codigoLocalExercicio)
      addDadosCSV(descricaoLocalExercicio)
      addDadosCSV(tipoCategoria)
      addDadosCSV(descricaoTipoCategoria)
      addDadosCSV(codigoCategoriaProfissional)
      addDadosCSV(descricaoCategoriaProfissional)
      addDadosCSV(codigoSituacaoProfissional)
      addDadosCSV(descricaoSituacaoProfissional)
      addDadosCSV(cargaHorariaSemanal)
      addDadosCSV(valor)
      addDadosCSV(codigoSegmentoAtuacao)
      addDadosCSV(descricaoSegmentoAtuacao)
      addDadosCSV(professorNivelMedioSuperior)
      addDadosCSV(trabalhadorEducacaoDiplomaPedagogia)
      addDadosCSV(trabalhadorEducacaoDiplomaCursoTecnico)
      addDadosCSV(profissionalNotorioSaberEnsino)
      addDadosCSV(graduadoComplementacaoPedagogica)
      addDadosCSV(prestacaoServicoPsicologia)
      addDadosCSV(prestacaoServicoServicoSocial, false, true)
    }
  }
}

arquivo = []
enviarDados()

def primeiroDiaCompetenciaFormatoAnoMesDia(data) {
  return Datas.data(data.ano, data.mes, 1)
}

def ultimoDiaCompetenciaFormatoAnoMesDia(data) {
  return ((Datas.data(data.ano, data.mes, 1) + 1.meses) - 1.dias)
}

def addDadosCSV(campo, addVirgula = true, addNovaLinha = false) {
  if (addVirgula) {
    dadosCsv.escrever(campo.toString() + ",")
    return
  }
  dadosCsv.escrever(campo)
  if (addNovaLinha) {
    dadosCsv.novaLinha()
  }
}

def avisosCategoria(matricula, professorNivelMedioSuperior, trabalhadorEducacaoDiplomaPedagogia, 
                   trabalhadorEducacaoDiplomaCursoTecnico, profissionalNotorioSaberEnsino, graduadoComplementacaoPedagogica,
                   prestacaoServicoPsicologia, prestacaoServicoServicoSocial) {
  
  if (professorNivelMedioSuperior || trabalhadorEducacaoDiplomaPedagogia || trabalhadorEducacaoDiplomaCursoTecnico
     || profissionalNotorioSaberEnsino || graduadoComplementacaoPedagogica || prestacaoServicoPsicologia || prestacaoServicoServicoSocial) {
    return
  }
  
  def numeroMatricula = matricula.numero.toString()
  def contratoMatricula = matricula.contrato
  def numeroContrato = numeroMatricula + (contratoMatricula > 0 ? "/".concat(contratoMatricula.toString()) : '')
  def messagem = "${numeroContrato} : ${nome}"
  dadosAviso.escrever(messagem)
  
  if (contadorAviso > 0) {
    dadosAviso.escrever(", ")
  }
  contadorAviso++;
}

def validarDados(matricula, value, nomeCampo) {
  if (value != null && value != '') {
    return value
  }
  def numeroMatricula = matricula.numero.toString()
  def contratoMatricula = matricula.contrato
  def numeroContrato = numeroMatricula + (contratoMatricula > 0 ? "/".concat(contratoMatricula.toString()) : '')
  def messagem = "A matrícula ${numeroContrato} : ${nome} está com o(a) ${nomeCampo} nulo ou inválido!"
  dadosInconsistente.escrever(messagem)
  dadosInconsistente.novaLinha()
  contadorIncosistencia++;
  return false
}

def enviarDados() {
  imprimir "Iniciando processo de envio de dados do SIOPE na competência ${competencia.formatar('MM/yyyy')}"
  if (contadorIncosistencia > 0 || contadorFuncionario == 0) {
    imprimir "Não existe dados de matrículas para enviar ou existem inconsistências em alguma matrícula."
    arquivo = dadosInconsistente
    if(arquivo){
      Resultado.arquivo(arquivo)
    }    
    return
  }
  
  if (contadorAviso > 0) {
    imprimir "Gerado arquivo de avisos."
    arquivo = dadosAviso
    if(arquivo){
      Resultado.arquivo(arquivo)
    }    
    return
  }
  
  def param = [
    authorization: AUTHORIZATION,
    arquivo      : dadosCsv,
    json         : parametrosJson,
    url          : URL_POST
  ]
  servico = Http.servico(param.url).cabecalho('Authorization', param.authorization)
  formulario = servico.criarFormularioMultipart().parametro("dados", param.arquivo, Http.TEXTO).parametro("parametros", param.json, Http.JSON)
  resposta = formulario.POST() 
  if (resposta.sucesso()) {
    imprimir "Arquivo do SIOPE enviado com sucesso"
  } else {
    if (resposta.codigo() == 401) {
      if (resposta.conteudo().contains('expirado')) {
      	suspender "Token expirado"  
      }
      suspender "Token inválido"
    }
    if (resposta.codigo() == 422) {
      teste = resposta.json();
      suspender teste.detail.message
    }
    imprimir "Arquivo do SIOPE não foi enviado com sucesso, pois não foi possível importar os dados no sistema Contábil"
  }
}

messagemFinal = contadorIncosistencia > 0 ? " com inconsistência." : "."
messagemFinal += contadorAviso > 0 ? " porém com avisos." : ""
imprimir "Finalizado o SCRIPT de envio de dados ao SIOPE${messagemFinal}"

arquivo = dadosCsv
Resultado.arquivo(arquivo)