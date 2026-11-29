exercicio = parametros.exercicio.valor;
codigoMunicipio = parametros.codigoMunicipio.valor;
bimestre = parametros.bimestre.valor;
habitantes = parametros.habitantes.selecionado.valor
periodicidade = "B"
poder = "C"
listaEntidade = []
listaFatos = []
listaContexto = []
mesFin = ""

//Busca todas as entidades
listaEntidade = []
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "id > 0 ";  

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}

entidade = "";
entidade = listaEntidade;
entidade = Caracteres.esquerda(""+entidade,500)
entidade = Caracteres.substituir(entidade,"]", "");
entidade = Caracteres.substituir(entidade,"[", "");

//Identifica datas de cada período
se (bimestre == 1) {
	dataInicial = exercicio+"-01-01"
  	dataFinal =   Datas.formatar(Datas.removeDias(Datas.data(exercicio,3,1), 1),'yyyy-MM-dd' )
  	mesFin = 2
    ultimoPeriodo = 'N'
}
se (bimestre == 2) {
	dataInicial = exercicio+"-03-01"
  	dataFinal =   exercicio+"-04-30"
    ultimoPeriodo = 'N'
  	mesFin = 4
}
se (bimestre == 3) {
	dataInicial = exercicio+"-05-01"
  	dataFinal =   exercicio+"-06-30"
    ultimoPeriodo = 'N'
  	mesFin = 6
}
se (bimestre == 4) {
	dataInicial = exercicio+"-07-01"
  	dataFinal =   exercicio+"-08-31"
    ultimoPeriodo = 'N'
  	mesFin = 8
}
se (bimestre == 5) {
	dataInicial = exercicio+"-09-01"
  	dataFinal =   exercicio+"-10-31"
    ultimoPeriodo = 'N'
  	mesFin = 10
}
se (bimestre == 6) {
	dataInicial = exercicio+"-11-01"
  	dataFinal =   exercicio+"-12-31"
    ultimoPeriodo = 'S'
  	mesFin = 12
}
//fim da definição dos períodos


  //Chamada do componete de Contextos
  componente = Scripts.componente_siconfi_rreo_contextos.importar();
  dadosContexto = componente.dadosContexto(exercicio,periodicidade,bimestre,ultimoPeriodo,habitantes);
  listaContexto = dadosContexto
 
  //Chamada do componte do anexo 1
  componente = Scripts.componente_siconfi_rreo_anexo1.importar();
  dadosAnexo1 = componente.geraDadosAnexo1(exercicio,poder,periodicidade,bimestre,entidade,ultimoPeriodo);
  listaFatos = dadosAnexo1
 
  //Chamada do compoente do anexo 2 (para o anexo 2 o contexto vem junto com os fatos)
  componente = Scripts.componente_siconfi_rreo_anexo2.importar();
  dadosAnexo2 = componente.geraDadosAnexo2(exercicio,poder,periodicidade,bimestre,entidade);

dadosAnexo2.each { a,b ->
   listaFatos += b.fatos
   listaContexto += b.contexto  
  
}

se((habitantes == 'superior50') || (ultimoPeriodo == 'S')){
  
    //Chamada do componte do anexo 3
   componente = Scripts.componente_siconfi_rreo_anexo3.importar();
    dadosAnexo3 = componente.dadosAnexo3RREO(exercicio,mesFin);
    listaFatos += dadosAnexo3

    //Chamada do componte do anexo 4
    /*componente = Scripts.componente_siconfi_rreo_anexo4.importar();
    dadosAnexo4 = componente.dadosAnexo4RREOSiconfi(exercicio,bimestre);
    listaFatos += dadosAnexo4*/


    //Chamada do componte do anexo 6
   componente = Scripts.componente_siconfi_rreo_anexo6.importar();
    dadosAnexo6 = componente.dadosAnexo6RREO(exercicio,mesFin.toString(),0,0);//criar parâmetro para a meta do resultado primário no último bimestre
    listaFatos += dadosAnexo6



    //Chamada do componte do anexo 7
  componente = Scripts.componente_siconfi_rreo_anexo7.importar();
    dadosAnexo7 = componente.dadosAnexo7RREO(exercicio,mesFin.toString(),entidade,poder);//criar parâmetro para a meta do resultado primário no último bimestre
    listaFatos += dadosAnexo7

}

