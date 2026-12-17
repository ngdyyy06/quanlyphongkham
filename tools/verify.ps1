param([string]$JdkHome = 'D:\Program Files\Apache NetBeans\jdk')

$ErrorActionPreference = 'Stop'
$projectDirectory = Split-Path $PSScriptRoot -Parent
$previousJavaHome = $env:JAVA_HOME
$antExecutable = 'D:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat'
$javaExecutable = Join-Path $JdkHome 'bin\java.exe'
if (!(Test-Path -LiteralPath $javaExecutable)) { throw 'Không tìm thấy Java. Truyền -JdkHome đúng thư mục JDK.' }
if (!(Test-Path -LiteralPath $antExecutable)) { throw 'Hãy cấu hình đường dẫn Ant trong tools/verify.ps1 cho máy này.' }

Push-Location $projectDirectory
try {
    $env:JAVA_HOME = $JdkHome
    & $antExecutable -q jar compile-test
    if ($LASTEXITCODE -ne 0) { throw 'Build thất bại.' }
    $testClasspath = 'build\classes;build\test\classes;lib\mysql-connector-j-26.10.0.jar;lib\pdfbox-app-3.0.8.jar'
    $testClasses = @(
        'quanly_phongkham.auth.AuthIntegrationTest',
        'quanly_phongkham.WorkflowIntegrationTest',
        'quanly_phongkham.auth.AuthenticatedRegressionTest',
        'quanly_phongkham.FormMetadataTest'
    )
    foreach ($testClass in $testClasses) {
        Write-Output "RUN $testClass"
        & $javaExecutable --class-path $testClasspath $testClass
        if ($LASTEXITCODE -ne 0) { throw "Kiểm thử thất bại: $testClass" }
    }
    Write-Output 'PASS: Build và tất cả bộ kiểm thử hoàn tất.'
} finally {
    $env:JAVA_HOME = $previousJavaHome
    Pop-Location
}
