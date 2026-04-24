const baseUrl = '/_native/api/call';

async function bridgeCall(method, params = {}) {
    const response = await fetch(baseUrl, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'X-Requested-With': 'XMLHttpRequest',
        },
        body: JSON.stringify({ method, params }),
    });

    const data = await response.json();

    if (!response.ok) {
        throw new Error(data?.message || `Native bridge error: ${response.status}`);
    }

    return data;
}

export async function setItem(key, value) {
    return bridgeCall('SecureStorage.SetItem', { key, value });
}

export async function getItem(key) {
    return bridgeCall('SecureStorage.GetItem', { key });
}

export async function removeItem(key) {
    return bridgeCall('SecureStorage.RemoveItem', { key });
}

export async function clear() {
    return bridgeCall('SecureStorage.Clear', {});
}

const SecureStorage = {
    SetItem({ key, value }) {
        return setItem(key, value);
    },
    GetItem({ key }) {
        return getItem(key);
    },
    RemoveItem({ key }) {
        return removeItem(key);
    },
    Clear() {
        return clear();
    },
};

if (typeof window !== 'undefined') {
    window.NativePHP = window.NativePHP || {};
    window.NativePHP.SecureStorage = SecureStorage;
}

export default SecureStorage;