---
data: '2026-12-11'
sistema: _geral
status: validada
origem: 2026-12-11-porto-real-guia-unificada-inscricao
tags: [jrxml, upload, brasao, parametro, erro-422]
---

# .jrxml recusado no upload: parâmetro declarado duas vezes

**Erro:** ao salvar o .jrxml no diálogo RELATÓRIO do editor, o toast "Falha ao carregar o arquivo JRXML." e o POST `.../rascunhos/<n>/componentes/<n>/acoes/atualizar-definicao` devolve **422** com só essa mensagem.

**Causa:** o .jrxml acrescentava `<parameter name="ENTIDADE_BRASAO" class="java.awt.Image"/>`, mas o arquivo copiado já declarava esse parâmetro (sem usar). Parâmetro repetido invalida o relatório. O XML continuava bem formado, então o `minidom` não acusou.

**Correção / como usar:**
- Antes de acrescentar um parâmetro do sistema (`ENTIDADE_BRASAO`, `ENTIDADE_NOME`, `USUARIO_ID`...), procure: `grep -c 'parameter name="ENTIDADE_BRASAO"' relatorio.jrxml` deve dar 1 depois da edição.
- Muitos .jrxml de guia da Custom declaram `ENTIDADE_BRASAO` sem desenhá-lo. Para pôr o brasão, basta o `<image>` no `pageHeader`:

  ```xml
  <image scaleImage="RetainShape" hAlign="Center" vAlign="Middle" isUsingCache="true" onErrorType="Blank">
      <reportElement x="0" y="0" width="44" height="40" uuid="..."/>
      <imageExpression><![CDATA[$P{ENTIDADE_BRASAO}]]></imageExpression>
  </image>
  ```
- O 422 é genérico. Para achar a causa, compare com o último .jrxml aceito e suba variantes com uma mudança de cada vez.

**Também:** o `file_upload` do Chrome só aceita arquivos das pastas da sessão. Com o repositório num worktree fora delas, copie o .jrxml para o scratchpad antes de subir.
