# 💰 종합 재정관리 플랫폼 (Finance App)

개인 자산을 한눈에 파악하고, 세후 수익률 계산부터 고금리 예금 추천, 리밸런싱, 목표 자산 시뮬레이션, 데이터 백업까지 지원하는 **3-티어 풀스택(React + Spring Boot + PostgreSQL)** 웹 재정관리 플랫폼입니다.

---

## ✨ 주요 기능 (Key Features)

- **통합 대시보드 (Dashboard)**: 총 매입금액, 총 평가금액, 평가 손익, 수익률 요약 카드 및 자산별 성과 비교 차트(Recharts BarChart)와 상세 Layer Popup
- **스마트 알람 & 세금 토글**: 예금 만기 사전 알림 센터(D-1 / D-3 / D-7 / D-14 기준일 설정) 및 이자소득세·양도소득세 즉시 반영 스위치
- **고금리 은행 추천**: 시중은행 및 저축은행 최고금리 정기예금/파킹통장 비교 추천
- **상세 원장 (Ledger)**: 주식/예금/부동산 거래 내역 실시간 검색, 카테고리/유형별 필터링, 세후 정산가 표시 및 거래 삭제
- **금융 캘린더 (Calendar)**: 월별 만기일/이자수령일/배당일 자동 매핑, 월간 현금흐름 요약 및 일정 추가/삭제
- **자산 리밸런싱 (Rebalancing)**: 4종 추천 프리셋, 목표 비중 슬라이더 조정, 편차(±5%p) 진단 및 목표 비중 DB 영구 저장
- **목표 시뮬레이터 (Simulator)**: 월 복리 성장 곡선(AreaChart), 목표 달성 시점 예측 및 목표 설정 DB 영구 저장
- **시스템 설정 (Settings)**: 다크/라이트 모드 전환, 예금 이자소득세율(15.4% / 9.5% / 0%) 설정, JSON/CSV 데이터 백업 다운로드, 백엔드 API 및 DB 연결 상태 실시간 확인
- **글로벌 유틸리티**: '새 자산 추가' 실시간 DB 연동 모달, 다크 모드 전환, CSV(엑셀 호환) 내보내기

---

## 🏗️ 시스템 아키텍처 & 기술 스택

```text
[ 사용자 브라우저 (http://localhost:3000) ]
                     │
                     ▼
┌────────────────────────────────────────────────────────────────┐
│                  Docker Compose (3-티어 통합 환경)              │
│                                                                │
│  1. finance-client (Nginx Alpine: 3000 → 80)                   │
│     • React SPA 정적 파일 서빙 & /api/* 리버스 프록시            │
│                               │                                │
│                               ▼                                │
│  2. finance-server (Spring Boot 3.2.3 + 내장 Tomcat: 8080)      │
│     • Java 17, Spring Web, Spring Data JPA, Lombok             │
│                               │                                │
│                               ▼                                │
│  3. finance-postgres (PostgreSQL 16 Alpine: 5432)              │
│     • 5개 핵심 테이블 영구 저장 (postgres_data 볼륨 마운트)      │
└────────────────────────────────────────────────────────────────┘
```

### 기술 스택
- **Frontend**: React 19, Tailwind CSS, Lucide React (`lucide-react`), Recharts
- **Web Server / Proxy**: Nginx Alpine (`client/nginx.conf`)
- **Backend WAS**: Java 17, Spring Boot 3.2.3 (내장 Tomcat), Spring Data JPA, Lombok
- **Database**: PostgreSQL 16 Alpine
- **DevOps / Deploy**: Docker, Docker Compose, Git / GitHub

---

## 🗂️ 프로젝트 디렉토리 구조 (Directory Structure)

