enumerador = importar "enumerador";

esquema = [
  entidade_cnpj : Esquema.caracter,
  entidade_bairro : Esquema.caracter,
  entidade_endereco : Esquema.caracter,
  entidade_cep : Esquema.caracter,
  entidade_numero : Esquema.caracter,
  entidade_telefone : Esquema.caracter,
  entidade_email : Esquema.caracter,
  entidade_site : Esquema.caracter,
  entidade_nomeEstado : Esquema.caracter,
  entidade_nomeMunicipio : Esquema.caracter,
  codigo: Esquema.inteiro, 
  inscricaoImobiliariaFormatada : Esquema.caracter,
  contribuinteNome : Esquema.caracter,
  apartamento: Esquema.caracter,
  bloco : Esquema.caracter,
  cep : Esquema.caracter, 
  complemento : Esquema.caracter,
  lote : Esquema.caracter,
  matricula : Esquema.caracter,
  numero : Esquema.caracter,
  quadra : Esquema.caracter,
  setor : Esquema.caracter,
  secao  : Esquema.inteiro,
  situacao : Esquema.caracter,
  face : Esquema.caracter,
  bairroNome : Esquema.caracter,
  cbbairos: Esquema.caracter,
  condominioNome : Esquema.caracter,
  logradouroNome : Esquema.caracter,
  loteamento : Esquema.caracter,
  logradouroTipo : Esquema.caracter,
  idImovelPrincipal: Esquema.inteiro,
  inscricaoanterior : Esquema.caracter,
  cep : Esquema.caracter,
  inscricaoIncra : Esquema.caracter,
  corresponsavelnome:Esquema.caracter,
  coresponsavelId: Esquema.caracter,
  distritonome:Esquema.caracter,
  unidade:Esquema.inteiro,
  localidadedescricao : Esquema.caracter, 
  ResponsavelcpfCnpj : Esquema.caracter,
  responsavelId: Esquema.caracter, 
  englobacom : Esquema.inteiro
];

fonte = Dados.dinamico.v2.novo(esquema);

idParam = parametros.Cdimovel?.valor; 
idParambairro = parametros.cbbairos?.valor;
idParamlogradouro = parametros.logradouro?.valor;
idParamsituacao = parametros.situacao?.valor;
dataMovimentacaoInicial = parametros.dataMovimentacaoInicial?.valor?.format("yyyy-MM-dd'T'00:00:00.000")
dataMovimentacaoFinal = parametros.dataMovimentacaoFinal?.valor?.format("yyyy-MM-dd'T'23:59:59.999")
ordem = parametros.ordem.selecionado?.valor
unidade = parametros.unidade.selecionados?.valor

// Busca imoveis
imovel = Dados.tributos.v2.imoveis;
fonteMovimentacoes = Dados.tributos.v2.imoveis.movimentacoes;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "id, endereco, bairro, cnpj, cep, numero, telefone, email, site, municipio(nome, estado(nome))").each{ itemEntidades ->
  
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.municipio?.nome ?: "";
  entidade_nomeEstado = itemEntidades?.municipio?.estado?.nome ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}


camposimovel = "id"

criterioimovel = ""
se (parametros.Cdimovel?.valor){
  criterioimovel = "codigo in($idParam)"
}

se (parametros.quadra?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParamquadra = parametros.quadra?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "quadra in($idParamquadra)" 
  imprimir criterioimovel
}  
se (parametros.lote?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParamLote = parametros.lote?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "lote in($idParamLote)" 
}   


se (parametros.complemento?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idcomplemento = parametros.complemento?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')
  criterioimovel += "complemento in($idcomplemento)" 
}  
se (parametros.cbbairos?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParambairro = parametros.cbbairos?.valor 
  criterioimovel += "bairro.id in($idParambairro)" 
}  

se (parametros.logradouro?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParamlogradouro = parametros.logradouro?.valor 
  criterioimovel += "logradouro.id in($idParamlogradouro)" 
}  

se (parametros.loteamento?.valor){
  idParamloteamento = parametros.loteamento?.valor
  se (criterioimovel != ''){
    criterioimovel += " and "
  }
  criterioimovel = "loteamento.id in($idParamloteamento)"
}

se (parametros.situacao?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  criterioimovel +=  "situacao = '$idParamsituacao'" 
} 
se (parametros. condominio?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParamcondominio = parametros.condominio?.valor 
  criterioimovel += " condominio.id in($idParamcondominio)" 
}  
se (parametros.responsavelId?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParamcontribuinte = parametros.responsavelId?.valor 
  criterioimovel += " responsavel.id in($idParamcontribuinte)" 
}  
se (parametros.coresponsavelId?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParamcoresponsavel =  parametros.coresponsavelId?.valor 
  criterioimovel += " corresponsavel.id in($idParamcoresponsavel)" 
} 

se (parametros.apartamento?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  apartamento = parametros.apartamento?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "apartamento in($apartamento)" 
}   
se (parametros.campo1?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParaminsccampo1 = parametros.campo1?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "inscricaoImobiliaria.campo1 in($idParaminsccampo1)" 
}   

se (parametros.campo2?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParaminsccampo2 = parametros.campo2?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "inscricaoImobiliaria.campo2 in($idParaminsccampo2)" 
}   

se (parametros.campo3?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParaminsccampo3 = parametros.campo3?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "inscricaoImobiliaria.campo3 in($idParaminsccampo3)" 
}   


se (parametros.campo4?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParaminsccampo4 = parametros.campo4?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "inscricaoImobiliaria.campo4 in($idParaminsccampo4)" 
}   
se (parametros.campo5?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParaminsccampo5 = parametros.campo5?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "inscricaoImobiliaria.campo5 in($idParaminsccampo5)" 
}   

