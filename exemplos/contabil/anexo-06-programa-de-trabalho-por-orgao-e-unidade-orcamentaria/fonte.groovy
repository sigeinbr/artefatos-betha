utilitarios = importar "utilitarios_contabil_cloud";
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  entidadeDespesa: Esquema.caracter, 
  numOrganograma: Esquema.caracter,
  descOrganograma: Esquema.caracter,
  numOrganogramaOrgao: Esquema.caracter,
  descOrganogramaOrgao: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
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
  mesInicio: Esquema.caracter,
  mesFim: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([nome: Esquema.caracter,
                                                  cpf: Esquema.caracter,
                                                  funcao: Esquema.caracter,
                                                  complemento: Esquema.caracter]))
];

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio     = parametros.p_exercicio.valor;
p_consolidado   = parametros.p_consolidado.selecionado.valor;
p_entidadeId    = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_tipoPeriodo   = parametros.p_tipoPeriodo.selecionado.valor;
p_mesInicio     = parametros.p_mesInicio?.valor?:1;
p_mesFim        = parametros.p_mesFim?.valor?:12;
p_assinaturaId  = parametros.p_assinaturaId?.selecionado?.valor?:nulo;
p_despesa       = parametros.p_despesa.selecionado.valor;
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

mapaAnexo6 = [:];

criteriosAnexo6 = "exercicio.ano = $p_exercicio";

def listaEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id", criterio: (p_entidadeId ? "id in (${p_entidadeId.join(",")})" : "id > 0")).collect{ it.id };

ordenacaoAnexo6 = "entidade.id,despesa.organograma.numero,despesa.funcao.numero,despesa.subfuncao.numero,despesa.programa.numero,despesa.acao.numero,despesa.natureza.numero asc";

camposAnexo6 = "entidade.nome, despesa.organograma(numero, descricao, nivel),despesa.organograma.organogramaPai(numero, descricao, nivel),despesa.organograma.configuracao(id),"
camposAnexo6 += "despesa.funcao(numero, descricao), despesa.subfuncao(numero, descricao), despesa.programa(numero, descricao),despesa.acao(numero, descricao, tipo), valorEmpenhado, valorLiquidado, valorPago, mes";

nivelMaxOrganograma = 0;
auxConfiguracaoOrganograma = "";

