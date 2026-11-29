
def utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def configuracao = importar "ctb.efd.reinf.configuracao";

def siaficIdentificacao = utilitarios.siaficIdentificacao();


def getInfoEnviosReinf = { type = "", layout = "", dadosEnvioCtb = [], dadosEnviadosEfd = [], mesCompetencia = "" ->

  for(dado in dadosEnvioCtb){

    //* @CON-95893: Validação para os modelos R-2010 e R-2055, para gerar somente os comprovantes da competência selecionada.
    mesVigencia = Integer.valueOf(dado.vigencia.substring(5,7));
    if(mesCompetencia != mesVigencia){ continue };

    conteudo = dadosEnviadosEfd.findAll{ it -> it.vigencia == dado.vigencia && 
                                               it.idNegocio == dado.idNegocio && 
                                               it.idNegocioComplementar == dado.idNegocioComplementar }?:[];

    if(conteudo.isEmpty()) {

      switch(type) {
        case "LIQUIDACAO":
          data = (dado.conteudo?.vigencia?:"0000-00-00").take(10);
          credor = dado.conteudo?.dscDominio?:"";
          comprovantes = dado.conteudo?.comprovantes?:[];

          switch(layout) {
            case "RETENCAO_CONTRIBUICAO_PREVIDENCIARIA_ITENS":
              valorBruto = dado.conteudo?.comprovantes[0]?.vlrBruto?:0;
              valorRetencao = dado.conteudo?.infoServTom?.ideEstabObra?.idePrestServ?.nfs[0]?.infoTpServ[0]?.vlrRetencao?:0;
              existeRetencao = dado.conteudo?.infoServTom?.ideEstabObra?.idePrestServ?.nfs[0]?.infoTpServ[0]?.vlrRetencao?"S":"N";
            break;
            case "AQUISICAO_PRODUCAO_RURAL_ITENS":
              valorBruto = dado.conteudo?.infoAquisProd?.ideEstabAdquir?.ideProdutor?.detAquis?.vlrBruto?:0;
              valorRetencao = dado.conteudo?.infoAquisProd?.ideEstabAdquir?.ideProdutor?.detAquis?.vlrCPDescPR?:0;
              existeRetencao = dado.conteudo?.infoAquisProd?.ideEstabAdquir?.ideProdutor?.detAquis?.vlrCPDescPR?"S":"N";
            break;
          }

          validacao = "A(s) liquidação(ões) abaixo listada(s), não foi(ram) enviadas para o eSocial Cloud.";
          solucao = "Para o envio da liquidação para o eSocial, verifique se o comprovante possui retenção informada, ou edite e salve o cadastro da liquidação ou do comprovante.";

          if(comprovantes.isEmpty()) {

            key = [ tipo: type,
                    layout: layout,
                    idNegocio: dado.idNegocio ]

            if(!mapDados[key]) {
              mapDados[key] = [ validacao: validacao,
                                solucao: solucao,
                                numero: dado.conteudo.codigoFormatado.toInteger(),
                                data: "${data.substring(8, 10)}/${data.substring(5, 7)}/${data.substring(0, 4)}",
                                credor: credor,
                                valorBruto: Numeros.arredonda(valorBruto, 2),
                                valorRetencao: Numeros.arredonda(valorRetencao, 2),
                                existeRetencao: existeRetencao,
                                numeroComprovante: "Sem comprovante" ]
            }

          }else{

            for(it in comprovantes) {
              numeroComprovante = it.numero?:"Sem comprovante";
              numeroComprovante = (numeroComprovante[numeroComprovante.size() -1] == "." ? numeroComprovante.substring(0, (numeroComprovante.length() -1) ) : numeroComprovante).replace("Nota fiscal ","");

              key = [ tipo: type,
                      layout: layout,
                      idNegocio: "${dado.idNegocio}-${numeroComprovante}" ]

              if(!mapDados[key]) {
                mapDados[key] = [ validacao: validacao,
                                  solucao: solucao,
                                  numero: dado.conteudo.codigoFormatado.toInteger(),
                                  data: "${data.substring(8, 10)}/${data.substring(5, 7)}/${data.substring(0, 4)}",
                                  credor: credor,
                                  valorBruto: Numeros.arredonda(valorBruto, 2),
                                  valorRetencao: Numeros.arredonda(valorRetencao, 2),
                                  existeRetencao: existeRetencao,
                                  numeroComprovante: numeroComprovante ]
              }
            }

          }
        break;
        case "PAGAMENTO":
          data = (dado.conteudo?.vigencia?:dado.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.dtFG?:"0000-00-00").take(10);
          credor = dado.conteudo?.dscDominio?:dado.conteudo?.ideEstab?.ideBenef?.nmBenef?:"";
          numeroComprovante = dado.conteudo?.ideEstab?.ideBenef?.idePgto?.observ?:"";
          numeroComprovante = (numeroComprovante == "" ? "Sem comprovante" : (numeroComprovante.size() > 0 ? (numeroComprovante[numeroComprovante.size() -1] == "." ? numeroComprovante.substring(0, (numeroComprovante.length() -1) ) : numeroComprovante).replace("Nota fiscal ","") : "") );

          switch(layout) {
            case "PAGAMENTO_CREDITO_PESSOA_FISICA_ITENS":
              valorBruto = dado.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.vlrRendBruto?:0;
              valorRetencao = dado.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.vlrIR?:0;
              existeRetencao = dado.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.vlrIR?"S":"N";
            break;
            case "PAGAMENTO_CREDITO_PESSOA_JURIDICA_ITENS":
              valorBruto = dado.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.vlrBruto?:0;
              valorRetencao = dado.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.retencoes?.vlrIR?:0;
              existeRetencao = dado.conteudo?.ideEstab?.ideBenef?.idePgto?.infoPgto?.retencoes?.vlrIR?"S":"N";
            break;
            case "RECURSOS_ASSOCIACAO_DESPORTIVA_PAGAMENTO_ITENS":
              valorBruto = dado.conteudo?.ideContri?.ideEstab?.recursosRep?.infoRecurso?.vlrBruto?:0;
              valorRetencao = dado.conteudo?.ideContri?.ideEstab?.recursosRep?.infoRecurso?.vlrRetApur?:0;
              existeRetencao = dado.conteudo?.ideContri?.ideEstab?.recursosRep?.infoRecurso?.vlrRetApur?"S":"N";
            break;
          }

          validacao = "O(s) pagamento(s) abaixo listado(s), não foi(ram) enviados para o eSocial Cloud.";
          solucao = "Para o envio do pagamento para o eSocial, basta editar e salvar o cadastro do empenho ou pagamento.";

          key = [ tipo: type,
                  layout: layout,
                  idNegocio: dado.idNegocio ]

          if(!mapDados[key]){
            mapDados[key] = [ validacao: validacao,
                              solucao: solucao,
                              numero: dado.conteudo.codigoFormatado.toInteger(),
                              data: "${data.substring(8, 10)}/${data.substring(5, 7)}/${data.substring(0, 4)}",
                              credor: credor,
                              valorBruto: Numeros.arredonda(valorBruto, 2),
                              valorRetencao: Numeros.arredonda(valorRetencao, 2),
                              existeRetencao: existeRetencao,
                              numeroComprovante: numeroComprovante ]
          }
        break;
      }

    }

  }

}


