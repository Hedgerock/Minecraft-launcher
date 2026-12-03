## Unreleased

### Added

- Documented the shared monotonic deadline boundary
- Documented the vanilla client artifact preparation boundary
- Added bounded HTTPS preparation of the vanilla client artifact, producing a manifest file entry from verified bytes

### Changed

- Reused a shared monotonic deadline for manifest, signature, and vanilla asset HTTP loading

---

## v0.11.0 – Vanilla Launch Preparation

### Added

- Documented immutable first publication policy for signed managed manifests
- Documented publisher signing key source decision
- Added a local CLI for signing managed manifest bytes and exporting the matching Ed25519 public key from a password-protected
  PKCS#12 keystore
- Documented optional manifest loader semantics for vanilla launch preparation
- Added support for manifest JSON without loader metadata
- Documented client artifact classpath boundary decision
- Added manifest-declared client artifact to game classpath through launch metadata and JSON mapping
- Documented Minecraft asset index launch boundary decision
- Added asset index file metadata to the manifest model, resource projection, and JSON mapping
- Added `${assets_root}` and `${assets_index_name}` launch substitutions with rejection of a missing required index name
- Added integration coverage for recovery of missing and corrupted asset index files
- Added launcher lifecycle integration coverage for combined client artifact, asset index, and asset object recovery
- Documented vanilla asset preparation boundary decision
- Added vanilla asset index parsing and verification of unique asset object bytes as a foundation for managed manifest preparation
- Documented vanilla asset resource source boundary for managed manifest preparation
- Added verified vanilla asset index results containing the original byte size and SHA-256
- Added URI-bound vanilla asset resource handles and preserved source URIs in prepared asset object results
- Added HTTPS vanilla asset resource loading with redirect rejection
- Added hash-based vanilla asset object sources and bounded loading of verified asset indexes with source URI preservation
- Added mapping of verified vanilla assets to manifest resources with completeness validation and source URI preservation
- Added integration coverage for vanilla asset preparation, including object deduplication, integrity failures, and resource
  closure
- Documented managed manifest asset assembly boundary decision
- Added managed manifest asset assembly from a JSON template with complete asset field replacement and preservation of other JSON data
- Added integration coverage for managed manifest asset assembly with preservation of other JSON data
- Documented foundation stabilization scope, progress tracking, and completion criteria
- Added regression coverage for architecture import rules and source-file check integration
- Documented shared architecture test support boundary decision
- Added a test-only architecture support module with a shared Java source import parser
- Added application source-import checks rejecting launcher UI and JavaFX namespaces, with source-file inspection regression
  coverage
- Documented shared source-file inspection boundary for architecture checks
- Documented shared fake Java executable test support boundary
- Documented bounded HTTP loading boundary for manifests and signatures
- Documented bounded resource download boundary with size validation before target replacement
- Documented shared HTTP test support boundary
- Documented bounded HTTP loading for vanilla assets

### Changed

- Included buildSrc verification in the Windows and Linux CI checks
- Strengthened core and UI import-boundary checks using Java source parsing without expanding UI allowlists
- Moved core and UI import parsing to shared test support without changing boundary policies
- Moved project-root lookup and architecture source-file inspection to shared test support without changing module policies
- Consolidated digest and stream-close tracking helpers in vanilla asset preparation tests with standalone regression coverage
- Consolidated fake Java executable preparation in test-only process support with standalone regression coverage
- Consolidated local HTTP server setup and paused responses in shared test support
- Enabled Gradle dependency caching in CI while preserving wrapper validation
- Updated Jackson BOM to 2.23.0 in launcher-api and launcher-preparer
- Aligned Gradle project version with v0.11.0

### Fixed

- Prevented game process output blocking by inheriting launcher stdout and stderr
- Bounded Java version probe execution and output, with bounded cleanup and interruption handling
- Fixed detection of multiline and comment-only empty catch blocks with regression coverage
- Preserved secondary cleanup and diagnostic reporting failures as suppressed exceptions without replacing the original failure
- Bounded HTTP request duration and response size for manifest and signature downloads
- Bounded HTTP resource download time and enforced size limits before replacing target files
- Bounded vanilla asset HTTP loading with per-request deadlines and local size limits for the index and individual objects

