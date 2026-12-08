# Shred the Bodden

Shred the Bodden is a non-commercial kitesurfing merch brand. This project is its
dark, responsive landing page with a photo gallery and an imprint.

## Status

T01 is complete: the repository, gallery images, image build script, and project
rules are in place. The application scaffold is planned in T02.

## Tech stack (planned)

The project will use the stack and Gradle configuration from the sibling
`pwaTemplate` project. Setting it up is T02.

- **Client:** Kobweb (Kotlin/JS) with Silk UI components
- **Server:** Ktor
- **Database:** PostgreSQL via Exposed, started locally with Docker Compose
- **Shared:** Kotlin Multiplatform module for models, validation, and utilities
- **Build:** Gradle multi-module build (`client`, `server`, `shared`)
- **Tests:** Kotest `FreeSpec`, Kotlin power asserts, Kotlin Datatable plugin,
  Testcontainers
- **Git hooks:** `scripts/git-hooks`, installed with `./gradlew installHooks`

## Page

The page is dark, good-looking, and works on mobile and desktop.

### Landing

- Shows `images/jpg/logo-52-grunge-schwarz-silver-popping_bearbeitet.jpg` as the
  hero image, scaled to fit the viewport.
- Links to the gallery and the imprint.

### Gallery

- Starts in thumbnail mode.
- Can be sorted by date descending or by most 👍 votes.
- Clicking a thumbnail opens the full-size image, scaled to fit the screen.
- Full-size mode supports previous, next, and back navigation.
- Each image has a vote button.
- `localStorage` records votes so a device can vote for an image only once.

Voting is deferred for now. Until it is scheduled, only date-descending sorting
is in scope; vote sorting and the vote button follow later.

### Imprint

- Contains the legal notice (Impressum).
- The operator details still need to be added.

## Images

The image pipeline is `images/build-images.kts`:

| Folder              | Contents                              | Committed |
| ------------------- | ------------------------------------- | --------- |
| `images/original/`  | Source images; kept locally           | No        |
| `images/thumbnail/` | 336x180 thumbnails with black padding | Yes       |
| `images/jpg/`       | Full-size images, max 1920x1080       | Yes       |

- Regenerate derived images with `kotlin images/build-images.kts`.
- The script trims black borders, flattens transparency onto black, and never
  upscales the full-size images.
- Outputs inherit the source image's file modification time, which is the date
  used for "newest first" sorting.
- The gallery needs those dates at runtime, so the build should emit a small
  image manifest instead of relying on HTTP headers.
- Each source image produces one `.jpg` with the same base name in
  `thumbnail/` and `jpg/`.

## Development

Prerequisites once T02 is complete:

- JDK 21+
- Docker (for PostgreSQL)
- Kobweb CLI

Planned build and run commands:

```sh
docker compose up -d
./gradlew build
./gradlew :server:run
cd client && kobweb run
```

Git commit rules are in [agents.md](agents.md).

## Tasks

- [x] T01 create git repository with readme, agents.md, build-images.kts, thumbnails and jpg
- [ ] T02 set up the project from pwaTemplate with its Gradle configuration and stack
- [ ] T03 implement the landing page with hero, gallery, and imprint
- [ ] T04 implement the gallery (thumbnail mode, date sorting, full-size navigation)
- [ ] T05 implement voting and vote-based sorting
- [ ] T06 deploy the page
