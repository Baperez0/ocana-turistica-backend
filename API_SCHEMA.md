# API Schema - Ocana Turistica Backend

**Base URL:** `http://localhost:8080/api`
**Version:** 1.0.0
**Autenticacion:** Bearer Token (JWT)

---

## Autenticacion

Todos los endpoints protegidos requieren el header:
```
Authorization: Bearer <token>
```

---

## 1. AUTH (`/api/auth`)

### POST `/auth/register`
Registrar nuevo usuario.

**Request:**
```json
{
  "name": "string (requerido)",
  "email": "string (requerido, email valido)",
  "password": "string (requerido, min 6 caracteres)"
}
```

**Response 200:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "uuid",
    "name": "string",
    "email": "string",
    "role": "USER | ADMIN | BUSINESS_OWNER",
    "avatarUrl": "string | null",
    "isVerified": false,
    "createdAt": "2024-01-15T10:30:00"
  }
}
```

---

### POST `/auth/login`
Iniciar sesion.

**Request:**
```json
{
  "email": "string",
  "password": "string"
}
```

**Response 200:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "uuid",
    "name": "string",
    "email": "string",
    "role": "USER | ADMIN | BUSINESS_OWNER",
    "avatarUrl": "string | null",
    "isVerified": true,
    "createdAt": "2024-01-15T10:30:00"
  }
}
```

---

### POST `/auth/logout` 🔒
Cerrar sesion.

**Response 200:**
```json
{
  "message": "Logged out successfully"
}
```

---

### POST `/auth/refresh-token` 🔒
Renovar token JWT.

**Headers:**
```
Authorization: Bearer <token_actual>
```

**Response 200:**
```json
{
  "token": "nuevo_token_jwt...",
  "user": { ... }
}
```

---

### POST `/auth/forgot-password`
Solicitar restablecimiento de password.

**Request:**
```json
{
  "email": "string"
}
```

**Response 200:**
```json
{
  "message": "Password reset email sent"
}
```

---

### POST `/auth/reset-password`
Restablecer password con token.

**Request:**
```json
{
  "token": "string (del email)",
  "newPassword": "string"
}
```

**Response 200:**
```json
{
  "message": "Password reset successfully"
}
```

---

### GET `/auth/verify-email?token=xxx`
Verificar email del usuario.

**Response 200:**
```json
{
  "message": "Email verified successfully"
}
```

---

### GET `/auth/me` 🔒
Obtener usuario actual.

**Response 200:**
```json
{
  "id": "uuid",
  "name": "string",
  "email": "string",
  "phone": "string | null",
  "role": "USER | ADMIN | BUSINESS_OWNER",
  "avatarUrl": "string | null",
  "isVerified": true,
  "createdAt": "2024-01-15T10:30:00"
}
```

---

## 2. USERS (`/api/users`)

### PUT `/users/me` 🔒
Actualizar perfil.

**Request:**
```json
{
  "name": "string (opcional)",
  "phone": "string (opcional)"
}
```

**Response 200:**
```json
{
  "id": "uuid",
  "name": "string",
  "email": "string",
  "phone": "string | null",
  "role": "USER",
  "avatarUrl": "string | null",
  "isVerified": true,
  "createdAt": "2024-01-15T10:30:00"
}
```

---

### PUT `/users/me/avatar` 🔒
Actualizar avatar.

**Request:**
```json
{
  "avatarUrl": "string (URL de la imagen)"
}
```

**Response 200:** UserDTO

---

### PUT `/users/me/password` 🔒
Cambiar password.

**Request:**
```json
{
  "currentPassword": "string",
  "newPassword": "string"
}
```

**Response 200:**
```json
{
  "message": "Password updated successfully"
}
```

---

### DELETE `/users/me` 🔒
Eliminar cuenta (soft delete).

**Response 200:**
```json
{
  "message": "Account deleted successfully"
}
```

---

## 3. CATEGORIES (`/api/categories`)

### GET `/categories`
Listar todas las categorias.

