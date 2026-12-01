p_processo = parametros.p_processo.valor
p_matricula = parametros.p_matricula.selecionado.valor
p_emitente = parametros.p_emitente.selecionado.valor

esquema = [
  processo      : Esquema.caracter,
  pessoaNome    : Esquema.caracter,
  pessoaSexo	: Esquema.caracter,
  atoAdmissao   : Esquema.caracter,
  dataAdmissao  : Esquema.caracter,
  dataNomeacao  : Esquema.caracter,
  cargo         : Esquema.caracter,
  matricula     : Esquema.caracter,
  organograma   : Esquema.caracter,
  atoDemissao   : Esquema.caracter,
  dataDemissao  : Esquema.caracter,
  emitente      : Esquema.caracter,
  matEmitente   : Esquema.caracter,
  dataHoje      : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

atoAdmissao = ""
dataAdmissao = ""
atoDemissao = ""
dataDemissao = ""

fonteMatriculas = Dados.pessoal.v2.matriculas;
filtroMatriculas = "id = $p_matricula"
dadosMatriculas = fonteMatriculas.busca(
  criterio: filtroMatriculas,
  campos: "pessoa(nome), funcionario(cargo(descricao)), codigoMatricula(numero), organograma(descricao), rescisao(id, data), dataInicioContrato, pessoa.sexo"
)

percorrer (dadosMatriculas) { item ->
  
  dataAdmissao = item.dataInicioContrato.formatar("dd ' de ' MMMM ' de ' yyyy")
  dataDemissao = item.rescisao.id ? item.rescisao.data.format("dd/MM/yyyy") : ""
  
  fonteMovimentacao = Dados.pessoal.v2.movimentacao;
  filtroMovimentacao = "matricula.id = $p_matricula"
  dadosMovimentacao = fonteMovimentacao.busca(
    criterio: filtroMovimentacao,
    campos: "ato(numeroOficial, dataCriacao), tipoMovimentacao",
    ordenacao: "dataMovimentacao desc"
  )
  
  percorrer(dadosMovimentacao) { itemMovimentacao ->
    
    se(itemMovimentacao.tipoMovimentacao == "ADMISSAO"){
      atoAdmissao = itemMovimentacao.ato.numeroOficial + "/" + itemMovimentacao.ato.dataCriacao.ano
      //dataAdmissao = itemMovimentacao.ato.dataCriacao.dia + " de " + itemMovimentacao.ato.dataCriacao.mes + " de " + itemMovimentacao.ato.dataCriacao.ano
      //dataAdmissao = itemMovimentacao.ato.dataCriacao.formatar("dd ' de ' MMMM ' de ' yyyy")
    }
    se(itemMovimentacao.tipoMovimentacao in ["DEMISSAO", "RESCISAO"]){
      atoDemissao = itemMovimentacao.ato.numeroOficial + "/" + itemMovimentacao.ato.dataCriacao.ano
    }
  }
  
  fonteMatriculas = Dados.pessoal.v2.matriculas;
  filtroMatriculas = "id = $p_emitente"
  dadosEmitente = fonteMatriculas.busca(
    criterio: filtroMatriculas,
    campos: "pessoa(nome), codigoMatricula(numero)",
    primeiro:true
  )
  
  processo      = p_processo
  pessoaNome    = item.pessoa.nome
  pessoaSexo 	= item.pessoa.sexo
  atoAdmissao   = atoAdmissao
  dataAdmissao  = dataAdmissao
  dataNomeacao  = item.dataInicioContrato.formatar("dd/MM/yyyy")
  cargo         = item.funcionario.cargo.descricao
  matricula     = item.codigoMatricula.numero
  organograma   = item.organograma.descricao
  atoDemissao   = atoDemissao
  dataDemissao  = dataDemissao
  emitente      = dadosEmitente.pessoa.nome
  matEmitente   = dadosEmitente.codigoMatricula.numero
  
  fonte.inserirLinha(
    processo		: processo,
    pessoaNome		: pessoaNome,
    pessoaSexo		: pessoaSexo,
    atoAdmissao		: atoAdmissao,
    dataAdmissao	: dataAdmissao,
    dataNomeacao	: dataNomeacao,
    cargo			: cargo,
    matricula		: matricula,
    organograma		: organograma,
    atoDemissao		: atoDemissao,
    dataDemissao	: dataDemissao,
    emitente		: emitente,
    matEmitente		: matEmitente,
    dataHoje		: Datas.hoje().formatar("dd ' de ' MMMM ' de ' yyyy")
  )
  
  imprimir "processo - " + processo
  imprimir "pessoaNome - " + pessoaNome
  imprimir "atoAdmissao - " + atoAdmissao
  imprimir "dataAdmissao - " + dataAdmissao
  imprimir "dataNomeacao - " + dataNomeacao
  imprimir "cargo - " + cargo
  imprimir "matricula - " + matricula
  imprimir "organograma - " + organograma
  imprimir "atoDemissao - " + atoDemissao
  imprimir "dataDemissao - " + dataDemissao
  imprimir "emitente - " + emitente
  imprimir "matEmitente - " + matEmitente
}

retornar fonte