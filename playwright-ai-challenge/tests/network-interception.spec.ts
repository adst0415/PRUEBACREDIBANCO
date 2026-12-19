import { test, expect } from '../src/fixtures/testFixtures';

test.describe('Intercepcion de red y resiliencia de UI', () => {
  test('intercepta y modifica la respuesta de navegacion real agregando metadatos', async ({
    page,
  }, testInfo) => {
    const capturedHeaders: Record<string, string>[] = [];
    let originalStatus = 0;

    await page.route('**/inventory.html', async (route) => {
      const response = await route.fetch();
      originalStatus = response.status();
      const body = await response.text();

      const headers = { ...response.headers() };
      delete headers['content-encoding'];
      delete headers['content-length'];

      await route.fulfill({
        status: 200,
        headers: {
          ...headers,
          'x-intercepted-by': 'playwright-network-layer',
          'x-mock-campaign': 'promo-vip-active',
          'x-original-status': String(originalStatus),
        },
        body,
      });
    });

    page.on('response', (res) => {
      if (res.url().includes('/inventory.html')) {
        capturedHeaders.push(res.headers());
      }
    });

    const mainResponse = await page.goto('/inventory.html');
    expect(mainResponse).not.toBeNull();
    expect(mainResponse?.status()).toBe(200);
    expect(mainResponse?.headers()['x-intercepted-by']).toBe('playwright-network-layer');
    expect(mainResponse?.headers()['x-mock-campaign']).toBe('promo-vip-active');
    await expect(page.locator('.inventory_list')).toBeVisible();

    await testInfo.attach('network-intercept-modified-response.json', {
      body: JSON.stringify(
        {
          url: mainResponse?.url(),
          originalStatus,
          modifiedStatus: mainResponse?.status(),
          injectedHeaders: {
            'x-intercepted-by': mainResponse?.headers()['x-intercepted-by'],
            'x-mock-campaign': mainResponse?.headers()['x-mock-campaign'],
            'x-original-status': mainResponse?.headers()['x-original-status'],
          },
          capturedCount: capturedHeaders.length,
        },
        null,
        2
      ),
      contentType: 'application/json',
    });
  });

  test('simula error HTTP 500 en endpoint de API y bloqueo de imagenes sin romper el catalogo', async ({
    page,
    inventoryPage,
  }, testInfo) => {
    const blockedImages: string[] = [];

    await page.route('**/*.{jpg,jpeg,png}', async (route) => {
      blockedImages.push(route.request().url());
      await route.abort('failed');
    });

    await page.route('**/api/v1/checkout/validate', async (route) => {
      await route.fulfill({
        status: 500,
        contentType: 'application/json',
        body: JSON.stringify({
          error: 'INTERNAL_SERVER_ERROR',
          message: 'Servicio de validacion temporalmente no disponible',
        }),
      });
    });

    await inventoryPage.goto();
    expect(await inventoryPage.isCatalogVisible()).toBe(true);

    const apiResult = await page.evaluate(async () => {
      const res = await fetch('/api/v1/checkout/validate', { method: 'POST' });
      return { status: res.status, payload: await res.json() };
    });

    expect(apiResult.status).toBe(500);
    expect(apiResult.payload.error).toBe('INTERNAL_SERVER_ERROR');

    await inventoryPage.addBackpackDirectly();
    expect(await inventoryPage.getCartCount()).toBe('1');

    await testInfo.attach('network-error-injection.json', {
      body: JSON.stringify(
        {
          blockedImageCount: blockedImages.length,
          sampleBlockedImages: blockedImages.slice(0, 5),
          simulatedApiError: apiResult,
        },
        null,
        2
      ),
      contentType: 'application/json',
    });
  });
});