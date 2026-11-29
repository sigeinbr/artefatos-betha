utilitarios = importar('utilitarios_contabil_cloud');
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  numeroRecurso: Esquema.caracter,
  descricaoRecurso: Esquema.caracter,
  numeroRecursoFormatado: Esquema.caracter,
  ehRecursoSuperavit: Esquema.caracter,
  tipoRecurso: Esquema.caracter,
  valorDispDeCaixa: Esquema.numero,
  pagamentosAntecipados: Esquema.numero,
  valorEmpenhoRestos: Esquema.numero,
  valorEmpenhadoLiquidar: Esquema.numero,
  valorEmpenhadoLiquidadoPagar: Esquema.numero,
  valorRestosLiquidar: Esquema.numero,
  valorRestosLiquidadoPagar: Esquema.numero,
  valorObrigacoesExtra: Esquema.numero,
  valorSuperavitDeficit: Esquema.numero,
  valorSuperavitInicial: Esquema.numero,
  valorSuperavitUtilizado: Esquema.numero,
  listaAgrupamento: Esquema.lista(Esquema.objeto([ descricao: Esquema.caracter,
                                                   valorSuperavitInicial: Esquema.numero,
                                                   valorSuperavitUtilizado: Esquema.numero,
                                                   valorSaldo: Esquema.numero,
                                                   listaSegundoAgrupamento: Esquema.lista(Esquema.objeto([descricao: Esquema.caracter,
                                                                                                          valorSuperavitInicial: Esquema.numero,
                                                                                                          valorSuperavitUtilizado: Esquema.numero,
                                                                                                          valorSaldo: Esquema.numero]))])), 
  valorOrcado: Esquema.numero,
  valorArrecadado: Esquema.numero,
  valorExcesso: Esquema.numero,
  valorExcessoUtilizado: Esquema.numero,
  valorASuplementar: Esquema.numero,
  valorEmpenhado: Esquema.numero,
  valorSaldo: Esquema.numero,
  dataAtual: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([ cpf: Esquema.caracter,
                                                  nome: Esquema.caracter,
                                                  funcao: Esquema.caracter,
                                                  complemento: Esquema.caracter ])),
  siaficIdentificacao: Esquema.caracter ];

fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
exercicio = parametros.exercicio.valor;
consolidado = parametros.consolidado?.selecionado?.valor;
entidades = parametros.entidades?.selecionados?.valor?:null;
dataFim = parametros.dataFim?.valor?:null;
saldosIniciais = parametros.saldosIniciais?.selecionado?.valor?:"N";
p_visao = parametros.p_visao?.selecionado?.valor?:"DFR";
agrupar_recurso = parametros.agrupar_recurso.selecionado?.valor?:null;
p_tipoRecurso = parametros.p_tipoRecurso?.selecionado?.valor?:null;
p_categoriaRecurso = parametros.p_categoriaRecurso?.selecionado?.valor?:null;
p_nivel = ((parametros.p_nivelRecurso.valor?:null != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null);
p_conteudo_nivel = parametros?.p_conteudoNivel?.selecionados?.valor?:[];
p_recurso = parametros.p_recurso.valor?:null;
assinantes = parametros.assinantes?.selecionado?.valor?:null;
mesFim = dataFim.format('MM').toInteger();
mes_fim = Numeros.numero(mesFim.toString());
p_contaBancaria = parametros.p_contaBancaria?.selecionados?.valor?:null;
p_retencao = parametros.p_retencao?.selecionados?.valor?:null;
p_receitaExtraorcamentaria = parametros.p_receitaExtraorcamentaria?.selecionados?.valor?:null;
p_tipoReceitaExtraorcamentaria = parametros.p_tipoReceitaExtraorcamentaria?.selecionados?.valor?:null;
p_marcador = parametros.p_marcador?.selecionados?.valor?:null;
p_loteMarcador = parametros.p_loteMarcador?.selecionados?.valor?:null;
p_organograma = parametros.p_organograma?.selecionados?.valor?:nulo;
p_nivelOrganograma = (parametros.p_nivelOrganograma.valor?:null != null) ? Integer.valueOf(parametros.p_nivelOrganograma.valor) : null;
p_conteudoOrganograma = parametros?.p_conteudoOrganograma?.selecionados?.valor?:[];
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null

// VALIDACAO DOS PARAMETROS INFORMADOS PELO USUÁRIO
if(p_conteudo_nivel.size() > 0 && p_nivel == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, é necessário selecionar um nível!")
}
if(p_recurso != null && p_conteudo_nivel.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por recurso e por conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_conteudoOrganograma.size() > 0 && p_nivelOrganograma == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do organograma, é necessário selecionar um nível!")
}
if(p_organograma != null && p_conteudoOrganograma.size() > 0){
  suspender("\n[ERRO] - Não podemos aplicar o filtro por organograma e por conteúdo do nível de um organograma ao mesmo tempo. Selecione apenas uma das opções de filtro!")
}

if(p_recurso){
  p_recurso = p_recurso.toString().expressao(~/[\[\]]/).substituirPor("").replaceAll(",","','");
}

dataAtual = Datas.hoje().formatar('dd/MM/yyyy');
exercicioAnt = (exercicio-1);

listaEntidade = [];
dadosEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id",
                                                        criterio: (consolidado == "N" && entidades != null) ? "id in (${entidades.join(',')})" : "id > 0 ")
for(e in dadosEntidades){
  listaEntidade << e.id
}

entidade = listaEntidade.toString().expressao(~/[\[\]]/).substituirPor("");

//CONFIGURAÇÕES DO EXERCÍCIO 
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

idConfiguracaoRecurso = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
idConfiguracaoOrganograma = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};

idConfigRecurso = idConfiguracaoRecurso["id"];
idConfigOrganograma = idConfiguracaoOrganograma["id"]

mascaraOrganograma = utilitarios.formatacaoMascara(idConfiguracaoOrganograma);

//RECURSOS
def filtroList = [];
def niveisRecurso = [];
if(p_conteudo_nivel.size() > 0){
  if(idConfigRecurso == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso valida!")
  }
  niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(
    campos: "nivel, descricao, digitos",
    criterio : "configuracao.id = $idConfigRecurso"
  ).collect{it}.sort{it.nivel}
  for(it in p_conteudo_nivel){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivel}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivel}.digitos.sum() : 0
  def nvRecurso = niveisRecurso.find{it.nivel == p_nivel}
  for(it in p_conteudo_nivel){
    def aux = nvRecurso.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

// ORGANOGRAMAS
if(p_organograma){
  p_organograma = p_organograma.sort{it}
}
p_organograma_aux = "";

def filtroListOrg = [];
def niveisOrganogramas = [:];

for(niv in Dados.contabilidade.v1.niveisOrganogramas.busca(campos: "nivel, descricao, digitos",criterio : "configuracao.id = $idConfigOrganograma",ordenacao: "nivel asc")){
  chave = [nivel: niv.nivel]
  chaveAnt = [nivel: niv.nivel - 1]
  if(!niveisOrganogramas[chave]){
    niveisOrganogramas[chave] = [digitos: niv.digitos,
                                 descricao: niv.descricao,
                                 soma: niv.nivel == 1 ? niv.digitos : niveisOrganogramas[chaveAnt].soma + niv.digitos + 1]
  }
}

if(p_conteudoOrganograma.size() > 0){
  if(idConfigOrganograma == null){
    suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de organograma valida!")
  }
  for(it in p_conteudoOrganograma){
    if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){
      suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível organograma' aceita somente números! \nConteúdo com erro : ${it}")
    }
  }
  def qtdAnt = (niveisOrganogramas.findAll{it.key.nivel < p_nivelOrganograma}.size() > 0) ? niveisOrganogramas.findAll{it.key.nivel < p_nivelOrganograma}.collect{it.value}.digitos.sum() : 0
  def nvOrganograma = niveisOrganogramas.find{it.key.nivel == p_nivelOrganograma}
  for(it in p_conteudoOrganograma){
    def aux = nvOrganograma.value.digitos - "$it".tamanho()
    if(aux < 0){
      suspender("\n[ERRO] O conteúdo do nível do organograma informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvOrganograma.key.nivel}-${nvOrganograma.value.descricao}' aceita no máximo ${nvOrganograma.value.digitos} caracteres, \nconteúdo informado ${it}!")
    }
    filtroListOrg.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
  }
}

// ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinantes,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

//VARIAVEIS GLOBAIS
mapaRecurso = [:];
mapaRecursoSF = [:];
recursosAux = [];
linha = [];

mapSuperavit = [:];
mapOrganogramas = [:];

getSaldosDispRecursos = { parametroData, itemEntidade ->

  dadosSaldosDispRecursos = []

  for(enq in ['DISPONIVEL','COMPROMETIDO']){
   camposSaldosDispRecursos = "saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, enquadramento, recurso(id,numero,descricao,superavitFinanceiro), entidade.id,";
   camposSaldosDispRecursos += " contaBancariaEntidade.id, dinheiro, retencaoExercicio.retencao.descricao, receitaExtraExercicio.receitaExtra.descricao, retencaoExercicio.retencao.pagamentoAntecipado, receitaExtraExercicio.receitaExtra.tipo,";
   camposSaldosDispRecursos += " retencaoExercicio.id, receitaExtraExercicio.id";

   filtroSaldosDispRecursos = "enquadramento = '${enq}'"

   if(p_tipoRecurso == "ORDINARIO"){
      filtroSaldosDispRecursos += " and recurso.tipo = 'ORDINARIO'";
   }else if(p_tipoRecurso == "VINCULADO"){
      filtroSaldosDispRecursos += " and recurso.tipo = 'VINCULADO'";
   }

   if(p_categoriaRecurso == "PRINCIPAL"){
      filtroSaldosDispRecursos += " and recurso.superavitFinanceiro = false";
   }else if(p_categoriaRecurso == "SUPERAVIT"){
      filtroSaldosDispRecursos += " and recurso.superavitFinanceiro = true";
   }

   if(p_visao != 'SUPER_UTIL_O' && p_contaBancaria){
      p_contaBancaria = p_contaBancaria.toString().expressao(~/[\[\]]/).substituirPor("");
      filtroSaldosDispRecursos += " and (contaBancariaEntidade.id in (${p_contaBancaria}))";
   }

   if(p_retencao && p_receitaExtraorcamentaria){
      p_retencao = p_retencao.toString().expressao(~/[\[\]]/).substituirPor("");
      p_receitaExtraorcamentaria = p_receitaExtraorcamentaria.toString().expressao(~/[\[\]]/).substituirPor("");
      filtroSaldosDispRecursos += " and (retencaoExercicio.id in (${p_retencao}) or receitaExtraExercicio.id in (${p_receitaExtraorcamentaria}))"
   }

   if(p_retencao && p_receitaExtraorcamentaria == null){
      p_retencao = p_retencao.toString().expressao(~/[\[\]]/).substituirPor("");
      filtroSaldosDispRecursos += " and (retencaoExercicio.id in (${p_retencao}))";
   }

   if(p_receitaExtraorcamentaria && p_retencao == null){
      p_receitaExtraorcamentaria = p_receitaExtraorcamentaria.toString().expressao(~/[\[\]]/).substituirPor("");
      filtroSaldosDispRecursos += " and (receitaExtraExercicio.id in (${p_receitaExtraorcamentaria}))";
   }

   if(p_tipoReceitaExtraorcamentaria){
      filtroSaldosDispRecursos += " and (receitaExtraExercicio.receitaExtra.tipo in ('${p_tipoReceitaExtraorcamentaria.join("','")}'))";
   }

   if(p_marcador){
      filtroSaldosDispRecursos += " and (recurso.marcador.descricao in ('${p_marcador.join("','")}'))";
   }

   if(p_loteMarcador){
      filtroSaldosDispRecursos += " and (recurso.marcador.lote in ('${p_loteMarcador.join("','")}'))";
   }

   if(p_recurso){
      filtroSaldosDispRecursos += " and (recurso.numero in ('$p_recurso') or recurso.recursoPrincipal.numero in ('$p_recurso'))";
   }

   if(p_conteudo_nivel.size() > 0){
      filtroSaldosDispRecursos += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')} or ${filtroList.collect{"recurso.recursoPrincipal.${it}"}.join(' or ')})"
   }

   filtroSaldosDispRecursosEntidade = filtroSaldosDispRecursos.concat(" and entidade.id = $itemEntidade");

   dadosSaldosDispRecursos += Dados.contabilidade.v1.saldosDisponibilidadeRecursos.busca(campos: camposSaldosDispRecursos,
                                                                                          criterio: filtroSaldosDispRecursosEntidade,
                                                                                          parametros: parametroData).collect{it}
  }

  return dadosSaldosDispRecursos
}

