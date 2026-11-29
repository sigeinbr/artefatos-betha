// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// criando esquema
esquema = [ numeroAnulacao: Esquema.inteiro,
           anoAnulacao: Esquema.inteiro,
           dataAnulacao: Esquema.caracter,
           valorAnulacao: Esquema.numero,
           motivoAnulacao : Esquema.caracter,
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
           numeroLiquidacao: Esquema.caracter,
           valorLiquidacao: Esquema.numero,
           numeroEmpenho: Esquema.caracter,
           dataEmpenho: Esquema.caracter,
           especificacaoEmpenho: Esquema.caracter,
           valorAnulacaoAnterior: Esquema.numero,
           totalB: Esquema.numero,
           totalAB: Esquema.numero,
           nomeCredor: Esquema.caracter,
           tipoCredor: Esquema.caracter,
           cpfCnpjCredor: Esquema.caracter,
           enderecoCredor: Esquema.caracter,
           cidadeCredor: Esquema.caracter,
           ufCredor: Esquema.caracter,
           telefone: Esquema.caracter,
           banco: Esquema.caracter,
           agencia: Esquema.caracter,
           conta: Esquema.caracter,
           tipoConta: Esquema.caracter,
           siaficIdentificacao: Esquema.caracter,
           inscricaoEstadualCredor: Esquema.caracter,
           listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                             cpf: Esquema.caracter,
                                             funcao: Esquema.caracter,
                                             complemento: Esquema.caracter ]) ];


// criando fonte dinamica
fonte = Dados.dinamico.v2.novo(esquema);

// acessando os dados do parâmetro
idsParametro = parametros.id.selecionados.valor;
exercicio = parametros.p_exercicio?.valor?:null;
entidade  = parametros.p_entidade?.valor?:null;
numerosAnlLiquidacao = parametros.numerosAnlLiquidacao?.selecionados?.valor?:null;
dataIni = parametros.dataIni?.valor?:null;
dataFim = parametros.dataFim?.valor?:null;
assinatura = parametros.assinatura?.valor?:null;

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
  imprimir "numerosAnlLiquidacao: $numerosAnlLiquidacao";
  imprimir "dataIni: $dataIni";
  imprimir "dataFim: $dataFim";
  imprimir "assinatura: $assinatura";
  imprimir "ehCadastro: $ehCadastro"
}


if(ehCadastro == false){
  if(entidade == null || exercicio == null){
    if(entidade == null || exercicio == null && (numerosAnlLiquidacao == null || (dataIni == null || dataFim == null))){
      suspender("Para emissão deste relatório devem ser informados Entidade, Exercício, o número de uma ou mais Anulações de Liquidação ou um intervalo de datas!");
    }
  }else{
    if(numerosAnlLiquidacao == null && (dataIni == null || dataFim == null)){
      suspender("Para emissão deste relatório devem ser informados Entidade, Exercício, o número de uma ou mais Anulações de Liquidação ou um intervalo de datas!");
    }
  }
}


listaIdsLiquidacao = [];
listaIdsAnlLiquidacao = [];

def listaAssinaturas = [] 
def p_assinatura_fonte = null 
ordemAcertividadeAssinatura = [:] 

/*Tratando os Parametros recebidos do Relatório*/
if(entidade){
  entidade = entidade.toString().replace("[","").replace("]","");
}


