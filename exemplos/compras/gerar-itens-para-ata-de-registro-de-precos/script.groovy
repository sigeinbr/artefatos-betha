leituraItens = Dados.compras.v1.atasregistropreco.atasregistroprecoitem.busca(campos:'ataRegistroPreco(dataAta),entidade(nome),materialEspecificacao(descricao),materialEspecificacao(unidadeMedida(simbolo)),descricaoMarca,quantidade,valorUnitario,valorTotal,ataRegistroPreco(numeroAta),processoAdministrativoItemGerado(numero)')

arquivoItensRegistro = Arquivo.novo('ItensRegistro.csv', 'csv', [delimitador:';'])

contador = 0

percorrer(leituraItens){

  entidade = item.entidade.nome
  numItem = item.processoAdministrativoItemGerado.numero  
  descricao = item.materialEspecificacao.descricao
  un = item.materialEspecificacao.unidadeMedida.simbolo
  marca = item.descricaoMarca
  quantidade = item.quantidade
  valorUnitario = item.valorUnitario
  valorTotal = item.valorTotal
  numAtaSistema = item.ataRegistroPreco.numeroAta
  numAtaParametro = parametros.numAtaParametro.valor
  nomeEntidade = parametros.nomeEntidade.selecionado.valor
  anoAtaParametro = parametros.anoAtaParametro.valor
  anoAtaSistema = item.ataRegistroPreco.dataAta.ano
    
  se(numAtaSistema == numAtaParametro & nomeEntidade == entidade & anoAtaParametro == anoAtaSistema){
  
     valorUnitario = "" + valorUnitario
      se(valorUnitario.posicao(".",0) != -1) {
      	valorFinal = Caracteres.subTexto(valorUnitario,0,valorUnitario.posicao(".",0)) + (Caracteres.subTexto(valorUnitario+"000", Caracteres.posicao(valorUnitario+"000",".",0),5));       
    } senao {
      valorFinal = valorUnitario + ".0000";
    }
    valorUnitario = valorFinal;
    
    valorTotal = "" + valorTotal
      se(valorTotal.posicao(".",0) != -1) {
      	valorFinal = Caracteres.subTexto(valorTotal,0,valorTotal.posicao(".",0)) + (Caracteres.subTexto(valorTotal+"000", Caracteres.posicao(valorTotal+"000",".",0),3));       
    } senao {
      valorFinal = valorTotal + ".00";
    }
    valorTotal = valorFinal;
    
      contador = Numeros.numero(valorTotal) + contador
      
     quantidade = "" + quantidade
      se(quantidade.posicao(".",0) != -1) {
      	valorFinal = Caracteres.subTexto(quantidade,0,quantidade.posicao(".",0)) + (Caracteres.subTexto(quantidade+"000", Caracteres.posicao(quantidade+"000",".",0),4));       
    } senao {
      valorFinal = quantidade + ".000";
    }
    quantidade = valorFinal;
    
   descricao = descricao.substituir("á","a").substituir("ã","a").substituir("é","e") .substituir("í","i").substituir("ó","o").substituir("õ","o").substituir("ú","u").substituir("ü","u").substituir("ç","c").substituir("À","A").substituir("Á","A").substituir("Ã","A").substituir("É","E").substituir("Í","I").substituir("Ó","O").substituir("Õ","O").substituir("Ú","U").substituir("Ç","C").substituir("Ü","U").substituir("\n","").substituir("m²","m2").substituir("M²","M2").substituir("m³","m3").substituir("M³","M3").substituir("â","a").substituir("Â","A").substituir("Ê","E").substituir("ê","e").substituir("ô","o").substituir("Ô","O").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","")
     
   	  un = un.substituir("á","a").substituir("ã","a").substituir("é","e") .substituir("í","i").substituir("ó","o").substituir("õ","o").substituir("ú","u").substituir("ü","u").substituir("ç","c").substituir("À","A").substituir("Á","A").substituir("Ã","A").substituir("É","E").substituir("Í","I").substituir("Ó","O").substituir("Õ","O").substituir("Ú","U").substituir("Ç","C").substituir("Ü","U").substituir("\n","").substituir("m²","m2").substituir("M²","M2").substituir("m³","m3").substituir("M³","M3").substituir("â","a").substituir("Â","A").substituir("Ê","E").substituir("ê","e").substituir("ô","o").substituir("Ô","O").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","")
     
      marca = marca.substituir("á","a").substituir("ã","a").substituir("é","e") .substituir("í","i").substituir("ó","o").substituir("õ","o").substituir("ú","u").substituir("ü","u").substituir("ç","c").substituir("À","A").substituir("Á","A").substituir("Ã","A").substituir("É","E").substituir("Í","I").substituir("Ó","O").substituir("Õ","O").substituir("Ú","U").substituir("Ç","C").substituir("Ü","U").substituir("\n","").substituir("m²","m2").substituir("M²","M2").substituir("m³","m3").substituir("M³","M3").substituir("â","a").substituir("Â","A").substituir("Ê","E").substituir("ê","e").substituir("ô","o").substituir("Ô","O").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","")

arquivoItensRegistro.escrever(numItem)
arquivoItensRegistro.escrever(descricao)
arquivoItensRegistro.escrever(un)
arquivoItensRegistro.escrever(quantidade)
arquivoItensRegistro.escrever(marca)
arquivoItensRegistro.escrever("' "+valorUnitario)
arquivoItensRegistro.escrever(valorTotal)
arquivoItensRegistro.novaLinha()

  }
}
arquivoItensRegistro.escrever("Total: "+contador)

Resultado.arquivo(arquivoItensRegistro)