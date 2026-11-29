// EDITADO POR JOSÉ VITOR - 07/03/2019 - ADICIONADO CRITERIO POR DATAMOVIMENTACAO DENTRO DO PERIODO DO PARAMETRO.
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
/*MONTAR ESQUEMA*/
esquema = [
  nomeCredor : Esquema.caracter,
  numeroEmpenho : Esquema.caracter,
  numeroProcesso : Esquema.caracter,
  dataEmpenho : Esquema.caracter,
  numeroDotacao : Esquema.caracter,
  especificacao : Esquema.caracter,
  tipo :Esquema.caracter,
  
  valorEmitido : Esquema.numero,
  valorAnulado : Esquema.numero,
  valorEmpenhado : Esquema.numero,
  valorLiquidado : Esquema.numero,
  valorALiquidar : Esquema.numero,
  valorRetido : Esquema.numero,
  valorBaixa : Esquema.numero,
  valorPago : Esquema.numero,
  valorLiquidadoAPagar : Esquema.numero,
  valorEmpenhadoAPagar : Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema);

/*TRAZER PARAMETROS*/
idEmpenho = parametros.idEmpenho.selecionados.valor
idEmpenho = ("" + idEmpenho).expressao(~/[\[\]]/).substituirPor("");
ano = 0;
data_ini = parametros.data_ini.valor;
data_fim = parametros.data_fim.valor;
imprimir "id: $idEmpenho data_ini: $data_ini data_fim: $data_fim"
se(idEmpenho =="0"){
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
  ano = (""+(data_fim)).esquerda(4);
}

imprimir "ano:$ano"

recurso = parametros.recurso?.valor?:"";
entidade = parametros.entidade?.valor?:"";
numero_empenho = parametros.numero_empenho?.valor?:"";
despesa = parametros.despesa?.valor?:"";
programa = parametros.programa?.valor?:"";
acao = parametros.acao?.valor?:"";

credor = parametros.credor?.valor?:"";
elemento = parametros.elementos?.valor?:"";
funcao = parametros.funcao?.valor?:"";
subfuncao = parametros.subfuncao?.valor?:"";
organograma = parametros.organograma?.valor?:"";

recurso = (""+recurso).expressao(~/[\[\]]/).substituirPor("")
entidade = (""+entidade).expressao(~/[\[\]]/).substituirPor("")
numero_empenho = (""+numero_empenho).expressao(~/[\[\]]/).substituirPor("")
despesa = (""+despesa).expressao(~/[\[\]]/).substituirPor("")
programa = (""+programa).expressao(~/[\[\]]/).substituirPor("")
acao = (""+acao).expressao(~/[\[\]]/).substituirPor("")
credor =("" + credor).expressao(~/[\[\]]/).substituirPor("")
elemento = (""+elemento).expressao(~/[\[\]]/).substituirPor("")
funcao = (""+funcao).expressao(~/[\[\]]/).substituirPor("")
subfuncao = (""+subfuncao).expressao(~/[\[\]]/).substituirPor("")
organograma = (""+organograma).expressao(~/[\[\]]/).substituirPor("")

imprimir "recurso: $recurso"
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


/*BUSCAR FONTE DE DADOS*/
fonteEmpenhos = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
empenhos = Dados.contabilidade.v1.empenhos;


se(idEmpenho != "0"){ //Empenhos
  criterioEmps = " id in ($idEmpenho) "; 
}senao{
  criterioEmps = "";
  se(data_ini != nulo && data_fim != nulo){ criterioEmps += "data >= $data_ini and data <= $data_fim "; }
  se(recurso != ""){ criterioEmps += "and recursoVinculo.recurso.id in ($recurso) "; }
  se(entidade != ""){ criterioEmps += "and entidade.id in ($entidade) "; }
  se(numero_empenho != ""){ criterioEmps += "and numero in ($numero_empenho) "; }
  se(despesa != ""){ criterioEmps += "and despesa.numero in ($despesa) ";}
  se(programa != ""){ criterioEmps += "and despesa.programa.id in ($programa) "; }
  se(acao != ""){ criterioEmps += "and despesa.acao.id in ($acao) "; }
  se(credor != ""){ criterioEmps += "and credor.id in ($credor) "; }
  se(elemento != ""){ criterioEmps += "and natureza.numero like '$elemento%' "; }
  se(funcao != ""){ criterioEmps += "and despesa.funcao.id in ($funcao) "; }
  se(subfuncao != ""){ criterioEmps += "and despesa.subfuncao.id in ($subfuncao) "; }
  se(organograma != ""){ criterioEmps += "and despesa.organograma.numero in ($organograma) "; }
} 
imprimir "criterioEmps: $criterioEmps";

