esquema = [
  entidade_nome: Esquema.caracter,
  solicitacao_numero: Esquema.caracter,
  solicitacao_ano: Esquema.caracter,
  solicitacaoPagamento: Esquema.caracter,
  solicitacaoPrazoEntrega: Esquema.caracter,
  solicitacaoLocalEntrega: Esquema.caracter,
  solicitacaoData: Esquema.caracter,
  solicitacao_observacao: Esquema.caracter,
  solicitacao_situacao: Esquema.caracter,
  solicitacao_rejeicaoNome: Esquema.caracter,
  
  dataAnulacao: Esquema.caracter,
  item_anulacao: Esquema.caracter,
  situacao: Esquema.caracter,
  motivo: Esquema.caracter,
  soma: Esquema.numero,
  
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
  dtHomologacao: Esquema.caracter,
  sequencial_numero: Esquema.caracter,
  contrato_numero: Esquema.caracter,
  contrato_ano:  Esquema.caracter,
  contrato_data: Esquema.caracter,
  validade_contrato: Esquema.caracter,
  contrato_aditivo: Esquema.caracter,
  validade_aditivo: Esquema.caracter,
  item_descricao: Esquema.caracter,
  item_especificacao: Esquema.caracter,
  item_valor_unitario: Esquema.numero,
  item_quantidade: Esquema.numero,  
  item_valor_total: Esquema.numero,
  item_unidade: Esquema.caracter,
  item_numero: Esquema.caracter,
  item_marca: Esquema.caracter,
  item_tipo: Esquema.caracter,
  item_codigo: Esquema.caracter,
  item_codigoEspec: Esquema.caracter,
  organograma: Esquema.caracter,
  organograma_descricao: Esquema.caracter,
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
  
  entidade_nome: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_complemento: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_sigla: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  
  assinante_nome: Esquema.caracter,
  assinante_cpfCnpj: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

//Fontes
fonteEntidades = Dados.contratos.v1.entidades;
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes;
fonteSolicitacoesFornecimento = Dados.contratos.v1.solicitacoesFornecimento;
fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;
fonteIntegracoesContabeisDados = Dados.contratos.v1.integracoesContabeisDados;
fonteEnderecos = Dados.contratos.v1.pessoas.enderecos;
fonteEmails = Dados.contratos.v1.pessoas.emails;
fonteTelefones = Dados.contratos.v1.pessoas.telefones;
fontePessoascontasbancarias = Dados.contratos.v1.pessoascontasbancarias;

//Parâmetros
p_entidade = parametros.p_entidade?.selecionado?.valor?:"";
p_solicitacao = parametros.p_solicitacao?.valor?:"";
p_solicitacaoAno = parametros.p_solicitacaoAno?.valor?:"";
p_itemAnulacao = parametros.itemAnulacao?.valor?:"";
p_assinatura = parametros.p_assinatura?.valor?:"";
id = parametros.id?.valor?:null;
assinantes = parametros.assinantes?.selecionado?.valor?:"";

//Variaveis
valor_anterior = 0
numeroRecebimento = 0
saldo_anterior = 0

/*if(p_recebimento == 1){
saldo_anterior = 0
}else{saldo_anterior = 0}*/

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
fornecedor_inscricao_municipal = "";
fornecedor_inscricao_estadual = "";
pessoa_tipo = "";
dadosAnulacao = 0.0;

entidade_nome = "";
entidade_endereco = "";
entidade_bairro = "";
entidade_numero = "";
entidade_complemento = "";
entidade_municipio = "";
entidade_estado = "";
entidade_cep = "";
entidade_sigla = "";
entidade_cnpj = "";
entidade_telefone = "";
entidade_email = "";
entidade_site = "";

assinante_nome = "";
assinante_cpfCnpj = "";

dataAnulacao = "";
item_anulacao = "";
situacao = "";
motivo = "";
soma = 0;

// Busca os assinantes

if(id != 0 && id != null){
  
}else{
  if(assinantes){
    filtroGruposAssinantes = "entidades.id = $p_entidade and grupoAssinatura.id = $assinantes"
    dadosGruposAssinantes = fonteGruposAssinantes.busca(criterio: filtroGruposAssinantes,campos: "responsavel(pessoa(nome, cpfCnpj))")
    
    percorrer (dadosGruposAssinantes) { ass ->
      assinante_nome = ass.responsavel.pessoa.nome
      assinante_cpfCnpj = ass.responsavel.pessoa.cpfCnpj
    }
  }
}

//Monta os dados da solicitação

//filtro = "entidade.id = $p_entidade and solicitacaoFornecimento.contratacao.fornecedor.id = ${p_fornecdedor} and solicitacaoFornecimento.numero = $p_solicitacao and numero <= $p_recebimento"
if(id != 0 && id != null){
  filtro = "id = $id";
}else{
  filtro = "entidade.id = $p_entidade and numero = $p_solicitacao and ano = $p_solicitacaoAno"
}
imprimir filtro
dadosFornecimento = fonteSolicitacoesFornecimento.busca(criterio: filtro, campos: "entidade(id, nome), id, ano, numero, situacao, observacao, dataSolicitacao, vlTotalSolFornec, dataAutorizacaoRejeicao, parametroExercicio(exercicio), fornecedor(pessoa(nome, cpfCnpj, id, inscricaoMunicipal)), processoAdministrativo(idProcessoAdministrativo, numeroProcesso, objeto, parametroExercicio(exercicio), descricaoModalidade), organograma(numero, descricao), contratacao(id, ano, anoProcesso, dataAssinatura, dataFimVigencia, sequencial, numeroTermo), prazoEntrega(descricao), localEntrega(descricao), formaPagamento(descricao), aditivo(dataAditivo, dataFinalNova, sequencial), contratacao.processoAdministrativo.dataProcesso, responsavelAutorizacaoRejeicao.pessoa.nome, contratacao.camposAdicionais.SEI.numero_SEI", ordenacao:"numero asc")

//imprimir "dadosFornecimento: ${JSON.escrever(dadosFornecimento.collect{it})}"

//id_pessoa_fornecedor = "";

percorrer (dadosFornecimento){ i ->
  
  // Busca os dados da entidade
  
  filtroEntidades = "id = $i.entidade.id"
  dadosEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "nome, sigla, cnpj, bairro, endereco, cep, numero, complemento, telefone, site, email, nomeEstado, nomeMunicipio")
  
  percorrer (dadosEntidades) { ent ->
    imprimir ent
    entidade_nome = ent.nome?:""
    entidade_endereco = ent.endereco?:""
    entidade_bairro = ent.bairro?:""
    entidade_numero = ent.numero?:""
    entidade_complemento = ent.complemento?:""
    entidade_nomeMunicipio = ent.nomeMunicipio?:""
    entidade_nomeEstado = ent.nomeEstado?:""
    entidade_cep = ent.cep?:""
    entidade_sigla = ent.sigla?:""
    entidade_cnpj = ent.cnpj?:""
    entidade_telefone = ent.telefone?:""
    entidade_email = ent.email?:""
    entidade_site = ent.site?:null
    imprimir "entidade_site -- $entidade_site"
  }
  
  // Busca se houve anulação
  fonteAnl = Dados.contratos.v1.anulacao.itens;
  if(id != 0 && id != null){
    imprimir "tem id"
    //filtroItens = "solFornecItem.solicitacaoFornecimento.id = $i.id"
    dadosItens = fonteAnl.busca(campos: "vlAnulado, anulacao(dataAnulacao, solicitacaoFornecimento(numero, situacao, ano)), solFornecItem(solicitacaoFornecimento(id))").collect{it}.findAll{it.solFornecItem.solicitacaoFornecimento.id == i.id}
  }else{
    imprimir "nao tem id"
    filtroItens = "entidade.id = $p_entidade and solFornecItem.solicitacaoFornecimento.numero = $i.numero"
    dadosItens = fonteAnl.busca(criterio: filtroItens,campos: "vlAnulado, anulacao(numero, dataAnulacao, motivo,  solicitacaoFornecimento(numero, situacao, ano))").collect{it}.findAll{it.anulacao.solicitacaoFornecimento.ano == i.ano}
  }
  
  percorrer (dadosItens) { anl ->
    imprimir "entrou no percorrer anl"
    
    if(p_itemAnulacao != ""){
      if(anl.anulacao.numero != Numeros.numero(p_itemAnulacao)){
        continuar()
      }
    }
    
    dataAnulacao = anl.anulacao.dataAnulacao.formatar("dd/MM/yyyy")
    situacao = anl.anulacao.solicitacaoFornecimento.situacao
    motivo = anl.anulacao.motivo
    soma += anl.vlAnulado
    imprimir soma
  }
  
  se(situacao == "ANULADA"){
    situacao = "ANULADA"
  }senao{
    se(soma > 0){
      situacao = "PARCIAL"
    }senao{
      situacao = "CONCLUIDA"
    }
  }
  imprimir "situacao -- $situacao"
  
  //imprimir i
  id_pessoa_fornecedor = i.fornecedor.pessoa.id;
  idRecebimento = i.id;
  numeroRecebimento = i.numero;
  saldo_inicial = i.vlTotalSolFornec;
  contratacaoID = i.contratacao.id;
  solicitacao_numero = i.numero;
  solicitacao_ano = i.ano;
  //imprimir "Id Pessoa "+id_pessoa_fornecedor
  //imprimir "Id Recebimento "+idRecebimento
  //imprimir "Numro do Recebimento "+numeroRecebimento
  //imprimir "Id do Contratação "+contratacaoID
  imprimir "Número da Solicitação de Fornecimento: $solicitacao_numero"
  imprimir "Ano da Solicitação de Fornecimento: $solicitacao_ano"
  
  //imprimir "Saldo Anterior: "+valor_anterior
  entidade_nome = i.entidade.nome;
  solicitacaoId = i.id;
  solicitacaoPagamento = i.formaPagamento?.descricao?:"";
  solicitacaoPrazoEntrega = i.prazoEntrega?.descricao?:"";
  solicitacaoLocalEntrega = i.localEntrega?.descricao?:"";
  solicitacaoData = i.dataSolicitacao ? i.dataSolicitacao.formatar("dd/MM/yyyy") : "";
  solicitacao_observacao = i.observacao?:"";
  solicitacao_situacao = i.situacao?:"";
  solicitacao_rejeicaoNome = i.responsavelAutorizacaoRejeicao?.pessoa?.nome?:"";
  fornecedor_nome = i.fornecedor.pessoa.nome;
  fornecedor_cpfCnpj = i.fornecedor.pessoa.cpfCnpj;
  processo_id = i.processoAdministrativo.idProcessoAdministrativo;
  processo_numero = i.processoAdministrativo.numeroProcesso;
  processo_ano = i.contratacao.anoProcesso;
  processo_objeto = i.processoAdministrativo.objeto;
  processo_modalidade = i.processoAdministrativo.descricaoModalidade;
  sequencial_numero = i.contratacao?.sequencial?:"";
  contrato_numero = i.contratacao?.numeroTermo?:"";
  contrato_data = i.contratacao.dataAssinatura;
  validade_contrato = i.contratacao.dataFimVigencia;
  contrato_aditivo = i.aditivo?.sequencial?:"";
  validade_aditivo = i.aditivo?.dataFinalNova != Datas.dataHora(1800,1,1,0,0) ? i.aditivo.dataFinalNova : i.aditivo.dataAditivo;
  contrato_ano = i.contratacao?.ano?:"";
  organograma = i.organograma.numero;
  organograma_descricao = i.organograma.descricao;
  processoSEI = i.contratacao?.camposAdicionais?.SEI?.numero_SEI?:null;
}

