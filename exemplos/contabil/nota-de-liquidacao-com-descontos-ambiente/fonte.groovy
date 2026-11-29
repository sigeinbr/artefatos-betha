// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()
def debug = []

// criando esquema
def esquema = [
  tipoEmpenho: Esquema.caracter,
  numeroOrgao: Esquema.caracter,
  descricaoOrgao: Esquema.caracter,
  numeroUnidade: Esquema.caracter,
  descricaoUnidade: Esquema.caracter,
  numeroFuncional: Esquema.caracter,
  descricaoFuncional: Esquema.caracter,
  numeroProjAtiv: Esquema.caracter,
  descricaoProjAtiv: Esquema.caracter,
  numeroNaturezaDespesa: Esquema.caracter,
  descricaoNaturezaDespesa: Esquema.caracter,
  numeroRecurso: Esquema.caracter,
  descricaoRecurso: Esquema.caracter,
  numeroEmpenho: Esquema.caracter,
  valorEmpenho: Esquema.numero,
  valorAnulacaoEmpenho: Esquema.numero,
  totalA: Esquema.numero,
  numeroLiquidacao: Esquema.caracter,
  numeroCadastroLiquidacao: Esquema.inteiro,
  dataLiquidacao: Esquema.data,
  valorLiquidacao: Esquema.numero,
  valorAnulacaoLiquidacao: Esquema.numero,
  valorLiquidacoesAnteriores: Esquema.numero,
  totalB: Esquema.numero,
  totalAB: Esquema.numero,
  nomeCredor: Esquema.caracter,
  enderecoCredor: Esquema.caracter,
  cpfCnpjCredor: Esquema.caracter,
  cidadeCredor: Esquema.caracter,
  ufCredor: Esquema.caracter,
  banco: Esquema.caracter,
  agencia: Esquema.caracter,
  conta: Esquema.caracter,
  tipoConta: Esquema.caracter,
  telefone: Esquema.caracter,
  inscricaoEstadualCredor: Esquema.caracter,
  especificacaoLiquidacao: Esquema.caracter,
  fonteRecursoEmpenho: Esquema.caracter,
  valorGeral: Esquema.numero,
  fundamentoLegal: Esquema.caracter,
  modalidadeLicitacao: Esquema.caracter,
  contrato: Esquema.caracter,
  numeroContrato: Esquema.caracter,
  numeroAnoContrato: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  totalRetencao: Esquema.numero ,
  itensRetencao: Esquema.caracter,
  itensVencimentos: Esquema.data,
  liquidoPagar: Esquema.numero
];


// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
idsParametro = parametros.id.selecionados.valor;
exercicio = parametros.p_exercicio?.valor?:nulo;
entidade  = parametros.p_entidade?.valor?:nulo; //parametros.entidade.valor?:nulo;
numerosLiquidacao = parametros.numerosLiquidacao?.selecionados?.valor?:nulo;
dataIni = null;
dataFim = null;
p_assinatura = parametros.p_assinatura?.valor?:nulo;

ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = []   
def p_assinatura_fonte = null 

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = true;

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
      suspender("Para emissão deste relatório devem ser informados Entidade, Exercício, o número de um ou mais pagamentos ou um intervalo de datas!");
    }
  }else{
    if(numerosLiquidacao == nulo && (dataIni == nulo || dataFim == nulo)){
      suspender("Para emissão deste relatório devem ser informados Entidade, Exercício, o número de um ou mais pagamentos ou um intervalo de datas!");
    }
  }
}


listaIdsLiquidacao = [];
listaIdsEmpenhos   = [];
mapLiquidacoesAnteriores = [:];

/*Tratando os Parametros recebidos do Relatório*/
if(entidade != nulo){
  entidade = Caracteres.esquerda(""+entidade,500)
  entidade = Caracteres.substituir(entidade,"]", "");
  entidade = Caracteres.substituir(entidade,"[", "");
}


// CRIANDO A CHAMADA DE LIQUIDACOES
fonteLiquidacao = Dados.contabilidade.v1.liquidacoesEmpenhos;
camposLiquidacoes  = "id,entidade.id,entidade.nome,exercicio.ano,valor,data,especificacao,numeroCadastro.numero,empenho.id,subempenho.id,subempenho.contaBancariaCredor.id.contaId,subempenho.contaBancariaCredor.id.credorId";
/*
camposLiquidacoes += "empenho(id,valor,data,tipo,identificador,especificacao),empenho.numeroCadastro.numero,empenho.natureza(numero,descricao),";
camposLiquidacoes += "empenho.despesa.programa(numero,descricao),empenho.despesa.acao(numero,descricao),empenho.despesa.organograma(numero,descricao),";
camposLiquidacoes += "empenho.despesa.organograma.organogramaPai(numero,descricao),empenho.despesa.funcao(numero,descricao),empenho.despesa.subfuncao(numero,descricao),";
camposLiquidacoes += "empenho.recursoVinculo.recurso(superavitFinanceiro,numero,descricao,tipo), empenho.exercicio.ano,";
camposLiquidacoes += "empenho.recursoVinculoDetalhamento.recurso(numero, superavitFinanceiro, descricao, tipo),";
camposLiquidacoes += "empenho.credor(id,nome,tipo,inscricaoEstadual),empenho.credor.credorFisica.pessoaFisica(rg,cpf),empenho.credor.credorJuridica.pessoaJuridica.cnpj,";
camposLiquidacoes += "empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf),empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
camposLiquidacoes += "empenho.divida.credor(id,nome,tipo,inscricaoEstadual),empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj,"
camposLiquidacoes += "empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf),empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj,";
camposLiquidacoes += "empenho.processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),";
camposLiquidacoes += "empenho.processoAdministrativo.contrato(numeroContratacao,anoContratacao),";
camposLiquidacoes += "empenho.contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto),";
camposLiquidacoes += "empenho.despesa.loa.ppa.quadrienio.fim,empenho.despesa.loa.ppa.quadrienio.inicio,";
camposLiquidacoes += "empenho.contaBancariaCredor.id.contaId, empenho.contaBancariaCredor.padrao, empenho.contaBancariaCredor.conta(numero,digito,tipo), empenho.contaBancariaCredor.conta.banco(nome,numeroBanco), empenho.contaBancariaCredor.conta.agencia(numeroAgencia,digitoAgencia,nome)"
*/

