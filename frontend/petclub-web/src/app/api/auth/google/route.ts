
import { cookies } from "next/headers";
import { NextResponse } from "next/server";

const COOKIE_NAME = "petclub_access";

export async function POST(request: Request) {
  // Accept login requests only from our own frontend.
  const expectedOrigin = process.env.APP_BASE_URL;

  if (!expectedOrigin) {
    return NextResponse.json(
      { message: "Authentication is not configured." },
      { status: 500 }
    );
  }

  const requestOrigin = request.headers.get("origin");

  if (requestOrigin !== new URL(expectedOrigin).origin) {
    return NextResponse.json(
      { message: "Invalid request origin." },
      { status: 403 }
    );
  }

  // Validate the Google credential supplied by the browser.
  let body: unknown;

  try {
    body = await request.json();
  } catch {
    return NextResponse.json(
      { message: "Invalid request body." },
      { status: 400 }
    );
  }

  const credential =
    typeof body === "object" &&
    body !== null &&
    "credential" in body &&
    typeof body.credential === "string"
      ? body.credential
      : "";

  if (!credential.trim() || credential.length > 10_000) {
    return NextResponse.json(
      { message: "A valid Google credential is required." },
      { status: 400 }
    );
  }

  const apiUrl = process.env.PETCLUB_API_URL;

  if (!apiUrl) {
    return NextResponse.json(
      { message: "Authentication service is not configured." },
      { status: 500 }
    );
  }

  // Exchange the Google credential with our Spring Boot backend.
  let backendResponse: Response;

  try {
    backendResponse = await fetch(
      `${apiUrl.replace(/\/$/, "")}/api/v1/auth/google`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ credential }),
        cache: "no-store",
        redirect: "error",
      }
    );
  } catch {
    return NextResponse.json(
      { message: "Authentication service is unavailable." },
      { status: 503 }
    );
  }

  if (!backendResponse.ok) {
    const status = backendResponse.status;

    const message =
      status === 409
        ? "An account with this email already exists. Use its existing sign-in method."
        : status === 403
          ? "This account cannot sign in."
          : status === 400
            ? "The Google sign-in request was invalid."
            : "Google sign-in failed. Please try again.";

    const safeStatus = [400, 401, 403, 409].includes(status)
      ? status
      : 502;

    return NextResponse.json(
      { message },
      { status: safeStatus }
    );
  }

  // Validate the response before trusting it.
  let result: unknown;

  try {
    result = await backendResponse.json();
  } catch {
    return NextResponse.json(
      { message: "Invalid authentication service response." },
      { status: 502 }
    );
  }

  if (
    typeof result !== "object" ||
    result === null ||
    !("accessToken" in result) ||
    typeof result.accessToken !== "string" ||
    !("tokenType" in result) ||
    result.tokenType !== "Bearer" ||
    !("expiresIn" in result) ||
    typeof result.expiresIn !== "number" ||
    !Number.isSafeInteger(result.expiresIn) ||
    result.expiresIn <= 0
  ) {
    return NextResponse.json(
      { message: "Invalid authentication service response." },
      { status: 502 }
    );
  }

  // Store the petClub JWT in a cookie inaccessible to browser JavaScript.
  const cookieStore = await cookies();

  cookieStore.set(COOKIE_NAME, result.accessToken, {
    httpOnly: true,
    secure: process.env.NODE_ENV === "production",
    sameSite: "lax",
    path: "/",
    maxAge: result.expiresIn,
  });

  // Never return the access token to the browser.
  return NextResponse.json({
    authenticated: true,
    expiresIn: result.expiresIn,
  });
}
