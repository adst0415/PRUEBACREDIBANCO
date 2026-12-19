import { TestInfo } from '@playwright/test';
import { AIClient, extractJsonFromText } from './aiClient';

export interface CheckoutCustomerData {
  firstName: string;
  lastName: string;
  postalCode: string;
  deliveryNote: string;
}

export async function generateCheckoutData(
  aiClient: AIClient,
  localeHint = 'Colombia (direccion o codigo postal realista de 6 digitos)',
  testInfo?: TestInfo
): Promise<CheckoutCustomerData> {
  const systemPrompt =
    'Genera datos sinteticos realistas y variados para pruebas de checkout e-commerce. ' +
    'Responde UNICAMENTE en JSON valido con estas claves exactas de tipo string: ' +
    '{"firstName": "string", "lastName": "string", "postalCode": "string", "deliveryNote": "string"}.';

  const userPrompt = `Perfil requerido: cliente comprando desde ${localeHint}.`;
  const aiRes = await aiClient.complete(systemPrompt, userPrompt, true);
  const raw = extractJsonFromText<Record<string, unknown>>(aiRes.text);

  const data: CheckoutCustomerData = {
    firstName: String(raw.firstName ?? '').trim(),
    lastName: String(raw.lastName ?? '').trim(),
    postalCode: String(raw.postalCode ?? '').trim(),
    deliveryNote: String(raw.deliveryNote ?? '').trim(),
  };

  if (!data.firstName || !data.lastName || !data.postalCode) {
    throw new Error(`Datos sinteticos incompletos devueltos por IA: ${aiRes.text}`);
  }
  console.log(`[AI Data] ${data.firstName} ${data.lastName} | CP=${data.postalCode}`);

  if (testInfo) {
    await testInfo.attach('ai-synthetic-checkout-data.json', {
      body: JSON.stringify(
        {
          localeHint,
          provider: aiRes.provider,
          model: aiRes.model,
          generatedData: data,
        },
        null,
        2
      ),
      contentType: 'application/json',
    });
  }

  return data;
}