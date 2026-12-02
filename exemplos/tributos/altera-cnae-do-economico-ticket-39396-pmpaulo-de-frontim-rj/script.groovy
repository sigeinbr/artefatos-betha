fonteDebitos = Dados.tributos.v2.debitos;

filtroDebitos = "abreviaturaCredito = 'ISSMO' and ano = 2024 and situacao in ('ABERTO','PAGA')"

idec = [];
EcoAtiv = [];
ativId = 0;
Cont = 0;

dadosDebitos = fonteDebitos.busca(criterio: filtroDebitos)

percorrer (dadosDebitos) { dadosDebitos ->
  
  imprimir "ID Econimico: " + dadosDebitos.idEconomico +  " Nome: " +  (Dados.tributos.v2.economicos.busca(criterio: "id = " + dadosDebitos.idEconomico, primeiro: true)?.nome) +  " CNPF/CPF: " + (Dados.tributos.v2.economicos.busca(criterio: "id = " + dadosDebitos.idEconomico, primeiro: true)?.contribuinte.cpfCnpj) +  " codigo: " + (Dados.tributos.v2.economicos.busca(criterio: "id = " + dadosDebitos.idEconomico, primeiro: true)?.codigo) + " CNAE: " + (Dados.tributos.v2.economicos.atividades.busca(criterio: "idEconomico = " + dadosDebitos.idEconomico, primeiro: true)?.atividade.codigoCnae) + " Descrição: " + (Dados.tributos.v2.economicos.atividades.busca(criterio: "idEconomico = " + dadosDebitos.idEconomico, primeiro: true)?.descricaoPersonalizada) + "Id Atividade Eco: " + (Dados.tributos.v2.economicos.atividades.busca(criterio: " idEconomico = " + dadosDebitos.idEconomico, primeiro: true)?.id)
  
 ativId = (Dados.tributos.v2.economicos.atividades.busca(criterio: "idEconomico = " + dadosDebitos.idEconomico, primeiro: true)?.id) 
 idec << dadosDebitos.idEconomico  
 Cont ++
   
   EcoAtiv <<  [
    
    	idIntegracao: 'PATCH ' + ativId,
    	economicosCnaes: [
        	idGerado: [
            id:  ativId
            ],
          	idEconomico: dadosDebitos.idEconomico,
        	idCnae: 1294,
			descricao: "Serviço de táxi"
        	] 
    	]
   
}
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      

se(EcoAtiv.size() > 0){
       json = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/economicosCnaes")
              .cabecalho('Authorization','Bearer ' + '<REDIGIDO>')
              .cabecalho('Content-Type','application/json')
              .PATCH(EcoAtiv,Http.JSON);
      
      imprimir json.codigo() + ' - ' + json.conteudo()
  	  imprimir EcoAtiv
      
   		se(json.codigo() == 200){
    	imprimir 'Script enviado para Processamento !'
  		}senao{
   		imprimir 'Erro ao enviar Script para Processamento !'
        }
    }senao{
  imprimir 'Não foram enviados dados processamento. Verifique os parametros informados !'
}

imprimir idec
imprimir "Quantidade de Economicos: " + Cont

imprimir "----------------------------------------------------------------------------------------------------------------------"

                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      









