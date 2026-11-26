// Atualizado dia 11/11/2025, ticket 59157, remoção do filtro para não puxar baixa
// Atualizado por pedro.correa em 12/06/2026 - adicionado lógica para trazer apenas transferências que impactam no saldo (aquelas que alteram tipo do bem ou entidade do bem)
// Recriado por pedro.correa em 26/10/2026 a partir do script "Balancete de Verificação (sintético) - RJ" com base no ticket 70051 - separado valores de depreciação dos demais valores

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
	entidade_bairro: Esquema.caracter,
  ehDepreciacao: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

dataInicial = Datas.adicionaSegundos(Datas.dataHora(parametros.data_inicial.valor.ano, parametros.data_inicial.valor.mes, parametros.data_inicial.valor.dia, 00, 00), 00);
dataFinal = Datas.adicionaSegundos(Datas.dataHora(parametros.data_final.valor.ano, parametros.data_final.valor.mes, parametros.data_final.valor.dia, 23, 59), 59);
dataInicial_format = dataInicial.formatar("yyyy-MM-dd HH:mm:ss");
dataFinal_format = dataFinal.formatar("yyyy-MM-dd HH:mm:ss");
entidade = parametros.entidade.selecionado.valor;
gruposBem = parametros.gruposBem.selecionados?:nulo;
placasBem = parametros.placasBem.selecionados?:nulo;
numero = parametros.numero.valor?:nulo;
trazerTransferencia = parametros.trazerTransferencia.selecionado.valor
situacoesBem = parametros.situacoesBem.selecionados.valor?:nulo

if(numero == null){
  	numero = "";
}

mapaTransf = [:]
filtroSintetico = ""
  
if(trazerTransferencia == "SOMENTE_AFETA_SALDO"){
  filtroSintetico = "origem not in ('TRANSFERENCIA_ENTRADA','TRANSFERENCIA_SAIDA','DEPRECIACAO','REAVALIACAO_DEPRECIADO')"
  
  //buscando apenas transferência de entidade ou transferências de grupo que alterem o tipo do bem (móvel >> imóvel || imóvel >> móvel)
  fonteTransf = Dados.patrimonio.v1.bens.transferencias;
  criterioTransf = Criterio.onde("bem.entidade.id").igual(Numeros.numero(entidade))
  //criterioTransf = criterioTransf.e("transferencia.dhTransferencia").maiorOuIgualQue(dataInicial)
  criterioTransf = criterioTransf.e("transferencia.dhTransferencia").menorOuIgualQue("${dataFinal.formatar('yyyy-MM-dd HH:mm:ss')}".toString())
  criterioTransf = criterioTransf.e("tipoTransferencia.classificacao").contidoEm(['GRUPO_BEM','ENTIDADE'])
  criterioTransf = criterioTransf.e(Criterio.grupo(Criterio.onde("grupoBem.id").contidoEm(gruposBem, [delimitador:""]).ou("bem.original.grupoBem.id").contidoEm(gruposBem, [delimitador:""])))
  criterioTransf = criterioTransf.e(Criterio.grupo(Criterio.onde("bem.organograma.numero").comecaCom(numero).ou("bem.original.organograma.numero").comecaCom(numero)))
  criterioTransf = criterioTransf.e("bem.numeroPlaca").contidoEm(placasBem)
  
  imprimir "criterioTransf: $criterioTransf"
  camposTransf = "transferenciaBemOriginal(grupoBem(descricao, tipoBem(descricao, classificacao))), transferencia(id, dhTransferencia, grupoBem(descricao, tipoBem(descricao, classificacao)), tipoTransferencia(classificacao))"
  dadosTransf = fonteTransf.busca(campos:camposTransf, criterio:criterioTransf)
  
  percorrer (dadosTransf) { itr ->
    se(itr.transferencia.tipoTransferencia.classificacao == "GRUPO_BEM" && itr.transferencia.grupoBem.tipoBem.classificacao != itr.transferenciaBemOriginal.grupoBem.tipoBem.classificacao){
      fonteMovimentos = Dados.patrimonio.v1.bens.movimentos;
      dadosMovimentos = fonteMovimentos.busca(campos: "id, vlMovimento, origem", criterio:"transferencia.id = $itr.transferencia.id and origem in ('TRANSFERENCIA_SAIDA', 'TRANSFERENCIA_ENTRADA')")
      
      percorrer (dadosMovimentos) { im ->
        se(im.dhTransferencia >= dataInicial){
          se(im.origem == "TRANSFERENCIA_ENTRADA"){
            chaveTransf = [
              tipoBem: itr.transferencia.grupoBem.tipoBem.descricao,
              grupoBem: itr.transferencia.grupoBem.descricao,
              tipo: "ENTRADA"
            ]
            
            mapaTransf[chaveTransf] = (mapaTransf[chaveTransf]?:0) + im.vlMovimento
          }senao{
            chaveTransf = [
              tipoBem: itr.transferenciaBemOriginal.grupoBem.tipoBem.descricao,
              grupoBem: itr.transferenciaBemOriginal.grupoBem.descricao,
              tipo: "SAIDA"
            ]
            
            mapaTransf[chaveTransf] = (mapaTransf[chaveTransf]?:0) + im.vlMovimento
          }
        }senao{
          chaveTransf = [
            tipoBem: itr.transferenciaBemOriginal.grupoBem.tipoBem.descricao,
            grupoBem: itr.transferenciaBemOriginal.grupoBem.descricao,
            tipo: "SALDO_ANTERIOR"
          ]
          
           mapaTransf[chaveTransf] = (mapaTransf[chaveTransf]?:0) + (im.origem == "TRANSFERENCIA_ENTRADA" ? im.vlMovimento : -im.vlMovimento)
        }
      }
    }
  }
}

