def Concursos = importar("importacao_concursos")
def posicao = Concursos.posicao;
def TipoRegistro = Concursos.TipoRegistro;

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo,'txt', [ encoding: Concursos.encode , delimitador : Concursos.delimitador ]);


while ( arquivo.contemProximaLinha() ) { 
  
  String linha = arquivo.lerLinha().toString()
  
  List dados =  linha.split(/\|/);
  
  if ( posicao(dados, 1) == TipoRegistro.TIPOCOMISSAO ){
    
    String tipoComissao = posicao(dados, 2);
    
    Object registro = [ tipo : tipoComissao]
    
    imprimir "Importando comissão de avaliação $tipoComissao"
    
    Concursos.criar(registro, Concursos.tipoComissaoAvaliacao ) 
  }
  
}