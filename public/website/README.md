# Dantech Electrical Website

Standalone, zero-dependency website for **Dantech Electrical** (`index.html`), bundled directly with the Android app's offline preview (`app/src/main/assets/dantech_web/index.html`) and ready to publish on any static web host.

## Included Features

- **Live Kenya Regional Pricing Calculator** (Tier A Metro `1.25×`, Tier B Major Towns `1.00×`, Tier C Upcountry `0.85×` with free 10 km zone and `KES 50/km` mileage).
- **20 Electrical Repair & Upgrade Services** with search, complexity tier filters, and interactive detail modals showing full labour breakdowns and compatible recommended parts.
- **Official 81-SKU Hardware Price List** with category/brand filters, sorting, quantity steppers, and **Download CSV** export.
- **Interactive Quote Builder** with floating quick-access bar, **Copy Itemized Quote**, **Print / Save PDF** invoice formatting, **Download .TXT**, and direct `mailto:dantuitoek@gmail.com` dispatch.
- **Light & Dark Theme Toggle** plus a **Why Choose Dantech & FAQ** section.

## Local Preview

Open `public/website/index.html` directly in any browser, or run a simple local server from this folder:

```bash
python3 -m http.server 8080
```

Then visit `http://localhost:8080`.

## Hosting Options

> **Note:** Keep the project root `firebase.json` unchanged if you use this repository's Firestore rules setup and emulator tests.

### Option 1: Netlify Drop (Fastest)
1. Go to [app.netlify.com/drop](https://app.netlify.com/drop).
2. Drag and drop the `public/website/` folder onto the page.
3. Your live HTTPS URL is ready immediately.

### Option 2: GitHub Pages
1. Copy `index.html` into a dedicated repository or `docs/` folder.
2. Open **Settings → Pages**, select your branch and folder, and save.

### Option 3: Firebase Hosting (Separate Hosting Config)
Use a separate site directory so you don't overwrite the Android project's Firestore `firebase.json`:

```bash
mkdir dantech-hosting && cd dantech-hosting
cp ../public/website/index.html ./
firebase init hosting   # choose public directory "." and single-page = No
firebase deploy --only hosting
```

## Keeping the Android Preview in Sync

Whenever you edit `public/website/index.html`, copy it into the Android app assets before rebuilding:

```bash
cp public/website/index.html app/src/main/assets/dantech_web/index.html
```
