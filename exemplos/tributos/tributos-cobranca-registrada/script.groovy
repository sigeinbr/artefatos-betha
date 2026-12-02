/*********************************************NOTA IMPORTANTE****************************************************/
/*    Este script é um exemplo de interação entre a emissão da guia e o envio de números de baixas para         */
/*    bancos, seja este envio via webservice ou arquivo. O exemplo a seguir não carece de alterações, pois      */
/*    ele visa buscar os dados do boleto que está sendo emitido,INDEPENDENTE do layout do convênio, porém       */
/*    caso haja necessidade de alteração, o mesmo deve ser copiado e criado outro.                              */
/*                                                                                                              */
/*    # A EXECUÇÃO DESTE SCRIPT É FEITA AUTOMATICAMENTE APÓS A EMISSÃO DO BOLETO, ENVIANDO SOMENTE PARA QUEM    */
/*      UTILIZA COBRANÇA REGISTRADA.                                                                            */
/*    # PARA ENVIO DE FORMA GERAL DEVE SER CRIADO UM AGENDAMENTO PARA EXECUÇÃO.                                 */
/*    # O AGENDAMENTO É OBRIGATÓRIO PARA ENVIO DE NUMEROS DE BAIXAS ORIUNDO DOS SISTEMAS FLY.                   */
/****************************************************************************************************************/

enumerador = importar 'enumerador';

// Os dados manipulados aqui neste script são enviados ao componente com o identificador "cobranca_filtros".
// Neste componente, é definido o layout utilizado para enviar os dados ao banco que fará o registro.

cobranca = importar 'cobranca_filtros'; 
// O componente padrão "[Tributos] Cobrança Registrada - Filtros" é apenas um exemplo, portanto deve ser copiado 
// para um novo componente, no qual deve ser informado OBRIGATORIAMENTE o identificador "cobranca_filtros", 
// para ocorra a importação do mesmo pela expressão acima.

protocolo = parametros.protocolo.valor;
tipoGuia = parametros.tipoGuia?.selecionado.toString();
idConvenio = parametros.convenio?.selecionado;

FonteTributos = Dados.tributos.v2;

criterios = [
  // "boletoRegistrado = false"  // Critério utilizado para quem não possui ou não trabalha com o serviço de alteração de número de baixa. 
];

se (protocolo) {
  criterios << "protocoloEmissao = '${protocolo}'";
} senao {
  dtValidade = Datas.formatar(Datas.hoje(), 'yyyy-MM-dd');
  criterios << "dtValidade >= '${dtValidade}'";
}

entidade = Dados.suite.licenciamento.v1.entidades.busca(criterio: "id = $contextoExecucao.idEntidade", primeiro: true);

convenio = FonteTributos.convenios.busca(criterio: "id = ${idConvenio}", primeiro: true);

se (!convenio?.id) {
  suspender "Convênio com id ${idConvenio} não localizado!";
}

se (!convenio.usaValidadeNroBaixa || enumerador.converter(convenio.usaValidadeNroBaixa)?.valor != 'SIM') {
  suspender "Convênio ${convenio.descricao} não utiliza cobrança registrada!";
}

guiasParaRegistrar = [];

