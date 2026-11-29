utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  numeroOrgao: Esquema.caracter,
  descricaoOrgao: Esquema.caracter,
  numeroUnidade: Esquema.caracter,
  descricaoUnidade: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  cpfCnpjCredor: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  valorTotalPago: Esquema.numero,
  dataDiaria: Esquema.data,
  numeroDiaria: Esquema.caracter,
  finalidade: Esquema.caracter,
  listaDestinos: Esquema.lista(
    Esquema.objeto([
      municipio: Esquema.caracter,
      partida: Esquema.caracter,
      retorno: Esquema.caracter,
      valorUnitario: Esquema.numero,
      quantidade: Esquema.numero,
      valorTotal: Esquema.numero
    ]))
];


fonte = Dados.dinamico.v2.novo(esquema);

listaIdsDiarias = parametros.id.selecionados.valor;
numerosDiarias = parametros.numerosDiarias?.selecionados?.valor?:nulo;
p_assinatura = parametros.assinatura?.valor?:nulo;
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo; 
dataInicial = parametros.dataInicial?.valor?:nulo;
dataFinal = parametros.dataFinal?.valor?:nulo;
ordemAssertividadeAssinatura = [:];

if(numerosDiarias == nulo && ((dataInicial == null || dataInicial == nulo) || (dataFinal == null || dataFinal == nulo)) && Integer.valueOf(listaIdsDiarias[0]) == 0 ) {
  suspender("Para emissão deste relatório deve ser informado um intervalo de datas ou o número de uma ou mais diárias!");
}

ehValido = true;
ehCadastro = true;

if(Integer.valueOf(listaIdsDiarias[0]) == 0){
  ehCadastro = false;
  
  if(((numerosDiarias == nulo && exercicio == nulo) && ((dataInicial == null || dataInicial == nulo) || (dataFinal == null || dataFinal == nulo))) || entidade == nulo ){
    ehValido = false;
  }
  
}else{
  listaIdsDiarias = listaIdsDiarias.join(",");
}

