
import datetime as dt

from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from .. import schemas
from ..database import get_db
from ..models import Habit, HabitLog, User
from ..security import get_current_user

router = APIRouter(prefix="/habits", tags=["Completions"])


def get_owned_habit(
    habit_id: int,
    db: Session,
    user: User,
) -> Habit:
    habit = db.scalar(
        select(Habit).where(
            Habit.id == habit_id,
            Habit.user_id == user.id,
        )
    )

    if habit is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Habit not found",
        )

    return habit


@router.post(
    "/{habit_id}/complete",
    response_model=schemas.LogOut,
    status_code=status.HTTP_201_CREATED,
)
def complete_habit(
    habit_id: int,
    data: schemas.CompleteRequest | None = None,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    habit = get_owned_habit(habit_id, db, user)
    completion_date = (
        data.date
        if data is not None and data.date is not None
        else dt.date.today()
    )

    existing_log = db.scalar(
        select(HabitLog).where(
            HabitLog.habit_id == habit.id,
            HabitLog.date == completion_date,
        )
    )

    if existing_log is not None:
        return existing_log

    log = HabitLog(habit_id=habit.id, date=completion_date)
    db.add(log)
    db.commit()
    db.refresh(log)

    return log


@router.delete(
    "/{habit_id}/complete",
    status_code=status.HTTP_204_NO_CONTENT,
)
def uncomplete_habit(
    habit_id: int,
    date: dt.date | None = Query(default=None),
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    habit = get_owned_habit(habit_id, db, user)
    completion_date = date or dt.date.today()

    log = db.scalar(
        select(HabitLog).where(
            HabitLog.habit_id == habit.id,
            HabitLog.date == completion_date,
        )
    )

    if log is not None:
        db.delete(log)
        db.commit()

    return None


@router.get(
    "/{habit_id}/logs",
    response_model=list[schemas.LogOut],
)
def list_logs(
    habit_id: int,
    start: dt.date | None = Query(default=None),
    end: dt.date | None = Query(default=None),
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    habit = get_owned_habit(habit_id, db, user)

    if start is not None and end is not None and start > end:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail="Start date must not be after end date",
        )

    query = select(HabitLog).where(HabitLog.habit_id == habit.id)

    if start is not None:
        query = query.where(HabitLog.date >= start)

    if end is not None:
        query = query.where(HabitLog.date <= end)

    query = query.order_by(HabitLog.date.desc())

    return db.scalars(query).all()


@router.get(
    "/{habit_id}/stats",
    response_model=schemas.StatsOut,
)
def habit_stats(
    habit_id: int,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    habit = get_owned_habit(habit_id, db, user)

    dates = db.scalars(
        select(HabitLog.date).where(
            HabitLog.habit_id == habit.id
        )
    ).all()

    completed_dates = set(dates)
    today = dt.date.today()

    longest_streak = 0
    streak = 0
    previous_date = None

    for completed_date in sorted(completed_dates):
        if (
            previous_date is not None
            and completed_date == previous_date + dt.timedelta(days=1)
        ):
            streak += 1
        else:
            streak = 1

        longest_streak = max(longest_streak, streak)
        previous_date = completed_date

    if today in completed_dates:
        current_date = today
    elif today - dt.timedelta(days=1) in completed_dates:
        current_date = today - dt.timedelta(days=1)
    else:
        current_date = None

    current_streak = 0

    while current_date is not None and current_date in completed_dates:
        current_streak += 1
        current_date -= dt.timedelta(days=1)

    return schemas.StatsOut(
        current_streak=current_streak,
        longest_streak=longest_streak,
        total_completions=len(completed_dates),
    )
