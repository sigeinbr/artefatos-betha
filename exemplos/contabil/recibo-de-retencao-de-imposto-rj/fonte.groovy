esquema = [
  id : Esquema.numero,
  exercicio : Esquema.numero,
  nomeEntidade : Esquema.caracter,
  cnpjEntidade : Esquema.caracter,
  ufEntidade : Esquema.caracter,
  
  liquidacaoData : Esquema.caracter,
  liquidacaoValor : Esquema.numero,
  liquidacaoNumero : Esquema.numero,
  
  empenhoCredorNome : Esquema.caracter,
  empenhoCredorCPF : Esquema.caracter,
  empenhoCredorCNPJ : Esquema.caracter,
  empenhoCredorTipo : Esquema.caracter,
  
  dividaCredorNome : Esquema.caracter,
  dividaCredorCPF : Esquema.caracter,
  dividaCredorCNPJ : Esquema.caracter,
  dividaCredorTipo : Esquema.caracter,
  
  diariaCredorNome : Esquema.caracter,
  diariaCredorCPF : Esquema.caracter,
  diariaCredorCNPJ : Esquema.caracter,
  diariaCredorTipo : Esquema.caracter,
  
  precatorioCredorNome : Esquema.caracter,
  precatorioCredorCPF : Esquema.caracter,
  precatorioCredorCNPJ : Esquema.caracter,
  precatorioCredorTipo : Esquema.caracter,
  
  retencaoVinculoValor : Esquema.numero,
  empenhoEspecificacao : Esquema.caracter,
  
  enderecoCredor : Esquema.caracter,
  
  empenhoCredorInscricaoMunicipal : Esquema.caracter,
  retencaoVinculoRetencaoDescricao : Esquema.caracter,
  empenhoIdentificador : Esquema.caracter,
  retencaoVinculoId : Esquema.caracter,
  empenhoDiariaCredorNome : Esquema.caracter,
  listaComprovantes : Esquema.lista(
    Esquema.objeto([
      comprovantesTipo : Esquema.caracter,
      comprovantesNumero : Esquema.caracter,
      comprovantesData : Esquema.caracter,
      comprovantesValor : Esquema.numero
    ])),
  valorTotalComprovante : Esquema.numero,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];

//BLOCO DE VARIAVEIS
id = 0;
nomeEntidade = "";
cnpjEntidade = "";
ufEntidade = "";
liquidacaoData = "";
liquidacaoValor = "";
liquidacaoNumero = "";

empenhoCredorNome = "";
empenhoCredorCPF = "";
empenhoCredorCNPJ = "";
empenhoCredorTipo = "";

dividaCredorNome = "";
dividaCredorCPF = "";
dividaCredorCNPJ = "";
dividaCredorTipo = "";

diariaCredorNome = "";
diariaCredorCPF = "";
diariaCredorCNPJ = "";
diariaCredorTipo = "";

precatorioCredorNome = "";
precatorioCredorCPF = "";
precatorioCredorCNPJ = "";
precatorioCredorTipo = "";

retencaoVinculoValor = "";
empenhoEspecificacao = "";

empenhoCredorInscricaoMunicipal = "";
retencaoVinculoRetencaoDescricao = "";
empenhoIdentificador = "";
retencaoVinculoId = "";
empenhoDiariaCredorNome = "";
valorTotalComprovante = "";
enderecoCredor = "";

fonte = Dados.dinamico.v2.novo(esquema);

retencao = parametros.retencao.selecionado.valor
exercicio = parametros.exercicio.valor
liquidacao = parametros.liquidacao.selecionados?.valor?:nulo
credor = parametros.credor.selecionados?.valor?:nulo

imprimir "retencao:$retencao"
imprimir "credor: $credor" 
se(credor != nulo){
  credor = (""+credor).expressao(~/[\[\]]/).substituirPor("");
}

