//siope
// * variaveis para depuração dos blocos do SIOPE - quando oficial todos devem ser 'true'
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
def Logger = []

// @mostraLog: Passar true para mostrar os logs de debug do checkDif/isIndexFinal em inputDadoSiope.
mostraLog = true;
def logEstruturado = { api, etapa, payload ->
   if(mostraLog){
      println JSON.escrever([api: api, etapa: etapa, payload: payload])
   }
}

listaEntidade = [];
fonteEntidades = Dados.contabilidade.v1.entidades
camposEntidades = "id,uf"
for(e in (fonteEntidades.busca(campos: camposEntidades, criterio: "id > 0"))){
  listaEntidade << e.id
  if(e.id == contextoExecucao.idEntidade) {uf = e.uf}
}

/*
* importação de componentes
*/

def MarcadoresMDE = [
  // Impostos e Transferências
  "IMPOSTOS_TRANSFERENCIAS": "MDE: Impostos e transferências destinados MDE",
  // Ações Judiciais - FUNDEF
  "ACAO_JUDICIAL_FUNDEF_60": "MDE: Ação Judicial FUNDEF - Precatórios - 60%",
  "ACAO_JUDICIAL_FUNDEF_40": "MDE: Ação Judicial FUNDEF - Precatórios - 40%",
  // Programas Federais
  "PDDE": "MDE: PDDE",
  "PNAE": "MDE: PNAE",
  "PNATE": "MDE: PNATE",
  // FUNDEB - Percentuais Base
  "FUNDEB_30": "MDE: FUNDEB 30%",
  "FUNDEB_40": "MDE: FUNDEB 40%",
  "FUNDEB_60": "MDE: FUNDEB 60%",
  "FUNDEB_70": "MDE: FUNDEB 70%",
  // FUNDEB - Complementações
  "VAAF": "MDE: FUNDEB Complementação VAAF",
  "VAAT": "MDE: FUNDEB Complementação VAAT",
  "VAAR": "MDE: FUNDEB Complementação VAAR",
  // Outros Programas Federais
  "SALARIO_EDUCACAO": "MDE: Salário-educação",
  "OPERACOES_CREDITO": "MDE: Operações de crédito",
  "TRANSFERENCIAS_FNDE": "MDE: Transferências FNDE",
  "ROYALTIES": "MDE: Royalties",
  "OUTROS_VINCULADOS": "MDE: Outros Recursos Vinculados à Educação",
  // Convênios
  "CONVENIOS_FEDERAIS": "MDE: Convênios Federais",
  "CONVENIOS": "MDE: Convênios",
  "CONVENIOS_ESTADUAIS": "MDE: Convênios Estaduais",
  "CONVENIOS_TRANSF_VINCULO_EDUCACAO" : "MDE: Transf. Conv. Vinc. Educação",
  // Transferências para Programas
  "TRANSF_PROGRAMAS_EDUCACAO": "MDE: Transf. para Programas de Educação",
  // FUNDEB - Fomento ETI (Educação em Tempo Integral)
  "FUNDEB_70_FOMENTO_ETI": "MDE: FUNDEB 70% - Fomento ETI",
  "FUNDEB_30_FOMENTO_ETI": "MDE: FUNDEB 30% - Fomento ETI",
  "TEMPO_INTEGRAL_70": "MDE: Fomento Tempo Integral (4%) - FUNDEB 70%",
  "TEMPO_INTEGRAL_30": "MDE: Fomento Tempo Integral (4%) - FUNDEB 30%",
  // Ações Judiciais - FUNDEB (2007-2020)
  "ACAO_JUDICIAL_FUNDEB_60": "MDE: Ação Judicial FUNDEB(2007-2020) - Precatórios - 60%",
  "ACAO_JUDICIAL_FUNDEB_40": "MDE: Ação Judicial FUNDEB(2007-2020) - Precatórios - 40%",
  // Outros Recursos
  "OUTROS_NAO_VINCULADOS": "MDE: Outros Recursos Não Vinculados (Demais Fontes)",
  // Novo marcador 2026
  "EDUCACAO_TEMPO_INTEGRAL": "MDE: Educação Tempo Integral"
]

def relacionamentoNaturezasFederal = null
tentar{
  relacionamentoNaturezasFederal = importar "siope.relacionamento.natureza_2026"
}
def relacionamentoNaturezasEstadual = null
tentar{
  relacionamentoNaturezasEstadual = importar "siope.relacionado.natureza.estadual_2026"
}

def NRValidacoes = null
def NDValidacoes = null
tentar{ 
  validacao = importar "siope.validacoes_2026"
  NRValidacoes = validacao.naturezaReceita
  NDValidacoes = validacao.naturezaDespesa
}tratar{
  suspender("O componente 'validacoes-siope-2026' está faltando para esta entidade.\n Entre em contato com a Betha Sistemas!!")
}
tentar{ //? o componente vai retornar um map com todas as configurações do SIOPE, rateios por configuração, e nos trará também os códigos das linhas dentro do aplicativo.
  siope = importar "siope.configuracao.aplicativo_2026"
  //siope = importar "siope.configuracao.aplicativo_2026_dev"
}tratar{
  suspender("O componente 'estrutura-aplicativo-siope-2026' está faltando para esta entidade.\n Entre em contato com a Betha Sistemas!")
}
tentar{ //! Novo componente que gerar os dados do publico alvo.
  publicoAlvo = importar "estrutura.publico.alvo.siope_2026"
  //publicoAlvo = importar "estrutura.publico.alvo.siope_2026_dev"
}tratar{
  suspender("O componente 'estrutura-publico-alvo-siope-2026' está faltando para esta entidade.\n Entre em contato com a Betha Sistemas!")
}
tentar{ //! Novo componente que gerar os dados do tempo integral.
  tempoIntegral = importar "estrutura.tempo.integral.siope_2026"
  // tempoIntegral = importar "estrutura.tempo.integral.siope_2026_dev"
}tratar{
  suspender("O componente 'estrutura-tempo-integral-siope-2026' está faltando para esta entidade.\n Entre em contato com a Betha Sistemas!")
}
tentar{ //! Novo componente que gerar os dados do aee.
  atendimentoEspecializado = importar "estrutura.aee.siope_2026"
}tratar{
  suspender("O componente 'estrutura-atendimento-educacional-especializado-2026' está faltando para esta entidade.\n Entre em contato com a Betha Sistemas!")
}
tentar{
  AN8 = importar "siope.exec.an8.siope_2026_rj"
}tratar{
  suspender("O componente 'siope.exec.an8.siope_2026' está faltando para esta entidade.\n Entre em contato com a Betha Sistemas!")
}
tentar{
  RemuneracaoProfissional = importar "siope.remuneracao.profissional_2026"
}tratar{
  suspender("O componente 'siope.remuneracao.profissional_2026' está faltando para esta entidade.\n Entre em contato com a Betha Sistemas!")
}

utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";

/*
* parâmetros de execução do script
*/
def listNotClassif = [] // lista de registros não classificados, ou com problema na classificação, isso resultará em um log
// TODO: Refatorar este código

def parametroExercicio = parametros.p_exercicio.valor;
def parametroPeriodo = Integer.valueOf(String.valueOf(parametros.p_bimestre.selecionado.valor))

mapRecursos = utilitarioCadastral.getRecursos(parametroExercicio);
mapNaturezasReceita = utilitarioCadastral.getNaturezasReceita(parametroExercicio);
mapNaturezasDespesa = utilitarioCadastral.getNaturezasDespesa(parametroExercicio);
mapFuncao = utilitarioCadastral.getFuncao(parametroExercicio);
mapSubFuncao = utilitarioCadastral.getSubFuncao(parametroExercicio);
mapDespesas = utilitarioCadastral.getDespesas(parametroExercicio);

