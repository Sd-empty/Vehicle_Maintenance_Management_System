# 修复Java文件UTF-8编码问题
Write-Host "开始修复UTF-8编码问题..." -ForegroundColor Green

# 获取所有Java文件
$javaFiles = Get-ChildItem -Path "src" -Filter "*.java" -Recurse

foreach ($file in $javaFiles) {
    try {
        Write-Host "处理文件: $($file.FullName)" -ForegroundColor Yellow
        
        # 读取文件内容（尝试不同编码）
        $content = $null
        try {
            # 先尝试UTF-8
            $content = Get-Content -Path $file.FullName -Encoding UTF8 -Raw
        } catch {
            try {
                # 如果UTF-8失败，尝试默认编码
                $content = Get-Content -Path $file.FullName -Raw
            } catch {
                Write-Host "无法读取文件: $($file.FullName)" -ForegroundColor Red
                continue
            }
        }
        
        if ($content) {
            # 以UTF-8编码重新保存文件
            $content | Out-File -FilePath $file.FullName -Encoding UTF8 -NoNewline
            Write-Host "修复完成: $($file.FullName)" -ForegroundColor Green
        }
    } catch {
        Write-Host "处理文件时出错: $($file.FullName) - $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "UTF-8编码修复完成!" -ForegroundColor Green 