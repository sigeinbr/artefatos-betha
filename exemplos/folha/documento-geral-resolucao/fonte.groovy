esquema = [
  nomePessoa: Esquema.caracter,
  cargo: Esquema.caracter,
  matricula: Esquema.caracter,
  dtObito: Esquema.caracter,
  organograma: Esquema.caracter,
  //
  dataInicio: Esquema.caracter,
  dataFim: Esquema.caracter,
  //
  nomeEmitente: Esquema.caracter,
  matrEmitente: Esquema.caracter,
  //
  nomeDiretor: Esquema.caracter,
  matrDiretor: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

p_funcionario  = parametros.funcionario?.valor ?: ""

listDados = []

matricula = fonteMatriculas.busca(criterio: "id in (${p_funcionario})", campos: "pessoa(id, nome, cpf), funcionario(cargo(descricao)), codigoMatricula(numero), pensionista(dataObito),organograma.descricao", primeiro:true)

criterioPessoaFisica = "id in (${matricula.pessoa.id})"
mapPessoaFisica = Dados.pessoal.v2.pessoaFisica.busca(criterio: criterioPessoaFisica, campos: "id, nome, nomeSocial").collectEntries{[(it.id): it.nomeSocial ?: it.nome]}

dataInicio = parametros?.dataInicio?.valor?.formatar("dd 'de' MMMM 'de' yyyy")?:"";
dataFim = parametros?.dataFim?.valor?.formatar("dd 'de' MMMM 'de' yyyy")?:"";

mapPessoaFisica.keySet().each{ idPessoa ->
  
  
  dtObito = Dados.pessoal.v2.pessoaFisica.buscaCertidao(campos: "tipo, numeroDocumento, modelo, dataDocumento, pessoa(nome, cpf)",parametros:["pessoaFisicaId":matricula.pessoa.id],primeiro:true)?.dataDocumento?:"Não Informada";
  
  emitente = fonteMatriculas.busca(criterio: "id in (${parametros.servidorEmitente.valor})", campos: "pessoa(id, nome, cpf), funcionario(cargo(descricao)), codigoMatricula(numero), pensionista(dataObito)", primeiro:true)
  diretor = fonteMatriculas.busca(criterio: "id in (${parametros.diretor_secretario.valor})", campos: "pessoa(id, nome, cpf), funcionario(cargo(descricao)), codigoMatricula(numero), pensionista(dataObito)", primeiro:true)
  
  listDados << [
    nomePessoa:  mapPessoaFisica[idPessoa],
    cargo: matricula.funcionario.cargo.descricao,
    matricula: matricula.codigoMatricula.numero,
    dtObito: dtObito,
    organograma: matricula.organograma.descricao,
    //
    dataInicio: dataInicio,
    dataFim: dataFim,
    //
    nomeEmitente: emitente.pessoa.nome,
    matrEmitente: emitente.codigoMatricula.numero,
    //
    nomeDiretor: diretor.pessoa.nome,
    matrDiretor: diretor.codigoMatricula.numero
  ]
}   



listDados = listDados.sort{a, b -> a.nome <=> b.nome}

listDados.each{
  fonte.inserirLinha(it)
}


def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

retornar fonte