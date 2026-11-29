// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();
utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";
siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  marcador: Esquema.caracter,
  subFuncao: Esquema.caracter,
  descSubFuncao: Esquema.caracter,
  numNatureza: Esquema.caracter,
  descNatureza: Esquema.caracter,
  nivel: Esquema.caracter,
  valorEmpenhado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  valorcreditoOrcado: Esquema.numero,
  valorcreditoTotal: Esquema.numero,
  descricao_tipo_periodo: Esquema.caracter,
  listaAssinaturas: Esquema.lista( Esquema.objeto([ nome: Esquema.caracter,
                                                    cpf: Esquema.caracter,
                                                    funcao: Esquema.caracter,
                                                    complemento: Esquema.caracter ])),
  siaficIdentificacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio = parametros.p_exercicio.valor;
p_periodo = parametros.p_periodo?.valor?:nulo;
p_entidadeId = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_consolidado = parametros.p_consolidado?.selecionado.valor;
p_tipoPeriodo = parametros.p_tipoPeriodo?.selecionado.valor;
p_subfuncao = parametros.p_subFuncao?.selecionados?.valor?:nulo;
p_marcador = parametros.p_marcador?.selecionados?.valor?:nulo;
p_considerarMarcador = parametros.p_considerarMarcador?.selecionado.valor;
codigoAssinatura = parametros.assinatura?.valor?:null;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

if(p_entidadeId){
  p_entidadeId = p_entidadeId.join(",");
}

def listEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id", criterio: (p_entidadeId ? "id in ($p_entidadeId)" : "id > 0")).collect{ it.id };


/* INICIO DAS ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                        					 false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)		
/* FIM DAS ASSINATURAS */

switch(p_tipoPeriodo){
  case "M":
    mesParametro = p_periodo;
    descricao_tipo_periodo = "Mês";
  break;
  case "B":
    mesParametro = (p_periodo * 2);
    descricao_tipo_periodo = "Bimestre";
  break;
  case "T":
    mesParametro = (p_periodo * 3);
    descricao_tipo_periodo = "Trimestre";
  break;
  case "Q":
    mesParametro = (p_periodo * 4);
    descricao_tipo_periodo = "Quadrimestre";
  break;
  case "S":
    mesParametro = (p_periodo * 6);
    descricao_tipo_periodo = "Semestre";
  break;
  default:
    mesParametro = 12;
    descricao_tipo_periodo = "Mês";
}

if(mesParametro > 12){ mesParametro = 12 };

/*** VARIAVEIS ***/
valorcreditoOrcado = 0.0;
valorcreditoTotal  = 0.0;
valorEmpenhado     = 0.0;
valorLiquidado     = 0.0;
valorPago          = 0.0;

p_marcadorString = "";
mapaBalanceteDespesa = [:];

mapNaturezasDespesa = utilitarioCadastral.getNaturezasDespesa(p_exercicio);
mapSubFuncao = utilitarioCadastral.getSubFuncao(p_exercicio);


fonteDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
camposDespesa = "exercicio.ano, entidade.id, despesa.subfuncao.id, despesa.natureza.id,";
camposDespesa += "valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago, mes, tipoRegistro, despesa.marcadores, recurso.marcadores, empenho.marcadores,";
camposDespesa += "naturezaNivel1.id, naturezaNivel2.id, naturezaNivel3.id, naturezaNivel4.id, naturezaNivel5.id, naturezaNivel6.id, naturezaNivel7.id, naturezaNivel8.id, naturezaNivel9.id, naturezaNivel10.id";
// ordenacaoDespesa = "despesa.subfuncao.numero, despesa.natureza.numero, naturezaNivel1.numero,naturezaNivel2.numero,naturezaNivel3.numero,naturezaNivel4.numero,naturezaNivel5.numero,naturezaNivel6.numero,naturezaNivel7.numero,naturezaNivel8.numero,naturezaNivel9.numero,naturezaNivel10.numero asc"

