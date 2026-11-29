utilitarios = importar "utilitarios_contabil_cloud";
utilitarioCadastral = importar "bth.contabil.utilitarios.auxiliar.cadastral";
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  numNatureza: Esquema.caracter,
  descNatureza: Esquema.caracter,
  nivel: Esquema.caracter,
  nivelDespesa: Esquema.caracter,
  tipoNatureza: Esquema.caracter,
  valorRelatorio: Esquema.numero,
  mesInicio: Esquema.caracter,
  mesFim: Esquema.caracter,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([ nome: Esquema.caracter,
                                                   cpf: Esquema.caracter,
                                                   funcao: Esquema.caracter,
                                                   complemento: Esquema.caracter ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio       = parametros.p_exercicio.valor;
p_consolidado     = parametros.p_consolidado?.selecionado.valor;
p_entidadeId      = parametros.p_entidadeId?.selecionados?.valor?:nulo;
p_periodo_inicial = parametros.p_periodo_inicial?.valor?:nulo;
p_periodo_final   = parametros.p_periodo_final?.valor?:nulo;
p_liquidada       = parametros.p_liquidada.selecionado.valor;
p_assinantes      = parametros.p_assinantes?.selecionado?.valor?:nulo;
p_tipoPeriodo     = parametros.p_tipoPeriodo?.selecionado.valor;
p_nivel_natureza  = Integer.valueOf(String.valueOf(parametros.p_nivel_natureza.valor));
p_intra           = (parametros.p_intra.valor == 'S') ? true : false
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinantes,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

if(p_tipoPeriodo == "A") {
  p_periodo_inicial = 1;
  p_periodo_final   = 12;
}else{
  if(!p_periodo_inicial) { p_periodo_inicial = 1; }
  if(!p_periodo_final) { p_periodo_final = 12; }
}

if(p_periodo_inicial > 12 || p_periodo_final > 12){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' e 'Mês Fim', deve ser compreendido entre 1 e 12!")
}

if(p_periodo_inicial > p_periodo_final){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
}

//configurações de formatação
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);


valorRelatorio = 0.0;
mapaBalanceteDespesa = [:];
auxConfiguracaoOrganograma = ""
nivelMaxElemento = "";

if(p_entidadeId){
  p_entidadeId = p_entidadeId.join(",");
}

def listaEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id", criterio: (p_entidadeId ? "id in ($p_entidadeId)" : "id > 0")).collect{ it.id };

def mapNaturezasDespesa = utilitarioCadastral.getNaturezasDespesa(p_exercicio);


fonteMovimentacaoDespesa = Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa;
camposBalDespesa = "exercicio.ano, entidade.id, valorEmpenhado, valorLiquidado, valorPago, mes, tipoRegistro, "
camposBalDespesa += "empenho.natureza.id, despesa.natureza.id, despesa.organograma(id, configuracao.id), ";
camposBalDespesa += "naturezaNivel1.id, naturezaNivel2.id, naturezaNivel3.id, naturezaNivel4.id, naturezaNivel5.id, naturezaNivel6.id, naturezaNivel7.id, naturezaNivel8.id, naturezaNivel9.id, naturezaNivel10.id"

criteriosBalDespesa = "exercicio.ano = $p_exercicio";

for(ent in listaEntidades) {

  for(mes in p_periodo_inicial..p_periodo_final){

    criteriosBalDespesaEntidadeMes = criteriosBalDespesa.concat(" and entidade.id = $ent and mes = $mes");

    movimentacaoDespesa = fonteMovimentacaoDespesa.busca(campos: camposBalDespesa,
                                                         criterio: criteriosBalDespesaEntidadeMes)

    for(bDespesa in movimentacaoDespesa) {

      nivelDespesa = mapNaturezasDespesa[bDespesa.despesa.natureza.id]?.nivel;
      nivelEmpenho = mapNaturezasDespesa[bDespesa.empenho.natureza.id]?.nivel;

      valorEmpenhado = bDespesa.valorEmpenhado?:0.0;
      valorLiquidado = bDespesa.valorLiquidado?:0.0;
      valorPago = bDespesa.valorPago?:0.0;
      auxConfiguracaoOrganograma = bDespesa.despesa.organograma.configuracao.id;

      if(mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.nivel == nivelEmpenho){
        numNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.numero;
        descNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.descricao;
        nivelnaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.nivel;
      }else{
        if(mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.nivel == nivelEmpenho){
          numNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.numero;
          descNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.descricao;
          nivelnaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.nivel;
        }else{
          if(mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.nivel == nivelEmpenho){
            numNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.numero;
            descNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.descricao;
            nivelnaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.nivel;
          }else{
            if(mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.nivel == nivelEmpenho){
              numNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.numero;
              descNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.descricao;
              nivelnaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.nivel;
            }else{
              if(mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.nivel == nivelEmpenho){
                numNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.numero;
                descNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.descricao;
                nivelnaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.nivel;
              }else{
                if(mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.nivel == nivelEmpenho){
                  numNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.numero;
                  descNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.descricao;
                  nivelnaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.nivel;
                }else{
                  if(mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.nivel == nivelEmpenho){
                    numNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.numero;
                    descNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.descricao;
                    nivelnaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.nivel;
                  }else{
                    if(mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.nivel == nivelEmpenho){
                      numNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.numero;
                      descNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.descricao;
                      nivelnaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.nivel;
                    }else{
                      if(mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.nivel == nivelEmpenho){
                        numNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.numero;
                        descNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.descricao;
                        nivelnaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.nivel;
                        // continuar();
                        continue;
                      }else{
                        if(mapNaturezasDespesa[bDespesa.naturezaNivel1.id]?.nivel == nivelEmpenho){
                          numNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel1.id]?.numero;
                          descNaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel1.id]?.descricao;
                          nivelnaturezaDespesa = mapNaturezasDespesa[bDespesa.naturezaNivel1.id]?.nivel;
                        }}}}}}}}}

        grupo = [
          numNaturezaDespesa: numNaturezaDespesa,
          descNaturezaDespesa: descNaturezaDespesa,
          nivelnaturezaDespesa: nivelnaturezaDespesa
        ];

        if(mapaBalanceteDespesa[grupo]) {
          mapaBalanceteDespesa[grupo] = [
            valorEmpenhado: mapaBalanceteDespesa[grupo].valorEmpenhado + valorEmpenhado,
            valorLiquidado: mapaBalanceteDespesa[grupo].valorLiquidado + valorLiquidado,
            valorPago: mapaBalanceteDespesa[grupo].valorPago + valorPago,
            tipoNatureza: "A"
          ];
        }else{
          mapaBalanceteDespesa[grupo] = [
            valorEmpenhado: valorEmpenhado,
            valorLiquidado: valorLiquidado,
            valorPago: valorPago,
            tipoNatureza: "A"
          ];
        }

        for(i in 1..(nivelnaturezaDespesa - 1)) {

          switch(i){
            case 1:
              nivelNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel1.id]?.nivel;
              numNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel1.id]?.numero?:null;;
              descNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel1.id]?.descricao;
              if(numNaturezaDespesaAtual == null){ continue }
            break;
            case 2:
              nivelNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.nivel;
              numNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.numero?:null;
              descNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.descricao;
              if(numNaturezaDespesaAtual == null || mapNaturezasDespesa[bDespesa.naturezaNivel2.id]?.tipo == 'ANALITICO'){ continue };
            break;
            case 3:
              nivelNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.nivel;
              numNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.numero?:null;
              descNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.descricao;
              if(numNaturezaDespesaAtual == null || mapNaturezasDespesa[bDespesa.naturezaNivel3.id]?.tipo == 'ANALITICO'){ continue };
            break;
            case 4:
              nivelNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.nivel;
              numNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.numero?:null;
              descNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.descricao;
              if(numNaturezaDespesaAtual == null || mapNaturezasDespesa[bDespesa.naturezaNivel4.id]?.tipo == 'ANALITICO'){ continue };
            break;
            case 5:
              nivelNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.nivel;
              numNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.numero?:null;
              descNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.descricao;
              if(numNaturezaDespesaAtual == null || mapNaturezasDespesa[bDespesa.naturezaNivel5.id]?.tipo == 'ANALITICO'){ continue };
            break;
            case 6:
              nivelNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.nivel;
              numNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.numero?:null;
              descNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.descricao;
              if(numNaturezaDespesaAtual == null || mapNaturezasDespesa[bDespesa.naturezaNivel6.id]?.tipo == 'ANALITICO'){ continue };
            break;
            case 7:
              nivelNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.nivel;
              numNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.numero?:null;
              descNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.descricao;
              if(numNaturezaDespesaAtual == null || mapNaturezasDespesa[bDespesa.naturezaNivel7.id]?.tipo == 'ANALITICO'){ continue };
            break;
            case 8:
              nivelNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.nivel;
              numNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.numero?:null;
              descNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.descricao;
              if(numNaturezaDespesaAtual == null || mapNaturezasDespesa[bDespesa.naturezaNivel8.id]?.tipo == 'ANALITICO'){ continue };
            break;
            case 9:
              nivelNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.nivel;
              numNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.numero?:null;
              descNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.descricao;
              if(numNaturezaDespesaAtual == null || mapNaturezasDespesa[bDespesa.naturezaNivel9.id]?.tipo == 'ANALITICO'){ continue };
            break;
            case 10:
              nivelNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.nivel;
              numNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.numero?:null;
              descNaturezaDespesaAtual = mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.descricao;
              if(numNaturezaDespesaAtual == null || mapNaturezasDespesa[bDespesa.naturezaNivel10.id]?.tipo == 'ANALITICO'){ continue }
            break;
          }

          if(nivelNaturezaDespesaAtual != i) { continue } // isso if existe porque pode acontecer que na movimentação sintetica o nivel de uma para outra pode dar um saldo, exemplo : pular do nivel 5 para o 3.

          grupo = [
            numNaturezaDespesa: numNaturezaDespesaAtual,
            descNaturezaDespesa: descNaturezaDespesaAtual,
            nivelnaturezaDespesa: nivelNaturezaDespesaAtual
          ];

          if(mapaBalanceteDespesa[grupo]) {
            mapaBalanceteDespesa[grupo] = [
              valorEmpenhado: mapaBalanceteDespesa[grupo].valorEmpenhado + valorEmpenhado,
              valorLiquidado: mapaBalanceteDespesa[grupo].valorLiquidado + valorLiquidado,
              valorPago: mapaBalanceteDespesa[grupo].valorPago + valorPago,
              tipoNatureza: "S"
            ];
          }else{
            mapaBalanceteDespesa[grupo] = [
              valorEmpenhado: valorEmpenhado,
              valorLiquidado: valorLiquidado,
              valorPago: valorPago,
              tipoNatureza: "S"
            ];
          }

        }

      }

    }

  }

}


