emailAlternativo = parametros.emailAlternativo.valor
entidade = parametros.entidade.selecionado.valor
entidadeDesc = parametros.entidade.selecionado.descricao



imprimir entidade
imprimir entidadeDesc
//imprimir emailAlternativo
mapaContratacoes = [:]
mapaPessoas = [:]
fonteResponsavelEmail = Dados.contratos.v1.pessoas.emails;
dadosResponsaveisEmail = fonteResponsavelEmail.busca(campos: "email,pessoa.cpfCnpj,pessoa.id")
percorrer(dadosResponsaveisEmail){ itemEmail ->
  mapaPessoas[itemEmail.pessoa.id] = [
    email:  itemEmail.email
  ]
}   

fonteContratacoes = Dados.contratos.v1.contratacoes;

dadosContratacoes = fonteContratacoes.busca(criterio: "entidade.id = $entidade",campos: "numeroProcesso, anoProcesso, sequencial, numeroTermo, ano, dataInicioVigencia, dataFimVigencia, fornecedor.responsavel.pessoa.id,objetoContratacao, novoFornecedor.responsavel.id,fornecedor.pessoa.nome,entidade.nome,dataNovaVigenciaFinal")


percorrer (dadosContratacoes) { itemContratacoes ->
  
  dataVigencia = (itemContratacoes.dataNovaVigenciaFinal.ano == 1800 ? itemContratacoes.dataFimVigencia : itemContratacoes.dataNovaVigenciaFinal);
      diferencaDias = Datas.diferencaDias(Datas.hoje(), dataVigencia);    
  se( dataVigencia.ano != Datas.hoje().ano || diferencaDias >= 30 || dataVigencia <= Datas.hoje()){
  	continuar()
  }
  

  filtro = "contratacao.id = $itemContratacoes.id and entidade.id = $entidade"
  
  fonteResponsaveis = Dados.contratos.v1.contratacoes.responsaveis;
  responsavel = fonteResponsaveis.busca(criterio: filtro,campos: "responsavel(pessoa(id,email)), contratacao(id,dataInicioVigencia, dataFimVigencia,dataNovaVigenciaFinal,numeroProcesso,anoProcesso, objetoContratacao,ano,sequencial,numeroTermo,entidade.nome) ")  
  se(responsavel.size() > 0){
    percorrer(responsavel){ itemResp ->
      email = mapaPessoas[itemResp.responsavel.pessoa.id]? mapaPessoas[itemResp.responsavel.pessoa.id].email : emailAlternativo

      se(mapaContratacoes[email]){
       mapaContratacoes[email] << itemContratacoes      
      }senao{
      	mapaContratacoes[email] = [itemContratacoes]      
      }
    }  	
  }senao{
    se(mapaContratacoes[emailAlternativo]){
       mapaContratacoes[emailAlternativo] << itemContratacoes      
      }senao{
      	mapaContratacoes[emailAlternativo] = [itemContratacoes]      
      }
  }  
}

  mapaContratacoes.each{email, listaContratacoes ->
    //email = listaContratacoes.entidade.nome
    
      listaContratacoes = listaContratacoes.collect{[
        entidade: it.entidade.nome,
        numeroAnoProcesso: it.numeroProcesso + "/" + it.anoProcesso,
        email: email,
        dataFimVigencia: it.dataFimVigencia?.formatar("dd/MM/yyyy")?:"",
        fornecedor: it.fornecedor.pessoa.nome,
        objeto: it.objetoContratacao,
        numeroTermo: it.numeroTermo +"/"+ it.ano , //it.contratacao.ano,
        sequencial: it.sequencial,
        dataFinalNova: it.dataNovaVigenciaFinal.ano == 1800 ? "-----": it.dataNovaVigenciaFinal?.formatar("dd/MM/yyyy")
      ]}.sort{it.dataFinalNova == "-----" ? it.dataFimVigencia : it.dataFinalNova}
    styleTd = "style='padding:4px'"
    textoEmail = listaContratacoes.collect{"<tr><td $styleTd>$it.numeroTermo</td><td $styleTd>$it.sequencial</td><td $styleTd>$it.fornecedor</td><td $styleTd>$it.numeroAnoProcesso</td><td $styleTd>$it.dataFimVigencia</td><td $styleTd>$it.dataFinalNova</td></tr><tr><td colspan='6'>Objeto: $it.objeto</td></tr>"}
    
          
  //  imprimir listaContratacoes
    Email.novo()
    .de("betha@betha.com.br")
    .para(email, "Destino")
    .assunto("Contratos a Vencer" + " " + entidadeDesc)
    .mensagem("Novo arquivo enviado.")
    .mensagemHtml("Contratos a vencer (30 dias)<br></br>"
                  + "<table border='1' style='padding:4px;border-color:black;'><tr><th $styleTd>Numero Termo</th><th $styleTd>Sequencial</th><th $styleTd>Fornecedor</th><th $styleTd>Proc. Adm</th><th $styleTd>Data Fim Vigencia</th><th $styleTd>Nova Data Final</th></tr>"
                  + textoEmail.join("") + "</table>")
    .enviar()
}


