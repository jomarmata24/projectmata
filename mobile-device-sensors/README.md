# Projectmata Mobile Device Sensors

Local NativePHP plugin package for:

- motion snapshot detection
- proximity sensor availability
- simple moving/not-moving inference

Bridge methods:

- `window.NativePHP.DeviceSensors.GetSnapshot()`
- `window.NativePHP.DeviceSensors.IsProximityAvailable()`
- `window.NativePHP.DeviceSensors.RequestMotionPermission()`

Laravel facade / manager:

- `Projectmata\MobileDeviceSensors\Facades\DeviceSensors`

Notes:

- Movement is inferred from accelerometer and gyroscope magnitudes.
- Proximity support depends on the device hardware.
- This package only scaffolds sensor access. App-level tracking logic should be added separately.
