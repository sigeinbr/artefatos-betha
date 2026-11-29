// Importando um componente
utilitarios = importar "utilitarios_contabil_cloud";

//Função que retorna o último dia do mês
def getUltimoDia(data){
  ano = data.substring(0, 4).toInteger()
  mes = data.substring( 5, 7).toInteger()
  
  instance = Calendar.getInstance();
  instance.set(Calendar.YEAR, ano)
  instance.set(Calendar.MONTH, mes-1);
  instance.set(Calendar.DAY_OF_MONTH, instance.getActualMaximum(Calendar.DAY_OF_MONTH));
  
  return instance.getTime().format("yyyy-MM-dd"); 
}

//PARAMETROS
//exercicio = parametros.exercicio.valor;
consolidado = parametros.consolidado?.selecionado?.valor;
entidadesLista = parametros.entidadesLista?.valor?:nulo;

datainicial = parametros.datainicial.valor;
datafinal = parametros.datafinal.valor;
codigoAssinatura = parametros.assinatura?.valor?:nulo;

parametroMesIni = Caracteres.subTexto(""+datainicial,5, 7)
parametroMesFim = Caracteres.subTexto(""+datafinal, 5, 7)


exercicioInicial = Caracteres.esquerda(""+datainicial,4);
exercicioFinal  = Caracteres.esquerda(""+datafinal,4);
mesInicial = Date.parse("yyyy-MM-dd", "$datainicial-01").format('yyyy-MM-dd');
mesFinal = Date.parse("yyyy-MM-dd", "$datafinal-01").format('yyyy-MM-dd');
mesFinal = getUltimoDia(mesFinal);



// pré defininndo as entidades conforme os parâmetros
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

se(consolidado == "N" && entidadesLista != nulo){
  criterioEntidades = "id in ($entidadesLista)"
}senao{
  criterioEntidades = "id > 0 ";  
}

listaEntidade = [];
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}

entidade = "";
entidade = listaEntidade;
entidade = Caracteres.esquerda(""+entidade,500)
entidade = Caracteres.substituir(entidade,"]", "");
entidade = Caracteres.substituir(entidade,"[", "");

/*ASSINATURAS*/
listaAssinaturas = [];
// chama função utilitária que gera a assintura dos relatórios
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: (consolidado == "S" || (consolidado == "N" && entidade == "")) ? contextoExecucao.idEntidade : entidade)

/* FIM DAS ASSINATURAS */

def config = null
tentar{
  config = importar "siope.configuracao.estadual_2022"
} 

objDados =[];
listaInconsistencia = [];

