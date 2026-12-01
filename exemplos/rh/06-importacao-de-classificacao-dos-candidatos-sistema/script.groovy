def Concursos = importar("importacao_preparacao_concursos")
posicao = Concursos.posicao;
TipoRegistro = Concursos.TipoRegistro;

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]);

boolean isArquivoCriado = false;
Object registro = [:];
boolean existeRegistroFinal = false;
Object registroFinalizarImportacao = [ tipoArquivoImportacao : "CLASSIFICACAO",
                      idImportacao: parametros.idImportacao.valor]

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
  
  if (tipoRegistro == TipoRegistro.CLASSIFICACAO) {
    
    if (isArquivoCriado) {
      imprimir "Importando avaliação das classificações de candidatos do concurso ${registro?.concurso?.numeroEdital} - cargo : ${registro?.concursoProcessoSeletivoCargo?.cargo}"
      Concursos.criar(registro, Concursos.classificacao)
    }
    
    if (!Concursos.validaCampoInteger(posicao(dados, 4, true))) {
    	suspender "Dado incorreto na importação da classificação de candidatos."	
    }
    
    registro = [
      concurso                       : [
        numeroEdital: posicao(dados, 3, true),
        anoConcurso 	: posicao(dados, 4, true),
        tipoRecrutamento: posicao(dados, 5, true)
      ],
      concursoProcessoSeletivoCargo  : [
        cargo: posicao(dados, 6, true)
      ],
      areaAtuacao : posicao(dados, 7, true) ? [
        descricao: posicao(dados, 7, true)
      ] : null,
      regiao  :  posicao(dados, 9, true) ? [
        descricao: posicao(dados, 9, true)
      ] : null,
      ordenacaoManual                : posicao(dados, 11, true, true),
      emConvocacao                   : posicao(dados, 12, true, true),
      idImportacao		: parametros.idImportacao.valor,
      concursoClassificacaoCandidatos: []
    ]
    isArquivoCriado = true;
  }
  if (tipoRegistro == TipoRegistro.CANDIDATO) {
    registro.concursoClassificacaoCandidatos.add([
      candidato: [
        codigoInscricao: posicao(dados, 2, true)
      ],
      posicao  : posicao(dados, 3, true)
    ])
    
  }
  
  if (tipoRegistro == TipoRegistro.FIM) {
    existeRegistroFinal = true; 
    executaFinalizacao(registro, registroFinalizarImportacao, Concursos);    
  }
  
}

if(existeRegistroFinal == false){
	executaFinalizacao(registro, registroFinalizarImportacao, Concursos);
}

def executaFinalizacao(registro, registroFinalizarImportacao, Concursos) {
  if(registro.size() > 0){      
      imprimir "Importando avaliação das classificações de candidatos do concurso ${registro?.concurso?.numeroEdital} - cargo : ${registro?.concursoProcessoSeletivoCargo?.cargo}"
      imprimir JSON.escrever(registro);
      Concursos.criar(registro, Concursos.classificacao)      
      Dados.rh.v1.finalizarImportacaoArquivo.finalizarImportacao(conteudo:registroFinalizarImportacao);
    } else {
      suspender "Sem registros para importar em classificação."
    }
}

def validaRegistrosPertencemConcurso(arquivo, concurso) {
  while (arquivo.contemProximaLinha()) {
    String linha = arquivo.lerLinha().toString()
    List dados = linha.split(/\|/)
    
    if (posicao(dados, 1) != TipoRegistro.CLASSIFICACAO) {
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