//FAZER FILTRO DE ENTIDADE;

//Definindo esquema
esquema = [
  idDado           : Esquema.inteiro,  //Long
  tipoDado         : Esquema.caracter, //String
  nomeArquivo      : Esquema.caracter, //String
  sequenciaArquivo : Esquema.inteiro,
  operacao         : Esquema.caracter, //ViewType
  codigoTce        : Esquema.caracter, //String
  dataHoraCriacao  : Esquema.data,     //LocalDateTime
  usuarioCriacao   : Esquema.caracter, //String
  dataHoraAlteracao: Esquema.data,     //LocalDateTime
  usuarioAlteracao : Esquema.caracter, //String
  sistema          : Esquema.caracter, //ViewType
  status           : Esquema.caracter, //ViewType
  ambienteTce      : Esquema.caracter, //ViewType
  registro         : Esquema.caracter, //ViewType
  descricaoNegocio : Esquema.caracter, //String
]

//Definindo a Fonte Dinamica
fonteDinamica = Dados.dinamico.v2.novo(esquema);

dInicial           = (parametros.dataInicial?.valor) ?: ""; 
dFinal             = (parametros.dataFinal?.valor) ?: "" 
lAssuntos          = (parametros.assuntos?.selecionados?.valor) ?: []
lCodigosTce        = (parametros.codigosTce?.selecionados?.valor) ?: []
sAmbienteTce       = (parametros.ambienteTce?.selecionado?.valor) ?: ""
sOperacao          = (parametros.operacao?.selecionado?.valor) ?: ""
sStatus            = (parametros.status?.selecionado?.valor) ?: ""
sRegistrosProprios = (parametros.registrosProprios?.selecionado?.valor) ?: ""

sCriterioControleTCE = "nomeTce elike 'e-Sfinge_TCE-SC'" // and nomeArquivo != 'ControleFonte'"
if (dInicial) {
  sCriterioControleTCE += " and dataHoraCriacao >= '${dInicial.formatar('yyyy-MM-dd')}T00:00:00'"
}
if (dFinal) {
  sCriterioControleTCE += " and dataHoraCriacao <= '${dFinal.formatar('yyyy-MM-dd')}T23:59:59'"
}
imprimir "1 - sCriterioControleTCE: $sCriterioControleTCE"

listaAssuntos = []

if (lAssuntos) {
  lAssuntos = ("" + lAssuntos).expressao(~/[\[\]]/).substituirPor(""); 
  (lAssuntos.tokenize(',')).each{p ->
    listaAssuntos << "'${p.trim()}'"
  }
  
  listaAssuntos = ("" + listaAssuntos).expressao(~/[\[\]]/).substituirPor(""); 
  
  sCriterioControleTCE += " and nomeArquivo in ($listaAssuntos)"  
  imprimir "2 - sCriterioControleTCE: $sCriterioControleTCE"
}

listaCodigosTce = []
if (lCodigosTce) {
  lCodigosTce = ("" + lCodigosTce).expressao(~/[\[\]]/).substituirPor(""); 
  (lCodigosTce.tokenize(',')).each{p ->
    listaCodigosTce << "'${p.trim()}'"
  }
  listaCodigosTce = ("" + listaCodigosTce).expressao(~/[\[\]]/).substituirPor(""); 
  sCriterioControleTCE += " and codigoTce in ($listaCodigosTce)"  
  imprimir "20 - sCriterioControleTCE: $sCriterioControleTCE"
}

if(sAmbienteTce){
  sCriterioControleTCE += " and ambienteTce = '$sAmbienteTce'"  
  imprimir "21 - sCriterioControleTCE: $sCriterioControleTCE"
}
if(sOperacao){
  sCriterioControleTCE += " and operacaoEnvio = '$sOperacao'"  
  imprimir "22 - sCriterioControleTCE: $sCriterioControleTCE"
}
if(sStatus){
  sCriterioControleTCE += " and status = '$sStatus'"
  imprimir "23 - sCriterioControleTCE: $sCriterioControleTCE"
}
filtroUsuario = [{true}]
if(sRegistrosProprios == 'SIM'){
  filtroUsuario = [{it.usuarioCriacao == "${contextoExecucao.usuario.id}"}]
  //sCriterioControleTCE += " and usuarioCriacao = '$contextoExecucao.usuario.id'"
  //imprimir "24 - sCriterioControleTCE: $sCriterioControleTCE"
}

