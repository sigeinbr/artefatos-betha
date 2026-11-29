utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  grupo1: Esquema.caracter,
  descGrupo1: Esquema.caracter,
  agrupador1: Esquema.caracter,
  grupo2: Esquema.caracter,
  descGrupo2: Esquema.caracter,
  agrupador2: Esquema.caracter,
  grupo3: Esquema.caracter,
  descGrupo3: Esquema.caracter,
  agrupador3: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  dataMovimento: Esquema.caracter,
  dateMovimento: Esquema.data,
  tipoMovimento: Esquema.caracter,
  ordemMovimento: Esquema.inteiro,
  receita: Esquema.inteiro,
  naturezaReceita: Esquema.caracter,
  descricaoNaturezaReceita: Esquema.caracter,
  recurso: Esquema.caracter,
  descricaoRecurso: Esquema.caracter,
  deducao: Esquema.caracter,
  historico: Esquema.caracter,
  tipoRegistro: Esquema.caracter,
  tipoRegistroDetalhamento: Esquema.caracter,
  vlPrevisto: Esquema.numero,
  vlRealizado: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  credor: Esquema.caracter,
  contaBancaria: Esquema.caracter,
  mostrarCredor: Esquema.caracter,
  mostrarContabancaria: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ]),
];

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio        = parametros.p_exercicio?.valor?:null;
p_entidadeId       = parametros.p_entidadeId?.valor?:null;
p_dataInicial      = parametros.p_dataInicial?.valor?:null;
p_dataFinal        = parametros.p_dataFinal?.valor?:null;
p_agrupar          = parametros.p_agrupar?.valor?:null;
p_visao            = parametros.p_visao?.selecionado?.valor?:null;
p_numeroReceita    = parametros.p_numeroReceita?.valor?:null;
p_natureza         = parametros.p_natureza?.valor?:null;
p_tipoRecurso      = parametros.p_tipoRecurso?.selecionado?.valor?:null;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:nulo;
p_nivelRecurso     = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null;
p_conteudoNivel    = parametros.p_conteudoNivel?.selecionados?.valor?:null;
p_recurso          = parametros.p_recurso?.selecionados?.valor?:null;
p_movimento        = parametros.p_movimento?.valor?:null;
p_contaBancaria    = parametros.p_contaBancaria?.selecionados?.valor?:[];
p_deducao          = parametros.p_deducao?.valor?:null;
codigoAssinatura   = parametros.codigoAssinatura?.selecionado?.valor?:null;
p_camposComplementares = parametros.p_colunasComplementares?.selecionados.valor?:[];
p_credor           = parametros.p_credor?.valor?:[];
p_marcador         = parametros.p_marcador?.selecionados?.valor?:null;
p_loteMarcador     = parametros.p_loteMarcador?.selecionados?.valor?:null;
p_organograma      = parametros.p_organograma?.selecionados?.valor?:[];
p_integracao       = parametros.p_integracao?.selecionado?.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null 

mostrarCredor = "N";
mostrarContabancaria = "N";
credor = "";
contaBancaria = "";
isAgrupadorCredor = false;

if(p_agrupar){
  p_agrupar = p_agrupar.split(",");
}

if('contaBancaria' in p_camposComplementares){
  mostrarContabancaria = "S";
}

if('credor' in p_camposComplementares){
  mostrarCredor = "S";
}

if('CREDOR' in p_agrupar){
  isAgrupadorCredor = true;
}

configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);
mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)		

mapDados = [:];
listaIdsAltOrcamentaria = [];
listaIdsArrecadacao = [];
listaIdsAnlArrecadacao = [];
listaIdsDevolucao = [];
listaIdsLiquidacao = [];
listaIdsPagamento = [];
listaIdsDespesaExtra = [];
listaIdsAnlLiquidacao = [];
listaIdsAnlPagamento = [];
listaIdsAnlDespesaExtra = [];
listaCredoresBuscados = [:];
listaContasBuscados = [:];
cacheContasBancarias = [:];


def setAgrupamentos = { grupo, dados ->
  aux = [
    grupo1: null,
    descGrupo1: null,
    agrupador1: null,
    grupo2: null,
    descGrupo2: null,
    agrupador2: null,
    grupo3: null,
    descGrupo3: null,
    agrupador3: null
  ]

  getValor = { a, b ->
    log = []
    switch(a){
      case "REC": log = [ numero: b.recurso, descricao: (" - " + b.descricaoRecurso), agrupador: "Recurso" ]; break;
      case "DATA": log = [ numero: b.dataMovimento, descricao: "", agrupador: "Data" ]; break;
      case "CREDOR": log = [ numero: b?.credor?:"Credor não informado", descricao: "", agrupador: "Credor" ]; break;
    }
    return log
  }

  grupo.eachWithIndex{ k, v ->
    valores = getValor(k,dados)
    posicao = (v+1);
    aux["grupo$posicao"] = valores.numero
    aux["descGrupo$posicao"] = valores.descricao
    aux["agrupador$posicao"] = valores.agrupador
  }

  return aux
}


def buscaCredor(params){
  idCredor = params.id;
  credor = "";

  if(idCredor) {
    Dados.contabilidade.v1.credores.busca(
      criterio: "id = $idCredor",
      campos: "nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)), tipo"
    ).each{
      if(it.tipo == 'FISICA'){
        credor = "${utilitarios.formatacoesUtilitarias("CPF",it.credorFisica.pessoaFisica.cpf)} - ${it.nome}"
      }else if(it.tipo == 'JURIDICA'){
        credor = "${utilitarios.formatacoesUtilitarias("CNPJ",it.credorJuridica.pessoaJuridica.cnpj)} - ${it.nome}"
      }
    }
  }

  if(p_credor) {
    listaCredoresBuscados[params.chaveLista] = [
      idCredor: idCredor,
      nome: credor,
      valido: idCredor in p_credor ? true : false,
      idRegistro: params.chaveLista.idRegistro,
      tipoRegistro: params.chaveLista.tipoRegistro
    ]
  }else {
    listaCredoresBuscados[chaveLista] = [
      idCredor: idCredor,
      nome: credor,
      valido: true,
      idRegistro: params.chaveLista.idRegistro,
      tipoRegistro: params.chaveLista.tipoRegistro
    ]
  }
}


