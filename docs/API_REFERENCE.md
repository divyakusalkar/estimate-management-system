# API Reference - Estimate Management System

Complete documentation of all REST API endpoints.

## Base Configuration

- **Base URL**: `http://localhost:8080/api`
- **Content-Type**: `application/json`
- **Response Format**: JSON with standard envelope

## Response Format

All responses follow this format:

**Success Response:**
```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": { /* response data */ }
}
```

**Error Response:**
```json
{
  "success": false,
  "error": "ERROR_CODE",
  "message": "Error description"
}
```

## Endpoints

### 1. Get All Estimates

Retrieve all estimates with pagination and sorting.

**Request:**
```
GET /estimates?page=0&size=10&sortBy=estimateId&direction=DESC
```

**Query Parameters:**
| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| page | integer | 0 | Zero-based page number |
| size | integer | 10 | Number of records per page |
| sortBy | string | estimateId | Field to sort by |
| direction | string | DESC | ASC or DESC |

**Response Example:**
```json
{
  "success": true,
  "message": "Estimates retrieved successfully",
  "data": {
    "content": [
      {
        "estimateId": 1,
        "chainId": "CHAIN001",
        "groupName": "Group A",
        "brandName": "Brand X",
        "zoneName": "Zone North",
        "deliveryDate": "2025-04-15T10:00:00",
        "deliveryDetails": "Special handling required",
        "totalCost": 5000.00,
        "createdAt": "2025-03-27T10:00:00",
        "updatedAt": "2025-03-27T10:00:00",
        "services": [
          {
            "id": 1,
            "serviceName": "Consulting",
            "quantity": 10,
            "costPerUnit": 500.00,
            "totalCost": 5000.00
          }
        ]
      }
    ],
    "pageNumber": 0,
    "pageSize": 10,
    "totalElements": 25,
    "totalPages": 3
  }
}
```

**HTTP Status Codes:**
- `200 OK` - Success
- `500 INTERNAL_SERVER_ERROR` - Server error

---

### 2. Search Estimates

Search estimates by Chain ID or Brand name.

**Request:**
```
GET /estimates/search?searchTerm=CHAIN001&page=0&size=10
```

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| searchTerm | string | Yes | Search term for Chain ID or Brand |
| page | integer | No | Page number (default: 0) |
| size | integer | No | Page size (default: 10) |

**cURL Example:**
```bash
curl "http://localhost:8080/api/estimates/search?searchTerm=CHAIN&page=0&size=10"
```

**Response:** Same as Get All Estimates

**HTTP Status Codes:**
- `200 OK` - Success
- `500 INTERNAL_SERVER_ERROR` - Server error

---

### 3. Filter by Date Range

Filter estimates by delivery date range.

**Request:**
```
GET /estimates/filter?startDate=2025-01-01T00:00:00&endDate=2025-12-31T23:59:59&page=0&size=10
```

**Query Parameters:**
| Parameter | Type | Required | Format | Description |
|-----------|------|----------|--------|-------------|
| startDate | datetime | Yes | ISO 8601 | Start date and time |
| endDate | datetime | Yes | ISO 8601 | End date and time |
| page | integer | No | - | Page number (default: 0) |
| size | integer | No | - | Page size (default: 10) |

**cURL Example:**
```bash
curl "http://localhost:8080/api/estimates/filter?startDate=2025-01-01T00:00:00&endDate=2025-12-31T23:59:59"
```

**HTTP Status Codes:**
- `200 OK` - Success
- `400 BAD_REQUEST` - Invalid date range
- `500 INTERNAL_SERVER_ERROR` - Server error

---

### 4. Get Estimate by ID

Retrieve a specific estimate by ID with all associated services.

**Request:**
```
GET /estimates/{id}
```

**Path Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| id | number | Estimate ID |

**cURL Example:**
```bash
curl "http://localhost:8080/api/estimates/1"
```

**Response Example:**
```json
{
  "success": true,
  "message": "Estimate retrieved successfully",
  "data": {
    "estimateId": 1,
    "chainId": "CHAIN001",
    "groupName": "Group A",
    "brandName": "Brand X",
    "zoneName": "Zone North",
    "deliveryDate": "2025-04-15T10:00:00",
    "deliveryDetails": "Special handling required",
    "totalCost": 5000.00,
    "createdAt": "2025-03-27T10:00:00",
    "updatedAt": "2025-03-27T10:00:00",
    "services": [
      {
        "id": 1,
        "serviceName": "Consulting",
        "quantity": 10,
        "costPerUnit": 500.00,
        "totalCost": 5000.00
      }
    ]
  }
}
```

**HTTP Status Codes:**
- `200 OK` - Success
- `404 NOT_FOUND` - Estimate not found
- `500 INTERNAL_SERVER_ERROR` - Server error

---

### 5. Create Estimate

Create a new estimate with one or more services.

**Request:**
```
POST /estimates
Content-Type: application/json
```

**Request Body:**
```json
{
  "chainId": "CHAIN001",
  "groupName": "Group A",
  "brandName": "Brand X",
  "zoneName": "Zone North",
  "deliveryDate": "2025-04-15T10:00:00",
  "deliveryDetails": "Special handling required",
  "services": [
    {
      "serviceName": "Consulting",
      "quantity": 10,
      "costPerUnit": 500.00
    },
    {
      "serviceName": "Implementation",
      "quantity": 5,
      "costPerUnit": 200.00
    }
  ]
}
```

