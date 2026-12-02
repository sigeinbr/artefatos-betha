montarXmlAlvara = { emailUsuario, alvarasIds, user ->
  
  assinador = importar "assinar_xml";
  
  html = Arquivo.novo('erros-alvara.html', 'txt');
  html.escrever('<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd"><html xmlns="http://www.w3.org/1999/xhtml"><head>    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>    <title>Consulta de lotes - Sisobra</title>    <meta name="viewport" content="width=device-width, initial-scale=1.0"/></head><body style="margin: 0; padding: 0; font-family: Tahoma;"><table align="center" border="0" cellpadding="0" cellspacing="0" width="60%"       style="min-width: 650px; margin-top: 20px; color: #222; font-size: 14px;">    <tr>        <td colspan="2" style="padding: 40px 20px 0px 20px;">Segue abaixo a relação de obras que possuem dados a serem ajustados para envio ao SISOBRA<br></td>')
  html.escrever('<tr><td colspan="2" bgcolor="#ffffff" style="padding: 20px 20px 40px 20px;"><table border="1" bordercolor="#888888" cellpadding="8" cellspacing="0" width="100%"><tr><th align="left">Obra</th><th align="left">Descrição</th></tr>')
  
  csv = Arquivo.novo('erros-alvara.csv', 'txt');
  
  hashZip = Datas.hoje().formatar('yyyyMMdd').toString() + Datas.hoje().formatar('HHmmss').toString();
  zip = Arquivo.novo('Alvara-' + hashZip +'.zip', 'zip', [encoding: 'UTF-8']);
  
  ERROR = Arquivo.novo('ALVARA-ERROS.txt', 'txt');
  xml = Arquivo.novo('[SISOBRA] Alvara', 'xml', [indentar: 'N', encoding: 'UTF-8']);
  
  FonteTributos = Dados.tributos.v2;
  
  xmlAlvara = '';
  erros = '';
  alvaras = [];
  tamanhoArquivo = [];
  idx = 0;
  fileVersion = 0;
  version = "1.03";
  regex = ['.0', '.1', '.2', '.3', '.4', '.5', '.6', '.7', '.8', '.9'];
  
  percorrer(alvarasIds) {
    id ->
    
    alv = FonteTributos.documentos.busca(criterio: "id = ${id}")[0];
    obra = FonteTributos.obras.busca(criterio: "id = ${alv.idObra}")[0];
    
    numeroAlvara = alv.nroDocumento + "/" + alv.anoDocumento;
    anoAlvara = alv.anoDocumento;
    
    existsEnvio = FonteTributos.loteEnvioSisobra.consultaDocumentoReceita.busca(parametros: [documento : "alvara", numero : numeroAlvara , ano : anoAlvara] , primeiro : true);
    
    sucess = existsEnvio.xml;
    se(!sucess.expressao(~/<codRetorno>IN001/).encontrouPadrao()){
      
      //Formata o numero do documento a ser enviado na Tag infAlvara
      numeroDoc = ("" + alv.nroDocumento).subTexto(0, 7);
      idInfAlvara  =  Caracteres.repetir("0", 7 - numeroDoc.tamanho()) + numeroDoc;
      
      //Inicia a montagem do XML
      
      xmlAlvara =
        "<Alvara>" +
        "<infAlvara Id='id${idInfAlvara}'>" +
        "<numeroAlvara>${numeroAlvara}</numeroAlvara>" +
        "<nomeObra>${Caracteres.esquerda(obra.descricao, 100)}</nomeObra>" +
        "<dataAlvara>${Datas.formatar(alv.dtEmissao,'yyyy-MM-dd')}</dataAlvara>" +
        "<dataInicioObra>${Datas.formatar(alv.dtEmissao, 'yyyy-MM-dd')}</dataInicioObra>"
      
      se(obra.dataLiberacao != nulo && Datas.formatar(obra.dataLiberacao, "yyyy-MM-dd") != '1800-01-01') {
        xmlAlvara = xmlAlvara + "<dataFinalObra>${Datas.formatar(obra.dataLiberacao, 'yyyy-MM-dd')}</dataFinalObra>"
      }
      
      xmlAlvara = xmlAlvara + "<tipoAlvara>" + 'inicial' + "</tipoAlvara>"
      
      obraRespEx = FonteTributos.obra.responsaveisExecucao.busca(criterio: "idObra = ${obra.id}");
      notExixtsResp = FonteTributos.obra.responsaveisExecucao.busca(criterio: "idObra = ${obra.id}", primeiro : true);
      
      se(!notExixtsResp){
        xmlAlvara = xmlAlvara + "<responsavelExecObra>"
        xmlAlvara = xmlAlvara + "<proprietario_do_imovel></proprietario_do_imovel>"
        xmlAlvara = xmlAlvara + "</responsavelExecObra>"
      }
      
      percorrer(obraRespEx) {
        resp ->
        
        xmlAlvara = xmlAlvara + "<responsavelExecObra>"
        
        se(obra.responsavelExecucao.tipoResponsavel.valor == 'PROPRIETARIO_DO_IMOVEL') {
          xmlAlvara = xmlAlvara + "<proprietario_do_imovel></proprietario_do_imovel>"
        }
        
        se(obra.responsavelExecucao.tipoResponsavel.valor == 'DONO_DA_OBRA') {
          se(resp.contribuinte.tipoPessoa.valor == 'JURIDICA') {
            xmlAlvara = xmlAlvara + "<dono_da_obra>" +
              "<cnpj>${resp.contribuinte.cpfCnpj}</cnpj>" +
              "</dono_da_obra>"
          }
          se(resp.contribuinte.tipoPessoa.valor == 'FISICA') {
            xmlAlvara = xmlAlvara + "<dono_da_obra>" +
              "<cpf>${resp.contribuinte.cpfCnpj}</cpf>" +
              "</dono_da_obra>"
          }
        }
        
        se(obra.responsavelExecucao.tipoResponsavel.valor == 'INCORPORADOR_CONSTRUCAO_CIVIL') {
          se(resp.contribuinte.tipoPessoa.valor == 'JURIDICA') {
            xmlAlvara = xmlAlvara + "<incorporador_construcao_civil>" +
              "<cnpj>${resp.contribuinte.cpfCnpj}</cnpj>" +
              "</incorporador_construcao_civil>"
          }
          se(resp.contribuinte.tipoPessoa.valor == 'FISICA') {
            xmlAlvara = xmlAlvara + "<incorporador_construcao_civil>" +
              "<cpf>${resp.contribuinte.cpfCnpj}</cpf>" +
              "</incorporador_construcao_civil>"
          }
        }
        
        se(obra.responsavelExecucao.tipoResponsavel.valor == 'EMPRESA_CONSTRUTORA') {
          xmlAlvara = xmlAlvara + "<empresa_construtora>" +
            "<cnpj>${resp.construtora.contribuinte.cpfCnpj}</cnpj>" +
            "</empresa_construtora>"
        }
        
        se(obra.responsavelExecucao.tipoResponsavel.valor == 'EMPRESA_LIDER_CONSORCIO') {
          xmlAlvara = xmlAlvara + "<empresa_lider_consorcio>" +
            "<cnpjConsorcio>${resp.construtora.contribuinte.cpfCnpj}</cnpjConsorcio>" +
            "<cnpjEmpresaLiderConsorcio>${resp.contribuinte.cpfCnpj}</cnpjEmpresaLiderConsorcio>" +
            "</empresa_lider_consorcio>"
        }
        
        se(obra.responsavelExecucao.tipoResponsavel.valor == 'CONSORCIO') {
          xmlAlvara = xmlAlvara + "<consorcio>" +
            "<cnpjConsorcio>${resp.contribuinte.cpfCnpj}</cnpjConsorcio>" +
            "<cnpjEmpresaLiderConsorcio>${resp.contribuinteSecundario.cpfCnpj}</cnpjEmpresaLiderConsorcio>" +
            "</consorcio>"
        }
        
        se(obra.responsavelExecucao.tipoResponsavel.valor == 'CONSTRUCAO_NOME_COLETIVO') {
          xmlAlvara = xmlAlvara + "<construcao_nome_coletivo>"
          se(resp.contribuinte.tipoPessoa.valor == 'JURIDICA') {
            xmlAlvara = xmlAlvara + "<cnpjResponsavelPrincipal>${resp.contribuinte.cpfCnpj}</cnpjResponsavelPrincipal>"
          }
          se(resp.contribuinte.tipoPessoa.valor == 'FISICA') {
            xmlAlvara = xmlAlvara + "<cpfResponsavelPrincipal>${resp.contribuinte.cpfCnpj}</cpfResponsavelPrincipal>"
          }
          
          percorrer(resp.obraResponsavelExecucaoLiderConsorcio){ item ->
            se(item.contribuinte.tipoPessoa.valor == 'JURIDICA') {
              xmlAlvara = xmlAlvara + "<cnpj>${item.contribuinte.cpfCnpj}</cnpj>"
            }
            se(item.contribuinte.tipoPessoa.valor == 'FISICA') {
              xmlAlvara = xmlAlvara + "<cpf>${item.contribuinte.cpfCnpj}</cpf>"
            }
          }
          
          xmlAlvara = xmlAlvara + "</construcao_nome_coletivo>"
        }
        
        xmlAlvara = xmlAlvara + "</responsavelExecObra>"
      }
      
      tiposLogradouroValidos = [
        "Aeroporto",
        "Alameda",
        "Area",
        "Avenida",
        "Beco",
        "Campo",
        "Chacara",
        "Colonia",
        "Condominio",
        "Conjunto",
        "Distrito",
        "Esplanada",
        "Estacao",
        "Estrada",
        "Favela",
        "Fazenda",
        "Feira",
        "Jardim",
        "Ladeira",
        "Lago",
        "Lagoa",
        "Largo",
        "Loteamento",
        "Morro",
        "Nucleo",
        "Outros",
        "Parque",
        "Passarela",
        "Patio",
        "Praca",
        "Quadra",
        "Recanto",
        "Residencial",
        "Rodovia",
        "Rua",
        "Setor",
        "Sitio",
        "Trecho",
        "Trevo",
        "Vale",
        "Vereda",
        "Via",
        "Viaduto",
        "Viela",
        "Vila"
      ];
      
      if (obra.imovelRural.size() > 0 && tiposLogradouroValidos.contains(obra.imovelRural.logradouro.tipoLogradouroDescricao)) {
        tipoLogradouro = obra.imovelRural.logradouro.tipoLogradouroDescricao;
      } else if (tiposLogradouroValidos.contains(obra.imovel.logradouro.tipoLogradouroDescricao)) {
        tipoLogradouro = obra.imovel.logradouro.tipoLogradouroDescricao;
      } else {
        tipoLogradouro = "Outros";
      }
      
      //Endereço da obra
      if(obra.imovelRural.size() > 0) {
        xmlAlvara = xmlAlvara + "<enderecoObra>" +
          "<cep>${obra.imovelRural?.cep?:''}</cep>" +
          "<tipoLogradouro>${tipoLogradouro}</tipoLogradouro>" +
          "<logradouro>${obra.imovelRural.logradouro?.nome?:''}</logradouro>" +
          "<numero>${obra.imovelRural?.numero?:''}</numero>"
        
        se(!Caracteres.vazio(obra.imovelRural.complemento)) {
          xmlAlvara = xmlAlvara + "<complemento>${obra.imovelRural?.complemento?:''}</complemento>"
        }
        xmlAlvara = xmlAlvara + "<bairro>${obra.imovelRural?.bairro?.nome?:''}</bairro>" +
          "</enderecoObra>"
      } else {
        xmlAlvara = xmlAlvara + "<enderecoObra>" +
          "<cep>${obra.imovel.cep}</cep>" +
          "<tipoLogradouro>${tipoLogradouro}</tipoLogradouro>" +
          "<logradouro>${obra.imovel.logradouro.nome}</logradouro>" +
          "<numero>${obra.imovel.numero}</numero>"
        
        se(!Caracteres.vazio(obra.imovel.complemento)) {
          xmlAlvara = xmlAlvara + "<complemento>${obra.imovel.complemento}</complemento>"
        }
        xmlAlvara = xmlAlvara + "<bairro>${obra.imovel.bairro.nome}</bairro>" +
          "</enderecoObra>"
      }
      
      unidadeMedida = obra.unidadeMedida.valor == 'OUTROS' ? 'Outros' : obra.unidadeMedida.valor;
      xmlAlvara = xmlAlvara + "<unidadeMedida>${unidadeMedida}</unidadeMedida>"
      se(unidadeMedida != 'M2') {
        medidaFormatada = obra.medida.toString();
        med = medidaFormatada.direita(2);
        se(med in (regex)){
          medidaFormatada = medidaFormatada + '0';
        }
        xmlAlvara = xmlAlvara + "<valorUnidadeMedida>${medidaFormatada}</valorUnidadeMedida>"
      }
      
      //Áreas da obra
      areaInexistente = FonteTributos.obras.sisobra.novo.busca(criterio: "idObra = ${obra.id}", primeiro: true);
      
      se(!areaInexistente && unidadeMedida == 'M2'){
        erro = "A obra ${obra.codigo} não possui as informações referentes ao SISOBRA.";
        erros = erros + erro;
        html.escrever('<tr><td>' + "${obra.codigo}" + '</td><td>A obra não possui as informações referentes ao SISOBRA</td></tr>');
        csv.escrever("${id}; ${obra.codigo}; ${erro}\n");
      } senao {
        areas = FonteTributos.obras.sisobra.novo.busca(criterio: "idObra = ${obra.id}", ordenacao: "tipoArea desc");
        
        se(unidadeMedida == 'M2'){
          xmlAlvara = xmlAlvara + "<area>"
          
          percorrer(areas) {
            area ->
            se(area.tipoArea.valor == 'PRINCIPAL') {
              
              areaFormatada = area.area.toString();
              format = areaFormatada.direita(2);
              se(format in (regex)){
                areaFormatada = areaFormatada + '0';
              }
              
              xmlAlvara = xmlAlvara + "<areaPrincipal>" +
                "<categoria>${area.categoria.valor.toLowerCase()}</categoria>" +
                "<destinacao>${area.destinacao.valor.toLowerCase()}</destinacao>" +
                "<tipoObra>${area.tipoObra.valor.toLowerCase()}</tipoObra>" +
                "<area>${areaFormatada}</area>" +
                "</areaPrincipal>"
            }
            
            se(area.tipoArea.valor == 'COMPLEMENTAR') {  
              xmlAlvara = xmlAlvara + "<areaComplementar>" +
                "<categoria>${area.categoria.valor.toLowerCase()}</categoria>" +
                "<destinacao>${area.destinacao.valor.toLowerCase()}</destinacao>" +
                "<tipoObra>${area.tipoObra.valor.toLowerCase()}</tipoObra>" +
                "<tipoAreaComplementar>${area.tipoAreaComplementar.valor.toLowerCase()}</tipoAreaComplementar>" +
                "<areaCoberta>${Numeros.arredonda(area.areaCoberta, 2)}</areaCoberta>" +
                "<areaDescoberta>${Numeros.arredonda(area.areaDescoberta, 2)}</areaDescoberta>" +
                "</areaComplementar>"
            }
          }
          xmlAlvara = xmlAlvara + "</area>"
        }
        imprimir obra.responsavelExecucao
        //Proprietario da obra
        xmlAlvara = xmlAlvara + "<proprietarioObra>"
        
        se (obra.imovelRural.size() > 0) {
          se(obra.responsavelExecucao.contribuinte.tipoPessoa.valor == 'JURIDICA') {
            xmlAlvara = xmlAlvara + "<cnpj>${obra.responsavelExecucao?.contribuinte?.cpfCnpj?:''}</cnpj>"
          }
          
          se(obra.responsavelExecucao.contribuinte.tipoPessoa.valor == 'FISICA') {
            xmlAlvara = xmlAlvara + "<cpf>${obra.responsavelExecucao.contribuinte.cpfCnpj?:''}</cpf>"
          }
        } senao {
          se(obra.imovel.responsavel.tipoPessoa.valor == 'JURIDICA') {
            xmlAlvara = xmlAlvara + "<cnpj>${obra.imovel?.responsavel?.cpfCnpj?:''}</cnpj>"
          }
          
          se(obra.imovel.responsavel.tipoPessoa.valor == 'FISICA') {
            xmlAlvara = xmlAlvara + "<cpf>${obra.imovel?.responsavel?.cpfCnpj?:''}</cpf>"
          }
        }
        
        xmlAlvara = xmlAlvara + "</proprietarioObra>"
        
        //Informações adicionais da obra
        xmlAlvara = xmlAlvara + "<infoAdicionais>"
        se(!Caracteres.vazio(obra.nroProcesso)) {
          xmlAlvara = xmlAlvara + "<numeroProcesso>${Caracteres.esquerda(obra.nroProcesso, 20)}</numeroProcesso>"
        }
        
        respProjetoExecucao =  FonteTributos.obra.responsaveistecnicos.busca(parametros: [idObra: obra.id], criterio : "responsabilidade = 'PROJETO_EXECUCAO'", primeiro : true);
        se(respProjetoExecucao.id != 0 && !respProjetoExecucao.tipoDocumento.isEmpty()){
          xmlAlvara = xmlAlvara + "<responsavelTecnico>"
          se(respProjetoExecucao.tipoDocumento.valor == 'ART'){
            xmlAlvara = xmlAlvara + "<engenheiro>" +
              "<nome>${respProjetoExecucao.engenheiroArquiteto.contribuinte.nome}</nome>" +
              "<crea>${respProjetoExecucao.engenheiroArquiteto.nroRegistro}</crea>" +
              "<art>${respProjetoExecucao.nroDocumento}</art>" +
              "</engenheiro>"
          }
          se(respProjetoExecucao.tipoDocumento.valor == 'RRT'){
            xmlAlvara = xmlAlvara + "<arquiteto>" +
              "<nome>${respProjetoExecucao.engenheiroArquiteto.contribuinte.nome}</nome>" +
              "<cau>${respProjetoExecucao.engenheiroArquiteto.nroRegistro}</cau>" +
              "<rrt>${respProjetoExecucao.nroDocumento}</rrt>" +
              "</arquiteto>"
          }
          se(respProjetoExecucao.tipoDocumento.valor == 'TRT'){
            xmlAlvara = xmlAlvara + "<tecnicoIndustrial>" +
              "<nome>${respProjetoExecucao.engenheiroArquiteto.contribuinte.nome}</nome>" +
              "<cftCrt>${respProjetoExecucao.engenheiroArquiteto.nroRegistro}</cftCrt>" +
              "<trt>${respProjetoExecucao.nroDocumento}</trt>" +
              "</tecnicoIndustrial>"
          }
          xmlAlvara = xmlAlvara + "</responsavelTecnico>"
          
          xmlAlvara = xmlAlvara + "<responsavelProjeto>"
          se(respProjetoExecucao.tipoDocumento.valor == 'ART'){
            xmlAlvara = xmlAlvara + "<engenheiro>" +
              "<nome>${respProjetoExecucao.engenheiroArquiteto.contribuinte.nome}</nome>" +
              "<crea>${respProjetoExecucao.engenheiroArquiteto.nroRegistro}</crea>" +
              "<art>${respProjetoExecucao.nroDocumento}</art>" +
              "</engenheiro>"
          }
          se(respProjetoExecucao.tipoDocumento.valor == 'RRT'){
            xmlAlvara = xmlAlvara + "<arquiteto>" +
              "<nome>${respProjetoExecucao.engenheiroArquiteto.contribuinte.nome}</nome>" +
              "<cau>${respProjetoExecucao.engenheiroArquiteto.nroRegistro}</cau>" +
              "<rrt>${respProjetoExecucao.nroDocumento}</rrt>" +
              "</arquiteto>"
          }
          se(respProjetoExecucao.tipoDocumento.valor == 'TRT'){
            xmlAlvara = xmlAlvara + "<tecnicoIndustrial>" +
              "<nome>${respProjetoExecucao.engenheiroArquiteto.contribuinte.nome}</nome>" +
              "<cftCrt>${respProjetoExecucao.engenheiroArquiteto.nroRegistro}</cftCrt>" +
              "<trt>${respProjetoExecucao.nroDocumento}</trt>" +
              "</tecnicoIndustrial>"
          }
          xmlAlvara = xmlAlvara + "</responsavelProjeto>"
        }
        
        se(!respProjetoExecucao.id){
          
          respExecucao = FonteTributos.obra.responsaveistecnicos.busca(parametros: [idObra: obra.id], criterio : "responsabilidade = 'EXECUCAO'", primeiro : true);
          respProjeto = FonteTributos.obra.responsaveistecnicos.busca(parametros: [idObra: obra.id], criterio : "responsabilidade = 'PROJETO'", primeiro : true);
          
          se(respExecucao.id != 0){
            xmlAlvara = xmlAlvara + "<responsavelTecnico>"
            se(respExecucao.tipoDocumento.valor == 'ART'){
              xmlAlvara = xmlAlvara + "<engenheiro>" +
                "<nome>${respExecucao.engenheiroArquiteto.contribuinte.nome}</nome>" +
                "<crea>${respExecucao.engenheiroArquiteto.nroRegistro}</crea>" +
                "<art>${respExecucao.nroDocumento}</art>" +
                "</engenheiro>"
            }
            se(respExecucao.tipoDocumento.valor == 'RRT'){
              xmlAlvara = xmlAlvara + "<arquiteto>" +
                "<nome>${respExecucao.engenheiroArquiteto.contribuinte.nome}</nome>" +
                "<cau>${respExecucao.engenheiroArquiteto.nroRegistro}</cau>" +
                "<rrt>${respExecucao.nroDocumento}</rrt>" +
                "</arquiteto>"
            }
            se(respExecucao.tipoDocumento.valor == 'TRT'){
              xmlAlvara = xmlAlvara + "<tecnicoIndustrial>" +
                "<nome>${respExecucao.engenheiroArquiteto.contribuinte.nome}</nome>" +
                "<cftCrt>${respExecucao.engenheiroArquiteto.nroRegistro}</cftCrt>" +
                "<trt>${respExecucao.nroDocumento}</trt>" +
                "</tecnicoIndustrial>"
            }
            xmlAlvara = xmlAlvara + "</responsavelTecnico>"
            
          }
          
          se(respProjeto.id != 0){
            xmlAlvara = xmlAlvara + "<responsavelProjeto>"
            se(respProjeto.tipoDocumento.valor == 'ART'){
              xmlAlvara = xmlAlvara + "<engenheiro>" +
                "<nome>${respProjeto.engenheiroArquiteto.contribuinte.nome}</nome>" +
                "<crea>${respProjeto.engenheiroArquiteto.nroRegistro}</crea>" +
                "<art>${respProjeto.nroDocumento}</art>" +
                "</engenheiro>"
            }
            se(respProjeto.tipoDocumento.valor == 'RRT'){
              xmlAlvara = xmlAlvara + "<arquiteto>" +
                "<nome>${respProjeto.engenheiroArquiteto.contribuinte.nome}</nome>" +
                "<cau>${respProjeto.engenheiroArquiteto.nroRegistro}</cau>" +
                "<rrt>${respProjeto.nroDocumento}</rrt>" +
                "</arquiteto>"
            }
            se(respProjeto.tipoDocumento.valor == 'TRT'){
              xmlAlvara = xmlAlvara + "<tecnicoIndustrial>" +
                "<nome>${respProjeto.engenheiroArquiteto.contribuinte.nome}</nome>" +
                "<cftCrt>${respProjeto.engenheiroArquiteto.nroRegistro}</cftCrt>" +
                "<trt>${respProjeto.nroDocumento}</trt>" +
                "</tecnicoIndustrial>"
            }
            xmlAlvara = xmlAlvara + "</responsavelProjeto>"
          }
        }
        
        se(!Caracteres.vazio(obra.observacao)) {
          observacaoTruncado = Caracteres.esquerda(obra.observacao, 300)
          xmlAlvara = xmlAlvara + "<observacao>${observacaoTruncado}</observacao>"
        }
        
        xmlAlvara = xmlAlvara + "</infoAdicionais>"
        xmlAlvara = xmlAlvara + "</infAlvara>"+
          "</Alvara>";
        
        alvaras << xmlAlvara;
        tamanhoArquivo << alvaras;
        
        //Verifica a quantidade maxima de registros que pode ser enviada em cada lote
        idx += 1;
      }
    }
    
    se(idx == 20){
      xmlfinal = "<sisobraPref versao='${version}'>" + alvaras.join('') + "</sisobraPref>";
      
      //Remove Caracteres Especiais
      xmlfinal = xmlfinal.expressao(~/[à|á|ã|â]/).substituirPor("a")
      .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
      .expressao(~/[é|ê]/).substituirPor("e")
      .expressao(~/[É|É]/).substituirPor("E")
      .expressao(~/[í]/).substituirPor("i")
      .expressao(~/[Í]/).substituirPor("I")
      .expressao(~/[õ|ó|ô]/).substituirPor("o")
      .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
      .expressao(~/[ü|ú]/).substituirPor("u")
      .expressao(~/[Ú|Ü]/).substituirPor("U")
      .expressao(~/[ç]/).substituirPor("c")
      .expressao(~/[Ç]/).substituirPor("C")
      .expressao(~/[º]/).substituirPor(" ")
      .expressao(~/[ª]/).substituirPor(" ")
      .expressao(~/[²]/).substituirPor("")
      .expressao(~/[\n]/).substituirPor("")
      .expressao(~/&(?!amp;|lt;|gt;|quot;|apos;)/).substituirPor("&amp;");
      
      xml.escreverInicioDocumento('UTF-8', '1.0')
      xml.escrever(xmlfinal);
      xml.fechar();
      fileVersion += 1;
      zip.adicionar(xml, "[SISOBRA] Alvara[${fileVersion}]${hashZip}.xml");
      alvaras = [];
      xmlfinal = '';
      xmlAlvara = '';
      xml = Arquivo.novo('[SISOBRA] Alvara', 'xml', [indentar: 'N'])
      idx = 0;
    }
  }
  
  se(tamanhoArquivo.size > 0){
    
    xmlfinal = "<sisobraPref versao='${version}'>" + alvaras.join('') + "</sisobraPref>";
    
    //Remove Caracteres Especiais
    xmlfinal = xmlfinal.expressao(~/[à|á|ã|â]/).substituirPor("a")
    .expressao(~/[Á|Ã|À|Â]/).substituirPor("A")
    .expressao(~/[é|ê]/).substituirPor("e")
    .expressao(~/[É|É]/).substituirPor("E")
    .expressao(~/[í]/).substituirPor("i")
    .expressao(~/[Í]/).substituirPor("I")
    .expressao(~/[õ|ó|ô]/).substituirPor("o")
    .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
    .expressao(~/[ü|ú]/).substituirPor("u")
    .expressao(~/[Ú|Ü]/).substituirPor("U")
    .expressao(~/[ç]/).substituirPor("c")
    .expressao(~/[Ç]/).substituirPor("C")
    .expressao(~/[º]/).substituirPor(" ")
    .expressao(~/[ª]/).substituirPor(" ")
    .expressao(~/[²]/).substituirPor("")
    .expressao(~/[\n]/).substituirPor("")
    .expressao(~/&(?!amp;|lt;|gt;|quot;|apos;)/).substituirPor("&amp;");
    
    se(erros == ''){
      fileVersion += 1;
      xml.escreverInicioDocumento('UTF-8', '1.0')
      xml.escrever(xmlfinal);
      xml.fechar();
      
      se(idx > 0){
        zip.adicionar(xml, "[SISOBRA] Alvara[${fileVersion}]${hashZip}.xml");
      }
      
      Resultado.nome('Alvara-' + hashZip +'.zip');
      Resultado.arquivo(zip);
      assinador.montarAssinatura('Alvara-' + hashZip +'.zip', 'Alvara', 'infAlvara', zip, 'LOTE', true, user);
    }senao{
      ERROR.escrever(erros);
      //Resultado.arquivo(ERROR);
      Resultado.arquivo(html);
      Resultado.arquivo(csv);
      Notificacao.nova("Existem alvaras com informações incorretas. Favor verificar os arquivos de erros gerados.").para(usuario.id).enviar();
      
      se(emailUsuario){
        Email.novo()
        .de('betha@betha.com.br','Betha Sistemas')
        .para(emailUsuario, 'Destinatário')
        .assunto('Erros - Siosbra')
        .mensagem('Verificar os erros gerados na execução de envio ao Sisobra')
        .anexarArquivo(html, 'alvara-erros.html')
        .enviar()
      }
    }
  }senao{
    se(erros != ''){
      ERROR.escrever(erros);
      //Resultado.arquivo(ERROR);
      Resultado.arquivo(html);
      Resultado.arquivo(csv);
      Notificacao.nova("Existem alvarás com informações incorretas. Favor verificar os arquivos de erros gerados.").para(usuario.id).enviar();
      
      se(emailUsuario){
        Email.novo()
        .de('betha@betha.com.br','Betha Sistemas')
        .para(emailUsuario, 'Destinatário')
        .assunto('Erros - Sisobra')
        .mensagem('Verificar os erros gerados na execução de envio ao Sisobra')
        .anexarArquivo(html, 'habitese-erros.html')
        .enviar()
      }
    }senao {
      Notificacao.nova("[Sisobra] Não existem alvarás pendentes de envio para a competência informada.").para(usuario.id).enviar();
    }
  }
}

Scripts.exportar(montarXmlAlvara: montarXmlAlvara);