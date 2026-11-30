p_matricula = parametros.p_matricula.selecionado.valor
p_emitente = parametros.p_emitente.selecionado.valor
p_diretor = parametros.diretor_secretario.selecionado.valor

esquema = [
  pessoaNome           : Esquema.caracter,
  cpf                  : Esquema.caracter,
  atoAdmissao          : Esquema.caracter,
  dataAdmissao         : Esquema.caracter,
  dataNomeacao         : Esquema.caracter,
  cargo                : Esquema.caracter,
  matricula            : Esquema.caracter,
  organograma          : Esquema.caracter,
  atoDemissao          : Esquema.caracter,
  dataDemissao         : Esquema.caracter,
  emitente             : Esquema.caracter,
  matEmitente          : Esquema.caracter,
  dataHoje             : Esquema.caracter,
  nomeDiretor          : Esquema.caracter,
  matrDiretor          : Esquema.caracter,
  cargosOcupados       : Esquema.objeto([
    cargo		       : Esquema.caracter,
    vinculo		       : Esquema.caracter,
    dataInicioContrato : Esquema.caracter,
    dataFimContrato    : Esquema.caracter,
  ])
]

fonte = Dados.dinamico.v2.novo(esquema)

cargosOcupados = []
atoAdmissao = ""
dataAdmissao = ""
atoDemissao = ""
dataDemissao = ""

fonteMatriculas = Dados.pessoal.v2.matriculas;
filtroMatriculas = "id = $p_matricula"
dadosMatriculas = fonteMatriculas.busca(
  criterio: filtroMatriculas,
  campos: "pessoa(nome, cpf), funcionario(cargo(descricao)), codigoMatricula(numero), organograma(descricao), dataInicioContrato, rescisao.data"
)

percorrer (dadosMatriculas) { item ->
  
  diretor = fonteMatriculas.busca(criterio: "id = $p_diretor", campos: "pessoa(id, nome, cpf), funcionario(cargo(descricao)), codigoMatricula(numero), pensionista(dataObito)", primeiro:true)
  
  fonteMovimentacao = Dados.pessoal.v2.movimentacao;
  filtroMovimentacao = "matricula.id = $p_matricula"
  dadosMovimentacao = fonteMovimentacao.busca(
    criterio: filtroMovimentacao,
    campos: "ato(numeroOficial, dataCriacao), tipoMovimentacao",
    ordenacao: "dataMovimentacao"
  )
  
  percorrer(dadosMovimentacao) { itemMovimentacao ->
    
    se(itemMovimentacao.tipoMovimentacao == "ADMISSAO"){
      atoAdmissao = itemMovimentacao.ato.numeroOficial + "/" + itemMovimentacao.ato.dataCriacao.ano
      //dataAdmissao = itemMovimentacao.ato.dataCriacao.dia + " de " + itemMovimentacao.ato.dataCriacao.mes + " de " + itemMovimentacao.ato.dataCriacao.ano
      dataAdmissao = itemMovimentacao.ato.dataCriacao.formatar("dd ' de ' MMMM ' de ' yyyy")
    }
    se(itemMovimentacao.tipoMovimentacao == "DEMISSAO"){
      atoDemissao = itemMovimentacao.ato.numeroOficial + "/" + itemMovimentacao.ato.dataCriacao.ano
      dataDemissao = itemMovimentacao.ato.dataCriacao.formatar("dd ' de ' MMMM ' de ' yyyy")
    }
  }
  
  fonteMatriculas = Dados.pessoal.v2.matriculas;
  filtroMatriculas = "id = $p_emitente"
  dadosEmitente = fonteMatriculas.busca(
    criterio: filtroMatriculas,
    campos: "pessoa(nome), codigoMatricula(numero)",
    primeiro:true
  )

fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula;
filtroHistoricoMatricula = "id = $p_matricula or origem.id = $p_matricula"
dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(criterio: filtroHistoricoMatricula,campos: "dataInicioContrato, rescisao.data, funcionario(vinculoEmpregaticio(descricao), cargo(descricao))")

percorrer (dadosHistoricoMatricula) { ihm ->
  dataFinal = ihm.rescisao?.data?.formatar("dd/MM/yyyy")
  se(ihm.rescisao.data.ano == 1800){
    dataFinal = " até a presente data"
  }senao{
    dataFinal = " até $dataFinal"
  }
  cargosOcupados << [
    cargo              : ihm.funcionario.cargo.descricao,
    vinculo            : "Vínculo " + ihm.funcionario.vinculoEmpregaticio.descricao,
    dataInicioContrato : ihm.dataInicioContrato.formatar("dd/MM/yyyy"),
    dataFimContrato    : dataFinal
  ]
  
  imprimir cargosOcupados
}
  
  pessoaNome    = item.pessoa.nome
  cpf           = item.pessoa.cpf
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
  nomeDiretor   = diretor.pessoa.nome
  matrDiretor   = diretor.codigoMatricula.numero
  
  fonte.inserirLinha(
    pessoaNome    : pessoaNome,
    cpf           : cpf,
    atoAdmissao   : atoAdmissao,
    dataAdmissao  : dataAdmissao,
    dataNomeacao  : dataNomeacao,
    cargo         : cargo,
    matricula     : matricula,
    organograma   : organograma,
    atoDemissao   : atoDemissao,
    dataDemissao  : dataDemissao,
    emitente      : emitente,
    matEmitente   : matEmitente,
    dataHoje      : Datas.hoje().formatar("dd ' de ' MMMM ' de ' yyyy"),
    nomeDiretor   : nomeDiretor,
    matrDiretor   : matrDiretor,
    cargosOcupados: cargosOcupados
  )
  
  /*imprimir "pessoaNome - " + pessoaNome
  imprimir "cpf - " + cpf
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
  imprimir "cargosOcupados - " + cargosOcupados*/
}

retornar fonte