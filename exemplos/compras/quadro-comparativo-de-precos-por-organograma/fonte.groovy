p_entidade = parametros.entidade.selecionado.valor;
p_exercicio = parametros.exercicio.selecionado.valor;
p_processo = parametros.processo.selecionado.valor;
p_organograma = parametros.organograma.selecionados.valor?:'';
p_fornecedores = parametros.fornecedores.selecionados.valor?:'';

filtroFornecedor = '';
if(p_fornecedores){
    p_fornecedores = ("" + p_fornecedores).expressao(~/[\[\]]/).substituirPor("");
    filtroFornecedor = " and participante.fornecedor.id in ($p_fornecedores)";
}

esquema = [
    numOrganograma: Esquema.caracter,
    descrOrganograma: Esquema.caracter,
    nroProcesso: Esquema.caracter,
    nomeFornecedor: Esquema.caracter,
    codItem: Esquema.numero,
    codMaterial: Esquema.caracter,
    descrMaterial: Esquema.caracter,
    nroLote: Esquema.caracter,
    undMedida: Esquema.caracter,
    qtdCotada: Esquema.numero,
    precoUnitario: Esquema.numero,
    precoTotal: Esquema.numero,
    situacao: Esquema.caracter,
    marca: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

//BUSCA OS DADOS DAS SOLICITAÇÕES DO PROCESSO EM INSERE EM UMA LISTA ESPECÍFICA DOS DADOS DAS SOLICITAÇÕES

listaSolicitacao = [];
mapaSolicitacao = [:];

fonteProcessoSolicitacao = Dados.compras.v1.procAdmSolicitacaoCompra;
camposProcessoSolicitacao = 'solicitacaoCompra(id, organograma(id, numero, descricao))';
filtroProcessoSolicitacao = "processoAdministrativo.id = $p_processo";

buscaProcessoSolicitacao = fonteProcessoSolicitacao.busca(campos: camposProcessoSolicitacao, criterio: filtroProcessoSolicitacao);

for(itemProcessoSolicitacao in buscaProcessoSolicitacao){

    idOrganograma = itemProcessoSolicitacao.solicitacaoCompra.organograma.id+'';

    if(p_organograma.contains(idOrganograma) || p_organograma == ''){

        idSolicitacao = itemProcessoSolicitacao.solicitacaoCompra.id;
        nroOrganograma = itemProcessoSolicitacao.solicitacaoCompra.organograma.numero;
        descrOrganograma = itemProcessoSolicitacao.solicitacaoCompra.organograma.descricao;
        
        // Listando os itens das solicitações
        fonteSolicitacoesItens = Dados.compras.v1.solicitacoes.itens;
        camposSolicitacoesItens = 'material(codigoMaterial, descricao, unidadeMedida(simbolo)), especificacaoMaterial(id), qtdSolicitada';
        filtroSolicitacoesItens = "solicitacao.id = $idSolicitacao";

        buscaSolicitacoesItens = fonteSolicitacoesItens.busca(campos: camposSolicitacoesItens, criterio: filtroSolicitacoesItens);

        for(itemSolicitacoesItens in buscaSolicitacoesItens){
            codMaterial = itemSolicitacoesItens.material.codigoMaterial;
            descrMaterial = itemSolicitacoesItens.material.descricao;
            unidMedida = itemSolicitacoesItens.material.unidadeMedida.simbolo;
            idEspecificacao = itemSolicitacoesItens.especificacaoMaterial.id;
            qtd = itemSolicitacoesItens.qtdSolicitada;

            listaSolicitacao = [
                nroOrganograma: nroOrganograma,
                descrOrganograma: descrOrganograma,
                codMaterial: codMaterial,
                descrMaterial: descrMaterial,
                unidMedida: unidMedida,
                idEspecificacao: idEspecificacao
            ];

            if(mapaSolicitacao[listaSolicitacao]){
                mapaSolicitacao[listaSolicitacao] = [qtdSolicitada: mapaSolicitacao[listaSolicitacao] + qtd];
            } else {
                mapaSolicitacao[listaSolicitacao] = [qtdSolicitada: qtd];
            }

        }

    }

}


//VERIFICA OS DADOS CADASTRAIS DO PROCESSO
fonteProcAdm = Dados.compras.v1.processosAdministrativos;
camposProcAdm = 'formaJulgamento(tipoJulgamento), numeroProcesso, dataProcesso';
criterioProcAdm = "id = $p_processo";

buscaProcAdm = fonteProcAdm.busca(campos: camposProcAdm, criterio: criterioProcAdm);

for(itemProcAdm in buscaProcAdm) {
    nroProcesso = itemProcAdm.numeroProcesso + '/' + Datas.ano(itemProcAdm.dataProcesso);
    formaJulgamento = itemProcAdm.formaJulgamento.tipoJulgamento;
}


//BUSCAR OS FORNECEDORES, ITENS E PROPOSTAS DO PROCESSO
//CRIAR LISTA COM OS DADOS DO PROCESSO
listaProcesso = [];

fonteParticipantesItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
camposParticipantesItens = 'participante(fornecedor(pessoa(nome))), valorUnitarioPercentual, marca';

fonteProcItens = Dados.compras.v1.processosAdministrativos.itens;
camposProcItens = 'id, numero, loteItem(id(processoAdministrativoLote(numeroLote))), materialEspecificacao(id)';

filtroProcItens = "configuracao.processoAdministrativo.id = $p_processo";

buscaProcItens = fonteProcItens.busca(campos: camposProcItens, criterio: filtroProcItens);

for(itemProcItens in buscaProcItens){
    idItem = itemProcItens.id;
    nroItem = itemProcItens.numero;
    idEspecificacao = itemProcItens.materialEspecificacao.id;


    //Busca do fornecedor vencedor do item/lote

    if(formaJulgamento == 'ITEM'){        
        
        filtroParticipantesItens = "participanteClassificacao.situacao = 'VENCEU' and item.id = $idItem and processoAdministrativo.id = $p_processo"+filtroFornecedor;

        buscaParticipantesItens = fonteParticipantesItens.busca(campos: camposParticipantesItens, criterio: filtroParticipantesItens);

        for(itemParticipantesItens in buscaParticipantesItens){
            nomeFornecedor = itemParticipantesItens.participante.fornecedor.pessoa.nome;
            vlrUnitario = itemParticipantesItens.valorUnitarioPercentual;
            marca = itemParticipantesItens.marca;     

            listaProcesso << [
                idItem: idItem,
                nroItem: nroItem,
                nroLote: null,
                idEspecificacao: idEspecificacao,
                nomeFornecedor: nomeFornecedor,
                vlrUnitario: vlrUnitario,
                marca: marca
            ];
        }        

    } else if(formaJulgamento == 'LOTE'){
        
        //Identificar lote
        fonteLotesItens = Dados.compras.v1.processosAdministrativos.lotes.itens;
        camposLotesItens = 'id(processoAdministrativoLote(id, numeroLote))';
        filtroLotesItens = "id.processoAdministrativoItem.id = $idItem and id.processoAdministrativoLote.processoAdministrativo.id = $p_processo";
        buscaLotesItens = fonteLotesItens.busca(campos: camposLotesItens, criterio: filtroLotesItens);

        for(itensLotesItens in buscaLotesItens){
            idLote = itensLotesItens.id.processoAdministrativoLote.id;
            nroLote = itensLotesItens.id.processoAdministrativoLote.numeroLote;

            //Buscar o fornecedor vencedor do lote
            fonteClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
            camposClassificacoes = 'participante(id)';
            filtroClassificacoes = "situacao = 'VENCEU' and processoAdministrativo.id = $p_processo and lote.id = $idLote";

            buscaClassificacoes = fonteClassificacoes.busca(campos: camposClassificacoes, criterio: filtroClassificacoes);

            for(itemCassificacoes in buscaClassificacoes){
                idParticipante = itemCassificacoes.participante.id;                

                //Buscar os valores da proposta do fornecedor
                filtroParticipantesItens = "item.id = $idItem and processoAdministrativo.id = $p_processo and participante.id = $idParticipante"+filtroFornecedor;
                buscaParticipantesItens = fonteParticipantesItens.busca(campos: camposParticipantesItens, criterio: filtroParticipantesItens);

                for(itemParticipantesItens in buscaParticipantesItens){
                    nomeFornecedor = itemParticipantesItens.participante.fornecedor.pessoa.nome;
                    vlrUnitario = itemParticipantesItens.valorUnitarioPercentual;
                    marca = itemParticipantesItens.marca;

                    listaProcesso << [
                        idItem: idItem,
                        nroItem: nroItem,
                        nroLote: nroLote,
                        idEspecificacao: idEspecificacao,
                        nomeFornecedor: nomeFornecedor,
                        vlrUnitario: vlrUnitario,
                        marca: marca
                    ];
                }
            }
        }
    }
}

//Unifica as listas da solicitação e processo pelo id da especificação do material

listaFinal = [];

mapaSolicitacao.each{ k,vs ->

    listaProcesso.each{ vp ->
        if(k.idEspecificacao == vp.idEspecificacao){
            listaFinal << [
                numOrganograma: k.nroOrganograma,
                descrOrganograma: k.descrOrganograma,
                nroProcesso: nroProcesso,
                nomeFornecedor: vp.nomeFornecedor,
                codItem: vp.nroItem,
                codMaterial: k.codMaterial,
                descrMaterial: k.descrMaterial,
                nroLote: vp.nroLote,
                undMedida: k.unidMedida,
                qtdCotada: vs.qtdSolicitada,
                precoUnitario: vp.vlrUnitario,
                precoTotal: (vs.qtdSolicitada*vp.vlrUnitario),
                situacao: 'VENCEU',
                marca: vp.marca
            ]
        }
    }

}

//Ordena a lista final por organograma, fornecedor e código do material, para que o agrupamente no relatório funcione
//A lista deverá ser ordenada conforme agrupamento do relatório
listaFinal.sort{x,y -> x.numOrganograma <=> y.numOrganograma ?: x.nomeFornecedor <=> y.nomeFornecedor ?: x.codMaterial <=> y.codMaterial};
cont = 0
listaFinal.each { v ->
  imprimir v
  cont = cont +1
    fonte.inserirLinha([
        numOrganograma: v.numOrganograma,
        descrOrganograma: v.descrOrganograma,
        nroProcesso: v.nroProcesso,
        nomeFornecedor: v.nomeFornecedor,
        codItem: v.codItem,
        codMaterial: v.codMaterial,
        descrMaterial: v.descrMaterial,
        nroLote: v.nroLote,
        undMedida: v.undMedida,
        qtdCotada: v.qtdCotada,
        precoUnitario: v.precoUnitario,
        precoTotal: v.precoTotal,
        situacao: v.situacao,
        marca: v.marca
    ]);
}
imprimir cont

retornar fonte;