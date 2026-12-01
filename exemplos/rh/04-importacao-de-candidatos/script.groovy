Concursos = importar("importacao_concursos");
def TipoRegistro = Concursos.TipoRegistro;

def nomeArquivo = parametros.arquivo;
removeUltimoCaractere = Concursos.removeUltimoCaractere;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]);

fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fonteImportaPessoaFisicaConcurso = Dados.rh.v1.importarPessoaFisicaConcurso;

posicao = Concursos.posicao;

numeroRegistro = 1;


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
    
    
    Object registro = [
      concursoProcessoSeletivo     : [
        descricao      : posicao(dados, 2, true),
        numeroEdital   : posicao(dados, 3, true),
        anoConcurso    : posicao(dados, 4),
      tipoRecrutamento : posicao(dados, 5),
      ],
      concursoProcessoSeletivoCargo: [
        cargo: [
          descricao: posicao(dados, 6, true)
        ]
      ],
      regiao : posicao(dados, 7, true) ? [ descricao: posicao(dados, 7, true) ] : null,
      areaAtuacao : posicao(dados, 8, true) ? [ descricao: posicao(dados, 8, true) ] : null,      
      codigoInscricao              : posicao(dados, 9, true),
      pessoaFisica                 : [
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
      observacao                   : posicao(dados, 29)
    ]
    
    imprimir "Importando candidato CPF $registro.pessoaFisica.cpf no concurso $registro.concursoProcessoSeletivo.numeroEdital - $registro.concursoProcessoSeletivo.descricao \r\n\r\n";
    def semErros = Concursos.criar(Concursos.removeNulls(registro), Concursos.candidato);
    numeroRegistro = numeroRegistro + 1;
  }
}

def verificaPessoaFisicaOrElseCadastrarNovo(dados) {
  
  def cpf = posicao(dados, 10, true); //trocado de pos 8 para 10
  
  if(cpf != null) {
    def filtroPessoaFisica = 'cpf = "' + cpf.toString() + '"';
    dadosPessoaFisica = fontePessoaFisica.busca(criterio: filtroPessoaFisica,campos: "id, cpf");
    
    def existsPessoaFisicaComCpfInformado = dadosPessoaFisica?.find { true } != null;
    
    if(!existsPessoaFisicaComCpfInformado){
      def nomeIsValid = posicao(dados, 30, true) != null;
      def dataIsValid = formatoDataIsValid(posicao(dados, 31, true));
      def sexoIsValid = formatoSexoIsValid(posicao(dados, 32, true));
      
      
      def mensagem = !dataIsValid 
      ? 'O registro ' + numeroRegistro + ' não será importado pois o formato do campo "Data de nascimento" está inválido ou não foi informado.'
      :  !sexoIsValid
      ? 'O registro ' + numeroRegistro + ' não será importado pois o formato do campo "Sexo" está inválido ou não foi informado.'
      : !nomeIsValid 
      ? 'O registro ' + numeroRegistro + ' não será importado pois o formato do campo "Nome da pessoa" está inválido ou não foi informado.'
      : null;
      
      if(mensagem != null) imprimir(mensagem);
      
      if(!dataIsValid || !sexoIsValid || !nomeIsValid){
        return false;
      }
      Boolean importadoComSucesso = Boolean.FALSE
      retry{
        importadoComSucesso = importarPessoaFisicaConcurso(dados);
      }
      return importadoComSucesso;
    }
    
    return existsPessoaFisicaComCpfInformado;
  }
  
  imprimir('O registro ' + numeroRegistro + ' não será importado pois não foi informado um CPF.' )
  return false;
}

def formatoDataIsValid(data){
  data = data != null
  ? data.toString()
  : '';
  
  return data ==~ /\d{4}\-\d{2}\-\d{2}/;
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