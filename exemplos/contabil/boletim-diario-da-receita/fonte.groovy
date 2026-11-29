utilitarios = Scripts.utilitarios_contabil_cloud.importar()
siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [ 
  receitaDescricao: Esquema.caracter, 
  receitaNumero: Esquema.caracter,
  valorArrecadadodoDia: Esquema.numero,
  valorArrecadadodoMes: Esquema.numero,
  valorArrecadadodoAno: Esquema.numero,
  valorSaldodoDiaEntidade: Esquema.numero,
  valorSaldodoMesEntidade: Esquema.numero,
  valorSaldodoAnoEntidade: Esquema.numero,
  valorTotalExtraDia: Esquema.numero,
  valorTotalExtraMes: Esquema.numero,
  valorTotalExtraAno: Esquema.numero,
  listaDeducoes: Esquema.objeto([ 
    descricao: Esquema.caracter,
    valorAno: Esquema.numero,
    valorMes: Esquema.numero,
    valorDia: Esquema.numero 
  ]),
  listaAssinaturas: Esquema.objeto([ 
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter 
  ]),
  tipoRegistro: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter 
]

fonte = Dados.dinamico.v2.novo(esquema);


// Organiza os parâmetros inseridos pelo usuário
p_entidade           = parametros.p_entidade?.selecionado?.valor?:null;
p_exercicio          = parametros.p_exercicio?.valor?:null;
p_data     		     = parametros.p_data?.valor?:null;
p_numBoletim         = parametros.p_numBoletim?.valor?:null;
p_demonstrarReceitas = parametros.p_demonstrarReceitas.selecionado.valor?:"O";
codigoAssinatura     = parametros.codigoAssinatura?.valor?:null;
pConsiderarAnulacoes = parametros.pConsiderarAnulacoes.selecionado?.valor

//imprimir "p_entidade: $p_entidade"
//imprimir "p_exercicio: $p_exercicio"
//imprimir "p_data: $p_data"
//imprimir "p_numBoletim: $p_numBoletim"
//imprimir "codigoAssinatura: $codigoAssinatura"


// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
//imprimir "listaAssinaturas: $listaAssinaturas"


def ultimoDiaMes = { mes, ano ->
  mes = mes.toInteger();
  ano = ano.toInteger();
  if(mes == 12){
    ultimoDia = Datas.data(ano,mes,31)
  }else{
    ultimoDia = (Datas.data(ano,(mes+1),1) - 1.dia)
  }
  return ultimoDia
}

mesFinal = p_data.format("MM").toInteger()


valorTotalDia     = 0.0
valorDevolucaoDia = 0.0
valorTotalMes     = 0.0
valorDevolucaoMes = 0.0
valorTotalAno     = 0.0
valorDevolucaoAno = 0.0

mapReceitas = [:]
mapDeducoes = [:]


