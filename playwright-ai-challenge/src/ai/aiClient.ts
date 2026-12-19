export type AIProvider = 'openai' | 'anthropic' | 'ollama';

export interface AIResponse {
  text: string;
  provider: AIProvider;
  model: string;
  requestPayload: Record<string, unknown>;
  rawResponse: unknown;
}

export class AIClient {
  private readonly provider: AIProvider;
  private readonly apiKey: string;
  private readonly model: string;
  private readonly ollamaBaseUrl: string;

  constructor() {
    this.provider = (process.env.AI_PROVIDER || 'openai').toLowerCase() as AIProvider;
    this.apiKey = process.env.AI_API_KEY || '';
    this.model = process.env.AI_MODEL || this.defaultModel();
    this.ollamaBaseUrl = (process.env.OLLAMA_BASE_URL || 'http://localhost:11434').replace(/\/$/, '');
  }

  private defaultModel(): string {
    if (this.provider === 'anthropic') return 'claude-haiku-4-5';
    if (this.provider === 'ollama') return 'qwen2.5:3b';
    return 'gpt-4o-mini';
  }

  async complete(systemPrompt: string, userPrompt: string, jsonMode = false): Promise<AIResponse> {
    if (this.provider !== 'ollama' && (!this.apiKey || this.apiKey === 'tu_api_key_aqui')) {
      throw new Error(
        `Falta configurar AI_API_KEY real en .env para el proveedor "${this.provider}". ` +
        `Tambien puedes cambiar AI_PROVIDER=ollama si tienes Ollama corriendo localmente.`
      );
    }

    const start = Date.now();
    console.log(`[AI] Consultando ${this.provider} (${this.model}) | prompt=${userPrompt.length} chars | json=${jsonMode}`);

    if (this.provider === 'openai') {
      const requestPayload: Record<string, unknown> = {
        model: this.model,
        temperature: 0,
        messages: [
          { role: 'system', content: systemPrompt },
          { role: 'user', content: userPrompt },
        ],
      };
      if (jsonMode) {
        requestPayload.response_format = { type: 'json_object' };
      }

      const res = await fetch('https://api.openai.com/v1/chat/completions', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${this.apiKey}`,
        },
        body: JSON.stringify(requestPayload),
        signal: AbortSignal.timeout(60_000),
      });

      const rawResponse = await res.json();
      if (!res.ok) {
        throw new Error(`Error OpenAI (${res.status}): ${JSON.stringify(rawResponse)}`);
      }
      const text = (rawResponse as { choices?: { message?: { content?: string } }[] })
        .choices?.[0]?.message?.content?.trim() || '';
      console.log(`[AI] Respuesta de openai recibida en ${((Date.now() - start) / 1000).toFixed(1)}s`);
      return { text, provider: this.provider, model: this.model, requestPayload, rawResponse };
    }

    if (this.provider === 'anthropic') {
      const requestPayload = {
        model: this.model,
        max_tokens: 512,
        system: systemPrompt,
        messages: [{ role: 'user', content: userPrompt }],
      };

      const res = await fetch('https://api.anthropic.com/v1/messages', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'x-api-key': this.apiKey,
          'anthropic-version': '2023-06-01',
        },
        body: JSON.stringify(requestPayload),
        signal: AbortSignal.timeout(60_000),
      });

      const rawResponse = await res.json();
      if (!res.ok) {
        throw new Error(`Error Anthropic (${res.status}): ${JSON.stringify(rawResponse)}`);
      }
      const text = (rawResponse as { content?: { text?: string }[] })
        .content?.[0]?.text?.trim() || '';
      console.log(`[AI] Respuesta de anthropic recibida en ${((Date.now() - start) / 1000).toFixed(1)}s`);
      return { text, provider: this.provider, model: this.model, requestPayload, rawResponse };
    }

    if (this.provider === 'ollama') {
      const requestPayload: Record<string, unknown> = {
        model: this.model,
        system: systemPrompt,
        prompt: userPrompt,
        stream: false,
        keep_alive: '10m',
        options: {
          temperature: 0,
          num_ctx: 2048,
          num_predict: 256,
        },
      };
      if (jsonMode) {
        requestPayload.format = 'json';
      }

      const res = await fetch(`${this.ollamaBaseUrl}/api/generate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(requestPayload),
        signal: AbortSignal.timeout(90_000),
      });

      const rawResponse = await res.json();
      if (!res.ok) {
        throw new Error(`Error Ollama (${res.status}): ${JSON.stringify(rawResponse)}`);
      }
      const text = (rawResponse as { response?: string }).response?.trim() || '';
      console.log(`[AI] Respuesta de ollama recibida en ${((Date.now() - start) / 1000).toFixed(1)}s`);
      return { text, provider: this.provider, model: this.model, requestPayload, rawResponse };
    }

    throw new Error(`AI_PROVIDER no soportado: ${this.provider}`);
  }
}

export function extractJsonFromText<T>(text: string): T {
  const cleaned = text
    .replace(/^```json\s*/i, '')
    .replace(/^```\s*/i, '')
    .replace(/\s*```$/i, '')
    .trim();
  const start = cleaned.indexOf('{');
  const end = cleaned.lastIndexOf('}');
  const jsonSlice = start !== -1 && end !== -1 && end > start
    ? cleaned.slice(start, end + 1)
    : cleaned;
  return JSON.parse(jsonSlice) as T;
}