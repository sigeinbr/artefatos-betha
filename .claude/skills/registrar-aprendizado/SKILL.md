---
name: registrar-aprendizado
description: Ao fim de uma demanda, grava as lições aprendidas em conhecimento/<sistema>/licoes/, atualiza fontes.md/padroes.md com fatos confirmados, valida, commita no branch demanda/<slug>, faz push e mostra o link para o técnico abrir o PR. Use como último passo de nova-demanda.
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

## 3. Validar e enviar
```bash
python ferramentas/validar_repo.py .
```
Se falhar, corrija. **Não commite com o validador falhando.**

```bash
git add conhecimento/ demandas/<pasta>/ .claude/skills/operar-studio/mapa-studio.md
git commit -m "demanda: <título> (<cliente>)"
git push -u origin <branch>
```

Mostre ao técnico: "Abra o PR em https://github.com/sigeinbr/artefatos-betha/compare/main...<branch> e peça a revisão de outro técnico. Quando o artefato for renomeado e flexibilizado, rode `extrair-base` para ele virar exemplo."
