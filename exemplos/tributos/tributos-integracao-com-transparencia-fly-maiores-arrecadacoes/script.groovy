/*********************************************************************************************************
*Para executar este script, é necessário criar pelo menos um agendamento e informar todos os parâmetros   *
**********************************************************************************************************
Parâmetros:
transparencia_chave: 
   exemplo: ewq1J4jdi2oA4J5S1O2D
transparencia_cnpj:
   exemplo: 99999999000199
transparencia_email:
   exemplo: usuario@prefeitura.com.br
anos:
  Tipo: Lista estática
  Recebe: Ano(s) da pesquisa
  Exemplo: 2018
quantidade:
  Tipo: Inteiro
  Recebe: Quantidade de pagadores para serem retornados
  Exemplo: 10
idsCreditosTributariosIptu:
  Tipo: Lista dinâmica
  Recebe: Identificador do crédito tributário de IPTU
  Exemplo: 100
idsCreditosTributariosIss:
  Tipo: Lista dinâmica
  Recebe: Identificador do crédito tributário de ISS
  Exemplo: 200
*********************************************************************************************************/

FONTE = Dados.tributos.v2;

AmbientesTransparenciaFly = [
  TEST: 'test.betha.com.br',
  PROD: 'e-gov.betha.com.br'
];

ambienteExecucao = AmbientesTransparenciaFly.PROD;

imprimir parametros.transparencia_chave;
se (!parametros.transparencia_chave?.valor || parametros.transparencia_chave?.valor.vazio()) {
  suspender 'Chave de acesso do transparência inválida!';
}

se (!parametros.transparencia_cnpj?.valor || parametros.transparencia_cnpj?.valor.vazio()) {
  suspender 'CNPJ da entidade do transparência inválido!';
}

se (!parametros.transparencia_email?.valor || parametros.transparencia_email?.valor.vazio()) {
  suspender 'E-mail de retorno do transparência inválido!';
}

transparencia = [
  chave: parametros.transparencia_chave?.valor,
  cnpj: parametros.transparencia_cnpj?.valor,
  email: parametros.transparencia_email?.valor
];

enumerador = importar "enumerador";

anos = parametros.anos?.selecionados;
quantidade = parametros.quantidade?.valor;
idsCreditosTributariosIptu = parametros.idsCreditosTributariosIptu?.selecionados?.join(',');
idsCreditosTributariosIss = parametros.idsCreditosTributariosIss?.selecionados?.join(',');

imprimir 'CreditosTributariosIptu: ' + idsCreditosTributariosIptu;
imprimir 'CreditosTributariosIss: ' + idsCreditosTributariosIss
imprimir '—————————————————————————————————————————————————————————';

se (!quantidade) {
  suspender "A quantidade de contribuintes a serem retornados é obrigatória";
}

exercicios = [];

tamanhoPagina = 100;

