# Calculator API

API REST que expone operaciones aritméticas protegidas mediante autenticación **OAuth2 + JWT con clave asimétrica RSA**.

---

## Tabla de contenidos

- [Tecnologías](#tecnologías)
- [Requisitos previos](#requisitos-previos)
- [Configuración de variables de entorno](#configuración-de-variables-de-entorno)
- [API externa utilizada: Mailboxlayer](#api-externa-utilizada-mailboxlayer)
- [Lógica de validación de email](#lógica-de-validación-de-email)
- [Endpoints](#endpoints)
- [Autenticación](#autenticación)
- [Ejemplos de uso](#ejemplos-de-uso)


## Requisitos previos

- Java 17+
- PostgreSQL corriendo en `localhost:5432` con base de datos `postgres`
- Par de claves RSA (privada y pública) en formato PEM PKCS#8 / X.509

### Generar claves RSA

```bash
# Clave privada (PKCS#8)
openssl genpkey -algorithm RSA -out private-key.pem -pkeyopt rsa_keygen_bits:2048

# Clave pública (X.509)
openssl rsa -pubout -in private-key.pem -out public-key.pem
```

---

## Configuración de variables de entorno

El proyecto utiliza las siguientes variables de entorno que **no deben incluirse en el código fuente**:

| Variable | Descripción | Ejemplo |
|---|---|---|
| `mailboxlayer_access_key` | API key de Mailboxlayer para validar emails | `abc123def456` |
| `path-secret` | Ruta absoluta al archivo de clave privada RSA | `C:\keys\private-key.pem` |

### Ejemplo en `application.properties`

```properties
# Clave de API externa de validación de email
email.api-key=${mailboxlayer_access_key}

# Rutas a las claves RSA
path_secret=${path-secret}
path_public=C:\Users\tu_usuario\public-key.pem

# OAuth2 Resource Server (clave pública en classpath)
spring.security.oauth2.resourceserver.jwt.public-key-location=classpath:public-key.pem
```

### Cómo inyectar las variables

**Linux / macOS**
```bash
export mailboxlayer_access_key=tu_api_key_aqui
export path-secret=/home/usuario/keys/private-key.pem
```

**Windows (PowerShell)**
```powershell
$env:mailboxlayer_access_key = "tu_api_key_aqui"
$env:path-secret = "C:\Users\usuario\keys\private-key.pem"
```

**IntelliJ IDEA**
`Run > Edit Configurations > Environment Variables`

---

## API externa utilizada: Mailboxlayer

### Razón de la elección

Se eligió **[Mailboxlayer](https://mailboxlayer.com/)** como servicio de validación de emails por las siguientes razones:

1. **Documentación clara y legible**: la documentación oficial presenta de forma muy directa cada parámetro de la API, los campos de respuesta y los posibles códigos de error, lo que facilitó la integración en poco tiempo.
2. **Validación en dos capas**: a diferencia de soluciones que solo verifican el formato del email, Mailboxlayer realiza una verificación **SMTP real** (comprueba si el servidor de correo del dominio acepta el buzón), lo que eleva la calidad del filtrado.
3. **Respuesta estructurada**: devuelve un JSON con múltiples atributos útiles (`format_valid`, `smtp_check`, `mx_found`, `disposable`, `score`, etc.), permitiendo aplicar criterios de aceptación granulares.
4. **Plan gratuito funcional**: tiene un tier gratuito adecuado para desarrollo y pruebas.

### Configuración de la API key

```properties
# En application.properties (usando variable de entorno)
email.api-key=${mailboxlayer_access_key}
```

```java
// En EmailValidatorService.java
@Value("${email.api-key}")
private String access_key;
```

### Endpoint utilizado

```
GET http://apilayer.net/api/check?access_key=API_KEY&email=EMAIL&smtp=1
```

| Parámetro | Valor | Descripción |
|---|---|---|
| `access_key` | tu API key | Credencial de autenticación |
| `email` | email a validar | Dirección a verificar |
| `smtp` | `1` | Activa la verificación SMTP real |

---

## Lógica de validación de email

La validación se aplica **únicamente en el registro** (`POST /api/auth/register`).

Un email es **aceptado** si y solo si cumple **ambas** condiciones simultáneamente:

```
formatValid == true  AND  smtpCheck == true
```

### Detalle de cada condición

| Campo | Descripción | Consecuencia si falla |
|---|---|---|
| `format_valid` | El email cumple el estándar RFC 5322 (estructura `usuario@dominio.ext`) | Se rechaza el registro |
| `smtp_check` | El servidor SMTP del dominio confirmó que el buzón existe y acepta mensajes | Se rechaza el registro |

### Flujo de decisión

```
POST /api/auth/register
        │
        ▼
EmailValidatorService.validateEmail(email)
        │
        ▼
┌───────────────────────────────┐
│  formatValid && smtpCheck ?   │
└───────────────────────────────┘
        │                   │
       YES                  NO
        │                   │
        ▼                   ▼
 Crear usuario        HTTP 400
 HTTP 200             "Email validation failed"
                      "[ Disposable email addresses
                         are not allowed ]"
```

**Ejemplo de respuesta rechazada:**
```json
{
  "status": "400",
  "message": "Email validation failed",
  "detail": "[ Disposable  email  addresses are not allowed]"
}
```

**Ejemplo de respuesta aceptada:**
```json
{
  "status": "201",
  "message": "created successfully",
  "detail": "[]"
}
```

---

## Endpoints

### Autenticación (públicos)

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/auth/register` | Registro de nuevo usuario |
| `POST` | `/api/auth/login` | Login — devuelve JWT en `detail` |

### Calculadora (requieren JWT)

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/calculate` | Realiza una operación aritmética |

### Historial (requieren JWT)

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/history` | Lista paginada de operaciones |
| `GET` | `/api/history/{id}` | Detalle de una operación |
| `DELETE` | `/api/history/{id}` | Elimina una operación |

#### Parámetros de `GET /api/history`

| Parámetro | Tipo | Requerido | Descripción | Ejemplo |
|---|---|---|---|---|
| `operation` | `OperationType` | No | Filtrar por tipo de operación | `ADD`, `MULTIPLY` |
| `startDate` | `ISO 8601 DateTime` | No | Inicio del rango de fechas | `2024-01-01T00:00:00` |
| `endDate` | `ISO 8601 DateTime` | No | Fin del rango de fechas | `2024-12-31T23:59:59` |
| `page` | `int` | No (def. `0`) | Número de página | `0` |
| `size` | `int` | No (def. `10`) | Tamaño de página | `10` |
| `sortBy` | `String` | No (def. `timestamp`) | Campo de ordenamiento | `timestamp`, `result` |
| `sortDir` | `String` | No (def. `DESC`) | Dirección del orden | `ASC`, `DESC` |

---

## Autenticación

El token JWT se obtiene en el login dentro del campo `detail`, envuelto en corchetes:

```json
{
  "status": "201",
  "message": "authenticated successfully",
  "detail": "[eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyQGV4YW1wbGUuY29tIn0.SIGNATURE]"
}
```

Para consumir endpoints protegidos, extraer el token (sin los `[` `]`) e incluirlo en el header:

```http
Authorization: Bearer eyJhbGciOiJSUzI1NiJ9...
```

### Características del JWT

- **Algoritmo**: RSA (asimétrico) — firmado con clave privada, verificado con clave pública
- **Subject (`sub`)**: email del usuario
- **Expiración**: 1 minuto desde la emisión

---

## Ejemplos de uso

### Registrar usuario
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","email":"alice@example.com","password":"secret"}'
```

### Hacer login
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"secret"}'
```

### Realizar cálculo
```bash
curl -X POST http://localhost:8081/api/calculate \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer TU_TOKEN_AQUI" \
  -d '{"operation":"ADD","operandA":10.5,"operandB":4.5}'
```

### Consultar historial con filtros
```bash
curl "http://localhost:8081/api/history?operation=ADD&startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59&page=0&size=5&sortDir=DESC" \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

### Obtener operación por ID
```bash
curl http://localhost:8081/api/history/1 \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

### Eliminar operación
```bash
curl -X DELETE http://localhost:8081/api/history/1 \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

### Tipos de operación disponibles

| Enum | Operación |
|---|---|
| `ADD` | Suma |
| `SUBTRACT` | Resta |
| `MULTIPLY` | Multiplicación |
| `DIVIDE` | División |
| `POWER` | Potencia |
| `MODULUS` | Módulo (resto) |
| `AVERAGE` | Promedio |
| `PERCENTAGE` | Porcentaje (`a * b / 100`) |
