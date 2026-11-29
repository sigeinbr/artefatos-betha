utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

entradasSaida = { tipo, valor ->
  if(tipo == "NEGATIVO"){
    valor = (valor*-1)
  }
  retornar valor
}


esquema = [
  banco            : Esquema.caracter,
  bancoNome        : Esquema.caracter,
  agencia          : Esquema.caracter,
  agenciaDigito    : Esquema.caracter,
  conta            : Esquema.caracter,
  contaDigito      : Esquema.caracter,
  recursoNumero    : Esquema.caracter,
  recursoDesc      : Esquema.caracter,
  saldoAnterior    : Esquema.numero,
  entradas         : Esquema.numero,
  saidas           : Esquema.numero,
  saldoAtual       : Esquema.numero,
  listaAssinaturas : Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  totalSaldoAnterior         : Esquema.numero,
  totalEntradas              : Esquema.numero,
  totalSaidas                : Esquema.numero,
  totalSaldoAtual            : Esquema.numero,
  totalContaCorrente         : Esquema.numero,
  totalContaPoupanca         : Esquema.numero,
  totalContaSalario          : Esquema.numero,
  totalReceitaOrcamentaria   : Esquema.numero,
  totalReceitaExtra          : Esquema.numero,
  totalDevolucaoReceita      : Esquema.numero,
  totalSaques                : Esquema.numero,
  totalDespesasOrcamentarias : Esquema.numero,
  totalDespesasExtras        : Esquema.numero,
  totalDepositos             : Esquema.numero,
  totalOutrasSaidas          : Esquema.numero,
  totalOutrasEntradas        : Esquema.numero,
  somaSaidas                 : Esquema.numero,
  somaEntradas               : Esquema.numero,
  dataInicial                : Esquema.caracter,
  dataFinal			 : Esquema.caracter,
  saldoQuePassa              : Esquema.numero,
  siaficIdentificacao        : Esquema.caracter
];

fonteDinamica = Dados.dinamico.v2.novo(esquema)

idEntidade        = parametros.entidade.valor;
p_agruparRecursos = parametros.agruparRecursos.valor;
//p_data            = parametros.p_data.valor?:nulo;
dataInicial       = parametros.dataInicial.valor;
dataFinal         = parametros.dataFinal.valor;
pDataInicial      = parametros.dataInicial.valor.formatar("yyyy-MM-dd");
pDataFinal        = parametros.dataFinal.valor.formatar("yyyy-MM-dd");
dataInicialFormat = parametros.dataInicial.valor.formatar('dd/MM/yyyy');
dataFinalFormat   = parametros.dataFinal.valor.formatar('dd/MM/yyyy');
anoInicial        = pDataInicial.subTexto(0,4);
anoFinal          = pDataFinal.subTexto(0,4)
pOrganograma      = parametros.organograma.selecionados
pGrupoRecurso     = parametros.grupoRecurso.selecionado
pRecurso          = parametros.recurso.selecionados
codigoAssinatura  = parametros.codigoAssinatura?.valor?:nulo;

if(anoInicial != anoFinal){
suspender "As datas devem pertencer ao mesmo exercício!"
}

/*VARIAVEIS PARA RELATÓRIO*/
mapRecursos = [:];
mapaSaldoContas = [:];
mapContasBancarias = [:];
def listDespesasExtra = [].toSet();

def parametroData = [ "dataInicial": pDataInicial,
                      "dataFinal"  : pDataFinal ]

totalContaCorrente         = 0.0;
totalContaPoupanca         = 0.0;
totalContaSalario          = 0.0;
totalReceitaOrcamentaria   = 0.0;
totalReceitaExtra          = 0.0;
totalDevolucaoReceita      = 0.0;
totalSaques                = 0.0;
totalDespesasOrcamentarias = 0.0;
totalDespesasExtras        = 0.0;
totalDepositos             = 0.0;
totalOutrasSaidas          = 0.0;
totalOutrasEntradas        = 0.0;


