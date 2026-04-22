import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

/** JSDoc
 * @param {string} accessToken - 검증할 JWT 토큰
 * @returns {Promise<{valid: boolean, error?: string}>} 검증 결과
 */
export async function checkAuth(accessToken) {
  try {
    const response = await fetch(`${PUBLIC_SPRING_API_URLL}/check/auth`, {
      method: 'GET',
      headers: {
        'accept': '*/*',
        'Authorization': `Bearer ${accessToken}`
      }
    });

    if (response.ok) {
      return { valid: true };
    } else if (response.status === 401) {
      const errorData = await response.json().catch(() => ({}));
      return {
        valid: false,
        error: errorData.message || 'トークンが正しくありません'
      };
    } else {
      return {
        valid: false,
        error: 'サーバーエラーが発生しました'
      };
    }
  } catch (error) {
    console.error('認証エラー:', error);
    return {
      valid: false,
      error: 'ネットワークエラーが発生しました'
    };
  }
}

/**
 * 클라이언트에서 쿠키 기반 인증 체크
 * @returns {Promise<boolean>}
 */
export async function isAuthenticated() {
  try {
    const response = await fetch('/api/auth/check');
    return response.ok;
  } catch (error) {
    console.error('認証チェックエラー:', error);
    return false;
  }
}