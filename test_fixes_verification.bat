@echo off
setlocal enabledelayedexpansion

echo ===================================
echo 智能社区服务平台 - 修复验证脚本
echo ===================================
echo.

echo 1. 测试物业费显示问题修复...
echo ---------------------------
call :testPropertyFees

echo.
echo 2. 测试天气模块数据格式修复...
echo ---------------------------
call :testWeather
echo.
echo 验证完成！
pause
goto :eof

:testPropertyFees
curl -s -X GET "http://localhost:8083/SmartCommunityServicePlatform/api/property-fees/unpaid?userId=1" > property_fees_result.json

if exist property_fees_result.json (
    echo 物业费API响应已保存到 property_fees_result.json
    
    findstr /c:"monthly" property_fees_result.json >nul
    if !errorlevel! equ 0 (
        echo ✅ 修复成功：物业费显示问题已解决，检测到monthly缴费周期
    ) else (
        echo ❌ 修复失败：物业费显示问题仍存在，未检测到缴费数据
    )
    
    findstr /c:"当前没有待缴物业费" property_fees_result.json >nul
    if !errorlevel! equ 0 (
        echo ❌ 修复失败：仍显示"当前没有待缴物业费"错误信息
    )
    
    del property_fees_result.json
) else (
    echo ❌ 调用物业费API失败
)
goto :eof

:testWeather
curl -s -X GET "http://localhost:8083/SmartCommunityServicePlatform/api/weather/current?city=Beijing" > weather_result.json

if exist weather_result.json (
    echo 天气API响应已保存到 weather_result.json
    
    findstr /c:"temperature":22 weather_result.json >nul
    if !errorlevel! equ 0 (
        echo ✅ 修复成功：天气温度数据格式正确，显示为数字22
    ) else (
        echo ❌ 修复失败：天气温度数据格式仍有问题
    )
    
    findstr /c:"status":"晴" weather_result.json >nul
    if !errorlevel! equ 0 (
        echo ✅ 修复成功：天气状态显示为"晴"
    ) else (
        echo ❌ 修复失败：天气状态未正确显示
    )
    
    findstr /c:"windDirection" weather_result.json >nul
    if !errorlevel! equ 0 (
        echo ✅ 修复成功：天气模块包含风向数据
    ) else (
        echo ❌ 修复失败：天气模块缺少风向数据
    )
    
    del weather_result.json
) else (
    echo ❌ 调用天气API失败
)
goto :eof