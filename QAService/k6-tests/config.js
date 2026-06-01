/**
 * config.js
 * * Shared configuration for k6 load tests
 * - Defines separate Base URLs for Edge (Vocab/Media) and Admin services
 * - Sets SLA thresholds per service type
 */

// All requests route through EdgeService (port 8080)
// EdgeService routes: /vocab/** -> vocabservice, /media/** -> mediaservice, /admin/** -> adminservice
export const EDGE_BASE_URL = __ENV.EDGE_BASE_URL || 'http://localhost:8080';

// Admin also routes through EdgeService via /admin prefix
export const ADMIN_BASE_URL = __ENV.ADMIN_BASE_URL || 'http://localhost:8080';

// For Minikube: use minikube service edgeservice --url to get the actual NodePort URL
// Then set: EDGE_BASE_URL=http://192.168.xx.xx:xxxxx when running tests

// Load testing stages: Ramp up to 1000 users
export const loadTestStages = [
  { duration: '1m', target: 100 },      // Warm up
  { duration: '2m', target: 500 },      // Ramp up
  { duration: '5m', target: 1000 },     // Peak load
  { duration: '3m', target: 1000 },     // Sustain peak
  { duration: '1m', target: 0 },        // Cooldown
];

// Performance thresholds (SLAs)
export const thresholds = {
  // Page loads (Vocab Service topics/categories) < 3s
  'http_req_duration{type:page}': ['p(95)<3000', 'p(99)<4000'],
  
  // Media retrieval (Images/Audio) < 2s
  'http_req_duration{type:media}': ['p(95)<2000', 'p(99)<3000'],
  
  // Admin operations (Login) < 1s
  'http_req_duration{type:admin}': ['p(95)<1000', 'p(99)<1500'],
  
  // Error rate < 1%
  'http_req_failed': ['rate<0.01'],
};