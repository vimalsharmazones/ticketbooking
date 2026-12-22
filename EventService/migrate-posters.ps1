# Run once with EventService stopped and a database backup available.
# Uses psql and standard PostgreSQL connection settings.
param([string]$Database = 'event_service_db', [string]$User = 'postgres')
$ErrorActionPreference = 'Stop'
$directory = Join-Path $PSScriptRoot 'assets/posters'
[void][IO.Directory]::CreateDirectory($directory)

$query = @"
SELECT id, content_type, replace(encode(data, 'base64'), chr(10), '')
FROM event_poster WHERE data IS NOT NULL
"@
psql -X -A -t -U $User -d $Database -v ON_ERROR_STOP=1 -c $query | ForEach-Object {
    $id, $type, $encoded = $_ -split '\|', 3
    $extension = switch ($type) {
        'image/png' { '.png' }
        'image/jpeg' { '.jpg' }
        default { throw "Unsupported poster type $type" }
    }
    $path = Join-Path $directory (([guid]$id).ToString() + $extension)
    if (Test-Path -LiteralPath $path) {
        if ([Convert]::ToBase64String([IO.File]::ReadAllBytes($path)) -cne $encoded) {
            throw "Existing poster differs at $path"
        }
    } else {
        [IO.File]::WriteAllBytes($path, [Convert]::FromBase64String($encoded))
    }
}
if ($LASTEXITCODE -ne 0) { throw 'Poster export failed' }

# Keep the old data as a backup. New uploads leave it NULL.
$migration = @"
BEGIN;
ALTER TABLE event_poster ADD COLUMN IF NOT EXISTS url varchar(255);
UPDATE event_poster SET url = '/api/v1/event/posters/' || id WHERE url IS NULL;
ALTER TABLE event_poster ALTER COLUMN url SET NOT NULL, ALTER COLUMN data DROP NOT NULL;
COMMIT;
"@
psql -X -U $User -d $Database -v ON_ERROR_STOP=1 -c $migration
if ($LASTEXITCODE -ne 0) { throw 'Poster schema migration failed' }
