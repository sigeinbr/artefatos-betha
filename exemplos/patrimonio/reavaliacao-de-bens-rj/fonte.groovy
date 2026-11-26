itemReavaliacaoBens = Dados.patrimonio.v1.reavaliacaoBens;

// importação dos componentes
utilitarios = Scripts.utilitarios_relatorio.importar();

esquema = [
  id: Esquema.inteiro,
  reavaliacao_tipoReavaliacaoValorizacao_classificacao: Esquema.caracter,
  reavaliacao_tipoReavaliacaoDesvalorizacao_classificacao: Esquema.caracter,
  reavaliacao_comissao_nroComissao: Esquema.inteiro,
  reavaliacao_dhReavaliacao: Esquema.data,
  bem_entidade_id: Esquema.inteiro,
  bem_entidade_nome: Esquema.caracter,
  bem_entidade_sigla: Esquema.caracter,
  bem_entidade_cnpj: Esquema.caracter,
  bem_entidade_bairro: Esquema.caracter,
  bem_entidade_endereco: Esquema.caracter,
  bem_entidade_cep: Esquema.caracter,
  bem_entidade_numero: Esquema.caracter,
  bem_entidade_complemento: Esquema.caracter,
  bem_entidade_telefone: Esquema.caracter,
  bem_entidade_nomeMunicipio: Esquema.caracter,
  bem_entidade_nomeEstado: Esquema.caracter,
  bem_grupoBem_id: Esquema.inteiro,
  bem_grupoBem_descricao: Esquema.caracter,
  bem_descricao: Esquema.caracter,
  bem_numeroPlaca: Esquema.caracter,
  bem_bemValores_vlDepreciavel: Esquema.numero,
  bem_localizacao: Esquema.caracter,
  nomeEstado: Esquema.caracter,
  cepFormatado: Esquema.caracter,
  cnpjFormatado: Esquema.caracter,
  telefoneFormatado: Esquema.caracter,
  vlBem: Esquema.numero,
  diferenca: Esquema.numero,
  vlAnterior: Esquema.numero,
  vlResidual: Esquema.numero,
  anosVidaUtil: Esquema.inteiro,
  notaExplicativa: Esquema.caracter
] ;

dataInicial = parametros.Data_inicial.valor.formatar("yyyy-MM-dd HH:mm:ss");
dataFinal = parametros.Data_final.valor.formatar("yyyy-MM-dd 23:59:59");
entidade = parametros.entidade.selecionado.valor;
gruposBem = parametros.grupoBem.selecionados.valor;
placasBem = parametros.numeroPlaca.selecionados.valor;
nroComissao = parametros.nrComissao.valor;
pLocalizacao = parametros.pLocalizacao.selecionados.valor;
pTipo = parametros.pTipo.selecionados.valor;
pEspecie = parametros.pEspecie.selecionados.valor;
pNota = parametros.pNota.selecionado.valor;

filter = "reavaliacao.dhReavaliacao >= '$dataInicial' and reavaliacao.dhReavaliacao <= '$dataFinal' and entidade.id = $entidade and reavaliacao.situacao = 'FINALIZADA'";

se(pLocalizacao != []){
  filter += " and bem.localizacaoFisica.id in (${pLocalizacao.join(', ')})"
}

se(pTipo != []){
  filter += " and bem.tipoBem.id in (${pTipo.join(', ')})"
}

se(pEspecie != []){
  filter += " and bem.especieBem.id in (${pEspecie.join(', ')})"
}

se(gruposBem != []){
  grupos = ("" + gruposBem).expressao(~/[\[\]]/).substituirPor("")
  filter = filter + " and bem.grupoBem.id in($grupos)"
}

se(placasBem != []){
  filter = filter + " and ("
  quantidadePlacas = placasBem.size();
  percorrer(placasBem) { item, posicao ->
    se (posicao + 1 != quantidadePlacas) {
      filter = filter + "bem.numeroPlaca = '$item' or "
    } senao {
      filter = filter + "bem.numeroPlaca = '$item')"
    }
  }
}

se(nroComissao != null){
  imprimir(nroComissao);
  filter = filter + " and comissao.nroComissao = $nroComissao"
}

fonte = Dados.dinamico.v2.novo(esquema);

