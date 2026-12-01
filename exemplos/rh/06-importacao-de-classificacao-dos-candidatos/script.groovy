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
  //imprimir tipoRegistro
  if (tipoRegistro == TipoRegistro.CLASSIFICACAO) {
    
    if (isArquivoCriado) {
      imprimir "Importando avaliação das classificações de candidatos do concurso ${registro?.concurso?.numeroEdital} - cargo : ${registro?.concursoProcessoSeletivoCargo?.cargo?.descricao}"
      Concursos.criar(registro, Concursos.classificacao)
    }
    
    registro = [
      concurso                       : [
        numeroEdital	: posicao(dados, 3, true),
        anoConcurso 	: posicao(dados, 4, true),
        tipoRecrutamento: posicao(dados, 5, true)
      ],
      concursoProcessoSeletivoCargo  : [
        cargo: [
          descricao: posicao(dados, 6, true)
        ]
      ],
      areaAtuacao : posicao(dados, 7, true) ? [
        descricao: posicao(dados, 7, true)
      ] : null,
      regiao  :  posicao(dados, 8, true) ? [
        descricao: posicao(dados, 8, true)
      ] : null,
      ordenacaoManual                : posicao(dados, 9, true, true),
      emConvocacao                   : posicao(dados, 10, true, true),
      concursoClassificacaoCandidatos: []
    ]
    isArquivoCriado = true;
  }
  if (tipoRegistro == TipoRegistro.CANDIDATO) {
    registro.concursoClassificacaoCandidatos.add([
      candidato: [
        codigoInscricao: posicao(dados, 2, true).toString().toLong()
      ],
      posicao  : posicao(dados, 3, true).toString().toInteger()
    ])
    
  }
  
  if (tipoRegistro == TipoRegistro.FIM) {
    imprimir "Importando avaliação das classificações de candidatos do concurso ${registro?.concurso?.numeroEdital} - cargo : ${registro?.concursoProcessoSeletivoCargo?.cargo?.descricao}"
    Concursos.criar(registro, Concursos.classificacao)
  }
}