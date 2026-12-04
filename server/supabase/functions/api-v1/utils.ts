export type ApiError = {
  code: string;
  message: string;
  details?: Array<{ field: string; reason: string }>;
};

export function json(data: unknown, status = 200, headers: HeadersInit = {}) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Headers": "authorization, apikey, content-type, idempotency-key",
      "Access-Control-Allow-Methods": "GET, POST, PATCH, DELETE, OPTIONS",
      "Content-Type": "application/json",
      ...headers,
    },
  });
}

export function fail(
  status: number,
  code: string,
  message: string,
  details: ApiError["details"] = [],
) {
  return json(
    { error: { code, message, details, requestId: crypto.randomUUID() } },
    status,
    status === 429 ? { "Retry-After": "60" } : {},
  );
}

export function getId(path: string, prefix: string): string | null {
  const match = path.match(new RegExp(`^/${prefix}/([0-9a-fA-F-]{36})$`));
  return match?.[1] ?? null;
}

export async function bodyJson(req: Request) {
  const contentType = req.headers.get("Content-Type") ?? "";
  if (!contentType.toLowerCase().includes("application/json")) {
    return { __invalidContentType: true };
  }

  const raw = await req.text();
  if (raw.length > 16_384) return { __tooLarge: true };

  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function validStoragePath(value: unknown, userId: string): value is string {
  if (typeof value !== "string") return false;

  const escapedUserId = userId.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");

  return new RegExp(
    `^${escapedUserId}/[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}/[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}\\.(jpg|jpeg|png|webp)$`,
    "i",
  ).test(value);
}

export function validUuid(value: unknown): value is string {
  return typeof value === "string" &&
    /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(value);
}

/**
 * Cleans a model answer so only a short single-line task description remains.
 * Returns null when the model produced no usable text.
 */
export function cleanTaskPrompt(value: unknown): string | null {
  if (typeof value !== "string") return null;

  const cleaned = value
    .replace(/```[a-z]*/gi, "")
    .replace(/^["'«»\s]+|["'«»\s]+$/g, "")
    .replace(/\s+/g, " ")
    .trim();

  if (cleaned.length < 10) return null;
  return cleaned.slice(0, 400);
}

/**
 * Counts current and best streaks from a list of ISO dates (YYYY-MM-DD).
 * A streak is a run of consecutive calendar days with at least one success.
 * The current streak stays alive if the last success was today or yesterday.
 */
export function calculateStreaks(
  activityDates: string[],
  today = new Date().toISOString().slice(0, 10),
): { currentStreak: number; bestStreak: number } {
  const uniqueDates = [...new Set(activityDates.filter((date) => /^\d{4}-\d{2}-\d{2}$/.test(date)))]
    .sort();

  if (uniqueDates.length === 0) {
    return { currentStreak: 0, bestStreak: 0 };
  }

  const dayMs = 24 * 60 * 60 * 1000;
  const toUtc = (date: string) => Date.parse(`${date}T00:00:00Z`);

  let bestStreak = 1;
  let run = 1;

  for (let index = 1; index < uniqueDates.length; index += 1) {
    const gap = (toUtc(uniqueDates[index]) - toUtc(uniqueDates[index - 1])) / dayMs;
    if (gap === 1) {
      run += 1;
      bestStreak = Math.max(bestStreak, run);
    } else {
      run = 1;
    }
  }

  const lastDate = uniqueDates[uniqueDates.length - 1];
  const daysSinceLastActivity = (toUtc(today) - toUtc(lastDate)) / dayMs;

  let currentStreak = 0;
  if (daysSinceLastActivity === 0 || daysSinceLastActivity === 1) {
    currentStreak = 1;
    for (let index = uniqueDates.length - 1; index > 0; index -= 1) {
      const gap = (toUtc(uniqueDates[index]) - toUtc(uniqueDates[index - 1])) / dayMs;
      if (gap !== 1) break;
      currentStreak += 1;
    }
  }

  return { currentStreak, bestStreak };
}
