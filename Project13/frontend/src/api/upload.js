import request from "@/utils/request";

export function uploadImage(file) {
  const formData = new FormData();
  formData.append("file", file);
  return request.post("/auth/upload", formData, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });
}
