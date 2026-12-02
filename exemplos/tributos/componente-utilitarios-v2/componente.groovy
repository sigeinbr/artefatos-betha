fonteTributos = Dados.tributos.v2; // PROD
//fonteTributos = Dados.tributosRelease.v2; // TEST

camposAdicionaisImovel = { pImovel ->
  params = [idImovel: pImovel];
  
  retornoCamposAdicionais = fonteTributos.imovel.camposAdicionais.busca(parametros: params)
  
  mapCamposAdicionais = [:]
  retornoCamposAdicionais.each{ camposAdicionais ->
    chave = camposAdicionais.campoAdicional.titulo
    mapCamposAdicionais[chave] = camposAdicionais
  }   
  retornar mapCamposAdicionais
}

//********** camposAdicionaisObra **********
camposAdicionaisObra = { pObra ->
  params = [idObra: pObra];
  
  retornoCamposAdicionais = fonteTributos.obra.camposAdicionais.busca(parametros: params)
  
  mapCamposAdicionais = [:]
  retornoCamposAdicionais.each{ camposAdicionais ->
    chave = camposAdicionais.campoAdicional.titulo
    mapCamposAdicionais[chave] = camposAdicionais
  }
  retornar mapCamposAdicionais
}
//********** formatacaoCpfCnpj **********
formatacaoCpfCnpj = { campo ->
  campoFormatado = "";
  if (campo.tamanho() == 14){
    campoFormatado = campo.subTexto(0,2) + ".";
    campoFormatado += campo.subTexto(2,3) + ".";
    campoFormatado += campo.subTexto(5,3) + "/";
    campoFormatado += campo.subTexto(8,4) + "-";
    campoFormatado += campo.subTexto(12,2);
  } else {
    campoFormatado = campo.subTexto(0,3) + ".";
    campoFormatado += campo.subTexto(3,3) + ".";
    campoFormatado += campo.subTexto(6,3) + "-";
    campoFormatado += campo.subTexto(9,2);
  }
  retornar campoFormatado
}
//********** camposAdicionaisEconomico **********
camposAdicionaisEconomico = { pEco, pDta ->
  params = [idEconomico: pEco];
  
  filtroCamposAdicionais = "dtBase <= ${pDta}";
  retornoCamposAdicionais = fonteTributos.economico.camposAdicionais.busca(criterio: filtroCamposAdicionais, parametros: params, ordenacao: "dtBase desc")
  
  mapCamposAdicionais = []
  retornoCamposAdicionais.each{ itemCamposAdicionais ->
    contains = mapCamposAdicionais.any { other -> 
    	other.campo == itemCamposAdicionais.campoAdicional.titulo
    } 
    if(!contains) {
      opcoes = itemCamposAdicionais.opcoes ;
      areaTexto = itemCamposAdicionais.areaTexto ;
      dhCampo =  itemCamposAdicionais.dhCampo ;
      //formatação da hora
      se (Datas.hora(dhCampo) < 10) { campohr = '0'+ Datas.hora(dhCampo); } senao {campohr = Datas.hora(dhCampo) }
      campohr += ':';
      se (Datas.minuto(dhCampo) < 10) { campohr += '0'+ Datas.minuto(dhCampo); } senao {campohr += Datas.minuto(dhCampo) }
      campohr += ':';
      se (Datas.segundo(dhCampo) < 10) { campohr += '0'+ Datas.segundo(dhCampo); } senao {campohr += Datas.segundo(dhCampo) }
      texto = itemCamposAdicionais.texto ;
      vlCampo =  itemCamposAdicionais.vlCampo ;
      tipo =  itemCamposAdicionais.campoAdicional.tipo.valor;
      chave = itemCamposAdicionais.campoAdicional.titulo
      switch(tipo){
        case ('DATA'):
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor: Datas.formatar(dhCampo, "dd/MM/yyyy")];
          break  
        case ('HORA'):
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor: campohr];
          break  
        case ('DATAHORA'):
          campodthr = Datas.formatar(dhCampo, "dd/MM/yyyy") +' '+ campohr;
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor:campodthr];
          break  
        case ('TEXTO'):
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor:texto];
          break  
        case ('TELEFONE'):
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor:texto];
          break  
        case ('EMAIL'):
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor:texto];
          break  
        case ('CPF'):
          campoCpf = Caracteres.subTexto(texto, 0, 3) + '.' + Caracteres.subTexto(texto, 3, 3) + '.' + Caracteres.subTexto(texto, 6, 3) + '-' + Caracteres.subTexto(texto, 9, 2);
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor:campoCpf];
          break  
        case ('CNPJ'):
          campoCnpj = Caracteres.subTexto(texto, 0, 2) + '.' + Caracteres.subTexto(texto, 2, 3) + '.' + Caracteres.subTexto(texto, 5, 3) + '/' + Caracteres.subTexto(texto, 8, 4)  + '-' + Caracteres.subTexto(texto, 12, 2);
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor:campoCnpj];
          break  
        case ('AREA_TEXTO'):
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor: areaTexto];
          break  
        case ('NUMERICO'): 
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor: vlCampo];
          break  
        case ('MULTIPLA_SELECAO'):
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor:opcoes];
          break  
        case ('LISTA_SELECAO'):
          mapCamposAdicionais << [campo:itemCamposAdicionais.campoAdicional.titulo, valor:opcoes];
          break
      }
    }
  }
  
  listCamposAdicionais = [];
  percorrer (mapCamposAdicionais)  { item ->
    listCamposAdicionais << [chave:item.campo +': '+ item.valor];
  }
  retornar listCamposAdicionais
}


