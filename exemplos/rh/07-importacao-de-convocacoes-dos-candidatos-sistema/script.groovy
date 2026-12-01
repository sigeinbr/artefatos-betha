Concursos = importar("importacao_preparacao_concursos")
posicao = Concursos.posicao;
TipoRegistro = Concursos.TipoRegistro;
def TipoConvocacao = Concursos.TipoConvocacao;

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]);
concurso = nulo

boolean isArquivoCriado = false;
Object registro = [:];
Object registroFinalizarImportacao = [
  tipoArquivoImportacao : "CONVOCACAO",
  idImportacao: parametros.idImportacao.valor
]

se (parametros.idConcurso.valor != null) {
  concurso = [
    descricao       : parametros.concursoDescricao.valor,
    numeroEdital    : parametros.concursoNumeroEdital.valor,
    anoConcurso     : parametros.concursoAnoConcurso.valor,
    tipoRecrutamento: parametros.concursoTipoRecrutamento.valor
  ]
  validarRegistrosArquivo(Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]), concurso);
} senao {
  validarRegistrosArquivo(Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]), null);
}

def registrosConvocacao = []

while (arquivo.contemProximaLinha()) {
  String linha = arquivo.lerLinha().toString()
  List dados = linha.split(/\|/);
  String tipoRegistro = posicao(dados, 1)
  
  if (tipoRegistro == TipoRegistro.CONVOCACAO) {
    if(Concursos.formatoDataIsValid(posicao(dados, 8, true)) == false) {
      suspender 'Formato da data de convocação está inválido.';
    }
    registrosConvocacao << dados
  }
}

registrosConvocacao = registrosConvocacao.sort { a, b ->
  def posA = posicao(a, 14, true)
  def posB = posicao(b, 14, true)
  
  if (posA == null && posB == null) return 0
  if (posA == null) return 1
  if (posB == null) return -1
  
  posA.toLong() <=> posB.toLong()
}

imprimir "Total de registros de convocação: ${registrosConvocacao.size()}"

registrosConvocacao.each { dados ->
  registro = [
    candidato: [
      codigoInscricao: posicao(dados, 6, true),
      concursoProcessoSeletivo: [
        numeroEdital: posicao(dados, 3, true),
        anoConcurso: posicao(dados, 4, true),
        tipoRecrutamento: posicao(dados, 5, true)
      ]
    ],
    tipoConvocacao: posicao(dados, 7, true),
    dataConvocacao: posicao(dados, 8, true),
    justificativa: posicao(dados, 9, true),
    motivoCancelamentoPosse: posicao(dados, 10, true),
    motivoNaoNomeacao: posicao(dados, 11, true),
    motivoCancelamentoNomeacao: posicao(dados, 12, true),
    motivoProrrogacaoPosse: posicao(dados, 13, true),
    posicao: posicao(dados, 14, true),
    idImportacao: parametros.idImportacao.valor
  ]
  
  List convocacoesAnteriores = TipoConvocacao.getConvocacoesAnteriores(posicao(dados, 7, true));
  
  for(convocacao in convocacoesAnteriores) {
    Object copia = registro.clone();
    copia['tipoConvocacao'] = convocacao
    if (convocacao == "AGUARDANDO_NOMEACAO" || convocacao == TipoConvocacao.AGUARDANDO_NOMEACAO) {
      copia['posicao'] = null;
    }
    
    imprimir "Importando convocação de candidatos do concurso ${copia?.candidato?.concursoProcessoSeletivo?.numeroEdital} - candidato : ${copia?.candidato?.codigoInscricao} - $copia.tipoConvocacao - Posição: ${copia?.posicao}"
    imprimir JSON.escrever(copia);
    Concursos.criar(copia, Concursos.convocacao)
  }
  
  imprimir "Importando convocação de candidatos do concurso ${registro?.candidato?.concursoProcessoSeletivo?.numeroEdital} - candidato : ${registro?.candidato?.codigoInscricao} - $registro.tipoConvocacao - Posição: ${registro?.posicao}"
  imprimir JSON.escrever(registro);
  Concursos.criar(registro, Concursos.convocacao)
}

if (!arquivo.contemProximaLinha()) {
  Dados.rh.v1.finalizarImportacaoArquivo.finalizarImportacao(conteudo:registroFinalizarImportacao);
}

def validarRegistrosArquivo(arquivo, concurso) {
  def encontrados = [:]
  
  while (arquivo.contemProximaLinha()) {
    String linha = arquivo.lerLinha().toString()
    List dados = linha.split(/\|/)
    
    verificaRegistrosDuplicados(dados, encontrados)
    if (concurso != null) {
      validaRegistrosPertencemConcurso(dados, concurso)
    }
  }
  
  imprimir "Nenhuma duplicidade encontrada."
}

def verificaRegistrosDuplicados(List dados, Map encontrados) {
  codigoInscricao = posicao(dados, 6, true)
  encontrados[codigoInscricao] = encontrados.getOrDefault(codigoInscricao, 0) + 1
  if (encontrados[codigoInscricao] > 1) {
    suspender 'Não foi possível prosseguir com a importação. Há candidatos com mais de um registro de convocação no arquivo.'
  }
}

def validaRegistrosPertencemConcurso(List dados, concurso) {
  if (posicao(dados, 1) == TipoRegistro.FIM) {
    return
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
