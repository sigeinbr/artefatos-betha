// Editado por pedro.correa em 14/05/2025 com base no ticket 50592 - mudar layout para trazer a situação das conciliações de cada tipo de aplicação separadamente

esquema = [
  idConta      : Esquema.inteiro,
  status       : Esquema.caracter,
  contaBanco   : Esquema.caracter,
  entidadeD    : Esquema.caracter,
  tipoAplicacao: Esquema.caracter,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome       : Esquema.caracter,
    cpf        : Esquema.caracter,
    funcao     : Esquema.caracter,
    complemento: Esquema.caracter
  ])),
];

dadosContas  = Dados.contabilidade.v1.contasBancariasEntidades;
fonteConcil  = Dados.contabilidade.v1.conciliacoesBancarias;
dadosMovim  = Dados.tesouraria.v1.movimentacoes.financeiras;
fonteVigencias= Dados.contabilidade.v1.contasBancarias.vigencias;
fonteVigenciasTA = Dados.contabilidade.v1.contasBancarias.vigenciasTipoAplicacao;

fonte            = Dados.dinamico.v2.novo(esquema);
mes              = parametros.mes.selecionado.valor;
ano              = parametros.ano.valor;
entidade         = parametros.entidadeId?.selecionado?.valor?:nulo;
codigoAssinatura = parametros.codigoAssinatura?.selecionado?.valor?:nulo;


dataIni = Datas.data(ano,Numeros.numero(mes),1).formatar('yyyy-MM-dd');
dataFin = (Datas.data(ano,Numeros.numero(mes),1) + 1.mes - 1.dia).formatar('yyyy-MM-dd')


/*LISTA ASSINATURAS*/
listaAssinaturas = [];
se (codigoAssinatura != nulo){
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
}senao{
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}

camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
ordenacaoAssinantes = "assinante.ordem asc";

assinantes = Dados.contabilidade
.v1
.assinatura
.busca(criterio: criteriosAssinantes,
       campos: camposAssinantes,
       ordenacao: ordenacaoAssinantes);

percorrer(assinantes) { a ->
  listaAssinaturas << [
    nome: a.assinante.nome,
    cpf: a.assinante.cpfFormatado,
    funcao: a.assinante.funcao,
    complemento: a.assinante.complemento
  ];
}

datacompara = Datas.data(1800,01,01);

//situacao                       = 'ABERTA';
camposConfig                   = "id, conta.situacao,conta.numero,descricao,conta.banco.nome,conta.agencia.numeroAgencia,conta.agencia.digitoAgencia,conta.digito,conta.dataFechamento, entidade.nome, contaCorrente";
//se (!entidade){criteriosConfig = "conta.situacao = '$situacao'"}
//se (entidade){criteriosConfig  = "conta.situacao = '$situacao' and entidade.id = $entidade"}
se (!entidade){criteriosConfig = ""}
se (entidade){criteriosConfig  = "entidade.id = $entidade"}

dadosContas = dadosContas.busca(campos:camposConfig, criterio:criteriosConfig)

