// [AGENTE] Fonte - Auto de infração e intimação
// Baseada no "Script do auto de infração" (Betha, 471476), SEM a geração/armazenamento de numeração (numeracao.gerar/armazenar gravam).
// Relato = descrição do auto (aba DESCRIÇÃO). Exigências = penalidade das infrações do auto. Dispositivo legal = nome (descrição) das infrações do auto.

identificadorEmissao = parametros.identificadorEmissao?.valor;
se (identificadorEmissao == nulo || identificadorEmissao == "") {
  suspender "Para execução do script é necessário informar o identificador da emissão";
}

esquema = [
  numeroAuto: Esquema.caracter,
  nomeContribuinte: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  inscricaoMunicipal: Esquema.caracter,
  telefone: Esquema.caracter,
  endereco: Esquema.caracter,
  bairro: Esquema.caracter,
  atividade: Esquema.caracter,
  local: Esquema.caracter,
  dataHoraAuto: Esquema.data,
  dataLimiteRecurso: Esquema.data,
  relato: Esquema.caracter,
  infracoes: Esquema.caracter,
  exigencias: Esquema.caracter,
  dispositivoLegal: Esquema.caracter,
  valorTotal: Esquema.numero,
  autuantes: Esquema.caracter,
  processoAdministrativo: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);

gf = Dados.gestaoFiscal.v1;

dadosEmitir = gf.autoDeInfracao.emitir.busca(parametros: ["id": identificadorEmissao], primeiro: true);
se (dadosEmitir == nulo) {
  suspender "Não foi possível recuperar os dados para emissão. Identificador: " + identificadorEmissao;
}

auto = gf.autoInfracao.busca(criterio: "id = " + dadosEmitir.idAuto, primeiro: true);
se (auto == nulo) {
  suspender "Não foi possível localizar o auto de infração da emissão " + identificadorEmissao;
}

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

end = gf.pessoa.enderecos.busca(parametros: [idPessoa: auto.contribuinte.id], criterio: "principal = 'SIM'", primeiro: true);

endereco = "";
bairro = "";
local = "";
se (end != nulo) {
  log = txt((txt(end.logradouro?.tipoLogradouroAbreviatura) + " " + txt(end.logradouro?.nome)));
  endereco = log;
  se (txt(end.numero) != "") { endereco = endereco + ", nº " + txt(end.numero); }
  se (txt(end.complemento) != "") { endereco = endereco + ", " + txt(end.complemento); }
  bairro = txt(end.bairro?.nome);
  local = juntar([bairro, txt(end.municipio?.nome), txt(end.municipio?.uf)], ", ");
}

atividades = [];
servicosPessoa = gf.pessoa.servicos.busca(parametros: [idPessoa: auto.contribuinte.id]);
se (servicosPessoa != nulo) {
  percorrer (servicosPessoa) {
    d = txt(item.cnae?.descricao);
    se (d == "") { d = txt(item.servico?.descricao); }
    atividades << d;
  }
}

descricoes = [];
penalidades = [];
legislacoes = [];
valorTotal = 0;
autosInfracoes = gf.autoInfracao.infracoes.busca(parametros: [idAuto: auto.id]);
se (autosInfracoes != nulo) {
  percorrer (autosInfracoes) {
    descricoes << item.infracao?.descricao;
    penalidades << item.infracao?.penalidade;
    legislacoes << item.infracao?.legislacao;
    valorTotal = valorTotal + (item.valorTotal ?: 0);
  }
}

fiscais = [];
autoridades = gf.autoInfracao.autoridadesFiscais.busca(parametros: [idAuto: auto.id]);
se (autoridades != nulo) {
  percorrer (autoridades) {
    fiscais << item.fiscal?.nome;
  }
}

numeroAuto = (txt(auto.sigla) != "" ? txt(auto.sigla) + "-" : "") + txt(auto.codigo) + (txt(auto.ano) != "" ? "/" + txt(auto.ano) : "");

dataLimite = nulo;
se (auto.dataLimiteRecurso != nulo && Datas.formatar(auto.dataLimiteRecurso, 'yyyy-MM-dd') != '1800-01-01') {
  dataLimite = auto.dataLimiteRecurso;
}

// Auto sem descrição vem com o texto padrão do sistema: trata como vazio
relato = txt(auto.descricao);
se (relato.toLowerCase() == "descrição da auto de infração" || relato.toLowerCase() == "descrição do auto de infração") { relato = ""; }

linha = [
  numeroAuto: numeroAuto,
  nomeContribuinte: txt(auto.contribuinte.nome),
  cpfCnpj: formataDoc(auto.contribuinte.cpfCnpj),
  inscricaoMunicipal: txt(auto.contribuinte.inscricaoMunicipal),
  telefone: txt(auto.contribuinte.telefone),
  endereco: endereco,
  bairro: bairro,
  atividade: juntar(atividades, "; "),
  local: local,
  dataHoraAuto: auto.dhAuto,
  dataLimiteRecurso: dataLimite,
  relato: relato,
  infracoes: juntar(descricoes, "\n"),
  exigencias: juntar(penalidades, "\n"),
  dispositivoLegal: juntar(descricoes, "\n"),
  valorTotal: valorTotal,
  autuantes: juntar(fiscais, " / "),
  processoAdministrativo: txt(auto.processoAdministrativo)
];

fonte.inserirLinha(linha);

retornar fonte;
// 2026-12-14