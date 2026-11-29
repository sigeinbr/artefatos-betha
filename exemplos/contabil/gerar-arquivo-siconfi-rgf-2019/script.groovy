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

//Identifica entidades
entidades = Dados.suite.licenciamento.v1.entidades;
camposEntidade = "natureza.id,id";

percorrer(entidades.busca(campos: camposEntidade)){ entidadeFonte ->
  listaEntidades << entidadeFonte.id;//Todas as entidades
  se(Poder == "EXECUTIVO" && entidadeFonte.natureza.id != 1066){
    listaEntidadesPoder << entidadeFonte.id
  }
   se(Poder == "LEGISLATIVO" && entidadeFonte.natureza.id == 1066 ){
    listaEntidadesPoder << entidadeFonte.id
  } 
}

//Identifica datas de cada período de envio
 se (Periodicidade == 'Q' && Periodo == 1) {
	dataInicial = Exercicio+"-01-01"
  	dataFinal =   Exercicio+"-04-30"
  	mesFim = '4'
    mesFimAux = 4
    ultimoPeriodo = 'N'
}
  
 se (Periodicidade == 'Q' && Periodo == 2) {
  	dataInicial = Exercicio+"-05-01"
	dataFinal =   Exercicio+"-08-31"
   	mesFim = '8'   
    mesFimAux = 8;
    ultimoPeriodo = 'N'
} 
  
 se (Periodicidade == 'Q' && Periodo == 3) {
  	dataInicial = Exercicio+"-09-01"
	dataFinal =   Exercicio+"-12-31"
   	mesFim = '12'
    mesFimAux = 12;
   	ultimoPeriodo = 'S'
}
 
 se (Periodicidade == 'S' && Periodo == 1) {
  	dataInicial = Exercicio+"-01-01"
	dataFinal =   Exercicio+"-06-30"
  	mesFim = '6'
    mesFimAux = 6;
   	ultimoPeriodo = 'N'
 }
  
 se (Periodicidade == 'S' && Periodo == 2) {
  	dataInicial = Exercicio+"-07-01"
	dataFinal =   Exercicio+"-12-31"
   	mesFim = '12'
    mesFimAux = 12;
   	ultimoPeriodo = 'S'
 }

//Chamada do componente dos contextos
componente = Scripts.componente_siconfi_rgf_contextos_2019.importar();
dadosContexto = componente.listaContexto(Periodicidade,Periodo,Poder,ultimoPeriodo);

//Chamada do componente criado para o anexo 1 da RGF*/
componente = Scripts.componente_siconfi_rgf_anexo1_2019.importar();
dadosAnexo1 = componente.geraDadosAnexo1(Exercicio,Periodicidade,Periodo,listaEntidadesPoder,Poder,valorRCL,consConsorcio,mesFimAux);
ListaFatos = dadosAnexo1
imprimir "Fim Anexo 1"

se (Poder == "EXECUTIVO"){
// Chamada do componente criado para o anexo 2 da RGF
componente = Scripts.componente_siconfi_rgf_anexo2_2019.importar();
dadosAnexo2 = componente.geraDadosAnexo2(Exercicio,Periodicidade,Periodo,listaEntidades);
ListaFatos += dadosAnexo2
imprimir "Fim Anexo 2"
//Chamada do componente criado para o anexo 4 da RGF*/
componente = Scripts.componente_siconfi_rgf_anexo4_2019.importar();
dadosAnexo4 = componente.geraDadosAnexo4(Exercicio,Periodicidade,Periodo,listaEntidades);
ListaFatos += dadosAnexo4
  imprimir "Fim Anexo 4" 
}


/*Chamada do componente criado para o Anexo 5 da RGF*/
if (ultimoPeriodo == 'S'){
  componente = Scripts.componente_siconfi_rgf_anexo5_2019.importar();
  dadosAnexo5 = componente.geraDadosAnexo5(Exercicio,mesFimAux,Poder,((Poder == null) ? listaEntidades : listaEntidadesPoder)); 
  imprimir "DADOS ANEXO " + dadosAnexo5
  ListaFatos += dadosAnexo5
  imprimir "Fim Anexo 5"
}  

