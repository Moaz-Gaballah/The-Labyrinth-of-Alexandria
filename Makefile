FRONTEND_DIR = frontend
BACKEND_DIR = server

BACK_CMD = mvn spring-boot:run

.DEFAULT_GOAL := help

.PHONY: help install dev dev-back dev-front build build-back build-front clean

help: ## Show available commands
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "\033[36m%-15s\033[0m %s\n", $$1, $$2}'

install: ## Install dependencies for both frontend and backend
	cd $(FRONTEND_DIR) && npm install
	cd $(BACKEND_DIR) && mvn dependency:go-offline

dev: ## Run both Angular and Spring Boot concurrently
	@echo "Starting backend and frontend..."
	@trap 'kill 0' INT; \
	(cd $(FRONTEND_DIR) && npm start) & \
	(cd $(BACKEND_DIR) && $(BACK_CMD)) & \
	wait

dev-back: ## Run only Spring Boot backend
	cd $(BACKEND_DIR) && $(BACK_CMD)

dev-front: ## Run only Angular frontend
	cd $(FRONTEND_DIR) && npm start

swagger: ## Open Swagger UI in browser
	@echo "Swagger UI: http://localhost:8080/swagger-ui.html"

build: build-front build-back ## Build both projects for production

build-front: ## Build Angular for production
	cd $(FRONTEND_DIR) && npm run build

build-back: ## Package Spring Boot into a JAR
	cd $(BACKEND_DIR) && mvn clean package -DskipTests

clean: ## Clean build artifacts
	rm -rf $(FRONTEND_DIR)/dist
	cd $(BACKEND_DIR) && mvn clean