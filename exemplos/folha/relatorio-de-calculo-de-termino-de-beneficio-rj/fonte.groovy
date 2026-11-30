esquema = [
  //identificacao orgao
  cnpjEntidade: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  enderecoEntidade: Esquema.caracter, // logradouro, numero, andar, apartamento
  bairroEntidade: Esquema.caracter,
  municipioEntidade: Esquema.caracter,
  ufEntidade: Esquema.caracter,
  cepEntidade: Esquema.caracter,
  cnaeEntidade: Esquema.caracter,
  ceiEntidade: Esquema.caracter,
  
  //identificador beneficiario
  matricula: Esquema.caracter,
  nome: Esquema.caracter,
  endereco: Esquema.caracter,
  bairro: Esquema.caracter,
  municipio: Esquema.caracter,
  uf: Esquema.caracter,
  cep: Esquema.caracter,
  pis: Esquema.caracter,
  cpf: Esquema.caracter,
  dataNascimento: Esquema.caracter,
  nomeMae: Esquema.caracter,
  
  totalProventos: Esquema.numero,
  totalDescontos: Esquema.numero,
  totalLiquido: Esquema.numero,
  
  //dados beneficio
  valorBeneficio: Esquema.numero,
  dataAdmissao: Esquema.caracter,
  tipoBeneficio: Esquema.caracter,
  motivoAfastamento: Esquema.caracter,
  codigoAfastamento: Esquema.caracter,
  dataAfastamento: Esquema.caracter,
  proventos: Esquema.lista(Esquema.objeto([
    codigoEvento: Esquema.caracter,
    tipoEvento: Esquema.caracter,
    descricaoEvento: Esquema.caracter,
    valorReferencia: Esquema.numero,
    valorCalculado: Esquema.numero,
  ])),
  descontos: Esquema.lista(Esquema.objeto([
    codigoEvento: Esquema.caracter,
    tipoEvento: Esquema.caracter,
    descricaoEvento: Esquema.caracter,
    valorReferencia: Esquema.numero,
    valorCalculado: Esquema.numero,
  ]))
]

fonte = Dados.dinamico.v2.novo(esquema)


//formatacoes

