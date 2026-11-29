utilitarios  = importar("utilitarios_contabil_cloud")
siaficIdentificacao = utilitarios.siaficIdentificacao()

p_consolidado = parametros.p_consolidado?.selecionado?.valor?:null
p_entidade = parametros.p_entidade?.selecionados?.valor?:""
p_quebrar_por = parametros.p_quebrar_por?.selecionados?.valor?:null
p_situacao = parametros.p_situacao?.selecionado?.valor?:null
p_banco = parametros.p_banco?.selecionados?.valor?:null
p_agencia = parametros.p_agencia?.selecionados?.valor?:null
p_tipo_conta = parametros.p_tipo_conta?.selecionado?.valor?:null
p_exercicio = parametros.p_exercicio.valor
p_recurso = parametros.p_recurso?.selecionados?.valor.collect{it.toLong()}?:null
  
esquema = [
  grupo1: Esquema.caracter,
  agrupador1: Esquema.caracter,
  grupo2: Esquema.caracter,
  agrupador2: Esquema.caracter,
  grupo3: Esquema.caracter,
  agrupador3: Esquema.caracter,
  grupo4: Esquema.caracter,
  agrupador4: Esquema.caracter,
  banco: Esquema.caracter,
  agencia: Esquema.caracter,
  descricao: Esquema.caracter,
  conta: Esquema.caracter,
  situacao: Esquema.caracter,
  tipo: Esquema.caracter,
  
  recursoAdministrado: Esquema.objeto([
    descricao: Esquema.caracter,
    numero: Esquema.caracter,
  ]),
  
  recursoMovimentado: Esquema.objeto([
    descricao: Esquema.caracter,
    numero: Esquema.caracter,
  ]),
  
  siaficIdentificacao: Esquema.caracter
];

def setAgrupamentos = { grupo, dados ->
  aux = [
    grupo1: null,
    agrupador1: null,
    grupo2: null,
    agrupador2: null,
    grupo3: null,
    agrupador3: null,
    grupo4: null,
    agrupador4: null
  ]
  
  getValor = { a, b ->
    log = []
    switch(a){
      case "ENTIDADE": log = [ numero: b.entidadeNome, agrupador: "Entidade" ]; break;
      case "BANCO": log = [ numero: b.banco, agrupador: "Banco" ]; break;
      case "AGENCIA":  log = [ numero: b.agencia, agrupador: "Agência" ]; break;
      case "TIPO_CONTA": log = [ numero: b.tipo, agrupador: "Tipo conta" ]; break;
    }
    return log
  }
  
  grupo.eachWithIndex{ k, v ->
    valores = getValor(k,dados)
    posicao = (v+1);
    aux["grupo$posicao"] = valores.numero
    aux["agrupador$posicao"] = valores.agrupador
  }
  
  return aux
}


fonte = Dados.dinamico.v2.novo(esquema);
fonteContasBancariasRecursosAdministrados = Dados.contabilidade.v1.contasBancariasRecursosAdministrados;
fonteVigencias = Dados.contabilidade.v1.contasBancarias.vigencias;
fonteContaBancariaRecursoMovimentado = Dados.contabilidade.v1.contaBancariaRecursoMovimentado;

mapaAdministrado = [:];
mapaMovimento = [:];

dados = [];

filtroVigencias = []

if(p_entidade){
  filtroVigencias << "entidade.id in (${p_entidade.join(',')})"
}

if(p_situacao == "ATIVA"){
  filtroVigencias << "dataFinal is null"
} else if (p_situacao == "INATIVA"){
  filtroVigencias << "dataFinal is not null"
}

if(p_banco){
  filtroVigencias << "contaBancariaEntidade.id in (${p_banco.join(',')})"
}

if(p_agencia){
  filtroVigencias << "contaBancariaEntidade.conta.agencia.id in (${p_agencia.join(',')})"
}


filtroVigencias = filtroVigencias.join(" and ")

entidadeNome = ""
banco = ""
agencia = ""
descricao = ""
conta = ""
situacao = ""
tipo = ""

vigencias = fonteVigencias.busca(criterio: filtroVigencias,campos: "id, contaBancariaEntidade(id, contaCorrente, contaPoupanca, contaSalario, conta(numero, digito, situacao, banco(numeroBanco, nome), agencia(numeroAgencia, digitoAgencia, nome)), descricao), entidade(nome), dataFinal").collect{it}

idVigencias = vigencias.contaBancariaEntidade.id

