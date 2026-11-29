/*
Para as colunas do relatório "Caixa e equivalentes de caixa (a)", "Pagamentos antecipados (b)" e "Extraorçamentárias (f)",
os valores a serem buscados da fonte "balanceteMensalRecurso" deverão ser dos exercícios maior igual ao primeiro cadastro de saldo inicial bancário
existente na base (único jeito de descobrirmos o ano de implantação da base). Dúvidas, me procure.
*/

def esquema = [
  firstView: Esquema.lista(Esquema.objeto([
    recurso : Esquema.caracter,
    descricao : Esquema.caracter,
    recursoFormatado  : Esquema.caracter,
    conta : Esquema.caracter,
    descricaoConta : Esquema.caracter,
    valueA : Esquema.numero,
    valueB : Esquema.numero,
    valueC : Esquema.numero,
    valueD : Esquema.numero,
    valueE : Esquema.numero
  ])),
  totalFirstViewA :  Esquema.numero,
  totalFirstViewB :  Esquema.numero,
  totalFirstViewC :  Esquema.numero,
  totalFirstViewD :  Esquema.numero,
  totalFirstViewE :  Esquema.numero,
  enableFirstView : Esquema.caracter,
  secondView: Esquema.lista(Esquema.objeto([
    sortOne : Esquema.inteiro,
    sortTwo : Esquema.inteiro,
    recurso : Esquema.caracter,
    descricao : Esquema.caracter,
    recursoFormatado  : Esquema.caracter,
    conta : Esquema.caracter,
    descricaoConta : Esquema.caracter,
    valueA : Esquema.numero,
    valueB : Esquema.numero,
    valueC : Esquema.numero,
    valueD : Esquema.numero,
    valueE : Esquema.numero
  ])),
  totalSecondViewA  : Esquema.numero,
  totalSecondViewB  : Esquema.numero,
  totalSecondViewC  : Esquema.numero,
  totalSecondViewD  : Esquema.numero,
  totalSecondViewE  : Esquema.numero,
  enableSecondView : Esquema.caracter,
  thirdView: Esquema.lista(Esquema.objeto([
    recurso : Esquema.caracter,
    descricao : Esquema.caracter,
    recursoFormatado  : Esquema.caracter,
    conta : Esquema.caracter,
    descricaoConta : Esquema.caracter,
    valueA : Esquema.numero,
    valueB : Esquema.numero,
    valueC : Esquema.numero,
    valueD : Esquema.numero,
    valueE : Esquema.numero
  ])),
  totalThirdViewA :  Esquema.numero,
  totalThirdViewB :  Esquema.numero,
  totalThirdViewC :  Esquema.numero,
  totalThirdViewD :  Esquema.numero,
  totalThirdViewE :  Esquema.numero,
  enableThirdView : Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                    cpf: Esquema.caracter,
                                    funcao: Esquema.caracter,
                                    complemento: Esquema.caracter ])
];
def fonte = Dados.dinamico.v2.novo(esquema);

// VARIAVEIS TOTAIS
def totalFirstViewA = 0.00
def totalFirstViewB = 0.00
def totalFirstViewC = 0.00
def totalFirstViewD = 0.00
def totalFirstViewE = 0.00
def totalSecondViewA = 0.00
def totalSecondViewB = 0.00
def totalSecondViewC = 0.00
def totalSecondViewD = 0.00
def totalSecondViewE = 0.00

/*PARAMETROS*/
// TODO : [PARAMETROS]

exercicio       = parametros.exercicio.valor;
consolidado     = parametros.consolidado?.selecionado?.valor;
entidades       = parametros.entidades?.selecionados?.valor?:nulo;
mes_fim         = parametros.mes_fim.selecionado?.valor?:nulo;
//agrupar_recurso = parametros.agrupar_recurso.selecionado?.valor?:nulo;
assinantes      = parametros.assinantes?.valor?:nulo;
paramDif = ((parametros.somenteDiferenca.selecionado.valor == "NAO") ? false : true)


ultimoDiaMes = { mes,ano ->
  mes = Integer.valueOf(String.valueOf(mes))
  ano = Integer.valueOf(String.valueOf(ano))
  if(mes == 12){
    ultimoDia = Datas.data(ano,mes,31)
  }else{
    ultimoDia = (Datas.data(ano,(mes+1),1) - 1.dia)
  }
  return ultimoDia
}

calcula = { param ->
  vlCalculo = 0.0
  switch(param) {
    case {it -> it.valueB > 0 && it.valueD > 0} : vlCalculo = (param.valueB - param.valueD) ; break;
    case {it -> it.valueB < 0 && it.valueD < 0} : vlCalculo = (param.valueB - param.valueD) ; break;
    case {it -> it.valueB < 0 && it.valueD > 0 && it.valueB.abs() > it.valueD} : vlCalculo = ((param.valueB.abs() - param.valueD)*-1) ; break;
    case {it -> it.valueB < 0 && it.valueD > 0 && it.valueD > it.valueB.abs()} : vlCalculo = (param.valueD - param.valueB.abs()) ; break;
    case {it -> it.valueB > 0 && it.valueD < 0 && it.valueD.abs() > it.valueB} : vlCalculo = ((param.valueD.abs() - param.valueB) *-1) ; break;
    case {it -> it.valueB > 0 && it.valueD < 0 } : vlCalculo = (param.valueB - param.valueD.abs()) ; break;
    default : vlCalculo = (param.valueB - param.valueD)  ; break ;
  }
  return vlCalculo
}


// componente para recurso formatado
utilitariosCloud = importar('utilitarios_contabil_cloud'); // TODO : [PARAMETROS]
def siaficIdentificacao = utilitariosCloud.siaficIdentificacao()
configuracoesOrcamentarias = utilitariosCloud.configuracoesCloud(exercicio);
idConfiguracaoRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"} ;
  idConfig = idConfiguracaoRecurso["id"];
