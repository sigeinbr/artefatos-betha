fonteTributos = Dados.tributos.v2;

enumerador = importar "enumerador";

esquema_campos_adicionais = Esquema.lista(Esquema.objeto([
  campoAdicional: Esquema.objeto([
    titulo: Esquema.caracter,
    tipo: enumerador.esquema
  ]),
  dhCampo: Esquema.data,
  texto: Esquema.caracter,
  vlCampo: Esquema.numero,
  areaTexto: Esquema.caracter,
  opcoesSelecionadas: Esquema.caracter
]));

esquema_lancamento_receitas = Esquema.lista(Esquema.objeto([
  creditoReceita: Esquema.objeto([
    receita: Esquema.objeto([
      descricao: Esquema.caracter,
      abreviatura: Esquema.caracter,
      classificacao: enumerador.esquema
    ])
  ]),
  valorLancado: Esquema.numero,
]));

esquema_lancamentos = Esquema.lista(Esquema.objeto([
  quantidadeParcelas: Esquema.inteiro,
  quantidadeDiasMeses: Esquema.inteiro,
  intervaloVencimentos: enumerador.esquema,
  dataVencimento: Esquema.data,
  observacao: Esquema.caracter,
  dataCriacao: Esquema.data,
  totalLancado: Esquema.numero,
  situacao: enumerador.esquema,
  receitas: esquema_lancamento_receitas
]));

esquema = [
  dataReceitaDiversa: Esquema.data,
  numeroProcesso: Esquema.caracter,
  descricaoServico: Esquema.caracter,
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    tipoPessoa: enumerador.esquema
  ]),
  creditoTributario: Esquema.objeto([
    abreviatura: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  imovel: Esquema.objeto([
    codigo: Esquema.inteiro,
    inscricaoImobiliaria: Esquema.objeto([
      campo1: Esquema.caracter,
      campo2: Esquema.caracter,
      campo3: Esquema.caracter,
      campo4: Esquema.caracter,
      campo5: Esquema.caracter,
      campo6: Esquema.caracter,
      campo7: Esquema.caracter,
      campo8: Esquema.caracter,
      campo9: Esquema.caracter,
      campo10: Esquema.caracter
    ]),
    unidade: Esquema.inteiro,
    inscricaoIncra: Esquema.caracter
  ]),
  economico: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    nomeFantasia: Esquema.caracter
  ]),
  tipoServico: Esquema.objeto([
    descricao: Esquema.caracter,
    desativado: Esquema.caracter
  ]),
  camposAdicionais: esquema_campos_adicionais,
  lancamentos: esquema_lancamentos
];

fonte = Dados.dinamico.v2.novo(esquema);

criterio = [];
criterioLancamento = [];

se (parametros.situacaoLancamento?.selecionado != nulo) {
  criterioLancamento << "situacaoLancamento = '$parametros.situacaoLancamento.selecionado'";
}

//DATA LACTO
criterioData = [];
dataDe = nulo
dataAte = nulo

se(parametros.dataDe?.valor != null){
  dataDe = parametros.dataDe?.valor;
}
se(parametros.dataAte?.valor != null){
  dataAte = parametros.dataAte?.valor;
}

if (dataDe && dataAte) {
  dataDe = Datas.formatar(parametros.dataDe?.valor, "yyyy-MM-dd");
  dataAte = Datas.formatar(parametros.dataAte?.valor, "yyyy-MM-dd");
  criterioData << "(dataCriacao >= '$dataDe' and dataCriacao <= '$dataAte')";
} else if (dataDe) {
  criterioData << "dataCriacao >= '$dataDe'";
} else if (dataAte) {
  criterioData << "dataCriacao <= '$dataAte'";
}
se (criterioData[0]) {
  criterioLancamento << "(" + criterioData.join(' and ') + ")";
}

//DATA RECEITA DIVERSA
criterioDataRecDiv = [];
dataDeFormatada = nulo;
dataAteFormatada = nulo;

se (parametros.dataDe?.valor != nulo){
  dataDeFormatada = Datas.formatar(parametros.dataDe?.valor, "yyyy-MM-dd");
}
se (parametros.dataAte?.valor != nulo){
  dataAteFormatada = Datas.formatar(parametros.dataAte?.valor, "yyyy-MM-dd");
}

