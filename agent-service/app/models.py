from __future__ import annotations

from typing import Literal

from pydantic import BaseModel, Field


class MeOut(BaseModel):
    id: str
    role: Literal["child", "parent", "teacher", "support"]
    display_name: str
    class_id: str | None = None
    child_id: str | None = None


class SessionCreate(BaseModel):
    task_id: str = Field(min_length=1, max_length=80)
    mode: Literal["homework"] = "homework"


class HelperContext(BaseModel):
    title: str = Field(min_length=1, max_length=120)
    subject: str = Field(default="Задание", min_length=1, max_length=60)
    prompt: str = Field(min_length=1, max_length=2000)
    grade: int = Field(default=2, ge=1, le=4)


class ChatContext(BaseModel):
    grade: int = Field(default=2, ge=1, le=4)


class RegisterRequest(BaseModel):
    install_id: str = Field(min_length=8, max_length=80)
    name: str = Field(min_length=1, max_length=40)
    grade: int = Field(default=2, ge=1, le=4)
    invite_code: str = Field(min_length=1, max_length=80)


class RegisterResponse(BaseModel):
    token: str
    student_id: str
    display_name: str


class MessageCreate(BaseModel):
    text: str = Field(min_length=1, max_length=2000)


class MessageOut(BaseModel):
    id: str
    role: Literal["child", "assistant", "system"]
    content: str
    safety_flag: str | None = None
    created_at: str


class SessionOut(BaseModel):
    id: str
    student_id: str
    task_id: str
    mode: str
    status: str
    hint_level: int
    created_at: str
    updated_at: str
    messages: list[MessageOut] = Field(default_factory=list)


class SessionListItem(BaseModel):
    id: str
    task_id: str
    task_title: str
    status: str
    hint_level: int
    created_at: str
    updated_at: str


class TaskOut(BaseModel):
    id: str
    title: str
    prompt: str
    subject: str
    grade: int
    answer_type: str


class StudentOut(BaseModel):
    id: str
    display_name: str
    class_id: str


class AttemptOut(BaseModel):
    id: str
    session_id: str
    student_id: str
    task_id: str
    answer: str
    is_correct: bool
    created_at: str


class MemoryFactOut(BaseModel):
    id: str
    student_id: str
    category: str
    text: str
    source: str
    confidence: float
    visibility: str
    created_at: str
    last_seen_at: str


class SafetyEventOut(BaseModel):
    id: str
    session_id: str | None = None
    student_id: str
    kind: str
    severity: str
    status: str
    created_at: str


class AgentReply(BaseModel):
    message: MessageOut
    session_status: str
    hint_level: int
    attempt: AttemptOut | None = None
    memory_fact: MemoryFactOut | None = None
    safety_event: SafetyEventOut | None = None


class ProfileOut(BaseModel):
    student_id: str
    path: str
    markdown: str


class DeleteFactRequest(BaseModel):
    reason: str | None = Field(default=None, max_length=200)


class HealthOut(BaseModel):
    status: str
    llm_provider: str
    llm_configured: bool
    demo_mode: bool
