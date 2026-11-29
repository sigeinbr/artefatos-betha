utilitarios = Scripts.utilitarios_contabil_cloud.importar();

def newEstrutura(){
  return  [    
    idEmpenho : 0,
    tipoEmpenho : "",
    numeroOrgao : "",
    descricaoOrgao : "",
    numeroUnidade : "",
    descricaoUnidade : "",
    numeroFuncional : "",
    descricaoFuncional : "",
    numeroProjAtiv : "",
    descricaoProjAtiv : "",
    numeroNaturezaDespesa : "",
    descricaoNaturezaDespesa : "",
    numeroRecurso : "",
    descricaoRecurso : "",
    totalA : 0,
    numeroEmpenho : "",
    numeroAnulacao : "",
    dataEmpenho : Datas.data(1800,1,1),
    dataAnulacao : Datas.data(1800,1,1),
    valorEmpenho : 0,
    valorAnulacaoAnterior : 0,
    valorAnulacaoEmpenho : 0,
    totalB : 0,
    nomeCredor : "",
    enderecoCredor : "",
    cpfCnpjCredor : "",
    cidadeCredor : "",
    ufCredor : "",
    banco : "",
    agencia : "",
    conta : "",
    tipoConta : "",
    telefone :  "",
    inscricaoEstadualCredor : "",
    especificacaoEmpenho : "",
    motivoAnulacao : "",
    fonteRecursoEmpenho : "",
    valorGeral : "",
    fundamentoLegal : "",
    modalidadeLicitacao : "",
    contrato : "",
    numeroContrato : "",
    numeroAnoContrato : "",
    valorDotacao : 0,
    valorDotacaoAtualizada : 0,
    listaAssinaturas : []
  ]
}

