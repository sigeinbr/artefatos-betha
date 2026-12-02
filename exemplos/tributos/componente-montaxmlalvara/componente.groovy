/*
dataBase: Data base para definir qual competencia sera enviada
*/
montarXmlAlvara = { dataBase, emailUsuario, codigoObras, user ->
  
  assinador = importar "assinar_xml";
  
  html = Arquivo.novo('erros-alvara.html', 'txt');
  html.escrever('<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd"><html xmlns="http://www.w3.org/1999/xhtml"><head>    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>    <title>Consulta de lotes - Sisobra</title>    <meta name="viewport" content="width=device-width, initial-scale=1.0"/></head><body style="margin: 0; padding: 0; font-family: Tahoma;"><table align="center" border="0" cellpadding="0" cellspacing="0" width="60%"       style="min-width: 650px; margin-top: 20px; color: #222; font-size: 14px;">    <tr>        <td colspan="2" style="padding: 40px 20px 0px 20px;">Segue abaixo a relação de obras que possuem dados a serem ajustados para envio ao SISOBRA<br></td>')
  html.escrever('<tr><td colspan="2" bgcolor="#ffffff" style="padding: 20px 20px 40px 20px;"><table border="1" bordercolor="#888888" cellpadding="8" cellspacing="0" width="100%"><tr><th align="left">Obra</th><th align="left">Descrição</th></tr>')
  
  hashZip = Datas.hoje().formatar('yyyyMMdd').toString() + Datas.hoje().formatar('HHmmss').toString();
  zip = Arquivo.novo('Alvara-' + hashZip +'.zip', 'zip', [encoding: 'UTF-8']);
  
  ERROR = Arquivo.novo('ALVARA-ERROS.txt', 'txt');
  xml = Arquivo.novo('[SISOBRA] Alvara', 'xml', [indentar: 'N', encoding: 'UTF-8']);
  
  FonteTributos = Dados.tributos.v2;
  
  competenciaAtual = dataBase;
  ultimoDiaMes = competenciaAtual != 2 ? 31 : 28;
  xmlAlvara = '';
  erros = '';
  alvaras = [];
  tamanhoArquivo = [];
  idx = 0;
  fileVersion = 0;
  version = "1.01";
  regex = ['.1', '.2', '.3', '.4', '.5', '.6', '.7', '.8', '.9'];
  
  inicioCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), 1).formatar('yyyy-MM-dd');
  finalCompetencia = Datas.data(Datas.ano(competenciaAtual), Datas.mes(competenciaAtual), ultimoDiaMes).formatar('yyyy-MM-dd');
  
  se(codigoObras.size > 0){
    filtroCodigo = codigoObras.join(", ");
    inicioCompetencia = Datas.data(2000,1 ,1 ).formatar('yyyy-MM-dd');
    finalCompetencia = Datas.data(2050,1 ,1 ).formatar('yyyy-MM-dd');
    idObras = FonteTributos.obras.sisobras.busca(parametros: [dtInicial: inicioCompetencia, dtFinal: finalCompetencia], criterio : "codigo in (${filtroCodigo})");
  }senao{
    idObras = FonteTributos.obras.sisobras.busca(parametros: [dtInicial: inicioCompetencia, dtFinal: finalCompetencia]);
  }
  
  percorrer(idObras) {
    obras ->
    
    //alvara = FonteTributos.emissaoAlvara.busca(parametros: [idObra: obras.id], criterio: "dtEmissao >= ${inicioCompetencia} and dtEmissao <= ${finalCompetencia} and situacaoAlvara = 'EMITIDO'");
    filtroAlvara = "idObra = ${obras.id} and dtEmissao >= ${inicioCompetencia} and dtEmissao <= ${finalCompetencia} and (cancelado = false or cancelado is null) and natureza = 'ALVARA_OBRA'";
    alvara = FonteTributos.documentos.busca(criterio: filtroAlvara);
    
    percorrer(alvara) {
      alv ->
      
      //obra = FonteTributos.obras.busca(criterio: "id = ${alv.obra.id}");
      obra = FonteTributos.obras.busca(criterio: "id = ${alv.idObra}");
      
      percorrer(obra) {
        ob ->
        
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
            "<nomeObra>${Caracteres.esquerda(ob.descricao, 100)}</nomeObra>" +
            "<dataAlvara>${Datas.formatar(alv.dtEmissao,'yyyy-MM-dd')}</dataAlvara>" +
            "<dataInicioObra>${Datas.formatar(alv.dtEmissao, 'yyyy-MM-dd')}</dataInicioObra>"
          
          se(ob.dataLiberacao != nulo && Datas.formatar(ob.dataLiberacao, "yyyy-MM-dd") != '1800-01-01') {
            xmlAlvara = xmlAlvara + "<dataFinalObra>${Datas.formatar(ob.dataLiberacao, 'yyyy-MM-dd')}</dataFinalObra>"
          }
          
          xmlAlvara = xmlAlvara + "<tipoAlvara>" + 'inicial' + "</tipoAlvara>"
          
          obraRespEx = FonteTributos.obra.responsaveisExecucao.busca(criterio: "idObra = ${ob.id}");
          notExixtsResp = FonteTributos.obra.responsaveisExecucao.busca(criterio: "idObra = ${ob.id}", primeiro : true);
          
          se(!notExixtsResp){
            xmlAlvara = xmlAlvara + "<responsavelExecObra>"
            xmlAlvara = xmlAlvara + "<proprietario_do_imovel></proprietario_do_imovel>"
            xmlAlvara = xmlAlvara + "</responsavelExecObra>"
          }
          
          percorrer(obraRespEx) {
            resp ->
            
            xmlAlvara = xmlAlvara + "<responsavelExecObra>"
            
            se(ob.responsavelExecucao.tipoResponsavel.valor == 'PROPRIETARIO_DO_IMOVEL') {
              xmlAlvara = xmlAlvara + "<proprietario_do_imovel></proprietario_do_imovel>"
            }
            
            se(ob.responsavelExecucao.tipoResponsavel.valor == 'DONO_DA_OBRA') {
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
            
            se(ob.responsavelExecucao.tipoResponsavel.valor == 'INCORPORADOR_CONSTRUCAO_CIVIL') {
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
            
            se(ob.responsavelExecucao.tipoResponsavel.valor == 'EMPRESA_CONSTRUTORA') {
              xmlAlvara = xmlAlvara + "<empresa_construtora>" +
                "<cnpj>${resp.construtora.contribuinte.cpfCnpj}</cnpj>" +
                "</empresa_construtora>"
            }
            
            se(ob.responsavelExecucao.tipoResponsavel.valor == 'EMPRESA_LIDER_CONSORCIO') {
              xmlAlvara = xmlAlvara + "<empresa_lider_consorcio>" +
                "<cnpjConsorcio>${resp.construtora.contribuinte.cpfCnpj}</cnpjConsorcio>" +
                "<cnpjEmpresaLiderConsorcio>${resp.contribuinte.cpfCnpj}</cnpjEmpresaLiderConsorcio>" +
                "</empresa_lider_consorcio>"
            }
            
            se(ob.responsavelExecucao.tipoResponsavel.valor == 'CONSORCIO') {
              xmlAlvara = xmlAlvara + "<consorcio>" +
                "<cnpjConsorcio>${resp.contribuinte.cpfCnpj}</cnpjConsorcio>" +
                "<cnpjEmpresaLiderConsorcio>${resp.contribuinteSecundario.cpfCnpj}</cnpjEmpresaLiderConsorcio>" +
                "</consorcio>"
            }
            
            se(ob.responsavelExecucao.tipoResponsavel.valor == 'CONSTRUCAO_NOME_COLETIVO') {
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
          
          //Endereço da obra
          xmlAlvara = xmlAlvara + "<enderecoObra>" +
            "<cep>${ob.imovel.cep}</cep>" +
            "<tipoLogradouro>${ob.imovel.logradouro.tipoLogradouroDescricao}</tipoLogradouro>" +
            "<logradouro>${ob.imovel.logradouro.nome}</logradouro>" +
            "<numero>${ob.imovel.numero}</numero>"
          
          se(!Caracteres.vazio(ob.imovel.complemento)) {
            xmlAlvara = xmlAlvara + "<complemento>${ob.imovel.complemento}</complemento>"
          }
          xmlAlvara = xmlAlvara + "<bairro>${ob.imovel.bairro.nome}</bairro>" +
            "</enderecoObra>"
          
          unidadeMedida = ob.unidadeMedida.valor == 'OUTROS' ? 'Outros' : ob.unidadeMedida.valor;
          xmlAlvara = xmlAlvara + "<unidadeMedida>${unidadeMedida}</unidadeMedida>"
          se(unidadeMedida != 'M2') {
            medidaFormatada = ob.medida.toString();
            med = medidaFormatada.direita(2);
            se(med in (regex)){
              medidaFormatada = medidaFormatada + '0';
            }
            xmlAlvara = xmlAlvara + "<valorUnidadeMedida>${medidaFormatada}</valorUnidadeMedida>"
          }
          
          //Áreas da obra
          areaInexistente = FonteTributos.obras.sisobra.novo.busca(criterio: "idObra = ${ob.id}", primeiro: true);
          
          se(!areaInexistente && unidadeMedida == 'M2'){
            erros = erros + "A obra ${ob.codigo} não possui as informações refente ao SISOBRA."
            html.escrever('<tr><td>' + "${ob.codigo}" + '</td><td>A obra não possui as informações refente ao SISOBRA</td></tr>'); 
          }
          
          areas = FonteTributos.obras.sisobra.novo.busca(criterio: "idObra = ${ob.id}", ordenacao: "tipoArea desc");
          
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
                  "<areaCoberta>${area.areaCoberta}</areaCoberta>" +
                  "<areaDescoberta>${area.areaDescoberta}</areaDescoberta>" +
                  "</areaComplementar>"
              }
            }
            xmlAlvara = xmlAlvara + "</area>"
          }
          
          //Proprietario da obra
          xmlAlvara = xmlAlvara + "<proprietarioObra>"
          se(ob.imovel.responsavel.tipoPessoa.valor == 'JURIDICA') {
            xmlAlvara = xmlAlvara + "<cnpj>${ob.imovel.responsavel.cpfCnpj}</cnpj>"
            
          }
          se(ob.imovel.responsavel.tipoPessoa.valor == 'FISICA') {
            xmlAlvara = xmlAlvara + "<cpf>${ob.imovel.responsavel.cpfCnpj}</cpf>"
          }
          xmlAlvara = xmlAlvara + "</proprietarioObra>"
          
          //Informações adicionais da obra
          xmlAlvara = xmlAlvara + "<infoAdicionais>"
          se(!Caracteres.vazio(ob.nroProcesso)) {
            xmlAlvara = xmlAlvara + "<numeroProcesso>${Caracteres.esquerda(ob.nroProcesso, 20)}</numeroProcesso>"
          }
          
          respProjetoExecucao =  FonteTributos.obra.responsaveistecnicos.busca(parametros: [idObra: ob.id], criterio : "responsabilidade = 'PROJETO_EXECUCAO'", primeiro : true);
          imprimir "respProjetoExecucao " + respProjetoExecucao
          se(respProjetoExecucao.id){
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
            
            respExecucao = FonteTributos.obra.responsaveistecnicos.busca(parametros: [idObra: ob.id], criterio : "responsabilidade = 'EXECUCAO'", primeiro : true);
            respProjeto = FonteTributos.obra.responsaveistecnicos.busca(parametros: [idObra: ob.id], criterio : "responsabilidade = 'PROJETO'", primeiro : true);
            
            se(respExecucao.id){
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
            
            se(respProjeto.id){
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
          
          se(!Caracteres.vazio(ob.observacao)) {
            xmlAlvara = xmlAlvara + "<observacao>${ob.observacao}</observacao>"
          }
          
          xmlAlvara = xmlAlvara + "</infoAdicionais>"
          xmlAlvara = xmlAlvara + "</infAlvara>"+
            "</Alvara>";
          
          alvaras << xmlAlvara;
          tamanhoArquivo << alvaras;
          
          //Verifica a quantidade maxima de registros que pode ser enviada em cada lote
          idx += 1;
        }
        
        se(idx == 20){
          xmlfinal = "<sisobraPref versao='${version}'>" + alvaras.join('') + "</sisobraPref>";
          
          //Remove Caracteres Especiais
          xmlfinal = xmlfinal.expressao(~/[à|á|ã|â]/).substituirPor("a")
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
          .expressao(~/[ª]/).substituirPor(" ")
          .expressao(~/[²]/).substituirPor("")
          .expressao(~/[\n]/).substituirPor("");
          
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
    }
  }
  
  se(tamanhoArquivo.size > 0){
    
    xmlfinal = "<sisobraPref versao='${version}'>" + alvaras.join('') + "</sisobraPref>";
    
    //Remove Caracteres Especiais
    xmlfinal = xmlfinal.expressao(~/[à|á|ã|â]/).substituirPor("a")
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
    .expressao(~/[ª]/).substituirPor(" ")
    .expressao(~/[²]/).substituirPor("")
    .expressao(~/[\n]/).substituirPor("");
    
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
    Notificacao.nova("[Sisobra] Não existem alvarás pendentes de envio para a competência informada.").para(usuario.id).enviar();
  }
}

Scripts.exportar(montarXmlAlvara: montarXmlAlvara);