// Fontes de Dados
fonte = Dados.'folha-integracao'.v1

imprimir "Inicializando variáveis..."
//URL_POST = "https://contabilidade-fontes-dados.cloud.com.br/contabilidade/fontes-adicionais/configuracoes/funcionariosFolhaTeste/dados" //Ambiente de testes
URL_POST = "https://contabilidade-fontes-dados.cloud.betha.com.br/contabilidade/fontes-adicionais/configuracoes/funcionariosFolha/dados" //Ambiente de produção
AUTHORIZATION = ""

def entidadeContabil = parametros.entidadeContabil.selecionado
competencia = parametros.competencia.valor
localExercicioCodigo = parametros.codigo_do_local_de_exerci.valor
localExercicioDescricao = parametros.descricao_do_local_de_exe.valor
tipoCategoria = parametros.tipos_de_categoria.valor
categoriaProfissional = parametros.categoria_profissional.valor
situacaoProfissional = parametros.situacao_do_profissional.valor

// Parâmetro Seleção Avançada
listaOrganogramasParametro = parametros.selecaoOrganograma.selecionados

imprimir "... Inicialização de variáveis finalizada."

imprimir "Criando arquivos de envio..."
paramtrosJson = Arquivo.novo('parametros.json')
def ano = competencia.formatar('yyyy').toInteger()
def mes = competencia.formatar('MM').toInteger()
def paramatrosJsonEnvio = ("{\"exercicio\": " + ano + " , \"mes\": " + mes + " }").toString()
paramtrosJson.escrever(paramatrosJsonEnvio)

def cabecalho = 'nomeEntidadeOrigem,cnpjEntidadeOrigem,exercicioReferencia,mesReferencia,matricula,nome,cpf,codigoLocalExercicio,descricaoLocalExercicio,tipoCategoria,descricaoTipoCategoria,codigoCategoriaProfissional,descricaoCategoriaProfissional,codigoSituacaoProfissional,descricaoSituacaoProfissional,cargaHorariaSemanal,valor'
dadosCsv = Arquivo.novo('dados.csv');
dadosCsv.escrever(cabecalho);
dadosCsv.novaLinha();

dadosInconsistente = Arquivo.novo('inconsistenciaSIOPE.txt', 'txt')
dadosInconsistente.escrever("Os dados a baixo são das matrículas que possuem alguma inconsistência")
dadosInconsistente.novaLinha()

// Consulta de Dados nas Fontes
imprimir "Iniciando a Busca na Fonte de Configuração da Itegração Contábil..."
def listaOrganograma = []
def nomeEntidadeOrigem = ''
def cnpjEntidadeOrigem = ''
filtroIntegracaoContabil = "id = '${entidadeContabil}'"
fonte.configuracaoIntegracaoContabil.buscarTodos(campos: "id, nomeEntidade, cnpjEntidade, exercicio, organogramasId", criterio: filtroIntegracaoContabil).each() { item ->
  AUTHORIZATION = "Bearer " + item.token
  nomeEntidadeOrigem = item.nomeEntidade
  cnpjEntidadeOrigem = item.cnpjEntidade
  organogramasIntegracao = item.organogramasId
  
  if (listaOrganogramasParametro.size() > 0) {
    listaOrganogramasParametro.each() { itemListaOrganogramasParametro ->
      imprimir "organogramasIntegracao : " + organogramasIntegracao
      if (organogramasIntegracao.contains(itemListaOrganogramasParametro.valor.toLong())) {
        imprimir "itemListaOrganogramasParametro : " + itemListaOrganogramasParametro.valor
        listaOrganograma << itemListaOrganogramasParametro.valor
      }
    }
  }
}
imprimir "listaOrganograma : " + listaOrganograma

imprimir "... Finalizado a busca dos dados. Resultado - Nome da entidade : ${nomeEntidadeOrigem},  CNPJ da entidade : ${cnpjEntidadeOrigem}"

