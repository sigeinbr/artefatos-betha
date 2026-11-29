
// importando um componente
utilitarios = Scripts.utilitarios_contabil_cloud.importar();

// Gera a definição da fonte de dados dinâmica
esquema = [entidadeNome: Esquema.caracter,
           naturezaReceita: Esquema.caracter,
           descricaoReceita: Esquema.caracter,
           mes: Esquema.numero,
           ehUltimoMes: Esquema.caracter,
           visao: Esquema.caracter,
           arrecadado: Esquema.caracter,
           valorProgramado: Esquema.numero,
           valorExecutado: Esquema.numero,
           valorProgramadoAnalitico: Esquema.numero,
           valorExecutadoAnalitico: Esquema.numero,
           listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                              cpf: Esquema.caracter,
                                              funcao: Esquema.caracter,
                                              complemento: Esquema.caracter ])
          ];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
p_exercicio   = parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado.selecionado.valor;
p_entidadeId  = parametros.p_entidadeId.valor?:nulo;
p_natureza    = parametros.p_natureza.valor?:nulo;
p_receita     = parametros.p_receita?.selecionados?.valor?:nulo;
p_visao       = parametros.visao?.selecionado?.valor?:"MENSAL";
p_listarNaturezasSinteticas  = parametros.p_listarNaturezasSinteticas.selecionado.valor?:"N";
p_arrecadado  = parametros.p_arrecadado?.selecionado?.valor?:"NAO";
p_assinatura  = parametros.p_assinatura?.valor?:nulo;

listarSintetica = (p_listarNaturezasSinteticas == "S") ? true : false

imprimir "Parametros:\n p_exercicio: $p_exercicio \n p_consolidado: $p_consolidado \n p_entidadeId: $p_entidadeId "
imprimir " p_natureza: $p_natureza \n p_receita: $p_receita \n p_visao: $p_visao \n p_arrecadado: $p_arrecadado \n "
imprimir " p_assinatura: $p_assinatura"

// pegando os parametros orçamentários do exercicio
configuracoesOrcamentarias = utilitarios.configuracoesCloud(p_exercicio);
// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);


/*variaveis*/
mapaReceita = [:];

/* PROGRAMACAO FINANCEIRA RECEITA LOA */
camposProgramacaoFinanceira = "receita.id, receita.natureza(id, numero, descricao, nivel), cronogramaMensal(mes, valorMensal), receita.entidade(id, nome), cronogramaMensal.deducao.id"

criteriosProgramacaoFinanceira = "receita.loa.exercicio.ano = $p_exercicio"

  if(p_entidadeId != nulo){
    criteriosProgramacaoFinanceira += " and receita.entidade.id in ($p_entidadeId)"
  }
  
  // Configura o parâmetro opcional de natureza da receita
  if(p_natureza) {
    criteriosProgramacaoFinanceira += " and (";
    
    natureza = Caracteres.dividir(p_natureza, ~/\,/) 
    
    percorrer(natureza) {
      
      n = ( "" + item).expressao(~/(0+$)/).substituirPor("");
      
      se(indice == 0){
        criteriosProgramacaoFinanceira += "receita.natureza.numero like '$n%'"; 
      } senao {
        criteriosProgramacaoFinanceira +=" or receita.natureza.numero like '$n%'"; 
      }    
    }
    criteriosProgramacaoFinanceira += ")";
  }
  
  if(p_receita){
    p_receita = (""+p_receita).substituir("[","").substituir("]","");
      criteriosProgramacaoFinanceira += " and receita.id in ($p_receita)"
  }


fonteProgramacaoFinanceira = Dados.contabilidade.v1.programacaoFinanceiraReceitaLoa

   // imprimir "\n camposProgramacaoFinanceira: $camposProgramacaoFinanceira"
   // imprimir "\n criteriosProgramacaoFinanceira: $criteriosProgramacaoFinanceira \n "

dadosProgramacaoFinanceira = fonteProgramacaoFinanceira.busca(criterio: criteriosProgramacaoFinanceira,
                                                              campos: camposProgramacaoFinanceira,
                                                              ordenacao: "receita.natureza.numero, cronogramaMensal.mes,cronogramaMensal.id");

percorrer(dadosProgramacaoFinanceira) { programacaoFinanceira ->
  
  valorProgramado = 0.0
  valorExecutado = 0.0
  
  entidadeId = programacaoFinanceira.receita.entidade.id
  entidadeNome = programacaoFinanceira.receita.entidade.nome
  
  receitaId = programacaoFinanceira.receita.id
  naturezaId = programacaoFinanceira.receita.natureza.id
  naturezaReceita = programacaoFinanceira.receita.natureza.numero
  descricaoReceita = programacaoFinanceira.receita.natureza.descricao
  nivelMaxNatureza = programacaoFinanceira.receita.natureza.nivel;
 
  if(!programacaoFinanceira.cronogramaMensal.deducao.id){
  	valorProgramado = programacaoFinanceira.cronogramaMensal.valorMensal
  }else{
    valorProgramado = programacaoFinanceira.cronogramaMensal.valorMensal * -1
  }

  mes = programacaoFinanceira.cronogramaMensal.mes
    switch (mes){
        case 'JANUARY': mes = 1
          break
        case 'FEBRUARY': mes = 2
          break
        case 'MARCH': mes = 3
          break
        case 'APRIL': mes = 4
          break
        case 'MAY': mes = 5
          break
        case 'JUNE': mes = 6
          break
        case 'JULY': mes = 7
          break
        case 'AUGUST': mes = 8
          break
        case 'SEPTEMBER': mes = 9
          break
        case 'OCTOBER': mes = 10
          break
        case 'NOVEMBER': mes = 11
          break
        default: mes = 12
          break
      }
  
  
  chaveMapa = [ naturezaReceita: naturezaReceita,
                descricaoReceita: descricaoReceita,
                mes: mes ]
  
  if(mapaReceita[chaveMapa]){
      mapaReceita[chaveMapa] = [ entidadeNome: entidadeNome,
                                 valorProgramado: mapaReceita[chaveMapa].valorProgramado + valorProgramado,
                                 valorExecutado: mapaReceita[chaveMapa].valorExecutado + valorExecutado,
                                 valorProgramadoAnalitico: mapaReceita[chaveMapa].valorProgramadoAnalitico + valorProgramado,
                                 valorExecutadoAnalitico: mapaReceita[chaveMapa].valorExecutadoAnalitico + valorExecutado ]
  }else{
    mapaReceita[chaveMapa] = [ entidadeNome: entidadeNome,
                               valorProgramado: valorProgramado,
                               valorExecutado: valorExecutado,
                               valorProgramadoAnalitico: valorProgramado,
                               valorExecutadoAnalitico: valorExecutado ]
  }

//---------------------------------------------INICIO SINTETICAS----------------------------------------------------//

  se(listarSintetica){
    fonteNaturezasReceitas = Dados.contabilidade.v1.naturezasReceitas;
    idNaturezaPrincipal = naturezaId;
    criterioNumeroNatureza = "";
    criterioDescricaoNatureza = "";

    camposNaturezaPai ="naturezaReceitaPai(numero, descricao, naturezaReceitaPai(numero, descricao, naturezaReceitaPai(numero, descricao, naturezaReceitaPai(numero, descricao, naturezaReceitaPai(numero, descricao, naturezaReceitaPai(numero, descricao, naturezaReceitaPai(numero, descricao, naturezaReceitaPai(numero, descricao, naturezaReceitaPai(numero, descricao, naturezaReceitaPai(numero, descricao))))))))))"

    if(!!idNaturezaPrincipal){
      filtroNaturezasReceitas = "id = $idNaturezaPrincipal"
      camposNaturezaReceita = "$camposNaturezaPai"
      itemNaturezasReceitas = fonteNaturezasReceitas.busca(criterio: filtroNaturezasReceitas,campos: camposNaturezaReceita, primeiro: true)
        se(itemNaturezasReceitas.isEmpty()){continuar();}

        percorrer(de: 1, ate: (nivelMaxNatureza - 1)) { i ->
        numeroNaturezaAtual   = "";
        descNaturezaAtual   = "";      
        // Deduz de qual campo será lido as informações da natureza
        switch(i) {
          case 1 : 
            numeroNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.numero;
            descNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.descricao; 
          break
          case 2 : 
            numeroNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.numero;
            descNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.descricao; 
          break
          case 3 : 
            numeroNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero;
            descNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao; 
          break
          case 4 : 
            numeroNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero;
            descNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao; 
          break
          case 5 : 
            numeroNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero;
            descNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao; 
          break
          case 6 : 
            numeroNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero;
            descNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao; 
          break
          case 7 : 
            numeroNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero;
            descNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao; 
          break
          case 8 : 
            numeroNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero;
            descNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao; 
          break
          case 9 : 
            numeroNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero;
            descNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao; 
          break
          case 10 : 
            numeroNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.numero;
            descNaturezaAtual = itemNaturezasReceitas.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.naturezaReceitaPai.descricao; 
        }

        se(numeroNaturezaAtual == "" ||descNaturezaAtual == "") { continuar(); }
       
        chaveMapa = [ naturezaReceita: numeroNaturezaAtual,
                               descricaoReceita: descNaturezaAtual,
                               mes: mes ]

        if(mapaReceita[chaveMapa]){
          mapaReceita[chaveMapa] = [ entidadeNome: entidadeNome,
                                     valorProgramado: mapaReceita[chaveMapa].valorProgramado + valorProgramado,
                                     valorExecutado: mapaReceita[chaveMapa].valorExecutado + valorExecutado,
                                     valorProgramadoAnalitico: mapaReceita[chaveMapa].valorProgramadoAnalitico + 0.00,
                                     valorExecutadoAnalitico: mapaReceita[chaveMapa].valorExecutadoAnalitico + 0.00
                                     ]
        }else{
          mapaReceita[chaveMapa] = [ entidadeNome: entidadeNome,
                                     valorProgramado: valorProgramado,
                                     valorExecutado: valorExecutado,
                                     valorProgramadoAnalitico: 0.00,
                                     valorExecutadoAnalitico: 0.00 ]
        }
      }
    }
  }// Fim Se ListarSintetica
//---------------------------------------------FIM SINTETICAS----------------------------------------------------//
}

