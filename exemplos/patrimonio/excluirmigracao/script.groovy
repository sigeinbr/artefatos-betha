/*
SCRIPT PARA DELETAR DADOS DA MIGRACAO.
*/

entidade = p_entidade.valor;
exercicio = p_exercicio.valor;
//authorization = parametros.authorization.valor;
authorization = 'Bearer <REDIGIDO>'
//deletar = ["BENS-DESFAZERTOMBO"];
//deletar = ["BENS"];
deletar = parametros.p_deletar.selecionado.valor
eumteste = 0;
contador = 0;
rodada = 1;
tempodeespera = 30;
tempodeesperalote =500;
loteenvio = 500;
//apagardesde = 1900;

auth = parametros.p_auth.valor
P_app_context = parametros.p_app_context.valor
P_user_access = parametros.p_user_access.valor
/*
auth = "Bearer <REDIGIDO>"
P_app_context = "eyJleGVyY2ljaW8iOnsidmFsdWUiOjIwMjMsImluc3VsYXRpb24iOmZhbHNlfX0="
P_user_access = "<REDIGIDO>"
*/
// urls utilizadas no script
urlbaixas = "https://patrimonio.betha.cloud/patrimonio-services/api/baixas/{idBaixa}"
urldepreciacao = "https://patrimonio.betha.cloud/patrimonio-services/api/depreciacoes/{iddeprec}"
urltransf = "https://patrimonio.betha.cloud/patrimonio-services/api/transferencia/{idtransf}"
// urldesfazer = "https://patrimonio.betha.cloud/patrimonio/api/bens/$itemBens.id/desfazerTombamento"
urlbens = "https://patrimonio.betha.cloud/patrimonio-services/api/bens/{idbem}"
urlespecies = "https://patrimonio.betha.cloud/patrimonio-services/api/especies-bem/{idespecie}"
urlgrupos = "https://patrimonio.betha.cloud/patrimonio-services/api/grupos-bem/{idgrupo}"

se("BAIXAS" in deletar){
fonteBaixas = Dados.patrimonio.v1.baixas;
  filtrobaixa = "entidade.id = $entidade";
dadosBaixas = fonteBaixas.busca(campos: "entidade(id), id, dhBaixa", ordenacao: "id asc", criterio: filtrobaixa)
percorrer (dadosBaixas) { ib ->
  imprimir ib
    contador = contador + 1;
  se (contador < loteenvio)
  {
    
  imprimir  'Rodada ->',rodada,' Contador ->',contador, ', Baixa ->',ib.id,' DataBaixa ->', ib.dhBaixa
    
    resposta = Http.servico(urlbaixas)
    			   .cabecalho('Authorization', authorization)
                   .DELETE(ib, [idBaixa: ib.id]);
    
    se (resposta.sucesso()){
    imprimir 'Tudo OK com a chamada HTTP'
}
    esperar tempodeespera;


   se (contador == (loteenvio-1)) {
 
    	imprimir "cheguei ao limite, vou esperar ",tempodeesperalote,' milissegundos.'
      	esperar tempodeesperalote;
      	contador = 0;
        rodada = rodada + 1;
      	imprimir "Rodada ",rodada;
     
      se (eumteste == 1) {
        imprimir 'Como a variavel eumteste esta igual a 1, parei na rodada ',rodada;
      	parar();
      }
    	
      	continuar();
      }
  
  }
  
}
}

