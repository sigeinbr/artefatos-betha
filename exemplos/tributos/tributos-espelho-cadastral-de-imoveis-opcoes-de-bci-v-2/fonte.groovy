fonteTributos = Dados.tributos.v2; // PROD
//fonteTributos = Dados.tributosRelease.v2; // TEST
enumerador = importar "enumerador";

/* Parâmetros
[Nome]                [Descrição]                                 [Tipo do dado]
anoCampo              Ano da informação no campo adicional        Inteiro
englobados            Incluir imóveis englobados                  Lista simples (estática, SIM/NAO)
incluirDesativados    Incluir imóveis desativados                 Lista simples (estática, SIM/NAO)
inscricaoDe           Intervalo inicial de insc. imobiliaria       Lista Multipla (indefinida)
inscricaoAte          Intervalo final de insc. imobiliaria         Lista Multipla (indefinida)
contribuintes         Contribuinte para filtro do responsável     Lista Dinâmica (Geral/Listagem de contribuintes)
imoveis               Imoveis para filtro                         Lista Dinâmica (Referentes/Listagem de imóveis)
matriculas            Matriculas para filtro do imóvel            Lista Multipla (indefinida)
bairros               Bairros para filtro do imóvel               Lista Dinâmica (Endereço/Listagem de bairros)
logradouros           Logradouros para filtro do imóvel           Lista Dinâmica (Endereço/Listagem de logradouros)
outrosProprietarios   Habilita filtro de imóvel por proprietário  Lista simples (estática, SIM/NAO)
enderecoCorrespondencia  Utilizar endereço de correspondência             Lista simples (estática, SIM/NAO)
*/

//**********************************************************************************************************//
//*                                       FUNÇÕES                                                          *//
//**********************************************************************************************************//
/* Sobre a função ConsultarGeo:
Para que a mesma funcione é obrigatório que seja inserido nas variÁveis de ambiente do gerenciador de scripts
as variáveis com a chave: ESPELHO_GEO_TOKEN e ESPELHO_GEO_URL.

ESPELHO_GEO_TOKEN: Esta chave é onde será informado o token de acesso, para consultar e gerar o
espelho. Deve ser um token válido, pois será o responsável por liberar o acesso as informações requisitadas.

ESPELHO_GEO_URL: Esta chave é onde será informado a URL para acesso ao espelho, devendo ser valida.
Esta chave ao gerar o relatório é complementada com as informações do código do imóvel, consultado no
relatório.

Desta forma ao gerar o relatório e possuindo informações no 'espelho do Geoprocessamento',
é apresentado no relatorio um link que direciona o acesso para o 'Espelho do sistema geoprocessamento'.

IMPORTANTE: As variáveis para funcionarem, precisam ter as suas ‘CHAVES’ iguais as informadas acima, como
também os seus valores válidos. Caso contrário o acesso não será realizado e consequentemente não apresentará
o link para acesso ao 'ESPELHO DO GEOPROCESSAMENTO'.
*/

// VARIAVEIS DE AMBIENTE PARA APRESENTAÇÃO DO ESPELHO
urlBaseEspelhoGeo = Variavel.ESPELHO_GEO_URL;
tokenEspelhoGeo = Variavel.ESPELHO_GEO_TOKEN;

consultarGeo = { codigoImovel ->
  countP = 0;
  respostaGet = Http.servico( urlBaseEspelhoGeo + codigoImovel)
  .cabecalho("token", tokenEspelhoGeo)
  .cabecalho("Content-Type", "application/json")
  .GET()
  .json();
  
  resp = respostaGet;
  return respostaGet.pdf
}


criterioImobiliarioFilterFunction = { campos, operador ->
  criterios = [];
  if (campos != null && !campos.empty) {
    //imprimir "inscricaoImobiliariaDe tem conteudo no tamanho " + campos.size;
    campos.eachWithIndex { it, index ->
      it = "" + it;
      if(!(Numeros.ehNumero(it))) {
        return;
      }
      
      if(index < 10){
        criterios << "inscricaoImobiliaria.campo${(index + 1)}${operador} '${it}'" ;
      } else {
        criterios << "unidade${operador}" + Numeros.inteiro(it);
      }
      
      //imprimir "[${it}] - ${criterios}"
    }
  }
  return criterios.join(" and ");
}


//**********************************************************************************************************//
//                                       ESQUEMA                                                            //
//**********************************************************************************************************//
esquema = [
  listaProprietarios: Esquema.objeto([
    codigo: Esquema.caracter,
    nome: Esquema.caracter
  ]),
  id: Esquema.numero,
  codigo: Esquema.inteiro,
  unidade: Esquema.caracter,
  enderecoFormatado: Esquema.caracter,
  dadosEnderecoCorrespondencia: Esquema.objeto([
    id: Esquema.numero,
    enderecoFormatado: Esquema.caracter,
    descricao: Esquema.caracter,
    apartamento: Esquema.caracter,
    bloco: Esquema.caracter,
    cep: Esquema.caracter,
    complemento: Esquema.caracter,
    numero: Esquema.caracter,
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
    loteamento: Esquema.objeto([
      id: Esquema.numero,
      nome: Esquema.caracter
    ]),
    municipio: Esquema.objeto([
      id: Esquema.numero,
      nome: Esquema.caracter
    ])
  ]),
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
      formato: Esquema.caracter,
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
  ])),
  
  ano: Esquema.inteiro,
  espelhoGeoprocessamento: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

/******************************************************************************************/
/*                                  MONTAGEM DOS FILTROS                                  */
/******************************************************************************************/
filtrosDeImovel = [];
criterioImovel = "";

