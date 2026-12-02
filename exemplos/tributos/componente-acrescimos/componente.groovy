fonteAcrescimos = Dados.tributos.v2;
MAX = 100;
  
calcular = { tipo, listaIds, dataBase = Datas.hoje() ->
  calculados = [];
  idsAcumulados = [];
  listaIds.eachWithIndex { id, index ->
    idsAcumulados << id;
    se((index > 0 && index % MAX == 0) || id == listaIds.last()) {
      idsString = idsAcumulados.join('-');
      idsAcumulados = [];
      params = [:];
      params[tipo] = idsString;
      params['dataBase'] = dataBase?:Datas.hoje();
      lote = fonteAcrescimos['acrescimos.'+tipo].calcula(parametros: params).collect{ item -> item };
      calculados = calculados + lote;
    }
  }
  retornar calculados;
}

Scripts.exportar(calcular: calcular);