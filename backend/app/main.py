from contextlib import asynccontextmanager

from fastapi import FastAPI
from sqlalchemy import inspect, text

from .database import Base, engine
from .routers import auth, completions, habits
from .seed import seed_if_missing


@asynccontextmanager
async def lifespan(app: FastAPI):
    Base.metadata.create_all(bind=engine)  # creates tables if they don't exist
    # Databases created before `category` existed: add the missing column.
    columns = [c["name"] for c in inspect(engine).get_columns("habits")]
    if "category" not in columns:
        with engine.begin() as conn:
            conn.execute(text(
                "ALTER TABLE habits ADD COLUMN category VARCHAR(50) NOT NULL DEFAULT 'Personal'"
            ))
    seed_if_missing()  # demo account: test / test123
    yield


app = FastAPI(title="Habit Tracker API", version="1.0.0", lifespan=lifespan)

app.include_router(auth.router)
app.include_router(habits.router)
app.include_router(completions.router)


@app.get("/health", tags=["System"])
def health():
    return {"status": "ok"}
