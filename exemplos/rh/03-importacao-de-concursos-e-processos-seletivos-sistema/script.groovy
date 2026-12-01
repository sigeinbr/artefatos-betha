def Concursos = importar("importacao_preparacao_concursos")
def posicao = Concursos.posicao;
def TipoRegistro = Concursos.TipoRegistro;

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]);

List concursos = []
List locais = []
List cargosAvaliacoes = []

Object cargoAvaliacao = [:]
Object registro = [:]
List areasAtuacoes = []
List questoes = []
List vagasPorAreaRegiao = []

boolean isArquivoCriado = false;
boolean localCriado = false;
boolean cargoAvaliacaoCriado = false;
boolean primeiroCargoAvaliacao = true;
def sequencialQuestao = 0;
boolean existeRegistroFinal = false;
Object registroFinalizarImportacao = [ tipoArquivoImportacao : "CONCURSO",
                                      idImportacao: parametros.idImportacao.valor]

while (arquivo.contemProximaLinha()) {
  
  String linha = arquivo.lerLinha().toString()
  imprimir "linha: " + linha
  List dados = linha.split(/\|/);
  
  String tipoRegistro = posicao(dados, 1)
  
  if (tipoRegistro == TipoRegistro.CONCURSO) {
    
    if (isArquivoCriado) {
      imprimir "Importando concurso ou processo seletivo $registro.descricao"
      Concursos.criar(registro, Concursos.concurso)
    }
    
    if(Concursos.formatoDataIsValid(posicao(dados, 9, true)) == false) {
      suspender 'Formato da data de prorrogação inválida.';
    }
    if(Concursos.formatoDataIsValid(posicao(dados, 10, true)) == false) {
      suspender 'Formato da data de validade está inválido.';
    }
    if(Concursos.formatoDataIsValid(posicao(dados, 11, true)) == false) {
      suspender 'Formato da data de prorrogação da validade está inválido.';
    }
    if(Concursos.formatoDataIsValid(posicao(dados, 12, true)) == false) {
      suspender 'Formato da data de prorrogação da inscrição dos isentos está inválido.';
    }
    if(Concursos.formatoDataIsValid(posicao(dados, 13, true)) == false) {
      suspender 'Formato da data de homologação está inválido.';
    }
    if(Concursos.formatoDataIsValid(posicao(dados, 14, true)) == false) {
      suspender 'Formato da data inicial da inscrição está inválido.';
    }
    if(Concursos.formatoDataIsValid(posicao(dados, 15, true)) == false) {
      suspender 'Formato da data final da inscrição está inválido.';
    }
    if(Concursos.formatoDataIsValid(posicao(dados, 16, true)) == false) {
      suspender 'Formato da data inicial da inscrição de isentos está inválido.';
    }
    if(Concursos.formatoDataIsValid(posicao(dados, 17, true)) == false) {
      suspender 'Formato da data final da inscrição de isentos está inválido.';
    }
    
    registro = [
      descricao                         : posicao(dados, 2, true),
      numeroEdital                      : posicao(dados, 3, true),
      anoConcurso                       : posicao(dados, 4),
      tipoRecrutamento                  : posicao(dados, 5),
      regimeJuridico                    : posicao(dados, 6),
      configuracaoRecrutamento          : posicao(dados, 8) == "COMPLETO"? [descricao: posicao(dados, 7)]: null,
      processo                          : posicao(dados, 8),
      dataProrrogacao                   : posicao(dados, 9, true),
      dataValidade                      : posicao(dados, 10, true),
      dataProrrogacaoValidade           : posicao(dados, 11, true),
      dataProrrogacaoInscricaoIsentos   : posicao(dados, 12, true),
      dataHomologacao                   : posicao(dados, 13, true),
      dataInicialInscricao              : posicao(dados, 14, true),
      dataFinalInscricao                : posicao(dados, 15, true),
      dataInicialInscricaoIsento        : posicao(dados, 16, true),
      dataFinalInscricaoIsentos         : posicao(dados, 17, true),
      dataPublicacaoResultados          : posicao(dados, 18),
      atoInscricao                      : posicao(dados, 19, true) ? [numeroOficial: posicao(dados, 19, true)] : null,
      atoContratacaoTemporaria          : posicao(dados, 20, true) ? [numeroOficial: posicao(dados, 20, true)] : null,
      atoInscricaoIsentos	            : posicao(dados, 21, true) ? [numeroOficial: posicao(dados, 21, true)] : null,
      responsavelExecucao               : posicao(dados, 22, true),
      executorRecrutamento              : posicao(dados, 23, true) ? [cnpj: posicao(dados, 23, true)] : null,
      observacao                        : posicao(dados, 24, true),
      flHomologacaoParcial: posicao(dados, 25) == null ? null : posicao(dados, 25, false, true),
      flProrrogacaoParcial: posicao(dados, 26) == null ? null : posicao(dados, 26, false, true),
      editais                           : [],
      cargos                            : [],
      concursoProcessoSeletivoAvaliacoes: [],
      idImportacao: parametros.idImportacao.valor
    ]
    isArquivoCriado = true;
  }
  
  if (tipoRegistro == TipoRegistro.EDITAL) {
    registro.editais.add([
      tipo      : posicao(dados, 2, true),
      ato       : posicao(dados, 3, true) ? [numeroOficial: posicao(dados, 3, true)] : null,
      observacao: posicao(dados, 4, true)
    ])
  }
  
  if (tipoRegistro == TipoRegistro.CARGO) {
    registro.cargos.add([
      cargo          : posicao(dados, 2, true),
      distribuirVagas: posicao(dados, 3),
      valorInscricao : posicao(dados, 4),
      mediaAprovacao : posicao(dados, 5),
      vagas          : [[
        quantidadeVagasComum  	  : posicao(dados, 6),
        quantidadeVagasPne    	  : posicao(dados, 7),
        quantidadeVagasRacial 	  : posicao(dados, 8),
        quantidadeVagasOutros 	  : posicao(dados, 9),
        quantidadeVagasReserva	  : posicao(dados, 10),
        quantidadeVagasIndigena	  : posicao(dados, 11),
        quantidadeVagasCompartilhado: posicao(dados, 12)
      ]],
      flProrrogacao: posicao(dados, 13) == null ? null : posicao(dados, 13, false, true),
      flHomologacao: posicao(dados, 14) == null ? null : posicao(dados, 14, false, true),
      dtHomologacao: posicao(dados, 15)
    ])
    vagasPorAreaRegiao = []
  }
  
  if (tipoRegistro == TipoRegistro.CARGOAREAREGIAO) {
    vagasPorAreaRegiao.add(
      [
        regiao                		: posicao(dados, 2, true) ? [descricao: posicao(dados, 2, true)] : null,
        areaAtuacao           		: posicao(dados, 3, true) ? [descricao: posicao(dados, 3, true)] : null,
        quantidadeVagasComum  		: posicao(dados, 4),
        quantidadeVagasPne    		: posicao(dados, 5),
        quantidadeVagasRacial 		: posicao(dados, 6),
        quantidadeVagasOutros 		: posicao(dados, 7),
        quantidadeVagasReserva		: posicao(dados, 8),
        quantidadeVagasIndigena		: posicao(dados, 9),
        quantidadeVagasCompartilhado: posicao(dados, 10)
      ])
    registro.cargos[registro.cargos.size() - 1] << [ vagas : vagasPorAreaRegiao ]
    
  }
  
  if (tipoRegistro == TipoRegistro.AVALIACAO) {
    sequencialQuestao = 0;
    if(Concursos.formatoDataIsValid(posicao(dados, 3, true)) == false) {
      suspender 'Formato da data da avaliação está inválido.';
    }
    registro.concursoProcessoSeletivoAvaliacoes.add([
      descricao            : posicao(dados, 2),
      dataAvaliacao        : posicao(dados, 3, true),
      horaInicial          : posicao(dados, 4, true),
      horaFinal            : posicao(dados, 5, true),
      configuracaoAvaliacao: posicao(dados, 6),
      caraterAvaliacao     : posicao(dados, 7),
      quantidadeQuestoes   : posicao(dados, 8),
      peso                 : posicao(dados, 9),
      pontuacaoMinima      : posicao(dados, 10),
      locaisAvaliacao      : [],
      cargos               : [],
      questoes             : []
    ])
  }
  if (tipoRegistro == TipoRegistro.AVALIACAO_SIMPLIFICADO) {
    if(Concursos.formatoDataIsValid(posicao(dados, 4, true)) == false) {
      suspender 'Formato da data da avaliação está inválido.';
    }
    registro.tipoProcessoAvaliacao = posicao(dados, 2);
    registro.tipoAvaliacao 	       = posicao(dados, 3, true);
    registro.dataAvaliacao         = posicao(dados, 4, true);
  }
  
  if (tipoRegistro == TipoRegistro.LOCAL) {
    localCriado = true;
    Object local = [
      localAvaliacao: [
        empresa: [cnpj: posicao(dados, 2)],
        bloco  : posicao(dados, 3),
        sala   : posicao(dados, 4),
      ],
      
      fiscal        : posicao(dados, 5, true) ? [cpf: posicao(dados, 5, null)] : null,
      tipoFuncao    : posicao(dados, 6, true) ? [descricao: posicao(dados, 6, true)] : null
    ]
    
    locais.add(local);
    
  } else {
    if (localCriado && registro.concursoProcessoSeletivoAvaliacoes.size() > 0) registro.concursoProcessoSeletivoAvaliacoes[registro.concursoProcessoSeletivoAvaliacoes.size() - 1] << [locaisAvaliacao: locais]
    localCriado = false;
    locais = [];
  }
  
  if ([TipoRegistro.CARGOAVALIACAO, TipoRegistro.CARGOAVALIACAOAREA].contains(tipoRegistro)) {
    sequencialQuestao = 0;
    cargoAvaliacaoCriado = true;
    if (tipoRegistro == TipoRegistro.CARGOAVALIACAO) {
      areasAtuacoes = []
      if (!primeiroCargoAvaliacao) {
        cargosAvaliacoes.add(cargoAvaliacao)
      };
        cargoAvaliacao = [
          cargo			     : posicao(dados, 2),
          distribuirAvaliacao: posicao(dados, 3),
          areasAtuacao       : []
        ]
      primeiroCargoAvaliacao = false;
    } else {
      areasAtuacoes.add([descricao: posicao(dados, 2)])
      cargoAvaliacao << [areasAtuacao: areasAtuacoes]
    }
  } else {
    if (cargoAvaliacaoCriado && registro.concursoProcessoSeletivoAvaliacoes.size() > 0) {
      cargosAvaliacoes.add(cargoAvaliacao);
      registro.concursoProcessoSeletivoAvaliacoes[registro.concursoProcessoSeletivoAvaliacoes.size() - 1] << [cargos: cargosAvaliacoes]
    }
    primeiroCargoAvaliacao = true;
    cargoAvaliacaoCriado = false;
    cargosAvaliacoes = [];
  }
  
  if (tipoRegistro == TipoRegistro.QUESTAO) {
    sequencialQuestao = sequencialQuestao +1;
    Object questao = [
      questao : sequencialQuestao,
      peso    : posicao(dados, 2),
      gabarito: posicao(dados, 3),
      tipo	  : posicao(dados, 4)
    ]
    if(registro.concursoProcessoSeletivoAvaliacoes.size() > 0) registro.concursoProcessoSeletivoAvaliacoes[registro.concursoProcessoSeletivoAvaliacoes.size() - 1].questoes << questao
  }
  
  
  if (tipoRegistro == TipoRegistro.FIM) {
    existeRegistroFinal = true;
    Dados.rh.v1.finalizarImportacaoArquivo.finalizarImportacao(conteudo:registroFinalizarImportacao);
    if(registro.size() > 0){
      imprimir "Importando concurso ou processo seletivo $registro.descricao"
      Concursos.criar(registro, Concursos.concurso)
    } else {
      suspender "Sem registros para importar em concurso público."
    }
  }
}

if(existeRegistroFinal == false){
  Dados.rh.v1.finalizarImportacaoArquivo.finalizarImportacao(conteudo:registroFinalizarImportacao);
}
