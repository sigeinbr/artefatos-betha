utilitarios = importar "utilitarios_contabil_cloud";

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

def exercicio = parametros.exercicio.valor;
def poder = parametros.poder.selecionado.valor;
def entidadesLista = parametros.entidade?.valor?:nulo;
def emissao = parametros.emissao.selecionado.valor
def mesInicio = parametros?.mes_ini?.selecionado?.valor?:null
def mes = parametros.mes.selecionado.valor;
def valorRCLManual = parametros?.valorRCLManual?.valor?:nulo;
def valorEmendasIndividuais = parametros?.valorEmendasIndividuais?.valor?:nulo;
def valorEmendasBancada = parametros?.valorEmendasBancada?.valor?:nulo;
def transfConsorcio = parametros.transfConsorcio.selecionado.valor;
def assinatura = parametros.assinatura?.valor?:nulo;
def detalhaMes = parametros.detalhaMes?.selecionado.valor?:nulo;
def ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null; 

if(mesInicio && Integer.valueOf(mesInicio) > Integer.valueOf(mes)){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
}

if(poder == "INDIVIDUAL" && !entidadesLista){
  suspender("\n[ERRO] - O argumento 'Entidades' deve ser informado, \nquando o argumento 'Poder' for \"Individual\"!")
}

def cabecalhoQuadroDespesa = "DESPESAS EXECUTADAS (Últimos 12 Meses)"
periodoCabecalho = "";
if(emissao == "NO"){
  def descMesInicio = mesInicio ? meses[Integer.valueOf(mesInicio)] : "";
  def descMesFim = mes ? meses[Integer.valueOf(mes)] : "";
  cabecalhoQuadroDespesa = "DESPESAS EXECUTADAS (${descMesInicio}/$exercicio - ${descMesFim}/$exercicio)";
  periodoCabecalho = "(${descMesInicio.toUpperCase()}/$exercicio - ${descMesFim.toUpperCase()}/$exercicio)";
}

//? @CON-133046: Criação de regra, para considerar rpps, no poder individual (PM/CM)
def encontrouPoder = false;

def listaEntidade = [];
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

def fonteEntidades = Dados.suite.licenciamento.v1.entidades;
def camposEntidades = "id, nome, rpps, natureza.id";
def criterioEntidades = "";

se(poder == "INDIVIDUAL"){
  criterioEntidades = "id in ($entidadesLista)"
}senao{
  criterioEntidades = "id > 0 ";
}

percorrer(fonteEntidades.busca(campos:camposEntidades, criterio: criterioEntidades)){ e ->
  se(poder in ["EXECUTIVO","E-STN"] && e.natureza.id != 1066){
    listaEntidade << e.id
  }
  se(poder in ["LEGISLATIVO","L-STN"] && (e.natureza.id == 1066 || e.rpps)){
    listaEntidade << e.id
  }
  se(poder in ["LEGISLATIVO","L-STN"] && e.natureza.id != 1066 && e.rpps == false){
    listaEntidade << 0
  }
  se(poder in ["CONSOLIDADO","C-STN"]){
    listaEntidade << e.id
  }
  se(poder == "INDIVIDUAL"){
    listaEntidade << e.id

    idPM = utilitarios.encontraPrefeitura(e.nome);
    idCM = utilitarios.encontraCamara(e.nome);

    if(idPM in entidadesLista || idCM in entidadesLista) {
      encontrouPoder = true;
    }

  }
  se(poder == "CONSORCIO"){
    listaEntidade << e.id
  }
}


//? @CON-133046: Criação de regra, para considerar rpps, no poder individual (PM/CM)
if(poder in ["INDIVIDUAL"] && encontrouPoder) {
  percorrer(fonteEntidades.busca(campos: camposEntidades, criterio: "id > 0 ")){ e ->    
    if(e.rpps == true){
      listaEntidade << e.id
    }
  }
}


if(listaEntidade.unique() == [0]){
  suspender("\nA entidade selecionada não possui Natureza jurídica '1066'")
}

if(emissao == "NO" && !mesInicio){
  suspender("\n[ERRO] - Quando o argumento emissão for 'No período' \né necessário preencher o argumento 'Mês Início'!")
}else if(emissao == "ATE" && mesInicio){
  suspender("\n[ERRO] - Quando o argumento emissão for 'Até o mês' \no argumento 'Mês Início' não deve ser preenchido!")
}

