
// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao()

// funcao para criação da assintura
geraAssinatura = { codigoAssinatura ->
  
  listaAssinaturas = []
  // verifica se temos assintura no parâmetro
  if (codigoAssinatura != null){
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
  }else{
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
  }
  // imprimir "criteriosAssinantes: " + criteriosAssinantes
  // acessa fonte de assintura
  fonteAssinantes = Dados.contabilidade.v1.assinatura
  camposAssinantes = "assinante(nome, cpfFormatado, funcao, complemento)";
  ordenacaoAssinantes = "assinante.ordem asc";
  
  assinantes = fonteAssinantes.busca(criterio: criteriosAssinantes,
                                     campos: camposAssinantes,
                                     ordenacao: ordenacaoAssinantes);
  
  for(a in assinantes) {
    listaAssinaturas << [ nome: a.assinante.nome,
                         cpf: a.assinante.cpfFormatado,
                         funcao: a.assinante.funcao,
                         complemento: a.assinante.complemento ];
  }
  //  imprimir "listaAssinaturas 1 : " + listaAssinaturas
  return listaAssinaturas
}

// Gera a definição da fonte de dados dinâmica
esquema = [ entidadeNome: Esquema.caracter,
           idBloqueio: Esquema.inteiro,
           anoBloqueio: Esquema.caracter,
           dataBloqueio: Esquema.caracter,
           numeroDespesaBloqueio: Esquema.caracter,
           tipoBloqueio: Esquema.caracter,
           numeroOrgaoBloqueio: Esquema.caracter,
           descricaoOrgaoBloqueio: Esquema.caracter,
           numeroUnidadeBloqueio: Esquema.caracter,
           descricaoUnidadeBloqueio: Esquema.caracter,
           funcionalBloqueio: Esquema.caracter,
           descicaoFuncionalBloqueio: Esquema.caracter,
           acaoBloqueio: Esquema.caracter,
           descricaoAcaoBloqueio: Esquema.caracter,
           numeroNaturezaDespesaBloqueio: Esquema.caracter,
           descricaoNaturezaDespesaBloqueio: Esquema.caracter,
           valorBloqueio: Esquema.numero,
           processoAdministrativoBloqueio: Esquema.caracter,
           anoProcessoAdministrativoBloqueio: Esquema.caracter,
           finalidadeBloqueio: Esquema.caracter,
           saldoDotacao: Esquema.numero,
           saldoAtualDotacao: Esquema.numero,
           siaficIdentificacao: Esquema.caracter,
           listSaldoDotRec : Esquema.objeto([nroRecurso: Esquema.caracter,
                                             data : Esquema.caracter,
                                             processoAdministrativoBloqueio: Esquema.caracter,
                                             anoProcessoAdministrativoBloqueio: Esquema.caracter,
                                             saldoDotacao: Esquema.numero,
                                             valorBloqueado: Esquema.numero,
                                             saldoAtualDotacao : Esquema.numero]),
           listaRecursoBloqueio: Esquema.objeto([ numeroRecursoBloqueio: Esquema.caracter,
                                                 descricaoRecursoBloqueio: Esquema.caracter,
                                                 valorRecursoBloqueio: Esquema.numero ]),
           listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                             cpf: Esquema.caracter,
                                             funcao: Esquema.caracter,
                                             complemento: Esquema.caracter ]) ];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
bloqueiosId      = parametros.id.selecionados.valor.join(",");
entidade         = parametros.entidade.valor?:nulo;
data_inicial     = parametros.data_inicial?.valor?:nulo;
data_final       = parametros.data_final?.valor?:nulo;
tipo             = parametros.tipo?.valor?:nulo;
numeroProcesso   = parametros.numeroProcesso?.valor?:nulo;
anoProcesso      = parametros.anoProcesso?.valor?:nulo;
recurso          = parametros.recurso?.valor?:nulo;
numeroDespesa    = parametros.numeroDespesa?.valor?:nulo;
naturezaDespesa  = parametros.naturezaDespesa?.valor?:nulo;
organograma      = parametros.organograma?.selecionados.valor?:nulo;
programa         = parametros.programa?.selecionados?.valor?:nulo;
acao             = parametros.acao?.selecionados?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.valor?:nulo;

