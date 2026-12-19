import { Locator, Page, TestInfo, errors } from '@playwright/test';
import { AIClient, extractJsonFromText } from './aiClient';

interface HealingDecision {
  selector: string;
  reason?: string;
}

export async function getSanitizedDom(
  page: Page,
  containerSelector = 'body',
  maxChars = 4000,
  elementTagSelector = 'button, a, input, select, textarea'
): Promise<string> {
  const snapshot = await page.evaluate(
    ({ sel, tags }) => {
      const root = document.querySelector(sel) || document.body;
      const items = Array.from(root.querySelectorAll(tags));

      const lines = items.slice(0, 40).map((el) => {
        const tag = el.tagName.toLowerCase();
        const attrs: string[] = [];
        const dataTest = el.getAttribute('data-test');
        if (dataTest) {
          attrs.push(`data-test="${dataTest}"`);
        } else {
          for (const name of ['id', 'name', 'aria-label', 'placeholder', 'type']) {
            const val = el.getAttribute(name);
            if (val) attrs.push(`${name}="${val}"`);
          }
        }
        const text = (el.textContent || '').replace(/\s+/g, ' ').trim().slice(0, 60);

        let card: Element | null = el.parentElement;
        while (card && card !== root && !card.querySelector('[class*="name"], h1, h2, h3, h4, legend')) {
          card = card.parentElement;
        }
        const heading = card && card !== root
          ? card.querySelector('[class*="name"], h1, h2, h3, h4, legend')
          : null;
        const ctx = heading
          ? (heading.textContent || '').replace(/\s+/g, ' ').trim().slice(0, 60)
          : '';

        return `<${tag} ${attrs.join(' ')}${ctx ? ` context="${ctx}"` : ''}>${text}</${tag}>`;
      });

      return lines.join('\n');
    },
    { sel: containerSelector, tags: elementTagSelector }
  );

  return snapshot.slice(0, maxChars);
}

export async function resolveWithSelfHealing(
  page: Page,
  primarySelector: string,
  elementDescription: string,
  aiClient: AIClient,
  testInfo?: TestInfo,
  timeout = 3000,
  containerSelector = 'body',
  elementTagSelector = 'button, a, input, select, textarea'
): Promise<{ locator: Locator; usedSelector: string; healed: boolean }> {
  const primary = page.locator(primarySelector).first();
  try {
    await primary.waitFor({ state: 'visible', timeout });
    return { locator: primary, usedSelector: primarySelector, healed: false };
  } catch (err) {
    const isTimeout = err instanceof errors.TimeoutError || (err as Error)?.name === 'TimeoutError';
    if (!isTimeout) throw err;

    console.log(`[Self-Healing] Timeout en "${primarySelector}". Extrayendo snapshot de "${containerSelector}"...`);
    const domSnapshot = await getSanitizedDom(page, containerSelector, 4000, elementTagSelector);

    const systemPrompt =
      'Eres un experto en automatizacion Playwright. Selecciona el elemento que coincida exactamente con la descripcion y su atributo context. ' +
      'Usa SIEMPRE el atributo data-test en formato [data-test="valor"] cuando este disponible. ' +
      'Responde UNICAMENTE en JSON valido: {"selector": "[data-test=\\"valor\\"]", "reason": "motivo breve"}.';
    const userPrompt =
      `Selector roto: ${primarySelector}\n` +
      `Elemento buscado: ${elementDescription}\n` +
      `Elementos interactivos:\n${domSnapshot}`;

    const aiRes = await aiClient.complete(systemPrompt, userPrompt, true);
    const decision = extractJsonFromText<HealingDecision>(aiRes.text);
    const healedSelector = String(decision.selector || '').trim();

    console.log(`[Self-Healing] Selector sugerido por IA: ${healedSelector} (${decision.reason || 'sin detalle'})`);

    if (testInfo) {
      await testInfo.attach(`self-healing-${elementDescription.replace(/[^a-z0-9]+/gi, '-').toLowerCase()}.json`, {
        body: JSON.stringify(
          {
            originalSelector: primarySelector,
            healedSelector,
            reason: decision.reason || '',
            provider: aiRes.provider,
            model: aiRes.model,
            rawModelText: aiRes.text,
          },
          null,
          2
        ),
        contentType: 'application/json',
      });
    }

    const healedLocator = page.locator(healedSelector).first();
    await healedLocator.waitFor({ state: 'visible', timeout: 5000 });
    return { locator: healedLocator, usedSelector: healedSelector, healed: true };
  }
}