def formataCpf = { value ->
  try {
    return value.replaceAll(/(\d{3}).*(\d{3}).*(\d{3}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
  } catch (ignore) {
    return value
  }  
  
}

def formataCep = { value ->
  try {
    return value.replaceAll(/(\d{2}).*(\d{3})-*(\d{3})/) { tudo, grupo1, grupo2, grupo3 -> "$grupo1.$grupo2-$grupo3" }
  } catch (ignore) {
    return value
  }  
  
}

def formataCnpj = { value ->
  try {
    return value.replaceAll(/(\d{2}).*(\d{3}).*(\d{3}).*(\d{4}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4, grupo5 -> "$grupo1.$grupo2.$grupo3/$grupo4-$grupo5" }
  } catch (ignore) {
    return value
  }
}

//parametros
competencia = parametros.competencia.valor
tipoProcessamento = parametros.tipoProcessamento.selecionados.valor
subTipoProcessamento = parametros.subTipoProcessamento.selecionados.valor
matriculas = parametros.matriculas.selecionados.valor

//DATA INICIAL
ano = Numeros.numero((""+competencia).esquerda(4))
mes = Numeros.numero((""+competencia).direita(2))
dataInicialDate = Datas.data(ano, mes,1)

dataFinalDate = dataInicialDate + 1.mes - 1.dia

//fontes
fonteRemuneracoes = Dados.folha.v1.remuneracoes;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteAfastamentos = Dados.pessoal.v2.afastamentos;
fonteEntidade = Dados.pessoal.v2.entidade;
fonteMatriculas = Dados.pessoal.v2.matriculas;


//dados da entidade
dadosEntidade = fonteEntidade.buscaEntidade(campos: "id, entityId, vigencia, inicioVigencia, nome, cnpj, endereco(id, cep, numero, complemento, bairro(nome, id, municipio(nome, id, estado(id, nome))), logradouro(descricao, id, cep))", primeiro: true)

/*pessoas com rescisao*/
mapa = [:]

filtroMatriculas = Criterio.onde("tipo").contidoEm(["APOSENTADO", "PENSIONISTA"]).
  e("situacao").contidoEm(["CESSADO", "BENEFICIO_SUSPENSO", "DEMITIDO", "SUSPENSO"]).
  e("id").contidoEm(matriculas, [delimitador: ""])

imprimir "filtroMatriculas: $filtroMatriculas"

dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas,campos: "tipo, id, situacao, formaPagamento, rescisao(data, id, motivoRescisao(classificacao, classificacaoSaqueFgts, classificacaoSefip, tipo, id)), pessoa(id, nome, cpf, dataNascimento, sexo, pis), aposentado(suspensoesCessacoesAposentado(id, tipoSuspensao, dataTermino, dataEfeitoFinanceiro, dataInicial, descricao, motivoSuspensaoCessacao), tipoDeBeneficio, situacaoBeneficio, descricaoBeneficio), pensionista(suspensoesCessacoesPensionista(id, tipoSuspensao, dataInicial, motivoSuspensaoCessacao, descricao, dataTermino, dataEfeitoFinanceiro), duracaoBeneficio, numeroBeneficio, tipoDeBeneficio, situacaoBeneficio, descricaoBeneficio), rendimentoMensal, inicioVigencia, dataInicioContrato,codigoMatricula.numero")
dadosMatriculas = dadosMatriculas.findAll{s -> s.aposentado.suspensoesCessacoesAposentado.findAll{g -> g.dataInicial >= dataInicialDate && g.dataInicial <= dataFinalDate} ||
  s.pensionista.suspensoesCessacoesPensionista.findAll{ q -> q.dataInicial >= dataInicialDate && q.dataInicial <= dataFinalDate}
}
imprimir "dadosMatriculas: ${dadosMatriculas.size()}"

percorrer (dadosMatriculas) { m ->
  //filiacoes (mae)
  mae = fontePessoaFisica.buscaFiliacao(campos: "tipoFiliacao, nome, id",parametros:["pessoaFisicaId":m.pessoa.id]).find{it.tipoFiliacao == "MAE"}
  
  //endereco
  enderecoMatricula = fontePessoaFisica.buscaEndereco(campos: "id, cep, logradouro.descricao, bairro(nome, municipio(id, nome, estado(uf, nome))), numero",parametros:["pessoaFisicaId":m.pessoa.id], primeiro: true)
  
  //tipo do beneficio
  tipoBeneficio = ""
  codigoAfastamento = ""
  dataAfastamento = ""
  motivoAfastamento = ""
  
  if(m.tipo == "APOSENTADO"){
    if(m.aposentado?.tipoDeBeneficio?:"" != ""){
      imprimir "m.aposentado.tipoDeBeneficio: $m.aposentado.tipoDeBeneficio"
      tipoBeneficio = m.aposentado.$tipoDeBeneficio.descricao
      dataAfastamento = m.aposentado?.suspensoesCessacoesAposentado?.first()?.dataInicial?.formatar("dd/MM/yyyy")?:""
      motivoAfastamento = m.aposentado?.suspensoesCessacoesAposentado?.first()?.motivoSuspensaoCessacao?:""
      codigoAfastamento = m.aposentado?.suspensoesCessacoesAposentado?.first()?.$motivoSuspensaoCessacao?.descricao?.split("-")[0]?:""
      
    }
  }
  if(m.tipo == "PENSIONISTA"){
    if(m.pensionista?.tipoDeBeneficio?:"" != ""){
      imprimir "m.pensionista.tipoDeBeneficio: $m.pensionista.tipoDeBeneficio"
      tipoBeneficio = m.pensionista.$tipoDeBeneficio.descricao
      
      dataAfastamento = m.pensionista?.suspensoesCessacoesPensionista?.first()?.dataInicial.formatar("dd/MM/yyyy")?:""
      motivoAfastamento = m.pensionista?.suspensoesCessacoesPensionista?.first().motivoSuspensaoCessacao?:""
      codigoAfastamento = m.pensionista?.suspensoesCessacoesPensionista?.first().$motivoSuspensaoCessacao?.descricao?.split("-")[0]?:""
    }
  }
  
  
  enderecoEntidade = "${dadosEntidade?.endereco?.logradouro?.descricao?:""}, nº ${dadosEntidade?.endereco?.numero?:""}"
  
  endereco = "${enderecoMatricula.logradouro?.descricao?:""} n° ${enderecoMatricula.numero?:""}"
  
  chave = [numeroMatricula: m.codigoMatricula.numero]
  registro =  [
    cnpjEntidade: formataCnpj(dadosEntidade.cnpj),
    nomeEntidade: dadosEntidade.nome,
    enderecoEntidade: enderecoEntidade, // logradouro, numero, andar, apartamento
    bairroEntidade: dadosEntidade.endereco.bairro.nome,
    municipioEntidade: dadosEntidade.endereco.bairro.municipio.nome,
    ufEntidade: dadosEntidade.endereco.bairro.municipio.estado.nome,
    cepEntidade: formataCep(dadosEntidade.endereco.cep),
    cnaeEntidade: "",
    ceiEntidade: "",
    
    matricula: m.codigoMatricula.numero,
    nome: m.pessoa.nome,
    endereco: endereco,
    bairro: enderecoMatricula.bairro?.nome?:"",
    municipio: enderecoMatricula.bairro.municipio?.nome?:"",
    uf: enderecoMatricula.bairro?.municipio?.estado?.nome?:"",
    cep: formataCep(enderecoMatricula.cep?:""),
    pis: m.pessoa.pis?:"",
    cpf: formataCpf(m.pessoa.cpf?:""),
    dataNascimento: m.pessoa?.dataNascimento?.formatar("dd/MM/yyyy")?:"",
    nomeMae: mae?.nome?:"",
    
    valorBeneficio: m.rendimentoMensal,
    dataAdmissao: m.dataInicioContrato.formatar("dd/MM/yyyy"),
    tipoBeneficio: tipoBeneficio,
    motivoAfastamento: motivoAfastamento,
    codigoAfastamento: codigoAfastamento,
    dataAfastamento: dataAfastamento,
    
    proventos: [],
    descontos: [],
    totalProventos: 0, 
    totalDescontos: 0, 
    totalLiquido: 0,
    
  ]
  if(!mapa[chave]){
    mapa[chave] = registro
    imprimir "registro criar: $registro"
  }else{
    imprimir "registro ja existe: $registro"
  }
}


filtroRemuneracoes = Criterio.onde("subTipoProcessamento").contidoEm(subTipoProcessamento).
  e("tipoProcessamento").contidoEm(tipoProcessamento).
  e("matricula.id").contidoEm(matriculas, [delimitador: ""]).
  e("competencia").igual(competencia.toString()).
  e("matricula.tipo").contidoEm(["APOSENTADO", "PENSIONISTA"]).
  e("matricula.situacao").contidoEm(["CESSADO", "BENEFICIO_SUSPENSO", "DEMITIDO", "SUSPENSO"])

imprimir "filtro rem: $filtroRemuneracoes"

dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes,campos: "matricula(aposentado(tipoDeBeneficio), pensionista(tipoDeBeneficio)), codigoMatricula(numero, contrato), matricula(pessoa(nome, cpf, id, pis, dataNascimento, sexo), id, tipo, dataInicioContrato, eSocial, situacao, inicioVigencia, rendimentoMensal, origem(id), codigoMatricula(numero, contrato), rescisao(data, id, motivoRescisao(tipo, id))), id, tipoProcessamento, subTipoProcessamento, competencia, dataPagamento, dataFechamento, totalBruto, totalDesconto, valorLiquido, eventos(id, tipo, valorReferencia, valorCalculado, codigoEvento, descricaoEvento), matricula(rescisao(motivoRescisao(classificacaoSaqueFgts))), matricula(aposentado(suspensoesCessacoesAposentado(tipoSuspensao, dataInicial, id, motivoSuspensaoCessacao, descricao, dataTermino, dataEfeitoFinanceiro, cnpjOrgaoSucessor)), pensionista(suspensoesCessacoesPensionista(id, tipoSuspensao, dataInicial, motivoSuspensaoCessacao, descricao, cnpjOrgaoSucessor, dataTermino, dataEfeitoFinanceiro)))",ordenacao: "matricula.pessoa.nome asc")

dadosRemuneracoes = dadosRemuneracoes.findAll{s -> s.matricula.aposentado.suspensoesCessacoesAposentado.findAll{g -> g.dataInicial >= dataInicialDate && g.dataInicial <= dataFinalDate} ||
  s.matricula.pensionista.suspensoesCessacoesPensionista.findAll{ q -> q.dataInicial >= dataInicialDate && q.dataInicial <= dataFinalDate}
}
imprimir "registros encontrados 1: ${dadosRemuneracoes.size()}"
dadosRemuneracoes = dadosRemuneracoes.findAll{s -> s.matricula.aposentado.suspensoesCessacoesAposentado.size() > 0 || 
  s.matricula.pensionista.suspensoesCessacoesPensionista.size() > 0}
imprimir "registros encontrados 2: ${dadosRemuneracoes.size()}"
percorrer (dadosRemuneracoes) { r ->
  //proventos
  proventos = r.eventos.findAll{it.tipo in ["VENCIMENTO"]}.collect{
    [
      codigoEvento: it.codigoEvento,
      tipoEvento: it.tipo,
      descricaoEvento:it.descricaoEvento,
      valorReferencia: it.valorReferencia,
      valorCalculado: it.valorCalculado,
    ]
  }
  
  imprimir "proventos: $proventos"
  // descontos
  descontos = r.eventos.findAll{it.tipo in ["DESCONTO"]}.collect{
    [
      codigoEvento: it.codigoEvento,
      tipoEvento: it.tipo,
      descricaoEvento: it.descricaoEvento,
      valorReferencia: it.valorReferencia,
      valorCalculado: it.valorCalculado,
    ]
  }
  chave = [numeroMatricula: r.codigoMatricula.numero]
  registro =  [
    proventos: proventos,
    descontos: descontos,
    totalProventos: r.totalBruto, 
    totalDescontos: r.totalDesconto, 
    totalLiquido: r.valorLiquido,
    
  ]
  if(mapa[chave]){
    mapa[chave].proventos.addAll(proventos)
    mapa[chave].descontos.addAll(descontos)
    mapa[chave].totalProventos += r.totalBruto
    mapa[chave].totalDescontos += r.totalDesconto
    mapa[chave].totalLiquido += r.valorLiquido
    imprimir "registro add: $registro"
  }
}

mapa.each{ k, v ->
  fonte.inserirLinha(v)
}


retornar fonte