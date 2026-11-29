utilitarios = importar "utilitarios_contabil_cloud";
siaficIdentificacao = utilitarios.siaficIdentificacao();

//PARÂMETROS
p_entidade 			= parametros?.entidade?.valor?:null;
def p_dataInicial 	= parametros?.dataIni?.valor?:null;
def p_dataFinal 	= parametros?.dataFim?.valor?:null;
def p_credor 		= parametros.credor?.valor?:null;
def p_cadastro		= parametros.pendenteConfig?.valor?:null;

//imprimir p_entidade
//imprimir p_dataInicial
//imprimir p_dataFinal
//imprimir p_credor

def dataIniForm = p_dataInicial.formatar('yyyy-MM-dd');
def dataFimForm  = p_dataFinal.formatar('yyyy-MM-dd');

numCNO = 0
codServico = 0
baseinssServico = 0
inssServico = 0
numeroEmp = 0
inssRural = 0
ratRural = 0
senarRural = 0
descServico = '-----------------'

esquema = [
  idEntidade: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  numeroEmp: Esquema.caracter,
  numeroLiq: Esquema.caracter,
  documentoCredor: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  numComprov: Esquema.caracter,
  dataComprov: Esquema.data,
  inssRural: Esquema.numero,
  ratRural: Esquema.numero,
  senarRural: Esquema.numero,
  codServico: Esquema.caracter,
  baseinssServico: Esquema.numero,
  inssServico: Esquema.numero,
  eventoReinf: Esquema.caracter,
  idObra: Esquema.caracter,
  numCNO: Esquema.caracter,
  numeroPag: Esquema.caracter,
];

fonte = Dados.dinamico.v2.novo(esquema);

fonteComprovantesLiquidacoes = Dados.contabilidade.v1.comprovantesLiquidacoes;
fonteComprovantesServico = Dados.contabilidade.v1.servicos.comprovantes;
fontePagamentosEmpenhos = Dados.contabilidade.v1.pagamentosEmpenhos;
fonteMatriculas = Dados.obras.v1.obras.matriculas;


if (p_credor != null && p_entidade == null){
  filtroComprovantes = "liquidacao.empenho.credor.id in ($p_credor) and comprovanteVinculo.comprovante.data >= $dataIniForm and comprovanteVinculo.comprovante.data <= $dataFimForm"
  filtroPagamentos = "empenho.credor.id in ($p_credor) and data >= $dataIniForm and data <= $dataFimForm"
} else if (p_credor == null && p_entidade == null){
  filtroComprovantes = "comprovanteVinculo.comprovante.data >= $dataIniForm and comprovanteVinculo.comprovante.data <= $dataFimForm"
  filtroPagamentos = "data >= $dataIniForm and data <= $dataFimForm"
} else if (p_credor == null && p_entidade != null){
  filtroComprovantes = "liquidacao.empenho.entidade.id in ($p_entidade) and comprovanteVinculo.comprovante.data >= $dataIniForm and comprovanteVinculo.comprovante.data <= $dataFimForm"
  filtroPagamentos = "empenho.entidade.id in ($p_entidade) and data >= $dataIniForm and data <= $dataFimForm"
} else {
  filtroComprovantes = "liquidacao.empenho.entidade.id in ($p_entidade) and liquidacao.empenho.credor.id in ($p_credor) and comprovanteVinculo.comprovante.data >= $dataIniForm and comprovanteVinculo.comprovante.data <= $dataFimForm"
  filtroPagamentos = "empenho.entidade.id in ($p_entidade) and empenho.credor.id in ($p_credor) and data >= $dataIniForm and data <= $dataFimForm"
}

ordenarLiq = "liquidacao.empenho.credor.id asc, liquidacao.numeroCadastro.numero asc"
ordenarPag = "empenho.credor.nome asc, numeroCadastro.numero asc"

dadosComprovantesLiquidacoes = fonteComprovantesLiquidacoes.busca(criterio: filtroComprovantes, campos: "liquidacao(exercicio(ano), entidade(id, nome), numeroCadastro(numero), empenho(entidade(id, nome), exercicio(ano), credor(nome, id), numero, credorReinfEmpenho(prestadorServico, produtorRural, indicacaoServico, indicacaoAquisicao, id, credor(nome, id, credorFisica(pessoaFisica(cpf)),credorJuridica(pessoaJuridica(cnpj)))), processoAdministrativo(contrato(idObra, codigoObra)), numeroCadastro(numero))), comprovanteVinculo(comprovante(credor(id, nome), entidade(id, nome), id, numero, valorInss, valorRat, valorSenar, data, valor))", ordenacao: ordenarLiq)

