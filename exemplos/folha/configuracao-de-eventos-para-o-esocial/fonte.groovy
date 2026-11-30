def getNaturezas = importar("esocial_naturezas")
getIncidencias = importar "incidencias_eventos"

esquema = [
  codigo			: Esquema.caracter,
  descricao			: Esquema.caracter,
  rubrica			: Esquema.caracter, 
  codRubrica		: Esquema.caracter,
  tipoEvento		: Esquema.caracter,
  enviaEsocial		: Esquema.caracter,
  vigencia			: Esquema.data,
  codigoEsocial		: Esquema.caracter,
  tabelaRubricas	: Esquema.caracter,
  tetoRemuneratorio : Esquema.caracter,
  
  //Tabela Incidencias
  incidenciaPrevidenciaSocial					: Esquema.caracter,
  tipoProcessoPrevidenciaSocial					: Esquema.caracter,
  numeroProcessoPrevidenciaSocial				: Esquema.caracter,
  extensaoDecisaoPrevidenciaSocial				: Esquema.caracter,
  indicativoSuspensaoPrevidenciaSocial			: Esquema.caracter,
  incidenciaIrrf								: Esquema.caracter,
  numeroProcessoIrrf							: Esquema.caracter,
  indicativoSuspensaoIrrf						: Esquema.caracter,
  incidenciaFgts								: Esquema.caracter,
  numeroProcessoFgts							: Esquema.caracter,
  incidenciaContribuicaoSindicalLaboral			: Esquema.caracter,
  numeroProcessoContribuicaoSindicalLaboral		: Esquema.caracter,
  incidenciaRpps								: Esquema.caracter,
  codigoRubrica									: Esquema.caracter,
  descricaoRubrica								: Esquema.caracter,
  
  //Tabela IncidenciasFeriasMes
  incidenciaPrevidenciaSocialFeriasMes					: Esquema.caracter,
  tipoProcessoPrevidenciaSocialFeriasMes				: Esquema.caracter,
  numeroProcessoPrevidenciaSocialFeriasMes				: Esquema.caracter,
  extensaoDecisaoPrevidenciaSocialFeriasMes				: Esquema.caracter,
  indicativoSuspensaoPrevidenciaSocialFeriasMes			: Esquema.caracter,
  incidenciaIrrfFeriasMes								: Esquema.caracter,
  numeroProcessoIrrfFeriasMes							: Esquema.caracter,
  indicativoSuspensaoIrrfFeriasMes						: Esquema.caracter,
  incidenciaFgtsFeriasMes								: Esquema.caracter,
  numeroProcessoFgtsFeriasMes							: Esquema.caracter,
  incidenciaContribuicaoSindicalLaboralFeriasMes		: Esquema.caracter,
  numeroProcessoContribuicaoSindicalLaboralFeriasMes	: Esquema.caracter,
  incidenciaRppsFeriasMes								: Esquema.caracter,
  codigoRubricaFeriasMes								: Esquema.caracter,
  descricaoRubricaFeriasMes								: Esquema.caracter,
]

mapaEvento = [:]

//Parametros
pEventos = parametros.pEventos.selecionados.join(", ")
pdataInicio = parametros?.pdataInicio?.valor//?.format("yyyy-MM-dd'T'HH:mm:ss")
pdataFinal = parametros?.pdataFinal?.valor//?.format("yyyy-MM-dd'T'HH:mm:ss")

  

fonte = Dados.dinamico.v2.novo(esquema)
fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;


//Criterios
filtroConfiguracaoEvento = ''
if(pdataInicio){
  pdataInicio = Date.parse("yyyy-MM-dd", "$pdataInicio-01").format("yyyy-MM-dd'T'HH:mm:ss")
  filtroConfiguracaoEvento = "inicioVigencia >= '$pdataInicio'"
}

if(pdataFinal){
  if(filtroConfiguracaoEvento!='') {
    filtroConfiguracaoEvento += ' and ';
  }
  pdataFinal = getUltimoDia(pdataFinal.toString())
  filtroConfiguracaoEvento += "inicioVigencia <= '$pdataFinal'"
}

