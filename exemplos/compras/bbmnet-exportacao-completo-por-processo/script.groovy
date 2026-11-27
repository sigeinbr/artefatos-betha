arquivoBBMArquivoCompleto = Arquivo.novo('BBMArquivoCompleto.IMP', 'csv', [delimitador: '|'])

/********************************************************************************************************************************
	PARÂMETROS E VARIÁVEIS
********************************************************************************************************************************/
p_anoProcesso	 	 = parametros.p_anoProcesso.valor;
p_numeroProcesso 	 = parametros.p_numeroProcesso.valor;
p_icmsIpi 		 	 = parametros.p_icmsIpi.selecionado.valor;
p_icmsIpiDest	 	 = parametros.p_icmsIpiDest.selecionado.valor;
p_aliquotaICMS	 	 = parametros.p_aliquotaICMS.valor;
p_tipoICMS		 	 = parametros.p_tipoICMS.selecionado.valor;
p_exigeMarca	 	 = parametros.p_exigeMarca.selecionado.valor;
p_anexarArquivos 	 = parametros.p_anexarArquivos.selecionado.valor;
p_divulgarPreco		 = parametros.p_divulgarPreco.selecionado.valor;
p_quantidadeDecimais = parametros.p_quantidadeDecimais.valor;
p_variacaoMinima	 = parametros.p_variacaoMinima.valor;

delimitador 	= "|";
pularLinha		= "\r";

/********************************************************************************************************************************
	FUNÇÕES GLOBAIS
********************************************************************************************************************************/
delimitaCaracteresDescricao = { desc ->
  desc = desc.substituir("\n", "");
  desc = desc.substituir("\r","");
  desc = desc.esquerda(300);
  
  retornar desc;
}

descricaoTecnica = { desc ->
  desc = desc.substituir("\n","");
  desc = desc.substituir("\r","");
  desc = desc.substituir("\n","");
  desc = desc.substituir("\r","");
  desc = desc.substituir("\n","");
  desc = desc.substituir("\r","");
  desc = desc.substituir("\n","");
  desc = desc.substituir("\r","");
  desc = desc.substituir("\t"," ");
  
  retornar desc;
}

retornarValorBBMNET = { valor ->
  moldado = valor.toString();
  moldado = moldado.substituir(",", "");
  moldado = moldado.substituir(".", ",");
  retornar moldado;
}

retornaIDUnidadeBBMNET = { unidadeMedida ->
  
  codigoUnidade = 0;
  
  unidadeMedida = unidadeMedida.maiusculo();
  
  se((unidadeMedida == "UNIDADE") || (unidadeMedida == "UNIDADES")){
  	codigoUnidade = 5;
  }
  
  se((unidadeMedida == "LITRO") || (unidadeMedida == "LITROS")){
    codigoUnidade = 1;
  }
  
  se((unidadeMedida == "ESTOJO") || (unidadeMedida == "ESTOJOS")){
    codigoUnidade = 72;
  }
  
  se((unidadeMedida == "COMPRIMIDO") || (unidadeMedida == "COMPRIMIDOS")){
    codigoUnidade = 27;
  }
  
  se((unidadeMedida == "AMPOLA") || (unidadeMedida == "AMPOLAS")){
    codigoUnidade = 31;
  }
  
  se((unidadeMedida == "POTE") || (unidadeMedida == "POTES")){
    codigoUnidade = 192;
  }
  
  se((unidadeMedida == "FRASCO") || (unidadeMedida == "FRASCOS")){
    codigoUnidade = 232;
  }
  
  se((unidadeMedida == "METRO") || (unidadeMedida == "METROS")){
    codigoUnidade = 2;
  }
  
  se((unidadeMedida == "QUILOGRAMA") || (unidadeMedida == "QUILOGRAMAS")){
    codigoUnidade = 3;
  }
  
  se((unidadeMedida == "KILOGRAMA") || (unidadeMedida == "KILOGRAMAS")){
    codigoUnidade = 3;
  }
  
  se((unidadeMedida == "TONELADA") || (unidadeMedida == "TONELADAS")){
    codigoUnidade = 4;
  }
  
  se((unidadeMedida == "CAIXA") || (unidadeMedida == "CAIXAS") || (unidadeMedida == "CAX")){
    codigoUnidade = 6;
  }
  
  se((unidadeMedida == "PEÇA") || (unidadeMedida == "PEÇAS")){
    codigoUnidade = 7;
  }
  
  se((unidadeMedida == "RESMA") || (unidadeMedida == "RESMAS")){
    codigoUnidade = 8;
  }
  
  se((unidadeMedida == "CARTELA") || (unidadeMedida == "CARTELAS")){
    codigoUnidade = 9;
  }
  
  se((unidadeMedida == "ROLO") || (unidadeMedida == "ROLOS")){
    codigoUnidade = 19;
  }
  
  se((unidadeMedida == "SACA") || (unidadeMedida == "SACAS")){
    codigoUnidade = 10;
  }
  
  se((unidadeMedida == "ARROBA") || (unidadeMedida == "ARROBAS")){
    codigoUnidade = 11;
  }
  
  se((unidadeMedida == "DEZENA") || (unidadeMedida == "DEZENAS")){
    codigoUnidade = 12;
  }
  
  se(unidadeMedida == "PAR"){
    codigoUnidade = 13;
  }
  
  se(unidadeMedida == "GALÃO"){
    codigoUnidade = 15;
  }
  
  se(unidadeMedida == "TUBO"){
    codigoUnidade = 16;
  }
  
  se((unidadeMedida == "PACOTE") || (unidadeMedida == "PACOTES")){
    codigoUnidade = 17;
  }
  
  se((unidadeMedida == "CONJUNTO") || (unidadeMedida == "CONJUNTOS")){
    codigoUnidade = 35;
  }
  
  retornar codigoUnidade;
}

