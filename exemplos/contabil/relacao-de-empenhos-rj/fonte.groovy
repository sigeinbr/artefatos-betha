//Editado por José Vitor - 07/03/2019 - Adicionando Critério por data de movimentação dentro do período.
//Editado por Gabriel José - 14/06/2019 - Alterado para Relação de Empenhos, contendo também os restos a pagar (CI-65544 e CI-65547)
//Editado por José Vitor - 25/06/2019 - Criação de agrupadores - CI-65935
//Editado por José Vitor - 31/07/2019 - Adicionar numero da divida - CI-67247
//Editado por José Vitor - 06/09/2019 - Ajustando valor retido, baixa e pago
//Editado por Gabriel Teixeira - 22/04/2022 - ajustando parâmetro de organograma - DEV-231
//Editado por Pedro Correa - 17/04/2025 - adicionado parâmetros de Identificador, processo administrativo, contrato e adicionado tabela de resumo de valores por fonte de recurso - com base no ticket 47394
//Editado por Pedro Correa - 12/08/2025 - adicionado o campo de número de processo do SEI conforme pedido pelo ticket 53844
//Editado por Pedro Correa - 14/05/2026 - trocado SE por IF dentro findAll, já que SE não funciona dentro de findAll
//Editado por Pedro Correa - 02/07/2026 - alterado os filtros por recurso, programa, ação, função, subfunção e organograma para não receber um id do parâmetro, mas sim uma lista de números

utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  numeroDivida : Esquema.caracter,
  credorDivida : Esquema.caracter,
  identificador : Esquema.caracter,
  nomeCredor : Esquema.caracter,
  cpfCnpjCredor : Esquema.caracter,
  numeroEmpenho : Esquema.caracter,
  anoEmpenho : Esquema.caracter,
  numeroProcesso : Esquema.caracter,
  dataEmpenho : Esquema.caracter,
  numeroDotacao : Esquema.caracter,
  especificacao : Esquema.caracter,
  tipo : Esquema.caracter,
  
  valorEmitido : Esquema.numero,
  valorAnulado : Esquema.numero,
  valorEmpenhado : Esquema.numero,
  valorLiquidado : Esquema.numero,
  valorALiquidar : Esquema.numero,
  valorRetido : Esquema.numero,
  valorBaixa : Esquema.numero,
  valorPago : Esquema.numero,
  valorLiquidadoAPagar : Esquema.numero,
  valorEmpenhadoAPagar : Esquema.numero,
  
  /*agrupadores*/
  agrupador0 : Esquema.caracter,
  agrupador1 : Esquema.caracter,
  agrupador2 : Esquema.caracter,
  agrupador3 : Esquema.caracter,
  
  descAgrupador0 : Esquema.caracter,
  descAgrupador1 : Esquema.caracter,
  descAgrupador2 : Esquema.caracter,
  descAgrupador3 : Esquema.caracter,
  entidade : Esquema.caracter,
  
  dataReferencia : Esquema.caracter,
  
  quadroResumido : Esquema.lista(
    Esquema.objeto([
      numeroRecurso : Esquema.caracter,
      emitido : Esquema.numero,
      anulado : Esquema.numero,
      liquidado : Esquema.numero,
      pago : Esquema.numero
    ])
  )
]

fonte = Dados.dinamico.v2.novo(esquema);

