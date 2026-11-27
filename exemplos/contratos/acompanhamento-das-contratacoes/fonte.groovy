esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nome: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,  
  
  id: Esquema.inteiro,
  numeroTermo: Esquema.inteiro,
  ano: Esquema.inteiro,
  fornecedorNome: Esquema.caracter,
  dataFimVigencia: Esquema.data,
  valorOriginal: Esquema.numero,
  tipoInstrumentoDescricao: Esquema.caracter,
  fundamentoLegalLei: Esquema.inteiro,
  fundamentoLegalAno: Esquema.inteiro,
  fundamentoLegalArtigo: Esquema.inteiro,
  fundamentoLegalInciso: Esquema.caracter,
  tipoObjetoDescricao: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteContratacoes = Dados.contratos.v1.contratacoes;
fonteEntidades = Dados.contratos.v1.entidades;

pEntidade = parametros.pEntidade.selecionados.valor
pDataInicialVencimento = parametros.pDataInicialVencimento?.valor.format("yyyy-MM-dd")
pDataFinalVencimento = parametros.pDataFinalVencimento?.valor.format("yyyy-MM-dd")
pTipoInstrumento = parametros.pTipoInstrumento?.selecionados?.valor

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj, true);  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nome = itemEntidades?.nome ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades.cep);  
  entidade_telefone = formatarTelefone(itemEntidades.telefone);
  entidade_email = itemEntidades?.email ?: null;
  entidade_site = itemEntidades?.site ?: null;
}


filtroContratacoes = "entidade.id in (${pEntidade.join(', ')}) and situacao != 'RESCINDIDO'"


if(pTipoInstrumento){
  filtroContratacoes += " and tipoInstrumento.id in (${pTipoInstrumento.join(', ')})"
}

if(pDataInicialVencimento){
  filtroContratacoes += " and ((dataNovaVigenciaFinal is not null and dataNovaVigenciaFinal >= $pDataInicialVencimento) or (dataNovaVigenciaFinal is null and dataFimVigencia >= $pDataInicialVencimento))"
}

if(pDataFinalVencimento){
  filtroContratacoes += " and ((dataNovaVigenciaFinal is not null and dataNovaVigenciaFinal <= $pDataFinalVencimento) or (dataNovaVigenciaFinal is null and dataFimVigencia <= $pDataFinalVencimento))"
}

imprimir 'filtroContratacoes: ' + filtroContratacoes

dadosContratacoes = fonteContratacoes.busca(criterio: filtroContratacoes, campos: "id, numeroTermo, ano, dataFimVigencia, dataNovaVigenciaFinal, valorOriginal, fundamentoLegal(ano, lei, artigo, inciso), fornecedor(pessoa(nome)), tipoObjeto(descricao), tipoInstrumento(descricao, exigeTermo), entidade(nome, sigla, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio)").each{ itemContratacoes ->
  
  imprimir itemContratacoes
  
  fonte.inserirLinha(
    id: itemContratacoes.id,
    numeroTermo: itemContratacoes.numeroTermo ?: 0,
    ano: itemContratacoes.ano,
    fornecedorNome: itemContratacoes.fornecedor.pessoa.nome,
    dataFimVigencia: itemContratacoes.dataNovaVigenciaFinal.ano != 1800 ? itemContratacoes.dataNovaVigenciaFinal : itemContratacoes.dataFimVigencia,
    valorOriginal: itemContratacoes.valorOriginal,
    tipoInstrumentoDescricao: itemContratacoes.tipoInstrumento.descricao,
    fundamentoLegalLei: itemContratacoes.fundamentoLegal.lei ?: 0,
    fundamentoLegalAno: itemContratacoes.fundamentoLegal.ano ?: 0,
    fundamentoLegalArtigo: itemContratacoes.fundamentoLegal.artigo ?: 0,
    fundamentoLegalInciso: itemContratacoes.fundamentoLegal.inciso ?: "",
    tipoObjetoDescricao: itemContratacoes.tipoObjeto.descricao,
    
    entidade_nome: entidade_nome,
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
    
  )
  
}

def formataCpfCnpj(pCpfCnpj, ehEntidade=false){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      } else {
        return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
      }
    } else if (pCpfCnpj.length() == 14) {
      if(ehEntidade){
        return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }else{
        return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
      }
    }
  }
  return ""
}

def formataCep(pCep){
  if (pCep) {
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone){
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    }
    else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
  
}


retornar fonte