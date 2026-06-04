# Backend — Super Ozono Global

API REST desarrollada con **Spring Boot 3**, **Java 17**, **MySQL** y **PayPal Sandbox** para procesar compras de una mini tienda online.

---

# Tecnologías utilizadas

* Java 17
* Spring Boot 3
* MySQL 8
* Maven
* PayPal Sandbox
* Swagger / OpenAPI

---

# Requisitos previos

Antes de ejecutar el proyecto debes tener instalado:

* Java 17 o superior
* MySQL 8 o superior
* Maven (opcional, el proyecto incluye Maven Wrapper)
* Cuenta de PayPal Developer Sandbox

---

# 1. Clonar el repositorio

```bash
git clone URL_DEL_REPOSITORIO
```

Entrar a la carpeta del backend:

```bash
cd backend
```

---

# 2. Crear la base de datos

Abrir MySQL y ejecutar:

```sql
CREATE DATABASE IF NOT EXISTS super_ozono;
```

---

# 3. Configurar variables de entorno (.env)

El backend carga las credenciales desde el archivo **`backend/.env`**.

## Crear el archivo .env

Desde la carpeta `backend/`:

### Windows PowerShell

```powershell
copy .env.example .env
```

### Git Bash o CMD

```bash
cp .env.example .env
```

## Editar credenciales PayPal

Abre `backend/.env` y reemplaza:

```env
PAYPAL_CLIENT_ID=tu_client_id_sandbox
PAYPAL_CLIENT_SECRET=tu_client_secret_sandbox
```

Por las credenciales de tu cuenta [PayPal Developer Sandbox](https://developer.paypal.com/dashboard/).

> **Importante:** `.env` no se sube a Git (está en `.gitignore`). Solo sube `.env.example`.

---

# 4. Variables disponibles en .env

| Variable | Descripción |
|----------|-------------|
| `DB_URL` | URL JDBC de MySQL |
| `DB_USERNAME` | Usuario MySQL |
| `DB_PASSWORD` | Contraseña MySQL |
| `PAYPAL_CLIENT_ID` | Client ID Sandbox |
| `PAYPAL_CLIENT_SECRET` | Client Secret Sandbox |
| `PAYPAL_BASE_URL` | URL API PayPal (Sandbox por defecto) |

---

# 5. Ejecutar el backend

Desde la carpeta `backend/`:

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / Mac

```bash
./mvnw spring-boot:run
```

Servidor: **http://localhost:8080**

---

# 6. Configuración de MySQL (opcional)

Valores por defecto en `.env.example`:

| Variable | Valor |
|----------|-------|
| DB_URL | jdbc:mysql://localhost:3306/super_ozono |
| DB_USERNAME | root |
| DB_PASSWORD | 12345 |

---

# 7. Verificar que el backend inició correctamente

Si todo salió bien verás algo similar a:

```text
Tomcat started on port(s): 8080
Started BackendApplication
```

Servidor disponible en:

```text
http://localhost:8080
```

---

# 8. Swagger — Documentación de la API

Una vez iniciado el backend puedes acceder a Swagger:

## Swagger UI

```text
http://localhost:8080/docs
```

## OpenAPI JSON

```text
http://localhost:8080/docs/openapi.json
```

---

# Endpoints principales

| Método | Endpoint                  | Descripción                           |
| ------ | ------------------------- | ------------------------------------- |
| POST   | /api/paypal/create-order  | Crea una orden en PayPal              |
| POST   | /api/paypal/capture-order | Captura el pago y guarda la orden     |
| GET    | /api/orders               | Lista todas las órdenes               |
| GET    | /api/paypal/productos     | Obtiene catálogo de productos         |
| GET    | /api/paypal/client-id     | Obtiene el Client ID para el frontend |

---

# Ejemplos de uso

## Crear orden

### Request

```json
POST /api/paypal/create-order

{
  "productIds": [1, 2]
}
```

---

## Capturar orden

### Request

```json
POST /api/paypal/capture-order

{
  "paypalOrderId": "XXXXXXXX",
  "productIds": [1, 2]
}
```

---

# Productos disponibles

| ID | Producto            | Precio |
| -- | ------------------- | ------ |
| 1  | Biozono Biocida 2.0 | $25    |
| 2  | Biosuelos Biozono   | $30    |
| 3  | Bioinductor         | $35    |

---

# Estructura del proyecto

```text
backend/
├── src/main/java/com/superozono/backend/
│   ├── controller/    # Controladores REST
│   ├── service/       # Lógica de negocio
│   ├── entity/        # Entidades JPA
│   ├── repository/    # Repositorios JPA
│   ├── dto/           # Requests y Responses
│   └── config/        # Configuración general
│
└── src/main/resources/
    ├── application.properties
    └── application-local.properties.example
```

---

# Seguridad implementada

* El backend calcula los precios reales.
* El frontend nunca maneja el CLIENT_SECRET.
* Validación de productos antes de procesar pagos.
* Prevención de pagos duplicados.
* Uso de variables de entorno para información sensible.

---

# Notas importantes

* El backend debe estar ejecutándose antes de iniciar el frontend.
* Las órdenes exitosas se almacenan en la tabla `orders`.
* Hibernate actualiza automáticamente las tablas usando:

```properties
spring.jpa.hibernate.ddl-auto=update
```

* El archivo:

```text
application-local.properties
```

está incluido en `.gitignore` y no debe subirse al repositorio.

---

# Flujo de compra

1. El usuario selecciona productos desde el frontend.
2. El backend crea la orden en PayPal Sandbox.
3. El usuario aprueba el pago en PayPal.
4. El backend captura el pago.
5. La orden se guarda en MySQL con estado `COMPLETED`.
6. El frontend muestra confirmación de compra.

---

# Prueba técnica

Proyecto realizado para la prueba técnica de Super Ozono Global.
