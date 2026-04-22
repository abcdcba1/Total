import { fail } from '@sveltejs/kit';
import { checkAuth } from '$lib/check/auth.js';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export async function load({ fetch, url, cookies }) {
    const nickname = cookies.get('nickname');
    const id = cookies.get('id'); // 쿠키에 저장된 '내 아이디'
    
    const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/evaluation${url.search}`);
    let evals = [];
    
    if (response.ok) {
        const data = await response.json();
        evals = data.evals || [];
    }
    
    return {
        evals,
        currentUserId: id, // 프론트의 data.currentUserId와 대응
        currentUserNickname: nickname,
        PUBLIC_SPRING_API_URLL: PUBLIC_SPRING_API_URLL
    };
}

export const actions = {
    insert_update: async ({ request, fetch, cookies }) => {
        // 1. 토큰 및 인증 체크
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token');
            return fail(401, { message: '인증이 필요합니다.' });
        }

        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            console.error('인증 실패 에러');
            return fail(401, { message: '인증에 실패했습니다.' });
        }

        const formData = await request.formData();
        const id = formData.get('id');
        const isEdit = !!id && id !== '' && id !== 'null';

        // 2. API 경로 및 메소드 설정
        let apiUrl = `${PUBLIC_SPRING_API_URLL}/api/evaluation`;
        const method = isEdit ? 'PUT' : 'POST';
        
        if (isEdit) {
            const imgDelete = formData.get('imgDelete') === 'true';
            apiUrl += `/${id}?imgDelete=${imgDelete}`;
        }

        // 3. 백엔드 전송 (Authorization 헤더 추가)
        const res = await fetch(apiUrl, {
            method,
            headers: {
                'Authorization': `Bearer ${accessToken}`
            },
            body: formData
        });

        if (!res.ok) {
            const errorData = await res.json().catch(() => ({}));
            return fail(res.status, {
                message: errorData.message || '저장 중 오류가 발생했습니다.',
                errors: errorData.errors || []
            });
        }

        return { success: true };
    },
    delete: async ({ request, fetch, cookies }) => {
        // 1. 토큰 및 인증 체크
        const accessToken = cookies.get('accessToken');
        if (!accessToken) {
            console.error('Not exist token');
            return fail(401, { message: '인증이 필요합니다.' });
        }

        const authResult = await checkAuth(accessToken);
        if (!authResult.valid) {
            console.error('인증 실패 에러');
            return fail(401, { message: '인증에 실패했습니다.' });
        }

        const formData = await request.formData();
        const id = formData.get('id');
        
        if (!id) {
            return fail(400, { message: '삭제할 평가 ID가 없습니다.' });
        }

        // 2. 백엔드 전송 (Authorization 헤더 추가)
        const res = await fetch(`${PUBLIC_SPRING_API_URLL}/api/evaluation/${id}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${accessToken}`
            }
        });

        if (!res.ok) {
            const errorData = await res.json().catch(() => ({}));
            return fail(res.status, {
                message: errorData.message || '삭제에 실패했습니다.'
            });
        }

        return { success: true };
    },
    getDetail: async ({ request, fetch }) => {
        const formData = await request.formData();
        const id = formData.get('id');
        
        // SvelteKit의 fetch를 사용하여 CORS 우회 (서버 -> 서버 통신)
        const res = await fetch(`${PUBLIC_SPRING_API_URLL}/api/evaluation/${id}`);
        
        if (res.ok) {
            return { success: true, detail: await res.json() };
        }
        return { success: false };
    }
};
