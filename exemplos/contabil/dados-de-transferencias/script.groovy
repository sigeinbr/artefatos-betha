dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade
registrosContabeis = Dados.contabilidade.v1.registroContabil
dadosTransparencia = Dados.contabilidade.v1.dadoTransparencia
anoInicial = Caracteres.esquerda(dataPrimeiroEnvio,4)
anoFinal = Caracteres.esquerda(dhUltimoEnvio?:dataPrimeiroEnvio,4)

//H-Despexs, K-AnlDpxs, T-Transf

limpaTexto = { texto,tamanho ->
  texto = texto.substituir("|"," ")
  .substituir("´´","")
  .substituir("º","")
  .substituir(";",",")
  .substituir("\n","")
  .substituir("\r","")
  .substituir("–","-");
  texto = texto.esquerda(tamanho);
  retornar texto;
}

//'C_TRANSF_FINANC_CONCEDIDA','3511'
//'C_TRANSF_FINANC_CONCEDIDA','3512201'
//'C_TRANSF_FINANC_CONCEDIDA','3513'
//'C_TRANSF_FINANC_RECEBIDA','4511'
//'C_TRANSF_FINANC_RECEBIDA','4512201'
//'C_TRANSF_FINANC_RECEBIDA','4513'
ehMascaraTransferencia = { mascara ->
  ret = false;
  se(Caracteres.esquerda(mascara,4) == "3511" || 
     Caracteres.esquerda(mascara,7) == "3512201" || 
     Caracteres.esquerda(mascara,4) == "3513" || 
     Caracteres.esquerda(mascara,4) == "4511" || 
     Caracteres.esquerda(mascara,7) == "4512201" || 
     Caracteres.esquerda(mascara,4) == "4513") {
    ret = true;
  }
  retornar ret;
}

dadosInserir = ""
contador = 0
repetirFiltro = []

arquivoTransf = Arquivo.novo('transferencia.txt', 'txt', [encoding: 'iso-8859-1' ])
//se (dadosInserir.tamanho > 0 || dadosExcluir.tamanho > 0) {
arquivoTransf.escrever("/");
arquivoTransf.novaLinha();
arquivoTransf.escrever('Dados_Transf');
arquivoTransf.novaLinha();
arquivoTransf.escrever('Ano;Conta;Mascara;Descricao;TipoDoc;NumDoc;Data;TipoLanc;Valor;Historico;Operacao');
arquivoTransf.novaLinha()

se(dhUltimoEnvio.tamanho > 0) {
  fields = "tipoDocumento, entidade.id, operacao, idDocumento, mapChaveExclusao, dataHoraAlteracao"
  filtro = "entidade.id = $entidade and tipoDocumento in ('REGISTRO_CONTABIL')"
  filtro = filtro + " and dataHoraAlteracao <= '$dhUltimoEnvio'"
  dados = dadosTransparencia.busca(criterio: filtro, campos: fields)

  itensInserir = ""
  percorrer(dados){item ->
    se(item.mapChaveExclusao.data >= dataPrimeiroEnvio) {
      se(ehMascaraTransferencia(""+item.mapChaveExclusao.mascaraContaContabil) == true) {
        se (item.operacao == 'INCLUSAO'){
          contador += 1
          se (itensInserir.tamanho > 0){
            itensInserir += ','
          }
          itensInserir += item.idDocumento
          se (contador > 250){
            repetirFiltro << "registroContabilId in (" + itensInserir + ")"
            itensInserir = ""
            contador = 0
          }
        } senao {
          dadosExcluir = item.mapChaveExclusao.exercicio + ";;;;"
          
          se(item.mapChaveExclusao.tipoDocumentoContabil == "DESPESA_EXTRA") {		//# TipoDoc
            dadosExcluir += "D;"
          } senao {
            se(item.mapChaveExclusao.tipoDocumentoContabil == "ANULACAO_DESPESA_EXTRA") {
              dadosExcluir += "A;"
            } senao {
              dadosExcluir += "T;"
            }
          }
          dadosExcluir += item.mapChaveExclusao.codigo + ";;"   //# NumDoc
          dadosExcluir += item.mapChaveExclusao.tipoRegistroContabil + ";"   // # TipoLanc
          dadosExcluir += ";;D"
          arquivoTransf.escrever(dadosExcluir);
          arquivoTransf.novaLinha();
        }
      }
    }
  }
  se (itensInserir.tamanho > 0){
  	repetirFiltro << "registroContabilId in (" + itensInserir + ")"
  }  
} senao {
  repetirFiltro << "data >= $dataPrimeiroEnvio and documento.tipo in ('DESPESA_EXTRA','ANULACAO_DESPESA_EXTRA','ALTERACAO_ORCAMENTARIA_RECEITA',"+
    "'LANCAMENTO_CONTABIL','ESTORNO_LANCAMENTO_CONTABIL','ARRECADACAO_EXTRA_ORCAMENTARIA','ANULACAO_ARRECADACAO_EXTRA_ORCAMENTARIA')"
}  


