utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao()

//ESQUEMA
esquema = [
  tipoReceita: Esquema.caracter,
  codigo: Esquema.inteiro,
  exercicio: Esquema.inteiro,
  receita_organograma_numero: Esquema.caracter,
  receita_organograma_descricao: Esquema.caracter,
  receita_numero: Esquema.inteiro,
  receita_meta: Esquema.numero,
  receita_entidade_codigo: Esquema.inteiro,
  receita_entidade_nome: Esquema.caracter,
  receita_entidade_uf: Esquema.caracter,
  receita_natureza_numero: Esquema.caracter,
  receita_natureza_descricao: Esquema.caracter,
  detalhe_recurso_numero: Esquema.caracter,
  detalhe_recurso_descricao: Esquema.caracter,
  detalhe_valor: Esquema.numero,
  valor_deducao: Esquema.numero,
  
  tipo: Esquema.caracter,
  id_entidade_resumo: Esquema.inteiro,
  nome_entidade_resumo: Esquema.caracter,
  recurso_resumo: Esquema.caracter,
  descricao_resumo: Esquema.caracter,
  valor_receita_resumo: Esquema.numero,
  valor_deducao_resumo: Esquema.numero,
  
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter,
  ]),
]

//FONTES
fonte = Dados.dinamico.v2.novo(esquema);
fonteRecursosReceitas = Dados.contabilidade.v1.loa.recursosReceitas;
fonteRecursosDeducoesReceitas = Dados.contabilidade.v1.loa.recursosDeducoesReceitas;
fonteReceitasNaoPrevistas = Dados.contabilidade.v1.receitasNaoPrevistas;

//PARAMETROS
pConsolidado = parametros.pConsolidado.selecionado
pEntidade = parametros.pEntidade.selecionados
pExercicio = parametros.pExercicio.valor
pOrganograma = parametros.pOrganograma?.selecionados?:null
pNivelOrganograma = (parametros.pNivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.pNivelOrganograma.valor) : null
pConteudoOrganograma = parametros?.pConteudoOrganograma?.selecionados?.valor?:[]
pRecurso = parametros.pRecurso.selecionados
pAssinantes = parametros.pAssinantes?.valor?:null


