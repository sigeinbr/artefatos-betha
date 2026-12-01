
// Criar o schema 
esquema = [
  pessoa: Esquema.objeto([
    nome: Esquema.caracter,
    cpf:  Esquema.caracter,
    dataNascimento: Esquema.caracter,
    sexo: Esquema.caracter         
  ]),
  dataAgendamento: Esquema.caracter,
  horaInicio: Esquema.caracter,
  horaFim: Esquema.caracter,
  observacao: Esquema.caracter,
  estabelecimento: Esquema.objeto([
    razaoSocial: Esquema.caracter,
    cnpj: Esquema.caracter,
    endereco: Esquema.caracter
  ]),
  responsavel: Esquema.caracter,
  infoComprovante: Esquema.caracter
];

//Instancia objeto de fonte dinâmica
fonte = Dados.dinamico.v2.novo(esquema);


//Fontes de dados 
fonteAgendamentos = Dados.rh.v1.agendamentos;
fonteEntidade = Dados.pessoal.v1.entidade;
filtroAgendamentos = "id = " + parametros.idAgendamento.toString()
imprimir ("id" + filtroAgendamentos)
dadosEntidade = fonteEntidade.buscaEntidade(campos: "endereco(logradouro(municipio(id, nome, codigoIbge, codigoSiafi, cep)))",primeiro: true)
dadosAgendamentos = fonteAgendamentos.busca(criterio: filtroAgendamentos, campos: "pessoaFisica(id, nome, dataNascimento, cpf, sexo), responsavel(id, nome, dataNascimento, cpf, sexo), agenda(id, descricao, cor), estabelecimento(enderecos(logradouro(id, descricao, cep, tipoLogradouro(id, descricao, abreviatura), municipio(id, nome, estado(id, nome, uf), pais(id, nome))), bairro(id, nome, zonaRural, isPadrao, municipio(id, nome, estado(id, nome, uf), pais(id, nome))), id, cep, numero, complemento, descricao, principal), id, cnpj, razaoSocial, nomeFantasia, tipo, numeroAns), horarioDia(configuracaoAgendamentoHorario(id, horaFinalManha, horaInicialTarde, ativado, diaSemana), id, horaInicial, horaFinal), id, dataAgendamento, observacao")


enderecoEntidade = dadosEntidade['endereco']
municipioEntidade = enderecoEntidade ? enderecoEntidade.logradouro.municipio : null

dataAtual = Datas.extenso(Datas.hoje()) 
 infoComprovante = "";
dataAtual = dataAtual.substring(dataAtual.indexOf(",") ,dataAtual.length())
 
if(municipioEntidade != null){
  infoComprovante = municipioEntidade.nome + dataAtual
}


dadosAgendamentos.each { agendamento ->
  imprimir(agendamento)
  def registro = montarRegistro(agendamento)
  imprimir(registro);
  fonte.inserirLinha(registro);
}


def montarRegistro(Object agendamento) {
  return [
    pessoa: getPessoaFisica(agendamento.pessoaFisica),
    dataAgendamento: formatarData(agendamento.dataAgendamento),
    horaInicio: formatarHora(agendamento.horarioDia.horaInicial),
    horaFim: formatarHora(agendamento.horarioDia.horaFinal),
    observacao: agendamento.observacao,
    estabelecimento: agendamento.estabelecimento ?  getEstabelecimento(agendamento.estabelecimento): null,
    responsavel: agendamento.responsavel.nome,
    infoComprovante: infoComprovante
    
  ]
}


def formatarData(dataAgendamento){
  return dataAgendamento.formatar('dd/MM/YYYY');
}

def formatarHora(hora) {
  return hora.toString();
}
def formatarCnpj(nrCnpj) {
  nrCnpj = nrCnpj != "" ? (nrCnpj.substring(0, 2) + "." + nrCnpj.substring(2, 5) + "." + nrCnpj.substring(5, 8) + "/" + nrCnpj.substring(8, 12) + "-" + nrCnpj.substring(12, 14)) : ""
  return nrCnpj
}


def formatarCpf(nrCpf) {
  nrCpf = nrCpf != "" ? ((nrCpf.substring(0, 3) + "." + nrCpf.substring(3, 6) + "." + nrCpf.substring(6, 9) + "-" + nrCpf.substring(9, 11))) : ""
  return nrCpf
}

def formatarCep(cep) {
  cep = cep != "" ? (cep.substring(0, 5) + "-" + cep.substring(5, 8)) : ""
  return cep
}

def getEstabelecimento(Object estabelecimento) {
  return [
    razaoSocial: estabelecimento.razaoSocial,
    cnpj: formatarCnpj(estabelecimento.cnpj),
    endereco: estabelecimento.enderecos.size() > 0 ? montarEndereco(estabelecimento.enderecos) : ""
  ]	
}

def getPessoaFisica(Object pessoa) {
  return [
    nome: pessoa.nome,
    cpf:  formatarCpf(pessoa.cpf),
    dataNascimento: formatarData(pessoa.dataNascimento),
    sexo: pessoa.sexo == 'FEMININO' ? 'Feminino' : 'Masculino'
  ]	
}

def  montarEndereco(List enderecos){
  Object enderecoPrincipal
 
  if(enderecos.size() > 1){
    enderecoPrincipal = enderecos.find{it.principal == true}
  } else{
    enderecoPrincipal = enderecos[0]
  }
  
  logradouro = enderecoPrincipal.logradouro
  municipio = logradouro ? logradouro.municipio : null
  bairro = enderecoPrincipal.bairro
  estado = municipio ? municipio.estado : null
  cep = enderecoPrincipal.cep
  numero= enderecoPrincipal.numero 
   
  String enderecoFormatado
  if(logradouro != null && logradouro.tipoLogradouro != null && 
     logradouro.tipoLogradouro.abreviatura != null){
      enderecoFormatado = logradouro.tipoLogradouro.abreviatura + ". "
  }
 
  if(logradouro != null && logradouro.descricao != null){
   enderecoFormatado += logradouro.descricao
  }
    
  if(numero != null){
   enderecoFormatado += ", " + numero
  }

  if(bairro != null && bairro.nome != null){
      enderecoFormatado += "-" + bairro.nome
  }

  if(municipio != null && municipio.nome != null){
      enderecoFormatado += ", " + municipio.nome
  }
  
  
  if(estado != null && estado.uf != null){
      enderecoFormatado += "-" + estado.uf
  }
  
  if(cep != null){
      enderecoFormatado += ", " + formatarCep(cep)
  }
  
  return enderecoFormatado
}



retornar fonte;