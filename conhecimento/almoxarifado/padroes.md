# Padrões que funcionam: Almoxarifado

Cada padrão cita onde foi visto (`exemplos/almoxarifado/<slug>`). Estes padrões vêm dos exemplos válidos e ainda não foram testados numa demanda do agente.

## Saldo = soma das entradas menos as saídas em `movimentoAlmoxarifado`

Não existe campo de saldo pronto: os exemplos somam o movimento até a data final, por **especificação** do material (`materialEspecificacao.id`), não pelo material.

```groovy
filtro = "almoxarifado.id in (${p_almoxarifado.join(',')})"
filtro += " and dataHoraMovimento <= '${dhFinal.format('yyyy-MM-dd HH:mm:ss')}'"
saldo = [:]
percorrer (Dados.almoxarifado.v1.movimentoAlmoxarifado.busca(criterio: filtro,
        campos: "tipoMovimento, materialEspecificacao(id), quantidadeMovimento, valorTotalMovimento")) { m ->
    s = saldo[m.materialEspecificacao.id] ?: [fisico: 0, financeiro: 0]
    sinal = m.tipoMovimento == "ENTRADA" ? 1 : -1
    s.fisico += sinal * m.quantidadeMovimento
    s.financeiro += sinal * m.valorTotalMovimento
    saldo[m.materialEspecificacao.id] = s
}
```

`dhFinal = Datas.dataHora(p_datafin.ano, p_datafin.mes, p_datafin.dia, 23, 59)`: a data final vira 23:59 do dia, porque o campo é data **e hora**.

Visto em: `relatorio-de-saldo-do-estoque`, `balancete-anual-de-entrada-e-saida`.

## Só movimentos finalizados

Entradas e saídas têm situação. Os relatórios contam só as `FINALIZADA`: no critério (`situacaoEntrada = 'FINALIZADA'`) ou, quando a busca é no movimento, pulando o resto no laço com `continuar()`, como fazem os exemplos dentro de `percorrer`:

```groovy
se ((m.tipoMovimento == 'ENTRADA' && m.entradaMaterial.situacaoEntrada != 'FINALIZADA') ||
    (m.tipoMovimento == 'SAIDA'   && m.saidaMaterial.situacaoSaida   != 'FINALIZADA')) { continuar() }
```

Visto em: `demonstrativo-mensal-das-operacoes`, `balancete-anual-de-entrada-e-saida`, `relacao-de-entradas-rj`.

## Relatório de entradas por período (validado)

`demandas/2026-11-27-porto-real-entradas-almoxarifado/fonte.groovy`: busca em `entradaMaterial` com `situacaoEntrada = 'FINALIZADA'` e `dataEntrada` entre `'yyyy-MM-dd'T'00:00:00'` e `'...23:59:59'` (sem aspas no critério-texto, como em `relacao-de-entradas-rj`), R$ Entrada = `valorTotalItens` (soma dos itens, escolha do técnico), entidade e almoxarifado opcionais, grupo "Entidade - Almoxarifado" e ordenação feita na fonte (o .jrxml não tem `sortField`, porque a data vai como texto `dd/MM/yyyy`).

## Balancete por almoxarifado (validado)

`demandas/2026-11-27-porto-real-balancete-por-almoxarifado/fonte.groovy`: uma busca só em `movimentoAlmoxarifado` até a data final (`dataHoraMovimento <= 'yyyy-MM-dd 23:59:59'`), com entidade e almoxarifados opcionais. No laço, pula as notas não finalizadas com `continuar()` e soma `valorTotalMovimento` por `entidade.id/almoxarifado.id`: antes da data inicial vai para o saldo anterior (entrada soma, saída subtrai), no período vai para entradas ou saídas. Saldo atual = anterior + entradas − saídas. Conferido contra a soma das notas (`entradaMaterial`/`saidaMaterial`, `valorTotalItens`): valores iguais em todos os almoxarifados. Para comparar períodos sem hora, use `dataHoraMovimento.formatar("yyyyMMdd") < inicio`.

**Variante por organograma** (`demandas/2026-11-27-porto-real-balancete-por-organograma/`): a mesma fonte, com a chave `entidade.id/organograma.id`, o filtro opcional `organograma.id in (...)` e a linha "número - descrição" (sem organograma → "Sem organograma", no fim). A fonte foi criada por COPIAR da fonte do balancete por almoxarifado e o layout por troca do campo `almoxarifado` → `organograma` no .jrxml. Totais iguais aos do balancete por almoxarifado.

O modelo "Balancete por Código Contábil" (`exemplos/almoxarifado/balancete-por-codigo-contabil/`) faz o mesmo por conta contábil, mas classifica a conta pela descrição da classe do material (expressões regulares) e não filtra a situação.

## Parâmetros comuns

- `p_almoxarifado`: lista múltipla, quase sempre obrigatória (`parametros.p_almoxarifado.selecionados.valor`, usada com `in (...)`).
- `p_grupo`, `p_classe`, `p_material`: filtros opcionais por `material.grupo.id`, `material.classe.id`, `material.id`.
- Organograma: um parâmetro de configuração de organograma restringe a lista, e o filtro efetivo é `organograma.id`.
- "Exibir saldo zero" (SIM/NÃO) e "Agrupar por organograma" (SIM/NÃO) como listas estáticas.

Visto em: `relatorio-de-saldo-do-estoque`.

## Datas no critério: `dataHoraMovimento` entre aspas

Neste campo (data e hora), os exemplos passam a data **formatada e entre aspas**: `'yyyy-MM-dd HH:mm:ss'`. Isso é diferente da lição `conhecimento/_geral/licoes/2026-11-26-data-sem-aspas-no-criterio-texto.md`, que vale quando se interpola um parâmetro de data direto (`$dataIni`). Na dúvida, siga o exemplo do mesmo campo.

## Empenho vem do sistema Contratos

O Almoxarifado não tem o empenho na entrada. As notas de entrada RJ/PMPR buscam em `Dados.contratos.v1.empenhos` e casam pela solicitação de fornecimento (`numero` e `ano`) da entrada.

Visto em: `nota-de-entrada-rj`, `nota-de-entrada-pmpr`.

## Scripts que gravam (não executar no cliente)

14 dos 19 scripts gravam, segundo `ferramentas/classificar.py`: entre eles os de migração (`script-migracao-delete`, `script-migracao-put`), os de envio à Transparência e ao Portal do Gestor, o `custom-finalizador-de-saida` e o `custom-verifica-saldo-negativo-e-ajusta`. Use-os só como referência de código.
