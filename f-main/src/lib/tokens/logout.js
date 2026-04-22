import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

/**
 * JSDoc은 이거 바로 다음에 나오는 함수에만 적용되는 규칙
 * @param {string} accessToken - 액세스 토큰
 * @returns {Promise<{success: boolean, error?: string}>}
 */
export async function logoutAPI(accessToken) {
  try {
    const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/tokens/logout`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${accessToken}`
      },
      body: JSON.stringify({})
    });

    if (response.status === 204) { // logout succ
      return { success: true };
    }
    else if (response.status === 400) {
      const errorData = await response.json().catch(() => ({}));
      return { success: false, error: errorData.errors?.[0]?.message || '入力値エラー'};
    }
    else if (response.status === 401) {
      const errorData = await response.json().catch(() => ({}));
      return { success: false, error: errorData.message || '認証失敗'};
    }
    else if (response.status === 403) {
      const errorData = await response.json().catch(() => ({}));
      return { success: false, error: errorData.message || '権限無し' };
    }
    else {
      return { success: false, error: 'サーバーエラーが発生' };
    }
  } 
  catch (error) {
    console.error('ログアウトエラー:', error);
    return { success: false, error: 'ネットワークエラーが発生'};
  }
}