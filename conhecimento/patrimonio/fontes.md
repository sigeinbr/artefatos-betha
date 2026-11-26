# Fontes de dados: Patrimônio (curado)

- A lista completa de temas e campos usados pelos exemplos está em `fontes-observadas.md`, gerado por `python ferramentas/catalogo_fontes.py patrimonio`. Gere de novo depois de cada `extrair-base`.
- Este arquivo guarda o que foi **confirmado e explicado**: o significado de cada campo, as armadilhas e os exemplos de referência. A skill `registrar-aprendizado` acrescenta entradas aqui.

## Dados.patrimonio.v1.bens

É o cadastro do bem, com valores, aquisição e vínculo com empenho e comprovante.

| Campo | Significado | Visto em |
|---|---|---|
| `id`, `numeroPlaca`, `descricao` | identificação do bem | controle-de-bens, relacao-de-bens-rj |
| `dataAquisicao` | data de aquisição/incorporação; filtro de período padrão | controle-de-bens-rj, entradas-por-docfiscal |
| `bemValores(vlAquisicao)` | valor de aquisição = **valor incorporado** | [TESTE] Porto Real, controle-de-bens-por-organograma-paisagem-rj |
| `bemValores(vlDepreciado, vlLiquidoContabil, vlUltimaReavaliacao)` | valores contábeis | baixa-de-bens-patrimoniais |
| `fornecedor(id, pessoa(nome, cpfCnpj))` | fornecedor da aquisição. **Na doação, é o doador** | entradas-por-docfiscal, relacao-de-bens-rj |
| `numeroAnoEmpenho` | empenho como texto `"numero/ano"` (ver `padroes.md`) | entradas-por-docfiscal, relacao-de-bens-rj |
| `numeroAnoProcesso` | processo como texto `"numero/ano"` | entradas-por-docfiscal, relacao-de-bens-rj |
| `numeroComprovante` | número do comprovante (**nota fiscal**, inclusive a de doação) | entradas-por-docfiscal, listagem-de-bens-em-desuso |
| `tipoComprovante(id, descricao)` | tipo do comprovante (nota fiscal, termo...) | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `tipoAquisicao(id, descricao, classificacao)` | forma de aquisição (compra, **doação**...) | transparencia-2-gerar-arquivos |
| `organograma(numero, descricao)` | unidade/órgão (ver `padroes.md`) | [TESTE] Porto Real |
| `camposAdicionais.BensDoados.processoNumAno` | campo adicional de uma entidade (não é padrão do sistema) | controle-de-bens-por-organograma-paisagem-rj |
| `entidade.id` | filtro obrigatório por entidade | todos |

**Exemplo de referência para "bens por fornecedor/empenho/nota fiscal":** `exemplos/patrimonio/entradas-por-docfiscal/`. Leia antes de começar uma demanda parecida.

## Dados.patrimonio.v1.organogramas

| Campo | Significado | Visto em |
|---|---|---|
| `numero`, `descricao` | número completo (texto de dígitos) e nome | [TESTE] Porto Real |

## Outros temas

Baixas (`baixas`, `baixaBens`, `tiposBaixas`), depreciação (`depreciacoes`, `depreciacaoBens`), reavaliação, inventário, cessão e seguros: veja os campos em `fontes-observadas.md` e os exemplos citados lá.
