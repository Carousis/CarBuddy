param(
    [string]$KeystorePath = (Join-Path $HOME 'Documents\CarBuddySigning\carbuddy.p12'),
    [string]$Keytool = 'C:\Development\Java\jdk-17.0.7\bin\keytool.exe'
)

$ErrorActionPreference = 'Stop'

if (-not (Test-Path -LiteralPath $Keytool)) {
    $Keytool = (Get-Command keytool -ErrorAction Stop).Source
}

if (-not (Test-Path -LiteralPath $KeystorePath)) {
    New-Item -ItemType Directory -Path (Split-Path -Parent $KeystorePath) -Force | Out-Null
    # keytool asks for the password in the terminal, without printing it.
    & $Keytool -genkeypair -keystore $KeystorePath -storetype PKCS12 -alias carbuddy -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=CarBuddy'
    if ($LASTEXITCODE -ne 0) {
        throw 'Keystore creation failed.'
    }
} else {
    Write-Host 'Existing keystore found; it will NOT be overwritten.'
    & $Keytool -list -keystore $KeystorePath -storetype PKCS12 -alias carbuddy
    if ($LASTEXITCODE -ne 0) {
        throw 'Could not verify the existing keystore.'
    }
}

[Convert]::ToBase64String([IO.File]::ReadAllBytes($KeystorePath)) | Set-Clipboard
Write-Host 'The encrypted keystore in Base64 format is now on your clipboard.'
Write-Host 'Create CARBUDDY_KEYSTORE_BASE64 in GitHub Actions repository secrets and paste it.'
Write-Host 'Create CARBUDDY_KEYSTORE_PASSWORD with the password you entered.'
Write-Host 'Clear your clipboard afterwards: Set-Clipboard -Value ""'
Write-Host "Keep a secure backup of the keystore at $KeystorePath and save its password separately."
