utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

utilitariosCadastrais = Scripts.bth.contabil.utilitarios.auxiliar.cadastral.importar();

def getDadosDespesa = { exercicio, entidade = "" ->

  mapDespesa = [:];

  camposDespesa = "id,funcao(numero,descricao),subfuncao(numero,descricao),programa(numero,descricao),acao(numero,descricao),natureza(id,numero,nivel,descricao),"
  camposDespesa += "organograma(id,nivel,numero,descricao,configuracao.id), organograma.organogramaPai(numero,descricao, organogramaPai(numero,descricao, organogramaPai(numero,descricao)))"
  filtroDespesa = "loa.exercicio.ano = $exercicio";

  if(entidade){
    filtroDespesa += " and entidade.id in (${entidade})"
  }

  despesasOrcamentarias = Dados.contabilidade.v1.despesaOrcamentaria.busca(criterio: filtroDespesa, campos: camposDespesa + ", marcadores")
  despesasNaoPrevistas = Dados.contabilidade.v1.despesasNaoPrevistas.busca(criterio: filtroDespesa, campos: camposDespesa)

  for(despesa in despesasOrcamentarias){
    mapDespesa[despesa.id] = despesa;
  }
  for(despesa in despesasNaoPrevistas){
    mapDespesa[despesa.id] = despesa;
    mapDespesa[despesa.id] += [marcadores:""];
  }

  return mapDespesa;
}

esquema = [
  entidadeDespesa: Esquema.caracter,
  numOrganograma: Esquema.caracter,
  descOrganograma: Esquema.caracter,
  numOrganogramaPai: Esquema.caracter,
  descOrganogramaPai: Esquema.caracter,
  numFuncao: Esquema.caracter,
  descFuncao: Esquema.caracter,
  numSubFuncao: Esquema.caracter,
  descSubFuncao: Esquema.caracter,
  numPrograma: Esquema.caracter,
  descPrograma: Esquema.caracter,
  numAcao: Esquema.caracter,
  descAcao: Esquema.caracter,
  numNatureza: Esquema.caracter,
  descNatureza: Esquema.caracter,
  numRecurso: Esquema.caracter,
  descRecurso: Esquema.caracter,
  valorPrevisto: Esquema.numero,
  valorAlteracao: Esquema.numero,
  valorBloqueado: Esquema.numero,
  valorEmpenhado: Esquema.numero,
  valorEmLiquidado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  creditoOrcado: Esquema.numero,
  creditoSuplementado: Esquema.numero,
  creditoAnulado: Esquema.numero,
  creditoTotal: Esquema.numero,
  despesaInicioPeriodo: Esquema.numero,
  despesaFimPeriodo: Esquema.numero,
  valorPeriodo: Esquema.numero, 
  saldo: Esquema.numero,
  nivel: Esquema.caracter,
  nivelDespesa: Esquema.caracter,
  mesInicio : Esquema.caracter,
  mesFim : Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ]),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

p_entidadeId = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_exercicio = parametros.p_exercicio.valor;
p_tipoPeriodo = parametros.p_tipoPeriodo.selecionado.valor;
p_periodo = parametros.p_periodo.valor?:1;
p_periodo_final = parametros.p_periodo_final.valor?:12;
p_despesa = parametros.p_despesa.valor?:nulo;
p_num_despesa = parametros.p_num_despesa?.valor?:nulo;
p_natureza = parametros.p_natureza?.valor?:nulo;
p_nivelElemento = parametros.p_nivelElemento.valor?:nulo;
p_recurso = parametros.p_recurso?.valor?:nulo;
p_organograma = parametros.p_organograma?.valor?:nulo;
p_funcao = parametros.p_funcao?.valor?:nulo;
p_subfuncao = parametros.p_subFuncao?.valor?:nulo;
p_programa = parametros.p_programa?.valor?:nulo;
p_acao = parametros?.p_acao?.selecionados?.valor?:nulo;
p_assinantes = parametros.p_assinantes?.valor?:nulo;
p_marcador = parametros.p_marcador?.selecionados?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null;

p_demonstrarRecursoNivel = parametros?.p_demonstrarRecursoNivel?.valor?:null;
isRecursoByNivel = (p_demonstrarRecursoNivel ? true : false);

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [];
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

