dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
dhUltimoEnvio = "" + parametros.dhUltimoEnvio;
entidade = "" + parametros.idEntidade;
campoId = "" + parametros.campoId;
campoEntidade = "" + parametros.campoEntidade;
campoData = "" + parametros.campoData;
tipoDocumento = ""+parametros.tipoDocumento;
dadosTransparencia = Dados.contabilidade.v1.dadoTransparencia;

dadosTranspInserir = [:];
mapaIdsExcluir = [:];
quantidadePorLote = 100;
dadosInserir = ""
dadosExcluir = ""
existeDados = false;

checagemPadrao = "";
se (campoData.tamanho > 0) {
  checagemPadrao += "$campoData >= $dataPrimeiroEnvio";
}

se (campoEntidade.tamanho > 0) {
  se (checagemPadrao.tamanho > 0){
    checagemPadrao += " and ";
  }
  checagemPadrao += "$campoEntidade = $entidade";
}

se(dhUltimoEnvio.tamanho > 0) {
  
  def ano = dhUltimoEnvio.take(4).toInteger()
  contadorIncluir = 0;
  contadorExcluir = 0;
  totalLotes = 0;
  itensInserir = "";
  
  
  for(exerc in (ano-5)..ano){
    def filtro = "entidade.id = $entidade and tipoDocumento in ($tipoDocumento)"
    if(exerc == ano-5){
        filtro = filtro + " and dataHoraAlteracao <= '${exerc}-12-31T23:59:59'"
    }else if(exerc == ano){
        filtro = filtro + " and dataHoraAlteracao <= '${dhUltimoEnvio}'"
        filtro = filtro + " and dataHoraAlteracao >= '${exerc}-01-01T00:00:00'"
    }else{
        filtro = filtro + " and dataHoraAlteracao <= '${exerc}-12-31T23:59:59'"
        filtro = filtro + " and dataHoraAlteracao >= '${exerc}-01-01T00:00:00'"
    }

    
    fields = "entidade.id, operacao, idDocumento, mapChaveExclusao, dataHoraAlteracao"
    //filtro = "entidade.id = $entidade and tipoDocumento in ($tipoDocumento)"
    //filtro = filtro + " and dataHoraAlteracao <= '$dhUltimoEnvio'"
    dados = dadosTransparencia.busca(criterio: filtro, campos: fields)
    
    percorrer(dados) {item ->
      se(item.mapChaveExclusao.data >= dataPrimeiroEnvio || campoData.tamanho == 0) {
        se (item.operacao == 'INCLUSAO') {
          contadorIncluir++;
          se (itensInserir.tamanho > 0) {
            itensInserir = itensInserir + ','
          }
          itensInserir = itensInserir + "" + item.idDocumento;
          se (contadorIncluir == quantidadePorLote) {
            contadorIncluir = 0;
            totalLotes++;
            filtro = campoId + " in ($itensInserir)";
            se (checagemPadrao.tamanho > 0){
              filtro += " and "+checagemPadrao;
            }
            dadosTranspInserir[totalLotes] = filtro;
            itensInserir = "";
          }
        } senao {
          contadorExcluir++;
          //imprimir "itemExclusao: "+item;
          mapaIdsExcluir[contadorExcluir] = [
            exercicio: item.mapChaveExclusao.exercicio,
            exercicioEmpenho: item.mapChaveExclusao.exercicioEmpenho,
            resto: item.mapChaveExclusao.resto,
            codigo: item.mapChaveExclusao.codigo,
            liquidacao: item.mapChaveExclusao.liquidacao,
            idLiquidacao: item.mapChaveExclusao.idLiquidacao,
            numero: item.mapChaveExclusao.numero,
            data: item.mapChaveExclusao.data,
            natureza: item.mapChaveExclusao.natureza,
            tipoComprovante: item.mapChaveExclusao.tipoComprovante,
            numeroComprovante: item.mapChaveExclusao.numeroComprovante,
            pagamento: item.mapChaveExclusao.pagamento,
            idPagamento: item.mapChaveExclusao.idPagamento,
            numeroEmpenho: item.mapChaveExclusao.numeroEmpenho,
            idEmpenho: item.mapChaveExclusao.idEmpenho,
            numeroDiaria: item.mapChaveExclusao.numeroDiaria,
            idDiaria: item.mapChaveExclusao.idDiaria
          ]
        }
      }
    }
    se (itensInserir.tamanho > 0) {
      totalLotes++;
      filtro = campoId + " in ($itensInserir)";
      se (checagemPadrao.tamanho > 0){
        filtro += " and "+checagemPadrao;
      }
      dadosTranspInserir[totalLotes] = filtro;
    }
    se (totalLotes > 0 || contadorExcluir > 0){
      existeDados = true;
    }
  }
} senao {
  existeDados = true;
  dadosTranspInserir[1] = checagemPadrao;
}
//imprimir "$campoEntidade = $entidade and $campoData >= $dataPrimeiroEnvio";
//imprimir "mapaIdsExcluir:" + mapaIdsExcluir;
//imprimir "dadosTranspInserir:" + dadosTranspInserir;

retorno = [excluir: mapaIdsExcluir, inserir: dadosTranspInserir, existeDados: existeDados];

retornar retorno;