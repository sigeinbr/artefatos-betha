// FONTES
FonteTributos = Dados.tributos.v2;

// FUNÇÕES
enviarNotificacao = { mensagem ->
  Notificacao.nova(mensagem).para(usuario.id).enviar();
  suspender mensagem;
}

def deepCopy(map) {
  def newMap = [:]
  map.each { key, value ->
    if (value instanceof Map) {
      newMap[key] = deepCopy(value)
    } else {
      newMap[key] = value
    }
  }
  return newMap
}

// IMPORTAÇÕES
retornaReceita = importar 'busca_receitas_simples';
retornaReceita.existeTabela();
abrevCreditoReceita = retornaReceita.abreviaturaReceita('inscobra');

// CREDITOS
creditoEconomico = abrevCreditoReceita.creditoEconomico;
creditoReceitasDiversas = abrevCreditoReceita.creditoReceitasDiversas;

// RECEITAS
receitaEconomico = abrevCreditoReceita.receitaEconomico;
receitaReceitasDiversas = abrevCreditoReceita.receitaReceitasDiversas;
receitaMultaEconomico = abrevCreditoReceita.receitaMultaEconomico;
receitaMultaReceitasDiversas = abrevCreditoReceita.receitaMultaReceitasDiversas;

// VALIDAÇÃO CRÉDITO/RECEITAS ECONOMICOS
creditoRecEcon = nulo;
creditoRecMultaEcon = nulo;

// -> receita principal
creditoRecEconResposta = FonteTributos.creditosTributarios.receitas.busca(criterio: "receita.abreviatura in ('$receitaEconomico') and creditoTributario.abreviatura = '$creditoEconomico'", primeiro: true);
se (creditoRecEconResposta.size() > 0) {
  creditoRecEcon = [ id: creditoRecEconResposta.id ];
} senao {
  enviarNotificacao("A receita '$receitaEconomico' do crédito tributário '$creditoEconomico' não foi encontrado.")
}

// -> receita multa
creditoRecMultaEconResposta = FonteTributos.creditosTributarios.receitas.busca(criterio: "receita.abreviatura in ('$receitaMultaEconomico') and creditoTributario.abreviatura = '$creditoEconomico'", primeiro: true);
se (creditoRecMultaEconResposta.size() > 0) {
  se(creditoRecMultaEconResposta.receita.classificacao.valor != 'MULTA_INFRACAO'){
    enviarNotificacao("A classificação da receita '$receitaMultaEconomico' do crédito tributário '$creditoEconomico' precisar ser MULTA_INFRACAO.")
  }
  creditoRecMultaEcon = [ id: creditoRecMultaEconResposta.id ];
} senao {
  enviarNotificacao("A receita '$receitaMultaEconomico' do crédito tributário '$creditoEconomico' não foi encontrado.")
}

// VALIDAÇÃO CRÉDITO/RECEITAS - REC DIVERSAS
creditoRecDiv = nulo;
creditoRecMultaDiv = nulo;

// -> receita principal
creditoRecDivResposta = FonteTributos.creditosTributarios.receitas.busca(criterio: "receita.abreviatura = '$receitaReceitasDiversas' and creditoTributario.abreviatura = '$creditoReceitasDiversas'", primeiro: true);
se (creditoRecDivResposta.size() > 0) {
  creditoRecDiv = [ id: creditoRecDivResposta.id ];
} senao {
  enviarNotificacao("A receita '$receitaReceitasDiversas' do crédito tributário '$creditoReceitasDiversas' não foi encontrado.")
}

// -> receita multa
creditoRecDivMultaResposta = FonteTributos.creditosTributarios.receitas.busca(criterio: "receita.abreviatura = '$receitaMultaReceitasDiversas' and creditoTributario.abreviatura = '$creditoReceitasDiversas'", primeiro: true);
se (creditoRecDivMultaResposta.size() > 0) {
  se(creditoRecDivMultaResposta.receita.classificacao.valor != 'MULTA_INFRACAO'){
    enviarNotificacao("A classificação da receita '$receitaMultaReceitasDiversas' do crédito tributário '$creditoReceitasDiversas' precisar ser MULTA_INFRACAO.")
  }
  creditoRecMultaDiv = [ id: creditoRecDivMultaResposta.id ];
} senao {
  enviarNotificacao("A receita '$receitaMultaReceitasDiversas' do crédito tributário '$creditoReceitasDiversas' não foi encontrado.")
}

