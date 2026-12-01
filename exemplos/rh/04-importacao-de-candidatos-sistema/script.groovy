Concursos = importar("importacao_preparacao_concursos");
TipoRegistro = Concursos.TipoRegistro;

def nomeArquivo = parametros.arquivo;
removeUltimoCaractere = Concursos.removeUltimoCaractere;
posicao = Concursos.posicao;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]);

se (parametros.idConcurso.valor != null) {
  concurso = [
    descricao       : parametros.concursoDescricao.valor,
    numeroEdital    : parametros.concursoNumeroEdital.valor,
    anoConcurso     : parametros.concursoAnoConcurso.valor,
    tipoRecrutamento: parametros.concursoTipoRecrutamento.valor
  ]
  validaRegistrosPertencemConcurso(Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]), concurso);
}


fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteImportaPessoaFisicaConcurso = Dados.rh.v1.importarPessoaFisicaConcurso;


numeroRegistro = 1;
Object registroFinalizarImportacao = [ tipoArquivoImportacao : "CANDIDATO",
                                      idImportacao: parametros.idImportacao.valor]

while (arquivo.contemProximaLinha()) {
  
  String linha = arquivo.lerLinha().toString()
  List dados = linha.split(/\|/);
  
  String tipoRegistro = posicao(dados, 1)
  
  if (tipoRegistro == TipoRegistro.CANDIDATO) {
    def canContinue = verificaPessoaFisicaOrElseCadastrarNovo(dados);
    
    if(!canContinue) {
      numeroRegistro = numeroRegistro + 1;
      continue;
    }
    
    if(Concursos.formatoDataIsValid(posicao(dados, 11, true)) == false) {
      suspender 'Formato da data de inscrição está inválido.';
    }
    
    Object registro = [
      concursoProcessoSeletivo     : [
        descricao      : posicao(dados, 2, true),
        numeroEdital   : posicao(dados, 3, true),
        anoConcurso    : posicao(dados, 4),
        tipoRecrutamento : posicao(dados, 5),
      ],
      concursoProcessoSeletivoCargo: [
        cargo: posicao(dados, 6, true)
      ],
      regiao : posicao(dados, 7, true) ? [ descricao: posicao(dados, 7, true) ] : null,
      areaAtuacao : posicao(dados, 8, true) ? [ descricao: posicao(dados, 8, true) ] : null,      
      codigoInscricao              : posicao(dados, 9, true),
      pessoaFisica       
      : [
        cpf: posicao(dados, 10, true)
      ],
      dataInscricao                : posicao(dados, 11, true),
      situacaoInscricao            : posicao(dados, 12, true),
      situacaoCandidato            : posicao(dados, 13, true),
      isentoInscricao              : posicao(dados, 14, true, true),
      motivoIsencao                : posicao(dados, 15, true),
      condicaoEspecial             : posicao(dados, 16, true, true),
      recursoCondicaoEspecial      : posicao(dados, 17, true),
      primeiroContato              : posicao(dados, 18, true),
      telefonePrimeiroContato      : posicao(dados, 19, true),
      segundoContato               : posicao(dados, 20, true),
      telefoneSegundoContato       : posicao(dados, 21, true),
      cotista                      : posicao(dados, 22, true),
      lactante                     : posicao(dados, 23, true, true),
      servicoJustica               : posicao(dados, 24, true, true),
      desempregado                 : posicao(dados, 25, true, true),
      subJudice                    : posicao(dados, 26, true, true),
      horasServicoVoluntario       : posicao(dados, 27, true),
      mediaAvaliacoes			   : posicao(dados, 28, true),
      observacao                   : posicao(dados, 29),
      aprovadoImportacao           : posicao(dados, 33) == null ? null : posicao(dados, 33, false, true),
      idImportacao				   : parametros.idImportacao.valor
    ]
    
    imprimir "Importando candidato CPF $registro.pessoaFisica.cpf no concurso $registro.concursoProcessoSeletivo.numeroEdital - $registro.concursoProcessoSeletivo.descricao \r\n\r\n";
    def semErros = Concursos.criar(Concursos.removeNulls(registro), Concursos.candidato);
    numeroRegistro = numeroRegistro + 1;
  }
}

