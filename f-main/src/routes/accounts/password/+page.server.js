import { fail } from '@sveltejs/kit';
import { checkAuth } from '$lib/check/auth.js';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export const actions = {
    password: async ({ request, fetch, cookies }) => {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token ');
            return fail(401, { message: '認証失敗エラー' });
        }
        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            const errorText = await response.text();
            console.error('인증 실패 에러: ', errorText);
            return fail(401, { message: '認証失敗エラー' });
        }

        const data = await request.formData();
        const oldPassword = data.get('oldPassword');
        const newPassword = data.get('newPassword');

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/accounts/password`, {
            method: 'PUT',
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${accessToken}`
            },
            body: JSON.stringify({ oldPassword, newPassword }) 
        });

        if (response.ok) { // 204
            // console.log('Password changed successfully');
            return { success: true, message: 'パスワード変更成功' };
        }
        else if (response.status == 400){
            const errorText = await response.text();
            console.error('New password input error: ', errorText);
            return fail(400, { message: '新しいパスワード入力エラー' });
        }
    }
};