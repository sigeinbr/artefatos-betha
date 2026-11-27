arquivoBBMArquivo = Arquivo.novo('BBMArquivo.IMP', 'csv', [delimitador:'|'])
 
contador = 0;

/* Header */
criterioProcessoID  = " numeroProcesso = "+parametros.p_numeroProcesso.valor;
criterioProcessoID += " and parametroExercicio.exercicio = "+parametros.p_anoProcesso.valor;
fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: criterioProcessoID, campos: "id, entidade(nome), parametroExercicio(exercicio), numeroProcesso, anoProtocolo, dataProcesso, numeroProcessoFiltro, formaContratacao(numeroSequencial, anoSequencial)")

percorrer (dadosProcessosAdministrativos) { itemProcessosAdministrativos ->
 
  se(contador == 0){
    
    numeroProcesso = item.formaContratacao.numeroSequencial+"/"+item.formaContratacao.anoSequencial;
    dataProcDia = item.dataProcesso.dia;
    dataProcMes = item.dataProcesso.mes;
    dataProcAno = item.dataProcesso.ano;
    numProc = item.numeroProcesso;
    anoProt = item.dataProcesso.ano;
    id = item.id;
    
    se(dataProcDia < 10){
    	dataProc = "0"+dataProcDia;
    }senao{
    	dataProc = ""+dataProcDia;
    }
    
    se(dataProcMes < 10){
    	dataProc += "/0"+dataProcMes;
    }senao{
    	dataProc += "/"+dataProcMes;
    } 
    
    dataProc += "/"+dataProcAno; 
    
  	arquivoBBMArquivo.escrever("1")
    arquivoBBMArquivo.escrever(item.numeroProcesso)
    arquivoBBMArquivo.escrever(item.parametroExercicio.exercicio)
    arquivoBBMArquivo.escrever(numeroProcesso)
    arquivoBBMArquivo.escrever(item.entidade.nome);
    arquivoBBMArquivo.escrever("0");
    arquivoBBMArquivo.escrever("0");
    arquivoBBMArquivo.novaLinha();
  }
  
  contador++
  	
}

/* Lotes BBMNET */
criterioProcessoID = "configuracao.processoAdministrativo.id = "+id;
fonteItens = Dados.compras.v1.processosAdministrativos.itens;
dadosItens = fonteItens.busca(criterio: criterioProcessoID, campos: "entidade(bairro, endereco, numero, complemento, nomeMunicipio), configuracao(processoAdministrativo(id))")

percorrer (dadosItens) { itemItens ->
  
  nomeLote = "LOTE No. "+contador
  endereco = item.entidade.endereco + " " + item.entidade.numero + " - " + item.entidade.bairro + ", " + item.entidade.nomeMunicipio
  
  arquivoBBMArquivo.escrever("2")
  arquivoBBMArquivo.escrever(numProc)
  arquivoBBMArquivo.escrever(anoProt)
  arquivoBBMArquivo.escrever(contador)
  arquivoBBMArquivo.escrever(nomeLote);
  arquivoBBMArquivo.escrever(endereco);
  arquivoBBMArquivo.escrever(dataProc);
  arquivoBBMArquivo.escrever("CON. EDITAL");
  arquivoBBMArquivo.novaLinha();
  contador++
}

contador = 1;

/* ITENS layout BBMNET */
criterioProcessoID = "configuracao.processoAdministrativo.id = "+id;
fonteItens = Dados.compras.v1.processosAdministrativos.itens;
dadosItens = fonteItens.busca(criterio: criterioProcessoID, campos: "quantidade, material(descricao, unidadeMedida(simbolo, nome)), total")