// Busca a data de homologação

filtroAtosFinais = "processoAdministrativo.id = $processo_id";
dadosAtosFinais = fonteAtosFinais.busca(criterio: filtroAtosFinais,campos: "dhAto", primeiro: true)

//imprimir "data atos finais -- ${dadosAtosFinais.dhAto.formatar("dd/MM/yyyy")}"

//Busca o Endereço do Fornecedor
imprimir "id_pessoa_fornecedor --> " + id_pessoa_fornecedor
filtroEnderecos = "pessoa.id = ${id_pessoa_fornecedor}"
itemEnderecos = fonteEnderecos.busca(criterio: filtroEnderecos,campos: "complemento, numero, cep, descricao, logradouro(nome), bairro(nome), municipio(nome, estado(uf)), pessoa(tipo,inscricaoMunicipal, pessoaJuridica(inscricaoEstadual))")
percorrer (itemEnderecos) { dadosEnderecos ->
  imprimir "entrou no percorrer"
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
imprimir "teste --> " + fornecedor_inscricao_municipal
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
emails = fonteEmails.busca(criterio: filtroEmails,campos: "email")
percorrer (emails) { email ->
  fornecedor_email = email.email?:"";
  //imprimir "fornecedor_email -- $fornecedor_email"
}
//imprimir "Email ok"
//Busca o telefone do Fornecedor

filtroTelefones = "pessoa.id = ${id_pessoa_fornecedor}"
telefones = fonteTelefones.busca(criterio: filtroTelefones,campos: "numero")
percorrer (telefones) { telefone ->
  fornecedor_telefone = telefone.numero?:"";
  //imprimir "fornecedor_telefone -- $fornecedor_telefone"
}
//imprimir "Telefone ok"

//Busca as interações com a Contabilidade 

numero_empenho = 0
empenho_ano = ""
despesa_numero = ""
despesa_descricao = ""
despesa_mascara = ""
desdobramento = ""
objeto_contratacao = ""
recurso_numero = ""
recurso_descricao = ""
solicitacaoFornecimento = ""

filtroIntegracoesContabeisDados = "contratacao.id = ${contratacaoID}" 
IntegracaodadosContabeis = fonteIntegracoesContabeisDados.busca(criterio: filtroIntegracoesContabeisDados,campos: "despesa(mascaraFormatada, mascara, recursoContabil(numeroFormatado, descricao), numeroDespesa, descricao), interacaoContabilidade(solicitacaoFornecimento(numero)), interacaoContratoContabil(desdobramento, empenhoContabilidade(numeroEmpenho, anoEmpenho), interacaoContabilidade(sequencial), despesa(mascara)), contratacao(objetoContratacao)").collect{it}.findAll{it.interacaoContabilidade.solicitacaoFornecimento.numero == solicitacao_numero}

percorrer (IntegracaodadosContabeis) { dadosContabeis ->
  numero_empenho = dadosContabeis.interacaoContratoContabil?.empenhoContabilidade?.numeroEmpenho?:0;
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

/*filtroItens = "solicitacaoFornecimento.id = ${solicitacaoId}"
dadosItens = fonteItens.busca(criterio: filtroItens,campos: "material(descricaoCompleta, tipoMaterial), valorUnitario, contratacaoItem(marca(descricao)), especificacao(descricao, unidadeMedida(simbolo)), numero, valorTotal, quantidade")*/

filtroItens = "entidade.id = $p_entidade and solFornecItem.solicitacaoFornecimento.numero = $solicitacao_numero"
dadosItens = fonteAnl.busca(criterio: filtroItens,campos: "vlAnulado, qtdAnulada, anulacao(numero, dataAnulacao, solicitacaoFornecimento(numero, situacao, ano)), solFornecItem(valorUnitario, valorTotal, quantidade, numero, contratacaoItem(marca(descricao)), especificacao(codigoEspecificacao, descricao, unidadeMedida(simbolo)), material(codigoMaterial, descricaoCompleta, tipoMaterial))").collect{it}.findAll{it.anulacao.solicitacaoFornecimento.ano == solicitacao_ano}

percorrer (dadosItens){ anlItem ->
  
  if(p_itemAnulacao != ""){
    if(anlItem.anulacao.numero != Numeros.numero(p_itemAnulacao)){
      continuar() 
    }
  }
  
  //imprimir anlItem
  item_anulacao = anlItem.anulacao.numero;
  item_descricao = anlItem.solFornecItem.material.descricaoCompleta;
  item_especificacao = anlItem.solFornecItem.especificacao.descricao;
  item_valor_total = anlItem.vlAnulado;
  item_quantidade = anlItem.qtdAnulada;
  item_valor_unitario = anlItem.solFornecItem.valorUnitario;
  item_unidade = anlItem.solFornecItem.especificacao.unidadeMedida.simbolo;
  item_numero = anlItem.solFornecItem.numero;
  item_marca = anlItem.solFornecItem.contratacaoItem?.marca?.descricao?:"";
  item_codigo = anlItem.solFornecItem?.material?.codigoMaterial?:"";
  item_codigoEspec = anlItem.solFornecItem?.especificacao?.codigoEspecificacao?:"";
  
  switch(anlItem.solFornecItem.material.tipoMaterial) {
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
  registro = [
    entidade_nome: entidade_nome,
    saldo_anterior: saldo_anterior,
    solicitacao_numero:  solicitacao_numero,
    solicitacao_ano: solicitacao_ano,
    solicitacaoPagamento: solicitacaoPagamento,
    solicitacaoPrazoEntrega: solicitacaoPrazoEntrega,
    solicitacaoLocalEntrega: solicitacaoLocalEntrega,
    solicitacaoData: solicitacaoData,
    solicitacao_observacao: solicitacao_observacao,
    solicitacao_situacao: solicitacao_situacao,
    solicitacao_rejeicaoNome: solicitacao_rejeicaoNome,
    
    dataAnulacao: dataAnulacao,
    item_anulacao: item_anulacao,
    situacao: situacao,
    motivo: motivo,
    soma: soma,
    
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
    dtHomologacao: dadosAtosFinais?.dhAto ? dadosAtosFinais.dhAto.formatar("dd/MM/yyyy") : "",
    sequencial_numero: sequencial_numero,
    contrato_numero: contrato_numero,
    contrato_ano:  contrato_ano,
    contrato_data: contrato_data.formatar('dd/MM/yyyy'),
    validade_contrato: validade_contrato != Datas.data(1800,1,1) ? validade_contrato.formatar('dd/MM/yyyy') : "",
    contrato_aditivo: contrato_aditivo,
    validade_aditivo: validade_aditivo != Datas.data(1800,1,1) ? validade_aditivo.formatar('dd/MM/yyyy') : "",
    item_descricao: item_descricao,
    item_especificacao: item_especificacao,
    item_valor_unitario: item_valor_unitario,
    item_quantidade: item_quantidade,
    item_valor_total: item_valor_total,
    item_unidade: item_unidade,
    item_numero: item_numero,
    item_marca: item_marca,
    item_tipo: item_tipo,
    item_codigo: item_codigo,
    item_codigoEspec: item_codigoEspec,
    organograma: organograma,
    organograma_descricao: organograma_descricao,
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
    processoSEI: processoSEI,
    //Entidade
    entidade_nome: entidade_nome,
    entidade_endereco: entidade_endereco,
    entidade_bairro: entidade_bairro,
    entidade_numero: entidade_numero,
    entidade_complemento: entidade_complemento,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_cep: entidade_cep,
    entidade_sigla: entidade_sigla,
    entidade_cnpj: entidade_cnpj,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    
    assinante_nome: assinante_nome,
    assinante_cpfCnpj: assinante_cpfCnpj
  ]
  //imprimir registro
  
  fonte.inserirLinha(registro)
}
retornar fonte;