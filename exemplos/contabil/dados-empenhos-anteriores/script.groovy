/*
Verificar a chave completa a ser gravada no dado_transparencia
deverá ser excluido todo empenho anterior que não existir o empenho
verificar para quais anos devem ser gerados os dados

Chave primaria
I_EXERCICIOS, I_EMPENHOS_ANT, ANO_EMPENHO
*/
dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio;
entidade = "" + parametros.idEntidade;
ano = Numeros.numero(Caracteres.esquerda(dataPrimeiroEnvio,4));

fieldsCfgTransparencia = "entidade.id, entidade.cnpj, entidade.nome, dataHoraUltimoEnvio, emailRetorno, chaveAcesso, cnpj, dataPrimeiroEnvioCloud"
filtroCfgTransparencia = "entidade.id = " + contextoExecucao.idEntidade + ""

def dataPrimeiroEnvioConfig = Dados.contabilidade.v1.parametroTransparencia.busca(criterio: filtroCfgTransparencia, campos: fieldsCfgTransparencia,primeiro:true)?.dataPrimeiroEnvioCloud.formatar('yyyy-MM-dd')
dataPrimeiroEnvioConfig = Numeros.numero(Caracteres.esquerda(dataPrimeiroEnvioConfig,4))
def listaErros = []
def faltaRelac = false;

def dataPrimeiroEnvioFonte = Dados.contabilidade.v1.parametroTransparencia.busca(criterio: filtroCfgTransparencia, campos: fieldsCfgTransparencia,primeiro:true)?.dataPrimeiroEnvioCloud.formatar('yyyy-MM-dd')?:dataPrimeiroEnvio
anoResto = Numeros.numero(Caracteres.esquerda(dataPrimeiroEnvioFonte,4))

anoFim = Numeros.numero(Caracteres.esquerda(dhUltimoEnvio,4))?:anoResto;

def mapComplemento = [:]
for(exerc in ano..anoFim){
  def filtroComplementosEmpenhos = "entidade.id = $entidade and exercicio.ano = $exerc"
  def fonteComplementosEmpenhos = Dados.contabilidade.v1.complementosEmpenhos.busca(
      criterio: filtroComplementosEmpenhos,
      campos: "valor, data, empenho(id)"
  )
  for(empenho_complemento in fonteComplementosEmpenhos) { 
    if(mapComplemento[empenho_complemento.empenho.id]){
      mapComplemento[empenho_complemento.empenho.id].put(
        'vlTotal' , mapComplemento[empenho_complemento.empenho.id].vlTotal + empenho_complemento.valor
      )
    }else{
      mapComplemento[empenho_complemento.empenho.id] = [vlTotal : empenho_complemento.valor]
    }
  }
}

/***************************************************/
params = [entidade: entidade, exercicio: anoResto]
mapaDespesas = Scripts.ctb.transparencia.fly.dados.despesa.desktop.cloud.executar(params).valor;
//imprimir mapaDespesas;
/***************************************************/

empenhosDados = Dados.contabilidade.v1.empenhos

limpaTexto = { texto,tamanho ->
  se (texto=="[:]"){
    texto = ""
  }
  texto = texto.substituir("|"," ")
               .substituir("´´","")
               .substituir("º","")
               .substituir(";",",")
               .substituir("\n","")
               .substituir("–","-");
  texto = texto.esquerda(tamanho);
  retornar texto;
}

ultimoDiaMes = { mes, ano ->
  if(mes == 12){
    ultimoDia = Datas.data(ano,mes,31)
  }else{
    ultimoDia = (Datas.data(ano,(mes+1),1) - 1.dia)
  }
  return ultimoDia
}

arquivoEmpenho = Arquivo.novo('empenhos_ant.txt', 'txt', [encoding: 'iso-8859-1' ]);
arquivoEmpenho.escrever("/");
arquivoEmpenho.novaLinha();
arquivoEmpenho.escrever('Dados_Empenhos_Ant');
arquivoEmpenho.novaLinha();
arquivoEmpenho.escrever('Ano;AnoEmpenho;EmpenhoAnt;Data;Despesa;ComplElem;Credor;Nome_Credor;'+
                        'Contrato;ValorIncr;ValorOrig;ValorLiqAnoAnt;Recurso;Educacao;Pessoal;'+
                        'Saude;Categoria;Tipo_Proc_Licit;Proc_Licit;Data_Homologa;Convenio;NroEmpenhoAnterior;Operacao');
arquivoEmpenho.novaLinha();

