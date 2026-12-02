esquema = [
  idCondominio: Esquema.inteiro,
  condominio: Esquema.caracter,
  codigoImovel: Esquema.inteiro,
  matriculaImovel: Esquema.caracter,
  nomeContribuinte: Esquema.caracter,
  rua: Esquema.caracter,
  numero: Esquema.caracter,
  bloco: Esquema.caracter,
  aptoUnid: Esquema.caracter,
  tipo: Esquema.caracter,
  uso: Esquema.caracter,
  taxacao: Esquema.caracter,
  fracao: Esquema.numero,
  areaConstruida: Esquema.numero,
]

//Fontes
fonte = Dados.dinamico.v2.novo(esquema);
fonteImoveis = Dados.tributos.v2.imoveis;
fonteCamposAdicionais = Dados.tributos.v2.imoveis.camposAdicionais;

//Parâmetros
pCondominio = parametros.pCondominio.selecionados.valor
pAno = parametros.pAno?.valor
pCampoTipoUso = parametros.pCampoTipoUso?.valor
pCampoTaxacao = parametros.pCampoTaxacao?.valor
pCampoFracao = parametros.pCampoFracao?.valor
pCampoAreaConstruida = parametros.pCampoAreaConstruida?.valor
pCampoTipoConstrucao = parametros.pCampoTipoConstrucao?.valor

criterioCamposAux = ""
preencheuCampo = false

if(pCondominio){
  criterioImoveis = "condominio.id in (${pCondominio.join(', ')})"
}else{
  criterioImoveis = "condominio.id is not null"
}


if(pCampoTipoUso){
  preencheuCampo = true
  criterioCamposAux += "campoAdicional.titulo = '$pCampoTipoUso'"
}

if(pCampoTaxacao){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoTaxacao'"
}

if(pCampoFracao){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoFracao'"
}

if(pCampoAreaConstruida){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoAreaConstruida'"
}

if(pCampoTipoConstrucao){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoTipoConstrucao'"
}


//Lists e Maps
idsImoveis = []
mapCondominios = [:]

dadosImoveis = fonteImoveis.busca(criterio: criterioImoveis, campos: "id, codigo, matricula, responsavel(nome), condominio(nome, id), logradouro(nome), numero, bloco, apartamento, tipoImovel").each{ itemImoveis ->
  
  chave = itemImoveis.id
  
  if(!mapCondominios[chave]){
    mapCondominios[chave] = [
      idCondominio: itemImoveis.condominio.id,
      condominio: itemImoveis.condominio.nome,
      codigoImovel: itemImoveis.codigo,
      matriculaImovel: itemImoveis.matricula,
      nomeContribuinte: itemImoveis.responsavel.nome,
      rua: itemImoveis.logradouro.nome,
      numero: itemImoveis.numero,
      bloco: itemImoveis.bloco,
      aptoUnid: itemImoveis.apartamento,
    ]
  }
}

if(preencheuCampo){
  
  mapCondominios.keySet().collate(200).each{ idImovel ->
    
    criterioCampos = "idImovel in (${idImovel.join(', ')})"
    
    if(pAno){
      criterioCampos += " and ano = $pAno and ($criterioCamposAux)"
    }else{
      criterioCampos += " and ($criterioCamposAux)"
    }
    
    imprimir criterioCampos
    
    dadosCamposAdicionais = fonteCamposAdicionais.busca(criterio: criterioCampos, campos: "campoAdicional(titulo), areaTexto, ano, texto, opcoes, vlCampo, idImovel").each{ itemCamposAdicionais ->
      
      imprimir itemCamposAdicionais
      
      chave = itemCamposAdicionais.idImovel
      
      if(pCampoTipoUso && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoTipoUso)){
        if(mapCondominios[chave] && !mapCondominios[chave].uso){
          mapCondominios[chave]['uso'] = getValor(itemCamposAdicionais)
        }
      }
      
      if(pCampoTaxacao && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoTaxacao)){
        if(mapCondominios[chave] && !mapCondominios[chave].taxacao){
          mapCondominios[chave]['taxacao'] = getValor(itemCamposAdicionais)
        }
      }
      
      if(pCampoFracao && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoFracao)){
        if(mapCondominios[chave] && !mapCondominios[chave].fracao){
          mapCondominios[chave]['fracao'] = getValor(itemCamposAdicionais) != '' ? getValor(itemCamposAdicionais) : 0
        }
      }
      
      if(pCampoAreaConstruida && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoAreaConstruida)){
        if(mapCondominios[chave] && !mapCondominios[chave].areaConstruida){
          mapCondominios[chave]['areaConstruida'] = getValor(itemCamposAdicionais) != '' ? getValor(itemCamposAdicionais) : 0
        }
      }
      
      if(pCampoTipoConstrucao && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoTipoConstrucao)){
        if(mapCondominios[chave] && !mapCondominios[chave].tipo){
          mapCondominios[chave]['tipo'] = getValor(itemCamposAdicionais)
        }
      }
    }
  }
}

//Funções auxiliares
def getValor(dados){
  valor = ''
  
  if(dados.areaTexto){
    valor = dados.areaTexto
  }else if(dados.texto){
    valor = dados.texto
  }else if(dados.opcoes){
    valor = dados.opcoes
  }else if(dados.vlCampo){
    valor = dados.vlCampo
  }
  
  retornar valor
}


def verificaCriterio() {
  if(criterioCamposAux) {
    criterioCamposAux += " or "
  }
}

mapCondominios = mapCondominios.sort{a, b -> a.value.get('condominio') <=> b.value.get('condominio') ?: a.value.get('codigoImovel') <=> b.value.get('codigoImovel')}

mapCondominios.each{ chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte