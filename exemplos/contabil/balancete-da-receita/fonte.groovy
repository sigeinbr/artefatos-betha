utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao();

utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";

esquema = [
  entidadeId: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  numeroOrganograma: Esquema.caracter,
  descOrganograma: Esquema.caracter,
  numeroReceita: Esquema.caracter,
  numeroNaturezaReceita: Esquema.caracter,
  descNaturezaReceita: Esquema.caracter,
  numeroRecurso: Esquema.caracter,
  descRecurso: Esquema.caracter,
  ehDeducao: Esquema.caracter,
  tipoRegistro: Esquema.inteiro,
  descDeducao: Esquema.caracter,
  valorLancado: Esquema.numero,
  valorLancadoCSV: Esquema.numero,
  valorPrevisto: Esquema.numero,
  valorPrevistoCSV: Esquema.numero,
  valorAlteracao: Esquema.numero,
  valorAlteracaoCSV: Esquema.numero,
  valorRealizado: Esquema.numero,
  valorInicioPeriodo: Esquema.numero,
  valorFimPeriodo: Esquema.numero,
  valorFimPeriodoCSV: Esquema.numero,
  valorPeriodo: Esquema.numero,
  valorPeriodoCSV: Esquema.numero,
  tipoNatureza: Esquema.caracter,
  mesInicio: Esquema.caracter,
  mesFim: Esquema.caracter,
  coluna: Esquema.caracter,
  valorRealizadoProg1: Esquema.numero,
  valorRealizadoProg2: Esquema.numero,
  valorRealizadoProg3: Esquema.numero,
  valorRealizadoProg4: Esquema.numero,
  valorRealizadoProg5: Esquema.numero,
  valorRealizadoProg6: Esquema.numero,
  valorRealizadoProg7: Esquema.numero,
  valorRealizadoProg8: Esquema.numero,
  valorRealizadoProg9: Esquema.numero,
  valorRealizadoProg10: Esquema.numero,
  valorRealizadoProg11: Esquema.numero,
  valorRealizadoProg12: Esquema.numero,
  valorRealizado1: Esquema.numero,
  valorRealizado2: Esquema.numero,
  valorRealizado3: Esquema.numero,
  valorRealizado4: Esquema.numero,
  valorRealizado5: Esquema.numero,
  valorRealizado6: Esquema.numero,
  valorRealizado7: Esquema.numero,
  valorRealizado8: Esquema.numero,
  valorRealizado9: Esquema.numero,
  valorRealizado10: Esquema.numero,
  valorRealizado11: Esquema.numero,
  valorRealizado12: Esquema.numero,
  totalMeses: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  marcadoresReceita: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
];

getListMonth = {
  array = [
    "1" : 0.00,
    "2" : 0.00,
    "3" : 0.00,
    "4" : 0.00,
    "5" : 0.00,
    "6" : 0.00,
    "7" : 0.00,
    "8" : 0.00,
    "9" : 0.00,
    "10": 0.00,
    "11": 0.00,
    "12": 0.00
  ]
  return array
}

getDescricaoColunas = { p_colunas ->
  switch(p_colunas) {
    case "O"    : descricaoColuna = "Comparativo orçado/arrecadado (Líquido)"; break;
    case "OB"   : descricaoColuna = "Comparativo orçado/arrecadado (Bruto)"; break;
    case "P"    : descricaoColuna = "Comparativo orçado/arrecadado (c/ previsão atualizada (Líquido))"; break;
    case "PB"   : descricaoColuna = "Comparativo orçado/arrecadado (c/ previsão atualizada (Bruto))"; break;
    case "M"    : descricaoColuna = "Arrecadado mensal (Líquido)"; break;
    case "MB"   : descricaoColuna = "Arrecadado mensal (Bruto)"; break;
    case "PM"   : descricaoColuna = "Programado mensal"; break;
    case "PBIM" : descricaoColuna = "Programado bimestral"; break;
    case "AL"   : descricaoColuna = "Arrecadado (Líquido)"; break;
    case "AB"   : descricaoColuna = "Arrecadado (Bruto)"; break;
    case "PRL"  : descricaoColuna = "Previsão (Líquido)"; break;
    case "PRB"  : descricaoColuna = "Previsão (Bruto)"; break;
    case "PAL"  : descricaoColuna = "Previsão (c/ previsão atualizada (Líquido))"; break;
    case "PAB"  : descricaoColuna = "Previsão (c/ previsão atualizada (Bruto))"; break;
    case "ABL"  : descricaoColuna = "Arrecadado bimestral (Líquido)"; break;
    case "ABB"  : descricaoColuna = "Arrecadado bimestral (Bruto)"; break;
    case "L"    : descricaoColuna = "Lançado"; break;
    case "LM"   : descricaoColuna = "Lançado mensal"; break;
    case "LB"   : descricaoColuna = "Lançado bimestral"; break;
    case "LAL"  : descricaoColuna = "Comparativo lançado/arrecadado (Líquido)"; break;
    case "LAB"  : descricaoColuna = "Comparativo lançado/arrecadado (Bruto)"; break;
    case "PABL" : descricaoColuna = "Comparativo programado/arrecadado bimestral (Líquido)"; break;
    case "PABB" : descricaoColuna = "Comparativo programado/arrecadado bimestral (Bruto)"; break;
    default     : descricaoColuna = ""; break;
  }
  return descricaoColuna;
}

ultimoDiaMes = { param ->
  if(param.mes == 12) {
    dataFim = Datas.data(param.exercicio,param.mes,31);
  }else{
    dataFim = (Datas.data(param.exercicio,(param.mes + 1),1) - 1.dia);
  }
  return dataFim.formatar('yyyy-MM-dd')
}

getOrganograma = { pListIds ->
  organogramaAux = []
  Dados.contabilidade.v1.organogramas.busca(criterio: "organogramaPai.id in (${pListIds.join(', ')})", 
                                            campos: "organogramaPai(numeroFormatado, id), id, numero, numeroFormatado, numeroFormatadoReduzido, nivel").each{ itemOrganogramaFilho ->
    p_organograma << itemOrganogramaFilho.id
    organogramaAux << itemOrganogramaFilho.id
  }
  return organogramaAux
}

fonte = Dados.dinamico.v2.novo(esquema)

p_exercicio          = parametros.p_exercicio.valor;
p_consolidado        = parametros.p_consolidado.selecionado.valor;
p_entidadeId         = parametros.p_entidadeId.valor?:null;
p_tipoPeriodo        = parametros.p_tipoPeriodo.selecionado.valor;
p_periodo            = parametros.p_periodo?.selecionado?.valor?:null;
p_periodo_final      = parametros.p_periodo_final?.selecionado?.valor?:null;
p_naturezaReceita    = parametros.p_natureza.valor?:null;
p_tipoRecurso        = parametros.p_tipoRecurso?.selecionado?.valor?:null;
p_categoriaRecurso   = parametros.p_categoriaRecurso?.selecionado?.valor?:null;
p_nivelRecurso       = (parametros.p_nivelRecurso.valor != null) ? Integer.valueOf(parametros.p_nivelRecurso.valor) : null;
p_conteudoNivel      = parametros.p_conteudoNivel?.selecionados?.valor?:null;
p_recurso            = parametros.p_recurso.valor?:null;
p_colunas            = parametros.p_colunas.selecionado.valor;
p_demonstrarDeducoes = parametros.p_demonstrarDeducoes.selecionado.valor?:"N";
p_receita            = parametros.p_receita?.selecionados?.valor?:null;
p_demonstrar_nivel   = Integer.valueOf(parametros.p_demonstrar_nivel?.selecionado?.valor?:null);
p_deducao            = parametros.p_deducao.valor?:null;
p_demonstrarReceitas = parametros.p_demonstrarReceitas.selecionado.valor?:"O";
p_retencao           = parametros.p_retencao.valor?:null;
p_receitaExtra       = parametros.p_receitaExtra.valor?:null;
p_tipoReceitaExtra   = parametros.p_tipoReceitaExtra?.selecionados?.valor?:null;
p_assinantes         = parametros.p_assinantes?.valor?:null;
p_organograma        = parametros.p_organograma?.selecionados?:null;
p_quebra             = String.valueOf(parametros.p_quebra?.selecionado?:null);
p_marcador           = parametros.p_marcador?.selecionados?.valor?:null;
p_loteMarcador       = parametros.p_loteMarcador?.selecionados?.valor?:null;
p_listarNaturezasSinteticas = parametros.p_listarNaturezasSinteticas.selecionado.valor?:"S";
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null

p_demonstrarRecursoNivel = parametros?.p_demonstrarRecursoNivel?.valor?:null;
isRecursoByNivel = (p_demonstrarRecursoNivel ? true : false);

//? [CORRIGIDO CON-142950] O parâmetro "Listar recursos e deduções" não era lido pela fonte, de modo
//? que recurso/dedução permaneciam SEMPRE na chave de agrupamento (mapaReceitas). No PDF o layout
//? apenas não imprime as colunas e soma por natureza, mas no CSV as linhas saíam explodidas por
//? recurso (uma linha por vínculo), mesmo sem agrupamento solicitado e sem valor demonstrado.
//? [CORRIGIDO CON-143246] O id usado acima (p_listarRecursos) não existe no cadastro da fonte, de
//? modo que a leitura caía sempre no default "N": recurso/dedução saíam vazios da chave de
//? agrupamento e o PDF imprimia uma linha analítica em branco sob cada natureza. O id correto é
//? p_listarRecursosDeducoes (lista simples S/N, padrão "Sim", não obrigatório) - por não ser
//? obrigatório, o default aqui acompanha o padrão do cadastro ("S").
p_listarRecursos = parametros?.p_listarRecursosDeducoes?.selecionado?.valor?:"S";

demonstraRecurso = (p_listarRecursos == "S" || p_quebra == "recurso" || isRecursoByNivel);
demonstraDeducao = (p_listarRecursos == "S" || p_demonstrarDeducoes == "S");

/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [];
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

if(p_organograma){
  organogramaAux = getOrganograma(p_organograma)
  while(organogramaAux){
    organogramaAux = getOrganograma(organogramaAux)
  }
}

if(p_retencao && !p_receitaExtra){
  p_receitaExtra = -1
}
if(p_conteudoNivel != null && p_nivelRecurso == null){
  suspender("\n[ERRO] - Para filtrar por conteúdo do nível do recurso, \né necessário selecionar um nível!")
}
if(p_recurso != null && p_conteudoNivel != null){
  suspender("\n[ERRO] - Não é possível aplicar o filtro por recurso e \npor conteúdo do nível de um recurso ao mesmo tempo. \nSelecione apenas uma das opções de filtro!")
}
if(p_nivelRecurso != null && p_conteudoNivel == null){
  suspender("\n[ERRO] - É necessário informar um conteúdo válido para o nível do recurso escolhido!")
}

if(p_recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){

  idConfigRecurso = Dados.contabilidade.v1.parametrosOrcamentarios.busca(campos : "configRecurso(id)",criterio : "exercicio.ano = $p_exercicio", primeiro : true)?.configRecurso?.id?:null;
  filtroList = [];
  niveisRecurso = [];
  if(idConfigRecurso == null){ suspender("\n[ERRO] - Para o exercício selecionado não existe \nconfiguração de recurso válida!") }

  listaIdsRecursos = [];
  filtroRecursos = "configuracao.id = $idConfigRecurso"

  if(p_recurso){
    filtroRecursos += " and id in ($p_recurso)"; 
  }

  if(p_tipoRecurso == "ORDINARIO"){
    filtroRecursos += " and tipo = 'ORDINARIO'";
  }else if(p_tipoRecurso == "VINCULADO"){
    filtroRecursos += " and tipo = 'VINCULADO'";
  }

  if(p_categoriaRecurso == 'PRINCIPAL'){
    filtroRecursos += " and superavitFinanceiro = false"
  }else if(p_categoriaRecurso == 'SUPERAVIT'){
    filtroRecursos += " and superavitFinanceiro = true"
  }

  if(p_conteudoNivel != null){

    niveisRecurso = Dados.contabilidade.v1.niveisRecursos.busca(campos: "nivel, descricao, digitos", criterio: "configuracao.id = $idConfigRecurso").collect{it}.sort{it.nivel}
    for(it in p_conteudoNivel){
      if("${it}".expressao(~/[A-Z]|[a-z]/).encontrouPadrao() == true){ suspender("\n[ERRO] - O parâmetro 'Conteúdo Nível Recurso' aceita somente números! \nConteúdo com erro : ${it}") }
    }
    def qtdAnt = (niveisRecurso.findAll{it.nivel < p_nivelRecurso}.size() > 0) ? niveisRecurso.findAll{it.nivel < p_nivelRecurso}.digitos.sum() : 0
    def nvRecurso = niveisRecurso.find{it.nivel == p_nivelRecurso}
    for(it in p_conteudoNivel){
      def aux = nvRecurso.digitos - "$it".tamanho()
      if(aux < 0){
        suspender("\n[ERRO] O conteúdo do nível do recurso informado para busca \né maior que a quantidade do nível selecionado. \nNível : '${nvRecurso.nivel}-${nvRecurso.descricao}' aceita no máximo ${nvRecurso.digitos} caracteres, \nconteúdo informado ${it}!")
      }
      filtroList.add("numero like '${"_".multiply(qtdAnt)}${"_".multiply(aux)}${it}%'")
    }
    filtroRecursos += " and (${filtroList.collect{"${it}"}.join(' or ')})"
  }

  dadosRecursos = Dados.contabilidade.v1.recursos.busca(criterio: filtroRecursos,campos: "id, numero, tipo, superavitFinanceiro")

  percorrer (dadosRecursos) { itemRecursos ->
    listaIdsRecursos << itemRecursos.id
  }

  listaIdsRecursos = (listaIdsRecursos.size() > 0) ? listaIdsRecursos.unique() : [0];
}

if(p_deducao){
  p_deducao = p_deducao.toString().expressao(~/[\[\]]/).substituirPor("");
  listaIdDeducao = [];
  dadosDeducoesRecExe = Dados.contabilidade.v1.deducoesReceitasExercicio.busca(campos:"id, deducaoReceita(id,descricao,tipo)",
                                                                               criterio: "exercicio.ano = $p_exercicio and id in ($p_deducao)")
  for(itemDeducoesReceita in dadosDeducoesRecExe){
    listaIdDeducao << itemDeducoesReceita.deducaoReceita.id;
  }
  listaIdDeducao = listaIdDeducao.unique();
  listaIdDeducao = listaIdDeducao.toString().expressao(~/[\[\]]/).substituirPor("");
}

//Configurações do exercício
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

//? @CON-139257: Criada a possibilidade de demonstração do recurso com base no nível
def mapRecursos = utilitarioCadastral.getRecursos(p_exercicio,"numero");
def mapNiveisRecursos = utilitarioCadastral.getRecursosNiveis(p_exercicio);

def maxNivelRecurso = (isRecursoByNivel ? (mapNiveisRecursos.isEmpty() ? 0 : mapNiveisRecursos.keySet().max()) : 0);
def qtdDigitosAteNivel = (isRecursoByNivel ? (mapNiveisRecursos[p_demonstrarRecursoNivel.toInteger()]?.digitosAteNivel ?: 0) : 0);
def totalDigitosMaxNivel = (isRecursoByNivel ? (mapNiveisRecursos[maxNivelRecurso]?.digitosAteNivel ?: 0) : 0);


if(p_entidadeId) {
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
}

if(p_tipoPeriodo == "NO") {
  if(!p_periodo){
    suspender("\n[ERRO] - Quando o argumento emissão for 'No período' é necessário preencher o argumento 'Mês Início'!");
  }
  mesInicio = p_periodo.toInteger();
  mesFim  = p_periodo_final.toInteger();
}else{
  if(p_periodo){
    suspender("\n[ERRO] - Quando o argumento emissão for 'Até o mês' o argumento 'Mês Início' não deve ser preenchido!");
  }
  mesInicio = 1;
  mesFim = p_periodo_final.toInteger();
}

if(p_periodo) {
  if(Integer.valueOf(p_periodo) > Integer.valueOf(p_periodo_final)) {
    suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
  }
}

dataCriterioInicial = "$p_exercicio-${String.format("%02d", mesInicio)}-01";
dataCriterioFinal = ultimoDiaMes(exercicio: p_exercicio, mes: mesFim);

mapaReceitas = [:];
mapAnlArrExtra = [:];

