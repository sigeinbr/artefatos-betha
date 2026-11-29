def exercicio = parametros.exercicio.valor;
def codigoMunicipio = parametros.codigoMunicipio.valor;
def bimestre = parametros.bimestre.valor;
def habitantes = parametros.habitantes.selecionado.valor;
def segregacao = parametros.segregacao.selecionado.valor;
def resultadoPrimarioLDO = BigDecimal.valueOf(parametros?.resultadoPrimarioLDO?.valor?:0.00);
def resultadoNominalLDO = BigDecimal.valueOf(parametros?.resultadoNominalLDO?.valor?:0.00);
def valorRCLManual = BigDecimal.valueOf(parametros?.valorRCLManual?.valor?:0.00);
def transfConsorcio = parametros.transfConsorcio.selecionado.valor;
def percentulal_leiOrgan = parametros.percentulal_leiOrgan?.valor?:null;
// @mostraLog: Passar true mostrar os logs para debbug.
def mostraLog = false;
def p_consilidado = parametros.consolidado.selecionado.valor // TODO : Temos que ajustar a rotina de importação de dados do siconfi, para poder oficializar esse argumento.
def notas1 = parametros.notas1?.valor?:null;    
def notas2 = parametros.notas2?.valor?:null;
def notas3 = parametros.notas3?.valor?:null;
def notas4 = parametros.notas4?.valor?:null;
def notas6 = parametros.notas6?.valor?:null;
def notas7 = parametros.notas7?.valor?:null;
def notas9 = parametros.notas9?.valor?:null;
def notas10 = parametros.notas10?.valor?:null;
def notas11 = parametros.notas11?.valor?:null;
def notas13 = parametros.notas13?.valor?:null;
def notas14 = parametros.notas14?.valor?:null;

def ratearDespesas   = parametros.ratearDespesas?.selecionado?.valor;
def matriculasEducacaoInfantilCreche = parametros.matriculasEducacaoInfantilCreche?.valor?:0;
def matriculasEducacaoInfantilPreEscola = parametros.matriculasEducacaoInfantilPreEscola?.valor?:0;
def matriculasEnsinoFundamental = parametros.matriculasEnsinoFundamental?.valor?:0;
def matriculasEnsinoMedio = parametros.matriculasEnsinoMedio?.valor?:0;
def matriculasEnsinoProfissional = parametros.matriculasEnsinoProfissional?.valor?:0;
def matriculasEnsinoSuperior = parametros.matriculasEnsinoSuperior?.valor?:0;
def matriculasEducacaoJovensAdultos = parametros.matriculasEducacaoJovensAdultos?.valor?:0;
def matriculasEducacaoEspecial = parametros.matriculasEducacaoEspecial?.valor?:0;

def depuracao = [
  anexo1  : true ,
  anexo2  : true ,
  anexo3  : true ,
  anexo4  : true ,
  anexo6  : true ,
  anexo7  : true ,
  anexo8  : true ,
  anexo9  : true ,
  anexo10 : true ,
  anexo11 : true ,
  anexo12 : true ,
  anexo14 : true   
]

// objeto responsavel por guardar as informações das execuçõs dos anexos
def objAnexosRREO = [
  anexo1 : [
    despesa :  [
      listaDespesas : [],
      listaDespesasIntra : []
    ],
    receita : [
      listaReceitas : [],
      listaReceitasDois : [],
      listaReceitasTres : []
    ],
    intra : [
      listaReceitasIntra : [],
      listaReceitasDoisIntra : [],
      listaReceitasTresIntra : []
    ]
  ],
  anexo2 : [],
  anexo3 : [],
  anexo4 : [],
  anexo6 : [],
  anexo7 : [],
  anexo8 : [
    listaDeducoesParaFinsConstitucionais : [],
    listaDespesasFUNDEB : [] , 
    listaDeducoesIndicadores : [] 
  ],
  anexo9 : [],
  anexo10 : [
    listaProjecao : [] ,
    listaProjecaoFinanceiro : []
  ],
  anexo11 : [],
  anexo12 : []
]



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

if(mostraLog) imprimir "entidade: $entidade" 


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

def listaFatos = []
//Chamada do componete de Contextos
componente = importar "componente_siconfi_rreo_contextos_2021";
dadosContexto = componente.dadosContexto(
  exercicio: exercicio, 
  periodicidade: periodicidade, 
  bimestre: bimestre, 
  ultimoPeriodo: ultimoPeriodo, 
  habitantes: habitantes, 
  mostraLog: mostraLog);
listaContexto = dadosContexto
if(mostraLog) imprimir "Importado Contextos: componente_siconfi_rreo_contextos_2021" 

