esquema = [
  dataInicial: Esquema.caracter,
  dataValidade: Esquema.caracter,
  descricao: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  responsavelEntidade: Esquema.caracter,
  emailEntidade: Esquema.caracter,
  logradouroEntidade: Esquema.caracter,
  municipioEntidade: Esquema.caracter,
  estadoEntidade: Esquema.caracter,
  numeroEntidade: Esquema.caracter,
  telefoneEntidade: Esquema.caracter,
  bairroEntidade: Esquema.caracter,
  cnpjEntidade: Esquema.caracter,
  lotacoesFisicas: Esquema.lista(Esquema.objeto([
    descricao: Esquema.caracter
  ])),
  apresentacao: Esquema.caracter,
  objetivos: Esquema.caracter,
  consideracoesPreliminares: Esquema.caracter,
  consideracaoFinal: Esquema.caracter
]

//Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fontePpra = Dados.rh.v1.ppra;
fonteEntidade = Dados.pessoal.v2.entidade;
fonteLotacaoFisica = Dados.pessoal.v2.lotacaoFisica;

//Parâmetros
pPPRA = parametros.pPPRA.selecionado.valor

//Campos
camposPpra = "dataInicial, descricao, apresentacaoEmpresa, objetivo, consideracaoFinal, introducao, dataValidade, ppraLotacoesFisicas(id)"
camposEntidade = "nomeResponsavel, email(emailPrincipal), nome, cnpj, telefone(telefonePrincipal), endereco(numero, bairro(nome), logradouro(descricao, municipio(nome, estado(sigla))))"
camposLotacaoFisica = "numero, id, descricao"

//Critérios
criterioEntidade = "id = $contextoExecucao.idEntidade"

//Dados
dadosPpra = fontePpra.busca(campos: camposPpra, criterio: "id = $pPPRA")
dadosEntidade = fonteEntidade.buscaEntidade(campos: camposEntidade, criterio: criterioEntidade, primeiro: true)


listaLotacoesFisicas = []

dadosPpra.each{ itemPpra ->
   
  //Alimenta lista de lotações físicas
  itemPpra.ppraLotacoesFisicas.each{ itemLotacoesFisicas ->
    //imprimir itemLotacoesFisicas
    fonteLotacaoFisica.busca(campos: camposLotacaoFisica, criterio: "id = $itemLotacoesFisicas.lotacaoFisica.id").each{ itemLF ->
    	listaLotacoesFisicas << [descricao: itemLF.descricao]	
    }
  }
  
  //Monta objeto
  linha = [
    dataInicial: itemPpra.dataInicial.format("dd/MM/yyyy"),
    dataValidade: itemPpra.dataValidade.format("dd/MM/yyyy"),
    descricao: itemPpra.descricao,
    nomeEntidade: dadosEntidade.nome,
    responsavelEntidade: dadosEntidade.nomeResponsavel,
    emailEntidade: dadosEntidade.email.emailPrincipal,
    logradouroEntidade: dadosEntidade.endereco.logradouro.descricao,
    municipioEntidade: dadosEntidade.endereco.logradouro.municipio.nome,
    estadoEntidade: dadosEntidade.endereco.logradouro.municipio.estado.sigla,
    numeroEntidade: dadosEntidade.endereco.numero,
    telefoneEntidade: formatacoesUtilitarias("TELEFONE", dadosEntidade.telefone.telefonePrincipal),
    bairroEntidade: dadosEntidade.endereco.bairro.nome,
    cnpjEntidade: formatacoesUtilitarias("CNPJ", dadosEntidade.cnpj),
    lotacoesFisicas: listaLotacoesFisicas,
    apresentacao: itemPpra.apresentacaoEmpresa,
    objetivos: itemPpra.objetivo,
    consideracoesPreliminares: itemPpra.introducao,
    consideracaoFinal: itemPpra.consideracaoFinal
  ]
  //imprimir linha.lotacoesFisicas
  fonte.inserirLinha(linha)
}

def formatacoesUtilitarias(tipo,campo){
  campoFormatado = "";
  // verifica os tipos para formatar o campo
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
  retornar campoFormatado
}

retornar fonte