/* CRIANDO A CHAMADA DAS ANULAÇÔES DE LIQUIDACOES */
fonteAnlLiquidacao = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
camposAnlLiquidacoes = "numeroCadastro.numero, anulacao.exercicio.ano, anulacao(id,data,valor,motivo), anulacao.entidade(id,nome), liquidacao.numeroCadastro.numero, liquidacao(id,data,valor,especificacao), liquidacao.empenho.exercicio.ano,";
camposAnlLiquidacoes += " liquidacao.empenho.data, liquidacao.empenho.numeroCadastro.numero, liquidacao.empenho(id,valor,tipo,identificador,especificacao), liquidacao.empenho.despesa.organograma(id,numero,descricao), liquidacao.empenho.despesa.organograma.organogramaPai(id,numero,descricao),";
camposAnlLiquidacoes += " liquidacao.empenho.despesa.funcao(id,numero,descricao), liquidacao.empenho.despesa.subfuncao(id,numero,descricao), liquidacao.empenho.despesa.programa(id,numero,descricao),";
camposAnlLiquidacoes += " liquidacao.empenho.despesa.acao(id,numero,descricao), liquidacao.empenho.natureza(id,numero,descricao), liquidacao.empenho.recursoVinculo.recurso(id,numero,descricao), liquidacao.empenho.recursoVinculoDetalhamento.recurso(id,numero,descricao),";
camposAnlLiquidacoes += " liquidacao.empenho.credor(id,nome,tipo,inscricaoEstadual),liquidacao.empenho.credor.credorFisica.pessoaFisica(rg,cpf),liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj,";
camposAnlLiquidacoes += " liquidacao.empenho.precatorio.credor(id,nome,tipo,inscricaoEstadual),liquidacao.empenho.precatorio.credor.credorFisica.pessoaFisica(rg,cpf),liquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj,";
camposAnlLiquidacoes += " liquidacao.empenho.divida.credor(id,nome,tipo,inscricaoEstadual),liquidacao.empenho.divida.credor.credorFisica.pessoaFisica(rg,cpf),liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj,"
camposAnlLiquidacoes += " liquidacao.empenho.diaria.credor(id,nome,tipo,inscricaoEstadual),liquidacao.empenho.diaria.credor.credorFisica.pessoaFisica(rg,cpf),liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj";


if(ehCadastro){
  idsParametro = idsParametro.toString().replace("[","").replace("]","");
  criterioAnlLiquidacoes = "anulacao.id in ($idsParametro)"
}else{
  criterioAnlLiquidacoes = "anulacao.entidade.id in ($entidade)";
  if(numerosAnlLiquidacao != null && exercicio != null){
    numerosAnlLiquidacao = utilitarios.numeracaoDocumentosLotes(numerosAnlLiquidacao);
    criterioAnlLiquidacoes += " and anulacao.exercicio.ano = $exercicio and $numerosAnlLiquidacao"
  }else{
    dataIni = dataIni.formatar('yyyy-MM-dd');
    dataFim = dataFim.formatar('yyyy-MM-dd');
    criterioAnlLiquidacoes += " and anulacao.data >= $dataIni and anulacao.data <= $dataFim"
  }
}

if(mostraLog){ imprimir "criterioAnlLiquidacoes: $criterioAnlLiquidacoes" }

dadosAnlLiquidacao = fonteAnlLiquidacao.busca(campos: camposAnlLiquidacoes,
                                              criterio: criterioAnlLiquidacoes);

for(item in dadosAnlLiquidacao){
  
  listaIdsAnlLiquidacao << item.anulacao.id;
  listaIdsLiquidacao << item.liquidacao.id;
  
  if(ehCadastro == true ){
    entidade = item.anulacao.entidade.id
    exercicio = item.anulacao.exercicio.ano
  }
  
}
/* FIM DA CRIAÇÃO DA CHAMADA DE ANULAÇÃO DE LIQUIDAÇÕES*/

if(mostraLog){
  imprimir "listaIdsAnlLiquidacao: " + listaIdsAnlLiquidacao;
  imprimir "listaIdsLiquidacao: " + listaIdsLiquidacao;
  imprimir "entidade: $entidade"
  imprimir "exercicio: $exercicio";
  imprimir "----------------------------------------------------"
}

/* DA DECLARAÇÃO DE VARIAVEIS */
// CAMPOS AUXILIARES 
idCredor = "";

// CAMPOS PARA O RELATÓRIO
numeroAnulacao = "";
anoAnulacao = "";
dataAnulacao = "";
valorAnulacao = 0.0;
motivoAnulacao = "";
numeroOrgao = "";
descricaoOrgao = "";
numeroUnidade = "";
descricaoUnidade = "";
numeroFuncional = "";
descricaoFuncional = "";
numeroProjAtiv = "";
descricaoProjAtiv = "";
numeroNaturezaDespesa = "";
descricaoNaturezaDespesa = "";
numeroRecurso = "";
descricaoRecurso = "";
numeroLiquidacao = "";
valorLiquidacao = 0.0;
numeroEmpenho = "";
dataEmpenho = "";
especificacaorEmpenho = "";
valorAnulacaoAnterior = 0.0;
totalB = "";
totalAB = "";
nomeCredor = "";
tipoCredor = "";
cpfCnpjCredor = "";
enderecoCredor = "";
cidadeCredor = "";
ufCredor = "";
telefone = "";
banco = "";
agencia = "";
conta = "";
tipoConta = "";
inscricaoEstadualCredor = "";
/* FIM DA DECLARAÇÃO DE VARIAVEIS */


