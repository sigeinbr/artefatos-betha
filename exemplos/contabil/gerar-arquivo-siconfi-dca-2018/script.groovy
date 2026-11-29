//Parâmetros a serem inseridos
exercicio = parametros.exercicio.valor
//exercicio = 2018
//codigoMunicipio = "4204251EX"
codigoMunicipio = parametros.codigoMunicipio.valor

///
entidade = nulo
consolidade = "S"
dataInicial = exercicio + "-01-01"
dataFinal = exercicio + "-12-31"
listaContexto = []
listaFatos = []

c1 = Scripts.componente_siconfi_dca_2018_1.importar();
c2 = Scripts.componente_siconfi_dca_2018_2.importar();
c3 = Scripts.componente_siconfi_dca_2018_3.importar();
c4 = Scripts.componente_siconfi_dca_2018_4.importar();
c5 = Scripts.componente_siconfi_dca_2018_5.importar();

//Chamada Componentes dos contextos
componente = c1;
dadosContexto = componente.dadosContexto(exercicio);
listaContexto = dadosContexto

componente = c2;
dadosContexto = componente.dadosContexto(exercicio);
listaContexto += dadosContexto

componente = c3;
dadosContexto = componente.dadosContexto(exercicio);
listaContexto += dadosContexto

componente = c4;
dadosContexto = componente.dadosContexto(exercicio);
listaContexto += dadosContexto

componente = c5;
dadosContexto = componente.dadosContexto(exercicio);
listaContexto += dadosContexto
//Fim da chamada dos contextos

//Chamada Componentes dos fatos

cIab = Scripts.componente_siconfi_dca_iab_2018.importar();
cIc = Scripts.componente_siconfi_dca_ic_2018.importar();
cId = Scripts.componente_siconfi_dca_id_2018.importar();
cIe = Scripts.componente_siconfi_dca_ie_2018.importar();
cIf = Scripts.componente_siconfi_dca_if_2018.importar();
cIg = Scripts.componente_siconfi_dca_ig_2018.importar();
cIhi = Scripts.componente_siconfi_dca_ihi_2018.importar();

componente = cIab;
dadosAnexoIAB = componente.dadosAnexoIAB(exercicio);
listaFatos = dadosAnexoIAB

componente = cIc;
dadosAnexoIC = componente.dadosAnexoIC(exercicio);
listaFatos += dadosAnexoIC

componente = cId;
dadosAnexoID = componente.dadosAnexoID(exercicio);
listaFatos += dadosAnexoID

componente = cIe;
dadosAnexoIE = componente.anexoIE(exercicio);
listaFatos += dadosAnexoIE

componente = cIf;
dadosAnexoIF = componente.dadosAnexoIF(exercicio);
listaFatos += dadosAnexoIF

componente = cIg;
dadosAnexoIG = componente.anexoIG(exercicio);
listaFatos += dadosAnexoIG

componente = cIhi;
dadosAnexoIHI = componente.dadosAnexoIHI(exercicio);
listaFatos += dadosAnexoIHI

//Início do earquivo xml
xml = Arquivo.novo("instancia_DCA.xml", "xml", [indentar:"S"])
xml.escreverInicioDocumento("UTF-8")
xml.escreverInicioElemento("xbrli:xbrl")

//cabeçaho
xml.escreverAtributo("xmlns:iso4217", "http://www.xbrl.org/2003/iso4217")
xml.escreverAtributo("xmlns:link", "http://www.xbrl.org/2003/linkbase")
xml.escreverAtributo("xmlns:siconfi-cor", "http://fazenda.gov.br/siconfi/cor/ic/siconfi-cor_2018-12-31")
xml.escreverAtributo("xmlns:siconfi-dim", "http://fazenda.gov.br/siconfi/cor/dim/siconfi-dim_2018-12-31")
xml.escreverAtributo("xmlns:xbrldi", "http://xbrl.org/2006/xbrldi")
xml.escreverAtributo("xmlns:xbrli", "http://www.xbrl.org/2003/instance")
xml.escreverAtributo("xmlns:xlink", "http://www.w3.org/1999/xlink")
xml.escreverAtributo("xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance")
xml.escreverAtributo("xsi:schemaLocation", "http://xbrl.org/2006/xbrldi http://www.xbrl.org/2006/xbrldi-2006.xsd")

xml.escreverInicioElemento("link:schemaRef")
xml.escreverAtributo("xlink:href", "SICONFI/rep/dca/ep_dcamunicipios/siconfi-dcamunicipios_2018-12-31.xsd")
xml.escreverAtributo("xlink:type", "simple")
xml.escreverFimElemento()
//fim cabeçalho

