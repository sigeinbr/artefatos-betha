//utilitarios = Scripts.utilitarios_contabil_cloud.importar();
//def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  idEntidade: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  dataSorted: Esquema.caracter,
  data: Esquema.caracter,
  documento: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDescricao: Esquema.caracter,
  contaOrigem: Esquema.caracter,
  tipoOrigem: Esquema.caracter,
  contaDestino: Esquema.caracter,
  tipoDestino: Esquema.caracter,
  valor: Esquema.numero,
  finalidade: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ 
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]),
  siaficIdentificacao: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema);
fonteTransferencias = Dados.contabilidade.v1.transferencias;

pConsolidado = parametros.pConsolidado.selecionado
pEntidade = parametros.pEntidade.selecionados
pPeriodoInicial = parametros?.pPeriodoInicial?.valor?.format("yyyy-MM-dd")
pPeriodoFinal = parametros?.pPeriodoFinal?.valor?.format("yyyy-MM-dd")
pContaOrigem = parametros.pContaOrigem.selecionado
pContaDestino = parametros.pContaDestino.selecionado
pMascara = parametros?.pMascara?.selecionado?.toString()
pSituacao = parametros.pSituacao.selecionado
pFinalidade = parametros.pFinalidade.selecionado
pAssinatura = parametros.pAssinatura.selecionado

criterioTransferencia = ''

if(pConsolidado.toString() == 'NAO' && !pEntidade){
  suspender("Caso o parâmetro 'Consolidado' seja definido como NÃO, é necessário informar uma entidade!")
}

if(pConsolidado.toString() == 'NAO' && pEntidade){
  if(criterioTransferencia == ''){
    criterioTransferencia = "entidade.id in (${pEntidade.join(', ')})"
  }else{
    criterioTransferencia += " and entidade.id in (${pEntidade.join(', ')})"
  }
}

if(pPeriodoInicial){
  if(criterioTransferencia == ''){
    criterioTransferencia = "data >= $pPeriodoInicial"
  }else{
    criterioTransferencia += " and data >= $pPeriodoInicial"
  }
}

if(pPeriodoFinal){
  if(criterioTransferencia == ''){
    criterioTransferencia = "data <= $pPeriodoFinal"
  }else{
    criterioTransferencia += " and data <= $pPeriodoFinal"
  }
}

if(pContaOrigem){
  if(criterioTransferencia == ''){
    criterioTransferencia = "contaBancariaOrigem.id = $pContaOrigem"
  }else{
    criterioTransferencia += " and contaBancariaOrigem.id = $pContaOrigem"
  }
}

if(pContaDestino){
  if(criterioTransferencia == ''){
    criterioTransferencia = "contaBancariaDestino.id = $pContaDestino"
  }else{
    criterioTransferencia += " and contaBancariaDestino.id = $pContaDestino"
  }
}

listaAssinaturas = []
mapTransf = [:]

if(pAssinatura){
  
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $pAssinatura";
  
  assinantes = Dados.contabilidade.v1.assinatura.busca(criterio: criteriosAssinantes, campos: "assinante(nome, cpfFormatado, funcao, complemento)", ordenacao: "assinante.ordem asc");
  
  for(a in assinantes) {
    listaAssinaturas << [
      nome: a.assinante.nome,
      cpf: a.assinante.cpfFormatado,
      funcao: a.assinante.funcao,
      complemento: a.assinante.complemento
    ];
  }
}

