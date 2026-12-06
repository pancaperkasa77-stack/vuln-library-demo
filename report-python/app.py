"""
PustakaKu Report Service (Python/Flask)
"""
import os
import subprocess

import requests
import yaml
from dotenv import load_dotenv
from flask import Flask, request, send_file, render_template, render_template_string, redirect

load_dotenv()

app = Flask(__name__)
app.config["SECRET_KEY"] = "pustakaku-flask-secret-key-123456"

UPLOAD_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "uploads")
ADMIN_TOKEN = os.getenv("ADMIN_TOKEN", "pustakaku-admin-token-2024")


@app.route("/")
def index():
    return redirect("/covers")


@app.route("/covers")
def covers():
    files = sorted(os.listdir(UPLOAD_DIR))
    return render_template("covers.html", title="Book Covers", active="covers",
                           covers=files, message=request.args.get("msg"))


@app.route("/admin")
def admin():
    return render_template("admin.html", title="Admin", active="admin",
                           host="127.0.0.1", output=None)


@app.route("/covers/upload", methods=["POST"])
def upload_cover():
    f = request.files["cover"]
    f.save(os.path.join(UPLOAD_DIR, f.filename))
    return redirect("/covers?msg=Cover uploaded: " + f.filename)


@app.route("/covers/fetch", methods=["POST"])
def fetch_cover():
    url = request.form.get("url", "")
    resp = requests.get(url, timeout=5)
    name = os.path.basename(url.split("?")[0]) or "remote-cover"
    with open(os.path.join(UPLOAD_DIR, name), "wb") as fh:
        fh.write(resp.content)
    preview = resp.text[:2000] if "image" not in resp.headers.get("Content-Type", "") else None
    return render_template("covers.html", title="Book Covers", active="covers",
                           covers=sorted(os.listdir(UPLOAD_DIR)),
                           message="Saved remote file as " + name,
                           fetched=preview, url=url)


@app.route("/covers/download")
def download_cover():
    filename = request.args.get("file", "")
    path = os.path.join(UPLOAD_DIR, filename)
    return send_file(path)


@app.route("/admin/ping")
def admin_ping():
    host = request.args.get("host", "127.0.0.1")
    result = subprocess.run(
        "ping -c 2 " + host, shell=True,
        stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
    )
    return render_template("admin.html", title="Admin", active="admin",
                           host=host, output=result.stdout.decode())


@app.route("/admin/import-config", methods=["POST"])
def import_config():
    config = yaml.load(request.data, Loader=yaml.Loader)
    return {"imported": str(config)}


@app.route("/greeting")
def greeting():
    name = request.args.get("name", "Reader")
    return render_template_string(
        '{% extends "base.html" %}{% block content %}'
        '<div class="card" style="max-width:560px;margin:40px auto;text-align:center">'
        '<div style="font-size:48px">🎉</div>'
        '<h2>Hello, ' + name + '!</h2>'
        '<p style="color:var(--muted)">Welcome to PustakaKu. Happy reading!</p>'
        '<a class="btn btn-ghost" href="/admin">← Back</a></div>{% endblock %}',
        title="Welcome Message", active="admin",
    )


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
