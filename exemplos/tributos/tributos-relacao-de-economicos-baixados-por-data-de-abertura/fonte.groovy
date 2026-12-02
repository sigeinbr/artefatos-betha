fonteTributos = Dados.tributos.v2;
fonteEconomicos = Dados.tributos.v2.economicos;
fonteContribuintes = Dados.tributos.v2.contribuintes;
fonteContribuintesTelefones =  Dados.tributos.v2.contribuinte.telefones;
fonteAtividades = Dados.tributos.v2.economico.atividades;
fonteServicos = Dados.tributos.v2.economico.servicos;
fonteMovimentacoes = Dados.arrecadacao.v1.economicosMovimentacoes;

enumerador = importar "enumerador";

esquema = [
  id: Esquema.numero,
  codigo: Esquema.inteiro,
  idContador : Esquema.caracter,
  nomeFantasia: Esquema.caracter,
  apartamento: Esquema.caracter,
  bloco: Esquema.caracter,
  cep: Esquema.caracter,
  complemento: Esquema.caracter,
  numero: Esquema.caracter,
  situacao : enumerador.esquema,
  regimeCobrancaIss : enumerador.esquema,
  enderecoFormatado : Esquema.caracter,
  numeroTelefone : Esquema.caracter,
  nomeContador : Esquema.caracter,
  atividade : Esquema.objeto([
    cnae : Esquema.caracter,
  	descricaoAtividade : Esquema.caracter
  ]),
  servico : Esquema.objeto([
    itemLista : Esquema.caracter,
  	descricaoServico : Esquema.caracter
  ]),
  movimentacoes : Esquema.lista(Esquema.objeto([
  	situacaoEconomico : Esquema.caracter,
    dtSituacao : Esquema.data,
    descricao : Esquema.caracter,
    nroProcesso : Esquema.caracter  
  ])),
  contribuinte : Esquema.objeto([
  	idContribuinte: Esquema.numero,
  	codigoContribuinte: Esquema.inteiro, 
    nomeContribuinte : Esquema.caracter,
    cpfCnpjContribuinte : Esquema.caracter,
    tipoPessoa : Esquema.caracter,
    situacaoContribuinte : Esquema.caracter
  ]),

 	bairro: Esquema.objeto([
   		nomeBairro: Esquema.caracter
	]),
  
	condominio: Esquema.objeto([
    	nomeCondominio: Esquema.caracter,
        tipoCondominio: Esquema.caracter
	]), 
  
	distrito: Esquema.objeto([
    	nomeDistrito: Esquema.caracter
	]),  
  
   logradouro: Esquema.objeto([
   		tipoLogradouroDescricao: Esquema.caracter,
   		tipoLogradouroAbreviatura: Esquema.caracter,
   		nomeLogradouro: Esquema.caracter
	]),
  
	loteamento: Esquema.objeto([
   		nomeLoteamento: Esquema.caracter
 	]),
  	pessoaJuridica : Esquema.objeto([
    	porteEmpresa : enumerador.esquema, 
      	optanteSimplesNacional : enumerador.esquema
    ])
]

fonte = Dados.dinamico.v2.novo(esquema);

/******************************************************************************************/ 
/*                                  MONTAGEM DOS FILTROS                                  */
/******************************************************************************************/ 
criterioEconomico = "situacao = 'BAIXADO'";


se (parametros.idEconomico?.valor) {
  	se (criterioEconomico!='') {
	    criterioEconomico += ' and ';
  	}
	criterioEconomico +=  "id = " + parametros.idEconomico?.valor;
}

se (parametros.contribuinte?.valor) {
  	se (criterioEconomico!='') {
	    criterioEconomico += ' and ';
  	}
	criterioEconomico +=  "contribuinte.id = " + parametros.contribuinte?.valor;
}

se (parametros.dataAberturaDe?.valor) {
  	se (criterioEconomico!='') {
	    criterioEconomico += ' and ';
  	}
	criterioEconomico +=  "economico.dtInicioAtividadeString >= '" + Datas.formatar(parametros.dataAberturaDe.valor, "yyyy-MM-dd") + "'";
}

se (parametros.dataAberturaAte?.valor) {
  	se (criterioEconomico!='') {
	    criterioEconomico += ' and ';
  	}
	criterioEconomico +=  "economico.dtInicioAtividadeString <= '" + Datas.formatar(parametros.dataAberturaAte.valor, "yyyy-MM-dd") + "'";
}

