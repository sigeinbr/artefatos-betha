def meses = [:]
meses[1]  = "Janeiro"
meses[2]  = "Feveiro"
meses[3]  = "Março"
meses[4]  = "Abril"
meses[5]  = "Maio"
meses[6]  = "Junho"
meses[7]  = "Julho"
meses[8]  = "Agosto"
meses[9]  = "Setembro"
meses[10] = "Outubro"
meses[11] = "Novembro"
meses[12] = "Dezembro"

/*
* Paramêtros do Relatório
*/
def exercicio = parametros.exercicio.valor;
def poder = parametros.poder.selecionado.valor;
def entidadesLista = parametros.entidade?.valor?:nulo;
def emissao = parametros.emissao.selecionado.valor
def mesInicio = parametros?.mes_ini?.selecionado?.valor?:null
if(emissao == "NO" && !mesInicio){
    suspender("\n[ERRO] - Quando o argumento emissão for 'No período' \né necessário preencher o argumento 'Mês Início'!")
}else{
    if(emissao == "ATE" && mesInicio){
        suspender("\n[ERRO] - Quando o argumento emissão for 'Até o mês' \no argumento 'Mês Início' não deve ser preenchido!")
    }
}
def mes = parametros.mes.selecionado.valor // obrigaótio sempre tera informação.
if(mesInicio){
    if(Integer.valueOf(mesInicio) > Integer.valueOf(mes)){
        suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
    }
}
def valorRCLManual = parametros?.valorRCLManual?.valor?:nulo
def valorEmendasIndividuais = parametros?.valorEmendasIndividuais?.valor?:nulo
def valorEmendasBancada = parametros?.valorEmendasBancada?.valor?:nulo
def transfConsorcio = parametros.transfConsorcio.selecionado.valor
def assinatura = parametros.assinatura?.valor?:nulo
//detalhaMes = parametros.detalhaMes?.valor?:nulo;

def listaEntidade = [];
def listaAssinaturas = [];
// pré defininndo as entidades conforme os parâmetros
def fonteEntidades = Dados.suite.licenciamento.v1.entidades
def camposEntidades = "natureza.id,id"
def criterioEntidades = "";
def cabecalhoQuadroDespesa = "DESPESAS EXECUTADAS (Últimos 12 Meses)"
if(emissao == "NO") cabecalhoQuadroDespesa = "DESPESAS EXECUTADAS (${meses[Integer.valueOf(mesInicio)]}/$exercicio - ${meses[Integer.valueOf(mes)]}/$exercicio)" ; 

se(poder == "INDIVIDUAL"){
  criterioEntidades = "id in ($entidadesLista)"
}senao{
  criterioEntidades = "id > 0 ";
}

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  se(poder in ["EXECUTIVO","E-STN"] && e.natureza.id != 1066){
    listaEntidade << e.id
  } 
  se(poder in ["LEGISLATIVO","L-STN"] && e.natureza.id == 1066 ){
    listaEntidade << e.id
  } 
  se(poder in ["CONSOLIDADO","C-STN"]){
    listaEntidade << e.id
  }
  se(poder == "INDIVIDUAL"){
    listaEntidade << e.id
  }
  se(poder == "CONSORCIO"){
    listaEntidade << e.id
  }
}

/*IMPORTAÇÃO DE COMPONENTES*/
 componente = importar "componente_rgf_anexo1_2021"
//componente = importar "con_38413"
//Dadoscomponente = componente.listaDadosRelatorio(exercicio,mes,poder,listaEntidade,valorRCLManual,transfConsorcio,assinatura);
Dadoscomponente = componente.listaDadosRelatorio(
    exercicio: exercicio, 
    poder: poder, 
    listaEntidade: listaEntidade, 
    emissao : emissao,
    mesInicio : mesInicio,
    mes: mes, 
    valorRCLManual: valorRCLManual,
    valorEmendasIndividuais : valorEmendasIndividuais, 
    valorEmendasBancada : valorEmendasBancada, 
    transfConsorcio: transfConsorcio, 
    assinatura: assinatura
)

