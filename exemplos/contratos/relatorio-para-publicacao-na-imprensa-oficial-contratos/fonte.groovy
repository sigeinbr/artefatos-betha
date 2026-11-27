valorPorExtenso = importar("utilitarios.extenso").valorPorExtenso

esquema = [
  sigla: Esquema.caracter,
  contrato: Esquema.caracter,
  licitacao: Esquema.caracter,
  processo: Esquema.caracter,
  modalidade: Esquema.caracter,
  lei: Esquema.caracter,
  contratante: Esquema.caracter,
  contratado: Esquema.caracter,
  objetoContratacao: Esquema.caracter,
  valor: Esquema.numero,
  valorExtenso: Esquema.caracter,
  vigenciaString: Esquema.caracter,
  vigenciaInicial: Esquema.caracter,
  vigenciaFinal: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteContratacoes = Dados.contratos.v1.contratacoes;

pEntidade = parametros.pEntidade.selecionado
pNumeroContrato = parametros.pNumeroContrato.valor
pAnoContrato = parametros.pAnoContrato.valor


filtroContratacoes = "entidade.id = $pEntidade and numeroTermo = $pNumeroContrato and ano = $pAnoContrato"

fonteContratacoes.busca(criterio: filtroContratacoes, campos: "numeroProcesso, anoProcesso, dataInicioVigencia, dataFimVigencia, entidade(sigla, nome), numeroTermo, ano, processoAdministrativo(parametroExercicio(exercicio), numeroSequencial, descricaoModalidade, modalidadeLegal, fundamentoLegal(lei, ano)), fornecedor(pessoa(nome)), objetoContratacao, valorOriginal").each{ itemContratacoes ->
  
  vigenciaInicial = itemContratacoes.dataInicioVigencia
  vigenciaFinal = itemContratacoes.dataFimVigencia
  
  registro = [
    sigla: itemContratacoes.entidade.sigla,
    processo: formataNumeroAno(itemContratacoes.numeroProcesso, itemContratacoes.anoProcesso),
    contrato: formataNumeroAno(itemContratacoes.numeroTermo, itemContratacoes.ano),
    licitacao: formataNumeroAno(itemContratacoes.processoAdministrativo.numeroSequencial, itemContratacoes.processoAdministrativo.parametroExercicio.exercicio),
    modalidade: itemContratacoes.processoAdministrativo.descricaoModalidade.maiusculo,
    lei: formataNumeroAno(itemContratacoes.processoAdministrativo.fundamentoLegal.lei, itemContratacoes.processoAdministrativo.fundamentoLegal.ano),
    contratante: itemContratacoes.entidade.nome,
    contratado: itemContratacoes.fornecedor.pessoa.nome,
    objetoContratacao: itemContratacoes.objetoContratacao,
    valor: itemContratacoes.valorOriginal,
    valorExtenso: valorPorExtenso(itemContratacoes.valorOriginal),
    vigenciaString: getVigencia(vigenciaInicial, vigenciaFinal),
    vigenciaInicial: vigenciaInicial.format("dd/MM/yyyy"),
    vigenciaFinal: vigenciaFinal.format("dd/MM/yyyy"),
  ]
  
  fonte.inserirLinha(registro)
}

def getVigencia(pDataInicial, pDataFinal){
  
  vigenciaString = ""
  if(verificaData(pDataInicial) && verificaData(pDataFinal)){
    diferencaMeses = Datas.diferencaMeses(pDataInicial, pDataFinal)
    pDataNovo = Datas.adicionaMeses(pDataInicial, diferencaMeses)
    
    diferencaDias = Datas.diferencaDias(pDataNovo, pDataFinal)
    
    if(diferencaMeses == 1){
      vigenciaString += "$diferencaMeses mês"
    }else if(diferencaMeses > 1){
      vigenciaString += "$diferencaMeses meses"
    }
    if(vigenciaString && diferencaDias > 0){
      vigenciaString += " e "
    }
    if(diferencaDias == 1){
      vigenciaString += "$diferencaDias dia"
    }else if(diferencaDias > 1){
      vigenciaString += "$diferencaDias dias"
    }
  }
  return vigenciaString
}

def verificaData(pData){
  if(pData.format("dd/MM/yyyy") == "01/01/1800"){
    return false
  }else{
    return true
  }
}

def formataNumeroAno(pNumero, pAno){
  if(pNumero){
    return pNumero + "/" + pAno
  }else{
    return ""
  }
}



retornar fonte