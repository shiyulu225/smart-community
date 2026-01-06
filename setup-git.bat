@echo off
chcp 65001 >nul
title Git配置向导
color 0A

echo ========================================
echo    Git多人协作配置向导
echo ========================================
echo.

REM 检查Git是否安装
git --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到Git，请先安装Git
    echo 下载地址: https://git-scm.com/downloads
    pause
    exit /b 1
)

echo [1/5] 初始化Git仓库...
git init
if %errorlevel% equ 0 (
    echo [成功] Git仓库初始化完成
) else (
    echo [错误] Git仓库初始化失败
    pause
    exit /b 1
)
echo.

echo [2/5] 配置Git用户信息...
set /p name="请输入您的Git用户名: "
set /p email="请输入您的Git邮箱: "
git config user.name "%name%"
git config user.email "%email%"
echo [成功] Git用户信息配置完成
echo.

echo [3/5] 添加文件到Git暂存区...
git add .
echo [成功] 文件已添加到暂存区
echo.

echo [4/5] 提交代码到本地仓库...
set /p commit_msg="请输入提交信息（直接回车使用默认）: "
if "%commit_msg%"=="" set commit_msg=Initial commit: Smart Community Service Platform
git commit -m "%commit_msg%"
if %errorlevel% equ 0 (
    echo [成功] 代码提交完成
) else (
    echo [错误] 代码提交失败
    pause
    exit /b 1
)
echo.

echo [5/5] 配置远程仓库...
echo.
echo 请选择远程仓库类型:
echo   1. GitHub
echo   2. GitLab
echo   3. 自定义URL
echo.
set /p choice="请选择 (1/2/3): "

if "%choice%"=="1" (
    set /p username="请输入GitHub用户名: "
    set remote_url=https://github.com/%username%/SmartCommunityServicePlatform.git
    echo.
    echo 您的仓库URL将是: %remote_url%
) else if "%choice%"=="2" (
    set /p gitlab_url="请输入GitLab服务器地址 (如: https://gitlab.com): "
    set /p username="请输入GitLab用户名: "
    set remote_url=%gitlab_url%/%username%/SmartCommunityServicePlatform.git
    echo.
    echo 您的仓库URL将是: %remote_url%
) else if "%choice%"=="3" (
    set /p remote_url="请输入完整的远程仓库URL: "
) else (
    echo [错误] 无效的选择
    pause
    exit /b 1
)

git remote add origin %remote_url%
if %errorlevel% equ 0 (
    echo [成功] 远程仓库配置完成
) else (
    echo [错误] 远程仓库配置失败
    pause
    exit /b 1
)
echo.

echo ========================================
echo    配置完成！
echo ========================================
echo.
echo 远程仓库URL: %remote_url%
echo.
echo 下一步操作:
echo   1. 在GitHub/GitLab上创建新仓库
echo   2. 执行命令: git push -u origin master
echo.
echo 提示: 如果使用GitHub，建议使用Personal Access Token代替密码
echo       获取地址: https://github.com/settings/tokens
echo.
pause
