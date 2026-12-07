package com.reservas_online.Aplicacao_Reservas.controller.api;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.reservas_online.Aplicacao_Reservas.model.Voo;
import com.reservas_online.Aplicacao_Reservas.service.VooService;
import com.reservas_online.Aplicacao_Reservas.service.VooService.ResultadoSalvar;

@RestController
@RequestMapping("/api/flights")
public class FlightRestController {

    private final VooService vooService;

    public FlightRestController(VooService vooService) {
        this.vooService = vooService;
    }

    @GetMapping
    public List<Voo> list() {
        return vooService.listar().voos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return vooService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Flight not found.")));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Voo flight) {
        ResultadoSalvar resultado = vooService.salvar(flight);
        if (resultado == ResultadoSalvar.ORIGEM_E_DESTINO_IGUAIS) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Origin and destination must be different."));
        }

        URI location = URI.create("/api/flights/" + flight.getCodVoo());
        return ResponseEntity.created(location).body(flight);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFlight(@PathVariable Long id, @RequestBody Voo flight) {
        if (vooService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Flight not found."));
        }

        flight.setCodVoo(id);
        ResultadoSalvar resultado = vooService.salvar(flight);
        if (resultado == ResultadoSalvar.ORIGEM_E_DESTINO_IGUAIS) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Origin and destination must be different."));
        }

        return ResponseEntity.ok(flight);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (vooService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Flight not found."));
        }

        if (!vooService.excluir(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Cannot delete: flight has active reservations."));
        }

        return ResponseEntity.noContent().build();
    }
}
