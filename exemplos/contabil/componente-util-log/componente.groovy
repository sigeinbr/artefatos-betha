logFile 		= Arquivo.novo('log.txt')
logHtml 		= Arquivo.novo('log','txt')
html            = ""
textoHtml 	    = ""
uUID			= ""
listaArquivos 	= []
todosExiste		= false

commit = {
  retornar Resultado.arquivo(logFile, 'INCONSISTENCIAS.txt')
}

montaArquivoLog = { nomeArquivo,listaLogs ->
  se(!listaLogs.isEmpty()){
    logFile.escrever("$nomeArquivo");
    logFile.escrever("---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");

    listaLogs.sort() {a,b -> b.tipoMsg <=> a.tipoMsg}
    percorrer(listaLogs){ itemLista ->
      se(itemLista.tipoMsg == "A"){
        tipoMsg = "AVISO"
      }senao{
        tipoMsg = "ERRO "
      } 
      msg = itemLista.msg
      solucao = itemLista.solucao?:''
      se(solucao == ''){
        logFile.escrever("TIPO:[$tipoMsg] - MSG:[$msg]")
      }senao{
        logFile.escrever("TIPO:[$tipoMsg] - MSG:[$msg] - SOLUCAO:[$solucao]")
      }
      
      logFile.novaLinha()
    }
    logFile.novaLinha()
  }
}

def geraUUID(){
	servico = Http.servico('https://www.uuidgenerator.net/api/') 	;
    resposta = servico.caminho('version1').GET();
    uUID =  resposta.conteudo();
}

