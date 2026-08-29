#!/usr/bin/env sh
#
# Run this lab on macOS or Linux:
#
#     sh run.sh
#
# Use `sh run.sh` rather than `./run.sh`. A downloaded ZIP carries no Unix executable bit, so anything
# invoked as ./something fails with "Permission denied" on a fresh extract — including ./mvnw.
#
# THE TESTS ARE SUPPOSED TO FAIL. Two of the three report a customer charged three times. Nothing is
# misconfigured; that is the exercise. The run below it shows the same thing happening live.

chmod +x mvnw 2>/dev/null || true

echo "================================================================"
echo " 1. The requirement, as a test — this FAILS on a fresh clone"
echo "================================================================"
./mvnw -q -B test
TEST_RESULT=$?

echo
echo "================================================================"
echo " 2. The same failure, live"
echo "================================================================"
./mvnw -q -B spring-boot:run

echo
if [ $TEST_RESULT -eq 0 ]; then
  echo "Tests passed — you have fixed it. Check the run above charged once."
else
  echo "Tests failed, as expected on a fresh clone. Now read README.md."
fi
