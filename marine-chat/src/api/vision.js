export const analyzeImage = (file) => {
  const formData = new FormData();
  formData.append("file", file);

  const headers = {};
  try {
    const token = localStorage.getItem("auth_token");
    if (token) {
      headers.Authorization = `Bearer ${token}`;
    }
  } catch (e) {}

  return fetch("/api/image-qa/analyze", {
    method: "POST",
    headers,
    body: formData,
  }).then(async (res) => {
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      throw new Error(data.message || `HTTP ${res.status}`);
    }
    if (data.code && data.code !== 200) {
      throw new Error(data.message || "图片识别失败");
    }
    return data.data || data;
  });
};

export default {
  analyzeImage,
};
