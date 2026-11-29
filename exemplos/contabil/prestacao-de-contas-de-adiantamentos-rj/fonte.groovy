/*****************
17/04/2019 - Criar Lista de Devolução - José Vitor
13/05/2019 - Alterar regra de busca das Arrecadações - José Vitor
13/04/2020 - Executar caso seja feito devoluções sem nenhuma prestação de contas - Gabriel
15/04/2020 - Erro de execução quando o adiantamento é de exerc diferente do empenho(retirar filtros) - Gabriel - CI-77813
15/04/2020 - Mensagem para informar que o empenho não foi localizado mais amigável(suspender) - Gabriel - CI-77813
12/06/2025 - Quem é ignorado são as anulações com ano diferente do ano do pagamento e não com ano diferente do ano do empenho também foi removido as receitas (arrecadações) da lista de devoluções conforme conversado com o Guilhermy - ticket 53136 do movidesk
07/08/2025 - Atualizado por pedro.correa para aceitar filtrar por mais de um número de empenho - com base no ticket 55387
******************/

utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  dataEmpenho : 			 Esquema.caracter,
  processoDespesa : 		 Esquema.caracter,
  numeroOrgao : 			 Esquema.caracter,
  numeroUnidade : 			 Esquema.caracter,
  numeroFuncional : 		 Esquema.caracter,
  numeroProjAtiv :			 Esquema.caracter,
  numeroNaturezaDespesa :	 Esquema.caracter,
  numeroRecurso : 			 Esquema.caracter,
  numeroDespesa : 			 Esquema.caracter,
  nAdiantamento:			 Esquema.caracter,
  descricaoOrgao : 			 Esquema.caracter,
  descricaoUnidade : 		 Esquema.caracter,
  descricaoFuncional : 		 Esquema.caracter,
  descricaoProjAtiv : 		 Esquema.caracter,
  descricaoNaturezaDespesa : Esquema.caracter,
  descricaoRecurso : 	 	 Esquema.caracter,
  especificacao :			 Esquema.caracter,
  nomeCredor :		 		 Esquema.caracter,
  enderecoCredor :			 Esquema.caracter,
  nEnderecoCredor :			 Esquema.caracter,
  telefoneCredor :			 Esquema.caracter,
  cpfCnpjCredor :			 Esquema.caracter,
  cidadeCredor :			 Esquema.caracter,
  ufCredor :				 Esquema.caracter,
  idEmpenho :				 Esquema.caracter,
  numeroEmpenho:			 Esquema.caracter,
  anoEmpenho:				 Esquema.caracter,
  valorEmpenho: 			 Esquema.numero,
  dataPrestacao:			 Esquema.caracter,
  valorDevolvido:			 Esquema.numero,
  valorPrestacao:			 Esquema.numero,
  valorPendente:			 Esquema.numero,
  valorPago:			 	 Esquema.numero,
  listaComprovantes :		 Esquema.lista(
    Esquema.objeto([
      tipo:  Esquema.caracter,
      numero : Esquema.caracter,
      data : Esquema.caracter,
      finalidade : Esquema.caracter,
      valor : Esquema.numero
    ])),
  listaDevolucoes :		 Esquema.lista(
    Esquema.objeto([
      tipo:  Esquema.caracter,
      numero : Esquema.caracter,
      data : Esquema.caracter,
      finalidade : Esquema.caracter,
      valor : Esquema.numero
    ])),
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
]
fonte = Dados.dinamico.v2.novo(esquema);

/*Parametros do Relatório*/
entidade  = parametros.entidade.valor;
exercicio = parametros.exercicio.valor;
p_numeroEmpenho = parametros.p_numeroEmpenho.selecionados.valor;
assinatura = parametros.assinatura?.valor?:"";

// lista de assinantes
listaAssinaturas = [];
fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
criteriosAssinantes = "entidade.id = $entidade and grupoConfiguracaoAssinatura.descricao = '$assinatura'";
ordenacaoAssinatura = "assinante.ordem asc"
fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
nome                = "";
cpf                 = "";
funcao              = "";
complemento         = "";

imprimir criteriosAssinantes;
percorrer(fonteAssinaturas){ assinatura ->
  se(fonteAssinaturas){
    nome = assinatura.assinante.nome;
    cpf =  assinatura.assinante.cpfFormatado;
    funcao = assinatura.assinante.funcao;
    complemento =  assinatura.assinante.complemento;   	
    listaAssinaturas << [
      nome: assinatura.assinante.nome,
      cpf: assinatura.assinante.cpfFormatado,
      funcao: assinatura.assinante.funcao, 
      complemento: assinatura.assinante.complemento
    ];
  }
}

