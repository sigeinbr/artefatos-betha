pContratacaoOrigem = parametros.pContratacaoOrigem.selecionado.valor
pContratacaoDestino = parametros.pContratacaoDestino.selecionado.valor
pExercicioOrigem = parametros.pExercicioOrigem?.valor?.toInteger()
pExercicioDestino = parametros.pExercicioDestino.valor.toInteger()
pEntidade = parametros.pEntidade.selecionado.valor.toInteger()

fonteDespesasContratacoes = Dados.contratos.v1.contratacoes.despesas;
fonteDespesasContrato = Dados.contratos.v1.despesas;
fonteBalanceteOrcamentarioDespesaDiario = Dados.contabilidade.v1.balanceteOrcamentarioDespesaDiario;


if(!Variavel.CHAVE_INTEGRACAO){
  suspender 'Deve ser criado a variável de ambiente com o nome "CHAVE_INTEGRACAO", contendo o token da entidade.'
}

mapaDespesaAnt = [:]
parametroExercicio = getExercicio(pExercicioDestino)?:0

//BUSCAR DADOS DA CONTRATAÇÃO NO EXERCÍCIO ORIGEM
filtroDespesas = "contratacao.id = $pContratacaoOrigem and despesa.parametroExercicio.exercicio = $pExercicioOrigem and entidade.id = $pEntidade"

dadosDespesas = fonteDespesasContratacoes.busca(criterio: filtroDespesas, campos: "despesa(recursoContabil(numero, anoConfiguracaoRecurso), mascaraFormatada, organograma, funcao, subFuncao, programa, acao, natureza), contratacao(id)").each{ itemDespesas ->
  
  anoConfiguracaoRecurso = itemDespesas.despesa.recursoContabil.anoConfiguracaoRecurso?:""
  recurso = itemDespesas.despesa.recursoContabil.numero
  
  if(anoConfiguracaoRecurso <= 2022){
    recurso = getRecursos(recurso, anoConfiguracaoRecurso)
    recurso = recurso.recursoDestino ?: itemDespesas.despesa.recursoContabil.numero
  }
  
  chave = [
    mascaraFormatada: itemDespesas.despesa.mascaraFormatada,
    recursoContabil: adicionarZerosDireita(itemDespesas.despesa.recursoContabil.numero)
  ]
  
  if(!mapaDespesaAnt[chave]){
    mapaDespesaAnt[chave] = [
      organograma :itemDespesas.despesa.organograma,
      funcao: itemDespesas.despesa.funcao,
      subfuncao:itemDespesas.despesa.subFuncao,
      programa:itemDespesas.despesa.programa,
      acao:itemDespesas.despesa.acao,
      natureza:itemDespesas.despesa.natureza,
      recurso: recurso,
      existe: 'false'
    ]
  }
}

//VALIDAR DADOS DA CONTRATAÇÃO NO EXERCÍCIO DESTINO
filtroDespesas = "contratacao.id = $pContratacaoDestino and despesa.parametroExercicio.exercicio = $pExercicioDestino and entidade.id = $pEntidade"

dadosDespesas = fonteDespesasContratacoes.busca(criterio: filtroDespesas,campos: "despesa(recursoContabil(numero, anoConfiguracaoRecurso), mascaraFormatada, organograma, funcao, subFuncao, programa, acao, natureza), contratacao(id, sequencial)").each{ itemDespesas ->
  
  chave = [
    mascaraFormatada: itemDespesas.despesa.mascaraFormatada,
    recursoContabil: adicionarZerosDireita(itemDespesas.despesa.recursoContabil.numero)
  ]
  
  if(!mapaDespesaAnt[chave]){
    mapaDespesaAnt[chave] = [
      organograma: itemDespesas.despesa.organograma,
      funcao: itemDespesas.despesa.funcao,
      subfuncao: itemDespesas.despesa.subFuncao,
      programa: itemDespesas.despesa.programa,
      acao: itemDespesas.despesa.acao,
      natureza: itemDespesas.despesa.natureza,
      recurso: itemDespesas.despesa.recursoContabil.numero,
      existe: 'false'
    ]
  }else{
    mapaDespesaAnt[chave].existe = 'true'
    imprimir "Máscara Despesa em $pExercicioOrigem: " + itemDespesas.despesa.mascaraFormatada + " - Recurso: " + mapaDespesaAnt[chave].recurso
    imprimir "Despesa já vinculada na Contratação $itemDespesas.contratacao.sequencial em $pExercicioDestino"
  }
}


mapaDespesaAnt = mapaDespesaAnt.findAll{it.value.existe == 'false'}