se(p_tipoPeriodo == "A") {
  p_periodo = 1;
  p_periodo_final = 12;
}

se(p_periodo_final > 12){
  p_periodo_final = 12;
}

configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idOrganograma     = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};

mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

auxConfiguracaoOrganograma = ""
mapaBalanceteDespesa = [:];
mapaNaturezaDespesaNiveis = utilitariosCadastrais.getNaturezasDespesaNiveis(p_exercicio)


//? @CON-139257: Criada a possibilidade de demonstração do recurso com base no nível
def mapRecursos = utilitariosCadastrais.getRecursos(p_exercicio,"numero");
def mapNiveisRecursos = utilitariosCadastrais.getRecursosNiveis(p_exercicio);

def maxNivelRecurso = (isRecursoByNivel ? (mapNiveisRecursos.isEmpty() ? 0 : mapNiveisRecursos.keySet().max()) : 0);
def qtdDigitosAteNivel = (isRecursoByNivel ? (mapNiveisRecursos[p_demonstrarRecursoNivel.toInteger()]?.digitosAteNivel ?: 0) : 0);
def totalDigitosMaxNivel = (isRecursoByNivel ? (mapNiveisRecursos[maxNivelRecurso]?.digitosAteNivel ?: 0) : 0);


criteriosBalDespesa = "exercicio.ano = $p_exercicio"

se(p_entidadeId == nulo) {
  p_entidadeId = [];
  for(e in Dados.contabilidade.v1.entidades.busca(campos:"id")) {
    p_entidadeId << e.id
  }
}

// Configura o parâmetro opcional de organograma no filtro, caso organograma sintético pesquisa os analiticos conforme o nível anterior, caso analitico pesquisa o memso em específico
mapaNivelOrganograma = [:];
niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas.busca(campos: "nivel,digitos",criterio:"configuracao.id = $idOrganograma.id",ordenacao:"nivel desc")
percorrer(niveisOrganogramas){ nivelOrganograma ->
  se(indice == 0){
    ultimoNivel = nivelOrganograma.nivel;
  }
  mapaNivelOrganograma[nivelOrganograma.nivel] = [digitos: nivelOrganograma.digitos];
}

se(p_organograma) {
  criteriosBalDespesa += " and (";

  index = 0;
  p_organograma = Caracteres.dividir(p_organograma, ~/\,/);
  percorrer(p_organograma) {

    numeroOrganograma = item;
    nivelOrganograma = ultimoNivel;
    organogramas = Dados.contabilidade.v1.organogramas.busca(campos: "nivel",criterio:"configuracao.id = $idOrganograma.id and numero = '$numeroOrganograma'");
    percorrer(organogramas){ organograma ->
      nivelOrganograma = organograma.nivel;
    }

    se (numeroOrganograma && ultimoNivel && nivelOrganograma && nivelOrganograma < ultimoNivel){

      tamanhoNumeroOrganograma = Caracteres.tamanho(numeroOrganograma);
      tamanhoNivel = 0;
      for(nivel in 1..nivelOrganograma){
        se (mapaNivelOrganograma[nivel]){
          tamanhoNivel += mapaNivelOrganograma[nivel].digitos;
        }
      }

      se(tamanhoNivel > 0 && tamanhoNivel < tamanhoNumeroOrganograma){
        numeroOrganogramaSintetico = Caracteres.esquerda(""+numeroOrganograma, tamanhoNivel);
      	numeroOrganogramaAnalitico = Caracteres.direita(""+numeroOrganograma, tamanhoNumeroOrganograma - tamanhoNivel);
        numeroOrganogramaAnaliticoFormatado = ( "" + numeroOrganogramaAnalitico).expressao(~/(0+$)/).substituirPor("")
      	numeroOrganograma = numeroOrganogramaSintetico + numeroOrganogramaAnaliticoFormatado;
      }
    }

    se(index == 0){
      criteriosBalDespesa += "despesa.organograma.numero like '$numeroOrganograma%'";
    } senao {
      criteriosBalDespesa +=" or despesa.organograma.numero like '$numeroOrganograma%'";
    }
    index += 1;
  }
  criteriosBalDespesa += ")";
}

