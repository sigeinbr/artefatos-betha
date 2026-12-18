-- Ticket 71535 (ITAPREVI / Previdencia de Itagual): movimentacoes pessoais migradas de anotacoes que NAO sao ano_ref = 'Historico'.
-- SO LEITURA. Base: FPG_ITAPREV_FIVE. Criterio escolhido pelo tecnico em 2026-12-17: apagar tudo e deixar so ano_ref = 'Historico'.
-- Cada linha e uma movimentacao ja migrada (m_idGerado preenchido) cuja anotacao de origem tem ano_ref diferente de Historico.
-- O id (m_idGerado) e o que o DELETE em /movimentacao-pessoal precisa. Vazio ou NULL no ano_ref tambem entra (decisao do tecnico).
SELECT mp.m_idGerado AS id, mp.chave, TRIM(ISNULL(ap.ano_ref, '')) AS ano_ref
FROM cloud_movimentacao_pessoal mp
JOIN cloud_ato a ON a.m_idGerado = mp.ato
JOIN FPG_ANOTACAO_PROCESSO ap ON CAST(ap.ano_cod AS varchar(16)) = a.chave
WHERE mp.m_idGerado IS NOT NULL
  AND UPPER(TRIM(ISNULL(ap.ano_ref, ''))) NOT LIKE 'HIST%'
ORDER BY mp.m_idGerado;

-- Conferencia de contagens (esperado em 2026-12-17: 4529 a excluir + 1611 que ficam + 1 sem anotacao ligada = 6141 migradas com id)
-- SELECT COUNT(*) FROM cloud_movimentacao_pessoal WHERE m_idGerado IS NOT NULL;
-- Movimentacao migrada sem anotacao ligada (nao entra na lista; confira a mao):
-- SELECT mp.chave, mp.m_idGerado FROM cloud_movimentacao_pessoal mp WHERE mp.m_idGerado IS NOT NULL
--   AND NOT EXISTS (SELECT 1 FROM cloud_ato a JOIN FPG_ANOTACAO_PROCESSO ap ON CAST(ap.ano_cod AS varchar(16)) = a.chave WHERE a.m_idGerado = mp.ato);
