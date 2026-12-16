const sessionKey = "raidsignup.session";

export function readSession() {
    const storedSession = localStorage.getItem(sessionKey);
    return storedSession ? JSON.parse(storedSession) : null;
}

export function saveSession(session) {
    localStorage.setItem(sessionKey, JSON.stringify(session));
}

export function clearSession() {
    localStorage.removeItem(sessionKey);
}

export async function api(path, options = {}) {
    const headers = new Headers(options.headers);
    const session = readSession();

    if (options.body && !headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
    }

    if (session && session.token && !path.startsWith("/auth/")) {
        headers.set("Authorization", `Bearer ${session.token}`);
    }

    const response = await fetch(path, { ...options, headers });

    if (response.status === 401) {
        clearSession();
        window.dispatchEvent(new Event("auth:logout"));
    }

    if (!response.ok) {
        const message = await response.text();
        throw new Error(message || `A kérés sikertelen (${response.status})`);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}