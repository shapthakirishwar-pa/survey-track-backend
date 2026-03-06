# ISFCS POD2 - Angular Frontend Generation Prompt

## Project Overview
Build a complete Angular v17 frontend application for the ISFCS (Interactive Survey Feedback Collection System) platform. This is a survey management system where managers and admins can create, publish, and analyze surveys, while employees can respond to surveys.

**Backend URL**: `http://localhost:8081`
**Frontend URL**: `http://localhost:4200`
**Framework**: Angular v17
**UI Library**: Bootstrap 5 (simple and beginner-friendly)
**State Management**: Simple Angular Services (NO NgRx, NO WebSockets)
**Authentication**: JWT-based with HttpOnly cookies for refresh tokens

---

## System Architecture

### User Roles & Permissions
1. **EMPLOYEE** - Can view and respond to active surveys
2. **MANAGER** - Can create surveys, submit for approval, and view responses
3. **ADMIN** - Can create, approve/reject surveys, manage users, and view analytics

### Enums

#### Role
```
EMPLOYEE, MANAGER, ADMIN
```

#### Department
```
IT, HR, FINANCE, MARKETING, OPERATIONS, SALES, ENGINEERING, ADMINISTRATION
```

#### SurveyStatus
```
DRAFT, PENDING_APPROVAL, ACTIVE, REJECTED, CLOSED
```

#### QuestionType
```
MCQ (Multiple Choice), TEXT (Short/Long Text), RATING (1-5 Scale)
```

---

## Complete API Endpoints Reference

### 1. AUTHENTICATION ENDPOINTS (`/api/auth`)

#### 1.1 Login
- **Method**: POST
- **Endpoint**: `/api/auth/login`
- **Access**: Public (No Authentication Required)
- **Request Body**:
```json
{
  "email": "string (valid email, required)",
  "password": "string (required)"
}
```
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Login Successful",
  "data": {
    "accessToken": "JWT_TOKEN_STRING",
    "email": "user@example.com",
    "role": "EMPLOYEE|MANAGER|ADMIN"
  }
}
```
- **Note**: Refresh token is automatically set as HttpOnly cookie named "refreshToken"

#### 1.2 Refresh Token
- **Method**: POST
- **Endpoint**: `/api/auth/refresh`
- **Access**: Public (uses cookie)
- **Request**: Cookie header (refreshToken)
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Refresh Successful",
  "data": {
    "accessToken": "NEW_JWT_TOKEN_STRING",
    "email": "user@example.com",
    "role": "EMPLOYEE|MANAGER|ADMIN"
  }
}
```

#### 1.3 Logout
- **Method**: POST
- **Endpoint**: `/api/auth/logout`
- **Access**: Authenticated Users
- **Request**: Authorization header + refreshToken cookie
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Logged out successfully. Session invalidated.",
  "data": null
}
```
- **Note**: Refresh token cookie is cleared

#### 1.4 Change Password
- **Method**: PATCH
- **Endpoint**: `/api/auth/change-password`
- **Access**: Authenticated Users
- **Request Body**:
```json
{
  "oldPassword": "string (required)",
  "newPassword": "string (min 8 characters, required)",
  "confirmPassword": "string (must match newPassword)"
}
```
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Password changed successfully",
  "data": null
}
```

---

### 2. USER ENDPOINTS

#### 2.1 Get Current User Profile
- **Method**: GET
- **Endpoint**: `/api/users/me`
- **Access**: Authenticated Users
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "User details retrieved successfully",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "role": "MANAGER",
    "department": "IT",
    "status": "ACTIVE"
  }
}
```

#### 2.2 Get My Surveys (Manager/Admin Only)
- **Method**: GET
- **Endpoint**: `/api/users/me/surveys?page=0&size=20&sort=surveyId,desc`
- **Access**: Manager, Admin
- **Query Parameters**:
  - `page`: int (default: 0) - Zero-based page number
  - `size`: int (default: 20) - Number of items per page
  - `sort`: string (default: "surveyId,desc") - Format: "fieldName,asc|desc"
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Surveys created by the user retrieved successfully",
  "data": {
    "content": [
      {
        "surveyId": 1,
        "title": "Customer Satisfaction Survey",
        "description": "Please rate your experience with our service",
        "createdBy": {
          "id": 2,
          "name": "Jane Manager",
          "email": "jane@example.com",
          "role": "MANAGER",
          "department": "IT",
          "status": "ACTIVE"
        },
        "startDate": "2026-03-06T00:00:00",
        "endDate": "2026-03-20T00:00:00",
        "isAnonymous": false,
        "status": "ACTIVE",
        "questions": []
      }
    ],
    "currentPage": 0,
    "pageSize": 20,
    "totalElements": 5,
    "totalPages": 1,
    "hasNextPage": false,
    "hasPreviousPage": false,
    "isFirst": true,
    "isLast": true
  }
}
```

