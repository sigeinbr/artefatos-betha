utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [ entidadeNome: Esquema.caracter,
           idDesbloqueio: Esquema.inteiro,
           anoDesbloqueio: Esquema.caracter,
           dataDesbloqueio: Esquema.caracter,
           numeroDespesaDesbloqueio: Esquema.caracter,
           tipoDesbloqueio: Esquema.caracter,
           numeroOrgaoDesbloqueio: Esquema.caracter,
           descricaoOrgaoDesbloqueio: Esquema.caracter,
           numeroUnidadeDesbloqueio: Esquema.caracter,
           descricaoUnidadeDesbloqueio: Esquema.caracter,
           funcionalDesbloqueio: Esquema.caracter,
           descicaoFuncionalDesbloqueio: Esquema.caracter,
           acaoDesbloqueio: Esquema.caracter,
           descricaoAcaoDesbloqueio: Esquema.caracter,
           numeroNaturezaDespesaDesbloqueio: Esquema.caracter,
           descricaoNaturezaDespesaDesbloqueio: Esquema.caracter,
           valorDesbloqueio: Esquema.numero,
           processoAdministrativoDesbloqueio: Esquema.caracter,
           anoProcessoAdministrativoDesbloqueio: Esquema.caracter,
           finalidadeDesbloqueio: Esquema.caracter,
           saldoDotacao: Esquema.numero,
           saldoAtualDotacao: Esquema.numero,
           siaficIdentificacao: Esquema.caracter,
           listSaldoDotRec : Esquema.objeto([ nroRecurso: Esquema.caracter,
                                             data : Esquema.caracter,
                                             processoAdministrativoDesbloqueio: Esquema.caracter,
                                             anoProcessoAdministrativoDesbloqueio: Esquema.caracter,
                                             saldoDotacao: Esquema.numero,
                                             valorBloqueado: Esquema.numero,
                                             valorDesbloqueado: Esquema.numero,
                                             saldoAtualDotacao : Esquema.numero ]),
           listaRecursoDesbloqueio: Esquema.objeto([ numeroRecursoDesbloqueio: Esquema.caracter,
                                                    descricaoRecursoDesbloqueio: Esquema.caracter,
                                                    valorRecursoDesbloqueio: Esquema.numero ]),
           listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                             cpf: Esquema.caracter,
                                             funcao: Esquema.caracter,
                                             complemento: Esquema.caracter ]) ];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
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
idsDesbloqueio   = parametros.id.selecionados.valor;

ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

// acessando os dados do parâmetro
ehCadastro = ((parametros.id.selecionados.valor[0] == 0 || parametros.id.selecionados.valor[0] == "0") ? false : true);
ehParamsUsuario = ((entidade != nulo || data_inicial != nulo || data_final != nulo) ? true : false);

if(!ehCadastro || ehParamsUsuario){
  
  if(entidade == nulo || data_inicial == nulo || data_final == nulo ){
    suspender("\n\nPara emissão deste relatório devem ser informados a Entidade e as Datas Inicial e Final!");
  }
  
  exercicio = Datas.ano(data_final);
  data_inicial = data_inicial.format("yyyy-MM-dd");
  data_final = data_final.format("yyyy-MM-dd");
  
}else{
  
  idsDesbloqueio = idsDesbloqueio.join(",");
  
  fonteDesbloqueios = Dados.contabilidade.v1.desbloqueios;
  dadosDesbloqueios = fonteDesbloqueios.busca(campos: "id, exercicio.ano, entidade.id",
                                              criterio: "id in ($idsDesbloqueio)");
  
  percorrer(dadosDesbloqueios){
    exercicio = item.exercicio.ano;
    entidade = item.entidade.id;
    parar();
  }
  
}

configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
  idOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
    idRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      
      mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso = utilitarios.formatacaoMascara(idRecurso);

criterioRegex = ['DESBLOQ','NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             ehCadastro, 
                                             ordemAcertividadeAssinatura,
                                             criterioRegex) 

entidadeNome = "";
mapaDesbloqueios = [:];

// BUSCA NA FONTE DE DADOS DOS RECURSOS.BLOQUEIOS
fonteRecDesbloqueios = Dados.contabilidade.v1.recursos.desbloqueios;

