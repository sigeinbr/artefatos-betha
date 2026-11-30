//[ID]359990
//[TITULO]Betha Contábil Geração de Arquivos Encerramento/Inicio
//[ARQUIVO]Betha Contábil Geração de Arquivos Encerramento Inicio.groovy
//[TAG]Utilitários Contábil
//[NATUREZA]
//[IDENTIFICADOR]bth.contabil.encerramentoinicio.gerar.arquivo

// funções para definir os nomes dos arquivos
def lancamentoArquivoNome = {
    return "lancamentos"
}

def itensArquivoNome = {
    return "itens"
}

def contasCorrentesArquivoNome = {
    return "contasCorrentes"
}

def resultadoArquivoNome = {
    return "resultado"
}

//criação dos arquivos csv
def arquivoLancamento = {nome,variavel ->
    nome = nome.concat(String.valueOf(variavel)).concat(".csv")
    return [nome : nome , arquivo : Arquivo.novo(nome)]
}

def arquivoItem = {nome,variavel ->
    nome = nome.concat(String.valueOf(variavel)).concat(".csv")
    return [nome : nome , arquivo : Arquivo.novo(nome)]
}

def arquivoContaCorrente = {nome,variavel ->
    nome = nome.concat(String.valueOf(variavel)).concat(".csv")
    return [nome : nome , arquivo : Arquivo.novo(nome)]
}

// criação dos arquivos
//@ função sem retorno, somente escrita 
def cabecalhoLancamento = { csv ->
    csv.escrever("codigoLancto,historico")
    csv.novaLinha()
}
//@ função sem retorno, somente escrita 
def cabecalhoItens = { csv ->
    csv.escrever("codigoItem,codigoLancto,tipo,valor,par,codigoConta")
    csv.novaLinha()
}
//@ função sem retorno, somente escrita 
def cabecalhoContasCorrentes = { csv ->
    csv.escrever("codigo,codigoItem,codigoLancto,idConfiguracao,tipo,valor,componente")
    csv.novaLinha()
}


//@ função sem retorno, somente escrita 
def cabecalhoItensSaldoInicial = { csv ->
    csv.escrever("codigoItem,tipo,valor,codigoConta,historico")
    csv.novaLinha()
}
//@ função sem retorno, somente escrita 
def cabecalhoContasCorrentesSaldoInicial = { csv ->
    csv.escrever("codigo,codigoItem,idConfiguracao,tipo,valor,componente")
    csv.novaLinha()
}




// função generica que estreve o conteúdo do arquivo (lancamento,item,conta corrente)
//@ função sem retorno, somente escrita 
def escreverArquivo = { params ->
    if(!params.elementos?.componentes?:null){
        params.arquivo.escrever(params.elementos.values().join(','))
        params.arquivo.novaLinha()
    }else{
        linha = []
        componentes = params.elementos['componentes']
//        for(i in 0..(params.elementos.size()-1)){ imprimir i ; linha += params.elementos[i]} // pegando os dados e convertento em array
        for(i in params.elementos.keySet()){ if (i == "componentes") { break ; } ; linha += params.elementos[i] }
        linha = linha.join(',')
        if(componentes.size() > 0){
            def componente = "\"codigo,valor"
            for(compo in componentes) {
                componente += "\\n"
                componente += String.valueOf(compo?.codigo?:"").concat(",")
                componente += (compo?.valor?:"")
            }
            componente += "\""
            params.arquivo.escrever(linha.concat(',').concat(componente))
            params.arquivo.novaLinha()
        }else{
            params.arquivo.escrever(linha.concat(',').concat("\"codigo,valor\\n\""))
            params.arquivo.novaLinha()
        }
    }
}

// ---------------------------------------------------------------------------
// v2: coluna idsConfiguracao no arquivo de itens
// Acrescentado sem alterar as funções acima, para não afetar os scripts que ainda usam cabecalhoItens/escreverArquivo.
// ---------------------------------------------------------------------------

//@ função sem retorno, somente escrita
def cabecalhoItensV2 = { csv ->
    csv.escrever("codigoItem,codigoLancto,tipo,valor,par,codigoConta,idsConfiguracao")
    csv.novaLinha()
}

// monta o índice "codigoLancto|codigoItem" -> ids de configuração das contas correntes daquele item
// (sem repetição, em ordem crescente, ignorando idConfiguracao nulo)
def indexarIdsConfiguracao = { contasCorrentes ->
    def indice = [:]
    for (cc in contasCorrentes) {
        if (cc.idConfiguracao == null) continue
        def chave = "${cc.codigoLancto}|${cc.codigoItem}".toString()
        if (indice[chave] == null) indice[chave] = []
        def idCc = cc.idConfiguracao
        if (!indice[chave].contains(idCc)) indice[chave] << idCc
    }
    for (chave in indice.keySet().toList()) indice[chave] = indice[chave].sort() // crescente
    return indice
}

// escreve uma linha do arquivo de itens com idsConfiguracao entre aspas, ex.: 1,1,C,8315000.00,0,4004684,"[198277,198296]"
// item sem conta corrente sai com "[]". params: elementos (item), arquivo, indice (resultado de indexarIdsConfiguracao)
//@ função sem retorno, somente escrita
def escreverItemV2 = { params ->
    def item = params.elementos
    def chave = "${item.codigoLancto}|${item.codigoItem}".toString()
    def ids = params.indice[chave] ?: []
    def idsJson = "[" + ids.join(",") + "]" // JSON.escrever não está disponível dentro do módulo ("Recurso indisponível")
    params.arquivo.escrever("${item.codigoItem},${item.codigoLancto},${item.tipo},${item.valor},${item.par},${item.codigoConta},\"${idsJson}\"")
    params.arquivo.novaLinha()
}

// regra do idsConfiguracao: só vai no arquivo de itens quando há muitas contas correntes
// (quantidadeArquivosContasCorrentes do Metadados.json >= limite). O backend rejeita a coluna abaixo disso.
// Para mudar o limite, altere somente esta constante e republique este módulo.
def LIMITE_ARQUIVOS_CONTAS_CORRENTES_IDS = 5

//@ retorna true quando o arquivo de itens deve levar a coluna idsConfiguracao
def usarIdsConfiguracao = { quantidadeArquivosContasCorrentes ->
    return (quantidadeArquivosContasCorrentes ?: 0) >= LIMITE_ARQUIVOS_CONTAS_CORRENTES_IDS
}


Scripts.exportar(
    lancamentoArquivoNome : lancamentoArquivoNome,
    itensArquivoNome : itensArquivoNome,
    contasCorrentesArquivoNome  : contasCorrentesArquivoNome,
    resultadoArquivoNome : resultadoArquivoNome,
    arquivoLancamento : arquivoLancamento,
    arquivoItem : arquivoItem,
    arquivoContaCorrente  : arquivoContaCorrente,
    cabecalhoLancamento : cabecalhoLancamento,
    cabecalhoItens : cabecalhoItens,
    cabecalhoContasCorrentes  : cabecalhoContasCorrentes,
    escreverArquivo  : escreverArquivo,
    cabecalhoItensSaldoInicial : cabecalhoItensSaldoInicial, 
    cabecalhoContasCorrentesSaldoInicial : cabecalhoContasCorrentesSaldoInicial,
    cabecalhoItensV2 : cabecalhoItensV2,
    indexarIdsConfiguracao : indexarIdsConfiguracao,
    escreverItemV2 : escreverItemV2,
    usarIdsConfiguracao : usarIdsConfiguracao
)