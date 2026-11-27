// Gera a definição da fonte de dados dinâmica
esquema = [
  responsavelAlmoxarifadoNome: Esquema.caracter,
  responsavelAlmoxarifadoMatricula: Esquema.caracter,
  contadorNome: Esquema.caracter,
  contadorMatricula: Esquema.caracter,
  contadorCRC: Esquema.caracter,
  tipo: Esquema.caracter,
  saldoInicial: Esquema.numero,
  compras: Esquema.numero,
  doacoesTransferencias: Esquema.numero,
  requisicaoUso: Esquema.numero,
  baixaPerdaAjustes: Esquema.numero,
  saldoFinal: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

//Organiza os parâmetros
p_entidade = parametros.entidade.selecionado.valor;
p_almoxarifado = parametros.almoxarifado?.selecionado?.valor?:0;
p_ano = parametros.exercicio.valor;
p_contador = parametros.contador?.selecionado?.valor?:0;
p_contadorCRC = parametros.contadorCRC?.valor?:"";
p_responsavel = parametros.responsavelAlmoxarifado?.selecionado?.valor?:0; 
p_guardaParidade = parametros.guardaParidade?.selecionado?.valor?:"";
dataInicial = Datas.dataHora(p_ano,1,1,00,00).formatar("yyyy-MM-dd HH:mm:ss");
dataFinal = Datas.dataHora(p_ano,12,31,23,59).formatar("yyyy-MM-dd HH:mm:ss");

//Declara as variáveis
mapaMovimentos = [:];
contadorNome = "";
contadorMatricula = "";
contador = "";
responsavelAlmoxarifadoNome = "";
responsavelAlmoxarifadoMatricula = "";

//INICIO DA BUSCA DOS DADOS DO CONTADOR
fonteResponsaveis = Dados.almoxarifado.v1.pessoas.responsaveis;
filtroResponsaveis = "id = $p_contador";
dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "matricula, pessoa(nome), complementoFuncao")

percorrer (dadosResponsaveis) { itemResponsaveis ->
  contadorNome = itemResponsaveis.pessoa.nome;
  contadorMatricula = itemResponsaveis.matricula;
  contador = itemResponsaveis.complementoFuncao;
}
//FIM DA BUSCA DOS DADOS DO CONTADOR
//INICO DA BUSCA DOS DADOS DO RESPONSAVEL PELO ALMOXARIFADO
fonteResponsaveis = Dados.almoxarifado.v1.pessoas.responsaveis;
filtroResponsaveis = "id = $p_responsavel";
dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "matricula, pessoa(nome)")

percorrer (dadosResponsaveis) { itemResponsaveis ->
  responsavelAlmoxarifadoNome = itemResponsaveis.pessoa.nome;
  responsavelAlmoxarifadoMatricula = itemResponsaveis.matricula;
}
//FIM DA BUSCA DOS DADOS DO RESPONSAVEL PELO ALMOXARIFADO
fonteMA = Dados.almoxarifado.v1.movimentoAlmoxarifado;
camposMA = "almoxarifado(responsavel(matricula, pessoa(nome)))";
camposMA += ", material(tipoMaterial,id), tipoMovimento";
camposMA += ", entradaMaterial(naturezaMovimentacao(classificacao))";
camposMA += ", saidaMaterial(naturezaMovimentacao(classificacao))";
camposMA += ", valorTotalMovimento, quantidadeMovimento, valorUnitarioMovimento, dataHoraMovimento, saldoFinanceiro";

//OBS: valorTotalMovimento está com diferença de arredondamento com os relatórios da Betha

criterioMA = "entidade.id = $p_entidade and dataHoraMovimento <= '$dataFinal'";
se(p_almoxarifado != 0){
  criterioMA += " and almoxarifado.id = $p_almoxarifado"
}

se(parametros.p_saldoPreenchido.selecionado.valor == "SIM"){
  criterioMA += " and dataHoraMovimento >= '$dataInicial'"
}

dadosMA = fonteMA.busca(campos: camposMA, criterio: criterioMA, ordenacao:"dataHoraMovimento asc")

