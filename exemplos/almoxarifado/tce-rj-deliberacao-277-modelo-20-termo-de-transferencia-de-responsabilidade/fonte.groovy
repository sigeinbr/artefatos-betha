/*
OBS:
- Data de inclusão?
*/
esquema = [
  respAntigoNome: Esquema.caracter,
  respAntigoMatricula: Esquema.caracter,
  respNovoNome: Esquema.caracter,
  respNovoMatricula: Esquema.caracter,
  respContNome: Esquema.caracter,
  respContMatricula: Esquema.caracter,
  respContCRC: Esquema.caracter,
  valorEstoque: Esquema.numero,
  diasTransf: Esquema.caracter,
  mesTransf: Esquema.caracter,
  dataTransf: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
p_almoxarifado = parametros.p_almoxarifado.selecionado.valor;
p_datafin = parametros.dataTransferencia?.valor?:nulo;
if(p_datafin) { 
  parametroDhFinal= Datas.dataHora(p_datafin.ano, p_datafin.mes, p_datafin.dia, 23, 59);
}
dataParametro = parametros.dataTransferencia.valor?:Datas.hoje();
entidade = parametros.entidade.selecionado.valor;
exercicio = dataParametro.ano;
responsavelSubstituido = parametros.responsavelSubstituido.selecionado.valor;
responsavelSubstituto = parametros.responsavelSubstituto.selecionado.valor;
responsavelContabilidade = parametros.responsavelContabilidade.selecionado.valor;

//Variáveis
dataInicial = Datas.data(exercicio, 1, 1);
dataTransferencia = dataParametro.formatar('yyyy-MM-dd 23:59:59');
respAntigoNome = "";
respAntigoMatricula = "";
respNovoNome = "";
respNovoMatricula = "";
respContNome = "";
respContMatricula = "";
respContCRC = "";

mapaEspec = [:]

ordem = 0;
totalGeral = 0;
mapaEspec = [:];
especifAnterior = 0;
almoxarifadoAnterior = 0;

//Busca dos responsáveis
fonteResponsaveis = Dados.almoxarifado.v1.pessoas.responsaveis;
dadosResponsaveis = fonteResponsaveis.busca(criterio: "id in ($responsavelSubstituido, $responsavelSubstituto, $responsavelContabilidade)",
                                            campos: "id, matricula, complementoFuncao, pessoa(nome)");
percorrer (dadosResponsaveis) { resp ->
  se(""+resp.id==""+responsavelSubstituido){
    imprimir "Substituido -> $resp";
    respAntigoNome = resp.pessoa.nome;
    respAntigoMatricula = resp.matricula;
  }
  
  se(""+resp.id==""+responsavelSubstituto){
    imprimir "Substituto -> $resp";
    respNovoNome = resp.pessoa.nome;
    respNovoMatricula = resp.matricula;
  }
  
  se(""+resp.id==""+responsavelContabilidade){
    imprimir "Contador -> $resp";
    respContNome = resp.pessoa.nome;
    respContMatricula = resp.matricula;
    respContCRC = resp.complementoFuncao;
  }
}

//Buscando materiais da posição do estoque

camposPosicao = 'materialEspecificacao(id)';
ordenacaoPosicao = 'materialEspecificacao.id';
criterioPosicao = "almoxarifado.id in ($p_almoxarifado)";

buscaPosicao = Dados.almoxarifado.v1.posicaoEstoque.busca(campos: camposPosicao, criterio: criterioPosicao, ordenacao: ordenacaoPosicao);

//Buscando saldo do material no almxoarifado
camposMovimento = 'saldoFinanceiro, saldoFisico, almoxarifado(id)';
ordenacaoMovimento = 'almoxarifado.id, dataHoraMovimento desc, dataHoraMovimento desc, dataCriacao desc, tipoMovimento desc, id desc';

for (itemPosicao in buscaPosicao) {
  idEspecificacao = itemPosicao.materialEspecificacao.id;
  
  if(especifAnterior == idEspecificacao){
    continue;
  }
  
  criteriosMovimento = criterioPosicao + " and materialEspecificacao.id = $idEspecificacao and dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";
  
  grupo = [
    idEspecificacao: idEspecificacao
  ];
  
  buscaMovimento = Dados.almoxarifado.v1.movimentoAlmoxarifado.busca(campos: camposMovimento, criterio: criteriosMovimento, ordenacao: ordenacaoMovimento);
  
  for (itemMovimento in buscaMovimento) {
    
    idAlmoxarifado = itemMovimento.almoxarifado.id;
    
    if((almoxarifadoAnterior == idAlmoxarifado) && (especifAnterior == idEspecificacao)){
      continue;
    }
    
    almoxarifadoAnterior = idAlmoxarifado;
    especifAnterior = idEspecificacao;
    
    sldFisico = itemMovimento.saldoFisico;
    sldFinanceiro = itemMovimento.saldoFinanceiro;
    
    if(mapaEspec[grupo]){
      mapaEspec[grupo] = [
        saldoFisico: mapaEspec[grupo].saldoFisico + sldFisico,
        saldoFinanceiro: mapaEspec[grupo].saldoFinanceiro + sldFinanceiro
      ];          
    } else {
      mapaEspec[grupo] = [
        saldoFisico: sldFisico,
        saldoFinanceiro: sldFinanceiro
      ];
    }
  }
}

mapaEspec.sort{a, b ->
  a.value.descMaterial <=> b.value.descMaterial ?:
  a.value.codMaterial <=> b.value.codMaterial
}.each { k, v ->
  
  ordem++;
  totalGeral += v.saldoFinanceiro;
  
  registro = [
    respAntigoNome: respAntigoNome,
    respAntigoMatricula: respAntigoMatricula,
    respNovoNome: respNovoNome,
    respNovoMatricula: respNovoMatricula,
    respContNome: respContNome,
    respContMatricula: respContMatricula,
    respContCRC: respContCRC,
    valorEstoque: totalGeral,
    diasTransf: dataParametro.dia,
    mesTransf: dataParametro.formatar("MMMM"),
    dataTransf: dataParametro.formatar("dd/MM/yyyy")
  ]
}

imprimir registro

fonte.inserirLinha(registro);

retornar fonte;