// [AGENTE] Fonte - Notificação - Controle e Fiscalização Ambiental
// Uma linha por notificação fiscal (parâmetro idNotificacaoFiscal, o mesmo que a tela passa ao relatório padrão).
// Quadro central = descrição do auto ligado à notificação. Dispositivo legal = nome (descrição) das infrações.
// Técnico / Cargo / Matrícula = autoridades fiscais do auto (fiscal autuante). Só leitura.

idNotificacao = parametros.idNotificacaoFiscal?.valor;
se (idNotificacao == nulo || "${idNotificacao}".trim() == "") {
  suspender "Informe o identificador da notificação fiscal";
}

esquema = [
  numeroNotificacao: Esquema.caracter,
  processo: Esquema.caracter,
  numeroAuto: Esquema.caracter,
  nomeContribuinte: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  atividadePrincipal: Esquema.caracter,
  codigoAtividade: Esquema.caracter,
  endereco: Esquema.caracter,
  descricaoAuto: Esquema.caracter,
  dispositivoLegal: Esquema.caracter,
  fiscalNome: Esquema.caracter,
  fiscalMatricula: Esquema.caracter,
  dataAuto: Esquema.data
];
fonte = Dados.dinamico.v2.novo(esquema);

gf = Dados.gestaoFiscal.v1;

txt = { v -> _t = "${v ?: ''}".trim(); retornar _t }

juntar = { lista, sep ->
  _acc = "";
  percorrer (lista) {
    _it = txt(item);
    se (_it != "" && !_acc.contains(_it)) {
      _acc = _acc == "" ? _it : _acc + sep + _it;
    }
  }
  retornar _acc;
}

formataDoc = { d ->
  _d = txt(d).replaceAll("[^0-9A-Za-z]", "");
  _r = _d;
  se (_d.length() == 11) { _r = _d.substring(0, 3) + "." + _d.substring(3, 6) + "." + _d.substring(6, 9) + "-" + _d.substring(9, 11); }
  se (_d.length() == 14) { _r = _d.substring(0, 2) + "." + _d.substring(2, 5) + "." + _d.substring(5, 8) + "/" + _d.substring(8, 12) + "-" + _d.substring(12, 14); }
  retornar _r;
}

notificacoes = gf.notificacaoFiscal.busca(criterio: "id = " + idNotificacao);

percorrer (notificacoes) {
  nf = item;

  numeroNotificacao = txt(nf.nroNotificacao) + (txt(nf.ano) != "" ? "/" + txt(nf.ano) : "");

  auto = nulo;
  se (nf.auto?.id != nulo) {
    auto = gf.autoInfracao.busca(criterio: "id = " + nf.auto.id, primeiro: true);
  }

  // Contribuinte: do auto; sem auto, da ação fiscal da apuração ou da guia
  contribuinte = auto?.contribuinte;
  idPessoa = contribuinte?.id;
  nome = txt(contribuinte?.nome);
  doc = contribuinte?.cpfCnpj;
  se (idPessoa == nulo) {
    _c = nf.apuracaoFiscal?.acaoFiscal?.contribuinte ?: nf.guia?.contribuinte;
    idPessoa = _c?.id;
    nome = txt(_c?.nome);
    doc = _c?.cpfCnpj;
  }

  endereco = "";
  atividade = "";
  codigoAtividade = "";
  se (idPessoa != nulo) {
    end = gf.pessoa.enderecos.busca(parametros: [idPessoa: idPessoa], criterio: "principal = 'SIM'", primeiro: true);
    se (end != nulo) {
      endereco = txt(txt(end.logradouro?.tipoLogradouroAbreviatura) + " " + txt(end.logradouro?.nome));
      se (txt(end.numero) != "") { endereco = endereco + ", nº " + txt(end.numero); }
      se (txt(end.complemento) != "") { endereco = endereco + ", " + txt(end.complemento); }
      endereco = juntar([endereco, txt(end.bairro?.nome), juntar([txt(end.municipio?.nome), txt(end.municipio?.uf)], "/")], " - ");
      se (txt(end.cep) != "") { endereco = endereco + " - CEP " + txt(end.cep); }
    }

    // Atividade principal = serviço/CNAE de menor ordem
    menorOrdem = nulo;
    servicos = gf.pessoa.servicos.busca(parametros: [idPessoa: idPessoa]);
    percorrer (servicos) {
      _ordem = item.ordem ?: 999999;
      se (menorOrdem == nulo || _ordem < menorOrdem) {
        menorOrdem = _ordem;
        atividade = txt(item.cnae?.descricao);
        codigoAtividade = txt(item.cnae?.codigo);
        se (atividade == "") {
          atividade = txt(item.servico?.descricao);
          codigoAtividade = txt(item.servico?.codigo);
        }
      }
    }
  }

  infracoes = [];
  fiscaisNome = [];
  fiscaisMatricula = [];
  descricaoAuto = "";
  numeroAuto = "";
  processo = "";
  dataAuto = nulo;
  se (auto != nulo) {
    numeroAuto = (txt(auto.sigla) != "" ? txt(auto.sigla) + "-" : "") + txt(auto.codigo) + (txt(auto.ano) != "" ? "/" + txt(auto.ano) : "");
    processo = txt(auto.processoAdministrativo);
    dataAuto = auto.dhAuto;

    // Auto sem descrição vem com o texto padrão do sistema: trata como vazio
    descricaoAuto = txt(auto.descricao);
    se (descricaoAuto.toLowerCase() == "descrição da auto de infração" || descricaoAuto.toLowerCase() == "descrição do auto de infração") { descricaoAuto = ""; }

    autoInfracoes = gf.autoInfracao.infracoes.busca(parametros: [idAuto: auto.id]);
    percorrer (autoInfracoes) {
      infracoes << item.infracao?.descricao;
    }

    autoridades = gf.autoInfracao.autoridadesFiscais.busca(parametros: [idAuto: auto.id]);
    percorrer (autoridades) {
      fiscaisNome << item.fiscal?.nome;
      fiscaisMatricula << item.fiscal?.matricula;
    }
  }

  // Sem infração no auto: usa as infrações da própria notificação
  se (infracoes.isEmpty()) {
    nfInfracoes = gf.notificacaoFiscalInfracao.busca(criterio: "notificacaoFiscalId = " + nf.id);
    percorrer (nfInfracoes) {
      infracoes << (txt(item.infracao?.descricao) != "" ? item.infracao?.descricao : item.descricaoInfracao);
    }
  }

  fonte.inserirLinha([
    numeroNotificacao: numeroNotificacao,
    processo: processo,
    numeroAuto: numeroAuto,
    nomeContribuinte: nome,
    cpfCnpj: formataDoc(doc),
    atividadePrincipal: atividade,
    codigoAtividade: codigoAtividade,
    endereco: endereco,
    descricaoAuto: descricaoAuto,
    dispositivoLegal: juntar(infracoes, "\n"),
    fiscalNome: juntar(fiscaisNome, " / "),
    fiscalMatricula: juntar(fiscaisMatricula, " / "),
    dataAuto: dataAuto
  ]);
}

retornar fonte;
// 2026-12-14