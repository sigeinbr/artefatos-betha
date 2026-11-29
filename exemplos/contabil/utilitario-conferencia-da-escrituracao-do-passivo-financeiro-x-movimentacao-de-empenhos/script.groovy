exercicio = parametros.exercicio.valor;
entidade = parametros.entidade.selecionado.valor;
tipoContaCorrente = parametros.contaCorrente.selecionado.valor;//"FONTE_SICONFI";//NA,RECURSO,NATUREZA,FONTE_SICONFI

def principal(){
  fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
  filtroMovimentacaoContabilEmpenho = "exercicio.ano = $exercicio and entidade.id = $entidade"
  camposMovimentacaoContabilEmpenho = "exercicio.ano, empenho.numeroCadastro.numero, empenho.exercicio.ano, naturezaDespesaEmpenho(numero), empenho.recursoVinculo.recurso.numero, empenho.credor(credorFisica.pessoaFisica.cpf,credorJuridica.pessoaJuridica.cnpj), tipoRegistro, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorEmLiquidadoBruto, valorEmLiquidadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados"
  dadosMovimentacaoContabilEmpenho = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho,campos: camposMovimentacaoContabilEmpenho)
  mapaEmpenhos = [:]
  percorrer (dadosMovimentacaoContabilEmpenho) { e ->
    empenho = e.empenho.numeroCadastro.numero + "/" + e.empenho.exercicio.ano
    natureza = e.naturezaDespesaEmpenho.numero;
    recurso = e.empenho.recursoVinculo.recurso.numero;
    credor = e.empenho.credor?.credorFisica?.pessoaFisica?.cpf?:e.empenho.credor?.credorJuridica?.pessoaJuridica?.cnpj?:"Não Informado";
    valorEmpenhado = 0;
    valorLiquidado = 0;
    valorPago = 0;
    
    valorEmpenhado += e.valorEmpenhadoBruto;
    valorEmpenhado -= e.valorEmpenhadoAnulado;
    //valorEmpenhado += e.valorEmLiquidadoBruto;
    //valorEmpenhado += e.valorEmLiquidadoAnulado;
    valorLiquidado += e.valorLiquidadoBruto;
    valorLiquidado -= e.valorLiquidadoAnulado;
    
    valorEmpenhado += e.valorInscritoRestosPagarNaoProcessados;
    valorEmpenhado += e.valorInscritoRestosPagarNaoProcessadosEmLiquidacao;
    valorEmpenhado += e.valorInscritoRestosPagarProcessados;
    valorLiquidado += e.valorInscritoRestosPagarProcessados;
    valorEmpenhado -= e.valorCanceladoRestosPagarNaoProcessados;
    valorEmpenhado -= e.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao;
    valorEmpenhado -= e.valorCanceladoRestosPagarProcessados;
    valorLiquidado -= e.valorCanceladoRestosPagarProcessados;
    valorPago += e.valorBaixadoBruto;
    valorPago -= e.valorBaixadoAnulado;
    valorPago += e.valorRetidoBruto;
    valorPago -= e.valorRetidoAnulado;
    valorPago += e.valorPagoRestosPagarNaoProcessados;
    valorPago -= e.valorPagoAnuladoRestosPagarNaoProcessados;
    valorPago += e.valorPagoRestosPagarProcessados;
    valorPago -= e.valorPagoAnuladoRestosPagarProcessados;
    se (e.exercicio.ano > e.empenho.exercicio.ano){
      valorPago -= e.valorRetidoBruto + e.valorRetidoAnulado;
    }
    
    //imprimir itemMovimentacaoContabilEmpenho
    se (mapaEmpenhos[empenho]){
      mapaEmpenhos[empenho].empenhado += valorEmpenhado;
      mapaEmpenhos[empenho].liquidado += valorLiquidado;
      mapaEmpenhos[empenho].pago += valorPago;
    }senao{
      mapaEmpenhos[empenho] = [
        natureza: natureza,
        recurso: recurso,
        credor: credor,
        empenhado: valorEmpenhado,
        liquidado: valorLiquidado,
        pago: valorPago
      ]
    }
  }
  imprimir "mapaEmpenhos"
  mapaContaContabil = [:];
  totalContabil = 0;
  mapaEmpenhos.each{k,v ->
    imprimir "$k -> $v"
    contaContabil = getContaContabilPelaNatureza(v.natureza);
    valorContabil = v.liquidado - v.pago;
    contaCorrente = "NA";
    
    se(tipoContaCorrente=="RECURSO"){
      contaCorrente = v.recurso;
    }
    se(tipoContaCorrente=="NATUREZA"){
      contaCorrente = v.natureza;
    }
    se(tipoContaCorrente=="FONTE_SICONFI"){
      contaCorrente = getFonteSiconfiPeloRecurso(v.recurso);
    }
    se(tipoContaCorrente=="CREDOR"){
      contaCorrente = v.credor;
    }
    
    totalContabil += valorContabil;
    chave = [contaContabil: contaContabil, contaCorrente: contaCorrente]
    se (mapaContaContabil[chave]){
      mapaContaContabil[chave].valorContabil += valorContabil;
    }senao{
      mapaContaContabil[chave] = [
        valorContabil: valorContabil
      ]
    }
  }
  
  imprimir "mapaContaContabil"
  mapaContaContabil = mapaContaContabil.sort{it.key.contaContabil}
  mapaContaContabil.each{k,v ->
    se (v.valorContabil != 0){
      imprimir "$k -> $v"
    }
  }
  imprimir "totalContabil: $totalContabil"
}

