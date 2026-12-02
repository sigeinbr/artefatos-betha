/*
dataBase: Data base para definir qual competencia sera enviada
*/
montarXmlAlteracaoSituacao= { dataBase, emailUsuario, codigoObras, user -> 
  
  assinador = importar "assinar_xml";
  
  html = Arquivo.novo('erros-alteracao.html', 'txt');
  html.escrever('<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd"><html xmlns="http://www.w3.org/1999/xhtml"><head>    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>    <title>Consulta de lotes - Sisobra</title>    <meta name="viewport" content="width=device-width, initial-scale=1.0"/></head><body style="margin: 0; padding: 0; font-family: Tahoma;"><table align="center" border="0" cellpadding="0" cellspacing="0" width="60%"       style="min-width: 650px; margin-top: 20px; color: #222; font-size: 14px;">    <tr>        <td colspan="2" style="padding: 40px 20px 0px 20px;">Segue abaixo a relação de obras que possuem dados a serem ajustados para envio ao SISOBRA<br></td>')
  html.escrever('<tr><td colspan="2" bgcolor="#ffffff" style="padding: 20px 20px 40px 20px;"><table border="1" bordercolor="#888888" cellpadding="8" cellspacing="0" width="100%"><tr><th align="left">Obra</th><th align="left">Descrição</th></tr>')
  
  hashZip = Datas.hoje().formatar('yyyyMMdd').toString() + Datas.hoje().formatar('HHmmss').toString();
  zip = Arquivo.novo('Alteracao-' + hashZip +'.zip', 'zip', [encoding: 'UTF-8']);
  
  ERROR = Arquivo.novo('Alteracao-erros.txt', 'txt');
  xml = Arquivo.novo('[SISOBRA] Alteracao', 'xml', [indentar: 'N', encoding: 'UTF-8'])
  
  FonteTributos = Dados.tributos.v2;
  
  competenciaAtual = dataBase;
  ultimoDiaMes = competenciaAtual != 2 ? 31 : 28;
  xmlAlteracaoSituacao = '';
  alteracoes = [];
  tamanhoArquivo = [];
  idDocsCancelados = [];
  idx = 0;
  fileVersion = 0;
  version = "1.01";
  idsObrasAlteradas = [];
  erros = '';
  countError = 0;
  protocoloDocumento = '';
  
  se(codigoObras.size > 0){
    filtroCodigo = codigoObras.join(", ");
    inicioCompetencia = Datas.data(1900,1 ,1 ).formatar('yyyy-MM-dd');
    finalCompetencia = Datas.data(2050,1 ,1 ).formatar('yyyy-MM-dd');
  }senao{
    inicioCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), 1).formatar('yyyy-MM-dd');
    finalCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), ultimoDiaMes).formatar('yyyy-MM-dd');
  }
  
  filterDocsAlterados = "documento.natureza in ('ALVARA_OBRA', 'HABITE_SE') and dtCriacao >= ${inicioCompetencia} and dtCriacao <= ${finalCompetencia}";
  docsCancelados = FonteTributos.documentos.cancelados.busca(criterio : filterDocsAlterados);
  
  percorrer(docsCancelados) { docs ->
    idDocsCancelados << docs.documento.id
  }
  
  idDocsCancelados = idDocsCancelados.unique();
  
  percorrer(idDocsCancelados) { id ->
    
    filtroCodigo = codigoObras.join(", ");
    
    se(codigoObras.size > 0){
      obraAlterada = FonteTributos.obras.busca(criterio : "codigo in (${filtroCodigo})");
      percorrer(obraAlterada){ oa->
        idsObrasAlteradas << oa.id
      }
      
      filtroObrasAlteradas = idsObrasAlteradas.join(", ");
      documentos = FonteTributos.documentos.busca(criterio: "id = ${id} and idObra in (${filtroObrasAlteradas})");  
    }senao{
      documentos = FonteTributos.documentos.busca(criterio: "id = ${id}"); 
    }
    
    percorrer(documentos){ doc ->
      
      meses = [1,2,3,4,5,6,7,8,9]
      mes = Datas.mes(doc.dtEmissao);
      se(mes in (meses)) { 
        mes = '0'+ mes;
      }
      
      //Formata o numero do documento a ser enviado na Tag infDocumento
      numeroDoc = ("" + doc.nroDocumento).subTexto(0, 7);
      idInfDocumento  =  Caracteres.repetir("0", 7 - numeroDoc.tamanho()) + numeroDoc;
      
      obra = FonteTributos.obras.busca(criterio: "id = ${doc.idObra}", primeiro: true);
      
      se(doc.cancelado == true){
        situacao = 'cancelado'
      }senao{
        situacao = 'reativado'
      }
      
      numeroDocumento = doc.nroDocumento + "/" + doc.anoDocumento;
      
      se(doc.natureza.valor == 'ALVARA_OBRA'){
        tipo = 'alvara';
        protocolo = FonteTributos.loteEnvioSisobra.consultaDocumentoReceita.busca(parametros: [documento : 'alvara', numero : numeroDocumento, ano : doc.anoDocumento], primeiro: true);
      }
      
      se(doc.natureza.valor == 'HABITE_SE'){
        tipo = 'habitese';
        protocolo = FonteTributos.loteEnvioSisobra.consultaDocumentoReceita.busca(parametros: [documento : 'habitese', numero : numeroDocumento, ano : doc.anoDocumento], primeiro: true);
      }
      
      existsEnvioDocumento = protocolo.xml;
      se(existsEnvioDocumento.expressao(~/<codRetorno>ER/).encontrouPadrao()){
        imprimir "Passou aqui 2 " + existsEnvioDocumento
        erros = erros + "O ${tipo} referente obra ${obra.codigo} não foi encontrado na receita federal.\n"
        html.escrever('<tr><td>' + "${obra.codigo}" + '</td><td>O ' + tipo +' referente a obra não foi encontrado na receita federal</td></tr>');
        countError = countError + 1;
      }senao{
        filtroRetorno = "tipo = 'LOTE' and movimentos.step = 'ASSINADO'";
        retornoAlvara = FonteTributos.loteEnvioSisobra.busca(criterio: filtroRetorno);
        
        se(tipo == 'alvara'){
          retornoAlvara.collect{retAlv -> retAlv}.each{retAlvara -> 
            retAlvara.retornoLote.alvaras.each{alvara -> 
              se(alvara.codRetorno == 'IN001' && alvara.numeroAlvara == numeroDocumento){
                protocoloDocumento = alvara.protocolo;
              }
            }
          }
        }
        
        se(tipo == 'habitese'){
          retornoAlvara.collect{retHab -> retHab}.each{retHabitese -> 
            retHabitese.retornoLote.habiteses.each{habitese -> 
              se(habitese.codRetorno == 'IN001' && habitese.numeroHabitese == numeroDocumento){
                protocoloDocumento = habitese.protocolo;
              }
            }
          }
        }
        
        se(protocoloDocumento == ''){
          erros = erros + "O protocolo de envio do ${tipo} referente obra ${obra.codigo} não foi encontrado na receita federal.\n"
          html.escrever('<tr><td>' + "${ob.codigo}" + '</td><td>O protocolo de envio do '+ tipo + ' referente a obra não foi encontrado na receita federal.</td></tr>');
          countError = countError + 1;
        }
        
        //Inicia a montagem do XML
        xmlAlteracaoSituacao = "<AlteraSituacao>"+
          "<infDocumento Id='id${idInfDocumento}'>"+
          "<tipoDocumento>${tipo}</tipoDocumento>"+
          "<numero>${numeroDocumento}</numero>"+ 
          "<situacao>${situacao}</situacao>"+
          "<numeroProtocolo>${protocoloDocumento}</numeroProtocolo>"+
          "<ano>${Datas.ano(doc.dtEmissao)}</ano>"+
          "<mes>${mes}</mes>"
        xmlAlteracaoSituacao = xmlAlteracaoSituacao + "</infDocumento>"+
          "</AlteraSituacao>";
        
        se(countError == 0){
          alteracoes << xmlAlteracaoSituacao;
          tamanhoArquivo = alteracoes;
          idx += 1;
        }
        countError = 0;
        
        //Verifica a quantidade maxima de registros que pode ser enviada em cada lote
        
        se(idx == 10){
          xmlfinal = "<sisobraPref versao='${version}'>" + alteracoes.join('') + "</sisobraPref>";
          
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
          
          zip.adicionar(xml, "[SISOBRA] Alteracao[${fileVersion}]${hashZip}.xml");
          
          alteracoes = [];
          xmlfinal = '';
          xmlAlteracaoSituacao = '';
          xml = Arquivo.novo('[SISOBRA] Alteracao', 'xml', [indentar: 'N'])
          idx = 0;
        }
      }
    }
  }
  
  se(tamanhoArquivo.size < 1){
    Notificacao.nova("Não foram encontradas alterações de alvarás e habiteses com os filtros informados.").para(usuario.id).enviar();
    
    se(erros != ''){
      ERROR.escrever(erros);
      Resultado.arquivo(html);
    }
    
    se(emailUsuario && erros != ''){
      
      Email.novo()
      .de('betha@betha.com.br','Betha Sistemas')
      .para(emailUsuario, 'Destinatário')
      .assunto('Erros - Sisobra')
      .mensagem('Verificar os erros gerados na execução de envio ao Sisobra')
      .anexarArquivo(html, 'alteracao-erros.html')
      .enviar()
    }
  }senao{
    xmlfinal = "<sisobraPref versao='${version}'>" + alteracoes.join('') + "</sisobraPref>";
    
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
    
    fileVersion += 1;
    xml.escreverInicioDocumento('UTF-8', '1.0');
    xml.escrever(xmlfinal);
    xml.fechar();
    
    se(idx > 0){
      zip.adicionar(xml, "[SISOBRA] Alteracao[${fileVersion}]${hashZip}.xml");
    }
    
    Resultado.nome('Alteracao-' + hashZip +'.zip')
    Resultado.arquivo(zip);
    assinador.montarAssinatura('[SISOBRA] Alteracao', 'AlteraSituacao', 'infDocumento', zip, 'LOTE', true, user);
    
    se(erros != ''){
      ERROR.escrever(erros);
      //Resultado.arquivo(ERROR);
      Resultado.arquivo(html);
    }
    
    se(emailUsuario && erros != ''){
      Email.novo()
      .de('betha@betha.com.br','Betha Sistemas')
      .para(emailUsuario, 'Destinatário')
      .assunto('Erros - Sisobra')
      .mensagem('Verificar os erros gerados na execução de envio ao Sisobra')
      .anexarArquivo(html, 'alteracao-erros.html')
      .enviar()
    }
  }
}

Scripts.exportar(montarXmlAlteracaoSituacao: montarXmlAlteracaoSituacao);