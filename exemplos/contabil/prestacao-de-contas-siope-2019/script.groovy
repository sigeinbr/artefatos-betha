// ______                                       _                     
// | ___ \                                     | |                    
// | |_/ /  __ _  _ __   __ _  _ __ ___    ___ | |_  _ __   ___   ___ 
// |  __/  / _` || '__| / _` || '_ ` _ \  / _ \| __|| '__| / _ \ / __|
// | |    | (_| || |   | (_| || | | | | ||  __/| |_ | |   | (_) |\__ \
// \_|     \__,_||_|    \__,_||_| |_| |_| \___| \__||_|    \___/ |___/

// Leitura de parâmetros e criação de variáveis
parametroExercicio   = parametros.p_exercicio.valor;
//parametroPeriodo    = Numeros.numero(parametros.p_bimestre.selecionado.valor);
parametroPeriodo    = Integer.valueOf(String.valueOf(parametros.p_bimestre.selecionado.valor))
p_arqTraducoes  = parametros.p_arqTraducoes.valor?:nulo;
parametrosCSV   = [encoding: "UTF-8", delimitador: ";", entreAspas: "N"];
// parametrosCSV   = [encoding: 'iso-8859-1' , delimitador: ";", entreAspas: "N"];

matriculasEducacaoInfantilCreche = parametros.matriculasEducacaoInfantilCreche.valor;
matriculasEducacaoInfantilPreEscola = parametros.matriculasEducacaoInfantilPreEscola.valor;
matriculasEnsinoFundamental = parametros.matriculasEnsinoFundamental.valor;
matriculasEnsinoMedio = parametros.matriculasEnsinoMedio.valor;
matriculasEnsinoProfissional = parametros.matriculasEnsinoProfissional.valor;
matriculasEnsinoSuperior = parametros.matriculasEnsinoSuperior.valor;
matriculasEducacaoJovensAdultos = parametros.matriculasEducacaoJovensAdultos.valor;
matriculasEducacaoEspecial = parametros.matriculasEducacaoEspecial.valor;


if(matriculasEducacaoInfantilCreche == 0 && 
   matriculasEducacaoInfantilPreEscola == 0 && 
   matriculasEnsinoFundamental == 0 && 
   matriculasEnsinoMedio == 0 && 
   matriculasEnsinoProfissional == 0 && 
   matriculasEnsinoSuperior == 0 && 
   matriculasEducacaoJovensAdultos == 0 && 
   matriculasEducacaoEspecial == 0 ){
  suspender("Pelo menos um dos argumentos 'Matriculas' deve ser maior que zero!");
}


//  _   _               _                      _      
// | | | |             (_)                    (_)     
// | | | |  __ _  _ __  _   __ _ __   __  ___  _  ___ 
// | | | | / _` || '__|| | / _` |\ \ / / / _ \| |/ __|
// \ \_/ /| (_| || |   | || (_| | \ V / |  __/| |\__ \
//  \___/  \__,_||_|   |_| \__,_|  \_/   \___||_||___/

// VARIABEIS BOOLEAN
GERAR_RECEITA     = true;
GERAR_DESPESA     = true;
GERAR_LOG         = true;
MSG_DEBUG_LOG     = true;

// VARIAVEIS REFERENTES AO ARQUIVO CSV

arquivoCSV    = Arquivo.novo("siope.csv", "csv", parametrosCSV);
arquivoLOG    = Arquivo.novo("log_siope.csv", "csv", parametrosCSV);
// Gera o cabeçalho do arquivo de LOG
arquivoLOG.escrever("Tipo; Descrição; Informações;")
arquivoLOG.novaLinha();


mesFim      = (parametroPeriodo * 2); 
objTraducoes  = [];
listaDadosNãoClassificados = [] ;

// VARIAVEIS AUXILIARES
mapaErroTradNatureza = [:];
marcadores = [:];


//  _____                                                      _              
// /  __ \                                                    | |             
// | /  \/  ___   _ __ ___   _ __    ___   _ __    ___  _ __  | |_   ___  ___ 
// | |     / _ \ | '_ ` _ \ | '_ \  / _ \ | '_ \  / _ \| '_ \ | __| / _ \/ __|
// | \__/\| (_) || | | | | || |_) || (_) || | | ||  __/| | | || |_ |  __/\__ \
//  \____/ \___/ |_| |_| |_|| .__/  \___/ |_| |_| \___||_| |_| \__| \___||___/
// | |                                               
// |_|  