if(ehCadastro){
  idsParametro = idsParametro.toString().replace("[","").replace("]","");
  criterioLiquidacoes = "empenho.id in ($idsParametro)"
}else{
  criterioLiquidacoes = "entidade.id in (${entidade?:contextoExecucao.idEntidade})";
  if(numerosLiquidacao != nulo && exercicio != nulo){
    numerosLiquidacao = utilitarios.numeracaoDocumentosLotes(numerosLiquidacao);
    criterioLiquidacoes += " and exercicio.ano = $exercicio and $numerosLiquidacao"
  }else{
    if(exercicio == nulo) { exercicio = Integer.valueOf(dataFim.formatar('yyyy')); }
    dataIni = dataIni.formatar('yyyy-MM-dd');
    dataFim = dataFim.formatar('yyyy-MM-dd');
    criterioLiquidacoes += " and data >= $dataIni and data <= $dataFim"
  }
}


fonteLiquidacao = fonteLiquidacao.busca(campos: camposLiquidacoes,
                                        criterio: criterioLiquidacoes,
                                        ordenacao: "numeroCadastro.numero asc");

// pegando todos os ids de liquidações com base nos numeros informados no parâmetros numero da liquidação
listaIdsSubempenhos = []; // CON-134633 - Lista de IDs de subempenhos
idsContaSubempenho = []; // CON-134633 - Lista de IDs de contas bancárias dos subempenhos

percorrer(fonteLiquidacao){
  
  listaIdsLiquidacao << item.id;
  listaIdsEmpenhos   << item.empenho.id;
  
  // CON-134633 - Coletar IDs de subempenhos e suas contas bancárias se existirem
  if(item.subempenho?.id){
    listaIdsSubempenhos << item.subempenho.id;
    if(item.subempenho?.contaBancariaCredor?.id?.contaId){
      idsContaSubempenho << [contaId: item.subempenho.contaBancariaCredor.id.contaId, credorId: item.subempenho.contaBancariaCredor.id.credorId];
    }
  }
  
  if(ehCadastro){
    entidade = item.entidade.id
    exercicio = item.exercicio.ano 
  }
  
}

//CON-102548 - Buscar dados em fontes cadastrais especificas. Anteriormente buscava tudo em 'liquidações' e causava lentidão.
mapEmpenhos = [:];
mapDespesas = [:];
mapCredores = [:];
mapContasCredor = [:];
mapRecursosVinculos = [:];

idsDespesas = [];
idsCredores = [];
idsContaCredor = [];
idsRecursosVinculos = [];

fonteEmpenhos = Dados.contabilidade.v1.empenhos;
camposEmpenhos = "id, valor, data, tipo, identificador, especificacao, numeroCadastro(numero), exercicio(ano),";
camposEmpenhos += "natureza(numero, descricao),"
camposEmpenhos += "despesa(id), credor(id), recursoVinculo(id), recursoVinculoDetalhamento(id), precatorio(id, credor(id)), divida(id, credor(id)), diaria(id, credor(id)), processoAdministrativo(id), contrato(id), contaBancariaCredor(id(credorId, contaId)),"
camposEmpenhos += "processoAdministrativo(id,processoId,numeroProcesso,anoProcesso,formaContratacao,numeroContratacao,numeroChamadaPublicaContratacao,anoContratacao,tipoContratacao,modalidade),";
camposEmpenhos += "processoAdministrativo.contrato(numeroContratacao,anoContratacao),";
camposEmpenhos += "contrato(id,contratacaoId,numeroContratacao,anoContratacao,codigoObra,descricaoObra,idTipoObjeto,tipoObjeto,descricaoTipoObjeto)";
for(ids in listaIdsEmpenhos.unique().collate(50)) {
  dadosEmpenhos = fonteEmpenhos.busca(campos: camposEmpenhos, criterio: "id in (${ids.join(',')})");
  mapEmpenhos.putAll(dadosEmpenhos.groupBy{it.id});
  idsDespesas.addAll(dadosEmpenhos*.despesa*.id);
  idsRecursosVinculos.addAll(dadosEmpenhos*.recursoVinculo*.id);
  idsRecursosVinculos.addAll(dadosEmpenhos*.recursoVinculoDetalhamento*.id);
  idsCredores.addAll(dadosEmpenhos*.credor*.id);
  idsCredores.addAll(dadosEmpenhos*.precatorio*.credor*.id);
  idsCredores.addAll(dadosEmpenhos*.divida*.credor*.id);
  idsCredores.addAll(dadosEmpenhos*.diaria*.credor*.id);
  idsContaCredor.addAll(dadosEmpenhos*.contaBancariaCredor*.id)
}

