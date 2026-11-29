utilitarios  = importar("utilitarios_contabil_cloud");
def siaficIdentificacao = utilitarios.siaficIdentificacao();
def EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'

stringSeparaVirgula = { lista ->
  string = ""
  for(aux in lista){
    if( string != ""){ string += "," }
    string += "'$aux'"
  }
  return  string
}

getRecursos = { param ->
  criterioFonte = "configuracao.id = $param.configRecurso.id"
  // TODO : Retirnar quando implementar no balancete dinamico isso.
  map = [:]
  fonteRecurso = Dados.contabilidade.v1.recursos.busca(campos: "numero,descricao", criterio : criterioFonte)
  for(recurso in fonteRecurso) {
    if(!map["$recurso.numero"]){
      map["$recurso.numero"] = [numero : recurso.numero, descricao : recurso.descricao]
    }
  }
  return map
}

getCredor = { param ->
  map = [:];
  if(param.cpf.size() > 0){
    for(cpfPage in param.cpf.collate(100)){
      cpf = stringSeparaVirgula(cpfPage)
      fonteCredores = Dados.contabilidade.v1.credores.busca(campos: "nome,credorFisica.pessoaFisica.cpf,credorJuridica.pessoaJuridica.cnpj",
                                                            criterio: "credorFisica.pessoaFisica.cpf in ($cpf)");
      for(credor in fonteCredores) {
        cpfCnpj = credor?.credorJuridica?.pessoaJuridica?.cnpj?:credor?.credorFisica.pessoaFisica.cpf
        if(!map["$cpfCnpj"]){
          map["$cpfCnpj"]= [nome: credor.nome, cpfCnpj: cpfCnpj]
        }
      }
    }
  }
  if(param.cnpj.size() > 0){
    for(cnpjPage in param.cnpj.collate(100)) {
      cnpj = stringSeparaVirgula(cnpjPage)
      fonteCredores = Dados.contabilidade.v1.credores.busca(campos: "nome,credorFisica.pessoaFisica.cpf,credorJuridica.pessoaJuridica.cnpj", 
                                                            criterio: "credorJuridica.pessoaJuridica.cnpj in ($cnpj)");
      for (credor in fonteCredores) {
        cpfCnpj = credor?.credorJuridica?.pessoaJuridica?.cnpj?:credor?.credorFisica.pessoaFisica.cpf
        if (!map["$cpfCnpj"]) {
          map["$cpfCnpj"] = [nome: credor.nome, cpfCnpj: cpfCnpj]
        }
      }
    }
  }
  return map
}

alimentaMap = { param, mapaBalVer, ehParaAlimentarSaldoConta = true, ehDescarteCCMapPrincipal = false ->

  ehContaCorrente = param?.contaCorrente?:false // caso eu não passe de parametro o conta corrente é porque não existe
  chaveBalVer = [ chaveUnica: "$param.mascara$param.descricaoConta$param.idEntidade" ];

  // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
  if(mapaBalVer[chaveBalVer]){

    if(ehContaCorrente){
      if(!mapaBalVer[chaveBalVer].contasCorrentes){
        mapaBalVer[chaveBalVer].put('contasCorrentes', [])
      }
      contaCorrente =  mapaBalVer[chaveBalVer].contasCorrentes 
      contaCorrente << [ 
        lote: param.contaCorrente,
        saldoAnt: param.saldoAnt.abs(),
        tipoSaldoAnt: funcTipoSaldo(param.saldoAnt,param.mascara),
        debito: param.debito,
        credito: param.credito,
        saldoAtual: param.saldoAtual.abs(),
        tipoSaldoAtual: funcTipoSaldo(param.saldoAtual,param.mascara)
      ]
    }

    if(ehParaAlimentarSaldoConta){ 
      mapaBalVer[chaveBalVer].put('tipoConta', param.tipoConta)
      mapaBalVer[chaveBalVer].put('mascara', param.mascara)
      mapaBalVer[chaveBalVer].put('descricaoConta', param.descricaoConta)
      mapaBalVer[chaveBalVer].put('nivel', param.nivel)
      mapaBalVer[chaveBalVer].put('idEntidade', param.idEntidade)
      mapaBalVer[chaveBalVer].put('nomeEntidade', param.nomeEntidade)
      mapaBalVer[chaveBalVer].put('saldoAnt', (mapaBalVer[chaveBalVer].saldoAnt + param.saldoAnt))
      mapaBalVer[chaveBalVer].put('tipoSaldoAnt', funcTipoSaldo(mapaBalVer[chaveBalVer].saldoAnt + param.saldoAnt,param.mascara))
      mapaBalVer[chaveBalVer].put('debito', mapaBalVer[chaveBalVer].debito + param.debito)
      mapaBalVer[chaveBalVer].put('credito', mapaBalVer[chaveBalVer].credito + param.credito)
      mapaBalVer[chaveBalVer].put('saldoAtual', (mapaBalVer[chaveBalVer].saldoAtual + param.saldoAtual))
      mapaBalVer[chaveBalVer].put('tipoSaldoAtual', funcTipoSaldo(mapaBalVer[chaveBalVer].saldoAtual + param.saldoAtual,param.mascara))
      if(!ehDescarteCCMapPrincipal){
        mapaBalVer[chaveBalVer].put('demonstraContaCorrente', (ehContaCorrente == false ? "false" : "true"))
        mapaBalVer[chaveBalVer].put('contasCorrentes', (ehContaCorrente == false ? null : contaCorrente))
      }
    }else{
      mapaBalVer[chaveBalVer] << [
        demonstraContaCorrente: ehContaCorrente == false ? "false" : "true",
        contasCorrentes: ehContaCorrente == false ? null : contaCorrente  
      ]
    }
  } else {
    if(ehContaCorrente){
      contaCorrente = [] 
      contaCorrente << [ 
        lote: param.contaCorrente,
        saldoAnt: param.saldoAnt.abs(),
        tipoSaldoAnt: funcTipoSaldo(param.saldoAnt,param.mascara),
        debito: param.debito,
        credito: param.credito,
        saldoAtual: param.saldoAtual.abs(),
        tipoSaldoAtual: funcTipoSaldo(param.saldoAtual,param.mascara)
      ]
    }
    if(ehParaAlimentarSaldoConta){
      def lineMap = [
        tipoConta: param.tipoConta,
        mascara: param.mascara,
        descricaoConta: param.descricaoConta,
        nivel: param.nivel,
        idEntidade: param.idEntidade,
        nomeEntidade: param.nomeEntidade,
        saldoAnt: param.saldoAnt,
        tipoSaldoAnt: funcTipoSaldo(param.saldoAnt,param.mascara),
        debito: param.debito,
        credito: param.credito,
        saldoAtual: param.saldoAtual,
        tipoSaldoAtual: funcTipoSaldo(param.saldoAtual,param.mascara)
      ]
      if(!ehDescarteCCMapPrincipal){
        lineMap.put('demonstraContaCorrente', (ehContaCorrente == false ? "false" : "true"))
        lineMap.put('contasCorrentes', (ehContaCorrente == false ? null : contaCorrente))
      }
      mapaBalVer[chaveBalVer] = lineMap
    }else{
      mapaBalVer[chaveBalVer] = [
        demonstraContaCorrente : ((ehContaCorrente == false) ? "false" : "true"),
        contasCorrentes : ((ehContaCorrente == false) ? null : contaCorrente)  
      ]
    }
  }
  return mapaBalVer
}