esquema = [
  exercicio: Esquema.caracter,
  mes: Esquema.caracter,
  matricula: Esquema.caracter,
  cpf: Esquema.caracter,
  nome: Esquema.caracter,
  idEmpenho: Esquema.caracter, 
  local: Esquema.caracter,
  descricaoLocal: Esquema.caracter,
  cargaHoraria: Esquema.caracter,
  tipo: Esquema.caracter,
  descricaoTipo: Esquema.caracter,
  categoria: Esquema.caracter,
  descricaoCategoria: Esquema.caracter,
  situacao: Esquema.caracter,
  descricaoSituacao: Esquema.caracter,
  valorSalario: Esquema.numero,
  pago60Fundeb: Esquema.numero,
  pago40Fundeb: Esquema.numero,
  pagoOutros: Esquema.numero,
  pago60FundebDesconto: Esquema.numero,
  pago40FundebDesconto: Esquema.numero,
  pagoOutrosDesconto: Esquema.numero,
  ehValido: Esquema.caracter,
  ehPago: Esquema.caracter,
  subFuncaodescricaoSegmentoAtuacao: Esquema.caracter,
  subFuncaocodigoSegmentoAtuacao: Esquema.numero,
  numeroEmpenho: Esquema.caracter,
  ehInconsistencia: Esquema.numero,
  vlrPagoFolha: Esquema.numero,
  contInconsistencia: Esquema.numero,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ])),
  listaInconsistencia: Esquema.lista(Esquema.objeto([
    exercicio: Esquema.caracter,
    mes: Esquema.caracter,
    idEmpenho: Esquema.caracter,
    numeroEmpenho: Esquema.numero,
    pago60Fundeb: Esquema.numero,
    pago40Fundeb:Esquema.numero,
    pagoOutros: Esquema.numero,
    valorEmpenho: Esquema.numero 
    
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema)
fonteEmpenhos = Dados.contabilidade.v1.empenhos;

def mapaRemuneracao = [:]
def listIdEmpenho = [] 
def listIdFuncionario = []


valorProvisorio = 0

// Identifica os empenhos brutos dos funcionários  $mesInicial $mesFinal
criteriosRemuneracao = "empenho.exercicio.ano = $exercicioInicial  and empenho.estadoCadastro.prontoOuEmConversao = true" + 
  " and empenho.data >= $mesInicial and empenho.data < $mesFinal  and empenho.despesa.funcao.numero = 12 and empenho.entidade.id in ($entidade) "

ordenacaoRemuneracao = "empenho.data"
camposRemuneracao = "empenho(id,data,marcadores,exercicio(ano),despesa(marcadores,subfuncao(numero)),recursoVinculo(recurso(numero,marcadores)))," +
  "id, valor, funcionario(matricula,cpf,nome,id),empenho.numeroCadastro.numero"
movimentacaoRemuneracao = Dados.contabilidade
.v1
.funcionarioEmpenhoContabil
.lista(criterio: criteriosRemuneracao,
       campos: camposRemuneracao,
       ordenacao: ordenacaoRemuneracao);
for(mR in movimentacaoRemuneracao){
  // listIdEmpenho.add(mR.empenho.id)
  listIdFuncionario.add(mR.funcionario.id)
  
  valorSalario = 0.00
  pago60Fundeb = 0.00
  pago40Fundeb = 0.00
  pagoOutros = 0.00
  pago60FundebDesconto = 0.00
  pago40FundebDesconto = 0.00
  pagoOutrosDesconto = 0.00
  matricula = mR.funcionario.matricula
  cpf = mR.funcionario.cpf
  nome = mR.funcionario.nome
  mes = Datas.mes(mR.empenho.data).toString()
  exercicio = mR.empenho.exercicio.ano.toString()
  valorSalario = ""
  local = ""
  descricaoLocal = ""
  cargaHoraria = ""
  tipo = ""
  descricaoTipo = ""
  categoria = ""
  descricaoCategoria = ""
  situacao = ""
  descricaoSituacao = ""
  descricaoSegmentoAtuacao = ""
  ehValido = false
  idEmpenho = mR.empenho.id
  nroEmpenho = mR.empenho.numeroCadastro.numero
  
  

  
  //imprimir valorProvisorio += mR.valor
  
  if (config){
    MARCADOR_EMPENHO =config.congifSiopeEstadual(mR.empenho.recursoVinculo.recurso.numero)
    if (MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() == true ||
        MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao() == true){
      pago60Fundeb = mR.valor
      
    }  else {
      if (MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() == true ||
          MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() == true){
        pago40Fundeb = mR.valor
        
      } else {
        pagoOutros = mR.valor
      }
    }
  }else{
    MARCADOR_EMPENHO = mR.empenho.marcadores?: mR.empenho.recursoVinculo.recurso.marcadores?: mR.empenho.despesa.marcadores?:"";
    if (MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() == true ||
        MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao() == true){
      pago60Fundeb = mR.valor
    }  else {
      if (MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() == true ||
          MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() == true){
        pago40Fundeb = mR.valor
      } else {
        pagoOutros = mR.valor
      }
    }
  } 
  
  ehPago = Dados.contabilidade.v1.pagamentosEmpenhos.busca(criterio: "empenho.id = "+ idEmpenho + " and exercicio.ano >= " + exercicioInicial + " and exercicio.ano <= "+exercicioFinal,
                                                           campos: "id", primeiro:true).id;
  
  if(ehPago){ ehPago = true} else {ehPago = false}
  
  //Segmento Atuação (Coluna Nova 2021)
  marcadorEmpenho = mR.empenho.marcadores
  subfuncao = mR.empenho.despesa.subfuncao.numero
  switch(subfuncao) {
    case 365:
    if (marcadorEmpenho.expressao(~/MDE: Pré-escola/).encontrouPadrao() == true){
      codigoSegmentoAtuacao = 2
      descricaoSegmentoAtuacao = "Pre-escola"
    }else{
      codigoSegmentoAtuacao = 1
      descricaoSegmentoAtuacao = "Creche"
    }
    break
    
    case 361:
    codigoSegmentoAtuacao = 3
    descricaoSegmentoAtuacao = "Fundamental 1"
    break
    
    case 362:
    codigoSegmentoAtuacao = 5
    descricaoSegmentoAtuacao = "Medio"
    break
    
    case 363:
    codigoSegmentoAtuacao = 6
    descricaoSegmentoAtuacao = "Profissional"
    break
    
    default:
      codigoSegmentoAtuacao = 7
    descricaoSegmentoAtuacao: "Administrativo"
    break
  }
  
  
  grupo = [
    exercicio: exercicio,
    mes: mes,
    matricula: matricula,
    cpf: cpf,
    nome: nome,
    idEmpenho: idEmpenho
  ];
  
  if(mapaRemuneracao[grupo]) {
    mapaRemuneracao[grupo] = [
      pago60Fundeb: mapaRemuneracao[grupo].pago60Fundeb + pago60Fundeb,
      pago40Fundeb: mapaRemuneracao[grupo].pago40Fundeb + pago40Fundeb,
      pagoOutros: mapaRemuneracao[grupo].pagoOutros + pagoOutros,
      ehValido:ehValido,
      ehPago: ehPago
    ];
  } else {
    mapaRemuneracao[grupo] = [
      local: local,
      descricaoLocal: descricaoLocal,
      cargaHoraria: cargaHoraria,
      tipo: tipo,
      descricaoTipo: descricaoTipo,
      categoria: categoria,
      descricaoCategoria: descricaoCategoria,
      situacao: situacao,
      descricaoSituacao: descricaoSituacao,
      valorSalario: valorSalario,
      pago60Fundeb: pago60Fundeb,
      pago40Fundeb: pago40Fundeb,
      pagoOutros: pagoOutros,
      pago60FundebDesconto: pago60FundebDesconto,
      pago40FundebDesconto: pago40FundebDesconto,
      pagoOutrosDesconto: pagoOutrosDesconto,
      ehValido: ehValido,
      ehPago: ehPago,
      subFuncaodescricaoSegmentoAtuacao: descricaoSegmentoAtuacao,
      subFuncaocodigoSegmentoAtuacao: codigoSegmentoAtuacao,
      numeroEmpenho: nroEmpenho
    ];
  }

}

if(listIdFuncionario.size() > 0){
  for(pagina in listIdFuncionario.collate(100)){
    ordenacaoDescontos = "id"
    camposDescontos = "retencaoEmpenho(empenho(id, exercicio(ano))), funcionario(matricula, cpf, nome), valor, " +
      "retencaoEmpenho.empenho.despesa.funcao.numero, retencaoEmpenho.empenho.data,retencaoEmpenho.empenho.recursoVinculo.recurso.numero," +
      "retencaoEmpenho.empenho.marcadores,retencaoEmpenho.empenho.numeroCadastro.numero,retencaoEmpenho.empenho.despesa.marcadores,retencaoEmpenho.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado"
    movimentacaoDescontos = Dados.contabilidade
    .v1
    .funcionarioRetencaoContabil
    .lista(campos: camposDescontos,
           ordenacao: ordenacaoDescontos,
           criterio: "funcionario.id in (${pagina.join(',')})");
    for(mD in movimentacaoDescontos){
      pago60FundebDesconto = 0.00
      pago40FundebDesconto = 0.00
      pagoOutrosDesconto = 0.00
      
      // imprimir mesInicial +" - "+mesFinal + "Data fonte: "+mD.retencaoEmpenho.empenho.data.format("yyyy-MM-dd")
      if (mD.retencaoEmpenho.empenho.data.format("yyyy-MM-dd") >= '$mesInicial'  && mD.retencaoEmpenho.empenho.data.format("yyyy-MM-dd") <= '$mesFinal' && mD.retencaoEmpenho.empenho.despesa.funcao.numero == 12 && mD.retencaoEmpenho.retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado != true) {
        
      }
      else {
        
        continue
      }
      exercicio = exercicio.toString()
      mes = Datas.mes(mD.retencaoEmpenho.empenho.data).toString()
      matricula = mD.funcionario.matricula
      cpf = mD.funcionario.cpf
      nome = mD.funcionario.nome
      idEmpenho = mD.retencaoEmpenho.empenho.id
      nroEmpenho = mD.retencaoEmpenho.empenho.numeroCadastro.numero
      
      if (config){
        MARCADOR_EMPENHO =config.congifSiopeEstadual(mD.retencaoEmpenho.empenho.recursoVinculo.recurso.numero)
        if (MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() == true || 
            MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao() == true){
          pago60FundebDesconto = mD.valor
        }  else {
          if (MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() == true || 
              MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() == true){
            pago40FundebDesconto = mD.valor
            
          } else {
            pagoOutrosDesconto = mD.valor
          }
        }
      }else{
        MARCADOR_EMPENHO = mD.retencaoEmpenho.empenho.marcadores ? mD.retencaoEmpenho.empenho.recursoVinculo.recurso.marcadores : mD.retencaoEmpenho.empenho.despesa.marcadores ?:"" 
        if (MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 60%/).encontrouPadrao() == true ||
            MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 70%/).encontrouPadrao() == true){
          pago60FundebDesconto = mD.valor
        }  else {
          if (MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 40%/).encontrouPadrao() == true ||
              MARCADOR_EMPENHO.expressao(~/MDE: FUNDEB 30%/).encontrouPadrao() == true){
            pago40FundebDesconto = mD.valor
          } else {
            pagoOutrosDesconto = mD.valor
          }
        }
      }
      grupo = [
        exercicio: exercicio,
        mes: mes,
        matricula: matricula,
        cpf: cpf,
        nome: nome,
        idEmpenho: idEmpenho
      ];
      
      if(mapaRemuneracao[grupo]) {
        mapaRemuneracao[grupo] << [
          pago60FundebDesconto: mapaRemuneracao[grupo].pago60FundebDesconto + pago60FundebDesconto,
          pago40FundebDesconto: mapaRemuneracao[grupo].pago40FundebDesconto + pago40FundebDesconto,
          pagoOutrosDesconto: mapaRemuneracao[grupo].pagoOutrosDesconto + pagoOutrosDesconto
        ];
      }
      
    }
  }
  
}
 
