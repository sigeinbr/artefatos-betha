/*[11/05/2026]
Após perceber que o gerador de arquivo estava substituindo < > por expressões especiais eu troquei o uso do
funcoesSIGFIS.getString() com escreverElementoTexto() por escreverCData() dentro de um escreverInicioElemento('') [...] escreverFimElemento()
que usando o escreverCData() o gerador de arquivo não substitui o < >
*/

// Importar Componentes SIGFIS
dadosSIGFIS = importar("util_sigfis_dados_2026");
funcoesSIGFIS = importar("util_sigfis_funcoes_2026")

// Funções de apoio
escreverElementoNulo = { elemento, conteudo ->
  se (conteudo.getClass().toString() == "class java.util.ArrayList") {
    conteudo = conteudo.size <= 0 ? "" : conteudo.join(",")
  }
  
  se (conteudo != "") {
    gerarArquivo.escreverElementoTexto("${elemento}", "${conteudo}")
  } senao {
    gerarArquivo.escreverInicioElemento("${elemento}")
	gerarArquivo.escreverAtributo('nil', 'true', 'http://www.w3.org/2001/XMLSchema-instance', 'xsi')
	gerarArquivo.escreverFimElemento();
  }
}

///////////////////////// ARQUIVOS DO ORÇAMENTO //////////////////////////
getRemessaOrgao = { exercicio, entidade, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaOrgao.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaOrgao(exercicio, entidade, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaOrgao');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('Orgaos');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('Orgao');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora");
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano");
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao");
      gerarArquivo.escreverElementoTexto('DescricaoOrgao', "$v.DescricaoOrgao");
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaUnidadeOrcamentaria = { exercicio, entidade, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaUnidadeOrcamentaria.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaUnidadeOrcamentaria(exercicio, entidade, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaUnidadeOrcamentaria');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('UnidadesOrcamentarias');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('UnidadeOrcamentaria');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora");
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano");
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria");
      gerarArquivo.escreverElementoTexto('DescricaoUnidadeOrcamentaria', "$v.DescricaoUnidadeOrcamentaria");
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaPrograma = { exercicio, entidade, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPrograma.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaPrograma(exercicio, entidade, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPrograma');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('Programas');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('Programa');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora");
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano");
      gerarArquivo.escreverElementoTexto('CodigoPrograma', "$v.CodigoPrograma");
      gerarArquivo.escreverElementoTexto('Descricao', "$v.Descricao");
      gerarArquivo.escreverElementoTexto('Objetivo', "$v.Objetivo");
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaAcaoOrcamentaria = { exercicio, entidade, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaAcoesOrcamentarias.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaAcaoOrcamentaria(exercicio, entidade, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaAcaoOrcamentaria');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('AcoesOrcamentarias');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('AcaoOrcamentaria');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora");
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano");
      gerarArquivo.escreverElementoTexto('TipoAcao', "$v.TipodeAcao");
      gerarArquivo.escreverElementoTexto('CodigoAcao', "$v.CodigoAcao");
      gerarArquivo.escreverElementoTexto('Descricao', "$v.Descricao");
      gerarArquivo.escreverElementoTexto('Produto', "$v.Produto");
      gerarArquivo.escreverElementoTexto('Programa', "$v.Programa");
      gerarArquivo.escreverElementoTexto('Funcao', "$v.Funcao");
      gerarArquivo.escreverElementoTexto('SubFuncao', "$v.SubFuncao");
      gerarArquivo.escreverElementoTexto('UnidadeMedida', "$v.UnidadeMedida");
      gerarArquivo.escreverElementoTexto('Meta', "$v.Meta");
      escreverElementoNulo('PlanoOrcamentario', "");
      escreverElementoNulo('Beneficiarios', "");
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaDotacao = { exercicio, entidade, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaDotacao.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaDotacao(exercicio, entidade, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaDotacao');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('Dotacoes');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('Dotacao');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('CodigoPrograma', "$v.CodigoPrograma")
      gerarArquivo.escreverElementoTexto('TipoAcao', "$v.TipoAcao")
      gerarArquivo.escreverElementoTexto('CodigoAcao', "$v.CodigoAcao")
      gerarArquivo.escreverElementoTexto('CodigoFuncao', "$v.CodigoFuncao")
      gerarArquivo.escreverElementoTexto('CodigoSubFuncao', "$v.CodigoSubFuncao")
      gerarArquivo.escreverElementoTexto('NaturezaDespesa', "$v.NaturezaDespesa")
      gerarArquivo.escreverElementoTexto('CodigoFonteRecurso', "$v.CodigoFonteRecurso")
      gerarArquivo.escreverElementoTexto('ValorDotacao', "$v.ValorDotacao")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaPrevisaoDeReceita = { exercicio, entidade, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPrevisaoDeReceita.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaPrevisaoDeReceita(exercicio, entidade, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPrevisaoDeReceita');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('PrevisaoDeReceitas');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('PrevisaoDeReceita');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano")
      gerarArquivo.escreverElementoTexto('CodigoItemReceita', "$v.CodigoItemReceita")
      gerarArquivo.escreverElementoTexto('FonteRecursos', "$v.FonteRecursos")
      gerarArquivo.escreverElementoTexto('ValorPrevisaoReceita', "$v.ValorPrevisaoReceita")
      gerarArquivo.escreverElementoTexto('Deducao', "$v.Deducao")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

///////////////////////// ARQUIVOS DAS RECEITAS //////////////////////////
getRemessaAlteracaoOrcamentariaReceita = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaAlteracaoOrcamentariaReceita.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaAlteracaoOrcamentariaReceita(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaAlteracaoOrcamentariaReceita');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('AlteracoesOrcamentariasReceitas');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('AlteracaoOrcamentariaReceita');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('DataAlteracao', "${v.DataAlteracao == "1800-01-01" ? "" : v.DataAlteracao}")
      gerarArquivo.escreverElementoTexto('CodigoItemReceita', "$v.CodigoItemReceita")
      gerarArquivo.escreverElementoTexto('TipoAtualizacao', "$v.TipoAtualizacao")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('Lei', "$v.Lei")
      gerarArquivo.escreverElementoTexto('Decreto', "$v.Decreto")
      gerarArquivo.escreverElementoTexto('FonteRecursos', "$v.FonteRecursos")
      gerarArquivo.escreverElementoTexto('Deducao', "$v.Deducao")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaReceitaArrecadada = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaReceitaArrecadada.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaReceitaArrecadada(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaReceitaArrecadada');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('ReceitasArrecadadas');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('ReceitaArrecadada');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CodigoItemReceita', "$v.CodigoItemReceita")
      gerarArquivo.escreverElementoTexto('FonteRecursos', "$v.FonteRecursos")
      gerarArquivo.escreverElementoTexto('CodigoAcompanhamentoExecucaoOrcamentaria', "$v.CodigoAcompanhamentoExecucaoOrcamentaria")
      gerarArquivo.escreverElementoTexto('Estorno', "$v.Estorno")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('Deducao', "$v.Deducao")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

///////////////////////// ARQUIVOS DAS DESPESAS //////////////////////////
getRemessaAlteracaoOrcamentariaDespesa = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaAlteracaoOrcamentariaDespesa.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaAlteracaoOrcamentariaDespesa(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaAlteracaoOrcamentariaDespesa');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('AlteracoesOrcamentariasDespesas');
    dados.each{ k, v ->
      // Validações
      se(v.NaturezaDespesa == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> A natureza de despesa ${v.NaturezaDespesaOriginal} não foi encontrada no TCE para a despesa número: ${v.Despesa}",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a natureza de despesa e ajustar o campo adcional ou alterar o desdobramento da natureza no empenho!"
        ]
      }
            
      se(v.DataPublicacao == "1800-01-01"){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> É necessário preencher a data da publicação do ato de abertura => <b>ATO:</b> [$v.identificadorDecreto]",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar o cadastro do ato preencher o campo 'Data da publicação'"
        ]
      }
      
      se(v.DataLeiAutorizativa == "1800-01-01"){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> É necessário preencher a data da publicação do ato autorizativo => <b>ATO:</b> [$v.identificadorLei]",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar o cadastro do ato preencher o campo 'Data da publicação'"
        ]
      }
      
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('AlteracaoOrcamentariaDespesa')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      //gerarArquivo.escreverElementoTexto('NumeroInstrumentoAlteracao', "${funcoesSIGFIS.getString(v.NumeroInstrumentoAlteracao)}")
      gerarArquivo.escreverInicioElemento('NumeroInstrumentoAlteracao')
      gerarArquivo.escreverCData(v.NumeroInstrumentoAlteracao)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('AnoAlteracao', "$v.AnoAlteracao")
      gerarArquivo.escreverElementoTexto('TipoInstrumentoAlteracao', "$v.TipoInstrumentoAlteracao")
      gerarArquivo.escreverElementoTexto('DataInstrumentoAlteracao', "${v.DataInstrumentoAlteracao == "1800-01-01" ? "" : v.DataInstrumentoAlteracao}")
      gerarArquivo.escreverElementoTexto('DataPublicacao', "${v.DataPublicacao == "1800-01-01" ? "" : v.DataPublicacao}")
      //gerarArquivo.escreverElementoTexto('NumeroLeiAutorizativa', "${funcoesSIGFIS.getString(v.NumeroLeiAutorizativa)}")
      gerarArquivo.escreverInicioElemento('NumeroLeiAutorizativa')
      gerarArquivo.escreverCData(v.NumeroLeiAutorizativa)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('DataLeiAutorizativa', "${v.DataLeiAutorizativa == "1800-01-01" ? "" : v.DataLeiAutorizativa}")
      gerarArquivo.escreverElementoTexto('TipoAlteracao', "$v.TipoAlteracao")
      gerarArquivo.escreverElementoTexto('FonteAbertura', "$v.FonteAbertura")
      gerarArquivo.escreverElementoTexto('CodigoFuncao', "$v.CodigoFuncao")
      gerarArquivo.escreverElementoTexto('CodigoSubFuncao', "$v.CodigoSubFuncao")
      gerarArquivo.escreverElementoTexto('CodigoPrograma', "$v.CodigoPrograma")
      gerarArquivo.escreverElementoTexto('TipoAcao', "$v.TipoAcao")
      gerarArquivo.escreverElementoTexto('CodigoAcao', "$v.CodigoAcao")
      gerarArquivo.escreverElementoTexto('NaturezaDespesa', "$v.NaturezaDespesa")
      gerarArquivo.escreverElementoTexto('FonteRecurso', "$v.FonteRecurso")
      gerarArquivo.escreverElementoTexto('ValorAlteracao', "$v.ValorAlteracao")
      gerarArquivo.escreverElementoTexto('CodigoCreditoAdicional', "$v.CodigoCreditoAdicional")
      gerarArquivo.escreverElementoTexto('Estorno', "$v.Estorno")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

///////////////////////// ARQUIVOS DE EMPENHO //////////////////////////
getRemessaEmpenho = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaEmpenho.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaEmpenho(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaEmpenho');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('Empenhos');
    dados.each{ k, v ->
      // Validações
      se(v.CpfOrdenador == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi encontrado ordenador de despesa para o empenho nº $v.NumeroEmpenho/$v.AnoEmpenho no organograma: ${v.CodigoOrgao + v.CodigoUnidadeOrcamentaria}",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a tela de ordenadores e configurar um ordenador para o organograma!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('Empenho')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Data', "${v.Data == "1800-01-01" ? "" : v.Data}")
      gerarArquivo.escreverElementoTexto('Tipo', "$v.Tipo")
      gerarArquivo.escreverElementoTexto('CodigoFuncao', "$v.CodigoFuncao")
      gerarArquivo.escreverElementoTexto('CodigoSubFuncao', "$v.CodigoSubFuncao")
      gerarArquivo.escreverElementoTexto('CodigoAcao', "$v.CodigoAcao")
      gerarArquivo.escreverElementoTexto('TipoAcao', "$v.TipoAcao")
      gerarArquivo.escreverElementoTexto('FornecedorEstrangeiro', "$v.FornecedorEstrangeiro")
      gerarArquivo.escreverElementoTexto('CodigoPrograma', "$v.CodigoPrograma")
      gerarArquivo.escreverElementoTexto('NaturezaDespesa', "$v.NaturezaDespesa")
      gerarArquivo.escreverElementoTexto('FonteRecurso', "$v.FonteRecurso")
      gerarArquivo.escreverElementoTexto('CodigoAcompanhamentoExecucaoOrcamentaria', "$v.CodigoAcompanhamentoExecucaoOrcamentaria")
      gerarArquivo.escreverElementoTexto('ValorEmpenho', "$v.ValorEmpenho")
      //gerarArquivo.escreverElementoTexto('Historico', "${funcoesSIGFIS.getString(v.Historico)}")
      gerarArquivo.escreverInicioElemento('Historico')
      gerarArquivo.escreverCData(v.Historico)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('NomeCredor', "$v.NomeCredor")
      gerarArquivo.escreverElementoTexto('CnpjCpfNifCredor', "$v.CnpjCpfNifCredor")
      gerarArquivo.escreverElementoTexto('TipoPessoa', "$v.TipoPessoa")
      escreverElementoNulo('CodigoJustificativaAusenciaInstrumentoPrevio', v.CodigoJustificativaAusenciaInstrumentoPrevio)
      escreverElementoNulo('CodigoJustificativaAusenciaAtoJuridico', v.CodigoJustificativaAusenciaAtoJuridico)

      
      gerarArquivo.escreverElementoTexto('CpfOrdenador', "$v.CpfOrdenador")

      identificadorSubElemento = 0;
      gerarArquivo.escreverInicioElemento('SubElementos')
      v.SubElementos.each{ sbe ->
        // Validações
        se(sbe.NaturezaDespesa == ""){
          listaValidacoes << [
            tipoMsg: 'E',
            msg: "[$nomeArquivo] -> A natureza de despesa $sbe.NaturezaDespesaOriginal não foi encontrada no TCE para o empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
            sistema: entidade,
            link: "https://contabil.betha.cloud/",
            solucao: "Acessar a natureza de despesa e ajustar o campo adcional ou alterar o desdobramento da natureza no empenho!"
          ]
        }
        // Montagem
        identificadorSubElemento += 1;
        gerarArquivo.escreverInicioElemento('EmpenhoSubElemento')
        gerarArquivo.escreverElementoTexto('Identificador', "$identificadorSubElemento")
        gerarArquivo.escreverElementoTexto('Valor', "$sbe.Valor")
        gerarArquivo.escreverElementoTexto('NaturezaDespesa', "$sbe.NaturezaDespesa")
        gerarArquivo.escreverFimElemento();
      }
      gerarArquivo.escreverFimElemento();
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaEmpenhoAtoJuridico = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaEmpenhoAtoJuridico.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaEmpenhoAtoJuridico(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaEmpenhoAtoJuridico');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('EmpenhosAtosJuridicos');
    dados.each{ k, v ->
      // Validações
      se(v.NumeroAtoJuridicoTCE == "" || v.CodigoTipoAtoJuridico == "" || v.CodigoTipoAtoJuridico == "99"){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado o dados do ato jurídico no empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar o empenho e preencher nos campos adicionais ou preencher nos campos adicionais do contrato no sistema de contratos!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('EmpenhoAtoJuridico')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('NumeroAtoJuridicoTCE', "$v.NumeroAtoJuridicoTCE")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestoraAtoJuridico', "$v.CodigoUnidadeGestoraAtoJuridico")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('CodigoTipoAtoJuridico', "$v.CodigoTipoAtoJuridico")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaEmpenhoInstrumentoPrevio = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaEmpenhoInstrumentoPrevio.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaEmpenhoInstrumentoPrevio(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaEmpenhoInstrumentoPrevio');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('EmpenhosInstrumentosPrevios');
    dados.each{ k, v ->
      // Validações
      se(v.NumeroAtoJuridicoTCE == "" || v.CodigoTipoInstrumentoPrevio == "" || v.CodigoTipoInstrumentoPrevio == "99"){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado o dados do instrumento prévio no empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar o empenho e preencher nos campos adicionais ou preencher nos campos adicionais do processo administrativo no sistema de compras!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('EmpenhoInstrumentoPrevio')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('NumeroAtoJuridicoTCE', "$v.NumeroAtoJuridicoTCE")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestoraAtoJuridico', "$v.CodigoUnidadeGestoraAtoJuridico")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('CodigoTipoInstrumentoPrevio', "$v.CodigoTipoInstrumentoPrevio")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaAnulacaoDeEmpenho = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaAnulacaoDeEmpenho.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaAnulacaoDeEmpenho(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaAnulacaoDeEmpenho');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('AnulacoesDeEmpenho');
    dados.each{ k, v ->
      // Validações
      se(v.CpfResponsavel == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não existe nenhum responsável informado para a anulação nº $v.NumeroAnulacao/$exercicio do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a anulação de empenho e preencher o CPF de responsável pela anulação!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('AnulacaoDeEmpenho')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('NumeroAnulacao', "$v.NumeroAnulacao")
      gerarArquivo.escreverElementoTexto('DataAnulacao', "${v.DataAnulacao == "1800-01-01" ? "" : v.DataAnulacao}")
      gerarArquivo.escreverElementoTexto('ValorAnulacao', "$v.ValorAnulacao")
      gerarArquivo.escreverElementoTexto('CpfResponsavel', "$v.CpfResponsavel")
      //gerarArquivo.escreverElementoTexto('JustificativaAnulacao', "${funcoesSIGFIS.getString(v.JustificativaAnulacao)}")
      gerarArquivo.escreverInicioElemento('JustificativaAnulacao')
      gerarArquivo.escreverCData(v.JustificativaAnulacao)
      gerarArquivo.escreverFimElemento()

      se (v.SubElementos.size > 0) {
        identificadorSubElemento = 0;
        gerarArquivo.escreverInicioElemento('SubElementos')
        v.SubElementos.each{ sbe ->
          identificadorSubElemento += 1;
          gerarArquivo.escreverInicioElemento('AnulacaoEmpenhoSubElemento')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorSubElemento")
          gerarArquivo.escreverElementoTexto('Valor', "$sbe.Valor")
          gerarArquivo.escreverElementoTexto('NaturezaDespesa', "$sbe.NaturezaDespesa")
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      } senao {
        gerarArquivo.escrever('<SubElementos xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>')
      }
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

///////////////////////// ARQUIVOS DE LIQUIDAÇÃO //////////////////////////
getRemessaLiquidacaoDeEmpenho = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoDeEmpenho.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoDeEmpenho(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoDeEmpenho');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');
  
  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesDeEmpenho');
    dados.each{ k, v ->
	  // Validações
      se(v.ResponsaveisLiquidacao.size == 0){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não existe nenhum responsável informado para a liquidação nº $v.NumeroLiquidacaoEmpenho/$v.Ano do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a liquidação de empenho e adicionar pelo menos um CPF de responsável!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoDeEmpenho')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$v.NumeroLiquidacaoEmpenho")
      gerarArquivo.escreverElementoTexto('DataLiquidacao', "${v.DataLiquidacao == "1800-01-01" ? "" : v.DataLiquidacao}")
      gerarArquivo.escreverElementoTexto('ValorBrutoLiquidacao', "$v.ValorBrutoLiquidacao")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('TipoDocumento', "$v.TipoDocumento")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")

      indentificadorRespLiq = 0;
      gerarArquivo.escreverInicioElemento('ResponsaveisLiquidacao')
      v.ResponsaveisLiquidacao.each{ rl ->
        indentificadorRespLiq += 1;
        gerarArquivo.escreverInicioElemento('Responsavel')
        gerarArquivo.escreverElementoTexto('Identificador', "$indentificadorRespLiq")
        gerarArquivo.escreverElementoTexto('CPF', "$rl.CPF")
        gerarArquivo.escreverFimElemento();
      }
      gerarArquivo.escreverFimElemento();

      identificadorSubElemento = 0;
      gerarArquivo.escreverInicioElemento('SubElemento')
      v.SubElementos.each{ sel ->
        // Validações
        se(sel.NaturezaDespesa == ""){
          listaValidacoes << [
            tipoMsg: 'E',
            msg: "[$nomeArquivo] -> A natureza de despesa $sel.NaturezaDespesaOriginal não foi encontrada no TCE para o empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
            sistema: entidade,
            link: "https://contabil.betha.cloud/",
            solucao: "Acessar a natureza de despesa e ajustar o campo adcional ou alterar o desdobramento da natureza no empenho!"
          ]
        }
        // Montagem
        identificadorSubElemento += 1;
        gerarArquivo.escreverInicioElemento('LiquidacaoDeEmpenhoSubElemento')
        gerarArquivo.escreverElementoTexto('Identificador', "$identificadorSubElemento")
        gerarArquivo.escreverElementoTexto('Valor', "$sel.Valor")
        gerarArquivo.escreverElementoTexto('NaturezaDespesa', "$sel.NaturezaDespesa")
        gerarArquivo.escreverFimElemento();
      }
      gerarArquivo.escreverFimElemento();

      se (v.ConsignacoesRetencoes.size > 0) {
        identificadorConsigRet = 0;
        gerarArquivo.escreverInicioElemento('ConsignacoesRetencoes')
        v.ConsignacoesRetencoes.each{ cr ->
          identificadorConsigRet += 1;
          gerarArquivo.escreverInicioElemento('ConsignacaoRetencao')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorConsigRet")
          gerarArquivo.escreverElementoTexto('Valor', "$cr.Valor")
          gerarArquivo.escreverElementoTexto('TipoConsignacaoRetencao', "$cr.TipoConsignacaoRetencao")
          gerarArquivo.escreverElementoTexto('ContaContabil', "$cr.ContaContabil")
          gerarArquivo.escreverElementoTexto('CpfCnpjCredor', "$cr.CpfCnpjCredor")
          gerarArquivo.escreverElementoTexto('NaturezaCredor', "$cr.NaturezaCredor")
          gerarArquivo.escreverElementoTexto('NomeCredor', "$cr.NomeCredor")
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      } senao {
     // gerarArquivo.escrever('<ConsignacoesRetencoes xsi:nil="true"/>')
      escreverElementoNulo('ConsignacoesRetencoes', v.ConsignacoesRetencoes)
      }
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoEmpenhoFolhaPagamento = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoEmpenhoFolhaPagamento.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoEmpenhoFolhaPagamento(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoEmpenhoFolhaPagamento');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesEmpenhoFolhasPagamentos');
    dados.each{ k, v ->
      // Validações
      se(v.AnoReferencia == "" || v.MesReferencia == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado o período de referência da folha para a liquidação nº $v.NumeroLiquidacaoEmpenho/$v.AnoLiquidacaoDeEmpenho do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a liquidação de empenho e preencher a referência da folha nos campos adicionais!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoEmpenhoFolhaPagamento')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$v.NumeroLiquidacaoEmpenho")
      gerarArquivo.escreverElementoTexto('CodigoTipoFolhaPagamento', "$v.CodigoTipoFolhaPagamento")
      gerarArquivo.escreverElementoTexto('NumeroFolhaPagamento', "$v.NumeroFolhaPagamento")
      gerarArquivo.escreverElementoTexto('AnoReferencia', "$v.AnoReferencia")
      gerarArquivo.escreverElementoTexto('MesReferencia', "$v.MesReferencia")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('Objeto', "$v.Objeto")
      gerarArquivo.escreverElementoTexto('AnoLiquidacaoDeEmpenho', "$v.AnoLiquidacaoDeEmpenho")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestoraResponsavel', "$v.CodigoUnidadeGestoraResponsavel")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoEmpenhoAdiantamento = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoEmpenhoAdiantamento.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoEmpenhoAdiantamento(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoEmpenhoAdiantamento');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');
  
  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesEmpenhoAdiantamentos');
    dados.each{ k, v ->
      // Validações
      se(v.CpfServidor == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado o CPF do servidor no cadastro do credor para a liquidação nº $v.NumeroLiquidacaoEmpenho/$v.AnoLiquidacaoDeEmpenho do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar o cadastro do credor e preencher o CPF, caso seja pessoa jurídica, preencher nos campos adicionais!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoEmpenhoAdiantamento')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$v.NumeroLiquidacaoEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CpfResponsavel', "$v.CpfResponsavel")
      gerarArquivo.escreverElementoTexto('CpfServidor', "$v.CpfServidor")
      gerarArquivo.escreverElementoTexto('NomeServidor', "$v.NomeServidor")
      gerarArquivo.escreverElementoTexto('NumeroProcessoAdministrativo', "$v.NumeroProcessoAdministrativo")
      gerarArquivo.escreverElementoTexto('ValorConcedido', "$v.ValorConcedido")
      escreverElementoNulo('DataConcessao', v.DataConcessao)
      escreverElementoNulo('DataLimite', v.DataLimite)
      //gerarArquivo.escreverElementoTexto('Finalidade', "${funcoesSIGFIS.getString(v.Finalidade)}")
      gerarArquivo.escreverInicioElemento('Finalidade')
      gerarArquivo.escreverCData(v.Finalidade)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('AnoLiquidacaoDeEmpenho', "$v.AnoLiquidacaoDeEmpenho")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoEmpenhoDiaria = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoEmpenhoDiaria.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoEmpenhoDiaria(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoEmpenhoDiaria');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesEmpenhoDiarias');
    dados.each{ k, v ->
      if(v.DataRetorno == "1800-01-01"){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado uma data de retorno na diária $v.NumeroDiaria do exercício ${v.DataSaida.take(4)}",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar o cadastro da diária $v.NumeroDiaria e preencher uma data de retorno"
        ]
      }

      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoEmpenhoDiaria')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$v.NumeroLiquidacaoEmpenho")
      gerarArquivo.escreverElementoTexto('AnoLiquidacaoDeEmpenho', "$v.AnoLiquidacaoDeEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CPFServidor', "$v.CPFServidor")
      gerarArquivo.escreverElementoTexto('NumeroDiaria', "$v.NumeroDiaria")
      gerarArquivo.escreverElementoTexto('Nome', "$v.Nome")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('QuantidadeDiarias', "$v.QuantidadeDiarias")
      gerarArquivo.escreverElementoTexto('DataSaida', "${v.DataSaida == "1800-01-01" ? "" : v.DataSaida}")
      gerarArquivo.escreverElementoTexto('DataRetorno', "${v.DataRetorno == "1800-01-01" ? "" : v.DataRetorno}")
      gerarArquivo.escreverElementoTexto('IndicadorDestino', "$v.IndicadorDestino")
      gerarArquivo.escreverElementoTexto('EstadoDestino', "$v.EstadoDestino")
      gerarArquivo.escreverElementoTexto('CidadeDestino', "$v.CidadeDestino")
      escreverElementoNulo('PaisDestino', v.PaisDestino)
     // se (v.PaisDestino != "") { gerarArquivo.escreverElementoTexto('PaisDestino', "$v.PaisDestino") } senao { gerarArquivo.escrever('<PaisDestino xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>') }
      gerarArquivo.escreverElementoTexto('ObjetoDiaria', "$v.ObjetoDiaria")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoEmpenhoNotaFiscal = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoEmpenhoNotaFiscal.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoEmpenhoNotaFiscal(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoEmpenhoNotaFiscal');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesEmpenhoNotasFiscais');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoEmpenhoNotaFiscal')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$v.NumeroLiquidacaoEmpenho")
      gerarArquivo.escreverElementoTexto('AnoLiquidacaoEmpenho', "$v.AnoLiquidacaoEmpenho")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('DANFE', "$v.DANFE")
      
      se(v.ChaveDANFE?:false){
      	gerarArquivo.escreverElementoTexto('ChaveDANFE', "$v.ChaveDANFE")
      }senao{
      	escreverElementoNulo('ChaveDANFE',"$v.ChaveDANFE")
      }
      
      gerarArquivo.escreverElementoTexto('NumeroNF', "$v.NumeroNF")
      gerarArquivo.escreverElementoTexto('Serie', "$v.Serie")
      gerarArquivo.escreverElementoTexto('Data', "${v.Data == "1800-01-01" ? "" : v.Data}")
      gerarArquivo.escreverElementoTexto('DataAtestacao', "${v.DataAtestacao == "1800-01-01" ? "" : v.DataAtestacao}")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")

      se (v.Atestadores.size > 0) {
        identificadorAtestador = 0;
        gerarArquivo.escreverInicioElemento('Atestadores')
        v.Atestadores.each{ a ->
          identificadorAtestador += 1;
          gerarArquivo.escreverInicioElemento('Atestador')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorAtestador")
          gerarArquivo.escreverElementoTexto('NomeAtestador', "$a.NomeAtestador")
          gerarArquivo.escreverElementoTexto('CPF', "$a.CPF")
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      } senao {
        escreverElementoNulo('Atestadores', v.Atestadores)
      //  gerarArquivo.escrever('<Atestadores xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>')
      }
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoEmpenhoDocumentoDiverso = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoEmpenhoDocumentoDiverso.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoEmpenhoDocumentoDiverso(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoEmpenhoDocumentoDiverso');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesEmpenhoDocumentosDiversos');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoEmpenhoDocumentoDiverso')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$v.NumeroLiquidacaoEmpenho")
      gerarArquivo.escreverElementoTexto('Tipo', "$v.Tipo")
      gerarArquivo.escreverElementoTexto('FornecedorEstrangeiro', "$v.FornecedorEstrangeiro")
      gerarArquivo.escreverElementoTexto('NumeroDocumento', "$v.NumeroDocumento")
      gerarArquivo.escreverElementoTexto('DataEmissao', "${v.DataEmissao == "1800-01-01" ? "" : v.DataEmissao}")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('CpfCnpjNifEmitente', "$v.CpfCnpjNifEmitente")
      gerarArquivo.escreverElementoTexto('NaturezaEmitente', "$v.NaturezaEmitente")
      gerarArquivo.escreverElementoTexto('Nome', "$v.Nome")
      gerarArquivo.escreverElementoTexto('DataAtestacao', "${v.DataAtestacao == "1800-01-01" ? "" : v.DataAtestacao}")
      gerarArquivo.escreverElementoTexto('AnoLiquidacaoDeEmpenho', "$v.AnoLiquidacaoDeEmpenho")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")

      se (v.Atestadores.size > 0) {
        identificadorAtestador = 0;
        gerarArquivo.escreverInicioElemento('Atestadores')
        v.Atestadores.each{ a ->
          identificadorAtestador += 1;
          gerarArquivo.escreverInicioElemento('Atestador')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorAtestador")
          gerarArquivo.escreverElementoTexto('Nome', "$a.Nome")
          gerarArquivo.escreverElementoTexto('CPF', "$a.CPF")
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      } senao {
        escreverElementoNulo('Atestadores', v.Atestadores)
      //  gerarArquivo.escrever('<Atestadores xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>')
      }
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaAnulacaoDeLiquidacaoDeEmpenho = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaAnulacaoDeLiquidacaoDeEmpenho.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaAnulacaoDeLiquidacaoDeEmpenho(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaAnulacaoDeLiquidacaoDeEmpenho');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');
  
  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('AnulacoesDeLiquidacaoDeEmpenho');
    dados.each{ k, v ->
      // Validações
      se(v.CPFResponsavel == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não existe nenhum responsável informado para a anulação nº $v.NumeroAnulacao/$v.AnoEmpenho da liquidação nº $v.NumeroLiquidacaoEmpenho/v.AnoLiquidacao do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a anulação da liquidação e preencher o CPF de responsável pela anulação!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('AnulacaoDeLiquidacaoDeEmpenho')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$v.NumeroLiquidacaoEmpenho")
      gerarArquivo.escreverElementoTexto('AnoLiquidacao', "$v.AnoLiquidacao")
      gerarArquivo.escreverElementoTexto('NumeroAnulacao', "$v.NumeroAnulacao")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('Data', "${v.Data == "1800-01-01" ? "" : v.Data}")
      gerarArquivo.escreverElementoTexto('CPFResponsavel', "$v.CPFResponsavel")
      //gerarArquivo.escreverElementoTexto('Justificativa', "${funcoesSIGFIS.getString(v.Justificativa)}")
      gerarArquivo.escreverInicioElemento('Justificativa')
      gerarArquivo.escreverCData(v.Justificativa)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      
      se(v.AnulacoesResponsaveis.size() > 0){
        identificadorResponsavel = 0;
        gerarArquivo.escreverInicioElemento('LiquidacoesDeEmpenhoAnulacoesResponsaveis')
        
        v.AnulacoesResponsaveis.each{a ->
          gerarArquivo.escreverInicioElemento('LiquidacaoDeEmpenhoAnulacaoResponsavelAnulacao')
          identificadorResponsavel+=1;
          gerarArquivo.escreverElementoTexto('Identificador',"$identificadorResponsavel")
          gerarArquivo.escreverElementoTexto('CPF',"$a.CPF")
          gerarArquivo.escreverFimElemento();
        }
        
        gerarArquivo.escreverFimElemento();
      }senao{
        escreverElementoNulo("LiquidacoesDeEmpenhoAnulacoesResponsaveis","")
      }
      
      se(v.AnulacaoSubElementos.size() > 0){
        identificadorSubElemento = 0;
        gerarArquivo.escreverInicioElemento('LiquidacoesDeEmpenhoAnulacoesSubElementos')
        
        v.AnulacaoSubElementos.each{ an ->
          identificadorSubElemento += 1
          gerarArquivo.escreverInicioElemento('LiquidacaoDeEmpenhoAnulacaoSubElemento')
          gerarArquivo.escreverElementoTexto('Identificador',"$identificadorSubElemento")
          gerarArquivo.escreverElementoTexto('Valor',"$an.Valor")
          gerarArquivo.escreverElementoTexto('NaturezaDespesa',"$an.NaturezaDespesa")
          gerarArquivo.escreverFimElemento();
        }
        
        gerarArquivo.escreverFimElemento();
      }senao{
        escreverElementoNulo("LiquidacoesDeEmpenhoAnulacoesSubElementos","")
      }
      
      escreverElementoNulo("LiquidacoesDeEmpenhoAnulacoesConsignacoesRetencoes","")
      
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

///////////////////////// ARQUIVOS DE PAGAMENTO //////////////////////////
getRemessaPagamentoDeEmpenho = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPagamentoDeEmpenho.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaPagamentoDeEmpenho(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPagamentoDeEmpenho');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('PagamentosDeEmpenho');
    dados.each{ k, v ->
      // Validações
      se(v.CpfResponsavel == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado o CPF do responsável do pagamento nº $v.NumeroNotaPagamentoEmpenho/$v.Ano do empenho nº $v.NumeroEmpenho/$v.Ano",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar o pagamento de empenho e preencher o campo adicional do CPF de responsável!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('PagamentoDeEmpenho')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano")
      gerarArquivo.escreverElementoTexto('NumeroNotaPagamentoEmpenho', "$v.NumeroNotaPagamentoEmpenho")
      gerarArquivo.escreverElementoTexto('DataPagamento', "${v.DataPagamento == "1800-01-01" ? "" : v.DataPagamento}")
      gerarArquivo.escreverElementoTexto('ValorPago', "$v.ValorPago")
      gerarArquivo.escreverElementoTexto('CpfResponsavel', "$v.CpfResponsavel")

      se(v.LiquidacoesPagamento.size() > 0){
        identificadorLiqPag = 0;
        gerarArquivo.escreverInicioElemento('LiquidacoesPagamento')
        v.LiquidacoesPagamento.each{ lp ->
          identificadorLiqPag += 1;
          gerarArquivo.escreverInicioElemento('LiquidacaoPagamento')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorLiqPag")
          gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$lp.NumeroLiquidacaoEmpenho")
          gerarArquivo.escreverElementoTexto('AnoLiquidacaoEmpenho', "$lp.AnoLiquidacaoEmpenho")
          gerarArquivo.escreverElementoTexto('CodigoOrgao', "$lp.CodigoOrgao")
          gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$lp.CodigoUnidadeOrcamentaria")
          gerarArquivo.escreverElementoTexto('ValorPagamentoLiquidacao', "$lp.ValorPagamentoLiquidacao")
          
          se(lp.ContasPagadoras.size() > 0){
            identificadorContaPag = 0;
            gerarArquivo.escreverInicioElemento('ContasPagadoras')
            lp.ContasPagadoras.each{ cp ->
              identificadorContaPag += 1;
              gerarArquivo.escreverInicioElemento('ContaPagadora')
              gerarArquivo.escreverElementoTexto('Identificador', "$identificadorContaPag")
              gerarArquivo.escreverElementoTexto('ValorContaPagadora', "$cp.ValorContaPagadora")
              gerarArquivo.escreverElementoTexto('Banco', "$cp.Banco")
              gerarArquivo.escreverElementoTexto('Agencia', "$cp.Agencia")
              gerarArquivo.escreverElementoTexto('ContaBancaria', "$cp.ContaBancaria")
              gerarArquivo.escreverElementoTexto('TipoContaBancaria', "$cp.TipoContaBancaria")
              gerarArquivo.escreverFimElemento();
            }
            gerarArquivo.escreverFimElemento();
          }senao{
            escreverElementoNulo("ContasPagadoras")
          }

          gerarArquivo.escreverFimElemento();
        }
        
        gerarArquivo.escreverFimElemento();
      }senao{
        escreverElementoNulo("LiquidacoesPagamento")
      }

      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaPagamentoDeEmpenhoConsignacaoRetencao = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPagamentoDeEmpenhoConsignacaoRetencao.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
    
  //Decidindo qual busca usar dependendo de o que o cliente preencheu no campo adicional "Dt. envio RemessaPagEmpConRet" dentro do cadastro de entidade
  fonteEntidades = Dados.contabilidade.v1.entidades;
  camposEntidades = "camposAdicionais(padrao(dataEnvio_PagEmpConsigRet))"
  dadosEntidades = fonteEntidades.busca(campos:camposEntidades, criterio:"id = $entidade", primeiro:true)
  
  dados = [:]

  se(dadosEntidades.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor == "retenção"){
    dados = dadosSIGFIS.getRemessaPagamentoDeEmpenhoConsignacaoRetencao_v2(exercicio, entidade, mes, codigoUnidadeGestora);
  }senao{
    dados = dadosSIGFIS.getRemessaPagamentoDeEmpenhoConsignacaoRetencao(exercicio, entidade, mes, codigoUnidadeGestora);
  }

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPagamentoDeEmpenhoConsignacaoRetencao');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('PagamentosDeEmpenhoConsignacoesRetencoes');
    dados.each{ k, v ->
      // Validações
      se(v.CPF == ""){
        if(v.origemDados == "despesa_extra"){
          listaValidacoes << [
            tipoMsg: 'E',
            msg: "[$nomeArquivo] -> Não foi informado o CPF do responsável pela despesa extra nº $v.NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao",
            sistema: entidade,
            link: "https://contabil.betha.cloud/",
            solucao: "Acessar a despesa extra e preencher o CPF do responsável nos campos adicionais!"
          ]
        }else if(v.origemDados in ["retencao_liquidacao","retencao_pagamento"]){
          listaValidacoes << [
            tipoMsg: 'E',
            msg: "[$nomeArquivo] -> Não foi informado o CPF de responsável padrão da entidade, acesse o cadastro de entidade e preencha o campo adicional \"CPF do responsável padrão\"",
            sistema: entidade,
            link: "https://contabil.betha.cloud/",
            solucao: "Acessar o cadastro da entidade e preencher o CPF do responsável nos campos adicionais!"
          ]
        }
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('PagamentoDeEmpenhoConsignacaoRetencao')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao', "$v.NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao")
      gerarArquivo.escreverElementoTexto('DataPagamento', "${v.DataPagamento == "1800-01-01" ? "" : v.DataPagamento}")
      gerarArquivo.escreverElementoTexto('TipoConsignacaoRetencaoPaga', "$v.TipoConsignacaoRetencaoPaga")
      gerarArquivo.escreverElementoTexto('ValorPago', "$v.ValorPago")
      gerarArquivo.escreverElementoTexto('NomeCredor', "$v.NomeCredor")
      gerarArquivo.escreverElementoTexto('CpfCnpjCredor', "$v.CpfCnpjCredor")
      gerarArquivo.escreverElementoTexto('NaturezaCredor', "$v.NaturezaCredor")
      gerarArquivo.escreverElementoTexto('CPF', "$v.CPF")
      gerarArquivo.escreverElementoTexto('ConversaoReceita', "$v.ConversaoReceita")
      
      se(v.LiquidacoesDePagamento.size() > 0){
        identificadorLiqPag = 0;
        gerarArquivo.escreverInicioElemento('LiquidacoesDePagamento')
        v.LiquidacoesDePagamento.each{ lp ->
          identificadorLiqPag += 1;
          gerarArquivo.escreverInicioElemento('PagamentoDeEmpenhoConsignacaoRetencaoLiquidacaoPagamento')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorLiqPag")
          gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$lp.NumeroLiquidacaoEmpenho")
          gerarArquivo.escreverElementoTexto('AnoLiquidacaoEmpenho', "$lp.AnoLiquidacaoEmpenho")
          gerarArquivo.escreverElementoTexto('ValorConsignadoRetidoLiquidacao', "$lp.ValorConsignadoRetidoLiquidacao")
          
          se(lp.ContasPagadoras.size() > 0){
            identificadorContaPag = 0;
            gerarArquivo.escreverInicioElemento('ContasPagadoras')
            lp.ContasPagadoras.each{ cp ->
              identificadorContaPag += 1;
              gerarArquivo.escreverInicioElemento('PagamentoDeEmpenhoConsignacaoRetencaoLiquidacaoPagamentoContaPagadora')
              gerarArquivo.escreverElementoTexto('Identificador', "$identificadorContaPag")
              gerarArquivo.escreverElementoTexto('ValorContaPagadora', "$cp.ValorContaPagadora")
              gerarArquivo.escreverElementoTexto('Banco', "$cp.Banco")
              gerarArquivo.escreverElementoTexto('Agencia', "$cp.Agencia")
              gerarArquivo.escreverElementoTexto('ContaBancaria', "$cp.ContaBancaria")
              gerarArquivo.escreverElementoTexto('TipoContaBancaria', "$cp.TipoContaBancaria")
              gerarArquivo.escreverFimElemento();
            }
            gerarArquivo.escreverFimElemento();
          }senao{
            escreverElementoNulo("ContasPagadoras","")
                        
            /*listaValidacoes << [
              tipoMsg: 'E',
              msg: "[$nomeArquivo] -> Não foi encontrado conta pagadora para o identificador $identificador",
              sistema: entidade,
              link: "https://contabil.betha.cloud/",
              solucao: "" //ver com o Daniel
            ]*/
          }
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      }senao{
        escreverElementoNulo("LiquidacoesDePagamento","")
      }

      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaAnulacaoPagamentoDeEmpenho = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaAnulacaoPagamentoDeEmpenho.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaAnulacaoPagamentoDeEmpenho(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaAnulacaoPagamentoDeEmpenho');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('AnulacoesDePagamentosDeEmpenhos');
    dados.each{ k, v ->
      // Validações
      se(v.CpfResponsavel == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado o CPF do responsável pela anulação do pagamento nº $v.NumeroNotaPagamento/$v.AnoNotaPagamento do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a anulação de pagamento e preencher o campo adicional do CPF de responsável!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('AnulacaoPagamentoDeEmpenho')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroNotaPagamento', "$v.NumeroNotaPagamento")
      gerarArquivo.escreverElementoTexto('AnoNotaPagamento', "$v.AnoNotaPagamento")
      gerarArquivo.escreverElementoTexto('NumeroAnulacaoPagamento', "$v.NumeroAnulacaoPagamento")
      gerarArquivo.escreverElementoTexto('Tipo', "$v.Tipo")
      gerarArquivo.escreverElementoTexto('DataAnulacao', "${v.DataAnulacao == "1800-01-01" ? "" : v.DataAnulacao}")
      gerarArquivo.escreverElementoTexto('CpfResponsavel', "$v.CpfResponsavel")
      //gerarArquivo.escreverElementoTexto('Justificativa', "${funcoesSIGFIS.getString(v.Justificativa)}")
      gerarArquivo.escreverInicioElemento('Justificativa')
      gerarArquivo.escreverCData(v.Justificativa)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      //gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      //gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      
      se(v.LiquidacaoPagamentoDeEmpenhoAnulacao.size() > 0){
        gerarArquivo.escreverInicioElemento('LiquidacaoPagamentoDeEmpenhoAnulacao')
		identificadorLiquidacaoPagamentoEmpenho = 0
        
        v.LiquidacaoPagamentoDeEmpenhoAnulacao.each{ lpea ->
          identificadorLiquidacaoPagamentoEmpenho += 1
          
          gerarArquivo.escreverInicioElemento('LiquidacaoPagamentoDeEmpenhoAnulacao')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorLiquidacaoPagamentoEmpenho")
          gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$lpea.NumeroLiquidacaoEmpenho")
          gerarArquivo.escreverElementoTexto('AnoLiquidacaoEmpenho', "$lpea.AnoLiquidacaoEmpenho")
          gerarArquivo.escreverElementoTexto('CodigoOrgao', "$lpea.CodigoOrgao")
          gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$lpea.CodigoUnidadeOrcamentaria")
          gerarArquivo.escreverElementoTexto('ValorPagamentoLiquidacao', "$lpea.ValorPagamentoLiquidacao")
          
          se(lpea.ContasPagadoras.size() > 0){
            gerarArquivo.escreverInicioElemento('ContasPagadorasAnulacao')
            identificadorContasPagadoras = 0
            
            lpea.ContasPagadoras.each{ cp ->
              identificadorContasPagadoras += 1
              
              gerarArquivo.escreverInicioElemento('ContaPagadoraAnulacao')
              gerarArquivo.escreverElementoTexto('Identificador',"$identificadorContasPagadoras")
              gerarArquivo.escreverElementoTexto('ValorContaPagadora',"$cp.ValorContaPagadora")
              gerarArquivo.escreverElementoTexto('Banco',"$cp.Banco")
              gerarArquivo.escreverElementoTexto('Agencia',"$cp.Agencia")
              gerarArquivo.escreverElementoTexto('ContaBancaria',"$cp.ContaBancaria")
              gerarArquivo.escreverElementoTexto('TipoContaBancaria',"$cp.TipoContaBancaria")
              gerarArquivo.escreverFimElemento();
            }
            
            gerarArquivo.escreverFimElemento();
          }senao{
            escreverElementoNulo("ContasPagadorasAnulacao","")
          }
          
          gerarArquivo.escreverFimElemento();
        }
        
        gerarArquivo.escreverFimElemento();
      }senao{
        escreverElementoNulo("LiquidacaoPagamentoDeEmpenhoAnulacao","")
      }
      
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaAnulacaoPagamentoDeEmpenhoConsignacaoRetencao = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaAnulacaoPagamentoDeEmpenhoConsignacaoRetencao.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
    
  //Decidindo qual busca usar dependendo de o que o cliente preencheu no campo adicional "Dt. envio RemessaPagEmpConRet" dentro do cadastro de entidade
  fonteEntidades = Dados.contabilidade.v1.entidades;
  camposEntidades = "camposAdicionais(padrao(dataEnvio_PagEmpConsigRet))"
  dadosEntidades = fonteEntidades.busca(campos:camposEntidades, criterio:"id = $entidade", primeiro:true)
  
  dados = [:]
  
  se(dadosEntidades.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor == "retenção"){
    dados = dadosSIGFIS.getRemessaAnulacaoPagamentoDeEmpenhoConsignacaoRetencao_v2(exercicio, entidade, mes, codigoUnidadeGestora);
  }senao{
    dados = dadosSIGFIS.getRemessaAnulacaoPagamentoDeEmpenhoConsignacaoRetencao(exercicio, entidade, mes, codigoUnidadeGestora);
  }

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaAnulacaoPagamentoDeEmpenhoConsignacaoRetencao');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('AnulacoesPagamentosDeEmpenhoConsignacoesRetencoes');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('AnulacaoPagamentoDeEmpenhoConsignacaoRetencao')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao', "$v.NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao")
      gerarArquivo.escreverElementoTexto('AnoNotaPagamentoDeEmpenhoConsignacaoRetencao', "$v.AnoNotaPagamentoDeEmpenhoConsignacaoRetencao")
      gerarArquivo.escreverElementoTexto('NumeroNotaAnulacao', "$v.NumeroNotaAnulacao")
      gerarArquivo.escreverElementoTexto('DataAnulacao', "${v.DataAnulacao == "1800-01-01" ? "" : v.DataAnulacao}")
      //gerarArquivo.escreverElementoTexto('Justificativa', "${funcoesSIGFIS.getString(v.Justificativa)}")
      gerarArquivo.escreverInicioElemento('Justificativa')
      gerarArquivo.escreverCData(v.Justificativa)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('CpfResponsavel', "$v.CpfResponsavel")
      gerarArquivo.escreverElementoTexto('TipoConsignacaoRetencaoPaga', "$v.TipoConsignacaoRetencaoPaga")
      gerarArquivo.escreverElementoTexto('TipoAnulacaoMovimento', "$v.TipoAnulacaoMovimento")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      
      se(v.AnulacaoLiquidacoesDePagamentoDeEmpenho.size() > 0){
        identificadorAnulLiqPag = 0;
        gerarArquivo.escreverInicioElemento('AnulacaoLiquidacoesDePagamentoDeEmpenho')
        v.AnulacaoLiquidacoesDePagamentoDeEmpenho.each{ lp ->
          identificadorAnulLiqPag += 1;
          gerarArquivo.escreverInicioElemento('AnulacaoPagamentoDeEmpenhoConsignacaoRetencaoLiquidacaoPagamento')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorAnulLiqPag")
          gerarArquivo.escreverElementoTexto('NumeroLiquidacaoEmpenho', "$lp.NumeroLiquidacaoEmpenho")
          gerarArquivo.escreverElementoTexto('AnoLiquidacaoEmpenho', "$lp.AnoLiquidacaoEmpenho")
          gerarArquivo.escreverElementoTexto('ValorConsignadoRetidoLiquidacao', "$lp.ValorConsignadoRetidoLiquidacao")
          
          se(lp.ContasPagadoras.size() > 0){
            identificadorAnulContaPag = 0;
            gerarArquivo.escreverInicioElemento('AnulacaoContasPagadoras')
            lp.ContasPagadoras.each{ cp ->
              identificadorAnulContaPag += 1;
              gerarArquivo.escreverInicioElemento('AnulacaoPagamentoDeEmpenhoConsignacaoRetencaoLiquidacaoPagamentoContaPagadora')
              gerarArquivo.escreverElementoTexto('Identificador', "$identificadorAnulContaPag")
              gerarArquivo.escreverElementoTexto('ValorContaPagadora', "$cp.ValorContaPagadora")
              gerarArquivo.escreverElementoTexto('Banco', "$cp.Banco")
              gerarArquivo.escreverElementoTexto('Agencia', "$cp.Agencia")
              gerarArquivo.escreverElementoTexto('ContaBancaria', "$cp.ContaBancaria")
              gerarArquivo.escreverElementoTexto('TipoContaBancaria', "$cp.TipoContaBancaria")
              gerarArquivo.escreverFimElemento();
            }
            gerarArquivo.escreverFimElemento();
          }senao{
            /*listaValidacoes << [
              tipoMsg: 'E',
              msg: "[$nomeArquivo] -> Não foi encontrado conta pagadora para a anulação $identificador",
              sistema: entidade,
              link: "https://contabil.betha.cloud/",
              solucao: "" //ver com o Daniel
            ]*/

            escreverElementoNulo("AnulacaoContasPagadoras","")
          }
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      }senao{
        escreverElementoNulo("LiquidacoesDePagamento","")
      }
      
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

///////////////////////// ARQUIVOS DE RESTOS A PAGAR (INSCRIÇÃO, LIQUIDAÇÃO E PAGAMENTO) //////////////////////////
getRemessaInscricaoRestosPagar = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaInscricaoRestosPagar.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaInscricaoRestosPagar(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaInscricaoRestosPagar');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('InscricoesRestosPagar');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('InscricaoRestosPagar')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('Exercicio', "$v.Exercicio")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('DataInscricao', "${v.DataInscricao == "1800-01-01" ? "" : v.DataInscricao}")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('ValorRestosPagarProcessado', "$v.ValorRestosPagarProcessado")
      gerarArquivo.escreverElementoTexto('ValorRestosPagarNaoProcessado', "$v.ValorRestosPagarNaoProcessado")
      //gerarArquivo.escreverElementoTexto('Justificativa', "${funcoesSIGFIS.getString(v.Justificativa)}")
      gerarArquivo.escreverInicioElemento('Justificativa')
      gerarArquivo.escreverCData(v.Justificativa)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaRestosPagarCancelamento = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaRestosPagarCancelamento.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaRestosPagarCancelamento(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaRestosPagarCancelamento');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');
  
  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('RestosPagarCancelamentos');
    dados.each{ k, v ->
      // Validações
      se(v.Cpf == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não existe nenhum responsável informado para o cancelamento nº $v.NumeroCancelamento/$v.AnoCancelamento do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a anulação da liquidação e preencher o CPF de responsável pela anulação!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('RestosPagarCancelamento')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Tipo', "$v.Tipo")
      gerarArquivo.escreverElementoTexto('NumeroCancelamento', "$v.NumeroCancelamento")
      gerarArquivo.escreverElementoTexto('DataCancelamento', "${v.DataCancelamento == "1800-01-01" ? "" : v.DataCancelamento}")
      gerarArquivo.escreverElementoTexto('AnoCancelamento', "$v.AnoCancelamento")
      gerarArquivo.escreverElementoTexto('Cpf', "$v.Cpf")
      //gerarArquivo.escreverElementoTexto('Justificativa', "${funcoesSIGFIS.getString(v.Justificativa)}")
      gerarArquivo.escreverInicioElemento('Justificativa')
      gerarArquivo.escreverCData(v.Justificativa)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")

      se (v.Liquidacoes.size > 0){
        identificadorLiqRestPag = 0;
        gerarArquivo.escreverInicioElemento('Liquidacoes')
        v.Liquidacoes.each{ lrp ->
          identificadorLiqRestPag += 1;
          gerarArquivo.escreverInicioElemento('LiquidacaoRestosPagar')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorLiqRestPag")
          gerarArquivo.escreverElementoTexto('NumeroNotaLiquidacao', "$lrp.NumeroNotaLiquidacao")
          gerarArquivo.escreverElementoTexto('AnoLiquidacao', "$lrp.AnoLiquidacao")
          gerarArquivo.escreverElementoTexto('Valor', "$lrp.Valor")
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      } senao {
        escreverElementoNulo('Liquidacoes', v.Liquidacoes)
      //  gerarArquivo.escrever('<Liquidacoes xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>')
      }
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoRestosPagar = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoRestosPagar.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoRestosPagar(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoRestosPagar');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesRestosPagar');
    dados.each{ k, v ->
      // Validações
      se(v.ResponsaveisLiquidacao.size == 0){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não existe nenhum responsável informado para a liquidação nº $v.NumeroNotaLiquidacao/$v.AnoLiquidacao do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a liquidação de empenho e adicionar pelo menos um CPF de responsável!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoRestosPagar')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('NumeroNotaLiquidacao', "$v.NumeroNotaLiquidacao")
      gerarArquivo.escreverElementoTexto('AnoLiquidacao', "$v.AnoLiquidacao")
      gerarArquivo.escreverElementoTexto('DataLiquidacao', "${v.DataLiquidacao == "1800-01-01" ? "" : v.DataLiquidacao}")
      gerarArquivo.escreverElementoTexto('ValorLiquidacao', "$v.ValorLiquidacao")
      gerarArquivo.escreverElementoTexto('TipoDocumento', "$v.TipoDocumento")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")

      indentificadorRespLiq = 0;
      gerarArquivo.escreverInicioElemento('ResponsaveisLiquidacao')
      v.ResponsaveisLiquidacao.each{ rl ->
        indentificadorRespLiq += 1;
        gerarArquivo.escreverInicioElemento('Responsavel')
        gerarArquivo.escreverElementoTexto('Identificador', "$indentificadorRespLiq")
        gerarArquivo.escreverElementoTexto('CPFResponsavel', "$rl.CPFResponsavel")
        gerarArquivo.escreverFimElemento();
      }
      gerarArquivo.escreverFimElemento();

      identificadorSubElemento = 0;
      gerarArquivo.escreverInicioElemento('SubElementos')
      v.SubElementos.each{ sel ->
        // Validações
        se(sel.NaturezaDespesa == ""){
          listaValidacoes << [
            tipoMsg: 'E',
            msg: "[$nomeArquivo] -> A natureza de despesa $sel.NaturezaDespesaOriginal não foi encontrada no TCE para o empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
            sistema: entidade,
            link: "https://contabil.betha.cloud/",
            solucao: "Acessar a natureza de despesa e ajustar o campo adcional ou alterar o desdobramento da natureza no empenho!"
          ]
        }
        // Montagem
        identificadorSubElemento += 1;
        gerarArquivo.escreverInicioElemento('LiquidacaoRestosPagarSubelemento')
        gerarArquivo.escreverElementoTexto('Identificador', "$identificadorSubElemento")
        gerarArquivo.escreverElementoTexto('Valor', "$sel.Valor")
        gerarArquivo.escreverElementoTexto('NaturezaDespesa', "$sel.NaturezaDespesa")
        gerarArquivo.escreverFimElemento();
      }
      gerarArquivo.escreverFimElemento();

      se (v.ConsignacoesRetencoes.size > 0) {
        identificadorConsigRet = 0;
        gerarArquivo.escreverInicioElemento('ConsignacoesRetencoes')
        v.ConsignacoesRetencoes.each{ cr ->
          identificadorConsigRet += 1;
          gerarArquivo.escreverInicioElemento('ConsignacaoRetencao')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorConsigRet")
          gerarArquivo.escreverElementoTexto('ContaContabil', "$cr.ContaContabil")
          gerarArquivo.escreverElementoTexto('TipoConsignacaoRetencao', "$cr.TipoConsignacaoRetencao")
          gerarArquivo.escreverElementoTexto('CodigoFonteRecurso', "$cr.CodigoFonteRecurso")
          gerarArquivo.escreverElementoTexto('CpfCnpjCredor', "$cr.CpfCnpjCredor")
          gerarArquivo.escreverElementoTexto('NaturezaCredor', "$cr.NaturezaCredor")
          gerarArquivo.escreverElementoTexto('NomeCredor', "$cr.NomeCredor")
          gerarArquivo.escreverElementoTexto('Valor', "$cr.Valor")
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      } senao {
        escreverElementoNulo('ConsignacoesRetencoes', v.ConsignacoesRetencoes)
      //  gerarArquivo.escrever('<ConsignacoesRetencoes xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>')
      }
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoRestosPagarFolhaPagamento = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoRestosPagarFolhaPagamento.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoRestosPagarFolhaPagamento(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoRestosPagarFolhaPagamento');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesRestosPagarFolhasPagamentos');
    dados.each{ k, v ->
      // Validações
      se(v.AnoReferencia == "" || v.MesReferencia == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado o período de referência da folha para a liquidação nº $v.NumeroLiquidacaoRestosPagar/$v.AnoLiquidacaoRestosPagar do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a liquidação de empenho e preencher a referência da folha nos campos adicionais!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoRestosPagarFolhaPagamento')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoRestosPagar', "$v.NumeroLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('NumeroFolhaPagamento', "$v.NumeroFolhaPagamento")
      gerarArquivo.escreverElementoTexto('AnoReferencia', "$v.AnoReferencia")
      gerarArquivo.escreverElementoTexto('MesReferencia', "$v.MesReferencia")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('Objeto', "$v.Objeto")
      gerarArquivo.escreverElementoTexto('AnoLiquidacaoRestosPagar', "$v.AnoLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestoraResponsavel', "$v.CodigoUnidadeGestoraResponsavel")
      gerarArquivo.escreverElementoTexto('CodigoTipoFolhaPagamento', "$v.CodigoTipoFolhaPagamento")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoRestosPagarAdiantamento = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoRestosPagarAdiantamento.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoRestosPagarAdiantamento(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoRestosPagarAdiantamento');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesRestosPagarAdiantamentos');
    dados.each{ k, v ->
      // Validações
      se(v.CpfServidor == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado o CPF do servidor no cadastro do credor para a liquidação nº $v.NumeroLiquidacaoRestosPagar/$v.AnoLiquidacaoRestosPagar do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar o cadastro do credor e preencher o CPF, caso seja pessoa jurídica, preencher nos campos adicionais!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoRestosPagarAdiantamento')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoRestosPagar', "$v.NumeroLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CpfResponsavel', "$v.CpfResponsavel")
      gerarArquivo.escreverElementoTexto('CpfServidor', "$v.CpfServidor")
      gerarArquivo.escreverElementoTexto('NomeServidor', "$v.NomeServidor")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      escreverElementoNulo('DataConcessao', v.DataConcessao)
      escreverElementoNulo('DataLimite', v.DataLimite)
      //se (v.DataConcessao != "") { gerarArquivo.escreverElementoTexto('DataConcessao', "${v.DataConcessao == "1800-01-01" ? "" : v.DataConcessao}") } senao { gerarArquivo.escrever('<DataConcessao xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>') }
      //se (v.DataLimite != "") { gerarArquivo.escreverElementoTexto('DataLimite', "${v.DataLimite == "1800-01-01" ? "" : v.DataLimite}") } senao { gerarArquivo.escrever('<DataLimite xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>') }
      //gerarArquivo.escreverElementoTexto('Finalidade', "${funcoesSIGFIS.getString(v.Finalidade)}")
      gerarArquivo.escreverInicioElemento('Finalidade')
      gerarArquivo.escreverCData(v.Finalidade)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('AnoLiquidacaoRestosPagar', "$v.AnoLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('ProcessoAdministrativo', "$v.ProcessoAdministrativo")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoRestosPagarDiaria = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoRestosPagarDiaria.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoRestosPagarDiaria(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoRestosPagarDiaria');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesRestosPagarDiarias');
    dados.each{ k, v ->
      se(v.DataRetorno == "1800-01-01"){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado uma data de retorno na diária $v.NumeroDiaria do exercício ${v.DataSaida.take(4)}",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar o cadastro da diária $v.NumeroDiaria e preencher uma data de retorno"
        ]  
      }

      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoRestosPagarDiaria')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoRestosPagar', "$v.NumeroLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('AnoLiquidacaoRestosPagar', "$v.AnoLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CPFServidor', "$v.CPFServidor")
      gerarArquivo.escreverElementoTexto('NumeroDiaria', "$v.NumeroDiaria")
      gerarArquivo.escreverElementoTexto('Nome', "$v.Nome")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('QuantidadeDiarias', "$v.QuantidadeDiarias")
      gerarArquivo.escreverElementoTexto('DataSaida', "${v.DataSaida == "1800-01-01" ? "" : v.DataSaida}")
      gerarArquivo.escreverElementoTexto('DataRetorno', "${v.DataRetorno == "1800-01-01" ? "" : v.DataRetorno}")
      gerarArquivo.escreverElementoTexto('IndicadorDestino', "$v.IndicadorDestino")
      gerarArquivo.escreverElementoTexto('EstadoDestino', "$v.EstadoDestino")
      gerarArquivo.escreverElementoTexto('CidadeDestino', "$v.CidadeDestino")
      escreverElementoNulo('PaisDestino', v.PaisDestino)
   //   se (v.PaisDestino != "") { gerarArquivo.escreverElementoTexto('PaisDestino', "$v.PaisDestino") } senao { gerarArquivo.escrever('<PaisDestino xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>') }
      gerarArquivo.escreverElementoTexto('ObjetoDiaria', "$v.ObjetoDiaria")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoRestosPagarNotaFiscal = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoRestosPagarNotaFiscal.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoRestosPagarNotaFiscal(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoRestosPagarNotaFiscal');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesRestosPagarNotasFiscais');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoRestosPagarNotaFiscal')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoRestosPagar', "$v.NumeroLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('AnoLiquidacaoRestosPagar', "$v.AnoLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('DANFE', "$v.DANFE")
      
      se(v.ChaveDANFE?:false){
        gerarArquivo.escreverElementoTexto('ChaveDANFE', "$v.ChaveDANFE")
      }senao{
        escreverElementoNulo('ChaveDANFE',"$v.ChaveDANFE")
      }
      
      gerarArquivo.escreverElementoTexto('NumeroNF', "$v.NumeroNF")
      gerarArquivo.escreverElementoTexto('Serie', "$v.Serie")
      gerarArquivo.escreverElementoTexto('Data', "${v.Data == "1800-01-01" ? "" : v.Data}")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('DataAtestacao', "${v.DataAtestacao == "1800-01-01" ? "" : v.DataAtestacao}")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")

      se (v.Atestadores.size > 0) {
        identificadorAtestador = 0;
        gerarArquivo.escreverInicioElemento('Atestadores')
        v.Atestadores.each{ a ->
          identificadorAtestador += 1;
          gerarArquivo.escreverInicioElemento('Atestador')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorAtestador")
          gerarArquivo.escreverElementoTexto('NomeAtestador', "$a.NomeAtestador")
          gerarArquivo.escreverElementoTexto('CPF', "$a.CPF")
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      } senao {
        escreverElementoNulo('Atestadores', v.Atestadores)
      //  gerarArquivo.escrever('<Atestadores xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>')
      }
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoRestosPagarDocumentoDiverso = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoRestosPagarDocumentoDiverso.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoRestosPagarDocumentoDiverso(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoRestosPagarDocumentoDiverso');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesRestosPagarDocumentosDiversos');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoRestosPagarDocumentoDiverso')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('AnoLiquidacaoRestosPagar', "$v.AnoLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoRestosPagar', "$v.NumeroLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('Tipo', "$v.Tipo")
      gerarArquivo.escreverElementoTexto('FornecedorEstrangeiro', "$v.FornecedorEstrangeiro")
      gerarArquivo.escreverElementoTexto('NumeroDocumento', "$v.NumeroDocumento")
      gerarArquivo.escreverElementoTexto('DataEmissao', "${v.DataEmissao == "1800-01-01" ? "" : v.DataEmissao}")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('CpfCnpjNifEmitente', "$v.CpfCnpjNifEmitente")
      gerarArquivo.escreverElementoTexto('NaturezaEmitente', "$v.NaturezaEmitente")
      gerarArquivo.escreverElementoTexto('Nome', "$v.Nome")
      gerarArquivo.escreverElementoTexto('DataAtestacao', "${v.DataAtestacao == "1800-01-01" ? "" : v.DataAtestacao}")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")

      se (v.Atestadores.size > 0) {
        identificadorAtestador = 0;
        gerarArquivo.escreverInicioElemento('Atestadores')
        v.Atestadores.each{ a ->
          identificadorAtestador += 1;
          gerarArquivo.escreverInicioElemento('Atestador')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorAtestador")
          gerarArquivo.escreverElementoTexto('Nome', "$a.Nome")
          gerarArquivo.escreverElementoTexto('CPF', "$a.CPF")
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      } senao {
        escreverElementoNulo('Atestadores', v.Atestadores)
      //  gerarArquivo.escrever('<Atestadores xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>')
      }
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaLiquidacaoRestosPagarAnulacao = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaLiquidacaoRestosPagarAnulacao.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaLiquidacaoRestosPagarAnulacao(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaLiquidacaoRestosPagarAnulacao');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('LiquidacoesRestosPagarAnulacoes');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('LiquidacaoRestosPagarAnulacao')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('NumeroLiquidacaoRestosPagar', "$v.NumeroLiquidacaoRestosPagar")
      gerarArquivo.escreverElementoTexto('AnoLiquidacao', "$v.AnoLiquidacao")
      gerarArquivo.escreverElementoTexto('NumeroDocumentoAnulacao', "$v.NumeroDocumentoAnulacao")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('DataAnulacao', "${v.DataAnulacao == "1800-01-01" ? "" : v.DataAnulacao}")
      gerarArquivo.escreverElementoTexto('CPFResponsavel', "$v.CPFResponsavel")
      //gerarArquivo.escreverElementoTexto('Justificativa', "${funcoesSIGFIS.getString(v.Justificativa)}")
      gerarArquivo.escreverInicioElemento('Justificativa')
      gerarArquivo.escreverCData(v.Justificativa)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      
      se(v.AnulacoesResponsaveis.size() > 0){
        gerarArquivo.escreverInicioElemento("LiquidacoesRestosPagarAnulacoesResponsaveis")
        identificadorRPAR = 0
        
        v.AnulacoesResponsaveis.each{ ar ->
          identificadorRPAR += 1
          
          gerarArquivo.escreverInicioElemento("LiquidacaoRestosPagarAnulacaoResponsavel")
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorRPAR")
          gerarArquivo.escreverElementoTexto('CPFResponsavel', "$ar.CPFResponsavel")
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
      }senao{
        escreverElementoNulo("LiquidacoesRestosPagarAnulacoesResponsaveis","")
      }
      
      se(v.AnulacaoSubElementos.size() > 0){
        identificadorSubElemento = 0;
        gerarArquivo.escreverInicioElemento('LiquidacoesRestosPagarAnulacoesSubElementos')
        
        v.AnulacaoSubElementos.each{ an ->
          // Validações
          se(an.NaturezaDespesa == ""){
            listaValidacoes << [
              tipoMsg: 'E',
              msg: "[$nomeArquivo] -> A natureza de despesa $an.NaturezaDespesaOriginal não foi encontrada no TCE para o empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
              sistema: entidade,
              link: "https://contabil.betha.cloud/",
              solucao: "Acessar a natureza de despesa e ajustar o campo adcional ou alterar o desdobramento da natureza no empenho!"
            ]
          }
          
          identificadorSubElemento += 1
          gerarArquivo.escreverInicioElemento('LiquidacaoRestosPagarAnulacaoSubElemento')
          gerarArquivo.escreverElementoTexto('Identificador',"$identificadorSubElemento")
          gerarArquivo.escreverElementoTexto('Valor',"$an.Valor")
          gerarArquivo.escreverElementoTexto('NaturezaDespesa',"$an.NaturezaDespesa")
          gerarArquivo.escreverFimElemento();
        }
        
        gerarArquivo.escreverFimElemento();
      }senao{
        escreverElementoNulo("LiquidacoesRestosPagarAnulacoesSubElementos","")
      }
      
      escreverElementoNulo("LiquidacoesRestosPagarAnulacoesConsignacoesRetencoes","")
      
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaPagamentoRestosPagar = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPagamentoRestosPagar.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaPagamentoRestosPagar(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPagamentoRestosPagar');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('PagamentosRestosPagar');
    dados.each{ k, v ->
      // Validações
      se(v.CPFResponsavel == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado o CPF do responsável do pagamento nº $v.NumeroNotaPagamento/$v.AnoPagamento",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar o pagamento de empenho e preencher o campo adicional do CPF de responsável!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('PagamentoRestosPagar')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroNotaPagamento', "$v.NumeroNotaPagamento")
      gerarArquivo.escreverElementoTexto('AnoPagamento', "$v.AnoPagamento")
      gerarArquivo.escreverElementoTexto('DataPagamento', "${v.DataPagamento == "1800-01-01" ? "" : v.DataPagamento}")
      gerarArquivo.escreverElementoTexto('ValorPagamento', "$v.ValorPagamento")
      gerarArquivo.escreverElementoTexto('CPFResponsavel', "$v.CPFResponsavel")

      identificadorLiqPag = 0;
      gerarArquivo.escreverInicioElemento('LiquidacoesPagamentos')
      v.LiquidacoesPagamentos.each{ lp ->
        identificadorLiqPag += 1;
        gerarArquivo.escreverInicioElemento('LiquidacaoPagamento')
        gerarArquivo.escreverElementoTexto('Identificador', "$identificadorLiqPag")
        gerarArquivo.escreverElementoTexto('AnoEmpenho', "$lp.AnoEmpenho")
        gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$lp.NumeroEmpenho")
        gerarArquivo.escreverElementoTexto('NumeroLiquidacaoRestosPagar', "$lp.NumeroLiquidacaoRestosPagar")
        gerarArquivo.escreverElementoTexto('AnoLiquidacaoRestosPagar', "$lp.AnoLiquidacaoRestosPagar")
        gerarArquivo.escreverElementoTexto('CodigoOrgao', "$lp.CodigoOrgao")
      	gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$lp.CodigoUnidadeOrcamentaria")
        gerarArquivo.escreverElementoTexto('ValorPagamentoLiquidacao', "$lp.ValorPagamentoLiquidacao")

        identificadorContaPag = 0;
        gerarArquivo.escreverInicioElemento('ContasPagadoras')
        lp.ContasPagadoras.each{ cp ->
          identificadorContaPag += 1;
          gerarArquivo.escreverInicioElemento('ContaPagadora')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorContaPag")
          gerarArquivo.escreverElementoTexto('ValorContaPagadora', "$cp.ValorContaPagadora")
          gerarArquivo.escreverElementoTexto('Banco', "$cp.Banco")
          gerarArquivo.escreverElementoTexto('Agencia', "$cp.Agencia")
          gerarArquivo.escreverElementoTexto('ContaBancaria', "$cp.ContaBancaria")
          gerarArquivo.escreverElementoTexto('TipoContaBancaria', "$cp.TipoContaBancaria")
          gerarArquivo.escreverFimElemento();
        }
        gerarArquivo.escreverFimElemento();
        gerarArquivo.escreverFimElemento();
      }
      gerarArquivo.escreverFimElemento();
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaPagamentoRestosPagarAnulacao = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPagamentoRestosPagarAnulacao.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaPagamentoRestosPagarAnulacao(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPagamentoRestosPagarAnulacao');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('PagamentosRestosPagarAnulacoes');
    dados.each{ k, v ->
      // Validações
      se(v.CPFResponsavel == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não existe nenhum responsável informado para a anulação nº $v.NumeroAnulacao/$v.DataAnulacao do pagamento nº $v.NumeroNotaPagamento/v.AnoPagamentoRestosPagar do empenho nº $v.NumeroEmpenho/$v.AnoEmpenho",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a anulação do pagamento e preencher o CPF de responsável pela anulação!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('PagamentoRestosPagarAnulacao')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('NumeroEmpenho', "$v.NumeroEmpenho")
      gerarArquivo.escreverElementoTexto('AnoEmpenho', "$v.AnoEmpenho")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroAnulacao', "$v.NumeroAnulacao")
      gerarArquivo.escreverElementoTexto('DataAnulacao', "$v.DataAnulacao")
      gerarArquivo.escreverElementoTexto('NumeroNotaPagamento', "$v.NumeroNotaPagamento")
      gerarArquivo.escreverElementoTexto('AnoPagamentoRestosPagar', "$v.AnoPagamentoRestosPagar")
      gerarArquivo.escreverElementoTexto('CPFResponsavel', "$v.CPFResponsavel")
      //gerarArquivo.escreverElementoTexto('Justificativa', "${funcoesSIGFIS.getString(v.Justificativa)}")
      gerarArquivo.escreverInicioElemento('Justificativa')
      gerarArquivo.escreverCData(v.Justificativa)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      
      se(v.LiquidacoesPagamentosRestosPagarAnulacoes.size() > 0){
        gerarArquivo.escreverInicioElemento('LiquidacoesPagamentosRestosPagarAnulacoes')
        identificadorLiquidacaoPagamentoRestoAnul = 0
        
        v.LiquidacoesPagamentosRestosPagarAnulacoes.each{ lprpa ->
          identificadorLiquidacaoPagamentoRestoAnul += 1
          
          gerarArquivo.escreverInicioElemento('LiquidacaoPagamentoRestosPagarAnulacao')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorLiquidacaoPagamentoRestoAnul")
          gerarArquivo.escreverElementoTexto('AnoEmpenho',"$lprpa.AnoEmpenho")
          gerarArquivo.escreverElementoTexto('NumeroEmpenho',"$lprpa.NumeroEmpenho")
          gerarArquivo.escreverElementoTexto('NumeroLiquidacaoRestosPagar', "$lprpa.NumeroLiquidacaoEmpenho")
          gerarArquivo.escreverElementoTexto('AnoLiquidacaoRestosPagar', "$lprpa.AnoLiquidacaoEmpenho")
          gerarArquivo.escreverElementoTexto('CodigoOrgao', "$lprpa.CodigoOrgao")
          gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$lprpa.CodigoUnidadeOrcamentaria")
          gerarArquivo.escreverElementoTexto('ValorPagamentoLiquidacao', "$lprpa.ValorPagamentoLiquidacao")
          
          se(lprpa.ContasPagadoras.size() > 0){
            gerarArquivo.escreverInicioElemento('LiquidacoesPagamentosRestosPagarContasPagadorasAnulacoes')
            identificadorContasPagadoras = 0
            
            lprpa.ContasPagadoras.each{ cp ->
              identificadorContasPagadoras += 1
              
              gerarArquivo.escreverInicioElemento('LiquidacaoPagamentoRestosPagarContaPagadoraAnulacao')
              gerarArquivo.escreverElementoTexto('Identificador',"$identificadorContasPagadoras")
              gerarArquivo.escreverElementoTexto('ValorContaPagadora',"$cp.ValorContaPagadora")
              gerarArquivo.escreverElementoTexto('Banco',"$cp.Banco")
              gerarArquivo.escreverElementoTexto('Agencia',"$cp.Agencia")
              gerarArquivo.escreverElementoTexto('ContaBancaria',"$cp.ContaBancaria")
              gerarArquivo.escreverElementoTexto('TipoContaBancaria',"$cp.TipoContaBancaria")
              gerarArquivo.escreverFimElemento();
            }
            
            gerarArquivo.escreverFimElemento();
          }senao{
            escreverElementoNulo("LiquidacoesPagamentosRestosPagarContasPagadorasAnulacoes","")
          }
          
          gerarArquivo.escreverFimElemento();
        }
        
        gerarArquivo.escreverFimElemento();
      }senao{
        escreverElementoNulo("LiquidacoesPagamentosRestosPagarAnulacoes","")
      }
      
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaPagamentoRestosPagarConsignacaoRetencao = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPagamentoRestosPagarConsignacaoRetencao.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
    
  //Decidindo qual busca usar dependendo de o que o cliente preencheu no campo adicional "Dt. envio RemessaPagEmpConRet" dentro do cadastro de entidade
  fonteEntidades = Dados.contabilidade.v1.entidades;
  camposEntidades = "camposAdicionais(padrao(dataEnvio_PagEmpConsigRet))"
  dadosEntidades = fonteEntidades.busca(campos:camposEntidades, criterio:"id = $entidade", primeiro:true)
  
  dados = [:]

  se(dadosEntidades.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor == "retenção"){
    dados = dadosSIGFIS.getRemessaPagamentoRestosPagarConsignacaoRetencao_v2(exercicio, entidade, mes, codigoUnidadeGestora);
  }senao{
    dados = dadosSIGFIS.getRemessaPagamentoRestosPagarConsignacaoRetencao(exercicio, entidade, mes, codigoUnidadeGestora);
  }

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPagamentoRestosPagarConsignacaoRetencao');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('PagamentosRestosPagarConsignacoesRetencoes');
    dados.each{ k, v ->
      // Validações
      se(v.CPF == ""){
        if(v.origemDados == "despesa_extra"){
          listaValidacoes << [
            tipoMsg: 'E',
            msg: "[$nomeArquivo] -> Não foi informado o CPF do responsável pela despesa extra nº $v.NumeroNotaPagamentoRestosPagarConsignacaoRetencao",
            sistema: entidade,
            link: "https://contabil.betha.cloud/",
            solucao: "Acessar a despesa extra e preencher o CPF do responsável nos campos adicionais!"
          ]
        }else if(v.origemDados in ["retencao_liquidacao","retencao_pagamento"]){
          listaValidacoes << [
            tipoMsg: 'E',
            msg: "[$nomeArquivo] -> Não foi informado o CPF de responsável padrão da entidade, acesse o cadastro de entidade e preencha o campo adicional \"CPF do responsável padrão\"",
            sistema: entidade,
            link: "https://contabil.betha.cloud/",
            solucao: "Acessar o cadastro da entidade e preencher o CPF do responsável nos campos adicionais!"
          ]
        }
      }

      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('PagamentoRestosPagarConsignacaoRetencao')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroRestosPagarEmpenho', "$v.NumeroRestosPagarEmpenho")
      gerarArquivo.escreverElementoTexto('AnoRestosPagarEmpenho', "$v.AnoRestosPagarEmpenho")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('NumeroNotaPagamentoRestosPagarConsignacaoRetencao', "$v.NumeroNotaPagamentoRestosPagarConsignacaoRetencao")
      gerarArquivo.escreverElementoTexto('AnoNotaPagamentoRestosPagarConsignacaoRetencao', "$v.AnoNotaPagamentoRestosPagarConsignacaoRetencao")
      gerarArquivo.escreverElementoTexto('DataPagamento', "${v.DataPagamento == "1800-01-01" ? "" : v.DataPagamento}")
      gerarArquivo.escreverElementoTexto('TipoConsignacaoRetencaoPaga', "$v.TipoConsignacaoRetencaoPaga")
      gerarArquivo.escreverElementoTexto('ValorPago', "$v.ValorPago")
      gerarArquivo.escreverElementoTexto('NomeCredor', "$v.NomeCredor")
      gerarArquivo.escreverElementoTexto('CpfCnpjCredor', "$v.CpfCnpjCredor")
      gerarArquivo.escreverElementoTexto('NaturezaCredor', "$v.NaturezaCredor")
      gerarArquivo.escreverElementoTexto('CPF', "$v.CPF")
      gerarArquivo.escreverElementoTexto('ConversaoReceita', "$v.ConversaoReceita")

      identificadorLiqPag = 0;
      gerarArquivo.escreverInicioElemento('LiquidacoesDePagamento')
      v.LiquidacoesDePagamento.each{ lp ->
        identificadorLiqPag += 1;
        gerarArquivo.escreverInicioElemento('PagamentoRestosPagarConsignacaoRetencaoLiquidacaoPagamento')
        gerarArquivo.escreverElementoTexto('Identificador', "$identificadorLiqPag")
        gerarArquivo.escreverElementoTexto('NumeroLiquidacaoRestosPagar', "$lp.NumeroLiquidacaoRestosPagar")
        gerarArquivo.escreverElementoTexto('AnoLiquidacaoRestosPagar', "$lp.AnoLiquidacaoRestosPagar")
        gerarArquivo.escreverElementoTexto('ValorConsignadoRetidoLiquidacao', "$lp.ValorConsignadoRetidoLiquidacao")

        se(lp.ContasPagadoras.size() > 0){
          identificadorContaPag = 0;
          gerarArquivo.escreverInicioElemento('ContasPagadoras')
          lp.ContasPagadoras.each{ cp ->
            identificadorContaPag += 1;
            gerarArquivo.escreverInicioElemento('PagamentoRestosPagarConsignacaoRetencaoLiquidacaoPagamentoContaPagadora')
            gerarArquivo.escreverElementoTexto('Identificador', "$identificadorContaPag")
            gerarArquivo.escreverElementoTexto('ValorContaPagadora', "$cp.ValorContaPagadora")
            gerarArquivo.escreverElementoTexto('Banco', "$cp.Banco")
            gerarArquivo.escreverElementoTexto('Agencia', "$cp.Agencia")
            gerarArquivo.escreverElementoTexto('ContaBancaria', "$cp.ContaBancaria")
            gerarArquivo.escreverElementoTexto('TipoContaBancaria', "$cp.TipoContaBancaria")
            gerarArquivo.escreverFimElemento();
          }
          gerarArquivo.escreverFimElemento();
          gerarArquivo.escreverFimElemento();
        }senao{
          /*listaValidacoes << [
            tipoMsg: 'E',
            msg: "[$nomeArquivo] -> Não foi encontrado conta pagadora para o identificador $identificador",
            sistema: entidade,
            link: "https://contabil.betha.cloud/",
            solucao: "" //ver com o Daniel
          ]*/
          
          escreverElementoNulo("ContasPagadoras","")
        }
      }
      gerarArquivo.escreverFimElemento();
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaAnulacaoPagamentoRestosPagarConsignacaoRetencao = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaAnulacaoPagamentoRestosPagarConsignacaoRetencao.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
    
  //Decidindo qual busca usar dependendo de o que o cliente preencheu no campo adicional "Dt. envio RemessaPagEmpConRet" dentro do cadastro de entidade
  fonteEntidades = Dados.contabilidade.v1.entidades;
  camposEntidades = "camposAdicionais(padrao(dataEnvio_PagEmpConsigRet))"
  dadosEntidades = fonteEntidades.busca(campos:camposEntidades, criterio:"id = $entidade", primeiro:true)
  
  dados = [:]
  
  se(dadosEntidades.camposAdicionais.padrao.dataEnvio_PagEmpConsigRet.valor == "retenção"){
    dados = dadosSIGFIS.getRemessaAnulacaoPagamentoRestosPagarConsignacaoRetencao_v2(exercicio, entidade, mes, codigoUnidadeGestora);
  }senao{
    dados = dadosSIGFIS.getRemessaAnulacaoPagamentoRestosPagarConsignacaoRetencao(exercicio, entidade, mes, codigoUnidadeGestora);
  }

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaAnulacaoPagamentoRestosPagarConsignacaoRetencao');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('AnulacoesPagamentosRestosPagarConsignacoesRetencoes');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('AnulacaoPagamentoRestosPagarConsignacaoRetencao')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroRestosPagarEmpenho', "$v.NumeroRestosPagarEmpenho")
      gerarArquivo.escreverElementoTexto('AnoRestosPagarEmpenho', "$v.AnoRestosPagarEmpenho")
      gerarArquivo.escreverElementoTexto('NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao', "$v.NumeroNotaPagamentoDeEmpenhoConsignacaoRetencao")
      gerarArquivo.escreverElementoTexto('AnoNotaPagamentoDeEmpenhoConsignacaoRetencao', "$v.AnoNotaPagamentoDeEmpenhoConsignacaoRetencao")
      gerarArquivo.escreverElementoTexto('NumeroNotaAnulacao', "$v.NumeroNotaAnulacao")
      gerarArquivo.escreverElementoTexto('DataAnulacao', "${v.DataAnulacao == "1800-01-01" ? "" : v.DataAnulacao}")
      //gerarArquivo.escreverElementoTexto('Justificativa', "${funcoesSIGFIS.getString(v.Justificativa)}")
      gerarArquivo.escreverInicioElemento('Justificativa')
      gerarArquivo.escreverCData(v.Justificativa)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('CpfResponsavel', "$v.CpfResponsavel")
      gerarArquivo.escreverElementoTexto('TipoConsignacaoRetencaoPaga', "$v.TipoConsignacaoRetencaoPaga")    
      gerarArquivo.escreverElementoTexto('TipoAnulacaoMovimento', "$v.TipoAnulacaoMovimento")
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      
      se(v.AnulacaoLiquidacoesDePagamentoDeEmpenho.size() > 0){
        gerarArquivo.escreverInicioElemento('LiquidacoesDePagamentosRPConsignacoesRetencoesAnulacoes')
        identificadorAnulLiquidacaoPagEmpenho = 0
        
        v.AnulacaoLiquidacoesDePagamentoDeEmpenho.each{ alpe ->
          identificadorAnulLiquidacaoPagEmpenho += 1
          
          gerarArquivo.escreverInicioElemento('PagamentoRestosPagarConsignacaoRetencaoLiquidacaoPagamentoAnulacao')
          gerarArquivo.escreverElementoTexto('Identificador', "$identificadorAnulLiquidacaoPagEmpenho")
          gerarArquivo.escreverElementoTexto('NumeroLiquidacaoRestosPagar', "$alpe.NumeroLiquidacaoRestosPagar")
          gerarArquivo.escreverElementoTexto('AnoLiquidacaoRestosPagar', "$alpe.AnoLiquidacaoRestosPagar")
          gerarArquivo.escreverElementoTexto('ValorConsignadoRetidoLiquidacao', "$alpe.ValorConsignadoRetidoLiquidacao")
          
          se(alpe.ContasPagadoras.size() > 0){
            gerarArquivo.escreverInicioElemento('ContasPagadorasRPConsignacoesRetencoesAnulacoes')
            identificadorContasPagadoras = 0
            
            alpe.ContasPagadoras.each{ cp ->
              identificadorContasPagadoras += 1
              
              gerarArquivo.escreverInicioElemento('PagamentoRestosPagarConsignacaoRetencaoLiquidacaoPagamentoContaPagadoraAnulacao')
              gerarArquivo.escreverElementoTexto('Identificador',"$identificadorContasPagadoras")
              gerarArquivo.escreverElementoTexto('ValorContaPagadora',"$cp.ValorContaPagadora")
              gerarArquivo.escreverElementoTexto('Banco',"$cp.Banco")
              gerarArquivo.escreverElementoTexto('Agencia',"$cp.Agencia")
              gerarArquivo.escreverElementoTexto('ContaBancaria',"$cp.ContaBancaria")
              gerarArquivo.escreverElementoTexto('TipoContaBancaria',"$cp.TipoContaBancaria")
              gerarArquivo.escreverFimElemento();
            }
            
            gerarArquivo.escreverFimElemento();
          }senao{
            escreverElementoNulo("ContasPagadorasRPConsignacoesRetencoesAnulacoes","")
          }
          
          gerarArquivo.escreverFimElemento();
        }
        
        gerarArquivo.escreverFimElemento();
      }senao{
        escreverElementoNulo("PagamentoRestosPagarConsignacaoRetencaoLiquidacaoPagamentoAnulacao","")
      }
      
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

///////////////////////// CONTA BANCÁRIA E CONCILIAÇÃO BANCÁRIA //////////////////////////
getRemessaContaBancaria = { exercicio, entidade, mes, codigoUnidadeGestora -> //Verificar nome
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaContaBancaria.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaContaBancaria(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaContaBancaria');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('ContasBancarias');
    dados.each{ k, v ->
      // Validações
      se(v.FonteRecursos == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi informado um recurso padrão ou não existe recurso vinculado a conta bancária nº $v.NumeroContaBancaria",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a conta bancária e informar um recurso padrão!"
        ]
      }
      se(v.ContaContabil == "" && v.ContaContabilEquiv == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi encontrado equivalência para a conta bancária nº ${v.NumeroContaBancaria}. ${v.TipoConta == 'A' ? 'Tipo de Aplicação: ' + v.TipoAplicacaoExercicio : ''}",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a equivalência contábil da conta bancária, depois ir no plano de contas, editar a conta e informar nos campos adicionais a conta TCE!"
        ]
      }
      
      se(v.ContaContabil == ""){
        listaValidacoes << [
          tipoMsg: 'E',
          msg: "[$nomeArquivo] -> Não foi encontrado relacionamento correto da conta contábil para a conta bancária nº ${v.NumeroContaBancaria} para equivalência -> ${v.ContaContabilEquiv == "" ? 'SEM EQUIVALÊNCIA' : v.ContaContabilEquiv}",
          sistema: entidade,
          link: "https://contabil.betha.cloud/",
          solucao: "Acessar a equivalência contábil da conta bancária, depois ir no plano de contas, editar a conta e informar nos campos adicionais a conta TCE!"
        ]
      }
      // Montagem
      identificador += 1;
      gerarArquivo.escreverInicioElemento('ContaBancaria')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('CodigoBanco', "$v.CodigoBanco")
      gerarArquivo.escreverElementoTexto('NomeBanco', "$v.NomeBanco")
      gerarArquivo.escreverElementoTexto('CodigoAgencia', "$v.CodigoAgencia")
      gerarArquivo.escreverElementoTexto('NumeroContaBancaria', "$v.NumeroContaBancaria")
      gerarArquivo.escreverElementoTexto('DescricaoContaBancaria', "$v.DescricaoContaBancaria")
      gerarArquivo.escreverElementoTexto('FonteRecursos', "$v.FonteRecursos")
      gerarArquivo.escreverElementoTexto('AberturaContaBancaria', "$v.AberturaContaBancaria")
      escreverElementoNulo('EncerramentoContaBancaria', v.EncerramentoContaBancaria)
    //  se (v.EncerramentoContaBancaria != "") { gerarArquivo.escreverElementoTexto('EncerramentoContaBancaria', "$v.EncerramentoContaBancaria") } senao { gerarArquivo.escrever('<EncerramentoContaBancaria xsi:nil="true" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"/>') }
      gerarArquivo.escreverElementoTexto('SaldoInicialContaBancaria', "$v.SaldoInicialContaBancaria")
      gerarArquivo.escreverElementoTexto('EntradasFinanceiras', "$v.EntradasFinanceiras")
      gerarArquivo.escreverElementoTexto('SaidasFinanceiras', "$v.SaidasFinanceiras")
      gerarArquivo.escreverElementoTexto('SaldoFinalContaBancaria', "$v.SaldoFinalContaBancaria")
      gerarArquivo.escreverElementoTexto('ContaContabil', "$v.ContaContabil")
      gerarArquivo.escreverElementoTexto('TipoContaBancaria', "$v.TipoContaBancaria")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaConciliacaoBancaria = { exercicio, entidade, mes, codigoUnidadeGestora -> //Verificar nome
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaConciliacaoBancaria.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaConciliacaoBancaria(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaConciliacaoBancaria');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('ConciliacoesBancarias');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('ConciliacaoBancaria')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Exercicio', "$v.Exercicio")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroConciliacao', "$v.NumeroConciliacao")
      gerarArquivo.escreverElementoTexto('DataConciliacao', "${v.DataConciliacao == "1800-01-01" ? "" : v.DataConciliacao}")
      gerarArquivo.escreverElementoTexto('Banco', "$v.Banco")
      gerarArquivo.escreverElementoTexto('Agencia', "$v.Agencia")
      gerarArquivo.escreverElementoTexto('ContaBancaria', "$v.ContaBancaria")
      gerarArquivo.escreverElementoTexto('TipoContaBancaria', "$v.TipoContaBancaria")
      gerarArquivo.escreverElementoTexto('Tipo', "$v.Tipo")
      //gerarArquivo.escreverElementoTexto('Descricao', "${funcoesSIGFIS.getString(v.Descricao)}")
      gerarArquivo.escreverInicioElemento('Descricao')
      gerarArquivo.escreverCData(v.Descricao)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

/// ARQUIVO 0

getRemessaConciliacaoBancaria0 = { exercicio, entidade, mes, codigoUnidadeGestora -> //Verificar nome
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaConciliacaoBancaria.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaConciliacaoBancaria0(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaConciliacaoBancaria');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('ConciliacoesBancarias');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('ConciliacaoBancaria')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Exercicio', "$v.Exercicio")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('NumeroConciliacao', "$v.NumeroConciliacao")
      gerarArquivo.escreverElementoTexto('DataConciliacao', "${v.DataConciliacao == "1800-01-01" ? "" : v.DataConciliacao}")
      gerarArquivo.escreverElementoTexto('Banco', "$v.Banco")
      gerarArquivo.escreverElementoTexto('Agencia', "$v.Agencia")
      gerarArquivo.escreverElementoTexto('ContaBancaria', "$v.ContaBancaria")
      gerarArquivo.escreverElementoTexto('TipoContaBancaria', "$v.TipoContaBancaria")
      gerarArquivo.escreverElementoTexto('Tipo', "$v.Tipo")
      //gerarArquivo.escreverElementoTexto('Descricao', "${funcoesSIGFIS.getString(v.Descricao)}")
      gerarArquivo.escreverInicioElemento('Descricao')
      gerarArquivo.escreverCData(v.Descricao)
      gerarArquivo.escreverFimElemento()
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

// FIM ARQUIVO 0
getRemessaRegularizacaoConciliacaoBancaria = { exercicio, entidade, mes, codigoUnidadeGestora -> //Verificar nome
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaRegularizacaoConciliacaoBancaria.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaRegularizacaoConciliacaoBancaria(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaRegularizacaoConciliacaoBancaria');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('RegularizacoesConciliacaoBancaria');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('RegularizacaoConciliacaoBancaria')
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Exercicio', "$v.Exercicio")
      gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
      gerarArquivo.escreverElementoTexto('AnoConciliacaoBancaria', "$v.AnoConciliacaoBancaria")
      gerarArquivo.escreverElementoTexto('NumeroConciliacaoBancaria', "$v.NumeroConciliacaoBancaria")
      gerarArquivo.escreverElementoTexto('DataRegularizacao', "${v.DataRegularizacao == "1800-01-01" ? "" : v.DataRegularizacao}")
      gerarArquivo.escreverElementoTexto('ValorRegularização', "$v.ValorRegularização")
      gerarArquivo.escreverElementoTexto('Descricao', "$v.Descricao")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

///////////////////////// BALANCETE //////////////////////////
getRemessaBalancete = { exercicio, entidade, mes, codigoUnidadeGestora -> //Verificar nome
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaBalancete.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  
  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];
  
  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaBalancete');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');
  
  se (funcoesSIGFIS.getEncerramentoPeriodo(exercicio, entidade, mes)) {
    //Chamada dos dados
    dados = dadosSIGFIS.getRemessaBalancete(exercicio, entidade, mes, codigoUnidadeGestora);
  
    se(dados!=[:]){
      gerarArquivo.escreverInicioElemento('Balancetes');
      dados.each{ k, v ->
        // Validações
        se(v.ContaContabil == ""){
          listaValidacoes << [
            tipoMsg: 'E',
            msg: "[$nomeArquivo] -> Não foi encontrado relacionamento correto da conta contábil -> $v.ContaContabilOriginal",
            sistema: entidade,
            link: "https://contabil.betha.cloud/",
            solucao: "Acessar a conta contábil, depois ir no plano de contas, editar a conta e informar nos campos adicionais a conta TCE!"
          ]
        }
        se (v.Valor != 0){
        // Montagem
       identificador += 1;
        gerarArquivo.escreverInicioElemento('Balancete')
        gerarArquivo.escreverElementoTexto('Identificador', "$identificador")
        gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
        gerarArquivo.escreverElementoTexto('Exercicio', "$v.Exercicio")
        gerarArquivo.escreverElementoTexto('Competencia', "$v.Competencia")
        gerarArquivo.escreverElementoTexto('ContaContabil', "$v.ContaContabil")
        escreverElementoNulo('CodigoPoderOrgao', v.CodigoPoderOrgao)
        escreverElementoNulo('CodigoSuperavitFinanceiro', v.CodigoSuperavitFinanceiro)
        escreverElementoNulo('DividaConsolidada', v.DividaConsolidada)
        escreverElementoNulo('FonteDestinacaoRecursos', v.FonteDestinacaoRecursos)
        escreverElementoNulo('CodigoAcompanhamentoExecucaoOrcamentaria', v.CodigoAcompanhamentoExecucaoOrcamentaria)
        escreverElementoNulo('NaturezaReceita', v.NaturezaReceita)
        escreverElementoNulo('NaturezaDespesa', v.NaturezaDespesa)
        escreverElementoNulo('Funcao', v.Funcao)
        escreverElementoNulo('SubFuncao', v.SubFuncao)
        escreverElementoNulo('AnoInscricaoRestosPagar', v.AnoInscricaoRestosPagar)
        gerarArquivo.escreverElementoTexto('Valor', (Numeros.absoluto(Numeros.decimal("$v.Valor"))).toString())
        gerarArquivo.escreverElementoTexto('Tipo', "$v.Tipo")
        gerarArquivo.escreverElementoTexto('NaturezaSaldo', "$v.NaturezaSaldo")
        escreverElementoNulo('Deducao', v.Deducao)
        escreverElementoNulo('CodigoDetalhamentoSubfuncao', v.CodigoDetalhamentoSubfuncao)
        gerarArquivo.escreverFimElemento();
        }
      }
    } senao {
      listaValidacoes << [
        tipoMsg: 'A',
        msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
        sistema: entidade,
        link: "",
        solucao: ""
      ]
    }
  } senao {
    dados = [:]
    
    listaValidacoes << [
        tipoMsg: 'E',
        msg: "[$nomeArquivo] -> O período referente ao mês: $mes ainda não foi encerrado!",
        sistema: entidade,
        link: "https://contabil.betha.cloud/",
        solucao: "Encerrar o período do mês $mes"
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

  ///////////////////////// ARQUIVOS DO ORÇAMENTO - Complementar //////////////////////////
getRemessaOrgaoComp = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaOrgao.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaOrgaoComp(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaOrgao');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('Orgaos');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('Orgao');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora");
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano");
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao");
      gerarArquivo.escreverElementoTexto('DescricaoOrgao', "$v.DescricaoOrgao");
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaUnidadeOrcamentariaComp = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaUnidadeOrcamentaria.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaUnidadeOrcamentariaComp(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaUnidadeOrcamentaria');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('UnidadesOrcamentarias');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('UnidadeOrcamentaria');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora");
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano");
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria");
      gerarArquivo.escreverElementoTexto('DescricaoUnidadeOrcamentaria', "$v.DescricaoUnidadeOrcamentaria");
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaAcaoOrcamentariaComp = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaAcoesOrcamentarias.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaAcaoOrcamentariaComp(exercicio, entidade,mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaAcaoOrcamentaria');
  gerarArquivo.escreverNamespace('http://www.w3.org/2001/XMLSchema-instance', 'xsi');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('AcoesOrcamentarias');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('AcaoOrcamentaria');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora");
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano");
      gerarArquivo.escreverElementoTexto('TipoAcao', "$v.TipodeAcao");
      gerarArquivo.escreverElementoTexto('CodigoAcao', "$v.CodigoAcao");
      gerarArquivo.escreverElementoTexto('Descricao', "$v.Descricao");
      gerarArquivo.escreverElementoTexto('Produto', "$v.Produto");
      gerarArquivo.escreverElementoTexto('Programa', "$v.Programa");
      gerarArquivo.escreverElementoTexto('Funcao', "$v.Funcao");
      gerarArquivo.escreverElementoTexto('SubFuncao', "$v.SubFuncao");
      gerarArquivo.escreverElementoTexto('UnidadeMedida', "$v.UnidadeMedida");
      gerarArquivo.escreverElementoTexto('Meta', "$v.Meta");
      escreverElementoNulo('PlanoOrcamentario', "");
      escreverElementoNulo('Beneficiarios', "");
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaProgramaComp = { exercicio, entidade, mes, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPrograma.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaProgramaComp(exercicio, entidade, mes, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPrograma');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('Programas');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('Programa');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora");
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano");
      gerarArquivo.escreverElementoTexto('CodigoPrograma', "$v.CodigoPrograma");
      gerarArquivo.escreverElementoTexto('Descricao', "$v.Descricao");
      gerarArquivo.escreverElementoTexto('Objetivo', "$v.Objetivo");
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaDotacaoComp = { exercicio, entidade, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaDotacao.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaDotacaoComp(exercicio, entidade, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaDotacao');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('Dotacoes');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('Dotacao');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano")
      gerarArquivo.escreverElementoTexto('CodigoOrgao', "$v.CodigoOrgao")
      gerarArquivo.escreverElementoTexto('CodigoUnidadeOrcamentaria', "$v.CodigoUnidadeOrcamentaria")
      gerarArquivo.escreverElementoTexto('CodigoPrograma', "$v.CodigoPrograma")
      gerarArquivo.escreverElementoTexto('TipoAcao', "$v.TipoAcao")
      gerarArquivo.escreverElementoTexto('CodigoAcao', "$v.CodigoAcao")
      gerarArquivo.escreverElementoTexto('CodigoFuncao', "$v.CodigoFuncao")
      gerarArquivo.escreverElementoTexto('CodigoSubFuncao', "$v.CodigoSubFuncao")
      gerarArquivo.escreverElementoTexto('NaturezaDespesa', "$v.NaturezaDespesa")
      gerarArquivo.escreverElementoTexto('CodigoFonteRecurso', "$v.CodigoFonteRecurso")
      gerarArquivo.escreverElementoTexto('ValorDotacao', "$v.ValorDotacao")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaPrevisaoDeReceitaComp = { exercicio, entidade, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPrevisaoDeReceita.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaPrevisaoDeReceitaComp(exercicio, entidade, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPrevisaoDeReceita');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('PrevisaoDeReceitas');
    dados.each{ k, v ->
      identificador += 1;
      gerarArquivo.escreverInicioElemento('PrevisaoDeReceita');
      gerarArquivo.escreverElementoTexto('Identificador', "$identificador");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora")
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano")
      gerarArquivo.escreverElementoTexto('CodigoItemReceita', "$v.CodigoItemReceita")
      gerarArquivo.escreverElementoTexto('FonteRecursos', "$v.FonteRecursos")
      gerarArquivo.escreverElementoTexto('ValorPrevisaoReceita', "$v.ValorPrevisaoReceita")
      gerarArquivo.escreverElementoTexto('Deducao', "$v.Deducao")
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

  ///////////////////////// ARQUIVOS DO PPA //////////////////////////

getRemessaPPAPrograma = { exercicio, entidade, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPPAPrograma.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaPPAPrograma(exercicio, entidade, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPPAPrograma');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('PPAProgramas');
    dados.each{ k, v ->
      gerarArquivo.escreverInicioElemento('PPAPrograma');
      gerarArquivo.escreverElementoTexto('Identificador', "$v.Identificador");
      gerarArquivo.escreverElementoTexto('Codigo', "$v.Codigo");
      gerarArquivo.escreverElementoTexto('Descricao', "$v.Descricao");
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora");
      gerarArquivo.escreverElementoTexto('Objetivo', "$v.Objetivo");
      gerarArquivo.escreverElementoTexto('Valor', "$v.Valor");
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

getRemessaPPAProgramaIndicador = { exercicio, entidade, codigoUnidadeGestora ->
  imprimir "-------------------------------------------";
  nomeArquivo = 'RemessaPPAProgramaIndicador.xml'
  imprimir "Inicio da geração do arquivo '$nomeArquivo'";
  //Chamada dos dados
  dados = dadosSIGFIS.getRemessaPPAProgramaIndicador(exercicio, entidade, codigoUnidadeGestora);

  //Mapas e Variáveis
  identificador = 0;
  listaValidacoes = [];

  //Inicio da Geração do Arquivo e da Validação
  gerarArquivo = Arquivo.novo(nomeArquivo, 'xml', [indentar:'S']);
  gerarArquivo.escreverInicioElemento('RemessaPPAProgramaIndicador');

  se(dados!=[:]){
    gerarArquivo.escreverInicioElemento('Indicadores');
    dados.each{ k, v ->      
      gerarArquivo.escreverInicioElemento('PPAProgramaIndicador');
      gerarArquivo.escreverElementoTexto('Identificador', "$v.Identificador");
      gerarArquivo.escreverElementoTexto('Nome', "$v.Nome");
      gerarArquivo.escreverElementoTexto('CodigoIndicador', "$v.CodigoIndicador");
      gerarArquivo.escreverElementoTexto('ValorModificado', "$v.ValorModificado");
      gerarArquivo.escreverElementoTexto('ValorFinal', "$v.ValorFinal");
      gerarArquivo.escreverElementoTexto('CodigoPPAPrograma', "$v.CodigoPPAPrograma");
      gerarArquivo.escreverElementoTexto('Ano', "$v.Ano");
      gerarArquivo.escreverElementoTexto('CodigoUnidadeGestora', "$v.CodigoUnidadeGestora");
      gerarArquivo.escreverFimElemento();
    }
  } senao {
    listaValidacoes << [
      tipoMsg: 'A',
      msg: "[$nomeArquivo] -> Não foram encontrados dados para o arquivo",
      sistema: entidade,
      link: "",
      solucao: ""
    ]
  }
  gerarArquivo.escreverFimElementos();

  se(!listaValidacoes.find{it.tipoMsg == 'E'} && dados != [:]){
    Resultado.arquivo(gerarArquivo);
    imprimir "Arquivo '$nomeArquivo' gerado com sucesso!";
  }senao{
    imprimir "Foram encontrados erros no arquivo '$nomeArquivo' e ele não foi gerado!";
  }
  retornar listaValidacoes;
}

Scripts.exportar(
  ///////////////////////// ARQUIVOS DO ORÇAMENTO //////////////////////////
  getRemessaOrgao: getRemessaOrgao,
  getRemessaUnidadeOrcamentaria: getRemessaUnidadeOrcamentaria,
  getRemessaPrograma: getRemessaPrograma,
  getRemessaAcaoOrcamentaria: getRemessaAcaoOrcamentaria,
  getRemessaDotacao: getRemessaDotacao,
  getRemessaPrevisaoDeReceita: getRemessaPrevisaoDeReceita,
    ///////////////////////// ARQUIVOS DO ORÇAMENTO - COMPLEMENTAR //////////////////////////
  getRemessaAcaoOrcamentariaComp: getRemessaAcaoOrcamentariaComp,
  getRemessaProgramaComp: getRemessaProgramaComp,
  getRemessaUnidadeOrcamentariaComp: getRemessaUnidadeOrcamentariaComp,
  getRemessaOrgaoComp: getRemessaOrgaoComp,
  getRemessaDotacaoComp:getRemessaDotacaoComp,
  getRemessaPrevisaoDeReceitaComp: getRemessaPrevisaoDeReceitaComp,
  ///////////////////////// ARQUIVOS DAS RECEITAS //////////////////////////
  getRemessaAlteracaoOrcamentariaReceita: getRemessaAlteracaoOrcamentariaReceita,
  getRemessaReceitaArrecadada: getRemessaReceitaArrecadada,
  ///////////////////////// ARQUIVOS DAS DESPESAS //////////////////////////
  getRemessaAlteracaoOrcamentariaDespesa: getRemessaAlteracaoOrcamentariaDespesa,
  ///////////////////////// ARQUIVOS DE EMPENHO //////////////////////////
  getRemessaEmpenho: getRemessaEmpenho,
  getRemessaEmpenhoAtoJuridico: getRemessaEmpenhoAtoJuridico,
  getRemessaEmpenhoInstrumentoPrevio: getRemessaEmpenhoInstrumentoPrevio,
  getRemessaAnulacaoDeEmpenho: getRemessaAnulacaoDeEmpenho,
  ///////////////////////// ARQUIVOS DE LIQUIDAÇÃO //////////////////////////
  getRemessaLiquidacaoDeEmpenho: getRemessaLiquidacaoDeEmpenho,
  getRemessaLiquidacaoEmpenhoFolhaPagamento: getRemessaLiquidacaoEmpenhoFolhaPagamento,
  getRemessaLiquidacaoEmpenhoAdiantamento: getRemessaLiquidacaoEmpenhoAdiantamento,
  getRemessaLiquidacaoEmpenhoDiaria: getRemessaLiquidacaoEmpenhoDiaria,
  getRemessaLiquidacaoEmpenhoNotaFiscal: getRemessaLiquidacaoEmpenhoNotaFiscal,
  getRemessaLiquidacaoEmpenhoDocumentoDiverso: getRemessaLiquidacaoEmpenhoDocumentoDiverso,
  getRemessaAnulacaoDeLiquidacaoDeEmpenho: getRemessaAnulacaoDeLiquidacaoDeEmpenho,
  ///////////////////////// ARQUIVOS DE PAGAMENTO //////////////////////////
  getRemessaPagamentoDeEmpenho: getRemessaPagamentoDeEmpenho,
  getRemessaAnulacaoPagamentoDeEmpenho: getRemessaAnulacaoPagamentoDeEmpenho,
  getRemessaPagamentoDeEmpenhoConsignacaoRetencao: getRemessaPagamentoDeEmpenhoConsignacaoRetencao,
  getRemessaAnulacaoPagamentoDeEmpenhoConsignacaoRetencao: getRemessaAnulacaoPagamentoDeEmpenhoConsignacaoRetencao,
  ///////////////////////// ARQUIVOS DE RESTOS A PAGAR (INSCRIÇÃO, LIQUIDAÇÃO E PAGAMENTO) //////////////////////////
  getRemessaInscricaoRestosPagar: getRemessaInscricaoRestosPagar,
  getRemessaRestosPagarCancelamento: getRemessaRestosPagarCancelamento,
  getRemessaLiquidacaoRestosPagar: getRemessaLiquidacaoRestosPagar,
  getRemessaLiquidacaoRestosPagarFolhaPagamento: getRemessaLiquidacaoRestosPagarFolhaPagamento,
  getRemessaLiquidacaoRestosPagarAdiantamento: getRemessaLiquidacaoRestosPagarAdiantamento,
  getRemessaLiquidacaoRestosPagarDiaria: getRemessaLiquidacaoRestosPagarDiaria,
  getRemessaLiquidacaoRestosPagarNotaFiscal: getRemessaLiquidacaoRestosPagarNotaFiscal,
  getRemessaLiquidacaoRestosPagarDocumentoDiverso: getRemessaLiquidacaoRestosPagarDocumentoDiverso,
  getRemessaLiquidacaoRestosPagarAnulacao: getRemessaLiquidacaoRestosPagarAnulacao,
  getRemessaPagamentoRestosPagar: getRemessaPagamentoRestosPagar,
  getRemessaPagamentoRestosPagarAnulacao: getRemessaPagamentoRestosPagarAnulacao,
  getRemessaPagamentoRestosPagarConsignacaoRetencao: getRemessaPagamentoRestosPagarConsignacaoRetencao,
  getRemessaAnulacaoPagamentoRestosPagarConsignacaoRetencao: getRemessaAnulacaoPagamentoRestosPagarConsignacaoRetencao,
  ///////////////////////// CONTA BANCÁRIA E CONCILIAÇÃO BANCÁRIA //////////////////////////
  getRemessaContaBancaria: getRemessaContaBancaria,
  getRemessaConciliacaoBancaria: getRemessaConciliacaoBancaria,
  getRemessaConciliacaoBancaria0: getRemessaConciliacaoBancaria0,
  getRemessaRegularizacaoConciliacaoBancaria: getRemessaRegularizacaoConciliacaoBancaria,
  ///////////////////////// BALANCETE //////////////////////////
  getRemessaBalancete: getRemessaBalancete,
    ///////////////////////// ARQUIVOS DO PPA //////////////////////////
  getRemessaPPAPrograma: getRemessaPPAPrograma,
  getRemessaPPAProgramaIndicador: getRemessaPPAProgramaIndicador
)