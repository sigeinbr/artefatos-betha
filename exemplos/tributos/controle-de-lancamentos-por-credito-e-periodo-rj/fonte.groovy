// Origem : Ticket 53296


// ESQUEMA

esquema = [
  			ano: Esquema.inteiro,
  			credito: Esquema.caracter, 
  			tipo_lancamento: Esquema.caracter, 
  			tipo_refer: Esquema.caracter,
  			descricao: Esquema.caracter, 
  			periodo_inicial: Esquema.caracter,
  			periodo_final: Esquema.caracter,
  			qtde_situacao: Esquema.inteiro,
  			qtde_refer: Esquema.inteiro,
			valor_lancamento : Esquema.numero,
			valor_desconto : Esquema.numero,
			valor_beneficio :  Esquema.numero,
			valor :  Esquema.numero
  		]
  


          				
      					




fonte = Dados.dinamico.v2.novo(esquema);

// VARIÁVEIS GLOBAIS
data_base = Datas.formatar(Datas.hoje(),'yyyy-MM-dd') 
fonteDebitos = Dados.tributos.v2.debitos;
valoresLancados = []


// FUNÇÕES

// 1. Funções de formato de valor
def formatarValor = { valor ->
	valorFmt = ' ' + (valor + 0.00)
	valorFmt = Caracteres.substituir(valorFmt,'.',',')	
  
  retornar valorFmt
}

// 2.Função para buscar a receita
tipo_refer = ''

def buscaCredito = { iCredito ->
  	i_credito = iCredito
 	  
  	fonteCreditosTributarios = Dados.tributos.v2.creditosTributarios;
	filtroCreditosTributarios = "id = $i_credito"
	dadosCreditosTributarios = fonteCreditosTributarios.busca(criterio: filtroCreditosTributarios)

  	credito = ''	

	percorrer (dadosCreditosTributarios) { itemCreditosTributarios ->
		//credito = itemCreditosTributarios.abreviatura + ' - ' + itemCreditosTributarios.descricao
      	credito = itemCreditosTributarios.descricao
      
      	switch(itemCreditosTributarios.tipoCadastro.valor) {
    		case "ECONOMICOS":
      			tipo_refer = "Econômico(s)" 
      			break
    		case "IMOVEIS":
      			tipo_refer = "Imóvel(eis)"
      			break
    		case "RECEITAS_DIVERSAS":
      			tipo_refer = "Serviço(s)"
      			break
    		case "TRANSFERENCIA_IMOVEIS":
      			tipo_refer = "ITBI(s)"
      			break
    		case "AUTO_INFRACAO":
      			tipo_refer = "Auto de infração(Ões)"
      			break
    		case "PROJETOS":
      			tipo_refer = "Projeto(s)"
      			break
    		default:
      		refer = "Contribuinte(s)"
      		break
  		}
	}
  
   return credito
}

imprimir 'Inicio da execução do script'

// Lista Situação
listSituacoes = ['ABERTO','PAGA','PAGA_PARCELAMENTO','ISENTA','REMIDA','PARCELADA','ELIMINADA','INSCRITA']

// Lista tipo lançamento
tipoLan = ['UNICA', 'NORMAL']

// PARÂMETROS 
	data_ini = Datas.formatar(parametros.data_ini.valor,'yyyy-MM-dd') 
	periodo_inicial = Datas.formatar(parametros.data_ini.valor,'dd/MM/yyyy') 
	data_fim = Datas.formatar(parametros.data_fim.valor,'yyyy-MM-dd') 
	periodo_final = Datas.formatar(parametros.data_fim.valor,'dd/MM/yyyy') 
	//tipo_data = parametros.tipo_data.selecionado.valor
	pCredito = parametros.pCredito.valor
	pAno = parametros.pAno.valor


// CRITERIOS
	criterio_debito = []
	criterio_debito << "situacao not in ('SIMULADA', 'CANCELADA') and idCredito = $pCredito and ano = $pAno"
	//criterio_debito << "dtVencimento >= '$data_ini' and dtVencimento <= '$data_fim'"
	criterio_deb = criterio_debito.join(" and ")