/*TRAZER PARAMETROS*/
idEmpenho = parametros.idEmpenho.selecionados.valor
idEmpenho = ("" + idEmpenho).expressao(~/[\[\]]/).substituirPor("");
ano = 0;
data_ini = parametros.data_ini.valor;
data_fim = parametros.data_fim.valor;
data_mov = parametros.data_mov.valor;
imprimir "Agrupador: $parametros.agrupador.valor";
se(parametros.agrupador.valor == nulo){
  agrupador = ['T'];
}senao{
  agrupador = (""+parametros.agrupador.valor?:"").dividir(~/\,/);
}
exibicao = parametros.exibicao.valor;
imprimir "id: $idEmpenho data_ini: $data_ini data_fim: $data_fim"
se(idEmpenho == "0"){
  se(data_ini != nulo){
    data_ini = data_ini.formatar("yyyy-MM-dd");
  } senao {
    data_ini = Datas.hoje().formatar("yyyy-MM-dd");
  }
  se(data_fim != nulo){
    data_fim = data_fim.formatar("yyyy-MM-dd");
  } senao{
    data_fim = Datas.hoje().formatar("yyyy-MM-dd");
  }
  se(data_mov != nulo){
    exercicio = data_mov.formatar("yyyy");
    dataRef = data_mov.formatar("dd/MM/yyyy");
    data_mov = data_mov.formatar("yyyy-MM-dd");
  } senao{
    exercicio = Datas.hoje().formatar("yyyy");
    dataRef = Datas.hoje().formatar("dd/MM/yyyy");
    data_mov = Datas.hoje().formatar("yyyy-MM-dd");
  }
} senao{
  exercicio = Datas.hoje().formatar("yyyy");
  dataRef = Datas.hoje().formatar("dd/MM/yyyy");
}
recursos = parametros.recursos?.selecionados?.valor?:[];
entidade = parametros.entidade?.valor?:"";
numero_empenho = parametros.numero_empenho?.valor?:"";
despesa = parametros.despesa?.valor?:"";
programas = parametros.programas?.selecionados?.valor?:[]
acoes = parametros.acoes?.selecionados?.valor?:[]
credor = parametros.credor?.valor?:"";
elemento = parametros.elementos?.valor?:"";
funcoes = parametros.funcoes?.selecionados?.valor?:[]
subfuncoes = parametros.subfuncoes?.selecionados?.valor?:[]
organogramas = parametros.organogramas?.selecionados?.valor?:[]
tipos  = parametros.tipos.selecionados.valor
p_identificador = parametros.identificador?.selecionados?.valor?:null
p_anoProcesso = parametros.anoProcesso?.valor?:null
p_numeroProcesso = parametros.numeroProcesso?.valor?:null
p_processoSEI = parametros.processoSEI?.valor?:null
p_contratos = parametros.p_contratos?.selecionados?:null

//recursos = (""+recursos).expressao(~/[\[\]]/).substituirPor("")
recursos = recursos.join("','")
entidade = (""+entidade).expressao(~/[\[\]]/).substituirPor("")
numero_empenho = (""+numero_empenho).expressao(~/[\[\]]/).substituirPor("")
despesa = (""+despesa).expressao(~/[\[\]]/).substituirPor("")
//programas = (""+programas).expressao(~/[\[\]]/).substituirPor("")
programas = programas.join(',')
//acoes = (""+acoes).expressao(~/[\[\]]/).substituirPor("")
acoes = acoes.join("','")
credor =("" + credor).expressao(~/[\[\]]/).substituirPor("")
//elemento = (""+elemento).expressao(~/[\[\]]/).substituirPor("")
//funcoes = (""+funcoes).expressao(~/[\[\]]/).substituirPor("")
funcoes = funcoes.join(',')
//subfuncoes = (""+subfuncoes).expressao(~/[\[\]]/).substituirPor("")
subfuncoes = subfuncoes.join(',')
//organogramas = (""+organogramas).expressao(~/[\[\]]/).substituirPor("")
imprimir "org: ${parametros.organogramas?.selecionados?.valor?:""}"
organogramas = organogramas.join("','")
//tipos = "" +tipos).expressao(~/[\[\]]/).substituirPor("")
tipos = tipos.collect{"'$it'"}.join(",")


imprimir "recursos: $recursos"
imprimir "entidade: $entidade"
imprimir "numero_empenho: $numero_empenho"
imprimir "despesa: $despesa"
imprimir "programas: $programas"
imprimir "acoes: $acoes"
imprimir "credor: $credor"
imprimir "elemento: $elemento"
imprimir "funcoes: $funcoes"
imprimir "subfuncoes: $subfuncoes"
imprimir "organogramas: $organogramas"
imprimir "tipos: $tipos"

configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"}
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

/*BUSCAR EMPENHOS*/
empenhos = Dados.contabilidade.v1.empenhos;
se(idEmpenho != "0"){ //Empenhos
  criterioEmps = " id in ($idEmpenho) "; 
}senao{
  criterioEmps = "";
  se(data_ini != nulo && data_fim != nulo){ criterioEmps += "data >= $data_ini and data <= $data_fim"; }
  se(recursos != ""){ criterioEmps += " and recursoVinculo.recurso.numero in ('$recursos')"; }
  se(entidade != ""){ criterioEmps += " and entidade.id in ($entidade)"; }
  se(numero_empenho != ""){ criterioEmps += " and numero in ($numero_empenho)"; }
  se(despesa != ""){ criterioEmps += " and despesa.numero in ($despesa)";}
  se(programas != ""){ criterioEmps += " and despesa.programa.numero in ($programas)"; }
  se(acoes != ""){ criterioEmps += " and despesa.acao.numero in ('$acoes')"; }
  se(credor != ""){ criterioEmps += " and credor.id in ($credor)"; }
  se(elemento != ""){ criterioEmps += " and natureza.numero like '$elemento%'"; }
  se(funcoes != ""){ criterioEmps += " and despesa.funcao.numero in ($funcoes)"; }
  se(subfuncoes != ""){ criterioEmps += " and despesa.subfuncao.numero in ($subfuncoes)"; }
  se(organogramas != ""){ criterioEmps += " and despesa.organograma.numero in ('$organogramas')"; }
  se(tipos != ""){ criterioEmps += " and tipo in ($tipos)"; }
  //se(p_anoProcesso?:false){ criterioEmps += " and processoAdministrativo.anoProcesso = $p_anoProcesso"; }
  //se(p_numeroProcesso?:false){ criterioEmps += " and processoAdministrativo.numero = $p_numeroProcesso"; }
}

camposEmps = "id, entidade.id, identificador, camposAdicionais.padrao(processo_desp, ano_processo_desp, processo_desp_SEI), processoAdministrativo.contrato(anoContratacao,numeroContratacao), contrato(anoContratacao,numeroContratacao)"
emp = empenhos.busca(campos:camposEmps, criterio:criterioEmps, ordenacao: "exercicio.ano, numeroCadastro.numero");
mapaCamposAdicionais = [:];

// filtrando por contrato caso o parâmetro de contrato estiver preenchido
se(p_contratos?:false){
  p_contratos.each{ contr ->
    checagemContrato = "$contr".split("/");
    
    imprimir "checagemContrato: $checagemContrato"
    
    se(checagemContrato.size() != 2 || Numeros.ehNumero(checagemContrato[0]) == false || Numeros.ehNumero(checagemContrato[1]) == false){
      suspender("O contrato '$it' não foi informado corretamente no parâmetro, você deve informar número/ano")
    }
  }
  
  emp = emp.findAll{
    numContrato_fonte = it.processoAdministrativo?.contrato?.numeroContratacao?:(it.contrato?.numeroContratacao?:"");
      anoContrato_fonte = it.processoAdministrativo?.contrato?.anoContratacao?:(it.contrato?.anoContratacao?:"");
        
        numeroContrato = ("$numContrato_fonte".size() == 1 ? "0$numContrato_fonte" : numContrato_fonte);    
    return ("$numeroContrato/$anoContrato_fonte" in p_contratos.collect{"$it"})
  }
}

se(p_identificador?:false){
  emp = emp.findAll{it.identificador in p_identificador}
}

