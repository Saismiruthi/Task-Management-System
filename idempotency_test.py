
import requests
import getpass
import uuid
from concurrent.futures import ThreadPoolExecutor

BASE_URL = "http://localhost:8081"

# 1. Login
email = input("Enter your email: ")
password = getpass.getpass("Enter your password: ")
user_id = int(input("Enter your user ID: "))

login_response = requests.post(
    f"{BASE_URL}/api/auth/login",
    json={
        "email": email,
        "password": password
    }
)

if login_response.status_code != 200:
    print("Login failed:", login_response.status_code)
    print(login_response.text)
    raise SystemExit()

token = login_response.json()["token"]
print("Login successful!")

# 2. Generate ONE unique idempotency key
idempotency_key = str(uuid.uuid4())

headers = {
    "Authorization": f"Bearer {token}",
    "Idempotency-Key": idempotency_key,
    "Content-Type": "application/json"
}

# 3. Same request body for all 10 requests
task = {
    "title": "Idempotency Test Task",
    "description": "Testing 10 simultaneous requests",
    "status": "TODO",
    "userId": user_id,
    "dueDate": "2027-01-15"
}

# 4. Send one request
def send_request(number):
    try:
        response = requests.post(
            f"{BASE_URL}/api/tasks",
            json=task,
            headers=headers
        )

        data = response.json()

        print(
            f"Request {number}: "
            f"HTTP {response.status_code}, "
            f"Task ID: {data.get('id')}"
        )

        return response.status_code, data.get("id")

    except Exception as error:
        print(f"Request {number} failed: {error}")
        return None, None


# 5. Execute 10 requests using 10 worker threads
print("\nSending 10 simultaneous requests...")
print("Idempotency Key:", idempotency_key)

with ThreadPoolExecutor(max_workers=10) as executor:
    results = list(
        executor.map(send_request, range(1, 11))
    )

print("\n----- FINAL RESULT -----")
print("Successful responses:", sum(
    1 for status, task_id in results
    if status == 201 and task_id is not None
))

task_ids = [
    task_id for status, task_id in results
    if task_id is not None
]

print("Returned task IDs:", task_ids)
print("Unique task IDs:", set(task_ids))
print("Number of unique task IDs:", len(set(task_ids)))