//Contexto Fixo
xml.escreverInicioElemento("xbrli:context")
xml.escreverAtributo("id", "C1")
xml.escreverInicioElemento("xbrli:entity")
xml.escreverInicioElemento("xbrli:identifier")
xml.escreverAtributo("scheme", "siconfi.tesouro.gov.br")
xml.escreverTexto(codigoMunicipio)
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:period")
xml.escreverInicioElemento("xbrli:instant")
xml.escreverTexto(dataFinal)
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverFimElemento()

//geração dos contextos
percorrer(listaContexto){ contexto ->
xml.escreverInicioElemento("xbrli:context")
xml.escreverAtributo("id", contexto.contexto)
xml.escreverInicioElemento("xbrli:entity")
xml.escreverInicioElemento("xbrli:identifier")
xml.escreverAtributo("scheme", "siconfi.tesouro.gov.br")
xml.escreverTexto(codigoMunicipio)
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:segment")
xml.escreverInicioElemento("xbrldi:explicitMember")
xml.escreverAtributo("dimension", contexto.dimension)
xml.escreverTexto(contexto.label)
xml.escreverFimElemento()
se (contexto.dimension2 != nulo)

{ xml.escreverInicioElemento("xbrldi:explicitMember") xml.escreverAtributo("dimension", contexto.dimension2) xml.escreverTexto(contexto.label2) xml.escreverFimElemento() }
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:period")
xml.escreverInicioElemento("xbrli:startDate")
xml.escreverTexto(dataInicial)
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:endDate")
xml.escreverTexto(dataFinal)
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverFimElemento()
}
//fFim geração contextos

//gera tag final
xml.escreverInicioElemento("xbrli:context")
xml.escreverAtributo("id", "C3000")
xml.escreverInicioElemento("xbrli:entity")
xml.escreverInicioElemento("xbrli:identifier")
xml.escreverAtributo("scheme", "siconfi.tesouro.gov.br")
xml.escreverTexto(codigoMunicipio)
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:period")
xml.escreverInicioElemento("xbrli:startDate")
xml.escreverTexto(dataInicial)
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:endDate")
xml.escreverTexto(dataFinal)
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverFimElemento()

//Geração da tag BRL/UNIT
xml.escreverInicioElemento("xbrli:unit")
xml.escreverAtributo("id", "BRL")
xml.escreverInicioElemento("xbrli:measure")
xml.escreverTexto("iso4217:BRL")
xml.escreverFimElemento()
xml.escreverFimElemento()

//Geração dos Fatos
percorrer(listaFatos)

{ fatos -> xml.escreverInicioElemento(fatos.fato) xml.escreverAtributo("contextRef", fatos.contexto) xml.escreverAtributo("decimals", "2") xml.escreverAtributo("unitRef", "BRL") xml.escreverTexto(Numeros.arredonda(fatos.valor,2)+"") xml.escreverFimElemento() }
//Fim Geração Fatos

xml.escreverFimElemento()
xml.escreverFimDocumento()
//Fim Arquivo xml


Resultado.arquivo(xml)//Parâmetros a serem inseridos
exercicio = 2018
codigoMunicipio = "4204251EX"
///
entidade = nulo
consolidade = "S"
dataInicial = exercicio + "-01-01"
dataFinal = exercicio + "-12-31"
listaContexto = []
listaFatos = []


//Chamada Componentes dos contextos
componente = c1
dadosContexto = componente.dadosContexto(exercicio);
listaContexto = dadosContexto

componente = c2
dadosContexto = componente.dadosContexto(exercicio);
listaContexto += dadosContexto

componente = c3
dadosContexto = componente.dadosContexto(exercicio);
listaContexto += dadosContexto

componente = c4;
dadosContexto = componente.dadosContexto(exercicio);
listaContexto += dadosContexto

componente = c5;
dadosContexto = componente.dadosContexto(exercicio);
listaContexto += dadosContexto
//Fim da chamada dos contextos

//Chamada Componentes dos fatos

componente = cIab;
dadosAnexoIAB = componente.dadosAnexoIAB(exercicio);
listaFatos = dadosAnexoIAB

componente = cIc;
dadosAnexoIC = componente.dadosAnexoIC(exercicio);
listaFatos += dadosAnexoIC

componente = cId;
dadosAnexoID = componente.dadosAnexoID(exercicio);
listaFatos += dadosAnexoID

componente = cIe;
dadosAnexoIE = componente.anexoIE(exercicio);
listaFatos += dadosAnexoIE

componente = cIf;
dadosAnexoIF = componente.dadosAnexoIF(exercicio);
listaFatos += dadosAnexoIF

componente = cIg;
dadosAnexoIG = componente.anexoIG(exercicio);
listaFatos += dadosAnexoIG

componente = cIhi;
dadosAnexoIHI = componente.dadosAnexoIHI(exercicio);
listaFatos += dadosAnexoIHI


