import { APIRequestContext, expect } from '@playwright/test';

export type CartLine = { id: number; qty: number };

export type MenuItem = {
  id: number;
  name: string;
  category: string;
  price: number;
  vatRate: number;
  stock: number;
  priceConverted?: number;
};

export type Quote = {
  subtotal: number;
  discount: number;
  vat: number;
  deliveryFee: number;
  grandTotal: number;
  grandTotal_converted?: number;
};

/** Thin client for the parts of the Testaurant API the UI tests compare against. */
export class TestaurantApi {
  constructor(private readonly request: APIRequestContext) {}

  async menu(params: Record<string, string | number> = {}): Promise<MenuItem[]> {
    const res = await this.request.get('api/menu', { params: { limit: 100, ...params } });
    await expect(res, 'GET /api/menu').toBeOK();
    const body = await res.json();
    // The API returns numbers as strings ("28.00"), contrary to its OpenAPI spec; see README.
    return body.items.map((i: Record<string, unknown>) => ({
      id: Number(i.id),
      name: String(i.name),
      category: String(i.category),
      price: Number(i.price),
      vatRate: Number(i.vat_rate),
      stock: Number(i.stock),
      priceConverted: i.price_converted === undefined ? undefined : Number(i.price_converted),
    }));
  }

  async itemNamed(name: string): Promise<MenuItem> {
    const item = (await this.menu()).find((i) => i.name === name);
    if (!item) throw new Error(`The menu has no item named "${name}"`);
    return item;
  }

  async quote(
    items: CartLine[],
    options: { deliveryMethod?: 'pickup' | 'delivery'; couponCode?: string } = {},
  ): Promise<Quote> {
    const res = await this.request.post('api/cart/price', {
      data: { items, deliveryMethod: options.deliveryMethod ?? 'pickup', couponCode: options.couponCode ?? null },
    });
    await expect(res, 'POST /api/cart/price').toBeOK();
    return res.json();
  }
}
