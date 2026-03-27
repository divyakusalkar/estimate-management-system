# Development Guide - Estimate Management System

Comprehensive guide for developers working on this project.

## Table of Contents

1. [Project Architecture](#project-architecture)
2. [Backend Development](#backend-development)
3. [Frontend Development](#frontend-development)
4. [Database Design](#database-design)
5. [Code Standards](#code-standards)
6. [Git Workflow](#git-workflow)
7. [Common Tasks](#common-tasks)

## Project Architecture

### 3-Tier Architecture Pattern

```
┌─────────────────────────────────────┐
│     Frontend (React 19 + Vite)      │
│  - Components                       │
│  - Pages                            │
│  - State Management                 │
│  - API Service Layer                │
└──────────────┬──────────────────────┘
               │ HTTP/JSON
               ↓
┌─────────────────────────────────────┐
│   Backend (Spring Boot 3.2.3)       │
├─────────────────────────────────────┤
│ Controller Layer                    │
│  - @RestController endpoints        │
│  - Request handling                 │
│  - Response generation              │
├─────────────────────────────────────┤
│ Service Layer                       │
│  - Business logic                   │
│  - Validation                       │
│  - DTO conversion                   │
├─────────────────────────────────────┤
│ Repository Layer                    │
│  - JPA repositories                 │
│  - Database queries                 │
│  - Transaction management           │
└──────────────┬──────────────────────┘
               │ SQL
               ↓
┌─────────────────────────────────────┐
│   Database (MySQL 8.0+)             │
│  - Normalized tables                │
│  - Indexes                          │
│  - Foreign keys                     │
└─────────────────────────────────────┘
```

### Data Flow

1. **Create Estimate Request:**
   ```
   Frontend Form
      ↓ (EstimateForm → EstimateService.createEstimate)
   HTTP POST Request
      ↓ (axios)
   Backend Controller
      ↓ (EstimateController.createEstimate)
   Service Layer
      ↓ (EstimateServiceImpl.createEstimate)
   Repository Layer
      ↓ (EstimateRepository.save)
   MySQL Database
      ↓ (INSERT)
   Entity → DTO Conversion
      ↓
   Response with data & metadata
      ↓
   Frontend State Update → Re-render UI
   ```

## Backend Development

### Project Structure

```
backend/
├── src/main/java/com/estimatesystem/
│   ├── EstimateManagementSystemApplication.java  (Main class)
│   ├── config/
│   │   └── CorsConfig.java (CORS configuration)
│   ├── controller/
│   │   └── EstimateController.java (@RestController)
│   ├── service/
│   │   ├── EstimateService.java (Interface)
│   │   └── impl/
│   │       └── EstimateServiceImpl.java (Implementation)
│   ├── repository/
│   │   ├── EstimateRepository.java (JPA)
│   │   └── EstimateServiceRepository.java (JPA)
│   ├── entity/
│   │   ├── Estimate.java (@Entity)
│   │   └── EstimateService.java (@Entity)
│   ├── dto/
│   │   ├── EstimateDTO.java
│   │   ├── EstimateServiceDTO.java
│   │   ├── ApiResponse.java
│   │   └── PaginatedResponse.java
│   └── exception/
│       ├── ResourceNotFoundException.java
│       ├── ValidationException.java
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   └── application.properties
└── pom.xml
```

### Key Technologies

**Spring Boot 3.2.3**
- Spring Web: REST API development
- Spring Data JPA: Object-relational mapping
- Validation: Input validation

**Lombok**
- Reduces boilerplate code
- Auto-generates getters, setters, constructors
- Usage: `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`

**MapStruct** (if added)
- Type-safe DTO mapping
- Compile-time code generation

### Coding Patterns

#### Entity Class Example

```java
@Entity
@Table(name = "estimates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Estimate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long estimateId;
    
    @Column(nullable = false)
    private String chainId;
    
    @DateTime(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "estimate", cascade = CascadeType.ALL)
    private List<EstimateService> services;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
```

#### DTO Class Example

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstimateDTO {
    @NotBlank(message = "Chain ID is required")
    private String chainId;
    
    @NotNull(message = "Delivery date is required")
    private LocalDateTime deliveryDate;
    
    @NotEmpty(message = "At least one service is required")
    private List<EstimateServiceDTO> services;
}
```

#### Service Class Example

```java
@Service
@RequiredArgsConstructor
public class EstimateServiceImpl implements EstimateService {
    private final EstimateRepository estimateRepository;
    private final EstimateServiceRepository serviceRepository;
    
    @Transactional
    public EstimateDTO createEstimate(EstimateDTO dto) {
        validateEstimateDTO(dto);
        Estimate entity = convertToEntity(dto);
        Estimate saved = estimateRepository.save(entity);
        return convertToDTO(saved);
    }
}
```

#### Controller Class Example

```java
@RestController
@RequestMapping("/estimates")
@RequiredArgsConstructor
public class EstimateController {
    private final EstimateService estimateService;
    
    @GetMapping
    public ResponseEntity<?> getAllEstimates(Pageable pageable) {
        try {
            PaginatedResponse<EstimateDTO> response = 
                estimateService.getAllEstimates(pageable);
            return ResponseEntity.ok(
                ApiResponse.success(response, "Success message")
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("ERROR_CODE", e.getMessage()));
        }
    }
}
```

### Adding a New Feature

1. **Create Entity**
   ```java
   @Entity
   @Table(name = "new_table")
   @Data
   public class NewEntity {
       // fields with annotations
   }
   ```

2. **Create DTO**
   ```java
   @Data
   public class NewEntityDTO {
       // fields with validation
   }
   ```

3. **Create Repository**
   ```java
   @Repository
   public interface NewEntityRepository extends JpaRepository<NewEntity, Long> {
       // custom query methods
   }
   ```

4. **Create Service Interface**
   ```java
   public interface NewEntityService {
       NewEntityDTO create(NewEntityDTO dto);
       // other methods
   }
   ```

5. **Create Service Implementation**
   ```java
   @Service
   @RequiredArgsConstructor
   public class NewEntityServiceImpl implements NewEntityService {
       // implement methods
   }
   ```

6. **Create Controller**
   ```java
   @RestController
   @RequestMapping("/new-entities")
   @RequiredArgsConstructor
   public class NewEntityController {
       // endpoints
   }
   ```

## Frontend Development

### Project Structure

```
frontend/
├── src/
│   ├── api/
│   │   ├── api.js (Axios instance)
│   │   └── EstimateService.js (API calls)
│   ├── components/
│   │   ├── Dashboard.jsx (List view)
│   │   ├── EstimateForm.jsx (Create/Edit form)
│   │   ├── Header.jsx (Navigation)
│   │   ├── Footer.jsx (Footer)
│   │   ├── Pagination.jsx (Pagination)
│   │   ├── AlertMessage.jsx (Alert component)
│   │   ├── ConfirmDialog.jsx (Confirmation modal)
│   │   └── LoadingSpinner.jsx (Loading state)
│   ├── utils/
│   │   └── common.js (Helper functions)
│   ├── styles/
│   │   └── globals.css (Global styles)
│   ├── App.jsx (Main component)
│   └── main.jsx (Entry point)
├── index.html
├── package.json
├── vite.config.js
├── tailwind.config.js
└── postcss.config.js
```

### React Patterns

#### Custom Hook for API Calls

```javascript
import { useState, useEffect } from 'react';
import EstimateService from '../api/EstimateService';

export const useEstimates = () => {
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    
    const fetchEstimates = async (page = 0) => {
        setLoading(true);
        try {
            const response = await EstimateService.getAllEstimates(page);
            setData(response.data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };
    
    return { data, loading, error, fetchEstimates };
};
```

#### Component Example

```javascript
import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import EstimateService from '../api/EstimateService';
import { getErrorMessage } from '../utils/common';

const MyComponent = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    
    useEffect(() => {
        fetchData();
    }, [id]);
    
    const fetchData = async () => {
        setLoading(true);
        try {
            const response = await EstimateService.getEstimateById(id);
            if (response.success) {
                setData(response.data);
            }
        } catch (err) {
            setError(getErrorMessage(err));
        } finally {
            setLoading(false);
        }
    };
    
    return (
        <div>
            {/* JSX */}
        </div>
    );
};

export default MyComponent;
```

### Styling with Tailwind

```javascript
// Using Tailwind utility classes
<div className="p-6 bg-white rounded-lg shadow-md border border-gray-200">
    <h1 className="text-3xl font-bold text-gray-900 mb-4">Title</h1>
    <p className="text-gray-600">Description</p>
    <button className="mt-4 px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">
        Button
    </button>
</div>
```

## Database Design

### Normalization

The database is normalized to 3NF:
- No redundant data
- Proper relationships (1:N, N:N)
- Foreign key constraints

### Schema Overview

**Estimates Table**
- Primary Key: `estimate_id`
- Foreign Keys: None
- Indexes: `chain_id`, `created_at`
- Relationships: 1:N with estimate_services

**Estimate Services Table**
- Primary Key: `id`
- Foreign Keys: `estimate_id` (references estimates.estimate_id)
- Relationships: N:1 with estimates

### Indexing Strategy

```sql
-- For faster searches
INDEX idx_chain_id ON estimates(chain_id);
INDEX idx_created_at ON estimates(created_at);
INDEX idx_estimate_id ON estimate_services(estimate_id);
```

## Code Standards

### Java Code Style

1. **Naming Conventions:**
   - Classes: PascalCase (EstimateService)
   - Methods: camelCase (getEstimate)
   - Constants: UPPER_SNAKE_CASE (MAX_SIZE)
   - Variables: camelCase (estimateId)

2. **Documentation:**
   ```java
   /**
    * Creates a new estimate from the provided DTO.
    *
    * @param estimateDTO the estimate data
    * @return the created estimate DTO with ID
    * @throws ValidationException if data is invalid
    */
   EstimateDTO createEstimate(EstimateDTO estimateDTO);
   ```

3. **Logging:**
   ```java
   @Slf4j
   public class EstimateServiceImpl {
       public void someMethod() {
           log.info("Creating estimate for chain: {}", chainId);
           log.error("Error occurred: {}", exception.getMessage());
       }
   }
   ```

### JavaScript/React Code Style

1. **Naming Conventions:**
   - Components: PascalCase (Dashboard.jsx)
   - Functions: camelCase (handleSubmit)
   - Constants: UPPER_SNAKE_CASE (API_BASE_URL)
   - Files: match component name

2. **Comments:**
   ```javascript
   // Single line comment for brief explanations
   
   /**
    * Multi-line comment for complex logic
    * @param {type} name - description
    * @returns {type} description
    */
   ```

3. **Component Structure:**
   ```javascript
   // 1. Imports
   import { useState, useEffect } from 'react';
   import Component from './Component';
   
   // 2. Component definition
   const MyComponent = () => {
       // 3. State and hooks
       const [state, setState] = useState(null);
       
       // 4. Effects
       useEffect(() => {}, []);
       
       // 5. Event handlers
       const handleEvent = () => {};
       
       // 6. Render
       return <div>{/* JSX */}</div>;
   };
   
   export default MyComponent;
   ```

## Git Workflow

### Branch Naming

```
main                    - Production branch
├─ develop             - Development branch
   ├─ feature/...      - New features
   ├─ bugfix/...       - Bug fixes
   └─ hotfix/...       - Production hotfixes
```

### Commit Messages

```
Format: <type>(<scope>): <subject>

Types: feat, fix, docs, style, refactor, test, chore

Examples:
- feat(estimate): add search functionality
- fix(validation): handle null quantity field
- docs(api): update API documentation
- refactor(service): optimize total cost calculation
```

### Pull Request Process

1. Create feature branch
2. Make changes with clear commits
3. Push to remote
4. Create pull request with description
5. Code review
6. Merge to develop
7. Deploy to production when ready

## Common Tasks

### Adding a New Field to Estimate

1. **Update Entity:**
   ```java
   @Column(name = "new_field")
   private String newField;
   ```

2. **Update DTO:**
   ```java
   @NotBlank(message = "Field is required")
   private String newField;
   ```

3. **Update Database:**
   ```sql
   ALTER TABLE estimates ADD COLUMN new_field VARCHAR(100);
   ```

4. **Update Frontend Form:**
   ```javascript
   <input
       name="newField"
       value={formData.newField}
       onChange={handleInputChange}
   />
   ```

### Fixing a Bug

1. Create bugfix branch
2. Write test to reproduce bug
3. Fix the issue
4. Verify fix with test
5. Create PR with detailed description

### Deploying to Production

1. Ensure all tests pass
2. Build backend: `mvn clean package`
3. Build frontend: `npm run build`
4. Deploy/upload files to server
5. Update database if schema changed
6. Verify deployment

### Adding a New Endpoint

1. Create method in Service
2. Implement in ServiceImpl
3. Create endpoint in Controller
4. Add validation annotations
5. Test with Postman/cURL
6. Document in API_REFERENCE.md
7. Update frontend service

---

For more information, see README.md and SETUP.md