criteriosDespesa = "exercicio.ano = $p_exercicio and despesa.funcao.numero = 10";

if(listEntidades){
  criteriosDespesa += " and entidade.id in (${listEntidades.join(",")})";
}

// Adiciona o filtros opcional de subfunção, caso inseridos pelo usuario
if(p_subfuncao) {
  p_subfuncao = ("" + p_subfuncao).expressao(~/[\[\]]/).substituirPor("");
  criteriosDespesa += " and despesa.subfuncao.id in ($p_subfuncao)";
}

if(p_marcador) {
  p_marcadorString = (""+p_marcador).expressao(~/[\[\]]/).substituirPor("");
}


for(mes in 1..mesParametro){

  criteriosDespesaMes = criteriosDespesa.concat(" and mes = $mes");

  dadosBalDespesa = fonteDespesa.busca(campos: camposDespesa,
                                       criterio: criteriosDespesaMes)

  for(bDespesa in dadosBalDespesa){

    subFuncao = mapSubFuncao[bDespesa.despesa.subfuncao.id]?.numero;
    descSubFuncao = mapSubFuncao[bDespesa.despesa.subfuncao.id]?.descricao;

    percorrer(de: 1, ate: 10) {

      switch(indice){
        case 1:
          nivel = mapNaturezasDespesa[bDespesa.naturezaNivel1.id]?.nivel;
          numNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel1.id]?.numero;
          descNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel1.id]?.descricao;
        break;
        case 2:
          nivel = mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.nivel;
          numNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.numero;
          descNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.descricao;
        break;
        case 3:
          nivel = mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.nivel;
          numNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.numero;
          descNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.descricao;
        break;
        case 4:
          nivel = mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.nivel;
          numNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.numero;
          descNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.descricao;
        break;
        case 5:
          nivel = mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.nivel;
          numNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.numero;
          descNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.descricao;
        break;
        case 6:
          nivel = mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.nivel;
          numNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.numero;
          descNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.descricao;
        break;
        case 7:
          nivel = mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.nivel;
          numNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.numero;
          descNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.descricao;
        break;
        case 8:
          nivel = mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.nivel;
          numNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.numero;
          descNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.descricao;
        break;
        case 9:
          nivel = mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.nivel;
          numNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.numero;
          descNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.descricao;
        break;
        case 10:
          nivel = mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.nivel;
          numNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.numero;
          descNatureza = mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.descricao;
        break;
        default:
          nivel = "";
          numNatureza = "";
          descNatureza = "";
        break;
      }

      if(nivel != indice) { continuar() };

      marcadoresDespesa = "";
      listaMarcador = [];

      // Busca os marcadores do Empenho
      marcadoresValidos = (p_considerarMarcador == "EMPENHOS") ? bDespesa.empenho.marcadores : bDespesa.recurso.marcadores;
      if(bDespesa.valorEmpenhado != 0 || bDespesa.valorLiquidado != 0 || bDespesa.valorPago != 0){
        if(marcadoresValidos.expressao(~/SIOPS/).encontrouPadrao() == true){
          listaMarcadores = marcadoresValidos.dividir(",[ ]")
          percorrer(listaMarcadores){
            if(item.expressao(~/SIOPS/).encontrouPadrao() == true){
              marcadores = item;
              listaMarcador << marcadores;
            }
          }
          marcadoresDespesa = (""+listaMarcador).expressao(~/[\[\]]/).substituirPor("");

          valorEmpenhado = bDespesa.valorEmpenhado;
          valorLiquidado = bDespesa.valorLiquidado;
          valorPago      = bDespesa.valorPago;
        }else{
          valorEmpenhado = bDespesa.valorEmpenhado;
          valorLiquidado = bDespesa.valorLiquidado;
          valorPago      = bDespesa.valorPago;
        }
      }

      //Busca Marcadores do Rercurso / Despesa
      if(bDespesa.valorPrevisto != 0 || bDespesa.valorAlteracao != 0){
        listaMarcadores = bDespesa.despesa.marcadores?:"";
        if(listaMarcadores == "") { listaMarcadores = bDespesa.recurso.marcadores?:"" };
        if(listaMarcadores.expressao(~/SIOPS/).encontrouPadrao() == true){
          listaMarcadores = listaMarcadores.dividir(",[ ]");
          percorrer(listaMarcadores){
            if(item.expressao(~/SIOPS/).encontrouPadrao() == true){
              marcadores = item;
              listaMarcador << marcadores;
            }
          }
          marcadoresDespesa = (""+listaMarcador).expressao(~/[\[\]]/).substituirPor("");

          valorcreditoOrcado = bDespesa.valorPrevisto;
          valorcreditoTotal = (bDespesa.valorPrevisto + bDespesa.valorAlteracao);
        }else{
          valorcreditoOrcado = bDespesa.valorPrevisto;
          valorcreditoTotal = (bDespesa.valorPrevisto + bDespesa.valorAlteracao);
        }
      }

      grupo = [ marcador: marcadoresDespesa,
                subFuncao: subFuncao,
                descSubFuncao: descSubFuncao,
                nivel: nivel,
                numNatureza: numNatureza,
                descNatureza: descNatureza ];

      if(mapaBalanceteDespesa[grupo]) {
        mapaBalanceteDespesa[grupo] = [
          valorcreditoOrcado: (mapaBalanceteDespesa[grupo].valorcreditoOrcado + valorcreditoOrcado),
          valorcreditoTotal: (mapaBalanceteDespesa[grupo].valorcreditoTotal + valorcreditoTotal),
          valorEmpenhado: (mapaBalanceteDespesa[grupo].valorEmpenhado + valorEmpenhado),
          valorLiquidado: (mapaBalanceteDespesa[grupo].valorLiquidado + valorLiquidado),
          valorPago: (mapaBalanceteDespesa[grupo].valorPago + valorPago)
        ];
      }else{
        mapaBalanceteDespesa[grupo] = [
          valorcreditoOrcado: valorcreditoOrcado,
          valorcreditoTotal: valorcreditoTotal,
          valorEmpenhado: valorEmpenhado,
          valorLiquidado: valorLiquidado,
          valorPago: valorPago
        ];
      }

    }

    //zerando as variaveis para serem reutilizadas no MAPA
    valorEmpenhado = 0.0;
    valorLiquidado = 0.0;
    valorPago = 0.0;
    valorcreditoOrcado = 0.0;
    valorcreditoTotal = 0.0;
  }

}


