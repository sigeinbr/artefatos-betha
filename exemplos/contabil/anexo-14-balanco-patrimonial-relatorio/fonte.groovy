// importando um componente
utilitarios = importar ("utilitarios_contabil_cloud");

esquema = [  
  listaAtivoCirculante : Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero, 
  ])),
  listaAtivoNaoCirculante : Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero, 
  ])),
  listaPassivoCirculante : Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero, 
  ])),  
  listaPassivoNaoCirculante : Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero, 
  ])),
  listaPatrimonioLiquido : Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    descricao: Esquema.caracter,
    saldoAnoAnt: Esquema.numero,
    saldoAtual: Esquema.numero, 
  ])),  
  listaNiveisRecursos : Esquema.lista(Esquema.objeto([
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
  valorDireitosContratuais : Esquema.numero,
  valorOutrosAtivos: Esquema.numero,
  valorGarantiasConcedidas : Esquema.numero,
  valorObrigacoesConveniados: Esquema.numero,
  valorObrigacoesContratuais : Esquema.numero,
  valorOutrosPassivos: Esquema.numero, 
  valorAntAtivoFinanceiro: Esquema.numero, 
  valorAntAtivoPermanente: Esquema.numero, 
  valorAntPassivoFinanceiro: Esquema.numero, 
  valorAntPassivoPermanente: Esquema.numero, 
  valorAntGarantiasRecebidas : Esquema.numero, 
  valorAntDireitosConveniados: Esquema.numero, 
  valorAntDireitosContratuais : Esquema.numero, 
  valorAntOutrosAtivos: Esquema.numero, 
  valorAntGarantiasConcedidas : Esquema.numero, 
  valorAntObrigacoesConveniados : Esquema.numero, 
  valorAntObrigacoesContratuais : Esquema.numero, 
  valorAntOutrosPassivos : Esquema.numero, 
  valorAnttotalPotenciaisAtivos : Esquema.numero, 
  valorAnttotalPotenciaisPassivos : Esquema.numero, 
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
  somavalorCompensacoesPassivo : Esquema.numero,
  somavalorCompensacoesAtivo: Esquema.numero,
  somavalorRecursos: Esquema.numero,
  somavalorPatrimonio: Esquema.numero,
  somaAtivoCirculanteAtual : Esquema.numero,
  somaAtivoCirculanteAnoAnt : Esquema.numero,
  somaAtivoNaoCirculanteAtual: Esquema.numero,
  somaAtivoNaoCirculanteAnoAnt: Esquema.numero,
  somaPassivoCirculanteAtual: Esquema.numero,
  somaPassivoCirculanteAnoAnt: Esquema.numero,
  somaPassivoNaoCirculanteAtual: Esquema.numero,
  somaPassivoNaoCirculanteAnoAnt: Esquema.numero,
  somaPatrimonioAtual: Esquema.numero,
  somaPatrimonioAnoAnt: Esquema.numero,
  somaAtivoAtual : Esquema.numero,
  somaAtivoAnoAnt : Esquema.numero,
  somaPassivoAtual : Esquema.numero,
  somaPassivoAnoAnt : Esquema.numero,  
  somaTotalPassivoPatrimonioAnoAnt : Esquema.numero,  
  somaTotalPassivoPatrimonio : Esquema.numero,  
  nomeAssinante1 : Esquema.caracter,
  cpfAssinante1 : Esquema.caracter,
  funcaoAssinante1 :Esquema.caracter,
  complementoAssinante1 :Esquema.caracter,
  nomeAssinante2 :Esquema.caracter,
  cpfAssinante2 :Esquema.caracter,
  funcaoAssinante2 :Esquema.caracter,
  complementoAssinante2 :Esquema.caracter,
  nomeAssinante3 :Esquema.caracter,
  cpfAssinante3 :Esquema.caracter,
  funcaoAssinante3 :Esquema.caracter,
  complementoAssinante3 :Esquema.caracter,
  nomeAssinante4 : Esquema.caracter,
  cpfAssinante4 : Esquema.caracter,
  funcaoAssinante4 : Esquema.caracter,
  complementoAssinante4 : Esquema.caracter,
  nomeAssinante5 : Esquema.caracter,
  cpfAssinante5 : Esquema.caracter,
  funcaoAssinante5 : Esquema.caracter,
  complementoAssinante5 : Esquema.caracter
];  

valorEmpenhadoaLiquidarDebito = 0.0;
valorEmpenhadoaLiquidarCredito = 0.0;
valorEmpenhadoaLiquidar = 0.0;
valorDebitoAtivo = 0.0;
valorDebitoPassivo = 0.0;
valorCreditoAtivo =  0.0;
valorCreditoPassivo =  0.0;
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
entidade  = parametros.entidade?.valor?:nulo;
exercicio   = parametros.exercicio?.valor?:nulo;
consolidado =   parametros.consolidado.selecionado.valor;
mes = parametros.mes.valor;
mes = Numeros.numero(mes);
nivel = parametros.nivel?.selecionado?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.selecionado?.valor?:nulo;
emitirAnoAnt = parametros.emitirAnoAnt?.selecionado?.valor?:nulo;
emitirSuperavit = parametros.emitirSuperavit?.selecionado?.valor?:nulo;
exercicioAnt = (exercicio - 1);
descIntra = parametros.descIntra?.selecionado?.valor?:nulo;
retirarIntra = 'N';

dataIni = Datas.data(exercicio, 1, 1).format("yyyy-MM-dd");
mesAux = mes + 1;
se (mes !=12){
  dataFin = (Datas.data(exercicio, mesAux, 1) - 1.dia).format("yyyy-MM-dd");
}senao{
  dataFin = "$exercicio-$mes-31"
}

listaEntidades =[];

se ((consolidado =='S') || ((consolidado =='N') && (entidade == nulo))){
  retirarIntra = 'S'
  //percorrer(Dados.contabilidade.v1.parametroEscrituracao.busca(campos: "entidade.id" ,criterio: "exercicio.ano = $exercicio")){ e->
  percorrer(Dados.contabilidade.v1.entidades.busca(campos:"id")){ e->
    listaEntidades << e.id
  }
}senao{
  //percorrer(Dados.contabilidade.v1.parametroEscrituracao.busca(campos: "entidade.id" ,criterio: "exercicio.ano = $exercicio and entidade.id in ($entidade)")){ e->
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

mascaraTeste = "";
/*FONTE CONFIGURACAO PLANO DE CONTAS*/
configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao;
criterioPlanoContas = "entidade.id in ($listaEntidadesLimpa) and exercicio.ano = $exercicio";
camposPlanoContas = "configuracao.id,entidade.id";

percorrer(configPlanoContas.busca(criterio: criterioPlanoContas, campos: camposPlanoContas)){config ->
  
  //identifica o plano de conta de cada Entidade para inserir as contas no MAPA  
  configPlano = config.configuracao.id;
/*----------INICIO - GET MAIOR NÍVEL DO PLANO DE CONTAS----------*/
  imprimir "utilitarios.getNivelPlanoContas(configPlanoContasId: $configPlano)"
  nivelPlanoContas = utilitarios.getNivelPlanoContas(configPlanoContasId: configPlano);
  if(nivelPlanoContas == false) continuar(); // quando não tiver contas no plano de contas parte para proximo
  if(nivel.toInteger() > nivelPlanoContas){
    nivel =  nivelPlanoContas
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
        mascara : mascaraLimpa,
        descricao : descricaoConta,
        saldoAtual: 0.0,
        saldoAnoAnt: 0.0
      ];      
    }
  }
}

/***** RECURSOS *****/

mascaraRecurso = "";
/*FONTE CONFIGURACAO Recurso*/
configParametros = Dados.contabilidade.v1.parametrosOrcamentarios;
criterioParametros = "exercicio.ano = $exercicio";
camposParametros = "configRecurso(id,emUso)";

percorrer(configParametros.busca(criterio: criterioParametros, campos: camposParametros)){config ->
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
    
    chaveRecurso = [
      chaveUnica: mascaraLimpa
    ];
    
    se(!mapaRecurso[chaveRecurso]){
      mapaRecurso[chaveRecurso] = [
        mascara : mascaraLimpa,
        descricao : descricaoRecurso,
        saldoAtual: 0.0,
        saldoAnoAnt: 0.0
      ];      
    }
  }
}

