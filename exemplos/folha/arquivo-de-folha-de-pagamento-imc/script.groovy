// Fontes utilizadas
dadosFolha = Dados.folha.v1.remuneracoes //busca, buscaEventosDaFolha ou buscaComposicoesBasesFolha
dadosEntidade = Dados.pessoal.v1.entidade //buscaEntidade
organogramas = Dados.pessoal.v1.organogramas //busca
matriculas = Dados.pessoal.v1.matriculas //buscaMatriculaLotacaoFisica
configuracaoOrganogramaEmUso = Dados.pessoal.v1.'configuracoes-organogramas' //buscaMatriculaLotacaoFisica

// Funções
preencherComEspacosEsquerda = { texto, tamanho ->
  Caracteres.repetir(" ", tamanho - texto.size()) + texto
}

preencherComEspacosDireita = { texto, tamanho ->
  texto + Caracteres.repetir(" ", tamanho - texto.size())
}

preencherZerosEsquerda = { numero, tamanho ->
  Caracteres.repetir('0', tamanho - numero.size()) + numero
}

def truncarValor(valor, casas) {
  return valor.setScale(casas, BigDecimal.ROUND_DOWN)
}

def criarListaSomandoOsNumeros(listDigitosPorNivel) {
  def niveisSoma = []
  listDigitosPorNivel.eachWithIndex { nivel, index ->
    if (niveisSoma.size() == 0) {
      niveisSoma << nivel
    } else {
      niveisSoma << listDigitosPorNivel[index] + niveisSoma[index - 1]
    }
  }
  return niveisSoma
}

def validarAplicacaoMascara(numeroSemMascara, listDigitosPorNivel) {
  def totalCaracteres = 0
  listDigitosPorNivel.each { totalCaracteres += it }
  return totalCaracteres != numeroSemMascara.size()  
}

def aplicarMascaraNumeroOrganograma(numeroSemMascara, listDigitosPorNivel) {
  niveisSoma = criarListaSomandoOsNumeros(listDigitosPorNivel)
  numeroComMascara = ""
  cont = niveisSoma[0]
  indexCont = 0
  for (int i = 0; i < numeroSemMascara.size(); i++) {
    if (i == cont - 1) {
      numeroComMascara += numeroSemMascara.getAt(i) + " "
      indexCont++
        if (niveisSoma[indexCont] != null) {
          cont = niveisSoma[indexCont]
        }
    } else {
      numeroComMascara += numeroSemMascara.getAt(i)
    }
  }
  return numeroComMascara
}

//Máscara 0.000,00
def formatarValorMonetario(valor) {
  if (valor == "") {
    return valor
  }
  valorFormatado = java.text.NumberFormat.currencyInstance.format(valor)
  valorIniciandoComCifraDoReal = valorFormatado.take(3) == "R\044 "
  return valorIniciandoComCifraDoReal ? valorFormatado.substring(3, valorFormatado.size()) : valorFormatado
}

//Máscara 0000,00
def formatarValorReferenciaEvento(valor) {
  return valor.replace('.', ',')
}

//Máscara MM/yyyy
def mascaraCompetencia(competencia) {
  array = competencia.toString().split("-")
  return array[1] + "/" + array[0]
}

def mascaraCnpj(cnpj) {
  if (cnpj.size() != 14) {
    imprimir "CNPJ inválido para incluir máscara"
    return cnpj
  }
  return cnpj.substring(0, 2) + "." + cnpj.substring(2, 5) + "." + cnpj.substring(5, 8) + "/" + cnpj.substring(8, 12) + "-" + cnpj.substring(12, 14)
}

// Arquivo
arquivo = Arquivo.novo('folha_pagamento_imc.txt', 'txt', [encoding: 'iso-8859-1']);

//Parametros em geral
exibeEventoFerias = parametros.exibeEventoFerias.selecionado
// Parâmetros competencia
competencia = parametros.competencia.valor

