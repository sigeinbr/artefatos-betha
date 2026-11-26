/*
Nome: entidade, Descricao: Entidade, Tipo do dado: Lista simples, Opções da lista: Dinâmica, Obrigatório: sim, Categoria da fonte: Geral, Fonte: Listagem das entidades
Nome: data_inicial, Descricao: Data inicial, Tipo do dado: Data, Obrigatório: sim
Nome: data_final, Descricao: Data final, Tipo do dado: Data, Obrigatório: sim
Nome: gruposBem, Descricao: Grupo, Tipo do dado: Lista múltipla, Opções da lista: Dinâmica, Obrigatório: não, Categoria da fonte: Geral, Fonte: Listagem dos grupos de bem
Nome: placasBem, Descricao: Placa, Tipo do dado: Lista múltipla, Opções da lista: Indefinida, Obrigatório: não
Nome: numero, Descricao: Órgão, Tipo do dado: Caracter, Obrigatório: não
*/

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


fonteSintetico = Dados.patrimonio.v1.balancete.sintetico;
fonteEntidades = Dados.patrimonio.v1.entidades;

// importação dos componentes
utilitarios = Scripts.utilitarios_relatorio.importar();

esquema = [
	tipo_bem: Esquema.caracter,
	grupoBem_descricao: Esquema.caracter,
	saldo_anterior: Esquema.numero,
	vl_total_entradas: Esquema.numero,
	vl_total_saidas: Esquema.numero,
	vl_total_liquido: Esquema.numero,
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
gruposBem = parametros.gruposBem.selecionados;
placasBem = parametros.placasBem.selecionados;
numero = parametros.numero.valor;

if(numero == null){
  	numero = "";
}

dadosEntidade = fonteEntidades.busca(criterio: "id = $entidade", campos: "id, nomeMunicipio, nomeEstado, cep, cnpj, telefone, nome, endereco, numero, bairro", primeiro: true);

fields = "id, grupoBemDescricao, tipoBemDescricao, saldoAnterior, entradasPeriodo, saidasPeriodo, vlLiquido";

dadosSintetico = fonteSintetico.busca(campos: fields, criterio: "origem != 'REAVALIACAO_DEPRECIADO'",parametros:[idEntidade:entidade, grupoBens:gruposBem, placas:placasBem, nroOrganograma:numero, dhInicio:dataInicial, dhFinal:dataFinal]);

mapRelatorio = [:]

percorrer (dadosSintetico) { item ->  
	fonte.inserirLinha([
		tipo_bem: item.tipoBemDescricao,
		grupoBem_descricao: item.grupoBemDescricao,
		saldo_anterior: item.saldoAnterior,
		vl_total_entradas: item.entradasPeriodo,
		vl_total_saidas: item.saidasPeriodo,
		vl_total_liquido: item.vlLiquido,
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

