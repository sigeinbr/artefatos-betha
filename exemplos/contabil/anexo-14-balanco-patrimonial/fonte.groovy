// importando um componente
utilitarios = importar ("utilitarios_contabil_cloud");
def siaficIdentificacao = utilitarios.siaficIdentificacao();

utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";


ATIVOS_EXECUTADOS = { param -> 
  is = false
  switch(param.toUpperCase()) {
    case {it.expressao(~/[eE]xecutad|EXECUTAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[cC]ancelad|CANCELAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[iI]mpugnad|IMPUGNAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[cC]onclu[ií]d|CONCLU[IÍ]D/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[aA]rquivad|ARQUIVAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[aA]provad|APROVAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[aA]provar|APROVAR/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[Cc]omprov|COMPROV/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[hH]omologad|HOMOLOGAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[nN][ãa]o [rR]ecebid|N[ÃA]O RECEBID/).encontrouPadrao()} : is = true ; break ;
  }
  return is
}

PASSIVOS_EXECUTADOS = { param ->
  is = false
  switch(param.toUpperCase()) {
    // case {it.expressao(~/EM EXECUÇÃO/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[eE]xecutad|EXECUTAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[cC]ancelad|CANCELAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[iI]mpugnad|IMPUGNAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[cC]onclu[ií]d|CONCLU[IÍ]D/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[aA]rquivad|ARQUIVAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[aA]provad|APROVAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[aA]provar|APROVAR/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[Cc]omprov|COMPROV/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[hH]omologad|HOMOLOGAD/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[nN][ãa]o [rR]ecebid|N[ÃA]O RECEBID/).encontrouPadrao()} : is = true ; break ;
    case {it.expressao(~/[lL]iquidad|LIQUIDAD/).encontrouPadrao()} : is = true ; break ;
  }
  return is
}


esquema = [
  listaAtivoCirculante: Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero,
  ])),
  listaAtivoNaoCirculante: Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero,
  ])),
  listaPassivoCirculante: Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero,
  ])),
  listaPassivoNaoCirculante: Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero,
  ])),
  listaPatrimonioLiquido: Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero,
  ])),
  listaNiveisRecursos: Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero,
  ])),
  valorAtivoFinanceiro: Esquema.numero,
  valorAtivoPermanente: Esquema.numero,
  valorPassivoFinanceiro: Esquema.numero,
  valorPassivoPermanente: Esquema.numero,
  valorGarantiasRecebidas: Esquema.numero,
  valorDireitosConveniados: Esquema.numero,
  valorDireitosContratuais: Esquema.numero,
  valorOutrosAtivos: Esquema.numero,
  valorGarantiasConcedidas: Esquema.numero,
  valorObrigacoesConveniados: Esquema.numero,
  valorObrigacoesContratuais: Esquema.numero,
  valorOutrosPassivos: Esquema.numero,
  valorAntAtivoFinanceiro: Esquema.numero,
  valorAntAtivoPermanente: Esquema.numero,
  valorAntPassivoFinanceiro: Esquema.numero,
  valorAntPassivoPermanente: Esquema.numero,
  valorAntGarantiasRecebidas: Esquema.numero,
  valorAntDireitosConveniados: Esquema.numero,
  valorAntDireitosContratuais: Esquema.numero,
  valorAntOutrosAtivos: Esquema.numero,
  valorAntGarantiasConcedidas: Esquema.numero,
  valorAntObrigacoesConveniados: Esquema.numero,
  valorAntObrigacoesContratuais: Esquema.numero,
  valorAntOutrosPassivos: Esquema.numero,
  valorAnttotalPotenciaisAtivos: Esquema.numero,
  valorAnttotalPotenciaisPassivos: Esquema.numero,
  valorAnttotalAtivo: Esquema.numero,
  valorAnttotalPassivo: Esquema.numero,
  valorAntsaldoPatrimonial: Esquema.numero,
  somavalorRecursosAnterior: Esquema.numero,
  entidadeId: Esquema.caracter,
  exercicio: Esquema.inteiro,
  configuracaoPlanoContasId: Esquema.caracter,
  somavalorAtivo: Esquema.numero,
  somavalorPassivo: Esquema.numero,
  somavalorAtivoFinanceiro: Esquema.numero,
  somavalorAtivoPermanente: Esquema.numero,
  somavalorPassivoFinanceiro: Esquema.numero,
  somavalorPassivoPermanente: Esquema.numero,
  saldoPatrimonial: Esquema.numero,
  somavalorCompensacoesPassivo: Esquema.numero,
  somavalorCompensacoesAtivo: Esquema.numero,
  somavalorRecursos: Esquema.numero,
  somavalorPatrimonio: Esquema.numero,
  somaAtivoCirculanteAtual: Esquema.numero,
  somaAtivoCirculanteAnoAnt: Esquema.numero,
  somaAtivoNaoCirculanteAtual: Esquema.numero,
  somaAtivoNaoCirculanteAnoAnt: Esquema.numero,
  somaPassivoCirculanteAtual: Esquema.numero,
  somaPassivoCirculanteAnoAnt: Esquema.numero,
  somaPassivoNaoCirculanteAtual: Esquema.numero,
  somaPassivoNaoCirculanteAnoAnt: Esquema.numero,
  somaPatrimonioAtual: Esquema.numero,
  somaPatrimonioAnoAnt: Esquema.numero,
  somaAtivoAtual: Esquema.numero,
  somaAtivoAnoAnt: Esquema.numero,
  somaPassivoAtual: Esquema.numero,
  somaPassivoAnoAnt: Esquema.numero,
  somaTotalPassivoPatrimonioAnoAnt: Esquema.numero,
  somaTotalPassivoPatrimonio: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ])
];

valorEmpenhadoaLiquidarDebito = 0.0;
valorEmpenhadoaLiquidarCredito = 0.0;
valorEmpenhadoaLiquidar = 0.0;
valorDebitoAtivo = 0.0;
valorDebitoPassivo = 0.0;
valorCreditoAtivo = 0.0;
valorCreditoPassivo = 0.0;
valorCreditoAtivoFinanceiro = 0.0;
valorCreditoAtivoPermanente = 0.0;
valorDebitoAtivoFinanceiro = 0.0;
valorDebitoAtivoPermanente = 0.0;
valorCreditoPassivoFinanceiro = 0.0;
valorCreditoPassivoPermanente = 0.0;
valorDebitoPassivoFinanceiro = 0.0;
valorDebitoPassivoPermanente = 0.0;

valorAtivo = 0.0;
valorPassivo = 0.0;
valorRecursos = 0.0;

valorDebitoRecursos = 0.0;
valorCreditoRecursos = 0.0;
valorDebitoPatrimonio = 0.0;
valorCreditoPatrimonio = 0.0;

somavalorAtivo = 0.0;
somavalorPassivo = 0.0;
somavalorAtivoFinanceiro = 0.0;
somavalorAtivoPermanente = 0.0;
somavalorPassivoFinanceiro = 0.0;
somavalorPassivoPermanente = 0.0;
somavalorCompensacoesAtivo = 0.0;
somavalorCompensacoesPassivo = 0.0;
somavalorRecursos = 0.0;
somavalorPatrimonio = 0.0;
saldoPatrimonial = 0.0;

valorGarantiasRecebidas = 0.0;
valorDireitosConveniados = 0.0;
valorDireitosContratuais = 0.0;
valorOutrosAtivos = 0.0;
valorGarantiasConcedidas = 0.0;
valorObrigacoesConveniados = 0.0;
valorObrigacoesContratuais = 0.0;
valorOutrosPassivos = 0.0;

valorAtivoFinanceiro = 0.0;
valorPassivoFinanceiro = 0.0;
valorAtivoPermanente = 0.0;
valorPassivoPermanente = 0.0;

valorAntAtivoFinanceiro = 0.0;
valorAntAtivoPermanente = 0.0;
valorAntPassivoFinanceiro = 0.0;
valorAntPassivoPermanente = 0.0;
valorAntGarantiasRecebidas = 0.0;
valorAntDireitosConveniados = 0.0;
valorAntDireitosContratuais = 0.0;
valorAntOutrosAtivos = 0.0;
valorAntGarantiasConcedidas = 0.0;
valorAntObrigacoesConveniados = 0.0;
valorAntObrigacoesContratuais = 0.0;
valorAntOutrosPassivos = 0.0;
valorAnttotalAtivo = 0.0;
valorAnttotalPassivo = 0.0;
valorAntsaldoPatrimonial = 0.0;
valorAnttotalPotenciaisAtivos = 0.0;
valorAnttotalPotenciaisPassivos = 0.0;
somaAtivoCirculanteAtual = 0.0;
somaAtivoCirculanteAnoAnt = 0.0;
saldoAtual = 0.0;
somaAtivoNaoCirculanteAtual= 0.0;
somaAtivoNaoCirculanteAnoAnt= 0.0;
somaPassivoCirculanteAtual= 0.0;
somaPassivoCirculanteAnoAnt= 0.0;
somaPassivoNaoCirculanteAtual= 0.0;
somaPassivoNaoCirculanteAnoAnt= 0.0;
somaPatrimonioAtual= 0.0;
somaPatrimonioAnoAnt= 0.0;
somaAtivoAtual = 0.0;
somaAtivoAnoAnt = 0.0;
somaPassivoAtual = 0.0;
somaPassivoAnoAnt = 0.0;
somaTotalPassivoPatrimonioAnoAnt = 0.0;
somaTotalPassivoPatrimonio = 0.0;
somavalorRecursosAnterior = 0.0;
somaPassivo = 0.0;
valorPassivoContas = 0.0;

