// alterado por pedro.correa em 15/01/2026 com base no ticket 61337 - cortando os recursos para terem apenas 8 casas, para evitar distinção entre recursos da regra nova e da regra velha
// alterado por pedro.correa em 12/06/2026 com base no ticket 66653 - agrupando os valores por nível de recurso
// alterado por pedro.correa em 03/07/2026 com base no ticket 66643 - melhorando o agrupado feito no ticket 66653 para trazer a descrição do recurso pai quando houver agrupamento e houver recurso pai

utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  recurso: Esquema.caracter,
  descricao: Esquema.caracter,
  disponibilidadeCaixa_bruto: Esquema.numero,
  obg_restoPagarLiquidadoNPago_anterior: Esquema.numero,
  obg_restoPagarLiquidadoNPago_exercicio: Esquema.numero,
  obg_restoPagarEmpenhadoNLiquidado_anterior: Esquema.numero,
  obg_demaisObrigacoes_financ: Esquema.numero,
  restoPagarEmpenhadoNLiquidado_exercicio: Esquema.numero,
  empenhosNLiquidado_cancelado: Esquema.numero,
  tipoRecurso: Esquema.caracter,
  entidade: Esquema.caracter,
  exercicio: Esquema.caracter,
  poderTexto: Esquema.caracter
]

fonteModelo11 = Dados.dinamico.v2.novo(esquema)

//parametros
entidades = parametros.entidade.selecionados?.valor?:[]
entidadesNomes = parametros.entidade.selecionados?.descricao?:[]
exercicio = parametros.exercicio.valor
poder = parametros.poder.selecionado.valor
agruparRecurso = parametros.agruparRecurso.selecionado.valor

//formatando data de término para a fonte movimentacaoContabilEmpenho
dataTerminoPeriodo_movEmpenho = "${exercicio + 1}-01-01"

//formtando data de término para a fonte saldosDisponibilidadeRecursos
String dataTerminoPeriodo_saldoDispo = "$exercicio-12-31"

//Pegando entidades com base no poder escolhido caso o poder não seja "INDIVIDUAL"
poderTexto = ""
se(poder != "INVIDUAL"){
  dadosEntidades = Dados.contabilidade.v1.entidades.busca(campos:"id, nome, codigoNatureza").collect{it}
  se(poder == "EXECUTIVO"){
    entidades = dadosEntidades.findAll{it.codigoNatureza != 1066}.collect{it.id}
    entidadesNomes = dadosEntidades.findAll{it.codigoNatureza != 1066}.collect{it.nome}
    poderTexto = "PODER EXECUTIVO"
  }
  se(poder == "LEGISLATIVO"){
    entidades = dadosEntidades.findAll{it.codigoNatureza == 1066}.collect{it.id}
    entidadesNomes = dadosEntidades.findAll{it.codigoNatureza == 1066}.collect{it.nome}
    poderTexto = "PODER LEGISLATIVO"
  }
  se(poder == "CONSOLIDADO"){
    entidades = dadosEntidades.collect{it.id}
    entidadesNomes = dadosEntidades.collect{it.nome}
    poderTexto = "CONSOLIDADO"
  }
}senao{
  poderTexto = "INDIVIDUAL"
}

entidades = entidades.collect{it.toString()}

//pegando configuração de recursos vigente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
configAtual = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}.id

//recebe um recurso de configuração
buscandoRecursoRelac_novo = { recursoAntigo ->
  recursoNovo = [:]
  
  se(recursoAntigo.configuracao.id != configAtual){
    fonteRR = Dados.contabilidade.v1.relacionamentoRecurso;
    criterioRR = "recursoOrigem.configuracao.id = $configAtual and recursoOrigem.numero = '${recursoAntigo.numero}'"
    dadosRR = fonteRR.busca(campos:"recursoDestino(numero, descricao, tipo)", criterio:criterioRR, primeiro:true)
    
    se(dadosRR?:false){
      recursoNovo = [
        numero: dadosRR.recursoDestino.numero,
        descricao: dadosRR.recursoDestino.descricao,
        tipo: dadosRR.recursoDestino.tipo
      ]
    }senao{
      recursoNovo = [
        numero: recursoAntigo.numero,
        descricao: recursoAntigo.descricao,
        tipo: recursoAntigo.tipo
      ]
    }
  }senao{
    recursoNovo = [
      numero: recursoAntigo.numero,
      descricao: recursoAntigo.descricao,
      tipo: recursoAntigo.tipo
    ]
  }
  
  return recursoNovo
}

