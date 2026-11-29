utilitarios = importar "utilitarios_contabil_cloud";
def siaficIdentificacao = utilitarios.siaficIdentificacao();

def getDadosDespesa = { exercicio ->

  camposDespesa = "id, funcao(numero,descricao), subfuncao(numero,descricao), acao(numero,descricao), programa(numero,descricao)"
  filtroDespesa = "loa.exercicio.ano = $exercicio";
      
  despesasOrcamentarias = Dados.contabilidade.v1.despesaOrcamentaria.busca(criterio: filtroDespesa, campos: camposDespesa)
  despesasNaoPrevistas = Dados.contabilidade.v1.despesasNaoPrevistas.busca(criterio: filtroDespesa, campos: camposDespesa)
      
  for(despesa in despesasOrcamentarias){
    mapDadosDespesas[despesa.id] = despesa;
  }
  for(despesa in despesasNaoPrevistas){
    mapDadosDespesas[despesa.id] = despesa;
  }

}

esquema = [
    numeroFuncao: Esquema.caracter, 
    funcaoDesc: Esquema.caracter,
    programaNumero: Esquema.caracter, 
    programaDesc: Esquema.caracter,
    subfuncaoNumero: Esquema.caracter,
    subfuncaoDesc: Esquema.caracter,
    acaoNumero: Esquema.caracter,
    acaoDesc: Esquema.caracter,
    ordinario: Esquema.numero,
    vinculado: Esquema.numero,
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
p_entidadeId    = parametros.p_entidadeId?.selecionados?.valor?:[];
p_tipoPeriodo   = parametros.p_tipoPeriodo.selecionado.valor;
p_mesInicio     = parametros.p_mesInicio?.valor?:1;
p_mesFim        = parametros.p_mesFim?.valor?:12;
p_assinaturaId  = parametros.p_assinaturaId?.selecionado?.valor?:nulo;
p_despesa       = parametros.p_despesa.selecionado.valor;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

se(p_tipoPeriodo == "A") {
  p_mesInicio = 1;
  p_mesFim = 12;
} 

se(p_mesFim > 12){
  p_mesFim = 12
}

//ASSINATURAS
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinaturaId,
                          				     false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)		

mapaAnexo8 = [:];
mapDadosDespesas = [:]
getDadosDespesa(p_exercicio)

se(p_entidadeId.size() == 0){
  p_entidadeId = Dados.suite.licenciamento.v1.entidades.busca(criterio: "id > 0", campos: "id").collect{it.id}
}

fonteBalanceteMensalEmpenhos = Dados.contabilidade.v1.balanceteMensalEmpenhos;
camposBalanceteMensalEmpenhos = "valorEmpenhado, valorLiquidado, valorPago, despesa(id), recursoValidoExercicio.tipo"

for(ent in p_entidadeId){

  for(mes in p_mesInicio..p_mesFim){

    filtroBalanceteMensalEmpenhos = "exercicio.ano = $p_exercicio and entidade.id = $ent and mes = $mes and resto = false"

    dadosBalanceteMensalEmpenhos = fonteBalanceteMensalEmpenhos.busca(criterio: filtroBalanceteMensalEmpenhos,campos: camposBalanceteMensalEmpenhos)
    
    for(mDesp in dadosBalanceteMensalEmpenhos) {
    
      valorOrdinario = 0.0;
      valorVinculado = 0.0;
      valorTotal = 0.0;
      
      switch(p_despesa){
        case "E": valor = mDesp.valorEmpenhado; break;
        case "L": valor = mDesp.valorLiquidado; break;
        case "P": valor = mDesp.valorPago; break;
      }
    
      se(mDesp.recursoValidoExercicio.tipo == "ORDINARIO") { 
        valorOrdinario += valor;
      } senao {
        valorVinculado += valor;
      }
    
      valorTotal += valor;

      dadosDespesas = mapDadosDespesas[mDesp.despesa.id]
     
      grupo = [
        numeroFuncao: String.format("%02d",dadosDespesas.funcao.numero),
        funcaoDesc: dadosDespesas.funcao.descricao,
        programaNumero: String.format("%04d",dadosDespesas.programa.numero),
        programaDesc: dadosDespesas.programa.descricao,
        subfuncaoNumero: String.format("%03d",dadosDespesas.subfuncao.numero),
        subfuncaoDesc: dadosDespesas.subfuncao.descricao,
        acaoNumero: dadosDespesas.acao.numero,
        acaoDesc: dadosDespesas.acao.descricao
      ];
      
      se(mapaAnexo8[grupo]) {
        mapaAnexo8[grupo] = [
          ordinario: mapaAnexo8[grupo].ordinario + valorOrdinario,
          vinculado: mapaAnexo8[grupo].vinculado + valorVinculado,
          valorTotal: mapaAnexo8[grupo].valorTotal + valorTotal
        ];    
      } senao {
        mapaAnexo8[grupo] = [
          ordinario: valorOrdinario,
          vinculado: valorVinculado,
          valorTotal: valorTotal
        ];
      }
    }
  }
}

mapaAnexo8.sort{a, b -> a.key.numeroFuncao <=> b.key.numeroFuncao ?: a.key.programaNumero <=> b.key.programaNumero ?: a.key.subfuncaoNumero <=> b.key.subfuncaoNumero ?: a.key.acaoNumero <=> b.key.acaoNumero}.each{ k, v ->

  se(k.acaoNumero.size() >= 8 && k.acaoNumero.subTexto(4,4) != "0000"){
    acaoDesc = mapaAnexo8?.find{it.key.acaoNumero.take(4) == k.acaoNumero.take(4) && it.key.acaoNumero.subTexto(4,4) == "0000"}?.key?.acaoDesc?:k.acaoDesc;
  }senao{
    acaoDesc = k.acaoDesc;
  }

  permissiveis = true;

  se(v.ordinario == 0 && v.vinculado == 0 && v.valorTotal == 0) { permissiveis = false; }

  se(permissiveis) {
    fonte.inserirLinha([
      listaAssinaturas: listaAssinaturas,
      siaficIdentificacao: siaficIdentificacao,
      mesInicio: "" + p_mesInicio,
      mesFim: "" + p_mesFim,
      numeroFuncao: k.numeroFuncao,
      funcaoDesc: k.funcaoDesc,
      programaNumero: k.programaNumero,
      programaDesc: k.programaDesc,
      subfuncaoNumero: k.subfuncaoNumero,
      subfuncaoDesc: k.subfuncaoDesc,
      acaoNumero: k.acaoNumero.take(4),
      acaoDesc: acaoDesc,      
      ordinario: v.ordinario,
      vinculado: v.vinculado,
      valorTotal: v.valorTotal      
    ]);
  }
}

retornar fonte;