percorrer(anos) { ano ->

  imprimir '---------------------------------------------------> ' + ano;

  contribuintes = [];
  offset = 0;

  nroPaginas = Numeros.teto(quantidade / tamanhoPagina) - 1;

  percorrer(de: 0, ate: nroPaginas) { indice ->
    
    se (indice == nroPaginas) {
      quantPagina = Numeros.trunca(quantidade - (nroPaginas * tamanhoPagina), 0);
    } senao {
      quantPagina = tamanhoPagina;
    }
    offset = Numeros.trunca(indice * tamanhoPagina, 0);

    imprimir 'quantidade: ' + quantPagina + ' deslocamento: ' + offset;

    dados = FONTE.contribuintes.pagadores.busca(
      parametros: [ quantidade: quantPagina, offset: offset ],
      criterio: "anoCredito = $ano and debito is true"
    ).collect { item -> item };

    dadosAgrupados = dados.collate(50);
    percorrer (dadosAgrupados) { dadosAgrup, indiceAgrup ->
      idsContribuinte = dadosAgrup.collect { it.contribuinte.id }.join(', ');

      pagtosIptu = FONTE.contribuintes.pagadores.busca(
        parametros: [ quantidade: 50 ],
        criterio: "contribuinte.id in ($idsContribuinte) and creditoTributario.id in ($idsCreditosTributariosIptu) and anoCredito = $ano and debito is true"
      ).collectEntries { [it.contribuinte.id, it.valorPagoTotal ] };

      pagtosIss = FONTE.contribuintes.pagadores.busca(
        parametros: [ quantidade: 50 ],
        criterio: "contribuinte.id in ($idsContribuinte) and creditoTributario.id in ($idsCreditosTributariosIss) and anoCredito = $ano and debito is true"
      ).collectEntries { [it.contribuinte.id, it.valorPagoTotal ] };

      percorrer(dadosAgrup) { dado ->
        valorIptu = pagtosIptu[dado.contribuinte.id] ?: 0;
        valorIss = pagtosIss[dado.contribuinte.id] ?: 0;
        contribuinte = [
          codigo :  dado.contribuinte.codigo,
          nome: Caracteres.subTexto(dado.contribuinte.nome,0,60),
          tipo: enumerador.converter(dado.contribuinte.tipoPessoa).valor[0],
          valorTotal: dado.valorPagoTotal ?: 0,
          valorIptu: valorIptu,
          valorIss: valorIss,
          valorOutros: (dado.valorPagoTotal ?: 0) - valorIptu - valorIss
        ];
        contribuintes << contribuinte;
      }
    }
  }

  txt = Arquivo.novo('transparencia-' + ano + '.txt', 'txt', [ encoding: 'UTF-8' ]);

  txt.escrever('Tributos');
  txt.novaLinha();
  txt.escrever('i_pessoas;nome;tipo_pessoa;recIPTU;recISS;recDEMAIS;Ano');

  percorrer (contribuintes) { item, posicao ->
    linha = [item.codigo, item.nome, item.tipo, item.valorIptu, item.valorIss, item.valorOutros, ano].join(';');
    imprimir linha;
    txt.novaLinha();
    txt.escrever(linha);
  }

  zip = Arquivo.novo('transparencia-' + ano + '.zip', 'zip')
  zip.adicionar(txt);

  exercicios << [
    ano: ano,
    arquivo: zip
  ];
}

imprimir '—————————————————————————————————————————————————————————';
imprimir '';

percorrer(exercicios) { exercicio, indice ->
  resposta = Http.servico("https://$ambienteExecucao/transparencia-importacao-rest/enviararquivos")
    .criarFormularioMultipart()
    .parametro('chaveAcesso', transparencia.chave)
    .parametro('cnpj', transparencia.cnpj)
    .parametro('grupoDesktop', 'tributos')
    .parametro('cargaInicial', 'S')
    .parametro('arquivoInicial', indice > 0 ? 'N' : 'S')
    .parametro('versaoImport', '1.3')
    .parametro('email', transparencia.email)
    .parametro('dados', exercicio.arquivo, 'application/zip')
    .parametro('exercicio', exercicio.ano, 'text/plain')
    .POST();
  
  imprimir 'enviararquivos: ' + resposta.codigo();
  resposta.imprimir();
  se (Caracteres.subTexto(resposta.codigo() + '', 0, 1) != '2' || resposta.conteudo() != 'sucesso') {
    suspender 'Erro ao enviar os dados para o Fly Transparência: ' + resposta.conteudo();
  }
  imprimir '';
  imprimir '—————————————————————————————————————————————————————————';
}

resposta = Http.servico("https://$ambienteExecucao/transparencia-importacao-rest/finalizaenvio")
  .criarFormularioMultipart()
  .parametro('chavesAcesso', transparencia.chave)
  .parametro('separador', '')
  .parametro('grupoDesktop', 'tributos')
  .parametro('email', transparencia.email)
  .POST();

imprimir 'finalizarenvio: ' + resposta.codigo();
resposta.imprimir();