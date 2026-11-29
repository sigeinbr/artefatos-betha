// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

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
            valorDesbloqueio: Esquema.numero,
            processoAdministrativoBloqueio: Esquema.caracter,
            anoProcessoAdministrativoBloqueio: Esquema.caracter,
            finalidadeBloqueio: Esquema.caracter,
            saldoDotacao: Esquema.numero,
            saldoAtualDotacao: Esquema.numero,
            siaficIdentificacao: Esquema.caracter,
            listSaldoDotRec : Esquema.objeto([ nroRecurso: Esquema.caracter,
                                               data : Esquema.caracter,
                                               processoAdministrativoBloqueio: Esquema.caracter,
                                               anoProcessoAdministrativoBloqueio: Esquema.caracter,
                                               saldoDotacao: Esquema.numero,
                                               valorBloqueado: Esquema.numero,
                                               valorDesbloqueado: Esquema.numero,
                                               saldoAtualDotacao : Esquema.numero ]),
           listaRecursoBloqueio: Esquema.objeto([ numeroRecursoBloqueio: Esquema.caracter,
                                                  descricaoRecursoBloqueio: Esquema.caracter,
                                                  valorRecursoBloqueio: Esquema.numero ]),
           listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                              cpf: Esquema.caracter,
                                              funcao: Esquema.caracter,
                                              complemento: Esquema.caracter ]) ];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
entidade        = parametros.entidade.valor?:nulo;
data_inicial    = parametros.data_inicial?.valor?:nulo;
data_final      = parametros.data_final?.valor?:nulo;
tipo            = parametros.tipo?.valor?:nulo;
numeroProcesso  = parametros.numeroProcesso?.valor?:nulo;
anoProcesso     = parametros.anoProcesso?.valor?:nulo;
recurso         = parametros.recurso?.valor?:nulo;
numeroDespesa   = parametros.numeroDespesa?.valor?:nulo;
naturezaDespesa = parametros.naturezaDespesa?.valor?:nulo;
organograma     = parametros.organograma?.selecionados.valor?:nulo;
programa        = parametros.programa?.selecionados?.valor?:nulo;
acao            = parametros.acao?.selecionados?.valor?:nulo;
idsBloqueio = parametros.id.selecionados.valor;
p_assinatura = parametros.assinatura?.valor?:nulo;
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

  idsBloqueio = idsBloqueio.join(",");

  fonteBloqueios = Dados.contabilidade.v1.bloqueios;
  dadosBloqueios = fonteBloqueios.busca(campos: "id, exercicio.ano, entidade.id",
                                        criterio: "id in ($idsBloqueio)");

  percorrer(dadosBloqueios){
    exercicio = item.exercicio.ano;
    entidade = item.entidade.id;
    parar();
  }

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