/*ACHA UMA ENTIDADE QUE EXISTA DENTRO DO CSV PARA UTILIZAR DE PARÂMETRO PARA A FONTE DE CSV*/
entidadeConsolidado = "";
entidades = Dados.contabilidade.v1.entidades;
camposEntidade = "nome,id"
achouEntidade = "false";

percorrer(entidades.busca(campos: camposEntidade)){ entidadeFonte ->
  idCorrente = entidadeFonte.id
  se(achouEntidade=="true"){
    parar(); 
  }senao{
    fonteCSV = Dados.contabilidade.v1.fonteDadosBalancoPatrimonialAnoAnterior;
    camposFonteCSV = "entidade,exercicio,mes,linha,chave,valor";
    percorrer(fonteCSV.busca(parametros: [entidadeId: idCorrente,exercicio: exercicioAnt],campos:camposFonteCSV)){ entidadeCSV->
      entidadeConsolidado = idCorrente;
      achouEntidade = "true";    
    }    
  }
}

se(entidadeConsolidado == ""){entidadeConsolidado = idCorrente} // se realmente não existir nenhuma entidade no CSV, o ultimo idCorrente será o utilizado para acessar a fonte do CSV;

/*FONTE CSV*/
balanceteBPAnoAnt = Dados.contabilidade.v1.fonteDadosBalancoPatrimonialAnoAnterior;
camposBPAnoAnt = "entidade, exercicio, mes, linha, chave, intraOfss, valor";
ordenacaoBP = "chave asc";

