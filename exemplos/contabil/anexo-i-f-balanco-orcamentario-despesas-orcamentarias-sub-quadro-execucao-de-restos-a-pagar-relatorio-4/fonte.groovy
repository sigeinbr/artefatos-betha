// Monta o objeto contendo a definição da fonte de dados

 esquema = [
  entidadeId: Esquema.caracter,
  inscritosEmExerciciosAnterioresNP: Esquema.numero,
  inscritosEm31DezembroNP: Esquema.numero,
  liquidadosNP: Esquema.numero,
  pagosNP: Esquema.numero,
  canceladosNP: Esquema.numero,
  inscritosEmExerciciosAnterioresP: Esquema.numero,
  inscritosEm31DezembroP: Esquema.numero,
  pagosP: Esquema.numero,
  canceladosP: Esquema.numero,
  numeroElemento: Esquema.caracter,
  descricaoElemento: Esquema.caracter,
  nivelElemento: Esquema.caracter,
  quebra: Esquema.caracter,
  nomeAssinante1 : Esquema.caracter,
  cpfAssinante1 : Esquema.caracter,
  funcaoAssinante1 : Esquema.caracter,
  complementoAssinante1 : Esquema.caracter,
  nomeAssinante2 : Esquema.caracter,
  cpfAssinante2 : Esquema.caracter,
  funcaoAssinante2 : Esquema.caracter,
  complementoAssinante2 : Esquema.caracter,
  nomeAssinante3 : Esquema.caracter,
  cpfAssinante3 : Esquema.caracter,
  funcaoAssinante3 : Esquema.caracter,
  complementoAssinante3 : Esquema.caracter,
  nomeAssinante4 : Esquema.caracter,
  cpfAssinante4 : Esquema.caracter,
  funcaoAssinante4 : Esquema.caracter,
  complementoAssinante4 : Esquema.caracter,
  nomeAssinante5 : Esquema.caracter,
  cpfAssinante5 : Esquema.caracter,
  funcaoAssinante5 : Esquema.caracter,
  complementoAssinante5 : Esquema.caracter
  ];

// Cria a fonte dinâmica propriamente dita
fonte = Dados.dinamico.v2.novo(esquema);


p_exercicio =  parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado.selecionado.valor;
p_entidadeId = parametros.p_entidadeId.valor?:nulo;
if(p_entidadeId != nulo){
    p_entidadeId = p_entidadeId.dividir(~/,/)
}
// assinatura
codigoAssinatura = parametros.assinatura?.valor?:nulo;

nomeAssinante1 = "";
cpfAssinante1 =  "";
funcaoAssinante1 = "";
complementoAssinante1 = "";

nomeAssinante2 = "";
cpfAssinante2 =  "";
funcaoAssinante2 = "";
complementoAssinante2 = "";

nomeAssinante3 = "";
cpfAssinante3 =  "";
funcaoAssinante3 = "";
complementoAssinante3 = "";

nomeAssinante4 = "";
cpfAssinante4 =  "";
funcaoAssinante4 = "";
complementoAssinante4 = "";

nomeAssinante5 = "";
cpfAssinante5 =  "";
funcaoAssinante5 = "";
complementoAssinante5 = "";

se(codigoAssinatura !=nulo ){

	assinantes = Dados.contabilidade.v1.assinatura ;
	camposAssinantes = "assinante.nome,assinante.cpfFormatado,assinante.funcao,assinante.complemento,ordem";
	criterioAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura"
	//listaAssinaturas = [];
	percorrer(assinantes.busca(campos: camposAssinantes,criterio:criterioAssinantes,ordenacao:"assinante.ordem asc")){ assinatura ->
	  
	  
	  se(assinatura.ordem == 1){
		nomeAssinante1 = assinatura.assinante.nome;
		cpfAssinante1 = assinatura.assinante.cpfFormatado;
		funcaoAssinante1 = assinatura.assinante.funcao;
		complementoAssinante1 = assinatura.assinante.complemento;
		continuar();
	  }
	  se(assinatura.ordem == 2){
		nomeAssinante2 = assinatura.assinante.nome;
		cpfAssinante2 = assinatura.assinante.cpfFormatado;
		funcaoAssinante2 = assinatura.assinante.funcao;
		complementoAssinante2 = assinatura.assinante.complemento;
		continuar();
	  }
	  se(assinatura.ordem == 3){
		nomeAssinante3 = assinatura.assinante.nome;
		cpfAssinante3 = assinatura.assinante.cpfFormatado;
		funcaoAssinante3 = assinatura.assinante.funcao;
		complementoAssinante3 = assinatura.assinante.complemento;
		continuar();
	  }
	  se(assinatura.ordem == 4){
		nomeAssinante4 = assinatura.assinante.nome;
		cpfAssinante4 = assinatura.assinante.cpfFormatado;
		funcaoAssinante4 = assinatura.assinante.funcao;
		complementoAssinante4 = assinatura.assinante.complemento;
		continuar();
	  }
	  se(assinatura.ordem == 5){
		nomeAssinante5 = assinatura.assinante.nome;
		cpfAssinante5 = assinatura.assinante.cpfFormatado;
		funcaoAssinante5 = assinatura.assinante.funcao;
		complementoAssinante5 = assinatura.assinante.complemento;
		continuar();
	  }
	  
	}
}





nivelNaturezaDespesaAtual = "";
numlNaturezaDespesaAtual = "";
inscritosEmExerciciosAnterioresNP = 0.0;
inscritosEm31DezembroNP = 0.0;
liquidadosNP = 0.0;
pagosNP = 0.0;
canceladosNP = 0.0;
inscritosEmExerciciosAnterioresP = 0.0;
inscritosEm31DezembroP = 0.0;
pagosP = 0.0;
canceladosP = 0.0;
numeroElemento = "";
descricaoElemento = "";


    niveisNatureza = [:] 
    niveisNatureza[0] = [qtd : 1]
    niveisNatureza[1] = [qtd : 1]
    niveisNatureza[2] = [qtd : 2]
    niveisNatureza[3] = [qtd : 2]
    niveisNatureza[4] = [qtd : 2]
    niveisNatureza[5] = [qtd : 2]
    niveisNatureza[6] = [qtd : 2]
    niveisNatureza[7] = [qtd : 2]
    
    FORMAT_MASC_SICOFI_CONTA_PAI = []
    FORMAT_MASC_SICOFI_CONTA_PAI << [ini : 0 , fim : 1 , separador:"."]
    FORMAT_MASC_SICOFI_CONTA_PAI << [ini : 1 , fim : 1 , separador:"."]
    FORMAT_MASC_SICOFI_CONTA_PAI << [ini : 2 , fim : 2 , separador:"."]
    FORMAT_MASC_SICOFI_CONTA_PAI << [ini : 4 , fim : 2 , separador:"."]
    FORMAT_MASC_SICOFI_CONTA_PAI << [ini : 6 , fim : 2 , separador:"."]
    FORMAT_MASC_SICOFI_CONTA_PAI << [ini : 8 , fim : 2 , separador:"."]
    FORMAT_MASC_SICOFI_CONTA_PAI << [ini : 10 , fim : 2 , separador:"."]
    FORMAT_MASC_SICOFI_CONTA_PAI << [ini : 12 , fim : 2 , separador:""]
    
    MASC_SICONFI_CONTA_PAI = { masc -> 
        def final tam = 14 
        masc = masc.concat("0".multiply(tam)).take(14)
        mascFormat = ""
        for(form in FORMAT_MASC_SICOFI_CONTA_PAI){
        mascFormat  += masc.subTexto(form.ini,form.fim).concat(form.separador)
        }
        return mascFormat
    }
    
    CONTA_PAI = {param ->
        list = param.elementoFormatado.dividir(~/\./)
        //if (param.elementoFormatado.expressao(~/3\.1\.91\.13.*/).encontrouPadrao()) imprimir "lista " + list.join('')
        nivel = Integer.valueOf(param.elementoSiconfi.nivelElemento)
        niveisElementos = []
        elementoIt=listaElementos.find{it.elemento==list.join('')}
        niveisElementos.add(elemento: elementoIt?.elemento?:null, nivel: nivel)
        nivel = nivel - 1
        for(nv in nivel..1){
        qtdNivel = niveisNatureza[nv].qtd
        list[nv] = "0".multiply(qtdNivel) 
        elementoIt=listaElementos.find{it.elemento==list.join('')}
        niveisElementos.add(elemento: elementoIt?.elemento?:null, nivel: nv)
        }  
        return niveisElementos.unique()
    }    


    isConfigUf = Dados.contabilidade.v1.entidades.busca(campos : "uf" , primeiro : true).uf == "SC" ? true : false // metodo alternativo para usar o de x para, visto que o de x para é somente para SC (falar com allan)