if(pEventos){
  if(filtroConfiguracaoEvento!='') {
    filtroConfiguracaoEvento += ' and ';
  }
  filtroConfiguracaoEvento += "(id in ($pEventos) or origem.id in ($pEventos))"
}

imprimir filtroConfiguracaoEvento

//Campos
camposEvento = "origem(id), codigo, descricao, naturezaRubrica, tipo, enviaEsocial, inicioVigencia, codigoEsocial, tetoRemuneratorio, tabelaRubricas, desabilitado,"

//Campos Incidencia
camposEvento += "incidenciaPrevidenciaSocial, tipoProcessoPrevidenciaSocial, numeroProcessoPrevidenciaSocial, extensaoDecisaoPrevidenciaSocial, indicativoSuspensaoPrevidenciaSocial, incidenciaIrrf, numeroProcessoIrrf, indicativoSuspensaoIrrf, incidenciaFgts, numeroProcessoFgts, incidenciaContribuicaoSindicalLaboral, numeroProcessoContribuicaoSindicalLaboral, incidenciaRpps, codigoRubrica, descricaoRubrica, "

//Campos Incidencia Ferias Mes
camposEvento += "incidenciaPrevidenciaSocialFeriasMes, tipoProcessoPrevidenciaSocialFeriasMes, numeroProcessoPrevidenciaSocialFeriasMes, extensaoDecisaoPrevidenciaSocialFeriasMes, indicativoSuspensaoPrevidenciaSocialFeriasMes, incidenciaIrrfFeriasMes, numeroProcessoIrrfFeriasMes, indicativoSuspensaoIrrfFeriasMes, incidenciaFgtsFeriasMes, numeroProcessoFgtsFeriasMes, incidenciaContribuicaoSindicalLaboralFeriasMes, numeroProcessoContribuicaoSindicalLaboralFeriasMes, incidenciaRppsFeriasMes, codigoRubricaFeriasMes, descricaoRubricaFeriasMes"

