contribuinteFn = { params ->
  criterioContribuinte = "";
  se (params.contribuinteDe?.valor != nulo) {
	criterioContribuinte = "(contribuinte.codigo >= " + params.contribuinteDe?.valor;
  }
  se (params.contribuinteAte?.valor != nulo) {
    se (!criterioContribuinte.vazio()) {
      criterioContribuinte += " and ";
    } senao {
      criterioContribuinte += "(";
    }
    criterioContribuinte += "contribuinte.codigo <= " + params.contribuinteAte?.valor + ")";
  } senao {
    se (!criterioContribuinte.vazio()) {
      criterioContribuinte += ")"
    }
  }
  se (params.idContribuinte?.valor != nulo) {
    se (!criterioContribuinte.vazio()) {
      criterioContribuinte += " or ";
    }
    criterioContribuinte += "contribuinte.id in (" + params.idContribuinte?.valor + ")";
  }
  se (!criterioContribuinte.vazio()) {
    criterioContribuinte = "(" + criterioContribuinte + ")";
  }
  retornar criterioContribuinte;
}

imovelFn = { params ->
  criterioImovel = "";
  se (params.imovelDe?.valor != nulo) {
	criterioImovel = "(imovel.codigo >= " + params.imovelDe?.valor;
  }
  se (params.imovelAte?.valor != nulo) {
    se (!criterioImovel.vazio()) {
      criterioImovel += " and ";
    } senao {
      criterioImovel += "(";
    }
    criterioImovel += "imovel.codigo <= " + params.imovelAte?.valor + ")";
  } senao {
    se (!criterioImovel.vazio()) {
      criterioImovel += ")"
    }
  }
  se (params.idImovel?.valor != nulo) {
    se (!criterioImovel.vazio()) {
      criterioImovel += " or ";
    }
    criterioImovel += "imovel.id in (" + params.idImovel?.valor + ")";
  }
  se (!criterioImovel.vazio()) {
    criterioImovel = "(" + criterioImovel + ")";
  }
  retornar criterioImovel;
}

economicoFn = { params ->
  criterioEconomico = "";
  se (params.economicoDe?.valor != nulo) {
	criterioEconomico = "(economico.codigo >= " + params.economicoDe?.valor;
  }
  se (params.economicoAte?.valor != nulo) {
    se (!criterioEconomico.vazio()) {
      criterioEconomico += " and ";
    } senao {
      criterioEconomico += "(";
    }
    criterioEconomico += "economico.codigo <= " + params.economicoAte?.valor + ")";
  } senao {
    se (!criterioEconomico.vazio()) {
      criterioEconomico += ")"
    }
  }
  se (params.idEconomico?.valor != nulo) {
    se (!criterioEconomico.vazio()) {
      criterioEconomico += " or ";
    }
    criterioEconomico += "economico.id in (" + params.idEconomico?.valor + ")";
  }
  se (!criterioEconomico.vazio()) {
    criterioEconomico = "(" + criterioEconomico + ")";
  }
  retornar criterioEconomico;
}

receitaDiversaFn = { params ->
  criterioReceitaDiversa = "";
  se (params.receitaDiversaDe?.valor != nulo) {
	criterioReceitaDiversa = "(receitaDiversa.codigo >= " + params.receitaDiversaDe?.valor;
  }
  se (params.receitaDiversaAte?.valor != nulo) {
    se (!criterioReceitaDiversa.vazio()) {
      criterioReceitaDiversa += " and ";
    } senao {
      criterioReceitaDiversa += "(";
    }
    criterioReceitaDiversa += "receitaDiversa.codigo <= " + params.receitaDiversaAte?.valor + ")";
  } senao {
    se (!criterioReceitaDiversa.vazio()) {
      criterioReceitaDiversa += ")"
    }
  }
  se (params.idReceitaDiversa?.valor != nulo) {
    se (!criterioReceitaDiversa.vazio()) {
      criterioReceitaDiversa += " or ";
    }
    criterioReceitaDiversa += "receitaDiversa.id in (" + params.idReceitaDiversa?.valor + ")";
  }
  se (!criterioReceitaDiversa.vazio()) {
    criterioReceitaDiversa = "(" + criterioReceitaDiversa + ")";
  }
  retornar criterioReceitaDiversa;
}

transferenciaImovelFn = { params ->
  criterioTransferenciaImovel = "";
  se (params.transferenciaImovelDe?.valor != nulo) {
	criterioTransferenciaImovel = "(transferenciaImovel.codigo >= " + params.transferenciaImovelDe?.valor;
  }
  se (params.transferenciaImovelAte?.valor != nulo) {
    se (!criterioTransferenciaImovel.vazio()) {
      criterioTransferenciaImovel += " and ";
    } senao {
      criterioTransferenciaImovel += "(";
    }
    criterioTransferenciaImovel += "transferenciaImovel.codigo <= " + params.transferenciaImovelAte?.valor + ")";
  } senao {
    se (!criterioTransferenciaImovel.vazio()) {
      criterioTransferenciaImovel += ")"
    }
  }
  se (params.idTransferenciaImovel?.valor != nulo) {
    se (!criterioTransferenciaImovel.vazio()) {
      criterioTransferenciaImovel += " or ";
    }
    criterioTransferenciaImovel += "transferenciaImovel.id in (" + params.idTransferenciaImovel?.valor + ")";
  }
  se (!criterioTransferenciaImovel.vazio()) {
    criterioTransferenciaImovel = "(" + criterioTransferenciaImovel + ")";
  }
  retornar criterioTransferenciaImovel;
}

