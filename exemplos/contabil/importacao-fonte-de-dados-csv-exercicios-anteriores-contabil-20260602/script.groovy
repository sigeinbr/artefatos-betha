entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;
tipo_fonte = parametros.tipo_fonte.selecionado.valor;
arquivo_csv = parametros.arquivo_csv.valor;
comandos = parametros.comandos.selecionados.valor;
authorization = parametros.authorization.valor;
se(!authorization.minusculo().expressao(~/bearer/).encontrouPadrao()){
  authorization = "Bearer $authorization"
}

imprimir "Parametros: Entidade: $entidade, Exercicio: $exercicio, Fonte: $tipo_fonte, CSV: $arquivo_csv, auth: $authorization"
campos = ""
switch(tipo_fonte){
  case 'fonteLrfRgfAnexoPessoalAnteriores': campos = "entidade,exercicio,mes,linha,chave,valor"; break;
  case 'fonteLrfRreoAnexoRclAnterioresAtualizada': campos = "entidade,exercicio,mes,linha,chave,valor"; break;
  case 'fonteRCLTotal': campos = "exercicio,mes,linha,chave,valor"; break;
  case 'fonteAnexoDividaConsolidadaLiquida':campos = "entidade,exercicio,mes,linha,chave,valor"; break;
  case 'fonteAnexoDemonstrativoReceitasDespesasPrevidenciariasRPPS':campos = "entidade,exercicio,mes,linha,chave,valor"; break;
  case 'fonteLrfRreoAnexoResultadoPrimarioNominal':campos = "entidade,exercicio,linha,chave,valor"; break;
  case 'fonteDadosBalancoPatrimonialAnoAnterior':campos = "entidade,exercicio,mes,linha,chave,intraOfss,valor"; break; 
  case 'fonteAnexoDemonstracaoVariacoesPatrimoniaisDVP':campos = "entidade,exercicio,mes,linha,mascaraReduzido,intraOFSS,valor"; break; 
  case 'fonteDadosBalancoFinanceiroAnoAnterior':campos = "entidade,exercicio,mes,linha,chave,tipoRecurso,quadro,valor"; break; 
  case 'fonteAdicionalAnexoFluxoDeCaixa':campos = "entidade,exercicio,mes,linha,chave,valor"; break;
  //adicionado por Daniel em 02-06-2026, fontes do planejamento
  case 'fonteLdoLrfEvolucaoPatrimonioLiquido':campos = "entidade,exercicio,linha,chave,valor"; break;
  case 'fonteLdoLrfMetodologiaResultadoPrimario':campos = "entidade,exercicio,linha,chave,valor"; break;
  
}
convertido = true
se("CONVERSAO" in comandos){
  //PARA CONVERTER O ARQUIVO TROCANDO O PONTO PELA VIRGULA PARA ENVIAR AO CLOUD
  arquivoConvertido = Arquivo.novo("convertido.csv", 'csv', [delimitador: ",", encoding: 'UTF-8']);
  arquivo = Arquivo.ler(arquivo_csv, 'txt');
  contLinhas = 0;
  percorrer(enquanto: {arquivo.contemProximaLinha()}){
    linha = arquivo.lerLinha();
    se(contLinhas ==0){
      se(linha == campos){
        imprimir "Arquivo já no padrão, não sera convertido"
        convertido = true
        arquivoConvertido.escrever(linha);
        arquivoConvertido.novaLinha();
      }senao{
        //CABECALHO
        imprimir "Arquivo será convertido."
        convertido = false
        arquivoConvertido.escrever(campos);
        arquivoConvertido.novaLinha();
      }
    }senao{
      se(convertido){
        arquivoConvertido.escrever(linha);
      }senao{
        linha = linha.substituir(".","").substituir(",",".");
        linha = linha.expressao(~/[;]/).substituirPor(",")
        .expressao(~/[à|á|ã]/).substituirPor("a")
        .expressao(~/[Á|Ã|À]/).substituirPor("A")
        .expressao(~/[é|ê]/).substituirPor("e")
        .expressao(~/[Ê|É]/).substituirPor("E")
        .expressao(~/[í]/).substituirPor("i")
        .expressao(~/[Í]/).substituirPor("I")
        .expressao(~/[õ|ó|ô]/).substituirPor("o")
        .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
        .expressao(~/[ü|ú]/).substituirPor("u")
        .expressao(~/[Ú|Ü]/).substituirPor("U")
        .expressao(~/[ç]/).substituirPor("c")
        .expressao(~/[Ç]/).substituirPor("C")
        .expressao(~/  /).substituirPor(" ")
        .expressao(~/[~\|~\/~\|*|!|@|#|$|%|¨|&|*|^|´|~|:|)|(|%|]/).substituirPor("")
        arquivoConvertido.escrever(linha/*.subTexto(0, linha.tamanho()-1)*/);
      }
      se(arquivo.contemProximaLinha()){
        arquivoConvertido.novaLinha()
      }
    }
    
    contLinhas++;
  }
  se(contLinhas > 1){
    Resultado.arquivo(arquivoConvertido);
  }
}

se(convertido == true){
  arquivoConvertido = arquivo_csv
}

se("IMPORTACAO" in comandos){
  url= "https://ctb-fontes-dados.betha.cloud/contabilidade/fontes-adicionais/configuracoes/$tipo_fonte/dados"
  imprimir "url: $url";
  servico = Http.servico(url).
    cabecalho('Authorization', authorization).
    cabecalho('Content-Type', 'multipart/form-data');
  result = servico.criarFormularioMultipart().
    parametro("parametros","{\"exercicio\": $exercicio }", Http.JSON).
    parametro("dados", arquivoConvertido, Http.ARQUIVO).
    POST();
  
  se(!result.sucesso()){
    imprimir result.imprimir();
    suspender "Problema ao enviar o arquivo"
  }
}

se("VALIDACAO" in comandos){
  arquivoValidacao = Arquivo.novo("validacao-$tipo_fonte" + ".txt", 'txt', [delimitador: ","]);
  //fazer a verificação dos dados migrados e exportar para um arquivo de texto.
  fonteDadosCSV = Dados.contabilidade.v1."$tipo_fonte";
  def fonte = fonteDadosCSV.busca(campos: campos, parametros:["entidadeId":entidade,"exercicio":exercicio]);
  arquivoValidacao.escrever(campos)
  contLinhas = 1;
  percorrer(fonte){ f ->
    arquivoValidacao.novaLinha();
    listaCampos = campos.dividir(',')
    conteudo = []
    percorrer(listaCampos){ l->
      conteudo << f."$l"
    }
    arquivoValidacao.escrever(conteudo.join(','));
    contLinhas++;
  }
  
  se(contLinhas > 1){
    Resultado.arquivo(arquivoValidacao);
  } senao{
    imprimir "Arquivo sem dados para gerar";
  }
}
