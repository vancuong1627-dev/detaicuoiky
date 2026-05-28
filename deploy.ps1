$TomcatRoot = "d:\java2\detaicuoiky\apache-tomcat-9.0.118"
$WebappRoot = "$TomcatRoot\webapps\ROOT"

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "    SPORT COURT WEBAPP DEPLOYMENT SCRIPT  " -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

# 1. Clean and recreate directories
Write-Host "[1/4] Cleaning target directories in Tomcat..." -ForegroundColor Yellow
if (Test-Path "$WebappRoot\WEB-INF") {
    Remove-Item -Path "$WebappRoot\WEB-INF" -Recurse -Force -ErrorAction SilentlyContinue
}
if (Test-Path "$WebappRoot\css") {
    Remove-Item -Path "$WebappRoot\css" -Recurse -Force -ErrorAction SilentlyContinue
}

# Remove default Tomcat ROOT welcome files so they don't conflict
$WelcomeFiles = @("index.html", "index.jsp", "tomcat.css", "tomcat.svg", "bg-button.png", "bg-middle.png", "bg-upper.png", "bg-nav.png", "favicon.ico")
foreach ($file in $WelcomeFiles) {
    if (Test-Path "$WebappRoot\$file") {
        Remove-Item -Path "$WebappRoot\$file" -Force -ErrorAction SilentlyContinue
    }
}

# Recreate folders
New-Item -ItemType Directory -Force -Path "$WebappRoot\WEB-INF\classes" | Out-Null
New-Item -ItemType Directory -Force -Path "$WebappRoot\WEB-INF\lib" | Out-Null
New-Item -ItemType Directory -Force -Path "$WebappRoot\css" | Out-Null

# 2. Copy static files & JSPs
Write-Host "[2/4] Copying JSP, CSS, and web.xml..." -ForegroundColor Yellow
Copy-Item -Path "src\webapp\WEB-INF\web.xml" -Destination "$WebappRoot\WEB-INF\" -Force
Copy-Item -Path "src\webapp\css\style.css" -Destination "$WebappRoot\css\" -Force
Copy-Item -Path "src\webapp\*.jsp" -Destination "$WebappRoot\" -Force

# 3. Copy database driver
Write-Host "[3/4] Copying MySQL connector..." -ForegroundColor Yellow
Copy-Item -Path "lib\mysql-connector-j-8.0.33.jar" -Destination "$WebappRoot\WEB-INF\lib\" -Force

# 4. Compile Java source files
Write-Host "[4/4] Compiling Java classes..." -ForegroundColor Yellow

$Classpath = @(
    "lib\mysql-connector-j-8.0.33.jar",
    "$TomcatRoot\lib\servlet-api.jar",
    "$TomcatRoot\lib\jsp-api.jar"
) -join ";"

# Find all Java files recursively
$JavaFiles = Get-ChildItem -Path "src" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }

if ($JavaFiles.Count -eq 0) {
    Write-Host "Error: No Java files found in src/ !" -ForegroundColor Red
    Exit 1
}

Write-Host "Found $($JavaFiles.Count) Java files to compile."

# Write file list to sources.txt for javac to avoid command length limits on Windows
$SourcesFile = "sources.txt"
$JavaFiles | Out-File -FilePath $SourcesFile -Encoding ascii
javac -encoding UTF-8 -d "$WebappRoot\WEB-INF\classes" -cp "$Classpath" "@sources.txt"
$CompileResult = $?
Remove-Item -Path $SourcesFile -Force -ErrorAction SilentlyContinue

if ($CompileResult) {
    Write-Host "==========================================" -ForegroundColor Green
    Write-Host "  DEPLOYMENT & COMPILATION SUCCESSFUL!    " -ForegroundColor Green
    Write-Host "==========================================" -ForegroundColor Green
    Write-Host "Bạn có thể khởi động Tomcat bằng lệnh:" -ForegroundColor Cyan
    Write-Host "  .\apache-tomcat-9.0.118\bin\startup.bat" -ForegroundColor Yellow
    Write-Host "Sau đó truy cập trình duyệt:" -ForegroundColor Cyan
    Write-Host "  http://localhost:8082/" -ForegroundColor Yellow
    Write-Host "==========================================" -ForegroundColor Green
} else {
    Write-Host "==========================================" -ForegroundColor Red
    Write-Host "  COMPILATION FAILED! Xem lỗi ở trên.     " -ForegroundColor Red
    Write-Host "==========================================" -ForegroundColor Red
    Exit 1
}
