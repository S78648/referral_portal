
$ErrorActionPreference = "Stop"

# Project paths
$projectRoot = Get-Location
$migrationDir = Join-Path $projectRoot "src\main\resources\db\migration"

if (-not (Test-Path $migrationDir)) {
    throw "Migration directory not found: $migrationDir"
}

# Find migration files
$files = Get-ChildItem -Path $migrationDir -Filter "*.sql" -File -Recurse |
    Sort-Object FullName

if ($files.Count -eq 0) {
    throw "No SQL migration files found."
}

Write-Host "`nFound $($files.Count) SQL files." -ForegroundColor Cyan

# Create a backup before any future conversion
$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$backupDir = Join-Path $projectRoot "migration-backup-$timestamp"

New-Item -ItemType Directory -Path $backupDir | Out-Null
Copy-Item -Path (Join-Path $migrationDir "*") `
    -Destination $backupDir -Recurse -Force

Write-Host "Backup created: $backupDir" -ForegroundColor Green

# SQL Server patterns worth checking
$rules = [ordered]@{
    "IDENTITY(seed,increment)" = '\bIDENTITY\s*\(\s*\d+\s*,\s*\d+\s*\)'
    "DATETIME types"           = '\b(?:DATETIME2?|SMALLDATETIME|DATETIMEOFFSET)\b'
    "BIT type"                 = '\bBIT\b'
    "NVARCHAR/NCHAR"           = '\b(?:NVARCHAR|NCHAR)\b'
    "GETDATE function"         = '\bGETDATE\s*\('
    "ISNULL function"          = '\bISNULL\s*\('
    "GO batch separator"       = '^\s*GO\s*;?\s*$'
    "Bracket identifiers"      = '\[[^\]]+\]'
    "TOP clause"               = '\bTOP\s*\(?\s*\d+'
    "NOLOCK hint"              = '\bNOLOCK\b'
    "Clustered index keywords" = '\b(?:NONCLUSTERED|CLUSTERED)\b'
    "UNIQUEIDENTIFIER type"     = '\bUNIQUEIDENTIFIER\b'
    "IDENTITY keyword"          = '\bIDENTITY\b'
    "MONEY type"                = '\bMONEY\b'
    "Inline foreign key syntax" = '\bFOREIGN\s+KEY\s+REFERENCES\b'
    "dbo schema references"     = '\[?dbo\]?\s*\.'
}

# Scan each file and collect matching lines
$results = foreach ($file in $files) {
    foreach ($rule in $rules.GetEnumerator()) {
        Select-String -Path $file.FullName -Pattern $rule.Value |
            ForEach-Object {
                [PSCustomObject]@{
                    File    = $file.Name
                    Line    = $_.LineNumber
                    Pattern = $rule.Key
                    SQL     = $_.Line.Trim()
                }
            }
    }
}

# Save a report; do not modify any SQL files
$reportPath = Join-Path $projectRoot "migration-audit.csv"

if ($results) {
    $results |
        Export-Csv -Path $reportPath -NoTypeInformation -Encoding UTF8

    Write-Host "`nPotential SQL Server syntax found:" `
        -ForegroundColor Yellow

    $results |
        Format-Table File, Line, Pattern, SQL -Wrap -AutoSize
}
else {
    Write-Host "`nNo listed patterns found." -ForegroundColor Green
}

Write-Host "`nAudit report: $reportPath" -ForegroundColor Cyan
Write-Host "Audit completed. No migration files were modified."
