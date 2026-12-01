package com.reservas_online.Aplicacao_Reservas.controller.api;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

import com.reservas_online.Aplicacao_Reservas.dto.ReservationRequestDTO;
import com.reservas_online.Aplicacao_Reservas.model.Passageiro;
import com.reservas_online.Aplicacao_Reservas.model.Reserva;
import com.reservas_online.Aplicacao_Reservas.model.Voo;
import com.reservas_online.Aplicacao_Reservas.service.ReservaService;
import com.reservas_online.Aplicacao_Reservas.service.ReservaService.ResultadoSalvar;
import com.reservas_online.Aplicacao_Reservas.service.ReservaService.StatusSalvar;

@RestController
@RequestMapping("/api/reservations")
public class ReservationRestController {

    private final ReservaService reservaService;

    public ReservationRestController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public List<Reserva> list() {
        return reservaService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return reservaService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Reservation not found.")));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ReservationRequestDTO dto) {
        if (dto.passengerId() == null || dto.flightId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Passenger ID and Flight ID are required."));
        }

        if (dto.fare() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Fare is required."));
        }

        Reserva reserva = new Reserva();
        Passageiro passageiro = new Passageiro();
        passageiro.setCodPassageiro(dto.passengerId());
        reserva.setPassageiro(passageiro);

        Voo voo = new Voo();
        voo.setCodVoo(dto.flightId());
        reserva.setVoo(voo);

        reserva.setTarifa(dto.fare());
        reserva.setQtdBagagens(dto.baggageQuantity() != null ? dto.baggageQuantity() : 0);

        ResultadoSalvar resultado = reservaService.salvar(reserva);

        if (resultado.status() == StatusSalvar.DADOS_INVALIDOS) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Passenger or flight not found."));
        }

        Reserva salva = resultado.reserva();
        URI location = URI.create("/api/reservations/" + salva.getCodReserva());
        return ResponseEntity.created(location).body(salva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateReservation(@PathVariable Long id, @RequestBody ReservationRequestDTO dto) {
        Optional<Reserva> existente = reservaService.buscarPorId(id);
        if (existente.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Reservation not found."));
        }

        Reserva reserva = new Reserva();
        reserva.setCodReserva(id);
        reserva.setTarifa(dto.fare() != null ? dto.fare() : existente.get().getTarifa());
        reserva.setQtdBagagens(dto.baggageQuantity() != null ? dto.baggageQuantity() : existente.get().getQtdBagagens());

        Passageiro passageiro = new Passageiro();
        passageiro.setCodPassageiro(dto.passengerId() != null ? dto.passengerId() : existente.get().getPassageiro().getCodPassageiro());
        reserva.setPassageiro(passageiro);

        Voo voo = new Voo();
        voo.setCodVoo(dto.flightId() != null ? dto.flightId() : existente.get().getVoo().getCodVoo());
        reserva.setVoo(voo);

        ResultadoSalvar resultado = reservaService.salvar(reserva);

        if (resultado.status() == StatusSalvar.DADOS_INVALIDOS) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Passenger or flight not found."));
        }
        if (resultado.status() == StatusSalvar.NAO_ENCONTRADA) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Reservation not found."));
        }

        return ResponseEntity.ok(resultado.reserva());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (reservaService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Reservation not found."));
        }

        reservaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
