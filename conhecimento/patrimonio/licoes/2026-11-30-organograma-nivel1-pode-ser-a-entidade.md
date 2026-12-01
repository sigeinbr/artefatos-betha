---
data: '2026-11-30'
sistema: patrimonio
status: validada
origem: 2026-11-30-brejetuba-exportacao-bens-csv-importacao
tags: [organograma, centro-de-custo, nivel, localizacao-fisica, grupo, vida-util, exportacao]
---

# Organograma nível 1 pode ser a própria entidade; cadastros que vêm vazios

**Descoberta (exportação de bens para layout de importação):**

1. **Nível 1 do organograma = entidade.** Num cliente, o nível 1 tinha só "03-PREFEITURA ..." e "02-FUNDO MUNICIPAL DE SAÚDE ...". Usar o nível 1 como centro de custo deu 2 valores para 10 mil bens. O nível 2 (secretarias) deu 15. Antes de escolher o nível, conte os valores distintos e mostre ao técnico.
2. **Prefixo do nível não é fixo.** O padrão `take(2)` dos exemplos não serve para todo cliente. Calcule, por configuração e nível, o maior número de dígitos significativos dos organogramas daquele nível e compare os bens por esse prefixo (ver `padroes.md`, "Organograma de nível N de um bem").
3. **`localizacaoFisica` vazia em 2/3 dos bens.** Quando o destino exige localização, combine com o técnico um substituto (aqui: descrição do organograma do bem).
4. **`grupoBem.vidaUtil` = 0 em todos os grupos**, com `percentualDepreciacaoAnual` preenchido (10%, 20%, 1,67%...). A vida útil em anos sai de `100 / %` arredondado, se o técnico aprovar. Grupos com 0% (ex.: terrenos, obras) ficam 0.
5. **CPF/CNPJ do fornecedor quase nunca válido** (`fornecedor.pessoa.cpfCnpj`), e **o bem não tem data do comprovante** (só `numeroComprovante` e `tipoComprovante`).

**Como usar:** em qualquer exportação/cadastro por centro de custo, leia o organograma por nível (não só `take(2)`), confira a distribuição antes de entregar e pergunte ao técnico o que fazer com obrigatórios vazios.
