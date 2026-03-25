#!/usr/bin/env python3
import hashlib
import hmac
import json
import mimetypes
import os
import re
import secrets
import shutil
import sqlite3
import smtplib
import ssl
import subprocess
import time
from email.message import EmailMessage
from email.utils import formataddr
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib import error as urllib_error
from urllib import parse as urllib_parse
from urllib import request as urllib_request
from urllib.parse import parse_qs, quote, urlparse


def _env_bool(name: str, default: bool = False) -> bool:
    value = os.environ.get(name)
    if value is None:
        return default
    return str(value).strip().lower() in {"1", "true", "yes", "on"}


def _env_int(name: str, default: int) -> int:
    value = os.environ.get(name)
    if value is None:
        return default
    try:
        return int(str(value).strip())
    except ValueError:
        return default


BASE_DIR = Path(__file__).resolve().parent.parent
STATIC_DIR = BASE_DIR / "webapp"
AUDIT_ENTRIES_DIR = BASE_DIR / "audit_entries"
LICIEL_TEMPLATE_ROOT = Path(
    os.environ.get(
        "LICIEL_TEMPLATE_ROOT",
        "/home/alpahos/Downloads/liciel extractv2/Export_068_2025.LDossier",
    )
).expanduser()
LICIEL_OUTPUT_ROOT = Path(
    os.environ.get("LICIEL_OUTPUT_ROOT", str(AUDIT_ENTRIES_DIR / "liciel_dossiers"))
).expanduser()
LICIEL_GENERATOR_SCRIPT = BASE_DIR / "backend" / "liciel_dossier_generator.py"
DATA_DIR = Path(__file__).resolve().parent / "data"
DB_PATH = DATA_DIR / "app.db"
MAX_BODY_BYTES = 50 * 1024 * 1024
SESSION_TTL_SECONDS = 60 * 60 * 24 * 30
TRIAL_DAYS = 15
TRIAL_DURATION_SECONDS = TRIAL_DAYS * 24 * 60 * 60
INVITE_ADMIN_SECRET = os.environ.get("INVITE_ADMIN_SECRET", "").strip()
INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
LEGACY_UNLIMITED_USER_ID_MAX_KEY = "trial_legacy_unlimited_user_id_max"
TIER_NORMAL = "normal"
TIER_PRO = "pro"
STRIPE_API_BASE = "https://api.stripe.com/v1"
STRIPE_SECRET_KEY = os.environ.get("STRIPE_SECRET_KEY", "").strip()
STRIPE_WEBHOOK_SECRET = os.environ.get("STRIPE_WEBHOOK_SECRET", "").strip()
STRIPE_PRICE_ID_NORMAL = os.environ.get("STRIPE_PRICE_ID_NORMAL", "").strip()
STRIPE_PRICE_ID_PRO = os.environ.get("STRIPE_PRICE_ID_PRO", "").strip()
STRIPE_SUB_ACTIVE_STATUSES = {"active", "trialing", "past_due"}
STRIPE_WEBHOOK_TOLERANCE_SECONDS = 300
SMTP_HOST = os.environ.get("SMTP_HOST", "").strip()
SMTP_PORT = _env_int("SMTP_PORT", 587)
SMTP_SECURE = _env_bool("SMTP_SECURE", False)
SMTP_USER = os.environ.get("SMTP_USER", "").strip()
SMTP_PASS = os.environ.get("SMTP_PASS", "").strip()
CONTACT_TO_EMAIL = os.environ.get("CONTACT_TO_EMAIL", "").strip()
CONTACT_FROM_EMAIL = os.environ.get("CONTACT_FROM_EMAIL", "").strip()
CONTACT_FROM_NAME = os.environ.get("CONTACT_FROM_NAME", "IOSYS").strip() or "IOSYS"


def now_seconds() -> int:
    return int(time.time())


class StripeClient:
    def __init__(self, secret_key: str) -> None:
        self.secret_key = secret_key.strip()

    @property
    def configured(self) -> bool:
        return bool(self.secret_key)

    def _request(
        self,
        method: str,
        path: str,
        *,
        params: list[tuple[str, str]] | None = None,
        idempotency_key: str | None = None,
    ) -> dict:
        if not self.configured:
            raise ValueError("Stripe n'est pas configuré sur le backend.")

        url = f"{STRIPE_API_BASE}{path}"
        payload = None
        headers = {
            "Authorization": f"Bearer {self.secret_key}",
        }

        if params:
            encoded = urllib_parse.urlencode(params, doseq=True)
            if method.upper() == "GET":
                sep = "&" if "?" in url else "?"
                url = f"{url}{sep}{encoded}"
            else:
                payload = encoded.encode("utf-8")
                headers["Content-Type"] = "application/x-www-form-urlencoded"
        if idempotency_key:
            headers["Idempotency-Key"] = idempotency_key

        req = urllib_request.Request(url, data=payload, method=method.upper(), headers=headers)
        try:
            with urllib_request.urlopen(req, timeout=20) as response:
                raw = response.read().decode("utf-8")
                data = json.loads(raw) if raw else {}
                if not isinstance(data, dict):
                    raise ValueError("Réponse Stripe invalide.")
                return data
        except urllib_error.HTTPError as exc:
            raw = exc.read().decode("utf-8", errors="replace")
            message = f"Stripe HTTP {exc.code}"
            try:
                payload = json.loads(raw) if raw else {}
                if isinstance(payload, dict):
                    err = payload.get("error")
                    if isinstance(err, dict) and err.get("message"):
                        message = str(err["message"])
            except json.JSONDecodeError:
                pass
            raise ValueError(message) from exc
        except urllib_error.URLError as exc:
            raise ValueError("Impossible de joindre Stripe.") from exc

    def create_customer(self, *, name: str, email: str, user_id: int) -> str:
        payload = self._request(
            "POST",
            "/customers",
            params=[
                ("name", name),
                ("email", email),
                ("metadata[user_id]", str(int(user_id))),
            ],
            idempotency_key=f"create-customer-user-{int(user_id)}",
        )
        customer_id = str(payload.get("id") or "").strip()
        if not customer_id:
            raise ValueError("Création client Stripe échouée.")
        return customer_id

    def create_checkout_session(
        self,
        *,
        customer_id: str,
        user_id: int,
        tier: str,
        price_id: str,
        quantity: int,
        success_url: str,
        cancel_url: str,
    ) -> dict:
        params: list[tuple[str, str]] = [
            ("mode", "subscription"),
            ("customer", customer_id),
            ("success_url", success_url),
            ("cancel_url", cancel_url),
            ("allow_promotion_codes", "true"),
            ("client_reference_id", str(int(user_id))),
            ("line_items[0][price]", price_id),
            ("line_items[0][quantity]", str(max(1, int(quantity)))),
            ("metadata[user_id]", str(int(user_id))),
            ("metadata[tier]", tier),
            ("subscription_data[metadata][user_id]", str(int(user_id))),
            ("subscription_data[metadata][tier]", tier),
        ]
        return self._request(
            "POST",
            "/checkout/sessions",
            params=params,
            idempotency_key=f"checkout-user-{int(user_id)}-{tier}-{max(1, int(quantity))}-{int(time.time()) // 15}",
        )

    def create_billing_portal_session(self, *, customer_id: str, return_url: str) -> dict:
        return self._request(
            "POST",
            "/billing_portal/sessions",
            params=[("customer", customer_id), ("return_url", return_url)],
        )

    def retrieve_subscription(self, subscription_id: str) -> dict:
        return self._request("GET", f"/subscriptions/{subscription_id}")


class MailNotifier:
    def __init__(
        self,
        *,
        host: str,
        port: int,
        secure: bool,
        username: str,
        password: str,
        from_email: str,
        from_name: str,
        notify_to: str,
    ) -> None:
        self.host = str(host or "").strip()
        self.port = max(1, int(port))
        self.secure = bool(secure)
        self.username = str(username or "").strip()
        self.password = str(password or "")
        self.from_email = str(from_email or "").strip()
        self.from_name = str(from_name or "").strip() or "IOSYS"
        self.notify_to = str(notify_to or "").strip()

    @property
    def configured(self) -> bool:
        if not (self.host and self.port and self.from_email and self.notify_to):
            return False
        if self.username and not self.password:
            return False
        return True

    def send_internal_notification(self, *, subject: str, body: str) -> None:
        if not self.configured:
            raise ValueError("SMTP non configuré.")

        message = EmailMessage()
        message["Subject"] = str(subject or "").strip()
        message["From"] = formataddr((self.from_name, self.from_email))
        message["To"] = self.notify_to
        message.set_content(str(body or "").strip() + "\n")

        if self.secure:
            smtp: smtplib.SMTP = smtplib.SMTP_SSL(
                self.host,
                self.port,
                timeout=15,
                context=ssl.create_default_context(),
            )
        else:
            smtp = smtplib.SMTP(self.host, self.port, timeout=15)

        with smtp:
            smtp.ehlo()
            if not self.secure and smtp.has_extn("starttls"):
                smtp.starttls(context=ssl.create_default_context())
                smtp.ehlo()
            if self.username:
                smtp.login(self.username, self.password)
            smtp.send_message(message)