/* INICIO DOS COMPONENTES PARA FORMATAÇÃO DOS CAMPOS */
// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      marcaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
marcaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
marcaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
/* FIM DOS COMPONENTES */


/*
* ASSINATURA
*/
def fonteLoa = Dados.contabilidade.v1.loa.busca(
        campos: "ppa.quadrienio.inicio,ppa.quadrienio.fim,exercicio.ano" , 
        criterio : "exercicio.ano = $exercicio",
        primeiro:true)
      anoIni = fonteLoa.ppa.quadrienio.inicio  
      anoFim = fonteLoa.ppa.quadrienio.fim  
      // o fim do PPA nunca combina com o inicio de um novo mandato, por isso temos que fazer essa tratativa abaixo
      if(exercicio == anoFim){
        anoIni = fonteLoa.ppa.quadrienio.fim
        anoFim = fonteLoa.ppa.quadrienio.fim + 3
      }else{
        anoIni -= 1
        anoFim -= 1
      }
// imprimir "--------------------------------"
// imprimir "Assinatura >>>>>>>>>>>>>>>>>>"
// imprimir "--------------------------------"
se((assinatura == nulo || assinatura == null)  && ehCadastro == true){

fonteGrupoAssinaturas  = Dados.contabilidade.v1.assinatura;
camposGrupoAssinaturas = "grupoConfiguracaoAssinatura.id,grupoConfiguracaoAssinatura.descricao";
criterioAssinatura  = "entidade.id = $contextoExecucao.idEntidade";
fonteGrupoAssinaturas = fonteGrupoAssinaturas.busca(
campos : camposGrupoAssinaturas, 
criterio : criterioAssinatura).collect{k -> [id: k.grupoConfiguracaoAssinatura.id,
descricao : k.grupoConfiguracaoAssinatura.descricao]}.unique().sort{it.id}.reverse();
//def idConfig = null
criterioRegex = ['ANUL','LIQ','NOTA']
for(index in criterioRegex){
def arrayRegex = fonteGrupoAssinaturas.findAll{idx -> idx.descricao.toUpperCase().expressao(~/$index/).encontrouPadrao()}
// imprimir "[for $index] arrayRegex : $arrayRegex"
if(arrayRegex.size() > 0){
// imprimir "[if 2] >> entrei"
def arrayRegexNum = arrayRegex.findAll{idx -> idx.descricao.expressao(~/[0-9]/)}
if(arrayRegexNum.size() > 0){
// imprimir "[if 3] >> vamos tentar achar algum que tenha o execicio ini ou fim"
regex = "$anoIni|${anoIni +1}|${anoIni +2}|${anoIni +3}"
if(arrayRegexNum.findAll{idx -> idx.descricao.expressao(~/$regex/).encontrouPadrao()}.size() > 0){
// imprimir "[if 3]regex : $regex"
// imprimir "arrayRegexNum Find :"+ arrayRegexNum.findAll{idx -> idx.descricao.expressao(~/$regex/).encontrouPadrao()}
p_assinatura_fonte = arrayRegexNum.findAll{idx -> idx.descricao.expressao(~/$regex/).encontrouPadrao()}[0]
// imprimir "p_assinatura_fonte : $p_assinatura_fonte"
break;
}else{
// imprimir "[else 3] arrayRegex : $arrayRegex"
p_assinatura_fonte = arrayRegex[arrayRegex.size()-1]
// imprimir "p_assinatura_fonte : $p_assinatura_fonte"
break;
}
}else{
// imprimir "[else 2]"
p_assinatura_fonte = arrayRegex[0]
// imprimir "p_assinatura_fonte : $p_assinatura_fonte"
break;
}
}
}
// imprimir '>> FORA DO FOR << '
if(!p_assinatura_fonte){
// imprimir "Não achou pega o primeiro : $fonteGrupoAssinaturas"
p_assinatura_fonte = fonteGrupoAssinaturas[0]
// imprimir "p_assinatura_fonte : $p_assinatura_fonte"
}
}senao{
// "[else 1] Existe param assinatura.."
p_assinatura_fonte = [id : assinatura]
// imprimir "p_assinatura_fonte : $p_assinatura_fonte"
}

