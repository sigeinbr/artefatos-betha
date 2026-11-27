paramEntidade = parametros.p_entidade.selecionado.valor;
p_ataAno      = parametros.p_ataAno.selecionado.valor;
p_assinante   = parametros.p_assinante.selecionado?.valor?:nulo;
p_assinanteOrg= parametros.p_assinanteOrg.selecionado?.valor?:nulo;
p_testemunha1 = parametros.p_testemunha1.selecionado?.valor?:nulo;
p_testemunha2 = parametros.p_testemunha2.selecionado?.valor?:nulo;
p_formaJulgamento = "$parametros.p_formaJulgamento.selecionado.valor";

assinanteNome = ""
assinanteCpfCpj = ""
testemunha1Nome = ""
testemunha1Cpf = ""
testemunha2Nome = ""
testemunha2Cpf = ""
//paramEntidade = contextoExecucao.idEntidade; // retorna a entidade atual

fonteGruposAssinantes = Dados.compras.v1.gruposAssinantes;
fonteAtasregistropreco = Dados.compras.v1.atasregistropreco;
fonteAtasregistroprecoitem = Dados.compras.v1.atasregistropreco.atasregistroprecoitem;
fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;

criterioGeralAta = "entidade.id = $paramEntidade and id = $p_ataAno"

formataCPFCNPJ = {numero ->
  if ((numero.removeEspacos().length() > 0) || (numero == null)){
    numero = numero.replaceAll('^0123456789','')
    if (numero.tamanho() == 11){
      mascara = ~/(\d{3})(\d{3})(\d{3})(\d{2})/
      numero.replaceAll(mascara){ documento, a, b, c, d ->
        docFormatado = "${a}.${b}.${c}-${d}"
      }
    }else{
      mascara = ~/(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})/
      numero.replaceAll(mascara){ cnpj, a, b, c, d, e ->
        docFormatado = "${a}.${b}.${c}/${d}-${e}"
      } 
    }  
    retornar docFormatado
  }else{
    retornar ''
  }
}

//Entidade
fonteEntidades = Dados.compras.v1.entidades;
filtroEntidades = "id = $paramEntidade"
dadosEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "id, cnpj")

//Assinante da Empresa
se(p_assinante){
  fonteResponsaveis = Dados.compras.v1.pessoas.responsaveis;
  filtroResponsaveis = "pessoa.id = $p_assinante"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "pessoa(nome, cpfCnpj, pessoaFisica(rg, orgaoEmissorRG)), cargo(nome)", primeiro: true)
  
  assinanteNome = dadosResponsaveis.pessoa?.nome?:""
  assinanteCpfCpj = dadosResponsaveis.pessoa?.cpfCnpj?:""
  assinanteCargo = dadosResponsaveis.cargo?.nome?:""
  assinanteRG = dadosResponsaveis.pessoa?.pessoaFisica?.rg?:""
  assinanteOrgao = dadosResponsaveis.pessoa?.pessoaFisica?.orgaoEmissorRG?:""
}

//Assinante do Responsável do organograma
se(p_assinanteOrg){
  fonteResponsaveis = Dados.compras.v1.pessoas.responsaveis;
  filtroResponsaveis = "pessoa.id = $p_assinanteOrg"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "pessoa(nome, cpfCnpj, pessoaFisica(rg, orgaoEmissorRG)), cargo(nome)", primeiro: true)
  
  assinanteOrgNome = dadosResponsaveis.pessoa?.nome?:""
  assinanteOrgCpfCpj = dadosResponsaveis.pessoa?.cpfCnpj?:""
  assinanteOrgCargo = dadosResponsaveis.cargo?.nome?:""
  assinanteOrgRG = dadosResponsaveis.pessoa?.pessoaFisica?.rg?:""
  assinanteOrgOrgao = dadosResponsaveis.pessoa?.pessoaFisica?.orgaoEmissorRG?:""
}

//Testemunha 1
se(p_testemunha1){
  fonteResponsaveis = Dados.compras.v1.pessoas.responsaveis;
  filtroResponsaveis = "pessoa.id = $p_testemunha1"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "pessoa(nome, cpfCnpj)", primeiro: true)
  
  testemunha1Nome = dadosResponsaveis.pessoa?.nome?:""
  testemunha1Cpf = dadosResponsaveis.pessoa?.cpfCnpj?:""
}

