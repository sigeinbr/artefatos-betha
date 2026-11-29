ConveniosRecebidosDados = Dados.convenio.v1.conveniosRecebidos
ConveniosAditivosDados = Dados.convenio.v1.conveniosAditivos 
ConveniosRepassadosDados = Dados.convenio.v1.conveniosRepassados
ConveniosEntidades = Dados.contabilidade.v1.entidades
fonteConvenioSituacao = Dados.convenio.v1.convenioSituacao;
entidade = "" + parametros.idEntidade
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 

//@CON-55328: Alterado para que use a data do parâmetro de configurações do primeiro envio para a busca das informações
// dtPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio 
// ano = Numeros.numero(Caracteres.esquerda(dtPrimeiroEnvio,4));

//------------------------------------------------
//Busca a configuração do transparência
//------------------------------------------------
fieldsCfgTransparencia = "entidade.id, entidade.cnpj, entidade.nome, dataHoraUltimoEnvio, emailRetorno, chaveAcesso, cnpj, dataPrimeiroEnvioCloud"
filtroCfgTransparencia = "entidade.id = " + entidade + ""
def dataPrimeiroEnvioFonte = Dados.contabilidade.v1.parametroTransparencia.busca(criterio: filtroCfgTransparencia, campos: fieldsCfgTransparencia,primeiro:true)?.dataPrimeiroEnvioCloud.formatar('yyyy-MM-dd')?:ano
ano = Numeros.numero(Caracteres.esquerda(dataPrimeiroEnvioFonte,4))

/*************************************************************************************
  Identifica os Convênios Recebidos
**************************************************************************************/

limpaTexto = { texto,tamanho ->
  texto = texto.substituir("|"," ")
  .substituir("´´","")
  .substituir("º","")
  .substituir(";",",")
  .substituir("\n","")
  .substituir("–","-")
  .substituir("“","")
  .substituir("”","");
  texto = texto.esquerda(tamanho);
  retornar texto;
}

filtro = "convenio.entidade.id = " + entidade; 
fields = "convenio.numeroConvenio, convenio.entidade.id,concedente.nome,concedente.tipoPessoa,concedente.cnpj,concedente.cpf,convenio.dataAssinatura,convenio.dataInicio,convenio.dataTermino,convenio.objeto,convenio.valorRepasse,convenio.valorContrapartida,convenio.valorGlobal,convenio.modalidade.descricao,convenio.atoAutorizativo.dataPublicacao,convenio.id";
arquivoConvenios = Arquivo.novo('cadastroconvenios.txt','txt', [encoding: 'iso-8859-1' ]);
arquivoConvenios.escrever("/");
arquivoConvenios.novaLinha();
arquivoConvenios.escrever('Convenios');
arquivoConvenios.novaLinha();
arquivoConvenios.escrever('Convenio;OrgaoConc;Benific;Categoria;Situacao;DtSituacao;DtAssinatura;DtInicio;DtVencto;NumLei;Objeto;ValorRepasse;ValorContra;ValorTotal;ConvSuperior;ConvAdvogado;DtLeiConvenio;NroDiario;DtPublicacao;Competencia;ConvTipo;ConvTipoDesc;ArqTxt;ConvEsfera;NroParcela;TipoPrestacao;Rubrica;Portaria;UnidadeMedida;NroProcesso;TipoAditivo;Natureza;NroEmpenho;ConvObra;ConvTce;ConvAditivo;Funcao;PortariaFunc;DescAditivo;Clausula;Credor;CnpjBeneficiario;Operacao');
arquivoConvenios.novaLinha();

auxSituacao = ""
auxDataSituacao = ""
auxDtPublicacao = ""
auxConvTipoDesc = ""

