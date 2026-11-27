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
  	naturezaMovimentacao: Esquema.caracter,
  	classificacaoNatureza: Esquema.caracter,
    ordem: Esquema.inteiro,
    codMaterial: Esquema.inteiro,
    descrMaterial: Esquema.caracter,
    codEspecif: Esquema.inteiro,
    descrEspecif: Esquema.caracter,
    unidadeMedida: Esquema.caracter,
    quantidade: Esquema.numero,
    nomeReceptor: Esquema.caracter,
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

ordem = 1;
idSaidaAnt = 0;

camposSaidasItem = 'saidaMaterial(id, numeroSaida, dataSaida, numeroOrigem, almoxarifado(descricao), organograma(numero, descricao), naturezaMovimentacao(descricao, classificacao), responsavelRetirada(pessoa(nome))), ';
camposSaidasItem += 'quantidadeItem, material(descricao, codigoMaterial, unidadeMedida(simbolo)), materialEspecificacao(descricao, codigoEspecificacao), ';
camposSaidasItem += 'entidade(nome, cnpj, bairro, endereco, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio)';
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
    
  	dataHoraSaida = item.saidaMaterial.dataSaida.format('dd/MM/yyyy HH:mm:ss');  	
    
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

    fonte.inserirLinha([
        nroSaida: item.saidaMaterial.numeroSaida,
        dataHoraSaida: dataHoraSaida,
        descrAlmoxarifado: item.saidaMaterial.almoxarifado.descricao,
        numeroOrganograma: item.saidaMaterial.organograma.numero,
        descrOrganograma: item.saidaMaterial.organograma.descricao,
        naturezaMovimentacao: item.saidaMaterial.naturezaMovimentacao.descricao,
      	classificacaoNatureza: classificacaoNatureza,
        ordem: ordem,
        codMaterial: item.material.codigoMaterial,
        descrMaterial: item.material.descricao,
        codEspecif: item.materialEspecificacao.codigoEspecificacao,
        descrEspecif: item.materialEspecificacao.descricao,
        unidadeMedida: item.material.unidadeMedida.simbolo,
        quantidade: item.quantidadeItem,
        nomeReceptor: item.saidaMaterial.responsavelRetirada?.pessoa?.nome?:null,
      	numeroOrigem: item.saidaMaterial.numeroOrigem?:null,
        entidadeNome: item.entidade.nome?:null,
        entidadeCnpj: entidadeCnpj,
        entidadeBairro: item.entidade.bairro?:null,
        entidadeEndereco: item.entidade.endereco?:null,
        entidadeCep: entidadeCep,
        entidadeNumero: item.entidade.numero?:null,
      	entidadeTelefone: entidadeTelefone,
        entidadeEmail: item.entidade.email?:null,
        entidadeSite: entidadeSiteFormatado,
        entidadeNomeEstado: item.entidade.nomeEstado,
        entidadeNomeMunicipio: item.entidade.nomeMunicipio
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