// Parâmetros de secretaria
nivelSecretaria = parametros.secretaria.selecionado.valor.toInteger()

// Parâmetros de centro de custo
nivelCentroCusto = parametros.centroCusto.selecionado.valor.toInteger()

// Parâmetros mensagem da folha
mensagemFolha = parametros.mensagemFolha.valor
if (mensagemFolha == null) {
  mensagemFolha = ""
}

// Parâmetro seleção avançada
selecoesSelecao = []
parametros.selecaoAvancada.selecionados.each { item ->
  selecoesSelecao << item.valor
}
if (selecoesSelecao.size() == 0) {
  selecoesSelecao = nulo
}

//Parâmetro de matricula
matriculaSelecao = []
parametros.matriculaSelecao.selecionados.each { item ->
  matriculaSelecao << item.valor
}
if (matriculaSelecao.size() == 0) {
  matriculaSelecao = nulo
}

// Parâmetro organograma
organogramaSelecao = []
parametros.organogramaSelecao.selecionados.each { item ->
  organogramaSelecao << item.valor
}
if (organogramaSelecao.size() == 0) {
  organogramaSelecao = nulo
} else {
  organogramaSelecao = getOrganogramasFilhos(organogramaSelecao)
}

// Parâmetro lotações físicas
lotacaoFisicaSelecao = []
parametros.lotacaoFisicaSelecao.selecionados.each { item ->
  lotacaoFisicaSelecao << item.valor
}
if (lotacaoFisicaSelecao.size() == 0) {
  lotacaoFisicaSelecao = nulo
}

// Parâmetro situação matricula
situacaoSelecao = []
parametros.situacaoSelecao.selecionados.each { item ->
  situacaoSelecao << item.valor
}

if (situacaoSelecao.size() == 0) {
  situacaoSelecao = nulo
}

// Parâmetro de Processamentos
processamentosSelecao = []
parametros.processamentos.selecionados.each { item ->
  processamentosSelecao << item.valor
}

// Parâmetro de Sub Tipo de Processamentos
subProcessamentosSelecao = []
parametros.subTipoProcessamento.selecionados.each { item ->
  subProcessamentosSelecao << item.valor
}

// Busca dados da entidade
entidade = [:]
dadosEntidade.buscaEntidade().each { e -> entidade = e }

// Busca dados das configuracoes dos organogramas
codigoOrganogramaSecretaria = ""
descricaoOrganogramaSecretaria = ""
codigoOrganogramaCentroCusto = ""

criterioOrganograma = "configuracao.emUso = true"
estruturaOrganograma = organogramas.busca(ordenacao: "numero asc", criterio: criterioOrganograma)
configuracaoOrganogramaNivel = configuracaoOrganogramaEmUso.buscaNiveisEmUso()
/*configuracaoOrganogramaNivel.each { item ->
imprimir "configuracaoOrganogramaNivel : " + item
}*/

// Critério para buscar as folhas
criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
.e('matricula.situacao').contidoEm(situacaoSelecao)
.e('matricula.organograma.id').contidoEm(organogramaSelecao, [delimitador: ''])
.e('matricula.lotacoesFisicas.id').contidoEm(lotacaoFisicaSelecao, [delimitador: ''])
.e('competencia').igual(competencia.toString());

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])
imprimir criterioFolha
folhas = []
def ordenacaoFolha = "matricula.lotacoesFisicas.descricao, matricula.pessoa.nome, matricula.organograma.numero, matricula.codigoMatricula.numero asc"
def listFolhas = []
dadosFolha.busca(ordenacao: ordenacaoFolha, criterio: criterioFolha, parametros: [selecaoAvancada: criterioSelecaoAvancada]).each { folha -> listFolhas << folha }

