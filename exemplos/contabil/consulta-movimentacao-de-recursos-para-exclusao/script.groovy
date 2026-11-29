recurso = parametros.recurso.selecionado.valor;

numeroRecurso = ""
fonteRecursos = Dados.contabilidade.v1.recursos;
filtroRecursos = "id = $recurso"
dadosRecursos = fonteRecursos.busca(criterio: filtroRecursos,campos: "numeroFormatado")
for (itemRecursos in dadosRecursos) { 
	numeroRecurso = itemRecursos.numeroFormatado
}

resultado = ""

fonteAdministracoesRecursos = Dados.contabilidade.v1.administracoesRecursos;
filtroAdministracoesRecursos = "recurso.id = $recurso"
dadosAdministracoesRecursos = fonteAdministracoesRecursos.busca(criterio: filtroAdministracoesRecursos,campos: "entidade(nome), exercicio(ano), recurso(id, numero, descricao)")
for (itemAdministracoesRecursos in dadosAdministracoesRecursos) { 
	resultado += "Recurso " + numeroRecurso +" consta nos recursos administrados e/ou recursos movimentados da conta bancaria no Contábil (Administrando >> Bancários >> Contas). Entidade " + itemAdministracoesRecursos.entidade.nome + " e para o exercício " + itemAdministracoesRecursos.exercicio.ano + ".\n"
}

fonteAjustesRecursos = Dados.contabilidade.v1.ajustesRecursos;
filtroAjustesRecursos = "recursoOrigem.id = $recurso or recursoDestino.id = $recurso"
dadosAjustesRecursos = fonteAjustesRecursos.busca(criterio: filtroAjustesRecursos,campos: "entidade(nome), exercicio(ano)")
for (itemAjustesRecursos in dadosAjustesRecursos) {  
	resultado += "Recurso " + numeroRecurso +" consta nos ajustes de recursos no Tesouraria (Executando >> Processos >> Ajustes de recursos). Entidade " + itemAjustesRecursos.entidade.nome + " e para o exercício " + itemAjustesRecursos.exercicio.ano + ".\n"
}

fonteDesmembramentoReceitaRecurso = Dados.contabilidade.v1.desmembramentoReceitaRecurso;
filtroDesmembramentoReceitaRecurso = "recurso.id = $recurso"
dadosDesmembramentoReceitaRecurso = fonteDesmembramentoReceitaRecurso.busca(criterio: filtroDesmembramentoReceitaRecurso,campos: "desmembramentoReceita(entidade(nome), exercicio(ano))")
for (itemDesmembramentoReceitaRecurso in dadosDesmembramentoReceitaRecurso) {
	resultado += "Recurso " + numeroRecurso +" consta nos desmembramentos de receitas no Contábil (Administrando >> Cadastros auxiliares >> Desmembramentos de Receitas). Entidade " + itemDesmembramentoReceitaRecurso.desmembramentoReceita.entidade.nome + " e para o exercício " + itemDesmembramentoReceitaRecurso.desmembramentoReceita.exercicio.ano + ".\n"
}

fonteDesmembramentoReceitaDeducaoRecurso = Dados.contabilidade.v1.desmembramentoReceitaDeducaoRecurso;
filtroDesmembramentoReceitaDeducaoRecurso = "recurso.id = $recurso"
dadosDesmembramentoReceitaDeducaoRecurso = fonteDesmembramentoReceitaDeducaoRecurso.busca(criterio: filtroDesmembramentoReceitaDeducaoRecurso,campos: "desmembramentoReceitaDeducao(desmembramentoReceita(entidade(nome), exercicio(ano)))")
for (itemDesmembramentoReceitaDeducaoRecurso in dadosDesmembramentoReceitaDeducaoRecurso) { 
	resultado += "Recurso " + numeroRecurso +" consta nas deduções dos desmembramentos de receitas no Contábil (Administrando >> Cadastros auxiliares >> Desmembramentos de Receitas). Entidade " + itemDesmembramentoReceitaDeducaoRecurso.desmembramentoReceitaDeducao.desmembramentoReceita.entidade.nome + " e para o exercício " + itemDesmembramentoReceitaDeducaoRecurso.desmembramentoReceitaDeducao.desmembramentoReceita.exercicio.ano + ".\n"
}