criterioInscricaoImobiliariaDe = criterioImobiliarioFilterFunction(parametros?.inscricaoDe.selecionados, ">=");
criterioInscricaoImobiliariaAte = criterioImobiliarioFilterFunction(parametros?.inscricaoAte.selecionados, "<=");
//imprimir "DE: ${criterioInscricaoImobiliariaDe}"
//imprimir "ATÉ: ${criterioInscricaoImobiliariaAte}"

if(criterioInscricaoImobiliariaDe != ""){
  if(criterioImovel != "") {
    criterioImovel += " and ";
  }
  criterioImovel += "(${criterioInscricaoImobiliariaDe})";
}

if(criterioInscricaoImobiliariaAte != ""){
  if(criterioImovel != "") {
    criterioImovel += " and ";
  }
  criterioImovel += "(${criterioInscricaoImobiliariaAte})";
}

//CONTRIBUINTE/RESPONSÁVEL
se (parametros?.contribuintes?.selecionados?.size() > 0) {
  criterioProprietarios = [];
  se (parametros?.outrosProprietarios?.selecionado?.valor == 'SIM') {
    filtrosDeImovel.add("proprietario.id in (" + parametros?.contribuintes?.selecionados.join(",").replace("'", "") +")");
  } senao {
    filtrosDeImovel.add("responsavel.id in (" + parametros?.contribuintes?.selecionados.join(",").replace("'", "") +")");
  }
}

//IMOVEIS
se (parametros?.imoveis?.selecionados?.size() > 0) {
  imoveis = parametros?.imoveis?.selecionados;
  imoveisUnicos = [];
  intervalosDeImoveis = [];
  expressoes = [];
  
  percorrer (imoveis) { i ->
    i = "" + i;
    se (Numeros.ehNumero(i)) {
      imoveisUnicos.add(i);
    }senao{
      intervalo = i.split('-');
      intervalosDeImoveis.add("(codigo >= " + intervalo[0] + " and codigo <= " + intervalo[1] + ")");
    }
  }
  se (imoveisUnicos.size() > 0 ) {
    expressoes.add("id in (" + imoveisUnicos.join(",") +")");
  }
  se (intervalosDeImoveis.size() > 0) {
    expressoes.add("(" + intervalosDeImoveis.join(" or ") +")");
  }
  filtrosDeImovel.add( "(${expressoes.join(' or ')} )");
}

//MATRICULAS
se (parametros?.matriculas?.selecionados?.size() > 0) {
  matriculas = parametros?.matriculas?.selecionados;
  matriculasFormatadas = [];
  percorrer (matriculas) { m ->
    matriculasFormatadas.add("'${m}'");
  }
  filtrosDeImovel.add("matricula in (${matriculasFormatadas.join(',')})");
}

//BAIRROS
se (parametros?.bairros?.selecionados?.size() > 0) {
  filtrosDeImovel.add("bairro.id in ( ${parametros?.bairros?.selecionados.join(',').replace("'", "")} )");
}

//LOGRADOUROS
se (parametros?.logradouros?.selecionados?.size() > 0) {
  filtrosDeImovel.add("logradouro.id in ( ${parametros?.logradouros?.selecionados.join(',').replace("'", "")} )");
}

se (filtrosDeImovel.size() > 0) {
  if(criterioImovel != "") {
    criterioImovel += " and ";
  }
  criterioImovel += filtrosDeImovel.join(" and ");
}

//**********************************************************************************************************//
//*                                      BLOCO PRINCIPAL                                                   *//
//**********************************************************************************************************//
//imprimir "criterioImovel: " + criterioImovel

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
  //imprimir "imovel: " + imovel.id
  listaProprietarios = []
  fonteProprietarios = Dados.tributos.v2.imovel.proprietarios;
  
  dadosProprietarios = fonteProprietarios.busca(parametros:["idImovel":imovel.id],campos: "contribuinte(codigo, nome)")
  
  percorrer (dadosProprietarios) { itemProprietarios ->    
    listaProprietarios << [
      codigo: itemProprietarios.contribuinte.codigo,
      nome: itemProprietarios.contribuinte.nome
    ]
  }
  params = [
    idImovel: imovel.id
  ];
  
  if (urlBaseEspelhoGeo && tokenEspelhoGeo)  {
    urlGeo = consultarGeo(imovel.codigo)
  } else {
    urlGeo = ""
  }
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
        formato: campo.campoAdicional?.formato,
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
  
  // Enredeço de correspondência quando opção proprietário
  correspondencia = null;
  se (imovel?.enderecoCorrespondencia?.valor == 'PROPRIETARIO' && parametros?.enderecoCorrespondencia?.selecionado?.valor == 'SIM') {
    fonteEnderecos = fonteTributos.contribuintes.enderecos;
    filtroEnderecos = "id = ${imovel.idPessoasEnderecos}"
    correspondencia = fonteEnderecos.busca(criterio: filtroEnderecos,primeiro: true)
  }
  
  linha = [
    listaProprietarios: listaProprietarios,
    codigo: imovel.codigo,
    unidade: imovel.unidade,
    enderecoFormatado: imovel.enderecoFormatado,
    enderecoCorrespondencia: parametros?.enderecoCorrespondencia?.selecionado?.valor,
    dadosEnderecoCorrespondencia: correspondencia,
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
    ano: parametros?.anoCampo?.valor ?: maiorAno,
    espelhoGeoprocessamento: urlGeo
  ];
  imprimir "linha: " + linha.listaProprietarios
  fonte.inserirLinha(linha);
}

retornar fonte;