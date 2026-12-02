// Ticket 56795 : Correção dos valores das parcelas, também ajustado o cálculo das custas (comentário 9) 


//suspender 'Em manutenção - Ticket 56795'

enumerador = importar "enumerador";
valores = importar "valores";
acrescimos = importar "acrescimos";
enderecoUtils = importar "endereco_utils"

mostrarUnicaVencida = parametros.mostrarUnicaVencida?.valor == 'SIM';

FONTE_TRIBUTOS = Dados.tributos.v2;
FonteProcuradoria = Dados.procuradoria.v2;

parametroTipo = parametros.tipo?.valor ?: "";
BUSCA_DEBITOS = parametroTipo.posicao("DEBITOS", 0) > -1;
BUSCA_DIVIDAS = parametroTipo.posicao("DIVIDAS", 0) > -1;
BUSCA_PARCELAMENTOS = parametroTipo.posicao("PARCELAMENTOS", 0) > -1;

se (!BUSCA_DEBITOS && !BUSCA_DIVIDAS && !BUSCA_PARCELAMENTOS) {
  BUSCA_DEBITOS = true;
  BUSCA_DIVIDAS = true;
  BUSCA_PARCELAMENTOS = true;
}

calculaNaoVencida = false;
configAcrescimos = FONTE_TRIBUTOS.configuracoes.acrescimos.busca(primeiro: true);
se (enumerador.converter(configAcrescimos?.executarFormulaAcrescimos)?.valor == 'SIM') {
  calculaNaoVencida = true;
}


// Cálculo das Custas
FONTE_TRIBUTOS = Dados.tributos.v2;



atoEscrivao = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36569", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;
caarj = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36570", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;
atpExtra = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36571", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;           
acre20 = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36572", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;
fundperj = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36574", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;
funarpen = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 37418", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;
funperj = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36575", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;
distri2 = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36576 ", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;
funpgt = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 55058 ", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;
funpga = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 55038 ", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;
fundac = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 55018 ", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;
atpost = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 55218 ", ordenacao: "dtMovimentacao desc" , primeiro: true ).vlMovimentacao?:0.00;

fonteRegistros = Dados.tributos.v2.tabelaAuxiliar.registros;
isentoBalanco = fonteRegistros.busca(parametros:["codigoTabelaAuxiliar":4]).collect{c-> c.campo7}
//imprimir isentoBalanco

