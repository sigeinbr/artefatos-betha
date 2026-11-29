utilitarios = Scripts.utilitarios_contabil_cloud.importar();
siaficIdentificacao = utilitarios.siaficIdentificacao()

// Gera a definição da fonte de dados dinâmica
esquema = [
    entidadeId: Esquema.caracter,
    entidadeNome: Esquema.caracter,
    numeroNaturezaReceita: Esquema.caracter,
    descNaturezaReceita: Esquema.caracter,
    nivelNaturezaReceita: Esquema.caracter,
    valorReceitaNo: Esquema.numero,
    valorReceitaAte: Esquema.numero,
    listaAssinaturas: Esquema.lista(Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
  ])),
  	siaficIdentificacao: Esquema.caracter
      ];

fonte = Dados.dinamico.v2.novo(esquema)

//PARAMETROS
exercicio       = parametros.exercicio.valor;
consolidado     = parametros.consolidado?.selecionado?.valor;
entidades = parametros.entidades?.selecionados?.valor?:nulo;
emissao     = parametros.emissao?.selecionado?.valor?:nulo;
//tipoPeriodo = parametros.tipoPeriodo.selecionado?.valor?:nulo;
periodo = parametros.periodo?.valor?:nulo;
codigoAssinatura = parametros.codigoAssinatura?.selecionado?.valor?:nulo;

// começar pegando as configurações do cloud
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);

// pegando os ids das configurações do exercicio retornada pelo componente anterior
idNaturezaReceita = configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_RECEITA"};
    
// pegando as formatações das mascaras de configurações do sistema
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);

ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

se (entidades != nulo) {
entidades = Caracteres.esquerda(""+entidades,500)
entidades = Caracteres.substituir(entidades,"]", "");
  entidades = Caracteres.substituir(entidades,"[", ""); }

noMes = "";
ateMes = "";
periodoExtenso = "";

//MENSAL
se(emissao == "M"){
  periodoExtenso = "Mês";
  noMes = periodo;
  ateMes = periodo;
}

//BIMESTRAL
se(emissao == "B"){
  periodoExtenso = "Bimestre";
  se(periodo == 1){
    noMes = [1, 2];
    ateMes = 2;
  }senao{
    se(periodo == 2){
      noMes = [3, 4];
      ateMes = 4;
    }senao{      
      se(periodo == 3){
        noMes = [5, 6]
        ateMes = 6;
      }senao{
        se(periodo == 4){
          noMes = [7, 8];
          ateMes = 8;
        }senao{
          se(periodo == 5){
            noMes = [9, 10];
            ateMes = 10;
          }senao{
            noMes = [11, 12];
            ateMes = 12;
          }
        }
      }
    }   
  }
}


// Declaração de demais variáveis utilizadas na lógica
mapaReceitas = [:];

camposReceitas = "receita.natureza(numero, descricao, tipo, nivel), valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio.deducaoReceita.descricao, recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(numero, descricao, tipo), naturezaNivel2(numero, descricao, tipo), naturezaNivel3(numero, descricao, tipo), naturezaNivel4(numero, descricao, tipo), naturezaNivel5(numero, descricao, tipo), naturezaNivel6(numero, descricao, tipo), naturezaNivel7(numero, descricao, tipo), naturezaNivel8(numero, descricao, tipo), naturezaNivel9(numero, descricao, tipo), naturezaNivel10(numero, descricao, tipo)";

ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";
criteriosReceitas = "exercicio.ano = $exercicio and mes <= $ateMes" ;
se(entidades){
   criteriosReceitas += " and entidade.id in ($entidades)";
   } 

imprimir "criteriosReceitas >> "+ criteriosReceitas;
bReceitas = Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(criterio: criteriosReceitas,campos: camposReceitas,ordenacao: ordenacaoReceitas);


percorrer(bReceitas) { bReceitas ->
  
  //Organiza variáveis e trata resultados
  entidadeId      = bReceitas.entidade.id?:"";
  entidadeNome    = bReceitas.entidade.nome?:"";
  mes             = bReceitas.mes;
    
  valorReceitaNo = 0.0;
  valorReceitaAte = 0.0; 

  se (
      (consolidado == "N" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["11","12","71","72"]) ||
      (consolidado == "S" && bReceitas.receita.natureza.numero.subTexto(0,2) in ["11","12"]))
        {
		
  // no mês
se(noMes.find{ item -> item == bReceitas.mes}){
     valorReceitaNo = Numeros.arredonda(bReceitas.valorRealizado,2);
  imprimir "valorReceitaNo >> " +valorReceitaNo
}
  // até o mês
 se(bReceitas.mes <= ateMes){ 
       valorReceitaAte = Numeros.arredonda(bReceitas.valorRealizado,2);
   imprimir "valorReceitaAte >> " + valorReceitaAte
  }

    
  grupo = [
    entidadeId: entidadeId,
    entidadeNome: entidadeNome,
    numeroNaturezaReceita: bReceitas.receita.natureza.numero,
    descNaturezaReceita: bReceitas.receita.natureza.descricao
   ];
  
  se(mapaReceitas[grupo]) {
    mapaReceitas[grupo] = [
    valorReceitaNo: mapaReceitas[grupo].valorReceitaNo + valorReceitaNo,
    valorReceitaAte: mapaReceitas[grupo].valorReceitaAte + valorReceitaAte
     ];
  } senao {
    mapaReceitas[grupo] = [
      valorReceitaNo: valorReceitaNo,
      valorReceitaAte: valorReceitaAte
     ];    
  }
}
}
/*LISTA ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                        					 false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)	

mapaReceitas.each { k, v ->
  se (v.valorReceitaAte != 0){
fonte.inserirLinha([
    entidadeId: k.entidadeId,
    entidadeNome: k.entidadeNome,
    numeroNaturezaReceita: utilitarios.formatarCampo(mascaraNaturezaReceita,k.numeroNaturezaReceita),
    descNaturezaReceita: k.descNaturezaReceita,
    nivelNaturezaReceita: k.nivelNaturezaReceita,
    valorReceitaNo: v.valorReceitaNo,
    valorReceitaAte: v.valorReceitaAte,
    listaAssinaturas: listaAssinaturas, 
	siaficIdentificacao: siaficIdentificacao  
  ]);

}
    //imprimir mapaReceitas;
  
}

retornar fonte;