class AppDB:
    def __init__(self, db_path: Path) -> None:
        self.db_path = db_path
        self.db_path.parent.mkdir(parents=True, exist_ok=True)
        self._init_db()

    def _connect(self) -> sqlite3.Connection:
        conn = sqlite3.connect(self.db_path)
        conn.row_factory = sqlite3.Row
        return conn

    def _init_db(self) -> None:
        with self._connect() as conn:
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    email TEXT NOT NULL UNIQUE,
                    password_salt TEXT NOT NULL,
                    password_hash TEXT NOT NULL,
                    server_port TEXT NOT NULL DEFAULT '32779',
                    server_path TEXT NOT NULL DEFAULT '/audit',
                    created_at INTEGER NOT NULL,
                    trial_exempt INTEGER NOT NULL DEFAULT 0
                )
                """
            )
            conn.execute(
                """
                UPDATE users
                SET server_port = '32779'
                WHERE server_port = '57779'
                """
            )
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS sessions (
                    token TEXT PRIMARY KEY,
                    user_id INTEGER NOT NULL,
                    expires_at INTEGER NOT NULL,
                    created_at INTEGER NOT NULL,
                    FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
                )
                """
            )
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS entries (
                    user_id INTEGER NOT NULL,
                    entry_id TEXT NOT NULL,
                    payload TEXT NOT NULL,
                    updated_at INTEGER NOT NULL,
                    PRIMARY KEY(user_id, entry_id),
                    FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
                )
                """
            )
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS invite_codes (
                    code TEXT PRIMARY KEY,
                    max_uses INTEGER,
                    used_count INTEGER NOT NULL DEFAULT 0,
                    expires_at INTEGER,
                    active INTEGER NOT NULL DEFAULT 1,
                    note TEXT NOT NULL DEFAULT '',
                    created_at INTEGER NOT NULL
                )
                """
            )
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS app_settings (
                    key TEXT PRIMARY KEY,
                    value TEXT NOT NULL
                )
                """
            )
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS billing_subscriptions (
                    stripe_subscription_id TEXT PRIMARY KEY,
                    user_id INTEGER NOT NULL,
                    stripe_customer_id TEXT NOT NULL,
                    status TEXT NOT NULL,
                    plan TEXT NOT NULL DEFAULT '',
                    quantity INTEGER NOT NULL DEFAULT 1,
                    current_period_end INTEGER,
                    cancel_at_period_end INTEGER NOT NULL DEFAULT 0,
                    created_at INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL,
                    FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
                )
                """
            )
            conn.execute(
                """
                CREATE INDEX IF NOT EXISTS idx_billing_subscriptions_user_id
                ON billing_subscriptions(user_id)
                """
            )
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS billing_webhook_events (
                    event_id TEXT PRIMARY KEY,
                    processed_at INTEGER NOT NULL
                )
                """
            )
            user_columns = {row["name"] for row in conn.execute("PRAGMA table_info(users)").fetchall()}
            if "trial_exempt" not in user_columns:
                conn.execute("ALTER TABLE users ADD COLUMN trial_exempt INTEGER NOT NULL DEFAULT 0")
            if "stripe_customer_id" not in user_columns:
                conn.execute("ALTER TABLE users ADD COLUMN stripe_customer_id TEXT")

            legacy_row = conn.execute(
                "SELECT value FROM app_settings WHERE key = ?",
                (LEGACY_UNLIMITED_USER_ID_MAX_KEY,),
            ).fetchone()
            if legacy_row is None:
                max_user_row = conn.execute("SELECT MAX(id) AS max_id FROM users").fetchone()
                max_user_id = int(max_user_row["max_id"] or 0) if max_user_row else 0
                conn.execute(
                    "INSERT INTO app_settings (key, value) VALUES (?, ?)",
                    (LEGACY_UNLIMITED_USER_ID_MAX_KEY, str(max_user_id)),
                )
            conn.commit()

    def _legacy_unlimited_user_id_max(self, conn: sqlite3.Connection) -> int:
        row = conn.execute(
            "SELECT value FROM app_settings WHERE key = ?",
            (LEGACY_UNLIMITED_USER_ID_MAX_KEY,),
        ).fetchone()
        if row is None:
            return 0
        try:
            return max(0, int(str(row["value"]).strip()))
        except (TypeError, ValueError):
            return 0

    @staticmethod
    def _hash_password(password: str, salt_hex: str | None = None) -> tuple[str, str]:
        salt = bytes.fromhex(salt_hex) if salt_hex else os.urandom(16)
        digest = hashlib.pbkdf2_hmac("sha256", password.encode("utf-8"), salt, 210_000)
        return salt.hex(), digest.hex()

    @staticmethod
    def _verify_password(password: str, salt_hex: str, hash_hex: str) -> bool:
        _, computed_hash = AppDB._hash_password(password, salt_hex)
        return hmac.compare_digest(computed_hash, hash_hex)

    @staticmethod
    def _user_public_dict(row: sqlite3.Row | None) -> dict | None:
        if row is None:
            return None
        return {
            "id": int(row["id"]),
            "name": row["name"],
            "email": row["email"],
        }

    def _cleanup_expired_sessions(self, conn: sqlite3.Connection) -> None:
        conn.execute("DELETE FROM sessions WHERE expires_at <= ?", (now_seconds(),))

    def _generate_invite_code_candidate(self) -> str:
        chunks = []
        for _ in range(3):
            chunk = "".join(secrets.choice(INVITE_ALPHABET) for _ in range(4))
            chunks.append(chunk)
        return "INV-" + "-".join(chunks)

    def _allocate_invite_code(self, conn: sqlite3.Connection) -> str:
        for _ in range(30):
            code = self._generate_invite_code_candidate()
            exists = conn.execute("SELECT 1 FROM invite_codes WHERE code = ? LIMIT 1", (code,)).fetchone()
            if exists is None:
                return code
        raise ValueError("Impossible de générer un code invité unique.")

    def generate_invite_codes(
        self,
        *,
        count: int = 1,
        max_uses: int = 1,
        expires_in_days: int | None = None,
        note: str = "",
    ) -> list[str]:
        if count < 1 or count > 100:
            raise ValueError("Le nombre de codes doit être compris entre 1 et 100.")
        if max_uses < 1:
            raise ValueError("max_uses doit être supérieur ou égal à 1.")
        if expires_in_days is not None and expires_in_days < 1:
            raise ValueError("expires_in_days doit être supérieur ou égal à 1.")

        created_at = now_seconds()
        expires_at = created_at + (expires_in_days * 24 * 60 * 60) if expires_in_days is not None else None
        clean_note = note.strip()
        codes: list[str] = []

        with self._connect() as conn:
            for _ in range(count):
                code = self._allocate_invite_code(conn)
                conn.execute(
                    """
                    INSERT INTO invite_codes (code, max_uses, used_count, expires_at, active, note, created_at)
                    VALUES (?, ?, 0, ?, 1, ?, ?)
                    """,
                    (code, max_uses, expires_at, clean_note, created_at),
                )
                codes.append(code)
            conn.commit()

        return codes

    def _consume_invite_code(self, conn: sqlite3.Connection, invite_code: str) -> bool:
        normalized = invite_code.strip().upper()
        if not normalized:
            return False

        row = conn.execute(
            """
            SELECT code, max_uses, used_count, expires_at, active
            FROM invite_codes
            WHERE code = ?
            """,
            (normalized,),
        ).fetchone()
        if row is None or int(row["active"] or 0) != 1:
            raise ValueError("Code invité invalide, expiré ou déjà utilisé.")

        current_time = now_seconds()
        expires_at_raw = row["expires_at"]
        expires_at = int(expires_at_raw) if expires_at_raw is not None else None
        if expires_at is not None and expires_at <= current_time:
            conn.execute("UPDATE invite_codes SET active = 0 WHERE code = ?", (normalized,))
            raise ValueError("Code invité invalide, expiré ou déjà utilisé.")

        used_count = int(row["used_count"] or 0)
        max_uses_raw = row["max_uses"]
        max_uses = int(max_uses_raw) if max_uses_raw is not None else None
        if max_uses is not None and used_count >= max_uses:
            conn.execute("UPDATE invite_codes SET active = 0 WHERE code = ?", (normalized,))
            raise ValueError("Code invité invalide, expiré ou déjà utilisé.")

        new_used_count = used_count + 1
        new_active = 1
        if max_uses is not None and new_used_count >= max_uses:
            new_active = 0
        conn.execute(
            "UPDATE invite_codes SET used_count = ?, active = ? WHERE code = ?",
            (new_used_count, new_active, normalized),
        )
        return True

    def create_user(self, name: str, email: str, password: str, invite_code: str | None = None) -> int:
        email_normalized = email.strip().lower()
        salt_hex, hash_hex = self._hash_password(password)
        created_at = now_seconds()
        trial_exempt = 0

        with self._connect() as conn:
            try:
                invite = (invite_code or "").strip()
                if invite:
                    self._consume_invite_code(conn, invite)
                    trial_exempt = 1
                cursor = conn.execute(
                    """
                    INSERT INTO users (
                        name,
                        email,
                        password_salt,
                        password_hash,
                        server_port,
                        server_path,
                        created_at,
                        trial_exempt
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    (
                        name.strip(),
                        email_normalized,
                        salt_hex,
                        hash_hex,
                        "32779",
                        "/audit",
                        created_at,
                        trial_exempt,
                    ),
                )
                conn.commit()
            except ValueError:
                conn.rollback()
                raise
            except sqlite3.IntegrityError as exc:
                conn.rollback()
                raise ValueError("Cet email est déjà utilisé.") from exc

            return int(cursor.lastrowid)

    def authenticate_user(self, email: str, password: str) -> dict | None:
        email_normalized = email.strip().lower()

        with self._connect() as conn:
            row = conn.execute(
                "SELECT * FROM users WHERE email = ?",
                (email_normalized,),
            ).fetchone()

            if row is None:
                return None
            if not self._verify_password(password, row["password_salt"], row["password_hash"]):
                return None

            return self._user_public_dict(row)

    def get_user_by_id(self, user_id: int) -> dict | None:
        with self._connect() as conn:
            row = conn.execute("SELECT * FROM users WHERE id = ?", (int(user_id),)).fetchone()
            return self._user_public_dict(row)

    def get_user_billing_profile(self, user_id: int) -> dict | None:
        with self._connect() as conn:
            row = conn.execute(
                "SELECT id, name, email, stripe_customer_id FROM users WHERE id = ?",
                (int(user_id),),
            ).fetchone()
        if row is None:
            return None
        return {
            "id": int(row["id"]),
            "name": str(row["name"] or ""),
            "email": str(row["email"] or ""),
            "stripe_customer_id": str(row["stripe_customer_id"] or "").strip(),
        }

    def update_user_stripe_customer_id(self, user_id: int, stripe_customer_id: str) -> None:
        customer_id = str(stripe_customer_id or "").strip()
        if not customer_id:
            return
        with self._connect() as conn:
            conn.execute(
                "UPDATE users SET stripe_customer_id = ? WHERE id = ?",
                (customer_id, int(user_id)),
            )
            conn.commit()

    def get_user_id_by_stripe_customer_id(self, stripe_customer_id: str) -> int | None:
        customer_id = str(stripe_customer_id or "").strip()
        if not customer_id:
            return None
        with self._connect() as conn:
            row = conn.execute(
                "SELECT id FROM users WHERE stripe_customer_id = ? LIMIT 1",
                (customer_id,),
            ).fetchone()
        if row is None:
            return None
        return int(row["id"])

    def upsert_billing_subscription(
        self,
        *,
        user_id: int,
        stripe_subscription_id: str,
        stripe_customer_id: str,
        status: str,
        plan: str,
        quantity: int,
        current_period_end: int | None,
        cancel_at_period_end: bool,
    ) -> None:
        subscription_id = str(stripe_subscription_id or "").strip()
        customer_id = str(stripe_customer_id or "").strip()
        if not subscription_id or not customer_id:
            raise ValueError("Subscription Stripe invalide.")

        now_ts = now_seconds()
        with self._connect() as conn:
            conn.execute(
                """
                INSERT INTO billing_subscriptions (
                    stripe_subscription_id,
                    user_id,
                    stripe_customer_id,
                    status,
                    plan,
                    quantity,
                    current_period_end,
                    cancel_at_period_end,
                    created_at,
                    updated_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(stripe_subscription_id)
                DO UPDATE SET
                    user_id = excluded.user_id,
                    stripe_customer_id = excluded.stripe_customer_id,
                    status = excluded.status,
                    plan = excluded.plan,
                    quantity = excluded.quantity,
                    current_period_end = excluded.current_period_end,
                    cancel_at_period_end = excluded.cancel_at_period_end,
                    updated_at = excluded.updated_at
                """,
                (
                    subscription_id,
                    int(user_id),
                    customer_id,
                    str(status or "").strip().lower(),
                    str(plan or "").strip().lower(),
                    max(1, int(quantity)),
                    int(current_period_end) if current_period_end is not None else None,
                    1 if cancel_at_period_end else 0,
                    now_ts,
                    now_ts,
                ),
            )
            conn.commit()

    def get_active_subscription(self, user_id: int) -> dict | None:
        with self._connect() as conn:
            row = conn.execute(
                """
                SELECT stripe_subscription_id, stripe_customer_id, status, plan, quantity, current_period_end, cancel_at_period_end
                FROM billing_subscriptions
                WHERE user_id = ?
                ORDER BY updated_at DESC
                """,
                (int(user_id),),
            ).fetchone()
        if row is None:
            return None
        status = str(row["status"] or "").strip().lower()
        if status not in STRIPE_SUB_ACTIVE_STATUSES:
            return None
        return {
            "stripe_subscription_id": str(row["stripe_subscription_id"] or ""),
            "stripe_customer_id": str(row["stripe_customer_id"] or ""),
            "status": status,
            "plan": str(row["plan"] or ""),
            "quantity": int(row["quantity"] or 1),
            "current_period_end": int(row["current_period_end"]) if row["current_period_end"] is not None else None,
            "cancel_at_period_end": bool(int(row["cancel_at_period_end"] or 0)),
        }

    def get_latest_subscription(self, user_id: int) -> dict | None:
        with self._connect() as conn:
            row = conn.execute(
                """
                SELECT stripe_subscription_id, stripe_customer_id, status, plan, quantity, current_period_end, cancel_at_period_end
                FROM billing_subscriptions
                WHERE user_id = ?
                ORDER BY updated_at DESC
                LIMIT 1
                """,
                (int(user_id),),
            ).fetchone()
        if row is None:
            return None
        return {
            "stripe_subscription_id": str(row["stripe_subscription_id"] or ""),
            "stripe_customer_id": str(row["stripe_customer_id"] or ""),
            "status": str(row["status"] or "").strip().lower(),
            "plan": str(row["plan"] or ""),
            "quantity": int(row["quantity"] or 1),
            "current_period_end": int(row["current_period_end"]) if row["current_period_end"] is not None else None,
            "cancel_at_period_end": bool(int(row["cancel_at_period_end"] or 0)),
        }

    def mark_webhook_event_processed(self, event_id: str) -> bool:
        normalized = str(event_id or "").strip()
        if not normalized:
            return False
        with self._connect() as conn:
            existing = conn.execute(
                "SELECT 1 FROM billing_webhook_events WHERE event_id = ? LIMIT 1",
                (normalized,),
            ).fetchone()
            if existing is not None:
                return False
            conn.execute(
                "INSERT INTO billing_webhook_events (event_id, processed_at) VALUES (?, ?)",
                (normalized, now_seconds()),
            )
            conn.commit()
            return True

    def is_webhook_event_processed(self, event_id: str) -> bool:
        normalized = str(event_id or "").strip()
        if not normalized:
            return False
        with self._connect() as conn:
            row = conn.execute(
                "SELECT 1 FROM billing_webhook_events WHERE event_id = ? LIMIT 1",
                (normalized,),
            ).fetchone()
        return row is not None

    def create_session(self, user_id: int) -> str:
        token = secrets.token_urlsafe(40)
        created_at = now_seconds()
        expires_at = created_at + SESSION_TTL_SECONDS

        with self._connect() as conn:
            conn.execute(
                "INSERT INTO sessions (token, user_id, expires_at, created_at) VALUES (?, ?, ?, ?)",
                (token, int(user_id), expires_at, created_at),
            )
            conn.commit()

        return token

    def get_user_by_token(self, token: str) -> dict | None:
        with self._connect() as conn:
            self._cleanup_expired_sessions(conn)
            row = conn.execute(
                """
                SELECT u.*
                FROM sessions s
                JOIN users u ON u.id = s.user_id
                WHERE s.token = ? AND s.expires_at > ?
                """,
                (token, now_seconds()),
            ).fetchone()
            conn.commit()
            return self._user_public_dict(row)

    def delete_session(self, token: str) -> None:
        with self._connect() as conn:
            conn.execute("DELETE FROM sessions WHERE token = ?", (token,))
            conn.commit()

    def list_entries(self, user_id: int) -> list[dict]:
        with self._connect() as conn:
            rows = conn.execute(
                "SELECT payload FROM entries WHERE user_id = ? ORDER BY updated_at DESC",
                (int(user_id),),
            ).fetchall()

        entries: list[dict] = []
        for row in rows:
            try:
                payload = json.loads(row["payload"])
                if isinstance(payload, dict):
                    entries.append(payload)
            except json.JSONDecodeError:
                continue
        return entries

    def upsert_entry(self, user_id: int, entry: dict) -> None:
        entry_id = str(entry.get("id", "")).strip()
        if not entry_id:
            raise ValueError("ID d'entrée manquant.")

        payload = json.dumps(entry, ensure_ascii=False)
        updated_at = int(time.time() * 1000)

        with self._connect() as conn:
            conn.execute(
                """
                INSERT INTO entries (user_id, entry_id, payload, updated_at)
                VALUES (?, ?, ?, ?)
                ON CONFLICT(user_id, entry_id)
                DO UPDATE SET payload = excluded.payload, updated_at = excluded.updated_at
                """,
                (int(user_id), entry_id, payload, updated_at),
            )
            conn.commit()

    def user_has_entry(self, user_id: int, entry_id: str) -> bool:
        with self._connect() as conn:
            row = conn.execute(
                "SELECT 1 FROM entries WHERE user_id = ? AND entry_id = ? LIMIT 1",
                (int(user_id), str(entry_id).strip()),
            ).fetchone()
        return row is not None

    def get_entry(self, user_id: int, entry_id: str) -> dict | None:
        with self._connect() as conn:
            row = conn.execute(
                "SELECT payload FROM entries WHERE user_id = ? AND entry_id = ? LIMIT 1",
                (int(user_id), str(entry_id).strip()),
            ).fetchone()
        if row is None:
            return None
        try:
            payload = json.loads(row["payload"])
        except json.JSONDecodeError:
            return None
        return payload if isinstance(payload, dict) else None

    def get_server_config(self, user_id: int) -> dict:
        with self._connect() as conn:
            row = conn.execute(
                "SELECT server_port, server_path FROM users WHERE id = ?",
                (int(user_id),),
            ).fetchone()

        if row is None:
            return {"port": "32779", "path": "/audit"}

        return {
            "port": row["server_port"] or "32779",
            "path": row["server_path"] or "/audit",
        }

    def update_server_config(self, user_id: int, port: str, path: str) -> dict:
        port_value = str(port).strip() or "32779"
        path_value = str(path).strip() or "/audit"

        with self._connect() as conn:
            conn.execute(
                "UPDATE users SET server_port = ?, server_path = ? WHERE id = ?",
                (port_value, path_value, int(user_id)),
            )
            conn.commit()

        return {"port": port_value, "path": path_value}

    def get_trial_status(self, user_id: int) -> dict:
        with self._connect() as conn:
            row = conn.execute(
                "SELECT created_at, trial_exempt FROM users WHERE id = ?",
                (int(user_id),),
            ).fetchone()
            legacy_unlimited_user_id_max = self._legacy_unlimited_user_id_max(conn)

        created_at = int(row["created_at"]) if row and row["created_at"] else now_seconds()
        trial_exempt = bool(int(row["trial_exempt"] or 0)) if row else False
        legacy_unlimited = int(user_id) <= legacy_unlimited_user_id_max
        active_subscription = self.get_active_subscription(int(user_id))

        if active_subscription is not None:
            return {
                "trial_days": TRIAL_DAYS,
                "started_at": created_at,
                "expires_at": None,
                "remaining_seconds": 0,
                "active": True,
                "bypass": True,
                "bypass_reason": "subscription",
                "subscription": active_subscription,
            }

        bypass = trial_exempt or legacy_unlimited
        if bypass:
            return {
                "trial_days": TRIAL_DAYS,
                "started_at": created_at,
                "expires_at": None,
                "remaining_seconds": 0,
                "active": True,
                "bypass": True,
                "bypass_reason": "invite_code" if trial_exempt else "legacy",
                "subscription": active_subscription,
            }
        expires_at = created_at + TRIAL_DURATION_SECONDS
        remaining_seconds = max(0, expires_at - now_seconds())
        return {
            "trial_days": TRIAL_DAYS,
            "started_at": created_at,
            "expires_at": expires_at,
            "remaining_seconds": remaining_seconds,
            "active": remaining_seconds > 0,
            "bypass": False,
            "bypass_reason": None,
            "subscription": active_subscription,
        }


class AppHandler(BaseHTTPRequestHandler):
    db: AppDB | None = None
    static_dir: Path | None = None
    stripe: StripeClient | None = None
    mailer: MailNotifier | None = None
    protocol_version = "HTTP/1.1"

    def _send_json(self, status_code: int, payload: dict) -> None:
        body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(status_code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header(
            "Access-Control-Allow-Headers",
            "Authorization, Content-Type, X-Admin-Secret, X-Idempotency-Key, Stripe-Signature",
        )
        self.send_header("Access-Control-Allow-Methods", "GET, POST, PUT, OPTIONS")
        self.end_headers()
        self.wfile.write(body)

    def _trial_status_for_user(self, user_id: int) -> dict:
        assert self.db is not None
        return self.db.get_trial_status(int(user_id))

    def _require_active_trial(self, user_id: int) -> bool:
        trial = self._trial_status_for_user(user_id)
        if trial["active"]:
            return True
        self._send_json(
            402,
            {
                "error": f"Votre essai de {TRIAL_DAYS} jours est expiré. Passez à une offre payante pour continuer.",
                "code": "TRIAL_EXPIRED",
                "trial": trial,
            },
        )
        return False

    def _require_invite_admin(self) -> bool:
        if not INVITE_ADMIN_SECRET:
            return True
        provided = (self.headers.get("X-Admin-Secret") or "").strip()
        if provided and hmac.compare_digest(provided, INVITE_ADMIN_SECRET):
            return True
        self._send_json(403, {"error": "Accès administrateur requis pour générer des codes invités."})
        return False

    @staticmethod
    def _is_http_url(value: str) -> bool:
        normalized = str(value or "").strip().lower()
        return normalized.startswith("http://") or normalized.startswith("https://")

    def _read_raw_body(self) -> bytes:
        content_length_raw = self.headers.get("Content-Length", "0").strip() or "0"
        try:
            content_length = int(content_length_raw)
        except ValueError as exc:
            raise ValueError("Content-Length invalide") from exc
        if content_length < 0:
            raise ValueError("Content-Length invalide")
        if content_length > MAX_BODY_BYTES:
            raise ValueError("Payload trop volumineux")
        if content_length == 0:
            return b""
        return self.rfile.read(content_length)

    def _resolve_checkout_urls(self, tier: str) -> tuple[str, str]:
        base_url = self.headers.get("Origin") or self._base_public_url()
        if not self._is_http_url(base_url):
            raise ValueError("Impossible de déterminer l'URL de retour du checkout.")
        base = base_url.rstrip("/")
        success_url = f"{base}/tarifs?checkout=success&tier={quote(tier)}&session_id={{CHECKOUT_SESSION_ID}}"
        cancel_url = f"{base}/tarifs?checkout=cancel&tier={quote(tier)}"
        return success_url, cancel_url

    def _resolve_plan_price(self, tier: str) -> tuple[str, str]:
        normalized = str(tier or "").strip().lower()
        if normalized == TIER_NORMAL:
            if not STRIPE_PRICE_ID_NORMAL:
                raise ValueError("Prix Stripe (Normal) non configuré.")
            return normalized, STRIPE_PRICE_ID_NORMAL
        if normalized == TIER_PRO:
            if not STRIPE_PRICE_ID_PRO:
                raise ValueError("Prix Stripe (Pro) non configuré.")
            return normalized, STRIPE_PRICE_ID_PRO
        raise ValueError("Tier invalide. Utilisez 'normal' ou 'pro'.")

    @staticmethod
    def _safe_int(value: object, default: int = 0) -> int:
        try:
            return int(value)  # type: ignore[arg-type]
        except (TypeError, ValueError):
            return default

    @staticmethod
    def _format_timestamp(ts: int | None) -> str:
        if ts is None:
            return "N/A"
        return time.strftime("%Y-%m-%d %H:%M:%S", time.localtime(int(ts)))

    def _send_internal_notification(self, *, subject: str, lines: list[str]) -> None:
        if self.mailer is None or not self.mailer.configured:
            return
        body = "\n".join(str(line) for line in lines if str(line).strip())
        if not body:
            return
        try:
            self.mailer.send_internal_notification(subject=subject, body=body)
        except Exception as exc:  # noqa: BLE001
            print(f"mail notification failed: {exc}")

    def _notify_signup(self, payload: dict, user: dict | None, trial: dict | None) -> None:
        user_id = self._safe_int((user or {}).get("id"), default=0)
        mode = f"Essai gratuit ({TRIAL_DAYS} jours)"
        bypass_reason = str((trial or {}).get("bypass_reason") or "").strip().lower()
        if bypass_reason == "invite_code":
            mode = "Inscription avec code invite (acces illimite)"

        company = str(
            payload.get("company")
            or payload.get("company_name")
            or payload.get("societe")
            or payload.get("raison_sociale")
            or ""
        ).strip()
        phone = str(payload.get("phone") or payload.get("telephone") or payload.get("mobile") or "").strip()
        siret = str(payload.get("siret") or "").strip()

        lines = [
            "Nouvelle inscription Phi",
            "",
            f"Type: {mode}",
            f"Compte ID: {user_id or 'N/A'}",
            f"Nom: {str((user or {}).get('name') or payload.get('name') or '').strip() or 'N/A'}",
            f"Email: {str((user or {}).get('email') or payload.get('email') or '').strip() or 'N/A'}",
        ]
        if company:
            lines.append(f"Societe: {company}")
        if phone:
            lines.append(f"Telephone: {phone}")
        if siret:
            lines.append(f"SIRET: {siret}")
        lines.extend(
            [
                f"Date creation: {self._format_timestamp(self._safe_int((trial or {}).get('started_at'), default=now_seconds()))}",
                f"Source: {'signup'}",
            ]
        )
        self._send_internal_notification(
            subject="[Phi] Nouvelle inscription",
            lines=lines,
        )

    def _notify_paid_checkout(self, event_object: dict) -> None:
        assert self.db is not None

        metadata = event_object.get("metadata") if isinstance(event_object.get("metadata"), dict) else {}
        customer_details = (
            event_object.get("customer_details") if isinstance(event_object.get("customer_details"), dict) else {}
        )
        customer_id = str(event_object.get("customer") or "").strip()
        subscription_id = str(event_object.get("subscription") or "").strip()
        user_id = self._safe_int(event_object.get("client_reference_id"), default=0)
        if user_id <= 0:
            user_id = self._safe_int(metadata.get("user_id"), default=0)

        user_profile = self.db.get_user_billing_profile(user_id) if user_id > 0 else None
        latest_subscription = self.db.get_latest_subscription(user_id) if user_id > 0 else None

        plan = str((latest_subscription or {}).get("plan") or metadata.get("tier") or "").strip().lower()
        quantity = max(
            1,
            self._safe_int(
                (latest_subscription or {}).get("quantity"),
                default=self._safe_int(metadata.get("quantity"), default=1),
            ),
        )
        plan_label = {
            TIER_NORMAL: "Normal",
            TIER_PRO: "Pro",
        }.get(plan, plan or "N/A")

        amount_total = self._safe_int(event_object.get("amount_total"), default=0)
        amount_eur = f"{amount_total / 100:.2f} EUR" if amount_total > 0 else "N/A"

        lines = [
            "Nouvel abonnement Phi confirme",
            "",
            "Type: Paiement confirme",
            f"Plan: {plan_label}",
            f"Quantite: {quantity}",
            f"Montant initial: {amount_eur}",
            f"Compte ID: {user_id or 'N/A'}",
            f"Nom: {str((user_profile or {}).get('name') or customer_details.get('name') or '').strip() or 'N/A'}",
            (
                f"Email: "
                f"{str((user_profile or {}).get('email') or customer_details.get('email') or '').strip() or 'N/A'}"
            ),
            f"Stripe customer: {customer_id or 'N/A'}",
            f"Stripe subscription: {subscription_id or 'N/A'}",
            f"Date paiement: {self._format_timestamp(now_seconds())}",
            "Source: stripe checkout.session.completed",
        ]
        self._send_internal_notification(
            subject="[Phi] Nouvel abonnement payant",
            lines=lines,
        )

    def _plan_from_price_id(self, price_id: str, fallback: str = "") -> str:
        normalized = str(price_id or "").strip()
        if normalized and normalized == STRIPE_PRICE_ID_NORMAL:
            return TIER_NORMAL
        if normalized and normalized == STRIPE_PRICE_ID_PRO:
            return TIER_PRO
        return str(fallback or "").strip().lower()

    def _verify_stripe_signature(self, raw_body: bytes, signature_header: str) -> bool:
        if not STRIPE_WEBHOOK_SECRET:
            return False
        header = str(signature_header or "").strip()
        if not header:
            return False

        parts = [part.strip() for part in header.split(",") if "=" in part]
        timestamp = None
        candidates: list[str] = []
        for part in parts:
            key, value = part.split("=", 1)
            key = key.strip()
            value = value.strip()
            if key == "t":
                timestamp = value
            elif key == "v1":
                candidates.append(value)
        if not timestamp or not candidates:
            return False

        ts_int = self._safe_int(timestamp, default=0)
        if ts_int <= 0:
            return False
        if abs(now_seconds() - ts_int) > STRIPE_WEBHOOK_TOLERANCE_SECONDS:
            return False

        signed_payload = f"{ts_int}.{raw_body.decode('utf-8', errors='replace')}".encode("utf-8")
        expected = hmac.new(
            STRIPE_WEBHOOK_SECRET.encode("utf-8"),
            signed_payload,
            hashlib.sha256,
        ).hexdigest()
        return any(hmac.compare_digest(expected, candidate) for candidate in candidates)

    def _sync_subscription_from_stripe_object(self, subscription: dict) -> None:
        assert self.db is not None

        sub_id = str(subscription.get("id") or "").strip()
        customer_id = str(subscription.get("customer") or "").strip()
        status = str(subscription.get("status") or "").strip().lower()
        metadata = subscription.get("metadata") if isinstance(subscription.get("metadata"), dict) else {}
        user_id = self._safe_int(metadata.get("user_id"), default=0)
        if user_id <= 0 and customer_id:
            found = self.db.get_user_id_by_stripe_customer_id(customer_id)
            user_id = int(found or 0)
        if user_id <= 0 or not sub_id or not customer_id:
            return

        plan = str(metadata.get("tier") or "").strip().lower()
        quantity = 1
        items = subscription.get("items") if isinstance(subscription.get("items"), dict) else {}
        data_items = items.get("data") if isinstance(items.get("data"), list) else []
        if data_items:
            first_item = data_items[0] if isinstance(data_items[0], dict) else {}
            quantity = max(1, self._safe_int(first_item.get("quantity"), default=1))
            price = first_item.get("price") if isinstance(first_item.get("price"), dict) else {}
            price_id = str(price.get("id") or "").strip()
            plan = self._plan_from_price_id(price_id, fallback=plan)

        period_end = subscription.get("current_period_end")
        cancel_at_period_end = bool(subscription.get("cancel_at_period_end"))

        self.db.upsert_billing_subscription(
            user_id=user_id,
            stripe_subscription_id=sub_id,
            stripe_customer_id=customer_id,
            status=status,
            plan=plan,
            quantity=quantity,
            current_period_end=self._safe_int(period_end, default=0) or None,
            cancel_at_period_end=cancel_at_period_end,
        )
        self.db.update_user_stripe_customer_id(user_id, customer_id)

    def _handle_billing_create_checkout_session(self) -> None:
        user, _ = self._require_user()
        if user is None:
            self._send_json(401, {"error": "Session invalide."})
            return
        if self.stripe is None or not self.stripe.configured:
            self._send_json(503, {"error": "Le paiement en ligne n'est pas configuré."})
            return

        try:
            payload = self._parse_json_body()
            tier, price_id = self._resolve_plan_price(payload.get("tier", ""))
            quantity = self._safe_int(payload.get("quantity", payload.get("seats", 1)), default=1)
            if tier == TIER_NORMAL:
                quantity = 1
            elif quantity < 2:
                quantity = 2

            success_url, cancel_url = self._resolve_checkout_urls(tier)

            assert self.db is not None
            profile = self.db.get_user_billing_profile(int(user["id"]))
            if profile is None:
                raise ValueError("Utilisateur introuvable.")

            customer_id = str(profile.get("stripe_customer_id") or "").strip()
            if not customer_id:
                customer_id = self.stripe.create_customer(
                    name=str(profile.get("name") or "").strip() or str(profile.get("email") or "").strip(),
                    email=str(profile.get("email") or "").strip(),
                    user_id=int(user["id"]),
                )
                self.db.update_user_stripe_customer_id(int(user["id"]), customer_id)

            session = self.stripe.create_checkout_session(
                customer_id=customer_id,
                user_id=int(user["id"]),
                tier=tier,
                price_id=price_id,
                quantity=quantity,
                success_url=success_url,
                cancel_url=cancel_url,
            )
            session_url = str(session.get("url") or "").strip()
            session_id = str(session.get("id") or "").strip()
            if not session_url:
                raise ValueError("Stripe n'a pas renvoyé d'URL de checkout.")
        except ValueError as exc:
            self._send_json(400, {"error": str(exc)})
            return

        self._send_json(
            201,
            {
                "url": session_url,
                "session_id": session_id,
                "tier": tier,
                "quantity": quantity,
            },
        )

    def _handle_billing_create_portal_session(self) -> None:
        user, _ = self._require_user()
        if user is None:
            self._send_json(401, {"error": "Session invalide."})
            return
        if self.stripe is None or not self.stripe.configured:
            self._send_json(503, {"error": "Le portail de facturation n'est pas configuré."})
            return

        assert self.db is not None
        profile = self.db.get_user_billing_profile(int(user["id"]))
        customer_id = str(profile.get("stripe_customer_id") or "").strip() if profile else ""
        if not customer_id:
            self._send_json(404, {"error": "Aucun abonnement Stripe associé à ce compte."})
            return

        base_url = self.headers.get("Origin") or self._base_public_url()
        if not self._is_http_url(base_url):
            self._send_json(400, {"error": "URL de retour invalide."})
            return

        try:
            portal = self.stripe.create_billing_portal_session(
                customer_id=customer_id,
                return_url=f"{base_url.rstrip('/')}/",
            )
            portal_url = str(portal.get("url") or "").strip()
            if not portal_url:
                raise ValueError("Stripe n'a pas renvoyé d'URL portail.")
        except ValueError as exc:
            self._send_json(400, {"error": str(exc)})
            return

        self._send_json(201, {"url": portal_url})

    def _handle_stripe_webhook(self) -> None:
        if self.stripe is None or not self.stripe.configured:
            self._send_json(503, {"error": "Le webhook Stripe n'est pas configuré."})
            return
        if not STRIPE_WEBHOOK_SECRET:
            self._send_json(503, {"error": "STRIPE_WEBHOOK_SECRET manquant."})
            return

        try:
            raw_body = self._read_raw_body()
        except ValueError as exc:
            self._send_json(400, {"error": str(exc)})
            return

        signature = self.headers.get("Stripe-Signature", "")
        if not self._verify_stripe_signature(raw_body, signature):
            self._send_json(400, {"error": "Signature Stripe invalide."})
            return

        try:
            event = json.loads(raw_body.decode("utf-8"))
        except json.JSONDecodeError:
            self._send_json(400, {"error": "Payload webhook invalide."})
            return
        if not isinstance(event, dict):
            self._send_json(400, {"error": "Payload webhook invalide."})
            return

        event_id = str(event.get("id") or "").strip()
        event_type = str(event.get("type") or "").strip()
        event_data = event.get("data") if isinstance(event.get("data"), dict) else {}
        event_object = event_data.get("object") if isinstance(event_data.get("object"), dict) else {}

        assert self.db is not None
        if event_id and self.db.is_webhook_event_processed(event_id):
            self._send_json(200, {"received": True, "duplicate": True})
            return

        try:
            if event_type in {"customer.subscription.created", "customer.subscription.updated", "customer.subscription.deleted"}:
                self._sync_subscription_from_stripe_object(event_object)
            elif event_type == "checkout.session.completed":
                metadata = event_object.get("metadata") if isinstance(event_object.get("metadata"), dict) else {}
                customer_id = str(event_object.get("customer") or "").strip()
                user_id = self._safe_int(event_object.get("client_reference_id"), default=0)
                if user_id <= 0:
                    user_id = self._safe_int(metadata.get("user_id"), default=0)
                if user_id > 0 and customer_id:
                    self.db.update_user_stripe_customer_id(user_id, customer_id)

                subscription_id = str(event_object.get("subscription") or "").strip()
                if subscription_id:
                    subscription = self.stripe.retrieve_subscription(subscription_id)
                    if isinstance(subscription, dict):
                        self._sync_subscription_from_stripe_object(subscription)
                self._notify_paid_checkout(event_object)
            elif event_type == "invoice.payment_failed":
                subscription_id = str(event_object.get("subscription") or "").strip()
                if subscription_id:
                    subscription = self.stripe.retrieve_subscription(subscription_id)
                    if isinstance(subscription, dict):
                        self._sync_subscription_from_stripe_object(subscription)
        except ValueError as exc:
            self._send_json(400, {"error": str(exc)})
            return

        if event_id:
            self.db.mark_webhook_event_processed(event_id)
        self._send_json(200, {"received": True})

    def _send_file(self, file_path: Path, *, as_attachment: bool = False, download_name: str | None = None) -> None:
        data = file_path.read_bytes()
        mime_type, _ = mimetypes.guess_type(str(file_path))
        content_type = mime_type or "application/octet-stream"
        if content_type.startswith("text/"):
            content_type = f"{content_type}; charset=utf-8"

        self.send_response(200)
        self.send_header("Content-Type", content_type)
        self.send_header("Content-Length", str(len(data)))
        if as_attachment:
            filename = download_name or file_path.name
            self.send_header("Content-Disposition", f'attachment; filename="{filename}"')
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header(
            "Access-Control-Allow-Headers",
            "Authorization, Content-Type, X-Admin-Secret, X-Idempotency-Key, Stripe-Signature",
        )
        self.send_header("Access-Control-Allow-Methods", "GET, POST, PUT, OPTIONS")
        self.end_headers()
        self.wfile.write(data)

    def _parse_json_body(self) -> dict:
        content_length_raw = self.headers.get("Content-Length", "0").strip() or "0"
        try:
            content_length = int(content_length_raw)
        except ValueError as exc:
            raise ValueError("Content-Length invalide") from exc

        if content_length <= 0:
            return {}

        if content_length > MAX_BODY_BYTES:
            raise ValueError("Payload trop volumineux")

        raw_body = self.rfile.read(content_length)
        try:
            payload = json.loads(raw_body.decode("utf-8"))
        except json.JSONDecodeError as exc:
            raise ValueError("JSON invalide") from exc

        if not isinstance(payload, dict):
            raise ValueError("Le JSON doit être un objet")

        return payload

    def _extract_bearer_token(self) -> str | None:
        authorization = self.headers.get("Authorization", "")
        if not authorization.lower().startswith("bearer "):
            return None
        token = authorization[7:].strip()
        return token or None

    def _require_user(self) -> tuple[dict | None, str | None]:
        token = self._extract_bearer_token()
        if token is None:
            return None, None

        assert self.db is not None
        user = self.db.get_user_by_token(token)
        if user is None:
            return None, None
        return user, token

    def _require_user_from_token(self, token: str | None) -> tuple[dict | None, str | None]:
        if not token:
            return None, None
        assert self.db is not None
        user = self.db.get_user_by_token(token)
        if user is None:
            return None, None
        return user, token

    def _base_public_url(self) -> str:
        host = self.headers.get("X-Forwarded-Host") or self.headers.get("Host") or ""
        proto = self.headers.get("X-Forwarded-Proto")
        if not proto:
            proto = "https" if self.headers.get("X-Forwarded-Ssl", "").lower() == "on" else "http"
        if not host:
            return ""
        return f"{proto}://{host}"

    def _read_json_file(self, file_path: Path) -> dict | None:
        try:
            payload = json.loads(file_path.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError):
            return None
        return payload if isinstance(payload, dict) else None

    def _find_latest_entry_artifact_prefix(self, entry_id: str) -> Path | None:
        if not AUDIT_ENTRIES_DIR.exists():
            return None

        target_id = entry_id.strip()
        best_file: Path | None = None
        best_mtime = -1.0

        for json_file in AUDIT_ENTRIES_DIR.glob("*.json"):
            if json_file.name.endswith("_scenarios.json"):
                continue

            payload = self._read_json_file(json_file)
            if payload is None:
                continue

            data = payload.get("data")
            candidate_id = None
            if isinstance(data, dict):
                candidate_id = data.get("id")
            if not candidate_id:
                candidate_id = payload.get("id")

            if str(candidate_id).strip() != target_id:
                continue

            try:
                mtime = json_file.stat().st_mtime
            except OSError:
                continue

            if mtime >= best_mtime:
                best_mtime = mtime
                best_file = json_file

        return best_file

    def _entry_slug(self, entry_id: str) -> str:
        normalized = re.sub(r"[^A-Za-z0-9._-]+", "_", str(entry_id).strip())
        normalized = normalized.strip("._-")
        return normalized or "entry"

    def _entry_dossier_workspace(self, entry_id: str) -> Path:
        return LICIEL_OUTPUT_ROOT / self._entry_slug(entry_id)

    def _entry_dossier_zip_path(self, entry_id: str) -> Path:
        slug = self._entry_slug(entry_id)
        return self._entry_dossier_workspace(entry_id) / f"{slug}.zip"

    def _dossier_download_name(self, entry_id: str) -> str:
        return f"{self._entry_slug(entry_id)}_dossier.zip"

    def _generate_dossier_package_for_entry(self, entry: dict) -> tuple[bool, str | None]:
        entry_id = str(entry.get("id", "")).strip()
        if not entry_id:
            return False, "ID d'entrée manquant."
        if not LICIEL_GENERATOR_SCRIPT.exists():
            return False, "Script générateur Liciel introuvable."
        if not LICIEL_TEMPLATE_ROOT.exists():
            return False, "Template Liciel introuvable sur le serveur."

        workspace = self._entry_dossier_workspace(entry_id)
        workspace.mkdir(parents=True, exist_ok=True)
        payload_file = workspace / "entry_payload.json"
        output_root = workspace / "dossier"
        zip_path = self._entry_dossier_zip_path(entry_id)

        try:
            payload_file.write_text(json.dumps(entry, ensure_ascii=False, indent=2), encoding="utf-8")
        except OSError as exc:
            return False, f"Impossible d'écrire le JSON d'entrée: {exc}"

        cmd = [
            "python3",
            str(LICIEL_GENERATOR_SCRIPT),
            "--entry-json",
            str(payload_file),
            "--template-root",
            str(LICIEL_TEMPLATE_ROOT),
            "--output-root",
            str(output_root),
            "--overwrite",
        ]
        result = subprocess.run(cmd, capture_output=True, text=True)
        if result.returncode != 0:
            error_text = (result.stderr or result.stdout or "").strip()
            return False, error_text or "Échec de génération du dossier Liciel."

        try:
            if zip_path.exists():
                zip_path.unlink()
            archive_path = shutil.make_archive(
                str(zip_path.with_suffix("")),
                "zip",
                root_dir=output_root.parent,
                base_dir=output_root.name,
            )
        except OSError as exc:
            return False, f"Erreur de création du ZIP Liciel: {exc}"

        if Path(archive_path).exists():
            return True, None
        return False, "ZIP du dossier Liciel introuvable après génération."

    def _build_audit_report_response(self, entry_id: str, token: str | None) -> dict:
        dossier_zip = self._entry_dossier_zip_path(entry_id)
        base_url = self._base_public_url()
        dossier_query = f"entry_id={quote(entry_id)}"
        if token:
            dossier_query += f"&token={quote(token)}"
        dossier_url = (
            f"{base_url}/api/audit-report/dossier?{dossier_query}"
            if base_url
            else f"/api/audit-report/dossier?{dossier_query}"
        )

        prefix_file = self._find_latest_entry_artifact_prefix(entry_id)
        if prefix_file is None:
            return {
                "entry_id": entry_id,
                "status": "processing",
                "message": "Creation de l'audit en cours...",
                "xml_available": False,
                "xml_url": None,
                "pdf_available": False,
                "pdf_url": None,
                "dossier_available": dossier_zip.exists(),
                "dossier_url": dossier_url if dossier_zip.exists() else None,
            }

        prefix = prefix_file.stem
        xml_file = AUDIT_ENTRIES_DIR / f"{prefix}.xml"
        scenarios_file = AUDIT_ENTRIES_DIR / f"{prefix}_scenarios.json"
        scenarios_error = AUDIT_ENTRIES_DIR / f"{prefix}_scenarios.error"
        pdf_file = AUDIT_ENTRIES_DIR / f"{prefix}_rapport_scenarios.pdf"

        response: dict = {
            "entry_id": entry_id,
            "source_prefix": prefix,
            "xml_available": xml_file.exists(),
            "dossier_available": dossier_zip.exists(),
            "dossier_url": dossier_url if dossier_zip.exists() else None,
        }
        if xml_file.exists():
            xml_query = f"entry_id={quote(entry_id)}"
            if token:
                xml_query += f"&token={quote(token)}"
            response["xml_url"] = (
                f"{base_url}/api/audit-report/xml?{xml_query}"
                if base_url
                else f"/api/audit-report/xml?{xml_query}"
            )
        else:
            response["xml_url"] = None

        if scenarios_file.exists():
            report_payload = self._read_json_file(scenarios_file)
            response["status"] = "ready"
            response["message"] = "Audit disponible."
            response["report"] = report_payload or {}
            response["generated_at"] = (
                report_payload.get("generated_at")
                if isinstance(report_payload, dict)
                else None
            )
            response["pdf_available"] = pdf_file.exists()

            if pdf_file.exists():
                query = f"entry_id={quote(entry_id)}"
                if token:
                    query += f"&token={quote(token)}"
                response["pdf_url"] = (
                    f"{base_url}/api/audit-report/pdf?{query}"
                    if base_url
                    else f"/api/audit-report/pdf?{query}"
                )
            else:
                response["pdf_url"] = None
            return response

        if scenarios_error.exists():
            try:
                error_message = scenarios_error.read_text(encoding="utf-8").strip()
            except OSError:
                error_message = ""
            response["status"] = "error"
            response["message"] = error_message or "Erreur pendant la création de l'audit."
            response["pdf_available"] = False
            response["pdf_url"] = None
            return response

        response["status"] = "processing"
        response["message"] = "Creation de l'audit en cours..."
        response["pdf_available"] = False
        response["pdf_url"] = None
        return response

    def do_OPTIONS(self) -> None:  # noqa: N802
        self.send_response(204)
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header(
            "Access-Control-Allow-Headers",
            "Authorization, Content-Type, X-Admin-Secret, X-Idempotency-Key, Stripe-Signature",
        )
        self.send_header("Access-Control-Allow-Methods", "GET, POST, PUT, OPTIONS")
        self.send_header("Content-Length", "0")
        self.end_headers()

    def do_GET(self) -> None:  # noqa: N802
        parsed = urlparse(self.path)
        path = parsed.path
        query = parse_qs(parsed.query)

        if path == "/api/me":
            user, _ = self._require_user()
            if user is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            trial = self._trial_status_for_user(int(user["id"]))
            self._send_json(200, {"user": user, "trial": trial})
            return

        if path == "/api/billing/status":
            user, _ = self._require_user()
            if user is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            assert self.db is not None
            subscription = self.db.get_latest_subscription(int(user["id"]))
            trial = self._trial_status_for_user(int(user["id"]))
            self._send_json(
                200,
                {
                    "subscription": subscription,
                    "trial": trial,
                    "stripe_configured": bool(self.stripe and self.stripe.configured),
                },
            )
            return

        if path == "/api/entries":
            user, _ = self._require_user()
            if user is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            if not self._require_active_trial(int(user["id"])):
                return
            assert self.db is not None
            entries = self.db.list_entries(int(user["id"]))
            self._send_json(200, {"entries": entries})
            return

        if path == "/api/server-config":
            user, _ = self._require_user()
            if user is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            if not self._require_active_trial(int(user["id"])):
                return
            assert self.db is not None
            config = self.db.get_server_config(int(user["id"]))
            self._send_json(200, config)
            return

        if path == "/api/audit-report":
            user, token = self._require_user()
            if user is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            if not self._require_active_trial(int(user["id"])):
                return

            entry_id = str((query.get("entry_id") or [""])[0]).strip()
            if not entry_id:
                self._send_json(400, {"error": "Paramètre entry_id manquant."})
                return

            assert self.db is not None
            if not self.db.user_has_entry(int(user["id"]), entry_id):
                self._send_json(404, {"error": "Entrée introuvable."})
                return

            payload = self._build_audit_report_response(entry_id, token)
            self._send_json(200, payload)
            return

        if path == "/api/audit-report/pdf":
            query_token = str((query.get("token") or [""])[0]).strip()
            if query_token:
                user, _ = self._require_user_from_token(query_token)
            else:
                user, _ = self._require_user()

            if user is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            if not self._require_active_trial(int(user["id"])):
                return

            entry_id = str((query.get("entry_id") or [""])[0]).strip()
            if not entry_id:
                self._send_json(400, {"error": "Paramètre entry_id manquant."})
                return

            assert self.db is not None
            if not self.db.user_has_entry(int(user["id"]), entry_id):
                self._send_json(404, {"error": "Entrée introuvable."})
                return

            prefix_file = self._find_latest_entry_artifact_prefix(entry_id)
            if prefix_file is None:
                self._send_json(404, {"error": "Audit non encore disponible."})
                return

            pdf_file = AUDIT_ENTRIES_DIR / f"{prefix_file.stem}_rapport_scenarios.pdf"
            if not pdf_file.exists():
                self._send_json(404, {"error": "PDF non encore disponible."})
                return

            self._send_file(pdf_file)
            return

        if path == "/api/audit-report/xml":
            query_token = str((query.get("token") or [""])[0]).strip()
            if query_token:
                user, _ = self._require_user_from_token(query_token)
            else:
                user, _ = self._require_user()

            if user is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            if not self._require_active_trial(int(user["id"])):
                return

            entry_id = str((query.get("entry_id") or [""])[0]).strip()
            if not entry_id:
                self._send_json(400, {"error": "Paramètre entry_id manquant."})
                return

            assert self.db is not None
            if not self.db.user_has_entry(int(user["id"]), entry_id):
                self._send_json(404, {"error": "Entrée introuvable."})
                return

            prefix_file = self._find_latest_entry_artifact_prefix(entry_id)
            if prefix_file is None:
                self._send_json(404, {"error": "XML non encore disponible."})
                return

            xml_file = AUDIT_ENTRIES_DIR / f"{prefix_file.stem}.xml"
            if not xml_file.exists():
                self._send_json(404, {"error": "XML non encore disponible."})
                return

            self._send_file(xml_file, as_attachment=True, download_name=f"{prefix_file.stem}.xml")
            return

        if path == "/api/audit-report/dossier":
            query_token = str((query.get("token") or [""])[0]).strip()
            if query_token:
                user, _ = self._require_user_from_token(query_token)
            else:
                user, _ = self._require_user()

            if user is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            if not self._require_active_trial(int(user["id"])):
                return

            entry_id = str((query.get("entry_id") or [""])[0]).strip()
            if not entry_id:
                self._send_json(400, {"error": "Paramètre entry_id manquant."})
                return

            assert self.db is not None
            if not self.db.user_has_entry(int(user["id"]), entry_id):
                self._send_json(404, {"error": "Entrée introuvable."})
                return

            dossier_zip = self._entry_dossier_zip_path(entry_id)
            if not dossier_zip.exists():
                entry_payload = self.db.get_entry(int(user["id"]), entry_id)
                if entry_payload is None:
                    self._send_json(404, {"error": "Entrée introuvable."})
                    return
                ready, message = self._generate_dossier_package_for_entry(entry_payload)
                dossier_zip = self._entry_dossier_zip_path(entry_id)
                if not ready or not dossier_zip.exists():
                    self._send_json(
                        404,
                        {"error": message or "Dossier non encore disponible."},
                    )
                    return

            self._send_file(
                dossier_zip,
                as_attachment=True,
                download_name=self._dossier_download_name(entry_id),
            )
            return

        if path.startswith("/api/"):
            self._send_json(404, {"error": "Endpoint inconnu."})
            return

        self._serve_static(path)

    def do_POST(self) -> None:  # noqa: N802
        parsed = urlparse(self.path)
        path = parsed.path

        if path == "/api/billing/webhook/stripe":
            self._handle_stripe_webhook()
            return

        if path == "/api/invite-codes/generate":
            self._handle_generate_invite_codes()
            return

        if path == "/api/billing/create-checkout-session":
            self._handle_billing_create_checkout_session()
            return

        if path == "/api/billing/create-portal-session":
            self._handle_billing_create_portal_session()
            return

        if path == "/api/signup":
            self._handle_signup()
            return

        if path == "/api/login":
            self._handle_login()
            return

        if path == "/api/logout":
            user, token = self._require_user()
            if user is None or token is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            assert self.db is not None
            self.db.delete_session(token)
            self._send_json(200, {"ok": True})
            return

        if path == "/api/entries":
            user, _ = self._require_user()
            if user is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            if not self._require_active_trial(int(user["id"])):
                return

            try:
                payload = self._parse_json_body()
                entry = payload.get("entry") if isinstance(payload.get("entry"), dict) else payload
                if not isinstance(entry, dict):
                    raise ValueError("Entrée invalide.")
                assert self.db is not None
                self.db.upsert_entry(int(user["id"]), entry)
            except ValueError as exc:
                self._send_json(400, {"error": str(exc)})
                return

            dossier_ready, dossier_error = self._generate_dossier_package_for_entry(entry)
            self._send_json(
                200,
                {
                    "ok": True,
                    "entry": entry,
                    "dossier": {
                        "ready": dossier_ready,
                        "message": dossier_error,
                    },
                },
            )
            return

        if path.startswith("/api/"):
            self._send_json(404, {"error": "Endpoint inconnu."})
            return

        self._send_json(404, {"error": "Route inconnue."})

    def do_PUT(self) -> None:  # noqa: N802
        parsed = urlparse(self.path)
        path = parsed.path

        if path == "/api/server-config":
            user, _ = self._require_user()
            if user is None:
                self._send_json(401, {"error": "Session invalide."})
                return
            if not self._require_active_trial(int(user["id"])):
                return

            try:
                payload = self._parse_json_body()
                port = payload.get("port", "32779")
                api_path = payload.get("path", "/audit")
                assert self.db is not None
                config = self.db.update_server_config(int(user["id"]), str(port), str(api_path))
            except ValueError as exc:
                self._send_json(400, {"error": str(exc)})
                return

            self._send_json(200, config)
            return

        if path.startswith("/api/"):
            self._send_json(404, {"error": "Endpoint inconnu."})
            return

        self._send_json(405, {"error": "Méthode non autorisée."})

    def _handle_signup(self) -> None:
        try:
            payload = self._parse_json_body()
            name = str(payload.get("name", "")).strip()
            email = str(payload.get("email", "")).strip().lower()
            password = str(payload.get("password", ""))
            invite_code = str(payload.get("invite_code", "")).strip()

            if not name:
                raise ValueError("Le nom est obligatoire.")
            if "@" not in email:
                raise ValueError("Email invalide.")
            if len(password) < 6:
                raise ValueError("Le mot de passe doit contenir au moins 6 caractères.")

            assert self.db is not None
            user_id = self.db.create_user(name, email, password, invite_code=invite_code)
            user = self.db.get_user_by_id(user_id)
            token = self.db.create_session(user_id)
            trial = self.db.get_trial_status(user_id)
        except ValueError as exc:
            message = str(exc)
            status = 409 if "déjà utilisé" in message else 400
            self._send_json(status, {"error": message})
            return

        self._send_json(201, {"token": token, "user": user, "trial": trial})
        self._notify_signup(payload, user, trial)

    def _handle_login(self) -> None:
        try:
            payload = self._parse_json_body()
            email = str(payload.get("email", "")).strip().lower()
            password = str(payload.get("password", ""))
            if "@" not in email:
                raise ValueError("Email invalide.")
            if not password:
                raise ValueError("Mot de passe obligatoire.")

            assert self.db is not None
            user = self.db.authenticate_user(email, password)
            if user is None:
                raise ValueError("Identifiants invalides.")
            token = self.db.create_session(int(user["id"]))
            trial = self.db.get_trial_status(int(user["id"]))
        except ValueError as exc:
            self._send_json(401, {"error": str(exc)})
            return

        self._send_json(200, {"token": token, "user": user, "trial": trial})

    def _handle_generate_invite_codes(self) -> None:
        if not self._require_invite_admin():
            return
        try:
            payload = self._parse_json_body()
            count = int(payload.get("count", 1))
            max_uses = int(payload.get("max_uses", 1))
            expires_in_days_raw = payload.get("expires_in_days", None)
            expires_in_days = None
            if expires_in_days_raw not in (None, "", 0):
                expires_in_days = int(expires_in_days_raw)
            note = str(payload.get("note", "")).strip()

            assert self.db is not None
            codes = self.db.generate_invite_codes(
                count=count,
                max_uses=max_uses,
                expires_in_days=expires_in_days,
                note=note,
            )
        except ValueError as exc:
            self._send_json(400, {"error": str(exc)})
            return

        self._send_json(
            201,
            {
                "codes": codes,
                "count": len(codes),
                "max_uses": max_uses,
                "expires_in_days": expires_in_days,
                "note": note,
                "admin_protected": bool(INVITE_ADMIN_SECRET),
            },
        )

    def _serve_static(self, path: str) -> None:
        assert self.static_dir is not None
        static_root = self.static_dir.resolve()

        if path == "/" or not path:
            target = static_root / "index.html"
            self._send_file(target)
            return

        requested = (static_root / path.lstrip("/")).resolve()

        if not str(requested).startswith(str(static_root)):
            self._send_json(403, {"error": "Accès refusé."})
            return

        if requested.exists() and requested.is_file():
            self._send_file(requested)
            return

        # SPA fallback
        index_file = static_root / "index.html"
        self._send_file(index_file)

    def log_message(self, format: str, *args) -> None:  # noqa: A003
        # Keep logs concise and UTF-8 safe
        message = format % args
        print(f"[{self.log_date_time_string()}] {self.address_string()} {message}")


def run() -> None:
    host = os.environ.get("HOST", "0.0.0.0")
    port = int(os.environ.get("PORT", "7778"))

    db = AppDB(DB_PATH)
    LICIEL_OUTPUT_ROOT.mkdir(parents=True, exist_ok=True)
    stripe = StripeClient(STRIPE_SECRET_KEY)
    mailer = MailNotifier(
        host=SMTP_HOST,
        port=SMTP_PORT,
        secure=SMTP_SECURE,
        username=SMTP_USER,
        password=SMTP_PASS,
        from_email=CONTACT_FROM_EMAIL,
        from_name=CONTACT_FROM_NAME,
        notify_to=CONTACT_TO_EMAIL,
    )
    AppHandler.db = db
    AppHandler.static_dir = STATIC_DIR
    AppHandler.stripe = stripe
    AppHandler.mailer = mailer

    server = ThreadingHTTPServer((host, port), AppHandler)
    print(f"crea backend listening on http://{host}:{port}")
    print(f"serving web app from: {STATIC_DIR}")
    print(f"database path: {DB_PATH}")
    print(f"stripe checkout: {'enabled' if stripe.configured else 'disabled'}")
    print(f"email notifications: {'enabled' if mailer.configured else 'disabled'}")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\nStopping server...")
    finally:
        server.server_close()


if __name__ == "__main__":
    run()
