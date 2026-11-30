competenciaInicial = parametros.competenciaInicial.valor
competenciaFinal = parametros.competenciaFinal.valor

esquema = [
  vigencia: Esquema.caracter,
  salarioMinimo: Esquema.numero,
  valorMinimoIRRF: Esquema.numero,
  descontoPorDependente: Esquema.numero,
  pisoSalarial: Esquema.numero,
  minimoPrevidenciaEstatutario: Esquema.numero,
  maximoPrevidenciaEstatutario: Esquema.numero,
  tetoSalarial: Esquema.numero,
  sestAutonomo: Esquema.numero,
  senatAutonomo: Esquema.numero,
  numeroAto: Esquema.caracter,
  descricaoAto: Esquema.caracter,
  
  tabelaINSS: Esquema.lista(Esquema.objeto([
    codigo:Esquema.numero,
    faixa: Esquema.numero,
    taxa: Esquema.numero,
    ])),
  
  tabelaIRRF: Esquema.lista(Esquema.objeto([
    codigo:Esquema.numero,
    faixa: Esquema.numero,
    taxa: Esquema.numero,
    deducao: Esquema.numero
    ])),
  
  tabelaSalarioFamilia: Esquema.lista(Esquema.objeto([
    codigo:Esquema.numero,
    tipo:Esquema.caracter,
    faixa: Esquema.numero,
    taxa: Esquema.numero,
    ])),
  
  tabelaPrevidenciaMunicipal: Esquema.lista(Esquema.objeto([
    codigo:Esquema.numero,
    faixa: Esquema.numero,
    taxa: Esquema.numero,
    ])),
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteManutencaoEstabelecimento = Dados.pessoal.v2.manutencaoEstabelecimento;
filtroManutencaoEstabelecimento = "inicioVigencia >= '$competenciaInicial' and inicioVigencia <= '$competenciaFinal'"
dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(criterio: filtroManutencaoEstabelecimento,campos: "salarioMinimo, encargosIrrf(tabelaProgressiva(id, valorInicial, aliquota, deducao), minimoIrrfDarf, deducaoPorDependente), encargosSalarioFamilia(tabelaProgressivaSegurado(id, valorInicial, aliquota), id, idadeMaximaGeral, idadeMaximaCurso, idadeMaximaDeficiente, tipoPagamentoInvalidez), pisoSalarial, encargosFundoPrevidencias(minimo, maximo, tabelaContribuicaoSegurado(id, valorInicial, aliquota), id(tipo, configuracaoEncargosSociaisId), tipoPrevidencia, indiceAporteContribuicaoEntidade, taxaAdministrativaContribuicaoEntidade, fundoContribuicaoEntidade), previdencias(minimo, maximo, tabelaContribuicaoSegurado(id, valorInicial, aliquota), tipoPrevidencia, fundoContribuicaoEntidade, taxaAdministrativaContribuicaoEntidade, indiceAporteContribuicaoEntidade), tetoSalarial, encargosGeral(percentualSestAutonomo, percentualSenatAutonomo), ato(numeroOficial, descricao), inicioVigencia, entidade, encargosRgps(tabelaContribuicaoSegurado(id, valorInicial, aliquota), id), encargosFgts(multaFgts, codigoFgts, agencia(nome), banco(nome))",ordenacao: "inicioVigencia asc")


percorrer (dadosManutencaoEstabelecimento) { m ->
  imprimir m
  tabelaINSS = []
  tabelaIRRF = []
  tabelaSalarioFamilia = []
  tabelaPrevidenciaMunicipal = []
  
  previdenciaMunicipal = m.encargosFundoPrevidencias.find{s -> s.tipoPrevidencia == "PREVIDENCIA_PROPRIA"}
  
  //TABELA INSS
  dadosINSS = m.encargosRgps.tabelaContribuicaoSegurado.sort{s -> s.valorInicial}.collect()
  imprimir "dadosINSS ordenada: $dadosINSS"
  percorrer(dadosINSS){ d ->
    tabelaINSS << [
      codigo: d.id,
      faixa: d.valorInicial,
      taxa: d.aliquota
    ]
  }
  
  //TABELA IRRF
  dadosIRRF = m.encargosIrrf.tabelaProgressiva.sort{s -> s.valorInicial}.collect()
  percorrer(dadosIRRF){ d -> 
    tabelaIRRF << [
      codigo: d.id,
      faixa: d.valorInicial,
      taxa: d.aliquota,
      deducao: d.deducao
    ]
  }
  //TABELA SALARIO FAMILIA
  percorrer(m.encargosSalarioFamilia){ sf -> 
    tipo = ""
    if(sf.idadeMaximaGeral == 14){
      tipo = "CELETISTA"
    }else if(sf.idadeMaximaGeral == 18){
      tipo = "ESTATUTARIO"
    } else{
      tipo = "ESPECIAL"
    }
    percorrer(sf.tabelaProgressivaSegurado){ d ->
      imprimir "salario fam: $d"
      tabelaSalarioFamilia << [
        tipo: tipo,
        codigo: d.id,
        faixa: d.valorInicial,
        taxa: d.aliquota
      ]
    }
  }
  //TABELA RPPS
  dadosFundoPrevidencia = m.encargosFundoPrevidencias.tabelaContribuicaoSegurado.sort{ s -> s.valorInicial}
  percorrer(dadosFundoPrevidencia){ fp ->
    percorrer(fp){ d ->
      tabelaPrevidenciaMunicipal << [
        codigo: d.id,
        faixa: d.valorInicial,
        taxa: d.aliquota
      ]
    }
  }
  
  
  registro = [
    vigencia: m.inicioVigencia.toString(),
    salarioMinimo: m.salarioMinimo,
    valorMinimoIRRF: m.encargosIrrf.minimoIrrfDarf,
    descontoPorDependente: m.encargosIrrf.deducaoPorDependente,
    pisoSalarial: m.pisoSalarial,
    minimoPrevidenciaEstatutario: previdenciaMunicipal.minimo,
    maximoPrevidenciaEstatutario: previdenciaMunicipal.maximo,
    tetoSalarial: m.tetoSalarial,
    sestAutonomo: m.encargosGeral.percentualSestAutonomo,
    senatAutonomo: m.encargosGeral.percentualSenatAutonomo,
    numeroAto: m.ato.numeroOficial,
    descricaoAto: m.ato.descricao,
    tabelaINSS: tabelaINSS,
    tabelaIRRF: tabelaIRRF,
    tabelaSalarioFamilia: tabelaSalarioFamilia,
    tabelaPrevidenciaMunicipal: tabelaPrevidenciaMunicipal
  ]
  imprimir "Registro: $registro"
  fonte.inserirLinha(registro)
}

retornar fonte