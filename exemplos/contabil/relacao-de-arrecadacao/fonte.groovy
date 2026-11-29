utilitarios = Scripts.utilitarios_contabil_cloud.importar()
def siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  grupo1: Esquema.caracter,
  descGrupo1: Esquema.caracter,
  agrupador1: Esquema.caracter,
  grupo2: Esquema.caracter,
  descGrupo2: Esquema.caracter,
  agrupador2: Esquema.caracter,
  grupo3: Esquema.caracter,
  descGrupo3: Esquema.caracter,
  agrupador3: Esquema.caracter,
  idQuebra: Esquema.inteiro,
  receitaArrecadacaoId: Esquema.caracter,
  entidadeID: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  numeroDoc: Esquema.caracter,
  naturezaReceita: Esquema.caracter,
  descricaoReceita: Esquema.caracter,
  dataArrecadacao: Esquema.data,
  transacaoArrecadacao: Esquema.caracter,
  bancoArrecadacao: Esquema.caracter,
  siglaBancoArrecadacao: Esquema.caracter,
  contaArrecadacao: Esquema.caracter,
  digitoArrecadacao: Esquema.caracter,
  valorReceita: Esquema.numero,
  valorArrecadado: Esquema.numero,
  valorDeduzido: Esquema.numero,
  valorDeducaoRecurso: Esquema.numero,
  valorAnulacaoReceita: Esquema.numero,
  valorAnulacaoRecurso: Esquema.numero,
  listaRecursos: Esquema.objeto([ recursoID: Esquema.caracter,
                                  numeroRecurso: Esquema.caracter,
                                  descricaoRecurso: Esquema.caracter,
                                  valorRecurso: Esquema.numero,
                                  valorDeducaoRecurso: Esquema.numero,
                                  valorAnulacaoRecurso: Esquema.numero ]),
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema)

ids = parametros.id.selecionados.valor
isAmbiente = (Integer.valueOf(ids[0]) == 0) ? false : true
p_exercicio = parametros.p_exercicio?.valor?:nulo;
p_consolidado = parametros.p_consolidado?.selecionado?.valor?:nulo;
p_entidadeId = parametros.p_entidadeId?.valor?:nulo;
p_data_inicial = parametros.p_data_inicial?.valor?:nulo;
p_data_final = parametros.p_data_final?.valor?:nulo;
p_natureza = parametros.p_natureza?.valor?:nulo;
p_recurso = parametros.p_recurso?.valor?:nulo;
p_nivelRecurso = parametros.p_nivelRecurso?.valor?:nulo;
p_conteudoNivel = parametros?.p_conteudoNivel?.selecionados?.valor?:[]
p_conta = parametros.p_conta?.selecionados?.valor?:nulo;
p_receita = parametros.p_receita?.selecionados?.valor?:nulo;
p_agrupar_natureza = parametros.p_agrupar_natureza?.selecionado?.valor?:nulo;
p_integracao = parametros.p_integracao?.selecionado?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = []
def p_assinatura_fonte = null
p_agrupar = parametros.p_agrupar?.selecionados?.valor?:null;

if(isAmbiente == false && (p_exercicio == null || p_data_inicial == null || p_data_final == null)){
  suspender("\n[ERRO] - Para emissão a emissão do relatório, é necessário informar o exercício, data inicial e data final!")
}

if(p_conteudoNivel.size() > 0 && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, é necessário selecionar um nível!")
}
if(p_recurso != null && p_conteudoNivel.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por recurso e por conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}

if(isAmbiente){
  for(e in Dados.contabilidade.v1.arrecadacoesOrcamentarias.busca(campos: "exercicio.ano, entidade.id", criterio : "id = ${ids[0]}")){
    p_exercicio = e.exercicio.ano
    p_entidadeId = e.entidade.id
    break;
  }

  for(e in Dados.contabilidade.v1.arrecadacoesExtraorcamentarias.busca(campos: "exercicio.ano, entidade.id", criterio : "id = ${ids[0]}")){
    p_exercicio = e.exercicio.ano
    p_entidadeId = e.entidade.id
    break;
  }

  p_agrupar_natureza = 'NAO'
  //config = utilitarios.configuracoesCloudV2(p_exercicio)
}else{
  //config = utilitarios.configuracoesCloudV2(p_exercicio)
  p_data_inicial = Datas.formatar(p_data_inicial,'yyyy-MM-dd')
  p_data_final = Datas.formatar(p_data_final,'yyyy-MM-dd')
}

configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"}
idConfigNatureza = idNaturezaReceita?.id?:null;

if(p_recurso != null || p_conteudoNivel.size() > 0){

  idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $p_exercicio", primeiro : true)?.configRecurso?.id?:null
  filtroList = []
  niveisRecurso = []
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }

  //Monta a lista de recursos de acordo com os parâmetros selecionados
  listaIdsRecursos = [];
  fonteRecursos = Dados.contabilidade.v1.recursos;

  filtroRecursos = "configuracao.id = $idConfigRecurso"

  if(p_recurso != null){
    filtroRecursos += " and id in ($p_recurso)"; 
  }

  if(p_conteudoNivel.size() > 0){

    niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
      campos: "nivel, descricao, digitos",
      criterio : "configuracao.id = $idConfigRecurso"
    ).collect{it}.sort{it.nivel}
    for(it in p_conteudoNivel){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
        suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
      }
    }

    def qtdAnt = (niveisRecurso.findAll{it.nivel < Integer.valueOf(p_nivelRecurso)}.size() > 0) ? niveisRecurso.findAll{it.nivel < Integer.valueOf(p_nivelRecurso)}.digitos.sum() : 0

    def nvRecurso = niveisRecurso.find{it.nivel == Integer.valueOf(p_nivelRecurso)}
    for(it in p_conteudoNivel){
      def aux = nvRecurso.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
    filtroRecursos += " and (${filtroList.collect{"${it}"}.join(' or ')})"
  }

  dadosRecursos = fonteRecursos.busca(criterio: filtroRecursos,campos: "id, numero, tipo, superavitFinanceiro")

  percorrer (dadosRecursos) { itemRecursos ->
    listaIdsRecursos << itemRecursos.id
  }

  listaIdsRecursos = (listaIdsRecursos.size() > 0) ? listaIdsRecursos.unique() : [0];
}

