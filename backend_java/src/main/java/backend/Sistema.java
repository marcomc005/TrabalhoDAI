package backend;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

public class Sistema {
    private final RepositorioAutocarros repositorioAutocarros;
    private final RepositorioClientes repositorioClientes;
    private final RepositorioLeituras repositorioLeituras;
    private final RepositorioAlertas repositorioAlertas;
    private final RepositorioClientesAlertas repositorioClientesAlertas;
    private final RepositorioLinhas repositorioLinhas;
    private final ThresholdsAlerta thresholdsAlerta;

    public Sistema() {
        this(new ThresholdsAlerta());
    }

    public Sistema(ThresholdsAlerta thresholdsAlerta) {
        this.repositorioAutocarros = new RepositorioAutocarros();
        this.repositorioClientes = new RepositorioClientes();
        this.repositorioLeituras = new RepositorioLeituras();
        this.repositorioAlertas = new RepositorioAlertas();
        this.repositorioClientesAlertas = new RepositorioClientesAlertas();
        this.repositorioLinhas = new RepositorioLinhas();
        this.thresholdsAlerta = thresholdsAlerta;
    }

    // Construtor para testes — usa repositórios em memória sem BD
    protected Sistema(RepositorioAutocarros repAutocarros, RepositorioClientes repClientes,
            RepositorioLeituras repLeituras, RepositorioAlertas repAlertas,
            RepositorioClientesAlertas repClientesAlertas, ThresholdsAlerta thresholdsAlerta) {
        this.repositorioAutocarros = repAutocarros;
        this.repositorioClientes = repClientes;
        this.repositorioLeituras = repLeituras;
        this.repositorioAlertas = repAlertas;
        this.repositorioClientesAlertas = repClientesAlertas;
        this.repositorioLinhas = new RepositorioLinhas();
        this.thresholdsAlerta = thresholdsAlerta;
    }

    public void registarAutocarro(String id, int capacidadeMaxima) {
        registarAutocarro(id, capacidadeMaxima, null, null, null);
    }

    public void registarAutocarro(String id, int capacidadeMaxima, String matricula, String marca, String modelo) {
        repositorioAutocarros.guardar(new Autocarro(id, capacidadeMaxima, matricula, marca, modelo));
    }

    public void registarCliente(String id, String nome) {
        repositorioClientes.guardar(new Cliente(id, nome));
    }

    public void registarLinha(String id, String nome) {
        repositorioLinhas.guardar(new Linha(id, nome));
    }

    public void adicionarParagemALinha(String linhaId, String nomeParagem) {
        Linha linha = repositorioLinhas.procurarPorId(linhaId)
                .orElseThrow(() -> new NoSuchElementException("Linha nao encontrada: " + linhaId));
        linha.adicionarParagem(new Paragem(nomeParagem));
    }

    public void associarAutocarroALinha(String autocarroId, String linhaId) {
        Autocarro autocarro = obterAutocarro(autocarroId);
        Linha linha = repositorioLinhas.procurarPorId(linhaId)
                .orElseThrow(() -> new NoSuchElementException("Linha nao encontrada: " + linhaId));
        autocarro.setLinhaId(linha.getId());
        repositorioAutocarros.atualizarEstado(autocarro);
    }

    public List<Alerta> receberLeitura(String autocarroId, int entradas, int saidas) {
        return receberLeitura(autocarroId, entradas, saidas, LocalDateTime.now());
    }

    public List<Alerta> receberLeitura(String autocarroId, int entradas, int saidas, LocalDateTime timestamp) {
        Autocarro autocarro = repositorioAutocarros.procurarPorId(autocarroId)
                .orElseThrow(() -> new NoSuchElementException("Autocarro nao encontrado: " + autocarroId));

        LeituraContagem leitura = new LeituraContagem(entradas, saidas, timestamp);
        List<Alerta> alertas = autocarro.processarLeitura(leitura, thresholdsAlerta);

        repositorioLeituras.guardar(autocarroId, leitura);
        List<Long> alertaIds = repositorioAlertas.guardarTodos(alertas);

        for (Cliente cliente : repositorioClientes.listarTodos()) {
            repositorioClientesAlertas.guardar(cliente.getId(), alertaIds);
        }

        repositorioAutocarros.atualizarEstado(autocarro);
        notificarClientes(alertas);
        return alertas;
    }

    public Autocarro obterAutocarro(String autocarroId) {
        return repositorioAutocarros.procurarPorId(autocarroId)
                .orElseThrow(() -> new NoSuchElementException("Autocarro nao encontrado: " + autocarroId));
    }

    private void notificarClientes(List<Alerta> alertas) {
        if (alertas.isEmpty())
            return;
        for (Cliente cliente : repositorioClientes.listarTodos()) {
            cliente.receberAlertas(alertas);
        }
    }

