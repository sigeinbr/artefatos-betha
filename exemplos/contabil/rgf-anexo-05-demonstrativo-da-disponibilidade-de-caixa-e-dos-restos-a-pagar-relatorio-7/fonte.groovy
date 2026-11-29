// importando um componente
utilitarios = importar "utilitarios_contabil_cloud";

camposDinamicos = [ 
  //EXECUTIVO
  recursosNaoVinculadosImpostos_a: Esquema.numero,
  recursosNaoVinculadosImpostos_b: Esquema.numero,
  recursosNaoVinculadosImpostos_c: Esquema.numero,
  recursosNaoVinculadosImpostos_d: Esquema.numero,
  recursosNaoVinculadosImpostos_e: Esquema.numero,
  recursosNaoVinculadosImpostos_g: Esquema.numero,
  recursosNaoVinculadosImpostos_h: Esquema.numero,
  recursosNaoVinculadosImpostos_i: Esquema.numero,
  outrosRecursosNaoVinculados_a: Esquema.numero,
  outrosRecursosNaoVinculados_b: Esquema.numero,
  outrosRecursosNaoVinculados_c: Esquema.numero,
  outrosRecursosNaoVinculados_d: Esquema.numero,
  outrosRecursosNaoVinculados_e: Esquema.numero,
  outrosRecursosNaoVinculados_g: Esquema.numero,
  outrosRecursosNaoVinculados_h: Esquema.numero,
  outrosRecursosNaoVinculados_i: Esquema.numero,
  outrasVinculacoes_a: Esquema.numero,
  outrasVinculacoes_b: Esquema.numero,
  outrasVinculacoes_c: Esquema.numero,
  outrasVinculacoes_d: Esquema.numero,
  outrasVinculacoes_e: Esquema.numero,
  outrasVinculacoes_g: Esquema.numero,
  outrasVinculacoes_h: Esquema.numero,
  outrasVinculacoes_i: Esquema.numero,
  totalRecursosVinculadosRpps_a: Esquema.numero,
  totalRecursosVinculadosRpps_b: Esquema.numero,
  totalRecursosVinculadosRpps_c: Esquema.numero,
  totalRecursosVinculadosRpps_d: Esquema.numero,
  totalRecursosVinculadosRpps_e: Esquema.numero,
  totalRecursosVinculadosRpps_g: Esquema.numero,
  totalRecursosVinculadosRpps_h: Esquema.numero,
  totalRecursosVinculadosRpps_i: Esquema.numero,
  recursosVinculadosRppsTaxaAdministracao_a: Esquema.numero,
  recursosVinculadosRppsTaxaAdministracao_b: Esquema.numero,
  recursosVinculadosRppsTaxaAdministracao_c: Esquema.numero,
  recursosVinculadosRppsTaxaAdministracao_d: Esquema.numero,
  recursosVinculadosRppsTaxaAdministracao_e: Esquema.numero,
  recursosVinculadosRppsTaxaAdministracao_g: Esquema.numero,
  recursosVinculadosRppsTaxaAdministracao_h: Esquema.numero,
  recursosVinculadosRppsTaxaAdministracao_i: Esquema.numero,
  recursosVinculadosRppsFundoReparticao_a: Esquema.numero,
  recursosVinculadosRppsFundoReparticao_b: Esquema.numero,
  recursosVinculadosRppsFundoReparticao_c: Esquema.numero,
  recursosVinculadosRppsFundoReparticao_d: Esquema.numero,
  recursosVinculadosRppsFundoReparticao_e: Esquema.numero,
  recursosVinculadosRppsFundoReparticao_g: Esquema.numero,
  recursosVinculadosRppsFundoReparticao_h: Esquema.numero,
  recursosVinculadosRppsFundoReparticao_i: Esquema.numero,
  recursosVinculadosRppsFundoCapitalizacao2_a: Esquema.numero,
  recursosVinculadosRppsFundoCapitalizacao2_b: Esquema.numero,
  recursosVinculadosRppsFundoCapitalizacao2_c: Esquema.numero,
  recursosVinculadosRppsFundoCapitalizacao2_d: Esquema.numero,
  recursosVinculadosRppsFundoCapitalizacao2_e: Esquema.numero,
  recursosVinculadosRppsFundoCapitalizacao2_g: Esquema.numero,
  recursosVinculadosRppsFundoCapitalizacao2_h: Esquema.numero,
  recursosVinculadosRppsFundoCapitalizacao2_i: Esquema.numero,
  recursosVinculadosFundosExcetoEduSauAssPrev_a: Esquema.numero,
  recursosVinculadosFundosExcetoEduSauAssPrev_b: Esquema.numero,
  recursosVinculadosFundosExcetoEduSauAssPrev_c: Esquema.numero,
  recursosVinculadosFundosExcetoEduSauAssPrev_d: Esquema.numero,
  recursosVinculadosFundosExcetoEduSauAssPrev_e: Esquema.numero,
  recursosVinculadosFundosExcetoEduSauAssPrev_g: Esquema.numero,
  recursosVinculadosFundosExcetoEduSauAssPrev_h: Esquema.numero,
  recursosVinculadosFundosExcetoEduSauAssPrev_i: Esquema.numero,
  outrasVinculacoesLegais_a: Esquema.numero,
  outrasVinculacoesLegais_b: Esquema.numero,
  outrasVinculacoesLegais_c: Esquema.numero,
  outrasVinculacoesLegais_d: Esquema.numero,
  outrasVinculacoesLegais_e: Esquema.numero,
  outrasVinculacoesLegais_g: Esquema.numero,
  outrasVinculacoesLegais_h: Esquema.numero,
  outrasVinculacoesLegais_i: Esquema.numero,
  demaisVinculacoesLegais_a: Esquema.numero,
  demaisVinculacoesLegais_b: Esquema.numero,
  demaisVinculacoesLegais_c: Esquema.numero,
  demaisVinculacoesLegais_d: Esquema.numero,
  demaisVinculacoesLegais_e: Esquema.numero,
  demaisVinculacoesLegais_g: Esquema.numero,
  demaisVinculacoesLegais_h: Esquema.numero,
  demaisVinculacoesLegais_i: Esquema.numero,
  outrasVinculacoesDecorrentesTransf_a: Esquema.numero,
  outrasVinculacoesDecorrentesTransf_b: Esquema.numero,
  outrasVinculacoesDecorrentesTransf_c: Esquema.numero,
  outrasVinculacoesDecorrentesTransf_d: Esquema.numero,
  outrasVinculacoesDecorrentesTransf_e: Esquema.numero,
  outrasVinculacoesDecorrentesTransf_g: Esquema.numero,
  outrasVinculacoesDecorrentesTransf_h: Esquema.numero,
  outrasVinculacoesDecorrentesTransf_i: Esquema.numero,
  transfConveniosInstrumentosCongeneresExcetoEduSauAss_a: Esquema.numero,
  transfConveniosInstrumentosCongeneresExcetoEduSauAss_b: Esquema.numero,
  transfConveniosInstrumentosCongeneresExcetoEduSauAss_c: Esquema.numero,
  transfConveniosInstrumentosCongeneresExcetoEduSauAss_d: Esquema.numero,
  transfConveniosInstrumentosCongeneresExcetoEduSauAss_e: Esquema.numero,
  transfConveniosInstrumentosCongeneresExcetoEduSauAss_g: Esquema.numero,
  transfConveniosInstrumentosCongeneresExcetoEduSauAss_h: Esquema.numero,
  transfConveniosInstrumentosCongeneresExcetoEduSauAss_i: Esquema.numero,
  demaisVinculacoesDecorrentesTransferencia_a: Esquema.numero,
  demaisVinculacoesDecorrentesTransferencia_b: Esquema.numero,
  demaisVinculacoesDecorrentesTransferencia_c: Esquema.numero,
  demaisVinculacoesDecorrentesTransferencia_d: Esquema.numero,
  demaisVinculacoesDecorrentesTransferencia_e: Esquema.numero,
  demaisVinculacoesDecorrentesTransferencia_g: Esquema.numero,
  demaisVinculacoesDecorrentesTransferencia_h: Esquema.numero,
  demaisVinculacoesDecorrentesTransferencia_i: Esquema.numero,
  recursosVinculadosPrevidenciaSocialExcetoRPPS_a: Esquema.numero,
  recursosVinculadosPrevidenciaSocialExcetoRPPS_b: Esquema.numero,
  recursosVinculadosPrevidenciaSocialExcetoRPPS_c: Esquema.numero,
  recursosVinculadosPrevidenciaSocialExcetoRPPS_d: Esquema.numero,
  recursosVinculadosPrevidenciaSocialExcetoRPPS_e: Esquema.numero,
  recursosVinculadosPrevidenciaSocialExcetoRPPS_g: Esquema.numero,
  recursosVinculadosPrevidenciaSocialExcetoRPPS_h: Esquema.numero,
  recursosVinculadosPrevidenciaSocialExcetoRPPS_i: Esquema.numero,
  transFundoRecursosSus_a: Esquema.numero,
  transFundoRecursosSus_b: Esquema.numero,
  transFundoRecursosSus_c: Esquema.numero,
  transFundoRecursosSus_d: Esquema.numero,
  transFundoRecursosSus_e: Esquema.numero,
  transFundoRecursosSus_g: Esquema.numero,
  transFundoRecursosSus_h: Esquema.numero,
  transFundoRecursosSus_i: Esquema.numero,
  recursosVinculadosEducacao_a: Esquema.numero,
  recursosVinculadosEducacao_b: Esquema.numero,
  recursosVinculadosEducacao_c: Esquema.numero,
  recursosVinculadosEducacao_d: Esquema.numero,
  recursosVinculadosEducacao_e: Esquema.numero,
  recursosVinculadosEducacao_g: Esquema.numero,
  recursosVinculadosEducacao_h: Esquema.numero,
  recursosVinculadosEducacao_i: Esquema.numero,
  recursosVinculadosSaude_a: Esquema.numero,
  recursosVinculadosSaude_b: Esquema.numero,
  recursosVinculadosSaude_c: Esquema.numero,
  recursosVinculadosSaude_d: Esquema.numero,
  recursosVinculadosSaude_e: Esquema.numero,
  recursosVinculadosSaude_g: Esquema.numero,
  recursosVinculadosSaude_h: Esquema.numero,
  recursosVinculadosSaude_i: Esquema.numero,
  transferenciaFundeb_a: Esquema.numero,
  outrosRecursosEducacao_a: Esquema.numero,
  outrosRecursosSaude_a: Esquema.numero,
  destinadosAssistenciaSocial_a: Esquema.numero,
  operacoesCreditoExcetoSaude_a: Esquema.numero,
  alienacaoBensAtivos_a: Esquema.numero,
  recursosExtraorcamentarios_a: Esquema.numero,
  outrosRecursosVinculados_a: Esquema.numero,
  recursosOrdinarios_a: Esquema.numero,
  transferenciaFundeb_b: Esquema.numero,
  outrosRecursosEducacao_b: Esquema.numero,
  outrosRecursosSaude_b: Esquema.numero,
  destinadosAssistenciaSocial_b: Esquema.numero,
  operacoesCreditoExcetoSaude_b: Esquema.numero,
  alienacaoBensAtivos_b: Esquema.numero,
  recursosExtraorcamentarios_b: Esquema.numero,
  outrosRecursosVinculados_b: Esquema.numero,
  recursosOrdinarios_b: Esquema.numero,
  transferenciaFundeb_c: Esquema.numero,
  outrosRecursosEducacao_c: Esquema.numero,
  outrosRecursosSaude_c: Esquema.numero,
  destinadosAssistenciaSocial_c: Esquema.numero,
  operacoesCreditoExcetoSaude_c: Esquema.numero,
  alienacaoBensAtivos_c: Esquema.numero,
  recursosExtraorcamentarios_c: Esquema.numero,
  outrosRecursosVinculados_c: Esquema.numero,
  recursosOrdinarios_c: Esquema.numero,
  transferenciaFundeb_d: Esquema.numero,
  outrosRecursosEducacao_d: Esquema.numero,
  outrosRecursosSaude_d: Esquema.numero,
  destinadosAssistenciaSocial_d: Esquema.numero,
  operacoesCreditoExcetoSaude_d: Esquema.numero,
  alienacaoBensAtivos_d: Esquema.numero,
  recursosExtraorcamentarios_d: Esquema.numero,
  outrosRecursosVinculados_d: Esquema.numero,
  recursosOrdinarios_d: Esquema.numero,
  transferenciaFundeb_e: Esquema.numero,
  outrosRecursosEducacao_e: Esquema.numero,
  outrosRecursosSaude_e: Esquema.numero,
  destinadosAssistenciaSocial_e: Esquema.numero,
  operacoesCreditoExcetoSaude_e: Esquema.numero,
  alienacaoBensAtivos_e: Esquema.numero,
  recursosExtraorcamentarios_e: Esquema.numero,
  outrosRecursosVinculados_e: Esquema.numero,
  recursosOrdinarios_e: Esquema.numero,
  transferenciaFundeb_g: Esquema.numero,
  outrosRecursosEducacao_g: Esquema.numero,
  outrosRecursosSaude_g: Esquema.numero,
  destinadosAssistenciaSocial_g: Esquema.numero,
  operacoesCreditoExcetoSaude_g: Esquema.numero,
  alienacaoBensAtivos_g: Esquema.numero,
  recursosExtraorcamentarios_g: Esquema.numero,
  outrosRecursosVinculados_g: Esquema.numero,
  recursosOrdinarios_g: Esquema.numero,
  transferenciaFundeb_h: Esquema.numero,
  outrosRecursosEducacao_h: Esquema.numero,
  outrosRecursosSaude_h: Esquema.numero,
  destinadosAssistenciaSocial_h: Esquema.numero,
  operacoesCreditoExcetoSaude_h: Esquema.numero,
  alienacaoBensAtivos_h: Esquema.numero,
  recursosExtraorcamentarios_h: Esquema.numero,
  outrosRecursosVinculados_h: Esquema.numero,
  recursosOrdinarios_h: Esquema.numero,
  transferenciaFundeb_i: Esquema.numero,
  outrosRecursosEducacao_i: Esquema.numero,
  outrosRecursosSaude_i: Esquema.numero,
  destinadosAssistenciaSocial_i: Esquema.numero,
  operacoesCreditoExcetoSaude_i: Esquema.numero,
  alienacaoBensAtivos_i: Esquema.numero,
  recursosExtraorcamentarios_i: Esquema.numero,
  outrosRecursosVinculados_i: Esquema.numero,
  recursosOrdinarios_i: Esquema.numero,
  totalRecursosVinculados_i: Esquema.numero,
  totalRecursosVinculados_a: Esquema.numero,
  totalRecursosVinculados_b: Esquema.numero,
  totalRecursosVinculados_c: Esquema.numero,
  totalRecursosVinculados_d: Esquema.numero,
  totalRecursosVinculados_e: Esquema.numero,
  totalRecursosVinculados_g: Esquema.numero,
  totalRecursosVinculados_h: Esquema.numero,
  totalGeral_a: Esquema.numero,
  totalGeral_b: Esquema.numero,
  totalGeral_c: Esquema.numero,
  totalGeral_d: Esquema.numero,
  totalGeral_e: Esquema.numero,
  totalGeral_f: Esquema.numero,
  totalGeral_g: Esquema.numero,
  totalGeral_h: Esquema.numero,
  totalGeral_i: Esquema.numero,
  // LEGISLATIVO
  leg_outrosRecursosVinculados_a: Esquema.numero,
  leg_outrosRecursosVinculados_b: Esquema.numero,
  leg_outrosRecursosVinculados_c: Esquema.numero,
  leg_outrosRecursosVinculados_d: Esquema.numero,
  leg_outrosRecursosVinculados_e: Esquema.numero,
  leg_outrosRecursosVinculados_f: Esquema.numero,
  leg_outrosRecursosVinculados_g: Esquema.numero,
  leg_outrosRecursosVinculados_h: Esquema.numero,
  leg_recursosVinculadosFundos_a: Esquema.numero,
  leg_recursosVinculadosFundos_b: Esquema.numero,
  leg_recursosVinculadosFundos_c: Esquema.numero,
  leg_recursosVinculadosFundos_d: Esquema.numero,
  leg_recursosVinculadosFundos_e: Esquema.numero,
  leg_recursosVinculadosFundos_f: Esquema.numero,
  leg_recursosVinculadosFundos_g: Esquema.numero,
  leg_recursosVinculadosFundos_h: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosPrecatorios_a: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosPrecatorios_b: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosPrecatorios_c: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosPrecatorios_d: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosPrecatorios_e: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosPrecatorios_f: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosPrecatorios_g: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosPrecatorios_h: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_a: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_b: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_c: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_d: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_e: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_f: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_g: Esquema.numero,
  leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_h: Esquema.numero,
  leg_outrosRecursosExtraorcamentarios_a: Esquema.numero,
  leg_outrosRecursosExtraorcamentarios_b: Esquema.numero,
  leg_outrosRecursosExtraorcamentarios_c: Esquema.numero,
  leg_outrosRecursosExtraorcamentarios_d: Esquema.numero,
  leg_outrosRecursosExtraorcamentarios_e: Esquema.numero,
  leg_outrosRecursosExtraorcamentarios_f: Esquema.numero,
  leg_outrosRecursosExtraorcamentarios_g: Esquema.numero,
  leg_outrosRecursosExtraorcamentarios_h: Esquema.numero,
  leg_recursosVinculadosPrevidenciaSocial_a: Esquema.numero,
  leg_recursosVinculadosPrevidenciaSocial_b: Esquema.numero,
  leg_recursosVinculadosPrevidenciaSocial_c: Esquema.numero,
  leg_recursosVinculadosPrevidenciaSocial_d: Esquema.numero,
  leg_recursosVinculadosPrevidenciaSocial_e: Esquema.numero,
  leg_recursosVinculadosPrevidenciaSocial_f: Esquema.numero,
  leg_recursosVinculadosPrevidenciaSocial_g: Esquema.numero,
  leg_recursosVinculadosPrevidenciaSocial_h: Esquema.numero,
  leg_operacoesDeCredito_a: Esquema.numero,
  leg_alienacaoBensAtivos_a: Esquema.numero,
  leg_outrosRecursosVinculados_a: Esquema.numero,
  leg_recursosOrdinarios_a: Esquema.numero,
  leg_operacoesDeCredito_b: Esquema.numero,
  leg_alienacaoBensAtivos_b: Esquema.numero,
  leg_outrosRecursosVinculados_b: Esquema.numero,
  leg_recursosOrdinarios_b: Esquema.numero,
  leg_operacoesDeCredito_c: Esquema.numero,
  leg_alienacaoBensAtivos_c: Esquema.numero,
  leg_outrosRecursosVinculados_c: Esquema.numero,
  leg_recursosOrdinarios_c: Esquema.numero,
  leg_operacoesDeCredito_d: Esquema.numero,
  leg_alienacaoBensAtivos_d: Esquema.numero,
  leg_outrosRecursosVinculados_d: Esquema.numero,
  leg_recursosOrdinarios_d: Esquema.numero,
  leg_operacoesDeCredito_e: Esquema.numero,
  leg_alienacaoBensAtivos_e: Esquema.numero,
  leg_outrosRecursosVinculados_e: Esquema.numero,
  leg_recursosOrdinarios_e: Esquema.numero,
  leg_operacoesDeCredito_f: Esquema.numero,
  leg_alienacaoBensAtivos_f: Esquema.numero,
  leg_outrosRecursosVinculados_f: Esquema.numero,
  leg_recursosOrdinarios_f: Esquema.numero,
  leg_operacoesDeCredito_g: Esquema.numero,
  leg_alienacaoBensAtivos_g: Esquema.numero,
  leg_outrosRecursosVinculados_g: Esquema.numero,
  leg_recursosOrdinarios_g: Esquema.numero,
  leg_operacoesDeCredito_h: Esquema.numero,
  leg_alienacaoBensAtivos_h: Esquema.numero,
  leg_outrosRecursosVinculados_h: Esquema.numero,
  leg_recursosOrdinarios_h: Esquema.numero,
  leg_totalRecursosVinculados_a: Esquema.numero,
  leg_totalRecursosVinculados_b: Esquema.numero,
  leg_totalRecursosVinculados_c: Esquema.numero,
  leg_totalRecursosVinculados_d: Esquema.numero,
  leg_totalRecursosVinculados_e: Esquema.numero,
  leg_totalRecursosVinculados_f: Esquema.numero,
  leg_totalRecursosVinculados_g: Esquema.numero,
  leg_totalRecursosVinculados_h: Esquema.numero,
  leg_totalGeral_a: Esquema.numero,
  leg_totalGeral_b: Esquema.numero,
  leg_totalGeral_c: Esquema.numero,
  leg_totalGeral_d: Esquema.numero,
  leg_totalGeral_e: Esquema.numero,
  leg_totalGeral_f: Esquema.numero,
  leg_totalGeral_g: Esquema.numero,
  leg_totalGeral_h: Esquema.numero,
  // CONSORCIO
  con_recursosExtraorcamentarios_a: Esquema.numero,
  con_recursosExtraorcamentarios_b: Esquema.numero,
  con_recursosExtraorcamentarios_c: Esquema.numero,
  con_recursosExtraorcamentarios_d: Esquema.numero,
  con_recursosExtraorcamentarios_e: Esquema.numero,
  con_recursosExtraorcamentarios_f: Esquema.numero,
  con_recursosExtraorcamentarios_g: Esquema.numero,
  con_recursosExtraorcamentarios_h: Esquema.numero,
  con_outrasVinculacoesLegais_a: Esquema.numero,
  con_outrasVinculacoesLegais_b: Esquema.numero,
  con_outrasVinculacoesLegais_c: Esquema.numero,
  con_outrasVinculacoesLegais_d: Esquema.numero,
  con_outrasVinculacoesLegais_e: Esquema.numero,
  con_outrasVinculacoesLegais_f: Esquema.numero,
  con_outrasVinculacoesLegais_g: Esquema.numero,
  con_outrasVinculacoesLegais_h: Esquema.numero,
  con_recursosVinculadosFundosExcetoEduSauAssPrev_a: Esquema.numero,
  con_recursosVinculadosFundosExcetoEduSauAssPrev_b: Esquema.numero,
  con_recursosVinculadosFundosExcetoEduSauAssPrev_c: Esquema.numero,
  con_recursosVinculadosFundosExcetoEduSauAssPrev_d: Esquema.numero,
  con_recursosVinculadosFundosExcetoEduSauAssPrev_e: Esquema.numero,
  con_recursosVinculadosFundosExcetoEduSauAssPrev_f: Esquema.numero,
  con_recursosVinculadosFundosExcetoEduSauAssPrev_g: Esquema.numero,
  con_recursosVinculadosFundosExcetoEduSauAssPrev_h: Esquema.numero,
  con_demaisVinculacoesLegais_a: Esquema.numero,
  con_demaisVinculacoesLegais_b: Esquema.numero,
  con_demaisVinculacoesLegais_c: Esquema.numero,
  con_demaisVinculacoesLegais_d: Esquema.numero,
  con_demaisVinculacoesLegais_e: Esquema.numero,
  con_demaisVinculacoesLegais_f: Esquema.numero,
  con_demaisVinculacoesLegais_g: Esquema.numero,
  con_demaisVinculacoesLegais_h: Esquema.numero,
  con_outrasVinculacoesDecorrentesTransferencias_a: Esquema.numero,
  con_outrasVinculacoesDecorrentesTransferencias_b: Esquema.numero,
  con_outrasVinculacoesDecorrentesTransferencias_c: Esquema.numero,
  con_outrasVinculacoesDecorrentesTransferencias_d: Esquema.numero,
  con_outrasVinculacoesDecorrentesTransferencias_e: Esquema.numero,
  con_outrasVinculacoesDecorrentesTransferencias_f: Esquema.numero,
  con_outrasVinculacoesDecorrentesTransferencias_g: Esquema.numero,
  con_outrasVinculacoesDecorrentesTransferencias_h: Esquema.numero,
  con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_a: Esquema.numero,
  con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_b: Esquema.numero,
  con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_c: Esquema.numero,
  con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_d: Esquema.numero,
  con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_e: Esquema.numero,
  con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_f: Esquema.numero,
  con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_g: Esquema.numero,
  con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_h: Esquema.numero,
  con_demaisVinculacoesDecorrentesTransferencias_a: Esquema.numero,
  con_demaisVinculacoesDecorrentesTransferencias_b: Esquema.numero,
  con_demaisVinculacoesDecorrentesTransferencias_c: Esquema.numero,
  con_demaisVinculacoesDecorrentesTransferencias_d: Esquema.numero,
  con_demaisVinculacoesDecorrentesTransferencias_e: Esquema.numero,
  con_demaisVinculacoesDecorrentesTransferencias_f: Esquema.numero,
  con_demaisVinculacoesDecorrentesTransferencias_g: Esquema.numero,
  con_demaisVinculacoesDecorrentesTransferencias_h: Esquema.numero,
  con_transferenciaFundoRecursosSus_a: Esquema.numero,
  con_transferenciaFundoRecursosSus_b: Esquema.numero,
  con_transferenciaFundoRecursosSus_c: Esquema.numero,
  con_transferenciaFundoRecursosSus_d: Esquema.numero,
  con_transferenciaFundoRecursosSus_e: Esquema.numero,
  con_transferenciaFundoRecursosSus_f: Esquema.numero,
  con_transferenciaFundoRecursosSus_g: Esquema.numero,
  con_transferenciaFundoRecursosSus_h: Esquema.numero,
  con_recursosVinculadosEducacao_a: Esquema.numero,
  con_recursosVinculadosEducacao_b: Esquema.numero,
  con_recursosVinculadosEducacao_c: Esquema.numero,
  con_recursosVinculadosEducacao_d: Esquema.numero,
  con_recursosVinculadosEducacao_e: Esquema.numero,
  con_recursosVinculadosEducacao_f: Esquema.numero,
  con_recursosVinculadosEducacao_g: Esquema.numero,
  con_recursosVinculadosEducacao_h: Esquema.numero,
  con_recursosVinculadosSaude_a: Esquema.numero,
  con_recursosVinculadosSaude_b: Esquema.numero,
  con_recursosVinculadosSaude_c: Esquema.numero,
  con_recursosVinculadosSaude_d: Esquema.numero,
  con_recursosVinculadosSaude_e: Esquema.numero,
  con_recursosVinculadosSaude_f: Esquema.numero,
  con_recursosVinculadosSaude_g: Esquema.numero,
  con_recursosVinculadosSaude_h: Esquema.numero,
  con_transferenciaFundeb_a: Esquema.numero,
  con_outrosRecursosEducacao_a: Esquema.numero,
  con_outrosRecursosSaude_a: Esquema.numero,
  con_destinadosAssistenciaSocial_a: Esquema.numero,
  con_operacoesCreditoExcetoSaude_a: Esquema.numero,
  con_alienacaoBensAtivos_a: Esquema.numero,
  con_outrosRecursosVinculados_a: Esquema.numero,
  con_recursosOrdinarios_a: Esquema.numero,
  con_recursosPropriosConsorcio_a: Esquema.numero,  
  con_transferenciaFundeb_b: Esquema.numero,
  con_outrosRecursosEducacao_b: Esquema.numero,
  con_outrosRecursosSaude_b: Esquema.numero,
  con_destinadosAssistenciaSocial_b: Esquema.numero,
  con_operacoesCreditoExcetoSaude_b: Esquema.numero,
  con_alienacaoBensAtivos_b: Esquema.numero,
  con_outrosRecursosVinculados_b: Esquema.numero,
  con_recursosOrdinarios_b: Esquema.numero,
  con_recursosPropriosConsorcio_b: Esquema.numero, 
  con_transferenciaFundeb_c: Esquema.numero,
  con_outrosRecursosEducacao_c: Esquema.numero,
  con_outrosRecursosSaude_c: Esquema.numero,
  con_destinadosAssistenciaSocial_c: Esquema.numero,
  con_operacoesCreditoExcetoSaude_c: Esquema.numero,
  con_alienacaoBensAtivos_c: Esquema.numero,
  con_outrosRecursosVinculados_c: Esquema.numero,
  con_recursosOrdinarios_c: Esquema.numero,
  con_recursosPropriosConsorcio_c: Esquema.numero, 
  con_transferenciaFundeb_d: Esquema.numero,
  con_outrosRecursosEducacao_d: Esquema.numero,
  con_outrosRecursosSaude_d: Esquema.numero,
  con_destinadosAssistenciaSocial_d: Esquema.numero,
  con_operacoesCreditoExcetoSaude_d: Esquema.numero,
  con_alienacaoBensAtivos_d: Esquema.numero,
  con_outrosRecursosVinculados_d: Esquema.numero,
  con_recursosOrdinarios_d: Esquema.numero,
  con_recursosPropriosConsorcio_d: Esquema.numero, 
  con_transferenciaFundeb_e: Esquema.numero,
  con_outrosRecursosEducacao_e: Esquema.numero,
  con_outrosRecursosSaude_e: Esquema.numero,
  con_destinadosAssistenciaSocial_e: Esquema.numero,
  con_operacoesCreditoExcetoSaude_e: Esquema.numero,
  con_alienacaoBensAtivos_e: Esquema.numero,
  con_outrosRecursosVinculados_e: Esquema.numero,
  con_recursosOrdinarios_e: Esquema.numero,
  con_recursosPropriosConsorcio_e: Esquema.numero, 
  con_transferenciaFundeb_f: Esquema.numero,
  con_outrosRecursosEducacao_f: Esquema.numero,
  con_outrosRecursosSaude_f: Esquema.numero,
  con_destinadosAssistenciaSocial_f: Esquema.numero,
  con_operacoesCreditoExcetoSaude_f: Esquema.numero,
  con_alienacaoBensAtivos_f: Esquema.numero,
  con_outrosRecursosVinculados_f: Esquema.numero,
  con_recursosOrdinarios_f: Esquema.numero,
  con_recursosPropriosConsorcio_f: Esquema.numero,
  con_transferenciaFundeb_g: Esquema.numero,
  con_outrosRecursosEducacao_g: Esquema.numero,
  con_outrosRecursosSaude_g: Esquema.numero,
  con_destinadosAssistenciaSocial_g: Esquema.numero,
  con_operacoesCreditoExcetoSaude_g: Esquema.numero,
  con_alienacaoBensAtivos_g: Esquema.numero,
  con_outrosRecursosVinculados_g: Esquema.numero,
  con_recursosOrdinarios_g: Esquema.numero,
  con_recursosPropriosConsorcio_g: Esquema.numero, 
  con_transferenciaFundeb_h: Esquema.numero,
  con_outrosRecursosEducacao_h: Esquema.numero,
  con_outrosRecursosSaude_h: Esquema.numero,
  con_destinadosAssistenciaSocial_h: Esquema.numero,
  con_operacoesCreditoExcetoSaude_h: Esquema.numero,
  con_alienacaoBensAtivos_h: Esquema.numero,
  con_outrosRecursosVinculados_h: Esquema.numero,
  con_recursosOrdinarios_h: Esquema.numero,
  con_recursosPropriosConsorcio_h: Esquema.numero,
  con_totalRecursosVinculados_a: Esquema.numero,
  con_totalRecursosVinculados_b: Esquema.numero,
  con_totalRecursosVinculados_c: Esquema.numero,
  con_totalRecursosVinculados_d: Esquema.numero,
  con_totalRecursosVinculados_e: Esquema.numero,
  con_totalRecursosVinculados_f: Esquema.numero, 
  con_totalRecursosVinculados_g: Esquema.numero,
  con_totalRecursosVinculados_h: Esquema.numero,
  con_totalGeral_a: Esquema.numero,
  con_totalGeral_b: Esquema.numero,
  con_totalGeral_c: Esquema.numero,
  con_totalGeral_d: Esquema.numero,
  con_totalGeral_e: Esquema.numero,
  con_totalGeral_f: Esquema.numero,
  con_totalGeral_g: Esquema.numero,
  con_totalGeral_h: Esquema.numero,
  //Paraná
  transferenciasVoluntarias_a: Esquema.numero,
  transferenciasVoluntarias_b: Esquema.numero,
  transferenciasVoluntarias_c: Esquema.numero,
  transferenciasVoluntarias_d: Esquema.numero,
  transferenciasVoluntarias_e: Esquema.numero,
  transferenciasVoluntarias_g: Esquema.numero,
  transferenciasVoluntarias_h: Esquema.numero,
  transferenciasVoluntarias_i: Esquema.numero,
  contratosRateio_a: Esquema.numero,
  contratosRateio_b: Esquema.numero,
  contratosRateio_c: Esquema.numero,
  contratosRateio_d: Esquema.numero,
  contratosRateio_e: Esquema.numero,
  contratosRateio_g: Esquema.numero,
  contratosRateio_h: Esquema.numero,
  contratosRateio_i: Esquema.numero,
  transferenciasProgramas_a: Esquema.numero,
  transferenciasProgramas_b: Esquema.numero,
  transferenciasProgramas_c: Esquema.numero,
  transferenciasProgramas_d: Esquema.numero,
  transferenciasProgramas_e: Esquema.numero,
  transferenciasProgramas_g: Esquema.numero,
  transferenciasProgramas_h: Esquema.numero,
  transferenciasProgramas_i: Esquema.numero,
  antecipacaoReceitaOrc_a: Esquema.numero,
  antecipacaoReceitaOrc_b: Esquema.numero,
  antecipacaoReceitaOrc_c: Esquema.numero,
  antecipacaoReceitaOrc_d: Esquema.numero,
  antecipacaoReceitaOrc_e: Esquema.numero,
  antecipacaoReceitaOrc_g: Esquema.numero,
  antecipacaoReceitaOrc_h: Esquema.numero,
  antecipacaoReceitaOrc_i: Esquema.numero,
  emendasIndividuais_a: Esquema.numero,
  emendasIndividuais_b: Esquema.numero,
  emendasIndividuais_c: Esquema.numero,
  emendasIndividuais_d: Esquema.numero,
  emendasIndividuais_e: Esquema.numero,
  emendasIndividuais_g: Esquema.numero,
  emendasIndividuais_h: Esquema.numero,
  emendasIndividuais_i: Esquema.numero,
  apoioMunicipios_a: Esquema.numero,
  apoioMunicipios_b: Esquema.numero,
  apoioMunicipios_c: Esquema.numero,
  apoioMunicipios_d: Esquema.numero,
  apoioMunicipios_e: Esquema.numero,
  apoioMunicipios_g: Esquema.numero,
  apoioMunicipios_h: Esquema.numero,
  apoioMunicipios_i: Esquema.numero,
  cessaoOnerosa_a: Esquema.numero,
  cessaoOnerosa_b: Esquema.numero,
  cessaoOnerosa_c: Esquema.numero,
  cessaoOnerosa_d: Esquema.numero,
  cessaoOnerosa_e: Esquema.numero,
  cessaoOnerosa_g: Esquema.numero,
  cessaoOnerosa_h: Esquema.numero,
  cessaoOnerosa_i: Esquema.numero,
  valoresRestituiveis_a: Esquema.numero,
  valoresRestituiveis_b: Esquema.numero,
  valoresRestituiveis_c: Esquema.numero,
  valoresRestituiveis_d: Esquema.numero,
  valoresRestituiveis_e: Esquema.numero,
  valoresRestituiveis_g: Esquema.numero,
  valoresRestituiveis_h: Esquema.numero,
  valoresRestituiveis_i: Esquema.numero,
  outrasOrigens_a: Esquema.numero,
  outrasOrigens_b: Esquema.numero,
  outrasOrigens_c: Esquema.numero,
  outrasOrigens_d: Esquema.numero,
  outrasOrigens_e: Esquema.numero,
  outrasOrigens_g: Esquema.numero,
  outrasOrigens_h: Esquema.numero,
  outrasOrigens_i: Esquema.numero,
  uf: Esquema.caracter,
  ehLegislativo:  Esquema.caracter,
  ehExecutivo: Esquema.caracter,
  ehConsorcio: Esquema.caracter,
  dataAtual: Esquema.caracter,
  listaAssinaturas : Esquema.objeto([ nome: Esquema.caracter,
                                      cpf: Esquema.caracter,
                                      funcao: Esquema.caracter,
                                      complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(camposDinamicos);

exercicio = parametros.exercicio.valor;
poder = parametros.poder.selecionado?.valor?:nulo;
entidadesLista = parametros.entidades?.valor?:nulo;
emissao = parametros.emissao?.selecionado?.valor?:nulo;
periodo = parametros.periodo?.valor?:nulo;
assinatura = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

dataAtual = Datas.hoje();
dataAtual = dataAtual.formatar('dd/MM/yyyy');

listaEntidadeExecutivo = [];
listaEntidadeLegislativo = [];
listaEntidadeConsorcio = [];
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "natureza.id,id,municipio.estado.uf"
criterioEntidades = "";

if(poder == "INDIVIDUAL"){
  if(entidadesLista == "" || entidadesLista == nulo){
    suspender("Nos parâmetros de emissão do relatório ao selecionar 'Poder Individual', o campo 'Entidades' deve ser preenchido.");
  }else{
    criterioEntidades = "id in ($entidadesLista)";
  }
}else{
  criterioEntidades = "id > 0 ";
}


ehLegislativo = false;
ehExecutivo = false;
ehConsorcio = false;
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  uf = e.municipio.estado.uf;
  
  if(poder == "EXECUTIVO" && e.natureza.id != 1066){
    listaEntidadeExecutivo << e.id
    ehExecutivo = true;
    ehLegislativo = false;
    ehConsorcio = false;
  } 
  if(poder == "LEGISLATIVO" && e.natureza.id == 1066){
    listaEntidadeLegislativo << e.id
    ehLegislativo = true;
    ehExecutivo = false;
    ehConsorcio = false;
  } 
  if(poder == "CONSOLIDADO" && e.natureza.id != 1066){ //* @CON-124694: Alterada regra para não considerar a entidade CM no consolidado
    ehConsorcio = false;
    ehLegislativo = false;
    ehExecutivo = true;
    listaEntidadeExecutivo << e.id
  }
  if(poder == "INDIVIDUAL"){
    ehConsorcio = false;
    if(e.natureza.id != 1066){
        listaEntidadeExecutivo << e.id
        ehExecutivo = true;
    }    
    if(e.natureza.id == 1066){
        listaEntidadeLegislativo << e.id
        ehLegislativo = true;
    }
  }
  if(poder == "CONSORCIO"){
    listaEntidadeConsorcio << e.id
    ehLegislativo = false;
    ehExecutivo = false;
    ehConsorcio = true;
  }
}

if(ehLegislativo == false){
	listaEntidadeLegislativo << 0;
}
if(ehExecutivo == false){
	listaEntidadeExecutivo << 0;
}
if(ehConsorcio == false){
	listaEntidadeConsorcio << 0;
}


mes = "";
switch(emissao){
  case {emissao == "M"} : mes = periodo; break;
  case {emissao == "B"} : mes = periodo*2; break;
  case {emissao == "T"} : mes = periodo*3; break;
  case {emissao == "Q"} : mes = periodo*4; break;
  case {emissao == "S"} : mes = periodo*6; break;
  case {emissao == "A"} : mes = 12; break;
  default: mes = 12;
}

if(mes > 12){
  mes = 12
}

/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                      						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

objFonteDados = []
if(ehExecutivo || (uf == "PR" && ehLegislativo)){

    componente = importar "componente_rgf_anexo5_2024_executivo";
    dadosComponente = componente.listaDadosRelatorio(exercicio: exercicio, mes: mes, poder: poder, listaEntidadeExecutivo: (ehExecutivo ? listaEntidadeExecutivo : listaEntidadeLegislativo), mostraLog: mostraLog, uf: uf);

    percorrer(dadosComponente){ dadosComponente ->
        recursosNaoVinculadosImpostos_a = Numeros.arredonda(dadosComponente.recursosNaoVinculadosImpostos_a,2);
        recursosNaoVinculadosImpostos_b = Numeros.arredonda(dadosComponente.recursosNaoVinculadosImpostos_b,2);
        recursosNaoVinculadosImpostos_c = Numeros.arredonda(dadosComponente.recursosNaoVinculadosImpostos_c,2);
        recursosNaoVinculadosImpostos_d = Numeros.arredonda(dadosComponente.recursosNaoVinculadosImpostos_d,2);
        recursosNaoVinculadosImpostos_e = Numeros.arredonda(dadosComponente.recursosNaoVinculadosImpostos_e,2);
        recursosNaoVinculadosImpostos_g = Numeros.arredonda(dadosComponente.recursosNaoVinculadosImpostos_g,2);
        recursosNaoVinculadosImpostos_h = Numeros.arredonda(dadosComponente.recursosNaoVinculadosImpostos_h,2);
        recursosNaoVinculadosImpostos_i = Numeros.arredonda(dadosComponente.recursosNaoVinculadosImpostos_i,2);
        outrosRecursosNaoVinculados_a = Numeros.arredonda(dadosComponente.outrosRecursosNaoVinculados_a,2);
        outrosRecursosNaoVinculados_b = Numeros.arredonda(dadosComponente.outrosRecursosNaoVinculados_b,2);
        outrosRecursosNaoVinculados_c = Numeros.arredonda(dadosComponente.outrosRecursosNaoVinculados_c,2);
        outrosRecursosNaoVinculados_d = Numeros.arredonda(dadosComponente.outrosRecursosNaoVinculados_d,2);
        outrosRecursosNaoVinculados_e = Numeros.arredonda(dadosComponente.outrosRecursosNaoVinculados_e,2);
        outrosRecursosNaoVinculados_g = Numeros.arredonda(dadosComponente.outrosRecursosNaoVinculados_g,2);
        outrosRecursosNaoVinculados_h = Numeros.arredonda(dadosComponente.outrosRecursosNaoVinculados_h,2);
        outrosRecursosNaoVinculados_i = Numeros.arredonda(dadosComponente.outrosRecursosNaoVinculados_i,2);
        outrasVinculacoes_a = Numeros.arredonda(dadosComponente.outrasVinculacoes_a,2);
        outrasVinculacoes_b = Numeros.arredonda(dadosComponente.outrasVinculacoes_b,2);
        outrasVinculacoes_c = Numeros.arredonda(dadosComponente.outrasVinculacoes_c,2);
        outrasVinculacoes_d = Numeros.arredonda(dadosComponente.outrasVinculacoes_d,2);
        outrasVinculacoes_e = Numeros.arredonda(dadosComponente.outrasVinculacoes_e,2);
        outrasVinculacoes_g = Numeros.arredonda(dadosComponente.outrasVinculacoes_g,2);
        outrasVinculacoes_h = Numeros.arredonda(dadosComponente.outrasVinculacoes_h,2);
        outrasVinculacoes_i = Numeros.arredonda(dadosComponente.outrasVinculacoes_i,2);
        totalRecursosVinculadosRpps_a = Numeros.arredonda(dadosComponente.totalRecursosVinculadosRpps_a,2);
        totalRecursosVinculadosRpps_b = Numeros.arredonda(dadosComponente.totalRecursosVinculadosRpps_b,2);
        totalRecursosVinculadosRpps_c = Numeros.arredonda(dadosComponente.totalRecursosVinculadosRpps_c,2);
        totalRecursosVinculadosRpps_d = Numeros.arredonda(dadosComponente.totalRecursosVinculadosRpps_d,2);
        totalRecursosVinculadosRpps_e = Numeros.arredonda(dadosComponente.totalRecursosVinculadosRpps_e,2);
        totalRecursosVinculadosRpps_g = Numeros.arredonda(dadosComponente.totalRecursosVinculadosRpps_g,2);
        totalRecursosVinculadosRpps_h = Numeros.arredonda(dadosComponente.totalRecursosVinculadosRpps_h,2);
        totalRecursosVinculadosRpps_i = Numeros.arredonda(dadosComponente.totalRecursosVinculadosRpps_i,2);
        recursosVinculadosRppsTaxaAdministracao_a = Numeros.arredonda(dadosComponente.recursosVinculadosRppsTaxaAdministracao_a,2);
        recursosVinculadosRppsTaxaAdministracao_b = Numeros.arredonda(dadosComponente.recursosVinculadosRppsTaxaAdministracao_b,2);
        recursosVinculadosRppsTaxaAdministracao_c = Numeros.arredonda(dadosComponente.recursosVinculadosRppsTaxaAdministracao_c,2);
        recursosVinculadosRppsTaxaAdministracao_d = Numeros.arredonda(dadosComponente.recursosVinculadosRppsTaxaAdministracao_d,2);
        recursosVinculadosRppsTaxaAdministracao_e = Numeros.arredonda(dadosComponente.recursosVinculadosRppsTaxaAdministracao_e,2);
        recursosVinculadosRppsTaxaAdministracao_g = Numeros.arredonda(dadosComponente.recursosVinculadosRppsTaxaAdministracao_g,2);
        recursosVinculadosRppsTaxaAdministracao_h = Numeros.arredonda(dadosComponente.recursosVinculadosRppsTaxaAdministracao_h,2);
        recursosVinculadosRppsTaxaAdministracao_i = Numeros.arredonda(dadosComponente.recursosVinculadosRppsTaxaAdministracao_i,2);
        recursosVinculadosRppsFundoReparticao_a = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoReparticao_a,2);
        recursosVinculadosRppsFundoReparticao_b = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoReparticao_b,2);
        recursosVinculadosRppsFundoReparticao_c = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoReparticao_c,2);
        recursosVinculadosRppsFundoReparticao_d = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoReparticao_d,2);
        recursosVinculadosRppsFundoReparticao_e = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoReparticao_e,2);
        recursosVinculadosRppsFundoReparticao_g = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoReparticao_g,2);
        recursosVinculadosRppsFundoReparticao_h = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoReparticao_h,2);
        recursosVinculadosRppsFundoReparticao_i = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoReparticao_i,2);
        recursosVinculadosRppsFundoCapitalizacao2_a = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoCapitalizacao2_a,2);
        recursosVinculadosRppsFundoCapitalizacao2_b = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoCapitalizacao2_b,2);
        recursosVinculadosRppsFundoCapitalizacao2_c = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoCapitalizacao2_c,2);
        recursosVinculadosRppsFundoCapitalizacao2_d = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoCapitalizacao2_d,2);
        recursosVinculadosRppsFundoCapitalizacao2_e = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoCapitalizacao2_e,2);
        recursosVinculadosRppsFundoCapitalizacao2_g = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoCapitalizacao2_g,2);
        recursosVinculadosRppsFundoCapitalizacao2_h = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoCapitalizacao2_h,2);
        recursosVinculadosRppsFundoCapitalizacao2_i = Numeros.arredonda(dadosComponente.recursosVinculadosRppsFundoCapitalizacao2_i,2);
        recursosVinculadosFundosExcetoEduSauAssPrev_a = Numeros.arredonda(dadosComponente.recursosVinculadosFundosExcetoEduSauAssPrev_a,2);
        recursosVinculadosFundosExcetoEduSauAssPrev_b = Numeros.arredonda(dadosComponente.recursosVinculadosFundosExcetoEduSauAssPrev_b,2);
        recursosVinculadosFundosExcetoEduSauAssPrev_c = Numeros.arredonda(dadosComponente.recursosVinculadosFundosExcetoEduSauAssPrev_c,2);
        recursosVinculadosFundosExcetoEduSauAssPrev_d = Numeros.arredonda(dadosComponente.recursosVinculadosFundosExcetoEduSauAssPrev_d,2);
        recursosVinculadosFundosExcetoEduSauAssPrev_e = Numeros.arredonda(dadosComponente.recursosVinculadosFundosExcetoEduSauAssPrev_e,2);
        recursosVinculadosFundosExcetoEduSauAssPrev_g = Numeros.arredonda(dadosComponente.recursosVinculadosFundosExcetoEduSauAssPrev_g,2);
        recursosVinculadosFundosExcetoEduSauAssPrev_h = Numeros.arredonda(dadosComponente.recursosVinculadosFundosExcetoEduSauAssPrev_h,2);
        recursosVinculadosFundosExcetoEduSauAssPrev_i = Numeros.arredonda(dadosComponente.recursosVinculadosFundosExcetoEduSauAssPrev_i,2);
        outrasVinculacoesLegais_a = Numeros.arredonda(dadosComponente.outrasVinculacoesLegais_a,2);
        outrasVinculacoesLegais_b = Numeros.arredonda(dadosComponente.outrasVinculacoesLegais_b,2);
        outrasVinculacoesLegais_c = Numeros.arredonda(dadosComponente.outrasVinculacoesLegais_c,2);
        outrasVinculacoesLegais_d = Numeros.arredonda(dadosComponente.outrasVinculacoesLegais_d,2);
        outrasVinculacoesLegais_e = Numeros.arredonda(dadosComponente.outrasVinculacoesLegais_e,2);
        outrasVinculacoesLegais_g = Numeros.arredonda(dadosComponente.outrasVinculacoesLegais_g,2);
        outrasVinculacoesLegais_h = Numeros.arredonda(dadosComponente.outrasVinculacoesLegais_h,2);
        outrasVinculacoesLegais_i = Numeros.arredonda(dadosComponente.outrasVinculacoesLegais_i,2);
        demaisVinculacoesLegais_a = Numeros.arredonda(dadosComponente.demaisVinculacoesLegais_a,2);
        demaisVinculacoesLegais_b = Numeros.arredonda(dadosComponente.demaisVinculacoesLegais_b,2);
        demaisVinculacoesLegais_c = Numeros.arredonda(dadosComponente.demaisVinculacoesLegais_c,2);
        demaisVinculacoesLegais_d = Numeros.arredonda(dadosComponente.demaisVinculacoesLegais_d,2);
        demaisVinculacoesLegais_e = Numeros.arredonda(dadosComponente.demaisVinculacoesLegais_e,2);
        demaisVinculacoesLegais_g = Numeros.arredonda(dadosComponente.demaisVinculacoesLegais_g,2);
        demaisVinculacoesLegais_h = Numeros.arredonda(dadosComponente.demaisVinculacoesLegais_h,2);
        demaisVinculacoesLegais_i = Numeros.arredonda(dadosComponente.demaisVinculacoesLegais_i,2);
        outrasVinculacoesDecorrentesTransf_a = Numeros.arredonda(dadosComponente.outrasVinculacoesDecorrentesTransf_a,2);
        outrasVinculacoesDecorrentesTransf_b = Numeros.arredonda(dadosComponente.outrasVinculacoesDecorrentesTransf_b,2);
        outrasVinculacoesDecorrentesTransf_c = Numeros.arredonda(dadosComponente.outrasVinculacoesDecorrentesTransf_c,2);
        outrasVinculacoesDecorrentesTransf_d = Numeros.arredonda(dadosComponente.outrasVinculacoesDecorrentesTransf_d,2);
        outrasVinculacoesDecorrentesTransf_e = Numeros.arredonda(dadosComponente.outrasVinculacoesDecorrentesTransf_e,2);
        outrasVinculacoesDecorrentesTransf_g = Numeros.arredonda(dadosComponente.outrasVinculacoesDecorrentesTransf_g,2);
        outrasVinculacoesDecorrentesTransf_h = Numeros.arredonda(dadosComponente.outrasVinculacoesDecorrentesTransf_h,2);
        outrasVinculacoesDecorrentesTransf_i = Numeros.arredonda(dadosComponente.outrasVinculacoesDecorrentesTransf_i,2);
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_a = Numeros.arredonda(dadosComponente.transfConveniosInstrumentosCongeneresExcetoEduSauAss_a,2);
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_b = Numeros.arredonda(dadosComponente.transfConveniosInstrumentosCongeneresExcetoEduSauAss_b,2);
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_c = Numeros.arredonda(dadosComponente.transfConveniosInstrumentosCongeneresExcetoEduSauAss_c,2);
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_d = Numeros.arredonda(dadosComponente.transfConveniosInstrumentosCongeneresExcetoEduSauAss_d,2);
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_e = Numeros.arredonda(dadosComponente.transfConveniosInstrumentosCongeneresExcetoEduSauAss_e,2);
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_g = Numeros.arredonda(dadosComponente.transfConveniosInstrumentosCongeneresExcetoEduSauAss_g,2);
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_h = Numeros.arredonda(dadosComponente.transfConveniosInstrumentosCongeneresExcetoEduSauAss_h,2);
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_i = Numeros.arredonda(dadosComponente.transfConveniosInstrumentosCongeneresExcetoEduSauAss_i,2);
        demaisVinculacoesDecorrentesTransferencia_a = Numeros.arredonda(dadosComponente.demaisVinculacoesDecorrentesTransferencia_a,2);
        demaisVinculacoesDecorrentesTransferencia_b = Numeros.arredonda(dadosComponente.demaisVinculacoesDecorrentesTransferencia_b,2);
        demaisVinculacoesDecorrentesTransferencia_c = Numeros.arredonda(dadosComponente.demaisVinculacoesDecorrentesTransferencia_c,2);
        demaisVinculacoesDecorrentesTransferencia_d = Numeros.arredonda(dadosComponente.demaisVinculacoesDecorrentesTransferencia_d,2);
        demaisVinculacoesDecorrentesTransferencia_e = Numeros.arredonda(dadosComponente.demaisVinculacoesDecorrentesTransferencia_e,2);
        demaisVinculacoesDecorrentesTransferencia_g = Numeros.arredonda(dadosComponente.demaisVinculacoesDecorrentesTransferencia_g,2);
        demaisVinculacoesDecorrentesTransferencia_h = Numeros.arredonda(dadosComponente.demaisVinculacoesDecorrentesTransferencia_h,2);
        demaisVinculacoesDecorrentesTransferencia_i = Numeros.arredonda(dadosComponente.demaisVinculacoesDecorrentesTransferencia_i,2);
        recursosVinculadosPrevidenciaSocialExcetoRPPS_a = Numeros.arredonda(dadosComponente.recursosVinculadosPrevidenciaSocialExcetoRPPS_a,2);
        recursosVinculadosPrevidenciaSocialExcetoRPPS_b = Numeros.arredonda(dadosComponente.recursosVinculadosPrevidenciaSocialExcetoRPPS_b,2);
        recursosVinculadosPrevidenciaSocialExcetoRPPS_c = Numeros.arredonda(dadosComponente.recursosVinculadosPrevidenciaSocialExcetoRPPS_c,2);
        recursosVinculadosPrevidenciaSocialExcetoRPPS_d = Numeros.arredonda(dadosComponente.recursosVinculadosPrevidenciaSocialExcetoRPPS_d,2);
        recursosVinculadosPrevidenciaSocialExcetoRPPS_e = Numeros.arredonda(dadosComponente.recursosVinculadosPrevidenciaSocialExcetoRPPS_e,2);
        recursosVinculadosPrevidenciaSocialExcetoRPPS_g = Numeros.arredonda(dadosComponente.recursosVinculadosPrevidenciaSocialExcetoRPPS_g,2);
        recursosVinculadosPrevidenciaSocialExcetoRPPS_h = Numeros.arredonda(dadosComponente.recursosVinculadosPrevidenciaSocialExcetoRPPS_h,2);
        recursosVinculadosPrevidenciaSocialExcetoRPPS_i = Numeros.arredonda(dadosComponente.recursosVinculadosPrevidenciaSocialExcetoRPPS_i,2);
        transFundoRecursosSus_a = Numeros.arredonda(dadosComponente.transFundoRecursosSus_a,2);
        transFundoRecursosSus_b = Numeros.arredonda(dadosComponente.transFundoRecursosSus_b,2);
        transFundoRecursosSus_c = Numeros.arredonda(dadosComponente.transFundoRecursosSus_c,2);
        transFundoRecursosSus_d = Numeros.arredonda(dadosComponente.transFundoRecursosSus_d,2);
        transFundoRecursosSus_e = Numeros.arredonda(dadosComponente.transFundoRecursosSus_e,2);
        transFundoRecursosSus_g = Numeros.arredonda(dadosComponente.transFundoRecursosSus_g,2);
        transFundoRecursosSus_h = Numeros.arredonda(dadosComponente.transFundoRecursosSus_h,2);
        transFundoRecursosSus_i = Numeros.arredonda(dadosComponente.transFundoRecursosSus_i,2);
        recursosVinculadosSaude_a = Numeros.arredonda(dadosComponente.recursosVinculadosSaude_a,2);
        recursosVinculadosSaude_b = Numeros.arredonda(dadosComponente.recursosVinculadosSaude_b,2);
        recursosVinculadosSaude_c = Numeros.arredonda(dadosComponente.recursosVinculadosSaude_c,2);
        recursosVinculadosSaude_d = Numeros.arredonda(dadosComponente.recursosVinculadosSaude_d,2);
        recursosVinculadosSaude_e = Numeros.arredonda(dadosComponente.recursosVinculadosSaude_e,2);
        recursosVinculadosSaude_g = Numeros.arredonda(dadosComponente.recursosVinculadosSaude_g,2);
        recursosVinculadosSaude_h = Numeros.arredonda(dadosComponente.recursosVinculadosSaude_h,2);
        recursosVinculadosSaude_i = Numeros.arredonda(dadosComponente.recursosVinculadosSaude_i,2);
        recursosVinculadosEducacao_a = Numeros.arredonda(dadosComponente.recursosVinculadosEducacao_a,2);
        transferenciaFundeb_a = Numeros.arredonda(dadosComponente.transferenciaFundeb_a,2);
        outrosRecursosEducacao_a = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_a,2);
        outrosRecursosSaude_a = Numeros.arredonda(dadosComponente.outrosRecursosSaude_a,2);
        destinadosAssistenciaSocial_a = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_a,2);
        operacoesCreditoExcetoSaude_a = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_a,2);
        alienacaoBensAtivos_a = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_a,2);
        recursosExtraorcamentarios_a = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_a,2);
        recursosOrdinarios_a = Numeros.arredonda(dadosComponente.recursosOrdinarios_a,2);
        recursosVinculadosEducacao_b = Numeros.arredonda(dadosComponente.recursosVinculadosEducacao_b,2);
        transferenciaFundeb_b = Numeros.arredonda(dadosComponente.transferenciaFundeb_b,2);
        outrosRecursosEducacao_b = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_b,2);
        outrosRecursosSaude_b = Numeros.arredonda(dadosComponente.outrosRecursosSaude_b,2);
        destinadosAssistenciaSocial_b = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_b,2);
        operacoesCreditoExcetoSaude_b = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_b,2);
        alienacaoBensAtivos_b = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_b,2);
        recursosExtraorcamentarios_b = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_b,2);
        recursosOrdinarios_b = Numeros.arredonda(dadosComponente.recursosOrdinarios_b,2);
        recursosVinculadosEducacao_c = Numeros.arredonda(dadosComponente.recursosVinculadosEducacao_c,2);
        transferenciaFundeb_c = Numeros.arredonda(dadosComponente.transferenciaFundeb_c,2);
        outrosRecursosEducacao_c = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_c,2);
        outrosRecursosSaude_c = Numeros.arredonda(dadosComponente.outrosRecursosSaude_c,2);
        destinadosAssistenciaSocial_c = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_c,2);
        operacoesCreditoExcetoSaude_c = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_c,2);
        alienacaoBensAtivos_c = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_c,2);
        recursosExtraorcamentarios_c = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_c,2);
        recursosOrdinarios_c = Numeros.arredonda(dadosComponente.recursosOrdinarios_c,2);
        recursosVinculadosEducacao_d = Numeros.arredonda(dadosComponente.recursosVinculadosEducacao_d,2);
        transferenciaFundeb_d = Numeros.arredonda(dadosComponente.transferenciaFundeb_d,2);
        outrosRecursosEducacao_d = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_d,2);
        outrosRecursosSaude_d = Numeros.arredonda(dadosComponente.outrosRecursosSaude_d,2);
        destinadosAssistenciaSocial_d = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_d,2);
        operacoesCreditoExcetoSaude_d = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_d,2);
        alienacaoBensAtivos_d = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_d,2);
        recursosExtraorcamentarios_d = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_d,2);
        recursosOrdinarios_d = Numeros.arredonda(dadosComponente.recursosOrdinarios_d,2);
        recursosVinculadosEducacao_e = Numeros.arredonda(dadosComponente.recursosVinculadosEducacao_e,2);
        transferenciaFundeb_e = Numeros.arredonda(dadosComponente.transferenciaFundeb_e,2);
        outrosRecursosEducacao_e = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_e,2);
        outrosRecursosSaude_e = Numeros.arredonda(dadosComponente.outrosRecursosSaude_e,2);
        destinadosAssistenciaSocial_e = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_e,2);
        operacoesCreditoExcetoSaude_e = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_e,2);
        alienacaoBensAtivos_e = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_e,2);
        recursosExtraorcamentarios_e = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_e,2);
        recursosOrdinarios_e = Numeros.arredonda(dadosComponente.recursosOrdinarios_e,2);
        recursosVinculadosEducacao_g = Numeros.arredonda(dadosComponente.recursosVinculadosEducacao_g,2);
        transferenciaFundeb_g = Numeros.arredonda(dadosComponente.transferenciaFundeb_g,2);
        outrosRecursosEducacao_g = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_g,2);
        outrosRecursosSaude_g = Numeros.arredonda(dadosComponente.outrosRecursosSaude_g,2);
        destinadosAssistenciaSocial_g = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_g,2);
        operacoesCreditoExcetoSaude_g = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_g,2);
        alienacaoBensAtivos_g = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_g,2);
        recursosExtraorcamentarios_g = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_g,2);
        recursosOrdinarios_g = Numeros.arredonda(dadosComponente.recursosOrdinarios_g,2);
        recursosVinculadosEducacao_h = Numeros.arredonda(dadosComponente.recursosVinculadosEducacao_h,2);
        transferenciaFundeb_h = Numeros.arredonda(dadosComponente.transferenciaFundeb_h,2);
        outrosRecursosEducacao_h = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_h,2);
        outrosRecursosSaude_h = Numeros.arredonda(dadosComponente.outrosRecursosSaude_h,2);
        destinadosAssistenciaSocial_h = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_h,2);
        operacoesCreditoExcetoSaude_h = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_h,2);
        alienacaoBensAtivos_h = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_h,2);
        recursosExtraorcamentarios_h = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_h,2);
        recursosOrdinarios_h = Numeros.arredonda(dadosComponente.recursosOrdinarios_h,2);
        recursosVinculadosEducacao_i = Numeros.arredonda(dadosComponente.recursosVinculadosEducacao_i,2);
        transferenciaFundeb_i = Numeros.arredonda(dadosComponente.transferenciaFundeb_i,2);
        outrosRecursosEducacao_i = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_i,2);
        outrosRecursosSaude_i = Numeros.arredonda(dadosComponente.outrosRecursosSaude_i,2);
        destinadosAssistenciaSocial_i = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_i,2);
        operacoesCreditoExcetoSaude_i = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_i,2);
        alienacaoBensAtivos_i = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_i,2);
        recursosExtraorcamentarios_i = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_i,2);
        recursosOrdinarios_i = Numeros.arredonda(dadosComponente.recursosOrdinarios_i,2);
        totalRecursosVinculados_i = Numeros.arredonda(dadosComponente.totalRecursosVinculados_i,2);
        totalRecursosVinculados_a = Numeros.arredonda(dadosComponente.totalRecursosVinculados_a,2);
        totalRecursosVinculados_b = Numeros.arredonda(dadosComponente.totalRecursosVinculados_b,2);
        totalRecursosVinculados_c = Numeros.arredonda(dadosComponente.totalRecursosVinculados_c,2);
        totalRecursosVinculados_d = Numeros.arredonda(dadosComponente.totalRecursosVinculados_d,2);
        totalRecursosVinculados_e = Numeros.arredonda(dadosComponente.totalRecursosVinculados_e,2);
        totalRecursosVinculados_g = Numeros.arredonda(dadosComponente.totalRecursosVinculados_g,2);
        totalRecursosVinculados_h = Numeros.arredonda(dadosComponente.totalRecursosVinculados_h,2);
        totalGeral_a = Numeros.arredonda(dadosComponente.totalGeral_a,2);
        totalGeral_b = Numeros.arredonda(dadosComponente.totalGeral_b,2);
        totalGeral_c = Numeros.arredonda(dadosComponente.totalGeral_c,2);
        totalGeral_d = Numeros.arredonda(dadosComponente.totalGeral_d,2);
        totalGeral_e = Numeros.arredonda(dadosComponente.totalGeral_e,2);
        totalGeral_f = Numeros.arredonda(dadosComponente.totalGeral_f,2);
        totalGeral_g = Numeros.arredonda(dadosComponente.totalGeral_g,2);
        totalGeral_h = Numeros.arredonda(dadosComponente.totalGeral_h,2);
        totalGeral_i = Numeros.arredonda(dadosComponente.totalGeral_i,2);
        //Paraná
        transferenciasVoluntarias_a = Numeros.arredonda(dadosComponente.transferenciasVoluntarias_a,2);
        transferenciasVoluntarias_b = Numeros.arredonda(dadosComponente.transferenciasVoluntarias_b,2);
        transferenciasVoluntarias_c = Numeros.arredonda(dadosComponente.transferenciasVoluntarias_c,2);
        transferenciasVoluntarias_d = Numeros.arredonda(dadosComponente.transferenciasVoluntarias_d,2);
        transferenciasVoluntarias_e = Numeros.arredonda(dadosComponente.transferenciasVoluntarias_e,2);
        transferenciasVoluntarias_g = Numeros.arredonda(dadosComponente.transferenciasVoluntarias_g,2);
        transferenciasVoluntarias_h = Numeros.arredonda(dadosComponente.transferenciasVoluntarias_h,2);
        transferenciasVoluntarias_i = Numeros.arredonda(dadosComponente.transferenciasVoluntarias_i,2);
        contratosRateio_a = Numeros.arredonda(dadosComponente.contratosRateio_a,2);
        contratosRateio_b = Numeros.arredonda(dadosComponente.contratosRateio_b,2);
        contratosRateio_c = Numeros.arredonda(dadosComponente.contratosRateio_c,2);
        contratosRateio_d = Numeros.arredonda(dadosComponente.contratosRateio_d,2);
        contratosRateio_e = Numeros.arredonda(dadosComponente.contratosRateio_e,2);
        contratosRateio_g = Numeros.arredonda(dadosComponente.contratosRateio_g,2);
        contratosRateio_h = Numeros.arredonda(dadosComponente.contratosRateio_h,2);
        contratosRateio_i = Numeros.arredonda(dadosComponente.contratosRateio_i,2);
        transferenciasProgramas_a = Numeros.arredonda(dadosComponente.transferenciasProgramas_a,2);
        transferenciasProgramas_b = Numeros.arredonda(dadosComponente.transferenciasProgramas_b,2);
        transferenciasProgramas_c = Numeros.arredonda(dadosComponente.transferenciasProgramas_c,2);
        transferenciasProgramas_d = Numeros.arredonda(dadosComponente.transferenciasProgramas_d,2);
        transferenciasProgramas_e = Numeros.arredonda(dadosComponente.transferenciasProgramas_e,2);
        transferenciasProgramas_g = Numeros.arredonda(dadosComponente.transferenciasProgramas_g,2);
        transferenciasProgramas_h = Numeros.arredonda(dadosComponente.transferenciasProgramas_h,2);
        transferenciasProgramas_i = Numeros.arredonda(dadosComponente.transferenciasProgramas_i,2);
        antecipacaoReceitaOrc_a = Numeros.arredonda(dadosComponente.antecipacaoReceitaOrc_a,2);
        antecipacaoReceitaOrc_b = Numeros.arredonda(dadosComponente.antecipacaoReceitaOrc_b,2);
        antecipacaoReceitaOrc_c = Numeros.arredonda(dadosComponente.antecipacaoReceitaOrc_c,2);
        antecipacaoReceitaOrc_d = Numeros.arredonda(dadosComponente.antecipacaoReceitaOrc_d,2);
        antecipacaoReceitaOrc_e = Numeros.arredonda(dadosComponente.antecipacaoReceitaOrc_e,2);
        antecipacaoReceitaOrc_g = Numeros.arredonda(dadosComponente.antecipacaoReceitaOrc_g,2);
        antecipacaoReceitaOrc_h = Numeros.arredonda(dadosComponente.antecipacaoReceitaOrc_h,2);
        antecipacaoReceitaOrc_i = Numeros.arredonda(dadosComponente.antecipacaoReceitaOrc_i,2);
        emendasIndividuais_a = Numeros.arredonda(dadosComponente.emendasIndividuais_a,2);
        emendasIndividuais_b = Numeros.arredonda(dadosComponente.emendasIndividuais_b,2);
        emendasIndividuais_c = Numeros.arredonda(dadosComponente.emendasIndividuais_c,2);
        emendasIndividuais_d = Numeros.arredonda(dadosComponente.emendasIndividuais_d,2);
        emendasIndividuais_e = Numeros.arredonda(dadosComponente.emendasIndividuais_e,2);
        emendasIndividuais_g = Numeros.arredonda(dadosComponente.emendasIndividuais_g,2);
        emendasIndividuais_h = Numeros.arredonda(dadosComponente.emendasIndividuais_h,2);
        emendasIndividuais_i = Numeros.arredonda(dadosComponente.emendasIndividuais_i,2);
        apoioMunicipios_a = Numeros.arredonda(dadosComponente.apoioMunicipios_a,2);
        apoioMunicipios_b = Numeros.arredonda(dadosComponente.apoioMunicipios_b,2);
        apoioMunicipios_c = Numeros.arredonda(dadosComponente.apoioMunicipios_c,2);
        apoioMunicipios_d = Numeros.arredonda(dadosComponente.apoioMunicipios_d,2);
        apoioMunicipios_e = Numeros.arredonda(dadosComponente.apoioMunicipios_e,2);
        apoioMunicipios_g = Numeros.arredonda(dadosComponente.apoioMunicipios_g,2);
        apoioMunicipios_h = Numeros.arredonda(dadosComponente.apoioMunicipios_h,2);
        apoioMunicipios_i = Numeros.arredonda(dadosComponente.apoioMunicipios_i,2);
        cessaoOnerosa_a = Numeros.arredonda(dadosComponente.cessaoOnerosa_a,2);
        cessaoOnerosa_b = Numeros.arredonda(dadosComponente.cessaoOnerosa_b,2);
        cessaoOnerosa_c = Numeros.arredonda(dadosComponente.cessaoOnerosa_c,2);
        cessaoOnerosa_d = Numeros.arredonda(dadosComponente.cessaoOnerosa_d,2);
        cessaoOnerosa_e = Numeros.arredonda(dadosComponente.cessaoOnerosa_e,2);
        cessaoOnerosa_g = Numeros.arredonda(dadosComponente.cessaoOnerosa_g,2);
        cessaoOnerosa_h = Numeros.arredonda(dadosComponente.cessaoOnerosa_h,2);
        cessaoOnerosa_i = Numeros.arredonda(dadosComponente.cessaoOnerosa_i,2);
        valoresRestituiveis_a = Numeros.arredonda(dadosComponente.valoresRestituiveis_a,2);
        valoresRestituiveis_b = Numeros.arredonda(dadosComponente.valoresRestituiveis_b,2);
        valoresRestituiveis_c = Numeros.arredonda(dadosComponente.valoresRestituiveis_c,2);
        valoresRestituiveis_d = Numeros.arredonda(dadosComponente.valoresRestituiveis_d,2);
        valoresRestituiveis_e = Numeros.arredonda(dadosComponente.valoresRestituiveis_e,2);
        valoresRestituiveis_g = Numeros.arredonda(dadosComponente.valoresRestituiveis_g,2);
        valoresRestituiveis_h = Numeros.arredonda(dadosComponente.valoresRestituiveis_h,2);
        valoresRestituiveis_i = Numeros.arredonda(dadosComponente.valoresRestituiveis_i,2);
        outrasOrigens_a = Numeros.arredonda(dadosComponente.outrasOrigens_a,2);
        outrasOrigens_b = Numeros.arredonda(dadosComponente.outrasOrigens_b,2);
        outrasOrigens_c = Numeros.arredonda(dadosComponente.outrasOrigens_c,2);
        outrasOrigens_d = Numeros.arredonda(dadosComponente.outrasOrigens_d,2);
        outrasOrigens_e = Numeros.arredonda(dadosComponente.outrasOrigens_e,2);
        outrasOrigens_g = Numeros.arredonda(dadosComponente.outrasOrigens_g,2);
        outrasOrigens_h = Numeros.arredonda(dadosComponente.outrasOrigens_h,2);
        outrasOrigens_i = Numeros.arredonda(dadosComponente.outrasOrigens_i,2);
    }

    objFonteDados = [
        outrosRecursosNaoVinculados_a: outrosRecursosNaoVinculados_a,
        outrosRecursosNaoVinculados_b: outrosRecursosNaoVinculados_b,
        outrosRecursosNaoVinculados_c: outrosRecursosNaoVinculados_c,
        outrosRecursosNaoVinculados_d: outrosRecursosNaoVinculados_d,
        outrosRecursosNaoVinculados_e: outrosRecursosNaoVinculados_e,
        outrosRecursosNaoVinculados_g: outrosRecursosNaoVinculados_g,
        outrosRecursosNaoVinculados_h: outrosRecursosNaoVinculados_h,
        outrosRecursosNaoVinculados_i: outrosRecursosNaoVinculados_i,
        outrasVinculacoes_a: outrasVinculacoes_a,
        outrasVinculacoes_b: outrasVinculacoes_b,
        outrasVinculacoes_c: outrasVinculacoes_c,
        outrasVinculacoes_d: outrasVinculacoes_d,
        outrasVinculacoes_e: outrasVinculacoes_e,
        outrasVinculacoes_g: outrasVinculacoes_g,
        outrasVinculacoes_h: outrasVinculacoes_h,
        outrasVinculacoes_i: outrasVinculacoes_i,
        totalRecursosVinculadosRpps_a: totalRecursosVinculadosRpps_a,
        totalRecursosVinculadosRpps_b: totalRecursosVinculadosRpps_b,
        totalRecursosVinculadosRpps_c: totalRecursosVinculadosRpps_c,
        totalRecursosVinculadosRpps_d: totalRecursosVinculadosRpps_d,
        totalRecursosVinculadosRpps_e: totalRecursosVinculadosRpps_e,
        totalRecursosVinculadosRpps_g: totalRecursosVinculadosRpps_g,
        totalRecursosVinculadosRpps_h: totalRecursosVinculadosRpps_h,
        totalRecursosVinculadosRpps_i: totalRecursosVinculadosRpps_i,
        recursosVinculadosRppsTaxaAdministracao_a: recursosVinculadosRppsTaxaAdministracao_a,
        recursosVinculadosRppsTaxaAdministracao_b: recursosVinculadosRppsTaxaAdministracao_b,
        recursosVinculadosRppsTaxaAdministracao_c: recursosVinculadosRppsTaxaAdministracao_c,
        recursosVinculadosRppsTaxaAdministracao_d: recursosVinculadosRppsTaxaAdministracao_d,
        recursosVinculadosRppsTaxaAdministracao_e: recursosVinculadosRppsTaxaAdministracao_e,
        recursosVinculadosRppsTaxaAdministracao_g: recursosVinculadosRppsTaxaAdministracao_g,
        recursosVinculadosRppsTaxaAdministracao_h: recursosVinculadosRppsTaxaAdministracao_h,
        recursosVinculadosRppsTaxaAdministracao_i: recursosVinculadosRppsTaxaAdministracao_i,
        recursosVinculadosRppsFundoReparticao_a: recursosVinculadosRppsFundoReparticao_a,
        recursosVinculadosRppsFundoReparticao_b: recursosVinculadosRppsFundoReparticao_b,
        recursosVinculadosRppsFundoReparticao_c: recursosVinculadosRppsFundoReparticao_c,
        recursosVinculadosRppsFundoReparticao_d: recursosVinculadosRppsFundoReparticao_d,
        recursosVinculadosRppsFundoReparticao_e: recursosVinculadosRppsFundoReparticao_e,
        recursosVinculadosRppsFundoReparticao_g: recursosVinculadosRppsFundoReparticao_g,
        recursosVinculadosRppsFundoReparticao_h: recursosVinculadosRppsFundoReparticao_h,
        recursosVinculadosRppsFundoReparticao_i: recursosVinculadosRppsFundoReparticao_i,
        recursosVinculadosRppsFundoCapitalizacao2_a: recursosVinculadosRppsFundoCapitalizacao2_a,
        recursosVinculadosRppsFundoCapitalizacao2_b: recursosVinculadosRppsFundoCapitalizacao2_b,
        recursosVinculadosRppsFundoCapitalizacao2_c: recursosVinculadosRppsFundoCapitalizacao2_c,
        recursosVinculadosRppsFundoCapitalizacao2_d: recursosVinculadosRppsFundoCapitalizacao2_d,
        recursosVinculadosRppsFundoCapitalizacao2_e: recursosVinculadosRppsFundoCapitalizacao2_e,
        recursosVinculadosRppsFundoCapitalizacao2_g: recursosVinculadosRppsFundoCapitalizacao2_g,
        recursosVinculadosRppsFundoCapitalizacao2_h: recursosVinculadosRppsFundoCapitalizacao2_h,
        recursosVinculadosRppsFundoCapitalizacao2_i: recursosVinculadosRppsFundoCapitalizacao2_i,
        recursosVinculadosFundosExcetoEduSauAssPrev_a: recursosVinculadosFundosExcetoEduSauAssPrev_a,
        recursosVinculadosFundosExcetoEduSauAssPrev_b: recursosVinculadosFundosExcetoEduSauAssPrev_b,
        recursosVinculadosFundosExcetoEduSauAssPrev_c: recursosVinculadosFundosExcetoEduSauAssPrev_c,
        recursosVinculadosFundosExcetoEduSauAssPrev_d: recursosVinculadosFundosExcetoEduSauAssPrev_d,
        recursosVinculadosFundosExcetoEduSauAssPrev_e: recursosVinculadosFundosExcetoEduSauAssPrev_e,
        recursosVinculadosFundosExcetoEduSauAssPrev_g: recursosVinculadosFundosExcetoEduSauAssPrev_g,
        recursosVinculadosFundosExcetoEduSauAssPrev_h: recursosVinculadosFundosExcetoEduSauAssPrev_h,
        recursosVinculadosFundosExcetoEduSauAssPrev_i: recursosVinculadosFundosExcetoEduSauAssPrev_i,
        outrasVinculacoesLegais_a: outrasVinculacoesLegais_a,
        outrasVinculacoesLegais_b: outrasVinculacoesLegais_b,
        outrasVinculacoesLegais_c: outrasVinculacoesLegais_c,
        outrasVinculacoesLegais_d: outrasVinculacoesLegais_d,
        outrasVinculacoesLegais_e: outrasVinculacoesLegais_e,
        outrasVinculacoesLegais_g: outrasVinculacoesLegais_g,
        outrasVinculacoesLegais_h: outrasVinculacoesLegais_h,
        outrasVinculacoesLegais_i: outrasVinculacoesLegais_i,
        demaisVinculacoesLegais_a: demaisVinculacoesLegais_a,
        demaisVinculacoesLegais_b: demaisVinculacoesLegais_b,
        demaisVinculacoesLegais_c: demaisVinculacoesLegais_c,
        demaisVinculacoesLegais_d: demaisVinculacoesLegais_d,
        demaisVinculacoesLegais_e: demaisVinculacoesLegais_e,
        demaisVinculacoesLegais_g: demaisVinculacoesLegais_g,
        demaisVinculacoesLegais_h: demaisVinculacoesLegais_h,
        demaisVinculacoesLegais_i: demaisVinculacoesLegais_i,
        outrasVinculacoesDecorrentesTransf_a: outrasVinculacoesDecorrentesTransf_a,
        outrasVinculacoesDecorrentesTransf_b: outrasVinculacoesDecorrentesTransf_b,
        outrasVinculacoesDecorrentesTransf_c: outrasVinculacoesDecorrentesTransf_c,
        outrasVinculacoesDecorrentesTransf_d: outrasVinculacoesDecorrentesTransf_d,
        outrasVinculacoesDecorrentesTransf_e: outrasVinculacoesDecorrentesTransf_e,
        outrasVinculacoesDecorrentesTransf_g: outrasVinculacoesDecorrentesTransf_g,
        outrasVinculacoesDecorrentesTransf_h: outrasVinculacoesDecorrentesTransf_h,
        outrasVinculacoesDecorrentesTransf_i: outrasVinculacoesDecorrentesTransf_i,
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_a: transfConveniosInstrumentosCongeneresExcetoEduSauAss_a,
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_b: transfConveniosInstrumentosCongeneresExcetoEduSauAss_b,
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_c: transfConveniosInstrumentosCongeneresExcetoEduSauAss_c,
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_d: transfConveniosInstrumentosCongeneresExcetoEduSauAss_d,
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_e: transfConveniosInstrumentosCongeneresExcetoEduSauAss_e,
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_g: transfConveniosInstrumentosCongeneresExcetoEduSauAss_g,
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_h: transfConveniosInstrumentosCongeneresExcetoEduSauAss_h,
        transfConveniosInstrumentosCongeneresExcetoEduSauAss_i: transfConveniosInstrumentosCongeneresExcetoEduSauAss_i,
        demaisVinculacoesDecorrentesTransferencia_a: demaisVinculacoesDecorrentesTransferencia_a,
        demaisVinculacoesDecorrentesTransferencia_b: demaisVinculacoesDecorrentesTransferencia_b,
        demaisVinculacoesDecorrentesTransferencia_c: demaisVinculacoesDecorrentesTransferencia_c,
        demaisVinculacoesDecorrentesTransferencia_d: demaisVinculacoesDecorrentesTransferencia_d,
        demaisVinculacoesDecorrentesTransferencia_e: demaisVinculacoesDecorrentesTransferencia_e,
        demaisVinculacoesDecorrentesTransferencia_g: demaisVinculacoesDecorrentesTransferencia_g,
        demaisVinculacoesDecorrentesTransferencia_h: demaisVinculacoesDecorrentesTransferencia_h,
        demaisVinculacoesDecorrentesTransferencia_i: demaisVinculacoesDecorrentesTransferencia_i,
        recursosVinculadosPrevidenciaSocialExcetoRPPS_a: recursosVinculadosPrevidenciaSocialExcetoRPPS_a,
        recursosVinculadosPrevidenciaSocialExcetoRPPS_b: recursosVinculadosPrevidenciaSocialExcetoRPPS_b,
        recursosVinculadosPrevidenciaSocialExcetoRPPS_c: recursosVinculadosPrevidenciaSocialExcetoRPPS_c,
        recursosVinculadosPrevidenciaSocialExcetoRPPS_d: recursosVinculadosPrevidenciaSocialExcetoRPPS_d,
        recursosVinculadosPrevidenciaSocialExcetoRPPS_e: recursosVinculadosPrevidenciaSocialExcetoRPPS_e,
        recursosVinculadosPrevidenciaSocialExcetoRPPS_g: recursosVinculadosPrevidenciaSocialExcetoRPPS_g,
        recursosVinculadosPrevidenciaSocialExcetoRPPS_h: recursosVinculadosPrevidenciaSocialExcetoRPPS_h,
        recursosVinculadosPrevidenciaSocialExcetoRPPS_i: recursosVinculadosPrevidenciaSocialExcetoRPPS_i,
        transFundoRecursosSus_a: transFundoRecursosSus_a,
        transFundoRecursosSus_b: transFundoRecursosSus_b,
        transFundoRecursosSus_c: transFundoRecursosSus_c,
        transFundoRecursosSus_d: transFundoRecursosSus_d,
        transFundoRecursosSus_e: transFundoRecursosSus_e,
        transFundoRecursosSus_g: transFundoRecursosSus_g,
        transFundoRecursosSus_h:transFundoRecursosSus_h,
        transFundoRecursosSus_i: transFundoRecursosSus_i,
        recursosVinculadosEducacao_a: recursosVinculadosEducacao_a,
        recursosVinculadosEducacao_b: recursosVinculadosEducacao_b,
        recursosVinculadosEducacao_c: recursosVinculadosEducacao_c,
        recursosVinculadosEducacao_d: recursosVinculadosEducacao_d,
        recursosVinculadosEducacao_e: recursosVinculadosEducacao_e,
        recursosVinculadosEducacao_g: recursosVinculadosEducacao_g,
        recursosVinculadosEducacao_h: recursosVinculadosEducacao_h,
        recursosVinculadosEducacao_i: recursosVinculadosEducacao_i,
        recursosVinculadosSaude_a: recursosVinculadosSaude_a,
        recursosVinculadosSaude_b: recursosVinculadosSaude_b,
        recursosVinculadosSaude_c: recursosVinculadosSaude_c,
        recursosVinculadosSaude_d: recursosVinculadosSaude_d,
        recursosVinculadosSaude_e: recursosVinculadosSaude_e,
        recursosVinculadosSaude_g: recursosVinculadosSaude_g,
        recursosVinculadosSaude_h: recursosVinculadosSaude_h,
        recursosVinculadosSaude_i: recursosVinculadosSaude_i,
        recursosVinculadosEducacao_a: recursosVinculadosEducacao_a,
        transferenciaFundeb_a: transferenciaFundeb_a,
        outrosRecursosEducacao_a: outrosRecursosEducacao_a,
        outrosRecursosSaude_a: outrosRecursosSaude_a,
        destinadosAssistenciaSocial_a: destinadosAssistenciaSocial_a,
        operacoesCreditoExcetoSaude_a: operacoesCreditoExcetoSaude_a,
        alienacaoBensAtivos_a: alienacaoBensAtivos_a,
        recursosExtraorcamentarios_a: recursosExtraorcamentarios_a,
        recursosNaoVinculadosImpostos_a: recursosNaoVinculadosImpostos_a,
        recursosOrdinarios_a: recursosOrdinarios_a,
        recursosVinculadosEducacao_b: recursosVinculadosEducacao_b,
        transferenciaFundeb_b: transferenciaFundeb_b,
        outrosRecursosEducacao_b: outrosRecursosEducacao_b,
        outrosRecursosSaude_b: outrosRecursosSaude_b,
        destinadosAssistenciaSocial_b: destinadosAssistenciaSocial_b,
        operacoesCreditoExcetoSaude_b: operacoesCreditoExcetoSaude_b,
        alienacaoBensAtivos_b: alienacaoBensAtivos_b,
        recursosExtraorcamentarios_b: recursosExtraorcamentarios_b,
        recursosNaoVinculadosImpostos_b: recursosNaoVinculadosImpostos_b,
        recursosOrdinarios_b: recursosOrdinarios_b,
        recursosVinculadosEducacao_c: recursosVinculadosEducacao_c,
        transferenciaFundeb_c: transferenciaFundeb_c,
        outrosRecursosEducacao_c: outrosRecursosEducacao_c,
        outrosRecursosSaude_c: outrosRecursosSaude_c,
        destinadosAssistenciaSocial_c: destinadosAssistenciaSocial_c,
        operacoesCreditoExcetoSaude_c: operacoesCreditoExcetoSaude_c,
        alienacaoBensAtivos_c: alienacaoBensAtivos_c,
        recursosExtraorcamentarios_c: recursosExtraorcamentarios_c,
        recursosNaoVinculadosImpostos_c: recursosNaoVinculadosImpostos_c,
        recursosOrdinarios_c: recursosOrdinarios_c,
        recursosVinculadosEducacao_d: recursosVinculadosEducacao_d,
        transferenciaFundeb_d: transferenciaFundeb_d,
        outrosRecursosEducacao_d: outrosRecursosEducacao_d,
        outrosRecursosSaude_d: outrosRecursosSaude_d,
        destinadosAssistenciaSocial_d: destinadosAssistenciaSocial_d,
        operacoesCreditoExcetoSaude_d: operacoesCreditoExcetoSaude_d,
        alienacaoBensAtivos_d: alienacaoBensAtivos_d,
        recursosExtraorcamentarios_d: recursosExtraorcamentarios_d,
        recursosNaoVinculadosImpostos_d: recursosNaoVinculadosImpostos_d,
        recursosOrdinarios_d: recursosOrdinarios_d,
        recursosVinculadosEducacao_e: recursosVinculadosEducacao_e,
        transferenciaFundeb_e: transferenciaFundeb_e,
        outrosRecursosEducacao_e: outrosRecursosEducacao_e,
        outrosRecursosSaude_e: outrosRecursosSaude_e,
        destinadosAssistenciaSocial_e: destinadosAssistenciaSocial_e,
        operacoesCreditoExcetoSaude_e: operacoesCreditoExcetoSaude_e,
        alienacaoBensAtivos_e: alienacaoBensAtivos_e,
        recursosExtraorcamentarios_e: recursosExtraorcamentarios_e,
        recursosNaoVinculadosImpostos_e: recursosNaoVinculadosImpostos_e,
        recursosOrdinarios_e: recursosOrdinarios_e,
        recursosVinculadosEducacao_g: recursosVinculadosEducacao_g,
        transferenciaFundeb_g: transferenciaFundeb_g,
        outrosRecursosEducacao_g: outrosRecursosEducacao_g,
        outrosRecursosSaude_g: outrosRecursosSaude_g,
        destinadosAssistenciaSocial_g: destinadosAssistenciaSocial_g,
        operacoesCreditoExcetoSaude_g: operacoesCreditoExcetoSaude_g,
        alienacaoBensAtivos_g: alienacaoBensAtivos_g,
        recursosExtraorcamentarios_g: recursosExtraorcamentarios_g,
        recursosNaoVinculadosImpostos_g: recursosNaoVinculadosImpostos_g,
        recursosOrdinarios_g: recursosOrdinarios_g,
        recursosVinculadosEducacao_h: recursosVinculadosEducacao_h,
        transferenciaFundeb_h: transferenciaFundeb_h,
        outrosRecursosEducacao_h: outrosRecursosEducacao_h,
        outrosRecursosSaude_h: outrosRecursosSaude_h,
        destinadosAssistenciaSocial_h: destinadosAssistenciaSocial_h,
        operacoesCreditoExcetoSaude_h: operacoesCreditoExcetoSaude_h,
        alienacaoBensAtivos_h: alienacaoBensAtivos_h,
        recursosExtraorcamentarios_h: recursosExtraorcamentarios_h,
        recursosNaoVinculadosImpostos_h: recursosNaoVinculadosImpostos_h,
        recursosOrdinarios_h: recursosOrdinarios_h,
        recursosVinculadosEducacao_i: recursosVinculadosEducacao_i,
        transferenciaFundeb_i: transferenciaFundeb_i,
        outrosRecursosEducacao_i: outrosRecursosEducacao_i,
        outrosRecursosSaude_i: outrosRecursosSaude_i,
        destinadosAssistenciaSocial_i: destinadosAssistenciaSocial_i,
        operacoesCreditoExcetoSaude_i: operacoesCreditoExcetoSaude_i,
        alienacaoBensAtivos_i: alienacaoBensAtivos_i,
        recursosExtraorcamentarios_i: recursosExtraorcamentarios_i,
        recursosNaoVinculadosImpostos_i: recursosNaoVinculadosImpostos_i, 
        recursosOrdinarios_i: recursosOrdinarios_i,
        totalRecursosVinculados_a: totalRecursosVinculados_a,
        totalRecursosVinculados_b: totalRecursosVinculados_b,
        totalRecursosVinculados_c: totalRecursosVinculados_c,
        totalRecursosVinculados_d: totalRecursosVinculados_d,
        totalRecursosVinculados_e: totalRecursosVinculados_e,
        totalRecursosVinculados_g: totalRecursosVinculados_g,
        totalRecursosVinculados_h: totalRecursosVinculados_h,
        totalRecursosVinculados_i: totalRecursosVinculados_i,
        totalGeral_a: totalGeral_a,
        totalGeral_b: totalGeral_b,
        totalGeral_c: totalGeral_c,
        totalGeral_d: totalGeral_d,
        totalGeral_e: totalGeral_e,
        totalGeral_f: totalGeral_f,
        totalGeral_g: totalGeral_g,
        totalGeral_h: totalGeral_h,
        totalGeral_i: totalGeral_i,
        transferenciasVoluntarias_a: transferenciasVoluntarias_a,
        transferenciasVoluntarias_b: transferenciasVoluntarias_b,
        transferenciasVoluntarias_c: transferenciasVoluntarias_c,
        transferenciasVoluntarias_d: transferenciasVoluntarias_d,
        transferenciasVoluntarias_e: transferenciasVoluntarias_e,
        transferenciasVoluntarias_g: transferenciasVoluntarias_g,
        transferenciasVoluntarias_h: transferenciasVoluntarias_h,
        transferenciasVoluntarias_i: transferenciasVoluntarias_i,
        contratosRateio_a: contratosRateio_a,
        contratosRateio_b: contratosRateio_b,
        contratosRateio_c: contratosRateio_c,
        contratosRateio_d: contratosRateio_d,
        contratosRateio_e: contratosRateio_e,
        contratosRateio_g: contratosRateio_g,
        contratosRateio_h: contratosRateio_h,
        contratosRateio_i: contratosRateio_i,
        transferenciasProgramas_a: transferenciasProgramas_a,
        transferenciasProgramas_b: transferenciasProgramas_b,
        transferenciasProgramas_c: transferenciasProgramas_c,
        transferenciasProgramas_d: transferenciasProgramas_d,
        transferenciasProgramas_e: transferenciasProgramas_e,
        transferenciasProgramas_g: transferenciasProgramas_g,
        transferenciasProgramas_h: transferenciasProgramas_h,
        transferenciasProgramas_i: transferenciasProgramas_i,
        antecipacaoReceitaOrc_a: antecipacaoReceitaOrc_a,
        antecipacaoReceitaOrc_b: antecipacaoReceitaOrc_b,
        antecipacaoReceitaOrc_c: antecipacaoReceitaOrc_c,
        antecipacaoReceitaOrc_d: antecipacaoReceitaOrc_d,
        antecipacaoReceitaOrc_e: antecipacaoReceitaOrc_e,
        antecipacaoReceitaOrc_g: antecipacaoReceitaOrc_g,
        antecipacaoReceitaOrc_h: antecipacaoReceitaOrc_h,
        antecipacaoReceitaOrc_i: antecipacaoReceitaOrc_i,
        emendasIndividuais_a: emendasIndividuais_a,
        emendasIndividuais_b: emendasIndividuais_b,
        emendasIndividuais_c: emendasIndividuais_c,
        emendasIndividuais_d: emendasIndividuais_d,
        emendasIndividuais_e: emendasIndividuais_e,
        emendasIndividuais_g: emendasIndividuais_g,
        emendasIndividuais_h: emendasIndividuais_h,
        emendasIndividuais_i: emendasIndividuais_i,
        apoioMunicipios_a: apoioMunicipios_a,
        apoioMunicipios_b: apoioMunicipios_b,
        apoioMunicipios_c: apoioMunicipios_c,
        apoioMunicipios_d: apoioMunicipios_d,
        apoioMunicipios_e: apoioMunicipios_e,
        apoioMunicipios_g: apoioMunicipios_g,
        apoioMunicipios_h: apoioMunicipios_h,
        apoioMunicipios_i: apoioMunicipios_i,
        cessaoOnerosa_a: cessaoOnerosa_a,
        cessaoOnerosa_b: cessaoOnerosa_b,
        cessaoOnerosa_c: cessaoOnerosa_c,
        cessaoOnerosa_d: cessaoOnerosa_d,
        cessaoOnerosa_e: cessaoOnerosa_e,
        cessaoOnerosa_g: cessaoOnerosa_g,
        cessaoOnerosa_h: cessaoOnerosa_h,
        cessaoOnerosa_i: cessaoOnerosa_i,
        valoresRestituiveis_a: valoresRestituiveis_a,
        valoresRestituiveis_b: valoresRestituiveis_b,
        valoresRestituiveis_c: valoresRestituiveis_c,
        valoresRestituiveis_d: valoresRestituiveis_d,
        valoresRestituiveis_e: valoresRestituiveis_e,
        valoresRestituiveis_g: valoresRestituiveis_g,
        valoresRestituiveis_h: valoresRestituiveis_h,
        valoresRestituiveis_i: valoresRestituiveis_i,
        outrasOrigens_a: outrasOrigens_a,
        outrasOrigens_b: outrasOrigens_b,
        outrasOrigens_c: outrasOrigens_c,
        outrasOrigens_d: outrasOrigens_d,
        outrasOrigens_e: outrasOrigens_e,
        outrasOrigens_g: outrasOrigens_g,
        outrasOrigens_h: outrasOrigens_h,
        outrasOrigens_i: outrasOrigens_i,
        ehLegislativo: ehLegislativo,
        ehExecutivo: ehExecutivo,
        ehConsorcio: ehConsorcio,
        dataAtual: dataAtual,
        uf: uf,
        listaAssinaturas : listaAssinaturas
    ]
}

