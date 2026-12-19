import { chromium } from '@playwright/test';
import dotenv from 'dotenv';
import path from 'path';

dotenv.config();

async function globalSetup() {
  const baseURL = process.env.BASE_URL || 'https://www.saucedemo.com';
  const username = process.env.SAUCE_USER || 'standard_user';
  const password = process.env.SAUCE_PASS || 'secret_sauce';

  const browser = await chromium.launch();
  const context = await browser.newContext();
  const page = await context.newPage();

  await page.goto(baseURL);
  await page.locator('[data-test="username"]').fill(username);
  await page.locator('[data-test="password"]').fill(password);
  await page.locator('[data-test="login-button"]').click();
  await page.waitForURL('**/inventory.html');

  const storagePath = path.resolve(process.cwd(), 'storageState.json');
  await context.storageState({ path: storagePath });
  await browser.close();

  console.log(`[GlobalSetup] Estado de sesion guardado en ${storagePath}`);
}

export default globalSetup;