cadastroConveniosRecebidos = ConveniosRecebidosDados.busca(criterio: filtro, campos: fields);
percorrer(cadastroConveniosRecebidos){item ->
  se (Datas.ano(item.convenio.dataAssinatura) >= ano) {
     numConvenio = item.convenio.numeroConvenio;
     numConvenio = Caracteres.esquerda(numConvenio.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-"),16);
    

     arquivoConvenios.escrever(numConvenio + ";"); // Numero Convênio
     nomeConcedente = item.concedente.nome;
     nomeConcedente = nomeConcedente.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-");           
     nomeConcedente = Caracteres.esquerda(nomeConcedente,50)
     arquivoConvenios.escrever(nomeConcedente + ";");  // Órgão Concedente
    
     idBeneficiario = item.convenio.entidade.id;
     cnpjBeneficiario = ""   
     cadastroEntidades = ConveniosEntidades.busca(criterio:"id =" + idBeneficiario, campos:"id,nome,cnpj");
     
     percorrer(cadastroEntidades){item2 ->
        cnpjBeneficiario = item2.cnpj; 
     	arquivoConvenios.escrever(Caracteres.esquerda(item2.nome,50) + ";"); //Beneficiario
        }  
    
     recebidoSituacao = fonteConvenioSituacao.busca(criterio:  "convenio.id = " + item.convenio.id,campos: "id,situacaoConvenio(tipoSituacao(descricao), data)",ordenacao: "data desc",primeiro:true)

     arquivoConvenios.escrever("Recebidos" + ";"); //Categoria
     auxSituacao = recebidoSituacao?.situacaoConvenio?.tipoSituacao?.descricao?:""
     arquivoConvenios.escrever(auxSituacao + ";");//Situacao
     auxDataSituacao = (recebidoSituacao?.id > 0 ? (recebidoSituacao?.situacaoConvenio?.data?.formatar('yyyy-MM-dd')) : "")
     arquivoConvenios.escrever(auxDataSituacao + ";");//DtSituacao
     arquivoConvenios.escrever(item.convenio.dataAssinatura.formatar('yyyy-MM-dd') + ";");//DtAssinatura
     arquivoConvenios.escrever(item.convenio.dataInicio.formatar('yyyy-MM-dd') + ";");//DtInicio
     arquivoConvenios.escrever(item.convenio.dataTermino.formatar('yyyy-MM-dd') + ";");//DtVencto
     arquivoConvenios.escrever("1;");

     objConvenio = limpaTexto(item.convenio.objeto,255)
     try{
         arquivoConvenios.escrever(objConvenio + ";");  //Objeto
       }catch(e){            
         stringError = "$e"
         condicao = false;
         while(condicao == false){
           if(stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/).encontrouPadrao() == true){          
              encontraErro = stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/);
              posicaoFinal = 0;
              percorrer(encontraErro){ posicao ->
                posicaoFinal = posicao.posicaoFinal()
              }
             encontraErro = stringError.subTexto(posicaoFinal,stringError.tamanho() - posicaoFinal).replaceAll(/\[|\]|\s/,"").split("")[0]              
             objConvenio = objConvenio.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                    
                  arquivoConvenios.escrever(objConvenio + ";");  //Objeto  
                  condicao = true;              
                }catch(err){
                  stringError = "$err"              
                  continue;
                }            
           }else{
             suspender(stringError)
           }  
         }      
       } 

     arquivoConvenios.escrever(item.convenio.valorRepasse + ";");//ValorRepasse
     arquivoConvenios.escrever(item.convenio.valorContrapartida + ";");//ValorContra
     arquivoConvenios.escrever(item.convenio.valorGlobal + ";");//ValorTotal
     arquivoConvenios.escrever(";");//ConvSuperior
     arquivoConvenios.escrever(";");//ConvAdvogado
     arquivoConvenios.escrever(";");//DtLeiConvenio
     arquivoConvenios.escrever(";");//NroDiario
     auxDtPublicacao = (item?.convenio?.atoAutorizativo?.id > 0 ? (item?.convenio?.atoAutorizativo?.dataPublicacao?.formatar('yyyy-MM-dd')) : "")
     arquivoConvenios.escrever(auxDtPublicacao + ";");//DtPublicacao
     arquivoConvenios.escrever(";");//Competencia
     arquivoConvenios.escrever(";");//ConvTipo
     auxConvTipoDesc = item?.convenio?.modalidade?.descricao?:""
     arquivoConvenios.escrever(auxConvTipoDesc + ";");//ConvTipoDesc
     arquivoConvenios.escrever(";");//ArqTxt
     arquivoConvenios.escrever(";");//ConvEsfera
     arquivoConvenios.escrever(";");//NroParcela
     arquivoConvenios.escrever(";");//TipoPrestacao
     arquivoConvenios.escrever(";");//Rubrica
     arquivoConvenios.escrever(";");//Portaria
     arquivoConvenios.escrever(";");//UnidadeMedida
     arquivoConvenios.escrever(";");//NroProcesso
     arquivoConvenios.escrever(";");//TipoAditivo
     arquivoConvenios.escrever(";");//Natureza 
     arquivoConvenios.escrever(";");//NroEmpenho
     arquivoConvenios.escrever(";");//ConvObra
     arquivoConvenios.escrever(";");//ConvTce
     arquivoConvenios.escrever(";");//ConvAditivo
     arquivoConvenios.escrever(";");//Funcao
     arquivoConvenios.escrever(";");//PortariaFunc
     arquivoConvenios.escrever(";");//DescAditivo
     arquivoConvenios.escrever(";");//Clausula
     arquivoConvenios.escrever(";");//Credor
     arquivoConvenios.escrever(cnpjBeneficiario + ";");//CnpjBeneficiario        
     arquivoConvenios.escrever("I");//Operacao
     arquivoConvenios.novaLinha(); 
    }  
}