sCamposControleTCE = "nomeTce, idDado, tipoDado, nomeArquivo, operacaoEnvio, codigoTce, dataHoraCriacao, usuarioCriacao, dataHoraAlteracao, usuarioAlteracao, sistema, status, ambienteTce, descricaoNegocio"
sOrdenacaoControleTCE = "nomeArquivo, dataHoraCriacao asc"
Dados.'folha-integracao'.v1.envioEsfinge.busca(criterio: sCriterioControleTCE, campos: sCamposControleTCE, ordenacao: sOrdenacaoControleTCE).collect{ it }.findAll( filtroUsuario ).each{ itemControleTce ->
  
  sDescricaoNegocio = ""
  if(itemControleTce.descricaoNegocio){
    mDescricaoNegocio = JSON.ler(itemControleTce.descricaoNegocio)
    mDescricaoNegocio.each{ sChaveDescricao, sValorDescricao ->
      if (sChaveDescricao == "Codigo interno") { return }
      if (sDescricaoNegocio) {sDescricaoNegocio += ", "}
      sDescricaoNegocio += "<b>" + sChaveDescricao + "</b>" + ": " + sValorDescricao
    }
  }

  sNomeArquivo = "Não definido"
  iSeqArquivo = 99
  switch(itemControleTce.nomeArquivo){
    case "atualizacaoCargo" : 
    	sNomeArquivo = "Atualização de cargo ou função"; 
    	iSeqArquivo = 1;
    break;
    case "atualizacaoCargoComplemento" : 
    	sNomeArquivo = "Atualização do Cargo ou Função - Complemento"; 
        iSeqArquivo = 2;
    break;
    case "quadroVagasEnviar" : 
    	sNomeArquivo = "Quadro de Vagas"; 
        iSeqArquivo = 3;
    break;
    case "concurso" : 
    	sNomeArquivo = "Concurso/Processo Seletivo"; 
        iSeqArquivo = 4;
    break;
    case "prorrogacaoConcurso" : 
    	sNomeArquivo = "Prorrogação do Concurso"; 
        iSeqArquivo = 5;
    break;
    case "alteracaoPosse" : 
    	sNomeArquivo = "Alteração da Posse"; 
        iSeqArquivo = 6;
    break;
    case "servidor" : 
    	sNomeArquivo = "Identificação de Agente Público Ativo/Inativo e Pensionista"; 
        iSeqArquivo = 7;
    break;
    case "ingressoEstatutario" : 
    	sNomeArquivo = "Ingresso Estatutário"; 
        iSeqArquivo = 8;
    break;
    case "ingressoContrato" : 
    	sNomeArquivo = "Ingresso Emprego Público"; 
        iSeqArquivo = 9;
    break;
    case "parecerControleInterno" : 
    	sNomeArquivo = "Parecer do Controle Interno"; 
        iSeqArquivo = 10;
    break;
    case "dadosFuncionaisAgentePublicoAtivo" : 
    	sNomeArquivo = "Dados Funcionais do Agente Público Ativo"; 
        iSeqArquivo = 11;
    break;
    case "dadosVinculoInativo" : 
    	sNomeArquivo = "Dados do Vínculo de Inativo"; 
        iSeqArquivo = 12;
    break;
    case "dadosVinculoPensionista" : 
    	sNomeArquivo = "Dados do Vínculo de Pensionista"; 
        iSeqArquivo = 13;
    break;
    case "componenteFolhaPagamento" : 
    	sNomeArquivo = "Componentes da Folha de Pagamento"; 
        iSeqArquivo = 14;
    break;
    case "folhaPagamento" : 
    	sNomeArquivo = "Folha de Pagamento"; 
        iSeqArquivo = 15;
    break;
  }

  fonteDinamica.inserirLinha([
    idDado           : itemControleTce.idDado,
    tipoDado         : itemControleTce.tipoDado,
    nomeArquivo      : sNomeArquivo, 
    sequenciaArquivo : iSeqArquivo,
    operacao         : itemControleTce.operacaoEnvio == "INCLUIR" ? "Inclusão" : "Cancelamento", 
    codigoTce        : itemControleTce.codigoTce, 
    dataHoraCriacao  : itemControleTce.dataHoraCriacao,
    usuarioCriacao   : itemControleTce.usuarioCriacao,
    dataHoraAlteracao: itemControleTce.dataHoraAlteracao,
    usuarioAlteracao : itemControleTce.usuarioAlteracao,
    sistema          : itemControleTce.sistema,
    status           : (itemControleTce.status == 'SUCESSO'?'Sucesso':'Erro'),
    ambienteTce      : (itemControleTce.ambienteTce == 'PRODUCAO'?'Produção':"Homologação"),
    //registro: (itemControleTce.registro == 'MANUAL'?'Manual':'Automático'),
    descricaoNegocio : sDescricaoNegocio?:"Campos chave inexistentes",
  ]);
}

retornar fonteDinamica
