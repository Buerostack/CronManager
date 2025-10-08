#!/bin/bash
# Manual task - only runs when explicitly triggered via API

echo "========================================="
echo "Manual Task Execution"
echo "Triggered at: $(date)"
echo "========================================="
echo ""

echo "This is a manual task that runs only when explicitly triggered."
echo "It does not run on any automatic schedule."
echo ""

# Check if parameters were passed
if [ -n "$1" ]; then
    echo "Parameters received: $1"
else
    echo "No parameters provided"
fi

echo ""
echo "Task execution completed successfully!"
echo "========================================="
exit 0
