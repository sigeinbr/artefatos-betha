utilitarios = importar "utilitarios_contabil_cloud";
def siaficIdentificacao = utilitarios.siaficIdentificacao();

// Monta o objeto contendo a definição da fonte de dados
esquema = [
  numOrganogramaOrgao: Esquema.caracter,
  descOrganogramaOrgao: Esquema.caracter,
  numeroFuncao: Esquema.caracter,
  funcaoDesc: Esquema.caracter,
  valor: Esquema.numero,
  mesInicio: Esquema.caracter,
  mesFim: Esquema.caracter,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ])),
  listaUltimaLinha: Esquema.lista(
    Esquema.objeto([
      numOrganogramaOrgaoLista: Esquema.caracter,
      descOrganogramaOrgaoLista: Esquema.caracter,
      valorLista: Esquema.numero,
      valorEnergia: Esquema.numero,
      valorTransporte: Esquema.numero,
      valorDesportoLazer: Esquema.numero,
      valorEncargosEspeciais: Esquema.numero,
      valorReservaContigencia: Esquema.numero
    ])),
  valorListaTotal: Esquema.numero,
  valorEnergiaTotal: Esquema.numero,
  valorTransporteTotal: Esquema.numero,
  valorDesportoLazerTotal: Esquema.numero,
  valorEncargosEspeciaisTotal: Esquema.numero,
  valorReservaContigenciaTotal: Esquema.numero,
  siaficIdentificacao: Esquema.caracter
];


// Cria a fonte dinâmica propriamente dita
fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros inseridos pelo usuário
p_exercicio    = parametros.p_exercicio.valor;
p_consolidado  = parametros.p_consolidado.selecionado.valor;
p_entidadeId   = parametros.p_entidadeId?.valor?:nulo;
p_tipoPeriodo  = parametros.p_tipoPeriodo.selecionado.valor;
p_mesInicio    = parametros.p_mesInicio?.valor?:nulo;
p_mesFim       = parametros.p_mesFim?.valor?:nulo;
p_assinaturaId =  parametros.p_assinaturaId?.valor?:nulo;
p_despesa = parametros.p_despesa.selecionado.valor;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

// Se o tipo de período for 'Anual', seta o valor dos meses de acordo
// Se for mensal e o usuário deixar mesInicio em branco, seta valor 1
// Se for mensal e o usuário deixar mesFim em branco, seta como o mês atual
se(p_tipoPeriodo == "A") {
  p_mesInicio = 1;
  p_mesFim    = 12;
}senao{
  se(!p_mesInicio) { p_mesInicio = 1; }
  se(!p_mesFim)    { p_mesFim    = 12; }
}


if(p_mesInicio > 12 || p_mesFim > 12){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' e 'Mês Fim', deve ser compreendido entre 1 e 12!")
}

if(p_mesInicio > p_mesFim){
  suspender("\n[ERRO] - O argumento 'Mês Inicio' não pode ser maior que o argumento 'Mês Fim'!")
}


// Define variáveis utilizadas durante a lógica
mapaAnexo9 = [:];
mapaAnexo9Lista = [:];
mapaGerarDadosEntidades = [:];

