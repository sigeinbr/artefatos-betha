p_entidade = parametros.p_entidade.selecionado.valor
p_dataIni = parametros.p_dataIni?.valor?.formatar("yyyy-MM-dd")?:null
p_dataFin = parametros.p_dataFin?.valor?.formatar("yyyy-MM-dd")?:null
p_organograma = parametros.p_organograma?.selecionados?.valor?:null
se(p_organograma){
  p_organograma = p_organograma.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
}

esquema = [
  numContrato: Esquema.numero,
  anoContrato: Esquema.caracter,
  dtAssinatura: Esquema.caracter,
  numProcesso: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  nomeForn: Esquema.caracter,
  dataIniVigencia: Esquema.caracter,
  dataFinVigencia: Esquema.caracter,
  valorOriginal: Esquema.numero,
  valorAditivo: Esquema.numero,
  valorAtualizado: Esquema.numero,
  situacao: Esquema.caracter,
  orgNumero: Esquema.caracter,
  orgDescricao: Esquema.caracter,
  inconsistente: Esquema.caracter,
  inconsistenteAditivo: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteOrganograma = Dados.contratos.v1.contratacao.organograma;
filtroOrganograma = "contratacao.entidade.id = $p_entidade"

se(p_dataIni){
  filtroOrganograma += " and contratacao.dataAssinatura >= $p_dataIni"
}
se(p_dataFin){
  filtroOrganograma += " and contratacao.dataAssinatura <= $p_dataFin"
}
se(p_organograma){
  filtroOrganograma += " and organograma.id in ($p_organograma)"
}

valorAditivo = 0
inconsistente = ""
inconsistenteAditivo = ""

dadosOrganograma = fonteOrganograma.busca(
  criterio: filtroOrganograma,
  campos: "contratacao(id, sequencial, numeroTermo, ano, dataAssinatura, processoAdministrativo(numeroProcesso, parametroExercicio(exercicio)), tipoInstrumento(classificacao), fornecedor(pessoa(nome)), dataInicioVigencia, dataFimVigencia, dataNovaVigenciaFinal, valorOriginal, valorAditivos, valorSolFornec, situacao), organograma(numero, descricao)"
)

percorrer (dadosOrganograma) { co ->
  
  tipoInstrumentosValidos = ["CONTRATO_TERMO_INICIAL", "CONTRATO", "CARTA_CONTRATO", "SEM_TERMO"]
  
  se((!tipoInstrumentosValidos.contains(co.contratacao.tipoInstrumento.classificacao))){
    continuar()
  }
  
  //Busca os valores dos itens do aditivo
  fonteContratacoes = Dados.contratos.v1.contratacoes.itens;
  dadosContratacoes = fonteContratacoes.busca(
    criterio: "contratacao.id = $co.contratacao.id",
    campos: "vlAditivo"
  )
  totalAditivosItens = dadosContratacoes.collect{it.vlAditivo}.sum()?:0
  imprimir "totalAditivosItens - " + totalAditivosItens
  
  fonteAditivos = Dados.contratos.v1.contratacoes.aditivos
  filtroAditivos = "contratacao.id = $co.contratacao.id"
  dadosAditivos = fonteAditivos.busca(
    criterio: filtroAditivos,
    campos: "valorAditivo"
  )
  
  totalAditivosManual = dadosAditivos.collect{it.valorAditivo}.sum()?:0
  imprimir "totalAditivosManual - " + totalAditivosManual
  
  inconsistenteAditivo = "NAO"
  
  
  se(totalAditivosItens != totalAditivosManual){
      inconsistenteAditivo = "SIM"
    }
  //
  
  ////Busca os valores dos itens do contrato
  inconsistente = ""
  
  fonteItens = Dados.contratos.v1.contratacoes.itens
  filtroItens = "contratacao.id = $co.contratacao.id"
  dadosItens = fonteItens.busca(
    criterio: filtroItens,
    campos: "quantidade, valorUnitarioPercentual"
  )
  
  totalContratoManual = (dadosItens ?: [])
  .collect { (it.quantidade ?: 0) * (it.valorUnitarioPercentual ?: 0) }
  .sum() ?: 0
  
  inconsistente = Numeros.arredonda(co.contratacao.valorOriginal, 2) == Numeros.arredonda(totalContratoManual, 2) ? "NAO" : "SIM"
  
  numContrato = co.contratacao?.numeroTermo?:null
  anoContrato = co.contratacao?.ano?:""
  dtAssinatura = co.contratacao.dataAssinatura.formatar("dd/MM/yyyy")
  numProcesso = co.contratacao?.processoAdministrativo?.numeroProcesso?:""
  anoProcesso = co.contratacao?.processoAdministrativo?.parametroExercicio?.exercicio?:""
  nomeForn = co.contratacao.fornecedor.pessoa.nome
  dataIniVigencia = tipoInstrumentosValidos == "SEM_TERMO"
  ? (co.contratacao.dataInicioVigencia != Datas.data(1800,1,1)
     ? co.contratacao.dataInicioVigencia.formatar("dd/MM/yyyy")
     : co.contratacao.dataAssinatura.formatar("dd/MM/yyyy"))
  : (co.contratacao.dataInicioVigencia != Datas.data(1800,1,1)
     ? co.contratacao.dataInicioVigencia.formatar("dd/MM/yyyy")
     : co.contratacao.dataAssinatura.formatar("dd/MM/yyyy"))
  dataFinVigencia = co.contratacao.dataNovaVigenciaFinal != Datas.data(1800,1,1) ? co.contratacao.dataNovaVigenciaFinal.formatar("dd/MM/yyyy") : co.contratacao.dataFimVigencia != Datas.data(1800,1,1) ? co.contratacao.dataFimVigencia.formatar("dd/MM/yyyy") : ""
  valorOriginal = co.contratacao?.valorOriginal?:null
  valorAditivo = totalAditivosManual
  valorAtualizado = totalContratoManual + totalAditivosManual
  situacao = co.contratacao.situacao
  orgNumero = co.organograma.numero
  orgDescricao = co.organograma.descricao
  inconsistente = inconsistente
  inconsistenteAditivo = inconsistenteAditivo
  
  fonte.inserirLinha(
    numContrato: numContrato,
    anoContrato: anoContrato,
    dtAssinatura: dtAssinatura,
    numProcesso: numProcesso,
    anoProcesso: anoProcesso,
    nomeForn: nomeForn,
    dataIniVigencia: dataIniVigencia,
    dataFinVigencia: dataFinVigencia,
    valorOriginal: valorOriginal,
    valorAditivo: valorAditivo,
    valorAtualizado: valorAtualizado,
    situacao: situacao,
    orgNumero: orgNumero,
    orgDescricao: orgDescricao,
    inconsistente: inconsistente,
    inconsistenteAditivo: inconsistenteAditivo
    
  )
  
  imprimir "numContrato - " + numContrato
  imprimir "anoContrato - " + anoContrato
  imprimir "dtAssinatura - " + dtAssinatura
  imprimir "numProcesso - " + numProcesso
  imprimir "anoProcesso - " + anoProcesso
  imprimir "nomeForn - " + nomeForn
  imprimir "dataIniVigencia - " + dataIniVigencia
  imprimir "dataFinVigencia - " + dataFinVigencia
  imprimir "valorOriginal - " + valorOriginal
  imprimir "valorAditivo - " + valorAditivo
  imprimir "valorAtualizado - " + valorAtualizado
  imprimir "situacao - " + situacao
  imprimir "orgNumero - " + orgNumero
  imprimir "orgDescricao - " + orgDescricao
  imprimir "inconsistente - " + inconsistente
  imprimir "inconsistenteAditivo - " + inconsistenteAditivo
  imprimir "------------------------"
}

retornar fonte;