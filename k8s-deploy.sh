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

info "Checking required tools..."

if ! command -v minikube &>/dev/null; then
  error "minikube is not installed. Install it from https://minikube.sigs.k8s.io/docs/start"
fi
info "minikube found: $(minikube version --short)"

if ! command -v kubectl &>/dev/null; then
  error "kubectl is not installed. Install it from https://kubernetes.io/docs/tasks/tools/install-kubectl-linux/"
fi
info "kubectl found: $(kubectl version --client --short 2>/dev/null || kubectl version --client)"

info "Checking Minikube status..."

if minikube status --format='{{.Host}}' 2>/dev/null | grep -q "Running"; then
  info "Minikube is already running."
else
  warn "Minikube is not running. Starting with docker driver..."
  minikube start --driver=docker
  info "Minikube started successfully."
fi

info "Applying Kubernetes manifests..."

info "  -> Applying Namespace and Secrets..."
kubectl apply -f "$K8S_DIR/namespace.yaml"
kubectl apply -f "$K8S_DIR/secrets.yaml"

info "  -> Applying PostgreSQL..."
kubectl apply -f "$K8S_DIR/postgres/"

info "  -> Waiting for PostgreSQL to be ready (timeout 120s)..."
kubectl wait --for=condition=available deployment/postgres -n "$NAMESPACE" --timeout=120s

info "  -> Applying REST API..."
kubectl apply -f "$K8S_DIR/api-rest/"

info "  -> Waiting for REST API to be ready (timeout 120s)..."
kubectl wait --for=condition=available deployment/api-rest -n "$NAMESPACE" --timeout=120s

echo ""
info "Pods status:"
kubectl get pods -n "$NAMESPACE" -o wide
echo ""

info "Services status:"
kubectl get svc -n "$NAMESPACE"
echo ""

info "Deployment completed successfully."
info "Opening tunnel to REST API..."
echo -e "${YELLOW}(Remember not to close this terminal to keep the tunnel open)${NC}"

minikube service api-rest -n "$NAMESPACE"