// tipo da conta
funcTipoSaldo = { saldo, masc ->  
  masc = masc.esquerda(1);
  tipoSaldoAnt = "";
  if (saldo < 0) {
    tipoSaldoAnt ='C';
  } else {
    if (saldo > 0) {
      tipoSaldoAnt ='D';
    } else {
      if (saldo == 0) {       
        if (masc in ['1','3','5','7']){          
          tipoSaldoAnt ='D';
        } else {
          if (masc in ['2','4','6','8']){            
            tipoSaldoAnt ='C';
          }
        }
      }
    }
  }
  return tipoSaldoAnt
}

esquema = [
  idConta: Esquema.inteiro,
  mascara: Esquema.caracter,
  descricaoConta: Esquema.caracter,
  idEntidade: Esquema.inteiro,
  nomeEntidade: Esquema.caracter,
  saldoAnt: Esquema.numero,
  debito: Esquema.numero,
  credito: Esquema.numero,
  saldoAtual: Esquema.numero,
  tipoSaldoAnt: Esquema.caracter,
  tipoSaldoAtual: Esquema.caracter,
  totalSaldoAnt: Esquema.numero,
  totalDebito: Esquema.numero,
  totalCredito: Esquema.numero,
  totalSaldoAtual: Esquema.numero,
  totalTipoSaldoAnt : Esquema.caracter,
  totalTipoSaldoAtual: Esquema.caracter,
  demonstraContaCorrente: Esquema.caracter,
  contasCorrentes: Esquema.lista(
    Esquema.objeto([
      lote: Esquema.caracter,
      saldoAnt: Esquema.numero,
      tipoSaldoAnt: Esquema.caracter,
      debito:  Esquema.numero,
      credito: Esquema.numero,
      saldoAtual: Esquema.numero,
      tipoSaldoAtual: Esquema.caracter
    ])),
  relatoriosDinamicos: Esquema.caracter,
  quebraEntidade:  Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  isContaCorrente: Esquema.caracter, 
  siaficIdentificacao: Esquema.caracter
];


fonte = Dados.dinamico.v2.novo(esquema);

p_entidadeId = parametros.entidade?.valor?:null;
p_exercicio = parametros.exercicio.valor;
consolidado = parametros.consolidado.selecionado.valor;
p_dataInicial = (((parametros.dataInicial?.valor?:null) == null) ? null : parametros.dataInicial.valor.format("yyyy-MM-dd"));
p_dataFinal = (((parametros?.dataFinal?.valor?:null) == null) ? null : parametros.dataFinal.valor.format("yyyy-MM-dd"));
nivel = parametros.nivel?.selecionado?.valor?:null;
grupoConta = parametros.grupo?.selecionados?.valor?:null;
contexto = parametros.contexto?.selecionados?.valor?:null;
codigoAssinatura = parametros.assinatura?.valor?:null;
loteContaCorrente = parametros?.loteContaCorrente?.valor?:null;
contaCorrente = parametros.contaCorrente?.selecionado?.valor?:null;
componenteContaCorrente = parametros.componente?.selecionado?.valor?:null;
conteudoContaCorrente = parametros.conteudoContaCorrente?.selecionados?.valor?:null;
p_quebra_entidade = parametros.quebra_entidades.selecionado.valor;
contaContabil = parametros?.contaContabil?.selecionados?.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null 

p_orcamentario = Dados.contabilidade.v1.parametrosOrcamentarios.busca(criterio: "exercicio.ano = $p_exercicio",
                                                                      campos: "configNaturezaDespesa.id,configNaturezaReceita.id,configOrganograma.id,configRecurso.id,configFuncional.id",
                                                                      primeiro: true);

uf = Dados.contabilidade.v1.entidades.busca(campos : "uf", criterio : "id = $contextoExecucao.idEntidade", primeiro : true)?.uf?:"SC";
nivelUf = utilitarios.nivelContasUf()[uf].nivel;
nivel = (nivel == '10') ? nivelUf : nivel;

qtdEntidade = 0 
if(p_entidadeId != null){
  qtdEntidade = p_entidadeId.dividir(~/,/)
  qtdEntidade = qtdEntidade.size();
}

mascara = "";
descricaoConta = "";
descricaoComponente = "";
idConta = 0;
saldoAnt = 0;
debito = 0;
credito = 0;
saldoAtual = 0;
mapaBalVer = [:];

// ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                       						 false, 
    										 ordemAcertividadeAssinatura,
                                             criterioRegex)			

if(componenteContaCorrente && !contaCorrente) {
  suspender("\n[Verifique os Parâmetros]\nExiste a necessidade de informar o argumento 'Conta Corrente' quando o argumento 'Componente Conta Corrente' estiver preenchido.")
}

if(conteudoContaCorrente && !componenteContaCorrente) {
  suspender("\n[Verifique os Parâmetros]\nExiste a necessidade de informar o argumento 'Componente Conta Corrente' quando o argumento 'Conteúdo Conta Corrente' estiver preenchido.")
}

if(contaCorrente != null){
  filtroConfiguracaoContaCorrenteComponentes = "configuracao.id = ${contaCorrente}"
  
  dadosConfiguracaoContaCorrenteComponentes = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes.busca(
    criterio: filtroConfiguracaoContaCorrenteComponentes,
    campos: "configuracao.descricao, configuracao.exercicio.ano")
  
  for (ft in dadosConfiguracaoContaCorrenteComponentes) { 
    descricaoConta = ft.configuracao.descricao
  }  

  filtroConfiguracaoContaCorrenteComponentes = "configuracao.descricao = '$descricaoConta'"
  if(componenteContaCorrente){filtroConfiguracaoContaCorrenteComponentes += " and id in ($componenteContaCorrente)"}
  
  dadosConfiguracaoContaCorrenteComponentes = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes.busca(
    criterio: filtroConfiguracaoContaCorrenteComponentes,campos: "configuracao.descricao,id, componente(descricao),configuracao.exercicio.ano,configuracao.id,configuracao.lote, configuracao.entidade.nome,configuracao.entidade.id,componente.entidade.id,componente.entidade.nome")
  
  for (ft in dadosConfiguracaoContaCorrenteComponentes) { 
    descricaoComponente = ft.componente.descricao
  }
}

final arraySintetico = [] // declarando um array vazio para passar nos agrupamentos sinteticos;
ehCredor = false 
ehRecurso = false

// junta tudo dentro de array de parametros preenchidos
parametrosContaCorrente  = [
  loteContaCorrente: loteContaCorrente,
  contaCorrente: contaCorrente,
  componenteContaCorrente: componenteContaCorrente,
  conteudoContaCorrente: conteudoContaCorrente,
]

// variavel para controle das condigurações dos contas correntes
configuracaoContaCorrente = null;

/*
VARIAVEL QUE SERÁ RESPONSÁVEL POR DIZER PARA TODO O RELATÓRIO
SE ELE IRÁ TRABALHAR COM VISÃO DE CONTA CORRENTE OU NÃO
*/

