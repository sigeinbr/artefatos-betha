dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

liquidacoesEmpenhosDados = Dados.contabilidade.v1.liquidacoesEmpenhos

//@CON-55282: Alterado para que use a data do parâmetro de configurações do primeiro envio para a busca das informações

//------------------------------------------------
//Busca a configuração do transparência
//------------------------------------------------
// fieldsCfgTransparencia = "entidade.id, entidade.cnpj, entidade.nome, dataHoraUltimoEnvio, emailRetorno, chaveAcesso, cnpj, dataPrimeiroEnvioCloud"
// filtroCfgTransparencia = "entidade.id = " + entidade + ""
// dataPrimeiroEnvio = Dados.contabilidade.v1.parametroTransparencia.busca(criterio: filtroCfgTransparencia, campos: fieldsCfgTransparencia,primeiro:true)?.dataPrimeiroEnvioCloud.formatar('yyyy-MM-dd')?:dataPrimeiroEnvio

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'LIQUIDACAO'",
          campoId: "id",
          campoEntidade: "entidade.id",
          campoData: "data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

arquivoDados = Arquivo.novo('liquidacoes.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  filtro ='';
  fields = "exercicio.ano, empenho.exercicio.ano, numeroCadastro.numero, data, valor, empenho.id, restoPagar, especificacao";
  //fields = "exercicio.ano";
  arquivoDados.escrever("/");
  arquivoDados.novaLinha();
  arquivoDados.escrever('Dados_Liquidacoes_Ant');
  arquivoDados.novaLinha();
  arquivoDados.escrever('Ano;AnoEmpenho;LiquidacaoAnt;EmpenhoAnt;Valor;Data;Historico;NroLiquidacaoAnterior;Operacao');
  
  arquivoDados.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    se (dado.exercicioEmpenho < dado.exercicio){
      dadosExcluir = dado.exercicio + ";"
      dadosExcluir += dado.exercicioEmpenho + ";"
      dadosExcluir += dado.codigo + ";"
      dadosExcluir += ";;;;;D";
  	  arquivoDados.escrever(dadosExcluir);
  	  arquivoDados.novaLinha();
    }
  }
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    //filtro = filtroDados + " and estadoCadastro.prontoOuEmConversao = true and restoPagar = true"; // OCORRE ERRO AO FILTRAR POR "restoPagar = true"
    filtro = filtroDados + " and estadoCadastro.prontoOuEmConversao = true";
    liquidacoesEmpenhos = liquidacoesEmpenhosDados.busca(criterio: filtro, campos: fields);
    percorrer(liquidacoesEmpenhos){item ->
      se (Numeros.numero(""+item.empenho.exercicio.ano) < Numeros.numero(""+item.exercicio.ano)) { // OCORRE ERRO AO FILTRAR POR "restoPagar = true"
        arquivoDados.escrever(item.exercicio.ano + ";"); //Ano
        arquivoDados.escrever(item.empenho.exercicio.ano + ";"); //AnoEmpenho
        arquivoDados.escrever(item.id + ";"); //LiquidacaoAnt
        arquivoDados.escrever(item.empenho.id + ";"); //EmpenhoAnt
        arquivoDados.escrever(Numeros.arredonda(item.valor, 2) + ";"); //Valor
        arquivoDados.escrever(item.data.formatar('yyyy-MM-dd') + ";"); //Data
        especificacao = item.especificacao;
        especificacao = especificacao.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","")
        .substituir("’","'");
        especificacao = Caracteres.esquerda(especificacao,50);
        
        try{
          arquivoDados.escrever(especificacao + ";"); //Historico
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
              especificacao = especificacao.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
              try{                    
                   arquivoDados.escrever(especificacao + ";"); //Historico  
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
       
        arquivoDados.escrever(item.numeroCadastro.numero + ";"); //NroLiquidacaoAnterior
        arquivoDados.escrever("I"); //Operacao
        arquivoDados.novaLinha();
      }
    }
  }
  Resultado.arquivo(arquivoDados);
}
retornar arquivoDados;