mascaraRecurso = utilitariosCloud.formatacaoMascara(idConfiguracaoRecurso);


// LISTA ASSINATURAS
listaAssinaturas = [];
listaAssinaturas = utilitariosCloud.geraAssinaturaPorConfiguracao(assinantes)
imprimir "listaAssinaturas: $listaAssinaturas"


// pré definindo as entidades conforme os parâmetros
def fonteEntidades = Dados.contabilidade.v1.entidades
def camposEntidades = "id"
def criterioEntidades = "";
def entidade = ""
if(consolidado == "N" && entidades != null){
  entidade = entidades.join(",")
  criterioEntidades = "id in ($entidade)"
}else{
  criterioEntidades = "id > 0 ";
}
def dadosEntidade = fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)
def listaEntidade = [];
for (e in dadosEntidade){
  listaEntidade << e.id
}
if(listaEntidade.size() > 0) { entidade = listaEntidade.join(","); }

// RECURSOS DA ADM RECURSOS
newMapAdmRecurso = [:]
fonteAdministracoesRecursos = Dados.contabilidade.v1.administracoesRecursos.busca(campos: "recurso(id, numero, descricao, tipo)",criterio : "exercicio.ano = $exercicio");
for(itAdm in fonteAdministracoesRecursos) {
  chave = [idRecurso : itAdm.recurso.id]
  if(!newMapAdmRecurso[chave]){newMapAdmRecurso[chave] = [isAdmRec : true]}
} // FIM


// RECURSOS DA BASE
mapRecursos = [:]
adminRecursos =  Dados.contabilidade.v1.recursos;
camposFonte = "superavitFinanceiro,descricao, numeroFormatado, numero, id,recursoSuperavitFinanceiro(id,numero,numeroFormatado,numeroFormatadoReduzido,descricao,tipo)"
criterioFonte = "configuracao.id = $idConfig" // and id in (12256,11854,11872,11936)
// criterioFonte = "id in (20381,14276)"
adminRecursos = adminRecursos.busca(campos:camposFonte,criterio:criterioFonte/*, ordernacao : "numero asc"*/)
newMapRecursoSF = [:]
for(adminRec in adminRecursos) {
  def isRecursoSFAdmRecurso = false
  def chave = [idRecurso : adminRec.id]
  if((adminRec?.recursoSuperavitFinanceiro?.id?:false)){ // criando o map de recursos superavit
    def chaveSF = [idRecurso : adminRec.recursoSuperavitFinanceiro.id]
    if(!newMapRecursoSF[chaveSF]){
      isRecursoSFAdmRecurso =  ((newMapAdmRecurso[chaveSF] == null) ? false : true) // verifica se o recurso principal é vinculado a uma adm de recurso
      //def isRecursoAdmRecurso =  ((newMapAdmRecurso[chave] == null) ? false : true) // verifica se o recurso principal é vinculado a uma adm de recurso
      //def isRecursoAdmRecurso =  ((newMapAdmRecurso[chave] == null) ? false : true) // verifica se o recurso principal é vinculado a uma adm de recurso
      newMapRecursoSF[chaveSF] = [
        isRecursoSFAdmRecurso : ((newMapAdmRecurso[chaveSF] == null) ? false : true),
        idRecurso : adminRec.id,
        numero : adminRec.numero,
        numeroFormatado : adminRec.numeroFormatado,
        descricao  : adminRec.descricao,
        numeroFormatado : utilitariosCloud.formatarCampo(mascaraRecurso, adminRec.numero),
        isRecursoAdmRecurso : ((newMapAdmRecurso[chave] == null) ? false : true)
      ]
    }
  }
  if(!mapRecursos[chave]) { // criando o map de recursos
    def aux = ((newMapAdmRecurso[chave] == null) ? false : true)
    mapRecursos[chave] = [
      numero : adminRec.numero,
      descricao  : adminRec.descricao,
      numeroFormatado : adminRec.numeroFormatado,
      superavitFinanceiro : adminRec.superavitFinanceiro,
      isRecursoAdmRecurso : aux,
      idRecursoSF : (adminRec?.recursoSuperavitFinanceiro?.id?:null),
      descricaoRecursoSF : (adminRec?.recursoSuperavitFinanceiro?.descricao?:null),
      numeroRecursoSF : (adminRec?.recursoSuperavitFinanceiro?.numero?:null),
      numeroFormatadoRecursoSF : (((adminRec?.recursoSuperavitFinanceiro?.id?:null) == null) ? null : utilitariosCloud.formatarCampo(mascaraRecurso,adminRec.recursoSuperavitFinanceiro.numero)),
      isRecursoSFAdmRecurso : isRecursoSFAdmRecurso,
      isConta : false,
      notIsConta : false,
      multiplyConta : false
    ]
  }
}

mapRecursosContas = [:]
adminRecursosContas = Dados.contabilidade.v1.contaBancariaAdministracaoRecurso;
camposFonte = "contaBancariaEntidade(conta(banco(nome, numeroBanco), agencia(numeroAgencia, digitoAgencia),id,numero, digito),id,descricao), administracaoRecurso(recurso(id, numero,descricao,superavitFinanceiro), exercicio(ano))"
//camposFonte = "contaBancariaEntidade(conta(banco(nome, numeroBanco)"
criterioFonte = "administracaoRecurso.exercicio.ano = $exercicio" // and administracaoRecurso.recurso.id in (12318,11908)
// criterioFonte = "administracaoRecurso.exercicio.ano = $exercicio and administracaoRecurso.recurso.id in (20381,14276)"
adminRecursosContas = adminRecursosContas.busca(campos : camposFonte, criterio : criterioFonte)

