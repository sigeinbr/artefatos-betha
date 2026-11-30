// Fontes de dados utilizadas
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula

camposHist = "origem(id), inicioVigencia, dataInicioContrato, codigoMatricula(numero, contrato), pessoa(id, nome, cpf, sexo, pis), tipo, rendimentoMensal, situacao, id, conselheiroTutelar(vinculoEmpregaticio(sefip), previdenciaEstadual, previdenciaFederal, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, previdenciaFundoAssistencia), funcionario(ocorrenciaSefip, optanteFgts, unidadePagamento, quantidadeHorasMes, previdenciaEstadual, previdenciaFederal, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, previdenciaFundoAssistencia, classeReferencia(classe, referencia), nivelSalarial(descricao), vinculoEmpregaticio(id, descricao, sefip), cargo(id, descricao), cargoComissionado(descricao)), estagiario(previdenciaFederal,cargo(descricao)), grupoFuncional(descricao, id), organograma(configuracao(id, descricao, emUso, niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador)), id, numero, nivel, descricao), contaBancariaPagamento(numero, digito, tipo, agencia(banco(nome), nome))" 

// Retorna os dados históricos definidos no camposHist
def getHistorico = { matriculaId, competenciaUltimoDia -> 
  def criterioHistorico = "(origem.id in ($matriculaId) or id in ($matriculaId))"
  def objeto = fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHist, criterio: criterioHistorico, ordenacao: "inicioVigencia desc" ,primeiro: true, parametros: [inicioVigencia: competenciaUltimoDia, limit: 1])
  
  if (objeto.size() > 0) {
    return objeto
  }else{
  	return ""
  }
}

def getMapHistoricos = { matriculaId, competenciaUltimoDia, campos=null -> 
  
  if (!campos) {
    campos = camposHist
  } else {
    campos += ", inicioVigencia"
  }
  
  mapHistorico = [:]
  
  matriculaId.collate(50).each{ it ->
  
    def criterioHistorico = "(origem.id in (${it.join(', ')}) or id in (${it.join(', ')}))"

    dadosHistoricoMatricula = fonteHistoricoMatricula.buscaHistoricoMatricula(criterio: criterioHistorico, campos: campos, parametros: [inicioVigencia: competenciaUltimoDia]).collect { it }
    dadosHistoricoMatricula = dadosHistoricoMatricula.sort { a, b -> b.inicioVigencia <=> a.inicioVigencia }
    
    dadosHistoricoMatricula.each{ itemHistoricos ->
      
      chave = itemHistoricos.origem.id ?: itemHistoricos.id
      
      if(!mapHistorico[chave]){
        mapHistorico[chave] = itemHistoricos
      }
    }
  }
    
  return mapHistorico  
}

// Exporta as funções para o script
exportar(getHistorico: getHistorico,
         getMapHistoricos: getMapHistoricos)




