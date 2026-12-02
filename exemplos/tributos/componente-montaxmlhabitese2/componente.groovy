montarXmlHabitese = { emailUsuario, habitesesIds, user ->
  
  assinador = importar "assinar_xml";
  
  html = Arquivo.novo('erros-habitese.html', 'txt');
  html.escrever('<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd"><html xmlns="http://www.w3.org/1999/xhtml"><head>    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>    <title>Consulta de lotes - Sisobra</title>    <meta name="viewport" content="width=device-width, initial-scale=1.0"/></head><body style="margin: 0; padding: 0; font-family: Tahoma;"><table align="center" border="0" cellpadding="0" cellspacing="0" width="60%"       style="min-width: 650px; margin-top: 20px; color: #222; font-size: 14px;">    <tr>        <td colspan="2" style="padding: 40px 20px 0px 20px;">Segue abaixo a relação de obras que possuem dados a serem ajustados para envio ao SISOBRA<br></td>')
  html.escrever('<tr><td colspan="2" bgcolor="#ffffff" style="padding: 20px 20px 40px 20px;"><table border="1" bordercolor="#888888" cellpadding="8" cellspacing="0" width="100%"><tr><th align="left">Obra</th><th align="left">Descrição</th></tr>')
  
  csv = Arquivo.novo('erros-habitese.csv', 'txt');
  
  hashZip = Datas.hoje().formatar('yyyy-MM-dd').toString() + Datas.hoje().formatar('HH:mm:ss').toString();
  zip = Arquivo.novo('Habitese-' + hashZip +'.zip', 'zip', [encoding: 'UTF-8']);
  
  ERROR = Arquivo.novo('HABITESE-ERROS.txt', 'txt');
  xml = Arquivo.novo('[SISOBRA] Habitese', 'xml', [indentar: 'N', encoding: 'UTF-8']);
  
  FonteTributos = Dados.tributos.v2;
  
  xmlHabitese = '';
  erros = '';
  countError = 0;
  habiteses = [];
  tamanhoArquivo = [];
  idx = 0;
  fileVersion = 0;
  version = "1.03";
  regex = ['.1', '.2', '.3', '.4', '.5', '.6', '.7', '.8', '.9'];
  
  percorrer(habitesesIds) {
    id ->
    
    hab = FonteTributos.documentos.busca(criterio: "id = ${id}")[0];
    obra = FonteTributos.obras.busca(criterio: "id = ${hab.idObra}")[0];
    
    numeroHabitese = hab.nroDocumento + "/" + hab.anoDocumento;
    
    existsEnvio = FonteTributos.loteEnvioSisobra.consultaDocumentoReceita.busca(parametros: [documento : "habitese", numero : numeroHabitese , ano : hab.anoDocumento] , primeiro : true);
    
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
      
      xmlHabitese = xmlHabitese + "<tipoHabitese>${hab.tipoHabitese.valor.toLowerCase()}</tipoHabitese>"
      
      se(!Caracteres.vazio(obra.observacao)) {
        observacaoTruncado = Caracteres.esquerda(obra.observacao, 100)
        xmlHabitese = xmlHabitese + "<observacao>${observacaoTruncado}</observacao>"
      }
      
      unidadeMedida = obra.unidadeMedida.valor == 'OUTROS' ? 'Outros' : obra.unidadeMedida.valor;
      xmlHabitese = xmlHabitese + "<unidadeMedida>${unidadeMedida}</unidadeMedida>"
      se(unidadeMedida != 'M2') {
        medidaFormatada = obra.medida.toString();
        med = medidaFormatada.direita(2);
        se(med in (regex)){
          medidaFormatada = medidaFormatada + '0';
        }
        xmlHabitese = xmlHabitese + "<valorUnidadeMedida>${medidaFormatada}</valorUnidadeMedida>"
      }
      
      
      //Inicia a montagem das areas a serem enviadas de cada obra
      areaInexistente = FonteTributos.obras.sisobra.novo.busca(criterio: "idObra = ${obra.id}", primeiro: true);
      se(!areaInexistente && unidadeMedida == 'M2'){
        erro = "A obra ${obra.codigo} não possui as informações referentes ao SISOBRA.";
        erros = erros + erro;
        html.escrever('<tr><td>' + "${obra.codigo}" + '</td><td>A obra não possui as informações referentes ao SISOBRA</td></tr>');
        csv.escrever("${id}; ${obra.codigo}; ${erro}\n");
        countError = countError + 1;
      }
      se (countError == 0) {
        areas = FonteTributos.obras.sisobra.novo.busca(criterio: "idObra = ${obra.id}", ordenacao: "tipoArea desc");
        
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
                "<areaCoberta>${Numeros.arredonda(area.areaCoberta, 2)}</areaCoberta>" +
                "<areaDescoberta>${Numeros.arredonda(area.areaDescoberta, 2)}</areaDescoberta>" +
                "</areaComplementar>"
            }
          }
          xmlHabitese = xmlHabitese + "</area>"
        }
        imprimir "obra.id: "+ obra.id;
        alvara = FonteTributos.emissaoAlvara.busca(parametros: [idObra: obra.id], criterio : "situacaoAlvara = 'EMITIDO'", ordenacao:"nroDocumento desc", primeiro:true);
        imprimir "alvara: " + alvara;
        se (!alvara){ // Quando documento emitido em outro sistema
          filtroAlvara = "natureza = 'ALVARA_OBRA' and idObra = ${obra.id} and cancelado = false";
          alvara = FonteTributos.documentos.busca(criterio: filtroAlvara, ordenacao: "nroDocumento desc", primeiro:true);
          se (alvara){
            numeroAlvara = alvara.nroDocumento + "/" + alvara.anoDocumento;
            anoAlvara = alvara.anoDocumento;
          }
        }senao {
          numeroAlvara = alvara.nroDocumento + "/" + alvara.ano;
          anoAlvara = alvara.ano;
        }
        imprimir "alvaraDocumentos: " + alvara;
        
        se(alvara.nroDocumento != nulo && alvara.dtEmissao != nulo){

          existsEnvioAlvara = FonteTributos.loteEnvioSisobra.consultaDocumentoReceita.busca(parametros: [documento : "alvara", numero : numeroAlvara , ano : anoAlvara] , primeiro : true);
          imprimir existsEnvioAlvara;
          
          sucessAlvara = existsEnvioAlvara.xml;
          se(sucessAlvara.expressao(~/<codRetorno>ER/).encontrouPadrao()){
            erro = "O habitese referente a obra ${obra.codigo} não possui alvará registrado na receita federal.";
            erros = erros + erro;
            html.escrever('<tr><td>' + "${obra.codigo}" + '</td><td>O habitese referente a obra não possui alvará registrado na receita federal.</td></tr>');
        	csv.escrever("${id}; ${obra.codigo}; ${erro}\n");
            countError = countError + 1;
          }
          dtAlvara = alvara.dtEmissao.formatar('yyyy-MM-dd');
          xmlHabitese = xmlHabitese + "<numeroAlvara>${numeroAlvara}</numeroAlvara>"
          xmlHabitese = xmlHabitese + "<dataAlvara>${dtAlvara}</dataAlvara>"
        }senao{
          erro = "O habitese referente a obra ${obra.codigo} não possui alvará emitido.";
          erros = erros + erro;
          html.escrever('<tr><td>' + "${obra.codigo}" + '</td><td>A obra não possui alvará emitido para ser vinculado ao habitese.</td></tr>');
          csv.escrever("${id}; ${obra.codigo}; ${erro}\n");
          countError = countError + 1;
        }
        
        xmlHabitese = xmlHabitese + "</infHabitese>"+
          "</Habitese>";
        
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
      .expressao(~/&(?!amp;|lt;|gt;|quot;|apos;)/).substituirPor("&amp;");
      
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
  
  se(tamanhoArquivo.size > 0){
    
    xmlfinal = "<sisobraPref versao='${version}'>" + habiteses.join('') + "</sisobraPref>";
    
    //Remove Caracteres Especiais
    xmlfinal = xmlfinal.expressao(~/[à|á|ã|â]/).substituirPor("a")
    .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
    .expressao(~/[é|ê]/).substituirPor("e")
    .expressao(~/[É|É]/).substituirPor("E")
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
    .expressao(~/&(?!amp;|lt;|gt;|quot;|apos;)/).substituirPor("&amp;");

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
      assinador.montarAssinatura('[SISOBRA] Habitese', 'Habitese', 'infHabitese', zip, 'LOTE', true, user);
     }senao {
       ERROR.escrever(erros);
      //Resultado.arquivo(ERROR);
       Resultado.arquivo(html);
       Resultado.arquivo(csv);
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
    se(erros != ''){
      ERROR.escrever(erros);
      //Resultado.arquivo(ERROR);
      Resultado.arquivo(html);
      Resultado.arquivo(csv);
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
    }senao {
      Notificacao.nova("[Sisobra] Não existem habiteses pendentes de envio para a competência informada.").para(usuario.id).enviar();
    }
  }
}

Scripts.exportar(montarXmlHabitese: montarXmlHabitese);