percorrer (dadosMA) { mov ->
  chaveTeste = [tipo:mov.material.tipoMaterial,material:mov.material.id]
  
  //CÁLCULO DO SALDO INICIAL
  se (mov.dataHoraMovimento.formatar("yyyy") < "$p_ano"){
    chaveMovimentos = [
      tipo: mov.material.tipoMaterial
    ]
    
    se(mov.tipoMovimento == "ENTRADA"){
      se(mapaMovimentos[chaveMovimentos]){
        mapaMovimentos[chaveMovimentos].saldoInicial += mov.valorTotalMovimento
      }senao{
        mapaMovimentos[chaveMovimentos] = [
          saldoInicial: mov.valorTotalMovimento,
          compras: 0,
          doacoesTransferencias: 0,
          requisicaoUso: 0,
          baixaPerdaAjustes: 0,
          saldoFinal: 0
        ]
      }
    }senao{
      se(mapaMovimentos[chaveMovimentos]){
        mapaMovimentos[chaveMovimentos].saldoInicial -= mov.valorTotalMovimento
      }senao{
        mapaMovimentos[chaveMovimentos] = [
          saldoInicial: -mov.valorTotalMovimento,
          compras: 0,
          doacoesTransferencias: 0,
          requisicaoUso: 0,
          baixaPerdaAjustes: 0,
          saldoFinal: 0
        ]
      }
    }
  }senao{    
    // CALCULO DAS MOVIMENTAÇÕES DE ENTRADA E SAÍDA DO EXERCÍCIO
    somaCompra = 0;
    somaDoacoesTransferencias = 0;
    somaRequisicaoUso = 0;
    somaBaixaPerdaAjustes = 0;
    
    chaveMovimentos = [
      tipo: mov.material.tipoMaterial
    ];
    
    se(mov.tipoMovimento == "ENTRADA"){
      se(mov.entradaMaterial.naturezaMovimentacao.classificacao in ['DOACAO', 'TRANSFERENCIA']){
        somaDoacoesTransferencias = mov.valorTotalMovimento;
      } senao {
        somaCompra = mov.valorTotalMovimento;
      }
    }senao{
      se(mov.saidaMaterial.naturezaMovimentacao.classificacao in ['PERDA', 'AJUSTE_INVENTARIO', 'AJUSTE_ESTOQUE']){
        somaBaixaPerdaAjustes = mov.valorTotalMovimento;
      } senao {
        somaRequisicaoUso = mov.valorTotalMovimento;
      }      
    }
    
    se(mapaMovimentos[chaveMovimentos]){
      mapaMovimentos[chaveMovimentos].compras += somaCompra;
      mapaMovimentos[chaveMovimentos].doacoesTransferencias += somaDoacoesTransferencias;
      mapaMovimentos[chaveMovimentos].requisicaoUso += somaRequisicaoUso
      mapaMovimentos[chaveMovimentos].baixaPerdaAjustes += somaBaixaPerdaAjustes
    }senao{
      mapaMovimentos[chaveMovimentos] = [
        saldoInicial: 0,
        compras: somaCompra,
        doacoesTransferencias: somaDoacoesTransferencias,
        requisicaoUso: somaRequisicaoUso,
        baixaPerdaAjustes: somaBaixaPerdaAjustes,
        saldoFinal: 0
      ]
    }
  }
  
  //CÁLCULO DO SALDO FINAL
  chaveMovimentos = [
    tipo: mov.material.tipoMaterial
  ];
  
  se(mov.tipoMovimento == "ENTRADA"){
    se(mapaMovimentos[chaveMovimentos]){
      mapaMovimentos[chaveMovimentos].saldoFinal += mov.valorTotalMovimento
    }senao{
      mapaMovimentos[chaveMovimentos] = [
        saldoInicial: 0,
        compras: 0,
        doacoesTransferencias: 0,
        requisicaoUso: 0,
        baixaPerdaAjustes: 0,
        saldoFinal: mov.valorTotalMovimento
      ]
    }
  }senao{
    se(mapaMovimentos[chaveMovimentos]){
      mapaMovimentos[chaveMovimentos].saldoFinal -= mov.valorTotalMovimento
    }senao{
      mapaMovimentos[chaveMovimentos] = [
        saldoInicial: 0,
        compras: 0,
        doacoesTransferencias: 0,
        requisicaoUso: 0,
        baixaPerdaAjustes: 0,
        saldoFinal: -mov.valorTotalMovimento
      ]
    }
  } 
}

imprimir 'Retorno da fonte dinamica:'
mapaMovimentos.each{ k, v ->  
  se (k.tipo=='MATERIAL'){ 
    tipoMat = 'CONSUMO'
  }senao{
    tipoMat = k.tipo
  }
  
  switch(tipoMat) {
    case "CONSUMO":
    tipoMat = "MATERIAL DE CONSUMO"
    break;
    case "PERMANENTE":
    tipoMat = "MATERIAL PERMANENTE"
    break;
    case "SERVICO":
    tipoMat = "SERVIÇO"
    break;
  }
  imprimir tipoMat
  
  // escolhendo entre usar saldo inicial calculado ou saldo inicial preenchido nos parâmetros
  saldoInicial = 0
  switch(tipoMat){
    case "MATERIAL DE CONSUMO" : saldoInicial = parametros.p_saldoAnteriorConsumo.valor?:v.saldoInicial; break;
    case "MATERIAL PERMANENTE" : saldoInicial = parametros.p_saldoAnteriorPermanente.valor?:v.saldoInicial; break;
    case "SERVIÇO" : saldoInicial = parametros.p_saldoAnteriorServico.valor?:v.saldoInicial; break;
  }
  
  linha = [
    responsavelAlmoxarifadoNome: responsavelAlmoxarifadoNome,
    responsavelAlmoxarifadoMatricula: responsavelAlmoxarifadoMatricula,
    contadorNome: contadorNome,
    contadorMatricula: contadorMatricula,
    contador: contador,
    contadorCRC: p_contadorCRC,
    tipo: tipoMat,
    // saldo inicial
    saldoInicial: saldoInicial,
    // entradas
    compras: v.compras,
    doacoesTransferencias: v.doacoesTransferencias,
    // saídas
    requisicaoUso: v.requisicaoUso,
    baixaPerdaAjustes: v.baixaPerdaAjustes,
    // saldo final
    saldoFinal: saldoInicial + v.compras + v.doacoesTransferencias - v.requisicaoUso - v.baixaPerdaAjustes
  ]
  
  fonte.inserirLinha(linha);
}

retornar fonte;