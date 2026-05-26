# 런처 아이콘 후보

| 파일 | 설명 |
|------|------|
| `launcher_icon_1.png` | 스파이럴 달력 + 빨간 상단 바 |
| `launcher_icon_2.png` | 탁상 달력 (크림 배경) |

## 아이콘 바꿔 테스트하기

프로젝트 루트에서 PowerShell:

```powershell
# 1번 아이콘
.\scripts\set-launcher-icon.ps1 -Option 1
.\gradlew.bat assembleDebug

# 2번 아이콘
.\scripts\set-launcher-icon.ps1 -Option 2
.\gradlew.bat assembleDebug
```

APK 설치 후 홈 화면 아이콘이 바뀝니다.  
이미 설치된 앱은 **삭제 후 재설치**하거나, 아이콘이 안 바뀌면 런처 캐시 때문에 **앱 제거 → 재설치**가 확실합니다.

현재 적용: **1번** (기본)
