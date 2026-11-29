def relac = [:]
def mostraLogRelatorio = false
def logRelatorio = { etapa, payload ->
  if(mostraLogRelatorio){
    imprimir JSON.escrever([api: "relatorio", etapa: etapa, payload: payload])
  }
}

if(1==1){
  relac["10001"] = ["natRend": "10001","codDirf": "0561"]
  relac["10002"] = ["natRend": "10002","codDirf": "0588"]
  relac["10003"] = ["natRend": "10003","codDirf": "0588"]
  relac["10004"] = ["natRend": "10004","codDirf": "3562"]
  relac["10005"] = ["natRend": "10005","codDirf": "3533"]
  relac["10006"] = ["natRend": "10006","codDirf": "3533"]
  relac["10008"] = ["natRend": "10008","codDirf": "0588"]
  relac["10009"] = ["natRend": "10009","codDirf": "0561"]
  relac["10010"] = ["natRend": "10010","codDirf": "0561"]
  relac["11001"] = ["natRend": "11001","codDirf": "5936"]
  relac["11002"] = ["natRend": "11002","codDirf": "5928"]
  relac["11003"] = ["natRend": "11003","codDirf": "1895"]
  relac["11004"] = ["natRend": "11004","codDirf": "5204"]
  relac["11005"] = ["natRend": "11005","codDirf": "6904"]
  relac["11007"] = ["natRend": "11007","codDirf": "1895"]
  relac["12002"] = ["natRend": "12002","codDirf": "3223"]
  relac["12003"] = ["natRend": "12003","codDirf": "3223"]
  relac["12004"] = ["natRend": "12004","codDirf": "3556"]
  relac["12005"] = ["natRend": "12005","codDirf": "3579"]
  relac["12006"] = ["natRend": "12006","codDirf": "3579"]
  relac["12007"] = ["natRend": "12007","codDirf": "3579"]
  relac["12008"] = ["natRend": "12008","codDirf": "6891"]
  relac["12009"] = ["natRend": "12009","codDirf": "3540"]
  relac["12010"] = ["natRend": "12010","codDirf": "3540"]
  relac["12011"] = ["natRend": "12011","codDirf": "3540"]
  relac["12012"] = ["natRend": "12012","codDirf": "5565"]
  relac["12013"] = ["natRend": "12013","codDirf": "5565"]
  relac["12014"] = ["natRend": "12014","codDirf": "5565"]
  relac["12015"] = ["natRend": "12015","codDirf": "6891"]
  relac["12037"] = ["natRend": "12037","codDirf": "5232"]
  relac["12038"] = ["natRend": "12038","codDirf": "5232"]
  relac["12039"] = ["natRend": "12039","codDirf": "5232"]
  relac["12045"] = ["natRend": "12045","codDirf": "3277"]
  relac["13001"] = ["natRend": "13001","codDirf": "3208"]
  relac["13002"] = ["natRend": "13002","codDirf": "3208"]
  relac["13003"] = ["natRend": "13003","codDirf": "3208"]
  relac["13004"] = ["natRend": "13004","codDirf": "3208"]
  relac["13005"] = ["natRend": "13005","codDirf": "3208"]
  relac["13006"] = ["natRend": "13006","codDirf": "3208"]
  relac["13007"] = ["natRend": "13007","codDirf": "3208"]
  relac["13008"] = ["natRend": "13008","codDirf": "3208"]
  relac["13009"] = ["natRend": "13009","codDirf": "3208"]
  relac["13010"] = ["natRend": "13010","codDirf": "0588"]
  relac["13011"] = ["natRend": "13011","codDirf": "3208"]
  relac["13012"] = ["natRend": "13012","codDirf": "3208"]
  relac["13013"] = ["natRend": "13013","codDirf": "3208"]
  relac["13014"] = ["natRend": "13014","codDirf": "3208"]
  relac["13015"] = ["natRend": "13015","codDirf": "3208"]
  relac["13016"] = ["natRend": "13016","codDirf": "3208"]
  relac["13017"] = ["natRend": "13017","codDirf": "3208"]
  relac["13018"] = ["natRend": "13018","codDirf": "3208"]
  relac["13019"] = ["natRend": "13019","codDirf": "3208"]
  relac["13020"] = ["natRend": "13020","codDirf": "3208"]
  relac["13021"] = ["natRend": "13021","codDirf": "3208"]
  relac["13022"] = ["natRend": "13022","codDirf": "3208"]
  relac["13023"] = ["natRend": "13023","codDirf": "3208"]
  relac["13025"] = ["natRend": "13025","codDirf": "3208"]
  relac["13026"] = ["natRend": "13026","codDirf": "5299"]
  relac["13098"] = ["natRend": "13098","codDirf": "3208"]
  relac["13099"] = ["natRend": "13099","codDirf": "3208"]
  relac["14008"] = ["natRend": "14008","codDirf": "9385"]
}

