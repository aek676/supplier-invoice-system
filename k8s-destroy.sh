#!/bin/bash
set -e

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

NAMESPACE="supplier-invoice"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
K8S_DIR="$SCRIPT_DIR/k8s"

info() { echo -e "${GREEN}[INFO]${NC} $1"; }
warn() { echo -e "${YELLOW}[WARN]${NC} $1"; }
error() {
  echo -e "${RED}[ERROR]${NC} $1"
  exit 1
}

if ! command -v kubectl &>/dev/null; then
  error "kubectl is not installed or not in the PATH."
fi

echo -e "${RED}WARNING!${NC} You are about to delete all resources in namespace '${NAMESPACE}'."
read -p "Are you sure you want to continue? (y/n): " -n 1 -r
echo ""
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
  info "Operation cancelled by user."
  exit 0
fi

info "Starting destruction of local environment..."

info "  -> Removing REST API..."
kubectl delete -f "$K8S_DIR/api-rest/" --ignore-not-found

info "  -> Removing PostgreSQL (including volumes and data)..."
kubectl delete -f "$K8S_DIR/postgres/" --ignore-not-found

info "  -> Removing Secrets..."
kubectl delete -f "$K8S_DIR/secrets.yaml" --ignore-not-found

info "  -> Removing Namespace..."
kubectl delete -f "$K8S_DIR/namespace.yaml" --ignore-not-found

echo ""
read -p "Do you want to stop Minikube completely to free RAM/CPU? (y/n): " -n 1 -r
echo ""
if [[ $REPLY =~ ^[Yy]$ ]]; then
  info "Stopping Minikube..."
  minikube stop
  info "Minikube stopped."
else
  info "Minikube is still running in the background."
fi

echo ""
info "Environment destroyed successfully! All clean. 🧹"
