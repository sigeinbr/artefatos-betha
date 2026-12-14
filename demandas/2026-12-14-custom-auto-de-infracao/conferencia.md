---
demanda: 2026-12-14-custom-auto-de-infracao
veredito: aprovado
conferido_em: 2026-12-14
entidade_contexto: CUSTOM INFORMATICA LTDA (sem contexto de outra entidade)
---

# Conferência: termo "Auto de infração" no layout do auto de infração e intimação

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Pegar o modelo "Auto de infração" | cópia do relatório 376404 (COPIAR) → 3193381 | sim |
| 2 | Aparecer como modelo na tela de termos | natureza "Auto de infração" + parâmetro `identificadorEmissao` | sim (natureza conferida no detalhe; a tela de termos não foi aberta pelo agente) |
| 3 | Cabeçalho | `$P{ENTIDADE_BRASAO}`, `$P{ENTIDADE_NOME}`, `numeroAuto` | sim |
| 4 | Identificação do autuado | `nomeContribuinte`, `cpfCnpj`, `endereco`, `bairro`, `atividade`, `telefone` | sim (Contato/Cargo em branco: não existem no sistema) |
| 5 | Quadro OCORRÊNCIA só com a descrição do auto (ajuste 1) | `relato` ← `autoInfracao.descricao`, sem rótulos | sim |
| 6 | Exigências e dispositivo legal sem sublinhado, fonte menor (ajuste 1) | textFields sem borda inferior, fonte 9 | sim |
| 7 | Exigências = Penalidade | `exigencias` ← `autoInfracao.infracoes[].infracao.penalidade` | sim |
| 8 | Dispositivo legal | `dispositivoLegal` ← `infracao.legislacao` | sim |
| 9 | OBS. de prazo de recurso | texto fixo "20 (vinte) dias úteis" (ajuste 3) | sim |
| 10 | Autuante, data, ciência | `autuantes` ← `autoInfracao.autoridadesFiscais[].fiscal.nome`; bloco de ciência em branco | sim |

## Totais

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Emissões encontradas para o identificador | 1 auto impresso (FISS-5/2026) | 1 emissão, ligada ao auto id 343936 | 0 |
| Infrações com penalidade no auto impresso | 1 linha de exigência | — | — |
| Auto FISS-10/2026 (id 351083) | não impresso (ver observações) | descrição com 0 caracteres; 1 infração, com penalidade e legislação | — |

Consulta independente: `[AGENTE] Conferência - gestao-fiscal` (script 9393872), execução de 2026-12-14, saída por `suspender`. Rota: lista **todas** as emissões do identificador (sem `primeiro: true`) e lê o auto FISS-10 por `codigo = 10`, contando infrações, penalidades e legislações.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Identificador de emissão | `6ab3d48f5836820007720f36` |

## Execuções

- Fonte `[AGENTE] Fonte - Auto de infração` versão 1: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/125/script/9393862 , Concluído (2,2 s)
- Ajuste 3: relatório versão 4 (OBS com 20 dias fixos), Concluído (2,9 s), PDF conferido.
- Ajuste 2: fonte republicada; relatório executado de novo → Concluído (3,0 s), OCORRÊNCIA em branco e Dispositivo Legal com o nome da infração.
- Relatório `[AGENTE] Auto de infração` versão 3 (ajuste 1), Concluído (2,5 s); versão 2: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/125/relatorio/3193381 , Concluído (1,9 s), PDF de 1 página
- Conferência `[AGENTE] Conferência - gestao-fiscal` versão 1: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/125/script/9393872 , Concluído com a mensagem da conferência

## Observações para o técnico

- **Ajuste 2:** Dispositivo Legal = nome da infração (`infracao.descricao`), não mais a legislação. O texto "Descrição da Auto de Infração" é o padrão que o sistema grava quando o fiscal não escreve nada; a fonte o trata como vazio.
- **Ajuste 1:** o auto impresso com esse identificador é o FISS-5/2026, e nele a descrição gravada é "Descrição da Auto de Infração" (29 caracteres, conferido pela consulta). O print enviado com a descrição vazia é do FISS-4. Auto sem descrição → o quadro OCORRÊNCIA sai em branco.

- **O identificador informado não é do auto nº 10.** A emissão `6ab3d48f…` aponta para o auto FISS-5/2026 (criado em 23/09/2026); o relatório imprimiu esse auto, com Relato, Exigências e Dispositivo legal preenchidos. Para ver o FISS-10, adicione o termo pela aba TERMOS do auto 10 (isso gera um identificador novo) ou passe o identificador dessa emissão. O FISS-10 está com a **Descrição vazia**, então o Relato dele sai em branco até a descrição ser preenchida.
- A fonte original da Betha **grava** a numeração do documento (`numeracao.gerar` + `numeracao.armazenar`). A `[AGENTE]` não grava e usa o número do auto. Veja "Decisões" no `pedido.md`.
- Diferenças em relação ao PDF modelo: secretaria/departamento do cabeçalho viraram "Fiscalização Tributária / Serviço de Fiscalização" (texto fixo); prazo para cumprir as exigências fica em branco; Contato e Cargo em branco; sem rodapé com endereço da prefeitura.
- A exibição na tela de termos só foi conferida pela natureza (a mesma do original). Abrir o diálogo de termos de um auto e escolher o modelo é com o técnico.
