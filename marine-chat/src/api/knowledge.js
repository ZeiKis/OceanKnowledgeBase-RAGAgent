export const upload = (formData) => {
    const url = `/api/knowledge/upload`
    return fetch(url, {
        method: 'POST',
        body: formData
    }).then(res => res.json())
}

export const getDocuments = () => {
    const url = `/api/knowledge/documents`
    return fetch(url, { method: 'GET' }).then(res => res.json())
}

export const remove = (id) => {
    const url = `/api/knowledge/documents/${id}`
    return fetch(url, { method: 'DELETE' }).then(res => res.json())
}

export const search = (query, topK = 5) => {
    const url = `/api/knowledge/search?query=${encodeURIComponent(query)}&topK=${topK}`
    return fetch(url, { method: 'GET' }).then(res => res.json())
}

export default {
    upload,
    getDocuments,
    search,
    delete: remove
}