//Busca na fonte
fonteConfiguracaoEvento.buscaHistorico(campos: camposEvento, criterio: filtroConfiguracaoEvento, ordenacao: "codigo asc, inicioVigencia desc").each{ it ->
  imprimir it
  registro = [
    codigo				: it.codigo,
    descricao			: it.descricao,  
    rubrica				: getNaturezas.getDescricaoNaturezasRubricas(it.naturezaRubrica),
    codRubrica			: getNaturezas.getNaturezasRubricas(it.naturezaRubrica),
    tipoEvento			: getTipo(it.tipo),
    enviaEsocial		: it.enviaEsocial,
    vigencia			: it.inicioVigencia,  
    codigoEsocial		: it.codigoEsocial,
    tetoRemuneratorio 	: it.tetoRemuneratorio,
    tabelaRubricas		: it.tabelaRubricas,
    
    //Tabela Incidencias
    incidenciaPrevidenciaSocial					: getIncidencias.getPrevidenciaSocial(it.incidenciaPrevidenciaSocial),
    tipoProcessoPrevidenciaSocial				: it.tipoProcessoPrevidenciaSocial.capitaliza,
    numeroProcessoPrevidenciaSocial				: it.numeroProcessoPrevidenciaSocial,    
    extensaoDecisaoPrevidenciaSocial			: getIncidencias.getExtensaoDecisao(it.extensaoDecisaoPrevidenciaSocial),
    indicativoSuspensaoPrevidenciaSocial		: it.indicativoSuspensaoPrevidenciaSocial?: null,    
    incidenciaIrrf								: getIncidencias.getIncidenciaIRRF(it.incidenciaIrrf),
    numeroProcessoIrrf							: it.numeroProcessoIrrf,
    indicativoSuspensaoIrrf						: it.indicativoSuspensaoIrrf?: null,   
    incidenciaFgts								: getIncidencias.getIncidenciaFGTS(it.incidenciaFgts),
    numeroProcessoFgts							: it.numeroProcessoFgts,    
    incidenciaContribuicaoSindicalLaboral		: getIncidencias.getConstribuicaoSindicalLaboral(it.incidenciaContribuicaoSindicalLaboral),  
    numeroProcessoContribuicaoSindicalLaboral	: it.numeroProcessoContribuicaoSindicalLaboral,   
    incidenciaRpps								: getIncidencias.getIncidenciaRPPS(it.incidenciaRpps),
    codigoRubrica								: it.codigoRubrica,
    descricaoRubrica							: it.descricaoRubrica,
    
    //Tabela IncidenciasFeriasMes
    incidenciaPrevidenciaSocialFeriasMes				: getIncidencias.getPrevidenciaSocial(it.incidenciaPrevidenciaSocialFeriasMes),
    tipoProcessoPrevidenciaSocialFeriasMes				: it.tipoProcessoPrevidenciaSocialFeriasMes.capitaliza,
    numeroProcessoPrevidenciaSocialFeriasMes			: it.numeroProcessoPrevidenciaSocialFeriasMes,    
    extensaoDecisaoPrevidenciaSocialFeriasMes			: getIncidencias.getExtensaoDecisao(it.extensaoDecisaoPrevidenciaSocialFeriasMes),
    indicativoSuspensaoPrevidenciaSocialFeriasMes		: it.indicativoSuspensaoPrevidenciaSocialFeriasMes?: null,    
    incidenciaIrrfFeriasMes								: getIncidencias.getIncidenciaIRRF(it.incidenciaIrrfFeriasMes),
    numeroProcessoIrrfFeriasMes							: it.numeroProcessoIrrfFeriasMes,
    indicativoSuspensaoIrrfFeriasMes					: it.indicativoSuspensaoIrrfFeriasMes?: null,   
    incidenciaFgtsFeriasMes								: getIncidencias.getIncidenciaFGTS(it.incidenciaFgtsFeriasMes),
    numeroProcessoFgtsFeriasMes							: it.numeroProcessoFgtsFeriasMes,    
    incidenciaContribuicaoSindicalLaboralFeriasMes		: getIncidencias.getConstribuicaoSindicalLaboral(it.incidenciaContribuicaoSindicalLaboralFeriasMes),  
    numeroProcessoContribuicaoSindicalLaboralFeriasMes	: it.numeroProcessoContribuicaoSindicalLaboralFeriasMes,   
    incidenciaRppsFeriasMes								: getIncidencias.getIncidenciaRPPS(it.incidenciaRppsFeriasMes),
    codigoRubricaFeriasMes								: it.codigoRubricaFeriasMes,
    descricaoRubricaFeriasMes							: it.descricaoRubricaFeriasMes,
  ]
  imprimir registro
  
  
  date = Date.parse("yyyy-MM-dd", "2021-07-21")
  
  if(!mapaEvento[it.codigo]){
    mapaEvento[it.codigo] = [registro]     
  }else {
    if(mapaEvento[it.codigo].vigencia[0] <= date){      
      if(mapaEvento[it.codigo].vigencia[0] < it.inicioVigencia){
        mapaEvento[it.codigo] = [registro]       
      }      
    }else if(it.inicioVigencia > date){
      mapaEvento[it.codigo] << [registro]
    }
  }
  
  
}

mapaEvento.each{chave, valor ->
  valor.findAll{ item ->
    fonte.inserirLinha(item)
  } 
}

retornar fonte



//Função
def getTipo(valor){
  
  switch(valor){
    case "VENCIMENTO":
    return "Vencimento, provento ou pensão";
    break;
    case "DESCONTO":
    return "Desconto";
    break;
    case "INFORMATIVO_MAIS":
    return "Informativo(+)";
    break;
    case "INFORMATIVO_MENOS":
    return "Informativo(-)";
    break;    
  }
}

def getUltimoDia(data){
ano = data.substring(0, 4).toInteger()
mes = data.substring( 5, 7).toInteger()

instance = Calendar.getInstance();
instance.set(Calendar.YEAR, ano)
instance.set(Calendar.MONTH, mes-1);
instance.set(Calendar.DAY_OF_MONTH, instance.getActualMaximum(Calendar.DAY_OF_MONTH));

return instance.getTime().format("yyyy-MM-dd'T'23:59:59"); 
}