for(adminRecConta in adminRecursosContas) {
  def nroConta = adminRecConta.contaBancariaEntidade.conta.numero
  nroConta = ((adminRecConta.contaBancariaEntidade?.conta?.digito?:null) == null) ? nroConta : nroConta.concat("-").concat(adminRecConta.contaBancariaEntidade.conta.digito)
  def idRecurso = adminRecConta.administracaoRecurso.recurso.id
  def chave = [idRecurso : idRecurso]
  def numero  = null
  def descricao = null
  def numeroFormatado = null
  if(newMapRecursoSF[chave]){// recurso superavit, acha ele e faz com que a conta dele sejá vinculada ao recurso principal.
    numero = newMapRecursoSF[chave].numero
    descricao = newMapRecursoSF[chave].descricao
    numeroFormatado = newMapRecursoSF[chave].numeroFormatado
    idRecurso = newMapRecursoSF[chave].idRecurso
  }
  chave = [
    idConta : adminRecConta.contaBancariaEntidade.id,
    idRecurso : idRecurso
  ]
  mapRecursosContas[chave] = [
    numero : ((numero == null) ? adminRecConta.administracaoRecurso.recurso.numero : numero),
    descricao  : ((descricao == null) ? adminRecConta.administracaoRecurso.recurso.descricao : descricao),
    numeroFormatado : ((numeroFormatado == null) ? mapRecursos[key = [idRecurso : adminRecConta.administracaoRecurso.recurso.id]].numeroFormatado : numeroFormatado),
    superavitFinanceiro : adminRecConta.administracaoRecurso.recurso.superavitFinanceiro,
    nroConta : nroConta,
    descricaoConta : adminRecConta.contaBancariaEntidade.descricao//,
    //            multiplyRecursos : false
  ]
}

// criando as flags dentro do map de recursos, para informar em qual quadro ele irá aparecer no relatório
mapRecursos.each{a,b ->
  if(mapRecursosContas.findAll{aux -> aux.key.idRecurso == a.idRecurso}.size() == 0){
    mapRecursos[a] << [notIsConta : true]
  }else{
    if(mapRecursosContas.findAll{aux -> aux.key.idRecurso == a.idRecurso}.size() == 1){
      mapRecursos[a] << [isConta : true]
    }else{
      //            if(mapRecursosContas.findAll{aux -> aux.key.idRecurso == a.idRecurso}.size() == 2){
      //                def obgAnt = null
      //                for(classifConta in mapRecursosContas.findAll{rec -> rec.key.idRecurso == a.idRecurso}){
      //                    if(obgAnt == null){
      //                        obgAnt = classifConta
      //                    }else{
      //                        imprimir obgAnt
      //                        imprimir classifConta
      //                        if(obgAnt.value.nroConta == classifConta.value.nroConta){
      //                            mapRecursos[a] << [isConta : true]
      //                        }else{
      //                            mapRecursos[a] << [multiplyConta : true]
      //                        }
      //                    }
      //                }
      //            }else{
      //
      //            }
      mapRecursos[a] << [multiplyConta : true]
    }
  }
}

// cria um map de contas bancarias para verificar se ela é administra mais de um recurso..

def fonteConta = Dados.contabilidade.v1.contasBancariasEntidades
def camposConta = "descricao, conta.id, conta.numero, conta.digito, conta.dataFechamento, conta.dataAbertura, conta.situacao, conta.tipo, contaCorrente, contaPoupanca, contaSalario, marcadores"
def dadosConta = fonteConta.busca(campos : camposConta , criterio : "entidade.id in ($entidade)")
def newMapContas = [:]
for(accountBank in dadosConta){
  def chave = [idConta : accountBank.id]
  def resultFind =   mapRecursosContas.findAll{it -> it.key.idConta == accountBank.id}.size()
  newMapContas[chave] = [
    descricaoConta: accountBank.descricao,
    nroConta: accountBank.conta.numero,
    digito: accountBank.conta.digito,
    notIsRecurso : ((resultFind == 0) ? true : false) ,
    isRecurso : ((resultFind == 1) ? true : false) ,
    multiplyRecursos : ((resultFind > 1) ? true : false)
  ]
}

//imprimir newMapContas
//return

// ano de implantação
def mapImplantacao = [:]
def anosImplantacao = []
def fonteDados = Dados.contabilidade.v1.entidades.busca(campos : "id");
for(entidades in fonteDados) {
  def fonteSaldo = Dados.contabilidade.v1.operacoesBancarias.saldosIniciaisBancarios;
  def ftSaldo = fonteSaldo.busca(campos: "id, operacaoBancaria(exercicio(ano), entidade(id, nome))", criterio : "operacaoBancaria.entidade.id = $entidades.id",ordenacao: "operacaoBancaria.exercicio.ano asc",primeiro : true)
  if(!ftSaldo){continue;}
  mapImplantacao[ftSaldo.operacaoBancaria.entidade.id] = [
    anoImpantacao : ftSaldo.operacaoBancaria.exercicio.ano
  ]
  anosImplantacao << ftSaldo.operacaoBancaria.exercicio.ano    
}
anosImplantacao = anosImplantacao.unique();


/*
CALCULA O SALDO INICIAL BANCÁRIO POR RECURSO (UM ITEM DO CALCULO DO 'SALDO RECURSO')
*/