//buscando recurso na configuração vigente que possa ser usado para representar certo grupo de recursos
buscandoRecursoPai = { recursoFilho ->
  recursoPai = [:]
  
  imprimir "recursoFilho: $recursoFilho"
  imprimir "configAtual: $configAtual"
  
  se(agruparRecurso == "2"){
    recursoBusca = (recursoFilho.numero.take(4)+"00000000").take(exercicio >= 2026 ? 12 : 8)
    
    fonteRecursos = Dados.contabilidade.v1.recursos;
    criterioRecursos = "configuracao.id = $configAtual and numero = '$recursoBusca'"
    dadosRecursos = fonteRecursos.busca(campos: "numero, descricao, tipo", criterio:criterioRecursos, primeiro:true)
    
    se(dadosRecursos?:false){
      recursoPai = [
        numero: dadosRecursos.numero.take(4),
        descricao: dadosRecursos.descricao,
        tipo: recursoFilho.tipo
      ]
    }senao{
      recursoPai = [
        numero: recursoFilho.numero.take(4),
        descricao: "Recurso: ${recursoFilho.numero.take(4)}",
        tipo: recursoFilho.tipo
      ]
    }
  }
  se(agruparRecurso == "3"){
    recursoBusca = (recursoFilho.numero.take(4)+"00000000").take(exercicio >= 2026 ? 12 : 8)
    imprimir "${recursoFilho.numero} => ${recursoBusca}"
    
    fonteRecursos = Dados.contabilidade.v1.recursos;
    criterioRecursos = "configuracao.id = $configAtual and numero = '$recursoBusca'"
    dadosRecursos = fonteRecursos.busca(campos: "numero, descricao, tipo", criterio:criterioRecursos, primeiro:true)
    
    se(dadosRecursos?:false){
      recursoPai = [
        numero: dadosRecursos.numero.take(8),
        descricao: dadosRecursos.descricao,
        tipo: recursoFilho.tipo
      ]
    }senao{
      recursoPai = [
        numero: recursoFilho.numero.take(8),
        descricao: "Recurso: ${recursoFilho.numero.take(8)}",
        tipo: recursoFilho.tipo
      ]
    }
  }
  
  return recursoPai
}

