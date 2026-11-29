dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

retiraCaracteresEspeciais = { texto ->
  ret = "";
  ret += texto;
  ret = ret.substituir("|","")
  .substituir(",","")
  .substituir("´´","")
  .substituir("º","")
  .substituir(";","")
  .substituir("\n","")
  .substituir("–","-")
  .substituir("“","'")
  .substituir("”","'")
  .substituir("\r","")
  .substituir("’","'")
  .substituir("...",".")
  .substituir("..",".")
  .substituir("‘","'")
  .substituir("•", "")
  .substituir("¿","");
  retornar ret;
}
buscaTipo = { tipo ->
  ret = ""
  se(tipo == "NOTA_FISCAL" || tipo == "CUPOM_FISCAL"){
    ret = "1";
  } senao {
    se(tipo == "RECIBO"){
      ret = "2";
    } senao {
      se(tipo == "BILHETE_PASSAGEM"){
        ret = "3";
      } senao {
        se(tipo == "OUTROS" || tipo == "SENTENCA_JUDICIAL"){
          ret = "6";
        } senao {
          se(tipo == "CONHECIMENTO"){
            ret = "9";
          } senao {
            se(tipo == "GUIA_RECOLHIMENTO"){
              ret = "10";
            } senao {
              se(tipo == "FATURA"){
                ret = "12";
              }
            }
          }
        }
      }
    }
  }
  retornar ret;
}
params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'COMPROVANTE_LIQUIDACAO'",
          campoId: "id",
          campoEntidade: "comprovanteVinculo.entidade.id",
          campoData: "liquidacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'COMPROVANTE'",
          campoId: "comprovanteVinculo.comprovante.id",
          campoEntidade: "comprovanteVinculo.entidade.id",
          campoData: ""
         ];
retornoComprovante = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
dadosTransparenciaInserirComprovante = retornoComprovante.inserir;
existeDadosComprovante = retornoComprovante.existeDados;

se (existeDadosComprovante == true) {
  totalItens = 0;
  dadosTransparenciaInserir.each{
    totalItens++;
  }
  dadosTransparenciaInserirComprovante.each{ item, valor ->
    totalItens++;
    dadosTransparenciaInserir[totalItens] = valor + " and liquidacao.data >= "+dataPrimeiroEnvio;
  }
}