p_BPAnoAnt =  [
  exercicio: exercicioAnt,
  entidadeId: entidadeConsolidado
];

balanceteBPAnoAnt = balanceteBPAnoAnt
.busca(campos: camposBPAnoAnt,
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
      valorAntAtivoPermanente = valorAntAtivoPermanente +  Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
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
      valorAntObrigacoesConveniados =  valorAntObrigacoesConveniados + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "OBRIGACOES_CONTRATUAIS"){
      valorAntObrigacoesContratuais = valorAntObrigacoesContratuais + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }      
    se (mascaraAnoAnt == "OUTROS_ATOS_POTENCIAIS_PASSIVOS"){
      valorAntOutrosPassivos = valorAntOutrosPassivos + Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    }  
    
    se (mascaraAnoAnt.subTexto(0,2) in ["11","12","21","22","23"]){      
      chaveBP = [
        chaveUnica: mascaraAnoAnt
      ];
      
      se(mapaBP[chaveBP]){
        mapaBP[chaveBP] << [
          saldoAnoAnt: mapaBP[chaveBP].saldoAnoAnt + valorAnoAnt
        ];    
      }senao{
        mapaBP[chaveBP] = [
          mascara : mascaraAnoAnt,
          descricao : "EXISTE SOMENTE NO CSV",
          saldoAtual: 0.0,
          saldoAnoAnt: valorAnoAnt
        ];    
      }
    }
    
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
          mascara : mascaraSintetica,
          descricao : "EXISTE SOMENTE NO CSV",
          saldoAtual: 0.0,
          saldoAnoAnt: valorAnoAnt
        ];    
      }
    }
    
    // MAPA PARA OS RECURSOS
    se (mascaraAnoAnt.subTexto(0,2) in ["01","02","03"]){
      chaveRecurso = [
        chaveUnica: mascaraAnoAnt        
      ];
      
      se(mapaRecurso[chaveRecurso]){
        mapaRecurso[chaveRecurso] << [
          saldoAnoAnt: mapaRecurso[chaveRecurso].saldoAnoAnt + valorAnoAnt
        ];    
      }senao{
        mapaRecurso[chaveRecurso] = [
          mascara : mascaraAnoAnt,
          descricao : linhaAnoAnt,
          saldoAtual: 0.0,
          saldoAnoAnt: valorAnoAnt
        ];    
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

percorrer (listaEntidades){ entidades->
  
  camposBP = "conta(mascara,mascaraFormatada,mascaraReduzidaFormatada,descricao,tipo,nivel),mes,identificacao,valorDebito,valorCredito,"
  camposBP += "contaCorrente(componentes(posicao,propriedade,valor),lote,descricao)";  
  
  p_configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id =" +entidades+ " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro: true).configuracao?.id?:0; 
  
  // Cria variável organizando a ordenação da busca na fonte do balancete de verificação
  ordenacaoBP = "conta.mascara asc";  
  
  // Cria variável atribuindo os valores dos parâmetros que são passados para a fonte.
  p_BP =  [exercicio: exercicio, 
           entidadeId: entidades, 
           configuracaoPlanoContasId: p_configPlanoContas
          ]

  
  criterioBP = "(((conta.mascara like '1*') or (conta.mascara like '2*') or (conta.mascara like '82111*')) and data >= $dataIni and data <= $dataFin) and (descricao = 'Indicador de superávit financeiro' or descricao = 'Destinação de recurso')" 
  
  //monta o critério para não retornar as contas intra OFSS quando for consolidado (ignora as contas com 5º dígito igual a "2")
  se (descIntra == 'S'){
    criterioBP = "(((conta.mascara like '1*') or (conta.mascara like '2*') or (conta.mascara like '82111*')) and data >= $dataIni and data <= $dataFin and conta.mascara not like '????2*') and (descricao = 'Indicador de superávit financeiro' or descricao =  'Destinação de recurso')";
  }
  
  //imprimir "CRITERIO >>> " + criterioBP
  
  //percorre a fonte de dados para busca das contas do BP.
  balanceteBP = Dados.contabilidade
  .v1
  .balanceteMensalContaCorrente
  .busca(campos: camposBP,
         criterio: criterioBP,
         ordenacao: ordenacaoBP,
         parametros: p_BP);
  
  percorrer(balanceteBP){ bPatrimonial ->
    
    atributoContaCorrente = bPatrimonial.contaCorrente.componentes.propriedade;
    atributoContaCorrente = (""+atributoContaCorrente).substituir("[","").substituir("]","");
    valorComponenteContaCorrente  = bPatrimonial.contaCorrente.componentes.valor;
    valorComponenteContaCorrente  = (""+valorComponenteContaCorrente).substituir("[","").substituir("]","");  
    descricaoContaCorrente  = bPatrimonial.contaCorrente.descricao;
    //imprimir "DESCRICAO >>>>" + descricaoContaCorrente
    valorComponentePosicao = bPatrimonial.contaCorrente.componentes.posicao;
    valorComponentePosicao = (""+valorComponentePosicao).substituir("[","").substituir("]","");  
    
/*imprimir "ContaReduzida: -> MES: -> $bPatrimonial.mes -> $bPatrimonial.conta.mascara -> $bPatrimonial.conta.descricao -> $bPatrimonial.identificacao ->      $bPatrimonial.valorDebito -> $bPatrimonial.valorCredito";  
imprimir "Conta Corrente: -> $bPatrimonial.contaCorrente.lote -> $bPatrimonial.contaCorrente.descricao -> $descricaoContaCorrente -> $atributoContaCorrente -> $valorComponenteContaCorrente";
imprimir "Documentos CC: -> $bPatrimonial.contaCorrente.componentes.posicao -> $bPatrimonial.contaCorrente.componentes.propriedade -> $bPatrimonial.contaCorrente.componentes.valor";*/
      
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
              
        se (posicao.equals(1)) {
          mascaraLimpa = valorRecursos;
        }
        se (posicao2.equals(2)) {
          descricaoRecurso = descRecursos;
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
          mapaRecurso[chaveRecurso] = [
            mascara : mascaraLimpa,
            descricao : descricaoRecurso,
            saldoAtual: Numeros.arredonda((bPatrimonial.valorCredito - bPatrimonial.valorDebito),2),
            saldoAnoAnt: 0.0
          ];
        }
      }
    }
  
  //}
  /*** SOMATÓRIOS ****/
  
  somavalorAtivo = valorAtivoFinanceiro + valorAtivoPermanente;
  somaPassivo = valorPassivo + valorPassivoPermanente;
  
  //Declaração das variáveis do Balancete Dinâmico
  camposDinamicos = "conta.mascaraReduzidaFormatada, conta.descricao, saldoAnterior, totalDebito, totalCredito, saldoAtual, conta.tipo, conta.id";
  
  p_configPlanoContasDinamicos = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id =" +entidades+ " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro: true).configuracao?.id?:0; 
  
  // Cria variável organizando a ordenação da busca na fonte do balancete de verificação
  ordenacaoDinamicos = "conta.mascara asc";
  
  // Cria variável atribuindo os valores dos parâmetros que são passados para a fonte.
  p_Dinamicos =  [exercicio: exercicio, 
                  entidadeId: entidades, 
                  configuracaoPlanoContasId: p_configPlanoContasDinamicos, 
                  dataInicial:dataIni, 
                  dataFinal: dataFin]
  
  criterioDinamicos = "(((conta.mascara like '1*' or conta.mascara like '2*') and conta.nivel >=2 and conta.nivel <= $nivel) or (conta.mascara like '622130*') or (conta.mascara like '6311*') or (conta.mascara like '6317*') or (conta.mascara like '8*') or (conta.mascara like '3*') or (conta.mascara like '4*'))";
  
  //monta o critério para não retornar as contas intra OFSS quando for consolidado (ignora as contas com 5º dígito igual a "2")
 se (descIntra == 'S'){
     criterioDinamicos = "((((conta.mascara like '1*' or conta.mascara like '2*') and conta.nivel >=2 and conta.nivel <= $nivel) or (conta.mascara like '622130*') or (conta.mascara like '6311*') or (conta.mascara like '6317*') or (conta.mascara like '8*') or (conta.mascara like '3*') or (conta.mascara like '4*')) and contaAnalitica.mascara not like '????2*')";
  }
   
  //percorre a fonte de dados para busca das contas do balancete Dinâmico
  balanceteD = Dados.contabilidade
  .v1
  .balanceteDinamico
  .busca(campos: camposDinamicos,
         criterio: criterioDinamicos,
         ordenacao: ordenacaoDinamicos,
         parametros: p_Dinamicos);
  

  percorrer(balanceteD){ itemDinamico ->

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
    
    /**COMPÕE O SALDO PASSIVO FINANCEIRO **/
   se (mascaraDinamico.subTexto(0,7) in ["6221301","6221305"] || 
        mascaraDinamico.subTexto(0,4) in ["6311"] ||
        mascaraDinamico.subTexto(0,5) in ["63171"] 
         ){
      valorPassivoContas = valorPassivoContas + Numeros.arredonda(itemDinamico.saldoAtual*-1,2);
    }     
    
    /*************************************Quadro COMPENSAÇÕES **************************************/
    
    //Garantias e Contragarantias recebidas
    se (mascaraDinamico.subTexto(0,4) == "8111" && mascaraDinamico.subTexto(7,2) == "01") {
      valorGarantiasRecebidas = valorGarantiasRecebidas + Numeros.arredonda(itemDinamico.saldoAtual*-1,2);
    }    
    //Direitos Conveniados e outros instrumentos congêneres
    se (mascaraDinamico.subTexto(0,4) == "8112" && mascaraDinamico.subTexto(7,2) == "01") {
      valorDireitosConveniados = valorDireitosConveniados + Numeros.arredonda(itemDinamico.saldoAtual*-1,2);
    } 
    //Direitos Contratuais
    se (mascaraDinamico.subTexto(0,4) == "8113" && mascaraDinamico.subTexto(7,2) == "01") {
      valorDireitosContratuais = valorDireitosContratuais + Numeros.arredonda(itemDinamico.saldoAtual*-1,2);
    }    
    //Outros atos potenciais ativos
    se (mascaraDinamico.subTexto(0,4) == "8119" && mascaraDinamico.subTexto(7,2) == "01") {
      valorOutrosAtivos = valorOutrosAtivos + Numeros.arredonda(itemDinamico.saldoAtual*-1,2);
    }    
    //Garantias e Contragarantias concedidas
    se (mascaraDinamico.subTexto(0,4) == "8121" && mascaraDinamico.subTexto(7,2) == "01") {
      valorGarantiasConcedidas = valorGarantiasConcedidas + Numeros.arredonda(itemDinamico.saldoAtual*-1,2);
    }    
    // Obrigações Conveniados e outros instrumentos congêneres
    se (mascaraDinamico.subTexto(0,4) == "8122"  && mascaraDinamico.subTexto(7,2) == "01") {
      valorObrigacoesConveniados = valorObrigacoesConveniados + Numeros.arredonda(itemDinamico.saldoAtual*-1,2);
    }    
    //Obrigacoes Contratuais
    se (mascaraDinamico.subTexto(0,4) == "8123" && mascaraDinamico.subTexto(7,2) == "01") {
      valorObrigacoesContratuais = valorObrigacoesContratuais + Numeros.arredonda(itemDinamico.saldoAtual*-1,2);
    }    
    //Outros atos potenciais passivos
    se (mascaraDinamico.subTexto(0,4) == "8129" && mascaraDinamico.subTexto(7,2) == "01") {
      valorOutrosPassivos = valorOutrosPassivos + Numeros.arredonda(itemDinamico.saldoAtual*-1,2);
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
      se (nivelConta >= "2"){
         mascaraLimpa1 = "23"
      }
       se (nivelConta >= "3"){
         mascaraLimpa2 = "237"
      }
       se (nivelConta >= "4"){
         mascaraLimpa3 = "2371"
      }
    }
    
    se (mascara.subTexto(0,1) in ["3","4"] && mascara.subTexto(4,1) in ["1","2","3","4","5"] && tipo == "A" && nivelConta >= "5"){
      
      switch(mascara.subTexto(0,1) in ["3","4"] && mascara.subTexto(4,1) in ["1","2","3","4","5"] && tipo == "A" && nivelConta >= "5") {     
        case (mascara.subTexto(4,1) == "1") : mascaraLimpa4 = "23711"
        break
        case (mascara.subTexto(4,1) == "2") : mascaraLimpa4 = "23712"
        break
        case (mascara.subTexto(4,1) == "3") : mascaraLimpa4 = "23713"
        break
        case (mascara.subTexto(4,1) == "4") : mascaraLimpa4 = "23714"
        break
        case (mascara.subTexto(4,1) == "5") : mascaraLimpa4 = "23715"
        break
        default:
          mascaraLimpa4 = ""
      }
    }
    
    se (mascara.subTexto(0,1) in ["3","4"] && mascara.subTexto(4,1) in ["1","2","3","4","5"] && tipo == "A" && nivelConta >= "6"){
      
      switch(mascara.subTexto(0,1) in ["3","4"] && mascara.subTexto(4,1) in ["1","2","3","4","5"] && tipo == "A" && nivelConta >= "6") {     
        
        case (mascara.subTexto(4,1) == "1") : mascaraLimpa5 = "2371101"  
        break         
        case (mascara.subTexto(4,1) == "2") : mascaraLimpa5 = "2371201" 
        break   
        case (mascara.subTexto(4,1) == "3") : mascaraLimpa5 = "2371301"  
        break
        case (mascara.subTexto(4,1) == "4") : mascaraLimpa5 = "2371401"         
        break
        case (mascara.subTexto(4,1) == "5") : mascaraLimpa5 = "2371501"         
        break
        default:
          mascaraLimpa5 = ""       
      }
    }senao{
      mascaraLimpa = mascara;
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
          mascara : mascaraDinamico,
          descricao : descricaoConta,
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
          mascara : mascaraLimpa1,
          descricao : descricaoConta,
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
          mascara : mascaraLimpa2,
          descricao : descricaoConta,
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
          mascara : mascaraLimpa3,
          descricao : descricaoConta,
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
          mascara : mascaraLimpa4,
          descricao : descricaoConta,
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
          mascara : mascaraLimpa5,
          descricao : descricaoConta,
          saldoAtual: saldoAtual,
          saldoAnoAnt: 0.0
        ];
      }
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

