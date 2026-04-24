<?php

namespace Projectmata\MobileSecureStorage;

use Illuminate\Support\ServiceProvider;

class MobileSecureStorageServiceProvider extends ServiceProvider
{
    public function register(): void
    {
        $this->app->singleton('mobile-secure-storage', function () {
            return new SecureStorageManager();
        });
    }

    public function boot(): void
    {
        //
    }
}