percorrer(Dadoscomponente){ Dadoscomponente ->
  
  mesano1 = Dadoscomponente.mesano1;
  mesano2  = Dadoscomponente.mesano2;
  mesano3  = Dadoscomponente.mesano3;
  mesano4  = Dadoscomponente.mesano4;
  mesano5  = Dadoscomponente.mesano5;
  mesano6  = Dadoscomponente.mesano6;
  mesano7  = Dadoscomponente.mesano7;
  mesano8  = Dadoscomponente.mesano8;
  mesano9  = Dadoscomponente.mesano9;
  mesano10 = Dadoscomponente.mesano10;
  mesano11 = Dadoscomponente.mesano11;
  mesano12 = Dadoscomponente.mesano12;
  listaRelatorio = Dadoscomponente.listaRelatorio;
  totalDespesaBrutaPessoal = Dadoscomponente.totalDespesaBrutaPessoal;
  totalPessoalAtivo = Dadoscomponente.totalPessoalAtivo; 
  totalPessoalAtivoVencimentos =  Dadoscomponente.totalPessoalAtivoVencimentos;
  totalPessoalAtivoObrigacoes = Dadoscomponente.totalPessoalAtivoObrigacoes;
  totalPessoalAtivoBeneficios = Dadoscomponente.totalPessoalAtivoBeneficios;
  totalPessoalInativo = Dadoscomponente.totalPessoalInativo; 
  totalPessoalInativoAposentadorias = Dadoscomponente.totalPessoalInativoAposentadorias;
  totalPessoalInativoPensoes = Dadoscomponente.totalPessoalInativoPensoes; 
  totalPessoalInativoOutrosBeneficiarios = Dadoscomponente.totalPessoalInativoOutrosBeneficiarios; 
  totalOutrasDespesasPessoalTerceirizacao = Dadoscomponente.totalOutrasDespesasPessoalTerceirizacao;
  totalDespesaPessoalNaoExecutadaOrcamentariamente = Dadoscomponente.totalDespesaPessoalNaoExecutadaOrcamentariamente;
  totalDespesaNaoComputadas = Dadoscomponente.totalDespesaNaoComputadas;
  totalIndenizacoesDemissaoVoluntaria = Dadoscomponente.totalIndenizacoesDemissaoVoluntaria;
  totalDecorrentesDecisaoJudicial = Dadoscomponente.totalDecorrentesDecisaoJudicial;
  totalDespesasExerciciosAnteriores = Dadoscomponente.totalDespesasExerciciosAnteriores;
  totalInativosPensionistasRecursoVinculado = Dadoscomponente.totalInativosPensionistasRecursoVinculado;
  totalDespesaLiquidaComPessoal = Dadoscomponente.totalDespesaLiquidaComPessoal;
  totalRecursosPropriosConsorcio = Dadoscomponente.totalRecursosPropriosConsorcio;
  totalGeralConsorcio = Dadoscomponente.totalGeralConsorcio;
  totalRecursosPropriosConsorcioRNP = Dadoscomponente.totalRecursosPropriosConsorcioRNP;
  totalGeralConsorcioRNP = Dadoscomponente.totalGeralConsorcioRNP;
  totalRCL = Dadoscomponente.totalRCL;
  totalRCLAjustada = Dadoscomponente.totalRCLAjustada;
  totalLimiteMaximo = Dadoscomponente.totalLimiteMaximo;
  totalLimiteAlerta = Dadoscomponente.totalLimiteAlerta;
  totalLimitePrudencial = Dadoscomponente.totalLimitePrudencial;
  percentualPrudencialImpresso = Dadoscomponente.percentualPrudencialImpresso; 
  percentualAlertaImpresso = Dadoscomponente.percentualAlertaImpresso ; 
  percentualMaximoImpresso = Dadoscomponente.percentualMaximoImpresso ;
  totalTransfObrigatoriaIndividuais = Dadoscomponente.totalTransfObrigatoriaIndividuais;
  totalTransfObrigatoriaBancada = Dadoscomponente.totalTransfObrigatoriaBancada;
  totalDespesaTotalPessoal = Dadoscomponente.totalDespesaTotalPessoal;
  percentualDespesaTotalPessoal = Dadoscomponente.percentualDespesaTotalPessoal;
  totalPessoalAtivoVencimentosRNP = Dadoscomponente.totalPessoalAtivoVencimentosRNP;
  totalPessoalAtivoObrigacoesRNP = Dadoscomponente.totalPessoalAtivoObrigacoesRNP;
  totalPessoalAtivoBeneficiosRNP = Dadoscomponente.totalPessoalAtivoBeneficiosRNP;
  totalPessoalInativoAposentadoriasRNP = Dadoscomponente.totalPessoalInativoAposentadoriasRNP;
  totalPessoalInativoPensoesRNP = Dadoscomponente.totalPessoalInativoPensoesRNP;
  totalPessoalInativoOutrosBeneficiariosRNP = Dadoscomponente.totalPessoalInativoOutrosBeneficiariosRNP;
  totalOutrasDespesasPessoalTerceirizacaoRNP = Dadoscomponente.totalOutrasDespesasPessoalTerceirizacaoRNP;
  totalIndenizacoesDemissaoVoluntariaRNP = Dadoscomponente.totalIndenizacoesDemissaoVoluntariaRNP;
  totalDecorrentesDecisaoJudicialRNP = Dadoscomponente.totalDecorrentesDecisaoJudicialRNP;
  despesasExerciciosAnterioresRNP = Dadoscomponente.despesasExerciciosAnterioresRNP;
  totalInativosPensionistasRecursoVinculadoRNP = Dadoscomponente.totalInativosPensionistasRecursoVinculadoRNP;
  totalPessoalAtivoRNP = Dadoscomponente.totalPessoalAtivoRNP;
  totalPessoalInativoRNP = Dadoscomponente.totalPessoalInativoRNP;
  totalDespesaBrutaPessoalRNP = Dadoscomponente.totalDespesaBrutaPessoalRNP;
  totalDespesaNaoComputadasRNP = Dadoscomponente.totalDespesaNaoComputadasRNP;
  totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP = Dadoscomponente.totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP;
  totalDespesaLiquidaComPessoalRNP = Dadoscomponente.totalDespesaLiquidaComPessoalRNP;
  listaAssinaturas = Dadoscomponente.listaAssinaturas;
  somaDespesaBruta = Dadoscomponente.somaDespesaBruta;
  somaPessoalAtivo = Dadoscomponente.somaPessoalAtivo;
  somaVencimentos = Dadoscomponente.somaVencimentos;
  somaObrigacoes = Dadoscomponente.somaObrigacoes;
  somaBeneficios = Dadoscomponente.somaBeneficios;
  somaPessoalInativo = Dadoscomponente.somaPessoalInativo;
  somaAposentadorias = Dadoscomponente.somaAposentadorias;
  somaPensoes = Dadoscomponente.somaPensoes;
  somaOutrosBeneficios = Dadoscomponente.somaOutrosBeneficios;
  somaOutrasDespesas = Dadoscomponente.somaOutrasDespesas;
  somaDespesasNaoExecutadas = Dadoscomponente.somaDespesasNaoExecutadas;
  somaDespesasNaoComputadas = Dadoscomponente.somaDespesasNaoComputadas;
  somaIndenizacoes = Dadoscomponente.somaIndenizacoes;
  somaDecisaoJudicial = Dadoscomponente.somaDecisaoJudicial;
  somaExerciciosAnteriores = Dadoscomponente.somaExerciciosAnteriores;
  somaInativosEPensionistas = Dadoscomponente.somaInativosEPensionistas;
  somaDespesaLiquida = Dadoscomponente.somaDespesaLiquida;
  somaRecursosPropriosConsorcio = Dadoscomponente.somaRecursosPropriosConsorcio;
  somaTotalGeral = Dadoscomponente.somaTotalGeral;
  valorTotalTransferido = Dadoscomponente.valorTotalTransferido;
  valorTotalExecutado = Dadoscomponente.valorTotalExecutado;
  listaEntes = Dadoscomponente.listaEntes;
}

