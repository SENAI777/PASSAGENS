# 📚 REST API Technical Documentation - Airline Reservation System

This technical documentation provides external partner systems and third-party developers with specifications for integrating with our flight reservation platform.

---

## 🌐 General Information

- **Base URL:** `http://localhost:8080/api`
- **Data Format:** `application/json`
- **Architecture:** RESTful
- **Required Headers:**
  ```http
  Content-Type: application/json
  Accept: application/json
  ```

---

## 🚦 HTTP Status Code Reference

| Status Code | Meaning | Usage |
| :--- | :--- | :--- |
| `200 OK` | Success | Request succeeded and returned data (`GET`, `PUT`). |
| `201 Created` | Resource Created | Resource successfully created. Returns `Location` header with the URI (`POST`). |
| `204 No Content` | Success (No Body) | Resource successfully removed (`DELETE`). |
| `400 Bad Request` | Invalid Request | Business rule validation failed (e.g., origin equals destination). |
| `404 Not Found` | Not Found | Requested entity was not found for the provided ID. |
| `409 Conflict` | Data Conflict | Uniqueness constraint violated (duplicate CPF/Email) or referential integrity constraint. |

---

## 1. 👤 Passengers API (`/api/passengers`)

Manages passenger records, queries, and updates.

### Endpoints & Controller Methods

| Method | Endpoint | Controller Method | Description | Success Status |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/passengers` | `list()` | List all registered passengers | `200 OK` |
| `GET` | `/api/passengers/{id}` | `getById(id)` | Find passenger by ID | `200 OK` / `404 Not Found` |
| `POST` | `/api/passengers` | `create(passenger)` | Register new passenger | `201 Created` / `409 Conflict` |
| `PUT` | `/api/passengers/{id}` | `updatePassenger(id, passenger)` | **Update passenger details** | `200 OK` / `404 Not Found` / `409 Conflict` |
| `DELETE` | `/api/passengers/{id}` | `delete(id)` | Delete passenger record | `204 No Content` / `404 Not Found` / `409 Conflict` |

#### Payload Example (`POST /api/passengers`):
```json
{
  "nome": "John Doe",
  "cpf": "123.456.789-00",
  "idade": 32,
  "email": "john.doe@company.com"
}
```

#### Error Response Example (`409 Conflict`):
```json
{
  "error": "A passenger with this CPF already exists."
}
```

---

## 2. ✈️ Flights API (`/api/flights`)

Manages available flights, destinations, and aircraft details.

### Endpoints & Controller Methods

| Method | Endpoint | Controller Method | Description | Success Status |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/flights` | `list()` | List all flights | `200 OK` |
| `GET` | `/api/flights/{id}` | `getById(id)` | Find flight by ID | `200 OK` / `404 Not Found` |
| `POST` | `/api/flights` | `create(flight)` | Create new flight | `201 Created` / `400 Bad Request` |
| `PUT` | `/api/flights/{id}` | `updateFlight(id, flight)` | **Update flight details** | `200 OK` / `400 Bad Request` / `404 Not Found` |
| `DELETE` | `/api/flights/{id}` | `delete(id)` | Remove flight record | `204 No Content` / `404 Not Found` / `409 Conflict` |

#### Payload Example (`POST /api/flights`):
```json
{
  "origem": "Sao Paulo (GRU)",
  "destino": "Miami (MIA)",
  "horario": "2027-05-20T22:30:00",
  "modeloAviao": "Boeing 777"
}
```

#### Error Response Example (`400 Bad Request`):
```json
{
  "error": "Origin and destination must be different."
}
```

---

## 3. 🎫 Reservations API (`/api/reservations`)

Issues, updates, and cancels flight reservations.

### Endpoints & Controller Methods

| Method | Endpoint | Controller Method | Description | Success Status |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/reservations` | `list()` | List all reservations | `200 OK` |
| `GET` | `/api/reservations/{id}` | `getById(id)` | Find reservation by ID | `200 OK` / `404 Not Found` |
| `POST` | `/api/reservations` | `create(dto)` | Issue new reservation | `201 Created` / `400 Bad Request` |
| `PUT` | `/api/reservations/{id}` | `updateReservation(id, dto)` | **Update reservation fare/baggage** | `200 OK` / `400 Bad Request` / `404 Not Found` |
| `DELETE` | `/api/reservations/{id}` | `delete(id)` | Cancel/delete reservation | `204 No Content` / `404 Not Found` |

#### Automated Operations on Creation (`POST`):
1. **Booking Code Generation:** Cryptographically generated 6-character code (e.g., `K7XQ2M`).
2. **Timestamp Recording:** Automatic system creation timestamp.
3. **Status Setting:** Defaults to `Confirmada`.
4. **Email Confirmation:** Asynchronous HTML confirmation email dispatched to passenger.

#### Payload Example (`ReservationRequestDTO`):
```json
{
  "passengerId": 1,
  "flightId": 2,
  "fare": 750.00,
  "baggageQuantity": 2
}
```

#### Success Response (`201 Created`):
```json
{
  "codReserva": 15,
  "tarifa": 750.00,
  "qtdBagagens": 2,
  "localizador": "K7XQ2M",
  "dataReserva": "2026-11-30T21:00:00",
  "status": "Confirmada",
  "passageiro": {
    "codPassageiro": 1,
    "nome": "John Doe",
    "cpf": "123.456.789-00",
    "email": "john.doe@company.com"
  },
  "voo": {
    "codVoo": 2,
    "origem": "Sao Paulo (GRU)",
    "destino": "Miami (MIA)",
    "horario": "2027-05-20T22:30:00",
    "modeloAviao": "Boeing 777"
  }
}
```

---

## 💻 Quick cURL Examples

```bash
# 1. Register Passenger
curl -X POST http://localhost:8080/api/passengers \
  -H "Content-Type: application/json" \
  -d '{"nome":"Alice Smith","cpf":"111.222.333-44","idade":28,"email":"alice@company.com"}'

# 2. Register Flight
curl -X POST http://localhost:8080/api/flights \
  -H "Content-Type: application/json" \
  -d '{"origem":"Chicago","destino":"London","horario":"2027-06-15T18:00:00","modeloAviao":"Airbus A350"}'

# 3. Issue Reservation
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{"passengerId":1,"flightId":1,"fare":650.00,"baggageQuantity":1}'
```