fonteDinamica = Dados.dinamico.v2.novo(esquema)

mascara = "";
descricaoConta = "";

// Organiza os parâmetros inseridos pelo usuário
entidade = parametros.entidade?.valor?:nulo;
exercicio = parametros.exercicio?.valor?:nulo;
consolidado = parametros.consolidado.selecionado.valor;
mes = parametros.mes.valor;
mes = Numeros.numero(mes);
nivel = Integer.valueOf(parametros.nivel.selecionado.valor);
codigoAssinatura = parametros.assinatura?.selecionado?.valor?:nulo;
emitirAnoAnt = parametros.emitirAnoAnt?.selecionado?.valor?:nulo;
emitirSuperavit = parametros.emitirSuperavit?.selecionado?.valor?:nulo;
exercicioAnt = (exercicio - 1);
descIntra = parametros.descIntra?.selecionado?.valor?:nulo;
retirarIntra = 'N';

p_demonstrarRecursoNivel = parametros?.p_demonstrarRecursoNivel?.valor?:null;
isRecursoByNivel = (p_demonstrarRecursoNivel ? true : false);

if(mes > 12){
  suspender("\n[ERRO] - O argumento 'Até o Mês', deve ser compreendido entre 1 e 12!")
}

dataIni = Datas.data(exercicio, 1, 1).format("yyyy-MM-dd");
mesAux = mes + 1;
se(mes != 12){
  dataFin = (Datas.data(exercicio, mesAux, 1) - 1.dia).format("yyyy-MM-dd");
}senao{
  dataFin = "$exercicio-$mes-31"
}

listaEntidades =[];

se((consolidado =='S') || ((consolidado =='N') && (entidade == nulo))){
  retirarIntra = 'S'
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id")){ e->
    listaEntidades << e.id
  }
}senao{
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id",criterio: "id in ($entidade)")){ e->
    listaEntidades << e.id
  }
}
listaEntidadesLimpa = "";
listaEntidadesLimpa = listaEntidades;
listaEntidadesLimpa = Caracteres.esquerda(""+listaEntidadesLimpa,500)
listaEntidadesLimpa = Caracteres.substituir(listaEntidadesLimpa,"]", "");
listaEntidadesLimpa = Caracteres.substituir(listaEntidadesLimpa,"[", "");

listaNiveisAtivo = [];
listaNiveisPassivo = [];
listaNiveisAtivoFinanceiro = [];
listaNiveisAtivoPermanente = [];
listaNiveisPassivoFinanceiro = [];
listaNiveisPassivoPermanente = [];
listaNiveisPassivoCompensacao = [];
listaNiveisAtivoCompensacao = [];
listaNiveisRecursos = [];
listaNiveisPatrimonio = [];
listaAtivoCirculante = [];
mapaNiveis = [:];
mapaBP = [:];
mapaRecurso = [:];
listaAtual = [];
listaRecursos = [];

//? @CON-143211: Criada a possibilidade de demonstração do recurso com base no nível
def mapRecursos = utilitarioCadastral.getRecursos(exercicio,"numero");
def mapNiveisRecursos = utilitarioCadastral.getRecursosNiveis(exercicio);

def maxNivelRecurso = (isRecursoByNivel ? (mapNiveisRecursos.isEmpty() ? 0 : mapNiveisRecursos.keySet().max()) : 0);
def qtdDigitosAteNivel = (isRecursoByNivel ? (mapNiveisRecursos[p_demonstrarRecursoNivel.toInteger()]?.digitosAteNivel ?: 0) : 0);
def totalDigitosMaxNivel = (isRecursoByNivel ? (mapNiveisRecursos[maxNivelRecurso]?.digitosAteNivel ?: 0) : 0);


mascaraTeste = "";
/*FONTE CONFIGURACAO PLANO DE CONTAS*/
configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao;
criterioPlanoContas = "entidade.id in ($listaEntidadesLimpa) and exercicio.ano = $exercicio";
camposPlanoContas = "configuracao.id,entidade.id";

percorrer(configPlanoContas.busca(criterio: criterioPlanoContas, campos: camposPlanoContas)){ config ->

  if(config.configuracao.id == 0 || config.configuracao.id == null) continuar();
  //identifica o plano de conta de cada Entidade para inserir as contas no MAPA
  configPlano = config.configuracao.id;
  /*----------INICIO - GET MAIOR NÍVEL DO PLANO DE CONTAS----------*/
  nivelPlanoContas = utilitarios.getNivelPlanoContas(configPlanoContasId: configPlano);
  if(nivelPlanoContas == false) continuar(); // quando não tiver contas no plano de contas parte para proximo
  if(nivel > nivelPlanoContas){
    nivel = nivelPlanoContas
  }

  /*----------FIM - GET MAIOR NÍVEL DO PLANO DE CONTAS----------*/

  /*FONTE CONTAS CONTABEIS / CRIA O MAPA COM TODAS AS CONTAS*/
  camposContas = "configuracao.id, mascara, mascaraFormatada, mascaraFormatadaReduzida, descricao, nivel";
  criterioContas = "(mascara like '1%' or mascara like '2%' or mascara like '8%') and nivel >=2 and nivel <= $nivel and configuracao.id = $configPlano";

  //monta o critério para não retornar as contas intra OFSS quando for consolidado (ignora as contas com 5º dígito igual a "2")
  se (descIntra == 'S'){
    criterioContas = "(mascara like '1%' or mascara like '2%' or mascara like '8%') and nivel >=2 and nivel <= $nivel and configuracao.id = $configPlano and mascara not like '????2*'";
  }

  ordenacaoContas = "mascara asc";
  contasContabil = Dados.contabilidade.v1.contaContabil;

  percorrer(contasContabil.busca(campos: camposContas, criterio: criterioContas, ordenacao: ordenacaoContas)){ contasContabil ->

    mascaraLimpa = contasContabil.mascaraFormatadaReduzida.substituir(".","");
    mascaraTeste = contasContabil.mascaraFormatadaReduzida;

    se (Caracteres.tamanho(mascaraLimpa) == 2){
      descricaoConta = contasContabil.descricao;
    }senao{
      descricaoConta = Caracteres.repetir("  ", Caracteres.tamanho(mascaraLimpa)) + contasContabil.descricao
    }

    chaveBP = [
      chaveUnica: mascaraLimpa
    ];

    se(!mapaBP[chaveBP]){
      mapaBP[chaveBP] = [
        mascara: mascaraLimpa,
        descricao: descricaoConta,
        saldoAtual: 0.0,
        saldoAnoAnt: 0.0
      ];
    }
  }
}

/***** RECURSOS *****/

mascaraRecurso = "";
tamanhoMascaraRecursoOficial = 0;
/*FONTE CONFIGURACAO Recurso*/
configParametros = Dados.contabilidade.v1.parametrosOrcamentarios;
criterioParametros = "exercicio.ano = $exercicio";
camposParametros = "configRecurso(id,emUso)";

percorrer(configParametros.busca(criterio: criterioParametros, campos: camposParametros)){ config ->
  //identifica o plano de conta de cada Entidade para inserir as contas no MAPA
  configRecurso = config.configRecurso.id;

  /*FONTE CONTAS CONTABEIS / CRIA O MAPA COM TODAS OS RECURSOS*/
  camposRecursos = "id,numero,numeroFormatado, numeroFormatadoReduzido, descricao, nivel";
  criterioRecursos = "configuracao.id = $configRecurso";
  ordenacaoRecursos = "numero asc";
  recursos = Dados.contabilidade.v1.recursos;

  percorrer(recursos.busca(campos: camposRecursos, criterio: criterioRecursos, ordenacao: ordenacaoRecursos)){ recursos ->

    mascaraLimpa = recursos.numero.substituir(".","");
    mascaraTeste = recursos.numero;
    descricaoRecurso = recursos.descricao;
    listaRecursos << recursos.numero;
    tamanhoMascaraRecursoOficial = mascaraLimpa.size();

    if(isRecursoByNivel) {
      mascaraLimpa = mascaraLimpa.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
      descricaoRecurso = mapRecursos[mascaraLimpa]?.descricao?:"";
    }

    chaveRecurso = [
      chaveUnica: mascaraLimpa
    ];

    se(!mapaRecurso[chaveRecurso]){
      mapaRecurso[chaveRecurso] = [
        mascara: mascaraLimpa,
        descricao: descricaoRecurso,
        saldoAtual: 0.0,
        saldoAnoAnt: 0.0,
        mascarasConsolidadasPorPrefixo: []
      ];
    }
  }
}
listaRecursos = listaRecursos.unique();

