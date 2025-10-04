#!/bin/bash
# install.sh

echo "=== LIMPIANDO INSTALACIÓN ANTERIOR ==="
kubectl delete namespace kafka-lab --ignore-not-found=true

echo "=== CREANDO NAMESPACE ==="
kubectl apply -f 01-namespace.yaml
sleep 2

echo "=== INSTALANDO ZOOKEEPER ==="
kubectl apply -f 02-zookeeper.yaml
echo "Esperando a Zookeeper..."
kubectl wait --for=condition=ready pod -l app=zookeeper -n kafka-lab --timeout=120s

echo "=== INSTALANDO KAFKA ==="
kubectl apply -f 03-kafka.yaml
echo "Esperando a Kafka..."
sleep 30  # Dar más tiempo a Kafka

echo "=== INSTALANDO SERVICIOS ADICIONALES ==="
kubectl apply -f 04-kafka-ui.yaml
kubectl apply -f 05-ksqldb-server.yaml
kubectl apply -f 06-ksqldb-cli.yaml

echo "=== VERIFICANDO INSTALACIÓN ==="
kubectl get all -n kafka-lab

echo "=== MOSTRANDO LOGS DE KAFKA ==="
kubectl logs -n kafka-lab -l app=kafka