validaContaCorrente = true;
ehLote = false;
ehContaCorrenteInformado = false;
ehComponente = false;
ehConteudo = false;

// cria validações para os argumentos novos de contas correntes, para bloquear o usuário de informar as ações pela metade;
switch(parametrosContaCorrente) {
  case {it -> it.loteContaCorrente == null && it.contaCorrente == null && it.componenteContaCorrente == null && it.conteudoContaCorrente == null}:
    validaContaCorrente = false;
  break;
  case {it -> it.loteContaCorrente != null && it.contaCorrente == null && it.componenteContaCorrente == null && it.conteudoContaCorrente == null}:
    ehLote = true;
  break;
  case {it -> it.loteContaCorrente != null && it.contaCorrente != null && it.componenteContaCorrente == null && it.conteudoContaCorrente == null}:
    ehLote = true;
    ehContaCorrenteInformado = true;
  break;
  case {it -> it.loteContaCorrente != null && it.contaCorrente != null && it.componenteContaCorrente != null && it.conteudoContaCorrente == null}:
    ehLote = true;
    ehContaCorrenteInformado = true;
    ehComponente = true;
  break;
  case {it -> it.loteContaCorrente != null && it.contaCorrente != null && it.componenteContaCorrente != null && it.conteudoContaCorrente != null}:
    ehLote = true;
    ehContaCorrenteInformado = true;
    ehComponente = true;
    ehConteudo = true;
  break;
  case {it -> it.loteContaCorrente == null && it.contaCorrente != null && it.componenteContaCorrente == null && it.conteudoContaCorrente == null}:
    ehContaCorrenteInformado = true;
  break;
  case {it -> it.loteContaCorrente == null && it.contaCorrente != null && it.componenteContaCorrente != null && it.conteudoContaCorrente == null}:
    ehContaCorrenteInformado = true;
    ehComponente = true;
  break;
  case {it -> it.loteContaCorrente == null && it.contaCorrente != null && it.componenteContaCorrente != null && it.conteudoContaCorrente != null}:
    ehContaCorrenteInformado = true;
    ehComponente = true;
    ehConteudo = true;
  break;
}

ehBuscaSaldoContaCCBalDinamico = (ehLote && !ehContaCorrenteInformado && (contexto != null && !contexto.contains('E')))

if(validaContaCorrente){
  criterioCC = "componente.exercicio.ano = $p_exercicio"

  if(p_entidadeId != null) {  
  	criterioCC += " and configuracao.entidade.id in ($p_entidadeId)"
  }
  if(ehLote) {
    criterioCC += " and configuracao.lote = '$loteContaCorrente'"
  }
  if(ehContaCorrenteInformado){   
    criterioCC += " and configuracao.descricao = '$descricaoConta'"
  }
  if(ehComponente){   
    criterioCC +=  " and componente.descricao = '$descricaoComponente'" 
  }
  
  // busca por dados das configurações dos contas correntes.
  configContaCorrente = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes
  configContaCorrente = configContaCorrente.busca(campos:"componente.descricao,configuracao.lote,configuracao.descricao,componente.id",
                                                  criterio: criterioCC,
                                                  primeiro: true);
  configuracaoContaCorrente = [
    lote: configContaCorrente.configuracao.lote,
    descricao: configContaCorrente.configuracao.descricao,
    componente: ((ehComponente == true) ? configContaCorrente.componente.descricao : null),
    conteudo: ((ehConteudo == true) ? conteudoContaCorrente : null )
  ]
  
  //separndo o conteudo por uma lista com aspas simples, visto que o IN para funcionar no filtro precisa disso
  if(ehConteudo == true){
    aux = "";
    for(c in conteudoContaCorrente) {
      if(aux != ""){aux += ","}
      aux += "'$c'"
    }
    conteudoComponente = aux;
  }

  // TODO : Quando ajustar isso no balancete dinamico temos que voltar aqui e retirar isso do relatório
  switch(configuracaoContaCorrente) {
    case {it -> it.lote in ["Gerencial","SIM-AM"] && it.descricao == "Credor"}: ehCredor = true; break;
    case {it -> it.lote in ["Gerencial","SIM-AM"] && it.descricao == "Destinação de recurso"}: ehRecurso = true; break;
  }
}
// fim das validações da integridade do conta corrente.

listaEntidades = [];
def criterioEntidade = "";
if (consolidado =='S' || (consolidado == 'N' && p_entidadeId == null)) {
  criterioEntidade = "id > 0";
}else{
  criterioEntidade = "id in ($p_entidadeId)";
}
def fonteEntid = Dados.contabilidade.v1.entidades.busca(campos:"id,nome",criterio:criterioEntidade)
for(e in fonteEntid) {
  listaEntidades << [
    id: e.id,
    nome: e.nome
  ];
}

// criterio avançados para a busca nas fontes de dados
p_mascaraGrupo = "";
if (grupoConta != null){
  grupoConta = grupoConta.unique().sort{a,b -> a <=> b};
    for(grupo in grupoConta) {
      if (p_mascaraGrupo != ""){
        p_mascaraGrupo = p_mascaraGrupo + " or "
      }
      p_mascaraGrupo = p_mascaraGrupo + " conta.mascara like '$grupo*'"
    }
}
p_contaContabil = "";
if (contaContabil != null){
  conta = ("" + contaContabil).expressao(~/[\[\]]/).substituirPor("");
  conta = Caracteres.substituir(conta,",","',")
  conta = Caracteres.substituir(conta," ","'")

  mapContas = [:]
  filtroContasContabeisExercicios = "mascara in ('$conta') and exercicio.ano = $p_exercicio"
  dadosContasContabeisExercicios = Dados.contabilidade.v1.contasContabeisExercicios.busca(criterio: filtroContasContabeisExercicios,campos: "tipo, mascara")
  
  for (conta in dadosContasContabeisExercicios) {
    chave = [conta: conta.mascara]
    if(!mapContas[chave]){
      mapContas[chave] = [tipo: conta.tipo]
    }
  }

  for(cc in contaContabil){
    chave = [conta: cc]
    if(mapContas[chave].tipo == "ANALITICO"){
      if (p_contaContabil != ""){
        p_contaContabil += " or "
      }
      p_contaContabil += " conta.mascara like '${cc}*'"
    }else{
      for(t in 1..cc.size()){
        if(cc.direita(t).expressao(~/^[1-9]/).encontrouPadrao()){
          if (p_contaContabil != ""){
            p_contaContabil += " or "
          }
          p_contaContabil += " conta.mascara like '${cc.take(cc.size() - t + 1)}*'"
          break;
        }
      }
    }
  }
}
p_contexto = "";
if (contexto!= null){
  for(tipoCont in contexto) {
    if (p_contexto != ""){
      p_contexto = p_contexto + " or "
    }
    p_contexto = p_contexto + " identificacao.tipo = '$tipoCont'"
  }
}

