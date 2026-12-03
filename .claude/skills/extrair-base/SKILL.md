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
| Nome marcado como fora de uso: `[NÃO USAR]` ou "NÃO USAR" em qualquer posição, `NÃO UTILIZAR`, `(Descontinuado)` | **ignorar** (motivo `fora de uso`) | — |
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

9. **Segredos e catálogo.** Rode `python ferramentas/ficha.py redigir`. O `gravar` já mascara, mas confira. Depois rode `python ferramentas/catalogo_fontes.py <sistema>` para regenerar `conhecimento/<sistema>/fontes-observadas.md`.

10. **Commit e PR.** Trabalhe no branch `base/<sistema>` (crie com `git switch -c base/<sistema>` a partir do `main` antes de começar a extração). No fim, com o validador passando e sem nenhum `.json` de download no `git status`:
    ```bash
    git add exemplos/ conhecimento/ .claude/skills/
    git commit -m "feat: base de exemplos do <Sistema> (<N> artefatos válidos)"
    git push -u origin base/<sistema>
    gh pr create --base main --head base/<sistema> --title "feat: base de exemplos do <Sistema>" --body-file <scratchpad>/pr-body.md
    ```
    O corpo traz o resumo do passo 8 (extraídos, ignorados por motivo, lições criadas) e termina com `🤖 Generated with [Claude Code](https://claude.com/claude-code)`. Mostre o link do PR ao técnico. Nunca faça merge. Se o `gh` falhar, mostre `https://github.com/sigeinbr/artefatos-betha/compare/main...base/<sistema>`.

## Caminho rápido pela API (validado na extração do Compras, 2026-11-27)

Em vez de abrir artefato por artefato, leia tudo pelas APIs que o próprio Studio usa, só com GET, de dentro de uma aba do Studio no sistema certo. O `$http` do Angular já manda a autenticação: `$http=angular.element(document.body).injector().get('$http')`.

1. **Listas:** `GET https://plataforma-extensoes.betha.cloud/api/extensao?filter=tipo = 'RELATORIO'&offset=0&limit=100` (codifique o filtro com `encodeURIComponent`; repita com `offset` até vir menos de 100). Faça o mesmo com `tipo = 'SCRIPT'`. O sistema vem do contexto da aba (`contexto.sistema`).
2. **Campos de cada item:** `titulo`, `descricao`, `referencia {id, revisao, versao}`, `flexibilizacao` (null = própria da Custom; senão `flexibilizacao.entidade` é o id da organização) e `propriedades` (lista chave/valor): `identificadorPublico`, `origemFonteDados` (`DINAMICA_V2`, `PADRAO`, `NENHUMA`), `identificadorScript` (no relatório: o `identificador` da fonte) e `tipoScript` (`JOB` = Script, `FONTE_DINAMICA`, `COMPONENTE`, `CRITICA`).
3. **Nome da organização que flexibilizou:** `GET https://plataforma-licencas.betha.cloud/licenses/v0.1/api/entities?id=<entidade>`. Aplique a regra de validade com esse nome.
4. **Código:** `GET https://plataforma-scripts.betha.cloud/scripts/v1/api/scripts/<referencia.id>/revisoes/<referencia.revisao>` → `codigoFonte`. No relatório, use a referência da fonte (o script cujo `identificador` é o `identificadorScript` do relatório). Erro 422 = código protegido pela Betha (EDITAR e VISUALIZAR desabilitados no detalhe): ignore com o motivo `código protegido (Visualizar desabilitado)`.
5. **Trazer para o disco:** monte na página uma lista com o `meta` de cada artefato (o mesmo do `ficha.py gravar`) mais `codigo`. Peça ao técnico autorização para o download e baixe como JSON por um link `blob:`. Depois mova o arquivo para o scratchpad, chame `ficha.gravar_extracao` para cada item e apague o arquivo baixado. Não commite o JSON.
6. **Ignorados:** gere na página a lista `identificador<TAB>motivo` e grave com `ficha.registrar_ignorado`. O `javascript_tool` corta o retorno em cerca de 1000 caracteres: leia em blocos de 15 linhas.

