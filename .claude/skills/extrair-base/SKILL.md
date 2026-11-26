---
name: extrair-base
description: Traz para exemplos/<sistema>/ os relatórios e scripts VÁLIDOS da entidade Custom no Studio Betha (ficha + código), de forma retomável, e registra lições "nao_validada" a partir do histórico de erros de artefatos de teste. Use para montar ou atualizar a base de exemplos de um sistema.
---

# Extrair a base de exemplos de um sistema

Entrada: o sistema (pasta, por exemplo `patrimonio`) e o id dele no Studio (`.claude/skills/operar-studio/mapa-studio.md`).

Leia antes:
- `.claude/skills/operar-studio/SKILL.md` e o `mapa-studio.md`;
- as regras do `CLAUDE.md`.

**Esta skill só lê o Studio.** Nunca clique em EDITAR, PUBLICAR, EXCLUIR ou COPIAR aqui.

## Regra de validade

Para cada artefato, leia o detalhe:

| Situação | Decisão | `flexibilizado_por` na ficha |
|---|---|---|
| Tem o campo "Flexibilizado por" com BETHA SISTEMAS ou CUSTOM | válido | o texto do campo |
| Não tem o campo (artefato próprio da Custom) | válido | `CUSTOM INFORMATICA LTDA (própria)` |
| Nome contém "teste" (qualquer caixa), `[AGENTE]` ou "[Apenas para os técnicos]" | **ignorar** | — |
| Relatório com Origem `Padrão` (não tem script de fonte) | **ignorar** (motivo `origem Padrão`) | — |
| Flexibilizado por outra organização | **ignorar** | — |

## Passo a passo

1. **Listar.** Abra a lista de relatórios da Custom/sistema, mude "resultados por página" para 100 e colete por JS `[...document.querySelectorAll('a[href*="/relatorio/"]')]` (nome + id). Repita com ANTERIOR/PRÓXIMA se houver mais de 100. Faça o mesmo na lista de scripts (`visao=scripts`) com `a[href*="/script/"]`. Não precisa listar `visao=fontes-dinamicas`: as fontes vêm pelos relatórios.
2. **Para cada artefato**, pule-o se `python ferramentas/ficha.py visto <sistema> <identificador_publico>` imprimir `sim`. O identificador público aparece no detalhe. Se você ainda não abriu o detalhe, faça a checagem depois de ler o identificador.
3. **Relatório:**
   - abra o detalhe e leia nome, descrição, Origem da fonte, Natureza, Versão atual, Flexibilizado por e Identificador público;
   - pegue o id do script da fonte pelo link "Dinâmica v2": `document.querySelector('a[href*="scripts.plataforma"]').href`;
   - abra esse script, clique em VISUALIZAR e leia o código com `CodeMirror.getValue()`.
4. **Script** (tipo `Script`): abra o detalhe, aplique a regra de validade e leia o código pelo VISUALIZAR.
5. **Gravar:**
   - **Válido:** escreva `meta.json` e o código num arquivo no scratchpad e rode `python ferramentas/ficha.py gravar <meta.json> <codigo>`. O meta tem `tipo` (relatorio|script), `nome`, `sistema`, `identificador_publico`, `flexibilizado_por`, `origem_url` (URL do detalhe), `extraido_em` (hoje, AAAA-MM-DD) e, opcionalmente, `descricao`, `natureza`, `versao` e `fonte_nome` (o nome do script da fonte).
   - **Ignorado:** rode `python ferramentas/ficha.py ignorar <sistema> <identificador_publico> "<motivo>"`.
6. **Lições do histórico** (só para artefatos com "teste" no nome que tenham execuções com ⚠ ERRO na aba EXECUÇÕES):
   - abra o ERRO da execução mais recente com falha e leia a mensagem;
   - compare a versão com erro com a versão seguinte, que concluiu (aba ATUALIZAÇÕES do script), quando isso estiver visível;
   - crie `conhecimento/<sistema>/licoes/<data-da-execucao>-<slug-curto>.md` com o frontmatter `data`, `sistema`, `status: nao_validada`, `origem: <slug do artefato>`, `tags`, e no corpo o erro, a causa provável e a correção observada.
   - Não registre lição repetida: antes, procure a mensagem de erro em `conhecimento/`.
7. **Checkpoint.** A cada 10 artefatos, rode `python ferramentas/validar_repo.py .`. O controle já fica gravado a cada chamada do `ficha.py`, então dá para retomar a qualquer momento.
8. **Fim.** Rode o validador de novo e mostre um resumo: quantos foram extraídos e quantos ignorados, por motivo.

## Dicas

- Agrupe navegar + esperar 6–8 s + JS num único `browser_batch` por tela.
- O código pode ser longo. Grave direto em arquivo e não o repita na conversa.
- Nunca grave dados de execução (PDF, planilhas), só código e metadados.