/*IMPORTAÇÃO DE COMPONENTES*/
componente = null;
if(poder == "CONSORCIO"){
  componente = importar "componente_rgf_anexo1_consorcio_2026";
}else{
  componente = importar "componente_rgf_anexo1_2026";
}

Dadoscomponente = componente.listaDadosRelatorio(
  exercicio: exercicio,
  poder: poder,
  listaEntidade: listaEntidade,
  emissao: emissao,
  mesInicio: mesInicio,
  mes: mes,
  valorRCLManual: valorRCLManual,
  valorEmendasIndividuais: valorEmendasIndividuais,
  valorEmendasBancada: valorEmendasBancada,
  transfConsorcio: transfConsorcio,
  assinatura: assinatura
)

percorrer(Dadoscomponente){ Dadoscomponente ->
  mesano1 = Dadoscomponente.mesano1;
  mesano2 = Dadoscomponente.mesano2;
  mesano3 = Dadoscomponente.mesano3;
  mesano4 = Dadoscomponente.mesano4;
  mesano5 = Dadoscomponente.mesano5;
  mesano6 = Dadoscomponente.mesano6;
  mesano7 = Dadoscomponente.mesano7;
  mesano8 = Dadoscomponente.mesano8;
  mesano9 = Dadoscomponente.mesano9;
  mesano10 = Dadoscomponente.mesano10;
  mesano11 = Dadoscomponente.mesano11;
  mesano12 = Dadoscomponente.mesano12;
  listaRelatorio = Dadoscomponente.listaRelatorio;
  totalDespesaBrutaPessoal = Dadoscomponente.totalDespesaBrutaPessoal;
  totalPessoalAtivo = Dadoscomponente.totalPessoalAtivo; 
  totalPessoalAtivoVencimentos =  Dadoscomponente.totalPessoalAtivoVencimentos;
  totalPessoalAtivoObrigacoes = Dadoscomponente.totalPessoalAtivoObrigacoes;
  totalPessoalInativo = Dadoscomponente.totalPessoalInativo; 
  totalPessoalInativoAposentadorias = Dadoscomponente.totalPessoalInativoAposentadorias;
  totalPessoalInativoPensoes = Dadoscomponente.totalPessoalInativoPensoes; 
  totalOutrasDespesasPessoalTerceirizacao = Dadoscomponente.totalOutrasDespesasPessoalTerceirizacao;
  totalOutrasDespesasPessoalTerceirizacaoExceto34 = Dadoscomponente.totalOutrasDespesasPessoalTerceirizacaoExceto34;
  totalDespesaPessoalNaoExecutadaOrcamentariamente = Dadoscomponente.totalDespesaPessoalNaoExecutadaOrcamentariamente;
  totalDespesaNaoComputadas = Dadoscomponente.totalDespesaNaoComputadas;
  totalIndenizacoesDemissaoVoluntaria = Dadoscomponente.totalIndenizacoesDemissaoVoluntaria;
  totalDecorrentesDecisaoJudicial = Dadoscomponente.totalDecorrentesDecisaoJudicial;
  totalDespesasExerciciosAnteriores = Dadoscomponente.totalDespesasExerciciosAnteriores;
  totaloutrasDeducoes = Dadoscomponente.totaloutrasDeducoes;
  totalInativosPensionistasRecursoVinculado = Dadoscomponente.totalInativosPensionistasRecursoVinculado;
  totalDespesasVantagensAgentes = Dadoscomponente.totalDespesasVantagensAgentes;
  totalDespesasPisoEnfermagem = Dadoscomponente.totalDespesasPisoEnfermagem;
  totalPensionistas = Dadoscomponente.totalPensionistas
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
  totalRecursosAgentesComunitarios = Dadoscomponente.totalRecursosAgentesComunitarios;
  totalDespesaTotalPessoal = Dadoscomponente.totalDespesaTotalPessoal;
  percentualDespesaTotalPessoal = Dadoscomponente.percentualDespesaTotalPessoal;
  totalPessoalAtivoVencimentosRNP = Dadoscomponente.totalPessoalAtivoVencimentosRNP;
  totalPessoalAtivoObrigacoesRNP = Dadoscomponente.totalPessoalAtivoObrigacoesRNP;
  totalPessoalInativoAposentadoriasRNP = Dadoscomponente.totalPessoalInativoAposentadoriasRNP;
  totalPessoalInativoPensoesRNP = Dadoscomponente.totalPessoalInativoPensoesRNP;
  totalOutrasDespesasPessoalTerceirizacaoRNP = Dadoscomponente.totalOutrasDespesasPessoalTerceirizacaoRNP;
  totalOutrasDespesasPessoalTerceirizacaoExceto34RNP = Dadoscomponente.totalOutrasDespesasPessoalTerceirizacaoExceto34RNP;
  totalIndenizacoesDemissaoVoluntariaRNP = Dadoscomponente.totalIndenizacoesDemissaoVoluntariaRNP;
  totalDecorrentesDecisaoJudicialRNP = Dadoscomponente.totalDecorrentesDecisaoJudicialRNP;
  despesasExerciciosAnterioresRNP = Dadoscomponente.despesasExerciciosAnterioresRNP;
  totalInativosPensionistasRecursoVinculadoRNP = Dadoscomponente.totalInativosPensionistasRecursoVinculadoRNP;
  totalDespesasVantagensAgentesRNP = Dadoscomponente.totalDespesasVantagensAgentesRNP;
  totalDespesasPisoEnfermagemRNP = Dadoscomponente.totalDespesasPisoEnfermagemRNP;
  totalPensionistasRNP = Dadoscomponente.totalPensionistasRNP
  totalPessoalAtivoRNP = Dadoscomponente.totalPessoalAtivoRNP;
  totalPessoalInativoRNP = Dadoscomponente.totalPessoalInativoRNP;
  totalDespesaBrutaPessoalRNP = Dadoscomponente.totalDespesaBrutaPessoalRNP;
  totalDespesaNaoComputadasRNP = Dadoscomponente.totalDespesaNaoComputadasRNP;
  totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP = Dadoscomponente.totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP;
  totalDespesaLiquidaComPessoalRNP = Dadoscomponente.totalDespesaLiquidaComPessoalRNP;  
  somaDespesaBruta = Dadoscomponente.somaDespesaBruta;
  somaPessoalAtivo = Dadoscomponente.somaPessoalAtivo;
  somaVencimentos = Dadoscomponente.somaVencimentos;
  somaObrigacoes = Dadoscomponente.somaObrigacoes;
  somaPessoalInativo = Dadoscomponente.somaPessoalInativo;
  somaAposentadorias = Dadoscomponente.somaAposentadorias;
  somaPensoes = Dadoscomponente.somaPensoes;
  somaOutrasDespesas = Dadoscomponente.somaOutrasDespesas;
  somaOutrasDespesasExceto34 = Dadoscomponente.somaOutrasDespesasExceto34;
  somaDespesasNaoExecutadas = Dadoscomponente.somaDespesasNaoExecutadas;
  somaDespesasNaoComputadas = Dadoscomponente.somaDespesasNaoComputadas;
  somaIndenizacoes = Dadoscomponente.somaIndenizacoes;
  somaDecisaoJudicial = Dadoscomponente.somaDecisaoJudicial;
  somaExerciciosAnteriores = Dadoscomponente.somaExerciciosAnteriores;
  somaInativosEPensionistas = Dadoscomponente.somaInativosEPensionistas;
  somaDespesasVantagensAgentes = Dadoscomponente.somaDespesasVantagensAgentes;
  somaDespesasPisoEnfermagem = Dadoscomponente.somaDespesasPisoEnfermagem;
  somaPensionistas = Dadoscomponente.somaPensionistas;
  somaDespesaLiquida = Dadoscomponente.somaDespesaLiquida;
  somaRecursosPropriosConsorcio = Dadoscomponente.somaRecursosPropriosConsorcio;
  somaTotalGeral = Dadoscomponente.somaTotalGeral;
  valorTotalTransferido = Dadoscomponente.valorTotalTransferido;
  valorTotalExecutado = Dadoscomponente.valorTotalExecutado;
  listaEntesConsorciados = Dadoscomponente.listaEntesConsorciados;
  listaConsorcios = Dadoscomponente.listaConsorcios;
}