/*LISTA ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)


// @CON-98756: Lógica para efetuar a busca das tabelas externas armazenando em memória, com o objetivo de melhorar a performance da saldosDisponibilidadeRecursos
fonteContasBancarias = Dados.contabilidade.v1.contasBancariasEntidades;
camposContasBancarias = "id, descricao, conta(id,numero,digito), conta.banco(id,nome,numeroBanco), conta.agencia(id,nome,numeroAgencia,digitoAgencia)";
filtroContasBancarias = "entidade.id = $idEntidade";

dadosContasBancariasEntidades = fonteContasBancarias.busca(campos: camposContasBancarias, criterio: filtroContasBancarias);

for(ctbe in dadosContasBancariasEntidades) {

  if(!mapContasBancarias[ctbe.id]){
    mapContasBancarias[ctbe.id] = [
      descricao: ctbe.descricao,
      idConta: ctbe.conta.id,
      numeroConta: ctbe.conta.numero,
      digitoConta: ctbe.conta.digito,
      idBanco: ctbe.conta.banco.id,
      nomeBanco: ctbe.conta.banco.nome,
      numeroBanco: ctbe.conta.banco.numeroBanco,
      idAgencia: ctbe.conta.agencia.id,
      nomeAgencia: ctbe.conta.agencia.nome,
      numeroAgencia: ctbe.conta.agencia.numeroAgencia,
      digitoAgencia: ctbe.conta.agencia.digitoAgencia
    ]
  }

}

if (pOrganograma) {
idsContaOrg = []
  fonteContaOrganograma = Dados.contabilidade.v1.contaBancariaEntidadeExercicioOrganograma;
  mapContasBancarias.keySet().collate(100).each { listIds ->
    filtroContaOrganograma = "organograma.id in (${pOrganograma.join(",")}) and contaBancariaExercicio.contaBancariaEntidade.id in (${listIds.join(",")})"
    fonteContaOrganograma.busca(criterio: filtroContaOrganograma,campos: "organograma(id, numero), contaBancariaExercicio(contaBancariaEntidade(id))").each { item ->
      idsContaOrg += item.contaBancariaExercicio.contaBancariaEntidade.id
    }
  }
  mapContasBancarias = mapContasBancarias.findAll { it.key in idsContaOrg }
}


fonteRecursos = Dados.contabilidade.v1.recursos;
camposRecursos = "id, numero, descricao, tipo, superavitFinanceiro";
filtroRecursos = "configuracao.exercicios = $anoInicial";

dadosRecursos = fonteRecursos.busca(campos: camposRecursos, criterio: filtroRecursos)

for(recurso in dadosRecursos) {

  if(!mapRecursos[recurso.id]){
    mapRecursos[recurso.id] = [
      numero: recurso.numero,
      descricao: recurso.descricao,
      superavitFinanceiro: recurso.superavitFinanceiro,
      tipo: recurso.tipo
    ]
  }

}


fonteMovFinanceiras = Dados.tesouraria.v1.movimentacoes.financeiras;
// OTIMIZAÇÃO: removidos os campos idRegistro, contaBancariaEntidade.id, recurso(id, numero) e
// retencaoExercicio.retencao.tipo da busca principal. Nenhum deles é lido no loop de totalizadores
// abaixo (a quebra por conta/recurso vem de outra fonte, saldosDisponibilidadeRecursos) — exceto
// retencaoExercicio.retencao.tipo, que É necessário, mas só para uma pequena fração dos registros
// (PAGAMENTO_RETENCAO/LIQUIDACAO_RETENCAO/DESPESA_EXTRA_RETENCAO e suas anulações). Fazer esse join
// para TODO o histórico de movimentações financeiras do exercício é o custo mais provável do timeout
// ("O tempo limite de execução da fonte foi atingido"). Por isso ele foi retirado daqui e passou a
// ser resolvido em lote, só para os registros que realmente precisam, no bloco após o loop de períodos
// (mesmo padrão já usado abaixo para Despesa Extra com retenção total).
// retencaoExercicio.retencao.tipo voltou para a busca principal: a resolução em lote (busca separada
// nesta mesma fonte com "id in (...)") era recusada com "Verifique os filtros e ordenações informados"
// (HTTP 400 por trás), enquanto esta busca, filtrada por período, executa normalmente. Não foi possível
// determinar se a recusa vinha do filtro por id ou do join de retenção no campos daquela busca.
camposMovFinanceiras = "id, data, valor, fator, tipoRegistro, tipoRegistroDetalhado, retencaoExercicio.retencao.tipo";
// REVERTIDO (erro "Verifique os filtros e ordenações informados"): a lista explícita
// "tipoRegistro in ('SAQUE','DEPOSITO',...)" foi montada a partir dos case do switch abaixo, que
// misturam valores de tipoRegistro com valores de tipoRegistroDetalhado (ver o bloco comentado logo
// após o switch, que testa tipoRegistro.key contra LIQUIDACAO_RETENCAO / ANULACAO_PAGAMENTO_RETENCAO).
// Um único valor inexistente no enum de tipoRegistro invalida o criterio inteiro. Voltando ao filtro
// original, que usa um único valor comprovadamente válido. Os tipos não tratados continuam caindo no
// default do switch e sendo ignorados, então o resultado do relatório é o mesmo.
filtroMovFinanceiras = "entidade.id = $idEntidade and exercicio.ano = $anoInicial and tipoRegistro not in ('AJUSTE_RECURSO')"


fonteSaldosDispRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
camposSaldosDispRecursos = "saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, recurso.id, contaBancariaEntidade.id, recurso.numero"
filtroSaldosDispRecursos = "entidade.id = $idEntidade";

if (pGrupoRecurso) {
  filtroMovFinanceiras += " and recurso.numero like '$pGrupoRecurso%'"
  filtroSaldosDispRecursos += " and recurso.numero like '$pGrupoRecurso%'"
}
if (pRecurso) {
  filtroMovFinanceiras += " and recurso.numero in ('${pRecurso.join("','")}')"
  filtroSaldosDispRecursos += " and recurso.numero in ('${pRecurso.join("','")}')"
}


//* @TES-18975: Criada regra para busca paginada na fonte de dados
// A paginação desta fonte volta a ser feita SOMENTE por período. A janela foi reduzida de 30 para
// 5 dias para compensar a remoção do lote de contas (ver nota abaixo) e manter cada chamada leve.
// Se ainda ocorrer "O tempo limite de execução da fonte foi atingido", reduza mais este valor
// (ex.: 3 ou 1); se passar a rodar com folga, pode subir gradualmente.
rangeDatas = utilitarios.rangeDate(dataInicial, dataFinal, 5);


// REVERTIDO (erro "Verifique os filtros e ordenações informados"): removido o filtro adicional por
// contaBancariaEntidade.id em lotes. Nesta fonte esse campo até então só era usado em "campos",
// nunca em "criterio" — e nas fontes da plataforma o conjunto de campos filtráveis é um subconjunto
// dos retornáveis, então não há garantia de que ele aceite filtro. O filtro também não era necessário
// para a lógica: o loop abaixo só alimenta totalizadores e não lê conta nenhuma; a quebra por
// conta/recurso vem da saldosDisponibilidadeRecursos, mais adiante. Além disso ele alterava o
// resultado quando o parâmetro organograma vinha preenchido (o mapContasBancarias é reduzido antes),
// restringindo os totalizadores do topo do boletim às contas daquele organograma.

for(periodo in rangeDatas){

  filtroMovFinanceirasPeriodo = filtroMovFinanceiras.concat(" and data >= ${periodo[0]} and data <= ${periodo[1]} ");

  dadosMovFinanceiras = fonteMovFinanceiras.busca(campos: camposMovFinanceiras, criterio: filtroMovFinanceirasPeriodo);

  dadosMovFinanceiras.each{ registro ->

    dataMovimentacaoFonte = registro.data.formatar('yyyy-MM-dd');

    /*totalizadores da parte superior do relatório*/
    //  if(dataMovimentacaoFonte == parametroData){

      switch(registro.tipoRegistro.key) {
        case ["SAQUE"]:
          totalSaques += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2);
        break;
        case ["DEPOSITO"]:
          totalDepositos += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2);
        break;
        case ["DEVOLUCAO_RECEITA"]:
          totalDevolucaoReceita += Numeros.arredonda(registro.valor,2);
        break;
        case ["ARRECADACAO_ORCAMENTARIA","ANULACAO_ARRECADACAO_ORCAMENTARIA"]:
          if(registro.tipoRegistroDetalhado.key in ["ARRECADACAO_ORCAMENTARIA_RECEITA","ARRECADACAO_ORCAMENTARIA_DEDUCAO"]){
            totalReceitaOrcamentaria += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2)
          }else{
            totalReceitaOrcamentaria += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2)
          }
        break;
        case ["ARRECADACAO_EXTRA","ANULACAO_ARRECADACAO_EXTRA"]:
          totalReceitaExtra += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2);
        break;
        case ["PAGAMENTO","ANULACAO_PAGAMENTO","LIQUIDACAO","ANULACAO_LIQUIDACAO"]:

          if(((registro.fator == "NEGATIVO" && registro.tipoRegistroDetalhado.key in ["PAGAMENTO_BAIXA"]) ||
              (registro.fator == "POSITIVO" && registro.tipoRegistroDetalhado.key in ["ANULACAO_PAGAMENTO_BAIXA"])) ||
             ((registro.fator == "NEGATIVO" && registro.tipoRegistroDetalhado.key in ["PAGAMENTO_RETENCAO","LIQUIDACAO_RETENCAO"]) ||
              (registro.fator == "POSITIVO" && registro.tipoRegistroDetalhado.key in ["ANULACAO_LIQUIDACAO_RETENCAO","ANULACAO_PAGAMENTO_RETENCAO"]))) {
            totalDespesasOrcamentarias += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2);
          }

          if((registro.fator == "POSITIVO" && registro.tipoRegistroDetalhado.key in ["PAGAMENTO_RETENCAO","LIQUIDACAO_RETENCAO"]) ||
             (registro.fator == "NEGATIVO" && registro.tipoRegistroDetalhado.key in ["ANULACAO_LIQUIDACAO_RETENCAO","ANULACAO_PAGAMENTO_RETENCAO"])) {
            if(registro.retencaoExercicio?.retencao?.tipo == "ORCAMENTARIA"){
              totalReceitaOrcamentaria += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2);
            }else{
              totalReceitaExtra += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2);
            }
          }

        break;
        case ["DESPESA_EXTRA","ANULACAO_DESPESA_EXTRA"]:
          totalDespesasExtras += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2);
          if(registro.tipoRegistroDetalhado.key in ["DESPESA_EXTRA_RETENCAO","ANULACAO_DESPESA_EXTRA_RETENCAO"]){
            if(registro.retencaoExercicio?.retencao?.tipo == "ORCAMENTARIA"){
              totalReceitaOrcamentaria += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2);
            }else{
              totalReceitaExtra += Numeros.arredonda(entradasSaida(registro.fator,registro.valor),2);
            }
          }
        break;
        case ["AJUSTE_BANCARIO","APLICACAO_BANCARIA","RESGATE_APLICACAO"]:
          if(registro.fator == "POSITIVO"){
            totalOutrasEntradas += Numeros.arredonda(registro.valor,2);
          }else{
            totalOutrasSaidas += Numeros.arredonda(registro.valor,2);
          }
        break;
        case ["TRANSFERENCIA_BANCARIA"]:
          if(registro.tipoRegistroDetalhado.key in ["TRANSFERENCIA_DESTINO"] && registro.fator == "POSITIVO"){
            totalOutrasEntradas += Numeros.arredonda(registro.valor,2);
          }else if(registro.tipoRegistroDetalhado.key in ["TRANSFERENCIA_ORIGEM"] && registro.fator == "NEGATIVO"){
            totalOutrasSaidas += Numeros.arredonda(registro.valor,2);
          }
        break;
      }

    // }
    // fim dos totalizadores

    // faço o calculo das variaveis de cima do relatório e depois não considero mais os valors dos tipos abaixo no relatório, por isso dou um continuar
    // if(registro.tipoRegistro.key in ["ANULACAO_LIQUIDACAO_RETENCAO","ANULACAO_DESPESA_EXTRA_RETENCAO","ANULACAO_PAGAMENTO_RETENCAO","LIQUIDACAO_RETENCAO","DESPESA_EXTRA_RETENCAO"]){
    //   continue;
    // }

  }


  //* @TES-18975: Criada regra para Despesa Extra com retenção total
  fonteDespesasExtras = Dados.contabilidade.v1.despesasExtras;
  camposDespesasExtras = "id, valor, data, paga, numeroCadastro.numero, exercicio.ano, baixa.contaBancariaEntidade.id"
  filtroDespesasExtras = "entidade.id = $idEntidade and exercicio.ano = $anoInicial and paga = true and baixa.data is null"
  filtroDespesasExtrasPeriodo = filtroDespesasExtras.concat(" and (data >= ${periodo[0]} and data <= ${periodo[1]})")

  dadosDespesasExtras = fonteDespesasExtras.busca(campos: camposDespesasExtras, criterio: filtroDespesasExtrasPeriodo)

  listDespesasExtra += dadosDespesasExtras.collect{ it.id };

}