//imprimir "Lista Ativo Circulante: " + listaAtivoCirculante;
//imprimir "Lista Ativo Não Circulante: " + listaAtivoNaoCirculante;
//imprimir "Lista Passivo Circulante: " + listaPassivoCirculante;
//imprimir "Lista Passivo Nao Circulante: " + listaPassivoNaoCirculante;
//imprimir "Lista Patrimonio: " + listaPatrimonioLiquido;

somaAtivoAtual = ((listaAtivoCirculante?.find{it.mascara == '11'}?.saldoAtual?:0.0) + (listaAtivoNaoCirculante?.find{it.mascara == '12'}?.saldoAtual?:0.0));
somaPassivoAtual = ((listaPassivoCirculante?.find{it.mascara == '21'}?.saldoAtual?:0.0) + (listaPassivoNaoCirculante?.find{it.mascara == '22'}?.saldoAtual?:0.0));
somaPatrimonioAtual = listaPatrimonioLiquido?.find{it.mascara == '23'}?.saldoAtual?:0.0;
somaAtivoAnoAnt = ((listaAtivoCirculante?.find{it.mascara == '11'}?.saldoAnoAnt?:0.0) + (listaAtivoNaoCirculante?.find{it.mascara == '12'}?.saldoAnoAnt?:0.0));
somaPassivoAnoAnt = ((listaPassivoCirculante?.find{it.mascara == '21'}?.saldoAnoAnt?:0.0) + (listaPassivoNaoCirculante?.find{it.mascara == '22'}?.saldoAnoAnt?:0.0));
somaPatrimonioAnoAnt = listaPatrimonioLiquido?.find{it.mascara == '23'}?.saldoAnoAnt?:0.0; 

