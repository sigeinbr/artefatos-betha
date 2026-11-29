Exercicio = parametros.exercicio.valor;
CodigoMunicipio = parametros.codigoMunicipio.valor;
Poder = parametros?.poder?.selecionado?.valor?:null;
PoderAux = parametros?.poder?.selecionado?.valor?:null;
Periodicidade = parametros.periodicidade.selecionado.valor;
Periodo = parametros.periodo.valor;
valorRCL = parametros.valorRcl.valor;
valorEmendasIndividuais = parametros.valorEmendasIndividuais.valor;
valorEmendasBancada = parametros.valorEmendasBancada.valor;
ListaEntidadeCompleta = Dados.contabilidade.v1.entidades.busca(campos: "id").collect{it};
notas1 = parametros.notas1?.valor?:null;
notas2 = parametros.notas2?.valor?:null;
notas3 = parametros.notas3?.valor?:null;
notas4 = parametros.notas4?.valor?:null;
notas5 = parametros.notas5?.valor?:null;
notas6 = parametros.notas6?.valor?:null;
consConsorcio = parametros.transfConsorcio.selecionado.valor;

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

def depuracao = [
  anexo1: true,
  anexo2: true,
  anexo3: true,
  anexo4: true,
  anexo5: true,
  anexo6: true
];

def objAnexosRGF = [
  anexo1: [],
  anexo2: [],
  anexo3: [],
  anexo4: [],
  anexo5: [
    executivo: [],
    legislativo: [],
    consorcio: []
  ]
];

//* @CON-122144: Criada regra do Poder para o emissão com valores ajustados (Válido apenas para o Anexo 2)
if(Poder in ["EA-STN"]){
  Poder = Poder.replace("A-", "-");
}

listaEntidades = [];
listaEntidadesPoder = [];
listaEntidadesAN1 = [];
ListaFatos = [];
uf = "";

//Identifica entidades
entidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidade = entidades.busca(campos: "natureza(id), id, rpps, municipio.estado.uf")

for(entidadeFonte in dadosEntidade){
  if(entidadeFonte.id == contextoExecucao.idEntidade) { uf = entidadeFonte.municipio.estado.uf; }

  listaEntidades << entidadeFonte.id;

  if(Poder in ["EXECUTIVO","E-STN"] && entidadeFonte.natureza.id != 1066){
    listaEntidadesPoder << entidadeFonte.id
    listaEntidadesAN1 << entidadeFonte.id
  }
  if(Poder in ["LEGISLATIVO","L-STN"] && entidadeFonte.natureza.id == 1066){
    listaEntidadesPoder << entidadeFonte.id
    listaEntidadesAN1 << entidadeFonte.id
  }
  if(Poder in ["LEGISLATIVO","L-STN"] && entidadeFonte.rpps){
    listaEntidadesAN1 << entidadeFonte.id
  }
}

if(Poder in ["EXECUTIVO","E-STN","LEGISLATIVO","L-STN"] && listaEntidadesPoder.size() == 0){
  suspender("O código da Natureza Jurídica no \ncadastro Entidades não está preenchido.")
}

modelo = (uf == "PR" ? (Variavel.GERAR_SICONFI_FEDERAL != null ? "F" : "E") : "F");

