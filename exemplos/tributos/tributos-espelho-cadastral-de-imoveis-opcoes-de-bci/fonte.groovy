fonteTributos = Dados.tributos.v2;

/* Parâmetros
  [Nome]               [Descrição]                              [Tipo do dado]
  imovelDe             Código do imóvel - Início do intervalo   Inteiro
  imovelAte            Código do imóvel - Fim do intervalo      Inteiro
  anoCampo             Ano da informação no campo adicional     Inteiro
  englobados           Incluir imóveis englobados               Lista simples (estática, SIM/NAO)
  incluirDesativados   Incluir imóveis desativados              Lista simples (estática, SIM/NAO)
*/

enumerador = importar "enumerador";

esquema = [
  id: Esquema.numero,
  codigo: Esquema.inteiro,
  unidade: Esquema.caracter,
  enderecoFormatado: Esquema.caracter,
  inscricaoImobiliariaFormatada: Esquema.caracter,
  inscricaoIncra: Esquema.caracter,
  apartamento: Esquema.caracter,
  bloco: Esquema.caracter,
  cep: Esquema.caracter,
  complemento: Esquema.caracter,
  lote: Esquema.caracter,
  matricula: Esquema.caracter,
  numero: Esquema.caracter,
  quadra: Esquema.caracter,
  setor: Esquema.caracter, 
  secao: Esquema.caracter,
  idImovelPrincipal: Esquema.caracter, 
  situacao : enumerador.esquema,
    
  corresponsavel: Esquema.objeto([
    id: Esquema.numero,
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    situacao:Esquema.caracter
  ]),    
  
  bairro: Esquema.objeto([
    id: Esquema.numero,
    nome: Esquema.caracter
  ]),
  condominio: Esquema.objeto([
    id: Esquema.numero,
    nome: Esquema.caracter,
    tipoCondominio: Esquema.caracter
  ]), 
  distrito: Esquema.objeto([
    id: Esquema.numero,
    nome: Esquema.caracter
  ]),  
  logradouro: Esquema.objeto([
    id: Esquema.numero,
    codigo: Esquema.inteiro,
    tipoLogradouroDescricao: Esquema.caracter,
    tipoLogradouroAbreviatura: Esquema.caracter,
    nome: Esquema.caracter
  ]),
  localidade: Esquema.objeto([
    id: Esquema.numero,
    descricao: Esquema.caracter,
    distrito: Esquema.caracter,
    municipio: Esquema.caracter
  ]),
  
  loteamento: Esquema.objeto([
    id: Esquema.numero,
    nome: Esquema.caracter
  ]),
  
  proprietarioPrincipal: Esquema.objeto([
    id: Esquema.numero,
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    nomeFantasia: Esquema.caracter,  
    cpfCnpj: Esquema.caracter,
    tipoPessoa: Esquema.caracter,
    situacao: Esquema.caracter
  ]),
  
   face: Esquema.objeto([
    id: Esquema.numero,
    abreviatura: Esquema.caracter,
    descricao: Esquema.caracter,
    padrao:Esquema.caracter
  ]),    
  
  camposAdicionais: Esquema.lista(Esquema.objeto([
    campoAdicional: Esquema.objeto([
      titulo: Esquema.caracter,
      tipo: enumerador.esquema
    ]),
    opcoes: Esquema.caracter,
    dhCampo: Esquema.data,
    texto: Esquema.caracter,
    vlCampo: Esquema.numero,
    areaTexto: Esquema.caracter,
    ano: Esquema.inteiro,
    campoAdicionalFilho: Esquema.objeto([
      titulo: Esquema.caracter,
      tipo: enumerador.esquema
   ])
  ])),
  
  testada : Esquema.lista(Esquema.objeto([
      tipoLogradouro : Esquema.caracter,
      nomeLogradouro : Esquema.caracter,
      secao : Esquema.inteiro,
      face : Esquema.caracter,
      numero : Esquema.caracter,
      extensao : Esquema.numero
    ])    
  ),

  ano: Esquema.inteiro                                
];
    
fonte = Dados.dinamico.v2.novo(esquema);

/******************************************************************************************/ 
/*                                  MONTAGEM DOS FILTROS                                  */
/******************************************************************************************/ 

criterioImovel = "";

se (parametros?.imovelDe?.valor != nulo) {
  criterioImovel = "(codigo = " + parametros?.imovelDe?.valor;
}

// filtro imovelAte abaixo não utilizado no relatório  
se (parametros?.imovelAte?.valor != nulo) {
  se (!criterioImovel.vazio()) {
    criterioImovel += " and ";
  } senao {
    criterioImovel += "(";
  }

  criterioImovel += "codigo <= " + parametros?.imovelAte?.valor + ")";
} senao {
  se (!criterioImovel.vazio()) {
    criterioImovel += ")";
  }
}
// Fim filtro imovelAte

se (parametros?.idImovel?.valor) {
  se (!criterioImovel.vazio()) {
    criterioImovel += " or ";
  }
  criterioImovel += "id in (" + parametros?.idImovel?.valor + ")";
}

retornoImovel = fonteTributos.imoveis.busca(criterio: criterioImovel).collect { im -> im };

  englobados = [];

