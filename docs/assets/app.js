(function () {
  // Interactive screenshot lightbox
  const lightbox = document.getElementById('lightbox');
  const lightboxImg = document.getElementById('lightbox-img');
  const closeBtn = document.getElementById('lightbox-close');

  if (lightbox && lightboxImg) {
    document.querySelectorAll('[data-lightbox]').forEach((card) => {
      card.addEventListener('click', () => {
        const src = card.getAttribute('data-lightbox');
        const alt = card.getAttribute('data-alt') || '';
        lightboxImg.src = src;
        lightboxImg.alt = alt;
        lightbox.classList.add('open');
        lightbox.setAttribute('aria-hidden', 'false');
      });
    });

    const close = () => {
      lightbox.classList.remove('open');
      lightbox.setAttribute('aria-hidden', 'true');
      lightboxImg.removeAttribute('src');
    };

    if (closeBtn) closeBtn.addEventListener('click', close);
    lightbox.addEventListener('click', (e) => {
      if (e.target === lightbox) close();
    });
    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape' && lightbox.classList.contains('open')) close();
    });
  }

  // SHA-256 copy helper
  const copyBtn = document.getElementById('copy-sha');
  if (copyBtn) {
    copyBtn.addEventListener('click', async () => {
      const sha = copyBtn.getAttribute('data-sha') || '';
      const copiedLabel = copyBtn.getAttribute('data-copied') || 'Copied';
      const origLabel = copyBtn.textContent;
      try {
        await navigator.clipboard.writeText(sha);
        copyBtn.textContent = copiedLabel;
        setTimeout(() => { copyBtn.textContent = origLabel; }, 2000);
      } catch (_) {}
    });
  }

  // Click-to-play YouTube embed facade (100/100 Lighthouse + real inline iframe player)
  const ytFacade = document.getElementById('azkari-youtube-facade');
  if (ytFacade) {
    ytFacade.addEventListener('click', () => {
      const vid = ytFacade.getAttribute('data-video-id');
      const title = ytFacade.getAttribute('aria-label') || 'Azkari Video';
      const iframe = document.createElement('iframe');
      iframe.id = 'azkari-youtube-embed';
      iframe.src = `https://www.youtube-nocookie.com/embed/${vid}?autoplay=1&rel=0`;
      iframe.title = title;
      iframe.allow = 'accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share';
      iframe.referrerPolicy = 'strict-origin-when-cross-origin';
      iframe.allowFullscreen = true;
      ytFacade.replaceWith(iframe);
    });
  }
})();
