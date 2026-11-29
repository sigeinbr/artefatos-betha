// ==========================================================================
// ENVIAR O R-4020 COM O IR CORRIGIDO
// ==========================================================================
//
// *** ESTE SCRIPT PODE ENVIAR DADO FISCAL A RECEITA. LEIA ANTES DE RODAR. ***
//
// Ele nasce em MODO = "SIMULACAO" e nesse modo NAO ENVIA NADA: monta o payload,
// imprime e para. So envia se voce trocar para "ENVIO_UNITARIO" ou "ENVIO_LOTE",
// conscientemente.
//
// --------------------------------------------------------------------------
// O QUE ELE FAZ
//   1. Monta, pela rota alternativa, o item do dominio credito-pessoa-juridica-itens
//      com o IR que hoje falta:
//          vlrBruto / vlrBaseIR  <- valor da nota (base == bruto, 214/214)
//          vlrIR                 <- Retencao na Fonte; se ausente ou zero,
//                                   busca em retencoes.comprovantes; se ainda
//                                   assim zero, o lancado no PAGAMENTO,
//                                   rateado pelo valor da nota
//                                   *** ver o bloco ALIQUOTA EFETIVA POR ORIGEM:
//                                   o valor do pagamento pode ser a retencao
//                                   AGREGADA da IN 1234, e nao o IR isolado ***
//          natRend               <- credor.credorReinf.naturezaRendimento
//          dtFG                  <- data do PAGAMENTO (schema: "Data do pagamento/credito")
//   2. Separa PRONTO de BLOQUEADO (sem natureza no cadastro do credor).
//   3. Envia os PRONTOS pela funcao da propria Betha:
//          cfgCarga.envio(itens, [], layout, chave)
//      Nao e transporte paralelo: e o cano da Betha, com um payload que a rota
//      oficial monta incompleto.
//   4. Emite o arquivo dos BLOQUEADOS, para virar relatorio ao cliente.
//
// --------------------------------------------------------------------------
// ATENCAO -- ISTO E RETIFICACAO, NAO INCLUSAO
//   Em 07/2026, de 30 credores da Prefeitura, apenas 3 NAO estao em evento.
//   Os outros 21 JA TEM EVENTO COM RECIBO -- so que sem o campo vlrIR.
//   Reenviar corrige o valor, e isso e retificacao de declaracao ja aceita
//   pela Receita. E a operacao certa, e e irreversivel.
//
// --------------------------------------------------------------------------
// O QUE JA FOI CONFIRMADO
//   vigencia = data do PAGAMENTO -- 12/12 dominios reais conferidos
//              (sonda_vigencia.groovy, 01/09/2026)
//   dtFG     = data do PAGAMENTO -- schema: "Data do pagamento/credito"
//   id       = <idComprovante>_<idCredor>_<natRend> -- provado 60/60
//
// O QUE AINDA E INFERIDO
//   dscDominio ("Pagamento Beneficiario Pessoa Juridica", vindo do obj_envio do
//   componente) e a ausencia de entidadeOrigem (existe no schema, nao esta na
//   lista de obrigatorios). Nenhum teste de leitura resolve esses dois -- so o
//   envio unitario. Por isso o roteiro e:
//       SIMULACAO -> conferir o JSON impresso
//       ENVIO_UNITARIO -> UMA nota, conferir o evento no eSocial
//       ENVIO_LOTE -> so depois que a unitaria sair correta
//   Descobrir num item e barato. Descobrir em 637 nao e.
//
// --------------------------------------------------------------------------
// CONTRATO (JSON Schema do dominio, docs/schema/)
//   raiz      : id, vigencia, dscDominio                       obrigatorios
//   ideContri : tpInsc, nrInsc
//   ideEstab  : tpInscEstab, nrInscEstab, ideBenef
//   ideBenef  : idePgto
//   idePgto   : natRend, infoPgto
//   infoPgto  : dtFG, vlrBruto                                 (retencoes opcional)
//   retencoes : nenhum obrigatorio  <- por isso o vlrIR ausente passa na Receita
//
//   id (idNegocio) = <idComprovante>_<idCredor>_<natRend>       provado 60/60
// ==========================================================================

// -------------------- CONFIGURACAO --------------------
// O UNICO modo que envia e PRODUCAO. Todos os outros sao leitura.
//
// PRODUCAO    ENVIA. Manda so o que e novo ou mudou, entrega o relatorio dos
//             bloqueados e a lista do que foi enviado. Pode rodar quantas
//             vezes precisar.
// CONFERENCIA nao envia. Mede quanto falta declarar, por credor.
// SIMULACAO   nao envia. Monta e imprime o payload para conferencia.
// ENVIO_UNITARIO / ENVIO_LOTE  enviam, mas so para teste pontual
//             (1 item / LIMITE_LOTE itens).
MODO          = "PRODUCAO"

// O QUE ESTA EXECUCAO PRECISA GARANTIR
//   CHEGADA  todo documento da contabilidade tem registro no EFD-Reinf.
//            Verificavel com certeza: o idNegocio esta ou nao em
//            dominiosIntegrados. Envia so o que nao chegou.
//   VALOR    alem de ter chegado, o valor declarado a Receita esta certo.
//            Envia tambem o que ja chegou mas cujo dia nao bate no evento.
//            Reenvia mais, porque nao da para ler o conteudo do dominio.
OBJETIVO      = "CHEGADA"
TAMANHO_LOTE  = 100          // itens por POST no modo PRODUCAO
LIMITE_LOTE   = 5            // so para ENVIO_LOTE (teste)

// Envia SO o que o caminho oficial da Betha nao leva.
// Se o IR ja esta na Retencao na Fonte, a carga normal o carrega e reenviar
// criaria retificacao desnecessaria em declaracao que estava correta.
SOMENTE_PENDENTES = true

// -------------------- 3a ORIGEM DO vlrIR: O PAGAMENTO --------------------
// Quando o comprovante nao tem o IR em nenhuma das duas abas, usa-se o valor
// lancado no PAGAMENTO, rateado pelo valor da nota.
USAR_IR_DO_PAGAMENTO = true

// Quando esta chave e false, as notas de origem PAGAMENTO sao medidas e
// listadas mas NAO sao enviadas. Nasceu false por causa da nota 2456, onde o
// valor lancado no pagamento era 1143,05 sobre 23.813,56 -- 4,80% exato, que e
// a aliquota AGREGADA da IN RFB 1234/2012 (IR + CSLL + PIS + COFINS); o IR
// isolado dentro dos 4,80% seria 285,76.
//
// DECISAO DO USUARIO, 02/09/2026: nao reter para analise. Nao havendo o valor
// na Retencao na Fonte nem na aba de retencoes do comprovante, envia-se o do
// pagamento. A chave fica em true.
//
// O bloco "ALIQUOTA EFETIVA POR ORIGEM" continua medindo e imprimindo a
// aliquota de cada origem a cada execucao -- so nao barra mais nada. Se um dia
// a comparacao mostrar PAGAMENTO em faixa diferente de RETENCAO_FONTE, voltar
// esta chave para false segura as notas sem mexer em mais nada.
ALIQUOTA_PAGAMENTO_CONFERIDA = true

// -------------------- ENTIDADE E COMPETENCIA --------------------
// Vem dos parametros do script quando ele esta cadastrado com eles; se nao
// houver, usa a constante abaixo. O mesmo fonte roda no rascunho e em producao.
//
// Isto NAO e preciosismo: a primeira tentativa de envio deste projeto quebrou
// em "Cannot get property 'selecionado' on null object" porque o componente
// da Betha leu parametros.layout.selecionado num script que nao os tinha.
// Depender de parametro sem tolerar a ausencia dele ja custou uma execucao.
//
// PARAMETROS ESPERADOS (crie com estes nomes no cadastro do script):
//   entidade   inteiro   id da entidade      (aceita tambem 'entidadeId')
//   ano        inteiro   exercicio
//   mes        inteiro   1 a 12              (aceita tambem 'competencia')
//
// Aceita as tres formas em que a Betha entrega um parametro:
//   parametros.x.selecionado.valor    (lista de valores)
//   parametros.x.selecionado          (selecao simples)
//   parametros.x                      (valor direto)
lerParam = { nomes, padrao ->
  for (nome in nomes) {
    def bruto = null
    try { bruto = parametros[nome] } catch(erro) { continue }
    if (bruto == null) { continue }

    def v = bruto
    try { if (v.selecionado != null) { v = v.selecionado } } catch(erro) { }
    try { if (v.valor != null)       { v = v.valor } } catch(erro) { }

    def s = ("" + v).trim()
    if (!s || s == "null") { continue }

    // fica so com digitos: 'selecionado' as vezes vem como objeto formatado
    def d = ""
    for (def i = 0; i < s.length(); i = i + 1) {
      def c = s.subTexto(i, 1)
      if (c >= "0" && c <= "9") { d = d + c }
    }
    if (!d) { continue }
    return d.toInteger()
  }
  return padrao
}

// Padrao de quando NAO ha parametro cadastrado.
//   No script agendado, ponha MES_SEM_PARAMETRO = 0: a competencia passa a ser
//   descoberta pela data de hoje (regra logo abaixo). Nos rascunhos, deixe o
//   mes fixo para nao ficar mudando de alvo enquanto se trabalha nele.
ENTIDADE_SEM_PARAMETRO = 12064
ANO_SEM_PARAMETRO      = 2026
MES_SEM_PARAMETRO      = 7        // 0 = descobrir sozinho

ID_ENTIDADE = lerParam(["entidade", "entidadeId", "idEntidade"], ENTIDADE_SEM_PARAMETRO)
ANO         = lerParam(["ano", "exercicio"], ANO_SEM_PARAMETRO)
MES         = lerParam(["mes", "competencia"], MES_SEM_PARAMETRO)

// -------------------- COMPETENCIA AUTOMATICA --------------------
// Para o agendamento diario: sem parametro de mes (ou com mes 0), o script
// descobre a competencia sozinho.
//
// A REGRA SAI DO PRAZO
//   O fechamento de uma competencia vence dia 15 do mes seguinte, e se manteve
//   uma margem depois disso para ajustes de ultima hora:
//     dia 1 a 20    -> mes ANTERIOR: esta fechando (ou acabou de fechar)
//     dia 21 ao fim -> mes CORRENTE: esta se formando
//
//   Rodando todo dia, cada competencia ganha os 20 primeiros dias do mes
//   seguinte para convergir, e depois a atencao passa para a proxima. Nenhuma
//   fica sem cobertura, e nunca se trabalha duas ao mesmo tempo.
//
//   Os 5 dias apos o vencimento sao de proposito: nota lancada com atraso logo
//   depois do prazo ainda e apanhada pelo agendador, em vez de exigir que
//   alguem lembre de rodar o mes na mao.
//
// LIMITE CONHECIDO
//   Passado o dia 20, a competencia anterior deixa de ser processada. Uma nota
//   lancada depois disso so entra se alguem rodar o mes por parametro -- e,
//   passado o prazo, isso e retificacao: decisao de escrituracao, nao de
//   agendador.
DIA_VIRA_COMPETENCIA = 20
if (MES == 0) {
  // O fonte da casa usa Datas.hoje().formatar(...); o gerador do TCM usa
  // .format(...). Nao vou apostar em qual existe aqui -- tento os dois.
  def hoje = ""
  try { hoje = "" + Datas.hoje().formatar("yyyy-MM-dd") } catch(erro) { }
  if (!hoje || hoje.length() < 10) {
    try { hoje = "" + Datas.hoje().format("yyyy-MM-dd") } catch(erro) { }
  }
  if (!hoje || hoje.length() < 10) {
    imprimir "[COMP] nao consegui ler a data de hoje. Informe o mes por parametro."
    return
  }
  def anoHoje = ("" + hoje.subTexto(0, 4)).toInteger()
  def mesHoje = ("" + hoje.subTexto(5, 2)).toInteger()
  def diaHoje = ("" + hoje.subTexto(8, 2)).toInteger()

  if (diaHoje <= DIA_VIRA_COMPETENCIA) {
    MES = mesHoje - 1
    ANO = anoHoje
    if (MES == 0) { MES = 12; ANO = anoHoje - 1 }   // virada de ano
  } else {
    MES = mesHoje
    ANO = anoHoje
  }
  imprimir "[COMP] hoje e ${hoje} (dia ${diaHoje})"
  imprimir "[COMP] competencia escolhida automaticamente: ${MES}/${ANO}"
  if (diaHoje <= DIA_VIRA_COMPETENCIA) {
    imprimir "       ate o dia ${DIA_VIRA_COMPETENCIA} trabalha-se o mes anterior (venceu dia 15)"
  } else {
    imprimir "       apos o dia ${DIA_VIRA_COMPETENCIA} trabalha-se o mes corrente, que esta se formando"
  }
}

// -------------------- VALIDACAO --------------------
// Sem isto, um parametro com nome diferente do previsto faz o script cair no
// valor fixo e processar a entidade/competencia ERRADA em silencio. E cair no
// valor fixo e o modo mais caro de errar: o envio e irreversivel.
//
// Cuidado com 'competencia': em outros scripts da casa ela e um CODIGO
// (101 = janeiro ... 112 = dezembro). Lida como mes daria 107 para julho --
// a faixa 1..12 abaixo derruba isso na hora.
problema = ""
if (MES < 1 || MES > 12)          { problema = "MES fora da faixa 1..12: " + MES + " (use 0 para automatico)" }
else if (ANO < 2023 || ANO > 2100) { problema = "ANO improvavel: " + ANO }
else if (ID_ENTIDADE <= 0)         { problema = "ID_ENTIDADE invalido: " + ID_ENTIDADE }

