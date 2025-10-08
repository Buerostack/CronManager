#!/bin/bash
# Gather and display system information

echo "========================================="
echo "System Information Report"
echo "Generated at: $(date)"
echo "========================================="
echo ""

echo "--- Operating System ---"
uname -a
echo ""

echo "--- Uptime ---"
uptime
echo ""

echo "--- Disk Usage ---"
df -h | head -5
echo ""

echo "--- Memory Usage ---"
free -h 2>/dev/null || echo "Memory info not available"
echo ""

echo "--- Current Processes ---"
echo "Total processes: $(ps aux | wc -l)"
echo ""

echo "========================================="
echo "Report completed successfully"
echo "========================================="
exit 0