**Validation Rules:**
- `chainId`: Required, max 50 characters
- `groupName`: Required, max 100 characters
- `brandName`: Required, max 100 characters
- `zoneName`: Required, max 100 characters
- `deliveryDate`: Required, valid datetime
- `deliveryDetails`: Optional
- `services`: Required, at least one service
  - `serviceName`: Required, max 100 characters
  - `quantity`: Required, must be > 0
  - `costPerUnit`: Required, must be > 0

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/api/estimates" \
  -H "Content-Type: application/json" \
  -d '{
    "chainId": "CHAIN001",
    "groupName": "Group A",
    "brandName": "Brand X",
    "zoneName": "Zone North",
    "deliveryDate": "2025-04-15T10:00:00",
    "deliveryDetails": "Special handling",
    "services": [{
      "serviceName": "Consulting",
      "quantity": 10,
      "costPerUnit": 500.00
    }]
  }'
```

**Response Example:**
```json
{
  "success": true,
  "message": "Estimate created successfully",
  "data": {
    "estimateId": 1,
    "chainId": "CHAIN001",
    "groupName": "Group A",
    "brandName": "Brand X",
    "zoneName": "Zone North",
    "deliveryDate": "2025-04-15T10:00:00",
    "deliveryDetails": "Special handling",
    "totalCost": 5000.00,
    "createdAt": "2025-03-27T10:00:00",
    "updatedAt": "2025-03-27T10:00:00",
    "services": [
      {
        "id": 1,
        "serviceName": "Consulting",
        "quantity": 10,
        "costPerUnit": 500.00,
        "totalCost": 5000.00
      }
    ]
  }
}
```

**HTTP Status Codes:**
- `201 CREATED` - Estimate created successfully
- `400 BAD_REQUEST` - Validation error
- `500 INTERNAL_SERVER_ERROR` - Server error

---

### 6. Update Estimate

Update an existing estimate and its services.

**Request:**
```
PUT /estimates/{id}
Content-Type: application/json
```

**Path Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| id | number | Estimate ID to update |

**Request Body:** Same as Create Estimate

**cURL Example:**
```bash
curl -X PUT "http://localhost:8080/api/estimates/1" \
  -H "Content-Type: application/json" \
  -d '{
    "chainId": "CHAIN001",
    "groupName": "Group A Updated",
    "brandName": "Brand X",
    "zoneName": "Zone North",
    "deliveryDate": "2025-05-15T10:00:00",
    "deliveryDetails": "Updated details",
    "services": [{
      "serviceName": "Consulting",
      "quantity": 12,
      "costPerUnit": 500.00
    }]
  }'
```

**Response:** Same structure as Create Estimate

**HTTP Status Codes:**
- `200 OK` - Estimate updated successfully
- `400 BAD_REQUEST` - Validation error
- `404 NOT_FOUND` - Estimate not found
- `500 INTERNAL_SERVER_ERROR` - Server error

---

### 7. Delete Estimate

Delete an estimate and all associated services.

**Request:**
```
DELETE /estimates/{id}
```

**Path Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| id | number | Estimate ID to delete |

**cURL Example:**
```bash
curl -X DELETE "http://localhost:8080/api/estimates/1"
```

**Response Example:**
```json
{
  "success": true,
  "message": "Estimate deleted successfully",
  "data": null
}
```

**HTTP Status Codes:**
- `200 OK` - Estimate deleted successfully
- `404 NOT_FOUND` - Estimate not found
- `500 INTERNAL_SERVER_ERROR` - Server error

---

## Error Codes

| Code | HTTP Status | Description |
|------|-------------|-------------|
| NOT_FOUND | 404 | Resource not found |
| VALIDATION_ERROR | 400 | Validation failed |
| INTERNAL_SERVER_ERROR | 500 | Server error occurred |

## Data Types

### Estimate Object

```json
{
  "estimateId": number,
  "chainId": string (1-50 chars),
  "groupName": string (1-100 chars),
  "brandName": string (1-100 chars),
  "zoneName": string (1-100 chars),
  "deliveryDate": datetime (ISO 8601),
  "deliveryDetails": string (optional),
  "totalCost": decimal,
  "createdAt": datetime,
  "updatedAt": datetime,
  "services": [EstimateService]
}
```

### EstimateService Object

```json
{
  "id": number,
  "serviceName": string (1-100 chars),
  "quantity": number (> 0),
  "costPerUnit": decimal (> 0),
  "totalCost": decimal
}
```

### PaginatedResponse

```json
{
  "content": [Estimate],
  "pageNumber": number,
  "pageSize": number,
  "totalElements": number,
  "totalPages": number
}
```

## Testing

### Postman Collection

Can be imported into Postman for testing:

1. Open Postman
2. Create new requests for each endpoint
3. Use examples provided above
4. Test with different query parameters

### Command Line Testing

Using cURL or similar tools:

```bash
# Get all estimates
curl "http://localhost:8080/api/estimates"

# Search
curl "http://localhost:8080/api/estimates/search?searchTerm=CHAIN"

# Create
curl -X POST "http://localhost:8080/api/estimates" \
  -H "Content-Type: application/json" \
  -d '{"chainId":"CHAIN001",...}'

# Update
curl -X PUT "http://localhost:8080/api/estimates/1" \
  -H "Content-Type: application/json" \
  -d '{"chainId":"CHAIN001",...}'

# Delete
curl -X DELETE "http://localhost:8080/api/estimates/1"
```

## Rate Limiting

Currently, no rate limiting is implemented. For production deployment, consider implementing rate limiting.

## Authentication

Currently, no authentication is implemented. For production deployment, implement:
- JWT tokens
- Role-based access control
- User authentication

## Version

**API Version**: 1.0.0
**Last Updated**: March 27, 2025

---

For issues or questions, please refer to README.md or SETUP.md