se(ehValido){

  fonteDiarias = Dados.contabilidade.v1.diarias;
  camposDiarias = "id, data, finalidade, valor, numeroCadastro(numero), credor(nome, tipo, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj))), entidade.id, exercicio.ano,";
  camposDiarias += "organograma(numero, descricao, organogramaPai(numero, descricao))"

  if(dataInicial != null || dataInicial != nulo){
    dataInicial = dataInicial.format("yyyy-MM-dd")
  }
  if(dataFinal != null || dataFinal != nulo){
    dataFinal = dataFinal.format("yyyy-MM-dd")
  }
  
  if(Integer.valueOf(listaIdsDiarias[0]) == 0){
    
    if(numerosDiarias != nulo){
      numerosDiarias = utilitarios.numeracaoDocumentosLotes(numerosDiarias);  
      criterioDiarias = "$numerosDiarias and exercicio.ano = $exercicio and entidade.id in ($entidade)";     
    }else{
      criterioDiarias = "entidade.id in ($entidade) and (data >= $dataInicial and data <= $dataFinal)"
    }
        
  }else{
    criterioDiarias = "id in ($listaIdsDiarias)";
  }
  
  listaIdsDiariasAux = [];
  mapDestinos = [:];
  exercicioAux = "";
  
  fonteDiarias = fonteDiarias.busca(campos: camposDiarias,
                                    criterio: criterioDiarias);
  
  percorrer(fonteDiarias){   
    listaIdsDiariasAux << item.id;
    exercicioAux = item.exercicio.ano;
  }
  
  listaIdsDiariasAux = listaIdsDiariasAux.unique();

  configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);
  idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
  mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);

  if(listaIdsDiariasAux.size() > 0){

    // DESTINOS
    dadosDestinosDiarias = Dados.contabilidade.v1.destinosDiarias.busca(criterio: "diaria.id in (${listaIdsDiariasAux.join(',')})",
                                                                        campos: "dataPartida, dataRetorno, valor, quantidade, valorTotal, municipioDestino(nome, uf), diaria.id",
                                                                        ordenacao: "dataPartida asc")
    
    percorrer (dadosDestinosDiarias) { itemDestinosDiarias ->

      lista = [ municipio: itemDestinosDiarias.municipioDestino.nome.concat("($itemDestinosDiarias.municipioDestino.uf)"),
                        partida: itemDestinosDiarias.dataPartida.format("dd/MM/yyyy"),
                        retorno: itemDestinosDiarias.dataRetorno.format("dd/MM/yyyy"),
                        valorUnitario: itemDestinosDiarias.valor,
                        quantidade: itemDestinosDiarias.quantidade,
                        valorTotal: itemDestinosDiarias.valorTotal ]
  
      if(!mapDestinos[itemDestinosDiarias.diaria.id]){
        listaDestinos = []
        listaDestinos << lista
        mapDestinos[itemDestinosDiarias.diaria.id] = [listaDestinos: listaDestinos]
      }else{
        listaDestinos = mapDestinos[itemDestinosDiarias.diaria.id].listaDestinos;
        listaDestinos << lista
        mapDestinos[itemDestinosDiarias.diaria.id] << [listaDestinos: listaDestinos]
      }
    
    }

  }
  
  percorrer(fonteDiarias){ diarias -> 

    numeroOrgao = "";
    descricaoOrgao = "";
    numeroUnidade = "";
    descricaoUnidade = "";
    numeroDiaria = "";
    dataDiaria = "";
    nomeCredor = "";
    cpfCnpjCredor = "";
    finalidade = "";
    valorTotalPago = 0;
    
    criterioRegex = ['DIARIA','DIÁRIA','NOTA','TODAS']
    listaAssinaturas = [] 
    listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                          						 ehCadastro, 
       											 ordemAssertividadeAssinatura,
                                                 criterioRegex)    
    
    nomeCredor = diarias.credor.nome;
    if(diarias.credor.tipo == "FISICA"){ 
      cpfCnpjCredor = diarias.credor.credorFisica.pessoaFisica.cpf
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
    }else{ 
      cpfCnpjCredor = diarias.credor.credorJuridica.pessoaJuridica.cnpj
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
    }
    
    numeroOrgao = utilitarios.formatarCampo(mascaraOrganograma,(diarias?.organograma?.organogramaPai?.numero?:diarias.organograma.numero));
    descricaoOrgao = diarias?.organograma?.organogramaPai?.descricao?.maiusculo?:diarias.organograma.descricao.maiusculo;
    numeroUnidade  = (numeroOrgao == utilitarios.formatarCampo(mascaraOrganograma,diarias.organograma.numero) ? "" : utilitarios.formatarCampo(mascaraOrganograma,diarias.organograma.numero));
    descricaoUnidade = (numeroOrgao == utilitarios.formatarCampo(mascaraOrganograma,diarias.organograma.numero) ? "" : diarias.organograma.descricao.maiusculo) ;

    dataDiaria = diarias.data;
    numeroDiaria = diarias.numeroCadastro.numero;
    finalidade = diarias.finalidade;

    listaDestinos = mapDestinos[diarias.id]?.listaDestinos?:[];

    valorTotalPago = listaDestinos.collect{it.valorTotal}.sum();
    
    def linha = [
      numeroOrgao: numeroOrgao,
      descricaoOrgao: descricaoOrgao,
      numeroUnidade: numeroUnidade,
      descricaoUnidade: descricaoUnidade,
      nomeCredor: nomeCredor,
      cpfCnpjCredor: cpfCnpjCredor,
      listaAssinaturas: listaAssinaturas,
      valorTotalPago: valorTotalPago,
      siaficIdentificacao: siaficIdentificacao,
      dataDiaria: dataDiaria,
      numeroDiaria: numeroDiaria,
      listaDestinos: listaDestinos,
      finalidade: finalidade,
      dataRegistro: dataDiaria //* @CON-117575: Criado apenas para utilização em assinaturas
    ]    
    
    if(ehCadastro){
      utilitarios.defineAssinatura(linha, ordemAssertividadeAssinatura)
    }
    
    fonte.inserirLinha(linha); 
  }
}

return fonte;