if(ehLegislativo && uf != "PR") {

    componente = importar "componente_rgf_anexo5_2024_legislativo";
    dadosComponenteLeg = componente.listaDadosRelatorio(exercicio: exercicio, mes: mes, poder: poder, listaEntidadeLegislativo: listaEntidadeLegislativo, mostraLog: mostraLog);

    percorrer(dadosComponenteLeg){ dadosComponenteLeg ->
        leg_recursosVinculadosPrevidenciaSocial_a = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosPrevidenciaSocial_a,2);
        leg_recursosVinculadosPrevidenciaSocial_b = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosPrevidenciaSocial_b,2);
        leg_recursosVinculadosPrevidenciaSocial_c = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosPrevidenciaSocial_c,2);
        leg_recursosVinculadosPrevidenciaSocial_d = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosPrevidenciaSocial_d,2);
        leg_recursosVinculadosPrevidenciaSocial_e = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosPrevidenciaSocial_e,2);
        leg_recursosVinculadosPrevidenciaSocial_f = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosPrevidenciaSocial_f,2);
        leg_recursosVinculadosPrevidenciaSocial_g = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosPrevidenciaSocial_g,2);
        leg_recursosVinculadosPrevidenciaSocial_h = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosPrevidenciaSocial_h,2);
        leg_recursosVinculadosFundos_a = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosFundos_a,2);
        leg_recursosVinculadosFundos_b = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosFundos_b,2);
        leg_recursosVinculadosFundos_c = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosFundos_c,2);
        leg_recursosVinculadosFundos_d = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosFundos_d,2);
        leg_recursosVinculadosFundos_e = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosFundos_e,2);
        leg_recursosVinculadosFundos_f = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosFundos_f,2);
        leg_recursosVinculadosFundos_g = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosFundos_g,2);
        leg_recursosVinculadosFundos_h = Numeros.arredonda(dadosComponenteLeg.leg_recursosVinculadosFundos_h,2);
        leg_recursosExtraorcamentariosVinculadosPrecatorios_a = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosPrecatorios_a,2);
        leg_recursosExtraorcamentariosVinculadosPrecatorios_b = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosPrecatorios_b,2);
        leg_recursosExtraorcamentariosVinculadosPrecatorios_c = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosPrecatorios_c,2);
        leg_recursosExtraorcamentariosVinculadosPrecatorios_d = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosPrecatorios_d,2);
        leg_recursosExtraorcamentariosVinculadosPrecatorios_e = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosPrecatorios_e,2);
        leg_recursosExtraorcamentariosVinculadosPrecatorios_f = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosPrecatorios_f,2);
        leg_recursosExtraorcamentariosVinculadosPrecatorios_g = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosPrecatorios_g,2);
        leg_recursosExtraorcamentariosVinculadosPrecatorios_h = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosPrecatorios_h,2);
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_a = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_a,2);
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_b = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_b,2);
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_c = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_c,2);
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_d = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_d,2);
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_e = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_e,2);
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_f = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_f,2);
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_g = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_g,2);
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_h = Numeros.arredonda(dadosComponenteLeg.leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_h,2);
        leg_outrosRecursosExtraorcamentarios_a = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosExtraorcamentarios_a,2);
        leg_outrosRecursosExtraorcamentarios_b = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosExtraorcamentarios_b,2);
        leg_outrosRecursosExtraorcamentarios_c = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosExtraorcamentarios_c,2);
        leg_outrosRecursosExtraorcamentarios_d = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosExtraorcamentarios_d,2);
        leg_outrosRecursosExtraorcamentarios_e = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosExtraorcamentarios_e,2);
        leg_outrosRecursosExtraorcamentarios_f = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosExtraorcamentarios_f,2);
        leg_outrosRecursosExtraorcamentarios_g = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosExtraorcamentarios_g,2);
        leg_outrosRecursosExtraorcamentarios_h = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosExtraorcamentarios_h,2);
        leg_operacoesDeCredito_a = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_a,2);
        leg_alienacaoBensAtivos_a = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_a,2);
        leg_outrosRecursosVinculados_a = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_a,2);
        leg_recursosOrdinarios_a = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_a,2);
        leg_operacoesDeCredito_b = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_b,2);
        leg_alienacaoBensAtivos_b = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_b,2);
        leg_outrosRecursosVinculados_b = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_b,2);
        leg_recursosOrdinarios_b = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_b,2);
        leg_operacoesDeCredito_c = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_c,2);
        leg_alienacaoBensAtivos_c = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_c,2);
        leg_outrosRecursosVinculados_c = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_c,2);
        leg_recursosOrdinarios_c = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_c,2);
        leg_operacoesDeCredito_d = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_d,2);
        leg_alienacaoBensAtivos_d = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_d,2);
        leg_outrosRecursosVinculados_d = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_d,2);
        leg_recursosOrdinarios_d = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_d,2);
        leg_operacoesDeCredito_e = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_e,2);
        leg_alienacaoBensAtivos_e = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_e,2);
        leg_outrosRecursosVinculados_e = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_e,2);
        leg_recursosOrdinarios_e = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_e,2);
        leg_operacoesDeCredito_f = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_f, 2);
        leg_alienacaoBensAtivos_f = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_f,2);
        leg_outrosRecursosVinculados_f = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_f,2);
        leg_recursosOrdinarios_f = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_f,2);
        leg_operacoesDeCredito_g = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_g,2);
        leg_alienacaoBensAtivos_g = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_g,2);
        leg_outrosRecursosVinculados_g = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_g,2);
        leg_recursosOrdinarios_g = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_g,2);
        leg_operacoesDeCredito_h = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_h,2);
        leg_alienacaoBensAtivos_h = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_h,2);
        leg_outrosRecursosVinculados_h = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_h,2);
        leg_recursosOrdinarios_h = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_h,2);
        leg_totalRecursosVinculados_a = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_a,2);
        leg_totalRecursosVinculados_b = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_b,2);
        leg_totalRecursosVinculados_c = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_c,2);
        leg_totalRecursosVinculados_d = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_d,2);
        leg_totalRecursosVinculados_e = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_e,2);
        leg_totalRecursosVinculados_f = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_f,2);
        leg_totalRecursosVinculados_g = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_g,2);
        leg_totalRecursosVinculados_h = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_h,2);
        leg_totalGeral_a = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_a,2);
        leg_totalGeral_b = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_b,2);
        leg_totalGeral_c = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_c,2);
        leg_totalGeral_d = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_d,2);
        leg_totalGeral_e = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_e,2);
        leg_totalGeral_f = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_f,2);
        leg_totalGeral_g = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_g,2);
        leg_totalGeral_h = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_h,2);
    }

    objFonteDados = [
        leg_recursosVinculadosPrevidenciaSocial_a: leg_recursosVinculadosPrevidenciaSocial_a,
        leg_recursosVinculadosPrevidenciaSocial_b: leg_recursosVinculadosPrevidenciaSocial_b,
        leg_recursosVinculadosPrevidenciaSocial_c: leg_recursosVinculadosPrevidenciaSocial_c,
        leg_recursosVinculadosPrevidenciaSocial_d: leg_recursosVinculadosPrevidenciaSocial_d,
        leg_recursosVinculadosPrevidenciaSocial_e: leg_recursosVinculadosPrevidenciaSocial_e,
        leg_recursosVinculadosPrevidenciaSocial_f: leg_recursosVinculadosPrevidenciaSocial_f,
        leg_recursosVinculadosPrevidenciaSocial_g: leg_recursosVinculadosPrevidenciaSocial_g,
        leg_recursosVinculadosPrevidenciaSocial_h: leg_recursosVinculadosPrevidenciaSocial_h,
        leg_recursosVinculadosFundos_a: leg_recursosVinculadosFundos_a,
        leg_recursosVinculadosFundos_b: leg_recursosVinculadosFundos_b,
        leg_recursosVinculadosFundos_c: leg_recursosVinculadosFundos_c,
        leg_recursosVinculadosFundos_d: leg_recursosVinculadosFundos_d,
        leg_recursosVinculadosFundos_e: leg_recursosVinculadosFundos_e,
        leg_recursosVinculadosFundos_f: leg_recursosVinculadosFundos_f,
        leg_recursosVinculadosFundos_g: leg_recursosVinculadosFundos_g,
        leg_recursosVinculadosFundos_h: leg_recursosVinculadosFundos_h,
        leg_recursosExtraorcamentariosVinculadosPrecatorios_a: leg_recursosExtraorcamentariosVinculadosPrecatorios_a,
        leg_recursosExtraorcamentariosVinculadosPrecatorios_b: leg_recursosExtraorcamentariosVinculadosPrecatorios_b,
        leg_recursosExtraorcamentariosVinculadosPrecatorios_c: leg_recursosExtraorcamentariosVinculadosPrecatorios_c,
        leg_recursosExtraorcamentariosVinculadosPrecatorios_d: leg_recursosExtraorcamentariosVinculadosPrecatorios_d,
        leg_recursosExtraorcamentariosVinculadosPrecatorios_e: leg_recursosExtraorcamentariosVinculadosPrecatorios_e,
        leg_recursosExtraorcamentariosVinculadosPrecatorios_f: leg_recursosExtraorcamentariosVinculadosPrecatorios_f,
        leg_recursosExtraorcamentariosVinculadosPrecatorios_g: leg_recursosExtraorcamentariosVinculadosPrecatorios_g,
        leg_recursosExtraorcamentariosVinculadosPrecatorios_h: leg_recursosExtraorcamentariosVinculadosPrecatorios_h,
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_a: leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_a,
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_b: leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_b,
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_c: leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_c,
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_d: leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_d,
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_e: leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_e,
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_f: leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_f,
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_g: leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_g,
        leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_h: leg_recursosExtraorcamentariosVinculadosDepositosJuriciais_h,
        leg_outrosRecursosExtraorcamentarios_a: leg_outrosRecursosExtraorcamentarios_a,
        leg_outrosRecursosExtraorcamentarios_b: leg_outrosRecursosExtraorcamentarios_b,
        leg_outrosRecursosExtraorcamentarios_c: leg_outrosRecursosExtraorcamentarios_c,
        leg_outrosRecursosExtraorcamentarios_d: leg_outrosRecursosExtraorcamentarios_d,
        leg_outrosRecursosExtraorcamentarios_e: leg_outrosRecursosExtraorcamentarios_e,
        leg_outrosRecursosExtraorcamentarios_f: leg_outrosRecursosExtraorcamentarios_f,
        leg_outrosRecursosExtraorcamentarios_g: leg_outrosRecursosExtraorcamentarios_g,
        leg_outrosRecursosExtraorcamentarios_h: leg_outrosRecursosExtraorcamentarios_h,
        leg_operacoesDeCredito_a: leg_operacoesDeCredito_a,
        leg_alienacaoBensAtivos_a: leg_alienacaoBensAtivos_a,
        leg_outrosRecursosVinculados_a: leg_outrosRecursosVinculados_a,
        leg_recursosOrdinarios_a: leg_recursosOrdinarios_a,
        leg_operacoesDeCredito_b: leg_operacoesDeCredito_b,
        leg_alienacaoBensAtivos_b: leg_alienacaoBensAtivos_b,
        leg_outrosRecursosVinculados_b: leg_outrosRecursosVinculados_b,
        leg_recursosOrdinarios_b: leg_recursosOrdinarios_b,
        leg_operacoesDeCredito_c: leg_operacoesDeCredito_c,
        leg_alienacaoBensAtivos_c: leg_alienacaoBensAtivos_c,
        leg_outrosRecursosVinculados_c: leg_outrosRecursosVinculados_c,
        leg_recursosOrdinarios_c: leg_recursosOrdinarios_c,
        leg_operacoesDeCredito_d: leg_operacoesDeCredito_d,
        leg_alienacaoBensAtivos_d: leg_alienacaoBensAtivos_d,
        leg_outrosRecursosVinculados_d: leg_outrosRecursosVinculados_d,
        leg_recursosOrdinarios_d: leg_recursosOrdinarios_d,
        leg_operacoesDeCredito_e: leg_operacoesDeCredito_e,
        leg_alienacaoBensAtivos_e: leg_alienacaoBensAtivos_e,
        leg_outrosRecursosVinculados_e: leg_outrosRecursosVinculados_e,
        leg_recursosOrdinarios_e: leg_recursosOrdinarios_e,
        leg_operacoesDeCredito_f: leg_operacoesDeCredito_f, 
        leg_alienacaoBensAtivos_f: leg_alienacaoBensAtivos_f,
        leg_outrosRecursosVinculados_f: leg_outrosRecursosVinculados_f,
        leg_recursosOrdinarios_f: leg_recursosOrdinarios_f,
        leg_operacoesDeCredito_g: leg_operacoesDeCredito_g,
        leg_alienacaoBensAtivos_g: leg_alienacaoBensAtivos_g,
        leg_outrosRecursosVinculados_g: leg_outrosRecursosVinculados_g,
        leg_recursosOrdinarios_g: leg_recursosOrdinarios_g,
        leg_operacoesDeCredito_h: leg_operacoesDeCredito_h,
        leg_alienacaoBensAtivos_h: leg_alienacaoBensAtivos_h,
        leg_outrosRecursosVinculados_h: leg_outrosRecursosVinculados_h,
        leg_recursosOrdinarios_h: leg_recursosOrdinarios_h,
        leg_totalRecursosVinculados_a: leg_totalRecursosVinculados_a,
        leg_totalRecursosVinculados_b: leg_totalRecursosVinculados_b,
        leg_totalRecursosVinculados_c: leg_totalRecursosVinculados_c,
        leg_totalRecursosVinculados_d: leg_totalRecursosVinculados_d,
        leg_totalRecursosVinculados_e: leg_totalRecursosVinculados_e,
        leg_totalRecursosVinculados_f: leg_totalRecursosVinculados_f,
        leg_totalRecursosVinculados_g: leg_totalRecursosVinculados_g,
        leg_totalRecursosVinculados_h: leg_totalRecursosVinculados_h,
        leg_totalGeral_a: leg_totalGeral_a,
        leg_totalGeral_b: leg_totalGeral_b,
        leg_totalGeral_c: leg_totalGeral_c,
        leg_totalGeral_d: leg_totalGeral_d,
        leg_totalGeral_e: leg_totalGeral_e,
        leg_totalGeral_f: leg_totalGeral_f,
        leg_totalGeral_g: leg_totalGeral_g,
        leg_totalGeral_h: leg_totalGeral_h,
        ehLegislativo: ehLegislativo,
        ehExecutivo: ehExecutivo,
        ehConsorcio: ehConsorcio,
        dataAtual: dataAtual,
        uf: uf,
        listaAssinaturas : listaAssinaturas
    ]
}