dadosComprovantesServico = fonteComprovantesServico.busca(campos: "comprovante(id, numero, credor(credorReinf(credor(id, nome)))), id, servicoVinculo(id, codigoServico, valorInss, baseCalculoInss, valorRetSubContratados, valorServico15Anos, valorServico20Anos, valorServico25Anos)")

dadosPagamentosEmpenhos = fontePagamentosEmpenhos.busca(criterio: filtroPagamentos, campos: "baixa(numeroDocumento),empenho(entidade(id, nome), exercicio(ano), credor(id, nome, credorFisica(pessoaFisica(cpf)),credorJuridica(pessoaJuridica(cnpj))), marcadores, numero), exercicio(ano), entidade(id, nome), data, valorTotalPagamento, numeroCadastro(numero), baixa(valor)")

dadosMatriculas = fonteMatriculas.busca(campos: "obra(id), matriculaCei(numeroMatricula)")


percorrer (dadosComprovantesLiquidacoes) { itemComprovantesLiquidacoes ->
      
  //R-2010 - PRESTADOR DE SERVIÇO
  if (itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.prestadorServico){
    servicoNota = 0
    percorrer (dadosComprovantesServico) { itemComprovantesServico ->
      
      if(itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.indicacaoServico.description.esquerda(1) == '3' && itemComprovantesServico.servicoVinculo.codigoServico){
        	descServico = itemComprovantesServico.servicoVinculo.codigoServico.description.esquerda(9)
          }
      if (itemComprovantesServico.comprovante.id == itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.id && itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.indicacaoServico.description.esquerda(1) != '3'){
        
        imprimir 'ENTROU'
        servicoNota = 1
        if(itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.indicacaoServico.description.esquerda(1) != '0'){
          //imprimir itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.indicacaoServico
          	percorrer (dadosMatriculas) { itemMatriculas ->
				if(itemMatriculas.obra.id == itemComprovantesLiquidacoes.liquidacao.empenho.processoAdministrativo.contrato.idObra){
                	numCNO = itemMatriculas.matriculaCei.numeroMatricula
                    //imprimir numCNO
              	}
			}
        }
        
        if(p_cadastro != 'I'){
        
   			// FONTE NOTA PREENCHIDA
            fonte.inserirLinha([
            idEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.id,
            nomeEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.nome,
            eventoReinf: 'R-2010',
            numeroLiq: itemComprovantesLiquidacoes.liquidacao.numeroCadastro.numero,
            numeroEmp: itemComprovantesLiquidacoes.liquidacao.empenho.numero,
            nomeCredor: itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.credor.nome,
            documentoCredor: itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.credor.credorJuridica.pessoaJuridica.cnpj,
            numComprov: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero,
            dataComprov: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.data,
            inssRural: inssRural,
            ratRural: ratRural,
            senarRural: senarRural,
            codServico: itemComprovantesServico.servicoVinculo.codigoServico.description.esquerda(9),
            baseinssServico: itemComprovantesServico.servicoVinculo.baseCalculoInss,
            inssServico: itemComprovantesServico.servicoVinculo.valorInss,
            numCNO: numCNO,
            idObra: itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.indicacaoServico.description.esquerda(1),
       	
            ]);
            
			
            codServico = 0
            baseinssServico = 0
            inssServico = 0
        	numCNO = 0
           	descServico = '-----------------'
     	} 
      }
    }  
    

    if(p_cadastro != 'C'){
      
      if(servicoNota == 0){

      // FONTE NOTA INCOMPLETA
            fonte.inserirLinha([
            idEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.id,
            nomeEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.nome,
            eventoReinf: 'R-2010',
            numeroLiq: itemComprovantesLiquidacoes.liquidacao.numeroCadastro.numero,
            numeroEmp: itemComprovantesLiquidacoes.liquidacao.empenho.numero,
            nomeCredor: itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.credor.nome,
            documentoCredor: itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.credor.credorJuridica.pessoaJuridica.cnpj,
            numComprov: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero,
            dataComprov: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.data,
            inssRural: inssRural,
            ratRural: ratRural,
            senarRural: senarRural,
            codServico: descServico,
            baseinssServico: '0',
            inssServico: '0',
            numCNO: numCNO,
            idObra: itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.indicacaoServico.description.esquerda(1),
       	
            ]);
            
			
            codServico = 0
            baseinssServico = 0
            inssServico = 0
        	numCNO = 0
         	descServico = '-----------------'

    		}	
   	 	}

 	} //FIM R-2010

  //R-2050 - AQUISIÇÃO PRODUTOR RURAL
  if (itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.produtorRural){ 
             
    switch(itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.indicacaoAquisicao){
    	
      case 'PF_SE': idObra = 1;break;
      case 'PF_SE_PAA': idObra = 2;break;
      case 'PJ_PAA': idObra = 3;break;
      case 'PF_SE_PI': idObra = 4;break;
      case 'PF_SE_PAA_PI': idObra = 5;break;
      case 'PJ_PAA_PI': idObra = 6;break;
      case 'PF_SE_EX': idObra = 7;break;
      default: idObra = 0;break;
    	
    }
    
    if(idObra != 0 && p_cadastro != 'I'){
    //DADOS CONSISTENTES
      	 	fonte.inserirLinha([
            idEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.id,
            nomeEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.nome,
            eventoReinf: 'R-2050',
            numeroLiq: itemComprovantesLiquidacoes.liquidacao.numeroCadastro.numero,
            nomeCredor: itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.credor.nome,
            documentoCredor: itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.credor.credorFisica.pessoaFisica.cpf,
            numeroEmp: itemComprovantesLiquidacoes.liquidacao.empenho.numero,
            numComprov: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero,
            dataComprov: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.data,
            inssRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valorInss,
            ratRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valorRat,
            senarRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valorSenar,
            codServico: '-----------------',
            baseinssServico: baseinssServico,
            inssServico: inssServico,
            numCNO: numCNO,
            idObra: idObra,
       	
            ]);
        
        
        	inssRural = 0
         	ratRural = 0
        	senarRural = 0
    		numCNO = 0

    	} else if(idObra == 0 && p_cadastro == 'I'){
    		//DADOS INCONSISTENTES
      		fonte.inserirLinha([
        
                idEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.id,
                nomeEntidade: itemComprovantesLiquidacoes.liquidacao.entidade.nome,
                eventoReinf: 'R-2050',
                numeroLiq: itemComprovantesLiquidacoes.liquidacao.numeroCadastro.numero,
                nomeCredor: itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.credor.nome,
                documentoCredor: itemComprovantesLiquidacoes.liquidacao.empenho.credorReinfEmpenho.credor.credorFisica.pessoaFisica.cpf,
                numeroEmp: itemComprovantesLiquidacoes.liquidacao.empenho.numero,
                numComprov: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.numero,
                dataComprov: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.data,
                inssRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valorInss,
                ratRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valorRat,
                senarRural: itemComprovantesLiquidacoes.comprovanteVinculo.comprovante.valorSenar,
                codServico: '-----------------',
                baseinssServico: baseinssServico,
                inssServico: inssServico,
                numCNO: numCNO,
                idObra: idObra,
       	
            ]);
        
        
        	inssRural = 0
         	ratRural = 0
        	senarRural = 0
    		numCNO = 0
	
    	}
    } //FIM R-2050
} //FIM PERCORRER COMPROVANTES LIQUIDAÇÕES	   