#### 2.3 Update Profile
- **Method**: PUT
- **Endpoint**: `/api/users/me`
- **Access**: Authenticated Users
- **Note**: Currently under development

---

### 3. ADMIN USER MANAGEMENT ENDPOINTS (`/api/admin/users`)

#### 3.1 Create User (Admin Only)
- **Method**: POST
- **Endpoint**: `/api/admin/users`
- **Access**: Admin
- **Request Body**:
```json
{
  "name": "string (required)",
  "email": "string (valid email, required)",
  "password": "string (min 8 characters, required)",
  "role": "EMPLOYEE|MANAGER|ADMIN (optional, default: EMPLOYEE)",
  "department": "IT|HR|FINANCE|MARKETING|OPERATIONS|SALES|ENGINEERING|ADMINISTRATION (required)"
}
```
- **Response**: 201 Created
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "email": "newuser@example.com",
    "role": "EMPLOYEE",
    "department": "IT"
  }
}
```

#### 3.2 Get All Users (Admin/Manager)
- **Method**: GET
- **Endpoint**: `/api/admin/users`
- **Access**: Admin, Manager
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Found the relevant users",
  "data": [
    {
      "id": 1,
      "name": "John Employee",
      "email": "john@example.com",
      "role": "EMPLOYEE",
      "department": "IT",
      "status": "ACTIVE"
    }
  ]
}
```

#### 3.3 Get User By ID (Admin/Manager)
- **Method**: GET
- **Endpoint**: `/api/admin/users/{id}`
- **Access**: Admin, Manager
- **Path Parameters**:
  - `id`: Long - User ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Found the user with ID 1",
  "data": {
    "id": 1,
    "name": "John Employee",
    "email": "john@example.com",
    "role": "EMPLOYEE",
    "department": "IT",
    "status": "ACTIVE"
  }
}
```

#### 3.4 Update User Department (Admin/Manager)
- **Method**: PATCH
- **Endpoint**: `/api/admin/users/{id}/department`
- **Access**: Admin, Manager
- **Path Parameters**:
  - `id`: Long - User ID
- **Request Body**:
```json
{
  "department": "IT|HR|FINANCE|MARKETING|OPERATIONS|SALES|ENGINEERING|ADMINISTRATION"
}
```
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "User moved to IT successfully",
  "data": null
}
```

#### 3.5 Update User Role (Admin Only)
- **Method**: PATCH
- **Endpoint**: `/api/admin/users/{id}/role`
- **Access**: Admin
- **Path Parameters**:
  - `id`: Long - User ID
- **Request Body**:
```json
{
  "role": "EMPLOYEE|MANAGER|ADMIN"
}
```
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Role changed successfully",
  "data": null
}
```

#### 3.6 Get Users By Department (Admin/Manager)
- **Method**: GET
- **Endpoint**: `/api/admin/users/department/{department}`
- **Access**: Admin, Manager
- **Path Parameters**:
  - `department`: String - IT|HR|FINANCE|MARKETING|OPERATIONS|SALES|ENGINEERING|ADMINISTRATION
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "User moved to IT successfully",
  "data": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com",
      "role": "EMPLOYEE",
      "department": "IT",
      "status": "ACTIVE"
    }
  ]
}
```

