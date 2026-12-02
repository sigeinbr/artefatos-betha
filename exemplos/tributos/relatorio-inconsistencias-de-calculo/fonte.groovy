esquema = [
  id: Esquema.caracter,
  ano: Esquema.caracter,
  creditoTributario: Esquema.caracter,
  inconsistencias: Esquema.objeto([
    codigo: Esquema.caracter,
    tipoCadastro: Esquema.caracter,
    inconsistencia: Esquema.caracter
  ]),
]

fonte = Dados.dinamico.v2.novo(esquema)

pDataHora = parametros.pDataHora.valor.format("yyyy-MM-dd HH:mm")
pCreditoTributario = parametros.pCreditoTributario.selecionado

fonteCalculosTributarios = Dados.tributos.v2.calculosTributarios;
fonteCreditosTributarios = Dados.tributos.v2.creditosTributarios;
fonteErrosCalculosTributarios = Dados.tributos.v2.errosCalculosTributarios;

mapaCalculos = [:]

creditoTributario = fonteCreditosTributarios.busca(criterio: "id = $pCreditoTributario", campos: "descricao", primeiro: true)?.descricao

filtroCalculosTributarios = "simulado = 'SIM' and idCredito = $pCreditoTributario"

fonteCalculosTributarios.busca(criterio: filtroCalculosTributarios).each { itemCalculo ->
  
  if(itemCalculo.criadoEm.format("yyyy-MM-dd HH:mm") == pDataHora){
    
    mapaCalculos[itemCalculo.id] = [
      id: itemCalculo.id,
      ano: itemCalculo.ano,
      creditoTributario: creditoTributario,
      inconsistencias: []
    ]
  }    
}

listaIdCalculos = mapaCalculos.keySet().join(',')

if (listaIdCalculos) {
  
  fonteErrosCalculosTributarios.busca(criterio: "calculoTributario.id in (${listaIdCalculos}) and statusErro = 'NAO_CORRIGIDO'").each{ itemErros ->
    
    //imprimir itemErros
    idCalculo = itemErros.calculoTributario.id
    
    if (itemErros.contribuicaoMelhoria.id) {
      codigo = itemErros.contribuicaoMelhoria.id + "/" + itemErros.imovel.codigo
      tipoCadastro = "Imóvel"  
    } else if (itemErros.imovel.id) {
      codigo = itemErros.imovel.codigo
      tipoCadastro = "Imóvel"
    } else {
      codigo = itemErros.economico?.codigo
      tipoCadastro = "Econômico"
    }
    
    mapaCalculos[idCalculo].inconsistencias << [
      codigo: codigo,
      tipoCadastro: tipoCadastro,
      inconsistencia: itemErros.mensagem
    ]
  }
}

mapaCalculos.each { chave, valor ->
  imprimir valor
  inconsistencias = valor.inconsistencias.sort { it.codigo }
  fonte.inserirLinha(
    id: valor.id,
    ano: valor.ano,
    creditoTributario: valor.creditoTributario,
    inconsistencias: inconsistencias
  )
}

retornar fonte

