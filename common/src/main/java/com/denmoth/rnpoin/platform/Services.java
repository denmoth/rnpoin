package com.denmoth.rnpoin.platform;

import com.denmoth.rnpoin.Constants;
import com.denmoth.rnpoin.platform.services.IPlatformHelper;
import com.denmoth.rnpoin.platform.services.INetworkHelper;

import java.util.ServiceLoader;

public class Services {

    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);
    public static final INetworkHelper NETWORK = load(INetworkHelper.class);

    public static <T> T load(Class<T> clazz) {

        final T loadedService = ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        Constants.LOGGER.debug("Loaded {} for service {}", loadedService.getClass().getName(), clazz.getName());
        return loadedService;
    }
}