def buscaCredorRegistro(params){

  chaveLista = [
    idRegistro: params.idRegistro,
    tipoRegistro: params.tipoRegistro
  ]

  switch(params.tipoRegistro){
    case "ARRECADACAO_ORCAMENTARIA":
      if(!listaCredoresBuscados[chaveLista]){
        idCredor = Dados.contabilidade.v1.receitas.arrecadacoesOrcamentarias.busca(
          criterio: "arrecadacao.id = ${params.idRegistro} and entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio",
          campos: "credor.id",
          primeiro: true
        )?.credor.id
        buscaCredor([id:idCredor?:0, chaveLista: chaveLista])
      }
      return listaCredoresBuscados[chaveLista]
    break;
    case "ANULACAO_ARRECADACAO_ORCAMENTARIA":
      if(!listaCredoresBuscados[chaveLista]){
        idArrecadacao = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias.busca(
          campos: "arrecadacao.id", criterio: "arrecadacao.entidade.id = $p_entidadeId and arrecadacao.exercicio.ano = $p_exercicio and id = $params.idRegistro", primeiro: "true"
        )?.arrecadacao?.id?:0
        return buscaCredorRegistro([idRegistro: idArrecadacao, tipoRegistro: "ARRECADACAO_ORCAMENTARIA"])
      }else{
        return listaCredoresBuscados[chaveLista]
      }
    break;
    case "DEVOLUCAO_RECEITA":
      if(!listaCredoresBuscados[chaveLista]){
        idCredor = Dados.contabilidade.v1.devolucoesReceitas.busca(
          criterio: "id = ${params.idRegistro} and entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio",
          campos: "credor.id",
          primeiro: "true"
        )?.credor?.id?:0
        buscaCredor([id:idCredor?:0, chaveLista: chaveLista])
      }
      return listaCredoresBuscados[chaveLista]
    break;
    case "LIQUIDACAO":
      if(!listaCredoresBuscados[chaveLista]){
        idCredor = Dados.contabilidade.v1.liquidacoesEmpenhos.busca(
          criterio: "id = ${params.idRegistro} and entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio",
          campos: "empenho.credor.id",
          primeiro: "true"
        )?.empenho?.credor?.id?:0
        buscaCredor([id:idCredor?:0, chaveLista: chaveLista])
      }
      return listaCredoresBuscados[chaveLista]
    break;
    case "PAGAMENTO":
      if(!listaCredoresBuscados[chaveLista]){
        idCredor = Dados.contabilidade.v1.pagamentosEmpenhos.busca(
          criterio: "id = ${params.idRegistro} and entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio",
          campos: "empenho.credor.id",
          primeiro: "true"
        )?.empenho?.credor?.id?:0
        buscaCredor([id:idCredor?:0, chaveLista: chaveLista])
      }
      return listaCredoresBuscados[chaveLista]
    break;
    case "DESPESA_EXTRA":
      if(!listaCredoresBuscados[chaveLista]){
        idCredor = Dados.contabilidade.v1.despesasExtras.busca(
          criterio: "id = ${params.idRegistro} and entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio",
          campos: "credor.id",
          primeiro: "true"
        )?.credor?.id?:0
        buscaCredor([id:idCredor?:0, chaveLista: chaveLista])
      } 
      return listaCredoresBuscados[chaveLista]
    break;
    case "ANULACAO_LIQUIDACAO":
      if(!listaCredoresBuscados[chaveLista]){
        idArrecadacao = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(
          campos: "liquidacao.id", criterio: "liquidacao.entidade.id = $p_entidadeId and liquidacao.exercicio.ano = $p_exercicio and id = $params.idRegistro", primeiro: "true"
        )?.liquidacao?.id?:0
        return buscaCredorRegistro([idRegistro: idArrecadacao, tipoRegistro: "LIQUIDACAO"])
      }else{
        return listaCredoresBuscados[chaveLista]
      }
    break;
    case "ANULACAO_PAGAMENTO":
      if(!listaCredoresBuscados[chaveLista]){
        idArrecadacao = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(
          campos: "pagamento.id", criterio: "pagamento.entidade.id = $p_entidadeId and pagamento.exercicio.ano = $p_exercicio and id = $params.idRegistro", primeiro: "true"
        )?.pagamento?.id?:0
        return buscaCredorRegistro([idRegistro: idArrecadacao, tipoRegistro: "PAGAMENTO"])
      }else{
        return listaCredoresBuscados[chaveLista]
      }
    break;
    case "ANULACAO_DESPESA_EXTRA":
      if(!listaCredoresBuscados[chaveLista]){
        idArrecadacao = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(
          campos: "despesaExtra.id", criterio: "despesaExtra.entidade.id = $p_entidadeId and despesaExtra.exercicio.ano = $p_exercicio and id = $params.idRegistro", primeiro: "true"
        )?.despesaExtra?.id?:0
        return buscaCredorRegistro([idRegistro: idArrecadacao, tipoRegistro: "DESPESA_EXTRA"])
      }else{
        return listaCredoresBuscados[chaveLista]
      }
    break;
    case "RECEITA_INICIAL":
      if(!listaCredoresBuscados[chaveLista]){
        listaCredoresBuscados[chaveLista] = [
          idCredor: 0,
          nome: "",
          valido: true,
          idRegistro: params.idRegistro,
          tipoRegistro: params.tipoRegistro
        ]
      }
      return listaCredoresBuscados[chaveLista]
    break;
    case "ALTERACAO_ORCAMENTARIA_RECEITA":
      if(!listaCredoresBuscados[chaveLista]){
        listaCredoresBuscados[chaveLista] = [
          idCredor: 0,
          nome: "",
          valido: true,
          idRegistro: params.idRegistro,
          tipoRegistro: params.tipoRegistro
        ]
      }
      return listaCredoresBuscados[chaveLista]
    break;
    default:
      return [valido: true, nome: "$params"]
    break;
  }

  return credor
}


