// Editado por pedro.correa em 25/02/2026 com base no ticket 63030 - usando o campo de motivo como motivo ao invés de montar uma variável de classificação

/*
OBS:
*/
esquema = [
  respPatriNome: Esquema.caracter,
  respPatriMatricula: Esquema.caracter,
  dataLimite: Esquema.caracter,
  nInvent: Esquema.caracter,
  descriBem: Esquema.caracter,
  dataBaixa: Esquema.caracter,
  motivoBaixa: Esquema.caracter,
  valorBaixa: Esquema.numero,
  linhas: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
dataLimite = parametros.dataLimite.valor?:Datas.hoje();
entidade = parametros.entidade.selecionado.valor;
responsavelPatrimonio = parametros.responsavelPatrimonio.selecionado.valor;

//Variáveis
dataInicial = Datas.data(dataLimite.ano,1,1).formatar('yyyy-MM-dd 00:00:00');
dataParametro = dataLimite.formatar('yyyy-MM-dd 23:59:59');
respPatriNome = "";
respPatriMatricula = "";

//Busca dos responsáveis
fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
dadosResponsaveis = fonteResponsaveis.busca(criterio: "id = $responsavelPatrimonio", campos: "id, matricula, pessoa(nome)", primeiro: true);
imprimir "Resp Patrimonio -> $dadosResponsaveis";
respPatriNome = dadosResponsaveis.pessoa.nome;
respPatriMatricula = dadosResponsaveis.matricula;

//Busca das baixas
linhas = 0;
fonteBaixaBens = Dados.patrimonio.v1.baixaBens;
criterioBaixaBens = "bem.entidade.id = $entidade and baixa.dhBaixa >= '$dataInicial' and baixa.dhBaixa <= '$dataParametro'";
dadosBaixaBens = fonteBaixaBens.busca(criterio: criterioBaixaBens,campos: "bem(bemValores.vlLiquidoContabil, numeroPlaca, descricao), baixa(motivo, dhBaixa, tipoBaixa.classificacao)", ordenacao: 'baixa.dhBaixa');

percorrer (dadosBaixaBens) { baixas ->
  linhas++;
  
  /*se(baixas.baixa.tipoBaixa.classificacao=='DOACAO_CESSAO'||baixas.baixa.tipoBaixa.classificacao=='DOACAO_PAGAMENTO'){
    classificacao = 'Doação';  
  }senao{
    se(baixas.baixa.tipoBaixa.classificacao=='VENDA'){
      classificacao = 'Alienação por venda';  
    }senao{
      se(baixas.baixa.tipoBaixa.classificacao=='DOACAO'){
        classificacao = 'Doação';  
      }senao{
        se(baixas.baixa.tipoBaixa.classificacao=='SUCATA'){
          classificacao = 'Inutilização ou abandono';  
        }senao{
          se(baixas.baixa.tipoBaixa.classificacao=='ROUBO_FURTO'){
            classificacao = 'Furto/roubo';  
          }senao{
            classificacao = 'Outros'
          }
        }
      }
    }
  }*/
  
  fonte.inserirLinha([
    respPatriNome: respPatriNome,
    respPatriMatricula: respPatriMatricula,
    dataLimite: dataLimite.formatar('dd/MM/yyyy'),
    nInvent: baixas.bem.numeroPlaca,
    descriBem: baixas.bem.descricao,
    dataBaixa: baixas.baixa.dhBaixa.formatar('dd/MM/yyyy'),
    motivoBaixa: baixas.baixa.motivo,
    valorBaixa: baixas.bem.bemValores.vlLiquidoContabil,
    linhas: linhas
  ]);
}
se(linhas==0){
  fonte.inserirLinha([
    respPatriNome: respPatriNome,
    respPatriMatricula: respPatriMatricula,
    dataLimite: dataLimite.formatar('dd/MM/yyyy'),
    nInvent: "",
    descriBem: "",
    dataBaixa: "",
    motivoBaixa: "",
    valorBaixa: nulo,
    linhas: linhas
  ]);
}
retornar fonte;