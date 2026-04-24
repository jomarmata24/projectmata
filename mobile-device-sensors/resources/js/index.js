const baseUrl = '/_native/api/call';

function debugLog(...args) {
    console.log('[DEVICE-SENSORS]', ...args);
}

async function bridgeCall(method, params = {}) {
    const response = await fetch(baseUrl, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json',
            'X-Requested-With': 'XMLHttpRequest',
        },
        body: JSON.stringify({
            method,
            params,
        }),
    });

    let data = null;

    try {
        data = await response.json();
    } catch (error) {
        throw new Error(`Native bridge returned invalid JSON for ${method}`);
    }

    if (!response.ok) {
        throw new Error(data?.message || `Native bridge error: ${response.status}`);
    }

    return data;
}

export async function getSnapshot() {
    debugLog('getSnapshot called');
    return bridgeCall('DeviceSensors.GetSnapshot', {});
}

export async function isProximityAvailable() {
    debugLog('isProximityAvailable called');
    return bridgeCall('DeviceSensors.IsProximityAvailable', {});
}

export async function requestMotionPermission() {
    debugLog('requestMotionPermission called');
    return bridgeCall('DeviceSensors.RequestMotionPermission', {});
}

const DeviceSensors = {
    GetSnapshot() {
        return getSnapshot();
    },

    IsProximityAvailable() {
        return isProximityAvailable();
    },

    RequestMotionPermission() {
        return requestMotionPermission();
    },
};

if (typeof window !== 'undefined') {
    window.NativePHP = window.NativePHP || {};
    window.NativePHP.DeviceSensors = DeviceSensors;
    debugLog('window.NativePHP.DeviceSensors registered', window.NativePHP.DeviceSensors);
}

export default DeviceSensors;