#### 3.7 Get Users By Role (Admin Only)
- **Method**: GET
- **Endpoint**: `/api/admin/users/role/{role}`
- **Access**: Admin
- **Path Parameters**:
  - `role`: String - EMPLOYEE|MANAGER|ADMIN
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Role changed successfully",
  "data": [
    {
      "id": 2,
      "name": "Jane Manager",
      "email": "jane@example.com",
      "role": "MANAGER",
      "department": "IT",
      "status": "ACTIVE"
    }
  ]
}
```

#### 3.8 Deactivate User (Admin Only)
- **Method**: DELETE
- **Endpoint**: `/api/admin/users/{id}`
- **Access**: Admin
- **Path Parameters**:
  - `id`: Long - User ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "User with ID 1 has been deactivated successfully",
  "data": null
}
```

---

### 4. SURVEY ENDPOINTS (`/api/surveys`)

#### 4.1 Create Survey (Manager/Admin)
- **Method**: POST
- **Endpoint**: `/api/surveys`
- **Access**: Manager, Admin
- **Request Body**:
```json
{
  "title": "string (required)",
  "description": "string (required)",
  "startDate": "2026-03-06T00:00:00 (ISO 8601 format)",
  "endDate": "2026-03-20T00:00:00 (ISO 8601 format)",
  "isAnonymous": boolean,
  "questions": [
    {
      "type": "MCQ|TEXT|RATING",
      "text": "Question text",
      "options": ["Option 1", "Option 2"] // For MCQ only
    }
  ]
}
```
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Created the survey successfully",
  "data": {
    "surveyId": 1,
    "title": "Customer Satisfaction Survey",
    "description": "Please rate your experience with our service",
    "createdBy": {
      "id": 2,
      "name": "Jane Manager",
      "email": "jane@example.com",
      "role": "MANAGER",
      "department": "IT",
      "status": "ACTIVE"
    },
    "startDate": "2026-03-06T00:00:00",
    "endDate": "2026-03-20T00:00:00",
    "isAnonymous": false,
    "status": "DRAFT",
    "questions": []
  }
}
```

#### 4.2 Submit Survey for Approval (Manager)
- **Method**: PATCH
- **Endpoint**: `/api/surveys/{id}/submit`
- **Access**: Manager
- **Path Parameters**:
  - `id`: Long - Survey ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Survey submitted and notified to the ADMIN",
  "data": null
}
```

#### 4.3 Publish Survey (Admin)
- **Method**: PATCH
- **Endpoint**: `/api/surveys/{id}/publish`
- **Access**: Admin
- **Path Parameters**:
  - `id`: Long - Survey ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Survey published and notifications sent",
  "data": null
}
```

#### 4.4 Reject Survey (Admin)
- **Method**: PATCH
- **Endpoint**: `/api/surveys/{id}/reject`
- **Access**: Admin
- **Path Parameters**:
  - `id`: Long - Survey ID
- **Request Body**:
```json
{
  "reason": "string (rejection reason)"
}
```
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Survey publish request rejected",
  "data": null
}
```

#### 4.5 Update Survey Questions (Manager/Admin)
- **Method**: PUT
- **Endpoint**: `/api/surveys/{id}/questions`
- **Access**: Manager, Admin
- **Path Parameters**:
  - `id`: Long - Survey ID
- **Request Body**:
```json
[
  {
    "type": "MCQ|TEXT|RATING",
    "text": "Updated question text",
    "options": ["Option 1", "Option 2"]
  }
]
```
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Questions updated successfully",
  "data": {}
}
```

#### 4.6 Get All Active Surveys (Paginated)
- **Method**: GET
- **Endpoint**: `/api/surveys/active?page=0&size=20&sort=surveyId,desc`
- **Access**: Employee, Manager, Admin
- **Query Parameters**:
  - `page`: int (default: 0)
  - `size`: int (default: 20)
  - `sort`: string (default: "surveyId,desc")
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "All surveys obtained successfully",
  "data": {
    "content": [
      {
        "surveyId": 1,
        "title": "Customer Satisfaction Survey",
        "description": "Please rate your experience with our service",
        "createdBy": {
          "id": 2,
          "name": "Jane Manager",
          "email": "jane@example.com",
          "role": "MANAGER",
          "department": "IT",
          "status": "ACTIVE"
        },
        "startDate": "2026-03-06T00:00:00",
        "endDate": "2026-03-20T00:00:00",
        "isAnonymous": false,
        "status": "ACTIVE",
        "questions": [
          {
            "questionId": 1,
            "text": "How satisfied are you with our service?",
            "type": "RATING"
          }
        ]
      }
    ],
    "currentPage": 0,
    "pageSize": 20,
    "totalElements": 10,
    "totalPages": 1,
    "hasNextPage": false,
    "hasPreviousPage": false,
    "isFirst": true,
    "isLast": true
  }
}
```