/*************************************************************************************
  Identifica os aditivos de Convênio - Sem id do convênio principal na chave
**************************************************************************************/

CnpjBeneficiario = " "
idIdentifica = " "
filtro2 = "entidade.id = " + entidade 
fields2 = "convenio.numeroConvenio,aditivo,convenio.id,convenio.objeto,dataAssinatura,dataTermino,justificativa,valorRepasse,convenio.entidade.id,valorContrapartida,valorGlobal,entidade.id, tipoAditivo(descricao, tipo), convenio.atoAutorizativo.dataPublicacao,convenio.id, convenio.dataTermino";
cadastroAditivosConvenios = ConveniosAditivosDados.busca(criterio: filtro2, campos: fields2);

percorrer(cadastroAditivosConvenios){ aditivo ->  
   se (Datas.ano(aditivo.dataAssinatura) >= ano) {
    
       // Identifica a categoria do aditivo

       idIdentifica = aditivo.convenio.id 
       nomeConvenente = ""
       cpfCnpjConvenente = ""
       identificaCategoria = ""
       
       cadastroConveniosCategoria = ConveniosRepassadosDados.busca(criterio:"convenio.id =" + idIdentifica, campos:"convenio.id,convenente.cpf,convenente.cnpj,convenente.nome,convenente.tipoPessoa, convenente.id ");
       percorrer(cadastroConveniosCategoria){repassado -> 
          nomeConvenente = repassado.convenente.nome
            se(repassado.convenente.tipoPessoa == "FISICA") {
                   cpfCnpjConvenente = repassado.convenente.cpf 
            }senao{
                   cpfCnpjConvenente = repassado.convenente.cnpj 
            }                        
            se (repassado.convenente.id != ""){
              identificaCategoria = "Repassados"
            } senao {
              identificaCategoria = "Recebidos"
            }                      
       }             
              
       //Identifica o concedente do aditivo
            
         idEntidade = aditivo.convenio.entidade.id;
         cnpjEntidade = "" 
         nomeEntidade = "" 
         cadastroEntidades = ConveniosEntidades.busca(criterio:"id =" + idEntidade, campos:"nome,cnpj");     
         percorrer(cadastroEntidades){aditivoConcedenteRecebido ->                
                cnpjEntidade = aditivoConcedenteRecebido.cnpj
                nomeEntidade = Caracteres.esquerda(aditivoConcedenteRecebido.nome,50)
         }
     
         nomeConcedente = " "  
             cadastroConveniosRecebidos = ConveniosRecebidosDados.busca(criterio: "convenio.id ="+ idIdentifica, campos: "concedente.nome");       
             percorrer(cadastroConveniosRecebidos){aditivoConcedenteRepassado ->
                 nomeConcedente = Caracteres.esquerda(aditivoConcedenteRepassado.concedente.nome.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-"),50);
               se (nomeConcedente != ""){
                  identificaCategoria = "Recebidos"
               }            
         }  

       // Numero do Convênio
       numConvenio = Caracteres.esquerda(aditivo.aditivo.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-"),16);
       arquivoConvenios.escrever(numConvenio + ";");
       
       // Orgão Concedente e Beneficiario  
       aditivoSituacao = fonteConvenioSituacao.busca(criterio:  "convenio.id = " + aditivo.convenio.id,campos: "id,situacaoConvenio(tipoSituacao(descricao), data)",ordenacao: "data desc",primeiro:true)

       se (identificaCategoria == "Recebidos"){
          arquivoConvenios.escrever(nomeConcedente + ";") //Orgão Concedente
          arquivoConvenios.escrever(nomeEntidade + ";") //Beneficiario
       }senao{
          arquivoConvenios.escrever(nomeEntidade + ";") // Orgão Concedente
          arquivoConvenios.escrever(Caracteres.esquerda(nomeConvenente, 50) + ";") //Beneficiario
       }       
       
       arquivoConvenios.escrever(identificaCategoria + ";")    
       auxSituacao = aditivoSituacao?.situacaoConvenio?.tipoSituacao?.descricao?:""
       arquivoConvenios.escrever(auxSituacao + ";");//Situacao
       auxDataSituacao = (aditivoSituacao?.id > 0 ? (aditivoSituacao?.situacaoConvenio?.data?.formatar('yyyy-MM-dd')) : "")
       arquivoConvenios.escrever(auxDataSituacao + ";");//DtSituacao
       arquivoConvenios.escrever(aditivo.dataAssinatura.formatar('yyyy-MM-dd') + ";");//DtAssinatura
       arquivoConvenios.escrever(aditivo.dataAssinatura.formatar('yyyy-MM-dd') + ";");//DtInicio
       dataTermino = (aditivo.dataTermino.formatar('yyyy-MM-dd') == "1800-01-01" ? aditivo.convenio.dataTermino.formatar('yyyy-MM-dd') : aditivo.dataTermino.formatar('yyyy-MM-dd') );
       arquivoConvenios.escrever(dataTermino + ";");//DtVencto
       arquivoConvenios.escrever("1;");//NumLei Definido uma valor padrão campo não usado.

       objConvenio = limpaTexto(aditivo.convenio.objeto,255)
       try{
         arquivoConvenios.escrever(objConvenio + ";");  //Objeto
       }catch(e){            
         stringError = "$e"
         condicao = false;
         while(condicao == false){
           if(stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/).encontrouPadrao() == true){          
              encontraErro = stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/);
              posicaoFinal = 0;
              percorrer(encontraErro){ posicao ->
                posicaoFinal = posicao.posicaoFinal()
              }
             encontraErro = stringError.subTexto(posicaoFinal,stringError.tamanho() - posicaoFinal).replaceAll(/\[|\]|\s/,"").split("")[0]              
             objConvenio = objConvenio.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                    
                  arquivoConvenios.escrever(objConvenio + ";");  //Objeto 
                  condicao = true;              
                }catch(err){
                  stringError = "$err"              
                  continue;
                }            
           }else{
             suspender(stringError)
           }  
         }      
       }  

       arquivoConvenios.escrever(aditivo.valorRepasse + ";");//ValorRepasse
       arquivoConvenios.escrever(aditivo.valorContrapartida + ";");//ValorContra
       arquivoConvenios.escrever(aditivo.valorGlobal + ";");//ValorTotal
       arquivoConvenios.escrever(aditivo.convenio.numeroConvenio + ";");//ConvSuperior
       arquivoConvenios.escrever(";");//ConvAdvogado
       arquivoConvenios.escrever(";");//DtLeiConvenio
       arquivoConvenios.escrever(";");//NroDiario
       auxDtPublicacao = (aditivo?.convenio?.atoAutorizativo?.id > 0 ? (aditivo?.convenio?.atoAutorizativo?.dataPublicacao?.formatar('yyyy-MM-dd')) : "")
       arquivoConvenios.escrever(auxDtPublicacao + ";");//DtPublicacao
       arquivoConvenios.escrever(";");//Competencia
       arquivoConvenios.escrever(";");//ConvTipo
       auxConvTipoDesc = aditivo?.tipoAditivo?.descricao?:""
       arquivoConvenios.escrever(auxConvTipoDesc + ";");//ConvTipoDesc
       arquivoConvenios.escrever(";");//ArqTxt
       arquivoConvenios.escrever(";");//ConvEsfera
       arquivoConvenios.escrever(";");//NroParcela
       arquivoConvenios.escrever(";");//TipoPrestacao
       arquivoConvenios.escrever(";");//Rubrica
       arquivoConvenios.escrever(";");//Portaria
       arquivoConvenios.escrever(";");//UnidadeMedida
       arquivoConvenios.escrever(";");//NroProcesso
       
       tipoAditivo = "8";
       
       se (aditivo.tipoAditivo.tipo == "PRAZO") {
         tipoAditivo = "2";
       } senao {
         se (aditivo.tipoAditivo.tipo == "VALOR") {
           tipoAditivo = "3";
         } senao {
           se (aditivo.tipoAditivo.tipo == "PRAZO_VALOR") {
             tipoAditivo = "4";
           }           
         }
       }
     
       arquivoConvenios.escrever(tipoAditivo + ";");//TipoAditivo
       arquivoConvenios.escrever(";");//Natureza 
       arquivoConvenios.escrever(";");//NroEmpenho
       arquivoConvenios.escrever(";");//ConvObra
       arquivoConvenios.escrever(";");//ConvTce
       arquivoConvenios.escrever(aditivo.aditivo + ";");//ConvAditivo
       arquivoConvenios.escrever(";");//Funcao
       arquivoConvenios.escrever(";");       
       justificativaConv = limpaTexto(aditivo.justificativa,50);
       
     try{
         arquivoConvenios.escrever(justificativaConv + ";");  //Objeto
       }catch(e){            
         stringError = "$e"
         condicao = false;
         while(condicao == false){
           if(stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/).encontrouPadrao() == true){          
              encontraErro = stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/);
              posicaoFinal = 0;
              percorrer(encontraErro){ posicao ->
                posicaoFinal = posicao.posicaoFinal()
              }
             encontraErro = stringError.subTexto(posicaoFinal,stringError.tamanho() - posicaoFinal).replaceAll(/\[|\]|\s/,"").split("")[0]              
             justificativaConv = justificativaConv.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                    
                  arquivoConvenios.escrever(justificativaConv + ";");  //Objeto 
                  condicao = true;              
                }catch(err){
                  stringError = "$err"              
                  continue;
                }            
           }else{
             suspender(stringError)
           }  
         }      
       } 
       //arquivoConvenios.escrever(Caracteres.esquerda(justificativaConv,250) + ";"); //DescAditivo
       arquivoConvenios.escrever(";");//Clausula
       arquivoConvenios.escrever(";");//Credor       
         se (identificaCategoria == "Recebidos"){
            arquivoConvenios.escrever(cnpjEntidade + ";") // cnpj_beneficiario
         }senao{
            arquivoConvenios.escrever(cpfCnpjConvenente + ";") 
         } // cnpj_beneficiario                                               
       arquivoConvenios.escrever("D");//Operacao
       arquivoConvenios.novaLinha();
    }    
 }

