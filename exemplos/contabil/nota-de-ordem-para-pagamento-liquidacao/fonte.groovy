// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()
def debug = []

// criando esquema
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
  numeroEmpenho : Esquema.caracter,
  valorEmpenho : Esquema.numero,
  valorAnulacaoEmpenho : Esquema.numero,
  totalA : Esquema.numero,
  numeroLiquidacao : Esquema.caracter,
  numeroCadastroLiquidacao : Esquema.inteiro,
  dataLiquidacao : Esquema.data,
  valorLiquidacao : Esquema.numero,
  valorAnulacaoLiquidacao : Esquema.numero,
  valorLiquidacoesAnteriores : Esquema.numero,
  totalB : Esquema.numero,
  totalAB : Esquema.numero,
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
  especificacaoLiquidacao : Esquema.caracter,
  fonteRecursoEmpenho : Esquema.caracter,
  valorGeral : Esquema.numero,
  fundamentoLegal : Esquema.caracter,
  modalidadeLicitacao : Esquema.caracter,
  contrato : Esquema.caracter,
  numeroContrato : Esquema.caracter,
  numeroAnoContrato : Esquema.caracter,
  siaficIdentificacao : Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  totalRetencao : Esquema.numero ,
  itensRetencao : Esquema.caracter,
  itensVencimentos : Esquema.data,
  liquidoPagar : Esquema.numero
];

empenhoEspec = "";
vnTipoEspec = "";

// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
idsParametro = parametros.id.selecionados.valor;
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo; //parametros.entidade.valor?:nulo;
numerosLiquidacao = parametros.numerosLiquidacao?.selecionados?.valor?:nulo;
dataIni = parametros.dataIni?.valor?:nulo;
dataFim = parametros.dataFim?.valor?:nulo;
p_assinatura = parametros.assinatura?.valor?:nulo;

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

ehCadastro = true;
if(Integer.valueOf(idsParametro[0]) == 0){
  ehCadastro = false; // identifica se a nota é emitida a partir do cadastro ou não.
}
if(mostraLog){
  imprimir "PARAMETROS:"
  imprimir "idsParametro: $idsParametro"
  imprimir "exercicio: $exercicio";
  imprimir "entidade: $entidade";
  imprimir "numerosLiquidacao: $numerosLiquidacao";
  imprimir "dataIni: $dataIni";
  imprimir "dataFim: $dataFim";
  imprimir "assinatura: $p_assinatura";
  imprimir "ehCadastro: $ehCadastro"
}


if(ehCadastro == false){
  if(entidade == nulo || exercicio == nulo){
    if(numerosLiquidacao == nulo && (dataIni == nulo || dataFim == nulo)){
      suspender("Para emissão deste relatório deve ser informado o número de um ou mais pagamentos ou um intervalo de datas!");
    }
  }else{
    if(numerosLiquidacao == nulo && (dataIni == nulo || dataFim == nulo)){
      suspender("Para emissão deste relatório deve ser informado o número de um ou mais pagamentos ou um intervalo de datas!");
    }
  }
}


listaIdsLiquidacao = [];
listaIdsEmpenhos   = []; 

/*Tratando os Parametros recebidos do Relatório*/
if(entidade != nulo){
  entidade = Caracteres.esquerda(""+entidade,500)
  entidade = Caracteres.substituir(entidade,"]", "");
  entidade = Caracteres.substituir(entidade,"[", "");
}

if(mostraLog){
  imprimir "exercicio: $exercicio";
  imprimir "entidade: $entidade";
}

/*
CRIANDO A CHAMADA DE LIQUIDACOES
*/

fonteLiquidacao = Dados.contabilidade.v1.liquidacoesEmpenhos 
camposLiquidacoes  = "id,entidade.id,entidade.nome,exercicio.ano,valor,data,especificacao,numeroCadastro.numero,";
camposLiquidacoes += "empenho(id,valor,data,tipo,identificador,especificacao),empenho.numeroCadastro.numero,empenho.natureza(numero,descricao),";
camposLiquidacoes += "empenho.despesa.programa(numero,descricao),empenho.despesa.acao(numero,descricao),empenho.despesa.organograma(numero,descricao),";
camposLiquidacoes += "empenho.despesa.organograma.organogramaPai(numero,descricao),empenho.despesa.funcao(numero,descricao),empenho.despesa.subfuncao(numero,descricao),";
camposLiquidacoes += "empenho.recursoVinculo.recurso(numero,descricao,tipo), empenho.exercicio.ano,";
camposLiquidacoes += "empenho.credor(id,nome,tipo,inscricaoEstadual),empenho.credor.credorFisica.pessoaFisica(rg,cpf),empenho.credor.credorJuridica.pessoaJuridica.cnpj,";
camposLiquidacoes += "empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf),empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
camposLiquidacoes += "empenho.divida.credor(id,nome,tipo,inscricaoEstadual),empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj,"
camposLiquidacoes += "empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf),empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj,";
camposLiquidacoes += "empenho.processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),";
camposLiquidacoes += "empenho.processoAdministrativo.contrato(numeroContratacao,anoContratacao),";
camposLiquidacoes += "empenho.contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto),";
camposLiquidacoes += "empenho.despesa.loa.ppa.quadrienio.fim,empenho.despesa.loa.ppa.quadrienio.inicio";


