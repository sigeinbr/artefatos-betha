
// importando um componente
def utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();


//DEFININDO A ESTRUTURA DA FONTE DINAMICA, ESSES CAMPOS IRÃO COMPOR AS FIELDS DO JRXML
esquema = [
  numero: Esquema.caracter,
  descricao: Esquema.caracter,
  tipoRecurso: Esquema.caracter,
  especificacao: Esquema.caracter,
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteRecursos = Dados.contabilidade.v1.recursos;


//parametros
p_confRecurso 	= parametros.p_confRecurso.selecionado.valor
p_tipoRecurso   = parametros.p_tipoRecurso?.selecionado?.valor?:"TODOS";
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
p_nivelRecurso    = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null
p_conteudoNivel   = parametros.p_conteudoNivel?.selecionados?.valor?:null;
recurso = parametros.recurso?.selecionados?.valor?:nulo;

idRecurso = [configuracao: "RECURSO", id: p_confRecurso]

marcaraRecurso = utilitarios.formatacaoMascara(idRecurso);


//filtro

if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(recurso != null && p_conteudoNivel != null){
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
}


criterioRecursos = "configuracao.id = $p_confRecurso"

if (recurso){
  criterioRecursos += " and id in (${recurso.join(',')})"
}

if(p_tipoRecurso == "ORDINARIO"){
  criterioRecursos += " and tipo = 'ORDINARIO'";
}else if(p_tipoRecurso == "VINCULADO"){
  criterioRecursos += " and tipo = 'VINCULADO'";
}

if(p_categoriaRecurso == 'PRINCIPAL'){
  criterioRecursos += " and superavitFinanceiro = false"
}else if(p_categoriaRecurso == 'SUPERAVIT'){
  criterioRecursos += " and superavitFinanceiro = true"
}



def filtroList = []
//def idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $exercicio", primeiro : true)?.configRecurso?.id?:null
idConfigRecurso = p_confRecurso
def niveisRecurso = []
if(p_conteudoNivel != null){
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }
  niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigRecurso"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudoNivel){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
  def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
  for(it in p_conteudoNivel){
    def aux = nvRecurso.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
  criterioRecursos += " and (${filtroList.collect{"${it}"}.join(' or ')})"
}

imprimir 'criterioRecursos: ' + criterioRecursos

dadosRecursos = fonteRecursos.busca(criterio: criterioRecursos, campos: "numero, descricao, tipo, superavitFinanceiro, recursoSuperavitFinanceiroAutomatico")

percorrer (dadosRecursos) { itemRecursos ->
  imprimir itemRecursos
  
  fonte.inserirLinha( 	
    numero: utilitarios.formatarCampo(marcaraRecurso, itemRecursos.numero),
    especificacao: itemRecursos.numero.toString().substring(1,4),
    descricao: (itemRecursos.recursoSuperavitFinanceiroAutomatico || itemRecursos.superavitFinanceiro ? "(SF) " : "") + itemRecursos.descricao,
    tipoRecurso: itemRecursos.$tipo.descricao,
  )

}

retornar fonte