def buscaContaBancariaRegistro(params){

  chaveLista = [
    idRegistro: params.idRegistro,
    tipoRegistro: params.tipoRegistro
  ]

  switch(params.tipoRegistro) {
    case "ARRECADACAO_ORCAMENTARIA":
      if(!listaContasBuscados[chaveLista]) {
        idConta = Dados.contabilidade.v1.arrecadacoesOrcamentarias.busca(
          criterio: "id = ${params.idRegistro}",
          campos: "contaBancariaEntidade.id",
          primeiro: true
        )?.contaBancariaEntidade?.id?:0

        if(idConta == 0 && p_contaBancaria != []) {
          listaContasBuscados[chaveLista] = [valido: false, conta: contaBancaria]
        }else if(idConta == 0 && p_contaBancaria == []) {
          listaContasBuscados[chaveLista] = [valido: true, conta: contaBancaria]
        }else if(idConta != 0 && (params.idRegistro in p_contaBancaria)){
          listaContasBuscados[chaveLista] = [valido: true, conta: buscaContaBancaria([idConta: idConta, tipoConta: "CONTA_ENTIDADE"])]
        }else{
          listaContasBuscados[chaveLista] = [valido: false, conta: buscaContaBancaria([idConta: idConta, tipoConta: "CONTA_ENTIDADE"])]
        }

      }
      return listaContasBuscados[chaveLista]
    break;
    case "ANULACAO_ARRECADACAO_ORCAMENTARIA":
      if(!listaContasBuscados[chaveLista]){
        idArrecadacao = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias.busca(
          campos: "arrecadacao(id)",
          criterio: "id = ${params.idRegistro}",
          primeiro: true
        )?.arrecadacao?.id?:0

        listaContasBuscados[chaveLista] = buscaContaBancariaRegistro([idRegistro: idArrecadacao, tipoRegistro: "ARRECADACAO_ORCAMENTARIA"])
      }
      return listaContasBuscados[chaveLista]
    break;
    case "DEVOLUCAO_RECEITA":
      if(!listaContasBuscados[chaveLista]){
        idConta = 0
        tipoConta = ''
        Dados.contabilidade.v1.devolucoesReceitas.busca(
          criterio: "id = ${params.idRegistro} and entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio",
          campos: "baixa.contaBancariaCredor.id.contaId, baixa.contaBancariaEntidade.id"
        ).each{
          if(it.baixa.contaBancariaCredor.id.contaId){
            idConta = it.baixa.contaBancariaCredor.id.contaId
            tipoConta = "CONTA_CREDOR"
          }else if(it.baixa.contaBancariaEntidade.id){
            idConta = it.baixa.contaBancariaEntidade.id
            tipoConta = "CONTA_ENTIDADE"
          }
        }

        if(idConta == 0 && p_contaBancaria != []) {
          listaContasBuscados[chaveLista] = [valido: false, conta: contaBancaria]
        }else if(idConta == 0 && p_contaBancaria == []) {
          listaContasBuscados[chaveLista] = [valido: true, conta: contaBancaria]
        }else if(idConta != 0 && (params.idRegistro in p_contaBancaria)){
          listaContasBuscados[chaveLista] = [valido: true, conta: buscaContaBancaria([idConta: idConta, tipoConta: tipoConta])]
        }else{
          listaContasBuscados[chaveLista] = [valido: false, conta: buscaContaBancaria([idConta: idConta, tipoConta: tipoConta])]
        }
      }
      return listaContasBuscados[chaveLista]
    break;
    case "LIQUIDACAO":
      if(!listaContasBuscados[chaveLista]){
        idConta = Dados.contabilidade.v1.liquidacoesEmpenhos.busca(
          criterios: "id = ${params.idRegistro} and entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio",
          campos: "empenho.contaBancariaCredor.id.contaId",
          primeiro: true
        )?.empenho?.contaBancariaCredor?.id?.contaId?:0

        if(idConta == 0 && p_contaBancaria != []) {
          listaContasBuscados[chaveLista] = [valido: false, conta: contaBancaria]
        }else if(idConta == 0 && p_contaBancaria == []) {
          listaContasBuscados[chaveLista] = [valido: true, conta: contaBancaria]
        }else if(idConta != 0 && (params.idRegistro in p_contaBancaria)){
          listaContasBuscados[chaveLista] = [valido: true, conta: buscaContaBancaria([idConta: idConta, tipoConta: "CONTA_CREDOR"])]
        }else{
          listaContasBuscados[chaveLista] = [valido: false, conta: contaBancaria]
        }
      }
      return listaContasBuscados[chaveLista]
    break;
    case "PAGAMENTO":
      if(!listaContasBuscados[chaveLista]){
        fonteExtratoRecursos = Dados.contabilidade.v1.extratoRecursos;
        filtroExtratoRecursos = "idRegistro = ${params.idRegistro} and entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio and recurso.id = ${params.recurso} and valor = ${params.valor}"        
        dadosExtratoRecursos = fonteExtratoRecursos.busca(criterio: filtroExtratoRecursos,campos: "contaBancariaEntidade.id")        
        for(itemExtratoRecursos in dadosExtratoRecursos) {          
        	idConta = itemExtratoRecursos.contaBancariaEntidade.id
            continue
        }

        if(idConta == 0 && p_contaBancaria != []) {
          listaContasBuscados[chaveLista] = [valido: false, conta: contaBancaria]
        }else if(idConta == 0 && p_contaBancaria == []) {
          listaContasBuscados[chaveLista] = [valido: true, conta: contaBancaria]
        }else if(idConta != 0 && (params.idRegistro in p_contaBancaria)){
          listaContasBuscados[chaveLista] = [valido: true, conta: buscaContaBancaria([idConta: idConta, tipoConta: "CONTA_ENTIDADE"])]
        }else{
          listaContasBuscados[chaveLista] = [valido: false, conta: buscaContaBancaria([idConta: idConta, tipoConta: "CONTA_ENTIDADE"])]
        }
      };
      return listaContasBuscados[chaveLista]
    break;
    case "DESPESA_EXTRA":
      if(!listaContasBuscados[chaveLista]){
        idConta = 0
        tipoConta = ''
        Dados.contabilidade.v1.despesasExtras.busca(
          criterio: "id = ${params.idRegistro} and entidade.id = $p_entidadeId and exercicio.ano = $p_exercicio",
          campos: "baixa.contaBancariaCredor.id.contaId, baixa.contaBancariaEntidade.id"
        ).each{
          if(it.baixa.contaBancariaCredor.id.contaId){
            idConta = it.baixa.contaBancariaCredor.id.contaId
            tipoConta = "CONTA_CREDOR"
          }else if(it.baixa.contaBancariaEntidade.id){
            idConta = it.baixa.contaBancariaEntidade.id
            tipoConta = "CONTA_ENTIDADE"
          }
        }

        if(idConta == 0 && p_contaBancaria != []) {
          listaContasBuscados[chaveLista] = [valido: false, conta: contaBancaria]
        }else if(idConta == 0 && p_contaBancaria == []) {
          listaContasBuscados[chaveLista] = [valido: true, conta: contaBancaria]
        }else if(idConta != 0 && (params.idRegistro in p_contaBancaria)){
          listaContasBuscados[chaveLista] = [valido: true, conta: buscaContaBancaria([idConta: idConta, tipoConta: tipoConta])]
        }else{
          listaContasBuscados[chaveLista] = [valido: false, conta: buscaContaBancaria([idConta: idConta, tipoConta: tipoConta])]
        }
      };
    return listaContasBuscados[chaveLista]
    break;
    case "ANULACAO_LIQUIDACAO":
      idDespesaExtra = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(
        criterio: "id = ${params.idRegistro} and anulacao.exercicio.ano = $p_exercicio and anulacao.entidade.id = $p_entidadeId",
        campos: "liquidacao.id",
        primeiro: true
      )?.liquidacao.id
      return buscaContaBancariaRegistro([idRegistro: idDespesaExtra, tipoRegistro: "LIQUIDACAO"])
    break;
    case "ANULACAO_DESPESA_EXTRA":
      idDespesaExtra = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(
        criterio: "id = ${params.idRegistro} and anulacao.exercicio.ano = $p_exercicio and anulacao.entidade.id = $p_entidadeId",
        campos: "despesaExtra(id)",
        primeiro: true
      ).despesaExtra.id
      return buscaContaBancariaRegistro([idRegistro: idDespesaExtra, tipoRegistro: "DESPESA_EXTRA"])
    break;
    case "RECEITA_INICIAL":
      if(!listaContasBuscados[chaveLista]) {
        if(p_contaBancaria == [] && (p_movimento in ["RECEITA_INICIAL"] || p_movimento == [])){
          listaContasBuscados[chaveLista] = [valido: true, conta: ""]
        }else{
          listaContasBuscados[chaveLista] = [valido: false, conta: ""]
        }
      }
      return listaContasBuscados[chaveLista]
    break;
    case "ALTERACAO_ORCAMENTARIA_RECEITA":
      if(!listaContasBuscados[chaveLista]) {
        if(p_contaBancaria == [] && (p_movimento in ["ALTERACAO_ORCAMENTARIA_RECEITA"] || p_movimento == [])){
          listaContasBuscados[chaveLista] = [valido: true, conta: ""]
        }else{
          listaContasBuscados[chaveLista] = [valido: false, conta: ""]
        }
      }
      return listaContasBuscados[chaveLista]
    break;
    default:
      return [valido: true, nome: "nao buscado para o tipo $params.tipoRegistro"]
    break;
  }

}


