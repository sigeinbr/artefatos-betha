dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio;
entidade = "" + parametros.idEntidade;
anulacoes = Dados.contabilidade.v1.receitas.anulacoes.ArrecadacoesOrcamentarias;
deducaoAnulacao = Dados.contabilidade.v1.deducoes.anulacoes.arrecadacoes;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'ANULACAO_RECEITA_ARRECADACAO_ORCAMENTARIA'",
          campoId: "id",
          campoEntidade: "entidade.id",
          campoData: "anulacaoArrecadacao.anulacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;
dados = []

arquivoAnulacaoArrecadacao = Arquivo.novo("dados_anulacao_arrecadacao.txt", 'txt', [encoding: 'iso-8859-1' ]); // criando o arquivo
if(existeDados == true) {
  arquivoAnulacaoArrecadacao.escrever("/");
  arquivoAnulacaoArrecadacao.novaLinha();
  arquivoAnulacaoArrecadacao.escrever("Anulacoes_arrecadacao");
  arquivoAnulacaoArrecadacao.novaLinha();
  arquivoAnulacaoArrecadacao.escrever("ano;dt_anulacao;anulacao;arrecadacao;tipo;credor;motivo_anl;valor_anl;operacao");
  arquivoAnulacaoArrecadacao.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";;"
    dadosExcluir += dado.codigo + ";"
    dadosExcluir += ";;;;;D"
    arquivoAnulacaoArrecadacao.escrever(dadosExcluir);
    arquivoAnulacaoArrecadacao.novaLinha();
  }
  
  camposAnulacaoArrecadacao = "anulacaoArrecadacao.id,anulacaoArrecadacao.anulacao.motivo,anulacaoArrecadacao.anulacao.data,anulacaoArrecadacao.anulacao.valor,";
  camposAnulacaoArrecadacao += "exercicio.ano,receitaArrecadacao.arrecadacao.numeroDocumento,entidade.id,id,valor,receitaArrecadacao.id"; 
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtroAnulacaoArrecadacao = filtroDados + " and anulacaoArrecadacao.estadoCadastro.prontoOuEmConversao = true"; 
    
    anulacoes.busca(campos:camposAnulacaoArrecadacao,criterio:filtroAnulacaoArrecadacao).each{item ->
     escreverAnulacaoArrecadacao = item.exercicio.ano +";"; // ano
      escreverAnulacaoArrecadacao += item.anulacaoArrecadacao.anulacao.data.formatar("yyyy-MM-dd") +";"; // data
      escreverAnulacaoArrecadacao += item.id + ";" ; // id da anulacao
      escreverAnulacaoArrecadacao += item.receitaArrecadacao.id + ";" ; // id da arrecadação
      escreverAnulacaoArrecadacao += "T" +";" ; // tipo parcial ou total 
      escreverAnulacaoArrecadacao += ";" ; // não temos credores na arrecadação do cloud
      
      motivo = item.anulacaoArrecadacao.anulacao.motivo;
      motivo = motivo.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","")
      	.substituir("’","'").substituir("...",".").substituir("..",".").replaceAll("•", "").substituir("¿","").substituir("—","-");
      
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('4peL', 'UTF-8').texto(),'').replace(BaseCodec.padrao64().decodifica('4bq8', 'UTF-8').texto(),'E');    
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('QcyB', 'UTF-8').texto(),'Á').replace(BaseCodec.padrao64().decodifica('VcyB', 'UTF-8').texto(),'Ú');
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('Q8yn', 'UTF-8').texto(),'Ç').replace(BaseCodec.padrao64().decodifica('QcyD', 'UTF-8').texto(),'Ã');
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('RcyB', 'UTF-8').texto(),'É').replace(BaseCodec.padrao64().decodifica('xZQ=', 'UTF-8').texto(),'R');
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('zpw=', 'UTF-8').texto(),'M').replace(BaseCodec.padrao64().decodifica('LA==', 'UTF-8').texto(),',');
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('IOKAi+KAiw==', 'UTF-8').texto(),' ').replace(BaseCodec.padrao64().decodifica('IOKAiw==', 'UTF-8').texto(),' ');
      motivo = motivo.replace(BaseCodec.padrao64().decodifica('zIE=', 'UTF-8').texto(),' ').replace(BaseCodec.padrao64().decodifica('zIM=', 'UTF-8').texto(),' ')
      
      try{
         escreverAnulacaoArrecadacao += Caracteres.esquerda(motivo,100) +";"; // motivo anulação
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
                  escreverAnulacaoArrecadacao += Caracteres.esquerda(motivo,100) +";"; // motivo anulação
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
      
      dados << [
        id: item.id,
        valorAnula: item.valor,
        escreverAnulacaoArrecadacao: escreverAnulacaoArrecadacao
      ]
    }
  }
  
  anulacoes = [:]
  dados.id.collate(100).each{ ids ->
    deducaoAnulacao.busca(campos:"valor, receitaAnulacao.id",criterio:"receitaAnulacao.id in (${ids.join(',')})").each{itemDeducao ->
      if(anulacoes[itemDeducao.receitaAnulacao.id]){
        anulacoes[itemDeducao.receitaAnulacao.id] += itemDeducao.valor;
      }else{
        anulacoes[itemDeducao.receitaAnulacao.id] = itemDeducao.valor;
      }
    }
  }
  
  dados.each{
    valor = it.valorAnula
    if(anulacoes[it.id]){
      valor -= anulacoes[it.id]
    }
    escreverAnulacaoArrecadacao = it.escreverAnulacaoArrecadacao
    escreverAnulacaoArrecadacao += Numeros.arredonda(valor, 2) +  ";"; // valor anulacao
    escreverAnulacaoArrecadacao += "I"; // operacao do registro
    arquivoAnulacaoArrecadacao.escrever(escreverAnulacaoArrecadacao);
    arquivoAnulacaoArrecadacao.novaLinha();    
  }
  Resultado.arquivo(arquivoAnulacaoArrecadacao);
}
retornar arquivoAnulacaoArrecadacao;