listFolhas.each { folha ->
  situacaoMatricula = folha.matricula.situacao
  imprimir "situacaoMatricula: " + situacaoMatricula
  imprimir "folha: " + folha
  
  listaDigitosNiveis = []
  configuracaoOrganogramaNivel.each { c -> listaDigitosNiveis << c.quantidadeDigitos }
  
  def estruturaOrganogramaComNumeroFormatado = []
  
  //descaratar os organogramas não usados
  estruturaOrganograma.eachWithIndex { e, index ->
    quantidadeNiveisConfiguracaoEmUso = listaDigitosNiveis.size()
    def numeroOrganogramaComMascara = aplicarMascaraNumeroOrganograma(e.numero, listaDigitosNiveis)
    def numeroOrganogramaMatriculaComMascara = aplicarMascaraNumeroOrganograma(folha.matricula.organograma.numero, listaDigitosNiveis)
    
    //Cria uma lista com os niveis dos organogramas para fazer a comparação
    def niveisOrganograma = numeroOrganogramaComMascara.split(" ")
    def niveisOrganogramaMatricula = numeroOrganogramaMatriculaComMascara.split(" ")
    
    //faz o descarte comparando o nivel dos organograma, mantem apenas
    def listaComparacao = []
    
    //fazer a comparação dos níveis
    for (int i = 0; i < quantidadeNiveisConfiguracaoEmUso - 1; i++) {
      def organograma = null
      def organogramaMatricula = null
      if (niveisOrganograma.size() > i) {
        organograma = niveisOrganograma[i]
      }
      if (niveisOrganogramaMatricula.size() > i) {
        organogramaMatricula = niveisOrganogramaMatricula[i]
      }
      if (organograma != null && organogramaMatricula != null) {
        def resultado = niveisOrganograma[i] == niveisOrganogramaMatricula[i]
        listaComparacao.add(resultado)
      } else {
        listaComparacao.add(false)
      }
    }
    
    //adicionar apenas os itens da "familia" do organograma na lista
    def pertenceOrganograma = false
    for (int i = 0; i < quantidadeNiveisConfiguracaoEmUso - 1; i++) {
      def nivelAvaliado = listaComparacao.take(e.nivel)
      pertenceOrganograma = !nivelAvaliado.contains(false)
    }
    
    imprimir "pertenceOrganograma: " + pertenceOrganograma
    if (pertenceOrganograma) {
      estruturaOrganogramaComNumeroFormatado << [
        id              : e.id,
        descricao       : e.descricao,
        nivel           : e.nivel,
        numeroSemMascara: e.numero,
        numeroComMascara: numeroOrganogramaComMascara
      ]
    }
  }
  
  //Chega aqui apenas os organogramas
  estruturaOrganogramaComNumeroFormatado.each { item ->
    if (item.nivel == nivelSecretaria) {
      codigoOrganogramaSecretaria = item.numeroSemMascara
      descricaoOrganogramaSecretaria = item.descricao
    }
    if (item.nivel == nivelCentroCusto) {
      codigoOrganogramaCentroCusto = item.numeroSemMascara
    }
  }
  
  //Busca a lotação física da matrícula
  def lotacaoFisicaMatricula = "Sem local de trabalho"
  matriculas.buscaMatriculaLotacaoFisica(parametros: [matriculaId: folha.matricula.id]).each { l ->
    lotacaoFisicaMatricula = l.lotacaoFisica.descricao
  }
  def cargoMatricula = ""
  def codigoClassificacaoCbo = ""
  if (folha.matricula.tipo == "FUNCIONARIO") {
    cargoMatricula = folha.matricula.funcionario.cargo.descricao
    codigoClassificacaoCbo = folha.matricula.funcionario.cargo.cbo.codigoClassificacao
  }
  if (folha.matricula.tipo == "ESTAGIARIO") {
    cargoMatricula = folha.matricula.estagiario.cargo.descricao
    codigoClassificacaoCbo = folha.matricula.estagiario.cargo.cbo.codigoClassificacao
  }
  if (folha.matricula.tipo == "AUTONOMO") {
    cargoMatricula = "Autônomo"
  }
  if (folha.matricula.tipo == "APOSENTADO") {
    cargoMatricula = "Aposentado"
  }
  if (folha.matricula.tipo == "PENSIONISTA") {
    cargoMatricula = "Pensionista"
  }
  
  def descricaoTipoSubTipoProcessamento = folha.$tipoProcessamento.get('descricao') + " " + folha.$subTipoProcessamento.get('descricao')
  def nomeMatricula = folha.matricula.pessoa.nome
  def numeroMatricula = folha.matricula.codigoMatricula.numero
  def chave = lotacaoFisicaMatricula + nomeMatricula.toString() + codigoOrganogramaSecretaria.toString() + numeroMatricula.toString(0)
  folhas << [
    //dados da folha
    id                               : folha.id,
    tipoProcessamento                : folha.tipoProcessamento,
    rendimentoMensal                 : folha.matricula.rendimentoMensal,
    nomeBanco                        : folha.matricula.contaBancariaPagamento.agencia.banco.nome,
    numeroContaBancaria              : folha.matricula.contaBancariaPagamento.numero,
    liquido							 : folha.valorLiquido,
    
    //dados do arquivo
    numeroMatricula                  : numeroMatricula,
    descricaoGrupoFuncional          : folha.matricula.grupoFuncional.descricao,
    cidadeEntidade                   : entidade.endereco.bairro.municipio.nome,
    cnpjEntidade                     : mascaraCnpj(entidade.cnpj),
    competenciaParametro             : mascaraCompetencia(folha.competencia),
    nomeMatricula                    : nomeMatricula,
    nomeCargo                        : cargoMatricula,
    codigoClassificacaoCbo           : codigoClassificacaoCbo,
    parametroCodigoEtidade           : "00",
    codigoOrganogramaUsoPrimeiroNivel: codigoOrganogramaSecretaria,
    localTrabalho                    : lotacaoFisicaMatricula,
    descricaoOrganogramaSecretaria   : descricaoOrganogramaSecretaria,
    codigoOrganogramaCentroCusto     : codigoOrganogramaCentroCusto,
    descricaoTipoSubTipoProcessamento: descricaoTipoSubTipoProcessamento
  ]
}