/*ACHA UMA ENTIDADE QUE EXISTA DENTRO DO CSV PARA UTILIZAR DE PARÂMETRO PARA A FONTE DE CSV*/
entidadeConsolidado = "";
entidades = Dados.contabilidade.v1.entidades;
camposEntidade = "nome,id"
achouEntidade = "false";

def lEntidades = listaEntidades.collect{it.toString()}

percorrer(listaEntidades) { e ->
  idCorrente = e;
  se(achouEntidade=="true"){
    parar();
  }senao{
    fonteCSV = Dados.contabilidade.v1.fonteDadosBalancoPatrimonialAnoAnterior;
    camposFonteCSV = "entidade,exercicio,mes,linha,chave,valor";
    validacaoValor = fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: exercicioAnt], campos: "valor", primeiro:true).valor?:"0.00"
    if(validacaoValor != "0.00" && validacaoValor != "0"){
      percorrer(fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: exercicioAnt],campos:camposFonteCSV)){ entidadeCSV->
        if(lEntidades.contains(entidadeCSV.entidade.toString())){
          entidadeConsolidado = idCorrente;
          achouEntidade = "true";
          parar()
        }
      }
    }
  }
}

if(achouEntidade == "false") {
  percorrer(entidades.busca(campos: camposEntidade)){ entidadeFonte ->
    idCorrente = entidadeFonte.id
    se(achouEntidade=="true"){
      parar();
    }senao{
      fonteCSV = Dados.contabilidade.v1.fonteDadosBalancoPatrimonialAnoAnterior;
      camposFonteCSV = "entidade,exercicio,mes,linha,chave,valor";
      validacaoValor = fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: exercicioAnt], campos: "valor", primeiro:true).valor?:"0.00"
      if(validacaoValor != "0.00" && validacaoValor != "0"){
        percorrer(fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: exercicioAnt], campos:camposFonteCSV)){ entidadeCSV->
          if(lEntidades.contains(entidadeCSV.entidade.toString())){
            entidadeConsolidado = idCorrente;
            achouEntidade = "true";
            parar()
          }
        }
      }
    }
  }
}

se(entidadeConsolidado == ""){entidadeConsolidado = idCorrente} // se realmente não existir nenhuma entidade no CSV, o ultimo idCorrente será o utilizado para acessar a fonte do CSV;

/*FONTE CSV*/
balanceteBPAnoAnt = Dados.contabilidade.v1.fonteDadosBalancoPatrimonialAnoAnterior;
camposBPAnoAnt = "entidade, exercicio, mes, linha, chave, intraOfss, valor";
ordenacaoBP = "chave asc";

p_BPAnoAnt = [
  exercicio: exercicioAnt,
  entidadeId: entidadeConsolidado
];

balanceteBPAnoAnt = balanceteBPAnoAnt.busca(campos: camposBPAnoAnt,
                                            ordenacao: ordenacaoBP,
                                            parametros: p_BPAnoAnt);

se ((consolidado =='S') || ((consolidado =='N') && (entidade == nulo))) {
  retirarIntra = 'S'
}

se (emitirAnoAnt == 'S'){
  //Percorre a fonte de Anos Anteriores
  percorrer(balanceteBPAnoAnt){ anoAnt ->

    //Variaveis
    mesAnt = Numeros.numero(anoAnt.mes);
    mascaraAnoAnt = anoAnt.chave;
    linhaAnoAnt = anoAnt.linha;
    ehIntraOFSS = anoAnt.intraOfss;
    valorAnoAnt = Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    entidadeAnoAnt = Integer.valueOf(anoAnt.entidade);

    se((Integer.valueOf(anoAnt.exercicio) != exercicioAnt)){
      continuar();
    }

    se((Integer.valueOf(anoAnt.entidade) != listaEntidades.find{item -> item == Integer.valueOf(anoAnt.entidade)})){
      continuar();
    }

    //Não carrega as contas intras OFSS quando consolidado.
    se ((descIntra == 'S') && (ehIntraOFSS =='S')){
      continuar()
    }

    /*QUADRO ATIVO E PASSIVO FINANCEIRO E PERMANENTE*/

    se (mascaraAnoAnt == "ATIVO_FINANCEIRO"){
      valorAntAtivoFinanceiro = valorAntAtivoFinanceiro + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "ATIVO_PERMANENTE"){
      valorAntAtivoPermanente = valorAntAtivoPermanente + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "PASSIVO_FINANCEIRO"){
      valorAntPassivoFinanceiro = valorAntPassivoFinanceiro + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "PASSIVO_PERMANENTE"){
      valorAntPassivoPermanente = valorAntPassivoPermanente + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "GARANTIAS_CONTRAGARANTIAS_RECEBIDAS"){
      valorAntGarantiasRecebidas = valorAntGarantiasRecebidas + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "DIREITOS_CONVENIADOS"){
      valorAntDireitosConveniados = valorAntDireitosConveniados + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "DIREITOS_CONTRATUAIS"){
      valorAntDireitosContratuais = valorAntDireitosContratuais + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "OUTROS_ATOS_POTENCIAIS_ATIVOS"){
      valorAntOutrosAtivos = valorAntOutrosAtivos + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "GARANTIAS_CONTRAGARANTIAS_CONCEDIDAS"){
      valorAntGarantiasConcedidas = valorAntGarantiasConcedidas + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "OBRIGACOES_CONVENIADAS"){
      valorAntObrigacoesConveniados = valorAntObrigacoesConveniados + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "OBRIGACOES_CONTRATUAIS"){
      valorAntObrigacoesContratuais = valorAntObrigacoesContratuais + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }
    se (mascaraAnoAnt == "OUTROS_ATOS_POTENCIAIS_PASSIVOS"){
      valorAntOutrosPassivos = valorAntOutrosPassivos + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }

    se (mascaraAnoAnt.subTexto(0,2) in ["11","12","21","22","23"]){
      chaveBP = [
        //chaveUnica: mascaraAnoAnt.take(3) //! @CON-123394 - tivemos que voltar o modo como era antes, visto que o take fazia duplicar o valor das contas analiticas junto as sinteticas, caso volte algum chamado nesse sentido, vamos ter que tever isso;
        chaveUnica: mascaraAnoAnt
      ];

      se(mapaBP[chaveBP]){

        mapaBP[chaveBP] << [
          saldoAnoAnt: mapaBP[chaveBP].saldoAnoAnt + valorAnoAnt
        ];
      }senao{

        se(!mascaraAnoAnt in listaRecursos){

          mapaBP[chaveBP] = [
            mascara: mascaraAnoAnt,
            descricao: "EXISTE SOMENTE NO CSV",
            saldoAtual: 0.0,
            saldoAnoAnt: valorAnoAnt
          ];
        }

      }
    }
    if(mascaraAnoAnt.size() == 3){ //! @CON-124526: vamos pegar apenas o nivel 3 para computar os totalizadores, desta forma vamos sempre contar que os dados estejam corretos nos niveis 3, totalizadores sempre em dia.
      mascaraSintetica = mascaraAnoAnt.subTexto(0,2);
      se (mascaraSintetica in ["11","12","21","22","23"]){
        chaveBP = [
          chaveUnica: mascaraSintetica
        ];

        se(mapaBP[chaveBP]){
          mapaBP[chaveBP] << [
            saldoAnoAnt: mapaBP[chaveBP].saldoAnoAnt + valorAnoAnt
          ];
        }senao{
          mapaBP[chaveBP] = [
            mascara: mascaraSintetica,
            descricao: "EXISTE SOMENTE NO CSV",
            saldoAtual: 0.0,
            saldoAnoAnt: valorAnoAnt
          ];
        }
      }
    }

    // MAPA PARA OS RECURSOS
    se (mascaraAnoAnt.subTexto(0,2) in ["01","02","03"] || mascaraAnoAnt in listaRecursos){

      if(isRecursoByNivel) {
        mascaraAnoAnt = mascaraAnoAnt.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
      }

      chaveRecurso = [
        chaveUnica: mascaraAnoAnt
      ];

      se(mapaRecurso[chaveRecurso]){
        mapaRecurso[chaveRecurso] << [
          saldoAnoAnt: mapaRecurso[chaveRecurso].saldoAnoAnt + valorAnoAnt
        ];
      }senao{
        novaMascaraAnoAnt = mapaRecurso.values().find{ it.mascara.subTexto(0, mascaraAnoAnt.size()) == mascaraAnoAnt }?.mascara
        chaveRecurso = [
          chaveUnica: novaMascaraAnoAnt
        ];
        se(mapaRecurso[chaveRecurso]){
          se(!(mascaraAnoAnt in mapaRecurso[chaveRecurso].mascarasConsolidadasPorPrefixo)){
            mapaRecurso[chaveRecurso].mascarasConsolidadasPorPrefixo << mascaraAnoAnt;
          }
          mapaRecurso[chaveRecurso] << [
            saldoAnoAnt: mapaRecurso[chaveRecurso].saldoAnoAnt + valorAnoAnt
          ];
        }senao{
          chaveRecurso = [
            chaveUnica: mascaraAnoAnt
          ];
          descricaoRecursoNaoEncontrado = (tamanhoMascaraRecursoOficial > 0 && mascaraAnoAnt.size() != tamanhoMascaraRecursoOficial) ?
            "RECURSO NÃO EXISTENTE - código informado com ${mascaraAnoAnt.size()} caractere(s), catálogo atual utiliza ${tamanhoMascaraRecursoOficial}" :
            "RECURSO NÃO EXISTENTE";
          mapaRecurso[chaveRecurso] = [
            mascara: mascaraAnoAnt,
            descricao: descricaoRecursoNaoEncontrado,
            saldoAtual: 0.0,
            saldoAnoAnt: valorAnoAnt,
            mascarasConsolidadasPorPrefixo: []
          ];
        }
      }
    }
  }
}


