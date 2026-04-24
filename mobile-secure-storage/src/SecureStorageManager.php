<?php

namespace Projectmata\MobileSecureStorage;

class SecureStorageManager
{
    public function setItem(string $key, string $value): mixed
    {
        if (! function_exists('nativephp_call')) {
            return [
                'success' => false,
                'message' => 'NativePHP bridge helper not available.',
            ];
        }

         return nativephp_call('SecureStorage.SetItem', json_encode([
            'key' => $key,
            'value' => $value,
        ]));
    }

    public function getItem(string $key): mixed
    {
        if (! function_exists('nativephp_call')) {
            return [
                'success' => false,
                'message' => 'NativePHP bridge helper not available.',
            ];
        }

        return nativephp_call('SecureStorage.GetItem', json_encode([
            'key' => $key,
        ]));
    }

    public function removeItem(string $key): mixed
    {
        if (! function_exists('nativephp_call')) {
            return [
                'success' => false,
                'message' => 'NativePHP bridge helper not available.',
            ];
        }

        return nativephp_call('SecureStorage.RemoveItem', json_encode([
            'key' => $key,
        ]));
    }

    public function clear(): mixed
    {
        if (! function_exists('nativephp_call')) {
            return [
                'success' => false,
                'message' => 'NativePHP bridge helper not available.',
            ];
        }

       return nativephp_call('SecureStorage.Clear', json_encode([]));
    }
}