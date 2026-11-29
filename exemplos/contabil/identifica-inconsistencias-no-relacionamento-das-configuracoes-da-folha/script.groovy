utilitarios = Scripts.utilitarios_contabil_cloud.importar();

p_exercicio = parametros.p_exercicio.valor;
p_entidade = contextoExecucao.idEntidade;
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
idNaturezaDespesa = configuracoesOrcamentarias.find{ item -> item.configuracao == "NATUREZA_DESPESA" }?.id?:0;

listDados = [].toSet();


criterioRelacionamento = "exercicio.ano = ${p_exercicio} and configuracao.entidade.id = ${p_entidade}"

fonteRelacionamentoDespesaEvento = Dados.contabilidade.v1.vinculoOrganogramaRelacionamentoDespesaEventoFolha;
camposRelacionamentoDespesaEvento = "relacionamento(natureza(numero, descricao, configuracao(id))),relacionamento(despesa(id, numero, acao(descricao)), natureza(id, numero, descricao),recurso(numero, descricao), credor(nome)), exercicio(ano), organizador(id, descricao), organograma(numero, descricao, id),vinculo(id, descricao),id,relacionamento.despesa.loa.exercicio.ano,exercicio.ano,configuracao.entidade.id,configuracao.entidade.nome";

dadosRelacionamentoDespesaEvento = fonteRelacionamentoDespesaEvento.busca(criterio: criterioRelacionamento,
                                                                          campos: camposRelacionamentoDespesaEvento,
                                                                          ordenacao: "configuracao.entidade.id asc")

for(itVincDesp in dadosRelacionamentoDespesaEvento) {

  if(itVincDesp.relacionamento.despesa.loa.exercicio.ano != p_exercicio){
    listDados.add(["Evento;$itVincDesp.configuracao.entidade.id-$itVincDesp.configuracao.entidade.nome;$itVincDesp.organizador.descricao;$itVincDesp.relacionamento.despesa.loa.exercicio.ano;$itVincDesp.relacionamento.natureza.configuracao.id;$itVincDesp.relacionamento.despesa.numero;$itVincDesp.relacionamento.natureza.numero"]);
  }

  if(itVincDesp.relacionamento.natureza.configuracao.id != idNaturezaDespesa){
    listDados.add(["Evento;$itVincDesp.configuracao.entidade.id-$itVincDesp.configuracao.entidade.nome;$itVincDesp.organizador.descricao;$itVincDesp.relacionamento.despesa.loa.exercicio.ano;$itVincDesp.relacionamento.natureza.configuracao.id;$itVincDesp.relacionamento.despesa.numero;$itVincDesp.relacionamento.natureza.numero"]);
  }

}


fonteRelacionamentoEncargo = Dados.contabilidade.v1.vinculoOrganogramaRelacionamentoEncargoFolha;
camposRelacionamentoEncargo = "relacionamento(despesa(acao(descricao), numero), natureza(numero, descricao), credor(nome), encargo(descricao), recurso(descricao, numero)), organograma(numero, descricao), vinculo(descricao),relacionamento.despesa.loa.exercicio.ano,exercicio.ano,configuracao.entidade.id,exercicio.ano,configuracao.entidade.nome, relacionamento.despesa.natureza.configuracao.id, relacionamento.despesa.natureza.numero";

dadosRelacionamentoEncargo = fonteRelacionamentoEncargo.busca(criterio: criterioRelacionamento,
                                                              campos: camposRelacionamentoEncargo,
                                                              ordenacao: "configuracao.entidade.id asc")

for(itVincEnc in dadosRelacionamentoEncargo) {

  if(itVincEnc.relacionamento.despesa.loa.exercicio.ano != p_exercicio){
    listDados.add(["Encargo;$itVincEnc.configuracao.entidade.id-$itVincEnc.configuracao.entidade.nome;$itVincEnc.relacionamento.encargo.descricao;$itVincEnc.relacionamento.despesa.loa.exercicio.ano;$itVincEnc.relacionamento.despesa.natureza.configuracao.id;$itVincEnc.relacionamento.despesa.numero;$itVincEnc.relacionamento.despesa.natureza.numero"]);
  }

}


imprimir "||Tipo||Entidade||Organizador/Encargos||Ano Despesa||Id Config ND||Número Despesa||Núm Natureza Despesa||"

arquivo = Arquivo.novo("conferencia_relacionamento_folha_${p_exercicio}-${p_entidade}.csv","csv",[delimitador: ";"]);
arquivo.escrever('Tipo;Entidade;Organizador/Encargos;Ano Despesa;Id Config ND;Número Despesa;Núm Natureza Despesa;');
arquivo.novaLinha();

if(!listDados.isEmpty()){

  for(it in listDados){
    imprimir "|${it.join(";").replace(";","|")}|";
    arquivo.escrever(it.join(";"));
    arquivo.novaLinha();
  }

}else{
  arquivo.escrever("Não foram identificadas inconsistências nas configurações da Folha de ${p_exercicio}.");
}

Resultado.arquivo(arquivo);
