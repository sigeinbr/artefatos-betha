/*
Voce pode copiar esse modelo para parametrizar manual a lista de eventos, cargos do magistério, ou por parametro (salvando o parametro) ou dentro do script.
*/

//listaEventos = [127,254,255,511,510,509,539,540,588,613,642,691,693,1030,1031,716,736,737,738,739,740,741,742,743,744,745,746,747,748,749,750,751,752,753,754,755,756,757,758,759,760,761,762,763,764,765,766,767,768,769,770,771,772,773,774,775,776,777,778,779,780,787,801,1020]
listaEventos = parametros.eventosExcluir.selecionados.valor
listaEventosExcluir = []

se(listaEventos.size() >0){
  percorrer(listaEventos){ e ->
    listaEventosExcluir << e.toLong()
  }
}senao{
  //parametrize manual a lista dos eventos aqui
  listaEventosExcluir = []
}

//vinculoEfetivo = ['Estatutário','Concursado','Servidor Público Efetivo-9']
//vinculoTemporario = []

organFundeb30 = []
organFundeb70 = []
organogramasFundeb = []
organSelecao30 = parametros.organFundeb30.selecionado.valor
organSelecao70 = parametros.organFundeb70.selecionado.valor

fonteSelecaoAvancada = Dados.pessoal.v2.selecaoAvancada;
dadosSelecaoAvancada = fonteSelecaoAvancada.buscaSelecaoAvancada(criterio: "id = $organSelecao30",campos: "organogramas(id)")

percorrer (dadosSelecaoAvancada) { s ->
  percorrer(s.organogramas){ o ->
    organFundeb30 << o.id
    organogramasFundeb << o.id
  }
}

dadosSelecaoAvancada = fonteSelecaoAvancada.buscaSelecaoAvancada(criterio: "id = $organSelecao70",campos: "organogramas(id)")
percorrer (dadosSelecaoAvancada) { s ->
  percorrer(s.organogramas){ o ->
    organFundeb70 << o.id
    organogramasFundeb << o.id
  }
}

cargosMagisterio = parametros.cargoMagisterio.selecionados.valor

se(cargosMagisterio.size() == 0){
  //parametrize manual a lista dos eventos aqui
  cargosMagisterio = [] //['PROFESSOR DOCENTE IV','ASSISTENTE ADMINISTRATIVO','AUXILIAR SERVICOS GERAIS','MONITOR DE CRECHE','COZINHEIRO','ESPECIALISTA DE EDUCACAO','INSPETOR DE DISCIPLINA','PROFESSOR DOCENTE II','PROFESSOR DOCENTE I','AUXILIAR DE SECRETARIA ESCOLAR','ORIENTADOR EDUCACIONAL','SUPERVISOR PEDAGÓGICO','MONITOR DE CRECHE EM EDUCAÇÃO INFANTIL','SUPERVISOR EDUCACIONAL','EDUCADOR DES INFANTIL EM CRECHE','AGENTE SOCIO EDUCATIVO','CUIDADOR DE EDUCANDOS COM NECESSIDADES EDUCACIONAIS ESPECIAIS','TRADUTOR E INTERPRETE DE LIBRAS']
}

imprimir "fundeb30: $organFundeb30"
imprimir "fundeb70: $organFundeb70"

UtilParam = importar('utilitario_parametro')

// Campos adicionais do funcionário (grupo padrao) com os dados do SIOPE.
// Chaves conferidas em PREFEITURA MUNICIPAL DE PIRAI em 01/12/2026. Valor no formato "<código>-<descrição>".
CAMPO_LOCAL_EXERCICIO = "codigo_do_local_do_exerci"   // Código do Local do Exercício
CAMPO_CATEGORIA       = "categoria_profissional_si"   // Categoria Profissional SIOPE
CAMPO_SEGMENTO        = "segmento_de_atuacao"         // Segmento de Atuação

// Fontes de Dados
fonteDados = [
  folha  : Dados.folha.v2.remuneracoes,
  matricula: Dados.pessoal.v2.matriculas,
  matriculaHist: Dados.pessoal.v2.historicoMatricula,
  integracao: Dados.'folha-integracao'.v1
]

