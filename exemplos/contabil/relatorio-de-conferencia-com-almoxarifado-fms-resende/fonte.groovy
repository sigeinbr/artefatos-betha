//MONTANDO O ESQUEMA DA FONTE DINAMICA
esquema = [
  
  listaLiquidacoes:  Esquema.lista(Esquema.objeto([credor: Esquema.caracter,
                                                   emp: Esquema.numero,
                                                   saldoNFLiq:Esquema.numero,
                                                   dataLiquidacao: Esquema.caracter,
                                                   liq: Esquema.numero,
                                                   organograma: Esquema.caracter,
                                                   numeroComprovante: Esquema.caracter
                                                  ])),
  
  listaRegistros: Esquema.lista(Esquema.objeto([  data:  Esquema.caracter,
                                                historico:  Esquema.caracter,
                                                valorl: Esquema.numero,
                                                numero: Esquema.numero
                                               ])),
  totalLiquidacao: Esquema.numero,
  totalRegistro:Esquema.numero,
  totalGeral: Esquema.numero,
  credor: Esquema.caracter
];




fonte = Dados.dinamico.v2.novo(esquema);



//Parâmentros


dataInicial = parametros.dataInicial?.valor?.formatar("yyyy-MM-dd")?:"";
dataFinal = parametros.dataFinal?.valor?.formatar("yyyy-MM-dd")?:"";
ano =  parametros.exercicio.valor?:"";
entidade = parametros.entidade.valor?:"";
empenho = parametros.empenho.valor?:null;
fornecedor = parametros.fornecedor.valor?:null;


imprimir fornecedor



totalLiquidacao = 0
totalRegistro = 0 


//Funções
funcoesSIGFIS = importar("util_sigfis_funcoes_2024")
def script = importar "vdc.script"
def params = script.resolver(parametros)
def inconsistencias = []
def numeros = importar "vdc.numeros"


//LISTAS
linha = []
listaLiquidacoes = []
listaRegistros = []
listasIds = []


se(entidade){
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor('');
}



//Consulta Movimentação dos Materiais Fonte alimentada pelo Sistema Almoxarifado.


fonteRegistroContabil = Dados.contabilidade.v1.registroContabil;

filtroRegistroContabil = "conta.mascara like '115*' and conta.mascara not like '1156105*'  and tipo = 'D' and data >= $dataInicial and data <= $dataFinal and documento.tipo != 'SALDO_INICIAL'"
filtroRegistroContabil2 = "conta.mascara like '115*' and conta.mascara not like '1156105*' and tipo = 'D' and data >= $dataInicial and data <= $dataFinal and documento.tipo == 'LANCAMENTO_CONTABIL'"

dadosRegistroContabil = fonteRegistroContabil.busca(criterio: filtroRegistroContabil,campos: "id,documento.documentoEscrituracaoNumeroControle,documento(id, tipo, documentoOrigemId), data, valor, tipo, historico",parametros:["exercicio":ano,"configuracaoPlanoContasId":params.planoContasId,"entidadeId": entidade])

dadosRegistroContabil1 = fonteRegistroContabil.busca(criterio: filtroRegistroContabil2,campos: "documento.documentoEscrituracaoNumeroControle,documento.documentoEscrituracaoNumeroControle,documento(id, tipo, documentoOrigemId), data, valor, tipo, historico",parametros:["exercicio":ano,"configuracaoPlanoContasId":params.planoContasId,"entidadeId": entidade]).sort{it.data}
listaDocumentoOrigem = dadosRegistroContabil.collect{it.documento.documentoOrigemId}
listaDocumentoOrigem1 = ("" + listaDocumentoOrigem).expressao(~/[\[\]]/).substituirPor('');
  mapaRegistro = [:]
percorrer (dadosRegistroContabil1) { l ->
   totalRegistro += l.valor
  chave = [
      
      liq: l.documento.documentoOrigemId]
//    imprimir chave
    se(!mapaRegistro[chave]){
 
      mapaRegistro[chave] = [
        numero: l.id,
        id:l.documento.documentoOrigemId,
        data: l.data.formatar("dd/MM/yyyy"),
        historico: l.historico,
        valorl: l.valor
      ]
    } senao{
      mapaRegistro[chave]. valorl += l.valor
    }  
}
  
  mapaRegistro.each{ k, v->
  imprimir "$k --- $v"
}

  mapaLiq = [:]
//  imprimir i
fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;

filtroLiquidacoesEmpenhos = "id in ($listaDocumentoOrigem1)"


if(fornecedor){
  filtroLiquidacoesEmpenhos += " and empenho.credor.id in ($fornecedor)"; 
}

if(empenho){
  filtroLiquidacoesEmpenhos += " and empenho.numero in ($empenho)"; 
}






dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacoesEmpenhos,campos: "empenho.credor.id,numeroCadastro(numero), valor, empenho(credor(nome), numero, despesa(organograma(descricao))), data, id").sort{it.data}

