
/*********************************************NOTA IMPORTANTE**********************************************************/
/*    Este é um modelo padrão de script para o cancelamento de numeros baixas enviado para o banco,via webservice.    */
/*    O modelo a seguir deve ser alterado, pois ele visa  efetuar o cancelemento para o layout do convênio            */ 
/*    "Leiaute de arquivo Eletrônico -webservice xml cobrança bancária caixa 38.239 v004 micro".                      */                                                
/*    # A EXECUÇÃO DESTE SCRIPT É FEITA MANUALMENTE UTILIZANDO PARAMETROS.                                            */
/*    # O MODELO NÃO SE UTILIZA DE COMPONENTES, OU SEJA, A SELEÇÃO DE DADOS, ENVIO E RECEBIMENTO DE RESPOSTAS         */  
/*      ESTÃO TODOS NESTE SCRIPT.                                                                                     */                                                                               
/*    # O AGENDAMENTO NÃO É NECESSÁRIO. Mas caso queria que o mesmo seja executado algun(s) vez(es) ao dia, logo pode */
/*      criado os devidos agendamentos e informando os parâmetros necessários                                         */
/**********************************************************************************************************************/  

FonteTributos = Dados.tributos.v2;

numConvenio = parametros.nroConvenio.selecionado;
codBarras =  parametros.codigoBarras?.valor; 
repNumerica = parametros.represNumerica?.valor;
nossoNumeroCaixa = parametros.nossoNumero?.valor ;
vctoInicial = parametros.dataVcto?.valor ;
vctoFinal = parametros.dataVcto2?.valor ;
numBaixa = parametros.numeroBaixa?.valor ;
contribuintes = parametros.contribuinte.selecionados ;


//convenio = FonteTributos.convenios.busca(criterio: "nroConvenio = '${numConvenio}'", primeiro: true);
convenio = FonteTributos.convenios.busca(criterio: "id = ${numConvenio}", primeiro: true);

se(!convenio.$usaValidadeNroBaixa || convenio.$usaValidadeNroBaixa.valor != 'SIM') {
  suspender 'Convênio ( Descrição:'+convenio.descricao+' ) não utiliza cobrança registrada';
 }

codigoBeneficiario = Caracteres.repetir("0", 7 - ("" + convenio.nroConvenio).tamanho()) + convenio.nroConvenio;
unidade = convenio.agenciaBancaria.nroAgencia;

entidade = Dados.suite.licenciamento.v1.entidades.busca(primeiro: true);  
cnpjEntidade = entidade.cnpj;  
 
usuarioServico = "SGCBS02P";  
operacao = 'BAIXA_BOLETO'; 
SOAPAction = 'BaixaBoleto'  

filtros = [];
filtros << "convenio.id = ${numConvenio}";
se (codBarras) {
  filtros << "codigoBarras = '${codBarras}'";  
}
se (repNumerica) {
  filtros << "represNumerica = '${repNumerica}'";
}
se (nossoNumeroCaixa) {
  filtros << "nossoNumero = '${nossoNumeroCaixa}'";
}
se (vctoInicial) {
  filtros << "dtVencimento  >='${Datas.formatar(vctoInicial, 'yyyy-MM-dd') }' and  dtVencimento  <= '${Datas.formatar(vctoFinal, 'yyyy-MM-dd')}' ";
}
se (numBaixa) {
  filtros << "numeroBaixa = ${numBaixa}";
}

se (contribuintes != []) {
  contribuinteFilter = contribuintes.join(',')
  
  se (contribuinteFilter) {
    filtros << "contribuinte.id in (${contribuinteFilter})"
  }
}



imprimir filtros.join(' and ');

guias = FonteTributos.guiasEmitidas.busca(criterio: filtros.join(' and '));
se (guias.size() == 0) {
  imprimir 'Verificar filtros informados, pois não foi encontrada nenhuma guia para ser transmitida!';
}

urlServico = "https://barramento.caixa.gov.br/sibar/ManutencaoCobrancaBancaria/Boleto/Externo"
 

