// importando um componente
utilitarios = importar "utilitarios_contabil_cloud";

/*
* @aviso: continuar atualizando as
* @CriadoPor: cleber.santos
* @Em 21/05/2019
* @AtualizadoPor: usuario.betha
* @AtualizadoEm: dd/mm/yyyy
* Fonte dinamica responsavel por gerar dados para o relatório relação de subempenho
*/

// array de assinturas
listaAssinaturas = [];


esquema = [
  entidadeId: Esquema.inteiro,
  entidade: Esquema.caracter,
  idEmpenho: Esquema.inteiro,
  idSubEmpenho: Esquema.inteiro,
  valorEmpenhoAnulado: Esquema.numero,
  valorSubEmpenho: Esquema.numero,
  valorSubEmpenhoAnulado: Esquema.numero,
  saldoSubEmpenho: Esquema.numero,
  anoExercicio: Esquema.inteiro,
  numeroEmpenho: Esquema.inteiro,
  dataEmpenho: Esquema.data,
  valorEmpenho: Esquema.numero,
  numeroSubempenho: Esquema.inteiro,
  dataSubEmpenho: Esquema.data,
  credorNome: Esquema.caracter,
  histSubEmp: Esquema.caracter,
  dotacao: Esquema.caracter,
  recurso: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter 
    ]))
]

fonteDinamica = Dados.dinamico.v2.novo(esquema);
fonteSubempenhos = Dados.contabilidade.v1.subempenhos;
fonteEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;

// parametros
consolidado = parametros.consolidado.selecionado.valor
entidade = parametros.entidade?.valor?:nulo
dataIni = parametros.dataIni.valor
dataFim = parametros.dataFim.valor
qualData = parametros.qualData.selecionado.valor
excluiTipo = parametros.excluiTipo?.selecionados?.valor?:nulo
mostraComplemento = parametros.mostraComplemento.selecionado.valor
mostraHistSubEmp = parametros.mostraHistSubEmp.selecionado.valor
numeroSubempenho = parametros.numeroSubempenho?.valor?:nulo
numeroEmpenho = parametros.numeroEmpenho?.valor?:nulo
ordenacao = parametros.ordenacao.selecionado.valor
numeroDespesa = parametros.numeroDespesa?.valor?:nulo
credor = parametros.credor?.valor?:nulo
funcao = parametros.funcao?.valor?:nulo
recurso = parametros.recurso?.valor?:nulo
organograma = parametros.organograma?.valor?:nulo
acao = parametros.acao?.valor?:nulo

// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;

listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(codigoAssinatura)


// buscando formatação dos campos
exercicioAux = Datas.ano(dataFim)
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);
// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{ item -> item.configuracao == "NATUREZA_DESPESA" };
idOrganograma     = configuracoesOrcamentarias.find{ item -> item.configuracao == "ORGANOGRAMA" };
idRecurso         = configuracoesOrcamentarias.find{ item -> item.configuracao == "RECURSO" };

// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

// campos
camposFonte  = "exercicio.ano, entidade(id,nome), tipoRegistro, dataMovimentacao, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorSubempenhadoBruto, valorSubempenhadoAnulado, valorEmLiquidadoBruto, valorEmLiquidadoAnulado," 
camposFonte += "valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado,"
camposFonte += "empenho.recursoVinculoDetalhamento.recurso.numero, subempenho(id,numero,data,valor),"
camposFonte += "empenho(id,data,valor,numeroCadastro(numero),divida(credor(nome)), credor(nome), recursoVinculo(recurso(numero))),"
camposFonte += "empenho.despesa(organograma(id,numero), funcao(id,numero), subfuncao(id,numero), programa(id,numero), acao(id,numero)),"

if(mostraComplemento == "NAO"){ // complemento do elemento sim ou não
  camposFonte += "empenho.despesa.natureza(numero)"
}else{
  camposFonte += "empenho.natureza(numero)"
}
if(mostraHistSubEmp == "SIM"){ // mostra historico do subempenho
  camposFonte += ",subempenho.especificacao"
}

