esquema = [
  codigoMaterial: Esquema.caracter,
  descMaterial: Esquema.caracter,
  classeMaterial: Esquema.caracter,
  grupoMaterial: Esquema.caracter,
  dataUltimaSolicitacao: Esquema.caracter,
  exercicioAtual: Esquema.caracter,
  ultimoExercicio: Esquema.caracter,
  penultimoExercicio: Esquema.caracter,
  qtdExercicioAtual: Esquema.caracter,
  qtdUltimoExercicio: Esquema.caracter,
  qtdPenultimoExercicio: Esquema.caracter
]

//Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fonteMateriais = Dados.compras.v1.materiais;
fonteItens = Dados.compras.v1.solicitacoes.itens;

//Parâmetros
pEntidade = parametros.pEntidade?.valor?:nulo
pMaterial = parametros.pMaterial?.valor?:nulo

//Critérios
criterioItens = ""

//Variáveis
mapMateriais = [:]
mapFinal = [:]


if(pEntidade){
  criterioItens += "solicitacao.entidade.id = $pEntidade"
}

if(pMaterial){
  if(criterioItens != ""){
    criterioItens += " and "
  }
  criterioItens += "material.id in ($pMaterial)"
}

dadosItens = fonteItens.busca(campos: "qtdAprovada, solicitacao(id, dataSolicitacao), material(codigoMaterial, id, descricao, grupo(descricao), classe(descricao))", criterio: criterioItens)
for(itemItens in dadosItens){
  chave = itemItens.material.id
  
  if(!mapMateriais[chave]){    
    mapMateriais[chave] = [
      [
        codigoMaterial: itemItens.material.codigoMaterial,
        idSolicitacao: itemItens.solicitacao.id,
        descMaterial: itemItens.material.descricao,
        classeMaterial: itemItens.material.classe.descricao,
        grupoMaterial: itemItens.material.grupo.descricao,
        dataSolicitacao: itemItens.solicitacao.dataSolicitacao,
        qtdAprovada: itemItens.qtdAprovada
      ]
    ]
  } else {
    mapMateriais[chave] << [
      codigoMaterial: itemItens.material.codigoMaterial,
      idSolicitacao: itemItens.solicitacao.id,
      descMaterial: itemItens.material.descricao,
      classeMaterial: itemItens.material.classe.descricao,
      grupoMaterial: itemItens.material.grupo.descricao,
      dataSolicitacao: itemItens.solicitacao.dataSolicitacao,
      qtdAprovada: itemItens.qtdAprovada
    ]
  }
}

mapMateriais.each{ chave, valor ->  
  qtdExercicioAtual = 0
  qtdUltimoExercicio = 0
  qtdPenlutimoExercicio = 0
  valor.each{ itemValor ->
    if(itemValor.dataSolicitacao.ano == Datas.hoje().ano){
      qtdExercicioAtual += itemValor.qtdAprovada
    } else if(itemValor.dataSolicitacao.ano == (Datas.hoje().ano - 1)){
      qtdUltimoExercicio += itemValor.qtdAprovada
    } else if(itemValor.dataSolicitacao.ano == (Datas.hoje().ano - 2)){
      qtdPenlutimoExercicio += itemValor.qtdAprovada
    }
    maiorData = itemValor.dataSolicitacao
    if(itemValor.dataSolicitacao > maiorData){
      maiorData = itemValor.dataSolicitacao 
    }   
    
    mapFinal[chave] = 
      [
        codigoMaterial: itemValor.codigoMaterial,
        descMaterial: itemValor.descMaterial,
        classeMaterial: itemValor.classeMaterial,
        grupoMaterial: itemValor.grupoMaterial,
        dataUltimaSolicitacao: maiorData.format("dd/MM/yyyy"),
        qtdExercicioAtual: qtdExercicioAtual,
        qtdUltimoExercicio: qtdUltimoExercicio,
        qtdPenultimoExercicio: qtdPenlutimoExercicio,
        exercicioAtual: Datas.hoje().ano,
        ultimoExercicio: Datas.hoje().ano - 1,
        penultimoExercicio: Datas.hoje().ano - 2
      ]
  }  
}

mapFinal.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte