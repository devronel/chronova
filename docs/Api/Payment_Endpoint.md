## Create a payment
`POST /api/payments`

### Headers
| Header          | Required | Description                          |
| --------------- | -------- | ------------------------------------ |
| Authorization   | Yes      | X-API-KEY sk_test_...                |
| Idempotency-Key | No       | Prevents duplicate payments on retry |
| Content-Type    | Yes      | application/json                     |

### Request body
| Field            | Type    | Required | Description                   |
| ---------------- | ------- | -------- | ----------------------------- |
| amount           | integer | Yes      | Smallest unit, greater than 0 |
| currency         | string  | Yes      | 3-letter code, e.g. PHP       |
| successUrl       | string  | Yes      | Redirect after payment        |
| cancelUrl        | string  | No       | Redirect on failure           |
| description      | string  | No       | Shown on checkout, max 255    |
| reference        | string  | No       | Your own order number         |
| expiresInMinutes | integer | No       | 5 to 1440, default 30         |

### Example request
```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Authorization: X-API-KEY sk_test_..." \
  -H "Content-Type: application/json" \
  -d '{"amount":10000,"currency":"PHP","successUrl":"https://shop.test/ok"}'
```

### Success response: 201 Created
```json
{ "id": "pay_...", "status": "pending", "checkout_url": "..." }
```

### Errors
| Status | type                 | When                           |
| ------ | -------------------- | ------------------------------ |
| 401    | unauthorized         | Bad API key                    |
| 409    | idempotency_conflict | Key reused with different body |
| 422    | validation_error     | Invalid field (see `field`)    |
| 404    | resource_not_found   | Merchant not found             |

### Notes
Anything the merchant might trip over, like "redirect the customer to checkout_url".

## Get payment
`GET /api/payments/{id}`

### Headers
| Header        | Required | Description           |
| ------------- | -------- | --------------------- |
| Authorization | Yes      | X-API-KEY sk_test_... |
| Content-Type  | Yes      | application/json      |


### Example request
```bash
curl -X GET http://localhost:8080/api/payments/pay_8f3k29xqLm4Tz1vB \
  -H "Authorization: Bearer sk_test_..." \
```

### Success response: 200 OK
```json
{ "id": "pay_...", "status": "pending", "checkout_url": "..." }
```

### Errors
| Status | type               | When             |
| ------ | ------------------ | ---------------- |
| 404    | resource_not_found | No payment found |
| 401    | unauthorized       | Bad API key      |

### Notes
Anything the merchant might trip over, like "redirect the customer to checkout_url".