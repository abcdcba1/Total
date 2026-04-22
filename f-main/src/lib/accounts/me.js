import { fail, redirect } from '@sveltejs/kit';
import { checkAuth } from '$lib/check/auth.js';;
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export const actions = {
  me: async ({ request, cookies }) => {
    const accessToken = cookies.get('accessToken');
    if (!accessToken) {
      console.error('Not exist token');
      return fail(401, { message: 'トークン無し' });
    }
    const authResult = await checkAuth(accessToken);
    if (!authResult.valid) {
      console.error('Authencation failed');
      return fail(401, { message: '認証失敗' });
    }

    const formData = await request.formData();
    const password = formData.get('password');

    const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/accounts/me`, {
        method: 'POST',
        headers: { 
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${accessToken}`
        },
        body: JSON.stringify({ password })
    });

    if (response.ok) {
      // console.log('Account deleted successfully');
      throw redirect(303, '/posts'); 
    } 
    else {
      // console.log('Error occured!');
      return fail(response.status, { message: "エラー発生"});
    }
  }
}