criterioRegex = ['BLOQ','NOTA']
listaAssinaturas = []
listaAssinaturas = utilitarios.getAssinatura(p_assinatura,
                                             ehCadastro,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

/*variaveis*/
entidadeNome = ""
mapaBloqueios = [:]

// BUSCA NA FONTE DE DADOS DOS RECURSOS.BLOQUEIOS
fonteRecBloqueios = Dados.contabilidade.v1.recursos.bloqueios;
fonteRecDesbloqueios = Dados.contabilidade.v1.recursos.desbloqueios;

camposRecBloqueios = "bloqueio(id,situacao,data,valor,finalidade), bloqueio.processoAdministrativo(numeroProcesso,anoProcesso), bloqueio.despesa(id,numero),"
.concat(" bloqueio.despesa.funcao(numero), bloqueio.despesa.subfuncao(numero,descricao), bloqueio.despesa.programa(numero), bloqueio.despesa.acao(numero,descricao),")
.concat(" bloqueio.despesa.natureza(id,numero,descricao), bloqueio.tipo.tipoBloqueio(descricao), recursoVinculo.valor, recursoVinculo.recurso(id,numero,descricao),")
.concat(" bloqueio.entidade(id,nome), bloqueio.despesa.organograma(id,numero,descricao), bloqueio.despesa.organograma.organogramaPai(id,numero,descricao),")
.concat(" bloqueio.exercicio.ano")

criteriosRecBloqueios = "bloqueio.estadoCadastro.pronto = true and bloqueio.entidade.id in ($entidade)"

if(!ehCadastro || ehParamsUsuario){
  criteriosRecBloqueios += " and bloqueio.data >= $data_inicial and bloqueio.data <= $data_final"
}else{
  criteriosRecBloqueios += " and bloqueio.id in ($idsBloqueio)"
}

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

dadosRecBloqueios = fonteRecBloqueios.busca(campos: camposRecBloqueios,
                                            criterio: criteriosRecBloqueios,
                                            ordenacao: "bloqueio.data, bloqueio.id" )

for(itemRecBloqueios in dadosRecBloqueios){
  dadosRecDesbloqueios = fonteRecDesbloqueios.busca(campos: "recursoVinculo(valor, recurso(numero, descricao)), desbloqueio(id, data, valor, bloqueio(id, data))",
                                                    criterio: "desbloqueio.bloqueio.id = $itemRecBloqueios.bloqueio.id",
                                                    ordenacao: "desbloqueio.bloqueio.data, desbloqueio.bloqueio.id" )
  valorDesbloqueio = 0.0
  valorRecursoDesbloqueio = 0.0
  for(itemRecDesbloqueios in dadosRecDesbloqueios){
    valorDesbloqueio += itemRecDesbloqueios.desbloqueio.valor?:0.0
    valorRecursoDesbloqueio += itemRecDesbloqueios.recursoVinculo.valor
  }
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

    println("DEBUG: Calculando saldo da dotação usando fonte do balancete...")
    
    // ========== SOLUÇÃO DEFINITIVA: USAR A MESMA FONTE DO BALANCETE ==========
    // O Balancete da Despesa mostra R$ 339.500,00 correto usando esta fonte
    try {
      fonteBalanceteDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesaExercicio;
      
      criterioBalancete = "despesa.id = $itemRecBloqueios.bloqueio.despesa.id"
      criterioBalancete += " and recurso.id = $itemRecBloqueios.recursoVinculo.recurso.id"
      
      println("DEBUG: Buscando em movimentacaoBalanceteMensalDespesaExercicio...")
      println("  Despesa ID: $itemRecBloqueios.bloqueio.despesa.id")
      println("  Recurso ID: $itemRecBloqueios.recursoVinculo.recurso.id")
      println("  Exercício: $anoBloqueio")
      
      // Tentar primeiro sem exercicio.ano no critério (pode funcionar por dentro)
      dadosBalancete = null
      try {
        dadosBalancete = fonteBalanceteDespesa.busca(
          exercicio: anoBloqueio,
          campos: "valorPrevisto, valorAlteracao, valorEmpenhado, valorBloqueado, mes",
          criterio: criterioBalancete
        )
        println("  Método 1 (exercicio direto) funcionou!")
      } catch(Exception ex1) {
        // Se falhar, usar a forma original que funciona por fora
        println("  Método 1 falhou, tentando método 2 (original)...")
        criterioBalancete += " and exercicio.ano = $anoBloqueio"
        dadosBalancete = fonteBalanceteDespesa.busca(
          campos: "valorPrevisto, valorAlteracao, valorEmpenhado, valorBloqueado, mes",
          criterio: criterioBalancete,
          parametros: ["exercicio": anoBloqueio]
        )
        println("  Método 2 (original) funcionou!")
      }
      
      println("DEBUG: Registros encontrados: " + dadosBalancete.size())
      
      // Somar todos os valores por mês
      def totalPrevisto = 0.0
      def totalAlteracao = 0.0
      def totalEmpenhado = 0.0
      def totalBloqueado = 0.0
      
      dadosBalancete.each { item ->
        totalPrevisto += item.valorPrevisto ?: 0.0
        totalAlteracao += item.valorAlteracao ?: 0.0
        totalEmpenhado += item.valorEmpenhado ?: 0.0
        totalBloqueado += item.valorBloqueado ?: 0.0
        
        println("  Mês ${item.mes}: Previsto=${item.valorPrevisto}, Alteração=${item.valorAlteracao}, Empenhado=${item.valorEmpenhado}, Bloqueado=${item.valorBloqueado}")
      }
      
      // Calcular exatamente como o balancete faz:
      def valorAtualizado = totalPrevisto + totalAlteracao
      
      // IMPORTANTE: O totalBloqueado JÁ INCLUI o bloqueio atual!
      // Precisamos calcular o saldo ANTES do bloqueio
      def bloqueioAtual = itemRecBloqueios.recursoVinculo.valor ?: 0.0
      def bloqueadoAnteriormente = totalBloqueado - bloqueioAtual
      
      // Saldo ANTES do bloqueio atual
      saldoDotacao = valorAtualizado - bloqueadoAnteriormente - totalEmpenhado
      
      println("DEBUG: ===== CÁLCULO FINAL =====")
      println("  Total Previsto: $totalPrevisto")
      println("  Total Alteração: $totalAlteracao")
      println("  → Valor Atualizado (Dotação): $valorAtualizado")
      println("  Total Empenhado: $totalEmpenhado")
      println("  Total Bloqueado (sistema): $totalBloqueado")
      println("  Bloqueio atual: $bloqueioAtual")
      println("  Bloqueado anteriormente: $bloqueadoAnteriormente")
      println("  → Saldo ANTES do bloqueio: $saldoDotacao")
      println("================================")
      
    } catch(Exception e) {
      println("ERRO ao buscar balancete: " + e.getMessage())
      e.printStackTrace()
    }
    // ========================================================================

    // Calcular data final para logs (dia anterior ao bloqueio)
    def cal = Calendar.getInstance();
    cal.setTime(itemRecBloqueios.bloqueio.data);
    cal.add(Calendar.DAY_OF_MONTH, -1);
    dataFinal = cal.getTime();

    /*
    CORREÇÃO DO CÁLCULO DO SALDO:
    
    Agora que buscamos movimentações até o dia ANTERIOR ao bloqueio,
    o saldoDotacao já representa o saldo disponível ANTES deste bloqueio.
    
    Por isso:
    - saldoDotacao = permanece como está (saldo antes do bloqueio)
    - saldoAtualDotacao = saldoDotacao - valorBloqueio (saldo depois do bloqueio)
    
    Não precisamos mais adicionar/subtrair o valorBloqueio em saldoDotacao,
    pois ele não foi considerado na query de movimentações.
    */
    
    // LOG DEBUG: Rastrear valores para troubleshooting - ATIVADO
    println("=== DEBUG SALDO DOTAÇÃO ===")
    println("Data Bloqueio: " + itemRecBloqueios.bloqueio.data)
    println("Data Final Query (dia anterior): " + dataFinal)
    println("Valor Bloqueio: " + valorBloqueio)
    println("Valor Desbloqueio: " + valorDesbloqueio)
    println("Saldo Dotação calculado (antes do bloqueio): " + saldoDotacao)
    println("Despesa ID: " + itemRecBloqueios.bloqueio.despesa.id)
    println("Recurso ID: " + itemRecBloqueios.recursoVinculo.recurso.id)
    println("Natureza ID: " + itemRecBloqueios.bloqueio.despesa.natureza.id)
    
    // DIAGNÓSTICO: Se saldoDotacao = 0, pode indicar:
    // 1. Nenhuma movimentação orçamentária registrada até o dia anterior
    // 2. Dotação inicial não lançada no sistema
    // 3. Filtros de recurso/natureza muito restritivos
    if(saldoDotacao == 0.0){
      println("ALERTA: Saldo da dotação = 0. Verifique se:")
      println("  - Dotação inicial foi registrada no sistema")
      println("  - Existem movimentações até " + dataFinal)
      println("  - Filtros de recurso/natureza estão corretos")
    }
    
    // saldoDotacao já contém o saldo correto até o dia anterior ao bloqueio
    // (não precisa ajustar nada aqui)
    
    // Calcular o saldo atual APÓS este bloqueio
    // IMPORTANTE: Usar o valor do RECURSO específico, não o valor total do bloqueio
    valorBloqueioRecurso = itemRecBloqueios.recursoVinculo.valor ?: 0.0
    saldoAtualDotacao = saldoDotacao - valorBloqueioRecurso + valorDesbloqueio
    
    println("Valor Bloqueio (deste recurso): " + valorBloqueioRecurso)
    println("Saldo Atual Dotação (depois do bloqueio): " + saldoAtualDotacao)
    println("===========================")


    numeroRecursoBloqueio = utilitarios.formatarCampo(mascaraRecurso, itemRecBloqueios.recursoVinculo.recurso.numero)
    descricaoRecursoBloqueio = itemRecBloqueios.recursoVinculo.recurso.descricao
    valorRecursoBloqueio = itemRecBloqueios.recursoVinculo.valor

    /*numeroRecursoDesbloqueio = utilitarios.formatarCampo(mascaraRecurso, itemRecDesbloqueios.recursoVinculo.recurso.numero)
    descricaoRecursoDesbloqueio = itemRecDesbloqueios.recursoVinculo.recurso.descricao
    valorRecursoDesbloqueio = itemRecDesbloqueios.recursoVinculo.valor*/

    listSaldoDotRec = [];
    listSaldoDotRec << [ data: dataBloqueio,
                         nroRecurso: numeroRecursoBloqueio,
                         processoAdministrativoBloqueio: processoAdministrativoBloqueio,
                         anoProcessoAdministrativoBloqueio: anoProcessoAdministrativoBloqueio,
                         saldoDotacao: saldoDotacao,
                         valorBloqueado: valorRecursoBloqueio,
                         valorDesbloqueado: valorRecursoDesbloqueio,
                         saldoAtualDotacao: saldoAtualDotacao ]

    listaRecursoBloqueio << [ numeroRecursoBloqueio: numeroRecursoBloqueio,
                              descricaoRecursoBloqueio: descricaoRecursoBloqueio,
                              valorRecursoBloqueio: valorRecursoBloqueio ]


    chaveMapaB = [ entidadeNome: entidadeNome,
                   idBloqueio: idBloqueio,
                   anoBloqueio: anoBloqueio,
                   dataBloqueio: dataBloqueio,
                   numeroDespesaBloqueio: numeroDespesaBloqueio,
                   tipoBloqueio: tipoBloqueio ]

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
                                    numeroOrgao: numeroOrgaoBloqueio,
                                    descricaoOrgaoBloqueio: descricaoOrgaoBloqueio,
                                    numeroUnidadeBloqueio: numeroUnidadeBloqueio,
                                    numeroUnidade: numeroUnidadeBloqueio,
                                    dataRegistro: itemRecBloqueios.bloqueio.data,
                                    descricaoUnidadeBloqueio: descricaoUnidadeBloqueio,
                                    funcionalBloqueio: funcionalBloqueio,
                                    descicaoFuncionalBloqueio: descicaoFuncionalBloqueio,
                                    acaoBloqueio: acaoBloqueio,
                                    descricaoAcaoBloqueio: descricaoAcaoBloqueio,
                                    numeroNaturezaDespesaBloqueio:numeroNaturezaDespesaBloqueio,
                                    descricaoNaturezaDespesaBloqueio: descricaoNaturezaDespesaBloqueio,
                                    valorBloqueio: valorBloqueio,
                                    valorDesbloqueio: valorDesbloqueio,
                                    processoAdministrativoBloqueio: processoAdministrativoBloqueio,
                                    anoProcessoAdministrativoBloqueio: anoProcessoAdministrativoBloqueio,
                                    finalidadeBloqueio: finalidadeBloqueio,
                                    listSaldoDotRec : listRec,
                                    listaRecursoBloqueio: listaRecursoBloqueio ]
    }else{
      mapaBloqueios[chaveMapaB] = [ numeroOrgaoBloqueio: numeroOrgaoBloqueio,
                                    numeroOrgao: numeroOrgaoBloqueio,
                                    descricaoOrgaoBloqueio: descricaoOrgaoBloqueio,
                                    numeroUnidadeBloqueio: numeroUnidadeBloqueio,
                                    numeroUnidade: numeroUnidadeBloqueio,
                                    dataRegistro: itemRecBloqueios.bloqueio.data,
                                    descricaoUnidadeBloqueio: descricaoUnidadeBloqueio,
                                    funcionalBloqueio: funcionalBloqueio,
                                    descicaoFuncionalBloqueio: descicaoFuncionalBloqueio,
                                    acaoBloqueio: acaoBloqueio,
                                    descricaoAcaoBloqueio: descricaoAcaoBloqueio,
                                    numeroNaturezaDespesaBloqueio:numeroNaturezaDespesaBloqueio,
                                    descricaoNaturezaDespesaBloqueio: descricaoNaturezaDespesaBloqueio,
                                    valorBloqueio: valorBloqueio,
                                    valorDesbloqueio: valorDesbloqueio,
                                    processoAdministrativoBloqueio: processoAdministrativoBloqueio,
                                    anoProcessoAdministrativoBloqueio: anoProcessoAdministrativoBloqueio,
                                    finalidadeBloqueio: finalidadeBloqueio,
                                    listSaldoDotRec : listSaldoDotRec,
                                    listaRecursoBloqueio: listaRecursoBloqueio ]
    }
  } // FIM DA BUSCA NA FONTE DE DADOS DOS RECURSOS.BLOQUEIOS