#### 4.7 Get Survey By ID
- **Method**: GET
- **Endpoint**: `/api/surveys/{id}`
- **Access**: Employee, Manager, Admin
- **Path Parameters**:
  - `id`: Long - Survey ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Survey with id 1 obtained successfully",
  "data": {
    "surveyId": 1,
    "title": "Customer Satisfaction Survey",
    "description": "Please rate your experience with our service",
    "createdBy": {
      "id": 2,
      "name": "Jane Manager",
      "email": "jane@example.com",
      "role": "MANAGER",
      "department": "IT",
      "status": "ACTIVE"
    },
    "startDate": "2026-03-06T00:00:00",
    "endDate": "2026-03-20T00:00:00",
    "isAnonymous": false,
    "status": "ACTIVE",
    "questions": [
      {
        "questionId": 1,
        "text": "How satisfied are you with our service?",
        "type": "RATING"
      }
    ]
  }
}
```

#### 4.8 Delete Survey (Admin)
- **Method**: DELETE
- **Endpoint**: `/api/surveys/{id}/deleteSurvey`
- **Access**: Admin
- **Path Parameters**:
  - `id`: Long - Survey ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "survey with id 1 is deleted",
  "data": null
}
```

---

### 5. QUESTION ENDPOINTS (`/api/surveys/{surveyId}/questions`)

#### 5.1 Add Question to Survey (Manager/Admin)
- **Method**: POST
- **Endpoint**: `/api/surveys/{surveyId}/questions`
- **Access**: Manager, Admin
- **Path Parameters**:
  - `surveyId`: Long - Survey ID
- **Request Body**:
```json
{
  "type": "MCQ|TEXT|RATING",
  "text": "What is your name?",
  "options": ["Option 1", "Option 2"] // Only for MCQ
}
```
- **Response**: 201 Created
```json
{
  "success": true,
  "message": "Question added to survey successfully",
  "data": {
    "questionId": 1,
    "text": "What is your name?",
    "type": "TEXT"
  }
}
```

#### 5.2 Update Question (Manager/Admin)
- **Method**: PUT
- **Endpoint**: `/api/surveys/{surveyId}/questions/{questionId}`
- **Access**: Manager, Admin
- **Path Parameters**:
  - `surveyId`: Long - Survey ID
  - `questionId`: Long - Question ID
- **Request Body**:
```json
{
  "type": "MCQ|TEXT|RATING",
  "text": "Updated question text?",
  "options": ["Option 1", "Option 2"]
}
```
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Question updated successfully",
  "data": {
    "questionId": 1,
    "text": "Updated question text?",
    "type": "TEXT"
  }
}
```

#### 5.3 Delete Question (Manager/Admin)
- **Method**: DELETE
- **Endpoint**: `/api/surveys/{surveyId}/questions/{questionId}`
- **Access**: Manager, Admin
- **Path Parameters**:
  - `surveyId`: Long - Survey ID
  - `questionId`: Long - Question ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Question deleted successfully",
  "data": null
}
```

#### 5.4 Get Question By ID (Manager/Admin)
- **Method**: GET
- **Endpoint**: `/api/surveys/{surveyId}/questions/{questionId}`
- **Access**: Manager, Admin
- **Path Parameters**:
  - `surveyId`: Long - Survey ID
  - `questionId`: Long - Question ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Question retrieved successfully",
  "data": {
    "questionId": 1,
    "text": "What is your name?",
    "type": "TEXT"
  }
}
```

#### 5.5 Get Questions By Survey (Paginated)
- **Method**: GET
- **Endpoint**: `/api/surveys/{surveyId}/questions?page=0&size=20&sort=questionId,desc`
- **Access**: Manager, Admin
- **Path Parameters**:
  - `surveyId`: Long - Survey ID
- **Query Parameters**:
  - `page`: int (default: 0)
  - `size`: int (default: 20)
  - `sort`: string (default: "questionId,desc")
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Questions retrieved successfully",
  "data": {
    "content": [
      {
        "questionId": 1,
        "text": "How satisfied are you?",
        "type": "RATING"
      },
      {
        "questionId": 2,
        "text": "What is your name?",
        "type": "TEXT"
      }
    ],
    "currentPage": 0,
    "pageSize": 20,
    "totalElements": 2,
    "totalPages": 1,
    "hasNextPage": false,
    "hasPreviousPage": false,
    "isFirst": true,
    "isLast": true
  }
}
```

