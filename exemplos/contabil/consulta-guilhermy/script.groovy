getRemessaContaBancaria = { exercicio, entidade, mes, codigoUnidadeGestora ->
  // fontes
  fonteContasRecursos = Dados.contabilidade.v1.contaBancariaRecursoMovimentado
  fonteContas = Dados.contabilidade.v1.contasBancarias.vigencias
  fonteDados = Dados.contabilidade.v1.saldosDisponibilidadeRecursos
  fonteEquivalencias = funcoesSIGFIS.getEquivalenciaBanco(exercicio, entidade)
  fonteMapaContas = funcoesSIGFIS.getMapaContaContabilCampoAdicionalTCEByMascara(exercicio, entidade)
  fonteContasContabeisTCE = tabelasSIGFIS.getListaContaContabilTCE()
  
  // mapas
  mapaRetorno = [:]
  mapaContas = [:]
  mapaContasRecursos = [:]
  
  // montagem  
  dataInicial = Datas.data(exercicio, (mes == 0 ? 1 : mes), 1)
  dataFinal = (mes == 0 ? dataInicial : dataInicial+1.mes-1.dia).formatar("yyyy-MM-dd")
  dataInicial = dataInicial.formatar("yyyy-MM-dd")

  // buscando recursos padrão das contas
  camposContasRecursos = "contaBancariaRecurso(padrao, contaBancariaEntidadeExercicio(contaBancariaEntidade(id, conta(numero))), recurso(numero))"
  criterioContasRecursos = "contaBancariaRecurso.contaBancariaEntidadeExercicio.entidade.id = $entidade and contaBancariaRecurso.contaBancariaEntidadeExercicio.exercicio.ano = $exercicio"
  dadosContasRecursos = fonteContasRecursos.busca(criterio: criterioContasRecursos, campos: camposContasRecursos)
  dadosContasRecursos = dadosContasRecursos.findAll{ it -> it.contaBancariaRecurso.padrao == true }
  percorrer (dadosContasRecursos) { v ->
    if(!mapaContasRecursos[v.contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id]){
      mapaContasRecursos[v.contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id] = Numeros.numero(v.contaBancariaRecurso.recurso.numero).toString().esquerda(4)
    }
  }
  
  // buscando contas bancárias em memória para evitar consultas desnecessárias
  camposContas = "dataInicial, dataFinal, contaBancariaEntidade(id, descricao, conta(id, numero, digito, banco(id, nome, numeroBanco), agencia(id, nome, numeroAgencia, digitoAgencia)))"
  criterioContas = "entidade.id = $entidade"
  dadosContas = fonteContas.busca(campos: camposContas, criterio: criterioContas, ordenacao: "contaBancariaEntidade.conta.numero")
  percorrer (dadosContas){ v ->
    if(!mapaContas[v.contaBancariaEntidade.id]){
      contaRecurso = mapaContasRecursos[v.contaBancariaEntidade.id]?:""
      
      mapaContas[v.contaBancariaEntidade.id] = [
        CodigoBanco: v.contaBancariaEntidade.conta.banco.numeroBanco,
        NomeBanco: v.contaBancariaEntidade.conta.banco.nome,
        CodigoAgencia: v.contaBancariaEntidade.conta.agencia.numeroAgencia,
        NumeroContaBancaria: v.contaBancariaEntidade.conta.numero,
        DigitoContaBancaria: v.contaBancariaEntidade.conta.digito,
        DescricaoContaBancaria: v.contaBancariaEntidade.descricao,
        DataAbertura: v.dataInicial.formatar("yyyy-MM-dd"),
      	DataFechamento: (v.dataFinal.formatar("yyyy-MM-dd") != "1800-01-01" ? v.dataFinal.formatar("yyyy-MM-dd") : ""),
        FonteRecursos: contaRecurso
      ]
    }
  }

  // buscando saldos de disponibilidade de recursos segundo as contas bancárias
  camposDados = "tipoConta, saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, tipoConta, enquadramento, recurso.numero, contaBancariaEntidade.id"
  camposDados += ", entidade(id,nome), tipoAplicacaoExercicio.tipoAplicacao(id,descricao)"
  criterioDados = "entidade.id = $entidade and enquadramento in ('DISPONIVEL')"
  paramentrosDados = [dataInicial: dataInicial, dataFinal: dataFinal]

  for(contasId in mapaContas.collect{ it.key }.collate(50)) {
    criterioDadosByContas = criterioDados.concat(" and contaBancariaEntidade.id in (${contasId.join(",")})")
    dadosBusca = fonteDados.busca(campos: camposDados, criterio: criterioDadosByContas, parametros: paramentrosDados)
    percorrer (dadosBusca){ v ->
      conta = mapaContas[v.contaBancariaEntidade.id]
      
      ContaContabilEquiv = (fonteEquivalencias[
          [
            banco: conta.CodigoBanco,
            agencia: conta.CodigoAgencia,
            conta: conta.NumeroContaBancaria,
            tipoDeAplicacao: v.tipoAplicacaoExercicio.tipoAplicacao.descricao,
            tipo: v.tipoConta == "CORRENTE" || v.tipoConta == "" ? "C" : "A"
          ]
        ]?.mascara?:"")
      
      // Verificando se existe conta no TCE
      ContaContabil = fonteContasContabeisTCE.contains(fonteMapaContas[[mascara: ContaContabilEquiv]]?.conta?:ContaContabilEquiv.esquerda(9))?:""

      registro = [
        CodigoUnidadeGestora: codigoUnidadeGestora,
        Competencia: exercicio+Caracteres.direita("00"+mes,2),
        CodigoBanco: conta.CodigoBanco,
        NomeBanco: conta.NomeBanco.esquerda(20),
        CodigoAgencia: conta.CodigoAgencia,
        NumeroContaBancaria: conta.NumeroContaBancaria,
        DescricaoContaBancaria: conta.DescricaoContaBancaria,
        FonteRecursos: Numeros.numero(v.recurso.numero).toString().esquerda(4),
        AberturaContaBancaria: conta.DataAbertura,
        EncerramentoContaBancaria: conta.DataFechamento,
        SaldoInicialContaBancaria: v.saldoAnterior,
        EntradasFinanceiras: mes == 0 ? 0 : v.saldoEntrada,
        SaidasFinanceiras: mes == 0 ? 0 : v.saldoSaida,
        SaldoFinalContaBancaria: mes == 0 ? v.saldoAnterior : v.saldoAtual,
        ContaContabil: ContaContabil,
        ContaContabilEquiv: ContaContabilEquiv // Para validação
      ]

      chave = [
        CodigoBanco: registro.CodigoBanco,
        CodigoAgencia: registro.CodigoAgencia,
        NumeroContaBancaria: registro.NumeroContaBancaria,
        FonteRecursos: registro.FonteRecursos,
        ContaContabil: registro.ContaContabil
      ]

      se (!mapaRetorno[chave]){
        mapaRetorno[chave] = registro
      } senao {
        mapaRetorno[chave].SaldoInicialContaBancaria += registro.SaldoInicialContaBancaria
        mapaRetorno[chave].EntradasFinanceiras += registro.EntradasFinanceiras
        mapaRetorno[chave].SaidasFinanceiras += registro.SaidasFinanceiras
        mapaRetorno[chave].SaldoFinalContaBancaria += registro.SaldoFinalContaBancaria
      }
    }
  }

  // Remover as contas que estão com todos os valores zerados
  for(map in mapaRetorno.findAll{ it.value.SaldoInicialContaBancaria == 0.00 && it.value.EntradasFinanceiras == 0.00 && it.value.SaidasFinanceiras == 0.00 && it.value.SaldoFinalContaBancaria == 0.00 }) {
    mapaRetorno.remove(map.key)
  }
  
  // Adicionando contas provenientes da conciliação bancária, caso não tenha vindo nas disponibilidades
  se (mes == 0) {
    fonteRemessaConciliacaoBancaria = getRemessaConciliacaoBancaria(exercicio, entidade, mes, codigoUnidadeGestora)
    fonteRemessaConciliacaoBancaria.each { k, v ->
      conta = mapaContas[v.contaBancariaEntidadeId]
      
      ContaContabilEquiv = (fonteEquivalencias[
          [
            banco: conta.CodigoBanco,
            agencia: conta.CodigoAgencia,
            conta: conta.NumeroContaBancaria,
            tipoDeAplicacao: v.tipoAplicacaoExercicio?.descricao?:"",
            tipo: v.tipoConta == "CORRENTE" || v.tipoConta == "" ? "C" : "A"
          ]
        ]?.mascara?:"")
      
      // Verificando se existe conta no TCE
      ContaContabil = fonteContasContabeisTCE.contains(fonteMapaContas[[mascara: ContaContabilEquiv]]?.conta?:ContaContabilEquiv.esquerda(9))?:""
      
      chaveConta = [
      	CodigoBanco: conta.CodigoBanco,
        CodigoAgencia: conta.CodigoAgencia,
        NumeroContaBancaria: conta.NumeroContaBancaria,
        FonteRecursos: conta.FonteRecursos,
        ContaContabil: ContaContabil
      ]

      se (!mapaRetorno.containsKey(chaveConta)) {
		registro = [
          CodigoUnidadeGestora: codigoUnidadeGestora,
          Competencia: exercicio+Caracteres.direita("00"+mes,2),
          CodigoBanco: conta.CodigoBanco,
          NomeBanco: conta.NomeBanco.esquerda(20),
          CodigoAgencia: conta.CodigoAgencia,
          NumeroContaBancaria: conta.NumeroContaBancaria,
          DescricaoContaBancaria: conta.DescricaoContaBancaria,
          FonteRecursos: conta.FonteRecursos,
          AberturaContaBancaria: conta.DataAbertura,
          EncerramentoContaBancaria: conta.DataFechamento,
          SaldoInicialContaBancaria: 0,
          EntradasFinanceiras: 0,
          SaidasFinanceiras: 0,
          SaldoFinalContaBancaria: 0,
          ContaContabil: chaveConta.ContaContabil,
          ContaContabilEquiv: ContaContabilEquiv
        ]
  
        chave = [
          CodigoBanco: registro.CodigoBanco,
          CodigoAgencia: registro.CodigoAgencia,
          NumeroContaBancaria: registro.NumeroContaBancaria,
          FonteRecursos: registro.FonteRecursos,
          ContaContabil: registro.ContaContabil
        ]
  
        se (!mapaRetorno[chave]){
          mapaRetorno[chave] = registro
        }
      }
    }
  }

  retornar mapaRetorno
}