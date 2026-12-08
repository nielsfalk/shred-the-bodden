# Shred the Bodden

Shred the Bodden is a non-commercial kitesurfing merch brand. This project is its
dark, responsive landing page with a photo gallery and an imprint.

## Status

T01 to T03 are complete: the repository, gallery images, image build script,
Gradle multi-module scaffold, tests, git hooks, and the first three pages are in
place. T04 adds gallery sorting and full-size navigation.

## Tech stack

- **Client:** Kobweb (Kotlin/JS) with Silk UI components
- **Server:** Ktor
- **Shared:** Kotlin Multiplatform module for models, validation, and utilities
- **Build:** Gradle multi-module build (`client`, `server`, `shared`)
- **Tests:** Kotest `FreeSpec`, Kotlin power asserts, Kotlin Datatable plugin
- **Git hooks:** `scripts/git-hooks`, installed with `./gradlew installHooks`
- **Database:** PostgreSQL via Exposed will be added with voting (T05)

## Pages

The site is dark with neon green and magenta accents. A shared header links the
pages on mobile and desktop.

### Landing (`/`)

- Shows
  `client/src/jsMain/resources/public/images/jpg/logo-52-grunge-schwarz-silver-popping_bearbeitet.jpg`
  as the hero image, scaled to fit the viewport.
- Adds a short tagline and links to the gallery and the imprint.

### Gallery (`/gallery`)

- Shows every image as a responsive grid of thumbnails.
- Reads the generated `/images.json` manifest at runtime.
- Sorting, the full-size view, and voting come in T04 and T05.

### Imprint (`/imprint`)

- Contains the legal notice (Impressum) with the operator details.

## Images

The image pipeline is `images/build-images.kts`:

| Folder                                                    | Contents                              | Committed |
| --------------------------------------------------------- | ------------------------------------- | --------- |
| `images/original/`                                        | Source images; kept locally           | No        |
| `client/src/jsMain/resources/public/images/thumbnail/`    | 336x180 thumbnails with black padding | Yes       |
| `client/src/jsMain/resources/public/images/jpg/`          | Full-size images, max 1920x1080       | Yes       |
| `client/build/generated/image-manifest/public/images.json` | Gallery manifest, generated at build  | No        |

- Regenerate derived images with `kotlin images/build-images.kts`.
- Set `OUTPUT_DIR` to write the derived images somewhere else.
- The script trims black borders, flattens transparency onto black, and never
  upscales the full-size images.
- Outputs inherit the source image's file modification time, which is the date
  used for "newest first" sorting.
- The Gradle task `generateImageManifest` turns those dates and paths into
  `images.json`, which Kobweb serves from the site root.
- Each source image produces one `.jpg` with the same base name in
  `thumbnail/` and `jpg/`.

## Development

Prerequisites:

- JDK 21+
- [Kobweb CLI](https://github.com/varabyte/kobweb-cli) for the client dev server

Build and run:

```sh
./gradlew build
./gradlew :server:run
cd client && kobweb run
```

The client runs at `http://localhost:8081`; the server exposes
`GET http://localhost:8080/api/health`.

Install the Git hooks once per clone:

```sh
./gradlew installHooks
```

Git commit rules are in [agents.md](agents.md).

## Tasks

- [x] T01 create git repository with readme, agents.md, build-images.kts, thumbnails and jpg
- [x] T02 set up the project from pwaTemplate with its Gradle configuration and stack
- [x] T03 implement the landing page with hero, gallery, and imprint
- [ ] T04 implement the gallery (thumbnail mode, date sorting, full-size navigation)
- [ ] T05 implement voting, vote-based sorting, and PostgreSQL persistence
- [ ] T06 deploy the page
