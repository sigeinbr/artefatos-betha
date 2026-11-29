// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

//DEFININDO A ESTRUTURA DA FONTE DINAMICA, ESSES CAMPOS IRÃO COMPOR AS FIELDS DO JRXML
esquema = [
  despesaExtraId:Esquema.inteiro, 
  entidadeId:Esquema.inteiro,
  entidadeNome:Esquema.caracter,
  entidadeUf:Esquema.caracter,
  exercicioAno:Esquema.caracter,
  data:Esquema.data, 
  credorId: Esquema.inteiro,
  credorNome:Esquema.caracter, 
  numEmpenhoOrigem: Esquema.caracter,
  deDesc: Esquema.caracter,
  numProcesso: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  baixaData:Esquema.caracter, 
  numeroCadastro:Esquema.inteiro,
  paga:Esquema.caracter, 
  baixaNumeroDocumento:Esquema.caracter, 
  dataVencimento:Esquema.caracter, 
  valor:Esquema.numero, 
  especificacao:Esquema.caracter,
  tipo:Esquema.caracter,
  recursoNumero:Esquema.caracter,
  recursoDescricao:Esquema.caracter,
  recursoValor: Esquema.numero,
  anulacaoValor:Esquema.numero,
  recursoId:Esquema.inteiro,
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
par_processoUsado = parametros.PROCESSO_USADO.selecionado.valor;
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;

/* INICIO DAS ASSINATURAS*/
// chama função utilitária que gera a assintura dos relatórios
listaAssinaturas = []
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: par_entidade)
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

dados = [:]

