from fastapi import APIRouter, Depends, UploadFile, File, Request
from typing import List
from ..utils.auth import get_current_admin
from ..utils.file_upload import save_upload_file, get_file_url
from ..schemas import ResponseModel

router = APIRouter(prefix="/api/upload", tags=["上传"])

@router.post("/image", response_model=ResponseModel[str])
async def upload_image(
    request: Request,
    file: UploadFile = File(...),
    admin = Depends(get_current_admin)
):
    filename = await save_upload_file(file)
    
    base_url = str(request.base_url).rstrip("/")
    file_url = get_file_url(filename, base_url)
    
    return ResponseModel(data=file_url)

@router.post("/images", response_model=ResponseModel[List[str]])
async def upload_images(
    request: Request,
    files: List[UploadFile] = File(...),
    admin = Depends(get_current_admin)
):
    base_url = str(request.base_url).rstrip("/")
    urls = []
    
    for file in files:
        filename = await save_upload_file(file)
        url = get_file_url(filename, base_url)
        urls.append(url)
    
    return ResponseModel(data=urls)