if(ehCadastro){
  
  idsParametro = idsParametro.toString().replace("[","").replace("]","");
  criterioLiquidacoes = "id in ($idsParametro)"
  
}else{
  
  criterioLiquidacoes = "entidade.id in ($entidade)";
  if(numerosLiquidacao != nulo && exercicio != nulo){
    numerosLiquidacao = utilitarios.numeracaoDocumentosLotes(numerosLiquidacao);
    criterioLiquidacoes += " and exercicio.ano = $exercicio and $numerosLiquidacao"
  }else{
    dataIni = dataIni.formatar('yyyy-MM-dd');
    dataFim = dataFim.formatar('yyyy-MM-dd');
    criterioLiquidacoes += " and data >= $dataIni and data <= $dataFim"
  }
}

if(mostraLog){
  imprimir "criterioLiquidacoes: $criterioLiquidacoes"
}
imprimir "criterioLiquidacoes: $criterioLiquidacoes"

fonteLiquidacao = fonteLiquidacao.busca(campos: camposLiquidacoes,
                                        criterio: criterioLiquidacoes);
// pegando todos os ids de liquidações com base nos numeros informados no parâmetros numero da liquidação
percorrer(fonteLiquidacao){
  listaIdsLiquidacao << item.id;
  listaIdsEmpenhos   << item.empenho.id;
  
  empenhoEspec = item.empenho.especificacao;
  
  if(ehCadastro){
    entidade = item.entidade.id
    exercicio = item.exercicio.ano 
  }
}

imprimir "listaIdsLiquidacao : ${listaIdsLiquidacao}"
imprimir "ListaIdsEmpenhos : ${listaIdsEmpenhos}"

/*if(!listaIdsLiquidacao.isEmpty()){
idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
}
if(!listaIdsEmpenhos.isEmpty()){
idsEmpenhosGlobal   = ("" + listaIdsEmpenhos.unique()).substituir("[","").substituir("]",""); // ids de empenhos que serão utilizados em nosso relatório;
}*/

/*
FIM DA CRIAÇÃO;
*/

/*
CAMPOS PARA O RELATÓRIO
*/
// CAMPOS AUXILIARES 
idCredor = "";

// PRIMEIRO BLOCO DE INFORMAÇÕES
tipoEmpenho = "";
numeroOrgao = "";
descricaoOrgao   = "";
numeroUnidade    = "";
descricaoUnidade = "";
numeroFuncional  = "";
descricaoFuncional = "";
numeroProjAtiv     = "";
descricaoProjAtiv  = "";
numeroNaturezaDespesa    = "";
descricaoNaturezaDespesa = "";
numeroRecurso    = "";
descricaoRecurso = "";

// SEGUNDO BLOCO DE INFORMAÇÕES
numeroEmpenho = "";
valorEmpenho  = 0.0;
valorAnulacaoEmpenho = 0.0;
totalA = 0.0;

numeroLiquidacao = "";
numeroCadastroLiquidacao = 0;
dataLiquidacao   = Datas.data(exercicio,1,1);
valorLiquidacao  = 0.0;
valorAnulacaoLiquidacao    = 0.0;
valorLiquidacoesAnteriores = 0.0;
totalB = 0.0;

totalAB = 0.0;

// TERCEIRO BLOCO DE INFORMAÇÕES
nomeCredor     = "";
enderecoCredor = "";
cpfCnpjCredor  = "";
cidadeCredor   = "";
ufCredor       = "";
inscricaoEstadualCredor = "";
banco     = "";
agencia   = "";
conta     = "";
tipoConta = "";

telefone  = "";

// QUARTO BLOCO DE INFORMAÇÕES
especificacaoLiquidacao = "";
fonteRecursoEmpenho     = "";
valorGeral  = 0.0;