/*******************************************************************************/
buscaDespesa = { exerc,idDespesa,idRecurso ->
  //imprimir 'procurar: exerc: '+exerc+'- idDespesa: '+idDespesa+'- idRecurso: '+idRecurso;
  despesa = [
    idDespesa : idDespesa,
    cloud : true
  ]
  // despesa = idDespesa;
  mapaDespesas.each{ j, desp ->
    se(Numeros.numero(desp.exercicio) == exerc && 
       Numeros.numero(desp.despesaOrcamentariaCloud) == idDespesa && 
       (Numeros.numero(desp.recursoDespesaCloud) == idRecurso || Numeros.numero(desp.recursoDespesaCloud) == 0 )){
      despesa = [
        idDespesa : desp.despesaDesktop,
        cloud :  false 
      ]
      // despesa = desp.despesaDesktop;
      //imprimir '---encontrou '+exerc+'-'+idDespesa+'-'+idRecurso;
    }
  }
  se (despesa.idDespesa == idDespesa && exerc < dataPrimeiroEnvioConfig){    
    listaErros << '\nNão foi encontrado dados de despesa anterior para relacionamento: anoExercicioDespesa: '+exerc+' - idDespesaOrcamentariaCloud: '+idDespesa+' - idRecursoDespesaCloud: '+idRecurso;
    faltaRelac = true;
  }
  retornar despesa;
}

dadosMovEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho

fields = 'exercicio.ano, empenho.id, empenho.exercicio.ano, dataMovimentacao, '+
         'valorInscritoRestosPagarNaoProcessados, '+
         'valorInscritoRestosPagarProcessados, '+
         'valorInscritoRestosPagarNaoProcessadosEmLiquidacao, '+
         'empenho.exercicio.ano, empenho.id, empenho.data, '+
         'empenho.valor, empenho.credor.id, empenho.credor.nome, '+
         'empenho.divida.numero, empenho.precatorio.numero, '+
         'empenho.despesa.id, '+
         'empenho.recursoVinculo.recurso.numero, empenho.recursoVinculo.recurso.id, empenho.convenio.numeroConvenio, empenho.natureza.numero, '+
         'empenho.processoAdministrativo.numeroProcesso, empenho.processoAdministrativo.formaContratacao,'+
         'empenho.identificador, ' + 
         'empenho.processoAdministrativo.modalidade, '+
         'empenho.divida.numero, empenho.divida.id, '+
         'empenho.precatorio.numero, empenho.precatorio.id, '+
         'empenho.despesa.funcao.numero, '+
         'empenho.especificacao, empenho.numeroCadastro.numero';

ordem = "empenho.id asc, exercicio.ano asc";

for(exerc in ano..anoFim){

  for(mes in 1..12){

    criterioData = "(dataMovimentacao >= $exerc-${String.format("%02d",mes)}-01 and dataMovimentacao <= ${ultimoDiaMes(mes,exerc).formatar('yyyy-MM-dd')})"

    filtro = "entidade.id = $entidade and tipoRegistro = 'RESTO' and exercicio.ano = $exerc and ${criterioData} and " +
             "(valorInscritoRestosPagarNaoProcessados > 0 or valorInscritoRestosPagarProcessados > 0 or valorInscritoRestosPagarNaoProcessadosEmLiquidacao > 0)"

    dadosMvEmp = dadosMovEmpenho.busca(criterio: filtro, campos: fields, ordenacao: ordem);

    percorrer(dadosMvEmp){ item ->

      anoEmpenho = item.empenho.exercicio.ano;
      naturezaDesdobrada = item.empenho.natureza.numero;
      arquivoEmpenho.escrever(item.exercicio.ano+";"); //Ano
      arquivoEmpenho.escrever(anoEmpenho + ";"); //AnoEmpenho
      arquivoEmpenho.escrever(item.empenho.id+"" + ";");
      arquivoEmpenho.escrever(item.empenho.data.formatar('yyyy-MM-dd') + ";"); //Data

      despesa = buscaDespesa(anoEmpenho,item.empenho.despesa.id,item.empenho.recursoVinculo.recurso.id) // retorna um obj com dois atributos
      arquivoEmpenho.escrever(despesa.idDespesa + ";");  //despesa

      arquivoEmpenho.escrever(naturezaDesdobrada + ";"); //ComplElem
      arquivoEmpenho.escrever((item.empenho.credor.id+1000000) + ";");  //Credor
      arquivoEmpenho.escrever(limpaTexto(""+item.empenho.credor.nome,50) + ";");

      /*nroDivida = item.empenho.divida.numero;
        nroPrecatorio = item.empenho.precatorio.numero;
        se (nroDivida != '') {
        arquivoEmpenho.escrever(nroDivida + ";"); //Contrato
        } senao{
        arquivoEmpenho.escrever(nroPrecatorio+ ";"); //Contrato
        }*/
      se(item.empenho.divida.numero.tamanho > 0) {
        arquivoEmpenho.escrever(Caracteres.esquerda(""+item.empenho.divida.id,10) + ";")  //Contrato
      } senao {
        se(item.empenho.precatorio.numero.tamanho > 0){
          baseCalculo = 9;
          tamanhoId   = Caracteres.tamanho(""+item.empenho.precatorio.id);
          qntZeros    = Caracteres.repetir("0",(baseCalculo-tamanhoId));
          idPrecatorio = "1"+qntZeros+item.empenho.precatorio.id;
          arquivoEmpenho.escrever(idPrecatorio + ";");  //Contrato de Precatório
        }senao{
          arquivoEmpenho.escrever(";");
        }
      }


      valorInscrito = item.valorInscritoRestosPagarNaoProcessados + 
                      item.valorInscritoRestosPagarProcessados + 
                      item.valorInscritoRestosPagarNaoProcessadosEmLiquidacao;
      arquivoEmpenho.escrever(valorInscrito + ";"); //ValorIncr

      def vlEmpenho = item.empenho.valor
      if(mapComplemento[item.empenho.id]) vlEmpenho += mapComplemento[item.empenho.id].vlTotal
      arquivoEmpenho.escrever(vlEmpenho + ";"); //ValorOrig

      valorLiqAnoAnt = item.valorLiquidadoBruto - item.valorLiquidadoAnulado;
      arquivoEmpenho.escrever(valorLiqAnoAnt + ";"); //ValorLiqAnoAnt

      arquivoEmpenho.escrever(item.empenho.recursoVinculo.recurso.numero.take(19) + ";");  //recurso

      se (item.empenho.despesa.funcao.numero == 12){ //Educacao
        arquivoEmpenho.escrever("S;");
      } senao {
        arquivoEmpenho.escrever("N;");
      }

      se(Caracteres.esquerda(naturezaDesdobrada,2) == '31') {  //pessoal
        arquivoEmpenho.escrever("S;");
      } senao {
        arquivoEmpenho.escrever("N;");
      }
      se (item.empenho.despesa.funcao.numero == 10){ //Saude
        arquivoEmpenho.escrever("S;");
      } senao {
        arquivoEmpenho.escrever("N;");
      }

      categoria = ''
      parteNatureza = Caracteres.subTexto(naturezaDesdobrada,4,2);
      se (item.empenho.identificador == 'ADIANTAMENTO' && parteNatureza=='43') {
        categoria = 'Subvenção Social'; // S
      } senao {
        se (item.empenho.identificador == 'ADIANTAMENTO' && parteNatureza=='42') {
          categoria = 'Auxílio'; // X
        } senao {
          se (item.empenho.identificador == 'ADIANTAMENTO' && parteNatureza=='41') {
            categoria = 'Contribuição'; // T
          } senao {
            se (item.empenho.identificador == 'ADIANTAMENTO'){
              categoria = 'Adiantamento'; // A
            } senao {
              se (item.empenho.identificador == 'CONVENIO'){
                categoria = 'Convênio'; // D
              } senao {
                categoria = 'Comum'; // C
              }
            }
          }
        }
      }

      arquivoEmpenho.escrever(categoria + ";"); //Categoria
      tipoProcLicitat = item.empenho.processoAdministrativo.modalidade;
      se (tipoProcLicitat == "") {
        tipoProcLicitat = 'Outras Modalidades/Não Aplicável'
      }
      arquivoEmpenho.escrever(limpaTexto(tipoProcLicitat,40) + ";"); //Tipo_Proc_Licit - 40

      numeroProcAdm = "";
      se (item.empenho.identificador == 'PROCESSO'){
        numeroProcAdm = ""+item.empenho.processoAdministrativo.numeroProcesso;
      }
      arquivoEmpenho.escrever(limpaTexto(numeroProcAdm,10) + ";"); //Proc_Licit - 10
      arquivoEmpenho.escrever("" + ";"); //Data_Homologa
      arquivoEmpenho.escrever(item.empenho.convenio.numeroConvenio+";"); //Convenio
      //arquivoEmpenho.escrever((despesa.cloud == false ? item.empenho.numeroCadastro.numero : item.empenho.id ) + ";"); // NroEmpenhoAnterior
      arquivoEmpenho.escrever(item.empenho.numeroCadastro.numero+";"); // NroEmpenhoAnterior
      arquivoEmpenho.escrever("I;"); //Operacao
      arquivoEmpenho.novaLinha();
    }
  }
}

if(faltaRelac){
  imprimir "Verifique o log de execução abaixo, pois existem relacionamentos faltantes referente aos restos a pagar."
  imprimir "listaErros: "+listaErros.unique()
  imprimir "Fim da lista de erros!"  
}

Resultado.arquivo(arquivoEmpenho);
retornar arquivoEmpenho;