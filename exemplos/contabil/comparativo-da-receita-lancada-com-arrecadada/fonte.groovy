// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  mascara : Esquema.caracter,
  descricao : Esquema.caracter,
  valorLancamentoReceita : Esquema.numero,
  arrecadadaMes : Esquema.numero,
  arrecadadaAte : Esquema.numero,
  diferencaSaldo : Esquema.numero,
  totalValorLancamentoReceita : Esquema.numero,
  totalArrecadadoMes : Esquema.numero,
  totalArrecadadoAte : Esquema.numero,
  totalDiferencaSaldo : Esquema.numero,
  siaficIdentificacao : Esquema.caracter,
  listaAssinaturas: Esquema.lista(
                Esquema.objeto([
                        nome: Esquema.caracter,
                        cpf: Esquema.caracter,
                        funcao: Esquema.caracter,
                        complemento: Esquema.caracter
                ]))
];

fonteDinamica = Dados.dinamico.v2.novo(esquema);

totalValorLancamentoReceita = 0.0;
totalArrecadadoMes = 0.0;
totalArrecadadoAte = 0.0;
totalDiferencaSaldo = 0.0;
def listaAssinaturas = [] 


// closure para mapas
alimentacaoMapas = { mapaReceitasLancadas,chave,detalharSintetico,valorLancamentoReceita,valorAnulacaoLancamentoReceita,arrecadadaMes,arrecadadaAte,anulacaoArrecadacaoMes,anulacaoArrecadacaoAte -> 
  
  descricaoAux = "";
  se(detalharSintetico == "S"){
    descricaoAux = (Caracteres.repetir(" ",chave.nivel) + chave.descricao);
  }senao{
    descricaoAux = chave.descricao;
  }
  // verifica o mapa para agrupamento
  se(mapaReceitasLancadas[chave]){
    mapaReceitasLancadas[chave] << [
      valorLancamentoReceita : mapaReceitasLancadas[chave].valorLancamentoReceita + valorLancamentoReceita,
      valorAnulacaoLancamentoReceita : mapaReceitasLancadas[chave].valorAnulacaoLancamentoReceita + valorAnulacaoLancamentoReceita,
      arrecadadaMes : mapaReceitasLancadas[chave].arrecadadaMes + arrecadadaMes,
      arrecadadaAte : mapaReceitasLancadas[chave].arrecadadaAte + arrecadadaAte,
      anulacaoArrecadacaoMes : mapaReceitasLancadas[chave].anulacaoArrecadacaoMes + anulacaoArrecadacaoMes,
      anulacaoArrecadacaoAte : mapaReceitasLancadas[chave].anulacaoArrecadacaoAte + anulacaoArrecadacaoAte
    ]
  }senao{
    mapaReceitasLancadas[chave] = [
      mascara : chave.mascara,
      descricao : descricaoAux,
      valorLancamentoReceita : valorLancamentoReceita,
      valorAnulacaoLancamentoReceita : valorAnulacaoLancamentoReceita,
      arrecadadaMes : arrecadadaMes,
      arrecadadaAte : arrecadadaAte,
      anulacaoArrecadacaoMes : anulacaoArrecadacaoMes,
      anulacaoArrecadacaoAte : anulacaoArrecadacaoAte
    ]
  }
  
  retornar  mapaReceitasLancadas
}

// PARAMETROS 
exercicio = parametros.exercicio.valor;
mesParametro = Integer.valueOf(parametros.mes.valor);
detalharSintetico = parametros.detalharSintetico.valor;
consolidado = parametros.consolidado.valor;
entidade = parametros.entidade?.valor?:"";
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;
imprimir "codigoAssinatura : $codigoAssinatura"

listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
marcaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);

// criando as datas para execução do criterio;
dataInicioPeriodo = Datas.data(exercicio,1,1).formatar('yyyy-MM-dd');
se(mesParametro == 12){
  dataFimPeriodo = Datas.data(exercicio,mesParametro,31).formatar('yyyy-MM-dd');
}senao{
  dataFimPeriodo = (Datas.data(exercicio,(mesParametro+1),1)-1).formatar('yyyy-MM-dd');
}

