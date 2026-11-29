dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade
anlEmpenhosDados = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'ANULACAO_LIQUIDACAO'",
          campoId: "id",
          campoEntidade: "anulacao.entidade.id",
          campoData: "anulacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

arquivoDados = Arquivo.novo('anulacao_liquidacoes.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  
  arquivoDados.escrever("/");
  arquivoDados.novaLinha();
  arquivoDados.escrever('Dados_Anl_Liquidacoes');
  arquivoDados.novaLinha();
  arquivoDados.escrever('Exercicio;AnoEmpenho;AnlLiquidacao;Liquidacao;DataAnulacao;Valor;Motivo;'+
                        'AnulaLiquidaCamara;NumeroParcela;NumeroParcelaSubEmp;OrdemCronologica;NroAnlLiquidacao;Operacao');
  arquivoDados.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";;";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;;;;;;;;D";
    arquivoDados.escrever(dadosExcluir);
    arquivoDados.novaLinha();
  }
  
  fields = "cancelamentoResto, liquidacao.empenho.exercicio.ano, liquidacao.id, "+
    "numeroCadastro.numero,  id, anulacao.exercicio.ano, anulacao.data, "+
    "anulacao.valor, anulacao.motivo, restoPagar";
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados+ " and estadoCadastro.prontoOuEmConversao = true and cancelamentoResto = false and restoPagar = false";
    imprimir filtro;
    anulacoesLiquidacao = anlEmpenhosDados.busca(criterio: filtro, campos: fields);
    percorrer(anulacoesLiquidacao){item ->
      arquivoDados.escrever(item.anulacao.exercicio.ano + ";");
      arquivoDados.escrever(item.liquidacao.empenho.exercicio.ano + ";");
      arquivoDados.escrever(item.id + ";");
      arquivoDados.escrever(item.liquidacao.id + ";");
      arquivoDados.escrever(item.anulacao.data.formatar('yyyy-MM-dd') + ";"); 
      arquivoDados.escrever(item.anulacao.valor + ";");
      motivo = Caracteres.substituir(Caracteres.substituir(Caracteres.substituir(Caracteres.substituir(item.anulacao.motivo, '\n', ' '), ',', ''), '|', ''), ';', '')
      motivo = Caracteres.esquerda(motivo,50);
        
      try{
         arquivoDados.escrever(motivo + ";");  //Historico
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
                  arquivoDados.escrever(motivo + ";");  //Historico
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
      
      arquivoDados.escrever(";;;;");
      arquivoDados.escrever(item.numeroCadastro.numero + ";");
      arquivoDados.escrever("I");
      arquivoDados.novaLinha();
    }
  }
  Resultado.arquivo(arquivoDados);
}
retornar arquivoDados;
