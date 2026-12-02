/*
dataBase: Data base para definir qual competencia sera enviada
*/
montarXmlHabitese = { dataBase, emailUsuario, codigoObras, user ->
  
  assinador = importar "assinar_xml";
  
  html = Arquivo.novo('erros-habitese.html', 'txt');
  html.escrever('<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd"><html xmlns="http://www.w3.org/1999/xhtml"><head>    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>    <title>Consulta de lotes - Sisobra</title>    <meta name="viewport" content="width=device-width, initial-scale=1.0"/></head><body style="margin: 0; padding: 0; font-family: Tahoma;"><table align="center" border="0" cellpadding="0" cellspacing="0" width="60%"       style="min-width: 650px; margin-top: 20px; color: #222; font-size: 14px;">    <tr>        <td colspan="2" style="padding: 40px 20px 0px 20px;">Segue abaixo a relação de obras que possuem dados a serem ajustados para envio ao SISOBRA<br></td>')
  html.escrever('<tr><td colspan="2" bgcolor="#ffffff" style="padding: 20px 20px 40px 20px;"><table border="1" bordercolor="#888888" cellpadding="8" cellspacing="0" width="100%"><tr><th align="left">Obra</th><th align="left">Descrição</th></tr>')
  
  hashZip = Datas.hoje().formatar('yyyy-MM-dd').toString() + Datas.hoje().formatar('HH:mm:ss').toString();
  zip = Arquivo.novo('Habitese-' + hashZip +'.zip', 'zip', [encoding: 'UTF-8']);
  
  ERROR = Arquivo.novo('HABITESE-ERROS.txt', 'txt');
  xml = Arquivo.novo('[SISOBRA] Habitese', 'xml', [indentar: 'N', encoding: 'UTF-8']);
  
  FonteTributos = Dados.tributos.v2;
  
  competenciaAtual = dataBase;
  ultimoDiaMes = competenciaAtual != 2 ? 31 : 28;
  xmlHabitese = '';
  erros = '';
  countError = 0;
  habiteses = [];
  tamanhoArquivo = [];
  idx = 0;
  fileVersion = 0;
  version = "1.01";
  regex = ['.1', '.2', '.3', '.4', '.5', '.6', '.7', '.8', '.9'];
  
  inicioCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), 1).formatar('yyyy-MM-dd');
  finalCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), ultimoDiaMes).formatar('yyyy-MM-dd');
  
  se(codigoObras.size > 0){
    filtroCodigo = codigoObras.join(", ");
    inicioCompetencia = Datas.data(1900,1 ,1 ).formatar('yyyy-MM-dd');
    finalCompetencia = Datas.data(2050,1 ,1 ).formatar('yyyy-MM-dd');
    idObras = FonteTributos.obras.sisobras.busca(parametros: [dtInicial: inicioCompetencia, dtFinal: finalCompetencia], criterio : "codigo in (${filtroCodigo})");
  }senao{
    idObras = FonteTributos.obras.sisobras.busca(parametros: [dtInicial: inicioCompetencia, dtFinal: finalCompetencia]);
  }
  
  percorrer(idObras) {
    obras ->
    
    imprimir obras
    
    habitese = FonteTributos.obra.habitese.busca(parametros: [idObra: obras.id], criterio: "dtEmissao >= ${inicioCompetencia} and dtEmissao <= ${finalCompetencia} and situacaoHabitese != 'CANCELADO'");
    
    percorrer(habitese) {
      hab ->
      
      obra = FonteTributos.obras.busca(criterio: "id = ${hab.idObra}");
      
      percorrer(obra) {
        ob ->
        
        numeroHabitese = hab.nroDocumento + "/" + hab.ano;
        
        existsEnvio = FonteTributos.loteEnvioSisobra.consultaDocumentoReceita.busca(parametros: [documento : "habitese", numero : numeroHabitese , ano : hab.ano] , primeiro : true);
        
        sucess = existsEnvio.xml;
        se(!sucess.expressao(~/<codRetorno>IN001/).encontrouPadrao()){
          
          //Formata o numero do documento a ser enviado na Tag infHabitese
          numeroDoc = ("" + hab.nroDocumento).subTexto(0, 7);
          idInfHabitese  =  Caracteres.repetir("0", 7 - numeroDoc.tamanho()) + numeroDoc;
          
          //Inicia a montagem do XML
          xmlHabitese = "<Habitese>" +
            "<infHabitese Id='id${idInfHabitese}'>" +
            "<numeroHabitese>${numeroHabitese}</numeroHabitese>"+
            "<dataHabitese>${Datas.formatar(hab.dtEmissao, 'yyyy-MM-dd')}</dataHabitese>"
          
          xmlHabitese = xmlHabitese + "<dataFinalObra>${Datas.formatar(hab.dtEmissao, 'yyyy-MM-dd')}</dataFinalObra>"
//TRIB-54552 - Protasio
//          se(ob.dataLiberacao != nulo && Datas.formatar(ob.dataLiberacao, "yyyy-MM-dd") != '1800-01-01') {
//            xmlHabitese = xmlHabitese + "<dataFinalObra>${Datas.formatar(ob.dataLiberacao, 'yyyy-MM-dd')}</dataFinalObra>"
//          }
          
          xmlHabitese = xmlHabitese + "<tipoHabitese>${hab.tipo.valor.toLowerCase()}</tipoHabitese>"
          
          se(!Caracteres.vazio(ob.observacao)) {
            xmlHabitese = xmlHabitese + "<observacao>${Caracteres.esquerda(ob.observacao, 100)}</observacao>"
          }
          
          unidadeMedida = ob.unidadeMedida.valor == 'OUTROS' ? 'Outros' : ob.unidadeMedida.valor;
          xmlHabitese = xmlHabitese + "<unidadeMedida>${unidadeMedida}</unidadeMedida>"
          se(unidadeMedida != 'M2') {
            medidaFormatada = ob.medida.toString();
            med = medidaFormatada.direita(2);
            se(med in (regex)){
              medidaFormatada = medidaFormatada + '0';
            }
            xmlHabitese = xmlHabitese + "<valorUnidadeMedida>${medidaFormatada}</valorUnidadeMedida>"
          }
          
          
          //Inicia a montagem das areas a serem enviadas de cada obra
          areaInexistente = FonteTributos.obras.sisobra.novo.busca(criterio: "idObra = ${ob.id}", primeiro: true);
          
          se(!areaInexistente && unidadeMedida == 'M2'){
            erros = erros + "A obra ${ob.codigo} não possui as informações refente ao SISOBRA."
            html.escrever('<tr><td>' + "${ob.codigo}" + '</td><td>A obra não possui as informações refente ao SISOBRA</td></tr>');
            countError = countError + 1;
          }
          
          areas = FonteTributos.obras.sisobra.novo.busca(criterio: "idObra = ${ob.id}", ordenacao: "tipoArea desc");
          
          se(unidadeMedida == 'M2'){
            xmlHabitese = xmlHabitese + "<area>"
            
            percorrer(areas) {
              area ->
              se(area.tipoArea.valor == 'PRINCIPAL') {
                
                areaFormatada = area.area.toString();
                format = areaFormatada.direita(2);
                se(format in (regex)){
                  areaFormatada = areaFormatada + '0';
                }
                
                xmlHabitese = xmlHabitese + "<areaPrincipal>" +
                  "<categoria>${area.categoria.valor.toLowerCase()}</categoria>" +
                  "<destinacao>${area.destinacao.valor.toLowerCase()}</destinacao>" +
                  "<tipoObra>${area.tipoObra.valor.toLowerCase()}</tipoObra>" +
                  "<area>${areaFormatada}</area>" +
                  "</areaPrincipal>"
              }
              
              se(area.tipoArea.valor == 'COMPLEMENTAR') {
                xmlHabitese = xmlHabitese + "<areaComplementar>" +
                  "<categoria>${area.categoria.valor.toLowerCase()}</categoria>" +
                  "<destinacao>${area.destinacao.valor.toLowerCase()}</destinacao>" +
                  "<tipoObra>${area.tipoObra.valor.toLowerCase()}</tipoObra>" +
                  "<tipoAreaComplementar>${area.tipoAreaComplementar.valor.toLowerCase()}</tipoAreaComplementar>" +
                  "<areaCoberta>${area.areaCoberta}</areaCoberta>" +
                  "<areaDescoberta>${area.areaDescoberta}</areaDescoberta>" +
                  "</areaComplementar>"
              }
            }
            xmlHabitese = xmlHabitese + "</area>"
          }
          
          alvara = FonteTributos.documentos.busca(criterio : "idObra = ${ob.id} and cancelado = false and natureza = 'ALVARA_OBRA'", ordenacao:"nroDocumento desc", primeiro:true);
          
          se(alvara.nroDocumento != nulo && alvara.dtEmissao != nulo){
            
            numeroAlvara = alvara.nroDocumento + "/" + alvara.anoDocumento;
            anoAlvara = alvara.anoDocumento;
            
            existsEnvioAlvara = FonteTributos.loteEnvioSisobra.consultaDocumentoReceita.busca(parametros: [documento : "alvara", numero : numeroAlvara , ano : anoAlvara] , primeiro : true);
            imprimir "existsEnvioAlvara: " + existsEnvioAlvara;
            
            sucessAlvara = existsEnvioAlvara.xml;
            se(sucessAlvara.expressao(~/<codRetorno>ER/).encontrouPadrao()){
              erros = erros + "O habitese referente a obra ${ob.codigo} não possui alvará registrado na receita federal."
              html.escrever('<tr><td>' + "${ob.codigo}" + '</td><td>O habitese referente a obra não possui alvará registrado na receita federal.</td></tr>');
              countError = countError + 1;
            }
            
            dtAlvara = alvara.dtEmissao.formatar('yyyy-MM-dd');
            xmlHabitese = xmlHabitese + "<numeroAlvara>${numeroAlvara}</numeroAlvara>"
            xmlHabitese = xmlHabitese + "<dataAlvara>${dtAlvara}</dataAlvara>"
          }senao{
            erros = erros + "O habitese referente a obra ${ob.codigo} não possui alvará emitido."
            html.escrever('<tr><td>' + "${ob.codigo}" + '</td><td>A obra não possui alvará emitido para ser vinculado ao habitese.</td></tr>');
            countError = countError + 1;
          }
          
          xmlHabitese = xmlHabitese + "</infHabitese>"+
            "</Habitese>";
          
          se(countError == 0){
            habiteses << xmlHabitese;
            tamanhoArquivo << habiteses;
            idx += 1;
          }
          countError = 0;
        }
        
        //Verifica a quantidade maxima de registros que pode ser enviada em cada lote
        se(idx == 20){
          xmlfinal = "<sisobraPref versao='${version}'>" + habiteses.join('') + "</sisobraPref>";
          
          //Remove Caracteres Especiais
          xmlfinal = xmlfinal.expressao(~/[à|á|ã|â]/).substituirPor("a")
          .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
          .expressao(~/[é|ê]/).substituirPor("e")
          .expressao(~/[É|É]/).substituirPor("E")
          .expressao(~/[É|É]/).substituirPor("")
          .expressao(~/[í]/).substituirPor("i")
          .expressao(~/[Í]/).substituirPor("I")
          .expressao(~/[õ|ó|ô]/).substituirPor("o")
          .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
          .expressao(~/[ü|ú]/).substituirPor("u")
          .expressao(~/[Ú|Ü]/).substituirPor("U")
          .expressao(~/[ç]/).substituirPor("c")
          .expressao(~/[Ç]/).substituirPor("C")
          .expressao(~/[º]/).substituirPor(" ")
          .expressao(~/[ª]/).substituirPor(" ")
          .expressao(~/[²]/).substituirPor("")
          .expressao(~/[\n]/).substituirPor("")
          .expressao(~/[¶]/).substituirPor("")
          .expressao(~/[\x00-\x1F\x7F-\xFF]/).substituirPor("");
          
          xml.escreverInicioDocumento('UTF-8', '1.0');
          xml.escrever(xmlfinal);
          xml.fechar();
          fileVersion += 1;
          zip.adicionar(xml, "[SISOBRA] Habitese[${fileVersion}]${hashZip}.xml");
          habiteses = [];
          xmlfinal = '';
          xmlHabitese = '';
          xml = Arquivo.novo('[SISOBRA] Habitese', 'xml', [indentar: 'N'])
          idx = 0;
        }
      }
    }
  }
  
  se(tamanhoArquivo.size > 0){
    
    xmlfinal = "<sisobraPref versao='${version}'>" + habiteses.join('') + "</sisobraPref>";
    
    //Remove Caracteres Especiais
    xmlfinal = xmlfinal.expressao(~/[à|á|ã|â]/).substituirPor("a")
    .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
    .expressao(~/[é|ê]/).substituirPor("e")
    .expressao(~/[É|É]/).substituirPor("E")
    .expressao(~/[É|É]/).substituirPor("")
    .expressao(~/[í]/).substituirPor("i")
    .expressao(~/[Í]/).substituirPor("I")
    .expressao(~/[õ|ó|ô]/).substituirPor("o")
    .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
    .expressao(~/[ü|ú]/).substituirPor("u")
    .expressao(~/[Ú|Ü]/).substituirPor("U")
    .expressao(~/[ç]/).substituirPor("c")
    .expressao(~/[Ç]/).substituirPor("C")
    .expressao(~/[º]/).substituirPor(" ")
    .expressao(~/[ª]/).substituirPor(" ")
    .expressao(~/[²]/).substituirPor("")
    .expressao(~/[\n]/).substituirPor("")
    .expressao(~/[¶]/).substituirPor("")
    .expressao(~/[\x00-\x1F\x7F-\xFF]/).substituirPor("");
    
    se(erros == ''){
      fileVersion += 1;
      xml.escreverInicioDocumento('UTF-8', '1.0');
      xml.escrever(xmlfinal);
      xml.fechar();
      
      se(idx > 0){
        zip.adicionar(xml, "[SISOBRA] Habitese[${fileVersion}]${hashZip}.xml");
      }
      
      Resultado.nome('Habitese-' + hashZip +'.zip')
      Resultado.arquivo(zip);
      assinador.montarAssinatura('Habitese-' + hashZip +'.zip', 'Habitese', 'infHabitese', zip, 'LOTE', true, user);
    }senao{
      
      ERROR.escrever(erros);
      //Resultado.arquivo(ERROR);
      Resultado.arquivo(html);
      Notificacao.nova("Existem habiteses com informações incorretas. Favor verificar os arquivos de erros gerados.").para(usuario.id).enviar();
      
      se(emailUsuario){
        Email.novo()
        .de('betha@betha.com.br','Betha Sistemas')
        .para(emailUsuario, 'Destinatário')
        .assunto('Erros - Sisobra')
        .mensagem('Verificar os erros gerados na execução de envio ao Sisobra')
        .anexarArquivo(html, 'habitese-erros.html')
        .enviar()
      }
    }
  }senao{
    Notificacao.nova("[Sisobra] Não existem habiteses pendentes de envio para a competência informada.").para(usuario.id).enviar();
  }
}

Scripts.exportar(montarXmlHabitese: montarXmlHabitese);