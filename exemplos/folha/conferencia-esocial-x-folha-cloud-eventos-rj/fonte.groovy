eventosEsocial = importar("eventos_esocial");
competenciaParam = parametros.competencia.valor

esquema = [
  codigo: Esquema.numero,
  descricao: Esquema.caracter,
  vigencia: Esquema.caracter,
  tipo: Esquema.caracter,
  naturezaRubrica: Esquema.caracter,
  naturezaRubricaDescricao: Esquema.caracter,
  compoemBases: Esquema.caracter,
  folhaRGPS: Esquema.caracter,
  folhaIRRF: Esquema.caracter,
  folhaRPPS: Esquema.caracter,
  folhaFGTS: Esquema.caracter,
  enviaEsocial: Esquema.caracter,
  codigoEsocial: Esquema.caracter,
  tabelaRubricas: Esquema.caracter,
  incidenciaRGPS: Esquema.caracter,
  codigoIncidenciaRGPS: Esquema.caracter, 
  incidenciaRPPS: Esquema.caracter,
  codigoIncidenciaRPPS: Esquema.caracter, 
  incidenciaIRRF: Esquema.caracter,
  codigoIncidenciaIRRF: Esquema.caracter, 
  incidenciaFGTS: Esquema.caracter,
  codigoIncidenciaFGTS: Esquema.caracter,
  incidenciaContribuicaoSindicalLaboral: Esquema.caracter,
  codigoIncidenciaContribuicaoSindicalLaboral: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

mapaEventos = eventosEsocial.getEventos(competenciaParam)

mapaEventos.each {k, registro ->
  imprimir "registro: $registro"
  fonte.inserirLinha(registro)
}

retornar fonte