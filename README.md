# ⚔️ GraphQL RPG — Netflix DGS 딥다이브 프로젝트

> Spring Boot 4 + Netflix DGS + H2 기반 RPG 게임 서버  
> GraphQL의 핵심 개념(N+1, DataLoader, Subscription)을 직접 구현하며 체득하는 프로젝트

---

## 🗺️ 기술 스택

| 영역        | 기술                      |
|-----------|-------------------------|
| Language  | Java 25                 |
| Framework | Spring Boot 4.0.6       |
| GraphQL   | Netflix DGS 11          |
| ORM       | Spring Data JPA         |
| DB        | H2 (in-memory)          |
| Frontend  | HTML + Fetch API (심플하게) |
| Build     | Gradle                  |

---

## 📚 커리큘럼

### Step 0. 프로젝트 세팅
> "일단 돌아가는 것부터"

- **0-1.** Spring Initializr로 프로젝트 생성 & 의존성 추가
    - Spring Web, Spring Data JPA, H2, Lombok, Netflix DGS
- **0-2.** `application.yml` 설정
    - H2 in-memory DB, JPA ddl-auto, open-in-view false
- **0-3.** DGS 동작 확인
    - `ping` 쿼리 + `PingDataFetcher` 작성
    - `/graphiql` 접속 후 `pong!` 응답 확인

**학습 포인트**
- DGS가 Spring Boot에서 어떻게 동작하는지 큰 그림 이해
- `@DgsComponent`, `@DgsQuery` 애너테이션 첫 인상

---

### Step 1. GraphQL Schema 설계
> "API는 Schema가 전부다"

- **1-1.** 도메인 타입 정의 (`schema.graphqls`)
    - `Player` (id, name, level, hp, maxHp, stats)
    - `Monster` (id, name, hp, attackPower)
    - `Item` (id, name, type, attackBonus, defenseBonus)
    - `Inventory` (playerId, items)
    - `Quest` (id, title, description, status, rewards)
- **1-2.** Query / Mutation / Subscription 틀 설계
- **1-3.** 타입 간 관계 설계 (Player ↔ Inventory ↔ Item)
- **1-4.** GraphiQL에서 Introspection으로 Schema 확인

**학습 포인트**
- GraphQL SDL(Schema Definition Language) 문법
- REST와 다른 Schema-first 설계 철학
- `type`, `input`, `enum`, `interface` 구분

---

### Step 2. 기본 Query 구현
> "조회부터 완벽하게"

- **2-1.** JPA Entity 및 Repository 생성
- **2-2.** `PlayerDataFetcher` 구현
    - `players` — 전체 목록 조회
    - `player(id)` — 단건 조회
- **2-3.** `MonsterDataFetcher` 구현
- **2-4.** 더미 데이터 `data.sql` 작성
- **2-5.** HTML 페이지에서 fetch로 플레이어 목록 표시

**학습 포인트**
- `@DgsQuery`, `@InputArgument` 사용법
- DGS의 Data Fetcher가 REST Controller와 어떻게 다른지
- GraphQL의 필드 선택 — 클라이언트가 원하는 것만 가져오기

---

### Step 3. N+1 문제 재현 & 확인
> "문제를 모르면 해결도 없다"

- **3-1.** `Player`가 `Inventory`와 `Item`을 함께 조회하는 Query 구현
- **3-2.** N+1 쿼리가 발생하는 상황을 의도적으로 만들기
- **3-3.** Hibernate SQL 로그로 쿼리 수 눈으로 확인
- **3-4.** 10개 플레이어 조회 시 → 1 + 10 + 10 = 21개 쿼리 발생 확인

**학습 포인트**
- GraphQL에서 N+1이 왜 REST보다 더 쉽게 터지는지
- Lazy Loading과 Data Fetcher의 관계
- 문제 재현 → 로그 분석 → 개선 사이클

---

### Step 4. DataLoader로 N+1 해결
> "Batching의 마법"

- **4-1.** `ItemDataLoader` 구현 (`MappedBatchLoader`)
- **4-2.** `InventoryDataFetcher`에 DataLoader 적용
- **4-3.** 쿼리 수 비교: 21개 → 3개로 감소 확인
- **4-4.** DataLoader 동작 원리 이해 (같은 요청 내 배치 처리)

**학습 포인트**
- `MappedBatchLoader` vs `BatchLoader` 차이
- DGS에서 DataLoader 등록하는 방법
- DataLoader가 요청 단위(per-request)로 동작하는 이유

---

### Step 5. Mutation 구현
> "쓰기 작업 — GraphQL답게"

- **5-1.** Quest 도메인 및 Query 구현
- **5-2.** 플레이어 생성 `createPlayer(input: CreatePlayerInput!)`
- **5-3.** 아이템 장착/해제 `equipItem`, `unequipItem`
- **5-4.** PlayerQuest 중간 엔티티 설계 (Player ↔ Quest 다대다)
- **5-5.** 퀘스트 수락/완료 `acceptQuest`, `completeQuest`
- **5-6.** HTML에서 플레이어 생성 폼 구현

**학습 포인트**
- `@DgsMutation` 사용법
- `input` 타입 설계 — 왜 Query 타입과 분리하는지
- Mutation 에러 핸들링 (`GraphQLException`)

---

### Step 6. 전투 시스템 구현 (Mutation 심화)
> "게임의 핵심"

- **6-1.** 전투 도메인 설계
  - `BattleResult` (damage, monsterRemainHp, playerRemainHp, isCritical, message, monsterDefeated)
- **6-2.** `attack(playerId, monsterId)` Mutation 구현
  - 플레이어 → 몬스터 데미지 계산 (스탯 + 아이템 보너스 반영)
  - 크리티컬 히트 (15% 확률, 1.5배 데미지)
  - 몬스터 반격 (몬스터 attackPower 기반)
  - 플레이어 HP DB 업데이트
  - 몬스터 처치 시 처리
- **6-3.** `flee(playerId, monsterId)` Mutation 구현
- **6-4.** HTML 전투 화면 — 공격 버튼 + 결과 표시
- **6-5.** 경험치/레벨업 시스템
  - Player exp, expToNextLevel 필드 추가
  - 몬스터 처치 시 exp 지급, 레벨업 로직
- **6-7.** HTML 전투 화면 개선
  - 플레이어/몬스터 스탯 패널 추가 (LV/ATK/DEF/SPD)
  - EXP 바 추가
  - currentMonsterHp 클라이언트 누적 관리
  - 레벨업/경험치 획득 로그 표시
- **6-8.** 몬스터 처치 시 아이템 드롭
  - MonsterDrop 엔티티 설계
  - 드롭 확률 계산 로직 구현
  - BattleResult droppedItem 추가
- **6-9.** 아이템 스탯 보너스 전투 적용
  - 장착 아이템 attackBonus 합산 → 공격력 반영
  - 장착 아이템 defenseBonus 합산 → 방어력 반영
- **6-10.** HTML 전투 화면 최종 업데이트
  - 드롭 아이템 로그 표시
  - 아이템 보너스 스탯 반영 표시

**학습 포인트**
- 복잡한 비즈니스 로직을 Mutation에서 처리하는 패턴
- GraphQL Union 타입으로 성공/실패 분기 처리

---

### Step 7. Subscription으로 실시간 전투
> "GraphQL의 꽃"

- **7-1.** WebSocket 설정 (DGS + Spring WebSocket)
- **7-2.** `battleEvents(battleId: ID!)` Subscription 구현
    - 턴마다 전투 이벤트 실시간 Push
    - 데미지, 상태 변화, 전투 종료 이벤트
- **7-3.** `@DgsSubscription` + `Flux<BattleEvent>` 구현
- **7-4.** HTML 전투 화면에서 실시간 로그 스트리밍 표시

**학습 포인트**
- Subscription의 동작 원리 (Long-lived connection)
- WebSocket vs SSE 선택 기준
- `Flux` / `Publisher` — Reactive Streams 기초
- Query/Mutation/Subscription 세 가지 작동 방식 비교 정리

---

### Step 8. 에러 핸들링 & 인증 기초
> "프로덕션 코드답게"