se (parametros.campo6?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParaminsccampo6 = parametros.campo6?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "inscricaoImobiliaria.campo6 in($idParaminsccampo6)" 
}   
se (parametros.campo7?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParaminsccampo7 = parametros.campo7?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "inscricaoImobiliaria.campo7 in($idParaminsccampo7)" 
}   
se (parametros.campo8?.valor) {
  se (criterioimovel!='') {
    criterioimovel += ' and '
  }
  idParaminsccampo8 = parametros.campo8?.valor?.split(',').collect{item -> "'" + item + "'"}.join(',')  
  criterioimovel += "inscricaoImobiliaria.campo8 in($idParaminsccampo8)" 
}

if (unidade) {
  if (criterioimovel) {
    criterioimovel += ' and '
  }
  unidadeFilter = unidade.findAll { Numeros.ehNumero(it) }
  if (unidadeFilter) {
    criterioimovel += "unidade in (${unidadeFilter.join(',')})"
  } else {
    criterioimovel += "unidade = -99"
  }  
}


if((dataMovimentacaoInicial || dataMovimentacaoFinal) && !idParamsituacao){
  suspender("Para utilização dos parãmetros 'Data da movimentação inicial' e 'Data da movimentação final', o parâmetro 'Situação' deve ser preenchido!")
}

// Percorre para buscar imovel 

mapImoveis = [:]

percorrer(imovel.busca(campos: camposimovel, criterio: criterioimovel)){ imovel ->
  
  chave = imovel.id
  
  dataSituacaoFormat = ''
  dataSituacao = ''
  
  criterioMovimentacao =  "tipoMovimentacao in ('SITUACAO', 'CRIACAO_CADASTRO') and idImovel = $imovel.id"
  
  dadosMovimentacoes = fonteMovimentacoes.busca(criterio: criterioMovimentacao, ordenacao: "dhMovimentacao desc", campos: "idImovel, dhMovimentacao", parametros: [limit:1]).each{ itemMovimentacoes ->
    
    dataSit = itemMovimentacoes.dhMovimentacao
    dataSituacaoFormat = dataSit.format("dd/MM/yyyy")
    dataSituacao = itemMovimentacoes.dhMovimentacao.format("yyyy-MM-dd'T'hh:MM:ss.SSS")
  }
  
  if((dataMovimentacaoInicial || dataMovimentacaoFinal) && idParamsituacao){
    
    if(dataMovimentacaoInicial){
      if(dataSituacao < dataMovimentacaoInicial){
        return
      }
    }
    if(dataMovimentacaoFinal){
      if(dataSituacao > dataMovimentacaoFinal){
        return
      }
    }
    
  }
  
  situacaoImovel = imovel.situacao.descricao + ' em ' + dataSituacaoFormat
  englobado = Dados.tributos.v2.imoveis;
  camposimovelenglobado = "id"
  criterioimovelenglobado = 'id = ' + imovel.idImovelPrincipal;
  percorrer(englobado.busca(campos:camposimovelenglobado,criterio:criterioimovelenglobado)){ engloba ->
    imovelprincipal = [englobacom: engloba.codigo]
  };
    se (imovel.idImovelPrincipal == 0){
      imovelprincipal = [englobacom: 0]
    };
      
      mapImoveis[chave] = [
        codigo: imovel.codigo, 
        inscricaoImobiliariaFormatada : imovel.inscricaoImobiliariaFormatada,
        contribuinteNome : imovel.responsavel.nome,
        contribuinteCodigo: imovel.responsavel.codigo,
        apartamento: imovel.apartamento,
        bloco : imovel.bloco,
        cep : imovel.cep,
        complemento : imovel.complemento,
        lote : imovel.lote,
        matricula : imovel.matricula,
        numero : imovel.numero,
        quadra : imovel.quadra,
        setor : imovel.setor,
        secao  : imovel.secao,
        situacao : situacaoImovel,
        face : imovel.face,
        bairroNome : imovel.bairro.nome,
        cbbairos : imovel.bairro.id,
        condominioNome : imovel.condominio.nome,
        logradouroNome : imovel.logradouro.nome,
        logradouroTipo : imovel.logradouro.tipoLogradouroDescricao,
        loteamento :imovel.loteamento.nome, 
        idImovelPrincipal: imovel.idImovelPrincipal, 
        cep : imovel.cep,
        inscricaoIncra : imovel.inscricaoIncra,
        corresponsavelnome:imovel.corresponsavel.nome,
        coresponsavelId: imovel.corresponsavel.id,
        distritonome:imovel.distrito.nome,
        unidade:imovel.unidade,
        localidadedescricao:imovel.localidade.descricao,
        ResponsavelcpfCnpj : imovel.responsavel.cpfCnpj,
        responsavelId: imovel.responsavel.id,
        englobacom : imovelprincipal,
        entidade_cnpj : entidade_cnpj,
        entidade_bairro : entidade_bairro,
        entidade_endereco : entidade_endereco,
        entidade_cep : entidade_cep,
        entidade_numero : entidade_numero,
        entidade_telefone : entidade_telefone,
        entidade_email : entidade_email,
        entidade_site : entidade_site,
        entidade_nomeEstado : entidade_nomeEstado,
        entidade_nomeMunicipio : entidade_nomeMunicipio,
      ]
}

if(ordem){
  mapImoveis = mapImoveis.sort{a, b -> a.value.get(ordem) <=> b.value.get(ordem)}
}else{
  mapImoveis = mapImoveis.sort{a, b -> a.value.get('codigo') <=> b.value.get('codigo')}
}

mapImoveis.each{ chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte;