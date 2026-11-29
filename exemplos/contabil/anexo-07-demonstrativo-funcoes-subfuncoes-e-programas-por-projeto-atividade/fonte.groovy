utilitarios = importar "utilitarios_contabil_cloud";
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  mesInicio: Esquema.caracter,
  mesFim: Esquema.caracter,
  funcaoNumero: Esquema.caracter,
  funcaoDesc: Esquema.caracter,
  subfuncaoNumero: Esquema.caracter,
  subfuncaoDesc: Esquema.caracter,
  programaNumero: Esquema.caracter,
  programaDesc: Esquema.caracter,
  acaoNumero: Esquema.caracter,
  acaoDesc: Esquema.caracter,
  operacoesEspeciais: Esquema.numero,
  projetos: Esquema.numero,
  atividades: Esquema.numero,
  valorTotal: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([nome: Esquema.caracter,
                                                  cpf: Esquema.caracter,
                                                  funcao: Esquema.caracter,
                                                  complemento: Esquema.caracter])),
];

fonte = Dados.dinamico.v2.novo(esquema)

p_exercicio     = parametros.p_exercicio.valor;
p_consolidado   = parametros.p_consolidado.selecionado.valor;
p_entidadeId    = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_despesa       = parametros.p_despesa.selecionado.valor;
p_tipoPeriodo   = parametros.p_tipoPeriodo.selecionado.valor;
p_mesInicio     = parametros.p_mesInicio?.valor?:1;
p_mesFim        = parametros.p_mesFim?.valor?:12;
p_assinaturaId  = parametros.p_assinaturaId?.selecionado?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

se(p_tipoPeriodo == "A") {
  p_mesInicio = 1;
  p_mesFim    = 12;
}

if(p_mesInicio > 12 || p_mesFim > 12){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' e 'Mês Fim', deve ser compreendido entre 1 e 12!")
}

if(p_mesInicio > p_mesFim){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
}


/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinaturaId,
                          				     false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)		
/* FIM DAS ASSINATURAS */

mapaDespesas = [:];


def listaEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id", criterio: (p_entidadeId ? "id in (${p_entidadeId.join(",")})" : "id > 0")).collect{ it.id };

  criteriosDespesas = "exercicio.ano = $p_exercicio"

camposDespesas = "despesa.funcao(numero,descricao), despesa.subfuncao(numero,descricao), despesa.programa(numero,descricao), despesa.acao(numero,descricao,tipo), valorEmpenhado, valorLiquidado, valorPago";
ordenacaoDespesas = "despesa.funcao.numero, despesa.subfuncao.numero, despesa.programa.id, despesa.acao.numero asc";

for(ent in listaEntidades){

  for(newMes in p_mesInicio..p_mesFim){

    newCriterio = criteriosDespesas.concat(" and entidade.id = $ent and mes = $newMes")

    bDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa.busca(criterio: newCriterio, campos: camposDespesas, ordenacao: ordenacaoDespesas);

    percorrer(bDespesa) { bDesp ->

      valorOpEspeciais  = 0.0;
      valorProjetos     = 0.0;
      valorAtividades   = 0.0;
      valorTotal        = 0.0;

      switch(p_despesa){
        case "E": valor = bDesp.valorEmpenhado; break;
        case "L": valor = bDesp.valorLiquidado; break;
        case "P": valor = bDesp.valorPago; break;
      }

      switch(bDesp.despesa.acao.tipo){
        case "PROJETO": valorProjetos += valor; break;
        case "ATIVIDADE": valorAtividades += valor; break;
        default: valorOpEspeciais += valor; break; // OPERAÇÕES ESPECIAIS
      }

      // Trata a exceção de 'Reserva de Contingência'
      se(bDesp.despesa.funcao.numero == 99) {
        valorProjetos   = 0.0;
        valorAtividades = 0.0;
        valorOpEspeciais += valor;
      }

      valorTotal += valor;

      grupo = [
        listaAssinaturas: listaAssinaturas,
        funcaoNumero: String.format("%02d",bDesp.despesa.funcao.numero),
        funcaoDesc: bDesp.despesa.funcao.descricao,
        subfuncaoNumero: String.format("%03d",bDesp.despesa.subfuncao.numero),
        subfuncaoDesc: bDesp.despesa.subfuncao.descricao,
        programaNumero: String.format("%04d",bDesp.despesa.programa.numero),
        programaDesc: bDesp.despesa.programa.descricao,
        acaoNumero: bDesp.despesa.acao.numero,
        acaoDesc: bDesp.despesa.acao.descricao
      ];

      se(mapaDespesas[grupo]){
        mapaDespesas[grupo] = [
          operacoesEspeciais:  mapaDespesas[grupo].operacoesEspeciais + valorOpEspeciais,
          projetos: mapaDespesas[grupo].projetos + valorProjetos,
          atividades: mapaDespesas[grupo].atividades + valorAtividades,
          valorTotal: mapaDespesas[grupo].valorTotal + valorTotal
        ];
      }senao{
        mapaDespesas[grupo] = [
          operacoesEspeciais: valorOpEspeciais,
          projetos:valorProjetos,
          atividades: valorAtividades,
          valorTotal: valorTotal
        ];
      }
    }
  }
}

mapaDespesas.each { k, v ->

  se(k.acaoNumero.size() >= 8 && k.acaoNumero.subTexto(4,4) != "0000"){
    acaoDesc = mapaDespesas?.find{it.key.acaoNumero.take(4) == k.acaoNumero.take(4) && it.key.acaoNumero.subTexto(4,4) == "0000"}?.key?.acaoDesc?:k.acaoDesc
  }senao{
    acaoDesc = k.acaoDesc
  }

  fonte.inserirLinha([
    listaAssinaturas: k.listaAssinaturas,
    siaficIdentificacao: siaficIdentificacao,
    mesInicio: "" + p_mesInicio,
    mesFim: "" + p_mesFim,
    funcaoNumero: k.funcaoNumero,
    funcaoDesc: k.funcaoDesc,
    subfuncaoNumero: k.subfuncaoNumero,
    subfuncaoDesc: k.subfuncaoDesc,
    programaNumero: k.programaNumero,
    programaDesc: k.programaDesc,
    acaoNumero: k.acaoNumero.take(4),
    acaoDesc: acaoDesc,
    operacoesEspeciais: v.operacoesEspeciais,
    projetos: v.projetos,
    atividades: v.atividades,
    valorTotal: v.valorTotal,
  ]);
}

retornar fonte;