- **8-1.** Custom Exception 설계 (`PlayerNotFoundException`, `InsufficientHpException`)
- **8-2.** `@DgsExceptionHandler`로 에러 응답 통일
- **8-3.** GraphQL Error Extensions로 에러 코드 추가
- **8-4.** DGS Context 구현
  - DgsContextBuilder 구현
  - 헤더에서 X-Player-Id 읽어서 Context에 담기
  - DataFetcher에서 Context로 playerId 사용
- **8-5.** 플레이어 생성 화면 (index.html 개선)
  - 최초 접속 시 플레이어 생성
  - playerId 로컬스토리지 저장
  - 이후 요청마다 X-Player-Id 헤더 자동 추가
  - data.sql 플레이어 더미 데이터 제거

**학습 포인트**
- REST의 HTTP 상태 코드 vs GraphQL의 에러 처리 방식
- `errors` 배열 구조 이해
- DGS Context 빌더 패턴

---

### Step 9. 퀘스트 시스템 고도화
- **9-1.** 퀘스트 조건 도메인 설계
  - QuestCondition (type, targetCount)
  - QuestType enum (KILL_MONSTER, REACH_LEVEL, BATTLE_COUNT)
- **9-2.** 퀘스트 진행도 추적
  - PlayerQuestProgress (currentCount)
  - 몬스터 처치/레벨업 시 진행도 업데이트
- **9-3.** 퀘스트 자동 완료
  - 조건 달성 시 자동으로 COMPLETED
  - BattleService에서 퀘스트 진행도 체크
- **9-4.** 퀘스트 보상
  - 완료 시 exp, 아이템 보상
- **9-5.** HTML 퀘스트 화면
  - 퀘스트 목록 및 진행도 표시
  - 퀘스트 수락/완료 UI

---

### Step 10. 테스트 커버리지 완성 & 도메인 리팩토링
> "더 견고하게, 더 안전하게"

**도메인 리팩토링**
- `Quest`, `PlayerQuest`를 Aggregate Root로 리팩토링
  - `QuestCondition`/`QuestReward`, `PlayerQuestProgress`를 각각 캡슐화 (package-private 생성자)
  - 생성 시점에 최소 1개 조건을 필수로 받도록 강제 (불변식 컴파일 타임 보장)
- `ItemDropProcessor`의 `ThreadLocalRandom` 직접 호출을 `RandomProvider` 인터페이스로 추상화
  → 테스트에서 결정론적 값 주입 가능

**테스트 커버리지**
- 도메인 단위 테스트: `Player`, `Battle`, `Inventory`
- 서비스 통합 테스트: `QuestService`, `InventoryService`, `BattleService`(최소)
- GraphQL 리졸버 통합 테스트: `PlayerDataFetcher`, `MonsterDataFetcher`, `QuestDataFetcher`, `InventoryDataFetcher`, `BattleDataFetcher`
- `InventoryDataLoader` 배치 로딩 테스트 (`TestTransaction`으로 별도 스레드 커밋 이슈 해결)
- `@IntegrationTest` 메타 어노테이션 + 공용 `@TestConfiguration`으로 컨텍스트 캐싱 최적화 (4개 → 1개)

**문서**
- `docs/erd.md` — Aggregate 구조를 포함한 ERD (Mermaid)

---

### Step 11. 퀘스트 체인
> "이야기가 있는 성장"

- **11-1.** `Quest`에 선행 퀘스트(`prerequisiteQuestId` 또는 `Quest` 자기참조) 필드 추가
  - Aggregate Root 설계 원칙 유지 — 필요하다면 생성 시점에 선택적으로 받도록
- **11-2.** `acceptQuest` 시점에 선행 퀘스트 완료 여부 검증
  - 선행 퀘스트가 없거나 이미 `COMPLETED` 상태여야 수락 가능
  - 조건 미충족 시 명확한 예외(예: `PrerequisiteQuestNotCompletedException`) 발생
- **11-3.** 스키마에 체인 정보 노출 여부 결정
  - `Quest` 타입에 `prerequisiteQuest: Quest` 필드를 추가할지, 아니면 서버에서만 검증하고 클라이언트엔 안 보여줄지
- **11-4.** 테스트 보강
  - `QuestServiceTest`에 선행 퀘스트 미완료 시 수락 실패 케이스 추가
  - `QuestDataFetcherTest`에 GraphQL 레벨 에러 응답 케이스 추가
- **11-5.** HTML 퀘스트 화면에 잠긴 퀘스트(미충족) 표시

**학습 포인트**
- 자기참조 연관관계(`Quest → Quest`) 설계 시 순환 방지 고려
- 도메인 규칙(선행 조건)을 어느 계층(엔티티 vs 서비스)에서 검증할지 판단

---

### Step 12. 장비 슬롯 시스템
> "가지고 있는 것과 쓰고 있는 것은 다르다"

- **12-1.** 도메인 모델 설계
  - `InventoryItem`에 `equipped: boolean`(또는 `EquipmentSlot` enum: WEAPON/ARMOR/ACCESSORY) 필드 추가
  - `Inventory`에 슬롯별 장착 로직 캡슐화 — 같은 슬롯에 이미 장착된 아이템이 있으면 자동 교체
  - `getAttackBonus()`/`getDefenseBonus()`를 "장착된 아이템만" 집계하도록 변경
  - `InventoryTest`에 장착/해제/교체/보너스 집계 케이스 보강

- **12-2.** 서비스 레벨 반영
  - `InventoryService.equipItem`을 "인벤토리에 추가"가 아니라 "보유 중인 아이템을 장착 상태로 전환"으로 의미 변경
  - 보유하지 않은 아이템 장착 시도 시 예외 처리
  - 같은 슬롯에 이미 장착된 아이템이 있으면 자동 교체되는지 검증
  - `InventoryServiceTest` 케이스 갱신 (기존 "보유=효과" 가정 테스트들 새 로직에 맞게 수정)

- **12-3.** 전투 반영 확인
  - `Battle.attack()`이 장착된 아이템 보너스만 반영하는지 확인 (`Inventory.getAttackBonus/getDefenseBonus`를 그대로 쓰므로 자연히 반영되는지 검증)
  - `BattleTest`의 `AttackWithItems` 케이스가 "장착 상태"를 전제로 하도록 갱신

- **12-4.** GraphQL 스키마/응답 반영
  - `Item` 또는 `InventoryItem` 타입에 `equipped: Boolean!` 필드 노출
  - `InventoryDataFetcherTest`에 장착 상태가 응답에 반영되는지 케이스 추가

- **12-5.** HTML 인벤토리 화면 개선
  - 보유 아이템 목록에서 장착 중인 아이템 시각적으로 구분 (예: 테두리 강조, "EQUIPPED" 배지)
  - 장착/해제 버튼 추가

**학습 포인트**
- "상태(장착 여부)"를 엔티티 필드로 모델링할지, 별도 값 객체(슬롯)로 분리할지 트레이드오프
- 기존 API(`equipItem`/`unequipItem`)의 의미를 재정의할 때 하위 호환성 고려
- 기존 테스트가 새 도메인 규칙과 충돌할 때(회귀) 어떻게 접근하는지

---

### Step 13. 몬스터 스케일링
> "레벨이 오를수록 세상도 강해진다"

- **13-1.** 스케일링 로직 설계
  - MonsterScaler 유틸리티(정적 메서드) 추가 — 플레이어 레벨 기반으로 hp/attackPower를 배율 계산
  - 몬스터 마스터 데이터(DB)는 "기본 스탯"으로 그대로 유지, 조회/전투 시점에만 동적 계산
  - MonsterScaler 단위 테스트 작성

- **13-2.** Battle 반영
  - Battle 생성 시점에 playerLevel 기반으로 스케일링된 몬스터 스탯을 사용하도록 변경
  - BattleTest에 스케일링 반영 케이스 추가

- **13-3.** GraphQL/서비스 반영
  - BattleService.attack()에서 스케일링 적용 확인
  - 필요 시 monster 단건 조회 응답에도 "현재 플레이어 기준 스탯" 노출 여부 결정

- **13-4.** HTML 화면 반영
  - 몬스터 패널에 스케일링된 스탯이 정확히 표시되는지 확인

**학습 포인트**
- 마스터 데이터와 "계산된 값"을 분리해서 설계하는 방식
- 동적 계산 로직을 어느 계층(도메인 vs 서비스)에 둘지 판단

---

