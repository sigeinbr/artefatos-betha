dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade
empenhosDados = Dados.contabilidade.v1.empenhos
def anoPrimeiroEnvio = dataPrimeiroEnvio.esquerda(4).toInteger()
def anoAtual = dataPrimeiroEnvio.esquerda(4).toInteger()

def mapComplemento = [:]
for(ano in anoPrimeiroEnvio..anoAtual){
  def filtroComplementosEmpenhos = "entidade.id = $entidade and exercicio.ano = $ano"
  def fonteComplementosEmpenhos = Dados.contabilidade.v1.complementosEmpenhos.busca(
      criterio: filtroComplementosEmpenhos,
      campos: "valor, data, empenho(id)"
  )
  for(empenho_complemento in fonteComplementosEmpenhos) { 
      if(mapComplemento[empenho_complemento.empenho.id]){
          mapComplemento[empenho_complemento.empenho.id].put(
              'vlTotal' , mapComplemento[empenho_complemento.empenho.id].vlTotal + empenho_complemento.valor
          )
      }else{
          mapComplemento[empenho_complemento.empenho.id] = [vlTotal : empenho_complemento.valor]
      }
  }
}

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'EMPENHO'",
          campoId: "id",
          campoEntidade: "entidade.id",
          campoData: "data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;




