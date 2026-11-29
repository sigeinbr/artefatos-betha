
// TODO : Descomentar quando colocado na produção

def consolidado = parametros.consolidado.selecionado.valor
def entidade  = []
if( consolidado == "N") {
  entidade = parametros?.entidades?.selecionados?.valor?:null
  if(entidade == null){ for(idEntidade in Dados.contabilidade.v1.entidades.busca(campos : "id")){ entidade << idEntidade.id} }
}else{
  for(idEntidade in Dados.contabilidade.v1.entidades.busca(campos : "id")){ entidade << idEntidade.id}
}
def exercicio = parametros.exercicio.valor;
def mes = parametros.mes.selecionado.valor;
def assinatura = parametros?.assinatura?.valor?:null;
def intraoffs = (parametros.intraoffs.selecionado.valor == "S") ? true : false
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null; 

// return : retorna a ultima data de determinado mês
def ultimoDiaMes = { p_mes,ano ->
  mes = Integer.valueOf(String.valueOf(p_mes))
  ano = Integer.valueOf(String.valueOf(ano))
  if(mes == 12){
    ultimoDia = Datas.data(ano,mes,31)
  }else{
    ultimoDia = (Datas.data(ano,(mes+1),1) - 1.dia)
  }
  return ultimoDia
}

// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

// criando esquema
def esquema = [
  listRepost : Esquema.lista(Esquema.objeto([
    ordem : Esquema.inteiro,
    linha : Esquema.caracter,
    columnOne : Esquema.numero,
    columnTwo : Esquema.numero,
    columnThree : Esquema.numero,
    columnFour : Esquema.numero,
    columnFive : Esquema.numero,
    columnSix : Esquema.numero,
    columnSeven : Esquema.numero,
    columnEight : Esquema.numero,
    columnNine : Esquema.numero
  ])),
  assinaturas: Esquema.lista(Esquema.objeto([
    nome : Esquema.caracter,
    cpf : Esquema.caracter,
    funcao : Esquema.caracter,
    complemento : Esquema.caracter
  ])),
  siaficIdentificacao: Esquema.caracter
];
// criando fonte dinamica
def fonte = Dados.dinamico.v2.novo(esquema);

// montagem do layout do relatório
lineReport = []
lineReport << [linha : "Saldos iniciais" , ordem : 1]
def lineOne = [linha : "Saldos iniciais" , ordem : 1]
lineReport << [linha : "Ajustes de exercícios anteriores" , ordem : 2]
def lineTwo = [linha : "Ajustes de exercícios anteriores" , ordem : 2]
lineReport << [linha : "Aumento de capital" , ordem : 3]
def lineThree = [linha : "Aumento de capital" , ordem : 3]
lineReport << [linha : "Resgate / Reemissão de Ações e Cotas" , ordem : 4]
def lineFour = [linha : "Resgate / Reemissão de Ações e Cotas" , ordem : 4]
lineReport << [linha : "Juros sobre capital próprio" , ordem : 5]
def lineFive = [linha : "Juros sobre capital próprio" , ordem : 5]
lineReport << [linha : "Resultado do exercício" , ordem : 6]
def lineSix = [linha : "Resultado do exercício" , ordem : 6]
lineReport << [linha : "Ajustes de avaliação patrimonial" , ordem : 7]
def lineSeven = [linha : "Ajustes de avaliação patrimonial" , ordem : 7]
lineReport << [linha : "Constituição / Reversão de reservas" , ordem : 8]
def lineEight = [linha : "Constituição / Reversão de reservas" , ordem : 8]
lineReport << [linha : "Dividendos a distribuir (R\$... por ação)" , ordem : 9]
def lineNine = [linha : "Dividendos a distribuir (R\$... por ação)" , ordem : 9]
lineReport << [linha : "Saldos finais" , ordem : 10]
def lineTen = [linha : "Saldos finais" , ordem : 10]