def buscaContaBancaria(params){
  switch(params.tipoConta){
    case "CONTA_CREDOR":
      if(!cacheContasBancarias[params.idConta]){
        Dados.contabilidade.v1.contasBancarias.busca(
          criterio: "id = ${params.idConta}",
          campos: "banco(nome), agencia(numeroAgencia, digitoAgencia), numero, digito"
        ).each{
          contaBancaria = "$it.banco.nome $it.agencia.numeroAgencia "
          if(it.agencia.digitoAgencia){
            contaBancaria += "-$it.agencia.digitoAgencia "
          }
          contaBancaria += " $it.numero"
          if(it.digito){
            contaBancaria += "-$it.digito"
          }
          cacheContasBancarias[params.idConta] = contaBancaria
        }
      }
      return cacheContasBancarias[params.idConta]
    break;
    case "CONTA_ENTIDADE":
      if(!cacheContasBancarias[params.idConta]){
        Dados.contabilidade.v1.contasBancariasEntidades.busca(
          criterio: "id = ${params.idConta} and entidade.id = $p_entidadeId",
          campos: "descricao, conta(banco(nome), agencia(digitoAgencia, numeroAgencia))"
        ).each{
          contaBancaria = "$it.conta.banco.nome $it.conta.agencia.numeroAgencia"
          if(it.conta.agencia.digitoAgencia){
            contaBancaria += "-$it.conta.agencia.digitoAgencia "
          }
          contaBancaria += " $it.descricao"
          cacheContasBancarias[params.idConta] = contaBancaria
        }
      }
      return cacheContasBancarias[params.idConta]
    break;
    default:
      return ""
    break;
  }
}

listaArrecadacoes = [];
listaAnulacoes = [];
buscaArrecadacoesIntegracao = {

  //Arrecadações  
  fonteArrecadacoesOrcamentarias = Dados.contabilidade.v1.arrecadacoesOrcamentarias;
  filtroArrecadacoesOrcamentarias = "exercicio.ano = $p_exercicio and entidade.id in ($p_entidadeId)"
  if(p_dataInicial){ filtroArrecadacoesOrcamentarias += " and data >= ${p_dataInicial.format('yyyy-MM-dd')}" }
  if(p_dataFinal){ filtroArrecadacoesOrcamentarias += " and data <= ${p_dataFinal.format('yyyy-MM-dd')}" }
  if(p_contaBancaria){ filtroArrecadacoesOrcamentarias += " and contaBancariaEntidade.id in (${p_contaBancaria.join(",")})" }  
  
  dadosArrecadacoesOrcamentarias = fonteArrecadacoesOrcamentarias.busca(criterio: filtroArrecadacoesOrcamentarias,campos: "origemIntegracao, id")
  
  percorrer(dadosArrecadacoesOrcamentarias) { itemArrecadacoesOrcamentarias ->
    if((p_integracao == "S" && itemArrecadacoesOrcamentarias.origemIntegracao == false) || (p_integracao == "N" && itemArrecadacoesOrcamentarias.origemIntegracao)) { continuar() }
    listaArrecadacoes << itemArrecadacoesOrcamentarias.id
  }
  
  //Anulações 
  fonteArrecadacoesOrcamentarias = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias;
  filtroArrecadacoesOrcamentarias = "anulacao.exercicio.ano = $p_exercicio and anulacao.entidade.id in ($p_entidadeId)"
  if(p_dataInicial){ filtroArrecadacoesOrcamentarias += " and anulacao.data >= ${p_dataInicial.format('yyyy-MM-dd')}" }
  if(p_dataFinal){ filtroArrecadacoesOrcamentarias += " and anulacao.data <= ${p_dataFinal.format('yyyy-MM-dd')}" }
  
  dadosArrecadacoesOrcamentarias = fonteArrecadacoesOrcamentarias.busca(criterio: filtroArrecadacoesOrcamentarias,campos: "origemIntegracao, anulacao(id)")
  
  percorrer(dadosArrecadacoesOrcamentarias) { itemArrecadacoesOrcamentarias ->
    if((p_integracao == "S" && itemArrecadacoesOrcamentarias.origemIntegracao == false) || (p_integracao == "N" && itemArrecadacoesOrcamentarias.origemIntegracao)) { continuar() }
    listaAnulacoes << itemArrecadacoesOrcamentarias.anulacao.id
  }

  return [listaArrecadacoes: listaArrecadacoes, listaAnulacoes: listaAnulacoes]
}


if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!");
}
if(p_recurso != null && p_conteudoNivel != null){
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!");
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!");
}


if(p_movimento){
  p_movimento = p_movimento.replace("ANL_RETENCAO","ANULACAO_LIQUIDACAO,ANULACAO_PAGAMENTO,ANULACAO_DESPESA_EXTRA").replace("RETENCAO","LIQUIDACAO,PAGAMENTO,DESPESA_EXTRA");
  p_movimento = p_movimento.toString().replace(",","','").expressao(~/[\[\]]/).substituirPor("");
}

if(p_integracao){
  buscaArrecadacoesIntegracao();
}

fonteExtratoReceitas = Dados.contabilidade.v1.registrosExtratoReceitas;
camposExtratoReceitas = "id, idRegistro, tipoRegistro, tipoRegistroDetalhamento, data, valor, entidade(id,nome), receita(id,numero), "
camposExtratoReceitas += " recurso(id,numero,descricao), deducaoReceitaExercicio.deducaoReceita(id,descricao,tipo), naturezaReceita(id,numero,descricao)"
criterioExtratoReceitas = "exercicio.ano = $p_exercicio and entidade.id in ($p_entidadeId)";

if(p_visao == "RE"){
  if(p_movimento){
    criterioExtratoReceitas += " and tipoRegistro in ('$p_movimento')";
  }else{
    criterioExtratoReceitas += " and tipoRegistro in ('ARRECADACAO_ORCAMENTARIA','ANULACAO_ARRECADACAO_ORCAMENTARIA','DEVOLUCAO_RECEITA','LIQUIDACAO','ANULACAO_LIQUIDACAO','PAGAMENTO','ANULACAO_PAGAMENTO','DESPESA_EXTRA','ANULACAO_DESPESA_EXTRA')";
  }
}else if(p_visao == "PR"){
  if(p_movimento){
    criterioExtratoReceitas += " and tipoRegistro in ('$p_movimento')";
  }
}

if(p_dataInicial){
  p_dataInicial = p_dataInicial.format("yyyy-MM-dd");
  criterioExtratoReceitas += " and dataMovimentacao >= $p_dataInicial";
}
if(p_dataFinal){
  p_dataFinal = p_dataFinal.format("yyyy-MM-dd");
  criterioExtratoReceitas += " and dataMovimentacao <= $p_dataFinal";
}