/*filtros e ordenação conforme parametros do relatório*/

// filtros
dataIni = dataIni.formatar('yyyy-MM-dd');
dataFim = dataFim.formatar('yyyy-MM-dd');

//criterioFonte = "tipoRegistro = 'EMPENHO' and subempenho.id is not null"

if(qualData == "EMPENHO"){
  criterioSubempenhos = "empenho.data <= $dataFim and empenho.data >= $dataIni"
}else{
  criterioSubempenhos = "data <= $dataFim and data >= $dataIni"
}

if(consolidado == "NAO" && entidade != nulo){
  criterioSubempenhos += " and entidade.id in ($entidade)"
}

if(numeroEmpenho != nulo){
  criterioSubempenhos += " and empenho.numero in ($numeroEmpenho)"
}

if(numeroSubempenho != nulo){
  criterioSubempenhos += " and numero in ($numeroSubempenho)"
}

if(credor != nulo){
  criterioSubempenhos += " and empenho.credor.id in ($credor)"
}

if(numeroDespesa != nulo){
  criterioSubempenhos += " and empenho.despesa.numero in ($numeroDespesa)"
}

if(organograma != nulo){
  criterioSubempenhos += " and empenho.despesa.organograma.id in ($organograma)"
}

if(acao != nulo){
  criterioSubempenhos += " and empenho.despesa.acao.id in ($acao)"
}

if(funcao != nulo){
  criterioSubempenhos += " and empenho.despesa.funcao.id in ($funcao)"
}


arrayEmp = []
mapSubEmpenhos = [:]

idsSubempenhos = fonteSubempenhos.busca(criterio: criterioSubempenhos, campos: "id").collect{ it.id }