def newMapReport = [:]
for(line in lineReport){
  newMapReport[line] = [
    columnOneDebito : 0.00 ,
    columnOneCredito : 0.00 ,
    columnTwoDebito : 0.00 ,
    columnTwoCredito : 0.00 ,
    columnThreeDebito : 0.00 ,
    columnThreeCredito : 0.00 ,
    columnFourDebito : 0.00 ,
    columnFourCredito : 0.00 ,
    columnFiveDebito : 0.00 ,
    columnFiveCredito : 0.00 ,
    columnSixDebito : 0.00 ,
    columnSixCredito : 0.00 ,
    columnSevenDebito : 0.00 ,
    columnSevenCredito : 0.00 ,
    columnEightDebito : 0.00 ,
    columnEightCredito : 0.00 ,
    columnNineDebito : 0.00,
    columnNineCredito : 0.00
  ]
}

def dataInicial = Datas.formatar(Datas.data(exercicio,1,1),'yyyy-MM-dd');
def dataFinal = Datas.formatar(ultimoDiaMes(mes,exercicio), 'yyyy-MM-dd')
// dados do relatório
for(idEntidade in entidade) {
  def idPlanoContas = utilitarios.getPlanoContas(String.valueOf(idEntidade), exercicio)
  def param = [
    exercicio                : exercicio,
    entidadeId               : idEntidade,
    configuracaoPlanoContasId: idPlanoContas,
    dataInicial              : dataInicial,
    dataFinal                : dataFinal
  ]
  def fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
  // TOTALIZADORES DAS LINHAS ACIMA
  /*def criterioFonte = (consolidado == "S") ? "((conta.mascara like '231*' and conta.mascara not like '231?2*') or  (conta.mascara like '232*' and conta.mascara not like '232?2*') or (conta.mascara like '233*' and conta.mascara not like '233?2*') or  (conta.mascara like '234*' and conta.mascara not like '234?2*') or  (conta.mascara like '235*' and conta.mascara not like '235?2*') or  (conta.mascara like '236*' and conta.mascara not like '236?2*') or  (conta.mascara like '237*' and conta.mascara not like '237?2*') or  (conta.mascara like '239*' and conta.mascara not like '239?2*')) and conta.tipo = 'A'" :
 											 "(conta.mascara like '231*' or conta.mascara like '232*' or conta.mascara like '233*' or conta.mascara like '234*' or conta.mascara like '235*' or conta.mascara like '236*' or conta.mascara like '237*' or conta.mascara like '239*') and conta.tipo = 'A'";*/
  def criterioFonte = (intraoffs == true) ? "((conta.mascara like '231*' and conta.mascara not like '231?2*') or  (conta.mascara like '232*' and conta.mascara not like '232?2*') or (conta.mascara like '233*' and conta.mascara not like '233?2*') or  (conta.mascara like '234*' and conta.mascara not like '234?2*') or  (conta.mascara like '235*' and conta.mascara not like '235?2*') or  (conta.mascara like '236*' and conta.mascara not like '236?2*') or  (conta.mascara like '237*' and conta.mascara not like '237?2*') or  (conta.mascara like '239*' and conta.mascara not like '239?2*')) and conta.tipo = 'A'" :
                       "(conta.mascara like '231*' or conta.mascara like '232*' or conta.mascara like '233*' or conta.mascara like '234*' or conta.mascara like '235*' or conta.mascara like '236*' or conta.mascara like '237*' or conta.mascara like '239*') and conta.tipo = 'A'";

  fonteBalancete = fonteBalancete.busca(campos: "conta(id,mascara,mascaraReduzidaFormatada,tipo),contasSuperiores, saldoAnterior, totalDebito, totalCredito, saldoAtual",criterio : criterioFonte, parametros: param)
  tentar{
    for (balancete in fonteBalancete) {
        //columnOne,columnTwo,columnThree,columnFour,columnFive,columnSix,columnSeven,columnEight,columnNine
        if(balancete.conta.mascara.expressao(~/^231/).encontrouPadrao()){
        newMapReport[lineOne] << [
            columnOneDebito   : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnOneDebito + balancete.saldoAnterior : newMapReport[lineOne].columnOneDebito),
            columnOneCredito  : ((balancete.saldoAnterior < 0) ? newMapReport[lineOne].columnOneCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnOneCredito),
            columnNineDebito  : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnNineDebito + balancete.saldoAnterior : newMapReport[lineOne].columnNineDebito),
            columnNineCredito : ((balancete.saldoAnterior < 0) ? newMapReport[lineOne].columnNineCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnNineCredito)
        ];
        newMapReport[lineTen] << [
            columnOneDebito   : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnOneDebito + balancete.saldoAtual : newMapReport[lineTen].columnOneDebito),
            columnOneCredito  : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnOneCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnOneCredito),
            columnNineDebito  : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnNineDebito + balancete.saldoAtual : newMapReport[lineTen].columnNineDebito),
            columnNineCredito : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnNineCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnNineCredito)
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^232/).encontrouPadrao()){
        newMapReport[lineOne] << [
            columnTwoDebito   : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnTwoDebito + balancete.saldoAnterior : newMapReport[lineOne].columnTwoDebito),
            columnTwoCredito  : ((balancete.saldoAnterior < 0) ? newMapReport[lineOne].columnTwoCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnTwoCredito),
            columnNineDebito  : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnNineDebito + balancete.saldoAnterior : newMapReport[lineOne].columnNineDebito),
            columnNineCredito : ((balancete.saldoAnterior < 0) ? newMapReport[lineOne].columnNineCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnNineCredito)
        ];
        newMapReport[lineTen] << [
            columnTwoDebito   : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnTwoDebito + balancete.saldoAtual : newMapReport[lineTen].columnTwoDebito),
            columnTwoCredito  : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnTwoCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnTwoCredito),
            columnNineDebito  : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnNineDebito + balancete.saldoAtual : newMapReport[lineTen].columnNineDebito),
            columnNineCredito : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnNineCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnNineCredito)
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^233/).encontrouPadrao()){
        newMapReport[lineOne] << [
            columnThreeDebito :  ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnThreeDebito + balancete.saldoAnterior : newMapReport[lineOne].columnThreeDebito),
            columnThreeCredito  : ((balancete.saldoAnterior < 0) ? newMapReport[lineOne].columnThreeCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnThreeCredito),
            columnNineDebito  : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnNineDebito + balancete.saldoAnterior : newMapReport[lineOne].columnNineDebito),
            columnNineCredito : ((balancete.saldoAnterior < 0) ? newMapReport[lineOne].columnNineCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnNineCredito)
        ]
        newMapReport[lineTen] << [
            columnThreeDebito   : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnThreeDebito + balancete.saldoAtual : newMapReport[lineTen].columnThreeDebito),
            columnThreeCredito  : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnThreeCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnThreeCredito),
            columnNineDebito  : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnNineDebito + balancete.saldoAtual : newMapReport[lineTen].columnNineDebito),
            columnNineCredito : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnNineCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnNineCredito)
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^234/).encontrouPadrao()){
        newMapReport[lineOne] << [
            columnFourDebito :  ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnFourDebito  + balancete.saldoAnterior : newMapReport[lineOne].columnFourDebito),
            columnFourCredito:  ((balancete.saldoAnterior < 0)  ? newMapReport[lineOne].columnFourCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnFourCredito),
            columnNineDebito  : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnNineDebito  + balancete.saldoAnterior : newMapReport[lineOne].columnNineDebito),
            columnNineCredito : ((balancete.saldoAnterior < 0)  ? newMapReport[lineOne].columnNineCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnNineCredito)
        ]
        newMapReport[lineTen] << [
            columnFourDebito   : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnFourDebito + balancete.saldoAtual : newMapReport[lineTen].columnFourDebito),
            columnFourCredito  : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnFourCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnFourCredito),
            columnNineDebito  : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnNineDebito + balancete.saldoAtual : newMapReport[lineTen].columnNineDebito),
            columnNineCredito : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnNineCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnNineCredito)
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^235/).encontrouPadrao()){
        newMapReport[lineOne] << [
            columnFiveDebito :  ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnFiveDebito  + balancete.saldoAnterior : newMapReport[lineOne].columnFiveDebito),
            columnFiveCredito:  ((balancete.saldoAnterior < 0)  ? newMapReport[lineOne].columnFiveCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnFiveCredito),
            columnNineDebito  : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnNineDebito  + balancete.saldoAnterior : newMapReport[lineOne].columnNineDebito ),
            columnNineCredito : ((balancete.saldoAnterior < 0)  ? newMapReport[lineOne].columnNineCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnNineCredito)
        ]
        newMapReport[lineTen] << [
            columnFiveDebito   : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnFiveDebito + balancete.saldoAtual : newMapReport[lineTen].columnFiveDebito),
            columnFiveCredito  : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnFiveCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnFiveCredito),
            columnNineDebito  : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnNineDebito + balancete.saldoAtual : newMapReport[lineTen].columnNineDebito),
            columnNineCredito : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnNineCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnNineCredito)
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^236/).encontrouPadrao()){
        newMapReport[lineOne] << [
            columnSixDebito :  ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnSixDebito  + balancete.saldoAnterior : newMapReport[lineOne].columnSixDebito),
            columnSixCredito:  ((balancete.saldoAnterior < 0)  ? newMapReport[lineOne].columnSixCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnSixCredito),
            columnNineDebito  : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnNineDebito  + balancete.saldoAnterior : newMapReport[lineOne].columnNineDebito),
            columnNineCredito : ((balancete.saldoAnterior < 0)  ? newMapReport[lineOne].columnNineCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnNineCredito)
        ]
        newMapReport[lineTen] << [
            columnSixDebito   : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnSixDebito + balancete.saldoAtual : newMapReport[lineTen].columnSixDebito),
            columnSixCredito  : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnSixCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnSixCredito),
            columnNineDebito  : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnNineDebito + balancete.saldoAtual : newMapReport[lineTen].columnNineDebito),
            columnNineCredito : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnNineCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnNineCredito)
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^237/).encontrouPadrao()){
        newMapReport[lineOne] << [
            columnSevenDebito :  ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnSevenDebito  + balancete.saldoAnterior : newMapReport[lineOne].columnSevenDebito),
            columnSevenCredito:  ((balancete.saldoAnterior < 0)  ? newMapReport[lineOne].columnSevenCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnSevenCredito),
            columnNineDebito  : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnNineDebito  + balancete.saldoAnterior : newMapReport[lineOne].columnNineDebito ),
            columnNineCredito : ((balancete.saldoAnterior < 0)  ? newMapReport[lineOne].columnNineCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnNineCredito)
        ]
        newMapReport[lineTen] << [
            columnSevenDebito   : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnSevenDebito + balancete.saldoAtual : newMapReport[lineTen].columnSevenDebito),
            columnSevenCredito  : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnSevenCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnSevenCredito),
            columnNineDebito  : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnNineDebito + balancete.saldoAtual : newMapReport[lineTen].columnNineDebito),
            columnNineCredito : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnNineCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnNineCredito)
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^239/).encontrouPadrao()){
        newMapReport[lineOne] << [
            columnEightDebito : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnEightDebito + balancete.saldoAnterior : newMapReport[lineOne].columnEightDebito),
            columnEightCredito  : ((balancete.saldoAnterior < 0) ? newMapReport[lineOne].columnEightCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnEightCredito),
            columnNineDebito  : ((balancete.saldoAnterior >= 0) ? newMapReport[lineOne].columnNineDebito + balancete.saldoAnterior : newMapReport[lineOne].columnNineDebito),
            columnNineCredito : ((balancete.saldoAnterior < 0) ? newMapReport[lineOne].columnNineCredito + balancete.saldoAnterior.abs() : newMapReport[lineOne].columnNineCredito)
        ]
        newMapReport[lineTen] << [
            columnEightDebito   : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnEightDebito + balancete.saldoAtual : newMapReport[lineTen].columnEightDebito),
            columnEightCredito  : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnEightCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnEightCredito),
            columnNineDebito    : ((balancete.saldoAtual >= 0) ? newMapReport[lineTen].columnNineDebito + balancete.saldoAtual : newMapReport[lineTen].columnNineDebito),
            columnNineCredito   : ((balancete.saldoAtual < 0) ? newMapReport[lineTen].columnNineCredito + balancete.saldoAtual.abs() : newMapReport[lineTen].columnNineCredito)
        ]
        continue
        }
    }
  }tratar{
      imprimir "Não foi possível consultar da fonte Balancate Dinamico : \nParâmetro : $param \nFiltro : $criterioFonte"
  }
  // TOTALIZADORES LINHAS MIOLO
  criterioFonte += " and identificacao.tipo != 'A'"
  fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
  fonteBalancete = fonteBalancete.busca(campos: "conta(id,mascara,mascaraReduzidaFormatada,tipo),contasSuperiores, saldoAnterior, totalDebito, totalCredito, saldoAtual",criterio : criterioFonte, parametros: param)
  tentar{  
    for (balancete in fonteBalancete) {
        //columnOne,columnTwo,columnThree,columnFour,columnFive,columnSix,columnSeven,columnEight,columnNine
        if(balancete.conta.mascara.expressao(~/^231/).encontrouPadrao()){
        newMapReport[lineThree] << [
            columnOneDebito   : newMapReport[lineThree].columnOneDebito + balancete.totalDebito,
            columnOneCredito  : newMapReport[lineThree].columnOneCredito + balancete.totalCredito,
            columnNineDebito  : newMapReport[lineThree].columnNineDebito + balancete.totalDebito,
            columnNineCredito : newMapReport[lineThree].columnNineCredito + balancete.totalCredito
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^232/).encontrouPadrao()){
        newMapReport[lineThree] << [
            columnTwoDebito   : newMapReport[lineThree].columnTwoDebito + balancete.totalDebito,
            columnTwoCredito  : newMapReport[lineThree].columnTwoCredito + balancete.totalCredito,
            columnNineDebito  : newMapReport[lineThree].columnNineDebito + balancete.totalDebito,
            columnNineCredito : newMapReport[lineThree].columnNineCredito + balancete.totalCredito
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^233/).encontrouPadrao()){
        newMapReport[lineEight] << [
            columnThreeDebito   : newMapReport[lineEight].columnThreeDebito + balancete.totalDebito,
            columnThreeCredito  : newMapReport[lineEight].columnThreeCredito + balancete.totalCredito,
            columnNineDebito  : newMapReport[lineEight].columnNineDebito + balancete.totalDebito,
            columnNineCredito : newMapReport[lineEight].columnNineCredito + balancete.totalCredito
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^234/).encontrouPadrao()){
        newMapReport[lineSeven] << [
            columnFourDebito   :  newMapReport[lineSeven].columnFourDebito + balancete.totalDebito,
            columnFourCredito  : newMapReport[lineSeven].columnFourCredito + balancete.totalCredito,
            columnNineDebito  : newMapReport[lineSeven].columnNineDebito + balancete.totalDebito,
            columnNineCredito : newMapReport[lineSeven].columnNineCredito + balancete.totalCredito
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^235/).encontrouPadrao()){
        newMapReport[lineEight] << [
            columnFiveDebito   : newMapReport[lineEight].columnFiveDebito + balancete.totalDebito,
            columnFiveCredito  : newMapReport[lineEight].columnFiveCredito + balancete.totalCredito,
            columnNineDebito  : newMapReport[lineEight].columnNineDebito + balancete.totalDebito,
            columnNineCredito : newMapReport[lineEight].columnNineCredito + balancete.totalCredito
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^236/).encontrouPadrao()){
        newMapReport[lineEight] << [
            columnSixDebito   : newMapReport[lineEight].columnSixDebito + balancete.totalDebito,
            columnSixCredito  : newMapReport[lineEight].columnSixCredito + balancete.totalCredito,
            columnNineDebito  : newMapReport[lineEight].columnNineDebito + balancete.totalDebito,
            columnNineCredito : newMapReport[lineEight].columnNineCredito + balancete.totalCredito
        ]
        continue
        }
        if(balancete.conta.mascara.expressao(~/^237/).encontrouPadrao()){
        if(balancete.conta.mascara.expressao(~/^237..03/).encontrouPadrao()){
            newMapReport[lineTwo] << [
            columnSevenDebito :  newMapReport[lineTwo].columnSevenDebito  + balancete.totalDebito,
            columnSevenCredito:  newMapReport[lineTwo].columnSevenCredito + balancete.totalCredito,
            columnNineDebito  : newMapReport[lineTwo].columnNineDebito  + balancete.totalDebito,
            columnNineCredito : newMapReport[lineTwo].columnNineCredito + balancete.totalCredito
            ]
        }
        if(balancete.conta.mascara.expressao(~/^237..0[126]|^2371.04/).encontrouPadrao()){
            newMapReport[lineSix] << [
            columnSevenDebito   : newMapReport[lineSix].columnSevenDebito + balancete.totalDebito,
            columnSevenCredito  : newMapReport[lineSix].columnSevenCredito + balancete.totalCredito,
            columnNineDebito  : newMapReport[lineSix].columnNineDebito + balancete.totalDebito,
            columnNineCredito : newMapReport[lineSix].columnNineCredito + balancete.totalCredito
            ]
        }
        if(balancete.conta.mascara.expressao(~/^2372.04|^237..05/).encontrouPadrao()){
            newMapReport[lineNine] << [
            columnSevenDebito   : newMapReport[lineNine].columnSevenDebito + balancete.totalDebito,
            columnSevenCredito  : newMapReport[lineNine].columnSevenCredito + balancete.totalCredito,
            columnNineDebito  : newMapReport[lineNine].columnNineDebito + balancete.totalDebito,
            columnNineCredito : newMapReport[lineNine].columnNineCredito + balancete.totalCredito
            ]
        }
        continue
        }
        if(balancete.conta.mascara.expressao(~/^239/).encontrouPadrao()){
        newMapReport[lineFour] << [
            columnEightDebito   : newMapReport[lineFour].columnEightDebito + balancete.totalDebito,
            columnEightCredito  : newMapReport[lineFour].columnEightCredito + balancete.totalCredito,
            columnNineDebito    : newMapReport[lineFour].columnNineDebito + balancete.totalDebito,
            columnNineCredito   : newMapReport[lineFour].columnNineCredito + balancete.totalCredito
        ]
        continue
        }
    }
  }tratar{
      imprimir "Não foi possível consultar da fonte Balancate Dinamico : \nParâmetro : $param \nFiltro : $criterioFonte"
  }
}

def listReport = []
for(map in newMapReport.sort{it -> it.key.ordem}){
  listReport << [
    ordem : map.key.ordem,
    linha : map.key.linha,
    columnOne : (map.value.columnOneCredito - map.value.columnOneDebito),
    columnTwo : (map.value.columnTwoCredito - map.value.columnTwoDebito),
    columnThree : (map.value.columnThreeCredito - map.value.columnThreeDebito),
    columnFour : (map.value.columnFourCredito - map.value.columnFourDebito),
    columnFive : (map.value.columnFiveCredito - map.value.columnFiveDebito),
    columnSix : (map.value.columnSixCredito - map.value.columnSixDebito),
    columnSeven : (map.value.columnSevenCredito - map.value.columnSevenDebito),
    columnEight : (map.value.columnEightCredito - map.value.columnEightDebito),
    columnNine : (map.value.columnNineCredito - map.value.columnNineDebito)
  ]
}

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                          					 false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)	

fonte.inserirLinha([listRepost: listReport, assinaturas: listaAssinaturas, siaficIdentificacao: siaficIdentificacao])

// retornar fonte de dados
retornar fonte





