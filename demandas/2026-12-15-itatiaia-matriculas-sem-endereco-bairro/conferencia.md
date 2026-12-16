# Conferência: Itatiaia, pessoas sem endereço

**Veredito:** aprovado pelo técnico (sem números de execução registrados aqui).

- Etapa 1 (script `[AGENTE] Pessoas ativas sem endereco ou bairro`, 9394393): o técnico executou e a listagem trouxe 3 CPFs de matrículas ativas sem endereço. O arquivo do Sybase tinha 94 pessoas, incluindo quem não tem matrícula ativa.
- Etapa 2 (script `[AGENTE] Incluir endereco por CSV`, 9394526, v9, grava): executado só pelo técnico. Simulação v4 (9394507) nas 94 linhas: 94 pessoas achadas, 0 já com endereço, 94 logradouros e bairros existentes depois da primeira tentativa que falhou.
- O técnico informou "resolvido" após o teste com `limite = 1` e a execução do script.
- Nenhum CPF ou arquivo do cliente foi gravado no repositório.
