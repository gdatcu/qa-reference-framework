import { test, expect } from '../src/fixtures';
import { amount } from '../src/money';

// The ordering flow, checked against the API: the UI must show what the server calculates.
test.describe('Ordering', () => {
  test('search shows only the dishes the API finds, case-insensitively', async ({ shop, api }) => {
    const query = 'PIZZA';
    const expected = (await api.menu({ q: query })).map((i) => i.name);
    expect(expected.length, 'test data: the menu should have pizzas').toBeGreaterThan(0);

    await shop.searchFor(query);

    await expect(shop.menuItems.getByRole('heading')).toHaveText(expected);
    for (const name of expected) expect(name.toLowerCase()).toContain(query.toLowerCase());
  });

  test('the category filter shows only that category', async ({ shop, api }) => {
    const pasta = await api.menu({ category: 'Pasta' });

    await shop.filterBy('Pasta');

    await expect(shop.menuItems).toHaveCount(pasta.length);
    await expect(shop.menuItems.locator('.badges .badge:first-child')).toHaveText(pasta.map(() => 'Pasta'));
  });

  test('the cart total equals the server quote and the menu price', async ({ shop, api }) => {
    const pizza = await api.itemNamed('Margherita Pizza');

    await shop.add(pizza.name, 2);

    await expect(shop.cartRows).toHaveCount(1);
    await expect(shop.cartRows.first()).toContainText('2');
    const quote = await api.quote([{ id: pizza.id, qty: 2 }]);
    const shown = await shop.quote.innerText();
    expect(amount(shown, 'Subtotal')).toBeCloseTo(pizza.price * 2, 2);
    expect(amount(shown, 'Total')).toBeCloseTo(quote.grandTotal, 2);
  });

  test('delivery adds the fee and a coupon lowers the total', async ({ shop, api }) => {
    const pizza = await api.itemNamed('Margherita Pizza');
    await shop.add(pizza.name, 2);
    const pickupTotal = amount(await shop.quote.innerText(), 'Total');

    await shop.chooseDelivery('delivery');
    await shop.applyCoupon('SUMMER10');

    const quote = await api.quote([{ id: pizza.id, qty: 2 }], { deliveryMethod: 'delivery', couponCode: 'SUMMER10' });
    const shown = await shop.quote.innerText();
    expect(quote.discount, 'test data: SUMMER10 should apply to this cart').toBeGreaterThan(0);
    expect(amount(shown, 'Discount')).toBeCloseTo(quote.discount, 2);
    expect(amount(shown, 'Delivery')).toBeCloseTo(quote.deliveryFee, 2);
    expect(amount(shown, 'Total')).toBeCloseTo(quote.grandTotal, 2);
    expect(quote.grandTotal).not.toBeCloseTo(pickupTotal, 2);
  });

  test('prices follow the selected currency', async ({ shop, api }) => {
    const inEuro = await api.menu({ currency: 'EUR', limit: 8 });

    await shop.showPricesIn('EUR');

    const shown = await shop.menuItems.locator('.price').allInnerTexts();
    expect(shown.map((p) => amount(p))).toEqual(inEuro.map((i) => i.priceConverted));
  });
});