mapaBalanceteDespesa.each{ k, v ->

  imprimiveis = false;

  if(p_marcador){
    if(v.valorcreditoOrcado != 0 || v.valorcreditoTotal != 0 || v.valorEmpenhado != 0 || v.valorLiquidado != 0 || v.valorPago != 0){
      percorrer(p_marcador){ listap_marcador ->
        if(listap_marcador in (k.marcador.dividir(",[ ]"))){
          imprimiveis = true;
        }
      }
    }
  }

  if(p_marcador == nulo){
    if(v.valorcreditoOrcado != 0 || v.valorcreditoTotal != 0 || v.valorEmpenhado != 0 || v.valorLiquidado != 0 || v.valorPago != 0){
      imprimiveis = true
    }
  }

  if(imprimiveis){
    fonte.inserirLinha ([
      marcador: k.marcador,
      subFuncao: k.subFuncao,
      descSubFuncao: k.descSubFuncao,
      numNatureza: k.numNatureza,
      descNatureza: k.descNatureza,
      nivel: k.nivel,
      valorcreditoOrcado: v.valorcreditoOrcado,
      valorcreditoTotal: v.valorcreditoTotal,
      valorEmpenhado: v.valorEmpenhado,
      valorLiquidado: v.valorLiquidado,
      valorPago: v.valorPago,
      descricao_tipo_periodo: descricao_tipo_periodo,
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao
    ]);
  }

}

retornar fonte;