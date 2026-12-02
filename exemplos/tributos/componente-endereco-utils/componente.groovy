//TRAZENDO ENDEREÇOS DE TODAS AS FONTES QUE TRABALHAM COM ENDEREÇO
//A FUNÇÃO DESSE id != 0, É PORQUE ESTAVAM HAVENDO CASOS ONDE O id QUE FILTRAVA O ENDEREÇO VINHA 0

/////// TRIBUTOS ///////
buscaCidade = {
  dadosEntidade = Dados.tributos.v2.bairros.entidade.busca(criterio:"municipioId is not null", primeiro:true)
  
  retornar "$dadosEntidade.municipio.nome, ${dadosEntidade.municipio.estado.uf.maiusculo()}"
}

//Dados.tributos.v2.imoveis
imoveis = { dados, id ->
  resultado = ""
  
  se(dados && dados != [:] && id && "$id" != "0"){
    cidade = buscaCidade()
    
	resultado = dados.logradouro.nome ? "$dados.logradouro.tipoLogradouroDescricao $dados.logradouro.nome, " : ""
    resultado += dados.numero ? "Nº $dados.numero - " : "S/Nº - "
    resultado += dados.bairro.nome ? "$dados.bairro.nome - " : ""
    resultado += dados.complemento ? "$dados.complemento, " : ""
    resultado += dados.localidade.municipio.nome ? "$dados.localidade.municipio.nome, ${dados.localidade.municipio.uf ? "$dados.localidade.municipio.uf, " : ""}" : "$cidade, "
    resultado += dados.quadra ? "Quadra: $dados.quadra, " : ""
    resultado += dados.lote ? "Lote: $dados.lote, " : ""
    resultado += dados.distrito.nome ? "Distr.: $dados.distrito.nome, " : ""
    resultado += dados.condominio.nome ? "Cond.: $dados.condominio.nome, " : ""
    resultado += dados.apartamento ? "Apt: $dados.apartamento, " : ""
    resultado += dados.bloco ? "Bloco: $dados.bloco, " : ""
    resultado += dados.cep ? "CEP: ${dados.cep.esquerda(5)}-${dados.cep.direita(3)}" : ""
  }
  
  retornar resultado
}

//Dados.tributos.v2.contribuintes.enderecos;
contribuinteEndereco = { dados, id ->
  resultado = ""
  
  se(dados && dados != [:] && id && "$id" != "0"){
    cidade = buscaCidade()
    
    resultado = dados.logradouro.nome ? "$dados.logradouro.tipoLogradouroDescricao $dados.logradouro.nome, " : ""
    resultado += dados.numero ? "Nº $dados.numero - " : "S/Nº - "
    resultado += dados.bairro.nome ? "$dados.bairro.nome - " : ""
    resultado += dados.complemento ? "$dados.complemento, " : ""
    resultado += dados.municipio.nome ? "$dados.municipio.nome, ${dados.municipio.estado.uf ? "$dados.municipio.estado.uf, " :""}" : "$cidade, "
    resultado += dados.distrito.nome ? "Distr.: $dados.distrito.nome, " : ""
    resultado += dados.condominio.nome ? "Cond.: $dados.condominio.nome, " : ""
    resultado += dados.apartamento ? "Apt: $dados.apartamento, " : ""
    resultado += dados.bloco ? "Bloco: $dados.bloco, " : ""
    resultado += dados.cep ? "CEP: ${dados.cep.esquerda(5)}-${dados.cep.direita(3)}" : ""
  }
  
  retornar resultado
}

//Dados.tributos.v2.contribuinte.enderecos;
contribuinteEndereco2 = {dados, id ->
  resultado = ""
  
  se(dados && dados != [:] && id && "$id" != "0"){
    cidade = buscaCidade()
    
    resultado = dados.logradouro.nome ? "$dados.logradouro.tipoLogradouroDescricao $dados.logradouro.nome, " : ""
    resultado += dados.numero ? "Nº $dados.numero - " : "S/Nº - "
    resultado += dados.bairro.nome ? "$dados.bairro.nome - " : ""
    resultado += dados.complemento ? "$dados.complemento, " : ""
    resultado += dados.municipio.nome ? "$dados.municipio.nome, ${dados.municipio.estado.uf ? "$dados.municipio.estado.uf, " :""}" : "$cidade, "
    resultado += dados.distrito.nome ? "Distr.: $dados.distrito.nome, " : ""
    resultado += dados.condominio.nome ? "Cond.: $dados.condominio.nome, " : ""
    resultado += dados.apartamento ? "Apt: $dados.apartamento, " : ""
    resultado += dados.bloco ? "Bloco: $dados.bloco, " : ""
    resultado += dados.cep ? "CEP: ${dados.cep.esquerda(5)}-${dados.cep.direita(3)}" : ""
  }
  
  retornar resultado
}

