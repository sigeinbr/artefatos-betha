def extenso = importar "valor_por_extenso"

def esquema = [
  cnpj: Esquema.caracter,
  pessoa: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    pis: Esquema.caracter,
    rg: Esquema.caracter,
    orgaoRg: Esquema.caracter,
    dataEmissaoRg: Esquema.data,
    endereco: Esquema.objeto([
      logradouro: Esquema.caracter,
      numero: Esquema.caracter,
      complemento: Esquema.caracter,
      cep: Esquema.caracter,
      bairro: Esquema.caracter,
      municipio: Esquema.caracter,
      uf: Esquema.caracter      
    ])
  ]),
  servico: Esquema.caracter,
  valorServico: Esquema.numero,
  valorInss: Esquema.numero,
  valorIrrf: Esquema.numero,
  valorSest: Esquema.numero,
  valorOutrosDescontos: Esquema.numero,
  valorTotalDesconto: Esquema.numero,
  valorLiquido: Esquema.numero,
  valorLiquidoExtenso: Esquema.caracter
]

def competencia = parametros.competencia.valor
matriculas = parametros.matriculas.selecionados.valor

if(matriculas.size() == 0){
  matriculas = null
}

/*FORMATACOES*/
def formataCpf = { value ->
  try {
    return value.replaceAll(/(\d{3}).*(\d{3}).*(\d{3}).*(\d{2})/) { tudo, grupo1, grupo2, grupo3, grupo4 -> "$grupo1.$grupo2.$grupo3-$grupo4" }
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
/*FIM FORMATACOES*/

fonte = Dados.dinamico.v2.novo(esquema)

fonteFolha = Dados.folha.v2
fontePessoal = Dados.pessoal.v2

def linha = []

def cnpj = formataCnpj(fontePessoal.entidade.buscaEntidade(primeiro: true).cnpj)

camposFolha = "id, matricula(id, pessoa(id)), totalBruto, valorLiquido, totalDesconto"
//camposFolha = "matricula(id, pessoa(nome, pis, endereco(cep, numero, complemento, bairro(nome, municipio(nome, uf)), logradouro(tipoLogradouro(descricao), descricao)), cpf))"
criterioFolha = Criterio.onde('matricula.tipo').igual('AUTONOMO').
  e('competencia').igual(competencia.toString()).
  //e('tipoProcessamento').contidoEm(['MENSAL']).
  e("tipoProcessamento").contidoEm(parametros.tipoProcessamento.selecionados.valor,[delimitador: "'"]).
  //e('subTipoProcessamento').contidoEm(['INTEGRAL']).
  e("subTipoProcessamento").contidoEm(parametros.subTipoProcessamento.selecionados.valor,[delimitador: "'"]).
  e("matricula.id").contidoEm(matriculas, [delimitador: ""])

dadosFolha = fonteFolha.remuneracoes.busca(criterio: criterioFolha, campos: camposFolha)

dadosFolha.each{ folha ->
  //imprimir folha
  
  def nome = ""
  def cpf = ""
  def pis = ""
  def rg = ""
  def orgaoRg = ""
  def dataEmissaoRg = ""
  
  def logradouro = ""
  def numero = ""
  def complemento = ""
  def cep = "00000000"
  def bairro = ""
  def municipio = ""
  def uf = ""
  
  def servico = ""
  def valorServico = 0.0
  def valorInss = 0.0
  def valorIrrf = 0.0
  def valorSest = 0.0
  def valorOutrosDescontos = 0.0
  def valorTotalDesconto = 0.0
  def valorLiquido = 0.0
  def valorLiquidoExtenso = ""
  
  camposServicoAutonomo = "id,matriculaId,descricao,dataLancamento,numeroDocumento,valor,competencia"
  criterioServicoAutonomo = Criterio.onde('matriculaId').igual(folha.matricula.id)  
  servicoAutonomo = fonteFolha.servicoAutonomo.busca(criterio: criterioServicoAutonomo, campos: camposServicoAutonomo)
  servicoAutonomo = servicoAutonomo.find{s -> s.competencia == competencia}
  imprimir "servicoAutonomo find: $servicoAutonomo"
  
  
  camposPessoaFisica = "nome, cpf, numeroRgIdentidade, orgaoEmissorRg, ufRg, dataEmissaoRg, numeroPisPasep"
  criterioPessoaFisica = Criterio.onde('id').igual(folha.matricula.pessoa.id)
  pessoaFisica = fontePessoal.pessoaFisica.busca(criterio: criterioPessoaFisica, campos: camposPessoaFisica, primeiro: true)
  
  if(pessoaFisica) {
    nome = pessoaFisica.nome
    cpf = formataCpf(pessoaFisica.cpf)
    pis = pessoaFisica.numeroPisPasep?:nulo
    rg = pessoaFisica.numeroRgIdentidade?:""
    orgaoRg = !pessoaFisica.orgaoEmissorRg ? "" : pessoaFisica.orgaoEmissorRg?:"" + "/" + pessoaFisica.ufRg?:""
    dataEmissaoRg = !pessoaFisica.dataEmissaoRg ? nulo : pessoaFisica.dataEmissaoRg
  }
  
  camposPessoaFisicaEndereco = "logradouro(tipoLogradouro(descricao), descricao), numero, complemento, cep, bairro(nome, municipio(nome, estado(uf)))"
  pessoaFisicaEndereco = fontePessoal.pessoaFisica.buscaEndereco(campos: camposPessoaFisicaEndereco, parametros: ["pessoaFisicaId": folha.matricula.pessoa.id], primeiro: true)
  
  if(pessoaFisicaEndereco) {
    logradouro = pessoaFisicaEndereco.logradouro?.tipoLogradouro?.descricao?:"" + " " + pessoaFisicaEndereco?.logradouro?.descricao?:""
    numero = pessoaFisicaEndereco.numero?:""
    complemento = pessoaFisicaEndereco?.complemento?:""
    cep = pessoaFisicaEndereco?.cep?:"00000000"
    bairro = pessoaFisicaEndereco?.bairro?.nome?:""
    municipio = pessoaFisicaEndereco?.bairro?.municipio?.nome?:""
    uf = pessoaFisicaEndereco?.bairro?.municipio?.estado?.uf?:""
  }
  
  servico = servicoAutonomo?.descricao?:""
  valorServico = folha.totalBruto?:0.0
  valorTotalDesconto = folha.totalDesconto?:0.0
  valorLiquido = folha.valorLiquido?:0.0
  
  valorLiquidoExtenso = extenso.getValorPorExtenso(valorLiquido)
  
  for (eventos in fonteFolha.remuneracoes.buscaEventosDaFolha(parametros: [idFolha: folha.id])) {
    
    if ((eventos.tipo == 'DESCONTO') || (eventos.tipo == 'INFORMATIVO_MENOS')) {
      if (eventos.parametrosEvento.classificacao == 'INSS') {
        valorInss += eventos.valorCalculado
      }
      
      if (eventos.parametrosEvento.classificacao == 'IRRF') {
        valorIrrf += eventos.valorCalculado
      }
      
      if ((eventos.parametrosEvento.classificacao == 'SEST') || (eventos.parametrosEvento.classificacao == 'SENAT')) {
        valorSest += eventos.valorCalculado
      }
      
      if(!['INSS','IRRF','SEST', 'SENAT'].contains(eventos.parametrosEvento.classificacao) && !(eventos.tipo in ['INFORMATIVO_MENOS', 'INFORMATIVO_MAIS'])){
        valorOutrosDescontos += eventos.valorCalculado
      }
    }
    
  }
  
  linha = [
    cnpj: cnpj,
    pessoa: [
      nome: nome,
      cpf: cpf,
      pis: pis,
      rg: rg,
      orgaoRg: orgaoRg,
      dataEmissaoRg: dataEmissaoRg,
      endereco: [
        logradouro: logradouro,
        numero: numero,
        complemento: complemento,
        cep: cep,
        bairro: bairro,
        municipio: municipio,
        uf: uf
      ]
    ],
    servico: servico,
    valorServico: valorServico,
    valorInss: valorInss,
    valorIrrf: valorIrrf,
    valorSest: valorSest,
    valorOutrosDescontos: valorOutrosDescontos,
    valorTotalDesconto: valorTotalDesconto,
    valorLiquido: valorLiquido,
    valorLiquidoExtenso: valorLiquidoExtenso
  ]
  
  imprimir "linha: $linha"
  fonte.inserirLinha(linha)
}



retornar fonte