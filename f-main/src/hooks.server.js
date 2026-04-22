import { redirect } from '@sveltejs/kit';
import { env } from '$env/dynamic/public';

const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

// 토큰 기반 쿠키 확인하는 함수
async function authenticate(event) {
    const accessToken = event.cookies.get('accessToken');
    const refreshToken = event.cookies.get('refreshToken');
    const userId = event.cookies.get('userId');
    if(userId) {
        const ui = userId;
    }

    // 1. 액세스 토큰이 유효하면 그대로 사용
    if (accessToken) { 
        return accessToken;
    }
    // 2. 액세스 토큰은 없지만 리프레시 토큰이 있는 경우만 갱신 시도
    if (refreshToken) {
        try {
            const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/tokens/refresh`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ refreshToken })
            });

            if (response.ok) {
                const data = await response.json();
                const newAt = data.accessToken;
                const newRt = data.refreshToken;

                // 로그인 액션과 동일한 설정으로 쿠키 갱신
                event.cookies.set('accessToken', newAt, {
                    path: '/',
                    httpOnly: true,
                    secure: false, // 배포 시 true로 변경 권장
                    maxAge: 60 * 60
                });
                event.cookies.set('refreshToken', newRt, {
                    path: '/',
                    httpOnly: true,
                    secure: false,
                    maxAge: 60 * 60 * 24 * 7
                });
                event.cookies.set('userId', ui, {
                    path: '/',
                    httpOnly: true,
                    secure: false, // 배포 시 true로 변경 권장
                    maxAge: 60 * 60
                });

                return newAt;
            }
        } catch (err) {
            console.error('Hooks Token Refresh Error:', err);
        }

        // 갱신 실패(만료 등) 시 쿠키 제거
        event.cookies.delete('accessToken', { path: '/' });
        event.cookies.delete('refreshToken', { path: '/' });
        event.cookies.delete('userId', { path: '/' });
    }

    return null;
}

/** @type {import('@sveltejs/kit').Handle} */
export async function handle({ event, resolve }) {
    const { pathname } = event.url;

    // [추가] 성능 최적화: 정적 파일이나 내부 요청은 검사 생략
    if (pathname.startsWith('/_app') || pathname.startsWith('/favicon')) {
        return await resolve(event);
    }

    // 1. 인증 상태 확인
    const token = await authenticate(event);

    // 2. 경로 필터링
    const protectedPaths = ['/accounts/password', '/accounts/me', '/chat', '/evaluation'];
    const isProtectedRoute = protectedPaths.some(path => pathname.startsWith(path));
    const isAuthPage = pathname.startsWith('/auth/signin');

    // 3. 리다이렉트 로직 제어
    // 이미 로그인했는데 로그인 페이지로 가려는 경우
    if (isAuthPage && token) {
        throw redirect(303, '/');
    }

    // 보호된 경로인데 토큰(인증)이 없는 경우
    if (isProtectedRoute && !token) {
        throw redirect(303, '/tokens/login?error=unauthorized');
    }

    // 4. 전역 데이터(locals) 설정
    // 이후 +page.server.js의 load 함수에서 locals.user로 접근 가능
    event.locals.user = token ? { 
        authenticated: true, 
        token: token,
        // 추후에 ID 추가할 예정
    } : null;

    return await resolve(event);
}