somaTotalPassivoPatrimonioAnoAnt = somaPassivoAnoAnt + somaPatrimonioAnoAnt;
somaTotalPassivoPatrimonio = somaPassivoAtual + somaPatrimonioAtual;

//MAPA RECURSOS E LISTA DO QUADRO DE SUPERÁVIT
mapaRecurso.each{chave, valores ->
  
  se(valores.saldoAtual != 0 || valores.saldoAnoAnt != 0){
    se (valores.mascara != 'N/A'){
      listaNiveisRecursos << [
        mascara: valores.mascara,
        descricao: valores.descricao,
        saldoAnoAnt: valores.saldoAnoAnt,
        saldoAtual: valores.saldoAtual        
      ];    
      somavalorRecursos = somavalorRecursos + valores.saldoAtual ;
      somavalorRecursosAnterior = somavalorRecursosAnterior + valores.saldoAnoAnt;      
    }
  }
}
//imprimir "ListaRecurso:  " + listaNiveisRecursos;

/*** FIM QUADRO SUPERÁVIT ***/
/*ASSINATURAS*/

nomeAssinante1 = "";
cpfAssinante1 = "";
funcaoAssinante1 = "";
complementoAssinante1 = "";
nomeAssinante2 = "";
cpfAssinante2 = "";
funcaoAssinante2 = "";
complementoAssinante2 = "";
nomeAssinante3 = "";
cpfAssinante3 = "";
funcaoAssinante3 = "";
complementoAssinante3 = "";
nomeAssinante4 = "";
cpfAssinante4 = "";
funcaoAssinante4 = "";
complementoAssinante4 = "";
nomeAssinante5 = "";
cpfAssinante5 = "";
funcaoAssinante5 = "";
complementoAssinante5 = "";