def newMapSaldoRecurso = [:]
def newMapSaldoRecursoConta = [:]
for(entid in listaEntidade) {
  def exercicioImplantacao = mapImplantacao[entid]?.anoImpantacao?:exercicio; // se não tiver exercicio de implantação pega o exercicio do parametro
  
  def fonteSaldoInicialBancario = Dados.contabilidade.v1.saldoBancario.recurso;
  camposSaldoInicialBancario =  "entidade.id, saldoAnterior, recurso(numero, id, marcadores, tipo, descricao), contaBancariaEntidade.conta(numero, digito),contaBancariaEntidade.id";
  
  def dataInicial = "$exercicioImplantacao-01-01"
  def dataFinal = "$exercicioImplantacao-12-31"
  
  def dadosSaldoInicialBancario = fonteSaldoInicialBancario.busca(campos: camposSaldoInicialBancario,
                                                                  criterio: "entidadeId in ($entid)",
                                                                  // criterio: "entidadeId in ($entid) and recurso.id in (20381,14276)",
                                                                  parametros: [dataInicial: "$dataInicial", dataFinal: "$dataFinal"])
  // soma da coluna "saldoAnterior" da fonte de dados saldoBancario.recurso (passando como parâmetro 01-jan) para o recurso em questão
  for(itemSaldoInicialBancario in dadosSaldoInicialBancario){
    // if(itemSaldoInicialBancario.recurso.numero in ["0010510010504010000","0010530010504010000"]) imprimir itemSaldoInicialBancario ; // numero do recurso...
    
    def  chave = [idRecurso : itemSaldoInicialBancario.recurso.id]
    //imprimir chave
    // verifica se é recurso superavit para consolidar os valores para o recurso principal
    isAdmRecurso = false
    if(newMapRecursoSF[chave]){
      //  imprimir "1 . superavit"
      isAdmRecurso = newMapRecursoSF[chave].isRecursoSFAdmRecurso
      if(mapRecursos[[idRecurso : newMapRecursoSF[chave].idRecurso]]){
        isAdmRecurso = true
        chave = [
          idRecurso : newMapRecursoSF[chave].idRecurso,
          isAdmRecurso : isAdmRecurso  // o recurso principal assume a caracteristica do recuro SF, onde ele pode ser da adm recurso ou não
        ]
      }else{
        chave = [
          idRecurso : newMapRecursoSF[chave].idRecurso,
          isAdmRecurso : isAdmRecurso  // o recurso principal assume a caracteristica do recuro SF, onde ele pode ser da adm recurso ou não
        ]
      }
    }else{
      if(mapRecursos[chave]){
        //    imprimir "2 . principal"
        isAdmRecurso = mapRecursos[chave].isRecursoAdmRecurso
        chave = [
          idRecurso : chave.idRecurso,
          isAdmRecurso : isAdmRecurso
        ]
      }else{
        continue; // TODO : voltar aqui nas proximas melhorias
      } // se ele não for de nenhum desses casos por hora estamos descartando esse registro, isso impacta tanto para o saldo recurso coluna (a) como a saldo bancario coluna (b)
    } // condições finalizadas, executar agrupamento
    
    if(newMapSaldoRecurso[chave]){
      newMapSaldoRecurso[chave] << [
        valorSaldoInicial : newMapSaldoRecurso[chave].valorSaldoInicial + itemSaldoInicialBancario.saldoAnterior
      ]
    }else{
      newMapSaldoRecurso[chave] = [
        valorSaldoInicial : itemSaldoInicialBancario.saldoAnterior,
        valorSaldoMovRec : 0.00
      ]
    }
    
    //chave = [idConta : itemSaldoInicialBancario.contaBancariaEntidade.id,  idRecurso : itemSaldoInicialBancario.recurso.id]
    chave = [idConta : itemSaldoInicialBancario.contaBancariaEntidade.id,  idRecurso : chave.idRecurso , isAdmRecurso : isAdmRecurso]
    if(newMapSaldoRecursoConta[chave]){
      newMapSaldoRecursoConta[chave] << [
        valorSaldoInicial : newMapSaldoRecursoConta[chave].valorSaldoInicial + itemSaldoInicialBancario.saldoAnterior
      ]
    }else{
      newMapSaldoRecursoConta[chave] = [
        valorSaldoInicial : itemSaldoInicialBancario.saldoAnterior,
        valorSaldoMovRec : 0.00
      ]
    }
  } //Fim percorrer saldo inicial bancario
}

