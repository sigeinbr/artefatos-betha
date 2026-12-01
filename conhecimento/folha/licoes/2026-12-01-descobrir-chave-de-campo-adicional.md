---
data: '2026-12-01'
sistema: folha
status: validada
origem: 2026-12-01-pirai-siope-campos-adicionais
tags: [bfc, camposAdicionais, funcionario, siope, diagnostico]
---

# Descobrir a chave de um campo adicional do funcionário pelo rótulo da tela

**Descoberta:** a tela do Folha mostra só o rótulo ("Código do Local do Exercício"). A chave no BFC é o rótulo sem acento, em minúsculas, com `_` e **cortado em 25 caracteres**: "Código do Local do Exercício" → `codigo_do_local_do_exerci`; "Categoria Profissional SIOPE" → `categoria_profissional_si`; "Segmento de Atuação" → `segmento_de_atuacao`. Os três ficam no grupo `padrao`. Cuidado com "de"/"do": o script SIOPE original tinha `codigo_do_local_de_exerci` (outra entidade), que em Piraí vem vazio.

**Causa:** pedir uma chave que não existe em `camposAdicionais.padrao(...)` **não dá erro**; o valor só vem vazio. Por isso um script pode "Concluir" lendo a chave errada e jogar todo mundo para a inconsistência.

**Como descobrir:** script `[AGENTE]` só leitura, executado no contexto do cliente, que conta quantas matrículas têm cada chave candidata preenchida e mostra uma amostra (código/descrição de tabela, sem dados pessoais) por `suspender`:

```groovy
chaves = ["codigo_do_local_do_exerci", "codigo_do_local_de_exerci", "categoria_profissional_si", "segmento_de_atuacao"]
campos = "id, funcionario(camposAdicionais(padrao(" + chaves.join(", ") + ")))"
cont = [:]; amostra = [:]
percorrer(Dados.pessoal.v2.matriculas.busca(campos: campos, criterio: "situacao = 'TRABALHANDO'")) { m ->
  pad = m.funcionario?.camposAdicionais?.padrao
  percorrer(chaves) { k ->
    v = pad ? pad[k] : null
    se(v != null && v != [:] && v != '') { cont[k] = (cont[k] ?: 0) + 1; se(!amostra[k]) { amostra[k] = "" + v } }
  }
}
suspender("debug: cont=$cont amostra=$amostra")
```

Campo do tipo lista volta como `[valor: "03", descricao: "3-Docente ..."]`. O código do SIOPE está no começo da **descrição** (antes do primeiro "-"), não no `valor`.

Ver também: `conhecimento/_geral/licoes/2026-11-27-campos-adicionais-nao-vao-sozinhos.md`.
