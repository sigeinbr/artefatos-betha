def script = importar "vdc.script"
def numeros = importar "vdc.numeros"
def utils = importar "utilitarios_contabil_cloud"
def mValidacaoMicro = [:]
def params = script.resolver(parametros)
params.put('dataInicial',Datas.data(params.exercicio,1,1).format('yyyy-MM-dd'))

def ultimoDiaMes = { mes, ano ->
  return "${mes}".toInteger() == 12 ? Datas.data("${ano}".toInteger(), "${mes}".toInteger(), 31) : (Datas.data("${ano}".toInteger(), ("${mes}".toInteger() + 1), 1) - 1.dia)
}

def regraPercentual = 20 ; //* variavel que define uma regra por percentual
def valorAjusteArredondamento = Variavel?.BTH_ARREDONDAMENTO_FUNDEB?:100
tentar{
  valorAjusteArredondamento = BigDecimal.valueOf(valorAjusteArredondamento.toDouble())
}tratar{
  valorAjusteArredondamento = valorAjusteArredondamento
  .toString()
  .replace('.', '')
  .replace(',', '.')
  .replaceAll("\\s", "")
  if (valorAjusteArredondamento ==~ /^-?\d+(\.\d+)?$/) {
    valorAjusteArredondamento = BigDecimal.valueOf(valorAjusteArredondamento.toDouble())
  } else {
    valorAjusteArredondamento = 100 //! erro não tratado, vamos sempre jogar o 100 reias fixo.
    println "[ERRO] - O valor da váriavel de ambiente não foi convertido corretamente!"
  }
}


def setEstrutura = {
  return [
    "valorReceitaBruta": 0.00,
    "valorReceitaDeducaoFundeb": 0.00,
    "percentual": 0.00,
    "valorEsperado": 0.00,
    "diferenca": 0.00,
    "estouro" : false
  ]
}

//? 2027 (Regras de Consistência 7.0): entram a Cota-Parte do IBS (CON299) e a do Imposto Seletivo (CON311).
//? Essas naturezas não existem em 2026, então nada muda nas validações de 2026.
def mValidacaoMacro = [
  '1711511  Cota-Parte FPM - Cota mensal' : setEstrutura(),
  '171152   Cota-Parte ITR'               : setEstrutura(),
  '172150   Cota-Parte ICMS'               : setEstrutura(),
  '172151   Cota-Parte IPVA'               : setEstrutura(),
  '172152   Cota-Parte IPI'                : setEstrutura(),
  '172154   Cota-Parte IBS'                : setEstrutura(),
  '172159   Cota-Parte Imposto Seletivo'   : setEstrutura(),
  '171961   Auxílio financeiro ICMS (EC 123/2022)' : setEstrutura(),
  '172953   Compensação perdas ICMS (LC 194/2022)' : setEstrutura(),
  'Não classificado' : setEstrutura()
]

// println mValidacaoMacro

def fatorPositivo = ['ARRECADACAO_RECEITA','LIQUIDACAO_RETENCAO','PAGAMENTO_RETENCAO','DESPESA_EXTRA_RETENCAO']
def fatorNegativo = ['ANULACAO_ARRECADACAO_RECEITA','ANULACAO_LIQUIDACAO_RETENCAO','ANULACAO_PAGAMENTO_RETENCAO','ANULACAO_DESPESA_EXTRA_RETENCAO']
def fatorPositivoDed = ['ARRECADACAO_DEDUCAO','DEVOLUCAO_RECEITA']
def fatorNegativoDed = ['ANULACAO_ARRECADACAO_DEDUCAO']

def classificacaoNaturezaReceita = { numero ->
  if(numero =~ /^1711511.*/) return  '1711511  Cota-Parte FPM - Cota mensal'
  if(numero =~ /^171152.*/)  return  '171152   Cota-Parte ITR'
  if(numero =~ /^172150.*/)  return  '172150   Cota-Parte ICMS'
  if(numero =~ /^172151.*/)  return  '172151   Cota-Parte IPVA'
  if(numero =~ /^172152.*/)  return  '172152   Cota-Parte IPI'
  if(numero =~ /^172154.*/)  return  '172154   Cota-Parte IBS'
  if(numero =~ /^172159.*/)  return  '172159   Cota-Parte Imposto Seletivo'
  if(numero =~ /^171961.*/)  return  '171961   Auxílio financeiro ICMS (EC 123/2022)'
  if(numero =~ /^172953.*/)  return  '172953   Compensação perdas ICMS (LC 194/2022)'
  return "Não classificado"
}

