// Gera a definição da fonte de dados dinâmica
esquema = [
  orgao: Esquema.caracter,
  fornecedor: Esquema.caracter,
  cpfCNPJ: Esquema.caracter,
  quantidade: Esquema.numero,
  valorTotal: Esquema.numero,
  valorUnitario: Esquema.numero,
  valorTotalAnulado: Esquema.numero,
  material: Esquema.caracter,
  anoEmpenho: Esquema.inteiro,
  numeroEmpenho: Esquema.inteiro,
  idSolicitacao: Esquema.inteiro,
  
  entidade_endereco : Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter
];


mes = parametros.mes.selecionado.valor
entidade = parametros.entidade.selecionado.valor?:nulo;
ano = parametros.ano.valor?:nulo;


fonte = Dados.dinamico.v2.novo(esquema);

fonteSolicitacoesFornecimento = Dados.contratos.v1.solicitacoesFornecimento;

se(mes){ 
  //Identifica a data inicial e final com base no parametro mes
  se(mes == "1" || mes == "3" || mes == "5" || mes == "7" || mes == "8" || mes == "10" || mes == "12"){
    dia = 31;
  }
  se(mes == "4" || mes == "6" || mes == "9" || mes == "11"){
    dia = 30;
  }
  se(mes == "2"){
    data = Datas.data(ano,3,1);
    data = data.removeDias(1);
    dia = Datas.dia(data);
  }
  se(mes != "10" && mes != "11" && mes != "12"){
    mes = "0$mes"
  }
  
  dataCriterioInicial = "$ano-$mes-01";
  dataCriterioFinal = "$ano-$mes-$dia";
  
}senao{
  
  dataCriterioInicial = "$ano-01-01";
  dataCriterioFinal = "$ano-12-31";
  //FIM
  
}

filtroSolicitacoesFornecimento = "entidade.id = $entidade and dataSolicitacao >= $dataCriterioInicial and dataSolicitacao <= $dataCriterioFinal"

//id de solicitação de forne = 786292 

dadosSolicitacoesFornecimento = fonteSolicitacoesFornecimento.busca(criterio: filtroSolicitacoesFornecimento, campos:"id,organograma(descricao),fornecedor(pessoa(cpfCnpj, nome)),entidade(endereco, numero, bairro, nomeMunicipio, nomeEstado, cep, cnpj, telefone, site, email)")


percorrer (dadosSolicitacoesFornecimento) { itemSolicitacoesFornecimento ->
  
  idSolicitacao = itemSolicitacoesFornecimento.id;
  orgao = itemSolicitacoesFornecimento.organograma.descricao;
  fornecedor = itemSolicitacoesFornecimento.fornecedor.pessoa.nome;
  cpfCNPJ = itemSolicitacoesFornecimento.fornecedor.pessoa.cpfCnpj;
  entidade_endereco = itemSolicitacoesFornecimento.entidade.endereco;
  entidade_numero = itemSolicitacoesFornecimento.entidade.numero;
  entidade_bairro = itemSolicitacoesFornecimento.entidade.bairro;
  entidade_nomeMunicipio = itemSolicitacoesFornecimento.entidade.nomeMunicipio;
  entidade_nomeEstado = itemSolicitacoesFornecimento.entidade.nomeEstado;
  entidade_cep = itemSolicitacoesFornecimento.entidade.cep;
  entidade_cnpj = itemSolicitacoesFornecimento.entidade.cnpj;
  entidade_telefone = itemSolicitacoesFornecimento.entidade.telefone;
  entidade_email = itemSolicitacoesFornecimento.entidade.email;
  entidade_site = itemSolicitacoesFornecimento.entidade.site;
  numeroEmpenho = null;
  anoEmpenho = null;
  
 
    fonteInteracoesContabilidade = Dados.contratos.v1.interacoesContabilidade;
    
    filtroInteracoesContabilidade = "solicitacaoFornecimento.id = $idSolicitacao";    
    
    dadosInteracoesContabilidade = fonteInteracoesContabilidade.busca(criterio: filtroInteracoesContabilidade,campos: "id")
    
    percorrer (dadosInteracoesContabilidade) { itemInteracoesContabilidade ->
      idInteracao = itemInteracoesContabilidade.id;
      
     
      
      fonteEmpenhos = Dados.contratos.v1.empenhos;
      
      filtroEmpenhos = "integracaoContabilDados.interacaoContabilidade.id = $idInteracao"
      
      dadosEmpenhos = fonteEmpenhos.busca(criterio: filtroEmpenhos, campos: "numeroEmpenho,anoEmpenho")
      
      percorrer (dadosEmpenhos) { itemEmpenhos ->
        
        numeroEmpenho = itemEmpenhos.numeroEmpenho;
        anoEmpenho = itemEmpenhos.anoEmpenho;
        
      }
    }
  
  fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
  
  filtroItens = "solicitacaoFornecimento.id = $idSolicitacao"
  
  dadosItens = fonteItens.busca(criterio:filtroItens, campos: "id, material(descricao),quantidade, valorUnitario, valorTotal,valorTotalAnulado")
  
  
  
  percorrer (dadosItens) { itemItens ->
    
    quantidade = itemItens.quantidade;
    valorUnitario = itemItens.valorUnitario;
    valorTotal = itemItens.valorTotal;
    material = itemItens.material.descricao;
    valorTotalAnulado = itemItens.valorTotalAnulado
    
   
 
    fonte.inserirLinha([ 
      entidade_endereco : entidade_endereco,
      entidade_numero: entidade_numero,
      entidade_bairro: entidade_bairro,
      entidade_nomeMunicipio: entidade_nomeMunicipio,
      entidade_nomeEstado: entidade_nomeEstado,
      entidade_cep: entidade_cep,
      entidade_cnpj: entidade_cnpj,
      entidade_telefone: entidade_telefone,
      entidade_email: entidade_email,
      entidade_site: entidade_site,
      orgao : orgao,
      fornecedor : fornecedor,
      cpfCNPJ : cpfCNPJ,
      quantidade: quantidade,
      valorTotal: valorTotal,
      valorUnitario: valorUnitario,
      valorTotalAnulado:valorTotalAnulado,
      idSolicitacao: idSolicitacao,
      material: material,
      numeroEmpenho:numeroEmpenho, 
      anoEmpenho:anoEmpenho
    ]);
/*
    imprimir "orgao: $orgao"
    imprimir "fornecedor: $fornecedor"
    imprimir "cpfCNPJ: $cpfCNPJ"
    imprimir "quantidade: $quantidade"
    imprimir "valorTotal: $valorTotal"
    imprimir "valorUnitario: $valorUnitario"
    imprimir "material: $material"
    imprimir "numeroEmpenho: $numeroEmpenho"
    imprimir "anoEmpenho: $anoEmpenho"
    imprimir"/--------------------------------------------------------------/"
*/
    
  }
  
  
}

retornar fonte;