//* @TES-18975: Criada regra para Despesa Extra com retenção total
if(!listDespesasExtra.isEmpty()) {

  // Mesmo risco de tamanho de URI do lote de retenção acima: reduzido de 200 para 50.
  for(ids in listDespesasExtra.collate(50)) {

    fonteClassificacoesDE = Dados.contabilidade.v1.classificacoesDespesasExtras;
    camposClassificacoesDE = "id, valor, despesaExtra.id, despesaExtra.data, despesaExtra.paga, despesaExtra.numeroCadastro.numero"
    filtroClassificacoesDE = "entidade.id = $idEntidade and exercicio.ano = $anoInicial and classificacaoDespesaExtra.retencao.tipo = 'EXTRAORCAMENTARIA'"
    filtroClassificacoesDEIds = filtroClassificacoesDE.concat(" and despesaExtra.id in (${ids.join(',')})")

    dadosClassificacoesDE = fonteClassificacoesDE.busca(campos: camposClassificacoesDE, criterio: filtroClassificacoesDEIds)

    totalReceitaExtra += dadosClassificacoesDE?.sum{ it.valor }?:0

  }

}


for(pag in mapContasBancarias.keySet().collate(100)){

  filtroSaldosDispRecursosContas = filtroSaldosDispRecursos.concat(" and contaBancariaEntidade.id in (${pag.join(",")})");

  dadosSaldosDispRecursos = fonteSaldosDispRecursos.busca(campos: camposSaldosDispRecursos, criterio: filtroSaldosDispRecursosContas, parametros: parametroData);

  for(ft in dadosSaldosDispRecursos) {

    chave = [
      contaId       : ft.contaBancariaEntidade.id,
      banco         : mapContasBancarias[ft.contaBancariaEntidade.id].numeroBanco,
      bancoNome     : mapContasBancarias[ft.contaBancariaEntidade.id].nomeBanco,
      agencia       : mapContasBancarias[ft.contaBancariaEntidade.id].numeroAgencia,
      agenciaDigito : mapContasBancarias[ft.contaBancariaEntidade.id].digitoAgencia,
      conta         : mapContasBancarias[ft.contaBancariaEntidade.id].numeroConta,
      contaDigito   : mapContasBancarias[ft.contaBancariaEntidade.id].digitoConta,
      recursoNumero : p_agruparRecursos == "S" ? mapRecursos[ft.recurso.id].numero : "",
      recursoDesc   : p_agruparRecursos == "S" ? mapRecursos[ft.recurso.id].descricao : ""
    ];

    if(!mapaSaldoContas[chave]){
      mapaSaldoContas[chave] = [
        entradas      : ft.saldoEntrada,
        saidas        : ft.saldoSaida,
        saldoAnterior : ft.saldoAnterior,
        saldoAtual    : ft.saldoAtual
      ]
    }else{
      mapaSaldoContas[chave] << [
        entradas      : mapaSaldoContas[chave].entradas + ft.saldoEntrada,
        saidas        : mapaSaldoContas[chave].saidas + ft.saldoSaida,
        saldoAnterior : mapaSaldoContas[chave].saldoAnterior + ft.saldoAnterior,
        saldoAtual    : mapaSaldoContas[chave].saldoAtual + ft.saldoAtual
      ]
    }

  }

}