se("DEPRECIACAO" in deletar){
 fonteDepreciacoes = Dados.patrimonio.v1.depreciacoes;
  filtroDepr = "depreciacoes.entidade.id = $entidade";
dadosDepreciacoes = fonteDepreciacoes.busca(criterio: filtroDepr, campos: "entidade(id), id, nroLote, mesAno",ordenacao: "mesAno desc")

percorrer (dadosDepreciacoes) { deprec ->
  imprimir deprec
    contador = contador + 1;
  se (contador < loteenvio)
  {
    
  imprimir  'Rodada ->',rodada,' Contador ->',contador, ', Depreciacao ->',deprec.id,' Mes/Ano ->', deprec.mesAno,' NroLote ->', deprec.nroLote
    se (deprec.entidade.id == entidade) {
    
    resposta = Http.servico(urldepreciacao)
    			   .cabecalho('Authorization', authorization)
                   .DELETE(deprec, [iddeprec: deprec.id]);
    
    se (resposta.sucesso()){
    imprimir 'Tudo OK com a chamada HTTP'
}
    }
    esperar tempodeespera;


   se (contador == (loteenvio-1)) {
 
    	imprimir "cheguei ao limite, vou esperar ",tempodeesperalote,' milissegundos.'
      	esperar tempodeesperalote;
      	contador = 0;
        rodada = rodada + 1;
      	imprimir "Rodada ",rodada;
     
      se (eumteste == 1) {
        imprimir 'Como a variavel eumteste esta igual a 1, parei na rodada ',rodada;
      	parar();
      }
    	
      	continuar();
      }
  
  }
  
}
}

se("TRANSFERENCIAS" in deletar){
fonteTransferencias = Dados.patrimonio.v1.transferencias;
filtroTrasnf = "transferenica.entidade.id = $entidade";
  
dadosTransferencias = fonteTransferencias.busca(criterio:filtroTrasnf, campos: "entidade(id), id, nroTransferencia, dhTransferencia",ordenacao: "id desc")
percorrer (dadosTransferencias) { transf ->

  imprimir transf
    contador = contador + 1;
  se (contador < loteenvio)
  {
    
  imprimir  'Rodada ->',rodada,' Contador ->',contador, ', Transferencia ->',transf.id,' Número ->', transf.nroTransferencia,' Data ->', transf.dhTransferencia
    
    resposta = Http.servico(urltransf)
    			   .cabecalho('Authorization', authorization)
                   .DELETE(transf, [idtransf: transf.id]);
   
    se (resposta.sucesso()){
    imprimir 'Tudo OK com a chamada HTTP'
}
    esperar tempodeespera;


   se (contador == (loteenvio-1)) {
 
    	imprimir "cheguei ao limite, vou esperar ",tempodeesperalote,' milissegundos.'
      	esperar tempodeesperalote;
      	contador = 0;
        rodada = rodada + 1;
      	imprimir "Rodada ",rodada;
     
      se (eumteste == 1) {
        imprimir 'Como a variavel eumteste esta igual a 1, parei na rodada ',rodada;
      	parar();
      }
    	
      	continuar();
      }
  
  }
  
}
}


se("BENS-DESFAZERTOMBO" in deletar){
fonteBens = Dados.patrimonio.v1.bens;
filtroBens = "entidade.id = $entidade and situacaoBem = \'EM_USO\'"
dadosBens = fonteBens.busca(criterio: filtroBens, campos: "id", ordenacao:"id desc")
                            //entidade(id),tipoBem(id), grupoBem(id), especieBem(id), tipoAquisicao(id), estadoConservacao(id), id, descricao, dataInclusao, dataAquisicao, consomeCombustivel, situacaoBem"
percorrer (dadosBens) { itemBens ->
imprimir itemBens

    
   
      imprimir "vou desfazer tombamento -> $itemBens.id"
    urldesfazer = "https://patrimonio.betha.cloud/patrimonio/api/bens/$itemBens.id/desfazerTombamento"   
    requisicao = Http.servico(urldesfazer);
    requisicao.cabecalho('Authorization', auth);
    requisicao.cabecalho('Content-Type', "application/json");
    requisicao.cabecalho('app-context', P_app_context);
    requisicao.cabecalho('user-access', P_user_access);
    requisicao = requisicao.POST('', Http.JSON);
    requisicao.imprimir();
   
    //   esperar tempodeespera;
    
  /* se (contador == (loteenvio-1)) {
 
    	imprimir "cheguei ao limite, vou esperar ",tempodeesperalote,' milissegundos.'
      	esperar tempodeesperalote;
      	contador = 0;
        rodada = rodada + 1;
      	imprimir "Rodada ",rodada;
     
      se (eumteste == 1) {
        imprimir 'Como a variavel eumteste esta igual a 1, parei na rodada ',rodada;
      	parar();
      }
    	
      	continuar();
      }*/
    
  
  
  
}
}

