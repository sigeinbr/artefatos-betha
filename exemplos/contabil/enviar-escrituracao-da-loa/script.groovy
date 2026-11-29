// ------------------------------------------------------------------
// CONFIGURAÇÕES E UTILITÁRIOS
// ------------------------------------------------------------------
anoBase = parametros.anoBase.valor
consolidado = parametros.consolidado.selecionado.valor
p_entidadeId = parametros.entidade?.selecionados?.valor ?: []

// ------------------------------------------------------------------
// BUSCA E FILTRO DE ENTIDADES
// ------------------------------------------------------------------
listaEntidades = []
def criterioEntidade = ""

if (consolidado == 'S' || (consolidado == 'N' && p_entidadeId.isEmpty())) {
  criterioEntidade = "id > 0"
} else {
  criterioEntidade = "id in (${p_entidadeId.join(',')})"
}

def fonteEntid = Dados.contabilidade.v1.entidades.busca(campos:"id,nome", criterio:criterioEntidade)
for(e in fonteEntid) {
  listaEntidades << e.id
}

if (listaEntidades.isEmpty()) {
  suspender("\n[ERRO] Nenhuma entidade foi encontrada para os parâmetros informados.")
}

// Junta os IDs encontrados (Ex: "1,2,3") para usar nos filtros das próximas fontes
def idsEntidadesStr = listaEntidades.join(',')

// Atualiza a chave de cache para ser única por combinação de entidades/ano
chaveCache = "LOTES_ESCRITURACAO_${anoBase}_${idsEntidadesStr.hashCode()}"
urlBase = "https://pla-sl-rest.betha.cloud/planejamento/service-layer/v2/api"
urlConsultaLoteBase = "${urlBase}/lotes/" 

if(Variavel.BTH_CONTABIL_CHAVE == null){
  suspender("\n[ERRO] - A variável de ambiente BTH_CONTABIL_CHAVE não está configurada para essa entidade. Entre em contato com seu Canal de Atendimento.")
}

