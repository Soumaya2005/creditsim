/*
 * Utilitaires partagés par toutes les pages de CreditSim.
 * Le frontend ne parle qu'à l'API REST du backend (préfixe /api) : en production Nginx relaie
 * /api vers le conteneur backend, en développement c'est dev-server.js. Le navigateur reste donc
 * sur une seule origine et le cookie de session (JSESSIONID) fonctionne sans configuration CORS.
 */
const CreditSim = (() => {

    const DASHBOARDS = {
        CLIENT: '/client/dashboard.html',
        GESTIONNAIRE: '/gestionnaire/dashboard.html',
        ADMIN: '/admin/dashboard.html'
    };

    /** Appel à l'API ; renvoie le JSON (ou null) et lève une Error portant .status si la réponse n'est pas OK. */
    async function api(path, options = {}) {
        const headers = { ...(options.headers || {}) };
        if (options.json !== undefined) {
            headers['Content-Type'] = 'application/json';
            options = { ...options, body: JSON.stringify(options.json) };
        }
        const res = await fetch('/api' + path, { credentials: 'same-origin', ...options, headers });
        if (!res.ok) {
            let message = '';
            try { message = (await res.json()).message || ''; } catch (e) { /* corps vide ou non JSON */ }
            const err = new Error(message || 'Erreur ' + res.status);
            err.status = res.status;
            throw err;
        }
        const text = await res.text();
        return text ? JSON.parse(text) : null;
    }

    /** Vérifie qu'un utilisateur du bon rôle est connecté, sinon redirige. Renvoie l'utilisateur. */
    async function requireRole(role) {
        try {
            const user = await api('/auth/me');
            if (user.role !== role) {
                window.location.replace(DASHBOARDS[user.role] || '/login.html');
                return new Promise(() => {}); // on ne rend rien : la redirection est en cours
            }
            return user;
        } catch (e) {
            window.location.replace('/login.html');
            return new Promise(() => {});
        }
    }

    async function logout() {
        try { await api('/auth/logout', { method: 'POST' }); } catch (e) { /* on retourne au login quoi qu'il arrive */ }
        window.location.href = '/login.html?logout';
    }

    function bindLogout(selector = '#logoutBtn') {
        const btn = document.querySelector(selector);
        if (btn) btn.addEventListener('click', (e) => { e.preventDefault(); logout(); });
    }

    function esc(value) {
        return String(value ?? '').replace(/[&<>"']/g, (c) => (
            { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
    }

    function montant(n) {
        return Math.round(Number(n) || 0).toLocaleString('en-US') + ' DH';
    }

    function date(iso) {
        if (!iso) return '';
        const d = new Date(iso);
        return String(d.getDate()).padStart(2, '0') + '/' + String(d.getMonth() + 1).padStart(2, '0') + '/' + d.getFullYear();
    }

    function abbreviate(text, max) {
        if (!text) return '';
        return text.length > max ? text.substring(0, max - 3) + '...' : text;
    }

    return { api, requireRole, logout, bindLogout, esc, montant, date, abbreviate, DASHBOARDS };
})();
