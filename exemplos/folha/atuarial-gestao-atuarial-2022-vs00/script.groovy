estruturaAtuarial = importar("gestao_atuarial_2022_estrutura");
competencia = parametros.competencia.valor
arquivos = parametros.arquivos.selecionados.valor
tipoProcessamento = parametros.tipoProcessamento.selecionados.valor
subTipoProcessamento = parametros.subTipoProcessamento.selecionados.valor
selecaoAvancada = parametros.selecaoAvancada.selecionado?:""

dadosArquivos = [:]

listaArquivos = []
percorrer(arquivos){
  listaArquivos << item
}

se("ativos" in listaArquivos){
  estruturaAtuarial.gerarArquivoAtivos(competencia, tipoProcessamento,subTipoProcessamento, selecaoAvancada)
}

se("dep_ativos" in listaArquivos){
  estruturaAtuarial.gerarArquivoDependentesAtivos(competencia, tipoProcessamento,subTipoProcessamento, selecaoAvancada)
}
se("ativos_exonerados" in listaArquivos){
  estruturaAtuarial.gerarArquivoAtivosExonerados(competencia, tipoProcessamento, subTipoProcessamento, selecaoAvancada)
}

nomeResultado = 'GestaoAtuarial' + competencia + '.zip';
Resultado.nome(nomeResultado);