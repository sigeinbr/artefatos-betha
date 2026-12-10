/*****************************************************************************************************
* Script para realizar a baixa do simples nacional(DAF)                                              *
*                                                                                                    *
*                                                                                                    *
*  PARAMETROS PADRÕES (Simples Nacional)                                                             *
* (Nome)                 (Descrição)           (Tipo de dado)      (Valor Padrão)      (Obrigatório) *
* baixaAutomaticaId      BaixaAutomaticaId     Caracter                                Sim           *
* arquivo                Arquivo               Arquivo                                 Sim           *
******************************************************************************************************/
FonteTributos = Dados.tributos.v2;
retornaReceita = importar 'busca_receitas_simples' ;
retornaReceita.existeTabela();
abrevCreditoReceita =  retornaReceita.abreviaturaReceita('simples');

CREDITO_RECDIVERS_ABREV = abrevCreditoReceita.creditoReceitasDiversas; // Abreviatura do crédito tributário para lançamentos de receitas diversas
RECEITA_RECDIVERS_ABREV = abrevCreditoReceita.receitaReceitasDiversas; // Abreviatura da receita para lançamentos de receitas diversas

CREDITO_ECONOMICO_ABREV = abrevCreditoReceita.creditoEconomico; // Abreviatura do crédito tributário para lançamentos de econômicos
RECEITA_ECONOMICO_ABREV = abrevCreditoReceita.receitaEconomico; // Abreviatura da receita para lançamentos de econômicos

FONTE_ARRECADACAO = Dados.arrecadacao.v1;
FONTE_TRIBUTOS = Dados.tributos.v2;

objectId = parametros.baixaAutomaticaId.valor;

// --- NOVO BLOCO: abre o arquivo tentando múltiplos encodings ---
abrirArquivoComEncoding = { caminho ->
  arquivoLocal = nulo

  tentar {
    // 1) Tenta UTF-8
    imprimir 'Tentando ler o arquivo como UTF-8...'
    arquivoLocal = Arquivo.ler(caminho, 'txt', [ encoding: 'UTF-8' ])
    arquivoLocal.contemProximaLinha()
  } tratar {
    tentar {
      // 2) Se falhar, tenta ISO-8859-1
      imprimir 'Falhou UTF-8. Tentando ISO-8859-1...'
      arquivoLocal = Arquivo.ler(caminho, 'txt', [ encoding: 'ISO-8859-1' ])
      arquivoLocal.contemProximaLinha()
    } tratar {
      tentar {
        // 3) Se falhar, tenta Cp1252
        imprimir 'Falhou ISO-8859-1. Tentando Cp1252...'
        arquivoLocal = Arquivo.ler(caminho, 'txt', [ encoding: 'Cp1252' ])
        arquivoLocal.contemProximaLinha()
      } tratar {
        // 4) Se nada deu certo, interrompe o script
        suspender "Não foi possível ler o arquivo com os encodings UTF-8, ISO-8859-1 ou Cp1252."
      }
    }
  }

  retornar arquivoLocal
}

// Usa a função para obter o arquivo já aberto
arquivo = abrirArquivoComEncoding(parametros.arquivo.valor)

validarDocumento = {cpfCnpj ->
	dadosContribuintes = FonteTributos.contribuintes.validarCpfCnpj(parametros:["cpfcnpj": cpfCnpj], primeiro:true)
  imprimir dadosContribuintes;
	retornar dadosContribuintes["isValid"];
}

nroLinha = 0;