**Vínculo relatório → fonte (visto no Tesouraria, 2026-11-28):** o `identificadorScript` do relatório pode ser o `identificador` **ou** o `identificadorPublico` da fonte. Procure nos dois. Se não achar em nenhum, a fonte não está acessível para a Custom: no detalhe, "Dinâmica v2" aparece como texto sem link, e a API de scripts não a devolve. Ignore com o motivo `fonte inacessível (link da fonte desabilitado)`. No Tesouraria foram 44 dos 81 relatórios dinâmicos, entre eles os balancetes e boletins padrão da Betha.

**Contábil (2026-11-29):** sistema 68, a maior base até aqui. Foram 599 relatórios e 507 scripts executáveis (`JOB`); da lista de scripts da API, 1.960 são componentes e 566 são fontes. Só 6 relatórios tinham fonte inacessível. O código somou cerca de 25 MB, num único JSON baixado. Nomes muito longos ("PCG Deliberação 285 ...") estouravam o limite de caminho do Windows, e agora o `slug` corta em 100 caracteres, entre palavras.

**Folha (2026-11-30):** sistema 33. Foram 170 relatórios (169 `DINAMICA_V2`, 1 `PADRAO`) e 96 scripts `JOB`; a lista de scripts da API tem ainda 166 fontes, 200 componentes e 5 críticas. Todos os 397 flexibilizados vieram da Betha (entidade 3890) e todas as fontes estavam acessíveis. Ficaram 251 exemplos (cerca de 3,8 MB, num único JSON baixado). Dois nomes marcavam "NAO USAR" sem colchetes (`... - NAO USAR`, `NAO USAR - ...`): procure `nao usar` em qualquer posição e ignore como `fora de uso`.
Componentes da Folha (mesmo dia): 167 nomes importados levaram a 188 componentes (1,9 MB; 1 protegido; 2 nomes inexistentes). Os 20 mais usados (223 KB) vieram num JSON baixado com tamanho e hash de cada código, conferidos antes do `gravar_extracao`: foi o caminho que o técnico preferiu desta vez, mais rápido que ler pela tela.

**Execuções pela API (passo 6):** use `GET https://plataforma-execucoes.betha.cloud/v1/api/execucoes?filter=(artefato.id='<referencia.id>' and artefato.tipo = 'SCRIPT' and artefato.emModoRascunho = false)&limit=50`, com `RELATORIO` no lugar de `SCRIPT` para relatórios e `true` para as execuções do rascunho. As execuções têm `visibilidade` PRIVADO: a API só devolve as do usuário logado. No Contábil, dos 17 artefatos de teste, só 1 execução apareceu, e era do próprio técnico. Então as lições do histórico só saem dos artefatos que o técnico executou.

**Componentes (Contábil, 2026-11-30):**
- **Onde estão:** na lista da API, são os scripts com `tipoScript` = `COMPONENTE`. O `importar("x")` usa o `identificador` (ou o identificador público) do componente.
- **Ponto de partida:** os nomes importados pelos exemplos. Depois, siga os imports dos próprios componentes.
- **O que guardar:** nas famílias com uma versão por ano, só a mais recente. Pule as tabelas de dados (`siops.layout_*`, `componente.mapa.msc*`, `natureza.receitas.siconfi*`, `componente.posicao.ranking*`).
- **Como gravar:** use `meta.tipo = "componente"` e `importado_como = <nome do importar>`. O `ficha.py` grava em `exemplos/<sistema>/componente-<nome>/componente.groovy`.
- **Sem download, pela tela:** foi o que o técnico preferiu no Contábil, e só cabem algumas centenas de KB. O código vai para um `<pre>` na página, e o `get_page_text` o lê. Esse texto perde informação de quatro formas:
  - junta espaços seguidos;
  - corta o espaço no fim da linha;
  - junta linhas vazias seguidas;
  - tira a indentação.
- **Como compensar:** antes de mostrar, marque na página os espaços (`·`), as tabulações (`→`), as linhas vazias (`∅`) e o fim de linha com espaço (`¶`). Depois desfaça as marcas.
- **Como conferir:** compare tamanho e hash (soma de (i+1)×código do caractere, mod 1000000007) entre a página e o arquivo.
- **Segredos:** mascare na página antes de ler. `util_service_layer` tinha tokens Bearer, e `notifica.execucao` tinha chaves de webhook.