// QUINTO BLOCO DE INFORMAÇÕES
fundamentoLegal     = "";
modalidadeLicitacao = "";
contrato          = "";
numeroContrato    = "";
numeroAnoContrato = "";

/*
FIM
*/
totalAnulacao = 0.0;
mapaAnulacaoEmpenho    = [:];
mapaAnulacaoLiquidacao = [:];


/*
BUSCANDO DADOS DAS ANULAÇÕES
*/
if(!listaIdsEmpenhos.isEmpty()){
  imprimir "Entrou Empenhos";
  idsEmpenhosGlobal   = ("" + listaIdsEmpenhos.unique()).substituir("[","").substituir("]",""); // ids de empenhos que serão utilizados em nosso relatório;
  // ANULAÇÃO DE EMPENHO
  fonteAnulacaoEmpenho    = Dados.contabilidade.v1.anulacoes.empenhos;
  camposAnulacaoEmpenho   = "anulacao.valor,empenho.id";
  criterioAnulacaoEmpenho = "empenho.id in ($idsEmpenhosGlobal)"
  fonteAnulacaoEmpenho = fonteAnulacaoEmpenho.busca(campos:camposAnulacaoEmpenho,criterio:criterioAnulacaoEmpenho);
  // percorrendo a fonte de anulações
  percorrer(fonteAnulacaoEmpenho){ anulaEmpenhos -> 
    chave = [id: ""+anulaEmpenhos.empenho.id];
    if(mostraLog){
      //  imprimir "chave anulaEmpenhos: $chave"
      //  imprimir "valor anulaEmpenhos: $anulaEmpenhos.anulacao.valor"
    }
    se(mapaAnulacaoEmpenho[chave]){
      mapaAnulacaoEmpenho[chave] << [
        totalAnulacao : mapaAnulacaoEmpenho[chave].totalAnulacao + Numeros.arredonda(anulaEmpenhos.anulacao.valor,2)
        
      ]
    }senao{
      mapaAnulacaoEmpenho[chave] = [
        totalAnulacao : anulaEmpenhos.anulacao.valor
      ]
    }
  }
}

if(mostraLog){ /* imprimir totalAnulacao */}

if(!listaIdsLiquidacao.isEmpty()){
  imprimir "Entrou Liquidações";
  idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
  // ANULAÇÃO DE LIQUIDACAO
  fonteAnulacaoLiquidacao    = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos ;
  camposAnulacaoLiquidacao   = "anulacao.valor,liquidacao.id";
  criterioAnulacaoLiquidacao = "liquidacao.id in ($idsLiquidacaoGlobal)";
  
  fonteAnulacaoLiquidacao = fonteAnulacaoLiquidacao.busca(campos:camposAnulacaoLiquidacao,criterio:criterioAnulacaoLiquidacao);
  // percorrendo a fonte de anulações
  percorrer(fonteAnulacaoLiquidacao){ anulaLiquidacao -> 
    
    chave = [id: ""+anulaLiquidacao.liquidacao.id];
    
    se(mapaAnulacaoLiquidacao[chave]){
      mapaAnulacaoLiquidacao[chave] << [
        totalAnulacao : mapaAnulacaoLiquidacao[chave].totalAnulacao + Numeros.arredonda(anulaLiquidacao.anulacao.valor,2)
      ]
    }senao{
      mapaAnulacaoLiquidacao[chave] = [
        totalAnulacao : Numeros.arredonda(anulaLiquidacao.anulacao.valor,2)
      ]
    }
  }
}
/*
FIM DAS ANULAÇÕES
*/

/*
BUSCANDO RETENÇÕES
*/
if(!listaIdsLiquidacao.isEmpty()){
  imprimir "338";
  idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
  
  fonteRetencao    = Dados.contabilidade.v1.retencoes.liquidacoes;
  camposRetencao   = "retencaoVinculo.retencaoExercicio.retencao.descricao,retencaoVinculo.valor,liquidacao.id";
  criterioRetencao = "liquidacao.id in ($idsLiquidacaoGlobal)";
  fonteRetencao    = fonteRetencao.busca(campos:camposRetencao, criterio:criterioRetencao);
  mapaRetencaoLiquidacao = [:];
  relacaoDescontos       = "";
  valorRetido            = "";
  
  percorrer(fonteRetencao){ retencoes -> 
    imprimir "350";
    chave = [id: ""+retencoes.liquidacao.id];
    
    valorRetido = "" + Numeros.arredonda(retencoes.retencaoVinculo.valor, 2);
    
    relacaoDescontos = retencoes.retencaoVinculo.retencaoExercicio.retencao.descricao + " - R\$" + Caracteres.substituir(valorRetido, '.',',');
    
    se(mapaRetencaoLiquidacao[chave]){
      mapaRetencaoLiquidacao[chave] << [
        totalRetencao : mapaRetencaoLiquidacao[chave].totalRetencao + Numeros.arredonda(retencoes.retencaoVinculo.valor,2),
        itensRetencao : (mapaRetencaoLiquidacao[chave].itensRetencao + " , " + relacaoDescontos)
      ]
    }senao{
      mapaRetencaoLiquidacao[chave] = [
        totalRetencao : Numeros.arredonda(retencoes.retencaoVinculo.valor,2),
        itensRetencao : relacaoDescontos
      ]
    }
    relacaoDescontos = "";
  }
}