**Response 200:**
```json
[
  {
    "id": "uuid",
    "name": "Museos",
    "description": "Museos y galerias de arte",
    "icon": "museum",
    "color": "#4A90D9",
    "displayOrder": 1
  },
  {
    "id": "uuid",
    "name": "Parques",
    "description": "Parques naturales",
    "icon": "park",
    "color": "#27AE60",
    "displayOrder": 2
  }
]
```

---

### GET `/categories/{id}`
Obtener categoria por ID.

**Response 200:** CategoryDTO

---

## 4. SPOTS TURISTICOS (`/api/spots`)

### GET `/spots`
Listar spots turisticos.

**Query Params:**
| Param | Tipo | Default | Descripcion |
|-------|------|---------|-------------|
| categoryId | uuid | - | Filtrar por categoria |
| page | int | 0 | Numero de pagina |
| size | int | 20 | Items por pagina |
| sortBy | string | createdAt | Campo para ordenar |
| sortDirection | string | DESC | ASC o DESC |

**Response 200:**
```json
{
  "content": [
    {
      "id": "uuid",
      "name": "Museo Casa de la Cultura",
      "description": "Descripcion completa...",
      "shortDescription": "Descripcion corta",
      "address": "Calle 10 #5-20",
      "latitude": 8.2345,
      "longitude": -73.3456,
      "phone": "+57 315 123 4567",
      "website": "https://museo.com",
      "isFree": false,
      "price": 5000.00,
      "isFeatured": true,
      "status": "ACTIVE",
      "avgRating": 4.5,
      "reviewCount": 25,
      "openingHours": {
        "monday": { "open": "08:00", "close": "18:00", "closed": false },
        "tuesday": { "open": "08:00", "close": "18:00", "closed": false },
        "sunday": { "open": null, "close": null, "closed": true }
      },
      "images": [
        {
          "id": "uuid",
          "imageUrl": "https://...",
          "isPrimary": true,
          "displayOrder": 1
        }
      ],
      "category": {
        "id": "uuid",
        "name": "Museos",
        "icon": "museum",
        "color": "#4A90D9"
      },
      "createdAt": "2024-01-15T10:30:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 50,
  "totalPages": 3,
  "first": true,
  "last": false
}
```

---

### GET `/spots/{id}`
Obtener spot por ID.

**Response 200:** TouristSpotDTO

---

### GET `/spots/featured`
Listar spots destacados.

**Response 200:** TouristSpotDTO[]

---

### GET `/spots/search`
Buscar spots.

**Query Params:**
| Param | Tipo | Descripcion |
|-------|------|-------------|
| q | string | Texto a buscar |
| page | int | Pagina |
| size | int | Items por pagina |

**Response 200:** Page<TouristSpotDTO>

---

### GET `/spots/nearby`
Spots cercanos a ubicacion.

**Query Params:**
| Param | Tipo | Default | Descripcion |
|-------|------|---------|-------------|
| lat | double | requerido | Latitud |
| lng | double | requerido | Longitud |
| radius | double | 5.0 | Radio en km |

**Response 200:** TouristSpotDTO[]

---

### GET `/spots/category/{categoryId}`
Spots por categoria.

**Response 200:** Page<TouristSpotDTO>

---

### POST `/spots/{id}/favorite` 🔒
Agregar a favoritos.

**Response 201:**
```json
{
  "id": "uuid",
  "favoritableType": "SPOT",
  "favoritableId": "uuid",
  "name": "Museo Casa de la Cultura",
  "imageUrl": "https://...",
  "createdAt": "2024-01-15T10:30:00"
}
```

---

### DELETE `/spots/{id}/favorite` 🔒
Quitar de favoritos.

**Response 200:**
```json
{
  "message": "Removed from favorites"
}
```

---

### GET `/spots/{id}/favorite` 🔒
Verificar si es favorito.

**Response 200:**
```json
{
  "isFavorite": true
}
```

---

### POST `/spots/{id}/visited` 🔒
Marcar como visitado.

