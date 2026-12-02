// Criação do arquivo
//  ---- O arquivo deve obedecer a codificação de caracteres ISO-8859-1

arq = Arquivo.novo('permissionaario.csv', 'csv', [encoding: 'iso-8859-1']);

// Variáveis

dataAtual = Datas.formatar(Datas.hoje(),'ddMMyyyy') 
dtRemessa = Datas.formatar(Datas.hoje(),'yyyyMM') 
tipo_permissionario = 'TAXISTA'
totalRegistros = 0

// Preechimento do Header
reg = '1'
uf = 'RJ'
cnpj = '29179454000153'
data_processamento = dataAtual
nr_notificacao = Caracteres.repetir("0",10)
nr_remessa = Caracteres.repetir("0", 4 - ("" + dtRemessa.toString().subTexto(0, 4)).tamanho()) + dtRemessa.toString().subTexto(0, 4)
lote = 1
nr_lote = Caracteres.repetir("0", 4 - ("" + lote.toString().subTexto(0, 4)).tamanho()) + lote.toString().subTexto(0, 4)
remessa_correcao = Caracteres.repetir("0",4)
lote_correcao = Caracteres.repetir("0",6)
verso_leiaute = '100'
nome_leiaute = 'ATSEPER'
espaco = Caracteres.repetir(" ",167)

arq.escrever(reg + uf + cnpj + data_processamento + nr_notificacao + nr_remessa + lote + nr_lote + remessa_correcao + lote_correcao + verso_leiaute + nome_leiaute + espaco)
arq.novaLinha()

// Preenchimento da estrutura do detalhe

fonteAtividades = Dados.tributos.v2.economicos.atividades;
filtroAtividades = "atividade.id = 1294 and situacao = 'ATIVO'"
dadosAtividades = fonteAtividades.busca(criterio: filtroAtividades)

percorrer (dadosAtividades) { itemAtividades ->
	fonteEconomicos = Dados.tributos.v2.economicos;
	filtroEconomicos = "id = $itemAtividades.idEconomico"
	dadosEconomicos = fonteEconomicos.busca(criterio: filtroEconomicos)

	percorrer (dadosEconomicos) { itemEconomicos ->
      // Ignora contribuintes sem CPF/CNPJ preenchido
      docContribuinte = itemEconomicos.contribuinte.cpfCnpj ? itemEconomicos.contribuinte.cpfCnpj.toString().trim() : ''

      se (docContribuinte && itemEconomicos.contribuinte.tipoPessoa.valor == 'FISICA'){
      	registro = '2'
        tipo_pessoa = 'F'
        cpf_cnpj = Caracteres.repetir("0", 14 - ("" + docContribuinte.subTexto(0, 14)).tamanho()) + docContribuinte.subTexto(0, 14)
      	nome = itemEconomicos.contribuinte.nome.toString() + Caracteres.repetir(" ", 100 - ("" + itemEconomicos.contribuinte.nome.toString()).tamanho())
        data_permissao =  '01012024'
      	data_validade = '31122026'
        tipo_perm =  tipo_permissionario.toString() + Caracteres.repetir(" ", 100 - ("" + tipo_permissionario.toString()).tamanho())
      	arq.escrever(registro + tipo_pessoa + cpf_cnpj + nome + data_permissao + data_validade + tipo_perm)
		arq.novaLinha()
        totalRegistros = totalRegistros + 1
	}
  }   
}


// Estrutura do Trailer

registro_trailer = '9'
total_permissionario = Caracteres.repetir("0", 9 - ("" + totalRegistros.toString().subTexto(0, 9)).tamanho()) + totalRegistros.toString().subTexto(0, 9)
checksum = Caracteres.repetir(" ",32)
espaco_trailer = Caracteres.repetir(" ",190)

arq.escrever(registro_trailer + total_permissionario + checksum + espaco_trailer)
  
Resultado.arquivo(arq, 'Permissionarios.txt', 'TSE_Permissionarios');