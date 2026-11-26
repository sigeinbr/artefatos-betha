fontePatrimonio = Dados.patrimonio.v1;

formatarCampos = { tipo,campo ->
campoFormatado = "";
	se(tipo == "CNPJ"){
		campoFormatado = campo.subTexto(0,2) + ".";
		campoFormatado += campo.subTexto(2,3) + ".";
		campoFormatado += campo.subTexto(5,3) + "/";
		campoFormatado += campo.subTexto(8,4) + "-";
		campoFormatado += campo.subTexto(12,2);
	}
	se(tipo == "CPF"){
		campoFormatado = campo.subTexto(0,3) + ".";
		campoFormatado += campo.subTexto(3,3) + ".";
		campoFormatado += campo.subTexto(6,3) + "-";
		campoFormatado += campo.subTexto(9,2);
	}
	se(tipo == "CEP"){
		campoFormatado = campo.esquerda(5) + "-" + campo.direita(3);
	}
	se(tipo == "TELEFONE"){
		se(campo.tamanho == 11){
			campoFormatado = "(" + campo.subTexto(0,2) + ")";
			campoFormatado += " "+ campo.subTexto(2,5) + "-";
			campoFormatado += campo.subTexto(7,4);
		}senao{
			campoFormatado = "(" + campo.subTexto(0,2) + ")";
			campoFormatado += " "+ campo.subTexto(2,4) + "-";
			campoFormatado += campo.subTexto(6,4);		
		}
	}
	retornar campoFormatado;
}

fonteAnalitico = fontePatrimonio.balancete.analitico;
fonteEntidades = fontePatrimonio.entidades;

// importação dos componentes
utilitarios = Scripts.utilitarios_relatorio.importar();

esquema = [
	id: Esquema.inteiro,
	bem_descricao: Esquema.caracter,
	bem_numero_placa: Esquema.caracter,
	bem_data_aquisicao: Esquema.data,
	tipo_bem_descricao: Esquema.caracter,
	grupo_bem_descricao: Esquema.caracter,
	vl_liquido: Esquema.numero,
	entidade_nome: Esquema.caracter,
	entidade_nome_estado: Esquema.caracter,
	entidade_cep_formatado: Esquema.caracter,
	entidade_cnpj_formatado: Esquema.caracter,
	entidade_telefone_formatado: Esquema.caracter,
	entidade_nome_municipio: Esquema.caracter,
	entidade_nome_estado: Esquema.caracter,
	entidade_endereco: Esquema.caracter,
	entidade_numero: Esquema.caracter,
	entidade_bairro: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

dataInicial = Datas.adicionaSegundos(Datas.dataHora(parametros.data_inicial.valor.ano, parametros.data_inicial.valor.mes, parametros.data_inicial.valor.dia, 00, 00), 00).formatar("yyyy-MM-dd HH:mm:ss");
dataFinal = Datas.adicionaSegundos(Datas.dataHora(parametros.data_final.valor.ano, parametros.data_final.valor.mes, parametros.data_final.valor.dia, 23, 59), 59).formatar("yyyy-MM-dd HH:mm:ss");
entidade = parametros.entidade.selecionado.valor;
gruposBem = parametros.gruposBem.selecionados.valor;
placasBem = parametros.placasBem.selecionados.valor;
numero = parametros.numero.valor;
exibirTransferencia = parametros.exibirTransferencia.selecionado.valor

dadosEntidade = fonteEntidades.busca(criterio: "id = $entidade", campos: "id, nomeMunicipio, nomeEstado, cep, cnpj, telefone, nome, endereco, numero, bairro", primeiro: true);

fields = "nroPlaca, tipoBemDesc, grupoBemDesc, bemDesc, dtAquisicao, vlLiquido, origem";

//filtroAnalitico = "origem != 'BAIXA' and entidade.id = $entidade and dhMovimento >= '$dataInicial' and dhMovimento <= '$dataFinal'";

filtroAnalitico = "origem != 'BAIXA' and entidade.id = $entidade";

if(gruposBem != []){
  	grupos = ("" + gruposBem).expressao(~/[\[\]]/).substituirPor("");
  	filtroAnalitico = filtroAnalitico + " and grupoBem.id in($grupos)";
}
if(placasBem != []){
  	placas = ("" + placasBem).expressao(~/[\[\]]/).substituirPor("");
  	filtroAnalitico = filtroAnalitico + " and nroPlaca in('$placas')";
}

if(numero){
  	numero = ("" + numero).expressao(~/[\[\]]/).substituirPor("");
  	filtroAnalitico = filtroAnalitico + " and nroOrganograma like '$numero%'";
}
if(exibirTransferencia == "NAO"){
 	 filtroAnalitico = filtroAnalitico + " and origem not in ('TRANSFERENCIA_SAIDA', 'TRANSFERENCIA_ENTRADA')"
}

imprimir(filtroAnalitico);

dadosBalancete = fonteAnalitico.busca(campos: fields, criterio: filtroAnalitico, parametros:[dhMovimentoInicial:dataInicial, dhMovimentoFinal:dataFinal]);

mapRelatorio = [:]

percorrer (dadosBalancete) { itemBalancete ->   
  imprimir "entrou no percorrer"
  	fonte.inserirLinha([
		bem_descricao: itemBalancete.bemDesc,
		bem_numero_placa: itemBalancete.nroPlaca,
		bem_data_aquisicao: itemBalancete.dtAquisicao,
		tipo_bem_descricao: itemBalancete.tipoBemDesc,
		grupo_bem_descricao: itemBalancete.grupoBemDesc,
		vl_liquido: itemBalancete.vlLiquido,
		entidade_nome: dadosEntidade.nome,
        entidade_nome_estado: utilitarios.nomeEstadoPorSigla(dadosEntidade.nomeEstado),
		entidade_cep_formatado: formatarCampos("CEP", dadosEntidade.cep),
		entidade_cnpj_formatado: formatarCampos("CNPJ", dadosEntidade.cnpj),
		entidade_telefone_formatado: formatarCampos("TELEFONE", dadosEntidade.telefone),
		entidade_nome_municipio: dadosEntidade.nomeMunicipio,
		entidade_nome_estado: dadosEntidade.nomeEstado,
		entidade_endereco: dadosEntidade.endereco,
		entidade_numero: dadosEntidade.numero,
		entidade_bairro: dadosEntidade.bairro
    ]);
}

retornar fonte;
