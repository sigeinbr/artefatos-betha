# Instruções: Itaú CNAB 240 IPREVI, soma por pessoa e conta (ticket 71031)

- Script alterado: `Arquivo de Crédito em Banco- Itaú - CNAB 240 IPREVI` (id 9303866, Itatiaia, Folha), agora na **v6** (era a v2). Compartilhado com o usuário da cliente: a v6 já vale para ela.
- Cópia de segurança do técnico: "... IPREVI - backup" (v2, não alterada).
- O que mudou: matrículas da mesma pessoa e da mesma conta saem em um crédito só, com os valores somados. "SEU NÚMERO" leva só o número da primeira matrícula, sem contrato nem símbolos, porque o banco não aceita `/` nem `+`. Layout 050/031 do cliente mantido.
- Teste pelo técnico: gerar a competência 11/2026 com a matrícula 100594 e a 100594/1 juntas (sem seleção avançada que exclua pensionistas) e conferir um registro de 1.621,00 com "SEU NÚMERO" 100594. O agente não executou, porque o resultado é o arquivo real do banco.
- **v7:** o tipo da matrícula (APOSENTADO, PENSIONISTA...) vai no campo "Finalidade do detalhe" do Segmento A, para identificar o arquivo individual. Só texto, sem símbolos.
- ConsigFacil - Servidor - IPREVI (id 9267786): sem mudança. Na execução, o parâmetro "Formato da Matrícula" = "Matrícula Contrato" gera 100594 e 1005941.
