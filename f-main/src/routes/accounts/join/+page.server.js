import { usernameCheck } from '$lib/accounts/username/check';
import { fail } from '@sveltejs/kit';
import { env } from '$env/dynamic/public';
const PUBLIC_SPRING_API_URLL = env.PUBLIC_SPRING_API_URLL;

export const actions = {
  join: async ({ request, fetch }) => {
    const data = await request.formData();
    const username = data.get('username');
    const password = data.get('password');
    const email = data.get('email');
    const nickname = data.get('nickname');
    
    const notNested = await usernameCheck(username);

    if (notNested.ok) {
      // console.log('Account duplicate check successful');
      
      const response = await fetch(`${PUBLIC_SPRING_API_URLL}/api/accounts/join`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password, email, nickname })
      });
      
      if (response.ok) { // 201
        // console.log("Sign up successful");
        return { success: true };
      }
      else {
        const errorData = await response.json().catch(() => ({}));

        if (response.status === 400) {
          console.error('Password input error:', errorData);
          return fail(400, { message: 'パスワードは8文字以上で、数字必須' });
        }
        else if (response.status === 409) {
          console.error('The ID already exists:', errorData);
          return fail(409, { message: 'IDが既にあり' });
        }
      }
    }
    else {
      const errorData = await notNested.json().catch(() => ({}));
      console.error('Input value error:', errorData);
      return fail(400, { message: '入力値エラー' });
    }
  }
}