// SUSPENDER
if(pConteudoOrganograma.size() > 0 && pNivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(pOrganograma != null && pConteudoOrganograma.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

mapRecurso = [:]
mapReceitas = [:]
def filtroListOrg = [];

def idConfigOrganograma = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configOrganograma(id)",criterio : "exercicio.ano = $pExercicio", primeiro : true)?.configOrganograma?.id?:null
def niveisOrganogramas = []
if(pConteudoOrganograma.size() > 0){
  if(idConfigOrganograma == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma valida!")
  }
  niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigOrganograma"
  ).collect{it}.sort{it.nivel}
  for(it in pConteudoOrganograma){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisOrganogramas.findAll{it.nivel < pNivelOrganograma}.size() > 0) ? niveisOrganogramas.findAll{it.nivel < pNivelOrganograma}.digitos.sum() : 0
  def nvOrganograma = niveisOrganogramas.find{it.nivel == pNivelOrganograma}
  for(it in pConteudoOrganograma){
    def aux = nvOrganograma.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do organograma informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvOrganograma.nivel}-${nvOrganograma.descricao}' aceita no máximo ${nvOrganograma.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroListOrg.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

criterioReceita = "receita.loa.exercicio.ano = $pExercicio"
ordenacaoReceita = "receita.entidade.id asc, receita.numero asc, detalhe.recurso.numero asc"

criterioDeducao = "deducao.receita.loa.exercicio.ano = $pExercicio"
ordenacaoDeducao = "deducao.receita.entidade.id asc, deducao.receita.numero asc, detalhe.recurso.numero asc"

criterioNaoPrevista = "loa.exercicio.ano = $pExercicio"
ordenacaoNaoPrevista = "entidade.id asc, numero asc"

if(pOrganograma || pNivelOrganograma || pConteudoOrganograma.size() > 0){
  ordenacaoReceita = "receita.entidade.id asc, receita.organograma.numero asc, receita.numero asc, detalhe.recurso.numero asc"
  ordenacaoDeducao = "deducao.receita.entidade.id asc, deducao.receita.organograma.numero asc, deducao.receita.numero asc, detalhe.recurso.numero asc"
  ordenacaoNaoPrevista = "entidade.id asc, organograma.numero asc, numero asc"
}

if(pConteudoOrganograma.size() > 0) {
  criterioReceita += " and (${filtroListOrg.collect{"receita.organograma.${it}"}.join(' or ')})"
  criterioDeducao += " and (${filtroListOrg.collect{"deducao.receita.organograma.${it}"}.join(' or ')})"
  criterioNaoPrevista += " and (${filtroListOrg.collect{"organograma.${it}"}.join(' or ')})"
}

if(pEntidade){
  criterioReceita += " and receita.entidade.id in (${pEntidade.join(', ')})"
  criterioDeducao += " and deducao.receita.entidade.id in (${pEntidade.join(', ')})"
  criterioNaoPrevista += " and entidade.id in (${pEntidade.join(', ')})"
}

if(pOrganograma){
  criterioReceita += " and receita.organograma.id in (${pOrganograma.join(', ')})"
  criterioDeducao += " and deducao.receita.organograma.id in (${pOrganograma.join(', ')})"
  criterioNaoPrevista += " and organograma.id in (${pOrganograma.join(', ')})"
}

if(pRecurso){
  criterioReceita += " and detalhe.recurso.id in (${pRecurso.join(', ')})"
  criterioDeducao += " and detalhe.recurso.id in (${pRecurso.join(', ')})"
}


fonteRecursosReceitas.busca(criterio: criterioReceita, ordenacao: ordenacaoReceita, campos: "exercicio(ano), id, detalhe(valor, recurso(id, numero, descricao)), receita(id, numero, metaFinanceira, natureza(numero, descricao), entidade(id, nome, uf), organograma(numero, descricao))").each{ itemRecursosReceitas ->
  
  chave = [
    idReceita: itemRecursosReceitas.receita.id,
    idRecurso: itemRecursosReceitas.detalhe.recurso.id
  ]
  
  mapReceitas[chave] = [
    tipoReceita: 'Prevista',
    codigo: itemRecursosReceitas.id,
    exercicio: itemRecursosReceitas.exercicio.ano,
    receita_organograma_numero: itemRecursosReceitas.receita.organograma.numero,
    receita_organograma_descricao: itemRecursosReceitas.receita.organograma.descricao,
    receita_numero: itemRecursosReceitas.receita.numero,
    receita_meta: itemRecursosReceitas.receita.metaFinanceira,
    receita_entidade_codigo: itemRecursosReceitas.receita.entidade.id,
    receita_entidade_nome: itemRecursosReceitas.receita.entidade.nome,
    receita_entidade_uf: itemRecursosReceitas.receita.entidade.uf,
    receita_natureza_numero: itemRecursosReceitas.receita.natureza.numero,
    receita_natureza_descricao: itemRecursosReceitas.receita.natureza.descricao,
    detalhe_recurso_numero: itemRecursosReceitas.detalhe.recurso.numero,
    detalhe_recurso_descricao: itemRecursosReceitas.detalhe.recurso.descricao,
    detalhe_valor: itemRecursosReceitas.detalhe.valor,
    valor_deducao: 0
  ]
  
  chaveRecurso = [
    numRecurso: itemRecursosReceitas.detalhe.recurso.numero,
    idEntidade: itemRecursosReceitas.receita.entidade.id
  ]
  
  if(!mapRecurso[chaveRecurso]){
    mapRecurso[chaveRecurso] = [
      tipo: 'Sintético',
      id_entidade_resumo:  itemRecursosReceitas.receita.entidade.id,
      nome_entidade_resumo: itemRecursosReceitas.receita.entidade.nome,
      receita_entidade_uf: itemRecursosReceitas.receita.entidade.uf,
      receita_organograma_numero: itemRecursosReceitas.receita.organograma.numero,
      receita_organograma_descricao: itemRecursosReceitas.receita.organograma.descricao,
      recurso_resumo: itemRecursosReceitas.detalhe.recurso.numero,
      descricao_resumo: itemRecursosReceitas.detalhe.recurso.descricao,
      valor_receita_resumo: itemRecursosReceitas.detalhe.valor,
      valor_deducao_resumo: 0,
    ]
  }else{
    mapRecurso[chaveRecurso]['valor_receita_resumo'] += itemRecursosReceitas.detalhe.valor
  }
}


fonteReceitasNaoPrevistas.busca(ordenacao: ordenacaoNaoPrevista, criterio: criterioNaoPrevista, campos: "id, numero, metaFinanceira, entidade(nome, id, uf), natureza(numero, descricao), loa(exercicio(ano)), organograma(numero, descricao)").each{ itemReceitasNaoPrevistas ->
  
  chave = [
    idReceita: itemReceitasNaoPrevistas.id,
    idRecurso: 00
  ]
  
  mapReceitas[chave] = [
    tipoReceita: 'Não prevista',
    codigo: itemReceitasNaoPrevistas.id,
    exercicio: itemReceitasNaoPrevistas.loa.exercicio.ano,
    receita_organograma_numero: itemReceitasNaoPrevistas.organograma.numero,
    receita_organograma_descricao: itemReceitasNaoPrevistas.organograma.descricao,
    receita_numero: itemReceitasNaoPrevistas.numero,
    receita_meta: itemReceitasNaoPrevistas.metaFinanceira,
    receita_entidade_codigo: itemReceitasNaoPrevistas.entidade.id,
    receita_entidade_nome: itemReceitasNaoPrevistas.entidade.nome,
    receita_entidade_uf: itemReceitasNaoPrevistas.entidade.uf,
    receita_natureza_numero: itemReceitasNaoPrevistas.natureza.numero,
    receita_natureza_descricao: itemReceitasNaoPrevistas.natureza.descricao,
    detalhe_recurso_numero: '',
    detalhe_recurso_descricao: '',
    detalhe_valor: 0,
    valor_deducao: 0
  ]
  
}

criterioAux = criterioDeducao

mapReceitas.keySet().idReceita.collate(200).each{ idReceita ->
  
  criterioDeducao = criterioAux
  criterioDeducao += " and deducao.receita.id in (${idReceita.join(', ')})"
  
  fonteRecursosDeducoesReceitas.busca(ordenacao: ordenacaoDeducao, criterio: criterioDeducao, campos: "id, deducao(receita(id, numero, entidade(id, nome, uf), natureza(numero)), detalhe(valor)), detalhe(recurso(id, numero), valor)").each{ itemRecursosDeducoesReceitas ->
    
    chave = [
      idReceita: itemRecursosDeducoesReceitas.deducao.receita.id,
      idRecurso: itemRecursosDeducoesReceitas.detalhe.recurso.id
    ]
    
    if (mapReceitas[chave]) {
      mapReceitas[chave]['valor_deducao'] += itemRecursosDeducoesReceitas.detalhe.valor
    }
    
    chaveRecurso = [
      numRecurso: itemRecursosDeducoesReceitas.detalhe.recurso.numero,
      idEntidade: itemRecursosDeducoesReceitas.deducao.receita.entidade.id
    ]
    
    if(mapRecurso[chaveRecurso]){
      mapRecurso[chaveRecurso]['valor_deducao_resumo'] += itemRecursosDeducoesReceitas.deducao.detalhe.valor
    }
  }
}

mapRecurso = mapRecurso.sort{a, b -> a.value.get('nome_entidade_resumo') <=> b.value.get('nome_entidade_resumo')?:a.value.get('recurso_resumo') <=> b.value.get('recurso_resumo')}

/*ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(pAssinantes)
/* FIM DAS ASSINATURAS */

mapReceitas.each{ chave, valor -> 
  
  fonte.inserirLinha(
    tipoReceita: valor.tipoReceita,
    codigo: valor.codigo,
    exercicio: valor.exercicio,
    receita_organograma_numero: valor.receita_organograma_numero,
    receita_organograma_descricao: valor.receita_organograma_descricao,
    receita_numero: valor.receita_numero,
    receita_meta: valor.receita_meta,
    receita_entidade_codigo: valor.receita_entidade_codigo,
    receita_entidade_nome: valor.receita_entidade_nome,
    receita_entidade_uf: valor.receita_entidade_uf,
    receita_natureza_numero: valor.receita_natureza_numero,
    receita_natureza_descricao: valor.receita_natureza_descricao,
    detalhe_recurso_numero: valor.detalhe_recurso_numero,
    detalhe_recurso_descricao: valor.detalhe_recurso_descricao,
    detalhe_valor: valor.detalhe_valor,
    valor_deducao: valor.valor_deducao,
    listaAssinaturas: listaAssinaturas,
    
    tipo: '',
    id_entidade_resumo: 0,
    nome_entidade_resumo: '',
    recurso_resumo: '',
    descricao_resumo: '',
    valor_receita_resumo: 0,
    valor_deducao_resumo: 0,
  )
}

mapRecurso.each{ chave, valor ->  
  
  fonte.inserirLinha(
    tipoReceita: '',
    codigo: 0,
    exercicio: 0,
    receita_organograma_numero: valor.receita_organograma_numero,
    receita_organograma_descricao: valor.receita_organograma_descricao,
    receita_numero: 0,
    receita_meta: 0,
    receita_entidade_codigo: 0,
    receita_entidade_nome: '',
    receita_entidade_uf: valor.receita_entidade_uf,
    receita_natureza_numero: '',
    receita_natureza_descricao: '',
    detalhe_recurso_numero: '',
    detalhe_recurso_descricao: '',
    detalhe_valor: 0,
    valor_deducao: 0,
    listaAssinaturas: listaAssinaturas,
    
    tipo: valor.tipo,
    id_entidade_resumo: valor.id_entidade_resumo,
    nome_entidade_resumo: valor.nome_entidade_resumo,
    recurso_resumo: valor.recurso_resumo,
    descricao_resumo: valor.descricao_resumo,
    valor_receita_resumo: valor.valor_receita_resumo,
    valor_deducao_resumo: valor.valor_deducao_resumo,
  )
}



retornar fonte