if(p_visao in ['DFR','EXECUCAO','EXCESSO_UTIL','ARRECADADO_EMPENHADO','DISPONIBILIDADES','OBRIGACOES','SUPERAVIT','SUPER_UTIL','SUPER_UTIL_C','SUPER_UTIL_O','SUPER_UTIL_CO']){

  def getRecursos = {

    fonteRecursos = Dados.contabilidade.v1.recursos;
    camposRecursos = "id, numeroFormatado, numero, descricao, tipo, superavitFinanceiro, recursoSuperavitFinanceiro(id,numero,numeroFormatado,superavitFinanceiro)";
    criterioRecursos = "configuracao.id = $idConfigRecurso"

    if(p_tipoRecurso == "ORDINARIO"){
      criterioRecursos += " and tipo = 'ORDINARIO'";
    }else if(p_tipoRecurso == "VINCULADO"){
      criterioRecursos += " and tipo = 'VINCULADO'";
    }

    if(p_recurso){
      criterioRecursos += " and (numero in ('$p_recurso') or recursoSuperavitFinanceiro.numero in ('$p_recurso'))";
    }

    if(agrupar_recurso == "N"){
      if(p_categoriaRecurso == "PRINCIPAL"){
        criterioRecursos += " and superavitFinanceiro = false";
      }else if(p_categoriaRecurso == "SUPERAVIT"){
        criterioRecursos += " and superavitFinanceiro = true";
      }
    }

    if(p_conteudo_nivel.size() > 0) {
      criterioRecursos += " and (${filtroList.collect{"${it}"}.join(' or ')} or ${filtroList.collect{"recursoSuperavitFinanceiro.${it}"}.join(' or ')})"
    }

    dadosRecursos = fonteRecursos.busca(campos: camposRecursos,
                                        criterio: criterioRecursos);

    for(itemRecursos in dadosRecursos) {

      chaveMapaRecurso = [ numeroRecurso: itemRecursos.numero,
                           descricaoRecurso: itemRecursos.descricao,
                           ehRecursoSuperavit: itemRecursos.superavitFinanceiro ]

      //cria lista de recursos a serem adicionados no agrupamento SF, quando filtrado por recurso
      recursosAux << itemRecursos.id;
      recursosAux << itemRecursos.recursoSuperavitFinanceiro.id;

      if(!mapaRecurso[chaveMapaRecurso]) {
        mapaRecurso[chaveMapaRecurso] = [
          numeroRecursoFormatado: itemRecursos.numeroFormatado,
          numeroRecurso: itemRecursos.numero,
          ehRecursoSuperavit: itemRecursos.superavitFinanceiro,
          tipoRecurso: itemRecursos.tipo,
          numeroRecursoVinculadoSF: itemRecursos.recursoSuperavitFinanceiro.numero,
          valorDispDeCaixa: 0.0,
          pagamentosAntecipados: 0.0,
          valorEmpenhoRestos: 0.0,
          valorEmpenhadoLiquidar: 0.0,
          valorEmpenhadoLiquidadoPagar: 0.0,
          valorRestosLiquidar: 0.0,
          valorRestosLiquidadoPagar: 0.0,
          valorObrigacoesExtra: 0.0,
          valorOrcado: 0.0,
          valorArrecadado: 0.0,
          valorExcessoUtilizado: 0.0,
          valorEmpenhado: 0.0,
          valorSuperavitInicial: 0.0,
          valorSuperavitUtilizado: 0.0,
          valorSaldo: 0.0,
          listaAgrupamento: []
        ]
      }

      if(itemRecursos.superavitFinanceiro == true) {
        if(!mapaRecursoSF[chaveMapaRecurso]){
          mapaRecursoSF[chaveMapaRecurso] = [
            numeroRecursoFormatado: itemRecursos.numeroFormatado,
            numeroRecurso: itemRecursos.numero,
            ehRecursoSuperavit: itemRecursos.superavitFinanceiro,
            tipoRecurso: itemRecursos.tipo,
            numeroRecursoVinculadoSF: itemRecursos.recursoSuperavitFinanceiro.numero,
            valorDispDeCaixa: 0.0,
            pagamentosAntecipados: 0.0,
            valorEmpenhoRestos: 0.0,
            valorEmpenhadoLiquidar: 0.0,
            valorEmpenhadoLiquidadoPagar: 0.0,
            valorRestosLiquidar: 0.0,
            valorRestosLiquidadoPagar: 0.0,
            valorObrigacoesExtra: 0.0,
            valorOrcado: 0.0,
            valorArrecadado: 0.0,
            valorExcessoUtilizado: 0.0,
            valorEmpenhado: 0.0,
            valorSuperavitInicial: 0.0,
            valorSuperavitUtilizado: 0.0,
            valorSaldo: 0.0,
            listaAgrupamento: []
          ]
        }
      }

    } // FIM DO dadosRecursos

    recursosAux = recursosAux.unique();

    if(p_visao in ['SUPER_UTIL','SUPER_UTIL_C','SUPER_UTIL_O','SUPER_UTIL_CO']){

      idsRecursos = [];
      if(p_recurso){
        Dados.contabilidade.v1.recursos.busca(criterio: "numero in ('${p_recurso}') and configuracao.id = $idConfigRecurso", campos: "id").each{ itemRecursos ->
          idsRecursos << itemRecursos.id
        }
      }
      idsRecursos = ("" + idsRecursos).expressao(~/[\[\]]/).substituirPor("");
      // Se foi filtrado por recurso e agrupado SF no Principal
      // Incrementa o mapa de recurso com as chaves dos recursos percorridos, para buscar os valores a serem agrupados 
      if(idsRecursos && recursosAux != null) {

        criterioRecursos = "configuracao.id = $idConfigRecurso";
        criterioRecursos += " and (id in ($idsRecursos))";

        dadosRecursos = fonteRecursos.busca(campos: camposRecursos,
                                            criterio: criterioRecursos,
                                            ordenacao: "numero asc");

        for(itemRecursos in dadosRecursos) {

          chaveMapaRecurso = [ numeroRecurso: itemRecursos.numero,
                              descricaoRecurso: itemRecursos.descricao,
                              ehRecursoSuperavit: itemRecursos.superavitFinanceiro ]

          if(!mapaRecurso[chaveMapaRecurso]) {
            mapaRecurso[chaveMapaRecurso] = [
              numeroRecurso: itemRecursos.numero,
              numeroRecursoFormatado: itemRecursos.numeroFormatado,
              ehRecursoSuperavit: itemRecursos.superavitFinanceiro,
              numeroRecursoVinculadoSF: itemRecursos.recursoSuperavitFinanceiro.numero,
              descricaoRecurso: itemRecursos.descricao,
              tipoRecurso: itemRecursos.tipo,
              valorSuperavitInicial: 0.0,
              valorSuperavitUtilizado: 0.0,
            ]
          }

          if(itemRecursos.superavitFinanceiro == true) {
            if(!mapaRecursoSF[chaveMapaRecurso]){
              mapaRecursoSF[chaveMapaRecurso] = [
                numeroRecurso: itemRecursos.numero,
                numeroRecursoFormatado: itemRecursos.numeroFormatado,
                ehRecursoSuperavit: itemRecursos.superavitFinanceiro,
                numeroRecursoVinculadoSF: itemRecursos.recursoSuperavitFinanceiro.numero,
                descricaoRecurso: itemRecursos.descricao,
                tipoRecurso: itemRecursos.tipo,
                valorSuperavitInicial: 0.0,
                valorSuperavitUtilizado: 0.0,
              ]
            }
          }
        }
      }
    }

  } // FIM DO getRecursos

  def getDisponibilidadeRecursos = {

    valorEmpenhadoLiquidar = 0.0;
    valorEmpenhadoLiquidadoPagar = 0.0;
    valorRestosLiquidar = 0.0;
    valorRestosLiquidadoPagar = 0.0;

    // SALDO DISPONIBILIDADE DE RECURSOS
    parametroData = [dataInicial: (saldosIniciais == "N"? dataFim.format('yyyy-MM-dd'): "${exercicio}-01-01"),
                     dataFinal: dataFim.format('yyyy-MM-dd')]

    idsRecursos = [];

    for(itemEntidade in listaEntidade) {

      getSaldosDispRec = getSaldosDispRecursos(parametroData,itemEntidade)

      for(itemSDR in getSaldosDispRec) {

        valorDispDeCaixa = 0.0;
        pagamentosAntecipados = 0.0;
        valorEmpenhoRestos = 0.0;
        valorObrigacoesExtra = 0.0;

        isContaBancariaOuDinheiro = ((itemSDR.contaBancariaEntidade.id > 0 || itemSDR.dinheiro == true) ? true : false);
        isPagamentoAntecipado = ((itemSDR.retencaoExercicio.retencao.pagamentoAntecipado == true || itemSDR.receitaExtraExercicio.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO") ? true : false);
        isRetencaoOuReceita = ((itemSDR.retencaoExercicio.id > 0 || itemSDR.receitaExtraExercicio.id > 0) ? true : false);
        isTransferencia = (itemSDR.receitaExtraExercicio.receitaExtra.tipo in ["TRANSFERENCIA_FINANCEIRA","TRANSFERENCIA_DUODECIMO"] ? true : false);

        chave = [ numeroRecurso: itemSDR.recurso.numero,
                 descricaoRecurso: itemSDR.recurso.descricao,
                 ehRecursoSuperavit: itemSDR.recurso.superavitFinanceiro ];

        if(saldosIniciais == "N"){
          valorSaldo = itemSDR.saldoAtual;
        }else{
          valorSaldo = itemSDR.saldoAnterior;
        }

        if(itemSDR.enquadramento == 'DISPONIVEL') {
          valorDispDeCaixa = (isContaBancariaOuDinheiro ? valorSaldo : 0.0);
          pagamentosAntecipados = (isPagamentoAntecipado ? valorSaldo : 0.0);
        }else{
          valorEmpenhoRestos = (!isRetencaoOuReceita ? valorSaldo : 0.0);
          valorObrigacoesExtra = ((isRetencaoOuReceita && (!isPagamentoAntecipado || !isTransferencia)) ? valorSaldo : 0.0);
        }

        if(valorEmpenhoRestos != 0.0){
          idsRecursos << itemSDR.recurso.id
        }

        if(mapaRecurso[chave]){
          mapaRecurso[chave] << [ valorDispDeCaixa: (mapaRecurso[chave].valorDispDeCaixa + valorDispDeCaixa),
                                  pagamentosAntecipados: (mapaRecurso[chave].pagamentosAntecipados + pagamentosAntecipados),
                                  valorEmpenhoRestos: (mapaRecurso[chave].valorEmpenhoRestos + valorEmpenhoRestos),
                                  valorObrigacoesExtra: (mapaRecurso[chave].valorObrigacoesExtra + valorObrigacoesExtra) ]
        }
        if(mapaRecursoSF[chave]){
          mapaRecursoSF[chave] << [ valorDispDeCaixa: (mapaRecursoSF[chave].valorDispDeCaixa + valorDispDeCaixa),
                                    pagamentosAntecipados: (mapaRecursoSF[chave].pagamentosAntecipados + pagamentosAntecipados),
                                    valorEmpenhoRestos: (mapaRecursoSF[chave].valorEmpenhoRestos + valorEmpenhoRestos),
                                    valorObrigacoesExtra: (mapaRecursoSF[chave].valorObrigacoesExtra + valorObrigacoesExtra) ]
        }

      } // FIM DO dadosSaldosDispRecursos

      if(p_visao in ['DFR','OBRIGACOES','SUPERAVIT'] && idsRecursos != []){

        for(mes in 1..mesFim){

          dataFinal = (mes == mesFim ? dataFim.format('yyyy-MM-dd') : utilitarios.ultimoDiaMes(mes,exercicio).format('yyyy-MM-dd'));

          if(saldosIniciais == "N"){

            fonteBalanceteDiarioEmpenhos = Dados.contabilidade.v1.balanceteDiarioEmpenhos;
            camposBalanceteDiarioEmpenhos = "valorEmpenhado, valorLiquidado, valorPago, dataMovimentacao, "
            camposBalanceteDiarioEmpenhos += "recursoValidoExercicio(id,numero,descricao,superavitFinanceiro), empenho.recursoVinculo.recurso(id,numero,descricao,superavitFinanceiro), "
            camposBalanceteDiarioEmpenhos += "empenho.recursoVinculoDetalhamento.recurso(id,numero,descricao,superavitFinanceiro)";
            filtroBalanceteDiarioEmpenhos = "exercicio.ano = $exercicio and entidade.id = $itemEntidade "
            filtroBalanceteDiarioEmpenhos += "and data >= $exercicio-${String.format("%02d",mes)}-01 and data <= $dataFinal and resto = false "
            filtroBalanceteDiarioEmpenhos += "and (recurso.id in (${idsRecursos.unique().join(',')}) or empenho.recursoDetalhamento.id in (${idsRecursos.unique().join(',')}))"

            if(agrupar_recurso == "N"){
              if(p_categoriaRecurso == "PRINCIPAL"){
                filtroBalanceteDiarioEmpenhos += " and empenho.recursoDetalhamento.superavitFinanceiro = false";
              }else if(p_categoriaRecurso == "SUPERAVIT"){
                filtroBalanceteDiarioEmpenhos += " and empenho.recursoDetalhamento.superavitFinanceiro = true";
              }
            }

            dadosBalanceteDiarioEmpenhos = fonteBalanceteDiarioEmpenhos.busca(criterio: filtroBalanceteDiarioEmpenhos, campos: camposBalanceteDiarioEmpenhos)

            for (itemBalanceteDiarioEmpenhos in dadosBalanceteDiarioEmpenhos) {

              //* @CON-103126: Criada regra para demonstrar o recurso desdobrado no empenho, quando houver desmembramento.
              chave = [ numeroRecurso: itemBalanceteDiarioEmpenhos?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?:(itemBalanceteDiarioEmpenhos?.recursoValidoExercicio?.numero?:itemBalanceteDiarioEmpenhos.empenho.recursoVinculo.recurso.numero),
                        descricaoRecurso: itemBalanceteDiarioEmpenhos?.empenho?.recursoVinculoDetalhamento?.recurso?.descricao?:(itemBalanceteDiarioEmpenhos?.recursoValidoExercicio?.descricao?:itemBalanceteDiarioEmpenhos.empenho.recursoVinculo.recurso.descricao),
                        ehRecursoSuperavit: itemBalanceteDiarioEmpenhos?.empenho?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?:(itemBalanceteDiarioEmpenhos?.recursoValidoExercicio?.superavitFinanceiro?:itemBalanceteDiarioEmpenhos.empenho.recursoVinculo.recurso.superavitFinanceiro) ];

              valorEmpenhadoLiquidar = (itemBalanceteDiarioEmpenhos.valorEmpenhado - itemBalanceteDiarioEmpenhos.valorLiquidado)
              valorEmpenhadoLiquidadoPagar = (itemBalanceteDiarioEmpenhos.valorLiquidado - itemBalanceteDiarioEmpenhos.valorPago)

              if(mapaRecurso[chave]){
                mapaRecurso[chave] << [ valorEmpenhadoLiquidar: (mapaRecurso[chave].valorEmpenhadoLiquidar + valorEmpenhadoLiquidar),
                                        valorEmpenhadoLiquidadoPagar: (mapaRecurso[chave].valorEmpenhadoLiquidadoPagar + valorEmpenhadoLiquidadoPagar) ]
              }
              if(mapaRecursoSF[chave]){
                mapaRecursoSF[chave] << [ valorEmpenhadoLiquidar: (mapaRecursoSF[chave].valorEmpenhadoLiquidar + valorEmpenhadoLiquidar),
                                          valorEmpenhadoLiquidadoPagar: (mapaRecursoSF[chave].valorEmpenhadoLiquidadoPagar + valorEmpenhadoLiquidadoPagar) ]
              }

            }

          }

          fonteBalanceteRestosDiario = Dados.contabilidade.v1.balanceteRestosDiario;

          camposBalanceteRestosDiario = "valorLiquidadoAnulado, valorLiquidadoBruto, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarNaoProcessados,"
          camposBalanceteRestosDiario += "valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados,"
          camposBalanceteRestosDiario += "valorPagoAnuladoRestosPagarProcessados, valorPagoRestosPagarProcessados, valorInscritoRestosPagarProcessados, data,"
          camposBalanceteRestosDiario += "recurso(id,numero,descricao,superavitFinanceiro),"
          camposBalanceteRestosDiario += "empenho.recursoVinculo.recurso(id,numero,descricao,superavitFinanceiro), empenho.recursoVinculoDetalhamento.recurso(id,numero,descricao,superavitFinanceiro)"
          filtroBalanceteRestosDiario = "exercicio.ano = $exercicio and entidade.id = $itemEntidade"
          filtroBalanceteRestosDiario += " and (recurso.id in (${idsRecursos.unique().join(',')}) or recursoEmpenho.id in (${idsRecursos.unique().join(',')}) or empenho.recursoDetalhamento.id in (${idsRecursos.unique().join(',')}))"
          filtroBalanceteRestosDiario += " and data >= $exercicio-${String.format("%02d",mes)}-01 and data <= $dataFinal"

          if(agrupar_recurso == "N"){
            if(p_categoriaRecurso == "PRINCIPAL"){
              filtroBalanceteRestosDiario += " and recurso.superavitFinanceiro = false";
            }else if(p_categoriaRecurso == "SUPERAVIT"){
              filtroBalanceteRestosDiario += " and recurso.superavitFinanceiro = true";
            }
          }

          dadosBalanceteRestosDiario = fonteBalanceteRestosDiario.busca(criterio: filtroBalanceteRestosDiario,campos: camposBalanceteRestosDiario)

          for (itemBalanceteRestosDiario in dadosBalanceteRestosDiario) {

            //* @CON-103126: Criada regra para demonstrar o recurso desdobrado no empenho, quando houver desmembramento.
            //* @CON-140982: Corrigida a ordem de precedencia para priorizar o recurso desdobrado (recursoVinculoDetalhamento),
            //* igual ja era feito no bloco de Empenhos acima. Antes, o campo "recurso" (recurso pai/CO 0000) era priorizado,
            //* fazendo os valores de Restos - A liquidar/Liquidado a pagar de restos com desmembramento serem
            //* agrupados sempre na linha do recurso principal, em vez da fonte especifica do desdobramento.
            chave = [ numeroRecurso: itemBalanceteRestosDiario?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?:(itemBalanceteRestosDiario?.recurso?.numero?:itemBalanceteRestosDiario.empenho.recursoVinculo.recurso.numero),
                      descricaoRecurso: itemBalanceteRestosDiario?.empenho?.recursoVinculoDetalhamento?.recurso?.descricao?:(itemBalanceteRestosDiario?.recurso?.descricao?:itemBalanceteRestosDiario.empenho.recursoVinculo.recurso.descricao),
                      ehRecursoSuperavit: itemBalanceteRestosDiario?.empenho?.recursoVinculoDetalhamento?.recurso?.superavitFinanceiro?:(itemBalanceteRestosDiario?.recurso?.superavitFinanceiro?:itemBalanceteRestosDiario.empenho.recursoVinculo.recurso.superavitFinanceiro) ];

              valorRestosLiquidar = 0.0;
              valorRestosLiquidadoPagar = 0.0;

              if(saldosIniciais == "N"){
                valorRestosLiquidar = (itemBalanceteRestosDiario.valorLiquidadoAnulado - itemBalanceteRestosDiario.valorLiquidadoBruto + itemBalanceteRestosDiario.valorInscritoRestosPagarNaoProcessados + itemBalanceteRestosDiario.valorInscritoRestosPagarNaoProcessadosEmLiquidacao - itemBalanceteRestosDiario.valorCanceladoRestosPagarNaoProcessados - itemBalanceteRestosDiario.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao)
                valorRestosLiquidadoPagar = (itemBalanceteRestosDiario.valorLiquidadoBruto - itemBalanceteRestosDiario.valorLiquidadoAnulado + itemBalanceteRestosDiario.valorInscritoRestosPagarProcessados - itemBalanceteRestosDiario.valorPagoRestosPagarProcessados + itemBalanceteRestosDiario.valorPagoAnuladoRestosPagarProcessados - itemBalanceteRestosDiario.valorCanceladoRestosPagarProcessados - itemBalanceteRestosDiario.valorPagoRestosPagarNaoProcessados + itemBalanceteRestosDiario.valorPagoAnuladoRestosPagarNaoProcessados)
              }else{
                valorRestosLiquidar = (itemBalanceteRestosDiario.valorInscritoRestosPagarNaoProcessados + itemBalanceteRestosDiario.valorInscritoRestosPagarNaoProcessadosEmLiquidacao)
                valorRestosLiquidadoPagar = itemBalanceteRestosDiario.valorInscritoRestosPagarProcessados
              }

              if(mapaRecurso[chave]){
                mapaRecurso[chave] << [ valorRestosLiquidar: (mapaRecurso[chave].valorRestosLiquidar + valorRestosLiquidar),
                                        valorRestosLiquidadoPagar: (mapaRecurso[chave].valorRestosLiquidadoPagar + valorRestosLiquidadoPagar) ]
              }
              if(mapaRecursoSF[chave]){
                mapaRecursoSF[chave] << [ valorRestosLiquidar: (mapaRecursoSF[chave].valorRestosLiquidar + valorRestosLiquidar),
                                          valorRestosLiquidadoPagar: (mapaRecursoSF[chave].valorRestosLiquidadoPagar + valorRestosLiquidadoPagar) ]
              }

          }

        }

      }

    } // FIM DO listaEntidade

  } // FIM DO getDisponibilidadeRecursos

  def getExtratoReceita = {

    fonteExtratoReceitas = Dados.contabilidade.v1.registrosExtratoReceitas;

    camposExtratoReceitas = "id, idRegistro, tipoRegistro, tipoRegistroDetalhamento, data, valor, recurso(id,numero,descricao,superavitFinanceiro)"

    criterioExtratoReceitas = "exercicio.ano = $exercicio and entidade.id in ($entidade)";
    criterioExtratoReceitas += " and (dataMovimentacao >= $exercicio-01-01 and dataMovimentacao <= ${dataFim.format('yyyy-MM-dd')})";
    criterioExtratoReceitas += " and tipoRegistro not in ('ALTERACAO_ORCAMENTARIA_RECEITA')";

    if(p_tipoRecurso == "ORDINARIO"){
      criterioExtratoReceitas += " and recurso.tipo = 'ORDINARIO'";
    }else if(p_tipoRecurso == "VINCULADO"){
      criterioExtratoReceitas += " and recurso.tipo = 'VINCULADO'";
    }

    if(p_categoriaRecurso == "PRINCIPAL"){
      criterioExtratoReceitas += " and recurso.superavitFinanceiro = false";
    }else if(p_categoriaRecurso == "SUPERAVIT"){
      criterioExtratoReceitas += " and recurso.superavitFinanceiro = true";
    }

    if(p_recurso){
      criterioExtratoReceitas += " and recurso.numero in ('$p_recurso')";
    }

    if(p_conteudo_nivel.size() > 0){
      criterioExtratoReceitas += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')})"
    }

    ordenacaoExtratoReceitas = "entidade.id, dataMovimentacao asc";

    dadosExtratoReceitas = fonteExtratoReceitas.busca(campos: camposExtratoReceitas,
                                                      criterio: criterioExtratoReceitas,
                                                      ordenacao: ordenacaoExtratoReceitas)

    for(itemER in dadosExtratoReceitas) {

      valorOrcado = 0.0;
      valorArrecadado = 0.0;
      tipoRegistro = itemER.tipoRegistro.key;
      tipoRegistroDetalhamento = itemER.tipoRegistroDetalhamento.key;

      switch(tipoRegistro) {
        case "RECEITA_INICIAL":
          valorOrcado = (tipoRegistroDetalhamento == "DEDUCAO_RECEITA_INICIAL" ? (itemER.valor * -1) : itemER.valor ); break;
        case "ARRECADACAO_ORCAMENTARIA":
          valorArrecadado = (tipoRegistroDetalhamento == "ARRECADACAO_DEDUCAO" ? (itemER.valor * -1) : itemER.valor); break;
        case "ANULACAO_ARRECADACAO_ORCAMENTARIA":
          valorArrecadado = (tipoRegistroDetalhamento == "ANULACAO_ARRECADACAO_DEDUCAO" ? itemER.valor : (itemER.valor * -1) ); break;
        case "DEVOLUCAO_RECEITA":
          valorArrecadado = (itemER.valor * -1); break;
        case "LIQUIDACAO":
          valorArrecadado = itemER.valor; break;
        case "PAGAMENTO":
          valorArrecadado = itemER.valor; break;
        case "DESPESA_EXTRA":
          valorArrecadado = itemER.valor; break;
        case "ANULACAO_LIQUIDACAO":
          valorArrecadado = (tipoRegistroDetalhamento == "ANULACAO_LIQUIDACAO_RETENCAO" ? (itemER.valor * -1) : itemER.valor ); break;
        case "ANULACAO_PAGAMENTO":
          valorArrecadado = (tipoRegistroDetalhamento == "ANULACAO_PAGAMENTO_RETENCAO" ? (itemER.valor * -1) : itemER.valor ); break;
        case "ANULACAO_DESPESA_EXTRA":
          valorArrecadado = (tipoRegistroDetalhamento == "ANULACAO_DESPESA_EXTRA_RETENCAO" ? (itemER.valor * -1) : itemER.valor ); break;
      }

      chave = [ numeroRecurso: itemER.recurso.numero,
                descricaoRecurso: itemER.recurso.descricao,
                ehRecursoSuperavit: itemER.recurso.superavitFinanceiro ];

      if(mapaRecurso[chave]){
        mapaRecurso[chave] << [ valorOrcado: (mapaRecurso[chave].valorOrcado + valorOrcado),
                                valorArrecadado: (mapaRecurso[chave].valorArrecadado + valorArrecadado) ]
      }
      if(mapaRecursoSF[chave]){
        mapaRecursoSF[chave] << [ valorOrcado: (mapaRecursoSF[chave].valorOrcado + valorOrcado),
                                  valorArrecadado: (mapaRecursoSF[chave].valorArrecadado + valorArrecadado) ]

      }

    } // FIM DO dadosExtratoReceitas

  } // FIM DO getExtratoReceita

  def getExcessoArrecadacao = {

    criterioCreditoProposta = "(propostaOrcamentaria.dataSancao >= $exercicio-01-01 and propostaOrcamentaria.dataSancao <= ${dataFim.format('yyyy-MM-dd')})"

    if(entidades != null) {
      entidades = ("" + entidades).expressao(~/[\[\]]/).substituirPor(""); 
      criterioCreditoProposta = "(propostaOrcamentaria.dataSancao >= $exercicio-01-01 and propostaOrcamentaria.dataSancao <= ${dataFim.format('yyyy-MM-dd')}) and creditoOrcamentario.despesa.entidade.id in ($entidades)"
    }

    listaIdsAltOrcamentaria = [];

    fonteCreditoProposta = Dados.contabilidade.v1.creditoPropostaOrcamentaria;
    camposCreditoProposta = "id, creditoOrcamentario(id,valor,dataSancao), propostaOrcamentaria(id,titulo,dataSancao)"

    ordenacaoCreditoProposta = "creditoOrcamentario.despesa.entidade.id, propostaOrcamentaria.dataSancao"

    dadosCreditoProposta = fonteCreditoProposta.busca(campos: camposCreditoProposta,
                                                      criterio: criterioCreditoProposta,
                                                      ordenacao: ordenacaoCreditoProposta)

    for(itemCreditoProposta in dadosCreditoProposta) {
      listaIdsAltOrcamentaria.add(itemCreditoProposta.id)
    }

    if(listaIdsAltOrcamentaria.size() > 0) {

      fonteOrigensCredito = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
      camposOrigensCredito = "recursoVinculo.valor, recursoVinculo.recurso(id,numero,descricao,superavitFinanceiro), origemCreditoOrcamentarioVinculo.creditoOrcamentario(id,dataSancao)"
      ordenacaoOrigensCredOrcam = "origemCreditoOrcamentarioVinculo.despesa.entidade.id, recursoVinculo.recurso.id"

      criterioOrigensCredito = "origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento = 'EXCESSO_ARRECADACAO'"

      if(p_tipoRecurso == "ORDINARIO"){
        criterioOrigensCredito += " and recursoVinculo.recurso.tipo = 'ORDINARIO'";
      }else if(p_tipoRecurso == "VINCULADO"){
        criterioOrigensCredito += " and recursoVinculo.recurso.tipo = 'VINCULADO'";
      }

      if(p_recurso){
        criterioOrigensCredito += " and recursoVinculo.recurso.numero in ('$p_recurso')";
      }

      if(p_conteudo_nivel.size() > 0){
        criterioOrigensCredito += " and (${filtroList.collect{"recursoVinculo.recurso.${it}"}.join(' or ')})"
      }

      for(ids in listaIdsAltOrcamentaria.unique().collate(500)) {

        criterioOrigensCreditoAlteracoes = criterioOrigensCredito.concat(" and origemCreditoOrcamentarioVinculo.creditoOrcamentario.id in (${ids.join(",")})");

        dadosOrigensCredOrcam = fonteOrigensCredito.busca(campos: camposOrigensCredito,
                                                          criterio: criterioOrigensCreditoAlteracoes,
                                                          ordenacao: ordenacaoOrigensCredOrcam)

        for(itemOrigensCredOrcam in dadosOrigensCredOrcam) {

          valorExcessoUtilizado = 0.0 
          valorExcessoUtilizado = itemOrigensCredOrcam.recursoVinculo.valor;

          chave = [ numeroRecurso: itemOrigensCredOrcam.recursoVinculo.recurso.numero,
                    descricaoRecurso: itemOrigensCredOrcam.recursoVinculo.recurso.descricao,
                    ehRecursoSuperavit: itemOrigensCredOrcam.recursoVinculo.recurso.superavitFinanceiro ];

          if(mapaRecurso[chave]){
            mapaRecurso[chave].put("valorExcessoUtilizado",(mapaRecurso[chave].valorExcessoUtilizado + valorExcessoUtilizado))
          }
          if(mapaRecursoSF[chave]){
            mapaRecursoSF[chave].put("valorExcessoUtilizado",(mapaRecurso[chave].valorExcessoUtilizado + valorExcessoUtilizado))
          }

        } // FIM DA FONTE recursos.origensCreditosOrcamentarios

      } // FIM DO FOR listaIdsAltOrcamentaria

    } // FIM DO IF listaIdsAltOrcamentaria

  } // FIM DO getExcessoArrecadacao

  def getExtratoDespesa = {

    fonteExtratoDespesas = Dados.contabilidade.v1.registrosExtratoDespesas;

    camposExtratoDespesas = "id, idRegistro, tipoRegistro, tipoRegistroDetalhamento, data, valor, recurso(id,numero,descricao,superavitFinanceiro), recursoEmpenho(id,numero,descricao,superavitFinanceiro)"

    ordenacaoExtratoDespesas = "entidade.id,dataMovimentacao asc";

    criterioExtratoDespesas = "despesa.ano = $exercicio and entidade.id in ($entidade)";
    criterioExtratoDespesas += " and tipoRegistro in ('EMPENHO','ANULACAO_EMPENHO','COMPLEMENTO_EMPENHO')";

    if(p_tipoRecurso == "ORDINARIO"){
      criterioExtratoDespesas += " and (recurso.tipo = 'ORDINARIO' or recursoEmpenho.tipo = 'ORDINARIO')";
    }else if(p_tipoRecurso == "VINCULADO"){
      criterioExtratoDespesas += " and (recurso.tipo = 'VINCULADO' or recursoEmpenho.tipo = 'VINCULADO')";
    }

    if(p_categoriaRecurso == "PRINCIPAL"){
      criterioExtratoDespesas += " and recurso.superavitFinanceiro = false";
    }else if(p_categoriaRecurso == "SUPERAVIT"){
      criterioExtratoDespesas += " and recurso.superavitFinanceiro = true";
    }

    if(p_conteudo_nivel.size() > 0){
      criterioExtratoDespesas += " and (${filtroList.collect{"recurso.${it}"}.join(' or ')} or ${filtroList.collect{"recursoEmpenho.${it}"}.join(' or ')})";
    }

    if(p_recurso){
      criterioExtratoDespesas += " and (recurso.numero in ('$p_recurso') or recursoEmpenho.numero in ('$p_recurso'))";
    }

    for(mes in 1..mesFim) {

      dataInicial = "$exercicio-${String.format("%02d",mes)}-01"
      dataFinal = (mes == mesFim ? dataFim.format('yyyy-MM-dd') : utilitarios.ultimoDiaMes(mes,exercicio).format('yyyy-MM-dd'));

      criterioExtratoDespesasData = criterioExtratoDespesas.concat(" and (dataMovimentacao >= $dataInicial and dataMovimentacao <= $dataFinal)");

      dadosExtratoDespesas = fonteExtratoDespesas.busca(campos: camposExtratoDespesas,
                                                        criterio: criterioExtratoDespesasData,
                                                        ordenacao: ordenacaoExtratoDespesas)

      for(itemED in dadosExtratoDespesas) {

        valorEmpenhado = 0.0
        valorEmpenhado = (itemED.tipoRegistro.key == "ANULACAO_EMPENHO" ? (itemED.valor * -1) : itemED.valor);

        chave = [ numeroRecurso: itemED.recurso.numero,
                  descricaoRecurso: itemED.recurso.descricao,
                  ehRecursoSuperavit: itemED.recurso.superavitFinanceiro ];

        if(mapaRecurso[chave]){
          mapaRecurso[chave].put("valorEmpenhado",(mapaRecurso[chave].valorEmpenhado + valorEmpenhado))
        }
        if(mapaRecursoSF[chave]){
          mapaRecursoSF[chave].put("valorEmpenhado",(mapaRecurso[chave].valorEmpenhado + valorEmpenhado))
        }

      }

    } // FIM DO dadosExtratoDespesas

  } // FIM DO getExtratoDespesa

  // SALDO DISPONIBILIDADE DE RECURSOS
  def getDisponibilidadeRecursosSuperavit = {

    // SALDO INICIAL
    listaRecursosCadastrados = [];

    //? @CON-131340: Adequada regra, para buscar o superavit para as visões de superávit
    if(p_visao in ['SUPER_UTIL','SUPER_UTIL_C','SUPER_UTIL_O','SUPER_UTIL_CO']){

      for(ids in recursosAux.collate(100)){

        fonteDistribuicoesSuperavitFinanceiro = Dados.contabilidade.v1.distribuicoesSuperavitFinanceiro;
        camposDistribuicoesSuperavitFinanceiro = "id, valor, entidade.id, contaBancariaEntidade(id, descricao, conta(numero, digito, agencia(numeroAgencia, digitoAgencia))), recurso(id, numero, descricao, superavitFinanceiro), exercicio.ano"
        filtroDistribuicoesSuperavitFinanceiro = "recurso.id in (${ids.join(',')})" 

        if(p_contaBancaria){
          p_contaBancaria = p_contaBancaria.toString().expressao(~/[\[\]]/).substituirPor("");
      	  filtroDistribuicoesSuperavitFinanceiro += " and (contaBancariaEntidade.id in (${p_contaBancaria}))";
        }

        dadosDistribuicoesSuperavitFinanceiro = fonteDistribuicoesSuperavitFinanceiro.busca(criterio: filtroDistribuicoesSuperavitFinanceiro,
                                                                                            campos: camposDistribuicoesSuperavitFinanceiro)

        for (dist in dadosDistribuicoesSuperavitFinanceiro) {

          if(dist.exercicio.ano != exercicio){ continue; }
          if(entidade && dist.entidade.id in listaEntidade == false) { continue; }

          listaRecursosCadastrados << dist.recurso.id;

          chave = [ numeroRecurso: dist.recurso.numero,
                    descricaoRecurso: dist.recurso.descricao,
                    ehRecursoSuperavit: dist.recurso.superavitFinanceiro ];

          if(mapaRecurso[chave]){
            mapaRecurso[chave] << [ valorSuperavitInicial: mapaRecurso[chave].valorSuperavitInicial + dist.valor ]
          }

          if(mapaRecursoSF[chave]){
            mapaRecursoSF[chave] << [ valorSuperavitInicial: mapaRecursoSF[chave].valorSuperavitInicial + dist.valor ]
          }

        }

      }

    }

    parametroData = [ dataInicial: "$exercicio-01-01",
                      dataFinal: "$exercicio-01-01" ]

    for(itemEntidade in listaEntidade) {

      getSaldosDispRec = getSaldosDispRecursos(parametroData,itemEntidade)

      for(itemSDR in getSaldosDispRec) {

        chave = [ numeroRecurso: itemSDR.recurso.numero,
                  descricaoRecurso: itemSDR.recurso.descricao,
                  ehRecursoSuperavit: itemSDR.recurso.superavitFinanceiro ];

        if(itemSDR.recurso.id in listaRecursosCadastrados){ continue; }

        saldoAnterior = itemSDR.enquadramento == 'DISPONIVEL' ? itemSDR.saldoAnterior : itemSDR.saldoAnterior * -1;

        if(mapaRecurso[chave]){
          mapaRecurso[chave] << [ valorSuperavitInicial: mapaRecurso[chave].valorSuperavitInicial + saldoAnterior ]
        }
        if(mapaRecursoSF[chave]){
          mapaRecursoSF[chave] << [ valorSuperavitInicial: mapaRecursoSF[chave].valorSuperavitInicial + saldoAnterior ]
        }

      }

    }

    // ORIGENS DOS CRÉDITOS ORÇAMENTÁRIOS
    fonteOrigens = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
    camposOrigens = "origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio(origemCreditoOrcamentario(enquadramento)), origemCreditoOrcamentarioVinculo.creditoOrcamentario(exercicio(ano), id)," 
    camposOrigens += "origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao,recursoVinculo(recurso(id,numero,descricao,tipo,superavitFinanceiro),valor)"

    criterioOrigens = "origemCreditoOrcamentarioVinculo.creditoOrcamentario.exercicio.ano = $exercicio"
    criterioOrigens += " and origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento = 'SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR'"

    if(entidade){
      criterioOrigens += " and origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.id in ($entidade)"
    }

    dadosOrigens = fonteOrigens.busca(campos: camposOrigens,
                                      criterio: criterioOrigens)

    for(itemOrigens in dadosOrigens) {

      dataOrigem = itemOrigens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao.formatar('yyyy-MM-dd');

      if(dataOrigem <= dataFim.format('yyyy-MM-dd') && dataOrigem != '1800-01-01'){

        chaveMapaRecurso = [ numeroRecurso: itemOrigens.recursoVinculo.recurso.numero,
                             descricaoRecurso: itemOrigens.recursoVinculo.recurso.descricao,
                             ehRecursoSuperavit: itemOrigens.recursoVinculo.recurso.superavitFinanceiro ]

        if(mapaRecurso[chaveMapaRecurso]){
          mapaRecurso[chaveMapaRecurso] << [
            valorSuperavitUtilizado: mapaRecurso[chaveMapaRecurso].valorSuperavitUtilizado + itemOrigens.recursoVinculo.valor
          ]
        }
        if(mapaRecursoSF[chaveMapaRecurso]){
          mapaRecursoSF[chaveMapaRecurso] << [
            valorSuperavitUtilizado: mapaRecursoSF[chaveMapaRecurso].valorSuperavitUtilizado + itemOrigens.recursoVinculo.valor
          ]
        }

      }

    }

  } //FIM DO getDisponibilidadeRecursosSuperavit

  def getFiltroOrganograma = { desc ->

    filtro = " and (";
    for(item in p_organograma){
      if(p_organograma_aux != ""){p_organograma_aux += ","}
      p_organograma_aux += "'$item'"
    }

    fonteConfigOrganograma = Dados.contabilidade.v1.organogramas;
    camposConfigOrganograma = "configuracao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
    criterioConfigOrganograma = "configuracao.id = $idConfigOrganograma and numero in ($p_organograma_aux)"

    //percorre a fonte de organogramas para identificar o numero formatado
    def index = 0
    for(configOrganograma in fonteConfigOrganograma.busca(campos:camposConfigOrganograma,criterio:criterioConfigOrganograma,ordenacao:"numero asc")){
      for(item in p_organograma){
        if(configOrganograma.numero == item){
          numOrganograma = configOrganograma.numeroFormatadoReduzido;
          o =  Caracteres.substituir(numOrganograma,".", "");
          if(index == 0){
            filtro += "$desc like '$o%'";
          } else {
            filtro +=" or $desc like '$o%'";
          }
          break;
        }
        index++
      }
    }
    filtro += ")";

    return filtro;
  } //FIM DO getFiltroOrganograma

  def getSuperavit = {

    // SUPERÁVIT INICIAL
    listaDistribuicoes = [];

    for(ids in recursosAux.collate(100)){

      fonteDistribuicoesSuperavitFinanceiro = Dados.contabilidade.v1.distribuicoesSuperavitFinanceiro;
      camposDistribuicoesSuperavitFinanceiro = "id, entidade.id, valor, contaBancariaEntidade(id, descricao, conta(numero, digito, agencia(numeroAgencia, digitoAgencia))), recurso(id, numero, descricao, superavitFinanceiro), exercicio.ano"
      filtroDistribuicoesSuperavitFinanceiro = "recurso.id in (${ids.join(',')})" 

      dadosDistribuicoesSuperavitFinanceiro = fonteDistribuicoesSuperavitFinanceiro.busca(criterio: filtroDistribuicoesSuperavitFinanceiro,
                                                                                          campos: camposDistribuicoesSuperavitFinanceiro)

      for (dist in dadosDistribuicoesSuperavitFinanceiro) {

        if(dist.exercicio.ano != exercicio){ continue; }
        if(entidade && dist.entidade.id in listaEntidade == false) { continue; }

        listaDistribuicoes << [ numeroRecurso: dist.recurso.numero, descricaoRecurso: dist.recurso.descricao, ehRecursoSuperavit: dist.recurso.superavitFinanceiro, valorTotalDistribuicao: dist.valor];

        contaBancaria = dist?.contaBancariaEntidade?.conta?.numero?:"";
        if(contaBancaria != ""){
          if(dist.contaBancariaEntidade.conta.digito){
            contaBancaria += " - " + dist.contaBancariaEntidade.conta.digito;
          }
          contaBancaria += " / " + dist.contaBancariaEntidade.descricao;
        }else{
          contaBancaria = "Sem conta bancária informada";
        }

        if(p_visao != 'SUPER_UTIL_O'){

          chaveAgrupamento = [ numeroRecurso: dist.recurso.numero,
                               descricaoRecurso: dist.recurso.descricao,
                               ehRecursoSuperavit: dist.recurso.superavitFinanceiro,
                               tipo: 'CONTA_BANCARIA',
                               idTipo: dist?.contaBancariaEntidade?.id?:0 ]

          if(!mapSuperavit[chaveAgrupamento]){
            mapSuperavit[chaveAgrupamento] = [ descricao: contaBancaria,
                                               valorSuperavitInicial: dist.valor,
                                               valorSuperavitUtilizado: 0.0 ]
          }else{
            mapSuperavit[chaveAgrupamento] << [ valorSuperavitInicial: mapSuperavit[chaveAgrupamento].valorSuperavitInicial + dist.valor ]
          }

        }

      }

    }

    if(p_visao != 'SUPER_UTIL_C'){

      for(ids in recursosAux.collate(100)){

        fonteOrganogramasDistribuicaoSuperavitFinanceiro = Dados.contabilidade.v1.organogramasDistribuicaoSuperavitFinanceiro;
        camposOrganogramasDistribuicaoSuperavitFinanceiro = "distribuicaoSuperavitFinanceiro(valor, entidade.id, exercicio.ano, id, contaBancariaEntidade(id,descricao,conta(numero,digito)), valor, recurso(id, numero, descricao, superavitFinanceiro)),"
        camposOrganogramasDistribuicaoSuperavitFinanceiro += "organograma(numero, descricao, id), valor"

        filtroOrganogramasDistribuicaoSuperavitFinanceiro = "distribuicao.recurso.id in (${ids.join(',')})"

        dadosOrganogramasDistribuicaoSuperavitFinanceiro = fonteOrganogramasDistribuicaoSuperavitFinanceiro.busca(criterio: filtroOrganogramasDistribuicaoSuperavitFinanceiro,
                                                                                                                  campos: camposOrganogramasDistribuicaoSuperavitFinanceiro)

        for (org in dadosOrganogramasDistribuicaoSuperavitFinanceiro) {

          if(org.distribuicaoSuperavitFinanceiro.exercicio.ano != exercicio){ continue; }
          if(entidade && org.distribuicaoSuperavitFinanceiro.entidade.id in listaEntidade == false){ continue; }

          descOrganograma = (utilitarios.formatarCampo(mascaraOrganograma,org.organograma.numero) + " - " + org.organograma.descricao);

          contaBancaria = org?.distribuicaoSuperavitFinanceiro?.contaBancariaEntidade?.conta?.numero?:"";
          if(contaBancaria != ""){
            if(org.distribuicaoSuperavitFinanceiro.contaBancariaEntidade.conta.digito){
              contaBancaria += " - " + org.distribuicaoSuperavitFinanceiro.contaBancariaEntidade.conta.digito;
            }
            contaBancaria += " / " + org.distribuicaoSuperavitFinanceiro.contaBancariaEntidade.descricao;
          }else{
            contaBancaria = "Sem conta bancária informada";
          }

          if(p_visao in ['SUPER_UTIL_O']){

            chaveAgrupamento = [ numeroRecurso: org.distribuicaoSuperavitFinanceiro.recurso.numero,
                                 descricaoRecurso: org.distribuicaoSuperavitFinanceiro.recurso.descricao,
                                 ehRecursoSuperavit: org.distribuicaoSuperavitFinanceiro.recurso.superavitFinanceiro,
                                 tipo: "ORGANOGRAMA",
                                 idTipo: org?.organograma?.id?:0 ]

            if(!mapSuperavit[chaveAgrupamento]){
              mapSuperavit[chaveAgrupamento] = [ descricao: descOrganograma,
                                                 valorSuperavitInicial: org.valor,
                                                 valorSuperavitUtilizado: 0.0 ]
            }else{
              mapSuperavit[chaveAgrupamento] << [ valorSuperavitInicial: mapSuperavit[chaveAgrupamento].valorSuperavitInicial + org.valor ]
            }

          }else{

            chaveAgrupamento = [ numeroRecurso: org.distribuicaoSuperavitFinanceiro.recurso.numero,
                                 descricaoRecurso: org.distribuicaoSuperavitFinanceiro.recurso.descricao,
                                 ehRecursoSuperavit: org.distribuicaoSuperavitFinanceiro.recurso.superavitFinanceiro,
                                 tipo: "CONTA_BANCARIA_ORGANOGRAMA",
                                 idConta: org?.distribuicaoSuperavitFinanceiro?.contaBancariaEntidade?.id?:0,
                                 idOrganograma: org?.organograma?.id?:0 ]

            if(!mapOrganogramas[chaveAgrupamento]){
              mapOrganogramas[chaveAgrupamento] = [ descricaoConta: contaBancaria,
                                                    descricaoOrganograma: descOrganograma,
                                                    numeroOrganograma: org.organograma.numero,
                                                    valorSuperavitInicial: org.valor,
                                                    valorSuperavitUtilizado: 0.0 ]
            }

          }

        }

      }

    }

    // SUPERÁVIT UTILIZADO
    fonteOrigensCredito = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
    camposOrigensCredito = "recursoVinculo.valor, recursoVinculo(contaBancariaAdministradora(id,descricao,conta(numero,digito)),recurso(id,numero,descricao,superavitFinanceiro)),"
    camposOrigensCredito += "origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma(id,numero,descricao),origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao"

    ordenacaoOrigensCredOrcam = "origemCreditoOrcamentarioVinculo.despesa.entidade.id, recursoVinculo.recurso.id"

    criterioOrigensCredito = "origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento = 'SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR'"
    criterioOrigensCredito += " and origemCreditoOrcamentarioVinculo.creditoOrcamentario.exercicio.ano = $exercicio"

    if(entidade){ criterioOrigensCredito += " and origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.id in ($entidade)" }
    if(p_recurso){ criterioOrigensCredito += " and recursoVinculo.recurso.numero in ('$p_recurso')" }

    dadosOrigensCredOrcam = fonteOrigensCredito.busca(campos: camposOrigensCredito,
                                                      criterio: criterioOrigensCredito,
                                                      ordenacao: ordenacaoOrigensCredOrcam)

    for(itemOrigens in dadosOrigensCredOrcam) {

      dataOrigem = itemOrigens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao.formatar('yyyy-MM-dd');
      if(dataOrigem > dataFim.format('yyyy-MM-dd') || dataOrigem == '1800-01-01'){ continue; }

      organograma = itemOrigens?.origemCreditoOrcamentarioVinculo?.creditoOrcamentario?.despesa?.organograma?.numero?:"";
      descOrganograma = organograma != "" ? (utilitarios.formatarCampo(mascaraOrganograma,organograma) + " - " + itemOrigens.origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma.descricao) : "Sem organograma informado";

      contaBancaria = itemOrigens?.recursoVinculo?.contaBancariaAdministradora?.conta?.numero?:""; 
      if(contaBancaria != ""){
        if(itemOrigens.recursoVinculo.contaBancariaAdministradora.conta.digito){
          contaBancaria += " - " + itemOrigens.recursoVinculo.contaBancariaAdministradora.conta.digito
        }
        contaBancaria += " / " + itemOrigens.recursoVinculo.contaBancariaAdministradora.descricao;
      }else{
        contaBancaria = "Sem conta bancária informada"
      }

      mapSegundoAgrupamento = [:];

      if(p_visao in ['SUPER_UTIL_CO']){

        chaveAgrupamento = [ numeroRecurso: itemOrigens.recursoVinculo.recurso.numero,
                             descricaoRecurso: itemOrigens.recursoVinculo.recurso.descricao,
                             ehRecursoSuperavit: itemOrigens.recursoVinculo.recurso.superavitFinanceiro,
                             tipo: "CONTA_BANCARIA_ORGANOGRAMA",
                             idConta: itemOrigens?.recursoVinculo?.contaBancariaAdministradora?.id?:0,
                             idOrganograma: itemOrigens?.origemCreditoOrcamentarioVinculo?.creditoOrcamentario?.despesa?.organograma?.id?:0 ]

        if(!mapOrganogramas[chaveAgrupamento]){
          mapOrganogramas[chaveAgrupamento] = [ descricaoConta: contaBancaria,
                                                descricaoOrganograma: descOrganograma,
                                                numeroOrganograma: organograma,
                                                valorSuperavitInicial: 0.0,
                                                valorSuperavitUtilizado: itemOrigens.recursoVinculo.valor ]
        }else{
          mapOrganogramas[chaveAgrupamento] << [ valorSuperavitUtilizado: mapOrganogramas[chaveAgrupamento].valorSuperavitUtilizado + itemOrigens.recursoVinculo.valor ]
        }

      }else{

        chaveAgrupamento = [ numeroRecurso: itemOrigens.recursoVinculo.recurso.numero,
                             descricaoRecurso: itemOrigens.recursoVinculo.recurso.descricao,
                             ehRecursoSuperavit: itemOrigens.recursoVinculo.recurso.superavitFinanceiro,
                             tipo: p_visao in ['SUPER_UTIL_C'] ? "CONTA_BANCARIA" : "ORGANOGRAMA",
                             idTipo: p_visao in ['SUPER_UTIL_C'] ? (itemOrigens?.recursoVinculo?.contaBancariaAdministradora?.id?:0) : itemOrigens?.origemCreditoOrcamentarioVinculo?.creditoOrcamentario?.despesa?.organograma?.id?:0 ]  

        if(!mapSuperavit[chaveAgrupamento]){
          mapSuperavit[chaveAgrupamento] = [ descricao: p_visao == 'SUPER_UTIL_O' ? descOrganograma : contaBancaria,
                                             valorSuperavitInicial: 0.0,
                                             valorSuperavitUtilizado: itemOrigens.recursoVinculo.valor ]
        }else{
          mapSuperavit[chaveAgrupamento] << [ valorSuperavitUtilizado: mapSuperavit[chaveAgrupamento].valorSuperavitUtilizado + itemOrigens.recursoVinculo.valor ]
        }

      }

    }

  } // FIM getSuperavit

  def setAgrupamento = {

    for(map in mapaRecurso){

      chaveMapaRecurso = [ numeroRecurso: map.key.numeroRecurso,
                           descricaoRecurso: map.key.descricaoRecurso,
                           ehRecursoSuperavit: map.key.ehRecursoSuperavit ]

      //Valor Superávit Recurso
      valorSuperavitInicial = map?.value?.valorSuperavitInicial?:0.0;
      valorSuperavitUtilizado = map?.value?.valorSuperavitUtilizado?:0.0;

      switch(p_visao){
        case ["SUPER_UTIL_C","SUPER_UTIL_CO"]: tipo = ["CONTA_BANCARIA"]; descricaoLinhaFixa = "Sem conta bancária informada"; break;
        case "SUPER_UTIL_O": tipo = ["ORGANOGRAMA"]; descricaoLinhaFixa = "Sem organograma informado"; break;
      }

      mapAgrupamento = [:]
      listaAgrupamento = [];
      valorInicialAgrupado = 0.0;

      mapAux = mapSuperavit.findAll{it.key.numeroRecurso == map.key.numeroRecurso && it.key.descricaoRecurso == map.key.descricaoRecurso && it.key.ehRecursoSuperavit == map.key.ehRecursoSuperavit}

      if(p_visao in ['SUPER_UTIL_C','SUPER_UTIL_CO']){

        //Inicializa linha sem conta bancária
        if(p_contaBancaria == null){
          chave = [descricao: descricaoLinhaFixa]
          if(!mapAgrupamento[chave]){
            mapAgrupamento[chave] = [valorSuperavitInicial: valorSuperavitInicial,
                                     valorSuperavitUtilizado: valorSuperavitUtilizado,
                                     listaSegundoAgrupamento: []]
          }
        }

        for(aux in mapAux.sort{it.value.descricao}){

          if(p_contaBancaria && aux.key.idTipo in p_contaBancaria == false){ continue; }

          //Conta bancária informada
          if(aux.value.descricao != descricaoLinhaFixa){

            chave = [descricao: aux.value.descricao]
            if(!mapAgrupamento[chave]){
              mapAgrupamento[chave] = [valorSuperavitInicial: aux.value.valorSuperavitInicial,
                                       valorSuperavitUtilizado: aux.value.valorSuperavitUtilizado,
                                       listaSegundoAgrupamento: []]
            }

          if(valorSuperavitInicial != 0){
            //Atualiza linha sem conta bancária
            chave = [descricao: descricaoLinhaFixa]
            if(mapAgrupamento[chave]){
              mapAgrupamento[chave] << [valorSuperavitInicial: mapAgrupamento[chave].valorSuperavitInicial - aux.value.valorSuperavitInicial]
            }
          }

          if(valorSuperavitUtilizado != 0){
            //Atualiza linha sem conta bancária
            chave = [descricao: descricaoLinhaFixa]
            if(mapAgrupamento[chave]){
              mapAgrupamento[chave] << [valorSuperavitUtilizado: mapAgrupamento[chave].valorSuperavitUtilizado - aux.value.valorSuperavitUtilizado]
            }
          }

          }else{

            //Cadastro maior que o saldo de superávit
            if(aux.value.valorSuperavitInicial > valorSuperavitInicial){
              chave = [descricao: descricaoLinhaFixa]
              if(mapAgrupamento[chave]){
                mapAgrupamento[chave] << [valorSuperavitInicial: valorSuperavitInicial != 0 ? (mapAgrupamento[chave].valorSuperavitInicial - aux.value.valorSuperavitInicial) : (mapAgrupamento[chave].valorSuperavitInicial + aux.value.valorSuperavitInicial) ]
              }
            }

          }

        }

        if(p_visao in ['SUPER_UTIL_CO']){

          for(conta in mapAgrupamento.sort{it.key.descricao}){

            listaSegundoAgrupamento = [];
            valorInicial = 0.0;
            valorUtilizado = 0.0;

            mapAuxOrg = mapOrganogramas.findAll{it.key.numeroRecurso == map.key.numeroRecurso && it.key.descricaoRecurso == map.key.descricaoRecurso && it.key.ehRecursoSuperavit == map.key.ehRecursoSuperavit && it.value.descricaoConta == conta.key.descricao}

            if(mapAuxOrg != null){

              for(auxOrg in mapAuxOrg.findAll{it.value.descricaoOrganograma != "Sem organograma informado"}){

                if(p_organograma != null && auxOrg.value.numeroOrganograma in p_organograma == false) { continue; }

                valorInicial += auxOrg.value.valorSuperavitInicial
                valorUtilizado += auxOrg.value.valorSuperavitUtilizado

                listaSegundoAgrupamento << [descricao: auxOrg.value.descricaoOrganograma,
                                            valorSuperavitInicial: auxOrg.value.valorSuperavitInicial,
                                            valorSuperavitUtilizado: auxOrg.value.valorSuperavitUtilizado,
                                            valorSaldo: auxOrg.value.valorSuperavitInicial - auxOrg.value.valorSuperavitUtilizado]

              }

              if(p_organograma == null && (conta.value.valorSuperavitInicial != valorInicial || conta.value.valorSuperavitUtilizado != valorUtilizado)){

                listaSegundoAgrupamento << [descricao: "Sem organograma informado",
                                            valorSuperavitInicial: conta.value.valorSuperavitInicial - valorInicial,
                                            valorSuperavitUtilizado: conta.value.valorSuperavitUtilizado - valorUtilizado,
                                            valorSaldo: (conta.value.valorSuperavitInicial - valorInicial) - (conta.value.valorSuperavitUtilizado - valorUtilizado)]

              }

              chave = [descricao: conta.key.descricao]
              mapAgrupamento[chave] << [listaSegundoAgrupamento: listaSegundoAgrupamento]

            }else{

              if(p_organograma == null){
                listaSegundoAgrupamento << [descricao: "Sem organograma informado",
                                            valorSuperavitInicial: conta.value.valorSuperavitInicial,
                                            valorSuperavitUtilizado: conta.value.valorSuperavitUtilizado,
                                            valorSaldo: conta.value.valorSuperavitInicial - conta.value.valorSuperavitUtilizado]

                chave = [descricao: conta.key.descricao]
                mapAgrupamento[chave] << [listaSegundoAgrupamento: listaSegundoAgrupamento]
              }
            }

          }

        }

      }else if(p_visao in ['SUPER_UTIL_O']){

        //Inicializa linha sem organograma
        if(p_organograma == null && p_conteudoOrganograma.size() == 0){
          chave = [descricao: descricaoLinhaFixa]
          if(!mapAgrupamento[chave]){
            mapAgrupamento[chave] = [valorSuperavitInicial: valorSuperavitInicial,
                                     valorSuperavitUtilizado: valorSuperavitUtilizado,
                                     listaSegundoAgrupamento: []]
          }
        }

        for(aux in mapAux.sort{it.value.descricao}){

          if(p_organograma && aux.key.idTipo in p_organograma == false){ continue; }

          //Organograma informado
          if(aux.value.descricao != descricaoLinhaFixa){

            valorInicialAgrupado += aux.value.valorSuperavitInicial;

            chave = [descricao: aux.value.descricao]
            if(!mapAgrupamento[chave]){
              mapAgrupamento[chave] = [valorSuperavitInicial: aux.value.valorSuperavitInicial,
                                       valorSuperavitUtilizado: aux.value.valorSuperavitUtilizado,
                                       listaSegundoAgrupamento: []]
            }

          }

          if(valorSuperavitInicial != 0){
            //Atualiza linha sem organograma
            chave = [descricao: descricaoLinhaFixa]
            if(mapAgrupamento[chave]){
              mapAgrupamento[chave] << [valorSuperavitInicial: mapAgrupamento[chave].valorSuperavitInicial - aux.value.valorSuperavitInicial]
            }
          }

          if(valorSuperavitUtilizado != 0){
            //Atualiza linha sem organograma
            chave = [descricao: descricaoLinhaFixa]
            if(mapAgrupamento[chave]){
              mapAgrupamento[chave] << [valorSuperavitUtilizado: mapAgrupamento[chave].valorSuperavitUtilizado - aux.value.valorSuperavitUtilizado]
            }
          }

        }

        //Diferença caso o usuário não informe o valor total da distribuição de superávit nos organogramas
        valorTotalDistribuicao = listaDistribuicoes?.find{it.numeroRecurso == map.key.numeroRecurso && it.descricaoRecurso == map.key.descricaoRecurso && it.ehRecursoSuperavit == map.key.ehRecursoSuperavit}?.valorTotalDistribuicao?:0.0;
        valorSemOrganograma = valorTotalDistribuicao - valorInicialAgrupado;

        if(valorTotalDistribuicao > valorSuperavitInicial && valorSemOrganograma > 0){
          chave = [descricao: descricaoLinhaFixa]
          if(mapAgrupamento[chave]){
            mapAgrupamento[chave] << [ valorSuperavitInicial: mapAgrupamento[chave].valorSuperavitInicial - valorSemOrganograma ]
          }
        }

      }

      for(grupo in mapAgrupamento.sort{it.key.descricao}){
        if(p_visao != "SUPER_UTIL_CO" && grupo.value.valorSuperavitInicial == 0 && grupo.value.valorSuperavitUtilizado == 0) { continue; }

        valorSuperavitInicial = grupo.value.valorSuperavitInicial;
        valorSuperavitUtilizado = grupo.value.valorSuperavitUtilizado;

        if(p_visao == "SUPER_UTIL_CO"){
          if(grupo.value.listaSegundoAgrupamento.size() == 0){ continue; }
          if(p_organograma){
            valorSuperavitInicial = grupo.value.listaSegundoAgrupamento.collect{it.valorSuperavitInicial};
            valorSuperavitUtilizado = grupo.value.listaSegundoAgrupamento.collect{it.valorSuperavitUtilizado}
          }

        }

        listaAgrupamento << [descricao: grupo.key.descricao,
                             valorSuperavitInicial: valorSuperavitInicial,
                             valorSuperavitUtilizado: valorSuperavitUtilizado,
                             valorSaldo: grupo.value.valorSuperavitInicial - valorSuperavitUtilizado,
                             listaSegundoAgrupamento: grupo.value.listaSegundoAgrupamento]
      }

      if(mapaRecurso[chaveMapaRecurso]){
        mapaRecurso[chaveMapaRecurso] << [ listaAgrupamento: listaAgrupamento ]
      }
      if(mapaRecursoSF[chaveMapaRecurso]){
        mapaRecursoSF[chaveMapaRecurso] << [ listaAgrupamento: listaAgrupamento ]
      }

    }

  }

  // CHAMADA DAS FUNÇÕES RESPONSÁVEIS PELA BUSCA DOS DADOS
  getRecursos();

  if(p_visao in ['DFR','DISPONIBILIDADES','SUPERAVIT','OBRIGACOES']){
    getDisponibilidadeRecursos();
    for(map in mapaRecursoSF.findAll{ it.value.valorDispDeCaixa == 0.00 && it.value.pagamentosAntecipados == 0.00 && it.value.valorEmpenhadoLiquidar == 0.00 && it.value.valorEmpenhadoLiquidadoPagar == 0.00 && it.value.valorRestosLiquidar == 0.00 && it.value.valorRestosLiquidadoPagar == 0.00 && it.value.valorObrigacoesExtra == 0.00 && it.value.valorOrcado == 0.00 && it.value.valorArrecadado == 0.00 && it.value.valorExcessoUtilizado == 0.0 && it.value.valorEmpenhado == 0.00 }) {
      mapaRecursoSF.remove(map.key)
    }
  }else if(p_visao in ['EXECUCAO','EXCESSO_UTIL','ARRECADADO_EMPENHADO']){
    getExtratoReceita();
    getExcessoArrecadacao();
    getExtratoDespesa();
    for(map in mapaRecursoSF.findAll{ it.value.valorDispDeCaixa == 0.00 && it.value.pagamentosAntecipados == 0.00 && it.value.valorEmpenhoRestos == 0.00 && 
      it.value.valorObrigacoesExtra == 0.00 && it.value.valorOrcado == 0.00 && it.value.valorArrecadado == 0.00 &&
      it.value.valorExcessoUtilizado == 0.0 && it.value.valorEmpenhado == 0.00 }) {
      mapaRecursoSF.remove(map.key)
    }
  }else if(p_visao in ['SUPER_UTIL']){
    getDisponibilidadeRecursosSuperavit();
    for(map in mapaRecursoSF.findAll{ it.value.valorSuperavitInicial == 0.00 && it.value.valorSuperavitUtilizado == 0.00 }){
      mapaRecursoSF.remove(map.key)
    }
  }else if(p_visao in ['SUPER_UTIL_C','SUPER_UTIL_O','SUPER_UTIL_CO']){
    getDisponibilidadeRecursosSuperavit();
    getSuperavit();
    setAgrupamento();
    for(map in mapaRecursoSF.findAll{ it.value.valorSuperavitInicial == 0.00 && it.value.valorSuperavitUtilizado == 0.00 && it.value.listaAgrupamento.size() == 0 }){
      mapaRecursoSF.remove(map.key)
    }
  }

  listaSF = []
  for(map in mapaRecursoSF){
    listaSF << map.key.numeroRecurso
  }

  mapaRecurso.sort{ a, b -> a.key.numeroRecurso <=> b.key.numeroRecurso ?:
                            a.value.ehRecursoSuperavit <=> b.value.ehRecursoSuperavit }
             .each{ chave, valor ->

    valorSuperavitDeficit = 0.0;

    if(p_visao in ['EXECUCAO','EXCESSO_UTIL','ARRECADADO_EMPENHADO']){
      valorSuperavitDeficit = (valor.valorDispDeCaixa + valor.pagamentosAntecipados) - (valor.valorEmpenhoRestos + valor.valorObrigacoesExtra);
    }else if(p_visao in ['DISPONIBILIDADES']){
      valorSuperavitDeficit = (valor.valorDispDeCaixa + valor.pagamentosAntecipados);
    }else if(p_visao in ['DFR','SUPERAVIT']){
      valorSuperavitDeficit = (valor.valorDispDeCaixa + valor.pagamentosAntecipados) - (valor.valorEmpenhadoLiquidar + valor.valorEmpenhadoLiquidadoPagar + valor.valorRestosLiquidar + valor.valorRestosLiquidadoPagar + valor.valorObrigacoesExtra);
    }else if(p_visao in ['OBRIGACOES']){
      valorSuperavitDeficit = (valor.valorEmpenhadoLiquidar + valor.valorEmpenhadoLiquidadoPagar + valor.valorRestosLiquidar + valor.valorRestosLiquidadoPagar + valor.valorObrigacoesExtra);
    }

    valorExcesso = 0.0;
    valorExcesso = (valor.valorArrecadado - valor.valorOrcado);

    valorASuplementar = 0.0;
    valorASuplementar = (valorExcesso - valor.valorExcessoUtilizado);

    valorSuperavitInicial = 0.0;
    valorSuperavitUtilizado = 0.0;
    valorSaldo = 0.0;

    if(p_visao in ['SUPER_UTIL']){
      valorSuperavitInicial = valor.valorSuperavitInicial;
      valorSuperavitUtilizado = valor.valorSuperavitUtilizado;
      valorSaldo = (valor.valorSuperavitInicial - valor.valorSuperavitUtilizado);
    }else if(p_visao in ['SUPER_UTIL_C','SUPER_UTIL_O','SUPER_UTIL_CO']){
      if(valor.listaAgrupamento.size() > 0){
        valorSuperavitInicial = valor.listaAgrupamento.collect{it.valorSuperavitInicial}.sum();
        valorSuperavitUtilizado = valor.listaAgrupamento.collect{it.valorSuperavitUtilizado}.sum();
        valorSaldo = valorSuperavitInicial - valorSuperavitUtilizado;
      }
    }else{
      valorSaldo = (valor.valorArrecadado - valor.valorEmpenhado);
    }

    if(agrupar_recurso == "N" || (agrupar_recurso == "S" && valor.ehRecursoSuperavit == false && valor.numeroRecursoVinculadoSF in listaSF == false)) {

      //CON-74180
      if(p_visao in ['EXECUCAO']){
        permissivel = (valor.valorDispDeCaixa == 0.00 && valor.pagamentosAntecipados == 0.00 && valor.valorEmpenhoRestos == 0.00 && valor.valorObrigacoesExtra == 0.00 && valor.valorOrcado == 0.00 && valor.valorArrecadado == 0.00 && valor.valorExcessoUtilizado == 0.0 && valor.valorEmpenhado == 0.00);
      }else if(p_visao in ['EXCESSO_UTIL']){
        permissivel = (valor.valorDispDeCaixa == 0.00 && valor.pagamentosAntecipados == 0.00 && valor.valorEmpenhoRestos == 0.00 && valor.valorObrigacoesExtra == 0.00 && valor.valorOrcado == 0.00 && valor.valorArrecadado == 0.00 && valor.valorExcessoUtilizado == 0.0);
      }else if(p_visao in ['ARRECADADO_EMPENHADO']){
        permissivel = (valor.valorEmpenhado == 0.00 && valor.valorArrecadado == 0.00);
      }else if(p_visao in ['DFR','SUPERAVIT']){
        permissivel = (valor.valorDispDeCaixa == 0.00 && valor.pagamentosAntecipados == 0.00 && valor.valorEmpenhadoLiquidar == 0.00 && valor.valorEmpenhadoLiquidadoPagar == 0.00 && valor.valorRestosLiquidar == 0.00 && valor.valorRestosLiquidadoPagar == 0.00 && valor.valorObrigacoesExtra == 0.00 && valor.valorOrcado == 0.00 && valor.valorArrecadado == 0.00 && valor.valorExcessoUtilizado == 0.0 && valor.valorEmpenhado == 0.00);
      }else if(p_visao in ['OBRIGACOES']){
        permissivel = (valor.valorEmpenhadoLiquidar == 0.00 && valor.valorEmpenhadoLiquidadoPagar == 0.00 && valor.valorRestosLiquidar == 0.00 && valor.valorRestosLiquidadoPagar == 0.00 && valor.valorObrigacoesExtra == 0.00);
      }else if(p_visao in ['DISPONIBILIDADES']){
        permissivel = (valor.valorDispDeCaixa == 0.00 && valor.pagamentosAntecipados == 0.00);
      }else if(p_visao in ['SUPER_UTIL']){
        permissivel = (valor.valorSuperavitInicial == 0.00 && valor.valorSuperavitUtilizado == 0.00);
      }else if(p_visao in ['SUPER_UTIL_C','SUPER_UTIL_O','SUPER_UTIL_CO']){
        permissivel = (valor.listaAgrupamento.size() == 0);
      }

      if(!permissivel){
        def line = [
          numeroRecurso: chave.numeroRecurso,
          descricaoRecurso: ((valor.ehRecursoSuperavit == true) ? "(SF) - " + chave.descricaoRecurso : ""  + chave.descricaoRecurso),
          numeroRecursoFormatado: valor.numeroRecursoFormatado,
          ehRecursoSuperavit: valor.ehRecursoSuperavit,
          tipoRecurso: valor.tipoRecurso,
          valorDispDeCaixa: valor.valorDispDeCaixa,
          pagamentosAntecipados: valor.pagamentosAntecipados,
          valorEmpenhoRestos: valor.valorEmpenhoRestos,
          valorEmpenhadoLiquidar: valor.valorEmpenhadoLiquidar,
          valorEmpenhadoLiquidadoPagar: valor.valorEmpenhadoLiquidadoPagar,
          valorRestosLiquidar: valor.valorRestosLiquidar,
          valorRestosLiquidadoPagar: valor.valorRestosLiquidadoPagar,
          valorObrigacoesExtra: valor.valorObrigacoesExtra,
          valorSuperavitDeficit: valorSuperavitDeficit,
          valorOrcado: valor.valorOrcado,
          valorArrecadado: valor.valorArrecadado,
          valorExcesso: valorExcesso,
          valorExcessoUtilizado: valor.valorExcessoUtilizado,
          valorASuplementar: valorASuplementar,
          valorEmpenhado: valor.valorEmpenhado,
          valorSaldo: valorSaldo,
          valorSuperavitInicial: valorSuperavitInicial,
          valorSuperavitUtilizado: valorSuperavitUtilizado,
          listaAgrupamento: valor?.listaAgrupamento?:[],
          dataAtual: dataAtual,
          listaAssinaturas: listaAssinaturas,
          siaficIdentificacao: siaficIdentificacao
        ];
        // println JSON.escrever([
        //   tipo: "permissivel",
        //   registro: line
        // ])
        linha << line
      }
    }

    if (agrupar_recurso == "S") {

      mapaRecursoSF.each{ a, b ->

        valorSuperavitDeficitSF = 0.0;

        if(p_visao in ['EXECUCAO','EXCESSO_UTIL','ARRECADADO_EMPENHADO']){
          valorSuperavitDeficitSF = (b.valorDispDeCaixa + b.pagamentosAntecipados) - (b.valorEmpenhoRestos + b.valorObrigacoesExtra);
        }else if(p_visao in ['DISPONIBILIDADES']){
          valorSuperavitDeficitSF = (b.valorDispDeCaixa + b.pagamentosAntecipados);
        }else if(p_visao in ['DFR','SUPERAVIT']){
          valorSuperavitDeficitSF = (b.valorDispDeCaixa + b.pagamentosAntecipados) - (b.valorEmpenhadoLiquidar + b.valorEmpenhadoLiquidadoPagar + b.valorRestosLiquidar + b.valorRestosLiquidadoPagar + b.valorObrigacoesExtra);
        }else if(p_visao in ['OBRIGACOES']){
          valorSuperavitDeficitSF = (b.valorEmpenhadoLiquidar + b.valorEmpenhadoLiquidadoPagar + b.valorRestosLiquidar + b.valorRestosLiquidadoPagar + b.valorObrigacoesExtra);
        }

        valorExcessoSF = 0.0;
        valorExcessoSF = (b.valorArrecadado - b.valorOrcado);

        valorASuplementarSF = 0.0;
        valorASuplementarSF = (valorExcessoSF - b.valorExcessoUtilizado);

        valorSuperavitInicialSF = 0.0;
        valorSuperavitUtilizadoSF = 0.0;
        valorSaldoSF = 0.0;

        if(p_visao in ['SUPER_UTIL']){
          valorSuperavitInicialSF = b.valorSuperavitInicial;
          valorSuperavitUtilizadoSF = b.valorSuperavitUtilizado;
          valorSaldoSF = (valorSuperavitInicialSF - valorSuperavitUtilizadoSF);
        }else if(p_visao in ['SUPER_UTIL_C','SUPER_UTIL_O','SUPER_UTIL_CO']){
          if(b.listaAgrupamento.size() > 0){
            valorSuperavitInicialSF = b.listaAgrupamento.collect{it.valorSuperavitInicial}.sum();
            valorSuperavitUtilizadoSF = b.listaAgrupamento.collect{it.valorSuperavitUtilizado}.sum();
            valorSaldoSF = valorSuperavitInicialSF - valorSuperavitUtilizadoSF;
          }
        }else{
          valorSaldoSF = (b.valorArrecadado - b.valorEmpenhado);
        }

        if(a.numeroRecurso == valor.numeroRecursoVinculadoSF) {

          linha << [
            numeroRecurso: chave.numeroRecurso,
            descricaoRecurso: chave.descricaoRecurso,
            numeroRecursoFormatado: valor.numeroRecursoFormatado,
            ehRecursoSuperavit: valor.ehRecursoSuperavit,
            tipoRecurso: valor.tipoRecurso,
            valorDispDeCaixa: valor.valorDispDeCaixa + b.valorDispDeCaixa,
            pagamentosAntecipados: valor.pagamentosAntecipados + b.pagamentosAntecipados,
            valorEmpenhoRestos: valor.valorEmpenhoRestos + b.valorEmpenhoRestos,
            valorEmpenhadoLiquidar: valor.valorEmpenhadoLiquidar + b.valorEmpenhadoLiquidar,
            valorEmpenhadoLiquidadoPagar: valor.valorEmpenhadoLiquidadoPagar + b.valorEmpenhadoLiquidadoPagar,
            valorRestosLiquidar: valor.valorRestosLiquidar + b.valorRestosLiquidar,
            valorRestosLiquidadoPagar: valor.valorRestosLiquidadoPagar + b.valorRestosLiquidadoPagar,
            valorObrigacoesExtra: valor.valorObrigacoesExtra + b.valorObrigacoesExtra,
            valorSuperavitDeficit: valorSuperavitDeficit + valorSuperavitDeficitSF,
            valorOrcado: valor.valorOrcado + b.valorOrcado,
            valorArrecadado: valor.valorArrecadado + b.valorArrecadado,
            valorExcesso: valorExcesso + valorExcessoSF,
            valorExcessoUtilizado: valor.valorExcessoUtilizado + b.valorExcessoUtilizado,
            valorASuplementar: valorASuplementar + valorASuplementarSF,
            // valorEmpenhado: valor.valorEmpenhado + b.valorEmpenhado,
            valorEmpenhado: valor.valorEmpenhado + 0, //? CON-131207 - este registro de empenho já está sendo somado no recurso principal, o empenho não teve movimento no superávit
            valorSaldo: valorSaldo + valorSaldoSF,
            valorSuperavitInicial: valorSuperavitInicial + valorSuperavitInicialSF,
            valorSuperavitUtilizado: valorSuperavitUtilizado + valorSuperavitUtilizadoSF,
            listaAgrupamento: valor?.listaAgrupamento?:[],
            dataAtual: dataAtual,
            listaAssinaturas: listaAssinaturas,
            siaficIdentificacao: siaficIdentificacao
          ];
          // println JSON.escrever([
          //   tipo: "mapaRecursoSF",
          //   registtro: b,
          //   valido: true
          // ])
        }else{
          // println JSON.escrever([
          //   tipo: "mapaRecursoSF",
          //   registtro: b,
          //   valido: false
          // ])
        }

      } // FIM DO mapaRecursoSF

    } // FIM DO agrupar_recurso

  }  // FIM DO mapaRecurso

}

for(i in linha){
  // println JSON.escrever(i)
  fonte.inserirLinha(i)
}

retornar fonte;