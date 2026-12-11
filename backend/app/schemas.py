import datetime as dt
from typing import Literal

from pydantic import BaseModel, ConfigDict, Field


# ---------- Auth ----------
class UserCreate(BaseModel):
    username: str = Field(min_length=3, max_length=50)
    password: str = Field(min_length=6, max_length=72)


class LoginRequest(BaseModel):
    username: str
    password: str


class UserOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    id: int
    username: str


class Token(BaseModel):
    access_token: str
    token_type: str = "bearer"


# ---------- Habits ----------
# The only categories allowed (same list in the app: model/Habit.kt, HABIT_CATEGORIES).
Category = Literal[
    "Personal", "Health", "Fitness", "Learning",
    "Mindfulness", "Productivity", "Social", "Finance",
]


class HabitCreate(BaseModel):
    name: str = Field(min_length=1, max_length=100)
    description: str = Field(default="", max_length=500)
    category: Category = "Personal"


class HabitUpdate(BaseModel):
    name: str | None = Field(default=None, min_length=1, max_length=100)
    description: str | None = Field(default=None, max_length=500)
    category: Category | None = None


class HabitOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    id: int
    name: str
    description: str
    category: str
    created_at: dt.datetime
    completed_today: bool = False
    # Every day the habit was done, so the app can compute streaks and stats.
    completed_dates: list[dt.date] = []


# ---------- Logs / stats ----------
class CompleteRequest(BaseModel):
    date: dt.date | None = None  # defaults to today


class LogOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    id: int
    date: dt.date


class StatsOut(BaseModel):
    current_streak: int
    longest_streak: int
    total_completions: int
