componente_formatacoes = importar "custom_utilitarios_formatacoes_contabil";

esquema = [
  entidade: Esquema.caracter,
  conta: Esquema.caracter,
  saldoEncerramento_anterior: Esquema.numero,
  saldoAbertura_atual: Esquema.numero
]

fonteSBD = Dados.dinamico.v2.novo(esquema)

//parametros
p_entidade = parametros.p_entidade.selecionado?.valor?:nulo
p_exercicio = parametros.p_exercicio.valor

//montando lista de entidades, para trazer todas caso o usuário não informe nenhuma
listaEntidades = []
se(p_entidade?:false){
  listaEntidades = [[id:p_entidade, nome:parametros.p_entidade.selecionado.descricao]]
}senao{
  fonteEntidades = Dados.contabilidade.v1.entidades;
  dadosEntidades = fonteEntidades.busca(campos: "nome, id")
  
  listaEntidades = dadosEntidades.collect{[id:it.id, nome:it.nome]}
}

percorrer(listaEntidades){ ent ->
  //saldo final do ano anterior
  fonteBD = Dados.contabilidade.v1.balanceteDinamico;
  configPlanoContas_ant = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = $ent.id and exercicio.ano = ${p_exercicio - 1}", campos: "configuracao.id", primeiro: true).configuracao?.id?:0;
  formatacaoPlanoConta = componente_formatacoes.formatacaoMascara([id:configPlanoContas_ant, configuracao:"PLANO_CONTAS"]);
  parametrosBD = [
    exercicio:p_exercicio - 1,
    entidadeId:ent.id,
    configuracaoPlanoContasId:configPlanoContas_ant,
    dataInicial:"${p_exercicio - 1}-01-01",
    dataFinal:"${p_exercicio - 1}-12-31"
  ]
  dadosDB_ant = fonteBD.busca(campos:"saldoAtual, conta(mascara)", parametros:parametrosBD)
  
  //saldo inicial do ano posterior
  fonteBD = Dados.contabilidade.v1.balanceteDinamico;
  configPlanoContas_atual = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = $ent.id and exercicio.ano = $p_exercicio", campos: "configuracao.id", primeiro: true).configuracao?.id?:0;
  formatacaoPlanoConta = componente_formatacoes.formatacaoMascara([id:configPlanoContas_atual, configuracao:"PLANO_CONTAS"]);
  parametrosBD = [
    exercicio:p_exercicio,
    entidadeId:ent.id,
    configuracaoPlanoContasId:configPlanoContas_atual,
    dataInicial:"$p_exercicio-01-01",
    dataFinal:"$p_exercicio-12-31"
  ]
  
  dadosBD_atual = fonteBD.busca(campos:"saldoAnterior, conta(mascara)", parametros:parametrosBD)
  dadosBD_atual.each{v ->
    bd_ant = dadosDB_ant.find{it.conta.mascara == v.conta.mascara}
    
    se(bd_ant != null && bd_ant.saldoAtual != v.saldoAnterior){
      imprimir "${componente_formatacoes.formatarCampo(formatacaoPlanoConta, bd_ant.conta.mascara)} ==> 31/12/${p_exercicio - 1} = $bd_ant.saldoAtual // 01/01/${p_exercicio} = $v.saldoAnterior"
      
      fonteSBD.inserirLinha([
        entidade: ent.nome,
        conta: componente_formatacoes.formatarCampo(formatacaoPlanoConta, bd_ant.conta.mascara),
        saldoEncerramento_anterior: bd_ant.saldoAtual,
        saldoAbertura_atual: v.saldoAnterior
      ])
    }
  }
}

retornar fonteSBD