se (ultimoPeriodo == 'S'){
	//Chamada do componte do anexo 9
    componente = Scripts.componente_siconfi_rreo_anexo9.importar();
    dadosAnexo9 = componente.geraDadosAnexo9(exercicio,bimestre,entidade,);//criar parâmetro para a meta do resultado primário no último bimestre
    listaFatos += dadosAnexo9

  	//Chamada do componte do anexo 11
    componente = Scripts.componente_siconfi_rreo_anexo11.importar();
    dadosAnexo11 = componente.geraDadosAnexo11(exercicio,entidade,periodicidade,bimestre,);//criar parâmetro para a meta do resultado primário no último bimestre
    listaFatos += dadosAnexo11

}


se((habitantes == 'superior50') || (ultimoPeriodo == 'S')){
  	//Chamada do componente do anexo 14
    componente = Scripts.componente_siconfi_rreo_anexo14.importar();
    dadosAnexo14 = componente.geraDadosAnexo14(exercicio,periodicidade,bimestre,mesFin,entidade,ultimoPeriodo);//criar parâmetro para a meta do resultado primário no último bimestre
    listaFatos += dadosAnexo14

}


//GERAÇÃO DO XML

//Cabeçalho do Arquivo
xml = Arquivo.novo('instancia_RREO.xml', 'xml', [indentar:'S'])
xml.escreverInicioDocumento("UTF-8")
xml.escreverInicioElemento('xbrli:xbrl')

	xml.escreverAtributo('xmlns:iso4217', 'http://www.xbrl.org/2003/iso4217')
	xml.escreverAtributo('xmlns:link', 'http://www.xbrl.org/2003/linkbase')
	xml.escreverAtributo('xmlns:siconfi-cor', 'http://fazenda.gov.br/siconfi/cor/ic/siconfi-cor_2017-12-31')
	xml.escreverAtributo('xmlns:siconfi-dim', 'http://fazenda.gov.br/siconfi/cor/dim/siconfi-dim_2017-12-31')
	xml.escreverAtributo('xmlns:xbrldi', 'http://xbrl.org/2006/xbrldi')
	xml.escreverAtributo('xmlns:xbrli', 'http://www.xbrl.org/2003/instance')
	xml.escreverAtributo('xmlns:xlink', 'http://www.w3.org/1999/xlink')
	xml.escreverAtributo('xmlns:xsi', 'http://www.w3.org/2001/XMLSchema-instance')
	xml.escreverAtributo('xsi:schemaLocation', 'http://xbrl.org/2006/xbrldi http://www.xbrl.org/2006/xbrldi-2006.xsd')
	xml.escreverInicioElemento('link:schemaRef')

//Entry Point
se ((habitantes == "inferior50") && (ultimoPeriodo == "N") && (bimestre != 3)) {
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipiossemestral/siconfi-rreo-municipiossemestral_2017-12-31.xsd')
}

se ((habitantes == "inferior50") && (bimestre == 3)) {
    xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipiossemestral/siconfi-rreo-municipiossemestral_mp_2017-12-31.xsd')
}

se ((habitantes == "inferior50") && (ultimoPeriodo == "S")) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipiossemestral/siconfi-rreo-municipiossemestral_fp_2017-12-31.xsd')
}

se ((habitantes == "superior50") && (ultimoPeriodo == "N")) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipios/siconfi-rreo-municipios_fp_2017-12-31.xsd')
}
se ((habitantes == "superior50") && (ultimoPeriodo == "S")) {
  xml.escreverAtributo('xlink:href', 'SICONFI/rep/rreo/ep_municipios/siconfi-rreo-municipios_2017-12-31.xsd')
}


xml.escreverAtributo('xlink:type', 'simple')
xml.escreverFimElemento()


//Geração xml dos contextos
percorrer(listaContexto){ contexto -> 
     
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
  se ((contexto.dimension2 != nulo && contexto.dimension2 != " ") && (contexto.label2 != nulo)){
  				xml.escreverInicioElemento('xbrldi:explicitMember')
  					xml.escreverAtributo('dimension',contexto.dimension2)
					xml.escreverTexto(contexto.label2) 
  				xml.escreverFimElemento()
  }
				xml.escreverFimElemento()
		xml.escreverFimElemento()
		xml.escreverInicioElemento('xbrli:period')
  		se (contexto.period != 0){
			xml.escreverInicioElemento('xbrli:startDate')
				xml.escreverTexto(dataInicial)
			xml.escreverFimElemento()
			xml.escreverInicioElemento('xbrli:endDate')
				xml.escreverTexto(dataFinal)
			xml.escreverFimElemento()
        }senao{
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
percorrer(listaFatos){ fatos ->

  se ((fatos.anexo == "an2" && fatos.valor != 0) || (fatos.anexo != "an2" && fatos.valor != nulo)){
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