if(ehConsorcio){

    componente = importar "componente_rgf_anexo5_2024_consorcio";
    dadosComponenteCon = componente.listaDadosRelatorio(exercicio: exercicio, mes: mes, poder: poder, listaEntidadeConsorcio: listaEntidadeConsorcio, mostraLog: mostraLog);

    percorrer(dadosComponenteCon){ dadosComponenteCon ->
    con_recursosExtraorcamentarios_a = Numeros.arredonda(dadosComponenteCon.con_recursosExtraorcamentarios_a,2);
    con_recursosExtraorcamentarios_b = Numeros.arredonda(dadosComponenteCon.con_recursosExtraorcamentarios_b,2);
    con_recursosExtraorcamentarios_c = Numeros.arredonda(dadosComponenteCon.con_recursosExtraorcamentarios_c,2);
    con_recursosExtraorcamentarios_d = Numeros.arredonda(dadosComponenteCon.con_recursosExtraorcamentarios_d,2);
    con_recursosExtraorcamentarios_e = Numeros.arredonda(dadosComponenteCon.con_recursosExtraorcamentarios_e,2);
    con_recursosExtraorcamentarios_f = Numeros.arredonda(dadosComponenteCon.con_recursosExtraorcamentarios_f,2);
    con_recursosExtraorcamentarios_g = Numeros.arredonda(dadosComponenteCon.con_recursosExtraorcamentarios_g,2);
    con_recursosExtraorcamentarios_h = Numeros.arredonda(dadosComponenteCon.con_recursosExtraorcamentarios_h,2);
    con_outrasVinculacoesLegais_a = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesLegais_a,2);
    con_outrasVinculacoesLegais_b = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesLegais_b,2);
    con_outrasVinculacoesLegais_c = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesLegais_c,2);
    con_outrasVinculacoesLegais_d = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesLegais_d,2);
    con_outrasVinculacoesLegais_e = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesLegais_e,2);
    con_outrasVinculacoesLegais_f = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesLegais_f,2);
    con_outrasVinculacoesLegais_g = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesLegais_g,2);
    con_outrasVinculacoesLegais_h = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesLegais_h,2);
    con_recursosVinculadosFundosExcetoEduSauAssPrev_a = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosFundosExcetoEduSauAssPrev_a,2);
    con_recursosVinculadosFundosExcetoEduSauAssPrev_b = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosFundosExcetoEduSauAssPrev_b,2);
    con_recursosVinculadosFundosExcetoEduSauAssPrev_c = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosFundosExcetoEduSauAssPrev_c,2);
    con_recursosVinculadosFundosExcetoEduSauAssPrev_d = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosFundosExcetoEduSauAssPrev_d,2);
    con_recursosVinculadosFundosExcetoEduSauAssPrev_e = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosFundosExcetoEduSauAssPrev_e,2);
    con_recursosVinculadosFundosExcetoEduSauAssPrev_f = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosFundosExcetoEduSauAssPrev_f,2);
    con_recursosVinculadosFundosExcetoEduSauAssPrev_g = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosFundosExcetoEduSauAssPrev_g,2);
    con_recursosVinculadosFundosExcetoEduSauAssPrev_h = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosFundosExcetoEduSauAssPrev_h,2);
    con_demaisVinculacoesLegais_a = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesLegais_a,2);
    con_demaisVinculacoesLegais_b = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesLegais_b,2);
    con_demaisVinculacoesLegais_c = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesLegais_c,2);
    con_demaisVinculacoesLegais_d = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesLegais_d,2);
    con_demaisVinculacoesLegais_e = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesLegais_e,2);
    con_demaisVinculacoesLegais_f = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesLegais_f,2);
    con_demaisVinculacoesLegais_g = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesLegais_g,2);
    con_demaisVinculacoesLegais_h = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesLegais_h,2);
    con_outrasVinculacoesDecorrentesTransferencias_a = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesDecorrentesTransferencias_a,2);
    con_outrasVinculacoesDecorrentesTransferencias_b = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesDecorrentesTransferencias_b,2);
    con_outrasVinculacoesDecorrentesTransferencias_c = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesDecorrentesTransferencias_c,2);
    con_outrasVinculacoesDecorrentesTransferencias_d = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesDecorrentesTransferencias_d,2);
    con_outrasVinculacoesDecorrentesTransferencias_e = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesDecorrentesTransferencias_e,2);
    con_outrasVinculacoesDecorrentesTransferencias_f = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesDecorrentesTransferencias_f,2);
    con_outrasVinculacoesDecorrentesTransferencias_g = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesDecorrentesTransferencias_g,2);
    con_outrasVinculacoesDecorrentesTransferencias_h = Numeros.arredonda(dadosComponenteCon.con_outrasVinculacoesDecorrentesTransferencias_h,2);
    con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_a = Numeros.arredonda(dadosComponenteCon.con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_a,2);
    con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_b = Numeros.arredonda(dadosComponenteCon.con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_b,2);
    con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_c = Numeros.arredonda(dadosComponenteCon.con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_c,2);
    con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_d = Numeros.arredonda(dadosComponenteCon.con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_d,2);
    con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_e = Numeros.arredonda(dadosComponenteCon.con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_e,2);
    con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_f = Numeros.arredonda(dadosComponenteCon.con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_f,2);
    con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_g = Numeros.arredonda(dadosComponenteCon.con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_g,2);
    con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_h = Numeros.arredonda(dadosComponenteCon.con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_h,2);
    con_demaisVinculacoesDecorrentesTransferencias_a = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesDecorrentesTransferencias_a,2);
    con_demaisVinculacoesDecorrentesTransferencias_b = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesDecorrentesTransferencias_b,2);
    con_demaisVinculacoesDecorrentesTransferencias_c = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesDecorrentesTransferencias_c,2);
    con_demaisVinculacoesDecorrentesTransferencias_d = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesDecorrentesTransferencias_d,2);
    con_demaisVinculacoesDecorrentesTransferencias_e = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesDecorrentesTransferencias_e,2);
    con_demaisVinculacoesDecorrentesTransferencias_f = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesDecorrentesTransferencias_f,2);
    con_demaisVinculacoesDecorrentesTransferencias_g = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesDecorrentesTransferencias_g,2);
    con_demaisVinculacoesDecorrentesTransferencias_h = Numeros.arredonda(dadosComponenteCon.con_demaisVinculacoesDecorrentesTransferencias_h,2);
    con_transferenciaFundoRecursosSus_a = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundoRecursosSus_a,2);
    con_transferenciaFundoRecursosSus_b = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundoRecursosSus_b,2);
    con_transferenciaFundoRecursosSus_c = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundoRecursosSus_c,2);
    con_transferenciaFundoRecursosSus_d = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundoRecursosSus_d,2);
    con_transferenciaFundoRecursosSus_e = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundoRecursosSus_e,2);
    con_transferenciaFundoRecursosSus_f = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundoRecursosSus_f,2);
    con_transferenciaFundoRecursosSus_g = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundoRecursosSus_g,2);
    con_transferenciaFundoRecursosSus_h = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundoRecursosSus_h,2);
    con_recursosVinculadosSaude_a = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosSaude_a,2);
    con_recursosVinculadosSaude_b = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosSaude_b,2);
    con_recursosVinculadosSaude_c = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosSaude_c,2);
    con_recursosVinculadosSaude_d = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosSaude_d,2);
    con_recursosVinculadosSaude_e = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosSaude_e,2);
    con_recursosVinculadosSaude_f = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosSaude_f,2);
    con_recursosVinculadosSaude_g = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosSaude_g,2);
    con_recursosVinculadosSaude_h = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosSaude_h,2);
    con_recursosVinculadosEducacao_a = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosEducacao_a,2);
    con_transferenciaFundeb_a = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_a,2);
    con_outrosRecursosEducacao_a = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_a,2);
    con_outrosRecursosSaude_a = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_a,2);
    con_destinadosAssistenciaSocial_a = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_a,2);
    con_operacoesCreditoExcetoSaude_a = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_a,2);
    con_alienacaoBensAtivos_a = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_a,2);
    con_outrosRecursosVinculados_a = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_a,2);
    con_recursosOrdinarios_a = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_a,2);
    con_recursosPropriosConsorcio_a = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_a,2);
    con_recursosVinculadosEducacao_b = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosEducacao_b,2);
    con_transferenciaFundeb_b = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_b,2);
    con_outrosRecursosEducacao_b = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_b,2);
    con_outrosRecursosSaude_b = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_b,2);
    con_destinadosAssistenciaSocial_b = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_b,2);
    con_operacoesCreditoExcetoSaude_b = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_b,2);
    con_alienacaoBensAtivos_b = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_b,2);
    con_outrosRecursosVinculados_b = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_b,2);
    con_recursosOrdinarios_b = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_b,2);
    con_recursosPropriosConsorcio_b = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_b,2);
    con_recursosVinculadosEducacao_c = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosEducacao_c,2);
    con_transferenciaFundeb_c = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_c,2);
    con_outrosRecursosEducacao_c = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_c,2);
    con_outrosRecursosSaude_c = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_c,2);
    con_destinadosAssistenciaSocial_c = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_c,2);
    con_operacoesCreditoExcetoSaude_c = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_c,2);
    con_alienacaoBensAtivos_c = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_c,2);
    con_outrosRecursosVinculados_c = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_c,2);
    con_recursosOrdinarios_c = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_c,2);
    con_recursosPropriosConsorcio_c = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_c,2); 
    con_recursosVinculadosEducacao_d = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosEducacao_d,2);
    con_transferenciaFundeb_d = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_d,2);
    con_outrosRecursosEducacao_d = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_d,2);
    con_outrosRecursosSaude_d = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_d,2);
    con_destinadosAssistenciaSocial_d = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_d,2);
    con_operacoesCreditoExcetoSaude_d = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_d,2);
    con_alienacaoBensAtivos_d = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_d,2);
    con_outrosRecursosVinculados_d = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_d,2);
    con_recursosOrdinarios_d = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_d,2);
    con_recursosPropriosConsorcio_d = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_d,2); 
    con_recursosVinculadosEducacao_e = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosEducacao_e,2);
    con_transferenciaFundeb_e = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_e,2);
    con_outrosRecursosEducacao_e = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_e,2);
    con_outrosRecursosSaude_e = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_e,2);
    con_destinadosAssistenciaSocial_e = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_e,2);
    con_operacoesCreditoExcetoSaude_e = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_e,2);
    con_alienacaoBensAtivos_e = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_e,2);
    con_outrosRecursosVinculados_e = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_e,2);
    con_recursosOrdinarios_e = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_e,2);
    con_recursosPropriosConsorcio_e = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_e,2); 
    con_recursosVinculadosEducacao_f = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosEducacao_f,2); 
    con_transferenciaFundeb_f = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_f,2); 
    con_outrosRecursosEducacao_f = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_f,2); 
    con_outrosRecursosSaude_f = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_f,2); 
    con_destinadosAssistenciaSocial_f = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_f,2); 
    con_operacoesCreditoExcetoSaude_f = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_f,2); 
    con_alienacaoBensAtivos_f = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_f,2); 
    con_outrosRecursosVinculados_f = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_f,2);  
    con_recursosOrdinarios_f = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_f,2);  
    con_recursosPropriosConsorcio_f = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_f,2); 
    con_recursosVinculadosEducacao_g = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosEducacao_g,2);
    con_transferenciaFundeb_g = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_g,2);
    con_outrosRecursosEducacao_g = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_g,2);
    con_outrosRecursosSaude_g = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_g,2);
    con_destinadosAssistenciaSocial_g = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_g,2);
    con_operacoesCreditoExcetoSaude_g = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_g,2);
    con_alienacaoBensAtivos_g = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_g,2);
    con_outrosRecursosVinculados_g = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_g,2);
    con_recursosOrdinarios_g = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_g,2);
    con_recursosPropriosConsorcio_g = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_g,2);
    con_recursosVinculadosEducacao_h = Numeros.arredonda(dadosComponenteCon.con_recursosVinculadosEducacao_h,2);
    con_transferenciaFundeb_h = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_h,2);
    con_outrosRecursosEducacao_h = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_h,2);
    con_outrosRecursosSaude_h = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_h,2);
    con_destinadosAssistenciaSocial_h = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_h,2);
    con_operacoesCreditoExcetoSaude_h = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_h,2);
    con_alienacaoBensAtivos_h = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_h,2);
    con_outrosRecursosVinculados_h = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_h,2);
    con_recursosOrdinarios_h = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_h,2);
    con_recursosPropriosConsorcio_h = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_h,2); 
    con_totalRecursosVinculados_a = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_a,2);
    con_totalRecursosVinculados_b = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_b,2);
    con_totalRecursosVinculados_c = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_c,2);
    con_totalRecursosVinculados_d = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_d,2);
    con_totalRecursosVinculados_e = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_e,2);
    con_totalRecursosVinculados_f = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_f,2);
    con_totalRecursosVinculados_g = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_g,2);
    con_totalRecursosVinculados_h = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_h,2);
    con_totalGeral_a = Numeros.arredonda(dadosComponenteCon.con_totalGeral_a,2);
    con_totalGeral_b = Numeros.arredonda(dadosComponenteCon.con_totalGeral_b,2);
    con_totalGeral_c = Numeros.arredonda(dadosComponenteCon.con_totalGeral_c,2);
    con_totalGeral_d = Numeros.arredonda(dadosComponenteCon.con_totalGeral_d,2);
    con_totalGeral_e = Numeros.arredonda(dadosComponenteCon.con_totalGeral_e,2);
    con_totalGeral_f = Numeros.arredonda(dadosComponenteCon.con_totalGeral_f,2);
    con_totalGeral_g = Numeros.arredonda(dadosComponenteCon.con_totalGeral_g,2);
    con_totalGeral_h = Numeros.arredonda(dadosComponenteCon.con_totalGeral_h,2);
    }

    objFonteDados = [
        con_recursosExtraorcamentarios_a: con_recursosExtraorcamentarios_a,
        con_recursosExtraorcamentarios_b: con_recursosExtraorcamentarios_b,
        con_recursosExtraorcamentarios_c: con_recursosExtraorcamentarios_c,
        con_recursosExtraorcamentarios_d: con_recursosExtraorcamentarios_d,
        con_recursosExtraorcamentarios_e: con_recursosExtraorcamentarios_e,
        con_recursosExtraorcamentarios_f: con_recursosExtraorcamentarios_f,
        con_recursosExtraorcamentarios_g: con_recursosExtraorcamentarios_g,
        con_recursosExtraorcamentarios_h: con_recursosExtraorcamentarios_h,
        con_outrasVinculacoesLegais_a: con_outrasVinculacoesLegais_a,
        con_outrasVinculacoesLegais_b: con_outrasVinculacoesLegais_b,
        con_outrasVinculacoesLegais_c: con_outrasVinculacoesLegais_c,
        con_outrasVinculacoesLegais_d: con_outrasVinculacoesLegais_d,
        con_outrasVinculacoesLegais_e: con_outrasVinculacoesLegais_e,
        con_outrasVinculacoesLegais_f: con_outrasVinculacoesLegais_f,
        con_outrasVinculacoesLegais_g: con_outrasVinculacoesLegais_g,
        con_outrasVinculacoesLegais_h: con_outrasVinculacoesLegais_h,
        con_recursosVinculadosFundosExcetoEduSauAssPrev_a: con_recursosVinculadosFundosExcetoEduSauAssPrev_a,
        con_recursosVinculadosFundosExcetoEduSauAssPrev_b: con_recursosVinculadosFundosExcetoEduSauAssPrev_b,
        con_recursosVinculadosFundosExcetoEduSauAssPrev_c: con_recursosVinculadosFundosExcetoEduSauAssPrev_c,
        con_recursosVinculadosFundosExcetoEduSauAssPrev_d: con_recursosVinculadosFundosExcetoEduSauAssPrev_d,
        con_recursosVinculadosFundosExcetoEduSauAssPrev_e: con_recursosVinculadosFundosExcetoEduSauAssPrev_e,
        con_recursosVinculadosFundosExcetoEduSauAssPrev_f: con_recursosVinculadosFundosExcetoEduSauAssPrev_f,
        con_recursosVinculadosFundosExcetoEduSauAssPrev_g: con_recursosVinculadosFundosExcetoEduSauAssPrev_g,
        con_recursosVinculadosFundosExcetoEduSauAssPrev_h: con_recursosVinculadosFundosExcetoEduSauAssPrev_h,
        con_demaisVinculacoesLegais_a: con_demaisVinculacoesLegais_a,
        con_demaisVinculacoesLegais_b: con_demaisVinculacoesLegais_b,
        con_demaisVinculacoesLegais_c: con_demaisVinculacoesLegais_c,
        con_demaisVinculacoesLegais_d: con_demaisVinculacoesLegais_d,
        con_demaisVinculacoesLegais_e: con_demaisVinculacoesLegais_e,
        con_demaisVinculacoesLegais_f: con_demaisVinculacoesLegais_f,
        con_demaisVinculacoesLegais_g: con_demaisVinculacoesLegais_g,
        con_demaisVinculacoesLegais_h: con_demaisVinculacoesLegais_h,
        con_outrasVinculacoesDecorrentesTransferencias_a: con_outrasVinculacoesDecorrentesTransferencias_a,
        con_outrasVinculacoesDecorrentesTransferencias_b: con_outrasVinculacoesDecorrentesTransferencias_b,
        con_outrasVinculacoesDecorrentesTransferencias_c: con_outrasVinculacoesDecorrentesTransferencias_c,
        con_outrasVinculacoesDecorrentesTransferencias_d: con_outrasVinculacoesDecorrentesTransferencias_d,
        con_outrasVinculacoesDecorrentesTransferencias_e: con_outrasVinculacoesDecorrentesTransferencias_e,
        con_outrasVinculacoesDecorrentesTransferencias_f: con_outrasVinculacoesDecorrentesTransferencias_f,
        con_outrasVinculacoesDecorrentesTransferencias_g: con_outrasVinculacoesDecorrentesTransferencias_g,
        con_outrasVinculacoesDecorrentesTransferencias_h: con_outrasVinculacoesDecorrentesTransferencias_h,
        con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_a: con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_a,
        con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_b: con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_b,
        con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_c: con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_c,
        con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_d: con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_d,
        con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_e: con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_e,
        con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_f: con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_f,
        con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_g: con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_g,
        con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_h: con_transferenciasConveniosInstrumentosCongeneresExcetoEduSauAss_h,
        con_demaisVinculacoesDecorrentesTransferencias_a: con_demaisVinculacoesDecorrentesTransferencias_a,
        con_demaisVinculacoesDecorrentesTransferencias_b: con_demaisVinculacoesDecorrentesTransferencias_b,
        con_demaisVinculacoesDecorrentesTransferencias_c: con_demaisVinculacoesDecorrentesTransferencias_c,
        con_demaisVinculacoesDecorrentesTransferencias_d: con_demaisVinculacoesDecorrentesTransferencias_d,
        con_demaisVinculacoesDecorrentesTransferencias_e: con_demaisVinculacoesDecorrentesTransferencias_e,
        con_demaisVinculacoesDecorrentesTransferencias_f: con_demaisVinculacoesDecorrentesTransferencias_f,
        con_demaisVinculacoesDecorrentesTransferencias_g: con_demaisVinculacoesDecorrentesTransferencias_g,
        con_demaisVinculacoesDecorrentesTransferencias_h: con_demaisVinculacoesDecorrentesTransferencias_h,
        con_transferenciaFundoRecursosSus_a: con_transferenciaFundoRecursosSus_a,
        con_transferenciaFundoRecursosSus_b: con_transferenciaFundoRecursosSus_b,
        con_transferenciaFundoRecursosSus_c: con_transferenciaFundoRecursosSus_c,
        con_transferenciaFundoRecursosSus_d: con_transferenciaFundoRecursosSus_d,
        con_transferenciaFundoRecursosSus_e: con_transferenciaFundoRecursosSus_e,
        con_transferenciaFundoRecursosSus_f: con_transferenciaFundoRecursosSus_f,
        con_transferenciaFundoRecursosSus_g: con_transferenciaFundoRecursosSus_g,
        con_transferenciaFundoRecursosSus_h: con_transferenciaFundoRecursosSus_h,
        con_recursosVinculadosSaude_a: con_recursosVinculadosSaude_a,
        con_recursosVinculadosSaude_b: con_recursosVinculadosSaude_b,
        con_recursosVinculadosSaude_c: con_recursosVinculadosSaude_c,
        con_recursosVinculadosSaude_d: con_recursosVinculadosSaude_d,
        con_recursosVinculadosSaude_e: con_recursosVinculadosSaude_e,
        con_recursosVinculadosSaude_f: con_recursosVinculadosSaude_f,
        con_recursosVinculadosSaude_g: con_recursosVinculadosSaude_g,
        con_recursosVinculadosSaude_h: con_recursosVinculadosSaude_h,
        con_recursosVinculadosEducacao_a: con_recursosVinculadosEducacao_a,
        con_transferenciaFundeb_a: con_transferenciaFundeb_a,
        con_outrosRecursosEducacao_a: con_outrosRecursosEducacao_a,
        con_outrosRecursosSaude_a: con_outrosRecursosSaude_a,
        con_destinadosAssistenciaSocial_a: con_destinadosAssistenciaSocial_a,
        con_operacoesCreditoExcetoSaude_a: con_operacoesCreditoExcetoSaude_a,
        con_alienacaoBensAtivos_a: con_alienacaoBensAtivos_a,
        con_outrosRecursosVinculados_a: con_outrosRecursosVinculados_a,
        con_recursosOrdinarios_a: con_recursosOrdinarios_a,
        con_recursosPropriosConsorcio_a: con_recursosPropriosConsorcio_a,  
        con_recursosVinculadosEducacao_b: con_recursosVinculadosEducacao_b,
        con_transferenciaFundeb_b: con_transferenciaFundeb_b,
        con_outrosRecursosEducacao_b: con_outrosRecursosEducacao_b,
        con_outrosRecursosSaude_b: con_outrosRecursosSaude_b,
        con_destinadosAssistenciaSocial_b: con_destinadosAssistenciaSocial_b,
        con_operacoesCreditoExcetoSaude_b: con_operacoesCreditoExcetoSaude_b,
        con_alienacaoBensAtivos_b: con_alienacaoBensAtivos_b,
        con_outrosRecursosVinculados_b: con_outrosRecursosVinculados_b,
        con_recursosOrdinarios_b: con_recursosOrdinarios_b,
        con_recursosPropriosConsorcio_b: con_recursosPropriosConsorcio_b, 
        con_recursosVinculadosEducacao_c: con_recursosVinculadosEducacao_c,
        con_transferenciaFundeb_c: con_transferenciaFundeb_c,
        con_outrosRecursosEducacao_c: con_outrosRecursosEducacao_c,
        con_outrosRecursosSaude_c: con_outrosRecursosSaude_c,
        con_destinadosAssistenciaSocial_c: con_destinadosAssistenciaSocial_c,
        con_operacoesCreditoExcetoSaude_c: con_operacoesCreditoExcetoSaude_c,
        con_alienacaoBensAtivos_c: con_alienacaoBensAtivos_c,
        con_outrosRecursosVinculados_c: con_outrosRecursosVinculados_c,
        con_recursosOrdinarios_c: con_recursosOrdinarios_c,
        con_recursosPropriosConsorcio_c: con_recursosPropriosConsorcio_c, 
        con_recursosVinculadosEducacao_d: con_recursosVinculadosEducacao_d,
        con_transferenciaFundeb_d: con_transferenciaFundeb_d,
        con_outrosRecursosEducacao_d: con_outrosRecursosEducacao_d,
        con_outrosRecursosSaude_d: con_outrosRecursosSaude_d,
        con_destinadosAssistenciaSocial_d: con_destinadosAssistenciaSocial_d,
        con_operacoesCreditoExcetoSaude_d: con_operacoesCreditoExcetoSaude_d,
        con_alienacaoBensAtivos_d: con_alienacaoBensAtivos_d,
        con_outrosRecursosVinculados_d: con_outrosRecursosVinculados_d,
        con_recursosOrdinarios_d: con_recursosOrdinarios_d,
        con_recursosPropriosConsorcio_d: con_recursosPropriosConsorcio_d, 
        con_recursosVinculadosEducacao_e: con_recursosVinculadosEducacao_e,
        con_transferenciaFundeb_e: con_transferenciaFundeb_e,
        con_outrosRecursosEducacao_e: con_outrosRecursosEducacao_e,
        con_outrosRecursosSaude_e: con_outrosRecursosSaude_e,
        con_destinadosAssistenciaSocial_e: con_destinadosAssistenciaSocial_e,
        con_operacoesCreditoExcetoSaude_e: con_operacoesCreditoExcetoSaude_e,
        con_alienacaoBensAtivos_e: con_alienacaoBensAtivos_e,
        con_outrosRecursosVinculados_e: con_outrosRecursosVinculados_e,
        con_recursosOrdinarios_e: con_recursosOrdinarios_e,
        con_recursosPropriosConsorcio_e: con_recursosPropriosConsorcio_e, 
        con_recursosVinculadosEducacao_f: con_recursosVinculadosEducacao_f,
        con_transferenciaFundeb_f: con_transferenciaFundeb_f,
        con_outrosRecursosEducacao_f: con_outrosRecursosEducacao_f,
        con_outrosRecursosSaude_f: con_outrosRecursosSaude_f,
        con_destinadosAssistenciaSocial_f: con_destinadosAssistenciaSocial_f,
        con_operacoesCreditoExcetoSaude_f: con_operacoesCreditoExcetoSaude_f,
        con_alienacaoBensAtivos_f: con_alienacaoBensAtivos_f,
        con_outrosRecursosVinculados_f: con_outrosRecursosVinculados_f,
        con_recursosOrdinarios_f: con_recursosOrdinarios_f,
        con_recursosPropriosConsorcio_f: con_recursosPropriosConsorcio_f,
        con_recursosVinculadosEducacao_g: con_recursosVinculadosEducacao_g,
        con_transferenciaFundeb_g: con_transferenciaFundeb_g,
        con_outrosRecursosEducacao_g: con_outrosRecursosEducacao_g,
        con_outrosRecursosSaude_g: con_outrosRecursosSaude_g,
        con_destinadosAssistenciaSocial_g: con_destinadosAssistenciaSocial_g,
        con_operacoesCreditoExcetoSaude_g: con_operacoesCreditoExcetoSaude_g,
        con_alienacaoBensAtivos_g: con_alienacaoBensAtivos_g,
        con_outrosRecursosVinculados_g: con_outrosRecursosVinculados_g,
        con_recursosOrdinarios_g: con_recursosOrdinarios_g,
        con_recursosPropriosConsorcio_g: con_recursosPropriosConsorcio_g, 
        con_recursosVinculadosEducacao_h: con_recursosVinculadosEducacao_h,
        con_transferenciaFundeb_h: con_transferenciaFundeb_h,
        con_outrosRecursosEducacao_h: con_outrosRecursosEducacao_h,
        con_outrosRecursosSaude_h: con_outrosRecursosSaude_h,
        con_destinadosAssistenciaSocial_h: con_destinadosAssistenciaSocial_h,
        con_operacoesCreditoExcetoSaude_h: con_operacoesCreditoExcetoSaude_h,
        con_alienacaoBensAtivos_h: con_alienacaoBensAtivos_h,
        con_outrosRecursosVinculados_h: con_outrosRecursosVinculados_h,
        con_recursosOrdinarios_h: con_recursosOrdinarios_h,
        con_recursosPropriosConsorcio_h: con_recursosPropriosConsorcio_h,
        con_totalRecursosVinculados_a: con_totalRecursosVinculados_a,
        con_totalRecursosVinculados_b: con_totalRecursosVinculados_b,
        con_totalRecursosVinculados_c: con_totalRecursosVinculados_c,
        con_totalRecursosVinculados_d: con_totalRecursosVinculados_d,
        con_totalRecursosVinculados_e: con_totalRecursosVinculados_e,
        con_totalRecursosVinculados_f: con_totalRecursosVinculados_f,
        con_totalRecursosVinculados_g: con_totalRecursosVinculados_g,
        con_totalRecursosVinculados_h: con_totalRecursosVinculados_h,
        con_totalGeral_a: con_totalGeral_a,
        con_totalGeral_b: con_totalGeral_b,
        con_totalGeral_c: con_totalGeral_c,
        con_totalGeral_d: con_totalGeral_d,
        con_totalGeral_e: con_totalGeral_e,
        con_totalGeral_f: con_totalGeral_f,
        con_totalGeral_g: con_totalGeral_g,
        con_totalGeral_h: con_totalGeral_h,
        ehLegislativo: ehLegislativo,
        ehExecutivo: ehExecutivo,
        ehConsorcio: ehConsorcio,
        dataAtual: dataAtual,
        uf: uf,
        listaAssinaturas : listaAssinaturas
    ]
}

fonte.inserirLinha(objFonteDados)

retornar fonte;