### Step 14. 리더보드
> "누가 제일 강한가"

- **14-1.** 레벨 기준 랭킹 조회
  - PlayerRepository에 정렬 쿼리 추가 (레벨 내림차순, 동률이면 exp 내림차순)
  - LeaderboardEntry 타입 설계 (rank, playerId, playerName, level, exp)
  - PlayerService(또는 LeaderboardService)에 leaderboard(limit) 메서드 추가
  - 단위/서비스 테스트 작성

- **14-2.** GraphQL 스키마/리졸버 반영
  - schema.graphqls에 leaderboard(limit: Int): [LeaderboardEntry!]! 추가
  - PlayerDataFetcher(또는 신규 LeaderboardDataFetcher)에 리졸버 구현
  - DataFetcherTest 작성

- **14-3.** HTML 리더보드 화면
  - 순위/이름/레벨/exp 목록 표시
  - 내 순위 하이라이트(선택)

- **14-4.** (고도화) 처치 수 기준 랭킹 추가
  - Player에 killCount 필드 추가
  - BattleVictoryProcessor에서 몬스터 처치 시 killCount 증가
  - leaderboard에 정렬 기준(SortBy: LEVEL/KILL_COUNT) 파라미터 추가
  - 관련 테스트 보강, HTML에 정렬 기준 토글 추가

**학습 포인트**
- 정렬/페이징 쿼리 설계 (Pageable, Sort)
- 랭킹(rank) 계산을 서버에서 할지 클라이언트에서 할지 트레이드오프
- 기존 통계 없이 새 집계 필드(killCount)를 도입할 때 마이그레이션/초기값 고려

---

### Step 15. 골드/판매 시스템
> "쓸모없는 검도 돈이 된다"

- **15-1.** 도메인 모델 설계
  - Player에 gold 필드 추가 (기본값 0)
  - gainGold(int amount) 메서드 추가
  - Item(또는 별도 정책 클래스)에 판매가 계산 로직 설계
    (attackBonus/defenseBonus 기반? 고정가? 결정 필요)
  - PlayerTest에 관련 케이스 추가

- **15-2.** 서비스 레벨 반영
  - InventoryService.sellItem(playerId, itemId) 추가
    - 보유 여부 확인 → 인벤토리에서 제거 → 판매가만큼 골드 지급
  - 장착 중인 아이템도 판매 가능한지, 판매 전 자동 해제할지 정책 결정
  - InventoryServiceTest에 케이스 추가

- **15-3.** GraphQL 스키마/응답 반영
  - schema.graphqls에 sellItem(itemId: ID!): SellItemResult! 뮤테이션 추가
    (또는 Inventory/Player를 그대로 반환할지 결정)
  - Player 타입에 gold: Int! 필드 노출
  - InventoryDataFetcherTest/PlayerDataFetcherTest에 케이스 추가

- **15-4.** HTML 반영
  - 플레이어 패널에 GOLD 표시
  - 인벤토리 아이템에 SELL 버튼 추가
  - 판매 로그 표시

**학습 포인트**
- 판매가 정책(고정가 vs 스탯 기반)을 어디에 둘지 — Item 엔티티 vs 별도 PricingPolicy
- 장착 중인 아이템 판매 시 사이드이펙트(자동 해제) 처리 방식

---

### Step 16. 상점 시스템
> "번 돈은 쓰라고 있는 것"

- **16-1.** 도메인 모델 설계
  - ShopItem 엔티티 추가 (Item 참조 + price)
    - Item은 여전히 "아이템이 뭔지"에 대한 원천, ShopItem은 "상점에서 얼마에 파는지"라는 별도 맥락
  - ShopItemRepository 추가
  - ShopItemTest(순수 단위, 필요시) 작성

- **16-2.** 서비스 레벨 반영
  - ShopService(신설) 또는 InventoryService에 buyItem(playerId, shopItemId) 추가
    - 골드 충분한지 확인 → 골드 차감 → 인벤토리에 아이템 추가
    - 골드 부족 시 명확한 예외(예: InsufficientGoldException) 발생
  - 상점 목록 조회 getShopItems() 추가
  - 관련 서비스 테스트 작성 (구매 성공/골드 부족/존재하지 않는 shopItemId)

- **16-3.** GraphQL 스키마/응답 반영
  - schema.graphqls에 shopItems: [ShopItem!]! 쿼리, buyItem(shopItemId: ID!): InventoryResponse! (또는 별도 결과 타입) 뮤테이션 추가
  - ShopItem 타입에 id, item(Item 정보), price 노출
  - 관련 DataFetcher 및 테스트 작성

- **16-4.** HTML 상점 화면
  - 상점 패널 추가 (아이템명/가격/BUY 버튼)
  - 구매 시 골드 차감 반영, 구매 로그 표시
  - data.sql에 초기 ShopItem 데이터 추가

**학습 포인트**
- 아이템의 "정의"(Item)와 "유통 맥락"(MonsterDrop/QuestReward/ShopItem)을 분리하는 설계 패턴
- 골드 부족 등 비즈니스 규칙 위반 시 예외 설계와 GraphQL 에러 코드 매핑

---

### Step 17. 업적/칭호 시스템
> "노력은 배신하지 않는다"

- **17-1.** 도메인 모델 설계
  - Achievement 엔티티 (title, description, 달성 조건 타입, 목표치) — Quest/QuestCondition 패턴 재사용
  - PlayerAchievement (Player-Achievement 연결, 달성 여부/달성 시각)
  - AchievementTest 작성

- **17-2.** 서비스 레벨 반영
  - AchievementService — killCount/level 등 이미 있는 데이터 기반으로 달성 조건 체크
  - BattleVictoryProcessor 또는 별도 지점에서 달성 체크 트리거
  - AchievementServiceTest 작성

- **17-3.** GraphQL 스키마/응답 반영
  - achievements 쿼리, myAchievements 쿼리 추가
  - AchievementDataFetcher, 관련 테스트 작성

- **17-4.** HTML 반영
  - 업적 패널 추가 (달성/미달성 목록, 진행도 표시)
  - 달성 시 로그 표시

- **17-5.** 복합 조건 업적으로 리팩토링
  - Achievement를 Aggregate Root로 변경 — AchievementCondition 리스트 보유
  - Achievement.create()가 최소 1개 조건 필수, addCondition()으로 추가 조건 지원
  - isAchieved(Map<AchievementType, Integer>)가 모든 조건 충족 시에만 true (AND)
  - AchievementService, AchievementResponse, 기존 테스트 전반 리팩토링
  - Quest의 Aggregate Root 리팩토링(Step 10~11) 패턴 재사용

**학습 포인트**
- Quest 체인에서 썼던 "조건-달성-보상" 패턴을 다른 도메인(업적)에 재사용하며 패턴 추상화 감각 익히기
- Quest에서 검증한 "단순 → 복합 조건" 리팩토링 패턴을 다른 도메인에 재사용하며 일반화 감각 익히기

---

### Step 18. 아이템 강화 시스템
> "위험을 감수한 자에게 보상을"

- **18-1.** 도메인 모델 설계
  - InventoryItem에 enhanceLevel 필드 추가 (0~10)
  - EnhanceResult 또는 유사 값 객체 (성공/실패, 이전/이후 단계)
  - 강화 성공 확률표(EnhancementPolicy) — 단계별 확률/비용을 담는 정책 클래스
  - 실패 시 강화 단계 하락 로직
  - InventoryItemTest/EnhancementPolicyTest 작성

- **18-2.** 서비스 레벨 반영
  - InventoryService.enhanceItem(playerId, itemId) 또는 별도 EnhancementService
  - 골드 확인 → 차감 → RandomProvider로 성공/실패 판정 → enhanceLevel 갱신
  - 최대 단계(+10) 도달 시 더 이상 강화 불가 처리
  - 관련 서비스 테스트 작성 (성공/실패/골드부족/최대단계)

- **18-3.** GraphQL 스키마/응답 반영
  - enhanceItem(itemId: ID!) 뮤테이션 추가
  - ItemResponse 또는 InventoryResponse에 enhanceLevel, 강화 시 실제 적용된 스탯 노출
  - 관련 DataFetcher 및 테스트 작성

