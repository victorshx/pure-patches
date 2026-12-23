# Unofficial Pure Patches

Patches for the Pure dating app (`com.getpure.pure`), for use with Morphe.

<!-- PATCHES_START -->
| Patch | What it does |
|---|---|
| Disable analytics | Stops usage tracking, advertising attribution and crash reports |
| Hide promotions | Hides promotional feed cards, chat list banners, gift and call suggestions, and promotional pop-ups |
| Hide typing status | Stops telling your chat partner when you are typing or recording |
| Disable rating prompt | Stops the app from asking you to rate it |
| Disable update prompt | Hides the in-app prompt to install a newer version |
| Notification support | Restores push on a patched copy when you run a microG setup (off by default) |
| Unlock premium | Treats your account as fully subscribed in the app (off by default, experimental) |

Supported version: `3.39.583`
<!-- PATCHES_END -->

## Notifications and microG

A patched app is signed with your own key, not Pure's, so Google rejects its push
registration (the app sends a different certificate fingerprint than the one Pure
registered). The **Notification support** patch sends Pure's original fingerprint in
the Firebase request and adds the metadata a microG install reads, so push can work
again when you replace Google Play services with microG.

Verified: the patch removes the Firebase rejection errors that re-signing causes, and
the app registers for push without them. Not verified: end-to-end delivery on a real
microG device, which needs a microG install and a signed-in account.

On a stock device with healthy Google Play services and a signed-in Google account,
push may already work without this patch. It is off by default; enable it only for a
microG or de-Googled setup.

## Limits

- Uninstall the original app first. The patched app cannot be installed over it.
- Google sign-in may be refused, because the certificate differs from Pure's.
- The **Unlock premium** patch forces the app to treat your account as fully subscribed.
  It changes the app's own gating only; features Pure's servers re-check (returning
  who-liked-you data, server-side filters, storing or sending media) can still stay
  limited. It is off by default and unverified end to end.

## Build

```
./gradlew buildAndroid
```

The patch file is written to `patches/build/libs/patches-<version>.mpp`. Add it to Morphe Manager or Morphe Desktop as a local patch source.

## License

[GNU General Public License v3.0](LICENSE), with the additional terms in [NOTICE](NOTICE).
