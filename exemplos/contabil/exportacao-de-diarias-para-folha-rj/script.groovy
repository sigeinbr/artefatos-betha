/**
* Gera o arquivo de importação de lançamento de evento (Folha) a partir das Diárias da Contabilidade.
* Os valores são AGRUPADOS E SOMADOS por matrícula: uma linha por matrícula.
*
* Layout gerado (delimitador ';', sem cabeçalho):
*   1 - codigoEvento
*   2 - codigoMatricula
*   3 - competenciaInicial (MM-AAAA)
*   4 - competenciaFinal   (MM-AAAA, igual à inicial)
*   5 - valor (soma x 100, sem separador decimal: 24,00 -> 2400)
*   6 - observacao ("numeroCadastro - finalidade" de cada diária, separadas por " / ")
*
* Parâmetros do importador: tipoPosicao=DELIMITADOR | delimitador=; | codigoEvento=1 | codigoMatricula=2 |
* competenciaInicial=3 | competenciaFinal=4 | valor=5 | observacao=6 | formatoCompetencia=MM-AAAA | pularPrimeiraLinha=não
*
* Gera 2 arquivos:
*   diarias_para_importacao<competencia>.csv - arquivo a ser usado no importador (ex.: diarias_para_importacao10-2026.csv)
*   diarias_resumo.csv          - totais (registros, matrículas, valor) + lista de diárias com erro
* Erros tratados: valor zerado/nulo, matrícula (campo adicional) não preenchida, competência do parâmetro inválida.
* A competência (MM-AAAA) vem do parâmetro "competencia"; dataInicial/dataFinal só filtram as diárias.
*/

CODIGO_EVENTO = '166'
DELIMITADOR = ';'

entidades = parametros.entidades.selecionados.valor
exercicio = parametros.exercicio.valor
competencia = parametros.competencia.valor
dataInicial = parametros.dataInicial.valor
dataFinal = parametros.dataFinal.valor

// Competência de pagamento vem do parâmetro (independe do mês da data da diária).
competenciaFormatada = competencia.toString()

imprimir "Competência (parâmetro): ${competenciaFormatada}"

dataInicialFormatada = dataInicial.formatar("yyyy-MM-dd")
dataFinalFormatada = dataFinal.formatar("yyyy-MM-dd")

fonteDiarias = Dados.contabilidade.v1.diarias

filtroDiarias = Criterio.onde("entidade.id").contidoEm(entidades, [delimitador: ""]).
  e("exercicio.ano").igual(exercicio).
  e("data").maiorOuIgualQue(dataInicialFormatada, [delimitador: ""]).
  e("data").menorOuIgualQue(dataFinalFormatada, [delimitador: ""])

imprimir filtroDiarias

dadosDiarias = fonteDiarias.busca(criterio: filtroDiarias, campos: "entidade(id, nome), exercicio(ano), numeroCadastro(numero), credor(id, nome, credorFisica(pessoaFisica(cpf))), organograma(numero, id), camposAdicionais(padrao(matricula)), id, data, finalidade, valor")

imprimir "Total de registros na busca: ${dadosDiarias.size()}"

// Filtro opcional por matrículas (o campo é adicional, então filtra em memória e não no Criterio).
// Se nenhuma matrícula for selecionada, não filtra. Compara como String para evitar Long x Integer.
matriculasFiltro = parametros.matriculas.selecionados.valor
filtrarMatriculas = matriculasFiltro != null && matriculasFiltro.size() > 0
if (filtrarMatriculas) {
  matriculasFiltroTexto = matriculasFiltro.collect { it.toString().trim() }
  dadosDiarias = dadosDiarias.findAll { diaria ->
    def matriculaDiaria = diaria.camposAdicionais?.padrao?.matricula
    return matriculaDiaria != null && matriculasFiltroTexto.contains(matriculaDiaria.toString().trim())
  }
  imprimir "Filtro de matrículas: ${matriculasFiltroTexto.size()} selecionada(s) | Registros após o filtro: ${dadosDiarias.size()}"
}

totalLidos = dadosDiarias.size()
imprimir "Total de registros a processar: ${totalLidos}"

// Remove o delimitador e quebras de linha de textos livres, para não quebrar as colunas do arquivo
limpar = { texto ->
  if (texto == null) {
    return ''
  }
  return texto.toString().replace(DELIMITADOR, ',').replace('\r', ' ').replace('\n', ' ').trim()
}

// Valor com vírgula decimal para exibição no resumo (Excel)
formatarValor = { numero ->
  return numero.toString().replace('.', ',')
}

// ---------------------------------------------------------------------------
// 1) Valida cada diária e agrupa/soma por matrícula
// ---------------------------------------------------------------------------
grupos = [:]
linhasErro = []
registrosValidos = 0