// Começo da leitura do arquivo
percorrer (enquanto: { arquivo.contemProximaLinha() }) {
  nroLinha = nroLinha + 1;
  linha = arquivo.lerLinha();
  imprimir 'Linha ' + nroLinha + ' ___________________________________________________________________';
  imprimir linha;
  // Até aqui existe uma padronização em relação a leitura de arquivos

  // Verificação do arquivo do simples nacional
  se (linha.subTexto(0,1) == '1' || linha.subTexto(1,1) == '1') {
    ajusteCodificacao = linha.subTexto(1,1) == '1' ? 1 : 0;

    dataCred = linha.subTexto(78 + ajusteCodificacao, 8);
    dataArquivo = linha.subTexto(29 + ajusteCodificacao, 8);
    nroArquivo = linha.subTexto(38 + ajusteCodificacao, 6);

    dataArquivo = dataArquivo.subTexto(0,4) + '-' + dataArquivo.subTexto(4,2) + '-' + dataArquivo.subTexto(6,2);
    dataCred = dataCred.subTexto(0,4) + '-' + dataCred.subTexto(4,2) + '-' + dataCred.subTexto(6,2);

    imprimir 'Número do arquivo: ' + nroArquivo;
    imprimir 'Data do arquivo: ' + dataArquivo;
    imprimir 'Data de crédito: ' + dataCred;
  }

  se (linha.subTexto(0,1) == '2')  {
    imprimir '';
    imprimir '+----------------------------------------------------------------------+';
    imprimir '|                   Dados do pagamento - Linha ' + ('' + nroLinha).padRight(5) + '                   |';
    imprimir '+----------------------------------------------------------------------+';
    TIPO = 'JURIDICA';
    cpfCnpj = linha.subTexto(54,14);
    se (cpfCnpj == "00000000000000") {
      if (linha.subTexto(74,3) != "000") {
    	cpfCnpj = linha.subTexto(74,14);
      } else {
    	cpfCnpj = linha.subTexto(77,11);
    	TIPO = 'FISICA';
		if (!validarDocumento(cpfCnpj)) {
			cpfCnpj = linha.subTexto(74,14);
            TIPO = 'JURIDICA';
			if (!validarDocumento(cpfCnpj)) {
				suspender "Não foi possível identificar o documento ${cpfCnpj}";
			}
		}
      }
    }
    valorPagoTributo = Numeros.numero(linha.subTexto(106,17)) / 100;
    valorPagoMulta = Numeros.numero(linha.subTexto(123,17)) / 100;
    valorPagoJuros = Numeros.numero(linha.subTexto(140,17)) / 100;
    valorPago = valorPagoTributo + valorPagoJuros + valorPagoMulta;
    dataVencimentoArq = linha.subTexto(17,8);
    dataPagamentoArq = linha.subTexto(9,8);
    codDas = linha.subTexto(25,12);
    codDaf = linha.subTexto(461,17);
    anoMesCompetencia = linha.subTexto(100,6);
    anoCompetencia = Numeros.numero(anoMesCompetencia.subTexto(0,4));
    mesCompetencia = Numeros.numero(anoMesCompetencia.subTexto(4, 2)).intValue();
    dataVencimento = dataVencimentoArq.subTexto(0,4) + '-' + dataVencimentoArq.subTexto(4,2) + '-' + dataVencimentoArq.subTexto(6,2);
    dataPagamento = dataPagamentoArq.subTexto(0,4) + '-' + dataPagamentoArq.subTexto(4,2) + '-' + dataPagamentoArq.subTexto(6,2);
    dataCadastroContribuinte = dataPagamento;

    imprimir 'CPF/CNPJ do contribuinte: ' + cpfCnpj;
    imprimir 'Data de vencimento da parcela: ' + dataVencimento;
    imprimir 'Data de pagamento da parcela: ' + dataPagamento;
    imprimir 'Valor pago de tributo: ' + valorPagoTributo;
    imprimir 'Valor pago de juros: ' + valorPagoJuros;
    imprimir 'Valor pago de multa: ' + valorPagoMulta;

    // Dados da declaração
    valorDeclarado = Numeros.numero(linha.subTexto(204,17)) / 100 ;

    /*************************************************************************************************
* Inicia busca da competência                                                                    *
* Neste trecho é montada a compentencia com base nas informações coletadas do arquivo            *
*************************************************************************************************/

    // Verifica a dia final de cada competencia e calcula o ano bisexto para verificar o ultimo dia de fevereiro
    diaInicioVcto = 1;
    diaFimVcto = 28;
    mesVcto = mesCompetencia == 12 ? 1 : (mesCompetencia + 1);
      anoVcto = mesVcto == 1 ? (anoCompetencia + 1) : anoCompetencia;
    se (mesVcto == 2 && anoVcto % 4 == 0 && anoVcto % 8 == 0) {
      diaFimVcto = 29;
    }
    se (mesVcto in [1, 3, 5, 7, 8, 10, 12]) {
      diaFimVcto = 31;
    }
    se (mesVcto in [4, 6, 9, 11]) {
      diaFimVcto = 30;
    }
    //Adiciona o numero 0 nos meses e dias menores que 10
    se (Caracteres.tamanho(mesVcto + '') == 1) {
      mesVcto = '0' + mesVcto ;
    }
    se (Caracteres.tamanho(diaInicioVcto + '') == 1) {
      diaInicioVcto = '0' + diaInicioVcto;
    }
    se (Caracteres.tamanho(diaFimVcto + '') == 1) {
      diaFimVcto= '0' + diaFimVcto;
    }
    //Monta data inicial e final da competencia
    dataInicialVcto = anoVcto  + '-' + mesVcto + '-' + diaInicioVcto;
    dataFinalVcto  = anoVcto  + '-' + mesVcto  + '-' + diaFimVcto;


    //Busca  competencias cadastradas no sistema conforme a data inicial e final montada
    competencia = FONTE_TRIBUTOS.competencias.busca(criterio: "anoMes = '$anoMesCompetencia'", primeiro: true);
    se (!competencia) {
      suspender "Competência não encontrada: [$anoMesCompetencia]";
    }
    imprimir "Competência: $competencia";
    competenciaDataInicial = competencia.dataInicial.formatar('dd/MM/yyyy');
    competenciaDataFinal = competencia.dataFinal.formatar('dd/MM/yyyy');

    /*************************************************************************************************
*  Busca contribuintes cadastrados no sistema                                                    *
*************************************************************************************************/
    contribuinte = FONTE_TRIBUTOS.contribuintes.busca(criterio: "cpfCnpj = '$cpfCnpj' and situacao = 'ATIVADO'", primeiro: true);
    // Retorna o código do contribuinte e o nome  do mesmo
    // idContribuinte = item.id;
    // contribuinte = [ id: item.id, nome: item.nome ];
    // Caso não econtre o contribuinte já atribui informações necessárias para inserção no cadastro de contribuintes
    se (!contribuinte) {
      contribuinte = [
        nome: 'Contribuinte do Simples - ' + cpfCnpj,
        tipoPessoa: TIPO,
        cpfCnpj: cpfCnpj,
        situacao: 'ATIVADO',
        dataCadastro: dataCadastroContribuinte
      ];
    }
    imprimir 'Contribuinte: ' + contribuinte;

    /*************************************************************************************************
*  Busca econômicos cadastrados no sistema                                                       *
*************************************************************************************************/
    economico = nulo;
    se (contribuinte?.id) {
      economico = FONTE_TRIBUTOS.economicos.busca(criterio: "contribuinte.id = ${contribuinte?.id} and principal = 'SIM'", primeiro: true);
    }
    imprimir 'Econômico: ' + (economico ?: '(não existente)');
    // Quando o economico não é encontrado cria-se uma receita diversa vinculada ao contribuinte do simples contido no arquivo;

    //Busca o código dado indexador para conversão de valor
    indexador = FONTE_ARRECADACAO.indexadores.busca(criterio: "tipo = 'MOEDA_DO_PAIS'", primeiro: true);
    imprimir 'Indexador: ' + (indexador ?: '(não existente)');

    se (!economico) {

      imprimir "*********************************************************";
      imprimir "*       Baixa sem econômico, com receita diversa!       *";
      imprimir "*********************************************************";

      //Busca o código do crédito tributário para a receita diversa
      filtro = "abreviatura = '$CREDITO_RECDIVERS_ABREV' and desativado = 'NAO' and tipoCadastro = 'RECEITAS_DIVERSAS'"
      creditosRd = FONTE_TRIBUTOS.creditosTributarios.busca(criterio: filtro);
      countCreditosRd = 0;
      creditoTributarioRd = nulo;
      percorrer (creditosRd) {
        creditoTributarioRd = it;
        countCreditosRd = countCreditosRd + 1;
      }
      se (countCreditosRd == 0) {
        suspender "O crédito tributário de receita diversa '$CREDITO_RECDIVERS_ABREV' não está cadastrado!";
      }
      se (countCreditosRd > 1) {
        suspender "Há mais de um crédito tributário registrado com a mesma abreviatura e tipo de vínculo.";
      }
      imprimir 'Crédito tributário da receita diversa: ' + creditoTributarioRd;

      //Busca o código da receita vinculada ao crédito tributário da receita diversa
      creditoReceitaRd = FONTE_TRIBUTOS.creditosTributarios.receitas.busca(
        criterio: "receita.abreviatura = '$RECEITA_RECDIVERS_ABREV' and creditoTributario.id = ${creditoTributarioRd.id}",
        primeiro: true
      );
      imprimir 'Receita do crédito da receita diversa: ' + creditoReceitaRd;
      se (!creditoReceitaRd) {
        suspender "A receita '$RECEITA_RECDIVERS_ABREV' do crédito tributário de receita diversa '$CREDITO_RECDIVERS_ABREV' não está cadastrado!";
      }

      baixaPagto = [
        dataArquivo: dataArquivo,
        dataCredito: dataCred,
        dataPagamento: dataPagamento,
        valorPago: valorPago,
        nroArquivo: nroArquivo,
        nroLinha: nroLinha,
        guia: [
          ano: anoCompetencia,
          competencia: competencia ? [ id: competencia.id ] : nulo,
          creditoTributario: [ id: creditoTributarioRd.id ],
          daf: codDaf,
          das: codDas,
          dataVcto: dataVencimento,
          dataCredito: dataPagamento,
          indexador: indexador ? [ id: indexador.id ] : nulo,
          contribuinte: contribuinte.id ? [ id: contribuinte.id ] : contribuinte,
          receitas: [
            [
              creditoTributarioRec: creditoReceitaRd ? [ id: creditoReceitaRd.id ] : nulo,
              valorLancado: valorPagoTributo,
              valorJuro: valorPagoJuros,
              valorMulta: valorPagoMulta
            ]
          ],
          situacao: 'PAGA',
          nroParcela: mesCompetencia,
          receitaDiversa: [
            comentarioServico: 'Contribuinte optante do SN sem economico no municipio',
            dataReceitaDiversa: dataVencimento,
            descricaoServico: "Baixa do Simples para competencia: " + competenciaDataInicial + " - " + competenciaDataFinal,
            nroProcesso: ''
          ],
          receitaDiversaLancto: [
            intervaloVenctos: 'MESES',
            observacao: 'Parcela para baixa do Simples Nacional',
            qtdDiasMeses: 1,
            qtdParcelas: 1
          ]
        ],
        tipoPagamento: 'NORMAL'
      ];

    } senao {

      imprimir "*********************************************************";
      imprimir "*                Baixa com econômico!                   *";
      imprimir "*********************************************************";

      //Busca o código do crédito tributário para econômico
      filtro = "abreviatura = '$CREDITO_ECONOMICO_ABREV' and desativado = 'NAO' and tipoCadastro = 'ECONOMICOS'"
      creditosEcon = FONTE_TRIBUTOS.creditosTributarios.busca(criterio: filtro);
      creditoTributario = nulo;
	    countCreditosEcon = 0;
      percorrer (creditosEcon) {
        creditoTributario = it;
        countCreditosEcon = countCreditosEcon + 1;
      }
      se (countCreditosEcon == 0) {
        suspender "O crédito tributário de econômico '$CREDITO_ECONOMICO_ABREV' não está cadastrado!";
      }
      se (countCreditosEcon > 1) {
        suspender "Há mais de um crédito tributário registrado com a mesma abreviatura e tipo de vínculo.";
      }
      imprimir 'Crédito tributário do econômico: ' + creditoTributario;

      //Busca o código da receita vinculada ao do crédito tributário do economico
      creditoReceita = FONTE_TRIBUTOS.creditosTributarios.receitas.busca(
        criterio: "receita.abreviatura = '$RECEITA_ECONOMICO_ABREV' and creditoTributario.id = ${creditoTributario.id}",
        primeiro: true
      );
      imprimir 'Receita do crédito do econômico: ' + creditoReceita;
      se (!creditoReceita) {
        suspender "A receita '$RECEITA_ECONOMICO_ABREV' do crédito tributário de econômico '$CREDITO_ECONOMICO_ABREV' não está cadastrado!";
      }

      criterioDebito = [
        "contribuinte.id = ${contribuinte.id}",
        "idEconomico = ${economico.id}",
        "idCredito = ${creditoTributario.id}",
        "(dtVencimento >= '${dataInicialVcto}' and dtVencimento <= '${dataFinalVcto}')",
        "complementar != 'SIM'",
        "situacao in ('ABERTO', 'ENGLOBADA', 'PARCELADA', 'ABAIXO_LIMITE')",
        "sistemaOrigem = 'TRIBUTOS'"
      ].join(' and ');

      imprimir 'Critério de busca do débito: ' + criterioDebito;

      debito = FONTE_TRIBUTOS.debitos.busca(
        criterio: criterioDebito,
        primeiro: true
      );

      imprimir 'Débito encontrado para baixar:';
      imprimir debito;

      nroBaixa = [:];
      se (debito?.id) {
        nroBaixa = FONTE_TRIBUTOS.numerosBaixa.busca(
          criterio: "debito.id = ${debito.id}",
          primeiro: true
        );
      }

      baixaPagto = [
        dataArquivo: dataArquivo,
        dataCredito: dataCred,
        dataPagamento: dataPagamento,
        valorPago: valorPago,
        nroArquivo: nroArquivo,
        nroLinha: nroLinha,
        nroBaixa: nroBaixa?.id,
        guia: [
          nroBaixa: nroBaixa?.id,
          guiaId: debito?.id,
          ano: anoCompetencia,
          competencia: competencia ? [ id: competencia.id ] : nulo,
          creditoTributario: [ id: creditoTributario.id ],
          daf: codDaf,
          das: codDas,
          dataVcto: dataVencimento,
          dataCredito: dataPagamento,
          indexador: indexador ? [ id: indexador.id ] : nulo,
          contribuinte: [ id: contribuinte.id ],
          referente: [ id: economico.id ],
          receitas: [
            [
              creditoTributarioRec: [ id: creditoReceita.id ],
              valorLancado: valorPagoTributo,
              valorJuro: valorPagoJuros,
              valorMulta: valorPagoMulta
            ]
          ],
          nroParcela: mesCompetencia,
          situacao: 'PAGA'
        ],
        tipoPagamento: 'NORMAL'
      ];
    }

    imprimir 'Conteúdo final:';
    imprimir baixaPagto;

    FONTE_ARRECADACAO.baixaAutomaticaPagamentos.cria(
      parametros: [ baixaAutomaticaId: objectId ],
      conteudo: baixaPagto
    );

  }

}