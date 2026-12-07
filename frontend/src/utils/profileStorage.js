const profileKey = (email) => 'coverhub:profile:' + email.trim().toLowerCase()

export function readProfile(email) {
  try {
    return JSON.parse(localStorage.getItem(profileKey(email))) ?? {}
  } catch {
    return {}
  }
}

export function writeProfile(email, profile) {
  localStorage.setItem(profileKey(email), JSON.stringify(profile))
}

export async function makeProfilePhoto(file) {
  if (!['image/jpeg', 'image/png'].includes(file.type)) {
    throw new Error('Выберите изображение JPG или PNG.')
  }
  const image = await createImageBitmap(file)
  try {
    const scale = Math.min(1, 256 / Math.max(image.width, image.height))
    const canvas = document.createElement('canvas')
    canvas.width = Math.max(1, Math.round(image.width * scale))
    canvas.height = Math.max(1, Math.round(image.height * scale))
    canvas.getContext('2d').drawImage(image, 0, 0, canvas.width, canvas.height)
    return canvas.toDataURL('image/webp', 0.9)
  } finally {
    image.close()
  }
}
