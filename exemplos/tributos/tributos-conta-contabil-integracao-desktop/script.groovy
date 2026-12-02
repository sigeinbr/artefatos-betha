FONTE = Dados.tributos.v2;
NOME_TABELA = "Conta Contabil";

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
          descricao: "contaContabil",
          index: 0,
          exibe: true,
          tipo: "NUMERO"
        ],
        [
          descricao: "tipoArrecadacao",
          index: 1,
          exibe: true,
          tamanho:1,
          tipo: "TEXTO"
        ],
        [
          descricao: "historico",
          index: 2,
          exibe: false,
          tipo: "NUMERO"
        ],
        [
          descricao: "idCreditoCloud",
          index: 3,
          exibe: false,
          tipo: "NUMERO"
        ],
        [
          descricao: "idCreditoDesk",
          index: 4,
          exibe: false,
          tipo: "NUMERO"
        ],
        [
          descricao: "entidade",
          index: 5,
          exibe: true,
          tamanho:3,
          tipo: "TEXTO"
        ],
        
        [
          descricao: "anoConta",
          index: 6,
          exibe: true,
          tipo: "NUMERO"
          
        ],
        
        [
          descricao: "descCreditoCloud",
          index: 7,
          exibe: true,
          tamanho:225,
          tipo: "TEXTO"
          
        ],
        
        [
          descricao: "convenio",
          index: 8,
          exibe: true,
          tamanho:225,
          tipo: "TEXTO"
          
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

imprimir importarArquivo ;

/* Busca componente para importar dados a tabela auxiliar*/

se (importarArquivo == 'SIM' ) { // Deve ser configurado o parametro
  
  arquivo = Arquivo.ler(parametros.arquivo.valor, 'csv', [ encoding: 'iso-8859-1']); // Arquivo de rubricas a ser baixado
  nroLinha = 0;
  percorrer(enquanto: { arquivo.contemProximaLinha() }) {
    contaContabil ='';
    tipoArrecadacao = '';
    historico = '';
    idCreditoCloud = '';
    idCreditoDesk = '';
    entidade = '' ;
    anoConta = '';
    descCreditoCloud = '';
    convenio = '';
    nroLinha = nroLinha + 1;
    coluna = 0;
    
    linha = Arquivo.ler(arquivo.lerLinha(), 'csv', [ encoding: 'iso-8859-1', delimitador:';'])
    percorrer(enquanto: {linha.contemProximoValor()}) {
      coluna = coluna + 1;
      se (coluna == 1) {
        contaContabil = linha.lerProximoValor();
      }
      se (coluna == 2) {
        tipoArrecadacao = linha.lerProximoValor();
      }
      se (coluna == 3) {
        historico = linha.lerProximoValor();
      }
      se (coluna == 4) {
        idCreditoCloud = linha.lerProximoValor();
      }
      se (coluna == 5) {
        idCreditoDesk = linha.lerProximoValor();
      }
      se (coluna == 6) {
        entidade = linha.lerProximoValor();
      }
      se (coluna == 7) {
        anoConta = linha.lerProximoValor();
      }
      se (coluna == 8) {
        descCreditoCloud = linha.lerProximoValor();
      }
      se (coluna == 9) {
        convenio = linha.lerProximoValor();
      }
      se (coluna > 9) {
        parar();
      }
    }
    
    se(!idCreditoCloud) {
      descCredito = FONTE.creditosTributarios.busca(criterio: "id = $idCreditoCloud", primeiro: true);
      descCreditoCloud = descCredito.descricao;
    }
    fonteConvenios = FONTE.convenios;
    filtroConvenios = "id = $convenio";
    dadosConvenios = fonteConvenios.busca(criterio: filtroConvenios,campos: "descricao",primeiro:true)
    convenio = dadosConvenios.descricao;
    
    buscaTabAux = FONTE.tabelasAuxiliares.busca(criterio: "descricao = 'Conta Contabil'", primeiro: true);
    codTab =  buscaTabAux.codigoTabelaAuxiliar ;
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
      campo1: contaContabil,
      campo2: Caracteres.substituir(tipoArrecadacao, "'", ""),
      campo3: historico,
      campo4: idCreditoCloud,
      campo5: idCreditoDesk,
      campo6: Caracteres.substituir(entidade, "'", ""),
      campo7: anoConta,
      campo8: Caracteres.substituir(descCreditoCloud, "'", ""),
      campo9: convenio,
    ]);
    
  }
  
  
} senao {
  
  credTrib = FONTE.creditosTributarios.busca();
  
  percorrer (credTrib) { cred ->
    
    buscaTabAux = FONTE.tabelasAuxiliares.busca(criterio: "descricao = 'Conta Contabil'", primeiro: true);
    codTab =  buscaTabAux.codigoTabelaAuxiliar ;
    retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
      campo1: '',
      campo2: '',
      campo3: '',
      campo4: cred.id,
      campo5: cred.iReceita,
      campo6: '',
      campo7: '',
      campo8: cred.descricao,
      campo9: '', 
      
      
    ]);
  }
  
}



