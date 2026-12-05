from __future__ import annotations

import sqlite3
from collections.abc import Generator

from fastapi import Depends, Header, HTTPException, Request

from . import repository as repo
from .agent import AgentService
from .db import connect


def get_db(request: Request) -> Generator[sqlite3.Connection, None, None]:
    connection = connect(request.app.state.settings.database_path)
    try:
        yield connection
    finally:
        connection.close()


def get_current_user(
    authorization: str = Header(default=""),
    db: sqlite3.Connection = Depends(get_db),
) -> dict:
    if not authorization.lower().startswith("bearer "):
        raise HTTPException(
            status_code=401,
            detail="Нужен Bearer-токен",
            headers={"WWW-Authenticate": "Bearer"},
        )
    token = authorization[7:].strip()
    if not token:
        raise HTTPException(
            status_code=401,
            detail="Пустой токен",
            headers={"WWW-Authenticate": "Bearer"},
        )
    user = repo.get_user_by_token(db, token)
    if user is None:
        raise HTTPException(
            status_code=401,
            detail="Неверный токен",
            headers={"WWW-Authenticate": "Bearer"},
        )
    return user


def get_service(
    request: Request,
    db: sqlite3.Connection = Depends(get_db),
) -> AgentService:
    return AgentService(db, request.app.state.settings, request.app.state.llm)
