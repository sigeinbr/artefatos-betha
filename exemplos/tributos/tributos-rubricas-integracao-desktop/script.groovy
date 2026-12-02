FONTE = Dados.tributos.v2;
NOME_TABELA = "Rubricas";

buscarTabela = {
  retornoBusca = FONTE.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true);
  
  se (retornoBusca.size() >= 1) {
    se (!retornoBusca?.campos) {
      suspender "A tabela auxiliar '$NOME_TABELA' está inválida! Nenhum campo encontrado.";
    }
    
    return retornoBusca;
  } senao {
    tabelaIntegracao = [
      descricao: NOME_TABELA,
      campos: [
        [
          descricao: "ano",
          index: 0,
          exibe: true,
          tipo: "NUMERO"
        ],
        [
          descricao: "rubrica",
          index: 1,
          exibe: true,
          tamanho:15,
          tipo: "TEXTO"
        ],
        [
          descricao: "descricaoRubrica",
          index: 2,
          exibe: true,
          tamanho: 255,
          tipo: "TEXTO"
        ],
        [
          descricao: "formaContabilizacao",
          index: 3,
          exibe: false,
          tamanho: 30,
          tipo: "TEXTO"
        ],
        [
          descricao: "tipoLancto",
          index: 4,
          exibe: true,
          tamanho: 50,
          tipo: "TEXTO"
        ],
        [
          descricao: "idRecDesk",
          index: 5,
          exibe: false,
          tipo: "NUMERO"
        ],
        
        [
          descricao: "idReceitaCloud",
          index: 6,
          exibe: true,
          tipo: "NUMERO"
        ],
        
        [
          descricao: "descReceitaCloud",
          index: 7,
          exibe: true,
          tamanho:100,
          tipo: "TEXTO"
        ],
        
        [
          descricao: "contaContabilRubricas",
          index: 8,
          exibe: true,
          tamanho:6,
          tipo: "TEXTO"
        ],
        
        [
          descricao: "entidade",
          index: 9,
          exibe: false,
          tipo: "NUMERO"
        ],
        
        
        
      ]
    ];
    retorno = FONTE.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
    return retorno;
  }
}

buscarTabela();

//Transforma o parâmetro em string para verificar o valor selecionado.
importarArquivo = parametros.importaArquivo.selecionado?.valor;

se (importarArquivo == 'SIM' ) {
  
  imprimir "Leitura do arquivo DSK"
  
  arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt', [ encoding: 'iso-8859-1']); // Arquivo de rubricas a ser baixado
  nroLinha = 0;
  percorrer(enquanto: { arquivo.contemProximaLinha() }) {
    ano ='';
    rubrica = '';
    desc = '';
    forma = '';
    origem = '';
    idRecDesk = '' ;
    idReceitaCloud = '';
    descReceitaCloud = '';
    contaContabilRubricas = '';
    entidade = 1;
    
    nroLinha = nroLinha + 1;
    coluna = 0;
    linha = Arquivo.ler(Caracteres.substituir(arquivo.lerLinha(),'"',''), 'csv', [ encoding: 'iso-8859-1', delimitador:';'])
    percorrer(enquanto: {linha.contemProximoValor()}) {
      coluna = coluna + 1;
      se (coluna == 1) {
        ano = linha.lerProximoValor();
      }
      se (coluna == 2) {
        rubrica = linha.lerProximoValor();
      }
      se (coluna == 3) {
        desc = linha.lerProximoValor();
      }
      se (coluna == 4) {
        forma = linha.lerProximoValor();
      }
      se (coluna == 5) {
        tipoLancto = linha.lerProximoValor();
      }
      se (coluna == 6) {
        idRecDesk = linha.lerProximoValor();
      }
      
      se (coluna == 7) {
        idReceitaCloud = linha.lerProximoValor();
      }
      
      se (coluna == 8) {
        descReceitaCloud = linha.lerProximoValor();
      }
      
      se (coluna == 9) {
        contaContabilRubricas = linha.lerProximoValor();
      }
      
      se (coluna == 10) {
        entidade =  linha.lerProximoValor();
      }
      
      
    }
    
    se(!idRecDesk) {
      fonteReceitas = FONTE.creditosTributarios.receitas;
      filtroReceitas = "iReceita = $idRecDesk"
      dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas, primeiro:true)
      idReceitaCloud =  dadosReceitas.receita.id;
    }
    
    buscaTabAux = FONTE.tabelasAuxiliares.busca(criterio: "descricao = 'Rubricas'", primeiro: true);
    
    codTab =  buscaTabAux.codigoTabelaAuxiliar ;
    
    tentar {
      retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
        campo1: ano,
        campo2: Caracteres.substituir(rubrica, "'", ""),
        campo3: Caracteres.substituir(desc, "'", ""),
        campo4: Caracteres.substituir(forma, "'", ""),
        campo5: tipoLancto,
        campo6: idRecDesk,
        campo7: idReceitaCloud,
        campo8: descReceitaCloud,
        campo9: contaContabilRubricas,
        campo10: entidade
      ]);
    } tratar {
      esperar 5000;
      imprimir 'Tentar novamente em 1 segundo';
      retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
        campo1: ano,
        campo2: Caracteres.substituir(rubrica, "'", ""),
        campo3: Caracteres.substituir(desc, "'", ""),
        campo4: Caracteres.substituir(forma, "'", ""),
        campo5: Caracteres.substituir(tipoLancto, "'", ""),
        campo6: idRecDesk,
        campo7: idReceitaCloud,
        campo8: Caracteres.substituir(descReceitaCloud, "'", ""),
        campo9: contaContabilRubricas,
        campo10:Caracteres.substituir(entidade, "'", ""),
      ]);
    }
    
  }
  
}

