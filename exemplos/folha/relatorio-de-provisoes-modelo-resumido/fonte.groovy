//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  tipoDeProvisao            : Esquema.caracter,
  agrupadoresBases          : Esquema.lista(Esquema.objeto([
    provisaoClassificacaoAgrupador: Esquema.caracter,
    saldoAnterior                 : Esquema.numero,
    valorProvisao                 : Esquema.numero,
    valorAjustePositivo           : Esquema.numero,
    valorAjusteNegativo           : Esquema.numero,
    valorBaixa                    : Esquema.numero,
    saldoAtual                    : Esquema.numero,
    bases                         : Esquema.lista(Esquema.objeto([
      descricao          : Esquema.caracter,
      valorProvisao      : Esquema.numero,
      valorAjustePositivo: Esquema.numero,
      valorAjusteNegativo: Esquema.numero,
      valorBaixa         : Esquema.numero
      
    ]))
  ])),
  agrupadoresEncargos       : Esquema.lista(Esquema.objeto([
    classificacao           : Esquema.caracter,
    saldoAnteriorTotal      : Esquema.numero,
    valorProvisaoTotal      : Esquema.numero,
    valorAjustePositivoTotal: Esquema.numero,
    valorAjusteNegativoTotal: Esquema.numero,
    valorBaixaTotal         : Esquema.numero,
    saldoAtualTotal         : Esquema.numero,
    encargos                : Esquema.lista(Esquema.objeto([
      encargo            : Esquema.caracter,
      saldoAnterior      : Esquema.numero,
      valorProvisao      : Esquema.numero,
      valorAjustePositivo: Esquema.numero,
      valorAjusteNegativo: Esquema.numero,
      valorBaixa         : Esquema.numero,
      saldoAtual         : Esquema.numero
    ]))
  ])),
  saldoAnterior             : Esquema.numero,
  valorProvisao             : Esquema.numero,
  valorAjustePositivo       : Esquema.numero,
  valorAjusteNegativo       : Esquema.numero,
  valorBaixa                : Esquema.numero,
  saldoAtual                : Esquema.numero,
  saldoAnteriorEncargo      : Esquema.numero,
  valorProvisaoEncargo      : Esquema.numero,
  valorAjustePositivoEncargo: Esquema.numero,
  valorAjusteNegativoEncargo: Esquema.numero,
  valorBaixaEncargo         : Esquema.numero,
  saldoAtualEncargo         : Esquema.numero,
  organograma				  : Esquema.caracter,
  grupoFuncional			  : Esquema.caracter,
  entidadeContabil		  : Esquema.caracter,
  cnpjEntidadeContab		  : Esquema.caracter
]

// -------------------------- Parâmetro de Matrículas -----------------------
if (parametros.matriculaSelecao.selecionados.size() > 0) {
  matriculaSelecao = ("" + parametros.matriculaSelecao.selecionados).substituir("[", "").substituir("]", "")
} else {
  matriculaSelecao = nulo
}

// -------------------------- Parâmetro seleção avançada de Matrículas -----------------------
if (parametros.selecaoAvancadaMatricula.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancadaMatricula.selecionados).substituir("[", "").substituir("]", "");
  filtroSelecaoAvancada = "id in ($selecaoId)"
} else {
  filtroSelecaoAvancada = ''
}

// -------------------------- Parâmetro de provisão -----------------------
tipoProv = []
parametros.tipoProv.selecionados.each() { item ->
  tipoProv << item.valor
}

// -------------------------- Parâmetro Competência --------------------------
competenciaYM = parametros.competenciaFiltro.valor.toString()

// -------------------------- Fontes de Dados Utilizadas ----------------------
fonte = Dados.dinamico.v2.novo(esquema)
FontesIntegracao = Dados.'folha-integracao'.v1
fonteProvisao = Dados.folha.v2.provisao 
fonteMatricula = Dados.pessoal.v2.matriculas

