// 使用原生 fetch，函数接收对象参数并以 JSON 发送，返回解析后的 JSON

export const getTree = () => {
    const url = `/api/categories/tree`
    return fetch(url, { method: 'GET' }).then(res => res.json())
}

export const getAll = () => {
    const url = `/api/categories`
    return fetch(url, { method: 'GET' }).then(res => res.json())
}

export const create = (data) => {
    const url = `/api/categories`
    return fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(res => res.json())
}

export const update = (id, data) => {
    const url = `/api/categories/${id}`
    return fetch(url, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(res => res.json())
}

export const remove = (id) => {
    const url = `/api/categories/${id}`
    return fetch(url, { method: 'DELETE' }).then(res => res.json())
}

export default {
    getTree,
    getAll,
    create,
    update,
    delete: remove
}
