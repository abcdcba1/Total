import { json } from '@sveltejs/kit';
import { logoutAPI } from '$lib/tokens/logout.js';

export async function POST({ cookies }) {
  try {
    const accessToken = cookies.get('accessToken');
    
    if (!accessToken) {
      // 토큰 없어도 쿠키는 삭제
      cookies.delete('accessToken', { path: '/' });
      cookies.delete('refreshToken', { path: '/' });
      cookies.delete('id', { path: '/' });
      cookies.delete('nickname', { path: '/' });
      return new Response(null, { status: 204 });
    }

    const result = await logoutAPI(accessToken);

    // 결과와 관계없이 쿠키 삭제
    cookies.delete('accessToken', { path: '/' });
    cookies.delete('refreshToken', { path: '/' });
    cookies.delete('id', { path: '/' });
    cookies.delete('nickname', { path: '/' });

    return new Response(null, { status: 204 });
  } catch (error) {
    console.error('ログアウト処理エラー:', error);
    // 에러나도 쿠키는 삭제
    cookies.delete('accessToken', { path: '/' });
    cookies.delete('refreshToken', { path: '/' });
    cookies.delete('id', { path: '/' });
    cookies.delete('nickname', { path: '/' });
    return new Response(null, { status: 204 });
  }
}