/* Ceylon Guide Hub - UI behaviour (no dependencies) */
document.addEventListener('DOMContentLoaded', function () {
  var $ = function (s, r) { return (r || document).querySelector(s); };
  var $$ = function (s, r) { return Array.prototype.slice.call((r || document).querySelectorAll(s)); };

  /* ---- Confirm destructive actions: <form data-confirm="Are you sure?"> ---- */
  $$('form[data-confirm]').forEach(function (f) {
    f.addEventListener('submit', function (e) {
      if (!window.confirm(f.getAttribute('data-confirm'))) { e.preventDefault(); }
    });
  });

  /* ---- Prevent double submits: show a spinner on the submit button ---- */
  $$('form').forEach(function (f) {
    if ((f.getAttribute('method') || '').toLowerCase() !== 'post') { return; }
    f.addEventListener('submit', function (e) {
      var btn = $('button[type=submit]', f);
      if (!btn) { return; }
      setTimeout(function () {
        if (e.defaultPrevented) { return; }
        btn.classList.add('busy');
        btn.disabled = true;
      }, 0);
    });
  });
  window.addEventListener('pageshow', function () {
    $$('button.busy').forEach(function (b) { b.classList.remove('busy'); b.disabled = false; });
  });

  /* ---- Header: shadow on scroll, mobile menu, current page ---- */
  var header = $('.site-header');
  if (header) {
    var onScroll = function () { header.classList.toggle('scrolled', window.scrollY > 8); };
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
  }
  var toggle = $('#nav-toggle');
  var links = $('#nav-links');
  if (toggle && links) {
    toggle.addEventListener('click', function (e) {
      e.stopPropagation();
      var open = links.classList.toggle('open');
      toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
      toggle.setAttribute('aria-label', open ? 'Close menu' : 'Open menu');
    });
  }
  $$('#nav-links > a').forEach(function (a) {
    var path = a.getAttribute('href').split('?')[0];
    var here = window.location.pathname;
    if (here === path || (path.length > 1 && here.indexOf(path + '/') === 0)) {
      a.setAttribute('aria-current', 'page');
    }
  });
  document.addEventListener('click', function (e) {
    var menu = $('.usermenu[open]');
    if (menu && !menu.contains(e.target)) { menu.removeAttribute('open'); }
    if (links && links.classList.contains('open') && !links.contains(e.target) && e.target !== toggle) {
      links.classList.remove('open');
      toggle.setAttribute('aria-expanded', 'false');
    }
  });
  document.addEventListener('keydown', function (e) {
    if (e.key !== 'Escape') { return; }
    var menu = $('.usermenu[open]');
    if (menu) { menu.removeAttribute('open'); }
    if (links) { links.classList.remove('open'); }
  });

  /* ---- Toasts: close button + auto dismiss ---- */
  $$('.toast').forEach(function (t) {
    var close = document.createElement('button');
    close.type = 'button';
    close.setAttribute('aria-label', 'Dismiss message');
    close.innerHTML = '<i class="ic i-x"></i>';
    t.appendChild(close);
    var dismiss = function () {
      t.classList.add('leaving');
      setTimeout(function () { t.remove(); }, 260);
    };
    close.addEventListener('click', dismiss);
    setTimeout(dismiss, t.classList.contains('error') ? 10000 : 6000);
  });

  /* ---- Password reveal ---- */
  $$('[data-reveal]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var input = document.getElementById(btn.getAttribute('data-reveal'));
      if (!input) { return; }
      var show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      btn.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
      var ic = $('.ic', btn);
      if (ic) { ic.className = 'ic ' + (show ? 'i-eyeoff' : 'i-eye'); }
    });
  });

  /* ---- Booking form: live price + summary ---- */
  var dur = document.getElementById('durationHours');
  var ppl = document.getElementById('numberOfPeople');
  var day = document.getElementById('tourDate');
  var out = document.getElementById('price-estimate');
  if (out) {
    var rate = parseFloat(out.getAttribute('data-rate')) || 0;
    var setText = function (id, v) { var el = document.getElementById(id); if (el) { el.textContent = v; } };
    var update = function () {
      var h = dur ? (parseInt(dur.value, 10) || 0) : 0;
      var p = ppl ? (parseInt(ppl.value, 10) || 0) : 0;
      out.textContent = '$' + (rate * h).toFixed(2);
      setText('sum-hours', h ? h + (h === 1 ? ' hour' : ' hours') : '\u2014');
      setText('sum-people', p ? p + (p === 1 ? ' person' : ' people') : '\u2014');
      if (day && day.value) {
        var d = new Date(day.value + 'T00:00:00');
        setText('sum-date', d.toLocaleDateString('en-GB', { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' }));
      } else { setText('sum-date', '\u2014'); }
    };
    [dur, ppl, day].forEach(function (el) { if (el) { el.addEventListener('input', update); el.addEventListener('change', update); } });
    update();
  }
  if (day) {
    var t = new Date(); t.setDate(t.getDate() + 1);
    day.setAttribute('min', t.toISOString().split('T')[0]);
  }

  /* ---- My bookings: filter tabs with live counts ---- */
  var tabs = document.getElementById('bk-tabs');
  if (tabs) {
    var cards = $$('#bk-list .bk');
    $$('.bk-tab', tabs).forEach(function (tab) {
      var f = tab.getAttribute('data-filter');
      var n = f === 'all' ? cards.length : $$('#bk-list .bk[data-group="' + f + '"]').length;
      $('b', tab).textContent = n;
      tab.addEventListener('click', function () {
        $$('.bk-tab', tabs).forEach(function (x) { x.classList.remove('on'); });
        tab.classList.add('on');
        cards.forEach(function (c) {
          c.style.display = (f === 'all' || c.getAttribute('data-group') === f) ? '' : 'none';
        });
      });
    });
  }

  /* ---- Guide search: collapsible filters on mobile, auto-apply sort ---- */
  var panel = $('details.fpanel');
  if (panel) {
    var wide = window.innerWidth > 1000;
    panel.open = wide;
    window.addEventListener('resize', function () {
      var now = window.innerWidth > 1000;
      if (now !== wide) { wide = now; panel.open = now; }   // only when crossing the breakpoint
    });
  }
  $$('[data-autosubmit]').forEach(function (el) {
    el.addEventListener('change', function () { if (el.form) { el.form.submit(); } });
  });

  /* ---- Admin tables: instant search ---- */
  $$('input[data-table-filter]').forEach(function (input) {
    var table = document.querySelector(input.getAttribute('data-table-filter'));
    if (!table) { return; }
    var rows = $$('tbody tr', table);
    var counter = document.getElementById(input.getAttribute('data-count') || '');
    var noMatch = $('.no-match', table);
    var run = function () {
      var q = input.value.trim().toLowerCase(), shown = 0;
      rows.forEach(function (r) {
        if (r.classList.contains('no-match')) { return; }
        var hit = !q || r.textContent.toLowerCase().indexOf(q) !== -1;
        r.style.display = hit ? '' : 'none';
        if (hit) { shown++; }
      });
      if (counter) { counter.textContent = shown + (shown === 1 ? ' result' : ' results'); }
      if (noMatch) { noMatch.style.display = shown ? 'none' : ''; }
    };
    input.addEventListener('input', run);
    run();
  });

  /* ---- Guide profile form: click a suggestion to add / remove it ---- */
  $$('button[data-add-to]').forEach(function (chip) {
    var input = document.getElementById(chip.getAttribute('data-add-to'));
    if (!input) { return; }
    var parts = function () { return input.value.split(',').map(function (s) { return s.trim(); }).filter(Boolean); };
    var mark = function () {
      var has = parts().some(function (p) { return p.toLowerCase() === chip.textContent.trim().toLowerCase(); });
      chip.classList.toggle('on', has);
      chip.setAttribute('aria-pressed', has ? 'true' : 'false');
    };
    chip.addEventListener('click', function () {
      var val = chip.textContent.trim(), list = parts();
      var idx = list.findIndex(function (p) { return p.toLowerCase() === val.toLowerCase(); });
      if (idx === -1) { list.push(val); } else { list.splice(idx, 1); }
      input.value = list.join(', ');
      mark();
    });
    input.addEventListener('input', mark);
    mark();
  });
});