arq = Arquivo.novo('teste.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);
def formatarValor = { valor ->
  valorFmt = ' ' + (valor + 0.00)
  valorFmt = Caracteres.substituir(valorFmt,'.',',')	
  
  retornar valorFmt
}

vlrHonorarios = 0.00
vlrCustas  = 0.00
vlr_judiciaria = 0.00
vltTaxaJudic = 0.00
totalCustas = 0.00
totalInterno = 0.00
totalHonorario = 0.00
totalJudic = 0.00
totalTribAju = 0.00
totalCorAju = 0.00
totalDescbAju = 0.00
totalJurosbAju = 0.00
totalMultabAju = 0.00
qtdeDiv = 0

listaProcessos = []

/*
arq.escrever('Processo')
arq.escrever('valor Tributo')
arq.escrever('Correção')
arq.escrever('Desconto')
arq.escrever('Juros')
arq.escrever('Multa')
arq.escrever('Total')
arq.escrever('Honorários')
arq.escrever('Custas')
arq.escrever('Judic')
arq.novaLinha() 
*/

def calcCustas = {div ->
  
  vlrHonorarios = 0.00
  vlrCustas  = 0.00
  vltTaxaJudic = 0.00
  valorTributo =  0.00
  valorDesconto = 0.00
  valorCorrecao = 0.00
  valorJuros = 	0.00
  valorMulta =  	0.00
  vlrTotal = 0.00
  totalJudic = 0.00
  vlr_judiciaria = 0.00
  
  
  dividaProc = Dados.procuradoria.v2.dividas.buscar(criterio: "idUnico = $div",primeiro:true).id?:nulo;
  imprimir 'div proc '+dividaProc
  listaExecDiv = Dados.procuradoria.v2.execucoesFiscaisDividas.buscar(criterio: "idDivida = $dividaProc").collect{it.idExecucaoFiscal}.join(",")
  imprimir 'exec div '+listaExecDiv
  idExec = Dados.procuradoria.v2.execucoesFiscais.buscar(criterio: "id in ($listaExecDiv) and situacao not in ('CANCELADO')",primeiro: true)
  imprimir 'id '+idExec.id
  listaDivProc = Dados.procuradoria.v2.execucoesFiscaisDividas.buscar(criterio: "idExecucaoFiscal = $idExec.id").collect{it.idDivida}.join(",")
  imprimir 'listaDivProc '+listaDivProc
  listaCodigo = Dados.procuradoria.v2.dividas.buscar(criterio: "id in ($listaDivProc)").collect{it.idUnico}.join(",")
  imprimir 'listaCodigo '+listaCodigo
  listaIds =  Dados.tributos.v2.dividas.busca(criterio: "codigoLong in ($listaCodigo) and situacao = 'ABERTO'").collect{it.id}.join(",") 
  imprimir listaIds
  
  peticao = idExec.idPeticao
  anoPeticao = idExec.anoPeticao
  codExec = idExec.codigoExecucao
  i_exec = idExec.id
  processo = idExec.processo
  inscricao = Dados.tributos.v2.dividas.busca(criterio: "codigo = '$div'",primeiro: true).numeroInscricao
  
  imprimir 'lista Processo '+listaProcessos
  
  se(!(idExec.id in listaProcessos)){
    
    listaProcessos << idExec.id
    //arq.escrever('Inscricao '+ inscricao  +' Petição '+peticao +'/'+anoPeticao + ' Processo '+processo.toString())
    
    fonteAcres = Dados.tributos.v2.acrescimos.dividas;
    dadosAcres = fonteAcres.calcula(parametros:["dividas": listaIds])
    
    valorTributo =  dadosAcres.sum{it.valor?:0}?:0  
    //arq.escrever(formatarValor(valorTributo).subTexto(0, 12))
    
    valorCorrecao = dadosAcres.sum{it.correcao?:0 - it.valorAnistiaCorrecao?:0}?:0.00  
    //arq.escrever(formatarValor(valorCorrecao).subTexto(0, 12))
    
    valorDesconto = dadosAcres.sum{it.valorAnistiaTributo?:0.00 + it.valorRemissao?:0}?:0.00  
    //arq.escrever(formatarValor(valorDesconto).subTexto(0, 12))
    
    valorJuros = 	dadosAcres.sum{it.juro?:0 - it.valorAnistiaJuro?:0}?:0.00
    //arq.escrever(formatarValor(valorJuros).subTexto(0, 12))
    
    valorMulta =  	dadosAcres.sum{it.multa?:0  - it.valorAnistiaMulta?:0}?:0.00
    //arq.escrever(formatarValor(valorMulta).subTexto(0, 12))
    
    vlrTotal = (valorTributo + valorCorrecao + valorJuros + valorMulta) - valorDesconto
    //arq.escrever(formatarValor(vlrTotal).subTexto(0, 12))
    
    
    totalTribAju += valorTributo
    totalCorAju += valorCorrecao
    totalDescbAju += valorDesconto
    totalJurosbAju += valorJuros
    totalMultabAju += valorMulta
    
    vlrHonorarios = (vlrTotal * 0.1)
    //arq.escrever(formatarValor(vlrHonorarios).subTexto(0, 12))
    totalHonorario += vlrHonorarios
    
    
    vlrCustas = atoEscrivao + caarj + atpExtra + acre20 + fundperj + funarpen + funperj + distri2 + funpgt + funpga + fundac + atpost
    //arq.escrever(formatarValor(vlrCustas).subTexto(0, 12))
    totalCustas += vlrCustas
    
    
    listaDivJ = listaIds.minus(isentoBalanco)
    imprimir 'lis '+listaDivJ
    calcTxJ = fonteAcres.calcula(parametros:["dividas": listaDivJ])
    
    valorTributoTJ =  calcTxJ.sum{it.valor?:0.00}?:0.00 
    valorCorrecaoTJ = calcTxJ.sum{it.correcao?:0.00 - it.valorAnistiaCorrecao?:0.00}?:0.00  
    valorDescontoTJ = calcTxJ.sum{it.valorAnistiaTributo?:0.00 + it.valorRemissao?:0}?:0.00  
    valorJurosTJ = 	calcTxJ.sum{it.juro?:0.00 - it.valorAnistiaJuro?:0.00}?:0.00
    valorMultaTJ =  	calcTxJ.sum{it.multa?:0.00  - it.valorAnistiaMulta?:0}?:0.00
    vlrTotalTJ = (valorTributoTJ + valorCorrecaoTJ + valorJurosTJ + valorMultaTJ) - valorDescontoTJ
    //arq.escrever(formatarValor(vlrTotalTJ).subTexto(0, 12))
    
    imprimir 'vlrTotalTJ '+vlrTotalTJ
    
    vltTaxaJudic = 0.00
    vltTaxaJudic = vlrTotalTJ * 0.04
    
    Datahoje = Datas.hoje();
    primeiroDiaDoAno = Datas.data(Datahoje.ano,1 ,1 );
    dataSelecao = Datas.formatar(primeiroDiaDoAno, "yyyy-MM-dd");
    taxaJudicMin = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36573 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    valorJudMin = taxaJudicMin.vlMovimentacao?:0.00;
    imprimir 'Jud MIn '+valorJudMin
    
    ultimoDiaDoAno = Datas.data(Datahoje.ano,12 ,31 );
    dataSelecao = Datas.formatar(ultimoDiaDoAno, "yyyy-MM-dd");
    taxaJudicMax = FONTE_TRIBUTOS.indexadores.movimentacoes.busca(criterio: "indexador.id = 36573 and dtMovimentacao = '$dataSelecao'", primeiro: true );
    valorJudMax = taxaJudicMax.vlMovimentacao?:0.00;
    imprimir 'Jud Max '+valorJudMax
    
    
    se( vltTaxaJudic > valorJudMax){
      vlr_judiciaria =  Numeros.minimo(vltTaxaJudic, valorJudMax)
      imprimir 'Taxa Judiciária maior'+vlr_judiciaria	
    }senao{  
      vlr_judiciaria =  Numeros.maximo(vltTaxaJudic, valorJudMin)
      imprimir 'Taxa Judiciária menor'+vlr_judiciaria	
    }
    
    //vltTaxaJudic = (vltTaxaJudic > valorJudMax ? valorJudMax : (vltTaxaJudic < valorJudMin ? valorJudMin : vltTaxaJudic))
    
    imprimir 'Taxa Judiciária '+vlr_judiciaria
    //arq.escrever(formatarValor(vlr_judiciaria).subTexto(0, 12))	
    totalJudic +=vltTaxaJudic 
    
    
    imprimir ' -------- '
    //arq.novaLinha() 
  }
  return ''  
}  

// << << <<
listaExec = []
contadorCustas = 0
// << << <<

// Definição da fonte
esquema = [
  historicoDonos: Esquema.lista(Esquema.objeto([
    dataTransferencia: Esquema.caracter,
    donoAnterior: Esquema.caracter,
    donoAtual: Esquema.caracter
  ])),
  codigoSolidario: Esquema.inteiro,
  nomeSolidario: Esquema.caracter,
  cpfCnpjSolidario: Esquema.caracter, 
  codigoContribuinte: Esquema.inteiro,
  nome: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  endereco: Esquema.caracter,
  ano: Esquema.inteiro,
  nroParcela: Esquema.inteiro,
  tipoReferente: Esquema.caracter,
  codigoReferente: Esquema.caracter,
  inscricaoImobiliaria: Esquema.caracter,
  nomeReceita: Esquema.caracter,
  unica: Esquema.caracter,
  dataVencimento: Esquema.data,
  vcto2via: Esquema.data,
  situacao: Esquema.caracter,
  tipoParcela: Esquema.caracter,
  valorParcela: Esquema.numero,
  valorCorrecao: Esquema.numero,
  valorJuro: Esquema.numero,
  valorMulta: Esquema.numero,
  valorTotal: Esquema.numero,
  valorAPagar: Esquema.numero,
  valorCustas:Esquema.numero,
  valorHonorario:Esquema.numero,
  valorJudiciario:Esquema.numero,
  protestada: Esquema.caracter,
  geradaPorDiferenca: Esquema.caracter,
  dtPagamento: Esquema.data,
  valorPago: Esquema.numero,
  valorDiferenca: Esquema.numero,
  
];
fonte = Dados.dinamico.v2.novo(esquema);
parametroSituacao = nulo;

se (parametros.situacao?.valor) {
  parametroSituacao = parametros.situacao?.valor.split(',').collect { item -> "'$item'" }.join(',');
}

parametroAnos = nulo;
se (parametros.ano?.valor) {
  queryAnos = [];
  intervalos = (parametros.ano?.valor + '').split(',');
  intervalos.each { intervalo ->
    periodos = intervalo.split('-');
    anoInicial = periodos[0];
    anoFinal = nulo;
    if (periodos.length > 1) {
      anoFinal = periodos[1];
    }
    if (anoInicial && anoFinal) {
      queryAnos << "({ano} >= $anoInicial and {ano} <= $anoFinal)";
    } else if (anoInicial) {
      queryAnos << "{ano} = $anoInicial";
    }
  }
  parametroAnos = "(" + queryAnos.join(' or ') + ")";
}

criterioReferenteDebito = "";
criterioReferenteDivida = "";
criterioReferenteParcelamento = "";
se (parametros.codigoReferente?.valor) {
  se (parametros.tipoReferente?.selecionado?.valor == 'IMOVEL') {
    
    ref = FONTE_TRIBUTOS.imoveis.busca(criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true);
    se (ref.id) {
      criterioReferenteDebito = "idImovel = " + ref.id;
      criterioReferenteDivida = "idImovel = " + ref.id;
      criterioReferenteParcelamento = "idImovel = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'ECONOMICO') {
    ref = FONTE_TRIBUTOS.economicos.busca(criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true);
    se (ref.id) {
      criterioReferenteDebito = "idEconomico = " + ref.id;
      criterioReferenteDivida = "idEconomico = " + ref.id;
      criterioReferenteParcelamento = "idEconomico = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'NOTA_AVULSA') {
    ref = FONTE_TRIBUTOS.notasAvulsas.busca(criterio: "codigo = '" + parametros.codigoReferente.valor + "'", primeiro: true);
    se (ref.id) {
      criterioReferenteDebito = "idNotaAvulsa = " + ref.id;
      criterioReferenteDivida = "idNotaAvulsa = " + ref.id;
      criterioReferenteParcelamento = "idNotaAvulsa = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'CONTRIBUICAO_MELHORIA') {
    ref = FONTE_TRIBUTOS.contribuicoesMelhorias.busca(criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true);
    se (ref.id) {
      criterioReferenteDebito = "idContribuicao = " + ref.id;
      criterioReferenteDivida = "idContribuicaoMelhoria = " + ref.id;
      criterioReferenteParcelamento = "idContribuicaoMelhoria = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'TRANSFERENCIA_IMOVEIS') {
    ref = FONTE_TRIBUTOS.transferenciasImoveis.busca(criterio: "codigoPorAno = '" + parametros.codigoReferente.valor + "'", primeiro: true);
    se (ref.id) {
      criterioReferenteDebito = "idTransferenciaImoveis = " + ref.id;
      criterioReferenteDivida = "idTransferenciaImoveis = " + ref.id;
      criterioReferenteParcelamento = "idTransferenciaImoveis = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'RECEITA_DIVERSA') {
    ref = FONTE_TRIBUTOS.receitasDiversas.busca(criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true);
    se (ref.id) {
      criterioReferenteDebito = "idReceitaDiversa = " + ref.id;
      criterioReferenteDivida = "idReceitaDiversa = " + ref.id;
      criterioReferenteParcelamento = "idReceitaDiversa = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor && criterioReferenteDebito.vazio()) {
    suspender "Não foi encontrado referente com o código informado."
  }
}

// Início relatório
lancamentos = [];
acrescimo = [];
pagamento = [];
valor = [];

dadosImoveis = Dados.tributos.v2.imoveis.busca(criterio: "codigo = " + parametros.codigoReferente.valor)

percorrer(dadosImoveis) { itemImovel ->
  
  historicoDonos = []
  fonteHistorico = Dados.tributos.v2.imoveis.historico.busca(parametros:["idImovel":itemImovel.id]).findAll{it.descricao == 'Proprietário principal'}
  percorrer (fonteHistorico) { i ->
    historicoDonos << [
      dataTransferencia: i.dhAlteracao.formatar("dd/MM/yyyy"),
      donoAnterior: i.anterior,
      donoAtual: i.atual
    ]
  } 
  verificaDebitosAbertos = 0;
  verificaDividasAbertas = 0;
  verificaParcelamentosAbertos = 0;
  retornoEndereco = FONTE_TRIBUTOS.contribuinte.enderecos.busca(parametros: [ idContribuinte: itemImovel.responsavel.id ], primeiro: true);
  enderecoDoContribuinte = enderecoUtils.contribuinteEndereco2(retornoEndereco, itemImovel.responsavel.id)
  enderecoImovel = "Rua " + itemImovel.logradouro.nome + ", " + itemImovel.numero + " - CEP: " + itemImovel.cep + " - " + itemImovel.bairro.nome + " - " + itemImovel.distrito.nome
  
  imprimir "enderecoImovel -- $enderecoImovel"
  
  // Buscas iniciais
  referentes = [
    IMOVEIS: [:],
    ECONOMICOS: [:],
    RECEITAS_DIVERSAS: [:],
    NOTA_FISCAL_AVULSA: [:]
  ];
  idsEconomicos = [];
  idsImoveis = [];
  idsReceitasDiversas = [];
  idsNotasAvulsas = [];
  
  respostaReceitasDebitos = [];
  filtroPagamentosDetalhados = [];
  pagamentosDebitos = [];
  pagamentosDividas = [];
  pagamentosParcelamentos = [];
  
  se (BUSCA_DEBITOS) {
    pagamentosDebitos = Dados.tributos.v2.pagamentos.detalhes.busca(criterio: "debito.idImovel = " + itemImovel.id)
    
    criteriosDebito = ["debito.idImovel in ($itemImovel.id)"];
    se (parametroSituacao) {
      criteriosDebito << "debito.situacao in ($parametroSituacao)";
    }
    se (parametros.credito?.valor) {
      criteriosDebito << "debito.idCredito in ($parametros.credito.valor)";
    }
    se (parametroAnos) {
      criteriosDebito << Caracteres.substituir(parametroAnos, "{ano}", "debito.ano");
    }
    se (!criterioReferenteDebito.vazio()) {
      criteriosDebito << "debito." + criterioReferenteDebito;
    }
    
    respostaReceitasDebitos = FONTE_TRIBUTOS.debitos.receitas.busca(criterio: criteriosDebito.join(' and '), ordenacao: "debito.ano, debito.dtVencimento, debito.nroParcela asc").collect { receitaDebito -> receitaDebito };
      
      respostaReceitasDebitos.each { receitaDebito ->
        idsEconomicos << receitaDebito.debito.idEconomico;
        idsImoveis << receitaDebito.debito.idImovel;
        idsReceitasDiversas << receitaDebito.debito.idReceitaDiversa;
        idsNotasAvulsas << receitaDebito.debito.idNotaAvulsa;
      }
  }
  
  respostaReceitasDividas = [];
  se (BUSCA_DIVIDAS) {
    
    pagamentosDividas = Dados.tributos.v2.pagamentos.detalhes.busca(criterio: "idImovel = " + itemImovel.id).findAll{ it.divida };
      criteriosDivida = ["divida.idImovel in ($itemImovel.id)"];
    se (parametroSituacao) {
      criteriosDivida << "divida.situacao in ($parametroSituacao)";
    }
    se (parametros.credito?.valor) {
      criteriosDivida << "divida.creditoTributario.id in ($parametros.credito.valor)";
    }
    se (parametroAnos) {
      criteriosDivida << Caracteres.substituir(parametroAnos, "{ano}", "ano");
    }
    se (!criterioReferenteDivida.vazio()) {
      criteriosDivida << "divida." + criterioReferenteDivida;
    }
    
    respostaReceitasDividas = FONTE_TRIBUTOS.dividas.receitas.busca(criterio: criteriosDivida.join(' and '), ordenacao: "ano asc").collect { receitaDivida -> receitaDivida };
      
      respostaReceitasDividas.each { receitaDivida ->
        idsEconomicos << receitaDivida.divida.idEconomico;
        idsImoveis << receitaDivida.divida.idImovel;
        idsReceitasDiversas << receitaDivida.divida.idReceitaDiversa;
        idsNotasAvulsas << receitaDivida.divida.idNotaAvulsa;
      }
  }
  
  respostaParcelamentos = [];
  composicoes = [];
  se (BUSCA_PARCELAMENTOS) {
    
    pagamentosParcelamentos = Dados.tributos.v2.pagamentos.detalhes.busca(criterio: "idImovel = " + itemImovel.id).findAll{ it.pagamento.parcela };
      criteriosParcelamento = ["parcelamento.idImovel in ($itemImovel.id)"];
    se (parametroSituacao) {
      criteriosParcelamento << "situacao in ($parametroSituacao)";
    }
    se (parametros.credito?.valor) {
      criteriosParcelamento << "parcelamento.creditoTributario.id in ($parametros.credito.valor)";
    }
    se (parametroAnos) {
      wSituacao = [
        Caracteres.substituir(parametroAnos, "{ano}", "parcelamento.anoParcelamento"),
        Caracteres.substituir(parametroAnos, "{ano}", "parcelamento.anoLancamento")].join(' or ');
      criteriosParcelamento << "($wSituacao)";
    }
    se (!criterioReferenteParcelamento.vazio()) {
      criteriosParcelamento << "parcelamento." + criterioReferenteParcelamento;
    }
    
    respostaParcelamentos = FONTE_TRIBUTOS.parcelamentos.parcelas.busca(criterio: criteriosParcelamento.join(' and '), ordenacao: "parcelamento.anoParcelamento, nroParcela, dtVencimento asc").collect { parcelamento -> parcelamento };
      
      filtroComposicao = respostaParcelamentos.groupBy { parc -> parc.parcelamento.id }.collect { idParcelamento, itens -> idParcelamento }.join(',');
    se (filtroComposicao != nulo && !filtroComposicao.vazio) {
      composicoes = FONTE_TRIBUTOS.parcelamentos.composicoes.agrupadas.busca(criterio: "parcelamento.id in ($filtroComposicao)").collect { it };
        }
  }
  
  se (BUSCA_DEBITOS || BUSCA_DIVIDAS) {
    filtroImoveis = idsImoveis.unique().join(',');
    se (!Caracteres.vazio(filtroImoveis)) {
      FONTE_TRIBUTOS.imoveis.busca(criterio: "id in ($filtroImoveis)").collect { imo -> imo }.each { imovel ->
        referentes["IMOVEIS"]['' + imovel.codigo] = [
          endereco: imovel.enderecoFormatado,
          informacoes: imovel.inscricaoImobiliariaFormatada
        ]
      }
    }
    
    relEcoId = [:];
    filtroEconomicos = idsEconomicos.unique().join(',');
    se (!Caracteres.vazio(filtroEconomicos)) {
      atividades = FONTE_TRIBUTOS.economicos.atividades.busca(criterio: "idEconomico in ($filtroEconomicos)").collect { atv -> atv };
        FONTE_TRIBUTOS.economicos.busca(criterio: "id in ($filtroEconomicos)").collect { eco -> eco }.each { economico ->
          informacoes = atividades.findAll { t -> t.idEconomico == economico.id }.collect { t -> t.atividade.descricao }.join(', ');
          referentes["ECONOMICOS"]['' + economico.codigo] = [
            endereco: economico.enderecoFormatado,
            informacoes: informacoes
          ];
        }
    }
    
    filtroReceitasDiversas = idsReceitasDiversas.unique().join(',');
    se (!Caracteres.vazio(filtroReceitasDiversas)) {
      FONTE_TRIBUTOS.receitasDiversas.busca(criterio: "id in ($filtroReceitasDiversas)").collect { imo -> imo }.each { rec ->
        referentes["RECEITAS_DIVERSAS"]['' + rec.codigo] = [
          endereco: rec.tipoServico?.descricao,
          informacoes: rec?.comentarioServico
        ]
      }
    }
    
    filtroNotasAvulsas = idsNotasAvulsas.unique().join(',');
    se (!Caracteres.vazio(filtroNotasAvulsas)) {
      FONTE_TRIBUTOS.notasAvulsas.busca(criterio: "id in ($filtroNotasAvulsas)").collect { it }.each { t ->
        referentes["NOTA_FISCAL_AVULSA"]['' + t.numeroNota + '/' + t.serie] = [
          endereco: t.tomador.nome + ' / R$ ' + t.valorTotalServicos,
          informacoes: "" // Campo livre para a especialização
        ]
      }
    }
  }
  
  // Montagem débitos
  se (BUSCA_DEBITOS) {
    debitos = respostaReceitasDebitos.groupBy { it.debito.id };
      idsDebitos = debitos.findAll { idDebito, receitas ->
        debito = receitas[0].debito;
        return enumerador.converter(debito.situacao).valor == 'ABERTO' && (calculaNaoVencida || Datas.diferencaDias(debito.dtVencimento, Datas.hoje()) > 0)
      }.collect { idDebito, itens -> idDebito };
        
        acrescimosDebito = acrescimos.calcular('debitos', idsDebitos);
    
    valoresDebito = valores.receitas(respostaReceitasDebitos, Datas.hoje());
    debitos.each { idDebito, receitas ->
      debito = receitas[0].debito;
      se (enumerador.converter(debito.situacao).valor == 'ABERTO' || enumerador.converter(debito.situacao).valor == 'PARCELADA') {
        verificaDebitosAbertos = 1;
      }
      
      vencido = Datas.diferencaDias(debito.dtVencimento, Datas.hoje()) > 0 ? [valor: "SIM", descricao: "Sim"] : [valor: "NAO", descricao: "Não"];
        referente = [
          codigo: debito.referente?.identificador,
          tipo  : enumerador.converter(debito.tipoCadastro)
        ];
      
      idsReceitas = receitas.collect { it.id };
        acrescimo = acrescimosDebito.findAll { it.id in idsReceitas };
          pagamento = pagamentosDebitos.findAll { it.debito.id == debito.id }
      valor = valoresDebito.findAll { it.id in idsReceitas };
        infoReferente = referentes?."$referente.tipo.valor"?."$referente.codigo";
      
      
      vlLancado = 0
      total = 0;
      correcao = 0;
      juros = 0;
      multa = 0;
      
      
      percorrer(acrescimo){
        meuAcrescimo->
        
        vlLancado +=  meuAcrescimo.valor - meuAcrescimo.valorBeneficio
        correcao += meuAcrescimo.correcao -meuAcrescimo.valorBeneficioCorrecao;
        juros += meuAcrescimo.juro - meuAcrescimo.valorBeneficioJuro;
        multa += meuAcrescimo.multa - meuAcrescimo.valorBeneficioMulta;
        total += vlLancado + correcao + juros + multa ;
        
        /*se(Datas.diferencaDias(debito.dtVencimento, Datas.hoje()) <= 1){
total -= meuAcrescimo.desconto; 
}*/
      }
      
      
      
      
      desconto = debito.vlBeneficio + debito.vlDesconto;
      valorPago = 0;
      valorLancamento = 0;
      totalLancamento = 0;
      
      
      se (vlLancado == 0){
        valor.each { val ->
          valorDesconto = val.vlBeneficio + val.vlDesconto;
          vlLancado += val.vlLancado - valorDesconto?:0;
          
          /*   acr = acrescimo.find { it.id == val.id }
totalLancamento += (acr?.total ?: val.vlLancado);
se (valorDesconto){
totalLancamento -= valorDesconto;
}*/
          
          /*se(acrescimo.size() == 0){
total += val.vlLancado;
total -= val.vlDesconto;
}*/
        }
        total = vlLancado
      }  
      
      valorPagar = total;
      /* valorPagar += correcao ?: 0;
valorPagar += juros ?: 0;
valorPagar += multa ?: 0;*/
      
      
      
      if (!mostrarUnicaVencida && vencido.valor == 'SIM' && enumerador.converter(debito.unica).valor == 'SIM' && pagamento.empty) {
        return;
      }
      
      se (!pagamento.empty) {
        total = 0;
        desconto = 0;
        valorPago = 0;
        correcao = 0;
        multa = 0;
        juros = 0;
        
        pagamento?.each { pg ->
          
          total += (pg?.valorDevidoLancado + pg?.valorDevidoCorrecao + pg?.valorDevidoJuros + pg?.valorDevidoMulta);
          
          desconto += (pg?.valorDescontoConcedidoCorrecao + pg?.valorDescontoConcedidoJuros + pg?.valorDescontoConcedidoLancado +
                       pg?.valorDescontoConcedidoMulta + pg?.valorRemidoLancado + pg?.valorRemidoMulta + pg?.valorRemidoJuros +
                       pg?.valorRemidoCorrecao);
          
          valorPago += (pg?.valorPagoLancado + pg?.valorPagoCorrecao + pg?.valorPagoJuros + pg?.valorPagoMulta);
          correcao += pg?.valorDevidoCorrecao;
          multa += pg?.valorDevidoMulta;
          juros += pg?.valorDevidoJuros;
        }
      }
      
      inscricaoImobiliaria = "";
      codigoSolidario = 0;
      nomeSolidario = "";
      cpfCnpjSolidario = "";
      se (debito.referente.tipoDescricao == "Imóveis"){
        meuImovel = FONTE_TRIBUTOS.imoveis.busca(criterio: "codigo = " + debito.referente.codigo, primeiro: true);
        inscricaoImobiliaria = meuImovel.inscricaoImobiliariaFormatada;
        se(meuImovel.corresponsavel.size() > 0){
          codigoSolidario = meuImovel.corresponsavel.codigo;
          nomeSolidario = meuImovel.corresponsavel.nome;
          cpfCnpjSolidario = meuImovel.corresponsavel.cpfCnpj;
        }
      }
      
      vcto2via = null;
      dadosGuia = FONTE_TRIBUTOS.guiasEmitidas.busca(criterio: "idDebito = " + debito.id, ordenacao: "dtVencimento desc", primeiro: true);
      se(dadosGuia.size() > 0){
        se(debito.dtVencimento != dadosGuia.dataVcto){
          vcto2via = dadosGuia.dataVcto;
        }
      }
      
      linha = [
        codigoSolidario: codigoSolidario,
        nomeSolidario: nomeSolidario,
        cpfCnpjSolidario: cpfCnpjSolidario,
        codigoContribuinte: itemImovel.responsavel.codigo,
        nome: itemImovel.responsavel.nome,
        cpfCnpj: itemImovel.responsavel.cpfCnpj,
        endereco: enderecoImovel,
        ano: debito.ano,
        nroParcela: debito.nroParcela,
        tipoReferente: debito.referente.tipoDescricao,
        codigoReferente: debito.referente.codigo,
        inscricaoImobiliaria: inscricaoImobiliaria,
        nomeReceita: debito.abreviaturaCredito,
        unica: debito.unica.descricao,
        dataVencimento: debito.dtVencimento,
        situacao: debito.situacao.descricao,
        tipoParcela: "Débitos Exerc.",
        valorParcela: total,
        valorCorrecao: correcao ?: 0,
        valorJuro: juros ?: 0,
        valorMulta: multa ?: 0,
        valorTotal: total,
        valorAPagar: valorPago ?: valorPagar,
        valorCustas: 0.00,
        valorHonorario: 0.00,
        valorJudiciario: 0.00,
        protestada: "NÃO",
        geradaPorDiferenca: debito.porDiferenca,
        dtPagamento: debito.dtQuitacao,
        valorPago: valorPago ?: 0,
        valorDiferenca: debito.vlDiferencaPagamento,
        vcto2via: vcto2via,
        historicoDonos:historicoDonos
      ];
      fonte.inserirLinha(linha);   
      imprimir linha
    }
  }
  
  
  // Montagem dívidas
  se (BUSCA_DIVIDAS) {
    
    
    dividas = respostaReceitasDividas.groupBy { it.divida.id };
      idsDividas = dividas.findAll { idDivida, receitas ->
        divida = receitas[0].divida;
        return enumerador.converter(divida.situacaoDivida).valor == 'ABERTO' && (calculaNaoVencida || Datas.diferencaDias(divida.dataVencimento, Datas.hoje()) > 0)
      }.collect { idDivida, itens -> idDivida };
        acrescimosDivida = acrescimos.calcular('dividas', idsDividas);
    
    idsDividasParcelas = dividas.findAll { idDivida, receitas ->
      divida = receitas[0].divida;
      return enumerador.converter(divida.situacaoDivida).valor == 'PARCELADA'
    }.collect { idDivida, itens -> idDivida }.join(',');
    
    parcelamentosRec = [];
    se (idsDividasParcelas != '') {
      parcelamentosRec = FONTE_TRIBUTOS.parcelamentos.receitas.busca(criterio: "divida.id in ($idsDividasParcelas)");
    }
    
    dividas.each { idDivida, receitas ->
      divida = receitas[0].divida;
      situacaoDivida = enumerador.converter(divida.situacaoDivida).valor;
      
      se (situacaoDivida == 'ABERTO' || situacaoDivida == 'PARCELADA') {
        verificaDividasAbertas = 1;
      }
      
      referente = [
        codigo: divida.referente?.codigo,
        tipo: enumerador.converter(divida.referente.tipo)
      ];
      
      parcelamento = nulo;
      idsReceitas = receitas.collect { it.id };
        acrescimo = acrescimosDivida.findAll { it.id in idsReceitas };
          parcReceita = parcelamentosRec.findAll { it.divida.id == divida.id };
            pagamento = pagamentosDividas.findAll { it.divida.id == divida.id };
              infoReferente = referentes?."$referente.tipo.valor"?."$referente.codigo";
      total = acrescimo.sum { it.total } ?: divida.valorTributoAtual;
      
      valor = divida.valorTributoAtual;
      correcao = 0;
      multa = 0;
      juros = 0;
      
      se (situacaoDivida == 'CANCELADA') {
        valor = acrescimo.sum { it.valor } ?: divida.valorTributoAtual;          
      }
      
      se (!(situacaoDivida in ['PAGA', 'PAGA_PARCELAMENTO', 'CANCELADA'])) {
        correcao = acrescimo.sum { it.correcao } ?: 0;
        juros = acrescimo.sum { it.juro } ?: 0;
        multa = acrescimo.sum { it.multa } ?: 0;
      }
      desconto = 0;
      valorPago = 0;
      
      acrescimo.each { ac ->
        desconto += (ac.valorRemissao + ac.valorAnistiaTributo + ac.valorAnistiaCorrecao + ac.valorAnistiaJuro + ac.valorAnistiaMulta);
      }
      
      se (!pagamento.empty) {
        desconto += 0;
        valorPago = 0;
        
        pagamento?.each { pg ->
          se (situacaoDivida != 'ABERTO') {
            desconto += (pg?.valorDescontoConcedidoCorrecao + pg?.valorDescontoConcedidoJuros + pg?.valorDescontoConcedidoLancado +
                         pg?.valorDescontoConcedidoMulta + pg?.valorRemidoLancado + pg?.valorRemidoMulta +
                         pg?.valorRemidoJuros + pg?.valorRemidoCorrecao);
          }
          
          se (situacaoDivida in ['PAGA', 'PAGA_PARCELAMENTO']) {
            correcao += pg?.valorDevidoCorrecao + pg?.valorDevidoCorrecaoParcelado;
            multa += pg?.valorDevidoMulta + pg?.valorDevidoMultaParcelado;
            juros += pg?.valorDevidoJuros + pg?.valorDevidoJuroParcelado;
          }
          
          valorPago += (pg?.valorPagoLancado + pg?.valorPagoCorrecao + pg?.valorPagoJuros + pg?.valorPagoMulta +
                        pg?.valorPagoCorrecaoParcelada + pg?.valorPagoMultaParcelada + pg?.valorPagoJurosParcelado);
        }
      }
      
      se (!parcReceita.empty) {
        desconto = parcReceita.sum {it.valorDescontoTributo + it.valorDescontoCorrecao + it.valorDescontoJuro + it.valorDescontoMulta}
        valor = parcReceita.sum { it.valorTributo } ?: 0;
        correcao = parcReceita.sum { it.valorCorrecao } ?: 0;
        juros = parcReceita.sum { it.valorJuro } ?: 0;
        multa = parcReceita.sum { it.valorMulta } ?: 0;
        valorPago = 0;
        idParcelamento = parcReceita[0].idParcelamento;
        parcelamentoDb = FONTE_TRIBUTOS.parcelamentos.busca(criterio: "id in ($idParcelamento)", primeiro: true);
        dataHora = Datas.formatar(parcelamentoDb.dhParcelamento, 'dd/MM/yyyy');
        parcelamento = "Nº $parcelamentoDb.nroParcelamento/$parcelamentoDb.anoParcelamento em $dataHora";
      }
      total = valor + correcao + juros + multa;
      
      inscricaoImobiliaria = "";
      codigoSolidario = 0;
      nomeSolidario = "";
      cpfCnpjSolidario = "";
      se (divida.referente.tipo.descricao == "Imóveis"){
        meuImovel = FONTE_TRIBUTOS.imoveis.busca(criterio: "id = " + divida.idImovel, primeiro: true);
        inscricaoImobiliaria = meuImovel.inscricaoImobiliariaFormatada;
        se(meuImovel.corresponsavel.size() > 0){
          codigoSolidario = meuImovel.corresponsavel.codigo;
          nomeSolidario = meuImovel.corresponsavel.nome;
          cpfCnpjSolidario = meuImovel.corresponsavel.cpfCnpj;
        }
      }                  
      
      vlrHonorarios = 0.00
      vlrCustas  = 0.00
      vlr_judiciaria = 0.00
      
      se (situacaoDivida == 'ABERTO' || situacaoDivida == 'SUSPENSA') { 
        se(divida.executada.valor == "SIM"){
          calcCustas(divida.codigo)
          
          //imprimir 'Dívida '+divida.codigo
          
          //imprimir 'hono ' + vlrHonorarios  	
          //imprimir  'custa '+vlrCustas
          //imprimir 'judic '+vltTaxaJudic  	
          
        }
      }
      
      imprimir 'Dívida '+divida.codigo
      
      imprimir 'hono ' + vlrHonorarios  	
      imprimir  'custa '+vlrCustas
      imprimir 'judic '+vlr_judiciaria  	
      
      
      
      vcto2via = null;
      dadosGuia = FONTE_TRIBUTOS.guiasEmitidas.busca(criterio: "idDivida = " + divida.id, ordenacao: "dtVencimento desc", primeiro: true);
      se(dadosGuia.size() > 0){
        se(divida.dataVencimento != dadosGuia.dataVcto){
          vcto2via = dadosGuia.dataVcto;
        }
      }
      tipoReferente = ""
      se(divida.referente?.tipo?:"" != ""){
        tipoReferente = divida.referente.tipo?.descricao?:""
      }
      
      se(tipoReferente!='Imóveis'){
        inscricaoImobiliaria = ""
      }
      
      linha = [
        codigoSolidario: codigoSolidario,
        nomeSolidario: nomeSolidario,
        cpfCnpjSolidario: cpfCnpjSolidario,
        codigoContribuinte: itemImovel.responsavel.codigo,
        nome: itemImovel.responsavel.nome,
        cpfCnpj: itemImovel.responsavel.cpfCnpj,
        endereco: enderecoImovel,
        ano: divida.ano,
        nroParcela: divida.parcela,
        tipoReferente: divida.referente.tipo.descricao,
        codigoReferente: divida.referente.codigo,
        inscricaoImobiliaria: inscricaoImobiliaria,
        nomeReceita: divida.creditoTributario.abreviatura,
        unica: "Não",
        dataVencimento: divida.dataVencimento,
        situacao: divida.situacaoResumidaDivida,
        tipoParcela: divida.executada.valor == "SIM" ? "Dívida Ajuizada" : "Dívida Ativa",
        valorParcela: valor,
        valorCorrecao: correcao ?: 0,
        valorJuro: juros ?: 0,
        valorMulta: multa ?: 0,
        valorTotal: total - desconto,
        valorAPagar: valorPago > 0 && situacaoDivida != 'ABERTO' ? valorPago: total - desconto,
        valorCustas: vlrCustas,
        valorHonorario: vlrHonorarios,
        valorJudiciario: vlr_judiciaria,
        protestada: divida.protestada?.descricao?:"",
        geradaPorDiferenca: "Não",
        dtPagamento: divida.dataQuitacao,
        valorPago: valorPago,
        valorDiferenca: divida.valorDiferencaPagamento,
        vcto2via: vcto2via,
        historicoDonos:historicoDonos
      ];
      fonte.inserirLinha(linha);                  
      imprimir linha
    }
  }
  
  // Montagem parcelamentos
  se (BUSCA_PARCELAMENTOS) {
    idsParcelamentos = respostaParcelamentos.findAll { parcela ->
      return enumerador.converter(parcela.situacao).valor == 'ABERTO' && (calculaNaoVencida || Datas.diferencaDias(parcela.dtVencimento, Datas.hoje()) > 0)
    }.groupBy { parc -> parc.parcelamento.id }.collect { idParcelamento, itens -> idParcelamento };
      
      acrescimosParcelamento = acrescimos.calcular('parcelamentos', idsParcelamentos);
    percorrer(respostaParcelamentos) { parcela ->
      se (enumerador.converter(parcela.situacao).valor == 'ABERTO') {
        verificaParcelamentosAbertos = 1;
      }
      
      vencido = Datas.diferencaDias(parcela.dtVencimento, Datas.hoje()) > 0 ? [valor: "SIM", descricao: "Sim"] : [valor: "NAO", descricao: "Não"];
        acrescimo = [];
      se (enumerador.converter(parcela.situacao).valor == 'ABERTO' && (calculaNaoVencida || vencido.valor == "SIM")) {
        acrescimo = acrescimosParcelamento.find { it.id == parcela.id };
          }
      
      total = acrescimo?.total ?: parcela.vlParcela - parcela.vlDesconto;
      
      //total += (parcela.vlTotalTaxa + parcela.vlJuroFinanciamento + parcela.vlCorrecaoPrefixada);
      
      correcao = acrescimo?.correcao;
      juros = acrescimo?.juro;
      multa = acrescimo?.multa;
      
      pagamento = pagamentosParcelamentos.findAll { it.pagamento.parcela.id == parcela.id };
        valor = acrescimo?.valor ?: parcela.vlParcela;
      
      valorPago = 0;
      desconto = parcela.vlDesconto;
      infos1 = composicoes.findAll { c -> c.idParcelamento == parcela.parcelamento.id }.collect { c -> c.abreviatura + '/' + c.ano }.join(', ');
      infos2 = "$parcela.parcelamento.configParcelamento.descricao " + " (Lei $parcela.parcelamento.configParcelamento.ato.nroOficial)";
      
      se (!pagamento.empty) {
        valorPago = 0;
        correcao = 0;
        multa = 0;
        juros = 0;
        
        pagamento?.each { pg ->
          total += (pg?.valorDevidoCorrecao + pg?.valorDevidoJuros + pg?.valorDevidoMulta);
          
          valorPago += (pg?.valorPagoLancado + pg?.valorPagoCorrecao + pg?.valorPagoJuros + pg?.valorPagoMulta +
                        pg?.valorPagoCorrecaoParcelada + pg?.valorPagoJurosParcelado + pg?.valorPagoMultaParcelada);
          
          correcao += pg?.valorDevidoCorrecao;
          multa += pg?.valorDevidoMulta;
          juros += pg?.valorDevidoJuros;
        }
      }
      
      valorCustas = 0;
      valorHonorarios = 0;
      se (parcela.vlTotalTaxa > 0){
        taxas = FONTE_TRIBUTOS.parcelamentos.taxas.busca(criterio: "parcela.id = " + parcela.id).collect{
          minhaTaxa->
          se (minhaTaxa.idCreditoTributario == 110657){
            valorHonorarios += minhaTaxa.valorTaxa;
          }senao{
            valorCustas += minhaTaxa.valorTaxa;                                              
          }
        }
      }
      
      valorAPagar = valorPago > 0 ? valorPago: parcela.vlParcela - desconto;
      //valorAPagar += (parcela.vlTotalTaxa + parcela.vlJuroFinanciamento + parcela.vlCorrecaoPrefixada);
      valorAPagar += correcao ?: 0;
      valorAPagar += juros ?: 0;
      valorAPagar += multa ?: 0;
      
      
      vcto2via = null;
      dadosGuia = FONTE_TRIBUTOS.guiasEmitidas.busca(criterio: "idParcela = " + parcela.parcelamento.id, ordenacao: "dtVencimento desc", primeiro: true);
      se(dadosGuia.size() > 0){
        se(parcela.dtVencimento != dadosGuia.dataVcto){
          vcto2via = dadosGuia.dataVcto;
        }
      }
      
      linha = [
        codigoContribuinte: itemImovel.responsavel.codigo,
        nome: itemImovel.responsavel.nome,
        cpfCnpj: itemImovel.responsavel.cpfCnpj,
        endereco: enderecoImovel,
        ano: parcela.parcelamento.anoParcelamento,
        nroParcela: parcela.nroParcela,
        tipoReferente: "Parcelamento",
        codigoReferente: parcela.parcelamento.nroParcelamento,
        inscricaoImobiliaria: "",
        nomeReceita: "Parcelamento",
        unica: "Não",
        dataVencimento: parcela.dtVencimento,
        situacao: parcela.situacaoResumida,
        tipoParcela: "Parcelamento",
        valorParcela: valorAPagar?:0,
        valorCorrecao: correcao ?: 0,
        valorJuro: juros ?: 0,
        valorMulta: multa ?: 0,
        valorTotal: total - desconto,
        valorAPagar: valorAPagar?:0,
        valorCustas: 0.00,
        valorHonorario: 0.00,
        valorJudiciario: 0.00,
        protestada: "Não",
        geradaPorDiferenca: "Não",
        dtPagamento: parcela.dtQuitacao,
        valorPago: valorPago?:0,
        valorDiferenca: parcela.vlDiferencaPagamento,
        vcto2via: vcto2via,
        historicoDonos:historicoDonos   
      ];
      fonte.inserirLinha(linha);
      imprimir linha
    }
  } 
}

//Resultado.arquivo(arq);

imprimir listaExec
retornar fonte;
