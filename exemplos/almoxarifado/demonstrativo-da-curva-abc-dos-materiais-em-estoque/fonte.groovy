 // Gera a definição da fonte de dados dinâmica
esquema = [
  ordem: Esquema.numero,
  descMaterial: Esquema.caracter,
  descGrupo: Esquema.caracter,
  saldoFisico: Esquema.numero,  
  saldoFinanceiro: Esquema.numero,
  percentual: Esquema.numero,
  percentualAcumulado: Esquema.numero,
  categoria: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros recebidos;
p_almoxarifado = parametros.almoxarifado.selecionados.valor;
p_datafin = parametros.dataFinal?.valor?:nulo;
p_grupo = parametros.grupo?.selecionado?.valor?:nulo;
p_classe = parametros.classe?.selecionados?.valor?:nulo;

ordem = 0;
totalGeral = 0;
mapaEspec = [:];
especifAnterior = 0;
almoxarifadoAnterior = 0;

// Configuração dos filtros obrigatórios das fontes que serão utilizadas neste relatório
p_almoxarifado = ("" + p_almoxarifado).expressao(~/[\[\]]/).substituirPor("");

if(p_datafin) { 
  parametroDhFinal= Datas.dataHora(p_datafin.ano, p_datafin.mes, p_datafin.dia, 23, 59);
}



//Fontes que serão utilizadas no relatório
fMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
fPosicaoEstoque = Dados.almoxarifado.v1.posicaoEstoque;
fonteEntidades = Dados.frotas.v1.entidades;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

//Buscando materiais da posição do estoque

camposPosicao = 'materialEspecificacao(id), entidade(nome, cnpj,cep, site,email,telefone, endereco,nomeEstado,cep)';
ordenacaoPosicao = 'material.descricao, material.codigoMaterial';
criterioPosicao = "almoxarifado.id in ($p_almoxarifado)";

buscaPosicao = fPosicaoEstoque.busca(campos: camposPosicao, criterio: criterioPosicao, ordenacao: ordenacaoPosicao);

//Buscando saldo do material no almoxarifado
camposMovimento = 'material(grupo(id,descricao)), saldoFinanceiro, saldoFisico, almoxarifado(id)';
ordenacaoMovimento = 'almoxarifado.id, dataHoraMovimento desc, dataHoraMovimento desc, dataCriacao desc, tipoMovimento desc, id desc';

saldoTotal = 0
tamanhoRelatorio = 0

for (itemPosicao in buscaPosicao) {
  idEspecificacao = itemPosicao.materialEspecificacao.id;
  
  if(especifAnterior == idEspecificacao){
    continue;
  }
  
  entidadeNome = itemPosicao.entidade.nome
  entidadeEstado = itemPosicao.entidade.nomeEstado
  entidadeEndereco = itemPosicao.entidade.endereco
  entidadeCEP = itemPosicao.entidade.cep
  entidadeCNPJ = itemPosicao.entidade.cnpj
  entidadeTelefone = itemPosicao.entidade.telefone
  entidadeEmail = itemPosicao.entidade.email
  entidadeSite = itemPosicao.entidade.site
  
  criteriosMovimento = criterioPosicao + " and materialEspecificacao.id = $idEspecificacao";
  
  if(p_datafin) { 
    criteriosMovimento += " and dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";
  }
  
  buscaMovimento = fMovimentoAlmoxarifado.busca(campos: camposMovimento, criterio: criteriosMovimento, ordenacao: ordenacaoMovimento);
  
  for (itemMovimento in buscaMovimento) {
    
    idGrupo = itemMovimento.material.grupo.id
    grupo = [
      idEspecificacao: idEspecificacao
    ];  
    
    
    idAlmoxarifado = itemMovimento.almoxarifado.id;
    
    if((almoxarifadoAnterior == idAlmoxarifado) && (especifAnterior == idEspecificacao)){
      continue;
    }
    
    almoxarifadoAnterior = idAlmoxarifado;
    especifAnterior = idEspecificacao;
    descMaterial = itemMovimento.material.descricao?:"";
    descGrupo = itemMovimento.material.grupo.descricao
    sldFisico = itemMovimento.saldoFisico;
    sldFinanceiro = itemMovimento.saldoFinanceiro;
    
    if(mapaEspec[grupo]){
      mapaEspec[grupo]['saldoFisico'] = mapaEspec[grupo].saldoFisico +sldFisico
      mapaEspec[grupo]['saldoFinanceiro'] = mapaEspec[grupo].saldoFinanceiro +sldFinanceiro
      
    } else {
 mapaEspec[grupo] = [
        descMaterial: descMaterial,
        descGrupo: descGrupo,
        saldoFisico: sldFisico,
        saldoFinanceiro: sldFinanceiro
      ];

    }
    
    saldoTotal += sldFinanceiro
    
  }

}

percentualAcumulado = 0
listaDados = mapaEspec.values().sort{o1,o2 -> o2.saldoFinanceiro <=> o1.saldoFinanceiro}
ordem = 0
count = 0
for (it in listaDados){
   count++
  if (it.saldoFinanceiro != 0){
    percentual = Numeros.arredonda(it.saldoFinanceiro * 100/saldoTotal,2)
    percentualAcumulado += percentual
    unitario = Numeros.arredonda(percentual / it.saldoFinanceiro,2)
    if (percentualAcumulado <= 80){
      categoria = "A"
    }else if (percentualAcumulado > 80 && percentualAcumulado <= 95 ){
      categoria = "B"
    }else {
      categoria = "C" 
    }
    
    imprimir "percentualAcumulado $percentualAcumulado, valorTotal $it.saldoFinanceiro, qtd $it.saldoFisico, categoria $categoria"
    fonte.inserirLinha(
      ordem: ++ordem,
      descMaterial: it.descMaterial,
      descGrupo : it.descGrupo,
      saldoFisico : it.saldoFisico,
      saldoFinanceiro: it.saldoFinanceiro,
      percentual: percentual,
      percentualAcumulado: percentualAcumulado,
      categoria: categoria,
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
  if (count>=38){
   break; 
  }
}

imprimir listaDados

retornar fonte;