/***** TOTAIS ***/
valorAnttotalAtivo = valorAntAtivoFinanceiro + valorAntAtivoPermanente;
valorAnttotalPassivo = valorAntPassivoFinanceiro + valorAntPassivoPermanente;
valorAntsaldoPatrimonial = valorAnttotalAtivo - valorAnttotalPassivo;
valorAnttotalPotenciaisAtivos = valorAntGarantiasRecebidas + valorAntDireitosConveniados + valorAntDireitosContratuais + valorAntOutrosAtivos;
valorAnttotalPotenciaisPassivos = valorAntGarantiasConcedidas + valorAntObrigacoesConveniados + valorAntObrigacoesContratuais + valorAntOutrosPassivos;
/***** FIM ***/

/********************FIM CSV ********************/

percorrer (listaEntidades){ entidades ->

  fonteBP = Dados.contabilidade.v1.balanceteMensalContaCorrente;

  camposBP = "conta(mascara,mascaraFormatada,mascaraReduzidaFormatada,descricao,tipo,nivel),mes,identificacao,valorDebito,valorCredito,"
  camposBP += "contaCorrente(componentes(posicao,propriedade,valor),lote,descricao)";

  p_configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id =" +entidades+ " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro: true).configuracao?.id?:0;

  // Cria variável organizando a ordenação da busca na fonte do balancete de verificação
  ordenacaoBP = "conta.mascara asc";

  // Cria variável atribuindo os valores dos parâmetros que são passados para a fonte.
  p_BP =  [exercicio: exercicio,
           entidadeId: entidades,
           configuracaoPlanoContasId: p_configPlanoContas ]

  criterioBP = "(((conta.mascara like '1*') or (conta.mascara like '2*') or (conta.mascara like '82111*')) and data >= $dataIni and data <= $dataFin) and (descricao = 'Indicador de superávit financeiro' or descricao = 'Destinação de recurso')"

  //monta o critério para não retornar as contas intra OFSS quando for consolidado (ignora as contas com 5º dígito igual a "2")
  se (descIntra == 'S'){
    criterioBP = "(((conta.mascara like '1*') or (conta.mascara like '2*') or (conta.mascara like '82111*')) and data >= $dataIni and data <= $dataFin and conta.mascara not like '????2*') and (descricao = 'Indicador de superávit financeiro' or descricao =  'Destinação de recurso')";
  }

  //percorre a fonte de dados para busca das contas do BP.
  balanceteBP = fonteBP.busca(campos: camposBP,
                              criterio: criterioBP,
                              ordenacao: ordenacaoBP,
                              parametros: p_BP);

  percorrer(balanceteBP){ bPatrimonial ->

    atributoContaCorrente = bPatrimonial.contaCorrente.componentes.propriedade;
    atributoContaCorrente = (""+atributoContaCorrente).substituir("[","").substituir("]","");
    valorComponenteContaCorrente = bPatrimonial.contaCorrente.componentes.valor;
    valorComponenteContaCorrente = (""+valorComponenteContaCorrente).substituir("[","").substituir("]","");
    descricaoContaCorrente = bPatrimonial.contaCorrente.descricao;
    valorComponentePosicao = bPatrimonial.contaCorrente.componentes.posicao;
    valorComponentePosicao = (""+valorComponentePosicao).substituir("[","").substituir("]","");

    idConta = bPatrimonial.conta.id;
    mascaraLimpa = bPatrimonial.conta.mascara;

    /*************************************Quadro ATIVO E PASSIVO FINANCEIROS E PERMANENTES **************************************/

    //Ativo Financeiro
    se (bPatrimonial.conta.mascara.subTexto(0,1) == "1" && 
        atributoContaCorrente == "Atributo" &&
        descricaoContaCorrente == "Indicador de superávit financeiro" &&
        valorComponenteContaCorrente == "F"){
      valorAtivoFinanceiro = valorAtivoFinanceiro + Numeros.arredonda((bPatrimonial.valorDebito - bPatrimonial.valorCredito),2);
    }

    //Ativo Permanente
    se (bPatrimonial.conta.mascara.subTexto(0,1) == "1" && 
        atributoContaCorrente == "Atributo" &&
        descricaoContaCorrente == "Indicador de superávit financeiro" &&
        valorComponenteContaCorrente == "P"){
      valorAtivoPermanente = valorAtivoPermanente + Numeros.arredonda((bPatrimonial.valorDebito - bPatrimonial.valorCredito),2);
    }

    //Passivo Financeiro
    se (bPatrimonial.conta.mascara.subTexto(0,2) in ["21","22"] && 
        atributoContaCorrente == "Atributo" &&
        descricaoContaCorrente == "Indicador de superávit financeiro" &&
        valorComponenteContaCorrente == "F"){
      valorPassivo = valorPassivo + Numeros.arredonda((bPatrimonial.valorCredito - bPatrimonial.valorDebito),2);
    }

    //Passivo Permanente
    se (bPatrimonial.conta.mascara.subTexto(0,2) in ["21","22"] && 
        atributoContaCorrente == "Atributo" &&
        descricaoContaCorrente == "Indicador de superávit financeiro" &&
        valorComponenteContaCorrente == "P"){
      valorPassivoPermanente = valorPassivoPermanente + Numeros.arredonda((bPatrimonial.valorCredito - bPatrimonial.valorDebito),2);
    }
    /*************************************FIM Quadro ATIVO E PASSIVO FINANCEIROS E PERMANENTES **************************************/

    //Quadro Recursos

    se (
      bPatrimonial.conta.mascara.subTexto(0,5) == "82111" &&
      descricaoContaCorrente == "Destinação de recurso"
    )
    {
      posicao = bPatrimonial.contaCorrente.componentes.posicao[0];
      valorRecursos = bPatrimonial.contaCorrente.componentes.valor[0];
      posicao2 = bPatrimonial.contaCorrente.componentes.posicao[1];
      descRecursos = bPatrimonial.contaCorrente.componentes.valor[1];

      // mascaraLimpa é sempre recalculada nesta linha, nunca herdada de uma linha anterior
      se (posicao.equals(1)) {
        mascaraLimpa = valorRecursos;

        if(isRecursoByNivel) {
          mascaraLimpa = mascaraLimpa.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
        }

      } senao {
        se (posicao2.equals(1)) {
          mascaraLimpa = descRecursos;
        } senao {
          mascaraLimpa = "RECURSO SEM CÓDIGO NA CONTACORRENTE";
        }
      }

      chaveRecurso = [
        chaveUnica: mascaraLimpa
      ];

      // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
      se(mapaRecurso[chaveRecurso]) {
        mapaRecurso[chaveRecurso] << [
          saldoAtual: mapaRecurso[chaveRecurso].saldoAtual + Numeros.arredonda((bPatrimonial.valorCredito - bPatrimonial.valorDebito),2),
        ];
      } senao {
        novaMascara = mapaRecurso.values().find{ it.mascara.subTexto(0, mascaraLimpa.size()) == mascaraLimpa }?.mascara
        chaveRecurso = [
            chaveUnica: novaMascara
        ];
        if(mapaRecurso[chaveRecurso]){
            se(!(mascaraLimpa in mapaRecurso[chaveRecurso].mascarasConsolidadasPorPrefixo)){
              mapaRecurso[chaveRecurso].mascarasConsolidadasPorPrefixo << mascaraLimpa;
            }
            mapaRecurso[chaveRecurso] << [
             saldoAtual: mapaRecurso[chaveRecurso].saldoAtual + Numeros.arredonda((bPatrimonial.valorCredito - bPatrimonial.valorDebito),2),
            ];
        }else{
            chaveRecurso = [
                chaveUnica: mascaraLimpa
            ];
            descricaoRecursoNaoEncontrado = (tamanhoMascaraRecursoOficial > 0 && mascaraLimpa.size() != tamanhoMascaraRecursoOficial) ?
              "RECURSO NÃO EXISTENTE - código informado com ${mascaraLimpa.size()} caractere(s), catálogo atual utiliza ${tamanhoMascaraRecursoOficial}" :
              "RECURSO NÃO EXISTENTE";
            mapaRecurso[chaveRecurso] = [
                mascara: mascaraLimpa,
                descricao: descricaoRecursoNaoEncontrado,
                saldoAtual: Numeros.arredonda((bPatrimonial.valorCredito - bPatrimonial.valorDebito),2),
                saldoAnoAnt: 0.0,
                mascarasConsolidadasPorPrefixo: []
            ];
        }
      }
    }
  }

  //}
  /*** SOMATÓRIOS ****/

  somavalorAtivo = valorAtivoFinanceiro + valorAtivoPermanente;
  somaPassivo = valorPassivo + valorPassivoPermanente;

  //Declaração das variáveis do Balancete Dinâmico
  camposDinamicos = "contasSuperiores(id,mascara,descricao,nivel), conta(id,tipo,nivel,descricao,mascaraReduzidaFormatada), saldoAnterior, totalDebito, totalCredito, saldoAtual";

  p_configPlanoContasDinamicos = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id =" +entidades+ " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro: true).configuracao?.id?:0; 

  // Cria variável organizando a ordenação da busca na fonte do balancete de verificação
  ordenacaoDinamicos = "conta.mascara asc";

  // Cria variável atribuindo os valores dos parâmetros que são passados para a fonte.
  p_Dinamicos =  [exercicio: exercicio,
                  entidadeId: entidades,
                  configuracaoPlanoContasId: p_configPlanoContasDinamicos,
                  dataInicial:dataIni,
                  dataFinal: dataFin]

  criterioDinamicos = "(((conta.mascara like '1*' or conta.mascara like '2*') and conta.nivel >=2 and conta.nivel <= $nivel) or (conta.mascara like '8*') or (conta.mascara like '3*') or (conta.mascara like '4*'))";

  //monta o critério para não retornar as contas intra OFSS quando for consolidado (ignora as contas com 5º dígito igual a "2")
  se (descIntra == 'S'){
    criterioDinamicos = "((((conta.mascara like '1*' or conta.mascara like '2*') and conta.nivel >=2 and conta.nivel <= $nivel) or (conta.mascara like '8*') or (conta.mascara like '3*') or (conta.mascara like '4*')) and conta.mascara not like '????2*')";
  }

  //percorre a fonte de dados para busca das contas do balancete Dinâmico
  fonteBalancete = Dados.contabilidade.v1.balanceteDinamico;
  dadosBalanceteDinamico = fonteBalancete.busca(campos: camposDinamicos,
                                                criterio: criterioDinamicos,
                                                ordenacao: ordenacaoDinamicos,
                                                parametros: p_Dinamicos);

  percorrer(dadosBalanceteDinamico){ itemDinamico ->

    saldoAtual = 0.0;
    saldoAtual = Numeros.arredonda(itemDinamico.totalCredito,2);
    nivelConta = nivel;
    idConta = itemDinamico.conta.id
    mascara = Caracteres.substituir(itemDinamico.conta.mascaraReduzidaFormatada, ".", "")
    mascaraDinamico = mascara;
    mascaraLimpa1 = "";
    mascaraLimpa2 = "";
    mascaraLimpa3 = "";
    mascaraLimpa4 = "";
    mascaraLimpa5 = "";
    tipo = itemDinamico.conta.tipo;

    /*************************************Quadro COMPENSAÇÕES **************************************/
    descricaoContaPai = itemDinamico?.contasSuperiores[0]?.descricao?:""
    descConta = itemDinamico?.conta?.descricao?:""
    isAnalitica = (itemDinamico.conta.tipo == "A") ? true : false
    //Garantias e Contragarantias recebidas
    // se (mascaraDinamico.subTexto(0,4) == "8111" && mascaraDinamico.subTexto(7,2) == "01") {
    //(ATIVOS_EXECUTADOS(descricaoContaPai) == true ||
    if(mascaraDinamico =~/^81.*/ && isAnalitica){

      if (mascaraDinamico.subTexto(0,4) == "8111" && ATIVOS_EXECUTADOS(descConta) == false){ // ATIVOS_EXECUTADOS
        valorGarantiasRecebidas = valorGarantiasRecebidas + Numeros.arredonda(itemDinamico.saldoAtual*-1,2)
      }

      //Direitos Conveniados e outros instrumentos congêneres
      if (mascaraDinamico.subTexto(0,4) == "8112" && ATIVOS_EXECUTADOS(descConta) == false) {
        valorDireitosConveniados = valorDireitosConveniados + Numeros.arredonda(itemDinamico.saldoAtual*-1,2)
      } 
      
      //Direitos Contratuais
      if (mascaraDinamico.subTexto(0,4) == "8113" && ATIVOS_EXECUTADOS(descConta) == false) {
        valorDireitosContratuais = valorDireitosContratuais + Numeros.arredonda(itemDinamico.saldoAtual*-1,2)
      }

      //Outros atos potenciais ativos
      if (mascaraDinamico.subTexto(0,4) == "8119" && ATIVOS_EXECUTADOS(descConta) == false) {
        valorOutrosAtivos = valorOutrosAtivos + Numeros.arredonda(itemDinamico.saldoAtual*-1,2)
      }

      //Garantias e Contragarantias concedidas
      if (mascaraDinamico.subTexto(0,4) == "8121" && PASSIVOS_EXECUTADOS(descConta) == false) {
        valorGarantiasConcedidas = valorGarantiasConcedidas + Numeros.arredonda(itemDinamico.saldoAtual*-1,2)
      }

      // Obrigações Conveniados e outros instrumentos congêneres
      if (mascaraDinamico.subTexto(0,4) == "8122" && PASSIVOS_EXECUTADOS(descConta) == false) {
        valorObrigacoesConveniados = valorObrigacoesConveniados + Numeros.arredonda(itemDinamico.saldoAtual*-1,2)
      }

      //Obrigacoes Contratuais
      if (mascaraDinamico.subTexto(0,4) == "8123" && (mascaraDinamico.subTexto(5,4) == "0902" || (PASSIVOS_EXECUTADOS(descConta) == false && descConta.expressao(~/[Ee]xecu[cç][aã]o|EXECU[CÇ][AÃ]O/).encontrouPadrao() == false))) {
        valorObrigacoesContratuais = valorObrigacoesContratuais + Numeros.arredonda(itemDinamico.saldoAtual*-1,2)
      }

      //Outros atos potenciais passivos
      if (mascaraDinamico.subTexto(0,4) == "8129" && PASSIVOS_EXECUTADOS(descConta) == false) {
        valorOutrosPassivos = valorOutrosPassivos + Numeros.arredonda(itemDinamico.saldoAtual*-1,2)
      }

    }
    /*************************************FIM Quadro COMPENSAÇÕES **************************************/

    /*************INICIO DO DEXPARA PARA AS CONTAS DE VPD E VPA ***************************/
    /*2371101: saldo das contas com máscara 4xxx1 (-) saldo das contas com máscara 3xxx1
      2371201: saldo das contas com máscara 4xxx2 (-) saldo das contas com máscara 3xxx2
      2371301: saldo das contas com máscara 4xxx3 (-) saldo das contas com máscara 3xxx3
      2371401: saldo das contas com máscara 4xxx4 (-) saldo das contas com máscara 3xxx4
      2371501: saldo das contas com máscara 4xxx5 (-) saldo das contas com máscara 3xxx5*/

    se ((mascara.subTexto(0,1) in ["3","4"] && mascara.subTexto(4,1) in ["1","2","3","4","5"] && tipo == "A" && descIntra == "N")||
        (mascara.subTexto(0,1) in ["3","4"] && mascara.subTexto(4,1) in ["1","3","4","5"] && tipo == "A" && descIntra == "S")){  
      se (nivelConta >= 2){
        mascaraLimpa1 = "23"
      }
      se (nivelConta >= 3){
        mascaraLimpa2 = "237"
      }
      se (nivelConta >= 4){
        mascaraLimpa3 = "2371"
      }
    }

    se (mascara.subTexto(0,1) in ["3","4"] && mascara.subTexto(4,1) in ["1","2","3","4","5"] && tipo == "A" && nivelConta >= 5){

      switch(mascara.subTexto(4,1)) {
        case "1": mascaraLimpa4 = "23711"
        break
        case "2": mascaraLimpa4 = "23712"
        break
        case "3": mascaraLimpa4 = "23713"
        break
        case "4": mascaraLimpa4 = "23714"
        break
        case "5": mascaraLimpa4 = "23715"
        break
        default: mascaraLimpa4 = ""
      }
    }

    se (mascara.subTexto(0,1) in ["3","4"] && mascara.subTexto(4,1) in ["1","2","3","4","5"] && tipo == "A" && nivelConta >= 6){

      switch(mascara.subTexto(4,1)) {

        case "1": mascaraLimpa5 = "2371101"
        break
        case "2": mascaraLimpa5 = "2371201"
        break
        case "3": mascaraLimpa5 = "2371301"
        break
        case "4": mascaraLimpa5 = "2371401"
        break
        case "5": mascaraLimpa5 = "2371501"
        break
        default: mascaraLimpa5 = ""
      }
    }

    se (Caracteres.tamanho(mascaraDinamico) == 2){
      descricaoConta = itemDinamico.conta.descricao
    }senao{
      descricaoConta = Caracteres.repetir("  ", Caracteres.tamanho(mascaraDinamico)) + itemDinamico.conta.descricao;
    }


    se (mascaraDinamico.subTexto(0,2) in ["11","12","21","22","23"]){
      
      // Objeto contendo os campos que agruparão os resultados
      chaveBP = [
        chaveUnica: mascaraDinamico
      ];
      
      // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
      se(mapaBP[chaveBP]) {
        mapaBP[chaveBP] << [
          saldoAtual: mapaBP[chaveBP].saldoAtual + itemDinamico.saldoAtual,
        ];
      } senao {
        mapaBP[chaveBP] = [
          mascara: mascaraDinamico,
          descricao: descricaoConta,
          saldoAtual: itemDinamico.saldoAtual,
          saldoAnoAnt: 0.0
        ];
      }
    }


    //MAPA PARA CONTAS SINTÈTICAS DO DEXPARA
    se ((mascaraLimpa1 == "23" && descIntra == "N") ||
        (mascaraLimpa1 == "23" && mascaraLimpa5 != "2371201" && descIntra == "S")){

      // Objeto contendo os campos que agruparão os resultados
      chaveBP = [
        chaveUnica: mascaraLimpa1
      ];

      // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
      se(mapaBP[chaveBP]) {
        mapaBP[chaveBP] << [
          saldoAtual: mapaBP[chaveBP].saldoAtual + itemDinamico.saldoAtual,
        ];
      } senao {
        mapaBP[chaveBP] = [
          mascara: mascaraLimpa1,
          descricao: descricaoConta,
          saldoAtual: saldoAtual,
          saldoAnoAnt: 0.0
        ];
      }
    }

    //MAPA PARA CONTAS SINTÈTICAS
    se ((mascaraLimpa2 == "237" && descIntra == "N") ||
        (mascaraLimpa2 == "237" && mascaraLimpa5 != "2371201" && descIntra == "S")){

      // Objeto contendo os campos que agruparão os resultados
      chaveBP = [
        chaveUnica: mascaraLimpa2
      ];

      // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
      se(mapaBP[chaveBP]) {
        mapaBP[chaveBP] << [
          saldoAtual: mapaBP[chaveBP].saldoAtual + itemDinamico.saldoAtual,
        ];
      } senao {
        mapaBP[chaveBP] = [
          mascara: mascaraLimpa2,
          descricao: descricaoConta,
          saldoAtual: saldoAtual,
          saldoAnoAnt: 0.0
        ];
      }
    }

    //MAPA PARA CONTAS SINTÈTICAS
    se ((mascaraLimpa3 == "2371" && descIntra == "N") ||
        (mascaraLimpa3 == "2371" && mascaraLimpa5 != "2371201" && descIntra == "S")){

      // Objeto contendo os campos que agruparão os resultados
      chaveBP = [
        chaveUnica: mascaraLimpa3
      ];

      // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
      se(mapaBP[chaveBP]) {
        mapaBP[chaveBP] << [
          saldoAtual: mapaBP[chaveBP].saldoAtual + itemDinamico.saldoAtual,
        ];
      } senao {
        mapaBP[chaveBP] = [
          mascara: mascaraLimpa3,
          descricao: descricaoConta,
          saldoAtual: saldoAtual,
          saldoAnoAnt: 0.0
        ];
      }
    }

    //MAPA PARA CONTAS SINTÈTICAS
    se ((mascaraLimpa4 in ["23711","23712","23713","23714","23715"] && descIntra == "N") ||
        (mascaraLimpa4 in ["23711","23713","23714","23715"] && descIntra == "S")){

      // Objeto contendo os campos que agruparão os resultados
      chaveBP = [
        chaveUnica: mascaraLimpa4
      ];

      // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
      se(mapaBP[chaveBP]) {
        mapaBP[chaveBP] << [
          saldoAtual: mapaBP[chaveBP].saldoAtual + itemDinamico.saldoAtual,
        ];
      } senao {
        mapaBP[chaveBP] = [
          mascara: mascaraLimpa4,
          descricao: descricaoConta,
          saldoAtual: saldoAtual,
          saldoAnoAnt: 0.0
        ];
      }
    }

    //MAPA PARA CONTAS SINTÈTICAS
    se ((mascaraLimpa5 in ["2371101","2371201","2371301","2371401","2371501"] && descIntra == "N") ||
        (mascaraLimpa5 in ["2371101","2371301","2371401","2371501"] && descIntra == "S")){

      // Objeto contendo os campos que agruparão os resultados
      chaveBP = [
        chaveUnica: mascaraLimpa5
      ];

      // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
      se(mapaBP[chaveBP]) {
        mapaBP[chaveBP] << [
          saldoAtual: mapaBP[chaveBP].saldoAtual + itemDinamico.saldoAtual,
        ];
      } senao {
        mapaBP[chaveBP] = [
          mascara: mascaraLimpa5,
          descricao: descricaoConta,
          saldoAtual: saldoAtual,
          saldoAnoAnt: 0.0
        ];
      }
    }
  }


  //? @CON-134123: Criada separacao para a conta do grupo 6, pois devem desconsiderar lancamentos de encerramento
  criterioDinamicos = "identificacao.tipo != 'E' and ((conta.mascara like '622130*') or (conta.mascara like '631*'))";

  //monta o critério para não retornar as contas intra OFSS quando for consolidado (ignora as contas com 5º dígito igual a "2")
  se(descIntra == 'S'){
    criterioDinamicos = "identificacao.tipo != 'E' and (((conta.mascara like '622130*') or (conta.mascara like '631*')) and conta.mascara not like '????2*')";
  }

  //percorre a fonte de dados para busca das contas do balancete Dinâmico
  dadosBalanceteDinamico = fonteBalancete.busca(campos: camposDinamicos,
                                                criterio: criterioDinamicos,
                                                ordenacao: ordenacaoDinamicos,
                                                parametros: p_Dinamicos);

  percorrer(dadosBalanceteDinamico){ itemDinamico ->

    mascaraDinamico = Caracteres.substituir(itemDinamico.conta.mascaraReduzidaFormatada, ".", "")

    /**COMPÕE O SALDO PASSIVO FINANCEIRO **/
    if((mascaraDinamico.take(4) in ["6311","6315"] && itemDinamico.conta.nivel == 4) ||
       (mascaraDinamico.take(7) in ["6221301","6221305"] && itemDinamico.conta.nivel == 6)) {
      valorPassivoContas = valorPassivoContas + Numeros.arredonda(itemDinamico.saldoAtual*-1,2);
    }

  }

}

/*************FIM DO DEXPARA PARA AS CONTAS DE VPD E VPA ***************************/

/***SOMATORIO****/
valorPassivoFinanceiro = valorPassivo + valorPassivoContas;
somavalorPassivo = valorPassivoFinanceiro + valorPassivoPermanente;
saldoPatrimonial = somavalorAtivo - somavalorPassivo;
somavalorCompensacoesAtivo = valorGarantiasRecebidas + valorDireitosConveniados + valorDireitosContratuais + valorOutrosAtivos;
somavalorCompensacoesPassivo = valorGarantiasConcedidas + valorObrigacoesConveniados + valorObrigacoesContratuais + valorOutrosPassivos;
/***** FIM ***/


listaAtivoCirculante = [];
listaAtivoNaoCirculante = [];
listaPassivoCirculante = [];
listaPassivoNaoCirculante = [];
listaPatrimonioLiquido = [];

mapaBP.each{chaves,valores->

  se(valores.saldoAtual != 0 || valores.saldoAnoAnt != 0){
    se (valores.mascara.subTexto(0,2) == "11"){
      listaAtivoCirculante << [
        mascara: valores.mascara,
        descricao: valores.descricao,
        saldoAnoAnt: valores.saldoAnoAnt,
        saldoAtual: valores.saldoAtual
      ];
    }
    se (valores.mascara.subTexto(0,2) == "12"){
      listaAtivoNaoCirculante << [
        mascara: valores.mascara,
        descricao: valores.descricao,
        saldoAnoAnt: valores.saldoAnoAnt,
        saldoAtual: valores.saldoAtual
      ];
    }
    se (valores.mascara.subTexto(0,2) == "21"){
      listaPassivoCirculante << [
        mascara: valores.mascara,
        descricao: valores.descricao,
        saldoAnoAnt: valores.saldoAnoAnt,
        saldoAtual: valores.saldoAtual*-1
      ];
    }
    se (valores.mascara.subTexto(0,2) == "22"){
      listaPassivoNaoCirculante << [
        mascara: valores.mascara,
        descricao: valores.descricao,
        saldoAnoAnt: valores.saldoAnoAnt,
        saldoAtual: valores.saldoAtual*-1
      ];
    }
    se (valores.mascara.subTexto(0,2) == "23"){
      listaPatrimonioLiquido << [
        mascara: valores.mascara,
        descricao: valores.descricao,
        saldoAnoAnt: valores.saldoAnoAnt,
        saldoAtual: valores.saldoAtual*-1
      ];
    }
  }
}

somaAtivoAtual = ((listaAtivoCirculante?.find{it.mascara == '11'}?.saldoAtual?:0.0) + (listaAtivoNaoCirculante?.find{it.mascara == '12'}?.saldoAtual?:0.0));
somaPassivoAtual = ((listaPassivoCirculante?.find{it.mascara == '21'}?.saldoAtual?:0.0) + (listaPassivoNaoCirculante?.find{it.mascara == '22'}?.saldoAtual?:0.0));
somaPatrimonioAtual = listaPatrimonioLiquido?.find{it.mascara == '23'}?.saldoAtual?:0.0;
somaAtivoAnoAnt = ((listaAtivoCirculante?.find{it.mascara == '11'}?.saldoAnoAnt?:0.0) + (listaAtivoNaoCirculante?.find{it.mascara == '12'}?.saldoAnoAnt?:0.0));
somaPassivoAnoAnt = ((listaPassivoCirculante?.find{it.mascara == '21'}?.saldoAnoAnt?:0.0) + (listaPassivoNaoCirculante?.find{it.mascara == '22'}?.saldoAnoAnt?:0.0));
somaPatrimonioAnoAnt = listaPatrimonioLiquido?.find{it.mascara == '23'}?.saldoAnoAnt?:0.0;

somaTotalPassivoPatrimonioAnoAnt = somaPassivoAnoAnt + somaPatrimonioAnoAnt;
somaTotalPassivoPatrimonio = somaPassivoAtual + somaPatrimonioAtual;

