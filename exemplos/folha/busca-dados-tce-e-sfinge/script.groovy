// Usuário e Senha para Testes: https://virtual.qa.tce.sc.gov.br/web/#/home

// Ambiente de Homologação
// UG: 1852
// Usuário: <REDIGIDO>
// Senha: <REDIGIDO>

// Ambiente de Produção
// UG: 258
// Usuário: <REDIGIDO>
// Senha: <REDIGIDO>

mFuncionarioMatricula = [:]
mEstagiarioMatricula = [:]
mAposentadoMatricula = [:]
mPensionistaMatricula = [:]
mTipoAto = [:]
lAto = []

dataInicialParametro = parametros.dataInicial.valor.formatar("yyyy-MM-dd")
dataFinalParametro   = parametros.dataFinal.valor.formatar("yyyy-MM-dd")
identificadorModulo  = parametros.identificadorModulo.selecionado.valor.toInteger()
identificadorUGs     = parametros.identificadorUGs.valor
ambiente             = parametros.ambiente.selecionado
assuntoSelecionado   = parametros.identificadorAssunto.selecionados.valor
tokenArquivo         = parametros.tokenArquivo.valor ?: ""
  
if (tokenArquivo) {
  arquivo = Arquivo.ler(tokenArquivo, 'txt')
  auth_token = arquivo.lerLinha()
}

// Caso queira informar manualmente, favor não tocar o nome das variáveis
if (!auth_token) {
  auth_token = "<REDIGIDO>"
}
content_type = "application/json;charset=UTF-8"

dataInicial = dataInicialParametro + "T00:00:01.000Z"
dataFinal = dataFinalParametro + "T23:59:59.000Z"

urlConsultaAssunto = "${ambiente}/listar"
conteudoAssunto = ["dataInicial"                     : dataInicial.toString(),
                   "dataFinal"                       : dataFinal.toString(),
                   "identificadorModulo"             : identificadorModulo,
                   "indicativoAgruparPorEnte"        : false,
                   "indicativoListarAssuntosSemDados": false,
                   "indicativoIgnorarData"           : false,
                   "identificadorUGs"                : [identificadorUGs]]

try {
  consultaAssunto = Http.servico(urlConsultaAssunto).cabecalho('auth_token', auth_token).cabecalho('content_type', content_type).POST(JSON.escrever(conteudoAssunto))  
} catch (Exception error) {
  imprimir "Erro ao executar o serviço listar: $error"
}

