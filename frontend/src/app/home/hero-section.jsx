import { ArrowDown } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';

const heroVideo = Object.values(import.meta.glob('./hero-loop.mp4', {
  eager: true,
  query: '?url',
  import: 'default',
}))[0];

function HeroMotion() {
  const video = useRef(null);
  const [enabled, setEnabled] = useState(false);
  const [playing, setPlaying] = useState(false);
  const [loaded, setLoaded] = useState(false);

  useEffect(() => {
    if (!heroVideo) return;
    const preference = window.matchMedia('(prefers-reduced-motion: reduce)');
    const update = () => setEnabled(!preference.matches);
    update();
    preference.addEventListener('change', update);
    return () => preference.removeEventListener('change', update);
  }, []);

  if (!enabled) return null;

  return (
    <>
      <video ref={video} src={heroVideo} autoPlay muted loop playsInline aria-hidden="true"
        onPlay={() => setPlaying(true)} onPause={() => setPlaying(false)}
        onLoadedData={() => setLoaded(true)} onError={() => setLoaded(false)}
        className="pointer-events-none absolute inset-0 -z-20 size-full object-cover opacity-25"
      />
      {loaded && (
        <button type="button" className="absolute bottom-12 right-4 z-10 rounded-full bg-brand/90 px-3 py-2 text-xs font-medium text-white"
          onClick={() => {
            if (video.current.paused) video.current.play().catch(() => {});
            else video.current.pause();
          }}
        >{playing ? 'Pause background' : 'Play background'}</button>
      )}
    </>
  );
}

export default function HeroSection() {
  return (
    <section className="relative isolate min-h-[450px] overflow-hidden bg-brand text-white">
      <img className="absolute inset-0 -z-30 size-full object-cover" src="/assets/hero-image-1440.jpeg" alt="" fetchPriority="high" />
      <HeroMotion />
      <div className="absolute inset-0 -z-10 bg-gradient-to-r from-[#102b24]/95 via-[#102b24]/75 to-[#102b24]/20" />
      <div className="container py-20 sm:py-24">
        <p className="mb-5 text-xs font-semibold uppercase tracking-[0.25em] text-[#f5cc9f]">Stays across India</p>
        <h1 className="max-w-2xl font-display text-5xl leading-[0.97] tracking-tight sm:text-7xl">Find your next<br />favourite stay.</h1>
        <p className="mt-6 max-w-md text-base text-white/85 sm:text-lg">From hill towns to city breaks, find a room for wherever you’re headed.</p>
        <a href="#stay-search" className="mt-7 inline-flex items-center gap-2 text-sm font-semibold text-white hover:underline">Find a stay <ArrowDown size={16} /></a>
      </div>
    </section>
  );
}
