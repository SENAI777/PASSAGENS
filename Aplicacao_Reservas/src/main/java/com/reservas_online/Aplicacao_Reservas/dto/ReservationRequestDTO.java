package com.reservas_online.Aplicacao_Reservas.dto;

import java.math.BigDecimal;

public record ReservationRequestDTO(
        Long passengerId,
        Long flightId,
        BigDecimal fare,
        Integer baggageQuantity
) {
}