```text
finance-app/
├── client/                                 # React 프론트엔드 & Nginx 컨테이너
│   ├── public/                             # 정적 리소스 (favicon, index.html 등)
│   ├── src/
│   │   ├── services/
│   │   │   └── api.js                      # 백엔드 REST API 호출 클라이언트 (/api)
│   │   ├── App.js                          # 통합 메인 애플리케이션 (6대 메뉴 UI & 상태 연동)
│   │   ├── App.css / index.css             # 스타일 및 Tailwind CSS 설정
│   │   └── index.js                        # React 엔트리포인트
│   ├── Dockerfile                          # Node 20 빌드 → Nginx 서빙 멀티 스테이지 빌드
│   ├── nginx.conf                          # SPA 라우팅 및 /api/ 리버스 프록시 설정
│   ├── .dockerignore                       # Docker 빌드 제외 설정
│   └── package.json                        # 프론트엔드 의존성 설정
├── server/                                 # Java Spring Boot REST API 서버
│   ├── src/main/java/com/finance/app/
│   │   ├── FinanceAppApplication.java      # Spring Boot 메인 애플리케이션
│   │   ├── config/
│   │   │   └── WebConfig.java              # CORS 허용 설정
│   │   └── domain/
│   │       ├── asset/                      # 자산 도메인 (Entity, Repo, Service, Controller, DTO)
│   │       ├── ledger/                     # 상세 원장 도메인
│   │       ├── calendar/                   # 금융 캘린더 도메인
│   │       ├── rebalancing/                # 리밸런싱 도메인
│   │       └── goal/                       # 목표 시뮬레이터 도메인
│   ├── src/main/resources/
│   │   └── application.yml                 # Tomcat(8080), PostgreSQL(5432), JPA 설정
│   ├── Dockerfile                          # Gradle 8.5 빌드 → JRE 17 런타임 멀티 스테이지
│   ├── build.gradle / settings.gradle      # Gradle 빌드 설정
├── database/
│   └── schema.sql                          # PostgreSQL 5대 테이블 DDL 및 초기 샘플 데이터
├── docker-compose.yml                      # 3-티어(client, server, postgres) 통합 실행 설정
├── .env.example                            # DB 접속 환경변수 템플릿 (실제 .env는 Git 제외)
├── .gitignore                              # Git 추적 제외 설정 (node_modules, .env, .secrets 등)
├── AGENTS.md                               # AI 코딩 에이전트 개발 가이드 및 규칙
└── README.md                               # 프로젝트 통합 가이드 문서
```

---

## 🗄️ 데이터베이스 & REST API 명세

| 도메인 | DB 테이블 (`database/schema.sql`) | REST API 엔드포인트 | 주요 기능 |
| :--- | :--- | :--- | :--- |
| **자산 (Asset)** | `assets` | `GET`, `POST` `/api/assets`<br>`PUT`, `DELETE` `/api/assets/{id}` | 보유 자산 조회, 등록, 수정, 삭제 |
| **상세 원장 (Ledger)** | `ledger_transactions` | `GET`, `POST` `/api/ledger`<br>`DELETE` `/api/ledger/{id}` | 거래 내역 필터/조회, 매수 자동 분개, 삭제 |
| **금융 캘린더** | `calendar_events` | `GET`, `POST` `/api/calendar`<br>`DELETE` `/api/calendar/{id}` | 월별 금융 일정 조회, 등록, 삭제 |
| **리밸런싱** | `rebalancing_targets` | `GET`, `PUT` `/api/rebalancing` | 자산군별 목표 비중 조회 및 저장 |
| **목표 시뮬레이터** | `goals` | `GET`, `PUT` `/api/goals` | 목표 금액·월 납입액·기간 조회 및 저장 |

---

## ⚡ 빠른 실행 방법 (Quick Start)

Docker Desktop이 실행 중인 상태에서 프로젝트 루트(`finance-app/`)에서 아래 명령어 한 줄로 전체 시스템을 구동할 수 있습니다.

```powershell
# 1. 환경변수 파일 준비 (최초 1회)
copy .env.example .env

# 2. 프론트엔드 · 백엔드 · DB 3개 컨테이너 빌드 및 백그라운드 실행
docker compose up -d --build
```

- **웹 서비스 접속**: [http://localhost:3000](http://localhost:3000)
- **백엔드 API 확인**: [http://localhost:3000/api/assets](http://localhost:3000/api/assets) (또는 `http://localhost:8080/api/assets`)
- **로컬 DB 관리자 접속 정보 위치**: `.secrets/postgres-admin.txt` (보안상 `.gitignore`로 Git 추적 제외)

---

## 🚀 단계별 개발 및 인프라 구축 로드맵

- [x] **1단계: 프론트엔드 기능 완성**
  - 대시보드, 상세 원장, 캘린더, 리밸런싱, 시뮬레이터, 시스템 설정, 자산 추가 모달 구현 완료
- [x] **2단계: 소스 코드 버전 관리**
  - Git 초기화, 커밋 작성자(`remsenet`) 설정 및 GitHub(`remsenet/finance-app`) 원격 저장소 연동
- [x] **3단계: 데이터베이스 설계 및 스키마 구축**
  - `assets`, `ledger_transactions`, `calendar_events`, `rebalancing_targets`, `goals` 5개 테이블 설계 및 PostgreSQL 스키마 구축 완료
- [x] **4단계: 백엔드 API 서버 구축**
  - `server/` 폴더에 Spring Boot(내장 Tomcat 8080) 기반 REST API 개발 및 React 프론트엔드 풀스택 CRUD 연동 완료
- [x] **5단계: 컨테이너화 및 3-티어 통합 배포 환경 구축**
  - React(Nginx 3000) + Spring Boot(Tomcat 8080) + PostgreSQL(5432) `docker-compose.yml` 컨테이너 배포 환경 완성
