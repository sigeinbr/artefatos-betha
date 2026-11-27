IMPRIMIR_SOMENTE_VENCEDORES = true;

criteriosPartNomes = 'processoAdministrativo.numeroProcesso = ' + parametros.numProcParametro.valor + ' and processoAdministrativo.parametroExercicio.exercicio = ' + parametros.anoProcParametro.valor;

partNomes = Dados.compras.v1.processosAdministrativos.participantes.busca(criterio: criteriosPartNomes, campos:'fornecedor.pessoa.nome, id')

camposLeituraItens = 'entidade(nome),participanteClassificacao(itemPropostaParticipante(participante(fornecedor(pessoa(cpfCnpj))))), participanteClassificacao(itemPropostaParticipante(participante(fornecedor(pessoa(nome))))),participanteClassificacao(itemPropostaParticipante(item(numero))),participanteClassificacao(itemPropostaParticipante(item(materialEspecificacao(descricao)))),participanteClassificacao(itemPropostaParticipante(item(materialEspecificacao(unidadeMedida(simbolo))))),participanteClassificacao(itemPropostaParticipante(quantidade)),participanteClassificacao(itemPropostaParticipante(marca)),participanteClassificacao(itemPropostaParticipante(valorUnitarioPercentual)),participanteClassificacao(itemPropostaParticipante(valorTotal)),processoAdministrativo(numeroProcesso),processoAdministrativo(dataProcesso), participanteClassificacao.classificacao,item.numero, processoAdministrativo.entidade.nome';

arquivoItensPropostas = Arquivo.novo('ItensPropostas.csv', 'csv', [delimitador:';'])

se(IMPRIMIR_SOMENTE_VENCEDORES) {
	criteriosListaItens = "participanteClassificacao.classificacao = 1 and participante.id = ";
} senao {
  criteriosListaItens = "participante.id = ";
}

contador = 0