// INFO ARQUIVO
arquivo = Arquivo.ler(parametros.arquivo, 'txt', [encoding: 'UTF-8', lineSeparator: '']); 
nroLinha = 0;
dtGeracaoArquivo = '';

try{
  arquivo.contemProximaLinha()
}catch(e){
  arquivo = Arquivo.ler(parametros.arquivo, 'txt', [encoding: 'iso-8859-1', lineSeparator: '']);    
}finally{
  percorrer(enquanto: { arquivo.contemProximaLinha() }) {
    linha = arquivo.lerLinha()
    linha = linha.expressao(~/[àáãâ]/).substituirPor("a")
    .expressao(~/[ÁÃÀÂ]/).substituirPor("A")
    .expressao(~/[éê]/).substituirPor("e")
    .expressao(~/[ÉÊ]/).substituirPor("E")
    .expressao(~/[í]/).substituirPor("i")  
    .expressao(~/[Í]/).substituirPor("I")  
    .expressao(~/[õóô]/).substituirPor("o")  
    .expressao(~/[ÕÓÔ]/).substituirPor("O")
    .expressao(~/[üú]/).substituirPor("u")
    .expressao(~/[ÚÜ]/).substituirPor("U")
    .expressao(~/[ç]/).substituirPor("c")
    .expressao(~/[Ç]/).substituirPor("C")
    .expressao(~/[²]/).substituirPor("2")
    .expressao(~/[º]/).substituirPor(" ")
    .expressao(~/[ª]/).substituirPor(" ");
    
    nroLinha = nroLinha + 1;
    inicioLinha = linha.subTexto(0, 1).removeEspacos();
    
    //Registro 0 é Abertura do arquivo
    se (inicioLinha == "0") {
      dtGeracaoArquivo = linha.subTexto(4, 12).removeEspacos();
      se (dtGeracaoArquivo.tamanho() == 8) {
        dtGeracaoArquivo = dtGeracaoArquivo.subTexto(0,4) + '-' + dtGeracaoArquivo.subTexto(4,2) + '-' + dtGeracaoArquivo.subTexto(6,2);
      } senao {
        dtGeracaoArquivo = '';
      }
    }
    
    //Registro 1- Identificação dos débitos/dividas
    se (inicioLinha == "1") {
      
      // Dados padrões
      nomeDevedorOriginal = linha.subTexto(533, 150).removeEspacos();
      cnpjDevedorOriginal = linha.subTexto(683, 14).removeEspacos();
      cnaeDevedorOriginal = linha.subTexto(697, 7).removeEspacos();
      tipoLogradouroDevedorOriginal = linha.subTexto(712, 3).removeEspacos() == "AVE" ? "AV" : "R";
      logradouroDevedorOriginal = linha.subTexto(715, 60).removeEspacos();
      numeroDevedorOriginal = '' + Numeros.numero(linha.subTexto(775, 6).removeEspacos()) ?: 'S/N';
      complementoDevedorOriginal = linha.subTexto(781, 156).removeEspacos().expressao(~/\s{2,}/).substituirPor(" ").esquerda(60);
      bairroDevedorOriginal = linha.subTexto(937, 50).removeEspacos();
      codMunicipioDevedorOriginal = linha.subTexto(987, 4).removeEspacos();
      municipioDevedorOriginal = linha.subTexto(991, 50).removeEspacos();
      ufDevedorOriginal = linha.subTexto(1041, 2).removeEspacos();
      cepDevedorOriginal = linha.subTexto(1043, 8).removeEspacos();
      
      // Dados débito/divida
      tributo = linha.subTexto(1051, 2).removeEspacos() ?: null;
      tipoLancamento = linha.subTexto(1053, 2).removeEspacos() ?: null;
      natureza = linha.subTexto(1055, 2).removeEspacos() ?: null;
      vencimento = linha.subTexto(1057, 8).removeEspacos();
      valor = linha.subTexto(1070, 20).removeEspacos();
      periodoApuracao = linha.subTexto(1090, 6).removeEspacos();
      codigoDeclaracao = linha.subTexto(1096, 17).removeEspacos();
      dtEntregaDeclaracao = linha.subTexto(1113, 8).removeEspacos(); // Data prescrição
      autoInfracao = linha.subTexto(1138, 29).removeEspacos(); // Número do AINF
      dtCienciaLancamento = linha.subTexto(1167, 8).removeEspacos(); // Talvez substituir pela data inscrição quando a mesma não existir
      dtCienciaDesicao = linha.subTexto(1175, 8).removeEspacos(); // Talvez substituir pela data inscrição quando a mesma não existir
      parcela = periodoApuracao.subTexto(4, 6);
      fundamentacaoLegal = linha.subTexto(1183, 2000)
      fundamentacaoLegalAcrescimos = linha.subTexto(3183, 2000)
      chaveCT = linha.subTexto(5229, 26).removeEspacos();
      
      // Dados débito/divida (Multa)
      multaDeMora = linha.subTexto(5183, 4).removeEspacos();
      multaDeOficio = linha.subTexto(5187, 6).removeEspacos();
      vencimentoMultaOficio = linha.subTexto(5193, 8).removeEspacos();
      valorMultaOficio = linha.subTexto(5201, 20).removeEspacos();
      codigoInfracao = linha.subTexto(5221, 8).removeEspacos();
      
      // Ajustes dos dados
      se (vencimento.tamanho() == 8) {
        vencimento = vencimento.subTexto(0,4) + '-' + vencimento.subTexto(4,2) + '-' + vencimento.subTexto(6,2);
      } senao {
        vencimento = '';
      }
      
      se (vencimentoMultaOficio.tamanho() == 8){
        vencimentoMultaOficio = vencimentoMultaOficio.subTexto(0,4) + '-' + vencimentoMultaOficio.subTexto(4,2) + '-' + vencimentoMultaOficio.subTexto(6,2);
      } senao {
        vencimentoMultaOficio = '';
      }
      
      se (dtEntregaDeclaracao.tamanho() == 8) {
        dtEntregaDeclaracao = dtEntregaDeclaracao.subTexto(0,4) + '-' + dtEntregaDeclaracao.subTexto(4,2) + '-' + dtEntregaDeclaracao.subTexto(6,2);
      } senao {
        dtEntregaDeclaracao = '';
      }
      
      se (dtCienciaLancamento.tamanho() == 8) {
        dtCienciaLancamento = dtCienciaLancamento.subTexto(0,4) + '-' + dtCienciaLancamento.subTexto(4,2) + '-' + dtCienciaLancamento.subTexto(6,2);
      } senao {
        dtCienciaLancamento = '';
      }
      
      se (dtCienciaDesicao.tamanho() == 8) {
        dtCienciaDesicao = dtCienciaDesicao.subTexto(0,4) + '-' + dtCienciaDesicao.subTexto(4,2) + '-' + dtCienciaDesicao.subTexto(6,2);
      } senao {
        dtCienciaDesicao = '';
      }
      
      se (chaveCT.tamanho() == 26) {
        chaveCT = chaveCT.direita(13);
      }
      
      se(parcela.esquerda(1) == '0'){
        parcela = parcela.direita(1);
      }
      
      // Verifica se é do INSCOBRADEB ou INSCOBRA
      dtPrescricao = ''
      se(dtEntregaDeclaracao != ''){
        //INSCOBRA
        dtPrescricao = dtEntregaDeclaracao;
      } senao {
        //INSCOBRADEB
        dtPrescricao = dtCienciaLancamento;
      }
      
      // JSON PADRÃO
      inscobra = [
        dataGeracaoArquivo: dtGeracaoArquivo,
        contribuinte: [
          cnpj: cnpjDevedorOriginal,
          nome: nomeDevedorOriginal,
          cnae: cnaeDevedorOriginal,
          tipoLogradouro: tipoLogradouroDevedorOriginal,
          nomeLogradouro: logradouroDevedorOriginal,
          numeroEndereco: numeroDevedorOriginal,
          complementoEndereco: complementoDevedorOriginal,
          bairro: bairroDevedorOriginal,
          municipio: codMunicipioDevedorOriginal,
          uf: ufDevedorOriginal,
          cep: cepDevedorOriginal
        ],
        tipoLancamentoInscobra: tipoLancamento,
        tributoInscobra: tributo,
        dataInscricao: Datas.hoje(),
        dataInicioContagemPrescricao: dtPrescricao,
        anoDivida: periodoApuracao.subTexto(0, 4),
        nrParcela: parcela
      ];
      
      // VALIDA O TIPO DA NATUREZA E MONTA O JSON DE ACORDO COM ELA
      if (natureza == '01'){
        jsonDivPrincipal = deepCopy(inscobra)
        jsonDivPrincipal.codigoDeclaracao = codigoDeclaracao;
        jsonDivPrincipal.creditoRecParaEconomicos = creditoRecEcon;
        jsonDivPrincipal.creditoRecParaReceitasDiversas = creditoRecDiv;
        jsonDivPrincipal.fundamentacaoLegal = fundamentacaoLegal;
        jsonDivPrincipal.isNaturezaComMultaOficio = false;
        jsonDivPrincipal.naturezaInscobra = 'PRINCIPAL';
        jsonDivPrincipal.dataVencimento = vencimento;
        jsonDivPrincipal.valorSaldo = Numeros.numero(valor.substituir(',', '.'))
        
        retorno = FonteTributos.simplesnacional.inscobra.cria(conteudo: jsonDivPrincipal);
        imprimir retorno;
      }
      
      if (natureza == '03'){
        jsonDivMulta = deepCopy(inscobra)
        jsonDivMulta.codigoDeclaracao = chaveCT;
        jsonDivMulta.creditoRecParaEconomicos = creditoRecMultaEcon;
        jsonDivMulta.creditoRecParaReceitasDiversas = creditoRecMultaDiv;
        jsonDivMulta.fundamentacaoLegal = fundamentacaoLegalAcrescimos;
        jsonDivMulta.isNaturezaComMultaOficio = true;
        jsonDivMulta.naturezaInscobra = 'MULTA_DE_OFICIO';
        jsonDivMulta.dataVencimento = vencimentoMultaOficio;
        jsonDivMulta.multaDeMoraInscobra = multaDeMora;
        jsonDivMulta.codigoDaInfracaoInscobra = codigoInfracao;
        jsonDivMulta.numeroDoAinf = autoInfracao;
        jsonDivMulta.multaDeOficio = Numeros.numero(multaDeOficio.substituir(',', '.'));
        jsonDivMulta.valorSaldo = Numeros.numero(valorMultaOficio.substituir(',', '.'))
        
        retorno = FonteTributos.simplesnacional.inscobra.cria(conteudo: jsonDivMulta);
        imprimir retorno;
      }
      
      if (natureza == '02'){
        // CRIA A DIVIDA PRINCIPAL
        jsonDivPrincipal = deepCopy(inscobra)
        jsonDivPrincipal.codigoDeclaracao = chaveCT;
        jsonDivPrincipal.creditoRecParaEconomicos = creditoRecEcon;
        jsonDivPrincipal.creditoRecParaReceitasDiversas = creditoRecDiv;
        jsonDivPrincipal.fundamentacaoLegal = fundamentacaoLegal;
        jsonDivPrincipal.isNaturezaComMultaOficio = false;
        jsonDivPrincipal.naturezaInscobra = 'PRINCIPAL_COM_MULTA_DE_OFICIO';
        jsonDivPrincipal.dataVencimento = vencimento;
        jsonDivPrincipal.valorSaldo = Numeros.numero(valor.substituir(',', '.'))
        
        retorno = FonteTributos.simplesnacional.inscobra.cria(conteudo: jsonDivPrincipal);
        imprimir retorno;
        
        // CRIA A DIVIDA MULTA
        jsonDivMulta = deepCopy(inscobra)
        jsonDivMulta.codigoDeclaracao = chaveCT;
        jsonDivMulta.creditoRecParaEconomicos = creditoRecMultaEcon;
        jsonDivMulta.creditoRecParaReceitasDiversas = creditoRecMultaDiv;
        jsonDivMulta.fundamentacaoLegal = fundamentacaoLegalAcrescimos;
        jsonDivMulta.isNaturezaComMultaOficio = true;
        jsonDivMulta.naturezaInscobra = 'PRINCIPAL_COM_MULTA_DE_OFICIO';
        jsonDivMulta.dataVencimento = vencimentoMultaOficio;
        jsonDivMulta.multaDeMoraInscobra = multaDeMora;
        jsonDivMulta.codigoDaInfracaoInscobra = codigoInfracao;
        jsonDivMulta.numeroDoAinf = autoInfracao;
        jsonDivMulta.multaDeOficio = Numeros.numero(multaDeOficio.substituir(',', '.'));
        jsonDivMulta.valorSaldo = Numeros.numero(valorMultaOficio.substituir(',', '.'));
        
        retorno = FonteTributos.simplesnacional.inscobra.cria(conteudo: jsonDivMulta);
        imprimir retorno;
      }
      
      //imprimir inscobra
      imprimir '—————————————————————————————————————————————————————————————————';
    }
  }
}