def getTipoDocumento = { type ->
  if(type == 'ARRECADACAO_RECEITA') return 'Arrecadação orçamentária'
  if(type == 'ARRECADACAO_DEDUCAO') return 'Arrecadação orçamentária'
  if(type == 'ANULACAO_ARRECADACAO_RECEITA') return 'Anulação de arrecadação orçamentária'
  if(type == 'ANULACAO_ARRECADACAO_DEDUCAO') return 'Anulação de arrecadação orçamentária'
  if(type == 'DEVOLUCAO_RECEITA') return 'Devolução de receita'
  if(type == 'LIQUIDACAO_RETENCAO') return 'Liquidação (retenção orçamentária)'
  if(type == 'PAGAMENTO_RETENCAO') return 'Pagamento (retenção orçamentária)'
  if(type == 'DESPESA_EXTRA_RETENCAO') return 'Despesa extra (retenção orçamentária)'
  if(type == 'ANULACAO_LIQUIDACAO_RETENCAO') return 'Anulação de liquidação (retenção orçamentária)'
  if(type == 'ANULACAO_PAGAMENTO_RETENCAO') return 'Anulação de pagamento (retenção orçamentária)'
  if(type == 'ANULACAO_DESPESA_EXTRA_RETENCAO') return 'Anulação de despesa extra (retenção orçamentária)'
}

def config = [
  "exercicio": params.exercicio,
  "entidadeId": params.entidadeId,
  "configuracaoPlanoContasId": params.planoContasId,
  "dataInicial": params.dataInicial,
  "dataFinal": params.dataFinal
]

def TipoRegistroExtratoMacro = ['ARRECADACAO_RECEITA','ARRECADACAO_DEDUCAO','ANULACAO_ARRECADACAO_RECEITA','ANULACAO_ARRECADACAO_DEDUCAO','DEVOLUCAO_RECEITA','LIQUIDACAO_RETENCAO','PAGAMENTO_RETENCAO','DESPESA_EXTRA_RETENCAO','ANULACAO_LIQUIDACAO_RETENCAO','ANULACAO_PAGAMENTO_RETENCAO','ANULACAO_DESPESA_EXTRA_RETENCAO']
def naturezaReceitaFiltro = ['1711511','171152','171961','172150','172151','172152','172154','172159','172953']
def whereNaturezas = "(" + naturezaReceitaFiltro.collect { "numero like '${it}%'" }.join(" or ") + ")"
def whereTipoRegistroDetalhado = "(" + TipoRegistroExtratoMacro.collect { "'${it}'" }.join(",") + ")"
def cfg = utils.configuracoesCloudV2(params.exercicio) // {naturezaDespesa=11301, naturezaReceita=9577, recurso=6363, organograma=4933, funcional=441}
def NaturezasReceitasDados = Dados.contabilidade.v1.naturezasReceitas.busca(campos: "numero, id, descricao, tipo, nivel" , criterio: "configuracao.id = ${cfg.naturezaReceita?:0} and ${whereNaturezas}").collect{it}
def naturezasReceitasIds = NaturezasReceitasDados.collect { it.id }
def DeducoesReceitaDados = Dados.contabilidade.v1.deducoesReceitas.busca(campos: "id, descricao, tipo" , criterio: "tipo = 'FUNDEB'").collect{it}
def deducoesReceitaIds = DeducoesReceitaDados.collect { it.id }
def deducoesReceitasExercicioIds = []
if(!deducoesReceitaIds.isEmpty()){
  def DeducoesReceitaExercicioDados = Dados.contabilidade.v1.deducoesReceitasExercicio.busca(criterio: "exercicio.ano = ${params.exercicio} and deducaoReceita.id in (${deducoesReceitaIds.join(',')})",campos: "deducaoReceita(id, descricao, tipo), exercicio(ano), id").collect{it}
  deducoesReceitasExercicioIds = DeducoesReceitaExercicioDados.collect{it.id}.toSet()
}


def inconsistencias = []

def ExtratoReceitaDados = []

def getDadosExtratoReceita = {
  def meses = config.dataInicial.take(7).drop(5).toInteger()..config.dataFinal.take(7).drop(5).toInteger()
  for(mes in meses){
    def dti = Datas.data(config.exercicio,mes,1).formatar('yyyy-MM-dd')
    def dtf = ultimoDiaMes(mes,config.exercicio).formatar('yyyy-MM-dd')
    for(page in naturezasReceitasIds.collate(30)){
      // println "data >= ${dti} and data <= ${dtf} and exercicio.ano = ${config.exercicio} and entidade.id = ${config.entidadeId} and naturezaReceita.id in (${page.join(',')}) and tipoRegistroDetalhamento in ${whereTipoRegistroDetalhado}"
      ExtratoReceitaDados += Dados.contabilidade.v1.registrosExtratoReceitas.busca(
        campos : "idRegistro, tipoRegistro, tipoRegistroDetalhamento, data, valor, deducaoReceitaExercicio(id,deducaoReceita(id)), naturezaReceita(numero,descricao)",
        criterio: "dataMovimentacao >= ${dti} and dataMovimentacao <= ${dtf} and exercicio.ano = ${config.exercicio} and entidade.id = ${config.entidadeId} and naturezaReceita.id in (${page.join(',')}) and tipoRegistroDetalhamento in ${whereTipoRegistroDetalhado}")
      .collect{
        // println it
        return it
      }
    }
  }
}