// // Unifica os empenhos e os descontos
def  mapaFuncionario = [:]

for (mT in mapaRemuneracao){
  //listaEmpenhos = mT.key.idEmpenho
  if (mT.value.ehPago) {
    grupo = [
      exercicio: mT.key.exercicio,
      mes: mT.key.mes,
      matricula: mT.key.matricula,
      cpf: mT.key.cpf,
      nome: mT.key.nome,
    ];
     
    if(mapaFuncionario[grupo]) {
      
      mapaFuncionario[grupo] = [
        pago60Fundeb: mapaFuncionario[grupo].pago60Fundeb + mT.value.pago60Fundeb,
        pago40Fundeb: mapaFuncionario[grupo].pago40Fundeb + mT.value.pago40Fundeb,
        pagoOutros: mapaFuncionario[grupo].pagoOutros + mT.value.pagoOutros,
        pago60FundebDesconto: mapaFuncionario[grupo].pago60FundebDesconto + mT.value.pago60FundebDesconto,
        pago40FundebDesconto: mapaFuncionario[grupo].pago40FundebDesconto + mT.value.pago40FundebDesconto,
        pagoOutrosDesconto: mapaFuncionario[grupo].pagoOutrosDesconto + mT.value.pagoOutrosDesconto,
        ehValido:mT.value.ehValido,
        idEmpenho:mT.key.idEmpenho,
        listaEmpenhos: mapaFuncionario[grupo].listaEmpenhos +", "+mT.value.numeroEmpenho
      ];
    } else {
      mapaFuncionario[grupo] = [
        pago60Fundeb: mT.value.pago60Fundeb,
        pago40Fundeb: mT.value.pago40Fundeb,
        pagoOutros: mT.value.pagoOutros,
        pago60FundebDesconto: mT.value.pago60FundebDesconto,
        pago40FundebDesconto: mT.value.pago40FundebDesconto,
        pagoOutrosDesconto: mT.value.pagoOutrosDesconto,
        ehValido:mT.value.ehValido,
        idEmpenho:mT.key.idEmpenho,
        listaEmpenhos : mT.value.numeroEmpenho
      ];
      
    }
    listaEmpenhos = mapaFuncionario[grupo].listaEmpenhos
   
    
  } else {
    g = [tipo: "AVISO", erro: "O empenho número ${mT.value.numeroEmpenho}, vinculado ao funcionário ${mT.key.nome}(${mT.key.cpf}), ou não possui pagamento ou foi retido em sua totalidade no mês "+ mT.key.mes, nome:"", id:"" ];
    // g = [erro: "Não serão gerados os dados dos funcionários de empenhos em aberto do mês "+ mT.key.mes, nome:mT.key.nome, id:mT.key.cpf ];
    mapaErroFuncionarios[g] = [];
    continue
  } 
  
} 


