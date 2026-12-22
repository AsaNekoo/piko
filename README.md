<div align="center">

<img src="https://socialify.git.ci/crimera/piko/image?forks=1&language=1&name=1&owner=1&pattern=Circuit%20Board&stargazers=1&theme=Auto" alt="piko" width="640" height="320" />

<h1>
    Morphe patches focused on Twitter/X & Instagram<br>
    <a href="https://t.me/pikopatches">
        <img src="https://img.shields.io/badge/Telegram-2CA5E0?style=for-the-badge&logo=telegram&logoColor=white" alt="Telegram"/>
    </a>
    <a href="https://crowdin.com/project/piko">
        <img src="https://img.shields.io/badge/Crowdin-1B263B?style=for-the-badge&logo=crowdin&logoColor=white" alt="Crowdin"/>
    </a>
</h1>

</div>

## 🕹️ Usage

Starting with patches v3.0.0, Piko patches use [Morphe](https://morphe.software).

### Morphe Manager

Tap the button to add Piko as a patch source in Morphe Manager:

<a href="https://morphe.software/add-source?github=crimera/piko">
  <img src="docs/images/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Then patch Twitter/X or Instagram:
1. Tap X or Instagram app icon in Morphe
2. Download original APKM file from ApkMirror. Do _not_ unspilt or modify the file, Morphe patches APKM directly
3. Wait for patching to complete, install

### Morphe CLI

```sh
java -jar cli.jar patch --patches piko.mpp input.apkm
```

### X-Shim

Starting `12.5.0-release.0` **you need not** apply X-Shim along with Piko patches. X login and XChat will work fine without X-Shim patches.

<details>

<summary>Open old information</summary>

<del>

To patch with Twitter/X version 11.88 to 12.4, you must include patches from another repo/project called [X-Shim](https://gitlab.com/inotia00/x-shim) developed by [@inotia00](https://github.com/inotia00)

[➕ Add X-Shim to Morphe](https://morphe.software/add-source?gitlab=inotia00/x-shim)

⚠️Important steps⚠️
* Enable `expert mode` in Morphe Manager.
* You must select all patches from the X Shim bundle and recommended/preferred patches from Piko. **DO NOT INCLUDE** patches from any other bundles.
* Select "Proceed anyway" at the prompt warning of using multiple bundles.

⚠️Additional Context⚠️

* An active internet connection is required during patching.
* XChat decryption and XChat video calls work. 
* The X Shim patch only adds a compatibility shim layer and pairip is not removed.

> For an up-to-date patching guide, [follow this Reddit guide](https://www.reddit.com/r/MorpheApp/comments/1r4xt24/x_twitter_can_now_be_patched_with_piko_patches/).

</del>

</details>

## ⚙️ Patch Details

<!-- PATCHES_START -->
> **[v4.0.0](https://github.com/AsaNekoo/piko/releases/tag/v4.0.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;1 patches total
<details open>
<summary>📦 NewX&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 12.45.1-prod.01 | 12.46.1-prod.01 | 12.47.0-prod.01 | 12.48.1-prod.01 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [NewX: Handle custom twitter links](#newx-handle-custom-twitter-links) | Adds support for opening custom twitter links such as vxtwitter, fxtwitter, and fixupx within the app. These will have to be manually enabled under the "Open by default" section in the app info! | • Custom sharing domains<br>• Include unofficial vxtwitter/fxtwitter instance links |

</details>

<!-- PATCHES_END -->

## 🛠️ Building

To build Piko Patches, follow the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation).

## Contributing

Thank you for considering contributing to Piko Patches.

- If you plan to add a new feature, it is recommended to open a [discussion](https://github.com/crimera/piko/discussions)
to discuss the feature with the maintainers of Piko beforehand. This will help you determine whether
your feature is acceptable and whether it is worth your time to implement it.
- Development happens on the `dev` branch. Create your branch from `dev`. Submit a pull request to `dev`.
- Our team will review your pull request and provide feedback. Once your pull request is approved,
it will be merged into the `dev` branch and will be included in the next release of patches.
- You can contribute translations at [Crowdin](https://crowdin.com/project/piko).

## License

[![GNU GPLv3 Image](https://www.gnu.org/graphics/gplv3-127x51.png)](http://www.gnu.org/licenses/gpl-3.0.en.html)

These patches are fully FOSS redistributable and modifiable under the [GNU General Public License v3](https://www.gnu.org/licenses/gpl.html) or later.
