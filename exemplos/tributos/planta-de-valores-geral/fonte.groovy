esquema = [
  ano: Esquema.caracter,
  logradouro: Esquema.caracter,
  bairro: Esquema.caracter,
  secao: Esquema.caracter,
  distrito: Esquema.caracter,
  face: Esquema.caracter,
  valorM2: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);
lista = []

pAno = parametros.ano.valor;
criterio = "ano <= $pAno"
pLogradouro = parametros?.logradouro?.valor?:nulo;
se(pLogradouro?:nulo){criterio += " and logradouro.id = $pLogradouro"}

se(parametros.recentes.selecionado.valor == 'SIM'){  
  plantas = Dados.tributos.v2.plantaValores.busca(criterio: criterio, ordenacao: "ano desc")
  percorrer (plantas) { p -> 
    //chave de verificação, para pegar o ultimo de cada ano de cada secao
    chave = "$p.bairro.id - $p.logradouro.id - $p.distrito.id - $p.secao.id - $p.face.id"
    //verifica se ja existe ano mais recente da chave
    se(!(chave in lista)){
      lista << "$p.bairro.id - $p.logradouro.id - $p.distrito.id - $p.secao.id - $p.face.id"
      //alimentando dados
      linha = [
        ano: p.ano,
        logradouro: "$p.logradouro.tipoLogradouroDescricao " + "$p.logradouro.nome",
        bairro: p.bairro?.nome?:"-",
        secao: p.secao?.nroSecao?:"-",
        distrito: p.distrito?.nome?:"-",
        face: p.face?.descricao?:"-",
        valorM2: p.vlMetroQuadrado? Numeros.arredonda(p.vlMetroQuadrado,4) : 0
      ];
      fonte.inserirLinha(linha)
      imprimir linha
    }
  }
}
se(parametros.recentes.selecionado.valor == 'NAO'){  
  plantas = Dados.tributos.v2.plantaValores.busca(criterio: criterio, ordenacao: "ano desc")
  percorrer (plantas) { p -> 
    linha = [
      ano: p.ano,
      logradouro: "$p.logradouro.tipoLogradouroDescricao " + "$p.logradouro.nome",
      bairro: p.bairro?.nome?:"-",
      secao: p.secao?.nroSecao?:"-",
      distrito: p.distrito?.nome?:"-",
      face: p.face?.descricao?:"-",
      valorM2: p.vlMetroQuadrado? Numeros.arredonda(p.vlMetroQuadrado,4) : 0
    ];
    fonte.inserirLinha(linha)
    imprimir linha
    
  }
}

retornar fonte