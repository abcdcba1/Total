import { json } from '@sveltejs/kit';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export async function usernameCheck(username) {
    const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/accounts/username/check`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username })
    });

    return response;
}