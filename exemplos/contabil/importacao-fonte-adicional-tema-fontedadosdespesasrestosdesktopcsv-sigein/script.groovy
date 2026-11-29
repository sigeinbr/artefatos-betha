/*
API - Carga de dados em fontes adicionais
https://centraldeajuda.betha.com.br/camada-de-servicos-service-layer/servico-migracao/servicos-contabilidade-cloud
Buscar as depesas do cloud e o numero da despesa é o id do desktop.
*/

auth = parametros.authorization.valor
exercicio = parametros.exercicio.valor
entidade = parametros.entidadeCloud.selecionado.valor
method = parametros.method.selecionado.valor
url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api"
se(method == "POST"){
  url += "/fontes-adicionais"
  dados = "anoExercicioDespesa,idEntidadeDesktop,idDespesaDesktop,idEntidadeCloud,idDespesaOrcamentariaCloud,idRecursoDespesaCloud"
  
  fonteRecursosDespesas = Dados.contabilidade.v1.loa.recursosDespesas;
  filtroRecursosDespesas = "despesa.entidade.id = $entidade and exercicio.ano = $exercicio"
  dadosRecursosDespesas = fonteRecursosDespesas.busca(criterio: filtroRecursosDespesas,campos: "despesa(entidade(id),id, numero), exercicio(ano), detalhe(recurso(id, numero))")
  percorrer (dadosRecursosDespesas) { d ->
    imprimir d
    dados += "\n$d.exercicio.ano,1,$d.despesa.numero,$d.despesa.entidade.id,$d.despesa.id,$d.detalhe.recurso.id"
  }
  imprimir "Dados: $dados"
  conteudo = [idIntegracao: "1", 
              content: [
                tema: "fonteDadosDespesasRestosDesktopCSV", 
                dados: dados, 
                parametros: [
                  exercicio: exercicio
                ]
              ]
             ]
  imprimir "conteudo: $conteudo"
  
  resposta = Http.servico(url).
    cabecalho("Authorization", auth).
    POST(conteudo, Http.JSON);
  
  imprimir "Resposta: " + resposta.json();
}
se(method == "GET"){
  arquivo = Arquivo.novo("fonteDadosDespesasRestosDesktopCSV.csv")
  fonteFonteDadosDespesasRestosDesktopCSV = Dados.contabilidade.v1.fonteDadosDespesasRestosDesktopCSV;
  dadosFonteDadosDespesasRestosDesktopCSV = fonteFonteDadosDespesasRestosDesktopCSV.busca(campos: "idEntidadeDesktop, idDespesaDesktop, idDespesaOrcamentariaCloud, idRecursoDespesaCloud, anoExercicioDespesa, idEntidadeCloud",parametros:["entidadeId":entidade,"exercicio":exercicio])
  arquivo.escrever("anoExercicioDespesa,idEntidadeDesktop,idDespesaDesktop,idEntidadeCloud,idDespesaOrcamentariaCloud,idRecursoDespesaCloud")
  percorrer (dadosFonteDadosDespesasRestosDesktopCSV) { d ->
    arquivo.escrever("\n$d.anoExercicioDespesa,$d.idEntidadeDesktop,$d.idDespesaDesktop,$d.idEntidadeCloud,$d.idDespesaOrcamentariaCloud,$d.idRecursoDespesaCloud")    
  }
  Resultado.arquivo(arquivo)
}