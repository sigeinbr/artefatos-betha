esquema = [
  plano: Esquema.caracter,
  operadora: Esquema.caracter,
  registroANS: Esquema.caracter,
  abrangencia: Esquema.caracter,
  tipoSubsidio: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteConfiguracaoPlanoSaude = Dados.rh.v1.configuracaoPlanoSaude;

pPlano = parametros.pPlano.selecionados
pOperadora = parametros.pOperadora.selecionados

criterioPlano = ""

if (pOperadora) {
  criterioPlano = "empresa.id in (${pOperadora.join(',')})"
}

if (pPlano) {
  if (criterioPlano) {
    criterioPlano += " and "
  }
  criterioPlano += "id in (${pPlano.join(',')})"
}

fonteConfiguracaoPlanoSaude.busca(criterio: criterioPlano, ordenacao: "descricao asc", campos: "abrangenciaPlano, descricao, empresa(razaoSocial, numeroAns), tipoSubsidio").each{ itemPlano ->
  
    registro = [
      plano: itemPlano.descricao,
      operadora: itemPlano.empresa.razaoSocial,
      registroANS: itemPlano.empresa.numeroAns,
      abrangencia: itemPlano.abrangenciaPlano?.capitaliza,
      tipoSubsidio: getSubsidio(itemPlano.tipoSubsidio),
    ]
    
    imprimir registro
    
    fonte.inserirLinha(registro)
}

def getSubsidio(pSubsidio) {
  switch(pSubsidio) {
    case "SALARIO_CONTRATUAL":
  	  return "Salário contratual"
      break
    case "TEMPO_SERVICO":
	  return "Tempo de serviço"
      break
    case "IDADE":
	  return "Idade"
      break
    case "DATA_ADMISSAO":
	  return "Data de admissão"
      break
    default:
	  return ""
      break
  }
}

retornar fonte