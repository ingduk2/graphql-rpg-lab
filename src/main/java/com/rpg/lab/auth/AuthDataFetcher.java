package com.rpg.lab.auth;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.InputArgument;
import lombok.RequiredArgsConstructor;

@DgsComponent
@RequiredArgsConstructor
public class AuthDataFetcher {

    private final AuthService authService;

    @DgsMutation
    public LoginResponse login(
            @InputArgument String name,
            @InputArgument String password
    ) {
        return authService.login(name, password);
    }
}