// CRIANDO UM MAPA COM A CONFIGURAÇÃO DE MARCADORES 
configuracaoSIOPE = Scripts.siope_configuracao_convenios.importar()
marcadores = configuracaoSIOPE.marcadorConvenios(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

configuracaoSIOPE = Scripts.siope_configuracao_fundeb_quarenta.importar()
marcadores = configuracaoSIOPE.marcadorFUNDEB40(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

configuracaoSIOPE = Scripts.siope_configuracao_fundeb_sessenta.importar()
marcadores = configuracaoSIOPE.marcadorFUNDEB60(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

configuracaoSIOPE = Scripts.siope_configuracao_fundef.importar()
marcadores = configuracaoSIOPE.marcadorAcaoJudicialFUNDEF(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

configuracaoSIOPE = Scripts.siope_configuracao_impostos_transferencias.importar()
marcadores = configuracaoSIOPE.marcadorImpostosTRansferencias(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

configuracaoSIOPE = Scripts.siope_configuracao_nao_contem_marcadores.importar()
marcadores = configuracaoSIOPE.marcadorNaoComtemMarcadores(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

configuracaoSIOPE = Scripts.siope_configuracao_pdde.importar()
marcadores = configuracaoSIOPE.marcadorPDDE(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

configuracaoSIOPE = Scripts.siope_configuracao_pnae.importar()
marcadores = configuracaoSIOPE.marcadorPNAE(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

configuracaoSIOPE = Scripts.siope_configuracao_pnate.importar()
marcadores = configuracaoSIOPE.marcadorPNATE(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

configuracaoSIOPE = Scripts.siope_configuracao_salario_educacao.importar()
marcadores = configuracaoSIOPE.marcadorSalarioEducacao(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

configuracaoSIOPE = Scripts.siope_configuracao_transferencias_fnde.importar()
marcadores = configuracaoSIOPE.marcadorTransferenciasFNDE(marcadores,matriculasEducacaoInfantilCreche,matriculasEducacaoInfantilPreEscola,matriculasEnsinoFundamental,matriculasEnsinoMedio,matriculasEnsinoProfissional,matriculasEnsinoSuperior,matriculasEducacaoJovensAdultos,matriculasEducacaoEspecial);

// IMPORTANDO O COMPONENTE QUE FAZ O DE X PARA DAS NATUREZAS DA RECEITA E DA DESPESA
tradutorNaturezas = Scripts.siope_configuracao_tradutor_naturezas_rec_desp.importar(); 

// IMPORTANDO O COMPONENTE QUE FAZ O DE x PARA DEDUÇÕES DE RECEITA
tradutorNaturezasDeducoes = Scripts.siope_configuracao_tradutor_naturezas_rec_deducoes.importar();

// ______                                       
// |  ___|                                      
// | |_    _   _  _ __    ___   ___    ___  ___ 
// |  _|  | | | || '_ \  / __| / _ \  / _ \/ __|
// | |    | |_| || | | || (__ | (_) ||  __/\__ \
// \_|     \__,_||_| |_| \___| \___/  \___||___/

// Configura o arquivo de traduções, caso informado pelo usuário
// O arquivo de traduções deve possuir o seguinte formato:
// *Uma informação de tradução por linha
// *Dados separados por ponto-e-virgula (;)
// *Dados na seguinte ordem ->
// [Nr Natureza 'DE'];[Nr. Natureza 'PARA'];[Desc Natureza 'PARA']
// *É permitido informar um '%' no campo [Nr. Natureza 'PARA'] indicando que todo
// número informado deverá iniciar com aquele número. Exemplo:
// A linha "100;200;Teste" traduzirá somente as naturezas iguais a 100 para 200, porém
// a linha "100%;200;Teste" traduzirá todas as naturezas que iniciam com 100 para 200.
if(p_arqTraducoes) {
  a = Arquivo.ler(p_arqTraducoes,'txt', [ encoding: 'iso-8859-1' ]);
  percorrer(enquanto:{ a.contemProximaLinha() }){  
    // Indice [0] - Número Natureza 'DE'
    // Indice [1] - Número Natureza 'PARA'
    // Indice [2] - Descrição Natureza 'PARA'
    objTraducoes << a.lerLinha().dividir(~/\;/); 
  }
}

/**********************************************
* TRATA A INSERÇÃO DE LINHA NO LOG DE EVENTOS *
**********************************************/

// Declara o método de escrever valores no log de forma simplificada
escreverLog = { objValores ->
  for(t in objValores){
    arquivoLOG.escrever(t);
  }
  arquivoLOG.novaLinha();
}

// FUNÇÃO QUE ESCREVE DENTRO DO ARQUIVO CSV

escreverCSV = { a, b, c, d, e ->
  if(b != "-1" && c != "-1"){   
    // Inicia a linha informando que é uma linha de valor
    arquivoCSV.escrever("V"); 
    
    // Código da Instituição
    arquivoCSV.escrever(a); 
    
    // Código da Planilha
    arquivoCSV.escrever(b); 
    
    // Código da Natureza
    arquivoCSV.escrever(c); 
    
    // Descrição
    // = d.substituir("–", "-");
    arquivoCSV.escrever(d);
    
    // Objeto Valores
    for(valor in e) { 
      valorFormatado = ("" + valor).substituir(".", ",");
      arquivoCSV.escrever(valorFormatado);    
    }
    
    // Finaliza a linha
    arquivoCSV.novaLinha(); 
  }
}

escreverCSVDadosComplementares = { a ->
  
  // Inicia a linha informando que é uma linha de valor
  arquivoCSV.escrever("V"); 
  
  // Código da Instituição
  arquivoCSV.escrever("1"); 
  
  // Código da Planilha
  arquivoCSV.escrever("663"); 
  
  // Item + Descrição
  arquivoCSV.escrever(a); 
  
  // Finaliza a linha
  arquivoCSV.novaLinha(); 
}

// verifica se existe o componente do De x Para estadual
getDexPara = {
  tentar{
    relacionamentoNaturezas = importar "betha.contabil.siope.relacionado.natureza.estadual"
  }tratar{
    relacionamentoNaturezas = nulo
  }
  return relacionamentoNaturezas
}


// verifica as condições relacionadas ao uso dos marcadores na terceira camada de configurações..
getConsideraMarcador = { param -> 
  //retorno = false
  ret1 = false 
  ret2 = false
  // considera marcador
  if(param.configMarcador.considera == nulo){
    ret1 = true 
  }else{
    for(i in param.configMarcador.considera.dividir(~/,/)){
      ret1 = param.regMarcador.expressao(~/$i/).encontrouPadrao()
      if(!ret1){break}
    }
  }
  // não considera marcador
  if(param.configMarcador.naoConsidera == nulo){
    ret2 = true
  }else{
    for(i in param.configMarcador.naoConsidera.dividir(~/,/)){
      ret2 = (param.regMarcador.expressao(~/$i/).encontrouPadrao() == true) ? false : true
      if(!ret2){break}
    }
  }
  //imprimir ((ret1 && ret2) ? true : false)
  return ((ret1 && ret2) ? true : false)
}


escreveNumero = { desc ->
  descricao = String.valueOf(Numeros.arredonda(BigDecimal.valueOf(desc), 2) + 0.00).replace('.',',')
  pulo = 6
  for(def i = 0; i < descricao.length(); i++){
    if(descricao.length() - pulo > 0){
      esquerda = descricao.esquerda(descricao.length() - pulo)
      direita = descricao.direita(pulo)
      descricao = esquerda + '.' + direita
      pulo += 4
    }
  }
  descricao = descricao.replace('-.','-')
  return descricao
}


getFundebDuplicaLinha = { param ->
  return ((param.marcador.expressao(~/MDE: FUNDEB/).encontrouPadrao() == true && param.natureza.expressao(~/^331/).encontrouPadrao() == true) ? true : false)
}

// gerar log de totalizadores
newMapTotalDesp = [:]
newMapTotalDespSegundaCamada = [:]
LOG_TOTALIZADORES = true
// gerar log de registros
LOG_REGISTROS = true
if(LOG_REGISTROS){
  arqReg = Arquivo.novo("LOG_REGISTRO.csv",'csv')  
  arqReg.escrever("chavePrimeiraCamada,chaveSegundaCamada,marcadores,natureza,valorDotacao,valorEmpenhado,valorLiquidado,valorPago,dadosEmpemho")
  arqReg.novaLinha()
}




// _____                _                     _            ___                       _               
// /  __ \              | |                   | |          / _ \                     (_)              
// | /  \/  ___   _ __  | |_   ___  _   _   __| |  ___    / /_\ \ _ __   __ _  _   _  _ __   __  ___  
// | |     / _ \ | '_ \ | __| / _ \| | | | / _` | / _ \   |  _  || '__| / _` || | | || |\ \ / / / _ \ 
// | \__/\| (_) || | | || |_ |  __/| |_| || (_| || (_) |  | | | || |   | (_| || |_| || | \ V / | (_) |
// \____/ \___/ |_| |_| \__| \___| \__,_| \__,_| \___/   \_| |_/|_|    \__, | \__,_||_|  \_/   \___/ 

// ______                    _  _          
// | ___ \                  (_)| |         
// | |_/ /  ___   ___   ___  _ | |_   __ _ 
// |    /  / _ \ / __| / _ \| || __| / _` |
// | |\ \ |  __/| (__ |  __/| || |_ | (_| |
// \_| \_| \___| \___| \___||_| \__| \__,_|


// Verifica se o script está configurado para gerar as linhas relacionadas à receita
//se(GERAR_RECEITA){

buscaBalanceteReceita = {
  // Cria o mapa que ficarão salvos os dados a serem inseridos
  mapaReceitas = [:];
  
  // Configuração dos filtros da busca 
  criteriosReceitas = "exercicio.ano = $parametroExercicio" + 
    " and mes <= $mesFim";
  
  /*imprimir "DEBUG RECEITAS"
imprimir "criteriosReceitas : " + criteriosReceitas*/
  // Lista os campos necessários no retorno da busca
  camposReceitas = "receita.natureza(numero, descricao, tipo, nivel), valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio.deducaoReceita.descricao, recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(id, numero, descricao, tipo), naturezaNivel2(id, numero, descricao, tipo), naturezaNivel3(id, numero, descricao, tipo), naturezaNivel4(id, numero, descricao, tipo), naturezaNivel5(id, numero, descricao, tipo), naturezaNivel6(id, numero, descricao, tipo), naturezaNivel7(id, numero, descricao, tipo), naturezaNivel8(id, numero, descricao, tipo), naturezaNivel9(id, numero, descricao, tipo), naturezaNivel10(id, numero, descricao, tipo), recurso.marcadores, receita.marcadores, deducaoExercicio.deducaoReceita.id,recurso.marcadores";
  
  // Faz a ordenação do resultado da busca
  ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";
  
  // Faz a busca propriamente dita
  bReceitas = Dados.contabilidade
  .v1
  .movimentacaoBalanceteMensalReceita
  .busca(criterio: criteriosReceitas,
         campos: camposReceitas,
         ordenacao: ordenacaoReceitas);
  
  codInstituicao  = 1;  
  codPlanilha     = 1;
  
  // Loop com os dados retornados pela busca
  percorrer(bReceitas){ bR ->
    // Faz a busca dos marcadores configurados, buscado primeiro na configuração do recurso,
    // e caso não encontrar, na configuração da receita.
    /*marcadores = bR.receita.marcadores?:"";    
se(marcadores == "") { marcadores = bR.recurso.marcadores?:""; }
//Caso não encontrou o marcador padrão, descosidera essa linha do cálculo
//se(!marcadores.expressao(~//).encontrouPadrao()) { continuar(); }*/
    
    nivelMaxReceita = bR.receita.natureza.nivel;  
    switch(nivelMaxReceita) {
      case 10 :
      numeroNatureza = bR.naturezaNivel10.numero
      descNatureza   = bR.naturezaNivel10.descricao
      break;
      case 9  :
      numeroNatureza = bR.naturezaNivel9.numero
      descNatureza   = bR.naturezaNivel9.descricao
      break;
      case 8 :
      numeroNatureza = bR.naturezaNivel8.numero
      descNatureza   = bR.naturezaNivel8.descricao
      break;
      case 7 :
      numeroNatureza = bR.naturezaNivel7.numero
      descNatureza   = bR.naturezaNivel7.descricao
      break;
      case 6  :
      numeroNatureza = bR.naturezaNivel6.numero
      descNatureza   = bR.naturezaNivel6.descricao
      break;
      case 5  :
      numeroNatureza = bR.naturezaNivel5.numero
      descNatureza   = bR.naturezaNivel5.descricao
      break;
      case 4 :
      numeroNatureza = bR.naturezaNivel4.numero
      descNatureza   = bR.naturezaNivel4.descricao
      break;
      case 3  :
      numeroNatureza = bR.naturezaNivel3.numero
      descNatureza   = bR.naturezaNivel3.descricao
      break;
      case 2 :
      numeroNatureza = bR.naturezaNivel2.numero
      descNatureza   = bR.naturezaNivel2.descricao
      break;
      case 1  :
      numeroNatureza = bR.naturezaNivel1.numero
      descNatureza   = bR.naturezaNivel1.descricao
      break;
    }
    
    se (bR.deducaoExercicio.deducaoReceita.id == 0){
      valorAnoSeguinte = 0;
      valorPrevisao = bR.valorPrevisto;
      valorReceitas = bR.valorRealizado;
      // Traduz o número da natureza
      //t = tradutorNaturezas.traduzirNatureza(numeroNatureza, descNatureza,objTraducoes,arquivoLOG,recurso?.marcadores?:"")
      // Traduz o número da natureza ( De x Para)
      t = nulo;
      if(relacionamentoNaturezas){ // de x para estadual
        t = relacionamentoNaturezas.traduzirNatureza(numeroNatureza, descNatureza,objTraducoes,arquivoLOG,bR.recurso?.numero?:"") // para despesa não precisamos passar o recurso para o de x para
      }
      if(!t || ((t?.numeroNatureza?:"-1") == "-1" || (t?.descNatureza?:"-1") == "-1")) { // de x para federal
        t = tradutorNaturezas.traduzirNatureza(numeroNatureza, descNatureza,objTraducoes,arquivoLOG,bR.recurso?.marcadores?:"")
      }
      if(!t || ((t?.numeroNatureza?:"-1") == "-1" || (t?.descNatureza?:"-1") == "-1")) {
        // Grava o erro no log (numeroNatureza = -1 -> Não encontrado)
        g = [numeroNatureza: numeroNatureza, descNatureza: descNatureza];
        mapaErroTradNatureza[g] = [];    
        continuar(); // se tiver um erro de de x para ele não gerar o valor dentro do siope... visto que ele da um continuar...
      }
    }senao{        
      // Calcula os valores necessários
      valorAnoSeguinte = 0;
      valorPrevisao = bR.valorPrevisto.abs();
      valorReceitas = bR.valorRealizado.abs();
      // Traduz o número da natureza (DEDUÇOES)
      t = tradutorNaturezasDeducoes.traduzirNaturezaDeducoes(numeroNatureza, descNatureza,objTraducoes,arquivoLOG)
      //t = traduzirNatureza(numeroNatureza, descNatureza); 
    }
    
    se(t.numeroNatureza == "-1" || t.descNatureza == "-1") {
      // Grava o erro no log (numeroNatureza = -1 -> Não encontrado)
      g = [numeroNatureza: numeroNatureza, descNatureza: descNatureza];
      mapaErroTradNatureza[g] = [];
      // Impede de salvar os dados de natureza não identificada no arquivo
      continuar();
    }
    
    // Cria o agrupador do mapa
    grupo = [
      instituicao: codInstituicao,
      planilha: codPlanilha,
      numeroNatureza: t.numeroNatureza
    ]; 
    
    /*imprimir numeroNatureza + ";" + t.numeroNatureza + ";" +
valorPrevisao + ";" + //String.valueOf(bR.valorPrevisto)   + ";" + 
valorReceitas //+ ";" + //String.valueOf(bR.valorRealizado)  + ";" + */
    //valorAnoSeguinte
    
    // Trata os valores do grupo, esperando primeira ocorrência
    se(mapaReceitas[grupo]) {
      mapaReceitas[grupo] = [
        descNatureza: t.descNatureza,
        valorPrevisao: mapaReceitas[grupo].valorPrevisao + valorPrevisao,
        valorReceitas: mapaReceitas[grupo].valorReceitas + valorReceitas,
        valorAnoSeguinte: mapaReceitas[grupo].valorAnoSeguinte + valorAnoSeguinte
      ];
    } senao {
      mapaReceitas[grupo] = [
        descNatureza: t.descNatureza,
        valorPrevisao: valorPrevisao,
        valorReceitas: valorReceitas,
        valorAnoSeguinte: valorAnoSeguinte
      ];    
    }  
    //}
  }
  
  // ALIMENTAR VALORES DO ANO SEGUINTE
  // Configuração dos filtros da busca 
  if(parametroPeriodo == 6){
    criteriosReceitas = "exercicio.ano = ${parametroExercicio+1} and mes = 1"  
    // Faz a busca propriamente dita
    bReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(criterio: criteriosReceitas,
                                                                                campos: camposReceitas,
                                                                                ordenacao: ordenacaoReceitas);
    codInstituicao  = 1;  
    codPlanilha     = 1;
    // Loop com os dados retornados pela busca
    percorrer(bReceitas){ bR ->
      nivelMaxReceita = bR.receita.natureza.nivel;  
      switch(nivelMaxReceita){
        case 10 :
        numeroNatureza = bR.naturezaNivel10.numero
        descNatureza   = bR.naturezaNivel10.descricao
        break;
        case 9  :
        numeroNatureza = bR.naturezaNivel9.numero
        descNatureza   = bR.naturezaNivel9.descricao
        break;
        case 8 :
        numeroNatureza = bR.naturezaNivel8.numero
        descNatureza   = bR.naturezaNivel8.descricao
        break;
        case 7 :
        numeroNatureza = bR.naturezaNivel7.numero
        descNatureza   = bR.naturezaNivel7.descricao
        break;
        case 6  :
        numeroNatureza = bR.naturezaNivel6.numero
        descNatureza   = bR.naturezaNivel6.descricao
        break;
        case 5  :
        numeroNatureza = bR.naturezaNivel5.numero
        descNatureza   = bR.naturezaNivel5.descricao
        break;
        case 4 :
        numeroNatureza = bR.naturezaNivel4.numero
        descNatureza   = bR.naturezaNivel4.descricao
        break;
        case 3  :
        numeroNatureza = bR.naturezaNivel3.numero
        descNatureza   = bR.naturezaNivel3.descricao
        break;
        case 2 :
        numeroNatureza = bR.naturezaNivel2.numero
        descNatureza   = bR.naturezaNivel2.descricao
        break;
        case 1  :
        numeroNatureza = bR.naturezaNivel1.numero
        descNatureza   = bR.naturezaNivel1.descricao
        break;
      }
      
      se (bR.deducaoExercicio.deducaoReceita.id == 0){
        valorAnoSeguinte = bR.valorPrevisto.abs();
        // Traduz o número da natureza
        t = nulo;
        if(relacionamentoNaturezas){ // de x para estadual
          t = relacionamentoNaturezas.traduzirNatureza(numeroNatureza, descNatureza,objTraducoes,arquivoLOG,bR.recurso?.numero?:"") // para despesa não precisamos passar o recurso para o de x para
        }
        if(!t || ((t?.numeroNatureza?:"-1") == "-1" || (t?.descNatureza?:"-1") == "-1")) { // de x para federal
          t = tradutorNaturezas.traduzirNatureza(numeroNatureza, descNatureza,objTraducoes,arquivoLOG,bR.recurso?.marcadores?:"")
        }
        if(!t || ((t?.numeroNatureza?:"-1") == "-1" || (t?.descNatureza?:"-1") == "-1")) {
          // Grava o erro no log (numeroNatureza = -1 -> Não encontrado)
          g = [numeroNatureza: numeroNatureza, descNatureza: descNatureza];
          mapaErroTradNatureza[g] = [];    
          continuar() ; // se tiver um erro de de x para ele não gerar o valor dentro do siope... visto que ele da um continuar...
        }
      }senao{        
        // Calcula os valores necessários
        valorAnoSeguinte = bR.valorPrevisto.abs();
        // Traduz o número da natureza (DEDUÇOES)
        t = tradutorNaturezasDeducoes.traduzirNaturezaDeducoes(numeroNatureza, descNatureza,objTraducoes,arquivoLOG)
        //t = traduzirNatureza(numeroNatureza, descNatureza); 
      }
      se(t.numeroNatureza == "-1" || t.descNatureza == "-1") {
        // Grava o erro no log (numeroNatureza = -1 -> Não encontrado)
        g = [numeroNatureza: numeroNatureza, descNatureza: descNatureza];
        mapaErroTradNatureza[g] = [];
        // Impede de salvar os dados de natureza não identificada no arquivo
        continuar() ;
      }
      // Cria o agrupador do mapa
      grupo = [
        instituicao: codInstituicao,
        planilha: codPlanilha,
        numeroNatureza: t.numeroNatureza
      ]; 
      // Trata os valores do grupo, esperando primeira ocorrência
      se(mapaReceitas[grupo]) {
        mapaReceitas[grupo] << [
          descNatureza: t.descNatureza,
          valorAnoSeguinte: mapaReceitas[grupo].valorAnoSeguinte + valorAnoSeguinte
        ];
      } senao {
        mapaReceitas[grupo] = [
          descNatureza: t.descNatureza,
          valorPrevisao: 0.00,
          valorReceitas: 0.00,
          valorAnoSeguinte: valorAnoSeguinte
        ];    
      }  
    }
  }
  
  // Escreve os valores deduzidos no .csv
  mapaReceitas.each{ k, v ->
    escreverCSV(
      k.instituicao,
      k.planilha,
      k.numeroNatureza,
      v.descNatureza,
      [
        v.valorPrevisao,
        v.valorReceitas,
        v.valorAnoSeguinte
      ]
    ); 
  }
  
  // Adiciona os dados do mapa de erros no arquivo de forma simplificada (sem repetição)
  mapaErroTradNatureza.each { k, v ->
    escreverLog([
      "ERRO",
      "Traduzir Natureza",
      "Não foi encontrada uma tradução DE-PARA para a natureza $k.numeroNatureza - $k.descNatureza"
    ]);
  }
}




//  ______                                     
// |  _  \                                    
// | | | |  ___  ___  _ __    ___  ___   __ _ 
// | | | | / _ \/ __|| '_ \  / _ \/ __| / _` |
// | |/ / |  __/\__ \| |_) ||  __/\__ \| (_| |
// |___/   \___||___/| .__/  \___||___/ \__,_|
//                   | |                      
//                   |_|

setMarcadorFirst = { param -> 
  desc = ""
  switch(param) {
    case { it -> it.expressao(~/MDE: Impostos e transferências destinados MDE/).encontrouPadrao() == true } : desc = "MDE: Impostos e transferências destinados MDE" ; break ; 
    case { it -> it.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() == true } : desc = "MDE: FUNDEB 60%" ; break ; 
    case { it -> it.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() == true } : desc = "MDE: FUNDEB 40%" ; break ; 
    case { it -> it.expressao(~/MDE: PNAE/).encontrouPadrao() == true } : desc = "MDE: PNAE" ; break ; 
    case { it -> it.expressao(~/MDE: PNATE/).encontrouPadrao() == true } : desc = "MDE: PNATE" ; break ; 
    case { it -> it.expressao(~/MDE: PDDE/).encontrouPadrao() == true } : desc = "MDE: PDDE" ; break ; 
    case { it -> it.expressao(~/MDE: Convênios/).encontrouPadrao() == true } : desc = "MDE: Convênios" ; break ; 
    case { it -> it.expressao(~/MDE: Transferências FNDE/).encontrouPadrao() == true } : desc = "MDE: Transferências FNDE" ; break ; 
    case { it -> it.expressao(~/MDE: Salário-educação/).encontrouPadrao() == true } : desc = "MDE: Salário-educação" ; break ; 
  }
  return desc 
}

getMarcadorFirst = { param -> 
  desc = ""
  switch(param) {
    case { it -> it.expressao(~/MDE: Impostos e transferências destinados MDE/).encontrouPadrao() == true } : desc = param ; break ; 
    case { it -> it.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() == true } : desc = param ; break ; 
    case { it -> it.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() == true } : desc = param ; break ; 
    case { it -> it.expressao(~/MDE: PNAE/).encontrouPadrao() == true } : desc = param ; break ; 
    case { it -> it.expressao(~/MDE: PNATE/).encontrouPadrao() == true } : desc = param ; break ; 
    case { it -> it.expressao(~/MDE: PDDE/).encontrouPadrao() == true } : desc = param ; break ; 
    case { it -> it.expressao(~/MDE: Convênios/).encontrouPadrao() == true } : desc = param ; break ; 
    case { it -> it.expressao(~/MDE: Transferências FNDE/).encontrouPadrao() == true } : desc = param ; break ; 
    case { it -> it.expressao(~/MDE: Salário-educação/).encontrouPadrao() == true } : desc = param ; break ; 
  }
  
  // trata o cenário de um registro de recurso ter alem do marcador da camada principal, ele ter também creche e pré escola juntos no mesmo recurso... 
  if(desc != "" && param.expressao(~/MDE: Pré-escola/).encontrouPadrao() == true && param.expressao(~/MDE: Creche/).encontrouPadrao() == true ){
    desc = "" //vemos retornar vazio para ele entrar em uma condição no script que ele pegue e verifique novamente se é creche ou pré escola por uma classificação feita no empenho...
  }  
  return desc 
}



// função que alimenta os dados do mapa da despesa
inputDadoSiope = { param -> 
  //imprimir param
  mapa = param.mapaDespesas
  valorDotacao = ((param.movimento.valorDotacao != 0) ? ((param.movimento.valorDotacao * param.percentual)/100) : 0.00)
  valorEmpenhado = ((param.movimento.valorEmpenhado != 0) ? ((param.movimento.valorEmpenhado * param.percentual)/100) : 0.00);
  valorLiquidado = ((param.movimento.valorLiquidado != 0) ? ((param.movimento.valorLiquidado * param.percentual)/100) : 0.00);
  valorPago = ((param.movimento.valorPago != 0) ? ((param.movimento.valorPago * param.percentual)/100) : 0.00);
  valorOrcadoAnoSeguinte = ((param.movimento.valorOrcadoAnoSeguinte != 0) ? ((param.movimento.valorOrcadoAnoSeguinte * param.percentual)/100) : 0.00);
  
  if(mapa[param.grupo]){
    mapa[param.grupo] << [
      descNatureza: param.natureza.descNatureza, 
      dotacaoAtualizada: mapaDespesas[grupo].dotacaoAtualizada + valorDotacao,
      despesasEmpenhadas: mapaDespesas[grupo].despesasEmpenhadas + valorEmpenhado,
      despesasLiquidadas: mapaDespesas[grupo].despesasLiquidadas + valorLiquidado,
      despesasPagas: mapaDespesas[grupo].despesasPagas + valorPago,
      despOrcadaAnoSeguinte: mapaDespesas[grupo].despOrcadaAnoSeguinte + valorOrcadoAnoSeguinte
    ];     
  }else{
    mapa[param.grupo] = [
      descNatureza: param.natureza.descNatureza, 
      dotacaoAtualizada: valorDotacao,
      despesasEmpenhadas: valorEmpenhado,
      despesasLiquidadas: valorLiquidado,
      despesasPagas: valorPago,
      despOrcadaAnoSeguinte: valorOrcadoAnoSeguinte
    ];
  }     
  return mapa
}


inputDadosFundeb = { param -> 
  // se o registro não for 60 que dizer que ele é 40
  inserirLinha = (param.marcador.expressao(~/60/).encontrouPadrao() == true) ? "60" : "40" // se for 60 a linha 1 se for 40 linha 2
  //newMap = param.mapFUNDEB
  valorDotacao = ((param.movimento.valorDotacao != 0) ? ((param.movimento.valorDotacao * param.percentual)/100) : 0.00)
  valorEmpenhado = ((param.movimento.valorEmpenhado != 0) ? ((param.movimento.valorEmpenhado * param.percentual)/100) : 0.00);
  valorLiquidado = ((param.movimento.valorLiquidado != 0) ? ((param.movimento.valorLiquidado * param.percentual)/100) : 0.00);
  valorPago = ((param.movimento.valorPago != 0) ? ((param.movimento.valorPago * param.percentual)/100) : 0.00);
  valorOrcadoAnoSeguinte = ((param.movimento.valorOrcadoAnoSeguinte != 0) ? ((param.movimento.valorOrcadoAnoSeguinte * param.percentual)/100) : 0.00);
  
  for(i in 1..2){ // temos que inserir duas linhas a do 60 e 40
    order = []
    if( i == 1 ){
      order = [ grupo : param.grupo ,  fundeb : "60"]
    }else{
      order = [ grupo : param.grupo ,  fundeb : "40"]
    }
    // inserir linha dentro do map tudo zerado, no final eu alimento
    if(!param.mapFUNDEB[order]){
      param.mapFUNDEB[order] = [
        descNatureza: param.natureza.descNatureza, 
        dotacaoAtualizada: 0.00,
        despesasEmpenhadas: 0.00,
        despesasLiquidadas: 0.00,
        despesasPagas: 0.00,
        despOrcadaAnoSeguinte: 0.00
      ];
    }
  }
  
  // finalizando a parte de inserir as linhas zeradas para quando não temos um registro no map, agora vamos alimentar a linha que precisa ser alimentada
  order = [grupo : param.grupo , fundeb : inserirLinha]
  /*imprimir "grupo upDate : " +  order*/
  param.mapFUNDEB[order] << [
    descNatureza: param.natureza.descNatureza, 
    dotacaoAtualizada: param.mapFUNDEB[order].dotacaoAtualizada + valorDotacao,
    despesasEmpenhadas: param.mapFUNDEB[order].despesasEmpenhadas + valorEmpenhado,
    despesasLiquidadas: param.mapFUNDEB[order].despesasLiquidadas + valorLiquidado,
    despesasPagas: param.mapFUNDEB[order].despesasPagas + valorPago,
    despOrcadaAnoSeguinte: param.mapFUNDEB[order].despOrcadaAnoSeguinte + valorOrcadoAnoSeguinte
  ]; 
  return param.mapFUNDEB
}


mapEmpenhos = [:]

buscaBalanceteDespesa = {
  
  // Cria o mapa que ficarão salvos os dados a serem inseridos
  mapaDespesas = [:];
  // Configuração dos filtros da busca 
  criteriosDespesas = "exercicio.ano = $parametroExercicio" + 
    " and mes <= $mesFim and  despesa.funcao.numero = 12" + 
    " and despesa.natureza.numero not like '__71%' and despesa.natureza.numero not like '__73%' and despesa.natureza.numero not like '__74%'";
  // FILTROS DEBUG
  /*criteriosDespesas += " and empenho.numeroCadastro.numero in (6571,6570)"*/
  /*criteriosDespesas += " and empenho.natureza.numero like '33903919%'"*/
  
  //criteriosDespesas += " and despesa.subfuncao.numero = 365"
  //criteriosDespesas += " and despesa.subfuncao.numero = 306 and recurso.id in (5435,5448,5451,5469,5503,5505,5531,5536,5548,5558) and empenho.numeroCadastro.numero in (2223,541)"
  
  ordenacaoBalDespesa = "despesa.natureza.numero" // Cria variável organizando a ordenação da busca na fonte de balancete de despesa
  // Campos que serão lidos do balancete de despesas
  camposBalDespesa = "entidade.nome,empenho.numeroCadastro.numero,despesa.numero, despesa.organograma(numero, descricao), despesa.funcao(numero, descricao), despesa.subfuncao(numero, descricao), despesa.programa(numero, descricao), despesa.acao(numero, descricao), despesa.natureza(numero, descricao), recurso(numero, descricao), valorPrevisto, valorAlteracao, valorBloqueado, valorEmpenhado, valorEmLiquidado, valorLiquidado, valorPago, mes, tipoRegistro, despesa.natureza.nivel, naturezaNivel3(numero, nivel, descricao), naturezaNivel4(numero, nivel, descricao), naturezaNivel5(numero, nivel, descricao), naturezaNivel6(numero, nivel, descricao), naturezaNivel7(numero, nivel, descricao), naturezaNivel8(numero, nivel, descricao), naturezaNivel9(numero, nivel, descricao), naturezaNivel10(numero, nivel, descricao), empenho.marcadores, recurso.marcadores, despesa.marcadores, empenho.natureza(numero,nivel), empenho.entidade.nome, empenho.exercicio.ano, empenho(data, valor, numero)";
  
  // Objeto de busca na fonte de balancetes de despesa
  movimentacaoDespesa = Dados.contabilidade
  .v1
  .movimentacaoBalanceteMensalDespesa
  .busca(criterio: criteriosDespesas, 
         campos: camposBalDespesa,
         ordenacao: ordenacaoBalDespesa);
  
  // verifica se existe o componente de configurações estadual, essa configuração é feita por recurso, e desnecessita os marcadores nos cadastros (exceto : Creche, Pré escola, Transporte escolar)
  tentar{
    config = importar "betha.contabil.siope.configuracao.estadual"
  }tratar{
    config = null
  }
  
  final naoContemMarcador = "NAO_CONTEM_MARCADOR" // constante com o 'marcador' NAO_CONTEM_MARCADOR
  listNotClassif = [] // lista de registros não classificados, ou com problema na classificação, isso resultará em um log
  newMapFUNDEB = [:] // mapa para armazenar os registros do fundeb 60 e 40 
  
  for(mD in movimentacaoDespesa){ 
    
    dadosEmpenho = [
      entidade: mD.empenho.entidade.nome?:"",
      exercicio: mD.empenho.exercicio.ano?:"",
      numero: mD.empenho.numeroCadastro.numero?:"",
      data: mD.empenho.data.formatar("dd/MM/yyyy"),
      valor: mD.empenho.valor?:""        
    ];
    
    // busca sempre od marcadores do recurso primeiro, caso não tenha ele busca os marcadores da despesa, e se não tiver vai para a configuração estadual (de x para de recursos)
    marcadoresDespesa = getMarcadorFirst(mD.recurso.marcadores?:""); 
    /*imprimir "getMarcadorFirst : $marcadoresDespesa"*/
    // caso o recurso não contemple os dados com o de x para de recursos, temos que buscar os dados dos marcadores para tentar classificar esse registro
    if(marcadoresDespesa == ""){
      marcadoresDespesa = setMarcadorFirst((mD.recurso.marcadores?:"" != "") ? mD.recurso.marcadores : mD.despesa.marcadores?:"" )
      marcadorTransporteEscolar = "";
      marcador = mD.empenho.marcadores?:""; // marcador do empenho somente para a terceira camada, para verificar 3 possibilidades (Creche, Pré Escola, Transporte escolar)
      // condição creche ou pré escola
      marcadorCrechePreEscola = ""
      if(mD.despesa.subfuncao.numero == 365){
        // temos que verificar se é creche ou pré escola..
        if(marcador == "") { marcador = mD.recurso.marcadores?:""; }
        if(marcador == "") { marcador = mD.despesa.marcadores?:""; }
        imprimir "1 . marcadoresDespesa : $marcador"
        // TODO : Melhorar o metodo de escolha do creche e pré escola quando o registro de empenho ou o recurso tiver os dois marcadores.
        if(marcador.expressao(~/MDE: Pré-escola/).encontrouPadrao() == true){ marcadorCrechePreEscola = "MDE: Pré-escola" ; /*imprimir "Recurso : $mD.recurso.numero;Numero : $mD.empenho.numeroCadastro.numero"*/}
        /*imprimir "marcadorCrechePreEscola : $marcadorCrechePreEscola"*/
        if(marcador.expressao(~/MDE: Creche/).encontrouPadrao() == true){ marcadorCrechePreEscola = "MDE: Creche" ; /*imprimir "Recurso : $mD.recurso.numero;Numero : $mD.empenho.numeroCadastro.numero"*/}
        /*imprimir "marcadorCrechePreEscola : $marcadorCrechePreEscola"*/
        if(marcadorCrechePreEscola != ""){ 
          marcadoresDespesa += ",".concat(marcadorCrechePreEscola) 
        }else{
          listNotClassif << [tipoLog : "SEM_MARCADOR_CRECHE_PRE_ESCOLA" ,chavesCamadas : "$marcadoresDespesa" ,marcadoresRegistro : marcadoresDespesa , dadosRegistro : String.valueOf(dadosEmpenho),dadosClassificacao : "N/A"]
        }
      }
      // condição do transporte escolar
      if(marcador.expressao(~/MDE: Transporte escolar/).encontrouPadrao() == true && marcadorCrechePreEscola == ""){ marcadoresDespesa += (marcadoresDespesa == "") ? "MDE: Transporte escolar" : ",".concat("MDE: Transporte escolar") }
      /*imprimir "2 . marcadoresDespesa : $marcadoresDespesa"*/
    } // fim da classificação do registro
    
    // configuração estadual, sempre prevalece a configuração dos marcadores do recurso, em caso de não haver marcadores no recurso ele busca a camada estadual
    marcadoresDespesa = getMarcadorFirst(marcadoresDespesa); // se o marcador despesa tiver apenas marcadores secundarios, sem ser da camada principal, limpamos a variavel para entrar novamente nos if's de classificação 
    if(marcadoresDespesa == ""){
      if(config){ 
        marcadoresDespesa = config.congifSiopeEstadual(mD.recurso.numero)
        if(marcadoresDespesa == ""){ // caso não tenha configuração estatual para o recurso, vamos absorver por meio do marcador do recurso a configuração desejada pelo cliente, isso torna mais flexivel a nossa geração..
          marcadoresDespesa = mD.recurso.marcadores?:""
        }
        marcadorTransporteEscolar = "";
        marcador = mD.empenho.marcadores?:""; // marcador do empenho somente para a terceira camada, para verificar 3 possibilidades (Creche, Pré Escola, Transporte escolar)
        // condição creche ou pré escola
        marcadorCrechePreEscola = ""
        if(mD.despesa.subfuncao.numero == 365){
          // temos que verificar se é creche ou pré escola..
          if(marcador == "") { marcador = mD.recurso.marcadores?:""; }
          if(marcador == "") { marcador = mD.despesa.marcadores?:""; }
          /*imprimir "1 . marcadoresDespesa : $marcador"*/
          // TODO : Melhorar o metodo de escolha do creche e pré escola quando o registro de empenho ou o recurso tiver os dois marcadores.
          if(marcador.expressao(~/MDE: Pré-escola/).encontrouPadrao() == true){ marcadorCrechePreEscola = "MDE: Pré-escola" ; /*imprimir "Recurso : $mD.recurso.numero;Numero : $mD.empenho.numeroCadastro.numero"*/}
          /*imprimir "marcadorCrechePreEscola : $marcadorCrechePreEscola"*/
          if(marcador.expressao(~/MDE: Creche/).encontrouPadrao() == true){ marcadorCrechePreEscola = "MDE: Creche" ; /*imprimir "Recurso : $mD.recurso.numero;Numero : $mD.empenho.numeroCadastro.numero"*/}
          /*imprimir "marcadorCrechePreEscola : $marcadorCrechePreEscola"*/
          if(marcadorCrechePreEscola != ""){ 
            marcadoresDespesa += ",".concat(marcadorCrechePreEscola) 
          }else{
            listNotClassif << [tipoLog : "SEM_MARCADOR_CRECHE_PRE_ESCOLA" ,chavesCamadas : "$marcadoresDespesa" ,marcadoresRegistro : marcadoresDespesa , dadosRegistro : String.valueOf(dadosEmpenho),dadosClassificacao : "N/A"]
          }
        }
        // condição do transporte escolar
        if(marcador.expressao(~/MDE: Transporte escolar/).encontrouPadrao() == true && marcadorCrechePreEscola == ""){ marcadoresDespesa += ",".concat("MDE: Transporte escolar") ; /*imprimir "Recurso : $mD.recurso.numero;Numero : $mD.empenho.numeroCadastro.numero"*/}
      }
    }
    marcadoresDespesa = marcadoresDespesa.replace(", ",","); // esse cara faz a limpeza do espaços a mais na string de marcadores, depois quado usado na lista ele zoa com a consulta de chave... nunca retirar esse comando.
    
    /*imprimir "3 . marcadoresDespesa : $marcadoresDespesa"
imprimir "subFuncao : $mD.despesa.subfuncao.numero"*/
    
    // Descobre qual o nível mais analítico da despesa
    nivelAnalitico = 3; 
    if(mD.naturezaNivel4.numero != ""){ nivelAnalitico = 4; }
    if(mD.naturezaNivel5.numero != ""){ nivelAnalitico = 5; }
    if(mD.naturezaNivel6.numero != ""){ nivelAnalitico = 6; }
    if(mD.naturezaNivel7.numero != ""){ nivelAnalitico = 7; }
    if(mD.naturezaNivel8.numero != ""){ nivelAnalitico = 8; }
    if(mD.naturezaNivel9.numero != ""){ nivelAnalitico = 9; }
    if(mD.naturezaNivel10.numero != ""){ nivelAnalitico = 10; }
    
    // Feito dessa maneira para possibilitar gerar os níveis sintéticos para analise.
    for(i in nivelAnalitico..nivelAnalitico) {
      if(i == 3) { numeroNatureza = mD.naturezaNivel3.numero; descNatureza   = mD.naturezaNivel3.descricao; }
      if(i == 4) { numeroNatureza = mD.naturezaNivel4.numero; descNatureza   = mD.naturezaNivel4.descricao; } 
      if(i == 5) { numeroNatureza = mD.naturezaNivel5.numero; descNatureza   = mD.naturezaNivel5.descricao; }
      if(i == 6) { numeroNatureza = mD.naturezaNivel6.numero; descNatureza   = mD.naturezaNivel6.descricao; }
      if(i == 7) { numeroNatureza = mD.naturezaNivel7.numero; descNatureza   = mD.naturezaNivel7.descricao; }
      if(i == 8) { numeroNatureza = mD.naturezaNivel8.numero; descNatureza   = mD.naturezaNivel8.descricao; }
      if(i == 9) { numeroNatureza = mD.naturezaNivel9.numero; descNatureza   = mD.naturezaNivel9.descricao; } 
      if(i == 10) { numeroNatureza = mD.naturezaNivel10.numero; descNatureza   = mD.naturezaNivel10.descricao; }
    }
    
    // Atribui o valor das informações que serão escritas no CSV
    numeroSubfuncao = String.valueOf(mD.despesa.subfuncao.numero);  // precisamos que ela seja string para comparação dentro do mapa    
    valorDotacao = (mD.valorPrevisto + mD.valorAlteracao)?:0.0; 
    valorEmpenhado = mD.valorEmpenhado?:0.0;
    valorLiquidado = mD.valorLiquidado?:0.0;
    valorPago = mD.valorPago?:0.0;
    valorOrcadoAnoSeguinte = 0.0;
    
    valores = [
      valorDotacao           : valorDotacao,
      valorEmpenhado         : valorEmpenhado,
      valorLiquidado         : valorLiquidado,
      valorPago              : valorPago,
      valorOrcadoAnoSeguinte : valorOrcadoAnoSeguinte
    ];
    
    // Traduz o número da natureza ( De x Para)
    t = nulo;
    if(relacionamentoNaturezas){ // de x para estadual
      t = relacionamentoNaturezas.traduzirNatureza(numeroNatureza, descNatureza,objTraducoes,arquivoLOG,"") // para despesa não precisamos passar o recurso para o de x para
    }
    if(!t || ((t?.numeroNatureza?:"-1") == "-1" || (t?.descNatureza?:"-1") == "-1")) { // de x para federal
      t = tradutorNaturezas.traduzirNatureza(numeroNatureza, descNatureza,objTraducoes,arquivoLOG,"")
    }
    if(!t || ((t?.numeroNatureza?:"-1") == "-1" || (t?.descNatureza?:"-1") == "-1")) {
      // Grava o erro no log (numeroNatureza = -1 -> Não encontrado)
      g = [numeroNatureza: numeroNatureza, descNatureza: descNatureza];
      mapaErroTradNatureza[g] = [];    
      continue; // se tiver um erro de de x para ele não gerar o valor dentro do siope... visto que ele da um continuar...
    }
    
    // configuração de geração do arquivo
    // classificar registro dentro das configurações do SIOPE
    isMarcador = ((marcadoresDespesa != "") ? true : false) // verificar se existe marcador 
    /*imprimir "isMarcador : $isMarcador"*/
    isMultiplyMarcadores = false
    listMarcadores = []
    listSegundaCamadaMarcadores = []
    isCamada1 = false
    isCamada2 = false 
    chavePrimeiraCamada = ""
    chaveSegundaCamada = ""
    if(isMarcador){ // se existir marcadores, vamos verificar se existe mais de um marcador
      isMultiplyMarcadores = ((marcadoresDespesa.dividir(~/,/).size() > 1) ? true : false) // verifica se existe mais de um marcador
      /*imprimir "isMultiplyMarcadores : $isMultiplyMarcadores"*/
      if(isMultiplyMarcadores){// se existir mais de um marcador eu jogo dentro do array de marcadores
        // cria um array de marcadores para a segunda camada, depois tentarei achar o marcador da primeira camada e excluir ele da lista da segunda camada, para ficar apenas os marcadores que não usei ainda
        listSegundaCamadaMarcadores = marcadoresDespesa.dividir(~/,/) // cria a lista de marcadores quando existe mais de um marcador
      }
      listMarcadores = marcadoresDespesa.dividir(~/,/) // cria a lista de marcadores para verificar se existe marcador na primeira camada.
    }else{ // caso não contenha marcador, classifica como não contendo marcadores
      marcadoresDespesa = naoContemMarcador
      listMarcadores = marcadoresDespesa.dividir(~/,/)
    }
    
    // classificando o registro na primeira camada do siope 
    for(marc in listMarcadores){ // verifica se algum dos marcadores é valido para a primeira camada do siope
      if(marcadores[marc]){
        chavePrimeiraCamada = marc
        //imprimir marc
        isCamada1 = true 
        break; //  o primeiro que cair entra... e será a verdade do marcador
      }
    }
    if(!isCamada1){ // se ainda não tivermos a primeira camada do siope fixada o registro caira nos registros sem marcadores
      isCamada1 = true 
      chavePrimeiraCamada = naoContemMarcador
    }
    
    // classificando a segunda camada do siope, prioriza sempre o marcador, e depois a subfunção
    if(listMarcadores.size() > 0){ // se a lista de marcadores for maior que um, ai entra aqui porque o segundo marcador pode existir dentro da chave
      for(i in listMarcadores){
        if(marcadores[chavePrimeiraCamada][i]){ // verifica se algum dos outros marcadores que existe no empenho, recurso ou despesa compoem a chave da segunda camada.
          chaveSegundaCamada = i
          isCamada2 = true
          break;
        }
      }
    }
    /*}else{*/
    if(!isCamada2){
      if(marcadores[chavePrimeiraCamada][numeroSubfuncao]){ // se cair aqui é porque a subfunção atendeu a chave
        chaveSegundaCamada = numeroSubfuncao;
        isCamada2 = true
      }    
    }
    if(!isCamada2){ // caso a segunda camada ainda não tenha sido classificada tentamos achar com a chave 'NAO_CONTEM_MARCADOR'.
      //imprimir 'ainda não estou classificado!!'
      if(marcadores[chavePrimeiraCamada][naoContemMarcador]){
        isCamada2 = true
        chaveSegundaCamada = naoContemMarcador
        //imprimir "$naoContemMarcador"
      }else{ // esse cara vai entrar na lista de registros não classificador, temos que armazenar ele para gerar um log depois
        listNotClassif << [tipoLog : "ERRO" , chavesCamadas : "SEM CHAVES" , marcadoresRegistro : marcadoresDespesa, dadosRegistro : String.valueOf(dadosEmpenho),dadosClassificacao : "Não Classificado"]
        continue ; // o continue vai fazer eu não ter que me preocupar com as condições ou classificação ao sair desse if visto que já vamos passar para o próximo registro
      }
    }
    
    //verificação bosca os dados do mapa de configurações de marcadores para geração dos arquivos
    getRegGeracao = marcadores[chavePrimeiraCamada][chaveSegundaCamada]
    /*imprimir "getRegGeracao : $getRegGeracao"*/
    isMultyList = ((getRegGeracao.size() > 1) ? true : false ) // variavel que mostra se possui quebra de proporção ou não para o registro
    /*imprimir "isMultyList : $isMultyList"*/
    
    if(isMultyList){
      isGerouRegistro = false
      /*imprimir "-----------------"
imprimir dadosEmpenho.numero*/
      for(reg in getRegGeracao){
        // falta fazer o controle do marcador e não considerar marcador que está na lista, como por exemplo o 365..
        // olhar o codigo oficial do SIOPE para analisar se estou compreedendo todos os cenários....
        /*imprimir "reg > $reg"*/
        considera = getConsideraMarcador([regMarcador : marcadoresDespesa , configMarcador : [considera : reg.marcadores?:reg.marcador , naoConsidera :reg.naoConsideraMarcadores ]])
        if(considera){
          isGerouRegistro = true
          grupo = [instituicao: "1",planilha: reg.planilha,numeroNatureza: t.numeroNatureza];
          if(getFundebDuplicaLinha([marcador : marcadoresDespesa , natureza : t.numeroNatureza])){ // verifica se o registro é ou não referente ao FUNDEB
            newMapFUNDEB = inputDadosFundeb([
              marcador : marcadoresDespesa,
              natureza : t,
              grupo : grupo,
              movimento : valores,
              percentual : reg.percentual,
              mapFUNDEB : newMapFUNDEB
            ])
          }else{
            mapaDespesas = inputDadoSiope([
              natureza : t,
              grupo : grupo,
              movimento : valores,
              percentual : reg.percentual,
              mapaDespesas : mapaDespesas
            ])
          }
          // geração de log's
          if(LOG_REGISTROS){ 
            arqReg.escrever("PrimeiraCamada : ".concat(chavePrimeiraCamada)) ;
            arqReg.escrever("SegundaCamada : ".concat(chaveSegundaCamada)) ; 
            arqReg.escrever("Marcadores : ".concat("{$marcadoresDespesa}")) ; 
            arqReg.escrever("Natureza : ".concat(String.valueOf(t))) ; 
            arqReg.escrever(String.valueOf(((valores.valorDotacao != 0) ? ((valores.valorDotacao * reg.percentual)/100) : 0.00))) ;                
            arqReg.escrever(String.valueOf(((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * reg.percentual)/100) : 0.00))) ;                
            arqReg.escrever(String.valueOf(((valores.valorLiquidado != 0) ? ((valores.valorLiquidado * reg.percentual)/100) : 0.00))) ;  
            arqReg.escrever(String.valueOf(((valores.valorPago != 0) ? ((valores.valorPago * reg.percentual)/100) : 0.00))) ;  
            arqReg.escrever("DadosEmpenho : ".concat(String.valueOf(dadosEmpenho))) ; 
            arqReg.escrever("DadosDespesa : ".concat(String.valueOf("{numero : $mD.despesa.numero , natureza : $mD.despesa.natureza.numero }"))) ; 
            arqReg.escrever("idPlanilha : ".concat(String.valueOf(reg.planilha))) ; 
            arqReg.novaLinha() ; 
          }
          if(LOG_TOTALIZADORES){
            if(newMapTotalDesp[chavePrimeiraCamada]){ // agrupamento de totalizadores pega segunda camada
              newMapTotalDesp[chavePrimeiraCamada] << [valorEmpenhado : newMapTotalDesp[chavePrimeiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * reg.percentual)/100) : 0.00)] 
            }else{
              newMapTotalDesp[chavePrimeiraCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * reg.percentual)/100) : 0.00)] 
            }
            if(newMapTotalDespSegundaCamada[chaveSegundaCamada]){ // agrupamento de totalizadores pela primeira camada 
              newMapTotalDespSegundaCamada[chaveSegundaCamada] << [valorEmpenhado : newMapTotalDespSegundaCamada[chaveSegundaCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * reg.percentual)/100) : 0.00)] 
            }else{
              newMapTotalDespSegundaCamada[chaveSegundaCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * reg.percentual)/100) : 0.00)] 
            }
          } // fim dos log's
        }
      }
      // depois de interar sobre todas as configurações, caso nenhum registro tenha sido gerado, gerar um registro no log para aquele empenho
      if(!isGerouRegistro && valores.valorEmpenhado != 0.00){
        listNotClassif << [tipoLog : "ERRO" , chavesCamadas : "$chavePrimeiraCamada - $chaveSegundaCamada" , marcadoresRegistro : listSegundaCamadaMarcadores.join(","),  dadosRegistro : String.valueOf(dadosEmpenho),dadosClassificacao : String.valueOf(reg)]
      }
    }else{
      /*imprimir getRegGeracao[0]*/
      if(!getRegGeracao[0].marcadores && !getRegGeracao[0].naoConsideraMarcadores){ // caso os dois campos do mapa de configuração forem nulos posso gerar o registro no arquivo sem mais verificações
        grupo = [instituicao: "1",planilha: getRegGeracao[0].planilha,numeroNatureza: t.numeroNatureza];
        if(getFundebDuplicaLinha([marcador : marcadoresDespesa , natureza : t.numeroNatureza])){ // verifica se o registro é ou não referente ao FUNDEB
          newMapFUNDEB = inputDadosFundeb([
            marcador : marcadoresDespesa,
            natureza : t,
            grupo : grupo,
            movimento : valores,
            percentual : getRegGeracao[0].percentual,
            mapFUNDEB : newMapFUNDEB
          ])
        }else{
          mapaDespesas = inputDadoSiope([
            natureza : t,
            grupo : grupo,
            movimento : valores,
            percentual : getRegGeracao[0].percentual,
            mapaDespesas : mapaDespesas
          ])
        }
        // geração de log's
        if(LOG_REGISTROS){ 
          arqReg.escrever("PrimeiraCamada : ".concat(chavePrimeiraCamada)) ;
          arqReg.escrever("SegundaCamada : ".concat(chaveSegundaCamada)) ; 
          arqReg.escrever("Marcadores : ".concat("{$marcadoresDespesa}")) ; 
          arqReg.escrever("Natureza : ".concat(String.valueOf(t))) ; 
          arqReg.escrever(String.valueOf(((valores.valorDotacao != 0) ? ((valores.valorDotacao * getRegGeracao[0].percentual)/100) : 0.00))) ;                
          arqReg.escrever(String.valueOf(((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00))) ;                
          arqReg.escrever(String.valueOf(((valores.valorLiquidado != 0) ? ((valores.valorLiquidado * getRegGeracao[0].percentual)/100) : 0.00))) ;  
          arqReg.escrever(String.valueOf(((valores.valorPago != 0) ? ((valores.valorPago * getRegGeracao[0].percentual)/100) : 0.00))) ;  
          arqReg.escrever("DadosEmpenho : ".concat(String.valueOf(dadosEmpenho))) ; 
          arqReg.escrever("DadosDespesa : ".concat(String.valueOf("{numero : $mD.despesa.numero , natureza : $mD.despesa.natureza.numero }"))) ; 
          arqReg.escrever("idPlanilha : ".concat(String.valueOf(getRegGeracao[0].planilha))) ; 
          arqReg.novaLinha() ; 
        }
        if(LOG_TOTALIZADORES){
          if(newMapTotalDesp[chavePrimeiraCamada]){
            newMapTotalDesp[chavePrimeiraCamada] << [valorEmpenhado : newMapTotalDesp[chavePrimeiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
          }else{
            newMapTotalDesp[chavePrimeiraCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
          }
          if(newMapTotalDespSegundaCamada[chaveSegundaCamada]){ // agrupamento de totalizadores pela primeira camada 
            newMapTotalDespSegundaCamada[chaveSegundaCamada] << [valorEmpenhado : newMapTotalDespSegundaCamada[chaveSegundaCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
          }else{
            newMapTotalDespSegundaCamada[chaveSegundaCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
          }
        } // fim dos log's
      }else{  // caso os campos 'marcadores' ou 'naoConsideraMarcadores' for diferente de nulo temos que fazer verificações antes de gerar
        considera = getConsideraMarcador([regMarcador : marcadoresDespesa , configMarcador : [considera :  getRegGeracao[0].marcadores?:getRegGeracao[0].marcador , naoConsidera : getRegGeracao[0].naoConsideraMarcadores ]])
        /*imprimir  "considera >> $considera"
imprimir "naoConsidera >> $naoConsidera"*/
        if(considera){
          grupo = [instituicao: "1",planilha: getRegGeracao[0].planilha,numeroNatureza: t.numeroNatureza];
          if(getFundebDuplicaLinha([marcador : marcadoresDespesa , natureza : t.numeroNatureza])){ // verifica se o registro é ou não referente ao FUNDEB
            newMapFUNDEB = inputDadosFundeb([
              marcador : marcadoresDespesa,
              natureza : t,
              grupo : grupo,
              movimento : valores,
              percentual : getRegGeracao[0].percentual,
              mapFUNDEB : newMapFUNDEB
            ])
          }else{
            mapaDespesas = inputDadoSiope([
              natureza : t,
              grupo : grupo,
              movimento : valores,
              percentual : getRegGeracao[0].percentual,
              mapaDespesas : mapaDespesas
            ])
          }
          if(LOG_REGISTROS){ 
            arqReg.escrever("PrimeiraCamada : ".concat(chavePrimeiraCamada)) ;
            arqReg.escrever("SegundaCamada : ".concat(chaveSegundaCamada)) ; 
            arqReg.escrever("Marcadores : ".concat("{$marcadoresDespesa}")) ; 
            arqReg.escrever("Natureza : ".concat(String.valueOf(t))) ; 
            arqReg.escrever(String.valueOf(((valores.valorDotacao != 0) ? ((valores.valorDotacao * getRegGeracao[0].percentual)/100) : 0.00))) ;                
            arqReg.escrever(String.valueOf(((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00))) ;                
            arqReg.escrever(String.valueOf(((valores.valorLiquidado != 0) ? ((valores.valorLiquidado * getRegGeracao[0].percentual)/100) : 0.00))) ;  
            arqReg.escrever(String.valueOf(((valores.valorPago != 0) ? ((valores.valorPago * getRegGeracao[0].percentual)/100) : 0.00))) ;  
            arqReg.escrever("DadosEmpenho : ".concat(String.valueOf(dadosEmpenho))) ; 
            arqReg.escrever("DadosDespesa : ".concat(String.valueOf("{numero : $mD.despesa.numero , natureza : $mD.despesa.natureza.numero }"))) ; 
            arqReg.escrever("idPlanilha : ".concat(String.valueOf(getRegGeracao[0].planilha))) ; 
            arqReg.novaLinha() ; 
          }
          if(LOG_TOTALIZADORES){
            if(newMapTotalDesp[chavePrimeiraCamada]){
              newMapTotalDesp[chavePrimeiraCamada] << [valorEmpenhado : newMapTotalDesp[chavePrimeiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
            }else{
              newMapTotalDesp[chavePrimeiraCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
            }
            if(newMapTotalDespSegundaCamada[chaveSegundaCamada]){ // agrupamento de totalizadores pela primeira camada 
              newMapTotalDespSegundaCamada[chaveSegundaCamada] << [valorEmpenhado : newMapTotalDespSegundaCamada[chaveSegundaCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
            }else{
              newMapTotalDespSegundaCamada[chaveSegundaCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
            }
          } // fim dos log's
        }else{
          // registro não será gerado por alguma configuração adicional não atendida, gerar log...
          if(valores.valorEmpenhado != 0.00){
            listNotClassif << [tipoLog : "ALERTA" ,chavesCamadas : "$chavePrimeiraCamada - $chaveSegundaCamada" ,marcadoresRegistro : listSegundaCamadaMarcadores.join(","), dadosRegistro : String.valueOf(dadosEmpenho),dadosClassificacao : String.valueOf(getRegGeracao[0])]
          }
        }
      }
    }
  }
  
  // GERANDO VALORES PROXIMOS ANOS
  if(parametroPeriodo == 6){
    // Configuração dos filtros da busca 
    criteriosDespesas = "exercicio.ano = ${parametroExercicio + 1}" + 
                        " and mes = 1 and  despesa.funcao.numero = 12" + 
                        " and despesa.natureza.numero not like '__71%' and despesa.natureza.numero not like '__73%' and despesa.natureza.numero not like '__74%'";
    // Objeto de busca na fonte de balancetes de despesa
    movimentacaoDespesa = Dados.contabilidade
    .v1
    .movimentacaoBalanceteMensalDespesa
    .busca(criterio: criteriosDespesas, 
       campos: camposBalDespesa,
       ordenacao: ordenacaoBalDespesa);
    for(mD in movimentacaoDespesa){ 
      dadosEmpenho = [
        entidade: mD.empenho.entidade.nome?:"",
        exercicio: mD.empenho.exercicio.ano?:"",
        numero: mD.empenho.numeroCadastro.numero?:"",
        data: mD.empenho.data.formatar("dd/MM/yyyy"),
        valor: mD.empenho.valor?:""        
      ];
      
      // busca sempre od marcadores do recurso primeiro, caso não tenha ele busca os marcadores da despesa, e se não tiver vai para a configuração estadual (de x para de recursos)
      marcadoresDespesa = getMarcadorFirst(mD.recurso.marcadores?:""); 
      /*imprimir "getMarcadorFirst : $marcadoresDespesa"*/
      // caso o recurso não contemple os dados com o de x para de recursos, temos que buscar os dados dos marcadores para tentar classificar esse registro
      if(marcadoresDespesa == ""){
        marcadoresDespesa = setMarcadorFirst((mD.recurso.marcadores?:"" != "") ? mD.recurso.marcadores : mD.despesa.marcadores?:"" )
        marcadorTransporteEscolar = "";
        marcador = mD.empenho.marcadores?:""; // marcador do empenho somente para a terceira camada, para verificar 3 possibilidades (Creche, Pré Escola, Transporte escolar)
        // condição creche ou pré escola
        marcadorCrechePreEscola = ""
        if(mD.despesa.subfuncao.numero == 365){
          // temos que verificar se é creche ou pré escola..
          if(marcador == "") { marcador = mD.recurso.marcadores?:""; }
          if(marcador == "") { marcador = mD.despesa.marcadores?:""; }
          imprimir "1 . marcadoresDespesa : $marcador"
          // TODO : Melhorar o metodo de escolha do creche e pré escola quando o registro de empenho ou o recurso tiver os dois marcadores.
          if(marcador.expressao(~/MDE: Pré-escola/).encontrouPadrao() == true){ marcadorCrechePreEscola = "MDE: Pré-escola" ; /*imprimir "Recurso : $mD.recurso.numero;Numero : $mD.empenho.numeroCadastro.numero"*/}
          /*imprimir "marcadorCrechePreEscola : $marcadorCrechePreEscola"*/
          if(marcador.expressao(~/MDE: Creche/).encontrouPadrao() == true){ marcadorCrechePreEscola = "MDE: Creche" ; /*imprimir "Recurso : $mD.recurso.numero;Numero : $mD.empenho.numeroCadastro.numero"*/}
          /*imprimir "marcadorCrechePreEscola : $marcadorCrechePreEscola"*/
          if(marcadorCrechePreEscola != ""){ 
            marcadoresDespesa += ",".concat(marcadorCrechePreEscola) 
          }else{
            listNotClassif << [tipoLog : "SEM_MARCADOR_CRECHE_PRE_ESCOLA" ,chavesCamadas : "$marcadoresDespesa" ,marcadoresRegistro : marcadoresDespesa , dadosRegistro : String.valueOf(dadosEmpenho),dadosClassificacao : "N/A"]
          }
        }
        // condição do transporte escolar
        if(marcador.expressao(~/MDE: Transporte escolar/).encontrouPadrao() == true && marcadorCrechePreEscola == ""){ marcadoresDespesa += (marcadoresDespesa == "") ? "MDE: Transporte escolar" : ",".concat("MDE: Transporte escolar") }
        /*imprimir "2 . marcadoresDespesa : $marcadoresDespesa"*/
      } // fim da classificação do registro
      
      // configuração estadual, sempre prevalece a configuração dos marcadores do recurso, em caso de não haver marcadores no recurso ele busca a camada estadual
      marcadoresDespesa = getMarcadorFirst(marcadoresDespesa); // se o marcador despesa tiver apenas marcadores secundarios, sem ser da camada principal, limpamos a variavel para entrar novamente nos if's de classificação 
      if(marcadoresDespesa == ""){
        if(config){ 
          marcadoresDespesa = config.congifSiopeEstadual(mD.recurso.numero)
          if(marcadoresDespesa == ""){ // caso não tenha configuração estatual para o recurso, vamos absorver por meio do marcador do recurso a configuração desejada pelo cliente, isso torna mais flexivel a nossa geração..
            marcadoresDespesa = mD.recurso.marcadores?:""
          }
          marcadorTransporteEscolar = "";
          marcador = mD.empenho.marcadores?:""; // marcador do empenho somente para a terceira camada, para verificar 3 possibilidades (Creche, Pré Escola, Transporte escolar)
          // condição creche ou pré escola
          marcadorCrechePreEscola = ""
          if(mD.despesa.subfuncao.numero == 365){
            // temos que verificar se é creche ou pré escola..
            if(marcador == "") { marcador = mD.recurso.marcadores?:""; }
            if(marcador == "") { marcador = mD.despesa.marcadores?:""; }
            /*imprimir "1 . marcadoresDespesa : $marcador"*/
            // TODO : Melhorar o metodo de escolha do creche e pré escola quando o registro de empenho ou o recurso tiver os dois marcadores.
            if(marcador.expressao(~/MDE: Pré-escola/).encontrouPadrao() == true){ marcadorCrechePreEscola = "MDE: Pré-escola" ; /*imprimir "Recurso : $mD.recurso.numero;Numero : $mD.empenho.numeroCadastro.numero"*/}
            /*imprimir "marcadorCrechePreEscola : $marcadorCrechePreEscola"*/
            if(marcador.expressao(~/MDE: Creche/).encontrouPadrao() == true){ marcadorCrechePreEscola = "MDE: Creche" ; /*imprimir "Recurso : $mD.recurso.numero;Numero : $mD.empenho.numeroCadastro.numero"*/}
            /*imprimir "marcadorCrechePreEscola : $marcadorCrechePreEscola"*/
            if(marcadorCrechePreEscola != ""){ 
              marcadoresDespesa += ",".concat(marcadorCrechePreEscola) 
            }else{
              listNotClassif << [tipoLog : "SEM_MARCADOR_CRECHE_PRE_ESCOLA" ,chavesCamadas : "$marcadoresDespesa" ,marcadoresRegistro : marcadoresDespesa , dadosRegistro : String.valueOf(dadosEmpenho),dadosClassificacao : "N/A"]
            }
          }
          // condição do transporte escolar
          if(marcador.expressao(~/MDE: Transporte escolar/).encontrouPadrao() == true && marcadorCrechePreEscola == ""){ marcadoresDespesa += ",".concat("MDE: Transporte escolar") ; /*imprimir "Recurso : $mD.recurso.numero;Numero : $mD.empenho.numeroCadastro.numero"*/}
        }
      }
      marcadoresDespesa = marcadoresDespesa.replace(", ",","); // esse cara faz a limpeza do espaços a mais na string de marcadores, depois quado usado na lista ele zoa com a consulta de chave... nunca retirar esse comando.
      
      /*imprimir "3 . marcadoresDespesa : $marcadoresDespesa"
imprimir "subFuncao : $mD.despesa.subfuncao.numero"*/
      
      // Descobre qual o nível mais analítico da despesa
      nivelAnalitico = 3; 
      if(mD.naturezaNivel4.numero != ""){ nivelAnalitico = 4; }
      if(mD.naturezaNivel5.numero != ""){ nivelAnalitico = 5; }
      if(mD.naturezaNivel6.numero != ""){ nivelAnalitico = 6; }
      if(mD.naturezaNivel7.numero != ""){ nivelAnalitico = 7; }
      if(mD.naturezaNivel8.numero != ""){ nivelAnalitico = 8; }
      if(mD.naturezaNivel9.numero != ""){ nivelAnalitico = 9; }
      if(mD.naturezaNivel10.numero != ""){ nivelAnalitico = 10; }
      
      // Feito dessa maneira para possibilitar gerar os níveis sintéticos para analise.
      for(i in nivelAnalitico..nivelAnalitico) {
        if(i == 3) { numeroNatureza = mD.naturezaNivel3.numero; descNatureza   = mD.naturezaNivel3.descricao; }
        if(i == 4) { numeroNatureza = mD.naturezaNivel4.numero; descNatureza   = mD.naturezaNivel4.descricao; } 
        if(i == 5) { numeroNatureza = mD.naturezaNivel5.numero; descNatureza   = mD.naturezaNivel5.descricao; }
        if(i == 6) { numeroNatureza = mD.naturezaNivel6.numero; descNatureza   = mD.naturezaNivel6.descricao; }
        if(i == 7) { numeroNatureza = mD.naturezaNivel7.numero; descNatureza   = mD.naturezaNivel7.descricao; }
        if(i == 8) { numeroNatureza = mD.naturezaNivel8.numero; descNatureza   = mD.naturezaNivel8.descricao; }
        if(i == 9) { numeroNatureza = mD.naturezaNivel9.numero; descNatureza   = mD.naturezaNivel9.descricao; } 
        if(i == 10) { numeroNatureza = mD.naturezaNivel10.numero; descNatureza   = mD.naturezaNivel10.descricao; }
      }
      
      // Atribui o valor das informações que serão escritas no CSV
      numeroSubfuncao = String.valueOf(mD.despesa.subfuncao.numero);  // precisamos que ela seja string para comparação dentro do mapa    
      valorDotacao = 0.00; 
      valorEmpenhado = 0.00;
      valorLiquidado = 0.00;
      valorPago = 0.00;
      valorOrcadoAnoSeguinte = (mD.valorPrevisto + mD.valorAlteracao)?:0.00 ;
      
      valores = [
        valorDotacao           : valorDotacao,
        valorEmpenhado         : valorEmpenhado,
        valorLiquidado         : valorLiquidado,
        valorPago              : valorPago,
        valorOrcadoAnoSeguinte : valorOrcadoAnoSeguinte
      ];
      
      // Traduz o número da natureza ( De x Para)
      t = nulo;
      if(relacionamentoNaturezas){ // de x para estadual
        t = relacionamentoNaturezas.traduzirNatureza(numeroNatureza, descNatureza,objTraducoes,arquivoLOG,"") // para despesa não precisamos passar o recurso para o de x para
      }
      if(!t || ((t?.numeroNatureza?:"-1") == "-1" || (t?.descNatureza?:"-1") == "-1")) { // de x para federal
        t = tradutorNaturezas.traduzirNatureza(numeroNatureza, descNatureza,objTraducoes,arquivoLOG,"")
      }
      if(!t || ((t?.numeroNatureza?:"-1") == "-1" || (t?.descNatureza?:"-1") == "-1")) {
        // Grava o erro no log (numeroNatureza = -1 -> Não encontrado)
        g = [numeroNatureza: numeroNatureza, descNatureza: descNatureza];
        mapaErroTradNatureza[g] = [];    
        continue; // se tiver um erro de de x para ele não gerar o valor dentro do siope... visto que ele da um continuar...
      }
      
      // configuração de geração do arquivo
      // classificar registro dentro das configurações do SIOPE
      isMarcador = ((marcadoresDespesa != "") ? true : false) // verificar se existe marcador 
      /*imprimir "isMarcador : $isMarcador"*/
      isMultiplyMarcadores = false
      listMarcadores = []
      listSegundaCamadaMarcadores = []
      isCamada1 = false
      isCamada2 = false 
      chavePrimeiraCamada = ""
      chaveSegundaCamada = ""
      if(isMarcador){ // se existir marcadores, vamos verificar se existe mais de um marcador
        isMultiplyMarcadores = ((marcadoresDespesa.dividir(~/,/).size() > 1) ? true : false) // verifica se existe mais de um marcador
        /*imprimir "isMultiplyMarcadores : $isMultiplyMarcadores"*/
        if(isMultiplyMarcadores){// se existir mais de um marcador eu jogo dentro do array de marcadores
          // cria um array de marcadores para a segunda camada, depois tentarei achar o marcador da primeira camada e excluir ele da lista da segunda camada, para ficar apenas os marcadores que não usei ainda
          listSegundaCamadaMarcadores = marcadoresDespesa.dividir(~/,/) // cria a lista de marcadores quando existe mais de um marcador
        }
        listMarcadores = marcadoresDespesa.dividir(~/,/) // cria a lista de marcadores para verificar se existe marcador na primeira camada.
      }else{ // caso não contenha marcador, classifica como não contendo marcadores
        marcadoresDespesa = naoContemMarcador
        listMarcadores = marcadoresDespesa.dividir(~/,/)
      }
      
      // classificando o registro na primeira camada do siope 
      for(marc in listMarcadores){ // verifica se algum dos marcadores é valido para a primeira camada do siope
        if(marcadores[marc]){
          chavePrimeiraCamada = marc
          //imprimir marc
          isCamada1 = true 
          break; //  o primeiro que cair entra... e será a verdade do marcador
        }
      }
      if(!isCamada1){ // se ainda não tivermos a primeira camada do siope fixada o registro caira nos registros sem marcadores
        isCamada1 = true 
        chavePrimeiraCamada = naoContemMarcador
      }
      
      // classificando a segunda camada do siope, prioriza sempre o marcador, e depois a subfunção
      if(listMarcadores.size() > 0){ // se a lista de marcadores for maior que um, ai entra aqui porque o segundo marcador pode existir dentro da chave
        for(i in listMarcadores){
          if(marcadores[chavePrimeiraCamada][i]){ // verifica se algum dos outros marcadores que existe no empenho, recurso ou despesa compoem a chave da segunda camada.
            chaveSegundaCamada = i
            isCamada2 = true
            break;
          }
        }
      }
      /*}else{*/
      if(!isCamada2){
        if(marcadores[chavePrimeiraCamada][numeroSubfuncao]){ // se cair aqui é porque a subfunção atendeu a chave
          chaveSegundaCamada = numeroSubfuncao;
          isCamada2 = true
        }    
      }
      if(!isCamada2){ // caso a segunda camada ainda não tenha sido classificada tentamos achar com a chave 'NAO_CONTEM_MARCADOR'.
        //imprimir 'ainda não estou classificado!!'
        if(marcadores[chavePrimeiraCamada][naoContemMarcador]){
          isCamada2 = true
          chaveSegundaCamada = naoContemMarcador
          //imprimir "$naoContemMarcador"
        }else{ // esse cara vai entrar na lista de registros não classificador, temos que armazenar ele para gerar um log depois
          listNotClassif << [tipoLog : "ERRO" , chavesCamadas : "SEM CHAVES" , marcadoresRegistro : marcadoresDespesa, dadosRegistro : String.valueOf(dadosEmpenho),dadosClassificacao : "Não Classificado"]
          continue ; // o continue vai fazer eu não ter que me preocupar com as condições ou classificação ao sair desse if visto que já vamos passar para o próximo registro
        }
      }
      
      //verificação bosca os dados do mapa de configurações de marcadores para geração dos arquivos
      getRegGeracao = marcadores[chavePrimeiraCamada][chaveSegundaCamada]
      /*imprimir "getRegGeracao : $getRegGeracao"*/
      isMultyList = ((getRegGeracao.size() > 1) ? true : false ) // variavel que mostra se possui quebra de proporção ou não para o registro
      /*imprimir "isMultyList : $isMultyList"*/
      
      if(isMultyList){
        isGerouRegistro = false
        /*imprimir "-----------------"
imprimir dadosEmpenho.numero*/
        for(reg in getRegGeracao){
          // falta fazer o controle do marcador e não considerar marcador que está na lista, como por exemplo o 365..
          // olhar o codigo oficial do SIOPE para analisar se estou compreedendo todos os cenários....
          /*imprimir "reg > $reg"*/
          considera = getConsideraMarcador([regMarcador : marcadoresDespesa , configMarcador : [considera : reg.marcadores?:reg.marcador , naoConsidera :reg.naoConsideraMarcadores ]])
          if(considera){
            isGerouRegistro = true
            grupo = [instituicao: "1",planilha: reg.planilha,numeroNatureza: t.numeroNatureza];
            if(getFundebDuplicaLinha([marcador : marcadoresDespesa , natureza : t.numeroNatureza])){ // verifica se o registro é ou não referente ao FUNDEB
              newMapFUNDEB = inputDadosFundeb([
                marcador : marcadoresDespesa,
                natureza : t,
                grupo : grupo,
                movimento : valores,
                percentual : reg.percentual,
                mapFUNDEB : newMapFUNDEB
              ])
            }else{
              mapaDespesas = inputDadoSiope([
                natureza : t,
                grupo : grupo,
                movimento : valores,
                percentual : reg.percentual,
                mapaDespesas : mapaDespesas
              ])
            }
            // geração de log's
            if(LOG_REGISTROS){ 
              arqReg.escrever("PrimeiraCamada : ".concat(chavePrimeiraCamada)) ;
              arqReg.escrever("SegundaCamada : ".concat(chaveSegundaCamada)) ; 
              arqReg.escrever("Marcadores : ".concat("{$marcadoresDespesa}")) ; 
              arqReg.escrever("Natureza : ".concat(String.valueOf(t))) ; 
              arqReg.escrever(String.valueOf(((valores.valorDotacao != 0) ? ((valores.valorDotacao * reg.percentual)/100) : 0.00))) ;                
              arqReg.escrever(String.valueOf(((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * reg.percentual)/100) : 0.00))) ;                
              arqReg.escrever(String.valueOf(((valores.valorLiquidado != 0) ? ((valores.valorLiquidado * reg.percentual)/100) : 0.00))) ;  
              arqReg.escrever(String.valueOf(((valores.valorPago != 0) ? ((valores.valorPago * reg.percentual)/100) : 0.00))) ;  
              arqReg.escrever("DadosEmpenho : ".concat(String.valueOf(dadosEmpenho))) ; 
              arqReg.escrever("DadosDespesa : ".concat(String.valueOf("{numero : $mD.despesa.numero , natureza : $mD.despesa.natureza.numero }"))) ; 
              arqReg.escrever("idPlanilha : ".concat(String.valueOf(reg.planilha))) ; 
              arqReg.novaLinha() ; 
            }
            if(LOG_TOTALIZADORES){
              if(newMapTotalDesp[chavePrimeiraCamada]){ // agrupamento de totalizadores pega segunda camada
                newMapTotalDesp[chavePrimeiraCamada] << [valorEmpenhado : newMapTotalDesp[chavePrimeiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * reg.percentual)/100) : 0.00)] 
              }else{
                newMapTotalDesp[chavePrimeiraCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * reg.percentual)/100) : 0.00)] 
              }
              if(newMapTotalDespSegundaCamada[chaveSegundaCamada]){ // agrupamento de totalizadores pela primeira camada 
                newMapTotalDespSegundaCamada[chaveSegundaCamada] << [valorEmpenhado : newMapTotalDespSegundaCamada[chaveSegundaCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * reg.percentual)/100) : 0.00)] 
              }else{
                newMapTotalDespSegundaCamada[chaveSegundaCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * reg.percentual)/100) : 0.00)] 
              }
            } // fim dos log's
          }
        }
        // depois de interar sobre todas as configurações, caso nenhum registro tenha sido gerado, gerar um registro no log para aquele empenho
        if(!isGerouRegistro && valores.valorEmpenhado != 0.00){
          listNotClassif << [tipoLog : "ERRO" , chavesCamadas : "$chavePrimeiraCamada - $chaveSegundaCamada" , marcadoresRegistro : listSegundaCamadaMarcadores.join(","),  dadosRegistro : String.valueOf(dadosEmpenho),dadosClassificacao : String.valueOf(reg)]
        }
      }else{
        /*imprimir getRegGeracao[0]*/
        if(!getRegGeracao[0].marcadores && !getRegGeracao[0].naoConsideraMarcadores){ // caso os dois campos do mapa de configuração forem nulos posso gerar o registro no arquivo sem mais verificações
          grupo = [instituicao: "1",planilha: getRegGeracao[0].planilha,numeroNatureza: t.numeroNatureza];
          if(getFundebDuplicaLinha([marcador : marcadoresDespesa , natureza : t.numeroNatureza])){ // verifica se o registro é ou não referente ao FUNDEB
            newMapFUNDEB = inputDadosFundeb([
              marcador : marcadoresDespesa,
              natureza : t,
              grupo : grupo,
              movimento : valores,
              percentual : getRegGeracao[0].percentual,
              mapFUNDEB : newMapFUNDEB
            ])
          }else{
            mapaDespesas = inputDadoSiope([
              natureza : t,
              grupo : grupo,
              movimento : valores,
              percentual : getRegGeracao[0].percentual,
              mapaDespesas : mapaDespesas
            ])
          }
          // geração de log's
          if(LOG_REGISTROS){ 
            arqReg.escrever("PrimeiraCamada : ".concat(chavePrimeiraCamada)) ;
            arqReg.escrever("SegundaCamada : ".concat(chaveSegundaCamada)) ; 
            arqReg.escrever("Marcadores : ".concat("{$marcadoresDespesa}")) ; 
            arqReg.escrever("Natureza : ".concat(String.valueOf(t))) ; 
            arqReg.escrever(String.valueOf(((valores.valorDotacao != 0) ? ((valores.valorDotacao * getRegGeracao[0].percentual)/100) : 0.00))) ;                
            arqReg.escrever(String.valueOf(((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00))) ;                
            arqReg.escrever(String.valueOf(((valores.valorLiquidado != 0) ? ((valores.valorLiquidado * getRegGeracao[0].percentual)/100) : 0.00))) ;  
            arqReg.escrever(String.valueOf(((valores.valorPago != 0) ? ((valores.valorPago * getRegGeracao[0].percentual)/100) : 0.00))) ;  
            arqReg.escrever("DadosEmpenho : ".concat(String.valueOf(dadosEmpenho))) ; 
            arqReg.escrever("DadosDespesa : ".concat(String.valueOf("{numero : $mD.despesa.numero , natureza : $mD.despesa.natureza.numero }"))) ; 
            arqReg.escrever("idPlanilha : ".concat(String.valueOf(getRegGeracao[0].planilha))) ; 
            arqReg.novaLinha() ; 
          }
          if(LOG_TOTALIZADORES){
            if(newMapTotalDesp[chavePrimeiraCamada]){
              newMapTotalDesp[chavePrimeiraCamada] << [valorEmpenhado : newMapTotalDesp[chavePrimeiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
            }else{
              newMapTotalDesp[chavePrimeiraCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
            }
            if(newMapTotalDespSegundaCamada[chaveSegundaCamada]){ // agrupamento de totalizadores pela primeira camada 
              newMapTotalDespSegundaCamada[chaveSegundaCamada] << [valorEmpenhado : newMapTotalDespSegundaCamada[chaveSegundaCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
            }else{
              newMapTotalDespSegundaCamada[chaveSegundaCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
            }
          } // fim dos log's
        }else{  // caso os campos 'marcadores' ou 'naoConsideraMarcadores' for diferente de nulo temos que fazer verificações antes de gerar
          considera = getConsideraMarcador([regMarcador : marcadoresDespesa , configMarcador : [considera :  getRegGeracao[0].marcadores?:getRegGeracao[0].marcador , naoConsidera : getRegGeracao[0].naoConsideraMarcadores ]])
          /*imprimir  "considera >> $considera"
imprimir "naoConsidera >> $naoConsidera"*/
          if(considera){
            grupo = [instituicao: "1",planilha: getRegGeracao[0].planilha,numeroNatureza: t.numeroNatureza];
            if(getFundebDuplicaLinha([marcador : marcadoresDespesa , natureza : t.numeroNatureza])){ // verifica se o registro é ou não referente ao FUNDEB
              newMapFUNDEB = inputDadosFundeb([
                marcador : marcadoresDespesa,
                natureza : t,
                grupo : grupo,
                movimento : valores,
                percentual : getRegGeracao[0].percentual,
                mapFUNDEB : newMapFUNDEB
              ])
            }else{
              mapaDespesas = inputDadoSiope([
                natureza : t,
                grupo : grupo,
                movimento : valores,
                percentual : getRegGeracao[0].percentual,
                mapaDespesas : mapaDespesas
              ])
            }
            if(LOG_REGISTROS){ 
              arqReg.escrever("PrimeiraCamada : ".concat(chavePrimeiraCamada)) ;
              arqReg.escrever("SegundaCamada : ".concat(chaveSegundaCamada)) ; 
              arqReg.escrever("Marcadores : ".concat("{$marcadoresDespesa}")) ; 
              arqReg.escrever("Natureza : ".concat(String.valueOf(t))) ; 
              arqReg.escrever(String.valueOf(((valores.valorDotacao != 0) ? ((valores.valorDotacao * getRegGeracao[0].percentual)/100) : 0.00))) ;                
              arqReg.escrever(String.valueOf(((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00))) ;                
              arqReg.escrever(String.valueOf(((valores.valorLiquidado != 0) ? ((valores.valorLiquidado * getRegGeracao[0].percentual)/100) : 0.00))) ;  
              arqReg.escrever(String.valueOf(((valores.valorPago != 0) ? ((valores.valorPago * getRegGeracao[0].percentual)/100) : 0.00))) ;  
              arqReg.escrever("DadosEmpenho : ".concat(String.valueOf(dadosEmpenho))) ; 
              arqReg.escrever("DadosDespesa : ".concat(String.valueOf("{numero : $mD.despesa.numero , natureza : $mD.despesa.natureza.numero }"))) ; 
              arqReg.escrever("idPlanilha : ".concat(String.valueOf(getRegGeracao[0].planilha))) ; 
              arqReg.novaLinha() ; 
            }
            if(LOG_TOTALIZADORES){
              if(newMapTotalDesp[chavePrimeiraCamada]){
                newMapTotalDesp[chavePrimeiraCamada] << [valorEmpenhado : newMapTotalDesp[chavePrimeiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
              }else{
                newMapTotalDesp[chavePrimeiraCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
              }
              if(newMapTotalDespSegundaCamada[chaveSegundaCamada]){ // agrupamento de totalizadores pela primeira camada 
                newMapTotalDespSegundaCamada[chaveSegundaCamada] << [valorEmpenhado : newMapTotalDespSegundaCamada[chaveSegundaCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
              }else{
                newMapTotalDespSegundaCamada[chaveSegundaCamada] = [valorEmpenhado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * getRegGeracao[0].percentual)/100) : 0.00)] 
              }
            } // fim dos log's
          }else{
            // registro não será gerado por alguma configuração adicional não atendida, gerar log...
            if(valores.valorEmpenhado != 0.00){
              listNotClassif << [tipoLog : "ALERTA" ,chavesCamadas : "$chavePrimeiraCamada - $chaveSegundaCamada" ,marcadoresRegistro : listSegundaCamadaMarcadores.join(","), dadosRegistro : String.valueOf(dadosEmpenho),dadosClassificacao : String.valueOf(getRegGeracao[0])]
            }
          }
        }
      }
    }
  }
  
  // Percorre os dados gerados e adiciona-os ao CSV
  mapaDespesas.each{ k, v ->  
    if (v.dotacaoAtualizada != 0 || v.despesasEmpenhadas != 0 || v.despesasLiquidadas != 0 || v.despesasPagas != 0 || v.despOrcadaAnoSeguinte != 0){
      escreverCSV(
        k.instituicao,
        k.planilha,
        k.numeroNatureza,
        v.descNatureza,
        [
          Numeros.arredonda(v.dotacaoAtualizada,2),
          Numeros.arredonda(v.despesasEmpenhadas,2),
          Numeros.arredonda(v.despesasLiquidadas,2),
          Numeros.arredonda(v.despesasPagas,2),
          Numeros.arredonda(v.despOrcadaAnoSeguinte,2)
        ]);
    }          
  }
  
  // gerar linhas do fundeb 60 % e 40 %
  newMapFUNDEB.each{ k,v -> 
    escreverCSV(
      k.grupo.instituicao,
      k.grupo.planilha,
      k.grupo.numeroNatureza,
      v.descNatureza,
      [
        Numeros.arredonda(v.dotacaoAtualizada,2),
        Numeros.arredonda(v.despesasEmpenhadas,2),
        Numeros.arredonda(v.despesasLiquidadas,2),
        Numeros.arredonda(v.despesasPagas,2),
        Numeros.arredonda(v.despOrcadaAnoSeguinte,2)
      ]);
  }
  
  // Adiciona os erros de tradução de natureza ao log de forma simplificada
  mapaErroTradNatureza.each { k, v ->  
    escreverLog([
      "ERRO",
      "Traduzir Natureza",
      "Não foi encontrada uma tradução DE-PARA para a natureza $k.numeroNatureza - $k.descNatureza"
    ]);
  }
  
  // gerando log de classficação dos registros..
  if(listNotClassif.size() > 0){ // verificar se existe algo para gerar de log..
    arqLogClassificao = Arquivo.novo("LOG_SIOPE_CLASSIFICACAO_REGISTRO.csv",'csv')
    arqLogClassificao.escrever("tipoLog,chavesCamadas,marcadoresRegistro,dadosRegistro,dadosClassificacao")
    arqLogClassificao.novaLinha()
    for(log in listNotClassif){
      arqLogClassificao.escrever(log.tipoLog)
      arqLogClassificao.escrever(log.chavesCamadas)
      arqLogClassificao.escrever(log.marcadoresRegistro)
      arqLogClassificao.escrever(log.dadosRegistro)
      arqLogClassificao.escrever(log.dadosClassificacao)
      arqLogClassificao.novaLinha()
    }
    Resultado.arquivo(arqLogClassificao)
  }
  // gerar log de totalizadores
  if(LOG_TOTALIZADORES){
    imprimir "****************************************************************"
    imprimir "          TOTALIZADORES POR MARCADOR            "
    imprimir "****************************************************************"
    totalEmpenhado = 0.00
    newMapTotalDesp.each{k,v -> 
      totalEmpenhado += v.valorEmpenhado
      imprimir "$k -> ${escreveNumero(v.valorEmpenhado)}"
    }
    imprimir "****************************************************************"
    imprimir "Total geral : ${escreveNumero(totalEmpenhado)}"
    imprimir "****************************************************************"
    imprimir "          TOTALIZADORES POR SUBFUNCAO            "
    imprimir "****************************************************************"
    totalEmpenhado = 0.00
    newMapTotalDespSegundaCamada.each{k,v -> 
      totalEmpenhado += v.valorEmpenhado
      imprimir "$k -> ${escreveNumero(v.valorEmpenhado)}"
    }
    imprimir "****************************************************************"
    imprimir "Total geral : ${escreveNumero(totalEmpenhado)}"
    imprimir "****************************************************************"
  }
} // fim da closure que gera os dados para o SIOPE;  


// antes de chamar a geração verificamos se existe relacionamento estadual
relacionamentoNaturezas = getDexPara() // verifica se existe o componente

/*****************
* GERAR RECEITAS *
*****************/
if(GERAR_RECEITA){
  buscaBalanceteReceita(); 
}

/*****************
* GERAR DESPESAS *
*****************/
if(GERAR_DESPESA){
  buscaBalanceteDespesa(); 
}

// gerando log's para despesa 
if(LOG_REGISTROS){
  Resultado.arquivo(arqReg)
}



// ______             _               _     ______ ______ 
// |  _  \           | |             | |    | ___ \|  ___|
// | | | |  __ _   __| |  ___   ___  | |    | |_/ /| |_   
// | | | | / _` | / _` | / _ \ / __| | |    |    / |  _|  
// | |/ / | (_| || (_| || (_) |\__ \ | |____| |\ \ | |    
// |___/   \__,_| \__,_| \___/ |___/ \_____/\_| \_|\_|    
//

LRF = false
// de modo dinamico testa se existe o marcador correspondente ao anexo 8 da LRF para aquele estado
tentar{
  dadosComplementares = importar "componente_rreo_anexo8"
  LRF = true
}
if(LRF){
  dadosComplementares = Scripts.componente_rreo_anexo8.importar()
  informacoes = dadosComplementares.dadosAnexo8MDE(parametroExercicio, "S", "0", "B", parametroPeriodo, "N","0");
  //imprimir "AQUI " + informacoes;
  
  linha30 = 0.0;
  linha33 = 0.0;
  linha34 = 0.0;
  linha35 = 0.0;
  linha451 = 0.0;
  linha452 = 0.0;
  linha21 = 0.0;
  linha21 = ("" + linha21).substituir(".", ",");
  linha511SalarioEducacao = 0.0;
  linha511SalarioEducacao = ("" + linha511SalarioEducacao).substituir(".", ",");
  linha511FUNDEB = 0.0;
  linha511FUNDEB = ("" + linha511FUNDEB).substituir(".", ",");
  linha422SIOPE = 0.0;
  linha421SIOPE = 0.0;
  
  percorrer(informacoes[""].listaDeducoesParaFinsConstitucionais){a ->
    linha30 = ("" + a.linha30).substituir(".", ",");
    linha33 = ("" + a.linha30).substituir(".", ",");
    linha34 = ("" + a.linha34).substituir(".", ",");
    linha35 = a.linha35;
    linha421SIOPE = linha35 + linha451;
    linha421SIOPE = ("" + linha421SIOPE).substituir(".", ",");
    linha422SIOPE = linha35 + linha452;
    linha422SIOPE = ("" + linha422SIOPE).substituir(".", ",");
  }
  
  percorrer(informacoes[""].listaDeducoesIndicadores){b ->
    restoFundeb60 = ("" + b.restoFundeb60).substituir(".", ",");
    restoFundeb40 = ("" + b.restoFundeb40).substituir(".", ",");
    superavitFundeb60 = ("" + b.superavitFundeb60).substituir(".", ",");
    superavitFundeb40 = ("" + b.superavitFundeb40).substituir(".", ",");
  }
  
  percorrer(informacoes[""].listaOutrasInformacoesParaControle){c ->
    valorDespesasOperacoesCreditoAtualizada = ("" + c.valorDespesasOperacoesCreditoAtualizada).substituir(".", ",");
    valorDespesasOperacoesCreditoEmpenhada = ("" + c.valorDespesasOperacoesCreditoEmpenhada).substituir(".", ",");
    valorDespesasOperacoesCreditoLiquidada = ("" + c.valorDespesasOperacoesCreditoLiquidada).substituir(".", ",");
    valorDespesasOutrosImpostosAtualizada = ("" + c.valorDespesasOutrosImpostosAtualizada).substituir(".", ",");
    valorDespesasOutrosImpostosEmpenhada = ("" + c.valorDespesasOutrosImpostosEmpenhada).substituir(".", ",");
    valorDespesasOutrosImpostosLiquidada = ("" + c.valorDespesasOutrosImpostosLiquidada).substituir(".", ",");
  }
  
  percorrer(informacoes[""].listaDisponibilidadeFinanceira){d ->
    calculoDisponibilidadeSalarioEducacao = ("" + d.calculoDisponibilidadeSalarioEducacao).substituir(".", ",");
    valorConciliacaoBancariaFUNDEB = ("" + d.valorConciliacaoBancariaFUNDEB).substituir(".", ",");
    valorConciliacaoBancariaSalarioEducacao = ("" + d.valorConciliacaoBancariaSalarioEducacao).substituir(".", ",");
    saldoInicialFundeb = ("" + d.saldoInicialFundeb).substituir(".", ",");
    saldoInicialSalarioEducacao = ("" + d.saldoInicialSalarioEducacao).substituir(".", ",");
    valorIngressosAteBimestreFundeb = ("" + d.valorIngressosAteBimestreFundeb).substituir(".", ",");
    valorOrcamentoDoExercicioFUNDEB = ("" + d.valorOrcamentoDoExercicioFUNDEB).substituir(".", ",");
    valorRestoFUNDEB = ("" + d.valorRestoFUNDEB).substituir(".", ",");
    valorRestoSalarioEducacao = ("" + d.valorRestoSalarioEducacao).substituir(".", ",");
    valorIngressosAteBimestreSalarioEducacao = ("" + d.valorIngressosAteBimestreSalarioEducacao).substituir(".", ",");
    valorReceitaAplicacaoAteBimestreSalarioEducacao = ("" + d.valorReceitaAplicacaoAteBimestreSalarioEducacao).substituir(".", ",");
    valorOrcamentoDoExercicioSalarioEducacao = ("" + d.valorOrcamentoDoExercicioSalarioEducacao).substituir(".", ",");
    valorPagamentoRestos = ("" + d.valorPagamentoRestos).substituir(".", ",");
    valorCanceladoRestos = ("" + d.valorCanceladoRestos).substituir(".", ",");
  }
  
  dadosComplementares = [
    "1;Despesas Custeadas com a Complementação do FUNDEB no Exercício  (item 30 do RREO);$linha30",
    "2;Restos a Pag. Insc. no Exerc. Sem Disp. Financ. de Rec. de Imp. Vinc. ao Ensino (item 34 do RREO);$linha34",
    //"3;Restos a Pag. Insc. no Exerc. Sem Disp. Financeira de Recursos do FUNDEB",
    "3.1;FUNDEB 60% (itens 16.1 e 34 do RREO);$restoFundeb60",
    "3.2;FUNDEB 40% (itens 16.2 e 34 do RREO);$restoFundeb40",
    //"4;Restos a Pagar de Despesas com Manutenção e Desenvolvimento do Ensino",
    //"4.1;Saldo do Exercício anterior",
    //"4.1.1;FUNDEB",
    //"4.1.2;Recursos Próprios",
    //"4.2;Cancelado no exercício",
    "4.2.1;FUNDEB (itens 35 e 45.2 do RREO);$linha422SIOPE",//Mais a Linha 45.2 do AN8 - coluna "Saldo até o bimestre" (está como ZERO no relatório)
    "4.2.2;Recursos Próprios (itens 35 e 45.1 do RREO);$linha422SIOPE",
    //"4.3;Saldo atual",
    //"4.3.1;FUNDEB (item 45.2 do RREO);$linha452",
    //"4.3.2;Recursos Próprios (item 45.1 do RREO)",
    //"5;Recursos Recebidos do FUNDEB, no exercício anterior, que não foram utilizados (item 20 do RREO)",
    //"5.1;Limite de Despesa com superávit (até o limite de 5%)",
    //"5.2;Superávit acima do limite de 5%",
    "6;Despesas Custeadas com o Saldo do item 20 até o 1º Trimestre do exercício (item 21/32 do RREO);$linha21",
    //"7;Despesas Custeadas com Operações de Créditos",
    "7.1;Dotação Atualizada (item 41 do RREO);$valorDespesasOperacoesCreditoAtualizada",
    "7.2;Despesas Empenhadas (item 41 do RREO);$valorDespesasOperacoesCreditoEmpenhada",
    "7.3;Despesas Liquidadas (item 41 do RREO);$valorDespesasOperacoesCreditoLiquidada",
    //"8;Despesas Custeadas com o Superávit Financeiro, do Exercício Anterior, do Fundeb",
    "8.1;Despesas Custeadas com o Superávit Financeiro, do Exercício Anterior, do Fundeb - 60% (item 17.1/32 do RREO);$superavitFundeb60",
    "8.2;Despesas Custeadas com o Superávit Financeiro, do Exercício Anterior, do Fundeb - 40% (itens 17.2/32 do RREO);$superavitFundeb40",
    "9;Despesas Custeadas com o Superávit Financeiro, do Exercício Anterior, de Outros Recursos de Impostos (item 33 do RREO);$linha33",
    //"10;Despesas Custeadas com a Aplicação Financeira de Outros Recursos de Impostos Vinculados ao Ensino",
    "10.1;Dotação Atualizada (item 39 do RREO);$valorDespesasOutrosImpostosAtualizada",
    "10.2;Despesas Empenhadas (item 39 do RREO);$valorDespesasOutrosImpostosEmpenhada",
    "10.3;Despesas Liquidadas (item 39 do RREO);$valorDespesasOutrosImpostosLiquidada",
    "11;Saldo Financeiro do FUNDEB em 31 de Dezembro do exercício anterior (item 46 do RREO);$saldoInicialFundeb",
    //"12;Ingresso de Recursos do FUNDEB até o Bimestre (item 47 do RREO);$valorIngressosAteBimestreFundeb",
    //"13;Pagamentos do FUNDEB Efetuados até o Bimestre (item 48.1 do RREO;$valorOrcamentoDoExercicioFUNDEB)",
    "14;Pagamentos do FUNDEB Efetuados até o Bimestre - Restos a Pagar (item 48.2 do RREO);$valorRestoFUNDEB",
    "15;Pagamento de Restos a Pagar, no exercício, de Manutenção e Desenvolvimento do Ensino;$valorPagamentoRestos",
    //"16;Salário-Educação",
    //"16.1;Saldo Financeiro em 31 de Dezembro do Exercício Anterior (item 46 do RREO);$saldoInicialSalarioEducacao",
    //"16.2;Ingresso de Recursos - Até o Bimestre (Item 47 do RREO);$valorIngressosAteBimestreSalarioEducacao",
    "16.3;Rendimento da aplicação Financeira de Recursos do Salário-Educação - Até o Bimestre (Item 49 do RREO);$valorReceitaAplicacaoAteBimestreSalarioEducacao",
    //"16.4;Pagamentos de Despesas - Até o Bimestre (Item 48.1 do RREO);$valorOrcamentoDoExercicioSalarioEducacao",
    //"16.5;Restos a Pagar com Recursos do Salário Educação",
    //"16.5.1;Saldo de RP do Exercício Anterior",
    "16.5.2;Cancelamentos de RP - Exercício Atual;$valorCanceladoRestos",
    "16.5.3;Pagamentos de RP - Até o Bimestre (Item 48.2 do RREO);$valorRestoSalarioEducacao",
    //"16.5.4;Inscrição de RP - Exercício Atual",
    //"16.6;Saldo Financeiro do Salário Educação - Exercício Atual;$calculoDisponibilidadeSalarioEducacao",
    //"17;Ajustes - Controle da Disponibilidade Financeira (FUNDEB e Salário-Educação)",
    //"17.1;FUNDEB (item 51 do RREO)",
    "17.1.1;Retenções (Item 51.1 do RREO);$linha511FUNDEB",
    "17.1.2;Conciliação Bancária (Item 51.2 do RREO);$valorConciliacaoBancariaFUNDEB",
    //"17.2;Salário-Educação (item 51 do RREO)",
    "17.2.1;Retenções (Item 51.1 do RREO);$linha511SalarioEducacao",
    "17.2.2;Conciliação Bancária (Item 51.2 do RREO);$valorConciliacaoBancariaSalarioEducacao"
    //"18;FUNDEF – Precatórios",
    //"18.1;Banco",
    //"18.2;Agencia",
    //"18.3;Conta Corrente",
    //"18.4;Nr. da Ação judicial"
  ];
  
  percorrer(dadosComplementares){
    escreverCSVDadosComplementares(
      item
    );
  }
}

/*
15  Pagamento de Restos a Pagar, no exercício, de Manutenção e Desenvolvimento do Ensino  
Resultado do cálculo abaixo (fonte movimentacaoContabilEmpenho): 
(+) valorPagoRestosPagarProcessados 
(-) valorPagoAnuladoRestosPagarProcessados
(+) valorPagoRestosPagarNaoProcessados
(-) valorPagoAnuladoRestosPagarNaoProcessados

16.5.2  Cancelamentos de RP - Exercício Atual 
Resultado do cálculo abaixo (fonte movimentacaoContabilEmpenho): 
(+) valorCanceladoRestosPagarNaoProcessados 
(+) valorCanceladoRestosPagarNaoProcessadosEmLiquidacao 
(+) valorCanceladoRestosPagarProcessados
*/

/******************************************************************************************************
* FINALIZA O SCRIPT
******************************************************************************************************/
Resultado.arquivo(arquivoCSV);

if(GERAR_LOG){
  Resultado.arquivo(arquivoLOG);
}
