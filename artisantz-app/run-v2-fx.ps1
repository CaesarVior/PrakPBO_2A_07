New-Item -ItemType Directory -Force -Path "out" | Out-Null
$sources = Get-ChildItem -Path "src" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
javac --module-path "lib" --add-modules javafx.controls,javafx.graphics,javafx.base -cp "lib\postgresql-42.7.4.jar" -d "out" $sources
if ($LASTEXITCODE -eq 0) {
    java --module-path "lib" --add-modules javafx.controls,javafx.graphics,javafx.base -cp "out;lib\postgresql-42.7.4.jar" com.artisantz.v2.fx.FxTableV2App
}