//Início do earquivo xml
xml = Arquivo.novo("instancia_DCA.xml", "xml", [indentar:"S"])
xml.escreverInicioDocumento("UTF-8")
xml.escreverInicioElemento("xbrli:xbrl")

//cabeçaho
xml.escreverAtributo("xmlns:iso4217", "http://www.xbrl.org/2003/iso4217")
xml.escreverAtributo("xmlns:link", "http://www.xbrl.org/2003/linkbase")
xml.escreverAtributo("xmlns:siconfi-cor", "http://fazenda.gov.br/siconfi/cor/ic/siconfi-cor_2018-12-31")
xml.escreverAtributo("xmlns:siconfi-dim", "http://fazenda.gov.br/siconfi/cor/dim/siconfi-dim_2018-12-31")
xml.escreverAtributo("xmlns:xbrldi", "http://xbrl.org/2006/xbrldi")
xml.escreverAtributo("xmlns:xbrli", "http://www.xbrl.org/2003/instance")
xml.escreverAtributo("xmlns:xlink", "http://www.w3.org/1999/xlink")
xml.escreverAtributo("xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance")
xml.escreverAtributo("xsi:schemaLocation", "http://xbrl.org/2006/xbrldi http://www.xbrl.org/2006/xbrldi-2006.xsd")

xml.escreverInicioElemento("link:schemaRef")
xml.escreverAtributo("xlink:href", "SICONFI/rep/dca/ep_dcamunicipios/siconfi-dcamunicipios_2018-12-31.xsd")
xml.escreverAtributo("xlink:type", "simple")
xml.escreverFimElemento()
//fim cabeçalho

//Contexto Fixo
xml.escreverInicioElemento("xbrli:context")
xml.escreverAtributo("id", "C1")
xml.escreverInicioElemento("xbrli:entity")
xml.escreverInicioElemento("xbrli:identifier")
xml.escreverAtributo("scheme", "siconfi.tesouro.gov.br")
xml.escreverTexto(codigoMunicipio)
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:period")
xml.escreverInicioElemento("xbrli:instant")
xml.escreverTexto(dataFinal)
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverFimElemento()


//geração dos contextos
percorrer(listaContexto){ contexto ->
xml.escreverInicioElemento("xbrli:context")
xml.escreverAtributo("id", contexto.contexto)
xml.escreverInicioElemento("xbrli:entity")
xml.escreverInicioElemento("xbrli:identifier")
xml.escreverAtributo("scheme", "siconfi.tesouro.gov.br")
xml.escreverTexto(codigoMunicipio)
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:segment")
xml.escreverInicioElemento("xbrldi:explicitMember")
xml.escreverAtributo("dimension", contexto.dimension)
xml.escreverTexto(contexto.label)
xml.escreverFimElemento()
se (contexto.dimension2 != nulo){ xml.escreverInicioElemento("xbrldi:explicitMember") xml.escreverAtributo("dimension", contexto.dimension2) xml.escreverTexto(contexto.label2) xml.escreverFimElemento() }
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:period")
xml.escreverInicioElemento("xbrli:startDate")
xml.escreverTexto(dataInicial)
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:endDate")
xml.escreverTexto(dataFinal)
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverFimElemento()
}
//fFim geração contextos

//gera tag final
xml.escreverInicioElemento("xbrli:context")
xml.escreverAtributo("id", "C3000")
xml.escreverInicioElemento("xbrli:entity")
xml.escreverInicioElemento("xbrli:identifier")
xml.escreverAtributo("scheme", "siconfi.tesouro.gov.br")
xml.escreverTexto(codigoMunicipio)
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:period")
xml.escreverInicioElemento("xbrli:startDate")
xml.escreverTexto(dataInicial)
xml.escreverFimElemento()
xml.escreverInicioElemento("xbrli:endDate")
xml.escreverTexto(dataFinal)
xml.escreverFimElemento()
xml.escreverFimElemento()
xml.escreverFimElemento()


//Geração da tag BRL/UNIT
xml.escreverInicioElemento("xbrli:unit")
xml.escreverAtributo("id", "BRL")
xml.escreverInicioElemento("xbrli:measure")
xml.escreverTexto("iso4217:BRL")
xml.escreverFimElemento()
xml.escreverFimElemento()

//Geração dos Fatos
percorrer(listaFatos){ fatos -> xml.escreverInicioElemento(fatos.fato) xml.escreverAtributo("contextRef", fatos.contexto) xml.escreverAtributo("decimals", "2") xml.escreverAtributo("unitRef", "BRL") xml.escreverTexto(Numeros.arredonda(fatos.valor,2)+"") xml.escreverFimElemento() }
//Fim Geração Fatos

xml.escreverFimElemento()
xml.escreverFimDocumento()
//Fim Arquivo xml

Resultado.arquivo(xml)