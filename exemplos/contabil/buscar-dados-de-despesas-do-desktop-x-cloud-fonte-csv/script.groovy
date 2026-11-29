entidade = parametros.entidade;
exercicio = parametros.exercicio;

dados = Dados.contabilidade.v1.fonteDadosDespesasRestosDesktopCSV;

fields = "anoExercicioDespesa,idEntidadeDesktop,idDespesaDesktop,idEntidadeCloud,"+
  "idDespesaOrcamentariaCloud,idRecursoDespesaCloud"; 
param = [exercicio:exercicio,entidadeId:entidade];

filtro = "";
mapaDeXPara = [:];
cont = 0;
percorrer(dados.busca(campos:fields,criterio:filtro,parametros:param)){item ->     
        cont++;
        //imprimir(item);
        mapaDeXPara[cont] = [
          exercicio: item.anoExercicioDespesa,
          entidadeDesktop: item.idEntidadeDesktop,
          despesaDesktop: item.idDespesaDesktop,
          entidadeCloud: item.idEntidadeCloud,
          despesaOrcamentariaCloud: item.idDespesaOrcamentariaCloud,
          recursoDespesaCloud: item.idRecursoDespesaCloud
        ];      
}
retornar mapaDeXPara;
