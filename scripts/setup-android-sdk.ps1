# Prépare le SDK Android pour compiler DzLeague en ligne de commande (Windows PowerShell).
#
# À lancer VOUS-MÊME depuis la racine du projet :   .\scripts\setup-android-sdk.ps1
# L'étape « licences » est interactive : lisez et acceptez (ou non) les licences Google
# du SDK Android. Ce script ne les accepte jamais à votre place.
#
# Alternative la plus simple : ouvrir le dossier DzLeague dans Android Studio, qui installe
# le SDK et propose les licences automatiquement.

$ErrorActionPreference = 'Stop'

$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
$sdkManager = Join-Path $sdk 'cmdline-tools\latest\bin\sdkmanager.bat'

if (-not (Test-Path $sdkManager)) {
    Write-Host "sdkmanager introuvable : $sdkManager"
    Write-Host "Installez les 'Command-line tools' Android (developer.android.com/studio#command-tools)"
    Write-Host "dans $sdk\cmdline-tools\latest, ou installez Android Studio, puis relancez ce script."
    exit 1
}

Write-Host "SDK Android : $sdk"
Write-Host ""
Write-Host "1/3 Licences du SDK (lecture et acceptation par vous) :"
& $sdkManager "--sdk_root=$sdk" --licenses

Write-Host ""
Write-Host "2/3 Installation des paquets nécessaires (compileSdk 35) :"
& $sdkManager "--sdk_root=$sdk" "platforms;android-35" "build-tools;35.0.0" "platform-tools"

Write-Host ""
Write-Host "3/3 Écriture de local.properties (ignoré par Git) :"
$projectRoot = Split-Path -Parent $PSScriptRoot
$escaped = $sdk.Replace('\', '\\').Replace(':', '\:')
Set-Content -Path (Join-Path $projectRoot 'local.properties') -Value "sdk.dir=$escaped" -Encoding ascii
Write-Host "local.properties -> sdk.dir=$escaped"

Write-Host ""
Write-Host "Terminé. Compilation de l'APK de debug :"
Write-Host "    .\gradlew.bat assembleDebug"
Write-Host "APK produit : app\build\outputs\apk\debug\app-debug.apk"
