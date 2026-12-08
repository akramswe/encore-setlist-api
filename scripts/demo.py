"""Walk through the API using links returned by the server. No pip packages needed."""
import argparse
import json
from urllib.request import Request, urlopen


def request(url, method="GET", data=None):
    headers = {"Accept": "application/hal+json"}
    body = None
    if data is not None:
        body = json.dumps(data).encode("utf-8")
        headers["Content-Type"] = "application/json"
    with urlopen(Request(url, data=body, headers=headers, method=method), timeout=15) as response:
        return json.load(response)


def follow(resource, relation):
    return resource["_links"][relation]["href"]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base", default="http://localhost:8080")
    args = parser.parse_args()

    home = request(args.base.rstrip("/") + "/api")
    artist = request(follow(home, "artists"), "POST", {
        "name": "Northern Lights", "country": "Austria"
    })
    concert = request(follow(home, "concerts"), "POST", {
        "artistId": artist["id"], "venue": "Small Hall", "city": "Vienna",
        "concertDate": "2025-11-15"
    })
    draft = request(follow(concert, "create-setlist"), "POST")
    print("Empty draft links:", list(draft["_links"]))
    assert "publish" not in draft["_links"]
    edited = request(follow(draft, "edit-songs"), "PUT", {
        "songs": ["First Light", "Last Train", "Home Again"]
    })
    print("Ready to publish:", list(edited["_links"]))
    published = request(follow(edited, "publish"), "POST")
    assert published["status"] == "PUBLISHED"
    assert "edit-songs" not in published["_links"]
    assert "publish" not in published["_links"]
    assert request(follow(published, "self"))["songs"] == edited["songs"]
    print(json.dumps(published, indent=2))


if __name__ == "__main__":
    main()