for(entidade in listaEntidades) {

  p_configPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = $entidade.id and exercicio.ano = $p_exercicio", 
                                                                           campos: "configuracao.id", 
                                                                           primeiro: true).configuracao?.id?:0;
  p_balancete =  [
    exercicio: p_exercicio,
    entidadeId: entidade.id,
    configuracaoPlanoContasId: p_configPlanoContas,
    dataInicial:p_dataInicial,
    dataFinal:p_dataFinal
  ]
  
  criterioGenerico = "";
  if(nivel != null && validaContaCorrente == false){
    criterioGenerico += " and conta.nivel <= $nivel";
  }
  if(grupoConta != null && contaContabil == null){
    criterioGenerico += " and ($p_mascaraGrupo)";
  }
  if(contaContabil != null && grupoConta == null){
    criterioGenerico += " and ($p_contaContabil)";
  }
  if(contaContabil != null && grupoConta != null){
    criterioGenerico += " and ($p_contaContabil or $p_mascaraGrupo)";
  }
  if(contexto != null){
    criterioGenerico += " and ($p_contexto)";
  }

  ordenacaoBalVerificacao = "conta.mascara desc";
  
  // REGRA QUE DEFINE QUAL FONTE DE DADOS UTILIZAR:
  // 1.BALANCETE DINAMICO CONTA CORRENTE - POREM PEGA O SALDO DA CONTA DO BALANCEDE DINAMICO
  // 2.BALANCETE DINAMICO CONTA CORRENTE
  // 3.BALANCETE DINAMICO   

  if(validaContaCorrente){ 
    campoFonte = "conta(id,mascara,mascaraFormatada,mascaraReduzida,mascaraReduzidaFormatada,descricao,tipo,nivel),saldoAnterior,saldoAtual,totalDebito,totalCredito,contasCorrentes,contasSuperiores"
    criterioFonte = "lote = '$configuracaoContaCorrente.lote'"
    
    if(ehContaCorrenteInformado){
      criterioFonte += " and descricao = '$configuracaoContaCorrente.descricao'"
    }
    if(ehComponente){
      criterioFonte += " and componentes.propriedade = '$configuracaoContaCorrente.componente'"
    }
    if(ehConteudo){
      criterioFonte += " and componentes.valor in ($conteudoComponente)"
    }
    
    // informando o criterio generico caso ele tenha
    criterioFonte += criterioGenerico

    fonteBalancedeDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente.busca(campos: campoFonte,
                                                                                                      criterio: criterioFonte,
                                                                                                      ordenacao: ordenacaoBalVerificacao,
                                                                                                      parametros: p_balancete)

    if(ehBuscaSaldoContaCCBalDinamico){
      //   imprimir "1.BALANCETE DINAMICO CONTA CORRENTE - POREM PEGA O SALDO DA CONTA DO BALANCEDE DINAMICO"
      def newMapBalVerificacao = [:]
      camposBalDVerificacao = "conta(id,mascara,mascaraReduzidaFormatada,descricao,tipo), saldoAnterior, totalDebito, totalCredito, saldoAtual";
      criterioBalDin = "exercicio.ano = $p_exercicio"
      criterioBalDin += criterioGenerico
      criterioBalDin += " and conta.tipo = 'A'"
      
      Dados.contabilidade.v1.balanceteDinamico.busca(campos: camposBalDVerificacao,
                                                     criterio: criterioBalDin,
                                                     ordenacao: ordenacaoBalVerificacao,
                                                     parametros: p_balancete).each{

        if(!newMapBalVerificacao[it.conta.id]){
          newMapBalVerificacao[it.conta.id] = [
              "mascara": it.conta.mascaraReduzidaFormatada,
              "mascaraOrigem" : it.conta.mascara,
              "saldoAnterior": it.saldoAnterior,
              "totalDebito": it.totalDebito,
              "totalCredito": it.totalCredito,
              "saldoAtual": it.saldoAtual
          ]
        }
      }      
      for(fonteContaCorrente in fonteBalancedeDinamicoContaCorrente){
        def nivelFiltro = ((Integer.valueOf(nivel) < nivelUf) ? Integer.valueOf(nivel) : fonteContaCorrente.conta.nivel) // ajuste feito para o filtro de contas correntes para contas sinteticas..
        def contaFiltroNivel = null
        if(Integer.valueOf(nivel) < nivelUf && Integer.valueOf(nivel) < fonteContaCorrente.conta.nivel){
          contaFiltroNivel = fonteContaCorrente.contasSuperiores.find{it -> it.nivel == nivelFiltro} // TODO : se ele continuar vazio temos que tentar um nível abaixo devido aos problemas em niveis de 6 pular para um 4 por exemplo
        }
        // ALIMENTA CONTAS SINTETICAS
        def contaU = fonteContaCorrente.contasSuperiores[0]
        def niveis = [contaU.nivel,fonteContaCorrente.conta.nivel]
        def range = contaU.nivel..fonteContaCorrente.conta.nivel
        def intersecao = range - range.intersect(niveis)
        if(!newMapBalVerificacao[fonteContaCorrente.conta.id]){
          continue;
        }
        def somaContaCorrneteSaldo = true
        
        for(contas in fonteContaCorrente.contasSuperiores.findAll{conta -> conta.nivel < nivelFiltro}.sort{it.nivel}) { // loop responsável por alimentar as contas sinteticas ordenadas pelo seu nível
          param = [
            idEntidade: entidade.id,
            nomeEntidade: entidade.nome,
            idConta: contas.id,
            mascara: contas.mascaraReduzidaFormatada,
            mascaraNormal: fonteContaCorrente.conta.mascara,
            descricaoConta: contas.descricao,
            nivel: contas.nivel,
            tipoConta: contas.tipo,
            saldoAnt: Numeros.arredonda(newMapBalVerificacao[fonteContaCorrente.conta.id].saldoAnterior,2),
            debito: Numeros.arredonda(newMapBalVerificacao[fonteContaCorrente.conta.id].totalDebito,2),
            credito: Numeros.arredonda(newMapBalVerificacao[fonteContaCorrente.conta.id].totalCredito,2),
            saldoAtual: Numeros.arredonda(newMapBalVerificacao[fonteContaCorrente.conta.id].saldoAtual,2)
          ];  
          mapaBalVer = alimentaMap(param,mapaBalVer,somaContaCorrneteSaldo);
        }
        // alimenta a conta de analitica
        param = [
          idEntidade: entidade.id,
          nomeEntidade: entidade.nome,
          idConta: contaFiltroNivel?.id?:fonteContaCorrente.conta.id,
          mascara: contaFiltroNivel?.mascaraReduzidaFormatada?:fonteContaCorrente.conta.mascaraReduzidaFormatada,
          mascaraNormal: fonteContaCorrente.conta.mascara,
          descricaoConta: contaFiltroNivel?.descricao?:fonteContaCorrente.conta.descricao,
          nivel: contaFiltroNivel?.nivel?:fonteContaCorrente.conta.nivel,
          tipoConta: ((contaFiltroNivel != null) ? "A" : fonteContaCorrente.conta.tipo), // fara que a conta sempre seja analitica, mesmo qu e nivel do filtro fizer que venha aqui uma conta sintetica,isso será usado no mapa de agrupamentos
          saldoAnt: Numeros.arredonda(newMapBalVerificacao[fonteContaCorrente.conta.id].saldoAnterior,2),
          debito: Numeros.arredonda(newMapBalVerificacao[fonteContaCorrente.conta.id].totalDebito,2),
          credito: Numeros.arredonda(newMapBalVerificacao[fonteContaCorrente.conta.id].totalCredito,2),
          saldoAtual: Numeros.arredonda(newMapBalVerificacao[fonteContaCorrente.conta.id].saldoAtual,2),
        ]
        
        mapaBalVer = alimentaMap(param,mapaBalVer,somaContaCorrneteSaldo,true);
        
        for(contaCorrentes in fonteContaCorrente.contasCorrentes){ // Agora vamos alimentar o mapa para a conta analitica da movimentação. Entra nos contas correntes
          param = [
            idEntidade: entidade.id,
            nomeEntidade: entidade.nome,
            idConta: contaFiltroNivel?.id?:fonteContaCorrente.conta.id,
            mascara: contaFiltroNivel?.mascaraReduzidaFormatada?:fonteContaCorrente.conta.mascaraReduzidaFormatada,
            mascaraNormal: fonteContaCorrente.conta.mascara,
            descricaoConta: contaFiltroNivel?.descricao?:fonteContaCorrente.conta.descricao,
            nivel: contaFiltroNivel?.nivel?:fonteContaCorrente.conta.nivel,
            tipoConta: ((contaFiltroNivel != null) ? "A" : fonteContaCorrente.conta.tipo), // fara que a conta sempre seja analitica, mesmo qu e nivel do filtro fizer que venha aqui uma conta sintetica,isso será usado no mapa de agrupamentos
            saldoAnt: Numeros.arredonda(contaCorrentes.saldoAnterior,2),
            debito: Numeros.arredonda(contaCorrentes.totalDebito,2),
            credito: Numeros.arredonda(contaCorrentes.totalCredito,2),
            saldoAtual: Numeros.arredonda(contaCorrentes.saldoAtual,2),
            contaCorrente: ((ehContaCorrenteInformado == false) ? contaCorrentes.contaCorrente.descricao.concat(" - ").concat(String.valueOf(contaCorrentes.contaCorrente.componentes.sort{it.posicao}.valor.join('  '))) : String.valueOf(contaCorrentes.contaCorrente.componentes.sort{it.posicao}.valor.join('  ')))
          ];
          mapaBalVer = alimentaMap(param,mapaBalVer,false);
        }

      }
    }else{
    //   imprimir "2.BALANCETE DINAMICO CONTA CORRENTE"
      // monta o relatório para contas correntes
      //println "criterioFonte: ${criterioFonte}"
      for(fonteContaCorrente in fonteBalancedeDinamicoContaCorrente){
        // Reiniciado a cada conta contábil: antes era declarado fora do loop e o valor de uma conta
        // (com mais de um conta corrente no lote) "vazava" para as contas seguintes, somando valores
        // errados nas contas sintéticas quando o Grupo não era informado.
        def registroContaCorrenteAuxiliar = null
        def mLoteComMaisDeUmContaCorrente = [:] //? ele é criado por conta contábil e zerado ao iniciar o loop
        def nivelFiltro = ((Integer.valueOf(nivel) < nivelUf) ? Integer.valueOf(nivel) : fonteContaCorrente.conta.nivel) // ajuste feito para o filtro de contas correntes para contas sinteticas..
        def contaFiltroNivel = null
        if(Integer.valueOf(nivel) < nivelUf && Integer.valueOf(nivel) < fonteContaCorrente.conta.nivel){
          contaFiltroNivel = fonteContaCorrente.contasSuperiores.find{it -> it.nivel == nivelFiltro} // TODO : se ele continuar vazio temos que tentar um nível abaixo devido aos problemas em niveis de 6 pular para um 4 por exemplo
        }
        //println "fonteContaCorrente: ${JSON.escrever(fonteContaCorrente)}"
        if(loteContaCorrente){
          def agContaCorrente = fonteContaCorrente
          .contasCorrentes
          .collect{el -> [
            lote: el.contaCorrente.lote, 
            descricao: el.contaCorrente.descricao
          ]}
          .toSet()
          .groupBy { it.lote }
          .collectEntries { lote, itens ->
            [ (lote): [
              quantidade: itens.size() ,
              contaCorrentePrimario: itens.descricao.first(),
            ]]
          }
          def reg = agContaCorrente.find{el -> el.key == loteContaCorrente && el.value.quantidade > 1}
          if(reg){
            println "@@ achou mais de uma conta corrente para o lote ${reg.key} : ${JSON.escrever(reg.value)}"
            def ccResumido = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteResumido.busca(
              campos: "totalCredito, totalDebito, saldoAtual, saldoAnterior, contasCorrentes(contaCorrente(lote, descricao), saldoAnterior, totalDebito, totalCredito, saldoAtual), conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel)",
              criterio: "lote = '${loteContaCorrente}' and conta.id = ${fonteContaCorrente.conta.id}",
              parametros: p_balancete,
              primeiro:true
            )
            registroContaCorrenteAuxiliar = ccResumido.contasCorrentes.find{el -> el.contaCorrente.lote == reg.key && el.contaCorrente.descricao == reg.value.contaCorrentePrimario}
          }
        }
        // Valores da conta usados para alimentar as sintéticas. Usa checagem de null explícita
        // (e não Elvis) para não cair no valor da fonte quando o registro auxiliar tiver valor 0.
        def valoresConta = (registroContaCorrenteAuxiliar != null) ? registroContaCorrenteAuxiliar : fonteContaCorrente
        // ALIMENTA CONTAS SINTETICAS
        def contaU = fonteContaCorrente.contasSuperiores[0]
        def niveis = [contaU.nivel,fonteContaCorrente.conta.nivel]
        def range = contaU.nivel..fonteContaCorrente.conta.nivel
        def intersecao = range - range.intersect(niveis)
        for(contas in fonteContaCorrente.contasSuperiores.findAll{conta -> conta.nivel < nivelFiltro}.sort{it.nivel}) { // loop responsável por por alimentar as contas sinteticas ordenadas pelo seu nível
          param = [
            idEntidade: entidade.id,
            nomeEntidade: entidade.nome,
            idConta: contas.id,
            mascara: contas.mascaraReduzidaFormatada,
            descricaoConta: contas.descricao,
            nivel: contas.nivel,
            tipoConta: contas.tipo,
            saldoAnt: Numeros.arredonda(valoresConta.saldoAnterior?:0,2),
            debito: Numeros.arredonda(valoresConta.totalDebito?:0,2),
            credito: Numeros.arredonda(valoresConta.totalCredito?:0,2),
            saldoAtual: Numeros.arredonda(valoresConta.saldoAtual?:0,2)
          ];
          // println "contas : ${JSON.escrever(param)}"
          mapaBalVer = alimentaMap(param,mapaBalVer);
        }
        if(intersecao.size() > 0 && intersecao.contains(nivelFiltro)){
          def listNiveis = fonteContaCorrente.conta.mascaraFormatada.dividir(/\./)
          for(nv in intersecao){          
            def mascaraFormatadaReduzida = []
            listNiveis.eachWithIndex{el,idx -> if(idx <= (nv-1)){ mascaraFormatadaReduzida.add(el)}}
            mascaraFormatadaReduzida = mascaraFormatadaReduzida.join('.')
            param = [
              idEntidade: entidade.id,
              nomeEntidade: entidade.nome,
              idConta: "999999",
              mascara: mascaraFormatadaReduzida,
              descricaoConta: contaU.descricao,
              nivel: nv,
              tipoConta: "S",
              saldoAnt: Numeros.arredonda(valoresConta.saldoAnterior?:0,2),
              debito: Numeros.arredonda(valoresConta.totalDebito?:0,2),
              credito: Numeros.arredonda(valoresConta.totalCredito?:0,2),
              saldoAtual: Numeros.arredonda(valoresConta.saldoAtual?:0,2)
            ];
            if(nv == nivelFiltro){
              contaFiltroNivel = [
                "id": "999999",
                "mascara": mascaraFormatadaReduzida.dividir(/\./).join(''),
                "mascaraFormatada": mascaraFormatadaReduzida,
                "nivel": nv,
                "mascaraReduzida": mascaraFormatadaReduzida.dividir(/\./).join(''),
                "tipo": "A",
                "mascaraReduzidaFormatada": mascaraFormatadaReduzida,
                "descricao": contaU.descricao
              ]
              break;
            } else {
              mapaBalVer = alimentaMap(param,mapaBalVer);
            } 
          }
        }
        
        // ALIMENTA CONTA ANALITICA POR CONTA CORRENTE
        for(contaCorrentes in fonteContaCorrente.contasCorrentes){ // Agora vamos alimentar o mapa para a conta analitica da movimentação. Entra nos contas correntes

          def somaContaCorrenteSaldo = true 
          if(!mLoteComMaisDeUmContaCorrente[contaCorrentes.contaCorrente.lote]){mLoteComMaisDeUmContaCorrente[contaCorrentes.contaCorrente.lote] = [(contaCorrentes.contaCorrente.descricao): true]} 
          if(!mLoteComMaisDeUmContaCorrente[contaCorrentes.contaCorrente.lote][contaCorrentes.contaCorrente.descricao]){ somaContaCorrenteSaldo = false }
          param = [
            idEntidade: entidade.id,
            nomeEntidade: entidade.nome,
            idConta: contaFiltroNivel?.id?:fonteContaCorrente.conta.id,
            mascara: contaFiltroNivel?.mascaraReduzidaFormatada?:fonteContaCorrente.conta.mascaraReduzidaFormatada,
            descricaoConta: contaFiltroNivel?.descricao?:fonteContaCorrente.conta.descricao,
            nivel: contaFiltroNivel?.nivel?:fonteContaCorrente.conta.nivel,
            tipoConta: ((contaFiltroNivel != null) ? "A" : fonteContaCorrente.conta.tipo), // fara que a conta sempre seja analitica, mesmo qu e nivel do filtro fizer que venha aqui uma conta sintetica,isso será usado no mapa de agrupamentos
            saldoAnt: Numeros.arredonda(contaCorrentes.saldoAnterior,2),
            debito: Numeros.arredonda(contaCorrentes.totalDebito,2),
            credito: Numeros.arredonda(contaCorrentes.totalCredito,2),
            saldoAtual: Numeros.arredonda(contaCorrentes.saldoAtual,2),
            contaCorrente: ((ehContaCorrenteInformado == false) ? contaCorrentes.contaCorrente.descricao.concat(" - ").concat(String.valueOf(contaCorrentes.contaCorrente.componentes.sort{it.posicao}.valor.join('  '))) : String.valueOf(contaCorrentes.contaCorrente.componentes.sort{it.posicao}.valor.join('  ')))
          ];
          mapaBalVer = alimentaMap(param,mapaBalVer,somaContaCorrenteSaldo);
        }
      }
    }
  }else{
    // imprimir "3.BALANCETE DINAMICO"
    camposBalDVerificacao = "conta.mascaraReduzidaFormatada, conta.descricao,conta.tipo, saldoAnterior, totalDebito, totalCredito, saldoAtual, conta.tipo, conta.id";
    criterioBalDin = "exercicio.ano = $p_exercicio"
    criterioBalDin += criterioGenerico
    balanceteverificacao = Dados.contabilidade.v1.balanceteDinamico.busca(campos: camposBalDVerificacao,
                                                                          criterio: criterioBalDin,
                                                                          ordenacao: ordenacaoBalVerificacao,
                                                                          parametros: p_balancete);
    
    for(itemBalDinam in balanceteverificacao) {
      
      // realiza os cálculos para os valores dos totais do relatório, no rodape.
      if (grupoConta != null){
        for(mascTot in grupoConta) {
          mascaraSemPontos = mascara.replace(".", "")
          if (mascTot == mascaraSemPontos){
            somaSaldoAnt = saldoAnt
            somaDebito = debito
            somaCredito = credito
            somaSaldoAtual = saldoAtual
          }
        }
      }else{
        if (mascara.tamanho == 1){
          somaSaldoAnt = saldoAnt
          somaDebito = debito
          somaCredito = credito
          somaSaldoAtual = saldoAtual
        }
      }
      param = [
        idEntidade: entidade.id,
        nomeEntidade: entidade.nome,
        idConta: itemBalDinam.conta.id,
        mascara: itemBalDinam.conta.mascaraReduzidaFormatada,
        descricaoConta: itemBalDinam.conta.descricao,
        nivel: (itemBalDinam.conta.mascaraReduzidaFormatada.substituir(".","")).tamanho(),
        tipoConta: itemBalDinam.conta.tipo,
        saldoAnt: Numeros.arredonda(itemBalDinam.saldoAnterior,2),
        debito: Numeros.arredonda(itemBalDinam.totalDebito,2),
        credito: Numeros.arredonda(itemBalDinam.totalCredito,2),
        saldoAtual: Numeros.arredonda(itemBalDinam.saldoAtual,2)
      ];
      mapaBalVer = alimentaMap(param,mapaBalVer);
    }
  }
}

