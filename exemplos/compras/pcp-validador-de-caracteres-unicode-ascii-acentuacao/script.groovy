pEntidade = parametros.pEntidade.selecionado.valor
pProcesso = parametros.pProcesso.selecionados.valor

fonteItens = Dados.compras.v1.processosAdministrativos.itens;

logValidacao = Arquivo.novo('log_inconsistencias','txt')
logValidacao.escrever("Listagem de possíveis inconsistências:")
logValidacao.novaLinha()
logValidacao.novaLinha()

filtroItens = "entidade.id = $pEntidade and configuracao.processoAdministrativo.id in (${pProcesso.join(', ')})"

dadosItens = fonteItens.busca(criterio: filtroItens, campos: "material(descricaoCompleta), materialEspecificacao(descricaoCompleta), numero, configuracao(processoAdministrativo(parametroExercicio(exercicio), numeroProcesso))").each{ itemItens ->
  
  numProcesso = itemItens.configuracao.processoAdministrativo.numeroProcesso + "/" + itemItens.configuracao.processoAdministrativo.parametroExercicio.exercicio
  itemProcesso = itemItens.numero
  descricaoItem = itemItens.material.descricaoCompleta
  validaUnicode(descricaoItem)
  descricaoItem = itemItens.materialEspecificacao.descricaoCompleta
  validaUnicode(descricaoItem)
}

def validaUnicode(descricaoItem){
  // Aceita apenas letras, números, espaços e pontuações ASCII básicas
  def regex = /[^A-Za-zÀ-ÖØ-öø-ÿ0-9\s\.\,\;\:\!\?\(\)\[\]\'\"\-\/\+\%°º–”“•]/  //PARA NOVOS CARACTERES VÁLIDOS, BASTA ADICIONAR DENTRO DOS COLCHETES
  
  caracteresInvalidos = descricaoItem.findAll(regex)
  
  if (!caracteresInvalidos.isEmpty()){
    caracteresInvalidos.each { c ->
      logValidacao.escrever("Processo: $numProcesso | Item: $itemProcesso -> Caractere '${c}' -> código Unicode U+${String.format("%04X", (int)c.charAt(0))}")
      logValidacao.novaLinha()
    }
  }
}

if(caracteresInvalidos.isEmpty()){
  logValidacao.escrever("Todas as descrições de itens estão válidas: apenas ASCII + acentos padrões.")
  logValidacao.novaLinha()
}else{
  logValidacao.novaLinha()
  logValidacao.novaLinha()
  logValidacao.escrever("Acesse o cadastro de materiais (Administrando > Catálogo > Materiais e serviços) e verifique os ajustes necessários para remoção/substituição dos caracteres inválidos na Descrição e Especificação do item indicado.")
}

Resultado.arquivo(logValidacao)