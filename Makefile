PORT ?= 8080
IMAGE ?= prices-api

.DEFAULT_GOAL := help
.PHONY: help run arch-test test integration-test acceptance-test check docker-build docker-run

help: ## Show the available targets
	@grep -E '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*## "} {printf "  %-18s %s\n", $$1, $$2}'

run: ## Run the application locally with Gradle (PORT, API_KEY_SECRET)
	./gradlew bootRun --args='--server.port=$(PORT)'

arch-test: ## Run the architecture tests
	./gradlew archTest

test: ## Run the unit tests
	./gradlew test

integration-test: ## Run the integration tests
	./gradlew integrationTest

acceptance-test: ## Run the acceptance tests
	./gradlew acceptanceTest

check: ## Run all the test suites
	./gradlew check

docker-build: ## Build the Docker image
	docker build -t $(IMAGE) .

docker-run: docker-build ## Build the image and run it in a container (PORT, API_KEY_SECRET)
	docker run --rm -p $(PORT):8080 $(if $(API_KEY_SECRET),-e API_KEY_SECRET) $(IMAGE)
