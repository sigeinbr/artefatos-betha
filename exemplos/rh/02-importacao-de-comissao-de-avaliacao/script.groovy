def Concursos = importar("importacao_concursos")
def posicao = Concursos.posicao;
def TipoRegistro = Concursos.TipoRegistro;

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]);

List comissoes = []
Object registro = [:]
List membros = []
boolean isFinalRegistro = false; 

while (arquivo.contemProximaLinha()) {
  
  String linha = arquivo.lerLinha().toString()
  
  List dados = linha.split(/\|/);
  
  
  
  if (posicao(dados, 1) == TipoRegistro.COMISSAO) {    
    if ( isFinalRegistro ){
      comissoes.add(registro)
      membros = []
    }
    
    //Registro 01 - Comissão
    registro = [
      descricao            : posicao(dados, 2),
      ato                  : posicao(dados, 3, true) ? [numeroOficial: posicao(dados, 3, true)] : null,
      tipoComissaoAvaliacao: [descricao: posicao(dados, 4)],
      inicioVigencia       : Concursos.localDateToLocalDateTime(posicao(dados, 5)),
      desativado			 : "false",
      membros              : []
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