// LISTA ASSINATURAS
criterioRegex = ['RELAC','ARRECADA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             isAmbiente,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

def setAgrupamentos = { grupo, chave, dados ->
  aux = [
    grupo1: null,
    descGrupo1: null,
    agrupador1: null,
    grupo2: null,
    descGrupo2: null,
    agrupador2: null,
    grupo3: null,
    descGrupo3: null,
    agrupador3: null
  ]

  getValor = { a, b, c ->
    log = []
    switch(a){
      case "DATA": log = [ numero: b.dataArrecadacao, descricao: "", agrupador: "Data" ]; break;
      case "CONTA": log = [ numero: c.contaArrecadacao.equals("") ? "Conta S/ Número" : c.bancoArrecadacao + " - " + c.contaArrecadacao + "-" + c.digitoArrecadacao, descricao: "", agrupador: "Conta bancária" ]; break;
      case "NATUREZA": log = [numero: b.naturezaReceita, descricao: (" - " + c.descricaoReceita), agrupador: "Natureza da receita"]; break;
    }
    return log
  }

  grupo.eachWithIndex{ k, v ->
    valores = getValor(k, chave, dados)
    posicao = (v+1);
    aux["grupo$posicao"] = valores.numero
    aux["descGrupo$posicao"] = valores.descricao
    aux["agrupador$posicao"] = valores.agrupador
  }

  return aux
}

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

if(mostraLog){
  imprimir "|p_exercicio: $p_exercicio | p_consolidado: $p_consolidado | p_entidadeId: $p_entidadeId | p_data_inicial: $p_data_inicial | p_data_final: $p_data_final | p_natureza: $p_natureza | p_recurso: $p_recurso | p_conta: $p_conta | p_receita: $p_receita | p_agrupar_natureza: $p_agrupar_natureza | codigoAssinatura: $codigoAssinatura | "
}

if(p_conta){
  p_conta = (""+p_conta).substituir("[","").substituir("]","");
}

if(p_receita){
  p_receita = (""+p_receita).substituir("[","").substituir("]","");
}

//* @CON-104235: Criar regra para alimentar lista de entidade, e posteriormente aplicá-la como filtro.
listEntidades = [];
if(p_entidadeId != nulo && isAmbiente == false){
  listEntidades = p_entidadeId.split(",");
}else{
  listEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id").collect{ it.id };
    }

def niveisNR = Dados.contabilidade.v1.nivelNaturezaReceita.busca(
  campos: "separador, digitos",
  criterio: "configuracao.id = $idConfigNatureza"
).collect{it}
formatacaoNR = { nr -> 
  def newNR = ""
  def fakeNR = ""
  niveisNR.each{
    newNR += "${it.separador?:""}${nr.subTexto(fakeNR.size(),it.digitos)}"
    fakeNR += nr.subTexto(fakeNR.size(),it.digitos)
  }
  return newNR
}

mapaReceita = [:];
mapaDeducaoRecurso = [:];
mapaAnulacaoDeducaoRecurso = [:];
mapaAnulacaoDeducaoReceita = [:];
mapaAnulacaoReceita = [:];
mapaAnulacaoReceitaRecurso = [:];
listaRecursos = [];

//Arrecadações
listaArrecadacoes = [];

fonteArrecadacoesOrcamentarias = Dados.contabilidade.v1.arrecadacoesOrcamentarias;
filtroArrecadacoesOrcamentarias = "exercicio.ano = $p_exercicio and data >= $p_data_inicial and data <= $p_data_final"
if(p_entidadeId) { filtroArrecadacoesOrcamentarias += " and entidade.id in ($p_entidadeId)" }
if(p_conta){ filtroArrecadacoesOrcamentarias += " and contaBancariaEntidade.id in ($p_conta)" }

if(isAmbiente){ 
  filtroArrecadacoesOrcamentarias = "id in (${ids.join(',')})" 
}

dadosArrecadacoesOrcamentarias = fonteArrecadacoesOrcamentarias.busca(criterio: filtroArrecadacoesOrcamentarias,campos: "origemIntegracao, id")

percorrer(dadosArrecadacoesOrcamentarias) { itemArrecadacoesOrcamentarias ->
  if((p_integracao == "S" && itemArrecadacoesOrcamentarias.origemIntegracao == false) || (p_integracao == "N" && itemArrecadacoesOrcamentarias.origemIntegracao)) { continuar() }
  listaArrecadacoes << itemArrecadacoesOrcamentarias.id
}

//Anulações
listaAnulacoes = [];

fonteArrecadacoesOrcamentarias = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias;
filtroArrecadacoesOrcamentarias = "anulacao.exercicio.ano = $p_exercicio and anulacao.data >= $p_data_inicial and anulacao.data <= $p_data_final"
if(p_entidadeId) { filtroArrecadacoesOrcamentarias += " and anulacao.entidade.id in ($p_entidadeId)" }
if(isAmbiente){ 
  filtroArrecadacoesOrcamentarias = "arrecadacao.id in (${ids.join(',')})" 
}
dadosArrecadacoesOrcamentarias = fonteArrecadacoesOrcamentarias.busca(criterio: filtroArrecadacoesOrcamentarias,campos: "origemIntegracao, anulacao(id)")

percorrer(dadosArrecadacoesOrcamentarias) { itemArrecadacoesOrcamentarias ->
  if((p_integracao == "S" && itemArrecadacoesOrcamentarias.origemIntegracao == false) || (p_integracao == "N" && itemArrecadacoesOrcamentarias.origemIntegracao)) { continuar() }
  listaAnulacoes << itemArrecadacoesOrcamentarias.anulacao.id
}

/*FONTE DAS DEDUCOES DOS RECURSOS*/
fonteRecursoReceitasDeducao = Dados.contabilidade.v1.recurso.deducao.arrecadacaoOrcamentaria
camposRecursoDeducao = "exercicio.ano,entidade.id,deducaoArrecadacao.receitaArrecadacao.arrecadacao(id,data),deducaoArrecadacao.receitaArrecadacao.id,valor,recurso(id,numero,descricao),deducaoArrecadacao.id,deducaoArrecadacao.receitaArrecadacao.arrecadacao.origemIntegracao"
criteriosRecursosDeducao = "exercicio.ano = $p_exercicio and deducaoArrecadacao.receitaArrecadacao.arrecadacao.data >= $p_data_inicial and deducaoArrecadacao.receitaArrecadacao.arrecadacao.data <= $p_data_final";

if(p_entidadeId != nulo){
  criteriosRecursosDeducao += " and entidade.id in ($p_entidadeId)";
}

if(isAmbiente){
  criteriosRecursosDeducao = "deducaoArrecadacao.receitaArrecadacao.arrecadacao.id in (${ids.join(',')})";
}

for(i in listaArrecadacoes.collate(100)){

  newCriterio = criteriosRecursosDeducao.concat(" and deducaoArrecadacao.receitaArrecadacao.arrecadacao.id in (${i.join(',')})");
  dadosRecursoReceitasDeducao = fonteRecursoReceitasDeducao.busca(campos: camposRecursoDeducao,
                                                                  criterio: newCriterio);
  percorrer(dadosRecursoReceitasDeducao){ recursoReceitasDeducao ->

    idArrecadacao = recursoReceitasDeducao.deducaoArrecadacao.receitaArrecadacao.id;
    deducaoRecursoId = recursoReceitasDeducao.recurso.id;
    valorDeducaoRecursos = recursoReceitasDeducao?.valor?:0.0;
    idDeducaoArrecadacao = recursoReceitasDeducao.deducaoArrecadacao.id

    chaveMapaDeducaoRecurso = [ idArrecadacao: idArrecadacao,
                                deducaoRecursoId: deducaoRecursoId ];

    if(mapaDeducaoRecurso[chaveMapaDeducaoRecurso]){
      mapaDeducaoRecurso[chaveMapaDeducaoRecurso] << [
        valorDeducaoRecursos: mapaDeducaoRecurso[chaveMapaDeducaoRecurso].valorDeducaoRecursos + valorDeducaoRecursos
      ];
    }else{
      mapaDeducaoRecurso[chaveMapaDeducaoRecurso] = [
        valorDeducaoRecursos: valorDeducaoRecursos,
        numeroRecurso: recursoReceitasDeducao.recurso.numero,
        descricaoRecurso: recursoReceitasDeducao.recurso.descricao
      ]
    }
  }

}

/*FONTE ANULACAO DAS DEDUCOES DOS RECURSOS*/
fonteAnulacaoRecursoReceitasDeducao = Dados.contabilidade.v1.recursos.deducoes.anulacoes.arrecadacoes
camposRecursoDeducao = "id, exercicio.ano, entidade.id, deducaoAnulacao.deducaoArrecadacao.id, recurso(id,numero), valor,deducaoAnulacao.receitaAnulacao.anulacaoArrecadacao.id,deducaoAnulacao.deducaoArrecadacao.id, deducaoAnulacao.receitaAnulacao.receitaArrecadacao.arrecadacao.id, deducaoAnulacao.receitaAnulacao.anulacaoArrecadacao.origemIntegracao, deducaoAnulacao.receitaAnulacao.receitaArrecadacao.id,"
camposRecursoDeducao += "deducaoAnulacao.receitaAnulacao.receitaArrecadacao.receitaOrcamentaria.id"
criteriosRecursosDeducao = "exercicio.ano = $p_exercicio and deducaoAnulacao.deducaoArrecadacao.receitaArrecadacao.arrecadacao.data >= $p_data_inicial and deducaoAnulacao.deducaoArrecadacao.receitaArrecadacao.arrecadacao.data <= $p_data_final";

if(p_entidadeId != nulo){
  criteriosRecursosDeducao += " and entidade.id in ($p_entidadeId)";
}

if(isAmbiente){
  criteriosRecursosDeducao = "deducaoAnulacao.deducaoArrecadacao.receitaArrecadacao.arrecadacao.id in (${ids.join(',')})";
}

for(i in listaAnulacoes.collate(100)){

  newCriterio = criteriosRecursosDeducao.concat(" and deducaoAnulacao.receitaAnulacao.anulacaoArrecadacao.id in (${i.join(',')})");
  dadosAnulacaoRecursoReceitasDeducao = fonteAnulacaoRecursoReceitasDeducao.busca(campos: camposRecursoDeducao,
                                                                                  criterio: newCriterio);

  percorrer(dadosAnulacaoRecursoReceitasDeducao){ anulacaoRecursoReceitasDeducao ->

    chaveMapaAnulacaoDeducaoRecurso = [ idAnulacaoArrecadacao: anulacaoRecursoReceitasDeducao.deducaoAnulacao.receitaAnulacao.anulacaoArrecadacao.id,
                                        idReceitaArrecadacao: anulacaoRecursoReceitasDeducao.deducaoAnulacao.receitaAnulacao.receitaArrecadacao.id,
                                        idRecursoAnulacaoDeducaoRecursos: anulacaoRecursoReceitasDeducao.recurso.id];

    if(mapaAnulacaoDeducaoRecurso[chaveMapaAnulacaoDeducaoRecurso]){
      mapaAnulacaoDeducaoRecurso[chaveMapaAnulacaoDeducaoRecurso] = [
        valorAnulacaoDeducaoRecursos: mapaAnulacaoDeducaoRecurso[chaveMapaAnulacaoDeducaoRecurso].valorAnulacaoDeducaoRecursos + anulacaoRecursoReceitasDeducao.valor
      ];
    }else{
      mapaAnulacaoDeducaoRecurso[chaveMapaAnulacaoDeducaoRecurso] = [
        valorAnulacaoDeducaoRecursos: anulacaoRecursoReceitasDeducao.valor
      ]
    }

    //* @CON-122024: Criada regra para levar o valor liquido da receita (Calculo feito extermanete, pois o recurso da dedução pode ser diferente do recurso da receita)
    chaveAnulacaoDeducaoReceita = [ receitaOrcamentariaID: anulacaoRecursoReceitasDeducao.deducaoAnulacao.receitaAnulacao.receitaArrecadacao.receitaOrcamentaria.id,
                                    idReceitaArrecadacao: anulacaoRecursoReceitasDeducao.deducaoAnulacao.receitaAnulacao.receitaArrecadacao.id ]; // Correto

    if(mapaAnulacaoDeducaoReceita[chaveAnulacaoDeducaoReceita]){
      mapaAnulacaoDeducaoReceita[chaveAnulacaoDeducaoReceita] = [
        valorAnulacaoDeducaoReceita: mapaAnulacaoDeducaoReceita[chaveAnulacaoDeducaoReceita].valorAnulacaoDeducaoReceita + anulacaoRecursoReceitasDeducao.valor,
        numeroRecurso: anulacaoRecursoReceitasDeducao.recurso.numero
      ];
    }else{
      mapaAnulacaoDeducaoReceita[chaveAnulacaoDeducaoReceita] = [
        valorAnulacaoDeducaoReceita: anulacaoRecursoReceitasDeducao.valor,
        numeroRecurso: anulacaoRecursoReceitasDeducao.recurso.numero
      ]
    }

  }

}

/*FONTE ANULACAO ARRECADACAO*/
fonReceitasDeducao = Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacoes
camposReceitaDeducao =  "exercicio.ano,entidade.id,valor,receitaAnulacaoArrecadacao.receitaArrecadacao.id,receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao(id,data),recursoArrecadacao.receitaArrecadacao.id"
camposReceitaDeducao += ",recurso(id,numero),receitaAnulacaoArrecadacao.valor,receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.id,receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.valor,receitaAnulacaoArrecadacao.anulacaoArrecadacao.id"
camposReceitaDeducao += ",receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.id,receitaAnulacaoArrecadacao.anulacaoArrecadacao.origemIntegracao"
criteriosReceitaDeducao = "exercicio.ano = $p_exercicio and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data >= $p_data_inicial and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data <= $p_data_final";
ordenacaoReceiaDeducao = "receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data desc"

valorAnulacaoReceita = 0.0;
valorAnulacaoRecurso = 0.0;
idAnlArrecadacao = "";

if(p_entidadeId != nulo){
  criteriosReceitaDeducao += " and entidade.id in ($p_entidadeId)";
}

if(isAmbiente){
  criteriosReceitaDeducao = "recursoArrecadacao.receitaArrecadacao.arrecadacao.id in (${ids.join(',')})";
}

for(i in listaAnulacoes.collate(100)){

  newCriterio = criteriosReceitaDeducao.concat(" and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.id in (${i.join(',')})");
  dadosReceitasDeducao = fonReceitasDeducao.busca(campos: camposReceitaDeducao, 
                                                  criterio: newCriterio,
                                                  ordenacao: ordenacaoReceiaDeducao);

  percorrer(dadosReceitasDeducao){ receitasDeducao ->

    idRecurso = receitasDeducao.recurso.id;
    idArrecadacao = receitasDeducao.recursoArrecadacao.receitaArrecadacao.id;
    receitaOrcamentariaID = receitasDeducao.receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.id;
    valorAnulacaoDeducaoRecursos = 0.0;

    //IDENTIFICA VALOR DA ANULACAO DA RECEITA
    chaveMapaAnulacaoDeducaoRecurso = [ idAnulacaoArrecadacao: receitasDeducao.receitaAnulacaoArrecadacao.anulacaoArrecadacao.id,
                                        idReceitaArrecadacao: receitasDeducao.recursoArrecadacao.receitaArrecadacao.id,
                                        idRecursoAnulacaoDeducaoRecursos: receitasDeducao.recurso.id ];

    if(mapaAnulacaoDeducaoRecurso[chaveMapaAnulacaoDeducaoRecurso]){
      valorAnulacaoDeducaoRecursos = mapaAnulacaoDeducaoRecurso[chaveMapaAnulacaoDeducaoRecurso].valorAnulacaoDeducaoRecursos
    }

    valorAnulacaoReceitas = receitasDeducao.valor;
    valorAnulacaoRecursos = receitasDeducao.valor - valorAnulacaoDeducaoRecursos;

    chaveMapaAnulacaoReceita = [ idArrecadacao: idArrecadacao,
                                 receitaOrcamentariaID: receitaOrcamentariaID ];

    if(mapaAnulacaoReceita[chaveMapaAnulacaoReceita]){
      mapaAnulacaoReceita[chaveMapaAnulacaoReceita] = [
        valorAnulacaoReceitas: mapaAnulacaoReceita[chaveMapaAnulacaoReceita].valorAnulacaoReceitas + valorAnulacaoReceitas
      ];
    }else{
      mapaAnulacaoReceita[chaveMapaAnulacaoReceita] = [
        valorAnulacaoReceitas: valorAnulacaoReceitas
      ];
    }

    //recurso
    chaveMapaAnulacaoReceitaRecurso = [ idArrecadacao: idArrecadacao,
                                        receitaOrcamentariaID: receitaOrcamentariaID,
                                        idRecurso: idRecurso ];

    if(mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso]){
      mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso] = [
        valorAnulacaoRecursos: mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso].valorAnulacaoRecursos + valorAnulacaoRecursos
      ];
    }else{
      mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso] = [
        valorAnulacaoRecursos: valorAnulacaoRecursos
      ]
    }

  }

  //* @CON-122024: Criada regra para levar o valor liquido da receita (Calculo feito extermanete, pois o recurso da dedução pode ser diferente do recurso da receita)
  if(!mapaAnulacaoDeducaoReceita.isEmpty()){
    for(itAnlDed in mapaAnulacaoDeducaoReceita){
      for(itAnlRec in mapaAnulacaoReceita.findAll{ it.key.idArrecadacao == itAnlDed.key.idReceitaArrecadacao && it.key.receitaOrcamentariaID == itAnlDed.key.receitaOrcamentariaID }){
        mapaAnulacaoReceita[itAnlRec.key].put('valorAnulacaoReceitas',(itAnlRec.value.valorAnulacaoReceitas - itAnlDed.value.valorAnulacaoDeducaoReceita))
      }
    }
  }

}

