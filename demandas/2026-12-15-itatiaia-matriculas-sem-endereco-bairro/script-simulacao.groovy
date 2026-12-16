// SIMULAÇÃO: inclusão de endereço em pessoas existentes (Itatiaia). Só leitura: nada é criado nem enviado.
// Entrada: parametro "arquivos" (CSV ';' iso-8859-1, com cabecalho):
//   cpf;logradouro;numero;complemento;cep;bairro;cidade
// Processa o arquivo inteiro. Bairro e logradouro: nome igual (sem diferenciar caixa, acento e o prefixo RUA/AV) dentro do municipio.
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteMunicipios = Dados.pessoal.v2.municipios
fonteBairros = Dados.pessoal.v2.bairros
fonteLogradouros = Dados.pessoal.v2.logradouros

existe = { r -> r != null && r.id != null && r.id != 0 }
aspas = { t -> (t ?: '').toString().trim().replaceAll("'", "''") }
norm = { t -> (t ?: '').toString().trim().toUpperCase().replaceAll(' +', ' ').replaceAll('[ÁÀÂÃÄ]', 'A').replaceAll('[ÉÈÊË]', 'E').replaceAll('[ÍÌÎÏ]', 'I').replaceAll('[ÓÒÔÕÖ]', 'O').replaceAll('[ÚÙÛÜ]', 'U').replaceAll('Ç', 'C') }
semPrefixo = { t -> norm(t).replaceAll('^(RUA|AV|AVENIDA|ESTRADA|TRAVESSA|ALAMEDA|PRACA|PC|RODOVIA|LARGO) ', '') }

duplicados = [:]
usados = [:]
cacheBairros = [:]
cacheLogradouros = [:]
indiceBairros = { munId ->
  se (cacheBairros[munId] == null) {
    mapaB = [:]
    percorrer (fonteBairros.busca(criterio: "municipio.id = ${munId}", campos: "id, nome")) { bb ->
      se (mapaB[norm(bb.nome)] != null) { duplicados["B:${norm(bb.nome)}@${munId}".toString()] = true }
      mapaB[norm(bb.nome)] = bb.id
    }
    cacheBairros[munId] = mapaB
  }
  return cacheBairros[munId]
}
indiceLogradouros = { munId ->
  se (cacheLogradouros[munId] == null) {
    mapaL = [:]
    percorrer (fonteLogradouros.busca(criterio: "municipio.id = ${munId}", campos: "id, descricao")) { ll ->
      se (mapaL[norm(ll.descricao)] != null) { duplicados["L:${norm(ll.descricao)}@${munId}".toString()] = true }
      mapaL[norm(ll.descricao)] = ll.id
      se (mapaL[semPrefixo(ll.descricao)] == null) { mapaL[semPrefixo(ll.descricao)] = ll.id }
    }
    cacheLogradouros[munId] = mapaL
  }
  return cacheLogradouros[munId]
}
achar = { indice, nome ->
  achado = indice[norm(nome)]
  se (achado == null) { achado = indice[semPrefixo(nome)] }
  return achado
}

leitor = Arquivo.ler(parametros.arquivos.valor, 'csv', [encoding: 'iso-8859-1'])
leitor.pularLinhas(1)
linhas = []
while (leitor.contemProximaLinha()) {
  txt = leitor.lerLinha()
  se (txt != null && txt.trim() != '') {
    linhas << txt.split(';', -1)
  }
}
imprimir "Linhas no arquivo: ${linhas.size()}"

contagem = [LINHAS_LIDAS: 0, PESSOA_NAO_ENCONTRADA: 0, JA_TEM_ENDERECO: 0, CIDADE_NAO_ENCONTRADA: 0, CIDADE_AMBIGUA: 0, BAIRRO_EXISTENTE: 0, CRIARIA_BAIRRO: 0, LOGRADOURO_EXISTENTE: 0, CRIARIA_LOGRADOURO: 0, ENVIARIA_ENDERECO: 0]
cidadesUsadas = [:]
bairrosNovos = [:]
logradourosNovos = [:]
amostra = ''

