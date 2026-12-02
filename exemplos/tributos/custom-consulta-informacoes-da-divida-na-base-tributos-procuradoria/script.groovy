fonteDividasTrib = Dados.tributos.v2.dividas;
filtroDividasTrib = "codigoLong = ${parametros.cod_divida.valor} "


fonteDividasProc = Dados.procuradoria.v1.dividas;
filtroDividasProc = "idUnico = ${parametros.cod_divida.valor}"

 dadosDividasTrib = fonteDividasTrib.busca(criterio: filtroDividasTrib)

percorrer (dadosDividasTrib) { dadosDividas ->
  imprimir "Informação da base Tributos Dados.tributos.v2.dividas"
  imprimir "Codigo da Dívida: " + dadosDividas.codigo
  imprimir "Id da dívida: " + dadosDividas.id 
  imprimir "Id da dívida receita: " + (Dados.tributos.v2.dividas.receitas.busca(criterio: "divida.codigoLong = " + dadosDividas.codigo, primeiro: true)?.id)
  imprimir "Parcela: " + dadosDividas.parcela + " Situação: " + dadosDividas.situacaoDivida.valor
  imprimir "Crédito: " + dadosDividas.creditoTributario.abreviatura + " - " + dadosDividas.ano
  imprimir "Contribuinte: " + dadosDividas.contribuinte.codigo +" - "+ dadosDividas.contribuinte.nome
  imprimir "Id Contribuinte: " + dadosDividas.contribuinte.id   
  imprimir "Referente: " + dadosDividas.referente.codigo + " Tipo Refer: " + dadosDividas.referente.tipo.descricao
  imprimir "Valor Inscrito: " + dadosDividas.valorTributoInscrito + " Indexador: " + dadosDividas.siglaIndexador 
  imprimir "Valor Atual: " + dadosDividas.valorTributoAtual
  imprimir '------------------------------------------------------------------------------------------------------'
}

dividaidP = 0 

dadosDividasProc = fonteDividasProc.buscar(criterio: filtroDividasProc)

percorrer (dadosDividasProc) { dadosDividas ->
  imprimir "Informação da base Procuradoria Dados.procuradoria.v2.dividas"
  imprimir "Codigo da Dívida: " + dadosDividas.idUnico
  imprimir "Id da dívida: " + dadosDividas.id 
  imprimir "Id da dívida receita: " + (Dados.procuradoria.v2.dividasReceitas.buscar(criterio: "idDivida = " + dadosDividas.id, primeiro: true)?.id)
  imprimir "Parcela: " + dadosDividas.numeroParcela + " Situação: " + dadosDividas.situacaoDivida
  imprimir "Crédito: " + dadosDividas.nomeCredito + " - " + dadosDividas.ano
  imprimir "Contribuinte: " + dadosDividas.nomePessoa +" - CPF/CNPJ: "+ dadosDividas.cpfCnpj
  imprimir "Id Contribuinte: " + dadosDividas.idPessoa
  imprimir "Referente: " +  (Dados.procuradoria.v1.referentes.buscar(criterio: "id = " + dadosDividas.idReferente, primeiro: true)?.codigoReferente) + " Tipo Refer: " + (Dados.procuradoria.v1.referentes.buscar(criterio: "id = " + dadosDividas.idReferente, primeiro: true)?.tipoReferente)
  imprimir "Valor Inscrito: " + dadosDividas.valorInscritoCredito 
  imprimir "Valor Atual: " + dadosDividas.valorSaldoAtual
  dividaidP = dadosDividas.id
  imprimir '------------------------------------------------------------------------------------------------------'
}

fonteDocumentosDividaScript = Dados.procuradoria.v2.documentosDividaScript;

descricaodoc = ''; 

filtroDocumentosDividaScript = "idDivida = ${dividaidP} and dtCanc is null" /*tipoDocumento = 'P' and*/ 

dadosDocumentosDividaScript = fonteDocumentosDividaScript.buscar(criterio: filtroDocumentosDividaScript)

percorrer (dadosDocumentosDividaScript) { dadosDocumentosDividaScript ->
  
  se (dadosDocumentosDividaScript.tipoDocumento == 'P'){
      descricaodoc = "Petição Inicial"
    }senao{
      se (dadosDocumentosDividaScript.tipoDocumento == 'I'){
        descricaodoc = "Petição Intermediária"
      }senao{
        se(dadosDocumentosDividaScript.tipoDocumento == 'C'){
          descricaodoc = "Certidão Divida Ativa"
        }senao{
          descricaodoc = dadosDocumentosDividaScript.tipoDocumento
        }
       }
      }
      
  imprimir "Informação da base Procuradoria Dados.documentosDividaScript"
  imprimir " id do documento: " + dadosDocumentosDividaScript.id
  imprimir " Tipo do documento: " + descricaodoc 
  imprimir " Data Emissão: " + dadosDocumentosDividaScript.dtEmissao.formatar('dd/MM/yyyy');
  imprimir " Código / ano Documento: " + dadosDocumentosDividaScript.idDocumento +"/"+dadosDocumentosDividaScript.anoDocumento
  imprimir " Contribuinte: " + dadosDocumentosDividaScript.pessoaNome
  imprimir '------------------------------------------------------------------------------------------------------'
} 