dataFn = { nomeFiltro, dataParam, deParam, ateParam ->
  criterioData = "";
  se (deParam?.valor != nulo) {
    dataDe = deParam?.valor;
    se (deParam?.valor instanceof Date) {
      dataDe = Datas.formatar(deParam?.valor, "yyyy-MM-dd");
    }
    criterioData = "(" + nomeFiltro + " >= '" + dataDe + "'";
  }
  se (ateParam?.valor != nulo) {
    dataAte = ateParam?.valor;
    se (ateParam?.valor instanceof Date) {
      dataAte = Datas.formatar(ateParam?.valor, "yyyy-MM-dd");
    }
    se (!criterioData.vazio()) {
      criterioData += " and ";
    } senao {
      criterioData += "(";
    }
    criterioData += nomeFiltro + " <= '" + dataAte + "')";
  } senao {
    se (!criterioData.vazio()) {
      criterioData += ")"
    }
  }
  se (dataParam?.valor != nulo) {
    dataValor = dataParam?.valor;
    se (dataParam?.valor instanceof Date) {
      dataValor = Datas.formatar(dataParam?.valor, "yyyy-MM-dd");
    }
    se (!criterioData.vazio()) {
      criterioData += " or ";
    }
    criterioData += nomeFiltro + " = '" + dataValor + "'";
  }
  se (!criterioData.vazio()) {
    criterioData = "(" + criterioData + ")";
  }
  retornar criterioData;
}

inteiroFn = { nomeFiltro, inteiroParam, deParam, ateParam ->
  criterioGenerico = "";
  se (deParam?.valor != nulo) {
	criterioGenerico = "(" + nomeFiltro + deParam?.valor;
  }
  se (ateParam?.valor != nulo) {
    se (!criterioGenerico.vazio()) {
      criterioGenerico += " and ";
    } senao {
      criterioGenerico += "(";
    }
    criterioGenerico += nomeFiltro + ateParam?.valor + ")";
  } senao {
    se (!criterioGenerico.vazio()) {
      criterioGenerico += ")"
    }
  }
  se (inteiroParam?.valor != nulo) {
    se (!criterioGenerico.vazio()) {
      criterioGenerico += " or ";
    }
    criterioGenerico += nomeFiltro + " in (" + inteiroParam?.valor + ")";
  }
  se (!criterioGenerico.vazio()) {
    criterioGenerico = "(" + criterioGenerico + ")";
  }
  retornar criterioGenerico;
}

listaDeOpcoesFn = { nomeFiltro, param ->
  filtro = "";
  se (param && param?.selecionado?.valor) {
    filtro = nomeFiltro + " = '" + param?.selecionado.valor + "'"
  }
  retornar filtro;
}

genericoFn = { nomeFiltro, idParam, deParam, ateParam ->
  criterioGenerico = "";
  se (deParam?.valor != nulo) {
	criterioGenerico = "(" + nomeFiltro + ".codigo >= " + deParam?.valor;
  }
  se (ateParam?.valor != nulo) {
    se (!criterioGenerico.vazio()) {
      criterioGenerico += " and ";
    } senao {
      criterioGenerico += "(";
    }
    criterioGenerico += nomeFiltro + ".codigo <= " + ateParam?.valor + ")";
  } senao {
    se (!criterioGenerico.vazio()) {
      criterioGenerico += ")"
    }
  }
  se (idParam?.valor != nulo) {
    se (!criterioGenerico.vazio()) {
      criterioGenerico += " or ";
    }
    criterioGenerico += nomeFiltro + ".id in (" + idParam?.valor + ")";
  }
  se (!criterioGenerico.vazio()) {
    criterioGenerico = "(" + criterioGenerico + ")";
  }
  retornar criterioGenerico;
}

juntarFn = { lista ->
  criterio = "";
  percorrer (lista) {
    se (!item.vazio()) {
      se (!criterio.vazio()) {
        criterio += " and ";
      }
      criterio += "(" + item + ")";
    }
  }
  retornar criterio;
}

Scripts.exportar(
  contribuinte: contribuinteFn, 
  imovel: imovelFn, 
  economico: economicoFn,
  receitaDiversa: receitaDiversaFn,
  transferenciaImovel: transferenciaImovelFn,
  data: dataFn,
  inteiro: inteiroFn,
  listaDeOpcoes: listaDeOpcoesFn,
  generico: genericoFn,
  juntar: juntarFn
);