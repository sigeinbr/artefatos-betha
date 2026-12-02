/* // ====================================================================
// MIGRAÇÃO DE ISENÇÕES/IMUNIDADES - CARGA, BD E RASTREABILIDADE TOTAL
// ====================================================================

def arquivoUpload = parametros?.Arquivo
if (arquivoUpload == null || arquivoUpload == '' || arquivoUpload.toString() == "null") {
    suspender "ERRO DE PARÂMETRO: Nenhum arquivo foi anexado."
}

imprimir "1. Lendo o arquivo CSV para a memória primária..."

def leitorCsv = null
try {
    leitorCsv = Arquivo.ler(arquivoUpload)
} catch (Exception e) {
    suspender "ERRO DE LEITURA: O arquivo não pode ser lido."
}

if (leitorCsv == null) suspender "ERRO: O arquivo é nulo."
leitorCsv.pularLinhas(1) 

// ---------------------------------------------------------
// PASSO A: CARREGAR CSV BRUTO
// ---------------------------------------------------------
def linhasCsvBruto = []
def linhaTexto = leitorCsv.lerLinha()

while (linhaTexto != null) {
    if (linhaTexto.trim()) {
        def colunas = linhaTexto.split(';')
        if (colunas.size() >= 11) {
            linhasCsvBruto.add(colunas)
        }
    }
    linhaTexto = leitorCsv.lerLinha()
}

imprimir "Total de linhas válidas capturadas: ${linhasCsvBruto.size()}"

// ---------------------------------------------------------
// PASSO B: BUSCA MASSIVA NO BANCO DE DADOS (ALTA PERFORMANCE)
// ---------------------------------------------------------
imprimir "2. Consultando Requerentes e Benefícios no Banco de Dados..."

def codigosImoveisUnicos = linhasCsvBruto.collect { it[0]?.trim()?.replace("'", "")?.replace('"', "") }.findAll{ it }.unique()
def descricoesBeneficiosUnicas = linhasCsvBruto.collect { 
    def aCod = it[9]?.trim()?.replace("'", "")?.replace('"', "")
    def aDesc = it[10]?.trim()?.replace("'", "")?.replace('"', "")
    return "${aCod} - ${aDesc}".toString()
}.findAll{ it != " - " }.unique()

def mapaRequerentes = [:] 
def mapaBeneficios = [:]  

codigosImoveisUnicos.collate(100).each { loteCodigos ->
    def listaIn = loteCodigos.join(",")
    def filtroImoveis = "codigo in (${listaIn})"
    
    def dadosImoveis = Dados.tributos.v2.imoveis.busca(criterio: filtroImoveis, campos: "codigo, responsavel")
    percorrer (dadosImoveis) { imv ->
        if (imv.responsavel?.id) {
            mapaRequerentes[imv.codigo.toString()] = imv.responsavel.id
        }
    }
}

descricoesBeneficiosUnicas.collate(50).each { loteDesc ->
    def listaInTexto = loteDesc.collect { "'${it}'" }.join(",")
    def filtroBen = "descricao in (${listaInTexto})"
    
    def dadosBen = Dados.tributos.v2.beneficiosFiscais.busca(criterio: filtroBen, campos: "id, descricao, tipo")
    percorrer (dadosBen) { ben ->
        mapaBeneficios[ben.descricao.toString()] = [
            id: ben.id,
            tipoValor: ben.tipo?.valor 
        ]
    }
}

imprimir "Busca concluída! ${mapaRequerentes.size()} Imóveis e ${mapaBeneficios.size()} Benefícios encontrados."

// ---------------------------------------------------------
// PASSO C: MONTAGEM DOS PAYLOADS E ORDENAÇÃO
// ---------------------------------------------------------
imprimir "3. Construindo Lotes de Integração e Logs..."
def listaPayloadGeral = []

linhasCsvBruto.each { colunas ->
    def imvCod = colunas[0]?.trim()?.replace("'", "")?.replace('"', "")
    def exeAnoStr = colunas[1]?.trim()?.replace("'", "")?.replace('"', "")
    def motivoCod = colunas[2]?.trim()?.replace("'", "")?.replace('"', "")
    def motivoStr = colunas[3]?.trim()?.replace("'", "")?.replace('"', "")
    def processo = colunas[4]?.trim()?.replace("'", "")?.replace('"', "")
    def dataCompleta = colunas[5]?.trim()?.replace("'", "")?.replace('"', "")
    def dataValidade = colunas[6]?.trim()?.replace("'", "")?.replace('"', "")
    def observacao = colunas[7]?.trim()?.replace("'", "")?.replace('"', "")
    def replicado = colunas[8]?.trim()?.replace("'", "")?.replace('"', "")
    def artgcod = colunas[9]?.trim()?.replace("'", "")?.replace('"', "")
    def artigo = colunas[10]?.trim()?.replace("'", "")?.replace('"', "")
    
    Long imvCodNum = imvCod.isNumber() ? imvCod.toLong() : 0L
    def dataRequerimento = (dataCompleta && dataCompleta.length() >= 10) ? dataCompleta.substring(0, 10) : "${exeAnoStr}-01-01".toString()
    
    // Texto original completo solicitado para depuração
    def logOriginalCsv = "IMV_COD: ${imvCod} | EXE_ANO: ${exeAnoStr} | MTI_COD: ${motivoCod} | MOTIVO: ${motivoStr} | ISE_NU_PROCESSO: ${processo} | ISE_DATA: ${dataCompleta} | ISE_DATA_VALIDADE: ${dataValidade} | ISE_OBSERVACAO: ${observacao} | ISE_REPLICADO: ${replicado} | ARTG_COD: ${artgcod} | DESCRICAO_ARTG_COD: ${artigo}"

    // Resgata dados da memória
    def idRequerenteBanco = mapaRequerentes[imvCod]
    def chaveBeneficio = "${artgcod} - ${artigo}".toString()
    def dadosBeneficioBanco = mapaBeneficios[chaveBeneficio]
    
    def idBeneficioBanco = dadosBeneficioBanco?.id
    def tipoSolicitacaoBanco = dadosBeneficioBanco?.tipoValor ?: "ISENCAO" 
    
    if (idRequerenteBanco && idBeneficioBanco) {
        
        def isImunidade = (tipoSolicitacaoBanco == "IMUNIDADE")
        def tipoVigencia = isImunidade ? "ANO" : "PERIODO"
        def justificativa = isImunidade ? "Migração - Imunidade" : "Migração - Isenção"

        def manutencaoObj = [
            abrangencia: "INDIVIDUAL",
            anoVigencia: exeAnoStr.isNumber() ? exeAnoStr.toInteger() : 2024,
            idBeneficioFiscal: idBeneficioBanco,
            dtRequerimento: dataRequerimento,
            justificativa: justificativa,
            nroProcesso: processo ? processo : null,
            observacao: "${chaveBeneficio} | ${observacao}".take(255).toString(),
            processandoReferentes: "SIM",
            idRequerente: idRequerenteBanco,
            situacao: "DEFERIDO",
            tipoRequerimento: "EXTERNO",
            tipoSolicitacao: tipoSolicitacaoBanco,
            tipoVigencia: tipoVigencia
        ]

        if (tipoVigencia == "PERIODO") {
            manutencaoObj.put("dtIniVigencia", "${exeAnoStr}-01-01".toString())
            manutencaoObj.put("dtFimVigencia", "2060-12-31")
        }

        def jsonManutencao = [
            idIntegracao: "MIG_BEM_${imvCod}_${exeAnoStr}".toString(),
            manutencoesCalculos: manutencaoObj
        ]
        
        listaPayloadGeral.add([
            codigoOrdenacao: imvCodNum,
            validoParaEnvio: true,
            payloadApi: jsonManutencao,
            // Imprime o texto original anexando o SUCESSO do De/Para na nuvem
            logTexto: "${logOriginalCsv} >>> [PRONTO] REQ: ${idRequerenteBanco} | BEM: ${idBeneficioBanco} | TIPO: ${tipoSolicitacaoBanco}"
        ])
    } else {
        // Registros inconsistentes vão para o mapa também para aparecerem no Log na ordem certa
        String motivoFalha = (!idRequerenteBanco ? "REQ " : "") + (!idBeneficioBanco ? "BENEF " : "")
        listaPayloadGeral.add([
            codigoOrdenacao: imvCodNum,
            validoParaEnvio: false, // Flag arquitetônica de segurança
            payloadApi: null,
            logTexto: "${logOriginalCsv} >>> [IGNORADO] Faltou no Cloud: ${motivoFalha.trim()}"
        ])
    }
}

listaPayloadGeral.sort { it.codigoOrdenacao }

// ---------------------------------------------------------
// PASSO D: DUMP DE VALIDAÇÃO (LOG COMPLETO)
// ---------------------------------------------------------
int contadorLogs = 0
int totalValidos = 0

listaPayloadGeral.each { item ->
    if (contadorLogs < 1000) {
        imprimir item.logTexto
        contadorLogs++
    }
    if (item.validoParaEnvio) totalValidos++
}

imprimir "================================================================"
imprimir "Mapeamento concluído! Nenhum dado foi enviado para a API ainda."
imprimir "Total de registros lidos: ${listaPayloadGeral.size()}"
imprimir "Lotes PRONTOS e válidos para envio: ${totalValidos}"
imprimir "Lotes IGNORADOS (Inconsistentes): ${listaPayloadGeral.size() - totalValidos}"
imprimir "================================================================"*/

fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "codigo = 131"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)
percorrer (dadosImoveis) { itemImoveis ->
  imprimir itemImoveis
}