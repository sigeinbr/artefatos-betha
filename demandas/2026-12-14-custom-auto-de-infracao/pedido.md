---
cliente: Custom Informática (interno/teste)
entidade: CUSTOM INFORMATICA LTDA
sistema: tributos (Gestão Fiscal Cloud, id 125 no Studio)
tipo: relatorio
recebido_em: 2026-12-14
tecnico: gabriel.maia
---

# Termo "Auto de infração" no layout do auto de infração e intimação

## Pedido do cliente (texto original)

> No Gestão Fiscal, em Fiscalização > Auto de infração > aba TERMOS > "Adicionando termo do auto de infração", existe o modelo de termo "Auto de infração". Pegue esse modelo e crie um novo relatório na entidade Custom, com layout nos moldes do PDF enviado (Auto de Infração e intimação: cabeçalho, Identificação, Ocorrência com Relato, Autuação, Dispositivo legal, Autuante, ciência).
> O campo "Relato" vem do campo Descrição do auto de infração (aba DESCRIÇÃO). As exigências da seção AUTUAÇÃO vêm do campo Penalidade do cadastro da infração (tela "Cadastros de procedimento fiscal").

(Veio com três prints: diálogo de termos com o modelo "Auto de infração", aba DESCRIÇÃO do auto e o campo Penalidade do cadastro, e um PDF de auto de infração de outro órgão como modelo de layout. O PDF tem dados de terceiros e não foi copiado para cá.)

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Partir do modelo "Auto de infração" da tela de termos | origem | relatório 376404 (Betha, natureza **Auto de infração**), fonte "Script do auto de infração" 471476; copiado por COPIAR, sem editar o original |
| 2 | Aparecer na tela de termos do auto | natureza + parâmetro | natureza **Auto de infração** (vem na cópia) e parâmetro `identificadorEmissao` (Caracter), que a tela preenche |
| 3 | Cabeçalho do PDF | layout | brasão + nome da entidade + "Fiscalização Tributária / Serviço de Fiscalização" + "Auto de infração e intimação Nº: SIGLA-código/ano" |
| 4 | IDENTIFICAÇÃO | layout | nome/razão social, CNPJ/CPF, endereço, bairro, atividade (CNAE/serviço do contribuinte), telefone; Contato e Cargo em branco para preencher |
| 5 | ~~OCORRÊNCIA: local, data e hora~~ | — | retirado no ajuste de 2026-12-14 (pedido do técnico) |
| 6 | **OCORRÊNCIA = só a Descrição do auto** | coluna | `relato` = `autoInfracao.descricao`, ocupando o quadro inteiro, sem rótulos nem linhas; auto sem descrição → quadro em branco; o texto padrão "Descrição da Auto de Infração" é tratado como vazio |
| 7 | **AUTUAÇÃO: exigências = Penalidade** | coluna | `exigencias` = `infracao.penalidade` das infrações do auto (uma por linha); sem sublinhado, fonte 9 |
| 8 | Dispositivo legal = nome da infração | coluna | `dispositivoLegal` = `infracao.descricao` (o nome mostrado na aba INFRAÇÕES do auto); sem sublinhado, fonte 9 |
| 9 | OBS. prazo de recurso | texto fixo | "20 (vinte) dias úteis" fixo (ajuste 3, pedido do técnico) |
| 10 | Autuante, data e ciência | coluna | autoridades fiscais do auto + data do auto; bloco "Declaro estar ciente" em branco |

## Decisões sobre ambiguidades

- (do agente) A fonte original grava: chama `numeracao.gerar` e `numeracao.armazenar` (registra o número do documento do termo). A fonte `[AGENTE]` não faz isso e usa o número do próprio auto (sigla-código/ano). Se o técnico quiser o número de documento do termo, a parte de numeração precisa voltar, e aí a fonte passa a gravar (não é executada pelo agente).
- (do agente) Prazos "cumprir no prazo de __ dias úteis" e "__ dias úteis para recurso" não existem como número no cadastro do auto: o primeiro fica em branco (como no PDF, preenchido à mão); o segundo é fixo em 20 (vinte) dias úteis (ajuste 3).
- (do agente) Contato e Cargo do autuado não existem no Gestão Fiscal: ficam em branco.
- (do agente) Rodapé com endereço/telefone da prefeitura não foi reproduzido: as fontes do Gestão Fiscal não trazem o endereço da entidade.
- (técnico, 2026-12-14, ajuste 1) "esse campo aqui ta errado, deixe-o completamente preenchido com o que tiver na descrição do auto [...] também tire os sublinhados e diminua um pouco a fonte na parte indicada no autuação" → quadro OCORRÊNCIA só com a descrição do auto (sem Local/Data/Hora/Relato, infrações e processo); exigências e dispositivo legal sem sublinhado e em fonte 9.
- (técnico, 2026-12-14, ajuste 2) "no dispositivo legal deve trazer o nome da infração [...] e na ocorrência caso não tenha nada na descrição não traga esse texto padrão" → dispositivo legal passa a ser a descrição (nome) da infração; descrição igual ao texto padrão do sistema vira vazio.
- (técnico, 2026-12-14, ajuste 3) "deixa fixo 20 dias aqui" → OBS.: "O autuado tem o prazo de 20 (vinte) dias úteis a contar do recebimento deste Auto...", sem usar a data limite de recurso.
