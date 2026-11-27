esquema = [
  entidadeNome: Esquema.caracter,
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeEmail: Esquema.caracter,
  entidadeSite: Esquema.caracter,
  entidadeNomeEstado: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  numeroEntrada: Esquema.inteiro,
  dataEntrada: Esquema.caracter,
  descrAlmoxarifado: Esquema.caracter,
  descrOrganograma: Esquema.caracter,
  numeroOrganograma: Esquema.caracter,
  natureza: Esquema.caracter,
  observacao: Esquema.caracter,
  objeto: Esquema.caracter,
  quantidadeItem: Esquema.numero,
  codMaterial: Esquema.inteiro,
  descrMaterial: Esquema.caracter,
  codEspecificacao: Esquema.inteiro,
  descrEspecificacao: Esquema.caracter,
  tipoMaterial: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  numeroItem: Esquema.inteiro,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  numeroLote: Esquema.caracter,
  validadeLote: Esquema.caracter,
  numeroAnoProcesso: Esquema.caracter,
  numeroAnoSolicitacao: Esquema.caracter,
  numeroComprovante: Esquema.caracter,
  responsRecebimento: Esquema.caracter,
  fornecNome: Esquema.caracter,
  fornecCpfCnpj: Esquema.caracter,
  numeroEmpenho: Esquema.caracter,
  secretariaEndereco: Esquema.caracter,
  secretariaNumero: Esquema.caracter,
  secretariaBairro: Esquema.caracter,
  secretariaCEP: Esquema.caracter,
  secretariaEmail: Esquema.caracter,
  secretariaSite: Esquema.caracter,
  secretariaTelefone: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

p_almoxarifado = parametros.almoxarifado?.selecionado?.valor?:null;
p_entrada = parametros.entrada.selecionados?.valor?:null;
p_organograma = parametros.organograma?.selecionado?.valor?:null;
p_dataIni = parametros.dataIni?.valor?:null;
p_dataFin = parametros.dataFin?.valor?:null;
p_idEntrada = parametros.idEntrada?.valor?:null;

fonteEntradaMaterialItem = Dados.almoxarifado.v1.entradaMaterialItem;
fonteEntradaMaterialItemLote = Dados.almoxarifado.v1.entradaMaterialItemLote;
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
fonteEmpenhos = Dados.contratos.v1.empenhos;
filtroEntradaItem = [];

secretariaEndereco = ""
secretariaNumero = ""
secretariaBairro = ""
secretariaCEP = ""
secretariaEmail = ""

se(p_idEntrada){
  filtroEntradaItem << "entrada.id = $p_idEntrada"
}senao{
  filtroEntradaItem << "entrada.almoxarifado.id = $p_almoxarifado";
  
  if(p_entrada != null){
    p_entradaJoin = p_entrada.join(', ');
    filtroEntradaItem << "entrada.numeroEntrada in ($p_entradaJoin)";
  }
  
  if(p_organograma != null){
    filtroEntradaItem << "entrada.organograma.id = $p_organograma";
  }
  
  if(p_dataIni != null){
    dtHrInicial = Datas.dataHora(p_dataIni.ano, p_dataIni.mes, p_dataIni.dia, 0, 0)+0.segundos;
    filtroEntradaItem << "entrada.dataEntrada >= '${dtHrInicial.formatar('yyyy-MM-dd HH:mm:ss')}'";
  }
  
  if(p_dataFin != null){
    dtHrFinal = Datas.dataHora(p_dataFin.ano, p_dataFin.mes, p_dataFin.dia, 23, 59)+59.segundos;
    filtroEntradaItem << "entrada.dataEntrada <= '${dtHrFinal.formatar('yyyy-MM-dd HH:mm:ss')}'";
  }
  
  if(p_idEntrada != 0 && p_idEntrada != null){
    filtroEntradaItem << "entrada.id = $p_idEntrada";
  }
}

camposEntradaMaterialItem = "entidade(id, nome, cnpj, bairro, endereco, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio), entradaMaterial(id, numeroEntrada, numeroAnoProcesso, numeroAnoSolicitacao, numeroComprovante, observacao, objeto, dataEntrada, fornecedor(pessoa(nome, cpfCnpj)), responsavel(pessoa(nome)), naturezaMovimentacao(descricao), almoxarifado(id, descricao), organograma(numero, descricao)), numeroItem, quantidadeItem, valorUnitario, valorTotal, id, material(codigoMaterial, descricao, tipoMaterial, unidadeMedida(simbolo)), materialEspecificacao(descricaoCompleta, codigoEspecificacao)"
dadosEntradaMaterialItem = fonteEntradaMaterialItem.busca(criterio: filtroEntradaItem.join(' and '), campos: camposEntradaMaterialItem);

for(def item in dadosEntradaMaterialItem.sort { a, b ->
  a.entradaMaterial.numeroEntrada <=> b.entradaMaterial.numeroEntrada ?:
  a.numeroItem <=> b.numeroItem
}){
  
  imprimir "entrou no primeiro percorrer"
  
  fonteAlmoxarifados = Dados.almoxarifado.v1.almoxarifados;
  filtroAlmoxarifados = "id = $item.entradaMaterial.almoxarifado.id"
  dadosAlmoxarifados = fonteAlmoxarifados.busca(
    criterio: filtroAlmoxarifados,
    campos: "camposAdicionais(padrao(numero, endereco, bairro, cep, complemento, email))", 
    primeiro: true
  )
  
  secretariaEndereco = dadosAlmoxarifados.camposAdicionais.padrao.endereco
  secretariaNumero = dadosAlmoxarifados.camposAdicionais.padrao.numero
  secretariaBairro = dadosAlmoxarifados.camposAdicionais.padrao.bairro
  secretariaCEP = dadosAlmoxarifados.camposAdicionais.padrao.cep
  secretariaEmail = dadosAlmoxarifados.camposAdicionais.padrao.email
  secretariaSite = dadosAlmoxarifados.camposAdicionais.padrao.site
  secretariaTelefone = dadosAlmoxarifados.camposAdicionais.padrao.telefone
  
  if (secretariaEndereco.isEmpty()) { secretariaEndereco = "" } else { secretariaEndereco = secretariaEndereco}
  if (secretariaNumero.isEmpty()) { secretariaNumero = "" } else { secretariaNumero = secretariaNumero}
  if (secretariaBairro.isEmpty()) { secretariaBairro = "" } else { secretariaBairro = secretariaBairro}
  if (secretariaCEP.isEmpty()) { secretariaCEP = "" } else { secretariaCEP = secretariaCEP}
  if (secretariaEmail.isEmpty()) { secretariaEmail = "" } else { secretariaEmail = secretariaEmail}
  if (secretariaSite.isEmpty()) { secretariaSite = "" } else { secretariaSite = secretariaSite}
  if (secretariaTelefone.isEmpty()) { secretariaTelefone = "" } else { secretariaTelefone = secretariaTelefone}
  
  /*imprimir secretariaEndereco
imprimir secretariaNumero
imprimir secretariaBairro
imprimir secretariaCEP
imprimir secretariaEmail*/
  
  entidadeCnpj = item.entidade.cnpj?:'';
  patternCnpj = /([0-9]{2})([0-9]{3})([0-9]{3})([0-9]{4})([0-9]{2})/
  replaceCnpj = /$1\.$2\.$3\/$4\-$5/
  entidadeCnpjFormatado = entidadeCnpj.replaceAll(patternCnpj, replaceCnpj);
  
  entidadeCep = item.entidade.cep?:'';
  patternCep = /([0-9]{5})([0-9]{3})/
  replaceCep = /$1\-$2/
  entidadeCepFormatado = entidadeCep.replaceAll(patternCep, replaceCep);
  
  entidadeTelefone = item.entidade.telefone?:'';
  patternTelefone = /([0-9]{2})([0-9]{4})([0-9]{4})/
  replaceTelefone = /\($1\)\ $2\-$3/
  entidadeTelefoneFormatado = entidadeTelefone.replaceAll(patternTelefone, replaceTelefone);
  
  entidadeSite = item.entidade.site?:'';
  entidadeSiteFormatado = entidadeSite;
  if(entidadeSite.size() >=7 ){
    if(entidadeSite.substring(0,7) == 'http://'){
      entidadeSiteFormatado = entidadeSite.substring(7,entidadeSite.size())
    }
  }
  
  numeroOrganograma = item.entradaMaterial.organograma.numero;
  patternOrganograma = /([0-9]{2})([0-9]{3})([0-9]{5})/
  replaceOrganograma = /$1\.$2\.$3/
  numeroOrganogramaFormatado = numeroOrganograma.replaceAll(patternOrganograma, replaceOrganograma);
  
  dataEntrada = item.entradaMaterial.dataEntrada;
  if(dataEntrada.ano != 1800) {
    dataHoraEntrada = dataEntrada.format('dd/MM/yyyy HH:mm:ss');
  } else {
    dataHoraEntrada = null; 
  }    
  
  // Formatar o campo CPF ou CNPJ
  campoFormatado = ""
  cpfCnpj = item.entradaMaterial?.fornecedor?.pessoa?.cpfCnpj?:""
  
  se(cpfCnpj != "") {
    tamanho = cpfCnpj.tamanho
    //imprimir tamanho
    
    se(tamanho == 14){ //CNPJ
      campoFormatado = cpfCnpj.subTexto(0,2) + ".";
      campoFormatado += cpfCnpj.subTexto(2,3) + ".";
      campoFormatado += cpfCnpj.subTexto(5,3) + "/";
      campoFormatado += cpfCnpj.subTexto(8,4) + "-";
      campoFormatado += cpfCnpj.subTexto(12,2);
    }
    se(tamanho == 11){ // CPF
      campoFormatado = cpfCnpj.subTexto(0,3) + ".";
      campoFormatado += cpfCnpj.subTexto(3,3) + ".";
      campoFormatado += cpfCnpj.subTexto(6,3) + "-";
      campoFormatado += cpfCnpj.subTexto(9,2);
    }
  }
  //imprimir "campo formatado - $campoFormatado"
  
  numeroLote = ""
  dataValidade = ""
  
  se(p_idEntrada){
    imprimir "tem id"
    dadosML = fonteEntradaMaterialItemLote.busca(campos: "loteMaterial(numeroLote, dataValidade), entradaMaterialItem(entradaMaterial(id))").collect{it}.findAll{it.entradaMaterialItem.entradaMaterial.id == item.id}
    imprimir "teste"
  }senao{
    imprimir "nao tem id"
    dadosML = fonteEntradaMaterialItemLote.busca(criterio: "entradaItem.entrada.almoxarifado.id = $p_almoxarifado",campos: "loteMaterial(numeroLote, dataValidade), entradaMaterialItem(entradaMaterial(id))").collect{it}.findAll{it.entradaMaterialItem.entradaMaterial.id == item.id}
  }
  
  percorrer (dadosML) { itemML ->
    imprimir "entro no itemML"
    numeroLote = itemML.loteMaterial.numeroLote
    dataValidade = itemML.loteMaterial.dataValidade.formatar("dd/MM/yyyy")
  }
  imprimir "teste2"
  //Buscar o número do empenho pela fonte de contratos
  numeroFormatado = ""
  numeroEmpenho = ""
  idProcesso = ""
  numeroProcesso = item.entradaMaterial?.numeroAnoProcesso?:""
  
  se(numeroProcesso != ""){
    se(numeroProcesso.expressao(~/\//).encontrouPadrao()){
      numeroFormatado = numeroProcesso.split("/")
      numeroFormatado = numeroFormatado[0]
    }
    
    //Buscar o ID do processo administrativo//
    se(numeroFormatado != ""){
      filtroProcessosAdministrativos = "entidade.id = $item.entidade.id and numeroProcessoFiltro = '$numeroFormatado'"
      dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(campos: "id, numeroProcesso, numeroProcessoFiltro", criterio: filtroProcessosAdministrativos)
      
      percorrer (dadosProcessosAdministrativos) { p ->
        idProcesso = p.id
      }
    }
    imprimir "teste3"
    //Buscando o número do empenho pela fonte de empenho do contratos//
    numeroSolicitacao = "$item.entradaMaterial.numeroAnoSolicitacao"
    numeroSolicitacao = numeroSolicitacao.split('/')
    
    // Número sempre é a primeira parte
    numeroSolicitacaoFormat = Numeros.numero(numeroSolicitacao ? numeroSolicitacao[0] : null)
    imprimir numeroSolicitacaoFormat
    
    // Ano só se existir a segunda parte
    anoSolicitacaoFormat = numeroSolicitacao.size() > 1 ? Numeros.numero(numeroSolicitacao[1]) : null
    imprimir anoSolicitacaoFormat
    
    se(idProcesso != "" && numeroSolicitacao.size() > 1){
      filtroEmpenhos = "processoAdministrativo.idProcessoAdministrativo = $idProcesso"
      dadosEmpenhos = fonteEmpenhos.busca(criterio: filtroEmpenhos,campos: "numeroEmpenho, integracaoContabilDados.interacaoContratoContabil.numeroEmpenho, integracaoContabilDados.id, integracaoContabilDados.interacaoContabilidade.solicitacaoFornecimento.numero, integracaoContabilDados.interacaoContabilidade.solicitacaoFornecimento.ano, integracaoContabilDados.interacaoContabilidade.dataReferencia").collect{it}.findAll{it.integracaoContabilDados.interacaoContabilidade.solicitacaoFornecimento.numero == numeroSolicitacaoFormat && it.integracaoContabilDados.interacaoContabilidade.solicitacaoFornecimento.ano == anoSolicitacaoFormat}
      
      percorrer (dadosEmpenhos) { itemEmpenhos ->
        numeroEmpenho = itemEmpenhos.integracaoContabilDados.interacaoContratoContabil.numeroEmpenho + "/" + itemEmpenhos.integracaoContabilDados.interacaoContabilidade.dataReferencia.formatar('yyyy')
        imprimir numeroEmpenho
      }
    }
  }
  
  registro = [
    entidadeNome: item.entidade.nome,
    entidadeCnpj: entidadeCnpjFormatado,
    entidadeBairro: item.entidade.bairro,
    entidadeEndereco: item.entidade.endereco,
    entidadeCep: entidadeCepFormatado,
    entidadeNumero: item.entidade.numero,
    entidadeTelefone: entidadeTelefoneFormatado,
    entidadeEmail: item.entidade.email,
    entidadeSite: entidadeSiteFormatado,
    entidadeNomeEstado: item.entidade.nomeEstado,
    entidadeNomeMunicipio: item.entidade.nomeMunicipio,
    numeroEntrada: item.entradaMaterial.numeroEntrada,
    dataEntrada: dataHoraEntrada,
    observacao: item.entradaMaterial.observacao,
    objeto: item.entradaMaterial.objeto,
    descrAlmoxarifado: item.entradaMaterial.almoxarifado.descricao,
    descrOrganograma: item.entradaMaterial.organograma.descricao,
    numeroOrganograma: numeroOrganogramaFormatado,
    natureza: item.entradaMaterial.naturezaMovimentacao.descricao,
    quantidadeItem: item.quantidadeItem,
    codMaterial: item.material.codigoMaterial,
    descrMaterial: item.material.descricao,
    codEspecificacao: item.materialEspecificacao.codigoEspecificacao,
    descrEspecificacao: item.materialEspecificacao.descricaoCompleta,
    tipoMaterial: item.material.tipoMaterial,
    unidadeMedida: item.material.unidadeMedida.simbolo,
    numeroItem: item.numeroItem,
    valorUnitario: item.valorUnitario,
    valorTotal: item.valorTotal,
    numeroLote: numeroLote,
    validadeLote: dataValidade,
    numeroAnoProcesso: item.entradaMaterial.numeroAnoProcesso,
    numeroAnoSolicitacao: item.entradaMaterial.numeroAnoSolicitacao,
    numeroComprovante: item.entradaMaterial.numeroComprovante,
    responsRecebimento: item.entradaMaterial?.responsavel?.pessoa?.nome?:"",
    fornecNome: item.entradaMaterial?.fornecedor?.pessoa?.nome?:"",
    fornecCpfCnpj: campoFormatado,
    numeroEmpenho: numeroEmpenho,
    secretariaEndereco: secretariaEndereco,
    secretariaNumero: secretariaNumero,
    secretariaBairro: secretariaBairro,
    secretariaCEP: secretariaCEP,
    secretariaEmail: secretariaEmail,
    secretariaSite: secretariaSite,
    secretariaTelefone: secretariaTelefone
  ]
  imprimir registro
  
  fonte.inserirLinha(registro);
}

return fonte;