/*FONTE DAS ARRECADACOES*/
fonteRecursoReceitas = Dados.contabilidade.v1.recursos.receitas.arrecadacoes

/*RECURSOS DAS RECEITAS */
camposRecursoReceitas =  "entidade(id,nome),exercicio.ano,valor,receitaArrecadacao.arrecadacao.numeroDocumento,receitaArrecadacao.id,"
camposRecursoReceitas += "receitaArrecadacao.arrecadacao(data,valor),receitaArrecadacao.arrecadacao.origemIntegracao,"
camposRecursoReceitas += "receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao,"
camposRecursoReceitas += "receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta(numero,digito,id),receitaArrecadacao.receitaOrcamentaria.id,"
camposRecursoReceitas += "receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco(nome,sigla),receitaArrecadacao.receitaOrcamentaria.natureza(numero,descricao),"
camposRecursoReceitas += "recurso(id,numero,descricao, nivel),receitaArrecadacao.arrecadacao.contaBancariaEntidade.id, "
camposRecursoReceitas += "receitaArrecadacao.arrecadacao.estadoCadastro.prontoOuEmConversao,receitaArrecadacao.arrecadacao.id"

criteriosRecursosReceitas = "receitaArrecadacao.arrecadacao.exercicio.ano = $p_exercicio and receitaArrecadacao.arrecadacao.data >= $p_data_inicial and receitaArrecadacao.arrecadacao.data <= $p_data_final";

