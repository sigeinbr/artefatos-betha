// COMPONENTES
utils = importar("utils_object")
mensagens = importar("mensagens_qualificacao_cadastral")

// ESTRUTURA DA FONTE DE DADOS DINÂMICA
esquema = [
  tipoRemessa	 : Esquema.caracter,
  nomePessoa     : Esquema.caracter,
  cpf 		     : Esquema.caracter,
  dataNascimento : Esquema.caracter,
  nis		     : Esquema.caracter,
  mensagem		 : Esquema.caracter
]

// FONTES DE DADOS UTILIZADAS
fonte = Dados.dinamico.v2.novo(esquema)
fonteFonteGenerica = Dados.folha.v2.fonteGenerica
mensagemProcessados = ''
mensagemRejeitados = ''

filtroFonteGenericaProcessados = "tipoRegistro = 'esocial_qualificacaoCadastral' and identificador = 'qualificacaoCadastralProcessado'"
dadosProcessados = fonteFonteGenerica.busca(primeiro : true, criterio: filtroFonteGenericaProcessados,campos: "id, identificador, tipoRegistro, conteudo")
if ( dadosProcessados.size() > 0 ) {
  utils.converteConteudoParaArray(dadosProcessados.conteudo).each{
    imprimir "Dados Processados: " + it
      COD_NIS_INV = it.COD_NIS_INV != null ? mensagens.getMensagemRetorno('COD_NIS_INV', it.COD_NIS_INV) : ''
      COD_CPF_INV = it.COD_CPF_INV != null ?mensagens.getMensagemRetorno('COD_CPF_INV', it.COD_CPF_INV) : ''
      COD_NOME_INV = it.COD_NOME_INV != null ? mensagens.getMensagemRetorno('COD_NOME_INV', it.COD_NOME_INV) : ''
      COD_DN_INV = it.COD_DN_INV != null ? mensagens.getMensagemRetorno('COD_DN_INV', it.COD_DN_INV) : ''
      COD_CNIS_NIS = it.COD_CNIS_NIS != null ? mensagens.getMensagemRetorno('COD_CNIS_NIS', it.COD_CNIS_NIS) : ''
      COD_CNIS_DN = it.COD_CNIS_DN != null ? mensagens.getMensagemRetorno('COD_CNIS_DN', it.COD_CNIS_DN) : ''
      COD_CNIS_OBITO = it.COD_CNIS_OBITO != null ? mensagens.getMensagemRetorno('COD_CNIS_OBITO', it.COD_CNIS_OBITO) : ''
      COD_CNIS_CPF = it.COD_CNIS_CPF != null ? mensagens.getMensagemRetorno('COD_CNIS_CPF', it.COD_CNIS_CPF) : ''
      COD_CNIS_CPF_NAO_INF = it.COD_CNIS_CPF_NAO_INF != null ? mensagens.getMensagemRetorno('COD_CNIS_CPF_NAO_INF', it.COD_CNIS_CPF_NAO_INF) : ''
      COD_CPF_NAO_CONSTA = it.COD_CPF_NAO_CONSTA != null ? mensagens.getMensagemRetorno('COD_CPF_NAO_CONSTA', it.COD_CPF_NAO_CONSTA) : ''
      COD_CPF_NULO = it.COD_CPF_NULO != null ? mensagens.getMensagemRetorno('COD_CPF_NULO', it.COD_CPF_NULO) : ''
      COD_CPF_CANCELADO = it.COD_CPF_CANCELADO != null ? mensagens.getMensagemRetorno('COD_CPF_CANCELADO', it.COD_CPF_CANCELADO) : ''
      COD_CPF_SUSPENSO = it.COD_CPF_SUSPENSO != null ? mensagens.getMensagemRetorno('COD_CPF_SUSPENSO', it.COD_CPF_SUSPENSO) : ''
      COD_CPF_DN = it.COD_CPF_DN != null ? mensagens.getMensagemRetorno('COD_CPF_DN', it.COD_CPF_DN) : ''
      COD_CPF_NOME = it.COD_CPF_NOME != null ? mensagens.getMensagemRetorno('COD_CPF_NOME', it.COD_CPF_NOME) : ''
      COD_ORIENTACAO_CPF = it.COD_ORIENTACAO_CPF != null ? mensagens.getMensagemRetorno('COD_ORIENTACAO_CPF', it.COD_ORIENTACAO_CPF) : ''
      COD_ORIENTACAO_NIS = it.COD_ORIENTACAO_NIS != null ? mensagens.getMensagemRetorno('COD_ORIENTACAO_NIS', it.COD_ORIENTACAO_NIS) : ''
    
    mensagemProcessados = COD_NIS_INV + COD_CPF_INV + COD_NOME_INV + COD_DN_INV + COD_CNIS_NIS + COD_CNIS_DN + COD_CNIS_OBITO + COD_CNIS_CPF + COD_CNIS_CPF_NAO_INF + COD_CPF_NAO_CONSTA + 
      COD_CPF_NULO + COD_CPF_CANCELADO + COD_CPF_SUSPENSO + COD_CPF_DN + COD_CPF_NOME + COD_ORIENTACAO_CPF + COD_ORIENTACAO_NIS
    //imprimir "mensagemProcessados: " + mensagemProcessados
    //imprimir "mensagemProcessados: " + mensagemProcessados.size()
    
    if (mensagemProcessados.size() > 0 ) {
      fonte.inserirLinha(tipoRemessa	   : 'PROCESSADO',
                         nomePessoa	       : it.NOME,
                         cpf 		       : it.CPF,
                         dataNascimento    : it.DN,
                         nis		       : it.PIS,
                         mensagem		   : mensagemProcessados)
    }
    
    imprimir "---------------------- Processado ------------------------"
    imprimir "nome: ${it.NOME}"
    imprimir "cpf: ${it.CPF}"
    imprimir "dataNascimento: ${it.DN}"
    imprimir "pis: ${it.PIS}"
    imprimir "mensagem: ${mensagemProcessados}"
  }
}