camposEmpenho = "entidade(id,nome), empenho(especificacao, tipo, id, numeroCadastro.numero, exercicio.ano, credor.nome, data),";
camposEmpenho += "valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, ";
camposEmpenho += "valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado, ";
camposEmpenho += "empenho.camposAdicionais.padrao.processo_desp, empenho.camposAdicionais.padrao.ano_processo_desp,";
camposEmpenho += "empenho(natureza.numero, despesa(organograma.numero, funcao.numero, subfuncao.numero, programa.numero, acao.numero)), empenho.recursoVinculo.recurso.numero, dataMovimentacao"

se(idEmpenho != "0"){ //fonteEmpenhos /movimentacaoContabilEmpenho
  criterioEmpenho = " empenho.id in ($idEmpenho) ";  
}senao{
    criterioEmpenho = "";
  se(data_ini != "" && data_fim != ""){ criterioEmpenho += "empenho.data >= $data_ini and empenho.data <= $data_fim and dataMovimentacao >= $data_ini and dataMovimentacao <= $data_fim "; }
  se(recurso != ""){ criterioEmpenho += "and recurso.id in ($recurso) "; }
  se(entidade != ""){ criterioEmpenho += "and entidade.id in ($entidade) "; }
  se(numero_empenho != ""){ criterioEmpenho += "and empenho.numero in ($numero_empenho) "; }
  se(despesa != ""){ criterioEmpenho += "and empenho.naturezaDespesa.id in ($despesa) ";}
  se(programa != ""){ criterioEmpenho += "and programa.id in ($programa) "; }
  se(acao != ""){ criterioEmpenho += "and acao.id in ($acao) "; }
  se(credor != ""){ criterioEmpenho += "and credor.id in ($credor) "; }
  se(elemento != ""){ criterioEmpenho += "and empenho.naturezaDespesa.numero like '$elemento%' "; }
  se(funcao != ""){ criterioEmpenho += "and funcao.id in ($funcao) "; }
  se(subfuncao != ""){ criterioEmpenho += "and subfuncao.id in ($subfuncao) "; }
  se(organograma != ""){ criterioEmpenho += "and organograma.id in ($organograma) "; }
} 
imprimir "criterioEmpenho: $criterioEmpenho";

ordenacaoEmpenho = "empenho.exercicio, empenho.numero";

emp = empenhos.busca(campos: "id, entidade.id, exercicio.ano,camposAdicionais.padrao.processo_desp, camposAdicionais.padrao.ano_processo_desp,numeroCadastro.numero", criterio: criterioEmps, ordenacao: "exercicio.ano, numeroCadastro.numero");
mapaCamposAdicionais = [:];

percorrer(emp) {
  ano = item.exercicio.ano;
  imprimir ano
  processo_desp = item.camposAdicionais?.padrao?.processo_desp?:"";
  ano_processo_desp = item.camposAdicionais?.padrao?.ano_processo_desp?:"";
  chaveCamposAdicionais = [
    entidade : item.entidade.id,
    id : item.id
  ]
  mapaCamposAdicionais[chaveCamposAdicionais] = [
    processo_desp : processo_desp,
    ano_processo_desp : ano_processo_desp,
    ano_exercicio : ano 
  ]
}
configuracoesOrcamentarias = utilitarios.configuracoesCloud(ano);
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}; 
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