se ((Poder == "EXECUTIVO") || (Poder == "LEGISLATIVO" && ultimoPeriodo == 'S')){
//Chamada do componente criado para o anexo 6 da RGF*/
componente = Scripts.componente_siconfi_rgf_anexo6_2019.importar();
dadosAnexo6 = componente.geraDadosAnexo6(Exercicio,Periodicidade,Periodo,listaEntidades,listaEntidadesPoder,Poder,valorRCL,consConsorcio,mesFim,);
ListaFatos += dadosAnexo6  
  imprimir "Fim Anexo 6" 
}

 
//Cabeçalho do Arquivo
xml = Arquivo.novo('instancia.xml', 'xml', [indentar:'S'])
xml.escreverInicioDocumento("UTF-8")
xml.escreverInicioElemento('xbrli:xbrl')
	xml.escreverAtributo('xmlns:iso4217', 'http://www.xbrl.org/2003/iso4217')
	xml.escreverAtributo('xmlns:link', 'http://www.xbrl.org/2003/linkbase')
	xml.escreverAtributo('xmlns:siconfi-cor', 'http://fazenda.gov.br/siconfi/cor/ic/siconfi-cor_2018-12-31')
	xml.escreverAtributo('xmlns:siconfi-dim', 'http://fazenda.gov.br/siconfi/cor/dim/siconfi-dim_2018-12-31')
	xml.escreverAtributo('xmlns:xbrldi', 'http://xbrl.org/2006/xbrldi')
	xml.escreverAtributo('xmlns:xbrli', 'http://www.xbrl.org/2003/instance')
	xml.escreverAtributo('xmlns:xlink', 'http://www.w3.org/1999/xlink')
	xml.escreverAtributo('xmlns:xsi', 'http://www.w3.org/2001/XMLSchema-instance')
	xml.escreverAtributo('xsi:schemaLocation', 'http://xbrl.org/2006/xbrldi http://www.xbrl.org/2006/xbrldi-2006.xsd')
xml.escreverInicioElemento('link:schemaRef')

//Entry Point
se (Periodicidade == 'Q' && Periodo < 3) {
  se (Poder == "EXECUTIVO"){
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_estadosmunicipios/siconfi-rgf-estadosmunicipios_2018-12-31.xsd')
  }senao{
        xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderes/siconfi-rgf-demaispoderes_2018-12-31.xsd')
  }

}

se (Periodicidade == 'Q' && Periodo ==3) {
  se (Poder == "EXECUTIVO"){
	xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_estadosmunicipios/siconfi-rgf-estadosmunicipios_fp_2018-12-31.xsd')
  }senao{
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderes/siconfi-rgf-demaispoderes_fp_2018-12-31.xsd')
    }    
}

se (Periodicidade == 'S' && Periodo == 1) {
  se (Poder == "EXECUTIVO"){
	xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_municipiossemestral/siconfi-rgf-municipiossemestral_2018-12-31.xsd')
  }senao{
    	xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderessemestral/siconfi-rgf-demaispoderessemestral_2018-12-31.xsd')
  }
}

se (Periodicidade == 'S' && Periodo == 2) {
  se (Poder == "EXECUTIVO"){
	xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_municipiossemestral/siconfi-rgf-municipiossemestral_fp_2018-12-31.xsd')
  }senao{
      	xml.escreverAtributo('xlink:href', 'SICONFI/rep/rgf/ep_demaispoderessemestral/siconfi-rgf-demaispoderessemestral_fp_2018-12-31.xsd')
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
  se (contexto.period == 1) {
      xml.escreverInicioElemento('xbrli:startDate')
        xml.escreverTexto(dataInicial)
      xml.escreverFimElemento()
      xml.escreverInicioElemento('xbrli:endDate')
        xml.escreverTexto(dataFinal)
  }senao{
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