---

### 6. RESPONSE ENDPOINTS (`/api/surveys/{surveyId}/responses`)

#### 6.1 Submit Survey Response
- **Method**: POST
- **Endpoint**: `/api/surveys/{surveyId}/responses`
- **Access**: Authenticated Users
- **Path Parameters**:
  - `surveyId`: Long - Survey ID
- **Request Body**:
```json
{
  "isAnonymous": boolean,
  "answers": [
    {
      "questionId": 1,
      "value": "Option 1 or text answer or rating number"
    },
    {
      "questionId": 2,
      "value": "Another answer"
    }
  ]
}
```
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Response submitted successfully!",
  "data": {
    "responseId": 1,
    "survey": {
      "surveyId": 1,
      "title": "Customer Satisfaction Survey",
      "description": "Please rate your experience with our service",
      "createdBy": {},
      "startDate": "2026-03-06T00:00:00",
      "endDate": "2026-03-20T00:00:00",
      "isAnonymous": false,
      "status": "ACTIVE",
      "questions": []
    },
    "user": {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com",
      "role": "EMPLOYEE",
      "department": "IT",
      "status": "ACTIVE"
    },
    "submittedDate": "2026-03-06T10:30:00",
    "answers": [
      {
        "answerId": 1,
        "questionId": 1,
        "value": "5"
      }
    ]
  }
}
```

#### 6.2 Get Survey Responses (Paginated)
- **Method**: GET
- **Endpoint**: `/api/surveys/{surveyId}/responses?page=0&size=20&sort=responseId,desc`
- **Access**: Manager, Admin
- **Path Parameters**:
  - `surveyId`: Long - Survey ID
- **Query Parameters**:
  - `page`: int (default: 0)
  - `size`: int (default: 20)
  - `sort`: string (default: "responseId,desc")
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Responses for Survey with id 1 obtained successfully",
  "data": {
    "content": [
      {
        "responseId": 1,
        "survey": {},
        "user": {
          "id": 1,
          "name": "John Doe",
          "email": "john@example.com",
          "role": "EMPLOYEE",
          "department": "IT",
          "status": "ACTIVE"
        },
        "submittedDate": "2026-03-06T10:30:00",
        "answers": []
      }
    ],
    "currentPage": 0,
    "pageSize": 20,
    "totalElements": 5,
    "totalPages": 1,
    "hasNextPage": false,
    "hasPreviousPage": false,
    "isFirst": true,
    "isLast": true
  }
}
```

---

### 7. NOTIFICATION ENDPOINTS (`/api/notifications`)

#### 7.1 Get User Notifications
- **Method**: GET
- **Endpoint**: `/api/notifications`
- **Access**: Authenticated Users
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Unread notifications retrieved successfully",
  "data": [
    {
      "notificationId": 1,
      "message": "Your survey 'Customer Satisfaction' has been approved",
      "type": "SURVEY_APPROVED",
      "isRead": false,
      "createdDate": "2026-03-06T10:00:00"
    }
  ]
}
```

#### 7.2 Get Notifications Count
- **Method**: GET
- **Endpoint**: `/api/notifications/count`
- **Access**: Authenticated Users
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Unread notifications count retrieved successfully",
  "data": 3
}
```

#### 7.3 Mark All Notifications as Read
- **Method**: PATCH
- **Endpoint**: `/api/notifications/read-all`
- **Access**: Authenticated Users
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "All notifications marked as read",
  "data": null
}
```

#### 7.4 Mark Single Notification as Read
- **Method**: PATCH
- **Endpoint**: `/api/notifications/{id}/read`
- **Access**: Authenticated Users
- **Path Parameters**:
  - `id`: Long - Notification ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Notification marked as read",
  "data": null
}
```