try {
  // Serviço de Envio (Fixo)
  servEnvio = Http.servico("${urlBase}/inicia-escrituracao-planejamento").chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
  
  idsParaConsultar = []
  executarEnvio = false
  
  // ------------------------------------------------------------------
  // FUNÇÃO PARA ENVIO
  // ------------------------------------------------------------------
  def processarEnvio = { tipoOrigem, fonteDados, ano, servico, listaDestino, filtroEntidades ->
    imprimir "--- Processando ${tipoOrigem} ---"
    
    def payLoad = []
    // Adiciona o filtro de entidades à busca da LOA
    def filtro = "loa.exercicio.ano = ${ano} and entidade.id in (${filtroEntidades})"
    def dados = fonteDados.busca(criterio: filtro, campos: "id")
    def idIntegracao = 0
    
    // Monta o Payload
    percorrer(dados) { item ->
      idIntegracao++
        payLoad << [
          "idIntegracao": "${idIntegracao}",
          "content": [ "exercicio": ano, "idOrigem": item.id, "tipoOrigem": tipoOrigem ]
        ]
    }
    
    if (payLoad.isEmpty()) {
      imprimir "Nenhum registro encontrado para ${tipoOrigem} nas entidades selecionadas."
      return
    }
    
    // Envia em lotes
    for (dado in payLoad.collate(50)) {
      tentar {
        def respostaAPI = servico.POST(JSON.escrever(dado))
        
        if (respostaAPI.codigo() in [200, 201]) {
          def idLote = respostaAPI.json().idLote
          if (idLote) {
            listaDestino.add(idLote)
            imprimir "Envio ${tipoOrigem} OK -> Lote: ${idLote}"
          }
        } else {
          imprimir "Erro ${tipoOrigem}: ${respostaAPI.codigo()} - ${respostaAPI.conteudo()}"
          if (respostaAPI.codigo() == 401) suspender "Erro 401: Token inválido."
        }
        esperar 300
      } tratar {
        imprimir "Erro de Execução no lote de ${tipoOrigem}: ${excecao}"
      }
    }
  }
  
  // ------------------------------------------------------------------
  // 1. VERIFICAÇÃO DE CACHE
  // ------------------------------------------------------------------
  imprimir "=========================================================="
  imprimir "INICIANDO ENVIO DA LOA À ESCRITURAÇÃO..."
  imprimir "=========================================================="
  //Cache.remover(chaveCache)
  conteudoCache = Cache.recuperar(chaveCache)
  
  if (conteudoCache) {
    imprimir "=========================================================="
    imprimir "CACHE ENCONTRADO! Recuperando IDs..."
    imprimir "=========================================================="
    
    idsParaConsultar = conteudoCache.toString().replaceAll(/[\[\]"]/, '').split(',').findAll { it?.trim() }
    
  } else {
    //imprimir "Cache vazio. Iniciando novo envio..."
    executarEnvio = true
  }
  
  // ------------------------------------------------------------------
  // 2. EXECUÇÃO DO ENVIO (SE NECESSÁRIO)
  // ------------------------------------------------------------------
  if (executarEnvio) {
    listaExecucao = ['RECEITA_LOA', 'DESPESA_LOA']
    
    if ('RECEITA_LOA' in listaExecucao) {
      // Passando idsEntidadesStr como novo parâmetro na função
      processarEnvio('RECEITA_LOA', Dados.contabilidade.v1.receitasOrcamentarias, anoBase, servEnvio, idsParaConsultar, idsEntidadesStr)
    }
    
    if ('DESPESA_LOA' in listaExecucao) {
      // Passando idsEntidadesStr como novo parâmetro na função
      processarEnvio('DESPESA_LOA', Dados.contabilidade.v1.despesaOrcamentaria, anoBase, servEnvio, idsParaConsultar, idsEntidadesStr)
    }
    
    // Salvar no Cache
    if (!idsParaConsultar.isEmpty()) {
      Cache.adicionar(chaveCache, JSON.escrever(idsParaConsultar), 10.minutos)
      imprimir "=========================================================="
      imprimir "Lotes salvos no Cache por 10 minutos. Aguardando API..."
      esperar 2000
    }
  }
  
  // ------------------------------------------------------------------
  // 3. CONSULTA DE STATUS (COM REPETIÇÃO)
  // ------------------------------------------------------------------
  if (!idsParaConsultar.isEmpty()) {
    imprimir "=========================================================="
    imprimir "CONSULTANDO STATUS (${idsParaConsultar.size()} lotes)..."
    imprimir "=========================================================="
    
    def maxTentativas = 30
    def tentativa = 0
    def lotesFinalizados = [] // Lista para guardar IDs que já terminaram
    def todosConcluidos = false
    
    while (tentativa < maxTentativas && !todosConcluidos) {
      tentativa++
        imprimir "\n--- Tentativa ${tentativa} de ${maxTentativas} ---"
      
      // Assume que acabou, se encontrar um pendente muda para false
      todosConcluidos = true 
      
      idsParaConsultar.each { idLote ->
        // Se este lote já finalizou, pula ele
        if (lotesFinalizados.contains(idLote)) return
        
        if (idLote?.trim()) {
          def resposta = Http.servico(urlConsultaLoteBase + idLote)
          .chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
          .GET()
          
          if (resposta.sucesso()) {
            try {
              def retorno = resposta.json()
              def statusAtual = retorno.status
              
              imprimir "Lote ${idLote}: [${statusAtual}] ${retorno.mensagem ?: ''}"
              
              if (retorno.inconsistencias) imprimir " >> Detalhes: ${retorno.inconsistencias}"
              
              // Verifica se o lote terminou (Sucesso ou Erro Fatal)
              if (statusAtual.contains('EXECUTADO')) {
                lotesFinalizados.add(idLote)
                imprimir " >> Lote processado com sucesso!"
              } else if (statusAtual == 'ERRO' || statusAtual == 'INCONSISTENTE') {
                // Marcamos como finalizado para não ficar consultando erro infinitamente
                lotesFinalizados.add(idLote)
                imprimir " >> Lote finalizou com erro, parando consulta deste item."
              } else {
                // Se status for AGUARDANDO_EXECUCAO ou EM_PROCESSAMENTO
                todosConcluidos = false
              }
              
            } catch (e) {
              imprimir "Lote ${idLote} (Erro JSON): ${resposta.conteudo()}"
              // Se deu erro de parse, tentamos de novo na proxima volta
              todosConcluidos = false
            }
          } else {
            imprimir "Erro consulta Lote ${idLote}: ${resposta.codigo()}"
            // Se a API falhou, tentamos de novo
            todosConcluidos = false
          }
        }
      }
      
      // Se ainda existirem lotes pendentes e não for a última tentativa, espera um pouco
      if (!todosConcluidos && tentativa < maxTentativas) {
        imprimir "Aguardando processamento (10s)..."
        esperar(10000) 
      }
    }
    
    if (todosConcluidos) {
      imprimir "\nTodos os lotes foram processados!"
    } else {
      imprimir "\nLimite de tentativas alcançado. Verifique o console novamente mais tarde."
    }
    
  } else {
    imprimir "Nenhum lote para consultar."
  }
  
} catch (e) {
  imprimir "Falha crítica ao reestimular a escrituração da LOA: ${e}"
}