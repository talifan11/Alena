from __future__ import annotations

import secrets

from fastapi import APIRouter, Depends, HTTPException, Request, Response

from . import registration
from . import serializers as ser
from .agent import AgentService
from .deps import get_current_user, get_db, get_service
from .models import (
    AgentReply,
    ChatContext,
    HelperContext,
    MessageCreate,
    MeOut,
    MemoryFactOut,
    ProfileOut,
    RegisterRequest,
    RegisterResponse,
    SafetyEventOut,
    SessionCreate,
    SessionListItem,
    SessionOut,
    StudentOut,
    TaskOut,
)

router = APIRouter()


@router.post(
    "/auth/register", response_model=RegisterResponse, tags=["auth"]
)
def register(
    payload: RegisterRequest,
    request: Request,
    db=Depends(get_db),
) -> dict:
    expected = request.app.state.settings.alpha_invite_code
    if not secrets.compare_digest(payload.invite_code, expected):
        raise HTTPException(status_code=403, detail="Неверный alpha-код")
    name = payload.name.strip()
    if not name:
        raise HTTPException(status_code=422, detail="Пустое имя")
    return registration.register_device(
        db,
        install_id=payload.install_id,
        name=name,
        grade=payload.grade,
    )


@router.get("/me", response_model=MeOut, tags=["auth"])
def me(user: dict = Depends(get_current_user)) -> dict:
    return ser.user_out(user)


@router.get("/tasks/{task_id}", response_model=TaskOut, tags=["tasks"])
def get_task(
    task_id: str,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> dict:
    return service.get_task(user, task_id)


@router.post("/sessions", response_model=SessionOut, tags=["agent"])
def create_session(
    payload: SessionCreate,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> dict:
    return service.create_session(user, payload.task_id)


@router.post("/sessions/chat", response_model=SessionOut, tags=["agent"])
def create_chat_session(
    payload: ChatContext,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> dict:
    return service.create_chat_session(user, payload.grade)


@router.post("/sessions/helper", response_model=SessionOut, tags=["agent"])
def create_helper_session(
    payload: HelperContext,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> dict:
    return service.create_helper_session(user, payload.model_dump())


@router.get("/sessions/{session_id}", response_model=SessionOut, tags=["agent"])
def get_session(
    session_id: str,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> dict:
    return service.get_session(user, session_id)


@router.post(
    "/sessions/{session_id}/messages",
    response_model=AgentReply,
    tags=["agent"],
)
def send_message(
    session_id: str,
    payload: MessageCreate,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> dict:
    return service.send_message(user, session_id, payload.text)


@router.get(
    "/students/{student_id}/tasks",
    response_model=list[TaskOut],
    tags=["tasks"],
)
def list_student_tasks(
    student_id: str,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> list[dict]:
    return service.list_student_tasks(user, student_id)


@router.get(
    "/students/{student_id}/sessions",
    response_model=list[SessionListItem],
    tags=["students"],
)
def list_student_sessions(
    student_id: str,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> list[dict]:
    return service.list_student_sessions(user, student_id)


@router.get(
    "/students/{student_id}/memory",
    response_model=list[MemoryFactOut],
    tags=["memory"],
)
def get_memory(
    student_id: str,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> list[dict]:
    return service.get_memory(user, student_id)


@router.get(
    "/students/{student_id}/profile",
    response_model=ProfileOut,
    tags=["memory"],
)
def get_profile(
    student_id: str,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> dict:
    return service.get_profile(user, student_id)


@router.delete(
    "/students/{student_id}/memory/{fact_id}",
    status_code=204,
    tags=["memory"],
)
def delete_memory(
    student_id: str,
    fact_id: str,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> Response:
    service.delete_fact(user, student_id, fact_id)
    return Response(status_code=204)


@router.get(
    "/students/{student_id}/safety-events",
    response_model=list[SafetyEventOut],
    tags=["safety"],
)
def get_safety_events(
    student_id: str,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> list[dict]:
    return service.get_safety_events(user, student_id)


@router.get(
    "/classes/{class_id}/students",
    response_model=list[StudentOut],
    tags=["classes"],
)
def get_class_students(
    class_id: str,
    user: dict = Depends(get_current_user),
    service: AgentService = Depends(get_service),
) -> list[dict]:
    return service.list_class_students(user, class_id)