---

## v0.10.0 – Manifest Trust Foundation

### Added

- Documented publisher-managed manifest source boundary decision
- Documented startup manifest source selection boundary decision
- Documented bundled managed manifest URI source decision
- Documented managed manifest acceptance boundary decision
- Documented managed manifest authenticity boundary decision
- Documented managed manifest signature delivery contract decision
- Added Ed25519 verification of original managed manifest bytes before JSON mapping
- Added separate binary signature retrieval and bundled public key loading for managed manifests
- Added test coverage for signed managed manifest assembly and HTTP redirect rejection
- Documented signed managed manifest publication boundary decision
- Documented managed manifest resource URI boundary decision
- Added managed manifest resource URI validation before launcher lifecycle
- Added HTTPS-only resource downloads without redirect following for managed sources
- Documented local resource write boundary decision
- Documented release artifact trust and security review as a future direction
- Added trusted-root validation for local download and native extraction targets, including existing directory redirects

### Changed

- Selected the bundled manifest URI source for default startup and required `--local-config` for local file selection
- Preserved the selected manifest source kind through startup and application assembly without passing it to launcher-core
- Wired signed manifest loading for the managed source while retaining unsigned loading for technical sources
- Selected resource download transport by manifest source kind while preserving technical source behavior
- Expanded `clean check` CI coverage to Ubuntu and Windows
- Updated CI actions and upgraded the Gradle Wrapper to 9.8.1
- Aligned Gradle project version with v0.10.0
- Added Maven Central to `buildSrc` plugin and dependency resolution

---

## v0.9.0 – Local UI Launch Flow

### Added

- Selected local diagnostics for unexpected presentation launch failures as the next development candidate
- Documented local presentation launch diagnostics boundary decision
- Added local diagnostics for unexpected presentation launch execution and completion handler failures
- Added controlled logging of diagnostic source and exception type without raw exception messages
- Documented presentation launch phase reporting boundary decision
- Added application-level mapping and per-request delivery of presentation launch phases
- Added JavaFX display of the current presentation launch phase
- Added diagnostics for synchronous presentation phase handler failures without changing launch completion
- Added integration coverage for presentation launch phase delivery through production Bootstrap
- Documented launcher manifest source boundary decision
- Documented launcher user directories boundary decision
- Added platform-aware resolution of user configuration and data paths
- Documented presentation startup configuration failure boundary decision
- Added presentation startup state and safe configuration failure message
- Documented unified startup manifest URI validation boundary decision
- Documented startup user paths failure boundary decision
- Documented explicit launcher directory failure boundary decision
- Added opt-in JavaFX smoke coverage for explicit local HTTP manifest URI, launch phase display and successful process start
- Documented presentation startup configuration retry boundary decision
- Documented manifest trust and local resource integrity as a future direction
- Added retry of local startup configuration after external correction of `keystone.properties`
- Distinguished retryable local manifest configuration failures from other startup configuration failures
- Documented the local manifest URI configuration file contract
- Documented Gradle project version alignment with release tags

### Changed

- Connected local manifest URI configuration and platform-aware user directories to startup configuration
- Changed JavaFX startup to show the window and launch action disabled when local manifest URI configuration cannot be loaded
- Applied unified startup manifest URI validation to local configuration and explicit launch arguments
- Handled expected user paths resolution failures in JavaFX startup without a working-directory fallback
- Handled invalid explicit launcher directory arguments as startup configuration failures without changing relative path
  support
- Changed JavaFX startup status to guide local configuration retry without exposing the manifest URI or file path
- Aligned Gradle project version with v0.9.0

---

## v0.8.0 – Presentation Launch Boundary

### Added