fonteProgramacaoFinanceiraDespesaLoa = Dados.contabilidade.v1.programacaoFinanceiraDespesaLoa;
filtroProgramacaoFinanceiraDespesaLoa = "recurso.id = $recurso"
dadosProgramacaoFinanceiraDespesaLoa = fonteProgramacaoFinanceiraDespesaLoa.busca(criterio: filtroProgramacaoFinanceiraDespesaLoa,campos: "despesa(entidade(nome), loa(exercicio(ano))),despesa(id,numero)")
despesa = 0
for (itemProgramacaoFinanceiraDespesaLoa in dadosProgramacaoFinanceiraDespesaLoa) { 
    if(itemProgramacaoFinanceiraDespesaLoa.despesa.id == despesa)continue
	resultado += "Recurso " + numeroRecurso +" consta na programação financeira da despesa no Contábil (Executando >> Programação financeira >> Despesas). Entidade " + itemProgramacaoFinanceiraDespesaLoa.despesa.entidade.nome + ", exercício " + itemProgramacaoFinanceiraDespesaLoa.despesa.loa.exercicio.ano + " e despesa " + itemProgramacaoFinanceiraDespesaLoa.despesa.numero + ".\n"
	despesa = itemProgramacaoFinanceiraDespesaLoa.despesa.id
}

fonteProgramacaoFinanceiraReceitaLoa = Dados.contabilidade.v1.programacaoFinanceiraReceitaLoa;
filtroProgramacaoFinanceiraReceitaLoa = "recurso.id = $recurso"
dadosProgramacaoFinanceiraReceitaLoa = fonteProgramacaoFinanceiraReceitaLoa.busca(criterio: filtroProgramacaoFinanceiraReceitaLoa,campos: "receita(entidade(nome), loa(exercicio(ano)), id, numero)")
receita = 0
for (itemProgramacaoFinanceiraReceitaLoa in dadosProgramacaoFinanceiraReceitaLoa) { 
	if(itemProgramacaoFinanceiraReceitaLoa.receita.id == receita)continue
	resultado += "Recurso " + numeroRecurso +" consta na programação financeira da receita no Contábil (Executando >> Programação financeira >> Receita). Entidade " + itemProgramacaoFinanceiraReceitaLoa.receita.entidade.nome + ", exercício " + itemProgramacaoFinanceiraReceitaLoa.receita.loa.exercicio.ano + " e despesa " + itemProgramacaoFinanceiraReceitaLoa.receita.numero + ".\n"
	receita = itemProgramacaoFinanceiraReceitaLoa.receita.id
}

fonteRetencoesExercicios = Dados.contabilidade.v1.retencoesExercicios;
filtroRetencoesExercicios = "administracaoRecurso.recurso.id = $recurso"
dadosRetencoesExercicios = fonteRetencoesExercicios.busca(criterio: filtroRetencoesExercicios,campos: "entidade(nome), exercicio(ano)")
for (itemRetencoesExercicios in dadosRetencoesExercicios) { 
	resultado += "Recurso " + numeroRecurso +" consta nas retenções no Contábil (Administrando >> Controle >> Retenções). Entidade " + itemRetencoesExercicios.entidade.nome + " e para o exercício " + itemRetencoesExercicios.exercicio.ano + ".\n"
}

fonteReceitasExtrasExercicio = Dados.contabilidade.v1.recursos.receitasExtrasExercicio;
filtroReceitasExtrasExercicio = "recurso.id = $recurso"
dadosReceitasExtrasExercicio = fonteReceitasExtrasExercicio.busca(criterio: filtroReceitasExtrasExercicio,campos: "receitaExtraExercicio(entidade(nome), exercicio(ano))")
for (itemReceitasExtrasExercicio in dadosReceitasExtrasExercicio) { 
	resultado += "Recurso " + numeroRecurso +" consta nas receitas extras no Contábil (Administrando >> Controle >> Receitas Extraorçamentárias). Entidade " + itemReceitasExtrasExercicio.receitaExtraExercicio.entidade.nome + " e para o exercício " + itemReceitasExtrasExercicio.receitaExtraExercicio.exercicio.ano + ".\n"
}

fonteMovimentacoesRecursos = Dados.contabilidade.v1.movimentacoesRecursos;
filtroMovimentacoesRecursos = "recurso.id = $recurso"
dadosMovimentacoesRecursos = fonteMovimentacoesRecursos.busca(criterio: filtroMovimentacoesRecursos,campos: "entidade(nome), exercicio(ano),tipoRegistro,data")
for (itemMovimentacoesRecursos in dadosMovimentacoesRecursos) { 
	resultado += "Recurso " + numeroRecurso +" consta nas movimentações de " +itemMovimentacoesRecursos.tipoRegistro.description +" na data "+  itemMovimentacoesRecursos.data.format("yyyy-MM-dd")+ ". Entidade " + itemMovimentacoesRecursos.entidade.nome + " e para o exercício " + itemMovimentacoesRecursos.exercicio.ano + ".\n"
}

