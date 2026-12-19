import { TestInfo, expect } from '@playwright/test';
import { AIClient, extractJsonFromText } from './aiClient';

export type SemanticStatus = 'CONFIRMS' | 'DENIES' | 'UNRELATED';

export interface SemanticAssertionResult {
  status: SemanticStatus;
  summary: string;
  reason: string;
  passed: boolean;
}

export async function expectAI(
  actualText: string,
  expectedIntent: string,
  aiClient: AIClient,
  testInfo?: TestInfo
): Promise<SemanticAssertionResult> {
  const systemPrompt =
    'Focus solely on what the text explicitly states about the claim, ignoring writing style or realism. ' +
    'Return JSON with two keys: status (must be exactly "CONFIRMS", "DENIES", or "UNRELATED") ' +
    'and summary (what the text literally states).';

  const userPrompt = `Claim: ${expectedIntent}\nText: ${actualText}`;

  const aiRes = await aiClient.complete(systemPrompt, userPrompt, true);
  const raw = extractJsonFromText<Record<string, unknown>>(aiRes.text);

  const rawStatus = String(raw.status ?? '').trim().toUpperCase();
  const status: SemanticStatus =
    rawStatus === 'CONFIRMS' || rawStatus === 'DENIES' || rawStatus === 'UNRELATED'
      ? rawStatus
      : 'UNRELATED';
  const summary = String(raw.summary ?? '').trim();
  const passed = status === 'CONFIRMS';

  const result: SemanticAssertionResult = {
    status,
    summary,
    reason: summary,
    passed,
  };

  console.log(`[AI Assert] actual="${actualText}"`);
  console.log(`[AI Assert] status=${status} | passed=${passed} | summary=${summary}`);

  if (testInfo) {
    await testInfo.attach('ai-semantic-assertion.json', {
      body: JSON.stringify(
        {
          actualText,
          expectedIntent,
          provider: aiRes.provider,
          model: aiRes.model,
          requestPayload: aiRes.requestPayload,
          result,
        },
        null,
        2
      ),
      contentType: 'application/json',
    });
  }

  expect(
    result.passed,
    `Fallo asercion semantica (status=${status}): ${summary}`
  ).toBe(true);

  return result;
}