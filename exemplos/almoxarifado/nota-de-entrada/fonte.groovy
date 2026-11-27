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
    quantidadeItem: Esquema.numero,
    codMaterial: Esquema.inteiro,
    descrMaterial: Esquema.caracter,
    codEspecificacao: Esquema.inteiro,
    descrEspecificacao: Esquema.caracter,
    unidadeMedida: Esquema.caracter,
    numeroItem: Esquema.inteiro,
    valorUnitario: Esquema.numero,
    valorTotal: Esquema.numero
  ];

fonte = Dados.dinamico.v2.novo(esquema);

p_almoxarifado = parametros.almoxarifado.selecionado.valor;
p_entrada = parametros.entrada.selecionados?.valor?:null;
p_organograma = parametros.organograma?.selecionado?.valor?:null;
p_dataIni = parametros.dataIni?.valor?:null;
p_dataFin = parametros.dataFin?.valor?:null;
p_idEntrada = parametros.idEntrada?.valor?:null;

fonteEntradaMaterialItem = Dados.almoxarifado.v1.entradaMaterialItem;
fonteEntradaMaterialItemLote = Dados.almoxarifado.v1.entradaMaterialItemLote;
filtroEntradaItem = [];

filtroEntradaItem << "entrada.almoxarifado.id  = $p_almoxarifado";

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

camposEntradaMaterialItem = 'entidade(nome, cnpj, bairro, endereco, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio), ';
camposEntradaMaterialItem += 'entradaMaterial(id, numeroEntrada, dataEntrada, naturezaMovimentacao(descricao), almoxarifado(descricao), organograma(numero, descricao)), ';
camposEntradaMaterialItem += 'numeroItem, quantidadeItem, valorUnitario, valorTotal, id, material(codigoMaterial, descricao, unidadeMedida(simbolo)), materialEspecificacao(codigoEspecificacao, descricao)';
dadosEntradaMaterialItem = fonteEntradaMaterialItem.busca(criterio: filtroEntradaItem.join(' and '), campos: camposEntradaMaterialItem);

for(def item in dadosEntradaMaterialItem.sort { a, b ->
    a.entradaMaterial.numeroEntrada <=> b.entradaMaterial.numeroEntrada ?:
    a.numeroItem <=> b.numeroItem
}){
  
    entidadeCnpj = formataCpfCnpj(item.entidade.cnpj) ?: ''
    entidadeCep = formataCep(item.entidade.cep) ?: ''
    entidadeTelefone = formatarTelefone(item.entidade.telefone) ?: ''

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
	
    fonte.inserirLinha([
      entidadeNome: item.entidade.nome,
      entidadeCnpj: entidadeCnpj,
      entidadeBairro: item.entidade.bairro,
      entidadeEndereco: item.entidade.endereco,
      entidadeCep: entidadeCep,
      entidadeNumero: item.entidade.numero,
      entidadeTelefone: entidadeTelefone,
      entidadeEmail: item.entidade.email,
      entidadeSite: entidadeSiteFormatado,
      entidadeNomeEstado: item.entidade.nomeEstado,
      entidadeNomeMunicipio: item.entidade.nomeMunicipio,
      numeroEntrada: item.entradaMaterial.numeroEntrada,
      dataEntrada: dataHoraEntrada,
      descrAlmoxarifado: item.entradaMaterial.almoxarifado.descricao,
      descrOrganograma: item.entradaMaterial.organograma.descricao,
      numeroOrganograma: numeroOrganogramaFormatado,
      natureza: item.entradaMaterial.naturezaMovimentacao.descricao,
      quantidadeItem: item.quantidadeItem,
      codMaterial: item.material.codigoMaterial,
      descrMaterial: item.material.descricao,
      codEspecificacao: item.materialEspecificacao.codigoEspecificacao,
      descrEspecificacao: item.materialEspecificacao.descricao,
      unidadeMedida: item.material.unidadeMedida.simbolo,
      numeroItem: item.numeroItem,
      valorUnitario: item.valorUnitario,
      valorTotal: item.valorTotal,
      numeroLote: null,
      validadeLote: null
    ]);
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj) {
    if (pCpfCnpj.length() == 11) {
      return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def formataCep(pCep) {
  if (pCep) {
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone) {
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    } else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}

return fonte;