//Testemunha 2
se(p_testemunha2){
  fonteResponsaveis = Dados.compras.v1.pessoas.responsaveis;
  filtroResponsaveis = "pessoa.id = $p_testemunha2"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "pessoa(nome, cpfCnpj)", primeiro: true)
  
  testemunha2Nome = dadosResponsaveis.pessoa?.nome?:""
  testemunha2Cpf = dadosResponsaveis.pessoa?.cpfCnpj?:""
}


retornaParticipante = { codEnt, numeroProcesso, exercicio ,cnpj ->  
  listaRepresentantes = []
  filtroParticipantes = "processoAdministrativo.numeroProcesso = $numeroProcesso and processoAdministrativo.parametroExercicio.exercicio = $exercicio and fornecedor.pessoa.cpfCnpj like '$cnpj' and entidade.id = $codEnt"
  dadosParticipantes = fonteParticipantes.busca(criterio: filtroParticipantes,campos: "nomeRepresentante, cpfRepresentante, fornecedor(responsavel(cargo(nome)))")
  dadosParticipantes.each{
    listaRepresentantes << [
      nome : it.nomeRepresentante, 
      cpf  : formataCPFCNPJ(it.cpfRepresentante?:"__________________________")
    ]}
  retornar listaRepresentantes
}

esquema = [
  dataAberturaEnvelope : Esquema.caracter,
  dataAberturaEnvelopeSemFormat : Esquema.data,
  dataDaAta : Esquema.caracter,
  prazoVencimento : Esquema.caracter,
  //Assinante pela empresa
  nomeAssinante : Esquema.caracter,
  cpfAssinante : Esquema.caracter,
  cargoAssinante : Esquema.caracter,
  RGassinante : Esquema.caracter,
  orgaoAssinante : Esquema.caracter,
  numeroEndAss : Esquema.caracter,
  municipioEndAss : Esquema.caracter,
  bairroEndAss : Esquema.caracter,
  logradouroEndAss : Esquema.caracter,
  //Assinante pelo organograma
  nomeOrgAssinante : Esquema.caracter,
  cpfOrgAssinante : Esquema.caracter,
  cargoOrgAssinante : Esquema.caracter,
  RGOrgassinante : Esquema.caracter,
  orgaoOrgAssinante : Esquema.caracter,
  numeroEndOrgAss : Esquema.caracter,
  municipioEndOrgAss : Esquema.caracter,
  bairroEndOrgAss : Esquema.caracter,
  logradouroEndOrgAss : Esquema.caracter,
  //Testemunhas
  testemunha1Nome : Esquema.caracter,
  testemunha1Cpf : Esquema.caracter,
  testemunha2Nome : Esquema.caracter,
  testemunha2Cpf : Esquema.caracter,
  m_dataDaAta : Esquema.caracter,
  nomeModalidade : Esquema.caracter,
  numeroModalidade : Esquema.caracter,
  numeroProcesso : Esquema.caracter,
  numModalidade : Esquema.caracter,
  anoModalidade : Esquema.caracter,
  numeroSolicitacao : Esquema.caracter,
  anoSolicitacao : Esquema.caracter,
  tipoContratacao : Esquema.caracter,
  objeto : Esquema.caracter,
  objetoProc : Esquema.caracter,
  observacao : Esquema.caracter,
  entidade_cnpj : Esquema.caracter,
  entidade_rua : Esquema.caracter, 
  entidade_numero : Esquema.caracter,
  entidade_bairro : Esquema.caracter,
  entidade_cep : Esquema.caracter,
  entidade_cidade : Esquema.caracter,
  entidade_estado : Esquema.caracter,
  formaEspecial : Esquema.caracter,
  anoLei : Esquema.inteiro,
  numeroLei : Esquema.inteiro,
  artigoLei : Esquema.inteiro,
  incisoLei : Esquema.caracter,
  formato_preco : Esquema.caracter,
  listaEndereco: Esquema.lista(Esquema.objeto([
    numero: Esquema.caracter,
    municipio: Esquema.caracter,
    bairro: Esquema.caracter,
    logradouro: Esquema.caracter,
  ])),
  listaFornecedores: Esquema.lista(Esquema.objeto([
    fornecedorNome: Esquema.caracter,
    fornecedorCNPJCPF: Esquema.caracter,
    fornecedorNomeRepresentante: Esquema.caracter,
    fornecedorCPFRepresentante: Esquema.caracter,
    fornecedorEndereco: Esquema.caracter,
    fornecedorItensListados: Esquema.caracter,
    fornecedorEspecificacoesItens: Esquema.lista(Esquema.objeto([
      itemCodigo: Esquema.caracter,
      itemLote: Esquema.caracter,
      itemEspecificacao: Esquema.caracter,
      itemUnidade: Esquema.caracter,
      itemMarca: Esquema.caracter,
      itemQuantidade: Esquema.caracter,
      itemValorUnitario: Esquema.numero,
      itemValorTotal: Esquema.numero,
      itemValorTotalFonte: Esquema.numero
    ]))
  ]))
  
]

