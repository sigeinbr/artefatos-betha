//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  tipoDeProvisao            : Esquema.caracter,
  codigoMatricula			: Esquema.caracter,
  nomePessoa				: Esquema.caracter,
  dataInicioContrato		: Esquema.caracter,
  tipoMatricula				: Esquema.caracter,
  periodoAquisitivo			: Esquema.caracter,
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
def matriculaSelecao = parametros.matriculaSelecao.selecionados?.join(", ") ?: null

// -------------------------- Parâmetro seleção avançada de Matrículas -----------------------
def filtroSelecaoAvancada = parametros.selecaoAvancadaMatricula.selecionados ? 
  "id in (${parametros.selecaoAvancadaMatricula.selecionados.join(", ")})" : ''

// -------------------------- Parâmetro de provisão -----------------------
def tipoProv = parametros.tipoProv.selecionados.collect { it.valor }


// -------------------------- Parâmetro Competência --------------------------
competenciaYM = parametros.competenciaFiltro.valor.toString()

// -------------------------- Fontes de Dados Utilizadas ----------------------
fonte = Dados.dinamico.v2.novo(esquema)
FontesIntegracao = Dados.'folha-integracao'.v1
fonteProvisao = Dados.folha.v2.provisao 
fonteMatricula = Dados.pessoal.v2.matriculas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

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



// --------------------------- Critério provisão --------------------------------
criterioProvisao = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('competencia').igual(competenciaYM)
.e("matricula.organograma.id").contidoEm(configuracaoIntegracaoContabil.organogramasId)

imprimir 'criterioProvisao: ' + criterioProvisao

//Percorrer fontes
campos = "configuracao(id, dataInicial, tipoProvisionamentoFerias, tipoProvisionamentoDecimoTerceiro), matricula(codigoMatricula(numero, contrato, digitoVerificador), pessoa(id, nome, cpf, dataNascimento, sexo), id, tipo, dataInicioContrato, situacao, inicioVigencia, rendimentoMensal), totalBase(id, saldoAnterior, valorProvisao, valorAjustePositivo, valorAjusteNegativo, valorBaixa, saldoAtual), totalEncargo(id, saldoAnterior, valorProvisao, valorAjustePositivo, valorAjusteNegativo, valorBaixa, saldoAtual), periodoAquisitivo(id, situacao, dataInicial, dataFinal, competenciaFechamentoProvisao), periodoAquisitivoDecimoTerceiro(id, situacao, dataInicial, dataFinal, competenciaFechamentoProvisao), agrupadoresBases(bases(descricao, valorProvisao, valorAjustePositivo, valorAjusteNegativo, valorBaixa), provisaoClassificacaoAgrupador, saldoAnterior, valorProvisao, valorAjustePositivo, valorAjusteNegativo, valorBaixa, saldoAtual), encargos(id, classificacao, saldoAnterior, valorProvisao, valorAjustePositivo, valorAjusteNegativo, valorBaixa, saldoAtual), id, competencia, tipoProvisao, valorDecimoTerceiroAdiantado, valorDecimoTerceiroDescontadoAdiantamento"
dadosProvisao = fonteProvisao.busca(campos: campos, criterio: criterioProvisao, parametros: [selecaoAvancada: filtroSelecaoAvancada], ordenacao: "id,tipoProvisao asc").collect { it }
secretaria = ''
contadorMatricula = 0

