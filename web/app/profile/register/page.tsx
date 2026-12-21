import { RegisterProfilePage } from "@/pages/register-profile";

export { metadata } from "@/pages/register-profile";

export default async function Page({ searchParams }: { searchParams: Promise<{ next?: string | string[] }> }) {
  const { next } = await searchParams;
  return <RegisterProfilePage next={typeof next === "string" ? next : null} />;
}