// -------------------------- Parâmetro de entidade contábil ----------------------
def IntegracaoService = importar('integracao_contabil_service').inicializar(FontesIntegracao)
configuracaoIntegracaoId = parametros.entidadeContab.selecionado.toString()

classificacao = 'ESCRITURACAO'
filtroIntegracaoContabil = "id = ${configuracaoIntegracaoId} and tipoDespesa = '${classificacao}'"

configuracaoIntegracaoContabil = Dados.folha.v2.configuracaoIntegracaoContabil.busca(campos: "id, nomeEntidade, cnpjEntidade, exercicio, organogramasId, eventosId", criterio: filtroIntegracaoContabil, primeiro: true)

//imprimir "configuracaoIntegracaoId: " + configuracaoIntegracaoId
//imprimir "configuracaoIntegracaoContabil.organogramasId: " + configuracaoIntegracaoContabil.organogramasId

entidadeContabil = configuracaoIntegracaoContabil.nomeEntidade
cnpjEntidadeContab = configuracaoIntegracaoContabil.cnpjEntidade

// -------------------------- MAPA DOS GRUPO DE BASE ----------------------
def FERIAS = [
  provisaoClassificacaoAgrupador: "FERIAS",
  saldoAnterior                 : 0.00,
  valorProvisao                 : 0.00,
  valorAjustePositivo           : 0.00,
  valorAjusteNegativo           : 0.00,
  valorBaixa                    : 0.00,
  saldoAtual                    : 0.00,
  bases                         : [],
  basesAux                      : [:]
]

def UM_TERCO_FERIAS = [
  provisaoClassificacaoAgrupador: "UM_TERCO_FERIAS",
  saldoAnterior                 : 0.00,
  valorProvisao                 : 0.00,
  valorAjustePositivo           : 0.00,
  valorAjusteNegativo           : 0.00,
  valorBaixa                    : 0.00,
  saldoAtual                    : 0.00,
  bases                         : [],
  basesAux                      : [:]
]

def MEDIA_VANTAGEM_FERIAS = [
  provisaoClassificacaoAgrupador: "MEDIA_VANTAGEM_FERIAS",
  saldoAnterior                 : 0.00,
  valorProvisao                 : 0.00,
  valorAjustePositivo           : 0.00,
  valorAjusteNegativo           : 0.00,
  valorBaixa                    : 0.00,
  saldoAtual                    : 0.00,
  bases                         : [],
  basesAux                      : [:]
]

def DECIMO_TERCEIRO = [
  provisaoClassificacaoAgrupador: "DECIMO_TERCEIRO",
  saldoAnterior                 : 0.00,
  valorProvisao                 : 0.00,
  valorAjustePositivo           : 0.00,
  valorAjusteNegativo           : 0.00,
  valorBaixa                    : 0.00,
  saldoAtual                    : 0.00,
  bases                         : [],
  basesAux                      : [:]
]

def MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO = [
  provisaoClassificacaoAgrupador: "MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO",
  saldoAnterior                 : 0.00,
  valorProvisao                 : 0.00,
  valorAjustePositivo           : 0.00,
  valorAjusteNegativo           : 0.00,
  valorBaixa                    : 0.00,
  saldoAtual                    : 0.00,
  bases                         : [],
  basesAux                      : [:]
]

// --------------------------- Critério provisão --------------------------------
criterioProvisao = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('competencia').igual(competenciaYM)
.e("matricula.organograma.id").contidoEm(configuracaoIntegracaoContabil.organogramasId)

imprimir 'criterioProvisao ' + criterioProvisao

