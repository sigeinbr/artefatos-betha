// importando um componente
utilitarios = importar "utilitarios_contabil_cloud";

/*DEFINIÇÃO DA FONTE DE DADOS DINÂMICA*/
def esquema = [	
	exercicio : Esquema.caracter,
	periodo : Esquema.caracter,
	numeroperiodo : Esquema.caracter,
	quadroGarantias : Esquema.lista(Esquema.objeto([
    	linhaAosEstadosColuna1 : Esquema.numero,
		linhaAosEstadosColuna2 : Esquema.numero,
		linhaAosEstadosColuna3 : Esquema.numero,
		linhaAosEstadosColuna4 : Esquema.numero,
		linhaEstadosOperacaoExternasColuna1 : Esquema.numero,
		linhaEstadosOperacaoExternasColuna2 : Esquema.numero,
		linhaEstadosOperacaoExternasColuna3 : Esquema.numero,
		linhaEstadosOperacaoExternasColuna4 : Esquema.numero,
		linhaEstadosOperacaoInternasColuna1 : Esquema.numero,
		linhaEstadosOperacaoInternasColuna2 : Esquema.numero,
		linhaEstadosOperacaoInternasColuna3 : Esquema.numero,
		linhaEstadosOperacaoInternasColuna4 : Esquema.numero,
		linhaAosMunicipiosColuna1 : Esquema.numero,
		linhaAosMunicipiosColuna2 : Esquema.numero,
		linhaAosMunicipiosColuna3 : Esquema.numero,
		linhaAosMunicipiosColuna4 : Esquema.numero,
		linhaAosMunicipiosOperacaoExternasColuna1 : Esquema.numero,
		linhaAosMunicipiosOperacaoExternasColuna2 : Esquema.numero,
		linhaAosMunicipiosOperacaoExternasColuna3 : Esquema.numero,
		linhaAosMunicipiosOperacaoExternasColuna4 : Esquema.numero,
		linhaAosMunicipiosOperacaoInternasColuna1 : Esquema.numero,
		linhaAosMunicipiosOperacaoInternasColuna2 : Esquema.numero,
		linhaAosMunicipiosOperacaoInternasColuna3 : Esquema.numero,
		linhaAosMunicipiosOperacaoInternasColuna4 : Esquema.numero,
		linhaAsEntidadesColuna1 : Esquema.numero,
		linhaAsEntidadesColuna2 : Esquema.numero,
		linhaAsEntidadesColuna3 : Esquema.numero,
		linhaAsEntidadesColuna4 : Esquema.numero,
		linhaAsEntidadesOperacaoExternasColuna1 : Esquema.numero,
		linhaAsEntidadesOperacaoExternasColuna2 : Esquema.numero,
		linhaAsEntidadesOperacaoExternasColuna3 : Esquema.numero,
		linhaAsEntidadesOperacaoExternasColuna4 : Esquema.numero,
		linhaAsEntidadesOperacaoInternasColuna1 : Esquema.numero,
		linhaAsEntidadesOperacaoInternasColuna2 : Esquema.numero,
		linhaAsEntidadesOperacaoInternasColuna3 : Esquema.numero,
		linhaAsEntidadesOperacaoInternasColuna4 : Esquema.numero,
		linhaPorMeioFundosProgramasColuna1 : Esquema.numero,
		linhaPorMeioFundosProgramasColuna2 : Esquema.numero,
		linhaPorMeioFundosProgramasColuna3 : Esquema.numero,
		linhaPorMeioFundosProgramasColuna4 : Esquema.numero,
		linhaTotalGarantiasConcedidasColuna1 : Esquema.numero,
		linhaTotalGarantiasConcedidasColuna2 : Esquema.numero,
		linhaTotalGarantiasConcedidasColuna3 : Esquema.numero,
		linhaTotalGarantiasConcedidasColuna4 : Esquema.numero,
		linhaReceitaCorrenteLiquidaColuna1 : Esquema.numero,
		linhaReceitaCorrenteLiquidaColuna2 : Esquema.numero,
		linhaReceitaCorrenteLiquidaColuna3 : Esquema.numero,
		linhaReceitaCorrenteLiquidaColuna4 : Esquema.numero,
		linhaReceitaCorrenteLiquidaColuna4 : Esquema.numero,
		linhaTransferenciasUniaoEmendasColuna1 : Esquema.numero,
		linhaTransferenciasUniaoEmendasColuna2 : Esquema.numero,
		linhaTransferenciasUniaoEmendasColuna3 : Esquema.numero,
		linhaTransferenciasUniaoEmendasColuna4 : Esquema.numero,
		linhaReceitaCorrenteLiquidaAjustadaColuna1 : Esquema.numero,
		linhaReceitaCorrenteLiquidaAjustadaColuna2 : Esquema.numero,
		linhaReceitaCorrenteLiquidaAjustadaColuna3 : Esquema.numero,
		linhaReceitaCorrenteLiquidaAjustadaColuna4 : Esquema.numero,
		linhaPercentualTotalGarantiasColuna1 : Esquema.numero,
		linhaPercentualTotalGarantiasColuna2 : Esquema.numero,
		linhaPercentualTotalGarantiasColuna3 : Esquema.numero,
		linhaPercentualTotalGarantiasColuna4 : Esquema.numero,
		linhaLimiteSenadoColuna1 : Esquema.numero,
		linhaLimiteSenadoColuna2 : Esquema.numero,
		linhaLimiteSenadoColuna3 : Esquema.numero,
		linhaLimiteSenadoColuna4 : Esquema.numero,
		linhaLimiteAlertaColuna1 : Esquema.numero,
		linhaLimiteAlertaColuna2 : Esquema.numero,
		linhaLimiteAlertaColuna3 : Esquema.numero,
		linhaLimiteAlertaColuna4 : Esquema.numero
	])),
	quadroContraGarantias : Esquema.lista(Esquema.objeto([
		linhaDosEstadosColuna1 : Esquema.numero ,
		linhaDosEstadosColuna2 : Esquema.numero ,
		linhaDosEstadosColuna3 : Esquema.numero ,
		linhaDosEstadosColuna4 : Esquema.numero ,
		linhaEstadosOperacaoExternasColuna1 : Esquema.numero ,
		linhaEstadosOperacaoExternasColuna2 : Esquema.numero ,
		linhaEstadosOperacaoExternasColuna3 : Esquema.numero ,
		linhaEstadosOperacaoExternasColuna4 : Esquema.numero ,
		linhaEstadosOperacaoInternasColuna1 : Esquema.numero ,
		linhaEstadosOperacaoInternasColuna2 : Esquema.numero ,
		linhaEstadosOperacaoInternasColuna3 : Esquema.numero ,
		linhaEstadosOperacaoInternasColuna4 : Esquema.numero ,
		linhaDosMunicipiosColuna1 : Esquema.numero ,
		linhaDosMunicipiosColuna2 : Esquema.numero ,
		linhaDosMunicipiosColuna3 : Esquema.numero ,
		linhaDosMunicipiosColuna4 : Esquema.numero ,
		linhaDosMunicipiosOperacaoExternasColuna1 : Esquema.numero ,
		linhaDosMunicipiosOperacaoExternasColuna2 : Esquema.numero ,
		linhaDosMunicipiosOperacaoExternasColuna3 : Esquema.numero ,
		linhaDosMunicipiosOperacaoExternasColuna4 : Esquema.numero ,
		linhaDosMunicipiosOperacaoInternasColuna1 : Esquema.numero ,
		linhaDosMunicipiosOperacaoInternasColuna2 : Esquema.numero ,
		linhaDosMunicipiosOperacaoInternasColuna3 : Esquema.numero ,
		linhaDosMunicipiosOperacaoInternasColuna4 : Esquema.numero ,
		linhaDasEntidadesColuna1 : Esquema.numero ,
		linhaDasEntidadesColuna2 : Esquema.numero ,
		linhaDasEntidadesColuna3 : Esquema.numero ,
		linhaDasEntidadesColuna4 : Esquema.numero ,
		linhaDasEntidadesOperacaoExternasColuna1 : Esquema.numero ,
		linhaDasEntidadesOperacaoExternasColuna2 : Esquema.numero ,
		linhaDasEntidadesOperacaoExternasColuna3 : Esquema.numero ,
		linhaDasEntidadesOperacaoExternasColuna4 : Esquema.numero ,
		linhaDasEntidadesOperacaoInternasColuna1 : Esquema.numero ,
		linhaDasEntidadesOperacaoInternasColuna2 : Esquema.numero ,
		linhaDasEntidadesOperacaoInternasColuna3 : Esquema.numero ,
		linhaDasEntidadesOperacaoInternasColuna4 : Esquema.numero ,
		linhaEmGarantiasFundosProgramasColuna1 : Esquema.numero ,
		linhaEmGarantiasFundosProgramasColuna2 : Esquema.numero ,
		linhaEmGarantiasFundosProgramasColuna3 : Esquema.numero ,
		linhaEmGarantiasFundosProgramasColuna4 : Esquema.numero ,
		linhaTotalContraGarantiasColuna1 : Esquema.numero ,
		linhaTotalContraGarantiasColuna2 : Esquema.numero ,
		linhaTotalContraGarantiasColuna3 : Esquema.numero ,
		linhaTotalContraGarantiasColuna4 : Esquema.numero 
	])),
   listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                      cpf: Esquema.caracter,
                                      funcao: Esquema.caracter,
                                      complemento: Esquema.caracter ])
];