- **18-4.** HTML 반영
  - 인벤토리 아이템에 강화 단계 표시(+N), ENHANCE 버튼
  - 강화 성공/실패 로그 표시 (실패 시 단계 하락 애니메이션 느낌의 로그)

- **18-5.** 강화 수치 전투 반영 (1차: 고정 수치)
  - InventoryItem이 강화 단계에 따라 보너스를 계산 (getEnhancedAttackBonus/DefenseBonus)
  - 강화 단계당 고정 +2, 원본 스탯이 0인 쪽(무기의 방어 등)은 오르지 않음
  - Inventory.getAttackBonus/DefenseBonus가 강화 반영 값을 합산해 전투 데미지에 반영
  - InventoryTest에 강화 후 보너스 반영 케이스 추가

- **18-6.** 강화 수치 비율 방식으로 리팩토링 (2차, 예정)
  - 강화 단계당 원본 스탯의 %로 증가 (강한 아이템일수록 강화 효과가 커지도록)
  - 소수점 처리(올림) 정책, 비율 값을 EnhancementPolicy로 옮길지 결정
  - 1차에서 계산을 InventoryItem.enhanced() 한 곳에 모아둔 지점만 교체

**학습 포인트**
- RandomProvider 패턴을 재사용해 확률 기반 로직을 테스트 가능하게 설계하는 감각 복습
- 리스크/보상 밸런싱을 코드로 표현하는 방법 (확률표, 비용 스케일링)

---

### Step 19. 장비 세트 효과
> "따로 있을 땐 그냥 그런데, 모으면 달라진다"

- **19-1.** 도메인 모델 설계 (1차: 고정 보너스)
  - Item에 setId(또는 setName) 필드 추가 — 세트에 속하지 않으면 null
  - Inventory(또는 별도 계산기)가 "장착 중인 아이템들의 세트 구성"을 집계하는 로직
  - 세트 아이템 2개 이상 장착 시 고정 보너스(예: ATK+3, DEF+3) 적용
  - 도메인 테스트 작성 (세트 미달/세트 보너스 적용)

- **19-2.** 서비스 레벨 반영
  - getAttackBonus()/getDefenseBonus()에 세트 보너스 합산
  - InventoryService 테스트 보강

- **19-3.** GraphQL 스키마/응답 반영
  - Item 타입에 setName 노출
  - 활성화된 세트 효과 정보 노출 (예: activeSetBonus)
  - 관련 테스트 작성

- **19-4.** HTML 반영
  - 인벤토리 아이템에 세트 이름 표시
  - 활성화된 세트 효과 별도 표시
  - data.sql에 세트 아이템 몇 개 추가

- **19-5.** 세트 보너스를 비율 방식으로 리팩토링 (2차, 예정)
  - 고정 수치 대신 "세트 아이템들의 원본 스탯 합 * N%" 같은 비율 방식으로 교체
  - 1차에서 계산을 한 곳에 모아뒀다면 그 지점만 교체

**학습 포인트**
- "개별 아이템의 속성"과 "여러 아이템의 조합에서 나오는 효과"를 어떻게 모델링할지
- 집계 로직을 어느 계층(도메인 vs 서비스)에 둘지 판단
- Step 18에서 검증한 "1차 고정 → 2차 비율" 리팩토링 패턴 재적용

---

### Step 20. HP 회복 (포션)
> "쓰러지기 전에 마시자"

> 소모품은 Step 20(행 방식) → 22(수량 방식) → 23(장비 개별 관리) 순으로 단계적으로 확장한다.
> 장비는 같은 아이템도 강화 단계 등 개별 상태가 있어 행으로, 소모품은 구분이 없어 수량으로 다룬다.

- **20-1.** 도메인 모델 설계
  - 소모품 개념 추가 (ItemType.CONSUMABLE 또는 Item.isConsumable()) — 장착이 아니라 사용하면 사라지는 아이템
  - Item에 회복량(healAmount) 추가
  - Player.heal(amount) — maxHp를 넘지 못함
  - Inventory.useItem(itemId): 소모품이면 인벤토리에서 제거하고 회복량 반환, 소모품이 아니면 예외
  - addItemIfNotOwned: 소모품은 이미 있어도 항상 추가 (드랍/퀘스트 보상으로 같은 포션이 또 나올 수 있도록)
  - 상점: 장비는 이미 보유 시 중복 구매 금지, 소모품은 허용
  - 도메인 테스트 작성

- **20-2.** 서비스 레벨 반영
  - InventoryService.useItem(playerId, itemId): 회복량만큼 Player 회복 후 저장
  - 서비스 테스트 작성 (정상 사용/장비 사용 시도/미보유/이미 풀피)

- **20-3.** GraphQL 스키마/응답 반영
  - useItem(itemId: ID!) 뮤테이션 추가, 결과로 갱신된 Player 또는 회복량 반환
  - 관련 테스트 작성

- **20-4.** HTML 반영
  - 소모품 카드에 EQUIP 대신 USE 버튼
  - 같은 소모품은 화면에서 `×N`으로 묶어서 표시 (서버는 행 방식 그대로)
  - 상점에 포션 추가(data.sql), 사용 로그 표시

**학습 포인트**
- "장착하는 아이템"과 "소모하는 아이템"을 같은 Item 구조 안에서 구분하는 방법
- 수량 필드 없이 행 하나가 아이템 하나인 구조에서 소모품을 다루는 방식과 그 한계

---

### Step 21. 성능 최적화
> "추측하지 말고 측정하자"

- **21-1.** 측정
  - Hibernate SQL 로그/통계를 켜서 주요 요청의 쿼리 수를 기록 (before)
  - 몬스터 처치, loadPlayer, 리더보드 조회
  - battle.html에서 실제 플레이하며 스레드별 SQL 로그로 카운트. 데이터 기준: 업적 3개, 진행 중 퀘스트 3~4개

  <details>
  <summary>측정 결과 (before)</summary>

  | 시나리오              | 쿼리 수   | 비고                                                   |
    |-------------------|--------|------------------------------------------------------|
  | 일반 공격 (처치 X)      | 4      | player, monster, inventory, player update. 최소에 가까움   |
  | 몬스터 처치 (mutation) | 19     | 드랍 유무와 관계없이 19 (퀘스트 쪽 개수가 상태에 따라 달라짐)                |
  | loadPlayer        | 2      | player + inventory (DataLoader 배치 `in (?)`). 문제 없음   |
  | 리더보드              | 1      | **SQL에 limit 없음**. `limit: 10`을 받지만 전체 조회 후 메모리에서 자름 |
  | myQuests          | 1 + 2N | 퀘스트마다 quest lazy 로딩 + progress 조회                    |
  | myAchievements    | 2 + N  | 업적마다 conditions lazy 로딩                              |

  **처치 19개 내역**

  | 구간                        | 드랍 없음 | 드랍 있음 |
    |---------------------------|-------|-------|
  | 기본 공격                     | 4     | 4     |
  | 드랍 판정                     | 1     | 1     |
  | 드랍 지급 (인벤토리 재조회 + insert) | –     | 2     |
  | 퀘스트 진행                    | 7     | 5     |
  | 업적 체크 (1 + 2N)            | 7     | 7     |

  **발견한 문제**

  1. **업적 체크 N+1**: 업적마다 `player_achievements` 존재 확인과 `achievement_conditions` 조회가 따로 나감 → 업적 수에 비례 (20개면 41쿼리)
  2. **리더보드 limit 미적용**: 플레이어 전체 로딩
  3. **퀘스트 N+1**: myQuests에서 quest와 progress를 퀘스트마다 조회. 처치 후처리에서도 pqp 추가 select 발생 (원인 추적 필요)
  4. **인벤토리 중복 조회**: 처치 mutation에서 fetch join으로 읽은 인벤토리를 드랍 지급 시 리포지토리 쿼리로 다시 조회 (1차 캐시 미사용)
  5. **`quests.prerequisiteQuest`**: 지금은 전체 퀘스트가 1차 캐시에 있어서 N+1이 안 나지만, 구조상 잠재 위험

  **목표**: 처치 1회당 쿼리 수가 업적/퀘스트 개수와 무관하게 일정할 것

  > 참고: 처치 후 프론트가 loadQuests → loadLeaderboard → loadAchievements → syncSelection을 순차 await로 호출함 (쿼리 수가 아닌 왕복 지연 문제, Step 21 범위 밖)

  </details>

