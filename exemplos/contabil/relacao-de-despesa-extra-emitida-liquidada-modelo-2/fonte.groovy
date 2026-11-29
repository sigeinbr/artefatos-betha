// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// FUNCAO RESPONSAVEL POR GERAR O AGRUPAMENTO, CONFORME SELECAO DO USUÁRIO
def setAgrupamentos = { grupo, dados ->

    aux = [
        grupo1: null,
        descGrupo1: null,
        agrupador1: null,
        grupo2: null,
        descGrupo2: null,
        agrupador2: null,
        grupo3: null,
        descGrupo3: null,
        agrupador3: null
    ]

    getValor = { a, b ->
        log = [];
        switch(a){
            case "MES": log = [ numero: b.mes, descricao: getMes(b.mes), agrupador: "Mês" ]; break;
            case "DATA": log = [ numero: b.data, descricao: "", agrupador: "Data" ]; break;
            case "RECURSO": log = [ numero: b.recursoNumero, descricao: "", agrupador: "Recurso" ]; break;
        }
        return log
    }

    grupo.eachWithIndex{ k, v ->
        valores = getValor(k,dados);
        posicao = (v+1);
        aux["grupo$posicao"] = valores.numero;
        aux["descGrupo$posicao"] = valores.descricao;
        aux["agrupador$posicao"] = valores.agrupador;
    }

    return aux
}

def getMes(mes){
  
  switch(mes){
    case 1: retorno = "Janeiro"; break;
    case 2: retorno = "Fevereiro"; break;
    case 3: retorno = "Março"; break;
    case 4: retorno = "Abril"; break;
    case 5: retorno = "Maio"; break;
    case 6: retorno = "Junho"; break;
    case 7: retorno = "Julho"; break;
    case 8: retorno = "Agosto"; break;
    case 9: retorno = "Setembro"; break;
    case 10: retorno = "Outubro"; break;
    case 11: retorno = "Novembro"; break;
    case 12: retorno = "Dezembro"; break;
    default: "";break;
  }
  
  return retorno
}

