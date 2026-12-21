import { defineConfig, devices } from '@playwright/test';

// The app under test. Override with BASE_URL to run against another copy (must end with a slash).
const BASE_URL = process.env.BASE_URL ?? 'https://apps.qualiadept.eu/testaurant/';

export default defineConfig({
  testDir: './tests',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  // No retries: a flaky test is a bug in the test or the app, and should be visible.
  retries: 0,
  // CI tests the job's own copy of the app (see .github/actions/testaurant), served by 4 PHP workers.
  workers: process.env.CI ? 2 : undefined,
  timeout: 30_000,
  expect: { timeout: 7_000 },
  reporter: [
    ['list'],
    ['html', { open: 'never' }],
    ['junit', { outputFile: 'test-results/junit.xml' }],
  ],
  use: {
    baseURL: BASE_URL,
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    video: 'retain-on-failure',
  },
  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'] } },
    { name: 'firefox', use: { ...devices['Desktop Firefox'] } },
  ],
});
