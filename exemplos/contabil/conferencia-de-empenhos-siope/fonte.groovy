// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// criando esquema
esquema = [
  idEntidade : Esquema.caracter,
  nomeEntidade : Esquema.caracter,
  numeroEmpenho : Esquema.caracter,
  anoEmpenho : Esquema.caracter,
  tipoEmpenho : Esquema.caracter,
  numProcesso : Esquema.caracter,
  anoProcesso : Esquema.caracter,
  proc: Esquema.caracter,
  SF: Esquema.caracter,
  especificacao : Esquema.caracter,
  data : Esquema.data,
  numContaCredor : Esquema.caracter,
  digContaCredor : Esquema.caracter,
  ContaCredor: Esquema.caracter,
  numFuncao : Esquema.caracter,
  numSubfuncao : Esquema.caracter,
  numPrograma : Esquema.caracter,
  numFuncional: Esquema.caracter,
  numRecurso : Esquema.caracter,
  numAcao : Esquema.caracter,
  numDespesa : Esquema.caracter,
  numNaturezaDesp : Esquema.caracter,
  numNaturezaEmp : Esquema.caracter,
  idCredor : Esquema.caracter,
  idEmpenho : Esquema.caracter,
  nomeCredor : Esquema.caracter,
  valorEmpenhadoBruto : Esquema.numero,
  valorEmpenhadoAnulado : Esquema.numero,
  valorLiquidadoBruto : Esquema.numero,
  valorLiquidadoAnulado : Esquema.numero,
  valorBaixadoBruto : Esquema.numero,
  valorBaixadoAnulado : Esquema.numero,
  valorRetidoBruto : Esquema.numero,
  valorRetidoAnulado : Esquema.numero,
  valorPagoRestosPagarProcessados : Esquema.numero,
  valorPagoRestosPagarNaoProcessados : Esquema.numero,
  valorPagoAnuladoRestosPagarProcessados : Esquema.numero,
  valorPagoAnuladoRestosPagarNaoProcessados : Esquema.numero,
  saldoBaixado : Esquema.numero,
  saldoAnulado : Esquema.numero,
  saldoPagar : Esquema.numero,
  marcador : Esquema.caracter
];

// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro

empenhos = parametros.numero.valor?:nulo; 
entidade= parametros.entidade?.selecionados?.valor?:nulo; 
credor  = parametros.credor.valor?:nulo;
dataIni = parametros.dataIni?.valor?:nulo;
dataIni = dataIni.format("yyyy-MM-dd");
dataIniNotForm = parametros.dataIni?.valor?:nulo;
dataFim = parametros.dataFim?.valor?:nulo;
dataFimNotForm = parametros.dataFim?.valor?:nulo;
exercicio = Datas.ano(dataFim);
dataFim = dataFim.format("yyyy-MM-dd");
recurso     = parametros.recurso?.selecionados?.valor?:nulo;
numeroDespesa =  parametros.numeroDespesa?.valor?:nulo;
p_natureza = parametros.natureza?.valor?:nulo;
organograma = parametros.organograma?.selecionados.valor?:nulo;
funcao = parametros.funcao?.valor?:nulo;
subFuncao = parametros.subFuncao?.selecionados?.valor?:nulo;
programa = parametros.programa?.selecionados?.valor?:nulo;
acao   = parametros.acao?.selecionados?.valor?:nulo;
nao_incluir_empenho_tipo = parametros.nao_incluir_empenho_tipo?.selecionados?.valor?:nulo;
anoProcesso = parametros.anoProcesso?.valor?:nulo;
numeroProcesso = parametros.numeroProcesso?.valor?:nulo;
identificador = parametros.identificador?.selecionados?.valor?:nulo;
valorInicial = parametros.valorInicial?.valor?:nulo;
valorFinal = parametros.valorFinal?.valor?:nulo;
conta = parametros.conta?.selecionados?.valor?:nulo;
divida = parametros.divida?.selecionados?.valor?:nulo;
emitirPor = parametros.emitirPor?.selecionado?.valor?:nulo;
marcador = parametros.marcador?.selecionados?.valor?:nulo;
marcadorEmp = "";
//ordena = parametros.ordena?.valor?:nulo;