imprimir "credor: $credor" 
se(liquidacao != nulo){
  liquidacao = (""+liquidacao).expressao(~/[\[\]]/).substituirPor("");
}
entidade = parametros.entidade.selecionado.valor
assinaturas = parametros.assinaturas?.selecionado?.valor?:""

mapaComprovantes = [:];
listaAssinaturas = [];

/*ASSINATURAS*/
se(assinaturas != ""){
  fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
  camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
  criteriosAssinantes = "entidade.id = $entidade and grupoConfiguracaoAssinatura.descricao = '$assinaturas'";
  ordenacaoAssinatura = "assinante.ordem asc"
  fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
  listaAssinaturas    = [] 
  nome                = "";
  cpf                 = "";
  funcao              = "";
  complemento         = "";
  
  imprimir criteriosAssinantes;
  // lista de assinantes
  imprimir "começando assinaturas"
  percorrer(fonteAssinaturas){ assinatura ->         
    nome = assinatura.assinante.nome;
    cpf =  assinatura.assinante.cpfFormatado;
    funcao = assinatura.assinante.funcao;
    complemento =  assinatura.assinante.complemento;
    imprimir "NOME: $nome -> CPF: $cpf -> FUNCAO: $funcao -> COMPLEMENTO: $complemento";      	
    listaAssinaturas << [
      nome: assinatura.assinante.nome,
      cpf: assinatura.assinante.cpfFormatado,
      funcao: assinatura.assinante.funcao, 
      complemento: assinatura.assinante.complemento
    ];
  }
}

/*LIQUIDACOES*/
fonteLiquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes;

camposLiquidacoes = "liquidacao.id, id,liquidacao(entidade(nome,cnpj,uf), data, valor,numeroCadastro.numero), "
camposLiquidacoes += "liquidacao.empenho(credor(id, nome, tipo, credorFisica.pessoaFisica.cpf, credorJuridica.pessoaJuridica.cnpj )),"
camposLiquidacoes += "liquidacao.empenho.divida(credor(id, nome, tipo, credorFisica.pessoaFisica.cpf, credorJuridica.pessoaJuridica.cnpj )),"
camposLiquidacoes += "liquidacao.empenho.diaria(credor(id,nome, tipo, credorFisica.pessoaFisica.cpf, credorJuridica.pessoaJuridica.cnpj,credorJuridica.credor.nome )), "
camposLiquidacoes += "liquidacao.empenho.precatorio(credor( id,nome, tipo, credorFisica.pessoaFisica.cpf, credorJuridica.pessoaJuridica.cnpj )), "
camposLiquidacoes += "retencaoVinculo.valor, liquidacao.empenho.especificacao, liquidacao.empenho.credor.inscricaoMunicipal, retencaoVinculo.retencaoExercicio.retencao.descricao, liquidacao.empenho.identificador, liquidacao.exercicio.ano, retencaoVinculo.id"

criterioLiquidacoes = "liquidacao.entidade.id = $entidade and retencaoVinculo.retencaoExercicio.retencao.id = $retencao";

criterioLiquidacoes += " and liquidacao.exercicio.ano = $exercicio ";

se(credor != nulo){
  criterioLiquidacoes += " and liquidacao.empenho.credor.id in ($credor) ";
}

se(liquidacao != nulo){
  criterioLiquidacoes += " and liquidacao.numeroCadastro.numero in ($liquidacao) ";
}


 
imprimir "credor2:$credor"


//criterioLiquidacoes += " and retencaoVinculo.retencaoExercicio.retencao.id = $retencao";

ordenacaoLiquidacoes = "liquidacao.data, liquidacao.numeroCadastro.numero";
imprimir "criterioLiquidacoes: $criterioLiquidacoes" 


mapaLiquidacoes = [:];

fonteLiquidacoes = fonteLiquidacoes.busca(campos:camposLiquidacoes, criterio:criterioLiquidacoes, ordenacao: ordenacaoLiquidacoes);

