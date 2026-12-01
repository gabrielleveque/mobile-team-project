import datetime as dt

from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy.orm import Session

from .. import schemas
from ..database import get_db
from ..models import User
from ..security import get_current_user

router = APIRouter(prefix="/habits", tags=["Completions"])

NOT_IMPLEMENTED = "Not implemented yet"


@router.post("/{habit_id}/complete", response_model=schemas.LogOut, status_code=status.HTTP_201_CREATED)
def complete_habit(habit_id: int, data: schemas.CompleteRequest | None = None, db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    raise HTTPException(status.HTTP_501_NOT_IMPLEMENTED, NOT_IMPLEMENTED)


@router.delete("/{habit_id}/complete", status_code=status.HTTP_204_NO_CONTENT)
def uncomplete_habit(habit_id: int, date: dt.date | None = None, db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    raise HTTPException(status.HTTP_501_NOT_IMPLEMENTED, NOT_IMPLEMENTED)


@router.get("/{habit_id}/logs", response_model=list[schemas.LogOut])
def list_logs(habit_id: int, start: dt.date | None = Query(default=None, description="Inclusive"), end: dt.date | None = Query(default=None, description="Inclusive"), db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    raise HTTPException(status.HTTP_501_NOT_IMPLEMENTED, NOT_IMPLEMENTED)


@router.get("/{habit_id}/stats", response_model=schemas.StatsOut)
def habit_stats(habit_id: int, db: Session = Depends(get_db), user: User = Depends(get_current_user)):
    raise HTTPException(status.HTTP_501_NOT_IMPLEMENTED, NOT_IMPLEMENTED)
