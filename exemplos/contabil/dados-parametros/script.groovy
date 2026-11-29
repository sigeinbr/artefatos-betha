identificaParametros = Dados.contabilidade.v1.parametrosOrcamentarios
nivelNaturezaDespesaDados = Dados.contabilidade.v1.nivelNaturezaDespesa
nivelNaturezaReceitaDados = Dados.contabilidade.v1.nivelNaturezaReceita
idConfigNaturDespesa = " "
idConfigNaturReceita = " "
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);


arquivoNatureza = Arquivo.novo('cadastroParametros.txt', 'txt', [encoding: 'iso-8859-1' ]);
arquivoNatureza.escrever("/");
arquivoNatureza.novaLinha();
arquivoNatureza.escrever('dados_parametros');
arquivoNatureza.novaLinha();
arquivoNatureza.escrever('Exercicio;MascaraElemento;MascaraRubrica;Operacao');
arquivoNatureza.novaLinha();

percorrer(identificaParametros.busca(campos:"id, exercicio.ano, configNaturezaDespesa.id,configNaturezaReceita.id", criterio:"exercicio.ano >="+ ano + " and configFuncional.id > 0")){ 

  idConfigNaturDespesa = item.configNaturezaDespesa.id  
  idConfigNaturReceita = item.configNaturezaReceita.id
  configAno = item.exercicio.ano
  fields = "nivel,digitos,separador";
  
  mascaraDespesa = "";
  criterios2 = Criterio.onde("configuracao.id").igual(idConfigNaturDespesa)
  nivelNaturezaDespesa = nivelNaturezaDespesaDados.busca(criterio: criterios2, campos: fields,ordenacao:"nivel");
  percorrer(nivelNaturezaDespesa){nivel ->  
    mascaraDespesa = mascaraDespesa + nivel.separador + Caracteres.repetir("#", nivel.digitos);
    //imprimir "nivel.nivel: "+nivel.nivel + " nivel.digitos: "+nivel.digitos+ " nivel.separador: "+nivel.separador + " -> "+mascaraDespesa;
  }
  
  mascaraReceita = "";
  criterios3 = Criterio.onde("configuracao.id").igual(idConfigNaturReceita);
  nivelNaturezaReceita = nivelNaturezaReceitaDados.busca(criterio: criterios3, campos: fields,ordenacao:"nivel");
  percorrer(nivelNaturezaReceita){nivel ->
    mascaraReceita = mascaraReceita + nivel.separador + Caracteres.repetir("#", nivel.digitos);
    //imprimir "nivel.nivel: "+nivel.nivel + " nivel.digitos: "+nivel.digitos+ " nivel.separador: "+nivel.separador + " -> "+mascaraReceita;
  }
  
  se(mascaraDespesa=="" || mascaraReceita=="") {
	continuar();
  }
  
  arquivoNatureza.escrever(configAno + ";");
  arquivoNatureza.escrever(mascaraDespesa + ";");
  arquivoNatureza.escrever("#."+mascaraReceita + ";");
  arquivoNatureza.escrever("I");
  arquivoNatureza.novaLinha();
}

Resultado.arquivo(arquivoNatureza);

retornar arquivoNatureza;