assinantes = Dados.contabilidade.v1.assinatura;
camposAssinantes = "assinante.nome,assinante.cpfFormatado,assinante.funcao,assinante.complemento,ordem";

se (codigoAssinatura != nulo){
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
}senao{
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}

percorrer(assinantes.busca(campos: camposAssinantes, criterio: criteriosAssinantes, ordenacao: "assinante.ordem asc")) {assinatura ->
  
  se(assinatura.ordem == 1) {
    nomeAssinante1 = assinatura.assinante.nome;
    cpfAssinante1 = assinatura.assinante.cpfFormatado;
    funcaoAssinante1 = assinatura.assinante.funcao;
    complementoAssinante1 = assinatura.assinante.complemento;
    continuar();
  }
  se(assinatura.ordem == 2) {
    nomeAssinante2 = assinatura.assinante.nome;
    cpfAssinante2 = assinatura.assinante.cpfFormatado;
    funcaoAssinante2 = assinatura.assinante.funcao;
    complementoAssinante2 = assinatura.assinante.complemento;
    continuar();
  }
  se(assinatura.ordem == 3) {
    nomeAssinante3 = assinatura.assinante.nome;
    cpfAssinante3 = assinatura.assinante.cpfFormatado;
    funcaoAssinante3 = assinatura.assinante.funcao;
    complementoAssinante3 = assinatura.assinante.complemento;
    continuar();
  }
  se(assinatura.ordem == 4) {
    nomeAssinante4 = assinatura.assinante.nome;
    cpfAssinante4 = assinatura.assinante.cpfFormatado;
    funcaoAssinante4 = assinatura.assinante.funcao;
    complementoAssinante4 = assinatura.assinante.complemento;
    continuar();
  }
  se(assinatura.ordem == 5) {
    nomeAssinante5 = assinatura.assinante.nome;
    cpfAssinante5 = assinatura.assinante.cpfFormatado;
    funcaoAssinante5 = assinatura.assinante.funcao;
    complementoAssinante5 = assinatura.assinante.complemento;
    continuar();
  }
}