dadosEntidade = fonteEntidades.busca(criterio: "id = $entidade", campos: "id, nomeMunicipio, nomeEstado, cep, cnpj, telefone, nome, endereco, numero, bairro", primeiro: true);
fields = "id, grupoBemDescricao, tipoBemDescricao, saldoAnterior, entradasPeriodo, saidasPeriodo, vlLiquido, origem";

fonteBens = Dados.patrimonio.v1.bens;
criterioBens = Criterio.onde("entidade.id").igual(Numeros.numero(entidade))
					   .e("grupoBem.id").contidoEm(gruposBem)
					   .e("numeroPlaca").contidoEm(placasBem, [delimitador:"'"])
					   //.e("organograma.numero").comecaCom(numero)
					   .e("situacaoBem").contidoEm(situacoesBem, [delimitador:"'"])

imprimir "criterioBens: $criterioBens"

dadosBens = fonteBens.busca(campos: "numeroPlaca", criterio:criterioBens)
mapaTipoGrupo = [:]

percorrer(dadosBens){ ib ->
  parametrosSint = [
    idEntidade:entidade,
    grupoBens:gruposBem?:"",
    placas: ib.numeroPlaca,
    nroOrganograma:numero,
    dhInicio:dataInicial_format,
    dhFinal:dataFinal_format
  ]
  
  dadosSintetico = fonteSintetico.busca(criterio:filtroSintetico, campos:fields, parametros:parametrosSint);
  dadosSintetico = dadosSintetico.sort{ a,b ->
    a.tipoBemDescricao <=> b.tipoBemDescricao ?:
    a.grupoBemDescricao <=> b.grupoBemDescricao
  }
  
  percorrer (dadosSintetico) { item -> 
    saldoAnterior = item.saldoAnterior
    vlLiquido = item.vlLiquido
    
    //adicionando transferências ao saldo anterior e saldo final
    se(trazerTransferencia == "SOMENTE_AFETA_SALDO"){
      saldoAnterior = (mapaTransf[[
        tipoBem: item.tipoBemDescricao,
        grupoBem: item.grupoBemDescricao,
        tipo: "SALDO_ANTERIOR"
      ]]?:0) + saldoAnterior
      
      vlLiquido = (mapaTransf[[
        tipoBem: item.tipoBemDescricao,
        grupoBem: item.grupoBemDescricao,
        tipo: "SALDO_ANTERIOR"
      ]]?:0) + vlLiquido
    }
    
    if(item.saldoAnterior + item.entradasPeriodo + item.saidasPeriodo != 0){
      //inicializando item no mapa
      chaveTipoGrupo = [tipoBem: item.tipoBemDescricao, grupoBem: item.grupoBemDescricao, ehDepreciacao:'N']
      
      if(!(mapaTipoGrupo[chaveTipoGrupo]?:false)){
        mapaTipoGrupo[chaveTipoGrupo] = [
          tipo_bem: item.tipoBemDescricao,
          grupoBem_descricao: item.grupoBemDescricao,
          saldo_anterior: saldoAnterior,
          vl_total_entradas: item.entradasPeriodo,
          vl_total_saidas: item.saidasPeriodo,
          vl_total_liquido: vlLiquido,
          entidade_nome: dadosEntidade.nome,
          entidade_nome_estado: utilitarios.nomeEstadoPorSigla(dadosEntidade.nomeEstado),
          entidade_cep_formatado: formatarCampos("CEP", dadosEntidade.cep),
          entidade_cnpj_formatado: formatarCampos("CNPJ", dadosEntidade.cnpj),
          entidade_telefone_formatado: formatarCampos("TELEFONE", dadosEntidade.telefone),
          entidade_nome_municipio: dadosEntidade.nomeMunicipio,
          entidade_nome_estado: dadosEntidade.nomeEstado,
          entidade_endereco: dadosEntidade.endereco,
          entidade_numero: dadosEntidade.numero,
          entidade_bairro: dadosEntidade.bairro,
          ehDepreciacao: 'N'
        ]
      }else{
        imprimir "mapaTipoGrupo[chaveTipoGrupo]: ${mapaTipoGrupo[chaveTipoGrupo]}"
        
        mapaTipoGrupo[chaveTipoGrupo].saldo_anterior += saldoAnterior
        mapaTipoGrupo[chaveTipoGrupo].vl_total_entradas += item.entradasPeriodo
        mapaTipoGrupo[chaveTipoGrupo].vl_total_saidas += item.saidasPeriodo
        mapaTipoGrupo[chaveTipoGrupo].vl_total_liquido += vlLiquido
      }
    }
  }
  
  //buscando depreciação separadamente
  filtroSintetico_depr = "origem in ('DEPRECIACAO','REAVALIACAO_DEPRECIADO')"
  dadosSintetico_depr = fonteSintetico.busca(criterio:filtroSintetico_depr, campos:fields, parametros:parametrosSint);
  dadosSintetico_depr = dadosSintetico_depr.sort{ a,b ->
    a.tipoBemDescricao <=> b.tipoBemDescricao ?:
    a.grupoBemDescricao <=> b.grupoBemDescricao
  }
  
  percorrer (dadosSintetico_depr) { item2 ->
    if(item2.saldoAnterior  != 0 || item2.saidasPeriodo != 0){
      //inicializando item no mapa
      chaveTipoGrupo = [tipoBem: item2.tipoBemDescricao, grupoBem: item2.grupoBemDescricao, ehDepreciacao:'S']
      
      se(!(mapaTipoGrupo[chaveTipoGrupo]?:false)){
        mapaTipoGrupo[chaveTipoGrupo] = [
          tipo_bem: item2.tipoBemDescricao,
          grupoBem_descricao: item2.grupoBemDescricao,
          saldo_anterior: item2.saldoAnterior,
          vl_total_entradas: 0,
          vl_total_saidas: item2.saidasPeriodo,
          vl_total_liquido: item2.vlLiquido,
          entidade_nome: dadosEntidade.nome,
          entidade_nome_estado: utilitarios.nomeEstadoPorSigla(dadosEntidade.nomeEstado),
          entidade_cep_formatado: formatarCampos("CEP", dadosEntidade.cep),
          entidade_cnpj_formatado: formatarCampos("CNPJ", dadosEntidade.cnpj),
          entidade_telefone_formatado: formatarCampos("TELEFONE", dadosEntidade.telefone),
          entidade_nome_municipio: dadosEntidade.nomeMunicipio,
          entidade_nome_estado: dadosEntidade.nomeEstado,
          entidade_endereco: dadosEntidade.endereco,
          entidade_numero: dadosEntidade.numero,
          entidade_bairro: dadosEntidade.bairro,
          ehDepreciacao: 'S'
        ]
      }senao{
        mapaTipoGrupo[chaveTipoGrupo].saldo_anterior += item2.saldoAnterior
        mapaTipoGrupo[chaveTipoGrupo].vl_total_saidas += item2.saidasPeriodo
        mapaTipoGrupo[chaveTipoGrupo].vl_total_liquido += item2.vlLiquido
      }
    }
  }
}

