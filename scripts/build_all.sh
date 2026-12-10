#!/usr/bin/env bash
# Builds the React app into backend/src/main/resources/static and packages one runnable jar (serves UI + API on :8080).
set -e
cd "$(dirname "$0")/../frontend" && npm install && npm run build
cd ../backend && mvn clean package
echo "Run: java -jar backend/target/crfms-backend-0.0.1-SNAPSHOT.jar   ->  http://localhost:8080"
