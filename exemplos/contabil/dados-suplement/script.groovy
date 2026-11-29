dhUltimoEnvio = "" + parametros.dataHoraControleEnvio;
dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
entidade = "" + parametros.idEntidade;

anoEnvio = Caracteres.esquerda(dhUltimoEnvio, 4);
anoEnvio = Numeros.numero(anoEnvio);

formataNumeroCredito = { numero -> 
  baseCalculo = 9;
  tamanhoId = Caracteres.tamanho(""+numero);
  qntZeros = Caracteres.repetir("0",(baseCalculo-tamanhoId));
  ret = "1"+qntZeros+numero;
  retornar ret;
}

identificaTipoAlteracao = { via -> 
  tipoAlteracao = "";
  se(via  == "ALTERACAO_CLASSIFICATORIA" || via  == "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR"){
    tipoAlteracao = "1";
  }
  se(via == "TRANSFERENCIAS_RECURSOS_ORCAMENTARIOS" || 
     via == "TRANSPOSICAO_RECURSOS_ORCAMENTARIOS" || 
     via == "REMANEJAMENTO_RECURSOS_ORCAMENTARIOS" || 
     via == "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_ESPECIAL" || 
     via == "REABERTURA_CREDITO_ADICIONAL_ESPECIAL" || 
     via == "ABERTURA_CREDITO_ADICIONAL_ESPECIAL" ){
    tipoAlteracao = "2";
  }
  se(via == "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_EXTRAORDINARIO" || 
     via == "REABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO" || 
     via == "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO" ){
    tipoAlteracao = "3";
  }
  retornar tipoAlteracao;
}

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'CREDITO_ORCAMENTARIO'",
          campoId: "id",
          campoEntidade: "despesa.entidade.id",
          campoData: "dataSancao"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

paramsOrigens = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'ORIGEM_CREDITO_ORCAMENTARIO'",
          campoId: "id",
          campoEntidade: "despesa.entidade.id",
          campoData: "creditoOrcamentario.dataSancao"
         ];
retornoOrigens = Scripts.ctb.transparencia.fly.dados.transparencia.executar(paramsOrigens).valor;
dadosTransparenciaInserirOrigens = retornoOrigens.inserir;
dadosTransparenciaExcluirOrigens = retornoOrigens.excluir;
existeDadosOrigens = retornoOrigens.existeDados;

escreverSuplement = Arquivo.novo("dados_suplement.txt", 'txt', [encoding: 'iso-8859-1']);
se (existeDados == true || existeDadosOrigens == true) {
     
  escreverSuplement.escrever("/");
  escreverSuplement.novaLinha();
  escreverSuplement.escrever("Dados_Suplement");
  escreverSuplement.novaLinha();
  escreverSuplement.escrever("Ano;Movimento;Despesa;Tipo;Valor;Data;TipoAlteracao;Operacao");
  escreverSuplement.novaLinha();
  
  // escrevendo as exclusões
  dadosTransparenciaExcluir.each{ k, dado ->  
    	dadosExcluir = dado.exercicio + ";";
    	dadosExcluir += formataNumeroCredito(dado.codigo) + ";";
    	dadosExcluir +=  ";;;;;D";
  	escreverSuplement.escrever(dadosExcluir);
    escreverSuplement.novaLinha();
  }
  
  dadosTransparenciaExcluirOrigens.each{ k, dado ->  
        dadosExcluir = dado.exercicio + ";";
        dadosExcluir +=  dado.codigo + ";";
        dadosExcluir +=  ";;;;;D";
  	escreverSuplement.escrever(dadosExcluir);
    escreverSuplement.novaLinha();
  }
  
  /**********************************
  Buscando os Creditos Orçamentários
  ***********************************/
  creditosOrcamentarios = Dados.contabilidade.v1.creditosOrcamentarios;
  campoCreditoOrcamentario  = "tipo,dataSancao,situacao,via,motivo,finalidade,valor,exercicio.ano,";
  campoCreditoOrcamentario += "despesa.id,despesa.numero";
  
  dadosTransparenciaInserir.each{ k, filtroDados ->
    percorrer(creditosOrcamentarios.busca(campos:campoCreditoOrcamentario,criterio:filtroDados)){ 
      se (item.tipo != "NAO_IDENTIFICADO"){  
        tipoAlteracao = identificaTipoAlteracao(item.via);
        exercicioAno = Datas.ano(item.dataSancao);
        arquivoSuplement  = exercicioAno + ";"; // ano
        arquivoSuplement += formataNumeroCredito(item.id) + ";"; // movto_supl, foi criado uma chave para que ele não fique iguais os id's de credito com od id's  de origens
        arquivoSuplement += item.despesa.id + ";"; // i_despesa
        arquivoSuplement += "1" + ";"; // tipo_movimento (adicionar,subtrair)
        arquivoSuplement += Numeros.arredonda(item.valor,2)+ ";"; // valor da credito
        arquivoSuplement += item.dataSancao.formatar('yyyy-MM-dd')+ ";"; // data
        arquivoSuplement += tipoAlteracao + ";"; // tipo_alteracao
        arquivoSuplement += "I" ; // operacao
        escreverSuplement.escrever(arquivoSuplement);
        escreverSuplement.novaLinha();
        arquivoSuplement = ""; 
      }
    }
  }
  /**********************************
  Buscando as Origens    
  ***********************************/
  origensCreditosOrcamentariosVinculos = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
  campoOrigens  = "id,valor,creditoOrcamentario.dataSancao,creditoOrcamentario.exercicio.ano,creditoOrcamentario.despesa.id,creditoOrcamentario.despesa.numero,tipo,motivo,";
  campoOrigens += "creditoOrcamentario.via,origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao, creditoOrcamentario.id,despesa.id,despesa.numero,despesa.entidade.id";

  dadosTransparenciaInserirOrigens.each{ k, filtroDados ->
    percorrer(origensCreditosOrcamentariosVinculos.busca(campos:campoOrigens,criterio:filtroDados)) {
      se (item.tipo != "NAO_IDENTIFICADO"){
        tipoAlteracao = identificaTipoAlteracao(item.creditoOrcamentario.via);
        exercicioAno = Datas.ano(item.creditoOrcamentario.dataSancao);
        arquivoSuplement  = exercicioAno + ";"; // ano
        arquivoSuplement += item.id + ";"; // movto_supl
        arquivoSuplement += item.despesa.id + ";"; // i_despesa
        arquivoSuplement += "2" + ";"; // tipo_movimento (adicionar,subtrair)
        arquivoSuplement += Numeros.arredonda(item.valor,2)+ ";"; // valor da origem
        arquivoSuplement += item.creditoOrcamentario.dataSancao.formatar('yyyy-MM-dd')+";"; // data
        arquivoSuplement += tipoAlteracao + ";"; // tipo_alteracao
        arquivoSuplement += "I" ; // operacao
        escreverSuplement.escrever(arquivoSuplement);
        escreverSuplement.novaLinha();
        arquivoSuplement ="";
      }
    }
  }
  Resultado.arquivo(escreverSuplement);
}
retornar escreverSuplement;

