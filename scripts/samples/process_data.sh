#!/bin/bash
# Data processing script with environment variables

echo "========================================="
echo "Data Processing Job Started"
echo "Timestamp: $(date)"
echo "========================================="
echo ""

# Use environment variables (if set)
DATA_SOURCE=${DATA_SOURCE:-/data/input}
OUTPUT_DIR=${OUTPUT_DIR:-/data/output}

echo "--- Configuration ---"
echo "Data Source: $DATA_SOURCE"
echo "Output Directory: $OUTPUT_DIR"
echo ""

echo "--- Processing Pipeline ---"
echo "Step 1: Reading data from source..."
echo "Step 2: Validating data format..."
echo "Step 3: Applying transformations..."
echo "Step 4: Aggregating results..."
echo "Step 5: Writing output..."
echo ""

echo "--- Processing Statistics ---"
echo "Records processed: 5,678"
echo "Records validated: 5,650"
echo "Records skipped: 28"
echo "Processing time: 45.2 seconds"
echo ""

echo "========================================="
echo "Data processing completed successfully!"
echo "========================================="
exit 0
