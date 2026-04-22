import { fail, redirect } from '@sveltejs/kit';
import { checkAuth } from '$lib/check/auth.js';
import { error } from '@sveltejs/kit';
import { page } from '$app/state';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export async function load({ fetch, url }) { // 수정 모드 시 일단 데이터 불러오는 작업
    const edit = url.searchParams.get('edit');

    if (!edit) {
        return { mode: 'root' }; 
    }

    const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/posts/${edit}`);
        
        if (response.ok) {
            // console.log('post loaded successfully');
            const result = await response.json(); 

            // console.log(result);
            return { success: true, result: result, mode: 'edit' };
        } 
        else if (response.status === 400 || response.status === 404) {
            const errorData = await response.json().catch(() => ({}));
            console.error('Error: response status is 404:', errorData);

            throw error(404, 'ポストが存在しない');
    }
}

export const actions = {
    root: async ({ request, fetch, cookies }) => {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token');
            return fail(401, { message: '認証失敗エラー' });
        }
        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            return fail(401, { message: '認証失敗エラー' });
        }

        const formData = await request.formData();
        const title = formData.get('title');
        const html = formData.get('html');

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/posts/root`, {
            method: 'POST',
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${accessToken}` // 인증 헤더 추가
            },
            body: JSON.stringify({ title, html })
        });

        if (response.ok) {
            // console.log('post uploaded successfully');
            throw redirect(303, '/posts'); 
        } else {
            const errorText = await response.text();
            console.error('upload error:', errorText);
            return fail(400, { message: 'fail' }); 
        }
    },
    image: async ({ cookies, fetch, request }) => {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token');
            return fail(401, { message: '認証失敗エラー' });
        }
        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            return fail(401, { message: '認証失敗エラー' });
        }

        const formData = await request.formData();
        const file = formData.get('file');

        const backendFormData = new FormData();
        backendFormData.append('file', file);

        try {
            const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/posts/image`, {
                method: 'POST',
                headers: { 'Authorization': `Bearer ${accessToken}` },
                body: backendFormData
            });

            if (response.ok) {
                const result = await response.json(); 
                return { url: result.url }; 
            } else {
                const errorData = await response.json().catch(() => ({}));
                return fail(response.status, { message: errorData.message || '백엔드 업로드 실패' });
            }
        } catch (err) {
            console.error('백엔드 통신 에러:', err);
            return fail(500, { message: '서버 통신 중 에러가 발생했습니다.' });
        }
    },
    edit: async ({ cookies, fetch, request, url  }) => {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token : ');
            return fail(401, { message: 'Not exist token' });
        }
        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            return fail(401, { message: '認証失敗エラー' });
        } 

        const formData = await request.formData();
        const postId = url.searchParams.get('edit');
        const title = formData.get('title');
        const html = formData.get('html');

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/posts/${postId}`, {
            method: 'PUT',
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${accessToken}` // 인증 헤더 추가
            },
            body: JSON.stringify({ title, html })
        });

        if (response.ok) { // 204
            // console.log('post edited success');
            throw redirect(303, '/posts'); 
        } 
        else if (response.status == 400){
            const errorText = await response.text();
            console.error('input value error:', errorText);
            return fail(400, { message: 'fail' }); 
        }
        else if (response.status == 403){
            const errorText = await response.text();
            console.error('Have no authorization', errorText);
            return fail(403, { message: 'fail' }); 
        }
    },
    del: async ({ cookies, fetch, request }) => {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token');
            return fail(401, { message: '認証失敗エラー' });
        }
        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            return fail(401, { message: '認証失敗エラー' });
        } 

        const formData = await request.formData();
        const postId = formData.get('id');

        if (!postId) {
            return fail(400, { message: 'Not exist postId to delete' });
        }

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/posts/${postId}`, {
            method: 'DELETE',
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${accessToken}` // 인증 헤더 추가
            },
            // DELETE isn't require body
        });

        if (response.ok) { // 204
            // console.log('Post deleted successfully');
            return { success: true };
        } 
        else if (response.status == 401){
            const errorText = await response.text();
            console.error('input value error :', errorText);
            return fail(401, { message: 'fail' }); 
        }
        else if (response.status == 403){
            const errorText = await response.text();
            console.error('Have no authorization :', errorText);
            return fail(403, { message: 'fail' }); 
        }
    },
    comment: async ({ cookies, fetch, params, request, url }) => {
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token : ');
            return fail(401, { message: 'Not exist token' });
        }
        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            // console.log('Authcation failed');
            return fail(401, { message: '認証失敗エラー' });
        } 

        const formData = await request.formData();
        const postId = formData.get('postId');
        const content = formData.get('content');

        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/posts/${postId}/comments`, {
            method: 'POST',
            headers: { 
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${accessToken}` // 인증 헤더 추가
            },
            body: JSON.stringify({ content })
        });

        if (response.ok) { // 201
            // console.log('Comment added');
            return { success: true };
        } 
        else if (response.status == 400){
            const errorText = await response.text();
            console.error('Input value error:', errorText);
            return fail(400, { message: 'fail' }); 
        }
        else if (response.status == 404){
            const errorText = await response.text();
            console.error('Can not find post : ', errorText);
            return fail(404, { message: 'fail' }); 
        }
    }
};