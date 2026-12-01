def Concursos = importar("importacao_preparacao_concursos")
def posicao = Concursos.posicao;
def TipoRegistro = Concursos.TipoRegistro;

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo,'txt', [ encoding: Concursos.encode , delimitador : Concursos.delimitador ]);
Object registroFinalizarImportacao = [ tipoArquivoImportacao : "TIPO_COMISSAO_AVALIACAO",
                      idImportacao: parametros.idImportacao.valor]

while ( arquivo.contemProximaLinha() ) { 
  
  String linha = arquivo.lerLinha().toString()
  
  List dados =  linha.split(/\|/);
  
  if ( posicao(dados, 1) == TipoRegistro.TIPOCOMISSAO ){
    
    String tipoComissao = posicao(dados, 2);
    
    Object registro = [ tipo : tipoComissao,
                      idImportacao: parametros.idImportacao.valor]
    
    imprimir "Importando comissão de avaliação $tipoComissao"
    imprimir registro;
    Concursos.criar(registro, Concursos.tipoComissaoAvaliacao ) 
  }
  
}

if(!arquivo.contemProximaLinha()){
  Dados.rh.v1.finalizarImportacaoArquivo.finalizarImportacao(conteudo: registroFinalizarImportacao);
}