if(p_numeroReceita){
  p_numeroReceita = p_numeroReceita.toString().expressao(~/[\[\]\"]/).substituirPor("");
  criterioExtratoReceitas += " and receita.numero in ($p_numeroReceita)";
}

if(p_natureza){
  p_natureza = p_natureza.replace("?", "_")
  natureza = p_natureza.split(",");
  criterioExtratoReceitas += " and (";
  index = 0;
  for(item in natureza){
    if(index == 0){
      criterioExtratoReceitas += "naturezaReceita.numero like '$item%'";
    }else{
      criterioExtratoReceitas +=" or naturezaReceita.numero like '$item%'";
    }
    index++
  }
  criterioExtratoReceitas += ")";
}

if(p_tipoRecurso == "ORDINARIO"){
  criterioExtratoReceitas += " and recurso.tipo = 'ORDINARIO'";
}else if(p_tipoRecurso == "VINCULADO"){
  criterioExtratoReceitas += " and recurso.tipo = 'VINCULADO'";
}

if(p_categoriaRecurso == 'PRINCIPAL'){
  criterioExtratoReceitas += " and recurso.superavitFinanceiro = false"
}else if(p_categoriaRecurso == 'SUPERAVIT'){
  criterioExtratoReceitas += " and recurso.superavitFinanceiro = true"
}


filtroList = [];
idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $p_exercicio", primeiro : true)?.configRecurso?.id?:null
niveisRecurso = [];
if(p_conteudoNivel != null){
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!")
  }
  niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigRecurso"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudoNivel){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }

  def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
  def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
  for(it in p_conteudoNivel){
    def aux = nvRecurso.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
  criterioExtratoReceitas += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')})"
}

if(p_recurso){
  p_recurso = p_recurso.toString().expressao(~/[\[\]]/).substituirPor("");
  criterioExtratoReceitas += " and recurso.id in ($p_recurso)";
}

if(p_deducao){
  p_deducao = p_deducao.toString().expressao(~/[\[\]]/).substituirPor("");
  listaIdDeducao = [];
  fonteDeducoesRecExe = Dados.contabilidade.v1.deducoesReceitasExercicio;
  camposDeducoesRecExe = "deducaoReceita(id, descricao, tipo)"
  filtroDeducoesRecExe = "id in ($p_deducao)"
  dadosDeducoesRecExe = fonteDeducoesRecExe.busca(campos:camposDeducoesRecExe,
                                                  criterio: filtroDeducoesRecExe)
  for(itemDeducoesReceita in dadosDeducoesRecExe){
    listaIdDeducao << itemDeducoesReceita.deducaoReceita.id;
  }
  listaIdDeducao = listaIdDeducao.unique();
  listaIdDeducao = listaIdDeducao.toString().expressao(~/[\[\]]/).substituirPor("");
  criterioExtratoReceitas += " and deducaoReceita.id in ($listaIdDeducao)";
}

if(p_marcador){
  p_marcador = p_marcador.join(",").replaceAll(",","','");
  criterioExtratoReceitas += " and naturezaReceita.marcador.descricao in ('$p_marcador')"
}

if(p_loteMarcador){
  p_loteMarcador = p_loteMarcador.join(",").replaceAll(",","','");
  criterioExtratoReceitas += " and naturezaReceita.marcador.lote in ('$p_loteMarcador')"
}

if(p_organograma){
  idOrganograma = idOrganograma.id;
  p_organograma = p_organograma.sort{it}
  p_organograma_aux = "";

  criterioExtratoReceitas += " and (";
    for(item in p_organograma){
      if(p_organograma_aux != ""){p_organograma_aux += ","}
      p_organograma_aux += "'$item'"
    }
    
    fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
    camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
    criterioConfigOrganograma = "configuracao.id = $idOrganograma and numero in ($p_organograma_aux)"
    
    //percorre a fonte de organogramas para identificar o numero formatado
    def index = 0
    for(configOrganograma in fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){
      for(item in p_organograma){
        if(configOrganograma.numero == item){
          numOrganograma = configOrganograma.numeroFormatadoReduzido;
          o =  Caracteres.substituir(numOrganograma,".", "");
          if(index == 0){
            criterioExtratoReceitas += "receita.organograma.numero like '$o%'";
          } else {
            criterioExtratoReceitas +=" or receita.organograma.numero like '$o%'";
          }
          break;
        }
        index++
	  }
    }
    criterioExtratoReceitas += ")";
}

ordenacaoExtratoReceitas = "entidade.id,dataMovimentacao asc";

dadosExtratoReceitas = fonteExtratoReceitas.busca(campos: camposExtratoReceitas,
                                                  criterio: criterioExtratoReceitas,
                                                  ordenacao: ordenacaoExtratoReceitas)

for(item in dadosExtratoReceitas){

  entidadeNome = item.entidade.nome;
  dataMovimento = item.data.format("dd/MM/yyyy");
  dateMovimento = item.data;
  tipoMovimento = "";
  receita = item?.receita?.numero?:"";
  naturezaReceita = utilitarios.formatarCampo(mascaraNaturezaReceita,item.naturezaReceita.numero);
  descricaoNaturezaReceita = item.naturezaReceita.descricao;
  recurso = utilitarios.formatarCampo(mascaraRecurso,item.recurso.numero);
  descricaoRecurso = item.recurso.descricao;
  deducao = item?.deducaoReceitaExercicio?.deducaoReceita?.descricao?:"";
  historico = "";
  vlPrevisto = 0.0;
  vlRealizado = 0.0;

  tipoRegistro = item.tipoRegistro.key;
  tipoRegistroDetalhamento = item.tipoRegistroDetalhamento.key;

  infoCredor = [valido: true, nome: ""]
  infoContaBancaria = [valido: true, conta: ""]
  chaveBusca = [idRegistro: item.idRegistro, tipoRegistro: tipoRegistro, recurso: item.recurso.id, valor: item.valor]

  if(p_contaBancaria || mostrarContabancaria == "S"){
    infoContaBancaria = buscaContaBancariaRegistro(chaveBusca);
  }

  if(p_credor || isAgrupadorCredor || mostrarCredor == "S"){
    infoCredor = buscaCredorRegistro(chaveBusca);
  }

  credor = infoCredor.nome;
  contaBancaria = infoContaBancaria.conta;
  ordemMovimento = 0;

  switch(tipoRegistro){
    case "RECEITA_INICIAL":
      tipoMovimento = "Previsão";
      ordemMovimento = 1;
      vlPrevisto = item.valor;
      if(tipoRegistroDetalhamento == "DEDUCAO_RECEITA_INICIAL"){
        ordemMovimento = 2;
        vlPrevisto = (item.valor * -1);
      }
    break;
    case "ALTERACAO_ORCAMENTARIA_RECEITA":
      tipoMovimento = "Alteração orçamentária";
      ordemMovimento = 3;
      vlPrevisto = item.valor;
      switch(tipoRegistroDetalhamento){
        case "ALTERACAO_ORCAMENTARIA_AUMENTATIVA": 
          ordemMovimento = 4; 
        break;
        case "ALTERACAO_ORCAMENTARIA_DIMINUTIVA": 
          ordemMovimento = 5; 
          vlPrevisto = (item.valor * -1);
        break;
        case "DEDUCAO_ALTERACAO_ORCAMENTARIA_AUMENTATIVA": 
          ordemMovimento = 6; 
          vlPrevisto = (item.valor * -1);
        break;
        case "DEDUCAO_ALTERACAO_ORCAMENTARIA_DIMINUTIVA": 
          ordemMovimento = 7; 
        break;
      }
      listaIdsAltOrcamentaria << item.idRegistro;
    break;
    case "ARRECADACAO_ORCAMENTARIA":
      if(p_integracao && item.idRegistro in listaArrecadacoes == false){ continue; }
      if(infoCredor.valido == true){
        listaIdsArrecadacao << item.idRegistro;
        tipoMovimento = "Arrecadação";
        ordemMovimento = 8;
        vlRealizado = item.valor;
        if(tipoRegistroDetalhamento == "ARRECADACAO_DEDUCAO"){
          ordemMovimento = 9;
          vlRealizado = (item.valor * -1);
        }
      }
    break;
    case "ANULACAO_ARRECADACAO_ORCAMENTARIA":
      if(p_integracao && item.idRegistro in listaAnulacoes == false){ continue; }
      if(infoCredor.valido == true){
        listaIdsAnlArrecadacao << item.idRegistro;
      }
      tipoMovimento = "Anulação de arrecadação";
      ordemMovimento = 10;
      vlRealizado = (item.valor * -1);
      if(tipoRegistroDetalhamento == "ANULACAO_ARRECADACAO_DEDUCAO"){
        ordemMovimento = 11;
        vlRealizado = item.valor;
      }
    break;
    case "DEVOLUCAO_RECEITA":
      if(infoCredor.valido == true){
        listaIdsDevolucao << item.idRegistro;
      }
      tipoMovimento = "Devolução";
      ordemMovimento = 12;
      vlRealizado = (item.valor * -1);
    break;
    case "LIQUIDACAO":
      if(infoCredor.valido == true){
        listaIdsLiquidacao << item.idRegistro;
      }
      tipoMovimento = "Retenção (Liquidação)";
      ordemMovimento = 13;
      vlRealizado = item.valor;
    break;
    case "PAGAMENTO":
      if(infoCredor.valido == true){
        listaIdsPagamento << item.idRegistro;
      }
      tipoMovimento = "Retenção (Pagamento)";
      ordemMovimento = 15;
      vlRealizado = item.valor;
    break;
    case "DESPESA_EXTRA":
      if(infoCredor.valido == true){
        listaIdsDespesaExtra << item.idRegistro;
      }
      tipoMovimento = "Retenção (Despesa extra)";
      ordemMovimento = 17;
      vlRealizado = item.valor;
    break;
    case "ANULACAO_LIQUIDACAO":
      if(infoCredor.valido == true){
        listaIdsAnlLiquidacao << item.idRegistro;
      }
      tipoMovimento = "Anulação de retenção (Liquidação)";
      ordemMovimento = 14;
      vlRealizado = item.valor;
      if(tipoRegistroDetalhamento == "ANULACAO_LIQUIDACAO_RETENCAO"){
        vlRealizado = (item.valor * -1);
      }
    break;
    case "ANULACAO_PAGAMENTO":
      if(infoCredor.valido == true){
          listaIdsAnlPagamento << item.idRegistro;
      }
      tipoMovimento = "Anulação de retenção (Pagamento)";
      ordemMovimento = 16;
      vlRealizado = item.valor;
      if(tipoRegistroDetalhamento == "ANULACAO_PAGAMENTO_RETENCAO"){
        vlRealizado = (item.valor * -1);
      }
    break;
    case "ANULACAO_DESPESA_EXTRA":
      if(infoCredor.valido == true){
        listaIdsAnlDespesaExtra << item.idRegistro;
      }
      tipoMovimento = "Anulação de retenção (Despesa extra)";
      ordemMovimento = 18;
      vlRealizado = item.valor;
      if(tipoRegistroDetalhamento == "ANULACAO_DESPESA_EXTRA_RETENCAO"){
        vlRealizado = (item.valor * -1);
      }
    break;
    default: tipoMovimento = "Não identificado"; break;
  }

  if(infoCredor.valido == true || (infoCredor.valido == false && mostrarCredor == "S")) {

    chave = [ id: item.id,
              idRegistro: item.idRegistro ]

    if(mapDados[chave]){
      mapDados[chave] = [
        entidadeNome: entidadeNome,
        dataMovimento: dataMovimento,
        dateMovimento: dateMovimento,
        tipoMovimento: tipoMovimento,
        ordemMovimento: ordemMovimento,
        receita: receita,
        naturezaReceita: naturezaReceita,
        descricaoNaturezaReceita: descricaoNaturezaReceita,
        recurso: recurso,
        descricaoRecurso: descricaoRecurso,
        deducao: deducao,
        historico: historico,
        tipoRegistro: tipoRegistro,
        tipoRegistroDetalhamento: tipoRegistroDetalhamento,
        vlPrevisto: vlPrevisto,
        vlRealizado: vlRealizado,
        credor: credor,
        contaBancaria: contaBancaria
      ];
    }else{
      mapDados[chave] = [
        entidadeNome: entidadeNome,
        dataMovimento: dataMovimento,
        dateMovimento: dateMovimento,
        tipoMovimento: tipoMovimento,
        ordemMovimento: ordemMovimento,
        receita: receita,
        naturezaReceita: naturezaReceita,
        descricaoNaturezaReceita: descricaoNaturezaReceita,
        recurso: recurso,
        descricaoRecurso: descricaoRecurso,
        deducao: deducao,
        historico: historico,
        tipoRegistro: tipoRegistro,
        tipoRegistroDetalhamento: tipoRegistroDetalhamento,
        vlPrevisto: vlPrevisto,
        vlRealizado: vlRealizado,
        credor: credor,
        contaBancaria: contaBancaria
      ];
    }
  }

} // Fim da iteração na fonte fonteExtratoReceitas

listaIdsAltOrcamentaria = listaIdsAltOrcamentaria.unique();
listaIdsArrecadacao = listaIdsArrecadacao.unique();
listaIdsAnlArrecadacao = listaIdsAnlArrecadacao.unique();
listaIdsDevolucao = listaIdsDevolucao.unique();
listaIdsLiquidacao = listaIdsLiquidacao.unique();
listaIdsPagamento = listaIdsPagamento.unique();
listaIdsDespesaExtra = listaIdsDespesaExtra.unique();
listaIdsAnlLiquidacao = listaIdsAnlLiquidacao.unique();
listaIdsAnlPagamento = listaIdsAnlPagamento.unique();
listaIdsAnlDespesaExtra = listaIdsAnlDespesaExtra.unique();

//Remove os registros que não possuem a conta bancária informada no parâmetro
def buscaExtrato = { ids, tipoRegistro, fator ->

  listaDescarte = [];

  fonteExtratoRecursos = Dados.contabilidade.v1.extratoRecursos;
  filtroExtratoRecursos = "exercicio.ano = $p_exercicio and entidade.id in ($p_entidadeId) and idRegistro in (${ids.join(',')}) and tipoRegistroDetalhamento in ('$tipoRegistro') and enquadramento = 'DISPONIVEL' and fator = '$fator'"
  dadosExtratoRecursos = fonteExtratoRecursos.busca(criterio: filtroExtratoRecursos, campos: "idRegistro,recurso.numero,valor,contaBancariaEntidade.id")

  for(itemExtratoRecursos in dadosExtratoRecursos) {
    if(String.valueOf(itemExtratoRecursos.contaBancariaEntidade.id) in p_contaBancaria == false){
      recurso = utilitarios.formatarCampo(mascaraRecurso,itemExtratoRecursos.recurso.numero);
      if(mapDados.find{it.key.idRegistro == itemExtratoRecursos.idRegistro && it.value.recurso == recurso}){
        listaDescarte << itemExtratoRecursos.idRegistro;
      }
    }
  }

  mapDados = mapDados.findAll{ it.key.idRegistro in listaDescarte == false }
}

// FAZ A BUSCA DAS ALTERAÇÕES ORÇAMENTÁRIAS
if(listaIdsAltOrcamentaria.size() > 0 ){

  for(ids in listaIdsAltOrcamentaria.collate(500)){

    idsAltOrcamentaria = ids.join(",");

    fonteAlteracoesOrcamentarias = Dados.contabilidade.v1.alteracoesOrcamentariasReceitas;
    camposAlteracoesOrcamentarias = "id, valor, finalidade, dataSancao, situacao";
    criterioAlteracoesOrcamentarias = "id in ($idsAltOrcamentaria)";

    dadosAlteracoesOrcamentarias = fonteAlteracoesOrcamentarias.busca(campos: camposAlteracoesOrcamentarias,
                                                                      criterio: criterioAlteracoesOrcamentarias)

    for(itemAlteracoesOrcamentarias in dadosAlteracoesOrcamentarias){

      idRegistro = itemAlteracoesOrcamentarias.id;
      historico = itemAlteracoesOrcamentarias.finalidade.expressao(~/\s/).substituirPor(" ");

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico
        ]

      }
    }
  }
}

