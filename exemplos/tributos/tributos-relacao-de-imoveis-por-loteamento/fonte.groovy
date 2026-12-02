esquema = [
  idLoteamento: Esquema.inteiro,
  loteamento: Esquema.caracter,
  codigoImovel: Esquema.inteiro,
  inscricaoImobiliaria: Esquema.caracter,
  matriculaImovel: Esquema.caracter,
  nomeContribuinte: Esquema.caracter,
  rua: Esquema.caracter,
  numero: Esquema.caracter,
  secao: Esquema.caracter,
  lado: Esquema.caracter,
  lote: Esquema.caracter,
  fracao: Esquema.numero,
  areaExistente: Esquema.numero,
  areaEscriturada: Esquema.numero,
  testadaPrincipal: Esquema.numero,
  testadaTotal: Esquema.numero,
  situacao: Esquema.caracter,
  frente: Esquema.caracter,
  pgv: Esquema.numero,
  aeat: Esquema.numero,
  taxacao: Esquema.caracter,
  topografia: Esquema.caracter,
  pedologia: Esquema.caracter,
  ocupacao: Esquema.caracter,
]

//Fontes
fonte = Dados.dinamico.v2.novo(esquema);
fonteImoveis = Dados.tributos.v2.imoveis;
fonteCamposAdicionais = Dados.tributos.v2.imoveis.camposAdicionais;

//Parâmetros
pLoteamento = parametros.pLoteamento.selecionados.valor
pAno = parametros.pAno?.valor

pCampoFracao = parametros.pCampoFracao?.valor
pCampoAreaExist = parametros.pCampoAreaExist?.valor
pCampoAreaEscrit = parametros.pCampoAreaEscrit?.valor
pCampoTestadaPrincipal = parametros.pCampoTestadaPrincipal?.valor
pCampoTestadaTotal = parametros.pCampoTestadaTotal?.valor
pCampoSituacao = parametros.pCampoSituacao?.valor
pCampoFrente = parametros.pCampoFrente?.valor
pCampoPGV = parametros.pCampoPGV?.valor
pCampoAEAT = parametros.pCampoAEAT?.valor
pCampoTaxacao = parametros.pCampoTaxacao?.valor
pCampoTopografia = parametros.pCampoTopografia?.valor
pCampoPedologia = parametros.pCampoPedologia?.valor
pCampoOcupacao = parametros.pCampoOcupacao?.valor


criterioCamposAux = ""
preencheuCampo = false

if(pLoteamento){
  criterioImoveis = "loteamento.id in (${pLoteamento.join(', ')})"
}else{
  criterioImoveis = "loteamento.id is not null"
}

if(pCampoFracao){
  preencheuCampo = true
  criterioCamposAux += "campoAdicional.titulo = '$pCampoFracao'"
}

if(pCampoAreaExist){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoAreaExist'"
}

if(pCampoAreaEscrit){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoAreaEscrit'"
}

if(pCampoTestadaPrincipal){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoTestadaPrincipal'"
}

if(pCampoTestadaTotal){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoTestadaTotal'"
}

if(pCampoSituacao){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoSituacao'"
}

if(pCampoFrente){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoFrente'"
}

if(pCampoPGV){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoPGV'"
}

if(pCampoAEAT){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoAEAT'"
}

if(pCampoTaxacao){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoTaxacao'"
}

if(pCampoTopografia){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoTopografia'"
}

if(pCampoPedologia){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoPedologia'"
}

if(pCampoOcupacao){
  preencheuCampo = true
  verificaCriterio()
  criterioCamposAux += "campoAdicional.titulo = '$pCampoOcupacao'"
}


//Lists e Maps
idsImoveis = []
mapLoteamentos = [:]

dadosImoveis = fonteImoveis.busca(criterio: criterioImoveis, campos: "id, inscricaoImobiliariaFormatada, codigo, matricula, responsavel(nome), loteamento(nome, id), logradouro(codigo), numero, secao, lote, face(abreviatura)").each{ itemImoveis ->
  
  chave = itemImoveis.id
  
  if(!mapLoteamentos[chave]){
    mapLoteamentos[chave] = [
      idLoteamento: itemImoveis.loteamento.id,
      loteamento: itemImoveis.loteamento.nome,
      
      codigoImovel: itemImoveis.codigo,
      matriculaImovel: itemImoveis.matricula,
      inscricaoImobiliaria: itemImoveis.inscricaoImobiliariaFormatada,
      nomeContribuinte: itemImoveis.responsavel.nome,
      rua: itemImoveis.logradouro.codigo,
      numero: itemImoveis.numero,
      secao: itemImoveis.secao,
      lado: itemImoveis.face.abreviatura,
      lote: itemImoveis.lote,
    ]
  }
}

