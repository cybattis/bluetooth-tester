#!/bin/bash

ROOT_DIR="$HOME/Dev/Projects/bluetooth_tester"

# 1. Define your list of files and folders here.
# Enclose each path in quotes. You can mix directories and single files.
TARGETS=(
    "$ROOT_DIR/composeApp"
    "$ROOT_DIR/iosApp"
    "$ROOT_DIR/gradle"
)

echo "Watching the following specific targets for changes:"
printf " - %s\n" "${TARGETS[@]}"
echo "---------------------------------------------------"

# 2. Pass the array to fswatch
fswatch -o "${TARGETS[@]}" | while read -r num; do
    echo "Change detected in your list. Sending Ctrl+F5 to IntelliJ IDEA..."

    # 3. Trigger the keystroke
    osascript -e '
        tell application "IntelliJ IDEA" to activate
        tell application "System Events"
            key code 96 using control down
        end tell
    '
done