def esquema = [
  tipoEmpenho : Esquema.caracter,
  numeroOrgao : Esquema.caracter,
  descricaoOrgao : Esquema.caracter,
  numeroUnidade : Esquema.caracter,
  descricaoUnidade : Esquema.caracter,
  numeroFuncional : Esquema.caracter,
  descricaoFuncional : Esquema.caracter,
  numeroProjAtiv : Esquema.caracter,
  descricaoProjAtiv : Esquema.caracter,
  numeroNaturezaDespesa : Esquema.caracter,
  descricaoNaturezaDespesa : Esquema.caracter,
  numeroRecurso : Esquema.caracter,
  descricaoRecurso : Esquema.caracter,
  totalA : Esquema.numero,
  numeroEmpenho : Esquema.caracter,
  numeroAnulacao : Esquema.caracter,
  dataEmpenho : Esquema.data,
  dataAnulacao : Esquema.data,
  valorEmpenho : Esquema.numero,
  valorAnulacaoAnterior : Esquema.numero,
  valorAnulacaoEmpenho : Esquema.numero,
  totalB : Esquema.numero,
  nomeCredor : Esquema.caracter,
  enderecoCredor : Esquema.caracter,
  cpfCnpjCredor : Esquema.caracter,
  cidadeCredor : Esquema.caracter,
  ufCredor : Esquema.caracter,
  banco : Esquema.caracter,
  agencia : Esquema.caracter,
  conta : Esquema.caracter,
  tipoConta : Esquema.caracter,
  telefone :  Esquema.caracter,
  inscricaoEstadualCredor : Esquema.caracter,
  especificacaoEmpenho : Esquema.caracter,
  motivoAnulacao : Esquema.caracter,
  fonteRecursoEmpenho : Esquema.caracter,
  valorGeral : Esquema.caracter,
  fundamentoLegal : Esquema.caracter,
  modalidadeLicitacao : Esquema.caracter,
  contrato : Esquema.caracter,
  numeroContrato : Esquema.caracter,
  numeroAnoContrato : Esquema.caracter,
  valorDotacao : Esquema.numero,
  valorDotacaoAtualizada : Esquema.numero,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

idAnulacoes = parametros.id.selecionados.valor;
ehCadastro = true
if(Integer.valueOf(idAnulacoes[0]) == 0){
  ehCadastro = false
}
numerosAnulacoes = parametros.numerosAnulacoes?.selecionados?.valor?:null;
p_assinatura = parametros.assinatura?.valor?:nulo;
exercicio = parametros.p_exercicio?.valor?:null;
entidade  = parametros.p_entidade?.valor?:null; 
dataInicial = parametros.dataInicial?.valor?:null;
dataFinal = parametros.dataFinal?.valor?:null;
listaIdsDespesas= [];
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 
mostraLog = true

if(!ehCadastro){
  if(exercicio == null || entidade == null || (numerosAnulacoes == null && (dataInicial == null || dataFinal == null) )){
    suspender("Para a execução deste relatório é necessário preencher os parâmetros 'Exercicio' , 'Entidade' e 'Número da Anulação' ou 'Datas Inicial e Final'.")
  }
}


def filter = ""
if(!ehCadastro){
  if(numerosAnulacoes == null && (dataInicial == null || dataFinal == null)){
    suspender("Para emissão deste relatório deve ser informados Exercício, Entidade e o número de uma ou mais Anulações de Empenho!");
  }
  if(entidade){
    filter += "anulacao.entidade.id = $entidade"
  }
  if(exercicio){
    filter += " and anulacao.exercicio.ano = $exercicio"
  }
  if(dataInicial != null){
    dataInicial = dataInicial.format("yyyy-MM-dd")
    filter += " and anulacao.data >= $dataInicial"
  }
  if(dataFinal != null){
    dataFinal = dataFinal.format("yyyy-MM-dd")
    filter += " and anulacao.data <= $dataFinal"
  }
  if(numerosAnulacoes){
    numerosAnulacoes = utilitarios.numeracaoDocumentosLotes(numerosAnulacoes); 
    filter += " and $numerosAnulacoes"  
  }
  filter += " and estadoCadastro.prontoOuEmConversao = true";
  
}else{
  filter += "id = ${idAnulacoes.join(",")}"
}

def field = "id,numeroCadastro.numero,"
field += "anulacao(id,data,valor,motivo),"
field += "anulacao.entidade(id,nome),anulacao.exercicio.ano,"
field += "empenho(id,exercicio(ano),valor,data,tipo,identificador,especificacao,numeroCadastro(numero)),"
field += "empenho.natureza(numero,descricao),"
field += "empenho.despesa.id,"
field += "empenho.contaBancariaCredor(id(contaId), padrao, conta(numero, digito, tipo, banco(numeroBanco, nome), agencia(numeroAgencia, digitoAgencia, nome))),"
field += "empenho.recursoVinculoDetalhamento.recurso(numero, superavitFinanceiro, descricao, tipo),"
field += "empenho.despesa.programa(numero,descricao),"
field += "empenho.despesa.acao(numero,descricao),"
field += "empenho.despesa.organograma(numero,descricao),"
field += "empenho.despesa.organograma.organogramaPai(numero,descricao),"
field += "empenho.despesa.funcao(numero,descricao),"
field += "empenho.despesa.subfuncao(numero,descricao),"
field += "empenho.recursoVinculo.recurso(numero,descricao,tipo),"
field += "empenho.credor(id,nome,tipo,inscricaoEstadual),"
field += "empenho.credor.credorFisica.pessoaFisica(rg,cpf),"
field += "empenho.credor.credorJuridica.pessoaJuridica.cnpj,"
field += "empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),"
field += "empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf),"
field += "empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,"
field += "empenho.divida.credor(id,nome,tipo,inscricaoEstadual),"
field += "empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),"
field += "empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj,"
field += "empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),"
field += "empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf),"
field += "empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj,"
field += "empenho.processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),"
field += "empenho.processoAdministrativo.contrato(numeroContratacao,anoContratacao),"
field += "empenho.contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto),empenho.despesa.loa.ppa.quadrienio.inicio, empenho.despesa.loa.ppa.quadrienio.fim"

def ftAnEmpenho = Dados.contabilidade.v1.anulacoes.empenhos.busca(
  campos : "anulacao.exercicio.ano, empenho.despesa.id, empenho.despesa.loa.exercicio.ano",
  criterio : filter
)

exercicio = (exercicio != null) ? exercicio : Integer.valueOf(ftAnEmpenho.collect{it.anulacao.exercicio.ano}.max())


listaIdsDespesasAux = [] ;

for(item in ftAnEmpenho){   
  listaIdsDespesasAux << [idDespesa: item.empenho.despesa.id, exercicioLoa: item.empenho.despesa.loa.exercicio.ano]
}

listaIdsDespesasAux =  listaIdsDespesasAux.unique(); 



configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

def mapaDotacao = [:]
def fonteDotacao = Dados.contabilidade.v1.balanceteOrcamentarioDespesaAnual
camposDotacao = "valorPrevisto,valorAlteracao,despesa.id"

listaIdsDespesasAux.groupBy({it.exercicioLoa}).each{ key, value ->
  
  for(idsDespesa in value.idDespesa.collate(50)) {
    
    criterioDotacao = "exercicio.ano = $key and entidade.id = $contextoExecucao.idEntidade and despesa.id in (${idsDespesa.join(",")})";
    
    dadosDotacao = fonteDotacao.busca(campos: camposDotacao, 
                                      criterio: criterioDotacao);
    
    for(dotacao in dadosDotacao){
      chave = [ dotacao.despesa.id ]
      if(mapaDotacao[chave]){
        mapaDotacao[chave] << [
          valorDotacao: mapaDotacao[chave].valorDotacao + dotacao.valorPrevisto,
          valorAtualizado: mapaDotacao[chave].valorAtualizado + (dotacao.valorPrevisto + dotacao.valorAlteracao)
        ]
      }else{
        mapaDotacao[chave] = [
          valorDotacao: dotacao.valorPrevisto,
          valorAtualizado: (dotacao.valorPrevisto + dotacao.valorAlteracao)
        ] 
      }
    }
  }
}


ftAnEmpenho = Dados.contabilidade.v1.anulacoes.empenhos.busca(
  campos : field,
  criterio : filter
)

dados = []
for(anEmpenho in ftAnEmpenho){
  def objeto = newEstrutura() 
  
  
  //criterioRegex = ['ANULA','EMP','NOTA']
  criterioRegex = ['NOTA DE ANULAÇÃO DE EMPENHO|ANULA','EMP','NOTA']
  listaAssinaturas = [] 
  if(mostraLog){
  imprimir "p_assinatura=${p_assinatura} | p_ehAmbienteSistema=${ehCadastro} | p_assinatura==nulo: ${p_assinatura == nulo} | p_assinatura==null: ${p_assinatura == null}"
}
  listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                                               ehCadastro, 
                                               ordemAcertividadeAssinatura,
                                               criterioRegex,
                                               mostraLog)  
  
  def idCredor = null
  idCredor = anEmpenho.empenho.credor.id
  objeto['nomeCredor'] = anEmpenho.empenho.credor.nome
  objeto['cpfCnpjCredor'] = (anEmpenho.empenho.credor.tipo == "FISICA") ? 
    utilitarios.formatacoesUtilitarias("CPF",anEmpenho.empenho.credor.credorFisica.pessoaFisica.cpf) : 
  utilitarios.formatacoesUtilitarias("CNPJ",anEmpenho.empenho.credor.credorJuridica.pessoaJuridica.cnpj)   
  
  
  // PRIMEIRO BLOCO DE INFORMAÇÕES
  objeto['dataRegistro'] = anEmpenho.anulacao.data
  objeto['idEmpenho'] = anEmpenho.empenho.id
  objeto['tipoEmpenho'] = anEmpenho.empenho.tipo;
  objeto['numeroOrgao'] = utilitarios.formatarCampo(marcaraOrganograma,anEmpenho.empenho.despesa.organograma.organogramaPai.numero)
  objeto['descricaoOrgao'] = anEmpenho.empenho.despesa.organograma.organogramaPai.descricao.maiusculo
  objeto['numeroUnidade']  = utilitarios.formatarCampo(marcaraOrganograma,anEmpenho.empenho.despesa.organograma.numero)
  objeto['descricaoUnidade'] = anEmpenho.empenho.despesa.organograma.descricao.maiusculo
  objeto['numeroFuncional']  =  anEmpenho.empenho.despesa.funcao.numero + "."  + anEmpenho.empenho.despesa.subfuncao.numero + "." + anEmpenho.empenho.despesa.programa.numero
  objeto['descricaoFuncional'] = anEmpenho.empenho.despesa.programa.descricao
  objeto['numeroProjAtiv']     = anEmpenho.empenho.despesa.acao.numero
  objeto['descricaoProjAtiv']  = anEmpenho.empenho.despesa.acao.descricao.maiusculo
  objeto['numeroNaturezaDespesa']    = utilitarios.formatarCampo(marcaraNaturezaDespesa,anEmpenho.empenho.natureza.numero)
  objeto['descricaoNaturezaDespesa'] = anEmpenho.empenho.natureza.descricao.maiusculo
  objeto['numeroRecurso']    = (anEmpenho?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?utilitarios.formatarCampo(marcaraRecurso,anEmpenho.empenho.recursoVinculoDetalhamento.recurso.numero):utilitarios.formatarCampo(marcaraRecurso,anEmpenho.empenho.recursoVinculo.recurso.numero))
  recursoExecutadoSuperavit = (anEmpenho?.empenho?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?: anEmpenho.empenho.recursoVinculo.recurso.superavitFinanceiro);
  objeto['descricaoRecurso'] = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + anEmpenho?.empenho?.recursoVinculoDetalhamento?.recurso?.descricao?.maiusculo?: anEmpenho.empenho.recursoVinculo.recurso.descricao.maiusculo)
  tipoRecurso = anEmpenho?.empenho?.recursoVinculoDetalhamento?.recurso?.tipo?:anEmpenho.empenho.recursoVinculo.recurso.tipo;
  if(tipoRecurso == "ORDINARIO"){
    objeto['fonteRecursoEmpenho'] = "Ordinário"
  }else{
    objeto['fonteRecursoEmpenho'] = "Vinculado"
  }
  
  // SEGUNDO BLOCO DE INFORMAÇÕES
  objeto['numeroEmpenho'] = anEmpenho.empenho.numeroCadastro.numero 
  objeto['numeroAnulacao'] = (anEmpenho.numeroCadastro.numero + "/" + anEmpenho.anulacao.exercicio.ano)
  objeto['valorAnulacaoEmpenho']  = Numeros.arredonda(anEmpenho.anulacao.valor,2)
  objeto['valorEmpenho']  = Numeros.arredonda(anEmpenho.empenho.valor,2)
  objeto['dataEmpenho']   = anEmpenho.empenho.data
  objeto['dataAnulacao']   = anEmpenho.anulacao.data
  
  chave = [anEmpenho.empenho.despesa.id]
  if(mapaDotacao[chave]){
    objeto['valorDotacao'] = mapaDotacao[chave].valorDotacao
    objeto['valorDotacaoAtualizada'] = mapaDotacao[chave].valorAtualizado
  }
  
  // TERCEIRO BLOCO DE INFORMAÇÕES  
  valorLiquidacao = 0.00
  valorAnulacaoLiquidacao = 0.00
  valorAnulacaoAnterior = 0.00
  dtAnulacao = anEmpenho.anulacao.data.format("yyyy-MM-dd")
  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
  filtroLiquidacoesEmpenhos = "estadoCadastro.pronto = true and empenho.id = $anEmpenho.empenho.id and data <= $dtAnulacao"
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacoesEmpenhos,campos: "id, empenho(id), data, valor")
  
  percorrer (dadosLiquidacoesEmpenhos) { itemLiquidacoesEmpenhos ->
    
    fonteAnulacao = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
    filtroAnulacao = "liquidacao.id = $itemLiquidacoesEmpenhos.id and anulacao.data <= $dtAnulacao"
    dadosAnulacao = fonteAnulacao.busca(criterio: filtroAnulacao,campos: "liquidacao(id), anulacao(valor, data)")
    
    percorrer (dadosAnulacao) { itemAnulacao ->
      valorAnulacaoLiquidacao = valorAnulacaoLiquidacao + itemAnulacao.anulacao.valor
    }
    
    valorLiquidacao = valorLiquidacao + itemLiquidacoesEmpenhos.valor
  }
  
  def ftAnlEmpenhos = Dados.contabilidade.v1.anulacoes.empenhos;
  def numeroEmpenhoOriginal = anEmpenho.empenho.numeroCadastro.numero
  def exercicioEmpenho = anEmpenho.empenho.exercicio.ano
  def exercicioAnulacaoAtual = anEmpenho.anulacao.exercicio.ano
  def dataAnulacaoAtual = anEmpenho.anulacao.data.format("yyyy-MM-dd")
  def numeroAnulacaoAtual = anEmpenho.numeroCadastro.numero
  
  // Busca TODAS as anulações anteriores do mesmo empenho (número + exercício original)
  // independente de mudança de configuração de recurso
  def filtroAnlEmpenhos = "anulacao.entidade.id = $anEmpenho.anulacao.entidade.id and empenho.numeroCadastro.numero = $numeroEmpenhoOriginal and empenho.exercicio.ano = $exercicioEmpenho"
  
  // Adiciona critério para buscar apenas anulações anteriores
  // Considera exercícios anteriores OU mesmo exercício com número menor OU mesma data com número menor
  filtroAnlEmpenhos += " and ((anulacao.exercicio.ano < $exercicioAnulacaoAtual) or (anulacao.exercicio.ano = $exercicioAnulacaoAtual and numeroCadastro.numero < $numeroAnulacaoAtual))"
  
  def dadosAnlEmpenhos = ftAnlEmpenhos.busca(campos: "id, anulacao(id,valor,data,exercicio(ano)), numeroCadastro.numero",
                                             criterio: filtroAnlEmpenhos )
  
  for(anlEmp in dadosAnlEmpenhos) {
    valorAnulacaoAnterior += anlEmp.anulacao.valor;
  }
  
  objeto['valorAnulacaoAnterior'] = valorAnulacaoAnterior;
  
  objeto['totalA'] = objeto.valorDotacaoAtualizada
  objeto['totalB'] = ((objeto.valorEmpenho - (objeto.valorAnulacaoEmpenho + objeto.valorAnulacaoAnterior)) - (valorLiquidacao - valorAnulacaoLiquidacao))
  
  // TERCEIRO BLOCO DE INFORMAÇÕES - ENDERECO DO CREDOR
  if(idCredor){
    def fonteEndereco    = Dados.contabilidade.v1.enderecos.busca(
      campos : "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)",
      criterio : "credor.id = $idCredor"
    )
    for(enderecos in fonteEndereco){ 
      objeto['enderecoCredor'] = (enderecos.logradouro.nome + " - " + enderecos.numero)
      objeto['cidadeCredor']   = enderecos.municipio.nome
      objeto['ufCredor']       = enderecos.municipio.estado.uf
      break;
    } 
    def fonteContaCredor    = Dados.contabilidade.v1.contasBancariasCredores.busca(
      campos : "padrao,conta(numero,digito,tipo),conta.banco(numeroBanco,nome),conta.agencia(numeroAgencia,digitoAgencia,nome)",
      criterio :"credor.id = $idCredor and padrao = true"
    )
    contaEmpenho       = anEmpenho?.empenho?.contaBancariaCredor?true:false
    se(contaEmpenho){
      objeto['banco']     = (anEmpenho.empenho.contaBancariaCredor.conta.banco.numeroBanco + " - " + anEmpenho.empenho.contaBancariaCredor.conta.banco.nome);
      objeto['agencia']   = (anEmpenho.empenho.contaBancariaCredor.conta.agencia.numeroAgencia + "-" + anEmpenho.empenho.contaBancariaCredor.conta.agencia.digitoAgencia  + " - " + anEmpenho.empenho.contaBancariaCredor.conta.agencia.nome);
      objeto['conta']     = (anEmpenho.empenho.contaBancariaCredor.conta.numero + "-" + anEmpenho.empenho.contaBancariaCredor.conta.digito);
      objeto['tipoConta'] = anEmpenho.empenho.contaBancariaCredor.conta.tipo;
      switch(objeto.tipoConta) {
        case "CORRENTE" : objeto['tipoConta'] = "Corrente" ; break ;
        case "POUPANCA" : objeto['tipoConta'] = "Poupança" ; break ;
        case "SALARIO" : objeto['tipoConta'] = "Salário" ; break ;
      }
    }senao{
      for(contaCredor in fonteContaCredor){ 
        objeto['banco']     = (contaCredor.conta.banco.numeroBanco + " - " + contaCredor.conta.banco.nome)
        objeto['agencia']   = (contaCredor.conta.agencia.numeroAgencia + "-" + contaCredor.conta.agencia.digitoAgencia  + " - " + contaCredor.conta.agencia.nome)
        objeto['conta']     = (contaCredor.conta.numero + "-" + contaCredor.conta.digito)
        objeto['tipoConta'] = contaCredor.conta.tipo
        switch(objeto.tipoConta) {
          case "CORRENTE" : objeto['tipoConta'] = "Corrente" ; break ;
          case "POUPANCA" : objeto['tipoConta'] = "Poupança" ; break ;
          case "SALARIO" : objeto['tipoConta'] = "Salário" ; break ;
        }
        break;
      } 
    }
    def fonteTelefoneCredor = Dados.contabilidade.v1.telefones.busca(
      campos : "tipo,numero,principal,credor.id",
      criterio : "credor.id = $idCredor and (principal = true or principal is null)"
    )
    mapaTelefones       = [:]
    relacaoTelefones    = ""
    for(telefoneCredor in fonteTelefoneCredor){ 
      chave = [id: ""+telefoneCredor.credor.id]
      relacaoTelefones = telefoneCredor.numero
      if(mapaTelefones[chave]){
        mapaTelefones[chave] = [ telefone : relacaoTelefones ]
      }else{
        mapaTelefones[chave] = [ telefone : relacaoTelefones ]
        break;
      }
      relacaoTelefones = ""
    }
    chave = [id: ""+idCredor];
    if(mapaTelefones[chave]){
      telefone = mapaTelefones[chave].telefone
    }else{
      telefone =""
    }
    if(telefone != ""){
      objeto['telefone'] = utilitarios.formatacoesUtilitarias("TELEFONE",telefone) 
    }
  }
  
  // QUARTO BLOCO DE INFORMAÇÕES
  objeto['especificacaoEmpenho'] = anEmpenho.empenho.especificacao
  objeto['motivoAnulacao'] = anEmpenho.anulacao.motivo
  
  // DADOS DO CONTRATOS
  if(anEmpenho.empenho.identificador != "CONTRATO"){
    contrato = anEmpenho.empenho.processoAdministrativo.numeroContratacao + "/" + anEmpenho.empenho.processoAdministrativo.anoContratacao
    if(contrato != "0/0") objeto['contrato'] = contrato ;
    numeroContrato = anEmpenho.empenho.processoAdministrativo.numeroProcesso  + "/" + anEmpenho.empenho.processoAdministrativo.anoProcesso
    if(numeroContrato != "0/0") objeto['numeroContrato'] = numeroContrato ;
    objeto['modalidadeLicitacao'] = anEmpenho.empenho.processoAdministrativo.modalidade
    numeroAnoContrato = anEmpenho.empenho.processoAdministrativo.contrato.numeroContratacao  + "/" + anEmpenho.empenho.processoAdministrativo.contrato.anoContratacao;
    if(numeroAnoContrato != "0/0") objeto['numeroAnoContrato'] = numeroAnoContrato ;
  }else{
    objeto['numeroAnoContrato'] = anEmpenho.empenho.contrato.numeroContratacao + "/" + anEmpenho.empenho.contrato.anoContratacao
  }
  objeto['listaAssinaturas'] = listaAssinaturas
  dados << objeto
}

