---
data: '2026-12-14'
sistema: tributos
status: validada
origem: 2026-12-14-custom-auto-de-infracao
tags: [gestao-fiscal, auto-de-infracao, termo, natureza, identificadorEmissao, copiar, fonte-dinamica]
---

# Modelo de termo do auto de infração (Gestão Fiscal): copiar o original e trocar a fonte

**Contexto:** na tela do auto de infração (Fiscalização > Auto de infração > aba TERMOS > "Adicionando termo do auto de infração"), a lista "Selecione o modelo do termo" mostra os relatórios do Gestão Fiscal Cloud (sistema **125** no Studio) com a natureza **Auto de infração**. O padrão é "Auto de infração" (relatório 376404, Betha), com a fonte "Script do auto de infração" (471476).

**Como fazer um modelo novo:**
1. No detalhe do 376404, **COPIAR** (EDITAR fica desabilitado no original flexibilizado). A cópia já vem com a natureza "Auto de infração" e o parâmetro do relatório "Identificador da emissão" ligado ao `identificadorEmissao` da fonte.
2. Crie a fonte `[AGENTE]` com o mesmo parâmetro `identificadorEmissao` (Caracter, obrigatório). A tela passa o valor por esse nome.
3. No rascunho da cópia: PROPRIEDADES → "Script de fonte dinâmica" (busca por JS no campo do select2, ver `operar-studio`) → escolha a fonte `[AGENTE]` → SALVAR; RELATÓRIO → suba o .jrxml; FONTE DINÂMICA → confira o mapeamento → PUBLICAR.

**Leitura dos dados:** `autoDeInfracao.emitir.busca(parametros: ["id": identificadorEmissao], primeiro: true)` devolve `idAuto`; com ele, `autoInfracao.busca(criterio: "id = " + idAuto)`. Campos em `conhecimento/tributos/fontes.md` ("Gestão Fiscal").

- Relato (aba DESCRIÇÃO do auto) = `auto.descricao`.
- Penalidade (cadastro da infração, "Cadastros de procedimento fiscal") = `autoInfracao.infracoes[].infracao.penalidade`; Legislação = `infracao.legislacao`.

**Preferência do técnico (Custom):** no quadro OCORRÊNCIA vai só a descrição do auto, ocupando o quadro, sem Local/Data/Hora nem rótulo "Relato"; textos longos sem sublinhado e em fonte 9. Dispositivo legal = nome da infração (`infracao.descricao`, o que aparece na aba INFRAÇÕES), não `infracao.legislacao`.

**Descrição padrão:** auto sem descrição pode vir com o texto "Descrição da Auto de Infração" em `autoInfracao.descricao`. Trate esse texto como vazio.

**Identificador de emissão:** cada termo adicionado na tela gera uma emissão nova. Um identificador antigo continua válido e imprime o auto daquela emissão, que pode não ser o auto aberto na tela. Antes de concluir que a fonte trouxe o auto errado, liste a emissão (`emitir.busca` sem `primeiro`) e veja o `idAuto`.

**Não validado:** a exibição do modelo `[AGENTE]` na lista da tela de termos (o agente não opera o Gestão Fiscal).