camposRecDesbloqueios = "desbloqueio(data,id,valor,entidade(nome,id),exercicio(ano),finalidade),desbloqueio.bloqueio(id,situacao,data,valor,finalidade), desbloqueio.bloqueio.processoAdministrativo(numeroProcesso,anoProcesso), desbloqueio.bloqueio.despesa(id,numero),"
.concat(" desbloqueio.bloqueio.despesa.funcao(numero), desbloqueio.bloqueio.despesa.subfuncao(numero,descricao), desbloqueio.bloqueio.despesa.programa(numero), desbloqueio.bloqueio.despesa.acao(numero,descricao),")
.concat(" desbloqueio.bloqueio.despesa.natureza(id,numero,descricao), desbloqueio.bloqueio.tipo.tipoBloqueio(descricao), recursoVinculo.valor, recursoVinculo.recurso(id,numero,descricao),")
.concat(" desbloqueio.bloqueio.entidade(id,nome), desbloqueio.bloqueio.despesa.organograma(id,numero,descricao), desbloqueio.bloqueio.despesa.organograma.organogramaPai(id,numero,descricao)")

criteriosRecDesbloqueios = "desbloqueio.estadoCadastro.pronto = true and desbloqueio.entidade.id in ($entidade)"

if(!ehCadastro || ehParamsUsuario){
  criteriosRecDesbloqueios += " and desbloqueio.data >= $data_inicial and desbloqueio.data <= $data_final"
}else{
  criteriosRecDesbloqueios += " and desbloqueio.id in ($idsDesbloqueio)"
}

if(recurso) { 
  recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
  criteriosRecDesbloqueios += " and recursoVinculo.recurso.id in ($recurso)";
}