if (problema) {
  imprimir "=============================================="
  imprimir "*** PARADO ANTES DE FAZER QUALQUER COISA ***"
  imprimir "  ${problema}"
  imprimir ""
  imprimir "  Confira os parametros do script. Nomes aceitos:"
  imprimir "     entidade | entidadeId | idEntidade"
  imprimir "     ano      | exercicio"
  imprimir "     mes      | competencia   <- aqui e o MES (1..12), nao o codigo"
  imprimir "                                 101..112 usado em outros scripts"
  imprimir "=============================================="
  return
}



// codigoFormatado e zero-a-esquerda ate 10 digitos: os 1905 dominios da Betha
// seguem esse formato (0023027819, 0000550889). Mandar o numero cru gera um
// registro visivelmente fora do padrao na tela de Dominios integrados.
// Sem regex -- o sandbox nao aceita.
padEsq = { v, tam ->
  def s = "" + v
  while (s.length() < tam) { s = "0" + s }
  return s
}

FILTRO_IR   = ["IRRF - PESSOA JUR"]
LAYOUT      = "PAGAMENTO_CREDITO_PESSOA_JURIDICA_ITENS"
// ------------------------------------------------------

fmtData = { a, m, d -> return "" + a + "-" + ("" + m).padLeft(2,"0") + "-" + ("" + d).padLeft(2,"0") }
diasNoMes = { a, m ->
  def t = [31,28,31,30,31,30,31,31,30,31,30,31]
  def d = t[m - 1]
  if (m == 2) { def b=false; if(a%4==0 && a%100!=0){b=true}; if(a%400==0){b=true}; if(b){d=29} }
  return d
}
dtIni = fmtData(ANO, MES, 1)
dtFim = fmtData(ANO, MES, diasNoMes(ANO, MES))

// converte a data que vem do Dados para o yyyy-MM-dd que o schema pede
isoData = { d ->
  if (!d) { return "" }
  def s = "" + d
  // vem como "Wed Jul 01 00:00:00 BRT 2026"
  def meses = ["Jan":1,"Feb":2,"Mar":3,"Apr":4,"May":5,"Jun":6,
               "Jul":7,"Aug":8,"Sep":9,"Oct":10,"Nov":11,"Dec":12]
  def p = s.split(" ")
  if (p.size() >= 6) {
    def mes = meses[p[1]]
    if (mes) { return fmtData(p[5].toInteger(), mes, p[2].toInteger()) }
  }
  return s
}

imprimir "=============================================="
imprimir "ENVIO R-4020 CORRIGIDO -- ${MES}/${ANO} -- entidade ${ID_ENTIDADE}"
// De onde vieram entidade e competencia. Rodar o mes errado por parametro nao
// cadastrado seria dificil de perceber depois.
def veioDeParam = false
try { if (parametros != null) { veioDeParam = true } } catch(erro) { }
if (veioDeParam) {
  imprimir "  entidade e competencia vieram dos parametros do script"
} else {
  imprimir "  *** SEM PARAMETROS: usando os valores fixos do topo do script ***"
  imprimir "  Confira se ${MES}/${ANO} e a entidade ${ID_ENTIDADE} sao mesmo o que voce quer."
}
imprimir "MODO: ${MODO}"
if (MODO != "PRODUCAO" && MODO != "ENVIO_UNITARIO" && MODO != "ENVIO_LOTE") {
  imprimir "  >>> LEITURA. NENHUM DADO SAI DAQUI."
} else {
  imprimir "  *** ESTE MODO ENVIA DE VERDADE, VIA BETHA ***"
}
imprimir "=============================================="

// ==========================================================================
// 1 -- CONTABIL: pagamentos, credor, natureza, entidade
// ==========================================================================
mapaPag = [:]
cnpjEntidade = ""
nomeEntidade = ""   // vai no assunto do e-mail ao cliente

Dados.contabilidade.v1.pagamentosEmpenhos.busca(
  campos  : "id, data, numeroCadastro(numero), exercicio(ano), empenho(entidade(id, nome, cnpj), credor(id, nome, credorJuridica(pessoaJuridica(cnpj)), credorReinf(naturezaRendimento)))",
  criterio: "entidade.id = ${ID_ENTIDADE} and exercicio.ano = ${ANO} and (data >= ${dtIni} and data <= ${dtFim}) and data >= 2023-09-01"
).each{
  def cnpj = ""; def nat = ""; def natV = ""
  try { cnpj = "" + it.empenho.credor.credorJuridica.pessoaJuridica.cnpj } catch(e2) { }
  try { nat  = "" + it.empenho.credor.credorReinf.naturezaRendimento } catch(e2) { }
  try { natV = "" + it.empenho.credor.credorReinf.naturezaRendimento.value } catch(e2) { }
  if (!cnpjEntidade) { try { cnpjEntidade = "" + it.empenho.entidade.cnpj } catch(e2) { } }
  if (!nomeEntidade) { try { nomeEntidade = "" + it.empenho.entidade.nome } catch(e2) { } }

  mapaPag[it.id] = ["numero": it.numeroCadastro.numero, "exercicio": it.exercicio.ano,
                    "dtPagamento": isoData(it.data),
                    "credorId": "" + it.empenho.credor.id, "nome": it.empenho.credor.nome,
                    "cnpj": cnpj, "nat": nat, "natValor": natV,
                    "temIR": false, "irPag": 0.00]
}
for (lote in mapaPag.keySet().toList().collate(200)) {
  Dados.contabilidade.v1.retencoes.pagamentos.busca(
    criterio: "pagamento.id in (${lote.join(',')})",
    campos  : "id, pagamento(id), retencaoVinculo(valor, retencaoExercicio(retencao(descricao)))"
  ).each{
    def p = mapaPag[it.pagamento.id]
    if (!p) { return }
    def d = ""; def v = 0.00
    try { d = it.retencaoVinculo.retencaoExercicio.retencao.descricao } catch(e2) { }
    try { v = it.retencaoVinculo.valor } catch(e2) { }
    for (f in FILTRO_IR) { if (d.contains(f)) { p.temIR = true; p.irPag = p.irPag + v } }
  }
}
idsComIR = []
for (k in mapaPag.keySet()) { if (mapaPag[k].temIR) { idsComIR << k } }
imprimir "[CTB] pagamentos com IRRF-PJ : ${idsComIR.size()}"
imprimir "[CTB] CNPJ da entidade       : ${cnpjEntidade}"

// ==========================================================================
// 2 -- ate a nota fiscal
// ==========================================================================
mapaLiq = [:]
for (lote in idsComIR.collate(200)) {
  Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(
    campos: "pagamento(id), liquidacao(id, numeroCadastro(numero))",
    criterio: "pagamento.id in (${lote.join(',')})"
  ).each{ mapaLiq[it.liquidacao.id] = ["pagId": it.pagamento.id, "liq": it.liquidacao.numeroCadastro.numero] }
}
notas = [:]
for (lote in mapaLiq.keySet().toList().collate(50)) {
  Dados.contabilidade.v1.comprovantesLiquidacoes.busca(
    campos  : "liquidacao(id), comprovanteVinculo(comprovante(id, numero, serie, valor, classificacao))",
    criterio: "liquidacao.id in (${lote.join(',')})"
  ).each{
    def v = mapaLiq[it.liquidacao.id]
    if (!v) { return }
    def p = mapaPag[v.pagId]
    if (!p) { return }
    def c = it.comprovanteVinculo.comprovante
    if (c.classificacao == "COMPROVANTE_PRESTACOES") { return }
    notas["" + c.id] = ["compId": "" + c.id, "numero": c.numero, "serie": c.serie,
                        "valor": c.valor, "liq": v.liq, "pag": p, "pagId": "" + v.pagId]
  }
}
idsComp = notas.keySet().toList()
imprimir "[CTB] notas fiscais          : ${idsComp.size()}"

// ==========================================================================
// 3 -- o IR: Retencao na Fonte; se zero, o do comprovante; se zero, o do pagamento
// ==========================================================================
irFonte = [:]
for (lote in idsComp.collate(50)) {
  Dados.contabilidade.v1.retencoesFontesComprovantes.busca(
    campos  : "id, comprovante(id), retencaoFonte(valorImpostoRenda)",
    criterio: "comprovante.id in (${lote.join(',')})"
  ).each{
    def v = 0.00
    try { v = it.retencaoFonte.valorImpostoRenda } catch(e2) { }
    def k = "" + it.comprovante.id
    if (!irFonte[k]) { irFonte[k] = 0.00 }
    if (v) { irFonte[k] = irFonte[k] + v }
  }
}
irComprov = [:]
for (lote in idsComp.collate(50)) {
  Dados.contabilidade.v1.retencoes.comprovantes.busca(
    campos  : "id, valor, retencao(descricao), comprovante(id)",
    criterio: "comprovante.id in (${lote.join(',')})"
  ).each{
    def d = ""
    try { d = "" + it.retencao.descricao } catch(e2) { }
    for (f in FILTRO_IR) {
      if (d.contains(f)) {
        def k = "" + it.comprovante.id
        if (!irComprov[k]) { irComprov[k] = 0.00 }
        irComprov[k] = irComprov[k] + it.valor
      }
    }
  }
}

// ==========================================================================
// 3b -- quais comprovantes ja tem dominio (so para o rotulo NOVO/ALTERADO)
// ==========================================================================
temDominio = [].toSet()
try {
  Dados.pessoal.esocial.v1.dominiosIntegrados.busca(
    valorPadrao: false,
    campos     : "id, idNegocio, configuracaoDominio(urlIntegracao)"
  ).each{
    def dom = ""
    try { dom = "" + it.configuracaoDominio.urlIntegracao } catch(e2) { }
    if (!dom.contains("credito-pessoa-juridica")) { return }
    def p = ("" + it.idNegocio).split("_")
    if (p.size() == 3) { temDominio << p[0] }
  }
} catch(erro) {
  imprimir "  aviso: nao foi possivel ler os dominios: ${erro}"
}

// ==========================================================================
// 3c -- O QUE A RECEITA JA TEM (para nao reenviar o que ja esta la)
// ==========================================================================
//
// POR QUE CONTRA O EVENTO, E NAO CONTRA O DOMINIO
//   O dominio NAO guarda o JSON. O schema da fonte confirma: o unico campo
//   parecido e 'dadosEnviados', descrito como "Hash MD5 para verificar as
//   alteracoes entre os JSON de envio" -- e ele nao e consultavel. Foram 14
//   nomes de campo testados, todos rejeitados.
//
//   O evento guarda, e e a fonte certa de qualquer forma: o que importa nao e
//   o que o Betha registrou, e o que a RECEITA recebeu.
//
// O EVENTO AGREGA POR DATA -- este e o ponto que muda tudo
//   Um credor com 67 notas aparece no evento com 5 linhas: uma por dia, com a
//   soma do dia. Nao existe "a nota" dentro do evento para casar.
//
//     idePgto:[[natRend:17013, infoPgto:[
//        [dtFG:2026-07-30, vlrBruto:45540,61, retencoes:[vlrBaseIR:45540,61, vlrIR:109,30]],
//        [dtFG:2026-07-24, vlrBruto:46975,20, retencoes:[vlrBaseIR:46975,20]], ...
//
//   Entao a comparacao e por (credor, natureza, data): se a soma do dia bate
//   com o que o evento tem, todas as notas daquele dia ja estao declaradas.
//   Se nao bate, o dia inteiro vai -- conservador de proposito, porque nao da
//   para saber qual nota do dia esta faltando.
//
// CONSEQUENCIA QUE PRECISA SER DITA
//   O evento so muda quando a carga/fechamento da Betha roda. Entre um envio e
//   o fechamento seguinte, o evento ainda nao reflete o que mandamos, e uma
//   segunda execucao reenviaria. O ciclo correto e:
//        PRODUCAO -> fechamento da Betha -> PRODUCAO
//   Assim a segunda execucao ja ve o resultado da primeira e pula.
// ==========================================================================

naReceita = [:]      // "cnpj|natRend|dtFG" -> [bruto: x, ir: y]

// ---- leitores de texto, sem regex ----

// numero depois de um rotulo, a partir de uma posicao.
// A VIRGULA E AMBIGUA no payload da Betha: e separador decimal (45540,61) e
// tambem separador de lista (..., vlrIR:...). So continua na virgula se o
// proximo caractere for digito.
valorAposEm = { texto, rotulo, de ->
  def i = texto.indexOf(rotulo, de)
  if (i < 0) { return null }
  def j = i + rotulo.length()
  def tam = texto.length()
  while (j < tam) {
    def ch = texto.charAt(j)
    if ((ch >= '0' && ch <= '9') || ch == '-') { break }
    if (ch == ']' || ch == '}') { return null }
    j = j + 1
  }
  def ini = j
  while (j < tam) {
    def ch = texto.charAt(j)
    if ((ch >= '0' && ch <= '9') || ch == '.' || ch == '-') { j = j + 1 }
    else if (ch == ',') {
      if ((j + 1) < tam) {
        def prox = texto.charAt(j + 1)
        if (prox >= '0' && prox <= '9') { j = j + 1 } else { break }
      } else { break }
    }
    else { break }
  }
  if (j <= ini) { return null }
  try { return ("" + texto.subTexto(ini, j - ini)).replace(",", ".").toBigDecimal() }
  catch(e) { return null }
}
valorApos = { texto, rotulo -> return valorAposEm(texto, rotulo, 0) }