// Configura o parâmetro opcional de natureza da receita
if(p_natureza){
  criteriosRecursosReceitas += " and (";
  naturezaDividida = Caracteres.dividir(p_natureza, ~/\,/)
  percorrer(naturezaDividida){
    natureza = ("" + item).expressao(~/[\.]/).substituirPor("")
    if(indice == 0){
      criteriosRecursosReceitas += " receitaArrecadacao.receitaOrcamentaria.natureza.numero like '$natureza%'";
    }else{
      criteriosRecursosReceitas +=" or receitaArrecadacao.receitaOrcamentaria.natureza.numero like '$natureza%'";
    }
  }
  criteriosRecursosReceitas += ")";
}

if(p_receita != nulo){
  criteriosRecursosReceitas += " and receitaArrecadacao.receitaOrcamentaria.id in ($p_receita)";
}

if(p_recurso != nulo || p_conteudoNivel.size() > 0){
  criteriosRecursosReceitas += " and recurso.id in (${listaIdsRecursos.join(',')})";
}

if(p_conta != nulo){
  criteriosRecursosReceitas += " and receitaArrecadacao.arrecadacao.contaBancariaEntidade.id in ($p_conta)";
}

if(isAmbiente){
  criteriosRecursosReceitas = "receitaArrecadacao.arrecadacao.id in (${ids.join(',')})";
}

