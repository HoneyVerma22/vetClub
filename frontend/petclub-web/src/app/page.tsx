import GoogleSignIn from "@/components/auth/GoogleSignIn";

export default function Home() {
  return (
    <main className="flex min-h-screen items-center justify-center bg-[#f5f8f6] px-6 py-12">
      <div className="grid w-full max-w-5xl overflow-hidden rounded-3xl bg-white shadow-xl md:grid-cols-2">
        {/* Welcome panel */}
        <section className="flex flex-col justify-center bg-[#eaf4ee] px-10 py-14 md:px-14">
          <div className="mb-12">
            <span className="text-3xl font-bold tracking-tight text-[#176b45]">
              petClub<span className="text-[#f0a44b]">.</span>
            </span>
          </div>

          <p className="mb-4 text-sm font-semibold uppercase tracking-[0.2em] text-[#39815c]">
            Better care, happier pets
          </p>

          <h1 className="mb-6 text-4xl font-bold leading-tight tracking-tight text-[#193c2b]">
            Your pet&apos;s health journey starts here.
          </h1>

          <p className="max-w-md text-base leading-7 text-[#587263]">
            One place for pet profiles, veterinary care, appointments, and
            health records. Everything your pet needs, all together.
          </p>

          <div className="mt-12 rounded-2xl border border-[#d5e7da] bg-white/70 p-5">
            <p className="text-sm font-medium leading-6 text-[#426450]">
              Because every pet deserves thoughtful care and every pet parent
              deserves peace of mind.
            </p>
          </div>
        </section>

        {/* Sign-in panel */}
        <section className="flex flex-col justify-center px-8 py-14 sm:px-12 md:px-14">
          <div className="mx-auto w-full max-w-sm">
            <p className="mb-3 text-sm font-semibold text-[#39815c]">
              WELCOME TO PETCLUB
            </p>

            <h2 className="mb-3 text-3xl font-bold tracking-tight text-[#193c2b]">
              Welcome back
            </h2>

            <p className="mb-9 text-sm leading-6 text-[#718078]">
              Sign in with your Google account to continue to petClub.
            </p>

            <GoogleSignIn />

            <p className="mt-8 text-center text-xs leading-5 text-[#89958e]">
              By continuing, you agree to use petClub responsibly and protect
              the privacy of your account.
            </p>
          </div>
        </section>
      </div>
    </main>
  );
}