//Percorrer fontes
campos = "configuracao(id, dataInicial, tipoProvisionamentoFerias, tipoProvisionamentoDecimoTerceiro), matricula(codigoMatricula(numero, contrato, digitoVerificador), pessoa(id, nome, cpf, dataNascimento, sexo), id, tipo, dataInicioContrato, situacao, inicioVigencia, rendimentoMensal), totalBase(id, saldoAnterior, valorProvisao, valorAjustePositivo, valorAjusteNegativo, valorBaixa, saldoAtual), totalEncargo(id, saldoAnterior, valorProvisao, valorAjustePositivo, valorAjusteNegativo, valorBaixa, saldoAtual), periodoAquisitivo(id, situacao, dataInicial, dataFinal, competenciaFechamentoProvisao), periodoAquisitivoDecimoTerceiro(id, situacao, dataInicial, dataFinal, competenciaFechamentoProvisao), agrupadoresBases(bases(descricao, valorProvisao, valorAjustePositivo, valorAjusteNegativo, valorBaixa), provisaoClassificacaoAgrupador, saldoAnterior, valorProvisao, valorAjustePositivo, valorAjusteNegativo, valorBaixa, saldoAtual), encargos(id, classificacao, saldoAnterior, valorProvisao, valorAjustePositivo, valorAjusteNegativo, valorBaixa, saldoAtual), id, competencia, tipoProvisao, valorDecimoTerceiroAdiantado, valorDecimoTerceiroDescontadoAdiantamento"
dadosProvisao = fonteProvisao.busca(campos: campos, criterio: criterioProvisao, parametros: [selecaoAvancada: filtroSelecaoAvancada], ordenacao: "tipoProvisao desc").collect { it }
secretaria = ''
contadorMatricula = 0
for (provisaoTipo in tipoProv) {
  tipoDeProvisao = ""
  def agrupadoresBases = [];
  def agrupadoresEncargos = [];
  def agrupadoresEncargosMap = [:];
  
  def TOTALIZADOR = [
    saldoAnterior      : 0.00,
    valorProvisao      : 0.00,
    valorAjustePositivo: 0.00,
    valorAjusteNegativo: 0.00,
    valorBaixa         : 0.00,
    saldoAtual         : 0.00,
  ]
  
  def TOTALIZADOR_ENCARGO = [
    saldoAnterior      : 0.00,
    valorProvisao      : 0.00,
    valorAjustePositivo: 0.00,
    valorAjusteNegativo: 0.00,
    valorBaixa         : 0.00,
    saldoAtual         : 0.00,
  ]
  
  def dadosEncontrado = dadosProvisao.findAll { it -> it.tipoProvisao == provisaoTipo }
  
  if (!dadosEncontrado) continue
  
  dadosEncontrado.each { itemProvisao ->
    contadorMatricula += 1
    imprimir "Id da Matrícula: " + itemProvisao.matricula.id
    // --------------------------- Pecorrer Grupo funcional e organograma --------------------------------
    criterioMatricula = Criterio.onde('id').igual(itemProvisao.matricula.id)
    fonteMatricula.busca(campos: "organograma(descricao), grupoFuncional(descricao)", criterio: criterioMatricula).each { matricula ->
      organograma = matricula.organograma.descricao
      grupoFuncional = matricula.grupoFuncional.descricao
    }
    
    itemProvisao.agrupadoresBases.each { valorAgrupador ->
      if (valorAgrupador.provisaoClassificacaoAgrupador == "FERIAS") {
        FERIAS.saldoAnterior += valorAgrupador.saldoAnterior
        FERIAS.valorProvisao += valorAgrupador.valorProvisao
        FERIAS.valorAjustePositivo += valorAgrupador.valorAjustePositivo
        FERIAS.valorAjusteNegativo += valorAgrupador.valorAjusteNegativo
        FERIAS.valorBaixa += valorAgrupador.valorBaixa
        FERIAS.saldoAtual += valorAgrupador.saldoAtual
        addMapEventosBases(FERIAS.basesAux, "FERIAS", valorAgrupador.bases)
      }
      
      if (valorAgrupador.provisaoClassificacaoAgrupador == "UM_TERCO_FERIAS") {
        UM_TERCO_FERIAS.saldoAnterior += valorAgrupador.saldoAnterior
        UM_TERCO_FERIAS.valorProvisao += valorAgrupador.valorProvisao
        UM_TERCO_FERIAS.valorAjustePositivo += valorAgrupador.valorAjustePositivo
        UM_TERCO_FERIAS.valorAjusteNegativo += valorAgrupador.valorAjusteNegativo
        UM_TERCO_FERIAS.valorBaixa += valorAgrupador.valorBaixa
        UM_TERCO_FERIAS.saldoAtual += valorAgrupador.saldoAtual
        valorAgrupador.bases.each { itBase ->
          UM_TERCO_FERIAS.bases << itBase
        }
      }
      
      if (valorAgrupador.provisaoClassificacaoAgrupador == "MEDIA_VANTAGEM_FERIAS") {
        MEDIA_VANTAGEM_FERIAS.saldoAnterior += valorAgrupador.saldoAnterior
        MEDIA_VANTAGEM_FERIAS.valorProvisao += valorAgrupador.valorProvisao
        MEDIA_VANTAGEM_FERIAS.valorAjustePositivo += valorAgrupador.valorAjustePositivo
        MEDIA_VANTAGEM_FERIAS.valorAjusteNegativo += valorAgrupador.valorAjusteNegativo
        MEDIA_VANTAGEM_FERIAS.valorBaixa += valorAgrupador.valorBaixa
        MEDIA_VANTAGEM_FERIAS.saldoAtual += valorAgrupador.saldoAtual
        MEDIA_VANTAGEM_FERIAS.bases.addAll(valorAgrupador.bases)
        valorAgrupador.bases.each { itBase ->
          MEDIA_VANTAGEM_FERIAS.bases << itBase
        }
      }
      
      if (valorAgrupador.provisaoClassificacaoAgrupador == "DECIMO_TERCEIRO") {
        DECIMO_TERCEIRO.saldoAnterior += valorAgrupador.saldoAnterior
        DECIMO_TERCEIRO.valorProvisao += valorAgrupador.valorProvisao
        DECIMO_TERCEIRO.valorAjustePositivo += valorAgrupador.valorAjustePositivo
        DECIMO_TERCEIRO.valorAjusteNegativo += valorAgrupador.valorAjusteNegativo
        DECIMO_TERCEIRO.valorBaixa += valorAgrupador.valorBaixa
        DECIMO_TERCEIRO.saldoAtual += valorAgrupador.saldoAtual
        valorAgrupador.bases.each { itBase ->
          DECIMO_TERCEIRO.bases << itBase
        }
      }
      
      if (valorAgrupador.provisaoClassificacaoAgrupador == "MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO") {
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.saldoAnterior += valorAgrupador.saldoAnterior
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.valorProvisao += valorAgrupador.valorProvisao
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.valorAjustePositivo += valorAgrupador.valorAjustePositivo
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.valorAjusteNegativo += valorAgrupador.valorAjusteNegativo
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.valorBaixa += valorAgrupador.valorBaixa
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.saldoAtual += valorAgrupador.saldoAtual
        valorAgrupador.bases.each { itBase ->
          MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.bases << itBase
        }
      }
    }
    
    // -------------------------- Monta agrupadores de Encargos ----------------------
    itemProvisao.encargos.each { valorAgrupador ->
      def objeto = [
        classificacao           : valorAgrupador.$classificacao.get("descricao"),
        saldoAnteriorTotal      : valorAgrupador.saldoAnterior.total,
        valorProvisaoTotal      : valorAgrupador.valorProvisao.total,
        valorAjustePositivoTotal: valorAgrupador.valorAjustePositivo.total,
        valorAjusteNegativoTotal: valorAgrupador.valorAjusteNegativo.total,
        valorBaixaTotal         : valorAgrupador.valorBaixa.total,
        saldoAtualTotal         : valorAgrupador.saldoAtual.total,
        encargos                : []
      ]
      
      def classificacaoValorAgrupador = valorAgrupador.$classificacao.get("valor")
      if (agrupadoresEncargosMap[(classificacaoValorAgrupador.toString())] == null) {
        agrupadoresEncargosMap << [(classificacaoValorAgrupador.toString()): objeto]
      } else {
        def objetoEncontrado = agrupadoresEncargosMap[(classificacaoValorAgrupador.toString())];
        def objetoNovo = [
          classificacao           : objetoEncontrado.classificacao,
          saldoAnteriorTotal      : objetoEncontrado.saldoAnteriorTotal + objeto.saldoAnteriorTotal,
          valorProvisaoTotal      : objetoEncontrado.valorProvisaoTotal + objeto.valorProvisaoTotal,
          valorAjustePositivoTotal: objetoEncontrado.valorAjustePositivoTotal + objeto.valorAjustePositivoTotal,
          valorAjusteNegativoTotal: objetoEncontrado.valorAjusteNegativoTotal + objeto.valorAjusteNegativoTotal,
          valorBaixaTotal         : objetoEncontrado.valorBaixaTotal + objeto.valorBaixaTotal,
          saldoAtualTotal         : objetoEncontrado.saldoAtualTotal + objeto.saldoAtualTotal,
          encargos                : []
        ]
        agrupadoresEncargosMap[(classificacaoValorAgrupador.toString())] << objetoNovo
      }
    }
  }
  imprimir "Quantidade de Matrículas: " + contadorMatricula
  
  if (provisaoTipo == "FERIAS") {
    FERIAS.basesAux.each { chave, valor ->
      for (itSubTipo in valor) {
        if (!itSubTipo)
        continue;
        FERIAS.bases << itSubTipo
      }
    }
    
    agrupadoresBases = [FERIAS, UM_TERCO_FERIAS, MEDIA_VANTAGEM_FERIAS]
    agrupadoresBases.each { it ->
      if (it.valorBaixa == 0 && it.valorProvisao == 0 || (it.valorBaixa == null && it.valorProvisao == null)){
        return
      }else{
        
        TOTALIZADOR.saldoAnterior += it.saldoAnterior
        TOTALIZADOR.valorProvisao += it.valorProvisao
        TOTALIZADOR.valorAjustePositivo += it.valorAjustePositivo
        TOTALIZADOR.valorAjusteNegativo += it.valorAjusteNegativo
        TOTALIZADOR.valorBaixa += it.valorBaixa
        TOTALIZADOR.saldoAtual += it.saldoAtual
      }
    }
    
    agrupadoresEncargosMap.each { chave, valor ->
      
      if (valor.valorBaixaTotal == 0 && valor.valorProvisaoTotal == 0 || (valor.valorBaixaTotal == null && valor.valorProvisaoTotal == null)){
        return
      }else{     
        agrupadoresEncargos << valor
        TOTALIZADOR_ENCARGO.saldoAnterior += valor.saldoAnteriorTotal
        TOTALIZADOR_ENCARGO.valorProvisao += valor.valorProvisaoTotal
        TOTALIZADOR_ENCARGO.valorAjustePositivo += valor.valorAjustePositivoTotal
        TOTALIZADOR_ENCARGO.valorAjusteNegativo += valor.valorAjusteNegativoTotal
        TOTALIZADOR_ENCARGO.valorBaixa += valor.valorBaixaTotal
        TOTALIZADOR_ENCARGO.saldoAtual += valor.saldoAtualTotal
      }
    }
  }
  
  if (provisaoTipo == "DECIMO_TERCEIRO") {
    agrupadoresBases = [DECIMO_TERCEIRO, MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO]
    agrupadoresBases.each { it ->
      if (it.valorBaixa == 0 && it.valorProvisao == 0 || (it.valorBaixa == null && it.valorProvisao == null)){
        return
      }else{
        
        TOTALIZADOR.saldoAnterior += it.saldoAnterior
        TOTALIZADOR.valorProvisao += it.valorProvisao
        TOTALIZADOR.valorAjustePositivo += it.valorAjustePositivo
        TOTALIZADOR.valorAjusteNegativo += it.valorAjusteNegativo
        TOTALIZADOR.valorBaixa += it.valorBaixa
        TOTALIZADOR.saldoAtual += it.saldoAtual
      }
    }
    
    agrupadoresEncargosMap.each { chave, valor ->
      if (valor.valorBaixaTotal == 0 && valor.valorProvisaoTotal == 0 || (valor.valorBaixaTotal == null && valor.valorProvisaoTotal == null)){
        return
      }else{
        agrupadoresEncargos << valor
        TOTALIZADOR_ENCARGO.saldoAnterior += valor.saldoAnteriorTotal
        TOTALIZADOR_ENCARGO.valorProvisao += valor.valorProvisaoTotal
        TOTALIZADOR_ENCARGO.valorAjustePositivo += valor.valorAjustePositivoTotal
        TOTALIZADOR_ENCARGO.valorAjusteNegativo += valor.valorAjusteNegativoTotal
        TOTALIZADOR_ENCARGO.valorBaixa += valor.valorBaixaTotal
        TOTALIZADOR_ENCARGO.saldoAtual += valor.saldoAtualTotal
      }
    }
  }
  
  fonte.inserirLinha(
    tipoDeProvisao: provisaoTipo,
    agrupadoresBases: agrupadoresBases,
    agrupadoresEncargos: agrupadoresEncargos,
    organograma: organograma,
    grupoFuncional: grupoFuncional,
    entidadeContabil		  : entidadeContabil,
    cnpjEntidadeContab		  : cnpjEntidadeContab,
    saldoAnterior: TOTALIZADOR['saldoAnterior'],
    valorProvisao: TOTALIZADOR['valorProvisao'],
    valorAjustePositivo: TOTALIZADOR['valorAjustePositivo'],
    valorAjusteNegativo: TOTALIZADOR['valorAjusteNegativo'],
    valorBaixa: TOTALIZADOR['valorBaixa'],
    saldoAtual: TOTALIZADOR['saldoAtual'],
    saldoAnteriorEncargo: TOTALIZADOR_ENCARGO['saldoAnterior'],
    valorProvisaoEncargo: TOTALIZADOR_ENCARGO['valorProvisao'],
    valorAjustePositivoEncargo: TOTALIZADOR_ENCARGO['valorAjustePositivo'],
    valorAjusteNegativoEncargo: TOTALIZADOR_ENCARGO['valorAjusteNegativo'],
    valorBaixaEncargo: TOTALIZADOR_ENCARGO['valorBaixa'],
    saldoAtualEncargo: TOTALIZADOR_ENCARGO['saldoAtual'],
  )
  
}

