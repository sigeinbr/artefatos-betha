// array de assinturas
listaAssinaturas = [];
// funcao para criação da assintura
geraAssinatura = { codigoAssinatura ->
    listaAssinaturas = []
    // verifica se temos assintura no parâmetro
    if (codigoAssinatura != null){
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
    }else{
        criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
    }
    //  imprimir "criteriosAssinantes : " + criteriosAssinantes
    // acessa fonte de assintura
    camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
    ordenacaoAssinantes = "assinante.ordem asc";

    fonteAssinantes = Dados.contabilidade.v1.assinatura

    dadosAssinantes = fonteAssinantes.busca(campos: camposAssinantes,
                                            criterio: criteriosAssinantes,
                                            ordenacao: ordenacaoAssinantes );

    for(a in dadosAssinantes){
        listaAssinaturas << [ nome: a.assinante.nome,
                              cpf: a.assinante.cpfFormatado,
                              funcao: a.assinante.funcao,
                              complemento: a.assinante.complemento ];
    }
    //  imprimir "listaAssinaturas 1 : " + listaAssinaturas
    return listaAssinaturas
}

// Gera a definição da fonte de dados dinâmica
esquema = [ idQuebra: Esquema.inteiro,
            finalidade: Esquema.caracter,
            entidadeId: Esquema.caracter,
            entidadeNome: Esquema.caracter,
            situacao: Esquema.caracter,
            bancoDestino: Esquema.caracter,
            agenciaDestino: Esquema.caracter,
            data: Esquema.data,
            agenciaDigitoDestino: Esquema.caracter,
            contaIdDestino: Esquema.caracter,
            contaDestino: Esquema.caracter,
            contaDigitoDestino: Esquema.caracter,
            contaNomeDestino: Esquema.caracter,
            valor: Esquema.numero,
            bancoOrigem: Esquema.caracter,
            agenciaOrigem: Esquema.caracter,
            agenciaDigitoOrigem: Esquema.caracter,
            contaIdOrigem: Esquema.caracter, 
            contaOrigem: Esquema.caracter,
            contaDigitoOrigem: Esquema.caracter,
            contaNomeOrigem: Esquema.caracter,
            recursoNumero: Esquema.caracter,
            recursoDescricao: Esquema.caracter,
            recursoId: Esquema.caracter,
            recursoTipo: Esquema.caracter,
            listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ]) ];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
p_exercicio    = parametros.p_exercicio.valor;
p_consolidado  = parametros.p_consolidado.selecionado.valor;
p_entidadeId   = parametros.p_entidadeId.valor?:nulo;
p_data_inicial = parametros.p_data_inicial?.valor?:nulo;
p_data_final   = parametros.p_data_final?.valor?:nulo;
p_recurso      = parametros.p_recurso.valor?:nulo;
p_conta        = parametros.p_conta?.selecionados?.valor?:nulo;

codigoAssinatura = parametros.assinatura?.valor?:null;

p_data_inicial = Datas.formatar(p_data_inicial,'yyyy-MM-dd')
p_data_final = Datas.formatar(p_data_final,'yyyy-MM-dd')


if(p_conta){
  p_conta = (""+p_conta).substituir("[","").substituir("]","");
 }

listaAssinaturas = geraAssinatura(codigoAssinatura)  // chama função que gera a assintura dos relatórios

/*variaveis*/
valor = 0;
mapaDados = [:];


/*FONTE DAS ARRECADACOES*/
fonteRecursoReceitas = Dados.contabilidade.v1.transferencias

/*RECURSOS DAS RECEITAS */
camposRecursoReceitas =  "data, valor, finalidade, dataVencimento, situacao, tipoContaOrigem, tipoContaDestino,id,"
camposRecursoReceitas += "baixa(data, numeroDocumento, transacaoFinanceiraExercicio(transacaoFinanceira(descricao, tipo))),"
camposRecursoReceitas += "contaBancariaDestino(id,descricao, conta(id,numero, digito, agencia(numeroAgencia, digitoAgencia,nome), banco(numeroBanco, sigla,nome))),"
camposRecursoReceitas += "contaBancariaOrigem(id,descricao, conta(id,numero, digito, agencia(numeroAgencia, digitoAgencia, banco(numeroBanco, sigla,nome)))),"
camposRecursoReceitas += "recurso(tipo, numero, descricao), exercicio(ano), entidade(id, nome),contaBancariaOrigem.conta.agencia.banco.numeroBanco"

criteriosRecursosReceitas = "exercicio.ano = $p_exercicio and data >= $p_data_inicial and data <= $p_data_final";

if(p_entidadeId != nulo){
  criteriosRecursosReceitas += " and entidade.id in ($p_entidadeId)";
}

if(p_recurso != nulo){
  criteriosRecursosReceitas += " and recurso.id in ($p_recurso)";
}

if(p_conta != nulo){
  criteriosRecursosReceitas += " and (contaBancariaDestino.id in ($p_conta) or contaBancariaOrigem.id in ($p_conta))";
}

//imprimir "criteriosRecursosReceitas: $criteriosRecursosReceitas"
 