if(p_demonstrarReceitas in ["O","A"]){
  
  for(mes in 1..mesFinal) {
    
    dtInicial = "$p_exercicio-${String.format("%02d",mes)}-01" 
    
    if(mes == mesFinal){
      dtFinal = "${p_data.format("yyyy-MM-dd")}"
    }else{
      dtFinal = ultimoDiaMes(mes,p_exercicio).formatar('yyyy-MM-dd')
    }
    
    
    camposMovimentacaoContabilReceita  = "exercicio(ano), entidade(id, nome), tipoRegistro, dataMovimentacao, valorArrecadado, valorArrecadadoAnulado, "
    camposMovimentacaoContabilReceita += "valorArrecadadoDeducao, valorArrecadadoAnuladoDeducao, valorDevolucaoReceita, "
    camposMovimentacaoContabilReceita += "valorArrecadadoRetencaoTotal, valorAnuladoArrecadadoRetencaoTotal,deducaoExercicio.deducaoReceita.id, "
    camposMovimentacaoContabilReceita += "naturezaReceita.numero, receita.natureza.numero,receita.natureza.descricao,deducaoExercicio.deducaoReceita.descricao "
    
    criterioMovimentacaoContabil = "exercicio.ano = $p_exercicio and entidade.id = $p_entidade and dataMovimentacao >= $dtInicial and dataMovimentacao <= $dtFinal" 
    
    dadosMovimentacaoContabil = Dados.contabilidade.v1.movimentacaoContabilReceita.busca(campos: camposMovimentacaoContabilReceita, criterio: criterioMovimentacaoContabil, ordenacao: "receita.natureza.numero asc")
    
    for (ft in dadosMovimentacaoContabil) { 
      
      chaveReceitas = [ 
        id: ft.receita.natureza.id, 
        numero: ft.receita.natureza.numero,
        descricao: ft.receita.natureza.descricao,
        tipoRegistro: "ORCAMENTARIA"
      ]
      
      if (ft.naturezaReceita.numero == ft.receita.natureza.numero) {
        
        valorArrecadadodoAno       = 0.0
        valorDeducaoDevolucaodoAno = 0.0
        valorArrecadadodoMes       = 0.0
        valorDeducaoDevolucaodoMes = 0.0
        valorArrecadadodoDia       = 0.0
        valorDeducaoDevolucaodoDia = 0.0
        
        if (ft.tipoRegistro == 'ARRECADACAO') {
          
          
          valorArrecadadoAnulado = 0
          valorAnuladoArrecadadoRetencaoTotal = 0
          if (pConsiderarAnulacoes == "SIM") {
            valorArrecadadoAnulado = ft.valorArrecadadoAnulado
            valorAnuladoArrecadadoRetencaoTotal = ft.valorAnuladoArrecadadoRetencaoTotal
          }
          
          valorArrecadadodoAno = ft.valorArrecadado - valorArrecadadoAnulado + ft.valorArrecadadoRetencaoTotal - valorAnuladoArrecadadoRetencaoTotal
          
          valorArrecadadodoMes = (ft.dataMovimentacao.format('MM') == p_data.format('MM') ? (ft.valorArrecadado - valorArrecadadoAnulado + ft.valorArrecadadoRetencaoTotal - valorAnuladoArrecadadoRetencaoTotal) : 0.0)
          
          valorArrecadadodoDia = (ft.dataMovimentacao == p_data ? (ft.valorArrecadado - valorArrecadadoAnulado + ft.valorArrecadadoRetencaoTotal - valorAnuladoArrecadadoRetencaoTotal) : 0.0)
          
          valorTotalDia += valorArrecadadodoDia
          valorTotalMes += valorArrecadadodoMes
          valorTotalAno += valorArrecadadodoAno
          
          if(mapReceitas[chaveReceitas]) {
            mapReceitas[chaveReceitas] << [ 
              receitaDescricao: ft.receita.natureza.descricao,
              receitaNumero: ft.receita.natureza.numero,
              valorArrecadadodoAno: mapReceitas[chaveReceitas].valorArrecadadodoAno + valorArrecadadodoAno,                           
              valorArrecadadodoMes: mapReceitas[chaveReceitas].valorArrecadadodoMes + valorArrecadadodoMes,
              valorArrecadadodoDia: mapReceitas[chaveReceitas].valorArrecadadodoDia + valorArrecadadodoDia,
              listaDeducoes: ""
            ] 
          } else {
            mapReceitas[chaveReceitas] = [ 
              receitaDescricao: ft.receita.natureza.descricao,
              receitaNumero: ft.receita.natureza.numero,
              valorArrecadadodoAno: valorArrecadadodoAno,                           
              valorArrecadadodoMes: valorArrecadadodoMes,
              valorArrecadadodoDia: valorArrecadadodoDia,
              listaDeducoes: ""
            ] 
          }
          
        }
        
        if (ft.deducaoExercicio.deducaoReceita.id > 0) {
          
          chaveDeducoes = [ 
            id: ft.deducaoExercicio.deducaoReceita.id, 
            numero: ft.receita.natureza.numero 
          ]
          
          if (ft.tipoRegistro == 'ARRECADACAO') {
            
            valorArrecadadoAnuladoDeducao = 0
            if (pConsiderarAnulacoes == "SIM") {
              valorArrecadadoAnuladoDeducao = ft.valorArrecadadoAnuladoDeducao
            }
            
            valorDeducaoDevolucaodoAno = ft.valorArrecadadoDeducao - valorArrecadadoAnuladoDeducao
            
            valorDeducaoDevolucaodoMes = (ft.dataMovimentacao.format('MM') == p_data.format('MM') ? (ft.valorArrecadadoDeducao - valorArrecadadoAnuladoDeducao) : 0.0)
            
            valorDeducaoDevolucaodoDia = (ft.dataMovimentacao == p_data ? (ft.valorArrecadadoDeducao - valorArrecadadoAnuladoDeducao) : 0.0)
            
            valorDevolucaoDia += valorDeducaoDevolucaodoDia
            valorDevolucaoMes += valorDeducaoDevolucaodoMes
            valorDevolucaoAno += valorDeducaoDevolucaodoAno
            
          }
          
          else if (ft.tipoRegistro == 'DEVOLUCAO') {
            
            valorDeducaoDevolucaodoAno = ft.valorDevolucaoReceita
            
            valorDeducaoDevolucaodoMes =  (ft.dataMovimentacao.format('MM') == p_data.format('MM') ? (ft.valorDevolucaoReceita) : 0.0)
            
            valorDeducaoDevolucaodoDia = (ft.dataMovimentacao == p_data ? (ft.valorDevolucaoReceita) : 0.0)
            
            valorDevolucaoDia += valorDeducaoDevolucaodoDia
            valorDevolucaoMes += valorDeducaoDevolucaodoMes
            valorDevolucaoAno += valorDeducaoDevolucaodoAno
            
          }
          
          if(mapDeducoes[chaveDeducoes]) {
            mapDeducoes[chaveDeducoes] << [ 
              descricao: ft.deducaoExercicio.deducaoReceita.descricao,
              valorAno: mapDeducoes[chaveDeducoes].valorAno + valorDeducaoDevolucaodoAno,
              valorMes: mapDeducoes[chaveDeducoes].valorMes + valorDeducaoDevolucaodoMes,                           
              valorDia: mapDeducoes[chaveDeducoes].valorDia + valorDeducaoDevolucaodoDia
            ] 
          } else {
            mapDeducoes[chaveDeducoes] = [ 
              descricao: ft.deducaoExercicio.deducaoReceita.descricao,
              valorAno: valorDeducaoDevolucaodoAno,
              valorMes: valorDeducaoDevolucaodoMes,                           
              valorDia: valorDeducaoDevolucaodoDia
            ] 
          }
        }
      }
    }
  }
}

