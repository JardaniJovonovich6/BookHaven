export default function BookHavenBrand({ iconOnly = false }) {
  return (
    <span className="inline-flex min-w-0 items-center gap-2.5">
      <img src="/assets/bookhaven-mark.svg" width="36" height="36" alt={iconOnly ? 'BookHaven' : ''} className="size-9 shrink-0" />
      {!iconOnly && <span className="whitespace-nowrap font-display text-[1.4rem] leading-none tracking-[-0.035em] text-brand">Book<span className="text-primary">Haven</span></span>}
    </span>
  );
}
