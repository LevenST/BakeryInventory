#!/bin/bash
NAMESPACE="${1:-codebase_b1162_app}"
docker build -t "$NAMESPACE" .