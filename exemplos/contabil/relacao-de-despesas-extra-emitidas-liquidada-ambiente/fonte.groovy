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
ordemAcertividadeAssinatura = [:] 
fonte = Dados.dinamico.v2.novo(esquema);

// parametros emissão
despesasExtras = parametros.id.selecionados.valor;

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(2018);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
  
  // pegando as formatações das mascaras de configurações do sistema
  marcaraRecurso = utilitarios.formatacaoMascara(idRecurso);

criterioRegex = ['EMP','NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(null,
                                             true, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)    

//DADOS GERAIS DA DESPESA EXTRA
camposBuscas ="id,entidade(id,nome,uf),exercicio.ano, data, credor.nome, baixa.data, numeroCadastro.numero, paga, baixa.numeroDocumento, dataVencimento, valor, especificacao, tipo";  
filtrosBuscas = "id in (${despesasExtras.join(',')}) and estadoCadastro.prontoOuEmConversao = true";
ordena = "entidade.id,data,id asc"

dados = [:];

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
  
  
  //DADOS DO ANULAÇÃO DA DESPESA EXTRA
  criterioDespesa = "despesaExtra.id in (${ids.join(',')})"
  camposDespesa = "anulacao.valor,despesaExtra.id"
  Dados.contabilidade.v1.anulacoes.despesasExtras.busca(campos:camposDespesa,criterio:criterioDespesa).each{ anlD -> 
    dados[anlD.despesaExtra.id]["anulacaoValor"] += anlD.anulacao.valor;
  } //fim da anulação
  
  //DADOS DO RECURSO DA ORIGEM DA DESPESA EXTRA
  criterioRecurso = "classificacaoDespesaExtra.despesaExtra.id in (${ids.join(',')})"
  camposRecurso = "recursoVinculo.recurso(id,descricao,numero),recursoVinculo.valor,classificacaoDespesaExtra.despesaExtra.id"
  Dados.contabilidade.v1.recursos.classificacoesDespesasExtras.busca(campos:camposRecurso, criterio:criterioRecurso).each{ recD ->
    dados[recD.classificacaoDespesaExtra.despesaExtra.id]["recursoId"] = recD.recursoVinculo.recurso.id;
    dados[recD.classificacaoDespesaExtra.despesaExtra.id]["recursoNumero"] = utilitarios.formatarCampo(marcaraRecurso,recD.recursoVinculo.recurso.numero);
    dados[recD.classificacaoDespesaExtra.despesaExtra.id]["recursoDescricao"] = recD.recursoVinculo.recurso.descricao;
    dados[recD.classificacaoDespesaExtra.despesaExtra.id]["recursoValor"] = recD.recursoVinculo.valor;
  } //fim do recurso da despesa extra
}

for(dado in dados){  
  
  utilitarios.defineAssinatura(dado.value, ordemAcertividadeAssinatura)
  imprimir JSON.escrever(dado.value)
  fonte.inserirLinha(dado.value)
}

retornar fonte;