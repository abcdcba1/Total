import { fail } from '@sveltejs/kit';
import { checkAuth } from '$lib/check/auth.js';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export const actions = {
    me: async ({ fetch, request, cookies }) => {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token ');
            return fail(401, { message: '認証失敗エラー' });
        }
        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            const errorText = await response.text();
            console.error('Authcation failed: ', errorText);
            return fail(401, { message: '認証失敗エラー' });
        }

        const data = await request.formData();
        const password = data.get('password');

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/accounts/me`, {
            method: 'DELETE',
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${accessToken}`
            },
            body: JSON.stringify({ password })
        });

        if (response.ok) {
            // console.log('Account deleted successfully');
            
            cookies.delete('accessToken', { path: '/' });
            cookies.delete('refreshToken', { path: '/' });
            cookies.delete('id', { path: '/' });
            cookies.delete('username', { path: '/' });

            return { success: true };
        }
        else {
            return fail(401, { message: '間違ったパスワード' });
        }
    }
};