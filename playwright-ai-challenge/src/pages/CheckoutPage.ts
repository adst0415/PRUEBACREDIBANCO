import { Page } from '@playwright/test';

export class CheckoutPage {
  constructor(private readonly page: Page) {}

  async startCheckout(): Promise<void> {
    await this.page.locator('[data-test="checkout"]').click();
  }

  async fillCustomerInfo(
    firstName: string,
    lastName: string,
    postalCode: string
  ): Promise<void> {
    await this.page.locator('[data-test="firstName"]').fill(firstName);
    await this.page.locator('[data-test="lastName"]').fill(lastName);
    await this.page.locator('[data-test="postalCode"]').fill(postalCode);
    await this.page.locator('[data-test="continue"]').click();
  }

  async getOrderSummaryTotal(): Promise<string> {
    return (await this.page.locator('.summary_total_label').innerText()).trim();
  }

  async finishOrder(): Promise<void> {
    await this.page.locator('[data-test="finish"]').click();
  }

  async getFullConfirmationMessage(): Promise<string> {
    const header = (await this.page.locator('.complete-header').innerText()).trim();
    const body = (await this.page.locator('.complete-text').innerText()).trim();
    return `${header} - ${body}`;
  }
}