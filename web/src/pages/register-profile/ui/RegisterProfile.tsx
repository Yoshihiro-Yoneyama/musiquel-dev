"use client";

import { useRouter } from "next/navigation";
import { ProfileForm } from "@/features/save-profile";
import { routes, toInAppPath } from "@/shared/config";

export function RegisterProfile() {
  const router = useRouter();

  function goNext() {
    const next = new URLSearchParams(window.location.search).get("next");
    router.replace(toInAppPath(next) ?? routes.home);
  }

  return <ProfileForm variant="page" onSaved={goNext} />;
}
