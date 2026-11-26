esquema = [
    valorAnterior: Esquema.numero,
    novoValor: Esquema.numero,
    diferenca: Esquema.numero,
    valorAnteriorTotal: Esquema.numero,
    novoValorTotal: Esquema.numero,
    diferencaTotal: Esquema.numero,
    bem_entidade_id: Esquema.inteiro,
    bem_entidade_nome: Esquema.caracter,
    bem_entidade_sigla: Esquema.caracter,
    bem_entidade_cnpj: Esquema.caracter,
    bem_entidade_bairro: Esquema.caracter,
    bem_entidade_endereco: Esquema.caracter,
    bem_entidade_cep: Esquema.caracter,
    bem_entidade_numero: Esquema.caracter,
    bem_entidade_complemento: Esquema.caracter,
    bem_entidade_telefone: Esquema.caracter,
    bem_entidade_fax: Esquema.caracter,
    bem_entidade_email: Esquema.caracter,
    bem_entidade_site: Esquema.caracter,
    bem_entidade_codigoTce: Esquema.inteiro,
    bem_entidade_esfera: Esquema.caracter,
    bem_entidade_horarioAtendimento: Esquema.caracter,
    bem_entidade_rpps: Esquema.caracter,
    bem_entidade_nomeMunicipio: Esquema.caracter,
    bem_entidade_nomeEstado: Esquema.caracter,
    bem_grupoBem_descricao: Esquema.caracter,
    bem_grupoBem_id: Esquema.inteiro
];

fonte = Dados.dinamico.v2.novo(esquema);

p_entidades = parametros.entidades.selecionado.valor;
p_Data_inicial = parametros.Data_inicial.valor?:null;
p_Data_final = parametros.Data_final.valor?:null;
p_organograma = parametros.organograma.selecionados.valor?:null;
p_numero = parametros.numero.valor?:null;
p_numeroLote = parametros.numeroLote.selecionados.valor?:null;
p_numeroPlaca = parametros.numeroPlaca.selecionados.valor?:null;
p_grupoBem = parametros.grupoBem.selecionados.valor?:null;

p_entidades = p_entidades.toInteger();
dhInicial = Datas.dataHora(p_Data_inicial.ano, p_Data_inicial.mes, p_Data_inicial.dia, 0, 0)+0.segundos;
dhFinal = Datas.dataHora(p_Data_final.ano, p_Data_final.mes, p_Data_final.dia, 23, 59)+59.segundos;

fonteDepreciacaoBens = Dados.patrimonio.v1.depreciacaoBens;

mapaBem = [:];
mapaGrupo = [:];
valorAnteriorTotal = 0.00;
novoValorTotal = 0.00;
diferencaTotal = 0.00;

filtroDepreciacao = "depreciacao.entidade.id = $p_entidades and depreciacao.dhDepreciacao >= '${dhInicial.format("yyyy-MM-dd HH:mm:ss")}' and depreciacao.dhDepreciacao <= '${dhFinal.format("yyyy-MM-dd HH:mm:ss")}'";
//imprimir "filtroDepreciacao: "+filtroDepreciacao
if(p_organograma){
    p_organograma = p_organograma.join(',');
    filtroDepreciacao += " and bem.organograma.id in ($p_organograma)";
}

if(p_numero){
    filtroDepreciacao += " and bem.organograma.numero like '$p_numero%'";
}
if(p_numeroLote){
  	p_numeroLote = p_numeroLote.join(',');
    filtroDepreciacao += " and depreciacao.nroLote in ($p_numeroLote)";
}
if(p_numeroPlaca){
  	p_numeroPlaca = p_numeroPlaca.join(',');
    filtroDepreciacao += " and bem.numeroPlaca in ($p_numeroPlaca)";
}
if(p_grupoBem){
    p_grupoBem = p_grupoBem.join(',');
    filtroDepreciacao += " and bem.grupoBem.id in ($p_grupoBem)";
}

camposDepreciacao = 'id, vlDepreciado, vlAtualizado, ';
camposDepreciacao += 'depreciacao(dhDepreciacao),bem(bemValores(vlUltimaReavaliacao), id, descricao,grupoBem(id, descricao), entidade(id, nome, sigla, cnpj, bairro, endereco, cep, numero, complemento, telefone, fax, email, site, esfera, horarioAtendimento, rpps, nomeMunicipio, nomeEstado))';

buscaDepreciacaoBens = fonteDepreciacaoBens.busca(campos: camposDepreciacao, criterio: filtroDepreciacao, ordenacao: "depreciacao.dhDepreciacao asc");

