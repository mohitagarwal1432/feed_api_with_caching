# Assignment: Feed Service (Cursor-Based Pagination + Redis Caching)

## 🔧 Tech Stack

| Layer | Technology                                  |
|------|---------------------------------------------|
| Language | **Java 17+**                                |
| Framework | **Spring Boot 3**                           |
| Database | **MySQL**                                   |
| Caching | **Redis**       |
| Pagination | **Cursor-based (keyset pagination)**        |
| Build Tool | **Maven**                                   |

---

## 🎯 Core Features

- **Cursor-based pagination**  
  Avoids duplicates/missing items when new posts arrive — stable ordering using: ORDER BY score DESC, published_at DESC, id DESC
- **Segments Supported**
- 
  | Segment | Description | Source Logic                           |
  |--------|-------------|----------------------------------------|
  | **HOT** | Content trending in last **24 hours** | From All Category                      |
  | **POPULAR** | Content popular in last **7 days** | From All Category    |
  | **TOP10** | Top pieces in last **30 days** | From All Category             |
  | **SPORTS / CURRENT_AFFAIRS** | Category filtered feed | Category-based ordering                |
  | **PERSONALIZED** | Show user’s **preferred category** first | Derived from `Users.preferredCategory` |

- **Global Score Simulation**  
  `Feeds.globalScore` is used to mimic ranking.

- **Redis Caching with Stampede Protection**
- Cache key includes: `segment + region + userId(optional) + limit + cursor`
- TTL with **jitter** to avoid synchronized expiry waves

---

## 📦 Project Structure


---

## 🗃️ Database Schema Summary

### Feeds Table
| Column | Type | Description |
|--------|------|-------------|
| id | Long | Primary key |
| title | String | Feed content title |
| region | String | Region code (e.g., IN/US) |
| category | Enum | SPORTS / CURRENT_AFFAIRS |
| **globalScore** | Double | Popularity score used for ranking |
| createdAt | Timestamp | Used as ordering timestamp |

### Users Table
| Column | Type | Description |
|--------|------|-------------|
| id | Long | Primary key |
| name | String | User name |
| region | String | Home region |
| preferredCategory | Enum | Personalized category preference |

---

## 🚀 How to Run

- Add .env file with DB and Redis credentials
- Run `mvn spring-boot:run`
- Access swagger at `http://localhost:8080/swagger-ui.html`


