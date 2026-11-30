//parametros
tipo = parametros.tipoInclusao.selecionado.valor
matricula = parametros.matricula.selecionado.valor
matriculas = (""+matricula).substituir("[","").substituir("]","")

getTexto = { texto, quantidade ->
  texto = (texto + " ".repetir(quantidade)).esquerda(quantidade)
  return texto
}

esquema = [
  tipo: Esquema.caracter, // INCLUSICAO OU ALTERACAO
  matricula:Esquema.caracter,
  nome: Esquema.caracter,
  dataNascimento: Esquema.caracter,
  cpf: Esquema.caracter,
  nomeMae: Esquema.caracter,
  nomePai: Esquema.caracter,
  sexo: Esquema.caracter,
  nacionalidade: Esquema.caracter,
  naturalidade: Esquema.caracter,
  uf: Esquema.caracter,
  tituloEleitor: Esquema.caracter,
  
  rg: Esquema.caracter,
  orgaoEmissorRg: Esquema.caracter,
  ufEmissorRg: Esquema.caracter,
  dataEmissaoRg: Esquema.caracter,
  
  ctps: Esquema.caracter,
  serieCtps: Esquema.caracter,
  ufCtps: Esquema.caracter,
  dataEmissaoCtps: Esquema.caracter,
  anoPrimeiroEmprego: Esquema.caracter,
  cnpjEmpregador: Esquema.caracter,
  
  endereco: Esquema.caracter,
  numeroEndereco: Esquema.caracter,
  complementoEndereco: Esquema.caracter,
  bairroEndereco: Esquema.caracter,
  municipioEndereco: Esquema.caracter,
  ufEndereco: Esquema.caracter,
  cepEndereco: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteMatriculas = Dados.pessoal.v2.matriculas;
//filtroMatriculas = "id = 15410615"
filtroMatriculas = "id in ($matriculas)"
dadosMatriculas = fonteMatriculas.busca(criterio: filtroMatriculas,campos: "codigoMatricula.numero, pessoa(nome, cpf, dataNascimento, sexo, filiacao(nome, tipoFiliacao), endereco(numero, cep, complemento, bairro(nome, municipio(nome, uf)), logradouro(descricao)), id, ctps, ufEmissaoCtps, pis, serieCtps), id, tipo, dataInicioContrato, situacao, inicioVigencia, rendimentoMensal, funcionario.primeiroEmprego")

percorrer (dadosMatriculas) { m ->
  //Nome mae
  dadosPessoaFisica = fontePessoaFisica.buscaFiliacao(campos: "tipoFiliacao, nome",parametros:["pessoaFisicaId":m.pessoa.id])
  
  nomePai = ""
  nomeMae = ""
  percorrer (dadosPessoaFisica) { pf ->
    if(pf.tipoFiliacao == "MAE"){
      nomeMae = pf.nome
    }
    if(pf.tipoFiliacao == "PAI"){
      nomePai = pf.nome
    }
  }
  
  anoPrimeiroEmprego = ""
  se(m.funcionario.primeiroEmprego == true){
    anoPrimeiroEmprego = m.dataInicioContrato.formatar("yyyy")
  }
  
  nacionalidade = "Brasileiro"
  naturalidade = m.pessoa.endereco.bairro.municipio.nome
  ufNascimento = m.pessoa.endereco.bairro.municipio.uf
  tituloEleitor = ""
  rg = ""
  orgaoEmissorRg = ""
  ufEmissorRg = ""
  dataEmissaoRg = ""
  dataEmissaoCtps = ""
  
  
  pessoa = fontePessoaFisica.busca(primeiro:true, criterio: "id = $m.pessoa.id",campos: "dataEmissaoCarteiraTrabalho, nacionalidade, naturalidade, ufNaturalidade, numeroTituloEleitor, numeroRgIdentidade, orgaoEmissorRg, ufRg, dataEmissaoRg")
  
  fonteEntidadesDatabase = Dados.pessoal.v2.entidadesDatabase;
  cnpjEmpregador = fonteEntidadesDatabase.buscaEntidadesMesmoDatabase(campos: "cnpj", primeiro: true)?.cnpj?:""
  
  
  if(pessoa != null){
    nacionalidade = pessoa.nacionalidade
    naturalidade = pessoa.naturalidade
    ufNascimento = pessoa.ufRg
    tituloEleitor = pessoa.numeroTituloEleitor
    rg = pessoa.numeroRgIdentidade
    orgaoEmissorRg = pessoa.orgaoEmissorRg
    ufEmissorRg = pessoa.ufRg
    dataEmissaoRg = pessoa.dataEmissaoRg
    dataEmissaoCtps = pessoa.dataEmissaoCarteiraTrabalho
  }
  sexo = m.pessoa.sexo?.esquerda(1)?.maiusculo?:" "
  registro = [
    tipo: tipo,
    nome: getTexto(m.pessoa.nome,50),
    matricula: m.codigoMatricula.numero,
    dataNascimento: m.pessoa.dataNascimento.formatar("ddMMyyyy"),
    cpf: getTexto(m.pessoa.cpf,11),
    nomeMae: getTexto(nomeMae,50),
    nomePai: getTexto(nomePai,50),
    sexo: sexo,
    nacionalidade: getTexto(nacionalidade, 20),
    naturalidade: getTexto(naturalidade,20),
    uf: getTexto(ufNascimento,2),
    tituloEleitor: getTexto(tituloEleitor,13),
    
    rg: getTexto(rg, 11),
    orgaoEmissorRg: getTexto(orgaoEmissorRg,8),
    ufEmissorRg: getTexto(ufEmissorRg,2),
    dataEmissaoRg: dataEmissaoRg.formatar("ddMMyyyy"),
    
    ctps: getTexto(m.pessoa.ctps,10),
    serieCtps: getTexto(m.pessoa.serieCtps,5),
    ufCtps: getTexto(m.pessoa.ufEmissaoCtps,2),
    dataEmissaoCtps: dataEmissaoCtps.formatar("ddMMyyyy"),
    anoPrimeiroEmprego: getTexto(anoPrimeiroEmprego,4),
    cnpjEmpregador: getTexto(cnpjEmpregador,14), 
    
    endereco: getTexto(m.pessoa.endereco.logradouro.descricao,50),
    numeroEndereco: getTexto(m.pessoa.endereco.numero,5),
    complementoEndereco: getTexto(m.pessoa.endereco.complemento,15),
    bairroEndereco: getTexto(m.pessoa.endereco.bairro.nome,30),
    municipioEndereco: getTexto(m.pessoa.endereco.bairro.municipio.nome,30),
    ufEndereco: getTexto(m.pessoa.endereco.bairro.municipio.uf,2),
    cepEndereco: getTexto(m.pessoa.endereco.cep,8),
  ]
  fonte.inserirLinha(registro)
  
  imprimir "Registro: $registro"
}

retornar fonte