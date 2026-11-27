esquema = [

	id: Esquema.inteiro,
	sequencial: Esquema.inteiro,
	dataCadastro: Esquema.data,
	situacao: Esquema.caracter,
	numeroCrc: Esquema.caracter,
	dataEmissao: Esquema.data,
	dataValidade: Esquema.data,
	dataCancelamento: Esquema.data,
	observacao: Esquema.caracter,
	fornecedor_pessoa_id: Esquema.inteiro,
	fornecedor_pessoa_cpfCnpj: Esquema.caracter,
	fornecedor_pessoa_nome: Esquema.caracter,
	fornecedor_porteEmpresa: Esquema.caracter,
	fornecedor_dataInclusao: Esquema.data,
	fornecedor_dataRegistro: Esquema.data,
	fornecedor_orgaoRegistroEmpresa: Esquema.caracter,
	fornecedor_numeroRegistro: Esquema.caracter,
	fornecedor_pessoa_inscricaoMunicipal: Esquema.inteiro,
	fornecedorDocumento_sequencial: Esquema.inteiro,
	fornecedorDocumento_responsavel: Esquema.caracter,
	fornecedorDocumento_dataAtualizacao: Esquema.data,
	fornecedor_optanteSimples: Esquema.caracter,
	fornecedor_responsavel_pessoa_nome: Esquema.caracter,
	fornecedor_pessoa_pessoaJuridica_inscricaoEstadual: Esquema.caracter,
	entidade_id: Esquema.inteiro,
	entidade_nome: Esquema.caracter,
	entidade_cnpj: Esquema.caracter,
	entidade_bairro: Esquema.caracter,
	entidade_endereco: Esquema.caracter,
	entidade_cep: Esquema.caracter,
	entidade_numero: Esquema.caracter,
	entidade_complemento: Esquema.caracter,
	entidade_telefone: Esquema.caracter,
	entidade_email: Esquema.caracter,
	entidade_site: Esquema.caracter,
	entidade_nomeEstado: Esquema.caracter,
	entidade_nomeMunicipio: Esquema.caracter,
	
	documento_dataValidade: Esquema.data,
	documento_dataEmissao: Esquema.data,
	documento_nroDocumento: Esquema.caracter,
	documento_id: Esquema.inteiro,
	tipoDocumento_descricao: Esquema.caracter,
	tipoDocumento_tipoCertidao: Esquema.caracter,
	tipoDocumento_validade: Esquema.inteiro,
	Documento_responsavel: Esquema.caracter,
  
	numero: Esquema.caracter,
	complemento: Esquema.caracter,
	cep: Esquema.caracter,
	municipio_nome: Esquema.caracter,
	bairro_nome: Esquema.caracter,
	logradouro_nome: Esquema.caracter,
	municipio_estado_uf: Esquema.caracter,
	municipio_estado_pais_nome: Esquema.caracter,
	
	numeroTelefone: Esquema.caracter,
	
	email: Esquema.caracter,
	
	listaSocios: Esquema.lista(Esquema.objeto([
		socio_fornecedor_pessoa_nome: Esquema.caracter
	])),
  localizacao: Esquema.caracter,
  RamoAtividadePrincipal: Esquema.caracter,
  RamoAtividade40 : Esquema.caracter,
  RamoAtividade41 : Esquema.caracter,
  RamoAtividade42 : Esquema.caracter,
  RamoAtividade43 : Esquema.caracter,
  RamoAtividade44 : Esquema.caracter,
  RamoAtividade45 : Esquema.caracter,
  RamoAtividade46 : Esquema.caracter,
  RamoAtividade47 : Esquema.caracter,
  RamoAtividade48 : Esquema.caracter,
  RamoAtividade49 : Esquema.caracter,
  RamoAtividade50 : Esquema.caracter,
  RamoAtividade51 : Esquema.caracter,
  RamoAtividade52 : Esquema.caracter,
  RamoAtividade53 : Esquema.caracter,
  RamoAtividade54 : Esquema.caracter,
  RamoAtividade55 : Esquema.caracter,
  RamoAtividade56 : Esquema.caracter,
  RamoAtividade57 : Esquema.caracter,
  RamoAtividade58 : Esquema.caracter,
  RamoAtividade59 : Esquema.caracter,
  RamoAtividade60 : Esquema.caracter,
  RamoAtividade61 : Esquema.caracter,
  RamoAtividade62 : Esquema.caracter,
  RamoAtividade63 : Esquema.caracter
  
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos*/
p_entidadeId  = parametros.p_entidadeId.selecionado.valor?:nulo;
p_fornecedorId  = parametros.p_fornecedorId.selecionado.valor?:nulo
//novo parametro
p_num_crc = parametros.p_num_crc.valor?:nulo;
p_sequencial = parametros.p_sequencial.valor?:nulo;

/*Percorrer conforme parâmetros*/
bFornecedorCRC = Dados.compras.v1.fornecedores.crc;

/*Configura as variáveis advindas de parâmetros de seleçao múltipla*/

/*se(p_entidadeId) {
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
}*/

/*Define os campos extraídos da fonte*/

criteriosCRC = "fornecedor.id = $p_fornecedorId and entidade.id = $p_entidadeId";

se(p_num_crc != nulo){
criteriosCRC += " and numeroCrc = $p_num_crc"
}


camposCRC = "sequencial, dataCadastro, situacao, numeroCrc, dataEmissao, dataValidade, dataCancelamento, observacao, fornecedor(id,pessoa(id, cpfCnpj, nome, inscricaoMunicipal,pessoaJuridica(inscricaoEstadual)), porteEmpresa, dataInclusao, dataRegistro, orgaoRegistroEmpresa, numeroRegistro, optanteSimples, responsavel(pessoa(nome))), fornecedorDocumento(sequencial, responsavel, dataAtualizacao), entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio)";

listaSocios = [];
	percorrer(bFornecedorCRC.busca(criterio: criteriosCRC, campos: camposCRC)) {bFornecedorCRC ->
	
		id = bFornecedorCRC.id?:0;
		sequencial = bFornecedorCRC.sequencial?:0;
		dataCadastro = bFornecedorCRC.dataCadastro?:"";
		situacao = bFornecedorCRC.situacao?:"";
		numeroCrc = bFornecedorCRC.numeroCrc?:"";
		dataEmissao = bFornecedorCRC.dataEmissao?:"";
		dataValidade = bFornecedorCRC.dataValidade?:"";
		dataCancelamento = bFornecedorCRC.dataCancelamento?:"";
		observacao = bFornecedorCRC.observacao?:"";
		fornecedor_pessoa_id = bFornecedorCRC.fornecedor.pessoa.id?:0;
		fornecedor_pessoa_cpfCnpj = bFornecedorCRC.fornecedor.pessoa.cpfCnpj?:"";
		fornecedor_pessoa_nome = bFornecedorCRC.fornecedor.pessoa.nome?:"";
		fornecedor_porteEmpresa = bFornecedorCRC.fornecedor.porteEmpresa?:"";
		fornecedor_dataInclusao = bFornecedorCRC.fornecedor.dataInclusao?:"";
		fornecedor_dataRegistro = bFornecedorCRC.fornecedor.dataRegistro?:"";
		fornecedor_orgaoRegistroEmpresa = bFornecedorCRC.fornecedor.orgaoRegistroEmpresa?:"";
		fornecedor_numeroRegistro = bFornecedorCRC.fornecedor.numeroRegistro?:"";
		fornecedor_pessoa_inscricaoMunicipal = bFornecedorCRC.fornecedor.pessoa.inscricaoMunicipal?:0;
		fornecedorDocumento_sequencial = bFornecedorCRC.fornecedorDocumento.sequencial?:0;
		fornecedorDocumento_responsavel = bFornecedorCRC.fornecedorDocumento.responsavel?:"";
		fornecedorDocumento_dataAtualizacao = bFornecedorCRC.fornecedorDocumento.dataAtualizacao?:"";
		fornecedor_optanteSimples = bFornecedorCRC.fornecedor.optanteSimples?:"";
		fornecedor_responsavel_pessoa_nome = bFornecedorCRC.fornecedor.responsavel.pessoa.nome?:"";
		fornecedor_pessoa_pessoaJuridica_inscricaoEstadual = bFornecedorCRC.fornecedor.pessoa.pessoaJuridica.inscricaoEstadual?:"";
		
		entidade_id = bFornecedorCRC?.entidade?.id?:"";
		entidade_nome = bFornecedorCRC?.entidade?.nome?:"";
		entidade_cnpj = bFornecedorCRC?.entidade?.cnpj?:"";
		entidade_bairro = bFornecedorCRC?.entidade?.bairro?:"";
		entidade_endereco = bFornecedorCRC?.entidade?.endereco?:"";
		entidade_cep = bFornecedorCRC?.entidade?.cep?:"";
		entidade_numero = bFornecedorCRC?.entidade?.numero?:"";
		entidade_complemento = bFornecedorCRC?.entidade?.complemento?:"";
		entidade_telefone = bFornecedorCRC?.entidade?.telefone?:"";
		entidade_email = bFornecedorCRC?.entidade?.email?:"";
		entidade_site = bFornecedorCRC?.entidade?.site?:"";
		entidade_nomeEstado = bFornecedorCRC?.entidade?.nomeEstado?:"";
		entidade_nomeMunicipio = bFornecedorCRC?.entidade?.nomeMunicipio?:"";
		
		
		idFornecAux = bFornecedorCRC.fornecedor.id?:0;
		idPessoaAux = bFornecedorCRC.fornecedor.pessoa.id?:0;
      
		/*--------------------------------------------------------------------------------------------------------*/
      
       listaDocumento = [];
       mapaDocumentos = [:];
		bFornecedorDocumentoItem = Dados.compras.v1.fornecedorDocumentosItem;
		
		criteriosDocumentoItem = "fornecedor.id = $idFornecAux";
		camposDocumentoItem = "fornecedorDocumento.responsavel, fornecedorDocumento.sequencial, dataValidade, dataEmissao, nroDocumento, id, tipoDocumento(descricao, certidao, tipoCertidao, validade)";
		
		percorrer(bFornecedorDocumentoItem.busca(criterio: criteriosDocumentoItem, campos: camposDocumentoItem)) {bFornecedorDocumentoItem ->
		se(p_sequencial == nulo){          
            documento_fornecedorDocumento_sequencial = bFornecedorDocumentoItem.fornecedorDocumento.sequencial;  
			documento_dataValidade = bFornecedorDocumentoItem.dataValidade?:"";
			documento_dataEmissao = bFornecedorDocumentoItem.dataEmissao?:"";
			documento_nroDocumento = bFornecedorDocumentoItem.nroDocumento?:"";
			documento_id = bFornecedorDocumentoItem.id?:0;
			tipoDocumento_descricao = bFornecedorDocumentoItem.tipoDocumento.descricao?:"";
			tipoDocumento_tipoCertidao = bFornecedorDocumentoItem.tipoDocumento.tipoCertidao?:"";
			tipoDocumento_validade = bFornecedorDocumentoItem.tipoDocumento.validade?:0;
          Documento_responsavel= bFornecedorDocumentoItem.fornecedorDocumento.responsavel?:"";
          
        }senao{
          se(fornecedorDocumento_sequencial == bFornecedorDocumentoItem.fornecedorDocumento.sequencial){
            documento_fornecedorDocumento_sequencial = bFornecedorDocumentoItem.fornecedorDocumento.sequencial;  
			documento_dataValidade = bFornecedorDocumentoItem.dataValidade?:"";
			documento_dataEmissao = bFornecedorDocumentoItem.dataEmissao?:"";
			documento_nroDocumento = bFornecedorDocumentoItem.nroDocumento?:"";
			documento_id = bFornecedorDocumentoItem.id?:0;
			tipoDocumento_descricao = bFornecedorDocumentoItem.tipoDocumento.descricao?:"";
			tipoDocumento_tipoCertidao = bFornecedorDocumentoItem.tipoDocumento.tipoCertidao?:"";
			tipoDocumento_validade = bFornecedorDocumentoItem.tipoDocumento.validade?:0;
            Documento_responsavel= bFornecedorDocumentoItem.fornecedorDocumento.responsavel?:"";
          }senao{
          documento_fornecedorDocumento_sequencial = ""  
			documento_dataValidade = "";
			documento_dataEmissao = "";
			documento_nroDocumento = "";
			documento_id = 0;
			tipoDocumento_descricao = "";
			tipoDocumento_tipoCertidao = "";
			tipoDocumento_validade = 0;
            Documento_responsavel= "";
          }
        
        }
        
       /* 
            chave = [id: bFornecedorDocumentoItem.id] 
          
          se(mapaDocumentos[chave]){
          mapaDocumentos[chave] << [
            documento_fornecedorDocumento_sequencial : documento_fornecedorDocumento_sequencial,  
			documento_dataValidade : documento_dataValidade,
			documento_dataEmissao : documento_dataEmissao,
			documento_nroDocumento: documento_nroDocumento,
			documento_id : documento_id,
			tipoDocumento_descricao : tipoDocumento_descricao,
			tipoDocumento_tipoCertidao : tipoDocumento_tipoCertidao,
			tipoDocumento_validade : tipoDocumento_validade,
            Documento_responsavel : Documento_responsavel
          ]
          }senao{
           mapaDocumentos[chave] = [
            documento_fornecedorDocumento_sequencial : documento_fornecedorDocumento_sequencial,  
			documento_dataValidade : documento_dataValidade,
			documento_dataEmissao : documento_dataEmissao,
			documento_nroDocumento: documento_nroDocumento,
			documento_id : documento_id,
			tipoDocumento_descricao : tipoDocumento_descricao,
			tipoDocumento_tipoCertidao : tipoDocumento_tipoCertidao,
			tipoDocumento_validade : tipoDocumento_validade,
            Documento_responsavel : Documento_responsavel
          ]
          }
          }}}
     imprimir "mapaDocumentos: " + mapaDocumentos   
        
       listaDocumento << [
            documento_fornecedorDocumento_sequencial : documento_fornecedorDocumento_sequencial,  
			documento_dataValidade : documento_dataValidade,
			documento_dataEmissao : documento_dataEmissao,
			documento_nroDocumento: documento_nroDocumento,
			documento_id : documento_id,
			tipoDocumento_descricao : tipoDocumento_descricao,
			tipoDocumento_tipoCertidao : tipoDocumento_tipoCertidao,
			tipoDocumento_validade : tipoDocumento_validade,
            Documento_responsavel : Documento_responsavel        
        ] 
      imprimir "listaDocumento: " + listaDocumento
      */
          
		/*--------------------------------------------------------------------------------------------------------*/
		
			bFornecedorEndereco = Dados.compras.v1.pessoas.enderecos;
			
			criterioFornecEndereco = "pessoa.id = $idPessoaAux";
			camposFornecEndereco = "pessoa(id), numero, complemento, cep, municipio(nome, estado(uf, pais(nome))), bairro(nome), logradouro(nome)";
			
			bFornecEndereco = bFornecedorEndereco.busca(criterio: criterioFornecEndereco, campos: camposFornecEndereco, primeiro:true)			
				numero = bFornecEndereco?.numero?:"";
				complemento = bFornecEndereco?.complemento?:"";
				cep = bFornecEndereco?.cep?:"";
				municipio_nome = bFornecEndereco?.municipio?.nome?:"";
				bairro_nome = bFornecEndereco?.bairro?.nome?:"";
				logradouro_nome = bFornecEndereco?.logradouro?.nome?:"";
				municipio_estado_uf = bFornecEndereco?.municipio?.estado?.uf?:"";
				municipio_estado_pais_nome = bFornecEndereco?.municipio?.estado?.pais?.nome?:"";
		
		
		/*--------------------------------------------------------------------------------------------------------*/
		
			bFornecedorTelefone = Dados.compras.v1.pessoas.telefones;
			
			criterioFornecTelefone = "pessoa.id = $idPessoaAux";
			camposFornecTelefone = "numero";
			
			bFornecTelefone = bFornecedorTelefone.busca(criterio: criterioFornecTelefone, campos: camposFornecTelefone, primeiro: true)
				numeroTelefone = bFornecTelefone?.numero?:"";
		
		/*--------------------------------------------------------------------------------------------------------*/
		
			bFornecedorEmail = Dados.compras.v1.pessoas.emails;
			
			criterioFornecEmail = "pessoa.id = $idPessoaAux";
			camposFornecEmail = "email";
			
			bFornecEmail = bFornecedorEmail.busca(criterio: criterioFornecEmail, campos: camposFornecEmail, primeiro: true)
			
				email = bFornecEmail?.email?:"";
		
		/*--------------------------------------------------------------------------------------------------------*/
		
			bFornecedoresSocios = Dados.compras.v1.fornecedores.socios;
			camposFornecSocios = "pessoa(nome)";
			criterioFornecSocios = "fornecedor.id = $idFornecAux";
			
			percorrer(bFornecedoresSocios.busca(criterio: criterioFornecSocios, campos: camposFornecSocios)) {bFornecedoresSocios ->
		
				listaSocios << [
					socio_fornecedor_pessoa_nome: bFornecedoresSocios.pessoa.nome?:""
				];
			}
		
		/*--------------------------------------------------------------------------------------------------------*/
          listaRamos = [];
          localizacao = "";
          RamoAtividadePrincipal = "";
          RamoAtividade40 = "";
          RamoAtividade41 = "";
          RamoAtividade42 = "";
          RamoAtividade43 = "";
          RamoAtividade44 = "";
          RamoAtividade45 = "";
          RamoAtividade46 = "";
          RamoAtividade47 = "";
          RamoAtividade48 = "";
          RamoAtividade49 = "";
          RamoAtividade50 = "";
          RamoAtividade51 = "";
          RamoAtividade52 = "";
          RamoAtividade53 = "";
          RamoAtividade54 = "";
          RamoAtividade55 = "";
          RamoAtividade56 = "";
          RamoAtividade57 = "";
          RamoAtividade58 = "";
          RamoAtividade59 = "";
          RamoAtividade60 = "";
          RamoAtividade61 = "";
          RamoAtividade62 = "";
          RamoAtividade63 = "";
          
          
          bRamosAtividade = Dados.compras.v1.pessoas.fornecedores
          camposRamosAtividade = "id,camposAdicionais.padrao.localizacao,camposAdicionais.padrao.ramoatividade,camposAdicionais.padrao.ramoatividade40,camposAdicionais.padrao.ramoatividade41,camposAdicionais.padrao.ramoatividade42,camposAdicionais.padrao.ramoatividade43,camposAdicionais.padrao.ramoatividade44,camposAdicionais.padrao.ramoatividade45,"
          camposRamosAtividade += "camposAdicionais.padrao.ramoatividade46, camposAdicionais.padrao.ramoatividade47,camposAdicionais.padrao.ramoatividade48,camposAdicionais.padrao.ramoatividade49,camposAdicionais.padrao.ramoatividade50,camposAdicionais.padrao.ramoatividade51,"
          camposRamosAtividade += "camposAdicionais.padrao.ramoatividade52,camposAdicionais.padrao.ramoatividade53,camposAdicionais.padrao.ramoatividade54,camposAdicionais.padrao.ramoatividade55,camposAdicionais.padrao.ramoatividade56,camposAdicionais.padrao.ramoatividade57,"
          camposRamosAtividade += "camposAdicionais.padrao.ramoatividade58,camposAdicionais.padrao.ramoatividade59,camposAdicionais.padrao.ramoatividade60,camposAdicionais.padrao.ramoatividade61,camposAdicionais.padrao.ramoatividade62,camposAdicionais.padrao.ramoatividade63"
          criterioRamosAtividade = "id = $idFornecAux"
          
          dadosRamosAtividade = bRamosAtividade.busca(criterio: criterioRamosAtividade,campos: camposRamosAtividade)

          percorrer (dadosRamosAtividade) { ramos ->
            chave = [id:ramos.id];
            localizacao = ramos.camposAdicionais.padrao.localizacao.descricao?:"";
            RamoAtividadePrincipal = ramos.camposAdicionais.padrao.ramoatividade?:"";
            RamoAtividade40 = ramos.camposAdicionais.padrao.ramoatividade40?:"";
            RamoAtividade41 = ramos.camposAdicionais.padrao.ramoatividade41?:"";
            RamoAtividade42 = ramos.camposAdicionais.padrao.ramoatividade42?:"";
            RamoAtividade43 = ramos.camposAdicionais.padrao.ramoatividade43?:"";
            RamoAtividade44 = ramos.camposAdicionais.padrao.ramoatividade44?:"";
            RamoAtividade45 = ramos.camposAdicionais.padrao.ramoatividade45?:"";
            RamoAtividade46 = ramos.camposAdicionais.padrao.ramoatividade46?:"";
            RamoAtividade47 = ramos.camposAdicionais.padrao.ramoatividade47?:"";
            RamoAtividade48 = ramos.camposAdicionais.padrao.ramoatividade48?:"";
            RamoAtividade49 = ramos.camposAdicionais.padrao.ramoatividade49?:"";
            RamoAtividade50 = ramos.camposAdicionais.padrao.ramoatividade50?:"";
            RamoAtividade51 = ramos.camposAdicionais.padrao.ramoatividade51?:"";
            RamoAtividade52 = ramos.camposAdicionais.padrao.ramoatividade52?:"";
            RamoAtividade53 = ramos.camposAdicionais.padrao.ramoatividade53?:"";
            RamoAtividade54 = ramos.camposAdicionais.padrao.ramoatividade54?:"";
            RamoAtividade55 = ramos.camposAdicionais.padrao.ramoatividade55?:"";
            RamoAtividade56 = ramos.camposAdicionais.padrao.ramoatividade56?:"";
            RamoAtividade57 = ramos.camposAdicionais.padrao.ramoatividade57?:"";
            RamoAtividade58 = ramos.camposAdicionais.padrao.ramoatividade58?:"";
            RamoAtividade59 = ramos.camposAdicionais.padrao.ramoatividade59?:"";
            RamoAtividade60 = ramos.camposAdicionais.padrao.ramoatividade60?:"";
            RamoAtividade61 = ramos.camposAdicionais.padrao.ramoatividade61?:"";
            RamoAtividade62 = ramos.camposAdicionais.padrao.ramoatividade62?:"";
            RamoAtividade63 = ramos.camposAdicionais.padrao.ramoatividade63?:"";
               
          }
          
         
         // imprimir "fornecedorDocumento_sequencial1: " +fornecedorDocumento_sequencial;
         /*--------------------------------------------------------------------------------------------------------*/
          se(documento_fornecedorDocumento_sequencial != "") {             
          se(p_sequencial != nulo){
            
            
            
            se(fornecedorDocumento_sequencial == p_sequencial){
            
				fonte.inserirLinha([

					id:id,
					sequencial:sequencial,
					dataCadastro:dataCadastro,
					situacao:situacao,
					numeroCrc:numeroCrc,
					dataEmissao:dataEmissao,
					dataValidade:dataValidade,
					dataCancelamento:dataCancelamento,
					observacao:observacao,
					fornecedor_pessoa_id:fornecedor_pessoa_id,
					fornecedor_pessoa_cpfCnpj:fornecedor_pessoa_cpfCnpj,
					fornecedor_pessoa_nome:fornecedor_pessoa_nome,
					fornecedor_porteEmpresa:fornecedor_porteEmpresa,
					fornecedor_dataInclusao:fornecedor_dataInclusao,
					fornecedor_dataRegistro:fornecedor_dataRegistro,
					fornecedor_orgaoRegistroEmpresa:fornecedor_orgaoRegistroEmpresa,
					fornecedor_numeroRegistro:fornecedor_numeroRegistro,
					fornecedor_pessoa_inscricaoMunicipal:fornecedor_pessoa_inscricaoMunicipal,
					fornecedorDocumento_sequencial:fornecedorDocumento_sequencial,
					fornecedorDocumento_responsavel:fornecedorDocumento_responsavel,
					fornecedorDocumento_dataAtualizacao:fornecedorDocumento_dataAtualizacao,
					fornecedor_optanteSimples:fornecedor_optanteSimples,
					fornecedor_responsavel_pessoa_nome:fornecedor_responsavel_pessoa_nome,
					fornecedor_pessoa_pessoaJuridica_inscricaoEstadual:fornecedor_pessoa_pessoaJuridica_inscricaoEstadual,
					entidade_id:entidade_id,
					entidade_nome:entidade_nome,
					entidade_cnpj:entidade_cnpj,
					entidade_bairro:entidade_bairro,
					entidade_endereco:entidade_endereco,
					entidade_cep:entidade_cep,
					entidade_numero:entidade_numero,
					entidade_complemento:entidade_complemento,
					entidade_telefone:entidade_telefone,
					entidade_email:entidade_email,
					entidade_site:entidade_site,
					entidade_nomeEstado:entidade_nomeEstado,
					entidade_nomeMunicipio:entidade_nomeMunicipio,

					
					documento_dataValidade:documento_dataValidade,
					documento_dataEmissao:documento_dataEmissao,
					documento_nroDocumento:documento_nroDocumento,
					documento_id:documento_id,
					tipoDocumento_descricao:tipoDocumento_descricao,
					tipoDocumento_tipoCertidao:tipoDocumento_tipoCertidao,
					tipoDocumento_validade:tipoDocumento_validade,
                     Documento_responsavel: Documento_responsavel,
					
					numero:numero,
					complemento:complemento,
					cep:cep,
					municipio_nome:municipio_nome,
					bairro_nome:bairro_nome,
					logradouro_nome:logradouro_nome,
					municipio_estado_uf:municipio_estado_uf,
					municipio_estado_pais_nome:municipio_estado_pais_nome,
					
					numeroTelefone:numeroTelefone,
					
					email:email,
				
					listaSocios:listaSocios,
                    localizacao:localizacao,
                    RamoAtividadePrincipal: RamoAtividadePrincipal,
                    RamoAtividade40 : RamoAtividade40,
                    RamoAtividade41 : RamoAtividade41,
                    RamoAtividade42 : RamoAtividade42,
                    RamoAtividade43 : RamoAtividade43,
                    RamoAtividade44 : RamoAtividade44,
                    RamoAtividade45 : RamoAtividade45,
                    RamoAtividade46 : RamoAtividade46,
                    RamoAtividade47 : RamoAtividade47,
                    RamoAtividade48 : RamoAtividade48,
                    RamoAtividade49 : RamoAtividade49,
                    RamoAtividade50 : RamoAtividade50,
                    RamoAtividade51 : RamoAtividade51,
                    RamoAtividade52 : RamoAtividade52,
                    RamoAtividade53 : RamoAtividade53,
                    RamoAtividade54 : RamoAtividade54,
                    RamoAtividade55 : RamoAtividade55,
                    RamoAtividade56 : RamoAtividade56,
                    RamoAtividade57 : RamoAtividade57,
                    RamoAtividade58 : RamoAtividade58,
                    RamoAtividade59 : RamoAtividade59,
                    RamoAtividade60 : RamoAtividade60,
                    RamoAtividade61 : RamoAtividade61,
                    RamoAtividade62 : RamoAtividade62,
                    RamoAtividade63 : RamoAtividade63
				]);
            
            
                imprimir "fornecedorDocumento_sequencial1: " +fornecedorDocumento_sequencial;
            }
          }senao{
          
            fonte.inserirLinha([

					id:id,
					sequencial:sequencial,
					dataCadastro:dataCadastro,
					situacao:situacao,
					numeroCrc:numeroCrc,
					dataEmissao:dataEmissao,
					dataValidade:dataValidade,
					dataCancelamento:dataCancelamento,
					observacao:observacao,
					fornecedor_pessoa_id:fornecedor_pessoa_id,
					fornecedor_pessoa_cpfCnpj:fornecedor_pessoa_cpfCnpj,
					fornecedor_pessoa_nome:fornecedor_pessoa_nome,
					fornecedor_porteEmpresa:fornecedor_porteEmpresa,
					fornecedor_dataInclusao:fornecedor_dataInclusao,
					fornecedor_dataRegistro:fornecedor_dataRegistro,
					fornecedor_orgaoRegistroEmpresa:fornecedor_orgaoRegistroEmpresa,
					fornecedor_numeroRegistro:fornecedor_numeroRegistro,
					fornecedor_pessoa_inscricaoMunicipal:fornecedor_pessoa_inscricaoMunicipal,
					fornecedorDocumento_sequencial:fornecedorDocumento_sequencial,
					fornecedorDocumento_responsavel:fornecedorDocumento_responsavel,
					fornecedorDocumento_dataAtualizacao:fornecedorDocumento_dataAtualizacao,
					fornecedor_optanteSimples:fornecedor_optanteSimples,
					fornecedor_responsavel_pessoa_nome:fornecedor_responsavel_pessoa_nome,
					fornecedor_pessoa_pessoaJuridica_inscricaoEstadual:fornecedor_pessoa_pessoaJuridica_inscricaoEstadual,
					entidade_id:entidade_id,
					entidade_nome:entidade_nome,
					entidade_cnpj:entidade_cnpj,
					entidade_bairro:entidade_bairro,
					entidade_endereco:entidade_endereco,
					entidade_cep:entidade_cep,
					entidade_numero:entidade_numero,
					entidade_complemento:entidade_complemento,
					entidade_telefone:entidade_telefone,
					entidade_email:entidade_email,
					entidade_site:entidade_site,
					entidade_nomeEstado:entidade_nomeEstado,
					entidade_nomeMunicipio:entidade_nomeMunicipio,

					
					documento_dataValidade:documento_dataValidade,
					documento_dataEmissao:documento_dataEmissao,
					documento_nroDocumento:documento_nroDocumento,
					documento_id:documento_id,
					tipoDocumento_descricao:tipoDocumento_descricao,
					tipoDocumento_tipoCertidao:tipoDocumento_tipoCertidao,
					tipoDocumento_validade:tipoDocumento_validade,
                     Documento_responsavel: Documento_responsavel,
					
					numero:numero,
					complemento:complemento,
					cep:cep,
					municipio_nome:municipio_nome,
					bairro_nome:bairro_nome,
					logradouro_nome:logradouro_nome,
					municipio_estado_uf:municipio_estado_uf,
					municipio_estado_pais_nome:municipio_estado_pais_nome,
					
					numeroTelefone:numeroTelefone,
					
					email:email,
				
					listaSocios:listaSocios,
                    localizacao:localizacao,
                    RamoAtividadePrincipal: RamoAtividadePrincipal,
                    RamoAtividade40 : RamoAtividade40,
                    RamoAtividade41 : RamoAtividade41,
                    RamoAtividade42 : RamoAtividade42,
                    RamoAtividade43 : RamoAtividade43,
                    RamoAtividade44 : RamoAtividade44,
                    RamoAtividade45 : RamoAtividade45,
                    RamoAtividade46 : RamoAtividade46,
                    RamoAtividade47 : RamoAtividade47,
                    RamoAtividade48 : RamoAtividade48,
                    RamoAtividade49 : RamoAtividade49,
                    RamoAtividade50 : RamoAtividade50,
                    RamoAtividade51 : RamoAtividade51,
                    RamoAtividade52 : RamoAtividade52,
                    RamoAtividade53 : RamoAtividade53,
                    RamoAtividade54 : RamoAtividade54,
                    RamoAtividade55 : RamoAtividade55,
                    RamoAtividade56 : RamoAtividade56,
                    RamoAtividade57 : RamoAtividade57,
                    RamoAtividade58 : RamoAtividade58,
                    RamoAtividade59 : RamoAtividade59,
                    RamoAtividade60 : RamoAtividade60,
                    RamoAtividade61 : RamoAtividade61,
                    RamoAtividade62 : RamoAtividade62,
                    RamoAtividade63 : RamoAtividade63
				]);
            imprimir "fornecedorDocumento_sequencial2: " +fornecedorDocumento_sequencial;
          
          }

		/*		imprimir "id: " +id;
				imprimir "sequencial: " +sequencial;
				imprimir "dataCadastro: " +dataCadastro;
				imprimir "situacao: " +situacao;
				imprimir "numeroCrc: " +numeroCrc;
				imprimir "dataEmissao: " +dataEmissao;
				imprimir "dataValidade: " +dataValidade;
			imprimir "dataCancelamento: " +dataCancelamento;
				imprimir "observacao: " +observacao;
				imprimir "fornecedor_pessoa_id: " +fornecedor_pessoa_id;
				imprimir "fornecedor_pessoa_cpfCnpj: " +fornecedor_pessoa_cpfCnpj;
				imprimir "fornecedor_pessoa_nome: " +fornecedor_pessoa_nome;
				imprimir "fornecedor_porteEmpresa: " +fornecedor_porteEmpresa;
				imprimir "fornecedor_dataInclusao: " +fornecedor_dataInclusao;
				imprimir "fornecedor_dataRegistro: " +fornecedor_dataRegistro;
				imprimir "fornecedor_orgaoRegistroEmpresa: " +fornecedor_orgaoRegistroEmpresa;
				imprimir "fornecedor_numeroRegistro: " +fornecedor_numeroRegistro;
				imprimir "fornecedor_pessoa_inscricaoMunicipal: " +fornecedor_pessoa_inscricaoMunicipal;
				imprimir "fornecedorDocumento_sequencial: " +fornecedorDocumento_sequencial;
				imprimir "fornecedorDocumento_responsavel: " +fornecedorDocumento_responsavel;
				imprimir "fornecedorDocumento_dataAtualizacao: " +fornecedorDocumento_dataAtualizacao;
				imprimir "fornecedor_optanteSimples: " + fornecedor_optanteSimples;
				imprimir "fornecedor_responsavel_pessoa_nome: " + fornecedor_responsavel_pessoa_nome;
				imprimir "fornecedor_pessoa_pessoaJuridica_inscricaoEstadual: " + fornecedor_pessoa_pessoaJuridica_inscricaoEstadual;
				imprimir "entidade_id: " + entidade_id;
				imprimir "entidade_nome: " + entidade_nome;
				imprimir "entidade_cnpj: " + entidade_cnpj;
				imprimir "entidade_bairro: " + entidade_bairro;
				imprimir "entidade_endereco: " + entidade_endereco;
				imprimir "entidade_cep: " + entidade_cep;
				imprimir "entidade_numero: " + entidade_numero;
				imprimir "entidade_complemento: " + entidade_complemento;
				imprimir "entidade_telefone: " + entidade_telefone;
				imprimir "entidade_email: " + entidade_email;
				imprimir "entidade_site: " + entidade_site;
				imprimir "entidade_nomeEstado: " + entidade_nomeEstado;
				imprimir "entidade_nomeMunicipio: " + entidade_nomeMunicipio;

				
				
				imprimir "documento_dataValidade: " + documento_dataValidade;
				imprimir "documento_dataEmissao: " + documento_dataEmissao;
				imprimir "documento_nroDocumento: " + documento_nroDocumento;
				imprimir "documento_id: " + documento_id;
				imprimir "tipoDocumento_descricao: " + tipoDocumento_descricao;
				imprimir "tipoDocumento_tipoCertidao: " + tipoDocumento_tipoCertidao;
				imprimir "tipoDocumento_validade: " + tipoDocumento_validade;
				
				imprimir "numero: " + numero;
				imprimir "complemento: " + complemento;
				imprimir "cep: " + cep;
				imprimir "municipio_nome: " + municipio_nome;
				imprimir "bairro_nome: " + bairro_nome;
				imprimir "logradouro_nome: " + logradouro_nome;
				imprimir "municipio_estado_uf: " + municipio_estado_uf;
				imprimir "municipio_estado_pais_nome: " + municipio_estado_pais_nome;
				
				imprimir "numeroTelefone: " + numeroTelefone;
			
				imprimir "email: " + email;
				
				imprimir "listaSocios: " + listaSocios;
          imprimir "Documento_responsavel: "+Documento_responsavel
			*/
		}	
    }
    }
retornar fonte;
