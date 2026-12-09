# Shred the Bodden

Shred the Bodden is a non-commercial kitesurfing merch brand. This project is its
dark, responsive landing page with a photo gallery and an imprint. The site is
published at <https://nielsfalk.github.io/shred-the-bodden/>.

## Status

T01 to T05, T07 to T09, T11 and T12 are complete: the repository, gallery images, image
build script, Gradle multi-module scaffold, tests, git hooks, the first three
pages and the GitHub Pages deployment workflow are in place. The gallery shows Finder-tagged "Green" designs first,
then the newest designs, and opens every image in a full-size viewer that can
download it and that navigates with the arrow keys and with swipes on a touch
screen. Transparent originals keep their transparency. The order page
explains how to order merch with a design. The voting server (T05) stores a vote
count per image in PostgreSQL; the gallery gets voting and vote-based sorting in
T06.

## Tech stack

- **Client:** Kobweb (Kotlin/JS) with Silk UI components
- **Server:** Ktor
- **Shared:** Kotlin Multiplatform module for models, validation, and utilities
- **Build:** Gradle multi-module build (`client`, `server`, `shared`)
- **Tests:** Kotest `FreeSpec`, Kotlin power asserts, Kotlin Datatable plugin
- **Git hooks:** `scripts/git-hooks`, installed with `./gradlew installHooks`
- **Database:** PostgreSQL through Exposed and HikariCP, used by the voting API (T05)

## Pages

The site is dark with neon green and magenta accents. A shared header links the
pages on mobile and desktop, in this order: Gallery, Order, Imprint.

### Landing (`/`)

- Shows
  `client/src/jsMain/resources/public/images/full/logo-52-grunge-schwarz-silver-popping_bearbeitet.png`
  as the hero image, scaled to fit the viewport.
- Adds a short tagline and links to the gallery and the imprint.
- States above the hero image that it was generated with artificial
  intelligence.

### Gallery (`/gallery`)

- Shows every image as a responsive grid of thumbnails.
- States directly under the heading that all designs were generated with
  artificial intelligence. The full-size view repeats the notice under the
  image. Article 50 of the EU AI Act asks for such a notice.
- Reads the generated `/images.json` manifest at runtime.
- Uses the default order from `/images/gallery-order.json`: images tagged
  **Green** in Finder first, then the rest newest first. The order is curated,
  so there is no sort toggle, and the tag is not shown in the gallery.
- Clicking a thumbnail opens the full-size image in an overlay:
  - `Previous` and `Next` wrap around the gallery.
  - `Download` saves the full-size image under its own file name.
  - `Back` or `Escape` closes the viewer.
  - `ArrowLeft` and `ArrowRight` navigate while it is open.
  - On a touch screen, a swipe left or up shows the next image and a swipe
    right or down the previous one. A swipe counts when it covers 50 CSS pixels
    horizontally or vertically, whichever is longer; a shorter touch is a tap.
    Pinch zooming still works.
  - The page behind the overlay does not scroll.
