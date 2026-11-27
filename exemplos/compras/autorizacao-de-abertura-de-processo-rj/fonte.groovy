esquema = [
  id: Esquema.inteiro,
  numeroProcesso: Esquema.inteiro,
  dataProcesso: Esquema.data,
  objeto: Esquema.caracter,
  observacao: Esquema.caracter,
  localEntrega_descricao: Esquema.caracter,
  formaJulgamento_descricao: Esquema.caracter,
  prazoEntrega_descricao: Esquema.caracter,
  prazoEntrega_numDiasMeses: Esquema.inteiro,
  formaPagamento_descricao: Esquema.caracter,
  formaContratacao_modalidade_descricao: Esquema.caracter,
  vigencia: Esquema.caracter,
  valorEstimado: Esquema.numero,
  despesa_organograma: Esquema.caracter,
  despesa_descricao: Esquema.caracter,
  despesa_mascara: Esquema.caracter,
  despesa_entidade_nome: Esquema.caracter,
  entidade_nome: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_email: Esquema.caracter,
  valorTotalItens: Esquema.numero,
  anoLei : Esquema.inteiro,
  numeroLei : Esquema.inteiro,
  artigoLei : Esquema.inteiro,
  incisoLei : Esquema.caracter,
  assinantes: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    funcao: Esquema.caracter
  ])
  
];

fonte = Dados.dinamico.v2.novo(esquema);

p_entidade = parametros.p_entidade.selecionado.valor;
p_processoAno = parametros.p_processoAno.selecionado.valor;
p_dataAssinatura = parametros.p_dataAssinatura.valor;
pAssinantes = parametros.pAssinantes.selecionado ?: nulo;

p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor("");

fonteProcessoAdmin = Dados.compras.v1.processosAdministrativos;
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes;
fonteDespesas = Dados.compras.v1.processosAdministrativos.despesas;
listaProcesso = [];
assinantes = []
assinantes << [
  nome: "Assinatura do Responsável",
  cpfCnpj: "",
  funcao: ""
]
if(pAssinantes){
  assinantes.clear()
  fonteGruposAssinantes.busca(criterio:"grupoAssinatura.id = $pAssinantes", ordenacao:"ordem asc", campos: "ordem, grupoAssinatura(nome), responsavel(pessoa(nome), funcao)").each{ itemAssinantes ->
    assinantes << [
	  nome: itemAssinantes.responsavel.pessoa.nome.toUpperCase(),
      cpfCnpj: itemAssinantes.responsavel.pessoa.cpfCnpj,
      funcao: itemAssinantes.responsavel.funcao
    ]
  }
}

filtroProcessoAdmin = "entidade.id = $p_entidade and id = $p_processoAno";
ordenacaoProcessoAdmin = 'id';
camposProcessoAdmin = 'id, valorTotalItens, numeroProcesso, dataProcesso, objeto, observacao, localEntrega(descricao), formaJulgamento(descricao), prazoEntrega(descricao, numDiasMeses), ';
camposProcessoAdmin += 'formaPagamento(descricao), formaContratacao(modalidade(descricao)), ';
camposProcessoAdmin += 'vigencia, entidade(nome, cnpj, bairro, endereco, cep, numero, telefone, nomeMunicipio, nomeEstado, site, email),';
camposProcessoAdmin += 'formaContratacao(fundamentacaoLegal(ano, lei, artigo, inciso))';

itemProcessoAdmin = fonteProcessoAdmin.busca(campos: camposProcessoAdmin, criterio: filtroProcessoAdmin, ordenacao: ordenacaoProcessoAdmin, primeiro: true);

if(itemProcessoAdmin){
  listaProcesso = [
    id: itemProcessoAdmin.id,
    numeroProcesso: itemProcessoAdmin.numeroProcesso,
    dataProcesso: itemProcessoAdmin.dataProcesso,
    objeto: itemProcessoAdmin.objeto,
    observacao: itemProcessoAdmin.observacao,
    localEntrega_descricao: itemProcessoAdmin.localEntrega.descricao,
    formaJulgamento_descricao: itemProcessoAdmin.formaJulgamento.descricao,
    prazoEntrega_descricao: itemProcessoAdmin.prazoEntrega.descricao,
    prazoEntrega_numDiasMeses: itemProcessoAdmin.prazoEntrega.numDiasMeses,
    formaPagamento_descricao: itemProcessoAdmin.formaPagamento.descricao,
    formaContratacao_modalidade_descricao: itemProcessoAdmin.formaContratacao.modalidade.descricao,
    vigencia: itemProcessoAdmin.vigencia,
    entidade_nome: itemProcessoAdmin.entidade.nome?:'',
    entidade_cnpj: itemProcessoAdmin.entidade.cnpj?:'',
    entidade_bairro: itemProcessoAdmin.entidade.bairro?:'',
    entidade_endereco: itemProcessoAdmin.entidade.endereco?:'',
    entidade_cep: itemProcessoAdmin.entidade.cep?:'',
    entidade_numero: itemProcessoAdmin.entidade.numero?:'',
    entidade_telefone: itemProcessoAdmin.entidade.telefone?:'',
    entidade_nomeMunicipio: itemProcessoAdmin.entidade.nomeMunicipio?:'',
    entidade_nomeEstado: itemProcessoAdmin.entidade.nomeEstado?:'',
    entidade_site: itemProcessoAdmin.entidade.site?:'',
    entidade_email: itemProcessoAdmin.entidade.email?:'',
    anoLei: itemProcessoAdmin.formaContratacao.fundamentacaoLegal.ano?:nulo,
    numeroLei: itemProcessoAdmin.formaContratacao.fundamentacaoLegal.lei?:nulo,
    artigoLei: itemProcessoAdmin.formaContratacao.fundamentacaoLegal.artigo?:nulo,
    incisoLei: itemProcessoAdmin.formaContratacao.fundamentacaoLegal.inciso?:'',
    assinantes: assinantes,
    valorTotalItens: itemProcessoAdmin.valorTotalItens?:0
  ];
  
  filtroDespesas = "processoAdm.id = ${itemProcessoAdmin.id}";
  camposDespesas = 'valorEstimado, despesa(organograma, descricao, mascara, entidade(nome))';
  ordenacaoDespesas = 'entidade.nome, despesa.numeroDespesa';
  buscaDespesas = fonteDespesas.busca(campos: camposDespesas,criterio: filtroDespesas, ordenacao: ordenacaoDespesas);
  
  listaDespesa = [];
  for(def itemDespesa : buscaDespesas){
    
    listaDespesa = [
      valorEstimado: itemDespesa.valorEstimado,
      despesa_organograma: itemDespesa.despesa.organograma,
      despesa_descricao: itemDespesa.despesa.descricao,
      despesa_mascara: itemDespesa.despesa.mascara,
      despesa_entidade_nome: itemDespesa.despesa.entidade.nome            
    ];
    
    fonte.inserirLinha(listaProcesso + listaDespesa);
  }
  
  if(buscaDespesas.size() == 0){
    listaDespesa = [
      valorEstimado: null,
      despesa_organograma: null,
      despesa_descricao: null,
      despesa_mascara: null,
      despesa_entidade_nome: null
    ];
    fonte.inserirLinha(listaProcesso + listaDespesa);
  }
}

return fonte;