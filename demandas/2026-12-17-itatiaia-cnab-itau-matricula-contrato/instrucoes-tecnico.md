# Instruções: Itaú CNAB 240 IPREVI com matrícula/contrato (ticket 71031)

- Script alterado: `[AGENTE] Arquivo de Crédito em Banco- Itaú - CNAB 240 IPREVI (ajuste)` (id 9303866, Itatiaia, Folha), agora na **v3**. Era a v2.
- Cópia de segurança feita pelo técnico: "... IPREVI - backup" (não foi alterada) (volta à v2 se precisar).
- **Atenção:** esse `[AGENTE]` está compartilhado com o usuário da cliente (ela executa por ele), então a v3 já vale para ela. A v2 está na cópia "backup".
- **v5 (soma por pessoa):** matrículas da mesma pessoa e conta saem em um crédito só, com os valores somados, e "SEU NÚMERO" mostra as matrículas separadas por `+` (ex.: `100594+100594/1`). Layout 050/031 do cliente mantido.
- Mudança da v3: no campo "SEU NÚMERO" do registro de detalhe, o contrato entra quando é diferente de 0: `100594/1`. Sem contrato, sai só o número, como antes.
- Teste pelo técnico: gerar o arquivo da competência 11/2026 só com a matrícula 100594 (aposentada e pensionista) e conferir os dois registros. O agente não executou, porque o resultado é o arquivo real do banco.
- Se o banco rejeitar `/` no campo, trocar o formato para `matricula + contrato` sem barra na linha 476.
- ConsigFacil - Servidor - IPREVI (id 9267786): ainda não lido. Se tiver o parâmetro `formatoMatricula`, basta a cliente escolher `MATRICULA_BARRA_CONTRATO`.