//DEFININDO A ESTRUTURA DA FONTE DINAMICA, ESSES CAMPOS IRÃO COMPOR AS FIELDS DO JRXML
esquema = [
  grupo1: Esquema.caracter,
  descGrupo1: Esquema.caracter,
  agrupador1: Esquema.caracter,
  grupo2: Esquema.caracter,
  descGrupo2: Esquema.caracter,
  agrupador2: Esquema.caracter,
  grupo3: Esquema.caracter,
  descGrupo3: Esquema.caracter,
  agrupador3: Esquema.caracter,
  despesaExtraId:Esquema.inteiro, 
  entidadeId:Esquema.inteiro,
  entidadeNome:Esquema.caracter,
  entidadeUf:Esquema.caracter,
  exercicioAno:Esquema.caracter,
  data:Esquema.data, 
  credorId: Esquema.inteiro,
  credorNome:Esquema.caracter, 
  baixaData:Esquema.caracter, 
  numeroCadastro:Esquema.inteiro,
  paga:Esquema.caracter, 
  baixaNumeroDocumento:Esquema.caracter, 
  dataVencimento:Esquema.caracter, 
  valor:Esquema.numero, 
  especificacao:Esquema.caracter,
  tipo:Esquema.caracter,
  //recurso: Esquema.lista(
    //Esquema.objeto([
      recursoId:Esquema.inteiro,
      recursoNumero:Esquema.caracter,
      recursoDescricao:Esquema.caracter,
      recursoValor: Esquema.numero,
    //])),
  anulacaoValor:Esquema.numero,
  recursoRetencaoNumero:Esquema.caracter,
  recursoRetencaoValor:Esquema.numero,
  rentecaoTipo:Esquema.caracter,
  retencaoId:Esquema.inteiro,
  retencaoValor: Esquema.numero,
  descricaoClassif: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

par_entidade = parametros.ENTIDADE?.valor?:nulo;

par_datainicial = parametros.DATAINICIAL?.valor?:nulo; 
par_datainicial = par_datainicial.format("yyyy-MM-dd");

par_datafinal = parametros.DATAFINAL?.valor?:nulo;
par_datafinal = par_datafinal.format("yyyy-MM-dd");

par_credor = parametros.CREDOR?.valor?:nulo;
par_recurso = parametros.RECURSO?.valor?:nulo;
par_retencao = parametros.RETENCAO?.valor?:nulo;
par_receita = parametros.RECEITA?.valor?:nulo;
par_situacao = parametros.SITUACAO?.valor;
p_especificacao = parametros.pDemonstrarEspecificacao?.selecionado?.valor
pDataPagamentoInicial = parametros.pDataPagamentoInicial?.valor?.format("yyyy-MM-dd")
pDataPagamentoFinal = parametros.pDataPagamentoFinal?.valor?.format("yyyy-MM-dd")
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;
p_agrupar = parametros.p_agrupar?.selecionados?.valor?:null;

/* INICIO DAS ASSINATURAS*/
// chama função utilitária que gera a assintura dos relatórios
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
/* FIM DAS ASSINATURAS */

idRetenção = [];
// id da retenção do exercício
if(par_retencao){
  Dados.contabilidade.v1.retencoesExercicios.busca(campos:"retencao.id",criterio:"id in ($par_retencao)").each{ retExer -> 	
    idRetenção << retExer.retencao.id;
  } 
}

// id da receita do exercício
idReceita = [];
if(par_receita){
  Dados.contabilidade.v1.receitasExtrasExercicio.busca(campos:"receitaExtra.id",criterio:"id=$par_receita").each{ recExer -> 
    idReceita << recExer.receitaExtra.id;
  }   
}

/*
FIM DOS COMPONENTES
*/


//DADOS GERAIS DA DESPESA EXTRA
camposBuscas ="id,entidade(id,nome,uf),exercicio.ano, data, credor(nome,id), baixa.data, numeroCadastro.numero, paga, baixa.numeroDocumento, dataVencimento, valor, especificacao, tipo";  

filtrosBuscas = "id is not null and data >= $par_datainicial and data <= $par_datafinal and estadoCadastro.prontoOuEmConversao = true";

par_entidade = ("" + par_entidade).expressao(~/[\[\]]/).substituirPor("");
filtrosBuscas += " and entidade.id in ($par_entidade)";

if(par_credor){
  filtrosBuscas += " and credor.id in ($par_credor)";
}

if(par_situacao == 'P'){
  filtrosBuscas += " and paga=true";
}
if(par_situacao == 'N'){
  filtrosBuscas += " and paga=false";
}
  //DATA DE PAGAMENTO
if(pDataPagamentoInicial && par_situacao == 'P'){ //? 
  filtrosBuscas += " and baixa.data >= $pDataPagamentoInicial"
}

if(pDataPagamentoFinal && par_situacao == 'P'){
  filtrosBuscas += " and baixa.data <= $pDataPagamentoFinal"
}

dados = [:]
mapGeral = [:]

ordena = "entidade.id,data,id asc"
println filtrosBuscas



Dados.contabilidade.v1.despesasExtras.busca(campos:camposBuscas, criterio:filtrosBuscas, ordenacao: ordena).each{d ->
  
  dataVencimento = d.dataVencimento.formatar("dd/MM/yy");
  if(dataVencimento != "01/01/00"){
    dataVencimento = dataVencimento
  }else{
    dataVencimento = "";     
  }   
  
  baixaData = d.baixa.data.formatar("dd/MM/yy");
  if(baixaData != "01/01/00"){
    baixaData = baixaData
  }else{
    baixaData = "";     
  } 
  
  dados[d.id] = [
    classifReceitaId: 0,
    classifId: 0,
    despesaExtraId: d.id,
    entidadeId: d.entidade.id, 
    entidadeNome: d.entidade.nome, 
    entidadeUf: d.entidade.uf,
    exercicioAno: d.exercicio.ano,
    data: d.data, 
    mes: d.data.mes.toInteger(),
    credorNome: d.credor.nome,
    baixaData: baixaData, 
    numeroCadastro: d.numeroCadastro.numero, 
    paga: d.paga, 
    baixaNumeroDocumento: d.baixa.numeroDocumento,
    dataVencimento: dataVencimento,
    valor: d.valor, 
    especificacao: d.especificacao, 
    tipo: d.tipo,
    recurso: [],
    anulacaoValor: 0.0,
    recursoRetencaoNumero: 0,
    recursoRetencaoValor: 0,
    rentecaoTipo: "",
    retencaoValor: 0,
    retencaoId: 0,
    descricaoClassif: "",
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao,
    dtPagto: d.baixa.data.ano == 1800 ? "Em aberto" : d.baixa.data.format("dd/MM/yyyy")
  ]
} //percorrer despesa extra  

dados.keySet().collate(100).each{ ids ->
  //DADOS DO CLASSIFICAÇÃO DA DESPESA EXTRA
  criterioClassificacao = "despesaExtra.id in (${ids.join(',')})"
  camposClassificacao = "retencao(descricao,id),despesaExtra.id,receitaExtra(id,descricao)"
  Dados.contabilidade.v1.classificacoesDespesasExtras.busca(campos:camposClassificacao,criterio:criterioClassificacao).each{ classD -> 
    dados[classD.despesaExtra.id]["classifId"] = classD.retencao.id;
    dados[classD.despesaExtra.id]["classifReceitaId"] = classD.receitaExtra.id;
    
    if (classD.receitaExtra.descricao){
      dados[classD.despesaExtra.id]["descricaoClassif"] = classD.receitaExtra.descricao;
    }
    if (classD.retencao.descricao){
      dados[classD.despesaExtra.id]["descricaoClassif"] = classD.retencao.descricao;
    }
    
  } //fim da CLASSIFICAÇÃO DA DESPESA EXTRA 
  
  //DADOS DA RETENÇÃO DA DESPESA EXTRA
  criterioRetencao = "despesaExtra.id in (${ids.join(',')})"
  camposRetencao = "despesaExtra.id,retencaoVinculo.retencaoExercicio.id,retencaoVinculo.retencaoExercicio.retencao.tipo,retencaoVinculo.valor"
  Dados.contabilidade.v1.retencoes.despesasExtras.busca(campos:camposRetencao,criterio:criterioRetencao).each{ retD -> 
    dados[retD.despesaExtra.id]["rentecaoTipo"] = retD.retencaoVinculo.retencaoExercicio.retencao.tipo;
    dados[retD.despesaExtra.id]["retencaoId"] = retD.retencaoVinculo.retencaoExercicio.id; 
    dados[retD.despesaExtra.id]["retencaoValor"] += retD.retencaoVinculo.valor;
  } // fim da RETENÇÃO DA DESPESA EXTRA
  
  
  //DADOS DO ANULAÇÃO DA DESPESA EXTRA
  criterioDespesa = "despesaExtra.id in (${ids.join(',')})"
  camposDespesa = "anulacao.valor,despesaExtra.id"
  Dados.contabilidade.v1.anulacoes.despesasExtras.busca(campos:camposDespesa,criterio:criterioDespesa).each{ anlD -> 
    dados[anlD.despesaExtra.id]["anulacaoValor"] += anlD.anulacao.valor;
  } //fim da anulação

  //DADOS DO RECURSO DA ORIGEM DA DESPESA EXTRA
  criterioRecurso = "classificacaoDespesaExtra.despesaExtra.id in (${ids.join(',')})"
  camposRecurso = "recursoVinculo.recurso(id,descricao,numero),recursoVinculo.valor,classificacaoDespesaExtra.despesaExtra.id,classificacaoDespesaExtra.exercicio.ano"
  Dados.contabilidade.v1.recursos.classificacoesDespesasExtras.busca(campos:camposRecurso, criterio:criterioRecurso).each{ recD ->
    // pegando os parametros orçamentários do exercicio
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(recD.classificacaoDespesaExtra.exercicio.ano);
    
    // pegando os ids das configurações do exercicio retornada pelo componente anterior
    idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      marcaraRecurso = utilitarios.formatacaoMascara(idRecurso);
    
    /*dados[recD.classificacaoDespesaExtra.despesaExtra.id]["recurso"] << [
      recursoId:recD.recursoVinculo.recurso.id,
      recursoNumero: utilitarios.formatarCampo(marcaraRecurso,recD.recursoVinculo.recurso.numero),
      recursoDescricao: recD.recursoVinculo.recurso.descricao,
      recursoValor: recD.recursoVinculo.valor ]*/
    
    
    chave = [
      idDespesaExtra: recD.classificacaoDespesaExtra.despesaExtra.id,
      idRecurso: recD.recursoVinculo.recurso.id
    ]
    
    if(!mapGeral[chave]){
      mapGeral[chave] = [
        recursoId:recD.recursoVinculo.recurso.id,
        recursoNumero: utilitarios.formatarCampo(marcaraRecurso,recD.recursoVinculo.recurso.numero),
        recursoDescricao: recD.recursoVinculo.recurso.descricao,
        recursoValor: recD.recursoVinculo.valor 
      ]
      mapGeral[chave] << dados[recD.classificacaoDespesaExtra.despesaExtra.id]
    }else{ 
      mapGeral[chave] << [
        recursoId:recD.recursoVinculo.recurso.id,
        recursoNumero: utilitarios.formatarCampo(marcaraRecurso,recD.recursoVinculo.recurso.numero),
        recursoDescricao: recD.recursoVinculo.recurso.descricao,
        recursoValor: recD.recursoVinculo.valor 
      ]
    }
    
    
  } //fim do recurso da despesa extra
}

for(dado in mapGeral){  
  if(par_recurso){
    if(!(dado.value.recursoId in (par_recurso.toLong()))){
      continue; 
    }
  }
  
  if(par_retencao){
    if(!idRetenção.contains(dado.value.classifId)) { continue; }
  }
  
  if(par_receita){
    if(!idReceita.contains(dado.value.classifReceitaId)) { continue; }
  }
  
  linha = setAgrupamentos(p_agrupar,dado.value);
  
  dado.value << linha
  
  imprimir JSON.escrever(dado.value)
  fonte.inserirLinha(dado.value)
}

retornar fonte;