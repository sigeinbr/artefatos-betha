def Concursos = importar("importacao_preparacao_concursos")
def posicao = Concursos.posicao;
def TipoRegistro = Concursos.TipoRegistro;

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]);

List comissoes = []
Object registro = [:]
List membros = []
boolean isFinalRegistro = false; 
Object registroFinalizarImportacao = [ tipoArquivoImportacao : "COMISSAO_AVALIACAO",
                      idImportacao: parametros.idImportacao.valor]

while (arquivo.contemProximaLinha()) {
  
  String linha = arquivo.lerLinha().toString()
  
  List dados = linha.split(/\|/);
  
  
  
  if (posicao(dados, 1) == TipoRegistro.COMISSAO) {    
    if ( isFinalRegistro ){
      comissoes.add(registro)
      membros = []
    }
    
    if(Concursos.formatoDataIsValid(posicao(dados, 5)) == false) {
		suspender 'Formato da vigência está inválido.';
    }
    
    //Registro 01 - Comissão
    registro = [
      descricao            : posicao(dados, 2),
      ato                  : posicao(dados, 3, true) ? [numeroOficial: posicao(dados, 3, true)] : null,
      tipoComissaoAvaliacao: posicao(dados, 4),
      inicioVigencia       : Concursos.localDateToLocalDateTime(posicao(dados, 5)),
      desativado			 : "false",
      membros      : [],
      idImportacao: parametros.idImportacao.valor
    ]
  } else if (posicao(dados, 1) == TipoRegistro.MEMBRO ) {    
    //Registro 02 - Membros da comissão
    Object membro = [
      tipoFuncao  : [descricao: posicao(dados, 2)],
      pessoaFisica: [cpf: posicao(dados, 3)]
    ]
    membros.add(membro)
    isFinalRegistro = true;
  }else{
    isFinalRegistro = true;
  }
  
  registro['membros'] = membros
  
}
comissoes.add(registro)

for( comissao in comissoes){
  imprimir "Importando comissão de avaliação $comissao.descricao"
  imprimir JSON.escrever(comissao)
  Concursos.criar(comissao, Concursos.comissaoAvaliacao)
}

if(!arquivo.contemProximaLinha()){
	Dados.rh.v1.finalizarImportacaoArquivo.finalizarImportacao(conteudo: registroFinalizarImportacao);
}