@echo off
:: ============================================================
::  Script de compilação e execução — Jogo do Cofre Digital
:: ============================================================

echo.
echo ================================================
echo   Compilando Jogo do Cofre Digital (Java)
echo ================================================
echo.

:: Cria pasta de saída se não existir
if not exist "out" mkdir out

:: Compila todos os arquivos Java de uma vez
javac -d out src\Pedido.java src\Resposta.java src\Cofre.java src\ThreadCliente.java src\Servidor.java src\Cliente.java

if %errorlevel% neq 0 (
    echo.
    echo [ERRO] Falha na compilacao. Verifique os arquivos .java.
    pause
    exit /b 1
)

echo.
echo [OK] Compilacao concluida! Arquivos gerados em: out\
echo.
echo Para iniciar o SERVIDOR:
echo   java -cp out Servidor
echo.
echo Para iniciar o CLIENTE (em outro terminal):
echo   java -cp out Cliente
echo.
pause