esquema = [ validacao: Esquema.caracter,
            solucao: Esquema.caracter,
            tipo: Esquema.caracter,
            numero: Esquema.caracter,
            data: Esquema.caracter,
            credor: Esquema.caracter,
            valorBruto: Esquema.numero,
            valorRetencao: Esquema.numero,
            existeRetencao: Esquema.caracter,
            numeroComprovante: Esquema.caracter,
            listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ]),
            siaficIdentificacao: Esquema.caracter ];

fonte = Dados.dinamico.v2.novo(esquema);


p_entidadeId  = parametros.p_entidadeId?.valor?:null;
p_competencia = parametros.p_competencia?.valor?:null;
p_evento      = parametros.p_evento?.selecionado?.valor?:null;
p_assinatura  = parametros.p_assinatura?.selecionado?.valor?:null;

parametros.put("isRetornoObjeto", true);
parametros.put("identificadores", ["valor": ""]);


mapDados = [:];
dadosEnvioCP = [];
dadosEnvioPR = [];
dadosEnvioAD = [];
dadosEnvioPF = [];
dadosEnvioPJ = [];
listPagamentos = [];
listLiquidacoes = [];
dadosEnviadosEFD = [];
listaAssinaturas = [];

listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: p_assinatura, entidade: p_entidadeId);

dtInicial = Datas.data(p_competencia.year, p_competencia.month.value, 1).formatar('yyyy-MM-dd');
dtFinal = utilitarios.ultimoDiaMes(p_competencia.month.value, p_competencia.year).formatar('yyyy-MM-dd');

criterioDados = "entidade.id = ${p_entidadeId} and exercicio.ano = ${p_competencia.year} and (data >= $dtInicial and data <= $dtFinal)"


