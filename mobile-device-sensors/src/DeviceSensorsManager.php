<?php

namespace Projectmata\MobileDeviceSensors;

class DeviceSensorsManager
{
    public function getSnapshot(): mixed
    {
        if (! function_exists('nativephp_call')) {
            return [
                'success' => false,
                'message' => 'NativePHP bridge helper not available.',
            ];
        }

        return nativephp_call('DeviceSensors.GetSnapshot', []);
    }

    public function isProximityAvailable(): mixed
    {
        if (! function_exists('nativephp_call')) {
            return [
                'success' => false,
                'message' => 'NativePHP bridge helper not available.',
            ];
        }

        return nativephp_call('DeviceSensors.IsProximityAvailable', []);
    }

    public function requestMotionPermission(): mixed
    {
        if (! function_exists('nativephp_call')) {
            return [
                'success' => false,
                'message' => 'NativePHP bridge helper not available.',
            ];
        }

        return nativephp_call('DeviceSensors.RequestMotionPermission', []);
    }
}