// ------------------------------ INICIO DA CONSTRUÇÃO DO ARQUIVO -------------------------------------------------------------

// --------- Para fins de teste de emissão
listaBairros = Dados.tributos.v2.bairros.busca(criterio: "codigo in (107)").collect{it.id}.join(",")
criterio_bairro =  " and bairro.id in ($listaBairros)"
imprimir criterio_bairro

fonteImoveis = Dados.tributos.v2.imoveis;
listaBairros = fonteImoveis.busca(criterio: "situacao = 'ATIVADO'" +criterio_bairro).collect{it.bairro.id}
listaBairros = listaBairros.unique()
imprimir 'Lista Bairro : '+listaBairros
// ------------------ FIM DO TESTE DE SW


/*
fonteImoveis = Dados.tributos.v2.imoveis;
listaBairros = fonteImoveis.busca(criterio: "situacao = 'ATIVADO'").collect{it.bairro.id}
listaBairros = listaBairros.unique()
imprimir 'Lista Bairro : '+listaBairros
*/


credito = buscaCredito(pCredito)

se(listaBairros.size() == 0){
	imprimir 'Não foi encontrado nenhum bairro com o código '+ pBairro
}  

listagem = []

percorrer (listaBairros) { w_bairro ->


	bairro = Dados.tributos.v2.bairros.busca(criterio: "id = $w_bairro",primeiro:true).nome
  	//imprimir '------ Bairro : '+w_bairro + ' ' + bairro
  
  	valoresLancados_unica = Dados.tributos.v2.debitos.busca(criterio: criterio_deb + " and imovel.endereco.bairro.id = $w_bairro and unica = 'SIM'")
	valoresLancados_parcela = Dados.tributos.v2.debitos.busca(criterio: criterio_deb + " and imovel.endereco.bairro.id = $w_bairro and unica = 'NAO'")
  
  	percorrer(listSituacoes){w_sit->	
      
      percorrer(tipoLan){w_tipo_lan->
      
      		imprimir w_sit
      
      		descricao = ''
      
      	  	switch(w_sit) {
    			case "ABERTO":
      				descricao = "Aberto" 
      				break
    			case "PAGA":
      				descricao = "Pago"
      				break
    			case "PAGA_PARCELAMENTO":
      				descricao = "Pago Parcelamento"
      				break
    			case "ISENTA":
      				descricao = "Isenta"
      				break
				case "REMIDA":
      				descricao = "Remida"
      				break
            	case "PARCELADA":
      				descricao = "Parcelada"
      				break
    			case "ELIMINADA":
      				descricao = "Eliminada"
      				break
    			case "INSCRITA":
      				descricao = "Inscrita"
      				break
  			}
   
      		imprimir w_sit
        
		qtde = 0
        qtde_referente = 0	
		valor_lancamento = 0.00
		valor_desconto = 0.00
		valor_beneficio =  0.00
		valor =  0.00
      
        	
        se(w_tipo_lan == 'UNICA'){
      		qtde_referente = valoresLancados_unica.findAll{it.situacao.valor.toString() == w_sit.toString()}.collect{it.referente.tipoDescricao + ' '+it.referente.codigo}.unique().count{it}?:0
      		qtde = valoresLancados_unica.findAll{it.situacao.valor.toString() == w_sit.toString()}.collect{it.idLancamento}.unique().count{it}?:0
      		valor_lancamento = valoresLancados_unica.findAll{it.situacao.valor.toString() == w_sit.toString()}.sum{it.vlLancado}?:0
			valor_desconto = valoresLancados_unica.findAll{it.situacao.valor.toString() == w_sit.toString()}.sum{it.vlDesconto}?:0
			valor_beneficio =  valoresLancados_unica.findAll{it.situacao.valor.toString() == w_sit.toString()}.sum{it.vlBeneficio}?:0
      		valor =  valor_lancamento - valor_desconto - valor_beneficio
        }senao{  
			qtde_referente = valoresLancados_parcela.findAll{it.situacao.valor.toString() == w_sit.toString()}.collect{it.referente.tipoDescricao + ' '+it.referente.codigo}.unique().count{it}?:0
			qtde =  valoresLancados_parcela.findAll{it.situacao.valor.toString() == w_sit.toString()}.collect{it.idLancamento}.unique().count{it}?:0
      		valor_lancamento = valoresLancados_parcela.findAll{it.situacao.valor.toString() == w_sit.toString()}.sum{it.vlLancado}?:0
      		valor_desconto = valoresLancados_parcela.findAll{it.situacao.valor.toString() == w_sit.toString()}.sum{it.vlDesconto}?:0
      		valor_beneficio =  valoresLancados_parcela.findAll{it.situacao.valor.toString() == w_sit.toString()}.sum{it.vlBeneficio}?:0
      		valor =  valor_lancamento - valor_desconto - valor_beneficio        	                	
        }

    
        se((valor_lancamento + valor_desconto + valor_beneficio) > 0){
        imprimir listagem
  		listagem << [
  					credito: credito, 
     
      				// REFERENTE
      				tipo_refer : tipo_refer,
      				qtde_refer : qtde_referente,
      
      				// LANÇAMENTO
  					tipo_lancamento: w_tipo_lan == 'UNICA' ? 'Cota Única' : 'Parcelas Normais', 
  					descricao: descricao, 
					quantidade : qtde,
					valor_lancamento : valor_lancamento,
					valor_desconto : valor_desconto,
					valor_beneficio :  valor_beneficio,
					valor :  valor
			]
        } 
     }
  }
}  