dadosRecursoReceitas = fonteRecursoReceitas.busca(campos: camposRecursoReceitas,
                                                  criterio: criteriosRecursosReceitas,
                                                  ordenacao: "data asc, contaBancariaDestino.id asc");

percorrer(dadosRecursoReceitas){ itemTransferencias ->

    		    bancoDNome      = itemTransferencias.contaBancariaDestino.conta.banco.nome;
                contaDId         = itemTransferencias.contaBancariaDestino.id;
                bancoD           = itemTransferencias.contaBancariaDestino.conta.banco.numeroBanco;
                agenciaD         = itemTransferencias.contaBancariaDestino.conta.agencia.numeroAgencia;
                agenciaDDigito   = itemTransferencias.contaBancariaDestino.conta.agencia.digitoAgencia;
      			agenciaDNome	 = itemTransferencias.contaBancariaDestino.conta.agencia.nome;
                contaD           = itemTransferencias.contaBancariaDestino.conta.numero;
                contaDDigito     = itemTransferencias.contaBancariaDestino.conta.digito;
      			contaDNome		 = itemTransferencias.contaBancariaDestino.descricao;
                contaONome       = itemTransferencias.contaBancariaOrigem.descricao;
                contaOId         = itemTransferencias.contaBancariaOrigem.id;
                bancoO           = itemTransferencias.contaBancariaOrigem?.conta?.banco?.numeroBanco?:itemTransferencias.contaBancariaOrigem.conta.agencia.banco.numeroBanco;
                agenciaO         = itemTransferencias.contaBancariaOrigem.conta.agencia.numeroAgencia;
                agenciaODigito   = itemTransferencias.contaBancariaOrigem.conta.agencia.digitoAgencia;
                contaO           = itemTransferencias.contaBancariaOrigem.conta.numero;
                contaODigito     = itemTransferencias.contaBancariaOrigem.conta.digito;
                nomeEntidade    = itemTransferencias.entidade.nome;
                idEntidade		= itemTransferencias.entidade.id;
                recursoId       = itemTransferencias.recurso.id;
                recursoDes        = itemTransferencias.recurso.descricao;
      			data			= itemTransferencias.data;
      			recursoTipo		= itemTransferencias.recurso.tipo;
                valor			= itemTransferencias.valor;
      			finalidade		= itemTransferencias.finalidade;
      			situacao		= itemTransferencias.situacao;
  				recursoNumero   = itemTransferencias.recurso.numero;
  				idTransferencia	= itemTransferencias.id;
  
  
  		chave = [id: idTransferencia,
                idEntidade: idEntidade]
  
  if(mapaDados[chave]){
    mapaDados[chave] = [ valor: valor ];
  }else{
    mapaDados[chave] = [ 
      valor: valor,
      data: data,
      finalidade: finalidade,
      situacao: situacao,
      bancoDestino: bancoD,
      agenciaDestino: agenciaD,
      agenciaDigitoDestino: agenciaDDigito,
      contaIdDestino: contaDId,
      contaDestino: contaD,
      contaDigitoDestino: contaDDigito,
      contaNomeDestino: contaDNome,
      bancoOrigem: bancoO,
      agenciaOrigem: agenciaO,
      agenciaDigitoOrigem: agenciaODigito,
      contaIdOrigem: contaOId,
      contaOrigem: contaO,
      contaDigitoOrigem: contaODigito,
      contaNomeOrigem: contaONome,
      entidadeId: idEntidade,
      entidadeNome: nomeEntidade,
      recursoNumero: recursoNumero,
      recursoDescricao: recursoDes,
      recursoId: recursoId,
      recursoTipo: recursoTipo,
      id: idTransferencia,
      listaAssinaturas: listaAssinaturas ]
  }
}
// FIM DO INSERIR DADOS NO MAPA DA RECEITA


  mapaDados.each{ chave, valor ->
      
        fonte.inserirLinha([ idQuebra: chave.id,
                             data: valor.data,
                             entidadeId: chave.entidadeId,
                             entidadeNome: valor.entidadeNome,
                             recursoNumero: valor.recursoNumero,
                             recursoDescricao: valor.recursoDescricao,
                             recursoId: valor.recursoId,
                             recursoTipo: valor.recursoTipo,
                             finalidade: valor.finalidade,
                             situacao: valor.situacao,
                             bancoDestino: valor.bancoDestino,
                             agenciaDestino: valor.agenciaDestino,
                             valor: valor.valor,
                             agenciaDigitoDestino: valor.agenciaDigitoDestino,
                             contaIdDestino: valor.contaIdDestino,
                             contaDestino: valor.contaDestino,
                             contaDigitoDestino: valor.contaDigitoDestino,
                             contaNomeDestino: valor.contaNomeDestino,
                             bancoOrigem: valor.bancoOrigem,
                             agenciaOrigem: valor.agenciaOrigem,
                            agenciaDigitoOrigem: valor.agenciaDigitoOrigem,
                            contaIdOrigem: valor.contaIdOrigem,
                            contaOrigem: valor.contaOrigem,
                            contaDigitoOrigem: valor.contaDigitoOrigem,
                            contaNomeOrigem: valor.contaNomeOrigem,
                             listaAssinaturas: listaAssinaturas ]);

  }
retornar fonte;