def getContaContabilPelaNatureza(natureza){
  mapaNaturezasObrigacao = [:];
  
  mapaNaturezasObrigacao[[natureza:"31"]] = [conta:"211110199"];//Demais Pessoal
  mapaNaturezasObrigacao[[natureza:"33"]] = [conta:"2189198"];//Demais Obrigações
  mapaNaturezasObrigacao[[natureza:"4"]] = [conta:"2189198"];//Demais Obrigações
  mapaNaturezasObrigacao[[natureza:"3171"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"3173"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"3174"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"3271"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"3273"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"3274"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"3371"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"3373"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"3374"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"4471"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"4473"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"4474"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"4571"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"4573"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"4574"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"4671"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"4673"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"4674"]] = [conta:"2189114"];//Consórsio a Pagar
  mapaNaturezasObrigacao[[natureza:"319001"]] = [conta:"2112101"];//Benefícios Previdenciários
  mapaNaturezasObrigacao[[natureza:"319003"]] = [conta:"2112101"];//Benefícios Previdenciários
  mapaNaturezasObrigacao[[natureza:"319004"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31900413"]] = [conta:"211110102"];//13 Salário
  mapaNaturezasObrigacao[[natureza:"31900414"]] = [conta:"211110103"];//Férias
  mapaNaturezasObrigacao[[natureza:"319005"]] = [conta:"2112101"];//Benefícios Previdenciários
  mapaNaturezasObrigacao[[natureza:"319011"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31901143"]] = [conta:"211110102"];//13 Salário
  mapaNaturezasObrigacao[[natureza:"31901144"]] = [conta:"211110103"];//Férias
  mapaNaturezasObrigacao[[natureza:"31901145"]] = [conta:"211110103"];//Férias
  mapaNaturezasObrigacao[[natureza:"31901146"]] = [conta:"211110104"];//Licença-Prêmio
  mapaNaturezasObrigacao[[natureza:"319012"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31901242"]] = [conta:"211110103"];//Férias
  mapaNaturezasObrigacao[[natureza:"31901245"]] = [conta:"211110103"];//Férias
  mapaNaturezasObrigacao[[natureza:"319013"]] = [conta:"2114198"];//OUTROS ENCARGOS
  mapaNaturezasObrigacao[[natureza:"31901301"]] = [conta:"2114105"];//FGTS
  mapaNaturezasObrigacao[[natureza:"31901302"]] = [conta:"211410101"];//RGPS - INSS
  mapaNaturezasObrigacao[[natureza:"31901308"]] = [conta:"2114201"];//RPPS
  mapaNaturezasObrigacao[[natureza:"31901310"]] = [conta:"2114201"];//RPPS
  mapaNaturezasObrigacao[[natureza:"31901311"]] = [conta:"2114105"];//FGTS
  mapaNaturezasObrigacao[[natureza:"319016"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"319017"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"319067"]] = [conta:"2111106"];//Pessoal a Pagar - Sentenças Judiciais
  mapaNaturezasObrigacao[[natureza:"319091"]] = [conta:"2111106"];//Pessoal a Pagar - Sentenças Judiciais
  mapaNaturezasObrigacao[[natureza:"31909201"]] = [conta:"2112101"];//Benefícios Previdenciários
  mapaNaturezasObrigacao[[natureza:"31909203"]] = [conta:"2112101"];//Benefícios Previdenciários
  mapaNaturezasObrigacao[[natureza:"31909205"]] = [conta:"2112101"];//Benefícios Previdenciários
  mapaNaturezasObrigacao[[natureza:"31909204"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31909211"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31909212"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31909213"]] = [conta:"2114198"];//OUTROS ENCARGOS
  mapaNaturezasObrigacao[[natureza:"31909216"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31909217"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31909267"]] = [conta:"2111106"];//Pessoal a Pagar - Sentenças Judiciais
  mapaNaturezasObrigacao[[natureza:"31909291"]] = [conta:"2111106"];//Pessoal a Pagar - Sentenças Judiciais
  mapaNaturezasObrigacao[[natureza:"31909294"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"319094"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"319113"]] = [conta:"2114201"];//RPPS
  mapaNaturezasObrigacao[[natureza:"31919201"]] = [conta:"2112101"];//Benefícios Previdenciários
  mapaNaturezasObrigacao[[natureza:"31919203"]] = [conta:"2112101"];//Benefícios Previdenciários
  mapaNaturezasObrigacao[[natureza:"31919205"]] = [conta:"2112101"];//Benefícios Previdenciários
  mapaNaturezasObrigacao[[natureza:"31919204"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31919211"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31919212"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31919213"]] = [conta:"2114198"];//OUTROS ENCARGOS
  mapaNaturezasObrigacao[[natureza:"31919216"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31919217"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"31919267"]] = [conta:"2111106"];//Pessoal a Pagar - Sentenças Judiciais
  mapaNaturezasObrigacao[[natureza:"31919291"]] = [conta:"2111106"];//Pessoal a Pagar - Sentenças Judiciais
  mapaNaturezasObrigacao[[natureza:"31919294"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"335043"]] = [conta:"2189112"];//Subvenções
  mapaNaturezasObrigacao[[natureza:"339004"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"339006"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"339008"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"339010"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"339014"]] = [conta:"2189102"];//Diárias
  mapaNaturezasObrigacao[[natureza:"339015"]] = [conta:"2189102"];//Diárias
  mapaNaturezasObrigacao[[natureza:"339018"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"339019"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"339020"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"339027"]] = [conta:"2114198"];//OUTROS ENCARGOS
  mapaNaturezasObrigacao[[natureza:"339030"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"339032"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"339033"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"339034"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"339035"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"339036"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"339037"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"339038"]] = [conta:"2183101"];//Arrendamento Mercantil
  mapaNaturezasObrigacao[[natureza:"339039"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"339040"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"339045"]] = [conta:"2189112"];//Subvenções
  mapaNaturezasObrigacao[[natureza:"339046"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"339047"]] = [conta:"2141199"];//Outros Tributos
  mapaNaturezasObrigacao[[natureza:"339048"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"339049"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"339067"]] = [conta:"2131110"];//Contas a Pagar - Decisões Judiciais
  mapaNaturezasObrigacao[[natureza:"339091"]] = [conta:"2131110"];//Contas a Pagar - Decisões Judiciais
  mapaNaturezasObrigacao[[natureza:"33909204"]] = [conta:"211110101"];//Salários, Remunerações e Benefícios
  mapaNaturezasObrigacao[[natureza:"33909206"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"33909208"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"33909210"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"33909214"]] = [conta:"2189102"];//Diárias
  mapaNaturezasObrigacao[[natureza:"33909215"]] = [conta:"2189102"];//Diárias
  mapaNaturezasObrigacao[[natureza:"33909218"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"33909219"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"33909220"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"33909227"]] = [conta:"2114198"];//OUTROS ENCARGOS
  mapaNaturezasObrigacao[[natureza:"33909230"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"33909232"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"33909233"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"33909234"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"33909235"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"33909236"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"33909237"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"33909238"]] = [conta:"2183101"];//Arrendamento Mercantil
  mapaNaturezasObrigacao[[natureza:"33909239"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"33909240"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"33909245"]] = [conta:"2189112"];//Subvenções
  mapaNaturezasObrigacao[[natureza:"33909246"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"33909247"]] = [conta:"2141199"];//Outros Tributos
  mapaNaturezasObrigacao[[natureza:"33909248"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"33909249"]] = [conta:"2113101"];//Benefícios Assistenciais
  mapaNaturezasObrigacao[[natureza:"33909267"]] = [conta:"2131110"];//Contas a Pagar - Decisões Judiciais
  mapaNaturezasObrigacao[[natureza:"33909291"]] = [conta:"2131110"];//Contas a Pagar - Decisões Judiciais
  mapaNaturezasObrigacao[[natureza:"33909293"]] = [conta:"218910102"];//Indenizações e Restituições Diversas
  mapaNaturezasObrigacao[[natureza:"33909295"]] = [conta:"218910102"];//Indenizações e Restituições Diversas
  mapaNaturezasObrigacao[[natureza:"33909296"]] = [conta:"218910102"];//Indenizações e Restituições Diversas
  mapaNaturezasObrigacao[[natureza:"33909298"]] = [conta:"211230501"];//Compensação entre RPPS e RGPS
  mapaNaturezasObrigacao[[natureza:"339093"]] = [conta:"218910102"];//Indenizações e Restituições Diversas
  mapaNaturezasObrigacao[[natureza:"339095"]] = [conta:"218910102"];//Indenizações e Restituições Diversas
  mapaNaturezasObrigacao[[natureza:"339096"]] = [conta:"218910102"];//Indenizações e Restituições Diversas
  mapaNaturezasObrigacao[[natureza:"339098"]] = [conta:"211230501"];//Compensação entre RPPS e RGPS
  mapaNaturezasObrigacao[[natureza:"449051"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"449052"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"449061"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"449091"]] = [conta:"2131110"];//Contas a Pagar - Decisões Judiciais
  mapaNaturezasObrigacao[[natureza:"44909251"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"44909252"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"44909261"]] = [conta:"213110101"];//Fornecedores Não Parcelados
  mapaNaturezasObrigacao[[natureza:"44909291"]] = [conta:"2131110"];//Contas a Pagar - Decisões Judiciais
  mapaNaturezasObrigacao[[natureza:"44909293"]] = [conta:"218910102"];//Indenizações e Restituições Diversas
  mapaNaturezasObrigacao[[natureza:"44909295"]] = [conta:"218910102"];//Indenizações e Restituições Diversas
  mapaNaturezasObrigacao[[natureza:"449093"]] = [conta:"218910102"];//Indenizações e Restituições Diversas
  mapaNaturezasObrigacao[[natureza:"449095"]] = [conta:"218910102"]; //Indenizações e Restituições Diversas
  
  conta = ""
  mapaNaturezasObrigacao.each{k, v ->
    tam = Caracteres.tamanho(""+k.natureza)
    se(k.natureza == Caracteres.esquerda(""+natureza,tam)) {
      conta = v.conta;
    }
  }
  retornar conta
}

def getFonteSiconfiPeloRecurso(recurso){
  map = [:]
  map["10000"]=[equivalencia : "10010000"];
  map["10100"]=[equivalencia : "10010000"];
  map["19100"]=[equivalencia : "11110000"];
  map["19200"]=[equivalencia : "12110000"];
  map["19900"]=[equivalencia : "10900000"];
  map["20000"]=[equivalencia : "15300000"];
  map["20300"]=[equivalencia : "15300000"];
  map["20400"]=[equivalencia : "15300000"];
  map["20700"]=[equivalencia : "15300000"];
  map["22300"]=[equivalencia : "15400000"];
  map["30500"]=[equivalencia : "11200000"];
  map["31400"]=[equivalencia : "11250000"];
  map["31500"]=[equivalencia : "11160060"];
  map["31600"]=[equivalencia : "11240000"];
  map["31601"]=[equivalencia : "11220000"];
  map["31602"]=[equivalencia : "11230000"];
  map["31603"]=[equivalencia : "11210000"];
  map["32500"]=[equivalencia : "11160040"];
  map["41300"]=[equivalencia : "12200000"];
  map["42000"]=[equivalencia : "12140000"];
  map["42001"]=[equivalencia : "12140000"];
  map["42002"]=[equivalencia : "12140000"];
  map["42003"]=[equivalencia : "12140000"];
  map["42004"]=[equivalencia : "12140000"];
  map["42005"]=[equivalencia : "12140000"];
  map["42200"]=[equivalencia : "12140000"];
  map["42700"]=[equivalencia : "12130000"];
  map["42701"]=[equivalencia : "12130000"];
  map["60100"]=[equivalencia : "16100000"];
  map["60200"]=[equivalencia : "16200000"];
  map["61200"]=[equivalencia : "15100000"];
  map["61800"]=[equivalencia : "13110000"];
  map["61801"]=[equivalencia : "13110000"];
  map["69800"]=[equivalencia : "19900000"];
  se (map[recurso]){
    recurso = map[recurso].equivalencia;
  }
  retornar recurso;
}

principal();