//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

idOrganograma = idOrganograma.id;
if(organograma){
  organograma = organograma.sort{it}
}
p_organograma_aux = ""

if (conta){
  conta = (""+conta).substituir("[","").substituir("]","");  
}

if (divida){
  divida = (""+divida).substituir("[","").substituir("]","");  
}

fonteMovimentoEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;

camposFonte  = "dataMovimentacao,tipoRegistro, entidade(id,nome), empenho(id, valor,data, tipo, identificador, especificacao), empenho.numeroCadastro.numero, "
camposFonte += "empenho.recursoVinculo.recurso.numero, empenho.despesa.numero, empenho.exercicio.ano, empenho.credor(id,nome), "
camposFonte += "empenho.processoAdministrativo(numeroProcesso,anoProcesso), valorEmpenhadoBruto, valorEmpenhadoAnulado, empenho.credor.tipo, "
camposFonte += "valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado,valorLiquidadoBruto,"
camposFonte += "valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados,"
camposFonte += "valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados,"
camposFonte += "valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados, empenho.contaBancariaCredor.conta(numero,digito),"
camposFonte += "empenho.contaBancariaCredor.credor.nome, empenho.despesa.programa.numero, empenho.despesa.acao.numero,"
camposFonte += "empenho.despesa.funcao.numero, empenho.despesa.subfuncao.numero, empenho.despesa.natureza.numero, empenho.natureza.numero,empenho(divida(id)),"
camposFonte += "empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento,empenho.contrato.numeroSolicitacaoFornecimento,empenho.marcadores"


// criterioFonte = "tipoRegistro = 'EMPENHO' and dataMovimentacao >= $dataIni and dataMovimentacao <= $dataFim";
criterioFonte = "tipoRegistro = 'EMPENHO'";

if(valorInicial != nulo && valorFinal != nulo){
  criterioFonte +=" and (empenho.valor >= $valorInicial and empenho.valor <= $valorFinal)";  
}else{
  if(valorInicial != nulo && (valorFinal == nulo || valorFinal == "")){
    criterioFonte +=" and (empenho.valor >= $valorInicial)";        
  }else{
    if(valorInicial == nulo && (valorFinal != nulo || valorFinal == "")){
      criterioFonte +=" and (empenho.valor <= $valorFinal)";      
    }
  }  
}

if(nao_incluir_empenho_tipo){
  criterioFonte += " and (";
  percorrer(nao_incluir_empenho_tipo){ tipoEmp ->
    if(indice == 0){
      criterioFonte += "empenho.tipo not in ('$tipoEmp')"; 
    } else {
      criterioFonte +=" and empenho.tipo not in ('$tipoEmp')"; 
    }    
  }
  criterioFonte += ")";
}

if(identificador){
  criterioFonte += " and (";
  percorrer(identificador){ ident ->     
    if(indice == 0){
      criterioFonte += "empenho.identificador in ('$ident')"; 
    } else {
      criterioFonte +=" or empenho.identificador in ('$ident')"; 
    }    
  }
  criterioFonte += ")";
}

if(anoProcesso){
  criterioFonte += " and processoAdministrativo.anoProcesso in ($anoProcesso)";
}

if(numeroProcesso){
  criterioFonte += " and processoAdministrativo.numero in ($numeroProcesso)";
}

parametrosCredores = [];
if(credor){
  credor = credor.dividir(~/,/)
  percorrer(credor){
    parametrosCredores << Integer.valueOf(item)
  }
}

if(entidade) { 
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and entidade.id in ($entidade)"; 
}

if(credor){
  credorAux = credor.join(",")
  criterioFonte += " and credor.id in ($credorAux)"; 
}

if(numeroDespesa) {
  numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
  criterioFonte += " and despesa.numero in ($numeroDespesa)";    
}