se(p_funcao) {
  p_funcao = ("" + p_funcao).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.funcao.id in ($p_funcao)";
}

se(p_subfuncao) {
  p_subfuncao = ("" + p_subfuncao).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.subfuncao.id in ($p_subfuncao)";
}

se(p_programa) {
  p_programa = ("" + p_programa).expressao(~/[\[\]]/).substituirPor("");
  criteriosBalDespesa += " and despesa.programa.id in ($p_programa)";
}

se(p_acao) {
    idAcao = Dados.contabilidade.v1.acoes.busca(criterio: "ppa.quadrienio.inicio <= ${p_exercicio} and ppa.quadrienio.fim >= ${p_exercicio}", campos: "configuracaoAcao(id)", primeiro : true)?.configuracaoAcao?.id?:null
    p_acao_aux = "";
    arrayFilterOrgan = [];

    criteriosBalDespesa += " and (";
    for(item in p_acao){
      if(p_acao_aux != ""){p_acao_aux += ","}
      p_acao_aux += "'$item'"
    }

    fonteConfigAcao = Dados.contabilidade.v1.acoes;
    camposConfigAcao = "configuracaoAcao.id,nivel,numero,descricao,numeroFormatado,numeroFormatadoReduzido";
    criterioConfigAcao = "configuracao.id = $idAcao and numero in ($p_acao_aux)"

    //percorre a fonte de ações para identificar o numero formatado
    def index = 0
    for(configAcao in fonteConfigAcao.busca(campos:camposConfigAcao,criterio:criterioConfigAcao,ordenacao:"numero asc")){
      for(item in p_acao){
        if(configAcao.numero == item){
          numAcao = configAcao.numeroFormatadoReduzido;
          o =  Caracteres.substituir(numAcao,".", "");
          if(index == 0){
            arrayFilterOrgan << "$o"
            criteriosBalDespesa += "despesa.acao.numero like '$o%'";
          } else {
            arrayFilterOrgan << "$o"
            criteriosBalDespesa +=" or despesa.acao.numero like '$o%'";
          }
          break;
        }
        index++
      }
    }
    criteriosBalDespesa += ")";
}