- Selected presentation launch boundary as next candidate
- Documented presentation launch request boundary decision
- Added application boundary for background presentation launch requests
- Added JavaFX result handler for UI-thread delivery of launch results
- Connected JavaFX entrypoint to presentation launch boundary
- Added architecture coverage for launcher UI dependency boundary
- Documented presentation launch state boundary decision
- Added presentation layer development roadmap
- Documented logging and operational diagnostics as a future direction
- Added minimal presentation launch state model
- Added minimal JavaFX launch status presentation
- Documented generic launch failure context boundary decision
- Added generic launch failure context model
- Documented presentation launch failure boundary decision
- Added presentation launch failure model and safe message mapping
- Documented presentation launch completion boundary decision
- Added application-level completion outcome for accepted presentation launch requests

### Changed

- Aligned project foundation and architecture documentation with the current implementation
- Extended quality checks to reject static and non-static wildcard imports
- Extended formatting checks to cover GitHub Actions workflows and PlantUML diagrams
- Extended ADR guidelines with partial implementation notes
- Updated Gradle wrapper to 9.7.1
- Changed JavaFX launch action availability to derive from presentation launch state
- Changed launcher lifecycle failures to propagate generic failure context through `LaunchResult`
- Changed JavaFX failed launch status to display the presentation failure message
- Changed JavaFX launch handling to present unexpected execution failures without fabricating a `LaunchResult`

---

## v0.7.0 – Manifest Runtime Flow

### Added

- Documented assets index flow boundary decision
- Added assets index domain model
- Added assets index to manifest model
- Mapped assets index from manifest JSON
- Included assets in manifest resources projection
- Closed assets index flow roadmap after manifest resources projection
- Selected launch metadata flow as next development candidate
- Documented launch metadata arguments boundary decision
- Added auth launch arguments metadata to launch info
- Mapped auth launch arguments from manifest JSON
- Included auth launch arguments in game launch command
- Added launch metadata planning integration tests
- Added command building coverage for empty auth arguments and supported placeholders in auth arguments
- Selected manifest resource consistency as next development candidate
- Added local Markdown link validation to quality checks
- Included JSON resources in formatting checks
- Documented manifest resource consistency boundary decision
- Added resource set planning with structured conflict diagnostics
- Added integration coverage for compatible resource recovery and rejection of conflicting download targets before
  resource downloads

### Changed

- Moved quality checks into a buildSrc precompiled script plugin
- Moved architecture decision records into a dedicated records directory
- Applied resource set planning before verification and download

---

## v0.6.1 – Operation Lifecycle Boundary

### Added

- Documented Java process lifecycle diagnostics boundary decision
- Added Java process lifecycle diagnostics for Java runtime version detection
- Added interrupted Java version process diagnostics
- Closed Java process lifecycle diagnostics revision
- Documented launcher launch result boundary decision
- Added launcher launch result model
- Documented launcher lifecycle integration testing boundary
- Documented launcher result handling boundary decision
- Added application boundary handler for launcher result
- Documented generic operation failure context boundary decision
- Added generic operation failure context model
- Added operation exception mapping to generic failure context
- Propagated task failure context through execution strategy
- Published operation failure context in failed operation events

### Changed

- Clarified launcher lifecycle integration testing constraints for process boundary and temporary directory cleanup

---

## v0.6.0 – Java Runtime Compatibility

### Added

- Added configured Java executable override to launcher configuration
- Added Java runtime selection request for passing manifest metadata and configured Java override into runtime selection
- Added `GameLaunchPlanBuilder` port for game launch plan task and operation wiring
- Added planning builder guidelines for deciding when builders should become contracts
- Documented Java runtime failure model decision
- Added shared Java runtime failure exception for classified Java runtime errors
- Documented operation failure diagnostics decision
- Documented Java runtime roadmap transition toward Java version requirements
- Documented Java version requirements boundary decision
- Added Java version requirement model for minimal Java major version constraints
- Documented manifest source for Java version requirement decision
- Mapped Java version requirement from manifest JSON into `LaunchInfo`
- Documented Java version compatibility boundary decision
- Added Java runtime compatibility boundary and wired it into game launch plan building
- Added Java runtime version model
- Documented Java runtime version detection boundary decision
- Wired Java runtime version detection boundary into game launch planning
- Added default Java runtime version detector and wired it into application assembly
- Added default Java runtime compatibility checker and wired it into application assembly
- Added test coverage for Java runtime compatibility failure in launch planning

