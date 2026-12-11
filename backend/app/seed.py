"""Demo data: a user `test` (password `test123`) with habits on past days.

Dates are relative to today, so streaks are always "live".
Run again at any time to reset the test user's habits:

    docker compose exec api python -m app.seed
"""
import datetime as dt
import os

from sqlalchemy import select
from sqlalchemy.orm import Session

from .database import Base, SessionLocal, engine
from .models import Habit, HabitLog, User
from .security import hash_password

USERNAME = "test"
PASSWORD = "test123"


def local_today() -> dt.date:
    # The server runs in UTC; use the demo's time zone (Korea = +9) for "today".
    offset = int(os.getenv("TZ_OFFSET_HOURS", "9"))
    return (dt.datetime.now(dt.timezone.utc) + dt.timedelta(hours=offset)).date()


def build_habits(today: dt.date):
    """(name, category, description, created N days ago, days ago it was done)"""
    def days(*ranges):
        out = set()
        for r in ranges:
            out.update(r if isinstance(r, range) else [r])
        return out

    return [
        # 12-day streak including today; a longer 15-day streak in the past.
        ("Read 20 minutes", "Learning", "Before going to bed", 40,
         days(range(0, 12), range(16, 31), 34, 36)),
        # Done yesterday, not yet today: check it live to extend the streak to 8.
        ("Drink 8 glasses of water", "Health", "", 30,
         days(range(1, 8), range(9, 14), range(15, 21), 23, 24, 27)),
        # Mon / Wed / Fri: never a long streak, but regular.
        ("Morning workout", "Fitness", "Push-ups and stretching", 28,
         {d for d in range(0, 28) if (today - dt.timedelta(days=d)).weekday() in (0, 2, 4)}),
        # 5-day streak including today.
        ("Meditate 10 minutes", "Mindfulness", "Breathing exercise", 20,
         days(range(0, 5), 7, 8, 11, 12, 13, 17)),
        # Streak broken 3 days ago.
        ("No phone after 11 pm", "Personal", "", 15,
         days(range(3, 10), 12, 13)),
        ("Call family", "Social", "At least a quick message", 21,
         days(2, 9, 16)),
        # Brand new habit, never done.
        ("Plan tomorrow", "Productivity", "Write 3 tasks for the next day", 1, set()),
    ]


def seed() -> None:
    Base.metadata.create_all(bind=engine)
    today = local_today()
    now = dt.datetime.now(dt.timezone.utc)

    with SessionLocal() as db:
        user = db.scalar(select(User).where(User.username == USERNAME))
        if user is None:
            user = User(username=USERNAME, password_hash=hash_password(PASSWORD))
            db.add(user)
            db.flush()
        else:
            for habit in list(user.habits):
                db.delete(habit)  # also deletes its logs
            db.flush()

        for name, category, description, created_days_ago, done in build_habits(today):
            habit = Habit(
                user_id=user.id,
                name=name,
                category=category,
                description=description,
                created_at=now - dt.timedelta(days=created_days_ago),
            )
            habit.logs = [
                HabitLog(date=today - dt.timedelta(days=d))
                for d in sorted(done) if d <= created_days_ago
            ]
            db.add(habit)

        db.commit()
    print(f"Seeded user '{USERNAME}' (password '{PASSWORD}') with demo habits, today = {today}")


def seed_if_missing() -> None:
    """Called at server start: creates the test user only the first time."""
    with SessionLocal() as db:
        exists = db.scalar(select(User.id).where(User.username == USERNAME)) is not None
    if not exists:
        seed()


if __name__ == "__main__":
    seed()
