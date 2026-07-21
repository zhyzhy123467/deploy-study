package com.example.blogsystem.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class JwtUser {

    private Long id;

    private String email;

    private String username;
}