if(depuracao.anexo1){ 
  //Chamada do componte do anexo 1
  componente = importar "componente_siconfi_rreo_anexo1_2021";
  dadosAnexo1 = componente.geraDadosAnexo1(
    exercicio: exercicio, 
    poder: poder, 
    periodicidade: periodicidade, 
    bimestre: bimestre, 
    entidade: entidade, 
    ultimoPeriodo: ultimoPeriodo, 
    mostraLog: mostraLog, 
    objAnexosRREO : objAnexosRREO,
    notas: notas1
  );
  listaFatos += dadosAnexo1
  if(mostraLog) imprimir "Importado Anexo 01: componente_siconfi_rreo_anexo1_2021" ;
}

if(depuracao.anexo2){
  //Chamada do compoente do anexo 2 (para o anexo 2 o contexto vem junto com os fatos)
  componente = importar "componente_siconfi_rreo_anexo2_2021"
  dadosAnexo2 = componente.geraDadosAnexo2(
    exercicio: exercicio, 
    poder: poder,
    periodicidade: periodicidade, 
    bimestre: bimestre, 
    entidade: entidade, 
    ultimoPeriodo: ultimoPeriodo, 
    mostraLog: mostraLog, 
    objAnexosRREO : objAnexosRREO,
    notas: notas2
  );
  dadosAnexo2.each{ a, b ->
    listaFatos += b.fatos
    listaContexto += b.contexto
  }
  if(mostraLog) imprimir "Importado Anexo 02: componente_siconfi_rreo_anexo2_2021"
}


if((habitantes == 'superior50') || (ultimoPeriodo == 'S') || (habitantes == 'inferior50' && bimestre == 3)){
  if(depuracao.anexo3){
    //  Chamada do componte do anexo 3
    componente = importar "componente_siconfi_rreo_anexo3_2021";
    dadosAnexo3 = componente.dadosAnexo3RREO(
      pExercicio: exercicio, 
      pMes: mesFin, 
      mostraLog: mostraLog, 
      objAnexosRREO : objAnexosRREO,
      consolidado : p_consilidado,
      notas: notas3
    );
    listaFatos += dadosAnexo3
    if(mostraLog) imprimir "Importado Anexo 03: componente_siconfi_rreo_anexo3_2021"
  }
  if(depuracao.anexo4){
    //Chamada do componte do anexo 4
    componente = importar "componente_siconfi_rreo_anexo4_2021";
    dadosAnexo4 = componente.dadosAnexo4RREOSiconfi(
      exercicio: exercicio, 
      periodicidade: periodicidade, 
      bimestre: bimestre, 
      entidade: entidade, 
      segregacao: segregacao, 
      mostraLog: mostraLog, 
      objAnexosRREO : objAnexosRREO,
      notas: notas4
    );
    listaFatos += dadosAnexo4
    if(mostraLog) imprimir "Importado Anexo 04: componente_siconfi_rreo_anexo4_2021"
  }
  
  if(depuracao.anexo6){
    // Chamada do componte do anexo 6
    componente = importar "componente_siconfi_rreo_anexo6_2021";
    dadosAnexo6 = componente.dadosAnexo6RREO(
      consolidado: p_consilidado,
      exercicio: exercicio, 
      mesFin: mesFin.toString(), 
      resultadoPrimarioLDO: resultadoPrimarioLDO, 
      resultadoNominalLDO: resultadoNominalLDO, 
      mostraLog: mostraLog, 
      objAnexosRREO : objAnexosRREO,
      notas: notas6
    );
    listaFatos += dadosAnexo6
    if(mostraLog) imprimir "Importado Anexo 06: componente_siconfi_rreo_anexo6_2021" 
  }
  
  if(depuracao.anexo7){
    // Chamada do componte do anexo 7
    componente = importar "componente_siconfi_rreo_anexo7_2021"
    dadosAnexo7 = componente.dadosAnexo7RREO(
      exercicio: exercicio, 
      mesFin: mesFin, 
      entidade: entidade, 
      poder: poder, 
      mostraLog: mostraLog, 
      objAnexosRREO : objAnexosRREO,
      notas: notas7
    );//criar parâmetro para a meta do resultado primário no último bimestre
    listaFatos += dadosAnexo7
    if(mostraLog) imprimir "Importado Anexo 07: componente_siconfi_rreo_anexo7_2021"
  }
}


