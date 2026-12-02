enumerador = importar "enumerador";

esquema_geral = [
  nroDocumento: Esquema.inteiro,
  processo:  Esquema.caracter,
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
  ]),
  ano_divida : Esquema.inteiro,
  valor_principal : Esquema.numero,
  correcao : Esquema.numero,
  juros : Esquema.numero,
  multa : Esquema.numero,
  total : Esquema.numero,
  inscricao: Esquema.caracter,
  endImovel : Esquema.caracter,
  endContribuinte: Esquema.caracter,
  data_extenso: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema_geral);

// 1 - Função para formatar cpf/cnpj

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

// 2 - Função para checar se é nulo

checkNull = { valor ->
  //imprimir valor
  checked = '';
  se(valor) {
    checked = valor;
  }
  return checked;
}

/****************************************************************************************************/
/*                                 INFORMAÇÕES DA NOTIFICAÇÃO                                       */
/****************************************************************************************************/

resposta = Dados.tributos.v2.notificacoesDividas.subLote.busca(campos:"observacao", parametros: [subLote: parametros.subLote]);

percorrer(resposta) { notificacao ->

  contribuinte = nulo;
  inscricaoImobiliaria = nulo;
  atividade = nulo;
  servico = nulo;
  creditoTributario = nulo;
  bairroReferente = nulo;
  condominioReferente = nulo;
  distritoReferente = nulo;
  localidadeReferente = nulo;
  logradouroReferente = nulo;
  loteamentoReferente = nulo;
  observacao = notificacao.observacao
  endContribuinte = ''
  endImovel = ''

  se (notificacao.contribuinte != nulo) {
    contribuinte = [
      codigo: notificacao.contribuinte.codigo,
      nome: notificacao.contribuinte.nome,
      cpfCnpj: formataCpfCnpj(notificacao.contribuinte.cpfCnpj),
      inscricaoMunicipal: notificacao.contribuinte.inscricaoMunicipal,
      nomeFantasia: notificacao.contribuinte.nomeFantasia,
      site: notificacao.contribuinte.site,
      situacao: enumerador.converter(notificacao.contribuinte.situacao),
      tipoPessoa: enumerador.converter(notificacao.contribuinte.tipoPessoa)
    ];
    
    
    fonteEnderecos = Dados.tributos.v2.contribuinte.enderecos;
				filtroEnderecos = "principal = 'SIM'"
				dadosEnderecos = fonteEnderecos.busca(criterio: filtroEnderecos,parametros:["idContribuinte": notificacao.contribuinte.id])
				percorrer (dadosEnderecos) { itemEnderecos ->
                  	endContribuinte = itemEnderecos.logradouro.tipoLogradouroDescricao + ' '+itemEnderecos.logradouro.nome
					endContribuinte +=  checkNull(itemEnderecos.numero) == '' ? ', S/Nº ': ', nr '+itemEnderecos.numero
                  	endContribuinte +=  checkNull(itemEnderecos.complemento) == '' ? ', ': ', '+itemEnderecos.complemento
                  	endContribuinte +=  checkNull(itemEnderecos.apartamento) == '0' ? '': ', apto '+itemEnderecos.apartamento
                  	endContribuinte +=  checkNull(itemEnderecos.bloco) == '0' ? '': ', bloco '+itemEnderecos.bloco
                  	endContribuinte +=  checkNull(itemEnderecos.bairro.nome) == '' ? '': ', bairro '+itemEnderecos.bairro.nome
	               	endContribuinte +=  checkNull(itemEnderecos.distrito.nome) == '' ? '': ', distrito '+itemEnderecos.distrito.nome
                  	endContribuinte +=  checkNull(itemEnderecos.cep) == '' ? '': ', Cep '+ Caracteres.subTexto(itemEnderecos.cep,0,5)+'-'+Caracteres.subTexto(itemEnderecos.cep,5,3)
                  	endContribuinte +=  checkNull(itemEnderecos.municipio.nome) == '' ? '': ', '+itemEnderecos.municipio.nome+'/'+itemEnderecos.municipio.estado.uf
			}	
  }
  
  
  se (notificacao.inscricaoImobiliaria != nulo) {
    i_imovel = notificacao.idImovel
	inscricaoImobiliaria = notificacao.inscricaoImobiliaria;
    fonteImoveis = Dados.tributos.v2.imoveis;
		filtroImoveis = "id = $i_imovel"
		dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)
		percorrer (dadosImoveis) { itemImoveis ->
          
          	se (itemImoveis.enderecoCorrespondencia.valor == 'IMOVEL'){ 
          			endImovel = itemImoveis.logradouro.tipoLogradouroDescricao  + ' '+itemImoveis.logradouro.nome
					endImovel +=  checkNull(itemImoveis.numero) == '' ? ', S/Nº ': ', nr '+itemImoveis.numero
                  	endImovel +=  checkNull(itemImoveis.complemento) == '' ? ', ': ', '+itemImoveis.complemento
                  	endImovel +=  checkNull(itemImoveis.apartamento) == '0' ? '': ', apto '+itemImoveis.apartamento
                  	endImovel +=  checkNull(itemImoveis.bloco) == '0' ? '': ', bloco '+itemImoveis.bloco
                  	endImovel +=  checkNull(itemImoveis.bairro.nome) == '' ? '': ', bairro '+itemImoveis.bairro.nome
	               	endImovel +=  checkNull(itemImoveis.distrito.nome) == '' ? '': ', distrito '+itemImoveis.distrito.nome
                  	endImovel +=  checkNull(itemImoveis.cep) == '' ? '': ', Cep '+ Caracteres.subTexto(itemImoveis.cep,0,5)+'-'+Caracteres.subTexto(itemImoveis.cep,5,3)
                  	endImovel +=  ', Itatiaia/RJ'
            }	
     }

  }
 

  
  /***************************************************************************************************/
  /*                            INFORMAÇÕES ENVIADAS PARA O RELATÓRIO                                */
  /***************************************************************************************************/
  
  pagina = [
    nroDocumento: parametros.nroDocumento?.valor,
    processo: notificacao.observacao,
    contribuinte: contribuinte,
    inscricao : notificacao.numeroInscricao?:"",
    ano_divida : notificacao.ano,
  	valor_principal : notificacao.valorTributoInscritoMoedaCorrente,
  	correcao : notificacao.valorCorrecaoAtual,
  	juros : notificacao.valorJurosAtual,
  	multa : notificacao.valorMultaAtual,
  	total :   notificacao.valorTributoInscritoMoedaCorrente,
    
    endContribuinte : endContribuinte,
  	endImovel  : endImovel,
    
    data_extenso : Datas.dia(Datas.hoje()) +' de '+Datas.nomeMes(Datas.hoje()) + ' de '+ Datas.ano(Datas.hoje())+''
  ];

  fonte.inserirLinha(pagina);

}

retornar fonte;