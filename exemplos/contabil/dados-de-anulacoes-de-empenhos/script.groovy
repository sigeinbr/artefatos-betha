dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade
anlEmpenhosDados = Dados.contabilidade.v1.anulacoes.empenhos;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'ANULACAO_EMPENHO'",
          campoId: "id",
          campoEntidade: "anulacao.entidade.id",
          campoData: "anulacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

arquivoDados = Arquivo.novo('anulacao_empenho.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  arquivoDados.escrever("/");
  arquivoDados.novaLinha();
  arquivoDados.escrever('dados_anl_empenhos');
  arquivoDados.novaLinha();
  arquivoDados.escrever('Exercicio;AnlEmpenho;Empenho;Data;Valor;Motivo;AnlTipo;Parcela;OrdemCronologica;NroAnlEmpenho;Operacao');
  arquivoDados.novaLinha();

  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;;;;;;;D";
  	arquivoDados.escrever(dadosExcluir);
    arquivoDados.novaLinha();
  }
  
  fields = "cancelamentoResto, anulacao.exercicio.ano, id, numeroCadastro.numero, "+
    "empenho.id, empenho.exercicio.ano, anulacao.data, "+
    "anulacao.valor, anulacao.motivo";

  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados + " and estadoCadastro.prontoOuEmConversao = true and cancelamentoResto = false ";
    anulacoesEmpenho = anlEmpenhosDados.busca(criterio: filtro, campos: fields);
    
    percorrer(anulacoesEmpenho){item ->
      se (item.empenho.exercicio.ano != item.anulacao.exercicio.ano){
        continuar();
      }
      arquivoDados.escrever(item.anulacao.exercicio.ano + ";");
      arquivoDados.escrever(item.id + ";");
      arquivoDados.escrever(item.empenho.id + ";");
      arquivoDados.escrever(item.anulacao.data.formatar('yyyy-MM-dd') + ";"); 
      arquivoDados.escrever(item.anulacao.valor + ";");
      motivo = item.anulacao.motivo.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","")
      	.substituir("’","'").substituir("...",".").substituir("..",".").replaceAll("•", "").substituir("¿","")
      motivo = Caracteres.esquerda(motivo,300);

      motivo = motivo.replace(BaseCodec.padrao64().decodifica('4peL', 'UTF-8').texto(),'').replace(BaseCodec.padrao64().decodifica('4bq8', 'UTF-8').texto(),'E');    
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('QcyB', 'UTF-8').texto(),'Á').replace(BaseCodec.padrao64().decodifica('VcyB', 'UTF-8').texto(),'Ú');
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('Q8yn', 'UTF-8').texto(),'Ç').replace(BaseCodec.padrao64().decodifica('QcyD', 'UTF-8').texto(),'Ã');
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('RcyB', 'UTF-8').texto(),'É').replace(BaseCodec.padrao64().decodifica('xZQ=', 'UTF-8').texto(),'R');
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('zpw=', 'UTF-8').texto(),'M');
      
      
        
      try{
         arquivoDados.escrever(motivo + ";");  // Motivo
       }catch(e){            
         stringError = "$e" 
         condicao = false;
         while(condicao == false){
           if(stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/).encontrouPadrao() == true){           
              encontraErro = stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/);
              posicaoFinal = 0;
              percorrer(encontraErro){ posicao ->
                posicaoFinal = posicao.posicaoFinal()
              }
             encontraErro = stringError.subTexto(posicaoFinal,stringError.tamanho() - posicaoFinal).replaceAll(/\[|\]|\s/,"").split("")[0]               
             motivo = motivo.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                     
                  arquivoDados.escrever(motivo + ";");  // Motivo
                  condicao = true;              
                }catch(err){
                  stringError = "$err"              
                  continue;
                }            
           }else{
             suspender(stringError)
           }  
         }      
       }

      arquivoDados.escrever("N;;;"); // Tipo
      arquivoDados.escrever(item.numeroCadastro.numero + ";");
      arquivoDados.escrever("I");
      arquivoDados.novaLinha();
    }
  }
  Resultado.arquivo(arquivoDados);
}
retornar arquivoDados;
