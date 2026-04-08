// 简单封装后端认证 API（使用 fetch）
export async function login(payload) {
  // 兼容后端可能期望的字段名（account 或 username）
  const bodyPayload = {
    ...payload,
    username: payload.username || payload.account
  }
  const res = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(bodyPayload)
  })
  const data = await res.json().catch(() => ({}))
  if (!res.ok) throw new Error(data.message || `HTTP ${res.status}`)
  if (data.code && data.code !== 200) throw new Error(data.message || '登录失败')
  return data.data || data
}

export async function register(payload) {
  // 兼容后端不同的字段命名：同时发送 account 和 username
  const bodyPayload = {
    ...payload,
    username: payload.username || payload.account,
    account: payload.account || payload.username
  }
  const res = await fetch('/api/auth/register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(bodyPayload)
  })
  const data = await res.json().catch(() => ({}))
  if (!res.ok) throw new Error(data.message || `HTTP ${res.status}`)
  if (data.code && data.code !== 200) throw new Error(data.message || '注册失败')
  return data.data || data
}

export default { login, register }
