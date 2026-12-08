# Inverter Monitor

A small Android app that shows live data from my Motoma Axpert Ultra 11K inverter
(Voltronic MKS2-11000) by reading the same cloud the official **i.Solar** app uses.

## How it works

The inverter's Wi-Fi stick (Quectel FC41D) sends its data to Voltronic's i.Solar cloud
at `https://www.tumcapp.com/app`. The stick itself only serves a Wi-Fi settings page
on the home network, so the app reads from the cloud. That means it works from anywhere.

The API was worked out from the official i.Solar Android app (v2.50):

| What | Call |
|---|---|
| Log in | `POST /api/mobile/user/login` with `username`, `password` (MD5 hex) → `data.token`, `data.vrtKey` |
| My devices | `POST /api/mobile/deviceUser/getMyDevice` with `openPage=1&pageNum=1&pageSize=50&groupId=0` |
| Live data | `POST /api/mobile/realData/getRealByDeviceSn` with `deviceSn` |

Bodies are `application/x-www-form-urlencoded`. Every request carries `token` and `vrt`
headers; see `Signer.kt` for how `vrt` is computed. Server code `0` is success, `450`
means the login expired (the app logs in again automatically).

## Install on the phone

Every push to `main` builds an APK on GitHub Actions and attaches it to a new release.
Open the latest release on the phone, download `InverterMonitor-N.apk`, and install it
(allow installing from your browser when Android asks). New builds install over old ones.

## Privacy

Your i.Solar username, the MD5 of your password, and the session token are stored only
on the phone, encrypted with Android's keystore. The plain password is never saved.

The signing key in `signing/` exists only so updates install cleanly. Keep this repo private.