//Prepara os componentes de formatação
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"}
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"}
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"}
// pegando as formatações das mascaras de configurações do sistema
marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
marcaraOrganograma 	 = utilitarios.formatacaoMascara(idOrganograma);
marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

//Variáveis
/*empId =	nulo;
anoAdiantamento = "";
numeroEmpenho =  "";
anoEmpenho = "";
dataEmpenho =  "";
processoDespesa = "";
cpfCnpjCredor =  "";
numeroOrgao = "";
numeroUnidade = "";
numeroFuncional = "";
numeroProjAtiv = "";
numeroNaturezaDespesa = "";
numeroRecurso = "";
nAdiantamento = "";
descricaoOrgao = "";
descricaoUnidade = "";
descricaoFuncional =  "";
descricaoProjAtiv = "";
descricaoNaturezaDespesa = "";
descricaoRecurso = "";
nomeCredor = "";
idCredor = "";
numeroDespesa = "";
dataPrestacao = "";
especificacao = "";
valorEmpenho = 0.0;
anoEmpenho = "";
qtdItens = 0;*/

empId = nulo;
//Busca ID do empenho e Numero e DataProcesso
percorrer(p_numeroEmpenho){p_empenho ->
  dataPrestacao = "";
  filtroEmpenhos = "exercicio.ano = $exercicio and entidade.id = $entidade and numeroCadastro.numero = $p_empenho"
  dadosEmpenhos = Dados.contabilidade.v1.empenhos.busca(campos: "id, identificador, numero, camposAdicionais(padrao(ano_processo_desp, processo_desp))",criterio: filtroEmpenhos)
  
  percorrer(dadosEmpenhos){ dE ->
    empId = dE.id
    processoDespesa  = dE.camposAdicionais?.padrao?.processo_desp?:"" 
    processoDespesa += "/" 
    processoDespesa += dE.camposAdicionais?.padrao?.ano_processo_desp?:"";
    
    se(dE.identificador != 'ADIANTAMENTO'){
      suspender("O empenho $dE.numero / $exercicio não é do tipo ADIANTAMENTO na entidade informada")
    }
  }
  
  //Se não encontrar o empenho, encerra o script e informa o usuário
  se(empId==nulo){
    suspender("O empenho $dE.numero / $exercicio não existe na entidade informada")
  }
  
  //Busca da prestação de contas
  fonteAdiantamentoContabil = Dados.contabilidade.v1.adiantamentoContabil;
  filtroAdiantamentoContabil = "pagamento.empenho.id = $empId"
  dadosAdiantamentoContabil = fonteAdiantamentoContabil.lista(criterio: filtroAdiantamentoContabil,campos: "pagamento(empenho(id, numeroCadastro(numero), exercicio(ano), data, despesa(organograma(organogramaPai(numero, descricao), numero, descricao), funcao(numero), subfuncao(numero), programa(numero, descricao), acao(numero, descricao), natureza(numero, descricao), numero), recursoVinculo(recurso(numero, descricao)), credor(nome, id, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)), tipo), especificacao, valor), exercicio(ano), valorTotalPagamento), numeroCadastro(numero)")
  
  qtdItens = 0;
  valorPago = 0;
  valorPrestacao = 0;
  percorrer (dadosAdiantamentoContabil) { i ->
    qtdItens++;
    
    anoAdiantamento = 		i.pagamento.exercicio.ano;
    numeroEmpenho  = 		 	i.pagamento.empenho.numeroCadastro.numero;
    anoEmpenho = 				i.pagamento.empenho.exercicio.ano;
    dataEmpenho  = 			i.pagamento.empenho.data.formatar("dd/MM/yyyy");
    anoEmpenho = 				Datas.ano(i.pagamento.empenho.data);
    numeroOrgao =			utilitarios.formatarCampo(marcaraOrganograma,i.pagamento.empenho.despesa.organograma.organogramaPai.numero);
    numeroUnidade =			utilitarios.formatarCampo(marcaraOrganograma,i.pagamento.empenho.despesa.organograma.numero);
    numeroFuncional =			i.pagamento.empenho.despesa.funcao.numero + "."  + i.pagamento.empenho.despesa.subfuncao.numero + "." + i.pagamento.empenho.despesa.programa.numero;
    numeroProjAtiv =			i.pagamento.empenho.despesa.acao.numero;
    numeroNaturezaDespesa =	utilitarios.formatarCampo(marcaraNaturezaDespesa,i.pagamento.empenho.despesa.natureza.numero);
    numeroRecurso  = 			utilitarios.formatarCampo(marcaraRecurso,i.pagamento.empenho.recursoVinculo.recurso.numero);
    descricaoOrgao =			i.pagamento.empenho.despesa.organograma.organogramaPai.descricao;
    descricaoUnidade =		i.pagamento.empenho.despesa.organograma.descricao;
    descricaoFuncional =	 	i.pagamento.empenho.despesa.programa.descricao;
    descricaoProjAtiv =		i.pagamento.empenho.despesa.acao.descricao;
    descricaoNaturezaDespesa =i.pagamento.empenho.despesa.natureza.descricao;
    descricaoRecurso =	 	i.pagamento.empenho.recursoVinculo.recurso.descricao;
    nomeCredor =		 		i.pagamento.empenho.credor.nome;
    idCredor =		 		i.pagamento.empenho.credor.id;
    numeroDespesa  = 			i.pagamento.empenho.despesa.numero;
    valorPago +=			 	i.pagamento.valorTotalPagamento;
    especificacao =		 	i.pagamento.empenho.especificacao;
    valorEmpenho =			i.pagamento.empenho.valor;
    nAdiantamento = 			i.numeroCadastro.numero;
    nAdiantamento +=			"/"+anoAdiantamento;
    se(i.pagamento.empenho.credor.tipo == "JURIDICA"){
      cpfCnpjCredor =	i.pagamento.empenho.credor.credorJuridica?.pessoaJuridica?.cnpj?:"";
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
    }
    se(i.pagamento.empenho.credor.tipo == "FISICA"){
      cpfCnpjCredor = i.pagamento.empenho.credor.credorFisica?.pessoaFisica?.cpf?:"";
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
    }
  }
  
  //Fonte Comprovantes
  camposComprovantes = "comprovanteVinculo.comprovante.numero,comprovanteVinculo.comprovante.valor,comprovanteVinculo.comprovante.finalidade,comprovanteVinculo.comprovante.tipo.descricao,prestacaoContas.dataPrestacao";
  criterioComprovante = "prestacaoContas.adiantamentoDiaria.pagamento.empenho.entidade.id = $entidade and prestacaoContas.adiantamentoDiaria.pagamento.empenho.exercicio.ano = $exercicio and prestacaoContas.adiantamentoDiaria.pagamento.empenho.id = $empId";
  fonteComprovantesprestacoesContas = Dados.contabilidade.v1.comprovantes.prestacoesContas;
  dadosComprovantesprestacoesContas = fonteComprovantesprestacoesContas.busca(campos: camposComprovantes, criterio: criterioComprovante)
  listaComprovantes = [];
  percorrer (dadosComprovantesprestacoesContas) { comprovantes ->
    dataPrestacao = comprovantes.prestacaoContas.dataPrestacao?.formatar("dd/MM/yyyy")?:""
    listaComprovantes << [
      tipo: 		comprovantes.comprovanteVinculo.comprovante.tipo.descricao,
      numero :		comprovantes.comprovanteVinculo.comprovante.numero,
      data: 		comprovantes.prestacaoContas.dataPrestacao?.formatar("dd/MM/yyyy")?:"",
      finalidade: 	comprovantes.comprovanteVinculo.comprovante.finalidade,
      valor : 		comprovantes.comprovanteVinculo.comprovante.valor
    ]
    valorPrestacao += comprovantes.comprovanteVinculo.comprovante.valor;
  }
  
  //Busca da lista de devoluções
  valorDevolvido = 0;
  dataFormatada = "";
  
  //Fonte de Anulações(Valor devolvido)
  camposAnlPagEmp = "valorAnulacaoBaixa, numeroCadastro.numero, anulacao(data, motivo, exercicio.ano), pagamento.data";
  criterioAnlPagEmp = "pagamento.empenho.id = $empId";
  anlPagEmp = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
  anlPagEmp = anlPagEmp.busca(campos: camposAnlPagEmp,criterio: criterioAnlPagEmp)
  listaDevolucoes = []
  percorrer (anlPagEmp) { itemAnlPagEmp ->
    dataAnulacaoEmp = itemAnlPagEmp.anulacao.data
    dataPagamentoEmp = itemAnlPagEmp.pagamento.data
    se(""+Datas.ano(dataAnulacaoEmp) != ""+Datas.ano(dataPagamentoEmp)){//Caso não seja referente ao exercício, adicionar as receitas
      continuar()
    }    
    dataFormatada = dataAnulacaoEmp?.formatar("dd/MM/yyyy")?:""
    listaDevolucoes << [
      tipo: 		"Anulação de Pagamento de Empenho",
      numero :	"$itemAnlPagEmp.numeroCadastro.numero/$itemAnlPagEmp.anulacao.exercicio.ano",
      data: 		dataFormatada,
      finalidade:	itemAnlPagEmp.anulacao.motivo,
      valor : 	itemAnlPagEmp.valorAnulacaoBaixa
    ]
    valorDevolvido += itemAnlPagEmp.valorAnulacaoBaixa;
  }
  
  //Fonte de receitas(Valor devolvido)
  /*camposRecArrecadaOrc = "arrecadacao(id, data, valor, numeroDocumento, especificacao), exercicio.ano";
criterioRecArrecadaOrc = "entidade.id = $entidade and receitaOrcamentaria.natureza.numero like '1922%'";

recArrecadaOrc = Dados.contabilidade.v1.receitas.arrecadacoesOrcamentarias;
recArrecadaOrc = recArrecadaOrc.busca(campos: camposRecArrecadaOrc, criterio: criterioRecArrecadaOrc)
se(recArrecadaOrc){
percorrer (recArrecadaOrc) { itemRecArrecadaOrc ->
dataArrecadacao = itemRecArrecadaOrc.arrecadacao.data
se(Datas.ano(dataArrecadacao) == exercicio){
continuar()
}
//Percorrer fonte arrecadacoesOrcamentarias para buscar camposAdicionais
arrecadaOrc = Dados.contabilidade.v1.arrecadacoesOrcamentarias;
camposArrecadaOrc = "id, camposAdicionais.padrao(numero_empenho, ano_empenho)";
criterioArrecadaOrc = "entidade.id = $entidade and id = $itemRecArrecadaOrc.arrecadacao.id";
arrecadaOrc = arrecadaOrc.busca(campos: camposArrecadaOrc, criterio: criterioArrecadaOrc)
percorrer (arrecadaOrc) { itemArrecadaOrc ->
auxNumEmpenho = itemArrecadaOrc.camposAdicionais.padrao.numero_empenho;
auxAnoEmpenho = itemArrecadaOrc.camposAdicionais.padrao.ano_empenho;
imprimir "auxEmpenho: $auxNumEmpenho/$auxAnoEmpenho - $itemArrecadaOrc.id";
imprimir "Empenho: $numeroEmpenho/$anoEmpenho - $itemRecArrecadaOrc.arrecadacao.id";
se(numeroEmpenho == auxNumEmpenho && anoEmpenho == auxAnoEmpenho){
dataFormatada = dataArrecadacao.formatar("dd/MM/yyyy")
listaDevolucoes << [
tipo: 		"Arrecadação",
numero :	"$itemRecArrecadaOrc.arrecadacao.numeroDocumento",
data: 		dataFormatada,
finalidade:	itemRecArrecadaOrc.arrecadacao.especificacao,
valor : 		itemRecArrecadaOrc.arrecadacao.valor
]
valorAnl = itemRecArrecadaOrc.arrecadacao.valor 
imprimir "VALOR ANULADO: $valorAnl";
valorDevolvido += valorAnl;
}
}
}
}*/
  //FONTE ENDERECOS
  enderecos = Dados.contabilidade.v1.enderecos;
  camposEnderecos = "id,numero ,municipio(nome, estado(uf)), logradouro(nome), credor(id)";
  enderecos = enderecos.busca(campos: camposEnderecos, criterio: "credor.id = $idCredor");
  enderecoCredor = "";
  nEnderecoCredor = "";
  cidadeCredor = "";
  ufCredor = "";
  percorrer(enderecos){ endereco ->
    enderecoCredor = endereco.logradouro?.nome?:"";
    nEnderecoCredor = endereco.numero?:"";
    cidadeCredor = endereco.municipio?.nome?:"";
    ufCredor = endereco.municipio?.estado?.uf?:"";
  }
  
  telefoneCredor = "";
  fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
  camposTelefoneCredor   = "tipo,numero,principal,credor.id";
  criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)";
  telefones = fonteTelefoneCredor.busca(campos:camposTelefoneCredor, criterio:criterioTelefoneCredor, primeiro: true);
  telefoneCredor = telefones?.numero?:"";
  se (telefoneCredor != ""){telefoneCredor = utilitarios.formatacoesUtilitarias("TELEFONE", telefoneCredor);}  
  
  valorPendente = 0;
  valorPendente = valorPago - (valorPrestacao+valorDevolvido);
  
  fonte.inserirLinha([
    numeroEmpenho : 			numeroEmpenho,
    anoEmpenho:					anoEmpenho,
    dataEmpenho : 				dataEmpenho,
    processoDespesa : 			processoDespesa,
    numeroOrgao : 				numeroOrgao,
    numeroUnidade : 			numeroUnidade,
    numeroFuncional : 			numeroFuncional,
    numeroProjAtiv :			numeroProjAtiv,
    numeroNaturezaDespesa :		numeroNaturezaDespesa,
    numeroRecurso :				numeroRecurso,
    numeroDespesa :				numeroDespesa,
    nAdiantamento:				nAdiantamento,
    descricaoOrgao : 			descricaoOrgao,
    descricaoUnidade : 			descricaoUnidade,
    descricaoFuncional : 		descricaoFuncional,
    descricaoProjAtiv : 		descricaoProjAtiv,
    descricaoNaturezaDespesa : 	descricaoNaturezaDespesa,
    descricaoRecurso : 	 	 	descricaoRecurso,
    especificacao :			 	especificacao,	 
    nomeCredor :		 		nomeCredor,	 
    enderecoCredor :			enderecoCredor,
    nEnderecoCredor:			nEnderecoCredor,
    telefoneCredor :			telefoneCredor,		 
    cpfCnpjCredor :			 	cpfCnpjCredor,		 
    cidadeCredor :			 	cidadeCredor,
    ufCredor :				 	ufCredor,
    idEmpenho :					empId,
    valorEmpenho : 			 	valorEmpenho,
    dataPrestacao :			 	dataPrestacao?:dataFormatada,
    valorPrestacao :			 	valorPrestacao,
    valorPendente :			 	valorPendente,
    valorPago :			 	 	valorPago,
    valorDevolvido :			 	valorDevolvido,
    listaComprovantes :		 	listaComprovantes,
    listaDevolucoes :			listaDevolucoes,
    listaAssinaturas :			listaAssinaturas
  ])
  
  
  se(qtdItens == 0){
    listaComprovantes = [];
    listaComprovantes << [
      tipo:"",
      numero :"",
      data:"",
      finalidade:"",
      valor :0
    ]
    
    listaDevolucoes = [];
    listaDevolucoes << [
      tipo:"",
      numero :"",
      data:"",
      finalidade:"",
      valor :0
    ]
    fonte.inserirLinha([
      numeroEmpenho :"",
      anoEmpenho:"",
      dataEmpenho :"",
      processoDespesa :"",
      numeroOrgao :"",
      numeroUnidade :"",
      numeroFuncional :"",
      numeroProjAtiv :"",
      numeroNaturezaDespesa :"",
      numeroRecurso :"",
      numeroDespesa :"",
      nAdiantamento:"",
      descricaoOrgao :"",
      descricaoUnidade :"",
      descricaoFuncional :"",
      descricaoProjAtiv :"",
      descricaoNaturezaDespesa :"",
      descricaoRecurso :"",
      especificacao :"",
      nomeCredor :"",
      enderecoCredor :"",
      nEnderecoCredor:"",
      telefoneCredor :"",
      cpfCnpjCredor :"",
      cidadeCredor :"",
      ufCredor :"",
      idEmpenho :empId,
      valorEmpenho:0,
      dataPrestacao:"",
      valorPrestacao:0,
      valorPendente:0,
      valorPago:0,
      valorDevolvido:0,
      especificacao :"",
      listaComprovantes :listaComprovantes,
      listaDevolucoes : listaDevolucoes,
      listaAssinaturas: listaAssinaturas
    ]) 
    imprimir "gerando lista vazia.. "
    imprimir "assinatura: $listaAssinaturas; Comprovantes: $listaComprovantes; Devolucoes: $listaDevolucoes"
  }
}
retornar fonte