def Concursos = importar("importacao_concursos")
def posicao = Concursos.posicao;
def TipoRegistro = Concursos.TipoRegistro;
def TipoConvocacao = Concursos.TipoConvocacao;

def nomeArquivo = parametros.arquivo;
def arquivo = Arquivo.ler(nomeArquivo, 'txt', [encoding: Concursos.encode, delimitador: Concursos.delimitador]);

boolean isArquivoCriado = false;
Object registro = [:];

def registrosConvocacao = []

while (arquivo.contemProximaLinha()) {
    String linha = arquivo.lerLinha().toString()
    List dados = linha.split(/\|/);
    
    String tipoRegistro = posicao(dados, 1)
    
    if (tipoRegistro == TipoRegistro.CONVOCACAO) {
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
        posicao: posicao(dados, 14, true)
    ]
    
    List convocacoesAnteriores = TipoConvocacao.getConvocacoesAnteriores(posicao(dados, 7, true));
    
    for(convocacao in convocacoesAnteriores) {
        Object copia = registro.clone();
        copia['tipoConvocacao'] = convocacao
        imprimir "Importando convocação de candidatos do concurso ${copia?.candidato?.concursoProcessoSeletivo?.numeroEdital} - candidato : ${copia?.candidato?.codigoInscricao} - $copia.tipoConvocacao - Posição: ${copia?.posicao}"
        Concursos.criar(copia, Concursos.convocacao)
    }
    
    imprimir JSON.escrever(registro)
    imprimir "Importando convocação de candidatos do concurso ${registro?.candidato?.concursoProcessoSeletivo?.numeroEdital} - candidato : ${registro?.candidato?.codigoInscricao} - $registro.tipoConvocacao - Posição: ${registro?.posicao}"
    Concursos.criar(registro, Concursos.convocacao)
}