mapaDespesaAnt.each{k, v ->
  
  filtroDespesas = "organograma = '$v.organograma' and funcao = $v.funcao and subFuncao = $v.subfuncao and programa = $v.programa and acao = '$v.acao' and natureza = '$v.natureza' and parametroExercicio.exercicio = $pExercicioDestino and entidade.id = $pEntidade and recursoContabil.numero like '%$v.recurso%'"
  
  imprimir "Máscara Despesa em $pExercicioOrigem: " + k.mascaraFormatada + " - Recurso: " + v.recurso
  despesaEncontrada = false
  dadosDespesas = fonteDespesasContrato.busca(criterio: filtroDespesas,campos: "id, numeroDespesa").each{ itemDespesas ->
    
    imprimir "Despesa encontrada em $pExercicioDestino: " + itemDespesas.numeroDespesa
    
    despesaEncontrada = true
    despesaId = itemDespesas.id
    saldo = 0
    valorPrevisto = 0 
    valorAlteracao = 0
    valorBloqueado = 0
    valorEmpenhado = 0
    dataMovimento = Datas.hoje().format("yyyy-MM-dd")
    log = "${Datas.hoje().format("yyyy-MM-dd hh:mm:ss")}"
    
    filtroBalanceteOrcamentarioDespesaDiario = "exercicio.ano = $pExercicioDestino and data <= $dataMovimento and entidade.id = $pEntidade and recurso.numero = '$v.recurso' and despesa.organograma.numero = '$v.organograma' and despesa.funcao.numero = $v.funcao and despesa.subfuncao.numero = $v.subfuncao and despesa.programa.numero = $v.programa and despesa.acao.numero = '$v.acao' and despesa.natureza.numero = '$v.natureza'"
    
    dadosBalanceteOrcamentarioDespesaDiario = fonteBalanceteOrcamentarioDespesaDiario.busca(criterio: filtroBalanceteOrcamentarioDespesaDiario,campos: "valorPrevisto, valorAlteracao, valorBloqueado, valorEmpenhado").each{ itemBalanceteOrcamentarioDespesaDiario ->
      valorPrevisto += itemBalanceteOrcamentarioDespesaDiario.valorPrevisto
      valorAlteracao += itemBalanceteOrcamentarioDespesaDiario.valorAlteracao
      valorBloqueado += itemBalanceteOrcamentarioDespesaDiario.valorBloqueado
      valorEmpenhado += itemBalanceteOrcamentarioDespesaDiario.valorEmpenhado      
    }
    
    saldo = valorPrevisto + valorAlteracao - valorBloqueado - valorEmpenhado   
    imprimir "Saldo da despesa: " + saldo
    
    jsonEnvio =  [
      "parametroExercicio": [
        "id": parametroExercicio.id
      ],
      "contratacao": [
        "id": pContratacaoDestino
      ],
      "despesa": [
        "id": despesaId
      ],
      "valorEstimado": 1,
      "saldoDespesa": saldo,
      "dataHoraConsultaSaldoContabil": log.toString()
    ]
    
    url = "https://services.contratos.betha.cloud/contratacao-services/api/exercicios/$pExercicioDestino/contratacoes/$pContratacaoDestino/despesas"
    enviarDadosAPI(url, jsonEnvio)
  }
  
  if(!despesaEncontrada){
    imprimir "Despesa não encontrada em $pExercicioDestino. (Administrando > Orçamento > Despesas)"
  }
}

//FUNÇÕES RESERVADAS
def adicionarZerosDireita(valor) {
  valor = valor.toString()
  
  // Adiciona zeros à direita até alcançar 14 dígitos
  while (valor.tamanho() < 14) {
    valor = valor + "0"
  }
  
  return valor
}

def getExercicio(pExercicioDestino){
  def parametroExercicio = null
  
  def fonteParametrosExercicios = Dados.contratos.v1.parametrosExercicios
  def dadosParametrosExercicios = fonteParametrosExercicios.busca(criterio: "exercicio = $pExercicioDestino", campos: "exercicio, id").each{ itemParametrosExercicios ->
    parametroExercicio = itemParametrosExercicios
  }
  
  return parametroExercicio
}

def getRecursos(recursoNumero, config){
  dados = [:]
  fonteRelacionamentoRecurso = Dados.contabilidade.v1.relacionamentoRecurso;
  dadosRelacionamentoRecurso = fonteRelacionamentoRecurso.busca(campos: "recursoDestino(numero)", criterio: "recursoOrigem.numero = '${recursoNumero}'" ).each{ itemRecurso ->
    dados = [
      recursoDestino 	: itemRecurso.recursoDestino.numero.toString()?:""
    ]
  }
  
  return dados
}

// Função para enviar dados via API
def enviarDadosAPI(url, jsonEnvio){
  imprimir "Payload envio: " + jsonEnvio
  servico = Http.servico(url)
  conteudo = servico.cabecalho('Content-Type', 'application/json')
  .chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  .POST(jsonEnvio, Http.JSON)
  if (conteudo.sucesso()) {
    imprimir "Registro Incluído com sucesso: " + conteudo.conteudo()
    imprimir '---------------------------------------------------------------------------------------'
  } else {
    imprimir "Erro no envio: ${conteudo.conteudo()}"
  }
}