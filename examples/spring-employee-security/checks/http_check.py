"""Local disposable API regression exercises; no credentials printed."""
import json
import os
import urllib.request
import urllib.error

BASE = "http://127.0.0.1:8080"

def request(path, expected, body=None, token=None):
    headers = {}
    if body is not None:
        headers["Content-Type"] = "application/json"
    if token is not None:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(BASE + path, headers=headers,
                                 data=None if body is None else json.dumps(body).encode())
    try:
        with urllib.request.urlopen(req, timeout=10) as response:
            status, raw = response.status, response.read()
    except urllib.error.HTTPError as exc:
        status, raw = exc.code, exc.read()
    assert status == expected, f"{path}: expected {expected}, got {status}"
    return json.loads(raw) if raw and status == 200 else None

def login(username, password, expected=200):
    return request("/auth/login", expected, {"username": username, "password": password})

def main():
    user_password = os.environ["LAB_USER_PASSWORD"]
    admin_password = os.environ["LAB_ADMIN_PASSWORD"]
    wrong = "invalid-lab-password" if user_password != "invalid-lab-password" else "other-invalid-password"
    login("asha", wrong, 400)
    user = login("asha", user_password)
    admin = login("admin", admin_password)
    request("/api/me", 401)
    request("/api/me", 200, token=user["accessToken"])
    request("/api/admin", 403, token=user["accessToken"])
    request("/api/admin", 200, token=admin["accessToken"])
    request("/api/me", 401, token=user["refreshToken"])
    parts = user["accessToken"].split(".")
    parts[2] = ("A" if parts[2][0] != "A" else "B") + parts[2][1:]
    request("/api/me", 401, token=".".join(parts))
    old = user["refreshToken"]
    replacement = request("/auth/refresh", 200, {"refreshToken": old})
    assert old != replacement["refreshToken"]
    request("/auth/refresh", 400, {"refreshToken": old})
    request("/auth/refresh", 400, {"refreshToken": replacement["refreshToken"]})
    request("/auth/logout", 204, {"refreshToken": admin["refreshToken"]})
    request("/auth/refresh", 400, {"refreshToken": admin["refreshToken"]})
    request("/api/admin", 200, token=admin["accessToken"])
    print("Local HTTP checks passed")

if __name__ == "__main__":
    main()