se(poder == "INDIVIDUAL" && entidades == []){
  fonteModelo11.inserirLinha(
    recurso: "",
    descricao: "",
    disponibilidadeCaixa_bruto: 0,
    obg_restoPagarLiquidadoNPago_anterior: 0,
    obg_restoPagarLiquidadoNPago_exercicio: 0,
    obg_restoPagarEmpenhadoNLiquidado_anterior: 0,
    obg_demaisObrigacoes_financ: 0,
    restoPagarEmpenhadoNLiquidado_exercicio: 0,
    empenhosNLiquidado_cancelado: 0,
    tipoRecurso: "",
    entidade: "ERRO NA EMISSÃO: Foi selecionado o poder EXECUTIVO mas não foi escolhido nenhuma entidade",
    exercicio: exercicio,
    poderTexto: "ERRADO"
  )
}senao{
  mapaEmpenhos = [:]
  mapaDisponibilidades = [:]

  entidades.each{enti ->
    // Pegando demais dados
    fonteMCE = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
    filtroMCE = Criterio.onde("exercicio.ano").igual(exercicio + 1).e("entidade.id").igual(enti.toInteger())
    .e("tipoRegistro").igual("RESTO")
    
    //Filtrando por data
    filtroMCE = "$filtroMCE and dataMovimentacao <= $dataTerminoPeriodo_movEmpenho"
    
    // Filtrando só os casos onde pelo menos um dos campos de valor usados não seja 0
    filtroMCE = "$filtroMCE and (valorEmpenhadoBruto != 0 or valorEmpenhadoAnulado != 0 or valorLiquidadoBruto != 0 or valorLiquidadoAnulado != 0 or valorInscritoRestosPagarNaoProcessados != 0 or valorInscritoRestosPagarNaoProcessadosEmLiquidacao != 0 or valorInscritoRestosPagarProcessados != 0 or valorCanceladoRestosPagarNaoProcessados != 0 or valorCanceladoRestosPagarNaoProcessadosEmLiquidacao != 0 or valorCanceladoRestosPagarProcessados != 0 or valorBaixadoBruto != 0 or valorBaixadoAnulado != 0 or valorRetidoBruto != 0 or valorRetidoAnulado != 0 or valorPagoRestosPagarNaoProcessados != 0 or valorPagoAnuladoRestosPagarNaoProcessados != 0 or valorPagoRestosPagarProcessados != 0 or valorPagoAnuladoRestosPagarProcessados != 0)"
    
    camposMCE = "entidade.nome, exercicio.ano, empenho.numeroCadastro.numero, empenho(exercicio.ano,id),  empenho.recursoVinculo.recurso(numero,tipo,descricao,configuracao.id), tipoRegistro, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorEmLiquidadoBruto, valorEmLiquidadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados, recursoEmpenho(numero,tipo,descricao,configuracao.id)"
    dadosMCE = fonteMCE.busca(criterio: filtroMCE,campos: camposMCE).collect{it}
    
    percorrer (dadosMCE) { e ->
      empenho = e.empenho.numeroCadastro.numero + "/" + e.empenho.exercicio.ano
      recursoUsado = e.recursoEmpenho.numero ? e.recursoEmpenho : e.empenho.recursoVinculo.recurso
      recursoUsado = buscandoRecursoRelac_novo(recursoUsado)
      
      recursoTipo = recursoUsado.tipo
      recursoNumero = recursoUsado.numero
      recursoDescricao = recursoUsado.descricao
      
      se(agruparRecurso in ["2","3"]){
        recursoAgrupado = buscandoRecursoPai(recursoUsado)
        recursoNumero = recursoAgrupado.numero
        recursoDescricao = recursoAgrupado.descricao
      }
      
      valorEmpenhado = 0;
      valorLiquidado = 0;
      valorPago = 0;
      
      valorEmpenhado += e.valorEmpenhadoBruto;
      valorEmpenhado -= e.valorEmpenhadoAnulado;
      valorLiquidado += e.valorLiquidadoBruto;
      valorLiquidado -= e.valorLiquidadoAnulado;
      
      valorEmpenhado += e.valorInscritoRestosPagarNaoProcessados;
      valorEmpenhado += e.valorInscritoRestosPagarNaoProcessadosEmLiquidacao;
      valorEmpenhado += e.valorInscritoRestosPagarProcessados;
      valorLiquidado += e.valorInscritoRestosPagarProcessados;
      valorEmpenhado -= e.valorCanceladoRestosPagarNaoProcessados;
      valorEmpenhado -= e.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao;
      valorEmpenhado -= e.valorCanceladoRestosPagarProcessados;
      valorLiquidado -= e.valorCanceladoRestosPagarProcessados;
      valorPago += e.valorBaixadoBruto;
      valorPago -= e.valorBaixadoAnulado;
      valorPago += e.valorRetidoBruto;
      valorPago -= e.valorRetidoAnulado;
      valorPago += e.valorPagoRestosPagarNaoProcessados;
      valorPago -= e.valorPagoAnuladoRestosPagarNaoProcessados;
      valorPago += e.valorPagoRestosPagarProcessados;
      valorPago -= e.valorPagoAnuladoRestosPagarProcessados;
      
      se (e.exercicio.ano > e.empenho.exercicio.ano){
        valorPago -= (e.valorRetidoBruto + e.valorRetidoAnulado);
      }
      
      recursoTipo = recursoTipo == "VINCULADO" ? "TOTAL DOS RECURSOS VINCULADOS (II)" : "TOTAL DOS RECURSOS NÃO VINCULADOS (I)"
      chaveRecurso = [empenho:empenho, recursoNumero:recursoNumero, recursoDescricao:recursoDescricao, recursoTipo:recursoTipo]
      
      se (mapaEmpenhos[chaveRecurso]){
        mapaEmpenhos[chaveRecurso].empenhado += valorEmpenhado;
        mapaEmpenhos[chaveRecurso].liquidado += valorLiquidado;
        mapaEmpenhos[chaveRecurso].pago += valorPago;
        mapaEmpenhos[chaveRecurso].recurso << recursoNumero
      }senao{
        mapaEmpenhos[chaveRecurso] = [
          ano: e.empenho.exercicio.ano,
          recurso: [recursoNumero],
          empenhado: valorEmpenhado,
          liquidado: valorLiquidado,
          pago: valorPago,
          tipoRecurso: recursoTipo
        ]
      }
    }
    
    fonteSDR = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
    filtroSDR = Criterio.onde("entidade.id").igual(enti.toInteger())/*.e("contaBancariaEntidade.id").naoEhNulo()*/
    imprimir "filtroSDR: $filtroSDR"
    camposSDR = "saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, recurso(numero, descricao,tipo),enquadramento, retencaoExercicio.id, receitaExtraExercicio.id, entidade.nome"
    dadosSDR = fonteSDR.busca(criterio: filtroSDR, campos:camposSDR, parametros:["dataInicial":dataTerminoPeriodo_saldoDispo,"dataFinal":dataTerminoPeriodo_saldoDispo])
    
    percorrer (dadosSDR) { i ->
      recursoUsado = buscandoRecursoRelac_novo(i.recurso)
      
      numeroRecurso = recursoUsado.numero//i.recurso.numero
      descricaoRecurso = recursoUsado.descricao//i.recurso.descricao
      tipoRecurso = recursoUsado.tipo
      
      se(agruparRecurso in ["2","3"]){
        recursoAgrupado = buscandoRecursoPai(recursoUsado)
        numeroRecurso = recursoAgrupado.numero
        descricaoRecurso = recursoAgrupado.descricao
      }
      
      se(i.enquadramento=='DISPONIVEL'){
        disponibilidadeCaixa_bruto = i.saldoAtual
        obg_demaisObrigacoes_financ = 0
      }senao{
        disponibilidadeCaixa_bruto = 0
        se (("$i.retencaoExercicio.id"!="0") || ("$i.receitaExtraExercicio.id" != "0")){
          obg_demaisObrigacoes_financ = i.saldoAtual
        }senao{
          obg_demaisObrigacoes_financ = 0
        }
      }
      
      tipoRecurso = tipoRecurso == "VINCULADO" ? "TOTAL DOS RECURSOS VINCULADOS (II)" : "TOTAL DOS RECURSOS NÃO VINCULADOS (I)"
      chaveRecurso = [numero:numeroRecurso, descricao:descricaoRecurso, tipo:tipoRecurso]
      
      //Alimentando mapaDisponibilidades com as valores da fonte saldosDisponibilidadeRecursos.busca()
      se (mapaDisponibilidades[chaveRecurso]){
        mapaDisponibilidades[chaveRecurso].disponibilidadeCaixa_bruto += disponibilidadeCaixa_bruto
        mapaDisponibilidades[chaveRecurso].obg_demaisObrigacoes_financ += obg_demaisObrigacoes_financ
      }senao{
        imprimir "a: $numeroRecurso -- $descricaoRecurso -- $tipoRecurso"
        
        mapaDisponibilidades[chaveRecurso] = [
          descricao: descricaoRecurso,
          disponibilidadeCaixa_bruto: disponibilidadeCaixa_bruto,
          obg_restoPagarLiquidadoNPago_anterior: 0,
          obg_restoPagarLiquidadoNPago_exercicio: 0,
          obg_restoPagarEmpenhadoNLiquidado_anterior: 0,
          restoPagarEmpenhadoNLiquidado_exercicio: 0,
          obg_demaisObrigacoes_financ: obg_demaisObrigacoes_financ,
          tipoRecurso: tipoRecurso
        ]
      }
    }
  }
  
  mapaEmpenhos.each{ k,v->
    obg_restoPagarLiquidadoNPago_anterior = 0
    obg_restoPagarLiquidadoNPago_exercicio = 0
    obg_restoPagarEmpenhadoNLiquidado_anterior = 0
    restoPagarEmpenhadoNLiquidado_exercicio = 0
    
    se (v.ano==exercicio){
      obg_restoPagarLiquidadoNPago_exercicio = v.liquidado - v.pago
      restoPagarEmpenhadoNLiquidado_exercicio = v.empenhado - v.liquidado
    }senao{
      obg_restoPagarLiquidadoNPago_anterior = v.liquidado - v.pago
      obg_restoPagarEmpenhadoNLiquidado_anterior = v.empenhado - v.liquidado
    }
    
    //Caso o recurso existir no mapa de empenhos e não existir na fonte saldosDisponibilidadeRecursos.busca(),
    //ele também é adicionado no mapaDisponibilidade
    
    chaveRecurso = [
      numero: k.recursoNumero,
      descricao: k.recursoDescricao,
      tipo: k.recursoTipo
    ]
    
    se(!mapaDisponibilidades[chaveRecurso]){
      mapaDisponibilidades[chaveRecurso] = [
        descricao: k.recursoNumero,
        disponibilidadeCaixa_bruto: 0,
        obg_restoPagarLiquidadoNPago_anterior: 0,
        obg_restoPagarLiquidadoNPago_exercicio: 0,
        obg_restoPagarEmpenhadoNLiquidado_anterior: 0,
        restoPagarEmpenhadoNLiquidado_exercicio: 0,
        obg_demaisObrigacoes_financ: 0,
        tipoRecurso: v.tipoRecurso
      ]
    }
    
    mapaDisponibilidades[chaveRecurso].obg_restoPagarLiquidadoNPago_anterior+=obg_restoPagarLiquidadoNPago_anterior
    mapaDisponibilidades[chaveRecurso].obg_restoPagarLiquidadoNPago_exercicio+=obg_restoPagarLiquidadoNPago_exercicio
    mapaDisponibilidades[chaveRecurso].obg_restoPagarEmpenhadoNLiquidado_anterior+=obg_restoPagarEmpenhadoNLiquidado_anterior
    mapaDisponibilidades[chaveRecurso].restoPagarEmpenhadoNLiquidado_exercicio+=restoPagarEmpenhadoNLiquidado_exercicio
  }
  
  mapaDisponibilidades.each{k,v->
    se (Numeros.absoluto(v.disponibilidadeCaixa_bruto) + 
        Numeros.absoluto(v.obg_restoPagarLiquidadoNPago_anterior) + 
        Numeros.absoluto(v.obg_restoPagarLiquidadoNPago_exercicio) + 
        Numeros.absoluto(v.obg_restoPagarEmpenhadoNLiquidado_anterior) + 
        Numeros.absoluto(v.restoPagarEmpenhadoNLiquidado_exercicio) + 
        Numeros.absoluto(v.obg_demaisObrigacoes_financ) > 0){
      
      fonteModelo11.inserirLinha([
        recurso: k.numero,
        descricao: k.descricao,
        disponibilidadeCaixa_bruto: v.disponibilidadeCaixa_bruto,
        obg_restoPagarLiquidadoNPago_anterior: v.obg_restoPagarLiquidadoNPago_anterior,
        obg_restoPagarLiquidadoNPago_exercicio: v.obg_restoPagarLiquidadoNPago_exercicio,
        obg_restoPagarEmpenhadoNLiquidado_anterior: v.obg_restoPagarEmpenhadoNLiquidado_anterior,
        obg_demaisObrigacoes_financ: v.obg_demaisObrigacoes_financ,
        restoPagarEmpenhadoNLiquidado_exercicio: v.restoPagarEmpenhadoNLiquidado_exercicio,
        empenhosNLiquidado_cancelado: 0,
        tipoRecurso: k.tipo,
        entidade: entidadesNomes.join(" // "),
        exercicio: exercicio,
        poderTexto: poderTexto
      ])
    }
  }
}


retornar fonteModelo11