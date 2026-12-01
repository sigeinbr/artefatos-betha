//versao 10, ajustado o margem_completo + retorno

arquivosParam = parametros.arquivos.selecionados.valor
subTipoProcessamento = ['INTEGRAL']//parametros.subTipoProcessamento.selecionados.valor
tipoProcessamento = ['MENSAL']//parametros.tipoProcessamento.selecionados.valor
competencia = parametros.competencia.valor
tipoMatricula = parametros.tipoMatricula.selecionados.valor
situacaoMatricula = parametros.situacaoMatricula.selecionados.valor
empresa = parametros.empresa.valor
filial = parametros.filial.valor

imprimir "arquivosParam: $arquivosParam"

tipoArquivo = "txt"
encoding = "UTF-8"

def Alfa(texto, qtd){
  alfa = "$texto"
  alfa = Caracteres.esquerda(alfa+Caracteres.repetir(" ", qtd),qtd)
  alfa = alfa.expressao(~/[à|á|ã|â]/).substituirPor("a")
  .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|Ê]/).substituirPor("E")
  .expressao(~/[í]/).substituirPor("i")  
  .expressao(~/[Í]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/[,|~\|~\/~\|-|_|*|!|@|#|$|%|¨|&|*|^|´|º|ª|~|:|;|)|(|%|~\-|]/).substituirPor(" ")
  retornar alfa
}

def Numerico(numero, qtd){
  numero = "$numero";
  numero = Caracteres.direita(Caracteres.repetir(" ", qtd)+numero,qtd)
  retornar numero;
}

def NumericoZerado(numero, qtd){
  numero = "$numero";
  numero = Caracteres.direita(Caracteres.repetir("0", qtd)+numero,qtd)
  retornar numero;
}


if("verbas" in arquivosParam){
  imprimir "Iniciando arquivo de verbas."
  
  arquivo = Arquivo.novo("verbas.txt", "$tipoArquivo", [encoding: "$encoding"])
  arquivo.escrever("\ufeff")
  
  verbas = []
  fonteConfiguracaoMargemConsignavel = Dados.rh.v1.configuracaoMargemConsignavel;
  dadosMargem = fonteConfiguracaoMargemConsignavel.busca(campos: "eventos(configuracaoEvento(codigo, id, descricao, tipo), id, ordem), opcaoNegativa, buscarEmprestimo, percentual, descricao, eventosEmprestimos(configuracaoEvento(id, codigo, descricao, tipo), id, ordem)")
  
  fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;
  filtroConfiguracaoEvento = "tipo in ('VENCIMENTO', 'DESCONTO')"
  
  dadosConfiguracaoEvento = fonteConfiguracaoEvento.busca(criterio: filtroConfiguracaoEvento,campos: "id, codigo, descricao, inicioVigencia, tipo")
  
  percorrer (dadosConfiguracaoEvento) { e ->
    natureza = e.tipo == "VENCIMENTO"? 'P' : 'D'
    
    incideBaseCalculo = 'N'
    
    if(dadosMargem.any{s -> s.eventos.any{ t -> t.id == e.id}}){
      incideBaseCalculo = 'S'
    }
    
    incideMargem = 'N'
    if(dadosMargem.any{s -> s.eventosEmprestimos.any{ t -> t.id == e.id}}){
      incideMargem = 'S'
    }
    
    arquivo.escrever(NumericoZerado(e.codigo, 40))
    arquivo.escrever(Alfa("$e.descricao", 30))
    arquivo.escrever(Alfa("$natureza", 1))
    arquivo.escrever(Alfa("$incideBaseCalculo", 1))
    arquivo.novaLinha();
    
  }
  Resultado.arquivo(arquivo)
  imprimir "Finalizando arquivo de verbas."
}

if("margem_completo" in arquivosParam){
  imprimir "Iniciando margem completo."
  arquivo = Arquivo.novo("margemCompleto.txt", "$tipoArquivo", [encoding: "$encoding"])
  arquivo.escrever("\ufeff")
  //iniciar aqui
  fonteMargemConsignavel = Dados.rh.v1.margemConsignavel;
  filtroMargemConsignavel = Criterio.onde("competenciaMargem").igual(competencia.toString())

  imprimir "filtroMargemConsignavel: $filtroMargemConsignavel"

  dadosMargemConsignavel = fonteMargemConsignavel.busca(criterio: filtroMargemConsignavel,campos: "valorMargem, matricula(id, tipo, codigoMatriculaFormatado), configuracaoMargemConsignavel(id), id, competenciaMargem, dataMargem, dataValidade, eventos(valor, id, evento(id, codigo, tipo, descricao))")

  fonteMatriculas = Dados.pessoal.v2.matriculas;

  percorrer (dadosMargemConsignavel) { m ->
    filtroMatricula = Criterio.onde("id").igual(m.matricula.id).
      e("situacao").contidoEm(situacaoMatricula, [delimitador: "'"]).
      e("tipo").contidoEm(tipoMatricula, [delimitador: "'"])

    itensMatricula = fonteMatriculas.busca(criterio: filtroMatricula,campos: "id, tipo, dataInicioContrato, pessoa(id, nome, cpf, dataNascimento), rendimentoMensal, rescisao(data), funcionario(vinculoEmpregaticio(id, descricao, sefip)), organograma(id, numero, descricao), codigoMatricula(numero, contrato)")

    percorrer (itensMatricula) { itemMatricula ->
      pfEmail = Dados.pessoal.v2.pessoaFisica.buscaEmail(campos: "descricao, id, endereco",parametros:["pessoaFisicaId":itemMatricula.pessoa.id], primeiro:true)
      email = pfEmail?.endereco?:""

      imprimir "email: $email; pessoa: $itemMatricula.pessoa.id"

      pfCelular = Dados.pessoal.v2.pessoaFisica.buscaTelefone(campos: "tipo, numero, descricao, id",parametros:["pessoaFisicaId":itemMatricula.pessoa.id]).find{it.tipo == 'CELULAR'}
      celular = pfCelular?.numero?:""

      imprimir "celular: $celular"

      dadosPessoaFisica = Dados.pessoal.v2.pessoaFisica.busca(criterio: "id = $itemMatricula.pessoa.id",campos: "orgaoEmissorRg, ufRg, numeroRgIdentidade")
      carteiraIdentidade = ""

      percorrer(dadosPessoaFisica){ pf ->
        carteiraIdentidade = "${Alfa(pf.ufRg, 2)}${NumericoZerado(pf.numeroRgIdentidade, 13)}"
      }

      margemConsignada = m.valorMargem ?: 0
      somatorioVencimentos = m.eventos?.findAll{ s -> s.evento.tipo == 'VENCIMENTO' }?.sum(0, {it.valor}) ?: 0
      somatorioDescontosObrigatorios = m.eventos?.findAll{ s -> s.evento.tipo == 'DESCONTO' }?.sum(0, {it.valor}) ?: 0
      somatorioDescontosFacultativos = 0

      salarioBruto = Numeros.arredonda(itemMatricula.rendimentoMensal, 2)
      margemConsignada = Numeros.arredonda(margemConsignada, 2)
      somatorioVencimentos = Numeros.arredonda(somatorioVencimentos, 2)
      somatorioDescontosObrigatorios = Numeros.arredonda(somatorioDescontosObrigatorios, 2)
      somatorioDescontosFacultativos = Numeros.arredonda(somatorioDescontosFacultativos, 2)

      dataNascimento = itemMatricula.pessoa.dataNascimento?.formatar("ddMMyyyy")
      dataAdmissao = itemMatricula.dataInicioContrato?.formatar("ddMMyyyy")

      dataFinalContrato = itemMatricula?.rescisao?.data?.with { format("yyyy-MM-dd") == "1800-01-01" ? "" : format("ddMMyyyy") } ?: ""

      vinculoEmpregaticio = itemMatricula?.funcionario?.vinculoEmpregaticio?.descricao?:""

      se(itemMatricula.tipo in ['APOSENTADO', 'PENSIONISTA']){
        vinculoEmpregaticio = itemMatricula.$tipo.descricao
      }

      localDeTrabalho = itemMatricula?.organograma?.descricao?:""

      arquivo.escrever(NumericoZerado("$itemMatricula.codigoMatricula.numero", 10)) //matricula
      arquivo.escrever(NumericoZerado("$itemMatricula.pessoa.cpf", 11)) //cpf
      arquivo.escrever(Alfa(			"$itemMatricula.pessoa.nome", 50)) //nome completo
      arquivo.escrever(NumericoZerado("$empresa", 3)) //empresa
      arquivo.escrever(NumericoZerado("$filial", 3)) //filial
      arquivo.escrever(NumericoZerado("$margemConsignada", 10)) //valor da margem
      arquivo.escrever(NumericoZerado("$salarioBruto", 10)) //salario bruto
      arquivo.escrever(NumericoZerado("$somatorioVencimentos", 10))
      arquivo.escrever(NumericoZerado("$somatorioDescontosObrigatorios", 10))
      arquivo.escrever(NumericoZerado("$somatorioDescontosFacultativos", 10))
      arquivo.escrever(NumericoZerado("$dataNascimento", 8))
      arquivo.escrever(NumericoZerado("$dataAdmissao", 8))
      arquivo.escrever(NumericoZerado("$dataFinalContrato", 8))
      arquivo.escrever(Alfa(			"$vinculoEmpregaticio", 40))
      arquivo.escrever(Alfa(			"$localDeTrabalho", 40))
      arquivo.escrever(Alfa(			"$carteiraIdentidade", 15))
      arquivo.escrever(Alfa(			"$celular", 11))
      arquivo.escrever(Alfa(			"$email", 100))
      arquivo.novaLinha();
    }
  }

  Resultado.arquivo(arquivo)
  imprimir "Finalizando margem completo."
}


if("movimentos" in arquivosParam){ //buscar 96474 com emprestimo caixa
  imprimir "Iniciando movimentos."
  arquivo = Arquivo.novo("movimentos.txt", "$tipoArquivo", [encoding: "$encoding"])
  arquivo.escrever("\ufeff")
  //iniciar aqui
  
  //buscar eventos que devem aparecer no movimentos
  filtroConfiguracaoEvento = "tipo = 'DESCONTO' and naturezaRubrica in ('EMPRESTIMO_CONSIGNADO_DESCONTO', 'EMPRESTIMO_ECONSIGNADO_DESCONTO')"
  dadosConfiguracaoEvento = Dados.folha.v2.configuracaoEvento.busca(criterio: filtroConfiguracaoEvento,campos: "id, codigo, descricao, tipo, naturezaRubrica, classificacao")
  
  codigosEventos = dadosConfiguracaoEvento.collect{it.codigo}.unique()
  
  anoCompetenciaInicial = competencia.toString().esquerda(4).toInteger()
  mesCompetenciaInicial = competencia.toString().direita(2).toInteger()
  dataInicial = Datas.data(anoCompetenciaInicial, mesCompetenciaInicial, 1)
  dataFinal = dataInicial + 1.mes - 1.dia
  
  dataInicialFormatada = dataInicial.formatar("yyyy-MM-dd")
  dataFinalFormatada = dataFinal.formatar("yyyy-MM-dd")
  
  fonteLancamentoEvento = Dados.folha.v2.lancamentoEvento;
  filtroLancamentoEvento = Criterio.onde("subTipoProcessamento").contidoEm(subTipoProcessamento, [delimitador: "'"]).
    e("tipoProcessamento").contidoEm(tipoProcessamento, [delimitador: "'"]).
    e("dataInicial").menorOuIgualQue(dataInicialFormatada, [delimitador: ""]).
    e("dataFinal").maiorOuIgualQue(dataInicialFormatada, [delimitador: ""]).
    e("configuracao.codigo").contidoEm(codigosEventos)
  
  imprimir "filtroLancamentoEvento: $filtroLancamentoEvento"
  
  dadosLancamentoEvento = fonteLancamentoEvento.buscaLacamentoEvento(criterio: filtroLancamentoEvento,campos: "valor, dataFinal, dataInicial, subTipoProcessamento, tipoProcessamento, id, configuracao(tipo, unidade, descricao, codigo, id), matricula(id, tipo, pessoa(cpf, nome, id), codigoMatricula(numero))")
  
  percorrer (dadosLancamentoEvento) { l ->
    imprimir "lancamento: $l"
    valor = Numeros.arredonda(l.valor, 2)

    // Prazo total do contrato
    prazoTotal = Datas.diferencaMeses(l.dataInicial, l.dataFinal) + 1

    // Quantidade de parcelas pagas até a competência
    quantidadeParcelasPagas = Datas.diferencaMeses(l.dataInicial, dataInicial) + 1

    // Limita o valor entre 0 e o prazo total
    quantidadeParcelasPagas = Math.max(0, Math.min(quantidadeParcelasPagas, prazoTotal))
    
    arquivo.escrever(NumericoZerado("$l.matricula.codigoMatricula.numero", 10))
    arquivo.escrever(NumericoZerado("$l.matricula.pessoa.cpf", 11))
    arquivo.escrever(Alfa(			"$l.matricula.pessoa.nome", 50))
    arquivo.escrever(NumericoZerado("$empresa", 3)) //empresa
    arquivo.escrever(NumericoZerado("$filial", 3)) //filial
    arquivo.escrever(Alfa(			"$l.configuracao.codigo", 3))
    arquivo.escrever(NumericoZerado("$valor", 10))
    arquivo.escrever(NumericoZerado("$prazoTotal", 3))
    arquivo.escrever(NumericoZerado("$quantidadeParcelasPagas", 3))
    arquivo.escrever(NumericoZerado("${dataInicial.formatar("MMyyyy")}", 3))
    arquivo.novaLinha();
  }
  
  Resultado.arquivo(arquivo)
  imprimir "finalizando movimentos."
}
if("retorno" in arquivosParam){
  imprimir "Iniciando retorno."
  arquivo = Arquivo.novo("retorno.txt", "$tipoArquivo", [encoding: "$encoding"])
  arquivo.escrever("\ufeff")

  // mesma configuração de evento usada no movimentos
  filtroConfiguracaoEvento = "tipo = 'DESCONTO' and naturezaRubrica in ('EMPRESTIMO_CONSIGNADO_DESCONTO', 'EMPRESTIMO_ECONSIGNADO_DESCONTO')"
  dadosConfiguracaoEvento = Dados.folha.v2.configuracaoEvento.busca(criterio: filtroConfiguracaoEvento, campos: "id, codigo, descricao, tipo, naturezaRubrica, classificacao")
  codigosEventos = dadosConfiguracaoEvento.collect{it.codigo}.unique()

  anoCompetenciaInicial = competencia.toString().esquerda(4).toInteger()
  mesCompetenciaInicial = competencia.toString().direita(2).toInteger()
  dataInicial = Datas.data(anoCompetenciaInicial, mesCompetenciaInicial, 1)
  dataFinal = dataInicial + 1.mes - 1.dia

  dataInicialFormatada = dataInicial.formatar("yyyy-MM-dd")
  dataFinalFormatada = dataFinal.formatar("yyyy-MM-dd")
  periodoFormatado = dataInicial.formatar("MMyyyy")

  // ---- Previsto: mesmo lançamento de evento buscado no movimentos ----
  fonteLancamentoEvento = Dados.folha.v2.lancamentoEvento
  filtroLancamentoEvento = Criterio.onde("subTipoProcessamento").contidoEm(subTipoProcessamento, [delimitador: "'"]).
    e("tipoProcessamento").contidoEm(tipoProcessamento, [delimitador: "'"]).
    e("dataInicial").menorOuIgualQue(dataInicialFormatada, [delimitador: ""]).
    e("dataFinal").maiorOuIgualQue(dataInicialFormatada, [delimitador: ""]).
    e("configuracao.codigo").contidoEm(codigosEventos).
    e("valor").maiorQue(0)

  dadosLancamentoEvento = fonteLancamentoEvento.buscaLacamentoEvento(criterio: filtroLancamentoEvento, ordenacao: "matricula.pessoa.nome", campos: "valor, dataFinal, dataInicial, subTipoProcessamento, tipoProcessamento, id, configuracao(tipo, unidade, descricao, codigo, id), matricula(id, tipo, pessoa(cpf, nome, id), codigoMatricula(numero))")

  // ---- Realizado: o que de fato saiu na folha (mesma competência) ----
  fonteRemuneracoes = Dados.folha.v2.remuneracoes
  filtroRemuneracoes = Criterio.onde("subTipoProcessamento").contidoEm(subTipoProcessamento, [delimitador: "'"]).
    e("tipoProcessamento").contidoEm(tipoProcessamento, [delimitador: "'"]).
    e("competencia").igual(competencia.toString()).
    e("matricula.situacao").contidoEm(situacaoMatricula, [delimitador: "'"]).
    e("matricula.tipo").contidoEm(tipoMatricula, [delimitador: "'"])

  dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: filtroRemuneracoes, campos: "matricula(id), eventos(id, tipo, classificacaoEvento, valorCalculado, codigoEvento)")

  // mapa matriculaId + codigoEvento -> lançamento previsto (dados completos: pessoa, matricula, valor)
  mapaPrevisto = [:]
  percorrer(dadosLancamentoEvento) { l ->
    chave = [matricula: l.matricula.id, evento: l.configuracao.codigo]
    mapaPrevisto[chave] = l
  }

  // loop principal dirigido pela remuneração (já filtrada por situação/tipo),
  // assim matrícula fora do filtro (ex: demitida) nunca gera linha no retorno
  percorrer(dadosRemuneracoes) { r ->
    
    percorrer(codigosEventos) { codigoEvento ->
      chave = [matricula: r.matricula.id, evento: codigoEvento]
      l = mapaPrevisto[chave]
      if (l == null) return // nao houve lancamento previsto desse evento para essa matricula

      valorPrevisto = Numeros.arredonda(l.valor, 2)
      valorRealizado = Numeros.arredonda(r.eventos.findAll{ it.codigoEvento == codigoEvento }.sum(0){ it.valorCalculado }, 2)

      if(valorRealizado == 0){
        statusParcela = "R"
        motivoDoNaoDesconto = "Nao localizado desconto na folha (sem margem, matricula afastada/inativa ou evento nao processado)"
      } else if(valorRealizado < valorPrevisto){
        statusParcela = "P"
        motivoDoNaoDesconto = "Desconto realizado parcialmente (provavel limite de margem)"
      } else {
        statusParcela = "T"
        motivoDoNaoDesconto = ""
      }

      arquivo.escrever(NumericoZerado("$l.matricula.codigoMatricula.numero", 10))
      arquivo.escrever(NumericoZerado("$l.matricula.pessoa.cpf", 11))
      arquivo.escrever(Alfa(			"$l.matricula.pessoa.nome", 50))
      arquivo.escrever(NumericoZerado("$empresa", 3))
      arquivo.escrever(NumericoZerado("$filial", 3))
      arquivo.escrever(Alfa(			"$l.configuracao.codigo", 3))
      arquivo.escrever(NumericoZerado("$valorPrevisto", 10))
      arquivo.escrever(NumericoZerado("$valorRealizado", 10))
      arquivo.escrever(Alfa(			"$motivoDoNaoDesconto", 100))
      arquivo.escrever(Alfa(			"$statusParcela", 1))
      arquivo.escrever(NumericoZerado("$periodoFormatado", 6))
      arquivo.novaLinha();
    }
  }

  Resultado.arquivo(arquivo)
  imprimir "Finalizando retorno."
}