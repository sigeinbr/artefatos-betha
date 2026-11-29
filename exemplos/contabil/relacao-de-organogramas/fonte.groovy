utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  numero: Esquema.caracter,
  descricao: Esquema.caracter,
  tipoAdministracao: Esquema.caracter,
  configuracaoOrganograma: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

p_ppa               = parametros.p_ppa.selecionado?.valor?:nulo;
p_tipoAdministracao = parametros.p_tipoAdministracao.selecionado?.valor?:nulo;
p_assinatura        = parametros.p_assinatura.selecionado?.valor?:nulo;
p_organograma = parametros.p_organograma?.selecionados?:nulo;
p_configuracao_organograma = parametros.p_configuracao_organograma.selecionado?.valor?:nulo;

//Pega os organogramas filho
getOrganograma = { pListIds ->
  organogramaAux = []
  Dados.contabilidade.v1.organogramas.busca(criterio: "organogramaPai.id in (${pListIds.join(', ')})", campos: "organogramaPai(numeroFormatado, id), id, numero, numeroFormatado, numeroFormatadoReduzido, nivel").each{ itemOrganogramaFilho ->
    p_organograma << itemOrganogramaFilho.id
    organogramaAux << itemOrganogramaFilho.id
  }
  return organogramaAux
}

if(p_organograma){
  organogramaAux = getOrganograma(p_organograma)
  while(organogramaAux){
    organogramaAux = getOrganograma(organogramaAux)
  }
}



fontePPA = Dados.contabilidade.v1.ppa;
camposPPA = "id,quadrienio.inicio,quadrienio.fim";
criterioPPA = "id = $p_ppa";
ano = "";
anoFim = "";
percorrer(fontePPA.busca(campos:camposPPA,criterio:criterioPPA)){ ano = item.quadrienio.inicio ; anoFim = item.quadrienio.fim ; parar();}

listaOrganograma = [];

fonteOrganogramas = Dados.contabilidade.v1.organogramas;

filtroOrganogramas = "configuracao.exercicios >= $ano and configuracao.exercicios <= $anoFim"

if(p_tipoAdministracao){
  filtroOrganogramas += " and tipoAdministracao.id = $p_tipoAdministracao" 
}

if (p_configuracao_organograma){
  filtroOrganogramas += " and configuracao.id = $p_configuracao_organograma"
}

if(p_organograma){
  filtroOrganogramas += " and id in (${p_organograma.join(', ')})";
}

imprimir filtroOrganogramas

dadosOrganogramas = fonteOrganogramas.busca(criterio: filtroOrganogramas,campos: "tipoAdministracao(tipo, descricao), configuracao(descricao), numero, numeroFormatado, descricao")

for(itemOrganogramas in dadosOrganogramas){ 
  
  listaOrganograma << [
    numero: itemOrganogramas.numeroFormatado,
    descricao: itemOrganogramas.descricao,
    tipoAdministracao: itemOrganogramas.tipoAdministracao.descricao,
    configuracaoOrganograma: itemOrganogramas.configuracao.descricao
  ]
}

imprimir listaOrganograma

/*ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(p_assinatura)

/* FIM DAS ASSINATURAS */
imprimir "listaAssinaturas: $listaAssinaturas"

for(it in listaOrganograma){
  fonte.inserirLinha([
    numero: it.numero,
    descricao: it.descricao,
    tipoAdministracao: it.tipoAdministracao,
    configuracaoOrganograma: it.configuracaoOrganograma,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]);
}

retornar fonte;