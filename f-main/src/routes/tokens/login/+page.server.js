import { fail, redirect } from '@sveltejs/kit';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export const actions = {
    login: async ({ request, cookies }) => { // 1. cookies 파라미터 추가
        const data = await request.formData();
        const username = data.get('username');
        const password = data.get('password');

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/tokens/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (response.ok) { // 200
            const result = await response.json();

            // 쿠키 생성하는 이유는 스벨트 킷이 ssr이라서 쿠키를 통해서 간접적으로 jwt토큰 다룸 
            cookies.set('accessToken', result.accessToken, {
                path: '/',
                httpOnly: true,
                secure: false,
                maxAge: 60 * 60
            });
            cookies.set('refreshToken', result.refreshToken, {
                path: '/',
                httpOnly: true,
                secure: false,
                maxAge: 60 * 60 * 24 * 7 // 7일
            });

            const accessToken = cookies.get('accessToken');
            const ps = await fetch(`${PUBLIC_SPRING_API_URLL}/api/users/me/profile`, {
                method: 'GET',
                headers: { 
                    'Authorization': `Bearer ${accessToken}`,
                    'Accept': 'application/json'
                }
            });
            if (ps.ok) {
                const pass = await ps.json();
                cookies.set('id', pass.id, {
                    path: '/',
                    httpOnly: true,
                    secure: false,
                    maxAge: 60 * 60 * 24 * 7 // 7일
                });
                cookies.set('nickname', pass.nickname, {
                    path: '/',
                    httpOnly: true,
                    secure: false,
                    maxAge: 60 * 60 * 24 * 7 // 7일
                });
            }

            // console.log("Login successful and cookies, tokens saved");
            return { success: true, atoken: result.accessToken, rtoken: result.refreshToken };
        } 
        else if (response.status == 400){
            const errorData = await response.json().catch(() => ({}));
            console.error('Input value error: ', errorData);
            return fail(400, { message: '入力値エラー' });
        }
        else if (response.status == 401){
            const errorData = await response.json().catch(() => ({}));
            console.error('Login failed: ', errorData);
            return fail(401, { message: 'ログイン失敗' });
        }
    }
}