**RH (2026-12-01):** sistema 75, base pequena: 34 relatórios, 22 scripts e 8 componentes, todos flexibilizados pela Betha (entidade 3890) ou próprios. Foram extraídos 61 e ignorados 3 (teste, fonte inacessível, código protegido). O JSON baixado chegou na pasta Downloads como `<uuid>.tmp`; reconheça-o pelo tamanho do blob (`b.size`). Se a aba travar no meio (CDP timeout), recarregue e refaça a coleta e o download num único `javascript_tool`, porque as variáveis `window.__*` se perdem.

**Tributos (2026-12-02):** sistema 58. Ele só aparece no seletor de sistemas depois que o técnico tem permissão no Tributos da Custom; se o sistema não estiver na lista, peça a permissão em vez de procurar por outro. A API trouxe 189 relatórios (183 `DINAMICA_V2`, 5 `PADRAO`, 1 `DINAMICA_V1`) e 439 scripts (190 `JOB`, 180 fontes, 60 componentes, 9 críticas). Os flexibilizados vêm de duas organizações da Betha: 3890 (DIRETORIA DE PRODUTOS) e 7155 (DIRETORIA DE PRODUTOS EXTENSÕES); as duas valem. Ficaram 390 exemplos (172 relatórios, 180 scripts, 38 componentes) e 31 ignorados. Nas fontes, o `identificador` (não público) vem `null`: o vínculo relatório → fonte saiu todo pelo `identificadorPublico`.
- **Importar sem parênteses:** a maioria dos scripts do Tributos escreve `importar "enumerador"` (ou `importar 'pixbb_v_2'`). Procure os componentes com `/importar\s*\(?\s*["']([^"']+)["']/`, não só `importar(`; na primeira passada isso deixou 34 componentes de fora.
- **Segredos novos:** os scripts de ajuste pela API do Tributos passam a chave literal em `.chaveIntegracao('...')` ou em `'Bearer ' + '...'`. O `redigir` não pegava essas duas formas; os padrões foram acrescentados em `ferramentas/validar_repo.py` (`SEGREDOS`). Depois do `redigir`, procure ainda literais hexadecimais longos (`['\"][0-9a-fA-F-]{20,}['\"]`) e confira um a um.
- O segundo download chegou como `<uuid>.tmp` (o primeiro veio com o nome certo). Reconheça o arquivo pelo tamanho do blob.

O campo `natureza` vem `null` na API mesmo quando a tela mostra "Geral". Nesse caso a ficha fica sem natureza.

## Detalhes práticos (observados na extração de Patrimônio, 2026-11-26)

- **Link da fonte no relatório:** "Dinâmica v2" não é `<a href>` (usa `ng-click` e abre aba nova). Para pegar o id do script sem abrir aba, intercepte: `let u; const o=window.open; window.open=(x)=>{u=x; return null}; link.click(); window.open=o; u`.
- **Visualizar:** o botão tem o texto "Visualizar". O CodeMirror abre num modal, e o modal fecha com `.modal-header button.close`.
- **Saída longa:** o `javascript_tool` corta o retorno em cerca de 1000 caracteres, e o `get_page_text` tira a indentação. Para trazer o código inteiro:
  1. por JS, coloque `btoa(unescape(encodeURIComponent(codigo)))` num `<article>` novo na página;
  2. leia com `get_page_text` (pode fazer vários num `browser_batch`);
  3. decodifique o base64 em Python (`base64.b64decode(...).decode('utf-8')`);
  4. confira o tamanho com `codigo.length`.
- **Não** suba um servidor local (127.0.0.1) para receber o código: o Chrome mostra ao usuário um aviso de permissão de rede local.
- A descrição dos scripts vem com " edit" no fim (texto do ícone de lápis). Remova.
- Dois artefatos podem ter o mesmo Identificador público (aconteceu com "Modelo 26 - RJ" e "Modelo 26 - RJ 2024"). O `ficha.py` resolve a pasta, mas o controle guarda só um. Registre o caso no fim do resumo.
- Pastas com o mesmo nome (um relatório e um script com o mesmo título) ganham o sufixo `-<tipo>` automaticamente.
- Agrupe navegar + esperar 6–8 s + JS num único `browser_batch` por tela.
- Nunca grave dados de execução (PDF, planilhas), só código e metadados.