for(def item in buscaDepreciacaoBens){

    idGrupo = item.bem.grupoBem.id;
    descrGrupo = item.bem.grupoBem.descricao;
    idBem = item.bem.id;
    descrBem = item.bem.descricao
    vlDepreciado = item.vlDepreciado;
    vlAtualizado = item.vlAtualizado;
    idEntidade = item.bem.entidade.id;
    nomeEntidade = item.bem.entidade.nome;
    siglaEntidade = item.bem.entidade.sigla?:'';
    cnpjEntidade = formataCpfCnpj(item.bem.entidade.cnpj);
    bairroEntidade = item.bem.entidade.bairro;
    enderecoEntidade = item.bem.entidade.endereco ?: '';
    cepEntidade = formataCep(item.bem.entidade.cep) ?: '';
    numeroEntidade = item.bem.entidade.numero?:'';
    complementoEntidade = item.bem.entidade.complemento?:'';
    telefoneEntidade = formatarTelefone(item.bem.entidade.telefone) ?: '';
    faxEntidade = item.bem.entidade.fax?:'';
    emailEntidade = item.bem.entidade.email?:'';
    siteEntidade = item.bem.entidade.site?:'';
  	esferaEntidade = item.bem.entidade.esfera?:'';
    horarioAtendimentoEntidade = item.bem.entidade.horarioAtendimento?:'';
    rppsEntidade = item.bem.entidade.rpps?:'';
    nomeMunicipioEntidade = item.bem.entidade.nomeMunicipio;
    nomeEstadoEntidade = item.bem.entidade.nomeEstado;
  
  	siteEntidade = siteEntidade != '' ? siteEntidade.substring(8, (siteEntidade.length()-7)) : '';

    bem = [
        idBem: idBem,
      	descrBem: descrBem,
        descrGrupo: descrGrupo,
        idGrupo: idGrupo
    ];

    if(mapaBem[bem]){
        mapaBem[bem] = [
            valorAnterior: mapaBem[bem].valorAnterior > (vlAtualizado + vlDepreciado) ? mapaBem[bem].valorAnterior : (vlAtualizado + vlDepreciado),
            novoValor: vlAtualizado,
            diferenca: mapaBem[bem].diferenca + vlDepreciado
        ]
    } else {
        mapaBem[bem] = [
            valorAnterior: vlAtualizado + vlDepreciado,
            novoValor: vlAtualizado,
            diferenca: vlDepreciado
        ]
    }   
}

mapaBem.each{ k,v ->
  grupo = [
    idGrupo: k.idGrupo,
    descrGrupo: k.descrGrupo
  ];
  
  if(mapaGrupo[grupo]){
    mapaGrupo[grupo] = [
      valorAnterior: mapaGrupo[grupo].valorAnterior + v.valorAnterior,
      novoValor: mapaGrupo[grupo].novoValor + v.novoValor,
      diferenca: mapaGrupo[grupo].diferenca + v.diferenca
    ]
  } else {
    mapaGrupo[grupo] = [
      valorAnterior: v.valorAnterior,
      novoValor: v.novoValor,
      diferenca: v.diferenca
    ]
  }

  valorAnteriorTotal += v.valorAnterior
  novoValorTotal += v.novoValor;
  diferencaTotal += v.diferenca;   
}

mapaGrupo.sort{a,b -> a.key.get("descrGrupo").toUpperCase() <=> b.key.get("descrGrupo").toUpperCase()}.each{ k,v ->
    fonte.inserirLinha([
        valorAnterior: v.valorAnterior,
        novoValor: v.novoValor,
        diferenca: v.diferenca,
        valorAnteriorTotal: valorAnteriorTotal,
        novoValorTotal: novoValorTotal,
        diferencaTotal: diferencaTotal,
        bem_entidade_id: idEntidade,
        bem_entidade_nome: nomeEntidade,
        bem_entidade_sigla: siglaEntidade,
        bem_entidade_cnpj: cnpjEntidade,
        bem_entidade_bairro: bairroEntidade,
        bem_entidade_endereco: enderecoEntidade,
        bem_entidade_cep: cepEntidade,
        bem_entidade_numero: numeroEntidade,
        bem_entidade_complemento: complementoEntidade,
        bem_entidade_telefone: telefoneEntidade,
        bem_entidade_fax: faxEntidade,
        bem_entidade_email: emailEntidade,
        bem_entidade_site: siteEntidade,
        bem_entidade_esfera: esferaEntidade,
        bem_entidade_horarioAtendimento: horarioAtendimentoEntidade,
        bem_entidade_rpps: rppsEntidade,
        bem_entidade_nomeMunicipio: nomeMunicipioEntidade,
        bem_entidade_nomeEstado: nomeEstadoEntidade,
        bem_grupoBem_descricao: k.descrGrupo,
        bem_grupoBem_id: k.idGrupo
    ]);
  	//imprimir "valorAnterior: $v.valorAnterior | novoValor: $v.novoValor, diferenca: $v.diferenca, valorAnteriorTotal: $valorAnteriorTotal, novoValorTotal: $novoValorTotal, diferencaTotal: $diferencaTotal, bem_entidade_id: $idEntidade, bem_entidade_nome: $nomeEntidade, bem_entidade_sigla: $siglaEntidade, bem_entidade_cnpj: $cnpjEntidade, bem_entidade_bairro: $bairroEntidade,bem_entidade_endereco: $enderecoEntidade,bem_entidade_cep: $cepEntidade,   bem_entidade_numero: $numeroEntidade,bem_entidade_complemento: $complementoEntidade,bem_entidade_telefone: $telefoneEntidade, bem_entidade_fax: $faxEntidade, bem_entidade_email: $emailEntidade,  bem_entidade_site: $siteEntidade, bem_entidade_esfera: $esferaEntidade, bem_entidade_horarioAtendimento: $horarioAtendimentoEntidade, bem_entidade_rpps: $rppsEntidade,bem_entidade_nomeMunicipio: $nomeMunicipioEntidade,bem_entidade_nomeEstado: $nomeEstadoEntidade,bem_grupoBem_descricao: $k.descrGrupo, bem_grupoBem_id: $k.idGrupo"
}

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

return fonte