//R-2040 - TRANSFERENCIAS ENTIDADES DESPORTIVAS
percorrer (dadosPagamentosEmpenhos) { itemPagamentosEmpenhos ->

  if(itemPagamentosEmpenhos.empenho.marcadores in ('Repasse Associação Desportiva – Patrocínio')){
   
    if(itemPagamentosEmpenhos.empenho.credor.credorFisica.pessoaFisica.cpf){
      imprimir 'entrou fisica'
      	documentoCredor = itemPagamentosEmpenhos.empenho.credor.credorFisica.pessoaFisica.cpf
      }else{
      imprimir 'entrou juridica'
        documentoCredor = itemPagamentosEmpenhos.empenho.credor.credorJuridica.pessoaJuridica.cnpj
      }
    
    
    fonte.inserirLinha([
            idEntidade: itemPagamentosEmpenhos.empenho.entidade.id,
            nomeEntidade: itemPagamentosEmpenhos.empenho.entidade.nome,
            eventoReinf: 'R-2040',
            numeroPag: itemPagamentosEmpenhos.numeroCadastro.numero,
            numeroEmp: itemPagamentosEmpenhos.empenho.numero,
            nomeCredor: itemPagamentosEmpenhos.empenho.credor.nome,
      		documentoCredor: documentoCredor,
            numComprov: itemPagamentosEmpenhos.baixa.numeroDocumento,
            dataComprov: itemPagamentosEmpenhos.data,   
      		inssRural: 0,
            ratRural: 0,
            senarRural: 0,
            codServico: '-----------------',
            baseinssServico: 0,
            inssServico: 0,
      		numCNO: 0,
      		idObra: 0,
      		numeroLiq: 0,
            ]);
    
    	//imprimir numeroEmp
    
  	}
  
} //FIM R-2040

retornar fonte;