percorrer (dadosItens) { itemItens ->
  
  valorUnitario = item.total/item.quantidade;
  descricao = item.material.descricao.substituir("\n", "");
  descricao = descricao.substituir("\r","");
  descricao = descricao.esquerda(300);
  
  unidadeMedida = item.material.unidadeMedida.nome;
  unidadeMedida = unidadeMedida.maiusculo();
  
  se((unidadeMedida == "UNIDADE") || (unidadeMedida == "UNIDADES")){
  	unidadeMedida = "Un";
  }
  
  se((unidadeMedida == "LITRO") || (unidadeMedida == "LITROS")){
    unidadeMedida = "L";
  }
  
  se((unidadeMedida == "ESTOJO") || (unidadeMedida == "ESTOJOS")){
    unidadeMedida = "EST";
  }
  
  se((unidadeMedida == "COMPRIMIDO") || (unidadeMedida == "COMPRIMIDOS")){
    unidadeMedida = "CP";
  }
  
  se((unidadeMedida == "AMPOLA") || (unidadeMedida == "AMPOLAS")){
    unidadeMedida = "Am";
  }
  
  se((unidadeMedida == "POTE") || (unidadeMedida == "POTES")){
    unidadeMedida = "POT";
  }
  
  se((unidadeMedida == "FRASCO") || (unidadeMedida == "FRASCOS")){
    unidadeMedida = "FRA";
  }
  
  se((unidadeMedida == "METRO") || (unidadeMedida == "METROS")){
    unidadeMedida = "M";
  }
  
  se((unidadeMedida == "QUILOGRAMA") || (unidadeMedida == "QUILOGRAMAS")){
    unidadeMedida = "Kg";
  }
  
  se((unidadeMedida == "KILOGRAMA") || (unidadeMedida == "KILOGRAMAS")){
    unidadeMedida = "Kg";
  }
  
  se((unidadeMedida == "TONELADA") || (unidadeMedida == "TONELADAS")){
    unidadeMedida = "T";
  }
  
  se((unidadeMedida == "CAIXA") || (unidadeMedida == "CAIXAS") || (unidadeMedida == "CAX")){
    unidadeMedida = "Cx";
  }
  
  se((unidadeMedida == "PEÇA") || (unidadeMedida == "PEÇAS")){
    unidadeMedida = "Pç";
  }
  
  se((unidadeMedida == "RESMA") || (unidadeMedida == "RESMAS")){
    unidadeMedida = "Rm";
  }
  
  se((unidadeMedida == "CARTELA") || (unidadeMedida == "CARTELAS")){
    unidadeMedida = "Ctl";
  }
  
  se((unidadeMedida == "ROLO") || (unidadeMedida == "ROLOS")){
    unidadeMedida = "Rl";
  }
  
  se((unidadeMedida == "SACA") || (unidadeMedida == "SACAS")){
    unidadeMedida = "Sc";
  }
  
  se((unidadeMedida == "ARROBA") || (unidadeMedida == "ARROBAS")){
    unidadeMedida = "@";
  }
  
  se((unidadeMedida == "DEZENA") || (unidadeMedida == "DEZENAS")){
    unidadeMedida = "Dz";
  }
  
  se(unidadeMedida == "PAR"){
    unidadeMedida = "Par";
  }
  
  se(unidadeMedida == "GALÃO"){
    unidadeMedida = "Gal";
  }
  
  se(unidadeMedida == "TUBO"){
    unidadeMedida = "Tub";
  }
  
  se((unidadeMedida == "PACOTE") || (unidadeMedida == "PACOTES")){
    unidadeMedida = "Pac";
  }
  
  arquivoBBMArquivo.escrever("3");
  arquivoBBMArquivo.escrever(numProc);
  arquivoBBMArquivo.escrever(anoProt);
  arquivoBBMArquivo.escrever(contador);
  arquivoBBMArquivo.escrever("1");
  arquivoBBMArquivo.escrever(unidadeMedida);
  arquivoBBMArquivo.escrever(item.quantidade);
  arquivoBBMArquivo.escrever(valorUnitario);
  arquivoBBMArquivo.escrever(descricao);
  arquivoBBMArquivo.novaLinha();
  contador++
}

Resultado.arquivo(arquivoBBMArquivo)
