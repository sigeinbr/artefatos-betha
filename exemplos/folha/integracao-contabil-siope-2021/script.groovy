// Fontes de Dados
fonteDados = [
  folha  : Dados.folha.v2.remuneracoes,
  matricula: Dados.pessoal.v2.matriculas,
  integracao: Dados.'folha-integracao'.v1
]

imprimir "Inicializando variáveis..."
//URL_POST = "https://ctb-fontes-dados.test.betha.cloud/contabilidade/fontes-adicionais/configuracoes/funcionarioFolhaSiope2021/dados" //Ambiente de testes
URL_POST = "https://ctb-fontes-dados.betha.cloud/contabilidade/fontes-adicionais/configuracoes/funcionarioFolhaSiope2021/dados" //Ambiente de produção
AUTHORIZATION = ""

def entidadeContabil = parametros.entidadeContabil.selecionado
competencia = parametros.competencia.valor
localExercicioCodigo = parametros.codigo_do_local_de_exerci.valor
localExercicioDescricao = parametros.descricao_do_local_de_exe.valor
tipoDeCategoria = parametros.tipos_de_categoria.valor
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
if (parametros.selecaoAvancadaMatriculas.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancadaMatriculas.selecionados).substituir("[", "").substituir("]", "")
  selecaoAvancada = "id in ($selecaoId)"
}


imprimir "Criando arquivos de parâmetros..."
parametrosJson = Arquivo.novo('parametros.json')
def ano = competencia.formatar('yyyy').toInteger()
def mes = competencia.formatar('MM').toInteger()
def paramatrosJsonEnvio = ("{\"exercicio\": " + ano + " , \"mes\": " + mes + " }").toString()
parametrosJson.escrever(paramatrosJsonEnvio)

imprimir "Criando arquivos de dados..."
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

