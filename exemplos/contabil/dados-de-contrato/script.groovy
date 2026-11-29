PrecatoriosDados = Dados.contabilidade.v1.precatorios
ContratosDados = Dados.contabilidade.v1.dividas
//entidade = 8521 // parametro da entidade a ser inserido 
entidade = "" + parametros.idEntidade
dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
ano = Caracteres.esquerda(dtPrimeiroEnvio,4);

filtro = "entidade.id = $entidade" ;
//filtro = filtro + " and exercicio.ano >= "+ ano

//criterios = Criterio.onde("entidade.id").igual(entidade) .e("exercicio.ano").igual(ano)
fields = "id,numero,credor.nome,credor.tipo,credor.credorFisica.pessoaFisica.cpf,credor.credorJuridica.pessoaJuridica.cnpj";
arquivoContratos = Arquivo.novo('cadastrocontratos.txt','txt', [encoding: 'iso-8859-1' ]);
arquivoContratos.escrever("/");
arquivoContratos.novaLinha();
arquivoContratos.escrever('Contratos');
arquivoContratos.novaLinha();
arquivoContratos.escrever('Contrato;Nome;NatJuridica;CpfCnpj');
arquivoContratos.novaLinha();

cadastroContratos = ContratosDados.busca(criterio: filtro, campos: fields);

percorrer(cadastroContratos){item ->
  arquivoContratos.escrever(item.id + ";");
  arquivoContratos.escrever(Caracteres.esquerda(item.credor.nome,50) + ";");
  se(item.credor.tipo == "FISICA") {
    arquivoContratos.escrever("F"+";"+ Caracteres.esquerda(item.credor.credorFisica.pessoaFisica.cpf,14)) 
  }senao{
    arquivoContratos.escrever("J"+";"+ Caracteres.esquerda(item.credor.credorJuridica.pessoaJuridica.cnpj,14));
  }       
  arquivoContratos.novaLinha();
}
cadastroPrecatorios = PrecatoriosDados.busca(criterio: filtro, campos: fields);  
percorrer(cadastroPrecatorios){item ->
  baseCalculo = 9;
  tamanhoId   = Caracteres.tamanho(""+item.id);
  qntZeros    = Caracteres.repetir("0",(baseCalculo-tamanhoId));
  idPrecatorio = "1"+qntZeros+item.id;
  arquivoContratos.escrever(idPrecatorio + ";");
  arquivoContratos.escrever(Caracteres.esquerda(item.credor.nome,50) + ";");
  se(item.credor.tipo == "FISICA") {
    arquivoContratos.escrever("F"+";"+ Caracteres.esquerda(item.credor.credorFisica.pessoaFisica.cpf,14)) 
  }senao{
    arquivoContratos.escrever("J"+";"+ Caracteres.esquerda(item.credor.credorJuridica.pessoaJuridica.cnpj,14));
  }       
  arquivoContratos.novaLinha();
}

Resultado.arquivo(arquivoContratos);

retornar arquivoContratos; 