imprimir "Inicializando variáveis..."
//URL_POST = "https://ctb-fontes-dados.test.betha.cloud/contabilidade/fontes-adicionais/configuracoes/funcionarioFolhaSiope2021/dados" //Ambiente de testes
URL_POST = "https://ctb-fontes-dados.betha.cloud/contabilidade/fontes-adicionais/configuracoes/funcionarioFolhaSiope2021/dados" //Ambiente de produção
AUTHORIZATION = ""

competenciaInicial = parametros.competenciaInicial.valor
competenciaFinal = parametros.competenciaFinal.valor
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
tipoProcessamentoParam = parametros.tipoProcessamento.selecionados.valor
subTipoProcessamentoParam = parametros.subTipoProcessamento.selecionados.valor

tipoProcessamento = []
percorrer(tipoProcessamentoParam){
  tipoProcessamento << item
}
subTipoProcessamento = []
percorrer(subTipoProcessamentoParam){
  subTipoProcessamento << item
}



imprimir "competenciaInicial: " + competenciaInicial + " competencia Final: " + competenciaFinal

// Parâmetro Seleção de Organogramas
//listaOrganogramasParametro = parametros.selecaoOrganograma.selecionados

// Parâmetro Seleção Avançada
selecaoAvancada = ''
if (parametros.selecaoAvancadaMatriculas.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancadaMatriculas.selecionados).substituir("[", "").substituir("]", "")
  selecaoAvancada = "id in ($selecaoId)"
}


imprimir "Criando arquivos de dados..."
ano = Numeros.numero((""+competenciaInicial).esquerda(4))
mes = Numeros.numero((""+competenciaInicial).direita(2))
nomeMes = Datas.data(ano, mes, 1).nomeMes
//def cabecalho = "T; Dados Gerais \\ Remuneracao dos Profissionais de Educacao \\ ${mes} - ${nomeMes};;;;;;;;;;;;;;;;;;;;;;;;;;;;;"
def cabecalho = "T; cont; cpt; cpf; matricula; nome; codigo local exercicio; descricao local exercicio; horas semana; codigo tipo categoria; descricao tipo categoria; codigo categoria profissional; descricao categoria profissional; codigo situacao; descricao situacao; codigo segmento; descricao segmento; salario; fundeb70; fundeb30; proprio; total; professor nivel medio superior; trabalhador pedagogia; trabalhador cuso tecnico; profissional notorio saber; graduacao complementacao pedagogica; outros ldb; prestacao servico pedagogico; prestacao servico sociais; outros artigos"
dadosCsv = Arquivo.novo('dados.csv', 'csv', [delimitador: ";"])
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

exist = false
contadorFuncionario = [:]
contadorIncosistencia = 0
contadorAviso = 0
def competenciaInicialFiltro = competenciaInicial
def competenciaFinalFiltro = competenciaFinal

filtroRemuneracoes = Criterio.onde("competencia").maiorOuIgualQue(competenciaInicial.toString()).e("competencia").menorOuIgualQue(competenciaFinal.toString()).
  //e("matricula.organograma.id").contidoEm(organogramasFundeb,[delimitador: ""]).
  e("tipoProcessamento").contidoEm(tipoProcessamento).
  e("subTipoProcessamento").contidoEm(subTipoProcessamento)
  //e("matricula.organograma.id").contidoEm(organogramas,[delimitador: ""])
  /*e(Criterio.grupo(Criterio.onde("tipoProcessamento").igual("DECIMO_TERCEIRO_SALARIO").e("subTipoProcessamento").contidoEm(["INTEGRAL", "ADIANTAMENTO"]).
                  ou("tipoProcessamento").igual("MENSAL").e("subTipoProcessamento").igual("INTEGRAL")))*/

  

  //.e("matricula.cargo.descricao").contidoEm(cargosMagisterio, [delimitador: "'"])
imprimir "filtroRemuneracoes : " + filtroRemuneracoes

mapaDados = [:]
dadosRemuneracoes = fonteDados.folha.buscaComEventos(campos: "competencia, matricula.funcionario.cargo.descricao, matricula.organograma.id, matricula(codigoMatricula(numero), id),eventos(tipo, valorCalculado, codigoEvento, descricaoEvento)", criterio: filtroRemuneracoes, ordenacao: "competencia desc, matricula.id asc", parametros: ["selecaoAvancada": selecaoAvancada])

