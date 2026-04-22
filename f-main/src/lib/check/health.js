// 서버 연결 확인용
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export async function health() {
    try {
        const response = await fetch(`${PUBLIC_SPRING_API_URLL}/check/health`, {
            method: 'GET',
            headers: {
                'accept': 'application/json'
            }
        });

        if (response.ok) {
            // 서버가 200 OK를 반환한 경우 (보통 "UP" 또는 "OK" 문자열)
            const text = await response.text();
            return { ok: true, status: text };
        } else {
            // 서버는 응답하지만 에러인 경우 (404, 500 등)
            return { ok: false, status: `Error: ${response.status}` };
        }
    } catch (error) {
        // 서버가 꺼져있거나 CORS 에러가 난 경우
        console.error("Health check failed:", error);
        return { ok: false, status: "SERVER_OFFLINE" };
    }
}