se (parametros?.englobados?.selecionado?.valor == 'SIM') {
  percorrer (retornoImovel) { imovel -> 
    retornoEnglobados = fonteTributos.imovel.englobados.busca(
      parametros: [ idImovel: imovel.id ]
    ).collect { im -> im };
    se (retornoEnglobados && retornoEnglobados[0]) {
      englobados += retornoEnglobados;
    }
  }
}

imoveisOrdenados = (retornoImovel + englobados).sort { it.codigo };

se (parametros?.incluirDesativados?.selecionado?.valor != 'SIM') {
  imoveisOrdenados = imoveisOrdenados.findAll { enumerador.converter(it.situacao).valor != 'DESATIVADO' };
}

percorrer (imoveisOrdenados) { imovel ->

  params = [
    idImovel: imovel.id
  ];
  se (parametros?.anoCampo?.valor) {
    params['ano'] = parametros?.anoCampo?.valor;
  }

  criterioCampos = "areaTexto is not null or dhCampo is not null or texto is not null or opcoes is not null or vlCampo is not null and (campoAdicional.tipo not in ('DATA'))";
  retornoCamposAdicionais = fonteTributos.imovel.camposAdicionais
    .busca(parametros: params, criterio : criterioCampos)
    .collect{ item -> item };
    
  camposAdicionais = [];
  
  percorrer(retornoCamposAdicionais) { campo ->
    campoAdicional = [
      campoAdicional: [
        titulo: campo.campoAdicional?.titulo,
        tipo: enumerador.converter(campo.campoAdicional?.tipo)
      ],
      dhCampo: campo.dhCampo,
      texto: campo.texto,
      vlCampo: campo.vlCampo,
      areaTexto: campo.areaTexto,
      ano: campo.ano,
      opcoes: campo.opcoes
    ];
    camposAdicionais << campoAdicional;
  }

  maiorAno = camposAdicionais.collect { it.ano }.max(); 
  
  fonteTestadas = fonteTributos.imovel.testadas
  dadosTestadas = fonteTestadas.busca(campos:"logradouro(tipoLogradouroDescricao, nome), numero, extensao, secao(nroSecao), face(descricao)",ordenacao: "id asc",parametros:["idImovel":imovel.id])

  testadas = dadosTestadas.groupBy({ it.anoBase })
  maiorAnoTestadas = testadas.keySet().max()
  numTestadas = testadas[maiorAnoTestadas]?.size() ?: 0
  dadosTestadas = []
  if(numTestadas > 0){
    testadas[maiorAnoTestadas]?.each{ testadasImovel ->
      dadosTestadas << [
        tipoLogradouro : testadasImovel.logradouro.tipoLogradouroDescricao,
        nomeLogradouro : testadasImovel.logradouro.nome,
        secao : testadasImovel.secao.nroSecao,
        face : testadasImovel.face.descricao,
        numero : testadasImovel.numero,
        extensao : testadasImovel.extensao
      ]
    }
  }  

  linha = [
    codigo: imovel.codigo,
    unidade: imovel.unidade,
    enderecoFormatado: imovel.enderecoFormatado,
    inscricaoImobiliariaFormatada: imovel.inscricaoImobiliariaFormatada,
    inscricaoIncra: imovel.inscricaoIncra,
    apartamento: imovel.apartamento,
    bloco: imovel.bloco,
    cep: imovel.cep,
    complemento: imovel.complemento,
    lote: imovel.lote,
    matricula: imovel.matricula,
    numero: imovel.numero,
    quadra: imovel.quadra,
    setor: imovel.setor,
    secao: imovel.secao,
    idImovelPrincipal: imovel.idImovelPrincipal,
    situacao : enumerador.converter(imovel.situacao),
      
    corresponsavel: [
      codigo: imovel.corresponsavel.codigo,
      nome: imovel.corresponsavel.nome,
      situacao: imovel.corresponsavel.situacao
    ],    
    
    bairro: [
      nome: imovel.bairro.nome
    ],

    condominio: [
      nome: imovel.condominio.nome,
      tipoCondominio: imovel.condominio.tipoCondominio
    ], 

    distrito: [
      nome: imovel.distrito.nome
    ],  

    logradouro: [
      tipoLogradouroDescricao: imovel.logradouro.tipoLogradouroDescricao,
      tipoLogradouroAbreviatura: imovel.logradouro.tipoLogradouroAbreviatura,
      nome: imovel.logradouro.nome,
      codigo: imovel.logradouro.codigo
    ],

    localidade: [
      descricao: imovel.localidade.descricao,
      distrito: imovel.localidade.distrito,
      municipio: imovel.localidade.municipio
    ],

    loteamento: [
      nome: imovel.loteamento.nome
    ],

    proprietarioPrincipal: [
      codigo: imovel.responsavel.codigo,
      nome: imovel.responsavel.nome,
      cpfCnpj: imovel.responsavel.cpfCnpj,
      tipoPessoa: imovel.responsavel.tipoPessoa,
      situacao: imovel.responsavel.situacao
    ],
      
    face: [ 
      id: imovel.face.id,
      abreviatura: imovel.face.abreviatura,
      descricao: imovel.face.descricao,
      padrao: imovel.face.padrao
    ],
      
    camposAdicionais: camposAdicionais,
    testada : dadosTestadas,
    ano: maiorAno
  ];
	
  se (camposAdicionais[0]) {
    fonte.inserirLinha(linha);
  }

}

retornar fonte;