fonteEmpenhos = fonteEmpenhos.busca(campos: camposEmpenho, criterio: criterioEmpenho, ordenacao: ordenacaoEmpenho);
mapaEmpenho = [:];
/*PERCORRER FONTE */
percorrer(fonteEmpenhos) { e -> 
  nomeCredor = e.empenho.credor.nome;
  numeroEmpenho = e.empenho.numeroCadastro.numero + "/" + e.empenho.exercicio.ano;
  imprimir "numeroempenho: $numeroEmpenho"
  imprimir e.empenho.id
  chaveDA = [entidade: e.entidade.id, id :e.empenho.id]
  anoprocesso = mapaCamposAdicionais[chaveDA]?.ano_processo_desp?:"";
  imprimir "anoprocesso: $anoprocesso"
  numeroProcesso = mapaCamposAdicionais[chaveDA]?.processo_desp?:"";
  numeroProcesso += "/"+anoprocesso;
  imprimir "numeroProcesso: $numeroProcesso";
  dataEmpenho = e.empenho.data.formatar("dd/MM/yyyy");
  emitidoBruto = e.valorEmpenhadoBruto?:0.0;
  emitidoAnulado = e.valorEmpenhadoAnulado?:0.0;
  liquidadoBruto = e.valorLiquidadoBruto?:0.0;
  liquidadoAnulado = e.valorLiquidadoAnulado?:0.0;
  baixadoBruto = e.valorBaixadoBruto?:0.0;
  baixadoAnulado = e.valorBaixadoAnulado?:0.0;
  retidoBruto = e.valorRetidoBruto?:0.0;
  retidoAnulado = e.valorRetidoAnulado?:0.0;
  
  emitido = emitidoBruto;
  anulado = emitidoAnulado;
  empenhado = emitido - anulado;
  liquidado = liquidadoBruto - liquidadoAnulado;
  aLiquidar = empenhado - liquidado;
  retido = retidoBruto - retidoAnulado;
  baixa = baixadoBruto - baixadoAnulado;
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
  imprimir "depois da fonte ok"
  recurso = utilitarios.formatarCampo(mascaraRecurso,(""+e.empenho.recursoVinculo.recurso.numero));
  
  funcao = ("00"+e.empenho.despesa.funcao.numero).direita(2);
  subfuncao = ("000" + e.empenho.despesa.subfuncao.numero).direita(3);
  programa = ("0000"+e.empenho.despesa.programa.numero).direita(4);
  acao= (""+e.empenho.despesa.acao.numero).subTexto(0,1) + "." + (""+e.empenho.despesa.acao.numero).subTexto(1,3);
  
  
  
  imprimir "funcao: $e.empenho.despesa.funcao.numero"
  imprimir "subfuncao: $e.empenho.despesa.subfuncao.numero"
  imprimir "recurso: $e.empenho.recursoVinculo.recurso.numero"
  
  numeroDotacao = "$organograma.$funcao.$subfuncao.$programa.$acao.$natureza.$recurso"
  imprimir numeroDotacao
  
  chaveEmpenho = [ entidade:e.entidade.id, id : numeroEmpenho];
  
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
      nomeCredor : nomeCredor,
      numeroEmpenho : numeroEmpenho,
      numeroProcesso : numeroProcesso,
      dataEmpenho : dataEmpenho,
      numeroDotacao : numeroDotacao,
      especificacao : e.empenho.especificacao,
      tipo : e.empenho.tipo,
      
      valorEmitido : emitido,
      valorAnulado : anulado,
      valorEmpenhado : empenhado,
      valorLiquidado : liquidado,
      valorALiquidar : aLiquidar,
      valorRetido : retido,
      valorBaixa : baixa,
      valorPago : pago,
      valorLiquidadoAPagar : liquidadoAPagar,
      valorEmpenhadoAPagar : empenhadoAPagar
    ]
  }
}
imprimir mapaEmpenho;
mapaEmpenho.each(){ k, v ->
  fonte.inserirLinha([
    nomeCredor : v.nomeCredor,
    numeroEmpenho : v.numeroEmpenho,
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
    valorEmpenhadoAPagar : v.valorEmpenhadoAPagar
  ]);
}


retornar fonte;