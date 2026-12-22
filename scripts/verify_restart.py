#!/usr/bin/env python3
"""Verify the packaged app's default file database survives a full JVM restart.

Run ./mvnw clean verify first, then python3 scripts/verify_restart.py.
Uses a temporary working directory, never the developer's database.
"""
import json
from pathlib import Path
import socket
import subprocess
import tempfile
import time
import urllib.error
import urllib.request

JAR = Path(__file__).resolve().parents[1] / "target/VolunteerShift-0.0.1-SNAPSHOT.jar"


def request(port, path, payload=None):
    data = None if payload is None else json.dumps(payload).encode()
    req = urllib.request.Request(
        f"http://127.0.0.1:{port}{path}", data=data,
        headers={"Content-Type": "application/json"},
    )
    with urllib.request.urlopen(req, timeout=3) as response:
        expected = 200 if payload is None else 201
        assert response.status == expected, response.status
        return json.load(response)


def start(directory, log):
    with socket.socket() as sock:
        sock.bind(("127.0.0.1", 0))
        port = sock.getsockname()[1]
    process = subprocess.Popen(
        ["java", "-jar", str(JAR), f"--server.port={port}", "--server.address=127.0.0.1"],
        cwd=directory, stdout=log, stderr=subprocess.STDOUT,
    )
    try:
        deadline = time.monotonic() + 60
        while time.monotonic() < deadline:
            if process.poll() is not None:
                raise RuntimeError("Application exited during startup")
            try:
                request(port, "/api/profiles")
                return process, port
            except (urllib.error.URLError, TimeoutError):
                time.sleep(0.2)
        raise TimeoutError("Application did not start within 60 seconds")
    except BaseException:
        stop(process)
        raise


def stop(process):
    process.terminate()
    try:
        process.wait(timeout=20)
    except subprocess.TimeoutExpired:
        process.kill()
        process.wait(timeout=5)


def main():
    if not JAR.is_file():
        raise SystemExit("Build the executable jar first: ./mvnw clean verify")
    with tempfile.TemporaryDirectory(prefix="volunteer-lab02-") as directory:
        log_path = Path(directory) / "application.log"
        with log_path.open("w") as log:
            try:
                process, port = start(directory, log)
                try:
                    profile = request(port, "/api/profiles", {
                        "organizationName": "River Cleanup Collective",
                        "email": "river-team@example.test",
                        "mission": "Organizes riverside cleanups", "causes": ["environment"],
                    })
                    shift = request(port, "/api/listings", {
                        "title": "Riverside sorting shift",
                        "description": "Saturday 09:00 at the east entrance",
                        "causeTags": ["cleanup"], "ownerId": profile["id"],
                    })
                finally:
                    stop(process)
                assert (Path(directory) / "data/volunteershifthub.mv.db").is_file()
                process, port = start(directory, log)
                try:
                    assert request(port, f'/api/profiles/{profile["id"]}') == profile
                    assert request(port, f'/api/listings/{shift["id"]}') == shift
                    assert request(port, f'/api/listings/by-owner/{profile["id"]}') == [shift]
                    assert request(port, "/api/profiles/search?tag=ENVIRONMENT") == [profile]
                    assert request(port, "/api/listings/search?tag=CLEANUP") == [shift]
                finally:
                    stop(process)
            except BaseException:
                log.flush()
                print(log_path.read_text())
                raise
    print("PASS: profile, shift, tags, IDs, and owner relationship survive a full JVM restart.")


if __name__ == "__main__":
    main()