for(ent in listEntidades){

  newCriteriosRecursosReceitas = criteriosRecursosReceitas.concat(" and receitaArrecadacao.arrecadacao.entidade.id = $ent");

  for(i in listaArrecadacoes.collate(100)){

    newCriterio = newCriteriosRecursosReceitas.concat(" and receitaArrecadacao.arrecadacao.id in (${i.join(',')})");

    dadosRecursoReceitas = fonteRecursoReceitas.busca(campos: camposRecursoReceitas,
                                                      criterio: newCriterio);

    percorrer(dadosRecursoReceitas){ recursoReceitas ->

      listaRecursos = [];

      if(String.valueOf(recursoReceitas.receitaArrecadacao.arrecadacao.estadoCadastro).expressao(~/true/).encontrouPadrao() == true){

        receitaArrecadacaoId = recursoReceitas.receitaArrecadacao.id;
        receitaOrcamentariaID = recursoReceitas.receitaArrecadacao.receitaOrcamentaria.id;
        entidadeID = recursoReceitas.entidade.id;

        entidadeNome = recursoReceitas.entidade.nome;
        numeroDoc = recursoReceitas.receitaArrecadacao.arrecadacao.numeroDocumento;
        naturezaReceita = recursoReceitas.receitaArrecadacao.receitaOrcamentaria.natureza.numero;
        descricaoReceita = recursoReceitas.receitaArrecadacao.receitaOrcamentaria.natureza.descricao;
        dataArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.data;
        transacaoArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao;
        contaID = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.id;
        contaID2 = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id;
        bancoArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.nome;
        siglaBancoArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.sigla; // nome
        contaArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero;
        digitoArrecadacao = recursoReceitas.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito;
        valorReceita = recursoReceitas.valor;
        valorArrecadado = recursoReceitas.receitaArrecadacao.arrecadacao.valor;
        recursoID = recursoReceitas.recurso.id;
        numeroRecurso = recursoReceitas.recurso.numero;
        descricaoRecurso = recursoReceitas.recurso.descricao;
        valorRecurso = recursoReceitas.valor;
        valorDeducaoRecurso = 0

        //IDENTIFICA VALOR DA DEUDUÇÃO DO RECURSO

        chaveMapaDeducaoRecurso = [ idArrecadacao: receitaArrecadacaoId,
                                    deducaoRecursoId: recursoID ]

        if(mapaDeducaoRecurso[chaveMapaDeducaoRecurso]){
          valorDeducaoRecurso = mapaDeducaoRecurso[chaveMapaDeducaoRecurso].valorDeducaoRecursos
        }
        valorDeduzido = valorDeducaoRecurso;
        //-----------------------------------------------------//

        //IDENTIFICA VALOR DA ANULACAO DA RECEITA
        chaveMapaAnulacaoReceita = [ idArrecadacao: receitaArrecadacaoId,
                                     receitaOrcamentariaID: receitaOrcamentariaID ]

        if(mapaAnulacaoReceita[chaveMapaAnulacaoReceita]){
          valorAnulacaoReceita = mapaAnulacaoReceita[chaveMapaAnulacaoReceita].valorAnulacaoReceitas
        }
        //-----------------------------------------------------//

        //IDENTIFICA VALOR DA ANULACAO DA RECEITA
        chaveMapaAnulacaoReceitaRecurso = [ idArrecadacao: receitaArrecadacaoId,
                                            receitaOrcamentariaID: receitaOrcamentariaID,
                                            idRecurso: recursoID ]

        if(mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso]){
          valorAnulacaoRecurso = mapaAnulacaoReceitaRecurso[chaveMapaAnulacaoReceitaRecurso].valorAnulacaoRecursos
        }

        chaveReceita = [ entidadeID: entidadeID,
                         naturezaReceita: naturezaReceita,
                         receitaArrecadacaoId: receitaArrecadacaoId,
                         dataArrecadacao: dataArrecadacao ]

        //TODO: INSERIR DADOS NO MAPA DA RECEITA
        if(mapaReceita[chaveReceita]){

          if(mapaReceita[chaveReceita].listaRecursos){

            listaRecursos = mapaReceita[chaveReceita].listaRecursos

            listaRecursos << [ recursoID: recursoID,
                               numeroRecurso: numeroRecurso,
                               descricaoRecurso: descricaoRecurso,
                               valorRecurso: valorRecurso,
                               valorDeducaoRecurso: valorDeducaoRecurso,
                               valorAnulacaoRecurso: valorAnulacaoRecurso ]

            mapaReceita[chaveReceita] << [ valorReceita: mapaReceita[chaveReceita].valorReceita + valorReceita,
                                           valorDeduzido: mapaReceita[chaveReceita].valorDeduzido + valorDeduzido,
                                           valorAnulacaoRecurso: mapaReceita[chaveReceita].valorAnulacaoRecurso + valorAnulacaoRecurso,
                                           listaRecursos: listaRecursos ]

          }

        }else{

          listaRecursos << [ recursoID: recursoID,
                             numeroRecurso: numeroRecurso,
                             descricaoRecurso: descricaoRecurso,
                             valorRecurso: valorRecurso,
                             valorDeducaoRecurso: valorDeducaoRecurso,
                             valorAnulacaoRecurso: valorAnulacaoRecurso ]

          mapaReceita[chaveReceita] = [ entidadeNome: entidadeNome,
                                        numeroDoc: numeroDoc,
                                        descricaoReceita: descricaoReceita,
                                        transacaoArrecadacao: transacaoArrecadacao,
                                        bancoArrecadacao: bancoArrecadacao,
                                        siglaBancoArrecadacao: siglaBancoArrecadacao,
                                        contaArrecadacao: contaArrecadacao,
                                        digitoArrecadacao: digitoArrecadacao,
                                        valorReceita: valorReceita,
                                        valorArrecadado: valorArrecadado,
                                        valorDeduzido: valorDeduzido,
                                        valorDeducaoRecurso: valorDeducaoRecurso,
                                        valorAnulacaoReceita: valorAnulacaoReceita,
                                        valorAnulacaoRecurso: valorAnulacaoRecurso,
                                        listaRecursos: listaRecursos ]

        }
        // FIM DO INSERIR DADOS NO MAPA DA RECEITA

        // COLOCANDO ZERO PARA ZERAR O CALCULO;
        valorDeducaoRecurso = 0.0;
        valorAnulacaoReceita = 0.0;
        valorAnulacaoRecurso = 0.0; 
      }
    }
  }
}