ordena = "entidade.id,data,id asc"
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
    numEmpenhoOrigem: "",
    deDesc: "",
    numProcesso: "",
    anoProcesso:"",
    credorNome: d.credor.nome,   	
    baixaData: baixaData, 
    numeroCadastro: d.numeroCadastro.numero, 
    paga: d.paga, 
    baixaNumeroDocumento: d.baixa.numeroDocumento,
    dataVencimento: dataVencimento,
    valor: d.valor, 
    especificacao: d.especificacao, 
    tipo: d.tipo,
    recursoId: 0,
    recursoNumero: "",
    recursoDescricao: "",
    recursoValor: 0,
    anulacaoValor: 0.0,
    recursoRetencaoNumero: 0,
    recursoRetencaoValor: 0,
    rentecaoTipo: "",
    retencaoValor: 0,
    retencaoId: 0,
    descricaoClassif: "",
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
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
  
  
  
  //PEGANDO OS DADOS DAS ORIGENS
  fonteOrigensClassificacoesDespesasExtras = Dados.contabilidade.v1.origensClassificacoesDespesasExtras;
  criterioOrigem = "classificacaoDespesaExtra.despesaExtra.id in (${ids.join(',')})"
  dadosOrigensClassificacoesDespesasExtras = fonteOrigensClassificacoesDespesasExtras.busca(criterio: criterioOrigem,campos:  "liquidacaoOrigem(empenho(numero)), despesaExtraOrigem(especificacao),classificacaoDespesaExtra.despesaExtra.id,classificacaoDespesaExtra.despesaExtra.especificacao,liquidacaoOrigem.empenho.camposAdicionais.padrao.processo_compra,liquidacaoOrigem.empenho.camposAdicionais.padrao.ano_processo_desp,liquidacaoOrigem.empenho.empenhoPrincipal.camposAdicionais.padrao.ano_processo_desp,liquidacaoOrigem.empenho.camposAdicionais.padrao(processo_desp,ano_processo_desp,processo_desp_SEI),liquidacaoOrigem.empenho.id,liquidacaoOrigem.empenho.data,liquidacaoOrigem.empenho.empenhoPrincipal.id,liquidacaoOrigem.empenho.camposAdicionais.padrao.processo_desp,liquidacaoOrigem.camposAdicionais.padrao(processo_pgto_SEI,processo_desp,ano_processo_desp)")
  
  percorrer (dadosOrigensClassificacoesDespesasExtras) { oriDesp ->      
    //imprimir "ORIDESP ->>" + oriDesp   
    // numProcesso = oriDesp.liquidacaoOrigem.empenho.camposAdicionais.padrao.processo_desp
    
    // imprimir oriDesp.liquidacaoOrigem.empenho.camposAdicionais.padrao.processo_desp.each{k, v -> retornar v}
    
    
    //imprimir "NUMERO PROCESSO ->>" + numProcesso
    empenhoOrigem = oriDesp.liquidacaoOrigem.empenho.id
    dados[oriDesp.classificacaoDespesaExtra.despesaExtra.id]["numEmpenhoOrigem"] = oriDesp.liquidacaoOrigem.empenho.numero
    dados[oriDesp.classificacaoDespesaExtra.despesaExtra.id]["deDesc"] = oriDesp.classificacaoDespesaExtra.despesaExtra.especificacao
    
    
    //pegando dados numero de processo do empenho.
    //fonteEmpenhos = Dados.contabilidade.v1.empenhos;
    //filtro = "id = $empenhoOrigem"
    //dadosEmpenhos = fonteEmpenhos.busca(criterio: filtro,campos: "numero, data,camposAdicionais.padrao(processo_desp,ano_processo_desp,processo_desp_SEI)")
    // and empenhoPrincipal.data.ano = $oriDesp.liquidacaoOrigem.empenho.data.ano
    // imprimir "DADOS EMPENHOS ->>" + filtro
    //percorrer (dadosEmpenhos) { itemEmpenhos ->
      //dados[oriDesp.classificacaoDespesaExtra.despesaExtra.id]["numProcesso"] = itemEmpenhos.camposAdicionais?.padrao?.processo_desp?:""
      se(par_processoUsado.toString() == "EMPENHO"){
        dados[oriDesp.classificacaoDespesaExtra.despesaExtra.id]["numProcesso"] = oriDesp.liquidacaoOrigem?.empenho?.camposAdicionais?.padrao?.processo_desp_SEI?:((oriDesp.liquidacaoOrigem?.empenho?.camposAdicionais?.padrao?.processo_desp?:"")+"/"+(oriDesp.liquidacaoOrigem?.empenho?.camposAdicionais?.padrao?.ano_processo_desp?:""))
      }senao{
        dados[oriDesp.classificacaoDespesaExtra.despesaExtra.id]["numProcesso"] = oriDesp.liquidacaoOrigem?.camposAdicionais?.padrao?.processo_pgto_SEI?:((oriDesp.liquidacaoOrigem?.camposAdicionais?.padrao?.processo_desp?:"")+"/"+(oriDesp.liquidacaoOrigem?.camposAdicionais?.padrao?.ano_processo_desp?:""))
      }
    //}
      
  }
  
  //DADOS DO ANULAÇÃO DA DESPESA EXTRA
  criterioDespesa = "despesaExtra.id in (${ids.join(',')})"
  camposDespesa = "anulacao.valor,despesaExtra.id"
  Dados.contabilidade.v1.anulacoes.despesasExtras.busca(campos:camposDespesa,criterio:criterioDespesa).each{ anlD -> 
    dados[anlD.despesaExtra.id]["anulacaoValor"] = anlD.anulacao.valor;
  } //fim da anulação
  
  //DADOS DO RECURSO DA ORIGEM DA DESPESA EXTRA
  criterioRecurso = "classificacaoDespesaExtra.despesaExtra.id in (${ids.join(',')})"
  camposRecurso = "recursoVinculo.recurso(id,descricao,numero),recursoVinculo.valor,classificacaoDespesaExtra.despesaExtra.id,classificacaoDespesaExtra.exercicio.ano"
  Dados.contabilidade.v1.recursos.classificacoesDespesasExtras.busca(campos:camposRecurso, criterio:criterioRecurso).each{ recD ->  
    // pegando os parametros orçamentários do exercicio
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(recD.classificacaoDespesaExtra.exercicio.ano);
    
    // pegando os ids das configurações do exercicio retornada pelo componente anterior
    idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}
    
    // pegando as formatações das mascaras de configurações do sistema
    marcaraRecurso = utilitarios.formatacaoMascara(idRecurso);
    
    dados[recD.classificacaoDespesaExtra.despesaExtra.id]["recursoId"] = recD.recursoVinculo.recurso.id;
    dados[recD.classificacaoDespesaExtra.despesaExtra.id]["recursoNumero"] = utilitarios.formatarCampo(marcaraRecurso,recD.recursoVinculo.recurso.numero);
    dados[recD.classificacaoDespesaExtra.despesaExtra.id]["recursoDescricao"] = recD.recursoVinculo.recurso.descricao;
    dados[recD.classificacaoDespesaExtra.despesaExtra.id]["recursoValor"] = recD.recursoVinculo.valor;
  } //fim do recurso da despesa extra
}

for(dado in dados){
  if(par_recurso){
    if(String.valueOf(par_recurso) != String.valueOf(dado.value.recursoId)) { continue; }
  }
  
  if(par_retencao){
    if(!idRetenção.contains(dado.value.classifId)) { continue; }
  }
  
  if(par_receita){
    if(!idReceita.contains(dado.value.classifReceitaId)) { continue; }
  }
  
  imprimir JSON.escrever(dado.value)
  fonte.inserirLinha(dado.value)
}

retornar fonte;