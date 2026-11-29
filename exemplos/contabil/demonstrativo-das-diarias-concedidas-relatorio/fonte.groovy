utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

/*DEFINIÇÃO DA FONTE DE DADOS DINÂMICA*/
esquema = [
  idEmpenho : Esquema.caracter, 
  valorEmpenho : Esquema.numero,
  valorPago : Esquema.numero,
  exercicioAno : Esquema.caracter, 
  dataEmpenho : Esquema.data,
  idEntidade : Esquema.caracter, 
  entidadeNome : Esquema.caracter, 
  numeroEmpenho : Esquema.caracter, 
  idCredor : Esquema.caracter,
  listaDestinoOrigem : Esquema.lista (
    Esquema.objeto([
      numeroDiaria : Esquema.caracter,
      finalidadeDiaria : Esquema.caracter,
      beneficiarioDiaria : Esquema.caracter,
      cidadeDestino : Esquema.caracter,
      dataSaida : Esquema.data,
      datadoRetorno : Esquema.data,
      quantidadeDiarias : Esquema.numero])),
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ])
];

fonteDinamica = Dados.dinamico.v2.novo(esquema);
//fonteBalanceteDiarioEmpenhos = Dados.contabilidade.v1.balanceteDiarioEmpenhos;
fonteDiarias = Dados.contabilidade.v1.destinosDiarias;

/*PARAMETROS*/
periodoInicial = parametros.dataInicial.valor.format('yyyy-MM-dd')
periodoFinal = parametros.dataFinal.valor.format('yyyy-MM-dd')
exercicioAno = parametros.dataFinal.valor.ano
credor = parametros.credor.selecionados.valor?:nulo
entidades = parametros.entidade.selecionados.valor?:nulo
ordenarPor = parametros.ordenarPor.valor?:nulo

def listaAssinaturas = [] 


// assinatura
codigoAssinatura = parametros.assinatura?.valor?:nulo;

// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)   
//imprimir "listaAssinaturas: $listaAssinaturas"

criterioEmpenho = "empenho.identificador = 'DIARIA' and empenho.data >= $periodoInicial and empenho.data <= $periodoFinal and data >= $periodoInicial and data <= $periodoFinal ";

se(credor){
  criterioEmpenho += "and empenho.credor.id in (${credor.join(', ')})";
}

se(entidades){
  criterioEmpenho += " and entidade.id in (${entidades.join(', ')})";
}

mapEmpenhos = [:]
mapDiarias = [:] 

fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
fonteLiquidacao = Dados.contabilidade.v1.liquidacoesEmpenhos;  
fonteAnulacoesPagamentosEmpenhos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;

dadosEmpenhos = fontePagamentosEmpenhos.busca(criterio: criterioEmpenho, campos: "id, entidade(id, nome), empenho(id, valor, data, numeroCadastro(numero), credor(id, nome), identificador, diaria(id, numeroCadastro(numero), credor(nome), valor)), valorTotalPagamento")

def relacionaEmpenhoDiaria = dadosEmpenhos.collectEntries{[
  (it.empenho.id): (it.empenho.diaria.id != 0 ? [[diariaId: it.empenho.diaria.id, numero : it.empenho.diaria.numeroCadastro.numero]] : [])
]}

idsPagamentos = dadosEmpenhos.collect{ it.id }.toSet()
def lEmpenhosSemVinculoDireto = dadosEmpenhos.findAll{ it.empenho.diaria.id == 0 }.collect{ it.empenho.id }.toSet()
if(lEmpenhosSemVinculoDireto){
  lEmpenhosSemVinculoDireto.collate(300).each{ pagina ->
    def dadosLiquidacao = fonteLiquidacao.busca(campos: "diaria(id,numeroCadastro(numero)),empenho(id)",criterio: "empenho.id in (${pagina.join(',')})").collect{it}
    dadosLiquidacao.each{ liq ->
      def entradaDiaria = [diariaId: liq.diaria.id, numero : liq.diaria.numeroCadastro.numero]
      if(!relacionaEmpenhoDiaria[liq.empenho.id]){
        relacionaEmpenhoDiaria[liq.empenho.id] = [entradaDiaria]
      }else{
        relacionaEmpenhoDiaria[liq.empenho.id] << entradaDiaria
      }
    }
  }
}

