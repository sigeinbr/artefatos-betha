//siope
/*
* variaveis para depuração dos blocos do SIOPE - quando oficial todos devem ser 'true'
*/
def GERAR_RECEITA     = true
def GERAR_DESPESA     = true
def GERA_LRF          = true
def GERA_REMUNERACAO  = true
def LOG_TOTALIZADORES = true
def LOG_REGISTROS     = true
def GERAR_LOG         = true
def MSG_DEBUG_LOG     = true
def LOG_FUNCIONARIOS  = true
def DESPESAS_SISTEMA = [:]


listaEntidade = [];
fonteEntidades = Dados.contabilidade.v1.entidades
camposEntidades = "id,uf"
percorrer(fonteEntidades.busca(campos: camposEntidades, criterio: "id > 0")){ e ->
  listaEntidade << e.id
  if(e.id == contextoExecucao.idEntidade) {uf = e.uf}
}

/*
* importação de componentes
*/

def relacionamentoNaturezasFederal = null
tentar{
  relacionamentoNaturezasFederal = importar "siope.relacionamento.natureza_2024"
}
def relacionamentoNaturezasEstadual = null
tentar{
  relacionamentoNaturezasEstadual = importar "siope.relacionado.natureza.estadual_2024"
}
def AN8 = null
tentar{
  AN8 = importar "componente_rreo_anexo8_2024"
}
def NRValidacoes = null
def NDValidacoes = null
tentar{ 
  validacao = importar "siope.validacoes_2024"
  NRValidacoes = validacao.naturezaReceita
  NDValidacoes = validacao.naturezaDespesa
}tratar{
  suspender("O componente 'validacoes-siope-2024' está faltando para esta entidade.\n Entre em contato com a Betha Sistemas!!")
}
tentar{ // o componente vai retornar um map com todas as configurações do SIOPE, rateios por configuração, e nos trará também os códigos das linhas dentro do aplicativo.
  siope = importar "siope.configuracao.aplicativo_2024"
}tratar{
  suspender("O componente 'estrutura-aplicativo-siope-2024' está faltando para esta entidade.\n Entre em contato com a Betha Sistemas!")
}

utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";

/*
* parâmetros de execução do script
*/

def parametroExercicio = parametros.p_exercicio.valor;
def parametroPeriodo = Integer.valueOf(String.valueOf(parametros.p_bimestre.selecionado.valor))
def matriculasEducacaoInfantilCreche = parametros.matriculasEducacaoInfantilCreche.valor;
def matriculasEducacaoInfantilPreEscola = parametros.matriculasEducacaoInfantilPreEscola.valor;
def matriculasEnsinoFundamental = parametros.matriculasEnsinoFundamental.valor;
def matriculasEnsinoMedio = parametros.matriculasEnsinoMedio.valor;
def matriculasEnsinoProfissional = parametros.matriculasEnsinoProfissional.valor;
def matriculasEnsinoSuperior = parametros.matriculasEnsinoSuperior.valor;
def matriculasEducacaoJovensAdultos = parametros.matriculasEducacaoJovensAdultos.valor;
def matriculasEducacaoEspecial = parametros.matriculasEducacaoEspecial.valor;
def listNotClassif = [] // lista de registros não classificados, ou com problema na classificação, isso resultará em um log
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

mapRecursos = utilitarioCadastral.getRecursos(parametroExercicio);
mapNaturezasReceita = utilitarioCadastral.getNaturezasReceita(parametroExercicio);
mapNaturezasDespesa = utilitarioCadastral.getNaturezasDespesa(parametroExercicio);
mapSubFuncao = utilitarioCadastral.getSubFuncao(parametroExercicio);
mapDespesas = utilitarioCadastral.getDespesas(parametroExercicio);

