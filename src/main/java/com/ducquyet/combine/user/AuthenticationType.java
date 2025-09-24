package com.ducquyet.combine.user;

public enum AuthenticationType {
    DATABASE("DATABASE"), GOOGLE("GOOGLE"), GITHUB("GITHUB");
    private AuthenticationType(String name) {};
}
