#!/bin/sh
# Shared helpers for the git hooks in this directory.

# Print an error message and exit with the hook failure code.
die() {
    echo "$@" >&2
    exit 1
}

# Resolve the repository root, failing outside a git repository.
repo_root() {
    git rev-parse --show-toplevel 2>/dev/null || die "Not inside a git repository"
}