import { checkAuth } from '$lib/check/auth.js';

export async function withAuth(cookies, callback) {
    const accessToken = cookies.get('accessToken');
    if (!accessToken) {
        return fail(401, { message: '認証失敗エラー' });
    }

    const authResult = await checkAuth(accessToken);
    if (!authResult.valid) {
        return fail(401, { message: '認証失敗エラー' });
    }

    // 인증에 성공하면 콜백 함수 실행 (accessToken 전달)
    return callback(accessToken);
}