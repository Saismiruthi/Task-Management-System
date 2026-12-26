
import time
import jwt

# Load your existing RSA private key
with open("secrets/private.pem", "r") as f:
    private_key = f.read()

now = int(time.time())

# Token 1: Expired token, correct issuer
expired_token = jwt.encode(
    {
        "sub": "4",
        "iss": "task-management-api",
        "iat": now - 7200,
        "exp": now - 3600
    },
    private_key,
    algorithm="RS256"
)

# Token 2: Valid expiry, wrong issuer
wrong_issuer_token = jwt.encode(
    {
        "sub": "4",
        "iss": "wrong-issuer",
        "iat": now,
        "exp": now + 3600
    },
    private_key,
    algorithm="RS256"
)

print("EXPIRED TOKEN:")
print(expired_token)

print("\nWRONG ISSUER TOKEN:")
print(wrong_issuer_token)
