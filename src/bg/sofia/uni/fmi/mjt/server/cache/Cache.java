package bg.sofia.uni.fmi.mjt.server.cache;

import bg.sofia.uni.fmi.mjt.server.logger.Logger;

public class Cache {
    private final Logger logger;
    private final FileCache fileCache;
//    private final MemoryCache memoryCache;

    public Cache(Logger logger) {
        this.logger = logger;
        fileCache = new FileCache(logger);
//        memoryCache = new MemoryCache(logger);
    }
    //TODO: Константите ще са тук
    // Ще отвори файловете
    // Ще обработи това което има
    // Ще го даде на MemoryCache
    // Ще отвори нужните writer-и
    // Ще даде writer-ите на FileCache
}
