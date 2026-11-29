// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// importando um componente responsável pela geracao dos dados da DIRF
componenteDadosDirf = importar "betha.contabil.dirf.consultadados_2022"


//DEFININDO A ESTRUTURA DA FONTE DINAMICA, ESSES CAMPOS IRÃO COMPOR AS FIELDS DO JRXML
esquema = [ entidadeID: Esquema.caracter,
           idCredor: Esquema.caracter,
           nomeCredor: Esquema.caracter,
           nomeEntidade: Esquema.caracter,
           cnpjEntidade: Esquema.caracter,
           numeroCpfCnpj: Esquema.caracter,
           ehCNPJ: Esquema.caracter,
           tipoRendimento: Esquema.caracter,
           mesPagamento: Esquema.caracter,
           valorPago: Esquema.numero,
           valorPago1: Esquema.numero,
           valorPago2: Esquema.numero,
           valorPago3: Esquema.numero,
           valorPago4: Esquema.numero,
           valorPago5: Esquema.numero,
           valorPago6: Esquema.numero,
           valorPago7: Esquema.numero,
           valorPago8: Esquema.numero,
           valorPago9: Esquema.numero,
           valorPago10: Esquema.numero,
           valorPago11: Esquema.numero,
           valorPago12: Esquema.numero,
           valorDeducao: Esquema.numero,
           valorDeducao1: Esquema.numero,
           valorDeducao2: Esquema.numero,
           valorDeducao3: Esquema.numero,
           valorDeducao4: Esquema.numero,
           valorDeducao5: Esquema.numero,
           valorDeducao6: Esquema.numero,
           valorDeducao7: Esquema.numero,
           valorDeducao8: Esquema.numero,
           valorDeducao9: Esquema.numero,
           valorDeducao10: Esquema.numero,
           valorDeducao11: Esquema.numero,
           valorDeducao12: Esquema.numero,
           valorIRRF: Esquema.numero,
           valorIRRF1: Esquema.numero,
           valorIRRF2: Esquema.numero,
           valorIRRF3: Esquema.numero,
           valorIRRF4: Esquema.numero,
           valorIRRF5: Esquema.numero,
           valorIRRF6: Esquema.numero,
           valorIRRF7: Esquema.numero,
           valorIRRF8: Esquema.numero,
           valorIRRF9: Esquema.numero,
           valorIRRF10: Esquema.numero,
           valorIRRF11: Esquema.numero,
           valorIRRF12: Esquema.numero,
           listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                             cpf: Esquema.caracter,
                                             funcao: Esquema.caracter,
                                             complemento: Esquema.caracter ]) ];

fonte = Dados.dinamico.v2.novo(esquema);

//parametros
exercicio = parametros.exercicio.valor;
consolidado = parametros.consolidado.selecionado.valor;
entidade = parametros.entidade.valor?:null;
credor = parametros.credor.valor?:nulo;
retencao = parametros.retencao.valor?:null;
deducao = parametros.deducao.valor?:null;
rendimentoMinimo = parametros.rendimentoMinimo?.valor?:null;
considerarPessoaJuridica = parametros.considerarPessoaJuridica?.selecionado.valor?:null;
comImpostoRetido = parametros.comImpostoRetido.selecionado.valor;
receitaDIRF = parametros.receitaDIRF?.selecionado?.valor?:"0000";

imprimir receitaDIRF
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:null;


/* INICIO DAS ASSINATURAS*/
// chama função utilitária que gera a assintura dos relatórios
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura)
/* FIM DAS ASSINATURAS */

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

if(consolidado == "S" || (consolidado == "N" && entidade == null)){
  entidade = []
  for(idEntidade in Dados.contabilidade.v1.entidades.busca(campos: "id")){ entidade << idEntidade.id }
}

if(mostraLog){ imprimir "entidade: $entidade" }


if(entidade){ entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor(""); }

if(mostraLog){ imprimir "entidade: $entidade" }


if(retencao){
  retencao = ("" + retencao).expressao(~/[\[\]]/).substituirPor("");
  retencaoList = [];
  retencaoList << retencao
}

if(deducao){
  deducao = ("" + deducao).expressao(~/[\[\]]/).substituirPor("");
  deducaoList = [];
  deducaoList << deducao
}

if(credor){
  credor = ("" + credor).expressao(~/[\[\]]/).substituirPor("");
  credorList = [];
  credorList << credor
}

// mapa de paramentros
def params = [exercicio: exercicio,
              entidadeId: entidade,
              impostoRetido: comImpostoRetido,
              retencao: (retencao == null) ? retencao : retencaoList,
              deducao: (deducao == null) ? deducao : deducaoList,
              credor: (credor == null) ? credor : credorList,
              rendimentoMinimo: rendimentoMinimo,
              considerarPessoaJuridica: considerarPessoaJuridica,
              receitaDIRF: receitaDIRF,
              idRetencoes: "",
              estagioRetencao: "",
              credorDescarte: "",
              listaPagamentos: [],
              listaLiquidacoes: [],
              mapaPessoaFisica: [:],
              mapaPessoaJuridica: [:],
              mostraLog : mostraLog 
             ]

