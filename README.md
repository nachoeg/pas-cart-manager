# cart-manager

## Funcionalidades

- Crear un carrito para un usuario
- Listar los items del carrito según el `userId`
- Obtener un item específico del carrito por su `itemId`
- Incrementar la cantidad de un item
- Decrementar la cantidad de un item
- Agregar un item al carrito por `userId`
- Eliminar un item del carrito por `itemId`
- Realizar el **checkout** (integración con otros servicios)

---

## Endpoints y ejemplos

> Algunos endpoints pueden requerir autenticación mediante JWT y validación de permisos según el correo del dueño del carrito. En la colección de Postman se encuentra la variable jwt_token con permisos de ADMIN, y jwt_token_buyer_user1 con permisos de BUYER para el usuario con id 1.

> Detalles sobre los pedidos y respuestas a estos endpoints se pueden ver mediante [Swagger-UI](http://localhost:8083/swagger-ui/index.html#/), con el microservicio en ejecución.

> Si se ejecuta con el docker-compose de la entrega este microservicio usa el puerto 8083

### Crear un nuevo carrito

- **Método:** `POST`
- **URL:** `/cart-manager/api/cart`
- **Descripción:** Crea un carrito nuevo para un usuario.

#### Cuerpo de entrada (JSON)

```json
{
  "userId": 102
}
```

### Lista los items del carrito

- **Método:** `GET`
- **URL:** `/cart-manager/api/cart/{userId}/items`
- **Descripción:** Lista los items del carrito de un usuario.

#### Ejemplo
`/cart-manager/api/cart/1/items`

### Obtener un item por su ID

- **Método:** `GET`
- **URL:** `/cart-manager/api/cart/items/{itemId}`
- **Descripción:** Obtiene un item del carrito por su ID.

#### Ejemplo
`/cart-manager/api/cart/items/1`


### Incrementar la cantidad de un item

- **Método:** `POST`
- **URL:** `/cart-manager/api/cart/items/{itemId}/quantity-increment`
- **Descripción:** Incrementa por 1 la cantidad de un item.

#### Ejemplo
`/cart-manager/api/cart/items/3/quantity-increment`

### Decrementar la cantidad de un item

- **Método:** `POST`
- **URL:** `/cart-manager/api/cart/items/{itemId}/quantity-decrement`
- **Descripción:** Decrementa por 1 la cantidad de un item.

#### Ejemplo
`/cart-manager/api/cart/items/3/quantity-decrement`

### Agregar un item

- **Método:** `POST`
- **URL:** `/cart-manager/api/cart/{userId}/items`
- **Descripción:** Agrega un nuevo item al carrito del usuario.

#### Ejemplo
`/cart-manager/api/cart/1/items`

#### Cuerpo de entrada (JSON)

```json
{
  "quantity": 1,
  "productId": 5,
  "productName": "Pinza",
  "price": 4500.0
}
```

### Borrar un item

- **Método:** `DELETE`
- **URL:** `/cart-manager/api/cart/items/{itemId}`
- **Descripción:** Elimina un item del carrito por ID.

#### Ejemplo
`/cart-manager/api/cart/items/1`

### Realizar el checkout

- **Método:** `POST`
- **URL:** `/cart-manager/api/cart/{userId}/checkout`
- **Descripción:** Inicia el proceso de checkout.

#### Ejemplo
`/cart-manager/api/cart/1/checkout`

---

## Diagrama hexagonal

![Diagrama hexagonal de cart-manager](docs/Modelo%20Market%20DDD%20Microservicios-Cart-Corregido.drawio.png)

---


## Tecnologías

- Java 17
- Spring Boot
- Spring Data JPA
- RabbitMQ
- Lombok
- Maven
- Docker