/*Este relatório deve ser preparado para caso id estiver preenchido ele suporte vários ids,
caso id não estiver preenchido que ele obrige data inicial, final e entidade*/
se(bloqueiosId == "0" && (entidade == nulo || data_inicial == nulo || data_final == nulo)){
  suspender("Caso a emissão não for por tela, será obrigatório o preenchimento dos parâmetros data inicial, data final e entidade")
}
exercicio = Datas.hoje().ano

se(bloqueiosId == "0"){
  exercicio = Datas.ano(data_final)

  data_inicial = data_inicial.format("yyyy-MM-dd");
  data_final = data_final.format("yyyy-MM-dd");
}

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

if(mostraLog){
  imprimir "INICIO DOS PARAMETROS: \n"
  imprimir "entidade: $entidade | data_inicial: $data_inicial | data_final: $data_final | tipo: $tipo | numeroProcesso: $numeroProcesso | anoProcesso: $anoProcesso | recurso: $recurso | numeroDespesa: $numeroDespesa | naturezaDespesa: $naturezaDespesa | organograma: $organograma | programa: $programa | acao: $acao | exercicio: $exercicio | codigoAssinatura: $codigoAssinatura |"
  imprimir "INICIO DOS PARAMETROS: \n"
}

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      // pegando as formatações das mascaras de configurações do sistema
      mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);


// array de assinturas
listaAssinaturas = [];
// chama função que gera a assintura dos relatórios
listaAssinaturas = geraAssinatura(codigoAssinatura)  
if(mostraLog){ imprimir "listaAssinaturas: " + listaAssinaturas }


/*variaveis*/
entidadeNome = ""
mapaBloqueios = [:]

// BUSCA NA FONTE DE DADOS DOS RECURSOS.BLOQUEIOS
camposRecBloqueios = "bloqueio(id,situacao,data,valor,finalidade), bloqueio.processoAdministrativo(numeroProcesso,anoProcesso), bloqueio.despesa(id,numero),"
.concat(" bloqueio.despesa.funcao(numero), bloqueio.despesa.subfuncao(numero,descricao), bloqueio.despesa.programa(numero), bloqueio.despesa.acao(numero,descricao),")
.concat(" bloqueio.despesa.natureza(id,numero,descricao), bloqueio.tipo.tipoBloqueio(descricao), recursoVinculo.valor, recursoVinculo.recurso(id,numero,descricao),")
.concat(" bloqueio.entidade(id,nome), bloqueio.despesa.organograma(id,numero,descricao), bloqueio.despesa.organograma.organogramaPai(id,numero,descricao),")
.concat(" bloqueio.exercicio.ano")
criteriosRecBloqueios = "bloqueio.estadoCadastro.pronto = true"

