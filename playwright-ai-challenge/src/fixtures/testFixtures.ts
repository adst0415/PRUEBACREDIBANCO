import { test as base, expect } from '@playwright/test';
import { AIClient } from '../ai/aiClient';
import { CheckoutCustomerData, generateCheckoutData } from '../ai/dataGenerator';
import { SemanticAssertionResult, expectAI } from '../ai/semanticAssertions';
import { CheckoutPage } from '../pages/CheckoutPage';
import { InventoryPage } from '../pages/InventoryPage';

export interface CustomFixtures {
  aiClient: AIClient;
  inventoryPage: InventoryPage;
  checkoutPage: CheckoutPage;
  expectSemantic: (actualText: string, expectedIntent: string) => Promise<SemanticAssertionResult>;
  generateCustomer: (localeHint?: string) => Promise<CheckoutCustomerData>;
}

export const test = base.extend<CustomFixtures>({
  aiClient: async ({}, use) => {
    await use(new AIClient());
  },

  inventoryPage: async ({ page }, use) => {
    await use(new InventoryPage(page));
  },

  checkoutPage: async ({ page }, use) => {
    await use(new CheckoutPage(page));
  },

  expectSemantic: async ({ aiClient }, use, testInfo) => {
    await use((actualText: string, expectedIntent: string) =>
      expectAI(actualText, expectedIntent, aiClient, testInfo)
    );
  },

  generateCustomer: async ({ aiClient }, use, testInfo) => {
    await use((localeHint?: string) =>
      generateCheckoutData(aiClient, localeHint, testInfo)
    );
  },
});

export { expect };