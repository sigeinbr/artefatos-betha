utilitarios        = Scripts.utilitarios_tesouraria_cloud.importar();

esquema = [
  numero	        : Esquema.inteiro,
  numeroOrgao       : Esquema.caracter,
  numeroUnidade     : Esquema.caracter,
  valor             : Esquema.numero,
  datatransferencia : Esquema.data,
  contaorigem       : Esquema.caracter,
  contadestino      : Esquema.caracter,
  finalidade        : Esquema.caracter,
  recurso           : Esquema.caracter,
  cnpjEntidade      : Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]))
];

fonte            = Dados.dinamico.v2.novo(esquema);
entidade         = parametros.entidade?.valor?:nulo; 
exercicio        = parametros.exercicio?.valor?:nulo;  
numero			 = parametros.numero?.selecionados?.valor?:nulo;  
codigoAssinatura = parametros.p_assinatura?.valor?:nulo;
dataIni          = parametros.data?.valor?:nulo;
dataFim          = parametros.dataFim?.valor?:nulo;
listaIdsTransf   = parametros.id.selecionados.valor?:nulo;
assinaturaAux    = nulo
assinaturaNota   = nulo
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

ehCadastro = true;

if(Integer.valueOf(listaIdsTransf[0]) == 0){
  ehCadastro = false;
}

if (dataIni != nulo){dataIni = dataIni.formatar('yyyy-MM-dd')}
if (dataFim != nulo){dataFim = dataFim.formatar('yyyy-MM-dd')}

criterioRegex = ['TRANSFER','NOTA', 'BANC']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             ehCadastro, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)  

if(Integer.valueOf(listaIdsTransf[0]) == 0){
  if (entidade == nulo){
    suspender("Para emissão deste relatório deve ser informada uma entidade!");
  }  
  if(dataIni == nulo && dataFim == nulo && exercicio == nulo){
    suspender("Para emissão deste relatório deve ser informado um intervalo de datas ou um exercício!");
  }
}else{
  listaIdsTransf = listaIdsTransf.join(",")
}

//imprimir "listaIdsTransf $listaIdsTransf"

fonteTransferencias = Dados.contabilidade.v1.transferencias;
camposTransferencias = "numeroCadastro.numero, exercicio.ano,entidade.id, valor, data, recurso.numero, recurso.id,recurso.descricao, contaBancariaOrigem.conta.banco.nome, contaBancariaDestino.conta.banco.nome,entidade.cnpj,"
camposTransferencias += "tipoAplicacaoExercicioOrigem.tipoAplicacao.descricao,tipoAplicacaoExercicioDestino.tipoAplicacao.descricao,contaBancariaOrigem.conta.tipo,contaBancariaDestino.conta.tipo,"
camposTransferencias += "baixa.data, finalidade, entidade.id, contaBancariaDestino.conta.numero,contaBancariaDestino.conta.digito, contaBancariaOrigem.conta.numero, contaBancariaOrigem.conta.digito,"
camposTransferencias += "contaBancariaDestino.conta.agencia.numeroAgencia,contaBancariaDestino.conta.agencia.digitoAgencia, contaBancariaOrigem.conta.agencia.numeroAgencia, contaBancariaOrigem.conta.agencia.digitoAgencia"

if(Integer.valueOf(listaIdsTransf[0]) != 0){
  filtroTransferencias  = "id in ($listaIdsTransf)"
}else{
  filtroTransferencias  = "entidade.id = $entidade"  
  if (dataIni != nulo){
    filtroTransferencias  +=  " and baixa.data >= $dataIni"
  }
  
  if (dataFim != nulo){
    filtroTransferencias  +=  " and baixa.data <= $dataFim"
  }
  
  if (exercicio != nulo){
    filtroTransferencias  +=  " and exercicio.ano = $exercicio"
  }
  
  if (numero != nulo){
    filtroTransferencias  +=  " and numeroCadastro.numero in (${numero.join(', ')})"
  }
}

dadosTransferencias = fonteTransferencias.busca(criterio: filtroTransferencias,campos:camposTransferencias,ordenacao: "id asc")

percorrer (dadosTransferencias) { itemTransferencias ->
  configuracoesOrcamentarias = utilitarios.configuracoesCloud(itemTransferencias.exercicio.ano);
  idRecurso     = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
    marcaraRecurso= utilitarios.formatacaoMascara(idRecurso);
  recurso      =  utilitarios.formatarCampo(marcaraRecurso,itemTransferencias.recurso.numero)+"-"+ itemTransferencias.recurso.descricao;  
  contaorigem  = itemTransferencias.contaBancariaOrigem.conta.banco.nome + "/Conta: " + itemTransferencias.contaBancariaOrigem.conta.numero + "-" +itemTransferencias.contaBancariaOrigem.conta.digito + "/Agência: " +  itemTransferencias.contaBancariaOrigem.conta.agencia.numeroAgencia + "-" +itemTransferencias.contaBancariaOrigem.conta.agencia.digitoAgencia;
  desTipOrigem = itemTransferencias.tipoAplicacaoExercicioOrigem.tipoAplicacao.descricao?:nulo; 
  desTipDestino= itemTransferencias.tipoAplicacaoExercicioDestino.tipoAplicacao.descricao?:nulo; 
  
  if (desTipOrigem == nulo){
    contaorigem  += "|Corrente"
  }else{
    contaorigem  += "|Aplicação: $desTipOrigem" 
  }  
  
  contadestino = itemTransferencias.contaBancariaDestino.conta.banco.nome + "/Conta: " + itemTransferencias.contaBancariaDestino.conta.numero + "-" +itemTransferencias.contaBancariaDestino.conta.digito + "/Agência: " +  itemTransferencias.contaBancariaDestino.conta.agencia.numeroAgencia + "-" +itemTransferencias.contaBancariaDestino.conta.agencia.digitoAgencia;
  if (desTipDestino == nulo){
    contadestino  += "|Corrente"
  }else{
    contadestino  += "|Aplicação: $desTipDestino" 
  }     
  
  //imprimir contaorigem
  linha = [
    numero:			 itemTransferencias.numeroCadastro.numero,
    numeroOrgao: "",
    numeroUnidade: "",
    dataRegistro: itemTransferencias.baixa.data,
    valor:             itemTransferencias.valor,
    datatransferencia: itemTransferencias.baixa.data.ano != 1800 ? itemTransferencias.baixa.data : itemTransferencias.data,
    finalidade:        itemTransferencias.finalidade,
    contadestino:      contadestino,
    contaorigem:       contaorigem,
    cnpjEntidade:      utilitarios.formatacoesUtilitarias("CNPJ",itemTransferencias.entidade.cnpj),
    listaAssinaturas : listaAssinaturas,
    recurso:           recurso
  ]
  
  if(ehCadastro){
    utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
  }
  fonte.inserirLinha(linha);
  
}


retornar fonte;