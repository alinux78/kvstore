#!/bin/bash

# Check if the correct number of arguments is provided
if [ "$#" -ne 2 ]; then
    echo "Usage: $0 <key> <value>"
    exit 1
fi

KEY=$1
VALUE=$2

curl -X PUT localhost:8080/kv/$KEY \
     -H "Content-Type: application/json" \
     -d "{\"value\":\"$VALUE\"}"

echo "Stored: $KEY=$VALUE"