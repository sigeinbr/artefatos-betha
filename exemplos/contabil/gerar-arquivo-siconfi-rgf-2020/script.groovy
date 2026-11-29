Exercicio = parametros.exercicio.valor;
CodigoMunicipio = parametros.codigoMunicipio.valor;
Poder = parametros?.poder?.selecionado?.valor?:null;
Periodicidade = parametros.periodicidade.selecionado.valor
Periodo = parametros.periodo.valor;
valorRCL = parametros.valorRcl.valor;
consConsorcio = parametros.transfConsorcio.selecionado.valor
listaEntidades = [];
listaEntidadesPoder = [];
ListaFatos = [];

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

//Identifica entidades
entidades = Dados.suite.licenciamento.v1.entidades;
camposEntidade = "natureza.id,id";

dadosEntidade = entidades.busca(campos: camposEntidade)

for(entidadeFonte in dadosEntidade){

  listaEntidades << entidadeFonte.id;//Todas as entidades

  if(Poder == "EXECUTIVO" && entidadeFonte.natureza.id != 1066){
    listaEntidadesPoder << entidadeFonte.id
  }
  if(Poder == "LEGISLATIVO" && entidadeFonte.natureza.id == 1066 ){
    listaEntidadesPoder << entidadeFonte.id
  }

}

if(Periodicidade == 'Q'){
  if(Periodo == 1){
      dataInicial = Exercicio+"-01-01"
      dataFinal =   Exercicio+"-04-30"
      mesFim = '4'
      mesFimAux = 4
      ultimoPeriodo = 'N'
    }else if(Periodo == 2){
              dataInicial = Exercicio+"-05-01"
              dataFinal =   Exercicio+"-08-31"
              mesFim = '8'
              mesFimAux = 8;
              ultimoPeriodo = 'N'
            }else{
              dataInicial = Exercicio+"-09-01"
              dataFinal =   Exercicio+"-12-31"
              mesFim = '12'
              mesFimAux = 12;
              ultimoPeriodo = 'S'
            }

}else if(Periodicidade == 'S'){
  if(Periodo == 1){
      dataInicial = Exercicio+"-01-01"
      dataFinal =   Exercicio+"-06-30"
      mesFim = '6'
      mesFimAux = 6;
      ultimoPeriodo = 'N'
    }else{
      dataInicial = Exercicio+"-07-01"
      dataFinal =   Exercicio+"-12-31"
      mesFim = '12'
      mesFimAux = 12;
      ultimoPeriodo = 'S'
    }
}

if(mostraLog){
  imprimir "dataInicial: $dataInicial"
  imprimir "dataFinal: $dataFinal"
  imprimir "mesFim: $mesFim"
  imprimir "mesFimAux: $mesFimAux"
  imprimir "ultimoPeriodo: $ultimoPeriodo"
}


//Chamada do componente dos contextos
componente = importar "componente_siconfi_rgf_contextos_2020";
dadosContexto = componente.listaContexto(Periodicidade: Periodicidade, Periodo: Periodo, Poder: Poder, ultimoPeriodo: ultimoPeriodo, mostraLog: mostraLog);
  if(mostraLog){ imprimir "Importado Contextos: componente_siconfi_rgf_contextos_2020" }

//Chamada do componente criado para o anexo 1 da RGF
componente = importar "componente_siconfi_rgf_anexo1_2020";
dadosAnexo1 = componente.geraDadosAnexo1(Exercicio: Exercicio, Periodicidade: Periodicidade, Periodo: Periodo, idEntidades: listaEntidadesPoder, Poder: Poder, valorRCL: valorRCL, consConsorcio: consConsorcio, mesFin: mesFimAux, mostraLog: mostraLog);
ListaFatos = dadosAnexo1
  if(mostraLog){ imprimir "Importado Anexo 01: componente_siconfi_rgf_anexo1_2020" }


if(Poder == "EXECUTIVO"){
  // Chamada do componente criado para o anexo 2 da RGF
  componente = importar "componente_siconfi_rgf_anexo2_2020";
  dadosAnexo2 = componente.geraDadosAnexo2(Exercicio: Exercicio, Periodicidade: Periodicidade, Periodo: Periodo, listaEntidades: listaEntidades, mostraLog: mostraLog);
  ListaFatos += dadosAnexo2
    if(mostraLog){ imprimir "Importado Anexo 02: componente_siconfi_rgf_anexo2_2020" }

  //Chamada do componente criado para o anexo 4 da RGF
  componente = importar "componente_siconfi_rgf_anexo4_2020";
  dadosAnexo4 = componente.geraDadosAnexo4(Exercicio: Exercicio, Periodicidade: Periodicidade, Periodo: Periodo, listaEntidades: listaEntidades, mostraLog: mostraLog);
  ListaFatos += dadosAnexo4
  if(mostraLog){ imprimir "Importado Anexo 04: componente_siconfi_rgf_anexo4_2020" }

}



