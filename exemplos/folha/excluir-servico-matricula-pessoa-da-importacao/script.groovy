arquivo = parametros.arquivo.valor
ignorarCabecalho = parametros.ignorarCabecalho.selecionado.valor // vem true ou false - true = 1a linha e cabecalho
delimitador = parametros.delimitador.valor // padrao ';'
EXECUTAR = parametros.EXECUTAR.selecionado.valor // false = simulacao (so mostra o que seria excluido), true = exclui de fato

urlBase = "https://pessoal.betha.cloud/service-layer/"
token = Variavel.TOKEN_FOLHA // TODO: confirmar nome real da Variavel de chave de integracao cadastrada no sistema

LOTE_MAXIMO = 300

// --- busca(primeiro:true) sem resultado nao vem nulo, vem [:] (mapa vazio) - trata os dois casos aqui ---
registroExiste = { valor ->
    se (valor == nulo) {
        return false
    }
    se (valor instanceof Map) {
        return !valor.isEmpty()
    }
    se (valor instanceof List) {
        return !valor.isEmpty()
    }
    return true
}

// --- arquivo de retorno, mostra pro usuario o que foi excluido/simulado/deu erro em cada registro ---
arquivoRetorno = Arquivo.novo("retorno_exclusao.csv", 'csv', [delimitador: ';'])
arquivoRetorno.escrever('CPF')
arquivoRetorno.escrever('Nome')
arquivoRetorno.escrever('Tipo')
arquivoRetorno.escrever('Id')
arquivoRetorno.escrever('Situacao')
arquivoRetorno.escrever('Mensagem')
arquivoRetorno.escrever('Lote')

registrarRetorno = { cpf, nome, tipoRegistro, id, situacao, mensagem, lote ->
    mensagemLimpa = mensagem ? mensagem.toString().replace(';', ',').replace('\n', ' ') : ''
    arquivoRetorno.novaLinha()
    arquivoRetorno.escrever("$cpf")
    arquivoRetorno.escrever("$nome")
    arquivoRetorno.escrever("$tipoRegistro")
    arquivoRetorno.escrever("${id ?: ''}")
    arquivoRetorno.escrever("$situacao")
    arquivoRetorno.escrever("$mensagemLimpa")
    arquivoRetorno.escrever("${lote ?: ''}")
}

// --- aguarda um lote (POST/DELETE em massa da Service Layer) terminar de processar e devolve o JSON final ---
// endpoint de lote e unico (nao filtra por tipo), mesmo para matricula/servico-autonomo/pessoa
aguardarLote = { loteId ->
    tentativas = 0
    loteJson = nulo
    while (tentativas < 20) {
        sleep(3000) // Thread.sleep nao e permitido no sandbox - sleep()/esperar() sao as formas aceitas
        tentativas = tentativas + 1
        loteResposta = Http.servico(urlBase + "v1/api/pessoa/lotes/${loteId}").chaveIntegracao(token).GET()
        loteResposta.imprimir()
        se (loteResposta.sucesso()) {
            loteJson = loteResposta.json()
            se (loteJson.situacao != "EXECUTANDO") {
                return loteJson
            }
        }
    }
    return loteJson // pode voltar ainda EXECUTANDO se passar de ~1min (20 tentativas de 3s)
}

// --- exclui um unico lote (max 300 itens) num recurso da SL, aguarda terminar e registra o retorno de cada item ---
excluirLote = { recurso, tipoRegistro, itens ->
    se (itens.isEmpty()) {
        return
    }

    idIntegracaoParaItem = [:]
    corpoLote = []
    percorrer(itens) { item ->
        idTexto = item.id.toString()
        idIntegracaoParaItem[idTexto] = item
        corpoLote << [idIntegracao: idTexto, idGerado: item.id, conteudo: [id: item.id]]
    }

    corpo = JSON.escrever(corpoLote)
    imprimir "Excluindo ${itens.size()} $tipoRegistro(s) via $recurso - payload: $corpo"
    resposta = Http.servico(urlBase + "v1/api/$recurso").chaveIntegracao(token).DELETE(corpo, Http.JSON)
    resposta.imprimir()

    se (!resposta.sucesso()) {
        percorrer(itens) { item ->
            registrarRetorno(item.cpf, item.nome, tipoRegistro, item.id, "ERRO", resposta.conteudo(), '')
        }
        return
    }

    loteId = resposta.json()?.id
    loteResultado = aguardarLote(loteId)

    se (loteResultado == nulo || loteResultado.situacao == "EXECUTANDO") {
        percorrer(itens) { item ->
            registrarRetorno(item.cpf, item.nome, tipoRegistro, item.id, "PROCESSANDO", "Lote ainda em EXECUTANDO apos aguardar - confira novamente mais tarde", loteId)
        }
        return
    }

    percorrer(loteResultado.retorno) { itemRetorno ->
        item = idIntegracaoParaItem[itemRetorno.idIntegracao]
        se (itemRetorno.situacao == "ERRO") {
            registrarRetorno(item.cpf, item.nome, tipoRegistro, item.id, "ERRO", itemRetorno.mensagem, loteId)
        } senao {
            registrarRetorno(item.cpf, item.nome, tipoRegistro, item.id, "EXCLUIDO", "Excluido com sucesso", loteId)
        }
    }
}

// --- fatia a lista em lotes de LOTE_MAXIMO antes de enviar - limite da Service Layer ---
excluirEmLotes = { recurso, tipoRegistro, todosItens ->
    inicio = 0
    while (inicio < todosItens.size()) {
        fim = Math.min(inicio + LOTE_MAXIMO, todosItens.size())
        excluirLote(recurso, tipoRegistro, todosItens.subList(inicio, fim))
        inicio = fim
    }
}

