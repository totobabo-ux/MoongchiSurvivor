# Moongchi Survivor — Android 프로젝트

## 프로젝트 개요

Moongchi Survivor 스타일 생존 게임. Android Native Kotlin으로 구현. 게임 엔진 없이 Android Canvas API로 절차적 렌더링.

- **플랫폼**: Android (Kotlin)
- **렌더링**: `SurfaceView` + `Canvas` — 외부 이미지 없음, 전부 코드로 그림
- **해상도 기준**: 720×1280 (세로), `scale = screenW / 720f`로 DPI 대응
- **패키지**: `com.game.moongchisurvivors`
- **소스 경로**: `app/src/main/java/com/game/vampiresurvivors/`

---

## 화면 구조

```
MainActivity (home)   ← 최고기록 표시, 게임 시작 버튼
  └─ GameActivity
       └─ GameView (SurfaceView)
            └─ GameEngine (게임 루프 전체 관리)
```

---

## 클래스 역할

### GameEngine
- 게임 상태 머신, 모든 게임 오브젝트 보유
- **State**: `PLAYING` / `PAUSED` / `LEVEL_UP` / `GAME_OVER` / `STAGE_CLEAR`
- `update(dt)` → `draw()` → `drawOverlay()` 순서로 매 프레임 호출
- 좌표 변환: `wx(worldX)`, `wy(worldY)` — 플레이어 중심 카메라
- `applyUpgrade(key)` — 레벨업 강화 적용 후 `PLAYING` 복귀
- `applyPassiveSkill(key)` — 패시브 스킬 적용 + `startNextStage()` 호출
- `startNextStage()` — 스테이지 증가, 적/총알 초기화, HP 30% 회복

### GameView
- `SurfaceView` — 렌더 루프는 별도 스레드, 터치 이벤트는 UI 스레드
- `@Volatile var tapX/tapY` — 스레드 간 탭 좌표 전달
- 터치 처리: PLAYING 상태에서 일시정지 버튼 영역 외 모든 터치 → 조이스틱
- 렌더 루프: `canvas.drawColor(BLACK)` → `engine.draw()` → `engine.drawOverlay()`
- 60 FPS cap (16.67ms sleep)

### Player
- 기본 스탯: `speed=260`, `maxHp=100`, `hp=100`
- 패시브 스킬 필드: `hpRegen`, `lifesteal`, `damageReduction`, `xpMultiplier`
- `takeDamage(amount)`: `amount * (1 - damageReduction)` 적용
- `addXp(amount)`: `xpMultiplier` 배율 적용, 레벨업 시 `xpToNext *= 1.3`
- `update(dt)`: 이동 + HP 재생(`hpRegen`) 처리
- 콜백: `onDied`, `onHpChanged`, `onLeveledUp`, `onXpChanged`, `onHitFlash`

### Enemy / Boss
- `Enemy`: speed=55, maxHp=20, damage=6, xpValue=5, contactInterval=1.2s
- `Boss extends Enemy`: maxHp=800, damage=25, xpValue=100
  - 4~7초마다 돌진 (chargeSpeed=320, chargeDuration=0.55s)
  - 접촉 판정 반경 30f (Enemy는 14f)
- 피해를 받으면 `alive = false` → GameEngine 루프에서 처리

### Weapon
- 자동 조준: `detectRadius=400` 내 가장 가까운 적 N개 타겟
- 총알: `fireRate=1.2s`, `bulletCount=1`
- 오브: `orbDamage=15`, `orbDamageInterval=0.4s`, `orbRadius=70`
- 부메랑: `boomerangInterval=3s`
- 업그레이드: `upgradeFireRate()` (최소 0.3s), `upgradeBulletCount()`, `addOrb()`, `addBoomerang()`

### Bullet
- speed=500, lifetime=1.2s, damage=20, 충돌 반경=20f
- 적중 시 `alive = false`