//imprimir consultaAssunto.imprimir()
contador = 0
dadosRegistros = []
if (consultaAssunto.sucesso()) {
  jsonAssunto = consultaAssunto.json()
  
  assunto = jsonAssunto.itens
  
  assunto.each() { itemAssunto ->
    dados = itemAssunto
    dados.each() { itemDados ->
      switch (getIdentificadorAssunto(itemDados.descricaoInformacaoFase)) {
        case { (it == "atualizacaoCargo"                  && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarAtualizacaoCargo(itemDados)           ; break; 
        case { (it == "quadroVagas"                       && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarQuadroVagas(itemDados)                ; break; 
        case { (it == "concurso"                          && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarConcurso(itemDados)                   ; break; 
        case { (it == "prorrogacaoConcurso"               && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarProrrogacaoConcurso(itemDados)        ; break; 
        case { (it == "alteracaoPosse"                    && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarAlteracaoPosse(itemDados)             ; break; 
        case { (it == "servidor"                          && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarServidor(itemDados)                   ; break; 
        case { (it == "ingressoEstatutario"               && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarIngressoEstatutario(itemDados)        ; break; 
        case { (it == "ingressoContrato"                  && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarIngressoContrato(itemDados)           ; break;
        case { (it == "parecerControleInterno"            && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarParecerControleInterno(itemDados)     ; break;
        case { (it == "dadosFuncionaisAgentePublicoAtivo" && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarDadosFuncionais(itemDados)            ; break; 
        case { (it == "dadosVinculoInativo"               && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarDadosVinculoInativo(itemDados)        ; break;
        case { (it == "dadosVinculoPensionista"           && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarDadosVinculoPensionista(itemDados)    ; break;
        case { (it == "componenteFolhaPagamento"          && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarComponenteFolhaPagamento(itemDados)   ; break; 
        case { (it == "folhaPagamento"                    && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarDadosFolhaPagamento(itemDados)        ; break;
        case { (it == "atualizacaoCargoComplemento"       && (assuntoSelecionado.contains(it) /*|| !assuntoSelecionado*/)) }: importarAtualizacaoCargoComplemento(itemDados); break;
      }
    }
  }
} else { 
  informaCodigoStatusHttp(consultaAssunto, "listar")
  /*
  jsonRetorno = consultaAssunto.json()
  
  if ((jsonRetorno.statusCode ?: 0) == 401) {
    suspender '\nA execução requer autenticação do usuário.'
  }*/
}

// Funções reservadas
def getIdentificadorAssunto(identificadorAssunto) {
  switch (identificadorAssunto) {
    case "Servidor - Ocorrência"                             : return 'servidor'                         ; break;
    case "Ingresso CLT - Ocorrência"                         : return 'ingressoContrato'                 ; break;
    case "Quadro de Vagas - Ocorrência"                      : return 'quadroVagas'                      ; break;
    case "Ingresso Estatutário - Ocorrência"                 : return 'ingressoEstatutario'              ; break;
    case "Alteração da Posse - Ocorrência"                   : return 'alteracaoPosse'                   ; break;
    case "Dados Vínculo Inativo - Ocorrência"                : return 'dadosVinculoInativo'              ; break;
    case "Dados Folha Pagamento - Ocorrência"                : return 'folhaPagamento'                   ; break;
    case "Prorrogação do Concurso - Ocorrência"              : return 'prorrogacaoConcurso'              ; break;
    case "Atualização Cargo/Função - Ocorrência"             : return 'atualizacaoCargo'                 ; break;
    case "Dados Vínculo Pensionista - Ocorrência"            : return 'dadosVinculoPensionista'          ; break;
    case "Parecer do Controle Interno - Ocorrência"          : return 'parecerControleInterno'           ; break;
    case "Concurso/Processo Seletivo - Ocorrência"           : return 'concurso'                         ; break;
    case "Componentes Folha Pagamento - Ocorrência"          : return 'componenteFolhaPagamento'         ; break;
    case "Dados Funcionais Agente Público Ativo - Ocorrência": return 'dadosFuncionaisAgentePublicoAtivo'; break;
    case "Atualização Cargo/Função - Complemento"            : return 'atualizacaoCargoComplemento'      ; break;
    default                                                  : return ''                                 ; break;
  }
}

def formataDataLeiauteTce(data) {
  if (!data || data == "01/01/1900") {
    return ""
  }
  
  return "${data.substring(6, 10)}-${data.substring(3, 5)}-${data.substring(0, 2)}"
}

def formataCargaHorariaLeiauteTce(cargaHoraria) {
  if (!cargaHoraria) {
    return ""
  }
  
  return cargaHoraria.padLeft(5, '0')
}

def formataDataHoraCriacaoRegistroFonte(dataHora) {
  // dataHora = 08/03/2022 20:54
  def ano    = dataHora.substring(6, 10).toInteger()
  def mes    = dataHora.substring(3, 5).toInteger()
  def dia    = dataHora.substring(0, 2).toInteger()
  def hora   = dataHora.substring(11 , 13).toInteger()
  def minuto = dataHora.substring(14 , 16).toInteger()
  // "$ano, $mes, $dia, $hora, $minuto"
  return Datas.dataHora(ano, mes, dia, hora, minuto)
}

def formataCpf(cpf) {
  return cpf ? cpf.padLeft(11, '0') : cpf
}

def importarAtualizacaoCargo(itemDados) {
  imprimir "Iniciando importação de Atualização do cargo..."
  
  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
  
  dadosFonte.each { k, v ->

    mConteudoJson[k] = ["dadosEnvio"     : ["atualizacaoCargoDTO"        : [],
                                            "numeroTextoJuridico"        : v.dadosRemessa.numeroTextoJuridico[0],
                                            "quantidadeCargosAtualizados": v.content.sumario.quantidadeCargosAtualizados.toInteger(),
                                            "quantidadeCargosCriados"    : v.content.sumario.quantidadeCargosCriados.toInteger(),
                                            "quantidadeCargosExtintos"   : v.content.sumario.quantidadeCargosExtintos.toInteger(),
                                            "quantidadeRegistros"        : v.content.sumario.quantidadeRegistros.toInteger(),
                                            "tipoTextoJuridico"          : v.dadosRemessa.tipoTextoJuridico[0].padLeft(2, '0')],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : montaIdDadoAtualizacaoCargo(v.dadosRemessa[0]),
                        "tipoDado"       : "Ocorrência",
                        "assunto"        : "atualizacaoCargo",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each { itemAcDto ->
      mConteudoJson[k].dadosEnvio.atualizacaoCargoDTO << ["codigoCargo"              : itemAcDto.codigoCargo,
                                                          "codigoTipoCargoAcumulacao": itemAcDto.codigoTipoCargoAcumulacao ? itemAcDto.codigoTipoCargoAcumulacao.padLeft(2, '0') : "",
                                                          "dataFimVigenciaCargo"     : formataDataLeiauteTce(itemAcDto.dataFimVigenciaCargo),
                                                          "dataInicioVigenciaCargo"  : formataDataLeiauteTce(itemAcDto.dataInicioVigenciaCargo),
                                                          "nomeCargo"                : itemAcDto.nomeCargo,
                                                          "quantidadeCargaHoraria"   : itemAcDto.quantidadeCargaHoraria.padLeft(5, '0'),
                                                          "tipoAtualizacao"          : itemAcDto.tipoAtualizacao.toInteger(),
                                                          "tipoCargaHoraria"         : itemAcDto.tipoCargaHoraria,
                                                          "tipoCargo"                : itemAcDto.tipoCargo.toInteger(),
                                                          "tipoQuadro"               : itemAcDto.tipoQuadro]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }
}

def importarQuadroVagas(itemDados) {
  imprimir "Iniciando importação de Quadro de Vagas..."

  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)

  dadosFonte.each { k, v ->
    
    mConteudoJson[k] = ["dadosEnvio"     : ["anoMes"                            : v.content.identificaoInformacao.replace("/", ""),
                                            "quadroVagas"                       : [],
                                            "quantidadeRegistros"               : v.content.sumario.quantidadeRegistros.toInteger(),
                                            "quantidadeVagasOcupadas"           : v.content.sumario.quantidadeVagasOcupadas.toInteger(),
                                            "quantidadeFixadaLei"               : v.content.sumario.quantidadeFixadaLei.toInteger(),
                                            "quantidadeVagasDisponiveisVacancia": v.content.sumario.quantidadeVagasDisponiveisVacancia.toInteger()],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : v.content.identificaoInformacao.replace("/", ""),
                        "tipoDado"       : "Dados.folha-integracao.v1.cargo.buscarTodosComHistorico()",
                        "assunto"        : "quadroVagasEnviar",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each {
      mConteudoJson[k].dadosEnvio.quadroVagas << ["codigoCargo"                       : it.codigoCargo,
                                                  "dataInicioVigenciaCargo"           : formataDataLeiauteTce(it.dataInicioVigenciaCargo),
                                                  "quantidadeFixadaLei"               : it.quantidadeFixadaLei.toInteger(),
                                                  "quantidadeVagasDisponiveisVacancia": it.quantidadeVagasDisponiveisVacancia.toInteger(),
                                                  "quantidadeVagasOcupadas"           : it.quantidadeVagasOcupadas.toInteger(),
                                                  "tipoQuadro"                        : it.tipoQuadro]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }
}

def importarConcurso(itemDados) {
  imprimir "Iniciando importação de Concurso/Processo Seletivo..."
  
  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
  
  dadosFonte.each { k, v ->

    mConteudoJson[k] = ["dadosEnvio"     : ["dataHomologacaoResultado"                                 : formataDataLeiauteTce(v.dadosRemessa.dataHomologacaoResultado[0]),
                                            "dataValidadeConcurso"                                     : formataDataLeiauteTce(v.dadosRemessa.dataValidadeConcurso[0]),
                                            "especialidades"                                           : [],
                                            "numeroEdital"                                             : v.dadosRemessa.numeroEdital[0],
                                            "quantidadeAprovadosPorTipoReservaVagasPortadorDeficiencia": v.content.sumario.quantidadeAprovadosTipoReservaVagasPortadorDeficiencia.toInteger(),
                                            "quantidadeAprovadosTipoReservaVagasAfrodescendente"       : v.content.sumario.quantidadeAprovadosTipoReservaVagasAfrodescendente.toInteger(),
                                            "quantidadeAprovadosTipoReservaVagasIndio"                 : v.content.sumario.quantidadeAprovadosTipoReservaVagasIndio.toInteger(),
                                            "quantidadeGeralAprovados"                                 : v.content.sumario.quantidadeGeralAprovados.toInteger(),
                                            "quantidadeRegistrosEspecialidades"                        : v.content.sumario.quantidadeRegistrosEspecialidade.toInteger(),
                                            "tipoEdital"                                               : v.dadosRemessa.tipoEdital[0]],
                        
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : montaIdDadoConcurso(v.dadosRemessa.numeroEdital[0]),
                        "tipoDado"       : "Dados.rh.v1.recrutamentoSelecao.busca()",
                        "assunto"        : "concurso",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each { itemDocto ->
      
      itemDocto.especialidadesFilho.dados.each { itemEspFilho ->
        
        lResultadoConcurso = []
        itemEspFilho.resultadosConcursoFilho.dados.each { itemResult ->
          lResultadoConcurso << ["cpfAprovado"              : formataCpf(itemResult.cpfAprovado),
                                 "nomeAprovado"             : itemResult.nomeAprovado,
                                 "notaFinalAprovado"        : itemResult.notaFinalAprovado && Numeros.ehNumero(itemResult.notaFinalAprovado) ? Numeros.arredonda(Numeros.decimal(itemResult.notaFinalAprovado), 4) : itemResult.notaFinalAprovado,
                                 "numeroInscricao"          : itemResult.numeroInscricao.toInteger(),
                                 "ordemClassificacaoGeral"  : itemResult.ordemClassificacaoGeral.toInteger()
                               /*"ordemClassificacaoReserva": "", não gerar - não estão sendo gerados no arquivo
                                 "tipoReservaVaga"          : ""  não gerar */]
        }
        
        mConteudoJson[k].dadosEnvio.especialidades << ["codigoCargo"                   : itemEspFilho.codigoCargo,
                                                       "dataHomologacao"               : "", // não gerar
                                                       "dataInicioVigenciaCargo"       : formataDataLeiauteTce(itemEspFilho.dataInicioVigenciaCargo),
                                                       "descricaoEspecialidade"        : itemEspFilho.descricaoEspecialidade,
                                                       "descricaoHabilitacao"          : "",
                                                       "idadeMaxima"                   : "", // não gerar
                                                       "indicativoCadastroReserva"     : itemEspFilho.indicativoCadastroReserva == "Não" ? "N" : "S",
                                                       "localDistribuicaoVagas"        : itemEspFilho.localDistribuicaoVagas,
                                                       "notaCorteAprovacao"            : itemEspFilho.notaCorteAprovacao && Numeros.ehNumero(itemEspFilho.notaCorteAprovacao) ? Numeros.arredonda(Numeros.decimal(itemEspFilho.notaCorteAprovacao), 4) : "",
                                                       "numeroEspecialidade"           : itemEspFilho.numeroEspecialidade.toInteger(),
                                                       "quantidadeVagasAfrodescendente": itemEspFilho.quantidadeVagasAfrodescendente.toInteger(),
                                                       "quantidadeVagasDeficiente"     : itemEspFilho.quantidadeVagasDeficiente.toInteger(),
                                                       "quantidadeVagasGeral"          : itemEspFilho.quantidadeVagasGeral.toInteger(),
                                                       "quantidadeVagasIndios"         : itemEspFilho.quantidadeVagasIndios.toInteger(),
                                                       "resultadosConcurso"            : lResultadoConcurso,
                                                       "tipoDistribuicaoVagas"         : itemEspFilho.tipoDistribuicaoVagas,
                                                       "tipoEscolaridade"              : itemEspFilho.tipoEscolaridade,
                                                       "tipoQuadro"                    : itemEspFilho.tipoQuadro]
      }
    }

    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }  
}

def importarProrrogacaoConcurso(itemDados) {
  imprimir "Iniciando importação de Prorrogação do Concurso..."
  
  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
  
  dadosFonte.each { k, v ->
    
    mConteudoJson[k] = ["dadosEnvio"     : [],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : montaIdDadoConcurso(v.dadosRemessa.numeroEdital[0]),
                        "tipoDado"       : v.dadosRemessa.numeroAtoProrrogacao[0],
                        "assunto"        : "prorrogacaoConcurso",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each {
      mConteudoJson[k].dadosEnvio = ["dataProrrogacao"     : formataDataLeiauteTce(it.dataProrrogacao),
                                     "dataValidade"        : formataDataLeiauteTce(it.dataValidade),
                                     "numeroAtoProrrogacao": it.numeroAtoProrrogacao,
                                     "numeroEdital"        : it.numeroEdital]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }
}

def importarAlteracaoPosse(itemDados) {
  imprimir "Iniciando importação de Alteração da Posse..."
  
  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
  
  dadosFonte.each { k, v ->
    
    mConteudoJson[k] = ["dadosEnvio"     : ["alteracoes"         : [],
                                            "numeroEdital"       : v.content.identificaoInformacao,
                                            "quantidadeRegistros": v.content.sumario.quantidadeRegistros.toInteger()],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : montaIdDadoAlteracaoPosse(v.content.identificaoInformacao, v.dadosRemessa.numeroInscricao[0]),
                        "tipoDado"       : "Dados.rh.v1.convocacao.busca()",
                        "assunto"        : "alteracaoPosse",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each {
      mConteudoJson[k].dadosEnvio.alteracoes << ["codigoCargo"            : it.codigoCargo,
                                                 "dataInicioVigencia"     : formataDataLeiauteTce(it.dataInicioVigencia),
                                                 "dataOcorrenciaAlteracao": formataDataLeiauteTce(it.dataOcorrenciaAlteracao),
                                                 "dataPosse"              : formataDataLeiauteTce(it.dataPosse),
                                                 "numeroEspecialidade"    : it.numeroEspecialidade.toInteger(),
                                                 "numeroInscricao"        : it.numeroInscricao.toInteger(),
                                                 "tipoAlteracaoPosse"     : it.tipoAlteracaoPosse.toInteger(),
                                                 "tipoQuadro"             : it.tipoQuadro]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }
}

def importarServidor(itemDados) {
  imprimir "Iniciando importação de Servidor..."

  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
    
  dadosFonte.each { k, v ->
    
    lChaveServdor = montaIdETipoDadoServidor(v.dadosRemessa.numeroMatricula[0])
    
    mConteudoJson[k] = ["dadosEnvio"     : [],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : lChaveServdor.idDado,
                        "tipoDado"       : "${lChaveServdor.tipoDado}",
                        "assunto"        : "servidor",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each {
      if (!it.numeroPisPasep) {
        mConteudoJson[k].dadosEnvio << ["codigoNacionalidade"        : it.codigoNacionalidade,
                                        "codigoSexo"                 : it.codigoSexo.padLeft(2, '0'),
                                        "dataNascimento"             : formataDataLeiauteTce(it.dataNascimento),
                                        "nomeMae"                    : it.nomeMae,
                                        "nomePai"                    : it.nomePai,
                                        "nomeServidor"               : it.nomeServidor,
                                        "numeroCPF"                  : formataCpf(it.numeroCPF),
                                        "numeroCertificadoReservista": it.numeroCertificadoReservista,
                                        "numeroMatricula"            : it.numeroMatricula,
                                        "numeroRegistroGeral"        : it.numeroRegistroGeral,
                                        "numeroTituloEleitoral"      : it.numeroTituloEleitoral]
      } else {
        mConteudoJson[k].dadosEnvio << ["codigoNacionalidade"        : it.codigoNacionalidade,
                                        "codigoSexo"                 : it.codigoSexo.padLeft(2, '0'),
                                        "dataNascimento"             : formataDataLeiauteTce(it.dataNascimento),
                                        "nomeMae"                    : it.nomeMae,
                                        "nomePai"                    : it.nomePai,
                                        "nomeServidor"               : it.nomeServidor,
                                        "numeroCPF"                  : formataCpf(it.numeroCPF),
                                        "numeroCertificadoReservista": it.numeroCertificadoReservista,
                                        "numeroMatricula"            : it.numeroMatricula,
                                        "numeroPisPasep"             : it.numeroPisPasep ? it.numeroPisPasep.padLeft(11, '0') : "",
                                        "numeroRegistroGeral"        : it.numeroRegistroGeral,
                                        "numeroTituloEleitoral"      : it.numeroTituloEleitoral]
        
      }
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }
}

def importarIngressoEstatutario(itemDados) {
  imprimir "Iniciando importação de Ingresso Estatutário..."

  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
  
  dadosFonte.each { k, v ->
    
    mConteudoJson[k] = ["dadosEnvio"     : [],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : montaIdDadoIngressoEstatutario(v.dadosRemessa[0]),
                        "tipoDado"       : "Dados.folha-integracao.v1.funcionario.buscarTodosComHistorico()",
                        "assunto"        : "ingressoEstatutario",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each {
      mConteudoJson[k].dadosEnvio = ["codigoCargo"                    : it.codigoCargo,
                                     "codigoEsferaCargoAcumulado"     : it.codigoEsferaCargoAcumulado ?: 0,
                                     "dataAto"                        : formataDataLeiauteTce(it.dataAto),
                                     "dataDecisaoJudicial"            : formataDataLeiauteTce(it.dataDecisaoJudicial),
                                     "dataDeclaracaoBens"             : formataDataLeiauteTce(it.dataDeclaracaoBens),
                                     "dataEfetivoExercicio"           : formataDataLeiauteTce(it.dataEfetivoExercicio),
                                     "dataInicioVigencia"             : formataDataLeiauteTce(it.dataInicioVigencia),
                                     "dataInicioVigenciaCargo"        : formataDataLeiauteTce(it.dataInicioVigenciaCargo),
                                     "dataLaudoSaude"                 : formataDataLeiauteTce(it.dataLaudoSaude),
                                     "dataPosse"                      : formataDataLeiauteTce(it.dataPosse),
                                     "dataPublicacao"                 : formataDataLeiauteTce(it.dataPublicacao),
                                     "descricaoHabilitacao"           : it.descricaoHabilitacao,
                                     "descricaoLotacao"               : it.descricaoLotacao,
                                     "indicativoAcumulacaoCargo"      : it.indicativoAcumulacaoCargo,
                                     "indicativoAptidao"              : it.indicativoAptidao,
                                     "indicativoPenalidadeDisciplinar": it.indicativoPenalidadeDisciplinar,
                                     "indicativoQuitacaoEleitoral"    : it.indicativoQuitacaoEleitoral,
                                     "nomeCargoAcumulado"             : it.nomeCargoAcumulado,
                                     "numero"                         : it.numero,
                                     "numeroDecisaoJudicial"          : it.numeroDecisaoJudicial,
                                     "numeroEdital"                   : it.numeroEdital ?: "",
                                     "numeroInscricaoAprovado"        : it.numeroInscricaoAprovado ? it.numeroInscricaoAprovado.toInteger() : "",
                                     "numeroMatricula"                : it.numeroMatricula,
                                     "qtdCargaHoraria"                : formataCargaHorariaLeiauteTce(it.qtdCargaHoraria),
                                     "tipoAto"                        : it.tipoAto ? it.tipoAto.padLeft(2, '0') : it.tipoAto,
                                     "tipoCargaHoraria"               : it.tipoCargaHoraria,
                                     "tipoEscolaridade"               : it.tipoEscolaridade,
                                     "tipoQuadro"                     : it.tipoQuadro]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }
}

def importarIngressoContrato(itemDados) {
  imprimir "Iniciando importação de Ingresso Emprego Público..."

  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
  
  dadosFonte.each { k, v ->
    
    mConteudoJson[k] = ["dadosEnvio"     : [],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : montaIdDadoIngressoContrato(v.dadosRemessa[0]),
                        "tipoDado"       : "Dados.folha-integracao.v1.funcionario.buscarTodosComHistorico()",
                        "assunto"        : "ingressoContrato",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each {
      
      mConteudoJson[k].dadosEnvio = ["numeroAto"                     : it.numeroAto,
                                     "dataInicioVigenciaAto"         : formataDataLeiauteTce(it.dataInicioVigenciaAto),
                                     "dataFimContrato"               : formataDataLeiauteTce(it.dataFimContrato),
                                     "dataPublicacaoAto"             : formataDataLeiauteTce(it.dataPublicacaoAto),
                                     "descricaoFundamentoLegal"      : it.descricaoFundamentoLegal,
                                     "numeroMatricula"               : it.numeroMatricula,
                                     "tipoQuadro"                    : it.tipoQuadro ?: "1",
                                     "codigoCargoEmpregoFuncao"      : it.codigoCargoEmpregoFuncao,
                                     "dataInicioVigenciaCargoEmprego": formataDataLeiauteTce(it.dataInicioVigenciaCargoEmprego),
                                     "descricaoLotacao"              : it.descricaoLotacao,
                                     "numeroCarteiraTrabalho"        : it.numeroCarteiraTrabalho,
                                     "numeroDecisaoJudicial"         : it.numeroDecisaoJudicial,
                                     "dataDecisaoJudicial"           : formataDataLeiauteTce(it.dataDecisaoJudicial),
                                     "serieCarteiraTrabalho"         : it.serieCarteiraTrabalho,
                                     "numeroEdital"                  : it.numeroEdital ?: "",
                                     "numeroInscricaoAprovado"       : it.numeroInscricaoAprovado ? it.numeroInscricaoAprovado.toInteger() : "",
                                     "valorVencimento"               : Numeros.arredonda(it.valorVencimento.toBigDecimal(), 2),
                                     "tipoAto"                       : it.tipoAto ? it.tipoAto.padLeft(2, '0') : it.tipoAto,
                                     "dataAto"                       : formataDataLeiauteTce(it.dataAto),
                                     "descricaoHabilitacao"          : it.descricaoHabilitacao,
                                     "escolaridade"                  : it.escolaridade,
                                     "dataLaudoSaude"                : formataDataLeiauteTce(it.dataLaudoSaude),
                                     "indicativoAptidao"             : it.indicativoAptidao == "0" ? "N" : it.indicativoAptidao == "1" ? "S" : it.indicativoAptidao,
                                     "indicativoAcumulacaoCargo"     : it.indicativoAcumulacaoCargo == "0" ? "N" : it.indicativoAcumulacaoCargo == "1" ? "S" : it.indicativoAcumulacaoCargo,
                                     "nomeCargoAcumulado"            : it.nomeCargoAcumulado,
                                     "codigoEsferaCargoAcumulado"    : it.codigoEsferaCargoAcumulado ?: "0",
                                     "quantidadeCargaHoraria"        : formataCargaHorariaLeiauteTce(it.quantidadeCargaHoraria),
                                     "tipoCargaHoraria"              : it.tipoCargaHoraria,
                                     "indicativoQuitacaoEleitoral"   : it.indicativoQuitacaoEleitoral == "0" ? "N" : it.indicativoQuitacaoEleitoral == "1" ? "S" : it.indicativoQuitacaoEleitoral,
                                     "dataDeclaracaoBens"            : formataDataLeiauteTce(it.dataDeclaracaoBens),
                                     "indicativoPenalidadeDisciplinaresExercicioFuncaoPublica": it.indicativoPenalidadeDisciplinaresExercicioFuncaoPublica == "0" ? "N" : it.indicativoPenalidadeDisciplinaresExercicioFuncaoPublica == "1" ? "S" : it.indicativoPenalidadeDisciplinaresExercicioFuncaoPublica]

    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }
}

def importarParecerControleInterno(itemDados) {
  imprimir "Iniciando importação de Parecer do Controle Interno..."
  
  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
    
  dadosFonte.each { k, v ->
    
    mConteudoJson[k] = ["dadosEnvio"     : [],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : montaIdDadoParecer(v.dadosRemessa[0]),
                        "tipoDado"       : "Dados.folha-integracao.v1.funcionario.buscarTodosComHistorico()",
                        "assunto"        : "parecerControleInterno",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each {
      mConteudoJson[k].dadosEnvio = ["numeroAto"       : it.numeroAto,
                                     "numeroMatricula" : it.numeroMatricula,
                                     "tipoParecer"     : it.tipoParecer]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }
}

def importarDadosFuncionais(itemDados) {
  imprimir "Iniciando importação de Dados Funcionais do Agente Público Ativo..."
  
  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
  
  dadosFonte.each { k, v ->
    
    mConteudoJson[k] = ["dadosEnvio"      : [],
                        "ambienteTce"     : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"          : v.dadosRemessa[0].tipoVinculo != "8" ? buscaIdFuncionarioPorMatricula(v.dadosRemessa[0].numerodaMatricula) : buscaIdEstagiarioPorMatricula(v.dadosRemessa[0].numerodaMatricula),
                        "tipoDado"        : montaTipoDadoDadosFuncionais(v.dadosRemessa[0]),
                        "assunto"         : "dadosFuncionaisAgentePublicoAtivo",
                        "codigoTce"       : k,
                        "dadosRetorno"    : ["codigoRegistroInformacao": k],
                        "sistema"         : "FOLHA",
                        "dataHoraCriacao" : formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio),
                        "tipoMovimentacao": v.dadosRemessa[0].tipoMovimentacao,
                        "tipoVinculo"     : v.dadosRemessa[0].tipoVinculo]
    
    v.dadosRemessa.each {
      mConteudoJson[k].dadosEnvio << ["numerodaMatricula"              : it.numerodaMatricula,
                                      "numeroCPF"                      : formataCpf(it.numeroCPF),
                                      "dataInicioVigenciaVinculo"      : formataDataLeiauteTce(it.dataInicioVigenciaAtoMovimentacao),
                                      "codigoTipoQuadroPessoal"        : it.tipoQuadro,
                                      "codigoCargo"                    : it.codigoCargoFuncao,
                                      "dataInicioVigenciaCargo"        : formataDataLeiauteTce(it.dataInicioVigenciaCargo),
                                      "descricaoLotacao"               : it.descricaoLotacao,
                                      "codigoTipoVinculo"              : it.tipoVinculo,
                                      "codigoTipoMovimentacao"         : it.tipoMovimentacao,
                                      "jornadaTrabalhoSemanal"         : it.jornadaTrabalhoSemanal.padLeft(5, '0'),
                                      "codigoEnteDestinoOrigem"        : it.codigoEnteDestinoOrigem ?: "",
                                      "tipoUnidadeGestoraDestinoOrigem": it.tipoUnidadeGestoraDestinoOrigem,
                                      "codigoTipoOnus"                 : it.tipoOnus]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }
}

def importarDadosVinculoInativo(itemDados) {
  imprimir "Iniciando importação de Dados do Vínculo de Inativo..."
  
  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
  
  dadosFonte.each { k, v ->
    
    mConteudoJson[k] = ["dadosEnvio"     : [],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : montaIdVinculoInativo(v.dadosRemessa[0]),
                        "tipoDado"       : "Dados.folha-integracao.v1.aposentado.buscarTodosComHistorico()",
                        "assunto"        : "dadosVinculoInativo",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each {
      mConteudoJson[k].dadosEnvio << ["numeroMatricula"                  : it.numeroMatricula,
                                      "numeroCpf"                        : formataCpf(it.numeroCpf),
                                      "dataInicioVigenciaSituacaoVinculo": formataDataLeiauteTce(it.dataInicioVigenciaSituacaoVinculo),
                                      "nomeCargoOrigem"                  : it.nomeCargoOrigem,
                                      "especificacaoVinculo"             : it.especificacaoVinculo.padLeft(2, '0')]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }  
}

def importarDadosVinculoPensionista(itemDados) {
  imprimir "Iniciando importação de Dados do Vínculo de Pensionista..."
  
  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
  
  dadosFonte.each { k, v ->
    
    mConteudoJson[k] = ["dadosEnvio"     : [],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : montaIdVinculoPensionista(v.dadosRemessa[0]),
                        "tipoDado"       : "Dados.folha-integracao.v1.pensionista.buscarTodosComHistorico()",
                        "assunto"        : "dadosVinculoPensionista",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each {
      mConteudoJson[k].dadosEnvio << ["numeroMatricula"          : it.numeroMatricula,
                                      "numeroCpf"                : formataCpf(it.numeroCpf),
                                      "dataInicioVigenciaVinculo": formataDataLeiauteTce(it.dataInicioVigenciaVinculo),
                                      "especificacaoVinculo"     : it.especificacaoVinculo.padLeft(2, '0'),
                                      "cpfInstituidorPensao"     : formataCpf(it.cpfInstituidorPensao),
                                      "nomeInstituidorPensao"    : it.nomeInstituidorPensao,]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }    
}

def importarComponenteFolhaPagamento(itemDados) {
  imprimir "Iniciando importação de Componentes da Folha de Pagamento..."

  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)

  dadosFonte.each { k, v ->

    mConteudoJson[k] = ["dadosEnvio"     : ["componentesFolhaPagamento" : [],
                                            "quantidadeComponenteFolha" : v.content.sumario.quantidadeRegistros.toInteger()],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : v.dadosRemessa.anoMes[0],
                        "tipoDado"       : "Dados.folha-integracao.v1.evento.buscarTodosComHistorico()",
                        "assunto"        : "componenteFolhaPagamento",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each {
      mConteudoJson[k].dadosEnvio.componentesFolhaPagamento << ["anoMes"                     : it.anoMes,
                                                                "baseLegal"                  : it.baseLegal,
                                                                "codigo"                     : it.codigo,
                                                                "descricao"                  : it.descricao,
                                                                "indicadorPermanenteEventual": it.indicadorPermanenteEventual == "Não" ? "P" : "E",
                                                                "natureza"                   : it.natureza.padLeft(2, '0')]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }  
}

def importarDadosFolhaPagamento(itemDados) {
  imprimir "Iniciando importação de Dados da Folha de Pagamento..."

  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
 
  dadosFonte.each { k, v ->
    
    v.dadosRemessa.each { itemDR ->
      if (!mConteudoJson[k]) {

        mConteudoJson[k] = ["dadosEnvio"     : [],
                            "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                            "idDado"         : ("${itemDR.anoMes}${itemDR.tipoFolha.padLeft(2, "0")}${itemDR.numeroSequencial}").toInteger(),
                            "tipoDado"       : "Dados.folha-integracao.v1.folhaMovimento.buscarTodos()",
                            "assunto"        : "folhaPagamento",
                            "codigoTce"      : k,
                            "dadosRetorno"   : ["codigoRegistroInformacao": k],
                            "sistema"        : "FOLHA",
                            "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
      }
      
      def lLancamentos = []
      itemDR.lancamentosFilho.dados.each {
        lLancamentos << ["codigoComponente"          : it.codigoComponente,
                         "indicativoProventoDesconto": it.indicativoProventoDesconto,
                         "valorComponente"           : Numeros.arredonda(it.valorComponente.toBigDecimal(), 2)]
      }
      
      mConteudoJson[k].dadosEnvio << ["codigoAgencia"            : itemDR.codigoAgencia ? itemDR.codigoAgencia.toInteger() : "",
                                      "codigoBanco"              : itemDR.codigoBanco ? itemDR.codigoBanco.toInteger() : "",
                                      "codigoConta"              : itemDR.codigoConta ?: "",
                                      "codigoUnidadeOrcamentaria": itemDR.codigoUnidadeOrcamentaria.toInteger(),
                                      "indicativoContaBancaria"  : itemDR.indicativoContaBancaria == "Não" ? "N" : "S",
                                      "numeroCPF"                : formataCpf(itemDR.numeroCPF),
                                      "numeroMatricula"          : itemDR.numeroMatricula,
                                      "lancamentos"              : lLancamentos]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }  
}

def importarAtualizacaoCargoComplemento(itemDados) {
  imprimir "Iniciando importação de Atualização do cargo - complemento..."
  
  def mConteudoJson = [:]
  dadosFonte = buscarDadosTce(itemDados)
  
  dadosFonte.each { k, v ->
    
    sInicioVigencia = v.dadosRemessa.dataInicioVigenciaCargo[0]

    mConteudoJson[k] = ["dadosEnvio"     : ["atualizacoes"               : [],
                                            "numeroTextoJuridico"        : v.dadosRemessa.numeroTextoJuridico[0],
                                            "quantidadeCargosAtualizados": v.content.sumario.quantidadeCargosAtualizados.toInteger(),
                                            "quantidadeCargosCriados"    : v.content.sumario.quantidadeCargosCriados.toInteger(),
                                            "quantidadeCargosExtintos"   : v.content.sumario.quantidadeCargosExtintos.toInteger(),
                                            "quantidadeRegistros"        : v.content.sumario.quantidadeRegistros.toInteger(),
                                            "tipoTextoJuridico"          : v.dadosRemessa.tipoTextoJuridico[0].padLeft(2, '0')],
                        "ambienteTce"    : ambiente.descricao == "Homologação" ? "HOMOLOGACAO" : "PRODUCAO",
                        "idDado"         : montaIdDadoAtualizacaoCargo(v.dadosRemessa[0]),
                        "tipoDado"       : "${v.dadosRemessa.codigoCargo[0]}${v.dadosRemessa.tipoAtualizacao[0]}${sInicioVigencia.substring(6, 10)}${sInicioVigencia.substring(3, 5)}${sInicioVigencia.substring(0, 2)}",
                        "assunto"        : "atualizacaoCargoComplemento",
                        "codigoTce"      : k,
                        "dadosRetorno"   : ["codigoRegistroInformacao": k],
                        "sistema"        : "FOLHA",
                        "dataHoraCriacao": formataDataHoraCriacaoRegistroFonte(v.content.dataEnvio)]
    
    v.dadosRemessa.each { itemAc ->
      mConteudoJson[k].dadosEnvio.atualizacoes << ["codigoCargo"              : itemAc.codigoCargo,
                                                   "codigoTipoCargoAcumulacao": itemAc.tipoAtualizacao == "1" ? itemAc.codigoTipoCargoAcumulacao.padLeft(2, '0') : 0,
                                                   "dataFimVigenciaCargo"     : itemAc.dataFimVigenciaCargo ? formataDataLeiauteTce(itemAc.dataFimVigenciaCargo) : " ",
                                                   "dataInicioVigenciaCargo"  : formataDataLeiauteTce(itemAc.dataInicioVigenciaCargo),
                                                   "nomeCargo"                : itemAc.tipoAtualizacao == "1" ? itemAc.nomeCargo : " ",
                                                   "quantidadeCargaHoraria"   : itemAc.tipoAtualizacao in ["1","2"] && itemAc.quantidadeCargaHoraria ? itemAc.quantidadeCargaHoraria.padLeft(5, '0') : "",
                                                   "tipoAtualizacao"          : itemAc.tipoAtualizacao.toInteger(),
                                                   "tipoCargaHoraria"         : itemAc.tipoAtualizacao in ["1","2"] ? itemAc.tipoCargaHoraria : 0,
                                                   "tipoCargo"                : itemAc.tipoAtualizacao == "1" ? itemAc.tipoCargo.toInteger() : 0,
                                                   "tipoQuadro"               : itemAc.tipoQuadro]
    }
    
    adicionaRegistroFonteEsfinge(mConteudoJson[k])
  }
}

def buscarDadosTce(itemDados) {
  def mDadosParaFonte = [:]
  def page = 0
  def quantidadeRegistros = itemDados.quantidadeInformacaoFase
  
  while (quantidadeRegistros > 0) {  
    //imprimir "itemDados >>>> $itemDados"
    consultaListarInformacao = listarInformacao(itemDados, page)

    if (consultaListarInformacao.sucesso()) {
      jsonListarInformacao = consultaListarInformacao.json()
      jsonDadosContent = jsonListarInformacao.content
      //imprimir "jsonListarInformacao: $jsonListarInformacao"
      jsonDadosContent.each() { itemContent ->
        codigoRegistro = itemContent.codigoRegistro
        quantidadeInformacoes = itemContent.quantidadeInformacoes
        //imprimir "quantidadeInformacoes: $quantidadeInformacoes"
        //imprimir "itemContent: $itemContent"
        pageDetalhes = 0 
        
        while (quantidadeInformacoes > 0) {
          pageDetalhes++
          retornoConsulta = listarDetalhesInformacao(itemDados, codigoRegistro, pageDetalhes)
          
          if (retornoConsulta.sucesso()) {
            jsonDadosRetorno = retornoConsulta.json()
            //imprimir "jsonDadosRetorno: $jsonDadosRetorno"
            jsonDadosRetorno.dados.content.each { itemRemessa ->
              //imprimir "itemRemessa: $itemRemessa"
              if (mDadosParaFonte[codigoRegistro]) {
                mDadosParaFonte[codigoRegistro].dadosRemessa << itemRemessa
              } else {
                mDadosParaFonte[codigoRegistro] = ["dadosRemessa": [itemRemessa],
                                                   "content"     : itemContent]
              }
              quantidadeInformacoes--
              //imprimir "quantidadeInformacoes: $quantidadeInformacoes"
            }
          } else {
            informaCodigoStatusHttp(retornoConsulta, "listarDetalhesInformacao")
          }
        }
        quantidadeRegistros--
        //imprimir "Qtdade Registros: $quantidadeRegistros"
      }
    } else {
      informaCodigoStatusHttp(consultaListarInformacao, "listarInformacao")
    }
    page++
  }
  
  return mDadosParaFonte
}

def listarInformacao(identificador, page = 0) {
  def urlConsultaCodigoRegistro = "${ambiente}/listarInformacao"
  def conteudoCodigoRegistro = ["dataInicial"                : dataInicial.toString(),
                                "dataFinal"                  : dataFinal.toString(),
                                "identificadorModulo"        : identificadorModulo,
                                "identificadorAssunto"       : identificador.idAssunto,
                                "identificadorInformacaoFase": identificador.idInformacaoFase,
                                "identificadoresRemessas"    : identificador.identificadoresRemessas,
                                "identificadorUGs"           : [identificadorUGs],
                                "page"                       : page]
  
  try {
    conteudoListarInformacao = Http.servico(urlConsultaCodigoRegistro).cabecalho('auth_token', auth_token).cabecalho('content_type', content_type).POST(JSON.escrever(conteudoCodigoRegistro))
  } catch (Exception error) {
    imprimir "Erro ao executar o serviço listarInformacao: $error"
  }
  //imprimir conteudoListarInformacao.imprimir()
  
  return conteudoListarInformacao
}

def listarDetalhesInformacao(identificador, itemCodigoRegistro, pageDetalhes = 1) {
  def urlConsulta = "${ambiente}/listarDetalhesInformacao/${pageDetalhes}/20"
  def conteudo = ["codigoRegistro"             : itemCodigoRegistro.toString(),
                  "dataInicial"                : dataInicial.toString(),
                  "dataFinal"                  : dataFinal.toString(),
                  "identificadorModulo"        : identificadorModulo,
                  "identificadorAssunto"       : identificador.idAssunto,
                  "identificadorInformacaoFase": identificador.idInformacaoFase,
                  "identificadorUGs"           : [identificadorUGs]]
  
  try {
    return Http.servico(urlConsulta).cabecalho('auth_token', auth_token).cabecalho('content_type', content_type).POST(JSON.escrever(conteudo)) 
  } catch (Exception error) {
    imprimir "Erro ao executar o serviço listarDetalhesInformacao: $error"
  }
}

def informaCodigoStatusHttp(respostaHttp, operacao) {
  if (respostaHttp?.ehJson() ?: false) {
    def jsonRetorno = respostaHttp?.json()
    
    try {
      if ((jsonRetorno.codigo() ?: 0) == 401) {
        suspender "\nA execução requer autenticação do usuário. ($operacao)"
      }
      
      if ((jsonRetorno.codigo() ?: 0) == 501) {
        suspender "\nOcorreu um erro interno no TCE ao executar a operação $operacao."
      }
    } catch (Exception e) {
      suspender "\n${jsonRetorno} ($operacao)"
    }
  } else {
    if (respostaHttp?.conteudo()) {
      suspender "\n${respostaHttp.conteudo()}"
    } else {
      suspender "\nServiço do TCE indiponível! ($operacao)"
    }
  }
}

def adicionaRegistroFonteEsfinge(paramsCria) {
  dadosEnvioJson = JSON.escrever(paramsCria.dadosEnvio)

  sHashDadosEnvio = (Hash.padraoMD5().codifica(dadosEnvioJson).texto())
  
  oConteudoFonte = [nomeTce                        : "e-Sfinge_TCE-SC_${paramsCria.ambienteTce}".toString(),
                    idDado                         : paramsCria.idDado ? paramsCria.idDado.toLong() : 0,
                    tipoDado                       : paramsCria.tipoDado ? paramsCria.tipoDado.toString() : "",
                    nomeArquivo                    : paramsCria.assunto,
                    operacaoEnvio                  : "INCLUIR",
                    codigoTce                      : paramsCria.codigoTce.toString(),
                    dadosEnvio                     : sHashDadosEnvio,
                    dadosEnvioJson                 : dadosEnvioJson,
                    dadosRetorno                   : JSON.escrever(paramsCria.dadosRetorno),
                    status                         : "SUCESSO",
                    sistema                        : paramsCria.sistema,
                    dataHoraCriacao                : paramsCria.dataHoraCriacao.format("yyyy-MM-dd'T'HH:mm:ss.SSS"),
                    ambienteTce                    : paramsCria.ambienteTce,
                    usuarioAlteracao               : contextoExecucao.usuario.id.toString(),           // Gravar nesse campo pra saber que foi importado do tce e quem fez
                    dataHoraAlteracao              : Datas.hoje().format("yyyy-MM-dd'T'HH:mm:ss.SSS"), // Gravar nesse campo pra saber que foi importado do tce e quando
                    tipoVinculoDadosFuncionais     : paramsCria.tipoVinculo ?: "",
                    tipoMovimentacaoDadosFuncionais: paramsCria.tipoMovimentacao ?: ""]
  
  try {
    //Verifica se já esta na fonte e paramatro
    if (fVerificaJaFoiEnviado(oConteudoFonte)) {
      imprimir "Registro já existe, não importado >> $oConteudoFonte"
    } else if (oConteudoFonte.idDado == 0 || oConteudoFonte.idDado == "") {
      imprimir "Campos idDado ou tipoDado sem informação. Verificar >> $oConteudoFonte"
    } else {
      Dados.'folha-integracao'.v1.envioEsfinge.importa(conteudo: oConteudoFonte)
      imprimir "Registro importado >> $oConteudoFonte" 
    }
  } catch(Exception error){
    imprimir "Erro interno adicionaRegistroFonteEsfinge: $error."
  }
}

def fonteIntegracao() {
  return Dados.'folha-integracao'.v1
}

def fVerificaJaFoiEnviado(paramsVerifica) {
  def bJaEnviado = false
      
  if (paramsVerifica.nomeArquivo in ["atualizacaoCargo","atualizacaoCargoComplemento"]) {
    if (paramsVerifica.tipoDado.length() > 5200) {
      imprimir "Reduzio tamanho tipoDado. idDado: $paramsVerifica.idDado"
      def sTipoDadoReduzido = paramsVerifica.tipoDado.substring(0, 5200)
      
      sCriteriosControleTCE  = "nomeTce = '${paramsVerifica.nomeTce}'"
      sCriteriosControleTCE += " and idDado = ${paramsVerifica.idDado}"
      sCriteriosControleTCE += " and tipoDado elike '${sTipoDadoReduzido}'"
      sCriteriosControleTCE += " and nomeArquivo = '${paramsVerifica.nomeArquivo}'"
      sCriteriosControleTCE += " and sistema = '${paramsVerifica.sistema}'"
      sCriteriosControleTCE += " and status = 'SUCESSO'"
    } else {
      def tipoDadoSemPipe = paramsVerifica.tipoDado.replace("|", "")
      
      sCriteriosControleTCE  = "nomeTce = '${paramsVerifica.nomeTce}'"
      sCriteriosControleTCE += " and idDado = ${paramsVerifica.idDado}"
      sCriteriosControleTCE += " and (tipoDado = '${paramsVerifica.tipoDado}' or tipoDado = '$tipoDadoSemPipe')"
      sCriteriosControleTCE += " and nomeArquivo = '${paramsVerifica.nomeArquivo}'"
      sCriteriosControleTCE += " and sistema = '${paramsVerifica.sistema}'"
      sCriteriosControleTCE += " and status = 'SUCESSO'"
    }
  } else {
    sCriteriosControleTCE  = "nomeTce = '${paramsVerifica.nomeTce}'"
    sCriteriosControleTCE += " and idDado = ${paramsVerifica.idDado}"
    sCriteriosControleTCE += " and tipoDado = '${paramsVerifica.tipoDado}'"
    sCriteriosControleTCE += " and nomeArquivo = '${paramsVerifica.nomeArquivo}'"
    sCriteriosControleTCE += " and sistema = '${paramsVerifica.sistema}'"
    sCriteriosControleTCE += " and status = 'SUCESSO'"
  }

  sCamposControleTCE = "codigoTce, operacaoEnvio, dadosEnvio"
  //imprimir "Criterio fVerificaJaFoiEnviado: $sCriteriosControleTCE"
  oControleTce = fonteIntegracao().envioEsfinge.busca(criterio: sCriteriosControleTCE, campos: sCamposControleTCE, ordenacao: "dataHoraCriacao desc", primeiro: true)
  
  if (oControleTce.operacaoEnvio == "INCLUIR") {
    bJaEnviado = true
  }
   
  return bJaEnviado
}

def buscaFuncionarioPorMatricula() {
  if (mFuncionarioMatricula) { return mFuncionarioMatricula }
  
  fonteIntegracao().funcionario.buscarTodosComHistorico(campos: "id, vigencia, matricula, numero, pessoaId, camposAdicionais(padrao(matricula_do_funcionario), betha_esfinge_padrao(matricula_do_funcionario, gerar_para_tce))",
                                                        criterio: "vigencia <= '${dataFinalParametro}T23:59:59' and operacao != 'REMOVER'").each {
    
    iChave = it.matriculaId.toInteger() ?: it.id.toInteger() // Quando é o último histórico o matriculaId é nulo, e o valor é mostrado no campo id.
    
    if (mFuncionarioMatricula[iChave] && mFuncionarioMatricula[iChave].vigencia >= it.vigencia) return
    else {
      sCampoAdicPadraoMatricula  = it.camposAdicionais?.padrao?.matricula_do_funcionario ?: 0;
      sCampoAdicEsfingeMatricula = it.camposAdicionais?.betha_esfinge_padrao?.matricula_do_funcionario ?: 0;
      
      // Se não encontrar a matricula do funcionario no historico da época, busca no atual
      if (sCampoAdicPadraoMatricula == 0 && sCampoAdicEsfingeMatricula == 0) {
        oDadosFunc = fonteIntegracao().funcionario.buscarTodosComHistorico(campos   : "camposAdicionais(padrao(matricula_do_funcionario), betha_esfinge_padrao(matricula_do_funcionario))",
                                                                           criterio : "(matriculaId = $iChave or id = $iChave) and operacao != 'REMOVER'",
                                                                           ordenacao: "vigencia desc",
                                                                           primeiro : true)
        
        if (oDadosFunc && (oDadosFunc.camposAdicionais?.padrao?.matricula_do_funcionario ?: "")) {
          sCampoAdicPadraoMatricula  = oDadosFunc.camposAdicionais?.padrao?.matricula_do_funcionario;
        }
        
        if (oDadosFunc && (oDadosFunc.camposAdicionais?.betha_esfinge_padrao?.matricula_do_funcionario ?: "")) {
          sCampoAdicEsfingeMatricula = oDadosFunc.camposAdicionais?.betha_esfinge_padrao?.matricula_do_funcionario ?: 0;
        }
      }
      
      mFuncionarioMatricula[iChave] = ["pessoaId"                 : it.pessoaId,
                                       "matricula"                : it.matricula,
                                       "numero"                   : it.numero,
                                       "campoAdicPadraoMatricula" : sCampoAdicPadraoMatricula,
                                       "campoAdicEsfingeMatricula": sCampoAdicEsfingeMatricula,
                                       "vigencia"                 : it.vigencia]
    }
  }
  
  return mFuncionarioMatricula
}

def buscaEstagiarioPorMatricula() {
  if (mEstagiarioMatricula) { return mEstagiarioMatricula }
  
  fonteIntegracao().estagiario.buscarTodosComHistorico(campos: "id, vigencia, matricula, numero, pessoaId, camposAdicionais(padrao(matricula_do_funcionario), betha_esfinge_padrao(matricula_do_funcionario, gerar_para_tce))",
                                                       criterio: "vigencia <= '${dataFinalParametro}T23:59:59' and operacao != 'REMOVER'").each {
    
    iChave = it.matriculaIdOrigem.toInteger() ?: it.id.toInteger() // Quando é o último histórico o matriculaIdOrigem é nulo, e o valor é mostrado no campo id.
    
    if (mEstagiarioMatricula[iChave] && mEstagiarioMatricula[iChave].vigencia >= it.vigencia) return
    else mEstagiarioMatricula[iChave] = ["pessoaId"                 : it.pessoaId,
                                         "matricula"                : it.matricula,
                                         "numero"                   : it.numero,
                                         "campoAdicPadraoMatricula" : it.camposAdicionais?.padrao?.matricula_do_funcionario ?: 0,
                                         "campoAdicEsfingeMatricula": it.camposAdicionais?.betha_esfinge_padrao?.matricula_do_funcionario ?: 0,
                                         "vigencia"                 : it.vigencia]
  }
  
  return mEstagiarioMatricula
}

def buscaAposentadoPorMatricula() {
  if (mAposentadoMatricula) { return mAposentadoMatricula }
  
  fonteIntegracao().aposentado.buscarTodosComHistorico(campos: "id, vigencia, matricula, numero, pessoaId, camposAdicionais(padrao(matricula_do_funcionario), betha_esfinge_padrao(matricula_do_funcionario, gerar_para_tce))",
                                                       criterio: "vigencia <= '${dataFinalParametro}T23:59:59' and operacao != 'REMOVER'").each {
    
    iChave = it.matricula
    
    if (mAposentadoMatricula[iChave] && mAposentadoMatricula[iChave].vigencia >= it.vigencia) return
    else mAposentadoMatricula[iChave] = ["pessoaId"                 : it.pessoaId,
                                         "matricula"                : it.matricula,
                                         "numero"                   : it.numero,
                                         "campoAdicPadraoMatricula" : it.camposAdicionais?.padrao?.matricula_do_funcionario ?: 0,
                                         "campoAdicEsfingeMatricula": it.camposAdicionais?.betha_esfinge_padrao?.matricula_do_funcionario ?: 0,
                                         "vigencia"                 : it.vigencia]
  }
  
  return mAposentadoMatricula
}

def buscaPensionistaPorMatricula() {
  if (mPensionistaMatricula) { return mPensionistaMatricula }
  
  fonteIntegracao().pensionista.buscarTodosComHistorico(campos: "id, vigencia, matricula, numero, pessoaId, camposAdicionais(padrao(matricula_do_funcionario), betha_esfinge_padrao(matricula_do_funcionario, gerar_para_tce))",
                                                        criterio: "vigencia <= '${dataFinalParametro}T23:59:59' and operacao != 'REMOVER'").each {
    
    iChave = it.matricula
    
    if (mPensionistaMatricula[iChave] && mPensionistaMatricula[iChave].vigencia >= it.vigencia) return
    else mPensionistaMatricula[iChave] = ["pessoaId"                 : it.pessoaId,
                                          "matricula"                : it.matricula,
                                          "numero"                   : it.numero,
                                          "campoAdicPadraoMatricula" : it.camposAdicionais?.padrao?.matricula_do_funcionario ?: 0,
                                          "campoAdicEsfingeMatricula": it.camposAdicionais?.betha_esfinge_padrao?.matricula_do_funcionario ?: 0,
                                          "vigencia"                 : it.vigencia]
  }
  
  return mPensionistaMatricula
}

def buscaIdFuncionarioPorMatricula(numeroMatricula) {
  def numeroIdFunc = 0
  def mFuncionario = buscaFuncionarioPorMatricula()

  numeroIdFunc = mFuncionario.find{ it.value.campoAdicPadraoMatricula == numeroMatricula}?.getKey() ?: 0
  if (!numeroIdFunc) { numeroIdFunc = mFuncionario.find{ it.value.campoAdicEsfingeMatricula == numeroMatricula}?.getKey() ?: 0 }
  if (!numeroIdFunc) { numeroIdFunc = mFuncionario.find{ it.value.matricula == numeroMatricula}?.getKey() ?: 0 }

  return numeroIdFunc
}

def buscaIdEstagiarioPorMatricula(numeroMatricula) {
  def numeroIdEsta = 0
  def mEstagiario = buscaEstagiarioPorMatricula()

  numeroIdEsta = mEstagiario.find{ it.value.campoAdicPadraoMatricula == numeroMatricula}?.getKey() ?: 0
  if (!numeroIdEsta) { numeroIdEsta = mEstagiario.find{ it.value.campoAdicEsfingeMatricula == numeroMatricula}?.getKey() ?: 0 }
  if (!numeroIdEsta) { numeroIdEsta = mEstagiario.find{ it.value.matricula == numeroMatricula}?.getKey() ?: 0 }

  return numeroIdEsta
}

def buscaTiposAto() {
  if (mTipoAto) { return mTipoAto }

  Dados.pessoal.v2.tiposAto.busca(campos: "id, descricao, classificacao").each {
    mTipoAto[it.id.toInteger()] = it
  }
  
  return mTipoAto
}

def buscaListaAto() {
  if (lAto) { return lAto }
  
  fonteIntegracao().ato.buscarTodos(campos: "id, numero, dataInicial, dataFinal, dataPublicacao, dataVigora, tipoId").each {
    lAto << it
  }
  
  return lAto
}
/******Fim das funções******/

def montaIdDadoConcurso(numeroEdital) {
  return Dados.rh.v1.recrutamentoSelecao.busca(criterio: "numeroEdital = '$numeroEdital'", campos: "id", primeiro: true)?.id ?: 0
}

def montaIdDadoAlteracaoPosse(numeroEdital, numeroInscricao) {
  def convocacaoId = 0
  def oDadosConvocacao = Dados.rh.v1.convocacao.busca(campos: "id, motivoCancelamentoPosse, motivoProrrogacaoPosse, candidato(codigoInscricao, concursoProcessoSeletivo(numeroEdital))",
                                                      criterio: "tipoConvocacao in ('CANCELADO_POSSE', 'PRORROGAR_POSSE')") 
  for (conv in oDadosConvocacao) {
    if (conv.candidato.concursoProcessoSeletivo.numeroEdital == numeroEdital && conv.candidato.codigoInscricao == numeroInscricao.toInteger() &&
        (conv.motivoCancelamentoPosse != "" || conv.motivoProrrogacaoPosse != "")) {
      //imprimir "lDadosConvocacao: $conv.id"
      convocacaoId = conv.id
      break
    }
  }
  
  return convocacaoId
}

def montaIdVinculoInativo(dadosVinculo) {
  def matricula = 0
  def sVigenciaSituacaoVinculo = formataDataLeiauteTce(dadosVinculo.dataInicioVigenciaSituacaoVinculo)
  
  if (dadosVinculo.especificacaoVinculo.toInteger() == 99) {
    sCriterioAposentado = "dataCessacao = $sVigenciaSituacaoVinculo"
  } else {
    sCriterioAposentado = "vigencia <= '${sVigenciaSituacaoVinculo}T00:00:00'"
  }
  
  def oDadosInativo = Dados.'folha-integracao'.v1.aposentado.buscarTodosComHistorico(campos: "id, camposAdicionais(padrao(matricula_do_funcionario), betha_esfinge_padrao(matricula_do_funcionario)), matricula",
                                                                                     criterio: "$sCriterioAposentado and operacao != 'REMOVER'",
                                                                                     ordenacao: "vigencia desc") 
  for (inat in oDadosInativo) {
    if (inat.camposAdicionais?.padrao?.matricula_do_funcionario == dadosVinculo.numeroMatricula) { 
      matricula = inat.numero
      break
    }
    if (inat.camposAdicionais?.betha_esfinge_padrao?.matricula_do_funcionario == dadosVinculo.numeroMatricula) { 
      matricula = inat.numero
      break
    }
    if (inat.matricula == dadosVinculo.numeroMatricula) { 
      matricula = inat.numero
      break
    }
  }
  //imprimir "matricula: $matricula"
  return "$matricula${sVigenciaSituacaoVinculo.replace('-', '')}"
}

def montaIdVinculoPensionista(dadosVinculo) {
  def matricula = 0
  def sVigenciaSituacaoVinculo = formataDataLeiauteTce(dadosVinculo.dataInicioVigenciaVinculo)
  
  if (dadosVinculo.especificacaoVinculo.toInteger() == 99) {
    sCriterioPensionista = "dataCessacaoBeneficio = $sVigenciaSituacaoVinculo"
  } else {
    sCriterioPensionista = "vigencia <= '${sVigenciaSituacaoVinculo}T00:00:00'"
  }
  
  def oDadosPensionista = Dados.'folha-integracao'.v1.pensionista.buscarTodosComHistorico(campos: "id, camposAdicionais(padrao(matricula_do_funcionario), betha_esfinge_padrao(matricula_do_funcionario)), matricula",
                                                                                          criterio: "$sCriterioPensionista and operacao != 'REMOVER'",
                                                                                          ordenacao: "vigencia desc") 
  for (inat in oDadosPensionista) {
    if (inat.camposAdicionais?.padrao?.matricula_do_funcionario == dadosVinculo.numeroMatricula) { 
      matricula = inat.numero
      break
    }
    if (inat.camposAdicionais?.betha_esfinge_padrao?.matricula_do_funcionario == dadosVinculo.numeroMatricula) { 
      matricula = inat.numero
      break
    }
    if (inat.matricula == dadosVinculo.numeroMatricula) { 
      matricula = inat.numero
      break
    }
  }
  //imprimir "matricula: $matricula"
  return "$matricula${sVigenciaSituacaoVinculo.replace('-', '')}"
}

def montaIdDadoIngressoEstatutario(dadosIngresso) {
  //Busca id do ato
  def numeroIdAto = 0
  def sDataVigora = formataDataLeiauteTce(dadosIngresso.dataInicioVigencia)
  def sFiltroAto = "dataVigora = $sDataVigora and operacao != 'REMOVER'"
  def oDadosAto = fonteIntegracao().ato.buscarTodos(criterio: sFiltroAto, campos: "dataInicial, dataVigora, dataPublicacao, numero, id")
  
  for (ato in oDadosAto) {
    if (ato.dataInicial.format('dd/MM/yyyy') == dadosIngresso.dataAto && ato.dataPublicacao.format('dd/MM/yyyy') == dadosIngresso.dataPublicacao && ato.numero == dadosIngresso.numero) {
      numeroIdAto = ato.id
      break
    }
  }
  
  //Busca id do funcionario
  def numeroIdFunc = buscaIdFuncionarioPorMatricula(dadosIngresso.numeroMatricula)
  
  return "$numeroIdAto$numeroIdFunc"
}

def montaIdDadoIngressoContrato(dadosIngresso) {
  //Busca id do ato
  def numeroIdAto = 0
  def sDataVigora = formataDataLeiauteTce(dadosIngresso.dataInicioVigenciaAto)
  def sFiltroAto = "dataVigora = $sDataVigora and operacao != 'REMOVER'"
  def oDadosAto = fonteIntegracao().ato.buscarTodos(criterio: sFiltroAto, campos: "dataInicial, dataVigora, dataPublicacao, numero, id")
  
  for (ato in oDadosAto) {
    if (ato.dataInicial.format('dd/MM/yyyy') == dadosIngresso.dataAto && ato.dataPublicacao.format('dd/MM/yyyy') == dadosIngresso.dataPublicacaoAto && ato.numero == dadosIngresso.numeroAto) {
      numeroIdAto = ato.id
      break
    }
  }

  //Busca id do funcionario
  def numeroIdFunc = buscaIdFuncionarioPorMatricula(dadosIngresso.numeroMatricula)

  return "$numeroIdAto$numeroIdFunc"
}

def montaIdDadoParecer(dadosParecer) {
  //Busca id do ato
  def numeroIdAto = 0
  def sFiltroAto = "operacao != 'REMOVER'"
  def oDadosAto = fonteIntegracao().ato.buscarTodos(criterio: sFiltroAto, campos: "dataInicial, dataVigora, dataPublicacao, numero, id")
  
  for (ato in oDadosAto) {
    if (ato.numero == dadosParecer.numeroAto) {
      numeroIdAto = ato.id
      break
    }
  }

  //Busca id do funcionario
  def numeroIdFunc = buscaIdFuncionarioPorMatricula(dadosParecer.numeroMatricula)

  return "$numeroIdAto$numeroIdFunc$dadosParecer.tipoParecer"
}

def montaTipoDadoDadosFuncionais(dadosFuncionais) {
  return "${dadosFuncionais.dataInicioVigenciaAtoMovimentacao.substring(6, 10)}${dadosFuncionais.dataInicioVigenciaAtoMovimentacao.substring(3, 5)}${dadosFuncionais.dataInicioVigenciaAtoMovimentacao.substring(0, 2)}" +
         "${dadosFuncionais.tipoVinculo.padLeft(2, '0')}" +
         "${dadosFuncionais.tipoMovimentacao.padLeft(2, '0')}"
}

def montaIdDadoAtualizacaoCargo(dadosCargo) {
  // Busca classificação do ato
  def sClassificacao = ""

  switch (dadosCargo.tipoTextoJuridico.padLeft(2, '0')) {
    case "01": sClassificacao = /.*DECRETO.*/;           break;
    case "02": sClassificacao = /.*PORTARIA.*/;          break;
    case "03": sClassificacao = /.*RESOLUCAO.*/;         break;
    case "04": sClassificacao = /.*EDITAL.*/;            break;
    case "06": sClassificacao = /.*CONVENIO.*/;          break;
    case "07": sClassificacao = /.*MEDIDA_PROVISORIA.*/; break;
    case "08": sClassificacao = /.*CONTRATO.*/;          break;
    case "09": sClassificacao = /.*LEI_AUTORIZATIVA.*/;  break;
    case "10": sClassificacao = /.*ESTATUTO_SOCIAL.*/;   break;
    case "11": sClassificacao = /.*LEI_CRIACAO.*/;       break;
    case "05": sClassificacao = /.*LEI.*/;               break;
  }
  
  //Busca id do ato
  def numeroIdAto = 0
  def mDadosTipoAto = buscaTiposAto()
  def lDadosAto = buscaListaAto() 

  lAtoNumero = lDadosAto.findAll{ it.numero == dadosCargo.numeroTextoJuridico }
  
  if (lAtoNumero.size() == 1) {
    numeroIdAto = lAtoNumero.id[0]
    //imprimir "Apenas 1 numero de ato - $lAtoNumero.id"
  } else if (sClassificacao) {
    //imprimir "Atos repetidos - $lAtoNumero"
    for (ato in lAtoNumero) {
      //imprimir mDadosTipoAto[ato.tipoId.toInteger()]?.classificacao + " ==~ "+ sClassificacao + " - " + (mDadosTipoAto[ato.tipoId.toInteger()]?.classificacao ==~ sClassificacao)

      if (mDadosTipoAto[ato.tipoId.toInteger()]?.classificacao ==~ sClassificacao) {
        numeroIdAto = ato.id
        break
      }
    }
  } else {
    //imprimir "Tipo texto juridico = 12"
    for (ato in lAtoNumero) {
      def sTipoAtoClassificacao = mDadosTipoAto[ato.tipoId.toInteger()]?.classificacao
      if (!(sTipoAtoClassificacao ==~ /.*DECRETO.*/)           &&
          !(sTipoAtoClassificacao ==~ /.*PORTARIA.*/)          &&
          !(sTipoAtoClassificacao ==~ /.*RESOLUCAO.*/)         &&
          !(sTipoAtoClassificacao ==~ /.*EDITAL.*/)            &&
          !(sTipoAtoClassificacao ==~ /.*CONVENIO.*/)          &&
          !(sTipoAtoClassificacao ==~ /.*MEDIDA_PROVISORIA.*/) &&
          !(sTipoAtoClassificacao ==~ /.*CONTRATO.*/)          &&
          !(sTipoAtoClassificacao ==~ /.*LEI_AUTORIZATIVA.*/)  &&
          !(sTipoAtoClassificacao ==~ /.*ESTATUTO_SOCIAL.*/)   &&
          !(sTipoAtoClassificacao ==~ /.*LEI_CRIACAO.*/)       &&
          !(sTipoAtoClassificacao ==~ /.*LEI.*/))               {
        numeroIdAto = ato.id
        break
      }
    }
  }
  
  return numeroIdAto
}

def montaIdETipoDadoServidor(numeroMatricula) {
  def dadosServidor = 0
  
  // Busca Funcionario
  def mFuncionario = buscaFuncionarioPorMatricula()

  dadosServidor = mFuncionario.find{ it.value.campoAdicPadraoMatricula == numeroMatricula}?.getValue() ?: []
  if (!dadosServidor) { dadosServidor = mFuncionario.find{ it.value.campoAdicEsfingeMatricula == numeroMatricula}?.getValue() ?: [] }
  if (!dadosServidor) { dadosServidor = mFuncionario.find{ it.value.matricula == numeroMatricula}?.getValue() ?: [] }
  //imprimir "Funcionario >> $dadosServidor"
  if (dadosServidor) { return [idDado: dadosServidor.numero, tipoDado: dadosServidor.matricula] }
  
  // Busca Estagiario
  def mEstagiario = buscaEstagiarioPorMatricula()

  dadosServidor = mEstagiario.find{ it.value.campoAdicPadraoMatricula == numeroMatricula}?.getValue() ?: []
  if (!dadosServidor) { dadosServidor = mEstagiario.find{ it.value.campoAdicEsfingeMatricula == numeroMatricula}?.getValue() ?: [] }
  if (!dadosServidor) { dadosServidor = mEstagiario.find{ it.value.matricula == numeroMatricula}?.getValue() ?: [] }
  //imprimir "Esatgiario >> dadosServidor"
  if (dadosServidor) { return [idDado: dadosServidor.numero, tipoDado: dadosServidor.matricula] }
  
  // Busca Aposentado
  def mAposentado = buscaAposentadoPorMatricula()

  dadosServidor = mAposentado.find{ it.value.campoAdicPadraoMatricula == numeroMatricula}?.getValue() ?: []
  if (!dadosServidor) { dadosServidor = mAposentado.find{ it.value.campoAdicEsfingeMatricula == numeroMatricula}?.getValue() ?: [] }
  if (!dadosServidor) { dadosServidor = mAposentado.find{ it.value.matricula == numeroMatricula}?.getValue() ?: [] }
  //imprimir "Aposentado >> dadosServidor"
  if (dadosServidor) { return [idDado: dadosServidor.numero, tipoDado: dadosServidor.matricula] }
  
  // Busca Pensionista
  def mPensionista = buscaPensionistaPorMatricula()

  dadosServidor = mPensionista.find{ it.value.campoAdicPadraoMatricula == numeroMatricula}?.getValue() ?: []
  if (!dadosServidor) { dadosServidor = mPensionista.find{ it.value.campoAdicEsfingeMatricula == numeroMatricula}?.getValue() ?: [] }
  if (!dadosServidor) { dadosServidor = mPensionista.find{ it.value.matricula == numeroMatricula}?.getValue() ?: [] }
  //imprimir "Pensionista >> dadosServidor"
  if (dadosServidor) { return [idDado: dadosServidor.numero, tipoDado: dadosServidor.matricula] }
  
  //Caso não encontre retorna 0 (zero)
  return [idDado: 0, tipoDado: 0]
}