def setHeaderHtml(validadorTCE,mapaParametrosHtml){
  idEntidade = mapaParametrosHtml.Entidade.valor;
  parametrosBanco = "";
  nomeEntidade = "";
  geraUUID();
  
  se(mapaParametrosHtml.Entidade){
    fonteEntidades = Dados.contabilidade.v1.entidades;
    filtroEntidades = "id = $mapaParametrosHtml.Entidade.valor"
    dadosEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "nome")
    percorrer (dadosEntidades) { itemEntidades ->
      nomeEntidade = itemEntidades.nome
    }
    mapaParametrosHtml.Entidade.valor = nomeEntidade
  }
  
  mapaParametrosHtml.each{ key,value ->
    if(key != "Email" && key !="Script"){
    	parametrosBanco += key + "_" + value.valor
    }
  }
  
  nomeArquivoHTML = "$nomeEntidade - $mapaParametrosHtml.Ano.valor ("
  mapaParametrosHtml.Assunto.valor.each{ itArq ->
  	nomeArquivoHTML += "$itArq, "
  }
  nomeArquivoHTML = nomeArquivoHTML.esquerda(nomeArquivoHTML.length() - 2) + ")"
  
  html += '<!DOCTYPE html>'
  html += '<html lang="en">'
  html += '<head>'
  html += '<title>Validações &nbsp'+validadorTCE+'</title>'
  html += '<meta charset="utf-8">'
  html += '<meta name="viewport" content="width=device-width, initial-scale=1">'
  html += '<link rel="shortcut icon" href="https://i.ibb.co/2KddCq7/23113851-300x300.png" type="image/x-icon">'
  html += '<script src="https://cdn.betha.cloud/base/g4/front-end/2.13/js/base.js"></script>'
  html += '<script src="https://cdn.betha.cloud/base/g4/design/3.11.9/bth-design.js"></script>'
  html += "<script src=\"https://canvasjs.com/assets/script/canvasjs.min.js\"></script>"
  //html += '<script src="https://cdnjs.cloudflare.com/ajax/libs/popper.js/1.14.7/umd/popper.min.js" integrity="sha384-UO2eT0CpHqdSJQ6hJty5KVphtPhzWj9WO1clHTMGa3JDZwrnQq4sF86dIHNDz0W1" crossorigin="anonymous"></script>'
  //html += '<script src="https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/js/bootstrap.min.js" integrity="sha384-JjSmVgyd0p3pXB1rRibZUAYoIIy6OrQ6VrjIEaFf/nJGzIxFDsf4x0xIM+B07jRM" crossorigin="anonymous"></script>'
  html += '<link rel="stylesheet" href="https://cdn.betha.cloud/base/g4/design/3.11.9/bth-design.css">'
  html += '<link rel="stylesheet" href="https://use.fontawesome.com/releases/v5.8.1/css/all.css" integrity="sha384-50oBUHEmvpQ+1lW4y57PTFmhCaXp0ML5d60M1M7uH2+nqUivzIebhndOJK28anvf" crossorigin="anonymous">'
  //html += '</script>'
  html += '<style> /* CSS for the main interaction */ .tabset {font-size: 15px;} .tabset > input[type="radio"] { position: absolute; left: -200vw; } .tabset .tab-panel { display: none; }'
  //html +=".tabset > input:first-child:checked ~ .tab-panels > .tab-panel:first-child, .tabset > input:nth-child(3):checked ~ .tab-panels > .tab-panel:nth-child(2), .tabset > input:nth-child(5):checked ~ .tab-panels > .tab-panel:nth-child(3), .tabset > input:nth-child(7):checked ~ .tab-panels > .tab-panel:nth-child(4), .tabset > input:nth-child(9):checked ~ .tab-panels > .tab-panel:nth-child(5), .tabset > input:nth-child(11):checked ~ .tab-panels > .tab-panel:nth-child(6) { display: block; }'
  
  html+=".tabset>input:first-child:checked~.tab-panels>.tab-panel:first-child,"
  html+=".tabset>input:nth-child(3):checked~.tab-panels>.tab-panel:nth-child(2),"
  html+=".tabset>input:nth-child(5):checked~.tab-panels>.tab-panel:nth-child(3),"
  html+=".tabset>input:nth-child(7):checked~.tab-panels>.tab-panel:nth-child(4),"
  html+=".tabset>input:nth-child(9):checked~.tab-panels>.tab-panel:nth-child(5),"
  html+=".tabset>input:nth-child(11):checked~.tab-panels>.tab-panel:nth-child(6),"
  html+=".tabset>input:nth-child(13):checked~.tab-panels>.tab-panel:nth-child(7),"
  html+=".tabset>input:nth-child(15):checked~.tab-panels>.tab-panel:nth-child(8),"
  html+=".tabset>input:nth-child(17):checked~.tab-panels>.tab-panel:nth-child(9),"
  html+=".tabset>input:nth-child(19):checked~.tab-panels>.tab-panel:nth-child(10),"
  html+=".tabset>input:nth-child(21):checked~.tab-panels>.tab-panel:nth-child(11),"
  html+=".tabset>input:nth-child(23):checked~.tab-panels>.tab-panel:nth-child(12),"
  html+=".tabset>input:nth-child(25):checked~.tab-panels>.tab-panel:nth-child(13),"
  html+=".tabset>input:nth-child(27):checked~.tab-panels>.tab-panel:nth-child(14),"
  html+=".tabset>input:nth-child(29):checked~.tab-panels>.tab-panel:nth-child(15),"
  html+=".tabset>input:nth-child(31):checked~.tab-panels>.tab-panel:nth-child(16),"
  html+=".tabset>input:nth-child(33):checked~.tab-panels>.tab-panel:nth-child(17),"
  html+=".tabset>input:nth-child(35):checked~.tab-panels>.tab-panel:nth-child(18),"
  html+=".tabset>input:nth-child(37):checked~.tab-panels>.tab-panel:nth-child(19),"
  html+=".tabset>input:nth-child(39):checked~.tab-panels>.tab-panel:nth-child(20),"
  html+=".tabset>input:nth-child(41):checked~.tab-panels>.tab-panel:nth-child(21),"
  html+=".tabset>input:nth-child(43):checked~.tab-panels>.tab-panel:nth-child(22),"
  html+=".tabset>input:nth-child(45):checked~.tab-panels>.tab-panel:nth-child(23),"
  html+=".tabset>input:nth-child(47):checked~.tab-panels>.tab-panel:nth-child(24),"
  html+=".tabset>input:nth-child(49):checked~.tab-panels>.tab-panel:nth-child(25){"
      html+="display: block;"
  html+="}"
  
  
  html +='/* Styling */ .tabset > label { position: relative; display: inline-block; padding: 15px 15px 25px; border: 1px solid transparent; border-bottom: 0; cursor: pointer; font-weight: 600; top: 8px; } .tabset > label::after { content: ""; position: absolute; left: 15px; bottom: 10px; width: 22px; height: 4px; background: #8d8d8d; } .tabset > label:hover, .tabset > input:focus + label { color: #06c; } .tabset > label:hover::after, .tabset > input:focus + label::after, .tabset > input:checked + label::after { background: #06c; } .tabset > input:checked + label { border-color: #ccc; border-bottom: 1px solid #fff; margin-bottom: -1px; } .tab-panel { padding: 30px 0; border-top: 1px solid #ccc; } /* Demo purposes only */ *, *:before, *:after { box-sizing: border-box; }'
  html += '#myInput { background-image: url(https://image.flaticon.com/icons/svg/116/116836.svg); background-size: 100% 50%;/* Add a search icon to input */ background-position: 500px 12px; /* Position the search icon */ background-repeat: no-repeat; /* Do not repeat the icon image */ width: 100%; /* Full-width */ font-size: 16px; /* Increase font-size */ padding: 12px 20px 12px 40px; /* Add some padding */ border: 1px solid #ddd; /* Add a grey border */ margin-bottom: 12px; /* Add some space below the input */ } #myTable { border-collapse: collapse; /* Collapse borders */ width: 100%; /* Full-width */ border: 1px solid #ddd; /* Add a grey border */ font-size: 18px; /* Increase font-size */ } #myTable th, #myTable td { text-align: left; /* Left-align text */ padding: 12px; /* Add padding */ } #myTable tr { /* Add a bottom border to all table rows */ border-bottom: 1px solid #ddd; } #myTable tr.header, #myTable tr:hover { /* Add a grey background color to the table header and on hover */ background-color: #f1f1f1; }'
  html += '.fas.fa-exclamation-triangle{color: #ef1f41}.fas.fa-exclamation-circle{color: #deea00}.fas.fa-check-circle{ color: #04ce40 }'
  html += '.table-danger{background-color: #ffccce!important;} .table-warning{background-color: #fcf7b5!important;} .table-success{background-color: #b9d8b4!important;}'
  html+="body {"
  html+="            background-color: #fafafa;"
  html+="            font-size: 16px;"
  html+="            line-height: 1.5;"
  html+="            padding-top: 33px;"
  html+="        }"
  html+=""
  html+="        h1,"
  html+="        h2,"
  html+="        h3,"
  html+="        h4,"
  html+="        h5,"
  html+="        h6 {"
  html+="            font-weight: 400;"
  html+="        }"
  html+=""
  html+="        #header {"
  html+="            border-bottom: 5px solid #37474F;"
  html+="            color: #37474F;"
  html+="            margin-bottom: 1.5rem;"
  //html+="            padding: 1rem 0;"
  html+="        }"
  html+=""
  html+="        #revenue-tag {"
  html+="            font-weight: inherit !important;"
  html+="            border-radius: 0px !important;"
  html+="        }"
  html+=""
  html+="        .card {"
  html+="            border: 0rem;"
  html+="            border-radius: 0rem;"
  html+="        }"
  html+=""
  html+="        .card-header {"
  html+="            background-color: #37474F;"
  html+="            border-radius: 0 !important;"
  html+="            color: white;"
  html+="            margin-bottom: 0;"
  html+="            padding: 1rem;"
  html+="        }"
  html+=""
  html+="        .card-block {"
  html+="            border: 1px solid #cccccc;"
  html+="        }"
  html+=""
  html+="        .shadow {"
  html+="            box-shadow: 0 6px 10px 0 rgba(0, 0, 0, 0.14),"
  html+="                0 1px 18px 0 rgba(0, 0, 0, 0.12),"
  html+="                0 3px 5px -1px rgba(0, 0, 0, 0.2);"
  html+="        }"
  html+=""
  html+="        #revenue-column-chart,"
  html+="        #products-revenue-pie-chart,"
  html+="        #orders-spline-chart,"
  html+="        #graficoAvisosArquivo,"
  html+="        #graficoAvisosArquivo,"
  html+="		 #graficoEvolucaoInconsistencias,"
  html+="        #chartContainer {"
  html+="            height: 300px;"
  html+="            width: 100%;"
  html+=" }"
  html += '</style>'
  
  html += '</head>'
  
  html += '<script>'
  html += 'setInterval(function() { atualizaGraficoStacked();console.log("Dashboard atualizado!"); }, 60000);'
  html += 'var registrosCorrigidos = [];'
  html += 'var paragrafosCorrigidos = [];'
  html += 'var numeroCorrecoes = 0;'
  html += 'var numeroErros = 0;'
  html += 'var numeroAvisos = 0;'
  html += 'var qtdErrosFixo = 0;'
  html += 'var qtdAvisosFixo = 0;'
  
  html+="function GetMaiorData(dadosApi){"
  html+="	var ultimaExecucao = \"\";"
  html+="	for(var i = 0; i < dadosApi.length; i++){"
  html+="		if(i === 0){"
  html+="			ultimaExecucao = dadosApi[i].dataGeracao;"
  html+="		} else{"
  html+="			if(dadosApi[i].dataGeracao > dadosApi[i-1].dataGeracao){"
  html+="				ultimaExecucao = dadosApi[i].dataGeracao;"
  html+="			}"
  html+="		}"
  html+="	}"
  html+="	return ultimaExecucao;"
  html+="}"
  
  html+='async function atualizaGraficoStacked(){'
  html+="var graficoStackedColumn = \"\";"
  html+="    var graficoErrosArquivo = \"\";"
      html+="var graficoAvisosArquivo = \"\";"
      html+="var dadosErro = [];"
      html+="var dadosAviso = [];"
      html+="var dadosErroStacked = [];"
      html+="var dadosAvisoStacked = [];"
      html+="var dadosCorrecoesStacked = [];"
      html+="var dadosEvolucaoErros = [];"
      html+="var dadosEvolucaoAvisos = [];"
      html+="var retornoApiChaves = await getDadosPorChave();"
  	  html+="var dadosCardDashboard = await getDadosPorUUID();"
      html+="var dadosCorrigidoDashboard = 0;"
      html+="qtdErrosFixo = dadosCardDashboard.object[0].quantidadeErrosFixo;"
      html+="qtdAvisosFixo = dadosCardDashboard.object[0].quantidadeAvisosFixo;"
      html+="if(dadosCardDashboard.object[0].tabelaCorrigida){"
      html+="	dadosCorrigidoDashboard = dadosCardDashboard.object[0].tabelaCorrigida.length;"
      html+="}"
      html+="document.querySelector(\".ErrosCardDashboard\").innerText = dadosCardDashboard.object[0].quantidadeErros;"
      html+="document.querySelector(\".AvisosCardDashboard\").innerText = dadosCardDashboard.object[0].quantidadeAvisos;"
      html+="document.querySelector(\".CorrecoesCardDashboard\").innerText = dadosCorrigidoDashboard;"
      html+="document.querySelector(\".UltimaExecCardDashboard\").innerText = GetMaiorData(retornoApiChaves.object);"
      html+="var first = true;"
      html+="var arquivos = document.querySelectorAll(\".tab-panel\");"
      html+="for (var i = 0; i < arquivos.length; i++) {"
          html+="if (arquivos[i].id != \"Dashboard0\" && arquivos[i].id != \"Todos0\") {"
              html+="if (first) {"
                  html+="dadosErro.push({"
                      html+="y: Number((arquivos[i].children[3].children[2].innerText)),"
                      html+="name: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="indexLabel: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="legendText: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="exploded: true,"
                  html+="});"
                  html+="dadosAviso.push({"
                      html+="y: Number((arquivos[i].children[3].children[5].innerText)),"
                      html+="name: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="indexLabel: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="legendText: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="exploded: true,"
                  html+="});"
                  html+="dadosErroStacked.push({"
                      html+="y: Number((arquivos[i].children[3].children[2].innerText)),"
                      html+="label: (arquivos[i].id.substring(0, arquivos[i].id.length - 1))"
                  html+="});"
                  html+="dadosAvisoStacked.push({"
                      html+="y: Number((arquivos[i].children[3].children[5].innerText)),"
                      html+="label: (arquivos[i].id.substring(0, arquivos[i].id.length - 1))"
                  html+="});"
                  html+="dadosCorrecoesStacked.push({"
                      html+="y: Number((arquivos[i].children[3].children[8].innerText)),"
                      html+="label: (arquivos[i].id.substring(0, arquivos[i].id.length - 1))"
                  html+="});"
              html+="} else {"
                  html+="dadosErro.push({"
                      html+="y: Number((arquivos[i].children[3].children[2].innerText)),"
                      html+="name: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="indexLabel: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="legendText: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                  html+="});"
                  html+="dadosAviso.push({"
                      html+="y: Number((arquivos[i].children[3].children[5].innerText)),"
                      html+="name: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="indexLabel: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="legendText: (arquivos[i].id.substring(0, arquivos[i].id.length - 1)),"
                      html+="exploded: true,"
                  html+="});"
                  html+="dadosErroStacked.push({"
                      html+="y: Number((arquivos[i].children[3].children[2].innerText)),"
                      html+="label: (arquivos[i].id.substring(0, arquivos[i].id.length - 1))"
                  html+="});"
                  html+="dadosAvisoStacked.push({"
                      html+="y: Number((arquivos[i].children[3].children[5].innerText)),"
                      html+="label: (arquivos[i].id.substring(0, arquivos[i].id.length - 1))"
                  html+="});"
                  html+="dadosCorrecoesStacked.push({"
                      html+="y: Number((arquivos[i].children[3].children[8].innerText)),"
                      html+="label: (arquivos[i].id.substring(0, arquivos[i].id.length - 1))"
                  html+="});"
              html+="}"
          html+="}"
      html+="}"
  
  	  html+="for (var i = 0; i < retornoApiChaves.object.length; i++) {"
      html+="	dadosEvolucaoErros.push({"
      html+="		label: retornoApiChaves.object[i].dataGeracao,"
      html+="		y: Number(retornoApiChaves.object[i].quantidadeErrosFixo),"
      html+="	});"
      html+="	dadosEvolucaoAvisos.push({"
      html+="		label: retornoApiChaves.object[i].dataGeracao,"
      html+="		y: Number(retornoApiChaves.object[i].quantidadeAvisosFixo),"
      html+="	});"
      html+="}"
  
      html+="graficoEvolucaoInconsistencias = new CanvasJS.Chart(\"graficoEvolucaoInconsistencias\", {"
      html+="	theme: \"light2\","
      html+="	animationEnabled: true,"
      html+="	axisY: {"
      html+="		includeZero: false,"
      html+="		title: \"Numero de inconsistências\","
      html+="	},"
      html+="	toolTip: {"
      html+="		shared: \"true\""
      html+="	},"
      html+="	legend: {"
      html+="		cursor: \"pointer\","
      html+="	},"
      html+="	data: ["
      html+="	{"
      html+="		type: \"spline\","
      html+="		color: \"red\","
      html+="		showInLegend: true,"
      html+="		name: \"Erros\","
      html+="		dataPoints: dadosEvolucaoErros"
      html+="	},"
      html+="	{"
      html+="		type: \"spline\","
      html+="		color: \"gold\","
      html+="		showInLegend: true,"
      html+="		name: \"Avisos\","
      html+="		dataPoints: dadosEvolucaoAvisos"
      html+="	}]"
      html+="});"
  
      html+="graficoStackedColumn = new CanvasJS.Chart(\"chartContainer\", {"
          html+="data: [{"
              html+="type: \"stackedColumn\","
              html+="color: \"#ffccce\","
              html+="dataPoints: dadosErroStacked"
          html+="}, {"
              html+="type: \"stackedColumn\","
              html+="color: \"#fcf7b5\","
              html+="dataPoints: dadosAvisoStacked"
          html+="}, {"
              html+="type: \"stackedColumn\","
              html+="color: \"#b9d8b4\","
              html+="dataPoints: dadosCorrecoesStacked"
          html+="}]"
      html+="});"
      html+="graficoErrosArquivo = new CanvasJS.Chart(\"products-revenue-pie-chart\", {"
          html+="animationEnabled: true,"
          html+="theme: \"theme2\","
          html+="legend: {"
              html+="fontSize: 14"
          html+="},"
          html+="toolTip: {"
              html+="borderThickness: 0,"
              html+="content: \"<span style='color: {color};'>{name}</span>: #percent%\","
              html+="cornerRadius: 0"
          html+="},"
          html+="data: [{"
              html+="indexLabelFontColor: \"#676464\","
              html+="indexLabelFontSize: 14,"
              html+="legendMarkerType: \"square\","
              html+="legendText: \"{indexLabel}\","
              html+="showInLegend: true,"
              html+="startAngle: 90,"
              html+="type: \"pie\","
              html+="dataPoints: dadosErro,"
          html+="}]"
      html+="});"
      html+="graficoAvisosArquivo = new CanvasJS.Chart(\"graficoAvisosArquivo\", {"
          html+="animationEnabled: true,"
          html+="theme: \"theme2\","
          html+="legend: {"
              html+="fontSize: 14"
          html+="},"
          html+="toolTip: {"
              html+="borderThickness: 0,"
              html+="content: \"<span style='color: {color};'>{name}</span>: #percent%\","
              html+="cornerRadius: 0"
          html+="},"
          html+="data: [{"
              html+="indexLabelFontColor: \"#676464\","
              html+="indexLabelFontSize: 14,"
              html+="legendMarkerType: \"square\","
              html+="legendText: \"{indexLabel}\","
              html+="showInLegend: true,"
              html+="startAngle: 90,"
              html+="type: \"pie\","
              html+="dataPoints: dadosAviso,"
          html+="}]"
      html+="});"
  	  html+="graficoEvolucaoInconsistencias.render();"
      html+="graficoErrosArquivo.render();"
      html+="graficoAvisosArquivo.render();"
      html+="graficoStackedColumn.render();"
  html+="}"
  html+=""
  html+='$(function () {'
      html+="atualizaGraficoStacked();"
  html+="});"
  
  html += 'function download_csv(csv, filename) {'
  html += 'var csvFile;'
  html += 'var downloadLink;'
  html += 'csvFile = new Blob(["\ufeff",csv], {type: "text/csv"});'
  html += 'downloadLink = document.createElement("a");'
  html += 'downloadLink.download = filename;'
  html += 'downloadLink.href = window.URL.createObjectURL(csvFile);'
  html += 'downloadLink.style.display = "none";'
  html += 'document.body.appendChild(downloadLink);'
  html += 'downloadLink.click();'
  html += '}'
  
  html += 'function export_table_to_csv(html, filename) {'
  html += 'var csv = [];'
  html += 'var section = document.querySelector("#Todos0");'
  html += 'var rows = section.querySelectorAll(".table-danger , .table-warning, .table-success");'
  html += 'for (var i = 0; i < rows.length; i++) {'
  html += 'var row = [], cols = rows[i].querySelectorAll("td, th");'
  html += 'for (var j = 0; j < cols.length; j++){ '
  html += 'if(j === 3){'
  html += 'row.push(cols[j].children[0].dataset.content);'
  html += '}else{'
  html += 'row.push(cols[j].innerText);'
  html += '}'
  html += '}'
  html += 'csv.push(row.join('+"'"+'|'+"'"+'));'
  html += '}'
  barraN = "\\n"
  html += 'download_csv(csv.join("'+barraN+'"), filename);'
  html += '}'
  
  dataAtual = Datas.hoje().formatar('dd-MM-yyyy')
  horaAtual = Datas.hoje().formatar('HH-mm')
  nomeArquivo = 'validacoes_'+validadorTCE+'_'+dataAtual+'_'+horaAtual
  
  html += 'function geraRelCSV(){'
  html += 'var html = document.querySelector("table").outerHTML;'
  html += 'export_table_to_csv(html, "'+nomeArquivo+'.csv");'
  html += '}'
  
  html += 'function mostraModalParametros(idModal){'
  html += 'var display = document.querySelector(`#${idModal}`).style.display;'
  html += 'if(display === "none"){'
  html += 'var display = document.querySelector(`#${idModal}`).style.display = "block";'
  html += '}'
  html += '}'
  
  html += 'function escondeModalParametros(idModal){'
  html += 'document.querySelector(`#${idModal}`).style.display = "none";'
  html += '}'
  
  //html += '$(function () {$('+"'"+'[data-toggle="popover"]'+"'"+').popover()});$('+"'"+'.popover-dismiss'+"'"+').popover({trigger: '+"'"+'focus'+"'"+'});'
  html += 'function searchTableTodos(tableId,inputId) { var input, filter, found, table, tr, td, i, j; input = document.getElementById(inputId); filter = input.value.toUpperCase(); table = document.getElementById(tableId); tb = table.getElementsByTagName("tbody"); for(i =0; i < tb.length; i++){ tr = tb[i].getElementsByTagName("tr"); } for (i = 0; i < tr.length; i++) { td = tr[i].getElementsByTagName("td"); for (j = 0; j < td.length; j++) { if (td[j].innerHTML.toUpperCase().indexOf(filter) > -1) { found = true; } } if (found) { tr[i].style.display = ""; found = false; } else { tr[i].style.display = "none"; } } }'
  
  html += 'async function progresso(progressId) {'
  html += 'var elem = document.getElementById(progressId);'
  html += 'var width = 30;'
  html += 'var id = setInterval(await frame, 10);'
  html += 'async function frame() {'
  html += 'if (width >= 100) {'
  html += 'clearInterval(id);'
  html += '} else {'
  html += 'width++;'
  html += 'elem.style.width = width + '+"'"+'%'+"'"+';'
  html += '}'
  html += '}'
  html += '}'
  
  html+='jQuery.each( [ \"put\", \"delete\" ], function( i, method ) {'
  html+='jQuery[ method ] = function( url, data, callback, type ) {'
  html+='	if ( jQuery.isFunction( data ) ) {'
  html+='	type = type || callback;'
  html+='	callback = data;'
  html+='	data = undefined;'
  html+='	};'

  html+='	return jQuery.ajax({'
  html+='	url: url,'
  html+='	type: method,'
  html+='	dataType: type,'
  html+='	data: data,'
  html+='	success: callback'
  html+='	});'
  html+='};'
  html+='});'
  
  html+="async function criaArquivo(uUID) {"
  html+="	var qtdErros = 0;"
  html+="	var qtdAviso = 0;"
  html+="	var dataGeracao = document.querySelector(\".dataGeracao\").innerText;"
  html+="	var chave = document.querySelector(\".parametrosBanco\").innerText;"
  html+="	erroAviso = document.querySelectorAll(\"h7\");"
  html+="	erroAviso.forEach(element => {"
  html+="		if (!element.parentElement.parentElement.id.includes(\"Todos\")) {"
  html+="			if (element.id.includes(\"qtdErro\")) {"
  html+="				qtdErros += Number(element.innerText);"
  html+="			}"
  html+="			if (element.id.includes(\"qtdAviso\")) {"
  html+="				qtdAviso += Number(element.innerText);"
  html+="			}"
  html+="		}"
  html+="	});"
  html+="	var dados = {"
  html+="		uuid: uUID,"
  html+="		tabelaCorrigida: [],"
  html+="		paragrafoCorrigido: [],"
  html+="		dataGeracao: dataGeracao,"
  html+="		quantidadeErros: qtdErros,"
  html+="		quantidadeAvisos: qtdAviso,"
  html+="		chave: chave,"
  html+="	};"
  html+="	return new Promise(function (resolve, reject) {"
  html+='		$.post(`http://betha-pdc-prevalidacoes.herokuapp.com/api/arquivo/`, dados, function (data, status) {'
  html+="			resolve(data);"
  html+="		});"
  html+="	});"
  html+="}"
  
  html+="async function getDadosPorUUID() {"
  html+="	var uUID = document.querySelector(\".uuid\").innerText;"
  html+="	return new Promise((resolve, reject) => {"
  html+='		$.get(`http://betha-pdc-prevalidacoes.herokuapp.com/api/arquivo/${uUID}`, function (data, status) {'
  html+="			resolve(data);"
  html+="		});"
  html+="	}"
  html+="	);"
  html+="}"
  
  html+="async function getDadosPorChave() {"
  html+="	var chave = document.querySelector(\".parametrosBanco\").innerText;"
  html+="	return new Promise((resolve, reject) => {"
  html+='		$.get(`http://betha-pdc-prevalidacoes.herokuapp.com/api/arquivo/chave/${chave}/5/desc`, function (data, status) {'
  html+="			arrayOrdenado = eval(data);"
  html+="			var results = arrayOrdenado['object'];"
  html+="			results.sort(function(a,b){"
  html+="				if(a.dataGeracao == b.dataGeracao)"
  html+="					return 0;"
  html+="				if(a.dataGeracao < b.dataGeracao)"
  html+="					return -1;"
  html+="				if(a.dataGeracao > b.dataGeracao)"
  html+="					return 1;"
  html+="			});"
  html+="			data.object = results;"
  html+="			resolve(data);"
  html+="		});"
  html+="	});"
  html+="}"
  
  html+='async function atualizaDadosCorrecao(dadosTabela, dadosParagrafo) {'
  html+='	var uUID = document.querySelector(\".uuid\").innerText.substring(0, 36);'
  html+="	var qtdErros = 0;"
  html+="	var qtdAviso = 0;"
  html+="	var dataGeracao = document.querySelector(\".dataGeracao\").innerText;"
  html+="	var chave = document.querySelector(\".parametrosBanco\").innerText;"
  html+="	erroAviso = document.querySelectorAll(\"h7\");"
  html+="	erroAviso.forEach(element => {"
  html+="		if (!element.parentElement.parentElement.id.includes(\"Todos\")) {"
  html+="			if (element.id.includes(\"qtdErro\")) {"
  html+="				qtdErros += Number(element.innerText);"
  html+="			}"
  html+="			if (element.id.includes(\"qtdAviso\")) {"
  html+="				qtdAviso += Number(element.innerText);"
  html+="			}"
  html+="		}"
  html+="	});"
  html+="	var dados = {"
  html+="		uuid: uUID,"
  html+="		tabelaCorrigida: dadosTabela,"
  html+="		paragrafoCorrigido: dadosParagrafo,"
  html+="		dataGeracao: dataGeracao,"
  html+="		quantidadeErros: qtdErros,"
  html+="		quantidadeAvisos: qtdAviso,"
  html+="		quantidadeErrosFixo: qtdErrosFixo,"
  html+="		quantidadeAvisosFixo: qtdAvisosFixo,"
  html+="		chave: chave,"
  html+="	};"
  html+='	$.put(`http://betha-pdc-prevalidacoes.herokuapp.com/api/arquivo/${uUID}`, dados, function (result) {'
  html+='		console.log(result);'
  html+='	});'
  html+='}'
  
  html+='async function verificaArquivo(uuid) {'
  html+='	return new Promise(function (resolve, reject) {'
  html+='		$.get(`http://betha-pdc-prevalidacoes.herokuapp.com/api/arquivo/${uuid}`, function (data, status) {'
  html+='			if (data.object.length === 0) {'
  html+='				resolve(false);'
  html+='			};'
  html+='			resolve(true);'
  html+='		});'
  html+='	});'
  html+='}'
  
  html+="async function getTabelasCorrigidas(uuid) {"
  html+="	return new Promise(function (resolve, reject) {"
  html+='		$.get(`http://betha-pdc-prevalidacoes.herokuapp.com/api/arquivo/${uuid}`, function (data, status) {'
  html+="			if (data.object[0].tabelaCorrigida) {"
  //html+="				console.log((data.object[0].tabelaCorrigida));"
  html+="				resolve(data.object[0].tabelaCorrigida);"
  html+="			};"
  html+="			resolve(['']);"
  html+="		});"
  html+="	});"
  html+="}"
  
  html+="async function getParagrafosCorrigidos(uuid) {"
  html+="	return new Promise(function (resolve, reject) {"
  html+='		$.get(`http://betha-pdc-prevalidacoes.herokuapp.com/api/arquivo/${uuid}`, function (data, status) {'
  html+="			if ((data.object[0].paragrafoCorrigido)) {"
  //html+="				console.log((data.object[0].paragrafoCorrigido));"
  html+="				resolve(data.object[0].paragrafoCorrigido);"
  html+="			};"
  html+="			resolve(['']);"
  html+="		});"
  html+="	});"
  html+="}"
  
  html+="async function getDadosLocalStorage() {"
  html+="        var uUID = document.querySelector(\".uuid\").innerText.substring(0, 36);"
  html+="        var arquivoExiste = await verificaArquivo(uUID);"
  html+="        console.log(arquivoExiste);"
  html+="        if (!arquivoExiste) {"
  html+="            console.log(await criaArquivo(uUID));"
  html+="        } else {"
  html+="            var tabelasCorrigida = await getTabelasCorrigidas(uUID);"
  html+="            var paragrafosCorrigido = await getParagrafosCorrigidos(uUID);"
  html+="            if (tabelasCorrigida != \"\") {"
  html+="                tabelasCorrigida.forEach(tableId => {"
  html+="                    classe = document.getElementById(tableId).getAttribute(\"class\");"
  html+="                    if (classe == 'table-danger') {"
  html+="                        numeroCorrecoes = document.getElementById(paragrafosCorrigido[0]).children[8].innerText;"
  html+="                        numeroErros = document.getElementById(paragrafosCorrigido[0]).children[2].innerText;"
  html+="                        numeroCorrecoes++;"
  html+="                        numeroErros--;"
  html+="                        document.getElementById(paragrafosCorrigido[0]).children[8].innerText = numeroCorrecoes;"
  html+="                        document.getElementById(paragrafosCorrigido[0]).children[2].innerText = numeroErros;"
  html+="                        registrosCorrigidos.push(tableId);"
  html+="                        paragrafosCorrigidos.push(paragrafosCorrigido[0]);"
  html+="                        paragrafosCorrigido.shift();"
  html+="                        tr = document.getElementById(tableId).classList.remove('table-danger');"
  html+="                        tr = document.getElementById(tableId).classList.add('table-success');"
  html+="                        document.getElementById(tableId).children[0].children[0].children[0].checked = true;"
  html+="                    }"
  html+="                    if (classe == 'table-warning') {"
  html+="                        numeroCorrecoes = document.getElementById(paragrafosCorrigido[0]).children[8].innerText;"
  html+="                        numeroAvisos = document.getElementById(paragrafosCorrigido[0]).children[5].innerText;"
  html+="                        numeroCorrecoes++;"
  html+="                        numeroAvisos--;"
  html+="                        document.getElementById(paragrafosCorrigido[0]).children[8].innerText = numeroCorrecoes;"
  html+="                        document.getElementById(paragrafosCorrigido[0]).children[5].innerText = numeroAvisos;"
  html+="                        registrosCorrigidos.push(tableId);"
  html+="                        paragrafosCorrigidos.push(paragrafosCorrigido[0]);"
  html+="                        paragrafosCorrigido.shift();"
  html+="                        tr = document.getElementById(tableId).classList.remove('table-warning');"
  html+="                        tr = document.getElementById(tableId).classList.add('table-success');"
  html+="                        document.getElementById(tableId).children[0].children[0].children[0].checked = true;"
  html+="                    }"
  html+="                });"
  html+="            }"
  html+="        }"
  html+="    }"
  
  /*html += 'function acaoMostrarEsconder(buttonId){'
  html += 'buttonId = `#${buttonId}`;'
  html += 'tabelasCorrigidas = document.querySelector(".table-success");'
  html += 'button = document.querySelector(buttonId);'
  html += 'display = tabelasCorrigidas.style.display;'
  html += 'if(display === '+"'"+"'"+'){'
  html += 'button.innerText = "MOSTRAR RESOLVIDOS"'
  html += 'escondeResolvidos()'
  html += '}else{'
  html += 'button.innerText = "ESCONDER RESOLVIDOS"'
  html += 'mostraResolvidos()'
  html += '}'
  html += '}'*/
  
  html += 'function acaoMostrarEsconder(buttonId){'
  html += 'buttonId = `#${buttonId}`;'
  html += 'var tabelasCorrigidas = document.querySelector(".table-success");'
  html += 'var button = document.querySelector(buttonId);'
  html += 'var display = tabelasCorrigidas.style.display;'
  html += 'if(display === ""){'
  html += 'button.innerText = "MOSTRAR RESOLVIDOS";'
  html += 'escondeResolvidos();'
  html += '}else{'
  html += 'button.innerText = "ESCONDER RESOLVIDOS";'
  html += 'mostraResolvidos();'
  html += '}'
  html += '}'

  
  html += 'function escondeResolvidos() {'
  html += 'var corrigidos = document.getElementsByClassName("table-success");'
  html += 'for (var i = 0; i < corrigidos.length; i++) {'
  html += 'corrigidos[i].style.display = "none";'
  html += '}'
  html += '}'
  
  html += 'function mostraResolvidos() {'
  html += 'var corrigidos = document.getElementsByClassName("table-success");'
  html += 'for (var i = 0; i < corrigidos.length; i++) {'
  html += 'corrigidos[i].style.display = "";'
  html += '}'
  html += '}'
  
  html += '$(document).ready(function() {'
  html += 'getDadosLocalStorage();'
  html += '$("body").popover({'
  html += 'template: '+"'"+'<div class="popover med-popover left in" role="tooltip"><div class="arrow"></div><div class="popover-content"></div></div>'+"'"+','
  html += 'container: "body",'
  html += 'trigger: "manual",'
  html += 'placement: "left",'
  html += 'selector: "[data-toggle=popover]"'
  html += '});'
  html += '$("[data-toggle=popover]").on("click", function () {'
  html += '$(this).popover("toggle");'
  html += '});'
  html += '});'

  html+='function marcaResolvido(idTable, paragrafoId) {'
  html+='primeiroErro  = true;'
  html+='primeiroAviso = true;'
  html+="numeroCorrecoes = document.getElementById(paragrafoId).children[8].innerText;"
  html+="        classe = document.getElementById(idTable).getAttribute(\"class\");"
  html+="        if (classe === \"table-danger\") {"
  html+="            tr = document.getElementById(idTable).classList.remove('table-danger');"
  html+="            tr = document.getElementById(idTable).classList.add('table-success');"
  html+="            numeroCorrecoes++;"
  html+="            numeroErros = document.getElementById(paragrafoId).children[2].innerText;"
  html+="            numeroErros--;"
  html+="            document.getElementById(paragrafoId).children[2].innerText = numeroErros;"
  html+="            document.getElementById(paragrafoId).children[8].innerText = numeroCorrecoes;"
  html+="            registrosCorrigidos.push(idTable);"
  html+="            paragrafosCorrigidos.push(paragrafoId);"
  //html+="            //window.localStorage.setItem(`tabelasCorrigida`, JSON.stringify(registrosCorrigidos));"
  //html+="            //window.localStorage.setItem(`paragrafosCorrigidos`, JSON.stringify(paragrafosCorrigidos));"
  html+="            atualizaDadosCorrecao(registrosCorrigidos,paragrafosCorrigidos);"
  html+="        }"
  html+="        if (classe === \"table-warning\") {"
  html+="            tr = document.getElementById(idTable).classList.remove('table-warning');"
  html+="            tr = document.getElementById(idTable).classList.add('table-success');"
  html+="            numeroCorrecoes++;"
  html+="            numeroAvisos = document.getElementById(paragrafoId).children[5].innerText;"
  html+="            numeroAvisos--;"
  html+="            document.getElementById(paragrafoId).children[5].innerText = numeroAvisos;"
  html+="            document.getElementById(paragrafoId).children[8].innerText = numeroCorrecoes;"
  html+="            registrosCorrigidos.push(idTable);"
  html+="            paragrafosCorrigidos.push(paragrafoId);"
  //html+="            //window.localStorage.setItem(`tabelasCorrigida`, JSON.stringify(registrosCorrigidos));"
  //html+="            //window.localStorage.setItem(`paragrafosCorrigidos`, JSON.stringify(paragrafosCorrigidos));"
  html+="            atualizaDadosCorrecao(registrosCorrigidos,paragrafosCorrigidos);"
  html+="        }"
  html+="        if (classe === \"table-success\") {"
  html+="            tr = document.getElementById(idTable);"
  html+="            td = tr.getElementsByTagName(\"td\");"
  html+="            var tipoMsg = td[2].innerText;"
  html+="            if (tipoMsg === \"Aviso\") {"
  html+="                tr = document.getElementById(idTable).classList.remove('table-success');"
  html+="                tr = document.getElementById(idTable).classList.add('table-warning');"
  html+="                numeroCorrecoes--;"
  html+="                numeroAvisos = document.getElementById(paragrafoId).children[5].innerText;"
  html+="                numeroAvisos++;"
  html+="                document.getElementById(paragrafoId).children[5].innerText = numeroAvisos;"
  html+="                document.getElementById(paragrafoId).children[8].innerText = numeroCorrecoes;"
  html+="                for (var i = 0; i < registrosCorrigidos.length; i++) {"
  html+="                    if (registrosCorrigidos[i] === idTable) {"
  html+="                        registrosCorrigidos.splice(i, 1);"
  html+="                    }"
  html+="                }"
  html+="                for (var i = 0; i < paragrafosCorrigidos.length; i++) {"
  html+="                    if (paragrafosCorrigidos[i] === paragrafoId) {"
  html+="					   if(primeiroAviso){"
  html+="                         paragrafosCorrigidos.splice(i, 1);"
  html+="						  primeiroAviso = false;"
  html+="                      }"
  html+="                   }"
  html+="                }"
  //html+="                //window.localStorage.setItem(`tabelasCorrigida`, JSON.stringify(registrosCorrigidos));"
  //html+="                //window.localStorage.setItem(`paragrafosCorrigidos`, JSON.stringify(paragrafosCorrigidos));"
  html+="                atualizaDadosCorrecao(registrosCorrigidos,paragrafosCorrigidos);"
  html+="            } else {"
  html+="                tr = document.getElementById(idTable).classList.remove('table-success');"
  html+="                tr = document.getElementById(idTable).classList.add('table-danger');"
  html+="                numeroCorrecoes--;"
  html+="                numeroErros = document.getElementById(paragrafoId).children[2].innerText;"
  html+="                numeroErros++;"
  html+="                document.getElementById(paragrafoId).children[2].innerText = numeroErros;"
  html+="                document.getElementById(paragrafoId).children[8].innerText = numeroCorrecoes;"
  html+="                for (var i = 0; i < registrosCorrigidos.length; i++) {"
  html+="                    if (registrosCorrigidos[i] === idTable) {"
  html+="                        registrosCorrigidos.splice(i, 1);"
  html+="                    }"
  html+="                }"
  html+="                for (var i = 0; i < paragrafosCorrigidos.length; i++) {"
  html+="                    if (paragrafosCorrigidos[i] === paragrafoId) {"
  html+="						if(primeiroErro){"
  html+="                        	paragrafosCorrigidos.splice(i, 1);"
  html+="						 	primeiroErro = false;"
  html+="                    	}"
  html+="                    }"
  html+="                }"
  //html+="                //window.localStorage.setItem(`tabelasCorrigida`, JSON.stringify(registrosCorrigidos));"
  //html+="                //window.localStorage.setItem(`paragrafosCorrigidos`, JSON.stringify(paragrafosCorrigidos));"
  html+="                atualizaDadosCorrecao(registrosCorrigidos,paragrafosCorrigidos);"
  html+="            }"
  html+="        }"
  html+="    }"
  
  html += 'function acaoCheckBoxHeader(sectionId, idCheckBoxHeader) {'
  html += 'tipoAcao = document.querySelector(`#${idCheckBoxHeader}`).children[0].getAttribute("class");'
  html += 'if(tipoAcao === '+"'"+'fas fa-check-double'+"'"+'){'
  html += 'marcarDesmarcarCheck(sectionId,true);'
  html += 'document.querySelector(`#${idCheckBoxHeader}`).children[0].className = '+"'"+'fas fa-times'+"'"+';'
  html += '}'
  html += 'if(tipoAcao === '+"'"+'fas fa-times'+"'"+'){'
  html += 'marcarDesmarcarCheck(sectionId,false);'
  html += 'document.querySelector(`#${idCheckBoxHeader}`).children[0].className = '+"'"+'fas fa-check-double'+"'"+';'
  html += '}'
  html += '}'
  
  html += 'function marcarDesmarcarCheck(sectionId, acao) {'
  html += 'query = `#${sectionId}`;'
  html += 'section = document.querySelector(query);'
  html += 'checkboxes = section.querySelectorAll(".bth-checkbox");'
  html += 'paragrafoId = section.children[3].id;'
  html += 'tables = section.querySelectorAll('+"'"+'.table'+"'"+');'
  html += 'for (var i = 0; i < tables.length; i++) {'
  html += 'var tbody = tables[i].children[1];'
  html += 'for (var j = 0; j < tbody.children.length; j++) {'
  html += 'if(acao){'
  html += 'tipoMsg = tbody.children[j].children[2].innerText;'
  html += 'if(tbody.children[j].className === '+"'"+'table-success'+"'"+'){'
  html += 'numeroCorrecoes--;'
  html += 'document.getElementById(paragrafoId).children[8].innerText = numeroCorrecoes;'
  html += 'if(tipoMsg === "Erro"){'
  html += 'numeroErros++;'
  html += 'document.getElementById(paragrafoId).children[2].innerText = numeroErros;'
  html += '}else{'
  html += 'numeroAvisos++;'
  html += 'document.getElementById(paragrafoId).children[5].innerText = numeroAvisos;'
  html += '}'
  html += '}'
  html += 'if(tipoMsg === "Erro"){'
  html += 'tbody.children[j].className = "table-danger";'
  html += 'tbody.children[j].children[0].children[0].children[0].checked = false;'
  html += '}else{'
  html += 'tbody.children[j].className = "table-warning";'
  html += 'tbody.children[j].children[0].children[0].children[0].checked = false;'
  html += '}'
  html += 'trId = tbody.children[j].id;'
  html += 'marcaResolvido(trId,paragrafoId);'
  html += '}else{'
  html += 'if(tbody.children[j].className === '+"'"+'table-danger'+"'"+'){'
  html += 'numeroErros--;'
  html += 'numeroCorrecoes++;'
  html += 'document.getElementById(paragrafoId).children[8].innerText = numeroCorrecoes;'
  html += 'document.getElementById(paragrafoId).children[2].innerText = numeroErros;'
  html += '}'
  html += 'if(tbody.children[j].className === '+"'"+'table-warning'+"'"+'){'
  html += 'numeroAvisos--;'
  html += 'numeroCorrecoes++;'
  html += 'document.getElementById(paragrafoId).children[8].innerText = numeroCorrecoes;'
  html += 'document.getElementById(paragrafoId).children[5].innerText = numeroAvisos;'
  html += '}'
  html += 'tbody.children[j].className = "table-success";'
  html += 'for (var i = 0; i < checkboxes.length; i++) {'
  html += 'checkboxes[i].children[0].checked = acao;'
  html += '}'
  html += 'numeroCorrecoes--;'
  html += 'trId = tbody.children[j].id;'
  html += 'marcaResolvido(trId,paragrafoId);'
  html += '}'
  html += '}'
  html += '}'
  html += 'if(acao){'
  html += 'for (var i = 0; i < checkboxes.length; i++) {'
  html += 'checkboxes[i].children[0].checked = acao;'
  html += '}'
  html += '}'
  html += '}'
  dataGeracao_atual = Datas.hoje().formatar("dd-MM-yyyy HH:mm:ss");
  html += '</script>'
  html += '<body>'
  html += "<div style=\"display: none;\" class=\"uuid\">"+uUID+"</div>"
  html += "<div style=\"display: none;\" class=\"dataGeracao\">"+dataGeracao_atual+"</div>"
  html += "<div style=\"display: none;\" class=\"parametrosBanco\">"+parametrosBanco+"</div>"
  html += "<div style=\"display: none;\" class=\"idEntidade\">"+idEntidade+"</div>"
  html += '<div id="modal1" data-bf-loading-type="dialog" class="modal fade in" style="display: none; z-index: 1070;">'
  html += '<div class="modal-dialog" role="document">'
  html += '<div class="modal-content modal-content__sidebar">'
  html += '<div class="modal-header">'
  html += '<h5 class="modal-title">Parâmetros da execução</h5>'
  html += '</button>'
  html += '</div>'
  html += '<div class="modal-body modal-run">'
  html += '<table class="table table-unfixed table-unstriped">'
  html += '<thead>'
  html += '<tr>'
  html += '<th>Parâmetro</th>'
  html += '<th>Valor</th>'
  html += '</tr>'
  html += '</thead>'
  html += '<tbody>'
  mapaParametrosHtml.each{ key,value ->
    html += '<tr>'
  	html += '<td>'+value.nome+'</td>'
    html += '<td>'+value.valor+'</td>'
    html += '</tr>'
  }
  html += '</tbody>'
  html += '</table> '
  html += '</div>'
  html += '<div class="modal-footer">'
  html += '<button type="button" class="btn btn-secondary" data-dismiss="modal" onclick="escondeModalParametros('+"'"+'modal1'+"'"+')">Fechar</button>'
  html += '</div>'
  html += '</div>'
  html += '</div>'
  html += '</div>'
  html += '<div class="container container-fluid">'
  html += '<div ui-view="header" class="ng-scope" style="">'
  html += '<header class="ng-scope">'
  html += '<div id="header" class="megamenu-container">'
  html += '<div class="container iv">'
  html += '<ul class="megamenu">'
  html += '<li class="menu-static">'
  html += '<a href="#" class="drop">'
  html += '<div class="bth-logo bth-logo--brand-blue">'
  html += '<div class="bth-logo__image"></div>'
  html += '</div>'
  html += '<span class="megamenu-title">Relatório de Pré-Validações</span>'
  html += '</a>'
  html += '</li>'
  html += '</ul>'
  html += '</div>'
  html += '</div>'
  html += '</header>'
  html += '</div>'
  html += '<div class="bth-card">'
  html += '<div class="bth-card__header">'
  html += '<div class="row">'
  html += '<div class="col-md-12">'
  html += '<div class="bth-card bth-card--filled">'
  html += '<div class="bth-card__body">'
  html += '<div class="row row-flex bottom">'
  html += '<div class="col-md-1 text-center">'
  html += '<a target="_blank" href="http://www.betha.com.br/"><img src="https://i.ibb.co/TWSgZX4/logo-share-square.png" alt="logo-share-square" border="0" style="height: 10vh;"></a>'
  html += '</div>'
  html += '<div class="col-md-6" style="border-left: 1px solid #E1E3E6;padding-left: 15px;">'
  html += '<label style="font-size: 14px">Entidade</label>'
  html += '<h2 class="top ng-binding">'+nomeEntidade+'</h2>'
  html += '</div>'
  html += '<div class="col-md-3" style="border-left: 1px solid #E1E3E6;padding-left: 15px;">'
  html += '<label style="font-size: 14px">Ano</label>'
  html += '<h2 class="top ng-binding">'+Datas.hoje().formatar('yyyy')+'</h2>'
  html += '</div>'
  html += '<div class="col-md-2 text-right">'
  html += '<button class="btn btn-default btn-sm" onclick="mostraModalParametros('+"'"+'modal1'+"'"+')"><i class="fas fa-cogs"></i> Parâmetros</button>'
  html += '</div>'
  html += '</div>'
  html += '</div>'
  html += '</div>'
  html += '</div>'
  html += '</div>'
  html += '</div>'
  html += '<div class="bth-card__body">'
  html += '<div>'
  html += '<p style="font-size: 70%;" ><i class="fas fa-info-circle"></i>  Para acesso a todas as funcionalidades do arquivo, recomendamos a utilização dos navegadores <em>Google Chrome</em> e <em>Firefox</em>.</p>'
  html += '<p style="font-size: 70%;" ><i class="fas fa-info-circle"></i> Para que o <em>Link</em> tenha funcionamento adequado, abra este arquivo no mesmo navegador do sistema.</p>'
  html += '</div>'
  html += '<div class="tabset">'
  textoHtml += html  
  logHtml.escrever(html)
}

