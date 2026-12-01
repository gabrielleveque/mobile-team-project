import datetime as dt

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
class HabitCreate(BaseModel):
    name: str = Field(min_length=1, max_length=100)
    description: str = Field(default="", max_length=500)


class HabitUpdate(BaseModel):
    name: str | None = Field(default=None, min_length=1, max_length=100)
    description: str | None = Field(default=None, max_length=500)


class HabitOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    id: int
    name: str
    description: str
    created_at: dt.datetime
    completed_today: bool = False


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