/*Cria tabela para arrecadações retorno do sistema SAPO*/
NOME_TABELA_INT = "Retorno Arrecadações SAPO";

buscarTabela1 = {
  retornoBusca = FONTE.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA_INT'", primeiro: true);
  
  se (retornoBusca.size() >= 1) {
    se (!retornoBusca?.campos) {
      suspender "A tabela auxiliar '$NOME_TABELA_INT' está inválida! Nenhum campo encontrado.";
    }
    
    
    return retornoBusca;
  } senao {
    tabelaIntegracao = [
      descricao: NOME_TABELA_INT,
      campos: [
        [
          descricao: "ano",
          index: 0,
          exibe: true,
          tipo: "NUMERO"
        ],
        [
          descricao: "idIntegracao",
          index: 1,
          exibe: true,
          tipo: "NUMERO"
        ],
        [
          descricao: "iArrecadacao",
          index: 2,
          exibe: true,
          tipo: "NUMERO"
        ],
        
        [
          descricao: "rubrica",
          index: 3,
          exibe: true,
          tamanho:15,
          tipo: "TEXTO"
        ],
        
        [
          descricao: "loteSAPO",
          index: 4,
          exibe: true,
          tipo: "NUMERO"
        ],
        
        [
          descricao: "hashCloud",
          index: 5,
          exibe: true,
          tamanho:32,
          tipo: "TEXTO"
        ],
        
      ]
    ];
    retorno = null;
    tentar {
      retorno = FONTE.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
    } tratar {
      esperar 5000;
      imprimir 'Tentar novamente em 1 segundo';
      retorno = FONTE.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
    }
    return retorno;
  }
}

buscarTabela1();

/*Cria tabela configurações  da integração contábil com o SAPO*/
NOME_TABELA_CONFIG= "Configuração contábil desktop";

buscarTabela2 = {
  retornoBusca = FONTE.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA_CONFIG'", primeiro: true);
  
  se (retornoBusca.size() <= 0) {
    
    tabelaIntegracao = [
      descricao: NOME_TABELA_CONFIG,
      campos: [
        [
          descricao: "Receita e dedução ?",
          index: 0,
          exibe: true,
          tamanho:3,
          tipo: "TEXTO"
        ],
        [
          descricao: "Token de integração",
          index: 1,
          exibe: true,
          tamanho:200,
          tipo: "TEXTO"
        ],
        
      ]
    ];
    retorno = null;
    tentar {
      retorno = FONTE.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
    } tratar {
      esperar 5000;
      imprimir 'Tentar novamente em 1 segundo';
      retorno = FONTE.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
    }
    return retorno;
  }
}

buscarTabela2();


buscaTabAux1 = FONTE.tabelasAuxiliares.busca(criterio: "descricao = 'Configuração contábil desktop'", primeiro: true);

codTab1 =  buscaTabAux1.codigoTabelaAuxiliar ;


retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab1], conteudo: [
  campo1: 'Sim',
  campo2: '0',
  
]);