for(entid in listaEntidade) {
  exercicioImplantacao = mapImplantacao[entid]?.anoImpantacao?:exercicio; // se não tiver exercicio de implantação pega o exercicio do parametro
  def range = exercicioImplantacao..exercicio
  // imprimir range 
  for(ano in range){
    def rangeMes =  "${ano}" == "${exercicio}" ? 1..Integer.valueOf("${mes_fim}") : 1..12 
    imprimir "${ano} >> ${rangeMes}"
    for(mmm in rangeMes){
      /* RECEITAS ORCAMENTARIAS - BALANCETE MENSAL RECURSO */
      def fonteBalanceteMensalRecurso = Dados.contabilidade.v1.balanceteMensalRecurso;
      def camposBalanceteMensalRecurso = "entidade.id, exercicio.ano, contaBancariaEntidade.conta(numero, digito),contaBancariaEntidade.id, dinheiro, recurso(id,numero,descricao,superavitFinanceiro,tipo), mes,"
      camposBalanceteMensalRecurso += " valorArrecadacaoOrcamentaria, valorArrecadacaoExtraorcamentaria, valorDevolucaoReceita, valorEmpenhadoLiquidar, valorLiquidadoPagar, valorRetidoEmpenho,"
      camposBalanceteMensalRecurso += " valorBaixadoEmpenho, valorDespesaExtra, valorRetidoDespesaExtra, valorBaixadoDespesaExtra, valorTransferenciaBancaria, valorAplicacaoBancaria,"
      camposBalanceteMensalRecurso += " valorResgateAplicacaoBancaria, valorDepositoBancario, valorSaqueBancario, valorAjusteBancario, valorAjusteRecurso,recurso.recursoSuperavitFinanceiro.numero"
      // def criterioBalanceteMensalRecurso = "exercicio.ano = $exercicio and mes <= $mes_fim and entidade.id in ($entidade) and enquadramento = 'DISPONIVEL'";
      def criterioBalanceteMensalRecurso = "entidade.id = $entid and enquadramento = 'DISPONIVEL' and exercicio.ano = $ano";
      //criterioBalanceteMensalRecurso += (ano == exercicio) ? " and mes <= $mes_fim" : " and mes <= 12"
      criterioBalanceteMensalRecurso += " and mes = ${mmm}"
      // criterioBalanceteMensalRecurso += " and recurso.id in (20381,14276)"
      // imprimir criterioBalanceteMensalRecurso
      //criterioBalanceteMensalRecurso += " and contaBancaria.id is not null and recurso.id is not null"
      def dadosBalanceteMensalRecurso = fonteBalanceteMensalRecurso.busca(campos: camposBalanceteMensalRecurso,
                                                                          criterio: criterioBalanceteMensalRecurso)
      for(itemBalanceteMensalRecurso in dadosBalanceteMensalRecurso){
        // if(itemBalanceteMensalRecurso.recurso.numero in ["0010510010504010000","0010530010504010000"]) imprimir itemBalanceteMensalRecurso ; // numero do recurso...
        
        // variaveis auxiliares
        def contaBancaria = itemBalanceteMensalRecurso?.contaBancariaEntidade?.conta?.numero?:null
        // verifica se existe conta
        if(contaBancaria == null){ continue; } // TODO : isso irá sair quando o relatório tiver outros quadros
        
        def valorBalanceteMensalRecurso = (itemBalanceteMensalRecurso.valorArrecadacaoOrcamentaria +
                                           itemBalanceteMensalRecurso.valorArrecadacaoExtraorcamentaria +
                                           itemBalanceteMensalRecurso.valorDevolucaoReceita +
                                           itemBalanceteMensalRecurso.valorEmpenhadoLiquidar +
                                           itemBalanceteMensalRecurso.valorLiquidadoPagar +
                                           itemBalanceteMensalRecurso.valorRetidoEmpenho +
                                           itemBalanceteMensalRecurso.valorBaixadoEmpenho +
                                           itemBalanceteMensalRecurso.valorDespesaExtra +
                                           itemBalanceteMensalRecurso.valorRetidoDespesaExtra +
                                           itemBalanceteMensalRecurso.valorBaixadoDespesaExtra +
                                           itemBalanceteMensalRecurso.valorTransferenciaBancaria +
                                           itemBalanceteMensalRecurso.valorAplicacaoBancaria +
                                           itemBalanceteMensalRecurso.valorResgateAplicacaoBancaria +
                                           itemBalanceteMensalRecurso.valorDepositoBancario +
                                           itemBalanceteMensalRecurso.valorSaqueBancario +
                                           itemBalanceteMensalRecurso.valorAjusteBancario +
                                           itemBalanceteMensalRecurso.valorAjusteRecurso)
        // acha o digo ou não da conta
        if(itemBalanceteMensalRecurso.contaBancariaEntidade.conta.digito){
          contaBancaria += "-".concat(itemBalanceteMensalRecurso.contaBancariaEntidade.conta.digito)
        }
        
        def idRecurso  = itemBalanceteMensalRecurso.recurso.id
        def chave = [idRecurso  : idRecurso]
        //    imprimir ((newMapRecursoSF[chave] == null ) ? "not newMapRecursoSF" : newMapRecursoSF[chave])
        //    imprimir ((mapRecursos[chave] == null ) ? "not mapRecursos" : mapRecursos[chave])
        // verifica se é recurso superavit para consolidar os valores para o recurso principal
        def isAdmRecurso = false
        if(newMapRecursoSF[chave]){
          // imprimir "Superavit : ${newMapRecursoSF[chave]}"
          isAdmRecurso = newMapRecursoSF[chave].isRecursoSFAdmRecurso
          if(mapRecursos[[idRecurso  : idRecurso]]){
            isAdmRecurso = true
            chave = [
              idRecurso : newMapRecursoSF[chave].idRecurso,
              isAdmRecurso : isAdmRecurso  // o recurso principal assume a caracteristica do recuro SF, onde ele pode ser da adm recurso ou não
            ]
          }else{
            chave = [
              idRecurso : newMapRecursoSF[chave].idRecurso,
              isAdmRecurso : isAdmRecurso  // o recurso principal assume a caracteristica do recuro SF, onde ele pode ser da adm recurso ou não
            ]
          }
          // imprimir "Superavit Chave : ${chave} >> $valorBalanceteMensalRecurso"
        }else{
          if(mapRecursos[chave]){
            isAdmRecurso = mapRecursos[chave].isRecursoAdmRecurso
            chave = [idRecurso : chave.idRecurso, isAdmRecurso : isAdmRecurso]
          }else{
            continue; // TODO : voltar aqui nas proximas melhorias
          } // se ele não for de nenhum desses casos por hora estamos descartando esse registro, isso impacta tanto para o saldo recurso coluna (a) como a saldo bancario coluna (b)
        } // condições finalizadas, executar agrupamento
        
        if(newMapSaldoRecurso[chave]){
          newMapSaldoRecurso[chave] << [
            valorSaldoMovRec : newMapSaldoRecurso[chave].valorSaldoMovRec + valorBalanceteMensalRecurso
          ]
        }else{
          newMapSaldoRecurso[chave] = [
            valorSaldoInicial : 0.00,
            valorSaldoMovRec : valorBalanceteMensalRecurso
          ]
        }
        
        chave = [idConta : itemBalanceteMensalRecurso.contaBancariaEntidade.id , idRecurso  : chave.idRecurso , isAdmRecurso : isAdmRecurso]
        if(newMapSaldoRecursoConta[chave]){
          // imprimir valorBalanceteMensalRecurso
          newMapSaldoRecursoConta[chave] << [
            valorSaldoMovRec : newMapSaldoRecursoConta[chave].valorSaldoMovRec + valorBalanceteMensalRecurso
          ]
        }else{
          // imprimir valorBalanceteMensalRecurso
          newMapSaldoRecursoConta[chave] = [
            valorSaldoInicial : 0.00,
            valorSaldoMovRec : valorBalanceteMensalRecurso
          ]
        }
      }
    }
  }
}
/*
FIM DO CALCULO DO SALDO POR RECURSO 'SALDO RECURSO'
*/