//imprimir "total dados Remuneracoes antes do filtro de cargo: ${dadosRemuneracoes.size()}"
//dadosRemuneracoes.findAll { remu -> remu.matricula.funcionario.cargo.descricao in cargosMagisterio }.collect()
//imprimir "total dados Remuneracoes apos filtro de cargo: ${dadosRemuneracoes.size()}"
percorrer(dadosRemuneracoes) { item -> //.each { item ->
  se(cargosMagisterio.size() >0){
    se(!(item.matricula.funcionario.cargo.descricao in cargosMagisterio)){
      imprimir "Matricula não está nos cargos de magistério. Funcinário ${item.matricula.codigoMatricula.numero}"
    }
  }
  ano = Numeros.numero((""+item.competencia).esquerda(4))
  mes = Numeros.numero((""+item.competencia).direita(2))
  competencia = Datas.data(ano, mes, 1) //Datas.hoje()
  competenciaFormatada = UtilParam.retornaInicioFimMes(competencia.formatar("yyyy-MM-dd")).fim
  
  competenciaFimHistorico = competenciaFormatada.formatar("yyyy-MM-dd")
  competenciaFimHistorico = competenciaFimHistorico.toString() + "T23:59:59.000"
  
  imprimir "competenciaFimHistorico: " + competenciaFimHistorico
  imprimir "Iniciando busca de dados do funcinário ${item.matricula.codigoMatricula.numero} com base nos organogramas cadastrado na Configuração da Integração Contábil"
  
  valorFundeb = 0
  eventos = item.eventos.findAll{e -> e.tipo == "VENCIMENTO"}.collect()
  
  percorrer(eventos){ ev ->
    imprimir "evento a somar fundeb: $ev"
    se(!(ev.codigoEvento.toLong() in listaEventosExcluir)){
      valorFundeb += ev.valorCalculado
    }senao{
      imprimir "evento excluir fundeb $ev.codigoEvento: $ev.valorCalculado"
    }
  }
  imprimir "valorFundeb: $valorFundeb"
  def filtroMatriculas = "(origem.id in ($item.matricula.id) or id in ($item.matricula.id))" 
  if (organogramasFundeb.size() > 0) {
    filtroMatriculas += " and organograma.id in (${organogramasFundeb.toString().substituir("[","").substituir("]","")})"
  }
  imprimir "filtroMatriculas: " + filtroMatriculas
  camposMatriculas = "organograma(id, numero, descricao),funcionario.cargo.descricao, funcionario.vinculoEmpregaticio.descricao, isConselheiroTutelar, pessoa(nome, cpf), codigoMatricula(numero, contrato), funcionario(quantidadeHorasSemana, camposAdicionais(betha_siope_padrao(profis_notorio_saber, prof_hab_medio_superior, trab_educ_pedagogia, prest_serv_psicologia, prest_serv_social, trab_educ_tecnico_super, outros, profis_compl_pedagogica), padrao(categoria_profissional_si, segmento_de_atuacao, codigo_do_local_do_exerci, codigo_do_local_de_exerci, tipo_de_parecer_do_ci, especificacao_do_vinculop, ano_1o_emprego, descricao_da_carga_horari, numero_da_decisao_judicia, turno, especificacao_do_vinculoi, segmento_de_atuacao, cpf_do_instituidor_de_pen, gerar_para_o_siprev, entidade_do_instituidor_p, indicativo_de_acumulo_de_, codigo_do_instituidor_pen, matricula_do_funcionario, matricula_funcional, grupo_pem_caixa, sinais_particulares, aposentado_ou_pensionista, previdencia_complementar, numero_protocoloctc_tmp_a, vinculo_efetivo_em_outro_, tipo_inativo_transparenci, codigo_da_esfera_do_cargo, qtd_sal_minimos, ente_ou_orgao_de_origem_d, dt_exercicio, nome_do_instituidor_de_pe, situacao_do_profissional, insalubridade_da_gestante, descricao_do_local_de_exe, tipo_de_onus, indicativo_de_penalidade, beneficio_aux_reclusao, data_da_transferencia, categoria_reservista, tipo_categoria, data_da_declaracao_de_ben, nome_do_cargo_de_origem, recebe_hora_extra, data_da_decisao_judicial, indicativo_de_aptidao, contribui_para_fundo_fina, org_exped_reservista, nome_do_cargo_acumulado, especvinculo_do_agente_pu, quantidade_da_carga_horar, observacoes, codigo_ato_de_demissao_, categoria_profissional, func_origem, data_do_laudo_de_saude))), rendimentoMensal, funcionario.cargo.tipo.classificacao"
  def itemFuncionario = fonteDados.matriculaHist.buscaHistoricoMatricula(campos: camposMatriculas, criterio: filtroMatriculas, ordenacao: "inicioVigencia desc", primeiro: true, parametros: [limit: 1, "inicioVigencia": competenciaFimHistorico])
  
  if (itemFuncionario.size() > 0) {
    se(!contadorFuncionario[item.competencia]){
      contadorFuncionario[item.competencia]=[contador:0]
    }senao{
      se(!mapaDados[chave]){
        contadorFuncionario[item.competencia].contador++; 
      }
    }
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
    
    campoLocal = (itemFuncionario.funcionario.camposAdicionais?.padrao ?: [:])[CAMPO_LOCAL_EXERCICIO]
    codigoLocalExercicio = parteCampo(campoLocal, 0)
    descricaoLocalExercicio = parteCampo(campoLocal, 1)
    
    
    
    descricaoCargo = itemFuncionario.funcionario.cargo.descricao
    
    tipoCategoria = "2"
    descricaoTipoCategoria = "Outros Profissionais"
    
    imprimir "descricaoCargo: $descricaoCargo"
    se(descricaoCargo in cargosMagisterio){
      tipoCategoria = "1"
      descricaoTipoCategoria = "Profissionais do Magisterio"
    }
    
    campoCategoria = (itemFuncionario.funcionario.camposAdicionais?.padrao ?: [:])[CAMPO_CATEGORIA]
    codigoCategoriaProfissional = parteCampo(campoCategoria, 0) ? removerCaracteresEspeciais(parteCampo(campoCategoria, 0)) : ""
    descricaoCategoriaProfissional = parteCampo(campoCategoria, 1) ? removerCaracteresEspeciais(parteCampo(campoCategoria, 1)) : ""
    
    
    descricaoVinculo = itemFuncionario.funcionario.vinculoEmpregaticio.descricao
    classificacaoVinculo = itemFuncionario.funcionario.cargo.tipo.classificacao
    
    codigoSituacaoProfissional = 4
    descricaoSituacaoProfissional = "Outros"
    //se(descricaoVinculo in vinculoEfetivo){ codigoSituacaoProfissional = 1; descricaoSituacaoProfissional = "Efetivo"}
    se(classificacaoVinculo in ['EFETIVO']){ codigoSituacaoProfissional = 1; descricaoSituacaoProfissional = "Efetivo"}
    se(classificacaoVinculo in ['ELETIVO', 'COMISSIONADO', 'FUNCAO_PUBLICA']){codigoSituacaoProfissional= 2; descricaoSituacaoProfissional = "Temporario"}
    
    imprimir "vinculo: $descricaoVinculo, codigoSituacaoProfissional: $codigoSituacaoProfissional, descricaoSituacaoProfissional: $descricaoSituacaoProfissional" 
    
    campoSegmento = (itemFuncionario.funcionario.camposAdicionais?.padrao ?: [:])[CAMPO_SEGMENTO]
    codigoSegmentoAtuacao = parteCampo(campoSegmento, 0)
    descricaoSegmentoAtuacao = parteCampo(campoSegmento, 1)
    
    
    fundeb70 = itemFuncionario.organograma.id.toInteger() in organFundeb70 ? valorFundeb : 0.00
    fundeb30 = itemFuncionario.organograma.id.toInteger() in organFundeb30 ? valorFundeb : 0.00
    proprio= 0.00
    total = valorFundeb
    
    salario = itemFuncionario.rendimentoMensal == BigDecimal.ZERO ? null : itemFuncionario.rendimentoMensal
    
    professorNivelMedioSuperior = itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[prof_hab_medio_superior].valor== "S" ? "S" : "N"
    trabalhadorEducacaoDiplomaPedagogia = itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[trab_educ_pedagogia].valor == "S" ? "S" : "N"
    trabalhadorEducacaoDiplomaCursoTecnico = itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[trab_educ_tecnico_super].valor == "S" ? "S" : "N"
    profissionalNotorioSaberEnsino = itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[profis_notorio_saber].valor == "S" ? "S" : "N"
    graduadoComplementacaoPedagogica = itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[profis_compl_pedagogica].valor == "S" ? "S" : "N"
    prestacaoServicoPsicologia = itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[prest_serv_psicologia].valor == "S" ? "S" : "N"
    prestacaoServicoServicoSocial = itemFuncionario.funcionario.camposAdicionais.betha_siope_padrao[prest_serv_social].valor == "S" ? "S" : "N"
    
    def campo = [
      identificador: "I",
      contador: contadorFuncionario[item.competencia].contador,
      mesReferencia                   			: Numeros.numero((""+item.competencia).direita(2)),
      cpf                             			: cpf ?: null,
      matricula                       			: numeroMatricula + numeroContrato,
      nome                            			: nome ?: null,
      codigoLocalExercicio            			: codigoLocalExercicio,
      descricaoLocalExercicio         			: descricaoLocalExercicio,
      cargaHorariaSemanal             			: itemFuncionario.funcionario.quantidadeHorasSemana == 0 ? null : itemFuncionario.funcionario.quantidadeHorasSemana,
      tipoCategoria	                  			: tipoCategoria,
      descricaoTipoCategoria          			: descricaoTipoCategoria,
      codigoCategoriaProfissional     			: codigoCategoriaProfissional,
      descricaoCategoriaProfissional  			: descricaoCategoriaProfissional,
      codigoSituacaoProfissional      			: codigoSituacaoProfissional,
      descricaoSituacaoProfissional   			: descricaoSituacaoProfissional,
      codigoSegmentoAtuacao 		  			: codigoSegmentoAtuacao,
      descricaoSegmentoAtuacao 	  	  			: descricaoSegmentoAtuacao,
      salario                          			: salario,
      fundeb70									: fundeb70,
      fundeb30									: fundeb30,
      proprio									: proprio,
      total										: total,
      professorNivelMedioSuperior 	  	  		: professorNivelMedioSuperior,
      trabalhadorEducacaoDiplomaPedagogia 	  	: trabalhadorEducacaoDiplomaPedagogia,
      trabalhadorEducacaoDiplomaCursoTecnico	: trabalhadorEducacaoDiplomaCursoTecnico,
      profissionalNotorioSaberEnsino	 	  	: profissionalNotorioSaberEnsino,
      graduadoComplementacaoPedagogica 	  	  	: graduadoComplementacaoPedagogica,
      prestacaoServicoPsicologia 	  	  		: prestacaoServicoPsicologia,
      prestacaoServicoServicoSocial		 	  	: prestacaoServicoServicoSocial
    ]
    chave = [id:item.matricula.id, competencia: item.competencia]
    se(mapaDados[chave]){
      mapaDados[chave].fundeb70 += fundeb70
      mapaDados[chave].fundeb30 += fundeb30
      mapaDados[chave].proprio += proprio
      mapaDados[chave].total += total
    }senao{
      mapaDados[chave] = campo
    }
    imprimir "Validando os dados atribuidos aos campos : " + campo
    identificador	 						= validarDados(itemFuncionario, campo.identificador, "identificador")
    contador	 						= validarDados(itemFuncionario, campo.contador, "identificador")
    mesReferencia 							= validarDados(itemFuncionario, campo.mesReferencia, "Mês de referência")
    cpf 									= validarDados(itemFuncionario, campo.cpf, "CPF")
    matricula 								= validarDados(itemFuncionario, campo.matricula.toString(), "Contrato da matrícula")
    nome 									= validarDados(itemFuncionario, campo.nome, "Nome")
    
    codigoLocalExercicio 					= validarDados(itemFuncionario, campo.codigoLocalExercicio, "Campo adicional - Código do Local de Exercício")
    descricaoLocalExercicio 				= validarDados(itemFuncionario, campo.descricaoLocalExercicio, "Campo adicional - Descrição do Local de Exercício")
    cargaHorariaSemanal 					= validarDados(itemFuncionario, campo.cargaHorariaSemanal, "Carga Horária Semanal")
    tipoCategoria 							= validarDados(itemFuncionario, campo.tipoCategoria, "Campo adicional - Tipo Categoria")
    descricaoTipoCategoria 					= validarDados(itemFuncionario, campo.descricaoTipoCategoria, "Campo adicional - Descrição do tipo categoria")
    codigoCategoriaProfissional 			= validarDados(itemFuncionario, campo.codigoCategoriaProfissional, "Campo adicional - Código da Categoria Profissional")
    descricaoCategoriaProfissional 			= validarDados(itemFuncionario, campo.descricaoCategoriaProfissional, "Campo adicional - Descrição da Categoria Profissional")
    codigoSituacaoProfissional 				= validarDados(itemFuncionario, campo.codigoSituacaoProfissional, "Campo adicional - Código da Situação Profissional")
    descricaoSituacaoProfissional 			= validarDados(itemFuncionario, campo.descricaoSituacaoProfissional, "Campo adicional - Descrição da Situação Profissional")
    codigoSegmentoAtuacao 					= validarDados(itemFuncionario, campo.codigoSegmentoAtuacao, "Campo Adicional - Código Segmento de Atuação")
    descricaoSegmentoAtuacao 				= validarDados(itemFuncionario, campo.descricaoSegmentoAtuacao, "Campo Adicional - Descrição Segmento de Atuação")
    salario 								= validarDados(itemFuncionario, campo.salario, "Salário Base")
    fundeb70 								= validarDados(itemFuncionario, campo.fundeb70, "Fundeb 70")
    fundeb30 								= validarDados(itemFuncionario, campo.fundeb30, "Fundeb 30")
    proprio 								= validarDados(itemFuncionario, campo.proprio, "Próprio")
    total 									= validarDados(itemFuncionario, campo.total, "Total")
    professorNivelMedioSuperior 			= validarDados(itemFuncionario, campo.professorNivelMedioSuperior, "Campo Adicional - Professores médio/superior")
    trabalhadorEducacaoDiplomaPedagogia 	= validarDados(itemFuncionario, campo.trabalhadorEducacaoDiplomaPedagogia, "Campo Adicional - Trabalhadores pedagogia")
    trabalhadorEducacaoDiplomaCursoTecnico 	= validarDados(itemFuncionario, campo.trabalhadorEducacaoDiplomaCursoTecnico, "Campo Adicional - Trabalhadores técnico/superior")
    
    profissionalNotorioSaberEnsino 			= validarDados(itemFuncionario, campo.profissionalNotorioSaberEnsino, "Campo Adicional - Profissionais notório saber") //pr
    graduadoComplementacaoPedagogica 		= validarDados(itemFuncionario, campo.graduadoComplementacaoPedagogica, "Campo Adicional - Profissional compl. pedagógica") //pg
    prestacaoServicoPsicologia 				= validarDados(itemFuncionario, campo.prestacaoServicoPsicologia, "Campo Adicional - Prestação serviços/psicologia")
    prestacaoServicoServicoSocial 			= validarDados(itemFuncionario, campo.prestacaoServicoServicoSocial, "Campo Adicional - Prestação de serviço social")
    
    avisosCategoria(itemFuncionario, campo.professorNivelMedioSuperior, campo.trabalhadorEducacaoDiplomaPedagogia, 
                   campo.trabalhadorEducacaoDiplomaCursoTecnico, campo.profissionalNotorioSaberEnsino, campo.graduadoComplementacaoPedagogica,
                   campo.prestacaoServicoPsicologia, campo.prestacaoServicoServicoSocial)
    
  }
}