/*************************************************************************************
  Identifica os aditivos de Convênio
**************************************************************************************/

CnpjBeneficiario = " "
idIdentifica = " "
filtro2 = "entidade.id = " + entidade 
fields2 = "convenio.numeroConvenio,aditivo,convenio.id,convenio.objeto,dataAssinatura,dataTermino,justificativa,valorRepasse,convenio.entidade.id,valorContrapartida,valorGlobal,entidade.id, tipoAditivo(descricao, tipo), convenio.atoAutorizativo.dataPublicacao,convenio.id,convenio.dataTermino";
cadastroAditivosConvenios = ConveniosAditivosDados.busca(criterio: filtro2, campos: fields2);

percorrer(cadastroAditivosConvenios){ aditivo ->  
   se (Datas.ano(aditivo.dataAssinatura) >= ano) {
              
       // Identifica a categoria do aditivo

       idIdentifica = aditivo.convenio.id 
       nomeConvenente = ""
       cpfCnpjConvenente = ""
       identificaCategoria = ""
       
       cadastroConveniosCategoria = ConveniosRepassadosDados.busca(criterio:"convenio.id =" + idIdentifica, campos:"convenio.id,convenente.cpf,convenente.cnpj,convenente.nome,convenente.tipoPessoa, convenente.id ");
       percorrer(cadastroConveniosCategoria){repassado -> 
          nomeConvenente = repassado.convenente.nome
            se(repassado.convenente.tipoPessoa == "FISICA") {
                   cpfCnpjConvenente = repassado.convenente.cpf 
            }senao{
                   cpfCnpjConvenente = repassado.convenente.cnpj 
            }                        
            se (repassado.convenente.id != ""){
              identificaCategoria = "Repassados"
            } senao {
              identificaCategoria = "Recebidos"
            }                      
       }             
              
       //Identifica o concedente do aditivo
            
         idEntidade = aditivo.convenio.entidade.id;
         cnpjEntidade = "" 
         nomeEntidade = "" 
         cadastroEntidades = ConveniosEntidades.busca(criterio:"id =" + idEntidade, campos:"nome,cnpj");     
         percorrer(cadastroEntidades){aditivoConcedenteRecebido ->                
                cnpjEntidade = aditivoConcedenteRecebido.cnpj
                nomeEntidade = Caracteres.esquerda(aditivoConcedenteRecebido.nome,50)
         }
     
         nomeConcedente = " "  
             cadastroConveniosRecebidos = ConveniosRecebidosDados.busca(criterio: "convenio.id ="+ idIdentifica, campos: "concedente.nome");       
             percorrer(cadastroConveniosRecebidos){aditivoConcedenteRepassado ->
                 nomeConcedente = Caracteres.esquerda(aditivoConcedenteRepassado.concedente.nome.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-"),50);
               se (nomeConcedente != ""){
                  identificaCategoria = "Recebidos"
               }            
         }  

       // Numero do Convênio
       numConvenioPrincipal = aditivo.convenio.numeroConvenio.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-");      
       numConvenio = Caracteres.esquerda(numConvenioPrincipal + "-" + aditivo.aditivo.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-"),16);
       arquivoConvenios.escrever(numConvenio + ";");       
       
       // Orgão Concedente e Beneficiario  
       aditivoSituacao = fonteConvenioSituacao.busca(criterio:  "convenio.id = " + aditivo.convenio.id,campos: "id,situacaoConvenio(tipoSituacao(descricao), data)",ordenacao: "data desc",primeiro:true)

       se (identificaCategoria == "Recebidos"){
          arquivoConvenios.escrever(nomeConcedente + ";") //Orgão Concedente
          arquivoConvenios.escrever(nomeEntidade + ";") //Beneficiario
       }senao{
          arquivoConvenios.escrever(nomeEntidade + ";") // Orgão Concedente
          arquivoConvenios.escrever(Caracteres.esquerda(nomeConvenente, 50) + ";") //Beneficiario
       }       
       
       arquivoConvenios.escrever(identificaCategoria + ";")    
       auxSituacao = aditivoSituacao?.situacaoConvenio?.tipoSituacao?.descricao?:""
       arquivoConvenios.escrever(auxSituacao + ";");//Situacao
       auxDataSituacao = (aditivoSituacao?.id > 0 ? (aditivoSituacao?.situacaoConvenio?.data?.formatar('yyyy-MM-dd')) : "")
       arquivoConvenios.escrever(auxDataSituacao + ";");//DtSituacao
       arquivoConvenios.escrever(aditivo.dataAssinatura.formatar('yyyy-MM-dd') + ";");//DtAssinatura
       arquivoConvenios.escrever(aditivo.dataAssinatura.formatar('yyyy-MM-dd') + ";");//DtInicio
       dataTermino = (aditivo.dataTermino.formatar('yyyy-MM-dd') == "1800-01-01" ? aditivo.convenio.dataTermino.formatar('yyyy-MM-dd') : aditivo.dataTermino.formatar('yyyy-MM-dd') );
       arquivoConvenios.escrever(dataTermino + ";");//DtVencto
       arquivoConvenios.escrever("1;");//NumLei Definido uma valor padrão campo não usado.

       objConvenio = limpaTexto(aditivo.convenio.objeto,255)
        try{
         arquivoConvenios.escrever(objConvenio + ";");  //Objeto
       }catch(e){            
         stringError = "$e"
         condicao = false;
         while(condicao == false){
           if(stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/).encontrouPadrao() == true){          
              encontraErro = stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/);
              posicaoFinal = 0;
              percorrer(encontraErro){ posicao ->
                posicaoFinal = posicao.posicaoFinal()
              }
             encontraErro = stringError.subTexto(posicaoFinal,stringError.tamanho() - posicaoFinal).replaceAll(/\[|\]|\s/,"").split("")[0]              
             objConvenio = objConvenio.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                    
                  arquivoConvenios.escrever(objConvenio + ";");  //Objeto  
                  condicao = true;              
                }catch(err){
                  stringError = "$err"              
                  continue;
                }            
           }else{
             suspender(stringError)
           }  
         }      
       } 

       arquivoConvenios.escrever(aditivo.valorRepasse + ";");//ValorRepasse
       arquivoConvenios.escrever(aditivo.valorContrapartida + ";");//ValorContra
       arquivoConvenios.escrever(aditivo.valorGlobal + ";");//ValorTotal
       arquivoConvenios.escrever(aditivo.convenio.numeroConvenio + ";");//ConvSuperior
       arquivoConvenios.escrever(";");//ConvAdvogado
       arquivoConvenios.escrever(";");//DtLeiConvenio
       arquivoConvenios.escrever(";");//NroDiario
       auxDtPublicacao = (aditivo?.convenio?.atoAutorizativo?.id > 0 ? (aditivo?.convenio?.atoAutorizativo?.dataPublicacao?.formatar('yyyy-MM-dd')) : "")
       arquivoConvenios.escrever(auxDtPublicacao + ";");//DtPublicacao
       arquivoConvenios.escrever(";");//Competencia
       arquivoConvenios.escrever(";");//ConvTipo
       auxConvTipoDesc = aditivo?.tipoAditivo?.descricao?:""
       arquivoConvenios.escrever(auxConvTipoDesc + ";");//ConvTipoDesc
       arquivoConvenios.escrever(";");//ArqTxt
       arquivoConvenios.escrever(";");//ConvEsfera
       arquivoConvenios.escrever(";");//NroParcela
       arquivoConvenios.escrever(";");//TipoPrestacao
       arquivoConvenios.escrever(";");//Rubrica
       arquivoConvenios.escrever(";");//Portaria
       arquivoConvenios.escrever(";");//UnidadeMedida
       arquivoConvenios.escrever(";");//NroProcesso
       
       tipoAditivo = "8";
       
       se (aditivo.tipoAditivo.tipo == "PRAZO") {
         tipoAditivo = "2";
       } senao {
         se (aditivo.tipoAditivo.tipo == "VALOR") {
           tipoAditivo = "3";
         } senao {
           se (aditivo.tipoAditivo.tipo == "PRAZO_VALOR") {
             tipoAditivo = "4";
           }           
         }
       }
     
       arquivoConvenios.escrever(tipoAditivo + ";");//TipoAditivo
       arquivoConvenios.escrever(";");//Natureza 
       arquivoConvenios.escrever(";");//NroEmpenho
       arquivoConvenios.escrever(";");//ConvObra
       arquivoConvenios.escrever(";");//ConvTce
       arquivoConvenios.escrever(aditivo.aditivo + ";");//ConvAditivo
       arquivoConvenios.escrever(";");//Funcao
       arquivoConvenios.escrever(";");
       justificativaConv = limpaTexto(aditivo.justificativa,50);
       
     try{
         arquivoConvenios.escrever(justificativaConv + ";");  //Objeto
       }catch(e){            
         stringError = "$e"
         condicao = false;
         while(condicao == false){
           if(stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/).encontrouPadrao() == true){          
              encontraErro = stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/);
              posicaoFinal = 0;
              percorrer(encontraErro){ posicao ->
                posicaoFinal = posicao.posicaoFinal()
              }
             encontraErro = stringError.subTexto(posicaoFinal,stringError.tamanho() - posicaoFinal).replaceAll(/\[|\]|\s/,"").split("")[0]              
             justificativaConv = justificativaConv.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                    
                  arquivoConvenios.escrever(justificativaConv + ";");  //Objeto 
                  condicao = true;              
                }catch(err){
                  stringError = "$err"              
                  continue;
                }            
           }else{
             suspender(stringError)
           }  
         }      
       } 
       arquivoConvenios.escrever(Caracteres.esquerda(justificativaConv,250) + ";"); //DescAditivo
       arquivoConvenios.escrever(";");//Clausula
       arquivoConvenios.escrever(";");//Credor       
         se (identificaCategoria == "Recebidos"){
            arquivoConvenios.escrever(cnpjEntidade + ";") // cnpj_beneficiario
         }senao{
            arquivoConvenios.escrever(cpfCnpjConvenente + ";") 
         } // cnpj_beneficiario                                               
       arquivoConvenios.escrever("I");//Operacao
       arquivoConvenios.novaLinha();
    }    
 }

