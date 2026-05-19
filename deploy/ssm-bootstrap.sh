#!/usr/bin/env bash
# Bootstrap SSM Parameter Store SecureString values for graphql production.
# Run once. Requires the AWS CLI configured with permissions to PutParameter.
#
# Usage:
#   AWS_REGION=ap-southeast-1 APP_NAME=graphql ./deploy/ssm-bootstrap.sh
#
# After this runs, edit each parameter's value via the SSM console or:
#   aws ssm put-parameter --name /graphql/prod/jwt-secret --value "<real>" \
#       --type SecureString --overwrite

set -euo pipefail

: "${APP_NAME:=graphql}"
: "${ENV:=prod}"
: "${AWS_REGION:?AWS_REGION must be set (e.g. ap-southeast-1)}"

PREFIX="/${APP_NAME}/${ENV}"

put() {
  local name="$1"
  local value="$2"
  local type="${3:-SecureString}"
  echo ">> ${PREFIX}/${name}"
  aws ssm put-parameter \
    --name "${PREFIX}/${name}" \
    --value "${value}" \
    --type "${type}" \
    --overwrite \
    --region "${AWS_REGION}" >/dev/null
}

rand() { openssl rand -base64 48 | tr -d '\n=+/' | cut -c1-"${1:-48}"; }

# Secrets — generated locally, then rotate via console / Secrets Manager rotation if desired.
put jwt-secret       "$(rand 48)"
put db-password      "$(rand 24)"
put redis-password   "$(rand 24)"

# Non-secret config (kept in SSM for consistency; could be plain env vars too).
put db-host          "REPLACE_WITH_RDS_ENDPOINT"            String
put db-port          "5432"                                 String
put db-name          "graphql"                              String
put db-user          "graphql"                              String
put redis-host       "REPLACE_WITH_ELASTICACHE_ENDPOINT"    String
put redis-port       "6379"                                 String

echo
echo "Bootstrap done. Update the REPLACE_* placeholders after RDS / ElastiCache are provisioned:"
echo "  aws ssm put-parameter --name ${PREFIX}/db-host    --value <rds-endpoint>       --type String --overwrite --region ${AWS_REGION}"
echo "  aws ssm put-parameter --name ${PREFIX}/redis-host --value <elasticache-endpoint> --type String --overwrite --region ${AWS_REGION}"