**Request:**
```json
{
  "notes": "string (opcional)"
}
```

**Response 201:**
```json
{
  "id": "uuid",
  "placeType": "SPOT",
  "placeId": "uuid",
  "name": "Museo Casa de la Cultura",
  "imageUrl": "https://...",
  "visitedAt": "2024-01-15T10:30:00",
  "notes": "Excelente visita"
}
```

---

### GET `/spots/{id}/reviews`
Listar reviews del spot.

**Query Params:**
| Param | Tipo | Default |
|-------|------|---------|
| page | int | 0 |
| size | int | 20 |

**Response 200:**
```json
{
  "content": [
    {
      "id": "uuid",
      "rating": 4.5,
      "comment": "Muy buen lugar...",
      "isVerified": true,
      "helpfulCount": 5,
      "user": {
        "id": "uuid",
        "name": "Juan Perez",
        "avatarUrl": "https://..."
      },
      "createdAt": "2024-01-15T10:30:00"
    }
  ],
  "totalElements": 25,
  "totalPages": 2
}
```

---

### POST `/spots/{id}/reviews` 🔒
Crear review.

**Request:**
```json
{
  "rating": 4.5,
  "comment": "string (opcional)"
}
```

**Response 201:** ReviewDTO

---

## 5. HOTELS (`/api/hotels`)

### GET `/hotels`
Listar hoteles.

**Query Params:**
| Param | Tipo | Descripcion |
|-------|------|-------------|
| stars | int | Filtrar por estrellas (1-5) |
| priceRange | string | BUDGET, MID, LUXURY |
| page | int | Pagina |
| size | int | Items por pagina |

**Response 200:**
```json
{
  "content": [
    {
      "id": "uuid",
      "name": "Hotel Plaza Colonial",
      "description": "Hotel de lujo...",
      "address": "Calle 5 #10-25",
      "latitude": 8.2345,
      "longitude": -73.3456,
      "phone": "+57 315 123 4567",
      "email": "info@hotel.com",
      "website": "https://hotel.com",
      "stars": 4,
      "priceRange": "MID",
      "amenities": ["wifi", "pool", "parking", "restaurant"],
      "avgRating": 4.2,
      "reviewCount": 45,
      "isVerified": true,
      "createdAt": "2024-01-15T10:30:00"
    }
  ],
  "totalElements": 15,
  "totalPages": 1
}
```

---

### GET `/hotels/{id}`
Obtener hotel por ID.

**Response 200:** HotelDTO

---

### GET `/hotels/search?q=xxx`
Buscar hoteles.

**Response 200:** Page<HotelDTO>

---

### GET `/hotels/nearby?lat=x&lng=y&radius=5`
Hoteles cercanos.

**Response 200:** HotelDTO[]

---

### POST `/hotels/{id}/favorite` 🔒
### DELETE `/hotels/{id}/favorite` 🔒
### GET `/hotels/{id}/favorite` 🔒
### POST `/hotels/{id}/visited` 🔒
### GET `/hotels/{id}/reviews`
### POST `/hotels/{id}/reviews` 🔒

*(Misma estructura que spots)*

---

## 6. RESTAURANTS (`/api/restaurants`)

### GET `/restaurants`
Listar restaurantes.

**Query Params:**
| Param | Tipo | Descripcion |
|-------|------|-------------|
| cuisine | string | Tipo de cocina |
| priceRange | string | CHEAP, MODERATE, EXPENSIVE |
| page | int | Pagina |
| size | int | Items por pagina |

**Response 200:**
```json
{
  "content": [
    {
      "id": "uuid",
      "name": "Restaurante El Colonial",
      "description": "Comida tipica...",
      "cuisineType": "Colombiana",
      "address": "Carrera 8 #15-30",
      "latitude": 8.2345,
      "longitude": -73.3456,
      "phone": "+57 315 123 4567",
      "priceRange": "MODERATE",
      "openingHours": {
        "monday": { "open": "11:00", "close": "22:00", "closed": false },
        "sunday": { "open": "12:00", "close": "20:00", "closed": false }
      },
      "avgRating": 4.3,
      "reviewCount": 120,
      "isVerified": true,
      "createdAt": "2024-01-15T10:30:00"
    }
  ],
  "totalElements": 30,
  "totalPages": 2
}
```