/*totalizadores do relatório*/
somaSaidas    = 0.0;
somaEntradas  = 0.0;
somaSaidas    = (Math.abs(totalDespesasOrcamentarias)+ Math.abs(totalDespesasExtras) + Math.abs(totalDevolucaoReceita) + Math.abs(totalDepositos) + Math.abs(totalOutrasSaidas));
somaEntradas  = (totalReceitaOrcamentaria + totalReceitaExtra + totalSaques +  totalOutrasEntradas);
saldoQuePassa = (somaEntradas - somaSaidas);

/*VARIAVEIS PARA RELATÓRIO*/
listaContas = []
totalSaldoAnterior = 0.0;
totalEntradas      = 0.0;
totalSaidas        = 0.0;
totalSaldoAtual    = 0.0;


mapaSaldoContas.sort{ x, y -> x.key.banco <=> y.key.banco ?: x.key.agencia <=> y.key.agencia ?: x.value.conta <=> y.value.conta }
               .each{ a, b ->

  if((b.saldoAnterior != 0 || b.entradas != 0 || b.saidas != 0) && a.conta != ""){

    listaContas << [
      banco         : a.banco,
      bancoNome     : a.bancoNome,
      agencia       : a.agencia,
      agenciaDigito : a.agenciaDigito,
      conta         : a.conta,
      contaDigito   : a.contaDigito,
      recursoNumero : a.recursoNumero,
      recursoDesc   : a.recursoDesc,
      saldoAnterior : b.saldoAnterior,
      entradas      : b.entradas,
      saidas        : b.saidas,
      saldoAtual    : Numeros.arredonda((b.saldoAnterior + (b.entradas - b.saidas)),2)
    ]
    totalSaldoAnterior = Numeros.arredonda((totalSaldoAnterior + b.saldoAnterior),2);
    totalEntradas      = Numeros.arredonda((totalEntradas + b.entradas),2);
    totalSaidas        = Numeros.arredonda((totalSaidas +  b.saidas),2);
    totalSaldoAtual    = Numeros.arredonda((totalSaldoAtual + (b.saldoAnterior + (b.entradas - b.saidas))),2);

  }

}


