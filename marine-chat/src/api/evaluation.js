export const getTestData = () => {
    const url = `/api/evaluation/test-data`
    return fetch(url, { method: 'GET' }).then(res => res.json())
}

export const runEvaluation = (topK = 5) => {
    const url = `/api/evaluation/run?topK=${topK}`
    return fetch(url, { method: 'GET' }).then(res => res.json())
}

export default {
    getTestData,
    runEvaluation
}