// FAZ A BUSCA DAS ARRECADACOES ORCAMENTARIAS
if(listaIdsArrecadacao.size() > 0 ){

  for(ids in listaIdsArrecadacao.collate(500)){

    if(p_contaBancaria) { buscaExtrato(ids,'ARRECADACAO_ORCAMENTARIA_RECEITA','POSITIVO') }

    idsArrecadacao = ids.join(",");

    fonteArrecadacao = Dados.contabilidade.v1.arrecadacoesOrcamentarias;
    camposArrecadacao = "id, especificacao";
    criterioArrecadacao = "entidade.id in ($p_entidadeId) and id in ($idsArrecadacao)";

    dadosArrecadacao = fonteArrecadacao.busca(campos: camposArrecadacao,
                                              criterio: criterioArrecadacao)

    for(itemArrecadacao in dadosArrecadacao){

      idRegistro = itemArrecadacao.id;

      historico = itemArrecadacao.especificacao.expressao(~/\s/).substituirPor(" ");

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico
        ]

      }

    }

  }
}

// FAZ A BUSCA DAS ANULACOES DE ARRECADACOES ORCAMENTARIAS
if(listaIdsAnlArrecadacao.size() > 0 ){

  for(ids in listaIdsAnlArrecadacao.collate(500)){

    if(p_contaBancaria) { buscaExtrato(ids,'ANULACAO_ARRECADACAO_ORCAMENTARIA_RECEITA','NEGATIVO') }

    idsAnlArrecadacao = ids.join(",");

    fonteAnlArrecadacao = Dados.contabilidade.v1.anulacoes.arrecadacoesOrcamentarias;
    camposAnlArrecadacao = "id, anulacao.motivo";
    criterioAnlArrecadacao = "anulacao.entidade.id in ($p_entidadeId) and id in ($idsAnlArrecadacao)";

    dadosAnlArrecadacao = fonteAnlArrecadacao.busca(campos: camposAnlArrecadacao,
                                                    criterio: criterioAnlArrecadacao)

    for(itemAnlArrecadacao in dadosAnlArrecadacao){

      idRegistro = itemAnlArrecadacao.id;

      historico = itemAnlArrecadacao.anulacao.motivo.expressao(~/\s/).substituirPor(" ");

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico
        ]

      }
    }
  }
}