try{
  def (marcadores,Matriculas) = siope.marcador()
  
  def marcadoresPublicoAlvo = null 
  def marcadoresTempoIntegral = null 
  def marcadoresAtendimentoEspecializado = null 
  
  if(Matriculas.Parametros.gerarPublicoAlvo) {
    println "Gerando marcadores do público alvo..."
    marcadoresPublicoAlvo = publicoAlvo.marcador()    
  }
  if(Matriculas.Parametros.gerarTempoIntegral) {
    println "Gerando marcadores do tempo integral..."
    marcadoresTempoIntegral = tempoIntegral.marcador()    
  }
  if(Matriculas.Parametros.gerarAtendimentoEspecializado) {
    println "Gerando marcadores do atendimento especializado..."
    marcadoresAtendimentoEspecializado = atendimentoEspecializado.marcador()
  }
  
  //* criação de arquivos
  def parametrosCSV = [encoding: 'iso-8859-1', delimitador: ";", entreAspas: "N"];
  def arquivoCSV    = Arquivo.novo("siope.csv", "csv", parametrosCSV);
  def arquivoLOG    = Arquivo.novo("log_siope.csv", "csv", parametrosCSV);
  arquivoLOG.escrever("Tipo; Descrição; Informações;")
  arquivoLOG.novaLinha();
  
  //* criando variveis
  def mesFim = (parametroPeriodo * 2);
  def mapaErroTradNatureza = [:];
  newMapTotalDesp = [:]
  newMapTotalDespSegundaCamada = [:]
  newMapTotalDespTerceiraCamada = [:]
  
  //* criando funções (closure)  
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
      
      try{
        arquivoCSV.escrever(d.replace('–','-').replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-' ));// Descrição
      }catch(err){
        stringError = "$err"
        condicao = false;
        while(condicao == false){
          if(stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/).encontrouPadrao() == true){
            encontraErro = stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/);
            posicaoFinal = 0;
            percorrer(encontraErro){ posicao ->
              posicaoFinal = posicao.posicaoFinal()
            }
            encontraErro = stringError.subTexto(posicaoFinal,stringError.tamanho() - posicaoFinal).replaceAll(/\[|\]|\s/,"").split("")[0]
            d = d.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')
            try{
              arquivoCSV.escrever(d.replace('–','-').replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-' ));// Descrição
              condicao = true;
            }catch(error){
              stringError = "$error"
              continue;
            }
          }else{
            suspender(stringError)
          }
        }
      }
      
      for(valor in e) { // Objeto Valores
        valorFormatado = ("" + valor).substituir(".", ",");
        arquivoCSV.escrever(valorFormatado);
      }
      arquivoCSV.novaLinha(); // Finaliza a linha
    }
  }
  
  def getConsideraMarcador = { param -> // verifica as condições relacionadas ao uso dos marcadores na terceira camada de configurações..
    ret1 = false
    ret2 = false
    // considera marcador
    if(param.configMarcador.considera == nulo){
      ret1 = true
    }else{
      for(i in param.configMarcador.considera.dividir(~/,/)){
        def regex = i.replaceAll(/\(|\)/, "")
        ret1 = param.regMarcador.replaceAll(/\(|\)/, "").expressao(~/$regex/).encontrouPadrao()
        if(!ret1){break}
      }
    }
    // não considera marcador
    if(param.configMarcador.naoConsidera == nulo){
      ret2 = true
    }else{
      for(i in param.configMarcador.naoConsidera.dividir(~/,/)){
        def regex = i.replaceAll(/\(|\)/, "")
        ret2 = (param.regMarcador.replaceAll(/\(|\)/, "").expressao(~/$regex/).encontrouPadrao()) ? false : true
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
    arqReg.escrever("chavePrimeiraCamada,chaveSegundaCamada,chaveTerceiraCamada,marcadores,natureza,valorDotacao,valorEmpenhado,valorLiquidado,valorPago,dadosEmpemho")
    arqReg.novaLinha()
  }
  
  def lMarcadorSemRateio = [
    'Transporte Escolar: Sem Rateio',
    'Transporte Escolar(Creche): Sem Rateio',
    'Transporte Escolar(Pré-Escola): Sem Rateio',
    'Merenda Escolar: Sem Rateio',
    'Merenda Escolar(Creche): Sem Rateio',
    'Merenda Escolar(Pré-Escola): Sem Rateio',
    "Ensino Fundamental: Sem rateio",
    "Ensino Médio: Sem rateio",
    "Ensino Profissional: Sem rateio",
    "Ensino Superior: Sem rateio",
    "Educação Infantil (Creche): Sem rateio",
    "Educação Infantil (Pré-Escola): Sem rateio"
  ]
  
  def getMarcador = { uf, recurso ->
    marcador = "";
    fonteDestinacao = "";
    codExecucao = "";
    switch(uf){
      case ["SC","RS","RJ","BA","AL","MS","MT","AM","PA"]:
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
      case ["ES","RO"]:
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
      case {it -> it.expressao(~/^[12]540.*/).encontrouPadrao()}: 
        // println "codExecucao: ${codExecucao}"
        if(codExecucao in ["1070"]){
          marcador = "MDE: FUNDEB 70%"
        }else if(codExecucao in ["1072"]){
          marcador = "MDE: FUNDEB 70%,MDE: Fomento Tempo Integral (4%) - FUNDEB 70%"
        } else if(codExecucao in ["1071"]){
          marcador = "MDE: FUNDEB 30%,MDE: Fomento Tempo Integral (4%) - FUNDEB 30%"
        }else{
          marcador = "MDE: FUNDEB 30%"
        }
      break;
      case {it -> it.expressao(~/^[12]541.*/).encontrouPadrao()}:
        marcador = "MDE: FUNDEB Complementação VAAF" 
      if(codExecucao in ["1070"]){
        marcador += ",MDE: FUNDEB 70%"
      }else if(codExecucao in ["1072"]){
        marcador += ",MDE: Fomento Tempo Integral (4%) - FUNDEB 70%"
      } else if(codExecucao in ["1071"]){
        marcador += ",MDE: Fomento Tempo Integral (4%) - FUNDEB 30%"
      }else{
        marcador += ",MDE: FUNDEB 30%"
      }
      // (codExecucao == "1070" ? ",MDE: FUNDEB 70%" : ",MDE: FUNDEB 30%"); 
      break;
      case {it -> it.expressao(~/^[12]542.*/).encontrouPadrao()}: 
        marcador = "MDE: FUNDEB Complementação VAAT" 
      if(codExecucao in ["1070"]){
        marcador += ",MDE: FUNDEB 70%"
      }else if(codExecucao in ["1072"]){
        marcador += ",MDE: Fomento Tempo Integral (4%) - FUNDEB 70%"
      } else if(codExecucao in ["1071"]){
        marcador += ",MDE: Fomento Tempo Integral (4%) - FUNDEB 30%"
      }else{
        marcador += ",MDE: FUNDEB 30%"
      }
      break;
      case {it -> it.expressao(~/^[12]543.*/).encontrouPadrao()}: 
        marcador = "MDE: FUNDEB Complementação VAAR"; 
      if(codExecucao in ["1072"]){
        marcador += ",MDE: Fomento Tempo Integral (4%) - FUNDEB 30%"
      }
      break;
      // case {it -> it.expressao(~/^[12]544.*/).encontrouPadrao()}: marcador = "MDE: Ação Judicial FUNDEF -- Precatórios"; break;
      case {it -> it.expressao(~/^[12]544.*/).encontrouPadrao()}: marcador = (codExecucao == "1070" ? "MDE: Ação Judicial FUNDEF - Precatórios - 60%" : "MDE: Ação Judicial FUNDEF - Precatórios - 40%"); break; //@CON-116399 - inclusão dos dados do marcador novo.
      case {it -> it.expressao(~/^[12]545.*/).encontrouPadrao()}: marcador = codExecucao == "1070" ? "MDE: Ação Judicial FUNDEB(2007-2020) - Precatórios - 60%" : "MDE: Ação Judicial FUNDEB(2007-2020) - Precatórios - 40%"; break;
      case {it -> it.expressao(~/^[12]546.*/).encontrouPadrao()}: marcador = codExecucao == "1070" ? "MDE: FUNDEB 70% - Fomento ETI" : "MDE: FUNDEB 30% - Fomento ETI"; break;    
      case {it -> it.expressao(~/^[12]550.*/).encontrouPadrao()}: marcador = "MDE: Salário-educação"; break;
      case {it -> it.expressao(~/^[12]551.*/).encontrouPadrao()}: marcador = "MDE: PDDE"; break;
      case {it -> it.expressao(~/^[12]552.*/).encontrouPadrao()}: marcador = "MDE: PNAE"; break;
      case {it -> it.expressao(~/^[12]553.*/).encontrouPadrao()}: marcador = "MDE: PNATE"; break;
      case {it -> it.expressao(~/^[12]569.*/).encontrouPadrao()}: marcador = "MDE: Transferências FNDE"; break;
      case {it -> it.expressao(~/^[12]570.*/).encontrouPadrao()}: marcador = "MDE: Convênios Federais"; break;
      case {it -> it.expressao(~/^[12]574.*/).encontrouPadrao()}: marcador = "MDE: Operações de crédito"; break;
      case {it -> it.expressao(~/^[12]575.*/).encontrouPadrao()}: marcador = "MDE: Transf. Conv. Vinc. Educação"; break; //? CON-143781
      case {it -> it.expressao(~/^[12]571.*/).encontrouPadrao()}: marcador = "MDE: Convênios Estaduais"; break;
      case {it -> it.expressao(~/^[12]573.*/).encontrouPadrao()}: marcador = "MDE: Royalties"; break;
      case {it -> it.expressao(~/^[12]572.*/).encontrouPadrao()}: marcador = "MDE: Convênios"; break;
      case {it -> it.expressao(~/^[12]599.*/).encontrouPadrao()}: marcador = "MDE: Outros Recursos Vinculados à Educação"; break;
      case {it -> it.expressao(~/^[12]576.*/).encontrouPadrao()}: marcador = "MDE: Transf. para Programas de Educação"; break;
      default: marcador = "MDE: Outros Recursos Não Vinculados (Demais Fontes)";break; // será trocado pelo NAO_CONTEM_MARCADOR
    }
    
    return marcador;
  }
  
  def setMarcadorFirst = { param ->
    desc = ""
    switch(param) {
      case { it -> it.expressao(~/MDE: Educação Tempo Integral/).encontrouPadrao() }: desc = "MDE: Educação Tempo Integral"; break;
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
      case { it -> it.expressao(~/MDE: FUNDEB 70% - Fomento ETI/).encontrouPadrao() }: desc = "MDE: FUNDEB 70% - Fomento ETI"; break;
      case { it -> it.expressao(~/MDE: FUNDEB 30% - Fomento ETI/).encontrouPadrao() }: desc = "MDE: FUNDEB 30% - Fomento ETI"; break;
      case { it -> it.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() }: desc = "MDE: FUNDEB 30%"; break;
      case { it -> it.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao() }: desc = "MDE: FUNDEB 70%"; break;
      case { it -> it.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() }: desc = "MDE: FUNDEB 40%"; break;
      case { it -> it.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() }: desc = "MDE: FUNDEB 60%"; break;
      case { it -> it.expressao(~/MDE: PNATE/).encontrouPadrao() }: desc = "MDE: PNATE"; break;
      case { it -> it.expressao(~/MDE: PNAE/).encontrouPadrao() }: desc = "MDE: PNAE"; break;
      case { it -> it.expressao(~/MDE: PDDE/).encontrouPadrao() }: desc = "MDE: PDDE"; break;
      case { it -> it.expressao(~/MDE: Fomento Tempo Integral \(4%\) - FUNDEB 70%/).encontrouPadrao() }: desc = "MDE: Fomento Tempo Integral (4%) - FUNDEB 70%"; break;
      case { it -> it.expressao(~/MDE: Fomento Tempo Integral \(4%\) - FUNDEB 30%/).encontrouPadrao() }: desc = "MDE: Fomento Tempo Integral (4%) - FUNDEB 30%"; break;
      case { it -> it.expressao(~/MDE: Ação Judicial FUNDEB\(2007-2020\) - Precatórios - 60/).encontrouPadrao() }: desc = "MDE: Ação Judicial FUNDEB(2007-2020) - Precatórios - 60%"; break;
      case { it -> it.expressao(~/MDE: Ação Judicial FUNDEB\(2007-2020\) - Precatórios - 40/).encontrouPadrao() }: desc = "MDE: Ação Judicial FUNDEB(2007-2020) - Precatórios - 40%"; break;     
      case {it -> it.expressao(~/MDE: Transf\. Conv\. Vinc\. Educação/).encontrouPadrao()}: desc = "MDE: Transf. Conv. Vinc. Educação"; break;
      // case { it -> it.expressao(~/MDE: Ação Judicial FUNDEF - Precatórios/).encontrouPadrao() }: desc = "MDE: Ação Judicial FUNDEF - Precatórios"; break;
      case { it -> it.expressao(~/MDE: Ação Judicial FUNDEF - Precatórios - 60/).encontrouPadrao() }: desc = "MDE: Ação Judicial FUNDEF - Precatórios - 60%"; break;
      case { it -> it.expressao(~/MDE: Ação Judicial FUNDEF - Precatórios - 40/).encontrouPadrao() }: desc = "MDE: Ação Judicial FUNDEF - Precatórios - 40%"; break;
      case { it -> it.expressao(~/MDE: Transporte escolar/).encontrouPadrao() }: desc = "MDE: Transporte escolar"; break;
      case { it -> it.expressao(~/MDE: Outros Recursos Vinculados/).encontrouPadrao() }: desc = "MDE: Outros Recursos Vinculados à Educação"; break;
      case { it -> it.expressao(~/MDE: Outros Recursos Não Vinculados/).encontrouPadrao() }: desc = "MDE: Outros Recursos Não Vinculados (Demais Fontes)"; break;
      
    }
    return desc
  }
  
  def verificaMarcadoresRateio = { param ->
    if (!param) return ""
    
    param
    .split(',')
    .collect { it.trim() }
    .find { marc -> lMarcadorSemRateio.contains(marc) } ?: ""
  }
  
  // função que alimenta os dados do mapa da despesa
  def inputDadoSiope = { param ->
    mapa = param.mapaDespesas
    valorDotacao = ((param.movimento.valorDotacao != 0) ? ((param.movimento.valorDotacao * param.percentual)/100) : 0.00);
    valorEmpenhado = ((param.movimento.valorEmpenhado != 0) ? ((param.movimento.valorEmpenhado * param.percentual)/100) : 0.00);
    valorLiquidado = ((param.movimento.valorLiquidado != 0) ? ((param.movimento.valorLiquidado * param.percentual)/100) : 0.00);
    valorPago = ((param.movimento.valorPago != 0) ? ((param.movimento.valorPago * param.percentual)/100) : 0.00);
    logEstruturado("inputDadoSiope", "entrada", [
      grupo: param.grupo,
      percentual: param.percentual,
      isIndexFinal: param.isIndexFinal,
      movimentoValorDotacao: param.movimento.valorDotacao,
      checkDifAntes: param?.checkDif ? [valorDotacao: param.checkDif.valorDotacao, valorEmpenhado: param.checkDif.valorEmpenhado] : null,
      valorDotacaoCalculadoPorPercentual: valorDotacao
    ])
    if(param?.checkDif?:null){
      if(param.isIndexFinal == true){
        valorDotacao = (param.movimento.valorDotacao - param.checkDif.valorDotacao)
        valorEmpenhado = (param.movimento.valorEmpenhado - param.checkDif.valorEmpenhado)
        valorLiquidado = (param.movimento.valorLiquidado - param.checkDif.valorLiquidado)
        valorPago = (param.movimento.valorPago - param.checkDif.valorPago)
        logEstruturado("inputDadoSiope", "residual-final", [
          grupo: param.grupo,
          valorDotacaoResidual: valorDotacao,
          valorEmpenhadoResidual: valorEmpenhado
        ])
      }else{
        param.checkDif['valorDotacao'] += valorDotacao
        param.checkDif['valorEmpenhado'] += valorEmpenhado
        param.checkDif['valorLiquidado'] += valorLiquidado
        param.checkDif['valorPago'] += valorPago
      }
    }
    
    if(mapa[param.grupo]){
      def registroAtual = mapa[param.grupo]
      mapa[param.grupo] << [
        descNatureza: param.natureza.descNatureza,
        dotacaoAtualizada: registroAtual.dotacaoAtualizada + valorDotacao,
        despesasEmpenhadas: registroAtual.despesasEmpenhadas + valorEmpenhado,
        despesasLiquidadas: registroAtual.despesasLiquidadas + valorLiquidado,
        despesasPagas: registroAtual.despesasPagas + valorPago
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
  
  //* GERAÇÃO DAS RECEITAS
  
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
        def vlDedFUNDEB = (bR.deducaoExercicio.id != 0 && bR.deducaoExercicio.deducaoReceita.tipo == "FUNDEB") ? bR.valorRealizado : 0.00 //* CON-121690 - foram retirados os .abs() dos valores conforme solitado no chamado
        def vlOutrasDeducoes = (bR.deducaoExercicio.id != 0 && bR.deducaoExercicio.deducaoReceita.tipo != "FUNDEB") ? bR.valorRealizado : 0.00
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
          v.vlDedFUNDEB.abs(),
          v.vlOutrasDeducoes.abs(), //* CON-121690 - foram colocados o .abs() aqui para os valores não irem negativos ao SIOPE 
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
  
  
  // * GERAR DADOS DA DESPESA
  def validaFuncao28 = { subfuncao, recurso, reg ->
    if([843, 844].contains(subfuncao.toInteger()) && recurso =~/^.54[0123].*|^.5001001.*|^.5021001.*|^.7181001.*/){
      return true;
    }
    return false;
  }
  
  def mapEmpenhos = [:]
  def buscaBalanceteDespesa = {
    mapaDespesas = [:];
    mapaDespesasPublicoAlvo = [:];
    mapaDespesas4porcento = [:]; 
    mapaDespesasTempoIntegral = [:];
    mapaDespesasAEE = [:];
    
    def geraRegistrosPublicoAlvo = { lRegistros, ND,desc,movimento,dadosDepuracao ->
      for(rr in lRegistros){
        def gb = [instituicao: "3", planilha: rr.planilha, numeroNatureza: ND ]
        if(!mapaDespesasPublicoAlvo[gb]) mapaDespesasPublicoAlvo[gb] = [descNatureza : desc,dotacaoAtualizada:0.00, despesasEmpenhadas:0.00, despesasLiquidadas:0.00, despesasPagas:0.00] ;
        def valorDotacaoAplicado = ((movimento.valorDotacao != 0) ? ((movimento.valorDotacao * rr.percentual)/100) : 0.00);
        def valorEmpenhadoAplicado = ((movimento.valorEmpenhado != 0) ? ((movimento.valorEmpenhado * rr.percentual)/100) : 0.00);
        def valorLiquidadoAplicado = ((movimento.valorLiquidado != 0) ? ((movimento.valorLiquidado * rr.percentual)/100) : 0.00);
        def valorPagoAplicado = ((movimento.valorPago != 0) ? ((movimento.valorPago * rr.percentual)/100) : 0.00);
        mapaDespesasPublicoAlvo[gb] << [
          dotacaoAtualizada: mapaDespesasPublicoAlvo[gb].dotacaoAtualizada + valorDotacaoAplicado,
          despesasEmpenhadas: mapaDespesasPublicoAlvo[gb].despesasEmpenhadas + valorEmpenhadoAplicado,
          despesasLiquidadas: mapaDespesasPublicoAlvo[gb].despesasLiquidadas + valorLiquidadoAplicado,
          despesasPagas: mapaDespesasPublicoAlvo[gb].despesasPagas + valorPagoAplicado
        ]
        if(dadosDepuracao){
          dadosDepuracao.percentual = rr.percentual
          dadosDepuracao.valorAplicado = valorEmpenhadoAplicado
          dadosDepuracao.vlrSaidaMap = mapaDespesasPublicoAlvo[gb]?.despesasEmpenhadas?:0.00
          dadosDepuracao.planilha = rr.planilha
          dadosDepuracao.estruturaAplicativo = rr
          Logger.add(dadosDepuracao)
        }
      }
    }
    //* Regra de prioridade por contexto: se alguma entrada com marcador especifico bate com o marcadorCadastro
    //* da despesa, as entradas totalmente genericas (sem marcadores e sem naoConsideraMarcadores) sao
    //* descartadas - o marcador tem prioridade sobre quem nao tem marcador, evitando contar o mesmo valor 2x.
    def filtrarRegistrosPorContexto = { lRegistros, marcadorCadastro ->
      def existeMarcadorAplicavel = lRegistros.any { rr ->
        rr.marcadores && marcadorCadastro.contains(rr.marcadores) && !(rr.naoConsideraMarcadores && marcadorCadastro.contains(rr.naoConsideraMarcadores))
      }
      if(!existeMarcadorAplicavel) return lRegistros
      return lRegistros.findAll { rr -> rr.marcadores || rr.naoConsideraMarcadores }
    }
    def geraRegistrosAEE = { lRegistros, ND,desc,movimento,dadosDepuracao ->
      lRegistros = filtrarRegistrosPorContexto(lRegistros, dadosDepuracao.marcadorCadastro)
      for(rr in lRegistros){
        def ehMarcador = rr.marcadores ? true : false
        def naoConsideraMarcadores = rr.naoConsideraMarcadores ? true : false
        if(ehMarcador) {
          if(!dadosDepuracao.marcadorCadastro.contains(rr.marcadores)){
            // println "[TP-SKIP] - Marcador obrigatório não encontrado na configuração: ${rr}"
            // println "[TP-SKIP] - ${JSON.escrever(dadosDepuracao)}"
            continue
          }
        }
        if(naoConsideraMarcadores) {
          if(dadosDepuracao.marcadorCadastro.contains(rr.naoConsideraMarcadores)){
            // println "[TP-SKIP] - Marcador proibido encontrado na configuração: ${rr}"
            // println "[TP-SKIP] - ${JSON.escrever(dadosDepuracao)}"
            continue
          }
        }
        // println "[TP-OK] - ${rr}"
        // println "[TP-OK] - ${JSON.escrever(dadosDepuracao)}"
        def gb = [instituicao: "3", planilha: rr.planilha, numeroNatureza: ND ]
        if(!mapaDespesasAEE[gb]) mapaDespesasAEE[gb] = [descNatureza : desc,dotacaoAtualizada:0.00, despesasEmpenhadas:0.00, despesasLiquidadas:0.00, despesasPagas:0.00] ;
        def valorDotacaoAplicado = ((movimento.valorDotacao != 0) ? ((movimento.valorDotacao * rr.percentual)/100) : 0.00);
        def valorEmpenhadoAplicado = ((movimento.valorEmpenhado != 0) ? ((movimento.valorEmpenhado * rr.percentual)/100) : 0.00);
        def valorLiquidadoAplicado = ((movimento.valorLiquidado != 0) ? ((movimento.valorLiquidado * rr.percentual)/100) : 0.00);
        def valorPagoAplicado = ((movimento.valorPago != 0) ? ((movimento.valorPago * rr.percentual)/100) : 0.00);
        mapaDespesasAEE[gb] << [
          dotacaoAtualizada: mapaDespesasAEE[gb].dotacaoAtualizada + valorDotacaoAplicado,
          despesasEmpenhadas: mapaDespesasAEE[gb].despesasEmpenhadas + valorEmpenhadoAplicado,
          despesasLiquidadas: mapaDespesasAEE[gb].despesasLiquidadas + valorLiquidadoAplicado,
          despesasPagas: mapaDespesasAEE[gb].despesasPagas + valorPagoAplicado
        ]
        dadosDepuracao.percentual = rr.percentual
        dadosDepuracao.valorAplicado = valorEmpenhadoAplicado
        dadosDepuracao.vlrSaidaMap = mapaDespesasAEE[gb]?.despesasEmpenhadas?:0.00
        dadosDepuracao.planilha = rr.planilha
        dadosDepuracao.estruturaAplicativo = rr
        Logger.add(dadosDepuracao)
      }
    }
    def geraRegistrosTempoIntegral = { lRegistros, ND,desc,movimento,dadosDepuracao ->
      lRegistros = filtrarRegistrosPorContexto(lRegistros, dadosDepuracao.marcadorCadastro)
      for(rr in lRegistros){
        def ehMarcador = rr.marcadores ? true : false
        def naoConsideraMarcadores = rr.naoConsideraMarcadores ? true : false
        if(ehMarcador) {
          if(!dadosDepuracao.marcadorCadastro.contains(rr.marcadores)){
            // println "[TP-SKIP] - Marcador obrigatório não encontrado na configuração: ${rr}"
            // println "[TP-SKIP] - ${JSON.escrever(dadosDepuracao)}"
            continue
          }
        }
        if(naoConsideraMarcadores) {
          if(dadosDepuracao.marcadorCadastro.contains(rr.naoConsideraMarcadores)){
            // println "[TP-SKIP] - Marcador proibido encontrado na configuração: ${rr}"
            // println "[TP-SKIP] - ${JSON.escrever(dadosDepuracao)}"
            continue
          }
        }
        if(rr.percentual == 0){ continue } //* se o percentual for zero não faz sentido gerar o registro

        // println "[TP-OK] - ${rr}"
        // println "[TP-OK] - ${JSON.escrever(dadosDepuracao)}"
        def gb = [instituicao: "3", planilha: rr.planilha, numeroNatureza: ND ]
        if(!mapaDespesasTempoIntegral[gb]) mapaDespesasTempoIntegral[gb] = [descNatureza : desc,dotacaoAtualizada:0.00, despesasEmpenhadas:0.00, despesasLiquidadas:0.00, despesasPagas:0.00] ;
        def valorDotacaoAplicado = ((movimento.valorDotacao != 0) ? ((movimento.valorDotacao * rr.percentual)/100) : 0.00);
        def valorEmpenhadoAplicado = ((movimento.valorEmpenhado != 0) ? ((movimento.valorEmpenhado * rr.percentual)/100) : 0.00);
        def valorLiquidadoAplicado = ((movimento.valorLiquidado != 0) ? ((movimento.valorLiquidado * rr.percentual)/100) : 0.00);
        def valorPagoAplicado = ((movimento.valorPago != 0) ? ((movimento.valorPago * rr.percentual)/100) : 0.00);
        mapaDespesasTempoIntegral[gb] << [
          dotacaoAtualizada: mapaDespesasTempoIntegral[gb].dotacaoAtualizada + valorDotacaoAplicado,
          despesasEmpenhadas: mapaDespesasTempoIntegral[gb].despesasEmpenhadas + valorEmpenhadoAplicado,
          despesasLiquidadas: mapaDespesasTempoIntegral[gb].despesasLiquidadas + valorLiquidadoAplicado,
          despesasPagas: mapaDespesasTempoIntegral[gb].despesasPagas + valorPagoAplicado
        ]
        dadosDepuracao.percentual = rr.percentual
        dadosDepuracao.valorAplicado = valorEmpenhadoAplicado
        dadosDepuracao.vlrSaidaMap = mapaDespesasTempoIntegral[gb]?.despesasEmpenhadas?:0.00
        dadosDepuracao.planilha = rr.planilha
        dadosDepuracao.estruturaAplicativo = rr
        Logger.add(dadosDepuracao)
        logEstruturado("geraRegistrosTempoIntegral", "aplicado", [
          planilha: rr.planilha,
          percentual: rr.percentual,
          valorDotacaoAplicado: valorDotacaoAplicado
        ])
      }
    }
    
    // FUNÇÃO: Calcula percentual baseado na tipoPlanilha
    def calcularPercentualPlanilha = { tipoPlanilha, marcadorDespesa, marcadorEmpenho, percentualPadrao ->
      
      if(!tipoPlanilha) return percentualPadrao
      
      def contemMarcador = marcadorDespesa.contains(tipoPlanilha) || marcadorEmpenho.contains(tipoPlanilha)
      def naoContemMarcador = (marcadorDespesa != "" && !marcadorDespesa.contains(tipoPlanilha)) || 
        (marcadorEmpenho != "" && !marcadorEmpenho.contains(tipoPlanilha))
      
      if(contemMarcador) return 100
      if(naoContemMarcador) return 0
      return percentualPadrao
      
    }
    
    fonteDespesas = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa
    camposBalDespesa = "id,valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago, entidade(id,nome), exercicio.ano, "
    camposBalDespesa += "recurso.id, despesa.id, despesa.natureza.id, despesa.subfuncao.id,despesa.funcao.id,"
    camposBalDespesa += "empenho(data,valor,marcadores,id), empenho.exercicio.ano, empenho.numeroCadastro.numero, empenho.natureza.id, "
    camposBalDespesa += "empenho.recursoVinculoDetalhamento.recurso.id"
    
    def criteriosDespesas = "exercicio.ano = $parametroExercicio"
    
    if(String.valueOf(contextoExecucao.idEntidade) == "2934"){
      criteriosDespesas += " and ((despesa.funcao.numero = 12) or (despesa.funcao.numero = 4 and despesa.subfuncao.numero = 306))"
      criteriosDespesas += " and despesa.natureza.numero not like '__73%' and despesa.natureza.numero not like '__74%'" //? @CON-95603: Removido descarte das naturezas de despesa com elemento 71.
    }else{
      criteriosDespesas += " and (despesa.funcao.numero = 12 or (despesa.funcao.numero = 28 and despesa.subfuncao.numero in (843,844)))" //? @CON-122168: implementação da validação para a função 28, conforme chamado será necessário considerar a mesma na geração do SIOPE 2025
      // criteriosDespesas += " and despesa.funcao.numero = 28 and despesa.subfuncao.numero in (843,844)" //? @CON-122168: implementação da validação para a função 28, conforme chamado será necessário considerar a mesma na geração do SIOPE 2025
      criteriosDespesas += " and despesa.natureza.numero not like '__73%' and despesa.natureza.numero not like '__74%'" //? @CON-95603: Removido descarte das naturezas de despesa com elemento 71.
    }
    // criteriosDespesas += " and empenho.id in (30114689, 30114689, 30670539, 30670539)" //? debug, comentar quando não precisar mais. 
    // criteriosDespesas += " and recurso.id = 958388"
    // criteriosDespesas += " and despesa.id = 2290791"
    //criteriosDespesas += " and empenho.natureza.numero like '33903007%'"
    //criteriosDespesas += " and despesa.subfuncao.numero = 306"    
    // criteriosDespesas += " and despesa.subfuncao.numero = 365"
    //criteriosDespesas += " and despesa.numero = 46"
    //criteriosDespesas += " and empenho.numeroCadastro.numero in (357,280,350,360,560,760,762,944,935,1727,2146,2147,2357,2728,2964,2965)"
    
    def ordenacaoBalDespesa = "despesa.natureza.numero"
    
    for(ent in listaEntidade){
      
      for(newMes in 1..mesFim) {
        
        def newCriterio = criteriosDespesas.concat(" and entidade.id = $ent and mes = $newMes")
        def movimentacaoDespesa = fonteDespesas.busca(criterio: newCriterio,
                                                      campos: camposBalDespesa,
                                                      ordenacao: ordenacaoBalDespesa);
        
        final NAO_CONTEM_MARCADOR = "MDE: Outros Recursos Não Vinculados (Demais Fontes)"

        for(mD in movimentacaoDespesa){ 
          // println "empenhoId: ${mD.empenho.id}"
          def numeroFuncao = String.valueOf(mapFuncao[mD.despesa.funcao.id]?.numero)
          def numeroSubfuncao = String.valueOf(mapSubFuncao[mD.despesa.subfuncao.id]?.numero);
        if(numeroSubfuncao == "364"){ numeroSubfuncao = "361" } // Ticket 69420 (Resende ent. 209, 13/11/2026): SIOPE nao tem 20.7 ensino superior; de-para pedido pelo cliente para ensino fundamental
          def recursoVinculo = (mapRecursos[mD.empenho.recursoVinculoDetalhamento.recurso.id]?.numero ?: mapRecursos[mD.recurso.id].numero)
          def numeroNatureza = (mapNaturezasDespesa[mD.empenho.natureza.id]?.numero ?: mapNaturezasDespesa[mD.despesa.natureza.id]?.numero ?: "00000000");
          def descNatureza = (mapNaturezasDespesa[mD.empenho.natureza.id]?.descricao ?: mapNaturezasDespesa[mD.despesa.natureza.id]?.descricao ?: "00000000");
          def NDSiope = numeroNatureza.take(8)
          def valores = [
            valorDotacao: (mD.valorPrevisto + mD.valorAlteracao)?:0.00,
            valorEmpenhado: mD.valorEmpenhado?:0.00,
            valorLiquidado: mD.valorLiquidado?:0.00,
            valorPago: mD.valorPago?:0.00,
            valorOrcadoAnoSeguinte: 0.00
          ];
          if(uf == "RJ" && recursoVinculo && recursoVinculo.expressao(~/^254[136].*/).encontrouPadrao()){ valores.valorEmpenhado = valores.valorLiquidado } // Ticket 69420 (Resende ent. 209, 16/11/2026; 17/11/2026 inclui ETI 2546): superavit FUNDEB VAAF/VAAR/ETI (planilhas 4635/4642/4648 e 1757) vai com empenhado = liquidado, igual ao Anexo 08 MDE do Betha
          def content = [
            numeroFuncao: numeroFuncao,
            numeroSubfuncao: numeroSubfuncao,
            recursoVinculo: recursoVinculo,
            numeroNatureza: numeroNatureza,
            descNatureza: descNatureza,
            entidade: mD.entidade.nome?:"",
            exercicio: mD?.empenho?.exercicio?.ano?: mD.exercicio.ano?: "",
            numeroEmpenho: mD.empenho.numeroCadastro.numero?:""
          ]
          descNatureza = descNatureza.replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-')
          if(numeroFuncao == "28" && !validaFuncao28(numeroSubfuncao, recursoVinculo,content)){ //* @CON-122168 -- implementação da validação para a função 28, conforme chamado será necessário considerar a mesma na geração do SIOPE 2025
            continue  
          }
          //* Atribui o valor das informações que serão escritas no CSV          
          //* Valida a natureza da despesa, conforme o ementário disponíbilizado pelo aplicativo do SIOPE
          //* Caso ele não encontre dentro no nosso 'validador' tenta fazer um relacionamento que os analistas de negócio implementaram (conceito do play)
          //* Se mesmo assim ele não encontrar uma natureza a relacionar é gerado um log de erro para o usuário conseguir identificar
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
                    continue; 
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
                  continue;
                }
              }
            }
          }
          //* agrupamento 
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
            valor: mD.empenho.valor?:"",
            recursoVinculo: recursoVinculo
          ];
          
          
          // * 1 - Sempre vamos verificar os marcadores, porque os marcadores são a configuração 'padrão' do SIOPE, e ele tem que prevalecer sobre qualquer coisa configuração, 
          // * isso porque se o cliente quiser fazer uma configuração especifica, ele vai colocar o marcador e ai anula para aquele registro uma configuração estadual da betha.
          // * 2 - Busca de marcadores tem a seguinte ordem: primeiro verificar se o empenho é desdobrado por recurso, depois verifica se o recurso tem marcador, caso não tenha ele busca os marcadores da despesa. 
          // * 3 - Após tentar aplicar uma configuração por marcador e essa tentativa for frustrada, nosso código vai tentar configurar por meio da configuração estadual, 
          // * para aquelas clientes que tiverem essa configuração (SC e PR são padrões da Betha)
          // * 4 - Para as configurações estaduais sempre recomendamos o cliente a não utilizar marcadores nem na despesa nem no recurso, para que a configuração estadual sempre prevaleça  
          // * 5 - O marcador do empenho sempre será verificado separadamente devido a ele ser utilizado para uma terceira camada do SIOPE
          // * 6 - Regra para geração do transporte escolar foi alterado, agora não é mais necessário o marcador e sim a subfuncao 792;
          
          MARCADOR_DESPESA_TEMPO_INTEGRAL = ""
          if(uf in ["SP"] == false){
            MARCADOR_CADASTRO = (mapRecursos[mD.empenho.recursoVinculoDetalhamento.recurso.id]?.marcadores ?: mapRecursos[mD.recurso.id]?.marcadores ?: mapDespesas[mD.despesa.id]?.marcadores ?: "");
            MARCADOR_DESPESA = getMarcador(uf,(mapRecursos[mD.empenho.recursoVinculoDetalhamento.recurso.id]?.numero ?: mapRecursos[mD.recurso.id].numero));
            // println "MARCADOR_DESPESA (v1) : ${MARCADOR_DESPESA}"
            if(setMarcadorFirst(mD.empenho?.marcadores ?: mapRecursos[mD.recurso.id]?.marcadores ?: mapDespesas[mD.despesa.id]?.marcadores ?: "")  == MarcadoresMDE.EDUCACAO_TEMPO_INTEGRAL){
              MARCADOR_DESPESA_TEMPO_INTEGRAL = MarcadoresMDE.EDUCACAO_TEMPO_INTEGRAL.concat(",").concat(MARCADOR_DESPESA); // vamos colocar o marcador do tempo integral na frente para garantir que ele sempre seja a prioridade;
            }  
            // println "MARCADOR_DESPESA_TEMPO_INTEGRAL (v2): ${MARCADOR_DESPESA_TEMPO_INTEGRAL}"
          }else{   
            //TODO: Voltar depois para pensar na implementação para SP         
            MARCADOR_DESPESA = setMarcadorFirst(mD.empenho?.marcadores ?: mapRecursos[mD.recurso.id]?.marcadores ?: mapDespesas[mD.despesa.id]?.marcadores ?: "") // depois de feita essa verificação, seta o marcador primario de acordo com a nossa ordem que implementamos na função SET;
            MARCADOR_CADASTRO = (mD.empenho?.marcadores ?: mapRecursos[mD.recurso.id]?.marcadores ?: mapDespesas[mD.despesa.id]?.marcadores ?: "");
          }          
          
          if(MARCADOR_DESPESA == "MDE: Impostos e transferências destinados MDE" && MARCADOR_CADASTRO == "MDE: Transporte escolar"){            
            MARCADOR_DESPESA = MARCADOR_DESPESA.concat(",").concat(MARCADOR_CADASTRO);
            if(MARCADOR_DESPESA_TEMPO_INTEGRAL != ""){
              MARCADOR_DESPESA_TEMPO_INTEGRAL = MarcadoresMDE.EDUCACAO_TEMPO_INTEGRAL.concat(",").concat(MARCADOR_DESPESA)
            }
          }
          
          // * Processo de classificação do registro para geração do SIOPE
          // * Dúvidas referentes a classificação feita abaixo, conferir o arquivo de log que foi gerado para identificar o empenho que possui duvida e onde ele caiu por meio do idPlanilha
          
          //* Extrai e normaliza lista de marcadores
          def extrairListaMarcadores = { marcadorDespesa ->
            if(marcadorDespesa == "") {
              return [NAO_CONTEM_MARCADOR]
            }
            return marcadorDespesa.dividir(~/,/)
          }
          //* Busca as camadas de forma dinamica
          def classificar = { mapa, listaMarcadores, subfuncao ->
            def atual = mapa
            def caminho = []
            def marcadoresRestantes = listaMarcadores.collect()
            def camada = 0
            
            while (atual instanceof Map) {
              camada++
                // println " && " + marcadoresRestantes.find { atual.containsKey(it) }
                def chave = marcadoresRestantes.find { atual.containsKey(it) }
              ?: (atual.containsKey(subfuncao.toString()) ? subfuncao.toString() : null)
              ?: (atual.containsKey(NAO_CONTEM_MARCADOR) ? NAO_CONTEM_MARCADOR : null)
              // println "## : ${chave}"
              if (!chave) {
                return [caminho: caminho, valor: null, camadaParou: camada, completo: false]
              }
              
              caminho << chave
              marcadoresRestantes -= chave
              atual = atual[chave]
              
              // atual.each{ kk -> 
              //   println "atual: ${kk}"              
              // }
            }
            
            return [caminho: caminho, valor: atual, camadaParou: camada, completo: true]
          }
          
          //* Classifica primeira camada (procura primeiro marcador válido no mapa)
          def classificarPrimeiraCamada = { listaMarcadores ->
            def primeiraCamada = listaMarcadores.find { marcadores[it] } ?: NAO_CONTEM_MARCADOR
            return primeiraCamada
          }
          
          //* Classifica segunda camada (procura em marcadores restantes, depois subfunção, depois padrão)
          def classificarSegundaCamada = { primeiraCamada, listaMarcadores, subfuncao ->
            def marcadoresRestantes = listaMarcadores - primeiraCamada
            
            //* Tenta encontrar em marcadores restantes
            def segundaCamada = marcadoresRestantes.find { marcadores[primeiraCamada][it] }
            if(segundaCamada) return segundaCamada
            
            //* Tenta encontrar pela subfunção
            if(marcadores[primeiraCamada][subfuncao]) return subfuncao
            
            //* Tenta marcador padrão
            if(marcadores[primeiraCamada][NAO_CONTEM_MARCADOR]) return NAO_CONTEM_MARCADOR
            
            return null //* Não encontrou classificação
          }
          
          //* Executar classificação
          def listMarcadores = extrairListaMarcadores(MARCADOR_DESPESA)
          // println "listaMarcadores: ${listMarcadores}"
          // println "Número Subfunção: ${numeroSubfuncao}"
          def classificacao = classificar(marcadores, listMarcadores, numeroSubfuncao)
          // println "Caminho: ${classificacao.caminho}"
          // println "Antigo: ${classificarPrimeiraCamada(listMarcadores)},${classificarSegundaCamada(classificarPrimeiraCamada(listMarcadores), listMarcadores, numeroSubfuncao)}"
          // println "Valor final: ${classificacao.valor}"
          // println "Camada parou: ${classificacao.camadaParou}"
          // println "Completo: ${classificacao.completo}"
          // println "-----------"
          // continue
          // def chavePrimeiraCamada = classificarPrimeiraCamada(listMarcadores)
          // def chaveSegundaCamada = classificarSegundaCamada(chavePrimeiraCamada, listMarcadores, numeroSubfuncao)
          def chavePrimeiraCamada = classificacao.caminho[0] ?: null
          def chaveSegundaCamada  = classificacao.caminho[1] ?: null
          def chaveTerceiraCamada = classificacao.caminho[2] ?: null
          // println "Chave Primeira Camada: ${chavePrimeiraCamada}"
          // println "Chave Segunda Camada: ${chaveSegundaCamada}" 
          // println "Chave Terceira Camada: ${chaveTerceiraCamada}"
          // break
          // suspender('ERROR')
          if(!classificacao.completo){
            def linha =  [
              tipoLog: "ERRO", 
              chavesCamadas: "SEM CHAVES", 
              marcadoresRegistro: MARCADOR_DESPESA, 
              dadosRegistro: String.valueOf(dadosEmpenho), 
              dadosClassificacao: "Não Classificado"
            ]
            listNotClassif << linha
            // println "Não Classificado: ${JSON.escrever(linha)}"
            continue
          }
          
          // //* Validar classificação
          // if(!chaveSegundaCamada) {
          //   def linha =  [
          //     tipoLog: "ERRO", 
          //     chavesCamadas: "SEM CHAVES", 
          //     marcadoresRegistro: MARCADOR_DESPESA, 
          //     dadosRegistro: String.valueOf(dadosEmpenho), 
          //     dadosClassificacao: "Não Classificado"
          //   ]
          //   listNotClassif << linha
          //   // println "Não Classificado: ${JSON.escrever(linha)}"
          //   continue
          // }
          //* Verificação busca os dados do mapa de configurações de marcadores para geração dos arquivos
          // getRegGeracao = marcadores[chavePrimeiraCamada][chaveSegundaCamada]
          getRegGeracao = classificacao.valor
          isMultyList = ((getRegGeracao.size() > 1) ? true : false) //* variavel que mostra se possui quebra de proporção ou não para o registro
          if(isMultyList){            
            def contem4porcento = { valor -> (valor ?: '').contains('4%') }
            def contemTempoIntegral = { valor -> (valor ?: '').contains(MarcadoresMDE.EDUCACAO_TEMPO_INTEGRAL) }
            def MARCADORES_EXTRATURA = [MARCADOR_DESPESA] //contemTempoIntegral(MARCADOR_DESPESA_TEMPO_INTEGRAL) ? [MARCADOR_DESPESA,MARCADOR_DESPESA_TEMPO_INTEGRAL] : [MARCADOR_DESPESA]
            for(MARCADOR_DESPESA_ATUAL in MARCADORES_EXTRATURA){
              // def MAPA_ATUAL = contemTempoIntegral(MARCADOR_DESPESA_ATUAL) ? mapaDespesasTempoIntegral : mapaDespesas
              MAPA_ATUAL = mapaDespesas
              listMarcadores = extrairListaMarcadores(MARCADOR_DESPESA_ATUAL)
              classificacao = classificar(marcadores, listMarcadores, numeroSubfuncao)
              chavePrimeiraCamada = classificacao.caminho[0] ?: null
              chaveSegundaCamada  = classificacao.caminho[1] ?: null
              chaveTerceiraCamada = classificacao.caminho[2] ?: null
              getRegGeracao = classificacao.valor     
              // println "isMultyList: ${isMultyList}"
              def (getRegGeracaoV2, getRegGeracaoV1) = getRegGeracao.split { rr ->
                contem4porcento(rr.marcadores) || contem4porcento(rr.naoConsideraMarcadores)
              }
              //* prioriza quem tem marcador especifico (reg.marcadores) sobre quem nao tem (configuracao generica),
              //* preservando a ordem original dentro de cada grupo (ordenacao estavel)
              getRegGeracaoV1 = getRegGeracaoV1.sort { rr -> (rr.marcadores ?: rr.marcador) ? 0 : 1 }
              isGerouRegistro = false
              def difResult = [valorDotacao: 0.00, valorEmpenhado: 0.00, valorLiquidado: 0.00, valorPago: 0.00, valorOrcadoAnoSeguinte: 0.00 ]
              def percentualAcumulado = 0.00
              // println "listaMarcadores: ${listMarcadores}"
              // println "Número Subfunção: ${numeroSubfuncao}"
              // println "Caminho: ${classificacao.caminho}"
              // println "Valor final: ${JSON.escrever(classificacao.valor)}"
              // println "Camada parou: ${classificacao.camadaParou}"
              // println "Completo: ${classificacao.completo}"
              // println "Chave Primeira Camada: ${chavePrimeiraCamada}"
              // println "Chave Segunda Camada: ${chaveSegundaCamada}" 
              // println "Chave Terceira Camada: ${chaveTerceiraCamada}"
              // println getRegGeracaoV1
              // println "-----------"
              for(reg in getRegGeracaoV1){
                considera = getConsideraMarcador([
                  regMarcador: uf in ["SP"] ? MARCADOR_CADASTRO : MARCADOR_DESPESA_ATUAL, 
                  configMarcador: [considera: reg.marcadores?:reg.marcador?:null, naoConsidera: reg.naoConsideraMarcadores?:null ]
                ])
                println "considera: ${considera} - reg: ${reg} - MARCADOR_DESPESA_ATUAL: ${MARCADOR_DESPESA_ATUAL} - MARCADOR_CADASTRO: ${MARCADOR_CADASTRO}"
                def chegouA100 = false
                  if(considera){
                    isGerouRegistro = true
                    grupo = [instituicao: "1",planilha: reg.planilha,numeroNatureza: NDSiope]
                    marcadorDespesa = verificaMarcadoresRateio(mapDespesas[mD.despesa.id]?.marcadores?:"");
                    marcadorEmpenho = verificaMarcadoresRateio(mD?.empenho?.marcadores?:"");
                    percentual = calcularPercentualPlanilha(reg.tipoPlanilha, marcadorDespesa, marcadorEmpenho, reg.percentual)
                    if(percentual == 0 ){ continue; } //* se o percentual for zero não faz sentido gerar o registro
                    isGerouRegistro = true //! não remover daqui, vai alterar o resultado do log
                    //* aborta (nao aplica mais planilhas) assim que o acumulado atingir 100% do valor aplicativo,
                    //* para nao ultrapassar o valor total do movimento (marcador tem prioridade e ja preenche sozinho)
                    chegouA100 = (Numeros.arredonda(percentualAcumulado + percentual, 2) >= 100)
                    MAPA_ATUAL = inputDadoSiope([
                      natureza: [numeroNatureza: NDSiope, descNatureza: descNatureza],
                      grupo: grupo,
                      movimento: valores,
                      percentual: Numeros.arredonda(percentual,2),
                      mapaDespesas: MAPA_ATUAL,
                      checkDif: difResult,
                      isIndexFinal: chegouA100
                    ])
                    percentualAcumulado = Numeros.arredonda(percentualAcumulado + percentual, 2)
                    // println "Gerou registro para a configuração (v1): ${reg} com percentual: ${percentual}%"
                    if(LOG_REGISTROS){ //* geração de log's
                      arqReg.escrever("PrimeiraCamada: ".concat(chavePrimeiraCamada));
                      arqReg.escrever("SegundaCamada: ".concat(chaveSegundaCamada));
                      arqReg.escrever("TerceiraCamada: ".concat(chaveTerceiraCamada?:""));
                      arqReg.escrever("Marcadores: ".concat("{$MARCADOR_DESPESA_ATUAL}"));
                      arqReg.escrever("Natureza: ".concat(String.valueOf([numeroNatureza: NDSiope, descNatureza: descNatureza])));
                      arqReg.escrever(String.valueOf(((valores.valorDotacao != 0) ? ((valores.valorDotacao * percentual)/100) : 0.00)));
                      arqReg.escrever(String.valueOf(((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)));
                      arqReg.escrever(String.valueOf(((valores.valorLiquidado != 0) ? ((valores.valorLiquidado * percentual)/100) : 0.00)));
                      arqReg.escrever(String.valueOf(((valores.valorPago != 0) ? ((valores.valorPago * percentual)/100) : 0.00)));
                      arqReg.escrever("DadosEmpenho: ".concat(String.valueOf(dadosEmpenho)));
                      arqReg.escrever("DadosDespesa: ".concat(String.valueOf("{numero: ${mapDespesas[mD.despesa.id]?.numero}, natureza: ${mapNaturezasDespesa[mD.despesa.natureza.id]?.numero} }")));
                      arqReg.escrever("idPlanilha: ".concat(String.valueOf(reg.planilha)));
                      arqReg.novaLinha();
                      Logger.add([
                        logger: "camada1${contemTempoIntegral(MARCADOR_DESPESA_ATUAL) ? 'TempoIntegral' : 'Normal'}",
                        chavePrimeiraCamada: chavePrimeiraCamada,
                        chaveSegundaCamada: chaveSegundaCamada,
                        chaveTerceiraCamada: chaveTerceiraCamada,
                        despesaId : mD.despesa.id,
                        naturezaDespesa: numeroNatureza,
                        subfuncao: numeroSubfuncao,
                        recursoVinculo: recursoVinculo,
                        empenho: dadosEmpenho.numero,
                        empenhoId: mD.empenho.id,
                        fonteId: mD.id,
                        valores : valores ,
                        valorEmpenhado: valores.valorEmpenhado,
                        percentual: Numeros.arredonda(percentual,2),
                        valorAplicado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * Numeros.arredonda(percentual,2))/100) : 0.00),
                        valorAplicadoDotacao : ((valores.valorDotacao != 0) ? ((valores.valorDotacao * Numeros.arredonda(percentual,2))/100) : 0.00),
                        vlrSaidaMap: MAPA_ATUAL[grupo]?.despesasEmpenhadas?:0,
                        marcadorDespesa: MARCADOR_DESPESA_ATUAL,
                        marcadorDespesaAuxiliar: marcadorDespesa,
                        marcadorCadastro: MARCADOR_CADASTRO,
                        marcadorEmpenhoAuxiliar: marcadorEmpenho, 
                        planilha: reg.planilha
                      ])
                    }
                    if(LOG_TOTALIZADORES && !contemTempoIntegral(MARCADOR_DESPESA_ATUAL)){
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
                      if(chaveTerceiraCamada){
                        if(newMapTotalDespTerceiraCamada[chaveTerceiraCamada]){
                          newMapTotalDespTerceiraCamada[chaveTerceiraCamada] << [valorEmpenhado: newMapTotalDespTerceiraCamada[chaveTerceiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                        }else{
                          newMapTotalDespTerceiraCamada[chaveTerceiraCamada] = [valorEmpenhado: ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                        }
                      }
                      
                    } //* fim dos log's
                  }else{
                    // Logger.add([
                    //   logger: "registroNaoGerado",
                    //   chavePrimeiraCamada: chavePrimeiraCamada,
                    //   chaveSegundaCamada: chaveSegundaCamada,
                    //   chaveTerceiraCamada: chaveTerceiraCamada,
                    //   subfuncao: numeroSubfuncao,
                    //   recursoVinculo: recursoVinculo,
                    //   empenho: dadosEmpenho.numero,
                    //   empenhoId: mD.empenho.id,
                    //   fonteId: mD.id,
                    //   valorEmpenhado: valores.valorEmpenhado,
                    //   percentual: 0,
                    //   valorAplicado : 0.00,
                    //   vlrSaidaMap: 0.00,
                    //   marcadorDespesa: MARCADOR_DESPESA,
                    //   marcadorDespesaAuxiliar: "",
                    //   marcadorCadastro: MARCADOR_CADASTRO,
                    //   marcadorEmpenhoAuxiliar: "",
                    //   planilha: reg.planilha
                    // ])
                    // println "[ALERTA] -- Não gera (normal): ${reg}"
                    continue
                  }
                if(chegouA100){
                  break //* ja atingiu 100% do valor aplicativo, aborta o restante das planilhas (ex.: as sem marcador)
                }
              }
              
              
              //* Depois de interar sobre todas as configurações, caso nenhum registro tenha sido gerado, gerar um registro no log para aquele empenho
              if(!isGerouRegistro && valores.valorEmpenhado != 0.00){
                listNotClassif << [tipoLog: "ERRO", chavesCamadas: "$chavePrimeiraCamada - $chaveSegundaCamada - $chaveTerceiraCamada", marcadoresRegistro: listMarcadores.join(","), dadosRegistro: String.valueOf(dadosEmpenho), dadosClassificacao: String.valueOf(getRegGeracao[0])]
                Logger.add([
                  logger: "registroNaoClassificado",
                  chavePrimeiraCamada: chavePrimeiraCamada,
                  chaveSegundaCamada: chaveSegundaCamada,
                  chaveTerceiraCamada: chaveTerceiraCamada,
                  subfuncao: numeroSubfuncao,
                  recursoVinculo: recursoVinculo,
                  empenho: dadosEmpenho.numero,
                  empenhoId: mD.empenho.id,
                  fonteId: mD.id,
                  valorEmpenhado: valores.valorEmpenhado,
                  percentual: 0,
                  valorAplicado : 0.00,
                  vlrSaidaMap: 0.00,
                  marcadorDespesa: MARCADOR_DESPESA,
                  marcadorDespesaAuxiliar: "",
                  marcadorCadastro: MARCADOR_CADASTRO,
                  marcadorEmpenhoAuxiliar: "",
                  planilha: "",
                  estruturaAplicativo1: getRegGeracaoV1,
                  estruturaAplicativo2: getRegGeracaoV2
                ])
                continue
              }
              if(!isGerouRegistro){
                println "Registro não movimentado ${mD.empenho.id}."
                continue
              }
              if(contemTempoIntegral(MARCADOR_DESPESA_ATUAL)){ //! caso tenham tempo integral não tem que gerar 4%
                continue
              }
              //* segunda etapa para pegar o 4%, iniciando todas as variaveis novamente para não misturar com a primeira etapa
              difResult = [valorDotacao: 0.00, valorEmpenhado: 0.00, valorLiquidado: 0.00, valorPago: 0.00, valorOrcadoAnoSeguinte: 0.00 ]
              max = getRegGeracaoV2.size()
              min = 0
              isGerouRegistro = false
              for(reg in getRegGeracaoV2){
                considera = getConsideraMarcador([
                  regMarcador: uf in ["SP"] ? MARCADOR_CADASTRO : MARCADOR_DESPESA, 
                  configMarcador: [considera: reg.marcadores?:reg.marcador?:null, naoConsidera: reg.naoConsideraMarcadores?:null ]
                ])
                min++
                  if(considera){
                    isGerouRegistro = true
                    grupo = [instituicao: "1",planilha: reg.planilha,numeroNatureza: NDSiope]
                    marcadorDespesa = verificaMarcadoresRateio(mapDespesas[mD.despesa.id]?.marcadores?:"");
                    marcadorEmpenho = verificaMarcadoresRateio(mD?.empenho?.marcadores?:"");
                    percentual = calcularPercentualPlanilha(reg.tipoPlanilha, marcadorDespesa, marcadorEmpenho, reg.percentual)
                    if(percentual == 0 ){ continue; } //* se o percentual for zero não faz sentido gerar o registro
                    // println "mapaDespesas4porcento ANTES: ${mapaDespesas4porcento}"
                    mapaDespesas4porcento = inputDadoSiope([
                      natureza: [numeroNatureza: NDSiope, descNatureza: descNatureza],
                      grupo: grupo,
                      movimento: valores,
                      percentual: Numeros.arredonda(percentual,2),
                      mapaDespesas: mapaDespesas4porcento,
                      checkDif: difResult,
                      isIndexFinal: ((max == min) ? true : false)
                    ])
                    // println "mapaDespesas4porcento DEPOIS: ${mapaDespesas4porcento}"
                    // println "Gerou registro para a configuração (v2): ${reg} com percentual: ${percentual}%"
                    if(LOG_REGISTROS){ //* geração de log's
                      arqReg.escrever("PrimeiraCamada: (4%) ".concat(chavePrimeiraCamada));
                      arqReg.escrever("SegundaCamada: (4%)  ".concat(chaveSegundaCamada));
                      arqReg.escrever("TerceiraCamada: (4%) ".concat(chaveTerceiraCamada?:""));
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
                      Logger.add([
                        logger: "camada4%",
                        chavePrimeiraCamada: chavePrimeiraCamada,
                        chaveSegundaCamada: chaveSegundaCamada,
                        chaveTerceiraCamada: chaveTerceiraCamada,
                        subfuncao: numeroSubfuncao,
                        recursoVinculo: recursoVinculo,
                        empenho: dadosEmpenho.numero,
                        empenhoId: mD.empenho.id,
                        fonteId: mD.id,
                        valorEmpenhado: valores.valorEmpenhado,
                        percentual: Numeros.arredonda(percentual,2),
                        valorAplicado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * Numeros.arredonda(percentual,2))/100) : 0.00),
                        vlrSaidaMap: mapaDespesas4porcento[grupo]?.despesasEmpenhadas?:0,
                        marcadorDespesa: MARCADOR_DESPESA,
                        marcadorDespesaAuxiliar: marcadorDespesa,
                        marcadorCadastro: MARCADOR_CADASTRO,
                        marcadorEmpenhoAuxiliar: marcadorEmpenho,
                        planilha: reg.planilha,
                        estruturaAplicativo: reg
                      ])
                    }
                    //* não precisa alimentar os totalizadores
                  }else{
                    Logger.add([
                      logger: "registroNaoGerado4%",
                      chavePrimeiraCamada: chavePrimeiraCamada,
                      chaveSegundaCamada: chaveSegundaCamada,
                      chaveTerceiraCamada: chaveTerceiraCamada,
                      subfuncao: numeroSubfuncao,
                      recursoVinculo: recursoVinculo,
                      empenho: dadosEmpenho.numero,
                      empenhoId: mD.empenho.id,
                      fonteId: mD.id,
                      valorEmpenhado: valores.valorEmpenhado,
                      percentual: 0,
                      valorAplicado : 0.00,
                      vlrSaidaMap: 0.00,
                      marcadorDespesa: MARCADOR_DESPESA,
                      marcadorDespesaAuxiliar: "",
                      marcadorCadastro: MARCADOR_CADASTRO,
                      marcadorEmpenhoAuxiliar: "",
                      planilha: reg.planilha,
                      estruturaAplicativo: getRegGeracao
                    ])
                    // println "[ALERTA] -- Não gera (4%): ${reg}"
                    continue
                  }
                //TODO: ARRUMAR AQUI, sempre que entrou no primeiro registro com marcador 70% (4%) está dando problema!
                if(percentual == 100){
                  break
                }
              }
            }
            
          }else{
            if(!getRegGeracao[0].marcadores && !getRegGeracao[0].naoConsideraMarcadores){ // caso os dois campos do mapa de configuração forem nulos posso gerar o registro no arquivo sem mais verificações
              grupo = [instituicao: "1", planilha: getRegGeracao[0].planilha, numeroNatureza: NDSiope]
              
              marcadorDespesa = verificaMarcadoresRateio(mapDespesas[mD.despesa.id]?.marcadores?:"");
              marcadorEmpenho = verificaMarcadoresRateio(mD?.empenho?.marcadores?:"");
              
              percentual = calcularPercentualPlanilha(getRegGeracao[0].tipoPlanilha, marcadorDespesa, marcadorEmpenho, getRegGeracao[0].percentual)
              
              mapaDespesas = inputDadoSiope([
                natureza: [numeroNatureza: NDSiope, descNatureza: descNatureza],
                grupo: grupo,
                movimento: valores,
                percentual: percentual, 
                mapaDespesas: mapaDespesas
              ])
              
              if(LOG_REGISTROS){ //* geração de log's
                arqReg.escrever("PrimeiraCamada: ".concat(chavePrimeiraCamada));
                arqReg.escrever("SegundaCamada: ".concat(chaveSegundaCamada));
                arqReg.escrever("TerceiraCamada: ".concat(chaveTerceiraCamada?:""));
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
                Logger.add([
                  logger: "camada2",
                  chavePrimeiraCamada: chavePrimeiraCamada,
                  chaveSegundaCamada: chaveSegundaCamada,
                  chaveTerceiraCamada: chaveTerceiraCamada,
                  subfuncao: numeroSubfuncao,
                  recursoVinculo: recursoVinculo,
                  empenho: dadosEmpenho.numero,
                  empenhoId: mD.empenho.id,
                  fonteId: mD.id,
                  valorEmpenhado: valores.valorEmpenhado,
                  percentual: Numeros.arredonda(percentual,2),
                  valorAplicado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * Numeros.arredonda(percentual,2))/100) : 0.00),
                  vlrSaidaMap: mapaDespesas[grupo]?.despesasEmpenhadas?:0,
                  marcadorDespesa: MARCADOR_DESPESA,
                  marcadorDespesaAuxiliar: marcadorDespesa,
                  marcadorCadastro: MARCADOR_CADASTRO,
                  marcadorEmpenhoAuxiliar: marcadorEmpenho,
                  planilha: getRegGeracao[0].planilha,
                ])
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
                if(chaveTerceiraCamada){
                  if(newMapTotalDespTerceiraCamada[chaveTerceiraCamada]){
                    newMapTotalDespTerceiraCamada[chaveTerceiraCamada] << [valorEmpenhado: newMapTotalDespTerceiraCamada[chaveTerceiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                  }else{
                    newMapTotalDespTerceiraCamada[chaveTerceiraCamada] = [valorEmpenhado: ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                  }
                }
              } //* fim dos log's
            }else{ //* caso os campos 'marcadores' ou 'naoConsideraMarcadores' for diferente de nulo temos que fazer verificações antes de gerar
              considera = getConsideraMarcador([regMarcador: MARCADOR_DESPESA, configMarcador: [considera: getRegGeracao[0].marcadores?:getRegGeracao[0].marcador, naoConsidera : getRegGeracao[0].naoConsideraMarcadores ]])
              if(considera){
                grupo = [instituicao: "1", planilha: getRegGeracao[0].planilha, numeroNatureza: NDSiope]
                
                marcadorDespesa = verificaMarcadoresRateio(mapDespesas[mD.despesa.id]?.marcadores?:"");
                marcadorEmpenho = verificaMarcadoresRateio(mD?.empenho?.marcadores?:"");
                
                percentual = calcularPercentualPlanilha(getRegGeracao[0].tipoPlanilha, marcadorDespesa, marcadorEmpenho, getRegGeracao[0].percentual)
                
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
                  arqReg.escrever("TerceiraCamada: ".concat(chaveTerceiraCamada ?: ""));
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
                  Logger.add([
                    logger: "camada3",
                    chavePrimeiraCamada: chavePrimeiraCamada,
                    chaveSegundaCamada: chaveSegundaCamada,
                    chaveTerceiraCamada: chaveTerceiraCamada,
                    subfuncao: numeroSubfuncao,
                    recursoVinculo: recursoVinculo,
                    empenho: dadosEmpenho.numero,
                    empenhoId: mD.empenho.id,
                    fonteId: mD.id,
                    valorEmpenhado: valores.valorEmpenhado,
                    percentual: Numeros.arredonda(percentual,2),
                    valorAplicado : ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * Numeros.arredonda(percentual,2))/100) : 0.00),
                    vlrSaidaMap: mapaDespesas[grupo]?.despesasEmpenhadas?:0,
                    marcadorDespesa: MARCADOR_DESPESA,
                    marcadorDespesaAuxiliar: marcadorDespesa,
                    marcadorCadastro: MARCADOR_CADASTRO,
                    marcadorEmpenhoAuxiliar: marcadorEmpenho,
                    planilha: getRegGeracao[0].planilha
                  ])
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
                  if(chaveTerceiraCamada){
                    if(newMapTotalDespTerceiraCamada[chaveTerceiraCamada]){
                      newMapTotalDespTerceiraCamada[chaveTerceiraCamada] << [valorEmpenhado: newMapTotalDespTerceiraCamada[chaveTerceiraCamada].valorEmpenhado + ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]  
                    }else{
                      newMapTotalDespTerceiraCamada[chaveTerceiraCamada] = [valorEmpenhado: ((valores.valorEmpenhado != 0) ? ((valores.valorEmpenhado * percentual)/100) : 0.00)]
                    }
                  }
                } //* fim dos log's
              }else{
                println "[ALERTA] - Não considera: ${reg}"
                //* registro não será gerado por alguma configuração adicional não atendida, gerar log...
                if(valores.valorEmpenhado != 0.00){
                  listNotClassif << [tipoLog: "ALERTA", chavesCamadas: "$chavePrimeiraCamada - $chaveSegundaCamada", marcadoresRegistro: listMarcadores.join(","), dadosRegistro: String.valueOf(dadosEmpenho), dadosClassificacao: String.valueOf(getRegGeracao[0])]
                }
              }
            }
          }
          // println "## Gerando registro publico alvo para o empenho: ${mD.empenho.id} - ${mD.empenho.numeroCadastro.numero}"
          //* Rateio do Publico Alvo
          if(Matriculas.Parametros.gerarPublicoAlvo){
            if(marcadoresPublicoAlvo[chavePrimeiraCamada]){
              if(marcadoresPublicoAlvo[chavePrimeiraCamada][chaveSegundaCamada]){
                def lRateioPublicoAlvo = marcadoresPublicoAlvo[chavePrimeiraCamada][chaveSegundaCamada]
                // println "@@ ${chavePrimeiraCamada}|${chaveSegundaCamada}"
                // lRateioPublicoAlvo.each{ ee -> 
                //   println JSON.escrever(ee)
                // }
                lRateioPublicoAlvo = lRateioPublicoAlvo.findAll{pa -> pa.percentual > 0}
                if(lRateioPublicoAlvo.size() > 0){
                  geraRegistrosPublicoAlvo(
                    lRateioPublicoAlvo,
                    NDSiope,
                    descNatureza,
                    valores,
                    [
                      logger: "publicoAlvo",
                      chavePrimeiraCamada: chavePrimeiraCamada,
                      chaveSegundaCamada: chaveSegundaCamada,
                      chaveTerceiraCamada: chaveTerceiraCamada,
                      subfuncao: numeroSubfuncao,
                      recursoVinculo: recursoVinculo,
                      empenho: dadosEmpenho.numero,
                      empenhoId: mD.empenho.id,
                      fonteId: mD.id,
                      valorEmpenhado: valores.valorEmpenhado,
                      marcadorDespesa: marcadorDespesa,
                      marcadorDespesaAuxiliar: marcadorDespesa,
                      marcadorCadastro: MARCADOR_CADASTRO,
                      marcadorEmpenhoAuxiliar: marcadorEmpenho,
                    ]
                  )
                }else{
                  Logger.add([
                    logger: "publicoAlvoSemRateio",
                    motivo: "Nenhum rateio com percentual > 0 para a chave (ex-continue, não interrompe mais os blocos seguintes)",
                    chavePrimeiraCamada: chavePrimeiraCamada,
                    chaveSegundaCamada: chaveSegundaCamada,
                    chaveTerceiraCamada: chaveTerceiraCamada,
                    subfuncao: numeroSubfuncao,
                    recursoVinculo: recursoVinculo,
                    empenho: dadosEmpenho.numero,
                    empenhoId: mD.empenho.id,
                    fonteId: mD.id
                  ])
                }
              }else{
                println "[ERRO] - (v2) Não foi possível localizar a configuração de público alvo para o registro abaixo: ${mD.empenho.id}|${chavePrimeiraCamada}|${chaveSegundaCamada}";
              }
            }else{
              println "[ERRO] - (v1) Não foi possível localizar a configuração de público alvo para o registro abaixo: ${mD.empenho.id}|${chavePrimeiraCamada}|${chaveSegundaCamada}";
            }
          }
          
          //* Rateio Atendimento Especializado
          if(Matriculas.Parametros.gerarAtendimentoEspecializado){
            if(marcadoresAtendimentoEspecializado[chavePrimeiraCamada]){
              if(marcadoresAtendimentoEspecializado[chavePrimeiraCamada][chaveSegundaCamada]){
                def lRateioAtendimentoEspecializado = marcadoresAtendimentoEspecializado[chavePrimeiraCamada][chaveSegundaCamada]
                lRateioAtendimentoEspecializado = lRateioAtendimentoEspecializado.findAll{pa -> pa.percentual > 0}
                // println "@@ ${chavePrimeiraCamada}|${chaveSegundaCamada}"
                // lRateioAtendimentoEspecializado.each{ ee -> 
                //   println JSON.escrever(ee)
                // }
                if(lRateioAtendimentoEspecializado.size() > 0){
                  geraRegistrosAEE(
                    lRateioAtendimentoEspecializado, 
                    NDSiope,
                    descNatureza, 
                    valores,
                    [
                      logger: "AEE",
                      chavePrimeiraCamada: chavePrimeiraCamada,
                      chaveSegundaCamada: chaveSegundaCamada,
                      chaveTerceiraCamada: chaveTerceiraCamada,
                      subfuncao: numeroSubfuncao,
                      recursoVinculo: recursoVinculo,
                      empenho: dadosEmpenho.numero,
                      empenhoId: mD.empenho.id,
                      fonteId: mD.id,
                      valorEmpenhado: valores.valorEmpenhado,
                      marcadorDespesa: marcadorDespesa,
                      marcadorDespesaAuxiliar: marcadorDespesa,
                      marcadorCadastro: MARCADOR_CADASTRO,
                      marcadorEmpenhoAuxiliar: marcadorEmpenho, 
                    ]
                  )
                }else{
                  Logger.add([
                    logger: "AEESemRateio",
                    motivo: "Nenhum rateio com percentual > 0 para a chave (ex-continue, não interrompe mais os blocos seguintes)",
                    chavePrimeiraCamada: chavePrimeiraCamada,
                    chaveSegundaCamada: chaveSegundaCamada,
                    chaveTerceiraCamada: chaveTerceiraCamada,
                    subfuncao: numeroSubfuncao,
                    recursoVinculo: recursoVinculo,
                    empenho: dadosEmpenho.numero,
                    empenhoId: mD.empenho.id,
                    fonteId: mD.id
                  ])
                }
              }else{
                println "[ERRO] - (v2) Não foi possível localizar a configuração de atendimento especializado para o registro abaixo: ${mD.empenho.id}|${chavePrimeiraCamada}|${chaveSegundaCamada}";
              }
            }else{
              println "[ERRO] - (v1) Não foi possível localizar a configuração de atendimento especializado para o registro abaixo: ${mD.empenho.id}|${chavePrimeiraCamada}|${chaveSegundaCamada}";
            }
          }
          
          //* Rateio do Tempo Integral
          if(Matriculas.Parametros.gerarTempoIntegral){
            //println "Tempo Integral Primeira Camada: ${chavePrimeiraCamada}"
            if(marcadoresTempoIntegral[chavePrimeiraCamada]){
              //println "Tempo Integral Segunda Camada: ${chaveSegundaCamada}"
              if(marcadoresTempoIntegral[chavePrimeiraCamada][chaveSegundaCamada]){
                def lRateioTempoIntegral = marcadoresTempoIntegral[chavePrimeiraCamada][chaveSegundaCamada]
                lRateioTempoIntegral = lRateioTempoIntegral.findAll{pa -> pa.percentual > 0}
                // println "@@ ${chavePrimeiraCamada}|${chaveSegundaCamada}"
                // lRateioTempoIntegral.each{ ee -> 
                //   println JSON.escrever(ee)
                // }
                if(lRateioTempoIntegral.size() > 0){
                  geraRegistrosTempoIntegral(
                    lRateioTempoIntegral, 
                    NDSiope,
                    descNatureza, 
                    valores,
                    [
                      logger: "tempoIntegral",
                      chavePrimeiraCamada: chavePrimeiraCamada,
                      chaveSegundaCamada: chaveSegundaCamada,
                      chaveTerceiraCamada: chaveTerceiraCamada,
                      subfuncao: numeroSubfuncao,
                      recursoVinculo: recursoVinculo,
                      empenho: dadosEmpenho.numero,
                      empenhoId: mD.empenho.id,
                      fonteId: mD.id,
                      valorEmpenhado: valores.valorEmpenhado,
                      percentual: 0,
                      valorAplicado : 0,
                      vlrSaidaMap: 0,
                      marcadorDespesa: marcadorDespesa,
                      marcadorDespesaAuxiliar: marcadorDespesa,
                      marcadorCadastro: MARCADOR_CADASTRO,
                      marcadorEmpenhoAuxiliar: marcadorEmpenho, 
                      planilha: 0,
                      estruturaAplicativo: 0
                    ]
                  )
                }else{
                  continue
                }
              }else{
                println "[ERRO] - (v4) Não foi possível localizar a configuração de tempo integral para o registro abaixo: ${mD.empenho.id}|${chavePrimeiraCamada}|${chaveSegundaCamada}";
                continue
              }
            }else{
              println "[ERRO] - (v3) Não foi possível localizar a configuração de tempo integral para o registro abaixo: ${mD.empenho.id}|${chavePrimeiraCamada}|${chaveSegundaCamada}";
            }
          } 
        }
      }
    }
    
    // println "====================================="
    // println "DADOS MAP DESPESAS SISTEMA"
    // println "====================================="
    def mm = mapaDespesas.collect{
      it.value.put('natureza',it.key.numeroNatureza)
      return it.value
    }
    // println "@@Executando processo de agrupamento..."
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
    
    println "@@Executando processo de ajuste... Chaves -- ${DESPESAS_SISTEMA.keySet()}"
    
    for (rr in DESPESAS_SISTEMA) {
      // println "## Chave: ${rr.key}"
      
      if (!agrupadoESomado[rr.key]) {
        continue
      }
      
      def ln = [
        "dotacao" : [
          "sistema": rr.value.valorDotacao,
          "siope" : agrupadoESomado[rr.key].dotacaoAtualizada,
          "diff"  : (agrupadoESomado[rr.key].dotacaoAtualizada - rr.value.valorDotacao) != 0.00
        ],
        "empenhado" : [
          "sistema" : rr.value.valorEmpenhado,
          "siope"   : agrupadoESomado[rr.key].despesasEmpenhadas,
          "diff"    : (agrupadoESomado[rr.key].despesasEmpenhadas - rr.value.valorEmpenhado) != 0.00
        ],
        "liquidado": [
          "sistema": rr.value.valorLiquidado,
          "siope"  : agrupadoESomado[rr.key].despesasLiquidadas,
          "diff"   : (agrupadoESomado[rr.key].despesasLiquidadas - rr.value.valorLiquidado) != 0.00
        ],
        "pago": [
          "sistema": rr.value.valorPago,
          "siope"  : agrupadoESomado[rr.key].despesasPagas,
          "diff"   : (agrupadoESomado[rr.key].despesasPagas - rr.value.valorPago) != 0.00
        ]
      ]
      
      def ehProblema = ln.dotacao.diff || ln.empenhado.diff || ln.liquidado.diff || ln.pago.diff
      
      if (!ehProblema) {
        continue
      }
      
      // println "@@ (2) Existe um problema na chave ${rr.key} - ${rr.value} -- ${agrupadoESomado[rr.key]}"
      
      def atualizaDotacao   = (agrupadoESomado[rr.key].dotacaoAtualizada  - rr.value.valorDotacao)      * -1
      def atualizaEmpenhado = (agrupadoESomado[rr.key].despesasEmpenhadas - rr.value.valorEmpenhado)    * -1
      def atualizaLiquidado = (agrupadoESomado[rr.key].despesasLiquidadas - rr.value.valorLiquidado)    * -1
      def atualizaPago      = (agrupadoESomado[rr.key].despesasPagas      - rr.value.valorPago)         * -1
      
      def query = mapaDespesas.findAll { next -> next.key.numeroNatureza.take(2) == rr.key }
      
      // println "@@ (3) -- Buscando no mapa de despesas, naturezas que iniciam com a chave que existe o problema:"
      
      // if (!query) {
      //   println "@@ (3.1) Nenhuma natureza encontrada em mapaDespesas para a chave ${rr.key} — não há como ajustar."
      //   continue
      // }
      
      // query.each { k, v ->
      //   println "@@ ...... Natureza encontrada: ${k} - ${v}"
      // }
      
      def reg = null
      
      // DOTACAO
      if (ln.dotacao.diff) {
        reg = query.find { next -> (next?.value?.dotacaoAtualizada ?: 0) > 0 }
        if (!reg) {
          // println "@@ [WARN] Não encontrei registro com dotacaoAtualizada > 0 para ajustar (chave ${rr.key})"
        } else if (mapaDespesas[reg.key]) {
          mapaDespesas[reg.key].put(
            'dotacaoAtualizada',
            Numeros.arredonda(
              (mapaDespesas[reg.key].dotacaoAtualizada ?: 0) + (atualizaDotacao ?: 0),
              2
            )
          )
        }
      }
      
      // EMPENHADO
      if (ln.empenhado.diff) {
        reg = (reg?.value?.despesasEmpenhadas ?: 0) > 0 ? reg :
        query.find { next -> (next?.value?.despesasEmpenhadas ?: 0) > 0 }
        
        if (!reg) {
          // println "@@ [WARN] Não encontrei registro com despesasEmpenhadas > 0 para ajustar (chave ${rr.key})"
        } else if (mapaDespesas[reg.key]) {
          mapaDespesas[reg.key].put(
            'despesasEmpenhadas',
            Numeros.arredonda(
              (mapaDespesas[reg.key].despesasEmpenhadas ?: 0) + (atualizaEmpenhado ?: 0),
              2
            )
          )
        }
      }
      
      // LIQUIDADO
      if (ln.liquidado.diff) {
        // println "@@ (4) - Processando ajuste de liquidado..."
        // println "@@ (5) - Atualiza Liquidado: ${atualizaLiquidado}"
        
        reg = (reg?.value?.despesasLiquidadas ?: 0) > 0 ? reg :
        query.find { next -> (next?.value?.despesasLiquidadas ?: 0) > 0 }
        
        // println "@@ (6) - Condição para verificar se existe a variavel reg e se o mapaDespesas possui a chave da reg"
        
        if (reg && mapaDespesas[reg.key]) {
          // println "@@ (7) - Antes da atualização: ${(mapaDespesas[reg.key]?.despesasLiquidadas ?: 0)} + ${(atualizaLiquidado ?: 0)}"
          mapaDespesas[reg.key].put(
            'despesasLiquidadas',
            Numeros.arredonda(
              ((mapaDespesas[reg.key]?.despesasLiquidadas ?: 0) + (atualizaLiquidado ?: 0)),
              2
            )
          )
        } else {
          println "@@ [WARN] Não foi possível ajustar liquidado para chave ${rr.key} (reg ou mapaDespesas[reg.key] nulo)"
        }
        
        // println "@@ (8) - Finalizou ajuste de liquidado."
      }
      
      // PAGO
      if (ln.pago.diff) {
        reg = (reg?.value?.despesasPagas ?: 0) > 0 ? reg :
        query.find { next -> (next?.value?.despesasPagas ?: 0) > 0 }
        
        if (!reg) {
          // println "@@ [WARN] Não encontrei registro com despesasPagas > 0 para ajustar (chave ${rr.key})"
        } else if (mapaDespesas[reg.key]) {
          mapaDespesas[reg.key].put(
            'despesasPagas',
            Numeros.arredonda(
              (mapaDespesas[reg.key].despesasPagas ?: 0) + (atualizaPago ?: 0),
              2
            )
          )
        }
      }
    }
    
    // println "@@Executando processo de geração do CSV final..."
    //* Percorre os dados gerados e adiciona-os ao CSV
    mapaDespesas.sort{ it.key.planilha }.each{ k, v ->
      if(v.dotacaoAtualizada != 0 || v.despesasEmpenhadas != 0 || v.despesasLiquidadas != 0 || v.despesasPagas != 0 /*|| v.despOrcadaAnoSeguinte != 0*/){
        // println "registros para gerar CSV: ${k} - ${v}"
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
    
    //* Percorre os dados gerados e adiciona-os ao CSV (4%)
    mapaDespesas4porcento.sort{ it.key.planilha }.each{ k, v ->
      if(v.dotacaoAtualizada != 0 || v.despesasEmpenhadas != 0 || v.despesasLiquidadas != 0 || v.despesasPagas != 0 /*|| v.despOrcadaAnoSeguinte != 0*/){
        // println "registros para gerar CSV: ${k} - ${v}"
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
    //* Percorre os dados gerados e adiciona-os ao CSV (Tempo Integral)
    mapaDespesasTempoIntegral.sort{ it.key.planilha }.each{ k, v ->
      if(v.dotacaoAtualizada != 0 || v.despesasEmpenhadas != 0 || v.despesasLiquidadas != 0 || v.despesasPagas != 0 /*|| v.despOrcadaAnoSeguinte != 0*/){
        // println "registros para gerar CSV: ${k} - ${v}"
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
    
    
    // println "@@Executando processo de geração do CSV final..."
    //* Percorre os dados gerados e adiciona-os ao CSV (Publico Alvo)
    mapaDespesasPublicoAlvo.sort{ it.key.planilha }.each{ k, v ->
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
    
    // println "@@Executando processo de geração do CSV final..."
    //* Percorre os dados gerados e adiciona-os ao CSV (Publico Alvo)
    mapaDespesasAEE.sort{ it.key.planilha }.each{ k, v ->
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
    
    //* Adiciona os erros de tradução de natureza ao log de forma simplificada
    mapaErroTradNatureza.each { k, v ->
      def ln = [
        "ERRO",
        "Traduzir Natureza",
        "Não foi encontrada uma tradução DE-PARA para a natureza $k.numeroNatureza - ${k.descNatureza.replace('–','-').replace(BaseCodec.padrao64().decodifica('4oCT','UTF-8').texto(),'-' )}"
      ]
      // println ln
      escreverLog(ln);
    }
    
    //* gerando log de classficação dos registros..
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
  } //* fim da closure que gera os dados para o SIOPE;
  
  if(GERAR_RECEITA){
    buscaBalanceteReceita();
  }
  
  if(GERAR_DESPESA){
    buscaBalanceteDespesa();
  }
  
  if(GERA_REMUNERACAO){
    RemuneracaoProfissional.gerar(parametroExercicio, parametroPeriodo, arquivoCSV, getMarcador, uf, escreverLog)
  }
  
  // * INFORMAÇÕES COMPLEMENTARES ANEXO 8
  
  
  if(GERA_LRF){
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
      matriculasEducacaoInfantilCreche: Matriculas.Consolidado.Creche,
      matriculasEducacaoInfantilPreEscola: Matriculas.Consolidado.PreEscola , 
      matriculasEnsinoFundamental: Matriculas.Consolidado.EnsinoFundamental , 
      matriculasEnsinoMedio: Matriculas.Consolidado.EnsinoMedio , 
      matriculasEnsinoProfissional: Matriculas.Consolidado.EnsinoProfissional , 
      matriculasEnsinoSuperior: Matriculas.Consolidado.EnsinoSuperior , 
      matriculasEducacaoJovensAdultos: Matriculas.Consolidado.JovensAdultos , 
      matriculasEducacaoEspecial: Matriculas.Consolidado.EducacaoEspecial  
    ]
    AN8.relatorioExecutar(param,arquivoCSV)
  }
  
  // * Geração dos Arquivos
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
  if(LOG_REGISTROS){
    def aLogger = Arquivo.novo("Logger.json",'txt')	
    aLogger.escrever("[\n ${Logger.collect{JSON.escrever(it)}.join(',\n') } \n]")
    Resultado.arquivo(aLogger)
    
    Resultado.arquivo(arqReg)
  }
  Resultado.arquivo(arquivoCSV);
  
  //* Gerar totalizadores no console dos scripts
  if(LOG_TOTALIZADORES){
    println "****************************************************************"
    println "          TOTALIZADORES POR MARCADOR            "
    println "****************************************************************"
    totalEmpenhado = 0.00
    newMapTotalDesp.each{k,v ->
      totalEmpenhado += v.valorEmpenhado
      println "$k -> ${escreveNumero(v.valorEmpenhado)}"
    }
    println "****************************************************************"
    println "Total geral: ${escreveNumero(totalEmpenhado)}"
    println "****************************************************************"
    println "          TOTALIZADORES POR SEGUNDA CAMADA            "
    println "****************************************************************"
    totalEmpenhado = 0.00
    newMapTotalDespSegundaCamada.each{k,v -> 
      totalEmpenhado += v.valorEmpenhado
      println "$k -> ${escreveNumero(v.valorEmpenhado)}"
    }
    println "****************************************************************"
    println "Total geral: ${escreveNumero(totalEmpenhado)}"
    println "****************************************************************"
    println "          TOTALIZADORES POR TERCEIRA CAMADA            "
    println "****************************************************************"
    totalEmpenhado = 0.00
    newMapTotalDespTerceiraCamada.each{k,v -> 
      totalEmpenhado += v.valorEmpenhado
      println "$k -> ${escreveNumero(v.valorEmpenhado)}"
    }
    println "****************************************************************"
    println "Total geral: ${escreveNumero(totalEmpenhado)}"
    println "****************************************************************"
  }
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "SIOPE", isMsgApp: true, exercicio: parametros.p_exercicio.valor);
  suspender("${msgError.toString()}");
}