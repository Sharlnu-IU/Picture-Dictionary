/**
 * utils.js
 * Helper functions for request creation and validation.
 */

import http from 'k6/http';
import { check } from 'k6';

// GET Request Helper
export function makeRequest(url, type = 'page') {
  return http.get(url, {
    tags: { type },
    headers: {
      'Content-Type': 'application/json',
      'User-Agent': 'k6-load-test',
    },
  });
}

// POST Request Helper (used for Admin Login)
export function makePostRequest(url, payload, type = 'admin') {
  return http.post(url, JSON.stringify(payload), {
    headers: {
      'Content-Type': 'application/json',
      'User-Agent': 'k6-load-test',
    },
    tags: { type },
  });
}

// Success Validator
export function validateSuccess(res, checkName = 'Status is 2xx') {
  return check(res, {
    [checkName]: (r) => r.status >= 200 && r.status < 300,
    'Response time acceptable': (r) => r.timings.duration < 5000,
  });
}

// Think Time Generator
export function getThinkTime(min = 100, max = 500) {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}