### Changed

- Changed game launch plan building to pass configured Java executable override into Java runtime selection
- Changed Java runtime selection to prefer configured Java executable override before manifest metadata
- Stabilized task result factory usage before future operation failure diagnostics changes
- Documented optional ADR alternatives and trade-offs guidance

---

## v0.5.0 – Java Runtime Foundation

### Added

- Added Java runtime selection contract for choosing Java executable before building game launch command
- Added Java executable readiness checker contract
- Added default Java executable readiness checker for explicit filesystem paths
- Added no-op Java executable readiness checker for current application assembly wiring
- Added Java executable reference model for separating command name and explicit filesystem path scenarios
- Added Java executable reference resolver for converting manifest Java executable metadata into `JavaExecutableReference`
- Added Java command path resolver contract for resolving command name references into explicit filesystem paths
- Added default Java command path resolver for resolving command names from PATH environment
- Added Java command PATH environment model for passing path directories and executable extensions into resolver
- Added Java command path environment provider for building resolver environment from `PATH` and `PATHEXT`
- Added invalid PATH entry filtering for Java command path environment provider
- Documented launcher-core boundary classification for orchestration, ports, policies and concrete adapters
- Added minimal GitHub Actions CI pipeline for Java 21 and `./gradlew clean check`
- Added release guidelines for changelog, tags and milestone retrospective preparation

### Changed

- Changed game launch plan building to use `JavaRuntimeSelector` instead of reading `LaunchInfo.javaExecutable`
  directly in command building
- Changed game launch plan building to run Java executable readiness check after Java runtime selection
- Changed Java runtime selection to return `JavaExecutableReference`
- Changed Java executable readiness check and game launch plan building to use `JavaExecutableReference`
- Changed `ManifestJavaRuntimeSelector` to delegate Java executable reference creation to `JavaExecutableReferenceResolver`
- Grouped Java executable runtime components under dedicated runtime package
- Changed game launch plan building to resolve Java command path before Java executable readiness check
- Changed application assembly to use default Java command path resolver and default Java executable readiness checker
- Changed manifest Java executable reference resolution to preserve explicit filesystem path scenarios
- Changed Java executable readiness check to report invalid explicit paths as readiness failures
- Centralized common Gradle module configuration in the root build script
- Removed duplicated module-level group, version, repositories and test platform configuration
- Unified JUnit test dependencies across Gradle modules
- Removed docs directory from Gradle modules while keeping documentation covered by quality checks
- Strengthened project quality checks for final newlines, empty catch blocks, System.err.println and invalid combined
  test sections
- Documented reserved modules policy for `launcher-auth`, `launcher-common`, and `launcher-ui`
- Moved concrete runtime, directory and Java executable readiness adapters out of `launcher-core`

---

## v0.4.0 – Library Native Flow

### Added

