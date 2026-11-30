fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;
dadosConfiguracaoEvento = fonteConfiguracaoEvento.busca(campos: "codigo, descricao", criterio: "desabilitado = false")
configEventos = dadosConfiguracaoEvento.collectEntries{[ (it.codigo):it.descricao ]}


fonteRemuneracoes = Dados.folha.v2.remuneracoes

filtroRemuneracoes ="subTipoProcessamento = 'INTEGRAL' and competencia in ('2025-09', '2025-10') and tipoProcessamento = 'MENSAL'"
filtroRemuneracoes += " and matricula.codigoMatricula.numero > 0 "

dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes, ordenacao: "matricula.codigoMatricula.numero", campos: "eventos(valorCalculado, codigoEvento,descricaoEvento), tipoProcessamento,subTipoProcessamento, competencia, valorLiquido,totalBruto, totalDesconto,codigoMatricula(numero),matricula.pessoa.nome")

// Agrupa por matrícula
def porMatricula = dadosRemuneracoes.groupBy { "$it.codigoMatricula.numero-$it.matricula.pessoa.nome" }

totalMat = []

porMatricula.each { matricula, registros ->
  // separa por competência
  def jul = registros.find { it.competencia.toString() == "2025-09" }
  def set = registros.find { it.competencia.toString() == "2025-10" }
  
  if (jul && set) {
    // mapeia eventos por código
    def eventosJul = jul.eventos.collectEntries { [ (it.codigoEvento): it.valorCalculado ] }
    def eventosSet = set.eventos.collectEntries { [ (it.codigoEvento): it.valorCalculado ] }
    
    def eventosIgnorados =[803L, 804, 130L, 132L,731L, 733L]
    // percorre todos os códigos
    (eventosJul.keySet() + eventosSet.keySet()).each { codigo ->
      if (eventosIgnorados.contains(codigo)) {
        return
      }
      def vJul = eventosJul[codigo] ?: 0
      def vSet = eventosSet[codigo] ?: 0
      
      diferenca = Numeros.absoluto(vJul - vSet)
      if (vJul != vSet && diferenca > 0.03) {
        totalMat << matricula
        imprimir "Matrícula ${matricula} | Evento ${codigo} - ${configEventos[codigo]} | Set: ${vJul} | Out: ${vSet}"
      }
    }
  }
}

imprimir "totalMat: ${totalMat.unique().size()}"