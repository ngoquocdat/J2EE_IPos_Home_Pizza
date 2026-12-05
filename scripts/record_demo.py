"""Playwright browser recording; run against a fresh application.
Usage: python scripts/record_demo.py http://127.0.0.1:18082
Outputs screenshots and actual browser video (WebM) under demo-recording/.
"""
import os, sys, time, urllib.request
from pathlib import Path
from playwright.sync_api import sync_playwright, expect

base = (sys.argv[1] if len(sys.argv)>1 else "http://127.0.0.1:8080").rstrip("/")
out = Path("demo-recording")
out.mkdir(exist_ok=True)
for attempt in range(90):
    try:
        urllib.request.urlopen(base+"/login",timeout=3).close()
        break
    except OSError:
        time.sleep(1)
else:
    raise RuntimeError("App not ready")
with sync_playwright() as p:
    browser=p.chromium.launch(headless=True)
    context=browser.new_context(viewport={"width":1280,"height":800},record_video_dir=str(out),record_video_size={"width":1280,"height":800})
    page=context.new_page()
    page.set_default_timeout(15000)
    def snap(name):
        page.screenshot(path=str(out/(name+".png")),full_page=True)
        page.wait_for_timeout(1800)
    def login(role):
        page.goto(base+"/login")
        page.locator('[name="username"]').fill(role)
        page.locator('[name="password"]').fill("Demo123!")
        page.get_by_role("button",name="Sign in").click()
        expect(page.get_by_text("Signed in as "+role.upper())).to_be_visible()
    def logout():
        page.get_by_role("button",name="Logout").click()
        expect(page.get_by_role("button",name="Sign in")).to_be_visible()
    try:
        login("manager")
        page.get_by_role("link",name="Manage menu").click()
        expect(page.locator("#page-summary")).to_contain_text("30 products")
        expect(page.locator("#catalog-results tbody tr")).to_have_count(5)
        snap("01-catalog-30-items")
        page.locator('[name="q"]').first.fill("L")
        page.locator('[name="categoryId"]').first.select_option(label="Pizza")
        page.locator('[name="sort"]').select_option("priceAsc")
        page.get_by_role("button",name="Search / sort").click()
        expect(page.locator("#catalog-results tbody tr")).to_have_count(5)
        prices=[int(v) for v in page.locator("#catalog-results tbody tr").evaluate_all("(rows)=>rows.map(r=>r.dataset.price)")]
        assert prices==sorted(prices)
        snap("02-filter-sort-ascending")
        page.locator("#next").click()
        expect(page.locator("#page-summary")).to_contain_text("Page 2/")
        expect(page.locator('[name="q"]').first).to_have_value("L")
        expect(page.locator('[name="sort"]')).to_have_value("priceAsc")
        expect(page.locator('[name="categoryId"]').first.locator("option:checked")).to_have_text("Pizza")
        snap("03-next-page-keeps-filters")
        page.locator('[name="sort"]').select_option("priceDesc")
        page.get_by_role("button",name="Search / sort").click()
        prices=[int(v) for v in page.locator("#catalog-results tbody tr").evaluate_all("(rows)=>rows.map(r=>r.dataset.price)")]
        assert prices==sorted(prices,reverse=True)
        snap("04-descending")
        page.locator('[name="q"]').first.fill("NO_MATCH_123")
        page.get_by_role("button",name="Search / sort").click()
        expect(page.get_by_text("No matching products. Change the filters.")).to_be_visible()
        snap("05-empty-results")
        response=page.goto(base+"/menu?size=500")
        assert response.status==400
        expect(page.get_by_text("Page size must be between 1 and 50")).to_be_visible()
        snap("06-invalid-size-http-400")
        logout()
        login("waiter")
        page.get_by_role("link",name="Open order / tables").click()
        page.get_by_role("button",name="Open table").first.click()
        order_url=page.url
        order_id=order_url.split("/")[-1]
        for name in ("Pepperoni L","Coca Cola"):
            page.locator('[name="q"]').fill(name)
            page.get_by_role("button",name="Search",exact=True).click()
            page.locator('[name="qty"]').first.fill("2")
            page.get_by_role("button",name="Add",exact=True).first.click()
        expect(page.get_by_text("Total: 428000 VND")).to_be_visible()
        snap("07-cart")
        page.get_by_role("button",name="Send to kitchen").click()
        expect(page.get_by_text("Order #"+order_id+" · CONFIRMED")).to_be_visible()
        logout()
        login("kitchen")
        page.get_by_role("link",name="Kitchen queue").click()
        page.get_by_role("button",name="Start preparing").first.click()
        snap("08-kitchen")
        page.get_by_role("button",name="Mark ready").first.click()
        logout()
        login("waiter")
        page.goto(order_url)
        page.get_by_role("button",name="Mark served").click()
        snap("09-served")
        logout()
        login("cashier")
        page.goto(order_url)
        page.get_by_role("button",name="Confirm payment").click()
        expect(page.get_by_text("Paid: 428000 VND")).to_be_visible()
        snap("10-receipt")
        logout()
        login("manager")
        page.get_by_role("link",name="Revenue reports").click()
        expect(page.get_by_text("Best sellers")).to_be_visible()
        snap("11-revenue")
        page.goto(base+"/pos")
        expect(page.get_by_role("button",name="Open table")).to_have_count(8)
        snap("12-table-release")
        logout()
        login("admin")
        page.get_by_role("link",name="Staff accounts").click()
        expect(page.get_by_text("Staff management")).to_be_visible()
        snap("13-staff")
        logout()
        login("waiter")
        response=page.goto(base+"/staff")
        assert response.status==403
        snap("14-forbidden")
        print("BROWSER DEMO PASS: catalog, filtering, both sort directions, persistent paging, empty results, HTTP 400, full POS flow, HTTP 403")
    finally:
        context.close()
        browser.close()
