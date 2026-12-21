import { defineConfig, devices } from '@playwright/test';

// The app under test. Override with BASE_URL to run against another copy (must end with a slash).
const BASE_URL = process.env.BASE_URL ?? 'https://apps.qualiadept.eu/testaurant/';

export default defineConfig({
  testDir: './tests',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  // No retries: a flaky test is a bug in the test or the app, and should be visible.
  retries: 0,
  // The practice app's host refuses bursts of connections, so CI runs one test at a time.
  workers: process.env.CI ? 1 : undefined,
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
