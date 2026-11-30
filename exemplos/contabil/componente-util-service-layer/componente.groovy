bearerCloud = { entidadeId ->
  mapaBearer = [:];
  mapaBearer[[ent: '134']] = [
    bearer: 'Bearer <REDIGIDO>'
  ];
  mapaBearer[[ent: '3076']] = [
    bearer: 'Bearer <REDIGIDO>'
  ];
  mapaBearer[[ent: '3077']] = [
    bearer: 'Bearer <REDIGIDO>'
  ];
    mapaBearer[[ent: '3078']] = [
    bearer: 'Bearer <REDIGIDO>'
  ];
  mapaBearer[[ent: '3079']] = [
    bearer: 'Bearer <REDIGIDO>'
  ];
  mapaBearer[[ent: '3080']] = [
    bearer: 'Bearer <REDIGIDO>'
  ];
    mapaBearer[[ent: '4454']] = [
    bearer: 'Bearer <REDIGIDO>'
  ];
  mapaBearer[[ent: '4455']] = [
    bearer: 'Bearer <REDIGIDO>'
  ];
  retornar mapaBearer[[ent: entidadeId]].bearer;
}
Scripts.exportar(
  bearerCloud : bearerCloud
)