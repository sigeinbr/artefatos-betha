mapaSecretaria = [
  "1": "ADMINISTRAÇÃO",
  "2": "ASSISTÊNCIA SOCIAL",
  "3": "EDUCAÇÃO",
  "4": "OUTROS",
  "5": "SAÚDE",
  "6": "TRANSPORTE SAÚDE"
]

competenciaParam = parametros.competencia.valor
tipoProcessamento = parametros.tipoProcessamento.selecionados
subTipoProcessamento = parametros.subTipoProcessamento.selecionados
selecaoAvancada = parametros.selecaoAvancada?.selecionado?:"0"
selecaoAvancada = Numeros.numero(""+selecaoAvancada)

tipoEvento = parametros.tipoEvento.selecionados.valor

tipoProcessamentoSelecao = []
percorrer(tipoProcessamento){
  tipoProcessamentoSelecao << it.valor
}
subTipoProcessamentoSelecao = []
percorrer(subTipoProcessamento){
  subTipoProcessamentoSelecao << it.valor
}

se(selecaoAvancada > 0){
  selecaoAvancada = "id in (${(""+selecaoAvancada).substituir("[","").substituir("]","")})"
}senao{
  selecaoAvancada = ""
}

def converterTexto(texto){
  texto = texto.expressao(~/[à|á|ã]/).substituirPor("a")
  .expressao(~/[Á|Ã|À]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[É|É]/).substituirPor("")
  .expressao(~/[í]/).substituirPor("i")
  .expressao(~/[Í]/).substituirPor("I")
  .expressao(~/[õ|ó|ô]/).substituirPor("o")
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  //.expressao(~/ /).substituirPor(" ")
  .expressao(~/[~\\n~\|~\/~\|-|_|*|!|@|#|$|%|¨|&|*|^|´|~|:|;|)|(|%|~\-|]/).substituirPor("")
  return texto.toString().trim().toUpperCase()
}

// Converte o valor bruto do campo adicional (1 a 6, ou a descrição) na descrição da opção
def descricaoSecretaria(valor) {
  if (valor == null) return ""
  if (valor instanceof Map) {
    if (valor.isEmpty()) return ""
    valor = valor.descricao ?: valor.valor ?: valor.nome
    if (valor == null) return ""
  }
  def chave = valor instanceof Number ? valor.intValue().toString() : valor.toString().trim()
  if (chave == "{}" || chave == "[:]") return ""
  return mapaSecretaria[chave] ?: chave
}

fonteRemuneracoes = Dados.folha.v2.remuneracoes;
filtroRemuneracoes = Criterio.onde("competencia").igual(competenciaParam.toString()).
  e("tipoProcessamento").contidoEm(tipoProcessamentoSelecao, [delimitador: "'"]).
  e("subTipoProcessamento").contidoEm(subTipoProcessamentoSelecao, [delimitador: "'"]).
  e("matricula.id").contidoEm(parametros.matricula.selecionados.valor, , [delimitador: ""])

dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(campos: "codigoMatricula(numero), matricula(grupoFuncional(descricao, id), organograma(id, numero, descricao), funcionario(cargo(id, descricao), cargoComissionado(id, descricao), nivelSalarial(id, descricao), classeReferencia(id, classe, referencia), vinculoEmpregaticio(id, descricao, sefip), unidadePagamento), pessoa(nome, id, cpf, dataNascimento, sexo, pis), dataInicioContrato, tipo, id, situacao, rendimentoMensal, inicioVigencia, estagiario(cargo(descricao), unidadePagamento)), id, tipoProcessamento, subTipoProcessamento, competencia, totalBruto, totalDesconto, valorLiquido, eventos(id, tipo, classificacaoEvento, valorReferencia, codigoEvento, valorCalculado, descricaoEvento, configuracaoEventoId)", criterio: filtroRemuneracoes,parametros:["selecaoAvancada":selecaoAvancada])

def todosEventos = dadosRemuneracoes
.collectMany { it.eventos.findAll{s -> s.tipo in tipoEvento} }
.sort { it.codigoEvento }
.collect { converterTexto("$it.codigoEvento $it.descricaoEvento") }
.unique()
email = ""
endereco = ""
imprimir "todosEventos: " + todosEventos

// Secretaria: busca os organogramas usados (fonte de organogramas) com os campos adicionais
fonteOrganogramas = Dados.pessoal.v2.organogramas
mapaSecretariaOrganograma = [:]
idsOrganogramas = dadosRemuneracoes.collect { it.matricula.organograma.id }.unique()

carregarOrganogramas = { criterioLote ->
  def camposOrg = "id, numero, descricao, camposAdicionais.padrao.sec"
  def lista
  if (criterioLote) {
    lista = fonteOrganogramas.busca(campos: camposOrg, criterio: criterioLote.toString())
  } else {
    lista = fonteOrganogramas.busca(campos: camposOrg)
  }
  lista.each { org ->
    def bruto = org.camposAdicionais?.padrao?.sec
    mapaSecretariaOrganograma[org.id.toString()] = bruto
    if (bruto != null) {
      imprimir "organograma " + org.numero + " secretaria bruta: " + bruto
    }
  }
  imprimir "organogramas lidos nesta busca: " + lista.size()
}

try {
  idsOrganogramas.collate(100).each { lote ->
    carregarOrganogramas("id in (" + lote.join(",") + ")")
  }
} catch (Exception e) {
  imprimir "busca filtrada de organogramas falhou: " + e.message + " - buscando todos os organogramas"
  mapaSecretariaOrganograma.clear()
  try {
    carregarOrganogramas("")
  } catch (Exception e2) {
    imprimir "busca de organogramas falhou: " + e2.message
  }
}

// Lotação física: fonte de matrículas + cache para não repetir a consulta por matrícula
fonteMatriculas = Dados.pessoal.v2.matriculas
cacheLotacaoFisica = [:]

def linhas = dadosRemuneracoes.collect { registro ->
  email = ""
  fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
  dadosPessoaFisica2 = fontePessoaFisica.buscaEmail(campos: "descricao, endereco",parametros:["pessoaFisicaId":registro.matricula.pessoa.id])
  percorrer (dadosPessoaFisica2) { itemPessoaFisica2 ->
    email = itemPessoaFisica2.endereco?:"Não informado"
  }
  dadosPessoaFisica = fontePessoaFisica.buscaEndereco(campos: "numero, bairro(nome, municipio(nome)), logradouro(descricao)",parametros:["pessoaFisicaId":registro.matricula.pessoa.id])
  percorrer (dadosPessoaFisica) { itemPessoaFisica ->
    endereco = itemPessoaFisica.bairro.municipio.nome + " - " + itemPessoaFisica.logradouro.descricao + " - " + itemPessoaFisica.numero + " - " + itemPessoaFisica.bairro.nome
  }

  // Telefone(s) da pessoa: todos os números distintos, separados por " / "
  def dadosTelefone = fontePessoaFisica.buscaTelefone(campos: "descricao, numero",parametros:["pessoaFisicaId":registro.matricula.pessoa.id])
  def telefone = dadosTelefone.collect { it.numero }.findAll { it }.unique().join(" / ")

  // Secretaria (campo adicional do organograma)
  def secretariaDescricao = descricaoSecretaria(mapaSecretariaOrganograma[registro.matricula.organograma.id.toString()])

  def matriculaId = registro.matricula.id
  lotacaoFisicaDescricao = ""
  if (cacheLotacaoFisica.containsKey(matriculaId)) {
    lotacaoFisicaDescricao = cacheLotacaoFisica[matriculaId]
  } else {
    def lotacoes = fonteMatriculas.buscaMatriculaLotacaoFisica(
      campos: "id, dataInicio, dataFim, principal, lotacaoFisica(id, descricao), matricula(id)",
      criterio: "",
      parametros: ["matriculaId": matriculaId.toInteger()]
    )
    if (lotacoes.size() > 0) {
      def candidatas = lotacoes.findAll { it.dataFim == null }
      if (candidatas.isEmpty()) { candidatas = lotacoes }
      def escolhida = candidatas.find { it.principal } ?: candidatas.sort { it.dataInicio }.last()
      lotacaoFisicaDescricao = escolhida.lotacaoFisica?.descricao ?: ""
    }
    cacheLotacaoFisica[matriculaId] = lotacaoFisicaDescricao
  }

  def linha = [:].withDefault { 0.0 }
  linha[converterTexto("Competencia")] = registro.competencia.toString()
  linha[converterTexto("Matricula")] = registro.codigoMatricula.numero
  linha[converterTexto("Nome")] = converterTexto(registro.matricula.pessoa.nome)
  linha[converterTexto("Organograma Numero")] = registro.matricula.organograma.numero
  linha[converterTexto("Organograma Descricao")] = converterTexto(registro.matricula.organograma.descricao)
  linha[converterTexto("Secretaria")] = converterTexto(secretariaDescricao)
  linha[converterTexto("Lotacao Fisica")] = converterTexto(lotacaoFisicaDescricao)
  linha[converterTexto("Cargo efetivo")] = converterTexto(registro.matricula.funcionario.cargo?.descricao?:registro.matricula.estagiario.cargo?.descricao?:"")
  linha[converterTexto("Cargo comissionado")] = converterTexto(registro.matricula.funcionario.cargoComissionado?.descricao?:"")
  linha[converterTexto("Nivel")] = converterTexto(registro.matricula.funcionario.nivelSalarial?.descricao?:"")
  linha[converterTexto("Classe")] = converterTexto(registro.matricula.funcionario.classeReferencia?.classe?:"")
  linha[converterTexto("Referencia")] = converterTexto(registro.matricula.funcionario.classeReferencia?.referencia?:"")
  linha[converterTexto("Unidade Pag.")] = converterTexto(registro.matricula.funcionario.unidadePagamento?:registro.matricula.estagiario.unidadePagamento)
  linha[converterTexto("Vinculo empregaticio")] = converterTexto(registro.matricula.funcionario.vinculoEmpregaticio.descricao)
  linha[converterTexto("Data nascimento")] = registro.matricula.pessoa.dataNascimento?.formatar("dd/MM/yyyy")?:""
  linha[converterTexto("Admissao")] = registro.matricula.dataInicioContrato.formatar("dd/MM/yyyy")
  linha[converterTexto("CPF")] = registro.matricula.pessoa.cpf.toString()
  linha[converterTexto("Email")] = email
  linha[converterTexto("Telefone")] = telefone
  linha[converterTexto("Endereço")] = endereco
  linha[converterTexto("Salario Base")] = registro.matricula.rendimentoMensal
  linha[converterTexto("Bruto")] = registro.totalBruto
  linha[converterTexto("Desconto")] = registro.totalDesconto
  linha[converterTexto("Liquido")] = registro.valorLiquido
  registro.eventos.each { evento ->
    se(evento.tipo in tipoEvento){
      def chave = converterTexto("$evento.codigoEvento $evento.descricaoEvento")

      linha[chave] += evento.valorCalculado
      imprimir chave, linha[chave]
    }
  }
  imprimir linha
  return linha
}

arquivo = Arquivo.novo("horizontal.csv","csv", [delimitador: "$parametros.separador.valor"])

def cabecalho = ["Competencia"] + ["Matricula"] + ["Nome"] + ["Organograma Numero"] + ["Organograma Descricao"] + ["Secretaria"] + ["Lotacao Fisica"] + ["Cargo efetivo"] + ["Cargo comissionado"] + ["Nivel"] + ["Classe"] + ["Referencia"] + ["Unidade Pag."] + ["Vinculo empregaticio"] + ["Data nascimento"] + ["Admissao"] + ["CPF"] + ["E-mail"] + ["Telefone"] + ["Endereço"] + ["Salario Base"] + ["Bruto"] + ["Desconto"] + ["Liquido"] + todosEventos

arquivo.escrever(cabecalho.join(parametros.separador.valor))
arquivo.novaLinha()
imprimir cabecalho.join(parametros.separador.valor)
linhas.each { linha ->
  def valores = cabecalho.collect { coluna ->
    //imprimir "coluna: $coluna"
    linha.get(converterTexto(coluna), 0.0).toString().substituir(".",",")
  }
  arquivo.escrever(valores.join(parametros.separador.valor))
  arquivo.novaLinha()
  imprimir valores.join(parametros.separador.valor)
}

Resultado.arquivo(arquivo)