def fonte = Dados.dinamico.v2.novo(esquema);

def listEntidades = Dados.contabilidade.v1.entidades.busca(campos : "id").collect{it}

/*PARAMETROS*/
codigoAssinatura = parametros?.assinatura?.valor?:null;
exercicio = parametros.exercicio.valor;
periodo = parametros.periodo.selecionado.valor;
numeroperiodo = parametros.numeroperiodo.valor;
consolidado = parametros.consolidado.selecionado.valor ;
valorRCL = parametros?.valorRCL?.valor?:null
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null;

//suspender "$periodo"

if(periodo == "quadrimestre"){
  numeroperiodo = numeroperiodo > 3 ? 3 : numeroperiodo;
  mes =  numeroperiodo * 4;
}else{
  numeroperiodo = numeroperiodo > 2 ? 2 : numeroperiodo;
  mes =  numeroperiodo * 6;
}

def componente = importar "componente_rgf_anexo3_2026"
componente = componente.AN3RGF(
	exercicio: exercicio, 
	consolidado: consolidado, 
	listaEntidade: listEntidades.id, 
	mes: mes,
	valorRCL : valorRCL,
	emissao : periodo ,
	periodo : Integer.valueOf(String.valueOf(numeroperiodo))
)

/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	
/* FIM DAS ASSINATURAS */

fonte.inserirLinha([
   exercicio: exercicio,
	periodo: periodo,
	numeroperiodo: numeroperiodo,
	quadroGarantias: componente.quadroGarantias,
	quadroContraGarantias: componente.quadroContraGarantias,
   listaAssinaturas: listaAssinaturas
]);

 retornar fonte;
