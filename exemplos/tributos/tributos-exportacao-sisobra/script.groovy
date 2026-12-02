FonteEntidades = Dados.suite.licenciamento.v1;
FonteTributos = Dados.tributos.v2;

arquivo = Arquivo.novo('arq.txt', 'txt');
enumerador = importar "enumerador";
codMunicipio = parametros.codigoMunicipio.valor;

nomePrefeitura  = parametros.nomePrefeitura.valor;
departamentoSecretaria  = parametros.departamentoSecretaria.valor;
nomeCidade = parametros.nomeCidade.valor;

//parâmetros para os filtros de obras
filtroMesCompetenciaInicial = parametros.filtroMesCompetenciaInicial.valor;
filtroMesCompetenciaFinal = parametros.filtroMesCompetenciaFinal.valor; 
filtroAnoCompetencia = parametros.filtroAnoCompetencia.valor; 
filtroCodigoObra = parametros.filtroCodigoObra.selecionados; 
ultimoDiaMes = filtroMesCompetenciaFinal != 2 ? 31 : 28;

// Campo adicional referente a área do habite-se
areaDoHabitese = "Area habite-se"
// Campo adicional referente ao tipo de vinculo
tipoDoVinculo = "Tipo do Vínculo";
// Campo adicional referente ao data de vinculo
dataDoVinculo = "Data do Vínculo";

// Campo adicional referente ao número de unidades da obra
nroUnidades = "Número de Unidades"

//Campo adicional referente ao tipo de ocupacao da contrução
tipoDeOcupacaoNaConstrucao = "Tipo de Ocupação";
//Campo adicional referente ao tipo de contrução da obra
tipoDeConstrucao = "Tipo de Construção";
//Campo adicional referente ao tamanho da área construida
tamanhoDaAreaConstruida = "Tamanho da Área Construída";

//Campo adicional referente ao tipo de ocupacao da demolição
tipoDeOcupacaoNaDemolicao = "Tipo de Ocupação na Demolição";
//Campo adicional referente ao tipo de demolição
tipoDeDemolicao = "Tipo de Demolição";
//Campo adicional referente ao tamanho da área demolida
tamanhoDaAreaDemolicao = "Tamanho da Área Demolida";

//Campo adicional referente ao tipo de ocupacao de acrescimo
tipoDeOcupacaoNoAcrescimo = "Tipo de Ocupação no Acréscimo";
//Campo adicional referente ao tipo de acrescimo
tipoDeAcrescimo = "Tipo de Acréscimo";
//Campo adicional referente ao tamanho da area de acrescimo
tamanhoDaAreaAcrescimo = "Tamanho da Área Adicionada";
//Campo adicional referente ao tamanho da area já existente
tamanhoDaAreaExistente = "Tamanho da Área Existente";

//Campo adicional referente ao tipo de ocupacao da reforma
tipoDeOcupacaoNaReforma = "Tipo de Ocupação na Reforma";
//Campo adicional referente ao tipo de Reforma
tipoDeReforma = "Tipo de Reforma";
//Campo adicional referente ao tamanho da área de reforma
tamanhoDaAreaReforma= "Área de Reforma";

//campo Adicional referentes aos pavimentos
numeroDePavimentos = "Número de Pavimentos";

//campo Adicional referentes ao nome da obra
nomeDaObra = "Nome da Obra";

inicioCompetencia = Datas.data(filtroAnoCompetencia, filtroMesCompetenciaInicial, 1).formatar('yyyy-MM-dd');
finalCompetencia = Datas.data(filtroAnoCompetencia, filtroMesCompetenciaFinal, ultimoDiaMes).formatar('yyyy-MM-dd');

filtroCodigos = filtroCodigoObra.join(", ");
filtroObra = filtroCodigos != "" ? "codigo in ($filtroCodigos)" : "";
imprimir "-----------> " + filtroObra;


entidades = FonteEntidades.entidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "endereco, numero, complemento, bairro, cep, sigla, telefone, email, municipio.nome, municipio.uf");
obras = FonteTributos.obras.sisobras.busca(parametros:[dtInicial: inicioCompetencia, dtFinal: finalCompetencia], criterio : filtroObra);

possuiObras = [];
percorrer (obras) { ob ->
	possuiObras << ob  
}

linhaHeader = "";
linhaObra = "";
arrayLinhasObras = [];
linhaHabitese = "";
linhaFechamento = "";

