Add-Type -AssemblyName System.Drawing
$logoPath = "app/src/main/res/drawable/logo.png"
if (Test-Path $logoPath) {
    $img = [System.Drawing.Bitmap]::FromFile($logoPath)
    $bmp = New-Object System.Drawing.Bitmap($img.Width, $img.Height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.DrawImage($img, 0, 0, $img.Width, $img.Height)
    $g.Dispose()
    $img.Dispose()

    for ($x = 0; $x -lt $bmp.Width; $x++) {
        for ($y = 0; $y -lt $bmp.Height; $y++) {
            $col = $bmp.GetPixel($x, $y)
            if ($col.R -gt 235 -and $col.G -gt 235 -and $col.B -gt 235) {
                $bmp.SetPixel($x, $y, [System.Drawing.Color]::Transparent)
            }
        }
    }

    # Save transparent logo for welcome screen
    $transPath = "app/src/main/res/drawable/logo_transparent.png"
    $bmp.Save($transPath, [System.Drawing.Imaging.ImageFormat]::Png)

    $densities = @(
        @{ Name = "mipmap-mdpi"; Size = 48 },
        @{ Name = "mipmap-hdpi"; Size = 72 },
        @{ Name = "mipmap-xhdpi"; Size = 96 },
        @{ Name = "mipmap-xxhdpi"; Size = 144 },
        @{ Name = "mipmap-xxxhdpi"; Size = 192 }
    )

    foreach ($d in $densities) {
        $size = $d.Size
        $targetBmp = New-Object System.Drawing.Bitmap($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
        $tg = [System.Drawing.Graphics]::FromImage($targetBmp)
        $tg.Clear([System.Drawing.Color]::FromArgb(29, 185, 84))

        $pad = [int]($size * 0.10)
        $destSize = $size - ($pad * 2)
        $tg.DrawImage($bmp, $pad, $pad, $destSize, $destSize)

        $path = "app/src/main/res/$($d.Name)"
        if (!(Test-Path $path)) { New-Item -ItemType Directory -Path $path | Out-Null }
        $targetBmp.Save("$path/ic_launcher.png", [System.Drawing.Imaging.ImageFormat]::Png)
        $targetBmp.Save("$path/ic_launcher_round.png", [System.Drawing.Imaging.ImageFormat]::Png)

        $tg.Dispose()
        $targetBmp.Dispose()
    }

    $bmp.Dispose()
    Write-Host "Transparent logo and icons generated successfully!"
} else {
    Write-Error "Logo not found at $logoPath"
}