percorrer(emp) { 
  processo_desp = item.camposAdicionais?.padrao?.processo_desp?:"";
  ano_processo_desp = item.camposAdicionais?.padrao?.ano_processo_desp?:"";
  processo_desp_SEI = item.camposAdicionais?.padrao?.processo_desp_SEI?:"";
  
  chaveCamposAdicionais = [
    entidade : item.entidade.id,
    id : item.id
  ]
  mapaCamposAdicionais[chaveCamposAdicionais] = [
    processo_desp : processo_desp,
    ano_processo_desp : ano_processo_desp,
    processo_desp_SEI : processo_desp_SEI
  ]
}
somavalor = 0;
/*FONTE DE MOVIMENTAÇÕES*/
se(idEmpenho != "0"){ //fonteEmpenhos /movimentacaoContabilEmpenho
  criterioEmpenho = " empenho.id in ($idEmpenho) ";  
}senao{
  criterioEmpenho = "";
  se(data_ini != "" && data_fim != ""){ criterioEmpenho += "empenho.data >= $data_ini and empenho.data <= $data_fim"; }
  se(data_mov != ""){ criterioEmpenho += " and dataMovimentacao <= $data_mov"; }
  se(recursos != ""){ criterioEmpenho += " and recurso.numero in ('$recurso')"; }
  se(entidade != ""){ criterioEmpenho += " and entidade.id in ($entidade)"; }
  se(numero_empenho != ""){ criterioEmpenho += " and empenho.numero in ($numero_empenho)"; }
  se(despesa != ""){ criterioEmpenho += " and empenho.naturezaDespesa.id in ($despesa)";}
  se(programas != ""){ criterioEmpenho += " and programa.id in ($programas)"; }
  se(acoes != ""){ criterioEmpenho += " and acao.numero in ('$acoes')"; }
  se(credor != ""){ criterioEmpenho += " and credor.id in ($credor)"; }
  se(elemento != ""){ criterioEmpenho += " and empenho.naturezaDespesa.numero like '$elemento%'"; }
  se(funcoes != ""){ criterioEmpenho += " and funcao.numero in ($funcoes)"; }
  se(subfuncoes != ""){ criterioEmpenho += " and subfuncao.numero in ($subfuncoes)"; }
  se(organogramas != ""){ criterioEmpenho += " and organograma.numero in ('$organogramas')"; }
  se(exercicio != ""){ criterioEmpenho += " and exercicio.ano = $exercicio"; }
  se(tipos != ""){ criterioEmpenho += " and empenho.tipo in ($tipos)"; }
  se(p_identificador?:false){ criterioEmpenho += " and empenho.identificador in ('${p_identificador.join("','")}')"; }
  //se(p_anoProcesso?:false){ criterioEmpenho += " and processoAdministrativo.anoProcesso = $p_anoProcesso"; }
  //se(p_numeroProcesso?:false){ criterioEmpenho += " and processoAdministrativo.numero = $p_numeroProcesso"; }
}

camposEmpenho = "exercicio.ano, dataMovimentacao, entidade(id,nome), empenho(identificador, especificacao, tipo, id, numeroCadastro.numero, exercicio.ano, credor(nome, tipo, credorJuridica.pessoaJuridica.cnpj,credorFisica.pessoaFisica.cpf), data),";
camposEmpenho += "valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, ";
camposEmpenho += "valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado, ";
camposEmpenho += "empenho.camposAdicionais.padrao(processo_desp, ano_processo_desp, processo_desp_SEI),";
camposEmpenho += "empenho(natureza(numero,descricao), despesa(natureza(numero, descricao), organograma(numero, descricao), funcao.numero, subfuncao.numero, subfuncao.descricao, programa.numero, acao(numero, descricao)),recursoVinculo.recurso(numero, descricao))";
camposEmpenho += ", valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados";
camposEmpenho += ", empenho.divida(credor.nome, numero), empenho(processoAdministrativo.contrato(numeroContratacao,anoContratacao),contrato(numeroContratacao,anoContratacao))";

