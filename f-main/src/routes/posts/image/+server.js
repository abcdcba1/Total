import { json } from '@sveltejs/kit';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export async function POST({ request, fetch }) {
    const formData = await request.formData();
    const imageFile = formData.get('file'); // 백엔드 파라미터명이 'file'인지 확인

    const backendFormData = new FormData();
    backendFormData.append('file', imageFile);

    try {
        const res = await fetch(`${PUBLIC_SPRING_API_URLL}/api/posts/image`, {
            method: 'POST',
            body: backendFormData
        });

        if (res.ok) {
            const data = await res.json();
            return json({ url: data.url });
        }
        
        return json({ error: '이미지 업로드 실패' }, { status: res.status });
    } catch (err) {
        return json({ error: '서버 통신 에러' }, { status: 500 });
    }
}