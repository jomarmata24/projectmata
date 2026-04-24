<?php

namespace Projectmata\MobileBiometrics;

class BiometricsManager
{
    protected function callNative(string $method, array $params = []): mixed
    {
        if (! function_exists('nativephp_call')) {
            return [
                'success' => false,
                'message' => 'NativePHP bridge helper not available.',
            ];
        }

        $json = json_encode($params);

        if ($json === false) {
            return [
                'success' => false,
                'message' => 'Failed to encode NativePHP bridge parameters.',
            ];
        }

        return nativephp_call($method, $json);
    }

    public function isAvailable(): mixed
    {
        return $this->callNative('Biometrics.IsAvailable');
    }

    public function getTypes(): mixed
    {
        return $this->callNative('Biometrics.GetTypes');
    }

    public function authenticate(
        string $reason = 'Authenticate to continue',
        string $title = 'Biometric Authentication',
        string $subtitle = '',
        string $negativeButton = 'Cancel'
    ): mixed {
        return $this->callNative('Biometrics.Authenticate', [
            'reason' => $reason,
            'title' => $title,
            'subtitle' => $subtitle,
            'negativeButton' => $negativeButton,
        ]);
    }
}