buscaNaturezaEquivalente = { natureza_despesa -> 
    def naturezaEquivalente = ""
    switch(natureza_despesa) {
      case ~/^333093.*/:
      naturezaEquivalente = "33309300"
      break
      case ~/^333092.*/:
      naturezaEquivalente = "33309200"
      break
      case ~/^333081.*/:
      naturezaEquivalente = "33308100"
      break 
      case ~/^333041.*/:
      naturezaEquivalente = "33304100"
      break 
      case ~/^333036.*|^333039.*|^333030.*/:
      naturezaEquivalente = "33309900"
      break 
      case ~/^319013.*/:
      naturezaEquivalente = "31901399"
      break
      case ~/^319093.*|^319008.*|^319046.*|^319009.*|^319030.*|^319034.*|^319046.*|^319098.*|^319005.*|^319086.*/:
      naturezaEquivalente = "31909900"
      break      
      case ~/^319111.*/:
      naturezaEquivalente = "31919900"
      break      
      case ~/^319113.*/:
      naturezaEquivalente = "31911399"
      break
      case ~/^319173.*/:
      naturezaEquivalente = "31919900"
      break     
      case ~/^334043.*|^334039.*/:
      naturezaEquivalente = "33409900"
      break 
      case ~/^339001.*|^339003.*|^339005.*|^339009.*|^339013.*|^339042.*|^339043.*|^339051.*|^339052.*|^339094.*|^339097.*|^339085.*/:
      naturezaEquivalente = "33909900"
      break 
      case ~/^44905101.*|^44905102.*|^44905107.*|^44905181.*|^44905182.*|^44905192.*|^44905193.*|^44905197.*|^44905198.*|^44905100.*/:
      naturezaEquivalente = "44905199"
      break        
      case ~/^469073.*/:
      naturezaEquivalente = "46909900"
      break  
      case ~/^459052.*/:
      naturezaEquivalente = "45909900"
      break       
    }
   return naturezaEquivalente
}

    //Cria Lista com as Funções e Subfunções conforme SICONFI(DCA)
    listaElementos = [];
    listaElementos << [nivelElemento:"1",elemento:"30000000000000",descricaoElemento:"Despesas Correntes"];
    listaElementos << [nivelElemento:"2",elemento:"31000000000000",descricaoElemento:"Pessoal e Encargos Sociais"];
    listaElementos << [nivelElemento:"3",elemento:"31200000000000",descricaoElemento:"Transferências à União"];
    listaElementos << [nivelElemento:"3",elemento:"31220000000000",descricaoElemento:"Execução Orçamentária Delegada À União"];
    listaElementos << [nivelElemento:"3",elemento:"31300000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"31310000000000",descricaoElemento:"Transferências A Estados E Ao Distrito Federal - Fundo A Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"31320000000000",descricaoElemento:"Execução Orçamentária Delegada A Estados E Ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"31350000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Estados E Ao Distrito Federal À Conta De Recursos De Que Tratam Os §§ 1º E 2º Do Art 24 Da Lei Complementar Nº 141, De 2012  - Restos A Pagar Cancelados"];
    listaElementos << [nivelElemento:"3",elemento:"31360000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Estados E Ao Distrito Federal À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar Nº 141, De 2012  - Diferença Do Mínimo Não Aplicado Em Exercícios Anteriores"];
    listaElementos << [nivelElemento:"3",elemento:"31400000000000",descricaoElemento:"Transferências a Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"31410000000000",descricaoElemento:"Transferências A Municípios - Fundo A Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"31420000000000",descricaoElemento:"Execução Orçamentária Delegada A Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"31450000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Municípios À Conta De Recursos De Que Tratam Os §§ 1º E 2º Do Art 24 Da Lei Complementar Nº 141, De 2012 -Restos A Pagar Cancelados"];
    listaElementos << [nivelElemento:"3",elemento:"31460000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Municípios À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar Nº 141, De 2012  - Diferença Do Mínimo Não Aplicado Em Exercícios Anteriores"];
    listaElementos << [nivelElemento:"3",elemento:"31500000000000",descricaoElemento:"Transferências a Instituições Sem Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"31600000000000",descricaoElemento:"Transferências A Instituições Privadas Com Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"31670000000000",descricaoElemento:"Execução De Contrato De Parceria Público-Privada - Ppp"];
    listaElementos << [nivelElemento:"3",elemento:"31700000000000",descricaoElemento:"Transferencia A Instituicoes Multigovernamentais"];
    listaElementos << [nivelElemento:"3",elemento:"31710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
    listaElementos << [nivelElemento:"3",elemento:"31720000000000",descricaoElemento:"Execução Orçamentária Delegada A Consórcios Públicos"];
    listaElementos << [nivelElemento:"3",elemento:"31730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"31740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"31750000000000",descricaoElemento:"Transferências A Instituições Multigovernamentais À Conta De Recursos De Que Tratam Os §§ 1º E 2º Do Art 24 Da Lei Complementar Nº 141, De 2012 - Restos A Pagar Cancelados"];
    listaElementos << [nivelElemento:"3",elemento:"31760000000000",descricaoElemento:"Transferências A Instituições Multigovernamentais À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar Nº 141, De 2012  - Diferença Do Mínimo Não Aplicado Em Exercícios Anteriores"];
    listaElementos << [nivelElemento:"3",elemento:"31800000000000",descricaoElemento:"Transferências ao Exterior"];
    listaElementos << [nivelElemento:"3",elemento:"31900000000000",descricaoElemento:"Aplicações Diretas"];
    listaElementos << [nivelElemento:"4",elemento:"31900100000000",descricaoElemento:"Aposentadorias do RPPS, Reserva Remunerada e Reformas dos Militares"];
    listaElementos << [nivelElemento:"4",elemento:"31900300000000",descricaoElemento:"Pensões do RPPS e do Militar"];
    listaElementos << [nivelElemento:"4",elemento:"31900400000000",descricaoElemento:"Contratação por Tempo Determinado"];
    //listaElementos << [nivelElemento:"4",elemento:"31900500000000",descricaoElemento:"Outros Benefícios Previdenciários do Servidor ou do Militar"];
    listaElementos << [nivelElemento:"4",elemento:"31900700000000",descricaoElemento:"Contribuição a Entidades Fechadas de Previdência"];
    //listaElementos << [nivelElemento:"4",elemento:"31900800000000",descricaoElemento:"Outros Benefícios Assistenciais do Servidor ou do Militar"];
    listaElementos << [nivelElemento:"4",elemento:"31901100000000",descricaoElemento:"Vencimentos e Vantagens Fixas - Pessoal Civil"];
    listaElementos << [nivelElemento:"4",elemento:"31901200000000",descricaoElemento:"Vencimentos e Vantagens Fixas - Pessoal Militar"];
    listaElementos << [nivelElemento:"4",elemento:"31901300000000",descricaoElemento:"Obrigações Patronais"];
    listaElementos << [nivelElemento:"5",elemento:"31901301000000",descricaoElemento:"FGTS"];
    listaElementos << [nivelElemento:"5",elemento:"31901302000000",descricaoElemento:"Contribuições Previdenciárias - INSS"];
    listaElementos << [nivelElemento:"5",elemento:"31901304000000",descricaoElemento:"Contribuição De Salário-Educação"];
    listaElementos << [nivelElemento:"5",elemento:"31901308000000",descricaoElemento:"Plano de Seg. Soc. do Servidor - Pessoal Ativo"];
    listaElementos << [nivelElemento:"5",elemento:"31901309000000",descricaoElemento:"Contribuição De Salário-Educação"];
    listaElementos << [nivelElemento:"5",elemento:"31901310000000",descricaoElemento:"Contribuições Previdenciárias - Rpps - Pessoal Inativo"];
    listaElementos << [nivelElemento:"5",elemento:"31901311000000",descricaoElemento:"Fgts - Pdv"];
    listaElementos << [nivelElemento:"5",elemento:"31901318000000",descricaoElemento:"Contribuição Para O Pis/Pasep S/Folha Pagto"];
    listaElementos << [nivelElemento:"5",elemento:"31901340000000",descricaoElemento:"Encargos De Pessoal Requisit De Outros Entes"];
    listaElementos << [nivelElemento:"5",elemento:"31901399000000",descricaoElemento:"Outras Obrigações Patronais"];
    listaElementos << [nivelElemento:"4",elemento:"31901600000000",descricaoElemento:"Outras Despesas Variáveis - Pessoal Civil"];
    listaElementos << [nivelElemento:"4",elemento:"31901700000000",descricaoElemento:"Outras Despesas Variáveis - Pessoal Militar"];
    listaElementos << [nivelElemento:"4",elemento:"31906700000000",descricaoElemento:"Depósitos Compulsórios"];
    listaElementos << [nivelElemento:"4",elemento:"31909100000000",descricaoElemento:"Sentenças Judiciais"];
    listaElementos << [nivelElemento:"4",elemento:"31909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
    listaElementos << [nivelElemento:"4",elemento:"31909400000000",descricaoElemento:"Indenizações e Restituições Trabalhistas"];
    listaElementos << [nivelElemento:"4",elemento:"31909600000000",descricaoElemento:"Ressarcimento de Despesas de Pessoal Requisitado"];
    listaElementos << [nivelElemento:"4",elemento:"31909900000000",descricaoElemento:"A Classificar"];
    listaElementos << [nivelElemento:"3",elemento:"31910000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação entre Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social"];
    listaElementos << [nivelElemento:"4",elemento:"31910400000000",descricaoElemento:"Contratação por Tempo Determinado"];
    listaElementos << [nivelElemento:"4",elemento:"31911300000000",descricaoElemento:"Contribuições Patronais"];
    listaElementos << [nivelElemento:"5",elemento:"31911302000000",descricaoElemento:"Contribuições Previdenciárias - Inss"];
    listaElementos << [nivelElemento:"5",elemento:"31911304000000",descricaoElemento:"Contratação De Salário-Educação"];
    listaElementos << [nivelElemento:"5",elemento:"31911308000000",descricaoElemento:"Contribuições Previdenciárias - Rpps - Pessoal Ativo - Plano Previdenciário"];
    listaElementos << [nivelElemento:"5",elemento:"31911309000000",descricaoElemento:"Seguros De Acidentes Do Trabalho"];
    listaElementos << [nivelElemento:"5",elemento:"31911310000000",descricaoElemento:"Contribuições Previdenciárias - Rpps - Pessoal Inativo E Pensionista - Plano Previdenciário"];
    listaElementos << [nivelElemento:"5",elemento:"31911311000000",descricaoElemento:"Contribuições Previdenciárias - Rpps - Pessoal Ativo - Plano Financeiro"];
    listaElementos << [nivelElemento:"5",elemento:"31911312000000",descricaoElemento:"Contribuições Previdenciárias - Rpps - Pessoal Inativo E Pensionista - Plano Financeiro"];
    listaElementos << [nivelElemento:"5",elemento:"31911320000000",descricaoElemento:"Alíquota Suplementar De Contribuição Previdenciária -  Pessoal Ativo - Plano Previdenciário"];
    listaElementos << [nivelElemento:"5",elemento:"31911321000000",descricaoElemento:"Alíquota Suplementar De Contribuição Previdenciária -  Pessoal Inativo E Pensionista - Plano Previdenciário"];
    listaElementos << [nivelElemento:"5",elemento:"31911322000000",descricaoElemento:"Alíquota Suplementar De Contribuição Previdenciária -  Pessoal Ativo - Plano Financeiro"];
    listaElementos << [nivelElemento:"5",elemento:"31911323000000",descricaoElemento:"Alíquota Suplementar De Contribuição Previdenciária -  Pessoal Inativo E Pensionista - Plano Financeiro"];
    listaElementos << [nivelElemento:"5",elemento:"31911399000000",descricaoElemento:"Outras Obrigações Patronais - Intraorçamentária"];
    listaElementos << [nivelElemento:"4",elemento:"31919100000000",descricaoElemento:"Sentenças Judiciais"];
    listaElementos << [nivelElemento:"4",elemento:"31919200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
    listaElementos << [nivelElemento:"4",elemento:"31919400000000",descricaoElemento:"Indenizações e Restituições Trabalhistas"];
    listaElementos << [nivelElemento:"4",elemento:"31919600000000",descricaoElemento:"Ressarcimento de Despesas de Pessoal Requisitado"];
    listaElementos << [nivelElemento:"4",elemento:"31919900000000",descricaoElemento:"A Classificar"];
    listaElementos << [nivelElemento:"3",elemento:"31930000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação De Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social Com Consórcio Público Do Qual O Ente Participe"];
    listaElementos << [nivelElemento:"3",elemento:"31940000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação De Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social Com Consórcio Público Do Qual O Ente Não Participe"];
    listaElementos << [nivelElemento:"3",elemento:"31950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"31960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"31990000000000",descricaoElemento:"A Definir"];
    listaElementos << [nivelElemento:"2",elemento:"32000000000000",descricaoElemento:"Juros e Encargos da Dívida"];
    listaElementos << [nivelElemento:"3",elemento:"32200000000000",descricaoElemento:"Transferências À União"];
    listaElementos << [nivelElemento:"3",elemento:"32220000000000",descricaoElemento:"Execução Orçamentária Delegada À União"];
    listaElementos << [nivelElemento:"3",elemento:"32300000000000",descricaoElemento:"Transferências A Estados E Ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"32310000000000",descricaoElemento:"Transferências A Estados E Ao Distrito Federal - Fundo A Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"32320000000000",descricaoElemento:"Execução Orçamentária Delegada A Estados E Ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"32350000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Estados E Ao Distrito Federal À Conta De Recursos De Que Tratam Os §§ 1o E 2o Do Art 24 Da Lei Complementar No 141, De 2012"];
    listaElementos << [nivelElemento:"3",elemento:"32360000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Estados E Ao Distrito Federal À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar No 141, De 2012"];
    listaElementos << [nivelElemento:"3",elemento:"32400000000000",descricaoElemento:"Transferências A Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"32410000000000",descricaoElemento:"Transferências A Municípios - Fundo A Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"32420000000000",descricaoElemento:"Execução Orçamentária Delegada A Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"32450000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Municípios À Conta De Recursos De Que Tratam Os §§ 1o E 2o Do Art 24 Da Lei Complementar No 141, De 2012"];
    listaElementos << [nivelElemento:"3",elemento:"32460000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Municípios À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar No 141, De 2012"];
    listaElementos << [nivelElemento:"3",elemento:"32500000000000",descricaoElemento:"Transferências A Instituições Privadas Sem Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"32600000000000",descricaoElemento:"Transferências A Instituições Privadas Com Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"32670000000000",descricaoElemento:"Execução De Contrato De Parceria Público-Privada - Ppp"];
    listaElementos << [nivelElemento:"3",elemento:"32700000000000",descricaoElemento:"Transf A Instituicoes Multigovernamentais"];
    listaElementos << [nivelElemento:"3",elemento:"32710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
    listaElementos << [nivelElemento:"3",elemento:"32720000000000",descricaoElemento:"Execução Orçamentária Delegada A Consórcios Públicos"];
    listaElementos << [nivelElemento:"3",elemento:"32730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar nº 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"32740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar nº 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"32750000000000",descricaoElemento:"Transferências A Instituições Multigovernamentais À Conta De Recursos De Que Tratam Os §§ 1o E 2o Do Art 24 Da Lei Complementar No 141, De 2012"];
    listaElementos << [nivelElemento:"3",elemento:"32760000000000",descricaoElemento:"Transferências A Instituições Multigovernamentais À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar No 141, De 2012"];
    listaElementos << [nivelElemento:"3",elemento:"32800000000000",descricaoElemento:"Transferências Ao Exterior"];
    listaElementos << [nivelElemento:"3",elemento:"32900000000000",descricaoElemento:"Aplicações Diretas"];
    listaElementos << [nivelElemento:"4",elemento:"32902100000000",descricaoElemento:"Juros sobre a Dívida por Contrato"];
    listaElementos << [nivelElemento:"4",elemento:"32902200000000",descricaoElemento:"Outros Encargos sobre a Dívida por Contrato"];
    listaElementos << [nivelElemento:"4",elemento:"32902300000000",descricaoElemento:"Juros, Deságios e Descontos da Dívida Mobiliária"];
    listaElementos << [nivelElemento:"4",elemento:"32902400000000",descricaoElemento:"Outros Encargos sobre a Dívida Mobiliária"];
    listaElementos << [nivelElemento:"4",elemento:"32902500000000",descricaoElemento:"Encargos sobre Operações de Crédito por Antecipação da Receita"];
    listaElementos << [nivelElemento:"4",elemento:"32909100000000",descricaoElemento:"Sentenças Judiciais"];
    listaElementos << [nivelElemento:"4",elemento:"32909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
    listaElementos << [nivelElemento:"4",elemento:"32909300000000",descricaoElemento:"Indenizações e Restituições"];
    listaElementos << [nivelElemento:"4",elemento:"32909900000000",descricaoElemento:"A Classificar"];
    listaElementos << [nivelElemento:"3",elemento:"32910000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação Entre Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social"];
    listaElementos << [nivelElemento:"3",elemento:"32930000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação De Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social Com Consórcio Público Do Qual O Ente Participe"];
    listaElementos << [nivelElemento:"3",elemento:"32940000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação De Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social Com Consórcio Público Do Qual O Ente Não Participe"];
    listaElementos << [nivelElemento:"3",elemento:"32950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"32960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"32990000000000",descricaoElemento:"A Definir"];
    listaElementos << [nivelElemento:"2",elemento:"33000000000000",descricaoElemento:"Outras Despesas Correntes"];
    listaElementos << [nivelElemento:"3",elemento:"33200000000000",descricaoElemento:"Transferências à União"];
    listaElementos << [nivelElemento:"3",elemento:"33220000000000",descricaoElemento:"Execução Orçamentária Delegada à União"];
    listaElementos << [nivelElemento:"3",elemento:"33300000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal"];
    listaElementos << [nivelElemento:"4",elemento:"33304100000000",descricaoElemento:"Contribuições"];
    listaElementos << [nivelElemento:"4",elemento:"33308100000000",descricaoElemento:"Distribuição Constitucional ou Legal de Receitas"];
    listaElementos << [nivelElemento:"4",elemento:"33309200000000",descricaoElemento:"Despesas De Exercícios Anteriores"];
    listaElementos << [nivelElemento:"4",elemento:"33309300000000",descricaoElemento:"Indenizações E Restituições"];
    listaElementos << [nivelElemento:"4",elemento:"33309900000000",descricaoElemento:"A Classificar"];
    listaElementos << [nivelElemento:"3",elemento:"33310000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal - Fundo a Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"33320000000000",descricaoElemento:"Execução Orçamentária Delegada a Estados e ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"33350000000000",descricaoElemento:"Transferências Fundo a Fundo aos Estados e ao Distrito Federal à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"33360000000000",descricaoElemento:"Transferências Fundo a Fundo aos Estados e ao Distrito Federal à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"33400000000000",descricaoElemento:"Transferências a Municípios"];
    listaElementos << [nivelElemento:"4",elemento:"33403000000000",descricaoElemento:"Material De Consumo"];
    listaElementos << [nivelElemento:"4",elemento:"33404100000000",descricaoElemento:"Contribuições"];
    listaElementos << [nivelElemento:"4",elemento:"33408100000000",descricaoElemento:"Distribuição Constitucional ou Legal de Receitas"];
    listaElementos << [nivelElemento:"4",elemento:"33409100000000",descricaoElemento:"Sentenças Judiciais"];
    listaElementos << [nivelElemento:"4",elemento:"33409200000000",descricaoElemento:"Despesas De Exercicios Anteriores"];
    listaElementos << [nivelElemento:"4",elemento:"33409300000000",descricaoElemento:"Indenizações E Restituições"];
    listaElementos << [nivelElemento:"4",elemento:"33409900000000",descricaoElemento:"A Classificar"];
    listaElementos << [nivelElemento:"3",elemento:"33410000000000",descricaoElemento:"Transferências a Municípios - Fundo a Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"33420000000000",descricaoElemento:"Execução Orçamentária Delegada a Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"33450000000000",descricaoElemento:"Transferências Fundo a Fundo aos Municípios à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"33460000000000",descricaoElemento:"Transferências Fundo a Fundo aos Municípios à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"33500000000000",descricaoElemento:"Transferências a Instituições Privadas sem Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"33600000000000",descricaoElemento:"Transferências a Instituições Privadas com Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"33670000000000",descricaoElemento:"Execução de Contrato de Parceria Público-Privada - PPP"];
    listaElementos << [nivelElemento:"3",elemento:"33700000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais"];
    listaElementos << [nivelElemento:"3",elemento:"33710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
    listaElementos << [nivelElemento:"3",elemento:"33720000000000",descricaoElemento:"Execução Orçamentária Delegada a Consórcios Públicos"];
    listaElementos << [nivelElemento:"3",elemento:"33730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"33740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"33750000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"33760000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"33800000000000",descricaoElemento:"Transferências ao Exterior"];
    listaElementos << [nivelElemento:"3",elemento:"33900000000000",descricaoElemento:"Aplicações Diretas"];
    listaElementos << [nivelElemento:"4",elemento:"33900400000000",descricaoElemento:"Contratação por Tempo Determinado"];
    listaElementos << [nivelElemento:"4",elemento:"33900600000000",descricaoElemento:"Benefício Mensal ao Deficiente e ao Idoso"];
    listaElementos << [nivelElemento:"4",elemento:"33900800000000",descricaoElemento:"Outros Benefícios Assistenciais do servidor e do militar"];
    listaElementos << [nivelElemento:"4",elemento:"33901000000000",descricaoElemento:"Seguro Desemprego e Abono Salarial"];
    listaElementos << [nivelElemento:"4",elemento:"33901400000000",descricaoElemento:"Diárias - Civil"];
    listaElementos << [nivelElemento:"4",elemento:"33901500000000",descricaoElemento:"Diárias - Militar"];
    listaElementos << [nivelElemento:"4",elemento:"33901800000000",descricaoElemento:"Auxílio Financeiro a Estudantes"];
    listaElementos << [nivelElemento:"4",elemento:"33901900000000",descricaoElemento:"Auxílio-Fardamento"];
    listaElementos << [nivelElemento:"4",elemento:"33902000000000",descricaoElemento:"Auxílio Financeiro a Pesquisadores"];
    //listaElementos << [nivelElemento:"4",elemento:"33902600000000",descricaoElemento:"Obrigações Decorrentes de Política Monetária"];
    listaElementos << [nivelElemento:"4",elemento:"33902700000000",descricaoElemento:"Encargos pela Honra de Avais, Garantias, Seguros e Similares"];
    listaElementos << [nivelElemento:"4",elemento:"33902800000000",descricaoElemento:"Remuneração de Cotas de Fundos Autárquicos"];
    listaElementos << [nivelElemento:"4",elemento:"33902900000000",descricaoElemento:"Distribuição de Resultado de Empresas Estatais Dependentes"];
    listaElementos << [nivelElemento:"4",elemento:"33903000000000",descricaoElemento:"Material de Consumo"];
    listaElementos << [nivelElemento:"4",elemento:"33903100000000",descricaoElemento:"Premiações Culturais, Artísticas, Científicas, Desportivas e Outras"];
    listaElementos << [nivelElemento:"4",elemento:"33903200000000",descricaoElemento:"Material, Bem ou Serviço para Distribuição Gratuita"];
    listaElementos << [nivelElemento:"4",elemento:"33903300000000",descricaoElemento:"Passagens e Despesas com Locomoção"];
    listaElementos << [nivelElemento:"4",elemento:"33903400000000",descricaoElemento:"Outras Despesas de Pessoal decorrentes de Contratos de Terceirização"];
    listaElementos << [nivelElemento:"4",elemento:"33903500000000",descricaoElemento:"Serviços de Consultoria"];
    listaElementos << [nivelElemento:"4",elemento:"33903600000000",descricaoElemento:"Outros Serviços de Terceiros - Pessoa Física"];
    listaElementos << [nivelElemento:"4",elemento:"33903700000000",descricaoElemento:"Locação de Mão-de-Obra"];
    listaElementos << [nivelElemento:"4",elemento:"33903800000000",descricaoElemento:"Arrendamento Mercantil"];
    listaElementos << [nivelElemento:"4",elemento:"33903900000000",descricaoElemento:"Outros Serviços de Terceiros - Pessoa Jurídica"];
    listaElementos << [nivelElemento:"4",elemento:"33904000000000",descricaoElemento:"Serviços De Tecnologia Da Informação e Comunicação - PJ"];
    listaElementos << [nivelElemento:"4",elemento:"33904100000000",descricaoElemento:"Contribuições"];
    listaElementos << [nivelElemento:"4",elemento:"33904500000000",descricaoElemento:"Subvenções Econômicas"];
    listaElementos << [nivelElemento:"4",elemento:"33904600000000",descricaoElemento:"Auxílio-Alimentação"];
    listaElementos << [nivelElemento:"4",elemento:"33904700000000",descricaoElemento:"Obrigações Tributárias e Contributivas"];
    listaElementos << [nivelElemento:"4",elemento:"33904800000000",descricaoElemento:"Outros Auxílios Financeiros a Pessoas Físicas"];
    listaElementos << [nivelElemento:"4",elemento:"33904900000000",descricaoElemento:"Auxílio-Transporte"];
    listaElementos << [nivelElemento:"4",elemento:"33905300000000",descricaoElemento:"Aposentadorias do RGPS - Área Rural"];
    listaElementos << [nivelElemento:"4",elemento:"33905400000000",descricaoElemento:"Aposentadorias do RGPS - Área Urbana"];
    listaElementos << [nivelElemento:"4",elemento:"33905500000000",descricaoElemento:"Pensões do RGPS - Área Rural"];
    listaElementos << [nivelElemento:"4",elemento:"33905600000000",descricaoElemento:"Pensões do RGPS - Área Urbana"];
    listaElementos << [nivelElemento:"4",elemento:"33905700000000",descricaoElemento:"Outros Benefícios do RGPS - Área Rural"];
    listaElementos << [nivelElemento:"4",elemento:"33905800000000",descricaoElemento:"Outros Benefícios do RGPS - Área Urbana"];
    listaElementos << [nivelElemento:"4",elemento:"33905900000000",descricaoElemento:"Pensões Especiais"];
    listaElementos << [nivelElemento:"4",elemento:"33906700000000",descricaoElemento:"Depósitos Compulsórios"];
    listaElementos << [nivelElemento:"4",elemento:"33909100000000",descricaoElemento:"Sentenças Judiciais"];
    listaElementos << [nivelElemento:"4",elemento:"33909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
    listaElementos << [nivelElemento:"4",elemento:"33909300000000",descricaoElemento:"Indenizações e Restituições"];
    listaElementos << [nivelElemento:"4",elemento:"33909500000000",descricaoElemento:"Indenização pela Execução de Trabalhos de Campo"];
    listaElementos << [nivelElemento:"4",elemento:"33909600000000",descricaoElemento:"Ressarcimento de Despesas de Pessoal Requisitado"];
    listaElementos << [nivelElemento:"4",elemento:"33909800000000",descricaoElemento:"Compensações ao RGPS"];
    listaElementos << [nivelElemento:"4",elemento:"33909900000000",descricaoElemento:"A Classificar"];
    listaElementos << [nivelElemento:"3",elemento:"33910000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação Entre Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social"];
	listaElementos << [nivelElemento:"3",elemento:"33920000000000",descricaoElemento:"Aplicação Direta De Recursos  Recebidos De Outros Entes"];
    listaElementos << [nivelElemento:"3",elemento:"33930000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação de Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social com Consórcio Público do qual o Ente Participe"];
    listaElementos << [nivelElemento:"3",elemento:"33940000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação de Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social com Consórcio Público do qual o Ente Não Participe"];
    listaElementos << [nivelElemento:"3",elemento:"33950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"33960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"33990000000000",descricaoElemento:"A Definir"];
    listaElementos << [nivelElemento:"1",elemento:"40000000000000",descricaoElemento:"Despesas de Capital"];
    listaElementos << [nivelElemento:"2",elemento:"44000000000000",descricaoElemento:"Investimentos"];
    listaElementos << [nivelElemento:"3",elemento:"44200000000000",descricaoElemento:"Transferências à União"];
    listaElementos << [nivelElemento:"3",elemento:"44220000000000",descricaoElemento:"Execução Orçamentária Delegada à União"];
    listaElementos << [nivelElemento:"3",elemento:"44300000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"44310000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal - Fundo a Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"44320000000000",descricaoElemento:"Execução Orçamentária Delegada a Estados e ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"44350000000000",descricaoElemento:"Transferências Fundo a Fundo aos Estados e ao Distrito Federal à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"44360000000000",descricaoElemento:"Transferências Fundo a Fundo aos Estados e ao Distrito Federal à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"44400000000000",descricaoElemento:"Transferências a Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"44410000000000",descricaoElemento:"Transferências a Municípios - Fundo a Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"44420000000000",descricaoElemento:"Execução Orçamentária Delegada a Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"44450000000000",descricaoElemento:"Transferências Fundo a Fundo aos Municípios à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"44460000000000",descricaoElemento:"Transferências Fundo a Fundo aos Municípios à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"44500000000000",descricaoElemento:"Transferências a Instituições Privadas sem Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"44600000000000",descricaoElemento:"Transferências a Instituições Privadas com Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"44670000000000",descricaoElemento:"Execução De Contrato De Parceria Público - Privada"];
    listaElementos << [nivelElemento:"3",elemento:"44700000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais"];
    listaElementos << [nivelElemento:"3",elemento:"44710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
    listaElementos << [nivelElemento:"3",elemento:"44720000000000",descricaoElemento:"Execução Orçamentária Delegada a Consórcios Públicos"];
    listaElementos << [nivelElemento:"3",elemento:"44730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"44740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"44750000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"44760000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"44800000000000",descricaoElemento:"Transferências ao Exterior"];
    listaElementos << [nivelElemento:"3",elemento:"44900000000000",descricaoElemento:"Aplicações Diretas"];
    listaElementos << [nivelElemento:"4",elemento:"44900400000000",descricaoElemento:"Contratação por Tempo Determinado"];
    listaElementos << [nivelElemento:"4",elemento:"44901400000000",descricaoElemento:"Diárias - Civil"];
    listaElementos << [nivelElemento:"4",elemento:"44901500000000",descricaoElemento:"Diárias - Militar"];
    listaElementos << [nivelElemento:"4",elemento:"44901700000000",descricaoElemento:"Outras Despesas Variáveis - Pessoal Militar"];
    listaElementos << [nivelElemento:"4",elemento:"44901800000000",descricaoElemento:"Auxílio Financeiro a Estudantes"];
    listaElementos << [nivelElemento:"4",elemento:"44902000000000",descricaoElemento:"Auxílio Financeiro a Pesquisadores"];
    listaElementos << [nivelElemento:"4",elemento:"44903000000000",descricaoElemento:"Material de Consumo"];
    listaElementos << [nivelElemento:"4",elemento:"44903300000000",descricaoElemento:"Passagens e Despesas com Locomoção"];
    listaElementos << [nivelElemento:"4",elemento:"44903500000000",descricaoElemento:"Serviços de Consultoria"];
    listaElementos << [nivelElemento:"4",elemento:"44903600000000",descricaoElemento:"Outros Serviços de Terceiros - Pessoa Física"];
    listaElementos << [nivelElemento:"4",elemento:"44903700000000",descricaoElemento:"Locação de Mão-de-Obra"];
    listaElementos << [nivelElemento:"4",elemento:"44903900000000",descricaoElemento:"Outros Serviços de Terceiros - Pessoa Jurídica"];
    listaElementos << [nivelElemento:"4",elemento:"44904000000000",descricaoElemento:"Serviços De Tecnologia Da Informação E Comunicação - Pj"];
    listaElementos << [nivelElemento:"4",elemento:"44904700000000",descricaoElemento:"Obrigações Tributárias e Contributivas"];
    listaElementos << [nivelElemento:"4",elemento:"44905100000000",descricaoElemento:"Obras e Instalações"];
    listaElementos << [nivelElemento:"5",elemento:"44905180000000",descricaoElemento:"Estudos E Projetos"];
    listaElementos << [nivelElemento:"5",elemento:"44905191000000",descricaoElemento:"Obras em Andamento"];
    listaElementos << [nivelElemento:"5",elemento:"44905199000000",descricaoElemento:"Demais Obras e Instalações"];
    listaElementos << [nivelElemento:"4",elemento:"44905200000000",descricaoElemento:"Equipamentos e Material Permanente"];
    listaElementos << [nivelElemento:"4",elemento:"44906100000000",descricaoElemento:"Aquisição de Imóveis"];
    listaElementos << [nivelElemento:"4",elemento:"44909100000000",descricaoElemento:"Sentenças Judiciais"];
    listaElementos << [nivelElemento:"4",elemento:"44909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
    listaElementos << [nivelElemento:"4",elemento:"44909300000000",descricaoElemento:"Indenizações e Restituições"];
    listaElementos << [nivelElemento:"4",elemento:"44909900000000",descricaoElemento:"A Classificar"];
    listaElementos << [nivelElemento:"3",elemento:"44910000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação entre Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social"];
    listaElementos << [nivelElemento:"3",elemento:"44930000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação de Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social com Consórcio Público do qual o Ente Participe"];
    listaElementos << [nivelElemento:"3",elemento:"44940000000000",descricaoElemento:"Aplicação Direta Decorrente de Operação de Órgãos, Fundos e Entidades Integrantes dos Orçamentos Fiscal e da Seguridade Social com Consórcio Público do qual o Ente Não Participe"];
    listaElementos << [nivelElemento:"3",elemento:"44950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"44960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"44990000000000",descricaoElemento:"A Definir"];
    listaElementos << [nivelElemento:"2",elemento:"45000000000000",descricaoElemento:"Inversões Financeiras"];
    listaElementos << [nivelElemento:"3",elemento:"45200000000000",descricaoElemento:"Transferências à União"];
    listaElementos << [nivelElemento:"3",elemento:"45220000000000",descricaoElemento:"Execução Orçamentária Delegada À União"];
    listaElementos << [nivelElemento:"3",elemento:"45300000000000",descricaoElemento:"Transferências a Estados e ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"45310000000000",descricaoElemento:"Transferências a Estados e DF - Fundo a Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"45320000000000",descricaoElemento:"Execução Orçamentária Delegada a Estados e ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"45350000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Estados E Ao Distrito Federal À Conta De Recursos De Que Tratam Os §§ 1º E 2º Do Art 24 Da Lei Complementar Nº 141, De 2012  - Restos A Pagar Cancelados"];
    listaElementos << [nivelElemento:"3",elemento:"45360000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Estados E Ao Distrito Federal À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar Nº 141, De 2012  - Diferença Do Mínimo Não Aplicado Em Exercícios Anteriores"];
    listaElementos << [nivelElemento:"3",elemento:"45400000000000",descricaoElemento:"Transferências a Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"45410000000000",descricaoElemento:"Transferências A Municípios - Fundo A Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"45420000000000",descricaoElemento:"Execução Orçamentária Delegada a Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"45450000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Municípios À Conta De Recursos De Que Tratam Os §§ 1º E 2º Do Art 24 Da Lei Complementar Nº 141, De 2012 - Restos A Pagar Cancelados"];
    listaElementos << [nivelElemento:"3",elemento:"45460000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Municípios À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar Nº 141, De 2012  - Diferença Do Mínimo Não Aplicado Em Exercícios Anteriores"];
    listaElementos << [nivelElemento:"3",elemento:"45500000000000",descricaoElemento:"Transferências a Instituições Privadas sem Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"45600000000000",descricaoElemento:"Transferências a Instituições Privadas com Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"45670000000000",descricaoElemento:"Execução de Contrato de Parceria Público-Privada - PPP"];
    listaElementos << [nivelElemento:"3",elemento:"45700000000000",descricaoElemento:"Transferências a Instituições Multigovernamentais"];
    listaElementos << [nivelElemento:"3",elemento:"45710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
    listaElementos << [nivelElemento:"3",elemento:"45720000000000",descricaoElemento:"Execução Orçamentária Delegada a Consórcios Públicos"];
    listaElementos << [nivelElemento:"3",elemento:"45730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"45740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"45750000000000",descricaoElemento:"Transferências A Instituições Multigovernamentais À Conta De Recursos De Que Tratam Os §§ 1o E 2o Do Art 24 Da Lei Complementar No 141, De 2012"];
    listaElementos << [nivelElemento:"3",elemento:"45760000000000",descricaoElemento:"Transferências A Instituições Multigovernamentais À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar No 141, De 2012"];
    listaElementos << [nivelElemento:"3",elemento:"45800000000000",descricaoElemento:"Transferências ao Exterior"];
    listaElementos << [nivelElemento:"3",elemento:"45900000000000",descricaoElemento:"Aplicações Diretas"];
    listaElementos << [nivelElemento:"4",elemento:"45902700000000",descricaoElemento:"Encargos pela Honra de Avais, Garantias, Seguros e Similares"];
    listaElementos << [nivelElemento:"4",elemento:"45906100000000",descricaoElemento:"Aquisição de Imóveis"];
    listaElementos << [nivelElemento:"4",elemento:"45906200000000",descricaoElemento:"Aquisição de Produtos para Revenda"];
    listaElementos << [nivelElemento:"4",elemento:"45906300000000",descricaoElemento:"Aquisição de Títulos de Crédito"];
    listaElementos << [nivelElemento:"4",elemento:"45906400000000",descricaoElemento:"Aquisição de Títulos Representativos de Capital já Integralizado"];
    listaElementos << [nivelElemento:"4",elemento:"45906500000000",descricaoElemento:"Constituição ou Aumento de Capital de Empresas"];
    listaElementos << [nivelElemento:"4",elemento:"45906600000000",descricaoElemento:"Concessão de Empréstimos e Financiamentos"];
    listaElementos << [nivelElemento:"4",elemento:"45906700000000",descricaoElemento:"Depósitos Compulsórios"];
    listaElementos << [nivelElemento:"4",elemento:"45908400000000",descricaoElemento:"Despesas Decorrentes da Participação em Fundos, Organismos ou Entidades Assemelhadas, Nacionais e Internacionais"];
    listaElementos << [nivelElemento:"4",elemento:"45909100000000",descricaoElemento:"Sentenças Judiciais"];
    listaElementos << [nivelElemento:"4",elemento:"45909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
    listaElementos << [nivelElemento:"4",elemento:"45909300000000",descricaoElemento:"Indenizações e Restituições"];
    listaElementos << [nivelElemento:"4",elemento:"45909900000000",descricaoElemento:"A Classificar"];
    listaElementos << [nivelElemento:"3",elemento:"45910000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação Entre Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social"];
    listaElementos << [nivelElemento:"3",elemento:"45930000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação De Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social Com Consórcio Público Do Qual O Ente Participe"];
    listaElementos << [nivelElemento:"3",elemento:"45940000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação De Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social Com Consórcio Público Do Qual O Ente Não Participe"];
    listaElementos << [nivelElemento:"3",elemento:"45950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"45960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata o art. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"45990000000000",descricaoElemento:"A Definir"];
    listaElementos << [nivelElemento:"2",elemento:"46000000000000",descricaoElemento:"Amortização da Dívida"];
    listaElementos << [nivelElemento:"3",elemento:"46200000000000",descricaoElemento:"Transferências À União"];
    listaElementos << [nivelElemento:"3",elemento:"46220000000000",descricaoElemento:"Execução Orçamentária Delegada À União"];
    listaElementos << [nivelElemento:"3",elemento:"46300000000000",descricaoElemento:"Transferências A Estados E Ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"46310000000000",descricaoElemento:"Transferências A Estados E Ao Distrito Federal - Fundo A Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"46320000000000",descricaoElemento:"Execução Orçamentária Delegada A Estados E Ao Distrito Federal"];
    listaElementos << [nivelElemento:"3",elemento:"46350000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Estados E Ao Distrito Federal À Conta De Recursos De Que Tratam Os §§ 1º E 2º Do Art 24 Da Lei Complementar Nº 141, De 2012  - Restos A Pagar Cancelados"];
    listaElementos << [nivelElemento:"3",elemento:"46360000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Estados E Ao Distrito Federal À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar Nº 141, De 2012  - Diferença Do Mínimo Não Aplicado Em Exercícios Anteriores"];
    listaElementos << [nivelElemento:"3",elemento:"46400000000000",descricaoElemento:"Transferências A Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"46410000000000",descricaoElemento:"Transferências A Municípios - Fundo A Fundo"];
    listaElementos << [nivelElemento:"3",elemento:"46420000000000",descricaoElemento:"Execução Orçamentária Delegada A Municípios"];
    listaElementos << [nivelElemento:"3",elemento:"46450000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Municípios À Conta De Recursos De Que Tratam Os §§ 1º E 2º Do Art 24 Da Lei Complementar Nº 141, De 2012 - Restos A Pagar Cancelados"];
    listaElementos << [nivelElemento:"3",elemento:"46460000000000",descricaoElemento:"Transferências Fundo A Fundo Aos Municípios À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar Nº 141, De 2012  - Diferença Do Mínimo Não Aplicado Em Exercícios Anteriores"];
    listaElementos << [nivelElemento:"3",elemento:"46500000000000",descricaoElemento:"Transferências A Instituições Privadas Sem Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"46600000000000",descricaoElemento:"Transferências A Instituições Privadas Com Fins Lucrativos"];
    listaElementos << [nivelElemento:"3",elemento:"46670000000000",descricaoElemento:"Execução De Contrato De Parceria Público-Privada - Ppp"];
    listaElementos << [nivelElemento:"3",elemento:"46700000000000",descricaoElemento:"Transf A Instituicoes Multigovernamentais"];
    listaElementos << [nivelElemento:"3",elemento:"46710000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio"];
    listaElementos << [nivelElemento:"3",elemento:"46720000000000",descricaoElemento:"Execução Orçamentária Delegada A Consórcios Públicos"];
    listaElementos << [nivelElemento:"3",elemento:"46730000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar nº 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"46740000000000",descricaoElemento:"Transferências a Consórcios Públicos mediante contrato de rateio à conta de recursos de que trata o art. 25 da Lei Complementar nº 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"46750000000000",descricaoElemento:"Transferências A Instituições Multigovernamentais À Conta De Recursos De Que Tratam Os §§ 1o E 2o Do Art 24 Da Lei Complementar No 141, De 2012"];
    listaElementos << [nivelElemento:"3",elemento:"46760000000000",descricaoElemento:"Transferências A Instituições Multigovernamentais À Conta De Recursos De Que Trata O Art 25 Da Lei Complementar No 141, De 2012"];
    listaElementos << [nivelElemento:"3",elemento:"46800000000000",descricaoElemento:"Transferências Ao Exterior"];
    listaElementos << [nivelElemento:"3",elemento:"46900000000000",descricaoElemento:"Aplicações Diretas"];
    listaElementos << [nivelElemento:"4",elemento:"46907100000000",descricaoElemento:"Principal da Dívida Contratual Resgatado"];
    listaElementos << [nivelElemento:"4",elemento:"46907200000000",descricaoElemento:"Principal da Dívida Mobiliária Resgatado"];
    listaElementos << [nivelElemento:"4",elemento:"46907500000000",descricaoElemento:"Correção Monetária da Dívida de Operações de Crédito por Antecipação da Receita"];
    listaElementos << [nivelElemento:"4",elemento:"46907600000000",descricaoElemento:"Principal Corrigido da Dívida Mobiliária Refinanciado"];
    listaElementos << [nivelElemento:"4",elemento:"46907700000000",descricaoElemento:"Principal Corrigido da Dívida Contratual Refinanciado"];
    listaElementos << [nivelElemento:"4",elemento:"46909100000000",descricaoElemento:"Sentenças Judiciais"];
    listaElementos << [nivelElemento:"4",elemento:"46909200000000",descricaoElemento:"Despesas de Exercícios Anteriores"];
    listaElementos << [nivelElemento:"4",elemento:"46909300000000",descricaoElemento:"Indenizações e Restituições"];
    listaElementos << [nivelElemento:"4",elemento:"46909900000000",descricaoElemento:"A Classificar"];
    listaElementos << [nivelElemento:"3",elemento:"46910000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação Entre Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social"];
    listaElementos << [nivelElemento:"3",elemento:"46930000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação De Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social Com Consórcio Público Do Qual O Ente Participe"];
    listaElementos << [nivelElemento:"3",elemento:"46940000000000",descricaoElemento:"Aplicação Direta Decorrente De Operação De Órgãos, Fundos E Entidades Integrantes Dos Orçamentos Fiscal E Da Seguridade Social Com Consórcio Público Do Qual O Ente Não Participe"];
    listaElementos << [nivelElemento:"3",elemento:"46950000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que tratam os §§ 1º e 2º do art. 24 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"46960000000000",descricaoElemento:"Aplicação Direta à conta de recursos de que trata oart. 25 da Lei Complementar no 141, de 2012"];
    listaElementos << [nivelElemento:"3",elemento:"46990000000000",descricaoElemento:"A Definir"];
    listaElementos << [nivelElemento:"1",elemento:"99900000000000",descricaoElemento:"   Reserva de Contigência"];
    listaElementos << [nivelElemento:"1",elemento:"77900000000000",descricaoElemento:"   Reserva do RPPS"];

    mapaRestosPagar = [:]
    listaElementosHistoricos = []
    //Percorre a lista de Elementos setando valor 0,00
    for(listaelementos in listaElementos){ 
        chaveMapa = [chave: String.valueOf(listaelementos.elemento)]
        if(!mapaRestosPagar[chaveMapa]){
            mapaRestosPagar[chaveMapa] = [
                numeroElemento: listaelementos.elemento,
                descricaoElemento: listaelementos.descricaoElemento,
                nivelElemento: listaelementos.nivelElemento,
                inscritosEmExerciciosAnterioresNP: 0.0,
                inscritosEm31DezembroNP: 0.0,
                liquidadosNP: 0.0,
                pagosNP: 0.0,
                canceladosNP: 0.0,
                inscritosEmExerciciosAnterioresP: 0.0,
                inscritosEm31DezembroP: 0.0,
                pagosP: 0.0,
                canceladosP: 0.0
            ];  
        }
    }

  /* mapaRestosPagar.each{ a, b ->
   imprimir a;
   imprimir b;

   }                */

                
    // PERCORRER FONTE DE DADOS DE EMPENHOS PARA BUSCAR OS RESTOS A PAGAR DO EXERCICIO
    camposEmpenho  = "exercicio.ano,entidade.id,entidade.nome,tipoRegistro,dataMovimentacao,";
    camposEmpenho += "empenho.despesa.natureza.numero,empenho.numeroCadastro.numero,"
    camposEmpenho += "empenho.exercicio.ano, anoOrigemRestosPagar,valorInscritoRestosPagarNaoProcessados,valorInscritoRestosPagarNaoProcessadosEmLiquidacao,valorInscritoRestosPagarProcessados,";
    camposEmpenho += "valorCanceladoRestosPagarNaoProcessados,valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,valorCanceladoRestosPagarProcessados,valorPagoRestosPagarNaoProcessados,";
    camposEmpenho += "valorPagoAnuladoRestosPagarNaoProcessados,valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados,";
    camposEmpenho += "empenho.natureza(descricao,numero,nivel),valorLiquidadoBruto,valorLiquidadoAnulado";
    
    dataCriterioInicial = "$p_exercicio-01-01"; //Datas.data("$p_exercicio",1,1).formatar("yyyy-MM-dd");
    dataCriterioFinal = "$p_exercicio-12-31";//Datas.data("$p_exercicio",12,31).formatar("yyyy-MM-dd");

    criterioEmpenho = "tipoRegistro = 'RESTO' and exercicio.ano = $p_exercicio and dataMovimentacao >= $dataCriterioInicial and dataMovimentacao <= $dataCriterioFinal";

    if(p_entidadeId){
        p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor(""); 
        criterioEmpenho += " and entidade.id in ($p_entidadeId)";
    }

    ordenacaoEmpenho ="naturezaDespesa.numero asc";


    empenhosRestos = Dados
    .contabilidade
    .v1
    .movimentacaoContabilEmpenho
    .busca(campos: camposEmpenho ,
        criterio: criterioEmpenho,
        ordenacao: ordenacaoEmpenho);

    percorrer(empenhosRestos){restoPagar -> 
        inscritosEmExerciciosAnterioresNP= 0.0;
        inscritosEm31DezembroNP= 0.0;
        liquidadosNP= 0.0;
        pagosNP= 0.0;
        canceladosNP= 0.0;
        inscritosEmExerciciosAnterioresP= 0.0;
        inscritosEm31DezembroP= 0.0;
        pagosP= 0.0;
        canceladosP= 0.0;
        totalinscritosEm31DezembroNP=0.0;


        //imprimir restoPagar;
        entidadeId = restoPagar.entidade.id;
        numeroEmpenho = restoPagar.empenho.numeroCadastro.numero;
        nivelAnalitico = restoPagar.empenho.natureza.nivel;
        numeroNaturezaAnalitica = restoPagar.empenho.natureza.numero;

        if (isConfigUf) {
            naturezaEquivalente = buscaNaturezaEquivalente(numeroNaturezaAnalitica)
            if (naturezaEquivalente != "") {
                numeroNaturezaAnalitica = naturezaEquivalente  + "000000"
            }
        }

        elementoSiconfi = listaElementos.find{it.elemento == numeroNaturezaAnalitica}
        if (elementoSiconfi == null) {
            elementoSiconfi = [elemento: numeroNaturezaAnalitica, nivelElemento: nivelAnalitico]
        }
        
        elementoFormatado = MASC_SICONFI_CONTA_PAI(numeroNaturezaAnalitica)
        contaPai = CONTA_PAI(
            elementoFormatado : elementoFormatado,
            elementoSiconfi : elementoSiconfi
        )
    
        // Restos NÃO Processados Inscritos em Exercício Anterior
        if(restoPagar.anoOrigemRestosPagar < (restoPagar.exercicio.ano - 1)){
            inscritosEmExerciciosAnterioresNP = (Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2));
        }
    
        // Restos NÃO Processados Inscritos em 31 Dezembro
        if(restoPagar.anoOrigemRestosPagar == (restoPagar.exercicio.ano - 1)){
            inscritosEm31DezembroNP = (Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessadosEmLiquidacao,2));
        }
    
        // Restos NÃO Processados Liquidados
        liquidadosNP = (Numeros.arredonda(restoPagar.valorLiquidadoBruto,2) - Numeros.arredonda(restoPagar.valorLiquidadoAnulado,2));
        // Restos NÃO Processados Pagos
        pagosNP = (Numeros.arredonda(restoPagar.valorPagoRestosPagarNaoProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarNaoProcessados,2));  
        // Restos NÃO Processados Cancelados  
        canceladosNP = (Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados,2) + Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,2));  
        // Restos PROCESSADOS Inscritos em Exercício Anterior
        if(restoPagar.anoOrigemRestosPagar < (restoPagar.exercicio.ano - 1)){
            inscritosEmExerciciosAnterioresP = Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
        } 
        // Restos PROCESSADOS Inscritos em 31 Dezembro  
        if(restoPagar.anoOrigemRestosPagar == (restoPagar.exercicio.ano - 1)){
            inscritosEm31DezembroP =  Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
        } 
        // Restos CANCELADO Inscritos em 31 Dezembro    
        canceladosP = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarProcessados,2);
        // Restos NÃO Processados Pagos  
        pagosP = (Numeros.arredonda(restoPagar.valorPagoRestosPagarProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarProcessados,2));

        for(el in contaPai) {   
            /*ALIMENTANDO O MAPA*/    
            if (el.elemento == null) continue
                      
            chaveRestos = [chave: String.valueOf(el.elemento)]
            if(mapaRestosPagar[chaveRestos]){
                mapaRestosPagar[chaveRestos] << [
                    inscritosEmExerciciosAnterioresNP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresNP + inscritosEmExerciciosAnterioresNP,
                    inscritosEm31DezembroNP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroNP + inscritosEm31DezembroNP,
                    liquidadosNP: mapaRestosPagar[chaveRestos].liquidadosNP + liquidadosNP,
                    pagosNP: mapaRestosPagar[chaveRestos].pagosNP + pagosNP,
                    canceladosNP: mapaRestosPagar[chaveRestos].canceladosNP + canceladosNP,
                    inscritosEmExerciciosAnterioresP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresP + inscritosEmExerciciosAnterioresP,
                    inscritosEm31DezembroP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroP + inscritosEm31DezembroP,
                    pagosP: mapaRestosPagar[chaveRestos].pagosP + pagosP,
                    canceladosP: mapaRestosPagar[chaveRestos].canceladosP + canceladosP
                ]
            }else{
                switch(el.nivel) {
                    case 8 : naturezaAux = el.elemento.subTexto(0,12).concat("99"); break ;
                    case 7 : naturezaAux = el.elemento.subTexto(0,10).concat("9900"); break ;
                    case 6 : naturezaAux = el.elemento.subTexto(0,8).concat("990000"); break ;
                    case 5 : naturezaAux = el.elemento.subTexto(0,6).concat("99000000"); break ;
                    case 4 : naturezaAux = el.elemento.subTexto(0,4).concat("9900000000"); break ;
                    case 3 : naturezaAux = el.elemento.subTexto(0,2).concat("990000000000"); break ;
                    case 2 :  naturezaAux = el.elemento.subTexto(0,12).concat("99000000000000"); break ;
                }
                chaveRestos = [chave: String.valueOf(naturezaAux)]
                if(mapaRestosPagar[chaveRestos]){// ALIMENTA O MAPA PARA AS NATUREZAS A CLASSIFICAR NO SICONFI
                    mapaRestosPagar[chaveRestos] << [
                        inscritosEmExerciciosAnterioresNP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresNP + inscritosEmExerciciosAnterioresNP,
                        inscritosEm31DezembroNP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroNP + inscritosEm31DezembroNP,
                        liquidadosNP: mapaRestosPagar[chaveRestos].liquidadosNP + liquidadosNP,
                        pagosNP: mapaRestosPagar[chaveRestos].pagosNP + pagosNP,
                        canceladosNP: mapaRestosPagar[chaveRestos].canceladosNP + canceladosNP,
                        inscritosEmExerciciosAnterioresP: mapaRestosPagar[chaveRestos].inscritosEmExerciciosAnterioresP + inscritosEmExerciciosAnterioresP,
                        inscritosEm31DezembroP: mapaRestosPagar[chaveRestos].inscritosEm31DezembroP + inscritosEm31DezembroP,
                        pagosP: mapaRestosPagar[chaveRestos].pagosP + pagosP,
                        canceladosP: mapaRestosPagar[chaveRestos].canceladosP + canceladosP
                    ]
                }
            }
        }
    }
   
  mapaRestosPagar.each{a, b ->
   
  fonte.inserirLinha([
    entidadeId: b.entidadeId,
    numeroElemento: b.numeroElemento,
    descricaoElemento: b.descricaoElemento,
    nivelElemento: b.nivelElemento,
    inscritosEmExerciciosAnterioresNP: b.inscritosEmExerciciosAnterioresNP,
    inscritosEm31DezembroNP: b.inscritosEm31DezembroNP,
    liquidadosNP: b.liquidadosNP,
    pagosNP: b.pagosNP,
    canceladosNP: b.canceladosNP,
    inscritosEmExerciciosAnterioresP: b.inscritosEmExerciciosAnterioresP,
    inscritosEm31DezembroP: b.inscritosEm31DezembroP,
    pagosP: b.pagosP,
    canceladosP: b.canceladosP,
    quebra: "1",
    nomeAssinante1 : nomeAssinante1,
    cpfAssinante1 : cpfAssinante1,
    funcaoAssinante1 :funcaoAssinante1,
    complementoAssinante1 :complementoAssinante1,
    nomeAssinante2 :nomeAssinante2,
    cpfAssinante2 :cpfAssinante2,
    funcaoAssinante2 :funcaoAssinante2,
    complementoAssinante2 :complementoAssinante2,
    nomeAssinante3 :nomeAssinante3,
    cpfAssinante3 :cpfAssinante3,
    funcaoAssinante3 :funcaoAssinante3,
    complementoAssinante3 :complementoAssinante3,
    nomeAssinante4 : nomeAssinante4,
    cpfAssinante4 : cpfAssinante4,
    funcaoAssinante4 : funcaoAssinante4,
    complementoAssinante4 : complementoAssinante4,
    nomeAssinante5 : complementoAssinante4,
    cpfAssinante5 : cpfAssinante5,
    funcaoAssinante5 : funcaoAssinante5,
    complementoAssinante5 : complementoAssinante5
    
   ]);
}

retornar fonte;