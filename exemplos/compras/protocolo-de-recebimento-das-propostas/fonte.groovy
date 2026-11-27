// Gera a definição da fonte de dados dinâmica

esquema = [
  fornecedorCnpj: Esquema.caracter,
  fornecedorNome: Esquema.caracter,
  fornecedorIe: Esquema.caracter,
  processoAno: Esquema.inteiro,
  processoNumero: Esquema.caracter,
  processoObjeto: Esquema.caracter,
  processoNlicitacao: Esquema.caracter,
  processoData: Esquema.data,
  dataAssinatura: Esquema.data,
  processoModalidade: Esquema.caracter,
  enderecoDescricao: Esquema.caracter,
  enderecoCep: Esquema.caracter,
  enderecoNumero: Esquema.caracter,
  enderecoComplemento: Esquema.caracter,
  enderecoBairro: Esquema.caracter,
  entidadeMunicipio: Esquema.caracter,
  entidadeEstado: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeCNPJ: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  enderecoMunicipio: Esquema.caracter,
  enderecoEstado: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeSite: Esquema.caracter, 
  entidadeEmail: Esquema.caracter,
  assinantes: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    funcao: Esquema.caracter
  ])
  
];

fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros recebidos
p_entidade     = parametros.p_entidade.selecionados.valor?:nulo;
p_processoAno = parametros.p_processoAno.selecionado.valor?:nulo;
p_fornecedor = parametros.p_fornecedor.selecionados.valor?:nulo;
p_dataAssinatura = parametros.p_dataAssinatura.valor?:nulo;
p_horaRegistro = parametros.p_horaRegistro.valor?:nulo;
p_minutoRegistro = parametros.p_minutoRegistro.valor?:nulo;
pAssinantes = parametros.pAssinantes.selecionado ?: nulo;


fonteProcesso = Dados.compras.v1.processosAdministrativos;
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes;

// Configura as variáveis advindas de parâmetros de seleção múltipla
if(p_entidade) { 
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor(""); 
}

if(p_fornecedor) { 
  p_fornecedor = ("" + p_fornecedor).expressao(~/[\[\]]/).substituirPor(""); 
}

// Lista os campos necessários no retorno da busca
camposProcessos = "parametroExercicio(exercicio), dataProcesso, id, numeroProcesso, objeto, entidade(nome, cnpj, bairro, endereco, complemento, numero, email, site, cep, id, telefone, nomeEstado, nomeMunicipio),formaContratacao(numeroSequencial, modalidade(descricao))";

// Faz a ordenação do resultado da busca
ordenacaoProcessos = "dataProcesso";

//processosAdministrativos.entidade.id asc, processosAdministrativos.numeroProcesso, processosAdministrativos.dataProcesso

filtro = "id in ($p_processoAno) and entidade.id in ($p_entidade)";

//Criério para ligar o parametro processo e ano a fonte de dados
//imprimir "criterioProcessosNumeroAno: $filtro";

//"entidade.id = ($p_numeroProcesso) and entidade.id =  ($p_anoProcesso)

assinantes = []
assinantes << [
  nome: "Assinatura do Responsável",
  cpfCnpj: "",
  funcao: ""
]
if(pAssinantes){
  assinantes.clear()
  fonteGruposAssinantes.busca(criterio:"grupoAssinatura.id = $pAssinantes", ordenacao:"ordem asc", campos: "ordem, grupoAssinatura(nome), responsavel(pessoa(nome), funcao)").each{ itemAssinantes ->
    assinantes << [
	  nome: itemAssinantes.responsavel.pessoa.nome.toUpperCase(),
      cpfCnpj: itemAssinantes.responsavel.pessoa.cpfCnpj,
      funcao: itemAssinantes.responsavel.funcao
    ]
  }
}


//INICIAR PERCORRER PRINCIPAL DOS PROCESSOS ADMINSTRATIVOS
buscaProcesso = fonteProcesso.busca(criterio:filtro, campos: camposProcessos, ordenacao: ordenacaoProcessos);

