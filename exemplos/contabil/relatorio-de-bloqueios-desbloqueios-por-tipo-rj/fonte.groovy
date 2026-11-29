//Criar o esquema
esquema = [
  total: Esquema.numero,
  listaBloqueios: Esquema.lista(
    Esquema.objeto([
      despesa : Esquema.caracter,
      finalidade : Esquema.caracter,
      situacao: Esquema.caracter,
      tipoBloqueio : Esquema.caracter,
      data : Esquema.caracter,
      valor : Esquema.numero
   ]))
];
//Criar a fonte e a lista
fonte = Dados.dinamico.v2.novo(esquema);
listaBloqueios = [] 

//Criar os parâmetros
entidade = parametros.entidade.valor
exercicio = parametros.exercicio.valor
data_ini = parametros.data_ini.valor
data_fim = parametros.data_fim.valor
tipo = parametros.tipo?.valor?:0
despesas = parametros.despesas?.valor?:""
despesas = (""+despesas).expressao(~/[\[\]]/).substituirPor("")
//Formatar a data para fazer a busca na fonte
  se(data_ini != nulo){
    data_ini = data_ini.formatar("yyyy-MM-dd");
  } senao {
    data_ini = Datas.hoje().formatar("yyyy-MM-dd");
  }
  se(data_fim != nulo){
    data_fim = data_fim.formatar("yyyy-MM-dd");
  } senao{
    data_fim = Datas.hoje().formatar("yyyy-MM-dd");
  }

//Criar a chamada da fonte de bloqueios
fonteBloqueios = Dados.contabilidade.v1.bloqueios  
camposBloqueios  = "id, despesa(numero), situacao, finalidade, tipo.tipoBloqueio.descricao,tipo.tipoBloqueio.id, data, valor";

criterioBloqueios = "despesa.entidade.id = $entidade and data >= $data_ini and data <= $data_fim "
se(tipo!=0){ criterioBloqueios +=  " and tipo.id = $tipo " }
se(despesas != ""){ criterioBloqueios += "and despesa.numero in ($despesas) " }
imprimir "campos: $camposBloqueios"
imprimir "criterios: $criterioBloqueios"
//Fazer a busca na fonte e inserir na lista 
ordenacaoBloqueios = "entidade.id, tipo.tipoBloqueio.id, id"
dadosBloqueios = fonteBloqueios.busca(campos: camposBloqueios, criterio: criterioBloqueios, ordenacao: ordenacaoBloqueios)

total = 0
percorrer (dadosBloqueios) { b ->
	imprimir b
  situacao = b.situacao
  se(situacao=="TOTALMENTE_BLOQUEADO"){ situacao = "Bloqueado" } 
  se(situacao=="PARCIALMENTE_DESBLOQUEADO"){ situacao = "Parcialmente desbloqueado" }
  se(situacao=="TOTALMENTE_DESBLOQUEADO"){ situacao = "Desbloqueado" }
  
  total += b.valor
	listaBloqueios << [
      despesa : b.despesa.numero,
      finalidade : b.finalidade,
      situacao: situacao,
      tipoBloqueio : b.tipo.tipoBloqueio.descricao,
      data : b.data.formatar("dd/MM/yyyy"),
      valor : b.valor
    ]
}

imprimir listaBloqueios
fonte.inserirLinha([
  total: total,
  listaBloqueios : listaBloqueios
   ])
            
retornar fonte