esquema = [
  descricao: Esquema.caracter,
  codigoTUSS: Esquema.caracter,
  tipo: Esquema.caracter,
  procedimento: Esquema.caracter,
  indicadorBiologico: Esquema.caracter,
  valor: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteProcedimentoMedico = Dados.rh.v1.ConfiguracaoProcedimentoMedico;

pVigencia = parametros.pVigencia.valor?.toString()
pTipo = parametros.pTipo.selecionados?.valor


fonteProcedimentoMedico.busca(campos: "inicioVigencia, descricao, codigoTuss, tipo, procedimentoDiagnostico(id, codigo, descricao), indicadorBiologico, valor").each{ itemAux ->
  
  item = JSON.ler(itemAux.toString())
  
  if (pTipo && !(pTipo.contains(item.tipo))) {
    return
  }
  if (pVigencia && pVigencia != item.inicioVigencia) {
    return
  }
  //imprimir item
  
  procedimento = ""
  if (item.procedimentoDiagnostico?.id) {
    procedimento = item.procedimentoDiagnostico.codigo + " - " + item.procedimentoDiagnostico.descricao
  }
  
  registro = [
    descricao: item.descricao,
    codigoTUSS: item.codigoTuss,
    tipo: getTipo(item.tipo),
    procedimento: procedimento,
    indicadorBiologico: item.indicadorBiologico? "Sim":"Não",
    valor: item.valor
  ]
  
  //imprimir registro
  fonte.inserirLinha(registro)
}

def getTipo(tipo) {
  switch(tipo) {
   	case "ATENDIMENTO_AMBULATORIAL":
    return "Atendimento ambulatorial"
	case "EXAME":
    return "Exame"
	case "INTERNACAO_HOSPITALAR":
    return "Internação hospitalar"
	case "CONSULTA_MEDICA":
    return "Consulta médica"
	case "CONSULTA_ODONTOLOGICA":
    return "Consulta odontológica"
    defaut :
    return ""
  }
}


retornar fonte 