if(p_evento in ["RP","AB"]){

//   fonteDados = Dados.contabilidade.v1.liquidacoesEmpenhos;
//   def listLiquidacoes = fonteDados.busca(campos: "id", criterio: criterioDados).collect{ it.id };
  def listLiquidacoes = Dados.contabilidade.v1.comprovantesLiquidacoes.busca(
    campos: "liquidacao.id",
    criterio: "comprovanteVinculo.comprovante.data >= $dtInicial and comprovanteVinculo.comprovante.data <= $dtFinal and liquidacao.entidade.id = ${p_entidadeId} and liquidacao.exercicio.ano = ${p_competencia.year}" 
  ).collect{it.liquidacao.id}.toSet()

  if(!listLiquidacoes.isEmpty()) {

    def arq = Arquivo.novo('file.txt','txt');
    def conteudo = JSON.escrever(["content": [["type": "LIQUIDACAO", "records": listLiquidacoes]]]);
    arq.escrever(conteudo);
    parametros.identificadores.put("valor",arq);


    // R-2010 - [EFD-Reinf] - Tomador de Serviços Itens (ctb.efd.reinf.tom.servico.itens)
    parametros.put("layout", ["selecionado": ["valor": "RETENCAO_CONTRIBUICAO_PREVIDENCIARIA_ITENS"]]);
    configuracao.integracao(parametros);
    (dadosEnvioCP, dadosExclusao) = parametros.integracao.executar(parametros);
    dadosEnviadosEFD = parametros.controleEnvioMensal(p_entidadeId, parametros.layout.selecionado.valor, p_competencia.month.value, p_competencia.year);

    if(!dadosEnvioCP.isEmpty()) {
      getInfoEnviosReinf("LIQUIDACAO", parametros.layout.selecionado.valor, dadosEnvioCP, dadosEnviadosEFD, p_competencia.month.value);
    }


    // R-2055 - [EFD-Reinf] - Produtor Rural Itens (ctb.efd.reinf.prod.rural.itens)
    parametros.put("layout", ["selecionado": ["valor": "AQUISICAO_PRODUCAO_RURAL_ITENS"]]);
    configuracao.integracao(parametros);
    (dadosEnvioPR, dadosExclusao) = parametros.integracao.executar(parametros);
    dadosEnviadosEFD = parametros.controleEnvioMensal(p_entidadeId, parametros.layout.selecionado.valor, p_competencia.month.value, p_competencia.year);

    if(!dadosEnvioPR.isEmpty()) {
      getInfoEnviosReinf("LIQUIDACAO", parametros.layout.selecionado.valor, dadosEnvioPR, dadosEnviadosEFD, p_competencia.month.value);
    }

  }

  if(dadosEnvioCP.isEmpty() && dadosEnvioPR.isEmpty()) {

    key = [ tipo: "LIQUIDACAOSUCESSO",
            layout: "LIQUIDACAOSUCESSO",
            idNegocio: 0 ]

    mapDados[key] = [ validacao: "Não existem liquidações a serem enviadas para o eSocial Cloud para a competência informada.",
                      solucao: "",
                      numero: 0,
                      data: Datas.hoje().format("dd/MM/yyyy"),
                      credor: "",
                      valorBruto: 0,
                      valorRetencao: 0,
                      existeRetencao: "N",
                      numeroComprovante: "Sem comprovante" ]
  }

  if(!mapDados.findAll{ it -> it.key.tipo == "LIQUIDACAO" } && (!dadosEnvioCP.isEmpty() || !dadosEnvioPR.isEmpty())) {

    key = [ tipo: "LIQUIDACAOSUCESSO",
            layout: "LIQUIDACAOSUCESSO",
            idNegocio: 0 ]

    mapDados[key] = [ validacao: "Todas as liquidações da competência informada, foram enviadas para o eSocial Cloud.",
                      solucao: "",
                      numero: 0,
                      data: Datas.hoje().format("dd/MM/yyyy"),
                      credor: "",
                      valorBruto: 0,
                      valorRetencao: 0,
                      existeRetencao: "N",
                      numeroComprovante: "Sem comprovante" ]
  }

}


