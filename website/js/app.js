(() => {
  'use strict';

  const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  const touch = window.matchMedia('(hover: none), (pointer: coarse)').matches;
  const root = document.documentElement;
  if (reduced) root.classList.add('reduced');

  const SERVER_IP = 'tournament.octadevs.fun';
  const EVENT_ISO = '2026-12-14T10:00:00+05:30';

  /* --------------------------------------------------------------------------
     1. Word-by-Word Manifesto Setup
     -------------------------------------------------------------------------- */
  const manifestoEl = document.querySelector('[data-word-reveal]');
  let manifestoWords = [];
  if (manifestoEl) {
    const raw = manifestoEl.textContent.trim();
    manifestoEl.setAttribute('aria-label', raw);
    manifestoEl.textContent = '';
    manifestoWords = raw.split(/\s+/).map((w) => {
      const span = document.createElement('span');
      span.className = 'm-word';
      span.setAttribute('aria-hidden', 'true');
      span.textContent = w;
      manifestoEl.append(span, document.createTextNode(' '));
      return span;
    });
  }

  /* --------------------------------------------------------------------------
     2. Single rAF Scroll Engine (--scroll-p, Horizontal Track, Manifesto)
     -------------------------------------------------------------------------- */
  const state = { target: window.scrollY, smooth: window.scrollY, max: 1 };
  const header = document.querySelector('[data-header]');
  const pinSection = document.querySelector('.rounds-section[data-pin]');
  const pinTrack = pinSection ? pinSection.querySelector('[data-pin-track]') : null;
  const pinBar = pinSection ? pinSection.querySelector('[data-pin-bar]') : null;
  const manifestoSection = document.querySelector('[data-manifesto]');
  const stepItems = [...document.querySelectorAll('[data-step]')];

  function measure() {
    state.max = Math.max(1, root.scrollHeight - window.innerHeight);
  }
  window.addEventListener('resize', measure, { passive: true });
  window.addEventListener('scroll', () => { state.target = window.scrollY; }, { passive: true });
  measure();

  function updateManifesto() {
    if (!manifestoSection || !manifestoWords.length) return;
    const r = manifestoSection.getBoundingClientRect();
    const start = window.innerHeight * 0.85;
    const end = window.innerHeight * 0.25;
    const p = Math.min(1, Math.max(0, (start - r.top) / (start - end + r.height * 0.4)));
    const litCount = Math.floor(p * manifestoWords.length);
    manifestoWords.forEach((w, i) => w.classList.toggle('lit', i <= litCount));
  }

  function updateHorizontalPin() {
    if (!pinSection || !pinTrack) return;
    if (touch || window.innerWidth <= 900) {
      pinTrack.style.transform = '';
      return;
    }
    const r = pinSection.getBoundingClientRect();
    if (r.bottom < 0 || r.top > window.innerHeight) return;
    const total = Math.max(1, r.height - window.innerHeight);
    const p = Math.min(1, Math.max(0, -r.top / total));
    const maxShift = Math.max(0, pinTrack.scrollWidth - window.innerWidth + 40);
    pinTrack.style.transform = `translate3d(${-(maxShift * p).toFixed(2)}px, 0, 0)`;
    if (pinBar) {
      pinBar.style.transform = `scaleX(${Math.max(0.08, p).toFixed(4)})`;
    }
  }

  function updateSteps() {
    if (!stepItems.length) return;
    const mid = window.innerHeight * 0.62;
    stepItems.forEach((item) => {
      const r = item.getBoundingClientRect();
      if (r.top < mid) item.classList.add('active');
    });
  }

  function rafLoop() {
    state.smooth += (state.target - state.smooth) * 0.12;
    const p = Math.min(1, Math.max(0, state.smooth / state.max));
    root.style.setProperty('--scroll-p', p.toFixed(4));

    if (header) header.classList.toggle('scrolled', state.smooth > 24);
    updateManifesto();
    updateHorizontalPin();
    updateSteps();

    requestAnimationFrame(rafLoop);
  }

  if (!reduced) {
    requestAnimationFrame(rafLoop);
  } else {
    root.style.setProperty('--scroll-p', '0');
    window.addEventListener('scroll', () => {
      if (header) header.classList.toggle('scrolled', window.scrollY > 24);
    }, { passive: true });
  }

  /* --------------------------------------------------------------------------
     3. IntersectionObserver Reveals & Animated Counters
     -------------------------------------------------------------------------- */
  const revealObserver = new IntersectionObserver((entries) => {
    for (const entry of entries) {
      if (!entry.isIntersecting) continue;
      entry.target.classList.add('in');
      revealObserver.unobserve(entry.target);
    }
  }, { threshold: 0.16, rootMargin: '0px 0px -6% 0px' });

  document.querySelectorAll('[data-reveal]').forEach((el) => revealObserver.observe(el));

  const counterObserver = new IntersectionObserver((entries) => {
    for (const entry of entries) {
      if (!entry.isIntersecting) continue;
      counterObserver.unobserve(entry.target);
      const el = entry.target;
      const target = parseFloat(el.dataset.count);
      if (Number.isNaN(target)) continue;
      if (reduced) {
        el.textContent = Math.round(target).toLocaleString();
        continue;
      }
      const dur = 1200;
      const t0 = performance.now();
      const tick = (now) => {
        const k = Math.min(1, (now - t0) / dur);
        const ease = 1 - Math.pow(1 - k, 4);
        el.textContent = Math.round(target * ease).toLocaleString();
        if (k < 1) requestAnimationFrame(tick);
      };
      requestAnimationFrame(tick);
    }
  }, { threshold: 0.55 });

  document.querySelectorAll('[data-count]').forEach((el) => counterObserver.observe(el));

  /* Active Nav Highlight */
  const navLinks = [...document.querySelectorAll('.nav-link')];
  const sections = navLinks
    .map((a) => document.querySelector(a.getAttribute('href')))
    .filter(Boolean);

  const navObserver = new IntersectionObserver((entries) => {
    for (const entry of entries) {
      if (!entry.isIntersecting) continue;
      const id = `#${entry.target.id}`;
      navLinks.forEach((l) => l.classList.toggle('active', l.getAttribute('href') === id));
    }
  }, { threshold: 0.35 });

  sections.forEach((s) => navObserver.observe(s));

  /* --------------------------------------------------------------------------
     4. Live Countdown to 14/12/26 10:00 AM
     -------------------------------------------------------------------------- */
  const cdDays = document.getElementById('cd-days');
  const cdHours = document.getElementById('cd-hours');
  const cdMins = document.getElementById('cd-mins');
  const cdSecs = document.getElementById('cd-secs');
  const targetTime = new Date(EVENT_ISO).getTime();

  function pad(n) {
    return String(Math.max(0, n)).padStart(2, '0');
  }

  function updateCountdown() {
    if (!cdDays) return;
    const diff = targetTime - Date.now();
    if (diff <= 0) {
      cdDays.textContent = '00';
      cdHours.textContent = '00';
      cdMins.textContent = '00';
      cdSecs.textContent = '00';
      const tag = document.querySelector('.tag-live');
      if (tag) tag.textContent = 'TOURNAMENT LIVE NOW';
      return;
    }
    const days = Math.floor(diff / 86400000);
    const hours = Math.floor((diff % 86400000) / 3600000);
    const mins = Math.floor((diff % 3600000) / 60000);
    const secs = Math.floor((diff % 60000) / 1000);

    cdDays.textContent = pad(days);
    cdHours.textContent = pad(hours);
    cdMins.textContent = pad(mins);
    cdSecs.textContent = pad(secs);
  }

  updateCountdown();
  setInterval(updateCountdown, 1000);

  /* --------------------------------------------------------------------------
     5. Clipboard Copy & Toast Feedback
     -------------------------------------------------------------------------- */
  const toast = document.getElementById('toast');
  const toastMsg = document.getElementById('toast-msg');
  let toastTimer = null;

  function showToast(message) {
    if (!toast || !toastMsg) return;
    toastMsg.textContent = message;
    toast.hidden = false;
    requestAnimationFrame(() => toast.classList.add('show'));
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
      toast.classList.remove('show');
      setTimeout(() => { toast.hidden = true; }, 220);
    }, 2400);
  }

  async function copyText(text, label) {
    try {
      await navigator.clipboard.writeText(text);
    } catch {
      const ta = document.createElement('textarea');
      ta.value = text;
      ta.style.position = 'fixed';
      ta.style.opacity = '0';
      document.body.appendChild(ta);
      ta.select();
      document.execCommand('copy');
      ta.remove();
    }
    showToast(label);
  }

  document.querySelectorAll('[data-copy-ip]').forEach((btn) => {
    btn.addEventListener('click', () => {
      copyText(SERVER_IP, `Copied IP: ${SERVER_IP}`);
    });
  });

  document.querySelectorAll('[data-copy-cmd]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const cmd = btn.getAttribute('data-copy-cmd');
      if (cmd) copyText(cmd, `Copied command: ${cmd.trim()}`);
    });
  });

  /* --------------------------------------------------------------------------
     6. Magnetic Buttons & Cursor Glow (Desktop Fine-Pointer Only)
     -------------------------------------------------------------------------- */
  if (!touch && !reduced) {
    document.querySelectorAll('[data-magnetic]').forEach((btn) => {
      btn.addEventListener('mousemove', (e) => {
        const r = btn.getBoundingClientRect();
        const x = (e.clientX - r.left - r.width / 2) * 0.25;
        const y = (e.clientY - r.top - r.height / 2) * 0.25;
        btn.style.transform = `translate3d(${x.toFixed(1)}px, ${y.toFixed(1)}px, 0)`;
      });
      btn.addEventListener('mouseleave', () => {
        btn.style.transform = '';
      });
    });

    const glow = document.querySelector('.cursor-glow');
    if (glow) {
      let gx = -500, gy = -500;
      window.addEventListener('mousemove', (e) => {
        gx = e.clientX;
        gy = e.clientY;
        glow.style.transform = `translate3d(${gx}px, ${gy}px, 0)`;
      }, { passive: true });
    }
  }

  /* --------------------------------------------------------------------------
     7. Round Detail Modal
     -------------------------------------------------------------------------- */
  const ROUND_DETAILS = {
    1: {
      badge: 'ROUND 01 • TIME TRIAL',
      title: 'Parkour Qualification',
      desc: 'All 50 participants race across custom parkour courses. Falling drops you into a safe retry pit—climb back up and finish before the round timer expires to qualify.',
      scoring: 'COMPLETION TIME',
      maps: 'Spiral, Nether Run'
    },
    2: {
      badge: 'ROUND 02 • SURVIVAL',
      title: 'Spleef',
      desc: 'Equipped with efficiency shovels and snowballs, destroy blocks beneath opponents across multi-layered collapsing floors. Last players standing earn top points.',
      scoring: 'SURVIVAL ORDER',
      maps: 'Ice Arena, Lava Pit'
    },
    3: {
      badge: 'ROUND 03 • REFLEX',
      title: 'Block Party',
      desc: 'Watch the color cue in your hotbar and chat, then sprint onto the matching floor tile before the rest of the grid disappears beneath your feet.',
      scoring: 'LAST STANDING',
      maps: 'Block Party Grid'
    },
    4: {
      badge: 'ROUND 04 • LAST STANDING',
      title: 'Survival Games',
      desc: 'Loot scattered supply chests across sprawling arenas while a shrinking world border forces high-stakes encounters.',
      scoring: 'PLACEMENT + KILLS',
      maps: 'Forest Ruins, Desert Outpost'
    },
    5: {
      badge: 'ROUND 05 • POINTS CONTROL',
      title: 'King of the Hill',
      desc: 'Fight for control of the elevated capture zone. Holding the hill ticks points every second—defend your position until the timer runs out.',
      scoring: 'CAPTURE POINTS',
      maps: 'Temple, Volcano'
    },
    6: {
      badge: 'ROUND 06 • 1V1 NETHERITE',
      title: 'Duel Bracket',
      desc: 'Equal Netherite armor, swords, golden apples, and shields across parallel arenas. Odd player counts trigger a fair, one-time random BYE system.',
      scoring: '1V1 ELIMINATION',
      maps: 'Colosseum, Sky Platform'
    },
    7: {
      badge: 'ROUND 07 • GRAND FINAL',
      title: 'End War',
      desc: 'The championship showdown at the End Citadel. Battle over the Dragon Egg objective to decide the official OCTA TOURNAMENT Champion.',
      scoring: 'OBJECTIVE / BO3',
      maps: 'End Citadel'
    }
  };

  const modal = document.getElementById('round-modal');
  const modalBadge = document.getElementById('modal-badge');
  const modalTitle = document.getElementById('modal-title');
  const modalDesc = document.getElementById('modal-desc');
  const modalScoring = document.getElementById('modal-scoring');
  const modalMaps = document.getElementById('modal-maps');
  let lastTrigger = null;

  function openModal(roundId, trigger) {
    const data = ROUND_DETAILS[roundId];
    if (!modal || !data) return;
    lastTrigger = trigger || null;
    modalBadge.textContent = data.badge;
    modalTitle.textContent = data.title;
    modalDesc.textContent = data.desc;
    modalScoring.textContent = data.scoring;
    modalMaps.textContent = data.maps;

    modal.hidden = false;
    modal.setAttribute('aria-hidden', 'false');
    requestAnimationFrame(() => modal.classList.add('open'));
    const closeBtn = modal.querySelector('[data-modal-close].modal-close');
    if (closeBtn) closeBtn.focus();
  }

  function closeModal() {
    if (!modal || modal.hidden) return;
    modal.classList.remove('open');
    modal.setAttribute('aria-hidden', 'true');
    setTimeout(() => { modal.hidden = true; }, 220);
    if (lastTrigger) lastTrigger.focus();
  }

  document.querySelectorAll('.round-card[data-round]').forEach((card) => {
    const id = card.getAttribute('data-round');
    card.addEventListener('click', () => openModal(id, card));
    card.addEventListener('keydown', (e) => {
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault();
        openModal(id, card);
      }
    });
  });

  document.querySelectorAll('[data-modal-close]').forEach((el) => {
    el.addEventListener('click', closeModal);
  });

  /* --------------------------------------------------------------------------
     8. Mobile Drawer
     -------------------------------------------------------------------------- */
  const drawer = document.getElementById('mobile-drawer');
  const openDrawerBtn = document.querySelector('[data-menu-open]');

  function openDrawer() {
    if (!drawer) return;
    drawer.hidden = false;
    drawer.setAttribute('aria-hidden', 'false');
    if (openDrawerBtn) openDrawerBtn.setAttribute('aria-expanded', 'true');
    requestAnimationFrame(() => drawer.classList.add('open'));
    const closeBtn = drawer.querySelector('.drawer-close');
    if (closeBtn) closeBtn.focus();
  }

  function closeDrawer() {
    if (!drawer || drawer.hidden) return;
    drawer.classList.remove('open');
    drawer.setAttribute('aria-hidden', 'true');
    if (openDrawerBtn) {
      openDrawerBtn.setAttribute('aria-expanded', 'false');
      openDrawerBtn.focus();
    }
    setTimeout(() => { drawer.hidden = true; }, 280);
  }

  if (openDrawerBtn) openDrawerBtn.addEventListener('click', openDrawer);
  document.querySelectorAll('[data-menu-close]').forEach((el) => {
    el.addEventListener('click', closeDrawer);
  });

  window.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      closeModal();
      closeDrawer();
    }
  });

  /* --------------------------------------------------------------------------
     9. Hero Particle Canvas (Lightweight, Pauses Off-Screen)
     -------------------------------------------------------------------------- */
  const canvas = document.getElementById('hero-canvas');
  if (canvas && !reduced && !touch) {
    const ctx = canvas.getContext('2d');
    const heroEl = document.getElementById('hero');
    let w = 0, h = 0, heroVisible = true;
    const particles = Array.from({ length: 34 }, () => ({
      x: Math.random(),
      y: Math.random(),
      r: Math.random() * 1.6 + 0.6,
      vx: (Math.random() - 0.5) * 0.00025,
      vy: -(Math.random() * 0.00035 + 0.0001),
      a: Math.random() * 0.45 + 0.15
    }));

    const resizeCanvas = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      w = canvas.clientWidth;
      h = canvas.clientHeight;
      canvas.width = w * dpr;
      canvas.height = h * dpr;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };
    resizeCanvas();
    window.addEventListener('resize', resizeCanvas, { passive: true });

    const heroObserver = new IntersectionObserver((entries) => {
      heroVisible = entries[0]?.isIntersecting ?? true;
    }, { threshold: 0.05 });
    if (heroEl) heroObserver.observe(heroEl);

    function drawParticles() {
      if (heroVisible) {
        ctx.clearRect(0, 0, w, h);
        for (const p of particles) {
          p.x += p.vx;
          p.y += p.vy;
          if (p.y < -0.02) p.y = 1.02;
          if (p.x < -0.02) p.x = 1.02;
          if (p.x > 1.02) p.x = -0.02;

          ctx.beginPath();
          ctx.arc(p.x * w, p.y * h, p.r, 0, Math.PI * 2);
          ctx.fillStyle = `rgba(0, 229, 255, ${p.a})`;
          ctx.fill();
        }
      }
      requestAnimationFrame(drawParticles);
    }
    requestAnimationFrame(drawParticles);
  }
})();
