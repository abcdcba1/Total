import { checkAuth } from '$lib/check/auth.js';
import { fail } from '@sveltejs/kit';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;


/** @type {import('./$types').PageServerLoad} */
export async function load({ fetch, cookies }) {
    try {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) return { status: 401, message: 'ログインの方のみ閲覧可能', authError: true };

        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) return { status: 401, message: 'ログインの方のみ閲覧可能', authError: true };

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/users/me/profile`, {
            method: 'GET',
            headers: { 
                'Authorization': `Bearer ${accessToken}`,
                'Accept': 'application/json'
            }
        });

        if (!response.ok) {
            return { status: response.status, message: '情報ロード失敗', apiError: true };
        }

        const profile = await response.json();
        return { status: 200, profile };
    } 
    catch (err) {
        return { status: 500, message: 'サーバーコネクションエラー', apiError: true };
    }
}