/*****************************************************************************************************
* IMPORTANTE:                                                                                         *
* Deve ser alterado a abreviatura do crédito e da receita. Neste script está sendo utilizado a       * 
* abreviatura DAS(vinculado ao econômico) e DAS-RD(vinculado a receita diversa) (Crédito e Receita), *
* logo em sua entidade deve ser utilizado as abreviatura correta                                     * 
*****************************************************************************************************/

FonteTributos = Dados.tributos.v2;

// Créditos tributários para geração dos lançamentos:
issFixo = FonteTributos.creditosTributarios.receitas.busca(
  criterio: "creditoTributario.abreviatura = 'DAS' and receita.abreviatura = 'ISS-F'", 
  primeiro: true
);
issHomologado = FonteTributos.creditosTributarios.receitas.busca(
  criterio: "creditoTributario.abreviatura = 'DAS' and receita.abreviatura = 'ISS-H'", 
  primeiro: true
);
receitasDiversas = FonteTributos.creditosTributarios.receitas.busca(
  criterio: "creditoTributario.abreviatura = 'DAS-RD' and receita.abreviatura = 'DAS-RD'", 
  primeiro: true
);
creditoRecParaIssFixo = [ id: issFixo.id, descricao: 'creditoRecParaIssFixo' ];
creditoRecParaIssHomologado = [ id: issHomologado.id, descricao: 'creditoRecParaIssHomologado' ];
creditoRecParaReceitasDiversas = [ id: receitasDiversas.id, descricao: 'creditoRecParaReceitasDiversas' ];

competencias = [:];

codigoDeclaracao = 0;
cnpjMatriz = '';
nomeContribuinte = '';
codigoTomMatriz = 0;
dataAberturaEconomico = '';
competencia = '';
numeroDas = '';
dataVencimento = '';
valorIssFixo = 0;
filiais = [];
codigoAtividade = '';

arquivo = Arquivo.ler(parametros.arquivo.valor, 'txt');
nroLinha = 0;