/*FIM DAS ASSINATURAS*/

fonteDinamica.inserirLinha([
  listaAtivoCirculante: listaAtivoCirculante,
  listaAtivoNaoCirculante: listaAtivoNaoCirculante,
  listaPassivoCirculante: listaPassivoCirculante,
  listaPassivoNaoCirculante: listaPassivoNaoCirculante,
  listaPatrimonioLiquido: listaPatrimonioLiquido,  
  listaNiveisRecursos: listaNiveisRecursos,
  valorGarantiasRecebidas: valorGarantiasRecebidas,
  valorDireitosConveniados: valorDireitosConveniados,
  valorDireitosContratuais : valorDireitosContratuais,
  valorOutrosAtivos: valorOutrosAtivos,
  valorGarantiasConcedidas : valorGarantiasConcedidas,
  valorObrigacoesConveniados: valorObrigacoesConveniados,
  valorObrigacoesContratuais : valorObrigacoesContratuais,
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
  somavalorCompensacoesAtivo : somavalorCompensacoesAtivo,
  somavalorRecursos: somavalorRecursos,
  somavalorPatrimonio: somavalorPatrimonio,
  valorAntAtivoFinanceiro: valorAntAtivoFinanceiro, 
  valorAntAtivoPermanente: valorAntAtivoPermanente, 
  valorAntPassivoFinanceiro: valorAntPassivoFinanceiro, 
  valorAntPassivoPermanente: valorAntPassivoPermanente, 
  valorAntGarantiasRecebidas : valorAntGarantiasRecebidas, 
  valorAntDireitosConveniados: valorAntDireitosConveniados, 
  valorAntDireitosContratuais : valorAntDireitosContratuais, 
  valorAntOutrosAtivos: valorAntOutrosAtivos, 
  valorAntGarantiasConcedidas : valorAntGarantiasConcedidas, 
  valorAntObrigacoesConveniados : valorAntObrigacoesConveniados, 
  valorAntObrigacoesContratuais : valorAntObrigacoesContratuais, 
  valorAntOutrosPassivos : valorAntOutrosPassivos, 
  valorAnttotalAtivo : valorAnttotalAtivo,
  valorAnttotalPassivo : valorAnttotalPassivo,
  valorAntsaldoPatrimonial : valorAntsaldoPatrimonial,
  valorAnttotalPotenciaisAtivos : valorAnttotalPotenciaisAtivos,
  valorAnttotalPotenciaisPassivos : valorAnttotalPotenciaisPassivos,  
  somaAtivoCirculanteAtual : somaAtivoCirculanteAtual,
  somaAtivoCirculanteAnoAnt: somaAtivoCirculanteAnoAnt,
  somaAtivoNaoCirculanteAtual: somaAtivoNaoCirculanteAtual,
  somaAtivoNaoCirculanteAnoAnt: somaAtivoNaoCirculanteAnoAnt,
  somaPassivoCirculanteAtual: somaPassivoCirculanteAtual,
  somaPassivoCirculanteAnoAnt: somaPassivoCirculanteAnoAnt,
  somaPassivoNaoCirculanteAtual: somaPassivoNaoCirculanteAtual,
  somaPassivoNaoCirculanteAnoAnt: somaPassivoNaoCirculanteAnoAnt,
  somaPatrimonioAtual: somaPatrimonioAtual,
  somaPatrimonioAnoAnt: somaPatrimonioAnoAnt,
  somaAtivoAtual : somaAtivoAtual,
  somaAtivoAnoAnt : somaAtivoAnoAnt,
  somaPassivoAtual : somaPassivoAtual,
  somaPassivoAnoAnt : somaPassivoAnoAnt,
  somaTotalPassivoPatrimonioAnoAnt : somaTotalPassivoPatrimonioAnoAnt,  
  somaTotalPassivoPatrimonio : somaTotalPassivoPatrimonio, 
  somavalorRecursosAnterior: somavalorRecursosAnterior,
  nomeAssinante1 : nomeAssinante1,
  cpfAssinante1 : cpfAssinante1,
  funcaoAssinante1 : funcaoAssinante1,
  complementoAssinante1 : complementoAssinante1,
  nomeAssinante2 : nomeAssinante2,
  cpfAssinante2 : cpfAssinante2,
  funcaoAssinante2 : funcaoAssinante2,
  complementoAssinante2 : complementoAssinante2,
  nomeAssinante3 : nomeAssinante3,
  cpfAssinante3 : cpfAssinante3,
  funcaoAssinante3 : funcaoAssinante3,
  complementoAssinante3 : complementoAssinante3,
  nomeAssinante4 : nomeAssinante4,
  cpfAssinante4 : cpfAssinante4,
  funcaoAssinante4 : funcaoAssinante4,
  complementoAssinante4 : complementoAssinante4,
  nomeAssinante5 : nomeAssinante5,
  cpfAssinante5 : cpfAssinante5,
  funcaoAssinante5: funcaoAssinante5
]);

retornar fonteDinamica