import { fail, error } from '@sveltejs/kit';
import { checkAuth } from '$lib/check/auth.js';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export const actions = {
    editComment: async ({ cookies, fetch, request }) => {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token');
            return fail(401, { message: '認証失敗エラー' });
        }
        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            console.error('Authcation failed');
            return fail(401, { message: '認証失敗エラー' });
        }

        const formData = await request.formData();
        const commentId = formData.get('commentId');
        const content = formData.get('content');

        if (!content) {
            return fail(400, { message: '入力値エラー' });
        }

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/comments/${commentId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${accessToken}` // 인증 헤더 추가
            },
            body: JSON.stringify({ content })
        });

        if (response.ok) {
            return { success: true };
        }

        else if (response.status == 400) {
            const errorData = await response.json().catch(() => ({}));
            return fail(response.status, { 
                message: errorData.message || '修正失敗', 
                errors: errorData.errors 
            });
        }

        else if (response.status == 403) {
            const errorData = await response.json().catch(() => ({}));
            return fail(response.status, { 
                message: errorData.message || '権限無し', 
                errors: errorData.errors 
            });
        }
    },

    deleteComment: async ({ cookies, fetch, request }) => {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token');
            return fail(401, { message: '認証失敗エラー' });
        }
        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            console.error('Authcation failed');
            return fail(401, { message: '認証失敗エラー' });
        }

        const formData = await request.formData();
        const commentId = formData.get('commentId');

        if (!commentId) {
            return fail(400, { message: 'コメントID無し' });
        }

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/comments/${commentId}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${accessToken}` }
        }); // DELETE COMMENT not required body

        if (response.ok) {
            // console.log('Comment is deleted');
            return { success: true };
        }
        else {
            const errorData = await response.json().catch(() => ({}));
            return fail(response.status, { message: errorData.message || '削除失敗' });
        }
    },
    replyComment: async ({ cookies, fetch, request }) => {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token');
            return fail(401, { message: '認証失敗エラー' });
        }
        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            console.error('Authcation failed');
            return fail(401, { message: '認証失敗エラー' });
        }

        const formData = await request.formData();
        const commentId = formData.get('commentId');
        const replycontent = formData.get('replycontent');

        if (!replycontent) {
            return fail(400, { message: '入力値エラー' });
        }

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/comments/${commentId}/comments`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${accessToken}`
            },
            body: JSON.stringify({ content: replycontent })
        });

        if (response.ok) {
            // console.log('Reply comment added successfully');
            return { success: true };
        }

        else if (response.status == 404) {
            const errorData = await response.json().catch(() => ({}));
            return fail(response.status, { 
                message: errorData.message || 'Can not find comment', 
                errors: errorData.errors 
            });
        }
    }
};