# Dockerfile for QAService
# Uses official k6 image to run load tests in containers

FROM grafana/k6:latest

# Copy all k6 test scripts into container
COPY k6-tests /scripts

# Set working directory
WORKDIR /scripts

# Default command: runs load-test.js
# Can be overridden when running container:
#   docker run -e BASE_URL=http://api:8080 qa-service run spike-test.js
ENTRYPOINT ["k6", "run"]
CMD ["load-test.js"]