/******************************************************************************************/ 
/*                              Criação do vinculo com o relatório                        */
/******************************************************************************************/ 
imprimir criterioEconomico;

listaEconomicos = fonteEconomicos.busca(criterio : criterioEconomico,  ordenacao : "codigo").collect{item -> item};

percorrer(listaEconomicos){ economico ->
  
listaContribuintesTelefones = fonteContribuintesTelefones.busca(criterio : 'principal = "SIM"' , parametros : [idContribuinte : economico.contribuinte.id], primeiro : true);
  
numeroTelefone = listaContribuintesTelefones.numero;
  
listaAtividades = fonteAtividades.busca(criterio : 'principal = "SIM"', parametros : [idEconomico  : economico.id]).collect{item -> item};
atividade = nulo;
percorrer(listaAtividades) { atividades ->
	ativ = [
		cnae : atividades.atividade.codigoCnae,
      	descricaoAtividade :atividades?.atividade?.descricao
    ];
 	atividade = ativ
}
  
listaServicos = fonteServicos.busca(criterio : 'principal = "SIM"', parametros : [idEconomico  : economico.id]).collect{item -> item};
servico = nulo;
percorrer(listaServicos) { servicos ->
	serv = [
    		itemLista : servicos?.servico?.itemLista,
      		descricaoServico : servicos?.servico?.descricao
    ];
 	servico = serv
}
  
listaPessoaJuridica = fonteContribuintes.busca(criterio : 'id = ' + economico.contribuinte.id).collect{item -> item};
pessoaJuridica = nulo;
percorrer(listaPessoaJuridica) { pessoasJuridicas ->
	pessoaEmpresa = [
    		porteEmpresa : enumerador.converter(pessoasJuridicas?.pessoaJuridica?.porteEmpresa),
      		optanteSimplesNacional : enumerador.converter(pessoasJuridicas?.pessoaJuridica?.optanteSimples)
    ];
 	pessoaJuridica = pessoaEmpresa
}

listaMovimentacoes = fonteMovimentacoes.busca(criterio : 'economico.id = ' + economico.id).collect{item -> item};  
movimentacoes = [];
percorrer(listaMovimentacoes){ mov ->
	se(mov.situacaoEconomico != ""){
  		movimentacao = [
  			situacaoEconomico : mov.situacaoEconomico,
    		dtSituacao : mov.dtSituacao,
    		descricao : mov.descricao,
    		nroProcesso : mov.nroProcesso  	
  		]
  		movimentacoes << movimentacao;
  	}
}

linha = [
  	id : economico.id,
    nomeFantasia : economico.nomeFantasia,
  	codigo: economico.codigo,
    idContador : economico.idContador,
  	apartamento: economico.apartamento,
  	bloco: economico.bloco,
    situacao : enumerador.converter(economico.situacao),
    regimeCobrancaIss : enumerador.converter(economico.regimeCobrancaIss),
  	cep: economico.cep,
    enderecoFormatado : economico.enderecoFormatado,
  	complemento: economico.complemento,
  	numero: economico.numero,
  	contribuinte: [
    	idContribuinte: economico.contribuinte.id,
  		codigoContribuinte: economico.contribuinte.codigo, 
  		nomeContribuinte : economico.contribuinte.nome,
  		cpfCnpjContribuinte : economico.contribuinte.cpfCnpj,
  		tipoPessoa : economico.contribuinte.tipoPessoa,
  		situacaoContribuinte : economico.contribuinte.situacao
    ],
  	bairro: [
    	nomeBairro: economico.bairro.nome
    ],
  	condominio: [
    	nomeCondominio: economico.condominio.nome,
  		tipoCondominio: economico.condominio.tipoCondominio
    ],
  	distrito : [
    	nomeDistrito: economico.distrito.nome
    ],
    logradouro : [
  		tipoLogradouroDescricao: economico.logradouro.tipoLogradouroDescricao,
  		tipoLogradouroAbreviatura: economico.logradouro.tipoLogradouroAbreviatura,
  		nomeLogradouro: economico.logradouro.nome,
  		nomeLoteamento: economico.loteamento.nome
    ],
  	pessoaJuridica : pessoaJuridica,
  	numeroTelefone : numeroTelefone,
	atividade : atividade,
  	servico : servico,
  	movimentacoes : movimentacoes
  ]

	fonte.inserirLinha(linha);
	imprimir linha;
  	imprimir "------------------";
}
retornar fonte;