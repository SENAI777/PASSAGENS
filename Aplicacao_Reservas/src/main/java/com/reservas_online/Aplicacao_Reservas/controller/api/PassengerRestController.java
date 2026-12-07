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

import com.reservas_online.Aplicacao_Reservas.model.Passageiro;
import com.reservas_online.Aplicacao_Reservas.service.PassageiroService;
import com.reservas_online.Aplicacao_Reservas.service.PassageiroService.ResultadoSalvar;

@RestController
@RequestMapping("/api/passengers")
public class PassengerRestController {

    private final PassageiroService passageiroService;

    public PassengerRestController(PassageiroService passageiroService) {
        this.passageiroService = passageiroService;
    }

    @GetMapping
    public List<Passageiro> list() {
        return passageiroService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return passageiroService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Passenger not found.")));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Passageiro passenger) {
        ResultadoSalvar resultado = passageiroService.salvar(passenger);
        if (resultado == ResultadoSalvar.CPF_INVALIDO) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "The provided CPF is invalid."));
        }
        if (resultado == ResultadoSalvar.CPF_DUPLICADO) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "A passenger with this CPF already exists."));
        }
        if (resultado == ResultadoSalvar.EMAIL_DUPLICADO) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "A passenger with this email already exists."));
        }

        URI location = URI.create("/api/passengers/" + passenger.getCodPassageiro());
        return ResponseEntity.created(location).body(passenger);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePassenger(@PathVariable Long id, @RequestBody Passageiro passenger) {
        if (passageiroService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Passenger not found."));
        }

        passenger.setCodPassageiro(id);
        ResultadoSalvar resultado = passageiroService.salvar(passenger);

        if (resultado == ResultadoSalvar.CPF_INVALIDO) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "The provided CPF is invalid."));
        }
        if (resultado == ResultadoSalvar.CPF_DUPLICADO) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Another passenger with this CPF already exists."));
        }
        if (resultado == ResultadoSalvar.EMAIL_DUPLICADO) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Another passenger with this email already exists."));
        }

        return ResponseEntity.ok(passenger);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (passageiroService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Passenger not found."));
        }

        if (!passageiroService.excluir(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Cannot delete: passenger has active reservations."));
        }

        return ResponseEntity.noContent().build();
    }
}
