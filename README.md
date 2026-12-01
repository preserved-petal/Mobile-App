# FormatiQs — Android app and matching web replica

Live website: https://preserved-petal.github.io/Mobile-App/

A reproduction of [FormatiQs](https://www.formatiqs.in/), integrated into the existing Android application. The app uses the same bundled HTML, original stylesheet, Manrope fonts, logos, photographs and responsive layouts as the browser version. It does not require the live website to display the captured content.

## Included experience

- Home, About Us, What We Do, Know More, Insights, Contact and For Client pages.
- All nine published insight articles captured on 1 December 2026.
- All 22 service cards, category filters and expanded service details.
- Light/dark mode, mobile drawer, back-to-top control and cookie preference controls.
- Local fonts and images, including the original blue/purple gradients and FormatiQs branding.
- An Android launch activity with local asset loading, native Back navigation and explicit email/phone/browser handoffs.

The browser check exercises 18 HTML routes, including two unavailable-policy notices, and 178 rendered image occurrences. It covers the service and article filters, expansions, theme persistence, cookie choices, form handoff, internal links and 320px/390px layouts. Figures describe this captured version, not a permanent live-site inventory.

## Preview in a browser

```sh
npm install
npm run preview
```

Open `http://127.0.0.1:4173/`. Serve `web/` over HTTP rather than opening its files directly: service details are loaded from a local JSON file. There is no web build step.

```sh
npx playwright install chromium
npm run test:web
```

Browser screenshots and results are written to ignored `qa-output/`. GitHub Actions also uploads these as the `formatiqs-web-checks` artifact.

## Android

`app/src/main/java/com/example/MainActivity.kt` uses AndroidX `WebViewAssetLoader` to serve `web/` at `https://appassets.androidplatform.net/assets/index.html`. The Gradle assets source points directly to `web/`, so there is one copy of the interface.

Device-file access and mixed-content loading are disabled. No JavaScript-to-native bridge is exposed. Local links stay in the app; email, telephone and external HTTP(S) links are handed to an appropriate installed application. The shell handles system bars, keyboard insets, Back navigation and activity state restoration.

The existing application ID is retained for continuity. The visible app name and launcher branding are FormatiQs. The previous Preserved Petal Compose implementation remains in `LegacyPetalApp.kt` and the original supporting modules; it is not the launch experience. The FormatiQs interface does not invoke the old AI features.

GitHub Actions installs JDK 21, Gradle 9.3.1 and the declared Android SDK, builds a **debug APK**, and runs unit/Robolectric checks. Download `formatiqs-android-debug` from a successful workflow run. Local Android builds need the equivalent SDK/JDK/Gradle setup and a debug keystore at the existing configured path. Robolectric dependencies use the Google-hosted Maven Central mirror to avoid the observed Maven Central HTTP 429 on its large native runtime. Other dependency repositories remain unchanged. Release signing remains the repository's existing owner-supplied configuration; no signing secrets are committed.

## Form handling

The original contact and newsletter endpoints were observed at `/api/contact` and `/api/newsletter`. Their backend code, database and credentials were not supplied or copied.

By default, both forms prepare an email to `coe@formatiqs.in` for the visitor to review and send. A visible note explains this. The page never claims a submission or subscription succeeded without a backend response.

To connect an approved backend, set `contactEndpoint` and/or `newsletterEndpoint` in `web/config.js`. Use HTTPS endpoints that permit the browser/app origin and apply server-side validation, rate limiting and appropriate data handling. The contact JSON field mapping matches the observed reference frontend. Do not put credentials into this browser file.

No forms were submitted to the original website during inspection or testing.

## Reference boundaries

The public reference returned **404** for `/privacy` and `/terms` during capture. Their local routes contain a clearly labelled notice and the published contact address; no legal policy was fabricated. Placeholder social links from the original are identified as unavailable instead of inventing profile URLs.

`web/asset-provenance.json` records the source URLs and capture timestamp. The captured business content, statistics, contact details and images are reproduced from the reference; they have not been independently audited. Visual equivalence is based on reusing the original layout/styles/assets and desktop/mobile inspection. React-specific motion and server behaviour are recreated with local JavaScript rather than the original server runtime.

Cookie choices and theme are saved locally. No analytics or marketing trackers are bundled; accepting optional preferences does not itself install any tracker. Contact form contents are not persisted by this replica.

## Repository layout

- `web/`: shared browser and Android interface, assets and interaction logic.
- `tests/web-smoke.cjs`: browser/navigation/responsive checks.
- `app/src/main/java/com/example/MainActivity.kt`: Android wrapper.
- `app/src/test/java/com/example/FormatiqsActivityTest.kt`: native navigation/contact boundary checks.
- `.github/workflows/blank.yml`: Android build/test and web verification jobs.

The repository is public at the owner’s request. `.github/workflows/pages.yml` checks and publishes `web/` to GitHub Pages at https://preserved-petal.github.io/Mobile-App/. The original FormatiQs domain and app-store release configuration are unchanged.
