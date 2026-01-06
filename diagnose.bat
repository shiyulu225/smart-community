@echo off
chcp 65001 >nul
title Git环境诊断
color 0B

echo ========================================
echo    Git环境诊断工具
echo ========================================
echo.

echo [诊断1] 检查当前目录...
cd /d D:\SmartCommunityServicePlatform
if %errorlevel% equ 0 (
    echo [成功] 当前目录: D:\SmartCommunityServicePlatform
) else (
    echo [错误] 无法切换到项目目录
    echo 请确认路径: D:\SmartCommunityServicePlatform
)
echo.

echo [诊断2] 检查setup-git.bat文件...
if exist setup-git.bat (
    echo [成功] setup-git.bat 文件存在
) else (
    echo [错误] setup-git.bat 文件不存在
)
echo.

echo [诊断3] 检查Git是否安装...
git --version >nul 2>&1
if %errorlevel% equ 0 (
    echo [成功] Git已安装
    for /f "tokens=*" %%i in ('git --version') do echo 版本: %%i
) else (
    echo [错误] Git未安装
    echo 请下载安装: https://git-scm.com/downloads
)
echo.

echo [诊断4] 检查Git配置...
git config user.name >nul 2>&1
if %errorlevel% equ 0 (
    echo [成功] Git用户名: 
    git config user.name
    echo [成功] Git邮箱: 
    git config user.email
) else (
    echo [提示] Git用户信息未配置
)
echo.

echo [诊断5] 检查.git目录...
if exist .git (
    echo [成功] Git仓库已初始化
) else (
    echo [提示] Git仓库未初始化
)
echo.

echo ========================================
echo    诊断完成
echo ========================================
echo.
echo 如果所有诊断都通过，请运行 setup-git.bat
echo.
pause