- **21-2.** 업적 체크 N+1 제거 ✅
  - checkAndUnlockAchievements가 업적마다 달성 여부를 조회하는 문제
  - 플레이어의 달성 업적을 한 번에 조회해 비교하도록 변경, 쿼리 수 회귀 테스트 추가
  - 결과: 처치 시 업적 파트 1 + 2N → 2, myAchievements 2 + N → 3 (업적 개수와 무관)
  - 달성 업적: 업적별 조회 → 달성 업적 ID 일괄 조회 (`Set<Long>`)
  - 업적 조건: lazy 로딩 → fetch join
  - 회귀 테스트: 업적 1개 vs 20개 쿼리 수 동일 검증. fetch join을 빼면 테스트가 실패하는 것까지 확인

- **21-3.** 리더보드 조회 개선 ✅
  - 전체 플레이어를 읽어 메모리에서 자르는 방식에서 DB 레벨 정렬/limit으로 변경
  - 결과: 쿼리 수는 1로 동일, SQL에 `fetch first ? rows only` 적용 → 로딩 row 수가 전체 플레이어 → 최대 limit개
  - limit 범위 1~100으로 제한 (음수/과도한 값 방어)

- **21-4.** 그 외 측정에서 드러난 항목 개선 (발견한 문제 3~5)
  - [x] myQuests N+1: 1 + 2N → 2
    - PlayerQuest 조회 시 quest fetch join (ManyToOne)
    - progress: 퀘스트별 조회 → IN 쿼리 일괄 조회 후 메모리 그룹핑 (OneToMany)
    - 회귀 테스트: 수락 퀘스트 1개 vs 10개(조건 2개짜리) 쿼리 수 동일 검증
  - [x] 처치 시 퀘스트 진행 갱신: select (1 + N) × 단계 수(처치 1, 레벨업 시 2) → 2
    - progress IN 쿼리 일괄 조회, KILL_MONSTER/LEVEL_UP 단계에서 재사용
    - 불필요한 save 제거 (dirty checking), update가 커밋 시점에 모여서 나감
    - 회귀 테스트: 진행 중 퀘스트 1개 vs 10개, 두 단계(처치+레벨업) 모두 실행 시 쿼리 수 동일 검증
  - [x] 처치 시 인벤토리 중복 조회 (드랍 지급, 퀘스트 보상 지급 둘 다)
    - findByPlayerId(JPQL, 항상 SQL 실행) → findById(PK, 1차 캐시 확인)로 변경. attack 흐름에서 SQL 0
    - 퀘스트 보상 아이템마다 인벤토리 조회 → 한 번만 조회
    - 엔티티 대신 inventoryId 전달: streamBattle은 트랜잭션 밖에서 돌아서, 준영속 엔티티를 여러 트랜잭션에서 merge하면 중복 insert 위험
    - 검증: attack(드랍/보상)·AUTO(드랍) 세 경로 로그 확인, Processor 테스트를 inventoryId 기준으로 수정
  - [ ] 퀘스트 보상 조회: 완료 퀘스트마다 1번 (동시 완료 시 N+1, 우선순위 낮음)
  - [x] `quests.prerequisiteQuest` 잠재 N+1
    - 실제 위험은 N+1보다 LazyInitializationException: 매핑이 세션 밖(DataFetcher)에서 일어나고 있었음
    - QuestResponse 매핑을 서비스 트랜잭션 안으로 이동
    - hibernate.default_batch_fetch_size: 100 전역 설정 (부분 조회 시 lazy 로딩을 IN 쿼리로 묶음)
    - 회귀 테스트: 선행 퀘스트 체인 1 vs 10에서 목록 조회 쿼리 수 동일 검증
  - [ ] (메모) streamBattle: Flux.create 람다가 트랜잭션 종료 후 실행됨 → 엔티티가 준영속 상태로 처리됨
    - 로그 근거: AUTO 처치 시 업적 체크에서 player 재조회, 종료 시 merge용 select 후 update

- **21-5.** GraphQL 고유 주제 (쿼리 깊이/복잡도 제한, 필요 시 Persisted Queries)
  - 21-5-1. 측정: battle.html 쿼리 기준 최대 깊이 4, 최대 복잡도 27 (둘 다 loadPlayer)
    - 기준: 깊이는 루트 필드 1부터 리프까지, 복잡도는 필드당 1점 합계 (리스트 곱셈 없음)
    - 제한값 후보: 깊이 6, 복잡도 50 (Step 22~23 스키마 변경 여유분 포함)
  - 21-5-2. 깊이 제한: 최대 6
    - 경계값 확인: 제한 3에서 loadPlayer 쿼리 거절(`4 > 3`) → 측정표의 깊이 4 일치
    - 기본 구현은 introspection 쿼리(ofType 중첩)까지 막아서 GraphiQL이 "Error fetching schema"
    - introspection 전용 쿼리만 제외하는 Instrumentation으로 해결 (혼합 쿼리 우회는 allMatch로 차단)
  - 21-5-3. 복잡도 제한: 최대 50
    - 문제: alias로 같은 필드를 반복하면 깊이 2로도 요청 1개당 DB 쿼리 N번 (alias 5개 → 리더보드 쿼리 5번 확인)
    - 경계값 확인: alias 5개 쿼리 복잡도 25, 제한 24에서 거절 (필드당 1점, 리프 포함)
    - 깊이 제한과 같은 introspection 문제 → 판별 로직을 IntrospectionQueries로 공통화
    - 한계: 기본 계산은 인자를 안 봐서 `leaderboard(limit: 10)`과 `limit: 100`이 같은 점수. 필요하면 FieldComplexityCalculator로 인자 기반 가중치 가능
  - 21-5-4. 에러 메시지: 제한 초과 시 ErrorCode 형식(errorCode, userMessage)으로 응답
    - 깊이/복잡도 검사는 실행 전 단계라 DataFetcherExceptionHandler(GlobalExceptionHandler)를 거치지 않음
    - Instrumentation의 mkAbortException을 오버라이드해서 에러 모양을 직접 구성
    - errorType(ExecutionAborted)을 빼먹으면 DGS가 UNAVAILABLE/SERVICE_ERROR(서버 장애)로 분류함 → 명시 필요
  - 21-5-5. Persisted Queries: 개념 정리만 (구현 안 함)
    - APQ: 해시로 요청 크기를 줄이는 성능 목적, 공격 방어 효과 없음
    - Allowlist: 등록된 쿼리만 허용하는 보안 목적, 임의 쿼리 자체를 차단
    - 자사 클라이언트 전용 API면 Allowlist, 공개 API면 깊이/복잡도 제한이 주 방어선
    - 미구현 이유: 쿼리가 짧아 APQ 이득이 없고, GraphiQL로 자유롭게 실험해야 해서 Allowlist는 부적합

- **21-6.** 마무리
  - after 측정 (21-1과 동일 조건: 업적 3개, 진행 중 퀘스트 4개, 드랍 없음)

    | 요청                           | before     | after                         |
        |------------------------------|------------|-------------------------------|
    | attack mutation (처치)         | 19         | 11                            |
    | myQuests                     | 9 (1 + 2N) | 2                             |
    | myAchievements               | 6 (3 + N)  | 3                             |
    | 리더보드                         | 1 (전체 조회)  | 1 (`fetch first ? rows only`) |
    | quests / monster(id) / 일반 공격 | 1 / 2 / 4  | 동일                            |
    | **처치 1회 전체 흐름**              | **38**     | **20**                        |

    - 줄어든 건 전부 select (16 → 8). update는 실제 변경이라 동일
    - 핵심은 증가율: 업적/퀘스트 개수와 무관하게 고정 (회귀 테스트로 보장)
    - 덤: 상점(shopItems)의 `ShopItem.item` lazy N+1이 batch fetch 설정으로 자동 해결 (21-1 측정 범위 밖이었음)

  - 회고: GraphQL을 왜 쓰는가
    - 이 프로젝트에서는 장점을 거의 못 썼다. 필드를 골라도 서버는 엔티티와 Response를 통째로 만들고,
      처치 후 화면 갱신도 요청 6개를 따로 보내는 REST식 사용이었다. "요청 하나로 여러 데이터"를 안 쓰면 이점이 작다
    - 이번에 잡은 N+1은 대부분 JPA 문제라 REST였어도 똑같이 났다. GraphQL 고유의 필드 리졸버 N+1(inventory)은 DataLoader로 이미 해결돼 있었다
    - GraphQL 고유 비용은 쿼리 자유도 = 공격 표면. 깊이/복잡도 제한(또는 Allowlist)이 필수다
    - 맞는 곳: 화면마다 필요한 데이터 조합이 다르고 여러 소스를 모아야 하는 곳 (관리자 화면, 대시보드, BFF)
    - 안 맞는 곳: 스펙이 고정되고 지연시간이 중요한 서버 간 통신 (예: OpenRTB 광고 송출)
    - 다음에 체감해볼 것: 처치 후 요청 6개를 쿼리 하나로 합쳐서 GraphQL다운 사용 해보기

  - 정리: GraphQL의 핵심은 "클라이언트가 필요한 데이터를 한 번에, 필요한 만큼" 가져가는 것.
    서버가 "요청된 것만 계산"하게 하려면 비싼 필드를 리졸버로 분리하는 설계가 필요하다