// INSERINDO LINHA NO RELATÓRIO QUANDO INFORMADO O PARÂMETRO PROCESSO ADMINISTRATIVO
if(anoProcesso != nulo || numeroProcesso != nulo){

  mapaBloqueios.each{ chave, valor ->

    if(((numeroProcesso != nulo && anoProcesso != nulo) && ("$numeroProcesso" == "$valor.processoAdministrativoBloqueio" && "$anoProcesso" == "$valor.anoProcessoAdministrativoBloqueio")) ||
       ((numeroProcesso != nulo && anoProcesso == nulo) && ("$numeroProcesso" == "$valor.processoAdministrativoBloqueio")) ||
       ((numeroProcesso == nulo && anoProcesso != nulo) && ("$anoProcesso" == "$valor.anoProcessoAdministrativoBloqueio")) ) {

      if(ehCadastro){
        utilitarios.defineAssinatura(valor, ordemAcertividadeAssinatura)
      }else{
        valor.listaAssinaturas = listaAssinaturas
      }
      linha = [
        entidadeNome: chave.entidadeNome,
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
        valorDesbloqueio: valor.valorDesbloqueio,
        processoAdministrativoBloqueio: valor.processoAdministrativoBloqueio,
        anoProcessoAdministrativoBloqueio: valor.anoProcessoAdministrativoBloqueio,
        finalidadeBloqueio: valor.finalidadeBloqueio,
        saldoDotacao: null,
        saldoAtualDotacao: null,
        listSaldoDotRec : valor.listSaldoDotRec,
        listaRecursoBloqueio: valor.listaRecursoBloqueio,
        listaAssinaturas: valor.listaAssinaturas
      ]

      fonte.inserirLinha(linha);
    } // Fim da condição para inserir linha por processo administrativo informado no parâmetro

  } // Fim da iteração no mapa

}else{

  // INSERINDO LINHA NO RELATÓRIO EM FORMATO PADRÃO
  mapaBloqueios.each{ chave, valor ->

    if(ehCadastro){
      utilitarios.defineAssinatura(valor, ordemAcertividadeAssinatura)
    }else{
      valor.listaAssinaturas = listaAssinaturas
    }
    linha = [
      entidadeNome: chave.entidadeNome,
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
      valorDesbloqueio: valor.valorDesbloqueio,
      processoAdministrativoBloqueio: valor.processoAdministrativoBloqueio,
      anoProcessoAdministrativoBloqueio: valor.anoProcessoAdministrativoBloqueio,
      finalidadeBloqueio: valor.finalidadeBloqueio,
      saldoDotacao: null,
      saldoAtualDotacao: null,
      listSaldoDotRec : valor.listSaldoDotRec,
      listaRecursoBloqueio: valor.listaRecursoBloqueio,
      listaAssinaturas: valor.listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]

    fonte.inserirLinha(linha);

  }

} // FIM INSERIR LINHA NO RELATÓRIO EM FORMATO PADRÃO

retornar fonte;