// Criado por pedro.correa em 30/10/2025 com base no ticket 57866

esquema = [
  processo: Esquema.caracter,
  participanteNome: Esquema.caracter,
  item: Esquema.caracter,
  marca: Esquema.caracter
]

fonteItemProposta = Dados.dinamico.v2.novo(esquema)

p_entidades = parametros.p_entidades.selecionado.valor

fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
camposItens = "marca, participante(fornecedor(pessoa(nome))), processoAdministrativo(numeroProcesso, dataProcesso), item(numero, material(descricao), configuracao.camposAdicionais.padrao.exigeRegistro_ANVISA), camposAdicionais.padrao.registroANVISA"
criterioItens = "entidade.id = $p_entidades"
dadosItens = fonteItens.busca(campos:camposItens, criterio:criterioItens, ordenacao:"processoAdministrativo.numeroProcesso, processoAdministrativo.parametroExercicio.exercicio")

percorrer (dadosItens) { itemItens ->
  imprimir "${!(itemItens.camposAdicionais.padrao?.registroANVISA?:false)} -- $itemItens.item.configuracao.camposAdicionais.padrao.exigeRegistro_ANVISA"
  
  se(!(itemItens.camposAdicionais.padrao?.registroANVISA?:false) == true  && itemItens.item.configuracao.camposAdicionais.padrao.exigeRegistro_ANVISA.valor == "S"){
    fonteItemProposta.inserirLinha(
      processo: "$itemItens.processoAdministrativo.numeroProcesso/$itemItens.processoAdministrativo.dataProcesso.ano",
      participanteNome: itemItens.participante.fornecedor.pessoa.nome,
      item: "($itemItens.item.numero) $itemItens.item.material.descricao",
      marca: itemItens.marca
    )
  }
}

retornar fonteItemProposta