idsSubempenhos.collate(50).each{ idSubempenho ->

  if(excluiTipo != nulo){
    filtro = ""
    percorrer(excluiTipo){ item ->
      se(indice != 0){filtro += ","}
      filtro += "'$item'"
    }
    criterioFonte = "subempenho.id in (${idSubempenho.join(', ')}) and empenho.tipo not in ($filtro)"
  }else{
    criterioFonte = "subempenho.id in (${idSubempenho.join(', ')})"
  }

  dadosEmpenhos = fonteEmpenho.busca(campos: camposFonte, criterio: criterioFonte)

  for(movEmpenho in dadosEmpenhos){

    // dados composição da dotação
    funcao = ("00".concat(String.valueOf(movEmpenho.empenho.despesa.funcao.numero))).direita(2)
    subfuncao = ("000".concat(String.valueOf(movEmpenho.empenho.despesa.subfuncao.numero))).direita(3)
    programa = String.valueOf(movEmpenho.empenho.despesa.programa.numero)
    acao = String.valueOf(movEmpenho.empenho.despesa.acao.numero)
    // formatação natureza despesa
    naturezaDespesa = utilitarios.formatarCampo(mascaraNaturezaDespesa,movEmpenho.empenho?.despesa?.natureza?.numero?:movEmpenho.empenho.natureza.numero);
    // formatação recurso
    recurso = (movEmpenho?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?utilitarios.formatarCampo(mascaraRecurso,movEmpenho.empenho.recursoVinculoDetalhamento.recurso.numero):utilitarios.formatarCampo(mascaraRecurso,movEmpenho.empenho.recursoVinculo.recurso.numero));
    // formatação organograma
    organograma = utilitarios.formatarCampo(mascaraOrganograma,movEmpenho.empenho.despesa.organograma.numero);
    // monta dotação
    dotacao = organograma.concat('.').concat(funcao).concat('.').concat(subfuncao).concat('.').concat(programa).concat('.').concat(acao).concat('.').concat(naturezaDespesa)

    // saldo do Subempenho
    saldoSubEmpenho = 0.00
    if((movEmpenho?.subempenho?.id?:nulo) == nulo){ // acha o valor do anulado de empenho
      valorAnuladoEmpenho = movEmpenho.valorEmpenhadoAnulado
    }else{
      valorAnuladoSubEmpenho = movEmpenho.valorSubempenhadoAnulado
    }

    // saldo do subempenho
    saldoSubEmpenho = ((movEmpenho.valorSubempenhadoBruto - movEmpenho.valorSubempenhadoAnulado) - ((movEmpenho.valorBaixadoBruto - movEmpenho.valorBaixadoAnulado) + (movEmpenho.valorRetidoBruto - movEmpenho.valorRetidoAnulado)))

    chave = [
      entidadeId: movEmpenho.entidade.id,
      entidade: movEmpenho.entidade.nome,
      idEmpenho: movEmpenho.empenho.id,
      idSubEmpenho: movEmpenho.subempenho.id
    ]
    if(mapSubEmpenhos[chave]){
      mapSubEmpenhos[chave] << [
        valorSubEmpenho: mapSubEmpenhos[chave].valorSubEmpenho + movEmpenho.valorSubempenhadoBruto,
        valorSubEmpenhoAnulado: mapSubEmpenhos[chave].valorSubEmpenhoAnulado + movEmpenho.valorSubempenhadoAnulado,
        saldoSubEmpenho: mapSubEmpenhos[chave].saldoSubEmpenho + saldoSubEmpenho
      ]
    }else{
      mapSubEmpenhos[chave] = [
        anoExercicio: movEmpenho.exercicio.ano,
        numeroEmpenho: movEmpenho.empenho.numeroCadastro.numero,
        dataEmpenho: movEmpenho.empenho.data,
        valorEmpenho: 0.00,
        valorEmpenhoAnulado: 0.00,
        numeroSubempenho: movEmpenho.subempenho.numero,
        dataSubEmpenho: movEmpenho.subempenho.data,
        valorSubEmpenho: movEmpenho.valorSubempenhadoBruto,
        valorSubEmpenhoAnulado: movEmpenho.valorSubempenhadoAnulado,
        saldoSubEmpenho: saldoSubEmpenho,
        credorNome: movEmpenho.empenho?.divida?.credor?.nome?: movEmpenho?.empenho?.credor?.nome?:"",
        histSubEmp: movEmpenho.subempenho?.especificacao?:"",
        dotacao: dotacao,
        recurso: recurso,
        naturezaDespesa: naturezaDespesa
      ]
    }

    // arrayEmp vai guardar os ids de empenhos que foram vinculados aos subempenhos que usamos para depois retornar o valor desses documentos.
    arrayEmp << movEmpenho.empenho.id;

  }

}

arrayEmp = arrayEmp.unique();


mapEmp = [:] // esse map serve para depois calcular o valor do empenho e tambem das anulações dos empenhos
camposFonte = "empenho(id),valorEmpenhadoBruto,valorEmpenhadoAnulado"

/* alimenta os dados dos empenhos com suas anulações, para depois vincular aos subempenhos */
if(arrayEmp.size() > 0){

  for(ids in arrayEmp.collate(50)){

    idsEmp = ids.join(",");

    criterioFonte = "tipoRegistro = 'EMPENHO' and empenho.id in ($idsEmp)"

    dadosEmpenhos = fonteEmpenho.busca(campos: camposFonte, criterio: criterioFonte)

    for(dadosEmp in dadosEmpenhos) {
      // map que irá atualizar depois os dados do empenho.
      chave = [ idEmp: dadosEmp.empenho.id ]
      if(mapEmp[chave]){
        if(mapEmp[chave].valorEmpenho > 0){
          mapEmp[chave] << [ valorAnulacao: mapEmp[chave].valorAnulacao + Numeros.arredonda(dadosEmp.valorEmpenhadoAnulado,2) ]
        }else{
          mapEmp[chave] << [
            valorEmpenho: dadosEmp.valorEmpenhadoBruto,
            valorAnulacao: mapEmp[chave].valorAnulacao + Numeros.arredonda(dadosEmp.valorEmpenhadoAnulado,2)
          ]
        }
      }else{
        mapEmp[chave] = [
          valorEmpenho: dadosEmp.valorEmpenhadoBruto,
          valorAnulacao: dadosEmp.valorEmpenhadoAnulado,
          ehUsado: false
        ]
      }
    } // fim do computado de dados do empenho...

  }

}


