DadosPrincipal = Dados.tributos.v2;

/*
Parâmetros:
idCreditoTributario:
  Tipo: Caracter
  Recebe: Lista de identificadores separada por virgula
  Exemplo: 1,2,3,4
mesInicial:
  Tipo: Inteiro
  Recebe: Número correspondente ao mês inicial da pesquisa
  Exemplo: 1 (corresponde a janeiro)
mesFinal:
  Tipo: Inteiro
  Recebe: Número correspondente ao mês final da pesquisa
  Exemplo: 12 (corresponde a dezembro)
ano:
  Tipo: Inteiro
  Recebe: Número correspondente ano da pesquisa
  Exemplo: 2018
quantidade:
  Tipo: Inteiro
  Recebe: Quantidade de pagadores para serem retornados
  Exemplo: 10
*/


DATA_ATUAL = Datas.hoje();
idCreditoTributario = parametros.idCreditoTributario?.valor;
mesInicial = parametros.mesInicial?.valor;
mesFinal = parametros.mesFinal?.valor;
quantidade = parametros.quantidade?.valor;
ano = parametros.ano?.valor;

se (!quantidade) {
  quantidade = 10; 
}

se (!ano) {
  ano = Datas.ano(DATA_ATUAL);
}

se (!mesInicial) {
  mesInicial = 1;
}

se (!mesFinal) {
  mesFinal = 12;
}

se (mesFinal < mesInicial) {
  suspender "O mês final não pode ser menor que o mês inicial"; 
}

esquema = [
  quantidade: Esquema.inteiro,
  valorPagoTodos: Esquema.numero,
  contribuintes: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    codigo: Esquema.inteiro,
    id: Esquema.inteiro,    
    meses: Esquema.lista(Esquema.objeto([
      nomeMes: Esquema.caracter,
      valorMes: Esquema.numero
    ])),
    percentualTotal: Esquema.numero,
    valorTotal: Esquema.numero 
  ]))
]
fonte = Dados.dinamico.v2.novo(esquema);

fontePagadores = DadosPrincipal.contribuintes.pagadores;

criterios = [];
imprimir idCreditoTributario;
se (idCreditoTributario) {
  criterios << "creditoTributario.id in ($idCreditoTributario)"; 
}

criterios << "anoPagamento = $ano";
criterios << "mesPagamento >= $mesInicial";
criterios << "mesPagamento <= $mesFinal";

criterio = criterios.join(' and ');

imprimir 'Critério: ' + criterio;

dados = fontePagadores.busca(
  parametros: [
    quantidade: quantidade
  ],
  criterio: criterio
).collect{item -> item};
  
valorPagoTodos = dados.sum { item -> item.valorPagoTotal };
  
contribuintes = [];
quantidade = 0;
percorrer(dados) { dado ->
  meses = [];
  quantidade++;
  percorrer (de: 1, ate: 12) { indexMes ->
    nomeMes = Datas.nomeMes(Datas.data(1900, indexMes, 1));
    nomeSemCaracteresEspeciais = nomeMes.expressao(~/[ç]/).substituirPor("c");
    mes = [
    	nomeMes: nomeMes.capitaliza,
        valorMes: dado["valorPago"+nomeSemCaracteresEspeciais.capitaliza] ?: 0
    ]
    meses << mes;
  }
  contribuinte = [
    nome: dado.contribuinte.nome,
    meses: meses,
    percentualTotal: (dado.valorPagoTotal / valorPagoTodos) * 100,
    valorTotal: dado.valorPagoTotal,
    codigo :  dado.contribuinte.codigo,
    id : dado.contribuinte.id
  ]
  contribuintes << contribuinte;    
}
linha = [
  valorPagoTodos: valorPagoTodos,
  quantidade: quantidade,
  contribuintes: contribuintes
];  
fonte.inserirLinha(linha);

retornar fonte;
