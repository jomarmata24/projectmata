# Projectmata Mobile Plugins for NativePHP

A suite of [NativePHP Mobile](https://nativephp.com) plugins that expose native Android & iOS capabilities to your Laravel app through a PHP facade and a JavaScript bridge.

Each package is published independently on Packagist, so pull in only what you need.

## Packages

| Package                                                            | Description                                                               | Install                                              |
| ------------------------------------------------------------------ | ------------------------------------------------------------------------- | ---------------------------------------------------- |
| [`projectmata/mobile-biometrics`](./mobile-biometrics)             | Fingerprint / Face ID / device-credential authentication.                 | `composer require projectmata/mobile-biometrics`     |
| [`projectmata/mobile-device-sensors`](./mobile-device-sensors)     | Motion snapshot, proximity sensor, moving/not-moving inference.           | `composer require projectmata/mobile-device-sensors` |
| [`projectmata/mobile-geolocation`](./mobile-geolocation)           | Current position with permission handling (Fused Location / CoreLocation).| `composer require projectmata/mobile-geolocation`    |
| [`projectmata/mobile-openvpn`](./mobile-openvpn)                   | OpenVPN client bridge — connect, disconnect, status. Requires a native OpenVPN runtime (ics-openvpn / OpenVPNAdapter). | `composer require projectmata/mobile-openvpn`        |
| [`projectmata/mobile-secure-storage`](./mobile-secure-storage)     | Encrypted key-value storage (Android Keystore / iOS Keychain).            | `composer require projectmata/mobile-secure-storage` |

## Shared requirements

- PHP `^8.1`
- Laravel `^11.0` or `^12.0` / `^13.0`
- `nativephp/mobile`
- Android `min_version 33`
- iOS `min_version 18.2`

Individual packages may add their own native dependencies (e.g. Play Services Location, AndroidX Biometric, AndroidX Security Crypto) — those are declared in each package's `nativephp.json` and resolved at mobile-build time.

## How it works

Every package ships three layers:

1. **PHP** — a Laravel service provider binds a manager class and a facade (e.g. `Projectmata\MobileBiometrics\Facades\Biometrics`). Auto-discovered on install.
2. **JavaScript** — `resources/js/index.js` registers the API on `window.NativePHP.<Namespace>` so front-end code can call it directly.
3. **Native** — Kotlin (`resources/android`) and Swift (`resources/ios`) plugins implement the bridge methods listed in `nativephp.json`.

The PHP and JS sides both route through NativePHP's `/_native/api/call` bridge, so the same logic is reachable from backend controllers and from the in-app webview.

## Install flow

```bash
# 1. Pull the package(s) you need
composer require projectmata/mobile-biometrics

# 2. Rebuild the mobile app so NativePHP bundles the native plugin + JS bridge
php artisan native:run android
# or
php artisan native:run ios
```

Laravel auto-discovery wires the service provider and facade the moment `composer require` finishes — no manual edits to `config/app.php` or `bootstrap/providers.php`.

## Repository layout

This directory is a workspace view of the plugins during development. Each subfolder is also published as its own standalone Git repo and Packagist package:

```
packages/projectmata/
├── mobile-biometrics/       → github.com/<org>/mobile-biometrics       → projectmata/mobile-biometrics
├── mobile-device-sensors/   → github.com/<org>/mobile-device-sensors   → projectmata/mobile-device-sensors
├── mobile-geolocation/      → github.com/<org>/mobile-geolocation      → projectmata/mobile-geolocation
├── mobile-openvpn/          → github.com/<org>/mobile-openvpn          → projectmata/mobile-openvpn
└── mobile-secure-storage/   → github.com/<org>/mobile-secure-storage   → projectmata/mobile-secure-storage
```

See each package's own `README.md` for API tables, bridge methods, permissions, and platform notes.

## License

All packages are released under the MIT license.