mapaTipoGrupo.each{k,v ->
  fonte.inserirLinha(v)
}

//adicionando as transferências no relatório
se(trazerTransferencia == "SOMENTE_AFETA_SALDO"){
  dadosSintetico.groupBy{[tipoBem:it.tipoBemDescricao, grupoBem:it.grupoBemDescricao]}.each{k,v ->
    chaveEntrada = [
      tipoBem: k.tipoBem,
      grupoBem: k.grupoBem,
      tipo: "ENTRADA"
    ]
    
    chaveSaida = [
      tipoBem: k.tipoBem,
      grupoBem: k.grupoBem,
      tipo: "SAIDA"
    ]
    
    chaveSaldoAnt = [
      tipoBem: k.tipoBem,
      grupoBem: k.grupoBem,
      tipo: "SALDO_ANTERIOR"
    ]
    
    se((mapaTransf[chaveEntrada]?:false) || (mapaTransf[chaveSaida]?:false)){
      fonte.inserirLinha([
        tipo_bem: item.tipoBemDescricao,
        grupoBem_descricao: item.grupoBemDescricao,
        saldo_anterior: v[0].saldoAnterior + (mapaTransf[chaveSaldoAnt]?:0),
        vl_total_entradas: mapaTransf[chaveEntrada]?:0,
        vl_total_saidas: mapaTransf[chaveSaldoAnt]?:0,
        vl_total_liquido: v[0].vlLiquido + (mapaTransf[chaveSaldoAnt]?:0),
        entidade_nome: dadosEntidade.nome,
        entidade_nome_estado: utilitarios.nomeEstadoPorSigla(dadosEntidade.nomeEstado),
        entidade_cep_formatado: formatarCampos("CEP", dadosEntidade.cep),
        entidade_cnpj_formatado: formatarCampos("CNPJ", dadosEntidade.cnpj),
        entidade_telefone_formatado: formatarCampos("TELEFONE", dadosEntidade.telefone),
        entidade_nome_municipio: dadosEntidade.nomeMunicipio,
        entidade_nome_estado: dadosEntidade.nomeEstado,
        entidade_endereco: dadosEntidade.endereco,
        entidade_numero: dadosEntidade.numero,
        entidade_bairro: dadosEntidade.bairro,
        ehDepreciacao: 'N'
      ])
    }
  }
}

retornar fonte;



//tenho que isolar depreciação do resto

//remover depreciação da busca
//separar depreciação entre DO ANO e ANTERIOR
//subtrair estas depreciações do ANTERIOR dos grupos
//adicionar estas depreciações como linhas a parte

//quando eu elimino uma origem no filtro ela afeta o saldo anterior também?