idVigencias.collate(100).each{ idVigencia ->

  contasBancariasRecursosAdministrados = fonteContasBancariasRecursosAdministrados.busca(criterio: "contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id in (${idVigencia.join(', ')}) and contaBancariaRecurso.contaBancariaEntidadeExercicio.exercicio.ano = $p_exercicio", campos: "contaBancariaRecurso(contaBancariaEntidadeExercicio(contaBancariaEntidade(id)), recurso(id, descricao, numero))").each{ itemContasBancariasRecursosAdministrados ->
    imprimir "Administrado: " + itemContasBancariasRecursosAdministrados

    if(p_recurso && !(p_recurso.contains(itemContasBancariasRecursosAdministrados.contaBancariaRecurso.recurso.id))){
      return
    }
    
    chave = itemContasBancariasRecursosAdministrados.contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id
    
    if(!mapaAdministrado[chave]){
      mapaAdministrado[chave] = [[
        descricao: itemContasBancariasRecursosAdministrados.contaBancariaRecurso.recurso.descricao,
        numero: itemContasBancariasRecursosAdministrados.contaBancariaRecurso.recurso.numero,
      ]]
    }else{
      mapaAdministrado[chave] << [
        descricao: itemContasBancariasRecursosAdministrados.contaBancariaRecurso.recurso.descricao,
        numero: itemContasBancariasRecursosAdministrados.contaBancariaRecurso.recurso.numero,
      ]
    }
  }
  
  contaBancariaRecursoMovimentado = fonteContaBancariaRecursoMovimentado.busca(criterio: "contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id in (${idVigencia.join(', ')}) and contaBancariaRecurso.contaBancariaEntidadeExercicio.exercicio.ano = $p_exercicio", campos: "contaBancariaRecurso(recurso(id, descricao, numero), contaBancariaEntidadeExercicio(exercicio(ano), contaBancariaEntidade(id)))").each{ itemContaBancariaRecursoMovimentado ->
    imprimir "Movimentado: " + itemContaBancariaRecursoMovimentado
    
    if(p_recurso && !(p_recurso.contains(itemContaBancariaRecursoMovimentado.contaBancariaRecurso.recurso.id))){
      return
    }
    
    chave = itemContaBancariaRecursoMovimentado.contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id
    
    if(!mapaMovimento[chave]){
      mapaMovimento[chave] = [[
        descricao: itemContaBancariaRecursoMovimentado.contaBancariaRecurso.recurso.descricao,
        numero: itemContaBancariaRecursoMovimentado.contaBancariaRecurso.recurso.numero,
      ]]
    }else{
      mapaMovimento[chave] << [
        descricao: itemContaBancariaRecursoMovimentado.contaBancariaRecurso.recurso.descricao,
        numero: itemContaBancariaRecursoMovimentado.contaBancariaRecurso.recurso.numero,
      ]
    }
  }
}

vigencias.each{ itemVigencias ->

  if(itemVigencias.contaBancariaEntidade.contaCorrente && p_tipo_conta == "CORRENTE" || itemVigencias.contaBancariaEntidade.contaPoupanca && p_tipo_conta == "APLICACAO" || itemVigencias.contaBancariaEntidade.contaSalario && p_tipo_conta == "SALARIO" || !p_tipo_conta){
    
    if (itemVigencias.contaBancariaEntidade.contaCorrente){
      tipo = "Corrente"
    } 
    if (itemVigencias.contaBancariaEntidade.contaPoupanca){
      tipo = "Aplicação"
    } 
    if(itemVigencias.contaBancariaEntidade.contaCorrente && itemVigencias.contaBancariaEntidade.contaPoupanca) {
      tipo = "Aplicação, Corrente"
    }
    if (itemVigencias.contaBancariaEntidade.contaSalario){
      tipo = "Salário"
    }
    
    if (itemVigencias.dataFinal.format("yyyy-MM-dd") == "1800-01-01") {
      situacao = "Ativa"
    } else if (!itemVigencias.dataFinal.format("yyyy-MM-dd") != "1800-01-01") {
      situacao = "Inativa"
    }
    
    chave = itemVigencias.contaBancariaEntidade.id
    
    dados << [
      entidadeNome: itemVigencias.entidade.nome,
      banco: itemVigencias.contaBancariaEntidade.conta.banco.numeroBanco + " - " + itemVigencias.contaBancariaEntidade.conta.banco.nome,
      agencia: itemVigencias.contaBancariaEntidade.conta.agencia.numeroAgencia + " - " + itemVigencias.contaBancariaEntidade.conta.agencia.digitoAgencia + " (" + itemVigencias.contaBancariaEntidade.conta.agencia.nome + ")",
      descricao: itemVigencias.contaBancariaEntidade.descricao,
      conta: itemVigencias.contaBancariaEntidade.conta.numero + " - " + itemVigencias.contaBancariaEntidade.conta.digito,
      situacao: situacao,
      tipo: tipo,
      recursoAdministrado: mapaAdministrado[chave] ?: [],
      recursoMovimentado: mapaMovimento[chave] ?: [],
    ] 
  }
}

def newListDatabase = []
for(ln in dados){
  linha = setAgrupamentos(p_quebrar_por,ln)
  linha += ln
  newListDatabase << linha
}

listaDados = [];
for(it in newListDatabase){
  
  if(p_recurso && !it.recursoAdministrado && !it.recursoMovimentado){
    continue
  }
     
  listaDados << [ 
    grupo1: it.grupo1,
    agrupador1: it.agrupador1,
    grupo2: it.grupo2,
    agrupador2: it.agrupador2,
    grupo3: it.grupo3,
    agrupador3: it.agrupador3,
    grupo4: it.grupo4,
    agrupador4: it.agrupador4,
    banco: it.banco,
    agencia: it.agencia,
    descricao: it.descricao,
    conta: it.conta,
    situacao: it.situacao,
    tipo: it.tipo,
    recursoAdministrado: it.recursoAdministrado,
    recursoMovimentado: it.recursoMovimentado,
    siaficIdentificacao: siaficIdentificacao
  ];
}

listaDados.each{ i ->
  //imprimir JSON.escrever(i)
  fonte.inserirLinha(i)
}
//imprimir listaDados.size()

return fonte;