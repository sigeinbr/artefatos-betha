# Conferência - ticket 71080 (Prefeitura de Itaguaí)

Veredito: **aprovado com ressalva** (o ajuste foi aplicado pelo técnico no Postman, não pelo script no Studio).

| Requisito | Resultado |
|---|---|
| Matrícula 34606: afastamento por rescisão com data final 31/12/2025 passa para 01/02/2023 | Simulação achou 1 afastamento (id 47964698). Técnico aplicou POST no Postman: lote `EXECUTADO`. |
| Matrícula 17055: excluir o afastamento de rescisão 47913205 | Simulação confirmou que é da 17055, decorrente RESCISAO. Excluído (DELETE), confirmado pelo técnico. |

Contagens: 76 afastamentos na 34606, 1 com RESCISAO e fim 31/12/2025.

Ressalva: o script real no Studio falhou no GET (500 de autenticação) e **não gravou** a alteração da 34606; a exclusão da 17055 passou. O POST certo precisou de 4 campos trocados (ver lição).
