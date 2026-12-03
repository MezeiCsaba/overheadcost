google.charts.setOnLoadCallback(drawElectricityChart);


function drawElectricityChart() {
    const container = document.getElementById("chart_div");
    if (!container || !Array.isArray(chartDataLists) || chartDataLists.length === 0) return;
    const { width, height } = getChartDimensions(container);
    const narrowChart = width < 500;
    const chartAreaLeft = Math.min(48, Math.max(32, width * 0.13));
    const chartAreaWidth = Math.max(1, Math.min(width * 0.90, width - chartAreaLeft - 8));
    var data = new google.visualization.DataTable();
    data.addColumn('string', 'Month');
    data.addColumn('number', 'Buy');
    data.addColumn('number', 'Sell');
    data.addColumn('number', 'Solar');
    data.addColumn('number', 'CalcCons');

    for (var i = 0; i < chartDataLists.length; i++) {
        var rowData = [];
        rowData.push(chartDataLists[i].date);
        rowData.push(chartDataLists[i].t180);
        rowData.push(chartDataLists[i].t280);
        rowData.push(chartDataLists[i].solar);
        rowData.push(chartDataLists[i].consumption);
        data.addRow(rowData);
    }

    var options = {
        title: 'Electricity consumption per month [kWh]',
        titleTextStyle: {
            color: 'white',
            fontSize: 14,
            bold: false
        },
        fontName: 'Arial',
        vAxis: { format: 'decimal', textStyle: { fontSize: 11, color: 'white' } },
        hAxis: {
            showTextEvery: 1,
            slantedText: narrowChart,
            slantedTextAngle: 90,
            textStyle: { fontSize: narrowChart ? 8 : 11, color: 'white' }
        },
        chartArea: { left: chartAreaLeft, top: 55, width: chartAreaWidth, height: '68%', backgroundColor: 'transparent' },
        bar: { groupWidth: '85%' },
        legend: 'none',
        height: height,
        width: width,
        fontSize: 12,
        colors: ['Crimson', 'ForestGreen', 'Gold', 'DodgerBlue'],

        backgroundColor: 'transparent'
    };

    var chart = new google.visualization.ColumnChart(container);
    chart.draw(data, options);
};