- Added launch argument placeholder resolution for game launch commands
- Added classpath entries to launch info manifest metadata
- Added classpath placeholder resolution for game launch commands
- Added configurable Java executable metadata for game launch commands
- Added minimal manifest library entries metadata
- Added real HTTP GET support for manifest loading
- Added structured download failure context
- Documented the decision to use manifest resources as the verification flow source
- Documented the minimal library metadata scope
- Documented resource path safety rules
- Added safe resource path resolution through a shared `ResourcePathResolver`
- Documented the boundary between raw library manifest metadata and selected runtime library entries
- Added a runtime library selection between manifest JSON library metadata and selected `LibraryEntry` models
- Added `LibraryArtifactMetadata` to separate downloadable library artifact metadata from runtime library metadata
- Documented the runtime environment boundary for future library selection
- Added minimal runtime environment model for library selection
- Added `RuntimeEnvironmentProvider` and system-based runtime environment detection
- Added minimal OS-specific library rules for runtime library selection
- Added manifest JSON mapping for OS-specific library rules
- Documented library classifiers and natives boundary for library selection
- Added `LibraryClassifiersMetadata` for library classifier artifacts
- Added `LibraryNativesMetadata` for native classifier mapping
- Added manifest JSON mapping for library classifiers and natives metadata
- Documented the native artifact processing boundary
- Added launcher natives directory preparation
- Added native extraction plan model
- Added native extraction plan builder
- Documented the manifest load result boundary
- Added `ManifestLoadResult` for preserving runtime library selection after manifest loading
- Documented decision regarding game classpath source
- Documented the native extraction operation boundary
- Added `EXTRACT_NATIVES` operation to launcher lifecycle
- Documented native extraction service implementation boundary
- Added `DefaultNativeExtractionService` in `launcher-natives`
- Documented native extraction exclude rules for selected native artifacts
- Added manifest JSON mapping for native extraction `extract.exclude` rules
- Added native extraction exclude rule handling in `DefaultNativeExtractionService`
- Documented natives directory launch argument decision
- Added support for resolving `${natives_directory}` from `LauncherDirectories.nativesDirectory`
  during game launch command building
- Documented decision regarding native extraction output policy
- Added native extraction output policy for replacing existing extracted files

### Changed

- Changed game classpath building to prefer manifest libraries with launchInfo classpath fallback
- Accepted the download planning architecture decision
- Clarified downloader error handling documentation
- Documented the current download progress event limitation
- Documented the planned library metadata strategy
- Documented the planned library verification strategy
- Documented manifest resource projection
- Changed verification and download plan contracts to use resource entries
- Verification flow now uses manifest resources as its source
- Verification and download services now resolve manifest resource paths through the shared safe resolver
- Changed game classpath building to resolve classpath entries through the shared safe `ResourcePathResolver`
- Moved `DirectoryProvider` ownership from `LauncherServices` to application assembly
- Changed manifest JSON mapping to convert library JSON into `RuntimeLibraryMetadata` before
  selecting runtime `LibraryEntry` models
- Changed `RuntimeLibraryMetadata` to reference `LibraryArtifactMetadata` instead of storing artifact fields directly
- Changed runtime library selection to receive `RuntimeEnvironment` as an explicit input
- Changed runtime library selection to filter libraries by OS-specific rules
- Changed `RuntimeLibraryMetadata` to include classifiers and natives metadata
- Changed runtime library selection to include native classifier artifacts for the current runtime operating system
- Changed runtime library selection to return `RuntimeLibrarySelection` with separated libraries and native artifacts
- Changed manifest loading to store `RuntimeLibrarySelection` in `LaunchContext`
- Clarified game classpath source documentation
- Changed game classpath building to use `RuntimeLibrarySelection.libraries` instead of `Manifest.libraries`
- Aligned library/native flow documentation with the implemented native launch flow

---

## v0.3.0 – Launch Runtime Stabilization

### Added

- Added operation lifecycle events for operation start, successful completion and failure
- Added LaunchOperation lifecycle contract documentation
- Added factory support for VERIFY_FILES operation
- Added status helper methods to VerificationPlan
- Added FileVerifier contract for verifying individual manifest files
- Added HashService.sha256(Path) for file hash calculation
- Added FileMetadataReader contract for read-only file metadata access
- Added module boundary documentation for launcher-core dependency policy
- Added launcher-core module boundary architecture test scaffold
- Added VerifyFilesTask for executing file verification through VerificationService
- Added DownloadPlan and DownloadPlanBuilder for deriving downloads from verification results
- Added BuildDownloadPlanTask for building and storing DownloadPlan in LaunchContext
- Added BUILD_DOWNLOAD_PLAN operation for running download planning through OperationManager
- LauncherEngine now builds DownloadPlan when verification detects files to download
- Added DOWNLOAD_FILES operation for running download execution through OperationManager
- Added launcher-downloader DefaultDownloadService scaffold
- Application assembly now wires DownloadService into the operation factory
- Added downloader preparation with FileDownloader and DefaultDownloadService wiring
- LauncherEngine now runs DOWNLOAD_FILES after building DownloadPlan
- LauncherEngine now verifies files again after download execution
- Added specialized download progress events for DOWNLOAD_FILES execution
- Added launcher state transition tests for download execution flow
- Added DownloadException in the launcher-downloader for file download failures
- Added downloaded file size validation after each file download
- Added GameLaunchPlan for describing game launch input
- Added BUILD_GAME_LAUNCH_PLAN operation before game launch
- Added GameProcessLauncher abstraction for starting game processes
- Added ProcessBuilder-based game process launcher
- DefaultGameService now launches a process from GameLaunchPlan
- Manifest now validates a file list before verification and download planning
- FileEntry now validates path, hash, size and download URL metadata
- Manifest-related models now validate the required file, loader and launch metadata
- VerificationPlan and DownloadPlan now protect their file lists from null and external mutation

