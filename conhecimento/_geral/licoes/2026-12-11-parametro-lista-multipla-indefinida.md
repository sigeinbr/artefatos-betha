---
data: '2026-12-11'
sistema: _geral
status: validada
origem: 2026-12-11-itaguai-remover-rescisao-indevida
tags: [parametros, lista-multipla, indefinida, studio]
---

# Parâmetro "Lista múltipla" com opções "Indefinida" para o usuário digitar vários valores

**Descoberta (técnico):** em vez de `Caracter` com valores separados por vírgula, use Tipo `Lista múltipla` e Opções da lista `Indefinida`. O usuário digita o valor, tecle Enter e ele vira um item da lista. Com Obrigatório = Sim, o Studio já barra a execução vazia (não precisa validar no script).

**Uso no código:**
```groovy
numeros = (parametros.p_matriculas.selecionados.valor ?: []).collect { it.toString() }
```
**Armadilha do editor:** depois de EDITAR, clique em "Editar o script" antes do `setValue`; se a edição não pegar, o Publicar republica o código antigo (confira com Visualizar). Ver também `2026-11-30` em `operar-studio`.