mapaReceita.each{ chave, valor ->
  recursos = valor.listaRecursos.collect{it.recursoID}
  recursosDistintos = mapaDeducaoRecurso.findAll{it.key.idArrecadacao == chave.receitaArrecadacaoId && it.key.deducaoRecursoId in recursos == false}

  if(recursosDistintos.size() > 0){
    for(r in recursosDistintos){
      if(p_recurso != nulo && r.key.deducaoRecursoId in listaIdsRecursos == false) { continue; }
      listaRecursos = mapaReceita[chave].listaRecursos
      listaRecursos << [ recursoID: r.key.deducaoRecursoId,
                         numeroRecurso: r.value.numeroRecurso,
                         descricaoRecurso: r.value.descricaoRecurso,
                         valorRecurso: 0.0,
                         valorDeducaoRecurso: r.value.valorDeducaoRecursos,
                         valorAnulacaoRecurso: 0.0 ]
      mapaReceita[chave] << [ valorDeduzido: mapaReceita[chave].valorDeduzido + r.value.valorDeducaoRecursos,
                              valorDeducaoRecurso: mapaReceita[chave].valorDeducaoRecurso + r.value.valorDeducaoRecursos,
                              listaRecursos: listaRecursos ]
    }
  }
}

if(mostraLog){ 
  imprimir "\n\nINSERINDO LINHAS NO MAPA \n\n" 
  imprimir "mapaReceita: $mapaReceita"
}