// FAZ A BUSCA DAS DEVOLUCOES
if(listaIdsDevolucao.size() > 0 ){

  for(ids in listaIdsDevolucao.collate(500)){

    if(p_contaBancaria) { buscaExtrato(ids,'DEVOLUCAO_RECEITA_RECEITA','NEGATIVO') }

    idsDevolucao = ids.join(",");

    fonteDevolucao = Dados.contabilidade.v1.devolucoesReceitas;
    camposDevolucao = "id, numeroCadastro.numero, finalidade";
    criterioDevolucao = "entidade.id in ($p_entidadeId) and id in ($idsDevolucao)";

    dadosDevolucao = fonteDevolucao.busca(campos: camposDevolucao,
                                          criterio: criterioDevolucao)

    for(itemDevolucao in dadosDevolucao){

      idRegistro = itemDevolucao.id;
      numeroDevolucao = itemDevolucao.numeroCadastro.numero;
      finalidade = itemDevolucao.finalidade.expressao(~/\s/).substituirPor(" ");

      historico = "Devolução de receita de nº $numeroDevolucao, $finalidade";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico
        ]

      }
    }
  }
}

// FAZ A BUSCA DAS LIQUIDACOES
if(listaIdsLiquidacao.size() > 0){

  for(ids in listaIdsLiquidacao.collate(500)){

    if(p_contaBancaria) { buscaExtrato(ids,'LIQUIDACAO_RETENCAO','POSITIVO') }

    idsLiquidacao = ids.join(",");

    fonteLiquidacoes = Dados.contabilidade.v1.liquidacoesEmpenhos;
    camposLiquidacoes = "id, numeroCadastro.numero";
    criterioLiquidacoes = "entidade.id in ($p_entidadeId) and id in ($idsLiquidacao)";

    dadosLiquidacoes = fonteLiquidacoes.busca(campos: camposLiquidacoes,
                                              criterio: criterioLiquidacoes)

    for(itemLiquidacoes in dadosLiquidacoes){

      idRegistro = itemLiquidacoes.id;
      numeroLiquidacao = itemLiquidacoes.numeroCadastro.numero;

      historico = "Retenção orçamentária na liquidação nº $numeroLiquidacao";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico
        ]

      }
    }
  }
}

// FAZ A BUSCA DOS PAGAMENTOS
if(listaIdsPagamento.size() > 0){

  for(ids in listaIdsPagamento.collate(500)){

    if(p_contaBancaria) { buscaExtrato(ids,'PAGAMENTO_RETENCAO','POSITIVO') } 

    idsPagamento = ids.join(",");

    fontePagamentos = Dados.contabilidade.v1.pagamentosEmpenhos;
    camposPagamentos = "id, numeroCadastro.numero";
    criterioPagamentos = "entidade.id in ($p_entidadeId) and id in ($idsPagamento)";

    dadosPagamentos = fontePagamentos.busca(campos: camposPagamentos,
                                            criterio: criterioPagamentos)

    for(itemPagamentos in dadosPagamentos){

      idRegistro = itemPagamentos.id;
      numeroPagamento = itemPagamentos.numeroCadastro.numero;

      historico = "Retenção orçamentária no pagamento nº $numeroPagamento";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico
        ]

      }
    }
  }
}