if(p_arrecadado == "SIM"){
  // TODO BUSCAR VALORES ARRECADADOS
  
  camposMovBalReceita = "receita.id, receita.natureza.numero, receita.natureza.descricao, receita.natureza.nivel, entidade.id, entidade.nome, valorRealizado, mes, "
  camposMovBalReceita += "naturezaNivel1(numero, descricao, tipo), naturezaNivel2(numero, descricao, tipo), naturezaNivel3(numero, descricao, tipo), "
  camposMovBalReceita += " naturezaNivel4(numero, descricao, tipo), naturezaNivel5(numero, descricao, tipo), naturezaNivel6(numero, descricao, tipo), "
  camposMovBalReceita += " naturezaNivel7(numero, descricao, tipo), naturezaNivel8(numero, descricao, tipo), naturezaNivel9(numero, descricao, tipo), "
  camposMovBalReceita += " naturezaNivel10(numero, descricao, tipo) "
  
  criteriosMovBalReceita = "exercicio.ano = $p_exercicio"
  
  if(p_entidadeId){
    criteriosMovBalReceita += " and entidade.id in ($p_entidadeId)"
  }
  
  // Configura o parâmetro opcional de natureza da receita
  if(p_natureza) {
    criteriosMovBalReceita += " and (";
    
    natureza = Caracteres.dividir(p_natureza, ~/\,/) 
    
    percorrer(natureza) {
      
      n = ( "" + item).expressao(~/(0+$)/).substituirPor("");
      
      se(indice == 0){
        criteriosMovBalReceita += "receita.natureza.numero like '$n%'"; 
      } senao {
        criteriosMovBalReceita +=" or receita.natureza.numero like '$n%'"; 
      }    
    }
    criteriosMovBalReceita += ")";
  }
  
  if(p_receita){
    p_receita = (""+p_receita).substituir("[","").substituir("]","");
    criteriosMovBalReceita += " and receita.id in ($p_receita)"
  }
  
  
  fonteMovBalReceita = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita;
  
 // imprimir "\n camposMovBalReceita: $camposMovBalReceita"
 // imprimir "\n criteriosMovBalReceita: $criteriosMovBalReceita \n "
  
  dadosMovBalReceita = fonteMovBalReceita.busca(criterio: criteriosMovBalReceita,
                                                campos: camposMovBalReceita,
                                                ordenacao: "receita.natureza.numero, mes");
  
  percorrer(dadosMovBalReceita) { movMovBalReceita ->
    
    valorProgramado = 0.0
    valorExecutado = 0.0
    
    entidadeId = movMovBalReceita.entidade.id
    entidadeNome = movMovBalReceita.entidade.id
    
    receitaId = movMovBalReceita.receita.id
    naturezaReceita = movMovBalReceita.receita.natureza.numero
    descricaoReceita = movMovBalReceita.receita.natureza.descricao
    mes = movMovBalReceita.mes
    
    valorExecutado = movMovBalReceita.valorRealizado
    
    
    
    chaveMapa = [ naturezaReceita: naturezaReceita,
                  descricaoReceita: descricaoReceita,
                  mes: mes ]
    
    if(mapaReceita[chaveMapa]){
      mapaReceita[chaveMapa] = [ entidadeNome: entidadeNome,
                                 valorProgramado: mapaReceita[chaveMapa].valorProgramado + valorProgramado,
                                 valorExecutado: mapaReceita[chaveMapa].valorExecutado + valorExecutado,
                                 valorProgramadoAnalitico: mapaReceita[chaveMapa].valorProgramadoAnalitico + valorProgramado,
                                 valorExecutadoAnalitico: mapaReceita[chaveMapa].valorExecutadoAnalitico + valorExecutado]
    }else{
      mapaReceita[chaveMapa] = [ entidadeNome: entidadeNome,
                                 valorProgramado: valorProgramado,
                                 valorExecutado: valorExecutado,
                                 valorProgramadoAnalitico: valorProgramado,
                                 valorExecutadoAnalitico: valorExecutado ]
    }


//---------------------------------------------INICIO SINTETICAS----------------------------------------------------//
  // ALimenta os valores para exibir no nivel sintetico das linhas Executado
  nivelMaxNatureza = movMovBalReceita.receita.natureza.nivel;

    se(listarSintetica){
      //imprimir "Nivel Max receita -> "+ nivelMaxNatureza;
      percorrer(de: 1, ate: (nivelMaxNatureza - 1)) { i ->
        numeroNaturezaAtual   = "";
        descNaturezaAtual   = "";      
        // Deduz de qual campo será lido as informações da natureza
        switch(i) {
          case 1 : 
            numeroNaturezaAtual = movMovBalReceita.naturezaNivel1.numero;
            descNaturezaAtual = movMovBalReceita.naturezaNivel1.descricao; 
          break
          case 2 : 
            numeroNaturezaAtual = movMovBalReceita.naturezaNivel2.numero;
            descNaturezaAtual = movMovBalReceita.naturezaNivel2.descricao; 
          break
          case 3 : 
            numeroNaturezaAtual = movMovBalReceita.naturezaNivel3.numero;
            descNaturezaAtual = movMovBalReceita.naturezaNivel3.descricao; 
          break
          case 4 : 
            numeroNaturezaAtual = movMovBalReceita.naturezaNivel4.numero;
            descNaturezaAtual = movMovBalReceita.naturezaNivel4.descricao; 
          break
          case 5 : 
            numeroNaturezaAtual = movMovBalReceita.naturezaNivel5.numero;
            descNaturezaAtual = movMovBalReceita.naturezaNivel5.descricao; 
          break
          case 6 : 
            numeroNaturezaAtual = movMovBalReceita.naturezaNivel6.numero;
            descNaturezaAtual = movMovBalReceita.naturezaNivel6.descricao; 
          break
          case 7 : 
            numeroNaturezaAtual = movMovBalReceita.naturezaNivel7.numero;
            descNaturezaAtual = movMovBalReceita.naturezaNivel7.descricao; 
          break
          case 8 : 
            numeroNaturezaAtual = movMovBalReceita.naturezaNivel8.numero;
            descNaturezaAtual = movMovBalReceita.naturezaNivel8.descricao; 
          break
          case 9 : 
            numeroNaturezaAtual = movMovBalReceita.naturezaNivel9.numero;
            descNaturezaAtual = movMovBalReceita.naturezaNivel9.descricao; 
          break
          case 10 : 
            numeroNaturezaAtual = movMovBalReceita.naturezaNivel10.numero;
            descNaturezaAtual = movMovBalReceita.naturezaNivel10.descricao;  
        }
        
        se(numeroNaturezaAtual == "" ||descNaturezaAtual == "") { continuar(); }
        
         chaveMapa = [ naturezaReceita: numeroNaturezaAtual,
                       descricaoReceita: descNaturezaAtual,
                       mes: mes ]
    
        if(mapaReceita[chaveMapa]){
          mapaReceita[chaveMapa] = [ entidadeNome: entidadeNome,
                                     valorProgramado: mapaReceita[chaveMapa].valorProgramado + valorProgramado,
                                     valorExecutado: mapaReceita[chaveMapa].valorExecutado + valorExecutado,
                                     valorProgramadoAnalitico: mapaReceita[chaveMapa].valorProgramadoAnalitico + 0.00,
                                     valorExecutadoAnalitico: mapaReceita[chaveMapa].valorExecutadoAnalitico + 0.00
                                     ]
        }else{
          mapaReceita[chaveMapa] = [ entidadeNome: entidadeNome,
                                     valorProgramado: valorProgramado,
                                     valorExecutado: valorExecutado,
                                     valorProgramadoAnalitico: 0.00,
                                     valorExecutadoAnalitico: 0.00 ]
        } 
      } // Fim PercorrerNivel
    } // Fim Se ListarSintetica
//---------------------------------------------FIM SINTETICAS----------------------------------------------------//

  } //Fim percorrer movMovBalReceita
} //Fim se p_arrecadado

  /*ASSINATURAS*/
  
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(p_assinatura)

  //imprimir listaAssinaturas
  
  /* FIM ASSINATURAS */


  def getBimestre(mes){  
  switch(mes) {
      case 1..2 : return 1 
      break
      case 3..4 : return 2 
      break
      case 5..6 : return 3 
      break
      case 7..8 : return 4 
      break
      case 9..10 : return 5 
      break
      case 11..12 : return 6 
      break
    }
  }


