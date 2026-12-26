"""Export public Nike VN catalog data for review before importing into Stryde."""

import argparse
import csv
import gzip
import json
import sys
import time
import xml.etree.ElementTree as ET
from decimal import Decimal, InvalidOperation
from html.parser import HTMLParser
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.parse import urljoin, urlsplit, urlunsplit
from urllib.request import Request, urlopen


NIKE = "https://www.nike.com"
SITEMAP = f"{NIKE}/sitemap-v2-pdp-en-vn.xml"
CSV_COLUMNS = (
    "sourceProductKey", "sourceStyleCode", "sourceColorCode", "productName",
    "description", "brand", "category", "color", "euSize", "basePrice",
    "priceAdjustment", "stockQuantity", "imageUrl", "sourceUrl", "gtin",
)


class ProductPage(HTMLParser):
    def __init__(self):
        super().__init__()
        self.reading_data = False
        self.parts = []

    def handle_starttag(self, tag, attributes):
        if tag == "script" and dict(attributes).get("id") == "__NEXT_DATA__":
            self.reading_data = True

    def handle_data(self, data):
        if self.reading_data:
            self.parts.append(data)

    def handle_endtag(self, tag):
        if tag == "script":
            self.reading_data = False


class NikeClient:
    def __init__(self, delay):
        self.delay = delay
        self.last_request = 0

    def read(self, url):
        if not allowed_url(url):
            raise ValueError(f"Unsupported Nike URL: {url}")
        time.sleep(max(0, self.delay - (time.monotonic() - self.last_request)))
        self.last_request = time.monotonic()
        request = Request(url, headers={"User-Agent": "StrydeCatalog/1.0"})
        with urlopen(request, timeout=30) as response:
            if not allowed_url(response.geturl()):
                raise ValueError(f"Unexpected redirect: {response.geturl()}")
            data = response.read()
        return gzip.decompress(data) if data.startswith(b"\x1f\x8b") else data


def allowed_url(url):
    parts = urlsplit(url)
    return parts.scheme == "https" and parts.netloc.lower() == "www.nike.com"


def product_url(url):
    parts = urlsplit(urljoin(NIKE, url))
    normalized = urlunsplit((parts.scheme, parts.netloc, parts.path.rstrip("/"), "", ""))
    return normalized if allowed_url(normalized) and parts.path.startswith("/vn/t/") else None


def sitemap_urls(client, url, visited=None):
    if visited is None:
        visited = set()
    if url in visited:
        return
    visited.add(url)
    root = ET.fromstring(client.read(url))
    tag = root.tag.rsplit("}", 1)[-1]
    if tag == "sitemapindex":
        for location in root.findall("./{*}sitemap/{*}loc"):
            if location.text:
                yield from sitemap_urls(client, urljoin(url, location.text.strip()), visited)
    elif tag == "urlset":
        for location in root.findall("./{*}url/{*}loc"):
            resolved = product_url(location.text.strip()) if location.text else None
            if resolved:
                yield resolved
    else:
        raise ValueError(f"Unexpected sitemap format: {tag}")


def number(value):
    try:
        result = Decimal(str(value).strip().replace(",", "."))
        return result if result.is_finite() else None
    except InvalidOperation:
        return None


def money(value):
    amount = number(value)
    return int(amount) if amount is not None and amount >= 0 and amount == int(amount) else None


def normalize_style(raw, page, fallback_url):
    info = raw.get("productInfo") or {}
    prices = raw.get("prices") or {}
    taxonomy = raw.get("taxonomyLabels") or {}
    urls = raw.get("pdpUrl") or {}
    code = raw.get("styleColor")
    key = raw.get("groupKey") or raw.get("piid") or page.get("groupKey") or code
    if not code or not key or not (info.get("fullTitle") or info.get("title")):
        raise ValueError("Product is missing its style code, group or name")

    images = []
    for image in raw.get("contentImages") or []:
        if image.get("cardType") == "image":
            properties = image.get("properties") or {}
            rendition = properties.get("squarish") or properties.get("portrait") or {}
            if rendition.get("url"):
                images.append(rendition["url"])

    sizes = [
        {
            "label": size.get("label"),
            "localizedLabel": size.get("localizedLabel"),
            "sizeSystem": size.get("localizedLabelPrefix") or raw.get("localizedLabelPrefix"),
            "status": size.get("status"),
            "gtins": [value["gtin"] for value in (size.get("gtins") or []) if value.get("gtin")],
        }
        for size in raw.get("sizes") or []
    ]

    return {
        "sourceProductKey": key,
        "sourceStyleCode": code,
        "sourceColorCode": raw.get("colorCode"),
        "productName": info.get("fullTitle") or info["title"],
        "description": info.get("productDescription"),
        "brand": (raw.get("brands") or taxonomy.get("Brand") or [None])[0],
        "category": (taxonomy.get("Product Type") or [raw.get("productType")])[0],
        "productType": raw.get("productType"),
        "sportTags": raw.get("sportTags") or [],
        "color": raw.get("colorDescription"),
        "currency": prices.get("currency"),
        "currentPrice": money(prices.get("currentPrice")),
        "originalPrice": money(prices.get("initialPrice")),
        "sourceUrl": product_url(urls.get("url") or fallback_url) or fallback_url,
        "imageUrls": list(dict.fromkeys(images)),
        "sizes": sizes,
    }


