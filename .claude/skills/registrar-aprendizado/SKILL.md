---
name: registrar-aprendizado
description: Ao fim de uma demanda, grava as lições aprendidas em conhecimento/<sistema>/licoes/, atualiza fontes.md/padroes.md com fatos confirmados, valida, commita no branch demanda/<slug>, faz push e abre o PR com o gh. Use como último passo de nova-demanda.
---

# Registrar o aprendizado

## 1. Lições
Para cada `erro → causa → correção` e cada descoberta (campo, tema, padrão) da demanda:
1. Procure em `conhecimento/` se já existe (`grep -ri "<trecho da mensagem ou do campo>" conhecimento/`). Se existir, acrescente "Visto também em: <demanda>" na lição existente, em vez de criar outra.
2. Se for nova, crie `conhecimento/<sistema>/licoes/<AAAA-MM-DD>-<slug-curto>.md` (use `conhecimento/_geral/licoes/` se não for de um sistema só; crie a pasta se precisar):

   ```markdown
   ---
   data: 'AAAA-MM-DD'
   sistema: <sistema>
   status: validada        # validada se a conferência aprovou; nao_validada se não
   origem: <pasta da demanda>
   tags: [..]
   ---
   # <título>
   **Erro/descoberta:** ...
   **Causa:** ...
   **Correção / como usar:** ```groovy ... ```
   ```
3. Nada de dados de cliente nas lições: sem nomes de pessoas, valores reais ou CPF/CNPJ.

## 2. Catálogo e padrões
- `conhecimento/<sistema>/fontes.md`: acrescente os campos e temas **usados com sucesso** (numa execução "Concluído"), citando a demanda em "visto em".
- `conhecimento/<sistema>/padroes.md`: acrescente um padrão só quando ele resolveu algo que vai se repetir.
- `conhecimento/_geral/armadilhas.md`: acrescente quando a armadilha não for de um sistema só.

## 3. Validar, commitar e abrir o PR
Este passo é obrigatório: a demanda só termina com o PR aberto.

```bash
python ferramentas/validar_repo.py .
```
Se falhar, corrija. **Não commite com o validador falhando.**

Confira o branch (`git branch --show-current` deve ser `demanda/<slug>`; se estiver no `main`, crie o branch antes com `git switch -c demanda/<slug>`). Antes do `git add`, rode `git status` e confira que não entra `.pdf`, `.xls`, `.xlsx`, `.csv` nem `.json` de execução.

```bash
git add conhecimento/ demandas/<pasta>/ .claude/skills/operar-studio/mapa-studio.md
git commit -m "demanda: <título> (<cliente>)"
git push -u origin demanda/<slug>
```

Abra o PR com o `gh` (já autenticado na conta do GitHub). Escreva o corpo num arquivo do scratchpad, não no repositório:

```bash
gh pr create --base main --head demanda/<slug> --title "demanda: <título> (<cliente>)" --body-file <scratchpad>/pr-body.md
```

Corpo do PR:

```markdown
## Demanda
<pedido em uma ou duas frases> · sistema: <sistema> · pasta: `demandas/<pasta>/`

## Artefatos [AGENTE]
- <nome> — <link do detalhe no Studio>

## Conferência
<veredito> — <resumo: requisitos atendidos, totais comparados>

## Lições
- `conhecimento/<sistema>/licoes/<arquivo>.md` — <uma linha>
- (fontes.md / padroes.md atualizados: <o quê>)

## Para o revisor
- [ ] As lições não têm dados de cliente
- [ ] O técnico renomeou e flexibilizou o artefato (o agente não faz isso)

🤖 Generated with [Claude Code](https://claude.com/claude-code)
```

- Se já existir PR para o branch (`gh pr view demanda/<slug> --json url`), só faça o push: o PR se atualiza sozinho.
- Confira que o PR ficou aberto: `gh pr view demanda/<slug> --json url,state` deve mostrar `OPEN`. Push sem PR não conta como entregue.
- Se o `gh` falhar (sem rede, sem login), não insista: mostre o link `https://github.com/sigeinbr/artefatos-betha/compare/main...demanda/<slug>` e diga ao técnico que o PR ainda não existe e que ele precisa abri-lo por esse link.
- **Nunca faça merge do PR** nem ligue auto-merge.

Mostre ao técnico o link do PR e diga: "PR aberto: <link>. Ele precisa ser revisado antes de entrar no main. Quando o artefato for renomeado e flexibilizado, rode `extrair-base` para ele virar exemplo."
