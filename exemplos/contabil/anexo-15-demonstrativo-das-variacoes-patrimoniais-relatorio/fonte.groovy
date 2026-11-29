esquema = [
  mascara: Esquema.caracter,
  descricaoConta : Esquema.caracter,
  saldoAtual : Esquema.numero,
  somaNivel2: Esquema.numero,
  saldoAnoAnt: Esquema.numero,
  somaAnoAntNivel2: Esquema.numero,
  totalGeralAnoAnt: Esquema.numero,
  quebra : Esquema.inteiro,
  relatoriosDinamicos : Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

mascara = "";
descricaoConta = "";
saldoAtual = 0;
mapaDVP = [:];
retirarIntra = 'N'


// Organiza os parâmetros inseridos pelo usuário
entidade  = parametros.entidade?.valor?:nulo;
exercicio   = parametros.exercicio?.valor?:nulo;
consolidado =   parametros.consolidado.selecionado.valor;
mes = parametros.mes.selecionado.valor;
nivel = parametros.nivel?.selecionado?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
emitirAnoAnt = parametros.emitirAnoAnt?.selecionado?.valor?:nulo;
exercicioAnt = (exercicio - 1);

dataUltimoDiaMes = {ano, mes ->
  data = Datas.data(ano, mes, 1)
  data = data + 1.mes
  return data - 1.dia
}  

dataIni = Datas.data(exercicio, 1, 1).format("yyyy-MM-dd");
dataFin = dataUltimoDiaMes(exercicio,Integer.valueOf(mes)).format("yyyy-MM-dd");

listaEntidades =[];


se ((consolidado =='S') || ((consolidado =='N') && (entidade == nulo))) {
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


mascaraTeste = "";
/*FONTE CONFIGURACAO PLANO DE CONTAS*/
configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao;
criterioPlanoContas = "entidade.id in ($listaEntidadesLimpa) and exercicio.ano = $exercicio";
camposPlanoContas = "configuracao.id,entidade.id";

percorrer(configPlanoContas.busca(criterio: criterioPlanoContas, campos: camposPlanoContas)){config ->
  
  //identifica o plano de conta de cada Entidade para inserir as contas no MAPA  
  configPlano = config.configuracao.id;  
  
  /*FONTE CONTAS CONTABEIS / CRIA O MAPA COM TODAS AS CONTAS*/
  camposContas = "configuracao.id, mascara, mascaraFormatada, mascaraFormatadaReduzida, descricao, nivel";
  criterioContas = "(mascara like '3%' or mascara like '4%') and nivel >=2 and nivel <= $nivel and configuracao.id = $configPlano";
  ordenacaoContas = "mascara asc";
  contasContabil = Dados.contabilidade.v1.contaContabil;
  
  percorrer(contasContabil.busca(campos: camposContas, criterio: criterioContas, ordenacao: ordenacaoContas)){ contasContabil ->
    
    mascaraLimpa = contasContabil.mascaraFormatadaReduzida.substituir(".","");
    mascaraTeste = contasContabil.mascaraFormatadaReduzida;
    
    se (Caracteres.tamanho(mascaraLimpa) == 2){
      descricaoConta = contasContabil.descricao
    }senao{
      descricaoConta = Caracteres.repetir("  ", Caracteres.tamanho(mascaraLimpa)) + contasContabil.descricao
    }
    
    
    chaveDVP = [
      chaveUnica: mascaraLimpa
    ];
    
    se(!mapaDVP[chaveDVP]){
      mapaDVP[chaveDVP] = [
        mascara : mascaraTeste,
        descricaoConta : descricaoConta,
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
    fonteCSV = Dados.contabilidade.v1.fonteAnexoDemonstracaoVariacoesPatrimoniaisDVP;
    camposFonteCSV = "entidade, mascaraReduzido, valor, linha, mes, exercicio, intraOFSS";
    percorrer(fonteCSV.busca(parametros: [entidadeId: idCorrente, exercicio: exercicioAnt],campos:camposFonteCSV)){ entidadeCSV->
      entidadeConsolidado = idCorrente;
      achouEntidade = "true";    
    }    
  }
}

/*FONTE CSV*/
balanceteDVPAnoAnt = Dados.contabilidade.v1.fonteAnexoDemonstracaoVariacoesPatrimoniaisDVP;
camposDVPAnoAnt = "entidade, mascaraReduzido, valor, linha, mes, exercicio, intraOFSS";
ordenacaoDVP = "conta.mascara asc";
p_DVPAnoAnt =  [
  exercicio: exercicioAnt,
  entidadeId: entidadeConsolidado
];

balanceteDVPAnoAnt = balanceteDVPAnoAnt
.busca(campos: camposDVPAnoAnt,
       ordenacao: ordenacaoDVP,                             
       parametros: p_DVPAnoAnt);


se ((consolidado =='S') || ((consolidado =='N') && (entidade == nulo))) {
  retirarIntra = 'S'
}

se (emitirAnoAnt == 'S' && entidadeConsolidado != ""){ 
  //Percorre a fonte de Anos Anteriores
  percorrer(balanceteDVPAnoAnt){ anoAnt ->
    
    //Variaveis   
    mesAnt = Numeros.numero(anoAnt.mes);
    mascaraAnoAnt = anoAnt.mascaraReduzido;
    ehIntraOFSS = anoAnt.intraOFSS;
    valorAnoAnt = Numeros.arredonda(Numeros.numero(anoAnt.valor),2);
    entidadeAnoAnt = Integer.valueOf(anoAnt.entidade);
    
    se((Integer.valueOf(anoAnt.exercicio) != exercicioAnt)){
      continuar();       
    }
    
    se((Integer.valueOf(anoAnt.entidade) != listaEntidades.find{item -> item == Integer.valueOf(anoAnt.entidade)})){
      continuar();
    }
    
    //Não carrega as contas intras OFSS quando consolidado.
    se ((retirarIntra == 'S') && (ehIntraOFSS =='S')){
      continuar()
    }
    
    
    chaveDVP = [
      chaveUnica: mascaraAnoAnt
    ];
    
    se (mesAnt <= Numeros.numero(mes)){
      se(mapaDVP[chaveDVP]){
        mapaDVP[chaveDVP] << [
          saldoAnoAnt: mapaDVP[chaveDVP].saldoAnoAnt + valorAnoAnt
        ];    
      }senao{
        mapaDVP[chaveDVP] = [
          mascara : mascaraAnoAnt,
          descricaoConta : "EXISTENTE SOMENTE CSV",
          saldoAtual: 0.0,
          saldoAnoAnt: valorAnoAnt
        ];    
      }
      
      /*Alimenta valores na conta de nível 2 do MAPA*/
      
      mascaraAnoAntSintetica = Caracteres.esquerda(mascaraAnoAnt,2);
      
      chaveDVP = [
        chaveUnica: mascaraAnoAntSintetica
      ];
      
      se (mesAnt <= Numeros.numero(mes)){
        se(mapaDVP[chaveDVP]){
          mapaDVP[chaveDVP] << [
            saldoAnoAnt: mapaDVP[chaveDVP].saldoAnoAnt + valorAnoAnt
          ];    
        }
      }
    }
  }
}

percorrer (listaEntidades){ entidades->
  
  //Declaração das variáveis do Balancete Dinâmico
  camposDVP = "conta.mascaraReduzidaFormatada, conta.descricao, saldoAnterior, totalDebito, totalCredito, saldoAtual, conta.tipo, conta.id";
  
  p_configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id =" +entidades+ " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro: true).configuracao?.id?:0; 
  
  // Cria variável organizando a ordenação da busca na fonte do balancete de verificação
  ordenacaoDVP = "conta.mascara asc";
  
  // Cria variável atribuindo os valores dos parâmetros que são passados para a fonte.
  p_DVP =  [exercicio: exercicio, 
            entidadeId: entidades, 
            configuracaoPlanoContasId: p_configPlanoContas, 
            dataInicial:dataIni, 
            dataFinal: dataFin]
  
  criterioDVP = "(conta.mascara like '3*' or conta.mascara like '4*') and conta.nivel >=2 and conta.nivel <= $nivel and identificacao.tipo != 'E'";
  
  //monta o critério para não retornar as contas intra OFSS quando for consolidado (ignora as contas com 5º dígito igual a "2")
  se (retirarIntra == 'S'){
    criterioDVP = "(conta.mascara like '3*' or conta.mascara like '4*') and conta.nivel >=2 and conta.nivel <= $nivel and contaAnalitica.mascara not like '????2*' and identificacao.tipo != 'E'";
  }
  
  
  //percorre a fonte de dados para busca das contas do DVP.
  balanceteDVP = Dados.contabilidade
  .v1
  .balanceteDinamico
  .busca(campos: camposDVP,
         criterio: criterioDVP,
         ordenacao: ordenacaoDVP,
         parametros: p_DVP);
  
  percorrer(balanceteDVP){ itemDVP ->
    
    idConta = itemDVP.conta.id
    mascara = itemDVP.conta.mascaraReduzidaFormatada
    mascaraLimpa = Caracteres.substituir(itemDVP.conta.mascaraReduzidaFormatada, ".", "")
    
    se (Caracteres.tamanho(mascaraLimpa) == 2){
      descricaoConta = itemDVP.conta.descricao
    }senao{
      descricaoConta = Caracteres.repetir("  ", Caracteres.tamanho(mascaraLimpa)) + itemDVP.conta.descricao
    }
    
    saldoAtual = Numeros.arredonda(itemDVP.saldoAtual,2)
    
    // Objeto contendo os campos que agruparão os resultados
    chaveDVP = [
      chaveUnica: mascaraLimpa
    ];
    
    // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
    se(mapaDVP[chaveDVP]) {
      mapaDVP[chaveDVP] << [
        saldoAtual: mapaDVP[chaveDVP].saldoAtual + itemDVP.saldoAtual,
      ];    
    } senao {
      mapaDVP[chaveDVP] = [
        mascara : mascara,
        descricaoConta : "EXISTENTE SOMENTE CSV",
        saldoAtual: itemDVP.saldoAtual,
        saldoAnoAnt: 0.0
      ];
    }
  }
}

listaAssinaturas = [];


se (codigoAssinatura != nulo){
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
}senao{
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}

camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
ordenacaoAssinantes = "assinante.ordem asc";

assinantes = Dados.contabilidade
.v1
.assinatura
.busca(criterio: criteriosAssinantes,
       campos: camposAssinantes,
       ordenacao: ordenacaoAssinantes);

percorrer(assinantes) { a ->
  listaAssinaturas << [
    nome: a.assinante.nome,
    cpf: a.assinante.cpfFormatado,
    funcao: a.assinante.funcao,
    complemento: a.assinante.complemento
  ];
}

mapaDVP.each{chaves,valores->
  
  //identifica se o Saldo Atual é crédito ou débito
  se (valores.saldoAtual == 0) {
    saldoAtual = valores.saldoAtual;
  } senao {
    se (valores.saldoAtual < 0){ 
      se (valores.mascara.subTexto(0,1)=="4"){
        saldoAtual = valores.saldoAtual * -1
      }senao{
        saldoAtual = valores.saldoAtual
      }
    } senao {
      se (valores.mascara.subTexto(0,1)=="4"){
        saldoAtual = valores.saldoAtual * -1
      }senao{
        saldoAtual = valores.saldoAtual
      }
    }
  }
  
  //identifica se o nível da conta é o primeiro, para então realizar a quebra
  
  quebra = 0;
  
  se (valores.mascara.subTexto(0,1)=="4"){
    quebra = 1
  }
  se (valores.mascara.subTexto(0,1)=="3"){
    quebra = 2
  }
  
  
  // armazena o valor do ano atual quando a máscara tem o nível igual a 2 para depois ser usado na somatórios do relatório.
  // também mostra os valores do ano atual positivos ou negativos conforme os saldos das contas 3 e 4.
  somaNivel2 = 0;
  mascaraLimpa = Caracteres.substituir(valores.mascara, ".", "")
  se (Caracteres.tamanho(mascaraLimpa) == 2){
    se (valores.saldoAtual == 0) {
      somaNivel2 = valores.saldoAtual;
    } senao {
      se (valores.saldoAtual < 0){ 
        se (valores.mascara.subTexto(0,1)=="4"){
          somaNivel2 = valores.saldoAtual * -1
        }senao{
          somaNivel2 = valores.saldoAtual
        }
      } senao {
        se (valores.mascara.subTexto(0,1)=="4"){
          somaNivel2 = valores.saldoAtual 
        }senao{
          somaNivel2 = valores.saldoAtual * -1
        }
      }
    }
    
  }
  
  // armazena o valor do ano anterior quando a máscara tem o nível igual a 2 para depois ser usado na somatórios do relatório.
  // também mostra os valores do ano anterior positivos ou negativos conforme os saldos das contas 3 e 4.
  saldoAnoAnt = 0;
  saldoAnoAnt = valores.saldoAnoAnt;
  
  se (Caracteres.tamanho(mascaraLimpa) == 2){
    somaAnoAntNivel2 = 0
    totalGeralAnoAnt = 0
    se (valores.mascara.subTexto(0,3) in ["4.1","4.2","4.3","4.4","4.5","4.6","4.7","4.8","4.9"]){
      somaAnoAntNivel2 = valores.saldoAnoAnt;
      totalGeralAnoAnt = valores.saldoAnoAnt
    }
    
    se (valores.mascara.subTexto(0,3) in ["3.1","3.2","3.3","3.4","3.5","3.6","3.6","3.7","3.9"]){
      somaAnoAntNivel2 = valores.saldoAnoAnt;
      totalGeralAnoAnt = valores.saldoAnoAnt * -1
    }
  }
  
  se(valores.saldoAtual != 0 || valores.saldoAnoAnt != 0){  
    fonte.inserirLinha([
      mascara: valores.mascara,
      descricaoConta : valores.descricaoConta,
      saldoAtual : saldoAtual,
      somaNivel2 : somaNivel2,
      saldoAnoAnt : saldoAnoAnt,
      somaAnoAntNivel2: somaAnoAntNivel2,
      totalGeralAnoAnt : totalGeralAnoAnt,
      quebra: quebra,
      relatoriosDinamicos : "",
      listaAssinaturas: listaAssinaturas
    ]);
  }  
}

retornar fonte;