**학습 포인트**
- 성능은 추측이 아니라 측정으로 접근한다
- N+1은 한 번 고쳐도 새 코드에서 다시 만들어질 수 있다
- LAZY가 문제가 아니라 반복문 안에서 LAZY를 건드리는 게 문제다. 기본은 LAZY, 필요한 쿼리에서만 fetch join
- OneToMany는 fetch join(1쿼리, 페이징 불가) vs IN 쿼리 + 그룹핑(2쿼리, 페이징 가능) 중 상황에 맞게 고른다
- 1차 캐시는 PK 조회(findById)만 건너뛴다. 조건 조회(JPQL)는 캐시에 있어도 SQL이 나간다
- 같은 타입(Long) 파라미터는 순서나 의미가 바뀌어도 컴파일러가 못 잡는다 (playerId → inventoryId 변경 시 테스트가 조용히 잘못된 값을 넘김)
- N+1 해결은 fetch join / IN 쿼리 + 그룹핑 / batch fetch 세 가지. batch fetch는 설정 한 줄로 전역 적용되지만 lazy 로딩만 묶고, 반복문 안의 리포지토리 직접 호출은 못 묶는다
- GraphQL은 클라이언트가 응답 모양을 정하므로, 실행 전에 쿼리 깊이/복잡도를 제한해야 한다. 깊이 제한만으로는 alias 넓이 공격을 못 막는다
---

### Step 22. 소모품 수량 방식
> 포션처럼 구분이 필요 없는 아이템은 행이 아니라 수량으로 관리한다.

- **22-1.** 도메인
  - InventoryItem에 quantity 추가 (장비는 항상 1, 소모품만 증감)
  - Inventory.addItem: 소모품이 이미 있으면 수량 증가, 없으면 행 생성
  - useItem / sellItem: 수량 감소, 0이 되면 행 삭제
  - 도메인 테스트: 쌓기, 사용, 마지막 1개 사용 시 행 삭제, 판매, 장비는 쌓이지 않음

- **22-2.** 서비스
  - 서비스 코드 변경 없음. 도메인(addItem/useItem/sellItem)만 바뀌어 기존 흐름에 그대로 맞물림
  - 상점 구매 테스트를 수량 기준으로 수정(22-1 커밋에 포함). 드랍/보상은 현재 데이터에 소모품이 없어 경로만 확인

- **22-3.** GraphQL
  - 스키마 Item 타입에 quantity 추가, ItemResponse/InventoryResponse로 InventoryItem 수량 전달
  - ItemResponse.from(InventoryItem) 대신 파라미터 추가: item 패키지가 inventory 패키지를 의존하지 않도록

- **22-4.** HTML
  - loadPlayer 쿼리에 quantity 추가, renderConsumables의 프론트 그룹핑(Map으로 item.id별 개수 세기) 제거
  - 수량 계산 책임이 프론트에서 서버로 이동

- **22-5.** 마무리
  - 확인: 포션 구매 시 한 칸에 수량 증가, 사용/판매 시 수량 감소, 마지막 1개 판매 시 칸 삭제
  - 장비 판매는 quantity 1 → 0 → 행 삭제로 기존 동작과 동일
  - 남은 과제(Step 23): GraphQL Item.id가 인벤토리 행이 아닌 아이템 ID라서, 같은 장비가 여러 개면 어느 것인지 구분 불가

**학습 포인트**
- 같은 엔티티라도 "개별로 구분할 필요가 있는가"에 따라 행 vs 수량으로 모델링이 달라진다
- 운영 환경이었다면 기존 행들을 수량으로 합치는 데이터 마이그레이션이 필요했다 (H2 create-drop이라 생략)

---

### Step 23. 장비 개별 관리
> 같은 장비를 여러 개 가져도 각각 따로 장착, 강화, 판매할 수 있게 한다.

- **23-1.** 도메인
  - Inventory의 장착/해제/판매/강화/사용을 itemId가 아닌 inventoryItemId 기준으로 변경
  - 내 inventoryItems 안에서만 찾도록 해서 다른 플레이어 행 조작 차단 (소유권 검증)
  - addItem이 생성(또는 수량 증가)된 행을 반환, 단위 테스트는 InventoryFixture.assignIds로 행 ID 부여

- **23-2.** 서비스
  - 서비스 파라미터를 inventoryItemId로 정리
  - 장비 중복 보유 허용: 상점 보유 체크 제거, 드랍/보상 addItemIfNotOwned → addItem
  - 사용처가 없어진 ItemAlreadyOwnedException 정리

- **23-3.** GraphQL
  - Item 타입에 inventoryItemId 추가 (id는 아이템 종류 ID로 유지해 의미가 조용히 바뀌지 않게)
  - mutation 인자 itemId → inventoryItemId
  - buyItem: save(merge) 대신 flush로 새 행 ID 보장 (merge는 새 자식을 복사본으로 저장해 원본 객체에 ID가 안 채워짐)

- **23-4.** HTML
  - 버튼과 mutation이 inventoryItemId를 사용

- **23-5.** 마무리
  - 확인: 같은 장비 여러 개를 각각 장착/강화/판매, 드랍·구매로 중복 획득, 소모품 수량 방식 유지
  - 23-1~23-3 사이에는 테스트는 통과하지만 게임 조작이 동작하지 않는 구간이 있었음 (계약 변경을 계층별로 나눠 커밋한 결과)

**학습 포인트**
- 행 단위 식별이 필요하면 아이템 ID가 아니라 행 ID로 지정해야 한다
- 같은 타입(Long) ID가 여러 종류면 테스트가 우연히 통과할 수 있다. 비교하는 양쪽이 같은 종류의 ID인지 확인
- 전역 PK를 클라이언트가 보내게 되면 소유권 검증이 필요하다 (IDOR). 내 컬렉션 안에서 찾는 방식으로 자연스럽게 막을 수 있다
---

### Step 24. GraphQL다운 사용
> 요청 하나로 필요한 데이터를 한 번에, 서버는 요청된 것만 계산한다.

- **24-1.** 측정
  - 처치 1회: HTTP 요청 6개 (attack + myQuests, quests, leaderboard, myAchievements, monster)
  - 순차 왕복 5번 (myQuests ∥ quests만 병렬), localhost 기준 약 55ms
  - localhost는 왕복 비용이 작아 시간보다 요청 수/왕복 수를 핵심 지표로 삼음

- **24-2.** 쿼리 합치기
  - 처치 후 myQuests/quests/leaderboard/myAchievements/monster를 단일 쿼리로 조회 (서버 코드 변경 없음)
  - 요청 6 → 2, 순차 왕복 5 → 2 (드랍 없음 기준. 드랍/레벨업/퀘스트 완료 시 loadPlayer가 붙어 3)
  - DB 쿼리 수는 그대로: 루트 필드마다 리졸버가 도는 건 같고, 줄어든 건 HTTP 왕복
  - loadPlayer는 조건부라 합치지 않음 (항상 합치면 요청은 줄지만 불필요한 조회가 늘어나는 트레이드오프)

