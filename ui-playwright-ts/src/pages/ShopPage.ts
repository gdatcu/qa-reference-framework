import { Locator, Page, Response, expect } from '@playwright/test';

/**
 * The Testaurant ordering page (menu + cart).
 *
 * The page reloads the menu on every keystroke and re-prices the cart after every change, and
 * responses can arrive out of order. Every action therefore waits for the response that belongs
 * to it, never for a fixed time.
 */
export class ShopPage {
  readonly search: Locator;
  readonly category: Locator;
  readonly currency: Locator;
  readonly delivery: Locator;
  readonly coupon: Locator;
  readonly updateTotals: Locator;
  readonly quote: Locator;
  readonly cartRows: Locator;
  readonly menuItems: Locator;

  constructor(private readonly page: Page) {
    this.search = page.getByLabel('Search menu');
    this.category = page.getByLabel('Category filter');
    this.currency = page.getByLabel('Currency');
    this.delivery = page.getByLabel('Delivery method');
    this.coupon = page.getByLabel('Coupon code');
    this.updateTotals = page.getByRole('button', { name: 'Update totals' });
    this.quote = page.locator('#quote');
    this.cartRows = page.locator('#cart .cart-row');
    this.menuItems = page.locator('#menu .item');
  }

  async open(): Promise<void> {
    const menuLoaded = this.menuResponse();
    await this.page.goto('index.html');
    await menuLoaded;
    await expect(this.menuItems.first()).toBeVisible();
  }

  async searchFor(text: string): Promise<void> {
    const done = this.menuResponse((url) => url.searchParams.get('q') === text);
    await this.search.fill(text);
    await done;
  }

  async filterBy(category: string): Promise<void> {
    const done = this.menuResponse((url) => url.searchParams.get('category') === category);
    await this.category.selectOption(category);
    await done;
  }

  async showPricesIn(currency: 'RON' | 'EUR' | 'USD'): Promise<void> {
    const done = this.menuResponse((url) => url.searchParams.get('currency') === currency);
    await this.currency.selectOption(currency);
    await done;
  }

  item(name: string): Locator {
    return this.menuItems.filter({ has: this.page.getByRole('heading', { name, exact: true }) });
  }

  async add(name: string, times = 1): Promise<void> {
    for (let i = 0; i < times; i++) {
      const priced = this.quoteResponse();
      await this.item(name).getByRole('button', { name: 'Add' }).click();
      await priced;
    }
  }

  /** Needs a non-empty cart: with an empty cart the page does not ask for a price. */
  async chooseDelivery(method: 'pickup' | 'delivery'): Promise<void> {
    const priced = this.quoteResponse();
    await this.delivery.selectOption(method);
    await priced;
  }

  async applyCoupon(code: string): Promise<void> {
    await this.coupon.fill(code);
    const priced = this.quoteResponse();
    await this.updateTotals.click();
    await priced;
  }

  private menuResponse(matches: (url: URL) => boolean = () => true): Promise<Response> {
    return this.page.waitForResponse((r) => {
      const url = new URL(r.url());
      return url.pathname.endsWith('/api/menu') && matches(url) && r.ok();
    });
  }

  private quoteResponse(): Promise<Response> {
    return this.page.waitForResponse((r) => new URL(r.url()).pathname.endsWith('/api/cart/price'));
  }
}
