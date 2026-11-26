/*
OBS:
 - Data de inclusão?
*/
esquema = [
  respAntigoNome: Esquema.caracter,
  respAntigoMatricula: Esquema.caracter,
  respNovoNome: Esquema.caracter,
  respNovoMatricula: Esquema.caracter,
  respContNome: Esquema.caracter,
  respContMatricula: Esquema.caracter,
  respContCRC: Esquema.caracter,
  valorBensMoveis: Esquema.numero,
  valorBensImoveis: Esquema.numero,
  diaTransf: Esquema.caracter,
  mesTransf: Esquema.caracter,
  dataTransf: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
dataParametro = parametros.dataTransferencia.valor?:Datas.hoje();
entidade = parametros.entidade.selecionado.valor;
exercicio = dataParametro.ano;
responsavelSubstituido = parametros.responsavelSubstituido.selecionado.valor;
responsavelSubstituto = parametros.responsavelSubstituto.selecionado.valor;
responsavelContabilidade = parametros.responsavelContabilidade.selecionado.valor;

//Variáveis
dataInicial = Datas.data(exercicio, 1, 1);
dataTransferencia = dataParametro.formatar('yyyy-MM-dd 23:59:59');
respAntigoNome = "";
respAntigoMatricula = "";
respNovoNome = "";
respNovoMatricula = "";
respContNome = "";
respContMatricula = "";
respContCRC = "";
valorBensMoveis = 0;
valorBensImoveis = 0;

//Busca dos responsáveis
fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
dadosResponsaveis = fonteResponsaveis.busca(criterio: "id in ($responsavelSubstituido, $responsavelSubstituto, $responsavelContabilidade)",
                                            campos: "id, matricula, complementoFuncao, pessoa(nome), camposAdicionais(responsaveis(crc_responsavel))");
percorrer (dadosResponsaveis) { resp ->
  se(""+resp.id==""+responsavelSubstituido){
    imprimir "Substituido -> $resp";
    respAntigoNome = resp.pessoa.nome;
    respAntigoMatricula = resp.matricula;
  }
  
  se(""+resp.id==""+responsavelSubstituto){
    imprimir "Substituto -> $resp";
    respNovoNome = resp.pessoa.nome;
    respNovoMatricula = resp.matricula;
  }
  
  se(""+resp.id==""+responsavelContabilidade){
    imprimir "Contador -> $resp";
    respContNome = resp.pessoa.nome;
    respContMatricula = resp.matricula;
    respContCRC = resp.camposAdicionais.responsaveis.crc_responsavel;
  }
}

//Busca dos bens
fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;
fields = "id, dhMovimento, vlMovimento, vlLiquidoAnterior, origem, tipoReavaliacao(variacao), estorno(id), grupoBem(id, tipoBem(classificacao), descricao)";
filter = "bem.entidade.id = $entidade and dhMovimento <= '$dataTransferencia'";
dadosMovimentos = fonteMovimentos.busca(campos: fields, criterio: filter);

entradas_no_periodo_ant = 0;
saidas_no_periodo_ant = 0;
entradas_no_periodo = 0;
saidas_no_periodo = 0;

mapRelatorio = [:]

percorrer (dadosMovimentos) { itemMovimentos ->  
  	origemMovimento = "";
  	switch(itemMovimentos.origem){
   		case "AQUISICAO": 
			origemMovimento = "+";
      		break;
      	case "DEPRECIACAO": 
			origemMovimento = "-";
      		break;
      	case "TRANSFERENCIA_ENTRADA": 
			origemMovimento = "+";
      		break;
      	case "TRANSFERENCIA_SAIDA": 
			origemMovimento = "-";
      		break;
      	case "BAIXA": 
			origemMovimento = "-";
      		break;
      	case "ESTORNO": 
			origemMovimento = "+";
      		break;
      	case "REAVALIACAO":
      		se(itemMovimentos.tipoReavaliacao.variacao == "V"){
              	origemMovimento = "+";
            }senao {
              	se(itemMovimentos.tipoReavaliacao.variacao == "D"){
            		origemMovimento = "-";
                }
            }
      		break;
      	default:
          	origemMovimento = "";
    }
  
  	se(itemMovimentos.dhMovimento < dataInicial){
      	se(origemMovimento == "+"){
          	entradas_no_periodo_ant = itemMovimentos.vlMovimento;
        }senao{
          	saidas_no_periodo_ant =  itemMovimentos.vlMovimento;
        }
    }senao{
      	se(origemMovimento == "+"){
          	entradas_no_periodo = itemMovimentos.vlMovimento;
        }senao{
          	saidas_no_periodo = itemMovimentos.vlMovimento;
        }
    }
	descricaoTipoBem = "";
	switch(itemMovimentos.grupoBem.tipoBem.classificacao){
		case "IMOVEIS":
			valorBensImoveis += ((entradas_no_periodo_ant - saidas_no_periodo_ant) + entradas_no_periodo) - saidas_no_periodo;
			break;
		case "MOVEIS":
			valorBensMoveis += ((entradas_no_periodo_ant - saidas_no_periodo_ant) + entradas_no_periodo) - saidas_no_periodo;
			break;

	}
	entradas_no_periodo_ant = 0;
	saidas_no_periodo_ant = 0;
	entradas_no_periodo = 0;
	saidas_no_periodo = 0;
}

fonte.inserirLinha([
  respAntigoNome: respAntigoNome,
  respAntigoMatricula: respAntigoMatricula,
  respNovoNome: respNovoNome,
  respNovoMatricula: respNovoMatricula,
  respContNome: respContNome,
  respContMatricula: respContMatricula,
  respContCRC: respContCRC,
  valorBensMoveis: valorBensMoveis,
  valorBensImoveis: valorBensImoveis,
  diaTransf: dataParametro.dia,
  mesTransf: dataParametro.formatar("MMMM"),
  dataTransf: dataParametro.formatar("dd/MM/yyyy")
]);

retornar fonte;