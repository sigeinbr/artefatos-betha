acrescimos = importar "acrescimos";
montarfiltros = importar "montarfiltros";

FONTE = Dados.tributos.v2;

/*filtro = "ano > 0";*/
filtro = '';

se (parametros.creditoTributario?.valor != nulo) {
    se (filtro != '') {
        filtro += ' and ';
    }
    filtro += " creditoTributario.id = $parametros.creditoTributario.valor";
}

se (parametros.ano?.valor != nulo) {
    se (filtro != '') {
        filtro += ' and ';
    }
    filtro += " (ano = $parametros.ano.valor or anoComposicao = $parametros.ano.valor)";
}

se (parametros.dataVencimentoInicial?.valor != nulo && parametros.dataVencimentoFinal?.valor != nulo) {
    se (filtro != '') {
        filtro += ' and ';
    }
    dataInicial = parametros.dataVencimentoInicial.valor;
    dataFinal = parametros.dataVencimentoFinal.valor;

    diaInicial = Datas.dia(dataInicial);
    mesInicial = Datas.mes(dataInicial);

    se (Caracteres.tamanho(diaInicial + '') == 1) {
        diaInicial = '0' + diaInicial;
    }
    se (Caracteres.tamanho(mesInicial + '') == 1) {
        mesInicial = '0' + mesInicial;
    }

    diaFinal = Datas.dia(dataFinal);
    mesFinal = Datas.mes(dataFinal);

    se (Caracteres.tamanho(diaFinal + '') == 1) {
        diaFinal = '0' + diaFinal;
    }
    se (Caracteres.tamanho(mesFinal + '') == 1) {
        mesFinal = '0' + mesFinal;
    }

    dataInicialStr = Datas.ano(dataInicial) + '-' + mesInicial + '-' + diaInicial;
    dataFinalStr = Datas.ano(dataFinal) + '-' + mesFinal + '-' + diaFinal;
    filtro += " dataVencimento >= " + dataInicialStr + " and dataVencimento <= " + dataFinalStr;
}

esquema = [
        idReduzidoContribuinte : Esquema.inteiro,
        nomeContribuinte       : Esquema.caracter,
        cpfCnpjContribuinte    : Esquema.caracter,
        valorDebitos           : Esquema.numero,
        valorDividas           : Esquema.numero,
        valorParcelamentos     : Esquema.numero,
        valorTotal             : Esquema.numero,
        valorTotalTaxa         : Esquema.numero,
        economico              : Esquema.objeto([
            idEconomico: Esquema.inteiro
        ])
];
fonte = Dados.dinamico.v2.novo(esquema);

criterioContribuinte = '';
se (parametros.contribuinte?.valor != nulo) {
    criterioContribuinte = " and contribuinte.id = $parametros.contribuinte.valor";
}
criterioS = 'optanteSimplesNacional = "SIM"' + criterioContribuinte
criterio = montarfiltros.juntar([filtro, criterioS]);
imprimir "criterio: " + criterio;

dataBase = Datas.hoje();
se (parametros.dataBase?.valor != nulo) {
    dataBase = parametros.dataBase.valor;
}

calcularValores = {criterio -> 
  dados = FONTE.maioresDevedores.busca(criterio: criterio);
  percorrer(dados) { dado ->
  
      valorDebitos = 0;
      se (dado.idsDebitos != nulo && !Caracteres.vazio(dado.idsDebitos)) {
          idsDebitos = dado.idsDebitos.split(",").collect { idDebito -> idDebito };
          acrescimosDebitos = acrescimos.calcular('debitos', idsDebitos, dataBase);
          valorDebitos = acrescimosDebitos.sum { debito -> debito.valor - debito.desconto - debito.valorBeneficio + debito.correcao + debito.juro + debito.multa };
      }
  
      valorDividas = 0;
      se (dado.idsDividas != nulo && !Caracteres.vazio(dado.idsDividas)) {
          idsDividas = dado.idsDividas.split(",").collect { idDivida -> idDivida };
          acrescimosDividas = acrescimos.calcular('dividas', idsDividas, dataBase);
          valorDividas = acrescimosDividas.sum { divida -> divida.valor + divida.correcao + divida.juro + divida.multa - divida.valorRemissao - divida.valorAnistiaTributo - divida.valorAnistiaCorrecao - divida.valorAnistiaJuro - divida.valorAnistiaMulta };
      }
  
      valorParcelamentos = 0;
      se (dado.idsParcelamentos != nulo && !Caracteres.vazio(dado.idsParcelamentos)) {
          idsParcelamentos = dado.idsParcelamentos.split(",").collect { idParcelamento -> idParcelamento };
          idsParcelamentos = idsParcelamentos.groupBy { item -> item }.collect { item, itens -> item };
          acrescimosParcelamentos = acrescimos.calcular('parcelamentos', idsParcelamentos, dataBase);
          
          se (parametros.dataVencimentoInicial?.valor != nulo && parametros.dataVencimentoFinal?.valor != nulo) {
              acrescimosParcelamentos = acrescimosParcelamentos.findAll { item ->
                  (Datas.diferencaDias(parametros.dataVencimentoInicial.valor, item.dataVencimento) >= 0 && Datas.diferencaDias(item.dataVencimento, parametros.dataVencimentoFinal.valor) >= 0)
              }
          }
  
          imprimir acrescimosParcelamentos;
  
          valorParcelamentos = acrescimosParcelamentos.sum { parcela -> parcela.valor - parcela.desconto + parcela.taxas + parcela.correcaoPreFixada + parcela.juroDeFinanciamento + parcela.correcao + parcela.juro + parcela.multa };
      }
  
      se (valorDebitos == nulo) {
          valorDebitos = 0;
      }
      se (valorDividas == nulo) {
          valorDividas = 0;
      }
      se (valorParcelamentos == nulo) {
          valorParcelamentos = 0;
      }
  
      valorTotal = valorDebitos + valorDividas + valorParcelamentos;
  
      economicos = FONTE.economicos.busca(criterio: 'contribuinte.id = ' + dado.contribuinte.id).collect { item -> item };
      economico = nulo;
      percorrer(economicos) { eco ->
          economicos = [
            idEconomico: eco.codigo
          ];
          economico = economicos
      }
  
      se (valorTotal > 0) {
          linha = [
              idReduzidoContribuinte : dado.contribuinte.codigo,
              nomeContribuinte       : dado.contribuinte.nome,
              cpfCnpjContribuinte    : dado.contribuinte.cpfCnpj,
              valorDebitos           : valorDebitos,
              valorDividas           : valorDividas,
              valorParcelamentos     : valorParcelamentos,
              valorTotal             : valorTotal,
              economico              : economico
          ];
          output << linha;
      }
  
  }

}

output = [];

if (filtro == '') {
  filtroContribuintes = "optanteSimplesNacional = 'SIM'"
  dadosContribuintes = FONTE.contribuintes.busca(criterio: filtroContribuintes,campos: "id")
  percorrer (dadosContribuintes) { itemContribuintes ->
  		calcularValores( "contribuinte.id = $itemContribuintes.id")
  }
} else {
	calcularValores(criterio)
}

output = output.sort { it -> it.valorTotal }.reverse ();

percorrer(output) { linha ->
    imprimir linha;
    fonte.inserirLinha(linha);
}

retornar fonte;