dadosTransferencias = fonteTransferencias.busca(criterio: criterioTransferencia, campos: "id, entidade(nome, id), tipoContaOrigem, tipoContaDestino, valor, finalidade, data, situacao, contaBancariaOrigem(conta(numero, digito, banco(numeroBanco, nome), agencia(nome, numeroAgencia, digitoAgencia)), descricao), contaBancariaDestino(descricao, conta(numero, digito, banco(numeroBanco, nome), agencia(nome, numeroAgencia, digitoAgencia))), recurso(numero, descricao), exercicio(ano), baixa(data, numeroDocumento)").each{ itemTransferencias ->
  
  if(pSituacao){
    if(itemTransferencias.situacao != pSituacao.toString() && pSituacao.toString() != "AMBAS"){
      return
    }
  }
  
  contaOrigem = ''
  contaDestino = ''
  
  digitoContaOrigem = itemTransferencias.contaBancariaOrigem.conta.digito
  digitoContaDestino = itemTransferencias.contaBancariaDestino.conta.digito
  digitoAgenciaOrigem = itemTransferencias.contaBancariaOrigem.conta.agencia.digitoAgencia
  digitoAgenciaDestino = itemTransferencias.contaBancariaDestino.conta.agencia.digitoAgencia
  descricaoOrigem = itemTransferencias.contaBancariaOrigem.descricao
  descricaoDestino = itemTransferencias.contaBancariaDestino.descricao
  numeroContaOrigem = itemTransferencias.contaBancariaOrigem.conta.numero + (digitoContaOrigem ? "-$digitoContaOrigem" : "")
  numeroContaDestino = itemTransferencias.contaBancariaDestino.conta.numero + (digitoContaDestino ? "-$digitoContaDestino" : "")
  agenciaOrigem = itemTransferencias.contaBancariaOrigem.conta.agencia.numeroAgencia + (digitoAgenciaOrigem ? "-$digitoAgenciaOrigem" : "")
  agenciaDestino = itemTransferencias.contaBancariaDestino.conta.agencia.numeroAgencia + (digitoAgenciaDestino ? "-$digitoAgenciaDestino" : "")
  bancoOrigem = itemTransferencias.contaBancariaOrigem.conta.banco.numeroBanco
  bancoDestino = itemTransferencias.contaBancariaDestino.conta.banco.numeroBanco
  
  tipoOrigem = (itemTransferencias.tipoContaOrigem.substring(0,1) == 'P' ? 'A' : itemTransferencias.tipoContaOrigem.substring(0,1))
  tipoDestino = (itemTransferencias.tipoContaDestino.substring(0,1) == 'P' ? 'A' : itemTransferencias.tipoContaDestino.substring(0,1))

  
  
  if(pMascara.equals('DESCRICAO')){
    contaOrigem = descricaoOrigem
    contaDestino = descricaoDestino
  }else if(pMascara.equals('CONTADESCRICAO')){
    contaOrigem = numeroContaOrigem + (descricaoOrigem ? " | $descricaoOrigem" : "")
    contaDestino = numeroContaDestino + (descricaoDestino ? " | $descricaoDestino" : "")
  }else if(pMascara.equals('BANCOAGENCIACONTA')){
    contaOrigem = bancoOrigem + ' | ' + agenciaOrigem + ' | ' + numeroContaOrigem
    contaDestino = bancoDestino + ' | ' + agenciaDestino + ' | ' + numeroContaDestino
  }
  
  if(itemTransferencias.situacao == 'Paga'){
    data = itemTransferencias.baixa.data
  }else{
    data = itemTransferencias.data
  }
  
  chave = itemTransferencias.id
  
  if(!mapTransf[chave]){
    mapTransf[chave] = [
      nomeEntidade: itemTransferencias.entidade.nome,
      idEntidade: itemTransferencias.entidade.id,
      dataSorted: data,
      data: data.format("dd/MM/yyyy"),
      documento: itemTransferencias.baixa.numeroDocumento,
      recursoNumero: itemTransferencias.recurso.numero,
      recursoDescricao: itemTransferencias.recurso.descricao,
      contaOrigem: contaOrigem,
      tipoOrigem: tipoOrigem,
      contaDestino: contaDestino,
      tipoDestino: tipoDestino,
      valor: itemTransferencias.valor,
      finalidade: itemTransferencias.finalidade,
      listaAssinaturas: listaAssinaturas,
      //siaficIdentificacao: siaficIdentificacao,
    ]
  }
}

mapTransf = mapTransf.sort{a, b -> a.value.get('nomeEntidade') <=> b.value.get('nomeEntidade') ?: a.value.get('dataSorted') <=> b.value.get('dataSorted') ?: a.value.get('contaOrigem') <=> b.value.get('contaOrigem') ?: a.value.get('contaDestino') <=> b.value.get('contaDestino') ?: a.value.get('recursoNumero') <=> b.value.get('recursoNumero')}

mapTransf.each{ chave, valor ->

  fonte.inserirLinha(valor)
}

retornar fonte