/*imprimir newMapSaldoRecursoConta
imprimir "*************"*/

/*
CALCULO DO SALDO ATUAL BANCÁRIO
*/
def newMapSaldoAtualBancario = [:]
for(entid in listaEntidade) {
  def fonteSaldoBancario = Dados.contabilidade.v1.saldoBancario;
  def camposSaldoInicialBancario =  "entidade.id, saldoAnterior,saldoAtual, contaBancariaEntidade.conta(id,numero, digito),contaBancariaEntidade(id,descricao)";
  def dataInicial = Datas.data(exercicio,1,1).formatar('yyyy-MM-dd')
  def dataFinal = ultimoDiaMes(mes_fim,exercicio).formatar('yyyy-MM-dd')
  def ftSaldoBancario = fonteSaldoBancario.busca(campos: camposSaldoInicialBancario,
                                                 criterio: "entidadeId in ($entid)",
                                                 parametros: [dataInicial: "$dataInicial", dataFinal: "$dataFinal"])
  // soma da coluna "saldoAnterior" da fonte de dados saldoBancario.recurso (passando como parâmetro 01-jan) para o recurso em questão
  for(saldoBancario in ftSaldoBancario){
    def chave = [idConta :  saldoBancario.contaBancariaEntidade.id]
    if(newMapSaldoAtualBancario[chave]){
      newMapSaldoAtualBancario[chave] << [
        saldoAtual : newMapSaldoAtualBancario[chave].saldoAtual + saldoBancario.saldoAtual
      ]
    }else{
      newMapSaldoAtualBancario[chave] = [
        numero : saldoBancario.contaBancariaEntidade.conta.numero,
        digito : saldoBancario.contaBancariaEntidade.conta.digito,
        saldoAtual : saldoBancario.saldoAtual
      ]
    }
  }
}
/*
FIM DO CALCULO DO SALDO ATUAL BANCÁRIO
*/

imprimir newMapSaldoRecurso
imprimir newMapSaldoRecursoConta


// DESENVOLVIMENTO DOS QUADROS
// QUADRO 1 -  "Recursos administrados por uma conta bancária"
// TODO : Falta a ordenação do mapa
def firstView = []
for(map in mapRecursos.findAll{first -> first.value.isConta == true}){
  //imprimir map
  def chave = []
  def valueA = 0.00;
  def valueB = 0.00;
  def valueC = 0.00;
  def valueD = 0.00;
  def valueE = 0.00;
  def conta = "-";
  def descricaoConta = ""
  def idConta = 0 ;
  for(it in mapRecursosContas.find{aux -> aux.key.idRecurso == map.key.idRecurso}){
    idConta = it.key.idConta
    conta = it.value.nroConta
    descricaoConta = it.value.descricaoConta
  }
  def idRecurso = map.key.idRecurso
  def isAdmRecurso = ((map.value.isRecursoSFAdmRecurso == true) ? map.value.isRecursoSFAdmRecurso : map.value.isRecursoAdmRecurso)
  if(isAdmRecurso == false){continue ; } // TODO : Ver um meio mais elegante de trabalhar com isso, talvez fazendo um filtro direto no find do mapa.
  if(map.value.superavitFinanceiro == true){
    chave = [idRecurso : idRecurso] // não precisamos mais buscar por recurso superavit visto que já fizemos esse agrupamento anteriormente.
    idRecurso = newMapRecursoSF[chave].idRecurso
    isAdmRecurso = newMapRecursoSF[chave].isRecursoSFAdmRecurso
  }
  
  chave = [ idRecurso : idRecurso , isAdmRecurso : isAdmRecurso]
  valueA = ((newMapSaldoRecurso[chave] != null) ? (newMapSaldoRecurso[chave].valorSaldoInicial +  newMapSaldoRecurso[chave].valorSaldoMovRec) :  0.00)
  chave = [ idConta : idConta]
  valueB = ((newMapSaldoAtualBancario[chave] != null) ? (newMapSaldoAtualBancario[chave].saldoAtual) :  0.00)
  //valueC = (Numeros.arredonda(valueA,2) - Numeros.arredonda(valueB,2))
  valueC = calcula([valueB : Numeros.arredonda(valueA,2), valueD : Numeros.arredonda(valueB,2)])
  chave = [idConta : idConta , idRecurso : idRecurso , isAdmRecurso : isAdmRecurso]
  valueD = ((newMapSaldoRecursoConta[chave] != null) ? (newMapSaldoRecursoConta[chave].valorSaldoInicial  + newMapSaldoRecursoConta[chave].valorSaldoMovRec ): 0.00)
  valueE = calcula([valueB : valueB, valueD : valueD])
  
  firstView << [
    recurso : map.value.numero,
    descricao : map.value.descricao,
    recursoFormatado  : map.value.numeroFormatado,
    conta : conta,
    descricaoConta :  descricaoConta,
    valueA : valueA,
    valueB : valueB,
    valueC : valueC,
    valueD : valueD,
    valueE : valueE
  ]
  
  // TODO : voltar e conferir os somatórios, debugar e imprimir para jogar na planilha google e ver se os saldos batem.
  // totalizadores
  if(paramDif == true){
    if(valueC != 0 || valueE != 0 || valueC != 0.00 || valueE != 0.00){
      totalFirstViewA  = totalFirstViewA + valueA
      totalFirstViewB  = totalFirstViewB + valueB
      totalFirstViewC  = totalFirstViewC + valueC
      totalFirstViewD  = totalFirstViewD + valueD
      totalFirstViewE  = totalFirstViewE + valueE
    }
  }else{
    totalFirstViewA  = totalFirstViewA + valueA
    totalFirstViewB  = totalFirstViewB + valueB
    totalFirstViewC  = totalFirstViewC + valueC
    totalFirstViewD  = totalFirstViewD + valueD
    totalFirstViewE  = totalFirstViewE + valueE
  }
}
//imprimir firstView



