// Script criado por pedro.correa em 28/01/2025 com base no Ticket 44539 do movidesk

EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'

esquema = [
  tipo: Esquema.caracter,
  fonteRecurso: Esquema.caracter,
  saldo: Esquema.numero
]

fonteInciso = Dados.dinamico.v2.novo(esquema)

//parametros
p_exercicio = parametros.p_exercicio.valor
p_entidade = parametros.p_entidade.selecionado.valor
//
p_inverteSaldo = 'NAO'
data_inicial = Datas.data(p_exercicio,1,1).formatar("yyyy-MM-dd")
data_final = Datas.data(p_exercicio,12,31).formatar("yyyy-MM-dd")
configIdPlanoContas = EncerramentoUtil.getPlanoContas(p_entidade,p_exercicio)

// Mapa de modelos de máscara para classificação de tipo de disponibilidade
//original
/*
mascarasContas = [
  1:["^111110100"],
  2:["^111110200","^111110600","^111111900","^111113000"],
  3:["^111115000","^111115100","^111115200","^111115300"]
]
*/
//versao 2025-02-05, Daniel, pelo uso de desdobramentos indevidos pelos clientes nas contas contábeis 
mascarasContas = [
  1:["^1111101"],
  2:["^1111102","^1111106","^1111119","^1111130"],
  3:["^1111150","^1111151","^1111152","^1111153"]
]

// convertendo mapa em critério
mascarasContas_criterio = mascarasContas.collect{it.value}.flatten().collect{it.replace("^","").replace(".","?")}
mascarasContas_criterio = mascarasContas_criterio.collect{"conta.mascara like '$it%'"}.join(" or ")

fonteBDCC = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
criterioBDCC = mascarasContas_criterio
camposBDCC = "contasCorrentes(contaCorrente(lote, descricao, componentes(propriedade, valor)), saldoAtual), conta.mascara"
parametrosBDCC = [
  exercicio: p_exercicio,
  entidadeId: p_entidade,
  configuracaoPlanoContasId: configIdPlanoContas,
  dataInicial: data_inicial,
  dataFinal: data_final
]

dadosBDCC = fonteBDCC.busca(campos:camposBDCC, parametros:parametrosBDCC, criterio:criterioBDCC)
dadosBDCC = dadosBDCC.findAll{a -> a.contasCorrentes.findAll{b -> b.contaCorrente.descricao == 'Destinação de recurso'}.size() > 0}
mapaContas = [:]

percorrer(dadosBDCC){ ibdcc ->
  // definindo o tipo de disponilidade com base no modelo no formato da máscara da conta
  tipo = mascarasContas.find{a -> a.value.find{b -> (ibdcc.conta.mascara =~ /$b/)} != null}?.key
  
  ibdcc.contasCorrentes.findAll{it.contaCorrente.descricao == "Destinação de recurso"}.each{ cc ->
    recurso = cc.contaCorrente.componentes.find{it.propriedade == "Núm. recurso"}.valor
    
    //alimentando mapa agrupando por tipo e pelo 4 primeiros dígitos do recurso
    chave = [
      tipo: tipo,
      recurso: recurso.esquerda(4)
    ]
    
    se(mapaContas[chave]?:false){
      mapaContas[chave] += cc.saldoAtual * (p_inverteSaldo == 'SIM' ? -1 : 1)
    }senao{
      mapaContas[chave] = cc.saldoAtual * (p_inverteSaldo == 'SIM' ? -1 : 1)
    }
  }
}

// ordenando mapa de contas
mapaContas = mapaContas.sort{ a,b ->
  a.key.tipo <=> b.key.tipo ?:
  a.key.recurso <=> b.key.recurso
}

// alimentando planilha
mapaContas.each{ chaves, saldoAtualTotal ->
  se(saldoAtualTotal != 0){
    fonteInciso.inserirLinha(
      tipo: chaves.tipo,
      fonteRecurso: chaves.recurso,
      saldo: saldoAtualTotal
    )
  }
}

retornar fonteInciso