def addMapEventosBases(map, agrupador = "", listaBase) {
  listaBase.each { base ->
    def objeto = [
      agrupador          : agrupador,
      descricao          : base.descricao,
      valorProvisao      : base.valorProvisao,
      valorAjustePositivo: base.valorAjustePositivo,
      valorAjusteNegativo: base.valorAjusteNegativo,
      valorBaixa         : base.valorBaixa
    ]
    def descricaoBase = base.descricao
    if (map[(descricaoBase.toString())] == null) {
      map << [(descricaoBase.toString()): objeto]
    } else {
      def objetoEncontrado = map[(descricaoBase.toString())];
      
      def objetoNovo = [
        agrupador          : objetoEncontrado.agrupador,
        descricao          : objetoEncontrado.descricao,
        valorProvisao      : objetoEncontrado.valorProvisao + objeto.valorProvisao,
        valorAjustePositivo: objetoEncontrado.valorAjustePositivo + objeto.valorAjustePositivo,
        valorAjusteNegativo: objetoEncontrado.valorAjusteNegativo + objeto.valorAjusteNegativo,
        valorBaixa         : objetoEncontrado.valorBaixa + objeto.valorBaixa
      ]
      
      map[(descricaoBase.toString())] << objetoNovo
    }
  }
}


//Retorno dos dados
retornar fonte