/*
FIM DA BUSCA DAS RETENÇÕES
*/
def mapaVencimentos    = [:];

if(!listaIdsLiquidacao.isEmpty()){
  imprimir "378"
  idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
  /* BUSCANDO VENCIMENTOS */
  fonteVencimentos     = Dados.contabilidade.v1.vencimentos;
  camposVencimentos    = "vencimento.data,liquidacao.id";
  criteriosVencimentos = "liquidacao.id in ($idsLiquidacaoGlobal)";
  
  if(mostraLog){ imprimir "criteriosVencimentos: $criteriosVencimentos" }
  
  fonteVencimentos   = fonteVencimentos.busca(campos:camposVencimentos, criterio:criteriosVencimentos);
  relacaoVencimentos = "";
  
  for(vencimentos in fonteVencimentos){ 
    chave = [id: ""+vencimentos.liquidacao.id];
    relacaoVencimentos = vencimentos.vencimento.data
    if(mapaVencimentos[chave]){
      //      mapaVencimentos[chave] << [ itensVencimentos : (mapaVencimentos[chave].itensVencimentos + " , " + relacaoVencimentos) ]
      mapaVencimentos[chave] = [ itensVencimentos : relacaoVencimentos ]
    }else{
      mapaVencimentos[chave] = [ itensVencimentos : relacaoVencimentos ]
      //   break ;
      continue;
    }
    relacaoVencimentos = "";
  }
}
/*
FIM DA BUSCA DOS VENCIMENTOS 
*/



/*
UTILIZANDO OS COMPONENTES PARA ACHAR A FORMATAÇÃO DOS CAMPOS
*/
imprimir "413"
fonteLiquidacao2 = Dados.contabilidade.v1.liquidacoesEmpenhos.busca(campos: camposLiquidacoes,
                                        criterio: criterioLiquidacoes);
exercicioAux = "";
// fazendo isso apenas para pegar o exercicio de uma liquidação, tento esse exercicio vamos conseguir utilizar os componentes de formatação;
percorrer(fonteLiquidacao2){l -> 
  imprimir "419"
  exercicioAux = l.exercicio.ano;
  parar();
}

se((""+exercicioAux).tamanho == 0){
  exercicioAux = Datas.ano(Datas.hoje());
}

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

/*
FIM DOS COMPONENTES
*/

/*
PERCORRENDO A FONTE DE DADOS PARA FORMAR O RELATÓRIO
*/
/*
{"key": "ADIANTAMENTO", "value": "ADT", "description": "Adiantamento"},
{"key": "CONVENIO", "value": "CVN", "description": "Convênio"},
{"key": "CREDOR", "value": "CRE", "description": "Credor"},
{"key": "DIARIA", "value": "DIA", "description": "Diária"},
{"key": "DIVIDA", "value": "DIV", "description": "Dívida"},
{"key": "PRECATORIO", "value": "PRC", "description": "Precatório"},
{"key": "PROCESSO", "value": "PAD", "description": "Processo Administrativo"},
{"key": "CONTRATO", "value": "CON", "description": "Contrato"}
*/
imprimir "456"
imprimir "criterioLiquidacoes: $criterioLiquidacoes"
fonteLiquidacao3 = Dados.contabilidade.v1.liquidacoesEmpenhos.busca(campos: camposLiquidacoes,
                                        criterio: criterioLiquidacoes);
