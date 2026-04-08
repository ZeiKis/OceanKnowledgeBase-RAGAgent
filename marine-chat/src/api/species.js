export const getAll = () => {
    const url = `/api/species`
    return fetch(url, { method: 'GET' }).then(res => res.json())
}

export const create = (data) => {
    const url = `/api/species`
    return fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(res => res.json())
}

export const update = (id, data) => {
    const url = `/api/species/${id}`
    return fetch(url, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    }).then(res => res.json())
}

export const remove = (id) => {
    const url = `/api/species/${id}`
    return fetch(url, { method: 'DELETE' }).then(res => res.json())
}

export default {
    getAll,
    create,
    update,
    delete: remove
}