// --- leitura da planilha (exportada como CSV) ---
leitor = Arquivo.ler(arquivo, 'csv', [encoding: 'iso-8859-1'])

// tenta localizar as colunas CPF/Nome pelo cabecalho, ja que o layout da planilha nao e fixo como
// nos scripts de importacao (que tinham posicao de coluna conhecida) - se nao achar CPF, assume coluna 0
cabecalho = nulo
indiceCpf = 0
indiceNome = -1
se (ignorarCabecalho) {
    cabecalho = leitor.lerLinha().split(delimitador, -1)
    for (i = 0; i < cabecalho.size(); i++) {
        tituloColuna = cabecalho[i].trim().toUpperCase()
        se (tituloColuna == 'CPF') {
            indiceCpf = i
        }
        se (tituloColuna == 'NOME') {
            indiceNome = i
        }
    }
}
imprimir "indiceCpf: $indiceCpf | indiceNome: $indiceNome"

linhas = []
while (leitor.contemProximaLinha()) {
    linhaTexto = leitor.lerLinha()
    se (linhaTexto != nulo && linhaTexto.trim() != '') {
        linhas << linhaTexto.split(delimitador, -1)
    }
}
imprimir "Linhas lidas da planilha (sem cabecalho): ${linhas.size()}"

fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteServicoAutonomo = Dados.folha.v1.servicoAutonomo

pessoasParaExcluir = []
matriculasParaExcluir = []
servicosParaExcluir = []

percorrer(linhas) { campos ->
    cpfTexto = campos[indiceCpf]
    cpfLimpo = cpfTexto.replaceAll(/[^0-9]/, '')
    nomeArquivo = indiceNome >= 0 ? campos[indiceNome] : ''

    imprimir "cpfLimpo: $cpfLimpo | nomeArquivo: $nomeArquivo"

    se (cpfLimpo == nulo || cpfLimpo == '') {
        registrarRetorno(cpfTexto, nomeArquivo, 'PESSOA', nulo, 'ERRO', 'CPF vazio ou invalido na planilha', '')
        continuar()
    }

    pessoa = fontePessoaFisica.busca(criterio: Criterio.onde("cpf").igual(cpfLimpo), campos: "id, nome, cpf", primeiro: true)
    imprimir "pessoa: $pessoa"

    se (!registroExiste(pessoa)) {
        registrarRetorno(cpfLimpo, nomeArquivo, 'PESSOA', nulo, 'NAO_ENCONTRADA', 'Pessoa nao encontrada para este CPF', '')
        continuar()
    }

    nome = (nomeArquivo != nulo && nomeArquivo != '') ? nomeArquivo : pessoa.nome

    // so busca matricula tipo AUTONOMO - nao remove matricula de outro tipo que a pessoa eventualmente tenha
    matriculas = fonteMatriculas.busca(
        criterio: Criterio.onde("pessoa.cpf").igual(cpfLimpo).e("tipo").igual("AUTONOMO"),
        campos: "id, tipo, situacao"
    ) ?: [] // busca() sem primeiro:true parece devolver nulo (nao lista vazia) quando nao acha nada
    imprimir "matriculas AUTONOMO encontradas: $matriculas"

    se (!registroExiste(matriculas)) {
        registrarRetorno(cpfLimpo, nome, 'PESSOA', pessoa.id, 'SEM_MATRICULA_AUTONOMO', 'Pessoa encontrada, sem matricula AUTONOMO vinculada', '')
    }

    percorrer(matriculas) { matricula ->
        servicos = fonteServicoAutonomo.busca(
            criterio: Criterio.onde("matriculaId").igual(matricula.id),
            campos: "id, matriculaId, descricao, dataLancamento"
        ) ?: []
        imprimir "servicos da matricula ${matricula.id}: $servicos"

        percorrer(servicos) { servico ->
            servicosParaExcluir << [id: servico.id, cpf: cpfLimpo, nome: nome]
        }

        matriculasParaExcluir << [id: matricula.id, cpf: cpfLimpo, nome: nome]
    }

    pessoasParaExcluir << [id: pessoa.id, cpf: cpfLimpo, nome: nome]
}

imprimir "Total a excluir - servicos: ${servicosParaExcluir.size()} | matriculas: ${matriculasParaExcluir.size()} | pessoas: ${pessoasParaExcluir.size()}"

se (!EXECUTAR) {
    imprimir "EXECUTAR=false - modo simulacao, nada sera excluido de fato"
    percorrer(servicosParaExcluir) { item -> registrarRetorno(item.cpf, item.nome, 'SERVICO', item.id, 'SIMULACAO', 'Seria excluido (EXECUTAR=false)', '') }
    percorrer(matriculasParaExcluir) { item -> registrarRetorno(item.cpf, item.nome, 'MATRICULA', item.id, 'SIMULACAO', 'Seria excluido (EXECUTAR=false)', '') }
    percorrer(pessoasParaExcluir) { item -> registrarRetorno(item.cpf, item.nome, 'PESSOA', item.id, 'SIMULACAO', 'Seria excluido (EXECUTAR=false)', '') }
} senao {
    // ordem importa por dependencia de FK: servico -> matricula -> pessoa
    excluirEmLotes('servico-autonomo', 'SERVICO', servicosParaExcluir)
    excluirEmLotes('matricula', 'MATRICULA', matriculasParaExcluir)
    excluirEmLotes('pessoa', 'PESSOA', pessoasParaExcluir)
}

Resultado.arquivo(arquivoRetorno)