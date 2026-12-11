---
data: '2026-12-11'
sistema: folha
status: validada
origem: 2026-12-11-itaguai-eventos-horizontal-nivel-referencia
tags: [bfc, remuneracoes, nivelSalarial, classeReferencia, telefone]
---

# Nível, classe/referência e telefone no script "Eventos na horizontal"

**Descoberta:** em `Dados.folha.v2.remuneracoes.buscaComEventos` dá para pedir `matricula.funcionario.nivelSalarial(id, descricao)` e `matricula.funcionario.classeReferencia(id, classe, referencia)` junto dos demais campos; `classe` e `referencia` são campos separados e podem vir vazios. O telefone não vem da folha: use `Dados.pessoal.v2.pessoaFisica.buscaTelefone`.

**Como usar:**
```groovy
campos: "... funcionario(cargo(id, descricao), nivelSalarial(id, descricao), classeReferencia(id, classe, referencia), ...)"

def dadosTelefone = fontePessoaFisica.buscaTelefone(campos: "descricao, numero", parametros: ["pessoaFisicaId": registro.matricula.pessoa.id])
def telefone = dadosTelefone.collect { it.numero }.findAll { it }.unique().join(" / ")
linha[converterTexto("Nivel")] = converterTexto(registro.matricula.funcionario.nivelSalarial?.descricao ?: "")
```
Use `?.` e `?: ""` em todos: estagiário e comissionado não têm esses campos em `funcionario`.

**Ajuste de script que só existia na entidade do cliente:** copie para a Custom um script da Custom com os mesmos parâmetros (COPIAR) e troque só o código, para herdar os parâmetros.
