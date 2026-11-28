p_arquivo = parametros.arquivo.valor 

arquivo = Arquivo.ler(p_arquivo, 'txt')

esquema =[
  pacote: Esquema.numero,
  motivoDevolucao: Esquema.caracter,
  codRetornoRemessa: Esquema.caracter,
  sequencial: Esquema.inteiro,
  nomeCredor: Esquema.caracter,
  numeroOrdemBancaria: Esquema.caracter,
  banco: Esquema.caracter,
  agencia: Esquema.caracter,
  conta: Esquema.caracter,
  dataLancamento: Esquema.caracter,
  valor: Esquema.numero,
  contaBancoEntidade: Esquema.caracter,
  agenciaBancoEntidade: Esquema.caracter,
  entidade: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteEmpenhos = Dados.contabilidade.v1.documentosPagamentos.empenhos;
fonteContasBancariasEntidades = Dados.contabilidade.v1.contasBancariasEntidades;

listaPagamentosArq = []
listaEmpenhoPacote =[]
mapDados = [:]
pacote = 0
mapContas = [:]

percorrer (enquanto: { arquivo.contemProximaLinha() }){
  linha = arquivo.lerLinha()
  numeroOrdemBancaria = 0
  
  if (linha.subTexto(0,35) == Caracteres.repetir('0',35)){
    pacote = Numeros.inteiro(""+Numeros.numero(linha.subTexto(47,5)))
    anoRemessa = Numeros.inteiro(linha.subTexto(39,4))
    motivoDevolucao = linha.subTexto(74,44)
    
    if (linha.subTexto(72,2) == '00'){
      codRetornoRemessa = 'OK' 
    }else{
      codRetornoRemessa = 'Remessa Recusada'
    }
    
    dadosEmpenhos = fonteEmpenhos.busca(criterio: "pacote.numero = $pacote", campos: "documentoPagamento(documento(credor(nome), data), numeroCadastro(numero), valorBaixa), contaBancariaCredor(conta(banco(numeroBanco), agencia(numeroAgencia), numero))").each{ itemEmpenhos ->
      listaEmpenhoPacote << [
        numeroOrdemBancaria: itemEmpenhos.documentoPagamento.numeroCadastro.numero
      ]
    }
    
  }else if (linha.subTexto(0,1) =='2'){
    numeroOrdemBancaria = Numeros.numero(linha.subTexto(30,9))
    
    listaPagamentosArq << [numeroOrdemBancaria: numeroOrdemBancaria]
    
    if (!(numeroOrdemBancaria in listaEmpenhoPacote.numeroOrdemBancaria.value)){
      numeroOrdemBancaria = "**" + numeroOrdemBancaria
    }
    
    nomeCredor = linha.subTexto(98,45)
    
    chaveConta = [
      agencia: linha.subTexto(319,5),
      conta: linha.subTexto(324,10)
    ]
    
    mapContas[chaveConta] = [
      entidade: '',
      idEntidade: ''
    ]
    
    banco = Numeros.numero(linha.subTexto(80,3))
    agencia = Numeros.numero(linha.subTexto(83,4))
    conta = Numeros.numero(linha.subTexto(88,10))
    dataLancamento = linha.subTexto(39,8)
    dataLancamento = dataLancamento.substring(0,2)+"/"+dataLancamento.substring(2,4)+"/"+dataLancamento.substring(4,8)
    valor = linha.subTexto(63,17)
    valor = Numeros.decimal(Caracteres.esquerda(valor,valor.tamanho-2)+"."+Caracteres.direita(valor,2))
    
    chaveMap = linha.subTexto(343,7)
    
    mapDados[chaveMap] = [
      pacote: pacote,
      motivoDevolucao: motivoDevolucao,
      codRetornoRemessa: codRetornoRemessa,
      sequencial: chaveMap.toInteger(),
      nomeCredor: nomeCredor,
      numeroOrdemBancaria: numeroOrdemBancaria,
      banco: banco,
      agencia: agencia,
      conta: conta,
      dataLancamento: dataLancamento,
      valor: valor,
      contaBancoEntidade: linha.subTexto(324,10),
      agenciaBancoEntidade: linha.subTexto(319,5),
      entidade: '',
    ]
  } //FIM ARQUIVO
}

mapContas.each{ chave, valor ->
  
  conta = chave.conta
  agencia = chave.agencia
  contaSemZero = (chave.conta.toInteger()).toString()
  agenciaSemZero = (chave.agencia.toInteger()).toString()
  
  dadosContasBancariasEntidades = fonteContasBancariasEntidades.busca(campos: "conta(numero, digito, agencia(numeroAgencia, digitoAgencia)), entidade(id, nome, cnpj)").each{ itemContasBancarias ->
    
    contaAux = itemContasBancarias.conta.numero + itemContasBancarias.conta.digito
    agenciaAux = itemContasBancarias.conta.agencia.numeroAgencia + itemContasBancarias.conta.agencia.digitoAgencia
    
    if((contaAux == conta || contaAux == contaSemZero) && (agenciaAux == agencia || agenciaAux == agenciaSemZero)){
      mapContas[chave] = [
        entidade: itemContasBancarias.entidade.nome,
        idEntidade: itemContasBancarias.entidade.id
      ]
    } 
  }
}

idsEntidades = mapContas.findAll{ it.value.idEntidade != "" }.values().idEntidade.unique()

dadosEmpenhos = fonteEmpenhos.busca(criterio: "pacote.numero = $pacote and pacote.entidade.id in (${idsEntidades.join(', ')}) and pacote.exercicio.ano = $anoRemessa", campos: "id, pacote(numero, entidade(id, nome), exercicio(ano)), documentoPagamento(documento(credor(nome), data), numeroCadastro(numero), valorBaixa), contaBancariaCredor(conta(banco(numeroBanco), agencia(numeroAgencia), numero)), contaBancariaEntidade(entidade(nome), conta(numero, digito, agencia(numeroAgencia, digitoAgencia)))").each{ itemEmpenhos ->
  
  if (!(itemEmpenhos.documentoPagamento.numeroCadastro.numero in listaPagamentosArq.numeroOrdemBancaria.value)){
    
    nomeCredor = itemEmpenhos.documentoPagamento.documento.credor.nome.maiusculo
    numeroOrdemBancaria = "*"+itemEmpenhos.documentoPagamento.numeroCadastro.numero
    banco = itemEmpenhos.contaBancariaCredor.conta.banco.numeroBanco
    agencia = itemEmpenhos.contaBancariaCredor.conta.agencia.numeroAgencia
    conta = itemEmpenhos.contaBancariaCredor.conta.numero
    dataLancamento = itemEmpenhos.documentoPagamento.documento.data.format('dd/MM/yyyy')
    valor = itemEmpenhos.documentoPagamento.valorBaixa
    contaBancoEntidade = itemEmpenhos.contaBancariaEntidade.conta.numero + itemEmpenhos.contaBancariaEntidade.conta.digito
    agenciaBancoEntidade = itemEmpenhos.contaBancariaEntidade.conta.agencia.numeroAgencia + itemEmpenhos.contaBancariaEntidade.conta.agencia.digitoAgencia
    entidade = itemEmpenhos.contaBancariaEntidade.entidade.nome
    
    chaveEmp = itemEmpenhos.id
    
    mapDados[chaveEmp] = [
      pacote: pacote,
      motivoDevolucao: motivoDevolucao,
      codRetornoRemessa: codRetornoRemessa,
      sequencial: 0,
      nomeCredor: nomeCredor,
      numeroOrdemBancaria: numeroOrdemBancaria,
      banco: banco,
      agencia: agencia,
      conta: conta,
      dataLancamento: dataLancamento,
      valor: valor,
      contaBancoEntidade: contaBancoEntidade,
      agenciaBancoEntidade: agenciaBancoEntidade,
      entidade: entidade,
    ]
  }
}

mapDados.each{ key, value ->
  
  chaveAux = [
    agencia: value.agenciaBancoEntidade,
    conta: value.contaBancoEntidade
  ]
  
  if(mapContas[chaveAux]){
    value.entidade = mapContas[chaveAux].entidade
  }
  
  //imprimir value
  
  fonte.inserirLinha(value) 
}


retornar fonte