percorrer (guias) { guia ->
  
   nossoNumero = "14" + Caracteres.repetir("0", 15 - ("" + guia.numeroBaixa ).tamanho()) + guia.numeroBaixa ;
   valorAuth = Caracteres.substituir(Caracteres.repetir("0", 16 - ("" + Numeros.trunca(guia.valorDevido, 2)).tamanho()) + Numeros.trunca(guia.valorDevido, 2), '.', ''); 
   dtVencimentoAuth = Datas.formatar(guia.dataVcto, 'ddMMyyyy');
   cpfCnpjBeneficiario = cnpjEntidade;
   pagador = guia.contribuinte.nome;
   autenticacao = "${codigoBeneficiario}${nossoNumero}${dtVencimentoAuth}${valorAuth}${cpfCnpjBeneficiario}" ;
   autenticacao = Hash.padraoSHA256().codifica(autenticacao).base64() ;

xml = Arquivo.novo('CobRegistrada.xml', 'xml', [indentar: 'S']);
      xml.escreverInicioDocumento('ISO-8859-1', '1.0', false)
          xml.escreverInicioElemento('soapenv:Envelope')
              xml.escreverAtributo('xmlns:soapenv', 'http://schemas.xmlsoap.org/soap/envelope/')
              xml.escreverAtributo('xmlns:ext', 'http://caixa.gov.br/sibar/manutencao_cobranca_bancaria/boleto/externo')
              xml.escreverAtributo('xmlns:sib', 'http://caixa.gov.br/sibar')
                  xml.escreverInicioElemento('soapenv:Header')
                  xml.escreverFimElemento()
                  xml.escreverInicioElemento('soapenv:Body')
                      xml.escreverInicioElemento('ext:SERVICO_ENTRADA')
                          xml.escreverInicioElemento('sib:HEADER')
                              xml.escreverElementoTexto('VERSAO', '1.0')
                              xml.escreverElementoTexto('AUTENTICACAO', "${autenticacao}")
                              xml.escreverElementoTexto('USUARIO_SERVICO', "${usuarioServico}")
//                              xml.escreverElementoTexto('USUARIO',"${usuario.id}")    
                              xml.escreverElementoTexto('OPERACAO', "${operacao}")
                              xml.escreverElementoTexto('SISTEMA_ORIGEM', 'SIGCB')
                              xml.escreverElementoTexto('UNIDADE', "${unidade}")
                              xml.escreverElementoTexto('DATA_HORA', "${Datas.formatar(Datas.hoje(), 'yyyyMMddHHmmss')}")
                          xml.escreverFimElemento()
                          xml.escreverInicioElemento('DADOS')
                              xml.escreverInicioElemento('BAIXA_BOLETO')
                                      xml.escreverElementoTexto('CODIGO_BENEFICIARIO', "${codigoBeneficiario}")
                                      xml.escreverElementoTexto('NOSSO_NUMERO', "${nossoNumero}")
                              xml.escreverFimElemento()
                          xml.escreverFimElemento()
                      xml.escreverFimElemento()
                   xml.escreverFimElemento() 
       xml.escreverFimDocumento()
  
       xml.fechar();

    conteudoXML = "";
    xml = Arquivo.ler(xml, 'xml')
    percorrer(enquanto: { xml.contemProximo() }) {
        xml.proximo()
        conteudoXML += xml.xml();
    }
	xml.fechar()
     imprimir '----------------------------------------DADOS ENVIADOS---------------------------------------------------------';
     imprimir conteudoXML;
    
      resposta = Http.servico(urlServico)
    		  .cabecalho("SOAPAction", SOAPAction)
    		  .cabecalho("Operation", operacao)
    		  .cabecalho("Content-Type", "text/xml; charset=utf-8")
    		  .cabecalho("Content-Length", "${conteudoXML.tamanho()}")
    		  .POST(conteudoXML);
  

  
    xmlResposta = Arquivo.novo('Resposta.xml', 'xml', [indentar: 'S']);
  	xmlResposta.escrever(resposta.conteudo());
  	xmlResposta.fechar();
  	xmlResposta = Arquivo.ler(xmlResposta, 'xml');
  
    
      dadosIntegracao = [
          integrado: false
      ];
  
  
    percorrer(enquanto:{xmlResposta.contemProximo()}) {
      xmlResposta.proximo();
      
      se(xmlResposta.contemValor() && xmlResposta.nome() == 'MSG_RETORNO' ){
          imprimir '----------------------------------------ERRO---------------------------------------------------------';
          imprimir xmlResposta.valor() ;
          msgRetorno = xmlResposta.valor() ;
          
        } 
      
      se(xmlResposta.contemValor() && xmlResposta.nome() == 'EXCECAO' ){ 
          imprimir '----------------------------------------VERFICAR EXCECÃO---------------------------------------------------------';   
          imprimir xmlResposta.valor()   
          dadosIntegracao = [
            integrado: true
          ]
        } 
    }
	xmlResposta.fechar()
    se  (dadosIntegracao.integrado == false) {
           imprimir '----------------------------------------BAIXA REALIZADA COM SUCESSO---------------------------------------------------------';
          msg =  Notificacao.nova(' Guia de   :' + "'${pagador}'" + 'Numero de baixa : ' + "${guia.numeroBaixa}"+ '  baixada com sucesso !') ;
          msg.para(usuario.id) ;
          msg.enviar() ;
    } senao {
          msg =  Notificacao.nova(msgRetorno + ' Guia de   :' + "'${pagador}'" + ', Numero de baixa : ' + "${guia.numeroBaixa}" + '  BAIXA DA GUIA NÃO REALIZADA ' ) ;
          msg.para(usuario.id) ;
          msg.enviar() ;
    }
    
        FonteTributos.numeroBaixa.altera(parametros: [nroBaixa: guia.numeroBaixa], conteudo: dadosIntegracao)
  
}
 
