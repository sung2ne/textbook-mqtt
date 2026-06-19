let chartInstance = null;
const MAX_POINTS = 60;

function initChart() {
  const ctx = document.getElementById('chart').getContext('2d');
  chartInstance = new Chart(ctx, {
    type: 'line',
    data: {
      labels: [],
      datasets: [
        {
          label: '온도 (°C)',
          data: [],
          borderColor: '#ef4444',
          backgroundColor: 'rgba(239,68,68,0.15)',
          tension: 0.25,
          yAxisID: 'yTemp',
        },
        {
          label: '습도 (%)',
          data: [],
          borderColor: '#3b82f6',
          backgroundColor: 'rgba(59,130,246,0.15)',
          tension: 0.25,
          yAxisID: 'yHum',
        },
      ],
    },
    options: {
      responsive: true,
      animation: false,
      interaction: { mode: 'index', intersect: false },
      scales: {
        yTemp: {
          type: 'linear',
          position: 'left',
          title: { display: true, text: '온도' },
        },
        yHum: {
          type: 'linear',
          position: 'right',
          grid: { drawOnChartArea: false },
          title: { display: true, text: '습도' },
        },
      },
    },
  });
}

function pushChartPoint(kind, value) {
  if (!chartInstance) return;

  const label = new Date().toLocaleTimeString();
  const data = chartInstance.data;
  const tempDs = data.datasets[0].data;
  const humDs = data.datasets[1].data;

  // 라벨은 두 시리즈가 공유한다. 새 라벨을 추가하고 오래된 값을 자른다.
  data.labels.push(label);
  if (data.labels.length > MAX_POINTS) {
    data.labels.shift();
  }

  // 해당 종류만 값을 넣고 나머지는 null 로 채워 위치를 맞춘다.
  tempDs.push(kind === 'temperature' ? value : null);
  humDs.push(kind === 'humidity' ? value : null);

  if (tempDs.length > MAX_POINTS) tempDs.shift();
  if (humDs.length > MAX_POINTS) humDs.shift();

  chartInstance.update('none');
}