if(ultimoPeriodo == 'S'){
  //Chamada do componente criado para o Anexo 5 da RGF
  componente = importar "componente_siconfi_rgf_anexo5_2020";
  dadosAnexo5 = componente.geraDadosAnexo5(Exercicio: Exercicio, mesFim: mesFimAux, Poder: Poder, listaEntidades: ((Poder == null) ? listaEntidades : listaEntidadesPoder), mostraLog: mostraLog);
  ListaFatos += dadosAnexo5
    if(mostraLog){ imprimir "Importado Anexo 05: componente_siconfi_rgf_anexo5_2020" }
}


if((Poder == "EXECUTIVO") || (Poder == "LEGISLATIVO" && ultimoPeriodo == 'S')){
  //Chamada do componente criado para o anexo 6 da RGF
  componente = importar "componente_siconfi_rgf_anexo6_2020";
  dadosAnexo6 = componente.geraDadosAnexo6(Exercicio: Exercicio, Periodicidade: Periodicidade, Periodo: Periodo, listaEntidades: listaEntidades, listaEntidadesPoder: listaEntidadesPoder, Poder: Poder, valorRCL: valorRCL, consConsorcio: consConsorcio, mesFim: mesFim, mostraLog: mostraLog);
  ListaFatos += dadosAnexo6
    if(mostraLog){ imprimir "Importado Anexo 06: componente_siconfi_rgf_anexo6_2020" }
}


 
//Cabeçalho do Arquivo
xml = Arquivo.novo('instancia.xml', 'xml', [indentar:'S'])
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
if(Periodicidade == 'Q' && Periodo < 3){
  if(Poder == "EXECUTIVO"){
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_estadosmunicipios/siconfi-rgf-estadosmunicipios_2019-12-31.xsd')
  }else{
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderes/siconfi-rgf-demaispoderes_2019-12-31.xsd')
  }
}

if(Periodicidade == 'Q' && Periodo ==3){
  if(Poder == "EXECUTIVO"){
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_estadosmunicipios/siconfi-rgf-estadosmunicipios_fp_2019-12-31.xsd')
  }else{
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderes/siconfi-rgf-demaispoderes_fp_2019-12-31.xsd')
  }
}

if(Periodicidade == 'S' && Periodo == 1){
  if(Poder == "EXECUTIVO"){
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_municipiossemestral/siconfi-rgf-municipiossemestral_2019-12-31.xsd')
  }else{
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderessemestral/siconfi-rgf-demaispoderessemestral_2019-12-31.xsd')
  }
}

if(Periodicidade == 'S' && Periodo == 2){
  if(Poder == "EXECUTIVO"){
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_municipiossemestral/siconfi-rgf-municipiossemestral_fp_2019-12-31.xsd')
  }else{
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderessemestral/siconfi-rgf-demaispoderessemestral_fp_2019-12-31.xsd')
  }
}

xml.escreverAtributo('xlink:type', 'simple')
xml.escreverFimElemento()


//Geração das tags de contextos, conforme lista Contexto[]
percorrer(dadosContexto){ contexto ->

xml.escreverInicioElemento('xbrli:context')
    xml.escreverAtributo('id', contexto.id)
    xml.escreverInicioElemento('xbrli:entity')
      xml.escreverInicioElemento('xbrli:identifier')
        xml.escreverAtributo('scheme', 'siconfi.tesouro.gov.br')
        xml.escreverTexto(CodigoMunicipio)
      xml.escreverFimElemento()
      xml.escreverInicioElemento('xbrli:segment')
        xml.escreverInicioElemento('xbrldi:explicitMember')
          xml.escreverAtributo('dimension', contexto.dimension)
          xml.escreverTexto(contexto.label)
        xml.escreverFimElemento()
      xml.escreverFimElemento()
    xml.escreverFimElemento()
    xml.escreverInicioElemento('xbrli:period')
  if(contexto.period == 1){
      xml.escreverInicioElemento('xbrli:startDate')
        xml.escreverTexto(dataInicial)
      xml.escreverFimElemento()
      xml.escreverInicioElemento('xbrli:endDate')
        xml.escreverTexto(dataFinal)
  }else{
      xml.escreverInicioElemento('xbrli:instant')
        xml.escreverTexto(dataFinal)
  }
      xml.escreverFimElemento()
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

if(mostraLog){
  imprimir "***********"
  imprimir "ListaFatos: " + ListaFatos
  imprimir "***********"
}

//Geração dos tags dos Fatos
percorrer(ListaFatos){ fatos ->
  
  xml.escreverInicioElemento(fatos.fato)
    xml.escreverAtributo('contextRef', fatos.contexto)
    xml.escreverAtributo('decimals', '2')
    xml.escreverAtributo('unitRef', 'BRL')
    xml.escreverTexto (Numeros.arredonda(BigDecimal.valueOf(fatos.valor),2)+'')
  xml.escreverFimElemento()

}

xml.escreverFimElemento()
xml.escreverFimDocumento()


Resultado.arquivo(xml)