//********** formatarTel **********
formatarTel = { campo ->                      
  campoFormatado = ""; 
  if (campo) {
    if(campo.tamanho() == 11){              
      campoFormatado = campo.subTexto(0,0) + "(";  
      campoFormatado += campo.subTexto(0,2) + ")";
      campoFormatado += campo.subTexto(2,5) + "-";  
      campoFormatado += campo.subTexto(7,4); 
    }else {
      campoFormatado = campo.subTexto(0,0) + "(";  
      campoFormatado += campo.subTexto(0,2) + ")";
      campoFormatado += campo.subTexto(2,4) + "-";  
      campoFormatado += campo.subTexto(6,4);  
    }
  }
  retornar campoFormatado
}

//***** formatação da inscrição imobiliaria *****
formataInscricao = {unidade,campo1,campo2,campo3,campo4,campo5 ->
campoFormatado = ""; 
unidade = unidade.toString();
if(unidade.length()==2){
  unidade = 0+unidade
}else if(unidade.length()==1){
  unidade = "00"+unidade  
}else if(unidade.length()==3){
 unidade = unidade 
}
  
var = [];
inscricaoImobiliaria = ["$campo1","$campo2","$campo3","$campo4","$campo5","$unidade"];
percorrer(inscricaoImobiliaria){
  var<<item 
}
  campoFormatado = var.join('.');
  retornar campoFormatado
}

//*********** parseBigDecimal **********
def parseBigDecimal = { value ->
  if (value.toString().trim() == '') return 0.00
  def valor = value.toString().toBigDecimal()
  def valorString = valor.toString()
  if ( valorString.length() < 3 ) return valor
  if ( valorString.indexOf('.') < 0 && valorString.indexOf(',')  ){
    valor = valorString.substring(0, valorString.length() - 2 ) + '.' + valorString.substring(valorString.length() - 2, valorString.length() )
  }
  return  valor.toBigDecimal()
}
//----------------------------------

Scripts.exportar(
  camposAdicionaisImovel : camposAdicionaisImovel,
  camposAdicionaisEconomico : camposAdicionaisEconomico,
  formatacaoCpfCnpj      : formatacaoCpfCnpj,
  camposAdicionaisObra   : camposAdicionaisObra,
  formatarTel            : formatarTel,
  formataInscricao       : formataInscricao,
  parseBigDecimal        : parseBigDecimal
);
//+++++++++++++++++(º.º)+++++++++++++++++++++++++