percorrer(dadosContas) { contas ->
  // vendo se a conta está vigente no período escolhido
  criterioVigencias = ""
  se(!entidade){criterioVigencias = "contaBancariaEntidade.id = $contas.id and dataInicial <= $dataFin"}
  se(entidade){criterioVigencias = "entidade.id = $entidade and contaBancariaEntidade.id = $contas.id and dataInicial <= $dataFin"}
  dadosVigencias = fonteVigencias.busca(campos:"id, dataInicial, dataFinal", criterio:criterioVigencias).find{it.dataFinal >= Datas.data(ano,Numeros.numero(mes),1) || it.dataFinal == Datas.data(1800,1,1)}
  
  se(dadosVigencias?:false){
    //coletando campos
    contaBanco      = contas.conta.banco.nome + " " + contas.conta.agencia.numeroAgencia + "-" + contas.conta.agencia.digitoAgencia + " " + contas.conta.numero + "-" + contas.conta.digito + "-" + contas.descricao;
    idConta         = contas.id;
    situacaoConta   = contas.conta.situacao;
    idEntidade      = contas.entidade.id;  	
    numeroConta     = contas.conta.numero;
    descricao       = contas.descricao;
    dtFechament     = contas.conta.dataFechamento
    entidadeD       = contas.entidade.nome;
    
    // procurando todos os tipos de aplicações vigentes para a conta em questão no período escolhido
    criterioVigenciasTA = ""
    se(!entidade){criterioVigenciasTA = "contaBancariaEntidade.id = $contas.id and dataInicial <= $dataFin"}
    se(entidade){criterioVigenciasTA = "entidade.id = $entidade and contaBancariaEntidade.id = $contas.id and dataInicial <= $dataFin"}
    camposVigenciasTA = "id, dataInicial, dataFinal, tipoAplicacao(id, descricao)"
    dadosVigenciasTA = fonteVigenciasTA.busca(campos:camposVigenciasTA, criterio:criterioVigenciasTA).findAll{it.dataFinal >= Datas.data(ano,Numeros.numero(mes),1) || it.dataFinal == Datas.data(1800,1,1)}
    
    // adicionando registro do tipo de aplicação corrente caso a conta for do tipo corrente 
    se(contas.contaCorrente == true){
      dadosVigenciasTA << [
        tipoAplicacao:[
          id:0,
          descricao:"Corrente"
        ]
      ]
    }
    
    imprimir "dadosVigenciasTA: ${JSON.escrever(dadosVigenciasTA)}"
    
    percorrer(dadosVigenciasTA){ ita ->
      camposConcil = "id, entidade.id, exercicio.ano, dataInicial,dataFechamento,tipoAplicacaoExercicio.tipoAplicacao(descricao, id), ";
      camposConcil += "contaBancariaEntidade.id,dataFinal";
      
      se(!entidade){criteriosConcil = "contaBancariaEntidade.id = $idConta and dataInicial >= $dataIni and dataFinal <= $dataFin"}
      se(entidade){criteriosConcil = "entidade.id = $entidade and contaBancariaEntidade.id = $idConta and dataInicial >= $dataIni and dataFinal <= $dataFin"}
      se(ita.tipoAplicacao.id?:false){
        criteriosConcil = "$criteriosConcil and tipoAplicacaoExercicio.tipoAplicacao.id = $ita.tipoAplicacao.id"
      }senao{
        criteriosConcil = "$criteriosConcil and tipoAplicacaoExercicio.tipoAplicacao.id is null"
      }
      
      dadosConcil = fonteConcil.busca(campos:camposConcil, criterio:criteriosConcil).collect{[
        conta: contaBanco,
        tipoAplicacao: it.tipoAplicacaoExercicio.tipoAplicacao.descricao,
        tipoAplicacaoId: it.tipoAplicacaoExercicio.tipoAplicacao.id,
        status: it.dataFechamento==datacompara ? "Conciliação em elaboração" : "Conciliação concluída"
      ]}.unique()
      
      imprimir "criteriosConcil: $criteriosConcil"
      imprimir "dadosConcil: ${JSON.escrever(dadosConcil)}"
      
      // vendo se existem conciliações para uma conta e aplicação específicas
      se(dadosConcil.size() > 0){
        dadosConcil.each{ concil ->
          fonte.inserirLinha([
            idConta         : idConta,
            status          : concil.status,
            contaBanco      : contaBanco,
            entidadeD       : entidadeD,
            tipoAplicacao   : ita.tipoAplicacao.descricao,
            listaAssinaturas: listaAssinaturas
          ]);
        }
      }senao{
        fonte.inserirLinha([
          idConta         : idConta,
          status          : "Conciliação não iniciada",
          contaBanco      : contaBanco,
          entidadeD       : entidadeD,
          tipoAplicacao   : ita.tipoAplicacao.descricao,
          listaAssinaturas: listaAssinaturas
        ]);
      }
    }
  }
}

retornar fonte;