// Buscando valores de Receitas Orçamentárias
if(p_demonstrarReceitas in ["O","A"]){

  if(p_colunas in ["PM","PBIM","L","LM","LB"] == false){ // colunas diferentes de programação financeira

    criteriosReceitas = "exercicio.ano = $p_exercicio"

    if(p_colunas in ["O","OB","P","PB","AL","LAL","AB","LAB","PRL","PRB"]){
      criteriosReceitas += " and mes >= 1 and mes <= $mesFim"
    }else{
      criteriosReceitas += " and mes >= $mesInicio and mes <= $mesFim"
    }

    if(p_entidadeId) {
      criteriosReceitas += " and entidade.id in ($p_entidadeId)"; 
    }

    if(p_naturezaReceita) {
      natureza = p_naturezaReceita.replace("?", "_").split(",");
      criteriosReceitas += " and ("
      index = 0
      for(item in natureza) {
        if(index == 0){
          criteriosReceitas += "receita.natureza.numero like '$item%'";
        }else{
          criteriosReceitas += " or receita.natureza.numero like '$item%'";
        }
        index++;
      }
      criteriosReceitas += ")";
    }

    if(p_recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){
      criteriosReceitas += " and recurso.id in (${listaIdsRecursos.join(',')})";
    }

    if(p_colunas in ["OB","PB","MB","ABB","AB","LAB","PRB","PAB","PABB"]){
      criteriosReceitas += " and deducaoExercicio.id is null"
    }

    if(p_receita){
      p_receita = p_receita.toString().expressao(~/[\[\]\"]/).substituirPor("");
      criteriosReceitas += " and receita.numero in ($p_receita)";
    }

    if(p_deducao){
      p_deducao = p_deducao.toString().expressao(~/[\[\]\"]/).substituirPor("");
      criteriosReceitas += " and deducaoExercicio.id in ($p_deducao)";
    }

    if(p_organograma){
      criteriosReceitas += " and receita.organograma.id in (${p_organograma.join(', ')})";
    }

    fonteBalReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;

    camposReceitas = "receita.organograma(numero, descricao), receita.numero, receita.natureza(marcadores, lotesMarcadores, numero, descricao, tipo, nivel, naturezaReceitaPai(numero)), valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio.id, deducaoExercicio.deducaoReceita(id,descricao), recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(numero, descricao, tipo), naturezaNivel2(numero, descricao, tipo), naturezaNivel3(numero, descricao, tipo), naturezaNivel4(numero, descricao, tipo), naturezaNivel5(numero, descricao, tipo), naturezaNivel6(numero, descricao, tipo), naturezaNivel7(numero, descricao, tipo), naturezaNivel8(numero, descricao, tipo), naturezaNivel9(numero, descricao, tipo), naturezaNivel10(numero, descricao, tipo)";

    ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";

    bReceitasFonte = fonteBalReceitas.busca(campos: camposReceitas,
                                            criterio: criteriosReceitas,
                                            ordenacao: ordenacaoReceitas);

    for(bReceitas in bReceitasFonte) {

      entidadeId         = bReceitas.entidade.id?:"";
      entidadeNome       = bReceitas.entidade.nome?:"";
      mes                = bReceitas.mes;
      valorPrevisto      = bReceitas.valorPrevisto?:0.0;
      valorAlteracao     = bReceitas.valorAlteracao?:0.0;
      valorRealizado     = bReceitas.valorRealizado?:0.0;
      valorInicioPeriodo = 0.0;
      valorFimPeriodo    = 0.0;
      valorPeriodo       = 0.0;
      valorLancado       = 0.0;
      descDeducao        = bReceitas.deducaoExercicio?.deducaoReceita?.descricao?:"nulo";
      valorFimPeriodo    = bReceitas.valorRealizado;
      numeroReceita      = p_demonstrar_nivel == 8 ? bReceitas?.receita?.numero?:"" : "";

      //? @CON-139257: Criada a possibilidade de demonstração do recurso com base no nível
      numeroRecurso = bReceitas.recurso.numero;
      descRecurso = bReceitas.recurso.descricao;

      if(isRecursoByNivel) {
        numeroRecurso = numeroRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
        descRecurso = mapRecursos[numeroRecurso]?.descricao?:"";
      }

      existeMarcador = "false";
      marcadoresRegistro = bReceitas.receita.natureza.marcadores?:"Sem marcador informado";
      // se não tiver marcador
      if(marcadoresRegistro == "" && p_marcador != null){
        continue;
      }else{
        if(marcadoresRegistro != "" && p_marcador != null){
          for(item2 in p_marcador){
            if(marcadoresRegistro.expressao(~/$item2/).encontrouPadrao()){
              existeMarcador = "true"; break;
            }
          }
        }
        // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâmetro)
        if(p_marcador != null && existeMarcador == "false"){continue;}
      }

      existeLote = "false"
      lotesMarcadores = bReceitas.receita.natureza.lotesMarcadores?:"";
      // se não tiver marcador
      if(lotesMarcadores == "" && p_loteMarcador != null){
        continue;
      }else{
        if(lotesMarcadores != "" && p_loteMarcador != null){
          for(item2 in p_loteMarcador){
            if(lotesMarcadores.expressao(~/$item2/).encontrouPadrao()){
              existeLote = "true"; break;
            }
          }
        }
        // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâmetro)
        if(p_loteMarcador != null && existeLote == "false"){continue;}
      }

      if(mes >= mesInicio && mes <= mesFim){
        valorPeriodo = bReceitas.valorRealizado;
      }

      // Gera flag indicadora de dedução para simplificar lógica no jasper
      if(descDeducao != "nulo") {
        ehDeducao = "S";
      }else{
        ehDeducao = "N";
      }

      nivelMaxNatureza = 0;

      if(p_demonstrar_nivel == 8){

        for(i in 1..10) {
          if(i == 1 && bReceitas.naturezaNivel1.tipo == "ANALITICO") { nivelMaxNatureza = 1 }
          if(i == 2 && bReceitas.naturezaNivel2.tipo == "ANALITICO") { nivelMaxNatureza = 2 }
          if(i == 3 && bReceitas.naturezaNivel3.tipo == "ANALITICO") { nivelMaxNatureza = 3 }
          if(i == 4 && bReceitas.naturezaNivel4.tipo == "ANALITICO") { nivelMaxNatureza = 4 }
          if(i == 5 && bReceitas.naturezaNivel5.tipo == "ANALITICO") { nivelMaxNatureza = 5 }
          if(i == 6 && bReceitas.naturezaNivel6.tipo == "ANALITICO") { nivelMaxNatureza = 6 }
          if(i == 7 && bReceitas.naturezaNivel7.tipo == "ANALITICO") { nivelMaxNatureza = 7 }
          if(i == 8 && bReceitas.naturezaNivel8.tipo == "ANALITICO") { nivelMaxNatureza = 8 }
          if(i == 9 && bReceitas.naturezaNivel9.tipo == "ANALITICO") { nivelMaxNatureza = 9 }
          if(i == 10 && bReceitas.naturezaNivel10.tipo == "ANALITICO") { nivelMaxNatureza = 10 }

          if(nivelMaxNatureza == 0) {
            if(bReceitas.naturezaNivel10.numero) {nivelMaxNatureza = 10; continue} 
            if(bReceitas.naturezaNivel9.numero) {nivelMaxNatureza = 9; continue}
            if(bReceitas.naturezaNivel8.numero) {nivelMaxNatureza = 8; continue}
            if(bReceitas.naturezaNivel7.numero) {nivelMaxNatureza = 7; continue}
            if(bReceitas.naturezaNivel6.numero) {nivelMaxNatureza = 6; continue}
            if(bReceitas.naturezaNivel5.numero) {nivelMaxNatureza = 5; continue}
            if(bReceitas.naturezaNivel4.numero) {nivelMaxNatureza = 4; continue}
            if(bReceitas.naturezaNivel3.numero) {nivelMaxNatureza = 3; continue}
            if(bReceitas.naturezaNivel2.numero) {nivelMaxNatureza = 2; continue}
            if(bReceitas.naturezaNivel1.numero) {nivelMaxNatureza = 1; continue}
          }
        }

      }else{
        // [CORRIGIDO CON-139377] Teto = p_demonstrar_nivel. O laço sintético abaixo percorre
        // 1..nivelMaxNatureza pulando os níveis vazios (linha "if(numero=='' || descricao=='')").
        // A FOLHA real do ramo é o último nível que o laço de fato cria, e é marcada lá
        // (rastreamento ehFolhaGrupo). Não dá para detectar a folha pelos campos naturezaNivelN
        // aqui, pois nesta base eles vêm vazios ('') nos níveis inexistentes de forma não confiável.
        nivelMaxNatureza = p_demonstrar_nivel;
      }

      if(nivelMaxNatureza == bReceitas.receita.natureza.nivel){

        grupo = [
          tipoRegistro: "ORC",
          entidadeId: entidadeId,
          entidadeNome: entidadeNome,
          numeroOrganograma: (p_organograma || p_quebra == "organograma") ? bReceitas.receita.organograma.numero : "",
          descOrganograma: (p_organograma || p_quebra == "organograma") ? bReceitas.receita.organograma.descricao : "",
          numeroReceita: numeroReceita,
          numeroNaturezaReceita: bReceitas.receita.natureza.numero,
          descNaturezaReceita: bReceitas.receita.natureza.descricao,
          nivelNaturezaReceita: bReceitas.receita.natureza.nivel,
          marcadoresReceita: marcadoresRegistro,
          numeroRecurso: demonstraRecurso ? numeroRecurso : "",
          descRecurso: demonstraRecurso ? descRecurso : "",
          ehDeducao: ehDeducao,
          descDeducao: demonstraDeducao ? descDeducao : "nulo"
        ];

        if(p_colunas in ['M','MB','ABL','PABL','ABB','PABB','LM','LB'] == false){

          if(mapaReceitas[grupo]) {
            mapaReceitas[grupo] = [
              valorPrevisto: mapaReceitas[grupo].valorPrevisto + valorPrevisto,
              valorPrevistoCSV: mapaReceitas[grupo].valorPrevistoCSV + valorPrevisto,
              valorAlteracao: mapaReceitas[grupo].valorAlteracao + valorAlteracao,
              valorAlteracaoCSV: mapaReceitas[grupo].valorAlteracaoCSV + valorAlteracao,
              valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
              valorInicioPeriodo: mapaReceitas[grupo].valorInicioPeriodo + valorInicioPeriodo,
              valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorFimPeriodo,
              valorFimPeriodoCSV: mapaReceitas[grupo].valorFimPeriodoCSV + valorFimPeriodo,
              valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo,
              valorPeriodoCSV: mapaReceitas[grupo].valorPeriodoCSV + valorPeriodo,
              valorLancado: mapaReceitas[grupo].valorLancado + valorLancado,
              valorLancadoCSV: mapaReceitas[grupo].valorLancadoCSV + valorLancado,
              tipoNatureza: "A"
            ];
          }else{
            mapaReceitas[grupo] = [
              valorPrevisto: valorPrevisto,
              valorPrevistoCSV: valorPrevisto,
              valorAlteracao: valorAlteracao,
              valorAlteracaoCSV: valorAlteracao,
              valorRealizado: valorRealizado,
              valorInicioPeriodo: valorInicioPeriodo,
              valorFimPeriodo: valorFimPeriodo,
              valorFimPeriodoCSV: valorFimPeriodo,
              valorPeriodo:  valorPeriodo,
              valorPeriodoCSV: valorPeriodo,
              valorLancado: 0.0,
              valorLancadoCSV: 0.0,
              tipoNatureza: "A"
            ];
          }
        }else{
          if(mapaReceitas[grupo]) {
            detalhamentoMes = mapaReceitas[grupo].detalheMes
            detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorRealizado;
            mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
            mapaReceitas[grupo] << [ detalheMesProg : getListMonth() ];
            mapaReceitas[grupo] << [ tipoNatureza: "A" ];
          }else{
            mapaReceitas[grupo] = [
              detalheMes : getListMonth(),
              detalheMesProg : getListMonth()
            ];
            detalhamentoMes = mapaReceitas[grupo].detalheMes
            detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorRealizado;
            mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
            mapaReceitas[grupo] << [ detalheMesProg : getListMonth() ];
            mapaReceitas[grupo] << [ tipoNatureza: "A" ];
          }
        }

      }

      // FAZ AS VERIFICAÇÕES DE NATUREZAS SINTÉTICAS
      // [CORRIGIDO CON-139377] rastreia o último nível efetivamente criado (= folha do ramo)
      ehFolhaGrupo = null;
      for(i in (p_listarNaturezasSinteticas == "N" ? nivelMaxNatureza : 1)..nivelMaxNatureza) {

        numeroNaturezaAtual = "";
        descNaturezaAtual = "";
        // Deduz de qual campo será lido as informações da natureza
        if(i == 1) {
          numeroNaturezaAtual = bReceitas.naturezaNivel1.numero;
          descNaturezaAtual = bReceitas.naturezaNivel1.descricao; }
        if(i == 2) {
          numeroNaturezaAtual = bReceitas.naturezaNivel2.numero;
          descNaturezaAtual = bReceitas.naturezaNivel2.descricao; }
        if(i == 3) {
          numeroNaturezaAtual = bReceitas.naturezaNivel3.numero;
          descNaturezaAtual = bReceitas.naturezaNivel3.descricao; }
        if(i == 4) {
          numeroNaturezaAtual = bReceitas.naturezaNivel4.numero;
          descNaturezaAtual = bReceitas.naturezaNivel4.descricao; }
        if(i == 5) {
          numeroNaturezaAtual = bReceitas.naturezaNivel5.numero;
          descNaturezaAtual = bReceitas.naturezaNivel5.descricao; }
        if(i == 6) {
          numeroNaturezaAtual = bReceitas.naturezaNivel6.numero;
          descNaturezaAtual = bReceitas.naturezaNivel6.descricao; }
        if(i == 7) {
          numeroNaturezaAtual = bReceitas.naturezaNivel7.numero;
          descNaturezaAtual = bReceitas.naturezaNivel7.descricao; }
        if(i == 8) {
          numeroNaturezaAtual = bReceitas.naturezaNivel8.numero;
          descNaturezaAtual = bReceitas.naturezaNivel8.descricao; }
        if(i == 9) {
          numeroNaturezaAtual = bReceitas.naturezaNivel9.numero;
          descNaturezaAtual = bReceitas.naturezaNivel9.descricao; }
        if(i == 10) {
          numeroNaturezaAtual = bReceitas.naturezaNivel10.numero;
          descNaturezaAtual = bReceitas.naturezaNivel10.descricao; }

        if(numeroNaturezaAtual == "" || descNaturezaAtual == "") { continue }

        grupo = [
          tipoRegistro: "ORC",
          entidadeId: entidadeId,
          entidadeNome: entidadeNome,
          numeroOrganograma: (p_organograma || p_quebra == "organograma") ? bReceitas.receita.organograma.numero : "",
          descOrganograma: (p_organograma || p_quebra == "organograma") ? bReceitas.receita.organograma.descricao : "",
          numeroReceita: (p_demonstrar_nivel == 8 && i == nivelMaxNatureza ? numeroReceita : ""),
          numeroNaturezaReceita: numeroNaturezaAtual,
          descNaturezaReceita: descNaturezaAtual,
          nivelNaturezaReceita: i,
          marcadoresReceita: marcadoresRegistro,
          numeroRecurso: demonstraRecurso ? numeroRecurso : "",
          descRecurso: demonstraRecurso ? descRecurso : "",
          ehDeducao: ehDeducao,
          descDeducao: demonstraDeducao ? descDeducao : "nulo"
        ];

        if(p_colunas in ['M','MB','ABL','PABL','ABB','PABB','LM','LB'] == false){

          if(mapaReceitas[grupo]) {

            if(mapaReceitas[grupo].tipoNatureza == "A") {
              ehFolhaGrupo = grupo;
              continue
            }
            mapaReceitas[grupo] << [
              valorPrevisto: mapaReceitas[grupo].valorPrevisto + valorPrevisto,
              valorAlteracao: mapaReceitas[grupo].valorAlteracao + valorAlteracao,
              valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
              valorInicioPeriodo: mapaReceitas[grupo].valorInicioPeriodo + valorInicioPeriodo,
              valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorFimPeriodo,
              valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo
            ];

          }else{

            mapaReceitas[grupo] = [
              valorPrevisto: valorPrevisto,
              valorAlteracao: valorAlteracao,
              valorRealizado: valorRealizado,
              valorInicioPeriodo: valorInicioPeriodo,
              valorFimPeriodo: valorFimPeriodo,
              valorPeriodo: valorPeriodo,
              valorLancado: 0.00,
              valorLancadoCSV: 0.00,
              tipoNatureza: "S"
            ];
          }

        }else{

          if(mapaReceitas[grupo]) {
            if(mapaReceitas[grupo].tipoNatureza != "A") {
              detalhamentoMes = mapaReceitas[grupo].detalheMes
              detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorRealizado;
              mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
              mapaReceitas[grupo] << [ detalheMesProg : getListMonth() ];
            }else{
              ehFolhaGrupo = grupo;
              continue;
            }
          }else{
            mapaReceitas[grupo] = [
              detalheMes : getListMonth(),
              detalheMesProg : getListMonth()
            ];
            detalhamentoMes = mapaReceitas[grupo].detalheMes
            detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorRealizado;
            mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
            mapaReceitas[grupo] << [ detalheMesProg : getListMonth() ];
            mapaReceitas[grupo] << [ tipoNatureza: "S" ];
          }
        }

        // [CORRIGIDO CON-139377] iteração válida (não pulada): este é o nível mais profundo até agora
        ehFolhaGrupo = grupo;

      } // Fim PercorrerNivel

      // [CORRIGIDO CON-139377] marca a folha do ramo (último nível exibido) para entrar no total
      if(ehFolhaGrupo != null && mapaReceitas[ehFolhaGrupo]){ mapaReceitas[ehFolhaGrupo] << [ ehFolha: true ]; }

      totalPrevisto = 0;
      mapaReceitas.each { k, v ->
        totalPrevisto +=  v?.valorPrevisto?:0.00;
      }

    }
  }

  if(p_colunas in ["PM","PBIM","PABL","PABB"]){ // programação financeira

    criteriosReceitas = "receita.loa.exercicio.ano = $p_exercicio" 

    if(p_entidadeId) {
      criteriosReceitas += " and receita.entidade.id in ($p_entidadeId)"; 
    }

    if(p_naturezaReceita) {
      criteriosReceitas += " and (";
      natureza = p_naturezaReceita.replace("?", "_").split(",");
      cont = 0
      for(item in natureza) {
        if(cont == 0){
          criteriosReceitas += "receita.natureza.numero like '$item%'";
        }else{
          criteriosReceitas +=" or receita.natureza.numero like '$item%'";
        }
      }
      cont++
      criteriosReceitas += ")";
    }

    if(p_recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){
      criteriosReceitas += " and recurso.id in (${listaIdsRecursos.join(',')})"; 
    }

    if(p_receita){
      p_receita = p_receita.toString().expressao(~/[\[\]\"]/).substituirPor("");
      criteriosReceitas += " and receita.numero in ($p_receita)";
    }

    if(p_deducao){
      p_deducao = p_deducao.toString().expressao(~/[\[\]\"]/).substituirPor("");
      criteriosReceitas += " and deducao.id in ($listaIdDeducao)";
    }

    if(p_organograma){
      criteriosReceitas += " and receita.organograma.id in (${p_organograma.join(', ')})";
    }

    camposFonte  = "programacao.receita.entidade(id, nome),programacao.receita.organograma(id, numero, descricao),programacao.receita.natureza(marcadores, lotesMarcadores, id, numero, descricao, tipo, nivel),programacao.receita(numero, tipo),"
    camposFonte += "cronograma(recurso(id, numero, descricao, tipo, nivel), id, mes, valorMensal, deducao(id,descricao)), programacao.marcadores,"
    camposFonte += "programacao.receita(natureza(nivel,naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, nivel)))))))))))"

    ordenacaoFonte = "receita.natureza.numero, cronograma.mes, cronograma.id"

    fonteProg = Dados.contabilidade.v1.cronogramasMensaisProgramacaoReceitaLoa.busca(campos: camposFonte, 
                                                                                     criterio: criteriosReceitas,
                                                                                     ordenacao: ordenacaoFonte)

    for(rec in fonteProg) {
      // TODO : retirar quando for corrigida a fonte para mostrar os meses em forma numerica
      mes = ""
      if(String.valueOf(rec.cronograma.mes).expressao(~/[A-Z]|[a-z]/).encontrouPadrao()){
        switch(rec.cronograma.mes) {
          case "JANUARY"   : mes = 1; break;
          case "FEBRUARY"  : mes = 2; break;
          case "MARCH"     : mes = 3; break;
          case "APRIL"     : mes = 4; break;
          case "MAY"       : mes = 5; break;
          case "JUNE"      : mes = 6; break;
          case "JULY"      : mes = 7; break;
          case "AUGUST"    : mes = 8; break;
          case "SEPTEMBER" : mes = 9; break;
          case "OCTOBER"   : mes = 10; break;
          case "NOVEMBER"  : mes = 11; break;
          case "DECEMBER"  : mes = 12; break;
        }
      }else{
        mes = rec.cronograma.mes;
      }

      entidadeId   = rec.programacao.receita.entidade.id?:"";
      entidadeNome = rec.programacao.receita.entidade.nome?:"";
      valorMensal  = 0.00;
      ehDeducao    = "";
      descDeducao  = rec.cronograma?.deducao?.descricao?:"nulo";
      numeroReceita = p_demonstrar_nivel == 8 ? rec?.programacao?.receita?.numero?:"" : "";

      //? @CON-139257: Regra para demonstração do recurso com base no nível
      numeroRecurso = rec.cronograma.recurso.numero;
      descRecurso = rec.cronograma.recurso.descricao;

      if(isRecursoByNivel) {
        numeroRecurso = numeroRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
        descRecurso = mapRecursos[numeroRecurso]?.descricao?:"";
      }

      existeMarcador = "false";
      marcadoresRegistro = rec?.programacao?.marcadores?:"Sem marcador informado";
      // se não tiver marcador
      if(marcadoresRegistro == "" && p_marcador != null){
        continue;
      }else{
        if(marcadoresRegistro != "" && p_marcador != null){
          for(item2 in p_marcador){
            if(marcadoresRegistro.expressao(~/$item2/).encontrouPadrao()){
              existeMarcador = "true"; break;
            }
          }
        }
        // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâmetro)
        if(p_marcador != null && existeMarcador == "false"){continue;}
      }

      existeLote = "false"
      lotesMarcadores = rec.programacao.receita.natureza.lotesMarcadores?:"";
      // se não tiver marcador
      if(lotesMarcadores == "" && p_loteMarcador != null){
        continue;
      }else{
        if(lotesMarcadores != "" && p_loteMarcador != null){
          for(item2 in p_loteMarcador){
            if(lotesMarcadores.expressao(~/$item2/).encontrouPadrao()){
              existeLote = "true"; break;
            }
          }
        }
        // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâmetro)
        if(p_loteMarcador != null && existeLote == "false"){continue;}
      }

      // Gera flag indicadora de dedução para simplificar lógica no jasper
      if(descDeducao != "nulo") {
        ehDeducao = "S";
      }else{
        ehDeducao = "N";
      }

      nivelMaxNatureza = 0;

      if(p_demonstrar_nivel == 8){
        nivelMaxNatureza = rec.programacao.receita.natureza.nivel;
      }else{
        // Descobre o nível analítico real da NR, respeitando o teto de p_demonstrar_nivel.
        // Necessário para incluir NRs cujo nível analítico é menor que o teto informado
        // (ex: NR que só existe até o nível 5 quando p_demonstrar_nivel = 7).
        nivelNRProg = rec.programacao.receita.natureza.nivel;
        nivelMaxNatureza = (nivelNRProg <= p_demonstrar_nivel) ? nivelNRProg : p_demonstrar_nivel;
      }

      if(mes >= mesInicio && mes <= mesFim){
        valorMensal = rec.cronograma?.valorMensal?:0.00
        if(ehDeducao == "S"){
          valorMensal = valorMensal * -1
        }
      }

      if(nivelMaxNatureza == rec.programacao.receita.natureza.nivel){

        grupo = [
          tipoRegistro: "ORC",
          entidadeId: entidadeId,
          entidadeNome: entidadeNome,
          numeroOrganograma: (p_organograma || p_quebra == "organograma") ? rec.programacao.receita.organograma.numero : "",
          descOrganograma: (p_organograma || p_quebra == "organograma") ? rec.programacao.receita.organograma.descricao : "",
          numeroReceita: numeroReceita,
          numeroNaturezaReceita: rec.programacao.receita.natureza.numero,
          descNaturezaReceita: rec.programacao.receita.natureza.descricao,
          nivelNaturezaReceita: rec.programacao.receita.natureza.nivel,
          marcadoresReceita: marcadoresRegistro,
          numeroRecurso: demonstraRecurso ? numeroRecurso : "",
          descRecurso: demonstraRecurso ? descRecurso : "",
          ehDeducao: ehDeducao,
          descDeducao: demonstraDeducao ? descDeducao : "nulo"
        ];

        if((p_colunas != 'PM') && (p_colunas != 'PBIM')){
          if(mapaReceitas[grupo] && (mapaReceitas[grupo].detalheMesProg?true:false)) {
            detalhamentoMes = mapaReceitas[grupo].detalheMesProg
            detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorMensal;
            mapaReceitas[grupo] << [ detalheMesProg : detalhamentoMes ];
            mapaReceitas[grupo] << [ tipoNatureza: "A" ];
          }else{
            if(mapaReceitas[grupo] && mapaReceitas[grupo].detalheMes?true:false){
              detalheMesExistente = mapaReceitas[grupo].detalheMes
            }else{
              detalheMesExistente = getListMonth()
            }

            mapaReceitas[grupo] = [
              detalheMesProg : getListMonth(),
              detalheMes : detalheMesExistente
            ]

            detalhamentoMes = mapaReceitas[grupo].detalheMesProg
            detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorMensal;
            mapaReceitas[grupo] << [ detalheMesProg : detalhamentoMes ];
            mapaReceitas[grupo] << [ tipoNatureza: "A" ];
          }
        }else{
          if(mapaReceitas[grupo]) {
            detalhamentoMes = mapaReceitas[grupo].detalheMes
            detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorMensal;
            mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
            mapaReceitas[grupo] << [ tipoNatureza: "A" ];
          }else{
            mapaReceitas[grupo] = [
              detalheMes : getListMonth()
            ];

            detalhamentoMes = mapaReceitas[grupo].detalheMes
            detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorMensal;
            mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
            mapaReceitas[grupo] << [ tipoNatureza: "A" ];
          }
        }
      }

      // FAZ AS VERIFICAÇÕES DE NATUREZAS SINTÉTICAS
      listaNaturezasPai = [];
      receitasAux1 = rec.programacao.receita.natureza.naturezaReceitaPai.nivel
      receitasAux2 = rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.nivel
      receitasAux3 = rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      receitasAux4 = rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      receitasAux5 = rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      receitasAux6 = rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      receitasAux7 = rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      receitasAux8 = rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
      receitasAux9 = rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel    

      se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux1) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux1)){
        listaNaturezasPai << [
          mascara: rec.programacao.receita.natureza.naturezaReceitaPai.numero,
          descricao: rec.programacao.receita.natureza.naturezaReceitaPai.descricao,
          nivel: rec.programacao.receita.natureza.naturezaReceitaPai.nivel
        ];
      }
      se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux2) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux2)){
        listaNaturezasPai << [
          mascara: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.numero,
          descricao: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.descricao,
          nivel: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.nivel
        ];
      }
      se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux3) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux3)){
        listaNaturezasPai << [
          mascara: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
          descricao: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
          nivel: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        ];
      }
      se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux4) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux4)){
        listaNaturezasPai << [
          mascara: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
          descricao: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
          nivel: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        ];
      }
      se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux5) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux5)){
        listaNaturezasPai << [
          mascara: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
          descricao: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
          nivel: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        ];
      }
      se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux6) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux6)){
        listaNaturezasPai << [
          mascara: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
          descricao: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
          nivel: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        ];
      }
      se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux7) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux7)){
        listaNaturezasPai << [
          mascara: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
          descricao: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
          nivel: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        ];
      }
      se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux8) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux8)){
        listaNaturezasPai << [
          mascara: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
          descricao: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
          nivel: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        ];
      }
      se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux9) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux9)){
        listaNaturezasPai << [
          mascara: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
          descricao: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
          nivel: rec.programacao.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        ];
      }

      percorrer(listaNaturezasPai){
        numeroNaturezaAtual = "";
        descNaturezaAtual = "";
        numeroNaturezaAtual = item.mascara;
        descNaturezaAtual = item.descricao;

        if(numeroNaturezaAtual == "" || descNaturezaAtual == "") { continuar() }

        grupo = [
          tipoRegistro: "ORC",
          entidadeId: entidadeId,
          entidadeNome: entidadeNome,
          numeroOrganograma: (p_organograma || p_quebra == "organograma") ? rec.programacao.receita.organograma.numero : "",
          descOrganograma: (p_organograma || p_quebra == "organograma") ? rec.programacao.receita.organograma.descricao : "",
          numeroReceita: (p_demonstrar_nivel == 8 && item.nivel == nivelMaxNatureza ? numeroReceita : ""),
          numeroNaturezaReceita: numeroNaturezaAtual,
          descNaturezaReceita: descNaturezaAtual,
          nivelNaturezaReceita: item.nivel,
          marcadoresReceita: marcadoresRegistro,
          numeroRecurso: demonstraRecurso ? numeroRecurso : "",
          descRecurso: demonstraRecurso ? descRecurso : "",
          ehDeducao: ehDeducao,
          descDeducao: demonstraDeducao ? descDeducao : "nulo"
        ];

        if((p_colunas != 'PM') && (p_colunas != 'PBIM')){
          if(mapaReceitas[grupo] && mapaReceitas[grupo].detalheMesProg?true:false) {
            detalhamentoMes = mapaReceitas[grupo].detalheMesProg
            detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorMensal;
            mapaReceitas[grupo] << [ detalheMesProg : detalhamentoMes ];
          }else{
            if(mapaReceitas[grupo] && mapaReceitas[grupo].detalheMes?true:false){
              detalheMesExistente = mapaReceitas[grupo].detalheMes
            }else{
              detalheMesExistente = getListMonth()
            }

            mapaReceitas[grupo] = [
              detalheMesProg : getListMonth(),
              detalheMes : detalheMesExistente
            ]

            detalhamentoMes = mapaReceitas[grupo].detalheMesProg
            detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorMensal;
            mapaReceitas[grupo] << [ detalheMesProg : detalhamentoMes ];
            mapaReceitas[grupo] << [ tipoNatureza: "S" ];
          }
        }else{
          if(mapaReceitas[grupo]) {
            if(mapaReceitas[grupo].tipoNatureza != "A") {
              detalhamentoMes = mapaReceitas[grupo].detalheMes
              detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorMensal;
              mapaReceitas[grupo] << [detalheMes: detalhamentoMes];
            }else{
              continuar();
            }
          }else{
            mapaReceitas[grupo] = [
              detalheMes : getListMonth()
            ];
            detalhamentoMes = mapaReceitas[grupo].detalheMes
            detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorMensal;
            mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
            mapaReceitas[grupo] << [ tipoNatureza: "S" ];
          }
        }

      }

      totalPrevisto = 0;
      mapaReceitas.each { k, v ->
        totalPrevisto +=  v?.valorPrevisto?:0.00;
      }
    }
  }

  if(p_colunas in ["L","LM","LB","LAL","LAB"]){

    filtroLancamentosReceitas = "exercicio.ano = $p_exercicio"

    if(p_entidadeId) {
      filtroLancamentosReceitas += " and receita.entidade.id in ($p_entidadeId)";
    }

    filtroLancamentosReceitas += " and data >= $dataCriterioInicial and data <= $dataCriterioFinal"

    if(p_naturezaReceita) {
      filtroLancamentosReceitas += " and (";
      natureza = p_naturezaReceita.replace("?", "_").split(",");
      cont = 0
      for(item in natureza) {
        if(cont == 0){
          filtroLancamentosReceitas += "receita.natureza.numero like '$item%'";
        }else{
          filtroLancamentosReceitas += " or receita.natureza.numero like '$item%'";
        }
        cont++
      }
      filtroLancamentosReceitas += ")";
    }

    if(p_receita){
      p_receita = p_receita.toString().expressao(~/[\[\]\"]/).substituirPor("");
      filtroLancamentosReceitas += " and receita.numero in ($p_receita)";
    }

    if(p_organograma){
      filtroLancamentosReceitas += " and receita.organograma.id in (${p_organograma.join(', ')})";
    }

    idsLancamentos = [];
    mapAnulacao = [:];
    valorLancado = 0.00;

    if(!p_deducao){
      idsLancamentos = Dados.contabilidade.v1.lancamentosReceitas.busca(criterio: filtroLancamentosReceitas,campos: "id").collect { it.id }
    }

    camposLancamentosReceitas = "valor, recurso(numero, descricao), lancamentoReceita(id, valor, data, receita(numero, natureza(marcadores, lotesMarcadores, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, tipo, nivel, naturezaReceitaPai(id, numero, descricao, nivel)))))))))), organograma(numero, descricao)), entidade(id, nome))"

    for(item in idsLancamentos.unique().collate(200)){

      criterioAnulacoes = "exercicio.ano = $p_exercicio and recursoLancamentoReceita.lancamentoReceita.id in (${item.join(',')})"

      if(p_entidadeId) {
        criterioAnulacoes += " and entidade.id in ($p_entidadeId)"; 
      }

      Dados.contabilidade.v1.recursos.anulacoes.lancamentosReceitas.busca(criterio: criterioAnulacoes,
                                                                          campos: "recursoLancamentoReceita.lancamentoReceita.id,anulacaoLancamentoReceita(anulacao(valor,data))").each{ itemLancamentosReceitas ->

        if(Integer.valueOf(itemLancamentosReceitas.anulacaoLancamentoReceita.anulacao.data.format("MM")) >= mesInicio && Integer.valueOf(itemLancamentosReceitas.anulacaoLancamentoReceita.anulacao.data.format("MM")) <= mesFim) {
          chaveAnulacao = [itemLancamentosReceitas.recursoLancamentoReceita.lancamentoReceita.id]
          if(!mapAnulacao[chaveAnulacao]){
            mapAnulacao[chaveAnulacao] = [valorAnulacao: itemLancamentosReceitas.anulacaoLancamentoReceita.anulacao.valor]
          }else{
            mapAnulacao[chaveAnulacao] << [valorAnulacao: mapAnulacao[chaveAnulacao].valorAnulacao + itemLancamentosReceitas.anulacaoLancamentoReceita.anulacao.valor]
          }
        }
      }

      filtroLancamentosReceitas = "lancamentoReceita.id in (${item.join(',')})"

      if(p_recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){
        filtroLancamentosReceitas += " and recurso.id in (${listaIdsRecursos.join(',')})"; 
      }

      Dados.contabilidade.v1.recursos.lancamentosReceitas.busca(criterio: filtroLancamentosReceitas,campos: camposLancamentosReceitas).each{ itemLancamentosReceitas ->

        mes = itemLancamentosReceitas.lancamentoReceita.data.format("MM").toInteger();
        valorPrevisto = 0.00;
        valorAlteracao = 0.00;
        valorRealizado = 0.00;
        valorInicioPeriodo = 0.00;
        valorFimPeriodo = 0.00;
        valorPeriodo = 0.00;
        valorLancado = 0.00;
        numeroReceita = p_demonstrar_nivel == 8 ? itemLancamentosReceitas?.lancamentoReceita?.receita?.numero?:"" : "";

        //? @CON-139257: Regra para demonstração do recurso com base no nível
        numeroRecurso = itemLancamentosReceitas.recurso.numero;
        descRecurso = itemLancamentosReceitas.recurso.descricao;

        if(isRecursoByNivel) {
          numeroRecurso = numeroRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
          descRecurso = mapRecursos[numeroRecurso]?.descricao?:"";
        }

        existeMarcador = "false";
        marcadoresRegistro = itemLancamentosReceitas.lancamentoReceita.receita.natureza.marcadores?:"Sem marcador informado";
        // se não tiver marcador
        if(marcadoresRegistro == "" && p_marcador != null){
          continuar()
        }else{
          if(marcadoresRegistro != "" && p_marcador != null){
            for(item2 in p_marcador){
              if(marcadoresRegistro.expressao(~/$item2/).encontrouPadrao()){
                existeMarcador = "true"; break;
              }
            }
          }
          // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâmetro)
          if(p_marcador != null && existeMarcador == "false"){continuar();}
        }
  
        existeLote = "false"
        lotesMarcadores = itemLancamentosReceitas.lancamentoReceita.receita.natureza.lotesMarcadores?:"";
        // se não tiver marcador
        if(lotesMarcadores == "" && p_loteMarcador != null){
          continuar();
        }else{
          if(lotesMarcadores != "" && p_loteMarcador != null){
            for(item2 in p_loteMarcador){
              if(lotesMarcadores.expressao(~/$item2/).encontrouPadrao()){
                existeLote = "true"; break;
              }
            }
          }
          // se o marcador do parâmetro for diferente de null porem existeMarcador = false (nenhum marcador está de acordo com o parâmetro)
          if(p_loteMarcador != null && existeLote == "false"){continuar();}
        }

        chaveAnulacao = [itemLancamentosReceitas.lancamentoReceita.id]
        if(mapAnulacao[chaveAnulacao]){
          valorLancado = itemLancamentosReceitas.valor - mapAnulacao[chaveAnulacao].valorAnulacao;
        }else{
          valorLancado = itemLancamentosReceitas?.valor?:0.00;
        }

        nivelMaxNatureza = 0;

        if(p_demonstrar_nivel == 8){ 
          nivelMaxNatureza = itemLancamentosReceitas.lancamentoReceita.receita.natureza.nivel;
        }else{
          // Descobre o nível analítico real da NR, respeitando o teto de p_demonstrar_nivel.
          // Necessário para incluir NRs cujo nível analítico é menor que o teto informado
          // (ex: NR que só existe até o nível 5 quando p_demonstrar_nivel = 7).
          nivelNRLanc = itemLancamentosReceitas.lancamentoReceita.receita.natureza.nivel;
          nivelMaxNatureza = (nivelNRLanc <= p_demonstrar_nivel) ? nivelNRLanc : p_demonstrar_nivel;
        }

        if(nivelMaxNatureza == itemLancamentosReceitas.lancamentoReceita.receita.natureza.nivel){

          grupo = [
            tipoRegistro: "ORC",
            entidadeId: itemLancamentosReceitas.lancamentoReceita.entidade.id,
            entidadeNome: itemLancamentosReceitas.lancamentoReceita.entidade.nome,
            numeroOrganograma: (p_organograma || p_quebra == "organograma") ? itemLancamentosReceitas.lancamentoReceita.receita.organograma.numero : "",
            descOrganograma: (p_organograma || p_quebra == "organograma") ? itemLancamentosReceitas.lancamentoReceita.receita.organograma.descricao : "",
            numeroReceita: numeroReceita,
            numeroNaturezaReceita: itemLancamentosReceitas.lancamentoReceita.receita.natureza.numero,
            descNaturezaReceita: itemLancamentosReceitas.lancamentoReceita.receita.natureza.descricao,
            nivelNaturezaReceita: itemLancamentosReceitas.lancamentoReceita.receita.natureza.nivel,
            marcadoresReceita: marcadoresRegistro,
            numeroRecurso: demonstraRecurso ? numeroRecurso : "",
            descRecurso: demonstraRecurso ? descRecurso : "",
            ehDeducao: "N",
            descDeducao: "nulo"
          ];

          if((p_colunas != 'LM') && (p_colunas != 'LB') && (p_colunas != 'LAL') && (p_colunas != 'LAB')){
            if(mapaReceitas[grupo]) {
              mapaReceitas[grupo] = [
                valorPrevisto: mapaReceitas[grupo].valorPrevisto + valorPrevisto,
                valorPrevistoCSV: mapaReceitas[grupo].valorPrevistoCSV + valorPrevisto,
                valorAlteracao: mapaReceitas[grupo].valorAlteracao + valorAlteracao,
                valorAlteracaoCSV: mapaReceitas[grupo].valorAlteracaoCSV + valorAlteracao,
                valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
                valorInicioPeriodo: mapaReceitas[grupo].valorInicioPeriodo + valorInicioPeriodo,
                valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorFimPeriodo,
                valorFimPeriodoCSV: mapaReceitas[grupo].valorFimPeriodoCSV + valorFimPeriodo,
                valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo,
                valorPeriodoCSV: mapaReceitas[grupo].valorPeriodoCSV + valorPeriodo,
                valorLancado: mapaReceitas[grupo].valorLancado + valorLancado,
                valorLancadoCSV: mapaReceitas[grupo].valorLancadoCSV + valorLancado,
                tipoNatureza: "A"
              ];
            }else{
              mapaReceitas[grupo] = [
                valorPrevisto: 0.00,
                valorPrevistoCSV: 0.00,
                valorAlteracao: 0.00,
                valorAlteracaoCSV: 0.00,
                valorRealizado: 0.00,
                valorInicioPeriodo: 0.00,
                valorFimPeriodo: 0.00,
                valorFimPeriodoCSV: 0.00,
                valorPeriodo:  0.00,
                valorPeriodoCSV: 0.00,
                valorLancado: valorLancado,
                valorLancadoCSV: valorLancado,
                tipoNatureza: "A"
              ];
            }
          }else if((p_colunas == 'LAL') || (p_colunas == 'LAB')){
            if(mapaReceitas[grupo]) {
              mapaReceitas[grupo] << [
                valorLancado: mapaReceitas[grupo].valorLancado + valorLancado,
                valorLancadoCSV: mapaReceitas[grupo].valorLancadoCSV + valorLancado,
                tipoNatureza: "A"
              ];
            }else{
              mapaReceitas[grupo] = [
                valorLancado: valorLancado,
                valorLancadoCSV: valorLancado,
                tipoNatureza: "A"
              ];
            }
          }else{
            if(mapaReceitas[grupo]) {
              detalhamentoMes = mapaReceitas[grupo].detalheMes
              detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorLancado;
              mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
              mapaReceitas[grupo] << [ tipoNatureza: "A" ];
            }else{
              mapaReceitas[grupo] = [
                detalheMes : getListMonth()
              ];
              detalhamentoMes = mapaReceitas[grupo].detalheMes
              detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorLancado;
              mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
              mapaReceitas[grupo] << [ tipoNatureza: "A" ];
            }
          }
        }

        // FAZ AS VERIFICAÇÕES DE NATUREZAS SINTÉTICAS
        listaNaturezasPai = [];
        receitasAux1 = itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.nivel
        receitasAux2 = itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.nivel
        receitasAux3 = itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        receitasAux4 = itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        receitasAux5 = itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        receitasAux6 = itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        receitasAux7 = itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        receitasAux8 = itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
        receitasAux9 = itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel

        se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux1) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux1)){
          listaNaturezasPai << [
            mascara: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.numero,
            descricao: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.descricao,
            nivel: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.nivel
          ];
        }
        se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux2) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux2)){
          listaNaturezasPai << [
            mascara: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.numero,
            descricao: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.descricao,
            nivel: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.nivel
          ];
        }
        se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux3) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux3)){
          listaNaturezasPai << [
            mascara: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
            descricao: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
            nivel: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
          ];
        }
        se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux4) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux4)){
          listaNaturezasPai << [
            mascara: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
            descricao: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
            nivel: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
          ];
        }
        se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux5) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux5)){
          listaNaturezasPai << [
            mascara: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
            descricao: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
            nivel: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
          ];
        }
        se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux6) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux6)){
          listaNaturezasPai << [
            mascara: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
            descricao: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
            nivel: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
          ];
        }
        se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux7) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux7)){
          listaNaturezasPai << [
            mascara: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
            descricao: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
            nivel: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
          ];
        }
        se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux8) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux8)){
          listaNaturezasPai << [
            mascara: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
            descricao: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
            nivel: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
          ];
        }
        se((p_listarNaturezasSinteticas == "S" && nivelMaxNatureza >= receitasAux9) || (p_listarNaturezasSinteticas == "N" && nivelMaxNatureza == receitasAux9)){
          listaNaturezasPai << [
            mascara: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero,
            descricao: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao,
            nivel: itemLancamentosReceitas.lancamentoReceita.receita.natureza.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.nivel
          ];
        }

        percorrer(listaNaturezasPai){ i ->
          numeroNaturezaAtual = "";
          descNaturezaAtual = "";
          numeroNaturezaAtual = i.mascara?:"";
          descNaturezaAtual = i.descricao?:""; 

          if(numeroNaturezaAtual == "" || descNaturezaAtual == "") { continuar() }

          grupo = [
            tipoRegistro: "ORC",
            entidadeId: itemLancamentosReceitas.lancamentoReceita.entidade.id,
            entidadeNome: itemLancamentosReceitas.lancamentoReceita.entidade.nome,
            numeroOrganograma: (p_organograma || p_quebra == "organograma") ? itemLancamentosReceitas.lancamentoReceita.receita.organograma.numero : "",
            descOrganograma: (p_organograma || p_quebra == "organograma") ? itemLancamentosReceitas.lancamentoReceita.receita.organograma.descricao : "",
            numeroReceita: (p_demonstrar_nivel == 8 && i.nivel == nivelMaxNatureza ? numeroReceita : ""),
            numeroNaturezaReceita: numeroNaturezaAtual,
            descNaturezaReceita: descNaturezaAtual,
            nivelNaturezaReceita: i.nivel,
            marcadoresReceita: marcadoresRegistro,
            numeroRecurso: demonstraRecurso ? numeroRecurso : "",
            descRecurso: demonstraRecurso ? descRecurso : "",
            ehDeducao: "N",
            descDeducao: "nulo"
          ];

          if((p_colunas != 'LM') && (p_colunas != 'LB') && (p_colunas != 'LAL') && (p_colunas != 'LAB')){

            if(mapaReceitas[grupo]) {
              mapaReceitas[grupo] << [
                valorPrevisto: 0.00,
                valorAlteracao: 0.00,
                valorRealizado: 0.00,
                valorInicioPeriodo: 0.00,
                valorFimPeriodo: 0.00,
                valorPeriodo: 0.00,
                valorLancado: mapaReceitas[grupo].valorLancado + valorLancado,
                valorLancadoCSV: mapaReceitas[grupo].valorLancadoCSV + valorLancado,
                tipoNatureza: "S"
              ];
            }else{
              mapaReceitas[grupo] = [
                valorPrevisto: 0.00,
                valorAlteracao: 0.00,
                valorRealizado: 0.00,
                valorInicioPeriodo: 0.00,
                valorFimPeriodo: 0.00,
                valorPeriodo: 0.00,
                valorLancado: valorLancado,
                valorLancadoCSV: valorLancado,
                tipoNatureza: "S"
              ];
            }

          }else if((p_colunas == 'LAL') || (p_colunas == 'LAB')){
            if(mapaReceitas[grupo]) {
              mapaReceitas[grupo] << [
                valorLancado: mapaReceitas[grupo].valorLancado + valorLancado,
                valorLancadoCSV: mapaReceitas[grupo].valorLancadoCSV + valorLancado,
                tipoNatureza: "S"
              ];
            }else{
              mapaReceitas[grupo] = [
                valorLancado: valorLancado,
                valorLancadoCSV: valorLancado,
                tipoNatureza: "S"
              ];
            }
          }else{
            if(mapaReceitas[grupo]) {
              if(mapaReceitas[grupo].tipoNatureza != "A") {
                detalhamentoMes = mapaReceitas[grupo].detalheMes
                detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorLancado;
                mapaReceitas[grupo] << [detalheMes: detalhamentoMes];
              }else{
                continuar();
              }
            }else{
              mapaReceitas[grupo] = [
                detalheMes : getListMonth()
              ];
              detalhamentoMes = mapaReceitas[grupo].detalheMes
              detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorLancado;
              mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
              mapaReceitas[grupo] << [ tipoNatureza: "S" ];
            }
          }

        } // Fim PercorrerNivel
      }
    }
  }
} // FIM RECEITAS ORCAMENTARIAS