imprimir listagem

lancamentos = []

tLanctos = listagem.groupBy{[it.credito,it.tipo_refer,it.tipo_lancamento,it.descricao]}
chaveComposicao = tLanctos.keySet()

chaveComposicao.each{
	credito = tLanctos[it].credito.unique()
  	tipo_lancamento = tLanctos[it].tipo_lancamento.unique()
  	descricao = tLanctos[it].descricao.unique()
  	tipo_refer = tLanctos[it].tipo_refer.unique()
  	qtde_refer = tLanctos[it].qtde_refer.sum()
    quantidade = tLanctos[it].quantidade.sum()
  	valor_lancamento = tLanctos[it].valor_lancamento.sum()
  	valor_desconto = tLanctos[it].valor_desconto.sum()
	valor_beneficio =  tLanctos[it].valor_beneficio.sum()
	valor =  tLanctos[it].valor.sum()
  	
  	
  
  	lancamentos << [	
      					credito : Caracteres.substituir(Caracteres.substituir(credito.toString(), "[", ""), "]", ""),
  						tipo_lancamento : Caracteres.substituir(Caracteres.substituir(tipo_lancamento.toString(), "[", ""), "]", ""),
  						descricao : Caracteres.substituir(Caracteres.substituir(descricao.toString(), "[", ""), "]", ""),
                    	tipo_refer:Caracteres.substituir(Caracteres.substituir(tipo_refer.toString(), "[", ""), "]", ""),
      					qtde_refer : qtde_refer,
      					qtde_situacao: quantidade,
      					valor_lancamento : valor_lancamento,
  						valor_desconto : valor_desconto,
						valor_beneficio :  valor_beneficio,
						valor :  valor

    			   ]
}
	
	percorrer (lancamentos) { rec ->
      
      	imprimir rec
  
  		linha = 	[	
          				ano: pAno,
          				credito : rec.credito,
  						tipo_lancamento : rec.tipo_lancamento,
          				tipo_refer: rec.tipo_refer,
  						descricao : rec.descricao,
          				periodo_inicial: periodo_inicial,
  						periodo_final: periodo_final,
          				qtde_situacao: rec.qtde_situacao,
          				qtde_refer : rec.qtde_refer,
      					valor_lancamento : rec.valor_lancamento,
  						valor_desconto : rec.valor_desconto,
						valor_beneficio :  rec.valor_beneficio,
						valor :  rec.valor
      					
   					]
          
          
   		//imprimir linha
		fonte.inserirLinha(linha);
	};

retornar fonte