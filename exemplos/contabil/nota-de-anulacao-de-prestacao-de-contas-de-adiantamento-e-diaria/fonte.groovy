utilitarios = Scripts.utilitarios_contabil_cloud.importar(); 
def siaficIdentificacao = utilitarios.siaficIdentificacao();

def esquema = [
  idEmpenho: Esquema.inteiro,
  numeroEmpenho: Esquema.caracter,
  dataEmpenho: Esquema.caracter,
  valorEmpenho: Esquema.numero,
  naturezaEmpenho: Esquema.caracter,
  descNatureza: Esquema.caracter,
  recurso: Esquema.caracter,
  especificacao: Esquema.caracter,
  acao: Esquema.caracter,
  descAcao: Esquema.caracter,
  enderecoCredor: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  cpfCnpjCredor: Esquema.caracter,
  descNaturezaDespesa: Esquema.caracter,
  entidade: Esquema.caracter,
  naturezaDespesa: Esquema.caracter,
  cep: Esquema.caracter,
  nomeResponsavel: Esquema.caracter,
  cpfResponsavel: Esquema.caracter,
  descRecurso: Esquema.caracter,
  tipo: Esquema.caracter,
  ordenador: Esquema.caracter,
  numeroAnulacao: Esquema.caracter,
  dataAnulacao: Esquema.caracter,
  valorAnulacao: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter ]))
];

def fonte = Dados.dinamico.v2.novo(esquema);

idsAnulacoes = parametros.id.selecionados.valor;
p_entidade = parametros.p_entidade?.selecionado?.valor?:nulo;
p_exercicio = parametros.p_exercicio?.valor?:nulo;
p_empenho =  parametros.p_empenho?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:null;

ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

ehCadastro = idsAnulacoes[0] == "0" ? false : true;

// ASSINATURAS
criterioRegex = ['ANUL','PRESTA','ADIANTA','NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             ehCadastro, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)   


criterioAnulacaoPrestacoes = "";
mapAnulacoes = [:];

if(!ehCadastro){
  
  if(p_entidade == nulo || p_exercicio == nulo || p_empenho == nulo){
    suspender("\n\nPara emissão deste relatório devem ser informados Entidade, Exercício e Número do(s) Empenho(s)!");
  }
  
  criterioAnulacaoPrestacoes = "prestacaoContas.adiantamentoDiaria.pagamento.empenho.exercicio.ano = $p_exercicio and anulacao.entidade.id = $p_entidade and prestacaoContas.adiantamentoDiaria.pagamento.empenho.numeroCadastro.numero = $p_empenho";
  
}else{
  
  idsAnulacoes = idsAnulacoes.join(",");
  criterioAnulacaoPrestacoes = "id in ($idsAnulacoes)";
  
}

fonteAnulacoesPrestacoesContasAdiantamentosDiarias = Dados.contabilidade.v1.anulacoesPrestacoesContasAdiantamentosDiarias;
camposAnulacoesPrestacoesContasAdiantamentosDiarias = "anulacao(id, data, valor, entidade.id, exercicio.ano), numeroCadastro(numero), prestacaoContas(adiantamentoDiaria(pagamento(id)))"

dadosAnulacoesPrestacoesContasAdiantamentosDiarias = fonteAnulacoesPrestacoesContasAdiantamentosDiarias.lista(campos: camposAnulacoesPrestacoesContasAdiantamentosDiarias, criterio: criterioAnulacaoPrestacoes)

for (anl in dadosAnulacoesPrestacoesContasAdiantamentosDiarias) { 
  
  p_entidade = anl.anulacao.entidade.id;
  p_exercicio = anl.anulacao.exercicio.ano;
  
  chave = [pagamento: anl.prestacaoContas.adiantamentoDiaria.pagamento.id]  
  
  if(!mapAnulacoes[chave]){
    mapAnulacoes[chave] = [id: anl.anulacao.id,
                           numero: anl.numeroCadastro.numero,
                           data: anl.anulacao.data,
                           valor: anl.anulacao.valor]
  }
  
}

//parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

def idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  def idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
    
    def mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
def mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

def fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
def camposPagamentosEmpenhos = "id, entidade(id,nome), exercicio(ano), empenho(data, exercicio(ano), identificador, valor, numeroCadastro(numero), tipo, especificacao, natureza(numero, descricao), despesa(organograma(organogramaPai(numero), numero),acao(numero, descricao),"
camposPagamentosEmpenhos += "organograma(id, numero, descricao, organogramaPai(id, numero, descricao)), natureza(numero, descricao)), recursoVinculo(recurso(numero, descricao, tipo)),"
camposPagamentosEmpenhos += "credor(id, nome, tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj), responsavel(nome, pessoaFisica(cpf)))),"
camposPagamentosEmpenhos += "precatorio(credor(id, nome, tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj), responsavel(nome, pessoaFisica(cpf))))),"
camposPagamentosEmpenhos += "diaria(credor(id, nome, tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj), responsavel(nome, pessoaFisica(cpf))))),"
camposPagamentosEmpenhos += "divida(credor(id, nome, tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj), responsavel(nome, pessoaFisica(cpf)))))), valorTotalPagamento, numeroCadastro.numero"

criterioPagamentosEmpenhos = "";
if(ehCadastro){
  criterioPagamentosEmpenhos = "id in (${mapAnulacoes.collect{it.key.pagamento}.join(',')})";
}else{
  criterioPagamentosEmpenhos = "exercicio.ano = $p_exercicio and entidade.id = $p_entidade and empenho.numeroCadastro.numero in ($p_empenho)";
} 

dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposPagamentosEmpenhos, criterio: criterioPagamentosEmpenhos)

