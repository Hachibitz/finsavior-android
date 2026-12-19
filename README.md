# FinSavior Android (Kotlin + Jetpack Compose)

App Android nativo do **FinSavior**, migrado de `finsavior-ui` (React + Capacitor).

- **applicationId:** `br.com.finsavior`
- **minSdk:** 24 | **targetSdk:** 36
- **versionCode:** 40 | **versionName:** `5.0.0`
- **Pagamentos:** Apenas **Google Play Billing** (sem Stripe).
- **Backend:** Consome a mesma API REST de `finsavior-monolith` (`https://www.finsavior.com.br/api/`).

## Como rodar

1. Abra a pasta `finsavior-android` no **Android Studio** (aguarde o *Gradle Sync*).
2. Em `local.properties` (ignorado pelo Git), confirme o caminho do SDK (`sdk.dir=...`).
   - Por padrão, builds `debug` apontam para `http://10.0.2.2:8085/api/` (no emulador, `10.0.2.2` equivale ao `localhost` do seu PC).
   - Para apontar o build `debug` para produção, adicione em `local.properties`:
     ```properties
     API_BASE_URL_DEBUG=https://www.finsavior.com.br/api/
     ```
3. Selecione um emulador ou dispositivo físico e clique em **Run**.

### Via linha de comando
```bash
# Compilar debug
./gradlew assembleDebug

# Rodar testes unitários
./gradlew testDebugUnitTest
```

## Estrutura do projeto

```text
app/src/main/java/br/com/finsavior/
├── FinSaviorApplication.kt       # Entry point do app (cria o AppContainer)
├── MainActivity.kt               # Single Activity que hospeda o Jetpack Compose
├── core/
│   ├── di/AppContainer.kt        # Injeção de dependência manual
│   ├── network/                  # Retrofit, OkHttp, AuthInterceptor, TokenAuthenticator (refresh 401)
│   ├── storage/TokenStorage.kt   # Tokens JWT criptografados (Android Keystore)
│   └── ui/theme/                 # Cores, Tipografia, FinSaviorTheme, FinSaviorBackdrop, GlassCard
├── data/
│   ├── model/                    # DTOs (@Serializable) e modelos de domínio
│   └── repository/               # Camada de acesso a dados (Auth, Bill, Card, User)
└── ui/
    └── AppRoot.kt                # Raiz da interface Compose
```

## Segredos (não versionados)
- `local.properties` (SDK path, `RELEASE_STORE_*`, `API_BASE_URL_DEBUG`)
- `app/google-services.json` (copie de `finsavior-ui/android/app/google-services.json` quando adicionarmos Firebase)
- `*.jks` / `*.keystore`
