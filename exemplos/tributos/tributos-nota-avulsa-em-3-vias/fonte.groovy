
fonteEndereco = Dados.tributos.v2.enderecoCorrespondencia;

esquema = [
  id: Esquema.numero,
  numeroNota: Esquema.inteiro,
  serie: Esquema.caracter,
  dataEmissao: Esquema.data,
  prestador: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    endereco: Esquema.objeto([
      apartamento: Esquema.caracter,
      cep: Esquema.caracter,
      numero: Esquema.caracter,
      bairro: Esquema.objeto([
        nome: Esquema.caracter
      ]),
      logradouro: Esquema.objeto([
        nome: Esquema.caracter,
        tipoLogradouroDescricao: Esquema.caracter
      ]),
      municipio: Esquema.objeto([
        nome: Esquema.caracter,
        estado: Esquema.objeto([
          uf: Esquema.caracter
        ])
      ])
    ])
  ]),
  tomador: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter
  ]),
  cepTomador: Esquema.caracter,
  municipioTomador: Esquema.caracter,
  logradouroTomador: Esquema.caracter,
  numeroTomador: Esquema.caracter,
  descricaoEnderecoTomador: Esquema.caracter,
  complementoTomador: Esquema.caracter,
  blocoTomador: Esquema.caracter,
  apartamentoTomador: Esquema.caracter,
  loteamentoTomador: Esquema.caracter,
  bairroTomador: Esquema.caracter,
  distritoTomador: Esquema.caracter,
  valorIssqn: Esquema.numero,
  valorInss: Esquema.numero,
  valorIrrf: Esquema.numero,
  valorTotalServicos: Esquema.numero,
  servicos: Esquema.lista(Esquema.objeto([
    id: Esquema.inteiro,
    listaServico: Esquema.objeto([
      id: Esquema.inteiro,
      itemLista: Esquema.caracter,
      descricao: Esquema.caracter
    ]),
    descricaoServico: Esquema.caracter,
    aliquotaIbpt: Esquema.numero,
    aliquotaServico: Esquema.numero,
    valorUnitario: Esquema.numero,
    quantidade: Esquema.numero,
    valorReducao: Esquema.numero,
    valorServico: Esquema.numero
  ])),
  via: Esquema.inteiro,
  visualizar: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

dado = nulo;
se (parametros.nroNota?.valor != nulo && parametros.serieNota?.valor != nulo) {
  criterio = "numeroNota = " + parametros.nroNota.valor + " and serie = '" + parametros.serieNota.valor + "'";
  imprimir criterio;
  dado = Dados.tributos.v2.notasAvulsas.busca(criterio: criterio, primeiro: true);
}
se (dado == nulo && parametros.idNota?.valor != nulo) {
  dado = Dados.tributos.v2.notaAvulsa.busca(parametros: [idNota: parametros.idNota.valor], primeiro: true);
}
se (dado == nulo) {
  suspender "Não foi encontrado nota fiscal avulsa para os parâmetros informados.";
}

subdados = Dados.tributos.v2.notaAvulsa.servicos.busca(parametros: [idNota: dado.id]);

cepTomador = dado.cepTomador;
municipioTomador = dado.municipioTomador;
logradouroTomador = dado.logradouroTomador;
numeroTomador = dado.numeroTomador;
descricaoEnderecoTomador = dado.descricaoEnderecoTomador;
complementoTomador = dado.complementoTomador;
blocoTomador = dado.blocoTomador;
apartamentoTomador = dado.apartamentoTomador;
loteamentoTomador = dado.loteamentoTomador;
bairroTomador = dado.bairroTomador;
distritoTomador = dado.distritoTomador;

criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = " + dado.tomador.id;
enderecoTomador = fonteEndereco.busca( criterio: criterioEndereco, primeiro: true);

se ( enderecoTomador?.logradouro != null){
    //cepTomador = enderecoTomador.cep; // AINDA NAO ESTA NA FONTE DE DADOS, JA FOI COLOCADO FALTANDO APENAS A PUBLICAÇÃO.
    municipioTomador = enderecoTomador.logradouro?.municipio?.nome + "(" + enderecoTomador.logradouro?.municipio?.estado?.uf + ")";
    logradouroTomador = enderecoTomador.logradouro?.nome;
    numeroTomador = enderecoTomador.numero;
    descricaoEnderecoTomador = 'PRINCIPAL';
    complementoTomador = enderecoTomador.complemento;
    blocoTomador = enderecoTomador.bloco;
    apartamentoTomador = enderecoTomador.apartamento;
    loteamentoTomador = enderecoTomador.loteamento?.nome;
    bairroTomador = enderecoTomador.bairro?.nome;
    distritoTomador = enderecoTomador.distrito?.nome;
}

servicos = [];
percorrer (subdados) {
  servico = [
    id: item.id,
    listaServico: [
      id: item.listaServico.id,
      itemLista: item.listaServico.itemLista,
      descricao: item.listaServico.descricao
    ],
    descricaoServico: item.descricaoServico,
    aliquotaIbpt: item.aliquotaIbpt,
    aliquotaServico: item.aliquotaServico,
    valorUnitario: item.valorUnitario,
    quantidade: item.quantidade,
    valorReducao: item.valorReducao,
    valorServico: item.valorServico
  ];
  servicos << servico;
}

percorrer(de: 1, ate: 3) { nroVia ->

  notaAvulsa = [
    id: dado.id,
    numeroNota: dado.numeroNota,
    serie: dado.serie,
    dataEmissao: Datas.dataHora(dado.dataEmissao?.ano,dado.dataEmissao?.mes, dado.dataEmissao?.dia, 12, 00),
    prestador: [
      nome: dado.prestador.nome,
      cpfCnpj: dado.prestador.cpfCnpj,
      endereco: [
        apartamento: dado.prestador.endereco.apartamento,
        cep: dado.prestador.endereco.cep,
        numero: dado.prestador.endereco.numero,
        bairro: [
          nome: dado.prestador.endereco.bairro.nome
        ],
        logradouro: [
          nome: dado.prestador.endereco.logradouro.nome,
          tipoLogradouroDescricao: dado.prestador.endereco.logradouro.tipoLogradouroDescricao
        ],
        municipio: [
          nome: dado.prestador.endereco.municipio.nome,
          estado: [
            uf: dado.prestador.endereco.municipio.estado.uf
          ]
        ]
      ]
    ],
    tomador: [
      nome: dado.tomador.nome,
      cpfCnpj: dado.tomador.cpfCnpj
    ],
    cepTomador: cepTomador,
    municipioTomador: municipioTomador,
    logradouroTomador: logradouroTomador,
    numeroTomador: numeroTomador,
    descricaoEnderecoTomador: descricaoEnderecoTomador,
    complementoTomador: complementoTomador,
    blocoTomador: blocoTomador,
    apartamentoTomador: apartamentoTomador,
    loteamentoTomador: loteamentoTomador,
    bairroTomador: bairroTomador,
    distritoTomador: distritoTomador,
    valorIssqn: dado.valorIssqn,
    valorInss: dado.valorInss,
    valorIrrf: dado.valorIrrf,
    valorTotalServicos: dado.valorTotalServicos,
    servicos: servicos,
    via: nroVia,
    visualizar: (parametros.nroDocumento?.valor ?: 1) == -1
  ];

  fonte.inserirLinha(notaAvulsa);
  imprimir notaAvulsa;
}

retornar fonte;