// CON-134633 - Adicionar contas bancárias dos subempenhos coletadas anteriormente
idsContaCredor.addAll(idsContaSubempenho);

fonteDespesaOrcamentaria = Dados.contabilidade.v1.despesaOrcamentaria;
camposDespesaOrcamentaria = "id, programa(descricao, numero), acao(numero, descricao), organograma(numero, descricao, organogramaPai(numero, descricao)), funcao(numero, descricao), subfuncao(numero, descricao), loa(ppa(quadrienio(fim, inicio)))";
for(ids in idsDespesas.unique().collate(50)) {
  dadosDespesaOrcamentaria = fonteDespesaOrcamentaria.busca(criterio: "id in (${ids.join(',')})",campos: camposDespesaOrcamentaria);
  mapDespesas.putAll(dadosDespesaOrcamentaria.groupBy{it.id})
}

fonteRecursoVinculo = Dados.contabilidade.v1.recursoVinculo;
camposRecursosVinculos = "recurso(superavitFinanceiro, numero, descricao, tipo)";
for(ids in idsRecursosVinculos.unique().collate(50)) {
  dadosRecursoVinculo = fonteRecursoVinculo.busca(criterio: "id in (${ids.join(',')})",campos: camposRecursosVinculos);
  mapRecursosVinculos.putAll(dadosRecursoVinculo.groupBy{it.id});
}

fonteCredores = Dados.contabilidade.v1.credores;
camposCredores = "id, nome, tipo, inscricaoEstadual, credorFisica(pessoaFisica(rg, cpf)), credorJuridica(pessoaJuridica(cnpj))";
for(ids in idsCredores.unique().collate(50)) {
  dadosCredores = fonteCredores.busca(criterio: "id in (${ids.join(',')})",campos: camposCredores);
  mapCredores.putAll(dadosCredores.groupBy{it.id})
}

fonteContasBancariasCredores = Dados.contabilidade.v1.contasBancariasCredores;
camposContasCredores = "id(contaId, credorId), padrao, conta(numero, digito, tipo, banco(nome, numeroBanco), agencia(numeroAgencia, digitoAgencia, nome))";
for(ids in idsContaCredor.unique().collate(50)) {
  dadosContasBancariasCredores = fonteContasBancariasCredores.busca(criterio: "id.credorId in (${(ids*.credorId).join(',')}) and id.contaId in (${(ids*.contaId).join(',')})", campos: camposContasCredores);
  mapContasCredor.putAll(dadosContasBancariasCredores.groupBy{it.id.contaId});
}


//CAMPOS PARA O RELATÓRIO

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
try{
  dataLiquidacao   = Datas.data(exercicio,1,1);
}catch(ee){
  dataLiquidacao   = Datas.data(Datas.hoje().ano,1,1);
}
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
  
  idsEmpenhosGlobal   = ("" + listaIdsEmpenhos.unique()).substituir("[","").substituir("]",""); // ids de empenhos que serão utilizados em nosso relatório;
  // ANULAÇÃO DE EMPENHO
  fonteAnulacaoEmpenho    = Dados.contabilidade.v1.anulacoes.empenhos;
  camposAnulacaoEmpenho   = "anulacao.valor,empenho.id";
  criterioAnulacaoEmpenho = "empenho.id in ($idsEmpenhosGlobal) and estadoCadastro.pronto = true"
  fonteAnulacaoEmpenho = fonteAnulacaoEmpenho.busca(campos: camposAnulacaoEmpenho, criterio: criterioAnulacaoEmpenho);
  
  // percorrendo a fonte de anulações
  percorrer(fonteAnulacaoEmpenho){ anulaEmpenhos ->
    
    chave = [id: ""+anulaEmpenhos.empenho.id];
    se(mapaAnulacaoEmpenho[chave]){
      mapaAnulacaoEmpenho[chave] << [
        totalAnulacao: mapaAnulacaoEmpenho[chave].totalAnulacao + Numeros.arredonda(anulaEmpenhos.anulacao.valor,2)
      ]
    }senao{
      mapaAnulacaoEmpenho[chave] = [
        totalAnulacao: anulaEmpenhos.anulacao.valor
      ]
    }
    
  }
  
}


