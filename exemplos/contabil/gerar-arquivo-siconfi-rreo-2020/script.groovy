exercicio = parametros.exercicio.valor;
codigoMunicipio = parametros.codigoMunicipio.valor;
bimestre = parametros.bimestre.valor;
habitantes = parametros.habitantes.selecionado.valor;
segregacao = parametros.segregacao.selecionado.valor;
resultadoPrimarioLDO = BigDecimal.valueOf(parametros?.resultadoPrimarioLDO?.valor?:0.00);
resultadoNominalLDO = BigDecimal.valueOf(parametros?.resultadoNominalLDO?.valor?:0.00);
valorRCLManual = BigDecimal.valueOf(parametros?.valorRCLManual?.valor?:0.00);
transfConsorcio = parametros.transfConsorcio.selecionado.valor;
percentulal_leiOrgan = parametros.percentulal_leiOrgan?.valor?:null;

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;
   
  
periodicidade = "B";
poder = "C";
listaEntidade = [];
listaFatos = [];
listaContexto = [];
mesFin = "";

//Busca todas as entidades
listaEntidade = [];
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "id > 0 ";

dadosEntidade = fonteEntidades.busca(campos:camposEntidades,
                                     criterio: criterioEntidades)

for(e in dadosEntidade){
  listaEntidade << e.id
}

entidade = listaEntidade.join(",");

if(mostraLog){ imprimir "entidade: $entidade" }


//Identifica datas de cada período

  switch(bimestre){
    case 1:
      dataInicial = exercicio+"-01-01"
        dataFinal = Datas.formatar(Datas.removeDias(Datas.data(exercicio,3,1), 1),'yyyy-MM-dd')
        mesFin = 2
        ultimoPeriodo = 'N'
    break;
    case 2:
      dataInicial = exercicio+"-03-01"
        dataFinal = exercicio+"-04-30"
        ultimoPeriodo = 'N'
        mesFin = 4  
    break;
    case 3:
      dataInicial = exercicio+"-05-01"
        dataFinal = exercicio+"-06-30"
        ultimoPeriodo = 'N'
        mesFin = 6
      break;
    case 4:
      dataInicial = exercicio+"-07-01"
        dataFinal = exercicio+"-08-31"
        ultimoPeriodo = 'N'
        mesFin = 8
      break;
    case 5:
      dataInicial = exercicio+"-09-01"
        dataFinal = exercicio+"-10-31"
        ultimoPeriodo = 'N'
        mesFin = 10
      break;
    default:
      dataInicial = exercicio+"-11-01"
        dataFinal = exercicio+"-12-31"
        ultimoPeriodo = 'S'
        mesFin = 12
      break;
  }

  if(mostraLog){
    imprimir "dataInicial: $dataInicial"
    imprimir "dataFinal: $dataFinal"
    imprimir "ultimoPeriodo: $ultimoPeriodo"
    imprimir "mesFin: $mesFin"
  }

//fim da definição dos períodos


  //Chamada do componete de Contextos
  componente = importar "componente_siconfi_rreo_contextos_2020";
    dadosContexto = componente.dadosContexto(exercicio: exercicio, periodicidade: periodicidade, bimestre: bimestre, ultimoPeriodo: ultimoPeriodo, habitantes: habitantes, mostraLog: mostraLog);
    listaContexto = dadosContexto
      if(mostraLog){ imprimir "Importado Contextos: componente_siconfi_rreo_contextos_2020" }
 
  //Chamada do componte do anexo 1
  componente = importar "componente_siconfi_rreo_anexo1_2020";
    dadosAnexo1 = componente.geraDadosAnexo1(exercicio: exercicio, poder: poder, periodicidade: periodicidade, bimestre: bimestre, entidade: entidade, ultimoPeriodo: ultimoPeriodo, mostraLog: mostraLog);
    listaFatos = dadosAnexo1
      if(mostraLog){ imprimir "Importado Anexo 01: componente_siconfi_rreo_anexo1_2020" }

  //Chamada do compoente do anexo 2 (para o anexo 2 o contexto vem junto com os fatos)
  componente = importar "componente_siconfi_rreo_anexo2_2020";
    dadosAnexo2 = componente.geraDadosAnexo2(exercicio: exercicio, poder: poder, periodicidade: periodicidade, bimestre: bimestre, entidade: entidade, ultimoPeriodo: ultimoPeriodo, mostraLog: mostraLog);
      dadosAnexo2.each{ a, b ->
         listaFatos += b.fatos
         listaContexto += b.contexto
      }
      if(mostraLog){ imprimir "Importado Anexo 02: componente_siconfi_rreo_anexo2_2020" }