- **24-3.** 필드 리졸버 분리 (서버)
  - 업적 conditions를 AchievementResponse에서 빼고 @DgsData 필드 리졸버로 분리
  - AchievementConditionDataLoader: 업적별 조건 조회를 IN 쿼리 1번으로 배치 (분리하자마자 생기는 N+1 방어)
  - currentCount는 플레이어 상태라 부모 응답에 currentCounts를 담아 자식 리졸버로 전달 (스키마 비노출)
  - getMyAchievements는 fetch join 제거, checkAndUnlockAchievements는 달성 판정에 항상 필요해 유지
  - 결과

    | 요청                                    | before (fetch join) | after (분리)           |
        |---------------------------------------|---------------------|----------------------|
    | `myAchievements { title }`            | 3 (조인 포함)           | 3 (조건 쿼리 없음)         |
    | `myAchievements { title conditions }` | 3                   | 4 (업적 수와 무관하게 IN 1번) |

  - 분리가 항상 이득은 아님: 거의 항상 요청되는 필드는 fetch join이 쿼리 1개 적다. battle.html은 항상 conditions를 요청하므로 실제 게임에선 손해. 가끔 요청되는 비싼 필드일 때 분리가 맞다
  - DataLoader를 supplyAsync → 동기(completedFuture)로 변경
    - supplyAsync 기본 풀(ForkJoinPool.commonPool)은 CPU 작업용이라 블로킹 JDBC를 올리면 안 됨
    - 별도 스레드에서 돌아 테스트 트랜잭션 안의 미커밋 데이터를 못 보는 문제를 실제로 확인 (조건이 빈 리스트로 옴)
    - 배치 여부는 load()가 호출되는 시점이 결정하므로 동기로 바꿔도 배치는 유지됨
  - 회귀 테스트: 업적 1개 vs 20개에서 조건 포함 조회 쿼리 수 동일

- **24-4.** 마무리
  - 처치 후 화면 갱신

    |                 | before | after |
        |-----------------|--------|-------|
    | HTTP 요청 (드랍 없음) | 6      | 2     |
    | 순차 왕복 (드랍 없음)   | 5      | 2     |
    | DB 쿼리 수         | 동일     | 동일    |

  - 21-6 회고와 비교
    - "필드를 골라도 서버는 다 만든다" → 리졸버를 분리한 필드는 요청하지 않으면 실행되지 않음을 로그로 확인
    - "요청 6개를 따로 보내는 REST식 사용" → 서버 변경 없이 쿼리 하나로 합쳐 요청 6 → 2
    - 두 장점 모두 자동으로 생기지 않았다. 클라이언트는 쿼리를 합쳐야 했고, 서버는 필드를 나누고 DataLoader로 N+1을 막아야 했다

**학습 포인트**
- GraphQL의 장점은 자동이 아니다: 클라이언트는 쿼리를 합쳐야 하고, 서버는 필드를 나눠야 한다
- 쿼리 합치기는 HTTP 왕복을 줄이고, 필드 분리는 서버 계산을 줄인다. 둘은 다른 문제를 푼다
- 필드를 분리하면 N+1이 바로 생긴다. DataLoader는 선택이 아니라 세트다
- 항상 쓰는 필드는 fetch join, 가끔 쓰는 비싼 필드는 분리. 같은 서비스 안에서도 메서드마다 판단이 다르다
- 블로킹 I/O를 commonPool(supplyAsync 기본)에 올리지 않는다
---

### Step 25. 인증/인가
> "누구냐"와 "뭘 할 수 있냐"를 나눈다.

- **25-1.** 구멍 재현
  - 테스트로 고정 (AuthHoleTest): 헤더 위조로 다른 플레이어 아이템 판매, 인증 없이 다른 플레이어 골드/인벤토리 조회
  - 직접 확인
    - battleEvents(playerId): 헤더 없이도 서비스까지 진입 (인자로 받은 playerId를 그대로 사용)
    - X-Player-Id: abc → 컨텍스트 생성 단계 NumberFormatException, GraphQL 응답이 아닌 HTTP 500
  - 추가 발견: GlobalExceptionHandler가 errorType을 지정하지 않아 NOT_FOUND 등 클라이언트 오류가 UNAVAILABLE/SERVICE_ERROR로 분류됨 → 25-5에서 함께 수정

- **25-2.** 계정과 토큰
  - 비밀번호: spring-security-crypto의 DelegatingPasswordEncoder로 해시 저장, 이름 unique
    - starter-security는 넣으면 모든 요청이 막히므로 25-3까지 보류, 필요한 라이브러리만 추가
  - 로그인: login(name, password) → HS256 JWT (sub = playerId, role claim, 만료 1시간)
    - 이름 없음/비밀번호 불일치를 같은 INVALID_CREDENTIALS로 응답 (계정 열거 방지)
    - 남은 틈: 이름이 없으면 BCrypt 비교를 건너뛰어 응답 시간 차이 발생 (타이밍 공격)
    - JWT payload는 서명일 뿐 암호화가 아님: 누구나 읽을 수 있으므로 민감 정보 금지
  - 어드민: data.sql 대신 ApplicationRunner로 생성 (해시 수동 관리/평문 커밋 회피), 테스트 프로필에선 비활성화
  - 추가 발견: 커밋 시 ErrorCode/핸들러 누락으로 컴파일 안 되는 커밋을 push → fix 커밋으로 보완, 이후 staged 상태로 테스트 후 커밋

- **25-3.** Spring Security 연결
  - starter-security + oauth2-resource-server, HTTP 레벨은 permitAll (토큰이 있으면 검증, 위조/만료는 401)
    - GraphQL은 URL 하나라 login/createPlayer만 열어둘 수 없음 → "로그인 필요"는 리졸버에서 판정
  - PlayerContext를 JWT subject에서 생성, X-Player-Id 제거, 미인증 시 UNAUTHENTICATED
  - WebSocket: connection_init payload의 토큰을 인터셉터에서 검증(실패 시 4401), battleEvents의 playerId 인자 제거
  - HTML: 로그인/생성 화면, Bearer 헤더, variables 전송, 401/UNAUTHENTICATED 시 로그아웃
  - 테스트: DgsQueryExecutor는 필터 체인을 거치지 않아 TestAuth.loginAs로 SecurityContext 직접 세팅, @IntegrationTest에서 자동 정리(ThreadLocal 누수 방지)
  - AuthHoleTest: 헤더 위조 → 막힘 (토큰 없음 UNAUTHENTICATED, 타인 행 NOT_FOUND)
  - 추가 발견
    - AdminProperties prefix 오타(prg)를 테스트가 못 잡음 → 설정 검증(@Validated) + 바인딩 테스트 추가
    - "isNotEmpty() 에러 검증"이 인증 에러로 엉뚱하게 통과 → 에러 코드까지 검증
  - GraphiQL에서 인증 필요 쿼리: Headers 탭에 Authorization: Bearer <token>. 구독은 battle.html로 확인

- **25-4.** 인가
  - 필드 단위: Player.gold, inventory는 본인 또는 ADMIN만 조회, 그 외 FORBIDDEN
    - 데이터(ownerId)를 봐야 해서 필드 리졸버에서 직접 판정 (Step 24의 필드 분리를 권한 목적으로 사용)
    - gold를 nullable로 변경: non-null 필드에서 에러가 나면 null이 부모로 전파되어 player 전체가 null이 됨
  - 역할 기반: players(전체 목록)는 @PreAuthorize("hasRole('ADMIN')")
    - 역할만 보면 되는 경우는 애노테이션, 데이터를 봐야 하는 경우는 코드
    - Spring Security 예외(인가 거부/인증 없음)를 FORBIDDEN/UNAUTHENTICATED로 매핑
  - 막는 것만이 아니라 허용(본인, ADMIN)도 테스트: 전부 막아버리는 버그는 "막힘" 테스트로 못 잡음
  - AuthHoleTest: 25-1의 구멍 전부 [막힘]