escreverDoctosFiscais = Arquivo.novo("dados_dctos_fiscais.txt", 'txt', [encoding: 'iso-8859-1' ])
se (existeDados == true || existeDadosComprovante == true) {
  escreverCabecalho = ""
  escreverCabecalho +="Exercicio;NumDoDocumento;TipodeDoctoFiscal;NumDoDoctoFiscal;TipoDocto;EmitenteDoDocto;TipodePessoa;NmDoCnpjCpf;NomeDoDoctoFiscal;Eletronica;ChaveDeAcesso;"+
        "DtDeEmissao;DtDaLiquidacao;DtDoVencimento;VlDoDoctoFiscal;VlDoICMSDestacado;VlDoICMSRetido;VlDoISSDestacado;VlDoINSSDestacado;NumDaSerieDaNF;SubserieDaNF;"+
        "DtDeSaida;HrDeSaida;DtDoRetorno;HrDoRetorno;TipoDeDiaria;QtdeDiaria;TipoDoctoDoPagto;NumDoDocto;EmissaoDoDocto;NomeDoFuncionario;Cargo;"+
        "OrigemDaViagem;DestinoDaViagem;VeiculoUtilizar;Justificativa;HistoricoDoDoctoFiscal;LinkNotaFiscalEletronica;Operacao"
  
  escreverDoctosFiscais.escrever("/")
  escreverDoctosFiscais.novaLinha()
  escreverDoctosFiscais.escrever("Dados_Dctos_Fiscais")
  escreverDoctosFiscais.novaLinha()
  escreverDoctosFiscais.escrever(escreverCabecalho)
  escreverDoctosFiscais.novaLinha()
  
  dadosTransparenciaExcluir.each{ k, dado ->  
        dadosExcluir = dado.exercicio + ";"
        dadosExcluir += dado.idLiquidacao + ";"
        dadosExcluir += buscaTipo(dado.tipoComprovante) + ";"
        dadosExcluir += retiraCaracteresEspeciais(dado.numeroComprovante) + ";"
        dadosExcluir += "L;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;D"
  		escreverDoctosFiscais.escrever(dadosExcluir);
    	escreverDoctosFiscais.novaLinha();
  }
  
  dadosTransparenciaInserir.each{ k, filtroDados -> 
    doctosFiscais = Dados.contabilidade.v1.comprovantesLiquidacoes;
    camposDoctosFiscais  = "id,liquidacao.exercicio.ano,comprovanteVinculo.comprovante.data,comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf,comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj,";
    camposDoctosFiscais += "comprovanteVinculo.entidade.id,comprovanteVinculo.comprovante.credor.id,comprovanteVinculo.comprovante.credor.nome,comprovanteVinculo.comprovante.numero,";
    camposDoctosFiscais += "comprovanteVinculo.comprovante.tipo.tipoPadrao,comprovanteVinculo.comprovante.valor,comprovanteVinculo.comprovante.credor.credorFisica,"+
      "comprovanteVinculo.comprovante.credor.credorJuridica ,comprovanteVinculo.comprovante.id,comprovanteVinculo.comprovante.codigoValidacao,comprovanteVinculo.comprovante.serie,";
    camposDoctosFiscais += "liquidacao.data,liquidacao.estadoCadastro.prontoOuEmConversao, liquidacao.empenho.credor.tipo, liquidacao.id, comprovanteVinculo.comprovante.finalidade,";
    camposDoctosFiscais += "comprovanteVinculo.comprovante.linkDanfe, liquidacao.empenho.exercicio.ano";

    //criterioDoctosFiscaisIncluir = "$dadosInserir";
    /* 
    Observações sobre este arquivo
    1 - Temos que tratar o campo tipo documento, visto que o documento fiscal pode ser vinculado a varios cadastros dentro do sistema desktop;
    Hoje vamos gerar parar cocal do sul apenas a liquidação.
    */
    
    percorrer(doctosFiscais.busca(campos:camposDoctosFiscais,criterio:filtroDados+" and liquidacao.estadoCadastro.prontoOuEmConversao = true")){ 
      
      /*//Remove a duplicidade dos documemtos fiscais
      se(mapId[item.id]){
        continuar()
      }senao{
        mapId[item.id] = true
      }
      */
      
      /*TRATAMENTO DOS DADOS*/
      codTipoDoc = "";
      tipoPessoa = "";
      cnpjCpf = "";
      urlBase = "http://www.nfe.fazenda.gov.br/portal/consultaRecaptcha.aspx?tipoConsulta=completa&tipoConteudo=7PhJ+gAVw2g=&nfe="
      codigoValidacao = "";
      linkDanfe = "";
      codigoValidacao = retiraCaracteresEspeciais(item.comprovanteVinculo.comprovante.codigoValidacao).substituir(" ","");
      linkDanfe = item.comprovanteVinculo.comprovante.linkDanfe;


      // tipo de documento fiscal
      codTipoDoc = buscaTipo(item.comprovanteVinculo.comprovante.tipo.tipoPadrao);
      //Tipo pessoa
      se(item.liquidacao.empenho.credor.tipo == "FISICA"){
        tipoPessoa = "F;";
      }senao{
        tipoPessoa = "J;";
      }
      // CNPJ ou CPF
      
      se(tipoPessoa == "F;"){
        cnpjCpf = item.comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf+";";
      }senao{
        cnpjCpf = item.comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj+";";
      }
      gerarDoctosFiscais = "";
      
      /* COMPOSIÇÃO DO ARQUIVO */ 
      gerarDoctosFiscais += item.liquidacao.exercicio.ano + ";" //Ano do Exericicio
      gerarDoctosFiscais += item.liquidacao.id + ";" //Número da liquidação
      
      // @CON-40186: ALTERADO PARA GERAR O TIPO 'M', QUANDO TIVER LINK DO COMPROVANTE. REGRA PARA EXIBIÇÃO NO TRANSPARÊNCIA
      //gerarDoctosFiscais += (codTipoDoc == "1" && (linkDanfe != "" || codigoValidacao != "" ) ? "M" : codTipoDoc)+";" //Código do tipo de documento fiscal
      gerarDoctosFiscais += codTipoDoc+";" //Código do tipo de documento fiscal
      
      gerarDoctosFiscais += Caracteres.esquerda(retiraCaracteresEspeciais(item.comprovanteVinculo.comprovante.numero),16) + ";" //Número do documento fiscal 
      gerarDoctosFiscais += (item.liquidacao.empenho.exercicio.ano == item.liquidacao.exercicio.ano ? "L" : "A") + ";" //Tipo do documento (alterado CON-53597)
      
      nomeCredor = retiraCaracteresEspeciais(item.comprovanteVinculo.comprovante.credor.nome)
      gerarDoctosFiscais += Caracteres.esquerda(nomeCredor,40) + ";" //emitente
      
      gerarDoctosFiscais += tipoPessoa // pessoal fisica ou juridica
      gerarDoctosFiscais += cnpjCpf // cnpj ou cpf do emitente

      descricao = retiraCaracteresEspeciais(item.comprovanteVinculo.comprovante.tipo.descricao)
      
      gerarDoctosFiscais += Caracteres.esquerda(descricao,20) + ";" // nome do documento fiscal
      gerarDoctosFiscais += (codTipoDoc == "1" && (linkDanfe != "" || codigoValidacao != "" ) ? "M" : "")+";" // tipo de nota fiscal MTRSF-3585

      gerarDoctosFiscais += codigoValidacao + ";" // Número de autenticação do documento fiscal
      gerarDoctosFiscais += item.comprovanteVinculo.comprovante.data.formatar('yyyy-MM-dd') + ";" // data da emissão
      gerarDoctosFiscais += item.liquidacao.data.formatar('yyyy-MM-dd')+";" // data liquidacao
      gerarDoctosFiscais += ";" // data vencimento
      gerarDoctosFiscais += Numeros.arredonda(item.comprovanteVinculo.comprovante.valor, 2) +";" // valor do comprovante
      gerarDoctosFiscais += ";" // Valor do icms destacado
      gerarDoctosFiscais += ";" // Valor do icms retido
      gerarDoctosFiscais += ";" // Valor do iss d estacado
      gerarDoctosFiscais += ";" // Valor do inss destacado
      gerarDoctosFiscais += Caracteres.esquerda(item.comprovanteVinculo.comprovante.serie,3)+";"
      gerarDoctosFiscais += ";" // Subsérie da nota fiscal
      gerarDoctosFiscais += ";" //  Data de saída
      gerarDoctosFiscais += ";" //  Hora de saída
      gerarDoctosFiscais += ";" //  Data de retorno
      gerarDoctosFiscais += ";" //  Hora de retorno
      gerarDoctosFiscais += ";" //  Tipo da Diária
      gerarDoctosFiscais += ";" //  Quantidade   
      gerarDoctosFiscais += "0;" // Tipo de documento utilizado no pagamento - 0-Nenhum
      gerarDoctosFiscais += ";" // Número do documento utilizado no pagamento
      gerarDoctosFiscais += ";" // Data de emissão do documento
      gerarDoctosFiscais += ";" // Nome do funcionário
      gerarDoctosFiscais += ";" // Cargo do funcionário
      gerarDoctosFiscais += ";" // Origem da viagem
      gerarDoctosFiscais += ";" // Destino da viagem
      gerarDoctosFiscais += ";" // Veículo à utilizar
      gerarDoctosFiscais += Caracteres.esquerda(retiraCaracteresEspeciais(item.comprovanteVinculo.comprovante.finalidade),255) + ";" // Justificativa a respeito da devolução de saldo
      gerarDoctosFiscais += ";" // Histórico
      
      // @CON-40186: ALTERADO PARA GERAR O LINK DO COMPROVANTE. QUANDO NÃO TIVER LINK INFORMADO, É CRIADO COM BASE NO CODIGO DE VALIDACAO
      gerarDoctosFiscais += (linkDanfe != "" ? linkDanfe : (codigoValidacao != "" ? ( urlBase + codigoValidacao) : "") )  + ";" // Link para consulta da nota fiscal eletrônica
      gerarDoctosFiscais += "I" // Oparação de inserção
      try{
         escreverDoctosFiscais.escrever(gerarDoctosFiscais)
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
             gerarDoctosFiscais = gerarDoctosFiscais.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                    
                  escreverDoctosFiscais.escrever(gerarDoctosFiscais)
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
      escreverDoctosFiscais.novaLinha()
    }
  }
  Resultado.arquivo(escreverDoctosFiscais)
}
retornar escreverDoctosFiscais