mapaRecursos = [:]
mascarasRecursos = [:]
dados.idEmpenho.collate(100).each{ ids ->
  Dados.contabilidade.v1.recursosEmpenhosExercicios.busca(criterio: "empenho.id in (${ids.join(',')})",campos: "exercicio.ano, empenho.id, recurso(descricao, numero, superavitFinanceiro, tipo)").sort{a,b -> a.exercicio.ano <=> b.exercicio.ano}.each{ itemEmpExer ->
    mapaRecursos[itemEmpExer.empenho.id] = [
      exercicioAno: itemEmpExer.exercicio.ano,
      numeroRecurso: itemEmpExer.recurso.numero,
      descricaoRecurso: (itemEmpExer.recurso.superavitFinanceiro == true? "(SF) - " : "") + itemEmpExer.recurso.descricao,
      fonteRecursoEmpenho: itemEmpExer.recurso.tipo == "ORDINARIO"? "Ordinário" : "Vinculado"
    ]
  }
}
mapaRecursos.groupBy{it.value.exercicioAno}.collect{it.key}.each{ ano ->
  mascarasRecursos[ano] = utilitarios.formatacaoMascara(utilitarios.configuracoesCloud(ano).find{item -> item.configuracao == "RECURSO"})
}

dados.each{
 
  if(ehCadastro || p_assinatura != nulo){
    utilitarios.defineAssinatura(it, ordemAcertividadeAssinatura, mostraLog)
  }
  
  if(mapaRecursos[it.idEmpenho]){
    mapa = mapaRecursos[it.idEmpenho]
    it['numeroRecurso'] = utilitarios.formatarCampo(mascarasRecursos[mapa.exercicioAno],mapa.numeroRecurso)
    it['descricaoRecurso'] = mapa.descricaoRecurso.maiusculo
    it['fonteRecursoEmpenho'] = mapa.fonteRecursoEmpenho
  }
  fonte.inserirLinha(it); 
}

return fonte