if(ultimoPeriodo == 'S'){
  if(depuracao.anexo9){
    //Chamada do componte do anexo 9
    componente = importar "componente_siconfi_rreo_anexo9_2021";
    dadosAnexo9 = componente.geraDadosAnexo9(exercicio: exercicio, bimestre: bimestre, entidade: entidade, mostraLog: mostraLog, objAnexosRREO : objAnexosRREO, notas: notas9);//criar parâmetro para a meta do resultado primário no último bimestre
    listaFatos += dadosAnexo9
    if(mostraLog) imprimir "Importado Anexo 09: componente_siconfi_rreo_anexo9_2021" 
  }
  if(depuracao.anexo10){
    // DADOS DO ANEXO 10 - Demonstrativo da Projeção Atuarial do Regime Próprio de Previdência dos Servidores
    componenteAnexo10 = importar "componente_siconfi_rreo_anexo10_2021";
    dadosAnexo10 = componenteAnexo10.geraDadosAnexo10(
      exercicioAno: exercicio, 
      segregacao: segregacao, 
      assinatura: null, 
      mostraLog: mostraLog, 
      objAnexosRREO : objAnexosRREO,
      notas: notas10
    );
    listaFatos += dadosAnexo10
    if(mostraLog) imprimir "Importado Anexo 10: componente_siconfi_rreo_anexo10_2021" ;
  }
  if(depuracao.anexo11){
    // Chamada do componte do anexo 11
    componente = importar "componente_siconfi_rreo_anexo11_2021";
    dadosAnexo11 = componente.geraDadosAnexo11(
      exercicio: exercicio, 
      entidade: entidade, 
      periodicidade: periodicidade, 
      bimestre: bimestre, 
      valorRCLManual: valorRCLManual, 
      mostraLog: mostraLog, 
      objAnexosRREO : objAnexosRREO,
      notas: notas11
    );//criar parâmetro para a meta do resultado primário no último bimestre
    listaFatos += dadosAnexo11
    if(mostraLog) imprimir "Importado Anexo 11: componente_siconfi_rreo_anexo11_2021" ;
  }
}



if((habitantes == 'superior50') || (ultimoPeriodo == 'S') || (habitantes == 'inferior50' && bimestre == 3)){
  
  if(depuracao.anexo8){
    // chamando o anexo 8, porem a execução dele só será usada no anexo 14
    componenteAnexo08 = importar "componente_rreo_anexo8_2021"; 
    dadosAnexo08 = componenteAnexo08.dadosAnexo8MDE(
        exercicio: exercicio, 
        consolidado: "S", 
        listaEntidade: entidade, 
        emissao: periodicidade, 
        periodo: bimestre, 
        transfConsorcio: "N",
        ratearDespesas: ratearDespesas,
        matriculasEducacaoInfantilCreche: matriculasEducacaoInfantilCreche,
        matriculasEducacaoInfantilPreEscola: matriculasEducacaoInfantilPreEscola, 
        matriculasEnsinoFundamental: matriculasEnsinoFundamental,
        matriculasEnsinoMedio: matriculasEnsinoMedio,
        matriculasEnsinoProfissional: matriculasEnsinoProfissional, 
        matriculasEnsinoSuperior: matriculasEnsinoSuperior,
        matriculasEducacaoJovensAdultos: matriculasEducacaoJovensAdultos,
        matriculasEducacaoEspecial: matriculasEducacaoEspecial,
        ehPortalGestor: "N", 
        codigoAssinatura: "0", 
        mostraLog: mostraLog
      );
    
    objAnexosRREO.anexo8.put('listaDeducoesParaFinsConstitucionais', dadosAnexo08[""].listaDeducoesParaFinsConstitucionais[0])
    objAnexosRREO.anexo8.put('listaDespesasFUNDEB', dadosAnexo08[""].listaDespesasFUNDEB[0])
    objAnexosRREO.anexo8.put('listaDeducoesIndicadores', dadosAnexo08[""].listaDeducoesIndicadores[0])
  }
  if(depuracao.anexo12){
    // anexo 12 
    componenteAnexo12 = importar "componente_rreo_anexo12_2021";
    dadosAnexo12 = componenteAnexo12.dadosAnexo12RREO(
      exercicio: exercicio, 
      consolidado: 'S', 
      listaEntidade: entidade, 
      tipoPeriodo: periodicidade, 
      periodo: bimestre, 
      transfConsorcio: transfConsorcio, 
      percentulal_leiOrgan: percentulal_leiOrgan, 
      codigoAssinatura: "0", 
      mostraLog: mostraLog
    );
    objAnexosRREO.put('anexo12', dadosAnexo12)
  }
  if(depuracao.anexo14){
    // Chamada do componente do anexo 14
    componente = importar "componente_siconfi_rreo_anexo14_2021";
    dadosAnexo14 = componente.geraDadosAnexo14( //criar parâmetro para a meta do resultado primário no último bimestre
      exercicio: exercicio, 
      periodicidade: periodicidade, 
      bimestre: bimestre, 
      mesFin: mesFin, 
      entidade: entidade, 
      ultimoPeriodo: ultimoPeriodo, 
      resultadoPrimarioLDO: resultadoPrimarioLDO, 
      resultadoNominalLDO: resultadoNominalLDO, 
      segregacao: segregacao, 
      transfConsorcio: transfConsorcio, 
      percentulal_leiOrgan: percentulal_leiOrgan, 
      mostraLog: mostraLog, 
      objAnexosRREO : objAnexosRREO,
      notas: notas14
    );
    listaFatos += dadosAnexo14
    if(mostraLog)imprimir "Importado Anexo 14: componente_siconfi_rreo_anexo14_2021"
  }
  
}


