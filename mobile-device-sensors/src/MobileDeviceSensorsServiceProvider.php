<?php

namespace Projectmata\MobileDeviceSensors;

use Illuminate\Support\ServiceProvider;

class MobileDeviceSensorsServiceProvider extends ServiceProvider
{
    public function register(): void
    {
        $this->app->singleton('projectmata.mobile-device-sensors', function () {
            return new DeviceSensorsManager();
        });
    }

    public function boot(): void
    {
        //
    }
}