    public String obterDashboardAnalitico() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== DASHBOARD ANALITICO (TUB) ===\n");

        double somaTaxas = 0.0;
        int volumeTotalPassageiros = 0;
        int totalAutocarros = repositorioAutocarros.listarTodos().size();

        for (Autocarro a : repositorioAutocarros.listarTodos()) {
            somaTaxas += a.getTaxaOcupacao();
            volumeTotalPassageiros += a.getTotalPassageirosTransportados();
        }

        double taxaOcupacaoMedia = totalAutocarros == 0 ? 0 : (somaTaxas / totalAutocarros) * 100;
        sb.append(String.format("-> Taxa de Ocupacao Media da Frota: %.2f%%\n", taxaOcupacaoMedia));
        sb.append("-> Volume Total de Passageiros Transportados: ").append(volumeTotalPassageiros).append("\n");

        sb.append("\n--- VOLUME DE PASSAGEIROS POR LINHA E HORA ---\n");
        for (Autocarro a : repositorioAutocarros.listarTodos()) {
            sb.append(" -> Veiculo/Linha: ").append(a.getId()).append("\n");
            java.util.Map<Integer, Integer> volumePorHora = a.obterVolumePorHora();
            if (volumePorHora.isEmpty()) {
                sb.append("    (Sem registos)\n");
            } else {
                for (java.util.Map.Entry<Integer, Integer> entry : volumePorHora.entrySet()) {
                    sb.append(String.format("    %02dh00 - %02dh59: %d passageiros\n",
                            entry.getKey(), entry.getKey(), entry.getValue()));
                }
            }
        }

        sb.append("\n--- VEICULOS EM LOTAÇAO CRITICA ---\n");
        boolean temCriticos = false;
        for (Autocarro a : repositorioAutocarros.listarTodos()) {
            if (a.getTaxaOcupacao() >= thresholdsAlerta.getLimiteOcupacao()) {
                sb.append(String.format(" [!] %s (Lotacao a %.0f%%)\n",
                        a.getId(), a.getTaxaOcupacao() * 100));
                temCriticos = true;
            }
        }
        if (!temCriticos) {
            sb.append(" (Nenhum veiculo em estado critico neste momento)\n");
        }

        sb.append("=================================\n");
        return sb.toString();
    }

    public java.util.Map<String, Object> obterDadosDashboard() {
        java.util.Map<String, Object> dashboard = new java.util.HashMap<>();

        double somaTaxas = 0.0;
        int volumeTotalPassageiros = 0;
        int totalAutocarros = repositorioAutocarros.listarTodos().size();

        java.util.List<java.util.Map<String, Object>> autocarrosCriticos = new java.util.ArrayList<>();

        for (Autocarro a : repositorioAutocarros.listarTodos()) {
            somaTaxas += a.getTaxaOcupacao();
            volumeTotalPassageiros += a.getTotalPassageirosTransportados();

            if (a.getTaxaOcupacao() >= thresholdsAlerta.getLimiteOcupacao()) {
                java.util.Map<String, Object> critico = new java.util.HashMap<>();
                critico.put("id", a.getId());
                critico.put("taxaOcupacao", a.getTaxaOcupacao() * 100);
                autocarrosCriticos.add(critico);
            }
        }

        java.util.List<java.util.Map<String, Object>> avisos = new java.util.ArrayList<>();
        for (Alerta alerta : repositorioAlertas.listarAlertasRecentes(15)) {
            java.util.Map<String, Object> aviso = new java.util.HashMap<>();
            aviso.put("autocarroId", alerta.getAutocarroId());
            aviso.put("mensagem", alerta.getMensagem());
            aviso.put("tipo", alerta.getTipo().toString());
            aviso.put("timestamp", alerta.getTimestamp().toString());
            avisos.add(aviso);
        }

        double taxaOcupacaoMedia = totalAutocarros == 0 ? 0 : (somaTaxas / totalAutocarros) * 100;

        dashboard.put("taxaOcupacaoMedia", taxaOcupacaoMedia);
        dashboard.put("volumeTotalPassageiros", volumeTotalPassageiros);
        dashboard.put("totalAutocarros", totalAutocarros);
        dashboard.put("autocarrosCriticos", autocarrosCriticos);
        dashboard.put("avisosRecentes", avisos);

        return dashboard;
    }

    public List<Autocarro> obterTodosAutocarros() {
        return new java.util.ArrayList<>(repositorioAutocarros.listarTodos());
    }

    public java.util.Map<String, java.util.Map<String, java.util.Map<String, Integer>>> obterHistoricoPorDia() {
        return repositorioLeituras.obterHistoricoPorDia();
    }
}