percorrer (linhas) { c ->
  contagem.LINHAS_LIDAS = contagem.LINHAS_LIDAS + 1
  cpf = (c[0] ?: '').replaceAll('[^0-9]', '')
  while (cpf.length() < 11) { cpf = '0' + cpf }
  logradouroNome = (c.size() > 1 ? c[1] : '').trim()
  bairroNome = (c.size() > 5 ? c[5] : '').trim()
  cidadeNome = (c.size() > 6 ? c[6] : '').trim()

  pessoa = fontePessoaFisica.busca(criterio: "cpf = '${cpf}'", campos: "id, estadoCivil, sexo, raca, corOlhos, nacionalidade, grauEscolaridade, inicioVigencia", primeiro: true)
  se (!existe(pessoa)) {
    contagem.PESSOA_NAO_ENCONTRADA = contagem.PESSOA_NAO_ENCONTRADA + 1
  } senao {
    enderecosAtuais = fontePessoaFisica.buscaEndereco(campos: "id", parametros: ["pessoaFisicaId": pessoa.id])
    se (enderecosAtuais != null && enderecosAtuais.size() > 0) {
      contagem.JA_TEM_ENDERECO = contagem.JA_TEM_ENDERECO + 1
    } senao {
      cidades = fonteMunicipios.busca(criterio: "nome like '%${aspas(cidadeNome)}%'", campos: "id, nome, estado(sigla)")
      cidade = null
      exatas = 0
      percorrer (cidades) { cc ->
        se (norm(cc.nome) == norm(cidadeNome)) {
          exatas = exatas + 1
          se (cidade == null || cc.estado?.sigla == 'RJ') { cidade = cc }
        }
      }
      se (exatas > 1) { contagem.CIDADE_AMBIGUA = contagem.CIDADE_AMBIGUA + 1 }
      se (cidade == null) {
        contagem.CIDADE_NAO_ENCONTRADA = contagem.CIDADE_NAO_ENCONTRADA + 1
        cidadesUsadas[cidadeNome] = 'NAO ENCONTRADA'
      } senao {
        cidadesUsadas[cidadeNome] = "${cidade.nome}/${cidade.estado?.sigla} (exatas=${exatas})"
        idBairro = achar(indiceBairros(cidade.id), bairroNome)
        usados["B:${norm(bairroNome)}@${cidade.id}".toString()] = true
        se (idBairro == null) {
          contagem.CRIARIA_BAIRRO = contagem.CRIARIA_BAIRRO + 1
          bairrosNovos["${norm(bairroNome)}@${cidade.id}"] = bairroNome
        } senao {
          contagem.BAIRRO_EXISTENTE = contagem.BAIRRO_EXISTENTE + 1
        }
        idLogradouro = achar(indiceLogradouros(cidade.id), logradouroNome)
        usados["L:${norm(logradouroNome)}@${cidade.id}".toString()] = true
        se (idLogradouro == null) {
          contagem.CRIARIA_LOGRADOURO = contagem.CRIARIA_LOGRADOURO + 1
          logradourosNovos["${norm(logradouroNome)}@${cidade.id}"] = logradouroNome
        } senao {
          contagem.LOGRADOURO_EXISTENTE = contagem.LOGRADOURO_EXISTENTE + 1
        }
        contagem.ENVIARIA_ENDERECO = contagem.ENVIARIA_ENDERECO + 1
        se (amostra == '') {
          amostra = "estadoCivil=${pessoa.estadoCivil} sexo=${pessoa.sexo} raca=${pessoa.raca} nacionalidade=${pessoa.nacionalidade} inicioVigencia=${pessoa.inicioVigencia}"
        }
      }
    }
  }
}

nomesLog = []
percorrer (logradourosNovos.values()) { v -> se (nomesLog.size() < 10) { nomesLog << v } }
imprimir "RESUMO: ${contagem}"
dupCsv = []
percorrer (duplicados.keySet()) { k -> se (usados[k] != null) { dupCsv << k } }
suspender("duplicados no cadastro e usados no CSV: ${dupCsv.size()} ${dupCsv} | resumo: ${contagem} | cidades: ${cidadesUsadas} | bairros novos distintos: ${bairrosNovos.size()} ${bairrosNovos.values()} | logradouros novos distintos: ${logradourosNovos.size()} (ate 10: ${nomesLog}) | amostra: ${amostra}")
