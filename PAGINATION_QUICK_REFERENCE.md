# Pagination Quick Reference Guide

## Complete Implementation Checklist ✅

- [x] Created `PaginationResponse<T>` generic wrapper DTO
- [x] Updated repositories with pageable methods
- [x] Added pagination methods to service interfaces
- [x] Implemented pagination logic in service classes
- [x] Updated controller endpoints with pagination parameters
- [x] Added sort parameter parsing utility methods
- [x] Configured default pagination values

## File Changes Summary

### New Files (1)
```
dto/response/PaginationResponse.java - Generic pagination response wrapper
```

### Updated Files (11)

**Repositories:**
- `repository/SurveyRepository.java` - Added 2 Page methods
- `repository/ResponseRepository.java` - Added 2 Page methods
- `repository/QuestionRepository.java` - Added 1 Page method
- `repository/AnswerRepository.java` - Added 2 Page methods

**Services:**
- `service/SurveyService.java` - Added 2 pagination methods
- `service/ResponseService.java` - Added 2 pagination methods
- `service/QuestionService.java` - Added 1 pagination method
- `service/impl/SurveyServiceImpl.java` - Implemented 2 pagination methods
- `service/impl/ResponseServiceImpl.java` - Implemented 2 pagination methods
- `service/impl/QuestionServiceImpl.java` - Implemented 1 pagination method

**Controllers:**
- `controller/SurveyController.java` - Updated getActiveSurveys with pagination
- `controller/ResponseController.java` - Updated getResponses with pagination
- `controller/QuestionController.java` - Updated getQuestions with pagination
- `controller/UserController.java` - Updated getMySurveys with pagination

## Pagination Endpoints Reference

| Endpoint | Method | Parameters | Response |
|----------|--------|-----------|----------|
| `/api/surveys/active` | GET | page, size, sort | PaginationResponse<SurveyDTO> |
| `/api/surveys/{id}/responses` | GET | page, size, sort | PaginationResponse<ResponseDTO> |
| `/api/surveys/{id}/questions` | GET | page, size, sort | PaginationResponse<Question> |
| `/api/users/me/surveys` | GET | page, size, sort | PaginationResponse<SurveyDTO> |

## Parameter Details

### page
- Type: `int` (query parameter)
- Default: `0`
- Description: Zero-based page number

### size
- Type: `int` (query parameter)
- Default: `20`
- Description: Number of items per page

### sort
- Type: `String` (query parameter)
- Default: `id,desc` (varies by endpoint)
- Format: `fieldName,direction`
- Example: `sort=title,asc`

## Example curl Requests

```bash
# Get first 10 active surveys
curl "http://localhost:8080/api/surveys/active?page=0&size=10"

# Get 2nd page with 25 items per page
curl "http://localhost:8080/api/surveys/active?page=1&size=25"

# Sort by title ascending
curl "http://localhost:8080/api/surveys/active?sort=title,asc"

# Combine all parameters
curl "http://localhost:8080/api/surveys/active?page=0&size=15&sort=title,asc"

# Get responses for survey 123
curl "http://localhost:8080/api/surveys/123/responses?page=0&size=20"
```

## Response Structure

```json
{
  "content": [
    {
      "id": 1,
      "title": "Customer Feedback Survey",
      "description": "Annual survey",
      "status": "ACTIVE",
      "createdBy": "manager@example.com",
      "startDate": "2025-01-01T00:00:00",
      "endDate": "2025-12-31T23:59:59",
      "isAnonymous": false
    }
  ],
  "currentPage": 0,
  "pageSize": 20,
  "totalElements": 156,
  "totalPages": 8,
  "hasNextPage": true,
  "hasPreviousPage": false,
  "isFirst": true,
  "isLast": false
}
```

## Implementation Details

### Default Sort Orders by Endpoint

| Endpoint | Default Sort |
|----------|--------------|
| `/api/surveys/active` | surveyId,desc |
| `/api/surveys/{id}/responses` | responseId,desc |
| `/api/surveys/{id}/questions` | questionId,desc |
| `/api/users/me/surveys` | surveyId,desc |

### Database Query Optimization

The implementation leverages Spring Data JPA's automatic handling of:
- `LIMIT` and `OFFSET` SQL clauses
- Count queries for total elements
- Sort direction mapping

### Logging

All pagination operations are logged at `DEBUG` level:
```
Fetching active surveys with pagination - Page: 0, Size: 20
Retrieved 20 active surveys - Page 1/8
```

## Migration Guide

### Old Usage (Non-Paginated)
```java
// Old endpoint
GET /api/surveys/active
// Returns: List<SurveyDTO>
```

### New Usage (Paginated)
```java
// New endpoint with pagination
GET /api/surveys/active?page=0&size=20
// Returns: PaginationResponse<SurveyDTO>
```

### Frontend Implementation Example (JavaScript)

```javascript
async function getSurveys(page = 0, size = 20) {
  const response = await fetch(
    `/api/surveys/active?page=${page}&size=${size}&sort=surveyId,desc`
  );
  const data = await response.json();
  
  console.log(`Page ${data.currentPage + 1} of ${data.totalPages}`);
  console.log(`Total items: ${data.totalElements}`);
  console.log(`Has next: ${data.hasNextPage}`);
  
  return data.content;
}
```

## Performance Considerations

1. **Page Size**: Recommended range 10-50 items per page
2. **Database Indexes**: Ensure indexes on sort fields for large datasets
3. **Caching**: Consider caching first page results
4. **Timeout**: Set appropriate query timeout for large result sets

## Testing Recommendations

```java
@SpringBootTest
class PaginationTests {
    
    @Test
    void testFirstPage() {
        // Request page=0, size=10
        // Assert isFirst=true, hasPreviousPage=false
    }
    
    @Test
    void testLastPage() {
        // Request last page
        // Assert isLast=true, hasNextPage=false
    }
    
    @Test
    void testMiddlePage() {
        // Request middle page
        // Assert hasPreviousPage=true, hasNextPage=true
    }
    
    @Test
    void testCustomSort() {
        // Request with sort=title,asc
        // Assert content is sorted by title
    }
}
```

## Backward Compatibility

⚠️ **Important**: The original non-paginated methods (e.g., `getAllActiveSurveys()`) still exist and can be used for backward compatibility. However, new implementations should use the paginated versions.

## Future Enhancements

Potential improvements:
1. Add `@PageableDefault` annotation to simplify pagination configuration
2. Implement cursor-based pagination for very large datasets
3. Add pagination support to remaining list endpoints
4. Implement response filtering/search with pagination
5. Add pagination metadata to HTTP headers