if (dataDeFormatada && dataAteFormatada){
  criterioDataRecDiv << "(dataReceitaDiversa >= '$dataDeFormatada' and dataReceitaDiversa <= '$dataAteFormatada')";
} else if (dataDeFormatada) {
  criterioDataRecDiv << "dataReceitaDiversa >= '$dataDeFormatada'";
} else if (dataAteFormatada) {
  criterioDataRecDiv << "dataReceitaDiversa <= '$dataAteFormatada'";
}
se (criterioDataRecDiv[0]) {
  criterio << "(" + criterioDataRecDiv.join(' and ') + ")";
}

//RECEITA DIVERSA
criterioReceitaDiversa = [];
receitaDiversaDe = parametros.receitaDiversaDe?.valor;
receitaDiversaAte = parametros.receitaDiversaAte?.valor;

if (parametros.idReceitaDiversa?.valor) {
  criterioReceitaDiversa << "id in ($parametros.idReceitaDiversa.valor)";
} else if (receitaDiversaDe && receitaDiversaAte) {
  criterioReceitaDiversa << "(codigo >= $receitaDiversaDe and codigo <= $receitaDiversaAte)";
} else if (receitaDiversaDe) {
  criterioReceitaDiversa << "codigo >= $receitaDiversaDe";
} else if (receitaDiversaAte) {
  criterioReceitaDiversa << "codigo <= $receitaDiversaAte";
}

se (criterioReceitaDiversa[0]) {
  criterio << "(" + criterioReceitaDiversa.join(' and ') + ")";
}

//CONTRIBUINTE
criterioContribuinte = [];
contribuinteDe = parametros.contribuinteDe?.valor;
contribuinteAte = parametros.contribuinteAte?.valor;
if (parametros.idContribuinte?.valor) {
  criterioContribuinte << "contribuinte.id in ($parametros.idContribuinte.valor)";
} else if (contribuinteDe && contribuinteAte) {
  criterioContribuinte << "(contribuinte.codigo >= '${contribuinteDe}' and contribuinte.codigo <= '${contribuinteAte}')";
} else if (contribuinteDe) {
  criterioContribuinte << "contribuinte.codigo >= '${contribuinteDe}'";
} else if (contribuinteAte) {
  criterioContribuinte << "contribuinte.codigo <= '${contribuinteAte}'";
}
se (criterioContribuinte[0]) {
  criterio << "(" + criterioContribuinte.join(' and ') + ")";
}

//IMOVEL
criterioImovel = [];
imovelDe = parametros.imovelDe?.valor;
imovelAte = parametros.imovelAte?.valor;
if (parametros.idImovel?.valor) {
  criterioImovel << "imovel.id = $parametros.idImovel.valor";
} else if (imovelDe && imovelAte) {
  criterioImovel << "(imovel.codigo >= '${imovelDe}' and imovel.codigo <= '${imovelAte}')";
} else if (imovelDe) {
  criterioImovel << "imovel.codigo >= '${imovelDe}'";
} else if (imovelAte) {
  criterioImovel << "imovel.codigo <= '${imovelAte}'";
}
se (criterioImovel[0]) {
  criterio << "(" + criterioImovel.join(' and ') + ")";
}

//ECONOMICO
criterioEconomico = [];
economicoDe = parametros.economicoDe?.valor;
economicoAte = parametros.economicoAte?.valor;
if (parametros.idEconomico?.valor) {
  criterioEconomico << "economico.id = $parametros.idEconomico.valor";
} else if (economicoDe && economicoAte) {
  criterioEconomico << "(economico.codigo >= '${economicoDe}' and economico.codigo <= '${economicoAte}')";
} else if (economicoDe) {
  criterioEconomico << "economico.codigo >= '${economicoDe}'";
} else if (economicoAte) {
  criterioEconomico << "economico.codigo <= '${economicoAte}'";
}
se (criterioEconomico[0]) {
  criterio << "(" + criterioEconomico.join(' and ') + ")";
}

//OUTROS
se (parametros.dataReceitaDiversa?.valor != nulo) {
  dataFormatada = Datas.formatar(parametros.dataReceitaDiversa?.valor, "yyyy-MM-dd HH:mm:ss");
  criterio << "dataReceitaDiversa = '$dataFormatada'";
}

