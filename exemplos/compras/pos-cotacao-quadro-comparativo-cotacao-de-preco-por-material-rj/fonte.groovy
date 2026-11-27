/*Desenvolvido por José Vitor em 07/08/2019*/
/* Atualizado por Gabriel Teixeira em 04/02/2022 - DEV-108*/
/* Atualizado por Gabriel Teixeira em 28/06/2022 - DEV-344*/
/* Atualizado por Pedro Souza em 25/02/2025 ticket 48042 */
/* Atualizado por Pedro Souza em 02/04/2025 - Ticket 49476 */
/* Atualizado por Pedro Souza em 01/08/2025 - Ticket 53490 e 54430 */
/* Atualizado por Pedro Souza em 07/08/2025 - Ticket 55394 */
/* Atualizado por Pedro Souza em 30/10/2025 - Ticket 58806 */
/* Atualizado por Pedro Souza em 17/12/2025 - Ticket 60125 */
/* Atualizado por Pedro Correa em 02/06/2026 - Ticket 66310 - ao buscar uma cotação com muitos itens e participantes estava demorando muito a busca, então eu acelerei a busca fazendo os itens de cada participante serem buscados separadamente*/
/* Atualizado por Pedro Correa em 02/06/2026 - Ticket 66402 - mediaSaneadaTotal e precoMedianoTotal passaram a ser respectivamente (mediaSaneadaUnit * quantidade) e (precoMedianoUn * quantidade) */