def parse_product_page(html, url):
    parser = ProductPage()
    parser.feed(html)
    if not parser.parts:
        raise ValueError("Product page has no embedded catalog data")
    properties = json.loads("".join(parser.parts))["props"]["pageProps"]
    products = {}
    for group in properties.get("productGroups") or []:
        products.update(group.get("products") or {})
    selected = properties.get("selectedProduct") or {}
    if selected.get("styleColor"):
        products[selected["styleColor"]] = selected
    if not products:
        raise ValueError("Product page has no styles")
    return [normalize_style(product, properties, url) for product in products.values()]


def variant_rows(styles):
    base_prices = {}
    for style in styles:
        if style["currency"] == "VND" and style["currentPrice"] is not None:
            key = style["sourceProductKey"]
            price = style["currentPrice"]
            base_prices[key] = min(base_prices.get(key, price), price)

    seen = set()
    for style in styles:
        if (
            style["productType"] != "FOOTWEAR"
            or style["currency"] != "VND"
            or style["currentPrice"] is None
            or not style["color"]
        ):
            continue
        base_price = base_prices[style["sourceProductKey"]]
        for size in style["sizes"]:
            eu_size = number(size["localizedLabel"])
            if size["sizeSystem"] != "EU" or eu_size is None or eu_size <= 0 or eu_size != int(eu_size):
                continue
            if size["status"] not in (None, "ACTIVE"):
                continue
            key = (style["sourceProductKey"], style["sourceStyleCode"], int(eu_size))
            if key in seen:
                continue
            seen.add(key)
            yield {
                **{column: style.get(column) for column in CSV_COLUMNS},
                "euSize": int(eu_size),
                "basePrice": base_price,
                "priceAdjustment": style["currentPrice"] - base_price,
                "stockQuantity": 0,
                "imageUrl": next(iter(style["imageUrls"]), ""),
                "gtin": next(iter(size["gtins"]), ""),
            }


def save_results(folder, styles, errors):
    folder.mkdir(parents=True, exist_ok=True)
    with (folder / "catalog.json").open("w", encoding="utf-8") as file:
        json.dump(styles, file, ensure_ascii=False, indent=2)
        file.write("\n")
    with (folder / "stryde-variants.csv").open("w", encoding="utf-8-sig", newline="") as file:
        writer = csv.DictWriter(file, fieldnames=CSV_COLUMNS)
        writer.writeheader()
        count = 0
        for row in variant_rows(styles):
            writer.writerow(row)
            count += 1
    with (folder / "errors.csv").open("w", encoding="utf-8-sig", newline="") as file:
        writer = csv.writer(file)
        writer.writerow(("sourceUrl", "error"))
        writer.writerows(errors)
    print(f"{folder}: {len(styles)} styles, {count} compatible variants, {len(errors)} errors")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=Path("target/nike-vn"))
    parser.add_argument("--delay", type=float, default=1.0, help="Seconds between HTTP requests")
    parser.add_argument("--limit", type=int, help="Maximum product pages to request")
    parser.add_argument("--url", action="append", help="Fetch specific Nike VN product URLs instead of the sitemap")
    options = parser.parse_args()
    if not (0.5 <= options.delay < float("inf")) or (options.limit is not None and options.limit < 1):
        parser.error("--delay must be at least 0.5 seconds and --limit must be positive")

    client = NikeClient(options.delay)
    styles = {}
    errors = []
    tried = set()
    covered = set()
    sitemap = options.url or sitemap_urls(client, SITEMAP)
    source = SITEMAP
    try:
        for url in sitemap:
            source = url
            normalized = product_url(url)
            if not normalized:
                errors.append((url, "Expected a public Nike VN product URL"))
                continue
            if normalized in tried or normalized in covered:
                continue
            if options.limit is not None and len(tried) >= options.limit:
                break
            tried.add(normalized)
            try:
                html = client.read(normalized).decode("utf-8")
                for style in parse_product_page(html, normalized):
                    key = (style["sourceProductKey"], style["sourceStyleCode"])
                    styles[key] = style
                    covered.add(style["sourceUrl"])
            except HTTPError as error:
                errors.append((normalized, f"HTTP {error.code}"))
                if error.code in (401, 403, 429):
                    break
            except (ValueError, KeyError, TypeError, URLError, TimeoutError) as error:
                errors.append((normalized, str(error)))
            if len(tried) % 100 == 0:
                print(f"Read {len(tried)} pages, found {len(styles)} styles", flush=True)
    except (ET.ParseError, ValueError, URLError, TimeoutError) as error:
        errors.append((source, str(error)))
    except KeyboardInterrupt:
        errors.append((source, "Export interrupted"))
    if not tried and not errors:
        errors.append((SITEMAP, "No product URLs found"))
    save_results(options.output, list(styles.values()), errors)
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
