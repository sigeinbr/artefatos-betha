/* UTILITÁRIOS */
utilitariosService = importar('util_service_layer');

/* PARÂMETROS */
p_data = parametros.data.valor;
p_valor = parametros.valor.valor;
p_credor = parametros.credor.selecionado.valor;
p_contaOrigem = parametros.contaOrigem.selecionado.valor;
p_contaDestino = parametros.contaDestino.selecionado.valor;
p_entidadeOrigem = parametros.entidadeOrigem.selecionado.valor;
p_entidadeDestino = parametros.entidadeDestino.selecionado.valor;
p_especificacao = parametros.especificacao?.valor?:'';
p_classificacao = parametros.classificacao.selecionado.valor;
p_recursoBaixa = parametros.recursoBaixa.selecionado.valor;
p_receitaExtra = parametros.receitaExtra.selecionado.valor;
p_recursoArrec = parametros.recursoArrec.selecionado.valor;
p_transacaoOrigem = parametros.transacaoOrigem.selecionado.valor;
p_transacaoDestino = parametros.transacaoDestino.selecionado.valor;
//p_numeroDocBaixa = parametros.numeroDocBaixa.valor;
//p_numeroArrec = parametros.numeroArrec.valor;
//p_numeroDespExtra = parametros.numeroDespExtra.valor;
/* VARIÁVEIS*/
url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/";
urlLote = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/lotes/";
//Busca na fonte de contas para encontrar o número-dígito e id para arrecadação
fonteContasBancariasEntidades = Dados.contabilidade.v1.contasBancariasEntidades;
dadosContasBancariasEntidades = fonteContasBancariasEntidades.busca(criterio: "id = $p_contaOrigem or id = $p_contaDestino",
                                                                    campos: "id, conta(numero, digito)");
percorrer (dadosContasBancariasEntidades) { contasEntidades ->
  imprimir contasEntidades;
  se(""+contasEntidades.id == p_contaOrigem){
    contaOrigemNumero = contasEntidades.conta.numero;
    contaOrigemNumero += contasEntidades.conta.digito?'-'+contasEntidades.conta.digito:'';
  }senao{
    se(""+contasEntidades.id == p_contaDestino){
      contaDestinoNumero = contasEntidades.conta.numero;
      contaDestinoNumero += contasEntidades.conta.digito?'-'+contasEntidades.conta.digito:'';
    }
  }
}
/* Montagem dos dados da despesa extra */
dados = [
  idIntegracao: "1",
  content: [
    exercicio: p_data.ano,
    data: p_data.formatar('yyyy-MM-dd'),
    dataVencimento: p_data.formatar('yyyy-MM-dd'),
    credor: [
      id: Numeros.numero(p_credor)
    ],
    especificacao: '"Transferência da '+contaOrigemNumero+' para a '+contaDestinoNumero+' '+p_especificacao+'"',
    classificacoes: [
      [
        classificacao:[
          id: Numeros.numero(p_classificacao),
          tipo: "RECEITA_EXTRA"
        ],
        valor: p_valor,
        recursos:[
          [
            recurso:[
              id: Numeros.numero(p_recursoBaixa)
            ],
            valor: p_valor
          ]
        ],
      ]
    ],
    baixa: [
      data: p_data.formatar('yyyy-MM-dd'),
      transacaoFinanceira: [
        id: Numeros.numero(p_transacaoOrigem)
      ],
      contaBancariaEntidade: [
        id: Numeros.numero(p_contaOrigem)
      ],
      tipoConta: "CORRENTE",
      recursos:[
        [
          recurso:[
            id: Numeros.numero(p_recursoBaixa)
          ],
          valor: p_valor
        ]
      ],
    ]
  ]
];
imprimir "Envio da despesa extra -> $dados";
requisicao = Http.servico(url+"despesas-extras");
requisicao = requisicao.cabecalho('Authorization', utilitariosService.bearerCloud(p_entidadeOrigem));
resposta = requisicao.POST(dados, Http.JSON);
resposta.imprimir();
imprimir "";
/* Após o envio, faz a requisição para obtenção do resultado*/
requisicao = Http.servico(urlLote+resposta.json().idLote);
requisicao = requisicao.cabecalho('Authorization', utilitariosService.bearerCloud(p_entidadeOrigem));
r = requisicao.GET().json();
resultado = r.status;
imprimir resultado;
percorrer(enquanto: {resultado=="NAO_EXECUTADO"||resultado=="EXECUTANDO"||resultado=="AGUARDANDO_EXECUCAO"}){
  r = requisicao.GET().json();
  resultado = r.status;
}
imprimir resultado;
se(resultado=="EXECUTADO_PARCIALMENTE"||resultado=="ERRO"){
  imprimir resultado;
  suspender "Despesa extra não executada com o erro: "+r.retorno.mensagem +" - Arrecadação extra cancelada";
}senao{
  imprimir "Despesa extra cadastrada com sucesso\n ID: $r.retorno.idGerado.id";
}
imprimir "";

/* Montagem dos dados da arrecadação */
dados = [
  idIntegracao: "1",
  content: [
    exercicio: p_data.ano,
    data: p_data.formatar('yyyy-MM-dd'),
    transacaoFinanceira: [
      id: Numeros.numero(p_transacaoDestino)
    ],
    valor: p_valor,
    especificacao: '"Transferência da '+contaOrigemNumero+' para a '+contaDestinoNumero+' '+p_especificacao+'"',
    contaBancaria: [
      id: Numeros.numero(p_contaDestino)
    ],
    tipoConta: "CORRENTE",
    receitas: [
      [
        receita: [
          id: Numeros.numero(p_receitaExtra)
        ],
        valor: p_valor,
        recursos:[
          [
            recurso:[
              id: Numeros.numero(p_recursoArrec)
            ],
            valor: p_valor
          ]
        ]
      ]
    ]
  ]
];
imprimir "Envio da arrecadação extra -> $dados";
requisicao = Http.servico(url+"arrecadacoes-extras");
requisicao = requisicao.cabecalho('Authorization', utilitariosService.bearerCloud(p_entidadeDestino));
resposta = requisicao.POST(dados, Http.JSON);
resposta.imprimir();
imprimir "";
/* Após o envio, faz a requisição para obtenção do resultado*/
requisicao = Http.servico(urlLote+resposta.json().idLote);
requisicao = requisicao.cabecalho('Authorization', utilitariosService.bearerCloud(p_entidadeDestino));
r = requisicao.GET().json();
resultado = r.status;
imprimir resultado;
percorrer(enquanto: {resultado=="NAO_EXECUTADO"||resultado=="EXECUTANDO"||resultado=="AGUARDANDO_EXECUCAO"}){
  r = requisicao.GET().json();
  resultado = r.status;
}
imprimir resultado;
se(resultado=="EXECUTADO_PARCIALMENTE"||resultado=="ERRO"){
  imprimir resultado;
  suspender "Arrecadação extra não executada com o erro: "+r.retorno.mensagem;
}senao{
  imprimir "Arrecadação extra cadastrada com sucesso\n ID: $r.retorno.idGerado.id";
}
imprimir "";