auxOrgan = "";
auxUnid = "";

niveisOrganogramas = Dados.contabilidade.v1.niveisOrganogramas
camposNiveisOrganogramas = "configuracao.id,nivel,digitos"
criterioNiveisOrganogramas = "nivel in (1,2)"

if(auxConfiguracaoOrganograma != ""){
  criterioNiveisOrganogramas += " and configuracao.id = $auxConfiguracaoOrganograma";
}

niveisOrganogramas = niveisOrganogramas.busca(campos: camposNiveisOrganogramas,
                                              criterio: criterioNiveisOrganogramas,
                                              ordenacao: "nivel asc");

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

mapaBalanceteDespesa.each{ k, v ->

  switch(p_liquidada) {
    case "E": valorRelatorio = v.valorEmpenhado; break;
    case "L": valorRelatorio = v.valorLiquidado; break;
    case "P": valorRelatorio = v.valorPago; break;
  }

  if(valorRelatorio != 0){
    if((p_intra == false || (p_intra == true && k.numNaturezaDespesa.subTexto(2,2) != '91')) && k.nivelnaturezaDespesa <= p_nivel_natureza) {
      obj = [
        numNatureza: utilitarios.formatarCampo(mascaraNaturezaDespesa,k.numNaturezaDespesa),
        descNatureza: k.descNaturezaDespesa,
        nivel: k.nivelnaturezaDespesa,
        nivelDespesa: k.nivelDespesa,
        tipoNatureza: v.tipoNatureza,
        valorRelatorio: valorRelatorio,
        mesInicio: "" + p_periodo_inicial,
        mesFim: "" + p_periodo_final,
        listaAssinaturas: listaAssinaturas,
        siaficIdentificacao: siaficIdentificacao
      ]
      fonte.inserirLinha(obj);
    }
  }

}

retornar fonte;