if(p_agrupar_natureza == "NAO"){
  mapaReceita.each{ chave, valor ->

    agrupamento = setAgrupamentos(p_agrupar,chave,valor)

    if(mostraLog){ imprimir "chave: $chave | valor: $valor" }

    linha = [
      idQuebra: chave.receitaArrecadacaoId,
      receitaArrecadacaoId: chave.receitaArrecadacaoId,
      entidadeID: chave.entidadeID,
      entidadeNome: valor.entidadeNome,
      numeroDoc: valor.numeroDoc,
      naturezaReceita: formatacaoNR(chave.naturezaReceita),
      descricaoReceita: valor.descricaoReceita,
      dataArrecadacao: chave.dataArrecadacao,
      dataRegistro: chave.dataArrecadacao,
      numeroOrgao: "",
      numeroUnidade: "",
      transacaoArrecadacao: valor.transacaoArrecadacao,
      bancoArrecadacao: valor.bancoArrecadacao,
      siglaBancoArrecadacao: valor.siglaBancoArrecadacao,
      contaArrecadacao: valor.contaArrecadacao,
      digitoArrecadacao: valor.digitoArrecadacao,
      valorReceita: valor.valorReceita,
      valorArrecadado: valor.valorArrecadado,
      valorDeduzido: valor.valorDeduzido,
      valorDeducaoRecurso: valor.valorDeducaoRecurso,
      valorAnulacaoReceita: valor.valorAnulacaoReceita,
      valorAnulacaoRecurso: valor.valorAnulacaoRecurso,
      listaRecursos: valor.listaRecursos,
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]

    linha += agrupamento

    if(isAmbiente){
      utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
    }

    fonte.inserirLinha(linha);
  }
}else{

  newMap = [:]
  mapaReceita.each{ key, value ->
    chave = [ entidadeID: key.entidadeID,
              naturezaReceita: key.naturezaReceita,
              contaArrecadacao: (p_agrupar != null && p_agrupar.contains("CONTA") ? ("$value.bancoArrecadacao$value.siglaBancoArrecadacao$value.contaArrecadacao$value.digitoArrecadacao") : ""),
              dataArrecadacao: key.dataArrecadacao ]
    if(newMap[chave]){
      mapRecursos = [:]
      for(rec in newMap[chave].listaRecursos){
        mapRecursos[rec.recursoID] = [ recursoID: rec.recursoID,
                                       numeroRecurso: rec.numeroRecurso,
                                       descricaoRecurso: rec.descricaoRecurso,
                                       valorRecurso: rec.valorRecurso,
                                       valorDeducaoRecurso: rec.valorDeducaoRecurso,
                                       valorAnulacaoRecurso: rec.valorAnulacaoRecurso ]
      }

      for(rec in value.listaRecursos){
        if(mapRecursos[rec.recursoID]){
          mapRecursos[rec.recursoID] << [
            valorRecurso: mapRecursos[rec.recursoID].valorRecurso + rec.valorRecurso,
            valorDeducaoRecurso: mapRecursos[rec.recursoID].valorDeducaoRecurso + rec.valorDeducaoRecurso,
            valorAnulacaoRecurso: mapRecursos[rec.recursoID].valorAnulacaoRecurso + rec.valorAnulacaoRecurso
          ]
        }else{
          mapRecursos[rec.recursoID] = [ recursoID: rec.recursoID,
                                         numeroRecurso: rec.numeroRecurso,
                                         descricaoRecurso: rec.descricaoRecurso,
                                         valorRecurso: rec.valorRecurso,
                                         valorDeducaoRecurso: rec.valorDeducaoRecurso,
                                         valorAnulacaoRecurso: rec.valorAnulacaoRecurso ]
        }
      }
      listaRecursos = []
      for(map in mapRecursos){
        listaRecursos << [ recursoID: map.value.recursoID,
                           numeroRecurso: map.value.numeroRecurso,
                           descricaoRecurso: map.value.descricaoRecurso,
                           valorRecurso: map.value.valorRecurso,
                           valorDeducaoRecurso: map.value.valorDeducaoRecurso,
                           valorAnulacaoRecurso: map.value.valorAnulacaoRecurso ]
      }
      //* @CON-145458: Totalizar também a dedução e a anulação do recurso ao agrupar por natureza da receita
      //* (antes permanecia apenas o valor da primeira arrecadação do agrupamento, gerando o valor anulado a menor na linha da NR, total do dia e total geral)
      newMap[chave] << [ valorReceita: newMap[chave].valorReceita + value.valorReceita,
                         valorArrecadado: newMap[chave].valorArrecadado + value.valorArrecadado,
                         valorDeduzido: (newMap[chave].valorDeduzido?:0.00) + (value.valorDeduzido?:0.00),
                         valorDeducaoRecurso: (newMap[chave].valorDeducaoRecurso?:0.00) + (value.valorDeducaoRecurso?:0.00),
                         valorAnulacaoReceita: (newMap[chave].valorAnulacaoReceita?:0.00) + (value.valorAnulacaoReceita?:0.00),
                         valorAnulacaoRecurso: (newMap[chave].valorAnulacaoRecurso?:0.00) + (value.valorAnulacaoRecurso?:value.valorAnulacaoReceita?:0.00),
                         listaRecursos: listaRecursos ]
    }else{
      newMap[chave] = [ idQuebra: key.naturezaReceita,
                        receitaArrecadacaoId: "",
                        entidadeID: key.entidadeID,
                        entidadeNome: value.entidadeNome,
                        numeroDoc: value.numeroDoc,
                        naturezaReceita: key.naturezaReceita,
                        descricaoReceita: value.descricaoReceita,
                        dataArrecadacao: key.dataArrecadacao,
                        transacaoArrecadacao: value.transacaoArrecadacao,
                        bancoArrecadacao: value.bancoArrecadacao,
                        siglaBancoArrecadacao: value.siglaBancoArrecadacao,
                        contaArrecadacao: value.contaArrecadacao,
                        digitoArrecadacao: value.digitoArrecadacao,
                        valorReceita: value.valorReceita,
                        valorArrecadado: value.valorArrecadado,
                        valorDeduzido: value.valorDeduzido?:0.00,
                        valorDeducaoRecurso: value.valorDeducaoRecurso?:0.00,
                        valorAnulacaoReceita: value.valorAnulacaoReceita?:0.00,
                        valorAnulacaoRecurso: value.valorAnulacaoRecurso?:value.valorAnulacaoReceita?:0.00,
                        listaRecursos: value.listaRecursos,
                        listaAssinaturas: listaAssinaturas ]
    }
  }

  // for para inserir linha
  newMap.each{ chave, valor ->

    agrupamento = setAgrupamentos(p_agrupar,chave,valor)

    linha = [
      idQuebra: chave.naturezaReceita,
      receitaArrecadacaoId: "",
      entidadeID: chave.entidadeID,
      entidadeNome: valor.entidadeNome,
      numeroDoc: valor.numeroDoc,
      naturezaReceita: formatacaoNR(chave.naturezaReceita),
      descricaoReceita: valor.descricaoReceita,
      dataArrecadacao: chave.dataArrecadacao,
      dataRegistro: chave.dataArrecadacao,
      numeroOrgao: "",
      numeroUnidade: "",
      transacaoArrecadacao: "",
      bancoArrecadacao: "",
      siglaBancoArrecadacao: "",
      contaArrecadacao: "",
      digitoArrecadacao: "",
      valorReceita: valor.valorReceita?:0.00,
      valorArrecadado: valor.valorArrecadado?:0.00,
      valorDeduzido: valor.valorDeduzido,
      valorDeducaoRecurso:valor.valorDeducaoRecurso,
      valorAnulacaoReceita: valor.valorAnulacaoReceita,
      valorAnulacaoRecurso: valor.valorAnulacaoRecurso?:valor.valorAnulacaoReceita,
      listaRecursos: valor.listaRecursos,
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]

    linha += agrupamento

    if(isAmbiente){
      utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
    }

    fonte.inserirLinha(linha);

  }
}
retornar fonte;