mapaDados.each{ k, v -> 
  imprimir "k: $k, v: $v"
  if (v.mesReferencia && v.matricula && v.nome && v.cpf && v.codigoLocalExercicio && v.descricaoLocalExercicio && 
      v.tipoCategoria && v.descricaoTipoCategoria && v.codigoCategoriaProfissional && v.descricaoCategoriaProfissional && v.codigoSituacaoProfissional && v.descricaoSituacaoProfissional && 
      v.cargaHorariaSemanal && v.salario && v.codigoSegmentoAtuacao && v.descricaoSegmentoAtuacao) {
    
    outrosLdb = 'N'
    outrosArtigos = 'N'
    se(v.fundeb70 > 0 && v.professorNivelMedioSuperior == 'N' && v.trabalhadorEducacaoDiplomaPedagogia == 'N' && v.trabalhadorEducacaoDiplomaCursoTecnico == 'N' &&
       v.profissionalNotorioSaberEnsino == 'N' && v.graduadoComplementacaoPedagogica == 'N'){
      outrosLdb = 'S'
    }
    se(v.fundeb30 > 0 && v.prestacaoServicoPsicologia == 'N' && v.prestacaoServicoServicoSocial == 'N'){
      outrosArtigos = 'S'
    }
    imprimir "Adicionado a matrícula ${v.matricula}: ${v.nome} no arquivo de envio"
    addDadosCSV(v.identificador)
    addDadosCSV(v.contador)
    addDadosCSV(v.mesReferencia)
    addDadosCSV(v.cpf)
    addDadosCSV(v.matricula)
    addDadosCSV(v.nome)
    addDadosCSV(v.codigoLocalExercicio)
    addDadosCSV(v.descricaoLocalExercicio)
    addDadosCSV(v.cargaHorariaSemanal)
    addDadosCSV(v.tipoCategoria)
    addDadosCSV(v.descricaoTipoCategoria)            
    addDadosCSV(v.codigoCategoriaProfissional)
    addDadosCSV(v.descricaoCategoriaProfissional)
    addDadosCSV(Integer.valueOf(v.codigoSituacaoProfissional))      
    addDadosCSV(v.descricaoSituacaoProfissional)
    addDadosCSV(v.codigoSegmentoAtuacao)
    addDadosCSV(v.descricaoSegmentoAtuacao)
    addDadosCSV(v.salario)
    addDadosCSV(v.fundeb70)
    addDadosCSV(v.fundeb30)
    addDadosCSV(v.proprio)
    addDadosCSV(v.total)
    addDadosCSV(v.professorNivelMedioSuperior)
    addDadosCSV(v.trabalhadorEducacaoDiplomaPedagogia)
    addDadosCSV(v.trabalhadorEducacaoDiplomaCursoTecnico)
    
    addDadosCSV(v.profissionalNotorioSaberEnsino)
    addDadosCSV(v.graduadoComplementacaoPedagogica)
    addDadosCSV(outrosLdb)
    addDadosCSV(v.prestacaoServicoPsicologia)
    addDadosCSV(v.prestacaoServicoServicoSocial)
    addDadosCSV(outrosArtigos, false, true)
  }else{
    imprimir "NAO ADICIONADO a matrícula ${v.matricula}: ${v.nome} no arquivo de envio, pois existem dados faltantes"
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

// Parte 0 = código (antes do primeiro "-"), parte 1 = descrição (depois do primeiro "-"). Null se o campo estiver vazio.
def parteCampo(campo, parte) {
  def texto = campo ? campo.descricao : null
  if (!texto) {
    return null
  }
  texto = texto.toString()
  def pos = texto.indexOf("-")
  if (pos < 0) {
    return parte == 0 ? texto.trim() : null
  }
  def resultado = parte == 0 ? texto.substring(0, pos).trim() : texto.substring(pos + 1).trim()
  return resultado ?: null
}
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
  BigDecimal big = 0.00
  se(campo.getClass() == big.getClass()){
    campo = Numeros.arredonda(campo,2)
   campo = "$campo".substituir(".",",")
  }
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
  imprimir "Iniciando processo de envio de dados do SIOPE na competência ${competencia.formatar('MM/yyyy')}"
  imprimir "contadorIncosistencia: " + contadorIncosistencia
  imprimir "contadorFuncionario: " + contadorFuncionario
  imprimir "contadorAviso: " + contadorAviso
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
    //return
  }
  /*
  imprimir "Informações computadas"
  imprimir "AUTHORIZATION: " + AUTHORIZATION
  def param = [
    authorization: AUTHORIZATION,
    arquivo      : dadosCsv,
    json         : parametrosJson,
    url          : URL_POST
  ]
  
  imprimir "Iniciando envio das Informações"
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
    imprimir "Arquivo do SIOPE não foi enviado, não foi possível importar os dados no sistema Contábil. ERRO: " + resposta.json().detail.message
  }
*/
}