def esquema = [
  credor : Esquema.caracter,
  cpf_cnpj : Esquema.caracter,
  entidade : Esquema.caracter,
  ent_cnpj : Esquema.caracter,
  info : Esquema.caracter,
  responsavel : Esquema.caracter,
  data : Esquema.caracter,
  valorPagamento: Esquema.numero,
  valorRetencao : Esquema.numero,
  lPagamentosRetencoes: Esquema.lista(
    Esquema.objeto([
      mes_pagamento : Esquema.caracter,
      cod_retencao : Esquema.caracter,
      valor_pagto : Esquema.numero,
      valor_retido : Esquema.numero
    ])),
  lTotalizadores: Esquema.lista(
    Esquema.objeto([
      cod_retencao : Esquema.caracter,
      cod_dirf : Esquema.caracter,
      valor_pagto : Esquema.numero,
      valor_retido : Esquema.numero
    ]))
]

def formatCpfCnpj = { registro ->
  def apenasAlfanumericos = registro?.toString()?.replaceAll(/[^A-Za-z0-9]/, '')?.toUpperCase() ?: ''

  switch (apenasAlfanumericos.size()) {
    case 14: // CNPJ Alfanumérico
    def (_, pt1, pt2, pt3, pt4, pt5) =
      (apenasAlfanumericos =~ /([A-Z0-9]{2})([A-Z0-9]{3})([A-Z0-9]{3})([A-Z0-9]{4})([0-9]{2})/)[0]
    return "${pt1}.${pt2}.${pt3}/${pt4}-${pt5}"

    case 11: // CPF (Continua estritamente numérico)
    def (_, pt1, pt2, pt3, pt4) =
      (apenasAlfanumericos =~ /([0-9]{3})([0-9]{3})([0-9]{3})([0-9]{2})/)[0]
    return "${pt1}.${pt2}.${pt3}-${pt4}"

    default:
      return registro
  }
}

def fonte = Dados.dinamico.v2.novo(esquema)
def exercicio   = parametros?.exercicio?.valor?:null
def consolidado = parametros?.consolidado?.valor?:null
def entidades   = parametros?.entidades?.valor?:null
def data        = parametros?.data?.valor?:Datas.data(exercicio,12,31)
def credor      = parametros?.credor?.valor?:null
def assinatura  = parametros?.assinatura?.valor?:null
def info        = parametros?.info?.valor?:""

def resolverParametroSN = { paramBruto, valorPadrao ->
  // Usa apenas os formatos de acesso já conhecidos como válidos neste script:
  // - ?.valor (padrão dos demais parâmetros do relatório)
  // - ?.selecionado?.valor (padrão de seleção usado internamente para 'layout')
  // Evita acessar propriedades que não existem no objeto de parâmetro (ex.: .codigo),
  // pois isso lança MissingPropertyException mesmo com o operador ?.
  def candidato = paramBruto?.selecionado?.valor ?: paramBruto?.valor
  def normalizado = "${candidato}".trim().toUpperCase()
    .replace("Ã","A").replace("Á","A").replace("Â","A")
  if(normalizado in ["S","SIM","TRUE","1","Y"]) return "S"
  if(normalizado in ["N","NAO","FALSE","0"]) return "N"
  return valorPadrao
}

// Parâmetro "Considerar pagamentos sem retenção" (CON-136046).
// "S" (SIM) = traz todos os comprovantes com VALOR BRUTO preenchido, com ou sem retenção.
// "N" (NÃO) = regra restritiva: só considera o comprovante se houver retenção na fonte (> 0). Default "S".
def considerarPagtoSemRetencao = resolverParametroSN(parametros?.considerar_pagto_sem_retencao, "S")