criterioRegex = ['ANUL','LIQ','NOTA']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                                             ehCadastro, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)    

if(mostraLog){ imprimir listaAssinaturas }

dados = []
for(anlLiquidacao in dadosAnlLiquidacao){
  
  nomeCredor = "";
  tipoCredor = "";
  cpfCnpjCredor = "";
  inscricaoEstadualCredor = "";
  enderecoCredor = "";
  cidadeCredor = "";
  ufCredor = "";
  banco = "";
  agencia = "";
  conta = "";
  tipoConta = "";
  telefone = "";
  
  // PRIMEIRO BLOCO DE INFORMAÇÕES
  numeroAnulacao = anlLiquidacao.numeroCadastro.numero;
  anoAnulacao = anlLiquidacao.anulacao.exercicio.ano;
  dataAnulacao = anlLiquidacao.anulacao.data.formatar("dd/MM/yyyy");
  dataRegistro = anlLiquidacao.anulacao.data;
  valorAnulacao = Numeros.arredonda(anlLiquidacao.anulacao.valor,2);
  motivoAnulacao = (anlLiquidacao?.anulacao?.motivo?:"").expressao(~/\s/).substituirPor(" ");
  numeroOrgao = utilitarios.formatarCampo(marcaraOrganograma,anlLiquidacao.liquidacao.empenho.despesa.organograma.organogramaPai.numero);
  descricaoOrgao = anlLiquidacao.liquidacao.empenho.despesa.organograma.organogramaPai.descricao.maiusculo;
  numeroUnidade = utilitarios.formatarCampo(marcaraOrganograma,anlLiquidacao.liquidacao.empenho.despesa.organograma.numero);
  descricaoUnidade = anlLiquidacao.liquidacao.empenho.despesa.organograma.descricao.maiusculo;
  numeroFuncional = String.format("%02d",anlLiquidacao.liquidacao.empenho.despesa.funcao.numero) + "."  + String.format("%03d",anlLiquidacao.liquidacao.empenho.despesa.subfuncao.numero) + "." + String.format("%04d",anlLiquidacao.liquidacao.empenho.despesa.programa.numero);
  descricaoFuncional = anlLiquidacao.liquidacao.empenho.despesa.programa.descricao;
  numeroProjAtiv  = anlLiquidacao.liquidacao.empenho.despesa.acao.numero.take(1) + "." + anlLiquidacao.liquidacao.empenho.despesa.acao.numero.reverse().take(3).reverse();
  descricaoProjAtiv = anlLiquidacao.liquidacao.empenho.despesa.acao.descricao.maiusculo;
  numeroNaturezaDespesa = utilitarios.formatarCampo(marcaraNaturezaDespesa,anlLiquidacao.liquidacao.empenho.natureza.numero);
  descricaoNaturezaDespesa = anlLiquidacao.liquidacao.empenho.natureza.descricao.maiusculo;
  numeroRecurso = utilitarios.formatarCampo(marcaraRecurso,anlLiquidacao.liquidacao?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?:anlLiquidacao.liquidacao.empenho.recursoVinculo.recurso.numero);
  idEmpenho = anlLiquidacao.liquidacao.empenho.id;
  descricaoRecurso = anlLiquidacao.liquidacao?.empenho?.recursoVinculoDetalhamento?.recurso?.descricao?.maiusculo?:anlLiquidacao.liquidacao.empenho.recursoVinculo.recurso.descricao.maiusculo;
  numeroLiquidacao = anlLiquidacao.liquidacao.numeroCadastro.numero;
  valorLiquidacao  = Numeros.arredonda(anlLiquidacao.liquidacao.valor,2);
  numeroEmpenho = anlLiquidacao.liquidacao.empenho.numeroCadastro.numero;
  dataEmpenho = anlLiquidacao.liquidacao.empenho.data.formatar("dd/MM/yyyy");
  especificacaoEmpenho = (anlLiquidacao?.liquidacao?.empenho?.especificacao?:"").expressao(~/\s/).substituirPor(" ");

  // BUSCANDO O VALOR DAS LIQUIDACOES ANTERIORES
  valorAnulacaoAnterior = 0.0;
  totalB = 0.0;
  totalAB = 0.0;
  
  dataCriterio = anlLiquidacao.anulacao.data.formatar('yyyy-MM-dd');
  criterioAnlLiquidacoesAnteriores = "anulacao.entidade.id in ($anlLiquidacao.anulacao.entidade.id) and liquidacao.id in ($anlLiquidacao.liquidacao.id) and anulacao.data <= $dataCriterio and anulacao.id not in ($anlLiquidacao.anulacao.id)"
  
  if(mostraLog){ imprimir "criterioAnlLiquidacoesAnteriores: $criterioAnlLiquidacoesAnteriores" }
  
  dadosAnlLiquidacaoAnteriores = fonteAnlLiquidacao.busca(campos: camposAnlLiquidacoes,
                                                          criterio: criterioAnlLiquidacoesAnteriores);
  
  for(anlLiquidacaoAnterior in dadosAnlLiquidacaoAnteriores){
    
    valorAnulacaoAnterior += Numeros.arredonda(anlLiquidacaoAnterior.anulacao.valor,2);
    
  }
  
  totalB = (valorAnulacao + valorAnulacaoAnterior);
  totalAB = (valorLiquidacao - totalB);
  
  // VERIFICANDO SEGUNDO O IDENTIFICADOR DO EMPENHO, QUAL ARVORE EU TENHO QUE ACESSAR PARA PEGAR OS DADOS DO CREDOR
  idCredor = "";
  if(anlLiquidacao.liquidacao.empenho.identificador in ["CREDOR","CONVENIO","ADIANTAMENTO","PROCESSO","CONTRATO","FOLHA"]){
    idCredor = anlLiquidacao.liquidacao.empenho.credor.id;
    nomeCredor = anlLiquidacao.liquidacao.empenho.credor.nome;
    tipoCredor = anlLiquidacao.liquidacao.empenho.credor.tipo;
    if(anlLiquidacao.liquidacao.empenho.credor.tipo == "FISICA"){
      cpfCnpjCredor = anlLiquidacao.liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor); 
      inscricaoEstadualCredor = anlLiquidacao.liquidacao.empenho.credor.credorFisica.pessoaFisica.rg;
    }else{
      cpfCnpjCredor = anlLiquidacao.liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj;
      cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
      inscricaoEstadualCredor = anlLiquidacao.liquidacao.empenho.credor.inscricaoEstadual;
    }
  }else{
    if(anlLiquidacao.liquidacao.empenho.identificador in ["DIARIA"]){
      idCredor = anlLiquidacao.liquidacao.empenho.diaria.credor.id;
      nomeCredor = anlLiquidacao.liquidacao.empenho.diaria.credor.nome;
      tipoCredor = anlLiquidacao.liquidacao.empenho.diaria.credor.tipo;
      if(anlLiquidacao.liquidacao.empenho.diaria.credor.tipo == "FISICA"){
        cpfCnpjCredor = anlLiquidacao.liquidacao.empenho.diaria.credor.credorFisica.pessoaFisica.cpf;
        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
        inscricaoEstadualCredor = anlLiquidacao.liquidacao.empenho.diaria.credor.credorFisica.pessoaFisica.rg;
      }else{
        cpfCnpjCredor = anlLiquidacao.liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj;
        cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
        inscricaoEstadualCredor = anlLiquidacao.liquidacao.empenho.diaria.credor.inscricaoEstadual;
      }
    }else{
      if(anlLiquidacao.liquidacao.empenho.identificador in ["PRECATORIO"]){
        idCredor = anlLiquidacao.liquidacao.empenho.precatorio.credor.id;
        nomeCredor = anlLiquidacao.liquidacao.empenho.precatorio.credor.nome;
        tipoCredor = anlLiquidacao.liquidacao.empenho.precatorio.credor.tipo;
        if(anlLiquidacao.liquidacao.empenho.precatorio.credor.tipo == "FISICA"){ 
          cpfCnpjCredor = anlLiquidacao.liquidacao.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf;
          cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
          inscricaoEstadualCredor = anlLiquidacao.liquidacao.empenho.precatorio.credor.credorFisica.pessoaFisica.rg;
        }else{
          cpfCnpjCredor = anlLiquidacao.liquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj;
          cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
          inscricaoEstadualCredor = anlLiquidacao.liquidacao.empenho.precatorio.credor.inscricaoEstadual;
        }
      }else{
        if(anlLiquidacao.liquidacao.empenho.identificador in ["DIVIDA"]){
          idCredor = anlLiquidacao.liquidacao.empenho.divida.credor.id;
          nomeCredor = anlLiquidacao.liquidacao.empenho.divida.credor.nome;
          tipoCredor = anlLiquidacao.liquidacao.empenho.divida.credor.tipo;
          if(anlLiquidacao.liquidacao.empenho.divida.credor.tipo == "FISICA"){ 
            cpfCnpjCredor = anlLiquidacao.liquidacao.empenho.divida.credor.credorFisica.pessoaFisica.cpf;
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CPF",cpfCnpjCredor);
            inscricaoEstadualCredor = anlLiquidacao.liquidacao.empenho.divida.credor.credorFisica.pessoaFisica.rg;
          }else{
            cpfCnpjCredor = anlLiquidacao.liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj;
            cpfCnpjCredor = utilitarios.formatacoesUtilitarias("CNPJ",cpfCnpjCredor);
            inscricaoEstadualCredor = anlLiquidacao.liquidacao.empenho.divida.credor.inscricaoEstadual;
          }          
        }
      }
    }
  }
  
  
  // TERCEIRO BLOCO DE INFORMAÇÕES - ENDERECO DO CREDOR
  if((idCredor+"").tamanho > 0){
    
    fonteEndereco = Dados.contabilidade.v1.enderecos;
    camposEndereco = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
    criterioEndereco = "credor.id = $idCredor"
    
    dadosEndereco = fonteEndereco.busca(campos:camposEndereco, criterio: criterioEndereco);
    percorrer(dadosEndereco){ enderecos ->
      enderecoCredor = (enderecos.logradouro.nome + " - " + enderecos.numero);
      cidadeCredor = enderecos.municipio.nome;
      ufCredor = enderecos.municipio.estado.uf;
      parar();
    } 
    
    
    fonteContaCredor = Dados.contabilidade.v1.contasBancariasCredores;
    camposContaCredor = "padrao,conta(numero,digito,tipo),conta.banco(numeroBanco,nome),conta.agencia(numeroAgencia,digitoAgencia,nome)"
    criterioContaCredor = "credor.id = $idCredor and padrao = true"
    
    dadosContaCredor = fonteContaCredor.busca(campos:camposContaCredor, criterio:criterioContaCredor);
    percorrer(dadosContaCredor){ contaCredor ->
      banco = (contaCredor.conta.banco.numeroBanco + " - " + contaCredor.conta.banco.nome);
      agencia = (contaCredor.conta.agencia.numeroAgencia + "-" + contaCredor.conta.agencia.digitoAgencia  + " - " + contaCredor.conta.agencia.nome);
      conta = (contaCredor.conta.numero + "-" + contaCredor.conta.digito);
      tipoConta = contaCredor.conta.tipo;
      
      se(tipoConta == "CORRENTE"){
        tipoConta = "Corrente"
      } senao{
        se(tipoConta == "POUPANCA"){
          tipoConta = "Poupança"
        }senao{
          se(tipoConta == "SALARIO"){
            tipoConta = "Salário"
          }
        }
      }
      parar();
    } 
    
    fonteTelefoneCredor = Dados.contabilidade.v1.telefones;
    camposTelefoneCredor = "tipo,numero,principal,credor.id"
    criterioTelefoneCredor = "credor.id = $idCredor and (principal = true or principal is null)"
    
    fonteTelefoneCredor = fonteTelefoneCredor.busca(campos:camposTelefoneCredor, criterio:criterioTelefoneCredor);
    mapaTelefones = [:];
    relacaoTelefones = "";
    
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
    if(mapaTelefones[chave]){
      telefone = mapaTelefones[chave].telefone;
    }else{
      telefone ="";
    }
    
    if(telefone != ""){
      telefone = utilitarios.formatacoesUtilitarias("TELEFONE",telefone) 
    }
    
  } // FIM TERCEIRO BLOCO DE INFORMACOES
  
  
  
  if(mostraLog){
    imprimir "----------------------------"
    imprimir "numeroAnulacao: $numeroAnulacao"
    imprimir "anoAnulacao: $anoAnulacao"
    imprimir "dataAnulacao: $dataAnulacao"
    imprimir "valorAnulacao: $valorAnulacao"
    imprimir "motivoAnulacao: $motivoAnulacao"
    imprimir "numeroOrgao: $numeroOrgao"
    imprimir "descricaoOrgao: $descricaoOrgao"
    imprimir "numeroUnidade: $numeroUnidade"
    imprimir "descricaoUnidade: $descricaoUnidade"
    imprimir "numeroFuncional: $numeroFuncional"
    imprimir "descricaoFuncional: $descricaoFuncional"
    imprimir "numeroProjAtiv: $numeroProjAtiv"
    imprimir "descricaoProjAtiv: $descricaoProjAtiv"
    imprimir "numeroNaturezaDespesa: $numeroNaturezaDespesa"
    imprimir "descricaoNaturezaDespesa: $descricaoNaturezaDespesa"
    imprimir "numeroRecurso: $numeroRecurso"
    imprimir "descricaoRecurso: $descricaoRecurso"
    imprimir "numeroLiquidacao: $numeroLiquidacao"
    imprimir "valorLiquidacao: $valorLiquidacao"
    imprimir "numeroEmpenho: $numeroEmpenho"
    imprimir "dataEmpenho: $dataEmpenho"
    imprimir "especificacaoEmpenho: $especificacaoEmpenho"
    imprimir "totalB: $totalB"
    imprimir "totalAB: $totalAB"
    imprimir "valorAnulacaoAnterior: $valorAnulacaoAnterior"
    imprimir "nomeCredor: $nomeCredor"
    imprimir "tipoCredor: $tipoCredor"
    imprimir "cpfCnpjCredor: $cpfCnpjCredor" 
    imprimir "enderecoCredor: $enderecoCredor"
    imprimir "cidadeCredor: $cidadeCredor" 
    imprimir "ufCredor: $ufCredor" 
    imprimir "telefone: $telefone"
    imprimir "banco: $banco"
    imprimir "agencia: $agencia"
    imprimir "conta: $conta"
    imprimir "tipoConta: $tipoConta"
    imprimir "inscricaoEstadualCredor: $inscricaoEstadualCredor" 
    imprimir "----------------------------"
  }
  
  // inserindo linha dentro da fonte dinamica
  dados << [ 
    idEmpenho: idEmpenho,
    numeroAnulacao: numeroAnulacao,
    anoAnulacao: anoAnulacao,
    dataAnulacao: dataAnulacao,
    dataRegistro: dataRegistro,
    valorAnulacao: valorAnulacao,
    motivoAnulacao: motivoAnulacao,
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
    numeroLiquidacao: numeroLiquidacao,
    valorLiquidacao: valorLiquidacao,
    numeroEmpenho: numeroEmpenho,
    dataEmpenho: dataEmpenho,
    especificacaoEmpenho: especificacaoEmpenho,
    valorAnulacaoAnterior: valorAnulacaoAnterior,
    totalB: totalB,
    totalAB: totalAB,
    nomeCredor: nomeCredor,
    tipoCredor: tipoCredor,
    cpfCnpjCredor: cpfCnpjCredor,
    enderecoCredor: enderecoCredor,
    cidadeCredor: cidadeCredor,
    ufCredor: ufCredor,
    telefone: telefone,
    banco: banco,
    agencia: agencia,
    conta: conta,
    tipoConta: tipoConta,
    inscricaoEstadualCredor: inscricaoEstadualCredor,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]
  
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
  imprimir JSON.escrever(it)
  if(mapaRecursos[it.idEmpenho]){
    mapa = mapaRecursos[it.idEmpenho]
    it['numeroRecurso'] = utilitarios.formatarCampo(mascarasRecursos[mapa.exercicioAno],mapa.numeroRecurso)
    it['descricaoRecurso'] = mapa.descricaoRecurso.maiusculo
    it['fonteRecursoEmpenho'] = mapa.fonteRecursoEmpenho
  }
  if(ehCadastro){
    utilitarios.defineAssinatura(it,ordemAcertividadeAssinatura)
  }
  fonte.inserirLinha(it); 
  imprimir it
}

// retornar fonte de dados
retornar fonte
