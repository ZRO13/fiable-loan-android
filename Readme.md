<div align="center">
  <img src="https://campusvirtual2.ug.edu.ec/altlogin/assets/images/logo/UgHorizontalColor.svg" alt="Universidad de Guayaquil" width="350">

  <h1>FiableLoan</h1>
  <p><em>Aplicación Android — Clean Architecture, MVVM y Jetpack Compose</em></p>
</div>

Aplicación Android desarrollada en **Kotlin** y **Jetpack Compose** siguiendo **Clean Architecture** y **MVVM** para registrar préstamos (*prestado por mí* y *me prestaron*), gestionar devoluciones con checklist de estado y calcular un índice de fiabilidad (`0–100`) por persona.

## Arquitectura y estructura del paquete (`com.zero.fiableloan`)

* **`domain`**
    * `model`: `LoanType`, `LoanStatus`, `Loan`, `PersonReliability`.
    * `repository`: `LoanRepository` (contrato agnóstico a la fuente de datos).
    * `usecase`: `GetLoansUseCase`, `CreateLoanUseCase`, `MarkLoanReturnedUseCase`, `CalculateReliabilityUseCase`.
* **`data`**
    * `datasource`: `InMemoryLoanDataSource` con flujo reactivo (`StateFlow`) y datos iniciales en memoria.
    * `repository`: `LoanRepositoryImpl` que implementa `LoanRepository` sobre la fuente en memoria.
* **`ui`**
    * `screens.loans`: `LoansUiState`, `LoansViewModel`, `LoansScreen`.
    * `theme`: `FiableLoanTheme` y recursos visuales de Material 3.
    * `MainActivity.kt`: ensamblado de dependencias y punto de entrada Compose.

## Funcionalidades principales

* **Registro de préstamos:** creación de préstamos (`LENT` / `BORROWED`) con validación de campos y fecha de vencimiento.
* **Cierre y devoluciones:** registro de devoluciones indicando si el ítem llegó con daños o incompleto (`DAMAGED`), tarde (`RETURNED_LATE`) o a tiempo (`RETURNED_ON_TIME`), junto con notas de estado.
* **Índice de fiabilidad (`0–100`):** cálculo automático por persona a partir de su historial, penalizando retrasos/vencimientos y daños.
* **Filtros rápidos:** filtrado de préstamos por estado (*Todos*, *Activos*, *Cerrados*) y por persona tocando su indicador de fiabilidad.

## Evolución hacia backend (Spring Boot + PostgreSQL / Neon Tech)

Actualmente la persistencia opera en memoria mediante `InMemoryLoanDataSource` y `LoanRepositoryImpl`. Para conectar la app a una API REST en **Spring Boot** respaldada por **PostgreSQL (Neon Tech)**:

1. Agregar cliente HTTP y serialización (por ejemplo, Retrofit + Kotlinx Serialization o Gson) y el permiso `INTERNET` en `AndroidManifest.xml`.
2. Crear los DTOs de red y un *mapper* entre DTO y modelos de `domain.model`.
3. Implementar una fuente remota y `RemoteLoanRepositoryImpl` cumpliendo `LoanRepository` sin modificar la capa `domain` ni la `ui`.

## Ejecución y compilación

1. Abre el proyecto en **Android Studio** y espera la sincronización de Gradle.
2. Verifica que el SDK y las versiones de dependencias en `gradle/libs.versions.toml` y `app/build.gradle.kts` estén alineadas con tu entorno local.
3. Selecciona un emulador o dispositivo físico y ejecuta la configuración `app`.