percorrer (dadosDiarias) { diaria ->
  def numero = diaria.numeroCadastro?.numero
  def valor = diaria.valor
  def dataTexto = diaria.data != null ? diaria.data.toString() : ''
  def matriculaBruta = diaria.camposAdicionais?.padrao?.matricula
  def matricula = matriculaBruta != null ? matriculaBruta.toString().trim() : ''

  def motivos = []

  if (valor == null || valor.toString().trim() == '' || valor.toString().toBigDecimal() == 0) {
    motivos << 'Valor zerado'
  }
  if (matricula == '') {
    motivos << 'Matrícula (campo adicional) não preenchida'
  }
  if (competenciaFormatada == '') {
    motivos << 'Competência do parâmetro inválida'
  }

  if (motivos.size() > 0) {
    def linhaErro = [
      limpar(diaria.entidade?.nome),
      limpar(diaria.exercicio?.ano),
      limpar(numero),
      limpar(dataTexto),
      limpar(diaria.credor?.nome),
      limpar(matricula),
      limpar(valor),
      motivos.join(' | ')
    ]
    linhasErro << linhaErro.join(DELIMITADOR)
    imprimir "Diária ${numero} com erro: ${motivos.join(' | ')}"
    return
  }

  def valorNumero = valor.toString().toBigDecimal()
  def observacao = limpar("${numero} - ${diaria.finalidade ?: ''}")

  if (grupos[matricula] == null) {
    grupos[matricula] = [valor: 0.0, quantidade: 0, observacoes: []]
  }
  def grupo = grupos[matricula]
  grupo.valor = grupo.valor + valorNumero
  grupo.quantidade = grupo.quantidade + 1
  grupo.observacoes << observacao

  registrosValidos = registrosValidos + 1
}

// ---------------------------------------------------------------------------
// 2) Arquivo de importação: uma linha por matrícula
// ---------------------------------------------------------------------------
// Nome do arquivo inclui a competência (troca '/' por '-' para não gerar nome inválido)
competenciaNomeArquivo = competenciaFormatada.replace('/', '-')
arquivoImportacao = Arquivo.novo("diarias_para_importacao${competenciaNomeArquivo}.csv".toString(), 'csv')
linhasGeradas = 0
valorTotal = 0.0

grupos.each { matricula, grupo ->
  // valor x 100, sem separador decimal (24,00 -> 2400)
  def valorTexto = (grupo.valor * 100).toBigInteger().toString()
  def observacao = grupo.observacoes.join(' / ')

  def linha = [
    CODIGO_EVENTO,
    matricula,
    competenciaFormatada,
    competenciaFormatada,
    valorTexto,
    observacao
  ]

  if (linhasGeradas > 0) {
    arquivoImportacao.novaLinha()
  }
  arquivoImportacao.escrever(linha.join(DELIMITADOR))
  linhasGeradas = linhasGeradas + 1
  valorTotal = valorTotal + grupo.valor
}

// ---------------------------------------------------------------------------
// 3) Arquivo de resumo: totais + erros
// ---------------------------------------------------------------------------
arquivoResumo = Arquivo.novo('diarias_resumo.csv', 'csv')
arquivoResumo.escrever('RESUMO')

escreverResumo = { texto ->
  arquivoResumo.novaLinha()
  arquivoResumo.escrever(texto)
}

escreverResumo(['Competência', competenciaFormatada].join(DELIMITADOR))
filtroDescricao = filtrarMatriculas ? "${matriculasFiltroTexto.size()} matrícula(s) selecionada(s)" : 'Sem filtro (todas)'
escreverResumo(['Filtro de matrículas', filtroDescricao].join(DELIMITADOR))
escreverResumo(['Registros (diárias) lidos', totalLidos].join(DELIMITADOR))
escreverResumo(['Registros (diárias) válidos', registrosValidos].join(DELIMITADOR))
escreverResumo(['Registros (diárias) com erro', linhasErro.size()].join(DELIMITADOR))
escreverResumo(['Matrículas no arquivo de importação', linhasGeradas].join(DELIMITADOR))
escreverResumo(['Valor total importado', formatarValor(valorTotal)].join(DELIMITADOR))
escreverResumo('')
escreverResumo('ERROS')
escreverResumo(['Entidade', 'Exercício', 'Nº Cadastro', 'Data', 'Credor', 'Matrícula', 'Valor', 'Motivo'].join(DELIMITADOR))

linhasErro.each { linhaErro ->
  escreverResumo(linhaErro)
}

imprimir "Registros válidos: ${registrosValidos} | Com erro: ${linhasErro.size()}"
imprimir "Matrículas no arquivo de importação: ${linhasGeradas} | Valor total: ${formatarValor(valorTotal)}"

Resultado.arquivo(arquivoImportacao)
Resultado.arquivo(arquivoResumo)
