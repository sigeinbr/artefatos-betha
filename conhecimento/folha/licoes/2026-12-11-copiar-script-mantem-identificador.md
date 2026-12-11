---
data: '2026-12-11'
sistema: folha
status: validada
origem: 2026-12-11-custom-conferir-layout-arquivos-atuariais-basegov-2020
tags: [studio, copiar, componente, identificador, importar]
---

# Copiar um componente mantém o identificador: trocar logo, antes de editar

**Descoberta:** COPIAR (engrenagem do detalhe) num script do tipo Componente cria a cópia com o **mesmo identificador** do original (`arquivos_atuariais_basegov_dados_2020` ficou duplicado). Quem faz `importar("<identificador>")` pode pegar o original ou a cópia.

**Causa:** o diálogo "Copiando script" só pede título e descrição; o identificador é copiado junto.

**Como usar:** logo após copiar, no detalhe da cópia clique no valor de "Identificador" (abre "Alterando identificador"), digite o novo e salve (toast "Identificador alterado com sucesso"). Faça isso antes de apontar o `importar(...)` da cópia do chamador. Se o SALVAR ficar esmaecido e o valor não mudar, recarregue e repita com cliques reais (o primeiro clique no campo, com o diálogo ainda animando, não pega).

**Outros detalhes (2026-12-11):**
- O título da cópia não vem preenchido com o nome novo: ao clicar no campo, confira que o texto entrou no Título e não na Descrição (o diálogo muda de posição).
- No editor de script, a barra de ícones fica por volta de y≈72 (viewport 1536x770): Salvar (≈313,72) e Publicar (≈348,72); o editor pode aparecer em branco, mas `document.querySelector('.CodeMirror').CodeMirror` existe, aceita `setValue` e a aba CONSOLE mostra "Script compilado com sucesso.".
- Editar as cópias por patch em JS (`getValue().replace(...)` com contagem de ocorrências, depois `setValue`) evita colar o código inteiro.