fonteMovimentacaoContabilDespesa = Dados.contabilidade.v1.movimentacaoContabilDespesa;
filtroMovimentacaoContabilDespesa = "recursoDespesa.id = $recurso"
dadosMovimentacaoContabilDespesa = fonteMovimentacaoContabilDespesa.busca(criterio: filtroMovimentacaoContabilDespesa,campos: "exercicio(ano), entidade(nome), tipoRegistro,dataMovimentacao")
tipo = ""
data = "1800-01-01"
for (itemMovimentacaoContabilDespesa in dadosMovimentacaoContabilDespesa) { 
    if(tipo == itemMovimentacaoContabilDespesa.tipoRegistro && data == itemMovimentacaoContabilDespesa.dataMovimentacao.format("yyyy-MM-dd")){continue}
	resultado += "Recurso " + numeroRecurso +" consta nas movimentações de " +itemMovimentacaoContabilDespesa.tipoRegistro +" na data "+  itemMovimentacaoContabilDespesa.dataMovimentacao.format("yyyy-MM-dd")+ ". Entidade " + itemMovimentacaoContabilDespesa.entidade.nome + " e para o exercício " + itemMovimentacaoContabilDespesa.exercicio.ano + ".\n"
	tipo = itemMovimentacaoContabilDespesa.tipoRegistro
    data = itemMovimentacaoContabilDespesa.dataMovimentacao.format("yyyy-MM-dd")
}


fonteRelacionamentoEncargoFolha = Dados.contabilidade.v1.relacionamentoEncargoFolha;
filtroRelacionamentoEncargoFolha = "recurso.id = $recurso"
dadosRelacionamentoEncargoFolha = fonteRelacionamentoEncargoFolha.busca(criterio: filtroRelacionamentoEncargoFolha,campos: "exercicio(ano), configuracao(entidade(nome)),encargo.descricao", ordenacao: "encargo.descricao asc")
encargo = ""
for (itemRelacionamentoEncargoFolha in dadosRelacionamentoEncargoFolha) { 
	if(encargo != itemRelacionamentoEncargoFolha.encargo.descricao){
  		resultado += "Recurso " + numeroRecurso +" consta nas configurações de Encargos e relacionamentos da folha no Contábil (Executando >> Despesa >> Empenhos >> Solicitações de folha de pagamento >> Configurar >> Encargos e relacionamentos >> Relacionamentos). Entidade " + itemRelacionamentoEncargoFolha.configuracao.entidade.nome + ", exercício " + itemRelacionamentoEncargoFolha.exercicio.ano + " e encargo e relacionamento '" + itemRelacionamentoEncargoFolha.encargo.descricao + "'.\n"
    	encargo = itemRelacionamentoEncargoFolha.encargo.descricao
  	}
} 

fonteRelacionamentoDespesaEventoFolha = Dados.contabilidade.v1.relacionamentoDespesaEventoFolha;
filtroRelacionamentoDespesaEventoFolha = "recurso.id = $recurso"
dadosRelacionamentoDespesaEventoFolha = fonteRelacionamentoDespesaEventoFolha.busca(criterio: filtroRelacionamentoDespesaEventoFolha,campos: "exercicio(ano), configuracao(entidade(nome)),organizador.descricao", ordenacao: "organizador.descricao asc")
organizador = ""
for (itemRelacionamentoDespesaEventoFolha in dadosRelacionamentoDespesaEventoFolha) { 
	if(organizador != itemRelacionamentoDespesaEventoFolha.organizador.descricao){	
    	resultado += "Recurso " + numeroRecurso +" consta nas configurações de Organizadores e relacionamentos da folha no Contábil (Executando >> Despesa >> Empenhos >> Solicitações de folha de pagamento >> Configurar >> Organizadores e relacionamentos >> Relacionamentos). Entidade " + itemRelacionamentoDespesaEventoFolha.configuracao.entidade.nome + ", exercício " + itemRelacionamentoDespesaEventoFolha.exercicio.ano + " e organizadore e relacionamento '" + itemRelacionamentoDespesaEventoFolha.organizador.descricao + "'.\n"
		organizador = itemRelacionamentoDespesaEventoFolha.organizador.descricao
    }
}

