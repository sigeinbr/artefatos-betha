//Importar Componente
estruturaCidadES = importar("util_cidades_estruturas");
funcoesCidadES = importar("util_cidades_funcoes");

//Definição dos Parametros
exercicio = parametros.exercicio.valor;
entidade = parametros.entidade.selecionado.valor;
arquivos = parametros.arquivos.selecionados.valor;
ehPrefeitura = Dados.contabilidade.v1.entidades.busca(criterio: "id = $entidade", campos: "codigoNatureza", primeiro:true).codigoNatureza?:0;

//Variáveis
validacao = 0;
unidadeTce = funcoesCidadES.getUnidadeTCE(entidade);
tipoUnidadeGestora = Caracteres.subTexto(unidadeTce, 4, 2);
dados = [:]
percorrer(arquivos){
  dados[[id:item]] = [nome: item]
}

se(unidadeTce == "    "){
  imprimir "  Código TCE não preenchido.";
  validacao += 1;
}senao{
  se(dados[[id:"UGS"]] && tipoUnidadeGestora == '07'){
    Ugs = estruturaCidadES.getXmlUgs(exercicio, entidade, unidadeTce);
    validacao += Ugs;
  }
  se(dados[[id:"PPA"]] && tipoUnidadeGestora == '07'){
    Ppa = estruturaCidadES.getXmlPpa(exercicio, entidade, unidadeTce);
    validacao += Ppa;
  }
  se(dados[[id:"PPAPROG"]] && tipoUnidadeGestora == '07'){
    PpaProg = estruturaCidadES.getXmlPpaProg(exercicio, entidade, unidadeTce);
    validacao += PpaProg;
  }
  se(dados[[id:"LDO"]] && tipoUnidadeGestora == '07'){
    Ldo = estruturaCidadES.getXmlLdo(exercicio, entidade, unidadeTce);
    validacao += Ldo;
  }
  se(dados[[id:"LDOPROG"]] && tipoUnidadeGestora == '07'){
    LdoProg = estruturaCidadES.getXmlLdoProg(exercicio, entidade, unidadeTce);
    validacao += LdoProg;
  }
  se(dados[[id:"LOA"]] && tipoUnidadeGestora == '07'){
    Loa = estruturaCidadES.getXmlLoa(exercicio, entidade, unidadeTce);
    validacao += Loa;
  }
  se(dados[[id:"DADOSLOA"]] && tipoUnidadeGestora != '07'){
    DadosLoa = estruturaCidadES.getXmlDadosLoa(exercicio, entidade, unidadeTce);
    validacao += DadosLoa;
  }
  se(dados[[id:"LOAPROGCONS"]] && tipoUnidadeGestora == '07'){
    LoaProgCons = estruturaCidadES.getXmlLoaProgCons(exercicio, entidade, unidadeTce);
    validacao += LoaProgCons;
  }
  se(dados[[id:"LOAPROG"]] && tipoUnidadeGestora != '07'){
    LoaProg = estruturaCidadES.getXmlLoaProg(exercicio, entidade, unidadeTce);
    validacao += LoaProg;
  }
  se(dados[[id:"ORGAOCONS"]] && tipoUnidadeGestora == '07'){
    OrgaoCons = estruturaCidadES.getXmlOrgaoCons(exercicio, entidade, unidadeTce);
    validacao += OrgaoCons;
  }
  se(dados[[id:"ORGAO"]] && tipoUnidadeGestora != '07'){
    Orgao = estruturaCidadES.getXmlOrgao(exercicio, entidade, unidadeTce);
    validacao += Orgao;
  }
  se(dados[[id:"UORCONS"]] && tipoUnidadeGestora == '07'){
    UorCons = estruturaCidadES.getXmlUorCons(exercicio, entidade, unidadeTce);
    validacao += UorCons;
  }
  se(dados[[id:"UOR"]] && tipoUnidadeGestora != '07'){
    Uor = estruturaCidadES.getXmlUor(exercicio, entidade, unidadeTce);
    validacao += Uor;
  }
  se(dados[[id:"PRATIVOECONS"]] && tipoUnidadeGestora == '07'){
    PrativoECons = estruturaCidadES.getXmlPrativoECons(exercicio, entidade, unidadeTce);
    validacao += PrativoECons;
  }
  se(dados[[id:"PRATIVOE"]] && tipoUnidadeGestora != '07'){
    PrativoE = estruturaCidadES.getXmlPrativoE(exercicio, entidade, unidadeTce);
    validacao += PrativoE;
  }
  se(dados[[id:"CONSREC"]] && tipoUnidadeGestora == '07'){
    ConsRec = estruturaCidadES.getXmlConsRec(exercicio, entidade, unidadeTce);
    validacao += ConsRec;
  }
  se(dados[[id:"RECEITAP"]] && tipoUnidadeGestora != '07'){
    ReceitaP = estruturaCidadES.getXmlReceitaP(exercicio, entidade, unidadeTce);
    validacao += ReceitaP;
  }
  se(dados[[id:"CONSDESP"]] && tipoUnidadeGestora == '07'){
    ConsDesp = estruturaCidadES.getXmlConsDesp(exercicio, entidade, unidadeTce);
    validacao += ConsDesp;
  }
  se(dados[[id:"DESPESAF"]] && tipoUnidadeGestora != '07'){
    DespesaF = estruturaCidadES.getXmlDespesaF(exercicio, entidade, unidadeTce);
    validacao += DespesaF;
  }
  se(dados[[id:"DOCS"]]){
    Docs = estruturaCidadES.getXmlDocs(exercicio, entidade, unidadeTce);
    validacao += Docs;
  }
  
  /*
  se(dados[[id:"PPAATZ"]]){
    PpaAtz = estruturaCidadES.getXmlPpaAtz(exercicio, entidade, unidadeTce);
    validacao += PpaAtz;
  }
  se(dados[[id:"PPAPROGATZ"]]){
    PpaProgAtz = estruturaCidadES.getXmlPpaProgAtz(exercicio, entidade, unidadeTce);
    validacao += PpaProgAtz;
  }
*/
}
se(validacao == 1){
  suspender validacao + " Arquivo apresentou erro, favor verificar o log de execução";
}
se(validacao > 1 ){
  suspender validacao + " Arquivos apresentaram erros, favor verificar o log de execução";
}