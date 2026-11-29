utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

getDeclaracao = { param -> 
  desc = param
  switch(param) {
    case {it -> it == "MSC Agregada"}: desc = "MSC Agregada"; break;
    case {it -> it == "MSC Encerramento"}: desc = "MSC Encerramento"; break;
    case {it -> it == "Balanço Anual (DCA)"}: desc = "Balanço Anual (DCA)"; break;
    case {it -> it == "Relatório Resumido de Execução Orçamentária"}: desc = "RREO"; break;
    case {it -> it == "Relatório Resumido de Execução Orçamentária Simplificado"}: desc = "RREO - Simplificado"; break;
    case {it -> it == "Relatório de Gestão Fiscal"}: desc = "RGF"; break;
    case {it -> it == "Relatório de Gestão Fiscal Simplificado"}: desc = "RGF - Simplificado"; break;
  }
  return desc
}

getDeclaracaoOrderBy = { param -> 
  desc = param
  switch(param) {
    case {it -> it == "MSC Agregada"}: desc = "1º MSC Agregada"; break;
    case {it -> it == "MSC Encerramento"}: desc = "2º MSC Encerramento"; break;
    case {it -> it == "Balanço Anual (DCA)"}: desc = "3º Balanço Anual (DCA)"; break;
    case {it -> it == "Relatório Resumido de Execução Orçamentária"}: desc = "4º Relatório Resumido de Execução Orçamentária"; break;
    case {it -> it == "Relatório Resumido de Execução Orçamentária Simplificado"}: desc = "5º Relatório Resumido de Execução Orçamentária Simplificado"; break;
    case {it -> it == "Relatório de Gestão Fiscal"}: desc = "6º Relatório de Gestão Fiscal"; break;
    case {it -> it == "Relatório de Gestão Fiscal Simplificado"}: desc = "7º Relatório de Gestão Fiscal Simplificado"; break;
  }
  return desc
}

def convertStringDateToDate = { data -> // recebe uma string de data no formato 'yyyy-MM-dd'
    data = String.valueOf(data)
    data = data.substring(0,10)
    ano = Integer.valueOf(String.valueOf(data.take(4)));
    mes = Integer.valueOf(String.valueOf(data.substring(5,7)));
    dia = Integer.valueOf(String.valueOf(data.reverse().take(2).reverse()));
    return Datas.data(ano,mes,dia)
}

getPeriodo = { param -> 
  tipo = ''
  switch(param) {
    case "M": tipo = "Mês"; break;
    case "B": tipo = "Bimestre"; break;
    case "S": tipo = "Semestre"; break;
    case "Q": tipo = "Quadrimestre"; break;
    case "A": tipo = "Anual"; break;
  }
  return tipo
}

getEnvio = { param -> 
  desc = ''
  switch(param) {
    case "P": desc = "Relatório enviado em formato de planilha"; break;
    case "I": desc = "Relatório enviado em formato de instância XML"; break;
    case "M": desc = "Relatório gerado a partir da matriz "; break;
    case "F": desc = "Relatório preenchido em formulário web"; break;
    case "CSV": desc = "Matriz entregue em formato CSV "; break;
    case "XML": desc = "Matriz entregue em formato XML"; break;
  }
  return desc 
}

getTipoRel = { param -> 
  desc = ''
  switch(param) {
    case "P": desc = "Padrão"; break; 
    case "S": desc = "Simplificado"; break; 
    default: desc = "N/A"; break;
  }
  return desc 
}

getStatus = { param -> 
  desc = ''
  switch(param) {
    case "HO": desc = "Homologado"; break; 
    case "RE": desc = "Retificado"; break; 
    default: desc = ""; break;
  }
  return desc 
}

isCamara = { instituicao ->
  return instituicao.expressao(~/Câmara/).encontrouPadrao();
}

validaPoder = { param ->
  reg = false 
  switch(param) {
    case {it -> it.poder == "C"}: reg = true; break;
    case {it -> it.poder == "E" && !isCamara(it.instituicao)}: reg = true; break;
    case {it -> it.poder == "L" && isCamara(it.instituicao)}: reg = true; break;
  }
  return reg 
}

baseAPI = "https://apidatalake.tesouro.gov.br/ords/siconfi/tt"
baseAPI = baseAPI.concat("/extrato_entregas")
codigoIBGE = Dados.suite.licenciamento.v1.entidades.busca(campos: "municipio.codigoIBGE",criterio:"id = ${contextoExecucao.idEntidade}",primeiro:true).municipio.codigoIBGE
exercicio = parametros.exercicio.valor
poder = parametros.poder.valor
codigoAssinatura = parametros.assinatura?.valor?:0
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

consultaAPI = Http.servico(baseAPI)
.parametro('id_ente',codigoIBGE)
.parametro('an_referencia',exercicio)
.GET()
if(consultaAPI.codigo() != 200){
  suspender("API's do SICONFI estão temporariamente fora de serviço.\n Entre em contato com seu canal de atendimento.");
}

JSONENVIO = consultaAPI.json()

esquema = [
  exercicio: Esquema.inteiro,
  instituicao: Esquema.caracter,
  instituicaoOrderBy: Esquema.caracter,
  entregavel: Esquema.caracter,
  entregavelOrderBy: Esquema.caracter,
  periodo: Esquema.inteiro,
  periodicidade: Esquema.caracter,
  data_status: Esquema.data,
  forma_envio: Esquema.caracter,
  tipo_relatorio: Esquema.caracter,
  status_relatorio: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
            nome: Esquema.caracter,
            cpf: Esquema.caracter,
            funcao: Esquema.caracter,
            complemento: Esquema.caracter
    ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

// ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                      						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)		

for(dados in JSONENVIO.items){

  entregavel = getDeclaracao(dados.entregavel);

  if(!validaPoder([instituicao: dados.instituicao, poder: poder]) || 
     (isCamara(dados.instituicao) && entregavel in ["MSC Agregada","MSC Encerramento"])){ continue; } // filtro por poder..

  fonte.inserirLinha([
    exercicio: dados.exercicio,
    instituicao: dados.instituicao,
    instituicaoOrderBy: (!isCamara(dados.instituicao)) ? "1".concat(dados.instituicao) : "2".concat(dados.instituicao),
    entregavel: entregavel,
    entregavelOrderBy: getDeclaracaoOrderBy(dados.entregavel),
    periodo: dados.periodo,
    periodicidade: getPeriodo(dados.periodicidade),
    data_status: convertStringDateToDate(dados.data_status),
    forma_envio: getEnvio(dados.forma_envio),
    tipo_relatorio: getTipoRel(dados.tipo_relatorio?:"N/A"),
    status_relatorio: getStatus(dados.status_relatorio),
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas
  ]);
}

retornar fonte