for(bProcessos in buscaProcesso) {

  processoAno = bProcessos.parametroExercicio.exercicio?:0;
  processoNumero = bProcessos.numeroProcesso?:0;
  processoObjeto = bProcessos.objeto?:"";
  processoNlicitacao = bProcessos.formaContratacao.numeroSequencial?:0;
  processoData = bProcessos.dataProcesso;
  processoModalidade = bProcessos.formaContratacao.modalidade.descricao?:"";
  entidadeMunicipio = bProcessos.entidade.nomeMunicipio?:"";
  entidadeEstado = bProcessos.entidade.nomeEstado?:"";
  entidadeBairro = bProcessos.entidade.bairro?:"";
  entidadeCNPJ = bProcessos.entidade.cnpj?:"";
  entidadeTelefone = bProcessos.entidade.telefone?:"";
  entidadeEndereco = bProcessos.entidade.endereco?:"";
  entidadeNumero = bProcessos.entidade.numero?:"";
  entidadeCep = bProcessos.entidade.cep?:"";
  entidadeSite = bProcessos.entidade.site?:"";
  entidadeEmail = bProcessos.entidade.email?:"";
    
  //FIM DA BUSCA POR PROCESSOS
   
  //Início da busca de dados do fornecedor
  bPessoasFornecedores = Dados.compras.v1.pessoas.fornecedores;
  
  camposPessoasFornecedores = "id, pessoa (id,nome,cpfCnpj, pessoaJuridica(inscricaoEstadual))";
  
  criterioPessoasFornecedores = "id in ($p_fornecedor)";
   
  //Início do percorrer de fornecedores
  buscaPessoasFornecedores = bPessoasFornecedores.busca(criterio:criterioPessoasFornecedores, campos:camposPessoasFornecedores);
  
  for(bPessoasFornecedores in buscaPessoasFornecedores) {
    
    fornecedorCnpj = bPessoasFornecedores.pessoa.cpfCnpj?:"";
    fornecedorNome = bPessoasFornecedores.pessoa.nome?:"";
    fornecedorIe = bPessoasFornecedores.pessoa.pessoaJuridica.inscricaoEstadual?:"";
    pessoaId =  bPessoasFornecedores.pessoa.id?:0; 
  
     //Início da busca pelo endereço do fornecedor
    bEnderecos = Dados.compras.v1.pessoas.enderecos;
    
    camposEndereco = "cep, numero, complemento, logradouro(nome), bairro(nome), municipio(nome, estado(nome)) ";
    criterioEndereco = "pessoa.id = $pessoaId";
    enderecoDescricao = "";
    enderecoCep = "";
    enderecoNumero = "";
    enderecoComplemento = "";
    enderecoBairro = "";
    enderecoMunicipio = "";
    enderecoEstado = "";  
      
    //Início do percorrer de endereços de fornecedores
    buscaEnderecos = bEnderecos.busca(criterio: criterioEndereco, campos:camposEndereco);
    for(bEnderecos in buscaEnderecos) {
      
      enderecoDescricao = bEnderecos.logradouro.nome?:"";
      enderecoCep = bEnderecos.cep?:"";
      enderecoNumero = bEnderecos.numero?:"";
      enderecoComplemento = bEnderecos.complemento?:"";
      enderecoBairro = bEnderecos.bairro.nome?:"";
      enderecoMunicipio = bEnderecos.municipio.nome?:"";
      enderecoEstado = bEnderecos.municipio.estado.nome?:"";
      
      if(enderecoCep != ''){
        enderecoCep = enderecoCep.esquerda(5)+'-'+enderecoCep.direita(3);        
      }
      
    }//Fim do percorrer de endereços 
  
      fonte.inserirLinha([
        fornecedorCnpj: fornecedorCnpj,
        fornecedorNome: fornecedorNome,
        fornecedorIe: fornecedorIe,
        processoAno: processoAno,
        processoNumero: processoNumero,
        processoObjeto: processoObjeto,
        processoNlicitacao: processoNlicitacao,
        processoData: processoData,
        processoModalidade: processoModalidade,
        enderecoDescricao: enderecoDescricao,
        enderecoCep: enderecoCep,
        enderecoNumero: enderecoNumero,
        enderecoComplemento: enderecoComplemento,
        enderecoBairro: enderecoBairro,
        enderecoMunicipio: enderecoMunicipio,
        enderecoEstado: enderecoEstado,
        entidadeMunicipio: entidadeMunicipio,
        entidadeEstado: entidadeEstado,
        entidadeBairro: entidadeBairro,
        entidadeCNPJ: entidadeCNPJ,
        entidadeTelefone: entidadeTelefone,
        entidadeEndereco: entidadeEndereco,
        entidadeNumero: entidadeNumero,
        entidadeCep: entidadeCep,
        entidadeSite: entidadeSite, 
        entidadeEmail: entidadeEmail,
        assinantes: assinantes,
        dataAssinatura: p_dataAssinatura?: Datas.hoje()
      ]);    
      imprimir assinantes
     /*imprimir "fornecedorCnpj: $fornecedorCnpj"
     imprimir "fornecedorNome: $fornecedorNome"
     imprimir "fornecedorIe: $fornecedorIe"
     imprimir "processoAno: $processoAno"
     imprimir "processoNumero: $processoNumero"
     imprimir "processoObjeto: $processoObjeto"
     imprimir "processoNlicitacao: $processoNlicitacao"
     imprimir "processoData: $processoData"
     imprimir "processoModalidade: $processoModalidade"
     imprimir "enderecoDescricao: $enderecoDescricao"
     imprimir "enderecoCep: $enderecoCep"
     imprimir "enderecoNumero: $enderecoNumero"
     imprimir "enderecoComplemento: $enderecoComplemento"
     imprimir "enderecoBairro: $enderecoBairro"
     imprimir "enderecoMunicipio: $enderecoMunicipio"
     imprimir "enderecoEstado: $enderecoEstado"
     imprimir "entidadeEndereco: $entidadeEndereco"
     imprimir "entidadeNumero: $entidadeNumero"
     imprimir "entidadeCep: $entidadeCep"*/
    
 	}//Fim do percorrer de fornecedores 

 }// FIM DO PERCORRER PRINCIPAL

retornar fonte;    