filtroFonteGenericaRejeitados = "tipoRegistro = 'esocial_qualificacaoCadastral' and identificador = 'qualificacaoCadastralRejeitado'"
dadosRejeitados = fonteFonteGenerica.busca(primeiro : true, criterio: filtroFonteGenericaRejeitados,campos: "id, identificador, tipoRegistro, conteudo")
if ( dadosRejeitados.size() > 0 ) {
  utils.converteConteudoParaArray(dadosRejeitados.conteudo).each{
    imprimir "Dados Rejeitados: " + it
    COD_NIS_INV = it.COD_NIS_INV != null ? mensagens.getMensagemRetorno('COD_NIS_INV', it.COD_NIS_INV) : ''
    COD_CPF_INV = it.COD_CPF_INV != null ? mensagens.getMensagemRetorno('COD_CPF_INV', it.COD_CPF_INV) : ''
    COD_NOME_INV = it.COD_NOME_INV != null ? mensagens.getMensagemRetorno('COD_NOME_INV', it.COD_NOME_INV) : ''
    COD_DN_INV = it.COD_DN_INV != null ? mensagens.getMensagemRetorno('COD_DN_INV', it.COD_DN_INV) : ''
    COD_CNIS_NIS = it.COD_CNIS_NIS != null ? mensagens.getMensagemRetorno('COD_CNIS_NIS', it.COD_CNIS_NIS) : ''
    COD_CNIS_DN = it.COD_CNIS_DN != null ? mensagens.getMensagemRetorno('COD_CNIS_DN', it.COD_CNIS_DN) : ''
    COD_CNIS_OBITO = it.COD_CNIS_OBITO != null ? mensagens.getMensagemRetorno('COD_CNIS_OBITO', it.COD_CNIS_OBITO) : ''
    COD_CNIS_CPF = it.COD_CNIS_CPF != null ? mensagens.getMensagemRetorno('COD_CNIS_CPF', it.COD_CNIS_CPF) : ''
    COD_CNIS_CPF_NAO_INF = it.COD_CNIS_CPF_NAO_INF != null ? mensagens.getMensagemRetorno('COD_CNIS_CPF_NAO_INF', it.COD_CNIS_CPF_NAO_INF) : ''
    COD_CPF_NAO_CONSTA = it.COD_CPF_NAO_CONSTA != null ? mensagens.getMensagemRetorno('COD_CPF_NAO_CONSTA', it.COD_CPF_NAO_CONSTA) : ''
    COD_CPF_NULO = it.COD_CPF_NULO != null ? mensagens.getMensagemRetorno('COD_CPF_NULO', it.COD_CPF_NULO) : ''
   
    
    mensagemRejeitados = COD_NIS_INV + COD_CPF_INV + COD_NOME_INV + COD_DN_INV + COD_CNIS_NIS + COD_CNIS_DN + COD_CNIS_OBITO + COD_CNIS_CPF + COD_CNIS_CPF_NAO_INF + COD_CPF_NAO_CONSTA + 
      COD_CPF_NULO
    
    mensagemRejeitados
    
    if (mensagemRejeitados.size() > 0 ) {
      fonte.inserirLinha(tipoRemessa	  : 'REJEITADO',
                         nomePessoa	      : it.NOME,
                         cpf 		      : it.CPF,
                         dataNascimento   : it.DN,
                         nis		      : it.PIS,
                         mensagem		  : mensagemRejeitados)
    }
    
    imprimir "---------------------- Rejeitado ------------------------"
    imprimir "nome: ${it.NOME}"
    imprimir "cpf: ${it.CPF}"
    imprimir "dataNascimento: ${it.DN}"
    imprimir "pis: ${it.PIS}"
    imprimir "mensagem: ${mensagemRejeitados}"
    imprimir "----------------------------------------------------------"
  }
}

// RESULTADO
return fonte