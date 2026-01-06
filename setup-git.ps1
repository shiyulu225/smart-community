# Git多人协作配置脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Git多人协作配置脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 初始化Git仓库
Write-Host "[1/6] 初始化Git仓库..." -ForegroundColor Yellow
git init
if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ Git仓库初始化成功" -ForegroundColor Green
} else {
    Write-Host "  ✗ Git仓库初始化失败" -ForegroundColor Red
    exit 1
}
Write-Host ""

# 2. 检查.gitignore文件
Write-Host "[2/6] 检查.gitignore文件..." -ForegroundColor Yellow
if (Test-Path ".gitignore") {
    Write-Host "  ✓ .gitignore文件已存在" -ForegroundColor Green
} else {
    Write-Host "  ✗ .gitignore文件不存在" -ForegroundColor Red
}
Write-Host ""

# 3. 配置Git用户信息
Write-Host "[3/6] 配置Git用户信息..." -ForegroundColor Yellow
Write-Host "  请输入您的Git用户信息：" -ForegroundColor Cyan
$name = Read-Host "  用户名"
$email = Read-Host "  邮箱"

git config user.name $name
git config user.email $email
Write-Host "  ✓ Git用户信息配置成功" -ForegroundColor Green
Write-Host ""

# 4. 添加文件到暂存区
Write-Host "[4/6] 添加文件到暂存区..." -ForegroundColor Yellow
git add .
$filesAdded = git status --short | Measure-Object | Select-Object -ExpandProperty Count
Write-Host "  ✓ 已添加 $filesAdded 个文件到暂存区" -ForegroundColor Green
Write-Host ""

# 5. 提交代码
Write-Host "[5/6] 提交代码到本地仓库..." -ForegroundColor Yellow
$commitMessage = Read-Host "  请输入提交信息（默认：Initial commit）"
if ([string]::IsNullOrEmpty($commitMessage)) {
    $commitMessage = "Initial commit: Smart Community Service Platform"
}
git commit -m $commitMessage
if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ 代码提交成功" -ForegroundColor Green
} else {
    Write-Host "  ✗ 代码提交失败" -ForegroundColor Red
    exit 1
}
Write-Host ""

# 6. 配置远程仓库
Write-Host "[6/6] 配置远程仓库..." -ForegroundColor Yellow
Write-Host "  请选择远程仓库类型：" -ForegroundColor Cyan
Write-Host "  1. GitHub" -ForegroundColor White
Write-Host "  2. GitLab" -ForegroundColor White
Write-Host "  3. 其他" -ForegroundColor White
$choice = Read-Host "  请选择 (1/2/3)"

$remoteUrl = ""
switch ($choice) {
    "1" {
        $username = Read-Host "  请输入GitHub用户名"
        $remoteUrl = "https://github.com/$username/SmartCommunityServicePlatform.git"
    }
    "2" {
        $gitlabUrl = Read-Host "  请输入GitLab服务器地址"
        $username = Read-Host "  请输入GitLab用户名"
        $remoteUrl = "$gitlabUrl/$username/SmartCommunityServicePlatform.git"
    }
    "3" {
        $remoteUrl = Read-Host "  请输入远程仓库URL"
    }
    default {
        Write-Host "  ✗ 无效的选择" -ForegroundColor Red
        exit 1
    }
}

git remote add origin $remoteUrl
Write-Host "  ✓ 远程仓库配置成功" -ForegroundColor Green
Write-Host ""

# 显示配置信息
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  配置完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "远程仓库URL: $remoteUrl" -ForegroundColor White
Write-Host ""
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "1. 在GitHub/GitLab上创建新仓库" -ForegroundColor White
Write-Host "2. 执行以下命令推送代码：" -ForegroundColor White
Write-Host "   git push -u origin master" -ForegroundColor Cyan
Write-Host ""
Write-Host "团队协作指南：" -ForegroundColor Yellow
Write-Host "1. 团队成员执行：git clone $remoteUrl" -ForegroundColor White
Write-Host "2. 创建功能分支：git checkout -b feature/your-feature" -ForegroundColor White
Write-Host "3. 开发完成后推送：git push -u origin feature/your-feature" -ForegroundColor White
Write-Host "4. 在GitHub/GitLab上创建Pull Request/Merge Request" -ForegroundColor White
Write-Host ""
