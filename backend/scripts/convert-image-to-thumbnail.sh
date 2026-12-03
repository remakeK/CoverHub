#!/bin/bash

set -e

INPUT="$1"
OUTPUT="$2"

ffmpeg -y -i "$INPUT" \
-vf "scale=1280:720:force_original_aspect_ratio=increase,crop=1280:720,setsar=1" \
-frames:v 1 \
-c:v libwebp \
-quality 85 \
"$OUTPUT"