getDadosExtratoReceita()
// def lDebug = []

for(it in ExtratoReceitaDados){
  def keyConsolidado = classificacaoNaturezaReceita(it.naturezaReceita.numero)
  def deducaoId = it?.deducaoReceitaExercicio?.id?:null
  if(deducaoId){
    
    //? @CON-141989: Alterada regra para considerar deduções que não são FUNDEB, para computo da receita parcialmente liquida
    //? if(!deducoesReceitasExercicioIds.contains(deducaoId)) continue;
    ln = [
      "chave" : keyConsolidado,
      "valorReceitaBruta" : 0.00,
      "valorReceitaDeducaoFundeb": fatorPositivoDed.contains(it.tipoRegistroDetalhamento.key) ? it.valor : it.valor*-1
    ]
    // lDebug.add(JSON.escrever(ln))
    
    if(deducoesReceitasExercicioIds.contains(deducaoId)){ //? Se está na lista, é pq é FUNDEB
      if(fatorPositivoDed.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMacro[keyConsolidado].valorReceitaDeducaoFundeb += it.valor ;
      if(fatorNegativoDed.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMacro[keyConsolidado].valorReceitaDeducaoFundeb -= it.valor ;
    }else{ //? Quando não está na lista, é pq não é FUNDEB e deduz do bruto
      if(it.naturezaReceita.numero.take(6) == "171151") { //? @CON-142108: Adicionado complemento da regra, verificando natureza específica
        if(fatorPositivoDed.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMacro[keyConsolidado].valorReceitaBruta -= it.valor ;
        if(fatorNegativoDed.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMacro[keyConsolidado].valorReceitaBruta += it.valor ;
      }
    }
    
  }else{
    ln = [
      "chave" : keyConsolidado,
      "valorReceitaBruta" : fatorPositivo.contains(it.tipoRegistroDetalhamento.key) ? it.valor : it.valor * -1 ,
      "valorReceitaDeducaoFundeb": 0.00
    ]
    // lDebug.add(JSON.escrever(ln))
    if(fatorPositivo.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMacro[keyConsolidado].valorReceitaBruta += it.valor ;
    if(fatorNegativo.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMacro[keyConsolidado].valorReceitaBruta -= it.valor ;
  }
}

mValidacaoMacro = mValidacaoMacro.findAll{it.key != "Não classificado"}
for(it in mValidacaoMacro){
  if (it.value.valorReceitaBruta != 0) {
    mValidacaoMacro[it.key].percentual = Numeros.arredonda((it.value.valorReceitaDeducaoFundeb / it.value.valorReceitaBruta) * 100 , 2)
    def valorEsperado = it.value.valorReceitaBruta * (regraPercentual/100)
    def diferenca = (valorEsperado - it.value.valorReceitaDeducaoFundeb).abs()
    mValidacaoMacro[it.key].valorEsperado = valorEsperado
    mValidacaoMacro[it.key].diferenca = diferenca
    if(diferenca > valorAjusteArredondamento){
      mValidacaoMacro[it.key].estouro = true
      println "${it.key} -- ${String.format("%.2f", it.value.percentual).replace('.', ',')}% --- ${mValidacaoMacro[it.key].valorEsperado} --- ${mValidacaoMacro[it.key].diferenca}"
    }
  }
}

def listaValidacaoMacro =  mValidacaoMacro.findAll{it.value.estouro}

if(!listaValidacaoMacro.isEmpty()){
  for(it in ExtratoReceitaDados){
    def keyConsolidado = [
      "data" : it.data,
      "documentoId": it.idRegistro,
      "chave": classificacaoNaturezaReceita(it.naturezaReceita.numero),
      "documento": getTipoDocumento(it.tipoRegistroDetalhamento.key),
      "natureza" : "${it.naturezaReceita.numero} ${it.naturezaReceita.descricao}"
    ]
    mValidacaoMicro.get(keyConsolidado,setEstrutura()) //* criando a estrutura do map
    def deducaoId = it?.deducaoReceitaExercicio?.id?:null
    if(deducaoId){
      
      //? @CON-141989: Alterada regra para considerar deduções que não são FUNDEB, para computo da receita parcialmente liquida
      //? if(!deducoesReceitasExercicioIds.contains(deducaoId)) continue;
      if(deducoesReceitasExercicioIds.contains(deducaoId)){ //? Se está na lista, é pq é FUNDEB
        if(fatorPositivoDed.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMicro[keyConsolidado].valorReceitaDeducaoFundeb += it.valor ;
        if(fatorNegativoDed.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMicro[keyConsolidado].valorReceitaDeducaoFundeb -= it.valor ;
      }else{ //? Quando não está na lista, é pq não é FUNDEB e deduz do bruto
        if(it.naturezaReceita.numero.take(6) == "171151") { //? @CON-142108: Adicionado complemento da regra, verificando natureza específica
          if(fatorPositivoDed.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMicro[keyConsolidado].valorReceitaBruta -= it.valor ;
          if(fatorNegativoDed.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMicro[keyConsolidado].valorReceitaBruta += it.valor ;
        }
      }
      
    }else{
      if(fatorPositivo.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMicro[keyConsolidado].valorReceitaBruta += it.valor ;
      if(fatorNegativo.contains(it.tipoRegistroDetalhamento.key)) mValidacaoMicro[keyConsolidado].valorReceitaBruta -= it.valor ;
    }
  }
  
  for(it in mValidacaoMicro){
    if (it.value.valorReceitaBruta != 0) {
      mValidacaoMicro[it.key].percentual = Numeros.arredonda((it.value.valorReceitaDeducaoFundeb / it.value.valorReceitaBruta) * 100 , 2)
      def valorEsperado = it.value.valorReceitaBruta * (regraPercentual/100)
      def diferenca = (valorEsperado - it.value.valorReceitaDeducaoFundeb).abs()
      mValidacaoMicro[it.key].valorEsperado = valorEsperado
      mValidacaoMicro[it.key].diferenca = diferenca
      if(diferenca > valorAjusteArredondamento){
        mValidacaoMicro[it.key].estouro = true
        println "${it.key} -- ${String.format("%.2f", it.value.percentual).replace('.', ',')}% --- ${mValidacaoMicro[it.key].valorEsperado} --- ${mValidacaoMicro[it.key].diferenca}"
      }
    }
  }
  
  def lInconsistencias = mValidacaoMicro.findAll{it.value.estouro}
  if(!lInconsistencias.isEmpty()){
    for(it in lInconsistencias.sort{el -> el.key.data}){
      def line = [
        descricao: it.key.data.format('dd/MM/yyyy'),
        valor: it.key.documento,
        detalhes: [
          "Id Doc": it.key.documentoId,
          "Natureza da receita": it.key.natureza,
          "Arrecadação bruta": numeros.formata(it.value.valorReceitaBruta),
          "Dedução FUNDEB": numeros.formata(it.value.valorReceitaDeducaoFundeb),
          "Percentual": String.format("%.2f", Numeros.arredonda((it.value.valorReceitaDeducaoFundeb / it.value.valorReceitaBruta) * 100 , 2)).replace('.', ',') + "%"
        ]
      ]
      // println JSON.escrever(line)
      inconsistencias << line
    }
  }
}
def listaValidacao = []
def validacao = "Encontrada(s) receita(s) passíveis de dedução para a formação do FUNDEB cujo dedução (Administrando > Cadastros auxiliares > Deduções da receita c/ 'Tipo' = \"FUNDEB\") não equivale a 20% de sua arrecadação bruta:[G23]"
if(!listaValidacaoMacro.isEmpty()){
  listaValidacaoMacro.each{map ->
    def linha = "$map.key|"
    linha += "|"
    linha += "${numeros.formata(BigDecimal.valueOf(map.value.valorReceitaBruta))}|"
    linha += "${numeros.formata(BigDecimal.valueOf(map.value.valorReceitaDeducaoFundeb))}|"
    linha += String.format("%.2f", Numeros.arredonda((map.value.valorReceitaDeducaoFundeb / map.value.valorReceitaBruta) * 100 , 2)).replace('.', ',') + "%"
    listaValidacao.add(linha)
  }
  validacao += listaValidacao.join('[G23]');
}

script.anexar([titulo: "Verifica dedução de 20% da receita para formação do FUNDEB",
               validacao: validacao,
               correcao: "Revise os movimentos abaixo e realize as regularizações necessárias.",
               nomeCampoDescricao: "Data",
               nomeCampoValor: "Documento",
               inconsistencias: inconsistencias])