try{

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

  componente = importar "componente_siconfi_rgf_contextos_2025";
  dadosContexto = componente.listaContexto(Periodicidade: Periodicidade, Periodo: Periodo, Poder: Poder, ultimoPeriodo: ultimoPeriodo, mostraLog: mostraLog);
  if(mostraLog){ imprimir "Importado Contextos: componente_siconfi_rgf_contextos_2025" }

  if(depuracao.anexo1){
    componente = importar "componente_siconfi_rgf_anexo1_2025";
    dadosAnexo1 = componente.geraDadosAnexo1( Exercicio: Exercicio,
                                              Periodicidade: Periodicidade,
                                              Periodo: Periodo,
                                              idEntidades: (Poder == "CONSORCIO") ? listaEntidades : listaEntidadesAN1,
                                              Poder: Poder,
                                              valorRCL: valorRCL,
                                              valorEmendasIndividuais : valorEmendasIndividuais,
                                              valorEmendasBancada : valorEmendasBancada,
                                              consConsorcio: consConsorcio,
                                              mesFin: mesFimAux,
                                              mostraLog: mostraLog,
                                              objAnexosRGF: objAnexosRGF,
                                              notasExplicativas: notas1,
                                              modelo: modelo);

    ListaFatos += dadosAnexo1
    if(mostraLog){ imprimir "Importado Anexo 01: componente_siconfi_rgf_anexo1_2025" }

  }


  if(Poder == "EXECUTIVO" || Poder == "E-STN"){

    if(depuracao.anexo2){
      componente = importar "componente_siconfi_rgf_anexo2_2025";
      dadosAnexo2 = componente.geraDadosAnexo2(Exercicio: Exercicio,
                                               Periodicidade: Periodicidade,
                                               Periodo: Periodo,
                                               Poder: PoderAux,
                                               listaEntidades: listaEntidades,
                                               mostraLog: mostraLog,
                                               objAnexosRGF: objAnexosRGF,
                                               notasExplicativas: notas2,
                                               modelo: modelo);
      ListaFatos += dadosAnexo2
      if(mostraLog){ imprimir "Importado Anexo 02: componente_siconfi_rgf_anexo2_2025" }

    }

    if(depuracao.anexo4){
      componente = importar "componente_siconfi_rgf_anexo4_2025";
      dadosAnexo4 = componente.geraDadosAnexo4(Exercicio: Exercicio,
                                               Periodicidade: Periodicidade,
                                               Periodo: Periodo,
                                               Poder: (Poder in ["E-STN","L-STN"] ? "S-STN" : (Poder in ["EXECUTIVO","LEGISLATIVO"] ? "S" : "N") ),
                                               listaEntidades: listaEntidades,
                                               mostraLog: mostraLog,
                                               objAnexosRGF: objAnexosRGF,
                                               notasExplicativas: notas4,
                                               modelo: modelo);
      ListaFatos += dadosAnexo4
      if(mostraLog){ imprimir "Importado Anexo 04: componente_siconfi_rgf_anexo4_2025" }
    }

    if(depuracao.anexo3){
      componente = importar "componente_siconfi_rgf_anexo3_2025";
      dadosAnexo3 = componente.geraDadosAnexo3(
        exercicio: Exercicio,
        consolidado: (Poder.expressao(~/STN/).encontrouPadrao() == true) ? "S-STN" : "S",
        listaEntidade: ListaEntidadeCompleta.id,
        mes: (Periodicidade == "Q") ? (Periodo * 4) : (Periodo * 6),
        valorRCL : valorRCL,
        emissao : (Periodicidade == "Q") ? "quadrimestre" : "semestre",
        periodo : Integer.valueOf(String.valueOf(Periodo)),
        buscaSTN : (Poder.expressao(~/STN/).encontrouPadrao() == true) ? true : false,
        objAnexosRGF : objAnexosRGF,
        notasExplicativas: notas3
      )
      ListaFatos += dadosAnexo3
      if(mostraLog){ imprimir "Importado Anexo 03: componente_siconfi_rgf_anexo3_2025" }
    }

  }

  if(ultimoPeriodo == 'S'){
    if(depuracao.anexo5){
      componente = importar "componente_siconfi_rgf_anexo5_2025";
      dadosAnexo5 = componente.geraDadosAnexo5(Exercicio: Exercicio,
                                               mesFim: mesFimAux,
                                               Poder: Poder,
                                               listaEntidades: ((Poder == null || Poder == "CONSORCIO") ? listaEntidades : listaEntidadesPoder),
                                               mostraLog: mostraLog,
                                               objAnexosRGF: objAnexosRGF,
                                               notasExplicativas: notas5,
                                               modelo: modelo);
      ListaFatos += dadosAnexo5
      if(mostraLog){ imprimir "Importado Anexo 05: componente_siconfi_rgf_anexo5_2025" }

    }

  }

  if((Poder in ["EXECUTIVO","E-STN"]) || (Poder in ["LEGISLATIVO","L-STN"] && ultimoPeriodo == 'S')){

    if(depuracao.anexo6){
      componente = importar "componente_siconfi_rgf_anexo6_2025";
      dadosAnexo6 = componente.geraDadosAnexo6(Exercicio: Exercicio,
                                               Periodicidade: Periodicidade,
                                               Periodo: Periodo,
                                               listaEntidades: listaEntidades,
                                               listaEntidadesPoder: listaEntidadesPoder,
                                               Poder: Poder,
                                               valorRCL: valorRCL,
                                               consConsorcio: consConsorcio,
                                               mesFim: mesFim,
                                               mostraLog: mostraLog,
                                               objAnexosRGF: objAnexosRGF,
                                               notasExplicativas: notas6,
                                               modelo: modelo);
      ListaFatos += dadosAnexo6
      if(mostraLog){ imprimir "Importado Anexo 06: componente_siconfi_rgf_anexo6_2025" }

    }

  }

  imprimir "objAnexosRGF: " + JSON.escrever(objAnexosRGF)

  //Cabeçalho do Arquivo
  xml = Arquivo.novo('instancia.xml', 'xml', [indentar:'S'])
  xml.escreverInicioDocumento("UTF-8")
  xml.escreverInicioElemento('xbrli:xbrl')
  xml.escreverAtributo('xmlns:iso4217', 'http://www.xbrl.org/2003/iso4217')
  xml.escreverAtributo('xmlns:link', 'http://www.xbrl.org/2003/linkbase')
  xml.escreverAtributo('xmlns:siconfi-cor', 'http://fazenda.gov.br/siconfi/cor/ic/siconfi-cor_2024-12-31')
  xml.escreverAtributo('xmlns:siconfi-dim', 'http://fazenda.gov.br/siconfi/cor/dim/siconfi-dim_2024-12-31')
  xml.escreverAtributo('xmlns:xbrldi', 'http://xbrl.org/2006/xbrldi')
  xml.escreverAtributo('xmlns:xbrli', 'http://www.xbrl.org/2003/instance')
  xml.escreverAtributo('xmlns:xlink', 'http://www.w3.org/1999/xlink')
  xml.escreverAtributo('xmlns:xsi', 'http://www.w3.org/2001/XMLSchema-instance')
  xml.escreverAtributo('xsi:schemaLocation', 'http://xbrl.org/2006/xbrldi http://www.xbrl.org/2006/xbrldi-2006.xsd')
  xml.escreverInicioElemento('link:schemaRef')

  //Entry Point
  if(Periodicidade == 'Q' && Periodo < 3){
    if(Poder in ["EXECUTIVO","E-STN"]){
      xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_estadosmunicipios/siconfi-rgf-estadosmunicipios_2024-12-31.xsd')
    }else if(Poder == "CONSORCIO"){
      xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_consorciospublicos/siconfi-rgf-consorciospublicos_2024-12-31.xsd')
    }else{
      xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderes/siconfi-rgf-demaispoderes_2024-12-31.xsd')
    }
  }

  if(Periodicidade == 'Q' && Periodo ==3){
    if(Poder in ["EXECUTIVO","E-STN"]){
      xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_estadosmunicipios/siconfi-rgf-estadosmunicipios_fp_2024-12-31.xsd')
    }else if(Poder == "CONSORCIO"){
      xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_consorciospublicos/siconfi-rgf-consorciospublicos_fp_2024-12-31.xsd')
    }else{
      xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderes/siconfi-rgf-demaispoderes_fp_2024-12-31.xsd')
    }
  }

  if(Periodicidade == 'S' && Periodo == 1){
    if(Poder in ["EXECUTIVO","E-STN"]){
      xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_municipiossemestral/siconfi-rgf-municipiossemestral_2024-12-31.xsd')
    }else{
      xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderessemestral/siconfi-rgf-demaispoderessemestral_2024-12-31.xsd')
    }
  }

  if(Periodicidade == 'S' && Periodo == 2){
    if(Poder in ["EXECUTIVO","E-STN"]){
      xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_municipiossemestral/siconfi-rgf-municipiossemestral_fp_2024-12-31.xsd')
    }else{
      xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderessemestral/siconfi-rgf-demaispoderessemestral_fp_2024-12-31.xsd')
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
    if(contexto.dimension != ''){
      xml.escreverInicioElemento('xbrli:segment')
      xml.escreverInicioElemento('xbrldi:explicitMember')
      xml.escreverAtributo('dimension', contexto.dimension)
      xml.escreverTexto(contexto.label)
      xml.escreverFimElemento()
      xml.escreverFimElemento()
    }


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

  //Geração dos tags dos Fatos
  percorrer(ListaFatos){ fatos ->
    if(fatos.fato in ["siconfi-cor:FonteAnexo1Tabela1.0RGF",
                      "siconfi-cor:FonteAnexo2Tabela2.0RGF",
                      "siconfi-cor:FonteAnexo4Tabela4.0RGF",
                      "siconfi-cor:FonteAnexo3Tabela3.0RGF",
                      "siconfi-cor:FonteAnexo5Tabela5.0RGF",
                      "siconfi-cor:FonteAnexo6Tabela6.0RGF"]){
      xml.escreverInicioElemento(fatos.fato)
      xml.escreverAtributo('contextRef', fatos.contexto)
      xml.escreverTexto (fatos.valor)
      xml.escreverFimElemento()
    }else{
      xml.escreverInicioElemento(fatos.fato)
      xml.escreverAtributo('contextRef', fatos.contexto)
      xml.escreverAtributo('decimals', '2')
      xml.escreverAtributo('unitRef', 'BRL')
      xml.escreverTexto (Numeros.arredonda(BigDecimal.valueOf(fatos.valor),2)+'')
      xml.escreverFimElemento()
    }
  }

  xml.escreverFimElemento()
  xml.escreverFimDocumento()

  Resultado.arquivo(xml)

}catch(msgError){

  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'

  notificacoesUtil.setMsgError(tipo: "SICONFI-RGF", isMsgApp: true, exercicio: parametros.exercicio.valor);
  suspender("${msgError.toString()}");

}