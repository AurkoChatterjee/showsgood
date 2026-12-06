// Shared helpers for every page: API calls, login state, header and footer.
const SG = (() => {
  const T = 'sg_token', U = 'sg_user', C = 'sg_city';

  const token = () => localStorage.getItem(T);
  const user = () => { try { return JSON.parse(localStorage.getItem(U)); } catch { return null; } };
  const setAuth = a => {
    localStorage.setItem(T, a.token);
    localStorage.setItem(U, JSON.stringify({ name: a.name, email: a.email, role: a.role }));
  };
  const logout = () => { localStorage.removeItem(T); localStorage.removeItem(U); };
  const city = () => localStorage.getItem(C) || '';
  const setCity = c => localStorage.setItem(C, c);

  async function api(path, method = 'GET', body) {
    const headers = { 'Content-Type': 'application/json' };
    if (token()) headers.Authorization = 'Bearer ' + token();
    const res = await fetch('/api' + path, { method, headers, body: body ? JSON.stringify(body) : undefined });
    const data = await res.json().catch(() => null);
    if (res.status === 401 && token()) { logout(); location.href = 'login.html'; return; }
    if (!res.ok) throw new Error((data && data.error) || 'Something went wrong. Try again.');
    return data;
  }

  const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const money = n => '\u20B9' + Number(n).toLocaleString('en-IN');
  const date = iso => new Date(iso).toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric', month: 'short' });
  const time = iso => new Date(iso).toLocaleTimeString('en-IN', { hour: 'numeric', minute: '2-digit' });

  // Posters are generated from the title and id, so seed data needs no image files.
  function posterStyle(e) {
    if (e.imageUrl) {
      const u = encodeURI(e.imageUrl).replace(/'/g, '%27');
      return `background:linear-gradient(transparent 50%,rgba(10,6,24,.88)),url('${u}') center/cover`;
    }
    const h = 252 + ((e.id * 53) % 78);
    return `background:linear-gradient(160deg,hsl(${h} 68% 44%),hsl(${h + 28} 62% 17%))`;
  }

  function nav(active) {
    const u = user();
    document.getElementById('nav').innerHTML = `
      <div class="wrap bar">
        <a class="brand" href="index.html">shows<b>good</b></a>
        <nav class="links">
          <a href="index.html?type=MOVIE" class="${active === 'movies' ? 'on' : ''}">Movies</a>
          <a href="index.html?type=CONCERT" class="${active === 'concerts' ? 'on' : ''}">Concerts</a>
          ${u ? `<a href="bookings.html" class="${active === 'tickets' ? 'on' : ''}">My tickets</a>` : ''}
          ${u && u.role === 'ADMIN' ? `<a href="admin.html" class="${active === 'admin' ? 'on' : ''}">Admin</a>` : ''}
        </nav>
        <div class="who">${u
          ? `<span>${esc(u.name)}</span><button class="btn small ghost" id="logoutBtn">Log out</button>`
          : `<a class="btn small" href="login.html">Log in</a>`}</div>
      </div>`;
    const b = document.getElementById('logoutBtn');
    if (b) b.onclick = () => { logout(); location.href = 'index.html'; };
  }

  function footer() {
    document.getElementById('foot').innerHTML = `
      <div class="wrap">
        <span>Created by Aurko Chatterjee</span>
        <span>
          <a href="https://www.linkedin.com/in/aurko-chatterjee-083717288" target="_blank" rel="noopener">LinkedIn</a>
          &nbsp;&nbsp;<a href="https://github.com/AurkoChatterjee" target="_blank" rel="noopener">GitHub</a>
          &nbsp;&nbsp;<a href="creator.html">About the creator</a>
        </span>
      </div>`;
  }

  function toast(msg, isErr) {
    const t = document.createElement('div');
    t.className = 'toast' + (isErr ? ' err' : '');
    t.textContent = msg;
    document.body.appendChild(t);
    setTimeout(() => t.remove(), 3600);
  }

  async function citySelect(el, allLabel) {
    const cities = await api('/cities');
    el.innerHTML = (allLabel ? `<option value="">${allLabel}</option>` : '') +
      cities.map(c => `<option>${esc(c)}</option>`).join('');
    el.value = city();
    if (el.value !== city()) el.value = '';
    el.addEventListener('change', () => setCity(el.value));
  }

  return { token, user, setAuth, logout, city, setCity, api, esc, money, date, time, posterStyle, nav, footer, toast, citySelect };
})();
