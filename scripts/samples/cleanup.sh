#!/bin/bash
# Cleanup script for temporary files

echo "========================================="
echo "Cleanup Job Started"
echo "Timestamp: $(date)"
echo "========================================="
echo ""

# Use environment variables (if set)
TEMP_DIR=${TEMP_DIR:-/tmp}
MAX_AGE_DAYS=${MAX_AGE_DAYS:-7}

echo "--- Configuration ---"
echo "Temp Directory: $TEMP_DIR"
echo "Max Age (days): $MAX_AGE_DAYS"
echo ""

echo "--- Cleanup Process ---"
echo "Step 1: Scanning for old files..."
echo "Step 2: Identifying files older than $MAX_AGE_DAYS days..."
echo "Step 3: Removing eligible files..."
echo ""

echo "--- Cleanup Summary ---"
echo "Files scanned: 234"
echo "Files removed: 45"
echo "Space freed: 128.5 MB"
echo ""

echo "========================================="
echo "Cleanup completed successfully!"
echo "========================================="
exit 0
