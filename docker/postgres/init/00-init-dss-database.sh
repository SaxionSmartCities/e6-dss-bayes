#!/bin/bash
set -eo pipefail

echo "=================================================="
echo "==> Initializing DSS PostgreSQL Database..."
echo "=================================================="

# Ensure both 'postgres', 'dss', and '$POSTGRES_USER' roles exist so dumps with mixed ownership succeed
echo "--> Ensuring database roles exist..."
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" -c "
DO \$\$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'postgres') THEN
        CREATE ROLE postgres WITH SUPERUSER CREATEDB CREATEROLE LOGIN;
    END IF;
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'dss') THEN
        CREATE ROLE dss WITH SUPERUSER CREATEDB CREATEROLE LOGIN;
    END IF;
END
\$\$;"

# Locate the migration files directory
MIGRATIONS_DIR="${MIGRATIONS_DIR:-/sql-migrations}"
if [ ! -d "$MIGRATIONS_DIR" ]; then
    MIGRATIONS_DIR="/docker-entrypoint-initdb.d/sql-migrations"
fi

if [ ! -d "$MIGRATIONS_DIR" ]; then
    echo "ERROR: Migrations directory '$MIGRATIONS_DIR' not found!"
    exit 1
fi

execute_sql_file() {
    local file_path="$1"
    local file_name
    file_name="$(basename "$file_path")"
    echo "--> Executing migration: $file_name"
    # Remove PostgreSQL 17 specific directives (\restrict, \unrestrict, transaction_timeout) for cross-version compatibility
    sed -e '/^\\restrict/d' -e '/^\\unrestrict/d' -e '/transaction_timeout/d' "$file_path" | psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB"
}

# 1. Check for versioned migrations (V000__* baseline, V001__* seed, etc.)
mapfile -t VERSIONED_FILES < <(find "$MIGRATIONS_DIR" -maxdepth 1 -name "V[0-9]*__*.sql" | sort)

if [ "${#VERSIONED_FILES[@]}" -gt 0 ]; then
    echo "--> Found ${#VERSIONED_FILES[@]} versioned migration script(s)."
    for migration_file in "${VERSIONED_FILES[@]}"; do
        if [ -n "$migration_file" ] && [ -f "$migration_file" ]; then
            execute_sql_file "$migration_file"
        fi
    done
else
    # Fallback to legacy schema + incremental migrations if no versioned scripts are found
    echo "--> No versioned migration scripts found; falling back to legacy sequence..."
    BASE_SCHEMA="$MIGRATIONS_DIR/2025-10-06-InitialSchemeWithDataData.sql"
    if [ -f "$BASE_SCHEMA" ]; then
        execute_sql_file "$BASE_SCHEMA"
    else
        echo "ERROR: Base schema file '$BASE_SCHEMA' was not found!"
        exit 1
    fi

    mapfile -t MIGRATION_FILES < <(find "$MIGRATIONS_DIR" -maxdepth 1 -name "*.sql" ! -name "2025-10-06-InitialScheme*" ! -name "V[0-9]*" | sort)

    for migration_file in "${MIGRATION_FILES[@]}"; do
        if [ -n "$migration_file" ] && [ -f "$migration_file" ]; then
            execute_sql_file "$migration_file"
        fi
    done
fi

# Ensure application users have full access to all created tables and sequences
echo "--> Granting permissions to '$POSTGRES_USER' and 'dss'..."
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" -c "
GRANT ALL ON SCHEMA public TO \"$POSTGRES_USER\";
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO \"$POSTGRES_USER\";
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO \"$POSTGRES_USER\";
DO \$\$
BEGIN
    IF EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'dss') THEN
        GRANT ALL ON SCHEMA public TO dss;
        GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO dss;
        GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO dss;
    END IF;
END
\$\$;
"

echo "=================================================="
echo "==> DSS Database initialization completed successfully."
echo "=================================================="
