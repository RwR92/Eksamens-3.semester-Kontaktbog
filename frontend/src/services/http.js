// bruger relative urls som "/api/contacts" til backend.
// hver request går gennem request(), så error handling og CSRF token
// kun skal skrives en gang og ingen request glemmer dem.


export class ApiError extends Error{

    constructor(status, message, fieldErrors = {}) {
        super(message);
        this.status = status;
        this.fieldErrors = fieldErrors;
    }
}

//Henter en URL og retunere parsed JSON. Kaster en ApiError hvis responsen ikke er 2xx.
export function getJSON(url){
    return request("GET", url);
}

// Sender en request med optional JSON body
// Retunere parsed JSON eller null når der ikke er en body.
export function sendJSON(method, url, body){
    return request(method, url, {json: body})
}

// Sender form fields isædet for JSON.
// Spring securitys formLogin læser kun fra form fields.
export function sendForm(url, formData){
    return request("POST", url, {form: formData});
}

async function request(method, url, {json, form, upload} = {}){
    const options = {
        method,
        headers: { Accept: "application/json"}
    };

    if(json !== undefined){
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(json);
    }

    if(form !== undefined){
        options.body = new URLSearchParams(form);
    }

    if(upload !== undefined){
        options.body = upload;
    }

    if(method !== "GET"){
        options.headers["X-XSRF-TOKEN"] = csrfToken();
    }

    let response;

    try{
        response = await fetch(url, options);
    } catch(error){
        throw new ApiError(0, "Cannot reach the server. Check your connection and try again.");
    }

    if(response.status === 204){
        return null;
    }

    const data = await readJson(response);

    if(!response.ok){
        throw new ApiError(response.status, errorMessage(response.status, data), data?.errors ?? {});
    }

    return  data;
}

function csrfToken(){
    const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);

    return match ? decodeURIComponent(match[1]) : "";
}

// Retunere parsed JSON body eller null hvis body er tom eller ikke JSON
async function readJson(response){
    try{
        return await response.json();
    }catch (error){
        return null;
    }
}

// Spring boot sender errors som ProblemDetail {"status": 409, "detail": "Only 2 left of ..."}.
// alt andet som HTML error page når API er nede får en general besked.
function errorMessage(status, data){
    if (data?.detail){
        return data.detail;
    }

    // Caddy svare 502 når den ikke kan nå spring boot.
    if(status === 502 || status === 503 || status === 504){
        return `Cannot reach the API (HTTP ${status}). Is Spring Boot running?`;
    }

    if(status === 401){
        return "Please log in first."
    }

    if(status === 403){
        return "You are not allowed to do that."
    }

    if(status >= 500){
        return `The server had a problem (HTTP ${status}). Try again in a moment.`;
    }

    return `The request failed (HTTP ${status}).`;
}

// Sender en fil som multipart/form-data. "file" matcher @RequestParam("file") i controller
export function uploadFile(url, file){
    const formData = new FormData();
    formData.append("file", file);
    return request("POST", url, {upload: formData});
}