if(!arquivo.contemProximaLinha()){
  Dados.rh.v1.finalizarImportacaoArquivo.finalizarImportacao(conteudo:registroFinalizarImportacao);
}

def verificaPessoaFisicaOrElseCadastrarNovo(dados) {
  
  def cpf = posicao(dados, 10, true); //trocado de pos 8 para 10
  
  if(cpf != null) {
    def filtroPessoaFisica = 'cpf = "' + cpf.toString() + '"';
    dadosPessoaFisica = fontePessoaFisica.busca(criterio: filtroPessoaFisica,campos: "id, cpf");
    
    def existsPessoaFisicaComCpfInformado = dadosPessoaFisica?.find { true } != null;
    
    if(!existsPessoaFisicaComCpfInformado){
      if(Concursos.formatoDataIsValid(posicao(dados, 31, true)) == false) {
        suspender 'O registro ' + numeroRegistro + ' não será importado pois o formato do campo "Data de nascimento" está inválido ou não foi informado.';
      }
      
      def nomeIsValid = posicao(dados, 30, true) != null;
      def sexoIsValid = formatoSexoIsValid(posicao(dados, 32, true));
      
      def mensagem = !sexoIsValid
      ? 'O registro ' + numeroRegistro + ' não será importado pois o formato do campo "Sexo" está inválido ou não foi informado.'
      : !nomeIsValid 
      ? 'O registro ' + numeroRegistro + ' não será importado pois o formato do campo "Nome da pessoa" está inválido ou não foi informado.'
      : null;
      
      if(mensagem != null) suspender (mensagem);
      
      if(!sexoIsValid || !nomeIsValid){
        return false;
      }
      Boolean importadoComSucesso = Boolean.FALSE
      retry{
        imprimir "inserindo pessoa";
        importadoComSucesso = importarPessoaFisicaConcurso(dados);
      }
      return importadoComSucesso;
    }
    
    return existsPessoaFisicaComCpfInformado;
  }
  
  suspender ('O registro ' + numeroRegistro + ' não será importado pois não foi informado um CPF.' )
  return false;
}

def formatoSexoIsValid(sexo){
  sexo = sexo != null
  ? sexo.toString()
  : '';
  
  return ['MASCULINO','FEMININO'].contains(sexo);
}

def importarPessoaFisicaConcurso(dados) {
  
  def pessoaFisica = [
    cpf: posicao(dados, 10, true), //trocado de pos 8 para 10
    dataNascimento: posicao(dados, 31, true),
    sexo: posicao(dados, 32, true),
    nome: posicao(dados, 30, true),
    inicioVigencia: "${posicao(dados, 11, true)}T00:00:00.000Z".toString()
  ];
  try {        
    fonteImportaPessoaFisicaConcurso.importa(conteudo: pessoaFisica);
    return true
  } catch (e) {
    return mensagem("$e")
  } 
}

public mensagem(String msg) {
  String mensagemTratada = removeUltimoCaractere(msg.replaceAll(/.*"detail":/, '')).toString();
  if (ehJson(mensagemTratada)){
    def objetoMensagem = JSON.ler(mensagemTratada)
    objetoMensagem.each { entry, value -> imprimir "Não foi possível realizar a importação de pessoa física do concurso. Motivo : $value" }
    return false
  }else{
    mensagemTratada = msg.replaceAll(/.*motivo:/, '')
    
    if (mensagemTratada.contains('Já existe outra pessoa com este CPF')){
      imprimir mensagemTratada + '. O candidato será importado normalmente.'
      return true;      
    }else{
      imprimir mensagemTratada
      return false
    }
    
  }
}

def ehJson(value){
  try{
    JSON.ler(value)
    return true
  }catch(ignore){
    return false
  }
}

private retry(int times = 3, Closure errorHandler = { e -> imprimir e.message }, Closure body) {
  int retries = 0
  while (retries++ < times) {
    try {
      return body.call()
    } catch (e) {
      esperar(5000)
      errorHandler.call(e)
    }
  }
}


def validaRegistrosPertencemConcurso(arquivo, concurso) {
  while (arquivo.contemProximaLinha()) {
    String linha = arquivo.lerLinha().toString()
    List dados = linha.split(/\|/)
    
    if (posicao(dados, 1) == TipoRegistro.FIM) {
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