if(mostraLog){ imprimir "params FD: " + params }


mapaPagamentos = [:];


dadosDirf = componenteDadosDirf.geracaoDadosDIRF(params)
mapaPagamentos << dadosDirf.mapaPessoaFisica
mapaPagamentos << dadosDirf.mapaPessoaJuridica

mapaPagamentos.each{ chave, resultado ->

if(mostraLog){ imprimir "chave: $chave | resultado: $resultado" }

if(receitaDIRF == "0000"){  
  receitaDirfInsert = (resultado.ehCNPJ == "S") ? "1708 - Remuneração de Serviços Profissionais Prestados por Pessoa Jurídica." : "0588 - Rendimento do Trabalho Sem Vínculo Empregatício."
}else{
  receitaDirfInsert = parametros.receitaDIRF?.selecionado?.descricao
}

imprimir receitaDirfInsert

    fonte.inserirLinha([

      entidadeID: chave.idEntidade,
      nomeEntidade: resultado.nomeEntidade,
      cnpjEntidade: utilitarios.formatacoesUtilitarias("CNPJ", resultado.cnpjEntidade),

      idCredor: chave.idCredor,
      nomeCredor: resultado.nomeCredor,
      numeroCpfCnpj: (resultado.ehCNPJ == "S") ? utilitarios.formatacoesUtilitarias("CNPJ", resultado.numeroCpfCnpj) : utilitarios.formatacoesUtilitarias("CPF", resultado.numeroCpfCnpj),
      ehCNPJ: resultado.ehCNPJ,
      tipoRendimento: receitaDirfInsert,

      valorPago: resultado.totalRendimento * resultado.rendimentoTributavel,
      valorPago1: resultado.valorRendimento1 * resultado.rendimentoTributavel, 
      valorPago2: resultado.valorRendimento2 * resultado.rendimentoTributavel,
      valorPago3: resultado.valorRendimento3 * resultado.rendimentoTributavel,
      valorPago4: resultado.valorRendimento4 * resultado.rendimentoTributavel,
      valorPago5: resultado.valorRendimento5 * resultado.rendimentoTributavel,
      valorPago6: resultado.valorRendimento6 * resultado.rendimentoTributavel,
      valorPago7: resultado.valorRendimento7 * resultado.rendimentoTributavel,
      valorPago8: resultado.valorRendimento8 * resultado.rendimentoTributavel,
      valorPago9: resultado.valorRendimento9 * resultado.rendimentoTributavel,
      valorPago10: resultado.valorRendimento10 * resultado.rendimentoTributavel,
      valorPago11: resultado.valorRendimento11 * resultado.rendimentoTributavel,
      valorPago12: resultado.valorRendimento12 * resultado.rendimentoTributavel,

      // No layout de importação da DIRF, não existe a possibilidade de geração do identificador RTPO junto ao BPJDEC – Beneficiário pessoa jurídica do declarante, mesma regra aplicada na emissão do relatório
      valorDeducao: resultado.totalRTPO, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.totalRTPO,
      valorDeducao1: resultado.valorRTPO1, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO1,
      valorDeducao2: resultado.valorRTPO2, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO2,
      valorDeducao3: resultado.valorRTPO3, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO3,
      valorDeducao4: resultado.valorRTPO4, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO4,
      valorDeducao5: resultado.valorRTPO5, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO5,
      valorDeducao6: resultado.valorRTPO6, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO6,
      valorDeducao7: resultado.valorRTPO7, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO7,
      valorDeducao8: resultado.valorRTPO8, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO8,
      valorDeducao9: resultado.valorRTPO9, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO9,
      valorDeducao10: resultado.valorRTPO10, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO10,
      valorDeducao11: resultado.valorRTPO11, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO11,
      valorDeducao12: resultado.valorRTPO12, //(resultado.ehCNPJ == "S") ? 0.0 : resultado.valorRTPO12,

      valorIRRF: resultado.totalIRRF,
      valorIRRF1: resultado.valorIRRF1,
      valorIRRF2: resultado.valorIRRF2,
      valorIRRF3: resultado.valorIRRF3,
      valorIRRF4: resultado.valorIRRF4,
      valorIRRF5: resultado.valorIRRF5,
      valorIRRF6: resultado.valorIRRF6,
      valorIRRF7: resultado.valorIRRF7,
      valorIRRF8: resultado.valorIRRF8,
      valorIRRF9: resultado.valorIRRF9,
      valorIRRF10: resultado.valorIRRF10,
      valorIRRF11: resultado.valorIRRF11,
      valorIRRF12: resultado.valorIRRF12,

      listaAssinaturas: listaAssinaturas
    ]);

}

retornar fonte;