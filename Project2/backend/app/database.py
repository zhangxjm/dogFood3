from sqlalchemy import create_engine, text
from sqlalchemy.ext.declarative import declarative_base
from sqlalchemy.orm import sessionmaker
from sqlalchemy.exc import OperationalError
from .config import settings
import time

def create_database_if_not_exists():
    temp_url = f"mysql+pymysql://{settings.MYSQL_USER}:{settings.MYSQL_PASSWORD}@{settings.MYSQL_HOST}:{settings.MYSQL_PORT}"
    temp_engine = create_engine(temp_url, echo=settings.DEBUG)
    
    max_retries = 30
    retry_delay = 2
    
    try:
        for i in range(max_retries):
            try:
                with temp_engine.connect() as conn:
                    conn.execute(text(f"CREATE DATABASE IF NOT EXISTS {settings.MYSQL_DATABASE} CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"))
                    conn.commit()
                print(f"✓ Database '{settings.MYSQL_DATABASE}' is ready")
                return
            except OperationalError as e:
                if i < max_retries - 1:
                    print(f"  Waiting for MySQL... ({i+1}/{max_retries})")
                    time.sleep(retry_delay)
                else:
                    print(f"✗ Failed to connect to MySQL after {max_retries} attempts")
                    raise e
    finally:
        temp_engine.dispose()

create_database_if_not_exists()

engine = create_engine(
    settings.DATABASE_URL,
    pool_pre_ping=True,
    pool_recycle=3600,
    echo=settings.DEBUG
)

SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

Base = declarative_base()

def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

def init_db():
    Base.metadata.create_all(bind=engine)
