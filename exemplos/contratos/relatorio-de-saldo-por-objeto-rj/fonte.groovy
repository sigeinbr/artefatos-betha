esquema = [
  descricaoChave: Esquema.caracter,
  valorDispensaCompra: Esquema.numero,
  valorDispensaObra: Esquema.numero,
  valorConviteCompra: Esquema.numero,
  valorConviteObra: Esquema.numero,
  valorTomadaPrecoCompra: Esquema.numero,
  valorTomadaPrecoObra: Esquema.numero,
  valorOutrasModalidades: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

//Organiza os parâmetros recebidos
pEntidadeId		= parametros.pEntidadeId.valor?:nulo;
pTipo			= parametros.pTipo.valor?:nulo;
pExercicio 		= parametros.pExercicio.valor?:nulo;


/*Organiza listas, mapas e variáveis*/
mapaObjetos = [:];

/*Lista os criterios necessários no retorno da busca*/
criterioObjetos = "contratacao.entidade.id = $pEntidadeId";

/*Lista os campos necessários no retorno da busca*/
camposObjetos = "material(grupo(descricao), classe(descricao)), contratacao(sequencial, dataAssinatura, fundamentoLegal(artigo, inciso), processoAdministrativo.fundamentoLegal(artigo, inciso), origem, tipoObjeto.tipoObjeto, processoAdministrativo.modalidadeLegal), valorTotal";

/*Faz a ordenação do resultado da busca*/
ordenacaoObjetos = "contratacao.id asc";

/*Faz o percorrer conforme parametros definidos*/
fonteObjetos = Dados.contratos.v1.contratacoes.itens;
dadosObjetos = fonteObjetos.busca(criterio: criterioObjetos,campos: camposObjetos, ordenacao: ordenacaoObjetos)

percorrer (dadosObjetos) { itemObjeto ->
  dataInicial = Datas.data(pExercicio, 1, 1);
  dataFinal = Datas.data(pExercicio, 12, 31);
  dataContratacao = itemObjeto.contratacao.dataAssinatura?:"";
  se(dataContratacao >= dataInicial && dataContratacao <= dataFinal){
    
    descricaoGrupo = itemObjeto.material.grupo.descricao?:"";
    descricaoClasse = itemObjeto.material.classe.descricao?:"";
    valorDispensaCompra = 0;
    valorDispensaObra = 0;
    valorConviteCompra = 0;
    valorConviteObra = 0;
    valorTomadaPrecoCompra = 0;
    valorTomadaPrecoObra = 0;
    valorOutrasModalidades = 0;
    
    origem = itemObjeto.contratacao.origem?:"";
    artigoContratacao = itemObjeto.contratacao.fundamentoLegal.artigo?:"";
    incisoContratacao = itemObjeto.contratacao.fundamentoLegal.inciso?:"";
    artigoProcesso = itemObjeto.contratacao.processoAdministrativo.fundamentoLegal.artigo?:"";
    incisoProcesso = itemObjeto.contratacao.processoAdministrativo.fundamentoLegal.inciso?:"";
    sequencial = itemObjeto.contratacao.sequencial?:"";
    modalidade = itemObjeto.contratacao.processoAdministrativo.modalidadeLegal?:"";
    tipoObjeto = itemObjeto.contratacao.tipoObjeto.tipoObjeto?:"";
    
    se(origem == "SEM_PROCESSO"){
      se(artigoContratacao == 24 && incisoContratacao == "II"){
        valorDispensaCompra += itemObjeto.valorTotal;
      }senao{
        se(artigoContratacao == 24 && incisoContratacao == "I"){
          valorDispensaObra += itemObjeto.valorTotal;
        }senao{
          valorOutrasModalidades += itemObjeto.valorTotal;
        }
      }
    }senao{
      se(modalidade == "DISPENSA_LICITACAO"){
        se(artigoProcesso == 24 && incisoProcesso == "II"){
          valorDispensaCompra += itemObjeto.valorTotal;
        }senao{
          se(artigoProcesso == 24 && incisoProcesso == "I"){
            valorDispensaObra += itemObjeto.valorTotal;
          }senao{
            valorOutrasModalidades += itemObjeto.valorTotal;
          }
        }
      }senao{
        se(modalidade == "CONVITE"){
          se(tipoObjeto == "COMPRAS_SERVICOS" || tipoObjeto == "AQUISICAO_BENS" || tipoObjeto == "PRESTACAO_SERVICOS"){
            valorConviteCompra += itemObjeto.valorTotal;
          }senao{
            se(tipoObjeto == "OBRAS_SERVICOS"){
              valorConviteObra += itemObjeto.valorTotal;
            }senao{
              valorOutrasModalidades += itemObjeto.valorTotal;
            }
          }
        }senao{
          se(modalidade == "TOMADA_PRECO"){
            se(tipoObjeto == "COMPRAS_SERVICOS" || tipoObjeto == "AQUISICAO_BENS" || tipoObjeto == "PRESTACAO_SERVICOS"){
              valorTomadaPrecoCompra += itemObjeto.valorTotal;
            }senao{
              se(tipoObjeto == "OBRAS_SERVICOS"){
                imprimir "sequencial: $sequencial - modalidade: $modalidade origem: $origem - tipoObjeto: $tipoObjeto - Valor: $itemObjeto.valorTotal";
                valorTomadaPrecoObra += itemObjeto.valorTotal;
              }senao{
                valorOutrasModalidades += itemObjeto.valorTotal;
              }
            }
          }senao{
            valorOutrasModalidades += itemObjeto.valorTotal;
          }
        }
      }
    }
    se(pTipo == "Grupo"){
      chaveObjetos = [
        chave: descricaoGrupo
      ];
    }senao{
      chaveObjetos = [
        chave: descricaoClasse
      ];
    }
    se(mapaObjetos[chaveObjetos]){
      mapaObjetos[chaveObjetos].valorDispensaCompra += valorDispensaCompra;
      mapaObjetos[chaveObjetos].valorDispensaObra += valorDispensaObra;
      mapaObjetos[chaveObjetos].valorConviteCompra += valorConviteCompra;
      mapaObjetos[chaveObjetos].valorConviteObra += valorConviteObra;
      mapaObjetos[chaveObjetos].valorTomadaPrecoCompra += valorTomadaPrecoCompra;
      mapaObjetos[chaveObjetos].valorTomadaPrecoObra += valorTomadaPrecoObra;
      mapaObjetos[chaveObjetos].valorOutrasModalidades += valorOutrasModalidades;
    }senao{
      mapaObjetos[chaveObjetos] = [
        valorDispensaCompra: valorDispensaCompra,
        valorDispensaObra: valorDispensaObra,
        valorConviteCompra: valorConviteCompra,
        valorConviteObra: valorConviteObra,
        valorTomadaPrecoCompra: valorTomadaPrecoCompra,
        valorTomadaPrecoObra: valorTomadaPrecoObra,
        valorOutrasModalidades: valorOutrasModalidades
      ];
    }
  }
}

mapaObjetos.each{ k, v ->
  fonte.inserirLinha([
    descricaoChave: k.chave,
    valorDispensaCompra: v.valorDispensaCompra,
    valorDispensaObra: v.valorDispensaObra,
    valorConviteCompra: v.valorConviteCompra,
    valorConviteObra: v.valorConviteObra,
    valorTomadaPrecoCompra: v.valorTomadaPrecoCompra,
    valorTomadaPrecoObra: v.valorTomadaPrecoObra,
    valorOutrasModalidades: v.valorOutrasModalidades
    
  ]);
}

retornar fonte;
