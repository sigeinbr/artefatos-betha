// ====================================================================
// SCRIPT: CARGA MASSIVA NA TABELA AUXILIAR 16 (IPTU 2027)
// Ambiente: Betha Cloud (Tributos v2 / Sandbox Groovy 2.4.x)
// Correção: Estrutura try/catch nativa da JVM compatível com o Sandbox
// ====================================================================

imprimir "=== INÍCIO DA CARGA NA TABELA AUXILIAR 16 ==="

// 1. Obtenção Segura do Parâmetro de Arquivo
def parametroArquivo = parametros.arquivo?.valor ?: parametros.arquivo

if (!parametroArquivo) {
    suspender "O arquivo CSV não foi anexado nos parâmetros de execução."
}

def CODIGO_TABELA = 16
def fonteTabela = Dados.tributos.v2.tabelaAuxiliar.registros

// 2. Leitura em Streaming do CSV via BFC
def linhasParaProcessar = []

try {
    def leitor = Arquivo.ler(parametroArquivo)
    def primeiraLinha = true

    while (true) {
        def linha = leitor.lerLinha()
        if (linha == null) {
            break
        }

        def textoLinha = linha.toString().trim()
        if (!textoLinha) {
            continue
        }

        // Pula o cabeçalho se houver
        if (primeiraLinha) {
            primeiraLinha = false
            if (textoLinha.toLowerCase().contains("codigo")) {
                continue
            }
        }

        def colunas = textoLinha.split(';')
        if (colunas.length >= 2) {
            def codImovel = colunas[0]?.trim()
            def inscricao = colunas[1]?.trim()

            if (codImovel && codImovel.isNumber()) {
                linhasParaProcessar << [
                    codigo   : codImovel,
                    inscricao: inscricao
                ]
            }
        }
    }
} catch (Exception eLeitura) {
    suspender "Falha na leitura do arquivo CSV: ${eLeitura?.message}"
}

def totalLido = linhasParaProcessar.size()
imprimir "-> Total de registros válidos extraídos do CSV: ${totalLido}"

if (totalLido == 0) {
    imprimir "Nenhum registro encontrado para inserção."
    return
}

// 3. Fatiamento em Lotes para Verificação e Inserção
def tamanhoLote = 100
def lotes = linhasParaProcessar.collate(tamanhoLote)
def totalLotes = lotes.size()

def totalInseridos = 0
def totalIgnorados = 0
def errosPersistencia = 0

imprimir "-> Iniciando validação e persistência em ${totalLotes} lotes de até ${tamanhoLote} itens..."

lotes.eachWithIndex { List lote, int idx ->
    try {
        // A) Identifica quais códigos deste lote já estão cadastrados na tabela 16
        def codigosLote = lote.collect { "'${it.codigo}'" }.join(',')
        def filtroExistentes = "campo1 in (${codigosLote})"
        
        def existentesNoBanco = fonteTabela.busca(
            criterio  : filtroExistentes,
            campos    : "campo1",
            parametros: [codigoTabelaAuxiliar: CODIGO_TABELA],
            limite    : 150
        )
        
        // Conjunto de códigos existentes para busca em tempo O(1)
        def setCodigosExistentes = existentesNoBanco ? existentesNoBanco.collect { it.campo1?.toString() }.toSet() : ([] as Set)

        // B) Insere apenas os que ainda não foram gravados
        lote.each { item ->
            if (setCodigosExistentes.contains(item.codigo)) {
                totalIgnorados++
            } else {
                def conteudoRegistro = [
                    campo1: item.codigo,
                    campo2: item.inscricao
                ]

                fonteTabela.cria(
                    parametros: [codigoTabelaAuxiliar: CODIGO_TABELA],
                    conteudo  : conteudoRegistro
                )
                totalInseridos++
            }
        }

        // Log periódico a cada 20 lotes (~2.000 registros) para estabilidade da UI
        if ((idx + 1) % 20 == 0 || (idx + 1) == totalLotes) {
            imprimir "Progresso: Lote ${idx + 1}/${totalLotes} processado. Inseridos: ${totalInseridos} | Já existentes: ${totalIgnorados}"
        }

    } catch (Exception eLote) {
        errosPersistencia++
        imprimir "ERRO no processamento do lote ${idx + 1}: ${eLote?.message}"
    }
}

// 4. Fechamento Consolidado
imprimir "=== CARGA FINALIZADA COM SUCESSO ==="
imprimir "-> Total analisado no CSV: ${totalLido}"
imprimir "-> Total de novos registros inseridos: ${totalInseridos}"
imprimir "-> Total de registros ignorados (já existiam): ${totalIgnorados}"
if (errosPersistencia > 0) {
    imprimir "-> ATENÇÃO: ${errosPersistencia} lotes apresentaram falha na execução."
}