for (provisaoTipo in tipoProv) {
  
  // ------------------------- MAPA DOS GRUPO DE BASE ----------------------
  tipoDeProvisao = ""
  /*def agrupadoresBases = [];
  def agrupadoresEncargos = [];
  def agrupadoresEncargosMap = [:];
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
  ]*/
  
  def dadosEncontrado = dadosProvisao.findAll { it -> it.tipoProvisao == provisaoTipo }
  
  if (!dadosEncontrado) continue
  
  dadosEncontrado.each { itemProvisao ->
    
    def agrupadoresBases = [];
    def agrupadoresEncargos = [];
    def agrupadoresEncargosMap = [:];
    
    def FERIAS = [
      provisaoClassificacaoAgrupador: "FERIAS",
      saldoAnterior                 : 0.00,
      valorProvisao                 : 0.00,
      valorAjustePositivo           : 0.00,
      valorAjusteNegativo           : 0.00,
      valorBaixa                    : 0.00,
      saldoAtual                    : 0.00,
      bases                         : []
    ]
    
    def UM_TERCO_FERIAS = [
      provisaoClassificacaoAgrupador: "UM_TERCO_FERIAS",
      saldoAnterior                 : 0.00,
      valorProvisao                 : 0.00,
      valorAjustePositivo           : 0.00,
      valorAjusteNegativo           : 0.00,
      valorBaixa                    : 0.00,
      saldoAtual                    : 0.00,
      bases                         : []
    ]
    
    def MEDIA_VANTAGEM_FERIAS = [
      provisaoClassificacaoAgrupador: "MEDIA_VANTAGEM_FERIAS",
      saldoAnterior                 : 0.00,
      valorProvisao                 : 0.00,
      valorAjustePositivo           : 0.00,
      valorAjusteNegativo           : 0.00,
      valorBaixa                    : 0.00,
      saldoAtual                    : 0.00,
      bases                         : []
    ]
    
    def DECIMO_TERCEIRO = [
      provisaoClassificacaoAgrupador: "DECIMO_TERCEIRO",
      saldoAnterior                 : 0.00,
      valorProvisao                 : 0.00,
      valorAjustePositivo           : 0.00,
      valorAjusteNegativo           : 0.00,
      valorBaixa                    : 0.00,
      saldoAtual                    : 0.00,
      bases                         : []
    ]
    
    def MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO = [
      provisaoClassificacaoAgrupador: "MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO",
      saldoAnterior                 : 0.00,
      valorProvisao                 : 0.00,
      valorAjustePositivo           : 0.00,
      valorAjusteNegativo           : 0.00,
      valorBaixa                    : 0.00,
      saldoAtual                    : 0.00,
      bases                         : []
    ]
    
    contadorMatricula += 1
    //imprimir "Id da Matrícula: " + itemProvisao.matricula.id
    // --------------------------- Pecorrer Grupo funcional e organograma --------------------------------
    criterioMatricula = Criterio.onde('id').igual(itemProvisao.matricula.id)
    fonteMatricula.busca(campos: "codigoMatricula(numero, contrato, digitoVerificador), pessoa(id, nome),organograma(descricao), grupoFuncional(descricao),tipo,dataInicioContrato", criterio: criterioMatricula).each { matricula ->
      organograma = matricula.organograma.descricao
      grupoFuncional = matricula.grupoFuncional.descricao
      nomeSocial = getNomeSocial(matricula.pessoa.id)
      nomePessoa = matricula.pessoa.nome
      codigoMatricula = "${matricula.codigoMatricula.numero}" + 
        (matricula.codigoMatricula.contrato ? " / ${matricula.codigoMatricula.contrato}" : "")    
      tipoMatricula = Caracteres.capitaliza(matricula.tipo)
      dataInicioContrato = matricula.dataInicioContrato.formatar('dd/MM/yyyy')
      
    }
    
    itemProvisao.agrupadoresBases.each { valorAgrupador ->
      if (valorAgrupador.provisaoClassificacaoAgrupador == "FERIAS") {
        FERIAS.saldoAnterior = valorAgrupador.saldoAnterior
        FERIAS.valorProvisao = valorAgrupador.valorProvisao
        FERIAS.valorAjustePositivo = valorAgrupador.valorAjustePositivo
        FERIAS.valorAjusteNegativo = valorAgrupador.valorAjusteNegativo
        FERIAS.valorBaixa = valorAgrupador.valorBaixa
        FERIAS.saldoAtual = valorAgrupador.saldoAtual
        FERIAS.bases = []
        //addMapEventosBases(FERIAS.basesAux, "FERIAS", valorAgrupador.bases)
        valorAgrupador.bases.each { itBase ->
          FERIAS.bases << itBase
        }
      }
      
      if (valorAgrupador.provisaoClassificacaoAgrupador == "UM_TERCO_FERIAS") {
        UM_TERCO_FERIAS.saldoAnterior = valorAgrupador.saldoAnterior
        UM_TERCO_FERIAS.valorProvisao = valorAgrupador.valorProvisao
        UM_TERCO_FERIAS.valorAjustePositivo = valorAgrupador.valorAjustePositivo
        UM_TERCO_FERIAS.valorAjusteNegativo = valorAgrupador.valorAjusteNegativo
        UM_TERCO_FERIAS.valorBaixa = valorAgrupador.valorBaixa
        UM_TERCO_FERIAS.saldoAtual = valorAgrupador.saldoAtual
        UM_TERCO_FERIAS.bases = []
        valorAgrupador.bases.each { itBase ->
          UM_TERCO_FERIAS.bases << itBase
        }
      }
      
      if (valorAgrupador.provisaoClassificacaoAgrupador == "MEDIA_VANTAGEM_FERIAS") {
        MEDIA_VANTAGEM_FERIAS.saldoAnterior = valorAgrupador.saldoAnterior
        MEDIA_VANTAGEM_FERIAS.valorProvisao = valorAgrupador.valorProvisao
        MEDIA_VANTAGEM_FERIAS.valorAjustePositivo = valorAgrupador.valorAjustePositivo
        MEDIA_VANTAGEM_FERIAS.valorAjusteNegativo = valorAgrupador.valorAjusteNegativo
        MEDIA_VANTAGEM_FERIAS.valorBaixa = valorAgrupador.valorBaixa
        MEDIA_VANTAGEM_FERIAS.saldoAtual = valorAgrupador.saldoAtual
        MEDIA_VANTAGEM_FERIAS.bases = []
        valorAgrupador.bases.each { itBase ->
          MEDIA_VANTAGEM_FERIAS.bases << itBase
        }
      }
      
      if (valorAgrupador.provisaoClassificacaoAgrupador == "DECIMO_TERCEIRO") {
        DECIMO_TERCEIRO.saldoAnterior = valorAgrupador.saldoAnterior
        DECIMO_TERCEIRO.valorProvisao = valorAgrupador.valorProvisao
        DECIMO_TERCEIRO.valorAjustePositivo = valorAgrupador.valorAjustePositivo
        DECIMO_TERCEIRO.valorAjusteNegativo = valorAgrupador.valorAjusteNegativo
        DECIMO_TERCEIRO.valorBaixa = valorAgrupador.valorBaixa
        DECIMO_TERCEIRO.saldoAtual = valorAgrupador.saldoAtual
        DECIMO_TERCEIRO.bases = []
        valorAgrupador.bases.each { itBase ->
          DECIMO_TERCEIRO.bases << itBase
        }
      }
      
      if (valorAgrupador.provisaoClassificacaoAgrupador == "MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO") {
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.saldoAnterior = valorAgrupador.saldoAnterior
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.valorProvisao = valorAgrupador.valorProvisao
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.valorAjustePositivo = valorAgrupador.valorAjustePositivo
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.valorAjusteNegativo = valorAgrupador.valorAjusteNegativo
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.valorBaixa = valorAgrupador.valorBaixa
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.saldoAtual = valorAgrupador.saldoAtual
        MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO.bases = []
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
      chave = [
        matricula: itemProvisao.matricula.id,
        classificacao: classificacaoValorAgrupador.toString(),
        periodo: (itemProvisao?.periodoAquisitivoDecimoTerceiro?.id > 0) ? itemProvisao?.periodoAquisitivoDecimoTerceiro?.id : itemProvisao?.periodoAquisitivo?.id
      ]
      if (!agrupadoresEncargosMap[chave]) {
        agrupadoresEncargosMap[chave] = objeto
      } else {
        agrupadoresEncargosMap[chave].classificacao     		=  objeto.classificacao
        agrupadoresEncargosMap[chave].saldoAnteriorTotal      += objeto.saldoAnteriorTotal
        agrupadoresEncargosMap[chave].valorProvisaoTotal      += objeto.valorProvisaoTotal
        agrupadoresEncargosMap[chave].valorAjustePositivoTotal+= objeto.valorAjustePositivoTotal
        agrupadoresEncargosMap[chave].valorAjusteNegativoTotal+= objeto.valorAjusteNegativoTotal
        agrupadoresEncargosMap[chave].valorBaixaTotal         += objeto.valorBaixaTotal 
        agrupadoresEncargosMap[chave].saldoAtualTotal         += objeto.saldoAtualTotal 
      }
    }  
    
    //imprimir "Quantidade de Matrículas: " + contadorMatricula
    
    // ------------------------- DEFINE TOTALIZADORES ----------------------
    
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
    
    
    if (provisaoTipo == "FERIAS") {
      
      periodoAquisitivo = "${itemProvisao.periodoAquisitivo.dataInicial.formatar('dd/MM/yyyy')} a ${itemProvisao.periodoAquisitivo.dataFinal.formatar('dd/MM/yyyy')}"
      /*FERIAS.basesAux.each { chave, valor ->
        for (itSubTipo in valor) {
          if (!itSubTipo)
          continue;
          FERIAS.bases << itSubTipo
        }
      }*/
      
      agrupadoresBases = [FERIAS, UM_TERCO_FERIAS, MEDIA_VANTAGEM_FERIAS]
      agrupadoresBases.each { it ->
        TOTALIZADOR.saldoAnterior += it.saldoAnterior
        TOTALIZADOR.valorProvisao += it.valorProvisao
        TOTALIZADOR.valorAjustePositivo += it.valorAjustePositivo
        TOTALIZADOR.valorAjusteNegativo += it.valorAjusteNegativo
        TOTALIZADOR.valorBaixa += it.valorBaixa
        TOTALIZADOR.saldoAtual += it.saldoAtual
      }
      
      if(!itemProvisao.encargos.isEmpty()){
        
        agrupadoresEncargos = []
        
        agrupadoresEncargosMap.each { chave, valor ->
          
          //agrupadoresEncargos = []
          agrupadoresEncargos << valor
          
          TOTALIZADOR_ENCARGO.saldoAnterior += valor.saldoAnteriorTotal
          TOTALIZADOR_ENCARGO.valorProvisao += valor.valorProvisaoTotal
          TOTALIZADOR_ENCARGO.valorAjustePositivo += valor.valorAjustePositivoTotal
          TOTALIZADOR_ENCARGO.valorAjusteNegativo += valor.valorAjusteNegativoTotal
          TOTALIZADOR_ENCARGO.valorBaixa += valor.valorBaixaTotal
          TOTALIZADOR_ENCARGO.saldoAtual += valor.saldoAtualTotal
          
        }
      } else{
        TOTALIZADOR_ENCARGO = [
          saldoAnterior      : 0.00,
          valorProvisao      : 0.00,
          valorAjustePositivo: 0.00,
          valorAjusteNegativo: 0.00,
          valorBaixa         : 0.00,
          saldoAtual         : 0.00,
        ]
        agrupadoresEncargos = []
      }
    }
    
    if (provisaoTipo == "DECIMO_TERCEIRO") {
      periodoAquisitivo = "${itemProvisao.periodoAquisitivoDecimoTerceiro.dataInicial.formatar('dd/MM/yyyy')} a ${itemProvisao.periodoAquisitivoDecimoTerceiro.dataFinal.formatar('dd/MM/yyyy')}"
      
      agrupadoresBases = [DECIMO_TERCEIRO, MEDIA_VANTAGEM_DECIMO_TERCEIRO_SALARIO]
      agrupadoresBases.each { it ->
        TOTALIZADOR.saldoAnterior += it.saldoAnterior
        TOTALIZADOR.valorProvisao += it.valorProvisao
        TOTALIZADOR.valorAjustePositivo += it.valorAjustePositivo
        TOTALIZADOR.valorAjusteNegativo += it.valorAjusteNegativo
        TOTALIZADOR.valorBaixa += it.valorBaixa
        TOTALIZADOR.saldoAtual += it.saldoAtual
      }
      
      if(!itemProvisao.encargos.isEmpty()){
        
        agrupadoresEncargos = []
        
        agrupadoresEncargosMap.each { chave, valor ->
          
          agrupadoresEncargos << valor
          
          TOTALIZADOR_ENCARGO.saldoAnterior += valor.saldoAnteriorTotal 
          TOTALIZADOR_ENCARGO.valorProvisao += valor.valorProvisaoTotal
          TOTALIZADOR_ENCARGO.valorAjustePositivo += valor.valorAjustePositivoTotal
          TOTALIZADOR_ENCARGO.valorAjusteNegativo += valor.valorAjusteNegativoTotal
          TOTALIZADOR_ENCARGO.valorBaixa += valor.valorBaixaTotal
          TOTALIZADOR_ENCARGO.saldoAtual += valor.saldoAtualTotal
        }
      
      } else{
        TOTALIZADOR_ENCARGO = [
          saldoAnterior      : 0.00,
          valorProvisao      : 0.00,
          valorAjustePositivo: 0.00,
          valorAjusteNegativo: 0.00,
          valorBaixa         : 0.00,
          saldoAtual         : 0.00,
        ]
        agrupadoresEncargos = []
      }
    }
    
    fonte.inserirLinha(
      tipoDeProvisao: provisaoTipo,
      codigoMatricula: codigoMatricula,
      nomePessoa: nomeSocial ?: nomePessoa,
      tipoMatricula: tipoMatricula,
      dataInicioContrato:dataInicioContrato,
      agrupadoresBases: agrupadoresBases,
      agrupadoresEncargos: agrupadoresEncargos,
      organograma: organograma,
      grupoFuncional: grupoFuncional,
      periodoAquisitivo: periodoAquisitivo,
      entidadeContabil: entidadeContabil,
      cnpjEntidadeContab: cnpjEntidadeContab,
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
}


def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}



//Retorno dos dados
retornar fonte