if(preencheuCampo){
  
  mapLoteamentos.keySet().collate(200).each{ idImovel ->
    
    criterioCampos = "idImovel in (${idImovel.join(', ')})"
    
    if(pAno){
      criterioCampos += " and ano = $pAno and ($criterioCamposAux)"
    }else{
      criterioCampos += " and ($criterioCamposAux)"
    }
    
    //imprimir criterioCampos
    
    dadosCamposAdicionais = fonteCamposAdicionais.busca(ordenacao: "idImovel asc, ano desc", criterio: criterioCampos, campos: "campoAdicional(titulo), areaTexto, ano, texto, opcoes, vlCampo, idImovel").each{ itemCamposAdicionais ->
      
      //imprimir itemCamposAdicionais
      
      chave = itemCamposAdicionais.idImovel
      
      if(pCampoFracao && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoFracao)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].fracao){
          mapLoteamentos[chave]['fracao'] = getValor(itemCamposAdicionais) != '' ? getValor(itemCamposAdicionais) : 0
        }
      }
      
      if(pCampoAreaExist && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoAreaExist)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].areaExistente){
          mapLoteamentos[chave]['areaExistente'] = getValor(itemCamposAdicionais) != '' ? getValor(itemCamposAdicionais) : 0
        }
      }
      
      if(pCampoAreaEscrit && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoAreaEscrit)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].areaEscriturada){
          mapLoteamentos[chave]['areaEscriturada'] = getValor(itemCamposAdicionais) != '' ? getValor(itemCamposAdicionais) : 0
        }
      }
      
      if(pCampoTestadaPrincipal && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoTestadaPrincipal)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].testadaPrincipal){
          mapLoteamentos[chave]['testadaPrincipal'] = getValor(itemCamposAdicionais) != '' ? getValor(itemCamposAdicionais) : 0
        }
      }
      
      if(pCampoTestadaTotal && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoTestadaTotal)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].testadaTotal){
          mapLoteamentos[chave]['testadaTotal'] = getValor(itemCamposAdicionais) != '' ? getValor(itemCamposAdicionais) : 0
        }
      }
      
      if(pCampoSituacao && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoSituacao)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].situacao){
          mapLoteamentos[chave]['situacao'] = getValor(itemCamposAdicionais)
        }
      }
      
      if(pCampoFrente && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoFrente)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].frente){
          mapLoteamentos[chave]['frente'] = getValor(itemCamposAdicionais)
        }
      }
      
      if(pCampoPGV && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoPGV)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].pgv){
          mapLoteamentos[chave]['pgv'] = getValor(itemCamposAdicionais) != '' ? getValor(itemCamposAdicionais) : 0
        }
      }
      
      if(pCampoAEAT && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoAEAT)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].aeat){
          mapLoteamentos[chave]['aeat'] = getValor(itemCamposAdicionais) != '' ? getValor(itemCamposAdicionais) : 0
        }
      }
      
      if(pCampoTaxacao && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoTaxacao)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].taxacao){
          mapLoteamentos[chave]['taxacao'] = getValor(itemCamposAdicionais)
        }
      }
      
      if(pCampoTopografia && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoTopografia)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].topografia){
          mapLoteamentos[chave]['topografia'] = getValor(itemCamposAdicionais)
        }
      }
      
      if(pCampoPedologia && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoPedologia)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].pedologia){
          mapLoteamentos[chave]['pedologia'] = getValor(itemCamposAdicionais)
        }
      }
      
      if(pCampoOcupacao && itemCamposAdicionais.campoAdicional.titulo.equals(pCampoOcupacao)){
        if(mapLoteamentos[chave] && !mapLoteamentos[chave].ocupacao){
          mapLoteamentos[chave]['ocupacao'] = getValor(itemCamposAdicionais)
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

mapLoteamentos = mapLoteamentos.sort{a, b -> a.value.get('loteamento') <=> b.value.get('loteamento') ?: a.value.get('codigoImovel') <=> b.value.get('codigoImovel')}

mapLoteamentos.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte