#!/bin/bash

echo "========================================="
echo "   Compilando el Sistema Bancario..."
echo "========================================="

mkdir -p bin
javac -d bin src/*.java

if [ $? -ne 0 ]; then
    echo ""
    echo "[ERROR] Hubo un problema al compilar. Asegurate de tener el JDK (Java) instalado."
    read -p "Presiona Enter para salir..."
    exit 1
fi

echo ""
echo "[EXITO] Compilacion exitosa. Iniciando el programa..."
echo ""

java -cp bin SistemaBancario.Main