arquivoEmpenho = Arquivo.novo('empenho.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  filtro ='';
  filtro = filtro + "entidade.id = " + entidade + " and numeroCadastro.numero > 0 "
  
  arquivoEmpenho.escrever("/");
  arquivoEmpenho.novaLinha();
  arquivoEmpenho.escrever('Dados_Empenhos');
  arquivoEmpenho.novaLinha();
  arquivoEmpenho.escrever('Ano;Empenho;Data;Valor;Credor;Nome_Credor;Contrato;Poder;despesa;' +
                          'recurso;aplic_recurso;pessoal;convenio;elemento;Proc_Licit;Tipo_Proc_Licit;'+
                          'Justif_Dispensa;Tipo_Empenho;Processo;Categoria;NumContrato;'+
                          'Data_Contrato;Historico;NroEmpenho;Classificacao;Operacao');
  arquivoEmpenho.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";"
    dadosExcluir += dado.codigo + ";"
    dadosExcluir += ";;;;;;;;;;;;;;;;;;;;;;;D"
  	arquivoEmpenho.escrever(dadosExcluir);
    arquivoEmpenho.novaLinha();
  }
  
  fields = "exercicio.ano, id, numeroCadastro.numero, data, valor, credor.id, credor.nome, "
  fields = fields + "divida.numero, precatorio.numero,precatorio.id,divida.id, marcadores, "
  fields = fields + "despesa.organograma.tipoAdministracao.poder, despesa.numero, despesa.id,"
  fields = fields + "recursoVinculo.recurso.numero, convenio.numeroConvenio, natureza.numero, "
  fields = fields + "processoAdministrativo.numeroProcesso, processoAdministrativo.formaContratacao,identificador,"
  fields = fields + "tipo, processoAdministrativo.numeroContratacao, processoAdministrativo.modalidade, especificacao,"
  fields = fields + "recursoVinculo.recurso.marcadores,contrato.numeroContratacao,processoAdministrativo.contrato.numeroContratacao"
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    
    filtro = filtroDados + " and estadoCadastro.prontoOuEmConversao = true";
    empenhos = empenhosDados.busca(criterio: filtro, campos: fields)
    percorrer(empenhos){item ->
      arquivoEmpenho.escrever(item.exercicio.ano + ";");  //Ano
      
      arquivoEmpenho.escrever(item.id + ";");  //Empenho // numeroCadastro.numero
      
      arquivoEmpenho.escrever(item.data.formatar('yyyy-MM-dd') + ";"); //Data
      def vlEmpenho = item.valor;
      if(mapComplemento[item.id]) vlEmpenho += mapComplemento[item.id].vlTotal ;
      arquivoEmpenho.escrever(vlEmpenho + ";");  //Valor
      se(item.identificador == "DIVIDA" || item.identificador == "PRECATORIO" ){
        arquivoEmpenho.escrever(";");  //Credor
        arquivoEmpenho.escrever(";");  //Nome_Credor
      }senao{
        arquivoEmpenho.escrever((item.credor.id+1000000) + ";");  //Credor
        nomeCredor = item.credor.nome;
        nomeCredor = nomeCredor.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-");
        nomeCredor = Caracteres.esquerda(nomeCredor,50);
        arquivoEmpenho.escrever( nomeCredor + ";");  //Nome_Credor
      }
      se(item.divida.numero.tamanho > 0) {
        arquivoEmpenho.escrever(Caracteres.esquerda(""+item.divida.id,10) + ";")  //Contrato
      } senao {
        se(item.precatorio.numero.tamanho > 0){
          baseCalculo = 9;
          tamanhoId   = Caracteres.tamanho(""+item.precatorio.id);
          qntZeros    = Caracteres.repetir("0",(baseCalculo-tamanhoId));
          idPrecatorio = "1"+qntZeros+item.precatorio.id;
          arquivoEmpenho.escrever(idPrecatorio + ";");  //Contrato de Precatório
        }senao{
          arquivoEmpenho.escrever(";");
        }
      }
      poder = item.despesa.organograma.tipoAdministracao.poder
      se(poder.tamanho == 0) { 
        arquivoEmpenho.escrever("E;")
      } senao {
        arquivoEmpenho.escrever(Caracteres.esquerda(poder,1) + ";");  //Poder
      }
      arquivoEmpenho.escrever(item.despesa.id + ";");  //despesa --->>>>>//  despesa.numero
      arquivoEmpenho.escrever(item.recursoVinculo.recurso.numero.take(19) + ";");  //recurso
      arquivoEmpenho.escrever(";");  //aplic_recurso
      se(Caracteres.esquerda(item.natureza.numero,2) == "31") {  //pessoal
        arquivoEmpenho.escrever("S;")
      } senao {
        arquivoEmpenho.escrever("N;")
      }
      arquivoEmpenho.escrever(Caracteres.esquerda(item.convenio.numeroConvenio,16) + ";");  //convenio
      arquivoEmpenho.escrever(item.natureza.numero + ";");  //elemento
      se(item.processoAdministrativo.numeroContratacao == 0 || item.processoAdministrativo.numeroContratacao == null ) {
        arquivoEmpenho.escrever(";")
      } senao {
        arquivoEmpenho.escrever(item.processoAdministrativo.numeroContratacao + ";");  //Proc_Licit NUMERO LICITACAO
      }
      se(item.processoAdministrativo.modalidade.tamanho == 0) { // *** numeroProcesso
        arquivoEmpenho.escrever("Outras Modalidades/Não Aplicável;")
      } senao {  
        arquivoEmpenho.escrever(Caracteres.esquerda(item.processoAdministrativo.modalidade, 40) + ";");  //Tipo_Proc_Licit *** numeroProcesso
      }
      arquivoEmpenho.escrever(";");  //Justif_Dispensa
      tipo = Caracteres.capitaliza(""+item.tipo)
      se(tipo == "Ordinario") { tipo = "Ordinário" }
      arquivoEmpenho.escrever(tipo + ";");  //Tipo_Empenho
      se(item.processoAdministrativo.numeroProcesso == 0 || item.processoAdministrativo.numeroProcesso == 999999) {
        arquivoEmpenho.escrever(";")
      } senao {
        arquivoEmpenho.escrever(item.processoAdministrativo.numeroProcesso + ";");  //Processo
      }
      arquivoEmpenho.escrever(";");  //Categoria
      se(item.processoAdministrativo.contrato.numeroContratacao == 0) {
        se(item.contrato.numeroContratacao > 0){
          arquivoEmpenho.escrever(item.contrato.numeroContratacao + ";");
        }senao{
          arquivoEmpenho.escrever(";")
        }
      } senao {
          arquivoEmpenho.escrever(item.processoAdministrativo.contrato.numeroContratacao + ";");  //NumContrato
      }
      arquivoEmpenho.escrever(";");  //Data_Contrato
      especificacao = item.especificacao;
      especificacao = especificacao.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","")
      	.substituir("’","'").substituir("...",".").substituir("..",".").replaceAll("•", "").substituir("¿","").substituir("—","-");
      
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('4peL', 'UTF-8').texto(),'').replace(BaseCodec.padrao64().decodifica('4bq8', 'UTF-8').texto(),'E');    
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('QcyB', 'UTF-8').texto(),'Á').replace(BaseCodec.padrao64().decodifica('VcyB', 'UTF-8').texto(),'Ú');
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('Q8yn', 'UTF-8').texto(),'Ç').replace(BaseCodec.padrao64().decodifica('QcyD', 'UTF-8').texto(),'Ã');
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('RcyB', 'UTF-8').texto(),'É').replace(BaseCodec.padrao64().decodifica('xZQ=', 'UTF-8').texto(),'R');
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('zpw=', 'UTF-8').texto(),'M').replace(BaseCodec.padrao64().decodifica('LA==', 'UTF-8').texto(),',');
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('IOKAi+KAiw==', 'UTF-8').texto(),' ').replace(BaseCodec.padrao64().decodifica('IOKAiw==', 'UTF-8').texto(),' ');
      especificacao = especificacao.replace(BaseCodec.padrao64().decodifica('zIE=', 'UTF-8').texto(),' ').replace(BaseCodec.padrao64().decodifica('zIM=', 'UTF-8').texto(),' ')
      
      try{
         arquivoEmpenho.escrever(especificacao + ";");  //Historico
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
                  arquivoEmpenho.escrever(especificacao + ";");  //Historico  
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
      
      arquivoEmpenho.escrever(item.numeroCadastro.numero + ";");  //NroEmpenho
      marcador = item.marcadores?:item.recursoVinculo.recurso.marcadores
      if (marcador.expressao(~/COVID-19/).encontrouPadrao()){
        arquivoEmpenho.escrever("COVID;");
      }else{
         arquivoEmpenho.escrever(";");
      }
      arquivoEmpenho.escrever('I');  //Operacao
      arquivoEmpenho.novaLinha();
    }
  }  
  Resultado.arquivo(arquivoEmpenho);
}

retornar arquivoEmpenho