//Dados.tributos.v2.enderecoCorrespondencia
enderecoCorrespondencia = { dados, id ->
  resultado = ""
  
  se(dados && dados != [:] && id && "$id" != "0"){
    cidade = buscaCidade()
    
    resultado = dados.logradouro.nome ? "$dados.logradouro.tipoLogradouroDescricao $dados.logradouro.nome, " : ""
    resultado += dados.numero ? "Nº $dados.numero - " : "S/Nº - "
    resultado += dados.bairro.nome ? "$dados.bairro.nome - " : ""
    resultado += dados.complemento ? "$dados.complemento, " : ""
    resultado += dados.logradouro.municipio.nome ? "$dados.logradouro.municipio.nome, ${dados.logradouro.municipio.estado.uf ? "$dados.logradouro.municipio.estado.uf, " : ""}" : "$cidade, "
    resultado += dados.quadra ? "Quadra: $dados.quadra, " : ""
    resultado += dados.lote ? "Lote: $dados.lote, " : ""
    resultado += dados.distrito.nome ? "Distr.: $dados.distrito.nome, " : ""
    resultado += dados.condominio.nome ? "Cond.: $dados.condominio.nome, " : ""
    resultado += dados.apartamento ? "Apt: $dados.apartamento, " : ""
    resultado += dados.bloco ? "Bloco: $dados.bloco, " : ""
    resultado += dados.cep ? "CEP: ${dados.cep.esquerda(5)}-${dados.cep.direita(3)}" : ""
  }
  
  retornar resultado
}

//Dados.tributos.v2.economicos
economicos = { dados, id ->
  resultado = ""
  
  se(dados && dados != [:] && id && "$id" != "0"){
    cidade = buscaCidade()
    
    resultado = dados.logradouro.nome ? dados.logradouro.tipoLogradouroDescricao + " " + dados.logradouro.nome + ", " : ""
    resultado += dados.numero ? "Nº $dados.numero - " : "S/Nº - "
    resultado += dados.bairro.nome ? "$dados.bairro.nome - " : ""
    resultado += dados.complemento ? "$dados.complemento, " : ""
    resultado += dados.municipio.nome ? "$dados.municipio.nome, ${dados.municipio.uf ? "$dados.municipio.uf, " : ""}" : "$cidade, "
    resultado += dados.distrito.nome ? "Distr.: $dados.distrito.nome, " : ""
    resultado += dados.condominio.nome ? "Cond.: $dados.condominio.nome, " : ""
    resultado += dados.apartamento ? "Apt: $dados.apartamento, " : ""
    resultado += dados.bloco ? "Bloco: $dados.bloco, " : ""
    resultado += dados.cep ? "CEP: ${dados.cep.esquerda(5)}-${dados.cep.direita(3)}" : ""
  }
  
  retornar resultado
}

//Dados.tributos.v2.alvara
alvara = { dados, id ->
  resultado = ""
  
  se(dados && dados != [:] && id && "$id" != "0"){
    cidade = buscaCidade()
    
    resultado = dados.economico.logradouro.nome ? dados.economico.logradouro.tipoLogradouroDescricao + ' ' + dados.economico.logradouro.nome + ", " : ""
    resultado += dados.economico.numero ? "Nº $dados.economico.numero - " : "S/Nº - "
    resultado += dados.economico.bairro.nome ? "$dados.economico.bairro.nome - " : ""
    resultado += dados.economico.complemento ? "$dados.economico.complemento, " : ""
    resultado += dados.economico.municipio.nome ? "$dados.economico.municipio.nome, ${dados.economico.municipio.estado.uf ? "$dados.economico.municipio.estado.uf, " : ""}" : "$cidade, "
    resultado += dados.economico.distrito.nome ? "Distr.: $dados.economico.distrito.nome, " : ""
    resultado += dados.economico.condominio.nome ? "Cond.: $dados.economico.condominio.nome, " : ""
    resultado += dados.economico.apartamento ? "Apt: $dados.economico.apartamento, " : ""
    resultado += dados.economico.bloco ? "Bloco: $dados.economico.bloco, " : ""
    resultado += dados.economico.cep ? "CEP: ${dados.economico.cep.esquerda(5)}-${dados.economico.cep.direita(3)}" : ""
  }
  
  retornar resultado
}

