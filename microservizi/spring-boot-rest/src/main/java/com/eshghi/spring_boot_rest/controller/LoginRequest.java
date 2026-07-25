package com.eshghi.spring_boot_rest.controller;

/** Corpo JSON di POST /login: { "username": "...", "password": "..." } */
public record LoginRequest(String username, String password) {
}