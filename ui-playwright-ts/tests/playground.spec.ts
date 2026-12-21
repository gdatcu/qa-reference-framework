import { test, expect } from '../src/fixtures';
import loginCases from './data/login-cases.json';

// The Testaurant QA playground pages: the situations that usually make UI tests flaky.
test.describe('Login (data-driven)', () => {
  for (const c of loginCases) {
    test(`login: ${c.case}`, async ({ page }) => {
      await page.goto('login.html');
      await page.getByLabel('Username').fill(c.username);
      await page.getByLabel('Password').fill(c.password);
      await page.getByRole('button', { name: 'Login' }).click();

      const message = page.locator('#login-message');
      await expect(message).toHaveText(c.message);
      await expect(message).toHaveClass(new RegExp(`\\b${c.outcome}\\b`));
    });
  }
});

test.describe('Hard-to-automate elements', () => {
  test('an input inside a shadow root', async ({ page }) => {
    await page.goto('shadow-dom.html');
    // Playwright locators pierce open shadow roots, so no special handling is needed.
    await page.locator('#shadow-input').fill('Hello from Playwright');
    await expect(page.locator('#shadow-result')).toHaveText('Text from shadow input: Hello from Playwright');
  });

  test('drag and drop between two boxes', async ({ page }) => {
    await page.goto('drag-and-drop.html');
    await page.locator('#draggable-item').dragTo(page.locator('#target-box'));
    await expect(page.locator('#target-box #draggable-item')).toBeVisible();
    await expect(page.locator('#drop-result')).toHaveText('Item successfully dropped in the target box!');
  });

  test('a button that becomes clickable late, and content that arrives late', async ({ page }) => {
    await page.goto('slow-elements.html');
    const button = page.locator('#slow-btn');
    await expect(button).toBeDisabled();
    // Web-first assertions wait for the state; there is no sleep anywhere in this suite.
    await expect(button).toBeEnabled({ timeout: 10_000 });
    await button.click();
    await expect(page.locator('#action-result')).toHaveText('Slow button was successfully clicked!');
    await expect(page.locator('.loaded-content-slow')).toHaveText('The slow content has arrived!', { timeout: 10_000 });
  });

  test('content inside an iframe', async ({ page }) => {
    await page.goto('modals.html');
    const frame = page.frameLocator('#sample-frame');
    await expect(frame.getByRole('heading', { name: 'Content inside iFrame' })).toBeVisible();
  });

  test('confirm and prompt dialogs', async ({ page }) => {
    await page.goto('modals.html');
    const result = page.locator('#alert-result');

    page.once('dialog', (d) => d.accept());
    await page.getByRole('button', { name: 'Show Confirm' }).click();
    await expect(result).toHaveText('You pressed OK!');

    page.once('dialog', (d) => d.dismiss());
    await page.getByRole('button', { name: 'Show Confirm' }).click();
    await expect(result).toHaveText('You pressed Cancel!');

    page.once('dialog', (d) => d.accept('George'));
    await page.getByRole('button', { name: 'Show Prompt' }).click();
    await expect(result).toHaveText('Hello, George!');
  });
});