imprimir JSON.escrever(objAnexosRREO)

//GERAÇÃO DO XML

//Cabeçalho do Arquivo
xml = Arquivo.novo('instancia_RREO.xml', 'xml', [indentar:'S'])
xml.escreverInicioDocumento("UTF-8")
xml.escreverInicioElemento('xbrli:xbrl')

xml.escreverAtributo('xmlns:iso4217', 'http://www.xbrl.org/2003/iso4217')
xml.escreverAtributo('xmlns:link', 'http://www.xbrl.org/2003/linkbase')
xml.escreverAtributo('xmlns:siconfi-cor', 'http://fazenda.gov.br/siconfi/cor/ic/siconfi-cor_2020-12-31')
xml.escreverAtributo('xmlns:siconfi-dim', 'http://fazenda.gov.br/siconfi/cor/dim/siconfi-dim_2020-12-31')
xml.escreverAtributo('xmlns:xbrldi', 'http://xbrl.org/2006/xbrldi')
xml.escreverAtributo('xmlns:xbrli', 'http://www.xbrl.org/2003/instance')
xml.escreverAtributo('xmlns:xlink', 'http://www.w3.org/1999/xlink')
xml.escreverAtributo('xmlns:xsi', 'http://www.w3.org/2001/XMLSchema-instance')
xml.escreverAtributo('xsi:schemaLocation', 'http://xbrl.org/2006/xbrldi http://www.xbrl.org/2006/xbrldi-2006.xsd')
xml.escreverInicioElemento('link:schemaRef')

//Entry Point
if((habitantes == "inferior50") && (ultimoPeriodo == "N") && (bimestre != 3)) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipiossemestral/siconfi-rreo-municipiossemestral_2020-12-31.xsd')
}

if((habitantes == "inferior50") && (bimestre == 3)) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipiossemestral/siconfi-rreo-municipiossemestral_mp_2020-12-31.xsd')
}

if((habitantes == "inferior50") && (ultimoPeriodo == "S")) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipiossemestral/siconfi-rreo-municipiossemestral_fp_2020-12-31.xsd')
}

if((habitantes == "superior50") && (ultimoPeriodo == "N")) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipios/siconfi-rreo-municipios_2020-12-31.xsd')
}

if((habitantes == "superior50") && (ultimoPeriodo == "S")) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipios/siconfi-rreo-municipios_fp_2020-12-31.xsd')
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
  if(contexto.dimension != ''){
    xml.escreverInicioElemento('xbrli:segment')
    xml.escreverInicioElemento('xbrldi:explicitMember')
    xml.escreverAtributo('dimension', contexto.dimension)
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
  }
  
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
  if(fatos.fato in ["siconfi-cor:FonteAnexo1Tabela1.0RREO",
                    "siconfi-cor:FonteAnexo2Tabela2.0RREO",
                    "siconfi-cor:FonteAnexo3Tabela3.0RREO",
                    "siconfi-cor:RREO4FonteAnexo4Tabela4.0RREO",
                    "siconfi-cor:RREO6FonteAnexo6Tabela6.1RREO",
                    "siconfi-cor:FonteAnexo7Tabela7.0RREO",
                    "siconfi-cor:FonteAnexo9Tabela9.0RREO",
                    "siconfi-cor:FonteAnexo10Tabela10.1RREO",
                   	"siconfi-cor:FonteAnexo11Tabela11.0RREO",
                   	"siconfi-cor:FonteAnexo14Tabela14.0RREO"]){
    xml.escreverInicioElemento(fatos.fato)
    xml.escreverAtributo('contextRef', fatos.contexto)
    xml.escreverTexto(fatos.valor)
    xml.escreverFimElemento()
  }else if((fatos.anexo == "an2" && fatos.valor != 0) || (fatos.anexo != "an2" && fatos.valor != nulo)){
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

