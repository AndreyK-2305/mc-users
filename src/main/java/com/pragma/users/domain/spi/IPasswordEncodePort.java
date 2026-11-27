package com.pragma.users.domain.spi;

public interface IPasswordEncodePort {
    String encode(String password);
}