// ordenação
// TODO: temos que fazer a ordenação ainda, ela estava tudo ok, porem temos que colocar os dados dentro do jasper e ai quebra tudo
// isso porque a ordenação do jasper junto com as quebras acabam com o agrupamento feito aqui no script.

switch(ordenacao) {
  case "EMPENHO":
    mapSubEmpenhos = mapSubEmpenhos.sort{ a,b -> a.key.get('entidade') <=> b.key.get('entidade') ?: 
                                                 a.value.get('numeroEmpenho') <=> b.value.get('numeroEmpenho') ?: 
                                                 a.value.get('numeroSubempenho') <=> b.value.get('numeroSubempenho') }
  break;
  case "DATA_EMPENHO":
    mapSubEmpenhos = mapSubEmpenhos.sort{ a,b -> a.key.get('entidade') <=> b.key.get('entidade') ?: 
                                                 a.value.get('dataEmpenho') <=> b.value.get('dataEmpenho')}
  break;
  case "ELEMENTO":
  mapSubEmpenhos = mapSubEmpenhos.sort{ a,b -> a.key.get('entidade') <=> b.key.get('entidade') ?: 
                                               a.value.get('naturezaDespesa') <=> b.value.get('naturezaDespesa')}
  break;
  case "DATA_SUBEMPENHO":
    mapSubEmpenhos = mapSubEmpenhos.sort{ a,b -> a.key.get('entidade') <=> b.key.get('entidade') ?: 
                                                 a.value.get('dataSubEmpenho') <=> b.value.get('dataSubEmpenho')}
  break;
  case "NOME_CREDOR":
    mapSubEmpenhos = mapSubEmpenhos.sort{ a,b -> a.key.get('entidade') <=> b.key.get('entidade') ?: 
                                                 a.value.get('credorNome') <=> b.value.get('credorNome')}
  break;
}


for(map in mapSubEmpenhos){

  valorEmpenho = 0.00
  valorAnulacaoEmp = 0.00

  // trazendo os dados do empenho
  chave = [ idEmp: map.key.idEmpenho ]
  if(mapEmp[chave]){
    if(mapEmp[chave].ehUsado == false){
      valorEmpenho = mapEmp[chave].valorEmpenho
      valorAnulacaoEmp = mapEmp[chave].valorAnulacao
      mapEmp[chave] << [ ehUsado: true ] // jogando para true para informar que eu já utilizei esses valores de empenho em algum momento.
    }
  }

  fonteDinamica.inserirLinha([
    entidadeId: map.key.entidadeId ,
    entidade: map.key.entidade,
    idEmpenho: map.key.idEmpenho,
    idSubEmpenho: map.key.idSubEmpenho,
    valorEmpenhoAnulado: valorAnulacaoEmp,
    valorSubEmpenho: map.value.valorSubEmpenho,
    valorSubEmpenhoAnulado: map.value.valorSubEmpenhoAnulado,
    saldoSubEmpenho: map.value.saldoSubEmpenho,
    anoExercicio: map.value.anoExercicio,
    numeroEmpenho: map.value.numeroEmpenho,
    dataEmpenho: map.value.dataEmpenho,
    valorEmpenho: valorEmpenho,
    numeroSubempenho: map.value.numeroSubempenho,
    dataSubEmpenho: map.value.dataSubEmpenho,
    credorNome: map.value.credorNome.maiusculo(),
    histSubEmp: map.value.histSubEmp,
    dotacao: map.value.dotacao,
    recurso: map.value.recurso,
    listaAssinaturas: listaAssinaturas
  ]);

}

retornar fonteDinamica