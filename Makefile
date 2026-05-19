MVN              := ./mvnw
CHANGELOG_DIR    := src/main/resources/db/changelog
CHANGES_DIR      := $(CHANGELOG_DIR)/changes
SEEDS_DIR        := $(CHANGELOG_DIR)/seeds
MASTER_CHANGELOG := $(CHANGELOG_DIR)/db.changelog-master.yaml
SEED_CHANGELOG   := $(CHANGELOG_DIR)/db.changelog-seed.yaml
TIMESTAMP        := $(shell date +%Y%m%d%H%M%S)

AWS_REGION       ?= ap-southeast-1
ECR_REPOSITORY   ?= graphql
IMAGE_TAG        ?= $(shell git rev-parse --short HEAD 2>/dev/null || echo dev)

.PHONY: help start infra-up infra-down migrate migration-run migration-create seed-run seed-create build test clean \
        docker-build docker-run ecr-login docker-push aws-account-id

help:
	@echo "Targets:"
	@echo "  make start              Run the Spring Boot app"
	@echo "  make infra-up           Start postgres/redis/rabbitmq via docker compose"
	@echo "  make infra-down         Stop docker compose services"
	@echo "  make migrate            Run Liquibase update (alias: migration-run)"
	@echo "  make migration-create name=<slug>"
	@echo "                          Scaffold a new changelog under $(CHANGES_DIR)"
	@echo "  make seed-run           Run Liquibase update with the 'seed' profile"
	@echo "  make seed-create name=<slug>"
	@echo "                          Scaffold a new seed changelog under $(SEEDS_DIR)"
	@echo "  make build              mvn package (skip tests)"
	@echo "  make test               mvn test"
	@echo "  make clean              mvn clean"
	@echo ""
	@echo "Deployment:"
	@echo "  make docker-build       Build container image locally (linux/arm64)"
	@echo "  make docker-run         Run image locally on http://localhost:8080"
	@echo "  make ecr-login          docker login to ECR (uses AWS CLI creds)"
	@echo "  make docker-push        Build + push to ECR :$(IMAGE_TAG) and :latest"

start:
	$(MVN) spring-boot:run

infra-up:
	docker compose up -d

infra-down:
	docker compose down

migrate: migration-run

migration-run:
	$(MVN) liquibase:update

seed-run:
	$(MVN) -Pseed liquibase:update

migration-create:
	@if [ -z "$(name)" ]; then echo "Usage: make migration-create name=<slug>"; exit 1; fi
	@file="$(CHANGES_DIR)/$(TIMESTAMP)-$(name).yaml"; \
	mkdir -p "$(CHANGES_DIR)"; \
	printf 'databaseChangeLog:\n  - changeSet:\n      id: $(TIMESTAMP)-$(name)\n      author: $(shell whoami)\n      changes: []\n' > "$$file"; \
	echo "Created $$file"; \
	echo "Remember to include it in $(MASTER_CHANGELOG)"

seed-create:
	@if [ -z "$(name)" ]; then echo "Usage: make seed-create name=<slug>"; exit 1; fi
	@file="$(SEEDS_DIR)/$(TIMESTAMP)-$(name).yaml"; \
	mkdir -p "$(SEEDS_DIR)"; \
	printf 'databaseChangeLog:\n  - changeSet:\n      id: $(TIMESTAMP)-$(name)\n      author: $(shell whoami)\n      context: seed\n      changes: []\n' > "$$file"; \
	echo "Created $$file"; \
	echo "Remember to include it in $(SEED_CHANGELOG)"

build:
	$(MVN) -DskipTests package

test:
	$(MVN) test

clean:
	$(MVN) clean

aws-account-id:
	@aws sts get-caller-identity --query Account --output text

docker-build:
	docker buildx build --platform linux/arm64 --load --tag $(ECR_REPOSITORY):$(IMAGE_TAG) .

docker-run: docker-build
	docker run --rm -it -p 8080:8080 --env-file .env $(ECR_REPOSITORY):$(IMAGE_TAG)

ecr-login:
	@aws ecr get-login-password --region $(AWS_REGION) | \
		docker login --username AWS --password-stdin \
		$$(aws sts get-caller-identity --query Account --output text).dkr.ecr.$(AWS_REGION).amazonaws.com

docker-push: ecr-login
	@account=$$(aws sts get-caller-identity --query Account --output text); \
	registry="$$account.dkr.ecr.$(AWS_REGION).amazonaws.com"; \
	docker buildx build --platform linux/arm64 \
		--tag "$$registry/$(ECR_REPOSITORY):$(IMAGE_TAG)" \
		--tag "$$registry/$(ECR_REPOSITORY):latest" \
		--push .
