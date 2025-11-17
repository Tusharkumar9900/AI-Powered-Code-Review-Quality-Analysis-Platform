package com.codereview.codereview.Exception;

public class GitProviderException extends RuntimeException {
   private final String provider;

    public GitProviderException(String provider, String message) {
        super(String.format("[%s] %s", provider, message));
        this.provider = provider;
    }

    public GitProviderException(String provider, String message, Throwable cause) {
        super(String.format("[%s] %s", provider, message), cause);
        this.provider = provider;
    }

    public String getProvider() {
        return provider;
    }
}
