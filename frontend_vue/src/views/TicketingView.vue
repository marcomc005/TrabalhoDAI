<script setup>
import { Bar } from 'vue-chartjs'
import { Chart as ChartJS, Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale } from 'chart.js'

ChartJS.register(Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale)

const chartData = {
  labels: ['Estudante', 'Sénior', 'Passe Normal', 'Zapping', 'Assinatura', 'Digital'],
  datasets: [
    {
      label: 'Validações (Hoje)',
      backgroundColor: '#14b8a6', // Teal
      borderRadius: 4,
      data: [1420, 850, 2300, 410, 600, 1100]
    }
  ]
}

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: { labels: { color: '#f8fafc' } }
  },
  scales: {
    y: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#94a3b8' } },
    x: { grid: { display: false }, ticks: { color: '#94a3b8' } }
  }
}
</script>

<template>
  <div class="ticketing-view fade-in">
    <div class="summary-cards">
      <div class="glass-panel metric-box highlight">
        <span class="m-label">Validações Totais (24h)</span>
        <span class="m-val fira-code">6,680</span>
      </div>
      <div class="glass-panel metric-box">
        <span class="m-label">Receita Estimada (Zapping)</span>
        <span class="m-val fira-code text-teal">€ 530.40</span>
      </div>
      <div class="glass-panel metric-box">
        <span class="m-label">Anomalias / Rejeições</span>
        <span class="m-val fira-code text-danger">12</span>
      </div>
    </div>

    <div class="chart-container glass-panel mt-4">
      <h3 class="panel-title">Distribuição por Perfil de Passageiro</h3>
      <p class="panel-desc mb-4">Volume de validações por tipo de título de transporte (Equipamentos SAE e Validadores)</p>
      
      <div class="chart-wrapper">
        <Bar :data="chartData" :options="chartOptions" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.summary-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
}
.metric-box {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}
.highlight {
  border-left: 4px solid var(--accent-purple);
}
.m-label { font-size: 0.85rem; color: var(--text-muted); text-transform: uppercase; font-weight: 500; }
.m-val { font-size: 2rem; font-weight: 700; color: var(--text-main); }
.text-teal { color: var(--accent-teal); text-shadow: 0 0 12px rgba(20, 184, 166, 0.4); }
.text-danger { color: var(--danger); text-shadow: 0 0 12px rgba(239, 68, 68, 0.4); }

.mt-4 { margin-top: 1.5rem; }
.mb-4 { margin-bottom: 2rem; }

.panel-title { margin-bottom: 0.25rem; }
.panel-desc { color: var(--text-muted); font-size: 0.85rem; }

.chart-wrapper {
  height: 400px;
  width: 100%;
}
</style>
