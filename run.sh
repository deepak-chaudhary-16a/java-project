#!/bin/sh
cd "$(dirname "$0")" && mkdir -p out && javac -encoding UTF-8 -cp "lib/*" -d out src/exam/*.java && java -cp "out:lib/*" exam.App