try{
  
  def marcadores = siope.marcador(
    creche: matriculasEducacaoInfantilCreche,
    preEscola: matriculasEducacaoInfantilPreEscola,
    fundamental: matriculasEnsinoFundamental,
    medio: matriculasEnsinoMedio,
    profissional: matriculasEnsinoProfissional,
    superior: matriculasEnsinoSuperior,
    jovensAdultos: matriculasEducacaoJovensAdultos,
    especial: matriculasEducacaoEspecial,
    uf: Dados.contabilidade.v1.entidades.busca(campos:"uf",criterio:"id = ${contextoExecucao.idEntidade}",primeiro:true)?.uf?:"NA"
  )
  
  /*
* criação de arquivos
*/
  def parametrosCSV = [encoding: 'iso-8859-1', delimitador: ";", entreAspas: "N"];
  def arquivoCSV    = Arquivo.novo("siope.csv", "csv", parametrosCSV);
  def arquivoLOG    = Arquivo.novo("log_siope.csv", "csv", parametrosCSV);
  def arquivoCSVInfoComplementar = Arquivo.novo("informacoesComplementares.csv", "csv", parametrosCSV);
  arquivoLOG.escrever("Tipo; Descrição; Informações;")
  arquivoLOG.novaLinha();
  
  /*
* criando variveis
*/
  
  def mesFim = (parametroPeriodo * 2);
  // VARIAVEIS AUXILIARES
  def mapaErroTradNatureza = [:];
  def mapaErroFuncionarios = [:];
  // gerar log de totalizadores
  newMapTotalDesp = [:]
  newMapTotalDespSegundaCamada = [:]
  
  /*
* criando funções (closure)
*/
  
  def escreverLog = { objValores -> // Declara o método de escrever valores no log de forma simplificada
    for(t in objValores){
      arquivoLOG.escrever(t);
    }
    arquivoLOG.novaLinha();
  }
  def escreverCSV = { a, b, c, d, e -> // FUNÇÃO QUE ESCREVE DENTRO DO ARQUIVO CSV
    if(b != "-1" && c != "-1"){
      arquivoCSV.escrever("V"); // Inicia a linha informando que é uma linha de valor
      arquivoCSV.escrever(a); // Código da Instituição
      arquivoCSV.escrever(b); // Código da Planilha
      arquivoCSV.escrever(c); // Código da Natureza
      arquivoCSV.escrever(d.replace('–','-').replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-' ));// Descrição
      for(valor in e) { // Objeto Valores
        valorFormatado = ("" + valor).substituir(".", ",");
        arquivoCSV.escrever(valorFormatado);
      }
      arquivoCSV.novaLinha(); // Finaliza a linha
    }
  }
  def escreverCSVDadosComplementares = { a ->
    arquivoCSV.escrever(a); // Item + Descrição
    arquivoCSV.novaLinha(); // Finaliza a linha
    arquivoCSVInfoComplementar.escrever(a);// Item + Descrição
    arquivoCSVInfoComplementar.novaLinha(); // Finaliza a linha
  }
  
  def escreverCSVdespesasCusteadasFundeb = { b ->
    arquivoCSV.escrever(b); // Item + Descrição
    arquivoCSV.novaLinha(); // Finaliza a linha
  }
  
  // FUNÇÃO QUE ESCREVE DENTRO DO ARQUIVO CSV
  def escreverCSVProfissionais = { a, b, c, d, e, f, g, h, i, j, l, m, n, o, p, q, r, s, t, u, v, qp1, qp2, qp3, qp4, qp5, qp70outros = "N", qp6, qp7, qp30outros ->
    // Inicia a linha informando que é uma linha de valor
    arquivoCSV.escrever("I");
    arquivoCSV.escrever(a);
    arquivoCSV.escrever(b);
    arquivoCSV.escrever(c);
    arquivoCSV.escrever(d);
    arquivoCSV.escrever(e);
    arquivoCSV.escrever(f);
    arquivoCSV.escrever(g);
    arquivoCSV.escrever(h);
    arquivoCSV.escrever(i);
    arquivoCSV.escrever(j);
    arquivoCSV.escrever(l);
    arquivoCSV.escrever(m);
    arquivoCSV.escrever(n);
    arquivoCSV.escrever(o);
    arquivoCSV.escrever(p);
    arquivoCSV.escrever(q);
    for(valor in r) { // Objeto Valores
      valorFormatado = ("" + valor).substituir(".", ",");
      arquivoCSV.escrever(valorFormatado);
    }
    for(valor in s) { // Objeto Valores
      valorFormatado = ("" + valor).substituir(".", ",");
      arquivoCSV.escrever(valorFormatado);
    }
    for(valor in t) { // Objeto Valores
      valorFormatado = ("" + valor).substituir(".", ",");
      arquivoCSV.escrever(valorFormatado);
    }
    for(valor in u) { // Objeto Valores
      valorFormatado = ("" + valor).substituir(".", ",");
      arquivoCSV.escrever(valorFormatado);
    }
    
    for(valor in v) { // Objeto Valores
      valorFormatado = ("" + valor).substituir(".", ",");
      arquivoCSV.escrever(valorFormatado);
    }
    
    arquivoCSV.escrever(qp1);
    arquivoCSV.escrever(qp2);
    arquivoCSV.escrever(qp3);
    arquivoCSV.escrever(qp4);
    arquivoCSV.escrever(qp5);
    arquivoCSV.escrever(qp70outros);
    arquivoCSV.escrever(qp6);
    arquivoCSV.escrever(qp7);
    arquivoCSV.escrever(qp30outros);
    
    arquivoCSV.novaLinha(); // Finaliza a linha
  }
  
  def escreverMes = { objValores ->
    for(t in objValores){
      if(t == 1){ descricao = "Janeiro"}
      if(t == 2){ descricao = "Fevereiro"}
      if(t == 3){ descricao = "Março" }
      if(t == 4){ descricao = "Abril"}
      if(t == 5){ descricao = "Maio"}
      if(t == 6){ descricao = "Junho"}
      if(t == 7){ descricao = "Julho"}
      if(t == 8){ descricao = "Agosto"}
      if(t == 9){ descricao = "Setembro"}
      if(t == 10){ descricao = "Outubro"}
      if(t == 11){ descricao = "Novembro"}
      if(t == 12){ descricao = "Dezembro"}
    }
    return descricao;
  }
  
  def getConsideraMarcador = { param -> // verifica as condições relacionadas ao uso dos marcadores na terceira camada de configurações..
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
        ret2 = (param.regMarcador.expressao(~/$i/).encontrouPadrao()) ? false : true
        if(!ret2){break}
      }
    }
    return ((ret1 && ret2) ? true : false)
  }
  def escreveNumero = { desc ->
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
    descricao = descricao.replace('-.','-').replace(BaseCodec.padrao64().decodifica('4oCT', 'UTF-8').texto(), '-')
    return descricao
  }
  
  if(LOG_REGISTROS){ // gerar log de registros
    arqReg = Arquivo.novo("LOG_REGISTRO.csv",'csv')
    arqReg.escrever("chavePrimeiraCamada,chaveSegundaCamada,marcadores,natureza,valorDotacao,valorEmpenhado,valorLiquidado,valorPago,dadosEmpemho")
    arqReg.novaLinha()
  }
  
  def getMarcador = { uf, recurso ->
    marcador = "";
    fonteDestinacao = "";
    codExecucao = "";
    switch(uf){
      case ["SC","RS","RJ","BA","AL","MS","MT"]:
      fonteDestinacao = recurso.subTexto(0,4);
      codExecucao = recurso.subTexto(4,4);
      break;
      case "AC":
      fonteDestinacao = recurso.subTexto(0,4);
      codExecucao = recurso.subTexto(6,4);
      break;
      case "MG":
      fonteDestinacao = recurso.subTexto(0,4);
      codExecucao = recurso.subTexto(7,4);
      break;
      case "ES":
      fonteDestinacao = recurso.subTexto(0,4);
      codExecucao = recurso.subTexto(8,4);
      break;
      case "PR":
      fonteDestinacao = recurso.subTexto(18,4);
      codExecucao = recurso.subTexto(22,4);
      break;
    }
    switch(fonteDestinacao) {
      case {it -> it.expressao(~/^[12](500|502|718).*/).encontrouPadrao()}: marcador = (codExecucao == "1001" ? "MDE: Impostos e transferências destinados MDE" : ""); break;
      case {it -> it.expressao(~/^[12]540.*/).encontrouPadrao()}: marcador = (codExecucao == "1070" ? "MDE: FUNDEB 70%" : "MDE: FUNDEB 30%"); break;
      case {it -> it.expressao(~/^[12]541.*/).encontrouPadrao()}: marcador = "MDE: FUNDEB Complementação VAAF" + (codExecucao == "1070" ? ",MDE: FUNDEB 70%" : ",MDE: FUNDEB 30%"); break;
      case {it -> it.expressao(~/^[12]542.*/).encontrouPadrao()}: marcador = "MDE: FUNDEB Complementação VAAT" + (codExecucao == "1070" ? ",MDE: FUNDEB 70%" : ",MDE: FUNDEB 30%"); break;
      case {it -> it.expressao(~/^[12]543.*/).encontrouPadrao()}: marcador = "MDE: FUNDEB Complementação VAAR"; break;
      case {it -> it.expressao(~/^[12]544.*/).encontrouPadrao()}: marcador = "MDE: Ação Judicial FUNDEF -- Precatórios"; break;
      case {it -> it.expressao(~/^[12]550.*/).encontrouPadrao()}: marcador = "MDE: Salário-educação"; break;
      case {it -> it.expressao(~/^[12]551.*/).encontrouPadrao()}: marcador = "MDE: PDDE"; break;
      case {it -> it.expressao(~/^[12]552.*/).encontrouPadrao()}: marcador = "MDE: PNAE"; break;
      case {it -> it.expressao(~/^[12]553.*/).encontrouPadrao()}: marcador = "MDE: PNATE"; break;
      case {it -> it.expressao(~/^[12]569.*/).encontrouPadrao()}: marcador = "MDE: Transferências FNDE"; break;
      case {it -> it.expressao(~/^[12]570.*/).encontrouPadrao()}: marcador = "MDE: Convênios Federais"; break;
      case {it -> it.expressao(~/^[12]572.*/).encontrouPadrao()}: marcador = "MDE: Convênios"; break;
      case {it -> it.expressao(~/^[12]571.*/).encontrouPadrao()}: marcador = "MDE: Convênios Estaduais"; break;
      case {it -> it.expressao(~/^[12]573.*/).encontrouPadrao()}: marcador = "MDE: Royalties"; break;
      case {it -> it.expressao(~/^[12]572.*/).encontrouPadrao()}: marcador = "MDE: Operações de crédito"; break;
      case {it -> it.expressao(~/^[12]599.*/).encontrouPadrao()}: marcador = "NAO_CONTEM_MARCADOR"; break;
    }
    
    return marcador;
  }
  
  def setMarcadorFirst = { param ->
    desc = ""
    switch(param) {
      case { it -> it.expressao(~/MDE: Impostos e transferências destinados MDE/).encontrouPadrao() }: desc = "MDE: Impostos e transferências destinados MDE"; break;
      case { it -> it.expressao(~/MDE: Royalties/).encontrouPadrao() }: desc = "MDE: Royalties"; break;
      case { it -> it.expressao(~/MDE: Transferências FNDE/).encontrouPadrao() }: desc = "MDE: Transferências FNDE"; break;
      case { it -> it.expressao(~/MDE: Operações de crédito/).encontrouPadrao() }: desc = "MDE: Operações de crédito"; break;
      case { it -> it.expressao(~/MDE: Salário-educação/).encontrouPadrao() }: desc = "MDE: Salário-educação"; break;
      case { it -> it.expressao(~/MDE: Convênios Estaduais/).encontrouPadrao() }: desc = "MDE: Convênios Estaduais"; break;
      case { it -> it.expressao(~/MDE: Convênios Federais/).encontrouPadrao() }: desc = "MDE: Convênios Federais"; break;
      case { it -> it.expressao(~/MDE: Convênios/).encontrouPadrao() }: desc = "MDE: Convênios"; break;
      case { it -> it.expressao(~/MDE: FUNDEB Complementação VAAT/).encontrouPadrao() }: desc = "MDE: FUNDEB Complementação VAAT"; break;
      case { it -> it.expressao(~/MDE: FUNDEB Complementação VAAF/).encontrouPadrao() }: desc = "MDE: FUNDEB Complementação VAAF"; break;
      case { it -> it.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() }: desc = "MDE: FUNDEB 30%"; break;
      case { it -> it.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao() }: desc = "MDE: FUNDEB 70%"; break;
      case { it -> it.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() }: desc = "MDE: FUNDEB 40%"; break;
      case { it -> it.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() }: desc = "MDE: FUNDEB 60%"; break;
      case { it -> it.expressao(~/MDE: PNATE/).encontrouPadrao() }: desc = "MDE: PNATE"; break;
      case { it -> it.expressao(~/MDE: PNAE/).encontrouPadrao() }: desc = "MDE: PNAE"; break;
      case { it -> it.expressao(~/MDE: PDDE/).encontrouPadrao() }: desc = "MDE: PDDE"; break;
      case { it -> it.expressao(~/MDE: Ação Judicial FUNDEF - Precatórios/).encontrouPadrao() }: desc = "MDE: Ação Judicial FUNDEF - Precatórios"; break;
      case { it -> it.expressao(~/MDE: Transporte escolar/).encontrouPadrao() }: desc = "MDE: Transporte escolar"; break;
    }
    return desc
  }
  
  def verificaMarcadoresRateio = { param ->
    listMarcadores = param.split(',')
    marcadorRateio = "";
    for(m in listMarcadores){
      if(m.expressao(~/Sem rateio/).encontrouPadrao()){
        marcadorRateio = m;
        break;
      }
    }
    return marcadorRateio;
  }
  
  // função que alimenta os dados do mapa da despesa
  def inputDadoSiope = { param ->
    mapa = param.mapaDespesas
    valorDotacao = ((param.movimento.valorDotacao != 0) ? ((param.movimento.valorDotacao * param.percentual)/100) : 0.00);
    valorEmpenhado = ((param.movimento.valorEmpenhado != 0) ? ((param.movimento.valorEmpenhado * param.percentual)/100) : 0.00);
    valorLiquidado = ((param.movimento.valorLiquidado != 0) ? ((param.movimento.valorLiquidado * param.percentual)/100) : 0.00);
    valorPago = ((param.movimento.valorPago != 0) ? ((param.movimento.valorPago * param.percentual)/100) : 0.00);
    if(param?.checkDif?:null){
      if(param.isIndexFinal == true){
        valorDotacao = (param.movimento.valorDotacao - param.checkDif.valorDotacao)
        valorEmpenhado = (param.movimento.valorEmpenhado - param.checkDif.valorEmpenhado)
        valorLiquidado = (param.movimento.valorLiquidado - param.checkDif.valorLiquidado)
        valorPago = (param.movimento.valorPago - param.checkDif.valorPago)
      }else{
        param.checkDif['valorDotacao'] += valorDotacao
        param.checkDif['valorEmpenhado'] += valorEmpenhado
        param.checkDif['valorLiquidado'] += valorLiquidado
        param.checkDif['valorPago'] += valorPago
      }
    }
    
    if(mapa[param.grupo]){
      mapa[param.grupo] << [
        descNatureza: param.natureza.descNatureza,
        dotacaoAtualizada: mapaDespesas[grupo].dotacaoAtualizada + valorDotacao,
        despesasEmpenhadas: mapaDespesas[grupo].despesasEmpenhadas + valorEmpenhado,
        despesasLiquidadas: mapaDespesas[grupo].despesasLiquidadas + valorLiquidado,
        despesasPagas: mapaDespesas[grupo].despesasPagas + valorPago
      ];
    }else{
      mapa[param.grupo] = [
        descNatureza: param.natureza.descNatureza,
        dotacaoAtualizada: valorDotacao,
        despesasEmpenhadas: valorEmpenhado,
        despesasLiquidadas: valorLiquidado,
        despesasPagas: valorPago
      ];
    }
    return mapa
  }
  
  /*
* GERAÇÃO DAS RECEITAS
*/
  
  def buscaBalanceteReceita = {
    def mapaReceitas = [:];
    
    def fonteReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;
    camposReceitas = "receita.natureza.id, valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio(id,deducaoReceita(id,descricao,tipo)), recurso(numero, descricao), mes, entidade(id, nome), recurso.marcadores, receita.marcadores,recurso.marcadores,";
    camposReceitas += "naturezaNivel1.id, naturezaNivel2.id, naturezaNivel3.id, naturezaNivel4.id, naturezaNivel5.id, naturezaNivel6.id, naturezaNivel7.id, naturezaNivel8.id, naturezaNivel9.id, naturezaNivel10.id";
    ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";
    criteriosReceitas = "exercicio.ano = $parametroExercicio";
    
    def codInstituicao = 1;
    def codPlanilha = 1;
    
    for(mes in 1..mesFim){
      
      def newCriterioReceitas = criteriosReceitas.concat(" and mes = $mes")
      
      def bReceitas = fonteReceitas.busca(campos: camposReceitas,
                                          criterio: newCriterioReceitas,
                                          ordenacao: ordenacaoReceitas)
      
      for(bR in bReceitas){
        
        def nivelMaxReceita = mapNaturezasReceita[bR.receita.natureza.id].nivel;
        def descNatureza = ""
        switch(nivelMaxReceita){
          case 10:
          numeroNatureza = mapNaturezasReceita[bR.naturezaNivel10.id].numero;
          descNatureza   = mapNaturezasReceita[bR.naturezaNivel10.id].descricao;
          break;
          case 9:
          numeroNatureza = mapNaturezasReceita[bR.naturezaNivel9.id].numero;
          descNatureza   = mapNaturezasReceita[bR.naturezaNivel9.id].descricao;
          break;
          case 8:
          numeroNatureza = mapNaturezasReceita[bR.naturezaNivel8.id].numero;
          descNatureza   = mapNaturezasReceita[bR.naturezaNivel8.id].descricao;
          break;
          case 7:
          numeroNatureza = mapNaturezasReceita[bR.naturezaNivel7.id].numero;
          descNatureza   = mapNaturezasReceita[bR.naturezaNivel7.id].descricao;
          break;
          case 6:
          numeroNatureza = mapNaturezasReceita[bR.naturezaNivel6.id].numero;
          descNatureza   = mapNaturezasReceita[bR.naturezaNivel6.id].descricao;
          break;
          case 5:
          numeroNatureza = mapNaturezasReceita[bR.naturezaNivel5.id].numero;
          descNatureza   = mapNaturezasReceita[bR.naturezaNivel5.id].descricao;
          break;
          case 4:
          numeroNatureza = mapNaturezasReceita[bR.naturezaNivel4.id].numero;
          descNatureza   = mapNaturezasReceita[bR.naturezaNivel4.id].descricao;
          break;
          case 3:
          numeroNatureza = mapNaturezasReceita[bR.naturezaNivel3.id].numero;
          descNatureza   = mapNaturezasReceita[bR.naturezaNivel3.id].descricao;
          break;
          case 2:
          numeroNatureza = mapNaturezasReceita[bR.naturezaNivel2.id].numero;
          descNatureza   = mapNaturezasReceita[bR.naturezaNivel2.id].descricao;
          break;
          case 1:
          numeroNatureza = mapNaturezasReceita[bR.naturezaNivel1.id].numero;
          descNatureza   = mapNaturezasReceita[bR.naturezaNivel1.id].descricao;
          break;
        }
        def NR6D = numeroNatureza.take(6);
        def NRSiope = numeroNatureza.take(8)
        def NRnv = numeroNatureza.take(1);
        NRSiope = (NRnv == '7') ?
          "1".concat(NRSiope.subTexto(1,(NRSiope.tamanho()-1))) : 
        (NRnv == '8') ?
          "2".concat(NRSiope.subTexto(1,(NRSiope.tamanho()-1))) : 
        NRSiope;
        // TODO importar dados da MSC
        if(!(NRValidacoes.find{it == NRSiope}?:null)){
          if(relacionamentoNaturezasEstadual){
            result = relacionamentoNaturezasEstadual.traduzirNatureza(NRSiope,"",arquivoLOG,"","R")
            NRSiope = (result.numeroNatureza == "-1") ? NRSiope : result.numeroNatureza
            descNatureza = (result.numeroNatureza == "-1") ? descNatureza : result.descNatureza
            if(!(NRValidacoes.find{it == NRSiope})){
              if(relacionamentoNaturezasFederal){
                result = relacionamentoNaturezasFederal.traduzirNatureza(NRSiope,"",arquivoLOG,"","R")
                NRSiope = (result.numeroNatureza == "-1") ? NRSiope : result.numeroNatureza
                descNatureza = (result.numeroNatureza == "-1") ? descNatureza : result.descNatureza
                if(!(NRValidacoes.find{it == NRSiope})){
                  g = [numeroNatureza: NRSiope, descNatureza: descNatureza.replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-' ).replace('–','-').replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-').replace(BaseCodec.padrao64().decodifica('w6LigqzFkw==', 'UTF-8').texto(),'"').replace('“','"').replace(BaseCodec.padrao64().decodifica('w6Ligqw=', 'UTF-8').texto(),'"').replace('”','"')];
                  mapaErroTradNatureza[g] = [];
                  continue; // se tiver um erro de de x para ele não gerar o valor dentro do siope... visto que ele da um continuar...
                }
              }
            }
          }else{
            if(relacionamentoNaturezasFederal){
              result = relacionamentoNaturezasFederal.traduzirNatureza(NRSiope,"",arquivoLOG,"","R")
              NRSiope = (result.numeroNatureza == "-1") ? NRSiope : result.numeroNatureza
              descNatureza = (result.numeroNatureza == "-1") ? descNatureza : result.descNatureza
              if(!(NRValidacoes.find{it == NRSiope})){
                g = [numeroNatureza: NRSiope, descNatureza: descNatureza.replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-' ).replace('–','-').replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-').replace(BaseCodec.padrao64().decodifica('w6LigqzFkw==', 'UTF-8').texto(),'"').replace('“','"').replace(BaseCodec.padrao64().decodifica('w6Ligqw=', 'UTF-8').texto(),'"').replace('”','"')];
                mapaErroTradNatureza[g] = [];
                continue; // se tiver um erro de de x para ele não gerar o valor dentro do siope... visto que ele da um continuar...
              }
            }
          }
        }
        descNatureza = descNatureza.replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-').replace('–','-').replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-').replace(BaseCodec.padrao64().decodifica('w6LigqzFkw==', 'UTF-8').texto(),'"').replace('“','"').replace(BaseCodec.padrao64().decodifica('w6Ligqw=', 'UTF-8').texto(),'"').replace('”','"')
        def vlPrevisaoAtualizada = (NR6D in ['171806','771806'] || bR.deducaoExercicio.deducaoReceita.tipo != "FUNDEB" ? (bR.valorPrevisto + bR.valorAlteracao) : 0.00)
        def vlRecRealizada = (NRnv in ['1','2'] && bR.deducaoExercicio.id == 0) ? bR.valorRealizado : 0.00
        def vlDedFUNDEB = (bR.deducaoExercicio.id != 0 && bR.deducaoExercicio.deducaoReceita.tipo == "FUNDEB") ? bR.valorRealizado.abs() : 0.00
        def vlOutrasDeducoes = (bR.deducaoExercicio.id != 0 && bR.deducaoExercicio.deducaoReceita.tipo != "FUNDEB") ? bR.valorRealizado.abs() : 0.00
        def vlIntraOrcamentaria = (NRnv in ['7','8'] && bR.deducaoExercicio.id == 0) ? bR.valorRealizado : 0.00
        
        def grupo = [
          instituicao: codInstituicao,
          planilha: codPlanilha,
          numeroNatureza: NRSiope
        ];
        if(mapaReceitas[grupo]) {
          mapaReceitas[grupo] = [
            descNatureza: descNatureza,
            vlPrevisaoAtualizada: mapaReceitas[grupo].vlPrevisaoAtualizada + vlPrevisaoAtualizada,
            vlRecRealizada: mapaReceitas[grupo].vlRecRealizada + vlRecRealizada,
            vlDedFUNDEB: mapaReceitas[grupo].vlDedFUNDEB + vlDedFUNDEB,
            vlOutrasDeducoes: mapaReceitas[grupo].vlOutrasDeducoes + vlOutrasDeducoes,
            vlIntraOrcamentaria: mapaReceitas[grupo].vlIntraOrcamentaria + vlIntraOrcamentaria
          ];
        }else{
          mapaReceitas[grupo] = [
            descNatureza: descNatureza,
            vlPrevisaoAtualizada: vlPrevisaoAtualizada,
            vlRecRealizada: vlRecRealizada,
            vlDedFUNDEB: vlDedFUNDEB,
            vlOutrasDeducoes: vlOutrasDeducoes,
            vlIntraOrcamentaria: vlIntraOrcamentaria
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
          v.vlPrevisaoAtualizada,
          v.vlRecRealizada,
          v.vlDedFUNDEB,
          v.vlOutrasDeducoes,
          v.vlIntraOrcamentaria,
        ]
      );
    }
    
    // Adiciona os dados do mapa de erros no arquivo de forma simplificada (sem repetição)
    mapaErroTradNatureza.each { k, v ->
      escreverLog([
        "ERRO",
        "Traduzir Natureza",
        "Não foi encontrada uma tradução DE-PARA para a natureza $k.numeroNatureza - ${k.descNatureza.replace('–','-').replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-' ).replace('–','-').replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-').replace(BaseCodec.padrao64().decodifica('w6LigqzFkw==', 'UTF-8').texto(),'"').replace('“','"').replace(BaseCodec.padrao64().decodifica('w6Ligqw=', 'UTF-8').texto(),'"').replace('”','"')}"
      ]);
    }
  }
  
  /*
* GERAR DADOS DA DESPESA
*/
  
  def mapEmpenhos = [:]
  def buscaBalanceteDespesa = {
    
    mapaDespesas = [:];
    
    fonteDespesas = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa
    camposBalDespesa = "valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago, entidade(id,nome), exercicio.ano, "
    camposBalDespesa += "recurso.id, despesa.id, despesa.natureza.id, despesa.subfuncao.id,"
    camposBalDespesa += "empenho(data,valor,marcadores), empenho.exercicio.ano, empenho.numeroCadastro.numero, empenho.natureza.id, "
    camposBalDespesa += "empenho.recursoVinculoDetalhamento.recurso.id"
    
    def criteriosDespesas = "exercicio.ano = $parametroExercicio"
    
    if(String.valueOf(contextoExecucao.idEntidade) == "2934"){
      criteriosDespesas += " and ((despesa.funcao.numero = 12) or (despesa.funcao.numero = 4 and despesa.subfuncao.numero = 306))"
      criteriosDespesas += " and despesa.natureza.numero not like '__73%' and despesa.natureza.numero not like '__74%'" //* @CON-95603: Removido descarte das naturezas de despesa com elemento 71.
    }else{
      criteriosDespesas += " and despesa.funcao.numero = 12"
      criteriosDespesas += " and despesa.natureza.numero not like '__73%' and despesa.natureza.numero not like '__74%'" //* @CON-95603: Removido descarte das naturezas de despesa com elemento 71.
    }
    def ordenacaoBalDespesa = "despesa.natureza.numero"
    
    for(ent in listaEntidade){
      
      for(newMes in 1..mesFim) {
        
        def newCriterio = criteriosDespesas.concat(" and entidade.id = $ent and mes = $newMes")
        
        def movimentacaoDespesa = fonteDespesas.busca(criterio: newCriterio,
                                                      campos: camposBalDespesa,
                                                      ordenacao: ordenacaoBalDespesa);
        
        final NAO_CONTEM_MARCADOR = "NAO_CONTEM_MARCADOR";
        
        for(mD in movimentacaoDespesa){
          
          def numeroNatureza = (mapNaturezasDespesa[mD.empenho.natureza.id]?.numero ?: mapNaturezasDespesa[mD.despesa.natureza.id]?.numero ?: "00000000");
          def descNatureza = (mapNaturezasDespesa[mD.empenho.natureza.id]?.descricao ?: mapNaturezasDespesa[mD.despesa.natureza.id]?.descricao ?: "00000000");
          def NDSiope = numeroNatureza.take(8)
          descNatureza = descNatureza.replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-')
          // Atribui o valor das informações que serão escritas no CSV
          def numeroSubfuncao = String.valueOf(mapSubFuncao[mD.despesa.subfuncao.id]?.numero);
          
          /*
* Valida a natureza da despesa, conforme o ementário disponíbilizado pelo aplicativo do SIOPE
* Caso ele não encontre dentro no nosso 'validador' tenta fazer um relacionamento que os analistas de negócio implementaram (conceito do play)
* Se mesmo assim ele não encontrar uma natureza a relacionar é gerado um log de erro para o usuário conseguir identificar
*/
          if(!(NDValidacoes.find{it == NDSiope})){
            if(relacionamentoNaturezasEstadual){
              result = relacionamentoNaturezasEstadual.traduzirNatureza(numeroNatureza,descNatureza,arquivoLOG,"","D")
              NDSiope = result.numeroNatureza
              descNatureza = (result.numeroNatureza == "-1") ? descNatureza : result.descNatureza
              if(!(NDValidacoes.find{it == NDSiope})){
                if(relacionamentoNaturezasFederal){
                  result = relacionamentoNaturezasFederal.traduzirNatureza(numeroNatureza,descNatureza,arquivoLOG,"","D")
                  NDSiope = result.numeroNatureza
                  descNatureza = (result.numeroNatureza == "-1") ? descNatureza : result.descNatureza
                  if(!(NDValidacoes.find{it == NDSiope})){
                    g = [numeroNatureza: numeroNatureza, descNatureza: descNatureza.replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-' )];
                    mapaErroTradNatureza[g] = [];
                    continue; // se tiver um erro de de x para ele não gerar o valor dentro do siope... visto que ele da um continuar...
                  }
                }
              }
            }else{
              if(relacionamentoNaturezasFederal){
                result = relacionamentoNaturezasFederal.traduzirNatureza(numeroNatureza,descNatureza,arquivoLOG,"","D")
                NDSiope = result.numeroNatureza
                descNatureza = (result.numeroNatureza == "-1") ? descNatureza : result.descNatureza
                if(!(NDValidacoes.find{it == NDSiope})){
                  g = [numeroNatureza: numeroNatureza, descNatureza: descNatureza.replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-' )];
                  mapaErroTradNatureza[g] = [];
                  continue; // se tiver um erro de de x para ele não gerar o valor dentro do siope... visto que ele da um continuar...
                }
              }
            }
          }
                        
          def valores = [
            valorDotacao: (mD.valorPrevisto + mD.valorAlteracao)?:0.00,
            valorEmpenhado: mD.valorEmpenhado?:0.00,
            valorLiquidado: mD.valorLiquidado?:0.00,
            valorPago: mD.valorPago?:0.00,
            valorOrcadoAnoSeguinte: 0.00
          ];

          // agrupamento 
          def keyNatureza = (mapNaturezasDespesa[mD.empenho.natureza.id]?.numero ?: mapNaturezasDespesa[mD.despesa.natureza.id]?.numero ?: "00000000").take(2)
          if(!DESPESAS_SISTEMA[keyNatureza]){
            DESPESAS_SISTEMA[keyNatureza] = valores
          }else{
            DESPESAS_SISTEMA[keyNatureza].put('valorDotacao',DESPESAS_SISTEMA[keyNatureza].valorDotacao + valores.valorDotacao)
            DESPESAS_SISTEMA[keyNatureza].put('valorEmpenhado',DESPESAS_SISTEMA[keyNatureza].valorEmpenhado + valores.valorEmpenhado)
            DESPESAS_SISTEMA[keyNatureza].put('valorLiquidado',DESPESAS_SISTEMA[keyNatureza].valorLiquidado + valores.valorLiquidado)
            DESPESAS_SISTEMA[keyNatureza].put('valorPago',DESPESAS_SISTEMA[keyNatureza].valorPago + valores.valorPago)
            DESPESAS_SISTEMA[keyNatureza].put('valorOrcadoAnoSeguinte',DESPESAS_SISTEMA[keyNatureza].valorOrcadoAnoSeguinte + valores.valorOrcadoAnoSeguinte)
          }
          
          def dadosEmpenho = [
            entidade: mD.entidade.nome?:"",
            exercicio: mD?.empenho?.exercicio?.ano?: mD.exercicio.ano?: "",
            numero: mD.empenho.numeroCadastro.numero?:"",
            data: mD.empenho.data.formatar("dd/MM/yyyy"),
            valor: mD.empenho.valor?:""
          ];
          
          /*
* 1 - Sempre vamos verificar os marcadores, porque os marcadores são a configuração 'padrão' do SIOPE, e ele tem que prevalecer sobre qualquer coisa configuração, 
* isso porque se o cliente quiser fazer uma configuração especifica, ele vai colocar o marcador e ai anula para aquele registro uma configuração estadual da betha.
* 2 - Busca de marcadores tem a seguinte ordem: primeiro verificar se o empenho é desdobrado por recurso, depois verifica se o recurso tem marcador, caso não tenha ele busca os marcadores da despesa. 
* 3 - Após tentar aplicar uma configuração por marcador e essa tentativa for frustrada, nosso código vai tentar configurar por meio da configuração estadual, 
* para aquelas clientes que tiverem essa configuração (SC e PR são padrões da Betha)
* 4 - Para as configurações estaduais sempre recomendamos o cliente a não utilizar marcadores nem na despesa nem no recurso, para que a configuração estadual sempre prevaleça  
* 5 - O marcador do empenho sempre será verificado separadamente devido a ele ser utilizado para uma terceira camada do SIOPE
* 6 - Regra para geração do transporte escolar foi alterado, agora não é mais necessário o marcador e sim a subfuncao 792;
*/
          
          if(uf in ["SP","AM"] == false){
            MARCADOR_DESPESA = getMarcador(uf,(mapRecursos[mD.empenho.recursoVinculoDetalhamento.recurso.id]?.numero ?: mapRecursos[mD.recurso.id].numero));
            MARCADOR_CADASTRO = (mapRecursos[mD.empenho.recursoVinculoDetalhamento.recurso.id]?.marcadores ?: mapRecursos[mD.recurso.id]?.marcadores ?: mapDespesas[mD.despesa.id]?.marcadores ?: "");
          }else{            
            MARCADOR_DESPESA = setMarcadorFirst(mD.empenho?.marcadores ?: mapRecursos[mD.recurso.id]?.marcadores ?: mapDespesas[mD.despesa.id]?.marcadores ?: "") // depois de feita essa verificação, seta o marcador primario de acordo com a nossa ordem que implementamos na função SET;
            MARCADOR_CADASTRO = (mD.empenho?.marcadores ?: mapRecursos[mD.recurso.id]?.marcadores ?: mapDespesas[mD.despesa.id]?.marcadores ?: "");
          }          
          
          if(MARCADOR_DESPESA == "MDE: Impostos e transferências destinados MDE" && MARCADOR_CADASTRO == "MDE: Transporte escolar"){            
            MARCADOR_DESPESA = MARCADOR_DESPESA.concat(",").concat(MARCADOR_CADASTRO);
          }
          
          /*
* Processo de classificação do registro para geração do SIOPE
* Dúvidas referentes a classificação feita abaixo, conferir o arquivo de log que foi gerado para identificar o empenho que possui duvida e onde ele caiu por meio do idPlanilha
*/
          def isMarcador = ((MARCADOR_DESPESA != "") ? true : false)
          isMultiplyMarcadores = false
          listMarcadores = []
          listSegundaCamadaMarcadores = []
          isCamada1 = false
          isCamada2 = false
          chavePrimeiraCamada = ""
          chaveSegundaCamada = ""
          if(isMarcador){ // se existir marcadores, vamos verificar se existe mais de um marcador
            isMultiplyMarcadores = ((MARCADOR_DESPESA.dividir(~/,/).size() > 1) ? true : false) // verifica se existe mais de um marcador
            if(isMultiplyMarcadores){// se existir mais de um marcador eu jogo dentro do array de marcadores
              // cria um array de marcadores para a segunda camada, depois tentarei achar o marcador da primeira camada e excluir ele da lista da segunda camada, para ficar apenas os marcadores que não usei ainda
              listSegundaCamadaMarcadores = MARCADOR_DESPESA.dividir(~/,/) // cria a lista de marcadores quando existe mais de um marcador
            }
            listMarcadores = MARCADOR_DESPESA.dividir(~/,/) // cria a lista de marcadores para verificar se existe marcador na primeira camada.
          }else{ // caso não contenha marcador, classifica como não contendo marcadores
            MARCADOR_DESPESA = NAO_CONTEM_MARCADOR
            listMarcadores = MARCADOR_DESPESA.dividir(~/,/)
          }
          // classificando o registro na primeira camada do siope 
          for(marc in listMarcadores){ // verifica se algum dos marcadores é valido para a primeira camada do siope
            if(marcadores[marc]){
              chavePrimeiraCamada = marc
              isCamada1 = true 
              break; // o primeiro que cair entra... e será a verdade do marcador
            }
          }
          if(!isCamada1){ // se ainda não tivermos a primeira camada do siope fixada o registro caira nos registros sem marcadores
            isCamada1 = true
            chavePrimeiraCamada = NAO_CONTEM_MARCADOR
          }
          // classificando a segunda camada do siope, prioriza sempre o marcador, e depois a subfunção
          listMarcadores = listMarcadores.collect{it}
          if(listMarcadores.indexOf(chavePrimeiraCamada) != -1){
            listMarcadores.remove(listMarcadores.indexOf(chavePrimeiraCamada))
          }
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
            if(marcadores[chavePrimeiraCamada][NAO_CONTEM_MARCADOR]){
              isCamada2 = true
              chaveSegundaCamada = NAO_CONTEM_MARCADOR
            }else{ // esse cara vai entrar na lista de registros não classificador, temos que armazenar ele para gerar um log depois
              listNotClassif << [tipoLog: "ERRO", chavesCamadas: "SEM CHAVES", marcadoresRegistro: MARCADOR_DESPESA, dadosRegistro: String.valueOf(dadosEmpenho), dadosClassificacao: "Não Classificado"]
              continue; // o continue vai fazer eu não ter que me preocupar com as condições ou classificação ao sair desse if visto que já vamos passar para o próximo registro
            }
          }
          
          //verificação bosca os dados do mapa de configurações de marcadores para geração dos arquivos
          getRegGeracao = marcadores[chavePrimeiraCamada][chaveSegundaCamada]
          isMultyList = ((getRegGeracao.size() > 1) ? true : false ) // variavel que mostra se possui quebra de proporção ou não para o registro
          
          if(isMultyList){
            isGerouRegistro = false
            def difResult = [valorDotacao: 0.00, valorEmpenhado: 0.00, valorLiquidado: 0.00, valorPago: 0.00, valorOrcadoAnoSeguinte: 0.00 ]
            def max = getRegGeracao.size()
            def min = 0
            
            for(reg in getRegGeracao){
              // falta fazer o controle do marcador e não considerar marcador que está na lista, como por exemplo o 365..
              // olhar o codigo oficial do SIOPE para analisar se estou compreedendo todos os cenários....
              considera = getConsideraMarcador([
                regMarcador: uf in ["SP","AM"] ? MARCADOR_CADASTRO : MARCADOR_DESPESA, 
                configMarcador: [considera: reg.marcadores?:reg.marcador?:null, naoConsidera: reg.naoConsideraMarcadores?:null ]
              ])
              min++
                if(considera){
                  isGerouRegistro = true
                  grupo = [instituicao: "1",planilha: reg.planilha,numeroNatureza: NDSiope]
                  
                  marcadorDespesa = verificaMarcadoresRateio(mapDespesas[mD.despesa.id]?.marcadores?:"");
                  marcadorEmpenho = verificaMarcadoresRateio(mD?.empenho?.marcadores?:"");
                  
                  percentual = reg.percentual;
                  if(reg.tipoPlanilha != null){
                    if((marcadorDespesa != "" && marcadorDespesa.contains(reg.tipoPlanilha)) || (marcadorEmpenho != "" && marcadorEmpenho.contains(reg.tipoPlanilha))){ 
                      percentual = 100
                    }else if((marcadorDespesa != "" && !marcadorDespesa.contains(reg.tipoPlanilha)) || (marcadorEmpenho != "" && !marcadorEmpenho.contains(reg.tipoPlanilha))){
                      percentual = 0
                    }
                  }
                  
                  mapaDespesas = inputDadoSiope([
                    natureza: [numeroNatureza: NDSiope, descNatureza: descNatureza],
                    grupo: grupo,
                    movimento: valores,
                    percentual: Numeros.arredonda(percentual,2),
                    mapaDespesas: mapaDespesas,
                    checkDif: difResult,
                    isIndexFinal: ((max == min) ? true : false)
                  ])
                  if(LOG_REGISTROS){ // geração de log's
                    arqReg.escrever("PrimeiraCamada: ".concat(chavePrimeiraCamada));
                    arqReg.escrever("SegundaCamada: ".concat(chaveSegundaCamada));
                    arqReg.escrever("Marcadores: ".concat("{$MARCADOR_DESPESA}"));
                    arqReg.escrever("Natureza: ".concat(String.valueOf([numeroNatureza: NDSiope, descNatureza: descNatureza])));
                    arqReg.escrever(String.valueOf(((valores.valorDotacao != 0) ? ((valores.valorDotacao * percentual)/100) : 0.00)));
                    arqReg.escrever(String.valueOf(((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)));
                    arqReg.escrever(String.valueOf(((valores.valorLiquidado != 0) ? ((valores.valorLiquidado * percentual)/100) : 0.00)));
                    arqReg.escrever(String.valueOf(((valores.valorPago != 0) ? ((valores.valorPago * percentual)/100) : 0.00)));
                    arqReg.escrever("DadosEmpenho: ".concat(String.valueOf(dadosEmpenho)));
                    arqReg.escrever("DadosDespesa: ".concat(String.valueOf("{numero: ${mapDespesas[mD.despesa.id]?.numero}, natureza: ${mapNaturezasDespesa[mD.despesa.natureza.id]?.numero} }")));
                    arqReg.escrever("idPlanilha: ".concat(String.valueOf(reg.planilha)));
                    arqReg.novaLinha();
                  }
                  if(LOG_TOTALIZADORES){
                    if(newMapTotalDesp[chavePrimeiraCamada]){ 
                      newMapTotalDesp[chavePrimeiraCamada] << [valorEmpenhado: newMapTotalDesp[chavePrimeiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                    }else{
                      newMapTotalDesp[chavePrimeiraCamada] = [valorEmpenhado: ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                    }
                    if(newMapTotalDespSegundaCamada[chaveSegundaCamada]){
                      newMapTotalDespSegundaCamada[chaveSegundaCamada] << [valorEmpenhado: newMapTotalDespSegundaCamada[chaveSegundaCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                    }else{
                      newMapTotalDespSegundaCamada[chaveSegundaCamada] = [valorEmpenhado: ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)] 
                    }
                  } // fim dos log's
                }
            }
            // depois de interar sobre todas as configurações, caso nenhum registro tenha sido gerado, gerar um registro no log para aquele empenho
            if(!isGerouRegistro && valores.valorEmpenhado != 0.00){
              listNotClassif << [tipoLog: "ERRO", chavesCamadas: "$chavePrimeiraCamada - $chaveSegundaCamada", marcadoresRegistro: listSegundaCamadaMarcadores.join(","), dadosRegistro: String.valueOf(dadosEmpenho), dadosClassificacao: String.valueOf(getRegGeracao[0])]
            }
          }else{
            if(!getRegGeracao[0].marcadores && !getRegGeracao[0].naoConsideraMarcadores){ // caso os dois campos do mapa de configuração forem nulos posso gerar o registro no arquivo sem mais verificações
              grupo = [instituicao: "1", planilha: getRegGeracao[0].planilha, numeroNatureza: NDSiope]
              
              marcadorDespesa = verificaMarcadoresRateio(mapDespesas[mD.despesa.id]?.marcadores?:"");
              marcadorEmpenho = verificaMarcadoresRateio(mD?.empenho?.marcadores?:"");
              
              percentual = getRegGeracao[0].percentual;
              if(getRegGeracao[0].tipoPlanilha != null){
                if((marcadorDespesa != "" && marcadorDespesa.contains(getRegGeracao[0].tipoPlanilha)) || (marcadorEmpenho != "" && marcadorEmpenho.contains(getRegGeracao[0].tipoPlanilha))){ 
                  percentual = 100
                }else if((marcadorDespesa != "" && !marcadorDespesa.contains(getRegGeracao[0].tipoPlanilha)) || (marcadorEmpenho != "" && !marcadorEmpenho.contains(getRegGeracao[0].tipoPlanilha))){
                  percentual = 0
                }
              }
              
              mapaDespesas = inputDadoSiope([
                natureza: [numeroNatureza: NDSiope, descNatureza: descNatureza],
                grupo: grupo,
                movimento: valores,
                percentual: percentual,
                mapaDespesas: mapaDespesas
              ])
              if(LOG_REGISTROS){ // geração de log's
                arqReg.escrever("PrimeiraCamada: ".concat(chavePrimeiraCamada));
                arqReg.escrever("SegundaCamada: ".concat(chaveSegundaCamada));
                arqReg.escrever("Marcadores: ".concat("{$MARCADOR_DESPESA}"));
                arqReg.escrever("Natureza: ".concat(String.valueOf([numeroNatureza: NDSiope, descNatureza: descNatureza])));
                arqReg.escrever(String.valueOf(((valores.valorDotacao != 0) ? ((valores.valorDotacao * percentual)/100) : 0.00)));
                arqReg.escrever(String.valueOf(((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)));
                arqReg.escrever(String.valueOf(((valores.valorLiquidado != 0) ? ((valores.valorLiquidado * percentual)/100) : 0.00)));
                arqReg.escrever(String.valueOf(((valores.valorPago != 0) ? ((valores.valorPago * percentual)/100) : 0.00)));
                arqReg.escrever("DadosEmpenho: ".concat(String.valueOf(dadosEmpenho)));
                arqReg.escrever("DadosDespesa: ".concat(String.valueOf("{numero: ${mapDespesas[mD.despesa.id]?.numero}, natureza: ${mapNaturezasDespesa[mD.despesa.natureza.id]?.numero} }")));
                arqReg.escrever("idPlanilha: ".concat(String.valueOf(getRegGeracao[0].planilha)));
                arqReg.novaLinha();
              }
              if(LOG_TOTALIZADORES){
                if(newMapTotalDesp[chavePrimeiraCamada]){
                  newMapTotalDesp[chavePrimeiraCamada] << [valorEmpenhado: newMapTotalDesp[chavePrimeiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                }else{
                  newMapTotalDesp[chavePrimeiraCamada] = [valorEmpenhado: ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                }
                if(newMapTotalDespSegundaCamada[chaveSegundaCamada]){
                  newMapTotalDespSegundaCamada[chaveSegundaCamada] << [valorEmpenhado: newMapTotalDespSegundaCamada[chaveSegundaCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                }else{
                  newMapTotalDespSegundaCamada[chaveSegundaCamada] = [valorEmpenhado: ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                }
              } // fim dos log's
            }else{ // caso os campos 'marcadores' ou 'naoConsideraMarcadores' for diferente de nulo temos que fazer verificações antes de gerar
              considera = getConsideraMarcador([regMarcador: MARCADOR_DESPESA, configMarcador: [considera: getRegGeracao[0].marcadores?:getRegGeracao[0].marcador, naoConsidera : getRegGeracao[0].naoConsideraMarcadores ]])
              if(considera){
                grupo = [instituicao: "1", planilha: getRegGeracao[0].planilha, numeroNatureza: NDSiope]
                
                marcadorDespesa = verificaMarcadoresRateio(mapDespesas[mD.despesa.id]?.marcadores?:"");
                marcadorEmpenho = verificaMarcadoresRateio(mD?.empenho?.marcadores?:"");
                
                percentual = getRegGeracao[0].percentual;
                if(getRegGeracao[0].tipoPlanilha != null){
                  if((marcadorDespesa != "" && marcadorDespesa.contains(getRegGeracao[0].tipoPlanilha)) || (marcadorEmpenho != "" && marcadorEmpenho.contains(getRegGeracao[0].tipoPlanilha))){ 
                    percentual = 100
                  }else if((marcadorDespesa != "" && !marcadorDespesa.contains(getRegGeracao[0].tipoPlanilha)) || (marcadorEmpenho != "" && !marcadorEmpenho.contains(getRegGeracao[0].tipoPlanilha))){
                    percentual = 0
                  }
                }
                
                mapaDespesas = inputDadoSiope([
                  natureza: [numeroNatureza: NDSiope, descNatureza: descNatureza],
                  grupo: grupo,
                  movimento: valores,
                  percentual: percentual,
                  mapaDespesas: mapaDespesas
                ])
                if(LOG_REGISTROS){
                  arqReg.escrever("PrimeiraCamada: ".concat(chavePrimeiraCamada));
                  arqReg.escrever("SegundaCamada: ".concat(chaveSegundaCamada));
                  arqReg.escrever("Marcadores: ".concat("{$MARCADOR_DESPESA}"));
                  arqReg.escrever("Natureza: ".concat(String.valueOf([numeroNatureza: NDSiope, descNatureza: descNatureza])));
                  arqReg.escrever(String.valueOf(((valores.valorDotacao != 0) ? ((valores.valorDotacao * percentual)/100) : 0.00)));
                  arqReg.escrever(String.valueOf(((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)));
                  arqReg.escrever(String.valueOf(((valores.valorLiquidado != 0) ? ((valores.valorLiquidado * percentual)/100) : 0.00)));
                  arqReg.escrever(String.valueOf(((valores.valorPago != 0) ? ((valores.valorPago * percentual)/100) : 0.00)));  
                  arqReg.escrever("DadosEmpenho: ".concat(String.valueOf(dadosEmpenho)));
                  arqReg.escrever("DadosDespesa: ".concat(String.valueOf("{numero: ${mapDespesas[mD.despesa.id]?.numero}, natureza: ${mapNaturezasDespesa[mD.despesa.natureza.id]?.numero} }")));
                  arqReg.escrever("idPlanilha: ".concat(String.valueOf(getRegGeracao[0].planilha)));
                  arqReg.novaLinha();
                }
                if(LOG_TOTALIZADORES){
                  if(newMapTotalDesp[chavePrimeiraCamada]){
                    newMapTotalDesp[chavePrimeiraCamada] << [valorEmpenhado: newMapTotalDesp[chavePrimeiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                  }else{
                    newMapTotalDesp[chavePrimeiraCamada] = [valorEmpenhado: ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)] 
                  }
                  if(newMapTotalDespSegundaCamada[chaveSegundaCamada]){
                    newMapTotalDespSegundaCamada[chaveSegundaCamada] << [valorEmpenhado: newMapTotalDespSegundaCamada[chaveSegundaCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                  }else{
                    newMapTotalDespSegundaCamada[chaveSegundaCamada] = [valorEmpenhado: ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                  }
                } // fim dos log's
              }else{
                // registro não será gerado por alguma configuração adicional não atendida, gerar log...
                if(valores.valorEmpenhado != 0.00){
                  listNotClassif << [tipoLog: "ALERTA", chavesCamadas: "$chavePrimeiraCamada - $chaveSegundaCamada", marcadoresRegistro: listSegundaCamadaMarcadores.join(","), dadosRegistro: String.valueOf(dadosEmpenho), dadosClassificacao: String.valueOf(getRegGeracao[0])]
                }
              }
            }
          }
        }
      }
    }
    
    imprimir "====================================="
    imprimir "DADOS MAP DESPESAS SISTEMA"
    imprimir "====================================="
    // DESPESAS_SISTEMA.each{imprimir "${it.key} >> ${JSON.escrever(it.value)}" }
    // imprimir "====================================="
    // imprimir "DADOS DESPESAS SIOPE"
    // imprimir "====================================="
    def mm = mapaDespesas.collect{
      it.value.put('natureza',it.key.numeroNatureza)
      return it.value
    }
    def agrupadoESomado = mm.groupBy { it.natureza.take(2) }.collectEntries { natureza, items ->
      def somaValor1 = items.sum { Numeros.arredonda(it.dotacaoAtualizada,2) }
      def somaValor2 = items.sum { Numeros.arredonda(it.despesasEmpenhadas,2) }
      def somaValor3 = items.sum { Numeros.arredonda(it.despesasLiquidadas,2) }
      def somaValor4 = items.sum { Numeros.arredonda(it.despesasPagas,2) }
      [(natureza.take(2)): [
        dotacaoAtualizada: somaValor1, 
        despesasEmpenhadas: somaValor2, 
        despesasLiquidadas: somaValor3,
        despesasPagas: somaValor4
      ]]
    }
    

    for(rr in DESPESAS_SISTEMA){
      if(!agrupadoESomado[rr.key]){
        continue
      }
      def ln = [
        "dotacao" : [
          "sistema": rr.value.valorDotacao,
          "siope" : agrupadoESomado[rr.key].dotacaoAtualizada,
          "diff" : (agrupadoESomado[rr.key].dotacaoAtualizada  - rr.value.valorDotacao) != 0.00 
        ],
        "empenhado" : [
          "sistema" : rr.value.valorEmpenhado,
          "siope"   : agrupadoESomado[rr.key].despesasEmpenhadas,
          "diff" : (agrupadoESomado[rr.key].despesasEmpenhadas - rr.value.valorEmpenhado) != 0.00
        ],
        "liquidado": [
          "sistema": rr.value.valorLiquidado,
          "siope": agrupadoESomado[rr.key].despesasLiquidadas,
          "diff" : (agrupadoESomado[rr.key].despesasLiquidadas - rr.value.valorLiquidado) != 0.00 
        ],
        "pago": [
          "sistema": rr.value.valorPago,
          "siope" : agrupadoESomado[rr.key].despesasPagas,
          "diff" : (agrupadoESomado[rr.key].despesasPagas      - rr.value.valorPago) != 0.00
        ]
      ]
      def ehProblema = ln.dotacao.diff || ln.empenhado.diff || ln.liquidado.diff || ln.pago.diff
      if(ehProblema){
        imprimir "log.. pode dar erro.. linha 1013"
        def atualizaDotacao   = (agrupadoESomado[rr.key].dotacaoAtualizada  - rr.value.valorDotacao) * -1
        def atualizaEmpenhado = (agrupadoESomado[rr.key].despesasEmpenhadas - rr.value.valorEmpenhado) * -1 
        def atualizaLiquidado = (agrupadoESomado[rr.key].despesasLiquidadas - rr.value.valorLiquidado) * -1 
        def atualizaPago      = (agrupadoESomado[rr.key].despesasPagas - rr.value.valorPago) * -1
        
        
        imprimir "Grupo de Natureza com Diferença : ${rr.key} \nAbaixo os totalizadores:"
        ln.each{ el -> 
          imprimir "${el.key} >> ${JSON.escrever(el.value)}"
        }
        imprimir ">> Valor atalizar essa diferença no arredondamento para a seguinte mascara do SIOPE:"
        def query = mapaDespesas.findAll{ next -> next.key.numeroNatureza.take(2) == rr.key }
        def reg = null
        if(ln.dotacao.diff){
          reg = query.find{ next -> next?.value?.dotacaoAtualizada?:0 > 0 } 
          imprimir reg.key.numeroNatureza
          imprimir "dotacaoAtualizada: ${reg.value.dotacaoAtualizada} (antes)"
          mapaDespesas[reg.key].put('dotacaoAtualizada', Numeros.arredonda((mapaDespesas[reg.key].dotacaoAtualizada + atualizaDotacao),2))
          imprimir "dotacaoAtualizada: ${mapaDespesas[reg.key].dotacaoAtualizada} (depois)"
          
        }
        if(ln.empenhado.diff){
          reg = (reg?.value?.despesasEmpenhadas?:0 > 0) ? reg : query.find{ next -> next?.value?.despesasEmpenhadas?:0 > 0 } 
          imprimir reg.key.numeroNatureza
          imprimir "despesasEmpenhadas: ${reg.value.despesasEmpenhadas} (antes)"
          mapaDespesas[reg.key].put('despesasEmpenhadas', Numeros.arredonda((mapaDespesas[reg.key].despesasEmpenhadas + atualizaEmpenhado),2))
          imprimir "despesasEmpenhadas: ${mapaDespesas[reg.key].despesasEmpenhadas} (depois)"
        }
        if(ln.liquidado.diff){
          reg = (reg?.value?.despesasLiquidadas?:0 > 0) ? reg : query.find{ next -> next?.value?.despesasLiquidadas?:0 > 0 } 
          imprimir reg.key.numeroNatureza
          imprimir "despesasLiquidadas: ${reg.value.despesasLiquidadas} (antes)"
          mapaDespesas[reg.key].put('despesasLiquidadas', Numeros.arredonda((mapaDespesas[reg.key].despesasLiquidadas + atualizaLiquidado),2))
          imprimir "despesasLiquidadas: ${mapaDespesas[reg.key].despesasLiquidadas} (depois)"
          
        }
        if(ln.pago.diff){
          reg = (reg?.value?.despesasPagas?:0 > 0) ? reg : query.find{ next -> next?.value?.despesasPagas?:0 > 0 } 
          imprimir reg.key.numeroNatureza
          imprimir "despesasPagas: ${reg.value.despesasPagas} (antes)"
          mapaDespesas[reg.key].put('despesasPagas', Numeros.arredonda((mapaDespesas[reg.key].despesasPagas + atualizaPago),2))
          imprimir "despesasPagas: ${mapaDespesas[reg.key].despesasPagas} (depois)"
        }
        
        // imprimir " ** ANTES - ${reg.key.numeroNatureza}"
        // reg.value.each{el -> 
        //   imprimir " ** ${el.key}:${el.value}"
        // }
        // mapaDespesas[reg.key] << [
        //   dotacaoAtualizada: Numeros.arredonda((mapaDespesas[reg.key].dotacaoAtualizada + atualizaDotacao),2),
        //   despesasEmpenhadas: Numeros.arredonda((mapaDespesas[reg.key].despesasEmpenhadas + atualizaEmpenhado),2),
        //   despesasLiquidadas: Numeros.arredonda((mapaDespesas[reg.key].despesasLiquidadas + atualizaLiquidado),2),
        //   despesasPagas: Numeros.arredonda((mapaDespesas[reg.key].despesasPagas + atualizaPago),2) 
        // ]
        // imprimir " ** DEPOIS - ${reg.key.numeroNatureza}"
        // reg.value.each{el -> 
        //   imprimir " ** ${el.key}:${el.value}"
        // }
        imprimir "*************************************************"
      }
    }
    
    // mm.findAll{it.natureza.take(2) == "44"}.each{
    //   imprimir it.values()
    // }
    // agrupadoESomado.each{imprimir "${it}" }
    
    // Percorre os dados gerados e adiciona-os ao CSV
    mapaDespesas.sort{ it.key.planilha }.each{ k, v ->
      if(v.dotacaoAtualizada != 0 || v.despesasEmpenhadas != 0 || v.despesasLiquidadas != 0 || v.despesasPagas != 0 /*|| v.despOrcadaAnoSeguinte != 0*/){
        escreverCSV(
          k.instituicao,
          k.planilha,
          k.numeroNatureza,
          v.descNatureza,
          [
            Numeros.arredonda(v.dotacaoAtualizada,2), 
            Numeros.arredonda(v.despesasEmpenhadas,2),
            Numeros.arredonda(v.despesasLiquidadas,2),
            Numeros.arredonda(v.despesasPagas,2)
          ]);
      }
    }
    
    // Adiciona os erros de tradução de natureza ao log de forma simplificada
    mapaErroTradNatureza.each { k, v ->
      escreverLog([
        "ERRO",
        "Traduzir Natureza",
        "Não foi encontrada uma tradução DE-PARA para a natureza $k.numeroNatureza - ${k.descNatureza.replace('–','-').replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-' )}"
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
      imprimir "Total geral: ${escreveNumero(totalEmpenhado)}"
      imprimir "****************************************************************"
      imprimir "          TOTALIZADORES POR SUBFUNCAO            "
      imprimir "****************************************************************"
      totalEmpenhado = 0.00
      newMapTotalDespSegundaCamada.each{k,v -> 
        totalEmpenhado += v.valorEmpenhado
        imprimir "$k -> ${escreveNumero(v.valorEmpenhado)}"
      }
      imprimir "****************************************************************"
      imprimir "Total geral: ${escreveNumero(totalEmpenhado)}"
      imprimir "****************************************************************"
    }
  } // fim da closure que gera os dados para o SIOPE;
  
  if(GERAR_RECEITA){
    buscaBalanceteReceita();
  }
  
  if(GERAR_DESPESA){
    buscaBalanceteDespesa();
  }
  
  // gerando log's para despesa 
  if(LOG_REGISTROS){
    Resultado.arquivo(arqReg)
  }
  
  /*
* DADOS DOS PROFISSIONAIS DO MAGISTÉRIO
*/
  if(GERA_REMUNERACAO){
    
    def mapaRemuneracao = [:]
    def listIdEmpenho = []
    // def listIdFuncionario = []
    // Gera a vigência do filtro do bimestre
    dataInicio = Datas.data(parametroExercicio,(parametroPeriodo * 2 - 1),1);
    mesInicial = parametroPeriodo * 2 - 1
    mesFinal = parametroPeriodo * 2
    se(parametroPeriodo != 6) {
      dataFim = Datas.data(parametroExercicio,(parametroPeriodo * 2 + 1),1);
    } senao {
      dataFim = Datas.data((parametroExercicio + 1),1,1);
    }
    dataFim = dataFim.format("yyyy-MM-dd")
    dataInicio = dataInicio.format("yyyy-MM-dd")
    // Identifica os empenhos brutos dos funcionários 
    criteriosRemuneracao = "empenho.exercicio.ano = $parametroExercicio and empenho.estadoCadastro.prontoOuEmConversao = true and empenho.data >= $dataInicio and empenho.data < $dataFim and empenho.despesa.funcao.numero = 12"
    camposRemuneracao = "empenho(id,data,marcadores,exercicio(ano),despesa(marcadores,subfuncao(numero)),recursoVinculo(recurso(numero,marcadores)))," +
      "id, valor, funcionario(matricula,cpf,nome,id),empenho.numeroCadastro.numero,empenho.recursoVinculoDetalhamento.recurso.numero, empenho.natureza.numero"
    
    movimentacaoRemuneracao = Dados.contabilidade.v1.funcionarioEmpenhoContabil.lista(criterio: criteriosRemuneracao,
                                                                                      campos: camposRemuneracao,
                                                                                      ordenacao: "empenho.data");
    for(mR in movimentacaoRemuneracao){
      //   listIdFuncionario.add(mR.funcionario.id)
      listIdEmpenho.add(mR.empenho.id)
      
      if(mR.empenho.natureza.numero.take(2) != "31") { continue }
      
      valorSalario = 0.00
      pago60Fundeb = 0.00
      pago40Fundeb = 0.00
      pagoOutros = 0.00
      pago60FundebDesconto = 0.00
      pago40FundebDesconto = 0.00
      pagoOutrosDesconto = 0.00
      matricula = mR.funcionario.matricula
      cpf = mR.funcionario.cpf
      nome = mR.funcionario.nome
      mes = Datas.mes(mR.empenho.data).toString()
      exercicio = mR.empenho.exercicio.ano.toString()
      valorSalario = ""
      local = ""
      descricaoLocal = ""
      cargaHoraria = ""
      tipo = ""
      descricaoTipo = ""
      categoria = ""
      descricaoCategoria = ""
      situacao = ""
      descricaoSituacao = ""
      descricaoSegmentoAtuacao = ""
      ehValido = false
      idEmpenho = mR.empenho.id
      nroEmpenho = mR.empenho.numeroCadastro.numero
      
      if(uf in ["SP","AM"] == false){
        marcador = getMarcador(uf,(mR?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?:mR.empenho.recursoVinculo.recurso.numero));
      }else{
        marcador = mR.empenho.marcadores?: mR.empenho.recursoVinculo.recurso.marcadores?: mR.empenho.despesa.marcadores?:"";
      }
      
      if(marcador.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao()){
        pago60Fundeb = mR.valor
      }else if(marcador.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB Complementação VAAR/).encontrouPadrao()){
        pago40Fundeb = mR.valor
      }else{
        pagoOutros = mR.valor
      }
      
      ehPago = Dados.contabilidade.v1.pagamentosEmpenhos.busca(criterio: "empenho.id = $idEmpenho and exercicio.ano in ${(mes == "12" ? "($parametroExercicio,${parametroExercicio + 1})" : "($parametroExercicio)")}",
                                                               campos: "id", primeiro: true).id;
      if(ehPago){ ehPago = true} else {ehPago = false}
      
      //Segmento Atuação (Coluna Nova 2021)
      marcadorEmpenho = mR.empenho.marcadores
      subfuncao = mR.empenho.despesa.subfuncao.numero
      switch(subfuncao) {
        case 365:
        if(marcadorEmpenho.expressao(~/MDE: Pré-escola/).encontrouPadrao()){
          codigoSegmentoAtuacao = 2;
          descricaoSegmentoAtuacao = "Pre-escola";
        }else{
          codigoSegmentoAtuacao = 1;
          descricaoSegmentoAtuacao = "Creche";
        }
        break
        case 361:
        codigoSegmentoAtuacao = 3;
        descricaoSegmentoAtuacao = "Fundamental 1";
        break
        case 362:
        codigoSegmentoAtuacao = 5;
        descricaoSegmentoAtuacao = "Medio";
        break
        case 363:
        codigoSegmentoAtuacao = 6;
        descricaoSegmentoAtuacao = "Profissional";
        break
        default:
          codigoSegmentoAtuacao = 7;
        descricaoSegmentoAtuacao = "Administrativo";
        break
      }
      
      grupo = [
        exercicio: exercicio,
        mes: mes,
        matricula: matricula,
        cpf: cpf,
        idEmpenho: idEmpenho
      ];
      
      if(mapaRemuneracao[grupo]) {
        mapaRemuneracao[grupo] = [
          pago60Fundeb: mapaRemuneracao[grupo].pago60Fundeb + pago60Fundeb,
          pago40Fundeb: mapaRemuneracao[grupo].pago40Fundeb + pago40Fundeb,
          pagoOutros: mapaRemuneracao[grupo].pagoOutros + pagoOutros,
          ehValido:ehValido,
          ehPago: ehPago
        ];
      }else{
        mapaRemuneracao[grupo] = [
          exercicio: exercicio,
          mes: mes,
          matricula: matricula,
          cpf: cpf,
          nome: nome,
          idEmpenho: idEmpenho,
          local: local,
          descricaoLocal: descricaoLocal,
          cargaHoraria: cargaHoraria,
          tipo: tipo,
          descricaoTipo: descricaoTipo,
          categoria: categoria,
          descricaoCategoria: descricaoCategoria,
          situacao: situacao,
          descricaoSituacao: descricaoSituacao,
          valorSalario: valorSalario,
          pago60Fundeb: pago60Fundeb,
          pago40Fundeb: pago40Fundeb,
          pagoOutros: pagoOutros,
          pago60FundebDesconto: pago60FundebDesconto,
          pago40FundebDesconto: pago40FundebDesconto,
          pagoOutrosDesconto: pagoOutrosDesconto,
          ehValido: ehValido,
          ehPago: ehPago,
          subFuncaodescricaoSegmentoAtuacao: descricaoSegmentoAtuacao,
          subFuncaocodigoSegmentoAtuacao: codigoSegmentoAtuacao,
          numeroEmpenho: nroEmpenho
        ];
      }
    }
    
    criteriosRemuneracaoLiq = "liquidacao.exercicio.ano = $parametroExercicio and empenho.estadoCadastro.prontoOuEmConversao = true and liquidacao.data >= $dataInicio and liquidacao.data < $dataFim and empenho.despesa.funcao.numero = 12"
    camposRemuneracaoLiq = "liquidacao(id,exercicio.ano,data,valor,empenho(recursoVinculoDetalhamento.recurso.numero,numeroCadastro.numero,id,data,marcadores,exercicio(ano),despesa(marcadores,subfuncao(numero)),recursoVinculo(recurso(numero,marcadores)))),id,valor,funcionario(matricula,cpf,nome,id), liquidacao.empenho.natureza.numero"
    
    movimentacaoRemuneracaoLiq = Dados.contabilidade.v1.funcionarioLiquidacaoContabil.busca(criterio: criteriosRemuneracaoLiq,
                                                                                            campos: camposRemuneracaoLiq,
                                                                                            ordenacao: "liquidacao.data");
    for(mR in movimentacaoRemuneracaoLiq){
      //   listIdFuncionario.add(mR.funcionario.id)
      listIdEmpenho.add(mR.liquidacao.empenho.id)
      
      if(mR.liquidacao.empenho.natureza.numero.take(2) != "31") { continue }
      
      valorSalario = 0.00
      pago60Fundeb = 0.00
      pago40Fundeb = 0.00
      pagoOutros = 0.00
      pago60FundebDesconto = 0.00
      pago40FundebDesconto = 0.00
      pagoOutrosDesconto = 0.00
      matricula = mR.funcionario.matricula
      cpf = mR.funcionario.cpf
      nome = mR.funcionario.nome
      mes = Datas.mes(mR.liquidacao.data).toString()
      exercicio = mR.liquidacao.exercicio.ano.toString()
      valorSalario = ""
      local = ""
      descricaoLocal = ""
      cargaHoraria = ""
      tipo = ""
      descricaoTipo = ""
      categoria = ""
      descricaoCategoria = ""
      situacao = ""
      descricaoSituacao = ""
      descricaoSegmentoAtuacao = ""
      ehValido = false
      idEmpenho = mR.liquidacao.empenho.id
      nroEmpenho = mR.liquidacao.empenho.numeroCadastro.numero
      
      if(uf in ["SP","AM"] == false){
        marcador = getMarcador(uf,(mR?.liquidacao?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?:mR.liquidacao.empenho.recursoVinculo.recurso.numero));
      }else{
        marcador = mR.liquidacao.empenho.marcadores?: mR.liquidacao.empenho.recursoVinculo.recurso.marcadores?: mR.liquidacao.empenho.despesa.marcadores?:"";
      }
      
      if(marcador.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao()){
        pago60Fundeb = mR.valor
      }else if(marcador.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB Complementação VAAR/).encontrouPadrao()){
        pago40Fundeb = mR.valor
      }else{
        pagoOutros = mR.valor
      }
      
      ehPago = Dados.contabilidade.v1.pagamentosEmpenhos.busca(criterio: "empenho.id = $idEmpenho and exercicio.ano in ${(mes == "12" ? "($parametroExercicio,${parametroExercicio + 1})" : "($parametroExercicio)")}",
                                                               campos: "id", primeiro: true).id;
      if(ehPago){ ehPago = true} else {ehPago = false}
      
      //Segmento Atuação (Coluna Nova 2021)
      marcadorEmpenho = mR.liquidacao.empenho.marcadores
      subfuncao = mR.liquidacao.empenho.despesa.subfuncao.numero
      switch(subfuncao) {
        case 365:
        if(marcadorEmpenho.expressao(~/MDE: Pré-escola/).encontrouPadrao()){
          codigoSegmentoAtuacao = 2;
          descricaoSegmentoAtuacao = "Pre-escola";
        }else{
          codigoSegmentoAtuacao = 1;
          descricaoSegmentoAtuacao = "Creche";
        }
        break
        case 361:
        codigoSegmentoAtuacao = 3;
        descricaoSegmentoAtuacao = "Fundamental 1";
        break
        case 362:
        codigoSegmentoAtuacao = 5;
        descricaoSegmentoAtuacao = "Medio";
        break
        case 363:
        codigoSegmentoAtuacao = 6;
        descricaoSegmentoAtuacao = "Profissional";
        break
        default:
          codigoSegmentoAtuacao = 7;
        descricaoSegmentoAtuacao = "Administrativo";
        break
      }
      
      grupo = [
        exercicio: exercicio,
        mes: mes,
        matricula: matricula,
        cpf: cpf,
        idEmpenho: idEmpenho
      ];
      
      if(mapaRemuneracao[grupo]) {
        mapaRemuneracao[grupo] = [
          pago60Fundeb: mapaRemuneracao[grupo].pago60Fundeb + pago60Fundeb,
          pago40Fundeb: mapaRemuneracao[grupo].pago40Fundeb + pago40Fundeb,
          pagoOutros: mapaRemuneracao[grupo].pagoOutros + pagoOutros,
          ehValido:ehValido,
          ehPago: ehPago
        ];
      }else{
        mapaRemuneracao[grupo] = [
          exercicio: exercicio,
          mes: mes,
          matricula: matricula,
          cpf: cpf,
          nome: nome,
          idEmpenho: idEmpenho,
          local: local,
          descricaoLocal: descricaoLocal,
          cargaHoraria: cargaHoraria,
          tipo: tipo,
          descricaoTipo: descricaoTipo,
          categoria: categoria,
          descricaoCategoria: descricaoCategoria,
          situacao: situacao,
          descricaoSituacao: descricaoSituacao,
          valorSalario: valorSalario,
          pago60Fundeb: pago60Fundeb,
          pago40Fundeb: pago40Fundeb,
          pagoOutros: pagoOutros,
          pago60FundebDesconto: pago60FundebDesconto,
          pago40FundebDesconto: pago40FundebDesconto,
          pagoOutrosDesconto: pagoOutrosDesconto,
          ehValido: ehValido,
          ehPago: ehPago,
          subFuncaodescricaoSegmentoAtuacao: descricaoSegmentoAtuacao,
          subFuncaocodigoSegmentoAtuacao: codigoSegmentoAtuacao,
          numeroEmpenho: nroEmpenho
        ];
      }
    }
    
    // Identifica os descontos dos funcionários
    if(listIdEmpenho.size() > 0){
      for(pagina in listIdEmpenho.collate(200)){
        //Retenções empenhos
        camposDescontos = "retencaoEmpenho(empenho(id, exercicio(ano))), funcionario(matricula, cpf, nome), valor, " +
          "retencaoEmpenho.empenho.despesa.funcao.numero, retencaoEmpenho.empenho.data,retencaoEmpenho.empenho.recursoVinculo.recurso.numero,retencaoEmpenho.empenho.recursoVinculoDetalhamento.recurso.numero," +
          "retencaoEmpenho.empenho.marcadores,retencaoEmpenho.empenho.numeroCadastro.numero,retencaoEmpenho.empenho.despesa.marcadores,retencaoEmpenho.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado, retencaoEmpenho.empenho.natureza.numero"
        movimentacaoDescontos = Dados.contabilidade.v1.funcionarioRetencaoContabil.lista(campos: camposDescontos,
                                                                                         ordenacao: "id",
                                                                                         criterio: "retencaoEmpenho.empenho.id in (${pagina.join(',')})");
        for(mD in movimentacaoDescontos){
          pago60FundebDesconto = 0.00
          pago40FundebDesconto = 0.00
          pagoOutrosDesconto = 0.00
          
          if(mD.retencaoEmpenho.empenho.natureza.numero.take(2) != "31") { continue }
          if(!(mD.retencaoEmpenho.empenho.data.format("yyyy-MM-dd") >= dataInicio && mD.retencaoEmpenho.empenho.data.format("yyyy-MM-dd") < dataFim && mD.retencaoEmpenho.empenho.despesa.funcao.numero == 12 && mD.retencaoEmpenho.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado != true)) { continue; }
          
          exercicio = parametroExercicio.toString()
          mes = Datas.mes(mD.retencaoEmpenho.empenho.data).toString()
          matricula = mD.funcionario.matricula
          cpf = mD.funcionario.cpf
          nome = mD.funcionario.nome
          idEmpenho = mD.retencaoEmpenho.empenho.id
          nroEmpenho = mD.retencaoEmpenho.empenho.numeroCadastro.numero
          
          if(uf in ["SP","AM"] == false){
            marcador = getMarcador(uf,(mD?.retencaoEmpenho?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?:mD.retencaoEmpenho.empenho.recursoVinculo.recurso.numero));
          }else{
            marcador = mD.retencaoEmpenho.empenho.marcadores ? mD.retencaoEmpenho.empenho.recursoVinculo.recurso.marcadores : mD.retencaoEmpenho.empenho.despesa.marcadores ?:""
          }
          
          if(marcador.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao()){
            pago60FundebDesconto = mD.valor
          }else if(marcador.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB Complementação VAAR/).encontrouPadrao()){
            pago40FundebDesconto = mD.valor
          }else{
            pagoOutrosDesconto = mD.valor
          }
          
          grupo = [
            exercicio: exercicio,
            mes: mes,
            matricula: matricula,
            cpf: cpf,
            idEmpenho: idEmpenho
          ];
          
          if(mapaRemuneracao[grupo]) {
            mapaRemuneracao[grupo] << [
              pago60FundebDesconto: mapaRemuneracao[grupo].pago60FundebDesconto + pago60FundebDesconto,
              pago40FundebDesconto: mapaRemuneracao[grupo].pago40FundebDesconto + pago40FundebDesconto,
              pagoOutrosDesconto: mapaRemuneracao[grupo].pagoOutrosDesconto + pagoOutrosDesconto
            ];
          }
        }
        
        //Retenções liquidações
        camposDescontosLiq = "retencaoLiquidacao(retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado,liquidacao(id, data, empenho(id, despesa(funcao(numero), marcadores), recursoVinculo(recurso(numero)), recursoVinculoDetalhamento(recurso(numero)), marcadores, numeroCadastro(numero)))), funcionario(matricula, cpf, nome), valor, retencaoLiquidacao.liquidacao.empenho.natureza.numero"
        movimentacaoDescontosLiq = Dados.contabilidade.v1.funcionarioRetencaoLiquidacaoContabil.lista(campos: camposDescontosLiq,
                                                                                                      ordenacao: "id",
                                                                                                      criterio: "retencaoLiquidacao.empenho.id in (${pagina.join(',')})");
        for(mD in movimentacaoDescontosLiq){
          pago60FundebDesconto = 0.00
          pago40FundebDesconto = 0.00
          pagoOutrosDesconto = 0.00
          
          if(mD.retencaoLiquidacao.liquidacao.empenho.natureza.numero.take(2) != "31") { continue }
          if(!(mD.retencaoLiquidacao.liquidacao.data.format("yyyy-MM-dd") >= dataInicio && mD.retencaoLiquidacao.liquidacao.data.format("yyyy-MM-dd") < dataFim && mD.retencaoLiquidacao.liquidacao.empenho.despesa.funcao.numero == 12 && mD.retencaoLiquidacao.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado != true)) { continue; }
          
          exercicio = parametroExercicio.toString()
          mes = Datas.mes(mD.retencaoLiquidacao.liquidacao.data).toString()
          matricula = mD.funcionario.matricula
          cpf = mD.funcionario.cpf
          nome = mD.funcionario.nome
          idEmpenho = mD.retencaoLiquidacao.liquidacao.empenho.id
          nroEmpenho = mD.retencaoLiquidacao.liquidacao.empenho.numeroCadastro.numero
          
          if(uf in ["SP","AM"] == false){
            marcador = getMarcador(uf,(mD?.retencaoLiquidacao?.liquidacao?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?:mD.retencaoLiquidacao.liquidacao.empenho.recursoVinculo.recurso.numero));
          }else{
            marcador = mD.retencaoLiquidacao.liquidacao.empenho.marcadores ? mD.retencaoLiquidacao.liquidacao.empenho.recursoVinculo.recurso.marcadores : mD.retencaoLiquidacao.liquidacao.empenho.despesa.marcadores ?:"" 
          }
          
          if(marcador.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao()){
            pago60FundebDesconto = mD.valor
          }else if(marcador.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB Complementação VAAR/).encontrouPadrao()){
            pago40FundebDesconto = mD.valor
          }else{
            pagoOutrosDesconto = mD.valor
          }
          
          grupo = [
            exercicio: exercicio,
            mes: mes,
            matricula: matricula,
            cpf: cpf,
            idEmpenho: idEmpenho
          ];
          
          if(mapaRemuneracao[grupo]) {
            mapaRemuneracao[grupo] << [
              pago60FundebDesconto: mapaRemuneracao[grupo].pago60FundebDesconto + pago60FundebDesconto,
              pago40FundebDesconto: mapaRemuneracao[grupo].pago40FundebDesconto + pago40FundebDesconto,
              pagoOutrosDesconto: mapaRemuneracao[grupo].pagoOutrosDesconto + pagoOutrosDesconto
            ];
          }
        }
        
        //Retenções pagamentos
        camposDescontosPag = "retencaoPagamento(retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado,pagamento(id, data, empenho(id, despesa(funcao(numero), marcadores), recursoVinculo(recurso(numero)), recursoVinculoDetalhamento(recurso(numero)), marcadores, numeroCadastro(numero)))), funcionario(matricula, cpf, nome), valor, retencaoPagamento.pagamento.empenho.natureza.numero"
        movimentacaoDescontosPag = Dados.contabilidade.v1.funcionarioRetencaoPagamentoContabil.lista(campos: camposDescontosPag,
                                                                                                     ordenacao: "id",
                                                                                                     criterio: "retencaoPagamento.empenho.id in (${pagina.join(',')})");
        for(mD in movimentacaoDescontosPag){
          pago60FundebDesconto = 0.00
          pago40FundebDesconto = 0.00
          pagoOutrosDesconto = 0.00
          
          if(mD.retencaoPagamento.pagamento.empenho.natureza.numero.take(2) != "31") { continue }
          if(!(mD.retencaoPagamento.pagamento.data.format("yyyy-MM-dd") >= dataInicio && mD.retencaoPagamento.pagamento.data.format("yyyy-MM-dd") < dataFim && mD.retencaoPagamento.pagamento.empenho.despesa.funcao.numero == 12 && mD.retencaoPagamento.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado != true)) { continue; } 
          
          exercicio = parametroExercicio.toString()
          mes = Datas.mes(mD.retencaoPagamento.pagamento.data).toString()
          matricula = mD.funcionario.matricula
          cpf = mD.funcionario.cpf
          nome = mD.funcionario.nome
          idEmpenho = mD.retencaoPagamento.pagamento.empenho.id
          nroEmpenho = mD.retencaoPagamento.pagamento.empenho.numeroCadastro.numero
          
          if(uf in ["SP","AM"] == false){
            marcador = getMarcador(uf,(mD?.retencaoPagamento?.pagamento?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?:mD.retencaoPagamento.pagamento.empenho.recursoVinculo.recurso.numero));
          }else{
            marcador = mD.retencaoPagamento.pagamento.empenho.marcadores ? mD.retencaoPagamento.pagamento.empenho.recursoVinculo.recurso.marcadores : mD.retencaoPagamento.pagamento.empenho.despesa.marcadores ?:"" 
          }
          
          if(marcador.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao()){
            pago60FundebDesconto = mD.valor
          }else if(marcador.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() || marcador.expressao(~/MDE: FUNDEB Complementação VAAR/).encontrouPadrao()){
            pago40FundebDesconto = mD.valor
          }else{
            pagoOutrosDesconto = mD.valor
          }
          
          grupo = [
            exercicio: exercicio,
            mes: mes,
            matricula: matricula,
            cpf: cpf,
            idEmpenho: idEmpenho
          ];
          
          if(mapaRemuneracao[grupo]) {
            mapaRemuneracao[grupo] << [
              pago60FundebDesconto: mapaRemuneracao[grupo].pago60FundebDesconto + pago60FundebDesconto,
              pago40FundebDesconto: mapaRemuneracao[grupo].pago40FundebDesconto + pago40FundebDesconto,
              pagoOutrosDesconto: mapaRemuneracao[grupo].pagoOutrosDesconto + pagoOutrosDesconto
            ];
          }
        }
      }
    }
    
    // Unifica os empenhos e os descontos
    def mapaFuncionario = [:]
    for(mT in mapaRemuneracao){
      if(mT.value.ehPago) {
        grupo = [
          exercicio: mT.key.exercicio,
          mes: mT.key.mes,
          matricula: mT.key.matricula,
          cpf: mT.key.cpf,
        ];
        
        if(mapaFuncionario[grupo]) {
          mapaFuncionario[grupo] = [
            nome : mT.value.nome,
            pago60Fundeb: mapaFuncionario[grupo].pago60Fundeb + mT.value.pago60Fundeb,
            pago40Fundeb: mapaFuncionario[grupo].pago40Fundeb + mT.value.pago40Fundeb,
            pagoOutros: mapaFuncionario[grupo].pagoOutros + mT.value.pagoOutros,
            pago60FundebDesconto: mapaFuncionario[grupo].pago60FundebDesconto + mT.value.pago60FundebDesconto,
            pago40FundebDesconto: mapaFuncionario[grupo].pago40FundebDesconto + mT.value.pago40FundebDesconto,
            pagoOutrosDesconto: mapaFuncionario[grupo].pagoOutrosDesconto + mT.value.pagoOutrosDesconto,
            ehValido:mT.value.ehValido,
            numeroEmpenho: mapaFuncionario[grupo].numeroEmpenho + "," + mT.value.numeroEmpenho
          ];
        }else{
          mapaFuncionario[grupo] = [
            pago60Fundeb: mT.value.pago60Fundeb,
            pago40Fundeb: mT.value.pago40Fundeb,
            pagoOutros: mT.value.pagoOutros,
            pago60FundebDesconto: mT.value.pago60FundebDesconto,
            pago40FundebDesconto: mT.value.pago40FundebDesconto,
            pagoOutrosDesconto: mT.value.pagoOutrosDesconto,
            ehValido:mT.value.ehValido,
            numeroEmpenho: mT.value.numeroEmpenho
          ];
        }
        
      }else{
        g = [tipo: "AVISO", erro: "O empenho número ${mT.value.numeroEmpenho}, vinculado ao funcionário ${mT.key.nome}(${mT.key.cpf}), ou não possui pagamento ou foi retido em sua totalidade no mês "+ mT.key.mes, nome:"", id:"" ];
        mapaErroFuncionarios[g] = [];
        continue
      }
    }
    // Adicionando os dados complementares dos funcionarios
    for(i in mesInicial..mesFinal){
      
      ehFuncionarioFolhaSiope2021 = Dados.contabilidade.v1.funcionarioFolhaSiope2021.busca(campos: "cpf", parametros: ["exercicio": parametroExercicio,"mes": i], primeiro: true).cpf?:null;
      
      // @CON-53778: ADICIONA CONDICAO PARA FONTE DE 2021
      if(ehFuncionarioFolhaSiope2021){
        
        fonteFuncionario = Dados.contabilidade.v1.funcionarioFolhaSiope2021;
        
        camposFuncionario = "cpf, nome, matricula, exercicioReferencia, mesReferencia, cnpjEntidadeOrigem, nomeEntidadeOrigem, valor, cargaHorariaSemanal, tipoCategoria, "
        camposFuncionario += "descricaoTipoCategoria, codigoSituacaoProfissional, descricaoSituacaoProfissional, codigoCategoriaProfissional, descricaoCategoriaProfissional, "
        camposFuncionario += "codigoLocalExercicio, descricaoLocalExercicio, codigoSegmentoAtuacao, descricaoSegmentoAtuacao, professorNivelMedioSuperior, trabalhadorEducacaoDiplomaPedagogia, "
        camposFuncionario += "trabalhadorEducacaoDiplomaCursoTecnico, profissionalNotorioSaberEnsino, graduadoComplementacaoPedagogica, prestacaoServicoPsicologia, prestacaoServicoServicoSocial"
        
      }else{
        
        fonteFuncionario = Dados.contabilidade.v1.funcionarioFolhaSiope;
        
        camposFuncionario = "cpf, nome, matricula, exercicioReferencia, mesReferencia, cnpjEntidadeOrigem, nomeEntidadeOrigem, valor, cargaHorariaSemanal, tipoCategoria, "
        camposFuncionario += "descricaoTipoCategoria, codigoSituacaoProfissional, descricaoSituacaoProfissional, codigoCategoriaProfissional, descricaoCategoriaProfissional, "
        camposFuncionario += "codigoLocalExercicio, descricaoLocalExercicio, codigoSegmentoAtuacao, descricaoSegmentoAtuacao"
        
      }
      
      movimentacaoFuncionario = fonteFuncionario.busca(campos: camposFuncionario,
                                                       parametros:["exercicio":parametroExercicio,"mes":i]);
      
      if(movimentacaoFuncionario.size() > 0) {
        for(mF in movimentacaoFuncionario){
          exercicio = parametroExercicio.toString()
          mes = mF.mesReferencia.toString()
          matricula = mF.matricula?:""
          cpf = mF.cpf?:""
          nome = mF.nome?:""
          local = mF.codigoLocalExercicio?:""
          descricaoLocal = mF.descricaoLocalExercicio?:""
          cargaHoraria = mF.cargaHorariaSemanal?:""
          tipo = mF.tipoCategoria?:""
          descricaoTipo = mF.descricaoTipoCategoria?:""
          categoria = mF.codigoCategoriaProfissional?:""
          descricaoCategoria = mF.descricaoCategoriaProfissional?:""
          situacao = mF.codigoSituacaoProfissional?:""
          descricaoSituacao = mF.descricaoSituacaoProfissional?(mF.descricaoSituacaoProfissional.replaceAll(";","")):""
          valorSalario = Numeros.numero(mF.valor)?:0.00
          ehValido = true
          codigoSegmentoAtuacao = mF.codigoSegmentoAtuacao?:""
          descricaoSegmentoAtuacao = mF.descricaoSegmentoAtuacao?:""
          qp70outros = "N"
          qp30outros = "N"
          if(ehFuncionarioFolhaSiope2021) {
            qp1 = (mF?.professorNivelMedioSuperior == "true" ? "S" : "N");
            qp2 = (mF?.trabalhadorEducacaoDiplomaPedagogia == "true" ? "S" : "N");
            qp3 = (mF?.trabalhadorEducacaoDiplomaCursoTecnico == "true" ? "S" : "N");
            qp4 = (mF?.profissionalNotorioSaberEnsino == "true" ? "S" : "N");
            qp5 = (mF?.graduadoComplementacaoPedagogica == "true" ? "S" : "N");
            qp70outros = "N";
            qp6 = (mF?.prestacaoServicoPsicologia == "true" ? "S" : "N");
            qp7 = (mF?.prestacaoServicoServicoSocial == "true" ? "S" : "N");
            qp30outros = "N";
            
            //Com a inclusão do tipo 'Outros' esta regra deixa de existir
            //if(qp1 == "N" && qp2 == "N" && qp3 == "N" && qp4 == "N" && qp5== "N" && qp6 == "N" && qp7 == "N") {
            // qp3 = "S";
            // }
            
            // }else{
            // qp1 = "N";
            // qp2 = "N";
            // qp3 = "S";
            // qp4 = "N";
            // qp5 = "N";
            // qp6 = "N";
            // qp7 = "N";
            // qp70outros = "N"
            // qp30outros = "N"
          }
          
          if((parametroExercicio == 2021 && mes == '12') || parametroExercicio > 2021){
            if(qp1 == "N" && qp2 == "N" && qp3 == "N" && qp4 == "N" && qp5 == "N"){
              qp70outros = "S";
            }
            
            if(qp6 == "N" && qp7 == "N"){
              qp30outros = "S";
            }
          }
          
          grupo = [
            exercicio: exercicio,
            mes: mes,
            matricula: matricula,
            cpf: cpf,
            // nome: nome
          ];
          
          if(mapaFuncionario[grupo]){
            mapaFuncionario[grupo] << [nome : nome , 
                                       matricula: matricula,
                                       local: local,
                                       descricaoLocal: descricaoLocal,
                                       cargaHoraria: cargaHoraria,
                                       tipo: tipo,
                                       descricaoTipo: descricaoTipo,
                                       categoria: categoria,
                                       descricaoCategoria: descricaoCategoria,
                                       situacao: situacao,
                                       descricaoSituacao: descricaoSituacao,
                                       valorSalario: valorSalario,
                                       ehValido: ehValido,
                                       descricaoSegmentoAtuacao: descricaoSegmentoAtuacao,
                                       codigoSegmentoAtuacao: codigoSegmentoAtuacao,
                                       qp1: qp1,
                                       qp2: qp2,
                                       qp3: qp3,
                                       qp4: qp4,
                                       qp5: qp5,
                                       qp70outros: qp70outros,
                                       qp6: qp6,
                                       qp7: qp7,
                                       qp30outros: qp30outros
                                      ]
          }else{
            // TODO: Item colocado aqui porque a folha havia implementado a matricula concatenada com o i_entidade do desktop dela.. coloquei para parar de dar problemas.
            // Retirar esse código aqui nas próximas replicações.. isso não será mais necessário.. porem agora ainda é pois precisamos que os clientes atualizem a folha e enviem os dados novamente
            // para o contábil, e isso pode demorar.
            newGrupo = [
              exercicio: exercicio,
              mes: mes,
              matricula: grupo.matricula.subTexto(1,grupo.matricula.tamanho()),
              cpf: cpf,
              // nome: nome
            ];
            if(mapaFuncionario[newGrupo]){
              mapaFuncionario[newGrupo] << [
                nome : nome,
                matricula: matricula,
                local: local,
                descricaoLocal: descricaoLocal,
                cargaHoraria: cargaHoraria,
                tipo: tipo,
                descricaoTipo: descricaoTipo,
                categoria: categoria,
                descricaoCategoria:descricaoCategoria,
                situacao:situacao,
                descricaoSituacao: descricaoSituacao,
                valorSalario: valorSalario,
                ehValido: ehValido,
                descricaoSegmentoAtuacao: descricaoSegmentoAtuacao,
                codigoSegmentoAtuacao: codigoSegmentoAtuacao,
                qp1: qp1,
                qp2: qp2,
                qp3: qp3,
                qp4: qp4,
                qp5: qp5,
                qp70outros: qp70outros,
                qp6: qp6,
                qp7: qp7,
                qp30outros: qp30outros
              ]
            }else{
              g = [tipo: "AVISO", erro: "No mês ${mes} o funcionário ${nome}(${cpf}) não possuiu empenhos vinculados a ele, ou possui empenhos que foram retidos totalmente, ou seus dados foram enviados com divergência nas informações complementares da folha. $grupo", nome:"", id:"" ];
              // g = [erro: "No mês $i não existem dados registrados na tabela de informações complementares do funcionário:", nome:nome, id:cpf ];
              mapaErroFuncionarios[g] = [];
            }
          }
        }
      }else{
        g = [tipo: "ERRO", erro: "No mês $i não existem dados registrados na tabela de informações complementares de nenhum funcionário", nome: "", id: ""];
        mapaErroFuncionarios[g] = [];
      }
    }
    
    // Adiciona os dados do mapa de erros no arquivo de forma simplificada (sem repetição)
    mapaErroFuncionarios.sort{ it.key.cpf }.each { k, v ->
      escreverLog([
        "${k.tipo}",
        "Funcionarios",
        "$k.erro " + k.nome + " - " + k.id
      ]);
    }
    
    // Escreve os valores deduzidos no .csv
    for(i in mesInicial..mesFinal){
      if(i == mesInicial) {
        descricaoMes = escreverMes(mesInicial)
        mes = mesInicial
        if(mes < 10){
          mes = 0 + mes.toString()
        }
      }else{
        descricaoMes = escreverMes(mesFinal)
        mes = mesFinal
        if(mes < 10){
          mes = 0 + mes.toString()
        }
      }
      tot = 0
      arquivoCSV.escrever("T;Dados Gerais \\ Remuneração dos Profissionais de Educação \\ "+ mes + " - " + descricaoMes)
      arquivoCSV.novaLinha();
      if(contextoExecucao.idDatabase == 79){
        mapaRemuneracaoPrimeiroMes = mapaFuncionario.findAll{ it -> it.key.mes == i.toString() && it.value.ehValido == true && (it.value.pago60Fundeb != 0.00 || it.value.pago40Fundeb != 0.00 || it.value.pagoOutros != 0.00) }
      }else{
        mapaRemuneracaoPrimeiroMes = mapaFuncionario.findAll{ it -> it.key.mes == i.toString() && it.value.ehValido == true && (it.value.pago60Fundeb != 0.00 || it.value.pago40Fundeb != 0.00) }
      }
      
      mapaRemuneracaoPrimeiroMes.sort{ it.key.cpf }.each{ k, v ->
        
        descricaoSegmentoAtuacao = v.descricaoSegmentoAtuacao.size() > 0 ? v.descricaoSegmentoAtuacao : v.subFuncaodescricaoSegmentoAtuacao;
        codigoSegmentoAtuacao    = v.codigoSegmentoAtuacao.size() > 0 ? String.format("%02d", v.codigoSegmentoAtuacao.toInteger()) : v.subFuncaocodigoSegmentoAtuacao;
        total = ((v.pago60Fundeb) + (v.pago40Fundeb) + (v.pagoOutros))
        escreverCSVProfissionais(
          k.exercicio,
          k.mes,
          k.cpf,
          k.matricula,
          v.nome,
          v.local.trim(),
          v.descricaoLocal,
          v.cargaHoraria,
          v.tipo,
          v.descricaoTipo,
          v.categoria,
          v.descricaoCategoria,
          v.situacao,
          v.descricaoSituacao,
          codigoSegmentoAtuacao,
          descricaoSegmentoAtuacao,
          v.valorSalario,
          v.pago60Fundeb,
          v.pago40Fundeb,
          v.pagoOutros,
          total,
          v.qp1,
          v.qp2,
          v.qp3,
          v.qp4,
          v.qp5,
          (v.pago60Fundeb == 0.00 ? "N" : v.qp70outros),
          v.qp6,
          v.qp7,
          (v.pago40Fundeb == 0.00 ? "N" : v.qp30outros)
        )
      }
    }
  }
  
  /*
* INFORMAÇÕES COMPLEMENTARES ANEXO 8
*/
  
  param = [
    exercicio: parametroExercicio,
    consolidado: "S",
    listaEntidade: listaEntidade,
    emissao: "B",
    periodo: parametroPeriodo,
    transfConsorcio: "N",
    ehPortalGestor: "N",
    codigoAssinatura: "0",
    mostraLog: "N",
    ratearDespesas: (uf != "PR" ? "S" : "N"),
    matriculasEducacaoInfantilCreche: matriculasEducacaoInfantilCreche,
    matriculasEducacaoInfantilPreEscola: matriculasEducacaoInfantilPreEscola, 
    matriculasEnsinoFundamental: matriculasEnsinoFundamental,
    matriculasEnsinoMedio: matriculasEnsinoMedio,
    matriculasEnsinoProfissional: matriculasEnsinoProfissional, 
    matriculasEnsinoSuperior: matriculasEnsinoSuperior,
    matriculasEducacaoJovensAdultos: matriculasEducacaoJovensAdultos,
    matriculasEducacaoEspecial: matriculasEducacaoEspecial
  ]
  
  if(GERA_LRF){
    if(AN8){
      // as linhas que possuem comentário, são linhas que o sistema do siope preenche automaticamente..
      informacoes = AN8.dadosAnexo8MDE(param);
      //imprimir "INFO AN8 >> " + informacoes
      
      percorrer(informacoes[""].listaSIOPE){f ->
        linha26 = f.linha26
        totalDespesasEdBasicaFundebRNPDisp = f.totalDespesasEdBasicaFundebRNPDisp //linha 12 coluna h
        valorDespesasVAAFFundebEmpenhadaRNPDisp = f.valorDespesasVAAFFundebEmpenhadaRNPDisp //linha 11.2 coluna h
        valorDespesasVAATFundebEmpenhadaRNPDisp = f.valorDespesasVAATFundebEmpenhadaRNPDisp //linha 11.3 coluna h
        valorDespesasImpostosTransfFundebRNPDisp = f.valorDespesasImpostosTransfFundebRNPDisp //linha 11.1 coluna h
        linha30_2_af = f.linha30_2_af
        linha30_1_af = f.linha30_1_af
        linha30_2_ae = f.linha30_2_ae
        linha30_1_ae = f.linha30_1_ae
        linha30_2_ad = f.linha30_2_ad
        linha30_1_ad = f.linha30_1_ad
        indicadorFundeb191AplicadoAte = f.indicadorFundeb191AplicadoAte //linha 19.1 coluna u
        indicadorFundeb191AplicadoApos = f.indicadorFundeb191AplicadoApos //linha 19.2
        disponibilidadeInicialFundeb = f.disponibilidadeInicialFundeb //linha 34 coluna a
        calculoDisponibilidadeSalarioEducacao = f.calculoDisponibilidadeSalarioEducacao //linha 37 coluna b
        valorAjustesPositivosFundeb = f.valorAjustesPositivosFundeb //linha 38 coluna a
        valorAjustesNegativosFundeb = f.valorAjustesNegativosFundeb //linha 39 coluna a
        valorAjustesPositivosEducacao = f.valorAjustesPositivosEducacao //linha 38 coluna b
        valorAjustesNegativosEducacao = f.valorAjustesNegativosEducacao //linha 39 coluna b
        valorReceitasImpostosRessarcimentoFundebAteBimestre = f.valorReceitasImpostosRessarcimentoFundebAteBimestre //linha 6.1.3 coluna b
        valorReceitasVAAFRessarcimentoFundebAteBimestre = f.valorReceitasVAAFRessarcimentoFundebAteBimestre //linha 6.2.3 coluna b 
        valorReceitasVAATRessarcimentoFundebAteBimestre = f.valorReceitasVAATRessarcimentoFundebAteBimestre //linha 6.3.3 coluna b 
        valorReceitasVAARRessarcimentoFundebAteBimestre = f.valorReceitasVAARRessarcimentoFundebAteBimestre //linha 6.4.3 coluna b 
        valorReceitasImpostosAplicacaoFundebAteBimestre = f.valorReceitasImpostosAplicacaoFundebAteBimestre //linha 6.1.2 coluna b
        valorReceitasVAAFAplicacaoFundebAteBimestre = f.valorReceitasVAAFAplicacaoFundebAteBimestre //linha 6.2.2 coluna b
        valorReceitasVAATAplicacaoFundebAteBimestre = f.valorReceitasVAATAplicacaoFundebAteBimestre //linha 6.3.2 coluna b
        valorReceitasVAARAplicacaoFundebAteBimestre = f.valorReceitasVAARAplicacaoFundebAteBimestre //linha 6.4.2 coluna b
        linha21_1_SIOPE = f.linha21_1_SIOPE
        linha4_2_2_SIOPE = f.linha4_2_2_SIOPE
        linha4_3_2_SIOPE = f.linha4_3_2_SIOPE
        linha4_4_2_SIOPE = f.linha4_4_2_SIOPE
        linha6_1_2_SIOPE = f.linha6_1_2_SIOPE
        linha6_2_2_SIOPE = f.linha6_2_2_SIOPE
        linha8_1_1_SIOPE = f.linha8_1_1_SIOPE
        linha8_1_2_SIOPE = f.linha8_1_2_SIOPE
        linha8_1_3_SIOPE = f.linha8_1_3_SIOPE
        linha8_1_3_1_SIOPE = f.linha8_1_3_1_SIOPE
        linha8_1_3_2_SIOPE = f.linha8_1_3_2_SIOPE
        linha8_2_1_SIOPE = f.linha8_2_1_SIOPE
        linha16_5_2_SIOPE = f.linha16_5_2_SIOPE
        linha16_5_3_SIOPE = f.linha16_5_3_SIOPE
        linha19_1_SIOPE = f.linha19_1_SIOPE
        linha19_6_SIOPE = f.linha19_6_SIOPE
        linha19_7_SIOPE = f.linha19_7_SIOPE
        linha19_8_SIOPE = f.linha19_8_SIOPE
        linha19_9_SIOPE = f.linha19_9_SIOPE
        linha19_10_SIOPE = f.linha19_10_SIOPE
        linha19_11_SIOPE = f.linha19_11_SIOPE
        linha19_14_SIOPE = f.linha19_14_SIOPE
        linha19_15_SIOPE = f.linha19_15_SIOPE
        linha19_16_SIOPE = f.linha19_16_SIOPE
        linha22_6_SIOPE = f.linha22_6_SIOPE
        linha22_7_SIOPE = f.linha22_7_SIOPE
        linha22_8_SIOPE = f.linha22_8_SIOPE
        linha22_9_SIOPE = f.linha22_9_SIOPE
        linha22_10_SIOPE = f.linha22_10_SIOPE
        linha22_11_SIOPE = f.linha22_11_SIOPE
        linha22_14_SIOPE = f.linha22_14_SIOPE
        linha22_15_SIOPE = f.linha22_15_SIOPE
        linha22_16_SIOPE = f.linha22_16_SIOPE
      }
      
      dadosComplementares = [
        //['V','1','663','1','Despesas Custeadas Com a Complementação do Fundeb No Exercício',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','1.1','Complementação - VAAF',indicadorFundeb15Empenhada.toString().replace('.',',')].join(';'),
        //['V','1','663','1.2','Complementação - VAAT',indicadorFundeb16Empenhada.toString().replace('.',',')].join(';'),
        //['V','1','663','1.3','Complementação - VAAR',0.00.toString().replace('.',',')].join(';'),
        //['V','1','663','2','Restos a Pag. Insc. No Exerc. Sem Disp. Financ. de Rec. de Imp. Vinc. ao Ensino',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','21','Restos a Pag. Não Processados Insc. No Exerc. Sem Disp. Financ. De Rec. De Imp. Vinc. Ao Ensino',linha26.toString().replace('.',',')].join(';'),
        ['V','1','663','22','Restos a Pag. Processados Insc. No Exerc. Sem Disp. Financ. De Rec. De Imp. Vinc. Ao Ensino',0.00.toString().replace('.',',')].join(';'),
        //['V','1','663','3','Restos a Pag. Insc. No Exerc. Sem Disp. Financeira de Recursos do Fundeb',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','3.1','Fundeb 70%',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','311','Fundeb - Impostos e Transferências',totalDespesasEdBasicaFundebRNPDisp.toString().replace('.',',')].join(';'),
        ['V','1','663','312','VAAF',valorDespesasVAAFFundebEmpenhadaRNPDisp.toString().replace('.',',')].join(';'),
        ['V','1','663','313','VAAT',valorDespesasVAATFundebEmpenhadaRNPDisp.toString().replace('.',',')].join(';'),
        //['V','1','663','3.2','Fundeb 30%',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','321','Fundeb - Impostos e Transferências',valorDespesasImpostosTransfFundebRNPDisp.toString().replace('.',',')].join(';'),
        ['V','1','663','322','VAAF',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','323','VAAT',0.00.toString().replace('.',',')].join(';'),
        //['V','1','663','4','Restos a Pagar de Despesas Com Manutenção e Desenvolvimento do Ensino',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','4.1','Saldo do Exercício Anterior','24092273,67'].join(';'),
        //['V','1','663','4.1.1','Fundeb',0.00.toString().replace('.',',')].join(';'),
        //['V','1','663','4.1.2','VAAF + VAAT',0.00.toString().replace('.',',')].join(';'),
        //['V','1','663','4.1.3','Recursos Próprios',0.00.toString().replace('.',',')].join(';'),
        //['V','1','663','4.2','Cancelado No Exercício',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','421','Fundeb',linha30_2_af.toString().replace('.',',')].join(';'),
        ['V','1','663','422','VAAF + VAAT',linha4_2_2_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','423','Recursos Próprios',linha30_1_af.toString().replace('.',',')].join(';'),
        //['V','1','663','4.3','Pagamento no Exercício',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','431','Fundeb',linha30_2_ae.toString().replace('.',',')].join(';'),
        ['V','1','663','432','VAAF + VAAT',linha4_3_2_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','433','Recursos Próprios',linha30_1_ae.toString().replace('.',',')].join(';'),
        //['V','1','663','4.4','Liquidado no Exercicio',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','441','Fundeb',linha30_2_ad.toString().replace('.',',')].join(';'),
        ['V','1','663','442','VAAF + VAAT',linha4_4_2_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','443','Recursos Próprios',linha30_1_ad.toString().replace('.',',')].join(';'),
        //['V','1','663','4.5','Saldo Final','24092273,67'].join(';'),
        //['V','1','663','4.5.1','FUNDEB',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','4.5.2','VAAF + VAAT',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','4.5.3','Recursos Próprios',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','5','Recursos recebidos do Fundeb, no Exercício Anterior, que não foram utilizados',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','5.1','Limite de Despesa Com Superávit (Até O Limite de 10%) - Item XXX(x) do RREO',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','5.2','Superávit Acima do Limite de 10% - Item XXX(x) do RREO',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','6','Despesas Custeadas com o Saldo exercicio anterior até o 1º quadrimestre do exercício',10.00.toString().replace('.',',')].join(';'),
        // ['V','1','663','6.1','Valor de superavit aplicado até o 1º quadrimestre',linha6_1_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','611','Fundeb - Impostos e Transferências',indicadorFundeb191AplicadoAte.toString().replace('.',',')].join(';'),
        ['V','1','663','612','VAAF + VAAT',linha6_1_2_SIOPE.toString().replace('.',',')].join(';'),
        // ['V','1','663','6.2','Valor aplicado após o 1º quadrimestre',linha6_2_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','621','Fundeb - Impostos e Transferências',indicadorFundeb191AplicadoApos.toString().replace('.',',')].join(';'),
        ['V','1','663','622','VAAF + VAAT',linha6_2_2_SIOPE.toString().replace('.',',')].join(';'),
        // ['V','1','663','6.3','Valor aplicado até o 1º quadrimestre (Até o limite)',indicadorFundeb23AplicadoLimite.toString().replace('.',',')].join(';'),
        ['V','1','663','631','Fundeb - Iimpostos e Transferência que integrará o limite constitucional',indicadorFundeb191AplicadoAte.toString().replace('.',',')].join(';'),
        ['V','1','663','632','VAAF + VAAT',linha6_1_2_SIOPE.toString().replace('.',',')].join(';'),
        //['V','1','663','8','Despesas Custeadas com o Superávit Financeiro, ACUMULADO ATÉ o Exercício Anterior, do Fundeb',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','8.1','Fundeb 70%',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','811','Fundeb - Impostos e Transferências',linha8_1_1_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','812','VAAF',linha8_1_2_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','813','VAAT',linha8_1_3_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','8131','VAAT - Educação Infantil',linha8_1_3_1_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','8132','VAAT - Ensino Fundamental',linha8_1_3_2_SIOPE.toString().replace('.',',')].join(';'),
        //['V','1','663','8.2','Fundeb 30%',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','821','Fundeb - Impostos e Transferênicas',linha8_2_1_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','822','VAAF',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','823','VAAT',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','8231','VAAT - Infantil - Desp. Corrente',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','8232','VAAT - Infantil - Desp. Capital',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','8233','VAAT - VAAT - Fundamental - Desp. Capital',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','8234','VAAT - Fundamental - Desp. Corrente',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','11','Saldo Financeiro do Fundeb Em 31 de Dezembro do Exercício Anterior',disponibilidadeInicialFundeb.toString().replace('.',',')].join(';'),      
        //['V','1','663','12','Ingresso de Recursos do Fundeb Até O Bimestre',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','13','Pagamentos do Fundeb Efetuados Até O Bimestre',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','16','Salário-Educação',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','16.1','Saldo Financeiro em 31 de Dezembro do Exercício Anterior',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','16.2','Ingresso de Recursos - Até O Bimestre',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','16.3','Rendimento da Aplicação Financeira de Recursos do Salário-Educação - Até o Bimestre',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','16.4','Pagamentos de Despesas - Até o Bimestre',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','16.5','Restos a Pagar Com Recursos do Salário Educação',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','16.5.1','Saldo de RP do Exercício Anterior',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','1652','Cancelamentos de RP - Exercício Atual',linha16_5_2_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','1653','Pagamentos de RP - Até O Bimestre',linha16_5_3_SIOPE.toString().replace('.',',')].join(';'),
        //['V','1','663','16.5.4','Inscrição de Rp - Exercício Atual',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','166','Saldo Financeiro do Salário Educação - Exercício Atual',calculoDisponibilidadeSalarioEducacao.toString().replace('.',',')].join(';'),
        //['V','1','663','17','Ajustes - Controle da Disponibilidade Financeira (Fundeb e Salário-Educação)',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','17.1','Fundeb',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','1711','(+) Positivos',valorAjustesPositivosFundeb.toString().replace('.',',')].join(';'),
        ['V','1','663','1712','(-) Negativos',valorAjustesNegativosFundeb.toString().replace('.',',')].join(';'),
        //['V','1','663','17.2','Salário-Educação',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','1721','(+) Positivos',valorAjustesPositivosEducacao.toString().replace('.',',')].join(';'),
        ['V','1','663','1722','(-) Negativos',valorAjustesNegativosEducacao.toString().replace('.',',')].join(';'),
        //['V','1','663','18','Fundef - Precatórios',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','18.1','Banco',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','18.2','Agencia',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','18.3','Conta Corrente',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','18.4','Nr. da Ação Judicial',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','19','Remuneração de depósitos bancários',10.00.toString().replace('.',',')].join(';'),
        ['V','1','663','191','Recursos próprios',linha19_1_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','192','Transferências do FUNDEB - Impostos e Transferências de Impostos',valorReceitasImpostosAplicacaoFundebAteBimestre.toString().replace('.',',')].join(';'),
        ['V','1','663','193','Transferências do FUNDEB - Complementação da União - VAAF',valorReceitasVAAFAplicacaoFundebAteBimestre.toString().replace('.',',')].join(';'),
        ['V','1','663','194','Transferências do FUNDEB - Complementação da União - VAAT',valorReceitasVAATAplicacaoFundebAteBimestre.toString().replace('.',',')].join(';'),
        ['V','1','663','195','Transferências do FUNDEB - Complementação da União - VAAR',valorReceitasVAARAplicacaoFundebAteBimestre.toString().replace('.',',')].join(';'),
        ['V','1','663','196','Transferência do Salário-Educação',linha19_6_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','197','Transferências de Recursos do FNDE Referentes ao Programa Dinheiro Direto na Escola (PDDE)',linha19_7_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','198','Transferências de Recursos do FNDE Referentes ao Programa Nacional de Alimentação Escolar (PNAE)',linha19_8_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','199','Transferências de Recursos do FNDE Ref.ao Programa Nacional de Apoio ao Transporte Escolar (PNATE)',linha19_9_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','1910','Outras Transferências de Recursos do FNDE',linha19_10_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','1911','Transferências do Governo Federal ref.a Convênios ou de Contratos de Repasse vinculados à Educação',linha19_11_SIOPE.toString().replace('.',',')].join(';'),
        //['V','1','663','19.12','Transferências do Estado referentes a Convênios ou de Contratos de Repasse vinculados à Educação',linha19_12_SIOPE.toString().replace('.',',')].join(';'),
        //['V','1','663','19.13','Transferências de Municípios referentes a Convênios ou de Contratos de Repasse vinculados à Educação',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','1914','Royalties do Petróleo e Gás Natural Vinculados à Educação',linha19_14_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','1915','Operações de Crédito Vinculadas à Educação',linha19_15_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','1916','Outros Recursos Vinculados à Educação',linha19_16_SIOPE.toString().replace('.',',')].join(';'),
        //['V','1','663','20','Transferências de Recursos de Complementação da União ao FUNDEB',10.00.toString().replace('.',',')].join(';'),
        //['V','1','663','20.1','Complementação - VAAF',valorComplementacaoFundebAteBimetre.toString().replace('.',',')].join(';'),
        //['V','1','663','20.2','Complementação - VAAT',valorComplementacaoVAATFundebAteBimetre.toString().replace('.',',')].join(';'),
        //['V','1','663','20.3','Complementação - VAAR',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','21','Total de receitas de Royalties de petróleo',linha21_1_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','211','Receitas de Royalties de petróleo destinados à educação',linha21_1_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','212','Receitas de Royalties - outros',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','221','Recursos próprios"',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','222','Transferências do FUNDEB - Impostos e Transferências de Impostos',valorReceitasImpostosRessarcimentoFundebAteBimestre.toString().replace('.',',')].join(';'),
        ['V','1','663','223','Transferências do FUNDEB - Complementação da União - VAAF',valorReceitasVAAFRessarcimentoFundebAteBimestre.toString().replace('.',',')].join(';'),
        ['V','1','663','224','Transferências do FUNDEB - Complementação da União - VAAT',valorReceitasVAATRessarcimentoFundebAteBimestre.toString().replace('.',',')].join(';'),
        ['V','1','663','225','Transferências do FUNDEB - Complementação da União - VAAR',valorReceitasVAARRessarcimentoFundebAteBimestre.toString().replace('.',',')].join(';'),
        ['V','1','663','226','Transferência do Salário-Educação',linha22_6_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','227','Transferências de Recursos do FNDE Referentes ao Programa Dinheiro Direto na Escola (PDDE)',linha22_7_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','228','Transferências de Recursos do FNDE Referentes ao Programa Nacional de Alimentação Escolar (PNAE)',linha22_8_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','229','Transferências de Recursos do FNDE Ref.ao Programa Nacional de Apoio ao Transporte Escolar (PNATE)',linha22_9_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','2210','Outras Transferências de Recursos do FNDE',linha22_10_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','2211','Transferências de Convênios Destinados a Programas de Educação',linha22_11_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','2214','Royalties do Petróleo e Gás Natural Vinculados à Educação',linha22_14_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','2215','Operações de Crédito Vinculadas à Educação',linha22_15_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','2216','Outros Recursos Vinculados à Educação',linha22_16_SIOPE.toString().replace('.',',')].join(';'),
        ['V','1','663','2217','Transferências Decorrentes de Decisão Judicial (precatórios) Relativas ao FUNDEF',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','231','Outras Receitas Vinculadas à Educação',0.00.toString().replace('.',',')].join(';'),
        ['V','1','663','232','Outras Receitas não Vinculadas à Educação',0.00.toString().replace('.',',')].join(';')
      ];
      percorrer(dadosComplementares){
        escreverCSVDadosComplementares(
          item
        );
      }
      
    }
  }
  
  Resultado.arquivo(arquivoCSV);
  
  if(GERA_LRF){
    Resultado.arquivo(arquivoCSVInfoComplementar);
  }
  if(GERAR_LOG){
    Resultado.arquivo(arquivoLOG);
  }
  if(LOG_FUNCIONARIOS){
    def file = Arquivo.novo('Funcionarios Contabilidade.csv','csv')
    file.escrever('Nome,CPF,Matricula')
    file.novaLinha()
    fonteFuncionarioContabil = Dados.contabilidade.v1.funcionarioContabil.lista(campos: "id, matricula, cpf, nome")
    for(it in fonteFuncionarioContabil){
      file.escrever("${it.nome},${it.cpf},${it.matricula}")
      file.novaLinha()
    }
    Resultado.arquivo(file)
  }
  
}catch(msgError){
  
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  
  notificacoesUtil.setMsgError(tipo: "SIOPE", isMsgApp: true, exercicio: parametros.p_exercicio.valor);
  suspender("${msgError.toString()}");
  
}