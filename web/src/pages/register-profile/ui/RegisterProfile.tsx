"use client";

import { useRouter } from "next/navigation";
import { ProfileForm } from "@/features/save-profile";
import { routes, toInAppPath } from "@/shared/config";

export function RegisterProfile({ next }: { next: string | null }) {
  const router = useRouter();
  return <ProfileForm variant="page" onSaved={() => router.replace(toInAppPath(next) ?? routes.home)} />;
}