se("BENS" in deletar){
fonteBens = Dados.patrimonio.v1.bens;
filtroBens = "entidade.id = $entidade and situacaoBem = \'AGUARDANDO_TOMBAMENTO\'"
dadosBens = fonteBens.busca(criterio: filtroBens, campos: "id", ordenacao:"id desc")
percorrer (dadosBens) { itemBens ->
imprimir itemBens
      
  imprimir  'Rodada ->',rodada,' Contador ->',contador, ', Entidade ->',itemBens.entidade.id, ', Bem ->',itemBens.id
    
    resposta = Http.servico(urlbens)
    			   .cabecalho('Authorization', authorization)
                   .DELETE(itemBens, [idbem: itemBens.id]);
   
    se (resposta.sucesso()){
    imprimir 'Tudo OK com a chamada HTTP'
}
   
   
  
  
  
}
}

se("ESPECIES" in deletar){
 fonteEspeciesBem = Dados.patrimonio.v1.especiesBem;

filtroEspeciesBem = "entidade.id = $entidade"

dadosEspeciesBem = fonteEspeciesBem.busca(criterio: filtroEspeciesBem,campos: "entidade(id), id")

percorrer (dadosEspeciesBem) { especies ->
  imprimir especies
    contador = contador + 1;
  se (contador < loteenvio)
  {
    
  imprimir  'Rodada ->',rodada,' Contador ->',contador, ', Entidade ->',especies.entidade.id,' , Especie ->',especies.id
    se (especies.entidade.id == entidade) {
    
    resposta = Http.servico(urlespecies)
    			   .cabecalho('Authorization', authorization)
                   .DELETE(especies, [idespecie: especies.id]);
    
    se (resposta.sucesso()){
    imprimir 'Tudo OK com a chamada HTTP'
}
    }
    esperar tempodeespera;


   se (contador == (loteenvio-1)) {
 
    	imprimir "cheguei ao limite, vou esperar ",tempodeesperalote,' milissegundos.'
      	esperar tempodeesperalote;
      	contador = 0;
        rodada = rodada + 1;
      	imprimir "Rodada ",rodada;
     
      se (eumteste == 1) {
        imprimir 'Como a variavel eumteste esta igual a 1, parei na rodada ',rodada;
      	parar();
      }
    	
      	continuar();
      }
  
  }
  
}
}

se("GRUPOS" in deletar){
fonteGruposBem = Dados.patrimonio.v1.gruposBem;
filtroGruposBem = "entidade.id = $entidade"
dadosGruposBem = fonteGruposBem.busca(criterio: filtroGruposBem,campos: "entidade(id), id")
percorrer (dadosGruposBem) { grupos ->
  imprimir grupos
    contador = contador + 1;
  se (contador < loteenvio)
  {
    
  imprimir  'Rodada ->',rodada,' Contador ->',contador, ', Entidade ->',grupos.entidade.id,' , Grupo ->',grupos.id
    se (grupos.entidade.id == entidade) {
    
    resposta = Http.servico(urlgrupos)
    			   .cabecalho('Authorization', authorization)
                   .DELETE(grupos, [idgrupo: grupos.id]);
    
    se (resposta.sucesso()){
    imprimir 'Tudo OK com a chamada HTTP'
}
    }
    esperar tempodeespera;


   se (contador == (loteenvio-1)) {
 
    	imprimir "cheguei ao limite, vou esperar ",tempodeesperalote,' milissegundos.'
      	esperar tempodeesperalote;
      	contador = 0;
        rodada = rodada + 1;
      	imprimir "Rodada ",rodada;
     
      se (eumteste == 1) {
        imprimir 'Como a variavel eumteste esta igual a 1, parei na rodada ',rodada;
      	parar();
      }
    	
      	continuar();
      }
  
  }
  
}
}