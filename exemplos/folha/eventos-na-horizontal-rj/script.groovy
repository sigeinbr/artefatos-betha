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
          //.expressao(~/  /).substituirPor(" ")
          .expressao(~/[~\\n~\|~\/~\|-|_|*|!|@|#|$|%|¨|&|*|^|´|~|:|;|)|(|%|~\-|]/).substituirPor("")
  return texto.toString().trim().toUpperCase()
}

fonteRemuneracoes = Dados.folha.v2.remuneracoes;
filtroRemuneracoes = Criterio.onde("competencia").igual(competenciaParam.toString()).
  e("tipoProcessamento").contidoEm(tipoProcessamentoSelecao, [delimitador: "'"]).
  e("subTipoProcessamento").contidoEm(subTipoProcessamentoSelecao, [delimitador: "'"]).
  e("matricula.id").contidoEm(parametros.matricula.selecionados.valor, , [delimitador: ""])

dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(campos: "codigoMatricula(numero), matricula(grupoFuncional(descricao, id), organograma(id, numero, descricao), funcionario(cargo(id, descricao), cargoComissionado(id, descricao), vinculoEmpregaticio(id, descricao, sefip)), pessoa(nome, id, cpf, dataNascimento, sexo, pis), dataInicioContrato, tipo, id, situacao, rendimentoMensal, inicioVigencia), id, tipoProcessamento, subTipoProcessamento, competencia, totalBruto, totalDesconto, valorLiquido, eventos(id, tipo, classificacaoEvento, valorReferencia, codigoEvento, valorCalculado, descricaoEvento, configuracaoEventoId)", criterio: filtroRemuneracoes,parametros:["selecaoAvancada":selecaoAvancada])




def todosEventos = dadosRemuneracoes
.collectMany { it.eventos.findAll{s -> s.tipo in tipoEvento} }
.sort { it.codigoEvento }
.collect { converterTexto("$it.codigoEvento $it.descricaoEvento") }
.unique()

imprimir "todosEventos: " + todosEventos

def linhas = dadosRemuneracoes.collect { registro ->
  def linha = [:].withDefault { 0.0 }
  linha[converterTexto("Competencia")] = registro.competencia.toString()
  linha[converterTexto("Matricula")] = registro.codigoMatricula.numero
  linha[converterTexto("Nome")] = converterTexto(registro.matricula.pessoa.nome)
  linha[converterTexto("Organograma Numero")] = registro.matricula.organograma.numero
  linha[converterTexto("Organograma Descricao")] = converterTexto(registro.matricula.organograma.descricao)
  linha[converterTexto("Cargo efetivo")] = converterTexto(registro.matricula.funcionario.cargo?.descricao?:"")
  linha[converterTexto("Cargo comissionado")] = converterTexto(registro.matricula.funcionario.cargoComissionado?.descricao?:"")
  linha[converterTexto("Vinculo empregaticio")] = converterTexto(registro.matricula.funcionario.vinculoEmpregaticio.descricao)
  linha[converterTexto("Data nascimento")] = registro.matricula.pessoa.dataNascimento?.formatar("dd/MM/yyyy")?:""
  linha[converterTexto("Admissao")] = registro.matricula.dataInicioContrato.formatar("dd/MM/yyyy")
  linha[converterTexto("CPF")] = registro.matricula.pessoa.cpf.toString()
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

def cabecalho = ["Competencia"] + ["Matricula"] + ["Nome"] + ["Organograma Numero"] + ["Organograma Descricao"] + ["Cargo efetivo"] + ["Cargo comissionado"] + ["Vinculo empregaticio"] + ["Data nascimento"] + ["Admissao"] + ["CPF"] + todosEventos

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