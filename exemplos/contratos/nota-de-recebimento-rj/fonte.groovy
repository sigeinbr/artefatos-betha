esquema = [
  entidade_nome: Esquema.caracter,
  solicitacao_numero: Esquema.caracter,
  solicitacao_ano: Esquema.caracter,
  solicitacao_observacao: Esquema.caracter,
  recebimento_numero: Esquema.caracter,
  valor_inicial: Esquema.numero,
  valor_recebimento: Esquema.numero,
  vlAnulado: Esquema.numero,
  fornecedor_nome: Esquema.caracter,
  fornecedor_cpfCnpj: Esquema.caracter,
  fornecedor_inscricao_municipal: Esquema.caracter,
  fornecedor_inscricao_estadual: Esquema.caracter,
  fornecedor_email: Esquema.caracter,
  fornecedor_telefone: Esquema.caracter,
  fornecedor_endereco: Esquema.caracter,
  fornecedor_numero: Esquema.caracter,
  fornecedor_cep: Esquema.caracter,
  fornecedor_complemento: Esquema.caracter,
  fornecedor_bairro: Esquema.caracter,
  fornecedor_cidade: Esquema.caracter,
  fornecedor_estado: Esquema.caracter,
  processo_numero: Esquema.caracter,  
  processo_ano: Esquema.caracter,
  processo_objeto: Esquema.caracter,  
  processo_modalidade: Esquema.caracter,
  sequencial_numero: Esquema.caracter,
  contrato_numero: Esquema.caracter,
  contrato_ano:  Esquema.caracter,
  contrato_data: Esquema.caracter,
  validade_contrato:  Esquema.caracter,
  contrato_aditivo:  Esquema.caracter,
  validade_aditivo:  Esquema.caracter,
  item_descricao: Esquema.caracter,
  item_valor_unitario: Esquema.numero,
  item_quantidade: Esquema.numero,  
  item_valor_total: Esquema.numero,
  item_unidade: Esquema.caracter,
  item_numero: Esquema.caracter,
  item_marca: Esquema.caracter,
  item_tipo: Esquema.caracter,
  item_codigo: Esquema.caracter,
  item_espec: Esquema.caracter,
  item_codigoEspec: Esquema.caracter,
  saldo_anterior: Esquema.numero,
  organograma: Esquema.caracter,
  organograma_descricao: Esquema.caracter,
  data_recebimento: Esquema.caracter,
  numero_empenho: Esquema.numero,
  empenho_ano: Esquema.caracter,
  despesa_numero: Esquema.caracter,
  despesa_descricao: Esquema.caracter,
  despesa_mascara: Esquema.caracter,
  desdobramento: Esquema.caracter,
  objeto_contratacao: Esquema.caracter,
  recurso_numero: Esquema.caracter,
  recurso_descricao: Esquema.caracter,
  conta_numero: Esquema.caracter,
  conta_digito: Esquema.caracter,
  agencia_nome: Esquema.caracter,
  agencia_numero: Esquema.caracter,
  agencia_digito: Esquema.caracter,
  pessoa_tipo: Esquema.caracter,
  processoSEI: Esquema.caracter,
  listaComprovante: Esquema.lista(Esquema.objeto([
    comprovante_numero: Esquema.caracter,
    comprovante_emissao: Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

//Fontes
fonteComprovantes = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.comprovantes;
fonteRecebimentos = Dados.contratos.v1.solicitacoesFornecimento.recebimentos;
fonteItens = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.itens;
fonteIntegracoesContabeisDados = Dados.contratos.v1.integracoesContabeisDados;
fonteEnderecos = Dados.contratos.v1.pessoas.enderecos;
fonteEmails = Dados.contratos.v1.pessoas.emails;
fonteTelefones = Dados.contratos.v1.pessoas.telefones;
fontePessoascontasbancarias = Dados.contratos.v1.pessoascontasbancarias;

//Parâmetros
p_entidade = parametros.p_entidade.valor;
//p_fornecdedor = parametros.p_fornecdedor.valor;
p_solicitacao = parametros.p_solicitacao.valor;
p_recebimento = parametros.p_recebimento.valor;

//Variaveis
valor_anterior = 0
numeroRecebimento = 0
saldo_anterior = 0

if(p_recebimento == 1){
  saldo_anterior = 0
}else{saldo_anterior = 0}

conta_numero = "";
conta_digito = "";
agencia_nome = "";
agencia_numero = "";
agencia_digito = "";
fornecedor_telefone = "";
fornecedor_email = "";
fornecedor_endereco = "";
fornecedor_numero = "";
fornecedor_cep = "";
fornecedor_complemento = "";
fornecedor_cidade = "";
fornecedor_bairro = "";
fornecedor_estado = "";
dadosAnulacao = 0.0;

listaComprovante = [];

//Monta os dados da solicitação

filtro = "entidade.id = $p_entidade and solicitacaoFornecimento.id = $p_solicitacao and numero <= $p_recebimento"
imprimir filtro
camposRec = "entidade(nome), id, observacao, dataDefinitiva, valorTotal, numero, solicitacaoFornecimento(id, ano, numero, vlTotalSolFornec, parametroExercicio(exercicio), fornecedor(pessoa(nome, cpfCnpj, id, inscricaoMunicipal)), processoAdministrativo(numeroProcesso, objeto, parametroExercicio(exercicio), descricaoModalidade), organograma(numero, descricao), contratacao(id, ano, anoProcesso, dataAssinatura, dataFimVigencia, sequencial, numeroTermo), aditivo(dataFinalNova, sequencial)), solicitacaoFornecimento.contratacao.camposAdicionais.SEI.numero_SEI"
dadosRecebimentos = fonteRecebimentos.busca(criterio: filtro, campos:camposRec, ordenacao:"numero asc")

//imprimir "dadosRecebimentos: ${JSON.escrever(dadosRecebimentos.collect{it})}"

//id_pessoa_fornecedor = "";

percorrer (dadosRecebimentos){ i ->
  
  fonteAnulacao = Dados.contratos.v1.anulacao.itens;
  filtroAnulacao = "entidade.id = $p_entidade and solFornecItem.solicitacaoFornecimento.numero = $i.solicitacaoFornecimento.numero"
  dadosAnulacao = fonteAnulacao.busca(criterio: filtroAnulacao,campos: "vlAnulado, anulacao(solicitacaoFornecimento(ano))").collect{it}.findAll{it.anulacao.solicitacaoFornecimento.ano == i.solicitacaoFornecimento.ano}.sum{it.vlAnulado}
  
  imprimir "dadosAnulacao -- $dadosAnulacao"
  
  //imprimir i
  id_pessoa_fornecedor = i.solicitacaoFornecimento.fornecedor.pessoa.id;
  idRecebimento = i.id;
  numeroRecebimento = i.numero;
  saldo_inicial = i.solicitacaoFornecimento.vlTotalSolFornec;
  contratacaoID = i.solicitacaoFornecimento.contratacao.id;
  solicitacao_numero = i.solicitacaoFornecimento.numero;
  solicitacao_ano = i.solicitacaoFornecimento.ano;
  //imprimir "Id Pessoa "+id_pessoa_fornecedor
  //imprimir "Id Recebimento "+idRecebimento
  //imprimir "Numro do Recebimento "+numeroRecebimento
  //imprimir "Id do Contratação "+contratacaoID
  imprimir "Número da Solicitação de Fornecimento: $solicitacao_numero"
  imprimir "Ano da Solicitação de Fornecimento: $solicitacao_ano"
  
  if(p_recebimento == 1){
    saldo_anterior = saldo_inicial
  }
  if(i.numero < p_recebimento){
    valor_anterior += i.valorTotal;
    saldo_anterior = saldo_inicial-valor_anterior;
  }
  
  //imprimir "Saldo Anterior: "+valor_anterior
  entidade_nome = i.entidade.nome;
  solicitacaoId = i.solicitacaoFornecimento.id;
  solicitacao_numero = i.solicitacaoFornecimento.numero;
  solicitacao_ano = i.solicitacaoFornecimento.ano;
  solicitacao_observacao = i.observacao?:"";
  recebimento_numero = i.numero;
  valor_inicial = i.solicitacaoFornecimento.vlTotalSolFornec;
  valor_recebimento = i.valorTotal;
  dadosAnulacao = dadosAnulacao;
  fornecedor_nome = i.solicitacaoFornecimento.fornecedor.pessoa.nome;
  fornecedor_cpfCnpj = i.solicitacaoFornecimento.fornecedor.pessoa.cpfCnpj;
  processo_numero = i.solicitacaoFornecimento.processoAdministrativo.numeroProcesso;
  processo_ano = i.solicitacaoFornecimento.contratacao.anoProcesso;
  processo_objeto = i.solicitacaoFornecimento.processoAdministrativo.objeto;
  processo_modalidade = i.solicitacaoFornecimento.processoAdministrativo.descricaoModalidade;
  sequencial_numero = i.solicitacaoFornecimento?.contratacao?.sequencial?:"";
  contrato_numero = i.solicitacaoFornecimento?.contratacao?.numeroTermo?:"";
  contrato_data = i.solicitacaoFornecimento.contratacao.dataAssinatura;
  validade_contrato = i.solicitacaoFornecimento.contratacao.dataFimVigencia;
  contrato_aditivo = i.solicitacaoFornecimento?.aditivo?.sequencial?:"";
  validade_aditivo = i.solicitacaoFornecimento?.aditivo?.dataFinalNova?:"";
  contrato_ano = i.solicitacaoFornecimento?.contratacao?.ano?:"";
  organograma = i.solicitacaoFornecimento.organograma.numero;
  organograma_descricao = i.solicitacaoFornecimento.organograma.descricao;
  data_recebimento = i.dataDefinitiva;
  processoSEI = i.solicitacaoFornecimento?.contratacao?.camposAdicionais?.SEI?.numero_SEI?:null;
}

//Busca o Endereço do Fornecedor

filtroEnderecos = "pessoa.id = ${id_pessoa_fornecedor}"
itemEnderecos = fonteEnderecos.busca(criterio: filtroEnderecos,campos: "complemento, numero, cep, descricao, logradouro(nome), bairro(nome), municipio(nome, estado(uf)), pessoa(tipo,inscricaoMunicipal, pessoaJuridica(inscricaoEstadual))")
percorrer (itemEnderecos) { dadosEnderecos ->
  fornecedor_endereco = dadosEnderecos.logradouro?.nome?:"";
  fornecedor_numero = dadosEnderecos.numero?:"";
  fornecedor_cep = dadosEnderecos.cep?:"";
  fornecedor_complemento = dadosEnderecos.complemento?:"";
  fornecedor_bairro = dadosEnderecos.bairro?.nome?:"";
  fornecedor_cidade = dadosEnderecos.municipio?.nome?:"";
  fornecedor_estado = dadosEnderecos.municipio?.estado?.uf?:"";
  fornecedor_inscricao_municipal = dadosEnderecos.pessoa?.inscricaoMunicipal?:"";
  fornecedor_inscricao_estadual = dadosEnderecos.pessoa?.pessoaJuridica?.inscricaoEstadual?:"";
  pessoa_tipo = dadosEnderecos.pessoa?.tipo?:"";
}
//imprimir "Endereço ok"
//Buscas as contas do Fornecedor

filtroContas = "pessoa.id = ${id_pessoa_fornecedor}" 
contas = fontePessoascontasbancarias.busca(criterio: filtroContas,campos:"numero, digito, agencia(numeroAgencia, digitoAgencia, nome), id")
percorrer(contas){contasbancarias ->
  conta_numero = contasbancarias.numero?:"";
  conta_digito = contasbancarias.digito?:"";
  agencia_nome = contasbancarias.agencia.nome?:"";
  agencia_numero = contasbancarias.agencia?.numeroAgencia?:"";
  agencia_digito = contasbancarias.agencia?.digitoAgencia?:"";
}
//imprimir "Contas ok"
//Busca o Email do Fornecedor

filtroEmails = "pessoa.id = ${id_pessoa_fornecedor}"
emails = fonteEmails.busca(criterio: filtroEmails,campos: "descricao")
percorrer (emails) { email ->
  fornecedor_email = email.descricao?:"";
}
//imprimir "Email ok"
//Busca o telefone do Fornecedor

filtroTelefones = "pessoa.id = ${id_pessoa_fornecedor}"
telefones = fonteTelefones.busca(criterio: filtroTelefones,campos: "descricao")
percorrer (telefones) { telefone ->
  fornecedor_telefone = telefone.descricao?:"";
}
//imprimir "Telefone ok"

//Busca o numero do comprovante

filtroComprovantes = "solicitacaoFornecimentoRecebimento.id = ${idRecebimento}"
dadosComprovantes = fonteComprovantes.busca(criterio: filtroComprovantes,campos: "comprovante(numeroComprovante, dataEmissao)")
percorrer (dadosComprovantes) { comprovante ->
  comprovante_numero = comprovante.comprovante.numeroComprovante;
  comprovante_emissao = comprovante.comprovante.dataEmissao;
  
  listaComprovante << [
    comprovante_numero: comprovante_numero, 
    comprovante_emissao: comprovante_emissao.formatar("dd/MM/yyyy")
  ]
}
  imprimir listaComprovante
//imprimir "Comprovante ok"
//Busca as interações com a Contabilidade 

filtroIntegracoesContabeisDados = "contratacao.id = ${contratacaoID}" 
IntegracaodadosContabeis = fonteIntegracoesContabeisDados.busca(criterio: filtroIntegracoesContabeisDados,campos: "despesa(mascaraFormatada, mascara, recursoContabil(numeroFormatado, descricao), numeroDespesa, descricao), interacaoContabilidade(solicitacaoFornecimento(numero)), interacaoContratoContabil(desdobramento, empenhoContabilidade(numeroEmpenho, anoEmpenho), interacaoContabilidade(sequencial), despesa(mascara)), contratacao(objetoContratacao)").collect{it}.findAll{it.interacaoContabilidade.solicitacaoFornecimento.numero == solicitacao_numero}

percorrer (IntegracaodadosContabeis) { dadosContabeis ->
  numero_empenho = dadosContabeis.interacaoContratoContabil?.empenhoContabilidade?.numeroEmpenho?:"";
  empenho_ano = dadosContabeis.interacaoContratoContabil?.empenhoContabilidade?.anoEmpenho?:"";
  despesa_numero = dadosContabeis.despesa.numeroDespesa;
  despesa_descricao = dadosContabeis.despesa.descricao;
  despesa_mascara = dadosContabeis.despesa?.mascara?:"";
  desdobramento = dadosContabeis.interacaoContratoContabil?.desdobramento?:"";
  objeto_contratacao = dadosContabeis.contratacao?.objetoContratacao?:"";
  recurso_numero = dadosContabeis.despesa.recursoContabil.numeroFormatado;
  recurso_descricao = dadosContabeis.despesa.recursoContabil.descricao;
  solicitacaoFornecimento = dadosContabeis.interacaoContabilidade.solicitacaoFornecimento.numero?:"";
  
  /*imprimir "Desdobramento "+desdobramento
imprimir  despesa_mascara
imprimir "Mscara Sem Formatação"+dadosContabeis.despesa.mascara
imprimir "Mscara Com Formatação"+dadosContabeis.despesa.mascaraFormatada*/
}
/*imprimir "SOLICITACAO NUMERO -- $solicitacao_numero"
imprimir "solicitacaoFornecimento -- $solicitacaoFornecimento"
imprimir "EMPENHO -- $numero_empenho"*/

//imprimir "Dados Contábeis ok"
//Busca os valores dos itens das contratações

filtroItens = "solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.id = ${solicitacaoId} and solicitacaoFornecimentoRecebimento.numero = ${recebimento_numero}"
dadosItens = fonteItens.busca(criterio: filtroItens,campos: "quantidade, valorTotal,solicitacaoFornecimentoItem(material(descricaoCompleta, tipoMaterial, codigoMaterial), especificacao(descricaoCompleta), valorUnitario, contratacaoItem(marca(descricao)), especificacao(codigoEspecificacao, unidadeMedida(simbolo)),numero)")

imprimir "solicitacao_ano: $solicitacao_ano"

percorrer (dadosItens){ item ->
  //imprimir item
  item_descricao = item.solicitacaoFornecimentoItem.material.descricaoCompleta;
  item_valor_total = item.valorTotal;
  item_quantidade = item.quantidade;
  item_valor_unitario = item.solicitacaoFornecimentoItem.valorUnitario;
  item_unidade = item.solicitacaoFornecimentoItem.especificacao.unidadeMedida.simbolo;
  item_numero = item.solicitacaoFornecimentoItem.numero;
  item_marca = item.solicitacaoFornecimentoItem?.contratacaoItem?.marca?.descricao?:"";
  item_codigo = item.solicitacaoFornecimentoItem?.material?.codigoMaterial?:"";
  item_codigoEspec = item.solicitacaoFornecimentoItem?.especificacao?.codigoEspecificacao?:"";
  item_tipo = item.solicitacaoFornecimentoItem?.material?.tipoMaterial?:"";
  item_espec = item.solicitacaoFornecimentoItem?.especificacao?.descricaoCompleta?:"";
  
  switch(item.solicitacaoFornecimentoItem.material.tipoMaterial) {
    case "MATERIAL":
    item_tipo = "M"
    break;
    case "PERMANENTE":
    item_tipo = "P"
    break;
    case "SERVICO":
    item_tipo = "S"
  }
  
  //Fim
  fonte.inserirLinha([
    entidade_nome: entidade_nome,
    saldo_anterior: saldo_anterior,
    solicitacao_numero:  solicitacao_numero,
    solicitacao_ano: solicitacao_ano,
    solicitacao_observacao: solicitacao_observacao,
    recebimento_numero: recebimento_numero,
    valor_inicial: valor_inicial,
    valor_recebimento: valor_recebimento,
    vlAnulado: dadosAnulacao?:0.0,
    fornecedor_inscricao_municipal: fornecedor_inscricao_municipal,
    fornecedor_inscricao_estadual: fornecedor_inscricao_estadual,
    fornecedor_nome: fornecedor_nome,
    fornecedor_email: fornecedor_email,
    fornecedor_telefone: fornecedor_telefone,
    fornecedor_endereco: fornecedor_endereco,
    fornecedor_numero: fornecedor_numero,
    fornecedor_cep: fornecedor_cep,
    fornecedor_complemento: fornecedor_complemento,
    fornecedor_cidade: fornecedor_cidade,
    fornecedor_bairro: fornecedor_bairro,
    fornecedor_estado: fornecedor_estado,
    fornecedor_cpfCnpj: fornecedor_cpfCnpj,
    processo_numero: processo_numero,
    processo_ano: processo_ano,
    processo_objeto: processo_objeto,
    processo_modalidade: processo_modalidade,
    sequencial_numero: sequencial_numero,
    contrato_numero: contrato_numero,
    contrato_ano:  contrato_ano,
    contrato_data: contrato_data.formatar('dd/MM/yyyy'),
    validade_contrato: validade_contrato,
    contrato_aditivo:  contrato_aditivo,
    validade_aditivo:  validade_aditivo.formatar('dd/MM/yyyy'),
    item_descricao: item_descricao,
    item_valor_unitario: item_valor_unitario,
    item_quantidade: item_quantidade,
    item_valor_total: item_valor_total,
    item_unidade: item_unidade,
    item_numero: item_numero,
    item_marca: item_marca,
    item_tipo: item_tipo,
    item_codigo: item_codigo,
    item_espec: item_espec,
    item_codigoEspec: item_codigoEspec,
    organograma: organograma,
    organograma_descricao: organograma_descricao,
    data_recebimento: data_recebimento.formatar('dd/MM/yyyy'),
    listaComprovante: listaComprovante,
    /*comprovante_numero: comprovante_numero,
comprovante_emissao: comprovante_emissao.formatar('dd/MM/yyyy'),*/
    numero_empenho: numero_empenho,
    empenho_ano: empenho_ano,
    despesa_numero: despesa_numero,
    despesa_descricao: despesa_descricao,
    despesa_mascara: despesa_mascara,
    desdobramento: desdobramento,
    objeto_contratacao: objeto_contratacao,
    recurso_numero: recurso_numero,
    recurso_descricao: recurso_descricao,
    conta_numero: conta_numero,
    conta_digito: conta_digito,
    agencia_nome: agencia_nome,
    agencia_numero: agencia_numero,
    agencia_digito: agencia_digito,
    pessoa_tipo: pessoa_tipo,
    processoSEI: processoSEI
  ])
}

retornar fonte;