def primeiroDia = primeiroDiaCompetenciaFormatoAnoMesDia(competencia).formatar('yyyy-MM-dd')
def ultimoDia = ultimoDiaCompetenciaFormatoAnoMesDia(competencia).formatar('yyyy-MM-dd')
def filtroFolha = "operacao != 'REMOVER' and (competencia >= " + primeiroDia + " and  competencia <= " + ultimoDia + ")"
def exist = false

imprimir "filtroFolha : " + filtroFolha

contadorFuncionario = 0
contadorIncosistencia = 0
fonte.folha.buscarTodos(criterio: filtroFolha, ordenacao: "matriculaId, competencia desc").each { item ->
  matriculaId = item.matriculaId
  
  imprimir "Iniciando busca de dados do funcinário ${matriculaId} com base nos organogramas cadastrado na Configuração da Integração Contábil"
  campos = "idOrigem, organogramaId, pessoaId, matricula, matriculaId, camposAdicionais(padrao(situacao_profissional, local_exercicio, categoria_profissional, tipo_categoria)), rendimentoMensal, horasSemana"
  filtroFuncionario = Criterio.onde("organogramaId").contidoEm(listaOrganograma, [delimitador: '']).e(Criterio.grupo(Criterio.onde("idOrigem").igual(matriculaId).ou("id").igual(matriculaId)))
  imprimir "filtroFuncionario : " + filtroFuncionario
  
  fonte.funcionario.buscarTodos(campos: campos, criterio: filtroFuncionario).each() { itemFuncionario ->    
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
      cpf = itemPessoa.cpf
    }
    
    imprimir "Atribuindo valores aos campos para a matricula ${itemFuncionario.numero} - ${itemFuncionario.contrato}"
    def campo = [
      nomeEntidadeOrigem              : nomeEntidadeOrigem ?: null,
      cnpjEntidadeOrigem              : cnpjEntidadeOrigem ?: null,
      ano                             : competencia.formatar('yyyy').toInteger(),
      mes                             : competencia.formatar('MM').toInteger(),
      matricula                       : numeroMatricula + numeroContrato,
      nome                            : nome ?: null,
      cpf                             : cpf ?: null,
      codigoLocalExercicio            : itemFuncionario.camposAdicionais.padrao[localExercicioCodigo].descricao ?: null,
      descricaoLocalExercicio         : itemFuncionario.camposAdicionais.padrao[localExercicioDescricao].descricao ?: null,
      tipoCategoriaFuncionario        : itemFuncionario.camposAdicionais.padrao[tipoCategoria].valor ?: null,
      descricaoTipoCategoria          : itemFuncionario.camposAdicionais.padrao[tipoCategoria].descricao ?: null,
      codigoCategoriaProfissional     : itemFuncionario.camposAdicionais.padrao[categoriaProfissional].valor ?: null,
      descricacaoCategoriaProfissional: itemFuncionario.camposAdicionais.padrao[categoriaProfissional].descricao ?: null,
      codigoSituacaoProfissional      : itemFuncionario.camposAdicionais.padrao[situacaoProfissional].valor ?: null,
      descricacaoSituacaoProfissional : itemFuncionario.camposAdicionais.padrao[situacaoProfissional].descricao ?: null,
      cargaHorariaSemanal             : itemFuncionario.horasSemana == 0 ? null : itemFuncionario.horasSemana,
      valor                           : itemFuncionario.rendimentoMensal == BigDecimal.ZERO ? null : itemFuncionario.rendimentoMensal,
    ]
    imprimir "Finalizando a atribuição dos valores aos campos"
    
    nomeEntidadeOrigem = validarDados(itemFuncionario, campo.nomeEntidadeOrigem, "Nome entidade origem")
    cnpjEntidadeOrigem = validarDados(itemFuncionario, campo.cnpjEntidadeOrigem, "CNPJ entidade origem")
    ano = validarDados(itemFuncionario, campo.ano, "Exercício de referência")
    mes = validarDados(itemFuncionario, campo.mes, "Mês de referência")
    matricula = validarDados(itemFuncionario, campo.matricula, "Contrato da matrícula")
    nome = validarDados(itemFuncionario, campo.nome, "Nome")
    cpf = validarDados(itemFuncionario, campo.cpf, "CPF")
    codigoLocalExercicio = validarDados(itemFuncionario, campo.codigoLocalExercicio, "Campo adicional - Código do Local de Exercício")
    descricaoLocalExercicio = validarDados(itemFuncionario, campo.descricaoLocalExercicio, "Campo adicional - Descrição do Local de Exercício")
    tipoCategoriaFuncionario = validarDados(itemFuncionario, campo.tipoCategoriaFuncionario, "Campo adicional - Tipo Categoria")
    descricaoTipoCategoria = validarDados(itemFuncionario, campo.descricaoTipoCategoria, "Campo adicional - Descrição do tipo categoria")
    codigoCategoriaProfissional = validarDados(itemFuncionario, campo.codigoCategoriaProfissional, "Campo adicional - Código da Categoria Profissional")
    descricacaoCategoriaProfissional = validarDados(itemFuncionario, campo.descricacaoCategoriaProfissional, "Campo adicional - Descrição da Categoria Profissional")
    codigoSituacaoProfissional = validarDados(itemFuncionario, campo.codigoSituacaoProfissional, "Campo adicional - Código da Situação Profissional")
    descricacaoSituacaoProfissional = validarDados(itemFuncionario, campo.descricacaoSituacaoProfissional, "Campo adicional - Descrição da Situação Profissional")
    cargaHorariaSemanal = validarDados(itemFuncionario, campo.cargaHorariaSemanal, "Carga Horária Semanal")
    valor = validarDados(itemFuncionario, campo.valor, "Salário Base")
    
    if(nomeEntidadeOrigem && cnpjEntidadeOrigem && ano && mes && matricula && nome && cpf && codigoLocalExercicio && descricaoLocalExercicio && tipoCategoriaFuncionario && descricaoTipoCategoria && 
       codigoCategoriaProfissional && descricacaoCategoriaProfissional && codigoSituacaoProfissional && descricacaoSituacaoProfissional && cargaHorariaSemanal && valor){
      imprimir "Adicionado a matrícula ${matricula}: ${nome} no arquivo de envio"
      addDadosCSV(nomeEntidadeOrigem)
      addDadosCSV(cnpjEntidadeOrigem)
      addDadosCSV(ano)
      addDadosCSV(mes)
      addDadosCSV(matricula)
      addDadosCSV(nome)
      addDadosCSV(cpf)
      addDadosCSV(codigoLocalExercicio)
      addDadosCSV(descricaoLocalExercicio)
      addDadosCSV(tipoCategoriaFuncionario)
      addDadosCSV(descricaoTipoCategoria)
      addDadosCSV(codigoCategoriaProfissional)
      addDadosCSV(descricacaoCategoriaProfissional)
      addDadosCSV(codigoSituacaoProfissional)
      addDadosCSV(descricacaoSituacaoProfissional)
      addDadosCSV(cargaHorariaSemanal)
      addDadosCSV(valor, false, true)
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
  
  if (addNovaLinha)
  dadosCsv.novaLinha()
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
  
  def param = [
    authorization: AUTHORIZATION,
    arquivo      : dadosCsv,
    json         : paramtrosJson,
    url          : URL_POST
  ]
  
  servico = Http.servico(param.url).cabecalho('Authorization', param.authorization)
  formulario = servico.criarFormularioMultipart().parametro("dados", param.arquivo, Http.TEXTO).parametro("parametros", param.json, Http.JSON)
  resposta = formulario.POST() 
  
  if (resposta.sucesso()) {
    imprimir "Arquivo do SIOPE enviado com sucesso"
  } else {
    imprimir "Arquivo do SIOPE não foi enviado com sucesso, pois não foi possível importar os dados no sistema Contábil"
  }
}

messagemFinal = contadorIncosistencia > 0 ? " com inconsistência." : "."
imprimir "Finalizado o SCRIPT de envio de dados ao SIOPE${messagemFinal}"