// Adicionando os dados complementares dos funcionarios
for (i in parametroMesIni..parametroMesFim){
  
  ehFuncionarioFolhaSiope2021 = Dados.contabilidade.v1.funcionarioFolhaSiope2021.busca(campos: "cpf", parametros: ["exercicio": exercicioInicial,"mes": i], primeiro: true).cpf?:null;
  
  // @CON-53778: ADICIONA CONDICAO PARA FONTE DE 2021
  if(ehFuncionarioFolhaSiope2021){
    
    fonteFuncionario = Dados.contabilidade.v1.funcionarioFolhaSiope2021;
    
    camposFuncionario  = "cpf, nome, matricula, exercicioReferencia, mesReferencia, cnpjEntidadeOrigem, nomeEntidadeOrigem, valor, cargaHorariaSemanal, tipoCategoria, "
    camposFuncionario += "descricaoTipoCategoria, codigoSituacaoProfissional, descricaoSituacaoProfissional, codigoCategoriaProfissional, descricaoCategoriaProfissional, "
    camposFuncionario += "codigoLocalExercicio, descricaoLocalExercicio, codigoSegmentoAtuacao, descricaoSegmentoAtuacao, professorNivelMedioSuperior, trabalhadorEducacaoDiplomaPedagogia, "
    camposFuncionario += "trabalhadorEducacaoDiplomaCursoTecnico, profissionalNotorioSaberEnsino, graduadoComplementacaoPedagogica, prestacaoServicoPsicologia, prestacaoServicoServicoSocial"
    
  }else{
    
    fonteFuncionario = Dados.contabilidade.v1.funcionarioFolhaSiope;
    
    camposFuncionario  = "cpf, nome, matricula, exercicioReferencia, mesReferencia, cnpjEntidadeOrigem, nomeEntidadeOrigem, valor, cargaHorariaSemanal, tipoCategoria, "
    camposFuncionario += "descricaoTipoCategoria, codigoSituacaoProfissional, descricaoSituacaoProfissional, codigoCategoriaProfissional, descricaoCategoriaProfissional, "
    camposFuncionario += "codigoLocalExercicio, descricaoLocalExercicio, codigoSegmentoAtuacao, descricaoSegmentoAtuacao"
    
  }
  
  
  movimentacaoFuncionario = fonteFuncionario.busca(campos: camposFuncionario,
                                                   parametros:["exercicio":exercicioInicial,"mes":i]);

  if (movimentacaoFuncionario.size() > 0) {
    
    for(mF in movimentacaoFuncionario){
      exercicio = exercicio.toString()
      mes = mF.mesReferencia.toString()
      matricula = mF.matricula?:""
      cpf = mF.cpf?:""
      nome = mF.nome?:""
      local = mF.codigoLocalExercicio?:""
      descricaoLocal = mF.descricaoLocalExercicio?:""
      cargaHoraria = mF.cargaHorariaSemanal?:""
      tipo = mF.tipoCategoria?:""
      descricaoTipo = mF.descricaoTipoCategoria?:""
      categoria = mF.codigoCategoriaProfissional?:""
      descricaoCategoria = mF.descricaoCategoriaProfissional?:""
      situacao = mF.codigoSituacaoProfissional?:""
      descricaoSituacao = mF.descricaoSituacaoProfissional?:""
      valorSalario = Numeros.numero(mF.valor)?:0.00
      ehValido = true
      codigoSegmentoAtuacao = mF.codigoSegmentoAtuacao?:""
      descricaoSegmentoAtuacao = mF.descricaoSegmentoAtuacao?:""
      qp70outros = "N"
      qp30outros = "N"
      if(ehFuncionarioFolhaSiope2021) {
        qp1 = (mF?.professorNivelMedioSuperior == "true" ? "S" : "N");
        qp2 = (mF?.trabalhadorEducacaoDiplomaPedagogia == "true" ? "S" : "N");
        qp3 = (mF?.trabalhadorEducacaoDiplomaCursoTecnico == "true" ? "S" : "N");
        qp4 = (mF?.profissionalNotorioSaberEnsino == "true" ? "S" : "N");
        qp5 = (mF?.graduadoComplementacaoPedagogica == "true" ? "S" : "N");
        qp70outros = "N";
        qp6 = (mF?.prestacaoServicoPsicologia == "true" ? "S" : "N");
        qp7 = (mF?.prestacaoServicoServicoSocial == "true" ? "S" : "N");
        qp30outros = "N";
        
      }
      /*
if((exercicio == 2021 && mes == '12') || exercicio > 2021){
if(qp1 == "N" && qp2 == "N" && qp3 == "N" && qp4 == "N" && qp5 == "N"){
qp70outros = "S";
}

if(qp6 == "N" && qp7 == "N"){
qp30outros = "S";
}
}*/
      
      grupo = [
        exercicio: exercicio,
        mes: mes,
        matricula: matricula,
        cpf: cpf,
        nome: nome
      ];
      
      if(mapaFuncionario[grupo]){
        mapaFuncionario[grupo] << [matricula: matricula,
                                   local: local,
                                   descricaoLocal: descricaoLocal,
                                   cargaHoraria: cargaHoraria,
                                   tipo: tipo,
                                   descricaoTipo: descricaoTipo,
                                   categoria: categoria,
                                   descricaoCategoria: descricaoCategoria,
                                   situacao: situacao,
                                   descricaoSituacao: descricaoSituacao,
                                   valorSalario: valorSalario,
                                   ehValido: ehValido,
                                   descricaoSegmentoAtuacao: descricaoSegmentoAtuacao,
                                   codigoSegmentoAtuacao: codigoSegmentoAtuacao,
                                   qp1: qp1,
                                   qp2: qp2,
                                   qp3: qp3,
                                   qp4: qp4,
                                   qp5: qp5,
                                   qp70outros: qp70outros,
                                   qp6: qp6,
                                   qp7: qp7,
                                   qp30outros: qp30outros
                                  ]
      } else {  
        newGrupo = [
          exercicio: exercicio,
          mes: mes,
          matricula: grupo.matricula.subTexto(1,grupo.matricula.tamanho()),
          cpf: cpf,
          nome: nome
        ];
        if(mapaFuncionario[newGrupo]){
          mapaFuncionario[newGrupo] << [
            matricula: matricula,
            local: local,
            descricaoLocal: descricaoLocal,
            cargaHoraria: cargaHoraria,
            tipo: tipo,
            descricaoTipo: descricaoTipo,
            categoria: categoria,
            descricaoCategoria:descricaoCategoria,
            situacao:situacao,
            descricaoSituacao: descricaoSituacao,
            valorSalario: valorSalario,
            ehValido: ehValido,
            descricaoSegmentoAtuacao: descricaoSegmentoAtuacao,
            codigoSegmentoAtuacao: codigoSegmentoAtuacao,
            qp1: qp1,
            qp2: qp2,
            qp3: qp3,
            qp4: qp4,
            qp5: qp5,
            qp70outros: qp70outros,
            qp6: qp6,
            qp7: qp7,
            qp30outros: qp30outros
          ]
        }else{
          g = [tipo: "AVISO", erro: "No mês ${mes} o funcionário ${nome}(${cpf}) não possuiu empenhos vinculados a ele, ou possui empenhos que foram retidos totalmente, ou seus dados foram enviados com divergência nas informações complementares da folha. $grupo", nome:"", id:"" ];
          // g = [erro: "No mês $i não existem dados registrados na tabela de informações complementares do funcionário:", nome:nome, id:cpf ];
          //mapaErroFuncionarios[g] = [];
        }
      } 
    }
    
  } else {
    g = [tipo: "ERRO", erro: "No mês $i não existem dados registrados na tabela de informações complementares de nenhum funcionário", nome: "", id: ""];
    //mapaErroFuncionarios[g] = [];
  }

}


