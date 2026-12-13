#!/usr/bin/env bash
set -eu

die() { printf '%s\n' "$*" >&2; exit 1; }
cd -- "$(dirname -- "$0")" || die "Cannot open the Calculator project directory."
root=$PWD
[[ -x backend/mvnw && -f frontend/package-lock.json ]] ||
    die "Expected an executable backend/mvnw and frontend/package-lock.json beside start.sh."

if [[ -n ${JAVA_HOME:-} ]]; then
    [[ -x "$JAVA_HOME/bin/java" && -x "$JAVA_HOME/bin/javac" ]] ||
        die "JAVA_HOME must point to a JDK with java and javac. Use JDK 17."
else
    command -v java >/dev/null && command -v javac >/dev/null ||
        die "Install JDK 17 and set JAVA_HOME or put java and javac on PATH."
fi
command -v node >/dev/null && command -v npm >/dev/null ||
    die "Install Node.js with npm and put both commands on PATH."

echo "Installing frontend dependencies..."
(cd "$root/frontend" && npm ci) || die "Startup stopped: npm ci failed. See the npm output above."

# Give each server its own process group so cleanup also reaches its JVM or Vite child.
set -m
backend_pid=''
frontend_pid=''
stop_servers() {
    if [[ -n $backend_pid ]]; then kill -TERM -- "-$backend_pid" 2>/dev/null || true; fi
    if [[ -n $frontend_pid ]]; then kill -TERM -- "-$frontend_pid" 2>/dev/null || true; fi
}
trap stop_servers EXIT
trap 'exit 130' INT
trap 'exit 143' TERM HUP

echo "Starting Spring Boot on port 8080 and Vite at http://localhost:5173. Press Ctrl+C to stop both."
(cd "$root/backend" && exec ./mvnw spring-boot:run) &
backend_pid=$!
(cd "$root/frontend" && exec npm run dev) &
frontend_pid=$!

# Bash 3.2 on macOS lacks wait -n.
while kill -0 "$backend_pid" 2>/dev/null && kill -0 "$frontend_pid" 2>/dev/null; do sleep 1; done
if ! kill -0 "$backend_pid" 2>/dev/null; then
    wait "$backend_pid" || die "Backend failed. Check the Maven output and port 8080."
else
    wait "$frontend_pid" || die "Frontend failed. Check the Vite output and port 5173."
fi