// Esquema
camposDinamicos = [ 
  mesano1  : Esquema.caracter,
  mesano2  : Esquema.caracter,
  mesano3  : Esquema.caracter,
  mesano4  : Esquema.caracter,
  mesano5  : Esquema.caracter,
  mesano6  : Esquema.caracter,
  mesano7  : Esquema.caracter,
  mesano8  : Esquema.caracter,
  mesano9  : Esquema.caracter,
  mesano10 : Esquema.caracter,
  mesano11 : Esquema.caracter,
  mesano12 : Esquema.caracter,
  listaRelatorio : Esquema.lista(Esquema.objeto([ despesaBrutaPessoal : Esquema.numero,
                                                  pessoalAtivo : Esquema.numero ,
                                                  pessoalAtivoVencimentos: Esquema.numero,
                                                  pessoalAtivoObrigacoes  : Esquema.numero,
                                                  pessoalAtivoBeneficios  : Esquema.numero,
                                                  pessoalInativo : Esquema.numero,
                                                  pessoalInativoAposentadorias  : Esquema.numero,  
                                                  pessoalInativoPensoes : Esquema.numero, 
                                                  pessoalInativoOutrosBeneficiarios  : Esquema.numero, 
                                                  outrasDespesasPessoalTerceirizacao : Esquema.numero,
                                                  despesaPessoalNaoExecutadaOrcamentariamente : Esquema.numero,
                                                  despesaNaoComputadas : Esquema.numero,
                                                  indenizacoesDemissaoVoluntaria : Esquema.numero ,
                                                  decorrentesDecisaoJudicial : Esquema.numero ,
                                                  despesasExerciciosAnteriores : Esquema.numero ,
                                                  inativosPensionistasRecursoVinculado : Esquema.numero ,
                                                  despesaLiquidaComPessoal : Esquema.numero,
                                                  valorReceitaCorrenteLiquida : Esquema.numero,
      						  					  valorRCLTotalAjustada: Esquema.numero,
                                                  despesaComPessoalRecursosProprios : Esquema.numero,
                                                  despesaTotalComPessoal: Esquema.numero ])),  
  totalDespesaBrutaPessoal : Esquema.numero,
  totalPessoalAtivo : Esquema.numero, 
  totalPessoalAtivoVencimentos :  Esquema.numero,
  totalPessoalAtivoObrigacoes : Esquema.numero,
  totalPessoalAtivoBeneficios : Esquema.numero,
  totalPessoalInativo : Esquema.numero, 
  totalPessoalInativoAposentadorias : Esquema.numero,
  totalPessoalInativoPensoes : Esquema.numero, 
  totalPessoalInativoOutrosBeneficiarios : Esquema.numero, 
  totalOutrasDespesasPessoalTerceirizacao : Esquema.numero,
  totalDespesaNaoComputadas : Esquema.numero,
  totalDespesaPessoalNaoExecutadaOrcamentariamente : Esquema.numero,
  totalIndenizacoesDemissaoVoluntaria : Esquema.numero,
  totalDecorrentesDecisaoJudicial : Esquema.numero,
  totalDespesasExerciciosAnteriores : Esquema.numero,
  totalInativosPensionistasRecursoVinculado : Esquema.numero,
  totalDespesaLiquidaComPessoal : Esquema.numero,
  //
  totalRecursosPropriosConsorcio: Esquema.numero,
  totalGeralConsorcio: Esquema.numero,
  totalRecursosPropriosConsorcioRNP: Esquema.numero,
  totalGeralConsorcioRNP: Esquema.numero,
  totalRCL : Esquema.numero,
  totalRCLAjustada: Esquema.numero,  
  totalLimiteMaximo : Esquema.numero,
  totalLimiteAlerta : Esquema.numero,
  totalLimitePrudencial : Esquema.numero,
  percentualMaximoImpresso : Esquema.caracter,
  percentualAlertaImpresso : Esquema.caracter,
  percentualPrudencialImpresso : Esquema.caracter,
  totalTransfObrigatoriaIndividuais : Esquema.numero,
  totalTransfObrigatoriaBancada : Esquema.numero,
  totalDespesaTotalPessoal : Esquema.numero,
  percentualDespesaTotalPessoal : Esquema.caracter,
  totalPessoalAtivoVencimentosRNP: Esquema.numero,
  totalPessoalAtivoObrigacoesRNP: Esquema.numero,
  totalPessoalAtivoBeneficiosRNP: Esquema.numero,
  totalPessoalInativoAposentadoriasRNP: Esquema.numero,
  totalPessoalInativoPensoesRNP: Esquema.numero,
  totalPessoalInativoOutrosBeneficiariosRNP: Esquema.numero,
  totalOutrasDespesasPessoalTerceirizacaoRNP: Esquema.numero,
  totalIndenizacoesDemissaoVoluntariaRNP: Esquema.numero,
  totalDecorrentesDecisaoJudicialRNP: Esquema.numero,
  despesasExerciciosAnterioresRNP: Esquema.numero,
  totalInativosPensionistasRecursoVinculadoRNP: Esquema.numero,
  totalPessoalAtivoRNP: Esquema.numero,
  totalPessoalInativoRNP: Esquema.numero,
  totalDespesaBrutaPessoalRNP: Esquema.numero,
  totalDespesaNaoComputadasRNP: Esquema.numero,  
  totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP : Esquema.numero,  
  totalDespesaLiquidaComPessoalRNP: Esquema.numero,
  ehConsorcio: Esquema.caracter,
  somaDespesaBruta: Esquema.numero,
  somaPessoalAtivo: Esquema.numero,
  somaVencimentos: Esquema.numero,
  somaObrigacoes: Esquema.numero,
  somaBeneficios: Esquema.numero,
  somaPessoalInativo: Esquema.numero,
  somaAposentadorias: Esquema.numero,
  somaPensoes: Esquema.numero,
  somaOutrosBeneficios: Esquema.numero,
  somaOutrasDespesas: Esquema.numero,
  somaDespesasNaoExecutadas: Esquema.numero,
  somaDespesasNaoComputadas: Esquema.numero,
  somaIndenizacoes: Esquema.numero,
  somaDecisaoJudicial: Esquema.numero,
  somaExerciciosAnteriores: Esquema.numero,
  somaInativosEPensionistas: Esquema.numero,
  somaDespesaLiquida: Esquema.numero,
  somaRecursosPropriosConsorcio: Esquema.numero,
  somaTotalGeral: Esquema.numero,
  valorTotalTransferido: Esquema.numero,
  valorTotalExecutado: Esquema.numero,
  listaEntes: Esquema.objeto([ nomeCredor: Esquema.caracter,
                               valorTransferidoPorContrato: Esquema.numero,
                               valorExecutado: Esquema.numero ]),
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ]),
  cabecalhoQuadroDespesa : Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(camposDinamicos);  