if(mostraLogRelatorio){
  imprimir JSON.escrever([api: "relatorio", etapa: "parametro_considerar_pagto_sem_retencao", payload: [
    bruto: parametros?.considerar_pagto_sem_retencao,
    resolvido: considerarPagtoSemRetencao
  ]])
}

def intervalorMeses = data != null ? 1..(data.mes()) : 1..12
def lDados = [].toSet()
def final layouts = ["PAGAMENTO_CREDITO_PESSOA_JURIDICA_ITENS","PAGAMENTO_CREDITO_PESSOA_FISICA_ITENS"]

if(data && "${exercicio}" != "${data.ano()}"){
  suspender("\n[ERRO] - O parâmetro 'exercício' e o exercício da data devem ser iguais!")
}

def cfgCarga = importar("ctb.efd.reinf.config.emergencial")
def configuracao = importar "ctb.efd.reinf.configuracao"
def lEntidades = null

if(entidades == null){
  lEntidades = Dados.contabilidade.v1.parametroEscrituracaoFiscalReinf.busca(
    campos: "entidade(id,nome,cnpj)"
  ).collect{ it.entidade }
}else{
  lEntidades = Dados.contabilidade.v1.parametroEscrituracaoFiscalReinf.busca(
    campos: "entidade(id,nome,cnpj)",
    criterio : "entidade.id in (${entidades})"
  ).collect{ it.entidade }
}

def lCredores = [].toSet()
if(credor != null){
  lCredores = Dados.contabilidade.v1.credores.busca(
    campos: "credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))" ,
    criterio: "id in (${credor.dividir(/,/).join(',')})"
  )
  .collect{
    it?.credorFisica?.pessoaFisica?.cpf?:it?.credorJuridica?.pessoaJuridica?.cnpj
  }.toSet()
}

for(layout in layouts){
  parametros.put('layout',['selecionado':['valor':layout]])
  for(ent in lEntidades){
    parametros.put('injetarEntidade',ent.id)
    for(mes in intervalorMeses){
      def dt = Datas.data(exercicio,mes,1)
      cfgCarga.registros(dt, layout, parametros)
      configuracao.integracao(parametros)
      def (dadosEnvioCP, dadosExclusao) = parametros.integracao.executar(parametros,false)

      if(!lCredores.isEmpty()){
        dadosEnvioCP = dadosEnvioCP.findAll{el ->
          lCredores.contains(el?.conteudo?.ideEstab?.ideBenef?.cnpjBenef ?: el?.conteudo?.ideEstab?.ideBenef?.cpfBenef)
        }
        if(dadosEnvioCP.isEmpty()) continue
      }

      lDados.add(dadosEnvioCP
                 .groupBy{el ->
                   return JSON.escrever([
                     cpfCnpj : el?.conteudo?.ideEstab?.ideBenef?.cnpjBenef ?: el?.conteudo?.ideEstab?.ideBenef?.cpfBenef,
                     nome : el?.conteudo?.ideEstab?.ideBenef?.nmBenef ?: "N/A"
                   ])
                 }
                 .collect{ k,v ->
                   def dadosUnicos = v.unique { it.idNegocio }
                   [
                     entidade : ent,
                     layout: layout,
                     mes: mes,
                     responsavel: parametros.dadosEntidadeEFD.responsavel,
                     credor: JSON.ler(k),
                     dados: dadosUnicos
                   ]
                 })
    }
  }
}

lDados = lDados.flatten()

