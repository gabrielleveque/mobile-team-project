from contextlib import asynccontextmanager

from fastapi import FastAPI

from .database import Base, engine
from .routers import auth, completions, habits


@asynccontextmanager
async def lifespan(app: FastAPI):
    Base.metadata.create_all(bind=engine)  # creates tables if they don't exist
    yield


app = FastAPI(title="Habit Tracker API", version="1.0.0", lifespan=lifespan)

app.include_router(auth.router)
app.include_router(habits.router)
app.include_router(completions.router)


@app.get("/health", tags=["System"])
def health():
    return {"status": "ok"}
