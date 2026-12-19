import { Locator, Page, TestInfo } from '@playwright/test';
import { AIClient } from '../ai/aiClient';
import { resolveWithSelfHealing } from '../ai/selfHealing';

export class InventoryPage {
  private readonly cartLink: Locator;
  private readonly cartBadge: Locator;
  private readonly inventoryList: Locator;

  constructor(private readonly page: Page) {
    this.cartLink = page.locator('.shopping_cart_link');
    this.cartBadge = page.locator('.shopping_cart_badge');
    this.inventoryList = page.locator('.inventory_list');
  }

  async goto(): Promise<void> {
    await this.page.goto('/inventory.html');
    await this.inventoryList.waitFor({ state: 'visible' });
  }

  async addBackpackWithSelfHealing(
    aiClient: AIClient,
    testInfo: TestInfo
  ): Promise<{ usedSelector: string; healed: boolean }> {
    const brokenSelector = '[data-test="add-to-cart-legacy-backpack-btn"]';
    const result = await resolveWithSelfHealing(
      this.page,
      brokenSelector,
      'Boton "Add to cart" cuyo atributo context sea exactamente "Sauce Labs Backpack"',
      aiClient,
      testInfo,
      3000,
      '.inventory_list',
      'button'
    );

    await result.locator.click();
    return { usedSelector: result.usedSelector, healed: result.healed };
  }

  async addBackpackDirectly(): Promise<void> {
    await this.page.locator('[data-test="add-to-cart-sauce-labs-backpack"]').click();
  }

  async getCartCount(): Promise<string> {
    return (await this.cartBadge.innerText()).trim();
  }

  async isCatalogVisible(): Promise<boolean> {
    return this.inventoryList.isVisible();
  }

  async goToCart(): Promise<void> {
    await this.cartLink.click();
  }
}