for(pag in dadosPagamentosEmpenhos) {
  
  idEmpenho = pag.empenho.id;
  entidade = pag.entidade.nome;
  numeroOrgao = pag.empenho.despesa.organograma.organogramaPai.numero;
  numeroUnidade = pag.empenho.despesa.organograma.numero;
  numeroEmpenho = pag.empenho.numeroCadastro.numero + "/" + pag.empenho.exercicio.ano;
  dataEmpenho = pag.empenho.data; 
  valorEmpenho = pag.empenho.valor;
  naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa,pag.empenho.despesa.natureza.numero);
  descNaturezaDespesa = pag.empenho.despesa.natureza.descricao;
  naturezaEmpenho = utilitarios.formatarCampo(mascaraNaturezaDespesa,pag.empenho.natureza.numero);
  descNatureza = pag.empenho.natureza.descricao;
  recurso = utilitarios.formatarCampo(mascaraRecurso,pag.empenho.recursoVinculo.recurso.numero);
  descRecurso = pag.empenho.recursoVinculo.recurso.descricao;
  especificacao = pag.empenho.especificacao;
  acao = pag.empenho.despesa.acao.numero;
  descAcao = pag.empenho.despesa.acao.descricao;
  identificador = pag.empenho.identificador;
  
  /*FIM DOS COMPONENTES*/
  nomeResponsavel = "";
  idCredor = "";
  cpfCnpjCredor = "";
  cpfResponsavel = "";
  
  switch(pag.empenho.identificador){
    case ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO"]:
    idCredor = pag.empenho.credor.id;
    nomeCredor = pag.empenho.credor.nome;
    
    if(pag.empenho.credor.tipo == "FISICA"){
      cpfCnpjCredor = pag.empenho.credor.credorFisica.pessoaFisica.cpf;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
      tipo = "F";
    }else{
      nomeResponsavel = pag.empenho.credor.credorJuridica.responsavel.nome;
      cpfResponsavel = pag.empenho.credor.credorJuridica.responsavel.pessoaFisica.cpf;
      cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
      cpfCnpjCredor = pag.empenho.credor.credorJuridica.pessoaJuridica.cnpj;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
      tipo = "J";
    }
    break;
    case ["DIARIA"]: 
    idCredor   = pag.empenho.diaria.credor.id;
    nomeCredor = pag.empenho.diaria.credor.nome;
    
    if(pag.empenho.diaria.credor.tipo == "FISICA"){
      cpfCnpjCredor = pag.empenho.diaria.credor.credorFisica.pessoaFisica.cpf;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
      tipo = "F";
    }else{
      nomeResponsavel = pag.empenho.diaria.credor.credorJuridica.responsavel.nome;
      cpfResponsavel = pag.empenho.diaria.credor.credorJuridica.responsavel.pessoaFisica.cpf;
      cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
      cpfCnpjCredor = pag.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
      tipo = "J";
    }
    break;
    case ["PRECATORIO"]:
    idCredor   = pag.empenho.precatorio.credor.id;
    nomeCredor = pag.empenho.precatorio.credor.nome;
    if(pag.empenho.precatorio.credor.tipo == "FISICA"){
      cpfCnpjCredor = pag.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
      tipo = "F";
    }else{
      nomeResponsavel = pag.empenho.precatorio.credor.credorJuridica.responsavel.nome;
      cpfResponsavel = pag.empenho.precatorio.credor.credorJuridica.responsavel.pessoaFisica.cpf;
      cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
      cpfCnpjCredor = pag.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
      tipo = "J";
    }
    break;
    case ["DIVIDA"]: 
    idCredor   = pag.empenho.divida.credor.id;
    nomeCredor = pag.empenho.divida.credor.nome;
    if(pag.empenho.divida.credor.tipo == "FISICA"){
      cpfCnpjCredor = pag.empenho.divida.credor.credorFisica.pessoaFisica.cpf;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
      tipo = "F";
    }else{
      nomeResponsavel = pag.empenho.divida.credor.credorJuridica.responsavel.nome;
      cpfResponsavel = pag.empenho.divida.credor.credorJuridica.responsavel.pessoaFisica.cpf;
      cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
      cpfCnpjCredor = pag.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
      tipo = "J";
    }
    break;
  }
  
  enderecoCredor = "";
  cep = "";
  
  //ENDERECO DO CREDOR
  fonteEndereco    = Dados.contabilidade.v1.enderecos;
  camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
  criterioEndereco = "credor.id = $idCredor"
  
  fonteEndereco = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco);
  for(enderecos in fonteEndereco){
    enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
    cep = enderecos.logradouro.cep;
    break;
  }
  
  //ORDENADOR DA DESPESA
  def ordenador = "";
  dtEmp = pag.empenho.data.formatar('yyyy-MM-dd')
  def fonteOrdenador = Dados.contabilidade.v1.ordenadoresDespesas.organogramas.periodos;
  def camposOrdenador = "organogramaOrdenador.organograma.id, organogramaOrdenador.ordenador.nome, organogramaOrdenador.ordenador.cpf, dataInicial, dataFinal, motivo"
  criterioOrdenador = "(organogramaOrdenador.organograma.id = $pag.empenho.despesa.organograma.id or organogramaOrdenador.organograma.id = $pag.empenho.despesa.organograma.organogramaPai.id)"
  criterioOrdenador += " and dataInicial <= $dtEmp"    
  
  fonteOrdenador = fonteOrdenador.busca(campos:camposOrdenador, criterio: criterioOrdenador);
  for(ordena in fonteOrdenador){
    dataFinal = ordena.dataFinal.formatar('yyyy-MM-dd')      
    if(ordena.motivo?:"" != "" && dataFinal < dtEmp){continue}     
    ordenador = ordena.organogramaOrdenador.ordenador.nome?:null;
    break;
  }
  
  chave = [pagamento: pag.id]
  idAnulacao = mapAnulacoes[chave]?.id?:0;
  numeroAnulacao = mapAnulacoes[chave]?.numero?:0;
  valorAnulacao = mapAnulacoes[chave]?.valor?:0;
  dataAnulacao = mapAnulacoes[chave]?.data?:"";
  
  linha = [
    numeroEmpenho: numeroEmpenho,
    numeroOrgao: numeroOrgao,
    numeroUnidade: numeroUnidade,
    dataRegistro: dataAnulacao,
    dataEmpenho: dataEmpenho,
    valorEmpenho: valorEmpenho,
    naturezaEmpenho: naturezaEmpenho,
    descNatureza: descNatureza,
    recurso: recurso,
    especificacao: especificacao,
    acao: acao,
    descAcao: descAcao,
    enderecoCredor:enderecoCredor,
    nomeCredor: nomeCredor,
    cpfCnpjCredor: cpfCnpjCredor,
    descNaturezaDespesa: descNaturezaDespesa,
    entidade: entidade,
    naturezaDespesa: naturezaDespesa,
    cep: utilitarios.formatacoesUtilitarias("CEP",cep),
    nomeResponsavel: nomeResponsavel,
    cpfResponsavel: cpfResponsavel,
    descRecurso: descRecurso,
    tipo: tipo,
    ordenador: ordenador,
    idEmpenho: idEmpenho,
    numeroAnulacao: numeroAnulacao,
    dataAnulacao: dataAnulacao,
    valorAnulacao: valorAnulacao,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]
  
  if(ehCadastro){
    utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
  }
  imprimir linha.listaAssinaturas
  fonte.inserirLinha(linha);
}

retornar fonte;