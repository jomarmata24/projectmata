<?php

namespace Projectmata\MobileDeviceSensors\Facades;

use Illuminate\Support\Facades\Facade;

class DeviceSensors extends Facade
{
    protected static function getFacadeAccessor(): string
    {
        return 'projectmata.mobile-device-sensors';
    }
}