- **25-5.** 에러 응답
  - ErrorCode마다 errorType 지정: BAD_REQUEST(요청 자체가 틀림), FAILED_PRECONDITION(지금 상태에선 불가),
    NOT_FOUND, UNAUTHENTICATED, PERMISSION_DENIED, INTERNAL
  - GraphqlErrorBuilder → TypedGraphQLError: 표준 빌더는 DGS errorType 키를 채우지 않아
    모든 비즈니스 에러가 UNAVAILABLE/SERVICE_ERROR(서버 장애)로 분류되고 있었음 (25-1에서 발견)
  - DgsQueryExecutor 테스트는 직렬화 전 객체를 받으므로 extensions에 직접 기록되는 방식이어야 검증 가능
  - INTERNAL_ERROR만 ERROR 로그, 처리된 비즈니스 예외는 DEBUG
  - BusinessException 공통 부모: 예외가 ErrorCode를 직접 보유, 핸들러 instanceof 11개 → 외부 예외 2개
    (25-2의 핸들러 분기 누락 같은 실수가 구조적으로 불가능)

- **25-6.** HTML: 25-3에서 함께 진행 (로그인 화면, Bearer 헤더, variables, WS connection_init 토큰)

- **25-7.** 마무리
  - AuthHoleTest 전부 [막힘]
    - 헤더 위조 → UNAUTHENTICATED / 내 토큰으로 타인 행 → NOT_FOUND
    - battleEvents(playerId) → 인자 제거, 토큰 없으면 4401
    - 타인 gold/inventory → FORBIDDEN (이름 등 공개 필드는 유지)
    - 잘못된 헤더로 HTTP 500 → 헤더 자체를 읽지 않음

**학습 포인트**
- 클라이언트가 보낸 "나는 누구다"를 그대로 믿으면 안 된다. 서명된 토큰으로 서버가 검증한다
- 인증(누구냐)과 인가(뭘 할 수 있냐)는 다른 문제다
- GraphQL은 엔드포인트가 하나라 URL 단위 권한 설정이 안 통한다. 리졸버/필드 단위로 인가해야 한다
- JWT는 서명이지 암호화가 아니다. payload는 누구나 읽을 수 있으니 민감 정보는 넣지 않는다
- 로그인 실패는 이름 없음/비밀번호 틀림을 같은 응답으로 (계정 열거 방지)
- 테스트 도구가 실제 경로를 거치는지 확인해야 한다 (DgsQueryExecutor는 Security 필터를 거치지 않음, 설정 바인딩은 record 직접 생성으로 우회됨)
- 막는 테스트만 있으면 전부 막아버리는 버그를 못 잡는다. 허용 케이스도 테스트한다
- non-null 필드에서 에러가 나면 null이 부모로 전파된다. 숨길 수 있는 필드는 nullable로

---

### Step 26. 어드민
> 화면마다 필요한 데이터 조합이 다른 곳에서 GraphQL을 쓴다.

- **26-1.** 운영 지표 조회
  - adminStats: 플레이어 수, 총 처치 수, 레벨 분포, 아이템 보유 현황 (ADMIN 전용, 어드민 계정 제외)
  - 지표마다 필드 리졸버로 분리: playerCount만 요청하면 쿼리 1개, 전체 요청 시 4개 (Step 24 적용)
  - 인가는 루트 adminStats에만: 루트가 막히면 필드 리졸버는 실행되지 않음
  - 보유자 수는 COUNT(DISTINCT inventory): Step 23 이후 한 사람이 같은 장비를 여러 행으로 가질 수 있음
  - 제외: 몬스터별 처치 수(처치 기록 없음), 최근 가입자(생성 시각 없음)

- **26-2.** 게임 데이터 관리
  - 몬스터 생성/수정, 상점 가격 변경, 드랍률 변경 + 드랍 목록 조회 (전부 ADMIN 전용)
  - 검증은 도메인(엔티티)에서: 스키마는 타입만, "HP는 1 이상" 같은 규칙은 엔티티가 지킴
    - 생성과 변경이 같은 검증 메서드를 타게 해서 "생성은 막고 수정은 뚫리는" 구멍 방지
    - 검증을 다 통과한 뒤에 값 변경 (실패 시 기존 값 유지)
    - InvalidInputException(BAD_REQUEST), 기존 IllegalArgumentException(INTERNAL_ERROR로 나가던 것) 교체
    - 드랍률 범위는 부정형 조건으로: NaN은 모든 비교가 false라 `< 0 || > 1`로는 통과됨
  - 수정은 전체 값 교체(PUT) 방식: 부분 수정은 null이 "안 바꿈"인지 "비움"인지 구분해야 함
  - lazy 연관을 읽는 응답은 서비스 트랜잭션 안에서 변환, 목록은 fetch join
  - 실수 기록: @PreAuthorize("hasRole('ROLE_ADMIN')") → ROLE_ROLE_ADMIN, 인자 이름 오타(shopITemId)로 컨텍스트 로딩 실패
    → ADMIN 허용 테스트가 있어서 바로 잡힘
  - (메모) Monster.hp와 maxHp는 항상 같은 값. 정리 시 스키마/스케일링 영향 확인 필요

- **26-3.** 플레이어 관리
  - 골드 지급, 아이템 N개 지급 (ADMIN 전용), 반환은 Player → 필요한 필드만 선택
  - 상세 조회는 새로 만들지 않음: Step 25 필드 단위 인가(본인 또는 ADMIN)로 이미 가능 → 테스트로 고정
  - 기존 gainGold에 검증 추가 (음수 거부, int 오버플로우 → INVALID_INPUT)
    - addGold를 따로 만들었다가 합침: 판매와 지급이 다른 경로면 판매 쪽이 검증 없이 뚫림
  - Inventory.addItem(item, quantity): 기존 addItem 반복 → 소모품 합산/장비 개별 행 규칙 그대로 재사용
  - 실수 기록: 단위 테스트에서 id 없는 소모품 → 합산 비교에서 NPE (WithId 픽스처로 통일),
    Player.inventory가 Inventory 타입인 걸 놓치고 items 없이 쿼리 → FieldUndefined

- **26-4.** 어드민 화면 (admin.html)
  - battle.html과 분리, ADMIN 로그인만 진입

- **26-5.** 정리
  - 리더보드 등 게임 화면에서 어드민 계정 제외
  - before/after, 21-6 회고와 비교 ("GraphQL이 맞는 곳"을 직접 만들어본 결과)

- 범위 밖: 퀘스트 관리 (조건·보상·선행 퀘스트가 얽혀 별도 Step 분량)

**학습 포인트**
- 어드민은 화면마다 데이터 조합이 달라 GraphQL의 "필요한 것만 한 번에"가 가장 잘 맞는 곳이다

---

### Step 27. 동시성
> 같은 요청이 동시에 두 번 오면?

- 강화/구매 중복 요청 시 골드 차감 경쟁 조건 재현
- 낙관적 락(@Version) vs 비관적 락, 충돌 시 재시도/에러 정책

---

### Step 28. streamBattle 트랜잭션 정리
> Flux 안의 코드는 트랜잭션 밖에서 돈다.

- Flux.create 람다가 트랜잭션 종료 후 실행되어 엔티티가 준영속 상태로 처리되는 문제 (Step 21-4 메모)
- 턴 단위 트랜잭션 경계 재설계

---

## 📁 프로젝트 구조 (목표)

```
graphql-rpg/
├── src/main/
│   ├── java/com/rpg/lab/
│   │   ├── player/
│   │   │   ├── PlayerEntity.java
│   │   │   ├── PlayerRepository.java
│   │   │   └── PlayerDataFetcher.java
│   │   ├── monster/
│   │   ├── battle/
│   │   │   ├── BattleService.java
│   │   │   ├── BattleDataFetcher.java
│   │   │   └── BattleSubscription.java
│   │   ├── item/
│   │   │   ├── ItemDataLoader.java       ← N+1 해결
│   │   │   └── ItemDataFetcher.java
│   │   └── quest/
│   └── resources/
│       ├── schema/
│       │   └── schema.graphqls           ← GraphQL Schema
│       ├── application.yml
│       └── data.sql
└── frontend/
    ├── index.html                         ← 플레이어 목록
    └── battle.html                        ← 전투 화면
```

---

## 🎯 최종 목표

이 프로젝트를 끝내고 나면:

- GraphQL Schema를 처음부터 설계할 수 있다
- N+1 문제를 **눈으로 확인**하고 DataLoader로 해결할 수 있다
- Subscription으로 실시간 데이터 Push를 구현할 수 있다
- DGS 프레임워크의 주요 애너테이션을 자유롭게 쓸 수 있다
- "GraphQL을 왜 쓰는가"에 대한 자기 언어로 된 답을 갖게 된다

---