ordenacaoEmpenho = "entidade.id";
imprimir "Agrupador: $agrupador";
percorrer(agrupador){
  se(item == "O") { 
    ordenacaoEmpenho += ", organograma.numero"; 
  }
  se(item == "R") { 
    ordenacaoEmpenho += ", recurso.numero"; 
  }
  se(item == "A") { 
    ordenacaoEmpenho += ", acao.numero"; 
  }
  se(item == "C") { 
    ordenacaoEmpenho += ", credor.nome"; 
  }
  se(item == "AP") { 
    ordenacaoEmpenho += ", empenho.exercicio"; 
  }
  se(item == "ND") { 
    ordenacaoEmpenho += ", naturezaDespesa.numero"; 
  }
  se(item == "NE") { 
    ordenacaoEmpenho += ", naturezaDespesa.numero"; 
  }
}
ordenacaoEmpenho += ", empenho.exercicio, empenho.numero, empenho.data";
imprimir "Ordenação: $ordenacaoEmpenho";

fonteEmpenhos = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
fonteEmpenhos = fonteEmpenhos.busca(campos:camposEmpenho, criterio: criterioEmpenho, ordenacao:ordenacaoEmpenho);
mapaEmpenho = [:];

//filtrando por contrato caso o parâmetro de contrato estiver preenchido
se(p_contratos?:false){
  fonteEmpenhos = fonteEmpenhos.findAll{
    numContrato_fonte = it.empenho?.processoAdministrativo?.contrato?.numeroContratacao?:(it.empenho?.contrato?.numeroContratacao?:"");
      anoContrato_fonte = it.empenho?.processoAdministrativo?.contrato?.anoContratacao?:(it.empenho?.contrato?.anoContratacao?:"");
        numeroContrato = "$numContrato_fonte".size() == 1 ? "0$numContrato_fonte" : numContrato_fonte;
    
    imprimir "fonteEmpenhos: a $numeroContrato/$anoContrato_fonte";
    return ("$numeroContrato/$anoContrato_fonte" in p_contratos.collect{"$it"})
  }
}

imprimir "criterioEmpenho: $criterioEmpenho"