fonteTransferencias = Dados.contabilidade.v1.transferencias;
filtroTransferencias = "recurso.id = $recurso"
dadosTransferencias = fonteTransferencias.busca(criterio: filtroTransferencias,campos: "entidade(nome), exercicio(ano),data")
for (itemTransferencias in dadosTransferencias) { 
	resultado += "Recurso " + numeroRecurso +" consta nas transferências bancárias no Tesouraria (Executando >> Bancários >> Transferências). Entidade " + itemTransferencias.entidade.nome + " e para a data " +itemTransferencias.data.format("yyyy-MM-dd")+ ".\n"
}


/*
select 'empenhos_integr_pagamentos_antecipados' as tabela, i_recursos as id_recursos from ctb_owner.empenhos_integr_pagamentos_antecipados union all
select 'despesas_extras_integr_folha_detalhe' as tabela, i_recursos as id_recursos from ctb_owner.despesas_extras_integr_folha_detalhe union all
 

select 'despesas_consorcios' as tabela, i_recursos as id_recursos from ctb_owner.despesas_consorcios union all 
 select 'despesas_ldo' as tabela, i_recursos as id_recursos from ctb_owner.despesas_ldo union all
 select 'despesas_loa' as tabela, i_recursos as id_recursos from ctb_owner.despesas_loa union all
 select 'despesas_ppa' as tabela, i_recursos as id_recursos from ctb_owner.despesas_ppa union all 
 select 'gestoes_banc_analit_falhas' as tabela, i_recursos as id_recursos from ctb_owner.gestoes_banc_analit_falhas union all
 select 'gestoes_banc_analiticas' as tabela, i_recursos as id_recursos from ctb_owner.gestoes_banc_analiticas union all
 select 'hist_despesas_ldo' as tabela, i_recursos as id_recursos from ctb_owner.hist_despesas_ldo union all
 select 'hist_despesas_loa' as tabela, i_recursos as id_recursos from ctb_owner.hist_despesas_loa union all
 select 'hist_despesas_ppa' as tabela, i_recursos as id_recursos from ctb_owner.hist_despesas_ppa union all
 select 'hist_rec_dedu_receitas_ldo' as tabela, i_recursos as id_recursos from ctb_owner.hist_rec_dedu_receitas_ldo union all
 select 'hist_rec_dedu_receitas_loa' as tabela, i_recursos as id_recursos from ctb_owner.hist_rec_dedu_receitas_loa union all
 select 'hist_rec_dedu_receitas_ppa' as tabela, i_recursos as id_recursos from ctb_owner.hist_rec_dedu_receitas_ppa union all
 select 'hist_receitas_ldo' as tabela, i_recursos as id_recursos from ctb_owner.hist_receitas_ldo union all
 select 'hist_receitas_loa' as tabela, i_recursos as id_recursos from ctb_owner.hist_receitas_loa union all
 select 'hist_receitas_ppa' as tabela, i_recursos as id_recursos from ctb_owner.hist_receitas_ppa union all
 select 'hist_recursos_despesas_ldo' as tabela, i_recursos as id_recursos from ctb_owner.hist_recursos_despesas_ldo union all
 select 'hist_recursos_despesas_loa' as tabela, i_recursos as id_recursos from ctb_owner.hist_recursos_despesas_loa union all
 select 'hist_recursos_despesas_ppa' as tabela, i_recursos as id_recursos from ctb_owner.hist_recursos_despesas_ppa union all
 select 'hist_recursos_receitas_ldo' as tabela, i_recursos as id_recursos from ctb_owner.hist_recursos_receitas_ldo union all
 select 'hist_recursos_receitas_loa' as tabela, i_recursos as id_recursos from ctb_owner.hist_recursos_receitas_loa union all
 select 'hist_recursos_receitas_ppa' as tabela, i_recursos as id_recursos from ctb_owner.hist_recursos_receitas_ppa union all
 select 'hist_transferencias_ldo' as tabela, i_recursos as id_recursos from ctb_owner.hist_transferencias_ldo union all
 select 'hist_transferencias_loa' as tabela, i_recursos as id_recursos from ctb_owner.hist_transferencias_loa union all 
 select 'mov_rec_orc' as tabela, i_recursos as id_recursos from ctb_owner.mov_rec_orc union all
 select 'mov_recursos' as tabela, i_recursos as id_recursos from ctb_owner.mov_recursos union all
 select 'propostas_recu_ded_rec_ppa' as tabela, i_recursos as id_recursos from ctb_owner.propostas_recu_ded_rec_ppa union all
 select 'propostas_recur_rece_ppa' as tabela, i_recursos as id_recursos from ctb_owner.propostas_recur_rece_ppa union all
 select 'rec_deducoes_receitas_ldo' as tabela, i_recursos as id_recursos from ctb_owner.rec_deducoes_receitas_ldo union all
 select 'rec_deducoes_receitas_loa' as tabela, i_recursos as id_recursos from ctb_owner.rec_deducoes_receitas_loa union all
 select 'rec_deducoes_receitas_ppa' as tabela, i_recursos as id_recursos from ctb_owner.rec_deducoes_receitas_ppa union all
 select 'receitas_ldo' as tabela, i_recursos as id_recursos from ctb_owner.receitas_ldo union all
 select 'receitas_loa' as tabela, i_recursos as id_recursos from ctb_owner.receitas_loa union all
 select 'receitas_ppa' as tabela, i_recursos as id_recursos from ctb_owner.receitas_ppa
 select 'recursos_anulacoes_lanc_receitas' as tabela, i_recursos as id_recursos from ctb_owner.recursos_anulacoes_lanc_receitas union all
 select 'recursos_ded_anl_arr_orc' as tabela, i_recursos as id_recursos from ctb_owner.recursos_ded_anl_arr_orc union all
 select 'recursos_deducoes_arr_orc' as tabela, i_recursos as id_recursos from ctb_owner.recursos_deducoes_arr_orc union all
 select 'recursos_despesas_ldo' as tabela, i_recursos as id_recursos from ctb_owner.recursos_despesas_ldo union all
 select 'recursos_despesas_loa' as tabela, i_recursos as id_recursos from ctb_owner.recursos_despesas_loa union all
 select 'recursos_despesas_ppa' as tabela, i_recursos as id_recursos from ctb_owner.recursos_despesas_ppa union all 
 select 'recursos_documentos_pagavel' as tabela, i_recursos as id_recursos from ctb_owner.recursos_documentos_pagavel
 select 'recursos_empenhos_exercicio' as tabela, i_recursos as id_recursos from ctb_owner.recursos_empenhos_exercicio union all
 select 'recursos_lancto_receita' as tabela, i_recursos as id_recursos from ctb_owner.recursos_lancto_receita union all
 select 'recursos_rec_anl_arr_orc' as tabela, i_recursos as id_recursos from ctb_owner.recursos_rec_anl_arr_orc union all
 select 'recursos_receitas_arr_orc' as tabela, i_recursos as id_recursos from ctb_owner.recursos_receitas_arr_orc union all
 select 'recursos_receitas_devoluc' as tabela, i_recursos as id_recursos from ctb_owner.recursos_receitas_devoluc union all
 select 'recursos_receitas_ldo' as tabela, i_recursos as id_recursos from ctb_owner.recursos_receitas_ldo union all
 select 'recursos_receitas_loa' as tabela, i_recursos as id_recursos from ctb_owner.recursos_receitas_loa union all
 select 'recursos_receitas_ppa' as tabela, i_recursos as id_recursos from ctb_owner.recursos_receitas_ppa union all
 select 'transferencias_ldo' as tabela, i_recursos as id_recursos from ctb_owner.transferencias_ldo union all
 select 'transferencias_loa' as tabela, i_recursos as id_recursos from ctb_owner.transferencias_loa*/

