#!/bin/bash
# List files in application directory

echo "========================================="
echo "File Listing Report"
echo "Generated at: $(date)"
echo "========================================="
echo ""

echo "--- Working Directory ---"
pwd
echo ""

echo "--- Directory Contents ---"
ls -lah | head -20
echo ""

echo "--- Total Files and Directories ---"
echo "Files: $(find . -type f 2>/dev/null | wc -l)"
echo "Directories: $(find . -type d 2>/dev/null | wc -l)"
echo ""

echo "========================================="
echo "Listing completed successfully"
echo "========================================="
exit 0