def fonteDinamica = Dados.dinamico.v2.novo(esquema)
util = importar('utilidades.gerais');

listaDados = []
listaItensFornecedor = []
listaNumeroItensFornecedor = []
listaVlrUnitarioItem = [];
listaEndereco = []
dadosAtasregistropreco = fonteAtasregistropreco.busca(criterio: criterioGeralAta, campos: "entidade.id, numeroAta, dataAssinatura, dataVencimento, dataNovoVencimento, objeto, observacao, dataAta,processoAdministrativo(formaJulgamento(formaEspecial), id, numeroProcesso, dataProcesso, formaContratacao(tipoContratacao,numeroSequencial,anoSequencial,processoAdministrativo(id,numeroProcesso,dataProcesso,objeto),modalidade(modalidadeLegal))), processoAdministrativo(numeroProcesso), parametroExercicio(exercicio), entidade(cnpj, endereco, numero, bairro, cep, nomeMunicipio, nomeEstado), fornecedor(id,pessoa(id,nome, cpfCnpj), responsavel(pessoa(id,nome, cpfCnpj))), processoAdministrativo(formaContratacao(fundamentacaoLegal(ano, lei, artigo, inciso)))")
dadosAtasregistropreco.each{
  
  numeroProcessoAdm = it.processoAdministrativo.id
  
  // Puxar número da solicitação de compra
  fonteProcAdmSolicitacaoCompra = Dados.compras.v1.procAdmSolicitacaoCompra;
  filtroProcAdmSolicitacaoCompra = "processoAdministrativo.id = $numeroProcessoAdm"
  dadosProcAdmSolicitacaoCompra = fonteProcAdmSolicitacaoCompra.busca(criterio: filtroProcAdmSolicitacaoCompra,campos: "solicitacaoCompra(codSolicitacao, parametroExercicio(exercicio))", primeiro: true)
  
  // Puxar a marca dos itens
  fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
filtroItens = "processoAdministrativo.id = $it.processoAdministrativo.id"
dadosItens = fonteItens.busca(criterio: filtroItens,campos: "marca", primeiro: true)
  
  imprimir "dadosItens -- $dadosItens"
  
  numeroSolicitacao = dadosProcAdmSolicitacaoCompra.solicitacaoCompra?.codSolicitacao?:""
  anoSolicitacao = dadosProcAdmSolicitacaoCompra.solicitacaoCompra?.parametroExercicio?.exercicio?:""
  
  formaEspecial = it.processoAdministrativo.formaJulgamento.formaEspecial;  
  ehPercentual = formaEspecial in  ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA","MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"];
  
  dadosAtasregistroprecoitem = fonteAtasregistroprecoitem.busca(ordenacao: "entidade.id,fornecedor.id, processoAdministrativoItemGerado.numero asc", campos: "processoAdministrativoItemGerado.loteItem.id.processoAdministrativoLote.numeroLote,id, ataRegistroPreco(id, valorTotalItens, quantidadeItens), valorTotal, valorUnitario, quantidade, descricaoMarca, processoAdministrativoItemGerado(numero,configuracao(materialEspecificacao(id,codigoEspecificacao,descricaoCompleta,unidadeMedida(nome)))), processoAdministrativoItem(material(codigoMaterial),valorTotal)", criterio:  "fornecedor.id = $it.fornecedor.id and entidade.id = $paramEntidade and numeroAta = $it.numeroAta and ataRegistroPreco.parametroExercicio.exercicio = ${it.parametroExercicio.exercicio}")
  dadosAtasregistroprecoitem.each{ itensAta ->
    
    if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
      valorTotalPerc = (((1 - itensAta.valorUnitario/100)) * itensAta.valorTotal);
    } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]) {   		
      valorTotalPerc = ((1 + (itensAta.valorUnitario/100)) * itensAta.valorTotal);   
    }
    
    listaNumeroItensFornecedor << itensAta.processoAdministrativoItemGerado.numero
    listaItensFornecedor << [ itemLote: p_formaJulgamento == "1" ? itensAta.processoAdministrativoItemGerado.numero : itensAta.processoAdministrativoItemGerado?.loteItem?.id?.processoAdministrativoLote?.numeroLote?:"",
                             itemCodigo : p_formaJulgamento == "1" ? "1" : itensAta.processoAdministrativoItemGerado.numero,
                             itemEspecificacao : itensAta.processoAdministrativoItemGerado.configuracao.materialEspecificacao.descricaoCompleta + " Marca: " + itensAta.descricaoMarca,
                             itemUnidade : itensAta.processoAdministrativoItemGerado.configuracao.materialEspecificacao.unidadeMedida.nome,
                             itemMarca : itensAta.descricaoMarca,
                             itemQuantidade : itensAta.quantidade,
                             itemValorUnitario : itensAta.valorUnitario,
                             itemValorTotal : itensAta.valorUnitario * itensAta.quantidade,
                             itemValorTotalFonte : ehPercentual ? valorTotalPerc : itensAta.valorTotal]
    listaVlrUnitarioItem << itensAta.valorUnitario;
  }
  imprimir listaItensFornecedor
  
  w_objeto = it.objeto
  w_objetoProc = it.processoAdministrativo.objeto
  w_observacao = it.observacao
  w_data   = Datas.dia(it.dataAta) + " do mês de "+ Datas.nomeMes(it.dataAta) +" do ano de "+Datas.ano(it.dataAta)
  s_data   = it.dataAta
  m_dataDaAta = Datas.nomeMes(it.dataAta)
  w_dataDaAta = Datas.dia(it.dataAssinatura) + " de "+ Datas.nomeMes(it.dataAssinatura) +" de "+Datas.ano(it.dataAssinatura)
  //endereço fornecedor
  //imprimir "id F Pessoa" + it.fornecedor.pessoa
  
  fonteEnderecos = Dados.compras.v1.pessoas.enderecos;
  criterioFornecedor = "pessoa.id = $it.fornecedor.pessoa.id"
  dadosEnderecos = fonteEnderecos.busca(criterio: criterioFornecedor,campos: "numero, apartamento, municipio(nome), bairro(nome),logradouro.nome")
  imprimir criterioFornecedor
  percorrer(dadosEnderecos){ end ->
    listaEndereco << [
      numero: end.numero?:"",
      municipio: end.municipio?.nome?:"",
      bairro: end.bairro?.nome?:"",
      logradouro: end.logradouro?.nome?:""
    ]
  }
  
  imprimir "LISTA " + listaEndereco
  
  numeroEndAss = ""
  municipioEndAss = ""
  bairroEndAss = ""
  logradouroEndAss = ""
  //Endereço do responsável da empresa
  fonteEnderecos = Dados.compras.v1.pessoas.enderecos;
  criterioEndereco = "pessoa.id = $p_assinante"
  dadosEnderecos = fonteEnderecos.busca(criterio: criterioEndereco,campos: "numero, apartamento, municipio(nome), bairro(nome),logradouro.nome")
  percorrer(dadosEnderecos){ end ->
    numeroEndAss = end.numero?:""
    municipioEndAss = end.municipio?.nome?:""
    bairroEndAss = end.bairro?.nome?:""
    logradouroEndAss = end.logradouro?.nome?:""
  }
  
  numeroEndOrgAss = ""
  municipioEndOrgAss = ""
  bairroEndOrgAss = ""
  logradouroEndOrgAss = ""
  //Endereço do responsável pelo organograma
  criterioEnderecoOrg = "pessoa.id = $p_assinanteOrg"
  dadosEnderecosOrg = fonteEnderecos.busca(criterio: criterioEnderecoOrg,campos: "numero, apartamento, municipio(nome), bairro(nome),logradouro.nome")
  percorrer(dadosEnderecosOrg){ endOrg ->
    numeroEndOrgAss = endOrg.numero?:""
    municipioEndOrgAss = endOrg.municipio?.nome?:""
    bairroEndOrgAss = endOrg.bairro?.nome?:""
    logradouroEndOrgAss = endOrg.logradouro?.nome?:""
  }
  
  switch(it.processoAdministrativo.formaContratacao.modalidade.modalidadeLegal) {            
    case "CONVITE": 
    w_nomeModalidade = 'Convite';
    break; 
    case "TOMADA_PRECO": 
    w_nomeModalidade = 'Tomada de Preço	';
    break; 
    case "CONCORRENCIA": 
    w_nomeModalidade = 'Concorrência';
    break; 
    case "CONCURSO": 
    w_nomeModalidade = 'Concurso';
    break; 
    case "LEILAO": 
    w_nomeModalidade = 'Leilão';
    break; 
    case "PREGAO_PRESENCIAL": 
    w_nomeModalidade = 'Pregão Presencial';
    break; 
    case "PREGAO_ELETRONICO": 
    w_nomeModalidade = 'Pregão Eletrônico';
    break; 
    case "DISPENSA_LICITACAO": 
    w_nomeModalidade = 'Dispensa de Licitação';
    break; 
    case "INEXIGIBILIDADE": 
    w_nomeModalidade = 'Inexigibilidade de Licitação';
    break; 
    case "REGIME_DIFERENCIADO": 
    w_nomeModalidade = 'Regime Diferenciado de Contratação	';
    break; 
    case "OUTRO": 
    w_nomeModalidade = 'Outras Modalidades	';
    break;   
  } 
  switch(it.processoAdministrativo.formaContratacao.tipoContratacao) {            
    case "LICITACAO": 
    w_nomeModalidadeContratacao = 'Licitação';
    break; 
    case "CONTRATACAO_DIRETA": 
    w_nomeModalidadeContratacao = 'Contratação direta';
    break; 
    case "ADESAO_REGISTRO_PRECO": 
    w_nomeModalidadeContratacao = 'Registro de Preço';
    break; 
    case "CHAMADA_PUBLICA_CREDENCIAMENTO": 
    w_nomeModalidadeContratacao = 'Chamada pública';
    break;
  } 
  w_numeroModalidade = it.processoAdministrativo.numeroProcesso.toString()+'/'+it.processoAdministrativo.dataProcesso.ano().toString()
  w_numModalidade = it.processoAdministrativo.numeroProcesso.toString()
  w_anoModalidade = it.processoAdministrativo.dataProcesso.ano().toString()
  w_numeroProcesso = it.processoAdministrativo.formaContratacao.numeroSequencial.toString()+'/'+it.processoAdministrativo.dataProcesso.ano().toString()
  
  prazoVencimento = 0
  dataNovoVencimento = it.dataNovoVencimento.formatar("dd/MM/yyyy")
  
  primeiroDiaAssinatura = Datas.data(it.dataAssinatura.ano,it.dataAssinatura.mes,it.dataAssinatura.dia)
  ultimoDiaVencimento = Datas.dataHora(it.dataVencimento.ano,it.dataVencimento.mes,it.dataVencimento.dia,23,59)
  ultimoDiaNovoVencimento = Datas.dataHora(it.dataNovoVencimento.ano,it.dataNovoVencimento.mes,it.dataNovoVencimento.dia,23,59)
  
  se(dataNovoVencimento == "01/01/1800"){
    prazoVencimento = Datas.diferencaMeses(primeiroDiaAssinatura, ultimoDiaVencimento)
  } senao {
    prazoVencimento = Datas.diferencaMeses(primeiroDiaAssinatura, ultimoDiaNovoVencimento)
  }
  
  def retornoFonte = [ 
    dataAberturaEnvelope : w_data,
    dataAberturaEnvelopeSemFormat : s_data,
    dataDaAta : w_dataDaAta, 
    m_dataDaAta : m_dataDaAta,
    prazoVencimento : prazoVencimento,
    //Assinante pela empresa
    nomeAssinante : assinanteNome,
    cpfAssinante : assinanteCpfCpj,
    cargoAssinante : assinanteCargo,
    RGassinante : assinanteRG,
    orgaoAssinante : assinanteOrgao,
    numeroEndAss : numeroEndAss,
    municipioEndAss : municipioEndAss,
    bairroEndAss : bairroEndAss,
    logradouroEndAss : logradouroEndAss,
    //Assinante pelo organograma
    nomeOrgAssinante : assinanteOrgNome,
    cpfOrgAssinante : assinanteOrgCpfCpj,
    cargoOrgAssinante : assinanteOrgCargo,
    RGOrgassinante : assinanteOrgRG,
    orgaoOrgAssinante : assinanteOrgOrgao,
    numeroEndOrgAss : numeroEndOrgAss,
    municipioEndOrgAss : municipioEndOrgAss,
    bairroEndOrgAss : bairroEndOrgAss,
    logradouroEndOrgAss : logradouroEndOrgAss,
    //Testemunha
    testemunha1Nome : testemunha1Nome,
    testemunha1Cpf : testemunha1Cpf,
    testemunha2Nome : testemunha2Nome,
    testemunha2Cpf : testemunha2Cpf,
    nomeModalidade : w_nomeModalidade,
    numeroModalidade : w_numeroModalidade,
    numeroProcesso : w_numeroProcesso,
    numModalidade : w_numModalidade,
    anoModalidade : w_anoModalidade,
    numeroSolicitacao : numeroSolicitacao,
    anoSolicitacao : anoSolicitacao,
    tipoContratacao : w_nomeModalidadeContratacao,
    objeto : w_objeto,
    objetoProc : w_objetoProc,
    observacao : w_observacao,
    entidade_cnpj : formataCPFCNPJ(it.entidade.cnpj),
    entidade_rua : it.entidade.endereco,
    entidade_numero : it.entidade.numero,
    entidade_bairro : it.entidade.bairro,
    entidade_cep : it.entidade.cep,
    entidade_cidade : it.entidade.nomeMunicipio,
    entidade_estado : it.entidade.nomeEstado,
    anoLei : it.processoAdministrativo.formaContratacao.fundamentacaoLegal.ano?:nulo,
    numeroLei : it.processoAdministrativo.formaContratacao.fundamentacaoLegal.lei?:nulo,
    artigoLei : it.processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo?:nulo,
    incisoLei : it.processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso?:"",
    listaEndereco: listaEndereco[0],
    listaFornecedores: [
      fornecedorNome: it.fornecedor.pessoa.nome,
      fornecedorCNPJCPF: formataCPFCNPJ(it.fornecedor.pessoa.cpfCnpj),          
      fornecedorNomeRepresentante: retornaParticipante(it.entidade.id,it.processoAdministrativo.numeroProcesso,it.processoAdministrativo.formaContratacao.processoAdministrativo.dataProcesso.ano(),it.fornecedor.pessoa.cpfCnpj).nome.join(",") ?: '',          
      fornecedorCPFRepresentante :  retornaParticipante(it.entidade.id, it.processoAdministrativo.numeroProcesso,it.processoAdministrativo.formaContratacao.processoAdministrativo.dataProcesso.ano(),it.fornecedor.pessoa.cpfCnpj).cpf.join(",") ?: '',
      fornecedorItensListados :  listaNumeroItensFornecedor.sort().join(",")  ?: '',
      fornecedorEspecificacoesItens : listaItensFornecedor.each{it}.collect{it}
    ],
    formaEspecial : it.processoAdministrativo.formaJulgamento.formaEspecial
  ]						
  listaDados << retornoFonte;
}
if (listaDados.size() <= 0){
  Notificacao.nova('Os filtros informados não retornaram nenhuma informação! Favor rever os filtros! ').para(usuario.id).enviar()
  suspender "Os filtros informados não retornaram nenhuma informação! Favor rever os filtros! " 
} else {
  formatoVlrUnitarioItem = util.geraFormatoDecimal(listaNumeros: listaVlrUnitarioItem, qtdDecimalPadrao: 2);
  
  listaDados.eachWithIndex{it,idx->
    listaDados[idx] += [
      formato_preco: formatoVlrUnitarioItem
    ];
    fonteDinamica.inserirLinha(listaDados[idx]);  
  }	
}
retornar(fonteDinamica)