if(poder == "CONSORCIO"){
  ehConsorcio = "true";
}else{
  ehConsorcio = "false";
}

def report = [
  mesano1  : mesano1,
  mesano2  : mesano2,
  mesano3  : mesano3,
  mesano4  : mesano4,
  mesano5  : mesano5,
  mesano6  : mesano6,
  mesano7  : mesano7,
  mesano8  : mesano8,
  mesano9  : mesano9,
  mesano10 : mesano10,
  mesano11 : mesano11,
  mesano12 : mesano12,
  listaRelatorio : listaRelatorio,
  totalDespesaBrutaPessoal : totalDespesaBrutaPessoal,
  totalPessoalAtivo : totalPessoalAtivo, 
  totalPessoalAtivoVencimentos :  totalPessoalAtivoVencimentos,
  totalPessoalAtivoObrigacoes : totalPessoalAtivoObrigacoes,
  totalPessoalAtivoBeneficios : totalPessoalAtivoBeneficios,
  totalPessoalInativo : totalPessoalInativo, 
  totalPessoalInativoAposentadorias : totalPessoalInativoAposentadorias,
  totalPessoalInativoPensoes : totalPessoalInativoPensoes, 
  totalPessoalInativoOutrosBeneficiarios : totalPessoalInativoOutrosBeneficiarios, 
  totalOutrasDespesasPessoalTerceirizacao : totalOutrasDespesasPessoalTerceirizacao,
  totalDespesaPessoalNaoExecutadaOrcamentariamente : totalDespesaPessoalNaoExecutadaOrcamentariamente,
  totalDespesaNaoComputadas : totalDespesaNaoComputadas,
  totalIndenizacoesDemissaoVoluntaria : totalIndenizacoesDemissaoVoluntaria,
  totalDecorrentesDecisaoJudicial : totalDecorrentesDecisaoJudicial,
  totalDespesasExerciciosAnteriores : totalDespesasExerciciosAnteriores,
  totalInativosPensionistasRecursoVinculado : totalInativosPensionistasRecursoVinculado,
  totalDespesaLiquidaComPessoal : totalDespesaLiquidaComPessoal,
  //
  totalRecursosPropriosConsorcio: totalRecursosPropriosConsorcio,
  totalGeralConsorcio: totalGeralConsorcio,
  totalRecursosPropriosConsorcioRNP: totalRecursosPropriosConsorcioRNP,
  totalGeralConsorcioRNP: totalGeralConsorcioRNP,
  totalRCL : totalRCL,
  totalRCLAjustada: totalRCLAjustada,
  totalLimiteMaximo : totalLimiteMaximo,
  totalLimiteAlerta : totalLimiteAlerta,
  totalLimitePrudencial : totalLimitePrudencial,
  percentualPrudencialImpresso : percentualPrudencialImpresso, 
  percentualAlertaImpresso : percentualAlertaImpresso , 
  percentualMaximoImpresso : percentualMaximoImpresso ,
  totalTransfObrigatoriaIndividuais : totalTransfObrigatoriaIndividuais,
  totalTransfObrigatoriaBancada : totalTransfObrigatoriaBancada,
  totalDespesaTotalPessoal : totalDespesaTotalPessoal,
  percentualDespesaTotalPessoal : percentualDespesaTotalPessoal,
  totalPessoalAtivoVencimentosRNP: totalPessoalAtivoVencimentosRNP,
  totalPessoalAtivoObrigacoesRNP: totalPessoalAtivoObrigacoesRNP,
  totalPessoalAtivoBeneficiosRNP: totalPessoalAtivoBeneficiosRNP,
  totalPessoalInativoAposentadoriasRNP:totalPessoalInativoAposentadoriasRNP,
  totalPessoalInativoPensoesRNP: totalPessoalInativoPensoesRNP,
  totalPessoalInativoOutrosBeneficiariosRNP: totalPessoalInativoOutrosBeneficiariosRNP,
  totalOutrasDespesasPessoalTerceirizacaoRNP: totalOutrasDespesasPessoalTerceirizacaoRNP,
  totalIndenizacoesDemissaoVoluntariaRNP: totalIndenizacoesDemissaoVoluntariaRNP,
  totalDecorrentesDecisaoJudicialRNP: totalDecorrentesDecisaoJudicialRNP,
  despesasExerciciosAnterioresRNP: despesasExerciciosAnterioresRNP,
  totalInativosPensionistasRecursoVinculadoRNP: totalInativosPensionistasRecursoVinculadoRNP,
  totalPessoalAtivoRNP: totalPessoalAtivoRNP,
  totalPessoalInativoRNP: totalPessoalInativoRNP,
  totalDespesaBrutaPessoalRNP: totalDespesaBrutaPessoalRNP,
  totalDespesaNaoComputadasRNP: totalDespesaNaoComputadasRNP,
  totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP : totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP,
  totalDespesaLiquidaComPessoalRNP: totalDespesaLiquidaComPessoalRNP,
  listaAssinaturas: listaAssinaturas,
  ehConsorcio: ehConsorcio,
  cabecalhoQuadroDespesa : cabecalhoQuadroDespesa,
  somaDespesaBruta: somaDespesaBruta,
  somaPessoalAtivo: somaPessoalAtivo,
  somaVencimentos: somaVencimentos,
  somaObrigacoes: somaObrigacoes,
  somaBeneficios: somaBeneficios,
  somaPessoalInativo: somaPessoalInativo,
  somaAposentadorias: somaAposentadorias,
  somaPensoes: somaPensoes,
  somaOutrosBeneficios: somaOutrosBeneficios,
  somaOutrasDespesas: somaOutrasDespesas,
  somaDespesasNaoExecutadas: somaDespesasNaoExecutadas,
  somaDespesasNaoComputadas: somaDespesasNaoComputadas,
  somaIndenizacoes: somaIndenizacoes,
  somaDecisaoJudicial: somaDecisaoJudicial,
  somaExerciciosAnteriores: somaExerciciosAnteriores,
  somaInativosEPensionistas: somaInativosEPensionistas,
  somaDespesaLiquida: somaDespesaLiquida,
  somaRecursosPropriosConsorcio: somaRecursosPropriosConsorcio,
  valorTotalTransferido: valorTotalTransferido,
  valorTotalExecutado: valorTotalExecutado,
  somaTotalGeral: somaTotalGeral,
  listaEntes: listaEntes
]
fonte.inserirLinha(report);

imprimir "Retornar Fonte Dinamica : ${JSON.escrever(report)}"

retornar fonte;