//Dados.tributos.v2.termoParcelamento
termoParcelamento = { dados, id ->
  resultado = ""
  
  se(dados && dados != [:] && id && "$id" != "0"){
    cidade = buscaCidade()
    
    resultado = dados.contribuinte.endereco.logradouro.nome ? "$dados.contribuinte.endereco.logradouro.tipoLogradouroDescricao $dados.contribuinte.endereco.logradouro.nome, " : ""
    resultado += dados.contribuinte.endereco.numero ? "$dados.contribuinte.endereco.numero - " : "S/N° - "
    resultado += dados.contribuinte.endereco.bairro.nome ? "$dados.contribuinte.endereco.bairro.nome - " : ""
    resultado += dados.contribuinte.endereco.complemento ? "$dados.contribuinte.endereco.complemento, " : ""
    resultado += dados.contribuinte.endereco.municipio.nome ? "$dados.contribuinte.endereco.municipio.nome, ${dados.contribuinte.endereco.municipio.estado.uf ? "$dados.contribuinte.endereco.municipio.estado.uf, " : ""}" : "$cidade, "
    resultado += dados.contribuinte.endereco.distrito.nome ? "Distr.: $dados.contribuinte.endereco.distrito.nome, " : ""
    resultado += dados.contribuinte.endereco.apartamento ? "Apt: $dados.contribuinte.endereco.apartamento, " : ""
    resultado += dados.contribuinte.endereco.bloco ? "Bloco: $dados.contribuinte.endereco.bloco, " : ""
    resultado += dados.contribuinte.endereco.cep ? "CEP: ${dados.contribuinte.endereco.cep.esquerda(5)}-${dados.contribuinte.endereco.cep.direita(3)}" : ""
  }
  
  retornar resultado
}

/////// PROCURADORIA /////////
//Dados.procuradoria.v1.pessoasEnderecos
procPessoasEnderecos = { dados, id ->
  resultado = ""
  
  se(dados && dados != [:] && id && "$id" != "0"){
    cidade = buscaCidade()
  	codigoRua = dados.idLogradouro;

    se (codigoRua > 0){       
      meuLogradouro = Dados.procuradoria.v1.logradouros.buscar(criterio: "id = " + codigoRua, primeiro: true);
      tipoLogradouro = ""
      
      se(meuLogradouro.idTipoLogradouro){
        fonteTL = Dados.procuradoria.v1.tiposLogradouros.buscar(criterio:"id = $meuLogradouro.idTipoLogradouro", primeiro:true)
        tipoLogradouro = fonteTL.descricao ? "$fonteTL.descricao " : ""
      }
      resultado += tipoLogradouro + meuLogradouro.nome + ", ";
    }
    
    resultado += dados.numero ? "Nº $dados.numero - " : "S/Nº - ";
    
    codigoBairro = dados.idBairro;
    se (codigoBairro > 0){
      meuBairro = Dados.procuradoria.v1.bairros.buscar(criterio: "id = " + codigoBairro, primeiro: true);
      resultado += meuBairro.nome ? "$meuBairro.nome - " : "";
    }
    
    resultado += dados.complemento ? "$dados.complemento, " : ""
    
    codigoMunicipio = dados.idMunicipio;
    se (codigoMunicipio > 0){
      meuMunicipio = Dados.procuradoria.v1.municipios.buscar(criterio: "id = " + codigoMunicipio, primeiro: true);
      resultado += meuMunicipio.nome ? "$meuMunicipio.nome, ${meuMunicipio.uf ? "$meuMunicipio.uf, " : ""}" : "$cidade, ";
    }senao{
      resultado += "$cidade, "
    }
    
    se(dados.idDistrito > 0){
      meuDistrito = Dados.patrimonio.v1.distritos.busca(criterio:"id = $dados.idDistrito")
      resultado += meuDistrito.nome ? "Distr.: $meuDistrito.nome, " : ""
    }
    
    resultado += dados.apartamento ? "Quadra: $dados.apartamento, " : ""
    resultado += dados.bloco ? "Bloco: $dados.bloco, " : ""
    resultado += dados.cep ? "CEP: ${dados.cep.esquerda(5)}-${dados.cep.direita(3)}" : "" ;
  }
  
  retornar resultado
}

Scripts.exportar(
  imoveis: imoveis,
  contribuinteEndereco: contribuinteEndereco,
  contribuinteEndereco2: contribuinteEndereco2,
  enderecoCorrespondencia: enderecoCorrespondencia,
  economicos: economicos,
  alvara: alvara,
  termoParcelamento: termoParcelamento,
  procPessoasEnderecos: procPessoasEnderecos
);