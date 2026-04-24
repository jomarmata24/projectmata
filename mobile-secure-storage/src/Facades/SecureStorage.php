<?php

namespace Projectmata\MobileSecureStorage\Facades;

use Illuminate\Support\Facades\Facade;

class SecureStorage extends Facade
{
    protected static function getFacadeAccessor(): string
    {
        return 'mobile-secure-storage';
    }
}