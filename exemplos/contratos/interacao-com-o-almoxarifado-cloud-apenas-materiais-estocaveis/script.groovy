/*Parâmetros:
Nome: idIntegracao
Descrição: idIntegracao
Tipo do dado: inteiro
Obrigatório: Sim
*/

// Criar o parâmetro com nome "idIntegracao" do tipo inteiro e obrigatório.

id = parametros.idIntegracao.valor;
dadosIntegracaoAlmoxarifado = Dados.contratos.v1.integracoesAlmoxarifadoDados;
resultIntegracaoDados = dadosIntegracaoAlmoxarifado.busca(criterio:"id = " + id, campos: "recebimento.valorTotal, id,idIntegracao,idAlmoxarifadoDestino,contratacao.fornecedor.id,recebimento.dataProvisoria,recebimento.dataDefinitiva,recebimento.solicitacaoFornecimento.organograma.id,recebimento.id,contratacao.origem,contratacao.entidadePA.id,contratacao.numeroProcesso,contratacao.anoProcesso,entidade.id,recebimento.numero,contratacao.objetoContratacao,contratacao.numeroTermo,contratacao.ano,recebimento.solicitacaoFornecimento.numero,recebimento.solicitacaoFornecimento.ano,recebimento.solicitacaoFornecimento.parametroExercicio.exercicio");

dados = [];
for(item in resultIntegracaoDados){
    anoRecebimento = '';
    dataAquisAuxiliar = nulo;

    if(!item.recebimento.dataDefinitiva || Datas.formatar(item.recebimento.dataDefinitiva,'yyyy-MM-dd') != '1800-01-01') {
        dataAquisAuxiliar = Datas.formatar(item.recebimento.dataDefinitiva,'yyyy-MM-dd');
    } else {
        anoRecebimento = '/' + Datas.ano(item.recebimento.dataProvisoria);
        dataAquisAuxiliar = Datas.formatar(item.recebimento.dataProvisoria,'yyyy-MM-dd');
    }

    numeroAnoProcesso = nulo;
    idEntidadeProcAdm = nulo;
    numeroAnoContrato = nulo;
    if(item.contratacao.origem != null && item.contratacao.origem != "SEM_PROCESSO") {
        idEntidadeProcAdm = item.contratacao.entidadePA.id;
        numeroAnoProcesso = item.contratacao.numeroProcesso + '/' + item.contratacao.anoProcesso;
    }
    if(item.contratacao.numeroTermo != null) {
        numeroAnoContrato = item.contratacao.numeroTermo + '/' + item.contratacao.ano;
    }
    idRecebimento = item.recebimento.id;
    resultItensRecebimento = Dados.contratos.v1.integracoesAlmoxarifadoDados.itens.busca(criterio:"integracaoAlmoxarifadoDados.id = " + id , campos: "id,itemSolicitacao.material.id,itemSolicitacao.especificacao.id,itemRecebimento.quantidade,itemSolicitacao.valorUnitario,itemRecebimento.valorTotal, itemSolicitacao.material.estocavel");
    itensRecebimento = [];
    valorTotal = 0;
    for(itens in resultItensRecebimento){
        itemCota = false;
        estocavel = itens.itemSolicitacao.material.estocavel;

        if(estocavel){
            if(itensRecebimento == []){
                valorTotal += itens.itemRecebimento.valorTotal;
                itensRecebimento << [
                        idMaterial: itens.itemSolicitacao.material.id,
                        idEspecificacao: itens.itemSolicitacao.especificacao.id,
                        quantidade: Numeros.arredonda(itens.itemRecebimento.quantidade,3),
                        valorUnitario: Numeros.arredonda(itens.itemSolicitacao.valorUnitario,4),
                        valorTotal: itens.itemRecebimento.valorTotal
                ];
            }else{
                percorrer(itensRecebimento){recebimento ->
                    if(recebimento.idMaterial == itens.itemSolicitacao.material.id && recebimento.idEspecificacao == itens.itemSolicitacao.especificacao.id){
                        valorTotal += itens.itemRecebimento.valorTotal;
                        itemCota = true;
                        itensRecebimento[indice] = [idMaterial: recebimento.idMaterial,
                                                    idEspecificacao: recebimento.idEspecificacao,
                                                    quantidade: recebimento.quantidade + Numeros.arredonda(itens.itemRecebimento.quantidade,3),
                                                    valorUnitario: Numeros.arredonda((recebimento.valorTotal + itens.itemRecebimento.valorTotal)/ (recebimento.quantidade + Numeros.arredonda(itens.itemRecebimento.quantidade,3)),3),
                                                    valorTotal: recebimento.valorTotal + itens.itemRecebimento.valorTotal
                        ]
                    }
                }

                if(!itemCota){
                    valorTotal += itens.itemRecebimento.valorTotal;
                    itensRecebimento << [
                            idMaterial: itens.itemSolicitacao.material.id,
                            idEspecificacao: itens.itemSolicitacao.especificacao.id,
                            quantidade: Numeros.arredonda(itens.itemRecebimento.quantidade,3),
                            valorUnitario: Numeros.arredonda(itens.itemSolicitacao.valorUnitario,4),
                            valorTotal: itens.itemRecebimento.valorTotal
                    ];
                    itemCota = false;
                }
            }
        }
    }
    dadosIntegracao = [
            codIntegracao: item.idIntegracao,
            dataEntrada:  dataAquisAuxiliar,
            idFornecedor: item.contratacao.fornecedor.id,
            numeroAnoProcesso: numeroAnoProcesso,
            idOrganograma: item.recebimento.solicitacaoFornecimento.organograma.id,
            numeroAnoRecebimento: item.recebimento.numero + anoRecebimento,
            objeto: item.contratacao.objetoContratacao,
            numeroContrato : numeroAnoContrato,
            situacao:"PENDENTE",
            vlTotal: valorTotal,
            numeroSolicitacao: item.recebimento.solicitacaoFornecimento.numero + '/' + item.recebimento.solicitacaoFornecimento.ano,
            idAlmoxarifadoDestino: item.idAlmoxarifadoDestino
    ];

    resultComprovantesRecebimento = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.comprovantes.busca(criterio:"solicitacaoFornecimentoRecebimento.id = " + idRecebimento + " and  comprovante.tipoComprovante.tipo = 'NOTA_FISCAL'", campos: "comprovante.numeroComprovante");

    nroComprovante = nulo;

    for(comprovantes in resultComprovantesRecebimento){
        nroComprovante = comprovantes.comprovante.numeroComprovante;
        break;
    }

    if (itensRecebimento != []) {
        dadosIntegracao << [ itens: itensRecebimento ];
        dadosIntegracao << [ numeroComprovante: nroComprovante];
        dados << dadosIntegracao;
        if (dados != []){
            dadosIntegracaoAlmoxarifado.cria(parametros: [idIntegracao: id], conteudo: dados);
        }
    }
}
