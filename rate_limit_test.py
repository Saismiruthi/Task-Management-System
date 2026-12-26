import urllib.request
import urllib.error
from concurrent.futures import ThreadPoolExecutor
from getpass import getpass

URL = "http://localhost:8080/api/tasks/13"

token = getpass("Paste your fresh JWT token: ")

def send_request(number):
    request = urllib.request.Request(
        URL,
        headers={
            "Authorization": f"Bearer {token}",
            "Accept": "application/json"
        }
    )

    try:
        with urllib.request.urlopen(request, timeout=10) as response:
            return number, response.status

    except urllib.error.HTTPError as error:
        return number, error.code

    except Exception as error:
        return number, str(error)


# Send 30 requests concurrently
with ThreadPoolExecutor(max_workers=30) as executor:
    results = list(
        executor.map(send_request, range(1, 31))
    )

for number, status in results:
    print(f"Request {number}: {status}")

print("\nSummary:")
print("200 responses:", sum(status == 200 for _, status in results))
print("429 responses:", sum(status == 429 for _, status in results))