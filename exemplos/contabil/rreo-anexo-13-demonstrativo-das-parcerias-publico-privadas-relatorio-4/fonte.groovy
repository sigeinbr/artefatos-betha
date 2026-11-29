/*DEFINIÇÃO DA FONTE DE DADOS DINÂMICA*/
esquema = [
    nomeAssinante1 : Esquema.caracter,
  cpfAssinante1 : Esquema.caracter,
  funcaoAssinante1 : Esquema.caracter,
  complementoAssinante1 : Esquema.caracter,
  nomeAssinante2 : Esquema.caracter,
  cpfAssinante2 : Esquema.caracter,
  funcaoAssinante2 : Esquema.caracter,
  complementoAssinante2 : Esquema.caracter,
  nomeAssinante3 : Esquema.caracter,
  cpfAssinante3 : Esquema.caracter,
  funcaoAssinante3 : Esquema.caracter,
  complementoAssinante3 : Esquema.caracter,
  nomeAssinante4 : Esquema.caracter,
  cpfAssinante4 : Esquema.caracter,
  funcaoAssinante4 : Esquema.caracter,
  complementoAssinante4 : Esquema.caracter,
  nomeAssinante5 : Esquema.caracter,
  cpfAssinante5 :Esquema.caracter,
  funcaoAssinante5 : Esquema.caracter,
  complementoAssinante5 : Esquema.caracter,
  exercicio : Esquema.caracter,
  periodo : Esquema.caracter,
  numeroperiodo : Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
codigoAssinatura = parametros.assinatura.selecionado?.valor?:"";
exercicio = parametros.exercicio.valor;
periodo = parametros.periodo.selecionado.valor;
numeroperiodo = parametros.numeroperiodo.valor;
//suspender "$periodo"

/*Variaveis*/
nomeAssinante1 = "";
cpfAssinante1 = "";
funcaoAssinante1 = "";
complementoAssinante1 ="";
nomeAssinante2 ="";
cpfAssinante2 ="";
funcaoAssinante2 ="";
complementoAssinante2 ="";
nomeAssinante3 ="";
cpfAssinante3 ="";
funcaoAssinante3 ="";
complementoAssinante3 ="";
nomeAssinante4 = "";
cpfAssinante4 = "";
funcaoAssinante4 = "";
complementoAssinante4 = "";
nomeAssinante5 = "";
cpfAssinante5 ="";
funcaoAssinante5 = "";
complementoAssinante5 = "";



/*FONTE DOS ASSINANTES*/
if(codigoAssinatura != ""){
  assinantes = Dados.contabilidade.v1.assinatura ;
  camposAssinantes = "assinante.nome,assinante.cpfFormatado,assinante.funcao,assinante.complemento,ordem";
  criterioAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura"

  percorrer(assinantes.busca(campos: camposAssinantes,criterio:criterioAssinantes,ordenacao:"assinante.ordem asc")){ assinatura ->


    se(assinatura.ordem == 1){
      nomeAssinante1 = assinatura.assinante.nome;
      cpfAssinante1 = assinatura.assinante.cpfFormatado;
      funcaoAssinante1 = assinatura.assinante.funcao;
      complementoAssinante1 = assinatura.assinante.complemento;
      continuar();
    }
    se(assinatura.ordem == 2){
      nomeAssinante2 = assinatura.assinante?.nome;
      cpfAssinante2 = assinatura.assinante?.cpfFormatado;
      funcaoAssinante2 = assinatura.assinante?.funcao;
      complementoAssinante2 = assinatura.assinante?.complemento;
      continuar();
    }
    se(assinatura.ordem == 3){
      nomeAssinante3 = assinatura.assinante?.nome;
      cpfAssinante3 = assinatura.assinante?.cpfFormatado;
      funcaoAssinante3 = assinatura.assinante?.funcao;
      complementoAssinante3 = assinatura.assinante?.complemento;
      continuar();
    }
    se(assinatura.ordem == 4){
      nomeAssinante4 = assinatura.assinante?.nome;
      cpfAssinante4 = assinatura.assinante?.cpfFormatado;
      funcaoAssinante4 = assinatura.assinante?.funcao;
      complementoAssinante4 = assinatura.assinante?.complemento;
      continuar();
    }
    se(assinatura.ordem == 5){
      nomeAssinante5 = assinatura.assinante?.nome;
      cpfAssinante5 = assinatura.assinante?.cpfFormatado;
      funcaoAssinante5 = assinatura.assinante?.funcao;
      complementoAssinante5 = assinatura.assinante?.complemento;
      continuar();
    }
  }
}

fonte.inserirLinha([
    exercicio : exercicio,
  periodo : periodo,
  numeroperiodo: numeroperiodo,
    nomeAssinante1 : nomeAssinante1,
  cpfAssinante1 : cpfAssinante1,
  funcaoAssinante1 :funcaoAssinante1,
  complementoAssinante1 :complementoAssinante1,
  nomeAssinante2 :nomeAssinante2,
  cpfAssinante2 :cpfAssinante2,
  funcaoAssinante2 :funcaoAssinante2,
  complementoAssinante2 :complementoAssinante2,
  nomeAssinante3 :nomeAssinante3,
  cpfAssinante3 :cpfAssinante3,
  funcaoAssinante3 :funcaoAssinante3,
  complementoAssinante3 :complementoAssinante3,
  nomeAssinante4 : nomeAssinante4,
  cpfAssinante4 : cpfAssinante4,
  funcaoAssinante4 : funcaoAssinante4,
  complementoAssinante4 : complementoAssinante4,
  nomeAssinante5 : complementoAssinante4,
  cpfAssinante5 : cpfAssinante5,
  funcaoAssinante5 : funcaoAssinante5,
  complementoAssinante5 : complementoAssinante5

]);

 retornar fonte;