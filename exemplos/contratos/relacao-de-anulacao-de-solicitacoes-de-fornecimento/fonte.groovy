esquema = [
  
      numeroSF              : Esquema.caracter,              
      dataSF                : Esquema.data,        
      contratacaoNumero     : Esquema.caracter,
      contratacaoFornecedor : Esquema.caracter,
      anulacaoMotivo        : Esquema.caracter,
      anulacaoData          : Esquema.data,
      anulacaoNumero        : Esquema.inteiro,
  	  valorAnulacao			: Esquema.numero,
      itensAnulacao         : Esquema.lista(
                                  Esquema.objeto([
                                        itemNumero            : Esquema.inteiro,           
                                        itemDescricao         : Esquema.caracter,
                                        itemQuantidadeAnulada : Esquema.numero,
                                        itemValorAnulado      : Esquema.numero
                                  ]))

  ];

fonte = Dados.dinamico.v2.novo(esquema);

pEntidade       = parametros.pEntidade.selecionado.valor;
pDataInicial    = parametros.pDataInicial.valor?:nulo;
pDataFinal      = parametros.pDataFinal.valor?:nulo;
pAno            = parametros.pAno.valor?:nulo;
pNumero         = parametros.pNumero.valor?:nulo;
pFornecedor     = parametros.pFornecedor.selecionado?.valor?:nulo;
pMaterial		= parametros.pMaterial.selecionado?.valor?:nulo;
pImprimirItem   = parametros.pImprimirItem.selecionado.valor;


criterioAnulacao = []
criterioAnulacao << " entidade.id = $pEntidade "

if(pDataInicial && pDataFinal){

  pDataInicial  = pDataInicial.format("yyyy-MM-dd");
  pDataFinal    = pDataFinal.format("yyyy-MM-dd");


  criterioAnulacao << " dataAnulacao >= $pDataInicial and dataAnulacao <= $pDataFinal "

}

if(pFornecedor){

  criterioAnulacao << " solicitacaoFornecimento.contratacao.fornecedor.id = $pFornecedor "

}

if(pNumero){

  criterioAnulacao << " solicitacaoFornecimento.numero = $pNumero "

}

if(pAno){

  criterioAnulacao << " solicitacaoFornecimento.parametroExercicio.exercicio = $pAno "

}

criterioAnulacao = criterioAnulacao.join(" and ")

fonteAnulacoes  = Dados.contratos.v1.solicitacoesFornecimento.anulacoes;
camposAnulacoes = "id,motivo, dataAnulacao, numero, solicitacaoFornecimento(numero, parametroExercicio(exercicio), dataSolicitacao, contratacao(numeroTermo, ano, fornecedor(pessoa(nome))))"
dadosAnulacoes  = fonteAnulacoes.busca(criterio: criterioAnulacao,campos: camposAnulacoes)
listaIds        = dadosAnulacoes.collect{it.id};
mapItensAnulacao= [:]

filtroItens       = "anulacao.id in (${listaIds.unique().join(",")}) "
if(pMaterial){
  filtroItens	+= " and solFornecItem.material.id = $pMaterial "
}
  
fonteItens        = Dados.contratos.v1.anulacao.itens;  
camposItens       = "anulacao.id, qtdAnulada, vlAnulado, solFornecItem(numero, material(descricao, codigoMaterial))"
dadosItens        = fonteItens.busca(criterio: filtroItens,campos: camposItens)

for(itens in dadosItens){
  
  chave = [id: itens.anulacao.id]
  
  if(mapItensAnulacao[chave]){
    
    mapItensAnulacao[chave].itens.add([
      
      itemNumero            : itens.solFornecItem.numero,
      itemDescricao         : itens.solFornecItem.material.codigoMaterial+" - "+itens.solFornecItem.material.descricao,
      itemQuantidadeAnulada : itens.qtdAnulada,
      itemValorAnulado      : itens.vlAnulado
      
    ])
    
  }else{
    
    mapItensAnulacao[chave] = [
      
      itens : [[
        
        itemNumero            : itens.solFornecItem.numero,
        itemDescricao         : itens.solFornecItem.material.codigoMaterial+" - "+itens.solFornecItem.material.descricao,
        itemQuantidadeAnulada : itens.qtdAnulada,
        itemValorAnulado      : itens.vlAnulado            
        
      ]]
      
    ]
    
  }      
  
}


for(anulacao in dadosAnulacoes){

 
  numeroSF              = anulacao.solicitacaoFornecimento.numero + "/" + anulacao.solicitacaoFornecimento.parametroExercicio.exercicio;
  dataSF                = anulacao.solicitacaoFornecimento.dataSolicitacao;
  contratacaoNumero     = anulacao.solicitacaoFornecimento.contratacao.numeroTermo + "/" + anulacao.solicitacaoFornecimento.contratacao.ano;
  contratacaoFornecedor = anulacao.solicitacaoFornecimento.contratacao.fornecedor.pessoa.nome;
  anulacaoMotivo        = anulacao.motivo;
  anulacaoData          = anulacao.dataAnulacao;
  anulacaoNumero        = anulacao.numero;

  chave                 = [id: anulacao.id];
  itensAnulacao         = mapItensAnulacao[chave]?.itens?:[]
  valorAnulacao			= mapItensAnulacao[chave]?.itens?.itemValorAnulado?.sum()?:0.0;


  if((pMaterial &&  itensAnulacao.size() > 0) || !pMaterial){
  
    fonte.inserirLinha(
  
        numeroSF              :   numeroSF              ,
        dataSF                :   dataSF                ,
        contratacaoNumero     :   contratacaoNumero     ,
        contratacaoFornecedor :   contratacaoFornecedor ,
        anulacaoMotivo        :   anulacaoMotivo        ,
        anulacaoData          :   anulacaoData          ,
        anulacaoNumero        :   anulacaoNumero        ,
        itensAnulacao         :   itensAnulacao         ,
      	valorAnulacao		  :   valorAnulacao
  
      )
  }

}

return fonte