percorrer (dadosLiquidacoesEmpenhos) { itemC ->
    imprimir itemC
    totalLiquidacao += itemC.valor

chave = [
      
      liq: itemC.id ]
//    imprimir chave
    se(!mapaLiq[chave]){
 
      mapaLiq[chave] = [
        id: itemC.id,
        credor: itemC.empenho.credor.nome,
        organograma: itemC.empenho.despesa.organograma.descricao,
        liq: itemC.numeroCadastro.numero,
        emp: itemC.empenho.numero,
        saldoNFLiq: itemC.valor,
        dataLiquidacao: itemC.data.formatar("dd/MM/yyyy")
      ]
    } senao{
      mapaLiq[chave].saldoNFLiq +=itemC.valor
    }  
}

//liquidacao.empenho.numeroCadastro.numero = null
//liquidacao.empenho.credor.id = null
//  imprimir i
  fonteComprovantesLiquidacoes = Dados.contabilidade.v1.comprovantesLiquidacoes;
  filtroComprovantesLiquidacoes = "liquidacao.id in ($listaDocumentoOrigem1) and liquidacao.empenho.entidade.id = $entidade and liquidacao.data >=  $dataInicial and liquidacao.data <= $dataFinal"


if(fornecedor){
  filtroComprovantesLiquidacoes += " and liquidacao.empenho.credor.id in ($fornecedor)"; 
}

if(empenho){
  filtroComprovantesLiquidacoes += " and liquidacao.empenho.numeroCadastro.numero in ($empenho)"; 
}



  mapaLiqComprovante = [:]
  dadosComprovantesLiquidacoes = fonteComprovantesLiquidacoes.busca(criterio: filtroComprovantesLiquidacoes,campos: "liquidacao.valor,liquidacao.id,liquidacao.empenho.despesa.organograma.descricao,liquidacao.empenho.credor.nome,liquidacao.credorDevedor.nome,liquidacao.credorDevedor.credorFisica.credor.nome,liquidacao.empenho.numeroCadastro.numero,liquidacao.numeroCadastro.numero,comprovanteVinculo.comprovante.numero,liquidacao.empenho.empenhoPrincipal.identificador,liquidacao.empenho.despesa.natureza.numero,liquidacao(valor, data), comprovanteVinculo(id, valor)")
  
  percorrer (dadosComprovantesLiquidacoes) { itemC ->
    


chave = [
      
      liq: itemC.liquidacao.id ]
//    imprimir chave
    se(!mapaLiqComprovante[chave]){
 
      mapaLiqComprovante[chave] = [
        id: itemC.liquidacao.id,
        numeroComprovante: itemC.comprovanteVinculo.comprovante.numero,
      ]
    } 
}




se(fornecedor){
  totalGeral = totalLiquidacao; 
  totalRegistro = 0
}senao{
totalGeral = totalLiquidacao + totalRegistro 
}
  
listasIds += mapaLiq.collect{[
  numero: it.value.id
]}

listasIds += mapaRegistro.collect{[
  numero: it.value.id
]}

listasIds = listasIds.unique()


percorrer(listasIds){ rec ->
  chave = [liq: rec.numero]
  
   credor: mapaLiq[chave]?.credor?:0
  
  listaLiquidacoes << [

    credor: mapaLiq[chave]?.credor?:0,
    organograma: mapaLiq[chave]?.organograma?:0,
    liq:mapaLiq[chave]?.liq?:0,
    emp: mapaLiq[chave]?.emp?:0,
    numeroComprovante:  mapaLiqComprovante[chave]?.numeroComprovante?:"Sem Comprovante",
    saldoNFLiq: mapaLiq[chave]?.saldoNFLiq?:0,
    dataLiquidacao: mapaLiq[chave]?.dataLiquidacao?:0
  ]
  
  
  se(fornecedor){
    listaRegistros << [
      numero:  mapaRegistro[chave]?.numero?:0,
      data: mapaRegistro[chave]?.data?:0,
      historico: mapaRegistro[chave]?.historico?:0,
      valorl: 0  
    ]
  }senao{
    listaRegistros << [
      numero:  mapaRegistro[chave]?.numero?:0,
      data: mapaRegistro[chave]?.data?:0,
      historico: mapaRegistro[chave]?.historico?:0,
      valorl: mapaRegistro[chave]?. valorl?:0    
    ] 
    
  }
}

linha += [
  totalGeral: totalGeral,
  totalLiquidacao: totalLiquidacao,
  totalRegistro : totalRegistro,
  listaRegistros: listaRegistros.findAll{it.valorl != 0},
  listaLiquidacoes: listaLiquidacoes.findAll{it.saldoNFLiq != 0}
    ]




//Insere na fonte
percorrer(linha){ i ->
  imprimir i 
  fonte.inserirLinha(i);

}




 retornar fonte; 