### Changed

- Migrated LauncherEngine to launch operations via OperationManager
- LauncherEngine no longer uses the old execution path via TaskPipeline
- Validated the new behavior with tests for LauncherEngine and the operation execution flow
- OperationManager is now the main entry point for long-running launcher operations
- OperationResult now stores failure messages instead of printing them as side effects
- OperationFailedEvent now includes a failure message from OperationResult
- LaunchOperation now converts finalizeOperation(...) exceptions into failed operation results
- DefaultFileVerifier now uses FileMetadataReader instead of mutable FileStorage
- Updated module dependency diagram to reflect launcher-app as the composition root
- Moved concrete application assembly and infrastructure factories from launcher-core to launcher-app
- Enabled launcher-core module boundary architecture test after moving concrete factories
- Moved remaining application assembly contracts and service bundles from launcher-core to launcher-app
- Moved verification result contract into launcher-core
- LauncherEngine now runs VERIFY_FILES after LOAD_MANIFEST during launch
- LaunchContext now includes a DownloadPlan
- Aligned download flow and download events documentation with the implemented downloader behavior
- Aligned module boundary documentation with the current launcher-core and launcher-app responsibilities
- Marked early ADRs as historical where implementation details changed after the operation model migration
- Aligned verification flow documentation with the current VerificationPlan terminology
- Marked outdated verification diagrams as historical architecture snapshots
- Aligned launcher lifecycle documentation with the prepare directories launch flow
- Aligned launcher lifecycle documentation with the launch game flow
- LauncherEngine now builds GameLaunchPlan after preparing directories and before launching the game
- GameService now receives GameLaunchPlan instead of launching without explicit launch input
- LaunchInfo now validates launch metadata before building GameLaunchPlan
- BuildGameLaunchPlanTask now fails when manifest launch info is missing

### Removed

- Removed the deprecated TaskPipeline, as it is no longer used in the code
- Removed obsolete launch planning abstractions from the old task pipeline model:
  LaunchPlan, DefaultLaunchPlan, TaskFactory, DefaultTaskFactory
- Removed obsolete HashVerifier abstraction

## v0.2.0

### Added

- Session lifecycle
- Verification report builder
- Application assembly
- Infrastructure factories

### Changed

- LaunchContext decomposition started
- Launcher bootstrap simplified

---

## Phase 1

### Added

- Architecture foundation
- RFC documentation
- ADR documentation
- Architecture diagrams
- Lifecycle documentation
- Sequence examples
- Architecture review process
- Documentation guidelines

### Result

Completed architectural foundation of the launcher project

---

## Phase 2

### Added

- Completed Phase 2 concurrency architecture
- Introduced concurrent execution model
- Added project glossary
- Added architecture snapshot
- Added future architecture roadmap
- Added MIT license

### Changed

- Refined operation lifecycle
- Defined execution strategy responsibilities
- Defined operation completion semantics
- Expanded architectural documentation

### Deferred/Proposed

Documentation future architectural extensions through ADR-0008-ADR-0011

---

## V1 Implementation

## Added

- Introduced Operation architecture
- Introduced OperationManager
- Introduced OperationFactory
- Introduced ExecutionStrategy
- Added Architecture Smoke Tests
- Added architecture testing documentation
