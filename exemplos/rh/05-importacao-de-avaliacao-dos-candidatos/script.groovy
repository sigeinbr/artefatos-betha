def Concursos = importar("importacao_concursos")
def posicao = Concursos.posicao;
def TipoRegistro = Concursos.TipoRegistro;

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]);

boolean isArquivoCriado = false;
Object registro = [:];
while (arquivo.contemProximaLinha()) {
  
  String linha = arquivo.lerLinha().toString()
  List dados = linha.split(/\|/);
  
  String tipoRegistro = posicao(dados, 1)
  
  if (tipoRegistro == TipoRegistro.AVALIACAO) {
    
    if ( isArquivoCriado ) {
      imprimir "Importando avaliação do candidato ${registro?.candidato?.codigoInscricao}"
      Concursos.criar(registro, Concursos.avaliacao)
    }
    
    registro = [
      concurso          : [
        numeroEdital      : posicao(dados, 3, true),
        anoConcurso       : posicao(dados, 4, true),
        tipoRecrutamento  : posicao(dados, 5, true),
      ],
      candidato : [
        codigoInscricao   : posicao(dados, 6, true)
      ],
      avaliada          : posicao(dados, 7, true, true),
      compareceu        : posicao(dados, 8, true, true),   
      avaliacaoConcurso : [
        descricao		  : posicao(dados, 9),
        dataInscricao     : posicao(dados, 10, true)
      ],  
      nota              : posicao(dados, 11, true),
      questoes          : []
    ]
    isArquivoCriado = true;
  }
  
  if (tipoRegistro == TipoRegistro.QUESTAO) {
    registro.questoes.add([
      concursoProcessoSeletivoAvaliacaoQuestao : [ questao : posicao(dados, 2, true) ],
      resposta: posicao(dados, 3, true)
    ])
  }
  
  if ( tipoRegistro == TipoRegistro.FIM ) {
    imprimir JSON.escrever(registro)
    imprimir "Importando avaliação do candidato ${registro?.candidato?.codigoInscricao}"
    Concursos.criar(registro, Concursos.avaliacao)
  }
  
}