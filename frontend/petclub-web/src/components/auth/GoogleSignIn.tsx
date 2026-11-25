
"use client";

import Script from "next/script";
import { useEffect, useRef, useState } from "react";

interface GoogleCredentialResponse {
  credential: string;
}

interface GoogleButtonOptions {
  theme: "outline";
  size: "large";
  text: "signin_with";
  shape: "rectangular";
  width: number;
}

interface GoogleIdentityServices {
  initialize: (options: {
    client_id: string;
    callback: (response: GoogleCredentialResponse) => void;
  }) => void;
  renderButton: (
    parent: HTMLElement,
    options: GoogleButtonOptions
  ) => void;
}

declare global {
  interface Window {
    google?: {
      accounts: {
        id: GoogleIdentityServices;
      };
    };
  }
}

export default function GoogleSignIn() {
  const buttonRef = useRef<HTMLDivElement>(null);

  const [scriptLoaded, setScriptLoaded] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [authenticated, setAuthenticated] = useState(false);

  useEffect(() => {
    if (!scriptLoaded || !buttonRef.current) {
      return;
    }

    const clientId = process.env.NEXT_PUBLIC_GOOGLE_CLIENT_ID;

    if (!clientId) {
      setError("Google sign-in is not configured.");
      return;
    }

    if (!window.google) {
      setError("Unable to load Google sign-in. Please refresh the page.");
      return;
    }

    window.google.accounts.id.initialize({
      client_id: clientId,

      callback: async (response) => {
        setLoading(true);
        setError("");

        try {
          const result = await fetch("/api/auth/google", {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
            },
            body: JSON.stringify({
              credential: response.credential,
            }),
          });

          const data = await result.json();

          if (!result.ok) {
            throw new Error(
              data.message || "Google sign-in failed. Please try again."
            );
          }

          setAuthenticated(true);
        } catch (err) {
          setError(
            err instanceof Error
              ? err.message
              : "Something went wrong. Please try again."
          );
        } finally {
          setLoading(false);
        }
      },
    });

    window.google.accounts.id.renderButton(buttonRef.current, {
      theme: "outline",
      size: "large",
      text: "signin_with",
      shape: "rectangular",
      width: 320,
    });
  }, [scriptLoaded]);

  return (
    <div className="w-full">
      <Script
        src="https://accounts.google.com/gsi/client"
        strategy="afterInteractive"
        onLoad={() => setScriptLoaded(true)}
        onError={() =>
          setError("Unable to load Google sign-in. Please try again.")
        }
      />

      {authenticated ? (
        <div className="rounded-xl bg-green-50 p-4 text-center text-sm font-medium text-green-800">
          You are successfully signed in to petClub!
        </div>
      ) : (
        <>
          <div
            ref={buttonRef}
            className="flex min-h-11 w-full justify-center"
          />

          {loading && (
            <p className="mt-4 text-center text-sm text-[#587263]">
              Signing you in...
            </p>
          )}

          {error && (
            <p
              role="alert"
              className="mt-4 text-center text-sm text-red-600"
            >
              {error}
            </p>
          )}
        </>
      )}
    </div>
  );
}
