package data;

public class TestData {
    // Данные для авторизации
    public static final String VALID_USERNAME = "MariiaCh";
    public static final String VALID_PASSWORD = "qwerty123";
    public static final String WRONG_PASSWORD = "qwerty1234";
    public static final String TOKEN_PREFIX = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";

    // Сломанный токен для логаута
    public static final String BROKEN_REFRESH_TOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoicmVmcmVzaCIsImV4cCI6MTc5ODczMTk4NSwiaWF0IjoxNzk2NjU4Mzg1LCJqdGkiOiI5ODA0Nzk4YzQzZmM0N2E0ODgyMGFjMjk3NjRkZjk5OCIsInVzZXJfaWQiOjEzODM0fQ.88FOm7r32Wyp49rxIoIZYKbEWKJ-nEgqXY4Gadlvkoq";

    // Данные для обновления профиля (Update)
    public static final String NEW_FIRST_NAME = "Maria";
    public static final String NEW_LAST_NAME = "Cherkasova";
    public static final String NEW_EMAIL = "maria.ch@example.com";
    public static final String PATCH_EMAIL = "maria.patch@example.com";
    public static final String INVALID_EMAIL = "invalid-email-format";
}