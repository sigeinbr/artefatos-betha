utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao()

esquema = [
  tipoEfetivacao			: Esquema.caracter,
  enderecoCredor			: Esquema.caracter,
  entidadeNome 				: Esquema.caracter,  
  entidadeCnpj 				: Esquema.caracter,  
  liquidacaoData 			: Esquema.caracter,
  liquidacaoValor 			: Esquema.numero,
  liquidacaoNumero 			: Esquema.caracter,
  idCredor 					: Esquema.caracter,
  nomeCredor 				: Esquema.caracter,
  cpfCnpjCredor 			: Esquema.caracter,
  valorRetencao				: Esquema.numero,
  especificacaoEmp 		   	: Esquema.caracter,
  inscricaoMunicipalCredor 	: Esquema.caracter,
  descricaoRetencao 		: Esquema.caracter,
  exercicioAno 				: Esquema.inteiro,
  siaficIdentificacao  		: Esquema.caracter,  
  mes 						: Esquema.caracter,
  aliquota 					: Esquema.numero,
  listaComprovantes 		: Esquema.lista(
    Esquema.objeto([
      comprovante : Esquema.caracter
    ])), 
  listaAssinaturas			: Esquema.lista(
    Esquema.objeto([
      nome 		  : Esquema.caracter,
      cpf		  : Esquema.caracter,
      funcao	  : Esquema.caracter,
      complemento : Esquema.caracter
    ]))
];

listaAssinaturas = [];
mapaEnderecoCredor = [:]
registro = []

fonte = Dados.dinamico.v2.novo(esquema);

fonteParametrosOrcamentariosEntidades = Dados.contabilidade.v1.parametrosOrcamentariosEntidades;
fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
fonteEnderecos = Dados.contabilidade.v1.enderecos;

/*Parametros do Relatório*/
exercicio = parametros.exercicio.valor ?: nulo;
entidade  = parametros.entidade.selecionado?.valor?:nulo; 
retencao  = parametros.retencao.valor?:nulo; 
numeroOrdem = parametros.numeroOrdem.selecionados.valor;
idsParametro = parametros.id.selecionados.valor;

ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null 

ehCadastro = true
if(Integer.valueOf(idsParametro[0]) == 0){
  ehCadastro = false // identifica se a nota é emitida a partir do cadastro ou não.
}

if(ehCadastro == false){
  if(entidade == nulo || exercicio == nulo || retencao == nulo){
    suspender("Para emissão deste relatório devem ser informados Entidade, Exercício e a Retenção!");
  }
}else{
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;

  /* Emissao pelo cadastro: o unico parametro recebido e o id da liquidacao.
     Exercicio e entidade sao derivados dele.                              */
  retornoLiquidacoes = fonteLiquidacoesEmpenhos.busca(criterio: "id in (${idsParametro.join(', ')})",
                                                      campos: "exercicio(ano), entidade(id)")

  exercicio = retornoLiquidacoes.collect{ it.exercicio.ano }[0]
  entidade  = retornoLiquidacoes.collect{ it.entidade.id }[0]

  if(exercicio == nulo || entidade == nulo){
    suspender("Não foi possível identificar o exercício e a entidade a partir da liquidação selecionada!");
  }
}

//imprimir exercicio

if (numeroOrdem) {
  paramNumeroOrdemLiquidacao = utilitarios.numeracaoDocumentosLotesLiquidacao(numeroOrdem);
}

codigoAssinatura = parametros.assinatura?.valor?:null;

