import { checkAuth } from '$lib/check/auth.js';
import { fail } from '@sveltejs/kit';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

/** @type {import('./$types').PageServerLoad} */
export async function load({ fetch, cookies }) {
    try {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) return { status: 401, message: '認証失敗', authError: true };

        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) return { status: 401, message: '認証失敗', authError: true };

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

/** @type {import('./$types').Actions} */
export const actions = {
    uploadImage: async ({ request, fetch, cookies }) => {
        const accessToken = cookies.get('accessToken');
        const formData = await request.formData();
        const file = formData.get('file');

        if (!file || !(file instanceof File) || file.size === 0) {
            return fail(400, { message: '有効なファイルでない' });
        }

        const uploadData = new FormData();
        uploadData.append('file', file);

        try {
            const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/users/me/profileImage`, {
                method: 'POST',
                headers: { 'Authorization': `Bearer ${accessToken}` },
                body: uploadData
            });

            if (response.status === 204) { 
                return { success: true };
            }
            return fail(response.status, { message: 'イメージサーバーアップロード失敗' });
        } 
        catch (err) {
            return fail(500, { message: 'ネットワークエラー' });
        }
    },

    updateProfile: async ({ request, fetch, cookies }) => {
        const accessToken = cookies.get('accessToken');
        const formData = await request.formData();
        const nickname = formData.get('nickname');
        const bio = formData.get('bio');

        try {
            const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/users/me/profile`, {
                method: 'PUT',
                headers: {
                    'Authorization': `Bearer ${accessToken}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ nickname, bio })
            });

            if (response.status === 204) return { success: true };
            const errorData = await response.json().catch(() => ({}));
            return fail(response.status, { message: errorData.errors?.[0]?.message || '修正失敗' });
        } catch (err) {
            return fail(500, { message: 'サーバー通信エラー' });
        }
    }
};