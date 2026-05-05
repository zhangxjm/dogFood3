import instance from './index'

const upload = {
  uploadImage(file) {
    const formData = new FormData()
    formData.append('file', file)
    return instance.post('/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  
  uploadImages(files) {
    const formData = new FormData()
    files.forEach(file => {
      formData.append('files', file)
    })
    return instance.post('/upload/images', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export default upload