if((habitantes == 'superior50') || (ultimoPeriodo == 'S') || (habitantes == 'inferior50' && bimestre == 3)){

  //Chamada do componte do anexo 3
  componente = importar "componente_siconfi_rreo_anexo3_2020";
    dadosAnexo3 = componente.dadosAnexo3RREO(pExercicio: exercicio, pMes: mesFin, mostraLog: mostraLog);
    listaFatos += dadosAnexo3
      if(mostraLog){ imprimir "Importado Anexo 03: componente_siconfi_rreo_anexo3_2020" }

  //Chamada do componte do anexo 4
  componente = importar "componente_siconfi_rreo_anexo4_2020";
    dadosAnexo4 = componente.dadosAnexo4RREOSiconfi(exercicio: exercicio, periodicidade: periodicidade, bimestre: bimestre, entidade: entidade, segregacao: segregacao, mostraLog: mostraLog);
    listaFatos += dadosAnexo4
      if(mostraLog){ imprimir "Importado Anexo 04: componente_siconfi_rreo_anexo4_2020" }

  //Chamada do componte do anexo 6
  componente = importar "componente_siconfi_rreo_anexo6_2020";
    dadosAnexo6 = componente.dadosAnexo6RREO(exercicio: exercicio, mesFin: mesFin.toString(), resultadoPrimarioLDO: resultadoPrimarioLDO, resultadoNominalLDO: resultadoNominalLDO, mostraLog: mostraLog);
    listaFatos += dadosAnexo6
      if(mostraLog){ imprimir "Importado Anexo 06: componente_siconfi_rreo_anexo6_2020" }

  //Chamada do componte do anexo 7
  componente = importar "componente_siconfi_rreo_anexo7_2020";
    dadosAnexo7 = componente.dadosAnexo7RREO(exercicio: exercicio, mesFin: mesFin, entidade: entidade, poder: poder, mostraLog: mostraLog);//criar parâmetro para a meta do resultado primário no último bimestre
    listaFatos += dadosAnexo7
      if(mostraLog){ imprimir "Importado Anexo 07: componente_siconfi_rreo_anexo7_2020" }

}


if(ultimoPeriodo == 'S'){

  //Chamada do componte do anexo 9
    componente = importar "componente_siconfi_rreo_anexo9_2020";
      dadosAnexo9 = componente.geraDadosAnexo9(exercicio: exercicio, bimestre: bimestre, entidade: entidade, mostraLog: mostraLog);//criar parâmetro para a meta do resultado primário no último bimestre
      listaFatos += dadosAnexo9
      if(mostraLog){ imprimir "Importado Anexo 09: componente_siconfi_rreo_anexo9_2020" }

    // DADOS DO ANEXO 10 - Demonstrativo da Projeção Atuarial do Regime Próprio de Previdência dos Servidores
    componenteAnexo10 = importar "componente_siconfi_rreo_anexo10_2020";
      dadosAnexo10 = componenteAnexo10.geraDadosAnexo10(exercicioAno: exercicio, segregacao: segregacao, assinatura: null, mostraLog: mostraLog);
      listaFatos += dadosAnexo10
        if(mostraLog){ imprimir "Importado Anexo 10: componente_siconfi_rreo_anexo10_2020" }

    //Chamada do componte do anexo 11
    componente = importar "componente_siconfi_rreo_anexo11_2020";
      dadosAnexo11 = componente.geraDadosAnexo11(exercicio: exercicio, entidade: entidade, periodicidade: periodicidade, bimestre: bimestre, valorRCLManual: valorRCLManual, mostraLog: mostraLog);//criar parâmetro para a meta do resultado primário no último bimestre
      listaFatos += dadosAnexo11
        if(mostraLog){ imprimir "Importado Anexo 11: componente_siconfi_rreo_anexo11_2020" }

}


if((habitantes == 'superior50') || (ultimoPeriodo == 'S') || (habitantes == 'inferior50' && bimestre == 3)){

  //Chamada do componente do anexo 14
  componente = importar "componente_siconfi_rreo_anexo14_2020";
    dadosAnexo14 = componente.geraDadosAnexo14(exercicio: exercicio, periodicidade: periodicidade, bimestre: bimestre, mesFin: mesFin, entidade: entidade, ultimoPeriodo: ultimoPeriodo, resultadoPrimarioLDO: resultadoPrimarioLDO, resultadoNominalLDO: resultadoNominalLDO, segregacao: segregacao, transfConsorcio: transfConsorcio, percentulal_leiOrgan: percentulal_leiOrgan, mostraLog: mostraLog);//criar parâmetro para a meta do resultado primário no último bimestre
    listaFatos += dadosAnexo14
      if(mostraLog){ imprimir "Importado Anexo 14: componente_siconfi_rreo_anexo14_2020" }

}



//GERAÇÃO DO XML

