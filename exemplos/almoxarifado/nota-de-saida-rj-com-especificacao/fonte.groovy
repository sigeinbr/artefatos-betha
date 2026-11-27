retiraAcentos = { texto ->
  return texto.replaceAll(/[ÀÁÂÃÄÅàáâãäå]/,"A")
  .replaceAll(/[éêÉÊ]/,"E")				
  .replaceAll(/[íÍ]/,"I")
  .replaceAll(/[óôõÓÔÕ]/,"O")
  .replaceAll(/[úüÚÜ]/,"U")
  .replaceAll(/[çÇ]/,"C");
};
  
  esquema = [
    nroSaida: Esquema.inteiro,
    dataHoraSaida: Esquema.caracter,
    descrAlmoxarifado: Esquema.caracter,
    numeroOrganograma: Esquema.caracter,
    descrOrganograma: Esquema.caracter,
    localEntrega: Esquema.caracter,
    naturezaMovimentacao: Esquema.caracter,
    classificacaoNatureza: Esquema.caracter,
    observacao: Esquema.caracter,
    ordem: Esquema.inteiro,
    tipoMaterial: Esquema.caracter,
    codMaterial: Esquema.inteiro,
    descrMaterial: Esquema.caracter,
    codEspecif: Esquema.inteiro,
    descrEspecif: Esquema.caracter,
    unidadeMedida: Esquema.caracter,
    quantidade: Esquema.numero,
    valorUnitarioMovimento: Esquema.numero,
    valorTotalMovimento: Esquema.numero,
    numeroLote: Esquema.caracter,
    dataValidade: Esquema.caracter,
    nomeReceptor: Esquema.caracter,
    responsavel: Esquema.caracter,
    numeroOrigem: Esquema.inteiro,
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
    secretariaEndereco: Esquema.caracter,
    secretariaNumero: Esquema.caracter,
    secretariaBairro: Esquema.caracter,
    secretariaCEP: Esquema.caracter,
    secretariaEmail: Esquema.caracter,
    secretariaSite: Esquema.caracter,
    secretariaTelefone: Esquema.caracter
  ];

fonte = Dados.dinamico.v2.novo(esquema);

p_almoxarifado = parametros.almoxarifado.selecionado.valor;
p_saida = parametros.saida?.selecionados?.valor?:null;
p_organograma = parametros.organograma?.selecionado?.valor?:null;
p_dataIni = parametros.dataIni?.valor?:null;
p_dataFin = parametros.dataFin?.valor?:null;
p_idSaida = parametros.idSaida?.valor?:null;

filtroSaidaItem = [];

filtroSaidaItem << "saida.almoxarifado.id = $p_almoxarifado"; 

if(p_saida != null){
  p_saidaJoin = p_saida.join(', ');
  filtroSaidaItem << "saida.numeroSaida in ($p_saidaJoin)";
}

if(p_organograma != null){
  filtroSaidaItem << "saida.organograma.id = $p_organograma";
}

if(p_dataIni != null){
  dtHrInicial = Datas.dataHora(p_dataIni.ano, p_dataIni.mes, p_dataIni.dia, 0, 0)+0.segundos;
  filtroSaidaItem << "saida.dataSaida >= '${dtHrInicial.formatar('yyyy-MM-dd HH:mm:ss')}'";
}

if(p_dataFin != null){
  dtHrFinal = Datas.dataHora(p_dataFin.ano, p_dataFin.mes, p_dataFin.dia, 23, 59)+59.segundos;
  filtroSaidaItem << "saida.dataSaida <= '${dtHrFinal.formatar('yyyy-MM-dd HH:mm:ss')}'";
}

if(p_idSaida != 0 && p_idSaida != null){
  filtroSaidaItem << "saida.id = $p_idSaida";
}

fonteSaidaMaterialItem = Dados.almoxarifado.v1.saidaMaterialItem;
fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
fonteSaidaMaterialItemLote = Dados.almoxarifado.v1.saidaMaterialItemLote;

ordem = 1;
idSaidaAnt = 0;

camposSaidasItem = "saidaMaterial(id, numeroSaida, observacao, dataSaida, numeroOrigem, almoxarifado(id, descricao), organograma(numero, descricao), naturezaMovimentacao(descricao, classificacao), responsavelRetirada(pessoa(nome)), localEntrega(descricao), responsavel(pessoa(nome))), numeroItem, quantidadeItem, material(descricao, codigoMaterial, tipoMaterial, unidadeMedida(simbolo)), materialEspecificacao(descricao, codigoEspecificacao, material(codigoMaterial)), entidade(nome, cnpj, bairro, endereco, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio)"
ordemSaidasItem = 'saida.numeroSaida, material.descricao';
dadosSaidaMaterialItem = fonteSaidaMaterialItem.busca(criterio: filtroSaidaItem.join(' and '), campos: camposSaidasItem, ordem: ordemSaidasItem);

