utilitarios = Scripts.utilitarios_contabil_cloud.importar();
/*MONTAR ESQUEMA*/

esquema = [
  numeroDivida : Esquema.caracter,
  credorDivida : Esquema.caracter,
  identificador : Esquema.caracter,
  nomeCredor : Esquema.caracter,
  numeroEmpenho : Esquema.numero,
  anoEmpenho : Esquema.caracter,
  numeroProcesso : Esquema.caracter,
  dataEmpenho : Esquema.data,
  codOrgao : Esquema.caracter,
  unidadeOrc : Esquema.caracter,
  fonteRecurso : Esquema.caracter,
  cnpj : Esquema.caracter,
  cpf : Esquema.caracter,
  descricaoDespesa : Esquema.caracter,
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
  entidade : Esquema.caracter,
  
  essencialContinua : Esquema.numero,
  justificativa : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

/*TRAZER PARAMETROS*/
ano = 0;
/*data_ini = parametros.data_ini.valor;
data_fim = parametros.data_fim.valor;*/
exercicio = parametros.exercicio.valor;
exercicioFormatado = Numeros.numero(exercicio)
entidade = parametros.entidade?.valor?:"";
//imprimir tipos

/*se(data_ini != nulo){
data_ini = data_ini.formatar("yyyy-MM-dd");
} senao {
data_ini = Datas.hoje().formatar("yyyy-MM-dd");
}
se(data_fim != nulo){
data_fim = data_fim.formatar("yyyy-MM-dd");
} senao{
data_fim = Datas.hoje().formatar("yyyy-MM-dd");
}*/

entidade = (""+entidade).expressao(~/[\[\]]/).substituirPor("")

/*imprimir "recurso: $recurso"
imprimir "entidade: $entidade"
imprimir "numero_empenho: $numero_empenho"
imprimir "despesa: $despesa"
imprimir "programa: $programa"
imprimir "acao: $acao"
imprimir "credor: $credor"
imprimir "elemento: $elemento"
imprimir "funcao: $funcao"
imprimir "subfuncao: $subfuncao"
imprimir "organograma: $organograma"
imprimir "tipos: $tipos"*/

/*BUSCAR EMPENHOS*/
empenhos = Dados.contabilidade.v1.empenhos;

criterioEmps = "";
se(entidade != ""){ 
  criterioEmps += "entidade.id in ($entidade)"; 
}

se(exercicio){ 
  criterioEmps += " and exercicio.ano = $exercicio"; 
}
//se(data_ini != nulo && data_fim != nulo){ criterioEmps += " and data >= $data_ini and data <= $data_fim"; }

imprimir "criterioEmps: $criterioEmps";

emp = empenhos.busca(campos: "id, entidade.id,camposAdicionais.padrao.processo_desp, camposAdicionais.padrao.ano_processo_desp", criterio: criterioEmps, ordenacao: "exercicio.ano, numeroCadastro.numero");
mapaCamposAdicionais = [:];

percorrer(emp) {
  processo_desp = item.camposAdicionais?.padrao?.processo_desp?:"";
  ano_processo_desp = item.camposAdicionais?.padrao?.ano_processo_desp?:"";
  chaveCamposAdicionais = [
    entidade : item.entidade.id,
    id : item.id
  ]
  mapaCamposAdicionais[chaveCamposAdicionais] = [
    processo_desp : processo_desp,
    ano_processo_desp : ano_processo_desp
  ]
  //imprimir emp;
}
somavalor = 0;
/*FONTE DE MOVIMENTAÇÕES*/
criterioEmpenho = "";
se(entidade != ""){ 
  criterioEmpenho += "entidade.id in ($entidade)";
}
se(exercicio) { 
  criterioEmpenho += " and empenho.exercicio = $exercicio and exercicio.ano = $exercicio"
}
//se(data_ini != "" && data_fim != ""){ criterioEmpenho += "empenho.data >= $data_ini and empenho.data <= $data_fim"; }
//imprimir "criterioEmpenho: $criterioEmpenho";

camposEmpenho = "exercicio.ano, dataMovimentacao, entidade(id,nome), empenho(identificador, especificacao, tipo, id, numeroCadastro.numero, exercicio.ano, credor(nome, tipo, credorJuridica(pessoaJuridica(cnpj)),credorFisica(pessoaFisica(cpf))), data),";
camposEmpenho += "valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, ";
camposEmpenho += "valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado, ";
camposEmpenho += "empenho.camposAdicionais.padrao.processo_desp, empenho.camposAdicionais.padrao.ano_processo_desp,";
camposEmpenho += "empenho(natureza(numero,descricao), despesa(numero, natureza(numero, descricao), organograma(numero, descricao), funcao.numero, subfuncao.numero, subfuncao.descricao, programa.numero, acao(numero, descricao)),recursoVinculo.recurso(numero, descricao))";
camposEmpenho += ", valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados";
camposEmpenho += ", empenho.divida(credor.nome, numero)";
camposEmpenho += ", empenho.despesa.organograma.numero, empenho.recursoVinculo.recurso.numero, empenho.lotesMarcadores, empenho.marcadores"
camposEmpenho += ", empenho.natureza.camposAdicionais.padrao.natureza_tce, despesa.natureza.camposAdicionais.padrao.natureza_tce"

/*ordenacaoEmpenho = "entidade.id";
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
*/


fonteEmpenhos = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
fonteEmpenhos = fonteEmpenhos.busca(campos: camposEmpenho, criterio: criterioEmpenho);
mapaEmpenho = [:];

/* PERCORRER FONTE */
percorrer(fonteEmpenhos) { e -> 
  numeroDivida = e.empenho.divida.numero;
  credorDivida = e.empenho.divida.credor.nome;
  identificador = e.empenho.identificador;
  nomeCredor = e.empenho.credor.nome;
  numeroEmpenho = e.empenho.numeroCadastro.numero;
  imprimir numeroEmpenho
  anoEmpenho = (""+e.empenho.exercicio.ano).direita(2);
  chaveDA = [entidade: e.entidade.id, id :e.empenho.id]
  anoprocesso = mapaCamposAdicionais[chaveDA]?.ano_processo_desp?:"";
  numeroProcesso = mapaCamposAdicionais[chaveDA]?.processo_desp?:"";
  numeroProcesso += "/"+ (""+anoprocesso).direita(2);
  dataEmpenho = e.empenho.data;
  //imprimir dataEmpenho
  codOrgao = e.empenho.despesa.organograma.numero.esquerda(2);
  unidadeOrc = e.empenho.despesa.organograma.numero.direita(3);
  fonteRecurso = e.empenho.recursoVinculo.recurso.numero.esquerda(4);
  cnpj = e.empenho.credor.credorJuridica.pessoaJuridica.cnpj;
  cpf = e.empenho.credor.credorFisica.pessoaFisica.cpf;
  descricaoDespesa = e.empenho.despesa.acao.descricao;
  
  emitidoBruto = e.valorEmpenhadoBruto?:0.0;
  //emitidoBruto +=  e.valorInscritoRestosPagarNaoProcessados?:0.0
  //emitidoBruto += e.valorInscritoRestosPagarProcessados?:0.0;
  
  emitidoAnulado = e.valorEmpenhadoAnulado?:0.0;
  //emitidoAnulado += e.valorCanceladoRestosPagarNaoProcessados?:0.0;
  //emitidoAnulado += e.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao?:0.0;
  //emitidoAnulado += e.valorCanceladoRestosPagarProcessados?:0.0;
  
  liquidadoBruto = e.valorLiquidadoBruto?:0.0;
  //liquidadoBruto += e.valorInscritoRestosPagarProcessados?:0.0;
  
  liquidadoAnulado = e.valorLiquidadoAnulado?:0.0;
  //liquidadoAnulado += e.valorCanceladoRestosPagarProcessados?:0.0;
  
  baixadoBruto = e.valorBaixadoBruto?:0.0
  //baixadoBruto = e.valorBaixadoBruto?:0.0 + e.valorPagoRestosPagarNaoProcessados?:0.0;
  //baixadoBruto+= e.valorPagoRestosPagarProcessados?:0.0;
  
  baixadoAnulado = e.valorBaixadoAnulado?:0.0;
  //baixadoAnulado+= e.valorPagoAnuladoRestosPagarNaoProcessados?:0.0;
  //baixadoAnulado+= e.valorPagoAnuladoRestosPagarProcessados?:0.0;
  
  retidoBruto = e.valorRetidoBruto?:0.0;
  retidoAnulado = e.valorRetidoAnulado?:0.0;
  
  emitido = emitidoBruto;
  anulado = emitidoAnulado;
  empenhado = emitido - anulado;
  liquidado = liquidadoBruto - liquidadoAnulado;
  aLiquidar = empenhado - liquidado;
  retido = retidoBruto - retidoAnulado;
  baixa = baixadoBruto - baixadoAnulado;
  /*se (e.exercicio.ano > e.empenho.exercicio.ano){
baixa = baixa - retido;
}
*/
  pago = retido + baixa;
  liquidadoAPagar = liquidado - pago;
  empenhadoAPagar = empenhado - pago;
  
  essencialContinua = 0;
  justificativa = "";  
  marcador = e.empenho?.marcadores?:""
  
  imprimir "marcador -- $marcador"
  imprimir "-------------------------------------"
  
  se(marcador != ""){
    fonteMarcadores = Dados.contabilidade.v1.marcadores;
    filtroMarcadores = "lote = 'Delib248-ECP'"
    dadosMarcadores = fonteMarcadores.busca(campos: "descricao", criterio: filtroMarcadores)
    
    percorrer (dadosMarcadores) { itemMarcadores ->
      imprimir "justificativa -- $marcador =~ /$itemMarcadores.descricao/"
      
      se(marcador.contains(itemMarcadores.descricao) && dataEmpenho > Datas.data(exercicioFormatado,4,30)){
        essencialContinua = 1
        justificativa = itemMarcadores.descricao
        parar()
      }
    }
    imprimir "justificativa -- $justificativa"
    imprimir "------------------------------------"
  }
  
  //organograma = utilitarios.formatarCampo(mascaraOrganograma, (""+e.empenho.despesa.organograma.numero));
  /*natureza = "0.0.00.00.00.00.00.00";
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
}*/
  //recurso = utilitarios.formatarCampo(mascaraRecurso,(""+e.empenho.recursoVinculo.recurso.numero));
  
  funcao = ("00"+e.empenho.despesa.funcao.numero).direita(2);
  subfuncao = ("000" + e.empenho.despesa.subfuncao.numero).direita(3);
  programa = ("0000"+e.empenho.despesa.programa.numero).direita(4);
  acao= (""+e.empenho.despesa.acao.numero).subTexto(0,1) + "." + (""+e.empenho.despesa.acao.numero).subTexto(1,3);
  
  numeroDotacao = e.empenho?.natureza?.camposAdicionais?.padrao?.natureza_tce?:e.empenho.natureza.numero.esquerda(8)
  entidade = e.entidade.nome;
  
  /*INICIO AGRUPADORES */
  /*valores = [0,1,2,3]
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
}*/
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
      numeroDivida : numeroDivida,
      credorDivida : credorDivida,
      identificador : identificador,
      nomeCredor : nomeCredor,
      numeroEmpenho : numeroEmpenho,
      anoEmpenho : anoEmpenho,
      numeroProcesso : numeroProcesso,
      dataEmpenho : dataEmpenho,
      codOrgao : codOrgao,
      unidadeOrc : unidadeOrc,
      fonteRecurso : fonteRecurso,
      cnpj : cnpj,
      cpf : cpf,
      descricaoDespesa : descricaoDespesa,
      numeroDotacao : numeroDotacao,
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
      entidade: entidade,
      
      essencialContinua : essencialContinua,
      justificativa : justificativa
    ]
  }
}
mapaEmpenho.each(){ k, v ->
  ehValido = true;
  /*se(exibicao == "L"){
se(v.valorALiquidar == 0){
ehValido = false;
}
}
se(exibicao == "P"){
se(v.valorEmpenhadoAPagar == 0){
ehValido = false;
}
}*/
  se(ehValido){
    linha=[
      numeroDivida: v.numeroDivida,
      credorDivida: v.credorDivida,
      identificador: v.identificador,
      nomeCredor : v.nomeCredor,
      numeroEmpenho : v.numeroEmpenho,
      anoEmpenho : v.anoEmpenho,
      numeroProcesso : v.numeroProcesso,
      dataEmpenho : v.dataEmpenho,
      codOrgao : v.codOrgao,
      unidadeOrc : v.unidadeOrc,
      fonteRecurso : v.fonteRecurso,
      cnpj : v.cnpj,
      cpf : v.cpf,
      descricaoDespesa : v.descricaoDespesa,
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
      entidade: v.entidade,
      
      essencialContinua : v.essencialContinua,
      justificativa : v.justificativa,
    ]
    imprimir linha
    fonte.inserirLinha(linha);
  }
}

retornar fonte;