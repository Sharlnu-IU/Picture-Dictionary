/**
 * load-test.js
 * * PRIMARY LOAD TEST
 * - Simulates user traffic across Vocab, Media, and Admin services.
 * - Uses specific ports for each service as defined in config.js.
 */

import { sleep, group } from 'k6';
import { EDGE_BASE_URL, ADMIN_BASE_URL, loadTestStages, thresholds } from './config.js';
import {
  makeRequest,
  makePostRequest,
  validateSuccess,
  getThinkTime,
} from './utils.js';

export const options = {
  stages: loadTestStages,
  thresholds,
  ext: {
    loadimpact: { name: 'Picture Dictionary Load Test' },
  },
};

export default function () {

  // ========== VOCAB SERVICE (Port 8080) ==========
  group('Vocab Service: Browsing', function () {
    // Get Topics List
    const topicsRes = makeRequest(
      `${EDGE_BASE_URL}/vocab/api/topics`, 
      'page'
    );
    validateSuccess(topicsRes, 'Topics list loaded');
    sleep(getThinkTime(200, 500));

    // Get Single Topic Details
    const topicRes = makeRequest(
      `${EDGE_BASE_URL}/vocab/api/topics/1`, 
      'page'
    );
    validateSuccess(topicRes, 'Topic details loaded');
    sleep(getThinkTime(200, 400));

    // Get Categories
    const categoriesRes = makeRequest(
      `${EDGE_BASE_URL}/vocab/api/categories`, 
      'page'
    );
    validateSuccess(categoriesRes, 'Categories loaded');
  });

  // ========== MEDIA SERVICE (Port 8080) ==========
  group('Media Service: Content', function () {
    // Get Images for Topic
    const imagesRes = makeRequest(
      `${EDGE_BASE_URL}/media/images/topic/1`, 
      'media'
    );
    validateSuccess(imagesRes, 'Topic images loaded');
    sleep(getThinkTime(200, 500));

    // Get Audio List
    const audiosRes = makeRequest(
      `${EDGE_BASE_URL}/media/audios`, 
      'media'
    );
    validateSuccess(audiosRes, 'Audio list loaded');
  });

  // ========== ADMIN SERVICE (via EdgeService /admin/**)  ==========
  group('Admin Service: Auth', function () {
    const loginPayload = {
      username: "admin",
      password: "adminpass"
    };
    
    // Routes through EdgeService at port 8080 with /admin prefix
    const loginRes = makePostRequest(
      `${ADMIN_BASE_URL}/admin/api/login`, 
      loginPayload, 
      'admin'
    );
    validateSuccess(loginRes, 'Admin login successful');
  });

  // Realistic think time between iterations
  sleep(getThinkTime(500, 1000));
}