---

### GET `/restaurants/{id}`
### GET `/restaurants/search?q=xxx`
### GET `/restaurants/nearby?lat=x&lng=y`
### POST `/restaurants/{id}/favorite` 🔒
### DELETE `/restaurants/{id}/favorite` 🔒
### GET `/restaurants/{id}/favorite` 🔒
### POST `/restaurants/{id}/visited` 🔒
### GET `/restaurants/{id}/reviews`
### POST `/restaurants/{id}/reviews` 🔒

*(Misma estructura que spots)*

---

## 7. EVENTS (`/api/events`)

### GET `/events`
Listar eventos.

**Query Params:**
| Param | Tipo | Descripcion |
|-------|------|-------------|
| category | string | CULTURAL, MUSIC, SPORT, GASTRONOMY, RELIGIOUS |
| page | int | Pagina |
| size | int | Items por pagina |

**Response 200:**
```json
{
  "content": [
    {
      "id": "uuid",
      "title": "Festival de la Cultura",
      "description": "Gran festival anual...",
      "imageUrl": "https://...",
      "location": "Plaza Principal",
      "latitude": 8.2345,
      "longitude": -73.3456,
      "startDate": "2024-03-15T10:00:00",
      "endDate": "2024-03-17T22:00:00",
      "category": "CULTURAL",
      "isFree": true,
      "price": null,
      "status": "UPCOMING",
      "organizer": {
        "id": "uuid",
        "name": "Alcaldia de Ocana"
      },
      "createdAt": "2024-01-15T10:30:00"
    }
  ],
  "totalElements": 10,
  "totalPages": 1
}
```

---

### GET `/events/{id}`
Obtener evento por ID.

**Response 200:** EventDTO

---

### GET `/events/upcoming`
Proximos eventos.

**Response 200:** EventDTO[]

---

## 8. SEARCH (`/api/search`)

### GET `/search`
Busqueda global.

**Query Params:**
| Param | Tipo | Descripcion |
|-------|------|-------------|
| q | string | Texto a buscar |
| type | string | all, spots, hotels, restaurants |
| page | int | Pagina |
| size | int | Items por pagina |

**Response 200:**
```json
{
  "content": [
    {
      "id": "uuid",
      "type": "SPOT",
      "name": "Museo Casa de la Cultura",
      "description": "Museo historico...",
      "imageUrl": "https://...",
      "avgRating": 4.5,
      "reviewCount": 25,
      "latitude": 8.2345,
      "longitude": -73.3456
    },
    {
      "id": "uuid",
      "type": "HOTEL",
      "name": "Hotel Museo Colonial",
      "description": "Hotel con museo...",
      "imageUrl": null,
      "avgRating": 4.0,
      "reviewCount": 15,
      "latitude": 8.2340,
      "longitude": -73.3450
    },
    {
      "id": "uuid",
      "type": "RESTAURANT",
      "name": "Museo Cafe",
      "description": "Cafe tematico...",
      "imageUrl": null,
      "avgRating": 4.2,
      "reviewCount": 30,
      "latitude": 8.2350,
      "longitude": -73.3460
    }
  ],
  "totalElements": 3,
  "totalPages": 1
}
```

---

## 9. FAVORITES (`/api/favorites`)

### GET `/favorites` 🔒
Listar todos los favoritos del usuario.

**Query Params:**
| Param | Tipo | Descripcion |
|-------|------|-------------|
| type | string | SPOT, HOTEL, RESTAURANT (opcional) |