### SpawnManager
- `wave = engine.stage - 1` 기반 난이도 스케일
- 스폰 간격: `max(0.6s, 3s - wave * 0.15s)`
- 스폰 수: `(1 + wave).coerceIn(1, 8)`, stage≥3에서 8% 확률 2배
- 스케일: `maxHp *= (1 + wave*0.25)`, `speed *= min(1 + wave*0.05, 1.8)`, `damage *= (1 + wave*0.10)`
- `spawnStageBoss(stage, engine)` — 보스 소환 (GameEngine이 직접 호출)
- `reset()` — 스테이지 전환 시 스폰 타이머 리셋

### HUD
- `draw()`: HP바, XP바, 레벨, 타이머, 킬/점수, 스테이지 진행도 바
- `drawLevelUp()`: 레벨업 강화 선택 패널 (보라색)
- `drawStageClear()`: 스테이지 클리어 패널 — 패시브 스킬 3개 선택 (녹색)
- `drawPause()`, `drawGameOver()`: 각 상태 오버레이
- 버튼 RectF: `pauseBtnRect`, `levelUpBtnRects[3]`, `stageClearSkillRects[3]`, `gameOverRestartRect`, `gameOverHomeRect`, `resumeBtnRect`, `pauseRestartRect`, `pauseHomeRect`

### VirtualJoystick
- **화면 어디든** 터치하면 그 자리에 기준점 생성 (동적 조이스틱)
- `activePointerId`로 멀티터치 추적
- `deadZone = screenW*0.03`, `maxRadius = screenW*0.12`
- `draw()` 마지막에 `paint.style = FILL` 복원 필수 (배경 깨짐 방지)

### Chicken
- 15초마다 플레이어 주변 150~300 거리에 스폰
- 접촉 시 `maxHp * 0.30` 회복

### ScoreManager
- `SharedPreferences("vs_scores")` — score, kills, time 저장
- `submit(score, time, kills): Boolean` — 신기록이면 true 반환

### SoundManager
- `playShoot()`, `playHit()`, `playEnemyDie()`, `playPlayerHit()`, `playLevelUp()`, `playBossAppear()`

---

## 스테이지 시스템

```
스테이지 N 시작
  └─ 처치 목표: N×15마리 (최대 60)
  └─ 처치 진행도 바 HUD 표시
  └─ 목표 달성 → spawnStageBoss() 호출 → "BOSS 처치!" 표시
  └─ 보스 사망 → stageClearPending = true
       └─ 레벨업 패널이 있으면 먼저 처리 (state=LEVEL_UP 우선)
       └─ state가 PLAYING으로 돌아오면 → STAGE_CLEAR 전환
  └─ 스테이지 클리어 화면: HP 30% 회복 + 패시브 스킬 3개 선택
  └─ 스킬 선택 → applyPassiveSkill() → startNextStage()
```

---

## 레벨업 강화 (6종, 매 레벨업마다 3개 무작위)

| 키 | 효과 |
|----|------|
| 발사 속도 UP | `fireRate -= 0.15f` (최소 0.3s) |
| 투사체 +1 | `bulletCount++` |
| 최대 HP +30 | `maxHp += 30`, `hp += 30` |
| 이동 속도 UP | `speed += 30f` |
| 마법진 추가 | `orbCount++` |
| 부메랑 추가 | `hasBoomerang = true` |

---

## 패시브 스킬 (6종, 매 스테이지 클리어마다 3개 무작위, 중복 선택 가능)

| 키 | 효과 |
|----|------|
| 체력 재생 | `hpRegen += 3f` (초당 자동 회복) |
| 흡혈 | `lifesteal += 2f` (처치마다 회복) |
| 철갑 방어 | `damageReduction += 0.15f` (최대 60%) |
| 경험치 증폭 | `xpMultiplier *= 1.3f` |
| 강인함 | `maxHp += 60f`, `hp += 60f` |
| 광전사 | `speed += 50f` |

---

## 이벤트 흐름

