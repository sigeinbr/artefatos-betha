//Inicio - TRIB-58201
imprimir 'Parâmetros do relatório: ' + parametros

fonteTributos = Dados.tributos.v2
fonteEntidades = Dados.suite.licenciamento.v1;

idSimulacaoParcelamento = parametros.idSimulacao?.valor

parcelas = []
enderecoEntidade = ""

if (idSimulacaoParcelamento == null || Caracteres.vazio(idSimulacaoParcelamento)) {
  mensagem = "O código da simulação do parcelamento é obrigatório"
  Notificacao.nova(mensagem).para(usuario.id).enviar()
  suspender mensagem
}

registroSimulacao = fonteTributos.simulacaoParcelamento.busca(
  criterio: "id = '$idSimulacaoParcelamento'",
  primeiro: true)

if (registroSimulacao == null) {
  mensagem = "Não foi possível encontrar o registro de simulação de parcelamento"
  Notificacao.nova(mensagem).para(usuario.id).enviar()
  suspender mensagem
}

contribuinteSimulacao = fonteTributos.contribuintes.busca(
  criterio: "id = $registroSimulacao.idContribuinte",
  campos: "codigo, nome, cpfCnpj",
  primeiro: true)

entidade = fonteEntidades.entidades.busca(
  criterio: "id = $contextoExecucao.idEntidade",
  campos: "endereco, numero, complemento, bairro, cep, sigla, municipio.nome, telefone",
  primeiro: true)

if (entidade != null) {
  cepFormatado = entidade.cep
  telefoneFormatado = entidade.telefone

  if (cepFormatado || !Caracteres.vazio(cepFormatado)) {
    cepFormatado = cepFormatado.replaceAll(/\D/, '')
    cepFormatado = cepFormatado.replaceAll(/(\d{5})(\d)/, '$1-$2')
  }

  if (telefoneFormatado || !Caracteres.vazio(telefoneFormatado)) {
    telefoneFormatado = telefoneFormatado.replaceAll(/\D/, "")
    telefoneFormatado = telefoneFormatado.replaceAll(/^(\d{2})(\d)/, '($1) $2')
    telefoneFormatado = telefoneFormatado.replaceAll(/(\d)(\d{4})$/, '$1-$2')
  }

  enderecoEntidade = enderecoEntidade
    .concat(entidade.endereco ? entidade.endereco : '')
    .concat(' ')
    .concat(entidade.numero ? entidade.numero : 'S/N')
    .concat(entidade.bairro ? ' - ' + entidade.bairro + ', ' : ' - ')
    .concat(entidade.municipio && entidade.municipio.nome ? entidade.municipio.nome : '')
    .concat(entidade.complemento ? ' - ' + entidade.complemento : '')
    .concat(cepFormatado ? ' - CEP: ' + cepFormatado : '')
    .concat(telefoneFormatado ? ' Fone: ' + telefoneFormatado : '')
}

// Definição da fonte
esquema = [
  dhSimulacao     : Esquema.data,
  vlTotalJuros    : Esquema.numero,
  vlTotalMulta    : Esquema.numero,
  enderecoEntidade: Esquema.caracter,
  contribuinte    : Esquema.objeto([
    codigo : Esquema.inteiro,
    nome   : Esquema.caracter,
    cpfCnpj: Esquema.caracter
  ]),
  parcelas        : Esquema.lista(Esquema.objeto([
    nroParcela            : Esquema.inteiro,
    dataVcto              : Esquema.data,
    valorParcelado        : Esquema.numero,
    valorDesconto         : Esquema.numero,
    valorCorrecaoPrefixada: Esquema.numero,
    valorJuroFinanciamento: Esquema.numero,
    valorJuroParcela      : Esquema.numero,
    valorMultaParcela     : Esquema.numero,
    valorTotalTaxa        : Esquema.numero,
    valorTotal            : Esquema.numero
  ]))
]
fonte = Dados.dinamico.v2.novo(esquema)

percorrer(registroSimulacao.parcelas) { parcela ->
  parcelas << [
    nroParcela            : parcela.nroParcela,
    dataVcto              : parcela.dtVencimento,
    valorParcelado        : parcela.vlParcelado - (parcela.vlJuros + parcela.vlMulta),
    valorDesconto         : parcela.vlDesconto,
    valorCorrecaoPrefixada: parcela.vlCorrecaoPrefixada,
    valorJuroFinanciamento: parcela.vlJurosFinanciamento,
    valorJuroParcela      : parcela.vlJuros,
    valorMultaParcela     : parcela.vlMulta,
    valorTotalTaxa        : parcela.vlTaxas,
    valorTotal            : parcela.vlTotal
  ]
}

linha = [
  dhSimulacao     : registroSimulacao.dhSimulacao,
  vlTotalJuros    : registroSimulacao.vlTotalJuros,
  vlTotalMulta    : registroSimulacao.vlTotalMulta,
  enderecoEntidade: enderecoEntidade,
  contribuinte    : [
    codigo : contribuinteSimulacao.codigo,
    nome   : contribuinteSimulacao.nome,
    cpfCnpj: contribuinteSimulacao.cpfCnpj
  ],
  parcelas        : parcelas
]

fonte.inserirLinha(linha)

imprimir 'EXECUÇÃO DO SCRIPT FINALIZADA'

retornar fonte