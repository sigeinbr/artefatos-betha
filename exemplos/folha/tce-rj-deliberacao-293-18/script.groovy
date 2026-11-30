/*
Clientes que não usam padrão: 
PREFEITURA DE RESENDE - tem unidade auditada pra cada cnpj.
PREVIDENCIA DE RESENDE
PREFEITURA DE PINHEIRAL

*/

estruturaTCE = importar("tcerj_folhapagamento_estrutura");
dadosFolha = importar("tcerj_folhapagamento_dados");
competencia = parametros.competencia.valor
arquivos = parametros.arquivos.selecionados.valor
tipoProcessamento = parametros.tipoProcessamento.selecionados.valor
subTipoProcessamento = parametros.subTipoProcessamento.selecionados.valor

selecaoAvancada = ''
if (parametros.selecaoAvancada.selecionados.size() > 0) {
  selecaoId = ("" + parametros.selecaoAvancada.selecionados).substituir("[", "").substituir("]", "");
  selecaoAvancada = "id in ($selecaoId)"
}

dataPagamentoAnterior = parametros.dataPagamento?.valor?:""
sequencialPagamentoAnterior = parametros.sequencial?.valor?:1
pagamentoAnterior = false

//SOMENTE SE FOR PARA RETIFICACAO.
se(tipoProcessamento.size() == 1 && subTipoProcessamento.size() == 1){
  imprimir "Pagamento anterior>> ${subTipoProcessamento.find{it.minusculo.expressao(~/complementar/).encontrouPadrao()}}"
  se(subTipoProcessamento.find{it.minusculo.expressao(~/complementar/).encontrouPadrao()} && tipoProcessamento.find{it.minusculo.expressao(~/mensal/).encontrouPadrao()}){
    se(dataPagamentoAnterior == ""){
      suspender "Quando for pagamento anterior, deve ser informado uma data de pagamento"
    }
    se(sequencialPagamentoAnterior <= 1){
      suspender "Quando for pagamento anterior, deve ser informado uma sequencial maior que 1 para informar ao tribunal"
    }
    pagamentoAnterior = true
  }
}

dadosArquivos = [:]

percorrer(arquivos){
  dadosArquivos[[id: item]] = [nome: item]
}

nomeArquivo = dadosFolha.getNomeArquivo(competencia, 1);
se(nomeArquivo == ""){
  suspender "Informe o codigo do orgão no cadastro da entidade nos campos adicionais."
}

imprimir "Arquivos -> " + dadosArquivos

paramScript = [
  competencia: competencia,
  tipoProcessamento: tipoProcessamento,
  subTipoProcessamento: subTipoProcessamento, 
  pagamentoAnterior: pagamentoAnterior,
  dataPagamentoAnterior: dataPagamentoAnterior != "" ? dataPagamentoAnterior.formatar("yyyy-MM-dd") : "",
  sequencialPagamentoAnterior: sequencialPagamentoAnterior,
  selecaoAvancada: selecaoAvancada,
  replicado: parametros.replicado.selecionado.valor
]
imprimir "Parametros: $paramScript"

se(dadosArquivos[[id:"SERVIDOR"]]){
  imprimir "teste 1"
  estruturaTCE.gerarArquivoServidor(paramScript);
} senao{
  imprimir "teste 2"
}

se(dadosArquivos[[id:'FOLHA']]){
  estruturaTCE.gerarArquivoFolha(paramScript);
}

se(dadosArquivos[[id:'LANCAMENTO']]){
  estruturaTCE.gerarArquivoLancamento(paramScript);
}
nomeResultado = 'TCE_RJ' + competencia + '.zip';
Resultado.nome(nomeResultado);