package com.goldenlife.backend.modules.auth.google;

public interface GoogleIdTokenVerifier {

    GoogleTokenClaims verify(String idToken);
}
