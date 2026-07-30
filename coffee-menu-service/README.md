# Coffee Menu Service

REST API สำหรับจัดการเมนูร้านกาแฟ (เพิ่ม / ดู / แก้ไข / ลบ) ทำเป็น Mini Project สำหรับวิชา
**CP353002 — Principles of Software Design and Development**

- **ผู้ทำ:** ธนันชัย พันธราช (673380042-8)
- **เทคโนโลยี:** Java 17, Spring Boot 3.3.x, Maven
- **การเก็บข้อมูล:** ใน memory ด้วย `List<Coffee>` ธรรมดา (ยังไม่มีฐานข้อมูล — ข้อมูลจะรีเซ็ตทุกครั้งที่แอปรีสตาร์ท)

## โครงสร้างโปรเจกต์ (Layered Design)

```
src/main/java/com/example/coffeemenu/
├── CoffeeMenuServiceApplication.java   # entry point
├── model/
│   └── Coffee.java                     # data holder (id, name, price)
├── service/
│   └── CoffeeService.java              # business logic + in-memory List<Coffee>
├── controller/
│   └── CoffeeController.java           # HTTP endpoints, delegates to Service only
└── exception/
    ├── CoffeeNotFoundException.java    # thrown when id ไม่เจอ
    ├── ApiError.java                   # โครงสร้าง JSON error response
    └── GlobalExceptionHandler.java     # แปลง exception -> 404 JSON ที่อ่านง่าย
```

Controller ไม่เก็บข้อมูลเอง — ทุกอย่างที่เกี่ยวกับข้อมูล (list, gen id, ค้นหา) อยู่ใน `CoffeeService` เท่านั้น

## วิธีรัน

ต้องมี Java 17+ และ Maven (หรือใช้ `./mvnw` ที่แนบมาถ้ามี)

```bash
mvn spring-boot:run
```

แอปจะรันที่ `http://localhost:8080` และจะมีข้อมูลตัวอย่าง 2 รายการ (Espresso, Latte) ให้ทดสอบทันที

### รัน tests

```bash
mvn test
```

มี unit test ของ Service (`CoffeeServiceTest`) และ integration test ผ่าน MockMvc ของ Controller (`CoffeeControllerTest`) ครอบคลุมทั้ง 5 endpoint หลัก + 404 + search

## Endpoints

| # | Method | Path | คำอธิบาย |
|---|---|---|---|
| 1 | GET | `/coffees` | ดูเมนูทั้งหมด |
| 2 | GET | `/coffees/{id}` | ดูเมนู 1 รายการตาม id (404 ถ้าไม่เจอ) |
| 3 | POST | `/coffees` | เพิ่มเมนูใหม่ |
| 4 | PUT | `/coffees/{id}` | แก้ไขเมนูเดิมตาม id (404 ถ้าไม่เจอ) |
| 5 | DELETE | `/coffees/{id}` | ลบเมนูตาม id (404 ถ้าไม่เจอ) |
| 6 | GET | `/coffees/search?name=...` | (bonus) ค้นหาเมนูจากชื่อ แบบ partial + case-insensitive |

## ตัวอย่างการเรียกด้วย curl

### 1. GET ทั้งหมด

```bash
curl http://localhost:8080/coffees
```

```json
[
  { "id": 1, "name": "Espresso", "price": 45.0 },
  { "id": 2, "name": "Latte",    "price": 55.0 }
]
```

### 2. GET ตาม id

```bash
curl http://localhost:8080/coffees/1
```

```json
{ "id": 1, "name": "Espresso", "price": 45.0 }
```

ถ้า id ไม่เจอ (เช่น `/coffees/999`) จะได้ **404 Not Found**:

```json
{
  "timestamp": "2026-07-29T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Coffee with id 999 not found",
  "path": "/coffees/999"
}
```

### 3. POST เพิ่มเมนูใหม่

```bash
curl -X POST http://localhost:8080/coffees \
     -H "Content-Type: application/json" \
     -d '{"name":"Cappuccino","price":60.0}'
```

```json
{ "id": 3, "name": "Cappuccino", "price": 60.0 }
```

→ HTTP status `201 Created`

### 4. PUT แก้ไข

```bash
curl -X PUT http://localhost:8080/coffees/2 \
     -H "Content-Type: application/json" \
     -d '{"name":"Latte","price":50.0}'
```

```json
{ "id": 2, "name": "Latte", "price": 50.0 }
```

### 5. DELETE ลบ

```bash
curl -X DELETE http://localhost:8080/coffees/3 -i
```

→ HTTP status `204 No Content`

### 6. (Bonus) ค้นหาตามชื่อ

```bash
curl "http://localhost:8080/coffees/search?name=lat"
```

```json
[
  { "id": 2, "name": "Latte", "price": 55.0 }
]
```

ค้นหาแบบ case-insensitive และ partial match (พิมพ์ "LAT", "lat", "atte" ก็เจอ "Latte" เหมือนกัน)

## Troubleshooting

- **415 Unsupported Media Type** ตอน POST/PUT → ลืมใส่ header `Content-Type: application/json`
- **404** ตอน GET/PUT/DELETE → id ที่ระบุไม่มีอยู่ใน list (ดู `message` ใน response body ประกอบ)
- ข้อมูลหายหลังปิด/รีสตาร์ทแอป → เป็นพฤติกรรมที่ตั้งใจไว้ เพราะยังเก็บข้อมูลแบบ in-memory (ดูคำตอบ Discussion ข้อ 3 ในรายงาน)
