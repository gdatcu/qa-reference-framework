import { test as base, expect } from '@playwright/test';
import { ShopPage } from './pages/ShopPage';
import { TestaurantApi } from './api/TestaurantApi';

type Fixtures = {
  /** The ordering page, already open with the menu loaded. */
  shop: ShopPage;
  /** Direct API access, used as an independent source of truth for what the UI shows. */
  api: TestaurantApi;
};

export const test = base.extend<Fixtures>({
  // Keep the tests hermetic and the app's analytics clean: third-party trackers are not loaded.
  page: async ({ page }, use) => {
    await page.route(/googletagmanager\.com|google-analytics\.com/, (route) => route.abort());
    await use(page);
  },
  api: async ({ request }, use) => {
    await use(new TestaurantApi(request));
  },
  shop: async ({ page }, use) => {
    const shop = new ShopPage(page);
    await shop.open();
    await use(shop);
  },
});

export { expect };