mapAnulacoesPagamentos = [:]
idsPagamentos.collate(100).each{ idPag ->
  mapAnulacoesPagamentos += fonteAnulacoesPagamentosEmpenhos.busca(criterio: "pagamento.id in (${idPag.join(', ')}) and anulacao.data >= $periodoInicial and anulacao.data <= $periodoFinal", campos: "pagamento(id), valorAnulacaoBaixa").collectEntries{
    [
      (it.pagamento.id): it.valorAnulacaoBaixa
    ]
  }
}

def lDiariasGeral = relacionaEmpenhoDiaria.values().collectMany{ it }.collect{ it.diariaId }.findAll{ it != 0 }.toSet()

lDiariasGeral.collate(100).each{ pagina ->
  /*FONTE DE DADOS DESTINO DIARIAS*/  
  camposDiarias = "id, municipioDestino.nome, dataPartida, dataRetorno, quantidade, diaria.id, diaria.credor.nome, diaria.finalidade, diaria.numeroCadastro.numero"
  dadosDiarias = fonteDiarias.busca(campos: camposDiarias, criterio: "diaria.id in (${pagina.join(', ')})").each{ destinoDiarias ->
    chave = destinoDiarias.diaria.id
    objDados = [
      numeroDiaria: destinoDiarias.diaria.numeroCadastro.numero,
      finalidadeDiaria: destinoDiarias.diaria.finalidade,
      beneficiarioDiaria: destinoDiarias.diaria.credor.nome,
      cidadeDestino: destinoDiarias.municipioDestino.nome,
      dataSaida: destinoDiarias.dataPartida,
      datadoRetorno: destinoDiarias.dataRetorno,
      quantidadeDiarias: Numeros.arredonda(destinoDiarias.quantidade,3)      
    ] 
    
    if(!mapDiarias[chave]){
      mapDiarias[chave] = [objDados]
    }else{
      mapDiarias[chave] << objDados
    }
  }
}

dadosEmpenhos.each{ empenhoMov ->
  chaveEmp = empenhoMov.empenho.id
  valorAnuladoPagamento = 0.0
  if(mapAnulacoesPagamentos[empenhoMov.id]){
    valorAnuladoPagamento = mapAnulacoesPagamentos[empenhoMov.id]
  }
  
  if(!mapEmpenhos[chaveEmp]){
    def diariasDoEmpenho = relacionaEmpenhoDiaria[empenhoMov.empenho.id] ?: []
    def numeroDiaria = diariasDoEmpenho ? diariasDoEmpenho[0].numero : nulo
    def listaDestino = diariasDoEmpenho.collectMany{ mapDiarias[it.diariaId] ?: [] }
    mapEmpenhos[chaveEmp] = [
      idEntidade: empenhoMov.entidade.id,
      entidadeNome: empenhoMov.entidade.nome,
      idEmpenho: empenhoMov.empenho.id,
      numeroEmpenho: empenhoMov.empenho.numeroCadastro.numero,
      numeroDiaria: numeroDiaria,
      dataEmpenho: empenhoMov.empenho.data,
      valorEmpenho: Numeros.arredonda(empenhoMov.empenho.valor - valorAnuladoPagamento,2),
      valorPago: Numeros.arredonda(empenhoMov.valorTotalPagamento - valorAnuladoPagamento, 2),
      listaDestinoOrigem: listaDestino,
      siaficIdentificacao: siaficIdentificacao,
      listaAssinaturas: listaAssinaturas
    ]
  }else{
    mapEmpenhos[chaveEmp]['valorPago'] += Numeros.arredonda(empenhoMov.valorTotalPagamento - valorAnuladoPagamento, 2)
  }
}

if (ordenarPor == 'numeroEmpenho' || ordenarPor == null){
  atributo = "numeroEmpenho"
} else if (ordenarPor == 'numeroDiaria'){
  atributo = "numeroDiaria"
} else if (ordenarPor == 'dataEmpenho'){
  atributo = "dataEmpenho"
}

if(ordenarPor){
  mapEmpenhos = mapEmpenhos.sort{a, b -> a.value.get(atributo) <=> b.value.get(atributo) ?: a.value.get("numeroEmpenho") <=> b.value.get("numeroEmpenho")}
}else{
  mapEmpenhos = mapEmpenhos.sort{a, b -> a.value.get("numeroEmpenho") <=> b.value.get("numeroEmpenho")}
}

mapEmpenhos.each{ chave, valor ->
  //imprimir "valor: " + valor  
  fonteDinamica.inserirLinha(valor)
}

retornar fonteDinamica;