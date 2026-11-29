utilitarios = importar "utilitarios_contabil_cloud";

entidade = parametros.entidade.valor

esquema = [
  motivo: Esquema.caracter,
  anulacaoValor: Esquema.numero,
  anulacaoData: Esquema.data,
  anulacaoId: Esquema.caracter,
  entidadeId: Esquema.inteiro,
  entidade: Esquema.caracter,
  anulacaoExercicio: Esquema.inteiro,
  subempenhoId: Esquema.caracter,
  subempenhoNumero: Esquema.numero,
  subempenhoData: Esquema.data,
  subempenhoValor: Esquema.numero,
  recurso: Esquema.caracter,
  credor: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
]

fonte = Dados.dinamico.v2.novo(esquema);

dataFim = parametros.dataFim?.valor?:null
ordenacao = parametros.ordenacao?.selecionado?.valor?:null
assinatura = parametros.assinatura?.valor?:null
dataEmissao = parametros.dataEmissao?.selecionado?.valor?:null
numSubEmpenho = parametros.numSubEmpenho?.valor?:null
consolidado = parametros.consolidado?.selecionado?.valor?:null
dataInicio = parametros.dataInicio?.valor?:null
entidade = parametros.entidade?.valor?:null
credor = parametros.credor?.valor?:null

exercicioAux = Datas.ano(dataFim)
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicioAux);

idNaturezaDespesa = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
          
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDespesa);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);

listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(assinatura)

criterioFonte = "";

if(dataInicio){
  dataInicio = dataInicio.format("yyyy-MM-dd");
  criterioFonte += " anulacao.data >= $dataInicio";
}

if(dataFim){
  dataFim = dataFim.format("yyyy-MM-dd");
  criterioFonte += " and anulacao.data <= $dataFim";
}

if(entidade){
  criterioFonte += " and anulacao.entidade.id in ($entidade)"
}

if(consolidado == "NAO" && entidade != nulo){
  criterioFonte +=  " and anulacao.entidade.id in ($entidade)"
}

if(numSubEmpenho != nulo){
  criterioFonte +=  " and subempenho.numero in ($numSubEmpenho)"   
}

if(credor != nulo){
  criterioFonte +=  " and subempenho.empenho.credor.id in ($credor)"     
}

def fonteAnulacoes = Dados.contabilidade.v1.subempenhos.anulacoes;
camposAnulacoes = "anulacao.motivo, anulacao.valor, anulacao.data, anulacao.id, anulacao.entidade.id,"
camposAnulacoes += "anulacao.entidade.nome, anulacao.exercicio.ano, subempenho.id, subempenho.numero,"
camposAnulacoes += "subempenho.data, subempenho.valor, subempenho.empenho.recursoVinculo.recurso.numero,"
camposAnulacoes += "subempenho.empenho.recursoVinculoDetalhamento.recurso.numero,"
camposAnulacoes += "subempenho.empenho.credor.nome, subempenho.empenho.credor.id, subempenho.especificacao"
dadosAnulacoes = fonteAnulacoes.busca(campos: camposAnulacoes,
                                      criterio: criterioFonte)

imprimir "---------------------------------"
imprimir "camposAnulacoes: $camposAnulacoes"
imprimir "criterioFonte: $criterioFonte"
imprimir "---------------------------------"

for (ft in dadosAnulacoes){ 
  
  fonte.inserirLinha([
    
    motivo: ft.anulacao.motivo,
    anulacaoValor: ft.anulacao.valor,
    anulacaoData: ft.anulacao.data,
    anulacaoId: ft.anulacao.id,
    entidadeId: ft.anulacao.entidade.id,
    entidade: ft.anulacao.entidade.nome, 
    anulacaoExercicio: ft.anulacao.exercicio.ano,
    subempenhoId: ft.subempenho.id,
    subempenhoNumero: ft.subempenho.numero,
    subempenhoData: ft.subempenho.data,
    subempenhoValor: ft.subempenho.valor,
    recurso: (ft?.subempenho?.empenho?.recursoVinculoDetalhamento?.recurso?.numero?utilitarios.formatarCampo(mascaraRecurso,ft.subempenho.empenho.recursoVinculoDetalhamento.recurso.numero):utilitarios.formatarCampo(mascaraRecurso,ft.subempenho.empenho.recursoVinculo.recurso.numero)),
    credor: ft.subempenho.empenho.credor.nome,
    listaAssinaturas: listaAssinaturas
  ])
  
  imprimir ft
  
}

retornar fonte