se(p_num_despesa) {
  p_num_despesa = ("" + p_num_despesa).expressao(~/[\[\]\"]/).substituirPor("");
  criteriosBalDespesa += " and despesa.numero in ($p_num_despesa)";
}

//? @CON-128276: Criada regra para filtro pela natureza da despesa
criterioAuxDespOrc = "";
criterioAuxDespExec = "";
if(p_natureza) {
  natureza = p_natureza.replace("?", "_").split(",");
  criterioAuxDespOrc += " and (";
  criterioAuxDespExec += " and (";
  index = 0
  for(item in natureza) {
    if(index == 0){
      criterioAuxDespOrc += "despesa.natureza.numero like '$item%'"
      criterioAuxDespExec += "despesa.natureza.numero like '$item%' or empenho.natureza.numero like '$item%'";
    }else{
      criterioAuxDespOrc +=" or despesa.natureza.numero like '$item%'"
      criterioAuxDespExec +=" or despesa.natureza.numero like '$item%' or empenho.natureza.numero like '$item%'";
    }
    index++;
  }
  criterioAuxDespOrc += ")";
  criterioAuxDespExec += ")";
}

se(p_recurso) {
  p_recurso = ("" + p_recurso).expressao(~/[\[\]]/).substituirPor("");
  p_recurso = Caracteres.substituir(p_recurso,",","','")
  p_recurso = Caracteres.substituir(p_recurso," ","'")

  listaRecursos = [];
  filtroRecursos = "numero in ('$p_recurso') and configuracao.exercicios = $p_exercicio"
  dadosRecursos = Dados.contabilidade.v1.recursos.busca(criterio: filtroRecursos,campos: "id")
  percorrer (dadosRecursos) { itemRecursos ->
    listaRecursos << itemRecursos.id;
  }
  criteriosBalDespesa += " and recurso.id in (${listaRecursos.join(',')})";
}


mapDespesa = getDadosDespesa(p_exercicio);

for(registro in ["ORCAMENTO","EXECUCAO"]){

  fonteBalDespesa = (registro == "ORCAMENTO" ? Dados.contabilidade.v1.balanceteOrcamentarioDespesaMensal : Dados.contabilidade.v1.balanceteMensalEmpenhos);
  camposBalDespesa = "entidade(id,nome),mes,despesa.id,"

  if(registro == "ORCAMENTO"){
    camposBalDespesa += "valorPrevisto,valorAlteracao,valorBloqueado,recurso(id,numero,descricao,marcadores)";
    criteriosBalDespesaTipo = criteriosBalDespesa.concat(criterioAuxDespOrc)
  }else{
    camposBalDespesa += "empenho.marcadores,valorEmpenhado,valorEmLiquidacao,valorLiquidado,valorPago,empenho.natureza(id,numero,descricao),recursoValidoExercicio(id,numero,descricao,marcadores)"
    criteriosBalDespesaTipo = criteriosBalDespesa.concat(criterioAuxDespExec)
  }

  for(ent in p_entidadeId){

    for(mes in 1..p_periodo_final){

      newCriterioBalDespesa = criteriosBalDespesaTipo.concat(registro == "ORCAMENTO" ? " and entidade.id = $ent and mes = $mes" : " and entidade.id = $ent and mes = $mes and resto = false")

      movimentacaoDespesa = fonteBalDespesa.busca(campos: camposBalDespesa,
                                                  criterio: newCriterioBalDespesa);

      percorrer(movimentacaoDespesa) { bDespesa ->

        dadosDespesa = mapDespesa[bDespesa.despesa.id];
        naturezaId = registro == "ORCAMENTO" ? dadosDespesa.natureza.id : bDespesa.empenho.natureza.id;

        existeMarcadorExecucao = "false";
        existeMarcadorOrcamento = "false";
        marcadoresRegistroOrcamento = "";
        marcadoresRegistroExecucao = "";

        valorPrevisto    = 0.0;
        valorAlteracao   = 0.0;
        valorBloqueado   = 0.0;
        valorEmpenhado   = 0.0;
        valorEmLiquidacao = 0.0;
        valorLiquidado   = 0.0;
        valorPago        = 0.0;

        se(registro == "ORCAMENTO"){

          recursoNumero = bDespesa.recurso.numero;
          recursoDescricao = bDespesa.recurso.descricao;
          recursoMarcadores = bDespesa.recurso.marcadores;

          valorPrevisto    = bDespesa?.valorPrevisto?:0.0;
          valorAlteracao   = bDespesa?.valorAlteracao?:0.0;
          valorBloqueado   = bDespesa?.valorBloqueado?:0.0;

        }senao{

          recursoNumero = bDespesa.recursoValidoExercicio.numero;
          recursoDescricao = bDespesa.recursoValidoExercicio.descricao;
          recursoMarcadores = bDespesa.recursoValidoExercicio.marcadores;

          valorEmpenhado   = bDespesa?.valorEmpenhado?:0.0;
          valorEmLiquidacao = bDespesa?.valorEmLiquidacao?:0.0;
          valorLiquidado   = bDespesa?.valorLiquidado?:0.0;
          valorPago        = bDespesa?.valorPago?:0.0;

        }

        //? @CON-139257: Regra para demonstração do recurso com base no nível
        if(isRecursoByNivel) {
          recursoNumero = recursoNumero.take(qtdDigitosAteNivel).padRight(totalDigitosMaxNivel, "0");
          recursoDescricao = mapRecursos[recursoNumero]?.descricao?:"";
        }


        se(p_marcador){

          marcadoresRegistroOrcamento = dadosDespesa.marcadores?:"";
          se(marcadoresRegistroOrcamento == "") { marcadoresRegistroOrcamento = recursoMarcadores?:"";}
          marcadoresRegistroExecucao = (registro == "ORCAMENTO" ? "" : bDespesa?.empenho?.marcadores?:"");

          se(marcadoresRegistroOrcamento == "" && marcadoresRegistroExecucao == ""){
            continuar();
          }senao{

            percorrer(p_marcador){ parametroMarcador ->
              se(marcadoresRegistroOrcamento.expressao(~/$parametroMarcador/).encontrouPadrao() == true){
                existeMarcadorOrcamento = "true"; parar();
              }
            }
            percorrer(p_marcador){ parametroMarcadorExecucao ->
              se(marcadoresRegistroExecucao.expressao(~/$parametroMarcadorExecucao/).encontrouPadrao() == true){
                existeMarcadorExecucao = "true"; parar();
              }
            }
          }
        }

        percorrer(de: 3, ate: p_nivelElemento) {
          numNatureza = "";
          descNatureza = "";

          switch(indice){
            case 3:
              numNatureza = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel3.numero;
              descNatureza  = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel3.descricao;
              break;
            case 4:
              numNatureza = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel4.numero;
              descNatureza  = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel4.descricao;
              break;
            case 5:
              numNatureza = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel5.numero;
              descNatureza  = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel5.descricao;
              break;
            case 6:
              numNatureza = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel6.numero;
              descNatureza  = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel6.descricao;
              break;
            case 7:
              numNatureza = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel7.numero;
              descNatureza  = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel7.descricao;
              break;
            case 8:
              numNatureza = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel8.numero;
              descNatureza  = mapaNaturezaDespesaNiveis[naturezaId].naturezaNivel8.descricao;
              break;
          }

          se(numNatureza == "" || descNatureza == "") { continuar() }

          mes              = bDespesa.mes;
          nivelDespesa     = dadosDespesa.natureza.nivel;
          entidadeDespesa  = bDespesa.entidade.nome;
          entidadeId       = bDespesa.entidade.id;
          numFuncao        = String.format("%02d",dadosDespesa.funcao.numero);
          descFuncao       = dadosDespesa.funcao.descricao;
          numSubFuncao     = String.format("%03d",dadosDespesa.subfuncao.numero);
          descSubFuncao    = dadosDespesa.subfuncao.descricao;
          numPrograma      = String.format("%04d",dadosDespesa.programa.numero);
          descPrograma     = dadosDespesa.programa.descricao;
          numAcao          = dadosDespesa.acao.numero;
          descAcao         = dadosDespesa.acao.descricao;
          numRecurso       = recursoNumero;
          descRecurso      = recursoDescricao;

          auxConfiguracaoOrganograma = dadosDespesa.organograma.configuracao.id;

          //? @CON-128276: Criada regra para agrupar pelo organograma pai
          if(dadosDespesa.organograma.nivel == 2){
            numOrganograma        = dadosDespesa.organograma.numero;
            descOrganograma       = dadosDespesa.organograma.descricao;
            numOrganogramaPai     = dadosDespesa.organograma.organogramaPai.numero;
            descOrganogramaPai    = dadosDespesa.organograma.organogramaPai.descricao;
          }else if(dadosDespesa.organograma.nivel == 3){
            numOrganograma        = dadosDespesa.organograma.numero;
            descOrganograma       = dadosDespesa.organograma.descricao;
            numOrganogramaPai     = dadosDespesa.organograma.organogramaPai.organogramaPai.numero;
            descOrganogramaPai    = dadosDespesa.organograma.organogramaPai.organogramaPai.descricao;
          }else if(dadosDespesa.organograma.nivel == 4){
            numOrganograma        = dadosDespesa.organograma.numero;
            descOrganograma       = dadosDespesa.organograma.descricao;
            numOrganogramaPai     = dadosDespesa.organograma.organogramaPai.organogramaPai.organogramaPai.numero;
            descOrganogramaPai    = dadosDespesa.organograma.organogramaPai.organogramaPai.organogramaPai.descricao;
          }

          if(mes < p_periodo){
            valorBloqueado   = 0.0;
            valorEmpenhado   = 0.0;
            valorEmLiquidacao = 0.0;
            valorLiquidado   = 0.0;
            valorPago        = 0.0;
          }

          creditoOrcado        = 0.0;
          creditoSuplementado  = 0.0;
          creditoAnulado       = 0.0;
          creditoTotal         = 0.0;
          despesaInicioPeriodo = 0.0;
          despesaFimPeriodo    = 0.0;
          valorPeriodo         = 0.0;

          se(existeMarcadorOrcamento == "true" || p_marcador == nulo){
            creditoOrcado = valorPrevisto;
            creditoSuplementado = valorAlteracao;
            creditoAnulado = valorBloqueado;
            creditoTotal = (creditoOrcado + creditoSuplementado);
          }

          valor = 0.0;
          if(registro == "EXECUCAO"){
            switch(p_despesa){
              case "E": valor = bDespesa.valorEmpenhado; break;
              case "L": valor = bDespesa.valorLiquidado; break;
              case "P": valor = bDespesa.valorPago; break;
            }
          }

          se(mes < p_periodo_final && (existeMarcadorExecucao == "true" || p_marcador == nulo)){
            despesaInicioPeriodo = valor;
          }

          se(mes <= p_periodo_final && (existeMarcadorExecucao == "true" || p_marcador == nulo)){
            despesaFimPeriodo = valor;
          }

          se(mes >= p_periodo && mes <= p_periodo_final && (existeMarcadorExecucao == "true" || p_marcador == nulo)) {
            valorPeriodo = valor;
          }

          //Se o mês utilizado no relatório for Janeiro, iguala os valores de início e fim
          se(mes == 1) {
            despesaInicioPeriodo = despesaFimPeriodo;
          }

          saldo = creditoTotal - despesaFimPeriodo;

          grupo = [
            entidadeDespesa: entidadeDespesa,
            entidadeId: entidadeId,
            numOrganograma: numOrganograma,
            descOrganograma: descOrganograma,
            numOrganogramaPai: numOrganogramaPai,
            descOrganogramaPai: descOrganogramaPai,
            numFuncao: numFuncao,
            descFuncao: descFuncao,
            numSubFuncao: numSubFuncao,
            descSubFuncao: descSubFuncao,
            numPrograma: numPrograma,
            descPrograma: descPrograma,
            numAcao: numAcao,
            descAcao: descAcao,
            numNatureza: numNatureza,
            descNatureza: descNatureza,
            numRecurso: numRecurso,
            descRecurso: descRecurso,
            nivel: indice,
            nivelDespesa: nivelDespesa
          ];

          se(mapaBalanceteDespesa[grupo]) {
            mapaBalanceteDespesa[grupo] = [
              valorPrevisto: mapaBalanceteDespesa[grupo].valorPrevisto + valorPrevisto,
              valorAlteracao: mapaBalanceteDespesa[grupo].valorAlteracao + valorAlteracao,
              valorBloqueado: mapaBalanceteDespesa[grupo].valorBloqueado + valorBloqueado,
              valorEmpenhado: mapaBalanceteDespesa[grupo].valorEmpenhado + valorEmpenhado,
              valorEmLiquidacao: mapaBalanceteDespesa[grupo].valorEmLiquidacao + valorEmLiquidacao,
              valorLiquidado: mapaBalanceteDespesa[grupo].valorLiquidado + valorLiquidado,
              valorPago: mapaBalanceteDespesa[grupo].valorPago + valorPago,
              creditoOrcado: mapaBalanceteDespesa[grupo].creditoOrcado + creditoOrcado,
              creditoSuplementado: mapaBalanceteDespesa[grupo].creditoSuplementado + creditoSuplementado,
              creditoAnulado: mapaBalanceteDespesa[grupo].creditoAnulado + creditoAnulado,
              creditoTotal: mapaBalanceteDespesa[grupo].creditoTotal + creditoTotal,
              despesaInicioPeriodo: mapaBalanceteDespesa[grupo].despesaInicioPeriodo + despesaInicioPeriodo,
              despesaFimPeriodo: mapaBalanceteDespesa[grupo].despesaFimPeriodo + despesaFimPeriodo,
              saldo:  mapaBalanceteDespesa[grupo].saldo + saldo,
              valorPeriodo:  mapaBalanceteDespesa[grupo].valorPeriodo + valorPeriodo
            ];
          } senao {
            mapaBalanceteDespesa[grupo] = [
              valorPrevisto: valorPrevisto,
              valorAlteracao: valorAlteracao,
              valorBloqueado: valorBloqueado,
              valorEmpenhado: valorEmpenhado,
              valorEmLiquidacao: valorEmLiquidacao,
              valorLiquidado: valorLiquidado,
              valorPago: valorPago,
              creditoOrcado: creditoOrcado,
              creditoSuplementado: creditoSuplementado,
              creditoAnulado: creditoAnulado,
              creditoTotal: creditoTotal,
              despesaInicioPeriodo: despesaInicioPeriodo,
              despesaFimPeriodo: despesaFimPeriodo,
              saldo: saldo,
              valorPeriodo: valorPeriodo
            ];
          }
        }
      }
    }
  }
}

niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas
criterioNiveisOrganogramas = "nivel <= 2"

se(auxConfiguracaoOrganograma != ""){
  criterioNiveisOrganogramas += " and configuracao.id = $auxConfiguracaoOrganograma";
}

niveisOrganogramas = niveisOrganogramas.busca(campos: "configuracao.id,nivel,digitos",criterio: criterioNiveisOrganogramas,ordenacao: "nivel asc");

auxOrgan = 0;
percorrer(niveisOrganogramas){ niveis ->
  auxOrgan += niveis.digitos;
}

mapaBalanceteDespesa.sort{ x, y -> x.key.entidadeDespesa <=> y.key.entidadeDespesa ?: x.key.numOrganogramaPai <=> y.key.numOrganogramaPai ?: x.key.numOrganograma <=> y.key.numOrganograma ?: x.key.numFuncao <=> y.key.numFuncao ?: x.key.numSubFuncao <=> y.key.numSubFuncao ?: 
                                   x.key.numPrograma <=> y.key.numPrograma ?: x.key.numAcao <=> y.key.numAcao ?: x.key.numNatureza <=> y.key.numNatureza ?: x.key.numRecurso <=> y.key.numRecurso}.each{ k, v ->

  se(k.numAcao.size() >= 8 && k.numAcao.subTexto(4,4) != "0000"){
    descAcao = mapaBalanceteDespesa?.find{it.key.numAcao.take(4) == k.numAcao.take(4) && it.key.numAcao.subTexto(4,4) == "0000"}?.key?.descAcao?:k.descAcao;
  }senao{
    descAcao = k.descAcao;
  }

  permissiveis = true;

  se(v.valorPeriodo == 0 && v.despesaFimPeriodo == 0 && v.creditoOrcado == 0 && v.creditoTotal == 0) { permissiveis = false; }

  se(permissiveis) {
    fonte.inserirLinha([
      entidadeDespesa: k.entidadeDespesa,
      numOrganograma: utilitarios.formatarCampo(mascaraOrganograma,k.numOrganograma).subTexto(0,auxOrgan+1),
      descOrganograma: k.descOrganograma,
      numOrganogramaPai: utilitarios.formatarCampo(mascaraOrganograma,k.numOrganogramaPai).subTexto(0,auxOrgan+1),
      descOrganogramaPai: k.descOrganogramaPai,
      numFuncao: k.numFuncao,
      descFuncao: k.descFuncao,
      numSubFuncao: k.numSubFuncao,
      descSubFuncao: k.descSubFuncao,
      numPrograma: k.numPrograma,
      descPrograma: k.descPrograma,
      numAcao: k.numAcao.take(4),
      descAcao: descAcao,
      numNatureza: utilitarios.formatarCampo(mascaraNaturezaDespesa,k.numNatureza),
      descNatureza: k.descNatureza,
      numRecurso: utilitarios.formatarCampo(mascaraRecurso,k.numRecurso),
      descRecurso: k.descRecurso,
      valorPrevisto: v.valorPrevisto,
      valorAlteracao: v.valorAlteracao,
      valorBloqueado: v.valorBloqueado,
      valorEmpenhado: v.valorEmpenhado,
      valorEmLiquidado: v.valorEmLiquidacao,
      valorLiquidado: v.valorLiquidado,
      valorPago: v.valorPago,
      creditoOrcado: v.creditoOrcado,
      creditoSuplementado: v.creditoSuplementado,
      creditoAnulado: v.creditoAnulado,
      creditoTotal: v.creditoTotal,
      despesaInicioPeriodo: v.despesaInicioPeriodo,
      despesaFimPeriodo: v.despesaFimPeriodo,
      saldo: v.saldo,
      nivel: k.nivel,
      nivelDespesa: k.nivelDespesa,
      valorPeriodo: v.valorPeriodo,
      mesInicio: "" + p_periodo,
      mesFim: "" + p_periodo_final, 
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]);
  }
}

retornar fonte;