/* PERCORRER FONTE */
percorrer(fonteEmpenhos) { e ->
  imprimir "aqui: $e.empenho.despesa.organograma.numero"
  
  chaveDA = [entidade: e.entidade.id, id :e.empenho.id]
  anoprocesso = mapaCamposAdicionais[chaveDA]?.ano_processo_desp?:"";
  numeroProcesso = mapaCamposAdicionais[chaveDA]?.processo_desp?:"";
  numeroProcessoSEI = mapaCamposAdicionais[chaveDA]?.processo_desp_SEI?:""
  
  //filtrando por processo
  se((p_anoProcesso?:false) && "$anoprocesso" != ("$p_anoProcesso".replace(" ",""))){
    continuar()
  }
  se((p_numeroProcesso?:false) && "$numeroProcesso" != ("$p_numeroProcesso".replace(" ",""))){
    continuar()
  }
  
  se((p_processoSEI?:false) && "$numeroProcessoSEI" != ("$p_processoSEI".replace(" ",""))){
    continuar()
  }
  
  numeroProcesso += "/"+ (""+anoprocesso).direita(2);
  numeroProcesso = numeroProcessoSEI ?: numeroProcesso
  numeroDivida = e.empenho.divida.numero;
  credorDivida = e.empenho.divida.credor.nome;
  identificador = e.empenho.identificador;
  nomeCredor = e.empenho.credor.nome;
  cpfCnpjCredor =  e.empenho.credor.tipo=='FISICA'?e.empenho.credor.credorFisica.pessoaFisica.cpf:e.empenho.credor.credorJuridica.pessoaJuridica.cnpj;
  numeroEmpenho = e.empenho.numeroCadastro.numero;
  anoEmpenho = (""+e.empenho.exercicio.ano).direita(2);
  dataEmpenho = e.empenho.data.formatar("dd/MM/yy");
  
  emitidoBruto = e.valorEmpenhadoBruto?:0.0;
  emitidoBruto +=  e.valorInscritoRestosPagarNaoProcessados?:0.0
  emitidoBruto += e.valorInscritoRestosPagarProcessados?:0.0;
  
  emitidoAnulado = e.valorEmpenhadoAnulado?:0.0;
  emitidoAnulado += e.valorCanceladoRestosPagarNaoProcessados?:0.0;
  emitidoAnulado += e.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao?:0.0;
  emitidoAnulado += e.valorCanceladoRestosPagarProcessados?:0.0;
  
  liquidadoBruto = e.valorLiquidadoBruto?:0.0;
  liquidadoBruto += e.valorInscritoRestosPagarProcessados?:0.0;
  
  liquidadoAnulado = e.valorLiquidadoAnulado?:0.0;
  liquidadoAnulado += e.valorCanceladoRestosPagarProcessados?:0.0;
  
  baixadoBruto = e.valorBaixadoBruto?:0.0 + e.valorPagoRestosPagarNaoProcessados?:0.0;
  baixadoBruto+= e.valorPagoRestosPagarProcessados?:0.0;
  
  baixadoAnulado = e.valorBaixadoAnulado?:0.0;
  baixadoAnulado+= e.valorPagoAnuladoRestosPagarNaoProcessados?:0.0;
  baixadoAnulado+= e.valorPagoAnuladoRestosPagarProcessados?:0.0;
  
  retidoBruto = e.valorRetidoBruto?:0.0;
  retidoAnulado = e.valorRetidoAnulado?:0.0;
  
  emitido = emitidoBruto;
  anulado = emitidoAnulado;
  empenhado = emitido - anulado;
  liquidado = liquidadoBruto - liquidadoAnulado;
  aLiquidar = empenhado - liquidado;
  retido = retidoBruto - retidoAnulado;
  baixa = baixadoBruto - baixadoAnulado;
  se (e.exercicio.ano > e.empenho.exercicio.ano){
    baixa = baixa - retido;
  }
  pago = retido + baixa;
  liquidadoAPagar = liquidado - pago;
  empenhadoAPagar = empenhado - pago;
  
  organograma = utilitarios.formatarCampo(mascaraOrganograma, (""+e.empenho.despesa.organograma.numero));
  natureza = "0.0.00.00.00.00.00.00";
  se((""+e.empenho.natureza.numero).tamanho > 0){
    natureza = (""+e.empenho.natureza.numero);
    natureza = Caracteres.subTexto(natureza,0,1) + "." + 
      Caracteres.subTexto(natureza,1,1) + "." + 
      Caracteres.subTexto(natureza,2,2) + "." + 
      Caracteres.subTexto(natureza,4,2) + "." + 
      Caracteres.subTexto(natureza,6,2) + "." + 
      Caracteres.subTexto(natureza,8,2) + "." + 
      Caracteres.subTexto(natureza,10,2) + "." + 
      Caracteres.subTexto(natureza,12,2)
  }
  recurso = utilitarios.formatarCampo(mascaraRecurso,(""+e.empenho.recursoVinculo.recurso.numero));
  
  funcao = ("00"+e.empenho.despesa.funcao.numero).direita(2);
  subfuncao = ("000" + e.empenho.despesa.subfuncao.numero).direita(3);
  programa = ("0000"+e.empenho.despesa.programa.numero).direita(4);
  acao= (""+e.empenho.despesa.acao.numero).subTexto(0,1) + "." + (""+e.empenho.despesa.acao.numero).subTexto(1,3);
  
  numeroDotacao = "$organograma.$funcao.$subfuncao.$programa.$acao.$natureza.$recurso";
  entidade = e.entidade.nome;
  
  /*INICIO AGRUPADORES */
  valores = [0,1,2,3]
  percorrer(valores){
    cpfCnpjCredor = e.empenho.credor.tipo=='FISICA'?e.empenho.credor.credorFisica.pessoaFisica.cpf:e.empenho.credor.credorJuridica.pessoaJuridica.cnpj
    se(e.empenho.identificador == "DIVIDA"){
      agrupadorCredor = "$e.empenho.divida.numero - $e.empenho.divida.credor.nome - $cpfCnpjCredor";
    }senao{
      agrupadorCredor = e.empenho.credor.nome +" - "+cpfCnpjCredor;
    }
    se(agrupador[item] == "O") { descAgrupador =  "Organograma"; valorAgrupador = e.empenho.despesa.organograma.numero + " - " + e.empenho.despesa.organograma.descricao; }
    se(agrupador[item] == "R") { descAgrupador =  "Recurso"; valorAgrupador = e.empenho.recursoVinculo.recurso.numero + " - " + e.empenho.recursoVinculo.recurso.descricao; }
    se(agrupador[item] == "A") { descAgrupador =  "Ação" ; valorAgrupador = e.empenho.despesa.acao.numero + " - " + e.empenho.despesa.acao.descricao;}
    se(agrupador[item] == "C") { descAgrupador =  "Credor"; valorAgrupador =  agrupadorCredor}
    se(agrupador[item] == "P") { descAgrupador =  "Processo"; valorAgrupador = numeroProcesso }
    se(agrupador[item] == "AP") { descAgrupador =  "Ano"; valorAgrupador = e.empenho.exercicio.ano }
    se(agrupador[item] == "ND") { descAgrupador =  "Natureza da Despesa"; valorAgrupador = e.empenho.despesa.natureza.numero + " - " + e.empenho.despesa.natureza.descricao; }
    se(agrupador[item] == "NE") { descAgrupador =  "Natureza da Despesa do Empenho"; valorAgrupador = e.empenho.natureza.numero + " - " + e.empenho.natureza.descricao; }
    se(agrupador[item] == "F") { descAgrupador =  "Funcional"; valorAgrupador = e.empenho.despesa.funcao.numero + "." + e.empenho.despesa.subfuncao.numero + " - " + e.empenho.despesa.subfuncao.descricao; }
    se(agrupador[item] == "T") { descAgrupador =  ""; valorAgrupador = ""; }
    
    se(item == 0){ descAgrupador0 = descAgrupador; agrupador0 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
    se(item == 1){ descAgrupador1 = descAgrupador; agrupador1 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
    se(item == 2){ descAgrupador2 = descAgrupador; agrupador2 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
    se(item == 3){ descAgrupador3 = descAgrupador; agrupador3 = valorAgrupador; valorAgrupador = ""; descAgrupador = "";}
  }
  /*FIM AGRUPADORES */
  chaveEmpenho = [ entidade:e.entidade.id, id : numeroEmpenho, anoEmpenho: anoEmpenho];
  
  se(mapaEmpenho[chaveEmpenho]){
    mapaEmpenho[chaveEmpenho].valorEmitido += emitido;
    mapaEmpenho[chaveEmpenho].valorAnulado += anulado;
    mapaEmpenho[chaveEmpenho].valorEmpenhado += empenhado;
    mapaEmpenho[chaveEmpenho].valorLiquidado += liquidado;
    mapaEmpenho[chaveEmpenho].valorALiquidar += aLiquidar;
    mapaEmpenho[chaveEmpenho].valorRetido += retido;
    mapaEmpenho[chaveEmpenho].valorBaixa += baixa;
    mapaEmpenho[chaveEmpenho].valorPago += pago;
    mapaEmpenho[chaveEmpenho].valorLiquidadoAPagar += liquidadoAPagar;
    mapaEmpenho[chaveEmpenho].valorEmpenhadoAPagar += empenhadoAPagar;
  } senao{
    mapaEmpenho[chaveEmpenho] = [
      numeroDivida: numeroDivida,
      credorDivida: credorDivida,
      identificador: identificador,
      nomeCredor : nomeCredor,
      cpfCnpjCredor : cpfCnpjCredor,
      numeroEmpenho : numeroEmpenho,
      anoEmpenho : anoEmpenho,
      numeroProcesso : numeroProcesso,
      dataEmpenho : dataEmpenho,
      numeroDotacao : numeroDotacao,
      recurso : recurso,
      especificacao : e.empenho.especificacao,
      tipo : e.empenho.tipo.esquerda(1),
      
      valorEmitido : emitido,
      valorAnulado : anulado,
      valorEmpenhado : empenhado,
      valorLiquidado : liquidado,
      valorALiquidar : aLiquidar,
      valorRetido : retido,
      valorBaixa : baixa,
      valorPago : pago,
      valorLiquidadoAPagar : liquidadoAPagar,
      valorEmpenhadoAPagar : empenhadoAPagar,
      
      agrupador0: agrupador0,
      agrupador1: agrupador1,
      agrupador2: agrupador2,
      agrupador3: agrupador3,
      
      descAgrupador0 : descAgrupador0,
      descAgrupador1 : descAgrupador1,
      descAgrupador2 : descAgrupador2,
      descAgrupador3 : descAgrupador3,
      entidade: entidade
    ]
  }
}

//Montando quadro resumido por recurso
quadroResumido = mapaEmpenho.collect{it.value}
quadroResumido = quadroResumido.findAll{
  ehValido = true;
  if(exibicao == "L"){
    if(it.valorALiquidar == 0){
      ehValido = false;
    }
  }
  if(exibicao == "P"){
    if(it.valorEmpenhadoAPagar == 0){
      ehValido = false;
    }
  }
  
  return ehValido;
}
quadroResumido = quadroResumido.groupBy{it.recurso}.collect{[
  numeroRecurso : it.key,
  emitido : it.value.sum{a -> a.valorEmitido},
  anulado : it.value.sum{a -> a.valorAnulado},
  liquidado : it.value.sum{a -> a.valorLiquidado},
  pago : it.value.sum{a -> a.valorPago}
]}

// alimentando o relatório
mapaEmpenho.each(){ k, v ->
  ehValido = true;
  se(exibicao == "L"){
    se(v.valorALiquidar == 0){
      ehValido = false;
    }
  }
  se(exibicao == "P"){
    se(v.valorEmpenhadoAPagar == 0){
      ehValido = false;
    }
  }
  se(ehValido){
    linha=[
      numeroDivida: v.numeroDivida,
      credorDivida: v.credorDivida,
      identificador: v.identificador,
      nomeCredor : v.nomeCredor,
      cpfCnpjCredor: v.cpfCnpjCredor,
      numeroEmpenho : v.numeroEmpenho,
      anoEmpenho : v.anoEmpenho,
      numeroProcesso : v.numeroProcesso,
      dataEmpenho : v.dataEmpenho,
      numeroDotacao : v.numeroDotacao,
      especificacao : v.especificacao,
      tipo : v.tipo,
      valorEmitido : v.valorEmitido,
      valorAnulado : v.valorAnulado,
      valorEmpenhado : v.valorEmpenhado,
      valorLiquidado : v.valorLiquidado,
      valorALiquidar : v.valorALiquidar,
      valorRetido : v.valorRetido,
      valorBaixa : v.valorBaixa,
      valorPago : v.valorPago,
      valorLiquidadoAPagar : v.valorLiquidadoAPagar,
      valorEmpenhadoAPagar : v.valorEmpenhadoAPagar,
      agrupador0: v.agrupador0,
      agrupador1: v.agrupador1,
      agrupador2: v.agrupador2,
      agrupador3: v.agrupador3,
      
      descAgrupador0 : v.descAgrupador0,
      descAgrupador1 : v.descAgrupador1,
      descAgrupador2 : v.descAgrupador2,
      descAgrupador3 : v.descAgrupador3,
      entidade: v.entidade,
      
      dataReferencia : dataRef,
      
      quadroResumido : quadroResumido
    ]
    imprimir linha
    fonte.inserirLinha(linha);
  }
}

retornar fonte;