percorrer(entidades) { entidade ->
 
  	tipo = 1;
  	codigoMunicipio = '' + codMunicipio;
    dataEnvio = Datas.hoje().formatar('yyyyMMdd').expressao(~/-/).substituirPor("");
    hrEnvio = Datas.hoje().formatar('HHmmss');
  	competencia = Datas.data(filtroAnoCompetencia, filtroMesCompetenciaFinal, ultimoDiaMes).formatar('yyyyMM');
  
  	se(!possuiObras){
  		movimento = "2";
  	}senao{
    	movimento = "1";
  	}
  	
    cnpj = entidade?.cnpj;
    origem = "44";
  
    enderecoEntidade =(" " + entidade?.endereco).subTexto(0, 55);
    numEntidade = ("" + entidade?.numero).subTexto(0, 10);
    complEntidade = ("" + entidade?.complemento).subTexto(0, 10);
    bairroEntidade = ("" + entidade?.bairro).subTexto(0, 20);
    cepEntidade = ("" + entidade?.cep).subTexto(0, 8);
    ufEntidade = ("" + entidade?.municipio.uf).subTexto(0, 2);
    foneEntidade = ("" + entidade?.telefone).subTexto(0, 14);
    emailEntidade = ("" + entidade?.email).subTexto(0, 60);
  
    linhaHeader += tipo;
  	linhaHeader += Caracteres.repetir(" ", 5 - codigoMunicipio.tamanho()) + codigoMunicipio;
    linhaHeader += dataEnvio;
    linhaHeader += Caracteres.repetir("0", 6 - hrEnvio.tamanho()) + hrEnvio;
    linhaHeader += Caracteres.repetir("0", 6 - competencia.tamanho()) + competencia;
    linhaHeader += movimento;
    linhaHeader += Caracteres.repetir("0", 14 - cnpj.tamanho()) + cnpj;
  	linhaHeader += origem;
    linhaHeader += Caracteres.repetir(" ", 55 - nomePrefeitura.tamanho()) + nomePrefeitura;
    linhaHeader += Caracteres.repetir(" ", 55 - departamentoSecretaria.tamanho()) + departamentoSecretaria;
    linhaHeader += Caracteres.repetir(" ", 30 - nomeCidade.tamanho()) + nomeCidade;
  
  	linhaHeader += Caracteres.repetir(" ", 55 - enderecoEntidade.tamanho()) + enderecoEntidade;
    linhaHeader += Caracteres.repetir(" ", 10 - numEntidade.tamanho()) + numEntidade;
    linhaHeader += Caracteres.repetir(" ", 10 - complEntidade.tamanho()) + complEntidade;
    linhaHeader += Caracteres.repetir(" ", 20 - bairroEntidade.tamanho()) + bairroEntidade;
    linhaHeader += Caracteres.repetir(" ", 8 - cepEntidade.tamanho()) + cepEntidade;
    linhaHeader += Caracteres.repetir(" ", 2 - ufEntidade.tamanho()) + ufEntidade;
    linhaHeader += Caracteres.repetir(" ", 14 - foneEntidade.tamanho()) + foneEntidade;
    linhaHeader += Caracteres.repetir(" ", 60 - emailEntidade.tamanho()) + emailEntidade;
}

