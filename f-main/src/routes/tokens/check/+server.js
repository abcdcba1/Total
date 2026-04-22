import { json } from '@sveltejs/kit';
import { checkAuth } from '$lib/check/auth.js';

export async function GET({ cookies }) {
  const accessToken = cookies.get('accessToken');
  
  if (!accessToken) {
    return json({ authenticated: false }, { status: 401 });
  }

  const result = await checkAuth(accessToken);
  
  if (result.valid) {
    return json({ authenticated: true });
  } else {
    return json({ authenticated: false }, { status: 401 });
  }
}