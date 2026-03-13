#!/usr/bin/env bash

set -euo pipefail

DRIVER="${MINIKUBE_DRIVER:-docker}"
CPUS="${MINIKUBE_CPUS:-}"
MEMORY="${MINIKUBE_MEMORY:-}"

require_command() {
    local cmd="$1"
    local install_hint="$2"

    if ! command -v "$cmd" >/dev/null 2>&1; then
        echo "Missing command: $cmd"
        echo "$install_hint"
        exit 1
    fi
}

echo "[1/5] Homebrew 확인"
require_command "brew" "Install Homebrew first: https://brew.sh"

echo "[2/5] minikube / kubectl 설치"
brew list minikube >/dev/null 2>&1 || brew install minikube
brew list kubectl >/dev/null 2>&1 || brew install kubectl

echo "[3/5] Docker 확인"
require_command "docker" "Install Docker Desktop first: https://www.docker.com/products/docker-desktop/"
if ! docker info >/dev/null 2>&1; then
    echo "Docker daemon is not running. Start Docker Desktop and retry."
    exit 1
fi

echo "[4/5] Minikube 시작"
MINIKUBE_ARGS=(start "--driver=${DRIVER}")

if [ -n "${CPUS}" ]; then
    MINIKUBE_ARGS+=("--cpus=${CPUS}")
fi

if [ -n "${MEMORY}" ]; then
    MINIKUBE_ARGS+=("--memory=${MEMORY}")
fi

minikube "${MINIKUBE_ARGS[@]}"

echo "[5/5] 클러스터 확인"
kubectl cluster-info
kubectl get nodes
kubectl get pods -A

echo "Minikube is ready."
