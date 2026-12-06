package com.example.habitflow.model

// Same rules as the backend (backend/app/schemas.py, UserCreate).
const val USERNAME_MIN = 3
const val USERNAME_MAX = 50
const val PASSWORD_MIN = 6
const val PASSWORD_MAX = 72

fun isUsernameValid(username: String) = username.length in USERNAME_MIN..USERNAME_MAX

fun isPasswordValid(password: String) = password.length in PASSWORD_MIN..PASSWORD_MAX