//imprimir resultado

if(resultado == ""){
	resultado += "Esta consulta não encontrou informações. Certifique-se de conferir os cadastros abaixo, se possuem movimentação para o recurso " + numeroRecurso +":\n\nReceitas do PPA no Planejamento\nReceitas da LDO no Planejamento\nReceitas da LOA no Planejamento\nDespesas do PPA no Planejamento\nDespesas da LDO noPlanejamento\nDespesas da LOA no Planejamento\nEmpenhos no Contábil\nDespesas Extras no Contábil\nAlterações Orçamentárias da Despesa no Contábil\nBloqueios no Contábil\nSolicitações de empenhos ainda pendentes Orçamentárias no Contábil\nArrecadações Orçamentárias no Contábil\nLançamentos de receita no Contábil\nAlterações Orçamentárias da Receita no Contábil\nTransferências bancárias no Tesouraria\nSaldo Inicial no Gestão bancária no Tesouraria\nAplicação no Gestão bancária no Tesouraria\nResgate no Gestão bancária no Tesouraria\nDepósito no Gestão bancária no Tesouraria\nSaque no Gestão bancária no Tesouraria\nAjuste no Gestão bancária no Tesouraria\nSaldo Inicial em dinheiro no Tesouraria\n\nSe mesmo conferindo todos os cadastros acima, ainda existir impedimento na exclusão do recurso, entre em contato com a Betha Sistemas."
} 

arq = Arquivo.novo('Resultado.txt','txt')
arq.escrever(resultado)
Resultado.arquivo(arq)