// FAZ A BUSCA DAS DESPESAS EXTRA
if(listaIdsDespesaExtra.size() > 0){

  for(ids in listaIdsDespesaExtra.collate(500)){

    if(p_contaBancaria) { buscaExtrato(ids,'DESPESA_EXTRA_RETENCAO','POSITIVO') } 

    idsDespesaExtra = ids.join(",");

    fonteDespesaExtra = Dados.contabilidade.v1.despesasExtras;
    camposDespesaExtra = "id, numeroCadastro.numero";
    criterioDespesaExtra = "entidade.id in ($p_entidadeId) and id in ($idsDespesaExtra)";

    dadosDespesaExtra = fonteDespesaExtra.busca(campos: camposDespesaExtra,
                                                criterio: criterioDespesaExtra)

    for (itemDespesaExtra in dadosDespesaExtra){

      idRegistro = itemDespesaExtra.id;
      numeroDespesaExtra = itemDespesaExtra.numeroCadastro.numero;

      historico = "Retenção orçamentária na despesa extra nº $numeroDespesaExtra";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico
        ]

      }
    }
  }
}

// FAZ A BUSCA DAS ANULAÇÕES DE LIQUIDACAO
if(listaIdsAnlLiquidacao.size() > 0){

  for(ids in listaIdsAnlLiquidacao.collate(500)){

    if(p_contaBancaria) { buscaExtrato(ids,'ANULACAO_LIQUIDACAO_RETENCAO','NEGATIVO') }

    idsAnlLiquidacao = ids.join(",");

    fonteAnlLiquidacoes = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
    camposAnlLiquidacoes = "id, numeroCadastro.numero";
    criterioAnlLiquidacoes = "anulacao.entidade.id in ($p_entidadeId) and id in ($idsAnlLiquidacao)";

    dadosAnlLiquidacoes = fonteAnlLiquidacoes.busca(campos: camposAnlLiquidacoes,
                                                    criterio: criterioAnlLiquidacoes)

    for(itemAnlLiquidacoes in dadosAnlLiquidacoes){

      idRegistro = itemAnlLiquidacoes.id;
      numeroAnulacao = itemAnlLiquidacoes.numeroCadastro.numero;

      historico = "Anulação de retenção orçamentária na anulação de liquidação nº $numeroAnulacao";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico
        ]

      }
    }
  }
}

// FAZ A BUSCA DAS ANULAÇÕES DE PAGAMENTO
if(listaIdsAnlPagamento.size() > 0){

  for(ids in listaIdsAnlPagamento.collate(500)){

    if(p_contaBancaria) { buscaExtrato(ids,'ANULACAO_PAGAMENTO_RETENCAO','NEGATIVO') } 

    idsAnlPagamento = ids.join(",");

    fonteAnlPagamentos = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
    camposAnlPagamentos = "id, numeroCadastro.numero, pagamento.empenho.id, pagamento.empenho.numeroCadastro.numero";
    criterioAnlPagamentos = "anulacao.entidade.id in ($p_entidadeId) and anulacao.id in ($idsAnlPagamento)";

    dadosAnlPagamentos = fonteAnlPagamentos.busca(campos: camposAnlPagamentos,
                                                  criterio: criterioAnlPagamentos)

    for(itemAnlPagamentos in dadosAnlPagamentos){

      idRegistro = itemAnlPagamentos.id;
      numeroAnulacao = itemAnlPagamentos.numeroCadastro.numero;

      historico = "Anulação de retenção orçamentária na anulação de pagamento nº $numeroAnulacao";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico
        ]

      }
    }
  }
}

// FAZ A BUSCA DAS ANULAÇÕES DE DESPESA EXTRA
if(listaIdsAnlDespesaExtra.size() > 0){

  for(ids in listaIdsAnlDespesaExtra.collate(500)){

    if(p_contaBancaria){ buscaExtrato(ids,'ANULACAO_DESPESA_EXTRA_RETENCAO','NEGATIVO') }

    idsAnlDespesaExtra = ids.join(",");

    fonteAnlDespesaExtra = Dados.contabilidade.v1.anulacoes.despesasExtras;
    camposAnlDespesaExtra = "id, numeroCadastro.numero";
    criterioAnlDespesaExtra = "anulacao.entidade.id in ($p_entidadeId) and id in ($idsAnlDespesaExtra)";

    dadosAnlDespesaExtra = fonteAnlDespesaExtra.busca(campos: camposAnlDespesaExtra,
                                                      criterio: criterioAnlDespesaExtra)

    for(itemAnlDespesaExtra in dadosAnlDespesaExtra){

      idRegistro = itemAnlDespesaExtra.id;
      numeroAnulacao = itemAnlDespesaExtra.numeroCadastro.numero;

      historico = "Anulação de retenção orçamentária na anulação de despesa extra de nº $numeroAnulacao";

      for(map in mapDados.findAll{ it.key.idRegistro == idRegistro && it.value.historico == "" }){

        chave = map.key

        mapDados[chave] << [
          historico: historico
        ]

      }
    }
  }
}

def newListDatabase = []
for(ln in mapDados.values()){
  linha = setAgrupamentos(p_agrupar,ln)
  linha += ln
  newListDatabase << linha
}

listaCredoresBuscados = null;
listaContasBuscados = null;

for(it in newListDatabase){
  fonte.inserirLinha([
    grupo1: it.grupo1,
    descGrupo1: it.descGrupo1,
    agrupador1: it.agrupador1,
    grupo2: it.grupo2,
    descGrupo2: it.descGrupo2,
    agrupador2: it.agrupador2,
    grupo3: it.grupo3,
    descGrupo3: it.descGrupo3,
    agrupador3: it.agrupador3,
    entidadeNome: it.entidadeNome,
    dataMovimento: it.dataMovimento,
    dateMovimento: it.dateMovimento,
    tipoMovimento: it.tipoMovimento,
    ordemMovimento: it.ordemMovimento,
    receita: it.receita,
    naturezaReceita: it.naturezaReceita,
    descricaoNaturezaReceita: it.descricaoNaturezaReceita,
    recurso: it.recurso,
    descricaoRecurso: it.descricaoRecurso,
    deducao: it.deducao,
    historico: it.historico,
    tipoRegistro: it.tipoRegistro,
    tipoRegistroDetalhamento: it.tipoRegistroDetalhamento,
    vlPrevisto: it.vlPrevisto,
    vlRealizado: it.vlRealizado,
    siaficIdentificacao: siaficIdentificacao,
    credor: it.credor,
    contaBancaria: it.contaBancaria,
    mostrarCredor: mostrarCredor,
    mostrarContabancaria: mostrarContabancaria,
    listaAssinaturas: listaAssinaturas,
  ]);

}

retornar fonte;