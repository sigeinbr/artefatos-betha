UtilParam = importar('utilitario_parametro')

// Fontes de Dados
fonteDados = [
  folha  : Dados.folha.v2.remuneracoes,
  matricula: Dados.pessoal.v2.matriculas,
  matriculaHist: Dados.pessoal.v2.historicoMatricula,
  integracao: Dados.'folha-integracao'.v1,
  fonteParametrosGerais: Dados.folha.v2.parametrosGerais
]

imprimir "Inicializando variáveis..."
//URL_POST = "https://ctb-fontes-dados.test.betha.cloud/contabilidade/fontes-adicionais/configuracoes/funcionarioFolhaSiope2021/dados" //Ambiente de testes
URL_POST = "https://ctb-fontes-dados.betha.cloud/contabilidade/fontes-adicionais/configuracoes/funcionarioFolhaSiope2021/dados" //Ambiente de produção
AUTHORIZATION = ""
tokenIntegracao = ""

if("${parametros.gerar.selecionado}" != 'somenteArquivo'){
  tokenIntegracao = Variavel.TOKEN_SIOPE_CONTABIL
  if (tokenIntegracao == null || tokenIntegracao == "") {
    String link = "https://studio.ajuda.betha.cloud/extensoes/scripts/novidades/2024/dezembro/?utm_campaign=plataforma_novidades_da_versao_-_nopaper_-_1_botao&utm_medium=email&utm_source=RD+Station#novo-formato-de-seguran%C3%A7a-para-scripts-que-utilizam-as-apis-do-service-layer"
    Notificacao.nova("Precisa de orientações sobre como configurar uma chave de integração?").para(usuario.id).link(link, 'Acessar ajuda', 'Acessar ajuda', 'blank'  ).enviar()
    suspender "A chave de integração deve ser informada em variáveis de ambiente com o nome 'TOKEN_SIOPE_CONTABIL'. \n Para criar uma variável de ambiente acesse o Assistente (F4) e clique em Gerenciador de extensões."
  }
}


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

imprimir "competencia: " + competencia 

competenciaFormatada = UtilParam.retornaInicioFimMes(competencia.toString()+ "-01").fim

competenciaFimHistorico = competenciaFormatada.formatar("yyyy-MM-dd")
competenciaFimHistorico = competenciaFimHistorico.toString() + "T00:00:00.000"

imprimir "competenciaFimHistorico: " + competenciaFimHistorico

// Parâmetro Seleção de Organogramas
listaOrganogramasParametro = parametros.selecaoOrganograma.selecionados

// Parâmetro Seleção Avançada
selecaoAvancada = ''
if (parametros.selecaoAvancadaMatriculas.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancadaMatriculas.selecionados).substituir("[", "").substituir("]", "")
  selecaoAvancada = "id in ($selecaoId)"
}
imprimir selecaoAvancada

imprimir "Criando arquivos de parâmetros..."
parametrosJson = Arquivo.novo('parametros.json')
def ano = competencia.toString().split("-")[0].toInteger()
def mes = competencia.toString().split("-")[1].toInteger()
def paramatrosJsonEnvio = ("{\"exercicio\": " + ano + " , \"mes\": " + mes + " }").toString()
imprimir "paramatrosJsonEnvio: " + paramatrosJsonEnvio
parametrosJson.escrever(paramatrosJsonEnvio)

imprimir "Criando arquivos de dados..."
def cabecalho = 'nomeEntidadeOrigem,cnpjEntidadeOrigem,exercicioReferencia,mesReferencia,matricula,nome,cpf,codigoLocalExercicio,descricaoLocalExercicio,tipoCategoria,descricaoTipoCategoria,codigoCategoriaProfissional,descricaoCategoriaProfissional,codigoSituacaoProfissional,descricaoSituacaoProfissional,cargaHorariaSemanal,valor,codigoSegmentoAtuacao,descricaoSegmentoAtuacao,professorNivelMedioSuperior,trabalhadorEducacaoDiplomaPedagogia,trabalhadorEducacaoDiplomaCursoTecnico,profissionalNotorioSaberEnsino,graduadoComplementacaoPedagogica,prestacaoServicoPsicologia,prestacaoServicoServicoSocial'
dadosCsv = Arquivo.novo('dados.csv', 'csv')
dadosCsv.escrever(cabecalho)
dadosCsv.novaLinha()
dadosInconsistente = Arquivo.novo('inconsistenciaSIOPE.txt', 'txt')
dadosInconsistente.escrever("Os dados a baixo são das matrículas que possuem alguma inconsistência")
dadosInconsistente.novaLinha()

