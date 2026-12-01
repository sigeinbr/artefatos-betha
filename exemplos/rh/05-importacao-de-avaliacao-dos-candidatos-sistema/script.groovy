def Concursos = importar("importacao_preparacao_concursos")
posicao = Concursos.posicao;
TipoRegistro = Concursos.TipoRegistro;

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]);

boolean existeRegistroFinal = false;
Object registroFinalizarImportacao = [ tipoArquivoImportacao : "AVALIACAO",
                      idImportacao: parametros.idImportacao.valor]

boolean isArquivoCriado = false;
Object registro = [:];

se (parametros.idConcurso.valor != null) {
  concurso = [
    descricao       : parametros.concursoDescricao.valor,
    numeroEdital    : parametros.concursoNumeroEdital.valor,
    anoConcurso     : parametros.concursoAnoConcurso.valor,
    tipoRecrutamento: parametros.concursoTipoRecrutamento.valor
  ]
  validaRegistrosPertencemConcurso(Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]), concurso);
}

while (arquivo.contemProximaLinha()) {
  
  String linha = arquivo.lerLinha().toString()
  List dados = linha.split(/\|/);
  
  String tipoRegistro = posicao(dados, 1)
  
  if (tipoRegistro == TipoRegistro.AVALIACAO) {
    
    imprimir "AVALIACAO";
    if ( isArquivoCriado ) {
      imprimir "Importando avaliação do candidato ${registro?.candidato?.codigoInscricao}"
      Concursos.criar(registro, Concursos.avaliacao)
    }
    
    if(Concursos.formatoDataIsValid(posicao(dados, 10, true)) == false) {
		suspender 'Formato da data da avaliação está inválido.';
    }
    
    isCandidatoPresente = posicao(dados, 8, true, true);
    if ((isCandidatoPresente) && (validaCampoNota(posicao(dados, 11, true)) == false)){      
      suspender 'Formato da nota da avaliação está inválido.';
    }
    

    registro = [
      concurso          : [
        numeroEdital      : posicao(dados, 3, true),
        anoConcurso       : posicao(dados, 4, true),
        tipoRecrutamento  : posicao(dados, 5, true)
      ],
      candidato : [
        codigoInscricao   : posicao(dados, 6, true)
      ],
      avaliada          : posicao(dados,7, true, true),
      compareceu        : isCandidatoPresente,   
      avaliacaoConcurso : [
        descricao		  : posicao(dados, 9),
        dataAvaliacao     : posicao(dados, 10, true)
      ],  
      nota              : posicao(dados, 11, true),
      questoes          : [],
      idImportacao		: parametros.idImportacao.valor,
    ]
    isArquivoCriado = true;
    
  }
  
  if (tipoRegistro == TipoRegistro.AVALIACAO_SIMPLIFICADO) {
    imprimir "AVALIACAO_SIMPLIFICADO";
    if ( isArquivoCriado ) {
      imprimir "Importando avaliação do candidato ${registro?.candidato?.codigoInscricao}"
      Concursos.criar(registro, Concursos.avaliacao)
    }
    
    isCandidatoPresente = posicao(dados, 8, true, true);
    if ((isCandidatoPresente) && (validaCampoNota(posicao(dados, 9, true)) == false)) {
		suspender 'Formato da nota da avaliação está inválido.';
    }
    
    registro = [
      concurso          : [
        numeroEdital      : posicao(dados, 3, true),
        anoConcurso       : posicao(dados, 4, true),
        tipoRecrutamento  : posicao(dados, 5, true)
      ],
      candidato : [
        codigoInscricao   : posicao(dados, 6, true)
      ],
      avaliada          : posicao(dados,7, true, true),
      compareceu        : isCandidatoPresente,
      nota              : posicao(dados, 9, true),
      idImportacao		: parametros.idImportacao.valor,
    ]
    isArquivoCriado = true;     
  }
  
  if (tipoRegistro == TipoRegistro.QUESTAO) {
    registro.questoes.add([
      concursoProcessoSeletivoAvaliacaoQuestao : [ questao : posicao(dados, 2, true) ],
      resposta: posicao(dados, 3, true),
      notaQuestao: posicao(dados, 4, true)
    ])
  }
  
  if ( tipoRegistro == TipoRegistro.FIM ) {
    existeRegistroFinal = true;
    executaFinalizacao(registro, registroFinalizarImportacao, Concursos);
  }
}

if(existeRegistroFinal == false){	
  executaFinalizacao(registro, registroFinalizarImportacao, Concursos);
}

def executaFinalizacao(registro, registroFinalizarImportacao, Concursos) {
  if(registro.size() > 0){
      imprimir "Importando avaliação do candidato ${registro?.candidato?.codigoInscricao}"
      imprimir JSON.escrever(registro);
      Concursos.criar(registro, Concursos.avaliacao)      
      Dados.rh.v1.finalizarImportacaoArquivo.finalizarImportacao(conteudo:registroFinalizarImportacao);
    } else {
      suspender "Sem registros para importar em avaliação."
    }
}

def validaCampoNota(info) { 
  if(info == null) return false;  
  return Caracteres.expressao(info.toString(), ~/^\d+(\.\d+)?$/).equivalente();
}

def validaRegistrosPertencemConcurso(arquivo, concurso) {
  while (arquivo.contemProximaLinha()) {
    String linha = arquivo.lerLinha().toString()
    List dados = linha.split(/\|/)
    
    if ((posicao(dados, 1) != TipoRegistro.AVALIACAO) && (posicao(dados, 1) != TipoRegistro.AVALIACAO_SIMPLIFICADO)) {
      continue;
    }
    
    descricao = posicao(dados, 2, true)
    numeroEdital = posicao(dados, 3, true)
    anoConcurso = posicao(dados, 4)
    tipoRecrutamento = posicao(dados, 5)    
    
    if (descricao != concurso.descricao || 
        numeroEdital != concurso.numeroEdital ||
        anoConcurso?.toString() != concurso.anoConcurso?.toString() ||
        tipoRecrutamento != concurso.tipoRecrutamento) {
      suspender 'Não foi possível prosseguir com a importação. Há registros no arquivo que não correspondem ao concurso selecionado.'
    }
  }
}