// acha o nivel da conta mais sintetica para calcular o total do relatório
nivelMin = 100
for(item in 1..100){
  if(mapaBalVer.find{it -> it.value.nivel == item }){
    nivelMin = mapaBalVer.find{it -> it.value.nivel == item}?.value?.nivel?:null
    break;
  }
}

// Totalizadores do Relatório
totalSaldoAnt = 0.00;
totalDebito = 0.00;
totalCredito = 0.00;
totalSaldoAtual = 0.00;
totalTipoSaldoAnt = "";
totalTipoSaldoAtual = "";
grupoAnt = 0;
mascaraAnt = "";
tamanhoMasc = 30;
entidadeAnt = 0;

mapaBalVer = mapaBalVer.sort{it.value.mascara} //@CON-132038 - uma conta de um nível muito superior por algum motivo estava ficando por ultimo e contato no totalizador, ordenando isso resolve.

if(grupoConta != null){    
  for (val in mapaBalVer.findAll{it -> String.valueOf(it.value.mascara.replace(".", "").take(tamanhoMasc)) != String.valueOf(mascaraAnt)}.sort{it.value.mascara && it.value.entidade}){
    if(val.value.idEntidade != entidadeAnt){
      mascaraAnt = ""
      tamanhoMasc = 30
    }
    //O IF abaixo foi colocado pq o FOR acima não esta descartando quando as mascaras são iguais (não foi possível identificar o motivo)
    if(String.valueOf(val.value.mascara.replace(".", "").esquerda(tamanhoMasc)) == String.valueOf(mascaraAnt)) continue;
    if(val.value.nivel == nivelMin){
      totalSaldoAnt = totalSaldoAnt + val.value.saldoAnt
      totalDebito = totalDebito + val.value.debito
      totalCredito = totalCredito + val.value.credito
      totalSaldoAtual = totalSaldoAtual + val.value.saldoAtual
      totalTipoSaldoAnt = funcTipoSaldo(totalSaldoAnt,val.value.mascara)    
      totalTipoSaldoAtual = funcTipoSaldo(totalSaldoAtual,val.value.mascara)      
      tamanhoMasc = val.value.mascara.replace(".", "").size()      
      mascaraAnt = val.value.mascara.replace(".", "").esquerda(tamanhoMasc)
      entidadeAnt = val.value.idEntidade
    }else{
      //* @CON-125877: Alterada regra, para considerar contas com diferentes níveis no somatório
      tamanhoMasc = 30 
      // Verifica se a conta analítica não possui uma conta sintética pai já contabilizada no nivelMin
      def mascaraPrefixo = val.value.mascara.replace(".", "").esquerda(nivelMin)
      def possuiContaSinteticaPai = mapaBalVer.find { it.value.nivel == nivelMin && 
                                                       it.value.mascara.replace(".", "") == mascaraPrefixo &&
                                                       it.value.idEntidade == val.value.idEntidade }
      
      if(val.value.tipoConta == "A" && 
         (val.value.mascara.replace(".", "").esquerda(nivelMin) != val.value.mascara.replace(".", "").esquerda(tamanhoMasc)) &&
         !possuiContaSinteticaPai){ // @CON-72219 - Evita duplicação com contas sintéticas
        totalSaldoAnt = totalSaldoAnt + val.value.saldoAnt
        totalSaldoAtual = totalSaldoAtual + val.value.saldoAtual
        totalTipoSaldoAnt = funcTipoSaldo(totalSaldoAnt,val.value.mascara)
        totalTipoSaldoAtual = funcTipoSaldo(totalSaldoAtual,val.value.mascara)
        totalDebito = totalDebito + val.value.debito
        totalCredito = totalCredito + val.value.credito
        mascaraAnt = val.value.mascara.replace(".", "").esquerda(nivelMin)
        entidadeAnt = val.value.idEntidade
      }
    }
  }
}else{
  for(val in mapaBalVer.findAll{it -> it.value.nivel == nivelMin}.sort{it.value.mascara}) {
    if(val.value.nivel == nivelMin){
      totalSaldoAnt = totalSaldoAnt + val.value.saldoAnt
      totalDebito = totalDebito + val.value.debito
      totalCredito = totalCredito + val.value.credito
      totalSaldoAtual = totalSaldoAtual + val.value.saldoAtual
      totalTipoSaldoAnt = funcTipoSaldo(totalSaldoAnt,val.value.mascara)
      totalTipoSaldoAtual = funcTipoSaldo(totalSaldoAtual,val.value.mascara)
    }
  }
}

