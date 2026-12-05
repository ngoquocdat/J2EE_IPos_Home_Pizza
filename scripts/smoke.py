"""Real HTTP smoke test. Run against a fresh local demo database."""
import http.cookiejar
import re
import sys
import time
import urllib.parse
import urllib.request
from html.parser import HTMLParser

BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8080").rstrip("/")
class Forms(HTMLParser):
    def __init__(self, html):
        super().__init__()
        self.forms = []
        self.current = None
        self.feed(html)
    def handle_starttag(self, tag, attrs):
        a = dict(attrs)
        if tag == "form":
            self.current = [a.get("action", ""), {}]
        elif tag == "input" and self.current is not None and a.get("name"):
            self.current[1][a["name"]] = a.get("value", "")
    def handle_endtag(self, tag):
        if tag == "form" and self.current is not None:
            self.forms.append(self.current)
            self.current = None

class Session:
    def __init__(self, username):
        self.opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))
        _, page = self.get("/login")
        url, page = self.post("/login", page, username=username, password="Demo123!")
        assert urllib.parse.urlsplit(url).path == "/", f"Login failed for {username}: {url}"
    def get(self, path):
        with self.opener.open(BASE + path, timeout=15) as response:
            return response.geturl(), response.read().decode("utf-8")
    def post(self, path, page, **data):
        forms = Forms(page).forms
        form = next((fields for action, fields in forms if action == path), None)
        assert form is not None and "_csrf" in form, f"Missing form or CSRF: {path}"
        payload = urllib.parse.urlencode({"_csrf": form["_csrf"], **data}).encode()
        with self.opener.open(BASE + path, data=payload, timeout=15) as response:
            url, html = response.geturl(), response.read().decode("utf-8")
            assert "Unable to complete request" not in html, f"Business error: {path}"
            return url, html

for attempt in range(90):
    try:
        with urllib.request.urlopen(BASE + "/login", timeout=3) as response:
            if response.status == 200:
                break
    except (OSError, urllib.error.URLError):
        time.sleep(1)
else:
    raise RuntimeError("Application did not become ready")

waiter, kitchen, cashier, manager, admin = [Session(u) for u in ("waiter", "kitchen", "cashier", "manager", "admin")]
_, page = waiter.get("/pos")
table = next(fields["tableId"] for action, fields in Forms(page).forms if action == "/pos/open" and "tableId" in fields)
url, page = waiter.post("/pos/open", page, tableId=table)
match = re.fullmatch(r"/orders/(\d+)", urllib.parse.urlsplit(url).path)
assert match, f"Order not created: {url}"
order = match.group(0)
order_id = match.group(1)
product = next(fields["productId"] for action, fields in Forms(page).forms if action == order + "/add")
_, page = waiter.post(order + "/add", page, productId=product, qty=2, note="Demo smoke")
assert "Demo smoke" in page
_, page = waiter.post(order + "/confirm", page)
assert "CONFIRMED" in page
_, page = kitchen.get("/kitchen")
assert f"Order #{order_id}" in page
_, page = kitchen.post(f"/kitchen/{order_id}/start", page)
assert "PREPARING" in page
kitchen.post(f"/kitchen/{order_id}/ready", page)
_, page = waiter.get(order)
assert "READY" in page
_, page = waiter.post(order + "/serve", page)
assert "SERVED" in page
_, page = cashier.get(order)
url, receipt = cashier.post(order + "/pay", page, method="CASH")
assert url.endswith(order + "/invoice") and "Paid:" in receipt and "CASH" in receipt
_, page = waiter.get("/pos")
assert any(action == "/pos/open" and fields.get("tableId") == table for action, fields in Forms(page).forms), "Table not released"
_, report = manager.get("/reports")
assert "Best sellers" in report and "Revenue" in report
_, staff = admin.get("/staff")
assert "Staff management" in staff
_, menu = manager.get("/menu")
assert "Menu management" in menu
print("HTTP SMOKE PASS: login (5 roles), table, cart, kitchen, serve, payment, receipt, table release, report, staff, menu")