folhas.eachWithIndex { folha, i ->
  def temProximaFolha = folhas[i + 1]
  imprimir "Valor Líquido : " + folha.liquido
  if ( folha.liquido > 0 ) {
    //CABEÇALHO ARQUIVO
    arquivo.escrever("1")
    arquivo.escrever(preencherComEspacosEsquerda(folha.numeroMatricula + "00", 13).take(13))
    arquivo.escrever(preencherComEspacosDireita(folha.descricaoGrupoFuncional, 40).take(40))
    arquivo.escrever(preencherComEspacosDireita(folha.cidadeEntidade, 30).take(30))
    arquivo.escrever(preencherComEspacosDireita(folha.cnpjEntidade, 18).take(18))
    arquivo.escrever(preencherComEspacosDireita(folha.competenciaParametro, 7).take(7))
    arquivo.escrever(preencherComEspacosDireita(folha.nomeMatricula, 40).take(40))
    arquivo.escrever(preencherComEspacosDireita(folha.nomeCargo, 25).take(25))
    arquivo.escrever(preencherComEspacosDireita(folha.codigoClassificacaoCbo, 5).take(5))
    arquivo.escrever(preencherComEspacosDireita(folha.parametroCodigoEtidade, 2))
    arquivo.escrever(preencherComEspacosDireita(folha.codigoOrganogramaUsoPrimeiroNivel, 2).take(2))
    arquivo.escrever(preencherComEspacosDireita(folha.localTrabalho, 70).take(70))
    arquivo.escrever(preencherComEspacosDireita(folha.descricaoOrganogramaSecretaria, 40).take(40))
    arquivo.escrever(preencherComEspacosDireita(folha.codigoOrganogramaCentroCusto, 2).take(2))
    arquivo.escrever(preencherComEspacosDireita(folha.descricaoTipoSubTipoProcessamento, 15).take(15))
    arquivo.novaLinha()
    
    def fgtsMes = 0
    def faixaIrrf = 0
    def totalBruto = 0
    def totalDesconto = 0
    def totalLiquido = 0
    
    for (evento in dadosFolha.buscaEventosDaFolha(campos: "replicado, classificacaoEvento, valorCalculado, valorReferencia, tipo, codigoEvento, descricaoEvento", ordenacao: 'tipo, configuracao.codigo', parametros: [idFolha: folha.id])) {
      if (exibeEventoFerias.toString() == "NAO" && evento.replicado) {
        continue
      }
      diferenteDecimoTerceiro = folha.tipoProcessamento != "DECIMO_TERCEIRO_SALARIO"
      classificacaoFgts13SalarioOuFgtsAvisoPrevio = evento.classificacaoEvento == "FGTS13SAL" || evento.classificacaoEvento == "FGTSAVPRE"
      classificacaoIrrf13SalarioOuIrrfFeriasRescisao = evento.classificacaoEvento == "IRRF13SAL" || evento.classificacaoEvento == "IRRFFERIASRESC"
      
      //Regra do FGTS da competência
      if (evento.classificacaoEvento == "FGTS") {
        fgtsMes += evento.valorCalculado
      }
      if (diferenteDecimoTerceiro && classificacaoFgts13SalarioOuFgtsAvisoPrevio) {
        fgtsMes += evento.valorCalculado
      }     
      
      //Regra da faixa de IRRF da competência
      if (evento.classificacaoEvento == "IRRF") {
        faixaIrrf += evento.valorReferencia
      }
      if (diferenteDecimoTerceiro && classificacaoIrrf13SalarioOuIrrfFeriasRescisao) {
        faixaIrrf += evento.valorReferencia
      }
      if (evento.tipo != "INFORMATIVO_MAIS" && evento.tipo != "INFORMATIVO_MENOS") {
        def provento = ""
        def desconto = ""
        if (evento.tipo == "VENCIMENTO") {
          provento = evento.valorCalculado
          totalBruto += evento.valorCalculado
        }
        if (evento.tipo == "DESCONTO") {
          desconto = evento.valorCalculado
          totalDesconto += evento.valorCalculado
        }
        totalLiquido = totalBruto - totalDesconto
        
        //CONTEÚDO ARQUIVO
        arquivo.escrever("2")
        arquivo.escrever(preencherComEspacosEsquerda(folha.numeroMatricula + "00", 13).take(13))
        arquivo.escrever(preencherZerosEsquerda("$evento.codigoEvento", 3).take(3))
        arquivo.escrever(preencherComEspacosDireita("$evento.descricaoEvento", 20).take(20))
        arquivo.escrever(preencherComEspacosEsquerda(formatarValorReferenciaEvento("$evento.valorReferencia"), 6).take(6))
        arquivo.escrever(preencherComEspacosEsquerda(formatarValorMonetario(provento), 14).take(14))
        arquivo.escrever(preencherComEspacosEsquerda(formatarValorMonetario(desconto), 14).take(14))
        arquivo.novaLinha()
      }
    }
    
    def valorBaseInss = 0
    def valorBaseFgts = 0
    dadosFolha.buscaComposicoesBasesFolha(parametros: [idFolha: folha.id], criterio: "base.classificacao in ('INSS','INSS_13_SALARIO', 'FGTS', 'FGTS_13_SALARIO')").each { item ->
      imprimir item.classificacaoBaseCalculo
      def CLASSIFICACAO_BASE = item.classificacaoBaseCalculo;
      if ("INSS".equals(CLASSIFICACAO_BASE) || "INSS_13_SALARIO".equals(CLASSIFICACAO_BASE)) {
        valorBaseInss += item.valor
      } else {
        valorBaseFgts += item.valor
      }
    }
    
    //Garantir que o arquivo sempre retorne "0,00" nesses campos
    totalBruto = totalBruto != 0 ? totalBruto : 0
    totalDesconto = totalDesconto != 0 ? totalDesconto : 0
    totalLiquido = totalLiquido != 0 ? totalLiquido : 0
    rendimentoMensal = folha.rendimentoMensal != "" ? folha.rendimentoMensal : 0 
    
    //RODAPÉ ARQUIVO
    arquivo.escrever("3")
    arquivo.escrever(preencherComEspacosEsquerda(folha.numeroMatricula + "00", 13).take(13))   
    arquivo.escrever(preencherComEspacosEsquerda(formatarValorMonetario(totalBruto), 18).take(18))
    arquivo.escrever(preencherComEspacosEsquerda(formatarValorMonetario(totalDesconto), 18).take(18))
    arquivo.escrever(preencherComEspacosEsquerda(formatarValorMonetario(totalLiquido), 18).take(18))
    arquivo.escrever(preencherComEspacosEsquerda(formatarValorMonetario(rendimentoMensal), 14).take(14))
    arquivo.escrever(preencherComEspacosEsquerda(formatarValorMonetario(valorBaseInss), 14).take(14))
    arquivo.escrever(preencherComEspacosEsquerda(formatarValorMonetario(valorBaseFgts), 14).take(14))
    arquivo.escrever(preencherComEspacosEsquerda(formatarValorMonetario(fgtsMes), 14).take(14))
    arquivo.escrever(preencherComEspacosEsquerda(formatarValorMonetario(faixaIrrf), 14).take(14)) 
    arquivo.escrever(preencherComEspacosDireita("", 15))
    arquivo.escrever(preencherComEspacosDireita(folha.nomeBanco, 30).take(30))
    arquivo.escrever(preencherComEspacosDireita("C " + "$folha.numeroContaBancaria", 14).take(14))
    arquivo.escrever(preencherComEspacosDireita("$mensagemFolha", 120).take(120))
    if (temProximaFolha) {
      arquivo.novaLinha()
    }
  }
}

