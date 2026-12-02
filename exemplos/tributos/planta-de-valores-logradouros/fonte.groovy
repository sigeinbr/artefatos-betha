esquema = [
  codigoRua: Esquema.caracter,
  nomeRua: Esquema.caracter,
  codigoBairro: Esquema.caracter,
  nomeBairro: Esquema.caracter,
  secao: Esquema.caracter,  
  ano: Esquema.caracter,
  valor: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

p_planta = parametros.planta.selecionado.valor;
dadosLogradouros = Dados.tributos.v2.logradouros.busca(campos: "id")

percorrer (dadosLogradouros) { i ->
  
  planta = Dados.tributos.v2.plantaValores.busca(criterio: "logradouro.id = $i.id",campos: "logradouro(codigo, tipoLogradouroDescricao, nome), bairro(codigo, nome), secao(nroSecao), ano, vlMetroQuadrado",ordenacao: "ano desc",primeiro:true)
  
  se(p_planta=='SIM'){  
    se(planta.size()>0){ 
      fonte.inserirLinha(
        codigoRua: "$planta.logradouro.codigo",
        nomeRua: "$planta.logradouro.tipoLogradouroDescricao $planta.logradouro.nome",
        codigoBairro: "$planta.bairro.codigo",
        nomeBairro: "$planta.bairro.nome",
        secao: "$planta.secao.nroSecao",
        ano: "$planta.ano",
        valor: planta.vlMetroQuadrado
      )     
    }
    
  }senao{    
    se(planta.size()<=0){     
      fonte.inserirLinha(
        codigoRua: "$i.codigo",
        nomeRua: "$i.tipoLogradouroDescricao $i.nome",
        codigoBairro: "$i.bairros.codigo",
        nomeBairro: "$i.bairros.nome",
        secao: " ",
        ano: " ",
        valor: 0
      )
    }
  }
}
retornar fonte;