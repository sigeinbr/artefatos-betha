fonteTributos = Dados.tributos.v2;
fonteEndereco = Dados.tributos.v2.enderecoCorrespondencia;
enumerador = importar "enumerador";

//Parametros
criterio = '';

se (parametros.livro?.valor != nulo && parametros.livro?.valor != 0){
  criterio = "numeroLivro = $parametros.livro.valor";
}

se (parametros.anoLivro?.valor != nulo && parametros.anoLivro?.valor != 0){
  	se (criterio!='') {
		criterio += ' and ';
  	}
  criterio += "anoLivro = $parametros.anoLivro.valor";
}

se (parametros.nroInscricaoInicial?.valor != nulo && parametros.nroInscricaoInicial?.valor != 0){
  	se (criterio!='') {
		criterio += ' and ';
  	}
  criterio += "numeroInscricao >= $parametros.nroInscricaoInicial.valor";
}

se (parametros.nroInscricaoInicial?.valor != nulo && parametros.nroInscricaoInicial?.valor != 0){
  	se (criterio!='') {
		criterio += ' and ';
  	}
  criterio += "numeroInscricao <= $parametros.nroInscricaoFinal.valor";
}

se (parametros.folha?.valor != nulo && parametros.folha?.valor != 0){
  	se (criterio!='') {
		criterio += ' and ';
  	}
  criterio += "folha = $parametros.folha.valor";
}

se (parametros.creditoTributario?.valor != nulo && parametros.creditoTributario?.valor != 0){
  	se (criterio!='') {
		criterio += ' and ';
  	}
  criterio += "creditoTributario.id = $parametros.creditoTributario.valor";
}

se (parametros.situacao?.valor != nulo && parametros.situacao?.valor != ''){
  	se (criterio!='') {
		criterio += ' and ';
  	}
  criterio += "situacao = '$parametros.situacao.valor'";
}

esquema = [codigoDivida  : Esquema.inteiro,
           numeroLivroCabecalho : Esquema.inteiro,
           numeroLivro   : Esquema.inteiro,
           folha         : Esquema.inteiro,
           inscricao	 : Esquema.numero,
           ano           : Esquema.inteiro,
           anoLivro     : Esquema.inteiro, 
           parcela       : Esquema.inteiro,
           dataInscricao : Esquema.data,
           referente     : Esquema.objeto([codigo : Esquema.caracter]),
           dataVencimento: Esquema.data,
           dataInscricao : Esquema.data,
           nroPosicao    : Esquema.inteiro,
           credito       : Esquema.objeto([
           	descricao : Esquema.caracter,
            tipoCredito: enumerador.esquema
           ]),
           contribuinte  : Esquema.objeto([
           	id              : Esquema.inteiro,
            nomeContribuinte: Esquema.caracter,
            cpfCnpj         : Esquema.caracter,
            tipoContrib     : enumerador.esquema
           ]),                                
           valorInscrito : Esquema.numero,
           divida   : Esquema.objeto([
           	situacao : enumerador.esquema
           ]),
           endereco : Esquema.caracter,
           visualizar: Esquema.caracter
          ];
fonte = Dados.dinamico.v2.novo(esquema);
//imprimir "Critério Livro: " + criterio;
dividas = fonteTributos.dividas.busca(criterio:criterio)

  numeroLivroCabecalho = []	
percorrer(dividas){ divida ->

  se (!numeroLivroCabecalho.contains(divida.numeroLivro)){
    numeroLivroCabecalho << divida.numeroLivro
  }
  tipoCadastro = enumerador.converter(divida.creditoTributario.tipoCadastro).valor;
  //Endereço
  criterioEndereco = "classificacao = 'CONTRIBUINTE' and id = $divida.contribuinte.id";
  se (tipoCadastro=='IMOVEIS') {
     criterioEndereco = "classificacao = 'IMOVEIS' and id = $divida.idImovel";
    
  } senao {se (tipoCadastro=='ECONOMICOS') {
    	criterioEndereco = "classificacao = 'ECONOMICOS' and id = $divida.idEconomico";
  	}
  }

  enderecoCarne = fonteEndereco.busca( criterio: criterioEndereco, primeiro: true);
  enderecoDescritivo = '';

  se (enderecoCarne?.logradouro != null){
    enderecoDescritivo = enderecoCarne.logradouro?.tipoLogradouroDescricao + ' ' + enderecoCarne.logradouro?.nome + ', Nº ' + enderecoCarne.numero + ' - ' + enderecoCarne.bairro?.nome + ' - ' + enderecoCarne.logradouro?.municipio?.nome +'/'+ enderecoCarne.logradouro?.municipio?.estado?.uf;}  
  
  
  linha = [
    	   codigoDivida   : divida.id,
    	   numeroLivroCabecalho : numeroLivroCabecalho,
           numeroLivro    : divida.numeroLivro,
           folha          : divida.folha,
           inscricao      : divida.numeroInscricao,
           ano			  : divida.ano,
           anoLivro       : divida.anoLivro, 
           parcela		  : divida.parcela,
           dataInscricao  : divida.dataInscricao,
           referente	  : [codigo : divida.referente.codigo],
           dataVencimento : divida.dataVencimento,
    	   dataInscricao  : divida.dataInscricao, 
    	   nroPosicao     : divida.nroPosicao,
           credito   	  : [descricao : divida.creditoTributario.descricao,
                             tipoCadastro: tipoCadastro],
           contribuinte	  : [id               : divida.contribuinte.id,
             				 nomeContribuinte : divida.contribuinte.nome,
            				 cpfCnpj          : divida.contribuinte.cpfCnpj,
           				     tipoContrib      : enumerador.converter(divida.contribuinte.tipoPessoa)],
           valorInscrito  : divida.valorTributoInscrito,
           divida         : [situacao : enumerador.converter(divida.situacaoDivida)],
    	   endereco       : enderecoDescritivo,
           visualizar: (parametros.nroDocumento?.valor ?: 1) == -1
          ]
  fonte.inserirLinha(linha);
  
}

retornar fonte;