- Voting and vote-based sorting come with T06. The voting server they call is
  in place (T05); see [Voting server](#voting-server).

### Order (`/order`)

- Explains in four steps how to order merch with a design: download it from the
  gallery, edit the image, send it to `shredthebodden@nielsfalk.de` and order
  with a print-on-demand service such as Spreadshirt.
- Links to the gallery and to the email address, which is the same address the
  imprint shows. Nothing is promised about what happens after an image is sent.

### Imprint (`/imprint`)

- Contains the legal notice with the operator details.
- Is written entirely in English, including the note on who is responsible for
  the content and the liability note for external links.
- Contains a section on the AI-generated images.

## Images

The image pipeline is `images/build-images.kts`:

| Folder                                                    | Contents                              | Committed |
| --------------------------------------------------------- | ------------------------------------- | --------- |
| `images/original/`                                        | Source images; kept locally           | No        |
| `client/src/jsMain/resources/public/images/thumbnail/`    | 336x180 thumbnails with padding       | Yes       |
| `client/src/jsMain/resources/public/images/full/`          | Full-size images, max 1920x1080       | Yes       |
| `client/build/generated/image-manifest/public/images.json` | Gallery manifest, generated at build  | No        |
| `client/src/jsMain/resources/public/images/gallery-order.json` | Default gallery order as a JSON list | Yes       |

- Regenerate derived images with `kotlin images/build-images.kts`.
- Set `OUTPUT_DIR` to write the derived images somewhere else.
- The script trims black or transparent borders and never upscales the
  full-size images.
- Transparency is kept. An original with transparent pixels becomes a `.png`
  with transparent padding; every other original becomes a `.jpg` with black
  padding. JPEG cannot store transparency, so only transparent originals are png.
- Outputs inherit the source image's file creation and modification time.
- Outputs inherit the source image's macOS Finder tags. Tag a source image
  "Green" to feature it at the top of the gallery.
- The script writes the default gallery order to `gallery-order.json` as a
  plain JSON list of image names: Green-tagged images first, then the rest by
  creation date, newest first. The client applies that list and appends any
  image it does not list.
- Finder tags are stored in extended attributes (`xattr`), which Git does not
  track. Run the script on macOS with the original images present to restore
  the tags; on other systems the tag step is skipped and the order is by
  creation date only. The order file is committed, so a fresh clone keeps the
  curated order.
- The Gradle task `generateImageManifest` turns the paths into `images.json`,
  which Kobweb serves from the site root.
- Each source image produces one file with the same base name in `thumbnail/`
  and `full/`. Both have the same file extension, `.jpg` or `.png`.

## Voting server

The Ktor server in `server/` stores gallery votes in PostgreSQL through Exposed
and HikariCP. The client does not call it yet; that is T06.

| Method and path          | Behaviour                                                                                   |
| ------------------------ | ------------------------------------------------------------------------------------------- |
| `GET /`                  | Answers `{}`.                                                                               |
| `GET /api/health`        | Reports that the server runs; it needs no database.                                         |
| `POST /votes/{filename}` | Raises the image's vote count by one. The body may be `{}` or empty. Answers `201 Created`. |
| `GET /votes`             | JSON array of the voted file names, the most votes first, ties by file name.                |

- `{filename}` is the gallery image's file name, such as `147_highlife.jpg` or
  `shred-the-bodden-original.png`. Letters, digits, `_`, `-` and a `.jpg` or
  `.png` ending are accepted. Anything else answers `400` and saves nothing.
- The database keeps one row per image with its vote count. Every vote raises
  the count by one, and anyone can vote for an image any number of times. The
  counts stay in the database; `GET /votes` lists only the file names.
- Only requests from `localhost`, `127.0.0.1` or a `*.github.io` page are
  served, on any port and over `http` or `https`. Every other request answers
  `403`, including requests without an `Origin` header such as curl or a health
  check.
- The server starts without contacting the database. The connection and the
  `votes` table are created by the first `POST /votes/{filename}` or
  `GET /votes`. The deployment starts the server on its first request, so the
  client must not call it on page load (T06).
- Set `DATABASE_URL` to a PostgreSQL url, either
  `postgres://user:password@host/database` or `jdbc:postgresql://host/database`.
  `DATABASE_USER` and `DATABASE_PASSWORD` supply credentials that the url lacks.
  Without `DATABASE_URL` the server still starts and the vote endpoints answer
  `503`.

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

The client runs at `http://localhost:8081/shred-the-bodden/`. The path comes
from the site's base path, which is set for GitHub Pages (see
[Deployment](#deployment)). The server exposes
`GET http://localhost:8080/api/health`.

The server tests start a PostgreSQL container through Testcontainers, so running
them needs Docker. `./gradlew build` runs them together with the client build.

The npm packages of the Kotlin/JS toolchain are pinned in
`kotlin-js-store/yarn.lock`, which is committed. Without it, every build takes
the version that was published last, and that version may not be ready to
download yet. After the Kotlin, Compose or Kobweb version changes, the build
reports a changed lock file; then run `./gradlew kotlinUpgradeYarnLock` and
commit the result.

Install the Git hooks once per clone:

```sh
./gradlew installHooks
```

Git commit rules are in [agents.md](agents.md).

## Deployment

The static site is published to GitHub Pages by the workflow in
`.github/workflows/deploy-pages.yml`.

- **Switch it on once:** the workflow cannot switch on GitHub Pages itself,
  because GitHub does not allow that with the workflow's own token. In the
  repository, open *Settings → Pages* and set *Source* to *GitHub Actions*.
  Until then, every run fails.
- **What it does:** on every push to `main`, and whenever it is started by
  hand, the workflow runs `./gradlew build` (which includes the tests), exports
  the site with `kobweb export --layout static` into `client/.kobweb/site` and
  publishes that folder.
- **Address:** GitHub Pages serves a project site under `/<repository name>/`.
  The base path in `client/.kobweb/conf.yaml` is `shred-the-bodden`. Keep it
  equal to the repository name, or remove it when the site lives at the root
  of a user site.
- **Kobweb version:** the workflow fixes the Kobweb CLI in
  `KOBWEB_CLI_VERSION`. Change it together with the Kobweb version in
  `gradle/libs.versions.toml`.
- **Test an export locally:** `kobweb export` refuses to run while a dev server
  is running, so stop the dev server first. Then run
  `kobweb export --layout static` in `client/` and look at the result with
  `kobweb run --env prod --layout static`.
- **Not deployed by this workflow:** GitHub Pages serves static files only. The
  voting server needs its own host, so voting does not work on the published
  site until it runs somewhere.

## Tasks

- [x] T01 create git repository with readme, agents.md, build-images.kts, thumbnails and jpg
- [x] T02 set up the project from pwaTemplate with its Gradle configuration and stack
- [x] T03 implement the landing page with hero, gallery, and imprint
- [x] T04 implement the gallery (thumbnail mode, green-tagged first then date sorting, full-size navigation)
- [x] T05 implement the voting server: store a vote count per image in PostgreSQL and raise it on every vote, with `POST /votes/{filename}` and `GET /votes`, reachable only from github.io or localhost
- [ ] T06 implement voting and vote-based sorting in the client; call the server only when a visitor votes or sorts by votes
- [x] T07 keep transparency with build-images.kts: transparent originals become png instead of being flattened onto black
- [x] T08 add an order page behind the gallery in the navigation, explaining how to download, edit, send and print a design
- [x] T09 prepare the GitHub Pages deployment: workflow, base path and a static export
  - The site is published at <https://nielsfalk.github.io/shred-the-bodden/>
- [ ] T10 update the generated images after every change in `images/original/`; this task repeats and stays open
  - Tag the originals in Finder first, because the tags decide the gallery order.
  - Run `kotlin images/build-images.kts` and check that it reports no failures.
  - Commit the regenerated files in `client/src/jsMain/resources/public/images/`, including `gallery-order.json`. Pushing publishes them through the deployment workflow.
- [x] T11 label the images as generated with artificial intelligence, as Article 50 of the EU AI Act asks
- [x] T12 navigate the full-size gallery view by swiping horizontally or vertically on mobile devices; the arrow keys stay
- [ ] T13 refactor the Kotlin code towards its idiomatic forms wherever a clearer form exists; this task repeats and stays open
  - Replace string concatenation with string templates: `"Total: " + total` becomes `"Total: $total"`, and text made only of literals becomes one string.
  - The behaviour stays the same, and `./gradlew build` passes.
