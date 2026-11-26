gerarArquivo = Arquivo.novo("bens.sql", 'txt', [encoding: 'iso-8859-1' ]);

fonteBens = Dados.patrimonio.v1.bens;

filtroBens = "entidade.id = 9317"

dadosBens = fonteBens.busca(criterio: filtroBens,campos: "id, numeroRegistro")

percorrer (dadosBens) { i ->
  
  i_chave_dsk2 = i.numeroRegistro;
  id_gerado = i.id;
  gerarArquivo.escrever("insert into bethadba.controle_migracao_registro(sistema,tipo_registro,hash_chave_dsk,descricao_tipo_reg,id_gerado,i_chave_dsk1,i_chave_dsk2) on existing update values(302,'bem',hash('302#&@bem#&@1#&@$i_chave_dsk2#&@','md5'),'Importado',$id_gerado,'1','$i_chave_dsk2');")
  gerarArquivo.novaLinha();
  
}
Resultado.arquivo(gerarArquivo);


