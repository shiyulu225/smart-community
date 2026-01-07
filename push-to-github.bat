@echo off
chcp 65001 >nul
title 提交修改到Git
color 0A

echo ========================================
echo    提交修改到Git
echo ========================================
echo.

echo [1/4] 检查Git状态...
git status
echo.

echo [2/4] 添加修改的文件...
git add .
echo [成功] 文件已添加到暂存区
echo.

echo [3/4] 提交修改...
git commit -m "docs: 更新项目维护者信息和联系方式"
if %errorlevel% equ 0 (
    echo [成功] 代码提交完成
) else (
    echo [错误] 代码提交失败
    pause
    exit /b 1
)
echo.

echo [4/4] 推送到GitHub...
git push origin master
if %errorlevel% equ 0 (
    echo [成功] 代码已推送到GitHub
) else (
    echo [错误] 推送失败
    echo.
    echo 可能的原因：
    echo   1. 远程仓库未创建
    echo   2. 用户名或密码错误
    echo   3. 网络连接问题
    echo.
    echo 解决方法：
    echo   1. 在GitHub上创建仓库：https://github.com/new
    echo   2. 检查用户名和密码/Token是否正确
    echo   3. 重新运行此脚本
    pause
    exit /b 1
)
echo.

echo ========================================
echo    完成！
echo ========================================
echo.
echo 您现在可以在GitHub上看到修改后的信息了：
echo https://github.com/your-username/SmartCommunityServicePlatform
echo.
pause