//MAPA RECURSOS E LISTA DO QUADRO DE SUPERÁVIT
mapaRecurso.each{ chave, valores ->

  se(valores.saldoAtual != 0 || valores.saldoAnoAnt != 0){
    se (valores.mascara != 'N/A'){
      listaNiveisRecursos << [
        mascara: valores.mascara,
        descricao: valores.descricao,
        saldoAnoAnt: valores.saldoAnoAnt,
        saldoAtual: valores.saldoAtual,
        mascarasConsolidadasPorPrefixo: valores.mascarasConsolidadasPorPrefixo?:[]
      ];
      somavalorRecursos = somavalorRecursos + valores.saldoAtual ;
      somavalorRecursosAnterior = somavalorRecursosAnterior + valores.saldoAnoAnt;
    }
  }
}

/*** FIM QUADRO SUPERÁVIT ***/

/* INICIO DAS ASSINATURAS*/
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)
/* FIM DAS ASSINATURAS */

/*
* DADOS DO ANO ANTERIOR
*/

if(achouEntidade == "false" && emitirAnoAnt == "S"){ // se não tiver csv entra aqui
  def params_ant = [
    "exercicio": parametros.exercicio?.valor?:nulo,
    "consolidado": parametros.consolidado.selecionado.valor,
    "entidade": parametros.entidade?.valor?:nulo,
    "mes": "12",
    "nivel": parametros.nivel?.selecionado?.valor?:nulo,
    "emitirAnoAnt": "N",
    "emitirSuperavit": parametros.emitirSuperavit?.selecionado?.valor?:nulo,
    "descIntra": parametros.descIntra?.selecionado?.valor?:nulo
  ]
  def AN14 = importar("anexo14.anexosmensais.anoant2019")
  def result_comp = AN14.AN14ExercicioAnterior(params_ant)

  valorAntAtivoFinanceiro = valorAntAtivoFinanceiro != 0 ? valorAntAtivoFinanceiro :  result_comp.valorAtivoFinanceiro
  valorAntAtivoPermanente = valorAntAtivoPermanente != 0 ? valorAntAtivoPermanente : result_comp.valorAtivoPermanente
  valorAntPassivoFinanceiro = valorAntPassivoFinanceiro != 0 ? valorAntPassivoFinanceiro : result_comp.valorPassivoFinanceiro
  valorAntPassivoPermanente = valorAntPassivoPermanente != 0 ? valorAntPassivoPermanente : result_comp.valorPassivoPermanente
  valorAntGarantiasRecebidas = valorAntGarantiasRecebidas != 0 ? valorAntGarantiasRecebidas : result_comp.valorGarantiasRecebidas
  valorAntDireitosConveniados = valorAntDireitosConveniados != 0 ? valorAntDireitosConveniados : result_comp.valorDireitosConveniados
  valorAntDireitosContratuais = valorAntDireitosContratuais != 0 ? valorAntDireitosContratuais : result_comp.valorDireitosContratuais
  valorAntOutrosAtivos = valorAntOutrosAtivos != 0 ? valorAntOutrosAtivos : result_comp.valorOutrosAtivos
  valorAntGarantiasConcedidas = valorAntGarantiasConcedidas != 0 ? valorAntGarantiasConcedidas : result_comp.valorGarantiasConcedidas
  valorAntObrigacoesConveniados = valorAntObrigacoesConveniados != 0 ? valorAntObrigacoesConveniados : result_comp.valorObrigacoesConveniados
  valorAntObrigacoesContratuais = valorAntObrigacoesContratuais != 0 ? valorAntObrigacoesContratuais : result_comp.valorObrigacoesContratuais
  valorAntOutrosPassivos = valorAntOutrosPassivos != 0 ? valorAntOutrosPassivos : result_comp.valorOutrosPassivos
  valorAnttotalAtivo = valorAnttotalAtivo != 0 ? valorAnttotalAtivo : result_comp.somavalorAtivo
  valorAnttotalPassivo = valorAnttotalPassivo != 0 ? valorAnttotalPassivo : result_comp.somavalorPassivo
  valorAntsaldoPatrimonial = valorAntsaldoPatrimonial != 0 ? valorAntsaldoPatrimonial : result_comp.saldoPatrimonial
  valorAnttotalPotenciaisAtivos = valorAnttotalPotenciaisAtivos != 0 ? valorAnttotalPotenciaisAtivos : result_comp.somavalorCompensacoesAtivo
  valorAnttotalPotenciaisPassivos = valorAnttotalPotenciaisPassivos != 0 ? valorAnttotalPotenciaisPassivos : result_comp.somavalorCompensacoesPassivo
  somavalorRecursosAnterior = somavalorRecursosAnterior != 0 ? somavalorRecursosAnterior : result_comp.somavalorRecursos
  somaTotalPassivoPatrimonioAnoAnt = somaTotalPassivoPatrimonioAnoAnt != 0 ? somaTotalPassivoPatrimonioAnoAnt : result_comp.somaTotalPassivoPatrimonio
  somaAtivoAnoAnt = somaAtivoAnoAnt != 0 ? somaAtivoAnoAnt : result_comp.somaAtivoAtual
  
  
  // valorAntAtivoFinanceiro = result_comp.valorAtivoFinanceiro
  // valorAntAtivoPermanente = result_comp.valorAtivoPermanente
  // valorAntPassivoFinanceiro = result_comp.valorPassivoFinanceiro
  // valorAntPassivoPermanente = result_comp.valorPassivoPermanente
  // valorAntGarantiasRecebidas = result_comp.valorGarantiasRecebidas
  // valorAntDireitosConveniados = result_comp.valorDireitosConveniados
  // valorAntDireitosContratuais = result_comp.valorDireitosContratuais
  // valorAntOutrosAtivos = result_comp.valorOutrosAtivos
  // valorAntGarantiasConcedidas = result_comp.valorGarantiasConcedidas
  // valorAntObrigacoesConveniados = result_comp.valorObrigacoesConveniados
  // valorAntObrigacoesContratuais = result_comp.valorObrigacoesContratuais
  // valorAntOutrosPassivos = result_comp.valorOutrosPassivos
  // valorAnttotalAtivo = result_comp.somavalorAtivo
  // valorAnttotalPassivo = result_comp.somavalorPassivo
  // valorAntsaldoPatrimonial = result_comp.saldoPatrimonial
  // valorAnttotalPotenciaisAtivos = result_comp.somavalorCompensacoesAtivo
  // valorAnttotalPotenciaisPassivos = result_comp.somavalorCompensacoesPassivo
  // somavalorRecursosAnterior = result_comp.somavalorRecursos
  // somaTotalPassivoPatrimonioAnoAnt = result_comp.somaTotalPassivoPatrimonio
  // somaAtivoAnoAnt = result_comp.somaAtivoAtual

  // quadro listaAtivoCirculante
  for(ln in result_comp.listaAtivoCirculante){
    def idx = listaAtivoCirculante.findIndexOf{it.mascara == ln.mascara}
    if(idx != -1){
      listaAtivoCirculante[idx].put('saldoAnoAnt',ln.saldoAtual)
    }else{
      listaAtivoCirculante.add(
        'mascara': ln.mascara,
        'descricao': ln.descricao,
        'saldoAnoAnt': ln.saldoAtual,
        'saldoAtual': 0.00
      )
    }
  }
  // quadro listaAtivoNaoCirculante
  for(ln in result_comp.listaAtivoNaoCirculante){
    def idx = listaAtivoNaoCirculante.findIndexOf{it.mascara == ln.mascara}
    if(idx != -1){
      listaAtivoNaoCirculante[idx].put('saldoAnoAnt',ln.saldoAtual)
    }else{
      listaAtivoNaoCirculante.add(
        'mascara': ln.mascara,
        'descricao': ln.descricao,
        'saldoAnoAnt': ln.saldoAtual,
        'saldoAtual': 0.00
      )
    }
  }
  // quadro listaPassivoCirculante
  for(ln in result_comp.listaPassivoCirculante){
    def idx = listaPassivoCirculante.findIndexOf{it.mascara == ln.mascara}
    if(idx != -1){
      listaPassivoCirculante[idx].put('saldoAnoAnt',ln.saldoAtual)
    }else{
      listaPassivoCirculante.add(
        'mascara': ln.mascara,
        'descricao': ln.descricao,
        'saldoAnoAnt': ln.saldoAtual,
        'saldoAtual': 0.00
      )
    }
  }
  // quadro listaPassivoNaoCirculante
  for(ln in result_comp.listaPassivoNaoCirculante){
    def idx = listaPassivoNaoCirculante.findIndexOf{it.mascara == ln.mascara}
    if(idx != -1){
      listaPassivoNaoCirculante[idx].put('saldoAnoAnt',ln.saldoAtual)
    }else{
      listaPassivoNaoCirculante.add(
        'mascara': ln.mascara,
        'descricao': ln.descricao,
        'saldoAnoAnt': ln.saldoAtual,
        'saldoAtual': 0.00
      )
    }
  }
  // quadro listaPatrimonioLiquido
  for(ln in result_comp.listaPatrimonioLiquido){
    def idx = listaPatrimonioLiquido.findIndexOf{it.mascara == ln.mascara}
    if(idx != -1){
      listaPatrimonioLiquido[idx].put('saldoAnoAnt',ln.saldoAtual)
    }else{
      listaPatrimonioLiquido.add(
        'mascara': ln.mascara,
        'descricao': ln.descricao,
        'saldoAnoAnt': ln.saldoAtual,
        'saldoAtual': 0.00
      )
    }
  }
  // quadro listaNiveisRecursos
  for(ln in result_comp.listaNiveisRecursos){

    //? @CON-143211: Criada regra para demonstração do recurso com base no nível
    mascara = ln.mascara;
    if(isRecursoByNivel) {
      mascara = mascara.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
    }

    def idx = listaNiveisRecursos.findIndexOf{it.mascara == mascara}
    se(idx == -1){
      idx = listaNiveisRecursos.findIndexOf{it.mascara.subTexto(0, mascara.size()) == mascara}
      se(idx != -1){
        se(!(mascara in listaNiveisRecursos[idx].mascarasConsolidadasPorPrefixo)){
          listaNiveisRecursos[idx].mascarasConsolidadasPorPrefixo << mascara;
        }
      }
    }
    if(idx != -1){
      listaNiveisRecursos[idx].put('saldoAnoAnt',ln.saldoAtual)
      percorrer(ln.mascarasConsolidadasPorPrefixo?:[]){ mascaraOriginalComp ->
        se(!(mascaraOriginalComp in listaNiveisRecursos[idx].mascarasConsolidadasPorPrefixo)){
          listaNiveisRecursos[idx].mascarasConsolidadasPorPrefixo << mascaraOriginalComp;
        }
      }
    }else{
      // Não encontrado em listaNiveisRecursos (lista já filtrada por saldo != 0). Antes de marcar
      // como inválido, verifica no catálogo completo (mapaRecurso), pois o recurso pode existir no
      // catálogo mas ter ficado de fora da lista por não ter movimentação no ano atual.
      recursoNoCatalogo = mapaRecurso.values().find{ it.mascara == mascara } ?:
        mapaRecurso.values().find{ it.mascara.subTexto(0, mascara.size()) == mascara }
      se(recursoNoCatalogo){
        listaNiveisRecursos.add(
          'mascara': recursoNoCatalogo.mascara,
          'descricao': recursoNoCatalogo.descricao,
          'saldoAnoAnt': ln.saldoAtual,
          'saldoAtual': 0.00,
          'mascarasConsolidadasPorPrefixo': ln.mascarasConsolidadasPorPrefixo?:[]
        )
      }senao{
        descricaoRecursoNaoEncontrado = (tamanhoMascaraRecursoOficial > 0 && ln.mascara.size() != tamanhoMascaraRecursoOficial) ?
          "RECURSO NÃO EXISTENTE - código informado com ${ln.mascara.size()} caractere(s), catálogo atual utiliza ${tamanhoMascaraRecursoOficial}" :
          "RECURSO NÃO EXISTENTE";
        listaNiveisRecursos.add(
          'mascara': mascara,
          'descricao': descricaoRecursoNaoEncontrado,
          'saldoAnoAnt': ln.saldoAtual,
          'saldoAtual': 0.00,
          'mascarasConsolidadasPorPrefixo': ln.mascarasConsolidadasPorPrefixo?:[]
        )
      }
    }
  }
}