camposDinamicos = [ 
  mesano1: Esquema.caracter,
  mesano2: Esquema.caracter,
  mesano3: Esquema.caracter,
  mesano4: Esquema.caracter,
  mesano5: Esquema.caracter,
  mesano6: Esquema.caracter,
  mesano7: Esquema.caracter,
  mesano8: Esquema.caracter,
  mesano9: Esquema.caracter,
  mesano10: Esquema.caracter,
  mesano11: Esquema.caracter,
  mesano12: Esquema.caracter, 
  totalDespesaBrutaPessoal: Esquema.numero,
  totalPessoalAtivo: Esquema.numero, 
  totalPessoalAtivoVencimentos:  Esquema.numero,
  totalPessoalAtivoObrigacoes: Esquema.numero,
  totalPessoalInativo: Esquema.numero, 
  totalPessoalInativoAposentadorias: Esquema.numero,
  totalPessoalInativoPensoes: Esquema.numero, 
  totalOutrasDespesasPessoalTerceirizacao: Esquema.numero,
  totalOutrasDespesasPessoalTerceirizacaoExceto34: Esquema.numero,
  totalDespesaNaoComputadas: Esquema.numero,
  totalDespesaPessoalNaoExecutadaOrcamentariamente: Esquema.numero,
  totalIndenizacoesDemissaoVoluntaria: Esquema.numero,
  totalDecorrentesDecisaoJudicial: Esquema.numero,
  totalDespesasExerciciosAnteriores: Esquema.numero,
  totaloutrasDeducoes: Esquema.numero,
  totalInativosPensionistasRecursoVinculado: Esquema.numero,
  totalDespesasVantagensAgentes: Esquema.numero,
  totalDespesasPisoEnfermagem: Esquema.numero,
  totalPensionistas: Esquema.numero,
  totalDespesaLiquidaComPessoal: Esquema.numero,
  totalRecursosPropriosConsorcio: Esquema.numero,
  totalGeralConsorcio: Esquema.numero,
  totalRecursosPropriosConsorcioRNP: Esquema.numero,
  totalGeralConsorcioRNP: Esquema.numero,
  totalRCL: Esquema.numero,
  totalRCLAjustada: Esquema.numero,  
  totalLimiteMaximo: Esquema.numero,
  totalLimiteAlerta: Esquema.numero,
  totalLimitePrudencial: Esquema.numero,
  percentualMaximoImpresso: Esquema.caracter,
  percentualAlertaImpresso: Esquema.caracter,
  percentualPrudencialImpresso: Esquema.caracter,
  totalTransfObrigatoriaIndividuais: Esquema.numero,
  totalTransfObrigatoriaBancada: Esquema.numero,
  totalRecursosAgentesComunitarios: Esquema.numero,
  totalDespesaTotalPessoal: Esquema.numero,
  percentualDespesaTotalPessoal: Esquema.caracter,
  totalPessoalAtivoVencimentosRNP: Esquema.numero,
  totalPessoalAtivoObrigacoesRNP: Esquema.numero,
  totalPessoalInativoAposentadoriasRNP: Esquema.numero,
  totalPessoalInativoPensoesRNP: Esquema.numero,
  totalOutrasDespesasPessoalTerceirizacaoRNP: Esquema.numero,
  totalOutrasDespesasPessoalTerceirizacaoExceto34RNP: Esquema.numero,
  totalIndenizacoesDemissaoVoluntariaRNP: Esquema.numero,
  totalDespesasVantagensAgentesRNP: Esquema.numero,
  totalDespesasPisoEnfermagemRNP: Esquema.numero,
  totalPensionistasRNP: Esquema.numero,
  totalDecorrentesDecisaoJudicialRNP: Esquema.numero,
  despesasExerciciosAnterioresRNP: Esquema.numero,
  totalInativosPensionistasRecursoVinculadoRNP: Esquema.numero,
  totalPessoalAtivoRNP: Esquema.numero,
  totalPessoalInativoRNP: Esquema.numero,
  totalDespesaBrutaPessoalRNP: Esquema.numero,
  totalDespesaNaoComputadasRNP: Esquema.numero,  
  totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP: Esquema.numero,  
  totalDespesaLiquidaComPessoalRNP: Esquema.numero,
  ehConsorcio: Esquema.caracter,
  somaDespesaBruta: Esquema.numero,
  somaPessoalAtivo: Esquema.numero,
  somaVencimentos: Esquema.numero,
  somaObrigacoes: Esquema.numero,
  somaPessoalInativo: Esquema.numero,
  somaAposentadorias: Esquema.numero,
  somaPensoes: Esquema.numero,
  somaOutrasDespesas: Esquema.numero,
  somaOutrasDespesasExceto34: Esquema.numero,
  somaDespesasNaoExecutadas: Esquema.numero,
  somaDespesasNaoComputadas: Esquema.numero,
  somaIndenizacoes: Esquema.numero,
  somaDecisaoJudicial: Esquema.numero,
  somaExerciciosAnteriores: Esquema.numero,
  somaInativosEPensionistas: Esquema.numero,
  somaDespesasVantagensAgentes: Esquema.numero,
  somaDespesasPisoEnfermagem: Esquema.numero,
  somaPensionistas: Esquema.numero,
  somaDespesaLiquida: Esquema.numero,
  somaRecursosPropriosConsorcio: Esquema.numero,
  somaTotalGeral: Esquema.numero,
  valorTotalTransferido: Esquema.numero,
  valorTotalExecutado: Esquema.numero,
  listaRelatorio: Esquema.lista(Esquema.objeto([ despesaBrutaPessoal: Esquema.numero,
                                                 pessoalAtivo: Esquema.numero,
                                                 pessoalAtivoVencimentos: Esquema.numero,
                                                 pessoalAtivoObrigacoes: Esquema.numero,
                                                 pessoalAtivoBeneficios: Esquema.numero,
                                                 pessoalInativo: Esquema.numero,
                                                 pessoalInativoAposentadorias: Esquema.numero,  
                                                 pessoalInativoPensoes: Esquema.numero, 
                                                 pessoalInativoOutrosBeneficiarios: Esquema.numero, 
                                                 outrasDespesasPessoalTerceirizacao: Esquema.numero,
                                                 outrasDespesasPessoalTerceirizacaoExceto34: Esquema.numero,
                                                 despesaPessoalNaoExecutadaOrcamentariamente: Esquema.numero,
                                                 despesaNaoComputadas: Esquema.numero,
                                                 indenizacoesDemissaoVoluntaria: Esquema.numero,
                                                 decorrentesDecisaoJudicial: Esquema.numero,
                                                 despesasExerciciosAnteriores: Esquema.numero,
                                                 outrasDeducoes: Esquema.numero,
                                                 inativosPensionistasRecursoVinculado: Esquema.numero,
                                                 despesasVantagensAgentes: Esquema.numero,
                                                 despesasPisoEnfermagem: Esquema.numero,
                                                 pensionistas: Esquema.numero,
                                                 despesaLiquidaComPessoal: Esquema.numero,
                                                 valorReceitaCorrenteLiquida: Esquema.numero,
      						                     valorRCLTotalAjustada: Esquema.numero,
                                                 despesaComPessoalRecursosProprios: Esquema.numero,
                                                 despesaTotalComPessoal: Esquema.numero ])), 
  listaEntesConsorciados: Esquema.objeto([ nomeCredor: Esquema.caracter,
                                           valorTransferidoPorContrato: Esquema.numero,
                                           valorExecutado: Esquema.numero ]),
  listaConsorcios: Esquema.objeto([ nomeCredor: Esquema.caracter,
                                    pessoalAtivoTransferidoConsorcio: Esquema.numero,
                                    pessoalAtivoLiqConsorcio: Esquema.numero,
                                    pessoalAtivoRNPConsorcio: Esquema.numero,
                                    pessoalAtivoTotalConsorcio: Esquema.numero,
                                    outrasDespesasTransferidoConsorcio: Esquema.numero,
                                    outrasDespesasLiqConsorcio: Esquema.numero,
                                    outrasDespesasRNPConsorcio: Esquema.numero,
                                    outrasDespesasTotalConsorcio: Esquema.numero,
                                    despesaNaoExecutadaTransferidoConsorcio: Esquema.numero,
                                    despesaNaoExecutadaLiqConsorcio: Esquema.numero,
                                    despesaNaoExecutadaRNPConsorcio: Esquema.numero,
                                    despesaNaoExecutadaTotalConsorcio: Esquema.numero,
                                    indenizacoesTransferidoConsorcio: Esquema.numero,
                                    indenizacoesLiqConsorcio: Esquema.numero,
                                    indenizacoesRNPConsorcio: Esquema.numero,
                                    indenizacoesTotalConsorcio: Esquema.numero,
                                    decisaoJudicialTransferidoConsorcio: Esquema.numero,
                                    decisaoJudicialLiqConsorcio: Esquema.numero,
                                    decisaoJudicialRNPConsorcio: Esquema.numero,
                                    decisaoJudicialTotalConsorcio: Esquema.numero,
                                    exerciciosAnterioresTransferidoConsorcio: Esquema.numero,
                                    exerciciosAnterioresLiqConsorcio: Esquema.numero,
                                    exerciciosAnterioresRNPConsorcio: Esquema.numero,
                                    exerciciosAnterioresTotalConsorcio: Esquema.numero,
                                    totalDespesaBrutaTransferidoConsorcio: Esquema.numero,
                                    totalDespesaBrutaLiqConsorcio: Esquema.numero,
                                    totalDespesaBrutaRNPConsorcio: Esquema.numero,
                                    totalGeralDespesaBrutaConsorcio: Esquema.numero,
                                    totalDespesaNaoCompTransferidoConsorcio: Esquema.numero,
                                    totalDespesaNaoCompLiqConsorcio: Esquema.numero,
                                    totalDespesaNaoCompRNPConsorcio: Esquema.numero,
                                    totalGeralDespesaNaoCompConsorcio: Esquema.numero,
                                    despesaTotalComPessoalTransferidoConsorcio: Esquema.numero,
                                    despesaTotalComPessoalLiqConsorcio: Esquema.numero,
                                    despesaTotalComPessoalRNPConsorcio: Esquema.numero,
                                    despesaTotalGeralComPessoalConsorcio: Esquema.numero,
                                    listaSize: Esquema.numero ]),
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ]),
  cabecalhoQuadroDespesa: Esquema.caracter,
  periodoCabecalho: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(camposDinamicos);  