for(def item in dadosSaidaMaterialItem.sort{a, b ->
  descA = retiraAcentos(a.material.descricao).replaceAll(' ','').toUpperCase();
  descB = retiraAcentos(b.material.descricao).replaceAll(' ','').toUpperCase();
  
  a.saidaMaterial.numeroSaida <=> b.saidaMaterial.numeroSaida ?:
  descA <=> descB
}){
  if(item.saidaMaterial.id == idSaidaAnt){
    ordem++;
  } else {
    ordem = 1;
    idSaidaAnt = item.saidaMaterial.id;
  }
  
  fonteAlmoxarifados = Dados.almoxarifado.v1.almoxarifados;
  filtroAlmoxarifados = "id = $item.saidaMaterial.almoxarifado.id"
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
  
  imprimir item.numeroItem
  idSaida = item.saidaMaterial.id
  numeroSaida = item.saidaMaterial.numeroSaida
  dataHoraSaida = item.saidaMaterial.dataSaida.format('dd/MM/yyyy HH:mm:ss');  	
  dataSaida = item.saidaMaterial.dataSaida.format('yyyy-MM-dd HH:mm:ss');  
  dataSaidaMaior = (item.saidaMaterial.dataSaida + 5.dia).format('yyyy-MM-dd HH:mm:ss')
  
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
  
  switch(item.saidaMaterial.naturezaMovimentacao.classificacao) {
    case 'REQUISICAO':
    classificacaoNatureza = 'Req. Mat.';
    break;       
    case 'TRANSFERENCIA': 
    classificacaoNatureza = 'Transferência';
    break;
    case 'AJUSTE_INVENTARIO': 
    classificacaoNatureza = 'Inventário';
    break;
    case 'OUTROS': 
    classificacaoNatureza = 'Cadastro origem';
    break;
    default:
      classificacaoNatureza = ' ';
    break;
  }
  
  numeroLote = ""
  dataValidade = ""
  imprimir item.material.descricao
  dadosML = fonteSaidaMaterialItemLote.busca(criterio: "saidaItem.saida.almoxarifado.id = $p_almoxarifado and saidaItem.numeroItem = ${item.numeroItem}",campos: "saidaMaterialItem(numeroItem, saidaMaterial(id)), loteMaterial(numeroLote, dataValidade)").collect{it}.findAll{it.saidaMaterialItem.saidaMaterial.id == idSaida}
  
  percorrer (dadosML) { itemML ->
    numeroLote = itemML.loteMaterial.numeroLote
    imprimir "numeroLote" + numeroLote
    dataValidade = itemML.loteMaterial.dataValidade.formatar("dd/MM/yyyy")
    imprimir "dataValidade" + dataValidade 
  }
  imprimir "almoxarifado.id = $p_almoxarifado and dataHoraMovimento = '$dataSaida'"
  dadosMA = fonteMovimentoAlmoxarifado.busca(criterio: "almoxarifado.id = $p_almoxarifado and dataHoraMovimento = '$dataSaida' and dataHoraMovimento <= '$dataSaidaMaior'", campos: "id, saidaMaterial(id), saidaMaterialItem(numeroItem), valorUnitarioMovimento, valorTotalMovimento").collect{it}.find{it.saidaMaterialItem.numeroItem == item.numeroItem}
  
  registro = [
    nroSaida: item.saidaMaterial.numeroSaida,
    dataHoraSaida: dataHoraSaida,
    descrAlmoxarifado: item.saidaMaterial.almoxarifado.descricao,
    numeroOrganograma: item.saidaMaterial.organograma.numero,
    descrOrganograma: item.saidaMaterial.organograma.descricao,
    localEntrega: item.saidaMaterial?.localEntrega?.descricao?:"",
    naturezaMovimentacao: item.saidaMaterial.naturezaMovimentacao.descricao,
    observacao: item.saidaMaterial?.observacao?:"",
    classificacaoNatureza: classificacaoNatureza,
    ordem: ordem,
    tipoMaterial: item.material.tipoMaterial,
    codMaterial: item.material.codigoMaterial,
    descrMaterial: item.material.descricao,
    codEspecif: item.materialEspecificacao.codigoEspecificacao,
    descrEspecif: item.materialEspecificacao.descricao,
    unidadeMedida: item.material.unidadeMedida.simbolo,
    quantidade: item.quantidadeItem,
    valorUnitarioMovimento: dadosMA?.valorUnitarioMovimento?:0,
    valorTotalMovimento: dadosMA?.valorTotalMovimento?:0,
    numeroLote: numeroLote,
    dataValidade: dataValidade,
    nomeReceptor: item.saidaMaterial.responsavelRetirada?.pessoa?.nome?:"",
    responsavel: item.saidaMaterial?.responsavel?.pessoa?.nome?:"",
    numeroOrigem: item.saidaMaterial.numeroOrigem?:null,
    entidadeNome: item.entidade.nome?:null,
    entidadeCnpj: entidadeCnpjFormatado,
    entidadeBairro: item.entidade.bairro?:null,
    entidadeEndereco: item.entidade.endereco?:null,
    entidadeCep: entidadeCepFormatado,
    entidadeNumero: item.entidade.numero?:null,
    entidadeTelefone: entidadeTelefoneFormatado,
    entidadeEmail: item.entidade.email?:null,
    entidadeSite: entidadeSiteFormatado,
    entidadeNomeEstado: item.entidade.nomeEstado,
    entidadeNomeMunicipio: item.entidade.nomeMunicipio,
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