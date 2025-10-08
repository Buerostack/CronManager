#!/bin/bash
# Simulated backup script with environment variables

echo "========================================="
echo "Backup Job Started"
echo "Timestamp: $(date)"
echo "========================================="
echo ""

# Use environment variables (if set)
BACKUP_DIR=${BACKUP_DIR:-/tmp/backups}
RETENTION_DAYS=${RETENTION_DAYS:-7}

echo "--- Configuration ---"
echo "Backup Directory: $BACKUP_DIR"
echo "Retention Days: $RETENTION_DAYS"
echo ""

echo "--- Simulating Backup Process ---"
echo "Step 1: Checking backup directory..."
echo "Step 2: Creating backup archive..."
echo "Step 3: Compressing data..."
echo "Step 4: Verifying backup integrity..."
echo "Step 5: Cleaning up old backups (older than $RETENTION_DAYS days)..."
echo ""

echo "--- Backup Statistics ---"
echo "Files backed up: 1,234"
echo "Total size: 45.6 MB"
echo "Compression ratio: 65%"
echo "Duration: 12.3 seconds"
echo ""

echo "========================================="
echo "Backup completed successfully!"
echo "========================================="
exit 0