percorrer(partNomes) {
  totalFornecedor = 0
  nomepart = item.fornecedor.pessoa.nome
  ehPrimeiraLinhaParticipante = true
  
  nomepart = nomepart.substituir("á","a").substituir("ã","a").substituir("é","e") .substituir("í","i").substituir("ó","o").substituir("õ","o").substituir("ú","u").substituir("ü","u").substituir("ç","c").substituir("À","A").substituir("Á","A").substituir("Ã","A").substituir("É","E").substituir("Í","I").substituir("Ó","O").substituir("Õ","O").substituir("Ú","U").substituir("Ç","C").substituir("Ü","U").substituir("\n","").substituir("m²","m2").substituir("M²","M2").substituir("m³","m3").substituir("M³","M3").substituir("â","a").substituir("Â","A").substituir("Ê","E").substituir("ê","e").substituir("ô","o").substituir("Ô","O").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","")

  percorrer( Dados.compras.v1.processosAdministrativos.participantes.itens.busca (criterio: criteriosListaItens + item.id, campos: camposLeituraItens, ordenacao: "id asc")) {
      
    se(ehPrimeiraLinhaParticipante && item.processoAdministrativo.entidade.nome == parametros.nomeEntidade.selecionado.valor) {
    	arquivoItensPropostas.escrever('Participante: ' + nomepart);
      arquivoItensPropostas.novaLinha();
      arquivoItensPropostas.escrever('Item;Descricao;Unidade;Quantidade;Marca;Valor Unitario;Valor Total')
      arquivoItensPropostas.novaLinha(); 
      ehPrimeiraLinhaParticipante = false;
    }
    
    cgc = item.participanteClassificacao.itemPropostaParticipante.participante.fornecedor.pessoa.cpfCnpj
    numeroItem = item.participanteClassificacao.itemPropostaParticipante.item.numero
    nomeMaterial = item.participanteClassificacao.itemPropostaParticipante.item.materialEspecificacao.descricao
    umMaterial = item.participanteClassificacao.itemPropostaParticipante.item.materialEspecificacao.unidadeMedida.simbolo
    quantidade = item.participanteClassificacao.itemPropostaParticipante.quantidade
    marca = item.participanteClassificacao.itemPropostaParticipante.marca
    unitario = item.participanteClassificacao.itemPropostaParticipante.valorUnitarioPercentual
    total = item.participanteClassificacao.itemPropostaParticipante.valorTotal
    anoProcSistema = item.processoAdministrativo.dataProcesso.ano
    numProcSistema = item.processoAdministrativo.numeroProcesso
    anoProcParametro = parametros.anoProcParametro.valor
    numProcParametro = parametros.numProcParametro.valor
    nomeEntidade = parametros.nomeEntidade.selecionado.valor
    entidade = item.entidade.nome
    
        se(numProcSistema == numProcParametro & anoProcSistema == anoProcParametro & nomeEntidade == entidade){
      
      unitario = "" + unitario
      se(unitario.posicao(".",0) != -1) {
      	valorFinal = Caracteres.subTexto(unitario,0,unitario.posicao(".",0)) + (Caracteres.subTexto(unitario+"000", Caracteres.posicao(unitario+"000",".",0),5));       
    } senao {
      valorFinal = unitario + ".0000";
    }
    unitario = valorFinal;
 
    total = "" + total
      se(total.posicao(".",0) != -1) {
      	valorFinal = Caracteres.subTexto(total,0,total.posicao(".",0)) + (Caracteres.subTexto(total+"000", Caracteres.posicao(total+"000",".",0),3));       
    } senao {
      valorFinal = total + ".00";
    }
    total = valorFinal;
          
    contador = Numeros.numero(total) + contador
    totalFornecedor = Numeros.numero(total) + totalFornecedor

   quantidade = "" + quantidade
      se(quantidade.posicao(".",0) != -1) {
      	valorFinal = Caracteres.subTexto(quantidade,0,quantidade.posicao(".",0)) + (Caracteres.subTexto(quantidade+"000", Caracteres.posicao(quantidade+"000",".",0),4));       
    } senao {
      valorFinal = quantidade + ".000";
    }
    quantidade = valorFinal;
      
      umMaterial = umMaterial.substituir("á","a").substituir("ã","a").substituir("é","e") .substituir("í","i").substituir("ó","o").substituir("õ","o").substituir("ú","u").substituir("ü","u").substituir("ç","c").substituir("À","A").substituir("Á","A").substituir("Ã","A").substituir("É","E").substituir("Í","I").substituir("Ó","O").substituir("Õ","O").substituir("Ú","U").substituir("Ç","C").substituir("Ü","U").substituir("\n","").substituir("m²","m2").substituir("M²","M2").substituir("m³","m3").substituir("M³","M3").substituir("â","a").substituir("Â","A").substituir("Ê","E").substituir("ê","e").substituir("ô","o").substituir("Ô","O").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","")
     
   	  nomeMaterial = nomeMaterial.substituir("á","a").substituir("ã","a").substituir("é","e") .substituir("í","i").substituir("ó","o").substituir("õ","o").substituir("ú","u").substituir("ü","u").substituir("ç","c").substituir("À","A").substituir("Á","A").substituir("Ã","A").substituir("É","E").substituir("Í","I").substituir("Ó","O").substituir("Õ","O").substituir("Ú","U").substituir("Ç","C").substituir("Ü","U").substituir("\n","").substituir("m²","m2").substituir("M²","M2").substituir("m³","m3").substituir("M³","M3").substituir("â","a").substituir("Â","A").substituir("Ê","E").substituir("ê","e").substituir("ô","o").substituir("Ô","O").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir(";",",")
     
      marca = marca.substituir("á","a").substituir("ã","a").substituir("é","e") .substituir("í","i").substituir("ó","o").substituir("õ","o").substituir("ú","u").substituir("ü","u").substituir("ç","c").substituir("À","A").substituir("Á","A").substituir("Ã","A").substituir("É","E").substituir("Í","I").substituir("Ó","O").substituir("Õ","O").substituir("Ú","U").substituir("Ç","C").substituir("Ü","U").substituir("\n","").substituir("m²","m2").substituir("M²","M2").substituir("m³","m3").substituir("M³","M3").substituir("â","a").substituir("Â","A").substituir("Ê","E").substituir("ê","e").substituir("ô","o").substituir("Ô","O").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","")
           
  arquivoItensPropostas.escrever(numeroItem)
  arquivoItensPropostas.escrever(nomeMaterial)
  arquivoItensPropostas.escrever(umMaterial)
  arquivoItensPropostas.escrever(quantidade)
  arquivoItensPropostas.escrever(marca)
  arquivoItensPropostas.escrever("' "+unitario)
  arquivoItensPropostas.escrever(total)
  arquivoItensPropostas.novaLinha()
    }
  }
    se(totalFornecedor != 0) { 
      arquivoItensPropostas.escrever(";;;;;Total Fornecedor:;" + totalFornecedor)   
      arquivoItensPropostas.novaLinha()
    }
}
 arquivoItensPropostas.escrever("Total: " + contador)
 Resultado.arquivo(arquivoItensPropostas)