// quando temos que consolidar os contas correntes temos que utilizar essa rotina para agrupamento
// agrupamento de contas e contas correntes.

if(p_quebra_entidade == "N" && (consolidado == "S" || qtdEntidade > 1)){
  mapAgrupamento = [:]
  for(map in mapaBalVer) {
    chave = [
      mascara: map.value.mascara,
      descricaoConta: map.value.descricaoConta
    ];
    if(mapAgrupamento[chave]){
      saldoAnt = mapAgrupamento[chave].saldoAnt + map.value.saldoAnt
      saldoAtual = mapAgrupamento[chave].saldoAtual + map.value.saldoAtual
      mapAgrupamento[chave] << [
        saldoAnt: saldoAnt,
        tipoSaldoAnt: funcTipoSaldo(saldoAnt,map.value.mascara),
        debito: mapAgrupamento[chave].debito + map.value.debito,
        credito: mapAgrupamento[chave].credito + map.value.credito,
        saldoAtual: saldoAtual,
        tipoSaldoAtual: funcTipoSaldo(saldoAtual,map.value.mascara),
        demonstraContaCorrente: mapAgrupamento[chave].demonstraContaCorrente,
        contasCorrentes: ((mapAgrupamento[chave].contasCorrentes == null) ? null : (mapAgrupamento[chave].contasCorrentes + map.value.contasCorrentes)) // fazendo a union das list's
      ]
      
      // agrupa os dados dos contas correntes caso tenham
      mapGroupBy = [:]
      if(mapAgrupamento[chave].demonstraContaCorrente == "true"){
        for(list in mapAgrupamento[chave].contasCorrentes) {
          if(list == null){
            continue;
          }
          if(mapGroupBy["$list.lote"]){
            saldoAntAux = ((mapGroupBy["$list.lote"].tipoSaldoAnt == "D") ? mapGroupBy["$list.lote"].saldoAnt : (mapGroupBy["$list.lote"].saldoAnt * -1)) +  ((list.tipoSaldoAnt == "D") ?  list.saldoAnt : (list.saldoAnt * -1))
            saldoAtualAux = ((mapGroupBy["$list.lote"].tipoSaldoAtual == "D") ? mapGroupBy["$list.lote"].saldoAtual : (mapGroupBy["$list.lote"].saldoAtual * -1)) + ((list.tipoSaldoAtual == "D") ?  list.saldoAtual : (list.saldoAtual * -1))
            mapGroupBy["$list.lote"] << [
              lote: list.lote,
              saldoAnt: saldoAntAux.abs(),
              tipoSaldoAnt: funcTipoSaldo(saldoAntAux,map.value.mascara),
              debito: mapGroupBy["$list.lote"].debito +  list.debito,
              credito: mapGroupBy["$list.lote"].credito + list.credito,
              saldoAtual: saldoAtualAux.abs(),
              tipoSaldoAtual: funcTipoSaldo(saldoAtualAux,map.value.mascara)
            ]
          }else{
            mapGroupBy["$list.lote"] = [
              lote: list.lote,
              saldoAnt: list.saldoAnt,
              tipoSaldoAnt: list.tipoSaldoAnt,
              debito: list.debito,
              credito: list.credito,
              saldoAtual: list.saldoAtual,
              tipoSaldoAtual: list.tipoSaldoAtual
            ]
          }
        }
        
        listGroupBy = []
        for(mapAux in mapGroupBy){
          listGroupBy << [
            lote: mapAux.value.lote,
            saldoAnt: mapAux.value.saldoAnt,
            tipoSaldoAnt: mapAux.value.tipoSaldoAnt,
            debito: mapAux.value.debito,
            credito: mapAux.value.credito,
            saldoAtual: mapAux.value.saldoAtual,
            tipoSaldoAtual: mapAux.value.tipoSaldoAtual,
          ];
        }
        mapAgrupamento[chave] << [contasCorrentes: listGroupBy] // atualizando os contas correntes
      }

    }else{
      mapAgrupamento[chave] = [
        mascara: map.value.mascara,
        descricaoConta: map.value.descricaoConta,
        idEntidade: 0,
        nomeEntidade: "Entidade Agrupamento",
        saldoAnt: map.value.saldoAnt,
        tipoSaldoAnt: map.value.tipoSaldoAnt,
        debito: map.value.debito,
        credito: map.value.credito,
        saldoAtual: map.value.saldoAtual,
        tipoSaldoAtual: map.value.tipoSaldoAtual,
        demonstraContaCorrente: map.value.demonstraContaCorrente,
        contasCorrentes: map.value.contasCorrentes
      ]

    }
  }
  
  mapaBalVer = mapAgrupamento; // jogando o mapa novo na memoria, substituindo o conteudo do map antigo
  mapAgrupamento = [:] // esvaziando a memoria para não sobrecarregar o script.
}