percorrer(obras) { obra ->
    imprimir "-----indice " + indice + " OBRA.id " + obra.id + " OBRA.codigo " + obra.codigo;
    tipo = 2;
    tipoIdentificacao = "";
    // Responsavel
    se(enumerador.converter(obra.imovel.responsavel.tipoPessoa).valor == "FISICA") {
      tipoIdentificacao = 3;
    }senao{
      tipoIdentificacao = 1;
    }
    identificacao = obra.imovel.responsavel.cpfCnpj;
    nome = obra.imovel.responsavel.nome; 
    endereco = "";
    bairro = "";
    cep = "";
    uf = "";
    codigoMunicipio = ""; 
    
    enderecoResponsavel = FonteTributos.contribuinte.enderecos.busca(
      parametros:[idContribuinte: obra.imovel.responsavel.id]
    );
    
    percorrer(enderecoResponsavel) { end ->
      se(enumerador.converter(end.principal).valor == "SIM") {
        endereco = end.logradouro?.tipoLogradouroDescricao?:'';
        endereco += ' ';
        endereco += end.logradouro?.nome?:'NAO INFORMADO';
        endereco += ', ';
        endereco += end.numero?:'SN';
        se(end.complemento != nulo && end.complemento != ''){
  			endereco += ', ';
  			endereco += end.complemento?:'';
        }
        se(end.loteamento.nome != nulo && end.loteamento.nome != ''){
  			endereco += ', ';
  			endereco += end.loteamento.nome?:'';
        }
  		endereco = Caracteres.removeEspacos(endereco);
  		endereco = Caracteres.substituir(endereco, '.,',',');
  		endereco = Caracteres.substituir(endereco, ', ,',',');        
        endereco = Caracteres.removeEspacos(endereco);     
        bairro = Caracteres.removeEspacos(end.bairro.nome);         
        cep = Caracteres.removeEspacos(end.cep);        
        uf = end.municipio.estado.uf;         
      }
   	}
    se(endereco == '' || endereco == ',' || endereco == nulo || endereco.subTexto(0,1) == ','){
       endereco = 'NAO INFORMADO';
    }    
    se(bairro == '' || bairro == nulo){
       bairro = 'NAO INFORMADO';
    }   
    se(cep == ''|| cep == nulo){
       cep = cepEntidade;
    }   
    se(uf == ''|| uf == nulo){
       uf = ufEntidade;
    }
	codigoMunicipio = ('' + codMunicipio).subTexto(0, 5);

    dddTelefone = "";
    telefone = "";
    dddFax = "";
    fax = "";
    email = "";
    
    telefoneResponsavel = FonteTributos.contribuinte.telefones.busca(
      parametros:[idContribuinte: obra.imovel.responsavel.id]);
    
    percorrer(telefoneResponsavel) {tel ->
      se(enumerador.converter(tel.tipo).valor == "FAX") {
        fax = tel?.numero.subTexto(2, 12);
        dddFax = tel?.numero.subTexto(0, 2);
      } senao {
        telefone = tel?.numero.subTexto(2, 12);
        dddTelefone = tel?.numero.subTexto(0, 2);
      }
      email = obra.imovel.responsavel?.email;
    }
    
    // Campos Adicionais
    areaHabiteseTotal = "";
    tipoVinculo = "";
    dataVinculo = "";
    unidade = "";
    
    tipoOcupacaoConstrucao = "";
    tipoConstrucao = "";
    areaConstrucao = "";

    tipoOcupacaoDemolicao = "";
    tipoDemolicao = "";
    areaDemolicao = "";

    tipoOcupacaoAcrescimo = "";
    tipoAcrescimo = "";
    areaAcrescimo = "";
    areaExistente = "";

    tipoOcupacaoReforma = "";
    tipoReforma = "";
    areaReforma = "";
    
    numeroPavimentos = "";
    
    obraNome = "";

    camposAdicionais = FonteTributos.obra.camposAdicionais.busca(parametros:[idObra: obra.id]);
    percorrer(camposAdicionais) { camp ->
      
        se(camp.campoAdicional.titulo == tipoDoVinculo) {
          se(camp.opcoes == "Proprietário") {
            tipoVinculo = '51';
          }
          
          se (camp.opcoes == "Dono") {
            tipoVinculo = '52';
          }
          
          se(camp.opcoes == "Construtora") {
            tipoVinculo = '53';
          }
          
          se (camp.opcoes == "Incorporadora") {
            tipoVinculo = '55';
          }
        }
      
        se(camp.campoAdicional.titulo == nroUnidades) {
          unidade = '' + camp?.vlCampo;
        }
      
     	se(camp.campoAdicional.titulo == areaDoHabitese) {
          areaHabiteseTotal = '' + Numeros.arredonda(camp?.vlCampo * 100, 0);
        }

        se(camp.campoAdicional.titulo == dataDoVinculo) {
          dataVinculo = camp?.dhCampo.formatar('yyyyMMdd');
        }
      
        se(camp.campoAdicional.titulo == tipoDeOcupacaoNaConstrucao) {
          se(camp.opcoes == "Comercial (1)") {
            tipoOcupacaoConstrucao = '1';
          }
          
          se (camp.opcoes == "Residencial e Comercial (2)") {
            tipoOcupacaoConstrucao = '2';
          }
          
          se(camp.opcoes == "Residencial (0)") {
            tipoOcupacaoConstrucao = '0';
          }
        }
        se(camp.campoAdicional.titulo == tipoDeConstrucao) {
          se(camp.opcoes == "Madeira/Mista (1)") {
            tipoConstrucao = '1';
          }
          
          se (camp.opcoes == "Alvenaria e Madeira/Mista (2)") {
            tipoConstrucao = '2';
          }
          
          se(camp.opcoes == "Alvenaria (0)") {
            tipoConstrucao = '0';
          }
        }
        se(camp.campoAdicional.titulo == tamanhoDaAreaConstruida) {
          areaConstrucao = '' + Numeros.arredonda(camp?.vlCampo * 100, 0);
        }
  
        se(camp.campoAdicional.titulo == tipoDeOcupacaoNaDemolicao) {
          se(camp.opcoes == "Comercial (1)") {
            tipoOcupacaoDemolicao = '1';
          }
          
          se (camp.opcoes == "Residencial e Comercial (2)") {
            tipoOcupacaoDemolicao = '2';
          }
          
          se(camp.opcoes == "Residencial (0)") {
            tipoOcupacaoDemolicao = '0';
          }
        }
        se(camp.campoAdicional.titulo == tipoDeDemolicao) {
          se(camp.opcoes == "Madeira/Mista (1)") {
            tipoDemolicao = '1';
          }
          
          se (camp.opcoes == "Alvenaria e Madeira/Mista (2)") {
            tipoDemolicao = '2';
          }
          
          se(camp.opcoes == "Alvenaria (0)") {
            tipoDemolicao = '0';
          }
        }

        se(camp.campoAdicional.titulo == tamanhoDaAreaDemolicao) {
          areaDemolicao = '' + Numeros.arredonda(camp?.vlCampo * 100, 0);
        }
  
        se(camp.campoAdicional.titulo == tipoDeOcupacaoNoAcrescimo) {
          se(camp.opcoes == "Comercial (1)") {
            tipoOcupacaoAcrescimo = '1';
          }
          
          se (camp.opcoes == "Residencial e Comercial (2)") {
            tipoOcupacaoAcrescimo = '2';
          }
          
          se(camp.opcoes == "Residencial (0)") {
            tipoOcupacaoAcrescimo = '0';
          }
        }
        se(camp.campoAdicional.titulo == tipoDeAcrescimo) {
          se(camp.opcoes == "Madeira/Mista (1)") {
            tipoAcrescimo = '1';
          }
          
          se (camp.opcoes == "Alvenaria e Madeira/Mista (2)") {
            tipoAcrescimo = '2';
          }
          
          se(camp.opcoes == "Alvenaria (0)") {
            tipoAcrescimo = '0';
          }
        }
        se(camp.campoAdicional.titulo == tamanhoDaAreaAcrescimo) {
          areaAcrescimo = '' + Numeros.arredonda(camp?.vlCampo * 100, 0);
        }
        se(camp.campoAdicional.titulo == tamanhoDaAreaExistente) {
          areaExistente = '' + Numeros.arredonda(camp?.vlCampo * 100, 0);
        }
  
        se(camp.campoAdicional.titulo == tipoDeOcupacaoNaReforma) {
          se(camp.opcoes == "Comercial (1)") {
            tipoOcupacaoReforma = '1';
          }
          
          se (camp.opcoes == "Residencial e Comercial (2)") {
            tipoOcupacaoReforma = '2';
          }
          
          se(camp.opcoes == "Residencial (0)") {
            tipoOcupacaoReforma = '0';
          }
        }
        se(camp.campoAdicional.titulo == tipoDeReforma) {
          se(camp.opcoes == "Madeira/Mista (1)") {
            tipoReforma = '1';
          }
          
          se (camp.opcoes == "Alvenaria e Madeira/Mista (2)") {
            tipoReforma = '2';
          }
          
          se(camp.opcoes == "Alvenaria (0)") {
            tipoReforma = '0';
          }
        }
        se(camp.campoAdicional.titulo == tamanhoDaAreaReforma) {
          areaReforma = '' + Numeros.arredonda(camp?.vlCampo * 100, 0);
        }
        
        se(camp.campoAdicional.titulo == numeroDePavimentos) {
          numeroPavimentos = '' + camp?.vlCampo;
        }
        
        se(camp.campoAdicional.titulo == nomeDaObra) {
          obraNome = camp?.texto;
        }
      }

    enderecoCorrespondencia = "";
    bairroCorrespondencia = "";
    cepCorrespondencia = "";
    codigoMunicipioCorrespondecia = "";
    
    fonteEnderecos = null;
    enumEnderecoCorrespondencia = enumerador.converter(obra.imovel.enderecoCorrespondencia).valor;
    se(enumEnderecoCorrespondencia == "IMOVEL") {
      	enderecosCorrespondencias = FonteTributos.contribuinte.enderecos.busca(
      		parametros:[idContribuinte: obra.imovel.responsavel.id]
    	);
      	percorrer(enderecosCorrespondencias) { end ->
          enderecoCorrespondencia = obra.imovel.enderecoFormatado;
          bairroCorrespondencia = obra.imovel.bairro.nome;
          cepCorrespondencia = obra.imovel.cep;
          codigoMunicipioCorrespondecia = ('' + codMunicipio).subTexto(0, 5);
        }
    } 
    se(enumEnderecoCorrespondencia == "PROPRIETARIO") {
      	enderecoCorrespondencia = endereco;
        bairroCorrespondencia = bairro;
        cepCorrespondencia = cep;
        codigoMunicipioCorrespondecia = codigoMunicipio;
    } 
    se(enumEnderecoCorrespondencia == "CORRESPONSAVEL") {
      	enderecosCorrespondencias = FonteTributos.contribuinte.enderecos.busca(
      		parametros:[idContribuinte: obra.imovel.corresponsavel.id]
    	);
      	percorrer(enderecosCorrespondencias) { end ->
          enderecoCorrespondencia = end.enderecoFormatado;
          bairroCorrespondencia = end.bairro.nome;
          cepCorrespondencia = end.cep;
          codigoMunicipioCorrespondecia =  ('' + codMunicipio).subTexto(0, 5);
        }
    }
    se(enumEnderecoCorrespondencia == "IMOBILIARIA") {
      	enderecosCorrespondencias = FonteTributos.contribuinte.enderecos.busca(
      		parametros:[idContribuinte: obra.imovel.imobiliaria.id]
    	);
      	percorrer(enderecosCorrespondencias){ end ->
          enderecoCorrespondencia = end.enderecoFormatado;
          bairroCorrespondencia = end.bairro.nome;
          cepCorrespondencia = end.cep;
          codigoMunicipioCorrespondecia = ('' + codMunicipio).subTexto(0, 5);
        }
    }
    
   // Solidario
    solidarioTipoIdentificacao = "";
    solidarioIdentificacao = "";
    solidarioNome = "";
    solidarioEndereco = "";
    solidarioBairro = "";
    solidarioCep = "";
    solidarioUf = "";
    solidarioMunicipio = "";
   	//DONO (não titular do imóvel)
  	se (tipoVinculo == '52'){
    	se(obra.solicitante.id != 0) {
      		se(enumerador.converter(obra.solicitante.tipoPessoa).valor == "FISICA") {
        		solidarioTipoIdentificacao = "" + 3;
      		}senao{
        		solidarioTipoIdentificacao = "" + 1;
      		}
      	solidarioIdentificacao = obra.solicitante?.cpfCnpj;
      	solidarioNome = obra.solicitante?.nome;
      
      	enderecoCorresponsavel = FonteTributos.contribuinte.enderecos.busca(
        	parametros:[idContribuinte: obra.solicitante.id]
     	);
      
      	percorrer(enderecoCorresponsavel) { endereco -> 
        	solidarioEndereco = endereco?.enderecoFormatado;
        	solidarioBairro = endereco?.bairro.nome;
        	solidarioCep = endereco?.cep;
        	solidarioUf = endereco?.municipio.estado.uf;
        	solidarioMunicipio = codMunicipio;
      	}
        }
    }
  	//CONSTRUTORA (com registro no CREA) ou INCORPORADORA (abrangidos pela Lei nº 4.591/64
  	se (tipoVinculo in ['53','55']){
      dadosConstrutoras = FonteTributos.obra.construtoras.busca(parametros:["idObra":obra.id], primeiro:true);
      solidarioTipoIdentificacao = "" + 1;
      solidarioIdentificacao = dadosConstrutoras.construtora.contribuinte?.cpfCnpj;
      solidarioNome = dadosConstrutoras.construtora.contribuinte?.nome;
      
      enderecoConstrutora = FonteTributos.contribuinte.enderecos.busca(
        	parametros:[idContribuinte: dadosConstrutoras.construtora.contribuinte.id]
     	);
      
      	percorrer(enderecoConstrutora) { endereco -> 
        	solidarioEndereco = endereco?.enderecoFormatado;
        	solidarioBairro = endereco?.bairro.nome;
        	solidarioCep = endereco?.cep;
        	solidarioUf = endereco?.municipio.estado.uf;
        	solidarioMunicipio = codMunicipio;
      	}
    }  

    // OBRA
    alvara = FonteTributos.emissaoAlvara.busca(
      	criterio: "situacaoAlvara = 'EMITIDO'",
    	parametros:[idObra: obra.id]
  	);
    
    numeroAlvara = "";
    dataAlvara = "";
  	anoAlvara = "";
    
  	percorrer(alvara) {alv -> 
      numeroAlvara = alv.nroDocumento;
      dataAlvara = alv.dtEmissao.formatar('yyyyMMdd');
      anoAlvara = alv.ano;
  	}

    obraEndereco = obra.imovel.enderecoFormatado;
    obraBairro = obra.imovel.bairro.nome;
    obraCep = obra.imovel.cep;
    obraUf = uf;
    obraMunicipio = codigoMunicipio;
    
    obraDddTelefone = dddTelefone;
    obraTelefone = telefone;
    obraDddFax = dddFax;
    obraFax = fax;
    
    dataInicio = obra.dataEntrada.formatar('yyyyMMdd');
    dataFim = obra.dataLiberacao.formatar('yyyy-MM-dd') == "1800-01-01" ? "" : obra.dataLiberacao.formatar('yyyyMMdd');
   	 
    // LinhasObras
 	// Responsavel
   linhaObra += tipo;
   linhaObra += tipoIdentificacao;
      
   identificacao = (identificacao).subTexto(0, 14);
   linhaObra += identificacao + Caracteres.repetir(" ", 14 - identificacao.tamanho());
      
   nome = (nome).subTexto(0, 55);   
   linhaObra += nome + Caracteres.repetir(" ", 55 - nome.tamanho());
         
   endereco = (endereco).subTexto(0, 55);
   linhaObra += endereco + Caracteres.repetir(" ", 55 - endereco.tamanho());
      
   bairro = (bairro).subTexto(0, 20);
   linhaObra += bairro + Caracteres.repetir(" ", 20 - bairro.tamanho());
      
   cep = (cep).subTexto(0, 8);
   linhaObra += cep + Caracteres.repetir(" ", 8 - cep.tamanho());
      
   uf = (uf).subTexto(0, 2);
   linhaObra += uf + Caracteres.repetir(" ", 2 - uf.tamanho());
      
   codigoMunicipio = (codigoMunicipio).subTexto(0, 6);
   linhaObra += codigoMunicipio + Caracteres.repetir(" ", 6 - codigoMunicipio.tamanho());
         
   dddTelefone = (dddTelefone).subTexto(0, 4);
   linhaObra += dddTelefone + Caracteres.repetir(" ", 4 - dddTelefone.tamanho());
      
   telefone = (telefone).subTexto(0, 12);
   linhaObra += telefone + Caracteres.repetir(" ", 12 - telefone.tamanho());
      
   dddFax = (dddFax).subTexto(0, 4);
   linhaObra += dddFax + Caracteres.repetir(" ", 4 - dddFax.tamanho());
      
   fax = (fax).subTexto(0, 12);
   linhaObra += fax + Caracteres.repetir(" ", 12 - fax.tamanho());
      
   email = (email).subTexto(0, 60);
   linhaObra += email + Caracteres.repetir(" ", 60 - email.tamanho());

   tipoVinculo = (tipoVinculo).subTexto(0, 2);
   linhaObra += Caracteres.repetir(" ", 2 - tipoVinculo.tamanho()) + tipoVinculo;
      
   dataVinculo = (dataVinculo).subTexto(0, 8);
   linhaObra += Caracteres.repetir(" ", 8 - dataVinculo.tamanho()) + dataVinculo;

   enderecoCorrespondencia = (enderecoCorrespondencia).subTexto(0, 55);
   linhaObra += enderecoCorrespondencia + Caracteres.repetir(" ", 55 - enderecoCorrespondencia.tamanho());
      
   bairroCorrespondencia = (bairroCorrespondencia).subTexto(0, 20);
   linhaObra += bairroCorrespondencia + Caracteres.repetir(" ", 20 - bairroCorrespondencia.tamanho());
      
   cepCorrespondencia = (cepCorrespondencia).subTexto(0, 8);
   linhaObra += cepCorrespondencia + Caracteres.repetir(" ", 8 - cepCorrespondencia.tamanho());
      
   codigoMunicipioCorrespondecia = (codigoMunicipioCorrespondecia).subTexto(0, 6);
   linhaObra += codigoMunicipioCorrespondecia + Caracteres.repetir(" ", 6 - codigoMunicipioCorrespondecia.tamanho());
   
	
	// Solidario
   	solidarioTipoIdentificacao = (solidarioTipoIdentificacao).subTexto(0, 1);
   	linhaObra += Caracteres.repetir(" ", 1 - solidarioTipoIdentificacao.tamanho()) + solidarioTipoIdentificacao;;
      
   	solidarioIdentificacao = (solidarioIdentificacao).subTexto(0, 14);
   	linhaObra += solidarioIdentificacao + Caracteres.repetir(" ", 14 - solidarioIdentificacao.tamanho());
   
         
   	solidarioNome = (solidarioNome).subTexto(0, 55);
   	linhaObra += solidarioNome + Caracteres.repetir(" ", 55 - solidarioNome.tamanho());
     
   	solidarioEndereco = (solidarioEndereco).subTexto(0, 55);
   	linhaObra += solidarioEndereco + Caracteres.repetir(" ", 55 - solidarioEndereco.tamanho());
      
   	solidarioBairro = (solidarioBairro).subTexto(0, 20);
   	linhaObra += solidarioBairro + Caracteres.repetir(" ", 20 - solidarioBairro.tamanho());
      
   	solidarioCep = (solidarioCep).subTexto(0, 8);
   	linhaObra += solidarioCep + Caracteres.repetir(" ", 8 - solidarioCep.tamanho());
      
   	solidarioUf = (solidarioUf).subTexto(0, 2);
   	linhaObra += solidarioUf + Caracteres.repetir(" ", 2 - solidarioUf.tamanho());
      
   	solidarioMunicipio = ("" + solidarioMunicipio).subTexto(0, 6);
   	linhaObra += solidarioMunicipio + Caracteres.repetir(" ", 6 - solidarioMunicipio.tamanho());

    // Dados Obra
  
   se (!numeroAlvara){
   	numeroAlvara = ("" + numeroAlvara + "/" + anoAlvara).subTexto(0, 15);
    linhaObra += numeroAlvara + Caracteres.repetir("0", 15 - numeroAlvara.tamanho());	
   }senao{
   	numeroAlvara = ("" + numeroAlvara + "/" + anoAlvara).subTexto(0, 15);
    linhaObra += numeroAlvara + Caracteres.repetir(" ", 15 - numeroAlvara.tamanho());
   }
   
   se (!dataAlvara){
   	dataAlvara = dataInicio;
   }
  
   dataAlvara = ("" + dataAlvara).subTexto(0, 8);
   linhaObra += dataAlvara + Caracteres.repetir(" ", 8 - dataAlvara.tamanho());

         
   obraNome = (obraNome).subTexto(0, 55);
   linhaObra += obraNome + Caracteres.repetir(" ", 55 - obraNome.tamanho());

         
   obraEndereco = (obraEndereco).subTexto(0, 55);
   linhaObra += obraEndereco + Caracteres.repetir(" ", 55 - obraEndereco.tamanho());
      
   obraBairro = (obraBairro).subTexto(0, 20);
   linhaObra += obraBairro + Caracteres.repetir(" ", 20 - obraBairro.tamanho());
      
   
   obraCep = ("" + obraCep).subTexto(0, 8);
   linhaObra += Caracteres.repetir("0", 8 - obraCep.tamanho()) + obraCep;
         
   obraUf = (obraUf).subTexto(0, 2);
   linhaObra += obraUf + Caracteres.repetir(" ", 2 - obraUf.tamanho());
      
   obraMunicipio = (obraMunicipio).subTexto(0, 6);
   linhaObra += obraMunicipio + Caracteres.repetir(" ", 6 - obraMunicipio.tamanho());
         
   
   obraDddTelefone = ("" + obraDddTelefone).subTexto(0, 4);
   linhaObra += obraDddTelefone + Caracteres.repetir(" ", 4 - obraDddTelefone.tamanho());
      
   
   obraTelefone = ("" + obraTelefone).subTexto(0, 12);
   linhaObra += obraTelefone + Caracteres.repetir(" ", 12 - obraTelefone.tamanho());
      
   
   obraDddFax = ("" + obraDddFax).subTexto(0, 4);
   linhaObra += obraDddFax + Caracteres.repetir(" ", 4 - obraDddFax.tamanho());
      
   
   obraFax = ("" + obraFax).subTexto(0, 12);
   linhaObra += obraFax + Caracteres.repetir(" ", 12 - obraFax.tamanho());
   
   
   dataInicio = ("" + dataInicio).subTexto(0, 8);
   linhaObra += Caracteres.repetir(" ", 8 - dataInicio.tamanho()) + dataInicio;
      
   
   dataFim = ("" + dataFim).subTexto(0, 8);
   linhaObra += Caracteres.repetir(" ", 8 - dataFim.tamanho()) + dataFim;
      
   tipoOcupacaoConstrucao += "";
   linhaObra += tipoOcupacaoConstrucao + Caracteres.repetir(" ", 1 - tipoOcupacaoConstrucao.tamanho());
      
   tipoConstrucao += "";
   linhaObra += tipoConstrucao + Caracteres.repetir(" ", 1 - tipoConstrucao.tamanho());
   areaConstrucao = ("" + areaConstrucao).subTexto(0, 8);
   linhaObra += Caracteres.repetir("0", 8 - areaConstrucao.tamanho()) + areaConstrucao;
      
   tipoOcupacaoDemolicao = (tipoOcupacaoDemolicao).subTexto(0, 1);
   linhaObra += tipoOcupacaoDemolicao + Caracteres.repetir(" ", 1 - tipoOcupacaoDemolicao.tamanho());
      
   tipoDemolicao = (tipoDemolicao).subTexto(0, 1);
   linhaObra += tipoDemolicao + Caracteres.repetir(" ", 1 - tipoDemolicao.tamanho());
   
   
   areaDemolicao = ("" + areaDemolicao).subTexto(0, 8);
   linhaObra += Caracteres.repetir("0", 8 - areaDemolicao.tamanho()) + areaDemolicao;
      
   tipoOcupacaoAcrescimo = (tipoOcupacaoAcrescimo).subTexto(0, 1);
   linhaObra += tipoOcupacaoAcrescimo + Caracteres.repetir(" ", 1 - tipoOcupacaoAcrescimo.tamanho());
      
   tipoAcrescimo = (tipoAcrescimo).subTexto(0, 1);
   linhaObra += tipoAcrescimo + Caracteres.repetir(" ", 1 - tipoAcrescimo.tamanho());
   
   
   areaAcrescimo = ("" + areaAcrescimo).subTexto(0, 8);
   linhaObra += Caracteres.repetir("0", 8 - areaAcrescimo.tamanho()) + areaAcrescimo;
   
   
   areaExistente = ("" + areaExistente).subTexto(0, 8);
   linhaObra += Caracteres.repetir("0", 8 - areaExistente.tamanho()) + areaExistente;
      
   tipoOcupacaoReforma = (tipoOcupacaoReforma).subTexto(0, 1);
   linhaObra += tipoOcupacaoReforma + Caracteres.repetir(" ", 1 - tipoOcupacaoReforma.tamanho());
      
   tipoReforma = (tipoReforma).subTexto(0, 1);
   linhaObra += tipoReforma + Caracteres.repetir(" ", 1 - tipoReforma.tamanho());
   
   
   areaReforma = ("" + areaReforma).subTexto(0, 8);
   linhaObra += Caracteres.repetir("0", 8 - areaReforma.tamanho()) + areaReforma;
   
   
   numeroUnidades = ("" + unidade).subTexto(0, 5);
   linhaObra += Caracteres.repetir("0", 5 - unidade.tamanho()) + unidade;
   
   
   numeroPavimentos = ("" + numeroPavimentos).subTexto(0, 5);
   linhaObra += Caracteres.repetir("0", 5 - numeroPavimentos.tamanho()) + numeroPavimentos;
  
  //Remove Caracteres Especiais
   linhaObra = linhaObra.expressao(~/[à|á|ã|â]/).substituirPor("a")
          .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
          .expressao(~/[é|ê]/).substituirPor("e")
          .expressao(~/[É|É]/).substituirPor("E")
          .expressao(~/[É|É]/).substituirPor("")
          .expressao(~/[í]/).substituirPor("i")  
          .expressao(~/[Í]/).substituirPor("I")  
          .expressao(~/[õ|ó|ô]/).substituirPor("o")  
          .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
          .expressao(~/[ü|ú]/).substituirPor("u")
          .expressao(~/[Ú|Ü]/).substituirPor("U")
          .expressao(~/[ç]/).substituirPor("c")
          .expressao(~/[Ç]/).substituirPor("C")
  		  .expressao(~/[º]/).substituirPor(" ")
  		  .expressao(~/[ª]/).substituirPor(" ");

    arrayLinhasObras << linhaObra;

    // habite-se
    tipoLinhaHabitese = 3;
    numeroHabitese = "";
    dataHabitese = "";
	areaHabTotal = areaHabiteseTotal;
    areaHabitese = "";
    tipoHabitese = "";
    existHabitese = "false";

    habite = FonteTributos.obra.habitese.busca(
      criterio: "situacaoHabitese = 'EMITIDO'",
      parametros:[idObra: obra.id]
    );

   	percorrer(habite) { hab -> 
      numeroHabitese = hab.nroDocumento + '/' + hab.ano;
      enumTipoHabitese = enumerador.converter(hab.tipo).valor;
      tipoHabitese =  enumTipoHabitese.subTexto(0, 1);
      dataHabitese = hab.dtEmissao.formatar('yyyyMMdd');
      se(enumTipoHabitese = 'TOTAL'){
      	areaHabitese = '' + areaHabTotal;  
      }senao{
     	 areaHabitese = '' + Numeros.arredonda(hab.metragem * 100, 0);
      }
      areaHabitese = areaHabitese.toString().replace(".", "");
      existHabitese = "true";
    }    

    se(existHabitese == 'true') {
      linhaHabitese += tipoLinhaHabitese;
      numeroHabitese = '' + numeroHabitese;
      linhaHabitese += numeroHabitese + Caracteres.repetir(" ", 15 - numeroHabitese.tamanho());
      linhaHabitese += Caracteres.repetir(" ", 8 - dataHabitese.tamanho()) + dataHabitese;
      linhaHabitese += Caracteres.repetir("0", 8 - areaHabitese.tamanho()) + areaHabitese;
      linhaHabitese += tipoHabitese + Caracteres.repetir(" ", 1 - tipoHabitese.tamanho());    
      arrayLinhasObras << linhaHabitese;
    }
    linhaObra = "";
    linhaHabitese = "";      
}   

// fechamento
tipoLinhaFechamento = 4;
linhaFechamento += tipoLinhaFechamento;

tamanhoArray = 0;
percorrer(arrayLinhasObras) {linha -> tamanhoArray++}

// soma valor 2 por conta da linhaHeader e da linhaFechamento
tamanhoArray = '' + (tamanhoArray + 2);
linhaFechamento += Caracteres.repetir("0", 6 - tamanhoArray.tamanho()) + tamanhoArray;

/*
    Valores padrões que cada linha deve conter
    header = 362
    body = 789
    habite-se = 33
    linha final = 7
*/

imprimir "linha header ====> " + linhaHeader.tamanho();
arquivo.escrever(linhaHeader + "\r");
arquivo.novaLinha()

percorrer(arrayLinhasObras){ linha ->
  imprimir "linha obra ======> " + linha.tamanho();
  arquivo.escrever(linha + "\r");
  arquivo.novaLinha()
}
imprimir "linha fechamento => " + linhaFechamento.tamanho(); 
arquivo.escrever(linhaFechamento);

Resultado.arquivo(arquivo);