lDados = lDados.collect{ ln ->
  def lPagamentosRetencoes = []

  if(ln.layout == "PAGAMENTO_CREDITO_PESSOA_FISICA_ITENS"){
    lPagamentosRetencoes = ln.dados.collect{ el ->
      def nData = el.vigencia.take(10).dividir(/\-/)
      def vlrIR = el?.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.vlrIR ?: 0
      def houveRetencao = (vlrIR ?: 0) > 0
      def valorPagtoBruto = el?.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.vlrRendBruto

      // Requisito 1.2.2.3 alterado (CON-136046): com o parâmetro "considerar_pagto_sem_retencao" = "S",
      // traz todos os comprovantes com VALOR BRUTO preenchido, com ou sem retenção.
      // Com "N", regra restritiva: o comprovante só entra no relatório se tiver retenção na fonte.
      // O valor pago nunca é zerado artificialmente: ou o comprovante entra com o valor bruto real,
      // ou é descartado por completo.
      if(considerarPagtoSemRetencao == "N" && !houveRetencao){
        return null
      }

      return [
        mes_pagamento : Datas.data(Integer.valueOf(nData[0]),Integer.valueOf(nData[1]),Integer.valueOf(nData[2])),
        cod_retencao : el?.conteudo?.ideEstab?.ideBenef?.idePgto?.natRend,
        valor_pagto : valorPagtoBruto,
        valor_retido : vlrIR,
        idNegocio: el.idNegocio  // Guardar para deduplicação global
      ]
    }
    .findAll{ it != null }
    .sort{el -> el.mes_pagamento}

  }else{
    lPagamentosRetencoes = ln.dados.collect{ el ->
      def nData = el.vigencia.take(10).dividir(/\-/)
      def valorRetido = (el?.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.retencoes?:["vlrIR":0]).findAll{ it.key != "vlrBaseIR"}.values().sum()
      def houveRetencao = (valorRetido ?: 0) > 0
      def valorPagtoBruto = el?.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.vlrBruto

      // Requisito 1.2.2.3 alterado (CON-136046): com o parâmetro "considerar_pagto_sem_retencao" = "S",
      // traz todos os comprovantes com VALOR BRUTO preenchido, com ou sem retenção.
      // Com "N", regra restritiva: o comprovante só entra no relatório se tiver retenção na fonte
      // (IR, CSLL, COFINS, PIS/PASEP ou AGREGADO). O valor pago nunca é zerado artificialmente: ou
      // o comprovante entra com o valor bruto real, ou é descartado por completo.
      if(considerarPagtoSemRetencao == "N" && !houveRetencao){
        return null
      }

      return [
        mes_pagamento : Datas.data(Integer.valueOf(nData[0]),Integer.valueOf(nData[1]),Integer.valueOf(nData[2])),
        cod_retencao : el?.conteudo?.ideEstab?.ideBenef?.idePgto?.natRend,
        valor_pagto : valorPagtoBruto,
        valor_retido : valorRetido,
        idNegocio: el.idNegocio
      ]
    }
    .findAll{ it != null }
    .sort{el -> el.mes_pagamento}
  }

  return [
    credor : ln.credor.nome,
    cpf_cnpj : formatCpfCnpj(ln.credor.cpfCnpj),
    entidade : ln.entidade.nome,
    ent_cnpj : formatCpfCnpj(ln.entidade.cnpj),
    info : info,
    responsavel : "${ln.responsavel.nome} (${formatCpfCnpj(ln.responsavel.cpf)})",
    data : data.formatar('dd/MM/yyyy'),
    lPagamentosRetencoes: lPagamentosRetencoes
  ]
}.groupBy{
  def ret = [
    credor : it.credor,
    cpf_cnpj : it.cpf_cnpj,
    entidade : it.entidade,
    ent_cnpj : it.ent_cnpj,
    info : it.info,
    responsavel : it.responsavel,
    data : it.data
  ]
  return JSON.escrever(ret)
}.collect{
  def key = JSON.ler(it.key)

  def todasRetencoes = it.value.collect{ ll -> ll.lPagamentosRetencoes }.flatten()

  // imprimir "\n========== DEBUG DEDUPLICAÇÃO =========="
  // imprimir "Total ANTES da deduplicação: ${todasRetencoes.size()}"
  // todasRetencoes.sort{it.mes_pagamento}.each{ ret ->
  //   imprimir "  ${ret.mes_pagamento.formatar('dd/MM/yyyy')} | Código: ${ret.cod_retencao} | IR: ${ret.valor_retido} | idNegocio: ${ret.idNegocio}"
  // }

  // DEDUPLICAÇÃO POR idNegocio - mantém a DATA MAIS ANTIGA
  def retencoesUnicas = [:]
  todasRetencoes.each{ ret ->
    def chave = ret.idNegocio?.toString()?.trim()

    // DEBUG: ver se a chave já existe
    if(retencoesUnicas.size() > 0 && chave == "43801179_4843937_13099"){
      // imprimir "  DEBUG: Chave 43801179 | Map size: ${retencoesUnicas.size()} | containsKey: ${retencoesUnicas.containsKey(chave)} | keys: ${retencoesUnicas.keySet()}"
    }

    if(!retencoesUnicas.containsKey(chave)){
      retencoesUnicas[chave] = ret
      // imprimir "  [ADD] ${ret.mes_pagamento.formatar('dd/MM/yyyy')} | ${ret.cod_retencao} | idNegocio: ${chave}"
    } else {
      def existente = retencoesUnicas[chave]

      // SEMPRE mantém a data MAIS ANTIGA (que é a correta)
      if(ret.mes_pagamento < existente.mes_pagamento){
        // imprimir "  [SUBSTITUI] ${ret.mes_pagamento.formatar('dd/MM/yyyy')} substitui ${existente.mes_pagamento.formatar('dd/MM/yyyy')} (idNegocio: ${chave})"
        retencoesUnicas[chave] = ret
      } else {
        // imprimir "  [IGNORA] ${ret.mes_pagamento.formatar('dd/MM/yyyy')} (mantém ${existente.mes_pagamento.formatar('dd/MM/yyyy')}, idNegocio: ${chave})"
      }
    }
  }

  // imprimir "\nTotal DEPOIS da deduplicação: ${retencoesUnicas.size()}"
  // retencoesUnicas.values().sort{it.mes_pagamento}.each{ ret ->
  //   imprimir "  FINAL: ${ret.mes_pagamento.formatar('dd/MM/yyyy')} | ${ret.cod_retencao}"
  // }
  // imprimir "========================================\n"

  // Agrupa as retenções únicas
  def retencoes = retencoesUnicas.values()
  .collect{ ret ->
    // Remove idNegocio antes de retornar
    [
      mes_pagamento: ret.mes_pagamento,
      cod_retencao: ret.cod_retencao,
      valor_pagto: ret.valor_pagto,
      valor_retido: ret.valor_retido
    ]
  }
  .groupBy{ ll ->
    return JSON.escrever([
      "mes_pagamento": ll.mes_pagamento.formatar("MM/yyyy"),
      "cod_retencao": ll.cod_retencao
    ])
  }.collectEntries { kk, vv ->
    // imprimir "  AGRUPAMENTO: ${kk} → ${vv.size()} registros"
    def valor_pagto = vv.sum { it.valor_pagto ?: 0 } ?: 0
    def valor_retido = vv.sum { it.valor_retido ?: 0 } ?: 0
    [(kk): [valor_pagto: valor_pagto, valor_retido: valor_retido]]
  }.collect{ kk, vv ->
    kk = JSON.ler(kk)
    // imprimir "  RESULTADO FINAL: ${kk.mes_pagamento} | ${kk.cod_retencao} | Bruto: ${vv.valor_pagto} | IR: ${vv.valor_retido}"
    return [
      mes_pagamento: kk.mes_pagamento,
      cod_retencao: kk.cod_retencao,
      valor_pagto: vv.valor_pagto,
      valor_retido: vv.valor_retido
    ]
  }

  key.put('lPagamentosRetencoes',retencoes.sort{it.mes_pagamento})
  key.put('valorPagamento', retencoes.valor_pagto.sum() ?: 0)
  key.put('valorRetencao', retencoes.valor_retido.sum() ?: 0)

  return key
}

// Requisito 1.2.2.3 alterado (CON-136046): quando um credor fica sem nenhum comprovante após o
// filtro de retenção (parâmetro "N"), não gerar a página dele no relatório (nada a somar/exibir).
lDados = lDados.findAll{ it.lPagamentosRetencoes && !it.lPagamentosRetencoes.isEmpty() }

def lTotalizadores = lDados
.lPagamentosRetencoes
.flatten()
.groupBy{ relac["${it.cod_retencao}"]?.codDirf?:"6256"  }
.collectEntries{ kk, vv ->
  [(kk): [
    cod_retencao : "",
    cod_dirf: kk,
    valor_pagto: vv.valor_pagto.sum() ?: 0,
    valor_retido: vv.valor_retido.sum() ?: 0
  ]]
}.values()
.collect{it}

lTotalizadores.add([
  cod_retencao : "",
  cod_dirf: "Total",
  valor_pagto: lTotalizadores.valor_pagto.sum() ?: 0,
  valor_retido: lTotalizadores.valor_retido.sum() ?: 0
])

lDados.each{ linha ->
  linha.put('lTotalizadores', lTotalizadores)
  logRelatorio('linha_enviada_para_relatorio', linha)
  fonte.inserirLinha(linha)
}

return fonte