percorrer(fonteLiquidacao3){ liquidacao -> 
  imprimir "459"
  //codigoAssinatura = nulo;
  assinaturaAux = nulo;
  // primeiro tentamos achar uma assinatura que atenda as condições abaixo
  percorrer(Dados.contabilidade.v1.assinatura.busca(campos:"grupoConfiguracaoAssinatura.descricao,grupoConfiguracaoAssinatura.id",criterio:"entidade.id = $entidade")){
    // tenta achar alguma configuração com descrição de notas
    se((item.grupoConfiguracaoAssinatura.descricao.expressao(~/Ord/).encontrouPadrao() == true || 
        item.grupoConfiguracaoAssinatura.descricao.expressao(~/ORD/).encontrouPadrao() == true)){
      assinaturaAux = item.grupoConfiguracaoAssinatura.id;
      imprimir assinaturaAux
    }
  }
  
  //imprimir "P_ASSINATURA >> " + assinaturaAux
  // buscar a assinatura de
  listaAssinaturas = [];
  se (p_assinatura != nulo){
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $p_assinatura and entidade.id = $entidade";
  }senao{
    se (assinaturaAux != nulo){
      criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $assinaturaAux and entidade.id = $entidade";
    }senao{
      criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0"
    }
  }
  
  
  imprimir "CRITERIO ASSINANTES >>> " + criteriosAssinantes;
  
  fonteAssinaturas = Dados.contabilidade.v1.assinatura;
  camposAssinatura = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
  ordenacaoAssinatura = "assinante.ordem asc"
  fonteAssinaturas = fonteAssinaturas.busca(campos:camposAssinatura,
                                            criterio: criteriosAssinantes,
                                            ordenacao: ordenacaoAssinatura);
  listaAssinaturas = [] 
  nome = "";
  cpf = "";
  funcao = "";
  complemento = "";
  
  percorrer(fonteAssinaturas){ assinatura ->         
    
    nome = assinatura.assinante.nome;
    cpf =  assinatura.assinante.cpfFormatado;
    funcao = assinatura.assinante.funcao;
    complemento =  assinatura.assinante.complemento;
    imprimir "NOME: $nome -> CPF: $cpf -> FUNCAO: $funcao -> COMPLEMENTO: $complemento";      	
    
    listaAssinaturas << [
      nome: assinatura.assinante.nome,
      cpf: assinatura.assinante.cpfFormatado,
      funcao: assinatura.assinante.funcao, 
      complemento: assinatura.assinante.complemento
    ];
    
  }
  
  imprimir listaAssinaturas
  
  /*
FIM DAS ASSINTURAS
*/
  
  nomeCredor = "";
  enderecoCredor = "";
  cpfCnpjCredor  = "";
  cidadeCredor  = "";
  ufCredor  = "";
  banco  = "";
  agencia  = "";
  conta  = "";
  tipoConta  = "";
  telefone  = "";
  inscricaoEstadualCredor  = "";
  
  
  
  // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
  idCredor = "";
  se(liquidacao.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
    idCredor   = liquidacao.empenho.credor.id;
    nomeCredor = liquidacao.empenho.credor.nome;
    se(liquidacao.empenho.credor.tipo == "FISICA"){ cpfCnpjCredor = liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}
  }senao{
    se(liquidacao.empenho.identificador in ["DIARIA"]){
      idCredor   = liquidacao.empenho.diaria.credor.id;
      nomeCredor = liquidacao.empenho.diaria.credor.nome;
      se(liquidacao.empenho.diaria.credor.tipo == "FISICA"){ cpfCnpjCredor = liquidacao.empenho.diaria.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}   
    }senao{
      se(liquidacao.empenho.identificador in ["PRECATORIO"]){
        idCredor   = liquidacao.empenho.precatorio.credor.id;
        nomeCredor = liquidacao.empenho.precatorio.credor.nome;
        se(liquidacao.empenho.precatorio.credor.tipo == "FISICA"){ cpfCnpjCredor = liquidacao.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = liquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}   
      }senao{
        se(liquidacao.empenho.identificador in ["DIVIDA"]){
          idCredor   = liquidacao.empenho.divida.credor.id;
          nomeCredor = liquidacao.empenho.divida.credor.nome;
          se(liquidacao.empenho.divida.credor.tipo == "FISICA"){ cpfCnpjCredor = liquidacao.empenho.divida.credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);}senao{ cpfCnpjCredor = liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}          
        }
      }
    }
  }
  
  if(mostraLog) {/* imprimir liquidacao */}
  // parar();
  
  // PRIMEIRO BLOCO DE INFORMAÇÕES
  tipoEmpenho = liquidacao.empenho.tipo;
  numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,liquidacao.empenho.despesa.organograma.organogramaPai.numero);
  descricaoOrgao = liquidacao.empenho.despesa.organograma.organogramaPai.descricao.maiusculo;
  numeroUnidade  = utilitarios.formatarCampo(marcaraOrganograma,liquidacao.empenho.despesa.organograma.numero);
  descricaoUnidade = liquidacao.empenho.despesa.organograma.descricao.maiusculo;
  numeroFuncional  =  liquidacao.empenho.despesa.funcao.numero + "."  + liquidacao.empenho.despesa.subfuncao.numero + "." + liquidacao.empenho.despesa.programa.numero;
  descricaoFuncional = liquidacao.empenho.despesa.programa.descricao;
  numeroProjAtiv     = liquidacao.empenho.despesa.acao.numero;
  descricaoProjAtiv  = liquidacao.empenho.despesa.acao.descricao.maiusculo;
  numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,liquidacao.empenho.natureza.numero);
  descricaoNaturezaDespesa = liquidacao.empenho.natureza.descricao.maiusculo;
  numeroRecurso    = utilitarios.formatarCampo(marcaraRecurso,liquidacao.empenho.recursoVinculo.recurso.numero);
  descricaoRecurso = liquidacao.empenho.recursoVinculo.recurso.descricao.maiusculo;
  
  vnTipoEspec = "L";
  especificacaoLiquidacao = "";
  especificacaoLiquidacao = liquidacao.especificacao;
  
  se (especificacaoLiquidacao == ""){
    especificacaoLiquidacao = liquidacao.empenho.especificacao;
    vnTipoEspec = "E";
  }
  
  // SEGUNDO BLOCO DE INFORMAÇÕES
  numeroEmpenho = (liquidacao.empenho.numeroCadastro.numero + "/" + liquidacao.empenho.exercicio.ano);
  valorEmpenho  = Numeros.arredonda(liquidacao.empenho.valor,2);
  chave = [id: ""+liquidacao.empenho.id]
  se(mapaAnulacaoEmpenho[chave]){
    valorAnulacaoEmpenho = mapaAnulacaoEmpenho[chave].totalAnulacao;  // acha os valores das anluações de empenho do mapa 
  }senao{
    valorAnulacaoEmpenho = 0.0;
  }
  
  
  numeroLiquidacao = (liquidacao.numeroCadastro.numero + "/" + liquidacao.exercicio.ano);
  numeroCadastroLiquidacao = liquidacao.numeroCadastro.numero;
  dataLiquidacao   = liquidacao.data;
  valorLiquidacoesAnteriores = 0.0;
  valorLiquidacao = Numeros.arredonda(liquidacao.valor,2);
  chave = [id: ""+liquidacao.id];
  se(mapaAnulacaoLiquidacao[chave]){
    valorAnulacaoLiquidacao = mapaAnulacaoLiquidacao[chave].totalAnulacao;// acha os valores das anluações de liquidacao do mapa 
  }senao{
    valorAnulacaoLiquidacao = 0.0;
  }
  
  
  
  // BUSCANDO O VALOR DAS LIQUIDACOES ANTERIORES
  
  fonteMovEmp = Dados.contabilidade.v1.movimentacaoContabilEmpenho
  camposMovEmp = "tipoRegistro, dataMovimentacao, valorLiquidadoBruto, valorLiquidadoAnulado, empenho.numeroCadastro.numero, empenho.data, empenho.id"
  criterioMovEmp = "exercicio.ano = $exercicio and entidade.id in ($entidade) and empenho.id = $liquidacao.empenho.id and dataMovimentacao < ${dataLiquidacao.formatar('yyyy-MM-dd')}"
  
  if(mostraLog){
    imprimir "camposMovEmp: $camposMovEmp"
    imprimir "criterioMovEmp: $criterioMovEmp"
  }
  
  dadosMovEmp = fonteMovEmp.busca(campos: camposMovEmp,
                                  criterio: criterioMovEmp);
  // pegando todos os ids de liquidações com base nos numeros informados no parâmetros numero da liquidação
  percorrer(dadosMovEmp){ dadosMovimentacao ->
    
    valorLiquidacoesAnteriores = valorLiquidacoesAnteriores + (dadosMovimentacao.valorLiquidadoBruto - dadosMovimentacao.valorLiquidadoAnulado)
    
    if(mostraLog){
      // imprimir "dadosMovimentacao: $dadosMovimentacao"
      imprimir "valorLiquidacoesAnteriores: $valorLiquidacoesAnteriores"
    }
    
  }
  // FIM DA BUSCA DAS LIQUIDAÇÔES ANTERIORES
  
  
  
  totalA  = (valorEmpenho - valorAnulacaoEmpenho);
  totalB  = ((valorLiquidacoesAnteriores + valorLiquidacao) - valorAnulacaoLiquidacao);
  totalAB = (totalA - totalB);
  
  // TERCEIRO BLOCO DE INFORMAÇÕES - ENDERECO DO CREDOR
  se((idCredor+"").tamanho > 0){
    fonteEndereco    = Dados.contabilidade.v1.enderecos;
    camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
    criterioEndereco = "credor.id = $idCredor"
    
    if(mostraLog){
      //imprimir camposEndereco;
      //imprimir criterioEndereco;
    }
    
    fonteEndereco = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco);
    percorrer(fonteEndereco){ enderecos ->
      enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
      cidadeCredor   = enderecos.municipio.nome;
      ufCredor       = enderecos.municipio.estado.uf;
      //enderecos.logradouro.cep;
      //enderecos.municipio.estado.nome;
      parar();
    } 
    
    
    fonteContaCredor    = Dados.contabilidade.v1.contasBancariasCredores;
    camposContaCredor   = "padrao,conta(numero,digito,tipo),conta.banco(numeroBanco,nome),conta.agencia(numeroAgencia,digitoAgencia,nome)"
    criterioContaCredor = "credor.id = $idCredor and padrao = true"
    
    if(mostraLog){
      //imprimir camposContaCredor;
      //imprimir criterioContaCredor;
    }
    
    fonteContaCredor = fonteContaCredor.busca(campos:camposContaCredor, criterio:criterioContaCredor);
    percorrer(fonteContaCredor){ contaCredor ->
      banco     = (contaCredor.conta.banco.numeroBanco + " - " + contaCredor.conta.banco.nome);
      agencia   = (contaCredor.conta.agencia.numeroAgencia + "-" + contaCredor.conta.agencia.digitoAgencia  + " - " + contaCredor.conta.agencia.nome);
      conta     = (contaCredor.conta.numero + "-" + contaCredor.conta.digito);
      tipoConta = contaCredor.conta.tipo;
      
      se(tipoConta == "CORRENTE") {
        tipoConta = "Corrente"
      } senao{
        se (tipoConta == "POUPANCA") {
          tipoConta = "Poupança"
        }senao{
          se (tipoConta == "SALARIO") {
            tipoConta = "Salário"
          }
        }
      }
      parar();
    } 
    
    fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
    camposTelefoneCredor   = "tipo,numero,principal,credor.id"
    criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"
    
    if(mostraLog){ imprimir "criterioTelefoneCredor: $criterioTelefoneCredor" }
    
    fonteTelefoneCredor = fonteTelefoneCredor.busca(campos:camposTelefoneCredor, criterio:criterioTelefoneCredor);
    mapaTelefones       = [:];
    relacaoTelefones    = "";
    
    percorrer(fonteTelefoneCredor){ telefoneCredor ->
      chave = [id: ""+telefoneCredor.credor.id];
      
      relacaoTelefones = telefoneCredor.numero;
      
      se(mapaTelefones[chave]){
        mapaTelefones[chave] = [ telefone : relacaoTelefones ]
      }senao{
        mapaTelefones[chave] = [ telefone : relacaoTelefones ]
        parar()
      }
      relacaoTelefones = "";
      
    }
    
    chave = [id: ""+idCredor];
    se(mapaTelefones[chave]){
      telefone = mapaTelefones[chave].telefone;
    } senao{
      telefone ="";
    }
    
    se (telefone != ""){
      telefone = utilitarios.formatacoesUtilitarias("TELEFONE",telefone) 
    }
    
  } // FIM TERCEIRO BLOCO DE INFORMACOES
  
  // QUARTO BLOCO DE INFORMAÇÕES
  //especificacaoLiquidacao = liquidacao.especificacao;
  
  se(liquidacao.empenho.recursoVinculo.recurso.tipo == "ORDINARIO"){
    fonteRecursoEmpenho = "Ordinário"
  }senao{
    fonteRecursoEmpenho = "Vinculado"
  }
  
  // DADOS DA RETENÇÃO
  chave = [id: ""+liquidacao.id];
  se(mapaRetencaoLiquidacao[chave]){
    totalRetencao = mapaRetencaoLiquidacao[chave].totalRetencao;
    itensRetencao = mapaRetencaoLiquidacao[chave].itensRetencao;
  }senao{
    totalRetencao = 0.0;
    itensRetencao = "";
  }
  
  valorGeral = (valorLiquidacao - valorAnulacaoLiquidacao)
  liquidoPagar = (valorLiquidacao - (totalRetencao + valorAnulacaoLiquidacao))
  
  // DADOS DO VENCIMENTO
  itensVencimentos = dataLiquidacao;
  chave = [id: ""+liquidacao.id];
  se(mapaVencimentos[chave]){
    itensVencimentos = mapaVencimentos[chave].itensVencimentos;
  }
  
  // DADOS DO CONTRATOS
  se(liquidacao.empenho.identificador != "CONTRATO"){
    contrato = liquidacao.empenho.processoAdministrativo.numeroContratacao + "/" + liquidacao.empenho.processoAdministrativo.anoContratacao;
    se(contrato == "0/0"){contrato = "";}
    modalidadeLicitacao = liquidacao.empenho.processoAdministrativo.modalidade;
    numeroContrato      = liquidacao.empenho.processoAdministrativo.numeroProcesso  + "/" + liquidacao.empenho.processoAdministrativo.anoProcesso;
    se(numeroContrato == "0/0"){numeroContrato = "";}
    
    numeroAnoContrato = liquidacao.empenho.processoAdministrativo.contrato.numeroContratacao  + "/" + liquidacao.empenho.processoAdministrativo.contrato.anoContratacao;
    se(numeroAnoContrato == "0/0"){numeroAnoContrato = "";}
    
    fundamentoLegal = "";
  }senao{
    contrato = "";
    se(contrato == "0/0"){contrato = "";}
    modalidadeLicitacao = "";
    numeroContrato      = "";
    numeroAnoContrato   = liquidacao.empenho.contrato.numeroContratacao + "/" + liquidacao.empenho.contrato.anoContratacao;
    fundamentoLegal     = "";     
  }
  
  se(vnTipoEspec == "L"){
    se(empenhoEspec == especificacaoLiquidacao) {
      especificacaoLiquidacao = empenhoEspec
    } senao {
      especificacaoLiquidacao = empenhoEspec + " - " + especificacaoLiquidacao;
    }
  }
  
  // inserindo linha dentro da fonte dinamica
  def lineReport = [
    tipoEmpenho : tipoEmpenho,
    numeroOrgao : numeroOrgao,
    descricaoOrgao : descricaoOrgao,
    numeroUnidade : numeroUnidade,
    descricaoUnidade : descricaoUnidade,
    numeroFuncional : numeroFuncional,
    descricaoFuncional : descricaoFuncional,
    numeroProjAtiv : numeroProjAtiv,
    descricaoProjAtiv : descricaoProjAtiv,
    numeroNaturezaDespesa : numeroNaturezaDespesa,
    descricaoNaturezaDespesa : descricaoNaturezaDespesa,
    numeroRecurso : numeroRecurso,
    descricaoRecurso : descricaoRecurso,
    numeroEmpenho : numeroEmpenho,
    valorEmpenho : valorEmpenho,
    valorAnulacaoEmpenho : valorAnulacaoEmpenho,
    totalA : totalA,
    numeroLiquidacao : numeroLiquidacao,
    numeroCadastroLiquidacao : numeroCadastroLiquidacao,
    dataLiquidacao : dataLiquidacao,
    valorLiquidacao : valorLiquidacao,
    valorAnulacaoLiquidacao : valorAnulacaoLiquidacao,
    valorLiquidacoesAnteriores : valorLiquidacoesAnteriores,
    totalB : totalB,
    totalAB : totalAB,
    nomeCredor : nomeCredor,
    enderecoCredor : enderecoCredor,
    cpfCnpjCredor : cpfCnpjCredor,
    cidadeCredor : cidadeCredor,
    ufCredor : ufCredor,
    banco :banco,
    agencia : agencia,
    conta : conta,
    tipoConta : tipoConta,
    telefone : telefone,
    inscricaoEstadualCredor : inscricaoEstadualCredor,
    especificacaoLiquidacao : especificacaoLiquidacao,
    fonteRecursoEmpenho : fonteRecursoEmpenho,
    valorGeral : valorGeral,
    fundamentoLegal : fundamentoLegal,
    modalidadeLicitacao : modalidadeLicitacao,
    contrato : contrato,
    numeroContrato : numeroContrato,
    numeroAnoContrato : numeroAnoContrato,
    listaAssinaturas : listaAssinaturas,
    totalRetencao : totalRetencao ,
    itensRetencao : itensRetencao,
    itensVencimentos : itensVencimentos,
    liquidoPagar : liquidoPagar,
    siaficIdentificacao : siaficIdentificacao
  ]
  
  imprimir "Linha Inserida: ${lineReport}"
  
  if(mostraLog){
    imprimir JSON.escrever(lineReport)
  }
  
  //   debug.add(lineReport)
  fonte.inserirLinha(lineReport) 
}

// imprimir JSON.escrever(debug)

// retornar fonte de dados
retornar fonte