//Faz a definição do grupo de assinaturas que será utilizado
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(p_assinaturaId,
                       						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	


nivelOrganogramas = utilitarios.getNivelOrganogramas(p_exercicio);		

fonteMovimentacaoDespesa = Dados.contabilidade.v1.balanceteMensalEmpenhos;
camposAnexo9 = "despesa.funcao(numero, descricao), valorEmpenhado, valorLiquidado, valorPago, mes, despesa.organograma(numero,descricao,nivel), despesa.organograma.organogramaPai(numero,descricao,nivel), ";
camposAnexo9 += "despesa.organograma.organogramaPai.organogramaPai(numero,descricao,nivel), despesa.organograma.organogramaPai.organogramaPai.organogramaPai(numero,descricao,nivel), despesa.organograma.organogramaPai.organogramaPai.organogramaPai.organogramaPai(numero,descricao,nivel)"
ordenacaoAnexo9 = " despesa.organograma.numero, entidade.id asc";

// Faz a busca na fonte de dados de movimentação da despesa
criteriosAnexo9 = "resto = false and exercicio.ano = $p_exercicio"

def listaEntidades = Dados.contabilidade.v1.entidades.busca(campos: "id", criterio: (p_entidadeId ? "id in ($p_entidadeId)" : "id > 0")).collect{ it.id };

  for(ent in listaEntidades){

    percorrer(p_mesInicio..p_mesFim){ mes ->

      newCriteriosAnexo9 = criteriosAnexo9.concat(" and entidade.id = $ent and mes = $mes")

      // Objeto de busca na fonte de balancetes de despesa
      movimentacaoDespesa = fonteMovimentacaoDespesa.busca(campos: camposAnexo9,
                                                           criterio: newCriteriosAnexo9,
                                                           ordenacao: ordenacaoAnexo9);

      // Realiza a busca propriamente dita nos balancetes de receitas
      percorrer(movimentacaoDespesa) { mDesp ->

        valor  = 0.0;

        //Orgao
        numOrganogramaOrgao = "";
        descOrganogramaOrgao = "";
        switch(nivelOrganogramas) {
          case 2:
            numOrganogramaOrgao  = mDesp.despesa.organograma.organogramaPai.numero;
            descOrganogramaOrgao = mDesp.despesa.organograma.organogramaPai.descricao;
          break;
          case 3:
            numOrganogramaOrgao  = mDesp.despesa.organograma.organogramaPai.organogramaPai.numero?:mDesp.despesa.organograma.organogramaPai.numero;
            descOrganogramaOrgao = mDesp.despesa.organograma.organogramaPai.organogramaPai.descricao?:mDesp.despesa.organograma.organogramaPai.descricao;
          break;
          case 4:
            numOrganogramaOrgao  = mDesp.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.numero?:mDesp.despesa.organograma.organogramaPai.organogramaPai.numero?:mDesp.despesa.organograma.organogramaPai.numero;
            descOrganogramaOrgao = mDesp.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.descricao?:mDesp.despesa.organograma.organogramaPai.organogramaPai.descricao?:mDesp.despesa.organograma.organogramaPai.descricao;
          break;
          case 5:
            numOrganogramaOrgao  = mDesp.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.organogramaPai.numero?:mDesp.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.numero?:mDesp.despesa.organograma.organogramaPai.organogramaPai.numero?:mDesp.despesa.organograma.organogramaPai.numero;
            descOrganogramaOrgao = mDesp.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.organogramaPai.descricao?:mDesp.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.descricao?:mDesp.despesa.organograma.organogramaPai.organogramaPai.descricao?:mDesp.despesa.organograma.organogramaPai.descricao;
          break;
        }

        // Calcula o valor por função
        se(p_despesa == "E") { valor += mDesp.valorEmpenhado; }
        se(p_despesa == "L") { valor += mDesp.valorLiquidado; }
        se(p_despesa == "P") { valor += mDesp.valorPago; }

        numeroFuncao = mDesp.despesa.funcao.numero;
        se(Integer.valueOf(numeroFuncao) < 10) { numeroFuncao = "0" + numeroFuncao; }
        funcaoDesc = mDesp.despesa.funcao.descricao;

        se(numeroFuncao != 25 && numeroFuncao != 26 && numeroFuncao != 27 && numeroFuncao != 28 && numeroFuncao != 99){

          // Objeto contendo os campos que agruparão os resultados
          grupo = [
            numOrganogramaOrgao: numOrganogramaOrgao,
            descOrganogramaOrgao: descOrganogramaOrgao,
            numeroFuncao: numeroFuncao,
            funcaoDesc: funcaoDesc
          ];

          // Atualiza valores do grupo, esperando primeira ocorrência, se for o caso
          se(mapaAnexo9[grupo]) {
            mapaAnexo9[grupo] = [
              valor: mapaAnexo9[grupo].valor + valor
            ];
          }senao{
            mapaAnexo9[grupo] = [
              valor: valor
            ];
          }
        }

      }

      // Realiza a busca propriamente dita nos balancetes da despesas
      percorrer(movimentacaoDespesa) { mDespLista ->

        valorRec = 0.0;
        valorLista  = 0.0;
        valorEnergia = 0.0;
        valorTransporte = 0.0;
        valorDesportoLazer = 0.0;
        valorEncargosEspeciais = 0.0;
        valorReservaContigencia = 0.0;

        //Orgao
        numOrganogramaOrgaoLista = "";
        descOrganogramaOrgaoLista = "";
        switch(nivelOrganogramas) {
          case 2:
            numOrganogramaOrgaoLista  = mDespLista.despesa.organograma.organogramaPai.numero;
            descOrganogramaOrgaoLista = mDespLista.despesa.organograma.organogramaPai.descricao;
          break;
          case 3:
            numOrganogramaOrgaoLista  = mDespLista.despesa.organograma.organogramaPai.organogramaPai.numero?:mDespLista.despesa.organograma.organogramaPai.numero;
            descOrganogramaOrgaoLista = mDespLista.despesa.organograma.organogramaPai.organogramaPai.descricao?:mDespLista.despesa.organograma.organogramaPai.descricao;
          break;
          case 4:
            numOrganogramaOrgaoLista  = mDespLista.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.numero?:mDespLista.despesa.organograma.organogramaPai.organogramaPai.numero?:mDespLista.despesa.organograma.organogramaPai.numero;
            descOrganogramaOrgaoLista = mDespLista.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.descricao?:mDespLista.despesa.organograma.organogramaPai.organogramaPai.descricao?:mDespLista.despesa.organograma.organogramaPai.descricao;
          break;
          case 5:
            numOrganogramaOrgaoLista  = mDespLista.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.organogramaPai.numero?:mDespLista.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.numero?:mDespLista.despesa.organograma.organogramaPai.organogramaPai.numero?:mDespLista.despesa.organograma.organogramaPai.numero;
            descOrganogramaOrgaoLista = mDespLista.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.organogramaPai.descricao?:mDespLista.despesa.organograma.organogramaPai.organogramaPai.organogramaPai.descricao?:mDespLista.despesa.organograma.organogramaPai.organogramaPai.descricao?:mDespLista.despesa.organograma.organogramaPai.descricao;
          break;
        }

        // Calcula o valor por função
        se(p_despesa == "E") { valorLista += mDespLista.valorEmpenhado; }
        se(p_despesa == "L") { valorLista += mDespLista.valorLiquidado; }
        se(p_despesa == "P") { valorLista += mDespLista.valorPago; }
        numeroFuncao = mDespLista.despesa.funcao.numero;
        se(Integer.valueOf(numeroFuncao) < 10) { numeroFuncao = "0" + numeroFuncao; }
        funcaoDesc = mDespLista.despesa.funcao.descricao;

        def key = [
          numOrganogramaOrgao: numOrganogramaOrgaoLista,
          descOrganogramaOrgao: descOrganogramaOrgaoLista,
          numeroFuncao: numeroFuncao,
          funcaoDesc: funcaoDesc
        ]
        mapaGerarDadosEntidades[key] = [valor:0.00]
        numeroFuncaoLista = mDespLista.despesa.funcao.numero;
        se(Integer.valueOf(numeroFuncaoLista) < 10) { numeroFuncaoLista = "0" + numeroFuncaoLista; }
        funcaoDescLista = mDespLista.despesa.funcao.descricao;

        se(numeroFuncaoLista == 25) {
          valorRec = Numeros.arredonda(valorLista,2);
          valorEnergia = valorEnergia + valorRec
        }
        se(numeroFuncaoLista == 26) {
          valorRec = Numeros.arredonda(valorLista,2);
          valorTransporte = valorTransporte + valorRec
        }
        se(numeroFuncaoLista == 27) {
          valorRec = Numeros.arredonda(valorLista,2);
          valorDesportoLazer = valorDesportoLazer + valorRec
        }
        se(numeroFuncaoLista == 28) {
          valorRec = Numeros.arredonda(valorLista,2);
          valorEncargosEspeciais = valorEncargosEspeciais + valorRec
        }
        se(numeroFuncaoLista == 99) {
          valorRec = Numeros.arredonda(valorLista,2);
          valorReservaContigencia = valorReservaContigencia + valorRec
        }
        /* se(numeroFuncaoLista != 25 && numeroFuncaoLista != 26 && numeroFuncaoLista != 27 && numeroFuncaoLista != 28 && numeroFuncaoLista != 99){
        valorRec = Numeros.arredonda(valorLista,2);
        valorLista = valorLista + valorRec
        }  */

        // Objeto contendo os campos que agruparão os resultados
        grupo = [
          numOrganogramaOrgaoLista: numOrganogramaOrgaoLista,
          descOrganogramaOrgaoLista: descOrganogramaOrgaoLista
        ];
        se(mapaAnexo9Lista[grupo]) {
          mapaAnexo9Lista[grupo] << [
            valorLista: mapaAnexo9Lista[grupo].valorLista + valorLista,
            valorEnergia: mapaAnexo9Lista[grupo].valorEnergia + valorEnergia,
            valorTransporte: mapaAnexo9Lista[grupo].valorTransporte + valorTransporte,
            valorDesportoLazer: mapaAnexo9Lista[grupo].valorDesportoLazer + valorDesportoLazer,
            valorEncargosEspeciais: mapaAnexo9Lista[grupo].valorEncargosEspeciais + valorEncargosEspeciais,
            valorReservaContigencia: mapaAnexo9Lista[grupo].valorReservaContigencia + valorReservaContigencia];
        }senao{
          mapaAnexo9Lista[grupo] = [
            valorLista: valorLista,
            valorEnergia: valorEnergia,
            valorTransporte: valorTransporte,
            valorDesportoLazer: valorDesportoLazer,
            valorEncargosEspeciais: valorEncargosEspeciais,
            valorReservaContigencia: valorReservaContigencia
          ];

        }

      }

    } // FIM DO PERCORRER DOS MESES

  }

// Retorna os resultados gerados na coleção
listaUltimaLinha = [];
mapaAnexo9Lista.sort{ it.key.numOrganogramaOrgaoLista }.each{ k, v ->
  permissiveis = true;
  se(v.valorLista == 0) {
    permissiveis = false;
  }
  se(permissiveis) {
    listaUltimaLinha << [
      numOrganogramaOrgaoLista: k.numOrganogramaOrgaoLista.subTexto(0,2),
      descOrganogramaOrgaoLista: k.descOrganogramaOrgaoLista,
      valorLista: v.valorLista,
      valorEnergia: v.valorEnergia,
      valorTransporte: v.valorTransporte,
      valorDesportoLazer: v.valorDesportoLazer,
      valorEncargosEspeciais: v.valorEncargosEspeciais,
      valorReservaContigencia: v.valorReservaContigencia
    ]
  }
}

valorListaTotal = 0.0;
valorEnergiaTotal = 0.0;
valorTransporteTotal = 0.0;
valorDesportoLazerTotal = 0.0;
valorEncargosEspeciaisTotal = 0.0;
valorReservaContigenciaTotal = 0.0;

percorrer(listaUltimaLinha){lista->
  valorListaTotal = valorListaTotal + lista.valorLista;
  valorEnergiaTotal = valorEnergiaTotal + lista.valorEnergia;
  valorTransporteTotal = valorTransporteTotal + lista.valorTransporte;
  valorDesportoLazerTotal = valorDesportoLazerTotal + lista.valorDesportoLazer;
  valorEncargosEspeciaisTotal = valorEncargosEspeciaisTotal + lista.valorEncargosEspeciais;
  valorReservaContigenciaTotal = valorReservaContigenciaTotal + lista.valorReservaContigencia;
}


// ! @CON-54832 Caso de problema comentar esse trexo do código
if(mapaAnexo9.size() == 0){
  for(it in mapaGerarDadosEntidades) mapaAnexo9[it.key] = [valor: 1]
} // fim


// Retorna os resultados gerados na coleção
mapaAnexo9.each{ k, v ->

  permissiveis = true;
  se(v.valor == 0) {
    permissiveis = false;
  }
  se(permissiveis) {
    fonte.inserirLinha([
      listaAssinaturas: listaAssinaturas,
      mesInicio: "" + p_mesInicio,
      mesFim: "" + p_mesFim,
      numOrganogramaOrgao: k.numOrganogramaOrgao.subTexto(0,2),
      descOrganogramaOrgao: k.descOrganogramaOrgao,
      numeroFuncao: k.numeroFuncao,
      funcaoDesc: k.funcaoDesc,
      valor: v.valor,
      listaUltimaLinha: listaUltimaLinha,
      valorListaTotal: valorListaTotal,
      valorEnergiaTotal: valorEnergiaTotal,
      valorTransporteTotal: valorTransporteTotal,
      valorDesportoLazerTotal: valorDesportoLazerTotal,
      valorEncargosEspeciaisTotal: valorEncargosEspeciaisTotal,
      valorReservaContigenciaTotal: valorReservaContigenciaTotal,
      siaficIdentificacao: siaficIdentificacao
    ]);
  }

}
retornar fonte;