for(newAno in Integer.valueOf(String.valueOf(anoInicial))..Integer.valueOf(String.valueOf(anoFinal))){

  percorrer(repetirFiltro) {itemFiltro ->
  dadosInserir = itemFiltro
  se (dadosInserir.size() > 0) {
      filtro = dadosInserir
    
    consultaParametros = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ entidade + " and exercicio.ano = " + newAno, campos: "configuracao.id");
    configPlanoConta = ""
    percorrer(consultaParametros) { item -> 
      configPlanoConta = item.configuracao.id
    }         
    if (configPlanoConta != "") {
      fields = "registroContabilId, data, valor, tipo, historico, conta.id, conta.mascara, conta.descricao, documento.id, documento.tipo"
      registros = registrosContabeis.busca(parametros: [exercicio: newAno, entidadeId: entidade, configuracaoPlanoContasId: configPlanoConta], criterio: filtro, campos: fields)
      percorrer(registros){item ->
        imprimir item.conta.mascara + '-'+ehMascaraTransferencia(""+item.conta.mascara);
        
        se(ehMascaraTransferencia(""+item.conta.mascara) == true) {
          arquivoTransf.escrever(newAno + ";")  //Ano
          arquivoTransf.escrever((item.conta.id+1000000) + ";")  //Conta
          arquivoTransf.escrever(item.conta.mascara + ";")  //Mascara
        
          descricao = ""+item.conta.descricao;
          arquivoTransf.escrever(limpaTexto(descricao,255) + ";")  //Descricao
          tipoDoc = "";
          se(item.documento.tipo == "DESPESA_EXTRA") {		//# TipoDoc
            tipoDoc += "D"
          } senao {
            se (item.documento.tipo == "ANULACAO_DESPESA_EXTRA") {
              tipoDoc += "A"
            } senao {
              tipoDoc += "T"
            }
          }
          arquivoTransf.escrever(tipoDoc + ";")  // TipoDoc
          arquivoTransf.escrever(item.registroContabilId + ";")  // NumDoc
          arquivoTransf.escrever(item.data.formatar('yyyy-MM-dd') + ";") //Data
          arquivoTransf.escrever(item.tipo + ";") //TipoLanc
          arquivoTransf.escrever(item.valor + ";")  //Valor
          historico = ""+item?.historico?:'Lancamento não possui histórico';
          arquivoTransf.escrever(limpaTexto(historico,500) + ";")  //Historico -- limitado em 500 pelo tamanho do banco do contábil, não do transparencia.
          arquivoTransf.escrever('I');  //Operacao
          arquivoTransf.novaLinha();
        }
      }
    }
  }
  }

  consultaParametros = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ entidade + " and exercicio.ano = " + newAno, campos: "configuracao.id");
  configPlanoConta = ""
  
  percorrer(consultaParametros) { item -> 
    configPlanoConta = item.configuracao.id
  }         
  if (configPlanoConta != "") {  
    filtro = "data >= $dataPrimeiroEnvio and documento.tipo in ('ARRECADACAO_EXTRA_ORCAMENTARIA','ANULACAO_ARRECADACAO_EXTRA_ORCAMENTARIA')"
      
    fields = "registroContabilId, data, valor, tipo, historico, conta.id, conta.mascara, conta.descricao, documento.id, documento.tipo"
    registros = Dados.contabilidade.v1.registroContabil.busca(parametros: [exercicio: newAno, entidadeId: entidade, configuracaoPlanoContasId: configPlanoConta], criterio: filtro, campos: fields)
    
    percorrer(registros) {item ->
      imprimir item.conta.mascara + '-'+ehMascaraTransferencia(""+item.conta.mascara);
        
      se(ehMascaraTransferencia(""+item.conta.mascara) == true) {
        arquivoTransf.escrever(newAno + ";")  //Ano
        arquivoTransf.escrever((item.conta.id+1000000) + ";")  //Conta
        arquivoTransf.escrever(item.conta.mascara + ";")  //Mascara
        
        descricao = ""+item.conta.descricao;
        arquivoTransf.escrever(limpaTexto(descricao,255) + ";")  //Descricao
        tipoDoc = "";
        se(item.documento.tipo == "DESPESA_EXTRA") {		//# TipoDoc
          tipoDoc += "D"
        } senao {
          se (item.documento.tipo == "ANULACAO_DESPESA_EXTRA") {
            tipoDoc += "A"
          } senao {
            tipoDoc += "T"
          }
        }
        arquivoTransf.escrever(tipoDoc + ";")  // TipoDoc
        arquivoTransf.escrever(item.registroContabilId + ";")  // NumDoc
        arquivoTransf.escrever(item.data.formatar('yyyy-MM-dd') + ";") //Data
        arquivoTransf.escrever(item.tipo + ";") //TipoLanc
        arquivoTransf.escrever(item.valor + ";")  //Valor
        historico = ""+item?.historico?:"Lançamento não possui histórico";
        historico = limpaTexto(historico,500)
        arquivoTransf.escrever( historico + ";")  //Historico -- limitado em 500 pelo tamanho do banco do contábil, não do transparencia.
        arquivoTransf.escrever('I');  //Operacao
        arquivoTransf.novaLinha();
      }
    }
  }
}

Resultado.arquivo(arquivoTransf);
retornar arquivoTransf