tipoParticipacao = { tipoPart -> 
  se(tipoPart == "LIVRE"){
  	tipoPart = "Ampla Participação";
  }senao{
    se(tipoPart == "RESERVADA_MPES"){
      tipoPart = "Diferenciado Para ME/EPP/COOP (cota 25%)";
    }senao{
      se(tipoPart = "EXCLUSIVA_MPES"){
        tipoPart = "Participação Exclusiva ME/EPP/COOP"
      }senao{
        tipoPart = "ND";
      }
    }
  }
  
  retornar tipoPart;
}

/********************************************************************************************************************************
	BUSCANDO INFORMAÇÕES/MONTANDO ARQUIVO
********************************************************************************************************************************/

fonteItens = Dados.compras.v1.processosAdministrativos.itens;

criterioProcessoID  = " configuracao.processoAdministrativo.numeroProcesso = "+parametros.p_numeroProcesso.valor;
criterioProcessoID += " and configuracao.processoAdministrativo.parametroExercicio.exercicio = "+parametros.p_anoProcesso.valor;

camposItensProcesso = "quantidade, total, numero, tipoParticipacao, material.codigoMaterial, materialEspecificacao(descricaoCompleta, unidadeMedida(nome, simbolo))";

dadosItens = fonteItens.busca(campos: camposItensProcesso, criterio: criterioProcessoID)

percorrer (dadosItens) { itemItens ->

  numeroItem   = itemItens.numero;
  codigo       = "00000";
  codigoEntida = itemItens.material.codigoMaterial;
  descricao    = delimitaCaracteresDescricao(itemItens.materialEspecificacao.descricaoCompleta);
  descricaoTec = descricaoTecnica(itemItens.materialEspecificacao.descricaoCompleta);
  quantidade   = retornarValorBBMNET(itemItens.quantidade);
  unidadeDesc  = itemItens.materialEspecificacao.unidadeMedida.nome;
  codUnidade   = retornaIDUnidadeBBMNET(unidadeDesc);
  valorTotal   = retornarValorBBMNET(itemItens.total);
  precoRef	   = retornarValorBBMNET((itemItens.total/itemItens.quantidade));
  tipoPartici  = tipoParticipacao(itemItens.tipoParticipacao);
  observacao   = "ND"; 
  
  arquivoBBMArquivoCompleto.escrever(numeroItem);
  arquivoBBMArquivoCompleto.escrever(numeroItem);
  arquivoBBMArquivoCompleto.escrever(codigo);
  arquivoBBMArquivoCompleto.escrever(codigoEntida);
  arquivoBBMArquivoCompleto.escrever(descricao);
  arquivoBBMArquivoCompleto.escrever(descricaoTec);
  arquivoBBMArquivoCompleto.escrever(quantidade);
  arquivoBBMArquivoCompleto.escrever(unidadeDesc);
  arquivoBBMArquivoCompleto.escrever(codUnidade);
  arquivoBBMArquivoCompleto.escrever(precoRef);
  arquivoBBMArquivoCompleto.escrever(valorTotal);
  arquivoBBMArquivoCompleto.escrever(observacao);
  arquivoBBMArquivoCompleto.escrever(p_icmsIpi);
  arquivoBBMArquivoCompleto.escrever(p_icmsIpiDest);
  arquivoBBMArquivoCompleto.escrever(p_aliquotaICMS);
  arquivoBBMArquivoCompleto.escrever(p_tipoICMS);
  arquivoBBMArquivoCompleto.escrever(p_exigeMarca);
  arquivoBBMArquivoCompleto.escrever(p_anexarArquivos);
  arquivoBBMArquivoCompleto.escrever(p_divulgarPreco);
  arquivoBBMArquivoCompleto.escrever(p_quantidadeDecimais);
  arquivoBBMArquivoCompleto.escrever(retornarValorBBMNET(p_variacaoMinima));
  arquivoBBMArquivoCompleto.escrever(tipoPartici);
  arquivoBBMArquivoCompleto.novaLinha();
  
}

Resultado.arquivo(arquivoBBMArquivoCompleto);