//Cabeçalho do Arquivo
xml = Arquivo.novo('instancia_RREO.xml', 'xml', [indentar:'S'])
xml.escreverInicioDocumento("UTF-8")
xml.escreverInicioElemento('xbrli:xbrl')

  xml.escreverAtributo('xmlns:iso4217', 'http://www.xbrl.org/2003/iso4217')
  xml.escreverAtributo('xmlns:link', 'http://www.xbrl.org/2003/linkbase')
  xml.escreverAtributo('xmlns:siconfi-cor', 'http://fazenda.gov.br/siconfi/cor/ic/siconfi-cor_2019-12-31')
  xml.escreverAtributo('xmlns:siconfi-dim', 'http://fazenda.gov.br/siconfi/cor/dim/siconfi-dim_2019-12-31')
  xml.escreverAtributo('xmlns:xbrldi', 'http://xbrl.org/2006/xbrldi')
  xml.escreverAtributo('xmlns:xbrli', 'http://www.xbrl.org/2003/instance')
  xml.escreverAtributo('xmlns:xlink', 'http://www.w3.org/1999/xlink')
  xml.escreverAtributo('xmlns:xsi', 'http://www.w3.org/2001/XMLSchema-instance')
  xml.escreverAtributo('xsi:schemaLocation', 'http://xbrl.org/2006/xbrldi http://www.xbrl.org/2006/xbrldi-2006.xsd')
  xml.escreverInicioElemento('link:schemaRef')

//Entry Point
if((habitantes == "inferior50") && (ultimoPeriodo == "N") && (bimestre != 3)) {
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipiossemestral/siconfi-rreo-municipiossemestral_2019-12-31.xsd')
}

if((habitantes == "inferior50") && (bimestre == 3)) {
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipiossemestral/siconfi-rreo-municipiossemestral_mp_2019-12-31.xsd')
}

if((habitantes == "inferior50") && (ultimoPeriodo == "S")) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipiossemestral/siconfi-rreo-municipiossemestral_fp_2019-12-31.xsd')
}

if((habitantes == "superior50") && (ultimoPeriodo == "N")) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipios/siconfi-rreo-municipios_2019-12-31.xsd')
}

if((habitantes == "superior50") && (ultimoPeriodo == "S")) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipios/siconfi-rreo-municipios_fp_2019-12-31.xsd')
}


xml.escreverAtributo('xlink:type', 'simple')
xml.escreverFimElemento()


//Geração xml dos contextos
for(contexto in listaContexto){
     
  xml.escreverInicioElemento('xbrli:context')
    xml.escreverAtributo('id', contexto.idContexto)
    xml.escreverInicioElemento('xbrli:entity')
      xml.escreverInicioElemento('xbrli:identifier')
        xml.escreverAtributo('scheme', 'siconfi.tesouro.gov.br')
        xml.escreverTexto(codigoMunicipio)
      xml.escreverFimElemento()
      xml.escreverInicioElemento('xbrli:segment')
        xml.escreverInicioElemento('xbrldi:explicitMember')
          xml.escreverAtributo('dimension',contexto.dimension)
          xml.escreverTexto(contexto.label)
          xml.escreverFimElemento()
  if((contexto.dimension2 != nulo && contexto.dimension2 != " ") && (contexto.label2 != nulo)){
          xml.escreverInicioElemento('xbrldi:explicitMember')
            xml.escreverAtributo('dimension',contexto.dimension2)
          xml.escreverTexto(contexto.label2) 
          xml.escreverFimElemento()
  }
        xml.escreverFimElemento()
    xml.escreverFimElemento()
    xml.escreverInicioElemento('xbrli:period')
      if(contexto.period != 0){
      xml.escreverInicioElemento('xbrli:startDate')
        xml.escreverTexto(dataInicial)
      xml.escreverFimElemento()
      xml.escreverInicioElemento('xbrli:endDate')
        xml.escreverTexto(dataFinal)
      xml.escreverFimElemento()
        }else{
          xml.escreverInicioElemento('xbrli:instant')
        xml.escreverTexto(dataFinal)
      xml.escreverFimElemento()
        }
      xml.escreverFimElemento()
  xml.escreverFimElemento()

}

//Geraração da tags BRL e UNIT
xml.escreverInicioElemento('xbrli:unit')
  xml.escreverAtributo('id', 'BRL')
  xml.escreverInicioElemento('xbrli:measure')
    xml.escreverTexto('iso4217:BRL')
  xml.escreverFimElemento()
xml.escreverFimElemento()

//Geração xml dos fatos
for(fatos in listaFatos){
  
  //imprimir "fatos: $fatos"

  if((fatos.anexo == "an2" && fatos.valor != 0) || (fatos.anexo != "an2" && fatos.valor != nulo)){
  xml.escreverInicioElemento(fatos.fato)
    xml.escreverAtributo('contextRef', fatos.contexto)
    xml.escreverAtributo('decimals', '2')
    xml.escreverAtributo('unitRef', 'BRL')
      xml.escreverTexto(Numeros.arredonda(fatos.valor,2)+'') 
  xml.escreverFimElemento()
  }

}

xml.escreverFimElemento()
xml.escreverFimDocumento()

Resultado.arquivo(xml)

