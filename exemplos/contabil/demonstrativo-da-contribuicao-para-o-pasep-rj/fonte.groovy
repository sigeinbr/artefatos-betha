p_entidades      = parametros.entidades?.selecionados?.valor?:[];
p_consolidado    = parametros.consolidado.selecionado.valor;
p_exercicio      = parametros.exercicio.valor;
p_mes            = parametros.mes.valor?:Datas.hoje().mes();
deduz_consorcio  = parametros.deduz_consorcio.valor;
p_credores       = parametros.credores.valor
codigoAssinatura = parametros.assinatura?.valor?:null;
tipo1     = [:]
tipo2     = [:]
mapaLinha = [:]
linhas    = []
subTipo1  = 0
subTipo2  = 0
subTipo3  = 0
subTipo4  = 0

utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

println "**************************************************************"
println "************************CRITERIOS*****************************"
println "* p_entidades: $p_entidades"
println "* p_consolidado: $p_consolidado"
println "* p_exercicio: $p_exercicio"
println "* p_mes: $p_mes"
println "* deduz_consorcio: $deduz_consorcio"
println "* p_credores: $p_credores"
println "*codigoAssinatura: $codigoAssinatura"
println "**************************************************************"

fonte = Dados.dinamico.v2.novo(esquema = [
  tipo             : Esquema.caracter,
  tipoValor        : Esquema.caracter,
  tipoCabecalho    : Esquema.caracter,
  tipoRodape       : Esquema.caracter,
  codigo           : Esquema.caracter,
  descricao        : Esquema.caracter,
  valor            : Esquema.numero,
  basePasep        : Esquema.numero,
  pasepDevido      : Esquema.numero,
  listaAssinaturas : Esquema.objeto([ nome: Esquema.caracter,
                                      cpf: Esquema.caracter,
                                      funcao: Esquema.caracter,
                                      complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter,
  entidade: Esquema.caracter,
  consolidado: Esquema.caracter
])


def listEntidades = [];
if(p_consolidado == "N") {
  se(p_entidades.size() == 0){
    suspender("Caso quiser emitir como não consolidado, deve ser escolhido alguma entidade")
  }senao{
    entidade = Dados.contabilidade.v1.entidades.busca(criterio: "id in (${p_entidades.join(',')})",
                                                      campos: "nome").collect{it.nome}.join(" , ")
    listEntidades = p_entidades
  }
}else{
  entidade = null
  listEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id").collect{ it.id };
}

//? @CON-126942: Criação de regra para recursos do RPPS
def mapConfigSTN = utilitarios.configRecursosSTN(p_exercicio);
def listaRecursosRPPS = ["1800","1801","2800","2801"];


istaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)
if(p_mes.toInteger()){
  dataIni = Datas.data(p_exercicio, p_mes.toInteger(), 1)
  dataFin = (dataIni + 1.mes) - 1.dia
}

retornarDescricaoERodape = { tipo ->
  tipoValues = [tipoCabecalho: '', tipoRodape: '', tipoValor: '']
  switch(tipo.toString()){
    case '1':
      tipoValues = [tipoCabecalho: 'Receitas correntes arrecadadas e transferências correntes e capital recebidas (artigo 2º, inciso III, da Lei nº 9.715/1998)',
                    tipoValor: "Arrecadado no Mês",
                    tipoRodape: 'Total das Receitas Correntes e das  Transferências de Capital (A)']
    break;
    case '2':
      tipoValues = [tipoCabecalho: 'Deduções de receitas correntes arrecadadas e transferências correntes e de capital recebidos (artigo 2º, inciso III, da Lei nº 9.715/1998)',
                    tipoValor: "Arrecadado no Mês",
                    tipoRodape: 'Total das Deduções de Receitas Correntes e Transferências de Capital (B)']
    break;
    case '3':
      tipoValues = [tipoCabecalho: 'Transferências decorrentes de convênio, contrato de repasse ou instrumento congênere com objeto definido (artigo 2º, § 7º, da Lei nº 9.715/1998)',
                    tipoValor: "Arrecadado no Mês",
                    tipoRodape: 'Total das Transferências de convênio, contrato de repasse ou instrumento congênere com objeto definido (C)']
    break;
    case '4':
      tipoValues = [tipoCabecalho: 'Deduções das Despesas com Transferências às Instituições de Direito Público Interno (artigo 7º da Lei nº 9.715/1998)',
                    tipoValor: "Deduções do Mês",
                    tipoRodape: 'Total das Deduções das Despesas com Transferências às Instituições de Direito Público Interno (D)']
    break;
    case '4.5':
      tipoValues = [tipoCabecalho: 'Base de Cálculo do PASEP ( E = A - B - C - D)',
                    tipoValor: "",
                    tipoRodape: 'PASEP devido ( G = E x F)']
    break;
    case '5':
      tipoValues = [tipoCabecalho: 'Transferências que Sofrem Retenção ao PASEP na Fonte pela Secretaria do Tesouro Nacional - STN (artigo 2º, § 6º, da Lei nº 9.715/1988)',
                    tipoValor: "Arrecadado no Mês",
                    tipoRodape: 'Total das Transferências que Sofrem Retenção ao PASEP na Fonte pela STN (H)']
    break;
  }
  retornar tipoValues
}


criterio = "exercicio.ano = $p_exercicio and mes = $p_mes"

if(p_entidades.size() != 0) {
  criterio += " and entidade.id in (${p_entidades.join(',')})"
}

dadosMovimentacaoBalanceteMensalReceita = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(
  campos: "exercicio(ano), entidade(id, nome), mes, valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio(situacao, deducaoReceita(descricao)), receita(numero, natureza(numero, descricao, nivel, naturezaReceitaPai(numero))), recurso(numero, descricao),naturezaNivel1(tipo,nivel,descricao,numero), naturezaNivel2(tipo,nivel,descricao,numero), naturezaNivel3(tipo,nivel,descricao,numero), naturezaNivel4(tipo,nivel,descricao,numero), naturezaNivel5(tipo,nivel,descricao,numero), naturezaNivel6(tipo,nivel,descricao,numero), naturezaNivel7(tipo,nivel,descricao,numero), naturezaNivel8(tipo,nivel,descricao,numero), naturezaNivel9(tipo,nivel,descricao,numero), naturezaNivel10(tipo,nivel,descricao,numero)",
  criterio: criterio,
  ordenadao: "receita.natureza.numero, recurso.numero"
)

//TIPO 01, TIPO 02 e TIPO 03
percorrer(dadosMovimentacaoBalanceteMensalReceita) { itemBalanceteReceita ->

  //? @CON-126942: Criação de regra para recursos do RPPS
  recurso = itemBalanceteReceita.recurso.numero
  if(mapConfigSTN[recurso] && mapConfigSTN[recurso].fonteDestinacao in listaRecursosRPPS){ continuar() }

  rubrica = itemBalanceteReceita.receita.natureza.numero
  codigoRubrica = rubrica.subTexto(0,1)+'.'+rubrica.subTexto(1,1)+'.'+rubrica.subTexto(2,1)+'.'+rubrica.subTexto(3,1)+'.'+rubrica.subTexto(4,2)+'.'+rubrica.subTexto(6,1)+'.'+rubrica.subTexto(7,1)+'.'+rubrica.subTexto(8,2)+'.'+rubrica.subTexto(10,2)+'.'+rubrica.subTexto(12,2)
  descricaoRubrica = itemBalanceteReceita.receita.natureza.descricao

  if((itemBalanceteReceita.valorRealizado >= 0 && itemBalanceteReceita.valorRealizado != 0) && (rubrica.subTexto(0,1) in ['1','7'] || rubrica.subTexto(0,2) in ['24'])){
    tipo = '1'
    tipoCabecalho = retornarDescricaoERodape(tipo).tipoCabecalho
    tipoRodape = retornarDescricaoERodape(tipo).tipoRodape
    tipoValor = retornarDescricaoERodape(tipo).tipoValor
    chave = [rubrica: itemBalanceteReceita.receita.natureza.numero, tipo: tipo]
    if(!mapaLinha[chave]){
      mapaLinha[chave] = [
        tipo: tipo,
        tipoValor: tipoValor,
        tipoCabecalho: tipoCabecalho,
        tipoRodape: tipoRodape,
        codigo: codigoRubrica,
        descricao: descricaoRubrica,
        valor: itemBalanceteReceita.valorRealizado,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        entidade: entidade,
        consolidado: p_consolidado]
    }else{
      mapaLinha[chave] << [valor: mapaLinha[chave].valor+itemBalanceteReceita.valorRealizado]
    }
  }

  if(itemBalanceteReceita.valorRealizado < 0 && (rubrica.subTexto(0,1) in ['1','2','3','5','6','8','9']) && rubrica.subTexto(0,2) != '23'){
    valor = itemBalanceteReceita.valorRealizado*(-1)
    tipo = '2'
    tipoValor = retornarDescricaoERodape(tipo).tipoValor
    tipoCabecalho = retornarDescricaoERodape(tipo).tipoCabecalho
    tipoRodape = retornarDescricaoERodape(tipo).tipoRodape
    chave = [rubrica: itemBalanceteReceita.receita.natureza.numero, tipo: tipo]
    if(!mapaLinha[chave]){
      mapaLinha[chave] = [
        tipo: tipo,
        tipoValor: tipoValor,
        tipoCabecalho: tipoCabecalho,
        tipoRodape: tipoRodape,
        codigo: codigoRubrica,
        descricao: descricaoRubrica,
        valor: valor,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        entidade: entidade,
        consolidado: p_consolidado]
    }else{
      mapaLinha[chave] << [valor: mapaLinha[chave].valor+valor]
    }
  }

  if((itemBalanceteReceita.valorRealizado >= 0 && itemBalanceteReceita.valorRealizado != 0) && 
      rubrica.subTexto(0,6) in ['171750','171751','171752','171753','171754','171799','172450','172451','172499','173200','173250','173251','173299',
                                '174150','174151','174199','176150','176151','176199','241450','241451','241452','241453','241454','241499','242250',
                                '242251','242252','242253','242254','242299','243250','243251','243252','243299','244150','244151']){
    tipo = '3'
    tipoValor = retornarDescricaoERodape(tipo).tipoValor
    tipoCabecalho = retornarDescricaoERodape(tipo).tipoCabecalho
    tipoRodape = retornarDescricaoERodape(tipo).tipoRodape
    chave = [rubrica: itemBalanceteReceita.receita.natureza.numero, tipo: tipo]
    if(!mapaLinha[chave]){
      mapaLinha[chave] = [
        tipo: tipo,
        tipoValor: tipoValor,
        tipoCabecalho: tipoCabecalho,
        tipoRodape: tipoRodape,
        codigo: codigoRubrica,
        descricao: descricaoRubrica,
        valor: itemBalanceteReceita.valorRealizado,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        entidade: entidade,
        consolidado: p_consolidado]
    }else{
      mapaLinha[chave] << [valor: mapaLinha[chave].valor+itemBalanceteReceita.valorRealizado]
    }
  }

}


criterioMovEmpenho = "exercicio.ano = $p_exercicio and dataMovimentacao >= ${dataIni.format('yyyy-MM-dd')} and dataMovimentacao <= ${dataFin.format('yyyy-MM-dd')}"

if(p_credores){
  criterioMovEmpenho+= " and credor.id in ($p_credores)"
}

if(p_credores){
  criterioDespesas = criterio + " and empenho.credor.id in ($p_credores)"
}else{
  criterioDespesas = criterio
}


//? @CON-126942: Criação de regra para busca paginada das entidades
for(entidade in listEntidades) {

  criterioMovEmpenhoEntidade = criterioMovEmpenho.concat(" and entidade.id = $entidade")

  //Tipo 4, 2ª Union, 3 ª Union, 5ª Union e 6ª Union
  dadosMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho.busca(
    campos: "id, tipoRegistro, dataMovimentacao, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorSubempenhadoBruto, valorSubempenhadoAnulado, valorEmLiquidadoBruto, valorEmLiquidadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado, anoOrigemRestosPagar, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados, exercicio(ano), naturezaDespesaEmpenho(numero,descricao), despesa(natureza(numero,descricao)), empenho(numero,credor(id,camposAdicionais(padrao(entDirPubInterno))))",
    criterio: criterioMovEmpenhoEntidade
  )

  percorrer(dadosMovimentacaoContabilEmpenho) { itemEmpenho ->

    rubrica = itemEmpenho.despesa.natureza.numero
    codigoRubrica = rubrica.subTexto(0,1)+'.'+rubrica.subTexto(1,1)+'.'+rubrica.subTexto(2,1)+'.'+rubrica.subTexto(3,1)+'.'+rubrica.subTexto(4,2)+'.'+rubrica.subTexto(6,2)+'.'+rubrica.subTexto(8,2)+'.'+rubrica.subTexto(10,2)+'.'+rubrica.subTexto(12,2)+'.'+rubrica.subTexto(14,2)
    //@.@.@.@.@@.@@.@@.@@.@@
    descricaoRubrica = itemEmpenho.despesa.natureza.descricao
    tipo = '4'
    tipoValor = retornarDescricaoERodape(tipo).tipoValor
    tipoCabecalho = retornarDescricaoERodape(tipo).tipoCabecalho
    tipoRodape = retornarDescricaoERodape(tipo).tipoRodape

    //No Desktop, 1 = Sim, 2 = Não, no cloud, agora é, 1 = Não, 2 = Sim
    entDirPubInterno = itemEmpenho.empenho?.credor?.camposAdicionais?.padrao?.entDirPubInterno?.valor

    chave = [rubrica: itemEmpenho.despesa.natureza.numero, tipo: tipo]
    valorUnion2 = itemEmpenho.valorPagoRestosPagarNaoProcessados-itemEmpenho.valorPagoAnuladoRestosPagarNaoProcessados

    if(rubrica.subTexto(0,4) in ['3320','3322','3330','3331','3332','3340','3342','4420','4430','4440','4442','4530','4540'] && 
       valorUnion2 != 0 && entDirPubInterno != '1'){
      if(!mapaLinha[chave]){
        mapaLinha[chave] = [
          tipo: tipo,
          tipoValor: tipoValor,
          tipoCabecalho: tipoCabecalho,
          tipoRodape: tipoRodape,
          codigo: codigoRubrica,
          descricao: descricaoRubrica,
          valor: valorUnion2,
          siaficIdentificacao: siaficIdentificacao,
          listaAssinaturas: listaAssinaturas,
          entidade: entidade,
          consolidado: p_consolidado]
      }else{
        mapaLinha[chave] << [valor: mapaLinha[chave].valor+valorUnion2]
      }
    }

    valorUnion3 = itemEmpenho.valorPagoRestosPagarProcessados - itemEmpenho.valorPagoAnuladoRestosPagarProcessados
    if(rubrica.subTexto(0,4) in ['3320','3322','3330','3331','3332','3340','3342','4420','4430','4440','4442','4530','4540'] && 
       valorUnion3 != 0 && entDirPubInterno != '1'){
      if(!mapaLinha[chave]){
        mapaLinha[chave] = [
          tipo: tipo,
          tipoValor: tipoValor,
          tipoCabecalho: tipoCabecalho,
          tipoRodape: tipoRodape,
          codigo: codigoRubrica,
          descricao: descricaoRubrica,
          valor: valorUnion3,
          siaficIdentificacao: siaficIdentificacao,
          listaAssinaturas: listaAssinaturas,
          entidade: entidade,
          consolidado: p_consolidado]
      }else{
        mapaLinha[chave] << [valor: mapaLinha[chave].valor+valorUnion3]
      }
    }

    //Union 5, se parece com a 2
    valorUnion5 = itemEmpenho.valorPagoRestosPagarNaoProcessados-itemEmpenho.valorPagoAnuladoRestosPagarNaoProcessados
    if(rubrica.subTexto(0,6) in ['317170','337170','447170'] && 
       valorUnion5 != 0 && deduz_consorcio == 'S' && entDirPubInterno != '1'){
      if(!mapaLinha[chave]){
        mapaLinha[chave] = [
          tipo: tipo,
          tipoValor: tipoValor,
          tipoCabecalho: tipoCabecalho,
          tipoRodape: tipoRodape,
          codigo: codigoRubrica, 
          descricao: descricaoRubrica,
          valor: valorUnion5,
          siaficIdentificacao: siaficIdentificacao,
          listaAssinaturas: listaAssinaturas,
          entidade: entidade,
          consolidado: p_consolidado]
      }else{
        mapaLinha[chave] << [valor: mapaLinha[chave].valor+valorUnion5]
      }
    }

    //Union 6, se parece com a 3
    valorUnion6 = itemEmpenho.valorPagoRestosPagarProcessados - itemEmpenho.valorPagoAnuladoRestosPagarProcessados
    if(rubrica.subTexto(0,6) in ['317170','337170','447170'] && 
       valorUnion6 != 0 && deduz_consorcio == 'S' && entDirPubInterno != '1'){
      if(!mapaLinha[chave]){
        mapaLinha[chave] = [
          tipo: tipo,
          tipoValor: tipoValor,
          tipoCabecalho: tipoCabecalho,
          tipoRodape: tipoRodape,
          codigo: codigoRubrica,
          descricao: descricaoRubrica,
          valor: valorUnion6,
          siaficIdentificacao: siaficIdentificacao,
          listaAssinaturas: listaAssinaturas,
          entidade: entidade,
          consolidado: p_consolidado]
      }else{
        mapaLinha[chave] << [valor: mapaLinha[chave].valor+valorUnion6]
      }
    }

  }

  criterioDespesasEntidade = criterioDespesas.concat(" and entidade.id = $entidade")

  //Tipo 4, 4ª Union, e 1 ª Union pega algumas despesas de um determinado grupo, em valorPago
  dadosMovimentacaoBalanceteMensalDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa.busca(
    campos: "exercicio(ano), entidade(id, nome), empenho(credor(id,camposAdicionais(padrao(entDirPubInterno)))), despesa(id, numero, organograma(numero),natureza(numero,descricao,tipo)), organograma(numero), recurso(numero), valorPago, valorLiquidado, valorEmpenhado, valorEmLiquidado, valorBloqueado, valorAlteracao, valorPrevisto, tipoRegistro, mes,naturezaNivel1(tipo,nivel,descricao,numero), naturezaNivel2(tipo,nivel,descricao,numero), naturezaNivel3(tipo,nivel,descricao,numero), naturezaNivel4(tipo,nivel,descricao,numero), naturezaNivel5(tipo,nivel,descricao,numero), naturezaNivel6(tipo,nivel,descricao,numero), naturezaNivel7(tipo,nivel,descricao,numero), naturezaNivel8(tipo,nivel,descricao,numero), naturezaNivel9(tipo,nivel,descricao,numero), naturezaNivel10(tipo,nivel,descricao,numero)",
    criterio: criterioDespesasEntidade
  )

  percorrer(dadosMovimentacaoBalanceteMensalDespesa) { itemDespesa ->

    rubrica = itemDespesa.despesa.natureza.numero
    codigoRubrica = rubrica.subTexto(0,1)+'.'+rubrica.subTexto(1,1)+'.'+rubrica.subTexto(2,1)+'.'+rubrica.subTexto(3,1)+'.'+rubrica.subTexto(4,2)+'.'+rubrica.subTexto(6,2)+'.'+rubrica.subTexto(8,2)+'.'+rubrica.subTexto(10,2)+'.'+rubrica.subTexto(12,2)+'.'+rubrica.subTexto(14,2)
    //@.@.@.@.@@.@@.@@.@@.@@
    descricaoRubrica = itemDespesa.despesa.natureza.descricao
    tipo = '4'
    tipoValor = retornarDescricaoERodape(tipo).tipoValor
    tipoCabecalho = retornarDescricaoERodape(tipo).tipoCabecalho
    tipoRodape = retornarDescricaoERodape(tipo).tipoRodape

    //No Desktop, 1 = Sim, 2 = Não, no cloud, agora é, 1 = Não, 2 = Sim
    entDirPubInterno = itemDespesa.empenho?.credor?.camposAdicionais?.padrao?.entDirPubInterno?.valor

    chave = [rubrica: itemDespesa.despesa.natureza.numero, tipo: tipo]
    //4ª Union
    if(rubrica.subTexto(0,6) in ['317170', '337170','447170'] && entDirPubInterno != '1' && deduz_consorcio == 'S'){
      valorUnion4 = itemDespesa.valorPago
      if(valorUnion4 > 0){ //Só insere registro caso a despesa em si possuir um valor pago
        if(!mapaLinha[chave]){
          mapaLinha[chave] = [
            tipo: tipo,
            tipoValor: tipoValor,
            tipoCabecalho: tipoCabecalho,
            tipoRodape: tipoRodape,
            codigo: codigoRubrica,
            descricao: descricaoRubrica,
            valor: itemDespesa.valorPago,
            siaficIdentificacao: siaficIdentificacao,
            listaAssinaturas: listaAssinaturas,
            entidade: entidade,
            consolidado: p_consolidado]
        }else{
          mapaLinha[chave] << [valor: mapaLinha[chave].valor+itemDespesa.valorPago]
        }
      }
    }

    //1ª Union
    if(rubrica.subTexto(0,4) in ['3320','3322','3330','3331','3332','3340','3342','4420','4430','4440','4442','4530','4540'] && 
       entDirPubInterno != '1'){ //1 = NÃO | 2 = SIM
      valorUnion1 = itemDespesa.valorPago
      if(valorUnion1 > 0){ //Só insere registro caso a despesa em si possuir um valor pago
        if(!mapaLinha[chave]){
          mapaLinha[chave] = [
            tipo: tipo,
            tipoValor: tipoValor,
            tipoCabecalho: tipoCabecalho,
            tipoRodape: tipoRodape,
            codigo: codigoRubrica,
            descricao: descricaoRubrica,
            valor: itemDespesa.valorPago,
            siaficIdentificacao: siaficIdentificacao,
            listaAssinaturas: listaAssinaturas,
            entidade: entidade,
            consolidado: p_consolidado]
        }else{
          mapaLinha[chave] << [valor: mapaLinha[chave].valor+itemDespesa.valorPago]
        }
      }
    }

  }

}


//Tipo 4.5 "Base de Cálculo do PASEP ( E = A - B - C - D) "
A = 0; B = 0; C = 0; D =0;
for(map in mapaLinha){
  switch(map?.key?.tipo){
    case '1': A += map.value.valor; break;
    case '2': B += map.value.valor; break;
    case '3': C += map.value.valor; break;
    case '4': D += map.value.valor; break;
  }
}
chave = [rubrica: '', tipo: '4.5']
totalizador = (A - B - C - D)
pasepDevido = totalizador * 0.01
mapaLinha[chave] = [
  tipo: '4.5',
  tipoValor: retornarDescricaoERodape('4.5').tipoValor,
  tipoCabecalho: retornarDescricaoERodape('4.5').tipoCabecalho,
  tipoRodape: retornarDescricaoERodape('4.5').tipoRodape,
  codigo: '(x) Alíquota de contribuilção ao PASEP (F)',
  descricao: '',
  valor: 0,
  basePasep: totalizador,
  pasepDevido: pasepDevido,
  siaficIdentificacao: siaficIdentificacao,
  listaAssinaturas: listaAssinaturas,
  entidade: entidade,
  consolidado: p_consolidado,
]
///FIM 4.5 BASE PASEP / DEVIDO


/*************************************************
****************TIPO 5 | SUBTIPOS ****************
*************************************************/

dadosMovimentacaoContabilReceita = Dados.contabilidade.v1.movimentacaoContabilReceita.busca(
  campos: "entidade(id), mes, dataMovimentacao, bimestre, trimestre, quadrimestre, semestre, tipoRegistro, valorOrcado, valorOrcadoDeducao, valorAlteracaoReceitaImpactoAumentativo, valorAlteracaoDeducaoImpactoAumentativo, valorAlteracaoReceitaImpactoDiminutivo, valorAlteracaoDeducaoImpactoDiminutivo, valorArrecadado, valorArrecadadoAnulado, valorArrecadadoDeducao, valorArrecadadoAnuladoDeducao, valorDevolucaoReceita, valorArrecadadoRetencaoLiquidacao, valorAnuladoArrecadadoRetencaoLiquidacao, valorArrecadadoRetencaoPagamento, valorAnuladoArrecadadoRetencaoPagamento, valorArrecadadoRetencaoTotal, valorAnuladoArrecadadoRetencaoTotal, exercicio(ano), naturezaReceita(numero, descricao,tipo), receita(natureza(descricao, numero)), recurso(id,numero)",
  criterio: criterio
)

percorrer(dadosMovimentacaoContabilReceita) { itemContabilReceita ->

  //? @CON-126942: Criação de regra para recursos do RPPS
  recurso = itemContabilReceita.recurso.numero
  if(mapConfigSTN[recurso] && mapConfigSTN[recurso].fonteDestinacao in listaRecursosRPPS){ continuar() }

  if(itemContabilReceita.valorArrecadado == itemContabilReceita.valorArrecadadoAnulado){
    return
  }else{
    valorArrecadado = itemContabilReceita.valorArrecadado - itemContabilReceita.valorArrecadadoAnulado
    valorArrecadadoDeducao = itemContabilReceita.valorArrecadadoDeducao - itemContabilReceita.valorArrecadadoAnuladoDeducao
  }

  tipo = '5'
  tipoValor = retornarDescricaoERodape(tipo).tipoValor
  tipoCabecalho = retornarDescricaoERodape(tipo).tipoCabecalho
  tipoRodape = retornarDescricaoERodape(tipo).tipoRodape
  rubrica = itemContabilReceita.receita.natureza.numero
  codigoRubrica = rubrica.subTexto(0,1)+'.'+rubrica.subTexto(1,1)+'.'+rubrica.subTexto(2,1)+'.'+rubrica.subTexto(3,1)+'.'+rubrica.subTexto(4,2)+'.'+rubrica.subTexto(6,1)+'.'+rubrica.subTexto(7,1)+'.'+rubrica.subTexto(8,2)+'.'+rubrica.subTexto(10,2)+'.'+rubrica.subTexto(12,2)
  descricaoRubrica = itemContabilReceita.receita.natureza.descricao

  chave = [rubrica: itemContabilReceita.receita.natureza.numero, tipo: tipo]
  retidoCampoAdc = itemContabilReceita.receita.natureza?.camposAdicionais?.padrao?.pasepRetidoFonte

  //Union 1
  if(rubrica.subTexto(0,7) in ['1711511','1711512','1711513','1711520','1711550','1712500','1712510','1712521','1712522','1712523','1712524','1712990','1719510','1719580','1719990','1721520','1721530'] && 
     itemContabilReceita.naturezaReceita.tipo == 'ANALITICO' && retidoCampoAdc?.valor != '2'){ //Caso for diferente de "Sim(2)", ou em branco
    if(!mapaLinha[chave]){
      mapaLinha[chave] = [
        tipo: tipo,
        tipoValor: tipoValor,
        tipoCabecalho: tipoCabecalho,
        tipoRodape: tipoRodape,
        codigo: codigoRubrica,
        descricao: descricaoRubrica,
        valor: valorArrecadado,
        pasepDevido: pasepDevido,,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        entidade: entidade,
        consolidado: p_consolidado]
    }else{
      mapaLinha[chave] << [valor: mapaLinha[chave].valor+valorArrecadado]
    }
  }

  //Union 2
  if(rubrica.subTexto(0,7) in ['1711511','1711520','1712521','1719510', '1721520','1721530','1719990'] && 
     itemContabilReceita.naturezaReceita.tipo == 'ANALITICO' && retidoCampoAdc?.valor != '2'){
    if(!mapaLinha[chave]) {
      mapaLinha[chave] = [
        tipo: tipo,
        tipoValor: tipoValor,
        tipoCabecalho: tipoCabecalho,
        tipoRodape: tipoRodape,
        codigo: codigoRubrica,
        descricao: descricaoRubrica,
        valor: valorArrecadadoDeducao*(-1),
        pasepDevido: pasepDevido,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        entidade: entidade,
        consolidado: p_consolidado]
    }else{
      mapaLinha[chave] << [valor: mapaLinha[chave].valor+valorArrecadadoDeducao*(-1)]
    }
  }

  //Union 3, parecida com a 1, muda o valor do campo adicional para a receita
  if(rubrica.subTexto(0,7) in ['1711511','1711512','1711513','1711520','1711550','1712500','1712510','1712521','1712522','1712523','1712524','1712990','1719510','1719580','1719990','1721520','1721530'] && 
     itemContabilReceita.naturezaReceita.tipo == 'ANALITICO' && retidoCampoAdc?.valor == '2'){
    if(!mapaLinha[chave]){
      mapaLinha[chave] = [
        tipo: tipo,
        tipoValor: tipoValor,
        tipoCabecalho: tipoCabecalho,
        tipoRodape: tipoRodape,
        codigo: codigoRubrica,
        descricao: descricaoRubrica,
        valor: valorArrecadado,
        pasepDevido: pasepDevido,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        entidade: entidade,
        consolidado: p_consolidado]
    }else{
      mapaLinha[chave] << [valor: mapaLinha[chave].valor+valorArrecadado]
    }
  }

  //Union 4, parecida com a 2, muda o valor do campo adicional para a receita
  if(rubrica.subTexto(0,7) in ['1711511','1711520','1712521','1719510','1721520','1721530','1719990'] && 
     itemContabilReceita.naturezaReceita.tipo == 'ANALITICO' && retidoCampoAdc?.valor == '2'){
    if(!mapaLinha[chave]){
      mapaLinha[chave] = [
        tipo: tipo,
        tipoValor: tipoValor,
        tipoCabecalho: tipoCabecalho,
        tipoRodape: tipoRodape,
        codigo: codigoRubrica,
        descricao: descricaoRubrica,
        valor: valorArrecadadoDeducao*(-1),
        pasepDevido: pasepDevido,
        siaficIdentificacao: siaficIdentificacao,
        listaAssinaturas: listaAssinaturas,
        entidade: entidade,
        consolidado: p_consolidado]
    }else{
      mapaLinha[chave] << [valor: mapaLinha[chave].valor+valorArrecadadoDeducao*(-1)]
    }
  }

}

//* @CON-125934 - ajustar o quadro conforme chamado 
mapaLinha.findAll{it.key.tipo == '5'}.each{ kk,vv -> 
  def dado = mapaLinha.find{el -> el.key.tipo == '2' && el.key.rubrica == kk.rubrica}
  if(dado){
    mapaLinha[kk].valor = vv.valor - dado.value.valor
  }
}

//Fazendo imprimir mesmo que "em branco", isto precisa ser no final, antes dos inserts
listaTipos = mapaLinha.keySet()?.tipo
listaTipos?.unique()
intervalo = []
intervalo << '1';intervalo << '2';intervalo << '3';intervalo << '4';intervalo << '4.5';intervalo << '5';
percorrer(intervalo){
  println item
  if(!listaTipos.contains(item)){ 
    chave = [rubrica: '', tipo: item]
    mapaLinha[chave] = [
      tipo: item.toString(),
      tipoValor: retornarDescricaoERodape(item).tipoValor.toString(),
      tipoCabecalho: retornarDescricaoERodape(item).tipoCabecalho.toString(),
      tipoRodape: retornarDescricaoERodape(item).tipoRodape.toString(),
      codigo: ' ',
      descricao: ' ',
      valor: 0.0,
      pasepDevido: pasepDevido,
      siaficIdentificacao: siaficIdentificacao,
      listaAssinaturas: listaAssinaturas,
      entidade: entidade,
      consolidado: p_consolidado
    ]
  }
}

for(map in mapaLinha){
  fonte.inserirLinha(map.value)
}

retornar fonte;