/*************************************************************************************
   Identifica os Convênio Repassados
**************************************************************************************/
CnpjBeneficiario = " "
filtro = "convenio.entidade.id = " + entidade 
fields ="convenio.id,convenio.numeroConvenio,convenio.entidade.id,convenente.nome,convenente.tipoPessoa,convenente.cpf,convenente.cnpj,convenio.dataAssinatura,convenio.dataInicio,convenio.dataTermino,convenio.objeto,convenio.valorRepasse,convenio.valorContrapartida,convenio.valorGlobal,tipoRepasse.descricao, convenio.atoAutorizativo.dataPublicacao";
cadastroConveniosRepassados = ConveniosRepassadosDados.busca(criterio: filtro, campos: fields);
percorrer(cadastroConveniosRepassados){item6 ->

    // CON-56222: Criada regra para envio dos convênios com situação atualizada
    convenioSituacao = fonteConvenioSituacao.busca(criterio: "convenio.id = " + item6.convenio.id,campos: "id,situacaoConvenio(tipoSituacao(descricao), data)",ordenacao: "data desc",primeiro:true)
    auxDataSituacao = (convenioSituacao?.id > 0 ? (convenioSituacao?.situacaoConvenio?.data?.formatar('yyyy-MM-dd')) : "")

   se (Datas.ano(item6.convenio.dataAssinatura) >= ano || auxDataSituacao >= dataPrimeiroEnvioFonte) {

       numConvenio = item6.convenio.numeroConvenio;
       numConvenio = Caracteres.esquerda(numConvenio.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-"),16);     
       arquivoConvenios.escrever(numConvenio + ";");  // Numero Convênio

       idConcedente = item6.convenio.entidade.id;
       cnpjConcedente = ""   
       cadastroEntidades = ConveniosEntidades.busca(criterio:"id =" + idConcedente, campos:"id,nome,cnpj");
       percorrer(cadastroEntidades){item2 ->
         cnpjConcedente = item2.cnpj;          
         arquivoConvenios.escrever(Caracteres.esquerda(item2.nome,50) + ";"); // Orgão Concedente
        } 
     
      //  convenioSituacao = fonteConvenioSituacao.busca(criterio:  "convenio.id = " + item6.convenio.id,campos: "situacaoConvenio(tipoSituacao(descricao), data)",ordenacao: "data desc",primeiro:true)

       nomeConvenente = item6.convenente.nome.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-")
       arquivoConvenios.escrever(Caracteres.esquerda(nomeConvenente,50) + ";"); // Beneficiario
       arquivoConvenios.escrever("Repassados;");// Categoria 
       auxSituacao = convenioSituacao?.situacaoConvenio?.tipoSituacao?.descricao?:""
       arquivoConvenios.escrever(auxSituacao + ";");//Situacao
      //  auxDataSituacao = convenioSituacao?.situacaoConvenio?.data?.formatar('yyyy-MM-dd')?:""
       arquivoConvenios.escrever(auxDataSituacao + ";");//DtSituacao
       arquivoConvenios.escrever(item6.convenio.dataAssinatura.formatar('yyyy-MM-dd') + ";");//DtAssinatura
       arquivoConvenios.escrever(item6.convenio.dataInicio.formatar('yyyy-MM-dd') + ";");//DtInicio
       arquivoConvenios.escrever(item6.convenio.dataTermino.formatar('yyyy-MM-dd') + ";");//DtVencto
       arquivoConvenios.escrever("1;");

       objConvenio = limpaTexto(item6.convenio.objeto,255)
       try{
         arquivoConvenios.escrever(objConvenio + ";");  //Objeto
       }catch(e){            
         stringError = "$e"
         condicao = false;
         while(condicao == false){
           if(stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/).encontrouPadrao() == true){          
              encontraErro = stringError.expressao(~/Caracteres com problemas \(entre \[\]\):/);
              posicaoFinal = 0;
              percorrer(encontraErro){ posicao ->
                posicaoFinal = posicao.posicaoFinal()
              }
             encontraErro = stringError.subTexto(posicaoFinal,stringError.tamanho() - posicaoFinal).replaceAll(/\[|\]|\s/,"").split("")[0]              
             objConvenio = objConvenio.replace(BaseCodec.padrao64().decodifica(BaseCodec.padrao64().codifica(encontraErro).texto(), 'UTF-8').texto(),'')            
             try{                    
                  arquivoConvenios.escrever(objConvenio + ";");  //Objeto  
                  condicao = true;              
                }catch(err){
                  stringError = "$err"              
                  continue;
                }            
           }else{
             suspender(stringError)
           }  
         }      
       } 

       arquivoConvenios.escrever(item6.convenio.valorRepasse + ";");//ValorRepasse
       arquivoConvenios.escrever(item6.convenio.valorContrapartida + ";");//ValorContra
       arquivoConvenios.escrever(item6.convenio.valorGlobal + ";");//ValorTotal
       arquivoConvenios.escrever(";");//ConvSuperior
       arquivoConvenios.escrever(";");//ConvAdvogado
       arquivoConvenios.escrever(";");//DtLeiConvenio
       arquivoConvenios.escrever(";");//NroDiario
       auxDtPublicacao = (item6?.convenio?.atoAutorizativo?.id > 0 ? (item6?.convenio?.atoAutorizativo?.dataPublicacao?.formatar('yyyy-MM-dd')) : "")
       arquivoConvenios.escrever(auxDtPublicacao + ";");//DtPublicacao
       arquivoConvenios.escrever(";");//Competencia
       arquivoConvenios.escrever(";");//ConvTipo
       auxConvTipoDesc = item6?.tipoRepasse?.descricao?:""
       arquivoConvenios.escrever(auxConvTipoDesc + ";");//ConvTipoDesc
       arquivoConvenios.escrever(";");//ArqTxt
       arquivoConvenios.escrever(";");//ConvEsfera
       arquivoConvenios.escrever(";");//NroParcela
       arquivoConvenios.escrever(";");//TipoPrestacao
       arquivoConvenios.escrever(";");//Rubrica
       arquivoConvenios.escrever(";");//Portaria
       arquivoConvenios.escrever(";");//UnidadeMedida
       arquivoConvenios.escrever(";");//NroProcesso
       arquivoConvenios.escrever(";");//TipoAditivo
       arquivoConvenios.escrever(";");//Natureza 
       arquivoConvenios.escrever(";");//NroEmpenho
       arquivoConvenios.escrever(";");//ConvObra
       arquivoConvenios.escrever(";");//ConvTce
       arquivoConvenios.escrever(";");//ConvAditivo
       arquivoConvenios.escrever(";");//Funcao
       arquivoConvenios.escrever(";");//PortariaFunc
       arquivoConvenios.escrever(";");//DescAditivo
       arquivoConvenios.escrever(";");//Clausula
       arquivoConvenios.escrever(";");//Credor
       se(item6.convenente.tipoPessoa == "FISICA") {
            arquivoConvenios.escrever(item6.convenente.cpf + ";") 
          }senao{
            arquivoConvenios.escrever(item6.convenente.cnpj +";");
          }  
       arquivoConvenios.escrever("I");//Operacao
       arquivoConvenios.novaLinha(); 
   }
}
Resultado.arquivo(arquivoConvenios);

retornar arquivoConvenios; 
