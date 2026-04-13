<script setup>
import { MapPin, Route, Settings2 } from 'lucide-vue-next'
</script>

<template>
  <div class="network-view fade-in">
    <div class="header-overlay glass-panel">
      <div>
        <h3 class="panel-title"><Route class="icon-inline"/> Gestão da Rede GTFS</h3>
        <p class="panel-desc">Vertical 3.1: Visualizador unificado de rotas, paragens e horários</p>
      </div>
      <div class="filter-group">
        <select class="input-field minimal">
          <option>Todas as Linhas</option>
          <option>Linha 7 (Celeirós - S. Vitor)</option>
          <option>Linha 43 (Estação - Universidade)</option>
        </select>
        <button class="btn btn-secondary"><Settings2 :size="18"/></button>
      </div>
    </div>

    <div class="map-container glass-panel">
      <div class="mock-map">
        <div class="map-grid"></div>
        <!-- Mock Nodes -->
        <div class="node" style="top: 30%; left: 40%;"><MapPin color="#ef4444"/></div>
        <div class="node" style="top: 50%; left: 60%;"><div class="bus-marker">43</div></div>
        <div class="node" style="top: 70%; left: 30%;"><MapPin color="#ef4444"/></div>
        <svg class="routes-overlay" width="100%" height="100%">
          <path d="M 400 200 C 500 200, 600 350, 600 350 S 500 450, 300 450" stroke="#06b6d4" stroke-width="4" fill="transparent" opacity="0.6"/>
        </svg>
        <div class="map-label">Dados do Sig / OpenStreetMap a Carregar...</div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.network-view {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  height: calc(100vh - 120px);
}
.header-overlay {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 2rem;
}
.panel-title { display: flex; align-items: center; gap: 0.5rem; margin-bottom: 0.25rem; }
.panel-desc { color: var(--text-muted); font-size: 0.85rem; margin: 0; }
.icon-inline { color: var(--accent-blue); }

.filter-group { display: flex; gap: 1rem; align-items: center; }
.minimal { padding: 0.5rem 1rem; width: 250px; background: rgba(0,0,0,0.3); }

.map-container {
  flex: 1;
  position: relative;
  overflow: hidden;
  padding: 0;
}
.mock-map {
  width: 100%;
  height: 100%;
  background: #020617;
  position: relative;
  overflow: hidden;
}
.map-grid {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background-image: 
    linear-gradient(rgba(6, 182, 212, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(6, 182, 212, 0.1) 1px, transparent 1px);
  background-size: 40px 40px;
  opacity: 0.5;
}
.routes-overlay {
  position: absolute;
  top: 0; left: 0;
  width: 100%; height: 100%;
  z-index: 1;
}
.node {
  position: absolute;
  z-index: 2;
  transform: translate(-50%, -50%);
}
.bus-marker {
  background: var(--accent-blue);
  color: #fff;
  width: 32px; height: 32px;
  display: flex; justify-content: center; align-items: center;
  border-radius: 50%;
  font-weight: 700; font-size: 0.8rem;
  box-shadow: 0 0 16px rgba(6, 182, 212, 0.6);
  border: 2px solid #fff;
}
.map-label {
  position: absolute;
  bottom: 2rem; left: 2rem;
  background: var(--bg-surface);
  padding: 0.75rem 1.5rem;
  border-radius: 0.5rem;
  border: 1px solid var(--border-light);
  color: var(--text-muted);
  font-size: 0.85rem;
  z-index: 5;
}
</style>
