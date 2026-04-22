# Board Server

# 🛠️ Setup

## Require

- vs code
  - dev containers (required)
  - spring boot
  - java
- docker desktop
- java (17), maven (3.9.12)
  - local 개발이 필요한 경우 설치

## Setting

- container.env 파일 생성

### container

- 저장소 복사

```bash
git clone https://github.com/jogyeongwanwan/board.git
cd board
```

- vs code에서 Reopen in container 실행

# 🛠 API Playground & Reference
  * [Swagger](http://localhost:8080/swagger-ui/index.html) - API 호출 및 테스트
  * [Redoc](http://localhost:8080/redoc.html) - API 문서
  * Local 환경에서 Base storage 주소
    * http://localhost:8080/media-local

# ⚙️ env file

- project의 root 폴더에 container.env 파일 생성합니다.
- host에서 container를 띄워서 접속할 때, profile은 prod, dev만 아니면 됩니다.

```bash
PROFILE=..
POSTGRES_DB=..
POSTGRES_HOST=postgres
POSTGRES_USER=..
POSTGRES_PASSWORD=..
POSTGRES_PORT=5432
JWT_SECRET_KEY=..
```

- 이 때 container의 DB 접속 정보는 아래와 같습니다.
  - Host : localhost
  - Database : container.env 에서 설정한 POSTGRES_DB
  - Username : container.env 에서 설정한 POSTGRES_USER
  - Password : container.env 에서 설정한 POSTGRES_PASSWORD
  - Port : 5432
- JWT_SECRET_KEY는 40byte 이상으로 설정합니다.

# 📋 주요 명령어 정리

| 명령어                                                                  | 설명                        |
| ----------------------------------------------------------------------- | --------------------------- |
| `mvn initialize liquibase:update -Pdev`                                 | 마이그레이션 내용 반영      |
| `mvn initialize liquibase:rollback "-Dliquibase.rollbackCount=1" -Pdev` | 변경 사항 1개 만큼 롤백     |
| `mvn initialize liquibase:status -Pdev`                                 | 현재 마이그레이션 상태 보기 |
| `mvn clean package`                                                     | 컴파일                      |