if(!listaIdsLiquidacao.isEmpty()){
  
  // ANULAÇÃO DE LIQUIDACAO
  fonteAnulacaoLiquidacao    = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos ;
  camposAnulacaoLiquidacao   = "anulacao.valor,liquidacao.id,liquidacao.empenho.id";
  criterioAnulacaoLiquidacao = "liquidacao.empenho.id in (${listaIdsEmpenhos.join(',')})";
  
  fonteAnulacaoLiquidacao = fonteAnulacaoLiquidacao.busca(campos: camposAnulacaoLiquidacao, criterio: criterioAnulacaoLiquidacao);
  
  // percorrendo a fonte de anulações
  percorrer(fonteAnulacaoLiquidacao){ anulaLiquidacao ->
    
    chave = [ idEmpenho: anulaLiquidacao.liquidacao.empenho.id, idLiquidacao: anulaLiquidacao.liquidacao.id ];
    se(mapaAnulacaoLiquidacao[chave]){
      mapaAnulacaoLiquidacao[chave] << [
        totalAnulacao: mapaAnulacaoLiquidacao[chave].totalAnulacao + Numeros.arredonda(anulaLiquidacao.anulacao.valor,2)
      ]
    }senao{
      mapaAnulacaoLiquidacao[chave] = [
        totalAnulacao: Numeros.arredonda(anulaLiquidacao.anulacao.valor,2)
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
  
  idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
  
  fonteRetencao    = Dados.contabilidade.v1.retencoes.liquidacoes;
  camposRetencao   = "retencaoVinculo.retencaoExercicio.retencao.descricao,retencaoVinculo.valor,liquidacao.id";
  criterioRetencao = "liquidacao.id in ($idsLiquidacaoGlobal)";
  fonteRetencao    = fonteRetencao.busca(campos: camposRetencao, criterio: criterioRetencao);
  mapaRetencaoLiquidacao = [:];
  relacaoDescontos       = "";
  valorRetido            = "";
  
  percorrer(fonteRetencao){ retencoes ->
    
    chave = [id: ""+retencoes.liquidacao.id];
    valorRetido = "" + Numeros.arredonda(retencoes.retencaoVinculo.valor, 2);
    relacaoDescontos = retencoes.retencaoVinculo.retencaoExercicio.retencao.descricao + " - R\$" + Caracteres.substituir(valorRetido, '.',',');
    se(mapaRetencaoLiquidacao[chave]){
      mapaRetencaoLiquidacao[chave] << [
        totalRetencao: mapaRetencaoLiquidacao[chave].totalRetencao + Numeros.arredonda(retencoes.retencaoVinculo.valor,2),
        itensRetencao: (mapaRetencaoLiquidacao[chave].itensRetencao + " , " + relacaoDescontos)
      ]
    }senao{
      mapaRetencaoLiquidacao[chave] = [
        totalRetencao: Numeros.arredonda(retencoes.retencaoVinculo.valor,2),
        itensRetencao: relacaoDescontos
      ]
    }
    relacaoDescontos = "";
    
  }
  
}

/*
BUSCANDO RETENÇÕES EM ANULACOES DE LIQUIDAÇÕES 
*/
if(!listaIdsLiquidacao.isEmpty()){
  
  idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
  fonteLiquidacoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
  
  filtroLiquidacoes = "anulacao.liquidacao.id in ($idsLiquidacaoGlobal)"
  camposAnulacaoRetencao = "retencaoVinculo(retencaoExercicio(retencao(descricao)), valor), anulacao(liquidacao(id), id)"
  dadosLiquidacoes = fonteLiquidacoes.busca(criterio: filtroLiquidacoes,campos: camposAnulacaoRetencao)
  mapaAnulacaoRetencaoLiquidacao = [:];
  relacaoDescontos       = "";
  valoranulado           = "";
  
  percorrer (dadosLiquidacoes) { anulacoesRetencoes ->
    chave = [id: ""+anulacoesRetencoes.anulacao.liquidacao.id];
    valoranulado = "" + Numeros.arredonda(anulacoesRetencoes.retencaoVinculo.valor, 2);
    relacaoDescontos = anulacoesRetencoes.retencaoVinculo.retencaoExercicio.retencao.descricao + " - R\$" + Caracteres.substituir(valoranulado, '.',',');
    
    se(mapaAnulacaoRetencaoLiquidacao[chave]){
      mapaAnulacaoRetencaoLiquidacao[chave] << [
        totalAnulacaoRetencao: mapaAnulacaoRetencaoLiquidacao[chave].totalAnulacaoRetencao + Numeros.arredonda(anulacoesRetencoes.retencaoVinculo.valor,2),
        itensAnulacaoRetencao: (mapaAnulacaoRetencaoLiquidacao[chave].itensAnulacaoRetencao + " , " + relacaoDescontos)
      ]
    }senao{
      mapaAnulacaoRetencaoLiquidacao[chave] = [
        totalAnulacaoRetencao: Numeros.arredonda(anulacoesRetencoes.retencaoVinculo.valor,2),
        itensAnulacaoRetencao: relacaoDescontos
      ]
    }
    
  }
}
/*
FIM DA BUSCA DAS RETENÇÕES
*/

def mapaVencimentos    = [:];

if(!listaIdsLiquidacao.isEmpty()){
  
  idsLiquidacaoGlobal = ("" + listaIdsLiquidacao).substituir("[","").substituir("]",""); // ids de liquidações que serão utilizados em nosso relatório;
  /* BUSCANDO VENCIMENTOS */
  fonteVencimentos     = Dados.contabilidade.v1.vencimentos;
  camposVencimentos    = "vencimento.data,liquidacao.id";
  criteriosVencimentos = "liquidacao.id in ($idsLiquidacaoGlobal)";
  
  fonteVencimentos   = fonteVencimentos.busca(campos: camposVencimentos, criterio: criteriosVencimentos);
  relacaoVencimentos = "";
  
  for(vencimentos in fonteVencimentos){
    
    chave = [id: ""+vencimentos.liquidacao.id];
    relacaoVencimentos = vencimentos.vencimento.data
    if(mapaVencimentos[chave]){
      mapaVencimentos[chave] = [ itensVencimentos: relacaoVencimentos ]
    }else{
      mapaVencimentos[chave] = [ itensVencimentos: relacaoVencimentos ]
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
exercicioAux = "";
// fazendo isso apenas para pegar o exercicio de uma liquidação, tento esse exercicio vamos conseguir utilizar os componentes de formatação;
percorrer(fonteLiquidacao){ l ->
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

for(i in listaIdsEmpenhos.collate(100)){
  
  //Busca todas as liquidações do empenho p/ calcular o valor das liquidações anteriores
  fonteLiquidacoesEmpenho = Dados.contabilidade.v1.liquidacoesEmpenhos.busca( campos: camposLiquidacoes,
                                                                             criterio: "estadoCadastro.prontoOuEmConversao = true and empenho.id in (${i.join(',')})",
                                                                             ordenacao: "numeroCadastro.numero asc");
  
  percorrer(fonteLiquidacoesEmpenho){
    
    chaveAnulacao = [ idEmpenho: item.empenho.id, idLiquidacao: item.id ];
    if(mapaAnulacaoLiquidacao[chaveAnulacao]){
      valorAnulacaoLiquidacao = mapaAnulacaoLiquidacao[chaveAnulacao].totalAnulacao;
    }else{
      valorAnulacaoLiquidacao = 0.0;
    }
    
    chave = [ idEmpenho: item.empenho.id, numeroLiquidacao: item.numeroCadastro.numero, dataLiquidacao: item.data ]
    mapLiquidacoesAnteriores[chave] = [
      valorLiquidacao: (item.valor - valorAnulacaoLiquidacao)
    ]
    
  }
  
}

dados = []
percorrer(fonteLiquidacao){ liquidacao -> 
  empenho = mapEmpenhos[liquidacao.empenho.id][0] ?: [];
    despesa = mapDespesas[empenho.despesa.id][0] ?: [];
      
      /* ASSINATURA */
      criterioRegex = ['DESC','LIQ','NOTA']
  listaAssinaturas = [] 
  listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                                               ehCadastro, 
                                               ordemAcertividadeAssinatura,
                                               criterioRegex,
                                               true)			
  
  nomeCredor = "";
  enderecoCredor = "";
  cpfCnpjCredor = "";
  cidadeCredor = "";
  ufCredor = "";
  banco = "";
  agencia = "";
  conta = "";
  tipoConta = "";
  telefone = "";
  inscricaoEstadualCredor = "";
  
  
  // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
  idCredor = "";
  credor = mapCredores[empenho.credor.id][0] ?: [];
    credorDiaria = empenho.diaria?.credor?.id ? mapCredores[empenho.diaria.credor.id][0] ?: [] : [];
  credorPrecatorio = empenho.precatorio?.credor?.id ? mapCredores[empenho.precatorio.credor.id][0] ?: [] : [];
  credorDivida = empenho.divida?.credor?.id ? mapCredores[empenho.divida.credor.id][0] ?: [] : [];
  
  se(empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA", "DIARIA"]){
    idCredor   = credor.id;
    nomeCredor = credor.nome;
    se(credor.tipo == "FISICA"){ cpfCnpjCredor = credor.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = credor.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}
  }senao{
    se(empenho.identificador in ["PRECATORIO"]){
      idCredor   = credorPrecatorio.id;
      nomeCredor = credorPrecatorio.nome;
      se(credorPrecatorio.tipo == "FISICA"){ cpfCnpjCredor = credorPrecatorio.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); }senao{ cpfCnpjCredor = credorPrecatorio.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}   
    }senao{
      se(empenho.identificador in ["DIVIDA"]){
        idCredor   = credorDivida.id;
        nomeCredor = credorDivida.nome;
        se(credorDivida.tipo == "FISICA"){ cpfCnpjCredor = credorDivida.credorFisica.pessoaFisica.cpf; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);}senao{ cpfCnpjCredor = credorDivida.credorJuridica.pessoaJuridica.cnpj; cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);}          
      }
    }
  }
  
  // PRIMEIRO BLOCO DE INFORMAÇÕES
  idEmpenho = empenho.id;
  tipoEmpenho = empenho.tipo;
  numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,despesa.organograma.organogramaPai.numero);
  descricaoOrgao = despesa.organograma.organogramaPai.descricao.maiusculo;
  numeroUnidade  = utilitarios.formatarCampo(marcaraOrganograma,despesa.organograma.numero);
  descricaoUnidade = despesa.organograma.descricao.maiusculo;
  numeroFuncional  =  despesa.funcao.numero + "."  + despesa.subfuncao.numero + "." + despesa.programa.numero;
  descricaoFuncional = despesa.programa.descricao;
  numeroProjAtiv     = despesa.acao.numero;
  descricaoProjAtiv  = despesa.acao.descricao.maiusculo;
  numeroNaturezaDespesa    = utilitarios.formatarCampo(marcaraNaturezaDespesa,empenho.natureza.numero);
  descricaoNaturezaDespesa = empenho.natureza.descricao.maiusculo;    
  numeroRecurso   = ((empenho.recursoVinculoDetalhamento?.id ? mapRecursosVinculos[empenho.recursoVinculoDetalhamento.id][0] : [])?.recurso?.numero?utilitarios.formatarCampo(marcaraRecurso,mapRecursosVinculos[empenho.recursoVinculoDetalhamento.id][0].recurso.numero):utilitarios.formatarCampo(marcaraRecurso,mapRecursosVinculos[empenho.recursoVinculo.id][0].recurso.numero));
  recursoExecutadoSuperavit = ((empenho.recursoVinculoDetalhamento?.id ? mapRecursosVinculos[empenho.recursoVinculoDetalhamento.id][0] : [])?.recurso?.superavitFinanceiro?: mapRecursosVinculos[empenho.recursoVinculo.id][0].recurso.superavitFinanceiro);
  descricaoRecurso = ((recursoExecutadoSuperavit == true ? "(SF) - " : "" ) + ((empenho.recursoVinculoDetalhamento?.id ? mapRecursosVinculos[empenho.recursoVinculoDetalhamento.id][0] : [])?.recurso?.descricao?.maiusculo?: mapRecursosVinculos[empenho.recursoVinculo.id][0].recurso.descricao.maiusculo));
  
  especificacaoLiquidacao = "";
  especificacaoLiquidacao = liquidacao.especificacao;
  
  se(especificacaoLiquidacao == ""){
    especificacaoLiquidacao = empenho.especificacao;
  }
  
  // SEGUNDO BLOCO DE INFORMAÇÕES
  numeroEmpenho = (empenho.numeroCadastro.numero + "/" + empenho.exercicio.ano);
  valorEmpenho  = Numeros.arredonda(empenho.valor,2);
  chave = [id: ""+empenho.id]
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
  chave = [idEmpenho: empenho.id, idLiquidacao: liquidacao.id];
  se(mapaAnulacaoLiquidacao[chave]){
    valorAnulacaoLiquidacao = mapaAnulacaoLiquidacao[chave].totalAnulacao;// acha os valores das anluações de liquidacao do mapa 
  }senao{
    valorAnulacaoLiquidacao = 0.0;
  }
  
  // BUSCANDO O VALOR DAS LIQUIDACOES ANTERIORES
  valorLiquidacoesAnteriores = (mapLiquidacoesAnteriores.findAll{ it.key.idEmpenho == empenho.id && (it.key.dataLiquidacao < liquidacao.data || (it.key.dataLiquidacao == liquidacao.data && it.key.numeroLiquidacao < liquidacao.numeroCadastro.numero)) }.collect{it.value.valorLiquidacao}.sum())?:0.0;
  // FIM DA BUSCA DAS LIQUIDAÇÔES ANTERIORES
  
  fonteComplementosEmpenhos = Dados.contabilidade.v1.complementosEmpenhos;
  filtroComplementosEmpenhos = "empenho.id = $empenho.id"
  
  vlComplemento = 0.0
  dadosComplementosEmpenhos = fonteComplementosEmpenhos.busca(criterio: filtroComplementosEmpenhos, campos: "valor").each{ itemComplementosEmpenhos ->
    vlComplemento += itemComplementosEmpenhos.valor
  }
  
  valorEmpenho += vlComplemento
  
  totalA  = (valorEmpenho - valorAnulacaoEmpenho);
  totalB  = ((valorLiquidacoesAnteriores + valorLiquidacao) - valorAnulacaoLiquidacao);
  totalAB = (totalA - totalB);
  
  // TERCEIRO BLOCO DE INFORMAÇÕES - ENDERECO DO CREDOR
  se((idCredor+"").tamanho > 0){
    
    fonteEndereco    = Dados.contabilidade.v1.enderecos;
    camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
    criterioEndereco = "credor.id = $idCredor"
    
    fonteEndereco = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco);
    percorrer(fonteEndereco){ enderecos ->
      enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
      cidadeCredor   = enderecos.municipio.nome;
      ufCredor       = enderecos.municipio.estado.uf;
      parar();
    } 
    
    // CON-134633 - Verificar se existe subempenho com conta bancária específica
    // Prioridade: 1º Subempenho, 2º Empenho, 3º Conta Padrão do Credor
    isContaSubempenho = liquidacao?.subempenho?.contaBancariaCredor?.id?.contaId?true:false
    isContaEmpenho = empenho?.contaBancariaCredor?.id?.contaId?true:false
    
    se(isContaSubempenho) {
        // Busca conta bancária do SUBEMPENHO
        dadosConta = mapContasCredor[liquidacao.subempenho.contaBancariaCredor.id.contaId][0] ?: [];
        
        banco = (dadosConta.conta.banco.numeroBanco + " - " + dadosConta.conta.banco.nome);
        agencia = (dadosConta.conta.agencia.numeroAgencia + "-" + dadosConta.conta.agencia.digitoAgencia  + " - " + dadosConta.conta.agencia.nome);
        conta = (dadosConta.conta.numero + "-" + dadosConta.conta.digito);
        tipoConta = dadosConta.conta.tipo;
        se(tipoConta == "CORRENTE") {
            tipoConta = "Corrente"
        } senao{
            se(tipoConta == "POUPANCA") {
                tipoConta = "Poupança"
            }senao{
                se(tipoConta == "SALARIO") {
                    tipoConta = "Salário"
                }
            }
        }
        
    }senao{
        se(isContaEmpenho) {
            // Busca conta bancária do EMPENHO (comportamento original)
            dadosConta = mapContasCredor[empenho.contaBancariaCredor.id.contaId][0] ?: [];
            
            banco = (dadosConta.conta.banco.numeroBanco + " - " + dadosConta.conta.banco.nome);
            agencia = (dadosConta.conta.agencia.numeroAgencia + "-" + dadosConta.conta.agencia.digitoAgencia  + " - " + dadosConta.conta.agencia.nome);
            conta = (dadosConta.conta.numero + "-" + dadosConta.conta.digito);
            tipoConta = dadosConta.conta.tipo;
            se(tipoConta == "CORRENTE") {
                tipoConta = "Corrente"
            } senao{
                se(tipoConta == "POUPANCA") {
                    tipoConta = "Poupança"
                }senao{
                    se(tipoConta == "SALARIO") {
                        tipoConta = "Salário"
                    }
                }
            }

        }senao{
      
      fonteContaCredor    = Dados.contabilidade.v1.contasBancariasCredores;
      camposContaCredor   = "padrao,conta(numero,digito,tipo),conta.banco(numeroBanco,nome),conta.agencia(numeroAgencia,digitoAgencia,nome)"
      criterioContaCredor = "credor.id = $idCredor and padrao = true"
      
      fonteContaCredor = fonteContaCredor.busca(campos: camposContaCredor, criterio: criterioContaCredor);
      
      percorrer(fonteContaCredor){ contaCredor ->
        
        banco = (contaCredor.conta.banco.numeroBanco + " - " + contaCredor.conta.banco.nome);
        agencia = (contaCredor.conta.agencia.numeroAgencia + "-" + contaCredor.conta.agencia.digitoAgencia + " - " + contaCredor.conta.agencia.nome);
        conta = (contaCredor.conta.numero + "-" + contaCredor.conta.digito);
        tipoConta = contaCredor.conta.tipo;
        
        se(tipoConta == "CORRENTE") {
          tipoConta = "Corrente"
        }senao{
          se(tipoConta == "POUPANCA") {
            tipoConta = "Poupança"
          }senao{
            se(tipoConta == "SALARIO") {
              tipoConta = "Salário"
            }
          }
        }
        parar();
        
      }
      }
    }
    
    fonteTelefoneCredor    = Dados.contabilidade.v1.telefones;
    camposTelefoneCredor   = "tipo,numero,principal,credor.id"
    criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"
    
    fonteTelefoneCredor = fonteTelefoneCredor.busca(campos: camposTelefoneCredor, criterio: criterioTelefoneCredor);
    mapaTelefones       = [:];
    relacaoTelefones    = "";
    
    percorrer(fonteTelefoneCredor){ telefoneCredor ->
      
      chave = [id: ""+telefoneCredor.credor.id];
      
      relacaoTelefones = telefoneCredor.numero;
      
      se(mapaTelefones[chave]){
        mapaTelefones[chave] = [ telefone: relacaoTelefones ]
      }senao{
        mapaTelefones[chave] = [ telefone: relacaoTelefones ]
        parar()
      }
      relacaoTelefones = "";
      
    }
    
    chave = [id: ""+idCredor];
    se(mapaTelefones[chave]){
      telefone = mapaTelefones[chave].telefone;
    }senao{
      telefone ="";
    }
    
    se(telefone != ""){
      telefone = utilitarios.formatacoesUtilitarias("TELEFONE",telefone) 
    }
    
  } // FIM TERCEIRO BLOCO DE INFORMACOES
  
  // QUARTO BLOCO DE INFORMAÇÕES
  tipoRecurso = (empenho.recursoVinculoDetalhamento?.id ? mapRecursosVinculos[empenho.recursoVinculoDetalhamento.id] : mapRecursosVinculos[empenho.recursoVinculo.id]).recurso?.tipo[0] ?: "";
  se(tipoRecurso == "ORDINARIO"){
    fonteRecursoEmpenho = "Ordinário"
  }senao{
    fonteRecursoEmpenho = "Vinculado"
  }
  
  // DADOS DA RETENÇÃO
  chave = [id: ""+liquidacao.id];
  se(mapaRetencaoLiquidacao[chave]){
    def totalAnulacaoRetencao = mapaAnulacaoRetencaoLiquidacao[chave]?.totalAnulacaoRetencao ?: 0
	totalRetencao = mapaRetencaoLiquidacao[chave].totalRetencao - totalAnulacaoRetencao
    itensRetencao = mapaRetencaoLiquidacao[chave].itensRetencao;
  }senao{
    totalRetencao = 0.0;
    itensRetencao = "";
  }
  
  valorGeral = (valorLiquidacao - valorAnulacaoLiquidacao)
  liquidoPagar = (valorLiquidacao - (totalRetencao + valorAnulacaoLiquidacao))
  
  if(mostraLog){
    imprimir "valorLiquidacao: " + valorLiquidacao
    imprimir "totalRetencao: " + totalRetencao
    imprimir "valorAnulacaoLiquidacao: " + valorAnulacaoLiquidacao
    imprimir "liquidoPagar: " + liquidoPagar
  }
  
  // DADOS DO VENCIMENTO
  itensVencimentos = dataLiquidacao;
  chave = [id: ""+liquidacao.id];
  se(mapaVencimentos[chave]){
    itensVencimentos = mapaVencimentos[chave].itensVencimentos;
  }
  
  // DADOS DO CONTRATOS
  se(empenho.identificador != "CONTRATO"){
    contrato = empenho.processoAdministrativo.numeroContratacao + "/" + empenho.processoAdministrativo.anoContratacao;
    se(contrato == "0/0"){contrato = "";}
    modalidadeLicitacao = empenho.processoAdministrativo.modalidade;
    numeroContrato      = empenho.processoAdministrativo.numeroProcesso + "/" + empenho.processoAdministrativo.anoProcesso;
    se(numeroContrato == "0/0"){numeroContrato = "";}
    
    numeroAnoContrato = empenho.processoAdministrativo.contrato.numeroContratacao + "/" + empenho.processoAdministrativo.contrato.anoContratacao;
    se(numeroAnoContrato == "0/0"){numeroAnoContrato = "";}
    
    fundamentoLegal = "";
  }senao{
    contrato = "";
    se(contrato == "0/0"){contrato = "";}
    modalidadeLicitacao = "";
    numeroContrato      = "";
    numeroAnoContrato   = empenho.contrato.numeroContratacao + "/" + empenho.contrato.anoContratacao;
    fundamentoLegal     = "";
  }
  // inserindo linha dentro da fonte dinamica
  def lineReport = [
    idEmpenho: idEmpenho,
    tipoEmpenho: tipoEmpenho,
    numeroOrgao: numeroOrgao,
    descricaoOrgao: descricaoOrgao,
    numeroUnidade: numeroUnidade,
    descricaoUnidade: descricaoUnidade,
    numeroFuncional: numeroFuncional,
    descricaoFuncional: descricaoFuncional,
    numeroProjAtiv: numeroProjAtiv,
    descricaoProjAtiv: descricaoProjAtiv,
    numeroNaturezaDespesa: numeroNaturezaDespesa,
    descricaoNaturezaDespesa: descricaoNaturezaDespesa,
    numeroRecurso: numeroRecurso,
    descricaoRecurso: descricaoRecurso,
    numeroEmpenho: numeroEmpenho,
    valorEmpenho: valorEmpenho,
    valorAnulacaoEmpenho: valorAnulacaoEmpenho,
    totalA: totalA,
    numeroLiquidacao: numeroLiquidacao,
    numeroCadastroLiquidacao: numeroCadastroLiquidacao,
    dataLiquidacao: dataLiquidacao,
    valorLiquidacao: valorLiquidacao,
    valorAnulacaoLiquidacao: valorAnulacaoLiquidacao,
    valorLiquidacoesAnteriores: valorLiquidacoesAnteriores,
    totalB: totalB,
    totalAB: totalAB,
    nomeCredor: nomeCredor,
    enderecoCredor: enderecoCredor,
    cpfCnpjCredor: cpfCnpjCredor,
    cidadeCredor: cidadeCredor,
    ufCredor: ufCredor,
    banco :banco,
    agencia: agencia,
    conta: conta,
    tipoConta: tipoConta,
    telefone: telefone,
    inscricaoEstadualCredor: inscricaoEstadualCredor,
    especificacaoLiquidacao: especificacaoLiquidacao,
    fonteRecursoEmpenho: fonteRecursoEmpenho,
    valorGeral: valorGeral,
    fundamentoLegal: fundamentoLegal,
    modalidadeLicitacao: modalidadeLicitacao,
    contrato: contrato,
    numeroContrato: numeroContrato,
    numeroAnoContrato: numeroAnoContrato,
    listaAssinaturas: listaAssinaturas,
    totalRetencao: totalRetencao ,
    itensRetencao: itensRetencao,
    itensVencimentos: itensVencimentos,
    liquidoPagar: liquidoPagar,
    siaficIdentificacao: siaficIdentificacao,
    dataRegistro: dataLiquidacao
  ]
  
  // debug.add(lineReport)
  dados << lineReport    
}

mapaRecursos = [:]
mascarasRecursos = [:]
dados.idEmpenho.collate(100).each{ ids ->
  Dados.contabilidade.v1.recursosEmpenhosExercicios.busca(criterio: "empenho.id in (${ids.join(',')})",campos: "exercicio.ano, empenho.id, recurso(descricao, numero, superavitFinanceiro, tipo)").sort{a,b -> a.exercicio.ano <=> b.exercicio.ano}.each{ itemEmpExer ->
    if(itemEmpExer.exercicio.ano == exercicio){
      mapaRecursos[itemEmpExer.empenho.id] = [
        exercicioAno: itemEmpExer.exercicio.ano,
        numeroRecurso: itemEmpExer.recurso.numero,
        descricaoRecurso: (itemEmpExer.recurso.superavitFinanceiro == true? "(SF) - " : "") + itemEmpExer.recurso.descricao,
        fonteRecursoEmpenho: itemEmpExer.recurso.tipo == "ORDINARIO"? "Ordinário" : "Vinculado"
      ]
    }
  }
}
mapaRecursos.groupBy{it.value.exercicioAno}.collect{it.key}.each{ ano ->
  mascarasRecursos[ano] = utilitarios.formatacaoMascara(utilitarios.configuracoesCloud(ano).find{item -> item.configuracao == "RECURSO"})
}

dados.each{
  imprimir JSON.escrever(it)
  if(mapaRecursos[it.idEmpenho]){
    mapa = mapaRecursos[it.idEmpenho]
    it['numeroRecurso'] = utilitarios.formatarCampo(mascarasRecursos[mapa.exercicioAno],mapa.numeroRecurso)
    it['descricaoRecurso'] = mapa.descricaoRecurso.maiusculo
    it['fonteRecursoEmpenho'] = mapa.fonteRecursoEmpenho
  }
  
  if(ehCadastro){
    utilitarios.defineAssinatura(it, ordemAcertividadeAssinatura)											             
  }
  
  fonte.inserirLinha(it);     
}

// retornar fonte de dados
retornar fonte