criterioRegex = ['RECIBO','RETENC','IMPOST','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             ehCadastro, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex) 


//montando dados para executar o filtro do organograma corretamente
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

fonteParametrosOrcamentariosEntidades.busca(criterio: "exercicio.ano = $exercicio and entidade.id = $entidade",campos: "estagioEfetivacaoRetencao").each{ itemParametros ->
  vTipoEfetivacao = itemParametros.estagioEfetivacaoRetencao
}

//imprimir "vTipoEfetivacao: " + vTipoEfetivacao

/* CRIANDO A CHAMADA DE RETENCOES DE LIQUIDACOES */
if (vTipoEfetivacao in ["PAGAMENTO", "INDIVIDUAL"]) {
  camposRetencao = "id, pagamento(id,data,valorTotalPagamento), pagamento.entidade(nome,cnpj,uf), pagamento.exercicio.ano, ";
  camposRetencao += "retencaoVinculo(id,valor), pagamento.numeroCadastro.numero, pagamento.empenho(especificacao,identificador), ";  
  camposRetencao += "retencaoVinculo.retencaoExercicio.retencao.descricao, pagamento.empenho.credor(id, nome, inscricaoMunicipal, tipo), ";
  camposRetencao += "pagamento.empenho.credor.credorFisica.pessoaFisica.cpf, pagamento.empenho.credor.credorJuridica.pessoaJuridica.cnpj,"
  camposRetencao += "pagamento.empenho.divida.credor(id,nome,tipo), pagamento.empenho.divida.credor.credorFisica.pessoaFisica.cpf, pagamento.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj, pagamento.empenho.diaria.credor(id,tipo, nome), pagamento.empenho.diaria.credor.credorFisica.pessoaFisica.cpf, pagamento.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj, pagamento.empenho.precatorio.credor(id,nome,tipo), pagamento.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf, pagamento.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj";
  fonteRetencao = Dados.contabilidade.v1.retencoes.pagamentos
  
  if(ehCadastro){
  fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;

    filtroPagamentosVinculosLiquidacoes = "liquidacao.id in (${idsParametro.join(', ')})"

    idsPagamentos = fontePagamentosVinculosLiquidacoes.busca(criterio: filtroPagamentosVinculosLiquidacoes,campos: "pagamento(id, valorTotalRetencao)").collect{it.pagamento.id}
    
     criterioRetencao = "pagamento.id in (${idsPagamentos.join(', ')})"
    
  }else{
  
    criterioRetencao = "pagamento.entidade.id = $entidade and pagamento.exercicio.ano = $exercicio and retencaoVinculo.retencaoExercicio.retencao.id = $retencao"
    
    if (numeroOrdem){
      criterioRetencao += " and pagamento.numeroCadastro.numero in (${numeroOrdem.join(", ")})";
    }
  }
  getRetencao("PAGAMENTO")
} 


if (vTipoEfetivacao in ["LIQUIDACAO", "INDIVIDUAL"]) {
  camposRetencao = "id, liquidacao(id,data,valor, empenho(despesa(organograma(numero, organogramaPai(numero))))), liquidacao.entidade(nome,cnpj,uf), liquidacao.exercicio.ano, ";
  camposRetencao += "retencaoVinculo(id,valor), liquidacao.numeroCadastro.numero, liquidacao.empenho(especificacao,identificador), ";  
  camposRetencao += "retencaoVinculo.retencaoExercicio.retencao.descricao, liquidacao.empenho.credor(id, nome, inscricaoMunicipal, tipo), ";
  camposRetencao += "liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf, liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj,"
  camposRetencao += "liquidacao.empenho.divida.credor(id,nome,tipo), liquidacao.empenho.divida.credor.credorFisica.pessoaFisica.cpf, liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj, liquidacao.empenho.diaria.credor(id,tipo, nome), liquidacao.empenho.diaria.credor.credorFisica.pessoaFisica.cpf, liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj, liquidacao.empenho.precatorio.credor(id,nome,tipo), liquidacao.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf, liquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj";
  fonteRetencao = Dados.contabilidade.v1.retencoes.liquidacoes
  
  if(ehCadastro){
    criterioRetencao = "liquidacao.id in (${idsParametro.join(', ')})"
  }else{
    criterioRetencao = "liquidacao.entidade.id = $entidade and liquidacao.exercicio.ano = $exercicio and retencaoVinculo.retencaoExercicio.retencao.id = $retencao"
    
    if (numeroOrdem) {
      criterioRetencao += " and $paramNumeroOrdemLiquidacao";
    }
  }  
  getRetencao("LIQUIDACAO")
}
//imprimir criterioRetencao

def getRetencao(pTipo) {
  
  //imprimir criterioRetencao
  fonteRetencao.busca(campos: camposRetencao, criterio: criterioRetencao).each { retencao ->
    
    
    
    //imprimir retencao
    
    if (pTipo == "LIQUIDACAO") {
      
      numeroOrgao = retencao.liquidacao.empenho.despesa.organograma.organogramaPai.numero
      numeroUnidade = retencao.liquidacao.empenho.despesa.organograma.numero
      dataRegistro = retencao.liquidacao.data
      
      tipoEfetivacao = retencao.liquidacao
      valor = retencao.liquidacao.valor
      idLiquidacao = tipoEfetivacao.id;
    } else {
      
      
      
      tipoEfetivacao = retencao.pagamento
      valor = retencao.pagamento.valorTotalPagamento
      
      fontePagamentosVinculosLiquidacoes.busca(criterio: "pagamento.id = $tipoEfetivacao.id",campos: "liquidacao(id), pagamento(empenho(despesa(organograma(numero, organogramaPai(numero)))))").each{ itemVinculos ->
        
        numeroOrgao = itemVinculos.pagamento.empenho.despesa.organograma.organogramaPai.numero
        numeroUnidade = itemVinculos.pagamento.empenho.despesa.organograma.numero
        dataRegistro = itemVinculos.pagamento.data
        
        idLiquidacao = itemVinculos.liquidacao.id
      }
    }
    
    if(tipoEfetivacao.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
      
      idCredor = tipoEfetivacao.empenho.credor.id;
      nomeCredor = tipoEfetivacao.empenho.credor.nome;
      
      if (tipoEfetivacao.empenho.credor.tipo == "FISICA") { 
        cpfCnpjCredor = tipoEfetivacao.empenho.credor.credorFisica.pessoaFisica.cpf; 
        
      } else { 
        cpfCnpjCredor = tipoEfetivacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj;
      }
    } else {
      identificador = tipoEfetivacao.empenho.identificador.minusculo
      tipo = tipoEfetivacao.empenho."${identificador}".credor.tipo
      
      idCredor = tipoEfetivacao.empenho."${identificador}".credor.id
      nomeCredor = tipoEfetivacao.empenho."${identificador}".credor.nome
      
      if (tipo == "FISICA") {
        cpfCnpjCredor = tipoEfetivacao.empenho."${identificador}".credor.credorFisica.pessoaFisica.cpf; 
      } else {
        cpfCnpjCredor = tipoEfetivacao.empenho."${identificador}".credor.credorJuridica.pessoaJuridica.cnpj;
      }
    }
    
    listaComprovantes = [];
    Dados.contabilidade.v1.comprovantesLiquidacoes.busca(campos: "comprovanteVinculo.comprovante.numero,liquidacao.id", criterio: "liquidacao.id = $idLiquidacao").each{comprovantes ->    
      listaComprovantes << [
        comprovante: comprovantes.comprovanteVinculo.comprovante.numero
      ]
    }
    
    //imprimir endereco
    
    registro << [
      numeroOrgao: numeroOrgao,
      numeroUnidade: numeroUnidade,
      dataRegistro: dataRegistro,
      tipoEfetivacao: vTipoEfetivacao,
      nomeCredor: nomeCredor,
      cpfCnpjCredor: formatCpfCnpj(cpfCnpjCredor),
      entidadeNome: tipoEfetivacao.entidade.nome,
      entidadeCnpj: formatCpfCnpj(tipoEfetivacao.entidade.cnpj),
      liquidacaoData: tipoEfetivacao?.data?.formatar('dd/MM/yyyy'),
      dataSorted: tipoEfetivacao?.data,
      liquidacaoValor: valor,
      liquidacaoNumero: tipoEfetivacao.numeroCadastro.numero,
      valorRetencao: retencao.retencaoVinculo.valor,
      especificacaoEmp: tipoEfetivacao.empenho.especificacao,
      inscricaoMunicipalCredor: tipoEfetivacao.empenho.credor.inscricaoMunicipal,
      descricaoRetencao: retencao.retencaoVinculo.retencaoExercicio.retencao.descricao,
      exercicioAno: tipoEfetivacao.exercicio.ano,
      listaComprovantes: listaComprovantes,
      mes: Datas.nomeMes(tipoEfetivacao.data),
      aliquota: (retencao.retencaoVinculo.valor / valor),
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao,
      enderecoCredor: getEndereco(idCredor)
    ]
    
    //fonte.inserirLinha(registro);
  }
}

registro = registro.sort { it.dataSorted }

registro.each {
  if(ehCadastro){
    utilitarios.defineAssinatura(it, ordemAcertividadeAssinatura)
  }  
  fonte.inserirLinha(it);
}

return fonte



//Funções

def formatCpfCnpj(numero){
  numeroFormatado = ""
  if(numero.size() == 14){
    numeroFormatado  = numero.subTexto(0,2) + ".";
    numeroFormatado += numero.subTexto(2,3) + ".";
    numeroFormatado += numero.subTexto(5,3) + "/";
    numeroFormatado += numero.subTexto(8,4) + "-";
    numeroFormatado += numero.subTexto(12,2);
  }else if(numero.size() == 11){
    numeroFormatado  = numero.subTexto(0,3) + ".";
    numeroFormatado += numero.subTexto(3,3) + ".";
    numeroFormatado += numero.subTexto(6,3) + "-";
    numeroFormatado += numero.subTexto(9,2);
  }
  return numeroFormatado
}

def getEndereco(credor){
  if(mapaEnderecoCredor[credor]){
    return mapaEnderecoCredor[credor]
  }else{
    fonteEnderecos.busca(criterio: "credor.id = $credor and principal = true",campos: "credor(nome, id), responsavel(nome, id), municipio(nome, uf), logradouro(nome, tipo(descricao)), bairro(nome), numero, cep").each{ itemEnderecos ->
      //imprimir itemEnderecos
      listaEndereco = [
        logradouro: itemEnderecos?.logradouro?.tipo?.descricao + " " + itemEnderecos?.logradouro?.nome.capitaliza,
        numero: itemEnderecos.numero,
        bairro: itemEnderecos.bairro.nome.capitaliza,
        municipio: itemEnderecos.municipio?.nome + "/" + itemEnderecos.municipio?.uf,
        cep: itemEnderecos.cep      
      ]
      mapaEnderecoCredor[credor] = formatEndereco(listaEndereco)   
    }
    return mapaEnderecoCredor[credor]   
  }
}

def formatEndereco(pEndereco){
  //imprimir pEndereco
  descricaoEndereco = ""
  descricaoEndereco += pEndereco?.logradouro?.trim() ? pEndereco.logradouro + ", " : ""  
  descricaoEndereco += pEndereco.numero     ? pEndereco.numero + ", " : ""  
  descricaoEndereco += pEndereco.bairro		? pEndereco.bairro + ", " : "" 
  descricaoEndereco += pEndereco.municipio	? pEndereco.municipio + ", " : ""  
  descricaoEndereco += pEndereco.cep		? formatCEP(pEndereco.cep) : ""
  
  if(descricaoEndereco.direita(2).equals(", ")){
    descricaoEndereco = descricaoEndereco.substring(0, (descricaoEndereco.size() -2))
  }
  
  //imprimir descricaoEndereco
  
  return descricaoEndereco
}
def formatCEP(pCep){
  if (pCep && pCep.size() == 8) {
    return pCep.substring(0, 5) + "-" + pCep.substring(5, 8)
  }
  return pCep
}