```
적 사망
  GameEngine.update() deadEnemies 처리
    → player.addXp()           → onXpChanged → HUD XP바
                                → (레벨업) onLeveledUp → state=LEVEL_UP
    → player.hp += lifesteal   (흡혈 패시브)
    → stageKillCount++         (보스 제외)
    → (보스) stageClearPending = true

stageKillCount >= stageKillQuota && !stageBossSpawned
    → spawner.spawnStageBoss()

stageClearPending && state==PLAYING (update 최상단 체크)
    → hud.stageClearSkillChoices 셔플
    → state = STAGE_CLEAR

플레이어 피격
  player.takeDamage(amount * (1 - damageReduction))
    → onHpChanged → HUD HP바
    → onHitFlash → HUD 빨간 플래시
    → (사망) onDied → scores.submit() → state=GAME_OVER
```

---

## 주요 상수

| 항목 | 값 |
|------|----|
| Player.speed | 260f |
| Player.maxHp | 100f |
| Weapon.fireRate | 1.2s |
| Weapon.detectRadius | 400f |
| Bullet.damage | 20f |
| Bullet.speed | 500f |
| Bullet.lifetime | 1.2s |
| Orb.damage | 15f / 0.4s |
| Boomerang.interval | 3s |
| Enemy.speed | 55f |
| Enemy.maxHp | 20f |
| Enemy.damage | 6f |
| Boss.maxHp | 800f |
| Boss.chargeSpeed | 320f |
| Spawn.baseInterval | 3s |
| Spawn.minInterval | 0.6s |
| Spawn.radius | 480f |
| Chicken.interval | 15s |
| Stage.killQuota | stage×15 (최대 60) |

---

## 자주 발생하는 문제

### 배경(체커보드)이 사라짐
`paint.style = STROKE`로 끝난 draw 함수 이후 배경이 외곽선만 그려지는 현상.
**해결**: draw 함수 마지막에 `paint.style = Paint.Style.FILL` 복원.
현재 `VirtualJoystick.draw()`, `Weapon.draw()`, `HUD.draw*()` 모두 복원 처리됨.

### 스레드 충돌 (터치 vs 게임 루프)
터치 이벤트(UI 스레드)와 게임 로직(render 스레드)이 공유 데이터에 접근.
**규칙**: `tapX`, `tapY`만 `@Volatile`로 공유. 나머지 게임 상태는 게임 루프 내에서만 수정.

### 적 리스트 동시 수정
`enemies.forEach` 중 `enemies.remove()` 하면 `ConcurrentModificationException`.
**규칙**: `deadEnemies` 임시 리스트에 모은 뒤 루프 밖에서 `removeAll`.

---

## HUD 폰트 사이즈 기준값

모바일 실기기 가독성을 위해 조정된 값. 새 텍스트 요소 추가 시 이 기준 이하로 내리지 말 것.
모든 값은 `* engine.scale` 적용 전 기준 (HUD.kt 내 `Xf * s` 형식).

| 위치 | 기준값 |
|------|--------|
| 레벨(Lv.N) / 타이머 | 20f |
| 킬/점수 통계 | 16f |
| 스테이지 진행도 텍스트 | 15f |
| 일시정지 버튼(II) | 22f |
| BOSS 등장 경고 | 30f |
| 레벨업 패널 제목 | 28f |
| 레벨업 선택지 버튼 | 26f |
| 스테이지 클리어 제목 | 26f |
| 클리어 통계 / HP 회복 | 16f |
| 패시브 스킬 섹션 제목 | 18f |
| 스킬 이름 | 18f |
| 스킬 설명 | 15f |
| 일시정지 메뉴 제목 | 26f |
| 게임오버 제목 | 30f |
| 게임오버 통계 | 17f |
| 신기록 텍스트 | 20f |
| 최고기록 표시 | 16f |
| 버튼 공통 텍스트(drawPanelBtn) | 18f |

### 홈 화면 XML (activity_home.xml, sp 단위)

| 위치 | 기준값 |
|------|--------|
| 게임 타이틀 | 40sp |
| 부제목 / 시작 버튼 | 22sp |
| 최고기록 텍스트 | 18sp |