def report = [
  mesano1: mesano1,
  mesano2: mesano2,
  mesano3: mesano3,
  mesano4: mesano4,
  mesano5: mesano5,
  mesano6: mesano6,
  mesano7: mesano7,
  mesano8: mesano8,
  mesano9: mesano9,
  mesano10: mesano10,
  mesano11: mesano11,
  mesano12: mesano12,
  listaRelatorio: listaRelatorio,
  totalDespesaBrutaPessoal: totalDespesaBrutaPessoal,
  totalPessoalAtivo: totalPessoalAtivo, 
  totalPessoalAtivoVencimentos:  totalPessoalAtivoVencimentos,
  totalPessoalAtivoObrigacoes: totalPessoalAtivoObrigacoes,
  totalPessoalInativo: totalPessoalInativo, 
  totalPessoalInativoAposentadorias: totalPessoalInativoAposentadorias,
  totalPessoalInativoPensoes: totalPessoalInativoPensoes, 
  totalOutrasDespesasPessoalTerceirizacao: totalOutrasDespesasPessoalTerceirizacao,
  totalOutrasDespesasPessoalTerceirizacaoExceto34: totalOutrasDespesasPessoalTerceirizacaoExceto34,
  totalDespesaPessoalNaoExecutadaOrcamentariamente: totalDespesaPessoalNaoExecutadaOrcamentariamente,
  totalDespesaNaoComputadas: totalDespesaNaoComputadas,
  totalIndenizacoesDemissaoVoluntaria: totalIndenizacoesDemissaoVoluntaria,
  totalDecorrentesDecisaoJudicial: totalDecorrentesDecisaoJudicial,
  totalDespesasExerciciosAnteriores: totalDespesasExerciciosAnteriores,
  totaloutrasDeducoes: totaloutrasDeducoes,
  totalInativosPensionistasRecursoVinculado: totalInativosPensionistasRecursoVinculado,
  totalDespesasVantagensAgentes: totalDespesasVantagensAgentes,
  totalDespesasPisoEnfermagem: totalDespesasPisoEnfermagem,
  totalPensionistas: totalPensionistas,
  totalDespesaLiquidaComPessoal: totalDespesaLiquidaComPessoal,
  //Consórcio
  totalRecursosPropriosConsorcio: totalRecursosPropriosConsorcio,
  totalGeralConsorcio: totalGeralConsorcio,
  totalRecursosPropriosConsorcioRNP: totalRecursosPropriosConsorcioRNP,
  totalGeralConsorcioRNP: totalGeralConsorcioRNP,
  totalRCL: totalRCL,
  totalRCLAjustada: totalRCLAjustada,
  totalLimiteMaximo: totalLimiteMaximo,
  totalLimiteAlerta: totalLimiteAlerta,
  totalLimitePrudencial: totalLimitePrudencial,
  percentualPrudencialImpresso: percentualPrudencialImpresso, 
  percentualAlertaImpresso: percentualAlertaImpresso , 
  percentualMaximoImpresso: percentualMaximoImpresso ,
  totalTransfObrigatoriaIndividuais: totalTransfObrigatoriaIndividuais,
  totalTransfObrigatoriaBancada: totalTransfObrigatoriaBancada,
  totalRecursosAgentesComunitarios: totalRecursosAgentesComunitarios,
  totalDespesaTotalPessoal: totalDespesaTotalPessoal,
  percentualDespesaTotalPessoal: percentualDespesaTotalPessoal,
  totalPessoalAtivoVencimentosRNP: totalPessoalAtivoVencimentosRNP,
  totalPessoalAtivoObrigacoesRNP: totalPessoalAtivoObrigacoesRNP,
  totalPessoalInativoAposentadoriasRNP:totalPessoalInativoAposentadoriasRNP,
  totalPessoalInativoPensoesRNP: totalPessoalInativoPensoesRNP,
  totalOutrasDespesasPessoalTerceirizacaoRNP: totalOutrasDespesasPessoalTerceirizacaoRNP,
  totalOutrasDespesasPessoalTerceirizacaoExceto34RNP: totalOutrasDespesasPessoalTerceirizacaoExceto34RNP,
  totalIndenizacoesDemissaoVoluntariaRNP: totalIndenizacoesDemissaoVoluntariaRNP,
  totalDecorrentesDecisaoJudicialRNP: totalDecorrentesDecisaoJudicialRNP,
  despesasExerciciosAnterioresRNP: despesasExerciciosAnterioresRNP,
  totalInativosPensionistasRecursoVinculadoRNP: totalInativosPensionistasRecursoVinculadoRNP,
  totalDespesasVantagensAgentesRNP: totalDespesasVantagensAgentesRNP,
  totalDespesasPisoEnfermagemRNP: totalDespesasPisoEnfermagemRNP,
  totalPensionistasRNP: totalPensionistasRNP,
  totalPessoalAtivoRNP: totalPessoalAtivoRNP,
  totalPessoalInativoRNP: totalPessoalInativoRNP,
  totalDespesaBrutaPessoalRNP: totalDespesaBrutaPessoalRNP,
  totalDespesaNaoComputadasRNP: totalDespesaNaoComputadasRNP,
  totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP: totalDespesaPessoalNaoExecutadaOrcamentariamenteRNP,
  totalDespesaLiquidaComPessoalRNP: totalDespesaLiquidaComPessoalRNP,
  listaAssinaturas: listaAssinaturas,
  ehConsorcio: (poder == "CONSORCIO" ? "true" : "false"),
  cabecalhoQuadroDespesa: cabecalhoQuadroDespesa,
  periodoCabecalho: periodoCabecalho,
  somaDespesaBruta: somaDespesaBruta,
  somaPessoalAtivo: somaPessoalAtivo,
  somaVencimentos: somaVencimentos,
  somaObrigacoes: somaObrigacoes,
  somaPessoalInativo: somaPessoalInativo,
  somaAposentadorias: somaAposentadorias,
  somaPensoes: somaPensoes,
  somaOutrasDespesas: somaOutrasDespesas,
  somaOutrasDespesasExceto34: somaOutrasDespesasExceto34,
  somaDespesasNaoExecutadas: somaDespesasNaoExecutadas,
  somaDespesasNaoComputadas: somaDespesasNaoComputadas,
  somaIndenizacoes: somaIndenizacoes,
  somaDecisaoJudicial: somaDecisaoJudicial,
  somaExerciciosAnteriores: somaExerciciosAnteriores,
  somaInativosEPensionistas: somaInativosEPensionistas,
  somaDespesasVantagensAgentes: somaDespesasVantagensAgentes, 
  somaDespesasPisoEnfermagem: somaDespesasPisoEnfermagem, 
  somaPensionistas: somaPensionistas,
  somaDespesaLiquida: somaDespesaLiquida,
  somaRecursosPropriosConsorcio: somaRecursosPropriosConsorcio,
  valorTotalTransferido: valorTotalTransferido,
  valorTotalExecutado: valorTotalExecutado,
  somaTotalGeral: somaTotalGeral,
  listaEntesConsorciados: listaEntesConsorciados,
  listaConsorcios: listaConsorcios
]

fonte.inserirLinha(report);

retornar fonte;