insereLogHtml = {idEntidade, nomeArquivo, listaLogs ->
 arq = listaArquivos.find {elemento -> elemento.nome == nomeArquivo}
 if (arq) {
   percorrer(listaLogs) { item ->
     existe = arq.logs.find {elemento -> elemento.msg == item.msg};
     if (!existe) arq.logs << item;
   }
 } else {
 	listaArquivos << [nome: nomeArquivo, logs: listaLogs, entidade: idEntidade]
 }
}

montaLogHtml = { validadorTCE, mapaParametrosHtml->
  se(!listaArquivos.isEmpty()){
  tabPages = ""
  tabPanes = ""
  qtdArquivos   	= 0
  checkboxHeaderId	= 0
  sectionId			= 0
  tableId	    	= 0
  progressId		= 0
  checkboxId    	= 0
  idTR		    	= 0
  idQtdCorrecao 	= 0
  pId				= 0
  idQtdErro			= 0
  idQtdAviso		= 0
  idBtnShow			= 0
  inputId 	    	= 200
  totalErros_geral  = 0
  totalAvisos_geral = 0
  
  percorrer(listaArquivos){ 
  	qtdArquivos++
  }
    
  se(!listaArquivos.isEmpty()){
    // Faz o cabeçalho do html //
    setHeaderHtml(validadorTCE, mapaParametrosHtml)
    
    // Seta as tabPages
    se(qtdArquivos > 1){
      	tabPages += "<input onclick=\"atualizaGraficoStacked()\" type=\"radio\" name=\"tabset\" id=\"Dashboard\" aria-controls=\"Dashboard\"><label style=\"font-size: 15px;\" for=\"Dashboard\">Dashboard</label>"
    	tabPages += '<input type="radio" name="tabset" id="Todos" aria-controls="Todos" checked>'
        tabPages += '<label style=\"font-size: 15px;\" for="Todos">Todos</label>'
        todosExiste = true
    }
    
    percorrer(listaArquivos){ itArq->
        se(!itArq.logs.isEmpty()){
          se(qtdArquivos == 1){
          	tabPages += '<input type="radio" name="tabset" id="'+itArq.nome+ '" aria-controls="'+itArq.nome+'" checked>'
            tabPages += '<label style=\"font-size: 15px;\" for="'+itArq.nome+'">'+itArq.nome+'</label>'
          }senao{
            tabPages += '<input type="radio" name="tabset" id="'+itArq.nome+ '" aria-controls="'+itArq.nome+'">'
            tabPages += '<label style=\"font-size: 15px;\" for="'+itArq.nome+'">'+itArq.nome+'</label>'
          }
        }
      }
    }
    logHtml.escrever(tabPages)
    textoHtml += tabPages
    
    // Seta as tabPanes e o conteúdo delas
    tabPanes = '<div class ="tab-panels">'
  	se(todosExiste){
      totalErros  	   = 0
      totalAvisos 	   = 0
      tabPanes +="<section id=\"Dashboard0\" class=\"tab-panel\">"
      tabPanes +="	<div class=\"container container-fluid\">"
      tabPanes +="		<h2 id=\"header\">"
      tabPanes +="			<strong>Pré-Validações</strong>"
      tabPanes +="			<small class=\"text-muted\">$mapaParametrosHtml.Mes.valor - $mapaParametrosHtml.Ano.valor</small>"
      tabPanes +="		</h2>"
      tabPanes+="<div class=\"row m-b-3\">"
      tabPanes+="	<div class=\"col-xs-3\">"
      tabPanes+="		<div class=\"bth-card bth-card--filled\">"
      tabPanes+="			<div class=\"bth-card__body\">"
      tabPanes+="				<div class=\"col-xs-12\">"
      tabPanes+="					<h4 style=\"text-align: center;\"><i style=\"padding-right: 15%;color: #ef1f41;\" class=\"fas fa-exclamation-triangle\"></i>Total de erros:<h1 class=\"ErrosCardDashboard\" style=\"text-align: center;\">12345</h1></h4>"
      tabPanes+="				</div>"
      tabPanes+="			</div>"
      tabPanes+="		</div>   "
      tabPanes+="	</div>"
      tabPanes+="	<div class=\"col-xs-3\">"
      tabPanes+="		<div class=\"bth-card bth-card--filled\">"
      tabPanes+="			<div class=\"bth-card__body\">"
      tabPanes+="				<div class=\"col-xs-12\">"
      tabPanes+="					<h4 style=\"text-align: center;\"><i style=\"padding-right: 15%;color: #deea00;\" class=\"fas fa-exclamation-circle\"></i>Total de avisos:<h1 class=\"AvisosCardDashboard\" style=\"text-align: center;\">12345</h1></h4>"
      tabPanes+="				</div>"
      tabPanes+="			</div>"
      tabPanes+="		</div>   "
      tabPanes+="	</div>"
      tabPanes+="	<div class=\"col-xs-3\">"
      tabPanes+="		<div class=\"bth-card bth-card--filled\">"
      tabPanes+="			<div class=\"bth-card__body\">"
      tabPanes+="				<div class=\"col-xs-12\">"
      tabPanes+="					<h4 style=\"text-align: center;\"><i style=\"padding-right: 15%;color: #04ce40;\" class=\"fas fa-check-circle\"></i>Correções:<h1 class=\"CorrecoesCardDashboard\" style=\"text-align: center;\">12</h1></h4>"
      tabPanes+="				</div>"
      tabPanes+="			</div>"
      tabPanes+="		</div>   "
      tabPanes+="	</div>"
      tabPanes+="	<div class=\"col-xs-3\">"
      tabPanes+="		<div class=\"bth-card bth-card--filled\">"
      tabPanes+="			<div class=\"bth-card__body\">"
      tabPanes+="				<div class=\"col-xs-12\">"
      tabPanes+="					<h4 style=\"text-align: center;\"><i style=\"padding-right: 15%;color: #37474F;\" class=\"far fa-hourglass\"></i>Última execução:<h1 class=\"UltimaExecCardDashboard\" style=\"text-align: center;\">21/05/2019</h1></h4>"
      tabPanes+="				</div>"
      tabPanes+="			</div>"
      tabPanes+="		</div>"
      tabPanes+="	</div>"
      tabPanes+="</div>"
      tabPanes +="<div class=\"row m-b-10\">"
      tabPanes +="	<div class=\"col-xs-12\">"
      tabPanes +="		<div class=\"card shadow\">"
      tabPanes +="			<h4 class=\"card-header\">Totais por arquivo</h4>"
      tabPanes +="			<div class=\"card-block\">"
      tabPanes +="				<div id=\"chartContainer\"></div>"
      tabPanes +="			</div>"
      tabPanes +="		</div>"
      tabPanes +="	</div>"
      tabPanes +="</div>"
      tabPanes +="		<div class=\"row m-b-1\">"
      tabPanes +="			<div class=\"col-lg-6\">"
      tabPanes +="				<div class=\"card shadow\">"
      tabPanes +="					<h4 class=\"card-header\">Erros por arquivo</h4>"
      tabPanes +="					<div class=\"card-block\">"
      tabPanes +="						<div id=\"products-revenue-pie-chart\"></div>"
      tabPanes +="					</div>"
      tabPanes +="				</div>"
      tabPanes +="			</div>"
      tabPanes +="			<div class=\"col-lg-6\">"
      tabPanes +="				<div class=\"card shadow\">"
      tabPanes +="					<h4 class=\"card-header\">Avisos por arquivo</h4>"
      tabPanes +="					<div class=\"card-block\">"
      tabPanes +="						<div id=\"graficoAvisosArquivo\"></div>"
      tabPanes +="					</div>"
      tabPanes +="				</div>"
      tabPanes +="			</div>"
      tabPanes +="		</div>"
      tabPanes +="<div class=\"row m-b-1\">"
      tabPanes +="	<div class=\"col-lg-12\">"
      tabPanes +="		<div class=\"card shadow\">"
      tabPanes +="			<h4 class=\"card-header\">Evolução das inconsistências por data</h4>"
      tabPanes +="			<div class=\"card-block\">"
      tabPanes +="				<div id=\"graficoEvolucaoInconsistencias\"></div>"
      tabPanes +="			</div>"
      tabPanes +="		</div>"
      tabPanes +="	</div>"
      tabPanes +="</div>"
      tabPanes +="	</div>"
      tabPanes +="</section>"
      tabPanes += '<section id="Todos'+sectionId+'" class="tab-panel">'
      tabPanes += '<button class="btn btn-default btn-sm" id="btnGeraCSV01" onclick="geraRelCSV()"><i class="fas fa-download"></i> Exportar para CSV</button>'
      sectionId++
      percorrer(listaArquivos){ itArq ->
        se(!itArq.logs.isEmpty()){
          fEntidade = Dados.contabilidade.v1.entidades;
          filtEntidade = "id = $itArq.entidade"
          dEntidade = fEntidade.busca(criterio: filtEntidade,campos: "nome")
          percorrer (dEntidade) { itEntidade ->
            nomeEntidade = itEntidade.nome
          }
          
          percorrer(itArq.logs){ itLog ->
            se(itLog.tipoMsg == 'A'){
              totalAvisos++
              totalAvisos_geral++
            }senao{
              totalErros++
              totalErros_geral++
            }
          }
          
          tabPanes += '<h2>'+itArq.nome+'</h2>'
          tabPanes += '<p>Verifique atentamente as validações informadas abaixo:</p>'
          tabPanes += '<p style="font-size:85%" id ="p'+pId+'">'
          tabPanes += '<i class="fas fa-exclamation-triangle"></i><h7>&nbspErros:</h7><h7 id="qtdErro'+idQtdErro+'">'+'&nbsp'+totalErros+'</h7>&nbsp'
          tabPanes += '<i class="fas fa-exclamation-circle"></i><h7>&nbspAvisos:</h7><h7 id="qtdAviso'+idQtdAviso+'">'+'&nbsp'+totalAvisos+'</h7>&nbsp'
          //tabPanes += '<i class="fas fa-check-circle"></i><h7>&nbspCorreções:</h7><h7 id="qtdCorrecao'+idQtdCorrecao+'">0<h7>'
          tabPanes += '</p>'
          /*tabPanes += '<div class="progress">'
          tabPanes += '<div id="progress'+progressId+'" class="progress-bar" role="progressbar" aria-valuenow="0" aria-valuemin="0" aria-valuemax="100" style="width: 100%;">'
          tabPanes += '</div>'
          tabPanes += '</div>'*/
          tabPanes += '<table class="table table-unfixed table-unstriped" id="table">'
          tabPanes += '<thead>'
          tabPanes += '<tr>'
          //tabPanes += '<th class="col-fit"></th>'
          tabPanes += '<th class="col-fit">Entidade</th>'
          tabPanes += '<th class="col-fit">Tipo</th>'
          tabPanes += '<th class="col-fit">Descrição</th>'
          tabPanes += '<th class="col-fit"> Solução</th>'
          tabPanes += '<th class="col-fit"> Link</th>'
          tabPanes += '</tr>'
          tabPanes += '</thead>'
          tabPanes += '<tbody>'
          
          percorrer(itArq.logs){ itemLog ->
            se(!itArq.logs.isEmpty()){
              msg	  = itemLog.msg
              solucao = itemLog.solucao?:''
              link    = itemLog.link?:''
              sistema = itemLog.sistema?:'Indefinido'
              se(itemLog.tipoMsg == 'A'){
                se(solucao != ""){
                  tabPanes += '<tr class="table-warning" id="tr'+idTR+'">'
                  //tabPanes += '<td>'
                  //tabPanes += '<div class="bth-checkbox">'
                  //tabPanes += '<input id="chbox'+checkboxId+'" type="checkbox" class="ng-pristine ng-valid ng-touched" style="" onclick="marcaResolvido('+"'tr"+idTR+"'"+','+"'"+'p'+pId+"'"+')">'
                  //tabPanes += '<label for="chbox'+checkboxId+'"></label>'
                  //tabPanes += '</div>'
                  //tabPanes += '</td>'
                  tabPanes += '<td>'+sistema+'</td>'
                  tabPanes += '<td>Aviso</td><td>'+ msg +'</td>'
                  tabPanes += '<td class="text-center">'
                  tabPanes += '<button type="button" class="btn btn-default btn-sm" data-toggle="popover" data-trigger="focus" data-placement="left" title="Solução" data-content="'+solucao+'">'
                  tabPanes += '<i class="fas fa-question">'
                  tabPanes += '</i>'
                  tabPanes += '</button>'
                  tabPanes += '</td>'
                  se(link != ""){
                	tabPanes += '<td class="text-center">'
                    tabPanes += '<a target="_blank" href="'+link+'">'
                    tabPanes += '<button type="button" class="btn btn-default btn-sm" data-toggle="tooltip" data-trigger="focus" title="Clique para acessar o sistema" data-content="">'
                    tabPanes += '<i class="fas fa-link">'
                    tabPanes += '</i>'
                    tabPanes += '</button>'
                    tabPanes += '</a>'
                    tabPanes += '</td>'
                  }senao{
                  	tabPanes += '<td class="text-center">'
                    tabPanes += '<a>'
                    tabPanes += '<button type="button" class="btn btn-default btn-sm disabled" data-toggle="tooltip" data-trigger="focus" title="" data-content="" disabled>'
                    tabPanes += '<i class="fas fa-link">'
                    tabPanes += '</i>'
                    tabPanes += '</button>'
                    tabPanes += '</a>'
                    tabPanes += '</td>'
                  }
                }senao{
                  tabPanes += '<tr class="table-warning" id="tr'+idTR+'">'
                  //tabPanes += '<td>'
                  //tabPanes += '<div class="bth-checkbox">'
                  //tabPanes += '<input id="chbox'+checkboxId+'" type="checkbox" class="ng-pristine ng-valid ng-touched" style="" onclick="marcaResolvido('+"'tr"+idTR+"'"+','+"'"+'p'+pId+"'"+')">'
                  //tabPanes += '<label for="chbox'+checkboxId+'"></label>'
                  //tabPanes += '</div>'
                  //tabPanes += '</td>'
                  tabPanes += '<td>'+sistema+'</td>'
                  tabPanes += '<td>Aviso</td><td>'+ msg +'</td>'
                  tabPanes += '<td class="text-center">'
                  tabPanes += '<button type="button" class="btn btn-default btn-sm disabled" data-toggle="popover" data-trigger="focus" title="" data-placement="left" data-content="" disabled>'
                  tabPanes += '<i class="fas fa-question">'
                  tabPanes += '</i>'
                  tabPanes += '</button>'
                  tabPanes += '</td>'
                  se(link != ""){
                	tabPanes += '<td class="text-center">'
                    tabPanes += '<a target="_blank" href="'+link+'">'
                    tabPanes += '<button type="button" class="btn btn-default btn-sm" data-toggle="tooltip" data-trigger="focus" title="Clique para acessar o sistema" data-content="">'
                    tabPanes += '<i class="fas fa-link">'
                    tabPanes += '</i>'
                    tabPanes += '</button>'
                    tabPanes += '</a>'
                    tabPanes += '</td>'
                  }senao{
                  	tabPanes += '<td class="text-center">'
                    tabPanes += '<a>'
                    tabPanes += '<button type="button" class="btn btn-default btn-sm disabled" data-toggle="tooltip" data-trigger="focus" title="" data-content="" disabled>'
                    tabPanes += '<i class="fas fa-link">'
                    tabPanes += '</i>'
                    tabPanes += '</button>'
                    tabPanes += '</a>'
                    tabPanes += '</td>'
                  }
                }
              }
              se(itemLog.tipoMsg == 'E'){
                se(solucao != ""){
                  tabPanes += '<tr class="table-danger" id="tr'+idTR+'">'
                  //tabPanes += '<td>'
                  //tabPanes += '<div class="bth-checkbox">'
                  //tabPanes += '<input id="chbox'+checkboxId+'" type="checkbox" class="ng-pristine ng-valid ng-touched" style="" onclick="marcaResolvido('+"'tr"+idTR+"'"+','+"'"+'p'+pId+"'"+')">'
                  //tabPanes += '<label for="chbox'+checkboxId+'"></label>'
                  //tabPanes += '</div>'
                  //tabPanes += '</td>'
                  tabPanes += '<td>'+sistema+'</td>'
                  tabPanes += '<td>Erro</td><td>'+ msg +'</td>'
                  tabPanes += '<td class="text-center">'
                  tabPanes += '<button type="button" class="btn btn-default btn-sm" data-toggle="popover" data-trigger="focus" data-placement="left" title="Solução" data-content="'+solucao+'">'
                  tabPanes += '<i class="fas fa-question">'
                  tabPanes += '</i>'
                  tabPanes += '</button>'
                  tabPanes += '</td>'
                  se(link != ""){
                	tabPanes += '<td class="text-center">'
                    tabPanes += '<a target="_blank" href="'+link+'"><button type="button" class="btn btn-default btn-sm" data-toggle="popover" data-trigger="focus" title="Clique para acessar o sistema" data-content="">'
                    tabPanes += '<i class="fas fa-link">'
                    tabPanes += '</i>'
                    tabPanes += '</button>'
                    tabPanes += '</a>'
                    tabPanes += '</td>'
                  }senao{
                  	tabPanes += '<td class="text-center">'
                    tabPanes += '<a>'
                    tabPanes += '<button type="button" class="btn btn-default btn-sm disabled" data-toggle="popover" data-placement="left" data-trigger="focus" title="" data-content="" disabled>'
                    tabPanes += '<i class="fas fa-link">'
                    tabPanes += '</i>'
                    tabPanes += '</button>'
                    tabPanes += '</a>'
                    tabPanes += '</td>'
                  }
                }senao{
                  tabPanes += '<tr class="table-danger" id="tr'+idTR+'">'
                  //tabPanes += '<td>'
                  //tabPanes += '<div class="bth-checkbox">'
                  //tabPanes += '<input id="chbox" type="checkbox" class="ng-pristine ng-valid ng-touched" style="" onclick="marcaResolvido('+"'tr"+idTR+"'"+','+"'"+'p'+pId+"'"+')">'
                  //tabPanes += '<label for="chbox"></label>'
                  //tabPanes += '</div>'
                  //tabPanes += '</td>'
                  tabPanes += '<td>'+sistema+'</td>'
                  tabPanes += '<td>Erro</td><td>'+ msg +'</td>'
                  tabPanes += '<td class="text-center">'
                  tabPanes += '<button type="button" class="btn btn-default btn-sm disabled" data-toggle="popover" data-placement="left" data-trigger="focus" title="" data-content="" disabled>'
                  tabPanes += '<i class="fas fa-question">'
                  tabPanes += '</i>'
                  tabPanes += '</button>'
                  tabPanes += '</td>'
                  se(link != ""){
                	tabPanes += '<td>'
                    tabPanes += '<a target="_blank" href="'+link+'"><button type="button" class="btn btn-default btn-sm" data-toggle="tooltip" data-trigger="focus" title="Clique para acessar o sistema" data-content="">'
                    tabPanes += '<i class="fas fa-link">'
                    tabPanes += '</i>'
                    tabPanes += '</button>'
                    tabPanes += '</a>'
                    tabPanes += '</td>'
                  }senao{
                  	tabPanes += '<td>'
                    tabPanes += '<a>'
                    tabPanes += '<button type="button" class="btn btn-default btn-sm disabled" data-toggle="tooltip" data-trigger="focus" title="" data-content="" disabled>'
                    tabPanes += '<i class="fas fa-link">'
                    tabPanes += '</i>'
                    tabPanes += '</button>'
                    tabPanes += '</a>'
                    tabPanes += '</td>'
                  }
                }
              }
              idTR++
              checkboxId++
            }
            idQtdCorrecao;
            idQtdErro++
            idQtdAviso++
          }
          pId++;
          progressId++
          totalErros  = 0
          totalAvisos = 0
          tabPanes += '</tbody>'
          tabPanes += '</table>'
        }
      }
    }
  	tabPanes += '</section>'
  
    percorrer(listaArquivos){ itArq ->
      totalErros  	= 0
      totalAvisos 	= 0
      se(!itArq.logs.isEmpty()){
        fEntidade = Dados.contabilidade.v1.entidades;
        filtEntidade = "id = $itArq.entidade"
        dEntidade = fEntidade.busca(criterio: filtEntidade,campos: "nome")
        percorrer (dEntidade) { itEntidade ->
          nomeEntidade = itEntidade.nome
        }
        
        percorrer(itArq.logs){ itLog ->
          se(itLog.tipoMsg == 'A'){
            totalAvisos++
              }senao{
            totalErros++
              }
        }
        
        se(todosExiste){
          se(!itArq.logs.isEmpty()){
            tabPanes += '<section id="'+itArq.nome.replace(" ","") +sectionId+'" class="tab-panel">'
            tabPanes += '<button id="btnShow'+idBtnShow+'" type="button" class="btn btn-default btn-sm" onclick="acaoMostrarEsconder('+"'"+'btnShow'+idBtnShow+"'"+')">Esconder resolvidos</button>'
          	//tabPanes += '<button type="button" class="btn btn-default btn-sm" onclick="mostraResolvidos()">Mostra resolvidos</button>'
            tabPanes += '<h2>'+itArq.nome+'</h2>'
            tabPanes += '<p>Verifique atentamente as validações informadas abaixo:</p>'
            tabPanes += '<p style="font-size:85%" id ="p'+pId+'">'
            tabPanes += '<i class="fas fa-exclamation-triangle"></i><h7>&nbspErros:</h7><h7 id="qtdErro'+idQtdErro+'">'+totalErros+'&nbsp'+'</h7>&nbsp'
            tabPanes += '<i class="fas fa-exclamation-circle"></i><h7>&nbspAvisos:</h7><h7 id="qtdAviso'+idQtdAviso+'">'+totalAvisos+'&nbsp'+'</h7>&nbsp'
            tabPanes += '<i class="fas fa-check-circle"></i><h7>&nbspCorreções:</h7><h7 id="qtdCorrecao'+'&nbsp'+idQtdCorrecao+'">0<h7>'
            tabPanes += '</p>'
            /*tabPanes += '<div class="progress">'
            tabPanes += '<div id="progress'+progressId+'" class="progress-bar" role="progressbar" aria-valuenow="0" aria-valuemin="0" aria-valuemax="100" style="width: 100%;">'
            tabPanes += '</div>'
            tabPanes += '</div>'*/
            tabPanes += '<br>'
            tabPanes += '<div class="input-group open">'
            tabPanes += '<input class="form-control input-sm search-field" type="text" id="'+inputId+'" onkeyup='+"'"+'searchTableTodos'+'("'+tableId+'","'+inputId+'")'+"'"+' placeholder="Pesquisar">'
            tabPanes += '<div class="input-group-btn">'
            tabPanes += '<button type="button" class="btn btn-default btn-sm" title="Pesquisar"><i class="fa fa-search"></i></button>'
            tabPanes += '</div>'
            tabPanes += '</div>'
            tabPanes += '<br>'
            tabPanes += '<table class="table table-unfixed table-unstriped" id="'+tableId+'">'
            tabPanes += '<thead>'
            tabPanes += '<tr>'
            tabPanes += '<th class="col-fit">'
            tabPanes += '<a type="button" class="btn btn-default btn-xs" id="chbox'+itArq.nome.replace(" ","")+'" onclick="acaoCheckBoxHeader('+"'"+itArq.nome.replace(" ","")+sectionId+"'"+','+"'chbox"+itArq.nome.replace(" ","")+"'"+')" style="">'
            tabPanes += '<i class="fas fa-check-double"></i>'
            tabPanes += '</a>'
            tabPanes += '</th>'
            tabPanes += '<th>Entidade</th>'
            tabPanes += '<th>Tipo</th>'
            tabPanes += '<th>Descrição</th>'
            tabPanes += '<th class="col-fit"> Solução</th>'
          	tabPanes += '<th class="col-fit"> Link</th>'
            tabPanes += '</tr>'
            tabPanes += '</thead>'
            tabPanes += '<tbody>'
          }
        }senao{
          se(!itArq.logs.isEmpty()){
            tabPanes += '<section id="'+itArq.nome.replace(" ","") +sectionId+'" class="tab-panel">'
            tabPanes += '<button id="btnShow'+idBtnShow+'" type="button" class="btn btn-default btn-sm" onclick="acaoMostrarEsconder('+"'"+'btnShow'+idBtnShow+"'"+')">Esconder resolvidos</button>'
          	//tabPanes += '<button type="button" class="btn btn-default btn-sm" onclick="mostraResolvidos()">Mostra resolvidos</button>'
            tabPanes += '<h2>'+itArq.nome+'</h2>'
            tabPanes += '<p>Verifique atentamente as validações informadas abaixo:</p>'
            tabPanes += '<p style="font-size:85%" id ="p'+pId+'">'
            tabPanes += '<i class="fas fa-exclamation-triangle"></i><h7>&nbspErros:</h7><h7 id="qtdErro'+idQtdErro+'">'+totalErros+'&nbsp'+'</h7>&nbsp'
            tabPanes += '<i class="fas fa-exclamation-circle"></i><h7>&nbspAvisos:</h7><h7 id="qtdAviso'+idQtdAviso+'">'+totalAvisos+'&nbsp'+'</h7>&nbsp'
            tabPanes += '<i class="fas fa-check-circle"></i><h7>&nbspCorreções:</h7><h7 id="qtdCorrecao'+'&nbsp'+idQtdCorrecao+'">0<h7>'
            tabPanes += '</p>'
            /*tabPanes += '<div class="progress">'
            tabPanes += '<div id="progress'+progressId+'" class="progress-bar" role="progressbar" aria-valuenow="0" aria-valuemin="0" aria-valuemax="100" style="width: 100%;">'
            tabPanes += '</div>'
            tabPanes += '</div>'*/
            tabPanes += '<br>'
            tabPanes += '<div class="input-group open">'
            tabPanes += '<input class="form-control input-sm search-field" type="text" id="'+inputId+'" onkeyup='+"'"+'searchTableTodos'+'("table","'+inputId+'")'+"'"+' placeholder="Pesquisar">'
            tabPanes += '<div class="input-group-btn">'
            tabPanes += '<button type="button" class="btn btn-default btn-sm" title="Pesquisar"><i class="fa fa-search"></i></button>'
            tabPanes += '</div>'
            tabPanes += '</div>'
            tabPanes += '<br>'
            tabPanes += '<table class="table table-unfixed table-unstriped" id="table">'
            tabPanes += '<thead>'
            tabPanes += '<tr>'
            tabPanes += '<th class="col-fit">'
            tabPanes += '<a type="button" class="btn btn-default btn-xs" id="chbox'+itArq.nome.replace(" ","")+'" onclick="acaoCheckBoxHeader('+"'"+itArq.nome.replace(" ","")+sectionId+"'"+','+"'chbox"+itArq.nome.replace(" ","")+"'"+')" style="">'
            tabPanes += '<i class="fas fa-check-double"></i>'
            tabPanes += '</a>'
            tabPanes += '</th>'
            tabPanes += '<th>Entidade</th>'
            tabPanes += '<th>Tipo</th>'
            tabPanes += '<th>Descrição</th>'
            tabPanes += '<th class="col-fit"> Solução</th>'
          	tabPanes += '<th class="col-fit"> Link</th>'
            tabPanes += '</tr>'
            tabPanes += '</thead>'
            tabPanes += '<tbody>'
          }
        }
        idBtnShow++
        tableId++
        inputId++
        idQtdCorrecao;
        idQtdErro++
        idQtdAviso++
        progressId++
        sectionId++
        
        percorrer(itArq.logs){ itemLog ->
          msg	  = itemLog.msg
          solucao = itemLog.solucao?:''
          link	  = itemLog.link?:''
          sistema = itemLog.sistema?:'Indefinido'
          se(itemLog.tipoMsg == 'A'){
            se(solucao != ""){
              tabPanes += '<tr class="table-warning" id="tr'+idTR+'">'
              tabPanes += '<td>'
              tabPanes += '<div class="bth-checkbox">'
              tabPanes += '<input id="chbox'+checkboxId+'" type="checkbox" class="ng-pristine ng-valid ng-touched" style="" onclick="marcaResolvido('+"'tr"+idTR+"'"+','+"'"+'p'+pId+"'"+')">'
              tabPanes += '<label for="chbox'+checkboxId+'"></label>'
              tabPanes += '</div>'
              tabPanes += '</td>'
              tabPanes += '<td>'+sistema+'</td>'
              tabPanes += '<td>Aviso</td><td>'+ msg +'</td>'
              tabPanes += '<td class="text-center">'
              tabPanes += '<button type="button" class="btn btn-default btn-sm" data-toggle="popover" data-placement="left" data-trigger="focus" title="Solução" data-content="'+solucao+'">'
              tabPanes += '<i class="fas fa-question"></i>'
              tabPanes += '</button>'
              tabPanes += '</td>'
              se(link != ""){
                tabPanes += '<td class="text-center">'
                tabPanes += '<a target="_blank" href="'+link+'">'
                tabPanes += '<button type="button" class="btn btn-default btn-sm" data-toggle="tooltip" data-trigger="focus" title="Clique para acessar o sistema" data-content="">'
                tabPanes += '<i class="fas fa-link"></i>'
                tabPanes += '</button>'
                tabPanes += '</a>'
                tabPanes += '</td>'
              }senao{
                tabPanes += '<td class="text-center">'
                tabPanes += '<a><button type="button" class="btn btn-default btn-sm disabled" data-toggle="tooltip" data-trigger="focus" title="" data-content="" disabled>'
                tabPanes += '<i class="fas fa-link"></i>'
                tabPanes += '</button>'
                tabPanes += '</a>'
                tabPanes += '</td>'
              }
            }senao{
              tabPanes += '<tr class="table-warning" id="tr'+idTR+'">'
              tabPanes += '<td>'
              tabPanes += '<div class="bth-checkbox">'
              tabPanes += '<input id="chbox'+checkboxId+'" type="checkbox" class="ng-pristine ng-valid ng-touched" style="" onclick="marcaResolvido('+"'tr"+idTR+"'"+','+"'"+'p'+pId+"'"+')">'
              tabPanes += '<label for="chbox'+checkboxId+'"></label>'
              tabPanes += '</div>'
              tabPanes += '</td>'
              tabPanes += '<td>'+sistema+'</td>'
              tabPanes += '<td>Aviso</td><td>'+ msg +'</td>'
              tabPanes += '<td class="text-center">'
              tabPanes += '<button type="button" class="btn btn-default btn-sm disabled" data-toggle="popover" data-placement="left" data-trigger="focus" title="" data-content="" disabled>'
              tabPanes += '<i class="fas fa-question"></i>'
              tabPanes += '</button>'
              tabPanes += '</td>'
              se(link != ""){
                tabPanes += '<td class="text-center">'
                tabPanes += '<a target="_blank" href="'+link+'">'
                tabPanes += '<button type="button" class="btn btn-default btn-sm" data-toggle="tooltip" data-trigger="focus" title="Clique para acessar o sistema" data-content="">'
                tabPanes += '<i class="fas fa-link"></i>'
                tabPanes += '</button>'
                tabPanes += '</a>'
                tabPanes += '</td>'
              }senao{
                tabPanes += '<td class="text-center"> '
                tabPanes += '<a>'
                tabPanes += '<button type="button" class="btn btn-default btn-sm disabled" data-toggle="tooltip" data-trigger="focus" title="" data-content="" disabled>'
                tabPanes += '<i class="fas fa-link"></i>'
                tabPanes += '</button>'
                tabPanes += '</a>'
                tabPanes += '</td>'
              }
            }
          }
          se(itemLog.tipoMsg == 'E'){
            se(solucao != ""){
              tabPanes += '<tr class="table-danger" id="tr'+idTR+'">'
              tabPanes += '<td>'
              tabPanes += '<div class="bth-checkbox">'
              tabPanes += '<input id="chbox'+checkboxId+'" type="checkbox" class="ng-pristine ng-valid ng-touched" style="" onclick="marcaResolvido('+"'tr"+idTR+"'"+','+"'"+'p'+pId+"'"+')">'
              tabPanes += '<label for="chbox'+checkboxId+'"></label>'
              tabPanes += '</div>'
              tabPanes += '</td>'
              tabPanes += '<td>'+sistema+'</td>'
              tabPanes += '<td>Erro</td><td>'+ msg +'</td>'
              tabPanes += '<td class="text-center">'
              tabPanes += '<button type="button" class="btn btn-default btn-sm" data-toggle="popover" data-placement="left" data-trigger="focus" title="Solução" data-content="'+solucao+'">'
              tabPanes += '<i class="fas fa-question"></i>'
              tabPanes += '</button>'
              tabPanes += '</td>'
              se(link != ""){
                tabPanes += '<td class="text-center">'
                tabPanes += '<a target="_blank" href="'+link+'"><button type="button" class="btn btn-default btn-sm" data-toggle="tooltip" data-trigger="focus" title="Clique para acessar o sistema" data-content="">'
                tabPanes +=	'<i class="fas fa-link"></i>'
                tabPanes += '</button>'
                tabPanes += '</a>'
                tabPanes += '</td>'
              }senao{
                tabPanes += '<td class="text-center">'
                tabPanes +=	'<a>'
                tabPanes +=	'<button type="button" class="btn btn-default btn-sm disabled" data-toggle="tooltip" data-trigger="focus" title="" data-content="" disabled>'
                tabPanes += '<i class="fas fa-link"></i>'
                tabPanes += '</button>'
                tabPanes += '</a>'
                tabPanes += '</td>'
              }
            }senao{
              tabPanes += '<tr class="table-danger" id="tr'+idTR+'">'
              tabPanes += '<td>'
              tabPanes += '<div class="bth-checkbox">'
              tabPanes += '<input id="chbox'+checkboxId+'" type="checkbox" class="ng-pristine ng-valid ng-touched" style="" onclick="marcaResolvido('+"'tr"+idTR+"'"+','+"'"+'p'+pId+"'"+')">'
              tabPanes += '<label for="chbox'+checkboxId+'"></label>'
              tabPanes += '</div>'
              tabPanes += '</td>'
              tabPanes += '<td>'+sistema+'</td>'
              tabPanes += '<td>Erro</td><td>'+ msg +'</td>'
              tabPanes += '<td class="text-center">'
              tabPanes += '<button type="button" class="btn btn-default btn-sm disabled" data-toggle="popover" data-placement="left" data-trigger="focus" title="" data-content="" disabled>'
              tabPanes += '<i class="fas fa-question"></i>'
              tabPanes += '</button>'
              tabPanes += '</td>'
              se(link != ""){
                tabPanes += '<td>'
                tabPanes += '<a target="_blank" href="'+link+'"><button type="button" class="btn btn-default btn-sm" data-toggle="tooltip" data-trigger="focus" title="Clique para acessar o sistema" data-content="">'
                tabPanes += '<i class="fas fa-link"></i>'
                tabPanes += '</button>'
                tabPanes += '</a>'
                tabPanes += '</td>'
              }senao{
                tabPanes += '<td>'
                tabPanes += '<a>'
                tabPanes += '<button type="button" class="btn btn-default btn-sm disabled" data-toggle="tooltip" data-trigger="focus" title="" data-content="" disabled>'
                tabPanes += '<i class="fas fa-link"></i>'
                tabPanes += '</button>'
                tabPanes += '</a>'
                tabPanes += '</td>'
              }
            }
          }
          idTR++
          checkboxId++
        }
        pId++
        tabPanes += '</tbody>'
        tabPanes += '</table>'
        tabPanes += '</section>'
      }senao{
        continuar()
      }
    }
  	  fechaElementoPrincipal = '</div></div></div></body></html>' 
      logHtml.escrever(tabPanes)
      textoHtml += tabPanes
      textoHtml += fechaElementoPrincipal
      logHtml.escrever(fechaElementoPrincipal)
  
      obj_totais = [
        erros: totalErros_geral,
        avisos: totalAvisos_geral
      ]
  	
  	  /*servico = Http.servico('http://betha-pdc-prevalidacoes.herokuapp.com/api/arquivo')
  	  formulario_post = servico.criarFormulario()
                    		   .parametro("uuid", uUID.trim())
    						   .parametro("nome", nomeArquivoHTML)
    						   .parametro("usuario", usuario.id)
  							   .parametro("idEntidade", idEntidade)
  							   .parametro("dataGeracao", dataGeracao_atual)
    						   .parametro("quantidadeErros", obj_totais.erros)
    						   .parametro("quantidadeAvisos", obj_totais.avisos)
  							   .parametro("quantidadeErrosFixo", obj_totais.erros)
  							   .parametro("quantidadeAvisosFixo", obj_totais.avisos)
    						   .parametro("textoHtml", textoHtml)
  							   .parametro("chave", parametrosBanco)
  							   .POST()*/
    
    /*servico = Http.servico('http://192.168.41.2:3000/api/arquivo')
  	  formulario_post = servico.criarFormulario()
                    		   .parametro("uuid", uUID.trim())
    						   .parametro("nome", nomeArquivoHTML)
    						   .parametro("usuario", usuario.id)
  							   .parametro("idEntidade", idEntidade)
  							   .parametro("dataGeracao", dataGeracao_atual)
    						   .parametro("quantidadeErros", obj_totais.erros)
    						   .parametro("quantidadeAvisos", obj_totais.avisos)
  							   .parametro("quantidadeErrosFixo", obj_totais.erros)
  							   .parametro("quantidadeAvisosFixo", obj_totais.avisos)
    						   .parametro("textoHtml", textoHtml)
  							   .parametro("chave", parametrosBanco)
  							   .POST()*/
  }
}

salvarArquivoHtml = {
	retornar logHtml
}

salvarTextoHtml = {
	retornar textoHtml
}

salvarHtml = { validadorTCE ->
  	dataAtual = Datas.hoje().formatar('dd-MM-yyyy')
  	horaAtual = Datas.hoje().formatar('HH-mm')
  	se(!listaArquivos.isEmpty()){
		retornar Resultado.arquivo(logHtml,'validacoes_'+validadorTCE+'_'+dataAtual+'_'+horaAtual+'.html')
    }
}
 
exportar(
  salvar: commit,
  montaLog: montaArquivoLog,
  insereLogHtml: insereLogHtml,
  montaLogHtml: montaLogHtml,
  salvarHtml: salvarHtml,
  salvarTextoHtml: salvarTextoHtml,
  salvarArquivoHtml: salvarArquivoHtml
)