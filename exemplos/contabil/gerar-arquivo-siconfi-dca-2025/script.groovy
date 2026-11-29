try{

  //Parâmetros a serem inseridos
  exercicio = parametros.exercicio.valor
  codigoMunicipio = parametros.codigoMunicipio.valor
  
  //Ajustando os parâmetros
  consolidado = "S"
  dataInicial = exercicio + "-01-01"
  dataFinal = exercicio + "-12-31"
  
  listaEntidade = [];
  fonteEntidades = Dados.suite.licenciamento.v1.entidades;
  for(e in fonteEntidades.busca(campos:"id",criterio: "id > 0")){ listaEntidade << e.id }
  
  // @mostraLog: Passar true mostrar os logs para debbug.
  mostraLog = true;
  
  listaContexto = []
  listaFatos = []
  
  //Chamada Componentes dos contextos
  componente = importar "componente_siconfi_dca_2025_1";
  dadosContexto = componente.dadosContexto(exercicio);
  listaContexto = dadosContexto
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_2025_1" }
  
  componente = importar "componente_siconfi_dca_2025_2";
  dadosContexto = componente.dadosContexto(exercicio);
  listaContexto += dadosContexto
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_2025_2" }
  
  componente = importar "componente_siconfi_dca_2025_3";
  dadosContexto = componente.dadosContexto(exercicio);
  listaContexto += dadosContexto
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_2025_3" }
  
  componente = importar "componente_siconfi_dca_2025_4";
  dadosContexto = componente.dadosContexto(exercicio);
  listaContexto += dadosContexto
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_2025_4" }
  
  componente = importar "componente_siconfi_dca_2025_5";
  dadosContexto = componente.dadosContexto(exercicio);
  listaContexto += dadosContexto
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_2025_5" }
  //Fim da chamada dos contextos
  
  
  //Chamada Componentes dos fatos
  componente = importar "componente_siconfi_dca_iab_2025";
  dadosAnexoIAB = componente.dadosAnexoIAB(exercicio: exercicio, mostraLog: mostraLog);
  listaFatos = dadosAnexoIAB
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_iab_2025" }
  
  componente = importar "componente_siconfi_dca_ic_2025";
  dadosAnexoIC = componente.dadosAnexoIC(exercicio);
  listaFatos += dadosAnexoIC
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_ic_2025" }
  
  componente = importar "componente_siconfi_dca_id_2025";
  dadosAnexoID = componente.anexoID(exercicio,listaEntidade);
  listaFatos += dadosAnexoID
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_id_2025" }
  
  componente = importar "componente_siconfi_dca_ie_2025";
  dadosAnexoIE = componente.anexoIE(exercicio,consolidado,listaEntidade);
  listaFatos += dadosAnexoIE
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_ie_2025" }
  
  componente = importar "componente_siconfi_dca_if_2025";
  dadosAnexoIF = componente.anexoIF(exercicio,consolidado,listaEntidade);
  listaFatos += dadosAnexoIF
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_if_2025" }
  
  componente = importar "componente_siconfi_dca_ig_2025";
  dadosAnexoIG = componente.anexoIG(exercicio,consolidado,listaEntidade);
  listaFatos += dadosAnexoIG
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_ig_2025" }
  
  componente = importar "componente_siconfi_dca_ihi_2025";
  dadosAnexoIHI = componente.dadosAnexoIHI(exercicio: exercicio, consolidado: consolidado, mostraLog: mostraLog);
  listaFatos += dadosAnexoIHI
  if(mostraLog){ imprimir "Importado: componente_siconfi_dca_ihi_2025" }
  //Fim da chamada dos fatos
  
  if(mostraLog){ imprimir "listaFatos: " + listaFatos }
  
  //Início do earquivo xml
  xml = Arquivo.novo("instancia_DCA.xml", "xml", [indentar:"S"])
  xml.escreverInicioDocumento("UTF-8")
  xml.escreverInicioElemento("xbrli:xbrl")
  
  //cabeçaho
  xml.escreverAtributo("xmlns:iso4217", "http://www.xbrl.org/2003/iso4217")
  xml.escreverAtributo("xmlns:link", "http://www.xbrl.org/2003/linkbase")
  xml.escreverAtributo("xmlns:siconfi-cor", "http://fazenda.gov.br/siconfi/cor/ic/siconfi-cor_2025-12-31")
  xml.escreverAtributo("xmlns:siconfi-dim", "http://fazenda.gov.br/siconfi/cor/dim/siconfi-dim_2025-12-31")
  xml.escreverAtributo("xmlns:xbrldi", "http://xbrl.org/2006/xbrldi")
  xml.escreverAtributo("xmlns:xbrli", "http://www.xbrl.org/2003/instance")
  xml.escreverAtributo("xmlns:xlink", "http://www.w3.org/1999/xlink")
  xml.escreverAtributo("xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance")
  xml.escreverAtributo("xsi:schemaLocation", "http://xbrl.org/2006/xbrldi http://www.xbrl.org/2006/xbrldi-2006.xsd")
  
  xml.escreverInicioElemento("link:schemaRef")
    xml.escreverAtributo("xlink:href", "SICONFI/rep/dca/ep_dcamunicipios/siconfi-dcamunicipios_2025-12-31.xsd")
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
      
      se(contexto.dimension2 != nulo){ 
        xml.escreverInicioElemento("xbrldi:explicitMember") 
        xml.escreverAtributo("dimension", contexto.dimension2) 
        xml.escreverTexto(contexto.label2)
        xml.escreverFimElemento() 
      }
    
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
  percorrer(listaFatos){ fatos -> 
    xml.escreverInicioElemento(fatos.fato) 
    xml.escreverAtributo("contextRef", fatos.contexto) 
    xml.escreverAtributo("decimals", "2") 
    xml.escreverAtributo("unitRef", "BRL") 
    xml.escreverTexto(Numeros.arredonda(fatos.valor,2)+"") 
    xml.escreverFimElemento() 
  }
  //Fim Geração Fatos
  
  xml.escreverFimElemento()
  xml.escreverFimDocumento()
  //Fim Arquivo xml
  
  Resultado.arquivo(xml)

}catch(msgError){

  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'

  notificacoesUtil.setMsgError(tipo: "SICONFI-DCA", isMsgApp: true, exercicio: parametros.exercicio.valor);
  suspender("${msgError.toString()}");

}