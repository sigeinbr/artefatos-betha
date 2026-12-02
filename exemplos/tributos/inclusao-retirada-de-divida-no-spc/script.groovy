// ====================================================================
// SCRIPT DE MANUTENÇÃO: INCLUSÃO / RETIRADA DE DÍVIDA NO SPC
// Baseado nas melhorias entregues em 07/08/2026:
// https://arrecadacao.ajuda.betha.cloud/tributos/conteudostecnicos/novidades/2026/agosto#melhorias-entregues-em-07082026
// ====================================================================


// Parâmetros de entrada da tela
paramCodDivida = parametros.CodDivida
paramAcao = parametros.acaoSpc
paramProcesso = parametros.processo?.toString() ?: ""

// Busca idDivida individualmente
fonteDividas = Dados.tributos.v2.dividas;
filtroDividas = "codigo = '${paramCodDivida}'"
dadosDividas = fonteDividas.busca(criterio: filtroDividas, primeiro: true)

if (!dadosDividas) {
    suspender "Operação abortada: Dívida com o código visual '${paramCodDivida}' não encontrada."
}

idDividaFonte = dadosDividas.id

imprimir "Dívida localizada com sucesso: Código (Tributos Cloud): ${paramCodDivida} -> ID Interno: ${idDividaFonte}"



// MOVIMENTAÇÃO DA DÍVIDA
MovDivida = paramAcao

// O contrato da API (imagem) exige string literal "SIM" ou "NAO"
flagSpc = MovDivida.selecionado.toString()

imprimir "FLAG: ${flagSpc}"

if ( flagSpc == 'SIM') {
  textoComentario = "Divida registrada junto ao SPC. INCLUSÃO SPC. Processo Administrativo: ${paramProcesso}.".toString()
}
else { 
  textoComentario = "Divida retirada do SPC. EXCLUSÃO SPC. Processo Administrativo: ${paramProcesso}.".toString()
}

imprimir "Comentario da Movimentação da Dívida: ${textoComentario}"
imprimir "Processo Administrativo: ${paramProcesso}"


//CONEXÃO COM A FONTE DE DADOS
fonteDivida = Dados.tributosServices.v1.divida

dadosSpc = []
dadosSpc << [
    "idDivida"  : idDividaFonte, 
    "spc"       : flagSpc,
    "comentario": textoComentario,
    "nroProcesso"  : paramProcesso
]


// EXECUÇÃO DO MÉTODO CUSTOMIZADO DA NUVEM
try {
    // Chamada RPC direta utilizando a estrutura exata do manual interno
    resultadoSPC = fonteDivida.movtoSpc(conteudo: dadosSpc)
    imprimir "Dívida ${paramCodDivida} processada com sucesso no SPC (${paramAcao})."
    imprimir JSON.escrever(dadosSpc)
    
} catch (Exception e) {
    suspender "Erro na integração com o Tributos Cloud (SPC): ${e.getMessage()}"
}