if(p_evento in ["RF","AB"]){

  fonteDados = Dados.contabilidade.v1.pagamentosEmpenhos;
  def listPagamentos = fonteDados.busca(campos: "id", criterio: criterioDados).collect{ it.id };

  if(!listPagamentos.isEmpty()) {

    def arq = Arquivo.novo('file.txt','txt');

    for(pag in listPagamentos.collate(100)){

      def conteudo = JSON.escrever(["content": [["type": "PAGAMENTO","records": pag]]]);
      arq.escrever(conteudo);
      parametros.identificadores.put("valor",arq);
  
  
      // R-2040 - [EFD-Reinf] - Associação Desportiva Itens - Pagamentos (ctb.efd.reinf.assoc.desportiva.itens.pag)
      parametros.put("layout", ["selecionado": ["valor": "RECURSOS_ASSOCIACAO_DESPORTIVA_PAGAMENTO_ITENS"]]);
      configuracao.integracao(parametros);
      (dadosEnvioAD, dadosExclusao) = parametros.integracao.executar(parametros);
      dadosEnviadosEFD = parametros.controleEnvioMensal(p_entidadeId, parametros.layout.selecionado.valor, p_competencia.month.value, p_competencia.year);
  
      if(!dadosEnvioAD.isEmpty()) {
        getInfoEnviosReinf("PAGAMENTO", parametros.layout.selecionado.valor, dadosEnvioAD, dadosEnviadosEFD, p_competencia.month.value);
      }
  
  
      // R-4010 - [EFD-Reinf] - Pagamentos/créditos a Beneficiário Pessoa Física Itens (ctb.efd.reinf.pag.cred.pes.fisica.itens)
      parametros.put("layout", ["selecionado": ["valor": "PAGAMENTO_CREDITO_PESSOA_FISICA_ITENS"]]);
      configuracao.integracao(parametros);
      (dadosEnvioPF, dadosExclusao) = parametros.integracao.executar(parametros);
      dadosEnviadosEFD = parametros.controleEnvioMensal(p_entidadeId, parametros.layout.selecionado.valor, p_competencia.month.value, p_competencia.year);
  
      if(!dadosEnvioPF.isEmpty()) {
        getInfoEnviosReinf("PAGAMENTO", parametros.layout.selecionado.valor, dadosEnvioPF, dadosEnviadosEFD, p_competencia.month.value);
      }
  
  
      // R-4020 - [EFD-Reinf] - Pagamentos/créditos a Beneficiário Pessoa Jurídica Itens (ctb.efd.reinf.pag.cred.pes.juridica.itens)
      parametros.put("layout", ["selecionado": ["valor": "PAGAMENTO_CREDITO_PESSOA_JURIDICA_ITENS"]]);
      configuracao.integracao(parametros);
      (dadosEnvioPJ, dadosExclusao) = parametros.integracao.executar(parametros);
      dadosEnviadosEFD = parametros.controleEnvioMensal(p_entidadeId, parametros.layout.selecionado.valor, p_competencia.month.value, p_competencia.year);
  
      if(!dadosEnvioPJ.isEmpty()) {
        getInfoEnviosReinf("PAGAMENTO", parametros.layout.selecionado.valor, dadosEnvioPJ, dadosEnviadosEFD, p_competencia.month.value);
      }

    }

  }


  if(dadosEnvioAD.isEmpty() && dadosEnvioPF.isEmpty() && dadosEnvioPJ.isEmpty()) {

    key = [ tipo: "PAGAMENTOSUCESSO",
            layout: "PAGAMENTOSUCESSO",
            idNegocio: 0 ]

    mapDados[key] = [ validacao: "Não existem pagamentos a serem enviados para o eSocial Cloud para a competência informada.",
                      solucao: "",
                      numero: 0,
                      data: Datas.hoje().format("dd/MM/yyyy"),
                      credor: "",
                      valorBruto: 0,
                      valorRetencao: 0,
                      existeRetencao: "N",
                      numeroComprovante: "Sem comprovante" ]
  }

  if(!mapDados.findAll{ it -> it.key.tipo == "PAGAMENTO" } && (!dadosEnvioAD.isEmpty() || !dadosEnvioPF.isEmpty() || !dadosEnvioPJ.isEmpty())) {

    key = [ tipo: "PAGAMENTOSUCESSO",
            layout: "PAGAMENTOSUCESSO",
            idNegocio: 0 ]

    mapDados[key] = [ validacao: "Todos os pagamentos da competência informada, foram enviados para o eSocial Cloud.",
                      solucao: "",
                      numero: 0,
                      data: Datas.hoje().format("dd/MM/yyyy"),
                      credor: "",
                      valorBruto: 0,
                      valorRetencao: 0,
                      existeRetencao: "N",
                      numeroComprovante: "Sem comprovante" ]
  }

}


for(it in mapDados.sort{ a, b -> a.key.tipo <=> b.key.tipo ?:
                                 a.key.layout <=> b.key.layout ?:
                                 a.value.numero <=> b.value.numero }){

  fonte.inserirLinha([ validacao: it.value.validacao,
                       solucao: it.value.solucao,
                       tipo: it.key.tipo,
                       numero: it.value.numero,
                       credor: it.value.credor,
                       data: it.value.data,
                       valorBruto: it.value.valorBruto,
                       valorRetencao: it.value.valorRetencao,
                       existeRetencao: it.value.existeRetencao,
                       numeroComprovante: it.value.numeroComprovante,
                       listaAssinaturas: listaAssinaturas,
                       siaficIdentificacao: siaficIdentificacao ]);
}



retornar fonte;
