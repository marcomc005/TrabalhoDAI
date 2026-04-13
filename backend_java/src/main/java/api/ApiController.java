package api;

import backend.Alerta;
import backend.Autocarro;
import backend.Sistema;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final Sistema sistema;

    public ApiController(Sistema sistema) {
        this.sistema = sistema;
    }

    @PostMapping("/autocarros")
    public ResponseEntity<Map<String, String>> registarAutocarro(@RequestBody Map<String, String> payload) {
        try {
            sistema.registarAutocarro(
                payload.get("id"), 
                Integer.parseInt(payload.get("capacidade")),
                payload.get("matricula"),
                payload.get("marca"),
                payload.get("modelo")
            );
            return ResponseEntity.ok(Map.of("status", "sucesso", "mensagem", "Autocarro registado com sucesso!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "erro", "mensagem", e.getMessage()));
        }
    }

    @PostMapping("/leituras")
    public ResponseEntity<Map<String, Object>> registarLeituras(@RequestBody Map<String, String> payload) {
        try {
            int entradas = Integer.parseInt(payload.get("entradas"));
            int saidas = Integer.parseInt(payload.get("saidas"));
            List<Alerta> alertas = sistema.receberLeitura(payload.get("id"), entradas, saidas);

            // Map manual da resposta
            Map<String, Object> response = new HashMap<>();
            response.put("status", "sucesso");
            response.put("alertas", alertas);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "erro", "mensagem", e.getMessage()));
        }
    }

    @GetMapping("/autocarros/{id}")
    public ResponseEntity<Map<String, Object>> consultarAutocarro(@PathVariable String id) {
        try {
            Autocarro a = sistema.obterAutocarro(id);
            return ResponseEntity.ok(Map.of(
                    "status", "sucesso",
                    "id", a.getId(),
                    "matricula", a.getMatricula() != null ? a.getMatricula() : "N/A",
                    "marca", a.getMarca() != null ? a.getMarca() : "N/A",
                    "modelo", a.getModelo() != null ? a.getModelo() : "N/A",
                    "passageirosAtuais", a.getPassageirosAtuais(),
                    "capacidadeMaxima", a.getCapacidadeMaxima(),
                    "taxaOcupacao", a.getTaxaOcupacao() * 100,
                    "numeroAlertas", a.getHistoricoAlertas().size()));
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("status", "erro", "mensagem", e.getMessage()));
        }
    }

    @GetMapping("/autocarros")
    public ResponseEntity<Map<String, Object>> listarAutocarros() {
        try {
            List<Map<String, Object>> lista = sistema.obterTodosAutocarros().stream().map(a -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", a.getId());
                map.put("matricula", a.getMatricula());
                map.put("marca", a.getMarca());
                map.put("modelo", a.getModelo());
                map.put("linhaId", a.getLinhaId() != null ? a.getLinhaId() : "N/A");
                map.put("ocupacao", a.getTaxaOcupacao() * 100);
                map.put("ultimaLeitura", a.getUltimaLeitura() != null ? a.getUltimaLeitura().toString() : "N/A");
                return map;
            }).toList();
            return ResponseEntity.ok(Map.of("status", "sucesso", "autocarros", lista));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("status", "erro", "mensagem", e.getMessage()));
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        try {
            return ResponseEntity.ok(Map.of("status", "sucesso", "dashboard", sistema.obterDadosDashboard()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("status", (Object)"erro", "mensagem", (Object)e.getMessage()));
        }
    }

    @GetMapping("/historico")
    public ResponseEntity<Map<String, Object>> historico() {
        try {
            return ResponseEntity.ok(Map.of("status", "sucesso", "historico", sistema.obterHistoricoPorDia()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("status", (Object)"erro", "mensagem", (Object)e.getMessage()));
        }
    }

    @PostMapping("/linhas")
    public ResponseEntity<Map<String, String>> registarLinha(@RequestBody Map<String, String> payload) {
        try {
            sistema.registarLinha(payload.get("id"), payload.get("nome"));
            return ResponseEntity.ok(Map.of("status", "sucesso", "mensagem", "Linha resolvida"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "erro", "mensagem", e.getMessage()));
        }
    }

    @PostMapping("/linhas/{id}/paragens")
    public ResponseEntity<Map<String, String>> adicionarParagem(@PathVariable String id,
            @RequestBody Map<String, String> payload) {
        try {
            sistema.adicionarParagemALinha(id, payload.get("paragem"));
            return ResponseEntity.ok(Map.of("status", "sucesso", "mensagem", "Paragem inserida com sucesso"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "erro", "mensagem", e.getMessage()));
        }
    }

    @PostMapping("/linhas/{id}/autocarros")
    public ResponseEntity<Map<String, String>> associarAuto(@PathVariable String id,
            @RequestBody Map<String, String> payload) {
        try {
            sistema.associarAutocarroALinha(payload.get("autocarroId"), id);
            return ResponseEntity.ok(Map.of("status", "sucesso", "mensagem", "Associação concluida."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "erro", "mensagem", e.getMessage()));
        }
    }
}