if(numeroDespesa){
  numeroDespesa = ("" + numeroDespesa).expressao(~/[\[\]\"]/).substituirPor("");
  criteriosRecDesbloqueios += " and desbloqueio.bloqueio.despesa.numero in ($numeroDespesa)";
}

if(naturezaDespesa) {
  natureza = naturezaDespesa.dividir(~/,/);
  criteriosRecDesbloqueios += " and (";
  index = 0 
  for(item in natureza) {
    if(index == 0){
      criteriosRecDesbloqueios += "desbloqueio.bloqueio.despesa.natureza.numero like '$item%'";
    } else {
      criteriosRecDesbloqueios +=" or desbloqueio.bloqueio.despesa.natureza.numero like '$item%'";
    }
    index++
      }
  criteriosRecDesbloqueios += ")";
}

if(organograma){
  organograma = ("" + organograma).expressao(~/[\[\]\"]/).substituirPor("");
  criteriosRecDesbloqueios += " and desbloqueio.bloqueio.despesa.organograma.id in ($organograma)"
}

if(programa){
  programa = ("" + programa).expressao(~/[\[\]]/).substituirPor("");
  criteriosRecDesbloqueios += " and desbloqueio.bloqueio.despesa.programa.id in ($programa)";
}

if(acao){
  acao = ("" + acao).expressao(~/[\[\]]/).substituirPor("");
  criteriosRecDesbloqueios += " and desbloqueio.bloqueio.despesa.acao.id in ($acao)";
}

if(tipo){
  tipo = ("" + tipo).expressao(~/[\[\]]/).substituirPor("");
  criteriosRecDesbloqueios += " and desbloqueio.bloqueio.tipo.id in ($tipo)";
}

imprimir "criteriosRecDesbloqueios: " + criteriosRecDesbloqueios

dadosRecDesbloqueios = fonteRecDesbloqueios.busca(campos: camposRecDesbloqueios,
                                                  criterio: criteriosRecDesbloqueios,
                                                  ordenacao: "desbloqueio.data, desbloqueio.id" )

for(itemRecDesbloqueios in dadosRecDesbloqueios){ 
  imprimir itemRecDesbloqueios
  listaRecursoDesbloqueio = [] 
  
  
  
  //desbloqueio.bloqueio.id
  
  entidadeNome = itemRecDesbloqueios.desbloqueio.entidade.nome
  
  idDesbloqueio = itemRecDesbloqueios.desbloqueio.id
  idBloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.id
  anoDesbloqueio = itemRecDesbloqueios.desbloqueio.exercicio.ano
  dataDesbloqueio = itemRecDesbloqueios.desbloqueio.data.format("dd/MM/yyyy")
  dataRegistro = itemRecDesbloqueios.desbloqueio.data
  numeroDespesaDesbloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.despesa.numero
  tipoDesbloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.tipo.tipoBloqueio.descricao
  
  numeroOrgaoDesbloqueio = utilitarios.formatarCampo(mascaraOrganograma, itemRecDesbloqueios.desbloqueio.bloqueio.despesa.organograma.organogramaPai.numero)
  descricaoOrgaoDesbloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.despesa.organograma.organogramaPai.descricao
  numeroUnidadeDesbloqueio = utilitarios.formatarCampo(mascaraOrganograma, itemRecDesbloqueios.desbloqueio.bloqueio.despesa.organograma.numero)
  descricaoUnidadeDesbloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.despesa.organograma.descricao
  
  funcionalDesbloqueio = String.format("%02d", itemRecDesbloqueios.desbloqueio.bloqueio.despesa.funcao.numero) + "."
  funcionalDesbloqueio += String.format("%03d", itemRecDesbloqueios.desbloqueio.bloqueio.despesa.subfuncao.numero) + "."
  funcionalDesbloqueio += String.format("%04d", itemRecDesbloqueios.desbloqueio.bloqueio.despesa.programa.numero)
  
  descicaoFuncionalDesbloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.despesa.subfuncao.descricao
  
  acaoDesbloqueio = String.format("%04d", itemRecDesbloqueios.desbloqueio.bloqueio.despesa.acao.numero.toInteger())
  descricaoAcaoDesbloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.despesa.acao.descricao
  
  numeroNaturezaDespesaDesbloqueio = utilitarios.formatarCampo(mascaraNaturezaDespesa, itemRecDesbloqueios.desbloqueio.bloqueio.despesa.natureza.numero)
  descricaoNaturezaDespesaDesbloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.despesa.natureza.descricao
  
  valorDesbloqueio = itemRecDesbloqueios.desbloqueio.valor?:0.0
  imprimir "valorDesbloqueio: " + valorDesbloqueio
  valorBloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.valor?:0.0;
  
  processoAdministrativoDesbloqueio = ""
  if(itemRecDesbloqueios.desbloqueio.bloqueio.processoAdministrativo.numeroProcesso){
    processoAdministrativoDesbloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.processoAdministrativo.numeroProcesso
  }
  
  anoProcessoAdministrativoDesbloqueio = ""
  if(itemRecDesbloqueios.desbloqueio.bloqueio.processoAdministrativo.anoProcesso){
    anoProcessoAdministrativoDesbloqueio = itemRecDesbloqueios.desbloqueio.bloqueio.processoAdministrativo.anoProcesso
  }
  
  finalidadeDesbloqueio = "Sem Finalidade"
  if(itemRecDesbloqueios.desbloqueio.finalidade){
    finalidadeDesbloqueio = itemRecDesbloqueios.desbloqueio.finalidade
  }
  
  criteriosDesbloqueiosAnt = "desbloqueio.estadoCadastro.pronto = true and desbloqueio.entidade.id in ($entidade) and desbloqueio.bloqueio.id = $idBloqueio and desbloqueio.data <= ${itemRecDesbloqueios.desbloqueio.data.format("yyyy-MM-dd")} and desbloqueio.id != $idDesbloqueio"
  
  desbloqueiosAnteriores = fonteRecDesbloqueios.busca(campos: "desbloqueio.valor", criterio: criteriosDesbloqueiosAnt)?.sum { it.desbloqueio.valor }?:0
  valorBloqueio -= desbloqueiosAnteriores
  
  saldoDotacao = 0.0;
  saldoAtualDotacao = 0.0;
  
  fonteMovDespesa = Dados.contabilidade.v1.movimentacaoContabilDespesa;
  camposMovDespesa = "naturezaDespesa(id,numero,tipo), valorOrcado, valorCreditoAlteracaoOrcamentaria, valorOrigemAlteracaoOrcamentaria,"
  camposMovDespesa += " valorEmpenhadoBruto, valorEmpenhadoAnulado, valorBloqueado, valorDesbloqueado, dataMovimentacao, tipoRegistro"
  criterioMovDespesa = "entidade.id in ($itemRecDesbloqueios.desbloqueio.entidade.id) and despesa.id in ($itemRecDesbloqueios.desbloqueio.bloqueio.despesa.id) "
  criterioMovDespesa += " and naturezaDespesa.id in ($itemRecDesbloqueios.desbloqueio.bloqueio.despesa.natureza.id) and exercicio.ano = $anoDesbloqueio"
  criterioMovDespesa += " and dataMovimentacao <= " + itemRecDesbloqueios.desbloqueio.data.formatar("yyyy-MM-dd")
  criterioMovDespesa += " and (recursoEmpenho.id = $itemRecDesbloqueios.recursoVinculo.recurso.id or recursoDespesa.id = $itemRecDesbloqueios.recursoVinculo.recurso.id)"
  
  dadosMovDespesa = fonteMovDespesa.busca(campos: camposMovDespesa,
                                          criterio: criterioMovDespesa,
                                          ordenacao: "dataMovimentacao asc" )
  
  for(itemMovDespesa in dadosMovDespesa){ 
    
    movBloqueio = itemMovDespesa.valorBloqueado
    movDesbloqueio = itemMovDespesa.valorDesbloqueado
    
    saldoDotacao += itemMovDespesa.valorOrcado + ( ( itemMovDespesa.valorCreditoAlteracaoOrcamentaria - itemMovDespesa.valorOrigemAlteracaoOrcamentaria ) -
                                                  ( itemMovDespesa.valorEmpenhadoBruto - itemMovDespesa.valorEmpenhadoAnulado ) -
                                                  ( movBloqueio - movDesbloqueio ) )
  }
  
  
  saldoDotacao = saldoDotacao + valorBloqueio - valorDesbloqueio
  saldoAtualDotacao = saldoDotacao - valorBloqueio + valorDesbloqueio
  
  numeroRecursoDesbloqueio = utilitarios.formatarCampo(mascaraRecurso, itemRecDesbloqueios.recursoVinculo.recurso.numero)
  descricaoRecursoDesbloqueio = itemRecDesbloqueios.recursoVinculo.recurso.descricao
  valorRecursoDesbloqueio = itemRecDesbloqueios.recursoVinculo.valor
  
  listSaldoDotRec = [];
  listSaldoDotRec << [ data: dataDesbloqueio,
                      dataRegistro: dataRegistro,
                      nroRecurso: numeroRecursoDesbloqueio,
                      processoAdministrativoDesbloqueio: processoAdministrativoDesbloqueio,
                      anoProcessoAdministrativoDesbloqueio: anoProcessoAdministrativoDesbloqueio,
                      saldoDotacao: saldoDotacao,
                      valorBloqueado: valorBloqueio,
                      valorDesbloqueado: valorRecursoDesbloqueio,
                      saldoAtualDotacao: saldoAtualDotacao ]
  imprimir listSaldoDotRec
  
  listaRecursoDesbloqueio << [ numeroRecursoDesbloqueio: numeroRecursoDesbloqueio,
                              descricaoRecursoDesbloqueio: descricaoRecursoDesbloqueio,
                              valorRecursoDesbloqueio: valorRecursoDesbloqueio ]
  
  chaveMapaB = [ entidadeNome: entidadeNome,
                idDesbloqueio: idDesbloqueio,
                anoDesbloqueio: anoDesbloqueio,
                dataDesbloqueio: dataDesbloqueio,
                dataRegistro: dataRegistro,
                numeroDespesaDesbloqueio: numeroDespesaDesbloqueio,
                tipoDesbloqueio: tipoDesbloqueio ]
  
  if(mapaDesbloqueios[chaveMapaB]){
    
    if(mapaDesbloqueios[chaveMapaB].listaRecursoDesbloqueio){
      
      listaRecursoDesbloqueio = mapaDesbloqueios[chaveMapaB].listaRecursoDesbloqueio
      listaRecursoDesbloqueio << [ numeroRecursoDesbloqueio: numeroRecursoDesbloqueio,
                                  descricaoRecursoDesbloqueio: descricaoRecursoDesbloqueio,
                                  valorRecursoDesbloqueio: valorRecursoDesbloqueio ]
      
    }
    
    if(mapaDesbloqueios[chaveMapaB].listSaldoDotRec){
      listRec = mapaDesbloqueios[chaveMapaB].listSaldoDotRec
      listRec += listSaldoDotRec
    }
    
    mapaDesbloqueios[chaveMapaB] = [ numeroOrgaoDesbloqueio: numeroOrgaoDesbloqueio,
                                    dataRegistro: dataRegistro,
                                    descricaoOrgaoDesbloqueio: descricaoOrgaoDesbloqueio,
                                    numeroUnidadeDesbloqueio: numeroUnidadeDesbloqueio,
                                    descricaoUnidadeDesbloqueio: descricaoUnidadeDesbloqueio,
                                    funcionalDesbloqueio: funcionalDesbloqueio,
                                    descicaoFuncionalDesbloqueio: descicaoFuncionalDesbloqueio,
                                    acaoDesbloqueio: acaoDesbloqueio,
                                    descricaoAcaoDesbloqueio: descricaoAcaoDesbloqueio,
                                    numeroNaturezaDespesaDesbloqueio:numeroNaturezaDespesaDesbloqueio,
                                    descricaoNaturezaDespesaDesbloqueio: descricaoNaturezaDespesaDesbloqueio,
                                    valorDesbloqueio: valorDesbloqueio,
                                    processoAdministrativoDesbloqueio: processoAdministrativoDesbloqueio,
                                    anoProcessoAdministrativoDesbloqueio: anoProcessoAdministrativoDesbloqueio,
                                    finalidadeDesbloqueio: finalidadeDesbloqueio,
                                    saldoDotacao: saldoDotacao,
                                    saldoAtualDotacao: saldoAtualDotacao,
                                    listSaldoDotRec : listRec,
                                    listaRecursoDesbloqueio: listaRecursoDesbloqueio ]
  }else{
    mapaDesbloqueios[chaveMapaB] = [ numeroOrgaoDesbloqueio: numeroOrgaoDesbloqueio,
                                    dataRegistro: dataRegistro,
                                    descricaoOrgaoDesbloqueio: descricaoOrgaoDesbloqueio,
                                    numeroUnidadeDesbloqueio: numeroUnidadeDesbloqueio,
                                    descricaoUnidadeDesbloqueio: descricaoUnidadeDesbloqueio,
                                    funcionalDesbloqueio: funcionalDesbloqueio,
                                    descicaoFuncionalDesbloqueio: descicaoFuncionalDesbloqueio,
                                    acaoDesbloqueio: acaoDesbloqueio,
                                    descricaoAcaoDesbloqueio: descricaoAcaoDesbloqueio,
                                    numeroNaturezaDespesaDesbloqueio:numeroNaturezaDespesaDesbloqueio,
                                    descricaoNaturezaDespesaDesbloqueio: descricaoNaturezaDespesaDesbloqueio,
                                    valorDesbloqueio: valorDesbloqueio,
                                    processoAdministrativoDesbloqueio: processoAdministrativoDesbloqueio,
                                    anoProcessoAdministrativoDesbloqueio: anoProcessoAdministrativoDesbloqueio,
                                    finalidadeDesbloqueio: finalidadeDesbloqueio,
                                    saldoDotacao: saldoDotacao,
                                    saldoAtualDotacao: saldoAtualDotacao,
                                    listSaldoDotRec : listSaldoDotRec,
                                    listaRecursoDesbloqueio: listaRecursoDesbloqueio ]
  }
  
} // FIM DA BUSCA NA FONTE DE DADOS DOS RECURSOS.BLOQUEIOS

imprimir mapaDesbloqueios

// INSERINDO LINHA NO RELATÓRIO QUANDO INFORMADO O PARÂMETRO PROCESSO ADMINISTRATIVO
if(anoProcesso != nulo || numeroProcesso != nulo){
  
  mapaDesbloqueios.each{ chave, valor ->
    
    if(((numeroProcesso != nulo && anoProcesso != nulo) && ("$numeroProcesso" == "$valor.processoAdministrativoDesbloqueio" && "$anoProcesso" == "$valor.anoProcessoAdministrativoDesbloqueio")) ||
       ((numeroProcesso != nulo && anoProcesso == nulo) && ("$numeroProcesso" == "$valor.processoAdministrativoDesbloqueio")) ||
       ((numeroProcesso == nulo && anoProcesso != nulo) && ("$anoProcesso" == "$valor.anoProcessoAdministrativoDesbloqueio")) ) {
      linha = [ entidadeNome: chave.entidadeNome,
               dataRegistro: dataRegistro,
               idDesbloqueio: chave.idDesbloqueio,
               anoDesbloqueio: chave.anoDesbloqueio,
               dataDesbloqueio: chave.dataDesbloqueio,
               numeroDespesaDesbloqueio: chave.numeroDespesaDesbloqueio,
               tipoDesbloqueio: chave.tipoDesbloqueio,
               numeroOrgaoDesbloqueio: valor.numeroOrgaoDesbloqueio,
               numeroOrgao: valor.numeroOrgaoDesbloqueio,
               descricaoOrgaoDesbloqueio: valor.descricaoOrgaoDesbloqueio,
               numeroUnidadeDesbloqueio: valor.numeroUnidadeDesbloqueio,
               numeroUnidade: valor.numeroUnidadeDesbloqueio,
               descricaoUnidadeDesbloqueio: valor.descricaoUnidadeDesbloqueio,
               funcionalDesbloqueio: valor.funcionalDesbloqueio,
               descicaoFuncionalDesbloqueio: valor.descicaoFuncionalDesbloqueio,
               acaoDesbloqueio: valor.acaoDesbloqueio,
               descricaoAcaoDesbloqueio: valor.descricaoAcaoDesbloqueio,
               numeroNaturezaDespesaDesbloqueio: valor.numeroNaturezaDespesaDesbloqueio,
               descricaoNaturezaDespesaDesbloqueio: valor.descricaoNaturezaDespesaDesbloqueio,
               valorDesbloqueio: valor.valorDesbloqueio,
               processoAdministrativoDesbloqueio: valor.processoAdministrativoDesbloqueio,
               anoProcessoAdministrativoDesbloqueio: valor.anoProcessoAdministrativoDesbloqueio,
               finalidadeDesbloqueio: valor.finalidadeDesbloqueio,
               saldoDotacao: valor.saldoDotacao,
               saldoAtualDotacao: valor.saldoAtualDotacao,
               listSaldoDotRec : valor.listSaldoDotRec,
               listaRecursoDesbloqueio: valor.listaRecursoDesbloqueio,
               listaAssinaturas: listaAssinaturas ]
      if(ehCadastro){
        utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
      }
      fonte.inserirLinha(linha);
      
    } 
    
  }
  
}else{
  
  // INSERINDO LINHA NO RELATÓRIO EM FORMATO PADRÃO
  mapaDesbloqueios.each{ chave, valor ->
    linha = [ entidadeNome: chave.entidadeNome,
             dataRegistro: dataRegistro,
             idDesbloqueio: chave.idDesbloqueio,
             anoDesbloqueio: chave.anoDesbloqueio,
             dataDesbloqueio: chave.dataDesbloqueio,
             numeroDespesaDesbloqueio: chave.numeroDespesaDesbloqueio,
             tipoDesbloqueio: chave.tipoDesbloqueio,
             numeroOrgaoDesbloqueio: valor.numeroOrgaoDesbloqueio,
             numeroOrgao: valor.numeroOrgaoDesbloqueio,
             descricaoOrgaoDesbloqueio: valor.descricaoOrgaoDesbloqueio,
             numeroUnidadeDesbloqueio: valor.numeroUnidadeDesbloqueio,
             numeroUnidade: valor.numeroUnidadeDesbloqueio,
             descricaoUnidadeDesbloqueio: valor.descricaoUnidadeDesbloqueio,
             funcionalDesbloqueio: valor.funcionalDesbloqueio,
             descicaoFuncionalDesbloqueio: valor.descicaoFuncionalDesbloqueio,
             acaoDesbloqueio: valor.acaoDesbloqueio,
             descricaoAcaoDesbloqueio: valor.descricaoAcaoDesbloqueio,
             numeroNaturezaDespesaDesbloqueio: valor.numeroNaturezaDespesaDesbloqueio,
             descricaoNaturezaDespesaDesbloqueio: valor.descricaoNaturezaDespesaDesbloqueio,
             valorDesbloqueio: valor.valorDesbloqueio,
             processoAdministrativoDesbloqueio: valor.processoAdministrativoDesbloqueio,
             anoProcessoAdministrativoDesbloqueio: valor.anoProcessoAdministrativoDesbloqueio,
             finalidadeDesbloqueio: valor.finalidadeDesbloqueio,
             saldoDotacao: valor.saldoDotacao,
             saldoAtualDotacao: valor.saldoAtualDotacao,
             listSaldoDotRec : valor.listSaldoDotRec,
             listaRecursoDesbloqueio: valor.listaRecursoDesbloqueio,
             listaAssinaturas: listaAssinaturas,
             siaficIdentificacao: siaficIdentificacao ]
    
    if(ehCadastro){
      utilitarios.defineAssinatura(linha, ordemAcertividadeAssinatura)
    }
    fonte.inserirLinha(linha);
    
  }
  
}

retornar fonte;