fields = "anosVidaUtil, vlResidual, diferenca, vlBem, id, notaExplicativa, reavaliacao(dhReavaliacao, comissao(nroComissao), tipoReavaliacaoValorizacao(classificacao), tipoReavaliacaoDesvalorizacao(classificacao)), bem(entidade(id, nome, sigla, cnpj, bairro, endereco, cep, numero, complemento, telefone, nomeEstado, nomeMunicipio), grupoBem(id, descricao), descricao, numeroPlaca, localizacaoFisica(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao)))))))), bemValores(vlDepreciavel))";

percorrer(dadosReavaliacaoBens = itemReavaliacaoBens.busca(campos: fields, criterio: filter, ordenacao: "bem.grupoBem.descricao asc, bem.id asc, bem.numeroPlaca asc")) {itemReavaliacaoBens ->
  fonte.inserirLinha([
    id: itemReavaliacaoBens.id,    
    reavaliacao_tipoReavaliacaoValorizacao_classificacao: itemReavaliacaoBens.reavaliacao.tipoReavaliacaoValorizacao.classificacao,
    reavaliacao_tipoReavaliacaoDesvalorizacao_classificacao: itemReavaliacaoBens.reavaliacao.tipoReavaliacaoDesvalorizacao.classificacao,
    reavaliacao_comissao_nroComissao: itemReavaliacaoBens.reavaliacao.comissao.nroComissao,
    reavaliacao_dhReavaliacao: itemReavaliacaoBens.reavaliacao.dhReavaliacao,
    bem_entidade_id: itemReavaliacaoBens.bem.entidade.id,
    bem_entidade_nome: itemReavaliacaoBens.bem.entidade.nome,
    bem_entidade_sigla: itemReavaliacaoBens.bem.entidade.sigla,
    bem_entidade_bairro: itemReavaliacaoBens.bem.entidade.bairro,
    bem_entidade_endereco: itemReavaliacaoBens.bem.entidade.endereco,
    bem_entidade_numero: itemReavaliacaoBens.bem.entidade.numero,
    bem_entidade_complemento: itemReavaliacaoBens.bem.entidade.complemento,
    bem_entidade_nomeMunicipio: itemReavaliacaoBens.bem.entidade.nomeMunicipio,
    bem_grupoBem_id: itemReavaliacaoBens.bem.grupoBem.id,
    bem_grupoBem_descricao: itemReavaliacaoBens.bem.grupoBem.descricao,
    bem_descricao: itemReavaliacaoBens.bem.descricao,
    bem_numeroPlaca: itemReavaliacaoBens.bem.numeroPlaca,
    bem_bemValores_vlDepreciavel: itemReavaliacaoBens.bem.bemValores.vlDepreciavel,
    bem_localizacao: getLocalizacaoFisica(itemReavaliacaoBens.bem.localizacaoFisica),
    nomeEstado: utilitarios.nomeEstadoPorSigla(itemReavaliacaoBens.bem.entidade.nomeEstado),
    cepFormatado: utilitarios.formatarCampos("CEP", itemReavaliacaoBens.bem.entidade.cep),
    cnpjFormatado: utilitarios.formatarCampos("CNPJ", itemReavaliacaoBens.bem.entidade.cnpj),
    telefoneFormatado: utilitarios.formatarCampos("TELEFONE", itemReavaliacaoBens.bem.entidade.telefone),
    vlBem: itemReavaliacaoBens.vlBem,
    diferenca: itemReavaliacaoBens.diferenca,
    vlAnterior: ( itemReavaliacaoBens.vlBem -  itemReavaliacaoBens.diferenca),
    vlResidual: itemReavaliacaoBens.vlResidual,
    anosVidaUtil: itemReavaliacaoBens.anosVidaUtil,
    notaExplicativa: itemReavaliacaoBens.notaExplicativa
  ]);
}

def getLocalizacaoFisica(listaLocalizacao) {
  
  localizacao = listaLocalizacao?.descricao?:""
  
  if (localizacao) {   
    nivel = "localizacaoFisicaPai"
    localizacaoAux = listaLocalizacao
    for(i = 0; i < 9 ;i++) {
      
      localizacaoAux = localizacaoAux."${nivel}"    
      descricao = localizacaoAux.descricao
      
      if (!descricao) {
        break
      }   
      localizacao = descricao + " > " + localizacao      
    }    
  }
  
  imprimir localizacao
  
  return localizacao
}

retornar fonte;