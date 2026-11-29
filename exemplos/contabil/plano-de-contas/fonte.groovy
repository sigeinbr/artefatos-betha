utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao()

p_exercicio = parametros.p_exercicio?.valor?:null;
p_entidade = parametros.p_entidade?.selecionado?.valor?:null;
p_data_inicial = parametros.p_data_inicial?.valor?:null;
p_data_final = parametros.p_data_final?.valor?:null;
p_grupo = parametros.p_grupo?.selecionados?.valor?:null;
p_funcao = parametros.p_funcao?.selecionado?.valor?:null;
p_nivel = parametros.p_nivel?.selecionado?.valor?:null;
uf = Dados.contabilidade.v1.entidades.busca(campos : "uf" , criterio : "id = $contextoExecucao.idEntidade" , primeiro : true)?.uf?:"SC"
nivelUf = utilitarios.nivelContasUf()[uf].nivel
p_nivel = (p_nivel == '10') ? nivelUf : p_nivel

esquema = [
  mascaraFormatadaReduzida: Esquema.caracter,
  descricao: Esquema.caracter,
  tipo: Esquema.caracter,
  funcao:Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
];

dados = [];

fonte = Dados.dinamico.v2.novo(esquema);

getPlanoContas = { idEntidade,exercicio, params = [] ->
  configuracaoPlanoContasId = params?.configuracaoPlanoContasId ?: "";
  
  if(configuracaoPlanoContasId == ""){
    identificaParametro = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ idEntidade + " and exercicio.ano = " + exercicio, campos: "configuracao.id");        
    percorrer(identificaParametro){ item2 ->
      configuracaoPlanoContasId = item2.configuracao.id
    }
    params << [configuracaoPlanoContasId: configuracaoPlanoContasId]
  }
  retornar configuracaoPlanoContasId
}

idPlanoContas = getPlanoContas(p_entidade,p_exercicio)?:0

filtroContaContabil = "configuracao.id = $idPlanoContas"

if(p_data_inicial){
  filtroContaContabil += " and dataVigenciaInicial = ${p_data_inicial.format('yyyy-MM-dd')}"
}

if(p_data_final){
  filtroContaContabil += " and dataVigenciaFinal = ${p_data_final.format('yyyy-MM-dd')}"
}

p_mascaraGrupo = "";
if (p_grupo != null){
  p_grupo = p_grupo.unique().sort{a,b -> a <=> b};
    for(grupo in p_grupo) {
      if (p_mascaraGrupo != ""){
        p_mascaraGrupo = p_mascaraGrupo + " or "
      }
      p_mascaraGrupo = p_mascaraGrupo + " mascara like '$grupo%'"
    }
}

if(p_grupo != null){
  filtroContaContabil += " and ($p_mascaraGrupo)";
}

if(p_nivel != null){
  filtroContaContabil += " and nivel <= $p_nivel";
}

Dados.contabilidade.v1.contaContabil.busca(criterio: filtroContaContabil, campos: "mascaraFormatadaReduzida, descricao, tipo, funcao, mascara").each{ itemContaContabil ->

  dados << [
    mascaraFormatadaReduzida: itemContaContabil.mascaraFormatadaReduzida,
    descricao: itemContaContabil.descricao,
    tipo: itemContaContabil.tipo,
    funcao: itemContaContabil.funcao,
    siaficIdentificacao: siaficIdentificacao
  ]
  
}

dados = dados.sort{ i -> i.mascaraFormatadaReduzida }

dados.each{ i ->
  imprimir i
  fonte.inserirLinha(i)
}

return fonte;