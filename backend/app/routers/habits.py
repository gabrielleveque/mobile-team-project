
import datetime as dt

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from .. import schemas
from ..database import get_db
from ..models import Habit, HabitLog, User
from ..security import get_current_user

router = APIRouter(
    prefix="/habits",
    tags=["Habits"],
)


def get_owned_habit(
    habit_id: int,
    db: Session,
    user: User,
) -> Habit:
    """Retrieve a habit owned by the current user."""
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


def to_habit_out(
    habit: Habit,
    db: Session,
) -> schemas.HabitOut:
    """Convert a habit to its response schema."""
    today = dt.date.today()

    completed_today = (
        db.scalar(
            select(HabitLog.id)
            .where(
                HabitLog.habit_id == habit.id,
                HabitLog.date == today,
            )
            .limit(1)
        )
        is not None
    )

    return schemas.HabitOut(
        id=habit.id,
        name=habit.name,
        description=habit.description,
        created_at=habit.created_at,
        completed_today=completed_today,
    )


@router.get(
    "",
    response_model=list[schemas.HabitOut],
    summary="List habits",
    description="Retrieve all habits belonging to the current user.",
)
def list_habits(
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    habits = db.scalars(
        select(Habit)
        .where(Habit.user_id == user.id)
        .order_by(Habit.id.desc())
    ).all()

    return [
        to_habit_out(habit, db)
        for habit in habits
    ]


@router.post(
    "",
    response_model=schemas.HabitOut,
    status_code=status.HTTP_201_CREATED,
    summary="Create a habit",
    description="Create a new habit for the current user.",
)
def create_habit(
    data: schemas.HabitCreate,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    habit = Habit(
        user_id=user.id,
        name=data.name,
        description=data.description,
        category=data.category,
    )

    db.add(habit)
    db.commit()
    db.refresh(habit)

    return to_habit_out(habit, db)


@router.get(
    "/{habit_id}",
    response_model=schemas.HabitOut,
    summary="Get a habit",
    description="Retrieve a habit by its ID.",
)
def get_habit(
    habit_id: int,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    habit = get_owned_habit(habit_id, db, user)
    return to_habit_out(habit, db)


@router.put(
    "/{habit_id}",
    response_model=schemas.HabitOut,
    summary="Update a habit",
    description="Update the name or description of an existing habit.",
)
def update_habit(
    habit_id: int,
    data: schemas.HabitUpdate,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    habit = get_owned_habit(habit_id, db, user)
    updates = data.model_dump(exclude_unset=True)

    for field, value in updates.items():
        if value is None:
            raise HTTPException(
                status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
                detail=f"{field} cannot be null",
            )

        setattr(habit, field, value)

    db.commit()
    db.refresh(habit)

    return to_habit_out(habit, db)


@router.delete(
    "/{habit_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Delete a habit",
    description="Delete a habit and its associated completion logs.",
)
def delete_habit(
    habit_id: int,
    db: Session = Depends(get_db),
    user: User = Depends(get_current_user),
):
    habit = get_owned_habit(habit_id, db, user)

    db.delete(habit)
    db.commit()

    return None
