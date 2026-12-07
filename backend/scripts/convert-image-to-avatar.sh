#!/bin/bash

set -e

INPUT="$1"
OUTPUT="$2"

ffmpeg -y -i "$INPUT" \
-vf "scale=400:400:force_original_aspect_ratio=increase,crop=400:400,setsar=1" \
-frames:v 1 \
-c:v libwebp \
-quality 85 \
"$OUTPUT"