/*Gera a definição da fonte de dados dinâmica*/
esquema = [
  numeroCotacao: Esquema.caracter,
  anoCotacao: Esquema.caracter,
  dataCotacao: Esquema.caracter,
  dataValidadeCotacao: Esquema.caracter,
  numeroItem: Esquema.numero,
  nomeFornecedor: Esquema.caracter,
  nomeMarca: Esquema.caracter,
  quantidadeItem: Esquema.numero,
  precoUnitario: Esquema.numero,
  precoMedianoUn: Esquema.numero,
  precoMedianoTotal: Esquema.numero,
  mediaSaneadaUnit: Esquema.numero,
  mediaSaneadaTotal: Esquema.numero,
  coeficienteUnit: Esquema.numero,
  precoTotal: Esquema.numero,
  situacao: Esquema.caracter,
  tipoPrecoCotacao: Esquema.caracter,
  nomeMaterial: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  grupoPrecoMedioUn: Esquema.numero,
  grupoPrecoMedioTotal: Esquema.numero,
  grupoMelhorPrecoUn: Esquema.numero,
  grupoMelhorPrecoTotal: Esquema.numero,
  totalPrecoMedio: Esquema.numero,
  percentual: Esquema.numero,
  listaAssinatura: Esquema.lista(Esquema.objeto([
    nomeSolicitante: Esquema.caracter,
    nomeCotacao: Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos;*/
pEntidadeId		= parametros.pEntidadeId.valor?:nulo;
pNrCotacao		= parametros.pNrCotacao.valor?:nulo;
pAnoCotacao		= parametros.pAnoCotacao.valor?:nulo;
pId				= parametros.pId.valor?:nulo;
opcaoImpressao  = parametros.opcaoImpressao.selecionado.valor
p_itensZerados  = parametros.p_itensZerados.selecionado.valor
pCasasDecimais  = parametros.p_casaDecimal.selecionado.valor

/*Organiza mapas e variáveis*/
listaAssinatura = [];
mapaCotacoes = [:];

mapaResumo = [:];
listaCotacoes = [];
totalPrecoMedio = 0;

/*Buscar dados de Assinaturas*/
fonteCotacoesXSolicitacoes = Dados.compras.v1.solicitacoes.cotacoes;
criterioCotacoesXSolicitacoes = "id.cotacao.parametroExercicio.exercicio > 1800";
/*Verifica se está sendo gerado pela tela*/
se(!pId){
  se(pEntidadeId) {
    criterioCotacoesXSolicitacoes += " and id.cotacao.entidade.id in ($pEntidadeId)";
  }
  /*Se não for pela tela busca o nome do solicitante de todas as solicitações encontradas*/
  se(pNrCotacao) {
    criterioCotacoesXSolicitacoes += " and id.cotacao.numero = $pNrCotacao";
  }
  se(pAnoCotacao) {
    criterioCotacoesXSolicitacoes += " and id.cotacao.parametroExercicio.exercicio = $pAnoCotacao";
  }
  camposCotacoesXSolicitacoes = "id(solicitacao(nomeSolicitante), cotacao(responsavel(pessoa(nome))))";
}senao{
  /*Se for pela tela busca o id da cotação para fazer nova pesquisa*/
  criterioCotacoesXSolicitacoes += " and id.solicitacao.id = $pId";
  camposCotacoesXSolicitacoes = "id.cotacao.id";
}

dadosCotacoesXSolicitacoes = fonteCotacoesXSolicitacoes.busca(criterio: criterioCotacoesXSolicitacoes,campos: camposCotacoesXSolicitacoes)

percorrer (dadosCotacoesXSolicitacoes) { itemCotacoesXSolicitacoes ->
  /*Adiciona na lista o nome do solicitante de cada solicitação encontrada para execução apartir do f4*/
  se(!pId){
    insere = true;
    nomeSolicitante = itemCotacoesXSolicitacoes.id.solicitacao.nomeSolicitante?:"";
    imprimir "nomeSolicitante --> " + nomeSolicitante
    nomeCotacao = itemCotacoesXSolicitacoes.id.cotacao.responsavel.pessoa.nome?:"";
    imprimir "nomeCotacao --> " + nomeCotacao
    percorrer(listaAssinatura){ itemAssinatura ->
      nomeLista = (""+itemAssinatura.nomeSolicitante).expressao(~/[\[\]]/).substituirPor("");
      se(nomeLista.capitaliza == nomeSolicitante.capitaliza){
        insere = false;
        parar()
      } 
    }
    se(insere == true){
      listaAssinatura << [nomeSolicitante: nomeSolicitante.capitaliza, nomeCotacao: nomeCotacao.capitaliza];
    } 
  }senao{
    /*Faz nova pesquisa apartir do id da cotação para encontrar todas as solicitações dessa cotação e posteriormente o nome de seu solicitante*/
    fonteSolicitacaoXCotacao = Dados.compras.v1.solicitacoes.cotacoes;
    criterioSolicitacaoXCotacao = "id.cotacao.id = $itemCotacoesXSolicitacoes.id.cotacao.id";
    camposSolicitacaoXCotacao = "id(solicitacao(nomeSolicitante), cotacao(responsavel(pessoa(nome))))";
    dadosSolicitacaoXCotacao = fonteSolicitacaoXCotacao.busca(criterio: criterioSolicitacaoXCotacao,campos: camposSolicitacaoXCotacao)
    
    percorrer (dadosSolicitacaoXCotacao) { itemSolicitacaoXCotacao ->
      insere = true;
      nomeSolicitante = itemSolicitacaoXCotacao.id.solicitacao.nomeSolicitante?:"";
      imprimir "nomeSolicitante --> " + nomeSolicitante
      nomeCotacao = itemSolicitacaoXCotacao.id.cotacao.responsavel.pessoa.nome?:"";
      imprimir "nomeCotacao --> " + nomeCotacao
      percorrer(listaAssinatura){ itemAssinatura ->
        nomeLista = (""+itemAssinatura.nomeSolicitante).expressao(~/[\[\]]/).substituirPor("");
        se(nomeLista.capitaliza == nomeSolicitante.capitaliza){
          insere = false;
          parar()
        }                
      }
      se(insere == true){
        listaAssinatura << [nomeSolicitante: nomeSolicitante.capitaliza, nomeCotacao: nomeCotacao.capitaliza];
      }
    }
  }
}

/*BUSCANDO PARTICIPANTES DAS COTAÇÕES E DEPOIS SEUS ITENS*/
fonteCP = Dados.compras.v1.cotacoes.participantes;
criterioCP = ""
se(!pId){
  /*Se não for pela tela busca os campos necessários para o relatório de todas as solicitações encontradas para os parâmetros informados*/
  criterioCP = "cotacao.parametroExercicio.exercicio > 1800";
  se(pEntidadeId) {
    criterioCP += " and entidade.id in ($pEntidadeId)";
  }
  se(pNrCotacao) {
    criterioCP += " and cotacao.numero = $pNrCotacao";
  }
  se(pAnoCotacao) {
    criterioCP += " and cotacao.parametroExercicio.exercicio = $pAnoCotacao";
  }
}senao{
  /*Se for pela tela busca o id da cotação para fazer nova pesquisa*/
  fonteSocCot = Dados.compras.v1.solicitacoes.cotacoes;
  dadosSocCot = fonteSocCot.busca(campos:"id.cotacao.id", criterio:"id.solicitacao.id = $pId").collect{it.id.cotacao.id}?:[0]

  criterioCP = "cotacao.id in (${dadosSocCot.join(',')})"
}

/*Percorrer dos dados retornados*/
dadosCP = fonteCP.busca(campos:"cotacao.id", criterio:criterioCP, ordenacao:"cotacao.id")

percorrer(dadosCP){ icp ->
  fonteCPI = Dados.compras.v1.cotacoes.participantes.itens;
  camposCPI = "id.cotacaoParticipante(cotacao(id, numero, dataCotacao, dataValidade, parametroExercicio.exercicio, tipoPreco), fornecedor.pessoa.nome)";
  camposCPI += ", id.cotacaoItem(numeroItem, quantidadeCotada, valorMedio, valorTotal, desvioPadrao, limiteInferior, limiteSuperior, especificacaoMaterial(descricao, unidadeMedida.simbolo))";
  camposCPI += ", situacao, marca.descricao, valorCotado, valorTotal";
  camposCPI += ", id.cotacaoItem.material.descricaoCompleta"
  criterioCPI = "id.cotacaoItem.cotacao.id = $icp.cotacao.id and id.cotacaoParticipante.id = $icp.id"
  ordenacaoCPI = "id.cotacaoItem.numeroItem asc, valorCotado";
  
  se(p_itensZerados == "NAO") {
    criterioCPI += " and valorTotal != 0";
  }

  //buscando os itens de cada participante
  dadosCPI = fonteCPI.busca(criterio:criterioCPI, campos:camposCPI, ordenacao: ordenacaoCPI)

  percorrer(dadosCPI){ icpi ->
    // DEFINE O VALOR DE nomeMaterial COM BASE NO QUE O USUÁRIO PASSOU NO PARÂMETRO DE OPÇÃO DE IMPRESSÃO
    nomeMaterial = ''
    se(opcaoImpressao == 'DESCRICAO'){
      nomeMaterial = icpi.id.cotacaoItem.material.descricaoCompleta?:""
    }senao{
      nomeMaterial = icpi.id.cotacaoItem.especificacaoMaterial.descricao?:""
    }

    numeroCotacao = icpi.id.cotacaoParticipante.cotacao.numero?:"";
    anoCotacao = icpi.id.cotacaoParticipante.cotacao.parametroExercicio.exercicio?:"";
    dataCotacao = icpi.id.cotacaoParticipante.cotacao.dataCotacao?:"";
    dataValidadeCotacao = icpi.id.cotacaoParticipante.cotacao.dataValidade?:"";
    numeroItem = icpi.id.cotacaoItem.numeroItem?:"";
    nomeFornecedor = icpi.id.cotacaoParticipante.fornecedor.pessoa.nome?:"";
    nomeMarca = icpi.marca.descricao?:"";
    quantidadeItem = icpi.id.cotacaoItem.quantidadeCotada?:0;
    precoUnitario = pCasasDecimais == "DUAS" ? arredondaHalfEven(icpi.valorCotado?:0, 2) : arredondaHalfEven(icpi.valorCotado?:0, 4)
    precoTotal = (pCasasDecimais == "DUAS" ? arredondaHalfEven(icpi.valorCotado?:0, 2) : arredondaHalfEven(icpi.valorCotado?:0, 4)) * (icpi.id.cotacaoItem.quantidadeCotada?:0)
    situacao = icpi.situacao?:"";
    tipoPrecoCotacao = icpi.id.cotacaoParticipante.cotacao.tipoPreco
    unidadeMedida = icpi.id.cotacaoItem.especificacaoMaterial.unidadeMedida.simbolo?:"";
    
    dataCotacaoFormatada = dataCotacao.formatar('dd/MM/yyyy');
    dataValidadeCotacaoFormatada = dataValidadeCotacao.formatar('dd/MM/yyyy');
    
    //Não vir itens zerados a pedido do cliente, ticket 33354
    se(p_itensZerados == "NAO"){
      se(precoTotal == 0){
        continuar() 
      }
    }
    
    /*Insere valores na fonte de dados dinâmica*/
    listaCotacoes << [
      numeroCotacao: numeroCotacao,
      anoCotacao: anoCotacao,
      dataCotacao: dataCotacaoFormatada,
      dataValidadeCotacao: dataValidadeCotacaoFormatada,
      numeroItem: numeroItem,
      nomeFornecedor: icpi.id.cotacaoParticipante.fornecedor.pessoa.nome?:"",
      nomeMarca: nomeMarca,
      quantidadeItem: quantidadeItem,
      precoUnitario: precoUnitario,
      precoTotal: precoTotal,
      situacao: situacao,
      tipoPrecoCotacao: tipoPrecoCotacao,
      nomeMaterial: nomeMaterial,
      unidadeMedida: unidadeMedida,
      listaAssinatura: listaAssinatura     
    ];
    //imprimir listaCotacoes
    se(precoTotal!=0){
      se(!mapaResumo[[item:numeroItem]]){
        mapaResumo[[item:numeroItem]] = [
          precoUnitario: precoUnitario,
          precoTotal: precoTotal,
          qtdCotados: 1,
          melhorPrecoUnitario: precoUnitario,
          melhorPrecoTotal: precoTotal,
        ];
      }senao{
        mapaResumo[[item:numeroItem]].precoUnitario += precoUnitario;
        mapaResumo[[item:numeroItem]].precoTotal += precoTotal;
        mapaResumo[[item:numeroItem]].qtdCotados += 1;
        
        if(situacao == "VENCEU"){
          mapaResumo[[item:numeroItem]] << [melhorPrecoUnitario: precoUnitario]
          mapaResumo[[item:numeroItem]] << [melhorPrecoTotal: precoTotal]
        }
      }
    }
  }
}

mediano = []
mapaMediano = listaCotacoes.groupBy{it.numeroItem}

percorrer(listaCotacoes){ cot->
  // Calcular o percentual da variação do preço cotado em relação ao preço médio.
  numeroItem = cot.numeroItem
  
  //Lógica do preço mediano unitário
  precoMedianoUn = mapaMediano[cot.numeroItem].collect{it.precoUnitario}
  //Lógica do preço mediano total
  precoMedianoTotal = mapaMediano[cot.numeroItem].collect{it.precoTotal}
  
  // Primeiro, remove os elementos que são exatamente 0
  listaSemZerosUn = precoMedianoUn.findAll { it != 0 }
  //listaSemZerosTotal = precoMedianoTotal.findAll { it != 0 }
  
  se(listaSemZerosUn.size() == 0){
    continuar()
  }senao{
    sortedNumbersUn = listaSemZerosUn.sort()
    sizeUn = sortedNumbersUn.size()
    int middleIndexUn = (sizeUn - 1) / 2
    
    se(sizeUn % 2 == 0){
      precoMedianoUn = (sortedNumbersUn[middleIndexUn] + sortedNumbersUn[middleIndexUn + 1]) / 2.0
    }senao{
      precoMedianoUn = sortedNumbersUn[middleIndexUn]
    }
  }
  
  /*se(listaSemZerosTotal.size() == 0){
    continuar()
  }senao{
    sortedNumbersTotal = listaSemZerosTotal.sort()
    sizeTotal = sortedNumbersTotal.size()
    int middleIndexTotal = (sizeTotal - 1) / 2
    
    se(sizeTotal % 2 == 0){
      precoMedianoTotal = (sortedNumbersTotal[middleIndexTotal] + sortedNumbersTotal[middleIndexTotal + 1]) / 2.0
    }senao{
      precoMedianoTotal = sortedNumbersTotal[middleIndexTotal]
    }
  }*/
  
  //Média Saneada preço unitário
  mediaSaneadaUnit = 0
  
  precoUnitSaneadaOrd = listaSemZerosUn.sort()
  def dadosUnit = precoUnitSaneadaOrd
  se(dadosUnit.size() > 1){
    mediaSaneadaUnit = calcularMediaSaneada(dadosUnit)
  }senao{
    mediaSaneadaUnit = listaSemZerosUn[0]
  }
  
  //Média Saneada preço total
  /*mediaSaneadaTotal = 0
  
  imprimir "a: ${listaSemZerosTotal}"
  
  precoTotalSaneadaOrd = listaSemZerosTotal.sort()
  def dadosTotal = precoTotalSaneadaOrd
  se(dadosTotal.size() > 1){
    mediaSaneadaTotal = calcularMediaSaneada(dadosTotal)
  }senao{
    mediaSaneadaTotal = listaSemZerosTotal[0]
  }*/
  
    //Coeficiente de variação preço unitário
  coeficienteUnit = 0
  
  precoUnitCoeficienteOrd = listaSemZerosUn.sort()
  def dadosCoeficienteUnit = precoUnitCoeficienteOrd
  se(dadosCoeficienteUnit.size() > 1){
    //coeficienteUnit = arredondaHalfEven(calcularCoeficiente(dadosCoeficienteUnit), 2)
    coeficienteUnit = pCasasDecimais == "DUAS" ? arredondaHalfEven(calcularCoeficiente(dadosCoeficienteUnit), 2) : arredondaHalfEven(calcularCoeficiente(dadosCoeficienteUnit), 4)
  }senao{
    coeficienteUnit = listaSemZerosUn[0]
  }
  
  //Coeficiente de variação preço total
  /*coeficienteTotal = 0
  
  precoTotalCoeficienteOrd = listaSemZerosTotal.sort()
  def dadosCoeficienteTotal = precoTotalCoeficienteOrd
  se(dadosCoeficienteTotal.size() > 1){
    //coeficienteTotal = arredondaHalfEven(calcularCoeficiente(dadosCoeficienteTotal), 2)
    coeficienteTotal = pCasasDecimais == "DUAS" ? arredondaHalfEven(calcularCoeficiente(dadosCoeficienteTotal), 2) : arredondaHalfEven(calcularCoeficiente(dadosCoeficienteTotal), 4)
  }senao{
    coeficienteTotal = listaSemZerosTotal[0]
  }*/
  
  /*
    imprimir "--------------------------"
    imprimir "O preço mediano unitário é: ${precoMedianoUn}"
    imprimir "O preço mediano total é: ${precoMedianoTotal}"
    imprimir "A média saneada unitária é: ${mediaSaneadaUnit}"
    imprimir "A média saneada total é: ${mediaSaneadaTotal}"
    imprimir "O coeficiente de variação unitário é: ${coeficienteUnit}"
    //imprimir "O coeficiente de variação total é: ${coeficienteTotal}"
    imprimir "--------------------------"
  */
  
  precoUnitario = cot.precoUnitario;
  grupoPrecoMedioUn = arredondaHalfEven(mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados:0,2);
  
  precoUnitario = precoUnitario?:1
  
  percentual = arredondaHalfEven(((grupoPrecoMedioUn - precoUnitario) / precoUnitario) * 100, 2);  // Ou percentual = ((grupoPrecoMedioUn / precoUnitario) -1) * 100 ;
  
  registro = [
    numeroCotacao: cot.numeroCotacao,
    anoCotacao: cot.anoCotacao,
    dataCotacao: cot.dataCotacao,
    dataValidadeCotacao: cot.dataValidadeCotacao,
    numeroItem: cot.numeroItem,
    nomeFornecedor: cot.nomeFornecedor,
    nomeMarca: cot.nomeMarca,
    quantidadeItem: cot.quantidadeItem,
    precoUnitario: cot.precoUnitario,
    precoTotal: cot.precoTotal,
    precoMedianoUn: arredondaHalfEven(precoMedianoUn?:0, (pCasasDecimais == "DUAS" ? 2 : 4)),
    precoMedianoTotal: arredondaHalfEven(precoMedianoUn?:0, (pCasasDecimais == "DUAS" ? 2 : 4)) * cot.quantidadeItem,
    mediaSaneadaUnit: arredondaHalfEven(mediaSaneadaUnit?:0, (pCasasDecimais == "DUAS" ? 2 : 4)),
    mediaSaneadaTotal: arredondaHalfEven(mediaSaneadaUnit?:0, (pCasasDecimais == "DUAS" ? 2 : 4)) * cot.quantidadeItem,//mediaSaneadaTotal,
    coeficienteUnit: coeficienteUnit,
    //coeficienteTotal: coeficienteTotal,
    situacao: mapaResumo[[item:cot.numeroItem]]?cot.situacao:'NÃO COTOU',
    tipoPrecoCotacao: cot.tipoPrecoCotacao,
    nomeMaterial: cot.nomeMaterial,
    unidadeMedida: cot.unidadeMedida,
    //grupoPrecoMedioUn: mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados:0,
    //grupoPrecoMedioUn: pCasasDecimais == "DUAS" ? new java.math.BigDecimal(mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados:0,2) : new java.math.BigDecimal(mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados:0,4),
    grupoPrecoMedioUn: arredondaHalfEven(
        mapaResumo[[item: cot.numeroItem]]
            ? mapaResumo[[item: cot.numeroItem]].precoUnitario / mapaResumo[[item: cot.numeroItem]].qtdCotados
            : 0,
        pCasasDecimais == "DUAS" ? 2 : 4
    ),
    //grupoPrecoMedioTotal: mapaResumo[[item:cot.numeroItem]]?(mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados)*cot.quantidadeItem:0,
    //grupoPrecoMedioTotal: pCasasDecimais == "DUAS" ? arredondaHalfEven(mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados:0,2)*cot.quantidadeItem : arredondaHalfEven(mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados:0,4)*cot.quantidadeItem,
    grupoPrecoMedioTotal:
    arredondaHalfEven(
        mapaResumo[[item: cot.numeroItem]]
            ? mapaResumo[[item: cot.numeroItem]].precoUnitario / mapaResumo[[item: cot.numeroItem]].qtdCotados
            : 0,
        pCasasDecimais == "DUAS" ? 2 : 4
    ) * cot.quantidadeItem,
    grupoMelhorPrecoUn: mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].melhorPrecoUnitario:0.00,
    grupoMelhorPrecoTotal: mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].melhorPrecoTotal:0.00,
    totalPrecoMedio: totalPrecoMedio,
    percentual: percentual, 
    listaAssinatura: cot.listaAssinatura
  ]
  
  //imprimir registro
  
  //imprimir registro
  
  fonte.inserirLinha(registro);
}

// MEDIA SANEADA
def calcularMediaSaneada(valores) {
  // Calculando a média dos valores
  def media = valores.sum() / valores.size()
  
  // Cálculo do desvio padrão amostral (dividido por n-1)
  def desvioPadrao = Math.sqrt(valores.collect { Math.pow(it - media, 2) }.sum() / (valores.size() - 1))
  
  // Definindo o fator k (número de desvios padrão a ser considerado)
  def k = 1.00001
  
  // Calculando os limites inferior e superior dinamicamente
  def limiteInferior = media - k * desvioPadrao
  def limiteSuperior = media + k * desvioPadrao
  
  // Filtrando os valores dentro dos limites dinâmicos
  def valoresSaneados = valores.findAll { it >= limiteInferior && it <= limiteSuperior }
  
  // Verificando se há valores após o saneamento
  if (valoresSaneados.isEmpty()) {
    return null  // Ou outro valor padrão se não houver valores válidos
  }
  
  // Calculando a média dos valores saneados
  return valoresSaneados.sum() / valoresSaneados.size()
}

// COEFICIENTE DE VARIAÇÃO
def calcularCoeficiente(valores) {
  // Calculando a média dos valores
  def media = valores.sum() / valores.size()
  
  // Cálculo do desvio padrão amostral (dividido por n-1)
  def desvioPadrao = Math.sqrt(valores.collect { Math.pow(it - media, 2) }.sum() / (valores.size() - 1))
  
  // Dividindo o desvio padrão pela média
  def coeficiente = desvioPadrao / media
  
  // Multiplicando por 100 para transformar em porcentagem
  def resultado = coeficiente * 100

}

def arredondaHalfEven(valor, casas) {
    if (valor == null) return 0

    def fator = Math.pow(10, casas)
    def v = valor * fator

    def inteiro = Math.floor(v)
    def frac = v - inteiro

    if (frac > 0.5) {
        return (inteiro + 1) / fator
    }

    if (frac < 0.5) {
        return inteiro / fator
    }

    // empate exato (x.5) → verifica paridade
    return (inteiro % 2 == 0 ? inteiro : inteiro + 1) / fator
}

retornar fonte;