// QUADRO 2 - "Recursos administrados por mais de uma conta bancária"
def secondView = []
def sortOne = 0
def indexView = 0 ;
totalSecondViewA  = 0.00
totalSecondViewB  = 0.00
totalSecondViewC  = 0.00
totalSecondViewD  = 0.00
totalSecondViewE  = 0.00

mapRecursos.findAll{second -> second.value.multiplyConta == true}.sort{it -> it.value.numero}.each{ a,b ->
  indexView++ // indice do quadro
    def indexUpdate = indexView // indice para dar o update de uma coluna
  
  sortOne++  // ordenador 1
    def sortTwo = 1
  def recurso  = b.numeroFormatado
  def descricao  = b.descricao
  def conta = " - "
  def chave = [ idRecurso : a.idRecurso , isAdmRecurso: true]
  def valueA = ((newMapSaldoRecurso[chave] != null) ? (newMapSaldoRecurso[chave].valorSaldoInicial +  newMapSaldoRecurso[chave].valorSaldoMovRec) : 0.00)
  def valueB = 0.00
  def valueC = 0.00
  def valueD = 0.00
  def valueE = 0.00
  // totalizadores
  totalSecondViewA  = totalSecondViewA + valueA
  totalSecondViewB  = totalSecondViewB + valueB
  totalSecondViewD  = totalSecondViewD + valueD
  totalSecondViewE  = totalSecondViewE + valueE
  
  def  valueAccount = 0.00 // total das contas bancárias
  secondView << [
    sortOne : sortOne,
    sortTwo : sortTwo,
    recurso : b.numero,
    descricao : b.descricao,
    recursoFormatado  : b.numeroFormatado,
    conta : " - ",
    descricaoConta : " - ",
    valueA : valueA,
    valueB : valueB,
    valueC : valueC,
    valueD : valueD,
    valueE : valueE
  ]
  for(it in mapRecursosContas.findAll{aux -> aux.key.idRecurso == a.idRecurso}){
    //if(newMapContas.find{contas -> contas.key.idConta == it.key.idConta}.isRecurso == false){continue;} // mostrar somente as contas que administram mais de um recurso
    indexView++ // indice do quadro
      sortTwo++
      def subViewValueA =  0.00
    chave = [ idConta : it.key.idConta ]
    def subViewValueB =  ((newMapSaldoAtualBancario[chave] != null) ? (newMapSaldoAtualBancario[chave].saldoAtual) :  0.00)
    valueAccount = valueAccount + subViewValueB
    def subViewValueC =  0.00
    chave = [idConta : it.key.idConta , idRecurso : a.idRecurso , isAdmRecurso : true]
    //  subViewValueD =  ((newMapSaldoAtualBancarioRecurso[chave] != null) ? newMapSaldoAtualBancarioRecurso[chave].saldoAtual : 0.00)
    def subViewValueD = ((newMapSaldoRecursoConta[chave] != null) ? (newMapSaldoRecursoConta[chave].valorSaldoInicial  + newMapSaldoRecursoConta[chave].valorSaldoMovRec ): 0.00)
    def subViewValueE = calcula(valueB : subViewValueB, valueD : subViewValueD)
    // totalizadores
    totalSecondViewA  = totalSecondViewA + subViewValueA
    totalSecondViewB  = totalSecondViewB + subViewValueB
    totalSecondViewD  = totalSecondViewD + subViewValueD
    totalSecondViewE  = totalSecondViewE + subViewValueE
    secondView << [
      sortOne : sortOne,
      sortTwo : sortTwo,
      recurso : " - ",
      descricao : " - ",
      recursoFormatado  : " - ",
      conta : it.value.nroConta,
      descricaoConta : it.value.descricaoConta,
      valueA : subViewValueA,
      valueB : subViewValueB,
      valueC : subViewValueC,
      valueD : subViewValueD,
      valueE : subViewValueE
    ]
  }
  // atualizar o valor da coluna diferença (c) = a-b
  //secondView[(indexUpdate-1)]['valueC'] = (secondView[(indexUpdate-1)].valueA - valueAccount)
  secondView[(indexUpdate-1)]['valueC'] = calcula(valueB : secondView[(indexUpdate-1)].valueA, valueD : valueAccount)
  totalSecondViewC  = totalSecondViewC + secondView[(indexUpdate-1)].valueC
}

//imprimir secondView

// QUADRO 3 - "Contas Bancárias que administram mais de um recurso"


def thirdView = []
def totalThirdViewA  = 0.00
def totalThirdViewB  = 0.00
def totalThirdViewC  = 0.00
def totalThirdViewD  = 0.00
def totalThirdViewE  = 0.00

