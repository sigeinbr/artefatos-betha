// SIMULAÇÃO (só leitura) do ticket 71080 - nenhuma chamada grava; cada operação vira um "imprimir"
// 1) matrícula 34606: afastamento por demissão (RESCISAO / DEMITIDO) com data final 31/12/2025 -> data final 01/02/2023
// 2) matrícula 17055: excluir o afastamento por rescisão de id 47913205
NOVA_DATA_FINAL = "2023-02-01"
ID_AFASTAMENTO_EXCLUIR = 47913205

linhas = []
fonteMatriculas = Dados.pessoal.v2.matriculas
fonteAfastamentos = Dados.pessoal.v2.afastamentos
camposAfastamento = "id, inicioAfastamento, fimAfastamento, decorrente, retornoTrabalho, tipoAfastamento(descricao, classificacao), matricula(codigoMatricula(numero), id, situacao, tipo)"

// --- 1) matrícula 34606
matricula = fonteMatriculas.busca(criterio: "codigoMatricula.numero = '34606'", campos: "id, codigoMatricula(numero, contrato)", primeiro: true)
linhas << "matricula 34606 -> id " + matricula?.id
dados = fonteAfastamentos.busca(criterio: "matricula.id = " + matricula.id, campos: camposAfastamento)
linhas << "afastamentos da matricula 34606: " + dados.size()
alvos = dados.findAll { it.decorrente.toString() == "RESCISAO" && it.fimAfastamento?.formatar("yyyy-MM-dd") == "2025-12-31" }
linhas << "com decorrente RESCISAO e data final 31/12/2025: " + alvos.size()
if (alvos.size() == 1) {
  a = alvos[0]
  linhas << "  ALVO id=" + a.id + " tipo=" + a.tipoAfastamento?.descricao + " (" + a.tipoAfastamento?.classificacao + ") inicio=" + a.inicioAfastamento?.formatar("dd/MM/yyyy") + " fim=" + a.fimAfastamento?.formatar("dd/MM/yyyy") + " retorno=" + a.retornoTrabalho?.formatar("dd/MM/yyyy")
  linhas << "  ALTERARIA (GET + POST em lote de 1 item em .../service-layer/v1/api/afastamento/" + a.id + "): fimAfastamento " + a.fimAfastamento?.formatar("yyyy-MM-dd") + " -> " + NOVA_DATA_FINAL
} else {
  linhas << "  NAO ALTERARIA: esperado exatamente 1 afastamento"
}

// --- 2) matrícula 17055
excluir = fonteAfastamentos.busca(criterio: "id = " + ID_AFASTAMENTO_EXCLUIR, campos: camposAfastamento)
linhas << "afastamento " + ID_AFASTAMENTO_EXCLUIR + ": " + excluir.size() + " encontrado(s)"
excluir.each { e ->
  numero = e.matricula?.codigoMatricula?.numero
  ok = numero.toString() == "17055" && e.decorrente.toString() == "RESCISAO"
  linhas << "  matricula=" + numero + " decorrente=" + e.decorrente + " tipo=" + e.tipoAfastamento?.descricao + " (" + e.tipoAfastamento?.classificacao + ") inicio=" + e.inicioAfastamento?.formatar("dd/MM/yyyy") + " fim=" + e.fimAfastamento?.formatar("dd/MM/yyyy") + " retorno=" + e.retornoTrabalho?.formatar("dd/MM/yyyy")
  linhas << (ok ? "  EXCLUIRIA (DELETE em lote de 1 item) o afastamento id=" + e.id : "  NAO EXCLUIRIA: matricula ou decorrente nao conferem")
}

imprimir linhas.join("\n")
suspender("simulacao:\n" + linhas.join("\n"))