mapaReceita.each{ chave, valor ->

  ehUltimoMes = mes >= (mapaReceita.findAll{ it.key.naturezaReceita == chave.naturezaReceita }.collect{ it.key.mes }.max()) ? "S" : "N"
  
  mes = chave.mes.intValue()

  if (p_visao == "BIMESTRAL"){
    mes = getBimestre(mes)
  }

  imprimir "chave.naturezaReceita: " + chave.naturezaReceita
  imprimir "chave.descricaoReceita: " + chave.descricaoReceita
  imprimir "mes: " + mes
  imprimir "ehUltimoMes: " + ehUltimoMes
  imprimir "entidadeNome: " + valor.entidadeNome
  imprimir "visao: " + p_visao
  imprimir "valores arrecadados: " + p_arrecadado
  imprimir "valorProgramado: " + Numeros.arredonda(valor.valorProgramado,2)
  imprimir "valorExecutado: " + Numeros.arredonda(valor.valorExecutado,2)
  imprimir "---------------------------------"
  
  fonte.inserirLinha([naturezaReceita: utilitarios.formatarCampo(mascaraNaturezaReceita, chave.naturezaReceita),
                      descricaoReceita: chave.descricaoReceita,
                      mes: mes,
                      ehUltimoMes: ehUltimoMes,
                      entidadeNome: valor.entidadeNome,
                      visao: p_visao,
                      arrecadado: p_arrecadado,
                      valorProgramado: Numeros.arredonda(valor.valorProgramado,2),
                      valorExecutado: Numeros.arredonda(valor.valorExecutado,2),
                      valorProgramadoAnalitico: Numeros.arredonda(valor.valorProgramadoAnalitico,2),
                      valorExecutadoAnalitico: Numeros.arredonda(valor.valorExecutadoAnalitico,2),
                      listaAssinaturas: listaAssinaturas]); 
}

retornar fonte;

