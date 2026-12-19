import { test, expect } from '../src/fixtures/testFixtures';

test.describe('Flujo E2E de compra en SauceDemo con IA', () => {
  test('completa compra usando self-healing, datos sinteticos y asercion semantica', async ({
    page,
    aiClient,
    inventoryPage,
    checkoutPage,
    generateCustomer,
    expectSemantic,
  }, testInfo) => {
    test.setTimeout(180_000);

    await inventoryPage.goto();
    await expect(page).toHaveURL(/.*inventory\.html/);

    const healingResult = await inventoryPage.addBackpackWithSelfHealing(aiClient, testInfo);
    expect(healingResult.healed).toBe(true);
    expect(await inventoryPage.getCartCount()).toBe('1');

    await inventoryPage.goToCart();
    await checkoutPage.startCheckout();

    const customer = await generateCustomer('Colombia (realistic 6-digit postal code)');
    await checkoutPage.fillCustomerInfo(
      customer.firstName,
      customer.lastName,
      customer.postalCode
    );

    const summaryTotal = await checkoutPage.getOrderSummaryTotal();
    expect(summaryTotal).toContain('$');

    await checkoutPage.finishOrder();
    const confirmationMessage = await checkoutPage.getFullConfirmationMessage();

    const semanticResult = await expectSemantic(
      confirmationMessage,
      'The message thanks the customer and confirms the order has been dispatched.'
    );
    expect(semanticResult.passed).toBe(true);
  });
});