if (empenhos){
  empenhos = Caracteres.esquerda(""+empenhos,10000)
  empenhos = Caracteres.substituir(empenhos,"]", "");
  empenhos = Caracteres.substituir(empenhos,"[", "");
  
  empenhos = empenhos.expressao(~/["|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("");
  empenhos = ("" + empenhos).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and empenho.numero in ($empenhos)";
}

if(recurso) { 
  recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and recurso.id in ($recurso)"; 
}

if(funcao) {
  criterioFonte += " and funcao.numero = 12";  
}

// Adiciona o filtros opcional de subfunção, caso inseridos pelo usuario
if(subFuncao) {
  subFuncao = ("" + subFuncao).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and subfuncao.id in ($subFuncao)";    
}

// Adiciona o filtros opcional de programa, caso inseridos pelo usuario
if(programa) {
  programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and programa.id in ($programa)";    
}

// Adiciona o filtros opcional de programa, caso inseridos pelo usuario
if(acao) {
  acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
  criterioFonte += " and acao.id in ($acao)";    
}

if(p_natureza) {
  natureza = p_natureza.dividir(~/,/);
  criterioFonte += " and (";
  percorrer(natureza) {
    if(indice == 0){
      criterioFonte += "empenho.naturezaDespesa.numero like '$item%'"; 
    } else {
      criterioFonte +=" or empenho.naturezaDespesa.numero like '$item%'"; 
    }    
  }
  criterioFonte += ")";
}

if(divida){    
  criterioFonte += " and divida.id in ($divida)"; 
}

if (marcador){
  criterioFonte += " and (";
  percorrer(marcador) {
    if(indice == 0){
      criterioFonte += "empenho.marcador.descricao like '$item%'"; 
    } else {
      criterioFonte +=" or empenho.marcador.descricao like '$item%'"; 
    }    
  }
  criterioFonte += ")";
}

// Configura o parâmetro opcional de organograma no filtro
if(organograma){
  criterioFonte += " and (";
  percorrer(organograma){
    if(p_organograma_aux != ""){p_organograma_aux += ","}
    p_organograma_aux += "'$item'"
  }
  
  fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
  camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
  criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"    
  
  //percorre a fonte de organogramas para identificar o numero formatado 
  percorrer(fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){ configOrganograma ->
    percorrer(organograma){
      if(configOrganograma.numero == item){
        numOrganograma = configOrganograma.numeroFormatadoReduzido;
        o =  Caracteres.substituir(numOrganograma,".", "");
        if(indice == 0){
          criterioFonte += "organograma.numero like '$o%'"; 
        } else {
          criterioFonte +=" or organograma.numero like '$o%'"; 
        }  
        parar();
      }
    }
  }
  criterioFonte += ")";
}  

valorEmpenhadoBruto = 0.0;
valorEmpenhadoAnulado = 0.0;
valorLiquidadoBruto = 0.0;
valorLiquidadoAnulado = 0.0;
valorBaixadoBruto = 0.0;
valorBaixadoAnulado = 0.0;
valorRetidoBruto = 0.0;
valorRetidoAnulado = 0.0;
valorPagoRestosPagarProcessados = 0.0;
valorPagoRestosPagarNaoProcessados = 0.0;
valorPagoAnuladoRestosPagarProcessados = 0.0;
valorPagoAnuladoRestosPagarNaoProcessados = 0.0;
valorAnulacaoEmpenho = 0.0;
saldoBaixado = 0.0;
saldoAnulado = 0.0;
saldoPagar = 0.0;
mapa = [:];
mapaFin = [:];
mapaAux = [:];

if(conta){
  //FONTE PARA PEGAR A CONTA BANCARIA DA BAIXA
  fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
  camposPag = "entidade.id,baixa(contaBancariaEntidade(id,conta(numero, digito, id))), empenho(id)";  
  
  //imprimir "conta: $conta";
  if(entidade) { 
    entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor("");
    criterioPagEmpenhos = "entidade.id in ($entidade)"; 
  }
  criterioPagEmpenhos+= " and baixa.contaBancariaEntidade.id in ($conta) and data <=$dataFim and data >= $dataIni";
  
  dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposPag, criterio: criterioPagEmpenhos).findAll{0 < 1};  
    }

ordenacaoFonte = "entidade.id asc, empenho.data asc, empenho.numero asc"

/*
switch(ordena){
case "EMPENHO": ordenacaoFonte = "entidade.id asc, empenho.data asc, empenho.numero asc"; break;
case "ELEMENTO": ordenacaoFonte = "entidade.id asc, empenho.naturezaDespesa.numero asc, empenho.data asc, empenho.numero asc"; break;
case "RECURSO": ordenacaoFonte = "entidade.id asc, recurso.numero, empenho.data asc, empenho.numero asc"; break;  
}*/


def range = utilitarios.rangeDate(dataIniNotForm,dataFimNotForm,5)

for(datas in range){
  def inicio = datas[0]
  def fim = datas[1]
  def novoCriterio = criterioFonte + " and dataMovimentacao >= $inicio and dataMovimentacao <= $fim"
  println novoCriterio
  percorrer(fonteMovimentoEmpenho.busca(campos:camposFonte,criterio:novoCriterio, ordenacao: ordenacaoFonte)){ emp -> 
    idEmpenho = emp.empenho.id;
    saldoBaixado = 0.0;
    saldoAnulado = 0.0;
    saldoPagar = 0.0;
    idEntidade = emp.entidade.id;
    nomeEntidade = emp.entidade.nome;
    numeroEmpenho = emp.empenho.numeroCadastro.numero;
    anoEmpenho = emp.empenho.exercicio.ano;
    tipoEmpenho = emp.empenho.tipo;
    especificacao = emp.empenho.especificacao;
    numProcesso = emp.empenho.processoAdministrativo.numeroProcesso?:"";
    anoProcesso = emp.empenho.processoAdministrativo.anoProcesso?:"";
    marcador  = emp.empenho?.marcadores?:"Sem Marcador"
    
    if(numProcesso){    
      proc = numProcesso+"/"+anoProcesso;
    }else{
      proc = "";
    }
    SF = emp.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento?:emp.empenho.contrato.numeroSolicitacaoFornecimento?:"";
    data = emp.empenho.data;
    numContaCredor = emp.empenho.contaBancariaCredor.conta.numero;
    digContaCredor = emp.empenho.contaBancariaCredor.conta.digito;
    if(digContaCredor){
      ContaCredor = numContaCredor+"-"+digContaCredor
    }else{
      ContaCredor = numContaCredor
    }
    numFuncao = emp.empenho.despesa.funcao.numero;
    numSubfuncao = emp.empenho.despesa.subfuncao.numero;
    numPrograma = emp.empenho.despesa.programa.numero;
    numFuncional = numFuncao+"."+numSubfuncao+"."+numPrograma;  
    numRecurso = utilitarios.formatarCampo(mascaraRecurso,emp.empenho.recursoVinculo.recurso.numero);
    numAcao = emp.empenho.despesa.acao.numero;
    numDespesa = emp.empenho.despesa.numero;
    numNaturezaDesp = emp.empenho.despesa.natureza.numero;
    numNaturezaEmp = emp.empenho.natureza.numero;
    //numNaturezaEmp = utilitarios.formatarCampo(mascaraNaturezaDespesa,emp.empenho.natureza.numero);
    idCredor = emp.empenho.credor.id;
    nomeCredor = emp.empenho.credor.nome;
    valorEmpenhadoBruto = emp.valorEmpenhadoBruto;
    valorEmpenhadoAnulado = emp.valorEmpenhadoAnulado;
    valorLiquidadoBruto = emp.valorLiquidadoBruto;
    valorLiquidadoAnulado = emp.valorLiquidadoAnulado;
    valorBaixadoBruto = emp.valorBaixadoBruto;
    valorBaixadoAnulado = emp.valorBaixadoAnulado;
    valorRetidoBruto = emp.valorRetidoBruto;
    valorRetidoAnulado = emp.valorRetidoAnulado;
    valorPagoRestosPagarProcessados = emp.valorPagoRestosPagarProcessados;
    valorPagoRestosPagarNaoProcessados = emp.valorPagoRestosPagarNaoProcessados;
    valorPagoAnuladoRestosPagarProcessados = emp.valorPagoAnuladoRestosPagarProcessados;
    valorPagoAnuladoRestosPagarNaoProcessados = emp.valorPagoAnuladoRestosPagarNaoProcessados;
    
    if(emp.tipoRegistro == "RESTO"){
      valorRetidoBruto = 0.0
      valorRetidoAnulado = 0.0;
    }
    
    saldoBaixado = (valorBaixadoBruto + valorPagoRestosPagarProcessados + valorPagoRestosPagarNaoProcessados + valorRetidoBruto);
    saldoAnulado = (valorBaixadoAnulado + valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarNaoProcessados + valorRetidoAnulado);
    saldoPagar = (valorEmpenhadoBruto - valorEmpenhadoAnulado) - (saldoBaixado - saldoAnulado);
    
    contaId = 0;
    if(conta){ contaId = dadosPagamentosEmpenhos.find{k -> k.empenho.id == idEmpenho}?.baixa?.contaBancariaEntidade?.id?:0}
    
    grupo = [
      idEntidade: idEntidade,
      numeroEmpenho: numeroEmpenho,
      idEmpenho: idEmpenho,
      anoEmpenho: anoEmpenho,
      contaId: contaId
    ];
    
    if(mapa[grupo]) {
      mapa[grupo] << [
        valorEmpenhadoBruto: mapa[grupo].valorEmpenhadoBruto + valorEmpenhadoBruto,
        valorEmpenhadoAnulado: mapa[grupo].valorEmpenhadoAnulado + valorEmpenhadoAnulado,
        valorLiquidadoBruto: mapa[grupo].valorLiquidadoBruto + valorLiquidadoBruto,
        valorLiquidadoAnulado: mapa[grupo].valorLiquidadoAnulado + valorLiquidadoAnulado,
        valorBaixadoBruto: mapa[grupo].valorBaixadoBruto + valorBaixadoBruto,
        valorBaixadoAnulado: mapa[grupo].valorBaixadoAnulado + valorBaixadoAnulado,
        valorRetidoBruto: mapa[grupo].valorRetidoBruto + valorRetidoBruto,
        valorRetidoAnulado: mapa[grupo].valorRetidoAnulado + valorRetidoAnulado,
        valorPagoRestosPagarProcessados: mapa[grupo].valorPagoRestosPagarProcessados + valorPagoRestosPagarProcessados,
        valorPagoRestosPagarNaoProcessados: mapa[grupo].valorPagoRestosPagarNaoProcessados + valorPagoRestosPagarNaoProcessados,
        valorPagoAnuladoRestosPagarProcessados: mapa[grupo].valorPagoAnuladoRestosPagarProcessados + valorPagoAnuladoRestosPagarProcessados,
        valorPagoAnuladoRestosPagarNaoProcessados: mapa[grupo].valorPagoAnuladoRestosPagarNaoProcessados + valorPagoAnuladoRestosPagarNaoProcessados,
        saldoBaixado: mapa[grupo].saldoBaixado + saldoBaixado,
        saldoAnulado: mapa[grupo].saldoAnulado + saldoAnulado,
        saldoPagar: mapa[grupo].saldoPagar + saldoPagar
      ];
    } else {
      mapa[grupo] = [
        idEntidade: idEntidade,
        nomeEntidade: nomeEntidade,
        numeroEmpenho: numeroEmpenho,
        anoEmpenho: anoEmpenho,
        tipoEmpenho: tipoEmpenho,
        especificacao: especificacao,
        numProcesso: numProcesso,
        anoProcesso: anoProcesso,
        proc: proc,
        SF: SF,
        data : data,
        numContaCredor : numContaCredor,
        digContaCredor : digContaCredor,
        ContaCredor: ContaCredor,
        contaId: contaId,
        numFuncao : numFuncao,
        numSubfuncao : numSubfuncao,
        numPrograma : numPrograma,
        numFuncional: numFuncional,
        numRecurso : numRecurso,
        numAcao : numAcao,
        numDespesa : numDespesa,
        numNaturezaDesp : numNaturezaDesp,
        numNaturezaEmp : numNaturezaEmp,
        idCredor : idCredor,
        idEmpenho : idEmpenho,
        nomeCredor : nomeCredor,
        valorEmpenhadoBruto : valorEmpenhadoBruto,
        valorEmpenhadoAnulado : valorEmpenhadoAnulado,
        valorLiquidadoBruto : valorLiquidadoBruto,
        valorLiquidadoAnulado : valorLiquidadoAnulado,
        valorBaixadoBruto : valorBaixadoBruto,
        valorBaixadoAnulado : valorBaixadoAnulado,
        valorRetidoBruto : valorRetidoBruto,
        valorRetidoAnulado : valorRetidoAnulado,
        valorPagoRestosPagarProcessados : valorPagoRestosPagarProcessados,
        valorPagoRestosPagarNaoProcessados : valorPagoRestosPagarNaoProcessados,
        valorPagoAnuladoRestosPagarProcessados : valorPagoAnuladoRestosPagarProcessados,
        valorPagoAnuladoRestosPagarNaoProcessados : valorPagoAnuladoRestosPagarNaoProcessados,
        saldoBaixado : saldoBaixado,
        saldoAnulado : saldoAnulado,
        saldoPagar  : saldoPagar,
        marcador : marcador
      ];    
    }  
  }//percorrer
}

if(conta){
  mapaAux = mapa.findAll{a -> a.key.get("contaId") != 0};
    }else{
  mapaAux = mapa;
}

switch(emitirPor){
  case "EMPENHO":
  mapaFin = mapaAux;
  break;  
  case "PAGOS":
  mapaFin = mapaAux.findAll{a -> a.value.get("saldoPagar") == 0}; 
    break;
  case "PAGAR":
  mapaFin = mapaAux.findAll{a -> a.value.get("saldoPagar") != 0}; 
    break;
}  

mapaFin.each { k, v ->
  percorrer(v.marcador.dividir(~/,/)){
    fonte.inserirLinha([
      idEntidade : k.idEntidade,
      nomeEntidade : v.nomeEntidade,
      numeroEmpenho : k.numeroEmpenho,
      anoEmpenho : k.anoEmpenho,
      tipoEmpenho : v.tipoEmpenho,
      especificacao : v.especificacao,
      numProcesso: v.numProcesso,
      anoProcesso: v.anoProcesso,
      proc : v.proc,
      SF: v.SF,
      data : v.data,
      numContaCredor : v.numContaCredor,
      digContaCredor : v.digContaCredor,
      ContaCredor: v.ContaCredor,
      numFuncao : v.numFuncao,
      numSubfuncao : v.numSubfuncao,
      numPrograma : v.numPrograma,
      numFuncional: v.numFuncional,
      numRecurso : v.numRecurso,
      numAcao : v.numAcao,
      numDespesa : v.numDespesa,
      numNaturezaDesp : v.numNaturezaDesp,
      numNaturezaEmp : v.numNaturezaEmp,
      idCredor : v.idCredor,
      idEmpenho : k.idEmpenho,
      nomeCredor : v.nomeCredor,
      valorEmpenhadoBruto : v.valorEmpenhadoBruto,
      valorEmpenhadoAnulado : v.valorEmpenhadoAnulado,
      valorLiquidadoBruto : v.valorLiquidadoBruto,
      valorLiquidadoAnulado : v.valorLiquidadoAnulado,
      valorBaixadoBruto : v.valorBaixadoBruto,
      valorBaixadoAnulado : v.valorBaixadoAnulado,
      valorRetidoBruto : v.valorRetidoBruto,
      valorRetidoAnulado : v.valorRetidoAnulado,
      valorPagoRestosPagarProcessados : v.valorPagoRestosPagarProcessados,
      valorPagoRestosPagarNaoProcessados : v.valorPagoRestosPagarNaoProcessados,
      valorPagoAnuladoRestosPagarProcessados : v.valorPagoAnuladoRestosPagarProcessados,
      valorPagoAnuladoRestosPagarNaoProcessados : v.valorPagoAnuladoRestosPagarNaoProcessados,
      valorAnulacaoEmpenho : v.valorAnulacaoEmpenho,
      saldoBaixado : v.saldoBaixado,
      saldoAnulado : v.saldoAnulado,
      saldoPagar : v.saldoPagar,
      marcador : item
    ]); // finaliza a inserção das linhas
  }
}

// retornar fonte de dados
retornar fonte