// Consulta de Dados nas Fontes
imprimir "Iniciando a Busca na Fonte de Configuração da Itegração Contábil..."
def listaOrganograma = []
def nomeEntidadeOrigem = ''
def cnpjEntidadeOrigem = ''
filtroIntegracaoContabil = "id = '${entidadeContabil}'"
fonteDados.integracao.configuracaoIntegracaoContabil.buscarTodos(campos: "id, nomeEntidade, cnpjEntidade, exercicio, organogramasId", criterio: filtroIntegracaoContabil).each() { item ->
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

exist = false
contadorFuncionario = 0
contadorIncosistencia = 0
contadorAviso = 0
def competenciaFiltro = competencia.formatar('yyyy-MM')
def filtroRemuneracoes = "competencia = '${competenciaFiltro}'"
imprimir "filtroRemuneracoes : " + filtroRemuneracoes

dadosRemuneracoes = fonteDados.folha.busca(campos: "matricula(codigoMatricula(numero), id)", criterio: filtroRemuneracoes, ordenacao: "matricula.id asc, competencia desc", parametros: ["selecaoAvancada": selecaoAvancada])
dadosRemuneracoes.each { item ->
  imprimir "Iniciando busca de dados do funcinário ${item.matricula.codigoMatricula.numero} com base nos organogramas cadastrado na Configuração da Integração Contábil"
  def filtroMatriculas = Criterio.onde("id").igual(item.matricula.id).e("tipo").igual("FUNCIONARIO")
  if (listaOrganograma.size() > 0) {
    filtroMatriculas = filtroMatriculas.e("organograma.id").contidoEm(listaOrganograma, [delimitador: ''])
  }
  camposMatriculas = "isConselheiroTutelar, pessoa(nome, cpf), codigoMatricula(numero, contrato), funcionario(quantidadeHorasSemana, camposAdicionais(betha_siope_padrao(profis_compl_pedagogica, trab_educ_tecnico_super, prest_serv_social, prest_serv_psicologia, trab_educ_pedagogia, prof_hab_medio_superior, profis_notorio_saber), padrao(categoria_profissional, codigo_do_local_do_exerci, situacao_profissional, segmento_atuacao, descricao_do_local_de_exe, tipo_categoria, local_exercicio))), rendimentoMensal"
  dadosMatriculas = fonteDados.matricula.busca(campos: camposMatriculas, criterio: filtroMatriculas).findAll{ !it.isConselheiroTutelar }
  dadosMatriculas.each() { itemFuncionario ->
    contadorFuncionario++;
    def professorNivelMedioSuperior 	  	  	= false
    def trabalhadorEducacaoDiplomaPedagogia 	= false
    def trabalhadorEducacaoDiplomaCursoTecnico	= false
    def profissionalNotorioSaberEnsino	 	  	= false
    def graduadoComplementacaoPedagogica 	  	= false
    def prestacaoServicoPsicologia 	  	  		= false
    def prestacaoServicoServicoSocial			= false
    def nome 									= itemFuncionario?.pessoa?.nome != null ? itemFuncionario.pessoa.nome : ''
    def cpf 									= itemFuncionario?.pessoa?.cpf != null ? itemFuncionario.pessoa.cpf.toString() : ''
    def numeroMatricula 						= itemFuncionario.codigoMatricula.numero != 0 ? itemFuncionario.codigoMatricula.numero.toString() : ''
    def numeroContrato 							= itemFuncionario.codigoMatricula.contrato != 0 ? itemFuncionario.codigoMatricula.contrato.toString() : ''    
    
    imprimir "=============== Atribuindo valores aos campos para a matricula ${numeroMatricula} - ${numeroContrato} ==============="
    def campo = [
      nomeEntidadeOrigem              			: nomeEntidadeOrigem ?: null,
      cnpjEntidadeOrigem              			: cnpjEntidadeOrigem.toString() ?: null,
      exercicioReferencia			  			: competencia.formatar('yyyy').toInteger(),
      mesReferencia                   			: competencia.formatar('MM').toInteger(),
      matricula                       			: numeroMatricula + numeroContrato,
      nome                            			: nome ?: null,
      cpf                             			: cpf ?: null,
      codigoLocalExercicio            			: itemFuncionario.funcionario.camposAdicionais.padrao[localExercicioCodigo].descricao ?: null,
      descricaoLocalExercicio         			: itemFuncionario.funcionario.camposAdicionais.padrao[localExercicioDescricao].descricao ?: null,
      tipoCategoria	                  			: itemFuncionario.funcionario.camposAdicionais.padrao[tipoDeCategoria].valor ?: null,
      descricaoTipoCategoria          			: itemFuncionario.funcionario.camposAdicionais.padrao[tipoDeCategoria].descricao ?: null,
      codigoCategoriaProfissional     			: itemFuncionario.funcionario.camposAdicionais.padrao[categoriaProfissional].valor ?: null,
      descricaoCategoriaProfissional  			: itemFuncionario.funcionario.camposAdicionais.padrao[categoriaProfissional].descricao ? removerCaracteresEspeciais(itemFuncionario.funcionario.camposAdicionais.padrao[categoriaProfissional].descricao) : null,
      codigoSituacaoProfissional      			: itemFuncionario.funcionario.camposAdicionais.padrao[situacaoProfissional].valor ?: null,
      descricaoSituacaoProfissional   			: itemFuncionario.funcionario.camposAdicionais.padrao[situacaoProfissional].descricao ?: null,
      cargaHorariaSemanal             			: itemFuncionario.funcionario.quantidadeHorasSemana == 0 ? null : itemFuncionario.funcionario.quantidadeHorasSemana,
      valor                           			: itemFuncionario.rendimentoMensal == BigDecimal.ZERO ? null : itemFuncionario.rendimentoMensal,
      codigoSegmentoAtuacao 		  			: itemFuncionario.funcionario.camposAdicionais.padrao[segmento_atuacao].valor ? itemFuncionario.funcionario.camposAdicionais.padrao[segmento_atuacao].valor.toInteger() : null,
      descricaoSegmentoAtuacao 	  	  			: itemFuncionario.funcionario.camposAdicionais.padrao[segmento_atuacao].descricao ?: null,
      professorNivelMedioSuperior 	  	  		: itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[prof_hab_medio_superior].valor == "S" ? true : false,
      trabalhadorEducacaoDiplomaPedagogia 	  	: itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[trab_educ_pedagogia].valor == "S" ? true : false,
      trabalhadorEducacaoDiplomaCursoTecnico	: itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[trab_educ_tecnico_super].valor == "S" ? true : false,
      profissionalNotorioSaberEnsino	 	  	: itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[profis_notorio_saber].valor == "S" ? true : false,
      graduadoComplementacaoPedagogica 	  	  	: itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[profis_compl_pedagogica].valor == "S" ? true : false,
      prestacaoServicoPsicologia 	  	  		: itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[prest_serv_psicologia].valor == "S" ? true : false,
      prestacaoServicoServicoSocial		 	  	: itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[prest_serv_social].valor == "S" ? true : false
    ]
    
    imprimir "Validando os dados atribuidos aos campos : " + campo
    nomeEntidadeOrigem 						= validarDados(itemFuncionario, campo.nomeEntidadeOrigem, "Nome entidade origem")
    cnpjEntidadeOrigem 						= validarDados(itemFuncionario, campo.cnpjEntidadeOrigem, "CNPJ entidade origem")
    exercicioReferencia 					= validarDados(itemFuncionario, campo.exercicioReferencia, "Exercício de referência")
    mesReferencia 							= validarDados(itemFuncionario, campo.mesReferencia, "Mês de referência")
    matricula 								= validarDados(itemFuncionario, campo.matricula.toString(), "Contrato da matrícula")
    nome 									= validarDados(itemFuncionario, campo.nome, "Nome")
    cpf 									= validarDados(itemFuncionario, campo.cpf, "CPF")
    codigoLocalExercicio 					= validarDados(itemFuncionario, campo.codigoLocalExercicio, "Campo adicional - Código do Local de Exercício")
    descricaoLocalExercicio 				= validarDados(itemFuncionario, campo.descricaoLocalExercicio, "Campo adicional - Descrição do Local de Exercício")
    tipoCategoria 							= validarDados(itemFuncionario, campo.tipoCategoria, "Campo adicional - Tipo Categoria")
    descricaoTipoCategoria 					= validarDados(itemFuncionario, campo.descricaoTipoCategoria, "Campo adicional - Descrição do tipo categoria")
    codigoCategoriaProfissional 			= validarDados(itemFuncionario, campo.codigoCategoriaProfissional, "Campo adicional - Código da Categoria Profissional")
    descricaoCategoriaProfissional 			= validarDados(itemFuncionario, campo.descricaoCategoriaProfissional, "Campo adicional - Descrição da Categoria Profissional")
    codigoSituacaoProfissional 				= validarDados(itemFuncionario, campo.codigoSituacaoProfissional, "Campo adicional - Código da Situação Profissional")
    descricaoSituacaoProfissional 			= validarDados(itemFuncionario, campo.descricaoSituacaoProfissional, "Campo adicional - Descrição da Situação Profissional")
    cargaHorariaSemanal 					= validarDados(itemFuncionario, campo.cargaHorariaSemanal, "Carga Horária Semanal")
    valor 									= validarDados(itemFuncionario, campo.valor, "Salário Base")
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
    
    if (nomeEntidadeOrigem && cnpjEntidadeOrigem && exercicioReferencia && mesReferencia && matricula && nome && cpf && codigoLocalExercicio && descricaoLocalExercicio && 
        tipoCategoria && descricaoTipoCategoria && codigoCategoriaProfissional && descricaoCategoriaProfissional && codigoSituacaoProfissional && descricaoSituacaoProfissional && 
        cargaHorariaSemanal && valor && codigoSegmentoAtuacao && descricaoSegmentoAtuacao) {
      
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
messagemFinal = contadorIncosistencia > 0 ? " com inconsistência." : "."
messagemFinal += contadorAviso > 0 ? " porém com avisos." : ""
imprimir "Finalizado o SCRIPT de envio de dados ao SIOPE${messagemFinal}"

arquivo = dadosCsv
Resultado.arquivo(arquivo)


// FUNÇÕES UTILIZADAS NO SCRIPT
def removerCaracteresEspeciais(texto) {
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
  
  def numeroMatricula = matricula.codigoMatricula.numero.toString()
  def contratoMatricula = matricula.codigoMatricula.contrato
  def nome = matricula.pessoa.nome
  def numeroContrato = numeroMatricula + (contratoMatricula > 0 ? "/".concat(contratoMatricula.toString()) : '')
  def messagem = "${numeroContrato} : ${nome}" 
  
  if (contadorAviso > 0) {
    dadosAviso.escrever(", ")
  }
  dadosAviso.escrever(messagem)
  contadorAviso++;
}

def validarDados(matricula, value, nomeCampo) {
  if (value != null && value != '') {
    return value
  }
  def numeroMatricula = matricula.codigoMatricula.numero.toString()
  def contratoMatricula = matricula.codigoMatricula.contrato
  def nome = matricula.pessoa.nome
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
    imprimir "Arquivo do SIOPE não foi enviado com sucesso, pois não foi possível importar os dados no sistema Contábil"
  }
}