for(map in newMapContas.findAll{third -> third.value.multiplyRecursos == true}){
  for(mapRec in mapRecursosContas.findAll{contasMap -> contasMap.key.idConta == map.key.idConta}){
    chave = [idRecurso : mapRec.key.idRecurso]
    if(mapRecursos[chave].isConta == false){ continue; } // garantindo que o quadro 3 terá apenas recursos administrados por uma conta só.
    //imprimir map
    def chave = []
    def valueA = 0.00;
    def valueB = 0.00;
    def valueC = 0.00;
    def valueD = 0.00;
    def valueE = 0.00;
    
    chave = [ idRecurso : mapRec.key.idRecurso , isAdmRecurso : true]
    valueA = ((newMapSaldoRecurso[chave] != null) ? (newMapSaldoRecurso[chave].valorSaldoInicial +  newMapSaldoRecurso[chave].valorSaldoMovRec) :  0.00)
    chave = [ idConta : mapRec.key.idConta]
    valueB = ((newMapSaldoAtualBancario[chave] != null) ? (newMapSaldoAtualBancario[chave].saldoAtual) :  0.00)
    //valueC = (Numeros.arredonda(valueA,2) - Numeros.arredonda(valueB,2))
    valueC = calcula([valueB : Numeros.arredonda(valueA,2), valueD : Numeros.arredonda(valueB,2)])
    chave = [idConta : mapRec.key.idConta , idRecurso : mapRec.key.idRecurso , isAdmRecurso : true]
    //valueD = ((newMapSaldoAtualBancarioRecurso[chave] != null) ? newMapSaldoAtualBancarioRecurso[chave].saldoAtual : 0.00)
    valueD = ((newMapSaldoRecursoConta[chave] != null) ? (newMapSaldoRecursoConta[chave].valorSaldoInicial  + newMapSaldoRecursoConta[chave].valorSaldoMovRec ): 0.00)
    valueE = calcula([valueB : valueB, valueD : valueD])
    
    thirdView << [
      recurso : mapRec.value.numero,
      descricao : mapRec.value.descricao,
      recursoFormatado  : mapRec.value.numeroFormatado,
      conta : mapRec.value.nroConta,
      descricaoConta :  mapRec.value.descricaoConta,
      valueA : valueA,
      valueB : valueB,
      valueC : valueC,
      valueD : valueD,
      valueE : valueE
    ]
    // totalizadores
    if(paramDif == true){
      if(valueC != 0 || valueE != 0 || valueC != 0.00 || valueE != 0.00){
        totalThirdViewA  = totalThirdViewA + valueA
        totalThirdViewB  = totalThirdViewB + valueB
        totalThirdViewC  = totalThirdViewC + valueC
        totalThirdViewD  = totalThirdViewD + valueD
        totalThirdViewE  = totalThirdViewE + valueE
      }
    }else{
      totalThirdViewA  = totalThirdViewA + valueA
      totalThirdViewB  = totalThirdViewB + valueB
      totalThirdViewC  = totalThirdViewC + valueC
      totalThirdViewD  = totalThirdViewD + valueD
      totalThirdViewE  = totalThirdViewE + valueE
    }
    
  }
}

//imprimir thirdView

// mostra somente se tiver diferenças se não mostra tudo.
if(paramDif){
  firstView = firstView.findAll{it -> it.valueC != 0 || it.valueE != 0 || it.valueC != 0.00 || it.valueE != 0.00} // filtra
  firstView = firstView.sort {it -> it.recurso} // ordena
  
  secondView = secondView.sort {a,b -> a.sortOne <=> b.sortOne ?:  a.sortTwo <=> b.sortTwo}
  /*secondView = secondView.findAll{it -> it.valueC != 0 || it.valueE != 0 } // filtra
secondView = secondView.sort {it -> it.recurso} // ordena*/
  // TODO : colocar os outros quadros aqui
  thirdView = thirdView.findAll{it -> it.valueC != 0 || it.valueE != 0 || it.valueC != 0.00 || it.valueE != 0.00} // filtra
  thirdView = thirdView.sort {it -> it.recurso} // ordena
  
}else{
  // TODO : verificar a ordenação das listar por recurso, mesmo ordenando não está funcionando corretamente a ordenação.
  firstView = firstView.sort {it -> it.recurso} // ordena
  secondView = secondView.sort {a,b -> a.sortOne <=> b.sortOne ?:  a.sortTwo <=> b.sortTwo}
  thirdView = thirdView .sort {it -> it.recurso} // ordena
}

//visibilidade dos quadros
def enableFirstView = ((firstView.size() > 0) ? "true" : "false")
def enableSecondView = ((secondView.size() > 0) ? "true" : "false")
def enableThirdView = ((thirdView.size() > 0) ? "true" : "false")

fonte.inserirLinha([
  enableFirstView : enableFirstView,
  firstView : firstView,
  totalFirstViewA : totalFirstViewA,
  totalFirstViewB : totalFirstViewB,
  totalFirstViewC : totalFirstViewC,
  totalFirstViewD : totalFirstViewD,
  totalFirstViewE : totalFirstViewE,
  secondView : secondView,
  totalSecondViewA  : totalSecondViewA,
  totalSecondViewB  : totalSecondViewB,
  totalSecondViewC  : totalSecondViewC,
  totalSecondViewD  : totalSecondViewD,
  totalSecondViewE  : totalSecondViewE,
  enableSecondView : enableSecondView,
  thirdView : thirdView,
  totalThirdViewA  : totalThirdViewA,
  totalThirdViewB  : totalThirdViewB,
  totalThirdViewC  : totalThirdViewC,
  totalThirdViewD  : totalThirdViewD,
  totalThirdViewE  : totalThirdViewE,
  enableThirdView : enableThirdView,
  siaficIdentificacao: siaficIdentificacao,
  listaAssinaturas: listaAssinaturas
])

retornar fonte