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
  valorPrestacao: Esquema.numero,
  dataPrestacao: Esquema.caracter,
  numeroPrestacao: Esquema.caracter,
  listaComprov: Esquema.lista(Esquema.objeto([
    numero: Esquema.caracter,
    tipo: Esquema.caracter,
    credor: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    valor: Esquema.numero ,
    numeroPrestacao: Esquema.caracter,
    dataPrestacao: Esquema.caracter,
    valorPrestacao: Esquema.numero])),
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter ]))
];

def fonte = Dados.dinamico.v2.novo(esquema);

idsPrestacoes = parametros.id.selecionados.valor;
p_entidade = parametros.p_entidade?.selecionado?.valor?:nulo;
p_exercicio = parametros.p_exercicio?.valor?:nulo;
p_empenho =  parametros.p_empenho?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:null;

ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

ehCadastro = idsPrestacoes[0] == "0" ? false : true;
criterioPrestacoes = "";
mapPrestacoes = [:];

criterioRegex = ['PRESTAÇ','PRESTAC','ADIANTA','DIAR','NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             ehCadastro, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)  

if(!ehCadastro){
  
  if(p_entidade == nulo || p_exercicio == nulo || p_empenho == nulo){
    suspender("\n\nPara emissão deste relatório devem ser informados Entidade, Exercício e Número do(s) Empenho(s)!");
  }
  
  criterioPrestacoes = "adiantamentoDiaria.pagamento.empenho.exercicio.ano = $p_exercicio and entidade.id = $p_entidade and adiantamentoDiaria.pagamento.empenho.numeroCadastro.numero in ($p_empenho)";
  
}else{
  
  idsPrestacoes = idsPrestacoes.join(",");
  criterioPrestacoes = "id in ($idsPrestacoes)";
  
}

valorPrestacao = 0
dataPrestacao = null
numeroPrestacao = 0

fontePrestacaoContasAdiantamentosDiarias = Dados.contabilidade.v1.prestacaoContasAdiantamentosDiarias;
camposPrestacaoContasAdiantamentosDiarias = "id,numeroCadastro.numero,adiantamentoDiaria(pagamento(id, empenho(id))),entidade.id,adiantamentoDiaria.pagamento.exercicio.ano,dataPrestacao,valor"

dadosPrestacaoContasAdiantamentosDiarias = fontePrestacaoContasAdiantamentosDiarias.lista(campos: camposPrestacaoContasAdiantamentosDiarias, 
                                                                                          criterio: criterioPrestacoes)

for (prestacao in dadosPrestacaoContasAdiantamentosDiarias) {   
  p_entidade = prestacao.entidade.id;
  p_exercicio = prestacao.adiantamentoDiaria.pagamento.exercicio.ano;
  def chave1 = prestacao.adiantamentoDiaria.pagamento.id
  def chave2 = prestacao.id
  
  if(!mapPrestacoes[chave1]){mapPrestacoes[chave1] = [:]}
  if(!mapPrestacoes[chave1][chave2]){ mapPrestacoes[chave1][chave2] = []}
  mapPrestacoes[chave1][chave2] = [
    id: prestacao.id,
    pagamento: prestacao.adiantamentoDiaria.pagamento.id,
    numero: prestacao.numeroCadastro.numero,
    data: prestacao.dataPrestacao.format('dd/MM/yyyy'),
    valor: prestacao.valor
  ]
}

listaPrestacoes = [];
idPrestacao1 = [];

//parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

def idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  def idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
    
    def mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
def mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

def fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
def camposPagamentosEmpenhos = "id, entidade(id,nome), exercicio(ano), empenho(despesa(organograma(numero, organogramaPai(numero))),data, exercicio(ano), identificador, valor, numeroCadastro(numero), tipo, especificacao, natureza(numero, descricao), despesa(acao(numero, descricao),"
camposPagamentosEmpenhos += "organograma(id, numero, descricao, organogramaPai(id, numero, descricao)), natureza(numero, descricao)), recursoVinculo(recurso(numero, descricao, tipo)),"
camposPagamentosEmpenhos += "credor(id, nome, tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj), responsavel(nome, pessoaFisica(cpf)))),"
camposPagamentosEmpenhos += "precatorio(credor(id, nome, tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj), responsavel(nome, pessoaFisica(cpf))))),"
camposPagamentosEmpenhos += "diaria(credor(id, nome, tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj), responsavel(nome, pessoaFisica(cpf))))),"
camposPagamentosEmpenhos += "divida(credor(id, nome, tipo, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj), responsavel(nome, pessoaFisica(cpf)))))), valorTotalPagamento, numeroCadastro.numero"

criterioPagamentosEmpenhos = "";
if(ehCadastro){
  criterioPagamentosEmpenhos = "id in (${mapPrestacoes.collect{it.key}.join(',')})";  
}else{
  criterioPagamentosEmpenhos = "empenho.exercicio.ano = $p_exercicio and entidade.id = $p_entidade and empenho.numeroCadastro.numero in ($p_empenho)";
} 

dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(campos: camposPagamentosEmpenhos, criterio: criterioPagamentosEmpenhos)

for(pag in dadosPagamentosEmpenhos) {
  
  
  idEmpenho = pag.empenho.id;
  numeroOrgao = pag.empenho.despesa.organograma.organogramaPai.numero;
  numeroUnidade = pag.empenho.despesa.organograma.numero;
  dataRegistro = pag.empenho.data;
  entidade = pag.entidade.nome;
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
    case ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO", "FOLHA"]:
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
    nomeCredor = pag.empenho.diaria.credor.nome?:pag.empenho.credor.nome;  
    
    if(pag.empenho.diaria.credor.tipo == "FISICA" || pag.empenho.credor.tipo == "FISICA"){      
      cpfCnpjCredor = pag.empenho.diaria.credor.credorFisica.pessoaFisica.cpf?:pag.empenho.credor.credorFisica.pessoaFisica.cpf;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
      tipo = "F";
    }else{
      nomeResponsavel = pag.empenho.diaria.credor.credorJuridica.responsavel.nome;
      cpfResponsavel = pag.empenho.diaria.credor.credorJuridica.responsavel.pessoaFisica.cpf;
      cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
      cpfCnpjCredor = pag.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj?:pag.empenho.credor.credorJuridica.pessoaJuridica.cnpj;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
      tipo = "J";
    }
    break;
    case ["PRECATORIO"]:
    idCredor   = pag.empenho.precatorio.credor.id;
    nomeCredor = pag.empenho.precatorio.credor.nome?:pag.empenho.credor.nome;
    if(pag.empenho.precatorio.credor.tipo == "FISICA" || pag.empenho.credor.tipo == "FISICA"){
      cpfCnpjCredor = pag.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf?:pag.empenho.credor.credorFisica.pessoaFisica.cpf;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
      tipo = "F";
    }else{
      nomeResponsavel = pag.empenho.precatorio.credor.credorJuridica.responsavel.nome;
      cpfResponsavel = pag.empenho.precatorio.credor.credorJuridica.responsavel.pessoaFisica.cpf;
      cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
      cpfCnpjCredor = pag.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj?:pag.empenho.credor.credorJuridica.pessoaJuridica.cnpj;;
        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
      tipo = "J";
    }
    break;
    case ["DIVIDA"]: 
    idCredor   = pag.empenho.divida.credor.id;
    nomeCredor = pag.empenho.divida.credor.nome?:pag.empenho.credor.nome;
    if(pag.empenho.divida.credor.tipo == "FISICA" || pag.empenho.credor.tipo == "FISICA"){
      cpfCnpjCredor = pag.empenho.divida.credor.credorFisica.pessoaFisica.cpf;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
      tipo = "F";
    }else{
      nomeResponsavel = pag.empenho.divida.credor.credorJuridica.responsavel.nome;
      cpfResponsavel = pag.empenho.divida.credor.credorJuridica.responsavel.pessoaFisica.cpf?:pag.empenho.credor.credorFisica.pessoaFisica.cpf;
      cpfResponsavel = utilitarios.formatacoesUtilitarias("CPF",cpfResponsavel);
      cpfCnpjCredor = pag.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj?:pag.empenho.credor.credorJuridica.pessoaJuridica.cnpj;;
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
  
  for(prest in mapPrestacoes[pag.id]){
    listaComprov = [];
    fonteComprovantes = Dados.contabilidade.v1.comprovantes.prestacoesContas;
    camposComprovantes = "prestacaoContas(dataPrestacao,valor,numeroCadastro(numero)),comprovanteVinculo(valor,comprovante(numero,tipo(tipoPadrao),valor,credor(nome,tipo,credorJuridica(pessoaJuridica(cnpj)),credorFisica(pessoaFisica(cpf)))))"
    criterioComprovantes = "prestacaoContas.entidade.id = $pag.entidade.id and prestacaoContas.adiantamentoDiaria.pagamento.id = $pag.id and prestacaoContas.id = ${prest.key}"
    fonteComprovantes = fonteComprovantes.busca(campos:camposComprovantes, criterio:criterioComprovantes)
    for(comp in fonteComprovantes){
      tipo = "";
      switch(comp.comprovanteVinculo.comprovante.tipo.tipoPadrao){
        case "NOTA_FISCAL": tipo = "NF-Nota Fiscal"; break;
        case "SENTENCA_JUDICIAL": tipo = "SJ-Sentença Judicial"; break;
        case "GUIA_RECOLHIMENTO": tipo = "GR-Guia de Recolhimento"; break;
        case "OUTROS": tipo = "OU-Outros"; break;
        case "RECIBO": tipo = "RE-Recibo"; break;
        case "FATURA": tipo = "FA-Fatura"; break;
        case "BILHETE_PASSAGEM": tipo = "BP-Bilhete de Passagem"; break;
        case "CUPOM_FISCAL": tipo = "CF-Cupom Fiscal"; break;
        case "CONHECIMENTO": tipo = "CN-Conhecimento"; break;
      }
      
      cpfCnpj = comp.comprovanteVinculo.comprovante.credor.tipo == "FISICA" ? utilitarios.formatacoesUtilitarias("CPF",comp.comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf) : 
      utilitarios.formatacoesUtilitarias("CNPJ",comp.comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj);
      numeroPrestacao = comp.prestacaoContas.numeroCadastro.numero
      dataPrestacao = comp.prestacaoContas.dataPrestacao
      valorPrestacao = comp.prestacaoContas.valor
      listaComprov << [ tipo: tipo,
                       numero: comp.comprovanteVinculo.comprovante.numero,
                       numeroPrestacao: comp.prestacaoContas.numeroCadastro.numero,
                       dataPrestacao: comp.prestacaoContas.dataPrestacao.format('dd/MM/yyyy'),
                       valorPrestacao: comp.prestacaoContas.valor,
                       credor: comp.comprovanteVinculo.comprovante.credor.nome,
                       cpfCnpj: cpfCnpj,
                       valor: comp.comprovanteVinculo.valor ]
      
    }
    
    linha = [
      numeroEmpenho: numeroEmpenho,
      dataEmpenho: dataEmpenho.format('dd/MM/yyyy'),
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
      numeroOrgao: numeroOrgao,
      numeroUnidade: numeroUnidade,
      dataRegistro: dataRegistro,
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]
    linha.put("listaComprov", listaComprov)
    linha.put("valorPrestacao", prest.value.valor)
    linha.put("dataPrestacao", (prest.value.data?:"" != "" ? prest.value.data.format('dd/MM/yyyy') : ""))
    linha.put("numeroPrestacao", prest.value.numero)
    if(ehCadastro){
      utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
    }
    //imprimir JSON.escrever(linha)
    fonte.inserirLinha(linha);
  }
}

retornar fonte;