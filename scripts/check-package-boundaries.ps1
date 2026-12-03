$ErrorActionPreference = 'Stop'

$forbiddenImport = '^\s*import\s+(?:javax\.swing|java\.awt|java\.io|java\.nio\.file)(?:\.|;)'
$sourceRoots = @(
    'src/com/sumurai/model',
    'src/com/sumurai/engine'
)
$violations = Get-ChildItem -Path $sourceRoots -Recurse -Filter '*.java' |
    Select-String -Pattern $forbiddenImport

if ($violations) {
    foreach ($violation in $violations) {
        [Console]::Error.WriteLine(
            "$($violation.Path):$($violation.LineNumber): forbidden package dependency: $($violation.Line.Trim())")
    }
    exit 1
}

Write-Output 'Package-boundary check passed.'
