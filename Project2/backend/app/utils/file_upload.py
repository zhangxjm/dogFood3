import os
import uuid
from datetime import datetime
from fastapi import UploadFile, HTTPException
from ..config import settings

ALLOWED_EXTENSIONS = {"jpg", "jpeg", "png", "gif", "webp"}
MAX_FILE_SIZE = 10 * 1024 * 1024

def allowed_file(filename: str) -> bool:
    return "." in filename and filename.rsplit(".", 1)[1].lower() in ALLOWED_EXTENSIONS

def get_file_extension(filename: str) -> str:
    return filename.rsplit(".", 1)[1].lower()

def generate_filename(extension: str) -> str:
    date_str = datetime.now().strftime("%Y%m%d")
    random_str = uuid.uuid4().hex[:8]
    return f"{date_str}_{random_str}.{extension}"

def ensure_upload_dir():
    if not os.path.exists(settings.UPLOAD_DIR):
        os.makedirs(settings.UPLOAD_DIR, exist_ok=True)

async def save_upload_file(upload_file: UploadFile) -> str:
    if not upload_file.filename:
        raise HTTPException(status_code=400, detail="没有上传文件")
    
    if not allowed_file(upload_file.filename):
        raise HTTPException(
            status_code=400,
            detail=f"不支持的文件格式，支持的格式: {', '.join(ALLOWED_EXTENSIONS)}"
        )
    
    extension = get_file_extension(upload_file.filename)
    filename = generate_filename(extension)
    
    ensure_upload_dir()
    
    file_path = os.path.join(settings.UPLOAD_DIR, filename)
    
    content = await upload_file.read()
    
    if len(content) > MAX_FILE_SIZE:
        raise HTTPException(status_code=400, detail="文件大小超过限制（最大10MB）")
    
    with open(file_path, "wb") as f:
        f.write(content)
    
    return filename

def get_file_url(filename: str, base_url: str = None) -> str:
    if base_url:
        return f"{base_url}/uploads/{filename}"
    return f"/uploads/{filename}"