se (parametros.situacaoLancamento?.selecionado != nulo) {
  criterio << "situacaoLancamento = '$parametros.situacaoLancamento.selecionado'";
}

se (parametros.tipoServico?.selecionados) {
  tiposServicos = parametros.tipoServico.selecionados.join(', ');
  se (tiposServicos != nulo && tiposServicos != '') {
    imprimir "->" + tiposServicos
    criterio << "tipoServico.id in ($tiposServicos)";
  }
}

se (!criterio[0] && !criterioLancamento[0]) {
  suspender "Nenhum filtro informado"; 
}


resposta = fonteTributos.receitasDiversas.busca(criterio: criterio.join(' and '), ordenacao: "dataReceitaDiversa asc");

percorrer (resposta) { receitaDiversa -> 
  
  respostaCamposAdicionais = fonteTributos.receitaDiversa.camposAdicionais.busca(parametros: [idReceitaDiversa: receitaDiversa.id]);
  
  camposAdicionais = [];
  percorrer(respostaCamposAdicionais) { campo ->
    campoAdicional = [
      campoAdicional: [
        titulo: campo.campoAdicional?.titulo,
        tipo: enumerador.converter(campo.campoAdicional?.tipo)
      ],
      dhCampo: campo.dhCampo,
      texto: campo.texto,
      vlCampo: campo.vlCampo,
      areaTexto: campo.areaTexto,
      opcoesSelecionadas: campo.opcoesSelecionadas
    ];
    camposAdicionais << campoAdicional;
  }
  
  respostaLancamentos = fonteTributos.receitaDiversa.lancamentos.busca(
    parametros: [idReceitaDiversa: receitaDiversa.id], 
    criterio: criterioLancamento.join(' and ')
  ).collect { item -> item };
    
    lancamentos = [];
  
  percorrer(respostaLancamentos) { lanc ->
    
    respostaLancamentosReceitas = fonteTributos.receitaDiversa.lancamento.receitas.busca(
      parametros: [idReceitaDiversaLancamento: lanc.id]
    ).collect { item -> item };
      receitasDoLancamento = [];
    
    percorrer (respostaLancamentosReceitas) { rec ->
      receita = [
        creditoReceita: [
          receita: [
            descricao: rec.creditoReceita?.receita?.descricao,
            abreviatura: rec.creditoReceita?.receita?.abreviatura,
            classificacao: enumerador.converter(rec.creditoReceita?.receita?.classificacao)
          ]
        ],
        valorLancado: rec.valorLancado
      ];
      receitasDoLancamento << receita;
    }
    
    lancamento = [
      quantidadeParcelas: lanc.quantidadeParcelas,
      quantidadeDiasMeses: lanc.quantidadeDiasMeses,
      intervaloVencimentos: enumerador.converter(lanc.intervaloVencimentos),
      dataVencimento: lanc.dataVencimento,
      observacao: lanc.observacao,
      dataCriacao: lanc.dataCriacao,
      totalLancado: lanc.totalLancado,
      situacao: enumerador.converter(lanc.situacao),
      receitas: receitasDoLancamento
    ];
    lancamentos << lancamento;
  }
  
  pagina = [
    dataReceitaDiversa: receitaDiversa.dataReceitaDiversa,
    numeroProcesso: receitaDiversa.numeroProcesso,
    descricaoServico: receitaDiversa.descricaoServico,
    contribuinte: [
      codigo: receitaDiversa.contribuinte?.codigo,
      nome: receitaDiversa.contribuinte?.nome,
      cpfCnpj: receitaDiversa.contribuinte?.cpfCnpj,
      tipoPessoa: enumerador.converter(receitaDiversa.contribuinte?.tipoPessoa)
    ],
    creditoTributario: receitaDiversa.creditoTributario,
    imovel: receitaDiversa.imovel,
    economico: receitaDiversa.economico,
    tipoServico: receitaDiversa.tipoServico,
    camposAdicionais: camposAdicionais,
    lancamentos: lancamentos
  ];
  
  fonte.inserirLinha(pagina);

}

retornar fonte;