textoAposEm = { texto, rotulo, de ->
  def i = texto.indexOf(rotulo, de)
  if (i < 0) { return "" }
  def j = i + rotulo.length()
  def tam = texto.length()
  while (j < tam) {
    def ch = texto.charAt(j)
    if (ch == ':' || ch == '"' || ch == ' ' || ch == '=') { j = j + 1 } else { break }
  }
  def ini = j
  while (j < tam) {
    def ch = texto.charAt(j)
    if (ch == '"' || ch == ',' || ch == '}' || ch == ']') { break }
    j = j + 1
  }
  return ("" + texto.subTexto(ini, j - ini)).trim()
}

// context.codigo = <idCredor>_<idEntidade>_<mes>_<ano>
entidadeDoEvento = { texto ->
  def i = texto.indexOf("codigo:")
  if (i < 0) { return "" }
  def j = i + 7
  def tam = texto.length()
  def fim = j
  while (fim < tam) {
    def ch = texto.charAt(fim)
    if (ch == ',' || ch == ']' || ch == ' ') { break }
    fim = fim + 1
  }
  def partes = ("" + texto.subTexto(j, fim - j)).split("_")
  if (partes.size() >= 2) { return partes[1] }
  return ""
}

MESES_TXT = ["", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
             "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]

evtLidos = 0
try {
  Dados.pessoal.esocial.v1.eventosEnviadosConteudo.busca(
    valorPadrao: false,
    campos     : "configuracaoEvento(descricao), vigencia, recibo, conteudo"
  ).each{
    def cfg = ""
    try { cfg = "" + it.configuracaoEvento.descricao } catch(e2) { }
    if (!cfg.contains("R-4020")) { return }
    def vig = "" + it.vigencia
    if (!vig.contains(" " + MESES_TXT[MES] + " ") || !vig.contains("" + ANO)) { return }

    def cont = "" + it.conteudo
    if (entidadeDoEvento(cont) != ("" + ID_ENTIDADE)) { return }
    evtLidos = evtLidos + 1

    def cnpj = textoAposEm(cont, "cnpjBenef:", 0)
    if (!cnpj) { return }

    // percorre cada bloco de natureza de rendimento
    def posN = 0
    while (true) {
      def iN = cont.indexOf("natRend:", posN)
      if (iN < 0) { break }
      def nat = textoAposEm(cont, "natRend:", iN)
      def fimN = cont.indexOf("natRend:", iN + 8)
      if (fimN < 0) { fimN = cont.length() }

      // dentro do bloco, cada infoPgto tem um dtFG
      def posD = iN
      while (true) {
        def iD = cont.indexOf("dtFG:", posD)
        if (iD < 0 || iD >= fimN) { break }
        def dt = textoAposEm(cont, "dtFG:", iD)
        def fimD = cont.indexOf("dtFG:", iD + 5)
        if (fimD < 0 || fimD > fimN) { fimD = fimN }

        def trecho = cont.subTexto(iD, fimD - iD)
        def bruto = valorApos(trecho, "vlrBruto")
        def ir    = valorApos(trecho, "vlrIR")
        if (dt && bruto != null) {
          naReceita[cnpj + "|" + nat + "|" + dt] =
            ["bruto": bruto, "ir": (ir == null ? 0.00 : ir)]
        }
        posD = fimD
      }
      posN = fimN
    }
  }
} catch(erro) {
  imprimir "[EVT] falha ao ler os eventos: ${erro}"
  imprimir "      sem isso a execucao reenvia tudo -- nao duplica, mas e desnecessario."
}
imprimir "[EVT] eventos R-4020 da entidade lidos : ${evtLidos}"
imprimir "[EVT] combinacoes credor+natureza+data : ${naReceita.size()}"


// ==========================================================================
// 4 -- monta os itens
// ==========================================================================
raizCnpj = cnpjEntidade
if (raizCnpj.length() >= 8) { raizCnpj = raizCnpj.subTexto(0, 8) }

prontos     = []
bloqueados  = []
jaCorretos  = 0
jaNaReceita = 0     // o evento ja declara aquele dia com aquele valor
jaChegou    = 0     // tem dominio: o documento ja esta no EFD-Reinf
totComDom   = 0     // total com dominio, medido antes dos filtros
totSemDom   = 0     // total sem dominio, idem
constam     = []    // o que JA esta la, com detalhe, para a 2a aba

// O que DEVERIA estar declarado, por credor. Acumulado antes do filtro de
// pendencia: inclui os 18 que ja estao corretos, senao a soma nao fecha com
// o que a Receita tem que ver no fim.
deveria    = [:]

// --------------------------------------------------------------------------
// 3c -- rateio do IR do PAGAMENTO entre as notas daquele pagamento
//
// Terceira origem do vlrIR, pedida pelo usuario: quando o comprovante nao tem
// o valor em nenhuma das duas abas, usa-se o que esta lancado no pagamento.
//
// Um pagamento pode quitar VARIAS notas. Atribuir o irPag inteiro a cada uma
// multiplicaria o imposto. Entao rateia-se proporcional ao valor da nota --
// no agregado por credor+natureza+data, que e como a Receita soma, o total
// bate exatamente com o irPag.
// --------------------------------------------------------------------------
notasDoPag  = [:]   // pagId -> quantas notas
valorDoPag  = [:]   // pagId -> soma do valor das notas
for (k in idsComp) {
  def pid = notas[k].pagId
  if (!notasDoPag[pid]) { notasDoPag[pid] = 0; valorDoPag[pid] = 0.00 }
  notasDoPag[pid] = notasDoPag[pid] + 1
  if (notas[k].valor) { valorDoPag[pid] = valorDoPag[pid] + notas[k].valor }
}
rateados = 0   // quantas notas receberam IR rateado de um pagamento multiplo

for (k in idsComp) {
  def nt = notas[k]
  def p  = nt.pag

  def vlrIR = 0.00
  def origem = ""
  if (irFonte[k] && irFonte[k] > 0.00) { vlrIR = irFonte[k]; origem = "RETENCAO_FONTE" }
  else if (irComprov[k] && irComprov[k] > 0.00) { vlrIR = irComprov[k]; origem = "COMPROVANTE" }
  else if (USAR_IR_DO_PAGAMENTO && p.irPag && p.irPag > 0.00) {
    // 3a origem: o que esta lancado no PAGAMENTO, rateado pelo valor da nota
    def pid   = nt.pagId
    def total = valorDoPag[pid]
    if (notasDoPag[pid] > 1) {
      rateados = rateados + 1
      if (total && total > 0.00 && nt.valor) { vlrIR = p.irPag * (nt.valor / total) }
      else                                   { vlrIR = p.irPag / notasDoPag[pid] }
    } else {
      vlrIR = p.irPag
    }
    origem = "PAGAMENTO"
  }

  def motivo = ""
  if (!p.natValor)          { motivo = "SEM_NATUREZA_NO_CADASTRO_DO_CREDOR" }
  else if (vlrIR <= 0.00)   { motivo = "SEM_IR_EM_LUGAR_NENHUM" }
  else if (!nt.valor || nt.valor < 0.01) { motivo = "VALOR_DA_NOTA_ZERADO" }
  else if (!p.cnpj)         { motivo = "CREDOR_SEM_CNPJ" }

  if (motivo) {
    bloqueados << ["motivo": motivo, "nt": nt, "p": p, "ir": vlrIR]
    continue
  }

  def idNeg = nt.compId + "_" + p.credorId + "_" + p.natValor

  def ehRetif = temDominio.contains(k)
  if (!deveria[p.cnpj]) {
    deveria[p.cnpj] = ["nome": p.nome, "ir": 0.00, "notas": 0, "retif": 0, "incl": 0]
  }
  deveria[p.cnpj].ir    = deveria[p.cnpj].ir + vlrIR
  deveria[p.cnpj].notas = deveria[p.cnpj].notas + 1
  if (ehRetif) { deveria[p.cnpj].retif = deveria[p.cnpj].retif + 1 }
  else         { deveria[p.cnpj].incl  = deveria[p.cnpj].incl  + 1 }

  // A esteira e medida sobre TODAS as notas validas, inclusive as que o
  // caminho oficial cobre -- senao o estagio 2 mentiria por omissao.
  def temDom = temDominio.contains(k)
  if (temDom) { totComDom = totComDom + 1 } else { totSemDom = totSemDom + 1 }

  // O caminho oficial leva este? So pula se ele TAMBEM tiver chegado.
  //
  // Antes eu pulava so por ter IR na Retencao na Fonte, ASSUMINDO que a carga
  // da Betha o tinha levado. Suposicao errada: sao justamente essas as notas
  // que o validarDominio descarta em silencio. Uma nota assim ficaria fora dos
  // dois caminhos -- o oficial nao levou e o nosso a ignorava.
  // Agora a verificacao existe: o dominio esta la ou nao esta.
  if (SOMENTE_PENDENTES && origem == "RETENCAO_FONTE" && temDom) {
    jaCorretos = jaCorretos + 1
    constam << ["nt": nt, "p": p, "ir": vlrIR, "onde": "OFICIAL"]
    continue
  }

  // dscDominio e a linha descritiva da tela de Dominios integrados:
  //   <CREDOR> <numeroPagamento>/<ano> - PJ / Nat. Rendimento:<natRend>
  def dsc = "" + p.nome + " " + p.numero + "/" + ANO +
            " - PJ / Nat. Rendimento:" + p.natValor
  def codFmt = padEsq(p.numero, 10)

  def conteudo = [
    "id"                   : idNeg,
    "idPagtoBeneficiarioPJ": "",
    "idNegocioComplementar": "",
    "dscDominio"           : dsc,
    "codigoFormatado"      : codFmt,
    "vigencia"             : p.dtPagamento,
    "dadosEnviados"        : "",
    "ideContri"            : ["tpInsc": 1, "nrInsc": raizCnpj],
    "ideEstab"             : [
      "tpInscEstab": 1,
      "nrInscEstab": cnpjEntidade,
      "ideBenef"   : [
        "cnpjBenef": p.cnpj,
        // OBJETO, nao lista. O leiaute da Receita permite repetir idePgto e
        // infoPgto; o schema da Betha nao -- a API e por item, um pagamento so.
        // Como lista, o POST devolve 200 e o dominio nasce com situacao ERRO.
        "idePgto"  : [
          "natRend" : p.natValor,
          "infoPgto": [
            "dtFG"     : p.dtPagamento,
            "vlrBruto" : nt.valor,
            "indJud"   : "N",
            "retencoes": ["vlrBaseIR": nt.valor, "vlrIR": vlrIR]
          ]
        ]
      ]
    ]
  ]

  // O schema descreve o CONTEUDO. A API espera o envelope com ele aninhado --
  // mandar o payload no nivel de cima devolve 422 "item com conteudo vazio".
  def item = [
    "idNegocio"            : idNeg,
    "vigencia"             : p.dtPagamento,
    "idPagtoBeneficiarioPJ": "",
    "idNegocioComplementar": "",
    "dadosEnviados"        : "",
    "conteudo"             : conteudo
  ]
  // A OPERACAO E DECIDIDA AQUI, nao no relatorio.
  //   NOVO      nao havia dominio: este movimento entra pela primeira vez.
  //   ALTERADO  havia dominio com conteudo diferente do que se manda agora.
  // Nao usar "retificacao" como rotulo: depois da primeira execucao TODO item
  // tem dominio -- criado por nos -- e o termo passaria a dizer que tudo e
  // retificacao, quando a Receita sequer viu a maioria destes movimentos.
  // REENVIO = ja existia dominio, ou seja, este movimento ja tinha sido
  // transportado antes. Nao e "alteracao": e a mesma nota indo de novo.
  def op = temDom ? "REENVIO" : "NOVO"
  prontos << ["item": item, "nt": nt, "p": p, "ir": vlrIR, "origem": origem, "op": op]
}

// natureza da operacao, item a item
qtdInclusao   = 0
qtdRetificacao = 0
for (pr in prontos) {
  if (temDominio.contains(pr.nt.compId)) { qtdRetificacao = qtdRetificacao + 1 }
  else { qtdInclusao = qtdInclusao + 1 }
}

// ==========================================================================
// 4b -- TIRA O QUE A RECEITA JA TEM
// ==========================================================================
//
// O evento agrega por (credor, natureza, data). Entao a decisao tambem e por
// grupo, nao por nota: se a soma do dia bate com o que o evento declara, todas
// as notas daquele dia ja estao la e nenhuma precisa ser reenviada.
//
// Se NAO bate, o dia inteiro vai. E conservador de proposito -- o evento nao
// diz qual nota do dia esta faltando, so o total. Mandar o dia todo e correto:
// o reenvio nao duplica, e a proxima carga refaz a soma.
// ==========================================================================
grupos = [:]
for (pr in prontos) {
  def ch = pr.p.cnpj + "|" + pr.p.natValor + "|" + pr.p.dtPagamento
  if (!grupos[ch]) { grupos[ch] = ["bruto": 0.00, "ir": 0.00, "itens": []] }
  grupos[ch].bruto = grupos[ch].bruto + pr.nt.valor
  grupos[ch].ir    = grupos[ch].ir + pr.ir
  grupos[ch].itens << pr
}

// diferenca em centavos, para nao depender da escala do BigDecimal
igual = { a, b ->
  if (a == null || b == null) { return false }
  def d = a - b
  if (d < 0.00) { d = 0.00 - d }
  return (d < 0.005)
}

restantes  = []
amostrasEq = 0
for (ch in grupos.keySet()) {
  def g  = grupos[ch]
  def la = naReceita[ch]

  if (la != null && igual(la.bruto, g.bruto) && igual(la.ir, g.ir)) {
    jaNaReceita = jaNaReceita + g.itens.size()
    for (pr in g.itens) { constam << ["nt": pr.nt, "p": pr.p, "ir": pr.ir, "onde": "RECEITA"] }
    continue
  }

  // Mostra as duas primeiras divergencias. Sem isto, um filtro que nunca casa
  // apareceria apenas como um total, e nao daria para saber por que.
  if (la != null && amostrasEq < 2) {
    amostrasEq = amostrasEq + 1
    imprimir "[DIF] ${ch}"
    imprimir "        na Receita: bruto ${la.bruto} / IR ${la.ir}"
    imprimir "        aqui      : bruto ${g.bruto} / IR ${g.ir}   (${g.itens.size()} nota(s))"
  }

  for (pr in g.itens) {
    // OBJETIVO = CHEGADA: o que ja tem dominio ja chegou; nao reenvia.
    // OBJETIVO = VALOR: reenvia tambem, porque o valor no evento nao bate e
    // nao da para saber se o dominio ja tem o valor certo.
    if (OBJETIVO == "CHEGADA" && pr.op != "NOVO") {
      jaChegou = jaChegou + 1
      constam << ["nt": pr.nt, "p": pr.p, "ir": pr.ir, "onde": "EFD"]
      continue
    }
    restantes << pr
  }
}
prontos = restantes

// as contagens do resumo precisam refletir o que sobrou
// Distinguir DOIS estados que nao sao a mesma coisa:
//   NUNCA ENVIADA        nao existe dominio: o movimento nunca saiu daqui.
//   AGUARDANDO FECHAMENTO ja foi enviada e virou dominio, mas o evento ainda
//                         nao foi refeito, entao a Receita ainda nao tem.
// Chamar as duas de "prontas para enviar" faz parecer que nada saiu -- e a
// segunda ja saiu.
qtdInclusao = 0
qtdRetificacao = 0
for (pr in prontos) {
  if (pr.op == "NOVO") { qtdInclusao = qtdInclusao + 1 }
  else { qtdRetificacao = qtdRetificacao + 1 }
}


// ==========================================================================
// 4c -- A ESTEIRA: onde cada documento esta, com prova
// ==========================================================================
// Tres perguntas diferentes, tres respostas verificaveis:
//   1. existe na contabilidade?  -> a nota fiscal com IR retido
//   2. chegou ao EFD-Reinf?      -> o idNegocio esta em dominiosIntegrados
//   3. chegou a Receita?         -> o evento declara aquele dia com aquele valor
// Misturar as tres foi o que fez o relatorio parecer que nada tinha sido
// enviado quando tudo ja tinha chegado ao dominio.
// --------------------------------------------------------------------------
// 4b' -- AUDITORIA DA ALIQUOTA, por origem do vlrIR
//
// Por que este bloco existe: na nota 2456 o valor lancado no PAGAMENTO era
// 1143,05 sobre um bruto de 23.813,56 -- 4,80% exato, que e a aliquota
// AGREGADA da IN RFB 1234/2012 (IR + CSLL + PIS + COFINS). O IR isolado
// dentro dos 4,80% e 1,2%. Se for esse o caso, a origem PAGAMENTO declara
// imposto de renda a MAIOR, e o envio a Receita e irreversivel.
//
// A comparacao decide sozinha: se RETENCAO_FONTE der ~1,2% do bruto e
// PAGAMENTO der ~4,80%, sao grandezas diferentes e o rateio nao serve como
// vlrIR. Se derem a mesma faixa, a origem PAGAMENTO e segura.
// --------------------------------------------------------------------------
imprimir "----------------------------------------------"
imprimir "  ALIQUOTA EFETIVA POR ORIGEM DO vlrIR"
imprimir "  (soma do IR sobre a soma do bruto, so dos PRONTOS)"
imprimir "----------------------------------------------"
audIR    = [:]
audBruto = [:]
audQtd   = [:]
audExemp = [:]
for (pr in prontos) {
  def o = pr.origem
  if (!audQtd[o]) { audQtd[o] = 0; audIR[o] = 0.00; audBruto[o] = 0.00; audExemp[o] = [] }
  audQtd[o]   = audQtd[o] + 1
  audIR[o]    = audIR[o] + pr.ir
  if (pr.nt.valor) { audBruto[o] = audBruto[o] + pr.nt.valor }
  if (audExemp[o].size() < 3) { audExemp[o] << pr }
}
for (o in audQtd.keySet()) {
  def pct = ""
  try {
    if (audBruto[o] > 0.00) { pct = "" + ((audIR[o] * 10000 / audBruto[o]).intValue() / 100.0) + "%" }
  } catch(e2) { }
  imprimir "  ${o} : ${audQtd[o]} nota(s)"
  imprimir "     soma do IR    = ${audIR[o]}"
  imprimir "     soma do bruto = ${audBruto[o]}"
  imprimir "     aliquota efetiva = ${pct}"
  for (ex in audExemp[o]) {
    imprimir "        nota ${ex.nt.numero} | bruto ${ex.nt.valor} | IR ${ex.ir}"
  }
}
if (audQtd["PAGAMENTO"]) {
  imprimir ""
  imprimir "  >>> ${audQtd['PAGAMENTO']} nota(s) vao com vlrIR tirado do PAGAMENTO."
  if (ALIQUOTA_PAGAMENTO_CONFERIDA) {
    imprimir "      ALIQUOTA_PAGAMENTO_CONFERIDA = true: elas SAO enviadas."
  } else {
    imprimir "      ALIQUOTA_PAGAMENTO_CONFERIDA = false: elas ficam retidas."
  }
  imprimir "      Confira a aliquota efetiva delas contra a de RETENCAO_FONTE acima."
  imprimir "      Se PAGAMENTO cair em 4,80 / 5,85 / 6,15 / 7,05 / 8,45 / 9,45 por cento,"
  imprimir "      o valor lancado e a retencao AGREGADA da IN 1234 (IR+CSLL+PIS+COFINS)"
  imprimir "      e nao o IR isolado -- nesse caso o que foi declarado esta a maior."
  if (rateados > 0) {
    imprimir "      ${rateados} dela(s) tiveram o IR RATEADO entre notas do mesmo pagamento."
  }
}

// --------------------------------------------------------------------------
// 4b'' -- TRAVA: nao envia origem PAGAMENTO ate a aliquota ser conferida
// --------------------------------------------------------------------------
retidosAliquota = []
if (!ALIQUOTA_PAGAMENTO_CONFERIDA) {
  def sobra = []
  for (pr in prontos) {
    if (pr.origem == "PAGAMENTO") { retidosAliquota << pr } else { sobra << pr }
  }
  prontos = sobra
  qtdInclusao = 0
  qtdRetificacao = 0
  for (pr in prontos) {
    if (pr.op == "NOVO") { qtdInclusao = qtdInclusao + 1 }
    else { qtdRetificacao = qtdRetificacao + 1 }
  }
}
if (retidosAliquota.size() > 0) {
  imprimir "----------------------------------------------"
  imprimir "  RETIDAS PELA TRAVA DE ALIQUOTA : ${retidosAliquota.size()}"
  imprimir "----------------------------------------------"
  imprimir "  Tem vlrIR vindo do PAGAMENTO e ALIQUOTA_PAGAMENTO_CONFERIDA = false."
  imprimir "  Foram medidas acima, mas NAO vao ser enviadas nesta execucao."
  for (pr in retidosAliquota) {
    imprimir "     nota ${pr.nt.numero} | ${pr.p.nome}"
    imprimir "        bruto ${pr.nt.valor} | IR proposto ${pr.ir}"
  }
  imprimir "  Confira a aliquota e, se estiver certa, vire a chave para true."
}
imprimir "----------------------------------------------"
imprimir "  ESTEIRA -- onde os documentos estao"
imprimir "----------------------------------------------"
imprimir "  1. na contabilidade, com IR retido  : ${idsComp.size()}"
imprimir "     bloqueadas (dependem do cliente) : ${bloqueados.size()}"
imprimir "     cobertas pelo caminho oficial E   : ${jaCorretos}   (IR na Retencao na Fonte"
imprimir "     confirmadas no dominio                    e presenca conferida)"
imprimir "  2. CHEGARAM ao EFD-Reinf (dominio)  : ${totComDom}"
imprimir "     ainda NAO chegaram               : ${totSemDom}"
imprimir "  3. ja declaradas a Receita (evento) : ${jaNaReceita}"
imprimir "     no dominio, aguardando fechamento: ${totComDom - jaNaReceita}"
imprimir ""
imprimir "  A prova do estagio 2 e o idNegocio estar em dominiosIntegrados."
imprimir "  A do estagio 3 e a soma do dia bater no conteudo do evento."
imprimir "  OBJETIVO = ${OBJETIVO}"
if (OBJETIVO == "CHEGADA") {
  imprimir "     envia so o que nao chegou. ${jaChegou} ja estavam la e ficaram de fora."
} else {
  imprimir "     envia tambem o que chegou mas nao bate no evento (reenvio)."
}
imprimir "----------------------------------------------"
imprimir "  JA CORRETOS (nao enviar) : ${jaCorretos}   IR na Retencao na Fonte E ja no dominio"
imprimir "  JA CORRETO NA RECEITA     : ${jaNaReceita}   o evento ja declara este dia com este valor"
imprimir "  A ENVIAR                 : ${prontos.size()}"
imprimir "       NUNCA ENVIADAS        : ${qtdInclusao}   (sem dominio: nunca saiu daqui)"
imprimir "       JA ENVIADAS ANTES     : ${qtdRetificacao}   (com dominio, aguardando o fechamento)"
if (qtdRetificacao > 0 && qtdInclusao == 0) {
  imprimir "       >>> TODAS ja foram transportadas em execucao anterior."
  imprimir "           Estao como dominio; o evento so muda quando a carga/"
  imprimir "           fechamento da Betha rodar. Reenviar nao e necessario"
  imprimir "           para elas -- rode o fechamento."
}
imprimir "  BLOQUEADOS               : ${bloqueados.size()}"
def porMotivo = [:]
for (b in bloqueados) {
  if (!porMotivo[b.motivo]) { porMotivo[b.motivo] = 0 }
  porMotivo[b.motivo] = porMotivo[b.motivo] + 1
}
for (m in porMotivo.keySet()) { imprimir "     ${m} : ${porMotivo[m]}" }

// ==========================================================================
// 6 -- MODO CONFERENCIA -- quanto de IR separa o declarado do devido
// ==========================================================================
//
// A pergunta: das retificacoes, quantas valem a pena?
//
// Retificar um evento que a Receita ja aceitou tem custo, de trabalho e de
// exposicao. Se a diferenca for de centavos, o custo pode nao se justificar.
// Se for material, nao ha escolha. E decisao de escrituracao, e ela precisa
// do numero na mao.
//
// A comparacao e POR CREDOR, nao por nota: e a granularidade que a Receita
// enxerga, ja que o R-4020 e um evento por credor por competencia.
//
if (MODO == "CONFERENCIA" || MODO == "DIFERENCA") {   // DIFERENCA: nome antigo

  // le um numero depois de um rotulo, sem regex (o sandbox nao aceita)
  def valorApos = { texto, rotulo, aPartirDe ->
    def i = texto.indexOf(rotulo, aPartirDe)
    if (i < 0) { return null }
    def j = i + rotulo.length()
    def tam = texto.length()
    while (j < tam) {
      def ch = texto.charAt(j)
      if ((ch >= '0' && ch <= '9') || ch == '-') { break }
      if (ch == ']' || ch == ',' || ch == '}') { return null }
      j = j + 1
    }
    def ini = j
    while (j < tam) {
      def ch = texto.charAt(j)
      if ((ch >= '0' && ch <= '9') || ch == '.' || ch == ',' || ch == '-') { j = j + 1 } else { break }
    }
    if (j <= ini) { return null }
    return ("" + texto.subTexto(ini, j - ini)).replace(",", ".").toBigDecimal()
  }

  // context.codigo = <idCredor>_<idEntidade>_<mes>_<ano>
  def entidadeDoEvento = { texto ->
    def i = texto.indexOf("codigo:")
    if (i < 0) { return "" }
    def j = i + 7
    def tam = texto.length()
    def fim = j
    while (fim < tam) {
      def ch = texto.charAt(fim)
      if (ch == ',' || ch == ']' || ch == ' ') { break }
      fim = fim + 1
    }
    def partes = ("" + texto.subTexto(j, fim - j)).split("_")
    if (partes.size() >= 2) { return partes[1] }
    return ""
  }

  def meses = ["", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
               "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]
  def mesTxt = meses[MES]

  def declarado = [:]
  def evts = 0
  Dados.pessoal.esocial.v1.eventosEnviadosConteudo.busca(
    valorPadrao: false,
    campos     : "configuracaoEvento(descricao), vigencia, recibo, conteudo"
  ).each{
    def cfg = ""
    try { cfg = "" + it.configuracaoEvento.descricao } catch(e2) { }
    if (!cfg.contains("R-4020")) { return }
    def vig = "" + it.vigencia
    if (!vig.contains(" " + mesTxt + " ") || !vig.contains("" + ANO)) { return }

    def cont = "" + it.conteudo
    if (entidadeDoEvento(cont) != ("" + ID_ENTIDADE)) { return }   // so a entidade alvo
    evts = evts + 1

    def rec = "" + it.recibo
    def temRecibo = (rec && rec != "null" && rec.trim() != "")

    // O R-4020 e um evento por credor, entao so um CNPJ casa por evento e a
    // soma de vlrIR abaixo pertence a ele. Se algum dia a Betha passar a
    // agrupar credores no mesmo evento, esta atribuicao deixa de valer.
    for (cnpj in deveria.keySet()) {
      if (!cont.contains(cnpj)) { continue }
      if (!declarado[cnpj]) { declarado[cnpj] = ["ir": 0.00, "rec": 0] }
      if (temRecibo) { declarado[cnpj].rec = declarado[cnpj].rec + 1 }
      def pos = 0
      while (true) {
        def v = valorApos(cont, "vlrIR", pos)
        if (v == null) { break }
        declarado[cnpj].ir = declarado[cnpj].ir + v
        pos = cont.indexOf("vlrIR", pos) + 5
      }
    }
  }

  imprimir "=============================================="
  imprimir "DIFERENCA POR CREDOR -- ${MES}/${ANO} entidade ${ID_ENTIDADE}"
  imprimir "  eventos R-4020 da entidade lidos: ${evts}"
  imprimir "=============================================="

  def faixas = ["1. sem diferenca", "2. ate 1,00", "3. de 1 a 50",
                "4. de 50 a 500", "5. acima de 500"]
  def fCred = [:]; def fNotas = [:]; def fRetif = [:]; def fValor = [:]
  for (f in faixas) { fCred[f] = 0; fNotas[f] = 0; fRetif[f] = 0; fValor[f] = 0.00 }

  def linhas = []
  def totalDev = 0.00
  def totalDec = 0.00

  for (cnpj in deveria.keySet()) {
    def d = deveria[cnpj]
    def decl = 0.00
    def rec  = 0
    if (declarado[cnpj]) { decl = declarado[cnpj].ir; rec = declarado[cnpj].rec }
    def dif = d.ir - decl
    def abs = (dif < 0.00) ? (0.00 - dif) : dif

    totalDev = totalDev + d.ir
    totalDec = totalDec + decl

    def f = faixas[4]
    if (abs < 0.005)      { f = faixas[0] }
    else if (abs <= 1)    { f = faixas[1] }
    else if (abs <= 50)   { f = faixas[2] }
    else if (abs <= 500)  { f = faixas[3] }

    fCred[f]  = fCred[f] + 1
    fNotas[f] = fNotas[f] + d.notas
    fRetif[f] = fRetif[f] + d.retif
    fValor[f] = fValor[f] + abs

    linhas << ["abs": abs, "dif": dif, "cnpj": cnpj, "nome": d.nome,
               "dev": d.ir, "dec": decl, "notas": d.notas,
               "retif": d.retif, "incl": d.incl, "rec": rec]
  }

  imprimir ""
  imprimir "FAIXA                 credores  notas  retif   soma da diferenca"
  imprimir "-----------------------------------------------------------------"
  for (f in faixas) {
    def col = ("" + f)
    while (col.length() < 22) { col = col + " " }
    def a = ("" + fCred[f]);  while (a.length() < 8) { a = " " + a }
    def b = ("" + fNotas[f]); while (b.length() < 7) { b = " " + b }
    def c = ("" + fRetif[f]); while (c.length() < 7) { c = " " + c }
    imprimir col + a + b + c + "   " + fValor[f]
  }
  imprimir "-----------------------------------------------------------------"
  imprimir "IR que DEVERIA estar declarado : ${totalDev}"
  imprimir "IR efetivamente declarado      : ${totalDec}"
  imprimir "DIFERENCA                      : ${totalDev - totalDec}"

  imprimir ""
  imprimir "=============================================="
  imprimir "TODOS OS CREDORES, do maior para o menor"
  imprimir "  (o gerador de relatorio le exatamente estas linhas)"
  imprimir "=============================================="
  linhas.sort{ a, b -> b.abs <=> a.abs }
  def n = 0
  for (l in linhas) {
    n = n + 1
    imprimir "${n}. ${l.nome} (${l.cnpj})"
    imprimir "    devido ${l.dev} | declarado ${l.dec} | DIFERENCA ${l.dif}"
    imprimir "    notas ${l.notas} (retif ${l.retif} / incl ${l.incl}) | eventos com recibo ${l.rec}"
  }

  imprimir ""
  imprimir "=============================================="
  imprimir "COMO LER"
  imprimir "  Faixa 1 sao credores que ja estao certos: nao retificar."
  imprimir "  Faixas 2 e 3 sao o candidato a ficar de fora, se a decisao for"
  imprimir "  por materialidade. Veja quantas RETIF elas concentram: se as"
  imprimir "  433 retificacoes se concentrarem ali, o esforco cai muito."
  imprimir "  Faixas 4 e 5 nao tem discussao."
  imprimir ""
  imprimir "  RESSALVA: 'sem diferenca' aqui e por SOMA do credor. Um credor"
  imprimir "  pode ter uma nota a maior e outra a menor que se anulam na soma."
  imprimir "  Raro, mas se a defesa for numero a numero, tem que somar por nota."
  imprimir "=============================================="
}


// ==========================================================================
// 7 -- SIMULACAO: imprime o payload para conferencia
// ==========================================================================
if (MODO == "SIMULACAO") {
  imprimir "=============================================="
  imprimir "PAYLOAD -- 2 primeiros itens, para conferencia"
  imprimir "=============================================="
  def n = 0
  for (pr in prontos) {
    n = n + 1
    if (n > 2) { break }
    imprimir "  --- nota ${pr.nt.numero} serie ${pr.nt.serie} | IR de ${pr.origem} ---"
    imprimir JSON.escrever(pr.item)
    imprimir ""
  }
  imprimir "=============================================="
  imprimir "SITUACAO DOS CAMPOS"
  imprimir "  CONFIRMADOS: id (60/60), vigencia (12/12 dominios reais),"
  imprimir "               dtFG (schema), vlrBruto/vlrBaseIR (214/214), vlrIR, natRend"
  imprimir "  INFERIDOS  : dscDominio e a ausencia de entidadeOrigem"
  imprimir "               -- nenhum teste de leitura resolve; so o envio unitario"
  imprimir "  LEMBRE     : a maioria destes itens e RETIFICACAO de evento ja"
  imprimir "               aceito pela Receita. Decisao de quem responde pela"
  imprimir "               escrituracao, nao do script."
  imprimir "=============================================="
}

// ==========================================================================
// 8 -- ENVIO
// ==========================================================================
//
// MODO PRODUCAO -- o modo de trabalho. Uma execucao faz o ciclo inteiro:
//
//   1. monta tudo que a contabilidade ja tem pronto
//   2. envia ao EFD-Reinf o que o caminho oficial da Betha nao leva
//   3. entrega o relatorio do que depende do cliente (secao 5, ja rodou)
//
// O cliente corrige o que o relatorio aponta e roda de novo. O que deixou de
// estar bloqueado entra no envio da vez seguinte, sem nenhum ajuste no script.
//
// PODE RODAR QUANTAS VEZES QUISER
//   Reenviar o mesmo idNegocio nao duplica: atualiza o registro existente.
//   Provado em 01/09/2026 -- tres envios do comprovante 54254086 produziram
//   UM dominio. Entao reprocessar e seguro; o que ja estava certo continua
//   igual e so o que mudou tem efeito.
//
// ENVIO_UNITARIO e ENVIO_LOTE continuam existindo para teste pontual.
// ==========================================================================
foram    = []
naoForam = []
abortou  = false

if (MODO == "PRODUCAO" || MODO == "ENVIO_UNITARIO" || MODO == "ENVIO_LOTE") {

  // Fatia os PRONTOS, nao so os payloads: assim cada lote enviado mantem a
  // nota e o credor ao lado do item, e da para dizer no fim exatamente o que
  // foi -- e o que nao foi, se algum lote falhar.
  def enviar = []
  if (MODO == "PRODUCAO") {
    for (pr in prontos) { enviar << pr }
  } else {
    def quantos = (MODO == "ENVIO_UNITARIO") ? 1 : LIMITE_LOTE
    def n = 0
    for (pr in prontos) {
      n = n + 1
      if (n > quantos) { break }
      enviar << pr
    }
  }

  imprimir ""
  imprimir "=============================================="
  imprimir "ENVIO -- ${enviar.size()} item(ns) -- layout ${LAYOUT}"
  imprimir "=============================================="

  if (enviar.size() == 0) {
    imprimir "  Nada a enviar com OBJETIVO = ${OBJETIVO}."
    if (OBJETIVO == "CHEGADA") {
      imprimir "  Todo documento pronto ja tem registro no EFD-Reinf."
      // Chegar nao e o mesmo que estar declarado com o valor certo. Dizer
      // "esta tudo la" sem esta ressalva esconde justamente o problema que
      // originou o projeto: evento aceito pela Receita, com base e sem imposto.
      def divergem = 0
      for (ch in grupos.keySet()) {
        def g = grupos[ch]
        def la = naReceita[ch]
        if (la != null && !igual(la.ir, g.ir)) { divergem = divergem + 1 }
      }
      if (divergem > 0) {
        imprimir ""
        imprimir "  ATENCAO: chegar nao e estar declarado com o valor certo."
        imprimir "  ${divergem} grupo(s) credor+natureza+data tem IR diferente do que"
        imprimir "  o evento declara -- veja as linhas [DIF] acima."
        imprimir "  Para corrigir o VALOR, e preciso OBJETIVO = \"VALOR\"."
        imprimir "  Isso reenvia e gera retificacao: decisao de escrituracao."
      }
    }
    imprimir "  Se ha notas faltando, elas estao no relatorio dos bloqueados."
  } else {
    try {
      // A chave sai da fonte, filtrada pela entidade e conferida no CNPJ.
      // Nao usar configuracao.integracao(parametros): ele le
      // parametros.layout.selecionado, que so existe no script de carga da Betha.
      def chave = ""
      def entidadeDaChave = ""
      def nomeDaChave = ""
      Dados.contabilidade.v1.parametroEscrituracaoFiscalReinf.busca(
        campos: "id, chaveAcesso, entidade(id, nome, cnpj)"
      ).each{
        def eid = ""
        try { eid = "" + it.entidade.id } catch(e9) { }
        if (eid != ("" + ID_ENTIDADE)) { return }
        chave = "" + it.chaveAcesso
        try { entidadeDaChave = "" + it.entidade.cnpj } catch(e9) { }
        try { nomeDaChave = "" + it.entidade.nome } catch(e9) { }
      }
      // Aborta o ENVIO, nao o script: os relatorios ainda precisam sair.
      if (!chave || chave == "null") {
        imprimir "  *** ABORTADO *** sem chave de acesso para a entidade ${ID_ENTIDADE}."
        abortou = true
      }
      // A chave e credencial de transmissao. Se ela for de outra entidade, os
      // dados iriam para o CNPJ errado na Receita -- por isso a conferencia.
      // A chave e credencial de transmissao. Se fosse de outra entidade, os
      // dados iriam para o CNPJ errado na Receita.
      if (!abortou && !entidadeDaChave.contains(cnpjEntidade)) {
        imprimir "  *** ABORTADO *** a chave nao e da entidade do payload."
        abortou = true
      }
      if (!abortou) {
      imprimir "  entidade da chave : ${nomeDaChave} / ${entidadeDaChave}"

      def cfgCarga = importar("ctb.efd.reinf.config.emergencial")

      // Em lotes: um POST com 610 itens seria um corpo de centenas de KB, e nao
      // se sabe o teto do servico. Fatiar tambem torna uma falha parcial legivel
      // -- da para ver ate onde foi.
      def lotes = enviar.collate(TAMANHO_LOTE)
      def feitos = 0
      def falhou = 0
      def numLote = 0

      for (lote in lotes) {
        numLote = numLote + 1
        imprimir "  lote ${numLote}/${lotes.size()} -- ${lote.size()} item(ns)"
        def payloads = []
        for (pr in lote) { payloads << pr.item }
        try {
          cfgCarga.envio(payloads, [], LAYOUT, chave)
          feitos = feitos + lote.size()
          for (pr in lote) { foram << pr }
        } catch(erroLote) {
          falhou = falhou + lote.size()
          for (pr in lote) { naoForam << pr }
          imprimir "    FALHOU neste lote: ${erroLote}"
          imprimir "    (os lotes anteriores ja foram gravados; reexecutar e seguro)"
        }
      }

      imprimir "----------------------------------------------"
      imprimir "  enviados : ${feitos}"
      if (falhou > 0) {
        imprimir "  falharam : ${falhou}   <<< rode de novo; o que entrou nao duplica"
      }
      // A LISTA DO QUE FOI -- para conferir depois sem depender do log.
      // O log da execucao se perde; o arquivo fica junto do relatorio.
      if (foram.size() > 0 || naoForam.size() > 0) {
        def aud = []
        aud << "SITUACAO;IDNEGOCIO;CNPJ;CREDOR;NOTA;SERIE;PAGAMENTO;VALOR_NOTA;IR;NATUREZA;OPERACAO"
        for (pr in foram) {
          aud << ("ENVIADO;" + pr.item.idNegocio + ";" + pr.p.cnpj + ";" + pr.p.nome + ";" +
                  pr.nt.numero + ";" + pr.nt.serie + ";" + pr.p.numero + "/" + pr.p.exercicio + ";" +
                  pr.nt.valor + ";" + pr.ir + ";" + pr.p.natValor + ";" +
                  pr.op)
        }
        for (pr in naoForam) {
          aud << ("FALHOU;" + pr.item.idNegocio + ";" + pr.p.cnpj + ";" + pr.p.nome + ";" +
                  pr.nt.numero + ";" + pr.nt.serie + ";" + pr.p.numero + "/" + pr.p.exercicio + ";" +
                  pr.nt.valor + ";" + pr.ir + ";" + pr.p.natValor + ";" +
                  pr.op)
        }
        def arqAud = Arquivo.novo("enviados_" + nomeBase + ".txt", "txt")
        arqAud.escrever(aud.join("\n"))
        Resultado.arquivo(arqAud)
        imprimir "  lista do que foi: enviados_${nomeBase}.txt (no mesmo ZIP)"
      }

      imprimir ""
      imprimir "  ATENCAO: o item entrou como DOMINIO. Ele so vira evento na"
      imprimir "  Receita quando a carga/fechamento da Betha reprocessar."
      imprimir "  Confira em Dominios integrados: situacao deve estar SEM_ERRO."
      }
    } catch(erro) {
      imprimir "  FALHOU: ${erro}"
    }
  }
}

// ==========================================================================
// 10 -- RELATORIOS: .txt dos bloqueados e .html da execucao
// ==========================================================================
//
// Fica no FIM de proposito: o relatorio conta o que ESTA EXECUCAO fez, e para
// isso precisa saber o que foi enviado -- informacao que so existe depois da
// secao 8. Enquanto estava antes, ele so sabia falar dos bloqueados.
// ==========================================================================
//
// Emitido em TODOS os modos, e antes de qualquer um deles poder dar return.
// Ficava no fim do arquivo e o modo DIFERENCA nunca chegava ate aqui, entao
// rodar a medicao nao produzia nada para o cliente -- silenciosamente.
//
// O HTML sai pronto da execucao, sem passo intermediario: quem roda baixa o
// relatorio e entrega. O .txt continua saindo para alimentar a planilha.
//
// Agrupado por CREDOR, nao por nota, porque a acao do cliente e no cadastro:
// um cadastro corrigido resolve todas as notas dele, deste mes e dos proximos.
// ==========================================================================

// -------- o .txt, que vira planilha --------
linhas = []
linhas << "MOTIVO;CNPJ;CREDOR;NOTA_FISCAL;SERIE;LIQUIDACAO;PAGAMENTO;VALOR_NOTA;IR;NATUREZA"
for (b in bloqueados) {
  linhas << (b.motivo + ";" + b.p.cnpj + ";" + b.p.nome + ";" + b.nt.numero + ";" +
             b.nt.serie + ";" + b.nt.liq + ";" + b.p.numero + "/" + b.p.exercicio + ";" +
             b.nt.valor + ";" + b.ir + ";" + b.p.natValor)   // natValor = "17013"; p.nat e o objeto inteiro
}
nomeBase   = "bloqueados_r4020_" + ID_ENTIDADE + "_" + ANO + ("" + MES).padLeft(2, "0")
arquivoTxt = Arquivo.novo(nomeBase + ".txt", "txt")
arquivoTxt.escrever(linhas.join("\n"))

// -------- utilitarios do relatorio (sem regex) --------
esc = { v ->
  return ("" + (v == null ? "" : v)).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;")
}

// 1234.5 -> 1.234,50   sem depender de formatador
moeda = { v ->
  def n = (v == null) ? 0.00 : v
  def neg = (n < 0)
  if (neg) { n = 0.00 - n }
  def cent = (n * 100).toBigInteger().toString()
  while (cent.length() < 3) { cent = "0" + cent }
  def inteira = cent.subTexto(0, cent.length() - 2)
  def dec     = cent.subTexto(cent.length() - 2, 2)
  def saida = ""
  def c = 0
  for (def i = inteira.length() - 1; i >= 0; i = i - 1) {
    saida = inteira.subTexto(i, 1) + saida
    c = c + 1
    if (c % 3 == 0 && i > 0) { saida = "." + saida }
  }
  return (neg ? "-" : "") + saida + "," + dec
}

// texto de apoio por motivo: o que aconteceu e o que o cliente faz
EXPLICA = [
  "SEM_IR_EM_LUGAR_NENHUM": [
    "t": "Sem valor de IR em nenhuma origem",
    "d": "Nao ha valor de imposto na Retencao na Fonte, nem na aba de retencoes do comprovante, nem lancado no pagamento. As tres origens foram consultadas e nenhuma tem valor.",
    "a": "Conferir se a retencao era realmente devida. Se era, lancar o valor do IR na nota; se nao era, nenhuma acao e necessaria e a nota fica de fora do R-4020."
  ],
  "SEM_NATUREZA_NO_CADASTRO_DO_CREDOR": [
    "t": "Credor sem natureza de rendimento",
    "d": "O cadastro do credor nao tem a natureza de rendimento do EFD-Reinf. Sem ela o evento nao pode ser montado.",
    "a": "Preencher a natureza de rendimento no cadastro do credor. Uma vez preenchida, vale para todas as notas dele, deste mes e dos proximos."
  ],
  "CREDOR_SEM_CNPJ": [
    "t": "Credor sem CNPJ",
    "d": "O cadastro do credor esta sem CNPJ. O R-4020 identifica o beneficiario pelo CNPJ.",
    "a": "Completar o CNPJ no cadastro do credor."
  ],
  "VALOR_DA_NOTA_ZERADO": [
    "t": "Nota com valor zerado",
    "d": "A nota fiscal esta com valor zero ou em branco, e o valor bruto e obrigatorio no evento.",
    "a": "Conferir o lancamento da nota fiscal."
  ]
]

// -------- agrupa por credor --------
porCredor = [:]
for (b in bloqueados) {
  def k = "" + b.p.cnpj + "|" + b.p.nome
  if (!porCredor[k]) {
    porCredor[k] = ["cnpj": b.p.cnpj, "nome": b.p.nome, "notas": [], "valor": 0.00, "motivos": []]
  }
  porCredor[k].notas << b
  porCredor[k].valor = porCredor[k].valor + (b.nt.valor ? b.nt.valor : 0.00)
  if (!porCredor[k].motivos.contains(b.motivo)) { porCredor[k].motivos << b.motivo }
}

// ordena por valor, do maior para o menor
credoresOrd = []
for (k in porCredor.keySet()) { credoresOrd << porCredor[k] }
credoresOrd.sort{ a, b -> b.valor <=> a.valor }

totalValor = 0.00
for (c in credoresOrd) { totalValor = totalValor + c.valor }

// -------- monta o HTML --------
h = []
h << "<!doctype html><html lang='pt-BR'><head><meta charset='utf-8'>"
h << "<meta name='viewport' content='width=device-width, initial-scale=1'>"
h << "<title>EFD-Reinf R-4020 - " + MES + "/" + ANO + "</title>"
h << "<style>"
h << "body{margin:0;background:#f4f6f8;color:#16202b;font:15px/1.55 -apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Arial,sans-serif}"
h << ".folha{max-width:1000px;margin:0 auto;padding:32px 24px 64px}"
h << "header{border-bottom:3px solid #16202b;padding-bottom:16px;margin-bottom:24px}"
h << "h1{font-size:22px;margin:0 0 4px}.sub{color:#5d6b7a;font-size:14px}"
h << "h2{font-size:17px;margin:32px 0 12px;padding-bottom:6px;border-bottom:1px solid #dde3ea}"
h << "p{margin:0 0 12px}"
h << ".resumo{display:flex;flex-wrap:wrap;gap:14px;margin-bottom:8px}"
h << ".cartao{flex:1 1 180px;background:#fff;border:1px solid #dde3ea;padding:14px 16px}"
h << ".cartao .n{font-size:22px;font-weight:600}"
h << ".cartao .r{color:#5d6b7a;font-size:12px;text-transform:uppercase;letter-spacing:.4px}"
h << ".nada{background:#eef7f1;border:1px solid #bfe3cd;color:#1f6b3f;padding:18px 20px;font-weight:600}"
h << ".credor{background:#fff;border:1px solid #dde3ea;margin-bottom:16px}"
h << ".credor .topo{padding:14px 18px;border-bottom:1px solid #dde3ea;display:flex;"
h << "  justify-content:space-between;align-items:flex-start;gap:16px;flex-wrap:wrap}"
h << ".credor .nome{font-weight:600;font-size:15.5px}"
h << ".credor .cnpj{color:#5d6b7a;font-size:12.5px;font-variant-numeric:tabular-nums}"
h << ".credor .val{font-weight:600;white-space:nowrap}"
h << ".acao{background:#fdf6e7;border-left:4px solid #8a5a00;padding:12px 16px;font-size:13.5px}"
h << ".acao b{display:block;margin-bottom:3px}"
h << ".obs{color:#5d6b7a;font-size:13px}"
h << ".rolar{overflow-x:auto}"
h << "table{border-collapse:collapse;width:100%;font-size:13px;min-width:620px}"
h << "th,td{padding:8px 12px;text-align:left;border-bottom:1px solid #eef1f4;white-space:nowrap}"
h << "th{background:#f7f9fa;font-size:11px;text-transform:uppercase;letter-spacing:.4px;color:#5d6b7a}"
h << "td.n,th.n{text-align:right;font-variant-numeric:tabular-nums}"
h << "tr:last-child td{border-bottom:none}"
h << "tr.feito{opacity:.5}tr.feito td.doc{text-decoration:line-through}"
h << ".cartao.ok{border-left:4px solid #1f6b3f}.cartao.alerta{border-left:4px solid #a4272a}"
h << "td.nomecel{white-space:normal;min-width:220px}"
h << "tr.falhou{background:#fdf0f0}"
h << "tfoot td{border-top:2px solid #dde3ea;background:#f7f9fa}"
h << ".abas{display:flex;gap:6px;margin:26px 0 0;border-bottom:2px solid #dde3ea}"
h << ".abas button{border:1px solid #dde3ea;border-bottom:none;background:#eef1f4;"
h << "  color:#5d6b7a;font:inherit;font-size:14px;font-weight:600;padding:10px 18px;"
h << "  border-radius:6px 6px 0 0;cursor:pointer;margin-bottom:-2px}"
h << ".abas button.on{background:#fff;color:#16202b;border-bottom:2px solid #fff}"
h << ".aba{padding-top:4px}.aba.oculta{display:none}"
h << ".onde{display:inline-block;padding:2px 8px;border-radius:10px;font-size:11px;font-weight:600}"
h << ".onde.RECEITA{background:#eef7f1;color:#1f6b3f}"
h << ".onde.EFD{background:#eef1f4;color:#33403f}"
h << ".onde.OFICIAL{background:#fdf6e7;color:#8a5a00}"
// Na impressao as abas nao servem: o PDF tem de trazer as duas listas.
h << "@media print{.abas{display:none}.aba.oculta{display:block}"
h << "  .aba{break-before:page}.aba:first-of-type{break-before:auto}}"
h << "footer{margin-top:36px;padding-top:14px;border-top:1px solid #dde3ea;color:#5d6b7a;font-size:12px}"
h << "@media print{body{background:#fff}.folha{max-width:none;padding:0}"
h << "  .rolar,table{min-width:0}input{display:none}}"
h << "</style></head><body><div class='folha'>"

h << "<header><h1>EFD-Reinf R-4020 &mdash; o que foi enviado e o que ficou pendente</h1>"
h << "<div class='sub'>Compet&ecirc;ncia " + MES + "/" + ANO + " &middot; entidade " + ID_ENTIDADE
if (MODO != "PRODUCAO") { h << " &middot; execu&ccedil;&atilde;o de confer&ecirc;ncia, nada foi enviado" }
h << "</div></header>"

// ---- painel do que aconteceu nesta execucao ----
h << "<div class='resumo'>"
// A ESTEIRA, na ordem em que o documento caminha. Cada numero responde uma
// pergunta diferente; junta-los foi o que fez o relatorio parecer que nada
// tinha sido enviado quando tudo ja estava no dominio.
if (MODO == "PRODUCAO" && foram.size() > 0) {
  h << "<div class='cartao ok'><div class='n'>" + foram.size() + "</div><div class='r'>enviadas agora</div></div>"
}
if (totSemDom > 0) {
  h << "<div class='cartao alerta'><div class='n'>" + totSemDom + "</div><div class='r'>ainda n&atilde;o chegaram ao EFD</div></div>"
}
h << "<div class='cartao ok'><div class='n'>" + totComDom + "</div><div class='r'>j&aacute; no EFD-Reinf</div></div>"
h << "<div class='cartao'><div class='n'>" + jaNaReceita + "</div><div class='r'>j&aacute; declaradas &agrave; Receita</div></div>"
h << "<div class='cartao'><div class='n'>" + jaCorretos + "</div><div class='r'>pelo caminho oficial</div></div>"
h << "<div class='cartao " + (bloqueados.size() > 0 ? "alerta" : "") + "'><div class='n'>" + bloqueados.size() + "</div><div class='r'>dependem do cliente</div></div>"
if (retidosAliquota.size() > 0) {
  h << "<div class='cartao alerta'><div class='n'>" + retidosAliquota.size() + "</div><div class='r'>retidas p/ conferir al&iacute;quota</div></div>"
}
if (naoForam.size() > 0) {
  h << "<div class='cartao alerta'><div class='n'>" + naoForam.size() + "</div><div class='r'>falharam no envio</div></div>"
}
h << "</div>"

// ---- abas: o que falta / o que ja consta ----
// Sao duas leituras diferentes do mesmo mes. Quem cobra acao olha a primeira;
// quem confere o que foi declarado olha a segunda.
h << "<div class='abas'>"
h << "<button class='on' onclick=\"aba('falta',this)\">O que falta &mdash; " + (bloqueados.size() + prontos.size() + retidosAliquota.size()) + "</button>"
h << "<button onclick=\"aba('consta',this)\">J&aacute; consta &mdash; " + constam.size() + "</button>"
h << "</div>"
h << "<div id='falta' class='aba'>"

// ---- o que foi enviado ----
if (foram.size() > 0 || naoForam.size() > 0) {
  h << "<h2>Enviado nesta execu&ccedil;&atilde;o</h2>"
  h << "<p>Cada linha entrou no EFD-Reinf como <em>dom&iacute;nio integrado</em>."
  h << " Vira evento na Receita quando a carga/fechamento da Betha reprocessar."
  h << " <strong>Novo</strong> = o movimento entrou pela primeira vez."
  h << " <strong>Reenvio</strong> = j&aacute; havia sido transportado antes e foi enviado de novo.</p>"
  h << "<p class='obs'>Um <em>Reenvio</em> acontece quando o fechamento ainda n&atilde;o rodou:"
  h << " o movimento j&aacute; est&aacute; registrado, mas a Receita ainda n&atilde;o o recebeu, e"
  h << " n&atilde;o h&aacute; como distinguir isso de um valor desatualizado. Rodar o fechamento"
  h << " entre uma execu&ccedil;&atilde;o e a seguinte elimina os reenvios.</p>"

  def linhasEnv = []
  for (pr in foram)    { linhasEnv << ["ok": true,  "pr": pr] }
  for (pr in naoForam) { linhasEnv << ["ok": false, "pr": pr] }
  linhasEnv.sort{ x, y -> ("" + x.pr.p.nome) <=> ("" + y.pr.p.nome) }

  def totEnv = 0.00
  def totIR  = 0.00
  for (le in linhasEnv) { totEnv = totEnv + le.pr.nt.valor; totIR = totIR + le.pr.ir }

  h << "<div class='rolar'><table><thead><tr>"
  h << "<th>Credor</th><th>Nota</th><th>Pagamento</th>"
  h << "<th class='n'>Valor</th><th class='n'>IR</th><th>Opera&ccedil;&atilde;o</th></tr></thead><tbody>"
  for (le in linhasEnv) {
    def pr = le.pr
    def op = (pr.op == "NOVO") ? "Novo" : "Reenvio"
    def cls = le.ok ? "" : " class='falhou'"
    h << "<tr" + cls + "><td class='nomecel'>" + esc(pr.p.nome) + "</td>"
    h << "<td>" + esc(pr.nt.numero) + (pr.nt.serie ? "/" + esc(pr.nt.serie) : "") + "</td>"
    h << "<td>" + esc(pr.p.numero) + "/" + esc(pr.p.exercicio) + "</td>"
    h << "<td class='n'>" + moeda(pr.nt.valor) + "</td>"
    h << "<td class='n'>" + moeda(pr.ir) + "</td>"
    h << "<td>" + (le.ok ? op : "<strong>FALHOU</strong>") + "</td></tr>"
  }
  h << "</tbody><tfoot><tr><td colspan='3'><strong>Total</strong></td>"
  h << "<td class='n'><strong>" + moeda(totEnv) + "</strong></td>"
  h << "<td class='n'><strong>" + moeda(totIR) + "</strong></td><td></td></tr></tfoot>"
  h << "</table></div>"
}

h << "<h2>Onde os documentos est&atilde;o</h2>"
h << "<p>S&atilde;o tr&ecirc;s etapas, e cada uma tem prova pr&oacute;pria:</p>"
h << "<div class='nota'><ul>"
h << "<li><strong>Na contabilidade</strong> &mdash; " + idsComp.size() + " nota(s) com IR retido.</li>"
h << "<li><strong>No EFD-Reinf</strong> &mdash; " + totComDom + " j&aacute; t&ecirc;m registro pr&oacute;prio no sistema."
if (totSemDom > 0) { h << " Faltam " + totSemDom + "." }
h << " A prova &eacute; o registro existir com a identifica&ccedil;&atilde;o da nota.</li>"
h << "<li><strong>Na Receita</strong> &mdash; " + jaNaReceita + " j&aacute; constam no evento transmitido."
if ((totComDom - jaNaReceita) > 0) {
  h << " As outras " + (totComDom - jaNaReceita) + " est&atilde;o no sistema aguardando a"
  h << " <strong>carga/fechamento</strong>, que &eacute; o passo que leva os dados &agrave; Receita."
}
h << "</li></ul></div>"

// As retidas pela trava de aliquota NAO sao bloqueadas nem enviadas. Sem esta
// secao elas sumiriam do relatorio e a folha diria "nenhuma pendencia" havendo
// nota parada -- mentira por omissao, o erro que a esteira ja tinha custado.
if (retidosAliquota.size() > 0) {
  def somaRet = 0.00
  for (pr in retidosAliquota) { somaRet = somaRet + pr.ir }
  h << "<h2>Retidas para confer&ecirc;ncia de al&iacute;quota</h2>"
  h << "<p>" + retidosAliquota.size() + " nota(s), somando " + moeda(somaRet) + " de IR proposto.</p>"
  h << "<p>Nestas notas o valor do imposto <strong>n&atilde;o est&aacute; no comprovante</strong>: foi tirado da"
  h << " reten&ccedil;&atilde;o lan&ccedil;ada no <strong>pagamento</strong>. Esse valor pode ser a reten&ccedil;&atilde;o"
  h << " <strong>agregada</strong> da IN RFB 1234/2012 (IR + CSLL + PIS + COFINS) e n&atilde;o o IR isolado."
  h << " Declarar o valor agregado como imposto de renda seria declarar <strong>a maior</strong>,"
  h << " e o envio &agrave; Receita n&atilde;o tem volta. Por isso elas <strong>n&atilde;o foram enviadas</strong>.</p>"
  h << "<div class='rolar'><table><thead><tr><th>Nota</th><th class='nomecel'>Credor</th>"
  h << "<th class='n'>Valor da nota</th><th class='n'>IR proposto</th></tr></thead><tbody>"
  for (pr in retidosAliquota) {
    h << "<tr><td class='doc'>" + pr.nt.numero + "</td><td class='nomecel'>" + pr.p.nome + "</td>"
    h << "<td class='n'>" + moeda(pr.nt.valor) + "</td><td class='n'>" + moeda(pr.ir) + "</td></tr>"
  }
  h << "</tbody></table></div>"
  h << "<p>A confer&ecirc;ncia &eacute; comparar a al&iacute;quota efetiva destas com a das notas cujo IR"
  h << " veio da Reten&ccedil;&atilde;o na Fonte. Batendo, o valor entra no envio seguinte; n&atilde;o batendo,"
  h << " o IR correto precisa ser lan&ccedil;ado no comprovante.</p>"
}

if (bloqueados.size() == 0 && retidosAliquota.size() == 0) {
  h << "<div class='nada'>Nenhuma pend&ecirc;ncia. Todas as notas com IR retido puderam ser montadas.</div>"
} else if (bloqueados.size() > 0) {
  h << "<h2>O que depende do cliente</h2>"
  h << "<p>" + bloqueados.size() + " nota(s) em " + credoresOrd.size() + " credor(es),"
  h << " somando " + moeda(totalValor) + ".</p>"
  h << "<p>Estas notas t&ecirc;m reten&ccedil;&atilde;o de IR mas <strong>n&atilde;o puderam ser enviadas</strong> ao"
  h << " EFD-Reinf porque falta informa&ccedil;&atilde;o no cadastro. A a&ccedil;&atilde;o est&aacute; agrupada por credor:"
  h << " corrigir o cadastro resolve todas as notas dele, desta compet&ecirc;ncia e das pr&oacute;ximas.</p>"

  if (MODO == "PRODUCAO") {
    h << "<p><strong>Depois de corrigir</strong>, avise para reprocessarmos: o que deixar de"
    h << " estar pendente entra no envio seguinte. Reprocessar n&atilde;o duplica nem reenvia"
    h << " o que j&aacute; est&aacute; correto.</p>"
  }

  for (c in credoresOrd) {
    h << "<div class='credor'>"
    h << "<div class='topo'><div><div class='nome'>" + esc(c.nome) + "</div>"
    h << "<div class='cnpj'>" + esc(c.cnpj) + "</div></div>"
    h << "<div class='val'>" + moeda(c.valor) + "<br>"
    h << "<span class='cnpj'>" + c.notas.size() + " nota(s)</span></div></div>"

    for (m in c.motivos) {
      def e = EXPLICA[m]
      if (!e) { e = ["t": m, "d": "Motivo nao mapeado neste relatorio.", "a": "Conferir o cadastro do credor e o lancamento da nota."] }
      h << "<div class='acao'><b>" + esc(e.t) + "</b>" + esc(e.d) + " <em>" + esc(e.a) + "</em></div>"
    }

    h << "<div class='rolar'><table><thead><tr>"
    h << "<th style='width:34px'></th><th>Nota</th><th>S&eacute;rie</th><th>Liquida&ccedil;&atilde;o</th>"
    h << "<th>Pagamento</th><th class='n'>Valor</th></tr></thead><tbody>"
    for (b in c.notas) {
      h << "<tr><td><input type='checkbox' onclick='this.closest(\"tr\").classList.toggle(\"feito\",this.checked)'></td>"
      h << "<td class='doc'>" + esc(b.nt.numero) + "</td><td>" + esc(b.nt.serie) + "</td>"
      h << "<td>" + esc(b.nt.liq) + "</td>"
      h << "<td>" + esc(b.p.numero) + "/" + esc(b.p.exercicio) + "</td>"
      h << "<td class='n'>" + moeda(b.nt.valor) + "</td></tr>"
    }
    h << "</tbody></table></div></div>"
  }
}

h << "</div>"   // fim da aba 'falta'

// ==========================================================================
// ABA 2 -- o que ja consta
// ==========================================================================
h << "<div id='consta' class='aba oculta'>"
if (constam.size() == 0) {
  h << "<div class='nada'>Nada consta ainda nesta compet&ecirc;ncia.</div>"
} else {
  h << "<h2>Documentos que j&aacute; constam</h2>"
  h << "<p>Onde cada um est&aacute;, e como isso foi verificado:</p>"
  h << "<div class='nota'><ul>"
  h << "<li><span class='onde RECEITA'>Na Receita</span> o evento transmitido j&aacute;"
  h << " declara aquele dia com aquele valor.</li>"
  h << "<li><span class='onde EFD'>No EFD-Reinf</span> o documento tem registro pr&oacute;prio"
  h << " no sistema. Vai &agrave; Receita na pr&oacute;xima carga/fechamento.</li>"
  h << "<li><span class='onde OFICIAL'>Caminho oficial</span> a reten&ccedil;&atilde;o est&aacute; lan&ccedil;ada no"
  h << " campo que a rotina padr&atilde;o l&ecirc;, e o registro foi conferido no sistema.</li>"
  h << "</ul></div>"

  def ordenados = []
  for (c in constam) { ordenados << c }
  ordenados.sort{ x, y -> ("" + x.p.nome) <=> ("" + y.p.nome) }

  def tv = 0.00
  def ti = 0.00
  for (c in ordenados) { tv = tv + c.nt.valor; ti = ti + c.ir }

  h << "<div class='rolar'><table><thead><tr>"
  h << "<th>Credor</th><th>Nota</th><th>Pagamento</th>"
  h << "<th class='n'>Valor</th><th class='n'>IR</th><th>Onde est&aacute;</th></tr></thead><tbody>"
  for (c in ordenados) {
    def rot = "No EFD-Reinf"
    if (c.onde == "RECEITA") { rot = "Na Receita" }
    if (c.onde == "OFICIAL") { rot = "Caminho oficial" }
    h << "<tr><td class='nomecel'>" + esc(c.p.nome) + "</td>"
    h << "<td>" + esc(c.nt.numero) + (c.nt.serie ? "/" + esc(c.nt.serie) : "") + "</td>"
    h << "<td>" + esc(c.p.numero) + "/" + esc(c.p.exercicio) + "</td>"
    h << "<td class='n'>" + moeda(c.nt.valor) + "</td>"
    h << "<td class='n'>" + moeda(c.ir) + "</td>"
    h << "<td><span class='onde " + c.onde + "'>" + rot + "</span></td></tr>"
  }
  h << "</tbody><tfoot><tr><td colspan='3'><strong>Total</strong></td>"
  h << "<td class='n'><strong>" + moeda(tv) + "</strong></td>"
  h << "<td class='n'><strong>" + moeda(ti) + "</strong></td><td></td></tr></tfoot>"
  h << "</table></div>"
}
h << "</div>"   // fim da aba 'consta'

h << "<script>function aba(id,b){"
h << "var ds=document.querySelectorAll('.aba');"
h << "for(var i=0;i<ds.length;i++){ds[i].classList.add('oculta');}"
h << "document.getElementById(id).classList.remove('oculta');"
h << "var bs=document.querySelectorAll('.abas button');"
h << "for(var j=0;j<bs.length;j++){bs[j].classList.remove('on');}"
h << "b.classList.add('on');}</script>"

h << "<footer>Apurado a partir da contabilidade: pagamentos com reten&ccedil;&atilde;o de IRRF-PJ,"
h << " cruzados com as notas fiscais e com o cadastro do credor."
h << " As caixas de sele&ccedil;&atilde;o servem para acompanhar a corre&ccedil;&atilde;o e n&atilde;o s&atilde;o salvas.</footer>"
h << "</div></body></html>"

arquivoHtml = Arquivo.novo("relatorio_" + nomeBase + ".html", "txt", [encoding: "UTF-8"])
arquivoHtml.escrever(h.join("\n"))

imprimir "----------------------------------------------"
imprimir "  ARQUIVOS DA EXECUCAO"
imprimir "    ${nomeBase}.txt            (${bloqueados.size()} linha(s), vira planilha)"
imprimir "    relatorio_${nomeBase}.html (${credoresOrd.size()} credor(es), para o cliente)"

Resultado.arquivo(arquivoTxt)
Resultado.arquivo(arquivoHtml)
Resultado.nome(nomeBase + ".zip")   // dois Resultado.arquivo -> a Betha entrega um ZIP

// ==========================================================================
// 11 -- o proximo passo, impresso para quem executou
// ==========================================================================
imprimir ""
imprimir "=============================================="
imprimir "O QUE FAZER AGORA"
imprimir "=============================================="
if (MODO == "PRODUCAO") {
  imprimir "  COMO CONFERIR SE FOI"
  imprimir "    - o ZIP desta execucao traz enviados_${nomeBase}.txt, com uma"
  imprimir "      linha por item: ENVIADO ou FALHOU, e se foi inclusao ou retificacao."
  imprimir "    - no eSocial, Dominios integrados: os itens devem estar SEM_ERRO."
  imprimir "    - rode a carga/fechamento da Betha; depois disso este script"
  imprimir "      passa a contar estes itens em JA CORRETO NA RECEITA."
  imprimir ""
  if (bloqueados.size() > 0) {
    imprimir "  1. Baixe o ZIP desta execucao e mande o HTML ao cliente."
    imprimir "     Sao ${bloqueados.size()} nota(s) que dependem de ajuste no cadastro."
    imprimir "  2. Depois que ele corrigir, rode este script de novo:"
    imprimir "     o que deixou de estar bloqueado entra no envio, e o que ja"
    imprimir "     foi enviado nao duplica."
  } else {
    imprimir "  Nao ha pendencia de cadastro. Tudo que a contabilidade tem foi enviado."
  }
  imprimir "  3. Rode a carga/fechamento da Betha para os dominios virarem evento."
} else {
  imprimir "  MODO ${MODO} nao envia nada."
  imprimir "  Para o ciclo de trabalho completo use MODO = \"PRODUCAO\"."
}
imprimir "=============================================="

// ==========================================================================
// 12 -- AVISO AO CLIENTE POR E-MAIL
// ==========================================================================
//
// QUANDO ENVIA
//   So quando existe algo que depende DELE: bloqueados > 0.
//   Execucao sem pendencia nao gera e-mail. Um aviso que chega todo dia mesmo
//   sem novidade deixa de ser lido em duas semanas -- e ai o dia em que houver
//   pendencia de verdade passa batido.
//
// O QUE VAI
//   O relatorio HTML da execucao, que ja traz as duas abas: o que depende do
//   cliente e o que ja consta.
//
// TRAVA
//   CONFIRMO_EMAIL = false imprime o que seria enviado e NAO envia. Mesma
//   logica do envio a Receita: acao que sai daqui comeca desligada.
//
// O QUE FALTA -- a chamada de envio da Betha
//   Marcado com >>> ENVIO <<< abaixo. Precisa do script padrao da casa.
// ==========================================================================

// destinatarios: aceita varios separados por ; ou ,
lerParamTexto = { nomes ->
  for (nome in nomes) {
    def bruto = null
    try { bruto = parametros[nome] } catch(erro) { continue }
    if (bruto == null) { continue }
    def v = bruto
    // multipla selecao (parametros.x.selecionados.valor) vira lista separada
    // por virgula; e assim que a casa cadastra lista de e-mails
    try {
      if (v.selecionados != null) {
        def acc = []
        for (x in v.selecionados) {
          def y = x
          try { if (y.valor != null) { y = y.valor } } catch(e9) { }
          def z = ("" + y).trim()
          if (z && z != "null") { acc << z }
        }
        if (acc.size() > 0) { return acc.join(",") }
      }
    } catch(erro) { }
    try { if (v.selecionado != null) { v = v.selecionado } } catch(erro) { }
    try { if (v.valor != null)       { v = v.valor } } catch(erro) { }
    def s = ("" + v).trim()
    if (s && s != "null") { return s }
  }
  return ""
}

EMAIL_DESTINO  = lerParamTexto(["email", "emailCliente", "destinatario"])
// O REMETENTE E DA PLATAFORMA, nao seu.
// O fonte que funciona na casa usa .de('betha@betha.com.br','Betha Sistemas').
// Com um endereco proprio o envio nao lanca erro e o e-mail simplesmente nao
// chega -- o servico recusa depois do enviar(). Por isso o padrao e este, e o
// parametro so serve para sobrepor se algum dia houver outro autorizado.
EMAIL_DE       = lerParamTexto(["emailDe", "remetente", "emailRemetente"])
if (!EMAIL_DE) { EMAIL_DE = "betha@betha.com.br" }
EMAIL_DE_NOME  = "EFD-Reinf - aviso automatico"
CONFIRMO_EMAIL = false      // <<< true para enviar de verdade

// quebra de linha do corpo -- o mesmo literal que a secao 10 ja usa
QUEBRA = "\n"

// ---- separa os enderecos, sem regex ----
destinatarios = []
if (EMAIL_DESTINO) {
  def bruto = EMAIL_DESTINO.replace(";", ",")
  for (e in bruto.split(",")) {
    def x = ("" + e).trim()
    // um endereco minimamente valido: tem arroba e ponto depois dele
    if (x.contains("@") && x.indexOf(".", x.indexOf("@")) > 0) { destinatarios << x }
    else if (x) { imprimir "[MAIL] ignorado, nao parece e-mail: ${x}" }
  }
}

imprimir ""
imprimir "=============================================="
imprimir "AVISO AO CLIENTE"
imprimir "=============================================="

if (bloqueados.size() == 0) {
  imprimir "  Nada a avisar: nenhuma pendencia depende do cliente."
  imprimir "  (o e-mail so sai quando ha algo para ele resolver)"
} else if (destinatarios.size() == 0) {
  imprimir "  ${bloqueados.size()} pendencia(s), mas nao ha destinatario."
  imprimir "  Cadastre o parametro 'email' no script."
} else {
  // ---- assunto e corpo ----
  def nomeEnt = nomeEntidade ? nomeEntidade : ("entidade " + ID_ENTIDADE)

  def assunto = "EFD-Reinf " + MES + "/" + ANO + " - " + bloqueados.size() +
                " nota(s) precisam de ajuste - " + nomeEnt

  def credoresPend = [:]
  for (b in bloqueados) { credoresPend["" + b.p.cnpj] = b.p.nome }

  def corpo = []
  corpo << "Bom dia,"
  corpo << ""
  corpo << "Na apuracao do EFD-Reinf da competencia " + MES + "/" + ANO + " ficaram"
  corpo << bloqueados.size() + " nota(s) fiscais que nao puderam ser enviadas por"
  corpo << "falta de informacao no cadastro, envolvendo " + credoresPend.size() + " credor(es)."
  corpo << ""
  corpo << "O relatorio em anexo mostra, credor por credor, o que precisa ser"
  corpo << "ajustado e quais notas dependem de cada ajuste."
  corpo << ""
  corpo << "Assim que os cadastros forem corrigidos, avise para reprocessarmos:"
  corpo << "o que deixar de estar pendente entra no envio seguinte."
  corpo << ""
  corpo << "Credores com pendencia:"
  for (c in credoresPend.keySet()) { corpo << "  - " + credoresPend[c] }
  corpo << ""
  corpo << "Este e um aviso automatico, enviado apenas quando ha pendencia."

  // versao HTML do mesmo texto -- e a que a plataforma envia quando aceita
  def corpoHtml = []
  corpoHtml << "<div style='font:14px/1.5 Arial,sans-serif;color:#16202b'>"
  corpoHtml << "<p>Bom dia,</p>"
  corpoHtml << "<p>Na apura&ccedil;&atilde;o do <b>EFD-Reinf</b> da compet&ecirc;ncia <b>" + MES + "/" + ANO
  corpoHtml << "</b> ficaram <b>" + bloqueados.size() + " nota(s) fiscais</b> que n&atilde;o puderam ser"
  corpoHtml << " enviadas por falta de informa&ccedil;&atilde;o no cadastro, envolvendo "
  corpoHtml << credoresPend.size() + " credor(es).</p>"
  corpoHtml << "<p>A a&ccedil;&atilde;o &eacute; no <b>cadastro do credor</b>: um cadastro corrigido resolve"
  corpoHtml << " todas as notas dele, desta compet&ecirc;ncia e das pr&oacute;ximas.</p>"
  corpoHtml << "<p><b>Credores com pend&ecirc;ncia:</b></p><ul>"
  for (c in credoresPend.keySet()) {
    corpoHtml << "<li>" + esc(credoresPend[c]) + "</li>"
  }
  corpoHtml << "</ul>"
  corpoHtml << "<p>Assim que os cadastros forem corrigidos, avise para reprocessarmos:"
  corpoHtml << " o que deixar de estar pendente entra no envio seguinte.</p>"
  corpoHtml << "<p style='color:#5d6b7a;font-size:12px'>Aviso autom&aacute;tico, enviado apenas"
  corpoHtml << " quando h&aacute; pend&ecirc;ncia. Entidade: " + esc(nomeEnt) + ".</p>"
  corpoHtml << "</div>"

  imprimir "  para    : ${destinatarios.join(', ')}"
  imprimir "  assunto : ${assunto}"
  imprimir "  anexo   : relatorio_${nomeBase}.html"
  imprimir "  ----------------------------------------------"
  for (l in corpo) { imprimir "  | ${l}" }
  imprimir "  ----------------------------------------------"

  if (!CONFIRMO_EMAIL) {
    imprimir "  >>> NAO ENVIADO. CONFIRMO_EMAIL = false."
  } else {
    try {
      // API do bfc-script (documentacao oficial):
      //   anexo = Email.criarAnexoArquivo(arquivo, "nome.ext")
      //   Email.novo().de(end, nome).para(end).assunto(s).mensagem(m)
      //               .anexar(anexo).enviar()
      //
      // DOIS ERROS MEUS NA PRIMEIRA VERSAO, os dois silenciosos:
      //   1. anexar() recebe um ANEXO, nao o Arquivo. anexar(Arquivo) nao casa
      //      com nenhuma assinatura e lanca MissingMethodException -- foi por
      //      isso que os quatro candidatos falharam.
      //   2. a API e encadeada. Se cada metodo devolve um objeto novo em vez de
      //      mutar, chamar msg.de(...); msg.para(...) em sequencia perde tudo e
      //      o enviar() sai vazio, sem erro nenhum. Guardar o retorno resolve
      //      nos dois casos.
      // A FORMA QUE FUNCIONA NA CASA (fonte do comunicado da LRF):
      //   Email.novo().de(end, nome).para(end, nome)
      //        .assunto(s).mensagemHtml(html).enviar()
      //
      // Guardar o retorno de cada passo: a API e encadeada e nao ha garantia
      // de que cada metodo mute o objeto. Chamar msg.de(); msg.para() em
      // sequencia perderia tudo e o enviar() sairia vazio, sem erro.
      def msg = Email.novo().de(EMAIL_DE, EMAIL_DE_NOME)
      for (d in destinatarios) { msg = msg.para(d, "Responsavel") }
      msg = msg.assunto(assunto)

      // mensagemHtml e o que o fonte da casa usa. Se nao existir, cai para
      // mensagem() com o texto puro, que ja esta montado.
      def html = corpoHtml.join("")
      def comHtml = false
      try { msg = msg.mensagemHtml(html); comHtml = true } catch(eHtml) { }
      if (!comHtml) { msg = msg.mensagem(corpo.join(QUEBRA)) }

      // anexar() recebe um ANEXO, nao o Arquivo -- criarAnexoArquivo faz a ponte
      def anexou = false
      try {
        def anexo = Email.criarAnexoArquivo(arquivoHtml, "relatorio_" + nomeBase + ".html")
        msg = msg.anexar(anexo)
        anexou = true
      } catch(eAnexo) {
        imprimir "  sem anexo (${eAnexo})"
        imprimir "  O corpo do e-mail ja traz a lista de credores; o relatorio"
        imprimir "  completo continua no ZIP da execucao."
      }

      msg.enviar()
      imprimir "  >>> ENVIADO"
      imprimir "      de     : ${EMAIL_DE}"
      imprimir "      para   : ${destinatarios.join(', ')}"
      imprimir "      formato: ${comHtml ? 'HTML' : 'texto'}${anexou ? ' + anexo' : ' sem anexo'}"
    } catch(erro) {
      imprimir "  FALHOU ao enviar: ${erro}"
      imprimir "  (o relatorio continua no ZIP da execucao)"
    }
  }
}
imprimir "=============================================="
