try {
  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  
  def params = script.resolver(parametros)
  
  def inconsistencias = []
  def saldos = [:]
  def registros = [:]
  def temDiferenca = false
  def quadro = []
  def lEnquadramentosProblema = [].toSet()
  
  // Mapeamento para otimização da busca Micro
  def mapRecursoParaIdsContas = [:] 
  def recursosComProblema = [].toSet() 
  
  def COMPONENTES = [ "recurso": 'Núm. recurso' ]
  def config = [
    "exercicio": params.exercicio,
    "entidadeId": params.entidadeId,
    "configuracaoPlanoContasId": params.planoContasId,
    "dataInicial": params.dataInicial,
    "dataFinal": params.dataFinal
  ]
  
  def Enquadramento = [
    disponivel: "1Disponível",
    comprometido: "2Comprometido",
    superavit: "3Superávit",
  ]
  
  saldos[Enquadramento.disponivel] = [:]
  saldos[Enquadramento.comprometido] = [:]
  saldos[Enquadramento.superavit] = [:]
  
  def getComponeteNomeValor = { cc, cpnt ->
    return cc.find { it.propriedade == cpnt }?.valor ?: null
  }
  
  def mapDocumeto = [
    'LANCAMENTO_CONTABIL': 'Lançamento Contábil',
    'ESTORNO_LANCAMENTO_CONTABIL': 'Estorno',
    'LANCAMENTO_ABERTURA': 'Abertura',
    'LANCAMENTO_ENCERRAMENTO': 'Encerramento',
    'SALDO_INICIAL': 'Saldo Inicial',
    'TRANSFERENCIA_BANCARIA': 'Transferencia',
    'AJUSTE_BANCARIO': 'Ajuste',
    'PAGAMENTO': 'Pagamento',
    'ARRECADACAO_ORCAMENTARIA': 'Arrecadação',
    'EMPENHO': 'Empenho',
    'LIQUIDACAO': 'Liquidação',
    'ANULACAO_EMPENHO': 'Anulação Empenho',
    'ANULACAO_LIQUIDACAO': 'Anulação Liquidação',
    'ANULACAO_PAGAMENTO': 'Anulação Pagamento',
    'CREDITO_ORCAMENTARIO': 'Crédito Orç.',
    'DESPESA_EXTRA': 'Despesa Extra',
    'RECEITA_ORCAMENTARIA': 'Receita Orç.'
  ]
  
  def criaChaveDispComp = { return ['saldoFinanceiro': 0, 'saldoControle': 0] }
  def criaChaveSuperavit = { return ['disponivelFinanceiro': 0, 'comprometidoFinanceiro': 0, 'comprometidoOrcamentario': 0, 'superavitControle': 0] }
  
  // ==================================================================================
  // VALIDA MICRO (Busca cirúrgica nas transações)
  // ==================================================================================
  def valida = {
    
    if (!recursosComProblema) return;
    
    def idsParaBuscaFinal = [].toSet()
    recursosComProblema.each { rec ->
      if (mapRecursoParaIdsContas[rec]) {
        idsParaBuscaFinal.addAll(mapRecursoParaIdsContas[rec])
      }
    }
    
    if (!idsParaBuscaFinal) return;
    
    def getTipoDocumento = { param -> mapDocumeto.containsKey(param) ? mapDocumeto.get(param) : 'Outros' }
    
    def criaChave = { documento, idDoc, recurso, data, enquadramento ->
      return [ "documento": documento, "idDoc": idDoc, "recurso": recurso, "data": data, "enquadramento": enquadramento ]
    }
    
    // Lotes de 100 para a fonte de transações (segurança extra)
    def lotesDeIds = idsParaBuscaFinal.collate(100)
    
    lotesDeIds.each { loteIds ->
      
      def filtro = criterios.between("data", params.dataInicial, params.dataFinal)
      .concat(" and lote in ('Gerencial','SIM-AM') and descricaoContaCorrente = 'Destinação de recurso' and componentes.posicao = 1")
      .concat(" and conta.id in (${loteIds.join(',')})")
      .concat(" and componentes.valor in ('${recursosComProblema.join("','")}')") 
      
      def buscaContaCorrenteRegistroContabil = fonteDados.contaCorrenteRegistroContabil().busca(
        criterio: filtro,
        campos: "historico, data, documento(id, documentoOrigemId, tipo), componentes(valor, posicao), tipo, valor, conta(mascara)",
        parametros: fonteDados.pathParamsContaCorrenteRegistroContabil_GET(params)
      )
      
      for (registro in buscaContaCorrenteRegistroContabil) {
        
        def recurso = registro.componentes.find { el -> el.posicao == 1 }?.valor ?: "N/A";
        if (!recursosComProblema.contains(recurso)) continue;
        
        def mascara1 = registro.conta.mascara.take(1);
        def mascara4 = registro.conta.mascara.take(4);
        def mascara5 = registro.conta.mascara.take(5);
        def mascara7 = registro.conta.mascara.take(7);
        
        def documento = getTipoDocumento(registro.documento.tipo)
        def idDoc = (registro.documento.tipo == "SALDO_INICIAL" ? "1" : registro.documento.documentoOrigemId)
        def data = registro.data
        
        if (mascara1 == '1') {
          valor = (registro.tipo == 'D' ? registro.valor : -registro.valor);
          if (lEnquadramentosProblema.contains(Enquadramento.disponivel)) {
            def chave = criaChave(documento, idDoc, recurso, data, Enquadramento.disponivel)
            if (!registros[chave]) registros[chave] = [saldoFinanceiro: 0, saldoControle: 0, "historico": registro.historico];
            registros[chave].saldoFinanceiro += valor;
          }
          if (lEnquadramentosProblema.contains(Enquadramento.superavit)) {
            def chave = criaChave(documento, idDoc, recurso, data, Enquadramento.superavit)
            if (!registros[chave]) registros[chave] = ['disponivelFinanceiro': 0, 'comprometidoFinanceiro': 0, 'comprometidoOrcamentario': 0, 'superavitControle': 0, "historico": registro.historico]
            registros[chave].disponivelFinanceiro += valor;
          }
        }
        
        if (mascara1 == '2') {
          valor = (registro.tipo == 'C' ? registro.valor : -registro.valor);
          if (lEnquadramentosProblema.contains(Enquadramento.comprometido)) {
            def chave = criaChave(documento, idDoc, recurso, data, Enquadramento.comprometido)
            if (!registros[chave]) registros[chave] = [saldoFinanceiro: 0, saldoControle: 0, "historico": registro.historico];
            registros[chave].saldoFinanceiro += valor;
          }
          if (lEnquadramentosProblema.contains(Enquadramento.superavit)) {
            def chave = criaChave(documento, idDoc, recurso, data, Enquadramento.superavit)
            if (!registros[chave]) registros[chave] = ['disponivelFinanceiro': 0, 'comprometidoFinanceiro': 0, 'comprometidoOrcamentario': 0, 'superavitControle': 0, "historico": registro.historico];
            registros[chave].comprometidoFinanceiro += valor;
          }
        }
        
        if (mascara4 == '7211' || mascara5 == '82114') {
          valor = (registro.tipo == 'D' ? registro.valor : -registro.valor);
          if (lEnquadramentosProblema.contains(Enquadramento.disponivel)) {
            def chave = criaChave(documento, idDoc, recurso, data, Enquadramento.disponivel)
            if (!registros[chave]) registros[chave] = [saldoControle: 0, saldoFinanceiro: 0, "historico": registro.historico];
            registros[chave].saldoControle += valor;
          }
        }
        
        if (mascara4 == '6311' || mascara5 == '63171' || mascara7 in ['6221301', '6221305']) {
          valor = (registro.tipo == 'C' ? registro.valor : -registro.valor);
          if (lEnquadramentosProblema.contains(Enquadramento.comprometido)) {
            def chave = criaChave(documento, idDoc, recurso, data, Enquadramento.comprometido)
            if (!registros[chave]) registros[chave] = [saldoFinanceiro: 0, saldoControle: 0, "historico": registro.historico];
            registros[chave].saldoFinanceiro += valor;
          }
          if (lEnquadramentosProblema.contains(Enquadramento.superavit)) {
            def chave = criaChave(documento, idDoc, recurso, data, Enquadramento.superavit)
            if (!registros[chave]) registros[chave] = ['disponivelFinanceiro': 0, 'comprometidoFinanceiro': 0, 'comprometidoOrcamentario': 0, 'superavitControle': 0, "historico": registro.historico];
            registros[chave].comprometidoOrcamentario += valor;
          }
        }
        
        if (mascara5 in ['82112', '82113']) {
          valor = (registro.tipo == 'C' ? registro.valor : -registro.valor);
          if (lEnquadramentosProblema.contains(Enquadramento.comprometido)) {
            def chave = criaChave(documento, idDoc, recurso, data, Enquadramento.comprometido)
            if (!registros[chave]) registros[chave] = [saldoControle: 0, saldoFinanceiro: 0, "historico": registro.historico];
            registros[chave].saldoControle += valor;
          }
        }
        
        if (mascara5 == '82111') {
          valor = (registro.tipo == 'C' ? registro.valor : -registro.valor);
          if (lEnquadramentosProblema.contains(Enquadramento.superavit)) {
            def chave = criaChave(documento, idDoc, recurso, data, Enquadramento.superavit)
            if (!registros[chave]) registros[chave] = ['disponivelFinanceiro': 0, 'comprometidoFinanceiro': 0, 'comprometidoOrcamentario': 0, 'superavitControle': 0, "historico": registro.historico];
            registros[chave].superavitControle += valor;
          }
        }
      }
    }
    
    for (el in registros.sort { a, b -> a.key.data <=> b.key.data ?: a.key.recurso <=> b.key.recurso }) {
      def key = el.key; def registro = el.value;
      def saldoFinanceiro = 0; def saldoControle = 0;
      
      if (key.enquadramento == Enquadramento.superavit) {
        registro.diferenca = registro.disponivelFinanceiro - registro.comprometidoFinanceiro - registro.comprometidoOrcamentario - registro.superavitControle
        saldoFinanceiro = registro.disponivelFinanceiro - registro.comprometidoFinanceiro - registro.comprometidoOrcamentario
        saldoControle = registro.superavitControle
      } else {
        registro.diferenca = registro.saldoFinanceiro - registro.saldoControle
        saldoFinanceiro = registro.saldoFinanceiro
        saldoControle = registro.saldoControle
      }
      
      if (registro.diferenca == 0) continue;
      
      inconsistencias << [
        descricao: key.data.format("dd/MM/yyyy"),
        valor: key.documento,
        detalhes: [
          "Id doc.": key.idDoc,
          "Enquadramento": key.enquadramento.replace('1Disponível', 'Disponível').replace("2Comprometido", 'Comprometido').replace("3Superávit", 'Superávit'),
          "Recurso": key.recurso,
          "Saldo Financeiro": numeros.formata(BigDecimal.valueOf(saldoFinanceiro)),
          "Saldo Controle": numeros.formata(BigDecimal.valueOf(saldoControle)),
          "Diferença": numeros.formata(BigDecimal.valueOf(registro.diferenca)),
          "Histórico": registro.historico
        ]
      ]
    }
  }
  
  // ==================================================================================
  // VALIDA MACRO OTIMIZADA (Padrão: ContaAnalitica -> Batch ID -> Balancete)
  // ==================================================================================
  def validaDadosMacro = {
    
    // 1. Definição dos prefixos de interesse
    def prefixosValidos = ['1', '2', '7211', '82114', '6311', '63171', '6221301', '6221305', '82112', '82113', '82111']
    
    // 2. Monta critério para buscar IDs na fonte LEVE (contaContabil)
    def clausulaLike = prefixosValidos.collect { "mascara like '${it}%'" }.join(" or ")
    def criterioContas = "configuracao.id = ${params.planoContasId} and tipo = 'ANALITICO' and (${clausulaLike})"
    
    def contasAnaliticas = Dados.contabilidade.v1.contaContabil.busca(
      campos: "id",
      criterio: criterioContas
    )
    
    if (contasAnaliticas) {
      
      // 3. Extrai apenas os IDs
      def listaIds = contasAnaliticas.collect { it.id }
      
      // 4. Quebra em lotes de 20 (muito seguro)
      listaIds.collate(20).each { loteIds ->
        
        def fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrente.busca(
          campos: "contasCorrentes(saldoAtual, contaCorrente(componentes(posicao, propriedade, valor), lote, descricao)),conta(id,mascara)",
          criterio: "conta.id in (${loteIds.join(',')})", // Busca exata pelos IDs analíticos
          parametros: config
        )
        
        // Processamento do retorno (Macro)
        for (registro in fonteBalancete) {
          def mascara1 = registro.conta.mascara.take(1);
          def mascara4 = registro.conta.mascara.take(4);
          def mascara5 = registro.conta.mascara.take(5);
          def mascara7 = registro.conta.mascara.take(7);
          
          def contaCorrenteGerencia = registro.contasCorrentes.findAll { el ->
            el.contaCorrente.lote in ['Gerencial', 'SIM-AM'] && el.contaCorrente.descricao == "Destinação de recurso"
          }
          
          for (cc in contaCorrenteGerencia) {
            def recurso = getComponeteNomeValor(cc.contaCorrente.componentes, COMPONENTES.recurso)
            if (['N/A'].contains(recurso)) continue
            
            // Mapeia para uso posterior no Micro
            if (!mapRecursoParaIdsContas.containsKey(recurso)) {
              mapRecursoParaIdsContas[recurso] = [].toSet()
            }
            mapRecursoParaIdsContas[recurso].add(registro.conta.id)
            
            if (mascara1 == '1') {
              def v = cc.saldoAtual * -1
              saldos[Enquadramento.disponivel].get(recurso, criaChaveDispComp()).saldoFinanceiro += v
              saldos[Enquadramento.superavit].get(recurso, criaChaveSuperavit()).disponivelFinanceiro += v
            }
            if (mascara1 == '2') {
              def v = cc.saldoAtual
              saldos[Enquadramento.comprometido].get(recurso, criaChaveDispComp()).saldoFinanceiro += v
              saldos[Enquadramento.superavit].get(recurso, criaChaveSuperavit()).comprometidoFinanceiro += v
            }
            if (mascara4 == '7211' || mascara5 == '82114') {
              saldos[Enquadramento.disponivel].get(recurso, criaChaveDispComp()).saldoControle += (cc.saldoAtual * -1)
            }
            if (mascara4 == '6311' || mascara5 == '63171' || mascara7 in ['6221301', '6221305']) {
              def v = cc.saldoAtual
              saldos[Enquadramento.comprometido].get(recurso, criaChaveDispComp()).saldoFinanceiro += v
              saldos[Enquadramento.superavit].get(recurso, criaChaveSuperavit()).comprometidoOrcamentario += v
            }
            if (mascara5 in ['82112', '82113']) {
              saldos[Enquadramento.comprometido].get(recurso, criaChaveDispComp()).saldoControle += cc.saldoAtual
            }
            if (mascara5 == '82111') {
              saldos[Enquadramento.superavit].get(recurso, criaChaveSuperavit()).superavitControle += cc.saldoAtual
            }
          }
        }
      } // Fim do loop de lotes
    }
    
    // Verifica Diferenças
    saldos.each { enquadramento, recursos ->
      recursos.each { recurso, valores ->
        def dif = 0
        if (enquadramento != Enquadramento.superavit) {
          
          // --- CORREÇÃO: Inversão de sinais restaurada para igualar legado ---
          valores.saldoFinanceiro = valores.saldoFinanceiro * -1;
          valores.saldoControle = valores.saldoControle * -1;
          // ------------------------------------------------------------------
          
          dif = valores.saldoFinanceiro - valores.saldoControle
          if (dif != 0) {
            quadro += ["${recurso}|${enquadramento}|R\$ ${numeros.formata(BigDecimal.valueOf(valores.saldoFinanceiro))}|R\$ ${numeros.formata(BigDecimal.valueOf(valores.saldoControle))}|R\$ ${numeros.formata(BigDecimal.valueOf(dif))}"]
          }
        } else {
          
          // --- CORREÇÃO: Inversão de sinais restaurada para igualar legado ---
          valores.disponivelFinanceiro = valores.disponivelFinanceiro * -1;
          valores.comprometidoFinanceiro = valores.comprometidoFinanceiro * -1;
          valores.comprometidoOrcamentario = valores.comprometidoOrcamentario * -1;
          valores.superavitControle = valores.superavitControle * -1;
          // ------------------------------------------------------------------
          
          dif = valores.disponivelFinanceiro - valores.comprometidoFinanceiro - valores.comprometidoOrcamentario - valores.superavitControle
          if (dif != 0) {
            quadro += ["${recurso}|${enquadramento}|R\$ ${numeros.formata(BigDecimal.valueOf(valores.disponivelFinanceiro - valores.comprometidoFinanceiro - valores.comprometidoOrcamentario))}|R\$ ${numeros.formata(BigDecimal.valueOf(valores.superavitControle))}|R\$ ${numeros.formata(BigDecimal.valueOf(dif))}"]
          }
        }
        
        if (dif != 0) {
          temDiferenca = true
          lEnquadramentosProblema.add(enquadramento)
          recursosComProblema.add(recurso) 
        }
      }
    }
    
    if (temDiferenca) {
      quadro = quadro.sort().collect { it.replace('1Disponível', 'Disponível').replace("2Comprometido", "Comprometido").replace("3Superávit", "Superávit") }
      valida()
    }
  }
  
  validaDadosMacro()
  
  def texto = Dados.contabilidade.v1.entidades.busca(criterio: "id = ${params.entidadeId}", campos: "uf", primeiro: true).uf == 'PR' ? 'Destinação de recurso (SIM-AM)' : 'Destinação de recurso (Gerencial)';
  
  script.anexar([titulo: "Verifica integridade do ativo[@] passivo e superávit financeiro por DFR (financeiro vs controle)",
                 validacao: "Encontrado desequilíbrio no disponível (1F (-) 7211 e 82114)[@] comprometido (2F (+) 6311[@] 63171[@] 6221301 e 6221305 (-) 82112 e 82113) e/ou superávit (1F (-) 2F[@] 6311[@] 63171[@] 6221301 e 6221305 (-) 82111) financeiro vs controle por DFR (conta corrente '${texto}'). Veja abaixo:[G26]${quadro.join("[G26]")}[G26]",
                 correcao: "Realizar os lançamentos (correções) contábeis necessários afim de que não haja o desequilíbrio citado.",
                 nomeCampoDescricao: "Data",
                 nomeCampoValor: "Documento",
                 inconsistencias: inconsistencias.collate(1000)[0]
                ])
} catch (msgError) {
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}