se (tipoGuia == 'NORMAL') {
  imprimir 'Critério: ' + criterios.join(' and ');
  guias = FonteTributos.guiasEmitidas.busca(criterio: criterios.join(' and '));

  percorrer (guias) { guia ->
    
    se(guia.contribuinte.cpfCnpj != '') {  
    guiasParaRegistrar << [
      nroBaixa: guia.numeroBaixa,
      nossoNumero: guia.nossoNumero,
      dtVencimento: guia.dataVcto,
      dtEmissao: Datas.hoje(),
      valor: guia.valorTotal + 0.00,
      valorJuros: guia.valorJuro  + 0.00,
      valorMulta: guia.valorMulta + 0.00,
      valorCorrecao: guia.valorCorrecao + 0.00, 
      valorDesconto: guia.valorBeneficio + guia.valorRemidoCorrecao + guia.valorRemidoJuro + guia.valorRemidoMulta + 
        guia.valorDesconto + guia.valorDescontoCorrecao + guia.valorDescontoJuros + guia.valorDescontoMulta + 0.00,
      registrado: guia.boletoRegistrado,
      pagador: [
        nome: guia.contribuinte.nome,
        cpf: guia.contribuinte.cpfCnpj,
        nomeFantasia: guia.contribuinte.nomeFantasia,
        logradouro: guia.contribuinte.endereco?.logradouro?.nome,
        bairro: guia.contribuinte.endereco?.bairro?.nome,
        cidade: guia.contribuinte.endereco?.municipio?.nome,
        uf: guia.contribuinte.endereco?.municipio?.estado?.uf,
        cep: guia.contribuinte.endereco?.cep
      ],
      dadosAdicionais: guia
    ]
  }
 } 
}

se (tipoGuia == 'UNIFICADA') {
  imprimir 'Critério: ' + criterios.join(' and ');
  guias = FonteTributos.guiasUnificadas.busca(criterio: criterios.join(' and '), ordenacao: 'nroBaixa desc');

  percorrer (guias) { guia ->
    se(guia.contribuinte.cpfCnpj != ''){  
    guiasParaRegistrar << [
      nroBaixa: guia.nroBaixa,
      nossoNumero: guia.nroBaixa,
      dtVencimento: guia.dtVencimento,
      dtEmissao: guia.dtEmissao,
      valor: guia.vlTotalGuiaUnificada + 0.00,
      pagador: [
        nome: guia.contribuinte.nome,
        cpf: guia.contribuinte.cpfCnpj,
        nomeFantasia: guia.contribuinte.nomeFantasia,
        logradouro: guia.contribuinte.endereco?.logradouro?.nome,
        bairro: guia.contribuinte.endereco?.bairro?.nome,
        cidade: guia.contribuinte.endereco?.municipio?.nome,
        uf: guia.contribuinte.endereco?.municipio?.estado?.uf,
        cep: guia.contribuinte.endereco?.cep
      ],
      dadosAdicionais: guia
    ]
  }
 } 
}

se (tipoGuia == 'INTEGRACAO_FLY') {
  guiasAbertasSistemasBetha = FonteTributos.numerosBaixa.sistemasBetha.busca();
  
  percorrer (guiasAbertasSistemasBetha) { numeroBaixa ->
   se(numeroBaixa.debito.contribuinte.cpfCnpj != ''){
    guiasParaRegistrar << [
      nroBaixa: numeroBaixa.id,
      nossoNumero: numeroBaixa.id,
      dtVencimento: numeroBaixa.debito.dtVencimento,
      dtEmissao: Datas.hoje(),
      valor: numeroBaixa.debito.vlTotalParcelaSemAcrescimos + 0.00,
      origemSistema: numeroBaixa.sistemaOrigem,
      pagador: [
        nome: numeroBaixa.debito.contribuinte.nome,
        cpf: numeroBaixa.debito.contribuinte.cpfCnpj,
        nomeFantasia: numeroBaixa.debito.contribuinte.nomeFantasia,
        logradouro: numeroBaixa.debito.contribuinte.endereco?.logradouro?.nome,
        bairro: numeroBaixa.debito.contribuinte.endereco?.bairro?.nome,
        cidade: numeroBaixa.debito.contribuinte.endereco?.municipio?.nome,
        uf: numeroBaixa.debito.contribuinte.endereco?.municipio?.estado?.uf,
        cep: numeroBaixa.debito.contribuinte.endereco?.cep
      ],
      dadosAdicionais: numeroBaixa.debito
    ]
   }
  }
}

imprimir "Registrando guias do convenio ${convenio.nroConvenio}";
imprimir "Guias para registrar: " + guiasParaRegistrar.size();

cobranca.registrar(guiasParaRegistrar, convenio, entidade, usuario.id);