def getOrganogramasFilhos(listIdOrganograma) {
  def litaIdOrganogramaRetorno = []
  def criterioOrganograma = Criterio.onde('id').contidoEm(listIdOrganograma, [delimitador: ''])
  imprimir "Criterio organograma: " + criterioOrganograma
  for (item in organogramas.busca(criterio: criterioOrganograma, ordenacao: "numero asc", campos: "configuracao(id), descricao")) {
    def quantidadeDigitos = 0;
    if (item.nivel == 1) {
      imprimir "Organograma de nivel 1: " + item.descricao
      item.configuracao.niveis.each { itemNivel ->
        if (itemNivel.nivel == item.nivel) {
          quantidadeDigitos = itemNivel.quantidadeDigitos
        }
      }
      if (quantidadeDigitos == 0) {
        if (!litaIdOrganogramaRetorno.contains(item.id)) {
          litaIdOrganogramaRetorno << item.id
        }
        continue;
      }
      def inicioNumeroPrincipal = item.numero.substring(0, quantidadeDigitos)
      organogramas.busca(criterio: "numero >= '{$item.numero}'".toString(), ordenacao: "numero asc", campos: "configuracao(id), descricao").each { itemOrganograma ->
        def inicioNumeroSecundario = itemOrganograma.numero.substring(0, quantidadeDigitos)
        if (inicioNumeroPrincipal == inicioNumeroSecundario && !litaIdOrganogramaRetorno.contains(itemOrganograma.id)) {
          litaIdOrganogramaRetorno << itemOrganograma.id
        }
      }
    } else {
      imprimir "Organograma de outros nivel: " + item.descricao
      litaIdOrganogramaRetorno << item.id
    }
  }
  return litaIdOrganogramaRetorno
}

// Gravar
Resultado.arquivo(arquivo)