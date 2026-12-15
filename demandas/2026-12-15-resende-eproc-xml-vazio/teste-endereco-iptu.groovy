// Teste do endereço do IPTU: só leitura, devolve apenas contagens (nenhum dado de imóvel)
total = 0; comCep = 0; comLogradouro = 0; comBairro = 0; comNull = 0; idLogr = 0; idBair = 0;
percorrer(Dados.procuradoria.v1.referentes.buscar(criterio: "tipoReferente = 'I'")) { referente ->
  se (total >= 30) {
    parar();
  }
  dadosIptu = retornaDadosIptu(referente.codigoReferente);
      dadosIPTU_CDA = "&lt;IPTU_Inscricao&gt;"+limpaTextoXml(dadosIptu.IPTU_Inscricao) + "&lt;/IPTU_Inscricao&gt;" + 
        "&lt;IPTU_CEP&gt;"+limpaTextoXml(dadosIptu.IPTU_CEP) + "&lt;/IPTU_CEP&gt;" +
        "&lt;IPTU_Logradouro&gt;"+limpaTextoXml(dadosIptu.IPTU_Logradouro) + "&lt;/IPTU_Logradouro&gt;" +
        "&lt;IPTU_NumLogradouro&gt;"+limpaTextoXml(dadosIptu.IPTU_NumLogradouro) + "&lt;/IPTU_NumLogradouro&gt;" +
        "&lt;IPTU_Bairro&gt;"+limpaTextoXml(dadosIptu.IPTU_Bairro) + "&lt;/IPTU_Bairro&gt;" +
        "&lt;IPTU_Complemento&gt;"+limpaTextoXml(dadosIptu.IPTU_Complemento) + "&lt;/IPTU_Complemento&gt;" +
        "&lt;IPTU_CodPais&gt;"+dadosIptu.IPTU_CodPais + "&lt;/IPTU_CodPais&gt;" +
        "&lt;IPTU_SiglaUF&gt;"+dadosIptu.IPTU_SiglaUF + "&lt;/IPTU_SiglaUF&gt;";
  total++;
  se (referente.idLogradouro != null) { idLogr++; }
  se (referente.idBairro != null) { idBair++; }
  se (!dadosIPTU_CDA.contains('&lt;IPTU_CEP&gt;&lt;')) { comCep++; }
  se (!dadosIPTU_CDA.contains('&lt;IPTU_Logradouro&gt;&lt;')) { comLogradouro++; }
  se (!dadosIPTU_CDA.contains('&lt;IPTU_Bairro&gt;&lt;')) { comBairro++; }
  se (dadosIPTU_CDA.contains('&gt;null&lt;')) { comNull++; }
}
dadosIptu = retornaDadosIptu(-1);
      dadosIPTU_CDA = "&lt;IPTU_Inscricao&gt;"+limpaTextoXml(dadosIptu.IPTU_Inscricao) + "&lt;/IPTU_Inscricao&gt;" + 
        "&lt;IPTU_CEP&gt;"+limpaTextoXml(dadosIptu.IPTU_CEP) + "&lt;/IPTU_CEP&gt;" +
        "&lt;IPTU_Logradouro&gt;"+limpaTextoXml(dadosIptu.IPTU_Logradouro) + "&lt;/IPTU_Logradouro&gt;" +
        "&lt;IPTU_NumLogradouro&gt;"+limpaTextoXml(dadosIptu.IPTU_NumLogradouro) + "&lt;/IPTU_NumLogradouro&gt;" +
        "&lt;IPTU_Bairro&gt;"+limpaTextoXml(dadosIptu.IPTU_Bairro) + "&lt;/IPTU_Bairro&gt;" +
        "&lt;IPTU_Complemento&gt;"+limpaTextoXml(dadosIptu.IPTU_Complemento) + "&lt;/IPTU_Complemento&gt;" +
        "&lt;IPTU_CodPais&gt;"+dadosIptu.IPTU_CodPais + "&lt;/IPTU_CodPais&gt;" +
        "&lt;IPTU_SiglaUF&gt;"+dadosIptu.IPTU_SiglaUF + "&lt;/IPTU_SiglaUF&gt;";
suspender 'TESTE: total=' + total + ' cep=' + comCep + ' logradouro=' + comLogradouro + ' bairro=' + comBairro + ' idLogradouro=' + idLogr + ' idBairro=' + idBair + ' null=' + comNull + ' naoEncontrado=' + (dadosIPTU_CDA.contains('null') ? 'NULL' : 'vazio') + ' limpeza=' + limpaTextoXml("Sant'Ana & <B>");

def retornaDadosIptu(idImovel){
  fonteReferentes = Dados.procuradoria.v1.referentes;
  filtroReferentes = "codigoReferente = "+idImovel+" and tipoReferente = 'I'";
  // [AJUSTE 2026-12-15] Começa vazio para não reaproveitar o endereço da CDA anterior
  enderecoIPTU = [IPTU_CodPais:'1', IPTU_SiglaUF:'RJ'];
  dadosReferentes = fonteReferentes.buscar(criterio: filtroReferentes)
  percorrer (dadosReferentes) { itemReferentes ->
    
    esquemaLogradouro = retornaNomeLogradouro(itemReferentes.idLogradouro);
    enderecoIPTU = [
      
      IPTU_CEP:esquemaLogradouro.cepLogradouro,
      IPTU_Inscricao:itemReferentes.inscrImobiliaria ,
      IPTU_Logradouro:esquemaLogradouro.nomeLogradouro ,
      IPTU_NumLogradouro:itemReferentes.numero ,
      IPTU_Bairro:retornaNomeBairro(itemReferentes.idBairro),
      IPTU_Complemento:itemReferentes.complemento ,
      IPTU_CodPais:'1' ,
      IPTU_SiglaUF:'RJ'
    ]   
    
  }
  
  return enderecoIPTU;
  
}

def retornaNomeBairro(idBairro){
  
  nomeBairro='';  
  fonteBairros = Dados.procuradoria.v2.bairros;  
  filtroBairros = "id = "+idBairro;  
  dadosBairros = fonteBairros.buscar(criterio: filtroBairros)  
  percorrer (dadosBairros) { itemBairros ->
    nomeBairro=itemBairros.nome;
  }
  return nomeBairro;
  
}

def retornaNomeLogradouro(idLogradouro){  
  dadosCep_Logradouro=[nomeLogradouro:'',cepLogradouro:''];  
  fonteLogradouro = Dados.procuradoria.v2.logradouros;  
  filtroLogradouro = "id = "+idLogradouro;
  
  dadosLogradouro = fonteLogradouro.buscar(criterio: filtroLogradouro)

  percorrer (dadosLogradouro) { itemLogradouro ->

    dadosCep_Logradouro.nomeLogradouro = itemLogradouro.nome;
    se(itemLogradouro.cep != null && itemLogradouro.cep.tamanho()>0){
      dadosCep_Logradouro.cepLogradouro = itemLogradouro.cep;       
    }
    
    
  }
  return dadosCep_Logradouro;
}

// [AJUSTE 2026-12-15] Texto do endereço do IPTU: nulo vira vazio e saem os caracteres que quebram o XML.
def limpaTextoXml(valor){
  textoLimpo = '';
  se (valor != null) {
    textoLimpo = "${valor}".toString().expressao(~/['"<>&]/).substituirPor("");
  }
  return textoLimpo.trim();
}

// 2026-12-15