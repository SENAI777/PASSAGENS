package com.reservas_online.Aplicacao_Reservas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.reservas_online.Aplicacao_Reservas.dto.ReservationRequestDTO;
import com.reservas_online.Aplicacao_Reservas.model.Passageiro;
import com.reservas_online.Aplicacao_Reservas.model.Reserva;
import com.reservas_online.Aplicacao_Reservas.model.Usuario;
import com.reservas_online.Aplicacao_Reservas.model.Voo;
import com.reservas_online.Aplicacao_Reservas.repository.UsuarioRepository;
import com.reservas_online.Aplicacao_Reservas.service.PassageiroService;
import com.reservas_online.Aplicacao_Reservas.service.TokenAutenticacaoService;
import com.reservas_online.Aplicacao_Reservas.service.VooService;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class RestControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PassageiroService passageiroService;

    @Autowired
    private VooService vooService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TokenAutenticacaoService tokenService;

    @MockitoBean
    private JavaMailSender mailSender;

    private String validToken;

    @BeforeEach
    void setupMocks() {
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));

        if (usuarioRepository.findByUsuarioAndSenha("api_test_user", "secret123").isEmpty()) {
            Usuario user = new Usuario();
            user.setUsuario("api_test_user");
            user.setSenha("secret123");
            usuarioRepository.saveAndFlush(user);
        }
        validToken = tokenService.autenticar("api_test_user", "secret123").orElseThrow().token();
    }

    @Test
    void testPassengerEndpointsLifecycle() throws Exception {
        Passageiro passenger = new Passageiro(null, "Global Partner User", "529.982.247-25", 29, "partner@airline.com");

        // 1. POST /api/passengers (create)
        String responseContent = mockMvc.perform(post("/api/passengers")
                .header("Authorization", "Bearer " + validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(passenger)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Global Partner User"))
                .andReturn().getResponse().getContentAsString();

        Passageiro created = objectMapper.readValue(responseContent, Passageiro.class);
        assertThat(created.getCodPassageiro()).isNotNull();

        // 2. GET /api/passengers/{id} (getById)
        mockMvc.perform(get("/api/passengers/" + created.getCodPassageiro())
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("partner@airline.com"));

        // 3. GET /api/passengers (list)
        mockMvc.perform(get("/api/passengers")
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk());

        // 4. PUT /api/passengers/{id} (updatePassenger)
        created.setNome("Global Partner Updated");
        mockMvc.perform(put("/api/passengers/" + created.getCodPassageiro())
                .header("Authorization", "Bearer " + validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Global Partner Updated"));

        // 5. DELETE /api/passengers/{id} (delete)
        mockMvc.perform(delete("/api/passengers/" + created.getCodPassageiro())
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void testFlightEndpointsLifecycle() throws Exception {
        Voo flight = new Voo(null, "Miami", "Sao Paulo", LocalDateTime.of(2027, 8, 20, 22, 0), "Boeing 777-300ER");

        // 1. POST /api/flights (create)
        String responseContent = mockMvc.perform(post("/api/flights")
                .header("Authorization", "Bearer " + validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(flight)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.origem").value("Miami"))
                .andReturn().getResponse().getContentAsString();

        Voo created = objectMapper.readValue(responseContent, Voo.class);
        assertThat(created.getCodVoo()).isNotNull();

        // 2. POST with same origin and destination -> 400 Bad Request
        Voo invalidFlight = new Voo(null, "Miami", "Miami", LocalDateTime.now(), "Boeing 777");
        mockMvc.perform(post("/api/flights")
                .header("Authorization", "Bearer " + validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidFlight)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Origin and destination must be different."));

        // 3. GET /api/flights/{id} (getById)
        mockMvc.perform(get("/api/flights/" + created.getCodVoo())
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destino").value("Sao Paulo"));

        // 4. PUT /api/flights/{id} (updateFlight)
        created.setDestino("Rio de Janeiro");
        mockMvc.perform(put("/api/flights/" + created.getCodVoo())
                .header("Authorization", "Bearer " + validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destino").value("Rio de Janeiro"));

        // 5. DELETE /api/flights/{id} (delete)
        mockMvc.perform(delete("/api/flights/" + created.getCodVoo())
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void testReservationEndpointsLifecycle() throws Exception {
        Passageiro p = new Passageiro(null, "Reservation Test User", "123.456.789-09", 35, "reservation.test@airline.com");
        passageiroService.salvar(p);

        Voo v = new Voo(null, "London", "Lisbon", LocalDateTime.of(2027, 9, 15, 12, 0), "Airbus A321");
        vooService.salvar(v);

        ReservationRequestDTO dto = new ReservationRequestDTO(p.getCodPassageiro(), v.getCodVoo(), new BigDecimal("820.00"), 2);

        // 1. POST /api/reservations (create)
        String responseContent = mockMvc.perform(post("/api/reservations")
                .header("Authorization", "Bearer " + validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.localizador").isNotEmpty())
                .andExpect(jsonPath("$.status").value("Confirmada"))
                .andReturn().getResponse().getContentAsString();

        // 2. PUT /api/reservations/{id} (updateReservation)
        Reserva createdReservation = objectMapper.readValue(responseContent, Reserva.class);
        ReservationRequestDTO updateDto = new ReservationRequestDTO(p.getCodPassageiro(), v.getCodVoo(), new BigDecimal("950.00"), 3);
        mockMvc.perform(put("/api/reservations/" + createdReservation.getCodReserva())
                .header("Authorization", "Bearer " + validToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tarifa").value(950.00))
                .andExpect(jsonPath("$.qtdBagagens").value(3));

        // 3. Attempt to delete passenger with active reservation -> 409 Conflict
        mockMvc.perform(delete("/api/passengers/" + p.getCodPassageiro())
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Cannot delete: passenger has active reservations."));

        // 4. GET /api/reservations (list)
        mockMvc.perform(get("/api/reservations")
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk());

        // 5. DELETE /api/reservations/{id} (delete)
        mockMvc.perform(delete("/api/reservations/" + createdReservation.getCodReserva())
                .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNoContent());
    }
}
