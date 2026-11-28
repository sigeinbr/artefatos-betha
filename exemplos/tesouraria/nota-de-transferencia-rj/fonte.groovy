/*
TODO:
	Avaliar padrão da lista de assinatura
*/
utilitarios = Scripts.util_tesouraria_cloud_custom.importar();

esquema = [
  contaBancoOrigem: Esquema.caracter,
  contaAgenciaOrigem: Esquema.caracter,
  contaNumeroOrigem: Esquema.caracter,
  contaDescricaoOrigem: Esquema.caracter,
  contaTipoOrigem: Esquema.caracter,
  contaBancoDestino: Esquema.caracter,
  contaAgenciaDestino: Esquema.caracter,
  contaNumeroDestino: Esquema.caracter,
  contaDescricaoDestino: Esquema.caracter,
  contaTipoDestino: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDescricao: Esquema.caracter,
  valor: Esquema.numero,
  especificacao: Esquema.caracter,
  dataTransferencia: Esquema.data,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

/* PARAMETROS */
exercicio = parametros.exercicio.valor?:nulo;
entidade = parametros.entidade.selecionado?.valor?:nulo;
dataIni = parametros.dataIni?.valor?:nulo;
dataFim = parametros.dataFim?.valor?:nulo;
contaOrigem = parametros.contaOrigem.selecionado?.valor?:nulo;
contaDestino = parametros.contaDestino.selecionado?.valor?:nulo;
recurso = parametros.recurso?.selecionados?.valor?:nulo;
assinatura = parametros.assinatura?.selecionado?.valor?:"Transferência";
idTransferencia = parametros.id?.selecionados?.valor?:0;

dataIni = dataIni?dataIni.formatar("yyyy-MM-dd"):nulo;
dataFim = dataFim?dataFim.formatar("yyyy-MM-dd"):nulo;

se(recurso){
  recurso = ("" + recurso).expressao(~/[\[\]]/).substituirPor("");
}

/* Verifica se é execução pela tela */
ehValido = true;
ehAmbienteSistema = true;
// vamos criar o criterio com base nessa condição.
se(Integer.valueOf(idTransferencia[0]) == 0){
  ehAmbienteSistema = false; // informo se a nota  é de ambiente do sistema ou não.
  se(exercicio == nulo || entidade == nulo){// verifica se os parâmeros estão preenchidos.
    ehValido = false;
  }
}senao{
  idTransferencia = idTransferencia.join(",");
}

se(ehValido){
  /* ASSINATURAS */
  se(ehAmbienteSistema==false){
    criteriosAssinantes = "entidade.id = $entidade and grupoConfiguracaoAssinatura.descricao = '$assinatura'";
  }senao{
    transfAssinatura = Dados.contabilidade.v1.transferencias.busca(criterio: "id in ($idTransferencia)", campos: "exercicio.ano, entidade.id", primeiro:true);
    criteriosAssinantes = "grupoConfiguracaoAssinatura.descricao = '$assinatura'";
    criteriosAssinantes += transfAssinatura?" and entidade.id = $transfAssinatura.entidade.id":"";
  }
  fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
  camposAssinatura    = "grupoConfiguracaoAssinatura(id,descricao),assinante(id,nome,cpfFormatado,funcao,complemento)"
  ordenacaoAssinatura = "assinante.ordem asc"
  fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
  listaAssinaturas    = [] 
  nome                = "";
  cpf                 = "";
  funcao              = "";
  complemento         = "";
  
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
  //Configura o componente de formatações
  exercParam = exercicio?:transfAssinatura?.exercicio?.ano?:nulo
  se(exercParam){
    configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercParam);
    idRecurso         = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
      mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
  }
  /* BUSCA DAS TRANSFERENCIAS */
  camposTransferencias = "tipoContaOrigem, tipoContaDestino, valor, finalidade, baixa(data), recurso(numero, descricao), contaBancariaOrigem(descricao, conta(numero, digito, banco(nome), agencia(numeroAgencia, digitoAgencia))), contaBancariaDestino(descricao, conta(banco(nome), numero, digito, agencia(numeroAgencia, digitoAgencia)))";
  
  se(ehAmbienteSistema == false){
    criterioTransferencias = "exercicio.ano = $exercicio and entidade.id = $entidade and baixa.data >= $dataIni and baixa.data <= $dataFim";
    se(recurso){
      criterioTransferencias += " and recurso.id in ($recurso)";
    }
    se(contaOrigem){
      criterioTransferencias+= " and contaBancariaOrigem.id = $contaOrigem";
    }
    se(contaDestino){
      criterioTransferencias+= " and contaBancariaDestino.id = $contaDestino";
    }
  }senao{
    criterioTransferencias = "id in ($idTransferencia)";
  }
  imprimir "Critérios transferências -> $criterioTransferencias";
  fonteTransferencias = Dados.contabilidade.v1.transferencias;
  dadosTransferencias = fonteTransferencias.busca(criterio: criterioTransferencias,campos: camposTransferencias)
  
  percorrer (dadosTransferencias) { transf ->
    contaAgenciaOrigem = transf.contaBancariaDestino.conta.agencia.numeroAgencia;
    contaAgenciaOrigem += transf.contaBancariaDestino.conta.agencia.digitoAgencia?"-"+transf.contaBancariaDestino.conta.agencia.digitoAgencia:"";
    contaNumeroOrigem = transf.contaBancariaOrigem.conta.numero;
    contaNumeroOrigem += transf.contaBancariaOrigem.conta.digito?"-"+transf.contaBancariaOrigem.conta.digito:"";
    contaAgenciaDestino = transf.contaBancariaOrigem.conta.agencia.numeroAgencia;
    contaAgenciaDestino += transf.contaBancariaOrigem.conta.agencia.digitoAgencia?"-"+transf.contaBancariaOrigem.conta.agencia.digitoAgencia:"";  
    contaNumeroDestino = transf.contaBancariaDestino.conta.numero;
    contaNumeroDestino+= transf.contaBancariaDestino.conta.digito?"-"+transf.contaBancariaDestino.conta.digito:"";
    fonte.inserirLinha([
      contaBancoOrigem: transf.contaBancariaOrigem.conta.banco.nome,
      contaAgenciaOrigem: contaAgenciaOrigem,
      contaNumeroOrigem: contaNumeroOrigem,
      contaDescricaoOrigem: transf.contaBancariaOrigem.descricao,
      contaTipoOrigem: transf.tipoContaOrigem,
      contaBancoDestino: transf.contaBancariaDestino.conta.banco.nome,
      contaAgenciaDestino: contaAgenciaDestino,
      contaNumeroDestino: contaNumeroDestino,
      contaDescricaoDestino: transf.contaBancariaDestino.descricao,
      contaTipoDestino: transf.tipoContaDestino,
      dataTransferencia: transf.baixa.data,
      recursoNumero: utilitarios.formatarCampo(mascaraRecurso,transf.recurso.numero),
      recursoDescricao: transf.recurso.descricao,
      valor: transf.valor,
      especificacao: transf.finalidade,
      listaAssinaturas: listaAssinaturas
    ]);
  }
}
retornar fonte;