percorrer(fonteLiquidacoes){ l ->
  imprimir "fonteliquidaçõa: $l"
  fonteEndereco    = Dados.contabilidade.v1.enderecos;
  idCredor = 0;
  enderecoCredor = "";
  
  se(l.liquidacao.empenho.identificador in ["DIARIA"]){
    idCredor = l.liquidacao.empenho.diaria.credor.id;
  } senao{
    se(l.liquidacao.empenho.identificador in ["PRECATORIO"]){
      idCredor = l.liquidacao.empenho.precatorio.credor.id;
    } senao{
      se(l.liquidacao.empenho.identificador in ["DIVIDA"]){
        idCredor = l.liquidacao.empenho..divida.credor.id;
      } senao {
        idCredor = l.liquidacao.empenho.credor.id;
      }
    }
  }
  
  cidadeCredor = "";
  ufCredor = "";
  enderecoCredor = "";
  numeroCredor = "";
  se(idCredor > 0){
    camposEndereco   = "municipio(nome),logradouro(nome,cep),numero,municipio.estado(nome,uf)"
    criterioEndereco = "credor.id = $idCredor"
    
    enderecos      = fonteEndereco.busca(campos:camposEndereco,criterio: criterioEndereco, primeiro: true);
    se(enderecos?.logradouro?.nome != nulo){
      enderecoCredor = (enderecos?.logradouro?.nome);
    }
    se (enderecos.numero != nulo){
      enderecoCredor += " - " + enderecos?.numero?:'';
    }
    cidadeCredor   = enderecos?.municipio?.nome?:'';
    ufCredor       = enderecos?.municipio?.estado?.uf?:'';
    numeroCredor = enderecos?.numero?:'';
  }
  enderecoCredor = "$enderecoCredor, $numeroCredor - $cidadeCredor / $ufCredor"
  
  /*INICIO COMPROVANTES*/
  comprovantes = Dados.contabilidade.v1.comprovantesLiquidacoes;
  
  camposComprovantes = "liquidacao.id, comprovanteVinculo.comprovante.tipo.descricao, comprovanteVinculo.comprovante(id, numero, data, valor)";
  criteriosComprovantes = "liquidacao.exercicio.ano = $exercicio and liquidacao.entidade.id = $entidade ";
  criteriosComprovantes += "and liquidacao.numeroCadastro.numero = $l.liquidacao.numeroCadastro.numero";
/* 
  se(credor){
  criteriosComprovantes += "and liquidacao.empenho.credor.id in ($credor)"
}*/

  
  comprovantes = comprovantes.busca(campos:camposComprovantes, criterio: criteriosComprovantes);
  
  listaComprovantes = [];
  valorTotalComprovante = 0.0;
  percorrer(comprovantes){ comprovante -> 
    imprimir comprovante
    listaComprovantes << [
      comprovantesTipo : comprovante.comprovanteVinculo.comprovante.tipo.descricao,
      comprovantesNumero : comprovante.comprovanteVinculo.comprovante.numero,
      comprovantesData : comprovante.comprovanteVinculo.comprovante.data.formatar("dd/MM/yyyy"),
      comprovantesValor : comprovante.comprovanteVinculo.comprovante?.valor?:0.0,
      liquidacaoId : comprovante.liquidacao.id
    ];
    valorTotalComprovante += comprovante.comprovanteVinculo.comprovante.valor
  }
  /*FIM COMPROVANTES*/
  
  id = l.liquidacao.id;
  nomeEntidade = l.liquidacao.entidade.nome;
  cnpjEntidade = l.liquidacao.entidade.cnpj;
  ufEntidade = l.liquidacao.entidade.uf;
  liquidacaoData = l.liquidacao.data.formatar("dd/MM/yyyy");
  liquidacaoValor = l.liquidacao.valor;
  liquidacaoNumero = l.liquidacao.numeroCadastro.numero;
  
  empenhoCredorNome = l.liquidacao.empenho.credor.nome;
  empenhoCredorCPF = l.liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf;
  empenhoCredorCNPJ = l.liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj;
  empenhoCredorTipo = l.liquidacao.empenho.credor.tipo;
  
  dividaCredorNome = l.liquidacao.empenho.divida.credor.nome;
  dividaCredorCPF = l.liquidacao.empenho.divida.credor.credorFisica.pessoaFisica.cpf;
  dividaCredorCNPJ = l.liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj;
  dividaCredorTipo = l.liquidacao.empenho.divida.credor.tipo;
  
  diariaCredorNome = l.liquidacao.empenho.diaria.credor.nome;
  diariaCredorCPF = l.liquidacao.empenho.diaria.credor.credorFisica.pessoaFisica.cpf;
  diariaCredorCNPJ = l.liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj;
  diariaCredorTipo = l.liquidacao.empenho.diaria.credor.tipo;
  
  precatorioCredorNome = l.liquidacao.empenho.precatorio.credor.nome;
  precatorioCredorCPF = l.liquidacao.empenho.precatorio.credor.credorFisica.pessoaFisica.cpf;
  precatorioCredorCNPJ = l.liquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj;
  precatorioCredorTipo = l.liquidacao.empenho.precatorio.credor.tipo;
  
  retencaoVinculoValor = l.retencaoVinculo.valor;
  empenhoEspecificacao = l.liquidacao.empenho.especificacao;
  
  empenhoCredorInscricaoMunicipal = l.liquidacao.empenho.credor.inscricaoMunicipal;
  retencaoVinculoRetencaoDescricao = l.retencaoVinculo.retencaoExercicio.retencao.descricao;
  empenhoIdentificador = l.liquidacao.empenho.identificador;
  retencaoVinculoId = l.retencaoVinculo.id;
  empenhoDiariaCredorNome = l.liquidacao.empenho.diaria.credor.nome;

  
  fonte.inserirLinha([
        id : id,
    exercicio : exercicio,
    nomeEntidade : nomeEntidade,
    cnpjEntidade : cnpjEntidade,
    ufEntidade : ufEntidade,
    liquidacaoData : liquidacaoData,
    liquidacaoValor : liquidacaoValor,
    liquidacaoNumero : liquidacaoNumero,
    
    empenhoCredorNome : empenhoCredorNome,
    empenhoCredorCPF : empenhoCredorCPF,
    empenhoCredorCNPJ : empenhoCredorCNPJ,
    empenhoCredorTipo : empenhoCredorTipo,
    
    dividaCredorNome : dividaCredorNome,
    dividaCredorCPF : dividaCredorCPF,
    dividaCredorCNPJ : dividaCredorCNPJ,
    dividaCredorTipo : dividaCredorTipo,
    
    diariaCredorNome : diariaCredorNome,
    diariaCredorCPF : diariaCredorCPF,
    diariaCredorCNPJ : diariaCredorCNPJ,
    diariaCredorTipo : diariaCredorTipo,
    
    precatorioCredorNome : precatorioCredorNome,
    precatorioCredorCPF : precatorioCredorCPF,
    precatorioCredorCNPJ : precatorioCredorCNPJ,
    precatorioCredorTipo : precatorioCredorTipo,
    
    retencaoVinculoValor : retencaoVinculoValor,
    empenhoEspecificacao : empenhoEspecificacao,
    
    empenhoCredorInscricaoMunicipal : empenhoCredorInscricaoMunicipal,
    retencaoVinculoRetencaoDescricao : retencaoVinculoRetencaoDescricao,
    empenhoIdentificador : empenhoIdentificador,
    retencaoVinculoId : retencaoVinculoId,
    empenhoDiariaCredorNome : empenhoDiariaCredorNome,
    valorTotalComprovante : valorTotalComprovante,
    listaAssinaturas : listaAssinaturas,
    listaComprovantes : listaComprovantes,
    enderecoCredor : enderecoCredor
  ]);
}
/*FIM LIQUIDACOES*/
retornar fonte;