**Response 200:**
```json
[
  {
    "id": "uuid",
    "favoritableType": "SPOT",
    "favoritableId": "uuid",
    "name": "Museo Casa de la Cultura",
    "imageUrl": "https://...",
    "createdAt": "2024-01-15T10:30:00"
  },
  {
    "id": "uuid",
    "favoritableType": "HOTEL",
    "favoritableId": "uuid",
    "name": "Hotel Plaza Colonial",
    "imageUrl": null,
    "createdAt": "2024-01-14T15:20:00"
  }
]
```

---

## 10. VISITED (`/api/visited`)

### GET `/visited` 🔒
Listar lugares visitados por el usuario.

**Response 200:**
```json
[
  {
    "id": "uuid",
    "placeType": "SPOT",
    "placeId": "uuid",
    "name": "Museo Casa de la Cultura",
    "imageUrl": "https://...",
    "visitedAt": "2024-01-15T10:30:00",
    "notes": "Excelente visita, muy recomendado"
  },
  {
    "id": "uuid",
    "placeType": "RESTAURANT",
    "placeId": "uuid",
    "name": "Restaurante El Colonial",
    "imageUrl": null,
    "visitedAt": "2024-01-10T19:00:00",
    "notes": null
  }
]
```

---

## 11. REVIEWS (`/api/reviews`)

### DELETE `/reviews/{id}` 🔒
Eliminar review (solo el autor puede eliminar).

**Response 200:**
```json
{
  "message": "Review deleted successfully"
}
```

---

## Codigos de Error

| Codigo | Descripcion |
|--------|-------------|
| 400 | Bad Request - Datos invalidos |
| 401 | Unauthorized - Token faltante o invalido |
| 403 | Forbidden - Sin permisos |
| 404 | Not Found - Recurso no encontrado |
| 409 | Conflict - Recurso ya existe (ej: email duplicado) |
| 500 | Internal Server Error |

**Formato de Error:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Email already exists",
  "path": "/api/auth/register"
}
```

---

## Enums

### UserRole
```
USER | ADMIN | BUSINESS_OWNER
```

### SpotStatus
```
ACTIVE | INACTIVE | PENDING
```

### EventCategory
```
CULTURAL | MUSIC | SPORT | GASTRONOMY | RELIGIOUS
```

### EventStatus
```
UPCOMING | ONGOING | FINISHED | CANCELLED
```

### HotelPriceRange
```
BUDGET | MID | LUXURY
```

### RestaurantPriceRange
```
CHEAP | MODERATE | EXPENSIVE
```

### FavoritableType / ReviewableType
```
SPOT | HOTEL | RESTAURANT | EVENT
```

### PlaceType
```
SPOT | HOTEL | RESTAURANT
```

---

## Tipos de Datos

### OpeningHours
```typescript
{
  [day: string]: {
    open: string | null;    // "08:00"
    close: string | null;   // "18:00"
    closed: boolean;        // true si esta cerrado
  }
}
// Dias: monday, tuesday, wednesday, thursday, friday, saturday, sunday
```

### Pagination Response
```typescript
{
  content: T[];
  pageable: {
    pageNumber: number;
    pageSize: number;
    sort: { sorted: boolean; unsorted: boolean; }
  };
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}
```

---

## Notas para Frontend

1. **Autenticacion**: Guardar el token en localStorage/SecureStorage y enviarlo en cada request protegido.

2. **Paginacion**: Todos los listados usan paginacion. Verificar `last: true` para saber si hay mas paginas.

3. **Imagenes**: Los spots tienen array de imagenes, hoteles y restaurantes no tienen campo de imagen actualmente.

4. **Favoritos/Visitados**: Usar los endpoints especificos de cada entidad (`/spots/{id}/favorite`, etc.)

5. **Busqueda Global**: `/api/search` busca en spots, hoteles y restaurantes simultaneamente.

6. **UUIDs**: Todos los IDs son UUID v4 en formato string.

7. **Fechas**: Formato ISO 8601 (`2024-01-15T10:30:00`).

8. **CORS**: En desarrollo, permitido desde `localhost:*`.
