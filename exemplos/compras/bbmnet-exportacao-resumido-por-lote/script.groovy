arquivoBBMArquivo = Arquivo.novo('BBMArquivo.IMP', 'csv', [delimitador:'|'])
 
contador = 0;

/*Fonte de Lotes Para Segundo Registro*/
criterioLoteID  = " processoAdministrativo.numeroProcesso = "+parametros.p_numeroProcesso.valor;
criterioLoteID += " and processoAdministrativo.parametroExercicio.exercicio = "+parametros.p_anoProcesso.valor;
criterioLoteID += " and numeroLote in ( "+parametros.p_lote.valor +")";
fonteLotes = Dados.compras.v1.processosAdministrativos.lotes;
dadosLotes = fonteLotes.busca(criterio: criterioLoteID, campos: "entidade(nome, endereco, numero, nomeMunicipio, bairro), id, numeroLote, descricao, tipoParticipacao, processoAdministrativo(id, numeroProcesso, anoProtocolo, dataProcesso, formaContratacao(numeroSequencial, anoSequencial))")

percorrer (dadosLotes) { itemLotes ->
  
  se(contador == 0){
    /*Header*/
      
    processo = item.processoAdministrativo.formaContratacao.numeroSequencial+"/"+item.processoAdministrativo.formaContratacao.anoSequencial
    numeroProcesso = item.processoAdministrativo.numeroProcesso
    anoProcesso = item.processoAdministrativo.dataProcesso.ano
    endereco = item.entidade.endereco;
    endereco += " "+ item.entidade.numero;
    endereco += " - "+ item.entidade.bairro
    endereco += ", "+ item.entidade.nomeMunicipio
    id = item.id;
        
    arquivoBBMArquivo.escrever("1")
    arquivoBBMArquivo.escrever(item.processoAdministrativo.numeroProcesso)
    arquivoBBMArquivo.escrever(item.processoAdministrativo.dataProcesso.ano)
    arquivoBBMArquivo.escrever(processo)
    arquivoBBMArquivo.escrever(item.entidade.nome);
    arquivoBBMArquivo.escrever("0");
    arquivoBBMArquivo.escrever("0");
  	arquivoBBMArquivo.novaLinha();
  }
  
  /*LOTES*/
  
  descLote = "LOTE No. "+item.numeroLote
  dia = item.processoAdministrativo.dataProcesso.dia;
  mes = item.processoAdministrativo.dataProcesso.mes;
  ano = item.processoAdministrativo.dataProcesso.ano;
  	
  se(dia < 10){
    data = "0"+dia;
  }senao{
  	data = ""+dia;
  }
  
  se(mes < 10){
    data += "/0"+mes;
  }senao{
  	data += "/"+mes;
  }
  
  data += "/"+ano;
  
  arquivoBBMArquivo.escrever("2");
  arquivoBBMArquivo.escrever(item.processoAdministrativo.numeroProcesso)
  arquivoBBMArquivo.escrever(item.numeroLote)
  arquivoBBMArquivo.escrever(descLote)
  arquivoBBMArquivo.escrever(endereco)
  arquivoBBMArquivo.escrever(data)
  arquivoBBMArquivo.escrever("CON. EDITAL")
  arquivoBBMArquivo.novaLinha();
  contador++;
}

/*Fonte de Itens Para Terceiro Registro*/
//criterioLoteID = "id.processoAdministrativoLote.id = "+parametros.p_loteID.selecionado
criterioLoteID = "id.processoAdministrativoLote.id = "+id
fonteItens = Dados.compras.v1.processosAdministrativos.lotes.itens;
dadosItens = fonteItens.busca(criterio: criterioLoteID, campos: "id(processoAdministrativoLote(id, numeroLote), processoAdministrativoItem(material(descricaoCompleta, descricao, unidadeMedida(nome)), numero, percentual, total, quantidade, tipoParticipacao))")

percorrer (dadosItens) { itemItens ->
  
  valorUnitario = item.id.processoAdministrativoItem.total/item.id.processoAdministrativoItem.quantidade;
  descricao = item.id.processoAdministrativoItem.material.descricao;
  descricao = descricao.substituir("\n", "");
  descricao = descricao.substituir("\r","");
  descricao = descricao.esquerda(300);
  
  unidadeMedida = item.id.processoAdministrativoItem.material.unidadeMedida.nome;
  unidadeMedida = unidadeMedida.maiusculo();
  
  se((unidadeMedida == "UNIDADE") || (unidadeMedida == "UNIDADES")){
  	unidadeMedida = "Un";
  }
  
  se((unidadeMedida == "LITRO") || (unidadeMedida == "LITROS")){
    unidadeMedida = "L";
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
  
  se((unidadeMedida == "CAIXA") || (unidadeMedida == "CAIXAS")){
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
  
  se(unidadeMedida == "PACOTE"){
    unidadeMedida = "Pac";
  }
  
  arquivoBBMArquivo.escrever("3");
  arquivoBBMArquivo.escrever(numeroProcesso);
  arquivoBBMArquivo.escrever(anoProcesso);
  arquivoBBMArquivo.escrever(item.id.processoAdministrativoLote.numeroLote)
  arquivoBBMArquivo.escrever(item.id.processoAdministrativoItem.numero)
  arquivoBBMArquivo.escrever(unidadeMedida);
  arquivoBBMArquivo.escrever(item.id.processoAdministrativoItem.quantidade)
  arquivoBBMArquivo.escrever(valorUnitario);
  arquivoBBMArquivo.escrever(descricao);
  arquivoBBMArquivo.novaLinha();
  contador++;
}


Resultado.arquivo(arquivoBBMArquivo)