for(ent in listaEntidades){

  for(mes in p_mesInicio..p_mesFim){

    newCriterio = criteriosAnexo6.concat(" and entidade.id = $ent and mes = $mes");

    movimentacaoDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa.busca(criterio: newCriterio, campos: camposAnexo6, ordenacao: ordenacaoAnexo6); 

    percorrer(movimentacaoDespesa) { mDesp ->

      tipoAcao          = mDesp.despesa.acao.tipo;
      valorOpEspeciais  = 0.0;
      valorProjetos     = 0.0;
      valorAtividades   = 0.0;
      valorTotal        = 0.0;
      auxConfiguracaoOrganograma = mDesp.despesa.organograma.configuracao.id;

      switch(p_despesa){
        case "E": valor = mDesp.valorEmpenhado; break;
        case "L": valor = mDesp.valorLiquidado; break;
        case "P": valor = mDesp.valorPago; break;
      }

      //identifica Orgao/Unidade
      se(mDesp.despesa.organograma.nivel > nivelMaxOrganograma) {
        nivelMaxOrganograma = mDesp.despesa.organograma.nivel;
      }

      //Orgao
      numOrganogramaOrgao  = mDesp.despesa.organograma.organogramaPai.numero;
      nivelOrganogramaOrgao  = mDesp.despesa.organograma.organogramaPai.nivel;
      descOrganogramaOrgao = mDesp.despesa.organograma.organogramaPai.descricao;

      //Unidade
      numOrganograma  = mDesp.despesa.organograma.numero;
      nivelOrganograma  = mDesp.despesa.organograma.nivel;
      descOrganograma = mDesp.despesa.organograma.descricao;

      // Define o tipo de ação e atualiza a variável correta;
      se(tipoAcao == "PROJETO") {
        valorProjetos += valor;
      } senao {
        se(tipoAcao == "ATIVIDADE") {
          valorAtividades += valor;
        } senao { // OPERAÇÕES ESPECIAIS
          valorOpEspeciais += valor;
        }
      }

      // Trata a exceção de 'Reserva de Contingência'
      se(mDesp.despesa.funcao.numero == 99) {
        valorProjetos   = 0.0;
        valorAtividades = 0.0;
        valorOpEspeciais += valor;
      }

      // Calcula o valor total, independente do tipo de ação
      valorTotal += valor;

      grupo = [
        entidadeDespesa: mDesp.entidade.nome,
        numOrganograma: mDesp.despesa.organograma.numero,
        descOrganograma: mDesp.despesa.organograma.descricao,
        numOrganogramaOrgao: numOrganogramaOrgao,
        descOrganogramaOrgao: descOrganogramaOrgao,
        numeroFuncao: String.format("%02d",mDesp.despesa.funcao.numero),
        funcaoDesc: mDesp.despesa.funcao.descricao,
        subfuncaoNumero: String.format("%03d",mDesp.despesa.subfuncao.numero),
        subfuncaoDesc: mDesp.despesa.subfuncao.descricao,
        programaNumero: String.format("%04d",mDesp.despesa.programa.numero),
        programaDesc: mDesp.despesa.programa.descricao,
        acaoNumero: mDesp.despesa.acao.numero,
        acaoDesc: mDesp.despesa.acao.descricao
      ];

      se(mapaAnexo6[grupo]) {
        mapaAnexo6[grupo] << [
          operacoesEspeciais: mapaAnexo6[grupo].operacoesEspeciais + valorOpEspeciais,
          projetos: mapaAnexo6[grupo].projetos + valorProjetos,
          atividades: mapaAnexo6[grupo].atividades + valorAtividades,
          valorTotal: mapaAnexo6[grupo].valorTotal + valorTotal
        ];
      } senao {
        mapaAnexo6[grupo] = [
          operacoesEspeciais: valorOpEspeciais,
          projetos:valorProjetos,
          atividades: valorAtividades,
          valorTotal: valorTotal
        ];
      }
    }
  }
}

/*Nivel Organograma*/
niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas
criterioNiveisOrganogramas = "nivel <= $nivelMaxOrganograma"

se(auxConfiguracaoOrganograma != ""){
  criterioNiveisOrganogramas += " and configuracao.id = $auxConfiguracaoOrganograma";
}

niveisOrganogramas = niveisOrganogramas.busca(campos: "configuracao.id,nivel,digitos",criterio: criterioNiveisOrganogramas,ordenacao: "nivel asc");

auxOrgan = "";
auxUnid = "";
percorrer(niveisOrganogramas){ niveis ->
  se(niveis.nivel == 1){
    auxOrgan = niveis.digitos;
  }senao{
    se(niveis.nivel == 2){
      auxUnid = niveis.digitos;
    }senao{
      parar();
    }
  }
}

mapaAnexo6.each{ k, v ->

  se(k.acaoNumero.size() >= 8 && k.acaoNumero.subTexto(4,4) != "0000"){
    acaoDesc = mapaAnexo6?.find{it.key.acaoNumero.take(4) == k.acaoNumero.take(4) && it.key.acaoNumero.subTexto(4,4) == "0000" && it.key.entidadeDespesa == k.entidadeDespesa}?.key?.acaoDesc?:k.acaoDesc
  }senao{
    acaoDesc = k.acaoDesc
  }

  permissiveis = true;

  se(v.operacoesEspeciais == 0 && v.projetos == 0 && v.atividades == 0 && v.valorTotal == 0) { permissiveis = false; }

  se(permissiveis) {
    fonte.inserirLinha([
      entidadeDespesa: k.entidadeDespesa,
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao,
      mesInicio: "" + p_mesInicio,
      mesFim: "" + p_mesFim,
      numOrganograma: k.numOrganograma.subTexto(auxOrgan,auxUnid),
      descOrganograma: k.descOrganograma,
      numOrganogramaOrgao: k.numOrganogramaOrgao.subTexto(0,auxOrgan),
      descOrganogramaOrgao: k.descOrganogramaOrgao,
      numeroFuncao: k.numeroFuncao,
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
      valorTotal: v.valorTotal
    ]);
  }
}

retornar fonte;