percorrer(enquanto: { arquivo.contemProximaLinha() }) {
  nroLinha = nroLinha + 1;
  linha = arquivo.lerLinha();
  
  inicioLinha = linha.subTexto(0, 5);
  composicao = Caracteres.dividir(linha, ~/\|/);
  
  //Identificação do contribuinte e dados da apuração
  se (inicioLinha == "00000") {
    codigoDeclaracao = composicao[1] ?: 0;
    cnpjMatriz = composicao[6];
    nomeContribuinte = composicao[7];
    codigoTomMatriz = composicao[8] ?: 0;
    dataAberturaEconomico = composicao[10];
    se (dataAberturaEconomico.tamanho() == 8) {
      dataAberturaEconomico = dataAberturaEconomico.subTexto(0,4) + '-' + dataAberturaEconomico.subTexto(4,2) + '-' + dataAberturaEconomico.subTexto(6,2);
    } senao {
      dataAberturaEconomico = '';
    }

    dataTransmissao = composicao[4];
    se (dataTransmissao.tamanho() >= 8) {
      dataTransmissao = dataTransmissao.subTexto(0,4) + '-' + dataTransmissao.subTexto(4,2) + '-' + dataTransmissao.subTexto(6,2);
    } senao {
      dataTransmissao = '';
    }

    mesAno = composicao[11];
    operacao = composicao[15];

    se (mesAno.vazio()) {
      suspender 'Competência não encontrada no arquivo.';
    }
    se (competencias[mesAno]) {
      competencia = [
        id: competencias[mesAno]
      ];
    } senao {
      respostaCompetencia = FonteTributos.competencias.busca(criterio: "anoMes = '${mesAno}'", primeiro: true);
      se (!respostaCompetencia?.id) {
        suspender "Competência '${mesAno}' não está cadastrada no Tributos Cloud";
      }
      competencias[mesAno] = respostaCompetencia.id;
      competencia = [
        id: respostaCompetencia.id
      ];
    }

    numeroDas = '';
    dataVencimento = '';
    valorIssFixo = 0;
    filiais = [];
  }
  
  //Informações do valor apurado pelo cálculo
  se (inicioLinha == "01000") {
  	numeroDas = composicao[1];
    dataVencimento = composicao[6];
    se (dataVencimento.tamanho() != 8) {
      suspender "A data de vencimento '{$dataVencimento}' não é uma data válida.";
    }
    dataVencimento = dataVencimento.subTexto(0,4) + '-' + dataVencimento.subTexto(4,2) + '-' + dataVencimento.subTexto(6,2);
  }
  
  //Receitas brutas de períodos anteriores, valor original e tributos fixos
  se (inicioLinha == "02000") {
    valorIssFixo = Numeros.numero(composicao[7].substituir(',', '.'));
  }
  
  //Informações de cada estabelecimento filial
  se (inicioLinha == "03000") {
  	cnpjFilial = composicao[1];
  	uf = composicao[2];
  	codigoTomFilial = composicao[3] ?: 0;

    filiais << [
      cnpjFilial: cnpjFilial,
      uf: uf,
      codigoTomFilial: codigoTomFilial,
      atividades: []
    ];
  }

  //Informações de cada atividade selecionada para cada estabelecimento 
  se (inicioLinha == "03100") {
  	codigoAtividade = Numeros.numero(composicao[1]);
  }
  
  //Informações detalhadas do valor da receita por atividade com percentual (faixa A). 
  se (inicioLinha == "03110") {
    codigoTomAtividade = composicao[2];
    aliquotaIssAtividade = composicao[26]; 
    valorIssAtividade = composicao[27];
    se (!valorIssAtividade.vazio()) {

      se (codigoAtividade == 0) {
        suspender "Código da atividade do Simples Nacional não encontrado no arquivo."
      }

      atividade = [
        codigoSimplesAtividade: codigoAtividade,
        codigoTomAtividade: codigoTomAtividade.vazio() ? codigoTomFilial : codigoTomAtividade,
        aliquota: Numeros.numero(aliquotaIssAtividade.substituir(',', '.')),
        valorIss: Numeros.numero(valorIssAtividade.substituir(',', '.'))
      ];

      filialAtual = filiais[-1];
      se (filialAtual) {
        index = filialAtual.atividades.findIndexOf { 
          it.codigoAtividade == atividade.codigoAtividade && 
          it.codigoTomAtividade == atividade.codigoTomAtividade
        };
        se (index >= 0) {
          filialAtual.atividades[index].aliquota += atividade.aliquota;
          filialAtual.atividades[index].valorIss += atividade.valorIss;
        } senao {
          filialAtual.atividades << atividade;
        }
      }
    }
  }
  
  //Informações do perfil
  se (inicioLinha == "04000") {
    codigoReceitaPrincipal = composicao[1];
    valorMulta = composicao[4];
    valorJuro = composicao[6];
    se (codigoReceitaPrincipal == "1010") {
      pgdas = [
        creditoRecParaIssFixo: creditoRecParaIssFixo,
        creditoRecParaIssHomologado: creditoRecParaIssHomologado,
        creditoRecParaReceitasDiversas: creditoRecParaReceitasDiversas,
        codigoDeclaracao: codigoDeclaracao,
        dataTransmissao: dataTransmissao,
        cnpjMatriz: cnpjMatriz,
        nomeContribuinte: nomeContribuinte,
        codigoTomMatriz: codigoTomMatriz,
        dataAberturaEconomico: dataAberturaEconomico,
        competencia: competencia,
        numeroDas: numeroDas,
        dataVencimento: dataVencimento,
        retificacao: operacao == 'R',
        valorIssFixo: valorIssFixo,
        valorJuro: Numeros.numero(valorJuro.substituir(',', '.')),
        valorMulta: Numeros.numero(valorMulta.substituir(',', '.')),
        filiais: filiais
      ];

      // imprimir pgdas;

      retorno = FonteTributos.simplesnacional.pgdas.cria(conteudo: pgdas);
      
      imprimir retorno;

      imprimir '—————————————————————————————————————————————————————————————————';
    }
  }
  
}
