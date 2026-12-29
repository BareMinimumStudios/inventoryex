# Run from PowerShell on Windows with Node.js and npm installed.
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
Push-Location (Resolve-Path "$PSScriptRoot/../..")
try {
    $work = 'build/branding'
    New-Item -ItemType Directory -Force $work | Out-Null
    if (!(Test-Path "$work/node_modules/sharp")) {
        npm.cmd install --prefix $work --no-audit --no-fund sharp
        if ($LASTEXITCODE) { throw 'WebP encoder installation failed.' }
    }
    $black = [Drawing.SolidBrush]::new([Drawing.Color]::FromArgb(22,22,22))
    $white = [Drawing.SolidBrush]::new([Drawing.Color]::FromArgb(251,250,247))
    function Draw-PixelBox($g,$color,$x,$y,$size,$step) {
        $g.FillRectangle($color,($x+$step),$y,($size-2*$step),$size)
        $g.FillRectangle($color,$x,($y+$step),$size,($size-2*$step))
    }
    function Draw-Inventory($g) {
        $g.SmoothingMode = 'None'
        # The standalone icon crops this design grid independently of the banner.
        # Keep all nine slots. The badge straddles the frame, outside the grid.
        Draw-PixelBox $g $black 16 36 204 12
        Draw-PixelBox $g $white 28 48 180 6
        foreach ($x in 40,94,148) {
            foreach ($y in 60,114,168) {
                Draw-PixelBox $g $black $x $y 48 6
            }
        }
        $g.SmoothingMode = 'AntiAlias'
        $g.SetClip([Drawing.Rectangle]::new(34,48,174,168))
        $g.FillEllipse($white,154,10,92,92)
        $g.ResetClip()
        $g.FillEllipse($black,160,16,80,80)
        $g.SmoothingMode = 'None'
        $lens = @(
            '00111110000',
            '01111111000',
            '11000001100',
            '11000001100',
            '11000001100',
            '11000001100',
            '11000001100',
            '01111111000',
            '00111111100',
            '00000000110',
            '00000000011'
        )
        for ($row=0; $row -lt $lens.Count; $row++) {
            for ($col=0; $col -lt 11; $col++) {
                if ($lens[$row][$col] -eq '1') {
                    $g.FillRectangle($white,(173+5*$col),(29+5*$row),5,5)
                }
            }
        }
    }
    foreach ($mode in 'icon','banner') {
        $isBanner = $mode -eq 'banner'
        $width,$height = if ($isBanner) { 1280,400 } else { 256,256 }
        $factor = if ($isBanner) { 3 } else { 4 }
        $bitmap = [Drawing.Bitmap]::new(($width*$factor),($height*$factor))
        $g = [Drawing.Graphics]::FromImage($bitmap)
        $g.SmoothingMode = 'AntiAlias'
        if ($isBanner) {
            $g.ScaleTransform(3,3)
            $text = [Drawing.Drawing2D.GraphicsPath]::new()
            $font = [Drawing.FontFamily]::new('Arial Black')
            $text.AddString('InventoryEx',$font,0,134,[Drawing.PointF]::Empty,[Drawing.StringFormat]::GenericTypographic)
            $bounds = $text.GetBounds()
            $scale = 830 / $bounds.Width
            $g.TranslateTransform((392-$bounds.Left*$scale),(200-($bounds.Top+$bounds.Height/2)*$scale))
            $g.ScaleTransform($scale,$scale)
            $outline = [Drawing.Pen]::new($black,(23/$scale))
            $outline.LineJoin = 'Round'
            $g.DrawPath($outline,$text)
            $g.FillPath($white,$text)
            $outline.Dispose()
            $text.Dispose()
            $font.Dispose()
            $g.ResetTransform()
            $g.ScaleTransform(3,3)
            $g.TranslateTransform(41,46)
            $g.ScaleTransform(1.2,1.2)
        } else {
            # Fit the 224 px design into the approved 249 x 247 listing bounds.
            $sx = $factor * 249 / 224
            $sy = $factor * 247 / 224
            $g.TranslateTransform((6*$factor - 16*$sx),($factor - 16*$sy))
            $g.ScaleTransform($sx,$sy)
        }
        Draw-Inventory $g
        $bitmap.Save("$work/$mode.png",[Drawing.Imaging.ImageFormat]::Png)
        $g.Dispose()
        $bitmap.Dispose()
    }
    $black.Dispose()
    $white.Dispose()
    node -e "
        const sharp = require('./build/branding/node_modules/sharp');
        for (const [name,width] of [['banner',1280],['icon',256]]) {
            const image = sharp('build/branding/'+name+'.png').resize(width);
            image.clone().webp({lossless:true,effort:6}).toFile('docs/assets/inventory-ex-'+name+'.webp');
            if (name === 'icon') image.png({compressionLevel:9}).toFile('src/main/resources/assets/invex/icon.png');
        }"
    if ($LASTEXITCODE) { throw 'Image export failed.' }
    Remove-Item -LiteralPath "$work/icon.png", "$work/banner.png"
} finally {
    Pop-Location
}