if (Numeros.inteiro(parametroMesIni) == Numeros.inteiro(parametroMesFim)){
  if(contextoExecucao.idDatabase == 79){
    mapaRemuneracaoPrimeiroMes = mapaFuncionario.findAll{ it -> it.key.mes == Numeros.inteiro(parametroMesIni).toString() && it.value.ehValido == true && (it.value.pago60Fundeb != 0.00 || it.value.pago40Fundeb != 0.00 || it.value.pagoOutros != 0.00) }
  }else{
    mapaRemuneracaoPrimeiroMes = mapaFuncionario.findAll{ it -> it.key.mes == Numeros.inteiro(parametroMesIni).toString() && it.value.ehValido == true && (it.value.pago60Fundeb != 0.00 || it.value.pago40Fundeb != 0.00) }
  }

  

  //imprimir mapaRemuneracaoPrimeiroMes
  valorEmpenho = 0
  mapaInconsistencia = [:]
  mapaRemuneracaoPrimeiroMes.each{ k, v ->
    
    descricaoSegmentoAtuacao = v.descricaoSegmentoAtuacao.size() > 0 ? v.descricaoSegmentoAtuacao : v.subFuncaodescricaoSegmentoAtuacao;
    codigoSegmentoAtuacao    = v.codigoSegmentoAtuacao.size() > 0 ? String.format("%02d", v.codigoSegmentoAtuacao.toInteger()) : v.subFuncaocodigoSegmentoAtuacao;
    total = ((v.pago60Fundeb) + (v.pago40Fundeb) + (v.pagoOutros))
    idEmpenho = v.idEmpenho

    filtroFuncionarioEmpenhoContabil = "empenho.id in ($listaEmpenhos) and funcionario.matricula = $k.matricula"
    fonteFuncionarioEmpenhoContabil = Dados.contabilidade.v1.funcionarioEmpenhoContabil;
    dadosFuncionarioEmpenhoContabil = fonteFuncionarioEmpenhoContabil.lista(criterio: filtroFuncionarioEmpenhoContabil,campos: "valor, empenho(numero,entidade(id))")
    empenhoNumero = ""
    percorrer (dadosFuncionarioEmpenhoContabil) { itemFuncionarioEmpenhoContabil ->
     imprimir 
      se(empenhoNumero == ""){
        empenhoNumero = itemFuncionarioEmpenhoContabil.empenho.numero 
      }senao{
       	  empenhoNumero += ", "+itemFuncionarioEmpenhoContabil.empenho.numero
      }
      //imprimir itemFuncionarioEmpenhoContabil.empenho.numero+" "+idEmpenho
      
     /* filtroEmpenhos = "entidade.id = $itemFuncionarioEmpenhoContabil.empenho.entidade.id and numero = $nroEmpenho and exercicio.ano = $k.exercicio"
      
      dadosEmpenhos = fonteEmpenhos.busca(criterio: filtroEmpenhos,campos: "valor")
      
      percorrer (dadosEmpenhos) { itemEmpenhos ->
        valorEmpenho <<[
          numero: nroEmpenho,
          valor:itemEmpenhos.valor]
      }*/ 
    }

    objDados << [
      exercicio: k.exercicio,
      mes: k.mes,
      matricula: k.matricula,
      cpf: k.cpf,
      nome: k.nome,
      idEmpenho: v.idEmpenho, 
      local: v.local.trim(),
      descricaoLocal: v.descricaoLocal,
      cargaHoraria: v.cargaHoraria,
      tipo: v.tipo,
      descricaoTipo: v.descricaoTipo,
      categoria: v.categoria,
      descricaoCategoria: v.descricaoCategoria,
      situacao: v.situacao,
      descricaoSituacao: v.descricaoSituacao ,
      valorSalario: v.valorSalario,
      pago60Fundeb: v.pago60Fundeb,
      pago40Fundeb: v.pago40Fundeb,
      pagoOutros: v.pagoOutros,
      pago60FundebDesconto: pago60FundebDesconto,
      pago40FundebDesconto: pago40FundebDesconto,
      pagoOutrosDesconto: pagoOutrosDesconto,
      ehValido: ehValido,
      ehPago: ehPago,
      subFuncaodescricaoSegmentoAtuacao: descricaoSegmentoAtuacao,
      subFuncaocodigoSegmentoAtuacao: codigoSegmentoAtuacao,
      numeroEmpenho: v.listaEmpenhos,
      ehInconsistencia: 0,
      vlrPagoFolha: total,
      contInconsistencia: 0,
      listaAssinaturas: listaAssinaturas,
      listaInconsistencia: '' //[mapaRemuneracao[grupo]]    
    ]; 
    
   // imprimir v.pago60Fundeb
   
    /*
    grupo = [
      exercicio: k.exercicio,
      mes: k.mes,
      idEmpenho: 
        v.idEmpenho
    ];
    
    //imprimir valorEmpenho
    if(mapaInconsistencia[grupo]) {
      mapaInconsistencia[grupo].put("pago60Fundeb",mapaInconsistencia[grupo].pago60Fundeb + pago60Fundeb)
      mapaInconsistencia[grupo].put("pago40Fundeb",mapaInconsistencia[grupo].pago40Fundeb + pago40Fundeb)
      mapaInconsistencia[grupo].put("pagoOutros",mapaInconsistencia[grupo].pagoOutros + pagoOutros)
      // mapaInconsistencia[grupo].put("valorEmpenho",mapaInconsistencia[grupo].valorEmpenho + valorEmpenho)
      
      
      
    } else {
      mapaInconsistencia[grupo] = [
        exercicio: k.exercicio,
        mes: k.mes,
        idEmpenho: v.idEmpenho,
        pago60Fundeb: v.pago60Fundeb,
        pago40Fundeb: v.pago40Fundeb,
        pagoOutros: v.pagoOutros,
        numeroEmpenho: nroEmpenho,
        valorEmpenho: valorEmpenho
      ];
    }*/
    
  }    
} else {
  for (i in parametroMesIni..parametroMesFim){
    if(contextoExecucao.idDatabase == 79){
      mapaRemuneracaoPrimeiroMes = mapaFuncionario.findAll{ it -> it.key.mes == i.toString() && it.value.ehValido == true && (it.value.pago60Fundeb != 0.00 || it.value.pago40Fundeb != 0.00 || it.value.pagoOutros != 0.00) }
    }else{
      mapaRemuneracaoPrimeiroMes = mapaFuncionario.findAll{ it -> it.key.mes == i.toString() && it.value.ehValido == true && (it.value.pago60Fundeb != 0.00 || it.value.pago40Fundeb != 0.00) }
    }
    fonteFuncionarioEmpenhoContabil = Dados.contabilidade.v1.funcionarioEmpenhoContabil;
    
    valorEmpenho = 0
    mapaInconsistencia = [:]
    
  mapaRemuneracaoPrimeiroMes.each{ k, v ->
    
    descricaoSegmentoAtuacao = v.descricaoSegmentoAtuacao.size() > 0 ? v.descricaoSegmentoAtuacao : v.subFuncaodescricaoSegmentoAtuacao;
    codigoSegmentoAtuacao    = v.codigoSegmentoAtuacao.size() > 0 ? String.format("%02d", v.codigoSegmentoAtuacao.toInteger()) : v.subFuncaocodigoSegmentoAtuacao;
    total = ((v.pago60Fundeb) + (v.pago40Fundeb) + (v.pagoOutros))
    idEmpenho = v.idEmpenho

    filtroFuncionarioEmpenhoContabil = "empenho.id in ($listaEmpenhos) and funcionario.matricula = $k.matricula"
    fonteFuncionarioEmpenhoContabil = Dados.contabilidade.v1.funcionarioEmpenhoContabil;
    dadosFuncionarioEmpenhoContabil = fonteFuncionarioEmpenhoContabil.lista(criterio: filtroFuncionarioEmpenhoContabil,campos: "valor, empenho(numero,entidade(id))")
    empenhoNumero = ""
    percorrer (dadosFuncionarioEmpenhoContabil) { itemFuncionarioEmpenhoContabil ->
     imprimir 
      se(empenhoNumero == ""){
        empenhoNumero = itemFuncionarioEmpenhoContabil.empenho.numero 
      }senao{
       	  empenhoNumero += ", "+itemFuncionarioEmpenhoContabil.empenho.numero
      }
      //imprimir itemFuncionarioEmpenhoContabil.empenho.numero+" "+idEmpenho
      
     /* filtroEmpenhos = "entidade.id = $itemFuncionarioEmpenhoContabil.empenho.entidade.id and numero = $nroEmpenho and exercicio.ano = $k.exercicio"
      
      dadosEmpenhos = fonteEmpenhos.busca(criterio: filtroEmpenhos,campos: "valor")
      
      percorrer (dadosEmpenhos) { itemEmpenhos ->
        valorEmpenho <<[
          numero: nroEmpenho,
          valor:itemEmpenhos.valor]
      }*/ 
    }

    objDados << [
      exercicio: k.exercicio,
      mes: k.mes,
      matricula: k.matricula,
      cpf: k.cpf,
      nome: k.nome,
      idEmpenho: v.idEmpenho, 
      local: v.local.trim(),
      descricaoLocal: v.descricaoLocal,
      cargaHoraria: v.cargaHoraria,
      tipo: v.tipo,
      descricaoTipo: v.descricaoTipo,
      categoria: v.categoria,
      descricaoCategoria: v.descricaoCategoria,
      situacao: v.situacao,
      descricaoSituacao: v.descricaoSituacao ,
      valorSalario: v.valorSalario,
      pago60Fundeb: v.pago60Fundeb,
      pago40Fundeb: v.pago40Fundeb,
      pagoOutros: v.pagoOutros,
      pago60FundebDesconto: pago60FundebDesconto,
      pago40FundebDesconto: pago40FundebDesconto,
      pagoOutrosDesconto: pagoOutrosDesconto,
      ehValido: ehValido,
      ehPago: ehPago,
      subFuncaodescricaoSegmentoAtuacao: descricaoSegmentoAtuacao,
      subFuncaocodigoSegmentoAtuacao: codigoSegmentoAtuacao,
      numeroEmpenho: v.listaEmpenhos,
      ehInconsistencia: 0,
      vlrPagoFolha: total,
      contInconsistencia: 0,
      listaAssinaturas: listaAssinaturas,
      listaInconsistencia: '' //[mapaRemuneracao[grupo]]    
    ]; 
    
   // imprimir v.pago60Fundeb
   
    /*
    grupo = [
      exercicio: k.exercicio,
      mes: k.mes,
      idEmpenho: 
        v.idEmpenho
    ];
    
    //imprimir valorEmpenho
    if(mapaInconsistencia[grupo]) {
      mapaInconsistencia[grupo].put("pago60Fundeb",mapaInconsistencia[grupo].pago60Fundeb + pago60Fundeb)
      mapaInconsistencia[grupo].put("pago40Fundeb",mapaInconsistencia[grupo].pago40Fundeb + pago40Fundeb)
      mapaInconsistencia[grupo].put("pagoOutros",mapaInconsistencia[grupo].pagoOutros + pagoOutros)
      // mapaInconsistencia[grupo].put("valorEmpenho",mapaInconsistencia[grupo].valorEmpenho + valorEmpenho)
      
      
      
    } else {
      mapaInconsistencia[grupo] = [
        exercicio: k.exercicio,
        mes: k.mes,
        idEmpenho: v.idEmpenho,
        pago60Fundeb: v.pago60Fundeb,
        pago40Fundeb: v.pago40Fundeb,
        pagoOutros: v.pagoOutros,
        numeroEmpenho: nroEmpenho,
        valorEmpenho: valorEmpenho
      ];
    }*/
    
  }    
  }
}


