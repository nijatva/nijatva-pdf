# nijatva-pdf

Generated from the template, then filled in: opens a PDF through the system picker and renders it with the platform's own PdfRenderer.

## The decision that shaped it
PdfRenderer is part of Android, so this app shows a document with no dependency at all, and
nothing leaves the device to do it.

## Policy
Checked against the suite policy before packaging: `--class utility`, **0 problems**.
Static checks: every `R.string` reference defined, braces balanced, manifest valid.

## Push
```powershell
$ErrorActionPreference = "Continue"
$zip = "$HOME\Downloads\nijatva-pdf.zip"
if (Test-Path "$HOME\Downloads\pdf") { Remove-Item "$HOME\Downloads\pdf" -Recurse -Force }
Expand-Archive $zip "$HOME\Downloads\pdf" -Force
if (-not (Test-Path "$HOME\npdf\.git")) { cd $HOME; git clone https://github.com/nijatva/nijatva-pdf.git npdf }
cd $HOME\npdf; git pull --rebase 2>&1 | Out-Null
Copy-Item "$HOME\Downloads\pdf\pdf\*" "$HOME\npdf\" -Recurse -Force
git status --short
git add -A; git commit -m "pdf: opens a PDF through the system picker and renders it with the platform's own PdfRenderer"; git push
Write-Host "pdf pushed" -ForegroundColor Green
```

## Not built, and why
See the notes at the end of the app's own README. The short version: each of these is a working
first version of one screen, not a finished app.