//deixando os valores positivos
if(totalReceitaOrcamentaria < 0)   { totalReceitaOrcamentaria   = (totalReceitaOrcamentaria*-1) }
if(totalReceitaExtra < 0)          { totalReceitaExtra          = (totalReceitaExtra*-1) }
if(totalDevolucaoReceita < 0)      { totalDevolucaoReceita      = (totalDevolucaoReceita*-1) }
if(totalSaques < 0)                { totalSaques                = (totalSaques*-1) }
if(totalDespesasOrcamentarias < 0) { totalDespesasOrcamentarias = (totalDespesasOrcamentarias*-1) }
if(totalDespesasExtras < 0)        { totalDespesasExtras        = (totalDespesasExtras*-1) }
if(totalDepositos < 0)             { totalDepositos             = (totalDepositos*-1) }
if(totalOutrasSaidas < 0)          { totalOutrasSaidas          = (totalOutrasSaidas*-1) }
if(totalOutrasEntradas < 0)        { totalOutrasEntradas        = (totalOutrasEntradas*-1) }
if(somaSaidas < 0)                 { somaSaidas                 = (somaSaidas*-1) }
if(somaEntradas < 0)               { somaEntradas               = (somaEntradas*-1) }


listaContas.each{ a ->
  fonteDinamica.inserirLinha([
    banco                      : a.banco,
    bancoNome                  : a.bancoNome,
    agencia                    : a.agencia,
    agenciaDigito              : a.agenciaDigito,
    conta                      : a.conta,
    contaDigito                : a.contaDigito,
    recursoNumero              : a.recursoNumero,
    recursoDesc                : a.recursoDesc,
    saldoAnterior              : a.saldoAnterior,
    entradas                   : a.entradas,
    saidas                     : a.saidas,
    saldoAtual                 : Numeros.arredonda((a.saldoAnterior + (a.entradas - a.saidas)),2),
    totalSaldoAnterior         : totalSaldoAnterior,
    totalEntradas              : totalEntradas,
    totalSaidas                : totalSaidas,
    totalSaldoAtual            : totalSaldoAtual,
    totalContaCorrente         : totalContaCorrente,
    totalContaPoupanca         : totalContaPoupanca,
    totalContaSalario          : totalContaSalario,
    totalReceitaOrcamentaria   : totalReceitaOrcamentaria,
    totalReceitaExtra          : totalReceitaExtra,
    totalDevolucaoReceita      : totalDevolucaoReceita,
    totalSaques                : totalSaques,
    totalDespesasOrcamentarias : totalDespesasOrcamentarias,
    totalDespesasExtras        : totalDespesasExtras,
    totalDepositos             : totalDepositos,
    totalOutrasSaidas          : totalOutrasSaidas,
    totalOutrasEntradas        : totalOutrasEntradas,
    somaSaidas                 : somaSaidas,
    somaEntradas               : somaEntradas,
    dataInicial                : dataInicialFormat,
    dataFinal                  : dataFinalFormat,
    saldoQuePassa              : saldoQuePassa,
    listaAssinaturas           : listaAssinaturas,
    siaficIdentificacao        : siaficIdentificacao
  ]);
}

retornar fonteDinamica