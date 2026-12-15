PORT ?= 8080
IMAGE ?= prices-api

.DEFAULT_GOAL := help
.PHONY: help run docker-build docker-run

help: ## Show the available targets
	@grep -E '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*## "} {printf "  %-14s %s\n", $$1, $$2}'

run: ## Run the application locally with Gradle (PORT, API_KEY_SECRET)
	./gradlew bootRun --args='--server.port=$(PORT)'

docker-build: ## Build the Docker image
	docker build -t $(IMAGE) .

docker-run: docker-build ## Build the image and run it in a container (PORT, API_KEY_SECRET)
	docker run --rm -p $(PORT):8080 $(if $(API_KEY_SECRET),-e API_KEY_SECRET) $(IMAGE)