dadosAviso = Arquivo.novo('avisoSIOPE.txt', 'txt')
dadosAviso.escrever("Para as matrículas abaixo, como não foi informada a qualificação profissional, será gerado a qualificação profissional como \"Outros\".")
dadosAviso.novaLinha()
dadosAviso.escrever("Matrículas: ")
dadosAviso.novaLinha()

// Consulta de Dados nas Fontes
imprimir "Iniciando a Busca na Fonte de Configuração da Itegração Contábil..."
def listaOrganograma = []
def selecaoOrganograma = []
def nomeEntidadeOrigem = ''
def cnpjEntidadeOrigem = ''
filtroIntegracaoContabil = "id = '${entidadeContabil}'"
fonteDados.integracao.configuracaoIntegracaoContabil.buscarTodos(campos: "id, nomeEntidade, cnpjEntidade, exercicio, organogramasId", criterio: filtroIntegracaoContabil).each() { item ->
  imprimir "tokenIntegracao: " + tokenIntegracao
  AUTHORIZATION = tokenIntegracao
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

if(listaOrganogramasParametro.size() > 0 && listaOrganograma.size() <= 0) { suspender "Os organogramas selecionados no parâmetro 'Seleção de organogramas' não estão selecionados na Configuração da Integração Contábil." }

// formata a lista para ser usada no critério da fonte de dados
if (listaOrganograma.size() > 0) {
  selecaoOrganograma = ("" + listaOrganograma).substituir("[", "").substituir("]", "")
}


imprimir "... Finalizado a busca dos dados. Resultado - Nome da entidade : ${nomeEntidadeOrigem},  CNPJ da entidade : ${cnpjEntidadeOrigem}"

exist = false
contadorFuncionario = 0
contadorIncosistencia = 0
contadorAviso = 0
contadorArquivo = 0
def filtroRemuneracoes = "competencia = '${competencia}' and matricula.tipo = 'FUNCIONARIO'"
imprimir "filtroRemuneracoes : " + filtroRemuneracoes

param = [selecaoAvancada: selecaoAvancada]

if(selecaoAvancada){
  param << [vigenciaHistoricaSelecao: competenciaFimHistorico]
}


controlaContrato = fonteDados.fonteParametrosGerais.buscaParametroGeral(campos: "controlaContrato").collect { it.controlaContrato }

dadosRemuneracoes = fonteDados.folha.busca(campos: "matricula(codigoMatricula(numero), id, organograma(id, numero))", criterio: filtroRemuneracoes, ordenacao: "matricula.id asc, competencia desc", parametros: [selecaoAvancada: selecaoAvancada])
dadosRemuneracoes.each { item ->
  
  imprimir "Iniciando busca de dados do funcinário ${item.matricula.codigoMatricula.numero} com base nos organogramas cadastrado na Configuração da Integração Contábil"
  
  def filtroMatriculas = "(origem.id in ($item.matricula.id) or id in ($item.matricula.id))" 
  if (selecaoOrganograma.size() > 0) {
    filtroMatriculas += " and organograma.id in ($selecaoOrganograma)"
  }
  imprimir "filtroMatriculas: " + filtroMatriculas
  imprimir "selecaoAvancada: " + selecaoAvancada
  imprimir "competenciaFimHistorico: " + competenciaFimHistorico
  camposMatriculas = "organograma(id,descricao), isConselheiroTutelar, pessoa(nome, cpf), codigoMatricula(numero, contrato), funcionario(quantidadeHorasSemana, camposAdicionais(betha_siope_padrao(profis_notorio_saber, prof_hab_medio_superior, trab_educ_pedagogia, prest_serv_psicologia, prest_serv_social, trab_educ_tecnico_super, outros, profis_compl_pedagogica), padrao(segmento_de_atuacao, codigo_do_local_de_exerci, tipo_de_parecer_do_ci, especificacao_do_vinculop, ano_1o_emprego, descricao_da_carga_horari, numero_da_decisao_judicia, turno, especificacao_do_vinculoi, segmento_de_atuacao, cpf_do_instituidor_de_pen, gerar_para_o_siprev, entidade_do_instituidor_p, indicativo_de_acumulo_de_, codigo_do_instituidor_pen, matricula_do_funcionario, matricula_funcional, grupo_pem_caixa, sinais_particulares, aposentado_ou_pensionista, previdencia_complementar, numero_protocoloctc_tmp_a, vinculo_efetivo_em_outro_, tipo_inativo_transparenci, codigo_da_esfera_do_cargo, qtd_sal_minimos, ente_ou_orgao_de_origem_d, dt_exercicio, nome_do_instituidor_de_pe, situacao_do_profissional, insalubridade_da_gestante, descricao_do_local_de_exe, tipo_de_onus, indicativo_de_penalidade, beneficio_aux_reclusao, data_da_transferencia, categoria_reservista, tipo_categoria, data_da_declaracao_de_ben, nome_do_cargo_de_origem, recebe_hora_extra, data_da_decisao_judicial, indicativo_de_aptidao, contribui_para_fundo_fina, org_exped_reservista, nome_do_cargo_acumulado, especvinculo_do_agente_pu, quantidade_da_carga_horar, observacoes, codigo_ato_de_demissao_, categoria_profissional, func_origem, data_do_laudo_de_saude))), rendimentoMensal"
  param['inicioVigencia'] = competenciaFimHistorico
  def itemFuncionario = fonteDados.matriculaHist.buscaHistoricoMatricula(valorPadrao:false, campos: camposMatriculas, criterio: filtroMatriculas, ordenacao: "inicioVigencia desc", primeiro: true, parametros: param)
  imprimir "itemFuncionario: " + itemFuncionario
  imprimir "itemFuncionario.size(): " + itemFuncionario.size()
  if (itemFuncionario.size() > 0) {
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
    def numeroContrato 							= itemFuncionario.codigoMatricula.contrato != null ? itemFuncionario.codigoMatricula.contrato.toString() : ''
    
    orgranograma							= itemFuncionario.organograma.descricao
    
    imprimir "=============== Atribuindo valores aos campos para a matricula ${numeroMatricula} - ${numeroContrato} === Organograma: ${orgranograma} ============"
    def campo = [
      nomeEntidadeOrigem              			: nomeEntidadeOrigem ?: null,
      cnpjEntidadeOrigem              			: cnpjEntidadeOrigem.toString() ?: null,
      exercicioReferencia			  			: ano,
      mesReferencia                   			: mes,
      matricula                       			: numeroMatricula + numeroContrato,
      nome                            			: nome ?: null,
      cpf                             			: cpf ?: null,
      codigoLocalExercicio            			: itemFuncionario.funcionario.camposAdicionais?.padrao[localExercicioCodigo]?.descricao ?: null,
      descricaoLocalExercicio         			: itemFuncionario.funcionario.camposAdicionais?.padrao[localExercicioDescricao]?.descricao ? itemFuncionario.funcionario.camposAdicionais?.padrao[localExercicioDescricao]?.descricao?.replaceAll(",", "") : null,
      tipoCategoria	                  			: itemFuncionario.funcionario.camposAdicionais?.padrao[tipoDeCategoria]?.valor ?: null,
      descricaoTipoCategoria          			: itemFuncionario.funcionario.camposAdicionais?.padrao[tipoDeCategoria]?.descricao ?: null,
      codigoCategoriaProfissional     			: itemFuncionario.funcionario.camposAdicionais?.padrao[categoriaProfissional]?.valor ? itemFuncionario.funcionario.camposAdicionais?.padrao[categoriaProfissional]?.valor.toInteger() : null,
      descricaoCategoriaProfissional  			: itemFuncionario.funcionario.camposAdicionais?.padrao[categoriaProfissional]?.descricao ? removerCaracteresEspeciais(itemFuncionario.funcionario.camposAdicionais?.padrao[categoriaProfissional]?.descricao) : null,
      codigoSituacaoProfissional      			: itemFuncionario.funcionario.camposAdicionais?.padrao[situacaoProfissional]?.valor ?: null,
      descricaoSituacaoProfissional   			: itemFuncionario.funcionario.camposAdicionais?.padrao[situacaoProfissional]?.descricao ?: null,
      cargaHorariaSemanal             			: itemFuncionario.funcionario.quantidadeHorasSemana == 0 ? null : itemFuncionario.funcionario.quantidadeHorasSemana,
      valor                           			: itemFuncionario.rendimentoMensal == BigDecimal.ZERO ? null : itemFuncionario.rendimentoMensal,
      codigoSegmentoAtuacao 		  			: itemFuncionario.funcionario.camposAdicionais?.padrao[segmento_atuacao]?.valor ? itemFuncionario.funcionario.camposAdicionais?.padrao[segmento_atuacao]?.valor.toInteger() : null,
      descricaoSegmentoAtuacao 	  	  			: itemFuncionario.funcionario.camposAdicionais?.padrao[segmento_atuacao]?.descricao ?: null,
      professorNivelMedioSuperior 	  	  		: itemFuncionario.funcionario.camposAdicionais?.betha_siope_padrao[prof_hab_medio_superior]?.valor == "S" ? true : false,
      trabalhadorEducacaoDiplomaPedagogia 	  	: itemFuncionario.funcionario.camposAdicionais?.betha_siope_padrao[trab_educ_pedagogia]?.valor == "S" ? true : false,
      trabalhadorEducacaoDiplomaCursoTecnico	: itemFuncionario.funcionario.camposAdicionais?.betha_siope_padrao[trab_educ_tecnico_super]?.valor == "S" ? true : false,
      profissionalNotorioSaberEnsino	 	  	: itemFuncionario.funcionario.camposAdicionais?.betha_siope_padrao[profis_notorio_saber]?.valor == "S" ? true : false,
      graduadoComplementacaoPedagogica 	  	  	: itemFuncionario.funcionario.camposAdicionais?.betha_siope_padrao[profis_compl_pedagogica]?.valor == "S" ? true : false,
      prestacaoServicoPsicologia 	  	  		: itemFuncionario.funcionario.camposAdicionais?.betha_siope_padrao[prest_serv_psicologia]?.valor == "S" ? true : false,
      prestacaoServicoServicoSocial		 	  	: itemFuncionario.funcionario.camposAdicionais?.betha_siope_padrao[prest_serv_social]?.valor == "S" ? true : false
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
      
      contadorArquivo ++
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
      addDadosCSV(Integer.valueOf(codigoSituacaoProfissional))      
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
    dadosCsv.escrever(campo.toString())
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
  def messagem = "${numeroContrato} : ${nome} | professorNivelMedioSuperior: ${professorNivelMedioSuperior} | trabalhadorEducacaoDiplomaPedagogia: ${trabalhadorEducacaoDiplomaPedagogia} | trabalhadorEducacaoDiplomaCursoTecnico: ${trabalhadorEducacaoDiplomaCursoTecnico} | profissionalNotorioSaberEnsino: ${profissionalNotorioSaberEnsino} | graduadoComplementacaoPedagogica: ${graduadoComplementacaoPedagogica} | prestacaoServicoPsicologia: ${prestacaoServicoPsicologia} | prestacaoServicoServicoSocial: ${prestacaoServicoServicoSocial}"
  if (contadorAviso > 0) {
    dadosAviso.novaLinha()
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
  
  imprimir "Iniciando processo de envio de dados do SIOPE na competência ${competencia}"
  imprimir "contadorIncosistencia: " + contadorIncosistencia
  imprimir "contadorFuncionario: " + contadorFuncionario
  imprimir "contadorAviso: " + contadorAviso
  imprimir "contadorArquivo: " + contadorArquivo
  if (contadorIncosistencia > 0 || contadorFuncionario == 0) {
    imprimir "Não existe dados de matrículas para enviar ou existem inconsistências em alguma matrícula."
    arquivo = dadosInconsistente
    if(arquivo){
      Resultado.arquivo(arquivo)
    }  
    
    if(contadorArquivo == 0){ //APENAS NÃO ENVIA O ARQUIVO CASO ELE ESTEJA VAZIO
      return
    }else{
      imprimir "Foram integrados $contadorArquivo registros na Contabilidade."
    }
  }
  
  if (contadorAviso > 0) {
    imprimir "Gerado arquivo de avisos."
    arquivo = dadosAviso
    if(arquivo){
      Resultado.arquivo(arquivo)
    }    
    //return
  }
  imprimir "Informações computadas"
  imprimir "AUTHORIZATION: " + AUTHORIZATION
  //imprimir "dadosCsv: " + dadosCsv
  //imprimir "parametrosJson: " + parametrosJson
  //imprimir "URL_POST: " + URL_POST
  if("${parametros.gerar.selecionado}" == 'somenteArquivo'){ return }
  
  def param = [
    authorization: AUTHORIZATION,
    arquivo      : dadosCsv,
    json         : parametrosJson,
    url          : URL_POST
  ]
  
  imprimir "Iniciando envio das Informações"
  
  servico = Http.servico(param.url).chaveIntegracao(param.authorization)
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
    imprimir "Arquivo do SIOPE não foi enviado, não foi possível importar os dados no sistema Contábil. ERRO: " + resposta.json().detail.message
  }

}