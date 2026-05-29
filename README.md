# Moovy API
A Spring Boot REST API for movie reviews.

## Description
Moovy is a backend service built with **Spring Boot**, that allows users to browse movies and review them.

### Key Features & Business Rules
* **Role-Based Access:**
    * **Administrators:** Can add new movies.
    * **Users:** Can browse movies and review them.
* **Review Integrity:** Each user is restricted to one review per movie.
* **Ownership:** Users can only modify or delete reviews they personally authored.
* **Persistence:** Powered by MariaDB for reliable data storage.

---

## Authentication
All requests (except registration and login) require a valid JWT token in the `Authorization` header.

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Create a new user account. |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT token. |

---

## Movies
Endpoints for exploring and managing the movie database.

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/movies` | Public/User | Retrieve all movies. |
| `GET` | `/api/movies/{id}` | Public/User | Get details for a specific movie. |
| `GET` | `/api/movies/{id}/rating` | Public/User | Calculate the average user score. |
| `POST` | `/api/movies` | **Admin** | Add a new movie to the catalog. |

---

## Reviews
Endpoints for user feedback and ratings.

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/reviews/movie/{movieId}` | Get all reviews for a specific movie. |
| `POST` | `/api/reviews` | Submit a new review (max 1 per movie). |
| `PUT` | `/api/reviews/{id}` | Update an existing review (Owner only). |
| `DELETE` | `/api/reviews/{id}` | Remove a review (Owner only). |

---

## Tech Stack
* **Framework:** Spring Boot 
* **Database:** MariaDB
* **Security:** Spring Security & JWT
* **Build Tool:** Maven