#### 7.5 Delete Notification
- **Method**: DELETE
- **Endpoint**: `/api/notifications/{id}`
- **Access**: Authenticated Users
- **Path Parameters**:
  - `id`: Long - Notification ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Notification deleted successfully",
  "data": null
}
```

---

### 8. REPORT ENDPOINTS (`/api/reports`)

#### 8.1 Get Participation by Survey (Admin)
- **Method**: GET
- **Endpoint**: `/api/reports/participation/{surveyId}`
- **Access**: Admin
- **Path Parameters**:
  - `surveyId`: Long - Survey ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Participation data retrieved successfully!",
  "data": {
    "surveyId": 1,
    "surveyTitle": "Customer Satisfaction Survey",
    "totalEmployees": 50,
    "respondents": 35,
    "participationRate": 70.0,
    "departmentBreakdown": [
      {
        "department": "IT",
        "total": 10,
        "responded": 8,
        "rate": 80.0
      }
    ]
  }
}
```

#### 8.2 Get Department Participation Report (Admin)
- **Method**: GET
- **Endpoint**: `/api/reports/participation/department/{deptName}`
- **Access**: Admin
- **Path Parameters**:
  - `deptName`: String - Department name
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Department participation report retrieved successfully!",
  "data": {
    "department": "IT",
    "totalEmployees": 20,
    "activeSurveys": [
      {
        "surveyId": 1,
        "surveyTitle": "Customer Satisfaction",
        "respondents": 15,
        "rate": 75.0
      }
    ]
  }
}
```

#### 8.3 Get Survey Analytics (Admin)
- **Method**: GET
- **Endpoint**: `/api/reports/analytics/{surveyId}`
- **Access**: Admin
- **Path Parameters**:
  - `surveyId`: Long - Survey ID
- **Response**: 200 OK
```json
{
  "success": true,
  "message": "Survey analytics generated successfully!",
  "data": {
    "surveyId": 1,
    "surveyTitle": "Customer Satisfaction Survey",
    "questionAnalytics": [
      {
        "questionId": 1,
        "questionText": "How satisfied are you?",
        "type": "RATING",
        "averageRating": 4.2,
        "totalResponses": 35,
        "distribution": {
          "1": 2,
          "2": 3,
          "3": 5,
          "4": 15,
          "5": 10
        }
      },
      {
        "questionId": 2,
        "questionText": "Any comments?",
        "type": "TEXT",
        "totalResponses": 28,
        "responses": ["Great service", "Could be better"]
      }
    ]
  }
}
```

---

## Frontend Application Structure

### Generate the following folder structure:

```
src/
├── app/
│   ├── core/
│   │   ├── auth/
│   │   │   ├── auth.service.ts
│   │   │   ├── auth.guard.ts
│   │   │   └── jwt.interceptor.ts
│   │   ├── services/
│   │   │   ├── api.service.ts
│   │   │   ├── user.service.ts
│   │   │   ├── survey.service.ts
│   │   │   ├── question.service.ts
│   │   │   ├── response.service.ts
│   │   │   ├── notification.service.ts
│   │   │   └── report.service.ts
│   │   ├── models/
│   │   │   ├── auth.model.ts
│   │   │   ├── user.model.ts
│   │   │   ├── survey.model.ts
│   │   │   ├── response.model.ts
│   │   │   └── pagination.model.ts
│   │   └── interceptors/
│   │       ├── error.interceptor.ts
│   │       └── loading.interceptor.ts
│   ├── shared/
│   │   ├── components/
│   │   │   ├── navbar/
│   │   │   │   ├── navbar.component.ts
│   │   │   │   └── navbar.component.html
│   │   │   ├── sidebar/
│   │   │   │   ├── sidebar.component.ts
│   │   │   │   └── sidebar.component.html
│   │   │   ├── pagination/
│   │   │   │   ├── pagination.component.ts
│   │   │   │   └── pagination.component.html
│   │   │   └── alerts/
│   │   │       ├── alert.component.ts
│   │   │       └── alert.component.html
│   │   ├── pipes/
│   │   ├── directives/
│   │   └── shared.module.ts
│   ├── features/
│   │   ├── auth/
│   │   │   ├── login/
│   │   │   │   ├── login.component.ts
│   │   │   │   └── login.component.html
│   │   │   ├── logout/
│   │   │   └── auth-routing.module.ts
│   │   ├── dashboard/
│   │   │   ├── dashboard.component.ts
│   │   │   └── dashboard.component.html
│   │   ├── surveys/
│   │   │   ├── survey-list/
│   │   │   │   ├── survey-list.component.ts
│   │   │   │   └── survey-list.component.html
│   │   │   ├── survey-detail/
│   │   │   │   ├── survey-detail.component.ts
│   │   │   │   └── survey-detail.component.html
│   │   │   ├── survey-form/
│   │   │   │   ├── survey-form.component.ts
│   │   │   │   └── survey-form.component.html
│   │   │   ├── survey-respond/
│   │   │   │   ├── survey-respond.component.ts
│   │   │   │   └── survey-respond.component.html
│   │   │   └── surveys-routing.module.ts
│   │   ├── questions/
│   │   │   ├── question-form/
│   │   │   └── question-list/
│   │   ├── admin/
│   │   │   ├── user-management/
│   │   │   │   ├── user-list/
│   │   │   │   │   ├── user-list.component.ts
│   │   │   │   │   └── user-list.component.html
│   │   │   │   ├── user-form/
│   │   │   │   ├── user-detail/
│   │   │   │   └── user-management-routing.module.ts
│   │   │   ├── survey-approval/
│   │   │   │   ├── survey-approval.component.ts
│   │   │   │   └── survey-approval.component.html
│   │   │   └── admin-routing.module.ts
│   │   ├── reports/
│   │   │   ├── participation-report/
│   │   │   │   ├── participation-report.component.ts
│   │   │   │   └── participation-report.component.html
│   │   │   ├── analytics-report/
│   │   │   │   ├── analytics-report.component.ts
│   │   │   │   └── analytics-report.component.html
│   │   │   └── reports-routing.module.ts
│   │   └── notifications/
│   │       ├── notification-panel/
│   │       │   ├── notification-panel.component.ts
│   │       │   └── notification-panel.component.html
│   │       └── notifications-routing.module.ts
│   ├── app-routing.module.ts
│   ├── app.component.ts
│   └── app.component.html
├── assets/
├── environments/
│   ├── environment.ts
│   └── environment.prod.ts
├── index.html
├── main.ts
└── styles.scss
```

---

## Implementation Guidelines

### 1. Authentication Flow
- Login endpoint returns JWT token (store in localStorage)
- Refresh token stored as HttpOnly cookie (automatic)
- All requests include Authorization header: `Authorization: Bearer {token}`
- Implement JWT interceptor to attach token to requests
- Implement error interceptor to handle 401 and refresh token automatically
- Logout clears localStorage and invalidates session

### 2. Service Architecture (Simple, No NgRx)
- Create service classes for each feature (UserService, SurveyService, etc.)
- Services use HttpClient to make API calls
- Use RxJS Observables for state management
- Components subscribe to observables and use `async` pipe in templates
- Keep it simple and easy to understand for beginners

### 3. Form Handling
- Use Reactive Forms with FormGroup and FormBuilder
- Implement validation with built-in validators (required, email, minLength, etc.)
- Display validation errors under form fields
- Show success/error messages using Bootstrap alerts

### 4. UI Components
- Use Bootstrap 5 for styling (grid, cards, buttons, forms, modals)
- Create reusable components (navbar, sidebar, pagination, alerts)
- Use Bootstrap classes for responsive design
- Implement modal dialogs using Bootstrap modals
- Use Bootstrap spinners for loading states

### 5. Role-Based Access Control
- Implement route guards to protect routes based on user role
- Show/hide UI elements based on role (using `*ngIf="userRole === 'ADMIN'"`)
- Handle authorization errors gracefully

### 6. Pagination
- Implement pagination component showing current page, total pages, and navigation buttons
- Pass page, size, and sort parameters to API calls
- Display "No data" message when content is empty

### 7. Error Handling
- Implement error interceptor to show error messages
- Display error toast/alert notifications
- Log errors to console in development
- Handle CORS errors gracefully

### 8. State Management (Simple Approach)
- Use BehaviorSubjects in services to manage state
- Example: `currentUser$ = new BehaviorSubject(null)`
- Emit new values when state changes: `this.currentUser$.next(user)`
- Components subscribe using async pipe: `{{ currentUser$ | async }}`

### 9. HTTP Interceptors
- JWT Interceptor: Add Authorization header to all requests
- Error Interceptor: Handle errors, show notifications, refresh token on 401
- Loading Interceptor (optional): Track request count for global loading indicator

### 10. Enums in Frontend
- Create TypeScript enums matching backend enums:
  - Role, Department, SurveyStatus, QuestionType, NotificationType
- Use these enums in components for type safety and easy reference

### 11. Code Style
- Use PascalCase for component names and classes
- Use camelCase for properties and methods
- Use meaningful variable names
- Add comments for complex logic
- Keep components focused and simple
- Extract logic into services
- Use arrow functions in TypeScript

### 12. Responsive Design
- Use Bootstrap's responsive grid system
- Test on mobile, tablet, and desktop views
- Use Bootstrap utilities for responsive utilities

### 13. Performance
- Use `OnPush` change detection strategy where possible
- Unsubscribe from observables using `takeUntil` with a destroy subject
- Use `trackBy` in *ngFor to optimize list rendering
- Lazy load feature modules

### 14. Bootstrap Integration
- Import Bootstrap in styles.scss or main.ts
- Use Bootstrap classes for layout and styling
- Customize Bootstrap variables if needed
- Use Bootstrap icons if available

---

## Key Features to Implement

### For All Users
1. ✅ Login/Logout
2. ✅ View Profile
3. ✅ Change Password

### For Employees
4. ✅ View Active Surveys
5. ✅ Respond to Surveys
6. ✅ View Notifications

### For Managers
7. ✅ Create Surveys (CRUD)
8. ✅ Add Questions to Surveys
9. ✅ Submit Survey for Approval
10. ✅ View My Surveys
11. ✅ View Responses to My Surveys
12. ✅ Receive Notifications

### For Admins
13. ✅ Approve/Reject Surveys
14. ✅ Manage Users (CRUD, assign roles/departments)
15. ✅ View All Users
16. ✅ View Survey Analytics
17. ✅ View Participation Reports
18. ✅ Delete Surveys

---

## Testing the Application

### Test Accounts (Use these for manual testing)
```
Admin: admin@example.com / password123
Manager: manager@example.com / password123
Employee: employee@example.com / password123
```

### API Base URL
```
http://localhost:8081/api
```

### Frontend URL
```
http://localhost:4200
```

---

## Important Notes

1. **CORS is already configured** in the backend (SecurityConfig.java)
   - Allowed origins: http://localhost:4200, http://localhost:8081, https://your-production-app.com
   - Credentials allowed for cookies
   - All standard HTTP methods allowed

2. **JWT Authentication**
   - Access token in response body
   - Refresh token in HttpOnly cookie
   - Include Authorization header: `Authorization: Bearer {accessToken}`

3. **Pagination Response Structure**
   - content: Array of items
   - currentPage: 0-based page number
   - pageSize: Items per page
   - totalElements: Total items count
   - totalPages: Total pages count
   - hasNextPage: Boolean
   - hasPreviousPage: Boolean
   - isFirst: Boolean
   - isLast: Boolean

4. **Error Response Format**
   - All errors follow a standard format with success: false, message, and optional data

5. **DateTime Format**
   - All dates use ISO 8601 format: "2026-03-06T00:00:00"
   - Handle timezone conversions as needed

---

## Generate Complete Working Application

Generate a fully functional Angular v17 application with:
- All components and services listed above
- Full CRUD operations for surveys, questions, responses, and users
- Complete authentication and authorization flow
- Bootstrap 5 styling with responsive design
- Working pagination implementation
- Error handling and validation
- Notification system integration
- Simple state management using RxJS
- No complex patterns (No NgRx, No WebSockets, No advanced libraries)
- Clean, maintainable, beginner-friendly code
- Comments explaining key functionality
- All endpoints integrated and working

Start with the core authentication module, then build the shared components, and finally implement feature modules.


