/************************
Parâmetros de Geração
************************/
dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio; // "2008-01-01"
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio; //"2008-12-31T01:00:00"
entidade = "" + parametros.idEntidade; // 8521

/*dataUltimoEnvio = Caracteres.esquerda(dhUltimoEnvio, 10);
anoEnvio = Caracteres.esquerda(dhUltimoEnvio, 4);
anoEnvio = Numeros.numero(anoEnvio);*/

anoEnvio = Numeros.numero(Caracteres.esquerda(dataPrimeiroEnvio,4));
dtInicioExercicio = Datas.data(anoEnvio, 01, 01).formatar('yyyy-MM-dd');
dhUltimoEnvio = Caracteres.esquerda(dhUltimoEnvio,10);

//loaDados = Dados.contabilidade.v1.loa.historicos;

/***********************
Criação do Arquivo
************************/
escreveReceitaDiario = Arquivo.novo("receita_diario.txt", 'txt', [encoding: 'iso-8859-1']);
hora = Datas.hoje();
escreveReceitaDiario.escrever("/");
escreveReceitaDiario.novaLinha();
escreveReceitaDiario.escrever("dados_receita_diario");
escreveReceitaDiario.novaLinha();

/***********************
Construção do Arquivo
************************/

escreveReceitaDiario.escrever("ano;data;vlr;orcadoAtualizado;rubrica;receita;recurso;orgao;unidade;operacao");
escreveReceitaDiario.novaLinha();

  dadoTransparencia = Dados.contabilidade.v1.dadoTransparencia;
  fields = "entidade.id, operacao, idDocumento, mapChaveExclusao, dataHoraAlteracao"
//filtro = "entidade.id = $entidade and tipoDocumento in ('RECEITA','ALTERACAO_ORCAMENTARIA_RECEITA')"
  filtro = "entidade.id = $entidade and tipoDocumento in ('RECEITA','ALTERACAO_ORCAMENTARIA_RECEITA') and dataHoraAlteracao >= '${dataPrimeiroEnvio.concat("T00:00:00")}'";
  dados = dadoTransparencia.busca(criterio: filtro, campos: fields);
  
  percorrer(dados){item ->
        dadosExcluir = item.mapChaveExclusao.exercicio + ";;;;;"
        dadosExcluir += item.mapChaveExclusao.numero + ";"
        dadosExcluir += ";;;D";
    	escreveReceitaDiario.escrever(dadosExcluir);
    	escreveReceitaDiario.novaLinha();
  }

//-------------------------------------------------------------------------------------------------------------------------------------

receitasDiarioDados = Dados.contabilidade.v1.movimentacaoContabilReceita;
fields = "id,receita.loa.exercicio.ano,receita.loa.id,exercicio.ano,entidade.id,receita.id,receita.natureza.id,receita.natureza.numero,naturezaReceita.numero,naturezaReceita.id,receita.numero,receita.natureza.numero,dataMovimentacao,recurso.numero,receita.organograma.numero,valorArrecadado,valorArrecadadoAnulado,valorArrecadadoDeducao,valorOrcado,valorOrcadoDeducao,valorAlteracaoReceitaImpactoAumentativo,valorAlteracaoDeducaoImpactoAumentativo,valorAlteracaoReceitaImpactoDiminutivo,valorAlteracaoDeducaoImpactoDiminutivo,tipoRegistro"; 
criterios = "exercicio.ano >= $anoEnvio and entidade.id = $entidade and tipoRegistro in ('RECEITA_INICIAl','ALTERACAO_ORCAMENTARIA') and dataMovimentacao >= $dtInicioExercicio" ;

/*se (dhUltimoEnvio != ""){
  criterios = criterios + " and dataMovimentacao <= $dhUltimoEnvio"
}
*/
rec = "";


// declarando um mapa
mapaReceitaDiario = [:] 

percorrer(receitasDiarioDados.busca(campos:fields,criterio:criterios,ordenacao:"dataMovimentacao")){item ->   
    exercicioLoa = item.receita.loa.exercicio.ano;
    se (item.tipoRegistro == 'RECEITA_INICIAl'){
    	dataRec = exercicioLoa + '-01-01';
    }senao{
      	dataRec = item.dataMovimentacao.formatar('yyyy-MM-dd');
    }      
          
    //cria uma chave para o mapa, esses seriam os campos que utilizariamos no nosso group by caso utilizassemos SQL
      chave = [ 
          entidade: item.entidade.id,
          exercicioAno: exercicioLoa,          
          orgao: Caracteres.esquerda(item.receita.organograma.numero,2),
          unidade: Caracteres.direita(item.receita.organograma.numero,3),
          receita: item.receita.numero,
          rubrica: "4"+item.receita.natureza.numero,
          operacao: "I"
      ];
 
// verifica se é uma rubrica analitica da receita
      se(item.receita.natureza.id == item.naturezaReceita.id){        
                
        se(mapaReceitaDiario[chave]){
                    mapaReceitaDiario[chave] = [
                      
                        valorOrcado: mapaReceitaDiario[chave].valorOrcado + (Numeros.arredonda(item.valorOrcado ,2) - Numeros.arredonda(item.valorOrcadoDeducao ,2)),                       
                        valorOrcadoAtualizado: mapaReceitaDiario[chave].valorOrcadoAtualizado + 
                                               (Numeros.arredonda(item.valorOrcado ,2) - Numeros.arredonda(item.valorOrcadoDeducao ,2)) + 
                                               (Numeros.arredonda(item.valorAlteracaoReceitaImpactoAumentativo ,2) - Numeros.arredonda(item.valorAlteracaoDeducaoImpactoAumentativo ,2)) - 
                                               (Numeros.arredonda(item.valorAlteracaoReceitaImpactoDiminutivo ,2) - Numeros.arredonda(item.valorAlteracaoDeducaoImpactoDiminutivo ,2)),
                      data: dataRec
                    ]
            
          }senao{
                    mapaReceitaDiario[chave] = [
                        valorOrcado: (Numeros.arredonda(item.valorOrcado ,2) - Numeros.arredonda(item.valorOrcadoDeducao ,2)),                        
                        valorOrcadoAtualizado: (Numeros.arredonda(item.valorOrcado ,2) - Numeros.arredonda(item.valorOrcadoDeducao ,2)) + 
                                               (Numeros.arredonda(item.valorAlteracaoReceitaImpactoAumentativo ,2) - Numeros.arredonda(item.valorAlteracaoDeducaoImpactoAumentativo ,2)) - 
                                               (Numeros.arredonda(item.valorAlteracaoReceitaImpactoDiminutivo ,2) - Numeros.arredonda(item.valorAlteracaoDeducaoImpactoDiminutivo ,2)),
                      data: dataRec
                      
                    ]
          }                  
      }
 
        rec = item.recurso.numero.take(19);  
  
} 

mapaReceitaDiario.each{ k, v ->
escreveReceitaDiario.escrever("$k.exercicioAno;;;;;$k.receita;;;;D");
 escreveReceitaDiario.novaLinha();
escreveReceitaDiario.escrever("$k.exercicioAno;$v.data;$v.valorOrcado;$v.valorOrcadoAtualizado;$k.rubrica;$k.receita;$rec;$k.orgao;$k.unidade;$k.operacao");
escreveReceitaDiario.novaLinha();
}

Resultado.arquivo(escreveReceitaDiario);

retornar escreveReceitaDiario;

