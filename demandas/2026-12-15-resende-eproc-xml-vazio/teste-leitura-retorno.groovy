// Teste em memória da leitura do retorno (não envia nem grava nada; respostas fictícias)
saida = '';
corpoOk = '<SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ns1="http://a/b"><SOAP-ENV:Body><ns1:resp><ns1:sucesso>true</ns1:sucesso><ns1:mensagem>linha 1\nlinha 2</ns1:mensagem><ns1:protocoloRecebimento>P1</ns1:protocoloRecebimento><ns1:dataOperacao>20261215</ns1:dataOperacao><ns1:parametro nome="numeroProcesso" valor="N1"/>ADV</ns1:resp></SOAP-ENV:Body></SOAP-ENV:Envelope>';
prolog = '<?xml version="1.0" encoding="UTF-8"?>';
advXml = '&lt;?xml version=&quot;1.0&quot;?&gt; &lt;a&gt;&lt;value&gt;aviso&lt;/value&gt;&lt;/a&gt;';
casos = [
  [n:'multipart', t: '--b1\nContent-Type: application/xop+xml\nContent-ID: 1\n\n' + prolog + '\n' + corpoOk.replace('ADV','') + '\n--b1--'],
  [n:'umaLinha', t: prolog + corpoOk.replace('ADV','<ns1:parametro nome="advertencias" valor="' + advXml + '"/>')],
  [n:'advVazia', t: corpoOk.replace('ADV','<ns1:parametro nome="advertencias" valor=""/>')],
  [n:'advTexto', t: corpoOk.replace('ADV','<ns1:parametro nome="advertencias" valor="so texto"/>')],
  [n:'negado', t: prolog + '\n' + corpoOk.replace('ADV','').replace('>true<','>false<')],
  [n:'fault', t: '<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/"><s:Body><s:Fault><faultstring>erro x</faultstring></s:Fault></s:Body></s:Envelope>'],
  [n:'vazio', t: ''],
  [n:'html', t: '<html><body>502</body></html>']
];
percorrer(casos) { caso ->
  conteudoRet = extraiEnvelope(caso.t);
  se (conteudoRet == '') {
    saida = saida + caso.n + '=SEM_XML; ';
  } senao {
  sucesso = '';
  protocolorecebimento = '';
  mensagem = '';
  protocolo = '';
  chave = '';
  advertencia = '';
  erroSoap = '';
  descAdvertencia = '';
  datahora = '';
  
  xml = Arquivo.ler(conteudoRet, 'xml');
  percorrer(enquanto: { xml.contemProximo() }){
    xml.proximo()
    se (xml.nome() == 'sucesso' && xml.contemValor()){
      sucesso = xml.valor()
      se (sucesso == 'true') {
        sucesso = 'Sim'
      } senao {
        sucesso = 'Não'
      }
    }  
    se (xml.nome() == 'mensagem' && xml.contemValor()){
      mensagem = xml.valor()
    }
    se (xml.nome() == 'faultstring' && xml.contemValor()){
      erroSoap = xml.valor()
    }
    se (xml.nome() == 'protocoloRecebimento' && xml.contemValor()){
      protocolorecebimento = xml.valor()
    }
    se (xml.nome() == 'dataOperacao' && xml.contemValor()){
      datahora = xml.valor()
    }
    
    nomeAttr = '';
    
    se (xml.nome() == 'parametro'){
      se (xml.tipo() == 'INICIO_ELEMENTO'){      
        nomeAttr = xml.atributo('nome');
        se ( nomeAttr.toString() == 'numeroProcesso'){
          se (xml.contemAtributo('valor')) {         
          		protocolo = xml.atributo('valor');          
        imprimir 'Aqui'
          }
        }
        
       se (nomeAttr.toString() == 'chave'){
        se (xml.contemAtributo('valor')) {
          chave = xml.atributo('valor');
            imprimir 'Atributo Chave'
        }
        }
        
        se (nomeAttr.toString() == "advertencias"){
          se (xml.contemAtributo('valor')) {
            advertencia = "${xml.atributo('valor')}".toString();
          } senao {
            advertencia = '';
          }
        }
      }
    }
  }
  

    saida = saida + caso.n + '=' + [sucesso, protocolo.toString(), protocolorecebimento, mensagem.replace('\n','/'), datahora, erroSoap, trataAdvertencia(advertencia)].join('|') + '; ';
  }
}
suspender 'TESTE: ' + saida;

// [AJUSTE 2026-12-15] Devolve só o envelope SOAP da resposta (sem cabeçalhos multipart), ou '' se não houver.
def extraiEnvelope(texto){
  envelope = '';
  posNome = texto.indexOf('Envelope');
  se (posNome > 0) {
    inicio = texto.substring(0, posNome).lastIndexOf('<');
    posFim = texto.lastIndexOf('Envelope>');
    se (inicio >= 0 && posFim > posNome) {
      envelope = texto.substring(inicio, posFim + 9);
    }
  }
  return envelope;
}

// [AJUSTE 2026-12-15] Extrai o texto da advertência; se não for um XML legível, devolve o texto recebido.
def trataAdvertencia(textoRecebido){
  descricaoAdv = '';
  textoAdv = textoRecebido.trim();
  posProlog = textoAdv.indexOf('?>');
  se (posProlog >= 0) {
    textoAdv = textoAdv.substring(posProlog + 2).trim();
  }
  se (textoAdv != '') {
    tentar {
      xmlAdvertencia = Arquivo.ler(textoAdv, 'xml');
      percorrer(enquanto: { xmlAdvertencia.contemProximo() }){
        xmlAdvertencia.proximo()
        se (xmlAdvertencia.nome() == 'value' && xmlAdvertencia.contemValor()){
          descricaoAdv = 'Advertência: ' + xmlAdvertencia.valor()
        }
      }
    } tratar {
      descricaoAdv = 'Advertência: ' + textoAdv;
    }
  }
  return descricaoAdv;
}

// [AJUSTE 2026-12-15] Limita o texto mostrado na mensagem de erro.
def resumeTexto(texto){
  resumo = texto;
  se (texto.length() > 1000) {
    resumo = texto.substring(0, 1000) + '...';
  }
  return resumo;
}
// 2026-12-15