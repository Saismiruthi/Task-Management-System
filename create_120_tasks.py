
import requests
import getpass
import time

BASE_URL = "http://localhost:8081"

# Get login details
email = input("Enter your email: ")
password = getpass.getpass("Enter your password: ")
user_id = int(input("Enter your user ID: "))

# Login and get JWT
login_response = requests.post(
    f"{BASE_URL}/api/auth/login",
    json={
        "email": email,
        "password": password
    }
)

if login_response.status_code != 200:
    print("Login failed:", login_response.text)
    raise SystemExit()

token = login_response.json()["token"]

headers = {
    "Authorization": f"Bearer {token}",
    "Content-Type": "application/json"
}

print("Login successful!")

# Create 60 TODO tasks and 60 IN_PROGRESS tasks
statuses = ["TODO"] * 60 + ["IN_PROGRESS"] * 60

success = 0
failed = 0

for i, status in enumerate(statuses, start=1):

    task = {
        "title": f"Review Preparation Task {i}",
        "description": f"Task created for pagination testing - {i}",
        "status": status,
        "userId": user_id,
        "dueDate": "2027-01-15"
    }

    response = requests.post(
        f"{BASE_URL}/api/tasks",
        json=task,
        headers=headers
    )

    if response.status_code == 201:
        success += 1
        print(f"Task {i} created - {status}")
    else:
        failed += 1
        print(f"Task {i} failed: {response.status_code}")
        print(response.text)

    # Small delay between requests
    time.sleep(0.25)

print("\n----- RESULT -----")
print("Created:", success)
print("Failed:", failed)
print("Total attempted:", success + failed)
