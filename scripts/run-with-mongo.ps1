param(
    [string]$Password,
    [string]$User = "roamettler_db_user",
    [string]$Host = "armonia.a2aqnvb.mongodb.net",
    [string]$AppName = "Armonia"
)

if (-not $Password) {
    $Password = Read-Host "Introduce la contraseña del usuario de la BD (se mostrará en pantalla)"
}

$escapedPassword = [System.Uri]::EscapeDataString($Password)
$uri = "mongodb+srv://$User:$escapedPassword@$Host/?appName=$AppName"
Write-Host "Usando URI: $uri"

$env:MONGODB_URI = $uri

# Ejecuta la aplicación con la variable de entorno establecida
Write-Host "Iniciando la aplicación con MONGODB_URI..."
.\\gradlew.bat bootRun