valorSaldodoDiaEntidade = (valorTotalDia - valorDevolucaoDia)?:0.0
valorSaldodoMesEntidade = (valorTotalMes - valorDevolucaoMes)?:0.0
valorSaldodoAnoEntidade = (valorTotalAno - valorDevolucaoAno)?:0.0


valorTotalExtraDia = 0.0
valorTotalExtraMes = 0.0
valorTotalExtraAno = 0.0

if(p_demonstrarReceitas in ["E","A"]) {
  
  mapAnulacoes = [:]
  if (pConsiderarAnulacoes == "SIM") {
    fonteAnlArrecadExtra = Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacaosExtrasOrcamentarias;
    
    camposAnlArrecadExtra  = "receitaAnulacaoArrecadacao.anulacaoArrecadacao.arrecadacao.id,receitaAnulacaoArrecadacao.valor, recursoVinculo(id,valor), receitaAnulacaoArrecadacao.exercicio.ano, receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao, "
    camposAnlArrecadExtra += "receitaAnulacaoArrecadacao.entidade(id),receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id"
    
    ordenacaoAnlArrecadExtra = "receitaAnulacaoArrecadacao.entidade.id,receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.id asc"
    
    filtroAnlArrecadExtra = "receitaAnulacaoArrecadacao.entidade.id = $p_entidade and receitaAnulacaoArrecadacao.exercicio.ano = $p_exercicio and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data <= ${p_data.format("yyyy-MM-dd")}" 
    
    dadosAnlArrecadExtra = fonteAnlArrecadExtra.busca(campos: camposAnlArrecadExtra,ordenacao: ordenacaoAnlArrecadExtra, criterio: filtroAnlArrecadExtra)
    
    for(ft in dadosAnlArrecadExtra) {
      
      valorAnulacao = ft?.recursoVinculo?.valor?:0.0
      
      chaveAnulacoes = [ 
        id: ft.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id,                     
        descricao: ft.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao,
        idArrecadacao: ft.receitaAnulacaoArrecadacao.anulacaoArrecadacao.arrecadacao.id
      ]
      
      if(mapAnulacoes[chaveAnulacoes]) {
        mapAnulacoes[chaveAnulacoes] << [ valorAnulacao: mapAnulacoes[chaveAnulacoes].valorAnulacao + valorAnulacao ]
      }else{
        mapAnulacoes[chaveAnulacoes] = [ valorAnulacao: valorAnulacao ]
      }
    }
  }
  
  fonteArrecadacoesExtra = Dados.contabilidade.v1.recursos.receitas.arrecadacoesExtrasOrcamentarias;
  
  camposArrecadacoesExtra  = "recursoVinculo(id,valor), receitaArrecadacao.entidade(id), receitaArrecadacao.arrecadacao(id,data), "
  camposArrecadacoesExtra += "receitaArrecadacao.receitaExtraExercicio.receitaExtra(id,descricao)"
  
  filtroArrecadacoesExtra = "receitaArrecadacao.exercicio.ano = $p_exercicio and receitaArrecadacao.entidade.id = $p_entidade and receitaArrecadacao.arrecadacao.data <= ${p_data.format("yyyy-MM-dd")}"
  
  dadosArrecadacoesExtra = fonteArrecadacoesExtra.busca(campos: camposArrecadacoesExtra,criterio: filtroArrecadacoesExtra)

  for(ft in dadosArrecadacoesExtra) {
    
    valorAnulacao = 0.0
    valorRealizado = 0.0
    
    valorArrecadadodoAno       = 0.0
    valorDeducaoDevolucaodoAno = 0.0
    valorArrecadadodoMes       = 0.0
    valorDeducaoDevolucaodoMes = 0.0
    valorArrecadadodoDia       = 0.0
    valorDeducaoDevolucaodoDia = 0.0
    
    descricaoExtra = ft.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao?:"" 
    
    valorRealizado = ft.recursoVinculo.valor?:0.0
    
    chaveAnulacao = [  
      id: ft.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id,
      descricao: ft.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao,
      idArrecadacao: ft.receitaArrecadacao.arrecadacao.id
    ] 
     
    if(mapAnulacoes[chaveAnulacao]) {
      valorAnulacao = mapAnulacoes[chaveAnulacao].valorAnulacao
    }
    
    chaveExtra = [  
      id: ft.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id,
      numero: "",
      descricao: ft.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao,
      tipoRegistro: "EXTRAORCAMENTARIA" 
    ] 
    
    valorArrecadadodoAno = (valorRealizado - valorAnulacao)
    
    valorArrecadadodoMes = (ft.receitaArrecadacao.arrecadacao.data.format('MM') == p_data.format('MM') ? (valorRealizado - valorAnulacao) : 0.0)
    
   
    valorArrecadadodoDia = (ft.receitaArrecadacao.arrecadacao.data == p_data ? (valorRealizado - valorAnulacao) : 0.0)
    
    valorTotalExtraDia += valorArrecadadodoDia
    valorTotalExtraMes += valorArrecadadodoMes
    valorTotalExtraAno += valorArrecadadodoAno
    
    
    if(mapReceitas[chaveExtra]) {
      mapReceitas[chaveExtra] << [
        receitaDescricao: ft.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao,
        receitaNumero: "",
        valorArrecadadodoAno: mapReceitas[chaveExtra].valorArrecadadodoAno + valorArrecadadodoAno,
        valorArrecadadodoMes: mapReceitas[chaveExtra].valorArrecadadodoMes + valorArrecadadodoMes,
        valorArrecadadodoDia: mapReceitas[chaveExtra].valorArrecadadodoDia + valorArrecadadodoDia,
        listaDeducoes: "" 
      ]
      
    } else { 
      mapReceitas[chaveExtra] = [ 
        receitaDescricao: ft.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao,
        receitaNumero: "",
        valorArrecadadodoAno: valorArrecadadodoAno,
        valorArrecadadodoMes: valorArrecadadodoMes,
        valorArrecadadodoDia: valorArrecadadodoDia,
        listaDeducoes: "" 
      ]
    }
    
  }
  
}