// TODO : Retirar daqui depois.
if(ehCredor){
  arrayConteudo = []
  for(map in mapaBalVer){
    if(map.value.contasCorrentes != null){
      arrayConteudo = arrayConteudo + map.value.contasCorrentes.lote 
      arrayConteudo = arrayConteudo.unique()
    }
  }
  cpf = [];
  cnpj = [];
  for(dados in arrayConteudo){
    if(dados.tamanho() == 11){
      cpf <<  dados
      cpf = cpf.unique()
    }else{
      cnpj << dados
      cnpj = cnpj.unique()
    }
  }
  mapCredores = getCredor([cpf: cpf, cnpj: cnpj]);
}
if(ehRecurso){
  mapRecursos = getRecursos(p_orcamentario)
}

for(mapRel in mapaBalVer) {
  if(mapRel.value.contasCorrentes != null && ehRecurso == true){ // TODO : Atualiza a descrição do recurso - retirar isso quando o balancete for ajustado
    for(aux in mapRel.value.contasCorrentes) {
      if(mapRecursos["$aux.lote"]){
        aux['lote'] = mapRecursos["$aux.lote"].numero.concat(" - ").concat(mapRecursos["$aux.lote"].descricao)
      }
    }
  }
  if(mapRel.value.contasCorrentes != null && ehCredor == true){ // TODO : Atualiza a descrição do recurso - retirar isso quando o balancete for ajustado
    for(aux in mapRel.value.contasCorrentes) {
      if(mapCredores["$aux.lote"]){
        aux['lote'] = mapCredores["$aux.lote"].cpfCnpj.concat(" - ").concat(mapCredores["$aux.lote"].nome)
      }
    }
  }
  
  // contas correntes
  if(mapRel.value.contasCorrentes != null){
    // agrupa conta corrente para não duplicar varias vezes o conteudo do conta corrente
    def newMapGroupBy = [:]
    for(cc in mapRel.value.contasCorrentes){
      chaveGroupBy = [lote: cc.lote]
      if(newMapGroupBy[chaveGroupBy]){
        newMapGroupBy[chaveGroupBy] << [
          saldoAntDebito: newMapGroupBy[chaveGroupBy].saldoAntDebito + (cc.tipoSaldoAnt == "D" ? cc.saldoAnt.abs() : 0.00),
          saldoAntCredito: newMapGroupBy[chaveGroupBy].saldoAntCredito + (cc.tipoSaldoAnt == "C" ? cc.saldoAnt.abs() : 0.00),
          totalDebito: newMapGroupBy[chaveGroupBy].totalDebito + cc.debito,
          totalCredito: newMapGroupBy[chaveGroupBy].totalCredito + cc.credito,
          saldoAtualDebito: newMapGroupBy[chaveGroupBy].saldoAtualDebito + (cc.tipoSaldoAtual == "D" ? cc.saldoAtual.abs() : 0.00),
          saldoAtualCredito: newMapGroupBy[chaveGroupBy].saldoAtualCredito + (cc.tipoSaldoAtual == "C" ? cc.saldoAtual.abs() : 0.00)
        ]
      }else{
        newMapGroupBy[chaveGroupBy] = [
          saldoAntDebito: (cc.tipoSaldoAnt == "D" ? cc.saldoAnt.abs() : 0.00),
          saldoAntCredito: (cc.tipoSaldoAnt == "C" ? cc.saldoAnt.abs() : 0.00),
          totalDebito: cc.debito,
          totalCredito: cc.credito,
          saldoAtualDebito: (cc.tipoSaldoAtual == "D" ? cc.saldoAtual.abs() : 0.00),
          saldoAtualCredito: (cc.tipoSaldoAtual == "C" ? cc.saldoAtual.abs() : 0.00)
        ]
      }
      
    }
    def arrayGroupBy = []
    newMapGroupBy.each { k,v ->
      arrayGroupBy << [
        lote: k.lote,
        saldoAnt: (v.saldoAntDebito - v.saldoAntCredito).abs(),        
        tipoSaldoAnt:  funcTipoSaldo((v.saldoAntDebito - v.saldoAntCredito),mapRel.value.mascara),
        debito: v.totalDebito,
        credito: v.totalCredito,
        saldoAtual: (v.saldoAtualDebito - v.saldoAtualCredito).abs(),
        tipoSaldoAtual: funcTipoSaldo((v.saldoAtualDebito - v.saldoAtualCredito),mapRel.value.mascara)
      ]
    }
    mapRel.value['contasCorrentes'] = arrayGroupBy
  }
  
  quebraEntidade = false;
  if(mapRel.value.tipoConta == "A" || mapRel.value.nivel == Integer.valueOf(nivel)){
    quebraEntidade = true;
  }
  
  def line = [
      mascara: mapRel.value.mascara,
      descricaoConta: mapRel.value.descricaoConta,
      idEntidade: Integer.valueOf(String.valueOf(mapRel.value.idEntidade)),
      nomeEntidade: mapRel.value.nomeEntidade,
      saldoAnt: mapRel.value.saldoAnt,
      tipoSaldoAnt: mapRel.value.tipoSaldoAnt,
      debito: mapRel.value.debito,
      credito: mapRel.value.credito,
      saldoAtual: mapRel.value.saldoAtual,
      tipoSaldoAtual: mapRel.value.tipoSaldoAtual,
      demonstraContaCorrente: mapRel.value.demonstraContaCorrente,
      contasCorrentes: mapRel.value.contasCorrentes,
      totalSaldoAnt: totalSaldoAnt.abs(),
      totalDebito: totalDebito,
      totalCredito: totalCredito,
      totalSaldoAtual: totalSaldoAtual.abs(),
      totalTipoSaldoAnt : totalTipoSaldoAnt,
      totalTipoSaldoAtual: totalTipoSaldoAtual,
      relatoriosDinamicos: "",
      quebraEntidade: quebraEntidade,
      listaAssinaturas: listaAssinaturas,
      isContaCorrente: validaContaCorrente, 
      siaficIdentificacao: siaficIdentificacao
  ]
  println JSON.escrever(line)
  fonte.inserirLinha(line);
}

retornar fonte;