listaAuxiliar = []
/*mapaInconsistencia.each{chave,valor ->
  se (valor.valorEmpenho != (valor.pago60Fundeb + valor.pago40Fundeb +valor.pagoOutros)){
    listaAuxiliar << valor  
  }
}*/
//imprimir mapaInconsistencia
imprimir objDados
percorrer (objDados){
  
  fonte.inserirLinha(
    exercicio: item.exercicio,
    mes: item.mes,
    matricula: item.matricula,
    cpf: item.cpf,
    nome: item.nome,
    idEmpenho: idEmpenho, 
    local: item.local,
    descricaoLocal: item.descricaoLocal,
    cargaHoraria: item.cargaHoraria,
    tipo: item.tipo,
    descricaoTipo: item.descricaoTipo,
    categoria: item.categoria,
    descricaoCategoria: item.descricaoCategoria,
    situacao: item.situacao,
    descricaoSituacao: item.descricaoSituacao ,
    valorSalario: item.valorSalario,
    pago60Fundeb: item.pago60Fundeb,
    pago40Fundeb: item.pago40Fundeb,
    pagoOutros: item.pagoOutros,
    pago60FundebDesconto: item.pago60FundebDesconto,
    pago40FundebDesconto: item.pago40FundebDesconto,
    pagoOutrosDesconto: item.pagoOutrosDesconto,
    ehValido: item.ehValido,
    ehPago: item.ehPago,
    subFuncaodescricaoSegmentoAtuacao: item.subFuncaodescricaoSegmentoAtuacao,
    subFuncaocodigoSegmentoAtuacao: item.subFuncaocodigoSegmentoAtuacao,
    numeroEmpenho: item.numeroEmpenho,
    ehInconsistencia: item.ehInconsistencia,
    vlrPagoFolha: item.vlrPagoFolha,
    contInconsistencia: item.contInconsistencia,
    listaAssinaturas: item.listaAssinaturas,
    listaInconsistencia: listaAuxiliar   
     
  )
  
}


retornar fonte