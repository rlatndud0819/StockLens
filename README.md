# 📈 StockLens

> AI 기반 한국/미국 주식 모니터링 서비스

## 프로젝트 소개

StockLens는 주식 투자자를 위한 올인원 모니터링 서비스입니다.  
미국 주식 실시간 시세 조회, 관심종목 관리, 포트폴리오 분석, 그리고 Gemini AI가 요약해주는 종목별 최신 뉴스를 제공합니다.

---

## 주요 기능

- **소셜 로그인** — Google, Naver OAuth2 로그인 지원
- **주식 시세 조회** — 미국 주식 실시간 시세 (Alpha Vantage API)
- **관심종목 관리** — 종목 즐겨찾기 추가/삭제
- **포트폴리오 관리** — 보유 종목, 수량, 평균 매입가 직접 입력 및 관리
- **AI 뉴스 요약** — 네이버 검색 API로 수집한 뉴스를 Gemini AI가 요약

---

## 기술 스택

### Backend
| 분류 | 기술 |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5.14 |
| Database | MySQL 8.0 (AWS RDS) |
| ORM | Spring Data JPA / Hibernate |
| Security | Spring Security, JWT, OAuth2 |
| Build | Gradle |

### 외부 API
| API | 용도 |
|---|---|
| Alpha Vantage | 미국 주식 시세 조회 |
| 네이버 검색 API | 종목별 뉴스 수집 |
| Gemini API (gemini-2.5-flash) | 뉴스 AI 요약 |

### 인프라
| 서비스 | 용도 |
|---|---|
| AWS EC2 | 백엔드 서버 |
| AWS RDS | MySQL 데이터베이스 |
| Firebase Hosting | 프론트엔드 배포 |

---

## 시스템 아키텍처

```
[React]
   │
   ├─── [Spring Boot] ─── MySQL (RDS)
   │         │
   │         ├─── Alpha Vantage API  (미국 주식 시세)
   │         ├─── 네이버 검색 API    (뉴스/공시)
   │         └─── Gemini API         (AI 요약)
   │
   └─── Firebase Hosting
```

---

## API 엔드포인트

### 인증
| Method | URL | 설명 |
|---|---|---|
| GET | /oauth2/authorization/google | 구글 로그인 |
| GET | /oauth2/authorization/naver | 네이버 로그인 |

### 주식 시세
| Method | URL | 설명 |
|---|---|---|
| GET | /api/stocks/{ticker}?market=NASDAQ | 주식 시세 조회 |

### 뉴스
| Method | URL | 설명 |
|---|---|---|
| GET | /api/news/{ticker}?stockName=삼성전자 | 뉴스 조회 + AI 요약 |

### 관심종목
| Method | URL | 설명 |
|---|---|---|
| GET | /api/users/{userId}/watchlist | 관심종목 목록 |
| POST | /api/users/{userId}/watchlist | 관심종목 추가 |
| DELETE | /api/users/{userId}/watchlist/{ticker} | 관심종목 삭제 |

### 포트폴리오
| Method | URL | 설명 |
|---|---|---|
| GET | /api/users/{userId}/portfolios | 포트폴리오 목록 |
| POST | /api/users/{userId}/portfolios | 포트폴리오 생성 |
| DELETE | /api/users/{userId}/portfolios/{portfolioId} | 포트폴리오 삭제 |
| GET | /api/portfolios/{portfolioId}/items | 보유 종목 목록 |
| POST | /api/portfolios/{portfolioId}/items | 종목 추가 |
| DELETE | /api/portfolios/{portfolioId}/items/{itemId} | 종목 삭제 |

---

## 로컬 실행 방법

### 사전 준비
- Java 17
- Docker (MySQL)
- 각 API 키 발급 필요

### 환경변수 설정
프로젝트 루트에 `.env` 파일 생성 후 아래 값 입력

```
JWT_SECRET=your_jwt_secret
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
NAVER_CLIENT_ID=your_naver_client_id
NAVER_CLIENT_SECRET=your_naver_client_secret
ALPHA_VANTAGE_API_KEY=your_alpha_vantage_key
GEMINI_API_KEY=your_gemini_api_key
```

### MySQL 실행 (Docker)
```bash
docker run -d \
  --name stocklens-mysql \
  -e MYSQL_ROOT_PASSWORD=1234 \
  -e MYSQL_DATABASE=stocklens_db \
  -p 3306:3306 \
  mysql:8.0
```

### 서버 실행
```bash
./gradlew bootRun
```

---

## DB 설계

| 테이블 | 설명 |
|---|---|
| users | 소셜 로그인 사용자 정보 |
| watchlist | 관심종목 (즐겨찾기) |
| portfolio | 포트폴리오 목록 |
| portfolio_item | 포트폴리오 보유 종목 내역 |