imprimir dataInicioPeriodo
imprimir dataFimPeriodo

fonte = Dados.contabilidade.v1.receitas.arrecadacoesOrcamentarias;

camposFonte = "entidade(id,nome),exercicio.ano,lancada,valor,totalDeducoes,"
camposFonte += "arrecadacao(data),"
camposFonte += "receitaOrcamentaria.natureza(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 1  
camposFonte += "receitaOrcamentaria.natureza.naturezaReceitaPai(id,numero,descricao,nivel),"// niveis de naturezas e seus pais 2  
camposFonte += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 3  
camposFonte += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 4  
camposFonte += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 5  
camposFonte += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 6
camposFonte += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 7
camposFonte += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 8
camposFonte += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 9
camposFonte += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)" // niveis de naturezas e seus pais 10

criterioFonte = "exercicio.ano = $exercicio and arrecadacao.estadoCadastro.estado = 'PRONTO' and arrecadacao.data >= $dataInicioPeriodo and arrecadacao.data <= $dataFimPeriodo";
se(consolidado == "N"){
	criterioFonte += " and entidade.id in ($entidade)";
}

fonte = fonte.busca(campos:camposFonte,criterio:criterioFonte);
mapaReceitasLancadas = [:];

percorrer(fonte){ receitaLancada -> 
  // só procegue se for receita lançada
  se(receitaLancada.lancada == false){continuar();}
  valorLancamentoReceita = 0.0;
  valorAnulacaoLancamentoReceita = 0.0;
  valorReceitaLancadaMes = 0.0;
  valorReceitaLancadaAte = receitaLancada.valor;
  valorAnulacaoReceitaLancadaMes = 0.0;
  valorAnulacaoReceitaLancadaAte = 0.0;
  // atribui a variavel valorReceitaLancadaMes se o mes da data da arrecadação é igual ao mes informado no parâmetro
  se(Datas.mes(receitaLancada.arrecadacao.data) == mesParametro){valorReceitaLancadaMes = receitaLancada.valor}
  
  // alimentação dos totais
	totalValorLancamentoReceita = totalValorLancamentoReceita + (valorLancamentoReceita - valorAnulacaoLancamentoReceita)
	totalArrecadadoMes = totalArrecadadoMes + ( valorReceitaLancadaMes - valorAnulacaoReceitaLancadaMes)
	totalArrecadadoAte = totalArrecadadoAte + ( valorReceitaLancadaAte - valorAnulacaoReceitaLancadaAte )
	totalDiferencaSaldo = totalDiferencaSaldo + (totalValorLancamentoReceita - totalArrecadadoAte)
  // fim dos totais
  
  //criando a chave para o mapa
  chave = [
    mascara : receitaLancada.receitaOrcamentaria.natureza.numero,
    descricao : receitaLancada.receitaOrcamentaria.natureza.descricao,
    nivel: receitaLancada.receitaOrcamentaria.natureza.nivel
  ];
  
  // faz a execução da closure para a analitica
  mapaReceitasLancadas = alimentacaoMapas(mapaReceitasLancadas,chave,detalharSintetico,valorLancamentoReceita,valorAnulacaoLancamentoReceita,valorReceitaLancadaMes,valorReceitaLancadaAte,valorAnulacaoReceitaLancadaMes,valorAnulacaoReceitaLancadaAte);
  
  se(detalharSintetico == "S"){
    listaNaturezasPai = [];
    receitasAux1 = receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.id
    receitasAux2 = receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux3 = receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux4 = receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux5 = receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux6 = receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux7 = receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux8 = receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux9 = receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    
    se(receitasAux1 != 0){
      listaNaturezasPai << [
        mascara: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.numero,
        descricao: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.descricao,
        nivel: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.nivel
      ];
    }
    se(receitasAux2 != 0){
      listaNaturezasPai << [
        mascara: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.descricao,
        nivel: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.nivel				
      ];
    }
    se(receitasAux3 != 0){
      listaNaturezasPai << [
        mascara: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
        nivel: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel 
      ];
    }	
    se(receitasAux4 != 0){
      listaNaturezasPai << [
        mascara: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux5 != 0){
      listaNaturezasPai << [
        mascara: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux6 != 0){
      listaNaturezasPai << [
        mascara: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux7 != 0){
      listaNaturezasPai << [
        mascara: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux8 != 0){
      listaNaturezasPai << [
        mascara: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux9 != 0){
      listaNaturezasPai << [
        mascara: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: receitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }
    
    // percorrer para gerar as naturezas sinteticas
    percorrer(listaNaturezasPai){
      chave = [
        mascara : item.mascara,
        descricao : item.descricao,
        nivel: item.nivel
      ]
      // chama a função para executar o agrupamento das informações no mapa
      mapaReceitasLancadas = alimentacaoMapas(mapaReceitasLancadas,chave,detalharSintetico,valorLancamentoReceita,valorAnulacaoLancamentoReceita,valorReceitaLancadaMes,valorReceitaLancadaAte,valorAnulacaoReceitaLancadaMes,valorAnulacaoReceitaLancadaAte);
    }
    
  }
  
  //parar();
  
  // imprimir receitaLancada;
  // imprimir "_______________"
}


// ANULAÇÕES DE ANULAÇÕES ORCAMENTARIAS DO TIPO LANÇADA


fonteAnulacaoReceitaArrecadacao = Dados.contabilidade.v1.receitas.anulacoes.ArrecadacoesOrcamentarias;

camposAnulacaoReceitaArrecadacao = "receitaArrecadacao.lancada,valor,exercicio.ano,entidade.id,"
camposAnulacaoReceitaArrecadacao += "anulacaoArrecadacao.anulacao.data,anulacaoArrecadacao.estadoCadastro.estado,"
camposAnulacaoReceitaArrecadacao += "receitaOrcamentaria.natureza(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 1  
camposAnulacaoReceitaArrecadacao += "receitaOrcamentaria.natureza.naturezaReceitaPai(id,numero,descricao,nivel),"// niveis de naturezas e seus pais 2  
camposAnulacaoReceitaArrecadacao += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 3  
camposAnulacaoReceitaArrecadacao += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 4  
camposAnulacaoReceitaArrecadacao += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 5  
camposAnulacaoReceitaArrecadacao += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 6
camposAnulacaoReceitaArrecadacao += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 7
camposAnulacaoReceitaArrecadacao += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 8
camposAnulacaoReceitaArrecadacao += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 9
camposAnulacaoReceitaArrecadacao += "receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)" // niveis de naturezas e seus pais 10

criterioAnulacaoReceitaArrecadacao = "exercicio.ano = $exercicio and anulacaoArrecadacao.estadoCadastro.estado = 'PRONTO' and anulacaoArrecadacao.anulacao.data >= $dataInicioPeriodo and anulacaoArrecadacao.anulacao.data <= $dataFimPeriodo";
se(consolidado == "N"){
	criterioAnulacaoReceitaArrecadacao += " and entidade.id in ($entidade)";
}

fonteAnulacaoReceitaArrecadacao = fonteAnulacaoReceitaArrecadacao.busca(campos:camposAnulacaoReceitaArrecadacao,criterio:criterioAnulacaoReceitaArrecadacao);

percorrer(fonteAnulacaoReceitaArrecadacao){ anulacaoReceitaLancada -> 
  // só procegue se for receita lançada
  se(anulacaoReceitaLancada.receitaArrecadacao.lancada == false){continuar();}
  valorLancamentoReceita = 0.0;
  valorAnulacaoLancamentoReceita = 0.0;
  valorReceitaLancadaMes = 0.0;
  valorReceitaLancadaAte = 0.0;
  valorAnulacaoReceitaLancadaMes = 0.0;
  valorAnulacaoReceitaLancadaAte = anulacaoReceitaLancada.valor;
  // atribui a variavel valorReceitaLancadaMes se o mes da data da arrecadação é igual ao mes informado no parâmetro
  se(Datas.mes(anulacaoReceitaLancada.anulacaoArrecadacao.anulacao.data) == mesParametro){valorReceitaLancadaMes = anulacaoReceitaLancada.valor}
  
	// alimentação dos totais
		totalValorLancamentoReceita = totalValorLancamentoReceita + (valorLancamentoReceita - valorAnulacaoLancamentoReceita)
		totalArrecadadoMes = totalArrecadadoMes + ( valorReceitaLancadaMes - valorAnulacaoReceitaLancadaMes)
		totalArrecadadoAte = totalArrecadadoAte + ( valorReceitaLancadaAte - valorAnulacaoReceitaLancadaAte )
		totalDiferencaSaldo = totalDiferencaSaldo + (totalValorLancamentoReceita - totalArrecadadoAte)
	// fim dos totais
  
  
  //criando a chave para o mapa
  chave = [
    mascara : anulacaoReceitaLancada.receitaOrcamentaria.natureza.numero,
    descricao : anulacaoReceitaLancada.receitaOrcamentaria.natureza.descricao,
    nivel: anulacaoReceitaLancada.receitaOrcamentaria.natureza.nivel
  ];
  
  // faz a execução da closure para a analitica
  mapaReceitasLancadas = alimentacaoMapas(mapaReceitasLancadas,chave,detalharSintetico,valorLancamentoReceita,valorAnulacaoLancamentoReceita,valorReceitaLancadaMes,valorReceitaLancadaAte,valorAnulacaoReceitaLancadaMes,valorAnulacaoReceitaLancadaAte);
  
  se(detalharSintetico == "S"){
    listaNaturezasPai = [];
    receitasAux1 = anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.id
    receitasAux2 = anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux3 = anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux4 = anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux5 = anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux6 = anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux7 = anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux8 = anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux9 = anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    
    se(receitasAux1 != 0){
      listaNaturezasPai << [
        mascara: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.numero,
        descricao: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.descricao,
        nivel: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.nivel
      ];
    }
    se(receitasAux2 != 0){
      listaNaturezasPai << [
        mascara: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.descricao,
        nivel: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.nivel				
      ];
    }
    se(receitasAux3 != 0){
      listaNaturezasPai << [
        mascara: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
        nivel: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel 
      ];
    }	
    se(receitasAux4 != 0){
      listaNaturezasPai << [
        mascara: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux5 != 0){
      listaNaturezasPai << [
        mascara: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux6 != 0){
      listaNaturezasPai << [
        mascara: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux7 != 0){
      listaNaturezasPai << [
        mascara: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux8 != 0){
      listaNaturezasPai << [
        mascara: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux9 != 0){
      listaNaturezasPai << [
        mascara: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoReceitaLancada.receitaOrcamentaria.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }
    
    // percorrer para gerar as naturezas sinteticas
    percorrer(listaNaturezasPai){
      chave = [
        mascara : item.mascara,
        descricao : item.descricao,
        nivel: item.nivel
      ]
      // chama a função para executar o agrupamento das informações no mapa
      mapaReceitasLancadas = alimentacaoMapas(mapaReceitasLancadas,chave,detalharSintetico,valorLancamentoReceita,valorAnulacaoLancamentoReceita,valorReceitaLancadaMes,valorReceitaLancadaAte,valorAnulacaoReceitaLancadaMes,valorAnulacaoReceitaLancadaAte);
    }
    
  }
}



// LANCAMENTO DA RECEITA


fonteLancamentoReceita = Dados.contabilidade.v1.lancamentosReceitas;

camposLancamentoReceita = "data,valor,exercicio.ano,estadoCadastro.estado,entidade.id,"
camposLancamentoReceita += "receita.natureza(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 1  
camposLancamentoReceita += "receita.natureza.naturezaReceitaPai(id,numero,descricao,nivel),"// niveis de naturezas e seus pais 2  
camposLancamentoReceita += "receita.natureza.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 3  
camposLancamentoReceita += "receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 4  
camposLancamentoReceita += "receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 5  
camposLancamentoReceita += "receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 6
camposLancamentoReceita += "receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 7
camposLancamentoReceita += "receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 8
camposLancamentoReceita += "receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 9
camposLancamentoReceita += "receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)" // niveis de naturezas e seus pais 10

criterioLancamentoReceita = "exercicio.ano = $exercicio and estadoCadastro.estado = 'PRONTO' and data >= $dataInicioPeriodo and data <= $dataFimPeriodo";
se(consolidado == "N"){
	 criterioLancamentoReceita += " and entidade.id in ($entidade)";
}

fonteLancamentoReceita = fonteLancamentoReceita.busca(campos:camposLancamentoReceita,criterio:criterioLancamentoReceita);

percorrer(fonteLancamentoReceita){ lancamentoReceita -> 
  // só procegue se for receita lançada
  valorLancamentoReceita = lancamentoReceita.valor;
  valorAnulacaoLancamentoReceita = 0.0;
  valorReceitaLancadaMes = 0.0;
  valorReceitaLancadaAte = 0.0;
  valorAnulacaoReceitaLancadaMes = 0.0;
  valorAnulacaoReceitaLancadaAte = 0.0;
  
	// alimentação dos totais
		totalValorLancamentoReceita = totalValorLancamentoReceita + (valorLancamentoReceita - valorAnulacaoLancamentoReceita)
		totalArrecadadoMes = totalArrecadadoMes + ( valorReceitaLancadaMes - valorAnulacaoReceitaLancadaMes)
		totalArrecadadoAte = totalArrecadadoAte + ( valorReceitaLancadaAte - valorAnulacaoReceitaLancadaAte )
		// totalDiferencaSaldo = totalDiferencaSaldo + (totalValorLancamentoReceita - totalArrecadadoAte)
	// fim dos totais
  
  //criando a chave para o mapa
  chave = [
    mascara : lancamentoReceita.receita.natureza.numero,
    descricao : lancamentoReceita.receita.natureza.descricao,
    nivel: lancamentoReceita.receita.natureza.nivel
  ];
  
  // faz a execução da closure para a analitica
  mapaReceitasLancadas = alimentacaoMapas(mapaReceitasLancadas,chave,detalharSintetico,valorLancamentoReceita,valorAnulacaoLancamentoReceita,valorReceitaLancadaMes,valorReceitaLancadaAte,valorAnulacaoReceitaLancadaMes,valorAnulacaoReceitaLancadaAte);
  
  se(detalharSintetico == "S"){
    listaNaturezasPai = [];
    receitasAux1 = lancamentoReceita.receita.natureza.naturezaReceitaPai.id
    receitasAux2 = lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux3 = lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux4 = lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux5 = lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux6 = lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux7 = lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux8 = lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux9 = lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    
    se(receitasAux1 != 0){
      listaNaturezasPai << [
        mascara: lancamentoReceita.receita.natureza.naturezaReceitaPai.numero,
        descricao: lancamentoReceita.receita.natureza.naturezaReceitaPai.descricao,
        nivel: lancamentoReceita.receita.natureza.naturezaReceitaPai.nivel
      ];
    }
    se(receitasAux2 != 0){
      listaNaturezasPai << [
        mascara: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.descricao,
        nivel: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.nivel				
      ];
    }
    se(receitasAux3 != 0){
      listaNaturezasPai << [
        mascara: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
        nivel: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel 
      ];
    }	
    se(receitasAux4 != 0){
      listaNaturezasPai << [
        mascara: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux5 != 0){
      listaNaturezasPai << [
        mascara: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux6 != 0){
      listaNaturezasPai << [
        mascara: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux7 != 0){
      listaNaturezasPai << [
        mascara: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux8 != 0){
      listaNaturezasPai << [
        mascara: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux9 != 0){
      listaNaturezasPai << [
        mascara: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }
    
    // percorrer para gerar as naturezas sinteticas
    percorrer(listaNaturezasPai){
      chave = [
        mascara : item.mascara,
        descricao : item.descricao,
        nivel: item.nivel
      ]
      // chama a função para executar o agrupamento das informações no mapa
      mapaReceitasLancadas = alimentacaoMapas(mapaReceitasLancadas,chave,detalharSintetico,valorLancamentoReceita,valorAnulacaoLancamentoReceita,valorReceitaLancadaMes,valorReceitaLancadaAte,valorAnulacaoReceitaLancadaMes,valorAnulacaoReceitaLancadaAte);
    }
    
  }
}



// ANULAÇÕES DE LANCAMENTO DA RECEITA


fonteAnulacaoLancamentoReceita = Dados.contabilidade.v1.anulacoes.lancamentosReceitas;

camposAnulacaoLancamentoReceita = "anulacao.data,anulacao.valor,anulacao.exercicio.ano,anulacao.entidade.id,"
camposAnulacaoLancamentoReceita += "lancamentoReceita.receita.natureza(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 1  
camposAnulacaoLancamentoReceita += "lancamentoReceita.receita.natureza.naturezaReceitaPai(id,numero,descricao,nivel),"// niveis de naturezas e seus pais 2  
camposAnulacaoLancamentoReceita += "lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 3  
camposAnulacaoLancamentoReceita += "lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 4  
camposAnulacaoLancamentoReceita += "lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 5  
camposAnulacaoLancamentoReceita += "lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 6
camposAnulacaoLancamentoReceita += "lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 7
camposAnulacaoLancamentoReceita += "lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 8
camposAnulacaoLancamentoReceita += "lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)," // niveis de naturezas e seus pais 9
camposAnulacaoLancamentoReceita += "lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai(id,numero,descricao,nivel)" // niveis de naturezas e seus pais 10

criterioAnulacaoLancamentoReceita = "anulacao.exercicio.ano = $exercicio and anulacao.data >= $dataInicioPeriodo and anulacao.data <= $dataFimPeriodo";
se(consolidado == "N"){
	 criterioAnulacaoLancamentoReceita += " and anulacao.entidade.id in ($entidade)";
}

fonteAnulacaoLancamentoReceita = fonteAnulacaoLancamentoReceita.busca(campos:camposAnulacaoLancamentoReceita,criterio:criterioAnulacaoLancamentoReceita);

percorrer(fonteAnulacaoLancamentoReceita){ anulacaoLancamentoReceita -> 
  
  valorLancamentoReceita = 0.0;
  valorAnulacaoLancamentoReceita = anulacaoLancamentoReceita.anulacao.valor;
  valorReceitaLancadaMes = 0.0;
  valorReceitaLancadaAte = 0.0;
  valorAnulacaoReceitaLancadaMes = 0.0;
  valorAnulacaoReceitaLancadaAte = 0.0;

	// alimentação dos totais
		totalValorLancamentoReceita = totalValorLancamentoReceita + (valorLancamentoReceita - valorAnulacaoLancamentoReceita)
		totalArrecadadoMes = totalArrecadadoMes + ( valorReceitaLancadaMes - valorAnulacaoReceitaLancadaMes)
		totalArrecadadoAte = totalArrecadadoAte + ( valorReceitaLancadaAte - valorAnulacaoReceitaLancadaAte )
		// totalDiferencaSaldo = totalDiferencaSaldo + (totalValorLancamentoReceita - totalArrecadadoAte)
	// fim dos totais
  
  //criando a chave para o mapa
  chave = [
    mascara : anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.numero,
    descricao : anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.descricao,
    nivel: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.nivel
  ];
  
  // faz a execução da closure para a analitica
  mapaReceitasLancadas = alimentacaoMapas(mapaReceitasLancadas,chave,detalharSintetico,valorLancamentoReceita,valorAnulacaoLancamentoReceita,valorReceitaLancadaMes,valorReceitaLancadaAte,valorAnulacaoReceitaLancadaMes,valorAnulacaoReceitaLancadaAte);
  
  se(detalharSintetico == "S"){
    listaNaturezasPai = [];
    receitasAux1 = anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.id
    receitasAux2 = anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux3 = anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux4 = anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux5 = anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux6 = anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux7 = anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux8 = anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    receitasAux9 = anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.id
    
    se(receitasAux1 != 0){
      listaNaturezasPai << [
        mascara: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.numero,
        descricao: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.descricao,
        nivel: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.nivel
      ];
    }
    se(receitasAux2 != 0){
      listaNaturezasPai << [
        mascara: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.descricao,
        nivel: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.nivel				
      ];
    }
    se(receitasAux3 != 0){
      listaNaturezasPai << [
        mascara: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
        nivel: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel 
      ];
    }	
    se(receitasAux4 != 0){
      listaNaturezasPai << [
        mascara: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux5 != 0){
      listaNaturezasPai << [
        mascara: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux6 != 0){
      listaNaturezasPai << [
        mascara: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux7 != 0){
      listaNaturezasPai << [
        mascara: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux8 != 0){
      listaNaturezasPai << [
        mascara: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }	
    se(receitasAux9 != 0){
      listaNaturezasPai << [
        mascara: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
        descricao: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao ,
        nivel: anulacaoLancamentoReceita.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      ];
    }
    
    // percorrer para gerar as naturezas sinteticas
    percorrer(listaNaturezasPai){
      chave = [
        mascara : item.mascara,
        descricao : item.descricao,
        nivel: item.nivel
      ]
      // chama a função para executar o agrupamento das informações no mapa
      mapaReceitasLancadas = alimentacaoMapas(mapaReceitasLancadas,chave,detalharSintetico,valorLancamentoReceita,valorAnulacaoLancamentoReceita,valorReceitaLancadaMes,valorReceitaLancadaAte,valorAnulacaoReceitaLancadaMes,valorAnulacaoReceitaLancadaAte);
    }
    
  }
}


mapaReceitasLancadas.each{ k,v -> 
  imprimir "$k >> $v"
  
  valorLancamentoReceitaAux = (v.valorLancamentoReceita - v.valorAnulacaoLancamentoReceita);
  arrecadadaMesAux = (v.arrecadadaMes - v.anulacaoArrecadacaoMes);
  arrecadadaAteAux = (v.arrecadadaAte - v.anulacaoArrecadacaoAte);
  
 
  fonteDinamica.inserirLinha([
    mascara : utilitarios.formatarCampo(marcaraNaturezaReceita,v.mascara),
    descricao : v.descricao,
    valorLancamentoReceita : valorLancamentoReceitaAux,
    arrecadadaMes : arrecadadaMesAux,
    arrecadadaAte : arrecadadaAteAux,
    diferencaSaldo :  (valorLancamentoReceitaAux - arrecadadaAteAux),
	totalValorLancamentoReceita : totalValorLancamentoReceita,
	totalArrecadadoMes : totalArrecadadoMes,
	totalArrecadadoAte : totalArrecadadoAte,
	totalDiferencaSaldo : 	(totalValorLancamentoReceita - totalArrecadadoAte),
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao : siaficIdentificacao 
  ]);
}

retornar fonteDinamica