//imprimir valorTotalExtraDia
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio)
idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"}
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita)

if(!mapReceitas.isEmpty()){
  
  for(map in mapReceitas) {
    
    listaDeducoes = mapDeducoes.findAll{ it.key.numero == map.key.numero }.collect{it.value}
    //imprimir "listaDeducoes:" +  listaDeducoes
    
    fonte.inserirLinha([
      
      receitaDescricao: map.value.receitaDescricao,
      receitaNumero: ( map.key.tipoRegistro == "EXTRAORCAMENTARIA" ? map.value.receitaNumero : utilitarios.formatarCampo(mascaraNaturezaReceita,map.value.receitaNumero) ),
      valorArrecadadodoDia: map.value.valorArrecadadodoDia,
      valorArrecadadodoMes: map.value.valorArrecadadodoMes,
      valorArrecadadodoAno: map.value.valorArrecadadodoAno,
      valorSaldodoDiaEntidade: valorSaldodoDiaEntidade,
      valorSaldodoMesEntidade: valorSaldodoMesEntidade,
      valorSaldodoAnoEntidade: valorSaldodoAnoEntidade,
      valorTotalExtraDia: valorTotalExtraDia,
      valorTotalExtraMes: valorTotalExtraMes,
      valorTotalExtraAno: valorTotalExtraAno,
      listaDeducoes: listaDeducoes,
      tipoRegistro: ( map.key.tipoRegistro == "ORCAMENTARIA" ? "1" : "2" ),
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ])
    
    //imprimir "key: $map.key - value: $map.value" 
    
  } 
}else{
  
  chaveReceitas = [
    id: 0, 
    numero: 0,
    descricao: "Nenhum registro encontrado",
    tipoRegistro: "ORCAMENTARIA"
  ]
  
  mapReceitas[chaveReceitas] = [
    receitaDescricao: "Nenhum registro encontrado",
    receitaNumero: "",
    valorArrecadadodoAno: 0.0,                           
    valorArrecadadodoMes: 0.0,
    valorArrecadadodoDia: 0.0,
    listaDeducoes: ""
  ]
  
  chaveExtra = [
    id: 1, 
    numero: 0,
    descricao: "Nenhum registro encontrado",
    tipoRegistro: "EXTRAORCAMENTARIA"
  ]
  
  mapReceitas[chaveExtra] = [
    receitaDescricao: "Nenhum registro encontrado",
    receitaNumero: "",
    valorArrecadadodoAno: 0.0,                           
    valorArrecadadodoMes: 0.0,
    valorArrecadadodoDia: 0.0,
    listaDeducoes: ""
  ]
  
  for(map in mapReceitas) {
    
    listaDeducoes = mapDeducoes.findAll{ it.key.numero == map.key.numero }.collect{it.value}
    
    fonte.inserirLinha([
      receitaDescricao: map.value.receitaDescricao,
      receitaNumero: map.value.receitaNumero,
      valorArrecadadodoDia: map.value.valorArrecadadodoDia,
      valorArrecadadodoMes: map.value.valorArrecadadodoMes,
      valorArrecadadodoAno: map.value.valorArrecadadodoAno,
      valorSaldodoDiaEntidade: valorSaldodoDiaEntidade,
      valorSaldodoMesEntidade: valorSaldodoMesEntidade,
      valorSaldodoAnoEntidade: valorSaldodoAnoEntidade,
      valorTotalExtraDia: valorTotalExtraDia,
      valorTotalExtraMes: valorTotalExtraMes,
      valorTotalExtraAno: valorTotalExtraAno,
      listaDeducoes: listaDeducoes,
      tipoRegistro: ( map.key.tipoRegistro == "ORCAMENTARIA" ? "1" : "2" ),
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ])
  }
}


//imprimir "valorSaldodoDiaEntidade: " + valorSaldodoDiaEntidade
//imprimir "valorSaldodoMesEntidade: " + valorSaldodoMesEntidade
//imprimir "valorSaldodoAnoEntidade: " + valorSaldodoAnoEntidade

//imprimir "valorExtraDia: " + valorTotalExtraDia 
//imprimir "valorExtraMes: " + valorTotalExtraMes
//imprimir "valorExtraAno: " + valorTotalExtraAno

//imprimir "mapReceitas: " + mapReceitas

retornar fonte