def report = [
  listaAtivoCirculante: listaAtivoCirculante,
  listaAtivoNaoCirculante: listaAtivoNaoCirculante,
  listaPassivoCirculante: listaPassivoCirculante,
  listaPassivoNaoCirculante: listaPassivoNaoCirculante,
  listaPatrimonioLiquido: listaPatrimonioLiquido,
  listaNiveisRecursos: listaNiveisRecursos.collect{ [
    mascara: it.mascara,
    descricao: it.descricao,
    saldoAnoAnt: it.saldoAnoAnt,
    saldoAtual: it.saldoAtual
  ] },
  valorGarantiasRecebidas: valorGarantiasRecebidas,
  valorDireitosConveniados: valorDireitosConveniados,
  valorDireitosContratuais: valorDireitosContratuais,
  valorOutrosAtivos: valorOutrosAtivos,
  valorGarantiasConcedidas: valorGarantiasConcedidas,
  valorObrigacoesConveniados: valorObrigacoesConveniados,
  valorObrigacoesContratuais: valorObrigacoesContratuais,
  valorOutrosPassivos: valorOutrosPassivos,
  somavalorAtivo: somavalorAtivo,
  somavalorPassivo: somavalorPassivo,
  somavalorAtivoFinanceiro: somavalorAtivoFinanceiro,
  somavalorAtivoPermanente: somavalorAtivoPermanente,
  somavalorPassivoFinanceiro: somavalorPassivoFinanceiro,
  somavalorPassivoPermanente: somavalorPassivoPermanente,
  saldoPatrimonial: saldoPatrimonial,
  valorAtivoFinanceiro: valorAtivoFinanceiro,
  valorAtivoPermanente: valorAtivoPermanente,
  valorPassivoFinanceiro: valorPassivoFinanceiro,
  valorPassivoPermanente: valorPassivoPermanente,
  somavalorCompensacoesPassivo: somavalorCompensacoesPassivo,
  somavalorCompensacoesAtivo: somavalorCompensacoesAtivo,
  somavalorRecursos: somavalorRecursos,
  somavalorPatrimonio: somavalorPatrimonio,
  valorAntAtivoFinanceiro: valorAntAtivoFinanceiro,
  valorAntAtivoPermanente: valorAntAtivoPermanente,
  valorAntPassivoFinanceiro: valorAntPassivoFinanceiro,
  valorAntPassivoPermanente: valorAntPassivoPermanente,
  valorAntGarantiasRecebidas: valorAntGarantiasRecebidas,
  valorAntDireitosConveniados: valorAntDireitosConveniados,
  valorAntDireitosContratuais: valorAntDireitosContratuais,
  valorAntOutrosAtivos: valorAntOutrosAtivos,
  valorAntGarantiasConcedidas: valorAntGarantiasConcedidas,
  valorAntObrigacoesConveniados: valorAntObrigacoesConveniados,
  valorAntObrigacoesContratuais: valorAntObrigacoesContratuais,
  valorAntOutrosPassivos: valorAntOutrosPassivos,
  valorAnttotalAtivo: valorAnttotalAtivo,
  valorAnttotalPassivo: valorAnttotalPassivo,
  valorAntsaldoPatrimonial: valorAntsaldoPatrimonial,
  valorAnttotalPotenciaisAtivos: valorAnttotalPotenciaisAtivos,
  valorAnttotalPotenciaisPassivos: valorAnttotalPotenciaisPassivos,
  somaAtivoCirculanteAtual: somaAtivoCirculanteAtual,
  somaAtivoCirculanteAnoAnt: somaAtivoCirculanteAnoAnt,
  somaAtivoNaoCirculanteAtual: somaAtivoNaoCirculanteAtual,
  somaAtivoNaoCirculanteAnoAnt: somaAtivoNaoCirculanteAnoAnt,
  somaPassivoCirculanteAtual: somaPassivoCirculanteAtual,
  somaPassivoCirculanteAnoAnt: somaPassivoCirculanteAnoAnt,
  somaPassivoNaoCirculanteAtual: somaPassivoNaoCirculanteAtual,
  somaPassivoNaoCirculanteAnoAnt: somaPassivoNaoCirculanteAnoAnt,
  somaPatrimonioAtual: somaPatrimonioAtual,
  somaPatrimonioAnoAnt: somaPatrimonioAnoAnt,
  somaAtivoAtual: somaAtivoAtual,
  somaAtivoAnoAnt: somaAtivoAnoAnt,
  somaPassivoAtual: somaPassivoAtual,
  somaPassivoAnoAnt: somaPassivoAnoAnt,
  somaTotalPassivoPatrimonioAnoAnt: somaTotalPassivoPatrimonioAnoAnt,
  somaTotalPassivoPatrimonio: somaTotalPassivoPatrimonio,
  somavalorRecursosAnterior: somavalorRecursosAnterior,
  listaAssinaturas: listaAssinaturas,
  siaficIdentificacao: siaficIdentificacao
]

println JSON.escrever(report)

fonteDinamica.inserirLinha(report);

retornar fonteDinamica