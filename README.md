# Low-Health-Vignette

체력이 떨어질수록 화면 가장자리가 붉어지는 Paper 플러그인입니다. 플레이어마다 현재 체력과 최대 체력을 비교해 경고 강도를 적용합니다.

- 기본 시작점은 최대 체력 50% 미만입니다. 최대 체력 20 기준으로 하트 5칸 아래부터 서서히 붉어집니다.
- 체력이 2 HP(하트 1칸) 이하일 때 가장 진합니다. 설정한 시작점이 2 HP 이하이면 시작점의 절반에서 가장 진해집니다.
- 체력이 회복되면 색이 옅어지고 시작점까지 회복하면 사라집니다.

## 설치와 설정

[최신 릴리스](https://github.com/fantabe/low-health-vignette/releases/latest)의 JAR를 서버 `plugins` 폴더에 넣고 Paper를 기동합니다. 생성된 `plugins/Low-Health-Vignette/config.yml`에서 아래 값을 바꿀 수 있습니다.

| 설정 | 기본값 | 범위 |
| --- | ---: | --- |
| `start-health-percent` | 50.0 | 0 초과, 100 이하 |
| `max-intensity-percent` | 100.0 | 0~100. 0이면 효과를 끕니다. |

`/low-health-vignette reload`로 설정을 다시 읽습니다. 콘솔 또는 `low-health-vignette.reload` 권한이 필요하며 기본 권한은 OP입니다.

## 지원 버전

두 버전대에서 같은 JAR를 사용할 수 있습니다.

| 마인크래프트 버전 (Paper) | 서버 Java |
| --- | --- |
| 1.21.4~1.21.11 | Java 21 |
| 26.1~26.3 | Java 25 |

**직접 검증한 조합**은 Paper 1.21.4(Java 21)와 Paper 26.3(Java 25)입니다.

## 빌드

컴파일 기준은 Paper 1.21.4 API와 Java 21입니다.

```sh
mvn clean package
```

빌드 결과는 `target/Low-Health-Vignette-1.0.0.jar`에 생성됩니다.