se(bloqueiosId == "0"){
  criteriosRecBloqueios += " and bloqueio.entidade.id in ($entidade) and bloqueio.data >= $data_inicial and bloqueio.data <= $data_final"

  // Adiciona o filtros opcional de recurso, caso inseridos pelo usuario
  if(recurso) {
    recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
    criteriosRecBloqueios += " and recursoVinculo.recurso.id in ($recurso)";
  }

  // Adiciona o filtros opcional de numero da despesa, caso inseridos pelo usuario
  if(numeroDespesa){
    numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
    criteriosRecBloqueios += " and bloqueio.despesa.numero in ($numeroDespesa)";
  }

  // Adiciona o filtro opcional de natureza da despesa, caso inserido pelo usuário
  if(naturezaDespesa) {
    natureza = naturezaDespesa.dividir(~/,/);
    criteriosRecBloqueios += " and (";
    index = 0 
    for(item in natureza) {
      if(index == 0){
        criteriosRecBloqueios += "bloqueio.despesa.natureza.numero like '$item%'"; 
      } else {
        criteriosRecBloqueios +=" or bloqueio.despesa.natureza.numero like '$item%'"; 
      }    
      index++
        }
    criteriosRecBloqueios += ")";
  }

  // Adiciona o filtros opcional de organograma, caso inseridos pelo usuario
  if(organograma){
    organograma = ("" + organograma).expressao(~/[\[\]\"]/).substituirPor("");
    criteriosRecBloqueios += " and bloqueio.despesa.organograma.id in ($organograma)"
  }

  // Adiciona o filtros opcional de programa, caso inseridos pelo usuario
  if(programa){
    programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
    criteriosRecBloqueios += " and bloqueio.despesa.programa.id in ($programa)";
  }

  // Adiciona o filtros opcional de acao, caso inseridos pelo usuario
  if(acao){
    acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
    criteriosRecBloqueios += " and bloqueio.despesa.acao.id in ($acao)";
  }

  // Adiciona o filtros opcional de tipo de bloqueio, caso inseridos pelo usuario
  if(tipo){
    tipo = ("" + tipo).expressao(~/[\[\]]/).substituirPor("");
    criteriosRecBloqueios += " and bloqueio.tipo.id in ($tipo)";
  }
}senao{
  criteriosRecBloqueios += " and bloqueio.id in ($bloqueiosId)"
}

if(mostraLog){ imprimir "criteriosRecBloqueios: $criteriosRecBloqueios \n" }



fonteRecBloqueios = Dados.contabilidade.v1.recursos.bloqueios;

dadosRecBloqueios = fonteRecBloqueios.busca(campos: camposRecBloqueios,
                                            criterio: criteriosRecBloqueios,
                                            ordenacao: "bloqueio.data, bloqueio.id" )

for(itemRecBloqueios in dadosRecBloqueios){ 
  
  listaRecursoBloqueio = [] 
  
  entidadeNome = itemRecBloqueios.bloqueio.entidade.nome
  
  idBloqueio = itemRecBloqueios.bloqueio.id
  anoBloqueio = itemRecBloqueios.bloqueio.exercicio.ano
  dataBloqueio = itemRecBloqueios.bloqueio.data.format("dd/MM/yyyy")
  numeroDespesaBloqueio = itemRecBloqueios.bloqueio.despesa.numero
  tipoBloqueio = itemRecBloqueios.bloqueio.tipo.tipoBloqueio.descricao
  
  numeroOrgaoBloqueio = utilitarios.formatarCampo(mascaraOrganograma, itemRecBloqueios.bloqueio.despesa.organograma.organogramaPai.numero)
  descricaoOrgaoBloqueio = itemRecBloqueios.bloqueio.despesa.organograma.organogramaPai.descricao
  numeroUnidadeBloqueio = utilitarios.formatarCampo(mascaraOrganograma, itemRecBloqueios.bloqueio.despesa.organograma.numero)
  descricaoUnidadeBloqueio = itemRecBloqueios.bloqueio.despesa.organograma.descricao
  
  funcionalBloqueio = String.format("%02d", itemRecBloqueios.bloqueio.despesa.funcao.numero) + "."
  funcionalBloqueio += String.format("%03d", itemRecBloqueios.bloqueio.despesa.subfuncao.numero) + "."
  funcionalBloqueio += String.format("%04d", itemRecBloqueios.bloqueio.despesa.programa.numero)
  
  descicaoFuncionalBloqueio = itemRecBloqueios.bloqueio.despesa.subfuncao.descricao
  
  acaoBloqueio = String.format("%04d", itemRecBloqueios.bloqueio.despesa.acao.numero.toInteger())
  descricaoAcaoBloqueio = itemRecBloqueios.bloqueio.despesa.acao.descricao
  
  numeroNaturezaDespesaBloqueio = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemRecBloqueios.bloqueio.despesa.natureza.numero)
  descricaoNaturezaDespesaBloqueio = itemRecBloqueios.bloqueio.despesa.natureza.descricao
  
  valorBloqueio = itemRecBloqueios.bloqueio.valor?:0.0
  
  processoAdministrativoBloqueio = ""
  if(itemRecBloqueios.bloqueio.processoAdministrativo.numeroProcesso){
    processoAdministrativoBloqueio = itemRecBloqueios.bloqueio.processoAdministrativo.numeroProcesso
  }
  anoProcessoAdministrativoBloqueio = ""
  if(itemRecBloqueios.bloqueio.processoAdministrativo.anoProcesso){
    anoProcessoAdministrativoBloqueio = itemRecBloqueios.bloqueio.processoAdministrativo.anoProcesso
  }
  
  finalidadeBloqueio = "Sem Finalidade"
  if(itemRecBloqueios.bloqueio.finalidade){
    finalidadeBloqueio = itemRecBloqueios.bloqueio.finalidade
  }
  
  saldoDotacao = 0.0;
  saldoAtualDotacao = 0.0;
  
  fonteMovDespesa = Dados.contabilidade.v1.movimentacaoContabilDespesa;
  camposMovDespesa = "naturezaDespesa(id,numero,tipo), valorOrcado, valorCreditoAlteracaoOrcamentaria, valorOrigemAlteracaoOrcamentaria,"
  camposMovDespesa += " valorEmpenhadoBruto, valorEmpenhadoAnulado, valorBloqueado, valorDesbloqueado, dataMovimentacao, tipoRegistro"
  criterioMovDespesa = "entidade.id in ($itemRecBloqueios.bloqueio.entidade.id) and despesa.id in ($itemRecBloqueios.bloqueio.despesa.id) "
  criterioMovDespesa += " and naturezaDespesa.id in ($itemRecBloqueios.bloqueio.despesa.natureza.id) and exercicio.ano = $anoBloqueio"
  criterioMovDespesa += " and dataMovimentacao <= " + itemRecBloqueios.bloqueio.data.formatar("yyyy-MM-dd")
  criterioMovDespesa += " and (recursoEmpenho.id = $itemRecBloqueios.recursoVinculo.recurso.id or recursoDespesa.id = $itemRecBloqueios.recursoVinculo.recurso.id )"
  
  if(mostraLog){ imprimir "criterioMovDespesa: $criterioMovDespesa" }
  
  dadosMovDespesa = fonteMovDespesa.busca(campos: camposMovDespesa,
                                          criterio: criterioMovDespesa,
                                          ordenacao: "dataMovimentacao asc" )
  
  
  for(itemMovDespesa in dadosMovDespesa){ 
    movBloqueio = itemMovDespesa.valorBloqueado
    movDesbloqueio = itemMovDespesa.valorDesbloqueado
    saldoDotacao = saldoDotacao + itemMovDespesa.valorOrcado + ( ( itemMovDespesa.valorCreditoAlteracaoOrcamentaria - itemMovDespesa.valorOrigemAlteracaoOrcamentaria ) -
                                                                ( itemMovDespesa.valorEmpenhadoBruto - itemMovDespesa.valorEmpenhadoAnulado ) -
                                                                ( movBloqueio - movDesbloqueio ) )
  }
  
  // foi comentara essa parte porque o valorBloqueio já está sendo considerado na fonte de movimentação de empenho... com isso não precisamos fazer o calculo, a menos que tenhamos que 
  //saldoDotacao = saldoDotacao - valorBloqueio  
  // o valor da dotação atual está recebendo o saldo da dotação contando a retirarda do bloqueio que estamos percorrendo no momnento.
  saldoAtualDotacao = saldoDotacao
  // O que daria para fazer é considerar o valor do bloqueio como somado, visto que o movimento da despesa já tinha desconsiderado ele 
  saldoDotacao = saldoDotacao + valorBloqueio
  
  
  numeroRecursoBloqueio = utilitarios.formatarCampo(mascaraRecurso, itemRecBloqueios.recursoVinculo.recurso.numero)
  descricaoRecursoBloqueio = itemRecBloqueios.recursoVinculo.recurso.descricao
  valorRecursoBloqueio = itemRecBloqueios.recursoVinculo.valor
  
  listSaldoDotRec = []
  listSaldoDotRec << [
    nroRecurso : numeroRecursoBloqueio ,
    data : dataBloqueio,
    processoAdministrativoBloqueio: processoAdministrativoBloqueio,
    anoProcessoAdministrativoBloqueio: anoProcessoAdministrativoBloqueio,
    saldoDotacao : saldoDotacao ,
    valorBloqueado : valorRecursoBloqueio,
    saldoAtualDotacao : saldoAtualDotacao
  ]
  
  listaRecursoBloqueio << [ numeroRecursoBloqueio: numeroRecursoBloqueio,
                           descricaoRecursoBloqueio: descricaoRecursoBloqueio,
                           valorRecursoBloqueio: valorRecursoBloqueio ]
  
  
  chaveMapaB = [ entidadeNome: entidadeNome,
                idBloqueio: idBloqueio,
                anoBloqueio: anoBloqueio,
                dataBloqueio: dataBloqueio,
                numeroDespesaBloqueio: numeroDespesaBloqueio,
                tipoBloqueio: tipoBloqueio]
  
  if(mapaBloqueios[chaveMapaB]){
    
    if(mapaBloqueios[chaveMapaB].listaRecursoBloqueio){
      
      listaRecursoBloqueio = mapaBloqueios[chaveMapaB].listaRecursoBloqueio
      
      listaRecursoBloqueio << [ numeroRecursoBloqueio: numeroRecursoBloqueio,
                               descricaoRecursoBloqueio: descricaoRecursoBloqueio,
                               valorRecursoBloqueio: valorRecursoBloqueio ]
      
    }
    if(mapaBloqueios[chaveMapaB].listSaldoDotRec){
      listRec = mapaBloqueios[chaveMapaB].listSaldoDotRec
      listRec += listSaldoDotRec
    }
    mapaBloqueios[chaveMapaB] = [ numeroOrgaoBloqueio: numeroOrgaoBloqueio,
                                 descricaoOrgaoBloqueio: descricaoOrgaoBloqueio,
                                 numeroUnidadeBloqueio: numeroUnidadeBloqueio,
                                 descricaoUnidadeBloqueio: descricaoUnidadeBloqueio,
                                 funcionalBloqueio: funcionalBloqueio,
                                 descicaoFuncionalBloqueio: descicaoFuncionalBloqueio,
                                 acaoBloqueio: acaoBloqueio,
                                 descricaoAcaoBloqueio: descricaoAcaoBloqueio,
                                 numeroNaturezaDespesaBloqueio:numeroNaturezaDespesaBloqueio,
                                 descricaoNaturezaDespesaBloqueio: descricaoNaturezaDespesaBloqueio,
                                 valorBloqueio: valorBloqueio,
                                 processoAdministrativoBloqueio: processoAdministrativoBloqueio,
                                 anoProcessoAdministrativoBloqueio: anoProcessoAdministrativoBloqueio,
                                 finalidadeBloqueio: finalidadeBloqueio,
                                 saldoDotacao: saldoDotacao,
                                 saldoAtualDotacao: saldoAtualDotacao,
                                 listSaldoDotRec : listRec,
                                 listaRecursoBloqueio: listaRecursoBloqueio ]
  }else{
    mapaBloqueios[chaveMapaB] = [ numeroOrgaoBloqueio: numeroOrgaoBloqueio,
                                 descricaoOrgaoBloqueio: descricaoOrgaoBloqueio,
                                 numeroUnidadeBloqueio: numeroUnidadeBloqueio,
                                 descricaoUnidadeBloqueio: descricaoUnidadeBloqueio,
                                 funcionalBloqueio: funcionalBloqueio,
                                 descicaoFuncionalBloqueio: descicaoFuncionalBloqueio,
                                 acaoBloqueio: acaoBloqueio,
                                 descricaoAcaoBloqueio: descricaoAcaoBloqueio,
                                 numeroNaturezaDespesaBloqueio:numeroNaturezaDespesaBloqueio,
                                 descricaoNaturezaDespesaBloqueio: descricaoNaturezaDespesaBloqueio,
                                 valorBloqueio: valorBloqueio,
                                 processoAdministrativoBloqueio: processoAdministrativoBloqueio,
                                 anoProcessoAdministrativoBloqueio: anoProcessoAdministrativoBloqueio,
                                 finalidadeBloqueio: finalidadeBloqueio,
                                 saldoDotacao: saldoDotacao,
                                 saldoAtualDotacao: saldoAtualDotacao,
                                 listSaldoDotRec : listSaldoDotRec,
                                 listaRecursoBloqueio: listaRecursoBloqueio ]
  }
} // FIM DA BUSCA NA FONTE DE DADOS DOS RECURSOS.BLOQUEIOS

// INSERINDO LINHA NO RELATÓRIO QUANDO INFORMADO O PARÂMETRO PROCESSO ADMINISTRATIVO
if(anoProcesso != nulo || numeroProcesso != nulo){ 
  mapaBloqueios.each{ chave, valor ->
    //if(mostraLog){ imprimir "chave: $chave | valor: $valor" }
    
    if(mostraLog){ imprimir "numeroProcesso: $numeroProcesso - valor.processoAdministrativoBloqueio: $valor.processoAdministrativoBloqueio \n" }
    
    if(((numeroProcesso != nulo && anoProcesso != nulo) && ("$numeroProcesso" == "$valor.processoAdministrativoBloqueio" && "$anoProcesso" == "$valor.anoProcessoAdministrativoBloqueio")) ||
       ((numeroProcesso != nulo && anoProcesso == nulo) && ("$numeroProcesso" == "$valor.processoAdministrativoBloqueio")) ||
       ((numeroProcesso == nulo && anoProcesso != nulo) && ("$anoProcesso" == "$valor.anoProcessoAdministrativoBloqueio")) ) {
      
      fonte.inserirLinha([ entidadeNome: chave.entidadeNome,
                          idBloqueio: chave.idBloqueio,
                          anoBloqueio: chave.anoBloqueio,
                          dataBloqueio: chave.dataBloqueio,
                          numeroDespesaBloqueio: chave.numeroDespesaBloqueio,
                          tipoBloqueio: chave.tipoBloqueio,
                          numeroOrgaoBloqueio: valor.numeroOrgaoBloqueio,
                          descricaoOrgaoBloqueio: valor.descricaoOrgaoBloqueio,
                          numeroUnidadeBloqueio: valor.numeroUnidadeBloqueio,
                          descricaoUnidadeBloqueio: valor.descricaoUnidadeBloqueio,
                          funcionalBloqueio: valor.funcionalBloqueio,
                          descicaoFuncionalBloqueio: valor.descicaoFuncionalBloqueio,
                          acaoBloqueio: valor.acaoBloqueio,
                          descricaoAcaoBloqueio: valor.descricaoAcaoBloqueio,
                          numeroNaturezaDespesaBloqueio: valor.numeroNaturezaDespesaBloqueio,
                          descricaoNaturezaDespesaBloqueio: valor.descricaoNaturezaDespesaBloqueio,
                          valorBloqueio: valor.valorBloqueio,
                          processoAdministrativoBloqueio: valor.processoAdministrativoBloqueio,
                          anoProcessoAdministrativoBloqueio: valor.anoProcessoAdministrativoBloqueio,
                          finalidadeBloqueio: valor.finalidadeBloqueio,
                          saldoDotacao: valor.saldoDotacao,
                          saldoAtualDotacao: valor.saldoAtualDotacao,
                          listSaldoDotRec : valor.listSaldoDotRec,
                          listaRecursoBloqueio: valor.listaRecursoBloqueio,
                          listaAssinaturas: listaAssinaturas ]);
    } // Fim da condição para inserir linha por processo administrativo informado no parâmetro 
  } // Fim da iteração no mapa 
}else{
  // INSERINDO LINHA NO RELATÓRIO EM FORMATO PADRÃO
  mapaBloqueios.each{ chave, valor ->
    if(mostraLog){ imprimir "chave: $chave | valor: $valor" }
    fonte.inserirLinha([ entidadeNome: chave.entidadeNome,
                        idBloqueio: chave.idBloqueio,
                        anoBloqueio: chave.anoBloqueio,
                        dataBloqueio: chave.dataBloqueio,
                        numeroDespesaBloqueio: chave.numeroDespesaBloqueio,
                        tipoBloqueio: chave.tipoBloqueio,
                        numeroOrgaoBloqueio: valor.numeroOrgaoBloqueio,
                        descricaoOrgaoBloqueio: valor.descricaoOrgaoBloqueio,
                        numeroUnidadeBloqueio: valor.numeroUnidadeBloqueio,
                        descricaoUnidadeBloqueio: valor.descricaoUnidadeBloqueio,
                        funcionalBloqueio: valor.funcionalBloqueio,
                        descicaoFuncionalBloqueio: valor.descicaoFuncionalBloqueio,
                        acaoBloqueio: valor.acaoBloqueio,
                        descricaoAcaoBloqueio: valor.descricaoAcaoBloqueio,
                        numeroNaturezaDespesaBloqueio: valor.numeroNaturezaDespesaBloqueio,
                        descricaoNaturezaDespesaBloqueio: valor.descricaoNaturezaDespesaBloqueio,
                        valorBloqueio: valor.valorBloqueio,
                        processoAdministrativoBloqueio: valor.processoAdministrativoBloqueio,
                        anoProcessoAdministrativoBloqueio: valor.anoProcessoAdministrativoBloqueio,
                        finalidadeBloqueio: valor.finalidadeBloqueio,
                        saldoDotacao: valor.saldoDotacao,
                        saldoAtualDotacao: valor.saldoAtualDotacao,
                        listSaldoDotRec : valor.listSaldoDotRec,
                        listaRecursoBloqueio: valor.listaRecursoBloqueio,
                        listaAssinaturas: listaAssinaturas,
                        siaficIdentificacao: siaficIdentificacao]);
  }
  
} // FIM INSERIR LINHA NO RELATÓRIO EM FORMATO PADRÃO

retornar fonte;
