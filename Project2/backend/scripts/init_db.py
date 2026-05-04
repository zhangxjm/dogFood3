import sys
import os

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from sqlalchemy import text
from app.config import settings
from app.database import engine

def create_database_if_not_exists():
    temp_engine = engine.execution_options(isolation_level="AUTOCOMMIT")
    with temp_engine.connect() as conn:
        result = conn.execute(text(f"SHOW DATABASES LIKE '{settings.MYSQL_DATABASE}'"))
        if not result.fetchone():
            print(f"Creating database {settings.MYSQL_DATABASE}...")
            conn.execute(text(f"CREATE DATABASE {settings.MYSQL_DATABASE} CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"))
            print(f"Database {settings.MYSQL_DATABASE} created successfully!")
        else:
            print(f"Database {settings.MYSQL_DATABASE} already exists.")

if __name__ == "__main__":
    create_database_if_not_exists()
