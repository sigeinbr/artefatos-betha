/***************************************************************************************************
PARÂMETROS
****************************************************************************************************/
p_entidade 		= parametros.p_entidade?.selecionado?.valor;
p_contratacoes 	= parametros.p_contratacoes?.valor?:nulo;
p_dataInicio 	= parametros.p_dataInicio?.valor?:nulo;
p_dataFim 		= parametros.p_dataFim?.valor?:nulo;
p_fornecedor    = parametros.p_fornecedor?.selecionado?.valor;



esquema = [
  nomeEntidade: Esquema.caracter,
  numeroCompra: Esquema.inteiro,
  dataCompra: Esquema.caracter,
  anoCompra: Esquema.caracter,
  fornecedor: Esquema.caracter,
  objeto: Esquema.caracter,
  organograma: Esquema.caracter,
  totalCompra: Esquema.numero,
  totalRecebimento: Esquema.numero ,
  saldo: Esquema.numero 
];

fonte = Dados.dinamico.v2.novo(esquema);


formataCPFCNPJ = { numero ->
  if(numero?.removeEspacos()?.length() > 0){
    numero = numero.replaceAll('[^A-Za-z0-9]', '')
    if(numero.length() == 11 && numero.isNumber()){
      mascara = ~/(\d{3})(\d{3})(\d{3})(\d{2})/
      return numero.replaceAll(mascara){
        documento, a, b, c, d ->
        "${a}.${b}.${c}-${d}"
      }
    } else if(numero.length() == 14){
      mascara = ~/([A-Za-z0-9]{2})([A-Za-z0-9]{3})([A-Za-z0-9]{3})([A-Za-z0-9]{4})([A-Za-z0-9]{2})/
      return numero.replaceAll(mascara){
        cnpj, a, b, c, d, e ->
        "${a}.${b}.${c}/${d}-${e}"
      }
    }
    return numero
  }
  return ''
}

//Formatação de datas
se(p_dataInicio) {
  parametroDtIni = Datas.data(p_dataInicio.ano, p_dataInicio.mes, p_dataInicio.dia).formatar('yyyy-MM-dd');
} senao {
  parametroDtIni = Datas.data(1800,01,01).formatar('yyyy-MM-dd');
}

se(p_dataFim){
  parametroDtFim = Datas.data(p_dataFim.ano, p_dataFim.mes, p_dataFim.dia).formatar('yyyy-MM-dd');
} senao {
  parametroDtFim =  Datas.hoje();
}


//Fonte que busca as contratações
fonteContratacoes = Dados.contratos.v1.contratacoes;

// Configura as variáveis advindas de parâmetros de seleção múltipla
se(p_entidade) { 
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor(""); 
}


se(p_fornecedor) { 
  p_fornecedor = ("" + p_fornecedor).expressao(~/[\[\]]/).substituirPor(""); 
}


criteriosCompras = "tipoInstrumento.classificacao != 'ATA' and tipoInstrumento.exigeTermo = false and origem = 'SEM_PROCESSO'";

se(p_entidade) {
  criteriosCompras += " and entidade.id in ($p_entidade)";
}

se(p_contratacoes) {
  criteriosCompras += " and sequencial = $p_contratacoes";
}

se(p_fornecedor) {
  criteriosCompras += " and fornecedor.id in ($p_fornecedor)";
}

se(p_dataInicio){
  se(p_dataFim){
    criteriosCompras += " and (dataAssinatura >= $parametroDtIni and dataAssinatura <= $parametroDtFim)";
  }
}

camposContratacoes = "id, objetoContratacao, sequencial, entidade(id, nome, nomeEstado), dataAssinatura, fornecedor(pessoa(nome,cpfCnpj))";

dadosContratacoes = fonteContratacoes.busca(criterio: criteriosCompras, campos:camposContratacoes);

for (contratacao in dadosContratacoes) {
  
  nomeEntidade = contratacao.entidade.nome + "/" + contratacao.entidade.nomeEstado
  idContratacao = contratacao.id
  numeroCompra = contratacao.sequencial
  dataCompra = contratacao.dataAssinatura.formatar('dd/MM/yyyy')
  anoCompra = contratacao.dataAssinatura.formatar('yyyy')
  objeto = contratacao.objetoContratacao
  fornecedor = contratacao.fornecedor.pessoa.nome + " (" + formataCPFCNPJ(contratacao.fornecedor.pessoa.cpfCnpj) +")"
  
  //fonte de SFs
  fonteSolicitacoesFornecimento = Dados.contratos.v1.solicitacoesFornecimento;
  
  camposSfs = "vlTotalSolFornec, organograma(configuracao(dataHoraCriacao), numero,descricao)"
  criterioSfs = "contratacao.id = $idContratacao"
  
  dadosSolicitacoesFornecimento = fonteSolicitacoesFornecimento.busca(criterio: criterioSfs, campos: camposSfs);
  
  organograma = ''
  
  totalCompra = 0;
  totalRecebimento = 0;
  saldo = 0;
  totalCompraGeral = 0;
  
  for (solicitacoesFornecimento in dadosSolicitacoesFornecimento) {
    
    //Formatar organograma
    formatarOrganograma = { organograma ->
      retorno = organograma;
      se(organograma.expressao(~/\d{10}/).equivalente()) {
        retorno = organograma.subTexto(0, 2) + "." + organograma.subTexto(2, 3) + "." + organograma.subTexto(5, 5);
      }
      
      return retorno;
      
    }
    
    
    vlSolForcen = solicitacoesFornecimento.vlTotalSolFornec
    organograma = formatarOrganograma(solicitacoesFornecimento.organograma.numero) + " - " + solicitacoesFornecimento.organograma.descricao
    
    totalCompra += vlSolForcen
    
  }
  
  
  //fonte de recebimentos
  fonteRecebimentos = Dados.contratos.v1.solicitacoesFornecimento.recebimentos;
  
  criterioRecebimentos = "solicitacaoFornecimento.contratacao.id = $idContratacao"
  
  camposRecebimentos = "solicitacaoFornecimento(vlTotalSolFornec), valorTotal";
  
  
  dadosRecebimentos = fonteRecebimentos.busca(campos: camposRecebimentos ,criterio:criterioRecebimentos  )
  
  for (recebimentos in dadosRecebimentos) { 
    
    vlrecebimento = recebimentos.valorTotal
    totalRecebimento += vlrecebimento
    
  }
  
  
  saldo = totalCompra - totalRecebimento
  
  fonte.inserirLinha([
    nomeEntidade: nomeEntidade,
    numeroCompra: numeroCompra,
    dataCompra: dataCompra,
    anoCompra: anoCompra,
    fornecedor: fornecedor,
    objeto: objeto,
    organograma: organograma,
    totalCompra: totalCompra,
    totalRecebimento: totalRecebimento,
    saldo: saldo 
  ]);
  
}

retornar fonte;