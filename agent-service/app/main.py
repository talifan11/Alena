from __future__ import annotations

from fastapi import FastAPI

from .config import Settings
from .db import connect, init_db
from .llm import build_llm
from .models import HealthOut
from .profile_store import write_all_profiles
from .routes import router
from .seed import seed_demo


def create_app(settings: Settings | None = None) -> FastAPI:
    settings = settings or Settings.from_env()
    init_db(settings.database_path)

    connection = connect(settings.database_path)
    try:
        if settings.seed_demo:
            seed_demo(connection)
        write_all_profiles(connection, settings)
    finally:
        connection.close()

    llm = build_llm(settings)

    app = FastAPI(
        title="Совёнок Agent API",
        description=(
            "Прототип персонального AI-агента «Совёнок». "
            "Только синтетические демо-данные, не production."
        ),
        version="0.1.0",
    )
    app.state.settings = settings
    app.state.llm = llm

    app.include_router(router, prefix="/api/v1")

    @app.get("/health", response_model=HealthOut, tags=["system"])
    def health() -> dict:
        return {
            "status": "ok",
            "llm_provider": llm.name,
            "llm_configured": bool(getattr(llm, "configured", True)),
            "demo_mode": settings.seed_demo,
        }

    @app.get("/", include_in_schema=False)
    def root() -> dict:
        return {
            "service": "sovenok-agent",
            "status": "prototype",
            "docs": "/docs",
        }

    return app