// Buscando valores de Receitas Extraorçamentárias
if(p_demonstrarReceitas in ["E","A"] && p_colunas in ["O","OB","P","PB","M","ABL","PABL","MB","ABB","PABB","AL","LAL","AB","LAB"] && !p_organograma) {

  fonteBalanceteMensalRecurso = Dados.contabilidade.v1.balanceteMensalRecurso;

  camposBalanceteMensalRecurso = "mes, valorArrecadacaoExtraorcamentaria, valorRetidoEmpenho, valorRetidoDespesaExtra, valorAjusteExtra, retencaoExercicio.retencao(id,descricao,tipo,pagamentoAntecipado), receitaExtraExercicio.receitaExtra(id,descricao,tipo),"
  camposBalanceteMensalRecurso += " entidade(id,nome), recurso(id,numero,descricao,tipo,superavitFinanceiro), receita(id,numero,natureza(numero,nivel))"

  filtroBalanceteMensalRecurso = "exercicio.ano = $p_exercicio and (receitaExtra.id > 0 or retencao.id > 0)"

  if(p_colunas in ["O","OB","P","PB","AL","LAL","AB","LAB"]) {
    filtroBalanceteMensalRecurso += " and mes >= 1 and mes <= $mesFim"
  }else{
    filtroBalanceteMensalRecurso += " and mes >= $mesInicio and mes <= $mesFim"
  }

  if(p_colunas in ["OB","PB","AB","LAB"]) {
    filtroBalanceteMensalRecurso += " and deducaoExercicio.id is null";
  }

  if(p_entidadeId) {
    filtroBalanceteMensalRecurso += " and entidade.id in ($p_entidadeId)";
  }

  if(p_recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){
    filtroBalanceteMensalRecurso += " and recurso.id in (${listaIdsRecursos.join(',')})";
  }

  if(p_deducao) {
    p_deducao = p_deducao.toString().expressao(~/[\[\]\"]/).substituirPor("");
    filtroBalanceteMensalRecurso += " and deducaoExercicio.id in ($p_deducao)";
  }

  if(p_retencao && p_receitaExtra && p_receitaExtra != -1) {
    filtroBalanceteMensalRecurso += " and (retencaoExercicio.id in ($p_retencao) or receitaExtraExercicio.id in ($p_receitaExtra))"
  }else if(p_retencao) {
    filtroBalanceteMensalRecurso += " and retencaoExercicio.id in ($p_retencao)"
  }else if(p_receitaExtra) {
    filtroBalanceteMensalRecurso += " and receitaExtraExercicio.id in ($p_receitaExtra)"
  }

  if(p_tipoReceitaExtra){
    p_tipoReceitaExtra = p_tipoReceitaExtra.toString().expressao(~/[\[\]\"]/).substituirPor("").replaceAll(", ","','");
    filtroBalanceteMensalRecurso += " and receitaExtra.tipo in ('$p_tipoReceitaExtra')";
  }

  dadosBalanceteMensalRecurso = fonteBalanceteMensalRecurso.busca(campos: camposBalanceteMensalRecurso,
                                                                  criterio: filtroBalanceteMensalRecurso,
                                                                  ordenacao: "entidade.id,mes asc")

  for(itemBMR in dadosBalanceteMensalRecurso) {
    mes = itemBMR.mes;

    descricaoExtra = (itemBMR.retencaoExercicio.retencao.descricao != "" ? itemBMR.retencaoExercicio.retencao.descricao : 
                                                                          (itemBMR.receitaExtraExercicio.receitaExtra.descricao != "" ? itemBMR.receitaExtraExercicio.receitaExtra.descricao : ""));

    valorPeriodo = 0.0;
    valorRealizado = 0.0;
    valorArrecadacaoExtraorcamentaria = 0.00;
    valorRetidoEmpenho = 0.00;
    valorRetidoDespesaExtra = 0.00;
    valorAjusteExtra = 0.00;

    valorArrecadacaoExtraorcamentaria = itemBMR.valorArrecadacaoExtraorcamentaria?:0.0;
    valorRetidoEmpenho = itemBMR.valorRetidoEmpenho?:0.0;
    valorRetidoDespesaExtra = itemBMR.valorRetidoDespesaExtra?:0.0; 
    valorAjusteExtra = itemBMR.valorAjusteExtra > 0 ? itemBMR.valorAjusteExtra?:0.0 : 0.0;    

    valorRealizado = (valorArrecadacaoExtraorcamentaria + valorRetidoEmpenho + valorRetidoDespesaExtra + valorAjusteExtra);

    if(itemBMR.retencaoExercicio.retencao.pagamentoAntecipado == true || itemBMR.receitaExtraExercicio.receitaExtra.tipo == "PAGAMENTO_ANTECIPADO"){
      valorRealizado = (valorRealizado) * -1
    }

    if(mes >= mesInicio && mes <= mesFim){
      valorPeriodo = valorRealizado;
    }

    //? @CON-139257: Regra para demonstração do recurso com base no nível
    numeroRecurso = itemBMR.recurso.numero;
    descRecurso = itemBMR.recurso.descricao;

    if(isRecursoByNivel) {
      numeroRecurso = numeroRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
      descRecurso = mapRecursos[numeroRecurso]?.descricao?:"";
    }

    grupo = [
      tipoRegistro: "EXTRA",
      entidadeId: itemBMR.entidade.id,
      entidadeNome: itemBMR.entidade.nome,
      ehDeducao: "N",
      numeroNaturezaReceita: descricaoExtra,
      descNaturezaReceita: "",
      numeroRecurso: demonstraRecurso ? numeroRecurso : "",
      descRecurso: demonstraRecurso ? descRecurso : ""
    ];

    if(p_colunas in ['M','ABL','PABL','MB','ABB','PABB'] == false) {

      if(mapaReceitas[grupo]) {
        mapaReceitas[grupo] << [
          valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
          valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo,
          valorPeriodoCSV: mapaReceitas[grupo].valorPeriodoCSV + valorPeriodo,
          valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorRealizado,
          valorFimPeriodoCSV: mapaReceitas[grupo].valorFimPeriodoCSV + valorRealizado
        ];
      }else{
        mapaReceitas[grupo] = [
          tipoNatureza: "A",
          valorPrevisto: 0.0,
          valorPrevistoCSV: 0.0,
          valorAlteracao: 0.0,
          valorAlteracaoCSV: 0.0,
          valorRealizado: valorRealizado,
          valorInicioPeriodo: 0.0,
          valorPeriodo: valorPeriodo,
          valorPeriodoCSV: valorPeriodo,
          valorFimPeriodo: valorRealizado,
          valorFimPeriodoCSV: valorRealizado,
          valorLancado: 0.0,
          valorLancadoCSV: 0.0,
        ];
      }

    }else{

      if(mapaReceitas[grupo]) {
        detalhamentoMes = mapaReceitas[grupo].detalheMes
        detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorRealizado;
        mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
        mapaReceitas[grupo] << [ tipoNatureza: "A" ];
      }else{
        mapaReceitas[grupo] = [
          detalheMes: getListMonth()
        ];
        detalhamentoMes = mapaReceitas[grupo].detalheMes
        detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorRealizado;
        mapaReceitas[grupo] << [ detalheMes: detalhamentoMes ];
        mapaReceitas[grupo] << [ tipoNatureza: "A" ];
      }

    }

  }

  fonteAnlArrecadExtra = Dados.contabilidade.v1.recursos.receitas.anulacoes.arrecadacaosExtrasOrcamentarias;

  camposAnlArrecadExtra  = "recursoVinculo(id,valor,tipoPositivoNegativo), recursoVinculo.recurso(id,numero,descricao,tipo,superavitFinanceiro),"
  camposAnlArrecadExtra += "receitaAnulacaoArrecadacao.exercicio.ano, receitaAnulacaoArrecadacao.entidade(id,nome),"
  camposAnlArrecadExtra += "receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao(id,data,valor),"
  camposAnlArrecadExtra += "receitaAnulacaoArrecadacao.receitaArrecadacao(id,valor)"

  ordenacaoAnlArrecadExtra = "receitaAnulacaoArrecadacao.entidade.id,receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.id asc"

  filtroAnlArrecadExtra = "receitaAnulacaoArrecadacao.exercicio.ano = $p_exercicio and receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo in ('TRANSFERENCIA_FINANCEIRA','TRANSFERENCIA_DUODECIMO')"

  if(p_colunas in ["O","OB","P","PB","AL","LAL","AB","LAB"]) {
    filtroAnlArrecadExtra += " and (receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data >= $p_exercicio-01-01 and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data <= $dataCriterioFinal)"
  }else{
    filtroAnlArrecadExtra += " and (receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data >= $dataCriterioInicial and receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data <= $dataCriterioFinal)"
  }

  if(p_entidadeId) {
    filtroAnlArrecadExtra += " and receitaAnulacaoArrecadacao.entidade.id in ($p_entidadeId)";
  }

  if(p_recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){
    filtroAnlArrecadExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})";
  }

  if(p_receitaExtra) {
    filtroAnlArrecadExtra += " and receitaAnulacaoArrecadacao.receitaExtraExercicio.id in ($p_receitaExtra)"
  }

  if(p_tipoReceitaExtra){
    p_tipoReceitaExtra = p_tipoReceitaExtra.toString().expressao(~/[\[\]\"]/).substituirPor("").replaceAll(", ","','");
    filtroAnlArrecadExtra += " and receitaAnulacaoArrecadacao.receitaExtraExercicio.receitaExtra.tipo in ('$p_tipoReceitaExtra')";
  }

  dadosAnlArrecadExtra = fonteAnlArrecadExtra.busca(campos: camposAnlArrecadExtra,
                                                    criterio: filtroAnlArrecadExtra,
                                                    ordenacao: ordenacaoAnlArrecadExtra)

  for(itemAnlArrecadExtra in dadosAnlArrecadExtra) {

    valorAnulacao = itemAnlArrecadExtra?.recursoVinculo?.valor?:0.0;

    chaveAnlArrExtra = [ idEntidade: itemAnlArrecadExtra.receitaAnulacaoArrecadacao.entidade.id,
                         idArrecExtra: itemAnlArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.id,
                         idReceitaArrecExtra: itemAnlArrecadExtra.receitaAnulacaoArrecadacao.receitaArrecadacao.id,
                         idRecurso: itemAnlArrecadExtra.recursoVinculo.recurso.id ];

    if(mapAnlArrExtra[chaveAnlArrExtra]) {
      mapAnlArrExtra[chaveAnlArrExtra] = [ valorAnulacao: mapAnlArrExtra[chaveAnlArrExtra].valorAnulacao + valorAnulacao ];
    }else{
      mapAnlArrExtra[chaveAnlArrExtra] = [ valorAnulacao: valorAnulacao ];
    }

  }

  fonteArrecadacoesExtra = Dados.contabilidade.v1.recursos.receitas.arrecadacoesExtrasOrcamentarias;

  camposArrecadacoesExtra  = "recursoVinculo(id,valor,tipoPositivoNegativo), recursoVinculo.recurso(id,numero,descricao,tipo,nivel,superavitFinanceiro),"
  camposArrecadacoesExtra += " receitaArrecadacao.entidade(id,nome), receitaArrecadacao.arrecadacao(id,data),"
  camposArrecadacoesExtra += " receitaArrecadacao.receitaExtraExercicio.receitaExtra(id,descricao,tipo), receitaArrecadacao.id"

  filtroArrecadacoesExtra = "receitaArrecadacao.exercicio.ano = $p_exercicio and receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo in ('TRANSFERENCIA_FINANCEIRA','TRANSFERENCIA_DUODECIMO')"

  if(p_colunas in ["O","OB","P","PB","AL","LAL","AB","LAB"]) {
    filtroArrecadacoesExtra += " and (receitaArrecadacao.arrecadacao.data >= $p_exercicio-01-01 and receitaArrecadacao.arrecadacao.data <= $dataCriterioFinal)"
  }else{
    filtroArrecadacoesExtra += " and (receitaArrecadacao.arrecadacao.data >= $dataCriterioInicial and receitaArrecadacao.arrecadacao.data <= $dataCriterioFinal)"
  }

  if(p_entidadeId) {
    filtroArrecadacoesExtra += " and receitaArrecadacao.entidade.id in ($p_entidadeId)";
  }

  if(p_recurso || p_tipoRecurso != "TODOS" || p_categoriaRecurso != "TODOS" || p_conteudoNivel != null){
    filtroArrecadacoesExtra += " and recursoVinculo.recurso.id in (${listaIdsRecursos.join(',')})"; 
  }

  if(p_receitaExtra) {
    filtroArrecadacoesExtra += " and receitaArrecadacao.receitaExtraExercicio.id in ($p_receitaExtra)"
  }

  if(p_tipoReceitaExtra){
    p_tipoReceitaExtra = p_tipoReceitaExtra.toString().expressao(~/[\[\]\"]/).substituirPor("").replaceAll(", ","','");
    filtroArrecadacoesExtra += " and receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo in ('$p_tipoReceitaExtra')";
  }

  dadosArrecadacoesExtra = fonteArrecadacoesExtra.busca(campos: camposArrecadacoesExtra,
                                                        criterio: filtroArrecadacoesExtra )

  for(itemArrecadacoesExtra in dadosArrecadacoesExtra) {

    valorAnulacao = 0.0;
    mes = itemArrecadacoesExtra.receitaArrecadacao.arrecadacao.data.format('MM').toLong();
    descricaoExtra = itemArrecadacoesExtra.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao?:"";

    valorPeriodo = 0.0;
    valorRealizado = 0.0;
    valorRealizado = itemArrecadacoesExtra.recursoVinculo.valor;

    // INICIO - DEDUZ O VALOR DA ANULAÇÃO DA ARRECADAÇÃO EXTRA
    chaveAnlArrExtra = [ idEntidade: itemArrecadacoesExtra.receitaArrecadacao.entidade.id,
                         idArrecExtra: itemArrecadacoesExtra.receitaArrecadacao.arrecadacao.id,
                         idReceitaArrecExtra: itemArrecadacoesExtra.receitaArrecadacao.id,
                         idRecurso: itemArrecadacoesExtra.recursoVinculo.recurso.id ];

    if(mapAnlArrExtra[chaveAnlArrExtra]) {
      valorAnulacao = mapAnlArrExtra[chaveAnlArrExtra].valorAnulacao
    }

    valorRealizado = (valorRealizado - valorAnulacao);

    if(mes >= mesInicio && mes <= mesFim){
      valorPeriodo = valorRealizado;
    }

    //? @CON-139257: Regra para demonstração do recurso com base no nível
    numeroRecurso = itemArrecadacoesExtra.recursoVinculo.recurso.numero;
    descRecurso = itemArrecadacoesExtra.recursoVinculo.recurso.descricao;

    if(isRecursoByNivel) {
      numeroRecurso = numeroRecurso.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
      descRecurso = mapRecursos[numeroRecurso]?.descricao?:"";
    }

    grupo = [ tipoRegistro: "EXTRA",
              entidadeId: itemArrecadacoesExtra.receitaArrecadacao.entidade.id,
              entidadeNome: itemArrecadacoesExtra.receitaArrecadacao.entidade.nome,
              ehDeducao: "N",
              numeroNaturezaReceita: descricaoExtra,
              descNaturezaReceita: "",
              numeroRecurso: demonstraRecurso ? numeroRecurso : "",
              descRecurso: demonstraRecurso ? descRecurso : ""
            ];

    if(p_colunas in ['M','ABL','PABL','MB','ABB','PABB'] == false) {

      if(mapaReceitas[grupo]) {
        mapaReceitas[grupo] << [
          valorRealizado: mapaReceitas[grupo].valorRealizado + valorRealizado,
          valorPeriodo: mapaReceitas[grupo].valorPeriodo + valorPeriodo,
          valorPeriodoCSV: mapaReceitas[grupo].valorPeriodoCSV + valorPeriodo,
          valorFimPeriodo: mapaReceitas[grupo].valorFimPeriodo + valorRealizado,
          valorFimPeriodoCSV: mapaReceitas[grupo].valorFimPeriodoCSV + valorRealizado
        ];
      }else{
        mapaReceitas[grupo] = [
          tipoNatureza: "A",
          valorPrevisto: 0.0,
          valorPrevistoCSV: 0.0,
          valorAlteracao: 0.0,
          valorAlteracaoCSV: 0.0,
          valorRealizado: valorRealizado,
          valorInicioPeriodo: 0.0,
          valorPeriodo: valorPeriodo,
          valorPeriodoCSV: valorPeriodo,
          valorFimPeriodo: valorRealizado,
          valorFimPeriodoCSV: valorRealizado,
          valorLancado: 0.0,
          valorLancadoCSV: 0.0
        ];
      }

    }else{

      if(mapaReceitas[grupo]) {
        detalhamentoMes = mapaReceitas[grupo].detalheMes
        detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorRealizado;
        mapaReceitas[grupo] << [ detalheMes : detalhamentoMes ];
        mapaReceitas[grupo] << [ tipoNatureza: "A" ];
      }else{
        mapaReceitas[grupo] = [
          detalheMes: getListMonth()
        ];
        detalhamentoMes = mapaReceitas[grupo].detalheMes
        detalhamentoMes["$mes"] = detalhamentoMes["$mes"] + valorRealizado;
        mapaReceitas[grupo] << [ detalheMes: detalhamentoMes ];
        mapaReceitas[grupo] << [ tipoNatureza: "A" ];
      }
      
    }
  }
}


linha = [];

for(map in mapaReceitas){
  totalMeses = ((p_colunas in ['M','ABL','MB','ABB','PM','PBIM','LM','LB']) ? map.value?.detalheMes?.values().sum() : 0.00);
  hasMovimentacao = false;
  for(vl in map.value.detalheMes){
    if(vl.value != 0) { hasMovimentacao = true }
  }
  if(p_colunas in ['M','ABL','MB','ABB','PM','PBIM','LM','LB'] && totalMeses == 0.00 && !hasMovimentacao){ continue }
  ehLinhaAnalitica = (map.value?.ehFolha || (p_demonstrar_nivel != 8 && p_demonstrar_nivel <= map.key.nivelNaturezaReceita));
  tipoNatureza = ehLinhaAnalitica ? "A" : map.value?.tipoNatureza?:"";

  //? [CORRIGIDO CON-142950] Quando a folha demonstrada é uma natureza sintética (p_demonstrar_nivel
  //? menor que o nível analítico), o laço sintético jamais alimentou os campos *CSV, e o CSV saía
  //? zerado. Nessa situação a linha da folha assume o valor acumulado da própria natureza.
  ehSinteticaFolha = (ehLinhaAnalitica && map.value?.tipoNatureza == "S");
  vlPrevistoCSV   = ehSinteticaFolha ? (map.value?.valorPrevisto?:0.00)   : (map.value?.valorPrevistoCSV?:0.00);
  vlAlteracaoCSV  = ehSinteticaFolha ? (map.value?.valorAlteracao?:0.00)  : (map.value?.valorAlteracaoCSV?:0.00);
  vlFimPeriodoCSV = ehSinteticaFolha ? (map.value?.valorFimPeriodo?:0.00) : (map.value?.valorFimPeriodoCSV?:0.00);
  vlPeriodoCSV    = ehSinteticaFolha ? (map.value?.valorPeriodo?:0.00)    : (map.value?.valorPeriodoCSV?:0.00);
  vlLancadoCSV    = ehSinteticaFolha ? (map.value?.valorLancado?:0.00)    : (map.value?.valorLancadoCSV?:0.00);

  linha << [
    entidadeId: map.key.entidadeId,
    entidadeNome: map.key.entidadeNome,
    numeroOrganograma: map.key.numeroOrganograma ? utilitarios.formatarCampo(mascaraOrganograma, map.key.numeroOrganograma) : "",
    descOrganograma: map.key.descOrganograma,
    numeroReceita: map?.key?.numeroReceita?:"",
    numeroNaturezaReceita: ( map.key.tipoRegistro == "EXTRA" ? map.key.numeroNaturezaReceita : utilitarios.formatarCampo(mascaraNaturezaReceita,map.key.numeroNaturezaReceita) ),
    descNaturezaReceita: map.key.descNaturezaReceita,
    marcadoresReceita: map?.key?.marcadoresReceita?:"",
    numeroRecurso: utilitarios.formatarCampo(mascaraRecurso,map.key.numeroRecurso),
    descRecurso: map.key.descRecurso,
    ehDeducao: map.key.ehDeducao,
    tipoRegistro: (map.key.tipoRegistro == "EXTRA" ? 3 : (p_demonstrarDeducoes == "S" ? (map.key.ehDeducao == "N" ? 1 : 2) : 0 )),
    descDeducao: map.key.descDeducao,
    valorLancado: map.value?.valorLancado?:0.00,
    valorLancadoCSV: vlLancadoCSV,
    valorPrevisto: map.value?.valorPrevisto?:0.00,
    valorPrevistoCSV: vlPrevistoCSV,
    valorAlteracao: map.value?.valorAlteracao?:0.00,
    valorAlteracaoCSV: vlAlteracaoCSV,
    valorRealizado: map.value?.valorRealizado?:0.00,
    valorInicioPeriodo: map.value?.valorInicioPeriodo?:0.00,
    valorFimPeriodo: map.value?.valorFimPeriodo?:0.00,
    valorFimPeriodoCSV: vlFimPeriodoCSV,
    valorPeriodo: map.value?.valorPeriodo?:0.00,
    valorPeriodoCSV: vlPeriodoCSV,
    tipoNatureza: tipoNatureza,
    mesInicio: String.valueOf(mesInicio),
    mesFim: String.valueOf(mesFim),
    p_colunas: p_colunas,
    valorRealizadoProg1: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["1"] : 0.00),
    valorRealizadoProg2: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["2"] : 0.00),
    valorRealizadoProg3: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["3"] : 0.00),
    valorRealizadoProg4: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["4"] : 0.00),
    valorRealizadoProg5: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["5"] : 0.00),
    valorRealizadoProg6: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["6"] : 0.00),
    valorRealizadoProg7: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["7"] : 0.00),
    valorRealizadoProg8: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["8"] : 0.00),
    valorRealizadoProg9: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["9"] : 0.00),
    valorRealizadoProg10: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["10"] : 0.00),
    valorRealizadoProg11: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["11"] : 0.00),
    valorRealizadoProg12: ((p_colunas in ['PABL','PABB']) && map.value?.detalheMesProg ? map.value?.detalheMesProg["12"] : 0.00),
    valorRealizado1: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["1"] : 0.00),
    valorRealizado2: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["2"] : 0.00),
    valorRealizado3: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["3"] : 0.00),
    valorRealizado4: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["4"] : 0.00),
    valorRealizado5: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["5"] : 0.00),
    valorRealizado6: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["6"] : 0.00),
    valorRealizado7: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["7"] : 0.00),
    valorRealizado8: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["8"] : 0.00),
    valorRealizado9: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["9"] : 0.00),
    valorRealizado10: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["10"] : 0.00),
    valorRealizado11: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["11"] : 0.00),
    valorRealizado12: ((p_colunas in ['M','ABL','MB','ABB','PABB','PM','PBIM','LM','LB','PABL']) && map.value?.detalheMes ? map.value?.detalheMes["12"] : 0.00),
    totalMeses: totalMeses,
    listaAssinaturas: listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao
  ]

}

linha.each{ i ->
  fonte.inserirLinha(i);
}

retornar fonte;