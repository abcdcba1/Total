import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;
const PUBLIC_NODEJS_API_URL1 = env.PUBLIC_NODEJS_API_URL1;
const PUBLIC_NODEJS_API_URL2 = env.PUBLIC_NODEJS_API_URL2;

// Sveltkit Generated Types
/** @type {import('./$types').LayoutServerLoad} */
export async function load({ fetch }) {
    try {
        const response = await fetch('/tokens/check');
        return { isLoggedIn: response.ok, PUBLIC_SPRING_API_URLL: PUBLIC_SPRING_API_URLL, PUBLIC_NODEJS_API_URL1: PUBLIC_NODEJS_API_URL1, PUBLIC_NODEJS_API_URL2: PUBLIC_NODEJS_API_URL2};
    } 
    catch (e) {
        return { isLoggedIn: false, PUBLIC_SPRING_API_URLL: PUBLIC_SPRING_API_URLL, PUBLIC_NODEJS_API_URL1: PUBLIC_NODEJS_API_URL1, PUBLIC_NODEJS_API_URL2: PUBLIC_NODEJS_API_URL2};
    }
}

